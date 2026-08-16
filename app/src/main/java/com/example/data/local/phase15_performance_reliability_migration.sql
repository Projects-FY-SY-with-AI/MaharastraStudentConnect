-- ============================================================================
-- MAHARASHTRA STUDENT CONNECT - PHASE 15 PRODUCTION OPERATIONS MIGRATION
-- Scalability, Performance, Reliability & Production Operations Engine
-- ============================================================================

-- 1. PERFORMANCE & TELEMETRY EVENTS TABLE
CREATE TABLE IF NOT EXISTS public.performance_telemetry_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    category TEXT NOT NULL,
    operation_name TEXT NOT NULL,
    duration_ms BIGINT NOT NULL,
    was_cache_hit BOOLEAN DEFAULT false,
    is_network_success BOOLEAN DEFAULT true,
    network_quality TEXT DEFAULT 'EXCELLENT',
    user_id UUID REFERENCES auth.users(id) ON DELETE SET NULL,
    metadata JSONB DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

ALTER TABLE public.performance_telemetry_events ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Allow authenticated users to insert privacy-preserved telemetry"
ON public.performance_telemetry_events FOR INSERT TO authenticated
WITH CHECK (user_id IS NULL OR auth.uid() = user_id);

CREATE POLICY "Platform admins can view aggregated telemetry events"
ON public.performance_telemetry_events FOR SELECT TO authenticated
USING (
    auth.jwt() ->> 'role' = 'platform_admin' 
    OR (auth.jwt() -> 'app_metadata' ->> 'role') = 'platform_admin'
);

CREATE POLICY "Deny direct telemetry mutations"
ON public.performance_telemetry_events FOR UPDATE TO authenticated
USING (false);

CREATE POLICY "Platform admins can purge old telemetry"
ON public.performance_telemetry_events FOR DELETE TO authenticated
USING (
    auth.jwt() ->> 'role' = 'platform_admin' 
    OR (auth.jwt() -> 'app_metadata' ->> 'role') = 'platform_admin'
);

CREATE INDEX IF NOT EXISTS idx_perf_telemetry_cat_created 
ON public.performance_telemetry_events(category, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_perf_telemetry_op_duration 
ON public.performance_telemetry_events(operation_name, duration_ms DESC);


-- 2. CONNECTOR HEALTH & CIRCUIT BREAKER SNAPSHOTS TABLE
CREATE TABLE IF NOT EXISTS public.connector_health_snapshots (
    connector_id TEXT PRIMARY KEY,
    connector_name TEXT NOT NULL,
    health_status TEXT NOT NULL, -- 'HEALTHY', 'DEGRADED', 'CIRCUIT_OPEN', 'STALE'
    circuit_breaker_state TEXT NOT NULL, -- 'CLOSED', 'OPEN', 'HALF_OPEN'
    consecutive_failures INT DEFAULT 0,
    consecutive_successes INT DEFAULT 0,
    average_latency_ms BIGINT DEFAULT 0,
    last_failure_reason TEXT,
    last_state_change TIMESTAMPTZ DEFAULT NOW(),
    last_checked_at TIMESTAMPTZ DEFAULT NOW()
);

ALTER TABLE public.connector_health_snapshots ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Anyone authenticated can read connector health status"
ON public.connector_health_snapshots FOR SELECT TO authenticated
USING (true);

CREATE POLICY "Platform admin and trusted service role can update connector health"
ON public.connector_health_snapshots FOR INSERT TO authenticated
WITH CHECK (
    auth.jwt() ->> 'role' = 'platform_admin'
    OR (auth.jwt() -> 'app_metadata' ->> 'role') = 'platform_admin'
);

CREATE POLICY "Platform admin can update connector health snapshots"
ON public.connector_health_snapshots FOR UPDATE TO authenticated
USING (
    auth.jwt() ->> 'role' = 'platform_admin'
    OR (auth.jwt() -> 'app_metadata' ->> 'role') = 'platform_admin'
);

CREATE POLICY "Platform admin can delete connector snapshots"
ON public.connector_health_snapshots FOR DELETE TO authenticated
USING (
    auth.jwt() ->> 'role' = 'platform_admin'
    OR (auth.jwt() -> 'app_metadata' ->> 'role') = 'platform_admin'
);

CREATE INDEX IF NOT EXISTS idx_conn_health_status ON public.connector_health_snapshots(health_status);


-- 3. SYNC METADATA & DELTA VERSION TABLE
CREATE TABLE IF NOT EXISTS public.sync_domain_versions (
    domain TEXT PRIMARY KEY, -- 'SCHOLARSHIPS', 'OPPORTUNITIES', 'NOTICES', 'COLLEGES'
    current_version BIGINT NOT NULL DEFAULT 1,
    checksum TEXT,
    total_records INT DEFAULT 0,
    last_delta_synced_at TIMESTAMPTZ DEFAULT NOW()
);

ALTER TABLE public.sync_domain_versions ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Authenticated clients can read domain sync versions"
ON public.sync_domain_versions FOR SELECT TO authenticated
USING (true);

CREATE POLICY "Privileged service updates domain sync versions"
ON public.sync_domain_versions FOR INSERT TO authenticated
WITH CHECK (
    auth.jwt() ->> 'role' = 'platform_admin'
    OR (auth.jwt() -> 'app_metadata' ->> 'role') = 'platform_admin'
);

CREATE POLICY "Privileged service updates sync versions"
ON public.sync_domain_versions FOR UPDATE TO authenticated
USING (
    auth.jwt() ->> 'role' = 'platform_admin'
    OR (auth.jwt() -> 'app_metadata' ->> 'role') = 'platform_admin'
);

CREATE POLICY "Privileged service deletes sync versions"
ON public.sync_domain_versions FOR DELETE TO authenticated
USING (
    auth.jwt() ->> 'role' = 'platform_admin'
    OR (auth.jwt() -> 'app_metadata' ->> 'role') = 'platform_admin'
);


-- 4. OPERATION IDEMPOTENCY RECORD TABLE
CREATE TABLE IF NOT EXISTS public.operation_idempotency (
    idempotency_key TEXT PRIMARY KEY,
    operation_type TEXT NOT NULL,
    user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    payload_hash TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'PROCESSING', -- 'PROCESSING', 'EXECUTED', 'FAILED'
    response_payload JSONB,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    expires_at TIMESTAMPTZ DEFAULT (NOW() + INTERVAL '24 HOURS')
);

ALTER TABLE public.operation_idempotency ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users can read own idempotency keys"
ON public.operation_idempotency FOR SELECT TO authenticated
USING (auth.uid() = user_id);

CREATE POLICY "Users can create idempotency lock"
ON public.operation_idempotency FOR INSERT TO authenticated
WITH CHECK (auth.uid() = user_id);

CREATE POLICY "Users can update own idempotency lock to executed"
ON public.operation_idempotency FOR UPDATE TO authenticated
USING (auth.uid() = user_id);

CREATE POLICY "Users can clean expired idempotency"
ON public.operation_idempotency FOR DELETE TO authenticated
USING (auth.uid() = user_id OR auth.jwt() ->> 'role' = 'platform_admin');

CREATE INDEX IF NOT EXISTS idx_idempotency_user_expires ON public.operation_idempotency(user_id, expires_at);


-- 5. PLATFORM RELIABILITY INCIDENTS
CREATE TABLE IF NOT EXISTS public.platform_reliability_incidents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    failure_type TEXT NOT NULL,
    strategy_applied TEXT NOT NULL,
    is_recovered BOOLEAN DEFAULT true,
    user_facing_message TEXT,
    affected_entity_id TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

ALTER TABLE public.platform_reliability_incidents ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Admins can view reliability incidents"
ON public.platform_reliability_incidents FOR SELECT TO authenticated
USING (
    auth.jwt() ->> 'role' = 'platform_admin'
    OR (auth.jwt() -> 'app_metadata' ->> 'role') = 'platform_admin'
);

CREATE POLICY "Authenticated users can report anonymized recovery event"
ON public.platform_reliability_incidents FOR INSERT TO authenticated
WITH CHECK (true);

CREATE POLICY "Admins can update incidents"
ON public.platform_reliability_incidents FOR UPDATE TO authenticated
USING (
    auth.jwt() ->> 'role' = 'platform_admin'
    OR (auth.jwt() -> 'app_metadata' ->> 'role') = 'platform_admin'
);

CREATE POLICY "Admins can delete old incidents"
ON public.platform_reliability_incidents FOR DELETE TO authenticated
USING (
    auth.jwt() ->> 'role' = 'platform_admin'
    OR (auth.jwt() -> 'app_metadata' ->> 'role') = 'platform_admin'
);

CREATE INDEX IF NOT EXISTS idx_rel_incidents_created ON public.platform_reliability_incidents(created_at DESC);
