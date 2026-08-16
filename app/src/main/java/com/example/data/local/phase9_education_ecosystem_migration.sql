-- ====================================================================
-- MAHARASHTRA STUDENT CONNECT - PHASE 9 SUPABASE DATABASE MIGRATION
-- MAHARASHTRA EDUCATION ECOSYSTEM & VERIFIED COLLEGE INTELLIGENCE NETWORK
-- ====================================================================

-- 1. EDUCATION LOCATIONS TABLE (Normalized Hierarchy)
CREATE TABLE IF NOT EXISTS public.education_locations (
    id TEXT PRIMARY KEY,
    state TEXT NOT NULL DEFAULT 'Maharashtra',
    district TEXT NOT NULL,
    taluka TEXT NOT NULL,
    city TEXT,
    locality TEXT,
    pincode TEXT,
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_edu_loc_district ON public.education_locations(district);
CREATE INDEX IF NOT EXISTS idx_edu_loc_taluka ON public.education_locations(taluka);

-- Public read for verified education hierarchy
ALTER TABLE public.education_locations ENABLE ROW LEVEL SECURITY;
CREATE POLICY "Public read verified education locations"
    ON public.education_locations FOR SELECT
    USING (true);

-- 2. UNIVERSITIES TABLE
CREATE TABLE IF NOT EXISTS public.universities (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    short_name TEXT NOT NULL,
    type TEXT NOT NULL, -- STATE_PUBLIC, DEEMED, CENTRAL, PRIVATE, AUTONOMOUS_BOARD
    official_website TEXT NOT NULL,
    district_headquarters TEXT NOT NULL,
    verification_status TEXT NOT NULL DEFAULT 'VERIFIED',
    official_sources JSONB DEFAULT '[]'::jsonb,
    established_year INT DEFAULT 1950,
    description TEXT,
    last_verified_at TIMESTAMPTZ DEFAULT NOW()
);

ALTER TABLE public.universities ENABLE ROW LEVEL SECURITY;
CREATE POLICY "Public read verified universities"
    ON public.universities FOR SELECT
    USING (true);

-- 3. ACADEMIC COURSES MASTER TABLE
CREATE TABLE IF NOT EXISTS public.academic_courses (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    short_name TEXT NOT NULL,
    degree_type TEXT NOT NULL, -- B.Sc, B.Tech, Diploma, B.Com, M.Sc, etc.
    stream TEXT NOT NULL,
    level TEXT NOT NULL, -- Certificate, Diploma, Undergraduate, Postgraduate, Doctoral
    duration TEXT NOT NULL,
    eligibility_summary TEXT NOT NULL,
    department TEXT NOT NULL,
    official_source_url TEXT NOT NULL,
    verification_status TEXT DEFAULT 'VERIFIED',
    career_prospects JSONB DEFAULT '[]'::jsonb,
    key_subjects JSONB DEFAULT '[]'::jsonb,
    last_verified_at TIMESTAMPTZ DEFAULT NOW()
);

ALTER TABLE public.academic_courses ENABLE ROW LEVEL SECURITY;
CREATE POLICY "Public read verified academic courses"
    ON public.academic_courses FOR SELECT
    USING (true);

-- 4. COLLEGES MASTER DATA TABLE
CREATE TABLE IF NOT EXISTS public.colleges (
    id TEXT PRIMARY KEY,
    official_name TEXT NOT NULL,
    short_name TEXT NOT NULL,
    institution_type TEXT NOT NULL,
    college_type TEXT NOT NULL,
    government_or_private TEXT NOT NULL,
    minority_status TEXT,
    autonomous_status BOOLEAN DEFAULT FALSE,
    establishment_year INT,
    address TEXT NOT NULL,
    district TEXT NOT NULL,
    taluka TEXT NOT NULL,
    city TEXT,
    pincode TEXT,
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    university_id TEXT REFERENCES public.universities(id) ON DELETE SET NULL,
    official_website TEXT NOT NULL,
    official_contact TEXT,
    official_email TEXT,
    approval_information TEXT,
    accreditation_information TEXT,
    naac_grade TEXT,
    nba_accredited BOOLEAN DEFAULT FALSE,
    hostel_available BOOLEAN DEFAULT TRUE,
    gender_restriction TEXT DEFAULT 'Co-ed',
    is_scholarship_compatible BOOLEAN DEFAULT TRUE,
    last_verified_at TIMESTAMPTZ DEFAULT NOW(),
    verification_status TEXT DEFAULT 'VERIFIED',
    provenance_source_name TEXT,
    provenance_source_url TEXT,
    provenance_confidence TEXT DEFAULT 'HIGH'
);

CREATE INDEX IF NOT EXISTS idx_colleges_district ON public.colleges(district);
CREATE INDEX IF NOT EXISTS idx_colleges_university ON public.colleges(university_id);
CREATE INDEX IF NOT EXISTS idx_colleges_type ON public.colleges(institution_type);

ALTER TABLE public.colleges ENABLE ROW LEVEL SECURITY;
CREATE POLICY "Public read verified colleges"
    ON public.colleges FOR SELECT
    USING (true);

-- 5. COLLEGE COURSE OFFERINGS TABLE
CREATE TABLE IF NOT EXISTS public.college_course_offerings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    college_id TEXT NOT NULL REFERENCES public.colleges(id) ON DELETE CASCADE,
    course_id TEXT NOT NULL REFERENCES public.academic_courses(id) ON DELETE CASCADE,
    department_name TEXT NOT NULL,
    academic_year TEXT NOT NULL DEFAULT '2026-2027',
    availability_status TEXT NOT NULL DEFAULT 'Open for Admission',
    verified_fees_per_year TEXT,
    fee_source_url TEXT,
    fee_last_verified_date TEXT,
    intake_capacity INT,
    eligibility_rule_text TEXT,
    admission_mode TEXT,
    official_syllabus_url TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_offerings_college ON public.college_course_offerings(college_id);
CREATE INDEX IF NOT EXISTS idx_offerings_course ON public.college_course_offerings(course_id);

ALTER TABLE public.college_course_offerings ENABLE ROW LEVEL SECURITY;
CREATE POLICY "Public read verified college course offerings"
    ON public.college_course_offerings FOR SELECT
    USING (true);

-- 6. ADMISSION OPPORTUNITIES & NOTICES TABLE
CREATE TABLE IF NOT EXISTS public.admission_opportunities (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    college_id TEXT NOT NULL REFERENCES public.colleges(id) ON DELETE CASCADE,
    title TEXT NOT NULL,
    degree_level TEXT NOT NULL,
    academic_year TEXT NOT NULL DEFAULT '2026-2027',
    start_date TEXT,
    deadline_date TEXT,
    cap_round_stage TEXT,
    entrance_requirement TEXT,
    required_documents JSONB DEFAULT '[]'::jsonb,
    official_application_link TEXT NOT NULL,
    seat_intake_verified BOOLEAN DEFAULT TRUE,
    source_name TEXT NOT NULL,
    last_verified_date TEXT,
    is_urgent BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

ALTER TABLE public.admission_opportunities ENABLE ROW LEVEL SECURITY;
CREATE POLICY "Public read verified admission opportunities"
    ON public.admission_opportunities FOR SELECT
    USING (true);

-- 7. STUDENT COLLEGE SHORTLISTS & ITEMS TABLE (User-Scoped & Private)
CREATE TABLE IF NOT EXISTS public.student_college_shortlists (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id TEXT NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    college_id TEXT NOT NULL REFERENCES public.colleges(id) ON DELETE CASCADE,
    list_name TEXT NOT NULL DEFAULT 'Main Shortlist',
    priority TEXT NOT NULL DEFAULT 'TARGET', -- DREAM, TARGET, SAFE, INTERESTED, COMPARING
    target_course_id TEXT,
    notes TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_shortlists_student ON public.student_college_shortlists(student_id);

ALTER TABLE public.student_college_shortlists ENABLE ROW LEVEL SECURITY;
CREATE POLICY "Users can manage own college shortlists"
    ON public.student_college_shortlists FOR ALL
    USING (auth.uid()::text = student_id)
    WITH CHECK (auth.uid()::text = student_id);

-- 8. STUDENT COLLEGE RESEARCH PROGRESS CHECKLIST TABLE (User-Scoped & Private)
CREATE TABLE IF NOT EXISTS public.student_college_research_checklists (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id TEXT NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    college_id TEXT NOT NULL REFERENCES public.colleges(id) ON DELETE CASCADE,
    checked_courses BOOLEAN DEFAULT FALSE,
    checked_eligibility BOOLEAN DEFAULT FALSE,
    checked_fees BOOLEAN DEFAULT FALSE,
    checked_admission_dates BOOLEAN DEFAULT FALSE,
    checked_hostel BOOLEAN DEFAULT FALSE,
    visited_official_website BOOLEAN DEFAULT FALSE,
    added_to_shortlist BOOLEAN DEFAULT FALSE,
    private_notes TEXT,
    updated_at TIMESTAMPTZ DEFAULT NOW(),
    UNIQUE (student_id, college_id)
);

ALTER TABLE public.student_college_research_checklists ENABLE ROW LEVEL SECURITY;
CREATE POLICY "Users can manage own college research checklists"
    ON public.student_college_research_checklists FOR ALL
    USING (auth.uid()::text = student_id)
    WITH CHECK (auth.uid()::text = student_id);

-- 9. STUDENT PRIVATE COLLEGE NOTES TABLE (User-Scoped & Private)
CREATE TABLE IF NOT EXISTS public.student_college_notes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id TEXT NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    college_id TEXT NOT NULL REFERENCES public.colleges(id) ON DELETE CASCADE,
    content TEXT NOT NULL,
    is_private BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

ALTER TABLE public.student_college_notes ENABLE ROW LEVEL SECURITY;
CREATE POLICY "Users can manage own private college notes"
    ON public.student_college_notes FOR ALL
    USING (auth.uid()::text = student_id)
    WITH CHECK (auth.uid()::text = student_id);
