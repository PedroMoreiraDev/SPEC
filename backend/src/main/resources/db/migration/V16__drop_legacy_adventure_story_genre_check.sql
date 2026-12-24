-- =========================================================================
-- Flyway Migration V16: Drop legacy chk_adventure_story_genre from V9
-- Allows all 10 expanded English Adventures genres (FANTASY, SCI_FI, SURVIVAL,
-- HISTORICAL, ADVENTURE, ESPIONAGE, HORROR, ROMANCE_DRAMA, COMEDY_SLICE_OF_LIFE,
-- CRIME_LEGAL) alongside legacy enum values on PostgreSQL 16.
-- =========================================================================

ALTER TABLE adventure_stories
    DROP CONSTRAINT IF EXISTS chk_adventure_story_genre;
