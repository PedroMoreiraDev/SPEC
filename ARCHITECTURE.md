# Arquitetura Técnica do Sistema (ARCHITECTURE.md)
## Plataforma SPEC — Monólito Modular, Learning Intelligence Engine e Infraestrutura

---

## 1. Visão Geral e Princípios Arquiteturais

A SPEC adota o padrão **Monólito Modular** no backend e uma **Single-Page Application (SPA)** reativa no frontend, guiada por cinco princípios de engenharia:

1. **Monólito Modular Pragmático (Sem Microsserviços Prematuros):** Todo o sistema é compilado como uma única unidade executável Spring Boot 3 (Java 21), com separação rigorosa de domínios (DDD). Módulos comunicam-se via interfaces de serviço bem definidas e eventos locais de aplicação (`ApplicationEventPublisher`), garantindo facilidade de teste, baixo custo operacional e velocidade de iteração.
2. **Learning Intelligence Engine (LIE) como Core Decisório:** O cérebro pedagógico é um subsistema modular especializado que consome eventos de aprendizagem assincronamente e mantém a matriz de competências atualizada sem degradar o tempo de resposta das requisições web.
3. **Pipeline de Áudio de Ultra-Baixa Latência (< 1.8s):** Arquitetura orientada a streaming com Web Audio API no cliente, WebSockets/multipart HTTP no backend e *Sentence-Chunked Streaming* para o Text-to-Speech (TTS).
4. **Segurança por Padrão (Security by Design):** Credenciais de IA isoladas em variáveis de ambiente protegidas no backend, tokens JWT com rotação em Cookie HttpOnly e proteção rigorosa contra injeção de prompt.
5. **Eficiência de Custos e Cache Multinível:** Cache em Redis para estados efêmeros de sessão de diálogo, assets de áudio estáticos distribuídos via CDN e compactação inteligente de contexto para LLMs.

---

## 2. Diagrama da Arquitetura de Alto Nível

```
                      ┌────────────────────────────────────────┐
                      │            CLIENTE WEB (SPA)           │
                      │  React 19 + TypeScript + Tailwind v4   │
                      │  Zustand + TanStack Query + Web Audio  │
                      └───────────────────┬────────────────────┘
                                          │
                            HTTPS REST / WSS (WebSocket)
                                          │
                                          ▼
                      ┌────────────────────────────────────────┐
                      │          API GATEWAY / REVERSE PROXY   │
                      │           (Nginx / Caddy / Cloud)      │
                      └───────────────────┬────────────────────┘
                                          │
                                          ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                       BACKEND MONÓLITO MODULAR (JAVA 21)                    │
│                            Spring Boot 3.3.x                                │
│                                                                             │
│  ┌─────────────────┐ ┌─────────────────┐ ┌─────────────────┐ ┌───────────┐  │
│  │   Auth Module   │ │ Learning Module │ │   SRS Engine    │ │ Immersion │  │
│  │ (Security/JWT)  │ │ (Lessons/Tracks)│ │  (FSRS Manager) │ │ (Explore) │  │
│  └────────┬────────┘ └────────┬────────┘ └────────┬────────┘ └─────┬─────┘  │
│           │                   │                   │                │        │
│           ▼                   ▼                   ▼                ▼        │
│  ┌───────────────────────────────────────────────────────────────────────┐  │
│  │              LEARNING INTELLIGENCE ENGINE (LIE SUBSYSTEM)             │  │
│  │  • Student Profile Manager          • Mistake Intelligence Tracker    │  │
│  │  • Skills Mastery Decayer ($M_c$)   • Personalized Plan Generator     │  │
│  │  • Curriculum Progression Gate      • Learning Decision Engine        │  │
│  └───────────────────────────────────┬───────────────────────────────────┘  │
│                                      │                                      │
│                                      ▼                                      │
│                  ┌─────────────────────────────────────────┐                │
│                  │          AI ORCHESTRATION CORE          │                │
│                  │  • Context Assembly     • Prompts v2    │                │
│                  │  • Stream Chunking      • JSON Parser   │                │
│                  └───────────────────┬─────────────────────┘                │
└──────────────────────────────────────┼──────────────────────────────────────┘
                                       │
        ┌──────────────────────────────┼──────────────────────────────┐
        ▼                              ▼                              ▼
┌───────────────┐              ┌───────────────┐              ┌───────────────┐
│ PostgreSQL 16 │              │    Redis 7    │              │ Provedores IA │
│ (Persistência │              │ (Cache/Sessão/│              │  • LLM API    │
│  ACID & Logs) │              │  Rate Limit)  │              │  • STT Whisper│
└───────────────┘              └───────────────┘              │  • TTS Cloud  │
                                                              └───────────────┘
```

---

## 3. Estrutura de Pacotes do Backend (Java 21 / Spring Boot 3)

```
com.englishplatform
├── auth/                 # Autenticação, usuários, papéis, JWT, filtros de segurança
├── student/              # Perfil do aluno, metas diárias, streak, preferências
├── curriculum/           # Cursos, módulos, lições canônicas (A1 a C2), passos didáticos
├── immersion/            # Artigos personalizados por interesse, lookups e vocabulário
├── srs/                  # Algoritmo FSRS, cartões de repetição espaçada, revisões
├── aitutor/              # Orquestrador do Professor IA, sessões de chat, streaming de áudio
│   ├── client/           # Clientes HTTP/REST para LLM, STT e TTS com fallbacks
│   ├── orchestrator/     # Injeção de contexto mínimo viável e regras de interação
│   ├── parser/           # Desserialização segura do JSON estruturado da IA
│   └── service/          # Sessões de conversa e gestão de turnos de diálogo
├── intelligence/         # [NOVO] Learning Intelligence Engine (LIE)
│   ├── skills/           # SkillsMasteryService: Event sourcing de student_skill_evidence e recálculo de Mc
│   ├── mistakes/         # MistakeIntelligenceService: Log de student_mistake_occurrences e student_fossilized_patterns
│   ├── vocabulary/       # VocabularyIntelligenceService: Estados lexicais em srs_cards (SLA + FSRS)
│   ├── planner/          # PersonalizedLearningPlanService: Balanceamento cognitivo e plano diário adaptativo
│   └── decision/         # LearningDecisionEngine: Portão determinístico para aprovação de subnível CEFR
└── shared/               # Tratamento global de exceções, DTOs utilitários, conversores
```

### 3.1 Responsabilidade e Limites Transacionais dos Serviços do LIE

| Serviço | Tipo de Operação | Altera Dados? | Natureza Decisória |
| :--- | :--- | :---: | :--- |
| **`SkillsMasteryService`** | Processamento de Evidências e Projeção | **Sim** (`student_mastery_records`, `student_skill_evidence`) | **100% Determinístico** (fórmula matemática de $M_c$). |
| **`MistakeIntelligenceService`** | Registro e Avaliação de Recorrência | **Sim** (`student_mistake_occurrences`, `student_fossilized_patterns`) | **Híbrido** (IA detecta; regras determinísticas validam $Rate \ge 0.60$). |
| **`VocabularyIntelligenceService`** | Gestão de Ciclo Lexical em SLA | **Sim** (`srs_cards.lexical_state`) | **100% Determinístico** (coordenado com `FsrsSchedulerService`). |
| **`PersonalizedLearningPlanService`** | Geração e Ordenação de Agenda Diária | **Sim** (`learning_plans`, `planned_activities`) | **100% Determinístico** (algoritmo Session Balancer). |
| **`LearningDecisionEngine`** | Portão de Avanço Curricular | **Sim** (`student_profiles.current_cefr_level`) | **100% Determinístico** (requisitos canônicos CEFR). |

---

## 4. Pipeline de Áudio e Streaming em Tempo Real

Para atingir a latência estrita de **$< 1.8$ segundos**:
1. **Captura no Browser:** Gravação via `MediaRecorder` em formato `audio/webm;codecs=opus` a 16kHz mono (leveza máxima e excelente intelligibilidade fonética).
2. **Disparo Imediato via VAD:** O cliente detecta o final da fala (silêncio de 700ms) e envia imediatamente os bytes para o backend.
3. **Transcrição Whisper:** Processada assincronamente pelo `SttClient`.
4. **Injeção de Contexto Mínimo:** O `AiTutorOrchestrator` junta o histórico recente (6 turnos), os objetivos do cenário e 3 palavras do FSRS.
5. **Sentence-Chunked Streaming para TTS:** Assim que a primeira sentença da resposta falada é gerada no stream da LLM, ela é enviada ao `TtsClient`. A reprodução de voz começa no navegador do aluno antes mesmo da LLM terminar a geração das notas analíticas e pedagógicas.

---

## 5. Padrões de Qualidade e Resiliência

1. **Zero Mocks Vazios em Produção:** Se um serviço externo de IA oscilar, o sistema possui fallbacks pedagógicos determinísticos calibrados que mantêm a sessão viva e notificam o usuário gentilmente sem interromper a tela.
2. **Transações ACID Isoladas:** Operações que alteram progresso curricular, cartões no FSRS ou domínio de competências são executadas sob `@Transactional` estrito.
3. **Flyway Migrations Rigorosas:** Nenhuma alteração no esquema de banco ocorre sem script SQL versionado em `src/main/resources/db/migration`.
