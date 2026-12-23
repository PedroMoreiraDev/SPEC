-- ============================================================================
-- SPEC PLATFORM — MIGRATION V10: SPRINT 1 PERSISTENCE (LESSONS & ADVENTURES)
-- Compatibilidade: PostgreSQL 16 (produção) & H2 2.2+ MODE=PostgreSQL (dev/test)
-- ============================================================================

-- 1. Tabela de conclusões reais de lições estruturadas por estudante
CREATE TABLE IF NOT EXISTS student_lesson_completions (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    student_profile_id UUID NOT NULL REFERENCES student_profiles(id) ON DELETE CASCADE,
    lesson_id UUID NOT NULL REFERENCES lessons(id) ON DELETE CASCADE,
    overall_score INT NOT NULL DEFAULT 100,
    duration_minutes INT NOT NULL DEFAULT 15,
    chunks_saved INT NOT NULL DEFAULT 0,
    production_text TEXT,
    attempts_count INT NOT NULL DEFAULT 1,
    first_completed_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    last_completed_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_student_lesson_completion UNIQUE (student_profile_id, lesson_id),
    CONSTRAINT chk_lesson_completion_score CHECK (overall_score >= 0 AND overall_score <= 100)
);

CREATE INDEX IF NOT EXISTS idx_lesson_completions_student
    ON student_lesson_completions (student_profile_id, last_completed_at DESC);

-- 2. Tabela de finais desbloqueados do English Adventures (sincronizado entre dispositivos)
CREATE TABLE IF NOT EXISTS student_adventure_endings (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    student_profile_id UUID NOT NULL REFERENCES student_profiles(id) ON DELETE CASCADE,
    story_id VARCHAR(64) NOT NULL,
    ending_node_id VARCHAR(64) NOT NULL,
    resolution_type VARCHAR(64),
    unlocked_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_student_adventure_ending UNIQUE (student_profile_id, story_id, ending_node_id)
);

CREATE INDEX IF NOT EXISTS idx_adventure_endings_student_story
    ON student_adventure_endings (student_profile_id, story_id);

-- 3. Normalização de step_type legado da V4 para alinhar com enum Java StepType
UPDATE lesson_steps SET step_type = 'INPUT_READING' WHERE step_type = 'CONTEXT_SETTING';
UPDATE lesson_steps SET step_type = 'INPUT_LISTENING' WHERE step_type = 'DIALOGUE_LISTENING';
UPDATE lesson_steps SET step_type = 'COMPREHENSION' WHERE step_type = 'COMPREHENSION_CHECK';
UPDATE lesson_steps SET step_type = 'PRODUCTION' WHERE step_type = 'GUIDED_PRODUCTION';

-- 4. Garantir todas as 6 histórias canônicas em adventure_stories com URLs corretas de capa
INSERT INTO adventure_stories (id, title, synopsis, genre, target_cefr, cover_image_url, estimated_minutes, initial_node_id, total_nodes)
VALUES
(
    'adv-heathrow-01',
    'The Heathrow Lost Prototype',
    'A high-stakes investigative mystery at London Heathrow Terminal 5. You must recover a briefcase containing sensitive prototypes before the connecting flight takes off.',
    'MYSTERY',
    'B1',
    '/images/adventures/covers/adv-heathrow-01.jpg',
    8,
    'lost-property-desk',
    6
),
(
    'adv-silicon-pitch',
    'The Sand Hill Road Pitch',
    'Present your AI startup to senior venture capital partners in Silicon Valley. Manage aggressive financial pushback, defend customer retention, and secure the Series A term sheet.',
    'EVERYDAY',
    'B2',
    '/images/adventures/covers/adv-silicon-pitch.jpg',
    10,
    'partner-opening',
    6
),
(
    'adv-vienna-express',
    'The Midnight Express to Vienna',
    'Travel through Central Europe on an overnight sleeper train. Resolve a double-booked couchette dispute diplomatically with fellow international passengers.',
    'TRAVEL',
    'A2',
    '/images/adventures/covers/adv-vienna-express.jpg',
    8,
    'couchette-dispute',
    7
)
ON CONFLICT (id) DO NOTHING;

UPDATE adventure_stories SET cover_image_url = '/images/adventures/covers/adv-missing-witness.jpg' WHERE id = 'adv-missing-witness';
UPDATE adventure_stories SET cover_image_url = '/images/adventures/covers/adv-north-sea-survival.jpg' WHERE id = 'adv-north-sea-survival';
UPDATE adventure_stories SET cover_image_url = '/images/adventures/covers/adv-alpine-connection.jpg' WHERE id = 'adv-alpine-connection';
