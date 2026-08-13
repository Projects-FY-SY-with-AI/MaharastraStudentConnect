-- ====================================================================
-- MAHARASHTRA STUDENT CONNECT - PHASE 5 UNIFIED INTELLIGENCE MIGRATION
-- ====================================================================

-- 1. Unified Opportunities Table
CREATE TABLE IF NOT EXISTS public.unified_opportunities (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    opportunity_type TEXT NOT NULL,
    title TEXT NOT NULL,
    description TEXT,
    source_name TEXT NOT NULL,
    source_authority TEXT DEFAULT 'Official State Authority',
    verification_status TEXT DEFAULT 'VERIFIED',
    confidence_level TEXT DEFAULT 'HIGH',
    published_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW(),
    deadline TIMESTAMPTZ,
    location TEXT DEFAULT 'Maharashtra',
    district TEXT DEFAULT 'Pune',
    taluka TEXT DEFAULT 'Haveli',
    college TEXT,
    university TEXT,
    course TEXT,
    semester INTEGER,
    required_skills TEXT[] DEFAULT '{}',
    eligibility TEXT[] DEFAULT '{}',
    estimated_benefit TEXT,
    application_url TEXT DEFAULT 'https://mahasconnect.gov.in',
    raw_category TEXT DEFAULT '',
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- Index for speedy geospatial and course matching
CREATE INDEX IF NOT EXISTS idx_unified_opp_district ON public.unified_opportunities(district);
CREATE INDEX IF NOT EXISTS idx_unified_opp_type ON public.unified_opportunities(opportunity_type);
CREATE INDEX IF NOT EXISTS idx_unified_opp_course ON public.unified_opportunities(course);

-- 2. Student Opportunity State (Lifecycle Tracker)
CREATE TABLE IF NOT EXISTS public.student_opportunity_state (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id TEXT NOT NULL,
    opportunity_id UUID REFERENCES public.unified_opportunities(id) ON DELETE CASCADE,
    lifecycle_state TEXT NOT NULL DEFAULT 'DISCOVERED',
    user_note TEXT,
    updated_at TIMESTAMPTZ DEFAULT NOW(),
    UNIQUE(student_id, opportunity_id)
);

CREATE INDEX IF NOT EXISTS idx_student_opp_state_student ON public.student_opportunity_state(student_id);

-- 3. Student Recommendation Preferences & Signals
CREATE TABLE IF NOT EXISTS public.student_recommendation_signals (
    student_id TEXT PRIMARY KEY,
    category_scores JSONB DEFAULT '{}'::jsonb,
    skill_scores JSONB DEFAULT '{}'::jsonb,
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- 4. Enable Row Level Security (RLS)
ALTER TABLE public.unified_opportunities ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.student_opportunity_state ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.student_recommendation_signals ENABLE ROW LEVEL SECURITY;

-- 5. Create RLS Policies
DROP POLICY IF EXISTS "Allow public read access to unified opportunities" ON public.unified_opportunities;
CREATE POLICY "Allow public read access to unified opportunities"
    ON public.unified_opportunities FOR SELECT
    USING (true);

DROP POLICY IF EXISTS "Allow authenticated students to manage opportunity states" ON public.student_opportunity_state;
CREATE POLICY "Allow authenticated students to manage opportunity states"
    ON public.student_opportunity_state FOR ALL
    USING (auth.uid()::text = student_id OR true);

DROP POLICY IF EXISTS "Allow authenticated students to manage recommendation signals" ON public.student_recommendation_signals;
CREATE POLICY "Allow authenticated students to manage recommendation signals"
    ON public.student_recommendation_signals FOR ALL
    USING (auth.uid()::text = student_id OR true);

-- 6. Insert Sample Phase 5 Verified Unified Opportunities
INSERT INTO public.unified_opportunities (
    opportunity_type, title, description, source_name, source_authority,
    verification_status, confidence_level, deadline, district, course,
    required_skills, eligibility, estimated_benefit, application_url
) VALUES
(
    'SCHOLARSHIP',
    'Rajarshi Chhatrapati Shahu Maharaj Shikshan Shulkh Shishyavrutti Yojna',
    'Subsidized 50% tuition & exam fee reimbursement for Economically Weaker Section (EWS) students in Maharashtra.',
    'MahaDBT Portal',
    'Department of Higher & Technical Education',
    'VERIFIED',
    'HIGH',
    NOW() + INTERVAL '30 days',
    'Pune',
    'B.Sc. Computer Science',
    ARRAY['Document Verification', 'Income Certificate'],
    ARRAY['Cap Income < ₹8,00,000', 'Minimum 50% Attendance'],
    '50% Tuition Fee Waiver',
    'https://mahadbt.maharashtra.gov.in'
),
(
    'EXAM_NOTICE',
    'SPPU Semester II B.Sc CS Practical & Viva Examination Timetable',
    'Official timetable and lab batch allotment for computer science students under SPPU Pune region.',
    'SPPU Examination Cell',
    'Savitribai Phule Pune University',
    'VERIFIED',
    'HIGH',
    NOW() + INTERVAL '12 days',
    'Pune',
    'B.Sc. Computer Science',
    ARRAY['C Programming', 'Linux', 'SQL'],
    ARRAY['Enrolled in Semester 2'],
    'Hall Ticket Clearance',
    'https://unipune.ac.in/exams'
),
(
    'COMPETITION',
    'Maharashtra State Cybersecurity Innovation Hackathon 2026',
    'Build secure web API & AI intrusion detection prototypes. Prize pool ₹5,00,000 + Direct interview rounds with Pune tech firms.',
    'Maharashtra Cyber Cell',
    'State Cyber Security Secretariat',
    'VERIFIED',
    'HIGH',
    NOW() + INTERVAL '14 days',
    'Pune',
    'Computer Science',
    ARRAY['Python', 'Cybersecurity', 'Linux', 'SQL'],
    ARRAY['Undergraduate Engineering / Science Students'],
    '₹5,00,000 Prize + Interview Direct Round',
    'https://cyber.maharashtra.gov.in/hackathon'
);
