-- =========================================================================================
-- MAHARASHTRA STUDENT CONNECT - PHASES 14, 15, 16 COMPLETE SECURITY & COPILOT MIGRATION
-- Safe, Idempotent, and Type-Safe for PostgreSQL / Supabase
-- =========================================================================================

-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
-- 1. ADMIN USERS TABLE (Prerequisite for admin security policies)
-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
CREATE TABLE IF NOT EXISTS public.platform_admin_users (
    user_id TEXT PRIMARY KEY,
    role TEXT NOT NULL DEFAULT 'ADMIN', -- 'ADMIN', 'MODERATOR', 'SOC_ANALYST'
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

ALTER TABLE public.platform_admin_users ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "platform_admin_users_self_read" ON public.platform_admin_users;
CREATE POLICY "platform_admin_users_self_read" ON public.platform_admin_users
    FOR SELECT USING (auth.uid()::text = user_id);

-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
-- 2. PHASE 14: USER CONSENTS, VAULT ACCESS GRANTS & SESSIONS
-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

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

DROP POLICY IF EXISTS "user_consents_student_select" ON public.user_consents;
CREATE POLICY "user_consents_student_select" ON public.user_consents
    FOR SELECT USING (auth.uid()::text = user_id);

DROP POLICY IF EXISTS "user_consents_student_insert" ON public.user_consents;
CREATE POLICY "user_consents_student_insert" ON public.user_consents
    FOR INSERT WITH CHECK (auth.uid()::text = user_id);

DROP POLICY IF EXISTS "user_consents_student_update" ON public.user_consents;
CREATE POLICY "user_consents_student_update" ON public.user_consents
    FOR UPDATE USING (auth.uid()::text = user_id)
    WITH CHECK (auth.uid()::text = user_id);

DROP POLICY IF EXISTS "user_consents_org_select" ON public.user_consents;
CREATE POLICY "user_consents_org_select" ON public.user_consents
    FOR SELECT USING (
        state = 'ACTIVE' AND
        expires_at > NOW() AND
        EXISTS (
            SELECT 1 FROM public.organization_members om
            WHERE om.user_id = auth.uid()::text AND om.organization_id = user_consents.recipient_org_id
        )
    );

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

DROP POLICY IF EXISTS "document_access_grants_student_all" ON public.document_access_grants;
CREATE POLICY "document_access_grants_student_all" ON public.document_access_grants
    FOR ALL USING (auth.uid()::text = student_id);

DROP POLICY IF EXISTS "document_access_grants_org_select" ON public.document_access_grants;
CREATE POLICY "document_access_grants_org_select" ON public.document_access_grants
    FOR SELECT USING (
        is_revoked = FALSE AND
        expires_at > NOW() AND
        EXISTS (
            SELECT 1 FROM public.organization_members om
            WHERE om.user_id = auth.uid()::text AND om.organization_id = document_access_grants.recipient_org_id
        )
    );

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

DROP POLICY IF EXISTS "user_device_sessions_owner_all" ON public.user_device_sessions;
CREATE POLICY "user_device_sessions_owner_all" ON public.user_device_sessions
    FOR ALL USING (auth.uid()::text = user_id);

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

DROP POLICY IF EXISTS "security_audit_logs_admin_select" ON public.platform_security_audit_logs;
CREATE POLICY "security_audit_logs_admin_select" ON public.platform_security_audit_logs
    FOR SELECT USING (
        EXISTS (
            SELECT 1 FROM public.platform_admin_users pau
            WHERE pau.user_id = auth.uid()::text AND pau.is_active = TRUE
        )
    );

DROP POLICY IF EXISTS "security_audit_logs_insert" ON public.platform_security_audit_logs;
CREATE POLICY "security_audit_logs_insert" ON public.platform_security_audit_logs
    FOR INSERT WITH CHECK (TRUE);

CREATE TABLE IF NOT EXISTS public.security_incident_records (
    incident_id TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    severity TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'DETECTED',
    affected_resource_type TEXT NOT NULL,
    affected_resource_id TEXT NOT NULL,
    summary TEXT NOT NULL,
    detected_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    resolved_at TIMESTAMPTZ,
    assigned_investigator TEXT DEFAULT 'SOC Security Team',
    mitigation_notes TEXT DEFAULT ''
);

ALTER TABLE public.security_incident_records ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "security_incidents_admin_all" ON public.security_incident_records;
CREATE POLICY "security_incidents_admin_all" ON public.security_incident_records
    FOR ALL USING (
        EXISTS (
            SELECT 1 FROM public.platform_admin_users pau
            WHERE pau.user_id = auth.uid()::text AND pau.is_active = TRUE
        )
    );

CREATE TABLE IF NOT EXISTS public.account_deletion_requests (
    request_id TEXT PRIMARY KEY,
    user_id TEXT NOT NULL,
    reason TEXT NOT NULL,
    requested_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    grace_period_expiry_at TIMESTAMPTZ NOT NULL,
    status TEXT NOT NULL DEFAULT 'PENDING_GRACE_PERIOD',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

ALTER TABLE public.account_deletion_requests ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "account_deletion_owner_all" ON public.account_deletion_requests;
CREATE POLICY "account_deletion_owner_all" ON public.account_deletion_requests
    FOR ALL USING (auth.uid()::text = user_id);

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

DROP POLICY IF EXISTS "user_data_export_owner_all" ON public.user_data_export_requests;
CREATE POLICY "user_data_export_owner_all" ON public.user_data_export_requests
    FOR ALL USING (auth.uid()::text = user_id);

-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
-- 3. PHASE 15: PERFORMANCE & RELIABILITY TELEMETRY
-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

CREATE TABLE IF NOT EXISTS public.performance_telemetry_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    category TEXT NOT NULL,
    operation_name TEXT NOT NULL,
    duration_ms BIGINT NOT NULL,
    was_cache_hit BOOLEAN DEFAULT false,
    is_network_success BOOLEAN DEFAULT true,
    network_quality TEXT DEFAULT 'EXCELLENT',
    user_id TEXT,
    metadata JSONB DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

ALTER TABLE public.performance_telemetry_events ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "perf_telemetry_insert" ON public.performance_telemetry_events;
CREATE POLICY "perf_telemetry_insert" ON public.performance_telemetry_events
    FOR INSERT WITH CHECK (true);

DROP POLICY IF EXISTS "perf_telemetry_select" ON public.performance_telemetry_events;
CREATE POLICY "perf_telemetry_select" ON public.performance_telemetry_events
    FOR SELECT USING (true);

CREATE TABLE IF NOT EXISTS public.connector_health_snapshots (
    connector_id TEXT PRIMARY KEY,
    connector_name TEXT NOT NULL,
    health_status TEXT NOT NULL,
    circuit_breaker_state TEXT NOT NULL,
    consecutive_failures INT DEFAULT 0,
    consecutive_successes INT DEFAULT 0,
    average_latency_ms BIGINT DEFAULT 0,
    last_failure_reason TEXT,
    last_state_change TIMESTAMPTZ DEFAULT NOW(),
    last_checked_at TIMESTAMPTZ DEFAULT NOW()
);

ALTER TABLE public.connector_health_snapshots ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "connector_health_snapshots_select" ON public.connector_health_snapshots;
CREATE POLICY "connector_health_snapshots_select" ON public.connector_health_snapshots
    FOR SELECT USING (true);

CREATE TABLE IF NOT EXISTS public.sync_domain_versions (
    domain TEXT PRIMARY KEY,
    current_version BIGINT NOT NULL DEFAULT 1,
    checksum TEXT,
    total_records INT DEFAULT 0,
    last_delta_sync_at TIMESTAMPTZ DEFAULT NOW()
);

ALTER TABLE public.sync_domain_versions ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "sync_domain_versions_select" ON public.sync_domain_versions;
CREATE POLICY "sync_domain_versions_select" ON public.sync_domain_versions
    FOR SELECT USING (true);

-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
-- 4. PHASE 16: AI COPILOT CONVERSATIONS & MEMORY
-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

CREATE TABLE IF NOT EXISTS public.ai_conversations (
    id TEXT PRIMARY KEY,
    student_id TEXT NOT NULL,
    title TEXT NOT NULL,
    task_type TEXT NOT NULL,
    created_at BIGINT NOT NULL DEFAULT (extract(epoch from now()) * 1000),
    updated_at BIGINT NOT NULL DEFAULT (extract(epoch from now()) * 1000)
);

ALTER TABLE public.ai_conversations ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "ai_conversations_student_all" ON public.ai_conversations;
CREATE POLICY "ai_conversations_student_all" ON public.ai_conversations
    FOR ALL USING (auth.uid()::text = student_id);

CREATE TABLE IF NOT EXISTS public.ai_messages (
    id TEXT PRIMARY KEY,
    conversation_id TEXT NOT NULL REFERENCES public.ai_conversations(id) ON DELETE CASCADE,
    sender_role TEXT NOT NULL,
    text TEXT NOT NULL,
    provider_name TEXT DEFAULT '',
    model_name TEXT DEFAULT '',
    confidence TEXT DEFAULT 'VERIFIED_FACT',
    latency_ms BIGINT DEFAULT 0,
    is_fallback BOOLEAN DEFAULT FALSE,
    timestamp BIGINT NOT NULL DEFAULT (extract(epoch from now()) * 1000)
);

ALTER TABLE public.ai_messages ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "ai_messages_student_all" ON public.ai_messages;
CREATE POLICY "ai_messages_student_all" ON public.ai_messages
    FOR ALL USING (
        EXISTS (
            SELECT 1 FROM public.ai_conversations c
            WHERE c.id = ai_messages.conversation_id AND c.student_id = auth.uid()::text
        )
    );

CREATE TABLE IF NOT EXISTS public.ai_memory_items (
    id TEXT PRIMARY KEY,
    student_id TEXT NOT NULL,
    category TEXT NOT NULL,
    memory_key TEXT NOT NULL,
    memory_value TEXT NOT NULL,
    summary TEXT NOT NULL,
    is_consented BOOLEAN DEFAULT TRUE,
    created_at BIGINT NOT NULL DEFAULT (extract(epoch from now()) * 1000)
);

ALTER TABLE public.ai_memory_items ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "ai_memory_student_all" ON public.ai_memory_items;
CREATE POLICY "ai_memory_student_all" ON public.ai_memory_items
    FOR ALL USING (auth.uid()::text = student_id);

CREATE TABLE IF NOT EXISTS public.ai_context_audit (
    id TEXT PRIMARY KEY,
    student_id TEXT NOT NULL,
    task_id TEXT NOT NULL,
    task_type TEXT NOT NULL,
    categories_used_csv TEXT NOT NULL,
    sensitive_consent_granted BOOLEAN DEFAULT FALSE,
    timestamp BIGINT NOT NULL DEFAULT (extract(epoch from now()) * 1000)
);

ALTER TABLE public.ai_context_audit ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "ai_context_audit_student_all" ON public.ai_context_audit;
CREATE POLICY "ai_context_audit_student_all" ON public.ai_context_audit
    FOR ALL USING (auth.uid()::text = student_id);

CREATE TABLE IF NOT EXISTS public.ai_usage_metrics (
    id TEXT PRIMARY KEY,
    provider_name TEXT NOT NULL,
    model_name TEXT NOT NULL,
    task_type TEXT NOT NULL,
    latency_ms BIGINT NOT NULL,
    is_success BOOLEAN NOT NULL,
    is_fallback BOOLEAN NOT NULL,
    failure_reason TEXT,
    timestamp BIGINT NOT NULL DEFAULT (extract(epoch from now()) * 1000)
);

ALTER TABLE public.ai_usage_metrics ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "ai_usage_metrics_select" ON public.ai_usage_metrics;
CREATE POLICY "ai_usage_metrics_select" ON public.ai_usage_metrics
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "ai_usage_metrics_insert" ON public.ai_usage_metrics;
CREATE POLICY "ai_usage_metrics_insert" ON public.ai_usage_metrics
    FOR INSERT WITH CHECK (true);

CREATE TABLE IF NOT EXISTS public.ai_provider_health (
    provider_name TEXT PRIMARY KEY,
    is_healthy BOOLEAN NOT NULL,
    latency_ms BIGINT NOT NULL DEFAULT 0,
    active_model TEXT NOT NULL DEFAULT '',
    circuit_state TEXT NOT NULL DEFAULT 'CLOSED',
    failure_count INT NOT NULL DEFAULT 0,
    last_checked_timestamp BIGINT NOT NULL,
    error_detail TEXT
);

ALTER TABLE public.ai_provider_health ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "ai_provider_health_select" ON public.ai_provider_health;
CREATE POLICY "ai_provider_health_select" ON public.ai_provider_health
    FOR SELECT USING (true);

CREATE TABLE IF NOT EXISTS public.ai_generated_briefings (
    id TEXT PRIMARY KEY,
    student_id TEXT NOT NULL,
    greeting TEXT NOT NULL,
    urgent_deadlines_count INT DEFAULT 0,
    matched_scholarships_count INT DEFAULT 0,
    matched_internships_count INT DEFAULT 0,
    skill_suggestions_csv TEXT DEFAULT '',
    suggested_actions_json TEXT DEFAULT '[]',
    generated_at_timestamp BIGINT NOT NULL DEFAULT (extract(epoch from now()) * 1000)
);

ALTER TABLE public.ai_generated_briefings ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "ai_briefings_student_all" ON public.ai_generated_briefings;
CREATE POLICY "ai_briefings_student_all" ON public.ai_generated_briefings
    FOR ALL USING (auth.uid()::text = student_id);

-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
-- 5. PERFORMANCE INDEXES (Safe & Idempotent)
-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

CREATE INDEX IF NOT EXISTS idx_user_consents_user ON public.user_consents(user_id, state);
CREATE INDEX IF NOT EXISTS idx_user_consents_org ON public.user_consents(recipient_org_id, state);
CREATE INDEX IF NOT EXISTS idx_user_sessions_user ON public.user_device_sessions(user_id, is_revoked);
CREATE INDEX IF NOT EXISTS idx_security_audit_category ON public.platform_security_audit_logs(category, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_security_incidents_status ON public.security_incident_records(status, severity);
CREATE INDEX IF NOT EXISTS idx_ai_conversations_student ON public.ai_conversations(student_id);
CREATE INDEX IF NOT EXISTS idx_ai_messages_conv ON public.ai_messages(conversation_id);
CREATE INDEX IF NOT EXISTS idx_ai_memory_student ON public.ai_memory_items(student_id);
CREATE INDEX IF NOT EXISTS idx_ai_briefings_student ON public.ai_generated_briefings(student_id);
