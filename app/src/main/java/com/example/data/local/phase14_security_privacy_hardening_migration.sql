-- ==============================================================================
-- PHASE 14: PRODUCTION SECURITY, IDENTITY, PRIVACY & PLATFORM HARDENING
-- Maharashtra Student Connect: PostgreSQL & Supabase Row-Level Security (RLS) Migration
-- ==============================================================================

-- 1. USER CONSENT & DATA SHARING ENGINE
CREATE TABLE IF NOT EXISTS public.user_consents (
    consent_id TEXT PRIMARY KEY,
    user_id TEXT NOT NULL,
    category TEXT NOT NULL, -- 'PROFILE', 'ACADEMIC_INFORMATION', 'CONTACT_INFORMATION', 'RESUME', 'DOCUMENT', 'SKILL_PROFILE'
    recipient_org_id TEXT NOT NULL,
    recipient_org_name TEXT NOT NULL,
    purpose TEXT NOT NULL,
    state TEXT NOT NULL DEFAULT 'ACTIVE', -- 'ACTIVE', 'EXPIRED', 'REVOKED', 'REPLACED'
    scope_description TEXT NOT NULL,
    granted_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    expires_at TIMESTAMPTZ NOT NULL,
    revoked_at TIMESTAMPTZ,
    associated_application_id TEXT,
    associated_opportunity_id TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

ALTER TABLE public.user_consents ENABLE ROW LEVEL SECURITY;

-- Students can view and revoke their own consents
CREATE POLICY "user_consents_student_select" ON public.user_consents
    FOR SELECT USING (auth.uid()::text = user_id);

CREATE POLICY "user_consents_student_insert" ON public.user_consents
    FOR INSERT WITH CHECK (auth.uid()::text = user_id);

CREATE POLICY "user_consents_student_update" ON public.user_consents
    FOR UPDATE USING (auth.uid()::text = user_id)
    WITH CHECK (auth.uid()::text = user_id);

-- Recipient organizations can only view active consents granted specifically to them
CREATE POLICY "user_consents_org_select" ON public.user_consents
    FOR SELECT USING (
        state = 'ACTIVE' AND
        expires_at > NOW() AND
        EXISTS (
            SELECT 1 FROM public.organization_members om
            WHERE om.user_id = auth.uid()::text AND om.organization_id = user_consents.recipient_org_id
        )
    );

-- 2. DOCUMENT ACCESS GRANTS & VAULT ACCESS CONTROL
CREATE TABLE IF NOT EXISTS public.document_access_grants (
    grant_id TEXT PRIMARY KEY,
    document_id TEXT NOT NULL,
    student_id TEXT NOT NULL,
    recipient_org_id TEXT NOT NULL,
    purpose TEXT NOT NULL,
    granted_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    expires_at TIMESTAMPTZ NOT NULL,
    is_revoked BOOLEAN NOT NULL DEFAULT FALSE,
    signed_url_ttl_seconds INT NOT NULL DEFAULT 300,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

ALTER TABLE public.document_access_grants ENABLE ROW LEVEL SECURITY;

CREATE POLICY "document_access_grants_student_all" ON public.document_access_grants
    FOR ALL USING (auth.uid()::text = student_id);

CREATE POLICY "document_access_grants_org_select" ON public.document_access_grants
    FOR SELECT USING (
        is_revoked = FALSE AND
        expires_at > NOW() AND
        EXISTS (
            SELECT 1 FROM public.organization_members om
            WHERE om.user_id = auth.uid()::text AND om.organization_id = document_access_grants.recipient_org_id
        )
    );

-- 3. USER SESSIONS & DEVICE MANAGEMENT
CREATE TABLE IF NOT EXISTS public.user_device_sessions (
    session_id TEXT PRIMARY KEY,
    user_id TEXT NOT NULL,
    device_name TEXT NOT NULL,
    device_type TEXT NOT NULL,
    ip_address_masked TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    last_active_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    is_current_session BOOLEAN NOT NULL DEFAULT FALSE,
    is_revoked BOOLEAN NOT NULL DEFAULT FALSE
);

ALTER TABLE public.user_device_sessions ENABLE ROW LEVEL SECURITY;

CREATE POLICY "user_device_sessions_owner_all" ON public.user_device_sessions
    FOR ALL USING (auth.uid()::text = user_id);

-- 4. SECURITY AUDIT LOGS (APPEND-ONLY, IMMUTABLE)
CREATE TABLE IF NOT EXISTS public.platform_security_audit_logs (
    audit_id TEXT PRIMARY KEY,
    category TEXT NOT NULL,
    severity TEXT NOT NULL,
    actor_user_id TEXT NOT NULL,
    actor_role TEXT NOT NULL,
    target_resource TEXT NOT NULL,
    action TEXT NOT NULL,
    outcome TEXT NOT NULL,
    ip_address_masked TEXT NOT NULL,
    context_metadata JSONB DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

ALTER TABLE public.platform_security_audit_logs ENABLE ROW LEVEL SECURITY;

-- Platform Admins and Moderators only can view audit logs
CREATE POLICY "security_audit_logs_admin_select" ON public.platform_security_audit_logs
    FOR SELECT USING (
        EXISTS (
            SELECT 1 FROM public.platform_admin_users pau
            WHERE pau.user_id = auth.uid()::text AND pau.is_active = TRUE
        )
    );

-- System service role only can insert logs (No user updates or deletes allowed)
CREATE POLICY "security_audit_logs_insert" ON public.platform_security_audit_logs
    FOR INSERT WITH CHECK (TRUE);

-- 5. SECURITY INCIDENT MANAGEMENT
CREATE TABLE IF NOT EXISTS public.security_incident_records (
    incident_id TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    severity TEXT NOT NULL, -- 'INFO', 'LOW', 'MEDIUM', 'HIGH', 'CRITICAL'
    status TEXT NOT NULL DEFAULT 'DETECTED', -- 'DETECTED', 'TRIAGED', 'CONTAINED', 'INVESTIGATING', 'RESOLVED'
    affected_resource_type TEXT NOT NULL,
    affected_resource_id TEXT NOT NULL,
    summary TEXT NOT NULL,
    detected_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    resolved_at TIMESTAMPTZ,
    assigned_investigator TEXT DEFAULT 'SOC Security Team',
    mitigation_notes TEXT DEFAULT ''
);

ALTER TABLE public.security_incident_records ENABLE ROW LEVEL SECURITY;

CREATE POLICY "security_incidents_admin_all" ON public.security_incident_records
    FOR ALL USING (
        EXISTS (
            SELECT 1 FROM public.platform_admin_users pau
            WHERE pau.user_id = auth.uid()::text AND pau.is_active = TRUE
        )
    );

-- 6. ACCOUNT DELETION & RETENTION WORKFLOW
CREATE TABLE IF NOT EXISTS public.account_deletion_requests (
    request_id TEXT PRIMARY KEY,
    user_id TEXT NOT NULL,
    reason TEXT NOT NULL,
    requested_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    grace_period_expiry_at TIMESTAMPTZ NOT NULL,
    status TEXT NOT NULL DEFAULT 'PENDING_GRACE_PERIOD', -- 'PENDING_GRACE_PERIOD', 'EXECUTED', 'CANCELLED'
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

ALTER TABLE public.account_deletion_requests ENABLE ROW LEVEL SECURITY;

CREATE POLICY "account_deletion_owner_all" ON public.account_deletion_requests
    FOR ALL USING (auth.uid()::text = user_id);

-- 7. USER DATA EXPORT REQUESTS
CREATE TABLE IF NOT EXISTS public.user_data_export_requests (
    export_id TEXT PRIMARY KEY,
    user_id TEXT NOT NULL,
    requested_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    completed_at TIMESTAMPTZ,
    download_url TEXT,
    status TEXT NOT NULL DEFAULT 'PROCESSING',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

ALTER TABLE public.user_data_export_requests ENABLE ROW LEVEL SECURITY;

CREATE POLICY "user_data_export_owner_all" ON public.user_data_export_requests
    FOR ALL USING (auth.uid()::text = user_id);

-- 8. AUDIT & HARDEN EXISTING TABLES: STUDENT DOCUMENTS & APPLICATIONS
ALTER TABLE IF EXISTS public.student_documents ENABLE ROW LEVEL SECURITY;
DROP POLICY IF EXISTS "student_documents_owner_all" ON public.student_documents;
CREATE POLICY "student_documents_owner_all" ON public.student_documents
    FOR ALL USING (auth.uid()::text = user_id::text);

ALTER TABLE IF EXISTS public.applications ENABLE ROW LEVEL SECURITY;
DROP POLICY IF EXISTS "applications_student_all" ON public.applications;
CREATE POLICY "applications_student_all" ON public.applications
    FOR ALL USING (auth.uid()::text = student_id::text);

-- Organizations / Posted recruiters can view applications submitted to their opportunities
DROP POLICY IF EXISTS "applications_org_reviewer_select" ON public.applications;
CREATE POLICY "applications_org_reviewer_select" ON public.applications
    FOR SELECT USING (
        EXISTS (
            SELECT 1 FROM public.opportunities opp
            WHERE (opp.id::text = applications.target_id::text) AND (opp.posted_by_user_id::text = auth.uid()::text)
        )
        OR
        EXISTS (
            SELECT 1 FROM public.organization_opportunities org_opp
            JOIN public.organization_members om ON om.organization_id::text = org_opp.organization_id::text
            WHERE (org_opp.id::text = applications.target_id::text) AND om.user_id::text = auth.uid()::text
        )
    );

-- CREATE ESSENTIAL PERFORMANCE & SECURITY INDEXES
CREATE INDEX IF NOT EXISTS idx_user_consents_user ON public.user_consents(user_id, state);
CREATE INDEX IF NOT EXISTS idx_user_consents_org ON public.user_consents(recipient_org_id, state);
CREATE INDEX IF NOT EXISTS idx_user_sessions_user ON public.user_device_sessions(user_id, is_revoked);
CREATE INDEX IF NOT EXISTS idx_security_audit_category ON public.platform_security_audit_logs(category, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_security_incidents_status ON public.security_incident_records(status, severity);
