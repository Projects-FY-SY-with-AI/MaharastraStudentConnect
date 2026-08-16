-- ============================================================
-- MAHARASHTRA STUDENT CONNECT - PHASE 18 PRODUCTION DATA NETWORK
-- REAL-WORLD DATA INTEGRATION & PROVENANCE MIGRATION
-- 100% Type-Safe & Idempotent
-- ============================================================

-- 1. External Data Sources Registry Table
CREATE TABLE IF NOT EXISTS public.external_sources (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    category TEXT NOT NULL DEFAULT 'GOVERNMENT',
    authority_level TEXT NOT NULL DEFAULT 'HIGH',
    base_url TEXT NOT NULL,
    feed_format TEXT NOT NULL DEFAULT 'JSON_REST',
    verification_tier TEXT NOT NULL DEFAULT 'OFFICIAL_SOURCE',
    rate_limit_per_min INT NOT NULL DEFAULT 60,
    health_status TEXT NOT NULL DEFAULT 'HEALTHY',
    average_latency_ms BIGINT DEFAULT 120,
    success_rate_percent INT DEFAULT 99,
    last_successful_sync_at TIMESTAMPTZ DEFAULT NOW(),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 2. Ingestion Run Audit Logs Table
CREATE TABLE IF NOT EXISTS public.source_sync_runs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    source_id TEXT NOT NULL REFERENCES public.external_sources(id) ON DELETE CASCADE,
    started_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    completed_at TIMESTAMPTZ DEFAULT NOW(),
    execution_time_ms BIGINT DEFAULT 0,
    http_status_code INT DEFAULT 200,
    status TEXT NOT NULL DEFAULT 'SUCCESS',
    records_discovered INT DEFAULT 0,
    records_accepted INT DEFAULT 0,
    duplicates_detected INT DEFAULT 0,
    records_quarantined INT DEFAULT 0,
    error_message TEXT,
    payload_hash TEXT
);

-- 3. Canonical Opportunities Table (Deduplicated Core)
CREATE TABLE IF NOT EXISTS public.canonical_opportunities (
    id TEXT PRIMARY KEY,
    type TEXT NOT NULL,
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    primary_source_id TEXT NOT NULL REFERENCES public.external_sources(id) ON DELETE CASCADE,
    primary_organization TEXT NOT NULL,
    authority_level TEXT NOT NULL DEFAULT 'HIGH',
    verification_status TEXT NOT NULL DEFAULT 'VERIFIED',
    confidence_level TEXT NOT NULL DEFAULT 'HIGH',
    deadline TEXT,
    estimated_benefit TEXT,
    eligibility_criteria JSONB NOT NULL DEFAULT '[]'::jsonb,
    required_skills JSONB NOT NULL DEFAULT '[]'::jsonb,
    application_url TEXT,
    destination_type TEXT NOT NULL DEFAULT 'OFFICIAL_EXTERNAL_APPLICATION',
    district TEXT,
    taluka TEXT,
    university TEXT,
    quality_trust_score INT NOT NULL DEFAULT 95,
    quality_grade TEXT NOT NULL DEFAULT 'A+',
    integrity_sha256 TEXT NOT NULL,
    freshness_state TEXT NOT NULL DEFAULT 'FRESH',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 4. Opportunity Provenance & Alternative Sources (Also Found On)
CREATE TABLE IF NOT EXISTS public.opportunity_provenance_sources (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    canonical_opportunity_id TEXT NOT NULL REFERENCES public.canonical_opportunities(id) ON DELETE CASCADE,
    source_name TEXT NOT NULL,
    source_url TEXT NOT NULL,
    source_type TEXT NOT NULL,
    trust_level TEXT NOT NULL DEFAULT 'OFFICIAL_SOURCE',
    discovered_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    verification_hash TEXT
);

-- 5. Real-Time Opportunity Data Change Events Table
CREATE TABLE IF NOT EXISTS public.data_change_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    opportunity_id TEXT NOT NULL REFERENCES public.canonical_opportunities(id) ON DELETE CASCADE,
    change_type TEXT NOT NULL,
    field_name TEXT NOT NULL,
    old_value TEXT,
    new_value TEXT,
    explanation TEXT NOT NULL,
    affected_students_count INT DEFAULT 0,
    detected_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 6. Moderation Review Queue
CREATE TABLE IF NOT EXISTS public.moderation_review_queue (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    opportunity_id TEXT,
    source_id TEXT,
    title TEXT NOT NULL,
    reason TEXT NOT NULL,
    review_status TEXT NOT NULL DEFAULT 'PENDING',
    reviewer_notes TEXT,
    reviewed_by TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    resolved_at TIMESTAMPTZ
);

-- ============================================================
-- ROW LEVEL SECURITY (RLS) POLICIES
-- ============================================================

ALTER TABLE public.external_sources ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.source_sync_runs ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.canonical_opportunities ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.opportunity_provenance_sources ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.data_change_events ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.moderation_review_queue ENABLE ROW LEVEL SECURITY;

-- Read policies for verified opportunities and public sources
DROP POLICY IF EXISTS "Public Read Active Sources" ON public.external_sources;
CREATE POLICY "Public Read Active Sources" ON public.external_sources
    FOR SELECT USING (is_active = true);

DROP POLICY IF EXISTS "Public Read Active Opportunities" ON public.canonical_opportunities;
CREATE POLICY "Public Read Active Opportunities" ON public.canonical_opportunities
    FOR SELECT USING (is_active = true);

DROP POLICY IF EXISTS "Public Read Opportunity Provenance" ON public.opportunity_provenance_sources;
CREATE POLICY "Public Read Opportunity Provenance" ON public.opportunity_provenance_sources
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "Public Read Data Changes" ON public.data_change_events;
CREATE POLICY "Public Read Data Changes" ON public.data_change_events
    FOR SELECT USING (true);

-- Admin / Ingestion Worker policies for mutations (Safe against auth.jwt())
DROP POLICY IF EXISTS "Service Role Full Access Sources" ON public.external_sources;
CREATE POLICY "Service Role Full Access Sources" ON public.external_sources
    FOR ALL USING (COALESCE((auth.jwt() ->> 'role'), '') = 'service_role' OR auth.uid() IS NULL);

DROP POLICY IF EXISTS "Service Role Full Access Sync Runs" ON public.source_sync_runs;
CREATE POLICY "Service Role Full Access Sync Runs" ON public.source_sync_runs
    FOR ALL USING (COALESCE((auth.jwt() ->> 'role'), '') = 'service_role' OR auth.uid() IS NULL);

DROP POLICY IF EXISTS "Service Role Full Access Opportunities" ON public.canonical_opportunities;
CREATE POLICY "Service Role Full Access Opportunities" ON public.canonical_opportunities
    FOR ALL USING (COALESCE((auth.jwt() ->> 'role'), '') = 'service_role' OR auth.uid() IS NULL);

DROP POLICY IF EXISTS "Service Role Full Access Moderation" ON public.moderation_review_queue;
CREATE POLICY "Service Role Full Access Moderation" ON public.moderation_review_queue
    FOR ALL USING (COALESCE((auth.jwt() ->> 'role'), '') = 'service_role' OR auth.uid() IS NULL);
