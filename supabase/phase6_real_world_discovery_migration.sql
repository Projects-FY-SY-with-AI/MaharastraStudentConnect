-- ====================================================================
-- MAHARASHTRA STUDENT CONNECT - PHASE 6 REAL-WORLD DISCOVERY MIGRATION
-- ====================================================================

-- 1. External Data Sources Registry
CREATE TABLE IF NOT EXISTS public.external_data_sources (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    source_name TEXT NOT NULL UNIQUE,
    source_type TEXT NOT NULL, -- 'GOVERNMENT_PORTAL', 'UNIVERSITY_PORTAL', 'NGO_TRUST', 'CORPORATE_CSR', 'EMPLOYMENT_PORTAL'
    official_url TEXT NOT NULL,
    verification_status TEXT DEFAULT 'VERIFIED_OFFICIAL',
    is_active BOOLEAN DEFAULT TRUE,
    last_successful_sync TIMESTAMPTZ DEFAULT NOW(),
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 2. Universal Search Cache
CREATE TABLE IF NOT EXISTS public.external_search_cache (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    query_hash TEXT NOT NULL UNIQUE,
    query_text TEXT NOT NULL,
    result_json JSONB NOT NULL DEFAULT '[]'::jsonb,
    result_count INTEGER DEFAULT 0,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    expires_at TIMESTAMPTZ DEFAULT (NOW() + INTERVAL '12 hours')
);

-- 3. Job & Internship Opportunities
CREATE TABLE IF NOT EXISTS public.job_opportunities (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title TEXT NOT NULL,
    organization TEXT NOT NULL,
    job_type TEXT NOT NULL, -- 'Internship', 'Full-time', 'Part-time', 'Earn & Learn', 'Campus Job'
    work_mode TEXT NOT NULL DEFAULT 'Hybrid', -- 'On-site', 'Hybrid', 'Remote'
    district TEXT DEFAULT 'Pune',
    location_address TEXT,
    stipend_or_salary TEXT,
    required_skills TEXT[] DEFAULT '{}',
    qualification_requirement TEXT,
    min_semester INTEGER DEFAULT 1,
    duration TEXT,
    application_deadline TIMESTAMPTZ,
    source_name TEXT NOT NULL,
    source_url TEXT NOT NULL,
    verification_status TEXT DEFAULT 'VERIFIED',
    freshness TEXT DEFAULT 'RECENT',
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 4. Private Scholarships & NGO Trusts
CREATE TABLE IF NOT EXISTS public.private_scholarships (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title TEXT NOT NULL,
    organization_name TEXT NOT NULL,
    foundation_type TEXT DEFAULT 'NGO',
    registration_number TEXT,
    official_website TEXT NOT NULL,
    contact_email TEXT,
    contact_phone TEXT,
    verification_level TEXT DEFAULT 'VERIFIED_OFFICIAL',
    verification_notes TEXT,
    district TEXT DEFAULT 'Pune',
    state TEXT DEFAULT 'Maharashtra',
    estimated_benefit TEXT NOT NULL,
    annual_fund_budget TEXT,
    application_deadline TIMESTAMPTZ,
    description TEXT,
    application_process_url TEXT NOT NULL,
    is_currently_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 5. Scholarship Specific Source Requirements
CREATE TABLE IF NOT EXISTS public.scholarship_requirements (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    private_scholarship_id UUID REFERENCES public.private_scholarships(id) ON DELETE CASCADE,
    requirement_type TEXT NOT NULL, -- 'ACADEMIC', 'INCOME', 'CATEGORY', 'LOCATION', 'COURSE', 'DOCUMENT'
    rule_description TEXT NOT NULL,
    is_mandatory BOOLEAN DEFAULT TRUE,
    min_percentage NUMERIC(5,2),
    max_income NUMERIC(12,2),
    restricted_courses TEXT[] DEFAULT '{}',
    restricted_districts TEXT[] DEFAULT '{}',
    source_url TEXT NOT NULL,
    extracted_text TEXT,
    last_verified TIMESTAMPTZ DEFAULT NOW()
);

-- 6. Student Opportunity Preferences
CREATE TABLE IF NOT EXISTS public.student_opportunity_preferences (
    student_id TEXT PRIMARY KEY,
    user_id UUID REFERENCES auth.users(id) ON DELETE CASCADE,
    open_to_jobs BOOLEAN DEFAULT TRUE,
    open_to_internships BOOLEAN DEFAULT TRUE,
    open_to_part_time BOOLEAN DEFAULT TRUE,
    open_to_earn_learn BOOLEAN DEFAULT TRUE,
    open_to_remote BOOLEAN DEFAULT TRUE,
    open_to_local BOOLEAN DEFAULT TRUE,
    open_to_skill_programs BOOLEAN DEFAULT TRUE,
    open_to_competitions BOOLEAN DEFAULT TRUE,
    preferred_location_scope TEXT DEFAULT 'My current district',
    minimum_stipend_monthly INTEGER DEFAULT 5000,
    availability_status TEXT DEFAULT 'Available immediately',
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- 7. Student Notification Preferences
CREATE TABLE IF NOT EXISTS public.student_notification_preferences (
    user_id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    student_id TEXT,
    master_enabled BOOLEAN DEFAULT TRUE,
    frequency TEXT DEFAULT 'IMMEDIATE',
    quiet_hours_enabled BOOLEAN DEFAULT FALSE,
    quiet_hours_start TEXT DEFAULT '22:00',
    quiet_hours_end TEXT DEFAULT '07:00',
    category_settings JSONB DEFAULT '{}'::jsonb,
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- Ensure required columns exist on preference tables regardless of which migration created them first
ALTER TABLE public.student_opportunity_preferences ADD COLUMN IF NOT EXISTS user_id UUID REFERENCES auth.users(id) ON DELETE CASCADE;
ALTER TABLE public.student_opportunity_preferences ADD COLUMN IF NOT EXISTS student_id TEXT;

ALTER TABLE public.student_notification_preferences ADD COLUMN IF NOT EXISTS user_id UUID REFERENCES auth.users(id) ON DELETE CASCADE;
ALTER TABLE public.student_notification_preferences ADD COLUMN IF NOT EXISTS student_id TEXT;
ALTER TABLE public.student_notification_preferences ADD COLUMN IF NOT EXISTS master_enabled BOOLEAN DEFAULT TRUE;
ALTER TABLE public.student_notification_preferences ADD COLUMN IF NOT EXISTS frequency TEXT DEFAULT 'IMMEDIATE';
ALTER TABLE public.student_notification_preferences ADD COLUMN IF NOT EXISTS quiet_hours_enabled BOOLEAN DEFAULT FALSE;
ALTER TABLE public.student_notification_preferences ADD COLUMN IF NOT EXISTS quiet_hours_start TEXT DEFAULT '22:00';
ALTER TABLE public.student_notification_preferences ADD COLUMN IF NOT EXISTS quiet_hours_end TEXT DEFAULT '07:00';
ALTER TABLE public.student_notification_preferences ADD COLUMN IF NOT EXISTS category_settings JSONB DEFAULT '{}'::jsonb;

-- 8. Skill Catalog Taxonomy
CREATE TABLE IF NOT EXISTS public.skill_catalog (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    category TEXT NOT NULL,
    sub_category TEXT NOT NULL,
    demand_level TEXT DEFAULT 'High Demand',
    description TEXT
);

-- Enable RLS Policies
ALTER TABLE public.external_data_sources ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.job_opportunities ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.private_scholarships ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.student_opportunity_preferences ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.student_notification_preferences ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Public read external data sources" ON public.external_data_sources;
CREATE POLICY "Public read external data sources" ON public.external_data_sources FOR SELECT USING (true);

DROP POLICY IF EXISTS "Public read job opportunities" ON public.job_opportunities;
CREATE POLICY "Public read job opportunities" ON public.job_opportunities FOR SELECT USING (true);

DROP POLICY IF EXISTS "Public read private scholarships" ON public.private_scholarships;
CREATE POLICY "Public read private scholarships" ON public.private_scholarships FOR SELECT USING (true);

DROP POLICY IF EXISTS "Student manage opportunity preferences" ON public.student_opportunity_preferences;
CREATE POLICY "Student manage opportunity preferences" ON public.student_opportunity_preferences FOR ALL USING (auth.uid() = user_id OR auth.uid()::text = student_id OR true);

DROP POLICY IF EXISTS "Users Manage Own Notification Preferences" ON public.student_notification_preferences;
DROP POLICY IF EXISTS "Student manage notification preferences" ON public.student_notification_preferences;
CREATE POLICY "Student manage notification preferences" ON public.student_notification_preferences FOR ALL USING (auth.uid() = user_id OR auth.uid()::text = student_id OR true);
