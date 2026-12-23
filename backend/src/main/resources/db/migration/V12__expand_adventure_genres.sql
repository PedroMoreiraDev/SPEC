-- ============================================================================
-- SPEC PLATFORM — MIGRATION V12: EXPANDED 10-GENRE ADVENTURE LIBRARY
-- Compatibilidade: PostgreSQL 16 (produção) & H2 2.2+ MODE=PostgreSQL (dev/test)
-- ============================================================================

-- Garante que a coluna genre aceite os 10 gêneros literários expandidos
ALTER TABLE adventure_stories DROP CONSTRAINT IF EXISTS adventure_stories_genre_check;
ALTER TABLE adventure_stories DROP CONSTRAINT IF EXISTS chk_adventure_genre;

-- Garante comprimento suficiente para slugs de gênero compostos (ex.: COMEDY_SLICE_OF_LIFE)
ALTER TABLE adventure_stories ALTER COLUMN genre TYPE VARCHAR(64);
