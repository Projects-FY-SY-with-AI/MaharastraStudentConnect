-- ==============================================================================
-- PHASE 16: AI-NATIVE STUDENT COPILOT & MULTI-MODEL INTELLIGENCE SYSTEM
-- ==============================================================================

-- 1. AI Conversations Table
CREATE TABLE IF NOT EXISTS ai_conversations (
    id TEXT PRIMARY KEY,
    student_id TEXT NOT NULL,
    title TEXT NOT NULL,
    task_type TEXT NOT NULL,
    created_at BIGINT NOT NULL DEFAULT (extract(epoch from now()) * 1000),
    updated_at BIGINT NOT NULL DEFAULT (extract(epoch from now()) * 1000)
);

CREATE INDEX IF NOT EXISTS idx_ai_conversations_student ON ai_conversations (student_id);
CREATE INDEX IF NOT EXISTS idx_ai_conversations_updated ON ai_conversations (updated_at DESC);

-- 2. AI Messages Table
CREATE TABLE IF NOT EXISTS ai_messages (
    id TEXT PRIMARY KEY,
    conversation_id TEXT NOT NULL REFERENCES ai_conversations(id) ON DELETE CASCADE,
    sender_role TEXT NOT NULL, -- SYSTEM, USER, ASSISTANT, TOOL
    text TEXT NOT NULL,
    provider_name TEXT DEFAULT '',
    model_name TEXT DEFAULT '',
    confidence TEXT DEFAULT 'VERIFIED_FACT',
    latency_ms BIGINT DEFAULT 0,
    is_fallback BOOLEAN DEFAULT FALSE,
    timestamp BIGINT NOT NULL DEFAULT (extract(epoch from now()) * 1000)
);

CREATE INDEX IF NOT EXISTS idx_ai_messages_conv ON ai_messages (conversation_id);
CREATE INDEX IF NOT EXISTS idx_ai_messages_time ON ai_messages (timestamp ASC);

-- 3. AI Memory Items (User-Controlled)
CREATE TABLE IF NOT EXISTS ai_memory_items (
    id TEXT PRIMARY KEY,
    student_id TEXT NOT NULL,
    category TEXT NOT NULL,
    memory_key TEXT NOT NULL,
    memory_value TEXT NOT NULL,
    summary TEXT NOT NULL,
    is_consented BOOLEAN DEFAULT TRUE,
    created_at BIGINT NOT NULL DEFAULT (extract(epoch from now()) * 1000)
);

CREATE INDEX IF NOT EXISTS idx_ai_memory_student ON ai_memory_items (student_id);
CREATE INDEX IF NOT EXISTS idx_ai_memory_cat ON ai_memory_items (category);

-- 4. AI Context Audit Log (Privacy Transparency)
CREATE TABLE IF NOT EXISTS ai_context_audit (
    id TEXT PRIMARY KEY,
    student_id TEXT NOT NULL,
    task_id TEXT NOT NULL,
    task_type TEXT NOT NULL,
    categories_used_csv TEXT NOT NULL,
    sensitive_consent_granted BOOLEAN DEFAULT FALSE,
    timestamp BIGINT NOT NULL DEFAULT (extract(epoch from now()) * 1000)
);

CREATE INDEX IF NOT EXISTS idx_ai_audit_student ON ai_context_audit (student_id);
CREATE INDEX IF NOT EXISTS idx_ai_audit_time ON ai_context_audit (timestamp DESC);

-- 5. AI Usage & Provider Health Metrics
CREATE TABLE IF NOT EXISTS ai_usage_metrics (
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

CREATE INDEX IF NOT EXISTS idx_ai_metrics_provider ON ai_usage_metrics (provider_name);
CREATE INDEX IF NOT EXISTS idx_ai_metrics_task ON ai_usage_metrics (task_type);

-- 6. AI Provider Health Records
CREATE TABLE IF NOT EXISTS ai_provider_health (
    provider_name TEXT PRIMARY KEY,
    is_healthy BOOLEAN NOT NULL,
    latency_ms BIGINT NOT NULL DEFAULT 0,
    active_model TEXT NOT NULL DEFAULT '',
    circuit_state TEXT NOT NULL DEFAULT 'CLOSED',
    failure_count INT NOT NULL DEFAULT 0,
    last_checked_timestamp BIGINT NOT NULL,
    error_detail TEXT
);

-- 7. Proactive Briefings & Action Plans
CREATE TABLE IF NOT EXISTS ai_generated_briefings (
    id TEXT PRIMARY KEY,
    student_id TEXT NOT NULL,
    greeting TEXT NOT NULL,
    urgent_deadlines_count INT DEFAULT 0,
    matched_scholarships_count INT DEFAULT 0,
    matched_internships_count INT DEFAULT 0,
    skill_suggestions_csv TEXT DEFAULT '',
    action_plan_summary TEXT DEFAULT '',
    raw_advice TEXT DEFAULT '',
    timestamp BIGINT NOT NULL DEFAULT (extract(epoch from now()) * 1000)
);

CREATE INDEX IF NOT EXISTS idx_ai_briefings_student ON ai_generated_briefings (student_id);

CREATE TABLE IF NOT EXISTS ai_action_plans (
    id TEXT PRIMARY KEY,
    student_id TEXT NOT NULL,
    today_json TEXT NOT NULL DEFAULT '[]',
    this_week_json TEXT NOT NULL DEFAULT '[]',
    this_month_json TEXT NOT NULL DEFAULT '[]',
    created_at BIGINT NOT NULL DEFAULT (extract(epoch from now()) * 1000)
);

CREATE INDEX IF NOT EXISTS idx_ai_action_plans_student ON ai_action_plans (student_id);

-- 8. AI Privacy & Context Consents
CREATE TABLE IF NOT EXISTS ai_privacy_consents (
    student_id TEXT PRIMARY KEY,
    allow_academic_profile BOOLEAN DEFAULT TRUE,
    allow_skills_and_career BOOLEAN DEFAULT TRUE,
    allow_scholarship_eligibility BOOLEAN DEFAULT TRUE,
    allow_income_info BOOLEAN DEFAULT FALSE,
    allow_caste_category BOOLEAN DEFAULT FALSE,
    allow_resume_info BOOLEAN DEFAULT TRUE,
    allow_application_history BOOLEAN DEFAULT TRUE,
    allow_saved_opportunities BOOLEAN DEFAULT TRUE,
    allow_district_location BOOLEAN DEFAULT TRUE,
    allow_memory_personalization BOOLEAN DEFAULT TRUE,
    updated_at BIGINT NOT NULL DEFAULT (extract(epoch from now()) * 1000)
);

-- Row Level Security (RLS) Policies
ALTER TABLE ai_conversations ENABLE ROW LEVEL SECURITY;
ALTER TABLE ai_messages ENABLE ROW LEVEL SECURITY;
ALTER TABLE ai_memory_items ENABLE ROW LEVEL SECURITY;
ALTER TABLE ai_context_audit ENABLE ROW LEVEL SECURITY;
ALTER TABLE ai_generated_briefings ENABLE ROW LEVEL SECURITY;
ALTER TABLE ai_action_plans ENABLE ROW LEVEL SECURITY;
ALTER TABLE ai_privacy_consents ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Students can access their own AI conversations"
ON ai_conversations FOR ALL USING (auth.uid() = student_id);

CREATE POLICY "Students can access their own AI messages"
ON ai_messages FOR ALL USING (
    EXISTS (SELECT 1 FROM ai_conversations c WHERE c.id = conversation_id AND c.student_id = auth.uid())
);

CREATE POLICY "Students can manage their own AI memory"
ON ai_memory_items FOR ALL USING (auth.uid() = student_id);

CREATE POLICY "Students can view their context audits"
ON ai_context_audit FOR SELECT USING (auth.uid() = student_id);

CREATE POLICY "Students can view their own briefings"
ON ai_generated_briefings FOR ALL USING (auth.uid() = student_id);

CREATE POLICY "Students can manage their own action plans"
ON ai_action_plans FOR ALL USING (auth.uid() = student_id);

CREATE POLICY "Students can manage their own AI privacy consent"
ON ai_privacy_consents FOR ALL USING (auth.uid() = student_id);
