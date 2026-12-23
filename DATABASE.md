# Modelagem de Banco de Dados — PostgreSQL 16

> **Nota de Evolução:** Para a modelagem de dados consolidada com as novas entidades do *Learning Intelligence Engine* (competências, erros fósseis e planos adaptativos), consulte o documento canônico [DATA_MODEL.md](file:///c:/Users/Pedro/OneDrive/Área%20de%20Trabalho/SPEC/DATA_MODEL.md).

> Esquema relacional, índices de performance, tipos de dados e controle de migrações (Flyway) da Plataforma de Aprendizagem de Inglês.

---

## 1. Visão Geral do Esquema

O banco de dados utiliza **PostgreSQL 16** com suporte opcional à extensão `pgvector` para busca semântica em materiais didáticos e exemplos de diálogos.

O esquema é particionado logicamente em quatro grupos:
1. **Autenticação & Perfis:** Gestão de usuários, perfis de alunos e metas.
2. **Currículo & Conteúdo Canônico:** Cursos, módulos, lições e vocabulário didático.
3. **SRS (Spaced Repetition System):** Flashcards e estados do algoritmo FSRS.
4. **Sessões do Tutor & Domínio (Mastery):** Histórico de conversas, eventos pedagógicos e métricas de competência.

---

## 2. Diagrama Entidade-Relacionamento (ERD)

```mermaid
erDiagram
    users ||--o| student_profiles : has
    student_profiles ||--o{ enrollments : registers
    student_profiles ||--o{ srs_cards : owns
    student_profiles ||--o{ tutor_sessions : participates
    student_profiles ||--o{ mastery_records : tracks
    
    courses ||--o{ modules : contains
    modules ||--o{ lessons : contains
    lessons ||--o{ lesson_steps : contains
    lessons ||--o{ lesson_vocabulary : includes
    
    tutor_sessions ||--o{ tutor_messages : contains
    tutor_messages ||--o{ pedagogical_events : generates
```

---

## 3. DDL das Tabelas Principais (Estrutura Canônica)

### 3.1. Usuários e Perfis

```sql
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    role VARCHAR(50) NOT NULL DEFAULT 'ROLE_STUDENT',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE student_profiles (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    current_cefr_level VARCHAR(10) NOT NULL DEFAULT 'A1',
    daily_goal_minutes INT NOT NULL DEFAULT 30,
    current_streak_days INT NOT NULL DEFAULT 0,
    longest_streak_days INT NOT NULL DEFAULT 0,
    last_studied_date DATE,
    learning_preferences JSONB NOT NULL DEFAULT '{"accent": "AMERICAN", "interests": ["GENERAL", "CAREER"]}'::jsonb,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_student_profiles_user ON student_profiles(user_id);
```

### 3.2. Currículo e Lições Estruturadas

```sql
CREATE TABLE courses (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    title VARCHAR(150) NOT NULL,
    description TEXT,
    target_cefr_level VARCHAR(10) NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    is_published BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE modules (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    course_id UUID NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    sort_order INT NOT NULL DEFAULT 0
);

CREATE TABLE lessons (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    module_id UUID NOT NULL REFERENCES modules(id) ON DELETE CASCADE,
    title VARCHAR(150) NOT NULL,
    context_scenario TEXT NOT NULL,
    estimated_duration_min INT NOT NULL DEFAULT 15,
    sort_order INT NOT NULL DEFAULT 0,
    is_published BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE lesson_steps (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    lesson_id UUID NOT NULL REFERENCES lessons(id) ON DELETE CASCADE,
    step_type VARCHAR(50) NOT NULL, -- 'INPUT_LISTENING', 'INPUT_READING', 'COMPREHENSION', 'CHUNKS', 'PRACTICE', 'PRODUCTION'
    step_order INT NOT NULL,
    title VARCHAR(150),
    content_text TEXT,
    audio_asset_url VARCHAR(500),
    payload JSONB NOT NULL DEFAULT '{}'::jsonb -- perguntas, opções, dicas de transcrição
);

CREATE INDEX idx_lesson_steps_lesson ON lesson_steps(lesson_id, step_order);
```

### 3.3. Vocabulário & Algoritmo FSRS (Spaced Repetition)

```sql
CREATE TABLE srs_cards (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    student_profile_id UUID NOT NULL REFERENCES student_profiles(id) ON DELETE CASCADE,
    expression VARCHAR(255) NOT NULL,
    translation_pt VARCHAR(255) NOT NULL,
    context_sentence TEXT NOT NULL,
    audio_url VARCHAR(500),
    notes TEXT,
    
    -- Parâmetros do Algoritmo FSRS
    stability REAL NOT NULL DEFAULT 1.0,
    difficulty REAL NOT NULL DEFAULT 5.0,
    elapsed_days INT NOT NULL DEFAULT 0,
    scheduled_days INT NOT NULL DEFAULT 1,
    reps INT NOT NULL DEFAULT 0,
    lapses INT NOT NULL DEFAULT 0,
    state VARCHAR(20) NOT NULL DEFAULT 'NEW', -- 'NEW', 'LEARNING', 'REVIEW', 'RELEARNING'
    
    last_review_at TIMESTAMP WITH TIME ZONE,
    next_review_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_srs_cards_due ON srs_cards(student_profile_id, next_review_at);
```

### 3.4. Sessões com o Professor IA e Registro de Domínio

```sql
CREATE TABLE tutor_sessions (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    student_profile_id UUID NOT NULL REFERENCES student_profiles(id) ON DELETE CASCADE,
    scenario_type VARCHAR(50) NOT NULL, -- 'FREE_CHAT', 'SCENARIO_SIMULATION', 'LESSON_PRACTICE'
    topic VARCHAR(150) NOT NULL,
    target_cefr VARCHAR(10) NOT NULL,
    started_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    ended_at TIMESTAMP WITH TIME ZONE,
    total_audio_seconds INT DEFAULT 0
);

CREATE TABLE tutor_messages (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tutor_session_id UUID NOT NULL REFERENCES tutor_sessions(id) ON DELETE CASCADE,
    sender_type VARCHAR(20) NOT NULL, -- 'STUDENT', 'AI_TUTOR'
    content TEXT NOT NULL,
    audio_url VARCHAR(500),
    pedagogical_feedback JSONB, -- { "recast": "...", "highlight": "...", "encouragement": "..." }
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE mastery_records (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    student_profile_id UUID NOT NULL REFERENCES student_profiles(id) ON DELETE CASCADE,
    skill_category VARCHAR(50) NOT NULL, -- 'LISTENING', 'SPEAKING', 'GRAMMAR', 'VOCABULARY', 'READING'
    competence_code VARCHAR(100) NOT NULL, -- ex: 'SIMPLE_PAST_IRREGULAR', 'RESTAURANT_ORDERING'
    mastery_score REAL NOT NULL DEFAULT 0.0, -- de 0.0 a 1.0
    total_attempts INT NOT NULL DEFAULT 0,
    consecutive_successes INT NOT NULL DEFAULT 0,
    last_evaluated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT uq_student_competence UNIQUE (student_profile_id, skill_category, competence_code)
);

CREATE INDEX idx_mastery_student ON mastery_records(student_profile_id, skill_category);
```

---

## 4. Política de Índices e Otimização

- Índices compostos cobrem as consultas mais quentes: busca de cards vencidos (`student_profile_id`, `next_review_at`) e steps de lições em ordem sequencial.
- Dados voláteis de chat usam paginação baseada em cursor (`created_at`, `id`) para evitar gargalos com `OFFSET` profundo.
- As migrações são estritamente gerenciadas pelo **Flyway** sob o padrão `V1__init_schema.sql`, `V2__...`, garantindo rastreabilidade absoluta entre ambientes.

