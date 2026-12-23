-- ============================================================================
-- SPEC Platform — Migration V7: Metadados de Autonomia e Independência Contextual
-- Permite distinguir repetição mecânica do mesmo conteúdo de transferência autônoma real
-- ============================================================================

ALTER TABLE student_skill_evidence 
ADD COLUMN content_signature VARCHAR(128);

ALTER TABLE student_skill_evidence 
ADD COLUMN hints_used INT NOT NULL DEFAULT 0;

ALTER TABLE student_skill_evidence 
ADD COLUMN model_provided BOOLEAN NOT NULL DEFAULT FALSE;

ALTER TABLE student_skill_evidence 
ADD COLUMN translation_provided BOOLEAN NOT NULL DEFAULT FALSE;

CREATE INDEX idx_evidence_student_comp_content 
ON student_skill_evidence(student_profile_id, competence_id, content_signature);
