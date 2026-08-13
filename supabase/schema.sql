-- ==============================================================================
-- MAHARASHTRA STUDENT CONNECT (MSC) - SUPABASE POSTGRESQL SCHEMA
-- ==============================================================================

-- Enable required extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pg_trgm";

-- ------------------------------------------------------------------------------
-- Custom ENUM Types
-- ------------------------------------------------------------------------------
CREATE TYPE user_role_enum AS ENUM ('STUDENT', 'COLLEGE_REP', 'EMPLOYER', 'MODERATOR', 'ADMIN');
CREATE TYPE verification_status_enum AS ENUM ('VERIFIED', 'NEEDS_VERIFICATION', 'COMMUNITY_REPORTED', 'ESTIMATED');
CREATE TYPE opportunity_status_enum AS ENUM ('DRAFT', 'PENDING_REVIEW', 'PUBLISHED', 'REJECTED', 'EXPIRED');
CREATE TYPE document_status_enum AS ENUM ('MISSING', 'UPLOADED', 'NEEDS_REVIEW', 'EXPIRED', 'VERIFIED');
CREATE TYPE notification_type_enum AS ENUM ('SCHOLARSHIP_DEADLINE', 'OPPORTUNITY_NEW', 'APPLICATION_UPDATE', 'PROFILE_COMPLETION', 'SYSTEM_ALERT');

-- ------------------------------------------------------------------------------
-- 1. Student Profiles Table
-- Linked directly to Supabase Auth Users (auth.users)
-- ------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.student_profiles (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    full_name TEXT NOT NULL,
    email TEXT UNIQUE NOT NULL,
    phone_number TEXT,
    category TEXT DEFAULT 'EWS', -- General, SC, ST, OBC, EWS, VJNT, SBC
    family_income_range TEXT DEFAULT '₹1.5L - ₹2.5L', -- e.g. Below 1L, 1.5L - 2.5L, 2.5L - 8L, Above 8L
    district TEXT NOT NULL DEFAULT 'Pune',
    taluka TEXT NOT NULL DEFAULT 'Haveli (Pune City)',
    state TEXT NOT NULL DEFAULT 'Maharashtra',
    is_maharashtra_domicile BOOLEAN NOT NULL DEFAULT TRUE,
    current_course TEXT DEFAULT 'B.Sc Computer Science',
    current_college TEXT DEFAULT 'Fergusson College (Autonomous), Pune',
    cgpa_or_percentage TEXT DEFAULT '8.8 CGPA',
    passing_year INT DEFAULT 2026,
    career_goal TEXT DEFAULT 'Cybersecurity Analyst',
    skills TEXT[] DEFAULT ARRAY['Linux Administration', 'Python', 'Networking Basics', 'SQL'],
    verified_documents_count INT DEFAULT 2,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ------------------------------------------------------------------------------
-- 2. Scholarships Table
-- State (MahaDBT) and Private Higher Education Schemes
-- ------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.scholarships (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name TEXT NOT NULL,
    provider TEXT NOT NULL,
    description TEXT NOT NULL,
    amount_benefit TEXT NOT NULL,
    category_tag TEXT NOT NULL, -- ALL, EWS/General, SC/ST, OBC, Female Students
    max_income TEXT NOT NULL DEFAULT 'Up to ₹8,000,000/year',
    deadline TEXT NOT NULL,
    application_link TEXT NOT NULL DEFAULT 'https://mahadbt.maharashtra.gov.in',
    match_percentage INT DEFAULT 90,
    verification_status verification_status_enum DEFAULT 'VERIFIED',
    required_documents TEXT[] DEFAULT ARRAY['Maharashtra Domicile Certificate', 'Family Income Certificate', 'Current Year Fee Receipt'],
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ------------------------------------------------------------------------------
-- 3. Colleges Table
-- Accredited Higher Education Institutions across Maharashtra
-- ------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.colleges (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name TEXT NOT NULL,
    district TEXT NOT NULL,
    taluka TEXT,
    college_type TEXT NOT NULL, -- Autonomous, Government, Aided, Private
    naac_grade TEXT DEFAULT 'A++',
    nirf_rank TEXT DEFAULT '#73',
    rating NUMERIC(2, 1) DEFAULT 4.8,
    fees_range TEXT DEFAULT '₹15,000 - ₹45,000 / yr',
    courses_offered TEXT[] DEFAULT ARRAY['B.Sc Computer Science', 'B.Tech IT', 'MCA', 'M.Sc Data Science'],
    placement_rate TEXT DEFAULT '88% Placed',
    hostel_facility BOOLEAN DEFAULT TRUE,
    address TEXT,
    verification_status verification_status_enum DEFAULT 'VERIFIED',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ------------------------------------------------------------------------------
-- 4. Earn & Learn Opportunities Table
-- Micro-internships, campus jobs, and localized technical assistant roles
-- ------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.opportunities (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    title TEXT NOT NULL,
    organization TEXT NOT NULL,
    category TEXT NOT NULL, -- On-Campus Earn & Learn, Remote Micro-Internship, Local Lab Tech
    district TEXT NOT NULL DEFAULT 'Pune',
    location TEXT NOT NULL,
    earnings TEXT NOT NULL, -- e.g. ₹8,000 - ₹11,000 / month
    stipend_amount INT DEFAULT 8000,
    hours_per_week INT DEFAULT 12,
    match_percentage INT DEFAULT 95,
    description TEXT NOT NULL,
    requirements TEXT[] DEFAULT ARRAY['Basic Linux Operating System knowledge', 'Good communication skills'],
    posted_by_user_id UUID REFERENCES auth.users(id) ON DELETE SET NULL,
    latitude DOUBLE PRECISION DEFAULT 18.5204,
    longitude DOUBLE PRECISION DEFAULT 73.8567,
    status opportunity_status_enum DEFAULT 'PUBLISHED',
    verification_status verification_status_enum DEFAULT 'VERIFIED',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ------------------------------------------------------------------------------
-- 5. Student Verification Documents
-- ------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.student_documents (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    student_id UUID NOT NULL REFERENCES public.student_profiles(id) ON DELETE CASCADE,
    document_type TEXT NOT NULL, -- Domicile, Income, Caste, Marksheet, Bonafide
    document_number TEXT,
    file_url TEXT,
    status document_status_enum DEFAULT 'NEEDS_REVIEW',
    remarks TEXT,
    uploaded_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    verified_at TIMESTAMPTZ
);

-- ------------------------------------------------------------------------------
-- 6. Applications Table
-- Student applications to Scholarships or Opportunities
-- ------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.applications (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    student_id UUID NOT NULL REFERENCES public.student_profiles(id) ON DELETE CASCADE,
    target_type TEXT NOT NULL, -- 'SCHOLARSHIP' or 'OPPORTUNITY'
    target_id UUID NOT NULL,
    status TEXT NOT NULL DEFAULT 'SUBMITTED', -- SUBMITTED, UNDER_REVIEW, APPROVED, REJECTED
    applied_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ------------------------------------------------------------------------------
-- 7. Notifications Table
-- ------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.notifications (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    type notification_type_enum DEFAULT 'SYSTEM_ALERT',
    title TEXT NOT NULL,
    message TEXT NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    action_url TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ------------------------------------------------------------------------------
-- INDEXES FOR FAST FILTERING AND GEO/TEXT SEARCH
-- ------------------------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_student_district ON public.student_profiles(district);
CREATE INDEX IF NOT EXISTS idx_student_category ON public.student_profiles(category);

CREATE INDEX IF NOT EXISTS idx_scholarships_category ON public.scholarships(category_tag);
CREATE INDEX IF NOT EXISTS idx_scholarships_trgm_name ON public.scholarships USING gin(name gin_trgm_ops);

CREATE INDEX IF NOT EXISTS idx_colleges_district ON public.colleges(district);
CREATE INDEX IF NOT EXISTS idx_colleges_type ON public.colleges(college_type);
CREATE INDEX IF NOT EXISTS idx_colleges_trgm_name ON public.colleges USING gin(name gin_trgm_ops);

CREATE INDEX IF NOT EXISTS idx_opportunities_district ON public.opportunities(district);
CREATE INDEX IF NOT EXISTS idx_opportunities_category ON public.opportunities(category);

-- ------------------------------------------------------------------------------
-- AUTOMATIC UPDATED_AT TRIGGER FUNCTION
-- ------------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION update_modified_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER update_student_profiles_modtime BEFORE UPDATE ON public.student_profiles FOR EACH ROW EXECUTE FUNCTION update_modified_column();
CREATE TRIGGER update_scholarships_modtime BEFORE UPDATE ON public.scholarships FOR EACH ROW EXECUTE FUNCTION update_modified_column();
CREATE TRIGGER update_colleges_modtime BEFORE UPDATE ON public.colleges FOR EACH ROW EXECUTE FUNCTION update_modified_column();
CREATE TRIGGER update_opportunities_modtime BEFORE UPDATE ON public.opportunities FOR EACH ROW EXECUTE FUNCTION update_modified_column();

-- ------------------------------------------------------------------------------
-- ROW LEVEL SECURITY (RLS) POLICIES
-- ------------------------------------------------------------------------------
ALTER TABLE public.student_profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.scholarships ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.colleges ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.opportunities ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.student_documents ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.applications ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.notifications ENABLE ROW LEVEL SECURITY;

-- 1. Student Profiles Policies
CREATE POLICY "Students can view their own profile" ON public.student_profiles FOR SELECT USING (auth.uid() = id);
CREATE POLICY "Students can update their own profile" ON public.student_profiles FOR UPDATE USING (auth.uid() = id);
CREATE POLICY "Public can insert profile upon sign up" ON public.student_profiles FOR INSERT WITH CHECK (auth.uid() = id);

-- 2. Scholarships Policies (Public read-only)
CREATE POLICY "Allow public read access to active scholarships" ON public.scholarships FOR SELECT USING (is_active = TRUE);

-- 3. Colleges Policies (Public read-only)
CREATE POLICY "Allow public read access to colleges" ON public.colleges FOR SELECT USING (TRUE);

-- 4. Opportunities Policies
CREATE POLICY "Allow public read access to published opportunities" ON public.opportunities FOR SELECT USING (status = 'PUBLISHED');
CREATE POLICY "Employers can insert opportunities" ON public.opportunities FOR INSERT WITH CHECK (auth.uid() = posted_by_user_id);

-- 5. Documents Policies
CREATE POLICY "Students can manage their own documents" ON public.student_documents FOR ALL USING (auth.uid() = student_id);

-- 6. Applications Policies
CREATE POLICY "Students can view and submit their own applications" ON public.applications FOR ALL USING (auth.uid() = student_id);

-- 7. Notifications Policies
CREATE POLICY "Users can view and manage their own notifications" ON public.notifications FOR ALL USING (auth.uid() = user_id);
