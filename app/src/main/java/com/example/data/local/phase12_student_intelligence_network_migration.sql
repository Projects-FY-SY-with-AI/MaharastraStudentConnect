-- ============================================================================
-- MAHARASHTRA STUDENT CONNECT - PHASE 12 SUPABASE MIGRATION
-- MAHARASHTRA STUDENT INTELLIGENCE NETWORK & PRIVACY-PRESERVING ANALYTICS
-- ============================================================================

-- 1. District Intelligence Snapshots
CREATE TABLE IF NOT EXISTS public.district_intelligence_snapshots (
    district_name VARCHAR(100) PRIMARY KEY,
    active_opportunities_count INT DEFAULT 0,
    internships_count INT DEFAULT 0,
    full_time_jobs_count INT DEFAULT 0,
    active_scholarships_count INT DEFAULT 0,
    earn_and_learn_count INT DEFAULT 0,
    top_demanded_skills JSONB DEFAULT '[]'::jsonb,
    top_hiring_industries JSONB DEFAULT '[]'::jsonb,
    trend_summary TEXT,
    confidence VARCHAR(50) DEFAULT 'HIGH',
    freshness VARCHAR(50) DEFAULT 'REALTIME',
    last_calculated_at TIMESTAMPTZ DEFAULT NOW()
);

-- 2. Skill Demand Snapshots
CREATE TABLE IF NOT EXISTS public.skill_demand_snapshots (
    skill_name VARCHAR(150) PRIMARY KEY,
    domain VARCHAR(100) NOT NULL,
    overall_demand_level VARCHAR(50) NOT NULL,
    active_opportunity_count INT DEFAULT 0,
    remote_opportunities_count INT DEFAULT 0,
    growth_trend VARCHAR(50) DEFAULT 'STEADY',
    district_demand_map JSONB DEFAULT '{}'::jsonb,
    top_hiring_industries JSONB DEFAULT '[]'::jsonb,
    confidence VARCHAR(50) DEFAULT 'HIGH',
    last_updated_iso VARCHAR(50) NOT NULL
);

-- 3. Career Trend Snapshots & Historical Timeline
CREATE TABLE IF NOT EXISTS public.career_trend_snapshots (
    career_domain VARCHAR(100) PRIMARY KEY,
    observation_period VARCHAR(100) NOT NULL,
    trend_direction VARCHAR(50) DEFAULT 'INCREASING',
    growth_rate_percentage INT DEFAULT 0,
    sample_size_total INT DEFAULT 0,
    data_points JSONB DEFAULT '[]'::jsonb,
    confidence VARCHAR(50) DEFAULT 'HIGH',
    last_updated TIMESTAMPTZ DEFAULT NOW()
);

-- 4. Student Career Action Plans
CREATE TABLE IF NOT EXISTS public.career_action_plans (
    student_id VARCHAR(100) PRIMARY KEY,
    career_goal VARCHAR(150) NOT NULL,
    plan_title VARCHAR(200) NOT NULL,
    tasks JSONB DEFAULT '[]'::jsonb,
    generated_at TIMESTAMPTZ DEFAULT NOW()
);

-- 5. Student Readiness Snapshots
CREATE TABLE IF NOT EXISTS public.student_readiness_snapshots (
    student_id VARCHAR(100) PRIMARY KEY,
    overall_readiness_score INT DEFAULT 0,
    overall_status VARCHAR(50) NOT NULL,
    headline TEXT NOT NULL,
    dimensions JSONB DEFAULT '[]'::jsonb,
    top_next_actions JSONB DEFAULT '[]'::jsonb,
    calculated_at TIMESTAMPTZ DEFAULT NOW(),
    confidence VARCHAR(50) DEFAULT 'HIGH'
);

-- 6. Student Intelligence Preferences
CREATE TABLE IF NOT EXISTS public.student_intelligence_preferences (
    student_id VARCHAR(100) PRIMARY KEY,
    enable_career_insights BOOLEAN DEFAULT TRUE,
    enable_market_trends BOOLEAN DEFAULT TRUE,
    enable_district_intelligence BOOLEAN DEFAULT TRUE,
    enable_personalized_skill_recommendations BOOLEAN DEFAULT TRUE,
    enable_opportunity_trend_alerts BOOLEAN DEFAULT TRUE,
    enable_anonymous_aggregate_contribution BOOLEAN DEFAULT TRUE,
    last_updated TIMESTAMPTZ DEFAULT NOW()
);

-- 7. Intelligence Metadata & Run Logs
CREATE TABLE IF NOT EXISTS public.intelligence_metadata (
    key VARCHAR(100) PRIMARY KEY,
    value TEXT NOT NULL,
    last_sync_time TIMESTAMPTZ DEFAULT NOW()
);

-- ============================================================================
-- ROW LEVEL SECURITY (RLS) POLICIES
-- ============================================================================
ALTER TABLE public.district_intelligence_snapshots ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.skill_demand_snapshots ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.career_trend_snapshots ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.career_action_plans ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.student_readiness_snapshots ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.student_intelligence_preferences ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.intelligence_metadata ENABLE ROW LEVEL SECURITY;

-- Public read for anonymized aggregate snapshots
CREATE POLICY "Public Read District Snapshots"
    ON public.district_intelligence_snapshots FOR SELECT
    USING (true);

CREATE POLICY "Public Read Skill Demand Snapshots"
    ON public.skill_demand_snapshots FOR SELECT
    USING (true);

CREATE POLICY "Public Read Career Trends"
    ON public.career_trend_snapshots FOR SELECT
    USING (true);

-- Student Private Scoped Access for Personal Action Plans and Readiness
CREATE POLICY "Students Manage Own Action Plans"
    ON public.career_action_plans FOR ALL
    USING (auth.uid()::text = student_id);

CREATE POLICY "Students Read Own Readiness Snapshot"
    ON public.student_readiness_snapshots FOR SELECT
    USING (auth.uid()::text = student_id);

CREATE POLICY "Students Manage Intelligence Preferences"
    ON public.student_intelligence_preferences FOR ALL
    USING (auth.uid()::text = student_id);

-- System and Platform Admin for Metadata
CREATE POLICY "Public Read Metadata"
    ON public.intelligence_metadata FOR SELECT
    USING (true);

-- ============================================================================
-- INDEXES FOR LOW-LATENCY QUERYING
-- ============================================================================
CREATE INDEX IF NOT EXISTS idx_skill_demand_domain ON public.skill_demand_snapshots(domain);
CREATE INDEX IF NOT EXISTS idx_career_trend_domain ON public.career_trend_snapshots(career_domain);
