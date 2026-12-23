CREATE TABLE IF NOT EXISTS tutor_sessions (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    student_profile_id UUID NOT NULL REFERENCES student_profiles(id) ON DELETE CASCADE,
    scenario_type VARCHAR(50) NOT NULL,
    topic VARCHAR(150) NOT NULL,
    target_cefr VARCHAR(10) NOT NULL,
    started_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    ended_at TIMESTAMP WITH TIME ZONE,
    total_audio_seconds INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS tutor_messages (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tutor_session_id UUID NOT NULL REFERENCES tutor_sessions(id) ON DELETE CASCADE,
    sender_type VARCHAR(20) NOT NULL,
    content TEXT NOT NULL,
    audio_url VARCHAR(500),
    pedagogical_feedback JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS mastery_records (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    student_profile_id UUID NOT NULL REFERENCES student_profiles(id) ON DELETE CASCADE,
    skill_category VARCHAR(50) NOT NULL,
    competence_code VARCHAR(100) NOT NULL,
    mastery_score REAL NOT NULL DEFAULT 0.0,
    total_attempts INT NOT NULL DEFAULT 0,
    consecutive_successes INT NOT NULL DEFAULT 0,
    last_evaluated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_student_competence UNIQUE (student_profile_id, skill_category, competence_code)
);

CREATE INDEX IF NOT EXISTS idx_tutor_sessions_student ON tutor_sessions(student_profile_id);
CREATE INDEX IF NOT EXISTS idx_tutor_messages_session ON tutor_messages(tutor_session_id, created_at);
CREATE INDEX IF NOT EXISTS idx_mastery_student ON mastery_records(student_profile_id, skill_category);

