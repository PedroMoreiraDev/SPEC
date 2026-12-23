# Roadmap de Desenvolvimento do Produto

> Cronograma em fases sequenciais com critérios de entrega mensuráveis para o lançamento e escala da Plataforma de Aprendizagem de Inglês.

---

## Visão Geral das Fases

```
[FASE 1: Planejamento & Arquitetura] (Concluída)
                │
                ▼
[FASE 2: Documentação Canônica] (Atual)
                │
                ▼
[FASE 3: Fundação Técnica & Backend Base]
                │
                ▼
[FASE 4: Core Pedagógico & Motor SRS (FSRS)]
                │
                ▼
[FASE 5: Orquestração do Professor IA & Voz]
                │
                ▼
[FASE 6: Frontend SPA & Dashboard do Aluno]
                │
                ▼
[FASE 7: MVP Integrado, Testes & Lançamento Alpha]
```

---

## Detalhamento das Fases

### Fase 1: Planejamento & Arquitetura (Concluída)
- [x] Análise crítica da metodologia de ensino e modelo de negócio.
- [x] Definição de personas e jornada do aluno.
- [x] Escolha de stack tecnológica (Java 21, Spring Boot 3, React 19, Tailwind v4, PostgreSQL, Redis).
- [x] Estratégia de viabilidade de custos de IA e baixa latência de áudio.

### Fase 2: Documentação Canônica (Atual)
- [x] Criação de `AGENTS.md` (protocolos e papéis de engenharia).
- [x] Criação de `PRD.md` (requisitos funcionais e não-funcionais).
- [x] Criação de `PEDAGOGICAL_METHOD.md` (regras didáticas de SLA).
- [x] Criação de `ARCHITECTURE.md` (design do monólito modular e pipelines).
- [x] Criação de `DATABASE.md` (esquema relacional, DDL e FSRS).
- [x] Criação de `AI_TEACHER.md` (prompts, JSON estruturado e personas).
- [x] Criação de `ROADMAP.md` (este documento).
- [ ] Criação de `TASKS.md` (backlog detalhado de tarefas).
- [ ] Criação de `DESIGN.md` (especificação visual com design tokens).

### Fase 3: Fundação Técnica & Backend Base
- [x] Inicialização do projeto Spring Boot 3 com Java 21 e Gradle/Maven.
- [x] Configuração do Docker Compose (`PostgreSQL 16` + `Redis 7`).
- [x] Migrações Flyway estruturadas com tabelas base (`users`, `student_profiles`).
- [x] Implementação de autenticação JWT segura com Refresh Token em Cookie HttpOnly.
- [x] Testes de integração de autenticação e controle de acesso.

### Fase 4: Core Pedagógico & Motor SRS (FSRS)
- [x] Migrações Flyway para `courses`, `modules`, `lessons`, `lesson_steps`, `srs_cards`.
- [x] Implementação do serviço de currículo (consulta de lições com passos ordenados).
- [x] Implementação da biblioteca matemática do algoritmo FSRS para agendamento de revisões.
- [x] Endpoints REST para salvar expressões, consultar cards vencidos e submeter respostas de revisão.
- [x] Cobertura de testes unitários para a curva de retenção do FSRS.

### Fase 5: Orquestração do Professor IA & Voz
- [x] Integração com cliente de LLM (Spring AI / LangChain4j) com saída estruturada.
- [x] Implementação do serviço de injeção de contexto (histórico, CEFR e vocabulário SRS).
- [x] Integração com serviço de STT (Whisper) para conversão de fala do aluno.
- [x] Integração com serviço de TTS de alta naturalidade com streaming de áudio.
- [x] Endpoint/WebSocket para sessões conversacionais com geração em tempo real.

### Fase 6: Frontend SPA & Dashboard do Aluno
- [x] Setup do projeto React 19 + TypeScript + Vite + Tailwind CSS v4.
- [x] Implementação do Design System conforme tokens de `DESIGN.md`.
- [x] Telas de Autenticação (Login, Cadastro, Recuperação).
- [x] Dashboard principal (Meta diária, progresso semanal, atalhos).
- [x] Player de Lições Interativo (Listening com Multi-pass, Reading com Word-Tapping).
- [x] Interface de Prática de Vocabulário com Flashcards SRS.
- [x] Sala de Conversação com o Professor IA (Gravação de voz, feedback lateral).

### Fase 7: MVP Integrado, Testes & Lançamento Alpha
- [x] Conteúdo canônico de 1 Módulo completo de A1/A2 validado por linguista.
- [x] Teste de ponta a ponta (E2E) cobrindo toda a jornada do aluno.
- [x] Auditoria de segurança e rate limiting.
- [x] Testes de carga e medição de latência de áudio (< 1.8s).
- [x] Deploy piloto em ambiente de produção para os primeiros alunos Alpha.

