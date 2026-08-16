-- ====================================================================
-- MAHARASHTRA STUDENT CONNECT - PHASE 8 SUPABASE DATABASE MIGRATION
-- UNIVERSAL STUDENT JOURNEY, APPLICATION TRACKER & CAREER INTELLIGENCE
-- ====================================================================

-- 1. UNIVERSAL APPLICATION JOURNEYS TABLE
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

-- 2. DYNAMIC APPLICATION REQUIREMENTS TABLE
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

-- 3. UNIFIED STUDENT CALENDAR EVENTS TABLE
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

-- 4. STUDENT CAREER PROFILES TABLE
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

-- 5. EXPANDED STUDENT SKILLS TAXONOMY PROFILE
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

-- 6. STUDENT RESUME PROFILES & VERSIONS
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

-- 7. PRIVATE APPLICATION NOTES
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
