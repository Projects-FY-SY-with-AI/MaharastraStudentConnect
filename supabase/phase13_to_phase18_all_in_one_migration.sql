-- =========================================================================================
-- MAHARASHTRA STUDENT CONNECT - ALL-IN-ONE MASTER MIGRATION (PHASES 13 THROUGH 18)
-- PostgreSQL / Supabase Migration
-- 100% Type-Safe (UUID/TEXT explicit casting) & Idempotent (Re-runnable)
-- =========================================================================================

-- Enable required extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pg_trgm";

-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
-- 1. DATA CONNECTORS & SOURCE REGISTRY (PHASE 13 & PHASE 18)
-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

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

-- Alias table for backward compatibility with Phase 13 connectors
CREATE TABLE IF NOT EXISTS public.data_connectors (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    organization_name TEXT NOT NULL,
    source_type TEXT NOT NULL DEFAULT 'GOVERNMENT_PORTAL',
    connector_type TEXT NOT NULL DEFAULT 'API',
    authority_level TEXT NOT NULL DEFAULT 'HIGH',
    verification_level TEXT NOT NULL DEFAULT 'OFFICIAL',
    base_url TEXT NOT NULL,
    canonical_domain TEXT NOT NULL,
    supported_categories JSONB NOT NULL DEFAULT '[]'::jsonb,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    sync_frequency TEXT NOT NULL DEFAULT 'HOURLY',
    rate_limit_requests_per_min INT NOT NULL DEFAULT 60,
    health_status TEXT NOT NULL DEFAULT 'HEALTHY',
    last_successful_sync TIMESTAMPTZ DEFAULT NOW(),
    last_failed_sync TIMESTAMPTZ,
    last_error TEXT,
    consecutive_failures INT NOT NULL DEFAULT 0,
    average_latency_ms INT NOT NULL DEFAULT 120,
    data_quality_score INT NOT NULL DEFAULT 95,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_ext_sources_health ON public.external_sources(health_status);
CREATE INDEX IF NOT EXISTS idx_connectors_health ON public.data_connectors(health_status);

-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
-- 2. INGESTION RUN AUDIT LOGS
-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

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

CREATE TABLE IF NOT EXISTS public.data_ingestion_audits (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    connector_id TEXT NOT NULL REFERENCES public.data_connectors(id) ON DELETE CASCADE,
    source_name TEXT NOT NULL,
    started_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    completed_at TIMESTAMPTZ DEFAULT NOW(),
    status TEXT NOT NULL DEFAULT 'SUCCESS',
    records_discovered INT NOT NULL DEFAULT 0,
    records_accepted INT NOT NULL DEFAULT 0,
    records_rejected INT NOT NULL DEFAULT 0,
    duplicates_detected INT NOT NULL DEFAULT 0,
    execution_time_ms BIGINT NOT NULL DEFAULT 0,
    data_quality_score INT NOT NULL DEFAULT 90,
    warning_messages JSONB DEFAULT '[]'::jsonb,
    error_message TEXT
);

CREATE INDEX IF NOT EXISTS idx_sync_runs_source ON public.source_sync_runs(source_id);
CREATE INDEX IF NOT EXISTS idx_ingestion_connector ON public.data_ingestion_audits(connector_id);

-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
-- 3. CANONICAL OPPORTUNITIES & ENTITIES (DEDUPLICATED DIRECTORY)
-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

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

CREATE TABLE IF NOT EXISTS public.canonical_entities (
    canonical_id TEXT PRIMARY KEY,
    entity_type TEXT NOT NULL,
    normalized_title TEXT NOT NULL,
    organization_name TEXT NOT NULL,
    location TEXT NOT NULL,
    canonical_url TEXT NOT NULL,
    content_fingerprint_sha256 TEXT NOT NULL,
    primary_source_id TEXT NOT NULL,
    primary_authority_level TEXT NOT NULL DEFAULT 'HIGH',
    primary_verification_level TEXT NOT NULL DEFAULT 'OFFICIAL',
    first_discovered_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    last_verified_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    freshness_state TEXT NOT NULL DEFAULT 'FRESH',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    raw_payload_json JSONB DEFAULT '{}'::jsonb,
    normalized_attributes JSONB DEFAULT '{}'::jsonb
);

CREATE INDEX IF NOT EXISTS idx_canonical_opp_type ON public.canonical_opportunities(type);
CREATE INDEX IF NOT EXISTS idx_canonical_opp_district ON public.canonical_opportunities(district);
CREATE INDEX IF NOT EXISTS idx_canonical_entities_type ON public.canonical_entities(entity_type);

-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
-- 4. OPPORTUNITY PROVENANCE & ALTERNATIVE SOURCE MAPPINGS
-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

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

CREATE TABLE IF NOT EXISTS public.canonical_entity_sources (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    canonical_id TEXT NOT NULL REFERENCES public.canonical_entities(canonical_id) ON DELETE CASCADE,
    source_id TEXT NOT NULL,
    source_name TEXT NOT NULL,
    source_url TEXT NOT NULL,
    source_type TEXT NOT NULL,
    authority_level TEXT NOT NULL DEFAULT 'MEDIUM',
    discovered_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    last_checked_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    raw_title TEXT NOT NULL,
    raw_snippet TEXT
);

CREATE INDEX IF NOT EXISTS idx_prov_canonical_id ON public.opportunity_provenance_sources(canonical_opportunity_id);
CREATE INDEX IF NOT EXISTS idx_entity_sources_canonical ON public.canonical_entity_sources(canonical_id);

-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
-- 5. REAL-TIME OPPORTUNITY DATA CHANGE EVENTS & VERSION HISTORY
-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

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

CREATE TABLE IF NOT EXISTS public.data_change_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    canonical_id TEXT NOT NULL REFERENCES public.canonical_entities(canonical_id) ON DELETE CASCADE,
    field_name TEXT NOT NULL,
    old_value TEXT,
    new_value TEXT,
    change_source TEXT NOT NULL DEFAULT 'INGESTION_CONNECTOR',
    impact_level TEXT NOT NULL DEFAULT 'MEDIUM',
    summary_text TEXT NOT NULL,
    detected_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_change_events_opp ON public.data_change_events(opportunity_id);
CREATE INDEX IF NOT EXISTS idx_change_history_canonical ON public.data_change_history(canonical_id);

-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
-- 6. MODERATION & MANUAL DATA REVIEW QUEUE
-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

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

CREATE TABLE IF NOT EXISTS public.manual_data_review_queue (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    candidate_source_id TEXT NOT NULL,
    candidate_title TEXT NOT NULL,
    candidate_organization TEXT NOT NULL,
    candidate_url TEXT NOT NULL,
    entity_type TEXT NOT NULL,
    review_status TEXT NOT NULL DEFAULT 'UNDER_REVIEW',
    flagged_reasons JSONB DEFAULT '[]'::jsonb,
    scam_risk_score INT DEFAULT 0,
    submitted_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    reviewed_at TIMESTAMPTZ,
    reviewed_by TEXT,
    moderator_notes TEXT
);

CREATE INDEX IF NOT EXISTS idx_mod_review_status ON public.moderation_review_queue(review_status);
CREATE INDEX IF NOT EXISTS idx_manual_review_status ON public.manual_data_review_queue(review_status);

-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
-- 7. SEARCH QUERY ANALYTICS (PRIVACY-SAFE AGGREGATE ONLY)
-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

CREATE TABLE IF NOT EXISTS public.search_query_analytics (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    normalized_query TEXT NOT NULL,
    query_intent TEXT NOT NULL,
    matched_category TEXT,
    result_count INT NOT NULL DEFAULT 0,
    searched_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
-- ROW LEVEL SECURITY (RLS) POLICIES - 100% TYPE-SAFE
-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

ALTER TABLE public.external_sources ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.data_connectors ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.source_sync_runs ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.data_ingestion_audits ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.canonical_opportunities ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.canonical_entities ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.opportunity_provenance_sources ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.canonical_entity_sources ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.data_change_events ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.data_change_history ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.moderation_review_queue ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.manual_data_review_queue ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.search_query_analytics ENABLE ROW LEVEL SECURITY;

-- Drop and recreate policies to ensure clean idempotent state without errors
DROP POLICY IF EXISTS "Public Read Active Sources" ON public.external_sources;
CREATE POLICY "Public Read Active Sources" ON public.external_sources
    FOR SELECT USING (is_active = true);

DROP POLICY IF EXISTS "Public Read Active Connectors" ON public.data_connectors;
CREATE POLICY "Public Read Active Connectors" ON public.data_connectors
    FOR SELECT USING (is_active = true);

DROP POLICY IF EXISTS "Public Read Sync Runs" ON public.source_sync_runs;
CREATE POLICY "Public Read Sync Runs" ON public.source_sync_runs
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "Public Read Ingestion Audits" ON public.data_ingestion_audits;
CREATE POLICY "Public Read Ingestion Audits" ON public.data_ingestion_audits
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "Public Read Active Opportunities" ON public.canonical_opportunities;
CREATE POLICY "Public Read Active Opportunities" ON public.canonical_opportunities
    FOR SELECT USING (is_active = true);

DROP POLICY IF EXISTS "Public Read Canonical Entities" ON public.canonical_entities;
CREATE POLICY "Public Read Canonical Entities" ON public.canonical_entities
    FOR SELECT USING (is_active = true);

DROP POLICY IF EXISTS "Public Read Opportunity Provenance" ON public.opportunity_provenance_sources;
CREATE POLICY "Public Read Opportunity Provenance" ON public.opportunity_provenance_sources
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "Public Read Canonical Sources" ON public.canonical_entity_sources;
CREATE POLICY "Public Read Canonical Sources" ON public.canonical_entity_sources
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "Public Read Data Changes" ON public.data_change_events;
CREATE POLICY "Public Read Data Changes" ON public.data_change_events
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "Public Read Data Change History" ON public.data_change_history;
CREATE POLICY "Public Read Data Change History" ON public.data_change_history
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "Public Read Moderation Queue" ON public.moderation_review_queue;
CREATE POLICY "Public Read Moderation Queue" ON public.moderation_review_queue
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "Public Read Review Queue" ON public.manual_data_review_queue;
CREATE POLICY "Public Read Review Queue" ON public.manual_data_review_queue
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "Allow Anonymous Query Log Insert" ON public.search_query_analytics;
CREATE POLICY "Allow Anonymous Query Log Insert" ON public.search_query_analytics
    FOR INSERT WITH CHECK (true);

DROP POLICY IF EXISTS "Allow Public Read Query Log" ON public.search_query_analytics;
CREATE POLICY "Allow Public Read Query Log" ON public.search_query_analytics
    FOR SELECT USING (true);

-- Service Role Full Access Policies (Type-Safe against auth.jwt())
DROP POLICY IF EXISTS "Service Role Full Access Sources" ON public.external_sources;
CREATE POLICY "Service Role Full Access Sources" ON public.external_sources
    FOR ALL USING (COALESCE((auth.jwt() ->> 'role'), '') = 'service_role' OR auth.uid() IS NULL);

DROP POLICY IF EXISTS "Service Role Full Access Opportunities" ON public.canonical_opportunities;
CREATE POLICY "Service Role Full Access Opportunities" ON public.canonical_opportunities
    FOR ALL USING (COALESCE((auth.jwt() ->> 'role'), '') = 'service_role' OR auth.uid() IS NULL);

DROP POLICY IF EXISTS "Service Role Full Access Moderation" ON public.moderation_review_queue;
CREATE POLICY "Service Role Full Access Moderation" ON public.moderation_review_queue
    FOR ALL USING (COALESCE((auth.jwt() ->> 'role'), '') = 'service_role' OR auth.uid() IS NULL);

-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
-- INITIAL SEED: OFFICIAL MAHARASHTRA CONNECTORS & SCHEMES
-- +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

INSERT INTO public.external_sources (
    id, name, category, authority_level, base_url, feed_format, verification_tier, rate_limit_per_min, health_status, average_latency_ms, success_rate_percent, is_active
) VALUES
('src_mahadbt_official', 'MahaDBT Official Government Portal', 'GOVERNMENT', 'HIGH', 'https://mahadbt.maharashtra.gov.in', 'JSON_REST', 'OFFICIAL_SOURCE', 120, 'HEALTHY', 120, 99, true),
('src_sppu_university', 'State University Portals (SPPU, Mumbai, DBATU)', 'UNIVERSITY', 'HIGH', 'http://www.unipune.ac.in', 'JSON_REST', 'OFFICIAL_SOURCE', 90, 'HEALTHY', 95, 98, true),
('src_private_foundations', 'Maharashtra Trust & NGO Foundation Directory', 'SCHOLARSHIP_FOUNDATION', 'HIGH', 'https://www.tatatrusts.org', 'JSON_REST', 'OFFICIAL_SOURCE', 60, 'HEALTHY', 160, 97, true),
('src_enterprise_careers', 'Maharashtra Tech & Enterprise Careers Network', 'COMPANY_CAREER', 'HIGH', 'https://cybershield.in/careers', 'JSON_REST', 'OFFICIAL_SOURCE', 100, 'HEALTHY', 110, 100, true),
('src_earn_and_learn', 'Maharashtra University Earn & Learn Scheme', 'CAMPUS_EARN_LEARN', 'HIGH', 'http://www.unipune.ac.in/bsw', 'JSON_REST', 'OFFICIAL_SOURCE', 100, 'HEALTHY', 85, 100, true)
ON CONFLICT (id) DO UPDATE SET
    updated_at = NOW(),
    health_status = EXCLUDED.health_status,
    success_rate_percent = EXCLUDED.success_rate_percent;

INSERT INTO public.data_connectors (
    id, name, organization_name, source_type, connector_type, authority_level, verification_level,
    base_url, canonical_domain, supported_categories, is_active, health_status, rate_limit_requests_per_min
) VALUES
('conn_mahadbt', 'MahaDBT Official Portal', 'Government of Maharashtra', 'GOVERNMENT_PORTAL', 'API', 'HIGH', 'OFFICIAL', 'https://mahadbt.maharashtra.gov.in', 'mahadbt.maharashtra.gov.in', '["SCHOLARSHIP", "EBC_FEE_WAIVER", "HOSTEL_ALLOWANCE"]'::jsonb, true, 'HEALTHY', 120),
('conn_sppu_notices', 'SPPU Circulars & Exam Feeds', 'Savitribai Phule Pune University', 'UNIVERSITY_PORTAL', 'RSS', 'HIGH', 'OFFICIAL', 'http://www.unipune.ac.in', 'unipune.ac.in', '["COLLEGE_NOTICE", "EXAM_TIMETABLE", "ADMISSION"]'::jsonb, true, 'HEALTHY', 60),
('conn_dte_mh', 'DTE Maharashtra Admissions Registry', 'Directorate of Technical Education', 'GOVERNMENT_PORTAL', 'API', 'HIGH', 'OFFICIAL', 'https://dtemaharashtra.gov.in', 'dtemaharashtra.gov.in', '["COLLEGE_CATALOG", "COURSE_OFFERING", "CUTOFF_DATA"]'::jsonb, true, 'HEALTHY', 100),
('conn_persistent_csr', 'Persistent Foundation CSR Grants', 'Persistent Systems Ltd', 'COMPANY', 'API', 'MEDIUM', 'VERIFIED_PARTNER', 'https://www.persistentfoundation.org', 'persistentfoundation.org', '["PRIVATE_SCHOLARSHIP", "TECH_INTERNSHIP"]'::jsonb, true, 'HEALTHY', 30),
('conn_lila_trust', 'Lila Poonawalla Foundation Grants', 'Lila Poonawalla Foundation', 'TRUST', 'HTML', 'MEDIUM', 'VERIFIED_PARTNER', 'https://www.lilapoonawallafoundation.com', 'lilapoonawallafoundation.com', '["PRIVATE_SCHOLARSHIP", "GIRLS_EDUCATION"]'::jsonb, true, 'HEALTHY', 30),
('conn_campus_earn_learn', 'SPPU Karmaveer Bhaurao Patil Earn & Learn', 'SPPU Student Development Board', 'UNIVERSITY_PORTAL', 'API', 'HIGH', 'OFFICIAL', 'http://www.unipune.ac.in/earn_and_learn', 'unipune.ac.in', '["EARN_AND_LEARN", "CAMPUS_JOB"]'::jsonb, true, 'HEALTHY', 60)
ON CONFLICT (id) DO UPDATE SET
    updated_at = NOW(),
    health_status = EXCLUDED.health_status,
    data_quality_score = EXCLUDED.data_quality_score;

-- =========================================================================================
-- END OF ALL-IN-ONE MASTER MIGRATION (PHASES 13 THROUGH 18)
-- =========================================================================================
