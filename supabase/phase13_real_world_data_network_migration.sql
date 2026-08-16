-- =========================================================================================
-- MAHARASHTRA STUDENT CONNECT - PHASE 13 MASTER DATABASE MIGRATION
-- REAL-WORLD DATA INTEGRATION, TRUSTED CONNECTOR & UNIFIED SEARCH NETWORK
-- =========================================================================================

-- 1. DATA CONNECTORS & SOURCE REGISTRY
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
    last_successful_sync TIMESTAMPTZ,
    last_failed_sync TIMESTAMPTZ,
    last_error TEXT,
    consecutive_failures INT NOT NULL DEFAULT 0,
    average_latency_ms INT NOT NULL DEFAULT 120,
    data_quality_score INT NOT NULL DEFAULT 95,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_connectors_health ON public.data_connectors(health_status);
CREATE INDEX IF NOT EXISTS idx_connectors_type ON public.data_connectors(source_type);

ALTER TABLE public.data_connectors ENABLE ROW LEVEL SECURITY;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Public Read Active Connectors') THEN
        CREATE POLICY "Public Read Active Connectors" ON public.data_connectors
            FOR SELECT USING (is_active = true);
    END IF;
END $$;

-- 2. DATA INGESTION AUDIT RUNS
CREATE TABLE IF NOT EXISTS public.data_ingestion_audits (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    connector_id TEXT NOT NULL REFERENCES public.data_connectors(id) ON DELETE CASCADE,
    source_name TEXT NOT NULL,
    started_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    completed_at TIMESTAMPTZ,
    status TEXT NOT NULL DEFAULT 'RUNNING', -- RUNNING, SUCCESS, FAILED, DEGRADED, RATE_LIMITED
    records_discovered INT NOT NULL DEFAULT 0,
    records_accepted INT NOT NULL DEFAULT 0,
    records_rejected INT NOT NULL DEFAULT 0,
    duplicates_detected INT NOT NULL DEFAULT 0,
    execution_time_ms BIGINT NOT NULL DEFAULT 0,
    data_quality_score INT NOT NULL DEFAULT 90,
    warning_messages JSONB DEFAULT '[]'::jsonb,
    error_message TEXT
);

CREATE INDEX IF NOT EXISTS idx_ingestion_connector ON public.data_ingestion_audits(connector_id);
CREATE INDEX IF NOT EXISTS idx_ingestion_started ON public.data_ingestion_audits(started_at DESC);

ALTER TABLE public.data_ingestion_audits ENABLE ROW LEVEL SECURITY;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Public Read Ingestion Audits') THEN
        CREATE POLICY "Public Read Ingestion Audits" ON public.data_ingestion_audits
            FOR SELECT USING (true);
    END IF;
END $$;

-- 3. CANONICAL ENTITY REGISTRY & PROVENANCE GRAPH
CREATE TABLE IF NOT EXISTS public.canonical_entities (
    canonical_id TEXT PRIMARY KEY,
    entity_type TEXT NOT NULL, -- SCHOLARSHIP, JOB, INTERNSHIP, EARN_AND_LEARN, COLLEGE, COURSE, NOTICE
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

CREATE INDEX IF NOT EXISTS idx_canonical_type ON public.canonical_entities(entity_type);
CREATE INDEX IF NOT EXISTS idx_canonical_fingerprint ON public.canonical_entities(content_fingerprint_sha256);
CREATE INDEX IF NOT EXISTS idx_canonical_org ON public.canonical_entities(organization_name);

ALTER TABLE public.canonical_entities ENABLE ROW LEVEL SECURITY;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Public Read Canonical Entities') THEN
        CREATE POLICY "Public Read Canonical Entities" ON public.canonical_entities
            FOR SELECT USING (is_active = true);
    END IF;
END $$;

-- 4. CANONICAL ENTITY SOURCE MAPPINGS (Multi-source Provenance)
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

CREATE INDEX IF NOT EXISTS idx_entity_sources_canonical ON public.canonical_entity_sources(canonical_id);

ALTER TABLE public.canonical_entity_sources ENABLE ROW LEVEL SECURITY;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Public Read Canonical Sources') THEN
        CREATE POLICY "Public Read Canonical Sources" ON public.canonical_entity_sources
            FOR SELECT USING (true);
    END IF;
END $$;

-- 5. DATA CHANGE & VERSION DETECTION LOG
CREATE TABLE IF NOT EXISTS public.data_change_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    canonical_id TEXT NOT NULL REFERENCES public.canonical_entities(canonical_id) ON DELETE CASCADE,
    field_name TEXT NOT NULL, -- DEADLINE, STIPEND, ELIGIBILITY, STATUS, URL, REQUIREMENTS
    old_value TEXT,
    new_value TEXT,
    change_source TEXT NOT NULL DEFAULT 'INGESTION_CONNECTOR',
    impact_level TEXT NOT NULL DEFAULT 'MEDIUM', -- LOW, MEDIUM, HIGH, CRITICAL
    summary_text TEXT NOT NULL,
    detected_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_change_history_canonical ON public.data_change_history(canonical_id);

ALTER TABLE public.data_change_history ENABLE ROW LEVEL SECURITY;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Public Read Data Change History') THEN
        CREATE POLICY "Public Read Data Change History" ON public.data_change_history
            FOR SELECT USING (true);
    END IF;
END $$;

-- 6. MANUAL DATA REVIEW & VERIFICATION QUEUE
CREATE TABLE IF NOT EXISTS public.manual_data_review_queue (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    candidate_source_id TEXT NOT NULL,
    candidate_title TEXT NOT NULL,
    candidate_organization TEXT NOT NULL,
    candidate_url TEXT NOT NULL,
    entity_type TEXT NOT NULL,
    review_status TEXT NOT NULL DEFAULT 'UNDER_REVIEW', -- CANDIDATE, UNDER_REVIEW, VERIFIED, REJECTED, SUSPICIOUS
    flagged_reasons JSONB DEFAULT '[]'::jsonb,
    scam_risk_score INT DEFAULT 0,
    submitted_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    reviewed_at TIMESTAMPTZ,
    reviewed_by TEXT,
    moderator_notes TEXT
);

CREATE INDEX IF NOT EXISTS idx_review_queue_status ON public.manual_data_review_queue(review_status);

ALTER TABLE public.manual_data_review_queue ENABLE ROW LEVEL SECURITY;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Public Read Review Queue') THEN
        CREATE POLICY "Public Read Review Queue" ON public.manual_data_review_queue
            FOR SELECT USING (true);
    END IF;
END $$;

-- 7. SEARCH QUERY ANALYTICS (PRIVACY-SAFE AGGREGATE ONLY)
CREATE TABLE IF NOT EXISTS public.search_query_analytics (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    normalized_query TEXT NOT NULL,
    query_intent TEXT NOT NULL,
    matched_category TEXT,
    result_count INT NOT NULL DEFAULT 0,
    searched_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

ALTER TABLE public.search_query_analytics ENABLE ROW LEVEL SECURITY;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Allow Anonymous Query Log Insert') THEN
        CREATE POLICY "Allow Anonymous Query Log Insert" ON public.search_query_analytics
            FOR INSERT WITH CHECK (true);
    END IF;
END $$;

-- =========================================================================================
-- INITIAL SEED: OFFICIAL MAHARASHTRA CONNECTORS
-- =========================================================================================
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
-- END OF PHASE 13 DATABASE MIGRATION
-- =========================================================================================
