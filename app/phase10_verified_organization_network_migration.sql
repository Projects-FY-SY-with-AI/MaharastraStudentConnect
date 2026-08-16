-- =============================================================================
-- MAHARASHTRA STUDENT CONNECT - PHASE 10 DATABASE MIGRATION
-- Verified Organization & Opportunity Publisher Network
-- =============================================================================

-- 1. Organizations Table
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
    organization_owner_user_id TEXT NOT NULL,
    linked_college_id TEXT,
    allowed_capabilities JSONB NOT NULL DEFAULT '[]'::jsonb,
    active_opportunity_count INT NOT NULL DEFAULT 0,
    student_rating NUMERIC(3, 2) NOT NULL DEFAULT 4.8
);

-- 2. Organization Members & Roles Table
CREATE TABLE IF NOT EXISTS public.organization_members (
    id TEXT PRIMARY KEY,
    organization_id TEXT NOT NULL REFERENCES public.organizations(id) ON DELETE CASCADE,
    user_id TEXT NOT NULL,
    user_name TEXT NOT NULL,
    user_email TEXT NOT NULL,
    role TEXT NOT NULL DEFAULT 'RECRUITER',
    joined_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    is_invited BOOLEAN NOT NULL DEFAULT FALSE,
    invited_by TEXT
);

-- 3. Organization Verification Evidence Table
CREATE TABLE IF NOT EXISTS public.organization_verification_evidence (
    id TEXT PRIMARY KEY,
    organization_id TEXT NOT NULL REFERENCES public.organizations(id) ON DELETE CASCADE,
    evidence_type TEXT NOT NULL, -- DOMAIN_DNS, REGISTRATION_CERTIFICATE, UNIVERSITY_AFFILIATION, PAN_TAN, GOVT_ORDER
    document_url TEXT NOT NULL,
    verification_status TEXT NOT NULL DEFAULT 'UNDER_REVIEW',
    submitted_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    reviewed_at TIMESTAMPTZ,
    reviewed_by TEXT,
    moderator_notes TEXT
);

-- 4. Organization Published Opportunities Table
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
    work_mode TEXT DEFAULT 'On-site', -- On-site, Hybrid, Remote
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

-- 5. Student Application Consents & Inbox Submissions
CREATE TABLE IF NOT EXISTS public.student_application_consents (
    id TEXT PRIMARY KEY,
    application_id TEXT NOT NULL,
    opportunity_id TEXT NOT NULL REFERENCES public.organization_opportunities(id) ON DELETE CASCADE,
    student_id TEXT NOT NULL,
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
    student_id TEXT NOT NULL,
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

-- 6. Content & Safety Reports Table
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

-- 7. Organization Audit Logs Table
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

-- =============================================================================
-- ROW LEVEL SECURITY (RLS) POLICIES
-- =============================================================================

ALTER TABLE public.organizations ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.organization_members ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.organization_opportunities ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.student_application_consents ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.organization_applications ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.content_reports ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.organization_audit_logs ENABLE ROW LEVEL SECURITY;

-- 1. Public Reads for Verified Organizations & Published Opportunities
CREATE POLICY "Public Read Organizations" ON public.organizations
    FOR SELECT USING (account_status = 'ACTIVE');

CREATE POLICY "Public Read Published Opportunities" ON public.organization_opportunities
    FOR SELECT USING (moderation_status IN ('APPROVED', 'PUBLISHED'));

-- 2. Organization Team Member Authorization
CREATE POLICY "Manage Own Organization" ON public.organizations
    FOR ALL USING (
        auth.uid()::text = organization_owner_user_id OR
        EXISTS (
            SELECT 1 FROM public.organization_members 
            WHERE organization_id = public.organizations.id 
            AND user_id = auth.uid()::text 
            AND role IN ('OWNER', 'ADMIN')
        )
    );

CREATE POLICY "Publish Organization Opportunities" ON public.organization_opportunities
    FOR ALL USING (
        EXISTS (
            SELECT 1 FROM public.organization_members 
            WHERE organization_id = public.organization_opportunities.organization_id 
            AND user_id = auth.uid()::text 
            AND role IN ('OWNER', 'ADMIN', 'PUBLISHER')
        )
    );

-- 3. Application Privacy & Scope Isolation
-- Students manage their own applications & consents
CREATE POLICY "Student Manage Own Consents" ON public.student_application_consents
    FOR ALL USING (auth.uid()::text = student_id);

CREATE POLICY "Student Create Application" ON public.organization_applications
    FOR INSERT WITH CHECK (auth.uid()::text = student_id);

CREATE POLICY "Student View Own Application" ON public.organization_applications
    FOR SELECT USING (auth.uid()::text = student_id);

-- Organizations can view only applications submitted directly to their opportunities
CREATE POLICY "Org View Consented Applications" ON public.organization_applications
    FOR SELECT USING (
        EXISTS (
            SELECT 1 FROM public.organization_members 
            WHERE organization_id = public.organization_applications.organization_id 
            AND user_id = auth.uid()::text 
            AND role IN ('OWNER', 'ADMIN', 'RECRUITER')
        )
    );

CREATE POLICY "Org Update Application Status" ON public.organization_applications
    FOR UPDATE USING (
        EXISTS (
            SELECT 1 FROM public.organization_members 
            WHERE organization_id = public.organization_applications.organization_id 
            AND user_id = auth.uid()::text 
            AND role IN ('OWNER', 'ADMIN', 'RECRUITER')
        )
    );

-- 4. Content Reports Privacy (Anonymous to Organizations)
CREATE POLICY "Student Create Report" ON public.content_reports
    FOR INSERT WITH CHECK (auth.uid()::text = reporter_student_id_anon);

CREATE POLICY "Platform Admins View Reports" ON public.content_reports
    FOR SELECT USING (auth.jwt() ->> 'role' = 'service_role' OR auth.jwt() ->> 'is_admin' = 'true');

-- 5. Audit Log Append-Only Protection
CREATE POLICY "Org View Audit Logs" ON public.organization_audit_logs
    FOR SELECT USING (
        EXISTS (
            SELECT 1 FROM public.organization_members 
            WHERE organization_id = public.organization_audit_logs.organization_id 
            AND user_id = auth.uid()::text 
            AND role IN ('OWNER', 'ADMIN')
        )
    );
