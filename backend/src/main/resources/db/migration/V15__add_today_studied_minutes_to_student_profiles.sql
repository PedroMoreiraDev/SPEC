-- =========================================================================
-- Flyway Migration V15: Add today_studied_minutes to student_profiles
-- Aligns PostgreSQL schema with StudentProfile.todayStudiedMinutes (int NOT NULL DEFAULT 0).
-- =========================================================================

ALTER TABLE student_profiles
    ADD COLUMN IF NOT EXISTS today_studied_minutes INT NOT NULL DEFAULT 0;
