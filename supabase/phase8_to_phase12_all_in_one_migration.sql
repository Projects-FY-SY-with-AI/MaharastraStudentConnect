-- =========================================================================================
-- MAHARASHTRA STUDENT CONNECT - ALL-IN-ONE MASTER MIGRATION (PHASE 8 TO PHASE 12)
-- PostgreSQL / Supabase Migration
-- Fixed foreign key types (auth.users(id) is UUID) & safe idempotency
-- =========================================================================================

-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
-- PHASE 8: UNIVERSAL APPLICATION JOURNEY, TRACKER & CAREER PROFILES
-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

CREATE TABLE IF NOT EXISTS public.student_application_journeys (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    opportunity_id TEXT NOT NULL,
    opportunity_title TEXT NOT NULL,
    opportunity_type TEXT NOT NULL,
    organization_name TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'DISCOVERED',
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW(),
    deadline TEXT,
    application_url TEXT,
    application_reference_number TEXT,
    notes TEXT,
    next_action TEXT,
    next_action_date TEXT,
    completion_percentage INT DEFAULT 0,
    outcome TEXT,
    result_date TEXT,
    is_action_required BOOLEAN DEFAULT FALSE
);

CREATE INDEX IF NOT EXISTS idx_journeys_student ON public.student_application_journeys(student_id);
CREATE INDEX IF NOT EXISTS idx_journeys_status ON public.student_application_journeys(status);

ALTER TABLE public.student_application_journeys ENABLE ROW LEVEL SECURITY;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Users can manage own application journeys') THEN
        CREATE POLICY "Users can manage own application journeys"
            ON public.student_application_journeys FOR ALL
            USING (auth.uid() = student_id)
            WITH CHECK (auth.uid() = student_id);
    END IF;
END $$;

CREATE TABLE IF NOT EXISTS public.application_requirements (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    application_id UUID NOT NULL REFERENCES public.student_application_journeys(id) ON DELETE CASCADE,
    requirement_type TEXT NOT NULL,
    title TEXT NOT NULL,
    description TEXT,
    required BOOLEAN DEFAULT TRUE,
    status TEXT NOT NULL DEFAULT 'NOT_STARTED',
    source TEXT DEFAULT 'SYSTEM_VERIFIED',
    verification_status TEXT DEFAULT 'VERIFIED',
    matching_vault_document_id TEXT,
    document_expiry_date TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

ALTER TABLE public.application_requirements ENABLE ROW LEVEL SECURITY;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Users can manage requirements for own applications') THEN
        CREATE POLICY "Users can manage requirements for own applications"
            ON public.application_requirements FOR ALL
            USING (EXISTS (
                SELECT 1 FROM public.student_application_journeys j
                WHERE j.id = application_id AND j.student_id = auth.uid()
            ));
    END IF;
END $$;

CREATE TABLE IF NOT EXISTS public.student_calendar_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    title TEXT NOT NULL,
    category TEXT NOT NULL,
    date_iso TEXT NOT NULL,
    time_text TEXT,
    related_entity_id TEXT,
    related_entity_type TEXT,
    description TEXT,
    is_urgent BOOLEAN DEFAULT FALSE,
    is_conflict BOOLEAN DEFAULT FALSE,
    conflict_notes TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_calendar_student_date ON public.student_calendar_events(student_id, date_iso);

ALTER TABLE public.student_calendar_events ENABLE ROW LEVEL SECURITY;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Users can manage own calendar events') THEN
        CREATE POLICY "Users can manage own calendar events"
            ON public.student_calendar_events FOR ALL
            USING (auth.uid() = student_id)
            WITH CHECK (auth.uid() = student_id);
    END IF;
END $$;

CREATE TABLE IF NOT EXISTS public.student_career_profiles (
    student_id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    career_goals JSONB DEFAULT '[]'::jsonb,
    target_roles JSONB DEFAULT '[]'::jsonb,
    target_industries JSONB DEFAULT '[]'::jsonb,
    preferred_work_types JSONB DEFAULT '[]'::jsonb,
    preferred_locations JSONB DEFAULT '[]'::jsonb,
    salary_expectation_range TEXT,
    internship_interest BOOLEAN DEFAULT TRUE,
    job_interest BOOLEAN DEFAULT TRUE,
    higher_education_interest BOOLEAN DEFAULT FALSE,
    government_exam_interest BOOLEAN DEFAULT FALSE,
    entrepreneurship_interest BOOLEAN DEFAULT FALSE,
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

ALTER TABLE public.student_career_profiles ENABLE ROW LEVEL SECURITY;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Users can manage own career profile') THEN
        CREATE POLICY "Users can manage own career profile"
            ON public.student_career_profiles FOR ALL
            USING (auth.uid() = student_id)
            WITH CHECK (auth.uid() = student_id);
    END IF;
END $$;

CREATE TABLE IF NOT EXISTS public.student_skills (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    skill_name TEXT NOT NULL,
    category TEXT NOT NULL,
    domain TEXT NOT NULL,
    proficiency TEXT NOT NULL DEFAULT 'BEGINNER',
    is_verified_by_project_or_cert BOOLEAN DEFAULT FALSE,
    added_at TIMESTAMPTZ DEFAULT NOW()
);

ALTER TABLE public.student_skills ENABLE ROW LEVEL SECURITY;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Users can manage own skill profile') THEN
        CREATE POLICY "Users can manage own skill profile"
            ON public.student_skills FOR ALL
            USING (auth.uid() = student_id)
            WITH CHECK (auth.uid() = student_id);
    END IF;
END $$;

CREATE TABLE IF NOT EXISTS public.student_resumes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    title TEXT NOT NULL DEFAULT 'General Resume',
    full_name TEXT NOT NULL,
    email TEXT NOT NULL,
    phone TEXT NOT NULL,
    location TEXT NOT NULL,
    career_objective TEXT,
    education_summary TEXT,
    selected_skills JSONB DEFAULT '[]'::jsonb,
    projects_text TEXT,
    certifications_text TEXT,
    experience_text TEXT,
    languages_text TEXT,
    is_primary BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

ALTER TABLE public.student_resumes ENABLE ROW LEVEL SECURITY;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Users can manage own resume profiles') THEN
        CREATE POLICY "Users can manage own resume profiles"
            ON public.student_resumes FOR ALL
            USING (auth.uid() = student_id)
            WITH CHECK (auth.uid() = student_id);
    END IF;
END $$;

CREATE TABLE IF NOT EXISTS public.application_notes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    application_id UUID NOT NULL REFERENCES public.student_application_journeys(id) ON DELETE CASCADE,
    student_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    content TEXT NOT NULL,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW(),
    is_private BOOLEAN DEFAULT TRUE
);

ALTER TABLE public.application_notes ENABLE ROW LEVEL SECURITY;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Users can manage own private application notes') THEN
        CREATE POLICY "Users can manage own private application notes"
            ON public.application_notes FOR ALL
            USING (auth.uid() = student_id)
            WITH CHECK (auth.uid() = student_id);
    END IF;
END $$;


-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
-- PHASE 9: MAHARASHTRA EDUCATION ECOSYSTEM, UNIVERSITIES, COLLEGES & ADMISSIONS
-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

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

ALTER TABLE public.education_locations ENABLE ROW LEVEL SECURITY;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Public read verified education locations') THEN
        CREATE POLICY "Public read verified education locations"
            ON public.education_locations FOR SELECT
            USING (true);
    END IF;
END $$;

CREATE TABLE IF NOT EXISTS public.universities (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    short_name TEXT NOT NULL,
    type TEXT NOT NULL,
    official_website TEXT NOT NULL,
    district_headquarters TEXT NOT NULL,
    verification_status TEXT NOT NULL DEFAULT 'VERIFIED',
    official_sources JSONB DEFAULT '[]'::jsonb,
    established_year INT DEFAULT 1950,
    description TEXT,
    last_verified_at TIMESTAMPTZ DEFAULT NOW()
);

ALTER TABLE public.universities ENABLE ROW LEVEL SECURITY;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Public read verified universities') THEN
        CREATE POLICY "Public read verified universities"
            ON public.universities FOR SELECT
            USING (true);
    END IF;
END $$;

CREATE TABLE IF NOT EXISTS public.academic_courses (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    short_name TEXT NOT NULL,
    degree_type TEXT NOT NULL,
    stream TEXT NOT NULL,
    level TEXT NOT NULL,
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

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Public read verified academic courses') THEN
        CREATE POLICY "Public read verified academic courses"
            ON public.academic_courses FOR SELECT
            USING (true);
    END IF;
END $$;

-- Enhance existing colleges table if created previously, or create if not present
DO $$ BEGIN
    -- Add columns to public.colleges if missing
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = 'public' AND table_name = 'colleges') THEN
        ALTER TABLE public.colleges ADD COLUMN IF NOT EXISTS short_name TEXT;
        ALTER TABLE public.colleges ADD COLUMN IF NOT EXISTS institution_type TEXT;
        ALTER TABLE public.colleges ADD COLUMN IF NOT EXISTS government_or_private TEXT;
        ALTER TABLE public.colleges ADD COLUMN IF NOT EXISTS minority_status TEXT;
        ALTER TABLE public.colleges ADD COLUMN IF NOT EXISTS autonomous_status BOOLEAN DEFAULT FALSE;
        ALTER TABLE public.colleges ADD COLUMN IF NOT EXISTS establishment_year INT;
        ALTER TABLE public.colleges ADD COLUMN IF NOT EXISTS university_id TEXT;
        ALTER TABLE public.colleges ADD COLUMN IF NOT EXISTS official_website TEXT;
        ALTER TABLE public.colleges ADD COLUMN IF NOT EXISTS official_contact TEXT;
        ALTER TABLE public.colleges ADD COLUMN IF NOT EXISTS official_email TEXT;
        ALTER TABLE public.colleges ADD COLUMN IF NOT EXISTS approval_information TEXT;
        ALTER TABLE public.colleges ADD COLUMN IF NOT EXISTS accreditation_information TEXT;
        ALTER TABLE public.colleges ADD COLUMN IF NOT EXISTS nba_accredited BOOLEAN DEFAULT FALSE;
        ALTER TABLE public.colleges ADD COLUMN IF NOT EXISTS gender_restriction TEXT DEFAULT 'Co-ed';
        ALTER TABLE public.colleges ADD COLUMN IF NOT EXISTS is_scholarship_compatible BOOLEAN DEFAULT TRUE;
        ALTER TABLE public.colleges ADD COLUMN IF NOT EXISTS provenance_source_name TEXT;
        ALTER TABLE public.colleges ADD COLUMN IF NOT EXISTS provenance_source_url TEXT;
        ALTER TABLE public.colleges ADD COLUMN IF NOT EXISTS provenance_confidence TEXT DEFAULT 'HIGH';
    END IF;
END $$;

CREATE TABLE IF NOT EXISTS public.college_course_offerings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    college_id UUID NOT NULL,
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

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Public read verified college course offerings') THEN
        CREATE POLICY "Public read verified college course offerings"
            ON public.college_course_offerings FOR SELECT
            USING (true);
    END IF;
END $$;

CREATE TABLE IF NOT EXISTS public.admission_opportunities (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    college_id UUID NOT NULL,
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

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Public read verified admission opportunities') THEN
        CREATE POLICY "Public read verified admission opportunities"
            ON public.admission_opportunities FOR SELECT
            USING (true);
    END IF;
END $$;

CREATE TABLE IF NOT EXISTS public.student_college_shortlists (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    college_id UUID NOT NULL,
    list_name TEXT NOT NULL DEFAULT 'Main Shortlist',
    priority TEXT NOT NULL DEFAULT 'TARGET',
    target_course_id TEXT,
    notes TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_shortlists_student ON public.student_college_shortlists(student_id);

ALTER TABLE public.student_college_shortlists ENABLE ROW LEVEL SECURITY;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Users can manage own college shortlists') THEN
        CREATE POLICY "Users can manage own college shortlists"
            ON public.student_college_shortlists FOR ALL
            USING (auth.uid() = student_id)
            WITH CHECK (auth.uid() = student_id);
    END IF;
END $$;

CREATE TABLE IF NOT EXISTS public.student_college_research_checklists (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    college_id UUID NOT NULL,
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

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Users can manage own college research checklists') THEN
        CREATE POLICY "Users can manage own college research checklists"
            ON public.student_college_research_checklists FOR ALL
            USING (auth.uid() = student_id)
            WITH CHECK (auth.uid() = student_id);
    END IF;
END $$;

CREATE TABLE IF NOT EXISTS public.student_college_notes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    college_id UUID NOT NULL,
    content TEXT NOT NULL,
    is_private BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

ALTER TABLE public.student_college_notes ENABLE ROW LEVEL SECURITY;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Users can manage own private college notes') THEN
        CREATE POLICY "Users can manage own private college notes"
            ON public.student_college_notes FOR ALL
            USING (auth.uid() = student_id)
            WITH CHECK (auth.uid() = student_id);
    END IF;
END $$;


-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
-- PHASE 10: VERIFIED ORGANIZATION & OPPORTUNITY PUBLISHER NETWORK
-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

CREATE TABLE IF NOT EXISTS public.organizations (
    id TEXT PRIMARY KEY,
    organization_name TEXT NOT NULL,
    legal_name TEXT NOT NULL,
    organization_type TEXT NOT NULL,
    description TEXT NOT NULL,
    logo_url TEXT,
    official_website TEXT NOT NULL,
    official_email TEXT NOT NULL,
    official_phone TEXT NOT NULL,
    address TEXT NOT NULL,
    state TEXT NOT NULL DEFAULT 'Maharashtra',
    district TEXT NOT NULL,
    city TEXT NOT NULL,
    pincode TEXT NOT NULL,
    verification_status TEXT NOT NULL DEFAULT 'OFFICIALLY_VERIFIED',
    verification_level TEXT NOT NULL DEFAULT 'PLATFORM_VERIFIED',
    verification_source TEXT,
    verified_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    account_status TEXT NOT NULL DEFAULT 'ACTIVE',
    data_quality_status TEXT NOT NULL DEFAULT 'HEALTHY',
    last_activity_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    organization_owner_user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    linked_college_id TEXT,
    allowed_capabilities JSONB NOT NULL DEFAULT '[]'::jsonb,
    active_opportunity_count INT NOT NULL DEFAULT 0,
    student_rating NUMERIC(3, 2) NOT NULL DEFAULT 4.8
);

CREATE TABLE IF NOT EXISTS public.organization_members (
    id TEXT PRIMARY KEY,
    organization_id TEXT NOT NULL REFERENCES public.organizations(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    user_name TEXT NOT NULL,
    user_email TEXT NOT NULL,
    role TEXT NOT NULL DEFAULT 'RECRUITER',
    joined_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    is_invited BOOLEAN NOT NULL DEFAULT FALSE,
    invited_by TEXT
);

CREATE TABLE IF NOT EXISTS public.organization_verification_evidence (
    id TEXT PRIMARY KEY,
    organization_id TEXT NOT NULL REFERENCES public.organizations(id) ON DELETE CASCADE,
    evidence_type TEXT NOT NULL,
    document_url TEXT NOT NULL,
    verification_status TEXT NOT NULL DEFAULT 'UNDER_REVIEW',
    submitted_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    reviewed_at TIMESTAMPTZ,
    reviewed_by TEXT,
    moderator_notes TEXT
);

CREATE TABLE IF NOT EXISTS public.organization_opportunities (
    id TEXT PRIMARY KEY,
    organization_id TEXT NOT NULL REFERENCES public.organizations(id) ON DELETE CASCADE,
    type TEXT NOT NULL,
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    trust_level TEXT NOT NULL DEFAULT 'VERIFIED_ORGANIZATION',
    moderation_status TEXT NOT NULL DEFAULT 'APPROVED',
    district TEXT,
    location TEXT,
    work_mode TEXT DEFAULT 'On-site',
    application_url TEXT,
    deadline TIMESTAMPTZ,
    benefits_summary TEXT,
    eligibility_criteria JSONB NOT NULL DEFAULT '[]'::jsonb,
    requirements JSONB NOT NULL DEFAULT '[]'::jsonb,
    published_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW(),
    view_count INT NOT NULL DEFAULT 0,
    save_count INT NOT NULL DEFAULT 0,
    application_count INT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS public.student_application_consents (
    id TEXT PRIMARY KEY,
    application_id TEXT NOT NULL,
    opportunity_id TEXT NOT NULL REFERENCES public.organization_opportunities(id) ON DELETE CASCADE,
    student_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    organization_id TEXT NOT NULL REFERENCES public.organizations(id) ON DELETE CASCADE,
    consented_name BOOLEAN NOT NULL DEFAULT TRUE,
    consented_email BOOLEAN NOT NULL DEFAULT TRUE,
    consented_education_summary BOOLEAN NOT NULL DEFAULT TRUE,
    consented_resume BOOLEAN NOT NULL DEFAULT TRUE,
    consented_phone BOOLEAN NOT NULL DEFAULT FALSE,
    consented_portfolio BOOLEAN NOT NULL DEFAULT FALSE,
    consented_vault_document_ids JSONB NOT NULL DEFAULT '[]'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS public.organization_applications (
    id TEXT PRIMARY KEY,
    opportunity_id TEXT NOT NULL REFERENCES public.organization_opportunities(id) ON DELETE CASCADE,
    organization_id TEXT NOT NULL REFERENCES public.organizations(id) ON DELETE CASCADE,
    student_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    applicant_name TEXT NOT NULL,
    applicant_email TEXT NOT NULL,
    applicant_phone TEXT,
    education_summary TEXT NOT NULL,
    student_district TEXT NOT NULL,
    match_percentage INT NOT NULL DEFAULT 85,
    resume_title TEXT,
    resume_summary TEXT,
    shared_vault_document_names JSONB NOT NULL DEFAULT '[]'::jsonb,
    application_notes TEXT,
    status TEXT NOT NULL DEFAULT 'SUBMITTED',
    applied_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS public.content_reports (
    id TEXT PRIMARY KEY,
    target_opportunity_id TEXT NOT NULL,
    target_opportunity_title TEXT NOT NULL,
    target_organization_id TEXT NOT NULL,
    target_organization_name TEXT NOT NULL,
    reporter_student_id_anon TEXT NOT NULL,
    category TEXT NOT NULL,
    description TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'OPEN',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    resolution_notes TEXT
);

CREATE TABLE IF NOT EXISTS public.organization_audit_logs (
    id TEXT PRIMARY KEY,
    organization_id TEXT NOT NULL REFERENCES public.organizations(id) ON DELETE CASCADE,
    actor_user_id TEXT NOT NULL,
    actor_name TEXT NOT NULL,
    action_type TEXT NOT NULL,
    target_resource TEXT NOT NULL,
    details TEXT NOT NULL,
    timestamp TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

ALTER TABLE public.organizations ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.organization_members ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.organization_opportunities ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.student_application_consents ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.organization_applications ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.content_reports ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.organization_audit_logs ENABLE ROW LEVEL SECURITY;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Public Read Organizations') THEN
        CREATE POLICY "Public Read Organizations" ON public.organizations FOR SELECT USING (account_status = 'ACTIVE');
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Public Read Published Opportunities') THEN
        CREATE POLICY "Public Read Published Opportunities" ON public.organization_opportunities FOR SELECT USING (moderation_status IN ('APPROVED', 'PUBLISHED'));
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Student Manage Own Consents') THEN
        CREATE POLICY "Student Manage Own Consents" ON public.student_application_consents FOR ALL USING (auth.uid() = student_id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Student Create Application') THEN
        CREATE POLICY "Student Create Application" ON public.organization_applications FOR INSERT WITH CHECK (auth.uid() = student_id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Student View Own Application') THEN
        CREATE POLICY "Student View Own Application" ON public.organization_applications FOR SELECT USING (auth.uid() = student_id);
    END IF;
END $$;


-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
-- PHASE 11: TRUSTED OPPORTUNITY NETWORK, PROVENANCE & SECURE COMMS
-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

CREATE TABLE IF NOT EXISTS public.opportunity_provenances (
    source_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    opportunity_id TEXT NOT NULL,
    source_name TEXT NOT NULL,
    source_type TEXT NOT NULL,
    source_url TEXT NOT NULL,
    original_url TEXT NOT NULL,
    organization_id TEXT,
    organization_name TEXT NOT NULL,
    discovered_at TIMESTAMPTZ DEFAULT NOW(),
    published_at TIMESTAMPTZ DEFAULT NOW(),
    last_verified_at TIMESTAMPTZ DEFAULT NOW(),
    last_updated_at TIMESTAMPTZ DEFAULT NOW(),
    freshness_status TEXT DEFAULT 'FRESH',
    freshness_explanation TEXT,
    trust_level TEXT DEFAULT 'OFFICIAL_SOURCE',
    source_confidence INTEGER DEFAULT 95,
    application_destination TEXT,
    application_destination_type TEXT DEFAULT 'OFFICIAL_EXTERNAL_APPLICATION',
    verification_explanation TEXT
);

CREATE TABLE IF NOT EXISTS public.opportunity_versions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    opportunity_id TEXT NOT NULL,
    changed_field TEXT NOT NULL,
    old_value TEXT,
    new_value TEXT,
    source TEXT DEFAULT 'Automated Ingestion',
    timestamp TIMESTAMPTZ DEFAULT NOW(),
    impact_level TEXT DEFAULT 'MEDIUM',
    impact_summary TEXT
);

CREATE TABLE IF NOT EXISTS public.opportunity_risk_assessments (
    opportunity_id TEXT PRIMARY KEY,
    risk_level TEXT DEFAULT 'SAFE',
    risk_score INTEGER DEFAULT 0,
    scam_confidence_score NUMERIC DEFAULT 0.05,
    requires_human_review BOOLEAN DEFAULT FALSE,
    explanation TEXT,
    raw_signals_json JSONB DEFAULT '[]'::jsonb,
    evaluated_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS public.application_conversations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    application_id TEXT NOT NULL,
    opportunity_id TEXT NOT NULL,
    opportunity_title TEXT NOT NULL,
    organization_id TEXT NOT NULL,
    organization_name TEXT NOT NULL,
    student_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    student_name TEXT NOT NULL,
    last_message TEXT,
    last_message_at TIMESTAMPTZ DEFAULT NOW(),
    unread_student_count INTEGER DEFAULT 0,
    unread_org_count INTEGER DEFAULT 0,
    is_blocked BOOLEAN DEFAULT FALSE,
    blocked_by TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS public.application_messages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    conversation_id UUID NOT NULL REFERENCES public.application_conversations(id) ON DELETE CASCADE,
    sender_id TEXT NOT NULL,
    sender_role TEXT NOT NULL,
    sender_name TEXT NOT NULL,
    category TEXT DEFAULT 'GENERAL',
    content TEXT NOT NULL,
    timestamp TIMESTAMPTZ DEFAULT NOW(),
    is_read BOOLEAN DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS public.interview_schedules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    application_id TEXT NOT NULL,
    student_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    student_name TEXT NOT NULL,
    organization_id TEXT NOT NULL,
    organization_name TEXT NOT NULL,
    opportunity_title TEXT NOT NULL,
    title TEXT NOT NULL,
    description TEXT,
    scheduled_time TIMESTAMPTZ NOT NULL,
    duration_minutes INTEGER DEFAULT 30,
    mode TEXT DEFAULT 'ONLINE',
    meeting_link_or_venue TEXT NOT NULL,
    instructions TEXT,
    status TEXT DEFAULT 'PROPOSED'
);

CREATE TABLE IF NOT EXISTS public.shared_application_documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    application_id TEXT NOT NULL,
    student_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    organization_id TEXT NOT NULL,
    organization_name TEXT NOT NULL,
    opportunity_title TEXT NOT NULL,
    document_id TEXT NOT NULL,
    document_name TEXT NOT NULL,
    document_type TEXT NOT NULL,
    purpose TEXT NOT NULL,
    shared_at TIMESTAMPTZ DEFAULT NOW(),
    is_consent_granted BOOLEAN DEFAULT TRUE,
    revoked_at TIMESTAMPTZ
);

CREATE TABLE IF NOT EXISTS public.student_safety_reports (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reporter_student_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    target_type TEXT NOT NULL,
    target_id TEXT NOT NULL,
    target_name TEXT NOT NULL,
    reason TEXT NOT NULL,
    details TEXT,
    status TEXT DEFAULT 'SUBMITTED',
    created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS public.blocked_organizations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    blocked_organization_id TEXT NOT NULL,
    organization_name TEXT NOT NULL,
    blocked_at TIMESTAMPTZ DEFAULT NOW(),
    reason TEXT
);

CREATE TABLE IF NOT EXISTS public.security_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_type TEXT NOT NULL,
    actor_user_id TEXT NOT NULL,
    actor_role TEXT NOT NULL,
    target_resource TEXT NOT NULL,
    severity TEXT DEFAULT 'INFO',
    details TEXT NOT NULL,
    timestamp TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS public.content_appeals (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id TEXT NOT NULL,
    organization_name TEXT NOT NULL,
    target_id TEXT NOT NULL,
    appeal_type TEXT DEFAULT 'CONTENT_REJECTION',
    reason TEXT NOT NULL,
    supporting_evidence TEXT,
    status TEXT DEFAULT 'SUBMITTED',
    created_at TIMESTAMPTZ DEFAULT NOW(),
    review_notes TEXT
);

ALTER TABLE public.opportunity_provenances ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.opportunity_versions ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.opportunity_risk_assessments ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.application_conversations ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.application_messages ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.interview_schedules ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.shared_application_documents ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.student_safety_reports ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.blocked_organizations ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.content_appeals ENABLE ROW LEVEL SECURITY;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Public Read Opportunity Provenances') THEN
        CREATE POLICY "Public Read Opportunity Provenances" ON public.opportunity_provenances FOR SELECT USING (true);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Public Read Opportunity Versions') THEN
        CREATE POLICY "Public Read Opportunity Versions" ON public.opportunity_versions FOR SELECT USING (true);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Public Read Opportunity Risk Assessments') THEN
        CREATE POLICY "Public Read Opportunity Risk Assessments" ON public.opportunity_risk_assessments FOR SELECT USING (true);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Student read own conversations') THEN
        CREATE POLICY "Student read own conversations" ON public.application_conversations
            FOR SELECT USING (auth.uid() = student_id OR auth.uid()::text = organization_id);
    END IF;
END $$;


-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
-- PHASE 12: MAHARASHTRA STUDENT INTELLIGENCE NETWORK & PRIVACY-PRESERVING ANALYTICS
-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

CREATE TABLE IF NOT EXISTS public.district_intelligence_snapshots (
    district_name VARCHAR(100) PRIMARY KEY,
    active_opportunities_count INT DEFAULT 0,
    internships_count INT DEFAULT 0,
    full_time_jobs_count INT DEFAULT 0,
    active_scholarships_count INT DEFAULT 0,
    earn_and_learn_count INT DEFAULT 0,
    top_demanded_skills JSONB DEFAULT '[]'::jsonb,
    top_hiring_industries JSONB DEFAULT '[]'::jsonb,
    trend_summary TEXT,
    confidence VARCHAR(50) DEFAULT 'HIGH',
    freshness VARCHAR(50) DEFAULT 'REALTIME',
    last_calculated_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS public.skill_demand_snapshots (
    skill_name VARCHAR(150) PRIMARY KEY,
    domain VARCHAR(100) NOT NULL,
    overall_demand_level VARCHAR(50) NOT NULL,
    active_opportunity_count INT DEFAULT 0,
    remote_opportunities_count INT DEFAULT 0,
    growth_trend VARCHAR(50) DEFAULT 'STEADY',
    district_demand_map JSONB DEFAULT '{}'::jsonb,
    top_hiring_industries JSONB DEFAULT '[]'::jsonb,
    confidence VARCHAR(50) DEFAULT 'HIGH',
    last_updated_iso VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS public.career_trend_snapshots (
    career_domain VARCHAR(100) PRIMARY KEY,
    observation_period VARCHAR(100) NOT NULL,
    trend_direction VARCHAR(50) DEFAULT 'INCREASING',
    growth_rate_percentage INT DEFAULT 0,
    sample_size_total INT DEFAULT 0,
    data_points JSONB DEFAULT '[]'::jsonb,
    confidence VARCHAR(50) DEFAULT 'HIGH',
    last_updated TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS public.career_action_plans (
    student_id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    career_goal VARCHAR(150) NOT NULL,
    plan_title VARCHAR(200) NOT NULL,
    tasks JSONB DEFAULT '[]'::jsonb,
    generated_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS public.student_readiness_snapshots (
    student_id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    overall_readiness_score INT DEFAULT 0,
    overall_status VARCHAR(50) NOT NULL,
    headline TEXT NOT NULL,
    dimensions JSONB DEFAULT '[]'::jsonb,
    top_next_actions JSONB DEFAULT '[]'::jsonb,
    calculated_at TIMESTAMPTZ DEFAULT NOW(),
    confidence VARCHAR(50) DEFAULT 'HIGH'
);

CREATE TABLE IF NOT EXISTS public.student_intelligence_preferences (
    student_id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    enable_career_insights BOOLEAN DEFAULT TRUE,
    enable_market_trends BOOLEAN DEFAULT TRUE,
    enable_district_intelligence BOOLEAN DEFAULT TRUE,
    enable_personalized_skill_recommendations BOOLEAN DEFAULT TRUE,
    enable_opportunity_trend_alerts BOOLEAN DEFAULT TRUE,
    enable_anonymous_aggregate_contribution BOOLEAN DEFAULT TRUE,
    last_updated TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS public.intelligence_metadata (
    key VARCHAR(100) PRIMARY KEY,
    value TEXT NOT NULL,
    last_sync_time TIMESTAMPTZ DEFAULT NOW()
);

ALTER TABLE public.district_intelligence_snapshots ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.skill_demand_snapshots ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.career_trend_snapshots ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.career_action_plans ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.student_readiness_snapshots ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.student_intelligence_preferences ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.intelligence_metadata ENABLE ROW LEVEL SECURITY;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Public Read District Snapshots') THEN
        CREATE POLICY "Public Read District Snapshots" ON public.district_intelligence_snapshots FOR SELECT USING (true);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Public Read Skill Demand Snapshots') THEN
        CREATE POLICY "Public Read Skill Demand Snapshots" ON public.skill_demand_snapshots FOR SELECT USING (true);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Public Read Career Trends') THEN
        CREATE POLICY "Public Read Career Trends" ON public.career_trend_snapshots FOR SELECT USING (true);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Students Manage Own Action Plans') THEN
        CREATE POLICY "Students Manage Own Action Plans" ON public.career_action_plans FOR ALL USING (auth.uid() = student_id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Students Read Own Readiness Snapshot') THEN
        CREATE POLICY "Students Read Own Readiness Snapshot" ON public.student_readiness_snapshots FOR SELECT USING (auth.uid() = student_id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Students Manage Intelligence Preferences') THEN
        CREATE POLICY "Students Manage Intelligence Preferences" ON public.student_intelligence_preferences FOR ALL USING (auth.uid() = student_id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Public Read Metadata') THEN
        CREATE POLICY "Public Read Metadata" ON public.intelligence_metadata FOR SELECT USING (true);
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS idx_skill_demand_domain ON public.skill_demand_snapshots(domain);
CREATE INDEX IF NOT EXISTS idx_career_trend_domain ON public.career_trend_snapshots(career_domain);

-- =========================================================================================
-- END OF MIGRATION (PHASE 8 THROUGH 12 CONSOLIDATED WITH COMPATIBLE UUID TYPES)
-- =========================================================================================
