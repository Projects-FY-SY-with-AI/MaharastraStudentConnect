-- ====================================================================
-- MAHARASHTRA STUDENT CONNECT (MSC) - PHASE 4 REAL-TIME INTELLIGENCE SCHEMA
-- ====================================================================

-- 1. Universal Data Sources Table
CREATE TABLE IF NOT EXISTS public.data_sources (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    source_name VARCHAR(255) NOT NULL,
    source_url TEXT NOT NULL UNIQUE,
    source_type VARCHAR(50) NOT NULL CHECK (source_type IN (
        'GOVERNMENT_PORTAL', 'UNIVERSITY_PORTAL', 'COLLEGE_WEBSITE', 
        'DEPARTMENT_PAGE', 'EXAMINATION_CELL', 'SCHOLARSHIP_CELL', 
        'PLACEMENT_CELL', 'NOTICE_BOARD'
    )),
    verification_status VARCHAR(50) NOT NULL DEFAULT 'VERIFIED' CHECK (verification_status IN (
        'VERIFIED', 'LIKELY_VERIFIED', 'PENDING', 'STALE', 'UNVERIFIED', 'FAILED'
    )),
    confidence VARCHAR(20) NOT NULL DEFAULT 'HIGH' CHECK (confidence IN ('HIGH', 'MEDIUM', 'LOW')),
    health_status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE' CHECK (health_status IN (
        'ACTIVE', 'TEMPORARILY_UNAVAILABLE', 'FAILED', 'STALE', 'DISABLED'
    )),
    last_checked_at TIMESTAMPTZ DEFAULT NOW(),
    last_successful_fetch TIMESTAMPTZ DEFAULT NOW(),
    error_message TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- 2. College Sources Registry Table
CREATE TABLE IF NOT EXISTS public.college_sources (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    college_id VARCHAR(100) NOT NULL,
    source_name VARCHAR(255) NOT NULL,
    source_type VARCHAR(50) NOT NULL CHECK (source_type IN (
        'COLLEGE_WEBSITE', 'NOTICE_BOARD', 'DEPARTMENT', 'UNIVERSITY', 
        'EXAMINATION', 'SCHOLARSHIP', 'PLACEMENT', 'CAREER', 'ADMISSION', 
        'TIMETABLE', 'RESULT'
    )),
    source_url TEXT NOT NULL,
    is_official BOOLEAN DEFAULT TRUE,
    course_id VARCHAR(100),
    department VARCHAR(100),
    verification_status VARCHAR(50) DEFAULT 'VERIFIED',
    active BOOLEAN DEFAULT TRUE,
    last_checked_at TIMESTAMPTZ DEFAULT NOW(),
    last_successful_fetch TIMESTAMPTZ DEFAULT NOW(),
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 3. Live Scholarship Status Table
CREATE TABLE IF NOT EXISTS public.scholarship_live_status (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    scholarship_id VARCHAR(100) NOT NULL,
    academic_year VARCHAR(20) DEFAULT '2026-2027',
    application_status VARCHAR(50) NOT NULL CHECK (application_status IN (
        'NOT_OPEN', 'OPEN', 'CLOSING_SOON', 'CLOSED', 'UNKNOWN'
    )),
    application_open_date DATE,
    application_deadline DATE,
    renewal_deadline DATE,
    official_notice_title TEXT,
    official_notice_url TEXT,
    data_source_id UUID REFERENCES public.data_sources(id) ON DELETE SET NULL,
    is_updated BOOLEAN DEFAULT FALSE,
    previous_deadline DATE,
    change_notes TEXT,
    last_checked_at TIMESTAMPTZ DEFAULT NOW(),
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- 4. Student Notices Table
CREATE TABLE IF NOT EXISTS public.student_notices (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title TEXT NOT NULL,
    description TEXT,
    category VARCHAR(50) NOT NULL CHECK (category IN (
        'GENERAL', 'EXAM', 'RESULT', 'TIMETABLE', 'SCHOLARSHIP', 'FEE', 
        'PLACEMENT', 'INTERNSHIP', 'ADMISSION', 'ACADEMIC', 'EVENT', 'URGENT'
    )),
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM' CHECK (priority IN ('URGENT', 'HIGH', 'MEDIUM', 'LOW')),
    source_url TEXT NOT NULL,
    published_at TIMESTAMPTZ DEFAULT NOW(),
    deadline TIMESTAMPTZ,
    course_ids TEXT[] DEFAULT '{}',
    college_ids TEXT[] DEFAULT '{}',
    university_ids TEXT[] DEFAULT '{}',
    content_hash TEXT NOT NULL UNIQUE,
    is_updated BOOLEAN DEFAULT FALSE,
    update_notes TEXT,
    data_source_id UUID REFERENCES public.data_sources(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- 5. Notice Versions (Audit Trail for Changed Notices)
CREATE TABLE IF NOT EXISTS public.notice_versions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    notice_id UUID REFERENCES public.student_notices(id) ON DELETE CASCADE,
    previous_title TEXT,
    previous_description TEXT,
    previous_deadline TIMESTAMPTZ,
    change_summary TEXT NOT NULL,
    detected_at TIMESTAMPTZ DEFAULT NOW()
);

-- 6. Source Fetch Logs
CREATE TABLE IF NOT EXISTS public.source_fetch_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    source_id UUID REFERENCES public.data_sources(id) ON DELETE CASCADE,
    fetch_status VARCHAR(50) NOT NULL,
    items_extracted INT DEFAULT 0,
    items_updated INT DEFAULT 0,
    response_time_ms INT,
    error_log TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 7. Student Notification Preferences
CREATE TABLE IF NOT EXISTS public.student_notification_preferences (
    user_id UUID PRIMARY KEY,
    scholarships_enabled BOOLEAN DEFAULT TRUE,
    college_notices_enabled BOOLEAN DEFAULT TRUE,
    university_notices_enabled BOOLEAN DEFAULT TRUE,
    exam_notices_enabled BOOLEAN DEFAULT TRUE,
    course_notices_enabled BOOLEAN DEFAULT TRUE,
    placement_enabled BOOLEAN DEFAULT TRUE,
    deadlines_enabled BOOLEAN DEFAULT TRUE,
    priority_level VARCHAR(20) DEFAULT 'ALL' CHECK (priority_level IN ('ALL', 'IMPORTANT_ONLY', 'DISABLED')),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- Indexing for fast query resolution
CREATE INDEX IF NOT EXISTS idx_student_notices_priority ON public.student_notices(priority, published_at DESC);
CREATE INDEX IF NOT EXISTS idx_student_notices_category ON public.student_notices(category);
CREATE INDEX IF NOT EXISTS idx_scholarship_live_status_id ON public.scholarship_live_status(scholarship_id);
CREATE INDEX IF NOT EXISTS idx_college_sources_college ON public.college_sources(college_id);

-- Enable Row Level Security (RLS)
ALTER TABLE public.data_sources ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.college_sources ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.scholarship_live_status ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.student_notices ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.student_notification_preferences ENABLE ROW LEVEL SECURITY;

-- RLS Policies: Public read access to verified notices and scholarship live status
DROP POLICY IF EXISTS "Public Read Access to Data Sources" ON public.data_sources;
CREATE POLICY "Public Read Access to Data Sources" ON public.data_sources
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "Public Read Access to College Sources" ON public.college_sources;
CREATE POLICY "Public Read Access to College Sources" ON public.college_sources
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "Public Read Access to Scholarship Live Status" ON public.scholarship_live_status;
CREATE POLICY "Public Read Access to Scholarship Live Status" ON public.scholarship_live_status
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "Public Read Access to Student Notices" ON public.student_notices;
CREATE POLICY "Public Read Access to Student Notices" ON public.student_notices
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "Users Manage Own Notification Preferences" ON public.student_notification_preferences;
CREATE POLICY "Users Manage Own Notification Preferences" ON public.student_notification_preferences
    FOR ALL USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);

-- Initial Data Source Inserts
INSERT INTO public.data_sources (source_name, source_url, source_type, verification_status, confidence)
VALUES 
    ('MahaDBT Scholarship Portal', 'https://mahadbt.maharashtra.gov.in', 'GOVERNMENT_PORTAL', 'VERIFIED', 'HIGH'),
    ('National Scholarship Portal', 'https://scholarships.gov.in', 'GOVERNMENT_PORTAL', 'VERIFIED', 'HIGH'),
    ('SPPU Official Portal', 'https://unipune.ac.in', 'UNIVERSITY_PORTAL', 'VERIFIED', 'HIGH'),
    ('COEP Tech University Portal', 'https://www.coep.org.in', 'COLLEGE_WEBSITE', 'VERIFIED', 'HIGH')
ON CONFLICT (source_url) DO NOTHING;
