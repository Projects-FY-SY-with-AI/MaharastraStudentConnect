-- ==============================================================================
-- MAHARASHTRA STUDENT CONNECT (MSC) - PHASE 21 MIGRATION
-- STUDENT PROFILE PHOTO & SECURE SUPABASE STORAGE ISOLATION POLICIES
-- ==============================================================================

-- 1. Create the 'profile-photos' storage bucket if it does not already exist
INSERT INTO storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
VALUES (
    'profile-photos',
    'profile-photos',
    true, -- Public read for verified identity views with consent
    5242880, -- 5 MB maximum original file limit enforced at storage layer
    ARRAY['image/jpeg', 'image/jpg', 'image/png', 'image/webp']
)
ON CONFLICT (id) DO UPDATE SET
    public = true,
    file_size_limit = 5242880,
    allowed_mime_types = ARRAY['image/jpeg', 'image/jpg', 'image/png', 'image/webp'];

-- 2. Enforce User-Scoped Storage Path Row Level Security (RLS)
-- Object path convention: profile-photos/{authenticated_user_id}/avatar.webp

-- Drop legacy conflicting storage policies if present
DROP POLICY IF EXISTS "Students can upload own profile photo" ON storage.objects;
DROP POLICY IF EXISTS "Students can update own profile photo" ON storage.objects;
DROP POLICY IF EXISTS "Students can delete own profile photo" ON storage.objects;
DROP POLICY IF EXISTS "Public and authenticated read for profile photos" ON storage.objects;

-- Policy A: INSERT (Upload) - Students can ONLY insert into their own folder (auth.uid())
CREATE POLICY "Students can upload own profile photo"
ON storage.objects FOR INSERT
TO authenticated
WITH CHECK (
    bucket_id = 'profile-photos' AND
    (storage.foldername(name))[1] = auth.uid()::text
);

-- Policy B: UPDATE - Students can ONLY overwrite/update their own profile photo
CREATE POLICY "Students can update own profile photo"
ON storage.objects FOR UPDATE
TO authenticated
USING (
    bucket_id = 'profile-photos' AND
    (storage.foldername(name))[1] = auth.uid()::text
)
WITH CHECK (
    bucket_id = 'profile-photos' AND
    (storage.foldername(name))[1] = auth.uid()::text
);

-- Policy C: DELETE - Students can ONLY delete their own profile photo
CREATE POLICY "Students can delete own profile photo"
ON storage.objects FOR DELETE
TO authenticated
USING (
    bucket_id = 'profile-photos' AND
    (storage.foldername(name))[1] = auth.uid()::text
);

-- Policy D: SELECT (Read) - Public or consented read for profile avatars
CREATE POLICY "Public and authenticated read for profile photos"
ON storage.objects FOR SELECT
TO public
USING (
    bucket_id = 'profile-photos'
);

-- 3. Enhance student_profiles table with Avatar metadata columns
ALTER TABLE IF EXISTS student_profiles
ADD COLUMN IF NOT EXISTS avatar_path TEXT,
ADD COLUMN IF NOT EXISTS avatar_updated_at BIGINT DEFAULT 0,
ADD COLUMN IF NOT EXISTS avatar_size_bytes BIGINT DEFAULT 0,
ADD COLUMN IF NOT EXISTS avatar_mime_type TEXT DEFAULT 'image/webp';

-- Ensure RLS on student_profiles enforces update of only own profile
ALTER TABLE IF EXISTS student_profiles ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Students can update own student profile avatar" ON student_profiles;
CREATE POLICY "Students can update own student profile avatar"
ON student_profiles FOR UPDATE
TO authenticated
USING (student_id = auth.uid()::text)
WITH CHECK (student_id = auth.uid()::text);
