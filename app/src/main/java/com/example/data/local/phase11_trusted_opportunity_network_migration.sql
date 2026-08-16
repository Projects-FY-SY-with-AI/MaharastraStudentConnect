-- =========================================================================================
-- MAHARASHTRA STUDENT CONNECT - PHASE 11: TRUSTED OPPORTUNITY NETWORK & PROVENANCE MIGRATION
-- Database: PostgreSQL / Supabase
-- =========================================================================================

-- 1. Opportunity Provenances & External Sources
CREATE TABLE IF NOT EXISTS public.opportunity_provenances (
    source_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    opportunity_id TEXT NOT NULL,
    source_name TEXT NOT NULL,
    source_type TEXT NOT NULL, -- DIRECT_PLATFORM_POST, OFFICIAL_COMPANY_SOURCE, etc.
    source_url TEXT NOT NULL,
    original_url TEXT NOT NULL,
    organization_id TEXT,
    organization_name TEXT NOT NULL,
    discovered_at TIMESTAMPTZ DEFAULT NOW(),
    published_at TIMESTAMPTZ DEFAULT NOW(),
    last_verified_at TIMESTAMPTZ DEFAULT NOW(),
    last_updated_at TIMESTAMPTZ DEFAULT NOW(),
    freshness_status TEXT DEFAULT 'FRESH', -- FRESH, AGING, STALE, EXPIRED, UNKNOWN
    freshness_explanation TEXT,
    trust_level TEXT DEFAULT 'OFFICIAL_SOURCE', -- DIRECT_VERIFIED, OFFICIAL_SOURCE, etc.
    source_confidence INTEGER DEFAULT 95,
    application_destination TEXT,
    application_destination_type TEXT DEFAULT 'OFFICIAL_EXTERNAL_APPLICATION',
    verification_explanation TEXT
);

-- 2. Opportunity Version History (Field Change Detection)
CREATE TABLE IF NOT EXISTS public.opportunity_versions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    opportunity_id TEXT NOT NULL,
    changed_field TEXT NOT NULL,
    old_value TEXT,
    new_value TEXT,
    source TEXT DEFAULT 'Automated Ingestion',
    timestamp TIMESTAMPTZ DEFAULT NOW(),
    impact_level TEXT DEFAULT 'MEDIUM', -- LOW, MEDIUM, HIGH, CRITICAL
    impact_summary TEXT
);

-- 3. Opportunity Risk Assessments
CREATE TABLE IF NOT EXISTS public.opportunity_risk_assessments (
    opportunity_id TEXT PRIMARY KEY,
    risk_level TEXT DEFAULT 'SAFE', -- SAFE, LOW_RISK, CAUTION, HIGH_RISK, RESTRICTED
    risk_score INTEGER DEFAULT 0,
    scam_confidence_score NUMERIC DEFAULT 0.05,
    requires_human_review BOOLEAN DEFAULT FALSE,
    explanation TEXT,
    raw_signals_json JSONB DEFAULT '[]'::jsonb,
    evaluated_at TIMESTAMPTZ DEFAULT NOW()
);

-- 4. Application Conversations (Context-Bound Safe Communication)
CREATE TABLE IF NOT EXISTS public.application_conversations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    application_id TEXT NOT NULL,
    opportunity_id TEXT NOT NULL,
    opportunity_title TEXT NOT NULL,
    organization_id TEXT NOT NULL,
    organization_name TEXT NOT NULL,
    student_id TEXT NOT NULL,
    student_name TEXT NOT NULL,
    last_message TEXT,
    last_message_at TIMESTAMPTZ DEFAULT NOW(),
    unread_student_count INTEGER DEFAULT 0,
    unread_org_count INTEGER DEFAULT 0,
    is_blocked BOOLEAN DEFAULT FALSE,
    blocked_by TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 5. Application Messages
CREATE TABLE IF NOT EXISTS public.application_messages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    conversation_id UUID NOT NULL REFERENCES public.application_conversations(id) ON DELETE CASCADE,
    sender_id TEXT NOT NULL,
    sender_role TEXT NOT NULL, -- STUDENT, ORGANIZATION, SYSTEM
    sender_name TEXT NOT NULL,
    category TEXT DEFAULT 'GENERAL', -- GENERAL, INTERVIEW, DOCUMENT_REQUEST, APPLICATION_UPDATE, SYSTEM
    content TEXT NOT NULL,
    timestamp TIMESTAMPTZ DEFAULT NOW(),
    is_read BOOLEAN DEFAULT TRUE
);

-- 6. Interview Schedules
CREATE TABLE IF NOT EXISTS public.interview_schedules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    application_id TEXT NOT NULL,
    student_id TEXT NOT NULL,
    student_name TEXT NOT NULL,
    organization_id TEXT NOT NULL,
    organization_name TEXT NOT NULL,
    opportunity_title TEXT NOT NULL,
    title TEXT NOT NULL,
    description TEXT,
    scheduled_time TIMESTAMPTZ NOT NULL,
    duration_minutes INTEGER DEFAULT 30,
    mode TEXT DEFAULT 'ONLINE', -- ONLINE, OFFLINE, PHONE
    meeting_link_or_venue TEXT NOT NULL,
    instructions TEXT,
    status TEXT DEFAULT 'PROPOSED' -- PROPOSED, ACCEPTED, DECLINED, RESCHEDULE_REQUESTED, COMPLETED, CANCELLED
);

-- 7. Shared Application Documents (With explicit student revocation capability)
CREATE TABLE IF NOT EXISTS public.shared_application_documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    application_id TEXT NOT NULL,
    student_id TEXT NOT NULL,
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

-- 8. Student Safety Reports
CREATE TABLE IF NOT EXISTS public.student_safety_reports (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reporter_student_id TEXT NOT NULL,
    target_type TEXT NOT NULL, -- OPPORTUNITY, ORGANIZATION, CONVERSATION
    target_id TEXT NOT NULL,
    target_name TEXT NOT NULL,
    reason TEXT NOT NULL,
    details TEXT,
    status TEXT DEFAULT 'SUBMITTED', -- SUBMITTED, UNDER_REVIEW, RESOLVED, DISMISSED
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 9. Blocked Organizations
CREATE TABLE IF NOT EXISTS public.blocked_organizations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id TEXT NOT NULL,
    blocked_organization_id TEXT NOT NULL,
    organization_name TEXT NOT NULL,
    blocked_at TIMESTAMPTZ DEFAULT NOW(),
    reason TEXT
);

-- 10. Security Events & Audit
CREATE TABLE IF NOT EXISTS public.security_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_type TEXT NOT NULL,
    actor_user_id TEXT NOT NULL,
    actor_role TEXT NOT NULL,
    target_resource TEXT NOT NULL,
    severity TEXT DEFAULT 'INFO', -- INFO, LOW, MEDIUM, HIGH, CRITICAL
    details TEXT NOT NULL,
    timestamp TIMESTAMPTZ DEFAULT NOW()
);

-- 11. Content Appeals
CREATE TABLE IF NOT EXISTS public.content_appeals (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id TEXT NOT NULL,
    organization_name TEXT NOT NULL,
    target_id TEXT NOT NULL,
    appeal_type TEXT DEFAULT 'CONTENT_REJECTION',
    reason TEXT NOT NULL,
    supporting_evidence TEXT,
    status TEXT DEFAULT 'SUBMITTED', -- SUBMITTED, UNDER_REVIEW, MORE_INFORMATION_REQUIRED, APPROVED, REJECTED, RESOLVED
    created_at TIMESTAMPTZ DEFAULT NOW(),
    review_notes TEXT
);

-- =========================================================================================
-- ROW LEVEL SECURITY (RLS) POLICIES
-- =========================================================================================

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

-- Provenance & Risks are public-read for transparency
CREATE POLICY "Public Read Opportunity Provenances" ON public.opportunity_provenances FOR SELECT USING (true);
CREATE POLICY "Public Read Opportunity Versions" ON public.opportunity_versions FOR SELECT USING (true);
CREATE POLICY "Public Read Opportunity Risk Assessments" ON public.opportunity_risk_assessments FOR SELECT USING (true);

-- Student-scoped communication privacy
CREATE POLICY "Student read own conversations" ON public.application_conversations
    FOR SELECT USING (auth.uid()::text = student_id OR auth.uid()::text = organization_id);

CREATE POLICY "Participants read messages" ON public.application_messages
    FOR SELECT USING (
        EXISTS (
            SELECT 1 FROM public.application_conversations c
            WHERE c.id = conversation_id AND (c.student_id = auth.uid()::text OR c.organization_id = auth.uid()::text)
        )
    );

-- Student document consent protection
CREATE POLICY "Student manage shared documents" ON public.shared_application_documents
    FOR ALL USING (auth.uid()::text = student_id);

CREATE POLICY "Org read consented documents" ON public.shared_application_documents
    FOR SELECT USING (auth.uid()::text = organization_id AND is_consent_granted = true);
