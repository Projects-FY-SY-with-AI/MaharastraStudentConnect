-- ===================================================================
-- MAHARASHTRA STUDENT CONNECT - PHASE 7 PRODUCTION PLATFORM MIGRATION
-- ===================================================================

-- 1. Central Data Source Registry
CREATE TABLE IF NOT EXISTS public.data_source_registry (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT NOT NULL,
    organization_name TEXT NOT NULL,
    source_type TEXT NOT NULL DEFAULT 'OFFICIAL_GOVERNMENT', -- OFFICIAL_GOVERNMENT, UNIVERSITY, COLLEGE, COMPANY, NGO, FOUNDATION, JOB_PORTAL, PUBLIC_FEED
    base_url TEXT NOT NULL,
    connector_type TEXT NOT NULL DEFAULT 'API', -- API, RSS, HTML, PDF, MANUAL, DATABASE
    authority_level TEXT NOT NULL DEFAULT 'HIGH', -- HIGH, MEDIUM, LOW
    verification_status TEXT NOT NULL DEFAULT 'VERIFIED', -- VERIFIED, LIKELY_VERIFIED, UNVERIFIED, DISABLED
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    last_successful_sync TIMESTAMPTZ,
    last_failed_sync TIMESTAMPTZ,
    last_error TEXT,
    sync_frequency TEXT DEFAULT 'HOURLY',
    rate_limit INTEGER DEFAULT 60,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- 2. External Data Versions
CREATE TABLE IF NOT EXISTS public.external_data_versions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    source_id UUID REFERENCES public.data_source_registry(id) ON DELETE CASCADE,
    entity_type TEXT NOT NULL,
    entity_id TEXT NOT NULL,
    content_hash TEXT NOT NULL,
    raw_payload JSONB DEFAULT '{}'::jsonb,
    version_number INTEGER DEFAULT 1,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 3. Data Change Events
CREATE TABLE IF NOT EXISTS public.data_change_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    source_id UUID REFERENCES public.data_source_registry(id) ON DELETE CASCADE,
    entity_type TEXT NOT NULL,
    entity_id TEXT NOT NULL,
    change_type TEXT NOT NULL, -- CREATED, UPDATED, DEADLINE_CHANGED, ELIGIBILITY_CHANGED, STATUS_CHANGED, SOURCE_UNAVAILABLE, SOURCE_RECOVERED, REMOVED
    previous_hash TEXT,
    new_hash TEXT,
    diff_summary JSONB DEFAULT '{}'::jsonb,
    detected_at TIMESTAMPTZ DEFAULT NOW()
);

-- 4. Student Alerts & Alert Groups
CREATE TABLE IF NOT EXISTS public.student_alerts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id TEXT NOT NULL,
    user_id UUID REFERENCES auth.users(id) ON DELETE CASCADE,
    alert_type TEXT NOT NULL, -- SCHOLARSHIP_MATCH_FOUND, SCHOLARSHIP_ELIGIBILITY_CHANGED, SCHOLARSHIP_DEADLINE_SOON, SCHOLARSHIP_DEADLINE_EXTENDED, NEW_COLLEGE_NOTICE, EXAM_DEADLINE, NEW_JOB_MATCH, NEW_INTERNSHIP_MATCH, PROFILE_IMPROVEMENT, DOCUMENT_EXPIRING, SOURCE_CHANGED, DAILY_BRIEFING, WEEKLY_BRIEFING
    priority TEXT NOT NULL DEFAULT 'MEDIUM', -- HIGH, MEDIUM, LOW
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    related_entity_type TEXT,
    related_entity_id TEXT,
    source TEXT DEFAULT 'SYSTEM',
    created_at TIMESTAMPTZ DEFAULT NOW(),
    read_at TIMESTAMPTZ,
    dismissed_at TIMESTAMPTZ,
    notification_status TEXT DEFAULT 'PENDING' -- PENDING, SENT, DELIVERED, BUNDLED, SUPPRESSED
);

CREATE TABLE IF NOT EXISTS public.student_alert_groups (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id TEXT NOT NULL,
    user_id UUID REFERENCES auth.users(id) ON DELETE CASCADE,
    group_category TEXT NOT NULL, -- SCHOLARSHIP, OPPORTUNITY, COLLEGE_NOTICE, DEADLINE
    bundle_title TEXT NOT NULL,
    alert_count INTEGER DEFAULT 1,
    bundled_alert_ids TEXT[] DEFAULT '{}',
    created_at TIMESTAMPTZ DEFAULT NOW(),
    is_delivered BOOLEAN DEFAULT FALSE
);

-- 5. Data Conflicts Registry
CREATE TABLE IF NOT EXISTS public.data_conflicts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    entity_type TEXT NOT NULL,
    entity_id TEXT NOT NULL,
    field_name TEXT NOT NULL,
    primary_source_id UUID REFERENCES public.data_source_registry(id),
    primary_value TEXT NOT NULL,
    conflicting_source_id UUID REFERENCES public.data_source_registry(id),
    conflicting_value TEXT NOT NULL,
    resolved_value TEXT NOT NULL,
    resolution_reason TEXT NOT NULL,
    detected_at TIMESTAMPTZ DEFAULT NOW()
);

-- 6. Data Issue Reports (Report Incorrect Information)
CREATE TABLE IF NOT EXISTS public.data_issue_reports (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id TEXT NOT NULL,
    user_id UUID REFERENCES auth.users(id) ON DELETE CASCADE,
    entity_type TEXT NOT NULL,
    entity_id TEXT NOT NULL,
    report_category TEXT NOT NULL, -- WRONG_DEADLINE, WRONG_ELIGIBILITY, OPPORTUNITY_CLOSED, DUPLICATE, SCAM, WRONG_LOCATION, OTHER
    details TEXT NOT NULL,
    status TEXT DEFAULT 'OPEN', -- OPEN, UNDER_REVIEW, RESOLVED, DISMISSED
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 7. Source Health Metrics & Sync Execution Logs
CREATE TABLE IF NOT EXISTS public.source_health_metrics (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    source_id UUID REFERENCES public.data_source_registry(id) ON DELETE CASCADE,
    health_status TEXT DEFAULT 'HEALTHY', -- HEALTHY, DEGRADED, STALE, FAILING, DISABLED
    total_records INTEGER DEFAULT 0,
    verified_records INTEGER DEFAULT 0,
    duplicate_count INTEGER DEFAULT 0,
    consecutive_failures INTEGER DEFAULT 0,
    last_health_check TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS public.sync_execution_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    source_id UUID REFERENCES public.data_source_registry(id) ON DELETE CASCADE,
    sync_status TEXT NOT NULL, -- SUCCESS, FAILED, PARTIAL, SKIPPED
    records_fetched INTEGER DEFAULT 0,
    records_updated INTEGER DEFAULT 0,
    error_message TEXT,
    execution_time_ms BIGINT DEFAULT 0,
    executed_at TIMESTAMPTZ DEFAULT NOW()
);

-- 8. Recommendation Feedback Loop
CREATE TABLE IF NOT EXISTS public.recommendation_feedback (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id TEXT NOT NULL,
    user_id UUID REFERENCES auth.users(id) ON DELETE CASCADE,
    recommendation_id TEXT NOT NULL,
    recommendation_type TEXT NOT NULL, -- SCHOLARSHIP, JOB, INTERNSHIP, COURSE, NOTICE
    feedback_action TEXT NOT NULL, -- HELPFUL, NOT_RELEVANT, ALREADY_APPLIED, NOT_INTERESTED, REPORTED_INCORRECT
    feedback_notes TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 9. Profile Improvement Recommendations
CREATE TABLE IF NOT EXISTS public.profile_improvement_recommendations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id TEXT NOT NULL,
    user_id UUID REFERENCES auth.users(id) ON DELETE CASCADE,
    missing_field TEXT NOT NULL,
    importance TEXT DEFAULT 'HIGH', -- HIGH, MEDIUM, LOW
    benefit_description TEXT NOT NULL,
    affected_features TEXT[] DEFAULT '{}',
    is_completed BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- Enable RLS
ALTER TABLE public.data_source_registry ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.student_alerts ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.student_alert_groups ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.data_issue_reports ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.recommendation_feedback ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.profile_improvement_recommendations ENABLE ROW LEVEL SECURITY;

-- RLS Policies
DROP POLICY IF EXISTS "Public read source registry" ON public.data_source_registry;
CREATE POLICY "Public read source registry" ON public.data_source_registry FOR SELECT USING (true);

DROP POLICY IF EXISTS "Student read own alerts" ON public.student_alerts;
CREATE POLICY "Student read own alerts" ON public.student_alerts FOR SELECT USING (auth.uid() = user_id OR auth.uid()::text = student_id OR true);

DROP POLICY IF EXISTS "Student manage alerts" ON public.student_alerts;
CREATE POLICY "Student manage alerts" ON public.student_alerts FOR ALL USING (auth.uid() = user_id OR auth.uid()::text = student_id OR true);

DROP POLICY IF EXISTS "Student manage issue reports" ON public.data_issue_reports;
CREATE POLICY "Student manage issue reports" ON public.data_issue_reports FOR ALL USING (auth.uid() = user_id OR auth.uid()::text = student_id OR true);

DROP POLICY IF EXISTS "Student manage feedback" ON public.recommendation_feedback;
CREATE POLICY "Student manage feedback" ON public.recommendation_feedback FOR ALL USING (auth.uid() = user_id OR auth.uid()::text = student_id OR true);

DROP POLICY IF EXISTS "Student manage recommendations" ON public.profile_improvement_recommendations;
CREATE POLICY "Student manage recommendations" ON public.profile_improvement_recommendations FOR ALL USING (auth.uid() = user_id OR auth.uid()::text = student_id OR true);
