-- ============================================================================
-- SPEC PLATFORM — MIGRATION V9: ENGLISH ADVENTURES PERSISTENCE SCHEMA
-- Compatibilidade: PostgreSQL 16 (produção) & H2 2.2+ MODE=PostgreSQL (dev/test)
-- Governança: Monólito Modular Spring Boot 3 — Domínio English Adventures
-- ============================================================================

-- 1. Catálogo Mestre de Histórias Interativas
CREATE TABLE IF NOT EXISTS adventure_stories (
    id VARCHAR(64) PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    synopsis TEXT NOT NULL,
    genre VARCHAR(64) NOT NULL, -- 'MYSTERY', 'SURVIVAL', 'TRAVEL', 'EVERYDAY', 'HISTORICAL'
    target_cefr VARCHAR(8) NOT NULL, -- 'A1', 'A2', 'B1', 'B2', 'C1', 'C2'
    cover_image_url VARCHAR(512),
    estimated_minutes INT NOT NULL,
    initial_node_id VARCHAR(64) NOT NULL,
    total_nodes INT NOT NULL DEFAULT 1,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_adventure_story_cefr CHECK (target_cefr IN ('A1', 'A2', 'B1', 'B2', 'C1', 'C2')),
    CONSTRAINT chk_adventure_story_genre CHECK (genre IN ('MYSTERY', 'SURVIVAL', 'TRAVEL', 'EVERYDAY', 'HISTORICAL'))
);

CREATE INDEX IF NOT EXISTS idx_adventure_stories_genre_cefr ON adventure_stories(genre, target_cefr);

-- 2. Sessão Rica do Estudante (Com Suporte a Múltiplas Tentativas, Retomada e Case Notebook)
CREATE TABLE IF NOT EXISTS student_adventure_sessions (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    student_profile_id UUID NOT NULL REFERENCES student_profiles(id) ON DELETE CASCADE,
    story_id VARCHAR(64) NOT NULL REFERENCES adventure_stories(id),
    attempt_number INT NOT NULL DEFAULT 1,
    current_node_id VARCHAR(64) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'IN_PROGRESS', -- 'IN_PROGRESS', 'COMPLETED', 'FAILED'
    total_decisions INT DEFAULT 0,
    clues_collected JSONB NOT NULL DEFAULT '[]'::jsonb,
    characters_met JSONB NOT NULL DEFAULT '[]'::jsonb,
    journal_entries JSONB NOT NULL DEFAULT '[]'::jsonb,
    decision_history JSONB NOT NULL DEFAULT '[]'::jsonb,
    free_input_dialogue_log JSONB NOT NULL DEFAULT '[]'::jsonb,
    vocabulary_discovered JSONB NOT NULL DEFAULT '[]'::jsonb,
    version BIGINT NOT NULL DEFAULT 0,
    started_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT chk_adv_session_status CHECK (status IN ('IN_PROGRESS', 'COMPLETED', 'FAILED'))
);

-- Índice único parcial: permite infinitas tentativas anteriores arquivadas (COMPLETED/FAILED),
-- mas garante exatamente ZERO ou UMA sessão ativa (IN_PROGRESS) por estudante por história.
CREATE UNIQUE INDEX IF NOT EXISTS uk_student_story_active 
ON student_adventure_sessions (student_profile_id, story_id) 
WHERE status = 'IN_PROGRESS';

CREATE INDEX IF NOT EXISTS idx_student_adventure_sessions_profile ON student_adventure_sessions (student_profile_id, status);
CREATE INDEX IF NOT EXISTS idx_student_adventure_sessions_story ON student_adventure_sessions (story_id);

-- 3. Vocabulário da Aventura Conectado ao FSRS v4 e LIE
CREATE TABLE IF NOT EXISTS adventure_vocabulary_encounters (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    session_id UUID NOT NULL REFERENCES student_adventure_sessions(id) ON DELETE CASCADE,
    student_profile_id UUID NOT NULL REFERENCES student_profiles(id) ON DELETE CASCADE,
    word_or_chunk VARCHAR(128) NOT NULL,
    cefr_level VARCHAR(8) NOT NULL,
    context_sentence TEXT NOT NULL,
    is_mastered BOOLEAN DEFAULT FALSE,
    sent_to_srs BOOLEAN DEFAULT FALSE,
    srs_card_id UUID REFERENCES srs_cards(id) ON DELETE SET NULL,
    encountered_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_adv_vocab_profile ON adventure_vocabulary_encounters(student_profile_id);
CREATE INDEX IF NOT EXISTS idx_adv_vocab_session ON adventure_vocabulary_encounters(session_id);

-- 4. Seed Canônico das Três Histórias Piloto
INSERT INTO adventure_stories (id, title, synopsis, genre, target_cefr, cover_image_url, estimated_minutes, initial_node_id, total_nodes)
VALUES 
(
    'adv-missing-witness',
    'The Missing Witness',
    'A high-stakes investigative mystery in rain-slicked London. As private detective Vance, interrogate key witnesses, inspect crime scenes and piece together clues before an international corporate trial begins.',
    'MYSTERY',
    'B1',
    '/assets/adventures/missing-witness.jpg',
    40,
    'soho-interview',
    6
),
(
    'adv-north-sea-survival',
    'Stranded on the North Sea Coast',
    'After your boat engine stalls in a violent gale off the Scottish coast, manage hypothermia, secure emergency shelter in an abandoned lighthouse, and transmit a Mayday distress signal.',
    'SURVIVAL',
    'A2',
    '/assets/adventures/north-sea.jpg',
    35,
    'cold-shore-arrival',
    5
),
(
    'adv-alpine-connection',
    'The Alpine Midnight Connection',
    'Travel through Central Europe on an overnight sleeper train. Resolve a high-stakes double-booking dispute with international passengers and navigate a sudden snowstorm reroute to reach Vienna.',
    'TRAVEL',
    'B1',
    '/assets/adventures/alpine-connection.jpg',
    35,
    'couchette-dispute',
    5
)
ON CONFLICT (id) DO NOTHING;
