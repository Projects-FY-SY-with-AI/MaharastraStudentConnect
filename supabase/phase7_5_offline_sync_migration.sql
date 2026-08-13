-- Phase 7.5 Offline-First & Synchronization Metadata Migration
-- Schema extensions for tracking client device sync state, payload versions, and pending action audit logs.

CREATE TABLE IF NOT EXISTS device_sync_state (
    device_id TEXT PRIMARY KEY,
    student_id UUID REFERENCES auth.users(id) ON DELETE CASCADE,
    last_sync_timestamp TIMESTAMPTZ DEFAULT NOW(),
    client_app_version TEXT NOT NULL DEFAULT '1.0.0',
    network_environment TEXT DEFAULT 'ONLINE',
    pending_action_count INT DEFAULT 0,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS sync_versions (
    entity_type TEXT PRIMARY KEY, -- 'SCHOLARSHIP', 'OPPORTUNITY', 'NOTICE'
    current_version_hash TEXT NOT NULL,
    records_count INT NOT NULL DEFAULT 0,
    last_updated_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS pending_offline_actions_audit (
    action_id TEXT PRIMARY KEY,
    student_id UUID REFERENCES auth.users(id) ON DELETE CASCADE,
    action_type TEXT NOT NULL, -- 'SAVE', 'APPLY', 'DISMISS', 'REPORT_ISSUE'
    target_entity_type TEXT NOT NULL,
    target_entity_id TEXT NOT NULL,
    payload JSONB,
    sync_status TEXT DEFAULT 'PENDING',
    created_at TIMESTAMPTZ DEFAULT NOW(),
    synced_at TIMESTAMPTZ
);

-- RLS Policies
ALTER TABLE device_sync_state ENABLE ROW LEVEL SECURITY;
ALTER TABLE pending_offline_actions_audit ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users manage their own device sync state" 
    ON device_sync_state FOR ALL 
    USING (auth.uid() = student_id);

CREATE POLICY "Users manage their own offline action audit logs" 
    ON pending_offline_actions_audit FOR ALL 
    USING (auth.uid() = student_id);
