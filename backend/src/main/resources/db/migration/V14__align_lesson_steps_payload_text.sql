-- =========================================================================
-- Flyway Migration V14: Align lesson_steps.payload column with JPA Text Converter
-- Ensures Hibernate ddl-auto=validate matches LessonStep (@Convert JsonMapConverter)
-- cleanly on PostgreSQL 16 (Neon / Render) while preserving existing payloads.
-- =========================================================================

ALTER TABLE lesson_steps
    ALTER COLUMN payload TYPE TEXT USING payload::text,
    ALTER COLUMN payload SET DEFAULT '{}';
