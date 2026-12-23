-- ============================================================================
-- SPEC Platform — Migration V6: Adição de Nível de Suporte Pedagógico (Scaffolding)
-- Permite distinguir formalmente produção autônoma de repetição guiada
-- Padrão retrocompatível conservador: 'NOT_RECORDED'
-- ============================================================================

ALTER TABLE student_skill_evidence 
ADD COLUMN scaffolding_level VARCHAR(30) NOT NULL DEFAULT 'NOT_RECORDED';

CREATE INDEX idx_student_skill_evidence_scaffolding 
ON student_skill_evidence (student_profile_id, competence_id, scaffolding_level);
