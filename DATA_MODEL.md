# Modelo de Dados e Esquema de Persistência (DATA_MODEL.md) — Auditoria Definitiva
## Arquitetura Relacional, Histórico Auditável e Persistência do LIE

---

## 1. Visão Geral da Arquitetura de Dados

O banco de dados relacional oficial é o **PostgreSQL 16**, mantendo compatibilidade integral com o banco H2 2.2+ (em modo PostgreSQL) utilizado para testes locais e desenvolvimento.

### Divisão entre Fatos Auditáveis e Projeções de Estado:
1. **Fatos Auditáveis (Logs de Eventos com Invalidação Suave):**
   - `student_skill_evidence`: histórico atômico de cada resposta avaliada.
   - `student_language_opportunities`: registro de cada situação em que uma estrutura linguística foi demandada.
   - `student_mistake_occurrences`: registro individual de cada desvio linguístico detectado.
2. **Projeções de Estado (Materialized Projections recalculáveis):**
   - `student_mastery_records`: estado consolidado de domínio da competência ($M_c(t)$).
   - `student_fossilized_patterns`: padrões agregados de erro e cálculo de taxa de persistência.
   - `student_skill_profiles`: matriz desacoplada das 4 habilidades macro (Reading, Listening, Speaking, Writing).
3. **Vocabulário FSRS e Estados Lexicais:**
   - A tabela `srs_cards` recebe campos de SLA sem duplicar o motor de agendamento matemático.

---

## 2. Diagrama Entidade-Relacionamento Completo (ERD)

```mermaid
erDiagram
    users ||--o| student_profiles : "possui"
    student_profiles ||--o{ srs_cards : "coleciona"
    student_profiles ||--o{ tutor_sessions : "participa"
    student_profiles ||--o{ student_skill_evidence : "gera"
    student_profiles ||--o{ student_language_opportunities : "vivencia"
    student_profiles ||--o{ student_mastery_records : "acumula"
    student_profiles ||--o{ student_mistake_occurrences : "comete"
    student_profiles ||--o{ student_fossilized_patterns : "desenvolve"
    student_profiles ||--o| student_skill_profiles : "mantem"
    student_profiles ||--o{ learning_plans : "recebe"
    
    curriculum_competencies ||--o{ student_skill_evidence : "avalia"
    curriculum_competencies ||--o{ student_language_opportunities : "demanda"
    curriculum_competencies ||--o{ student_mastery_records : "projeta"
    curriculum_competencies ||--o| curriculum_competencies : "pre_requisito"
    
    student_mistake_occurrences }o--|| student_language_opportunities : "origem"
    learning_plans ||--o{ planned_activities : "compoe"
```

---

## 3. DDL Canônico da Migração V5 (`V5__learning_intelligence_schema.sql`)

```sql
-- ============================================================================
-- SPEC PLATFORM — MIGRATION V5: LEARNING INTELLIGENCE ENGINE (LIE)
-- Compatibilidade: PostgreSQL 16 (produção) & H2 2.2+ MODE=PostgreSQL (dev)
-- ============================================================================

-- 1. Catálogo Canônico de Competências Atômicas do Currículo CEFR
CREATE TABLE curriculum_competencies (
    id VARCHAR(100) PRIMARY KEY,
    skill_category VARCHAR(50) NOT NULL, -- Fonte da Verdade: 'READING', 'LISTENING', 'SPEAKING', 'WRITING', 'GRAMMAR', 'VOCABULARY'
    target_cefr VARCHAR(10) NOT NULL, -- 'A1', 'A2', 'B1', 'B2', 'C1', 'C2'
    title VARCHAR(200) NOT NULL,
    description TEXT,
    prerequisite_competence_id VARCHAR(100) REFERENCES curriculum_competencies(id),
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_competence_cefr CHECK (target_cefr IN ('A1', 'A2', 'B1', 'B2', 'C1', 'C2')),
    CONSTRAINT chk_competence_skill CHECK (skill_category IN ('READING', 'LISTENING', 'SPEAKING', 'WRITING', 'GRAMMAR', 'VOCABULARY'))
);

CREATE INDEX idx_competencies_cefr_skill ON curriculum_competencies(target_cefr, skill_category);

-- 2. Fonte da Verdade: Log Imutável de Evidências Individuais de Aprendizagem
CREATE TABLE student_skill_evidence (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    student_profile_id UUID NOT NULL REFERENCES student_profiles(id) ON DELETE CASCADE,
    competence_id VARCHAR(100) NOT NULL REFERENCES curriculum_competencies(id),
    interaction_channel VARCHAR(50) NOT NULL, -- 'AUDIO_INPUT', 'AUDIO_OUTPUT', 'TEXT_INPUT', 'TEXT_OUTPUT'
    activity_type VARCHAR(50) NOT NULL, -- 'MULTIPLE_CHOICE', 'CLOZE', 'SYNTAX_RECONSTRUCTION', 'OPEN_WRITING', 'ORAL_CONVERSATION'
    score REAL NOT NULL, -- Escore de qualidade bruta [0.0, 1.0] com suporte a crédito parcial
    cognitive_demand REAL NOT NULL, -- Demanda cognitiva C_k [0.40, 1.00]
    guessing_factor REAL NOT NULL DEFAULT 0.0, -- Fator de chute g_k [0.0, 0.25]
    context_source VARCHAR(50) NOT NULL, -- 'LESSON', 'TUTOR_SESSION', 'EXPLORE_ARTICLE', 'ASSESSMENT'
    source_reference_id VARCHAR(100), -- ID rastreável da lição, mensagem ou exercício
    idempotency_key VARCHAR(128), -- Chave única de idempotência do cliente para proteção contra retries de rede
    evaluation_confidence REAL NOT NULL DEFAULT 1.0, -- Confiança da avaliação [0.0, 1.0]
    evaluator_type VARCHAR(50) NOT NULL DEFAULT 'DETERMINISTIC', -- 'DETERMINISTIC', 'AI_EVALUATOR', 'TEACHER'
    evaluator_version VARCHAR(20) NOT NULL DEFAULT 'v1.0',
    scaffolding_level VARCHAR(30) NOT NULL DEFAULT 'NOT_RECORDED', -- 'NOT_RECORDED', 'AUTONOMOUS', 'LIGHT_SUPPORT', 'GUIDED', 'FULL_SCAFFOLDING' (V6)
    is_valid BOOLEAN NOT NULL DEFAULT TRUE, -- Invalidação suave (soft invalidation)
    invalidated_at TIMESTAMP WITH TIME ZONE,
    invalidated_by VARCHAR(100), -- 'STUDENT_FEEDBACK', 'TEACHER_REVIEW', 'ADMIN_SCRIPT'
    invalidation_reason TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_evidence_score CHECK (score >= 0.0 AND score <= 1.0),
    CONSTRAINT chk_evidence_demand CHECK (cognitive_demand >= 0.40 AND cognitive_demand <= 1.00),
    CONSTRAINT chk_evidence_guessing CHECK (guessing_factor >= 0.0 AND guessing_factor <= 0.25),
    CONSTRAINT chk_evidence_confidence CHECK (evaluation_confidence >= 0.0 AND evaluation_confidence <= 1.0)
);

CREATE INDEX idx_evidence_student_comp_valid ON student_skill_evidence(student_profile_id, competence_id, is_valid);
CREATE INDEX idx_evidence_created_at ON student_skill_evidence(created_at);
CREATE UNIQUE INDEX idx_evidence_idempotency ON student_skill_evidence(student_profile_id, idempotency_key);

-- 3. Projeção Materializada: Estado Consolidado de Domínio por Competência
CREATE TABLE student_mastery_records (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    student_profile_id UUID NOT NULL REFERENCES student_profiles(id) ON DELETE CASCADE,
    competence_id VARCHAR(100) NOT NULL REFERENCES curriculum_competencies(id),
    mastery_score REAL, -- NULL quando NOT_EVALUATED, REAL em [0.0, 1.0] quando avaliado
    confidence_score REAL NOT NULL DEFAULT 0.0, -- Confiança estatística em [0.0, 1.0]
    total_attempts INT NOT NULL DEFAULT 0,
    successful_attempts INT NOT NULL DEFAULT 0,
    consecutive_successes INT NOT NULL DEFAULT 0,
    high_demand_attempts INT NOT NULL DEFAULT 0, -- Tentativas com C_k >= 0.85 (Speaking/Writing)
    status VARCHAR(30) NOT NULL DEFAULT 'NOT_EVALUATED', -- 'NOT_EVALUATED', 'INSUFFICIENT_EVIDENCE', 'IN_PROGRESS', 'STRUGGLING', 'MASTERED'
    last_evaluated_at TIMESTAMP WITH TIME ZONE,
    version BIGINT NOT NULL DEFAULT 0, -- Controle de concorrência com Locking Otimista
    CONSTRAINT uq_student_competence UNIQUE (student_profile_id, competence_id),
    CONSTRAINT chk_mastery_score CHECK (mastery_score IS NULL OR (mastery_score >= 0.0 AND mastery_score <= 1.0)),
    CONSTRAINT chk_mastery_confidence CHECK (confidence_score >= 0.0 AND confidence_score <= 1.0),
    CONSTRAINT chk_mastery_status CHECK (status IN ('NOT_EVALUATED', 'INSUFFICIENT_EVIDENCE', 'IN_PROGRESS', 'STRUGGLING', 'MASTERED'))
);

CREATE INDEX idx_mastery_student_status ON student_mastery_records(student_profile_id, status);

-- 4. Fonte da Verdade: Registro de Oportunidades de Uso Linguístico
CREATE TABLE student_language_opportunities (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    student_profile_id UUID NOT NULL REFERENCES student_profiles(id) ON DELETE CASCADE,
    competence_id VARCHAR(100) NOT NULL REFERENCES curriculum_competencies(id),
    sub_category VARCHAR(100) NOT NULL,
    context_source VARCHAR(50) NOT NULL, -- 'TUTOR_SESSION', 'LESSON_STEP', 'WRITING_SUBMISSION'
    source_reference_id VARCHAR(100),
    idempotency_key VARCHAR(128),
    outcome VARCHAR(30) NOT NULL, -- 'SUCCESS', 'ERROR', 'VALID_VARIATION', 'AMBIGUOUS', 'TRANSCRIPTION_ERROR', 'INCONCLUSIVE'
    is_valid BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_opportunity_student UNIQUE (id, student_profile_id),
    CONSTRAINT chk_opportunity_outcome CHECK (outcome IN ('SUCCESS', 'ERROR', 'VALID_VARIATION', 'AMBIGUOUS', 'TRANSCRIPTION_ERROR', 'INCONCLUSIVE'))
);

CREATE INDEX idx_opportunities_calc ON student_language_opportunities(student_profile_id, sub_category, is_valid, outcome);
CREATE UNIQUE INDEX idx_opportunity_idempotency ON student_language_opportunities(student_profile_id, idempotency_key);

-- 5. Fonte da Verdade: Log Individual de Ocorrências de Desvios Linguísticos
CREATE TABLE student_mistake_occurrences (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    opportunity_id UUID,
    student_profile_id UUID NOT NULL,
    error_category VARCHAR(50) NOT NULL, -- 'L1_TRANSFER', 'VERB_TENSE', 'PREPOSITION', 'PHONOLOGY', 'LEXICAL'
    sub_category VARCHAR(100) NOT NULL,
    original_segment TEXT NOT NULL,
    suggested_segment TEXT NOT NULL,
    context_phrase TEXT,
    severity VARCHAR(20) NOT NULL DEFAULT 'MEDIUM', -- 'HIGH', 'MEDIUM', 'LOW'
    evaluation_confidence REAL NOT NULL DEFAULT 1.0,
    is_valid BOOLEAN NOT NULL DEFAULT TRUE, -- Invalidação suave
    invalidated_at TIMESTAMP WITH TIME ZONE,
    invalidated_by VARCHAR(100),
    invalidation_reason TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_mistake_opportunity_student FOREIGN KEY (opportunity_id, student_profile_id) REFERENCES student_language_opportunities(id, student_profile_id) ON DELETE CASCADE,
    CONSTRAINT fk_mistake_student FOREIGN KEY (student_profile_id) REFERENCES student_profiles(id) ON DELETE CASCADE,
    CONSTRAINT chk_mistake_severity CHECK (severity IN ('HIGH', 'MEDIUM', 'LOW')),
    CONSTRAINT chk_mistake_confidence CHECK (evaluation_confidence >= 0.0 AND evaluation_confidence <= 1.0)
);

CREATE INDEX idx_mistake_occurrences_valid ON student_mistake_occurrences(student_profile_id, sub_category, is_valid);

-- 6. Projeção Materializada: Padrões Fósseis Recorrentes
CREATE TABLE student_fossilized_patterns (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    student_profile_id UUID NOT NULL REFERENCES student_profiles(id) ON DELETE CASCADE,
    error_category VARCHAR(50) NOT NULL,
    sub_category VARCHAR(100) NOT NULL,
    occurrence_count INT NOT NULL DEFAULT 1,
    opportunity_count INT NOT NULL DEFAULT 1,
    error_rate REAL NOT NULL DEFAULT 1.0, -- Recalculado: occurrences / valid_opportunities
    is_fossilized BOOLEAN NOT NULL DEFAULT FALSE,
    consecutive_correct_uses INT NOT NULL DEFAULT 0,
    resolved BOOLEAN NOT NULL DEFAULT FALSE,
    first_detected_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    last_detected_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT uq_student_mistake_pattern UNIQUE (student_profile_id, sub_category)
);

CREATE INDEX idx_fossilized_active ON student_fossilized_patterns(student_profile_id, is_fossilized, resolved);

-- 7. Perfil Desacoplado das Quatro Macro-Habilidades
CREATE TABLE student_skill_profiles (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    student_profile_id UUID NOT NULL UNIQUE REFERENCES student_profiles(id) ON DELETE CASCADE,
    reading_cefr VARCHAR(10), -- NULL quando UNASSESSED
    reading_score REAL, -- NULL quando UNASSESSED
    reading_confidence REAL NOT NULL DEFAULT 0.0,
    listening_cefr VARCHAR(10),
    listening_score REAL,
    listening_confidence REAL NOT NULL DEFAULT 0.0,
    speaking_cefr VARCHAR(10),
    speaking_score REAL,
    speaking_confidence REAL NOT NULL DEFAULT 0.0,
    writing_cefr VARCHAR(10),
    writing_score REAL,
    writing_confidence REAL NOT NULL DEFAULT 0.0,
    status VARCHAR(30) NOT NULL DEFAULT 'UNASSESSED',
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_skill_status CHECK (status IN ('UNASSESSED', 'INITIAL_ASSESSMENT_PENDING', 'ACTIVE'))
);

-- 8. Expansão Não-Destrutiva da Tabela de Vocabulário FSRS (srs_cards)
ALTER TABLE srs_cards ADD COLUMN lexical_state VARCHAR(30) NOT NULL DEFAULT 'UNASSESSED';
ALTER TABLE srs_cards ADD COLUMN exposure_count INT NOT NULL DEFAULT 1;
ALTER TABLE srs_cards ADD COLUMN active_production_count INT NOT NULL DEFAULT 0;
ALTER TABLE srs_cards ADD COLUMN last_produced_at TIMESTAMP WITH TIME ZONE;

-- Procedimento Obrigatório de Backfill Conservador em srs_cards:
-- Preserva rigorosamente o estado operacional do FSRS (state, reps, stability) sem atribuir falso domínio de SLA
UPDATE srs_cards
SET 
    lexical_state = 'UNASSESSED',
    exposure_count = GREATEST(1, reps),
    active_production_count = 0,
    last_produced_at = NULL
WHERE lexical_state IS NULL OR lexical_state = 'LEARNING' OR lexical_state = 'UNASSESSED';

-- 9. Planos Diários Adaptativos do Learning Intelligence Engine
CREATE TABLE learning_plans (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    student_profile_id UUID NOT NULL REFERENCES student_profiles(id) ON DELETE CASCADE,
    plan_date DATE NOT NULL,
    focus_objective VARCHAR(255) NOT NULL,
    estimated_total_minutes INT NOT NULL DEFAULT 30,
    is_completed BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_student_plan_date UNIQUE (student_profile_id, plan_date)
);

CREATE TABLE planned_activities (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    learning_plan_id UUID NOT NULL REFERENCES learning_plans(id) ON DELETE CASCADE,
    activity_type VARCHAR(50) NOT NULL, -- 'SRS_REVIEW', 'LESSON', 'SPEAKING_SIMULATION', 'MISTAKE_DRILL'
    reference_id VARCHAR(100),
    title VARCHAR(200) NOT NULL,
    estimated_minutes INT NOT NULL DEFAULT 10,
    actual_minutes_studied INT NOT NULL DEFAULT 0,
    priority_order INT NOT NULL DEFAULT 1,
    is_completed BOOLEAN NOT NULL DEFAULT FALSE,
    completed_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_plans_student_date ON learning_plans(student_profile_id, plan_date);
```

---

## 4. Migrações Aditivas de Governança e Metadados (V6 e V7)

### 4.1 Migration V6 (`V6__add_scaffolding_level.sql`)
Introduz a rastreabilidade do suporte pedagógico oferecido ao estudante antes/durante a resposta:
```sql
ALTER TABLE student_skill_evidence 
ADD COLUMN scaffolding_level VARCHAR(30) NOT NULL DEFAULT 'NOT_RECORDED';
```

### 4.2 Migration V7 (`V7__scaffolding_and_content_tracking.sql`)
Introduz metadados objetivos de autonomia e rastreamento de transferência contextual:
```sql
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
```

### 4.3 Migration V8 (`V8__add_actual_minutes_to_planned_activities.sql`)
Introduz a separação estrita entre tempo estimado de planejamento e tempo efetivamente estudado pelo aluno:
```sql
ALTER TABLE planned_activities 
ADD COLUMN IF NOT EXISTS actual_minutes_studied INT NOT NULL DEFAULT 0;
```

### 4.4 Migration V9 (`V9__create_english_adventures_tables.sql`)
Introduz a infraestrutura relacional e de persistência rica do módulo **English Adventures**:
1. `adventure_stories`: catálogo de histórias interativas com metadados CEFR, gênero e nós iniciais.
2. `student_adventure_sessions`: sessões ricas com suporte a múltiplas tentativas (`attempt_number`), campos JSONB para o *Case Notebook* (`clues_collected`, `characters_met`, `journal_entries`, `decision_history`, `free_input_dialogue_log`, `vocabulary_discovered`) e índice parcial único `uk_student_story_active` que garante apenas uma sessão ativa (`IN_PROGRESS`) por aluno/história.
3. `adventure_vocabulary_encounters`: registro de vocabulário capturado na aventura e integração com o baralho de repetição espaçada FSRS v4 (`srs_cards`).

---

## 5. Política Transacional, Concorrência Distribuída e Rollback Seguro

### 5.1 Concorrência Distribuída e Lock Pessimista (`SELECT ... FOR UPDATE`)
- Para garantir integridade em deployments multi-instância (Kubernetes/containers), o serviço `TransactionalMasteryProcessor` adquire bloqueio pessimista no registro do estudante:
  `SELECT id FROM student_profiles WHERE id = :id FOR UPDATE;`
- O orquestrador `SkillsMasteryService` gerencia retentativas transparentes via `@Retryable` contra colisões (`CannotAcquireLockException`, `PessimisticLockingFailureException`, `ObjectOptimisticLockingFailureException`).
- O isolamento padrão das transações é `READ_COMMITTED` no PostgreSQL, garantindo que leituras analíticas não bloqueiem gravações de novos eventos.

### 5.2 Esclarecimento Crítico sobre Rollback no Flyway
- **Ambiente de Desenvolvimento / Staging:** Scripts de reversão controlada (`U5__undo_learning_intelligence_schema.sql`) podem ser executados via Flyway Teams para reset de ambiente.
- **Ambiente de Produção com Dados Reais:** **JAMAIS executar `DROP TABLE` em produção como "estratégia de rollback"**. Se houver necessidade de reversão após o sistema entrar em produção, a abordagem obrigatória de engenharia é uma migração aditiva para frente, preservando backups criptografados do banco e integridade referencial dos dados dos estudantes.
