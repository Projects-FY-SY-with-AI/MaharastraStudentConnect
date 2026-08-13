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
-- Enable RLS on storage.objects
ALTER TABLE storage.objects ENABLE ROW LEVEL SECURITY;

-- Policy 1: Students can READ their own documents from storage
CREATE POLICY "Student Document Storage Read Policy"
ON storage.objects FOR SELECT
USING (
    bucket_id = 'student-documents' AND
    auth.uid() IS NOT NULL AND
    (storage.foldername(name))[1] = auth.uid()::text
);

-- Policy 2: Students can UPLOAD their own documents to storage
CREATE POLICY "Student Document Storage Insert Policy"
ON storage.objects FOR INSERT
WITH CHECK (
    bucket_id = 'student-documents' AND
    auth.uid() IS NOT NULL AND
    (storage.foldername(name))[1] = auth.uid()::text
);

-- Policy 3: Students can UPDATE/REPLACE their own documents in storage
CREATE POLICY "Student Document Storage Update Policy"
ON storage.objects FOR UPDATE
USING (
    bucket_id = 'student-documents' AND
    auth.uid() IS NOT NULL AND
    (storage.foldername(name))[1] = auth.uid()::text
);

-- Policy 4: Students can DELETE their own documents from storage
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
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    document_type TEXT NOT NULL, -- DOMICILE, INCOME, CASTE, CASTE_VALIDITY, EWS, AADHAAR_NPCI, BONAFIDE, FEE_RECEIPT, MARKSHEET_10, MARKSHEET_12, MARKSHEET_DIPLOMA, MARKSHEET_DEGREE, OTHER
    display_name TEXT NOT NULL,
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

-- Index for instant lookup by user_id and document_type
CREATE INDEX IF NOT EXISTS idx_student_docs_user_type ON public.student_documents(user_id, document_type);

-- ------------------------------------------------------------------------------
-- 4. Metadata Row Level Security (RLS) Policies
-- ------------------------------------------------------------------------------
ALTER TABLE public.student_documents ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Students can SELECT their own document metadata"
ON public.student_documents FOR SELECT
USING (auth.uid() = user_id);

CREATE POLICY "Students can INSERT their own document metadata"
ON public.student_documents FOR INSERT
WITH CHECK (auth.uid() = user_id);

CREATE POLICY "Students can UPDATE their own document metadata"
ON public.student_documents FOR UPDATE
USING (auth.uid() = user_id);

CREATE POLICY "Students can DELETE their own document metadata"
ON public.student_documents FOR DELETE
USING (auth.uid() = user_id);

-- Role-Prepared Policy Placeholders for Admin/Moderator Audit Access (Non-student read-only)
-- Note: Does NOT weaken student isolation.
CREATE POLICY "Moderators Audit Read Access"
ON public.student_documents FOR SELECT
USING (
    EXISTS (
        SELECT 1 FROM auth.users
        WHERE auth.users.id = auth.uid()
        AND (auth.users.raw_user_meta_data->>'role') IN ('ADMIN', 'MODERATOR')
    )
);
