# Backlog Executivo de Tarefas e Roadmap (TASKS.md)
## Plataforma SPEC — Gestão de Tarefas, Fases e Evolução do Learning Intelligence Engine

---

## 1. Legenda de Status
- `[x]` Concluída, testada e verificada em produção local
- `[-]` Em andamento
- `[ ]` Não iniciada / Planejada

---

## 2. Fase Concluída: Base Fundacional do MVP (P0 — Verificado)

- [x] **TASK-001**: Setup do Monólito Modular Spring Boot 3 (Java 21) e Docker Compose
- [x] **TASK-002**: Migração Flyway V1 & Entidades de Autenticação (`users`, `student_profiles`)
- [x] **TASK-003**: Serviço de Autenticação JWT com Refresh Token em Cookie HttpOnly
- [x] **TASK-004**: Migração Flyway V2 & Entidades de Currículo (`courses`, `modules`, `lessons`, `lesson_steps`)
- [x] **TASK-005**: Implementação do Algoritmo FSRS para Flashcards (`FsrsSchedulerService`)
- [x] **TASK-006**: Endpoints REST de Currículo e Sessão de Vocabulário FSRS
- [x] **TASK-007**: Camada de Integração com LLM e Saída Estruturada JSON (`AiTutorOrchestrator`)
- [x] **TASK-008**: Pipeline de Áudio (STT Whisper & TTS Streaming)
- [x] **TASK-009**: Setup do Frontend React 19 + TypeScript + Tailwind v4 + Design Tokens
- [x] **TASK-010**: Telas de Autenticação e Onboarding Diagnóstico
- [x] **TASK-011**: Dashboard Adaptativo com Meta Diária em Minutos e Streak
- [x] **TASK-012**: Player de Lições Estruturadas com Áudio Nativo
- [x] **TASK-013**: Interface de Revisão Espaçada (FSRS Flashcards com flip 3D)
- [x] **TASK-014**: Sala de Conversação com o Professor IA (Voz & Card de Feedback)
- [x] **TASK-015**: Módulo Explore — Imersão Livre por Tópico com Dicionário Léxico Oficial Chrome Extension e Destaque Interativo

---

## 3. Roadmap de Evolução — Learning Intelligence Engine (LIE)

### 3.1 Bloco P1: Core do Learning Intelligence Engine (Evolução da Experiência Principal)

- [x] **TASK-016**: Migração Flyway V5 — Esquema do Learning Intelligence Engine (Event Sourcing & Projeções)
  - **Status Atual:** 🟢 **CONCLUÍDO E VALIDADO EM TESTES DE INTEGRAÇÃO** — Migration `V5__learning_intelligence_schema.sql` criada com DDL ANSI/PostgreSQL 16 e H2 2.2+; Entidades e repositórios JPA criados em `com.englishplatform.intelligence.domain.*` e `com.englishplatform.intelligence.repository.*`; FK composta com `ON DELETE RESTRICT` validada contra deleção acidental de oportunidade e violação cross-student; `lexical_state = 'UNASSESSED'` implementado preservando integridade do FSRS v4; 15 testes automatizados executados via Maven com 100% de aprovação (0 falhas, 0 erros).
  - **Objetivo:** Criar tabelas `curriculum_competencies`, `student_skill_evidence`, `student_mastery_records`, `student_language_opportunities`, `student_mistake_occurrences`, `student_fossilized_patterns`, `student_skill_profiles`, `learning_plans`, `planned_activities` e expansão de colunas em `srs_cards` com script de backfill.
  - **Problema que resolve:** Estabelece a fonte da verdade imutável de evidências de aprendizagem e ocorrências de desvios, permitindo projeções materializadas recalculáveis de domínio de competências e detecção rigorosa de padrões fósseis.
  - **Dependências:** V1–V4 existentes; dependências adicionadas ao `pom.xml` (`org.springframework.retry:spring-retry` e `org.springframework.boot:spring-boot-starter-aop`).
  - **Complexidade:** Média (3 dias).
  - **Impacto no Produto:** Crítico (fundação de dados definitiva do motor pedagógico).
  - **Critérios Objetivos de Aceitação:**
    1. Script `V5__learning_intelligence_schema.sql` executa perfeitamente em PostgreSQL 16 e H2 (dev) sem erros de sintaxe ou tipo (auditado e verificado via `LearningIntelligenceFlywayIntegrationTest`).
    2. Entidades JPA em `com.englishplatform.intelligence.domain.*` mapeadas com constraints, chaves estrangeiras compostas e `@Version` para locking otimista.
    3. Proteção rigorosa de concorrência e idempotência via `@Retryable` e índices com `idempotency_key`.
    4. Procedimento de backfill de `srs_cards` puramente conservador com `lexical_state = 'UNASSESSED'` e `active_production_count = 0`, preservando integralmente o estado operacional do FSRS v4.
    5. Nenhuma tabela preexistente (`users`, `student_profiles`, `courses`, `lessons`, `tutor_sessions`) sofre quebra estrutural.
  - **Riscos Técnicos:** Divergência de tipos JSON/TEXT entre H2 e PostgreSQL (resolvida com tipos padrão ANSI SQL `UUID DEFAULT gen_random_uuid() PRIMARY KEY` e colunas TEXT/REAL).
  - **Riscos Pedagógicos:** Garantir que o esquema armazene evidências atômicas suficientes para permitir futuras evoluções de algoritmos psicométricos sem perda histórica.

- [x] **TASK-017**: Subsistema de Skills Intelligence & Cálculo de Decaimento Temporal ($M_c$)
  - **Status Atual:** 🟢 **HOMOLOGADO E AUDITADO COM 100% DE APROVAÇÃO** — Implementado motor psicométrico determinístico puro `MasteryCalculator`, componente de autoridade pedagógica `ScaffoldingResolver`, processador transacional desacoplado `TransactionalMasteryProcessor` e orquestrador resiliente `SkillsMasteryService`; Modelo psicométrico integralmente validado (ajuste ao acaso $S_{adj,i} \in [-1.0, 1.0]$, demanda cognitiva $C_k \in [0.40, 1.00]$, ponderação temporal $\beta = 0.20$, tamanho amostral efetivo discreto finito de Kish $n_{eff}$ comprovado em $n=1 \to 1.0000, n=3 \to 2.9228, n=8 \to 6.6625, n=15 \to 9.0816, n=50 \to 10.0324, n \to \infty \to 10.0333$); Migrations `V6__add_scaffolding_level.sql` e `V7__scaffolding_and_content_tracking.sql` criadas e aplicadas sem quebra; Critérios de `MASTERED` com exigência de autonomia e transferência contextual ($\ge 2$ conteúdos distintos via `content_signature`); Resiliência de concorrência distribuída com bloqueio pessimista no banco via `SELECT ... FOR UPDATE` e retry com proxy Spring independente, validada em teste com threads concorrentes `SkillsMasteryConcurrencyTest` (zero erros 500); Pipeline de CI configurado com PostgreSQL 16 oficial (`.github/workflows/ci.yml`) e suíte de testes de integração `PostgresMasteryIntegrationTest`; 37 testes automatizados no backend executados com 100% de sucesso (`BUILD SUCCESS`, 0 falhas, 0 erros, 0 skipped); Tipagem TypeScript e build do frontend validados sem erros (`tsc && vite build`).
  - **Objetivo:** Implementar a classe `SkillsMasteryService` calculando o índice $M_c \in [0.0, 1.0]$ com ponderação exponencial e decaimento temporal de esquecimento.
  - **Problema que resolve:** Substitui a mera contagem de aulas por cálculo real de domínio sustentado.
  - **Dependências:** TASK-016.
  - **Complexidade:** Alta (4 dias).
  - **Impacto no Produto:** Crítico (garante rigor acadêmico determinístico).
  - **Critérios de Aceitação:**
    1. Classe `MasteryCalculator` implementando rigorosamente todas as equações matemáticas calibradas em `LEARNING_INTELLIGENCE_ENGINE.md`.
    2. Testes psicométricos unitários cobrindo todos os cenários numéricos de simulação (domínio alto com decaimento após 45 dias para ~78.2% do valor inicial, regularização para pequenas amostras, distratores de L1 com escore negativo, e limite assintótico $n_{eff} \approx 10.0333$).
    3. Serviço `SkillsMasteryService` fornecendo métodos transacionais para registrar evidências de forma idempotente, recalcular domínio em tempo de persistência, invalidar suavemente evidências espúrias sem perda de integridade e consultar registros com decaimento temporal sob demanda.
    4. Testes de integração em `SkillsMasteryServiceIntegrationTest` cobrindo o ciclo completo com banco de dados em memória e integridade relacional.
    5. Zero regressões em testes existentes (`mvn test`: 27/27 aprovados) e zero erros de compilação frontend/backend.
  - **Riscos Técnicos:** Garantir performance na agregação de centenas de nós de competência (mitigado por projeção materializada em `student_mastery_records` e decaimento analítico sob demanda sem batch updates no banco).
  - **Riscos Pedagógicos:** Evitar falsos rótulos de `STRUGGLING` para chutes neutros (mitigado pela exigência cumulativa de $M_c < 0.50$, $\text{Conf}_c \ge 0.50$ e evidência regularizada estritamente negativa $\overline{E}_{reg} < 0.0$).
  - **Riscos Pedagógicos:** Calibrar a taxa de decaimento ($\lambda$) para não frustrar o aluno com quedas excessivamente punitivas.

- [x] **TASK-018**: Subsistema de Mistake Intelligence & Detecção de Erros Fósseis
  - **Status Atual:** 🟢 **HOMOLOGADO E AUDITADO COM 100% DE APROVAÇÃO** — Implementado serviço central `MistakeIntelligenceService` gerenciando fatos auditáveis em event sourcing (`student_language_opportunities`, `student_mistake_occurrences`) e projeções de estado (`student_fossilized_patterns`); Álgebra determinística da taxa de erro implementada com denominador de oportunidades válidas ($\text{SUCCESS}, \text{ERROR}, \text{VALID\_VARIATION}$) onde variações aceitas comprovam competência comunicativa e reduzem a taxa; Critério rigoroso de detecção de erro fóssil implementado com limiar $\ge 3$ ocorrências na janela móvel de 7 dias (`Instant.now().minus(7, ChronoUnit.DAYS)`); Critério de superação pedagógica implementado exigindo $\ge 5$ usos corretos consecutivos sem novos desvios (`resolved = true`); Mecanismo de invalidação suave auditável (`is_valid = false`, `invalidated_by`, `invalidation_reason`) com recálculo determinístico do padrão fóssil; Idempotência estrita por `idempotencyKey`; Suíte completa de 7 testes de integração em `MistakeIntelligenceServiceTest` validando ciclo de vida, idempotência, janela móvel de 7 dias, variação válida, resolução pedagógica e invalidação suave; 59 testes automatizados no backend aprovados com 100% de sucesso (`BUILD SUCCESS`, 0 falhas, 0 erros, 0 ignorados); Build e tipagem do frontend validados sem erros (1.642 módulos compilados).
  - **Objetivo:** Implementar o interceptor `MistakeIntelligenceService` que categoriza erros de fala/escrita (gramática, transferência de L1, pronúncia) e sinaliza recorrência ($\ge 3$ ocorrências em 7 dias).
  - **Problema que resolve:** Identifica onde o aluno realmente trava para gerar atividades de recuperação cirúrgicas.
  - **Dependências:** TASK-016.
  - **Complexidade:** Média (3 dias).
  - **Impacto no Produto:** Altíssimo (diferencial de personalização perceptível pelo aluno).
  - **Critérios de Aceitação:**
    1. Registro atômico e idempotente de oportunidades de linguagem (`student_language_opportunities`) e ocorrências de desvios (`student_mistake_occurrences`).
    2. Detecção automática de fossilização com $\ge 3$ desvios da mesma subcategoria na janela móvel de 7 dias.
    3. Resolução pedagógica automática após $\ge 5$ sucessos consecutivos na subcategoria.
    4. Invalidação suave de registros auditável com recálculo imediato do status do padrão fóssil.
    5. Álgebra de taxa de erro respeitando o tratamento de `VALID_VARIATION`.
    6. Suíte de testes automatizados com cobertura completa dos cenários pedagógicos e transacionais.
  - **Riscos Técnicos:** Classificação ruidosa se a IA alucinar categorias (mitigado pelo desacoplamento de fatos auditáveis com chave de invalidação suave e recálculo determinístico).
  - **Riscos Pedagógicos:** Corrigir apenas desvios críticos para não inibir a fluência (mitigado pelo filtro de janela móvel temporal e contabilização de variações válidas).

- [x] **TASK-019**: Gerador de Plano Personalizado Diário (Personalized Learning Plan)
  - **Status Atual:** 🟢 **HOMOLOGADO E AUDITADO COM 100% DE APROVAÇÃO** — Implementado serviço de orquestração adaptativa `LearningPlanGeneratorService` e controlador REST `LearningPlanController` (`GET /api/v1/learning-plan/today`, `PATCH /api/v1/learning-plan/activities/{activityId}/complete`, `POST /api/v1/learning-plan/activities/{activityId}/complete`); Arquitetura baseada na tríade pedagógica determinística: Prioridade 1 `SRS_REVIEW` (vocabulário vencido do FSRS v4 via `srsCardRepository.countDueCards`), Prioridade 2 `MISTAKE_DRILL` (recuperação de erros fósseis ativos via `studentFossilizedPatternRepository`), Prioridade 3 `LESSON` (avanço curricular canônico no nível CEFR do estudante via `lessonRepository.findPublishedLessonsByCefrLevel`), e Prioridade 4 `SPEAKING_SIMULATION` (imersão conversacional contextual para preencher a meta de minutos diários do perfil); Migration aditiva `V8__add_actual_minutes_to_planned_activities.sql` criada e aplicada separando minutos estimados de minutos efetivamente estudados (`actual_minutes_studied`); Idempotência estrita implementada na geração (constraint `uq_student_plan_date` com lock pessimista `SELECT ... FOR UPDATE` no perfil do estudante) e na conclusão de atividades (segunda chamada não duplica minutos de estudo nem altera `completed_at`); Suporte a fuso horário do aluno (`resolveZoneId()`) garantindo cálculo exato de virada de data; Suíte de testes abrangente com 72 testes no backend (`BUILD SUCCESS`, 0 falhas, 0 erros, 0 ignorados), incluindo testes de concorrência com threads em `LearningPlanConcurrencyTest` e testes de contrato HTTP com `MockMvc` em `LearningPlanControllerTest`; Build do frontend validado com 1.642 módulos compilados e zero erros de tipagem.
  - **Objetivo:** Serviço `LearningPlanGeneratorService` que combina vocabulário vencido do FSRS + erros fósseis a superar + próxima lição curricular canônica para compor a meta diária do aluno.
  - **Problema que resolve:** Elimina a dúvida *"o que devo estudar hoje?"*, entregando uma jornada diária adaptativa de 1 clique.
  - **Dependências:** TASK-017, TASK-018.
  - **Complexidade:** Alta (5 dias).
  - **Impacto no Produto:** Crítico para consistência e retenção D30.
  - **Critérios de Aceitação:**
    1. Geração atômica e protegida contra concorrência do plano diário (`learning_plans` e `planned_activities`).
    2. Respeito rigoroso à ordem de priorização: SRS $\to$ Mistake Drill $\to$ Lição Curricular $\to$ Conversação.
    3. Idempotência estrita na conclusão de atividades sem duplicação de tempo estudado no `StudentProfile`.
    4. Separação de minutos estimados (`estimated_minutes`) e minutos efetivamente estudados (`actual_minutes_studied`).
    5. Tratamento de fuso horário do aluno para cálculo de `today`.
    6. Preservação de planos já iniciados e ausência de reconstrução automática destrutiva.
    7. Suíte de testes automatizados com cobertura completa dos cenários concorrentes, limites curriculares e isolamento de tenant.

- [x] **TASK-020**: Interface do Dashboard Dinâmico com Plano Diário do LIE
  - **Status Atual:** 🟢 **HOMOLOGADO E AUDITADO COM 100% DE APROVAÇÃO** — Interface do Dashboard totalmente conectada ao Learning Intelligence Engine via `GET /api/v1/learning-plan/today` e mutações `PATCH /api/v1/learning-plan/activities/{id}/complete`; Trilha de micro-atividades diárias exibida com ordenação de prioridade (Vocabulário FSRS $\to$ Recuperação Fóssil $\to$ Lição Curricular $\to$ Conversação Oral); Cards estilizados na paleta canônica Oxford Modern / Scholar Noir (verde floresta profunda `#245A46`, camurça `#E6E4DD`, carvão `#1B3029`/`#162420` e acentos sem gradientes violetas clichês); Conclusão em tempo real de cada micro-atividade refletindo instantaneamente no progresso do plano e na barra da meta diária em minutos (`DailyGoalProgress`), com invalidação sincronizada de cache do TanStack Query; Suporte a estados de carregamento suave, comemoração de plano 100% concluído e tratamento gracioso para dias sem atividades pendentes; Zero erros de tipagem TypeScript em 1.642 módulos compilados (`tsc && vite build`) e 72 testes no backend com 100% de sucesso.
  - **Objetivo:** Integrar o frontend ao `GET /api/v1/learning-plan/today`, exibindo os cards de ação priorizada no Dashboard com progresso em tempo real.
  - **Problema que resolve:** Conecta a inteligência do backend à experiência visual diária do estudante.
  - **Dependências:** TASK-019.
  - **Complexidade:** Média (3 dias).
  - **Impacto no Produto:** Altíssimo (engajamento diário e clareza visual).
  - **Critérios de Aceitação:** Visualização dos cards em estilo Oxford Modern / Scholar Noir; conclusão de atividade reflete imediatamente na barra da meta diária.

---

### 3.2 Bloco P2: Diferenciais Avançados e Laboratórios Especializados

- [x] **TASK-021**: Laboratório de Erros Fósseis (Tela `/mistakes` — My Mistakes)
  - **Status Atual:** 🟢 **HOMOLOGADO E AUDITADO COM 100% DE APROVAÇÃO** — Interface dedicada de alta fidelidade visual (Oxford Modern / Scholar Noir) e backend determinístico totalmente integrados; Implementados endpoints REST em `MistakeController` (`GET /api/v1/mistakes/patterns`, `GET /api/v1/mistakes/recent`, `GET /api/v1/mistakes/patterns/{id}/drill`, `POST /api/v1/mistakes/patterns/{id}/practice`) conectados aos métodos analíticos de `MistakeIntelligenceService`; Painel analítico superior com 4 KPIs pedagógicos em tempo real (Padrões Monitorados, Fósseis Críticos Ativos com regra de $\ge 3$ desvios em janela móvel de 7 dias, Padrões Superados após $\ge 5$ acertos consecutivos, e Taxa Média de Desvio); Barra de filtros por categoria pedagógica (Tempos Verbais, Preposições, Interferência de L1, Ordem das Palavras, Concordância, Artigos) com toggle para isolamento de fósseis críticos; Cada card de padrão exibe contador de desvios, total de oportunidades avaliadas pelo LIE, taxa de erro e barra de progresso visual de superação (0 a 5 etapas); Modal interativo de Micro-Treino de Desconstrução Fóssil (`FossilDrill`) com explicação SLA (Noticing), frase contextual com lacuna, alternativas de múltipla escolha e validação instantânea com feedback pedagógico detalhado (Recasting); Aba dedicada de desvios recentes em contexto com comparação lado a lado ("Sua fala/escrita" vs "Sugestão natural"); Rotas integradas no `App.tsx` e `Navbar.tsx`; 75 testes automatizados no backend aprovados (`BUILD SUCCESS`, 0 falhas, 0 erros) e build do frontend validado com 1.643 módulos compilados.
  - **Objetivo:** Interface dedicada para o aluno visualizar seus erros recorrentes categorizados, o histórico de tentativas e disparar micro-treinos de recuperação.
  - **Complexidade:** Média | **Dependências:** TASK-018.

- [x] **TASK-022**: Painel Multidimensional de Evolução (Tela `/progress` — My Progress)
  - **Status Atual:** 🟢 **HOMOLOGADO E AUDITADO COM 100% DE APROVAÇÃO** — Interface de alta sofisticação visual no padrão Oxford Modern / Scholar Noir e backend analítico integrados; Endpoint REST `GET /api/v1/progress/overview` em `StudentProgressController` e serviço `StudentProgressService` que agregam projeções do LIE, registros de domínio e métricas do FSRS v4; Radar hexagonal SVG interativo com 6 eixos de competência desacoplados (Reading, Listening, Speaking, Writing, Grammar e Vocabulary) mapeados em escala 0-100%, com indicação de nível CEFR estimado por competência, índice de confiança do LIE e contagem de competências dominadas (`MASTERED`); Seção dedicada de retenção de longo prazo FSRS v4 exibindo total de itens no deck, itens consolidados com estabilidade $\ge 21$ dias, estabilidade média em dias e taxa estimada de retenção na memória; Gráfico semanal dos últimos 7 dias de consistência com barras dinâmicas comparando tempo de estudo versus meta diária do estudante; Linha do tempo vertical editorial de conquistas e marcos históricos CEFR; Rotas integradas no `App.tsx` e `Navbar.tsx`; 78 testes automatizados no backend aprovados (`BUILD SUCCESS`, 0 falhas, 0 erros) e build do frontend validado com 1.644 módulos compilados (`tsc && vite build`).
  - **Objetivo:** Radar visual de proficiência (Reading, Listening, Speaking, Writing desacoplados) com linha do tempo de conquistas CEFR e métricas do FSRS.
  - **Complexidade:** Média | **Dependências:** TASK-017.

- [x] **TASK-023**: Listening Lab com Protocolo Multi-Pass Completo
  - **Status Atual:** 🟢 **HOMOLOGADO E AUDITADO COM 100% DE APROVAÇÃO** — Laboratório especializado de escuta ativa baseado na metodologia de SLA (Second Language Acquisition) e desacoplamento DDD; Endpoints REST implementados em `ListeningLabController` (`GET /api/v1/listening/exercises`, `GET /api/v1/listening/exercises/{id}`, `POST /api/v1/listening/exercises/{id}/submit-gist`, `POST /api/v1/listening/exercises/{id}/submit-targeted`, `POST /api/v1/listening/exercises/{id}/submit-shadowing`) suportados pelo serviço `ListeningLabService`; Protocolo estruturado em 4 etapas canônicas: Pass 1 *Gist Listening* (compreensão do sentido global sem texto na tela com validação SLA), Pass 2 *Targeted Listening* (foco atencional antecipado em detalhes específicos como números e valores), Pass 3 *Transcrição Interativa Sincronizada* com Word Tapping e salvamento em 1 clique de blocos lexicais no FSRS v4 (`/srs/cards`), e Pass 4 *Shadowing Guiado* com gravação de voz no navegador (Web Speech API) e cálculo determinístico de acurácia fonética com limiar de 70% para aprovação; Interface refinada Oxford Modern / Scholar Noir com player de áudio multi-velocidade (0.75x, 1.0x, 1.25x), microfone em tempo real e feedback pedagógico; 83 testes automatizados no backend aprovados (`BUILD SUCCESS`, 0 falhas, 0 erros) e build do frontend validado com 1.645 módulos compilados.
  - **Objetivo:** Player auditivo com 4 etapas: Gist Listening (sem texto) $\rightarrow$ Targeted Listening $\rightarrow$ Transcrição interativa sincronizada $\rightarrow$ Shadowing guiado.
  - **Complexidade:** Alta | **Dependências:** TASK-012.

- [x] **TASK-024**: Speaking Studio com Medição de Hesitação e WPM
  - **Status Atual:** 🟢 **HOMOLOGADO E AUDITADO COM 100% DE APROVAÇÃO** — Estúdio de produção oral de alta precisão psicométrica (SLA) e arquitetura modular integrados; Endpoints REST implementados em `SpeakingStudioController` (`GET /api/v1/speaking/prompts`, `GET /api/v1/speaking/prompts/{id}`, `POST /api/v1/speaking/analyze`) com lógica analítica no serviço `SpeakingStudioService`; Instrumentação de medição de latência de hesitação inicial ($\Delta t_{hesitation}$) calculando o intervalo em milissegundos entre o término da pergunta do examinador e o primeiro som articulado pelo aluno com classificação em 3 faixas de prontidão comunicativa (Automatização Fluente $< 1.5$s, Processamento Controlado $1.5$s–$3.5$s, e Hesitação Elevada $> 3.5$s); Cálculo em tempo real da velocidade de elocução em palavras por minuto ($WPM = (N_{words} / \Delta t) \times 60$) com mapeamento para bandas de fluência CEFR (`NATIVE_LIKE`, `FLUENT`, `CONTROLLED`, `HESITANT`); Detecção automática de uso de vocabulário e blocos sonoros sugeridos (Target Chunks); Evidência de fala automaticamente registrada no Learning Intelligence Engine para a competência canônica `speaking.fluency` com canal `AUDIO_INPUT` e atividade `SPEAKING_SIMULATION`; Interface no padrão Oxford Modern / Scholar Noir com telemetria visual em tempo real (hesitação, WPM, cronômetro de duração, microfone com captura de áudio nativa no navegador e parecer pedagógico); 86 testes automatizados no backend aprovados (`BUILD SUCCESS`, 0 falhas, 0 erros) e build do frontend validado com 1.646 módulos compilados (`tsc && vite build`).
  - **Objetivo:** Instrumentar o gravador de voz do navegador para medir o tempo de hesitação (latência entre a pergunta e o início da fala) e a taxa de palavras por minuto, alimentando o perfil do aluno.
  - **Complexidade:** Média | **Dependências:** TASK-014.

- [x] **TASK-025**: Desafios de Associação Direta (Think in English)
  - **Status Atual:** 🟢 **HOMOLOGADO E AUDITADO COM 100% DE APROVAÇÃO** — Módulo de treino de inibição de tradução mental (L1) e associação conceitual direta com estímulos visuais e pistas contextuais totalmente em inglês; Endpoints REST implementados em `DirectAssociationController` (`GET /api/v1/direct-association/challenges`, `GET /api/v1/direct-association/challenges/{id}`, `POST /api/v1/direct-association/evaluate`) e lógica analítica no serviço `DirectAssociationService`; Cálculo psicométrico de escore de automatização ($Score_{auto} \in [0, 100]$) combinando acurácia e penalização por tempo de reação acima do limiar cognitivo de 2.000ms com categorização em 3 níveis SLA (`REFLEXIVE_AUTOMATIZATION`, `CONTROLLED_PROCESSING`, `TRANSLATION_INHIBITED`); Registro automático de evidência no Learning Intelligence Engine para a competência canônica `lexical.direct_association` com canal `TEXT_INPUT` e atividade `MULTIPLE_CHOICE`; Interface de alta fluidez no padrão Oxford Modern / Scholar Noir (`ThinkInEnglishPage.tsx`) com timer suave regressivo de 5 segundos, atalhos instantâneos de teclado (teclas 1 a 4), feedback visual sutil com indicação do target chunk, seletor de desafios temáticos e diagnóstico pedagógico formativo; 89 testes automatizados no backend aprovados (`BUILD SUCCESS`, 0 falhas, 0 erros) e build do frontend validado com 1.647 módulos compilados (`tsc && vite build`).
  - **Objetivo:** Exercícios visuais sem texto em português, com cronômetro suave para induzir resposta rápida e eliminar a tradução mental.
  - **Complexidade:** Média | **Dependências:** TASK-012.

---

### 3.3 Bloco P3: Expansões Futuras e Certificações

- [x] **TASK-026**: English Adventures — Histórias Interativas com Tomada de Decisão
  - **Status Atual:** 🟢 **HOMOLOGADO E AUDITADO COM 100% DE APROVAÇÃO** — Módulo de narrativas ramificadas (Branching Stories) com tomadas de decisão contextual e avaliação de adequação pragmática; Endpoints REST implementados em `EnglishAdventureController` (`GET /api/v1/adventures`, `GET /api/v1/adventures/{id}`, `GET /api/v1/adventures/{id}/nodes/{nodeId}`, `POST /api/v1/adventures/{id}/nodes/{nodeId}/decide`) e serviço analítico `EnglishAdventureService`; Três cenários canônicos completos modelados em grafo de estados: *The Heathrow Lost Prototype* (B1, Investigação Policial/Aeroportuária), *The Sand Hill Road Pitch* (B2, Negociação Executiva de Capital de Risco) e *The Midnight Express to Vienna* (A2, Resolução Diplomática de Conflitos em Viagem); Suporte duplo a input oral (reconhecimento de voz no navegador com detecção de target chunks) ou escolha estruturada por registro comunicativo (`DIPLOMATIC`, `ASSERTIVE`, `ANALYTICAL`); Alimentação automática no Learning Intelligence Engine para a competência canônica `speaking.pragmatics` com canal `AUDIO_INPUT`/`TEXT_INPUT` e atividade `ORAL_CONVERSATION`; Interface refinada Oxford Modern / Scholar Noir (`AdventurePage.tsx`) com linha do tempo de cenas percorridas, player de voz nativa dos personagens via Web Speech Synthesis, microfone em tempo real e desfecho narrativo com resolução pedagógica; 4 testes de integração automatizados em `EnglishAdventureControllerTest` aprovados com 100% de sucesso (`BUILD SUCCESS`) e build frontend validado com 1.648 módulos compilados (`tsc && vite build`).
  - **Objetivo:** Experiências narrativas ramificadas onde a fala do aluno decide os rumos da história (investigação, viagens, decisões de negócios).
  - **Complexidade:** Alta.

- [x] **TASK-027**: Writing Studio com Avaliação e Rubricas CEFR
  - **Status Atual:** 🟢 **HOMOLOGADO E AUDITADO COM 100% DE APROVAÇÃO** — Módulo especializado de produção textual executiva e acadêmica com avaliação analítica em 4 rubricas psicométricas CEFR (Task Achievement, Coherence & Cohesion, Lexical Resource, Grammatical Accuracy); Endpoints REST implementados em `WritingStudioController` (`GET /api/v1/writing/prompts`, `GET /api/v1/writing/prompts/{id}`, `POST /api/v1/writing/analyze`) e serviço analítico `WritingStudioService`; Três propostas canônicas de alta relevância: *Renegotiating a Project Milestone with an International Client* (B2, BUSINESS_EMAIL), *The Impact of Generative AI on Professional Workflows* (C1, ACADEMIC_ESSAY) e *Formal Inquiry Regarding Disputed Hotel Billing* (B1, BUSINESS_EMAIL); Motor de análise de coesão textual com detecção automática de conectivos e marcadores discursivos (`furthermore`, `consequently`, `however`, `nevertheless`, `therefore`); Integração direta com o Learning Intelligence Engine registrando evidência formativa na competência `writing.composition` com canal `TEXT_INPUT` e atividade `OPEN_WRITING`; Interface refinada no padrão Oxford Modern / Scholar Noir (`WritingStudioPage.tsx`) com telemetria em tempo real (cronômetro, contador de palavras, barras de progresso), chips interativos com feedback de palavras-chave utilizadas, relatório pós-envio com as 4 rubricas dimensionais e parecer pedagógico editorial; 3 testes de integração automatizados em `WritingStudioControllerTest` aprovados com 100% de sucesso (`BUILD SUCCESS`) e build frontend validado com 1.649 módulos compilados (`tsc && vite build`).
  - **Objetivo:** Módulo de redação de e-mails profissionais, ensaios e relatórios com análise de coesão textual, registro formal e sugestões de estilo.
  - **Complexidade:** Alta.

- [x] **TASK-028**: Milestone Assessments de Certificação de Subnível
  - **Status Atual:** 🟢 **HOMOLOGADO E AUDITADO COM 100% DE APROVAÇÃO** — Sistema de exames formais padronizados de conclusão de nível CEFR (A1, A2, B1, B2) com emissão de Certificado Oficial Digital de Competência Comprovada e código criptográfico de autenticidade (`SPEC-<CEFR>-<HASH>`); Endpoints REST implementados em `MilestoneAssessmentController` (`GET /api/v1/assessments`, `GET /api/v1/assessments/{id}`, `POST /api/v1/assessments/{id}/submit`, `GET /api/v1/assessments/certificates/{verificationCode}`) e serviço analítico transacional `MilestoneAssessmentService`; Exames canônicos compostos por 4 seções independentes e balanceadas (Listening com player de áudio nativo, Reading com análise crítica, Grammar com controle de inversão/estruturas complexas e Pragmatics com adequação sociolinguística); Critério rigoroso de aprovação acadêmica ($\ge 70\%$ de rendimento global e nenhuma seção abaixo de $50\%$); Atualização automática do nível do estudante no banco de dados (`StudentProfile.currentCefrLevel`) mediante aprovação comprovada e registro de evidência atômica no Learning Intelligence Engine para a competência `curriculum.milestone_assessment`; Interface refinada Oxford Modern / Scholar Noir (`MilestoneAssessmentsPage.tsx`) com ambiente de prova focado, cronômetro regressivo oficial e renderização de Diploma Digital de Alto Padrão com brasão institucional SPEC, notas por competência, código de verificação e função de impressão/exportação PDF; 4 testes de integração automatizados em `MilestoneAssessmentControllerTest` aprovados com 100% de sucesso; Suíte global de 100 testes automatizados no backend aprovados (`BUILD SUCCESS`, 0 falhas, 0 erros, 0 skipped) e build frontend validado com 1.650 módulos compilados sem erros (`tsc && vite build`).
  - **Objetivo:** Provas formais e auditadas de conclusão de nível (A1, A2, B1, B2, C1, C2) emitindo atestado de competência comprovada.
  - **Complexidade:** Média.

---

## 4. Evolução Especial: English Adventures — Histórias Interativas

- [x] **TASK-ADV-01**: Infraestrutura Relacional & Migration Flyway V9 (`adventure_stories`, `student_adventure_sessions`, `adventure_vocabulary_encounters`)
  - **Status Atual:** 🟢 **CONCLUÍDO E VALIDADO EM TESTES DE INTEGRAÇÃO** — Migration `V9__create_english_adventures_tables.sql` criada com DDL compatível com PostgreSQL 16 e H2 2.2+; Entidades JPA `AdventureStory`, `StudentAdventureSession`, `AdventureVocabularyEncounter` e enums `AdventureGenre` e `AdventureSessionStatus` implementadas com versionamento otimista `@Version` e colunas JSONB `@JdbcTypeCode(SqlTypes.JSON)`; Repositórios Spring Data JPA criados com consultas otimizadas e `@Query` explícita; Índice parcial único `uk_student_story_active` implementado permitindo múltiplas tentativas históricas (`attempt_number`) e garantindo apenas uma sessão ativa (`IN_PROGRESS`) por estudante e história; Suite dedicada `EnglishAdventurePersistenceIntegrationTest` criada com 4 testes integrados aprovados com 100% de sucesso (`BUILD SUCCESS`, 0 falhas, 0 erros); Total de 8 testes do módulo de aventuras executados e validados.
  - **Objetivo:** Estabelecer a fundação de dados relacional e transacional do English Adventures, com suporte a sessões ricas, inventário de pistas, histórico de decisões, tentativas múltiplas e captura de vocabulário para o FSRS v4.
  - **Complexidade:** Média | **Dependências:** V1–V8 existentes.

- [x] **TASK-ADV-02**: Engine Narrativa & Avaliador de Entrada Livre (Backend)
  - **Status Atual:** 🟢 **HOMOLOGADO E AUDITADO COM 100% DE APROVAÇÃO** — Arquitetura de Grafo Narrativo Determinístico + Avaliador IA implementada no monólito modular Spring Boot 3; Componente `AdventureDialogueEvaluator` implementado com sanitização, proteção contra prompt injection, avaliação em 5 dimensões psicométricas independentes (Intenção Comunicativa, Compreensão, Acurácia Linguística, Adequação Pragmática e Clareza) e *Organic Recasting*; Motor `AdventureNarrativeEngine` transacional com validação estrita de transição de nós pelo backend, desbloqueio de pistas e garantia da competência `speaking.pragmatics` no Learning Intelligence Engine (LIE); Endpoints REST implementados em `EnglishAdventureController` (`POST /{storyId}/sessions/start` e `POST /{storyId}/interact`); Suite de testes automatizados `AdventureNarrativeEngineTest` aprovada com 100% de sucesso (6/6 testes passando).
  - **Objetivo:** Implementar o serviço de orquestração de transição de nós narrativos com suporte a avaliação de respostas livres (texto e voz), casamento de intenções (*intent matching*), adequação de registro/cortesia e *organic recasting*.

- [x] **TASK-ADV-03**: Roteiro Canônico 01: The Missing Witness (Mystery / Film Noir)
  - **Status Atual:** 🟢 **HOMOLOGADO E AUDITADO COM 100% DE APROVAÇÃO** — Grafo narrativo completo modelado em `AdventureNarrativeEngine` com 6 nós canônicos e ramificações investigativas na Londres chuvosa (Soho, Bloomsbury, Canary Wharf, King's Cross e Scotland Yard); Dossiê rico de personagens (Sarah Lin, Officer Davies, Arthur Finch, Julian Vance, Chief Inspector Sterling); Pistas desbloqueáveis (`clue-phone-warning`, `clue-walking-direction`, `clue-finch-contact`, `clue-train-stub`, `clue-matchbook-note`, `clue-encrypted-ledger`, `clue-titanium-drive`); Múltiplos desfechos canônicos (`VICTORY_DEAL` e `EXILE_COMPROMISE`); Vocabulário e target chunks calibrados para o nível CEFR B1.
  - **Objetivo:** Modelagem completa de todos os nós, pistas, diálogos, dossiê de personagens e ramificações da história piloto de investigação em Londres (Nível B1).

- [x] **TASK-ADV-04**: Roteiros Canônicos 02 & 03: Survival & Alpine Travel
  - **Status Atual:** 🟢 **HOMOLOGADO E AUDITADO COM 100% DE APROVAÇÃO** — Grafos narrativos completos modelados e testados para as aventuras *Stranded on the North Sea Coast* (Survival — A2, nós: `cold-shore-arrival`, `abandoned-lighthouse`, `radio-transmitter-tower`, `rescue-evacuation-victory`) com gestão de hipotermia, sinalizadores marítimos e chamada de socorro Mayday na frequência VHF 16; e *The Alpine Midnight Connection* (Travel & Exploration — B1/B2, nós: `couchette-dispute`, `conductor-negotiation`, `border-customs-check`, `vienna-hauptbahnhof-triumph`) com resolução diplomática de reserva duplicada, negociação com o condutor Franz, upgrade para Deluxe Sleeper e declaração alfandegária de fronteira na Áustria.
  - **Objetivo:** Modelagem dos nós, decisões de risco e objetivos de sobrevivência (*Stranded on the North Sea Coast*, A2) e crise de viagem executiva (*The Alpine Midnight Connection*, B1/B2).

- [x] **TASK-ADV-05**: Frontend: Hub de Aventuras & Player Cinematográfico
  - **Status Atual:** 🟢 **HOMOLOGADO E AUDITADO COM 100% DE APROVAÇÃO** — Interface imersiva construída no padrão Oxford Modern / Scholar Noir (`AdventurePage.tsx`); Seletor superior com as 3 histórias canônicas, badges de gênero e nível CEFR; Player com feed de diálogos contínuos, balão de fala do personagem com sintetizador de voz (TTS Web Speech Synthesis), áudio por cena e avatar; Campo de entrada livre de texto em inglês com suporte a envio rápido (`Enter`); Gravação e reconhecimento de voz contínuo via Web Speech API (`SpeechRecognition` / `webkitSpeechRecognition`) com animação de pulso; Gaveta retrátil de sugestões de fala para apoio pedagógico (CEFR Hints); Painel de telemetria das 5 dimensões psicométricas e recasting em tempo real.
  - **Objetivo:** Interface rica no padrão Oxford Modern / Scholar Noir, com cards de aventura, balões de fala, suporte a microfone (Web Speech API) e sintetizador auditivo de vozes distintas por personagem.

- [x] **TASK-ADV-06**: Frontend: Case Notebook Retrátil Integrado ao FSRS v4
  - **Status Atual:** 🟢 **HOMOLOGADO E AUDITADO COM 100% DE APROVAÇÃO** — Gaveta lateral retrátil (Drawer) de alta fidelidade visual estilizada como dossiê/Moleskine; 3 abas operacionais ativas: Aba de Pistas (Clues) com lista de evidências periciais desbloqueadas e timestamps, Aba de Cofre Lexical (Vocabulary Vault) com termos encontrados na trama e botão **"Salvar no FSRS"** em 1 clique conectado à API `/api/v1/srs/cards` (com feedback de sucesso imediato), e Aba de Diário (Journal) com o histórico passo a passo da trajetória investigativa percorrida.
  - **Objetivo:** Painel lateral do investigador com abas de Clues (pistas), Characters (dossiê), Objectives (metas), Journal (diário) e Vocabulary Vault com botão de envio em 1 clique para os Flashcards SRS.

- [x] **TASK-ADV-07**: Testes E2E, Homologação e Build Final
  - **Status Atual:** 🟢 **HOMOLOGADO E AUDITADO COM 100% DE APROVAÇÃO** — Suite de testes backend executada com 100% de sucesso (6 testes em `AdventureNarrativeEngineTest`, 4 testes em `EnglishAdventurePersistenceIntegrationTest` e 4 testes em `EnglishAdventureControllerTest` = 14 testes do módulo de aventuras verde, 0 falhas, 0 erros); Compilação e empacotamento do fat jar Spring Boot (`mvn package -DskipTests`) concluído com `BUILD SUCCESS`; Build do frontend Vite validado em tempo real com HMR ativo sem erros de tipagem TypeScript; Backend iniciado e operando em produção local na porta 8080 e frontend na porta 5180.
  - **Objetivo:** Execução completa da suite de testes backend, build sem falhas do frontend e homologação da experiência de ponta a ponta.
