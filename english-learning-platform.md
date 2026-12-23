# Plataforma Inteligente de Aprendizagem de Inglês — Especificação e Plano Diretor

**Tipo de Projeto:** Web Application (SaaS Full-Stack)  
**Status:** Planejamento Arquitetural & Pedagógico (Fase 1)  
**Data:** 19/11/2026  
**Liderança Técnica & Pedagógica:** Product Manager, Linguista Aplicado, Arquiteto de Software

---

## 1. Avaliação Crítica da Metodologia Proposta

A proposta apresentada possui uma base sólida e moderna ao rejeitar a gamificação vazia e a memorização mecânica de regras descontextualizadas. No entanto, uma análise crítica sob a ótica da **Linguística Aplicada**, da **SLA (Second Language Acquisition)** e da **Ciência Cognitiva** revela pontos de atenção e premissas que precisam ser refinadas para garantir eficácia real e escalabilidade técnica:

### Pontos Fortes
1. **Priorização de Comprehension antes de Production:** Segue a hipótese do *Input Compreensível* (Stephen Krashen) e a primazia do Listening no desenvolvimento da fluência.
2. **Vocabulário em Chunks/Collocations:** Adota a abordagem lexical de Michael Lewis (aprender blocos de linguagem e expressões fixas/semifixas ao invés de listas isoladas de palavras).
3. **Feedback Pedagógico Não Punitivo:** A IA como facilitadora que não interrompe obsessivamente cada erro sintático preserva a fluência e reduz o *Filtro Afetivo*.

### Riscos, Lacunas e Questionamentos Críticos
1. **O Mito da Rotina Rígida de 45 min/dia (6 dias/semana):**
   - *Crítica:* No mercado de adultos e profissionais (público pagante de SaaS), uma meta de 45 minutos diários ininterruptos possui taxa de abandono (churn) superior a 70% nos primeiros 21 dias.
   - *Ajuste Necessário:* Implementação de **Microlearning Modular Flexível**. A plataforma deve permitir blocos de 15, 30 ou 45 minutos ("Atomic Habits"), garantindo consistência diária sem sobrecarga cognitiva.
2. **A Armadilha do STT/TTS Síncrono no Speaking Inicial:**
   - *Crítica:* Exigir conversação por voz completa para alunos níveis A1/A2 gera ansiedade debilitante. Além disso, a latência de roundtrip (Voz do usuário -> STT -> LLM -> TTS -> Áudio) em conversas síncronas costuma ficar entre 1.5s e 3.5s, quebrando a naturalidade da fala humana se não for arquitetada com WebSockets/streaming de áudio.
   - *Ajuste Necessário:* Mecanismo de **Scaffolding Progressivo** (Shadowing guiado, Sentence Starters, Repetição Assistida) antes da conversação aberta em áudio.
3. **Equilíbrio entre Foco na Forma e Foco no Sentido (FonF vs FonS):**
   - *Crítica:* A metodologia quer ensinar gramática apenas quando necessária. Porém, sem intervenção deliberada (*Noticing Hypothesis* de Richard Schmidt), adultos tendem a fossilizar erros ("Yesterday I go" vira hábito se a atenção não for direcionada explicitamente de forma periódica).
   - *Ajuste Necessário:* Momentos dedicados de "Language Spotting" dentro de histórias ou diálogos antes da produção livre.
4. **Algoritmo de Repetição Espaçada:**
   - *Crítica:* Sistemas tradicionais (como SM-2 do Anki original) são rígidos e baseados apenas em aprovação/reprovação.
   - *Ajuste Necessário:* Adoção de **FSRS (Free Spaced Repetition Scheduler)** ou SM-2 contextualizado, que leva em consideração o tempo de resposta, o contexto onde a palavra foi vista e o tipo de recuperação (reconhecimento vs produção ativa).

---

## 2. Melhorias Pedagógicas Propostas

Para elevar a plataforma do nível de "mais um app com wrapper de ChatGPT" para uma **ferramenta de alta eficácia pedagógica comprovada**:

1. **Hipótese do Output Compreensível (Merrill Swain):**
   - O aluno não aprende apenas recebendo input; ele aprende quando tenta produzir e percebe uma lacuna entre o que quer dizer e o que consegue dizer (*Pushed Output*). A IA deve criar tensões comunicativas suaves que obriguem o aluno a reformular a frase.
2. **Técnica de Recasting Inteligente com gradação:**
   - Nível 1 (Fluência): O professor de IA apenas modela a forma correta organicamente na conversa (ex: Aluno: "I go to store yesterday." -> IA: "Oh, you went to the store? What did you buy there?").
   - Nível 2 (Foco): Aponta o erro no final da intervenção com 1 oportunidade imediata de reescrita/repetição.
   - Nível 3 (Instrução direta): Explicar a regra quando o erro é reincidente pelo menos 3 vezes.
3. **Escuta com Múltiplas Camadas (Multi-Pass Listening):**
   - Passe 1: Áudio puro (Gist - compreensão geral, sem transcrição).
   - Passe 2: Áudio com marcadores de intenção e palavras-chave.
   - Passe 3: Transcrição interativa com *Word Tapping* (clicar para salvar no SRS com áudio nativo).
4. **Bancos de Expressões Baseados em Frequência (BNC / COCA e CEFR-J):**
   - Garantir que o vocabulário ensinado seja estritamente calibrado pelo Corpus de Inglês Contemporâneo (COCA) e pelo English Vocabulary Profile de Cambridge, evitando gírias obsoletas ou vocabulário obscuro para níveis iniciais.

---

## 3. Proposta de Valor e Diferenciais Competitivos

| Dimensão | Concorrentes Tradicionais (Duolingo, Babbel, etc.) | Cursos Tradicionais (Escolas / Aulas Particulares) | **Nossa Plataforma** |
| :--- | :--- | :--- | :--- |
| **Metodologia** | Gamificação rasa, tradução solta, múltipla escolha. | Gramática exaustiva, foco em regras teóricas. | **Aquisição Natural (Input + Output Ativo + SRS)** |
| **Speaking** | Exercícios robóticos de repetição de palavras. | Limitado a 1 ou 2 horas semanais por custo. | **Tutor IA sob demanda 24/7 com voz natural e correção adaptativa.** |
| **Personalização** | Trilha rígida igual para todos. | Depende da habilidade individual do professor humano. | **Motor Adaptativo que ajusta o currículo com base no mapa de domínio real.** |
| **Feedback** | Certo / Errado sem explicação contextual. | Feedback em tempo real, porém caro e esparso. | **Diagnóstico cirúrgico de erros recorrentes e geração de treinos específicos.** |
| **Preço & Escala** | Baixo custo / Baixo resultado prático. | Alto custo (R$ 200 a R$ 800/mês). | **Preço de SaaS acessível com qualidade de tutor particular de alto nível.** |

---

## 4. Jornada Completa do Aluno

```mermaid
journey
    title Jornada de Aprendizagem do Aluno
    section Onboarding & Diagnóstico
      Cadastro & Seleção de Objetivos: 5: Aluno
      Teste Adaptativo Multidomínio (Listening, Reading, Grammar, Vocab, Speaking): 3: Aluno
      Geração do Perfil CEFR e Trilha Inicial: 5: Sistema
    section Rotina Diária de Estudo
      Check-in no Dashboard & Meta do Dia: 5: Aluno
      Warm-up com Repetição Espaçada (SRS Flashcards): 4: Aluno
      Input Contextualizado (Listening / Reading interativo): 4: Aluno
      Speaking & Diálogo com Professor IA: 5: Aluno
      Feedback imediato e resumo de novos termos: 5: Sistema
    section Consolidação & Evolução
      Revisão Semanal de Lacunas (Gap Fill): 4: Sistema
      Avaliação de Marco de Nível (Milestone Check): 5: Aluno
      Avanço oficial de CEFR (Sub-níveis A1.1 -> A1.2): 5: Aluno
```

---

## 5. Estrutura de Níveis e Progressão (CEFR Alinhado)

A progressão não é baseada em "aulas completas", mas em **Can-Do Statements** atingidos e consolidados:

1. **A1 (Breakthrough / Iniciante):**
   - *Meta:* Sobrevivência básica, cumprimentos, apresentar-se, rotinas simples, pedidos em restaurantes.
   - *Vocabulário ativo:* ~600 a 800 chunks/palavras mais frequentes do inglês.
   - *Papel do Professor IA:* Fornece suporte bilíngue moderado (português para explicações pontuais), focado em encorajar e reduzir inibição.
2. **A2 (Waystage / Básico Consolidado):**
   - *Meta:* Falar sobre o passado simples, planos futuros, experiências de viagens, compras, trabalho rotineiro.
   - *Vocabulário ativo:* ~1.200 a 1.600 expressões.
   - *Papel do Professor IA:* 90% em inglês; correções com base no passado e conectivos.
3. **B1 (Threshold / Intermediário Independente):**
   - *Meta:* Descrever acontecimentos, sonhos, ambições, justificar opiniões brevemente, lidar com situações inesperadas de viagem.
   - *Vocabulário ativo:* ~2.500 expressões.
   - *Papel do Professor IA:* 100% em inglês; foco em fluência e naturalidade (*Collocations* naturais).
4. **B2 (Vantage / Intermediário Avançado):**
   - *Meta:* Comunicação espontânea em reuniões profissionais, compreensão de artigos complexos e debates técnicos.
   - *Vocabulário ativo:* ~4.000 expressões e idioms formais/informais.
   - *Papel do Professor IA:* Simulações de entrevistas e desafios de argumentação.
5. **C1/C2 (Proficiência & Nuances):**
   - *Meta:* Sutileza discursiva, ironia, termos corporativos avançados, fluência nativa sem esforço perceptível.

---

## 6. Funcionamento Detalhado do Professor IA

O Professor IA não é uma simples chamada `chat/completions` sem memória. Ele é composto por uma **Arquitetura de Agentes Orquestrados**:

```
[Áudio do Aluno] ──> [Whisper STT / Speech SDK] ──> [Texto + Metadados de Pronúncia]
                                                              │
                                                              ▼
                                                   [Orquestrador Pedagógico]
                                                              │
                     ┌────────────────────────────────────────┼──────────────────────────────────┐
                     ▼                                        ▼                                  ▼
          [Engine de Diagnóstico]                  [Recuperador de Contexto]           [Prompt Guard & Regras]
      (Detecta erros de gramática/             (Histórico do aluno, vocabulário       (Tom acolhedor, regras CEFR,
       pronúncia/repetições)                    pendente no SRS, nível CEFR)            limite de correções)
                     │                                        │                                  │
                     └────────────────────────────────────────┼──────────────────────────────────┘
                                                              │
                                                              ▼
                                                   [LLM: Modelo Pedagógico]
                                            (Gera resposta + objeto JSON de feedback)
                                                              │
                                       ┌──────────────────────┴──────────────────────┐
                                       ▼                                             ▼
                             [Resposta Falada (TTS)]                    [Dados Estruturados no DB]
                           (OpenAI TTS / ElevenLabs /                 (Expressões para SRS, métricas
                            Edge TTS em tempo real)                    de erro, progresso de habilidades)
```

### Prompt de Sistema Estruturado (Scaffolding e Metadados)
A IA responde em formato duplo (ou saída estruturada JSON):
- `spoken_response`: O texto exato em inglês que será sintetizado em voz e exibido na transcrição.
- `pedagogical_feedback`: Correção sutil, reforço positivo e dica contextual (exibido em um card visual separado para não poluir o fluxo da conversa).
- `extracted_vocabulary`: Expressões relevantes usadas que o aluno pode querer salvar ou que devem ir para o SRS.
- `error_tags`: Tags de erro para o banco de dados (ex: `TENSE_PAST_IRREGULAR`, `PREPOSITION_IN_ON_AT`).

---

## 7. Arquitetura Técnica Recomendada

### Backend (Java 21 + Spring Boot 3.3+)
- **Estrutura:** Monólito Modular (Domain-Driven Design prático com pacotes isolados: `auth`, `learning`, `student`, `assessment`, `ai`, `srs`).
- **Frameworks:**
  - `Spring Security 6` + JWT com Refresh Token em Cookie HttpOnly.
  - `Spring Data JPA` + Hibernate 6 com otimizações de query e N+1 prevention.
  - `Spring AI` ou `LangChain4j` para abstração de modelos e gerenciamento de embeddings.
  - `Spring WebSockets` / STOMP para troca de mensagens e streaming de áudio/texto em tempo real.
- **Armazenamento:**
  - `PostgreSQL 16` com extensão `pgvector` para busca semântica de diálogos e textos didáticos.
  - `Redis 7` para cache de sessões ativas, rate limiting de IA e filas leves de processamento assíncrono.

### Frontend (React 19 + TypeScript + Vite + Tailwind CSS v4)
- **Estrutura:** Feature-sliced architecture (`features/dashboard`, `features/ai-tutor`, `features/lessons`, `features/vocabulary`).
- **State Management:** TanStack Query (React Query) para sincronização e cache de servidor; Zustand para estados de sessão e áudio.
- **Audio Capture & Streaming:** Web Audio API + MediaRecorder API com suporte a codecs Opus/OGG de baixa latência.
- **UI & Acessibilidade:** Componentes Tailwind v4 sem bibliotecas genéricas poluídas, com design tokens sóbrios (estilo SaaS premium: slate, zinc, emerald, amber — rigorosamente sem tons de roxo/violeta genéricos).

---

## 8. Modelagem Inicial do Banco de Dados

```mermaid
erDiagram
    USERS ||--o{ STUDENT_PROFILES : has
    STUDENT_PROFILES ||--o{ ENROLLMENTS : has
    STUDENT_PROFILES ||--o{ SRS_FLASHCARDS : owns
    STUDENT_PROFILES ||--o{ TUTOR_SESSIONS : participates
    STUDENT_PROFILES ||--o{ MASTERY_RECORDS : tracks
    
    COURSES ||--o{ MODULES : contains
    MODULES ||--o{ LESSONS : contains
    LESSONS ||--o{ LESSON_STEPS : contains
    LESSONS ||--o{ LESSON_VOCABULARY : includes
    
    TUTOR_SESSIONS ||--o{ TUTOR_MESSAGES : contains
    TUTOR_MESSAGES ||--o{ PEDAGOGICAL_EVENTS : triggers

    USERS {
        uuid id PK
        string email UK
        string password_hash
        string full_name
        string role
        timestamp created_at
    }

    STUDENT_PROFILES {
        uuid id PK
        uuid user_id FK
        string current_cefr_level
        int daily_goal_minutes
        int current_streak_days
        jsonb learning_preferences
        timestamp last_diagnostic_at
    }

    SRS_FLASHCARDS {
        uuid id PK
        uuid student_profile_id FK
        string expression
        string translation_pt
        string context_sentence
        string audio_url
        float stability
        float difficulty
        int repetitions
        timestamp next_review_at
        timestamp last_reviewed_at
    }

    MASTERY_RECORDS {
        uuid id PK
        uuid student_profile_id FK
        string skill_category
        string competence_code
        float mastery_score
        int sample_count
        timestamp updated_at
    }

    TUTOR_SESSIONS {
        uuid id PK
        uuid student_profile_id FK
        string scenario_type
        string topic
        string target_cefr
        timestamp started_at
        timestamp ended_at
    }

    TUTOR_MESSAGES {
        uuid id PK
        uuid tutor_session_id FK
        string sender_type
        text content
        string audio_url
        jsonb feedback_payload
        timestamp created_at
    }
```

---

## 9. Estratégia de Controle de Custos de IA e Latência

A viabilidade financeira do modelo de assinatura depende diretamente do controle estrito dos custos de tokens e síntese de voz:

1. **Abordagem Híbrida Multi-Modelos:**
   - *Diagnóstico simples e validação gramatical:* Modelos rápidos e econômicos (ex: Gemini 1.5 Flash ou Claude 3.5 Haiku) com custo até 15x menor por milhão de tokens.
   - *Tutor conversacional sênior e análises profundas de escrita:* Modelos de ponta apenas em momentos estratégicos de simulações abertas.
2. **Controle de Voz (TTS / STT):**
   - *STT (Transcrição de voz do aluno):* Utilizar OpenAI Whisper ou modelos locais/Open Source via servidor dedicado em fases de escala para cortar custos por minuto em até 80%.
   - *TTS (Voz do Professor):* Usar vozes neurais pré-gravadas/cacheadas para lições estáticas estruturadas e TTS dinâmico somente nas respostas improvisadas do tutor. Cachear áudios de palavras comuns e expressões do SRS no S3/Cloud Storage.
3. **Resumo e Compactação de Memória:**
   - A cada 6 turnos de conversa com o tutor, um worker gera um resumo executivo em JSON do estado mental do aluno e dos erros cometidos, descartando o histórico longo de tokens brutos para manter o prompt enxuto e barato.
4. **Limites de Uso e Quotas Justas (Fair Usage Policy):**
   - Planos com franquia diária ou semanal de "minutos de conversa ao vivo por voz", com transição suave para texto caso a cota de áudio premium se esgote, incentivando o upgrade ou respeitando o CAC/LTV.

---

## 10. Roadmap Dividido em Fases

- **Fase 1: Especificação & Documentação Canônica (Atual)**
  - Produção e consolidação dos documentos mestres: `PRD.md`, `PEDAGOGICAL_METHOD.md`, `ARCHITECTURE.md`, `DATABASE.md`, `AI_TEACHER.md`, `DESIGN.md`.
- **Fase 2: Fundação Backend, Auth e Banco de Dados**
  - Setup do projeto Spring Boot 3 modular com Java 21, Flyway migrations, Docker Compose com PostgreSQL + Redis, autenticação JWT robusta.
- **Fase 3: Core Pedagógico & Motor SRS**
  - Implementação do algoritmo FSRS de repetição espaçada, modelos de lições com listening/reading e CRUD seguro de conteúdos curriculares auditados.
- **Fase 4: Orquestração do Professor IA**
  - Camada de integração com LLMs, STT e TTS; orquestração pedagógica com streaming SSE/WebSockets e registro de eventos de feedback.
- **Fase 5: Frontend Web Premium & Dashboard**
  - Aplicação React + Vite + Tailwind v4 com experiência fluida de áudio, dashboard adaptativo e telas de estudo sem fricção.
- **Fase 6: Testes Automatizados, Otimizações & Auditoria**
  - Cobertura de testes unitários e de integração no backend, testes E2E com Playwright, auditoria de latência e segurança.

---

## 11. Definição Precisa do MVP (Escopo Essencial e Sem Atalhos)

O MVP deve entregar a **experiência completa do ciclo de aprendizagem real**, sem tentar construir todas as centenas de lições de uma só vez:

1. **Autenticação Segura:** Cadastro, login por e-mail/senha com JWT e recuperação de senha.
2. **Diagnóstico Inicial Inteligente:** Teste de nivelamento focado em A1-B1 que avalia audição, leitura, gramática em uso e vocabulário, gerando o CEFR inicial.
3. **Dashboard do Aluno:** Visualização de nível atual, meta diária (15/30/45 min), progresso semanal e botão de continuação da jornada.
4. **1 Módulo Didático Completo (Ex: Nível A1/A2 - "Everyday Connections & Routines"):**
   - 5 lições seguindo rigorosamente a estrutura pedagógica: Contexto -> Input Áudio/Texto -> Compreensão -> Vocabulário em Chunks -> Prática -> Produção.
5. **Motor de Vocabulário & SRS (Flashcards):**
   - Salvar expressões durante as lições com 1 clique;
   - Sessão diária de revisão espaçada com cálculo de retenção.
6. **Professor IA Conversacional (Web):**
   - 2 cenários de simulação guiada (ex: Pedir comida em um restaurante / Entrevista de apresentação pessoal) + 1 modo de prática livre;
   - Suporte a entrada por microfone (STT) e saída por áudio (TTS);
   - Card pedagógico lateral com feedback gentil e correções imediatas.
7. **Painel de Perfil & Progresso:**
   - Histórico de expressões dominadas e indicador de tempo de exposição ao idioma.

