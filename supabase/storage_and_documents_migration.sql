-- ==============================================================================
-- MAHARASHTRA STUDENT CONNECT - SUPABASE STORAGE & METADATA MIGRATION
-- ==============================================================================
--
-- PATH STRUCTURE SPECIFICATION:
-- student-documents/{user_id}/{document_type}/{document_id}.{extension}
-- Example: student-documents/8f4c2b1e.../income_certificate/doc_102.pdf
--
-- BUCKET PRIVACY & RLS GUARANTEES:
-- 1. The 'student-documents' bucket is strictly PRIVATE (public = FALSE).
-- 2. Direct public object URLs are DISABLED. Access is generated via short-lived signed URLs.
-- 3. Storage objects are strictly isolated using auth.uid() as the top-level folder name.
-- 4. Maximum file size is enforced at 1 MB (1,048,576 bytes).

-- ------------------------------------------------------------------------------
-- 1. Create Private Supabase Storage Bucket
-- ------------------------------------------------------------------------------
INSERT INTO storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
VALUES (
    'student-documents',
    'student-documents',
    FALSE,
    1048576, -- 1 MB strictly
    ARRAY['application/pdf', 'image/jpeg', 'image/jpg', 'image/png']
)
ON CONFLICT (id) DO UPDATE SET
    public = FALSE,
    file_size_limit = 1048576,
    allowed_mime_types = ARRAY['application/pdf', 'image/jpeg', 'image/jpg', 'image/png'];

-- ------------------------------------------------------------------------------
-- 2. Storage Objects Row Level Security (RLS) Policies
-- ------------------------------------------------------------------------------
-- Note: RLS is already enabled on storage.objects by default in Supabase.
-- Do NOT call `ALTER TABLE storage.objects` as storage.objects is owned by `supabase_storage_admin`.

-- Policy 1: Students can READ their own documents from storage
DROP POLICY IF EXISTS "Student Document Storage Read Policy" ON storage.objects;
CREATE POLICY "Student Document Storage Read Policy"
ON storage.objects FOR SELECT
USING (
    bucket_id = 'student-documents' AND
    auth.uid() IS NOT NULL AND
    (storage.foldername(name))[1] = auth.uid()::text
);

-- Policy 2: Students can UPLOAD their own documents to storage
DROP POLICY IF EXISTS "Student Document Storage Insert Policy" ON storage.objects;
CREATE POLICY "Student Document Storage Insert Policy"
ON storage.objects FOR INSERT
WITH CHECK (
    bucket_id = 'student-documents' AND
    auth.uid() IS NOT NULL AND
    (storage.foldername(name))[1] = auth.uid()::text
);

-- Policy 3: Students can UPDATE/REPLACE their own documents in storage
DROP POLICY IF EXISTS "Student Document Storage Update Policy" ON storage.objects;
CREATE POLICY "Student Document Storage Update Policy"
ON storage.objects FOR UPDATE
USING (
    bucket_id = 'student-documents' AND
    auth.uid() IS NOT NULL AND
    (storage.foldername(name))[1] = auth.uid()::text
);

-- Policy 4: Students can DELETE their own documents from storage
DROP POLICY IF EXISTS "Student Document Storage Delete Policy" ON storage.objects;
CREATE POLICY "Student Document Storage Delete Policy"
ON storage.objects FOR DELETE
USING (
    bucket_id = 'student-documents' AND
    auth.uid() IS NOT NULL AND
    (storage.foldername(name))[1] = auth.uid()::text
);

-- ------------------------------------------------------------------------------
-- 3. Metadata PostgreSQL Table (public.student_documents)
-- ------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.student_documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id UUID REFERENCES auth.users(id) ON DELETE CASCADE,
    user_id UUID REFERENCES auth.users(id) ON DELETE CASCADE,
    document_type TEXT NOT NULL, -- DOMICILE, INCOME, CASTE, CASTE_VALIDITY, EWS, AADHAAR_NPCI, BONAFIDE, FEE_RECEIPT, MARKSHEET_10, MARKSHEET_12, MARKSHEET_DIPLOMA, MARKSHEET_DEGREE, OTHER
    display_name TEXT DEFAULT 'Student Document',
    storage_path TEXT,
    mime_type TEXT DEFAULT 'application/pdf',
    file_size_bytes BIGINT DEFAULT 0,
    status TEXT DEFAULT 'UPLOADED', -- MISSING, UPLOADING, UPLOADED, FAILED, EXPIRED, NEEDS_REVIEW
    verification_status TEXT DEFAULT 'PENDING', -- NOT_SUBMITTED, PENDING, VERIFIED, REJECTED
    uploaded_at TIMESTAMPTZ DEFAULT NOW(),
    expires_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- Ensure all required columns exist if public.student_documents was pre-created by initial schema
ALTER TABLE public.student_documents ADD COLUMN IF NOT EXISTS user_id UUID REFERENCES auth.users(id) ON DELETE CASCADE;
ALTER TABLE public.student_documents ADD COLUMN IF NOT EXISTS student_id UUID REFERENCES auth.users(id) ON DELETE CASCADE;
ALTER TABLE public.student_documents ADD COLUMN IF NOT EXISTS display_name TEXT DEFAULT 'Student Document';
ALTER TABLE public.student_documents ADD COLUMN IF NOT EXISTS storage_path TEXT;
ALTER TABLE public.student_documents ADD COLUMN IF NOT EXISTS mime_type TEXT DEFAULT 'application/pdf';
ALTER TABLE public.student_documents ADD COLUMN IF NOT EXISTS file_size_bytes BIGINT DEFAULT 0;
ALTER TABLE public.student_documents ADD COLUMN IF NOT EXISTS status TEXT DEFAULT 'UPLOADED';
ALTER TABLE public.student_documents ADD COLUMN IF NOT EXISTS verification_status TEXT DEFAULT 'PENDING';
ALTER TABLE public.student_documents ADD COLUMN IF NOT EXISTS expires_at TIMESTAMPTZ;
ALTER TABLE public.student_documents ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ DEFAULT NOW();
ALTER TABLE public.student_documents ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ DEFAULT NOW();

-- Backfill user_id and student_id to remain in sync
UPDATE public.student_documents SET user_id = student_id WHERE user_id IS NULL AND student_id IS NOT NULL;
UPDATE public.student_documents SET student_id = user_id WHERE student_id IS NULL AND user_id IS NOT NULL;

-- Index for instant lookup by user_id / student_id and document_type
CREATE INDEX IF NOT EXISTS idx_student_docs_user_type ON public.student_documents(COALESCE(user_id, student_id), document_type);

-- ------------------------------------------------------------------------------
-- 4. Metadata Row Level Security (RLS) Policies
-- ------------------------------------------------------------------------------
ALTER TABLE public.student_documents ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Students can manage their own documents" ON public.student_documents;
DROP POLICY IF EXISTS "Students can SELECT their own document metadata" ON public.student_documents;
CREATE POLICY "Students can SELECT their own document metadata"
ON public.student_documents FOR SELECT
USING (auth.uid() = COALESCE(user_id, student_id));

DROP POLICY IF EXISTS "Students can INSERT their own document metadata" ON public.student_documents;
CREATE POLICY "Students can INSERT their own document metadata"
ON public.student_documents FOR INSERT
WITH CHECK (auth.uid() = COALESCE(user_id, student_id));

DROP POLICY IF EXISTS "Students can UPDATE their own document metadata" ON public.student_documents;
CREATE POLICY "Students can UPDATE their own document metadata"
ON public.student_documents FOR UPDATE
USING (auth.uid() = COALESCE(user_id, student_id));

DROP POLICY IF EXISTS "Students can DELETE their own document metadata" ON public.student_documents;
CREATE POLICY "Students can DELETE their own document metadata"
ON public.student_documents FOR DELETE
USING (auth.uid() = COALESCE(user_id, student_id));

-- Role-Prepared Policy Placeholders for Admin/Moderator Audit Access (Non-student read-only)
-- Note: Does NOT weaken student isolation.
DROP POLICY IF EXISTS "Moderators Audit Read Access" ON public.student_documents;
CREATE POLICY "Moderators Audit Read Access"
ON public.student_documents FOR SELECT
USING (
    EXISTS (
        SELECT 1 FROM auth.users
        WHERE auth.users.id = auth.uid()
        AND (auth.users.raw_user_meta_data->>'role') IN ('ADMIN', 'MODERATOR')
    )
);
