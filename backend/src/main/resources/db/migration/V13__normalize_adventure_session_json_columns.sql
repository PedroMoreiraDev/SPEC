-- =========================================================================
-- Flyway Migration V13: Normalize student_adventure_sessions JSON columns
-- Ensures consistent TEXT JSON serialization via JPA AttributeConverter
-- across PostgreSQL and H2 without double-encoding issues.
-- =========================================================================

ALTER TABLE student_adventure_sessions
    ALTER COLUMN clues_collected TYPE TEXT USING clues_collected::text,
    ALTER COLUMN clues_collected SET DEFAULT '[]',
    ALTER COLUMN characters_met TYPE TEXT USING characters_met::text,
    ALTER COLUMN characters_met SET DEFAULT '[]',
    ALTER COLUMN journal_entries TYPE TEXT USING journal_entries::text,
    ALTER COLUMN journal_entries SET DEFAULT '[]',
    ALTER COLUMN decision_history TYPE TEXT USING decision_history::text,
    ALTER COLUMN decision_history SET DEFAULT '[]',
    ALTER COLUMN free_input_dialogue_log TYPE TEXT USING free_input_dialogue_log::text,
    ALTER COLUMN free_input_dialogue_log SET DEFAULT '[]',
    ALTER COLUMN vocabulary_discovered TYPE TEXT USING vocabulary_discovered::text,
    ALTER COLUMN vocabulary_discovered SET DEFAULT '[]';
