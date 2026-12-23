# ENGLISH ADVENTURES — Especificação Funcional, Arquitetural e Pedagógica
## Módulo de Aprendizado de Línguas Imersivo Baseado em Histórias Interativas

> **Versão:** 2.0.0 — Refinamento Sênior Pré-Implementação  
> **Status:** Aguardando Autorização Operacional  
> **Governança:** Monólito Modular Spring Boot 3 (Java 21) + React 19 / TypeScript / Tailwind v4 + PostgreSQL 16 + Learning Intelligence Engine (LIE)

---

## 1. Visão de Produto e Filosofia Arquitetural

O **English Adventures** não é uma gamificação artificial nem uma lista de testes disfarçada com roupagem estética. Trata-se de uma experiência narrativa interativa em que **o inglês é a única ferramenta operacional** disponível para o estudante investigar pistas, sobreviver a intempéries, persuadir interlocutores, negociar imprevistos e tomar decisões com impacto irreversível na trama.

### Os Dois Pilares da Plataforma SPEC:
1. **Core Learning Engine:** Aulas estruturadas, laboratórios deliberados (*Listening Lab*, *Speaking Studio*, *Writing Studio*, *Think in English*) e ciclo de revisão com repetição espaçada (FSRS v4).
2. **English Adventures:** Aplicação prática imersiva da linguagem em cenários simulados de alta verossimilhança narrativa (*Story-Driven Second Language Acquisition*).

Ambos os módulos compartilham o **mesmo cérebro determinístico**: cada palavra desconhecida clicada, erro gramatical contornado via *recasting* ou chunk pragmático mobilizado com sucesso na aventura é imediatamente sincronizado com o perfil psicométrico do aluno (`student_profiles`), alimentando o cálculo de domínio do LIE e o baralho diário de flashcards do FSRS v4.

---

## 2. Arquitetura Narrativa Híbrida: Grafo Rígido + Diálogo Livre Contextual

Para conciliar a liberdade de conversação com o controle pedagógico e a continuidade da trama (eliminando o risco de alucinação da IA), adota-se uma **Arquitetura Narrativa em Camadas**:

```
                                  ┌────────────────────────────────────────┐
                                  │      STATEFUL ADVENTURE ENGINE         │
                                  │   (PostgreSQL + Grafo Determinístico)  │
                                  └───────────────────┬────────────────────┘
                                                      │ Controla o Estado Canônico
                                                      ▼
                      ┌───────────────────────────────────────────────────────────────┐
                      │                 NÓ DE CENA (Adventure Node)                   │
                      │  • Local, Personagem ativo, Contexto Dramático                │
                      │  • Clues desbloqueáveis (Pistas)                              │
                      │  • Intenções Comunicativas Válidas (Intent Graph)             │
                      └──────────────┬───────────────────────────────┬────────────────┘
                                     │                               │
             Fluxo de Entrada Livre  │                               │  Fluxo de Suporte (Scaffolding)
                                     ▼                               ▼
                      ┌─────────────────────────────┐ ┌───────────────────────────────┐
                      │    FREE INPUT EVALUATOR     │ │   SUGGESTED INTENTS & CHUNKS  │
                      │ • Avaliação Semântica (LLM) │ │ • Sugestões para alunos A1/A2 │
                      │ • Reconhecimento de Intenção│ │ • Chunks pragmáticos de apoio │
                      │ • Detecção de Erros Sintaxe │ │ • Modelo de formulação de fala│
                      └──────────────┬──────────────┘ └──────────────┬────────────────┘
                                     │                               │
                                     └───────────────┬───────────────┘
                                                     │
                                                     ▼
                                      ┌──────────────────────────────┐
                                      │    PERSISTÊNCIA & OUTCOME    │
                                      │ • Transição de Nó Narrativo  │
                                      │ • Fala do Personagem (TTS)   │
                                      │ • Atualização Case Notebook  │
                                      │ • Registro Evidência no LIE  │
                                      └──────────────────────────────┘
```

### 2.1. O Mecanismo de Avaliação de Entrada Livre (Free Input Evaluator)
Quando o aluno digita uma pergunta livre ou fala no microfone (ex: *"Did you notice any car parked outside at midnight?"*):
1. **Intention Matching (Casamento de Intenção):** O backend compara semanticamente a entrada do aluno contra os objetivos investigativos da cena atual.
2. **Pragmatic Register & Tone (Registro e Cortesia):** Avalia se a fala respeita a relação hierárquica e social com o personagem (ex: formalidade com um inspetor de polícia vs. empatia com uma vítima assustada).
3. **Linguistic Quality (Correção Gramatical e Clareza):** 
   - Se a mensagem for compreensível apesar de pequenas falhas morfológicas, o personagem compreende a ideia e responde organicamente, aplicando *recasting* (repetindo a estrutura correta de modo natural na sua resposta).
   - Se a formulação for incompreensível ou gramaticalmente ambígua (ex: *"Where did he nervous?"*), o personagem expressa confusão em inglês (*"I'm sorry, did you mean why was he nervous, or where was he heading?"*), dando ao aluno a oportunidade de reformular sem quebrar o pacto ficcional.

---

## 3. Case Notebook — O Caderno do Investigador

Componente visual e de estado integrado que serve como central de controle da aventura:

| Seção | Conteúdo | Efeito no Jogo e na Pedagogia |
| :--- | :--- | :--- |
| **Clues (Pistas)** | Evidências materiais, recibos, horários, depoimentos contraditórios. | Pistas destravadas liberam novas opções de diálogo em nós futuros. |
| **Characters (Dossiê)** | Ficha de cada personagem: ocupação, motivação aparente, nível de cooperação e consistência do álibi. | Atualizado dinamicamente conforme novas informações são reveladas. |
| **Objectives (Metas)** | Objetivos primários e secundários ativos na cena atual (ex: *Confirm Julian's departure time*). | Guia cognitivo para foco na investigação sem dispersão. |
| **Journal (Diário)** | Registro em prosa estilizada do progresso cronológico dos fatos. | Oportunidade rica de leitura e consolidação de tempos verbais passados (*Narrative Past*). |
| **Vocabulary Vault** | Chunks e palavras novas descobertas na cena, com pronúncia e contexto. | Integração com um clique para enviar ao baralho de repetição espaçada FSRS v4 (`srs_cards`). |
| **Decision Ledger** | Linha do tempo com as bifurcações críticas escolhidas e suas consequências diretas. | Transparência de causa e efeito para o aluno rever seus caminhos. |

---

## 4. Adaptação Pedagógica Dinâmica & SLA

A aventura não rebaixa artificialmente a história quando o aluno erra, nem impõe uma barreira intransponível:

1. **Princípio de Krashen ($i+1$ Contextual):** O vocabulário avançado é sempre sustentado por pistas de contexto, entonação de voz e ilustrações de apoio no cenário.
2. **Scaffolding Sob Demanda:**
   - Alunos confiantes digitam ou falam livremente sem ver alternativas.
   - Caso o aluno fique inativo por mais de 20 segundos ou solicite ajuda, a interface oferece *Inquiry Starters* (inícios de frase como *"Could you tell me more about..."* ou *"Why did you think..."*).
3. **Organic Recasting (Gestão do Erro sem Descontinuidade):** Proibido exibir caixas vermelhas com dizeres "Você errou a gramática". A reação é 100% dialógica e realista no idioma-alvo.
4. **Alimentação Contínua do Learning Intelligence Engine:**
   - Evidências computadas: Precisão léxico-pragmática ($0.0$ a $1.0$), latência de formulação e uso de marcadores discursivos.

---

## 5. Experiência de Áudio e Voz Nativa

1. **Vozes Distintas por Personagem:** Utilização do mecanismo nativo de Web Speech API / TTS com síntese configurada por gênero, tom e pitch (`pitch`, `rate`, `lang: en-GB` ou `en-US`), conferindo personalidade auditiva única a cada interlocutor sem custo de infraestrutura.
2. **Player de Áudio com Controle Editorial:**
   - Velocidade ajustável (0.75x, 1.0x, 1.25x).
   - Possibilidade de ouvir apenas a frase do personagem ou ouvir a narração do ambiente.
3. **Modo Microfone (Speech-to-Text):**
   - Transcrição em tempo real enquanto o aluno fala.
   - Avaliação de inteligibilidade e correspondência com a intenção comunicativa pretendida.

---

## 6. Planejamento Narrativo Completo das Três Aventuras Piloto

### Aventura 01 — The Missing Witness
- **Gênero:** Detective Mystery / Film Noir
- **Nível Alvo:** B1 (com scaffolding para A2 e enriquecimento para B2)
- **Cenário:** Londres chuvosa, Soho e Bloomsbury. Década contemporânea com atmosfera clássica de investigação.
- **Duração Estimada:** 35–50 minutos (dividida em 3 Capítulos).

#### Elenco e Motivações:
- **Detective Vance (O Jogador):** Investigador privado meticuloso contratado para localizar Julian Vance, testemunha-chave em um caso de corrupção corporativa internacional.
- **Sarah Lin (A Vizinha/Colega):** Última pessoa a ver Julian. Está apreensiva e teme represálias, mas deseja ajudar se sentir segurança no investigador.
- **Officer Davies (Metropolitan Police):** Policial cético que considera o desaparecimento voluntário e reluta em liberar relatórios confidenciais sem persuasão diplomática.
- **Arthur Pendelton (Executivo da FinTech):** Chefe de Julian. Demonstra cortesia excessiva, mas omite auditorias financeiras recentes.

#### Estrutura de Capítulos e Acontecimentos:
1. **Capítulo 1: The Midnight Departure (Soho Apartment):**
   - *Cena 1:* Entrevista com Sarah Lin na portaria. O aluno deve obter o horário exato da saída e o estado emocional de Julian (*"Why was he nervous?"* destrava a menção a um telefonema urgente).
   - *Cena 2:* Inspeção do apartamento de Julian. Coleta de pistas: um bilhete rasgado com uma anotação em código (*"Vault 14 - Platform 3"*) e uma xícara de café ainda morna.
2. **Capítulo 2: The Police Dossier & Contradictions (Bloomsbury Precinct):**
   - *Cena 1:* Interrogatório com o Officer Davies. O aluno precisa usar registro diplomático formal para ter acesso às gravações de câmeras de segurança sem ser barrado por desacato.
   - *Cena 2:* Análise das imagens de trânsito. O aluno descobre que Julian não entrou em um táxi, mas seguiu a pé para o metrô de King's Cross.
3. **Capítulo 3: King's Cross St. Pancras (The Final Clue):**
   - *Cena 1:* Confronto com Pendelton na sala de espera executiva.
   - *Desfecho A (Sucesso Pleno):* Com perguntas precisas e apresentação das pistas do bilhete, Pendelton recua e Julian é localizado sob custódia segura na estação internacional.
   - *Desfecho B (Falha Investigativa / Beco sem Saída):* Caso o aluno adote postura agressiva ou formule perguntas incoerentes, Pendelton aciona seus advogados, Davies encerra o acesso e a testemunha embarca para a Europa sem depor.

---

### Aventura 02 — Stranded on the North Sea Coast
- **Gênero:** Survival & Resilience
- **Nível Alvo:** A2 / B1
- **Cenário:** Costa rochosa e tempestuosa da Escócia / Mar do Norte.
- **Duração Estimada:** 30–40 minutos.

#### Elenco e Motivações:
- **Sobrevivente (O Jogador):** Turista cujo barco de observação sofreu avaria durante vendaval repentino.
- **Callum (Guarda do Antigo Farol Desativado):** Escocês idoso, lacônico e pragmático, com sotaque distinto. Testa a clareza e determinação do jogador antes de compartilhar seus suprimentos e o rádio valvulado.
- **Operadora da Guarda Costeira (Voz de Rádio):** Exige dados técnicos precisos (coordenadas, ferimentos, ponto cardeal) sob estática intensa.

#### Estrutura de Capítulos:
1. **Capítulo 1: Cold Shore & Immediate Sheltering:** O aluno deve tomar decisões rápidas de sobrevivência em inglês: identificar sinais de hipotermia, escolher entre buscar abrigo rochoso ou seguir pegadas na lama.
2. **Capítulo 2: The Lighthouse Encounter:** Diálogo com Callum. O aluno precisa descrever a gravidade da tempestade e negociar o uso do gerador de emergência demonstrando cortesia e clareza prática.
3. **Capítulo 3: Mayday Transmission:** Uso do radiotransmissor. O aluno deve soletrar termos de socorro, reportar condições meteorológicas e confirmar ponto de resgate.

---

### Aventura 03 — The Alpine Midnight Connection
- **Gênero:** Travel Crisis & High-Stakes Negotiation
- **Nível Alvo:** B1 / B2
- **Cenário:** Trem Noturno Zurique–Viena e Estação Central de Munique.
- **Duração Estimada:** 35–45 minutos.

#### Elenco e Motivações:
- **Viajante Executivo (O Jogador):** Precisa chegar a Viena antes das 9h para a assinatura de um contrato vital da sua empresa.
- **Conductor Weber:** Fiscal austríaco inflexível quanto às regras de reserva de cabine leito.
- **Elena Rostova:** Passageira internacional que ocupa a mesma cabine por uma falha do sistema ferroviário.
- **Station Master Kramer:** Gerente da estação de transbordo com poder discricionário para reacomodar passageiros em vagões de primeira classe.

#### Estrutura de Capítulos:
1. **Capítulo 1: The Double-Booking Incident:** O aluno precisa negociar com Elena e com Weber sem perder a compostura britânica/internacional, articulando argumentos lógicos de horário de compra.
2. **Capítulo 2: The Emergency Detour in Munich:** Uma nevasca bloqueia a linha principal. O aluno precisa interrogar atendentes na plataforma em meio ao caos da multidão para encontrar a rota alternativa via Salzburgo.
3. **Capítulo 3: The Boardroom Deadline:** Chegada a Viena e fechamento da negociação contratual.

---

## 7. Modelo de Domínio Atualizado (PostgreSQL 16)

```sql
-- 1. Catálogo Mestre de Histórias
CREATE TABLE IF NOT EXISTS adventure_stories (
    id VARCHAR(64) PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    synopsis TEXT NOT NULL,
    genre VARCHAR(64) NOT NULL,
    target_cefr VARCHAR(8) NOT NULL,
    cover_image_url VARCHAR(512),
    estimated_minutes INT NOT NULL,
    initial_node_id VARCHAR(64) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 2. Sessão Rica do Estudante (Com Estado Completo de Case Notebook e Histórico)
CREATE TABLE IF NOT EXISTS student_adventure_sessions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_profile_id UUID NOT NULL REFERENCES student_profiles(id) ON DELETE CASCADE,
    story_id VARCHAR(64) NOT NULL REFERENCES adventure_stories(id),
    current_node_id VARCHAR(64) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'IN_PROGRESS', -- IN_PROGRESS, COMPLETED, FAILED
    total_decisions INT DEFAULT 0,
    clues_collected JSONB NOT NULL DEFAULT '[]'::jsonb,
    characters_met JSONB NOT NULL DEFAULT '[]'::jsonb,
    journal_entries JSONB NOT NULL DEFAULT '[]'::jsonb,
    decision_history JSONB NOT NULL DEFAULT '[]'::jsonb,
    free_input_dialogue_log JSONB NOT NULL DEFAULT '[]'::jsonb,
    vocabulary_discovered JSONB NOT NULL DEFAULT '[]'::jsonb,
    started_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT uk_student_story_active UNIQUE(student_profile_id, story_id)
);

-- 3. Vocabulário Capturado na Aventura e Conexão ao FSRS v4
CREATE TABLE IF NOT EXISTS adventure_vocabulary_encounters (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id UUID NOT NULL REFERENCES student_adventure_sessions(id) ON DELETE CASCADE,
    student_profile_id UUID NOT NULL REFERENCES student_profiles(id) ON DELETE CASCADE,
    word_or_chunk VARCHAR(128) NOT NULL,
    cefr_level VARCHAR(8) NOT NULL,
    context_sentence TEXT NOT NULL,
    is_mastered BOOLEAN DEFAULT FALSE,
    sent_to_srs BOOLEAN DEFAULT FALSE,
    srs_card_id UUID REFERENCES srs_cards(id) ON DELETE SET NULL,
    encountered_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);
```

---

## 8. Estratégia de Testes e Homologação

1. **Testes Unitários:**
   - Validação dos nós determinísticos, transições e regras de falha/sucesso.
   - Algoritmo de correspondência de intenções livres (*Semantic Matcher* e *Recasting Generator*).
2. **Testes de Integração:**
   - Persistência e retomada transacional de sessão com concorrência via `MockMvc` e base de testes H2/PostgreSQL.
   - Sincronização automática entre *Vocabulary Vault* do Case Notebook e `srs_cards` (FSRS v4).
3. **Testes de Frontend & Acessibilidade:**
   - Tipagem rigorosa em TypeScript sem erros no `tsc --noEmit`.
   - Navegação completa por teclado, leitor de tela e contraste Oxford Modern em conformidade com WCAG 2.2 AA.

---

## 9. Plano de Implementação Incremental

| Tarefa | Escopo | Entregável Técnico |
| :--- | :--- | :--- |
| **TASK-ADV-01** | **Infraestrutura & Persistência Relacional** | Migration Flyway `V8`, entidades JPA `AdventureStory`, `StudentAdventureSession`, `AdventureVocabularyEncounter` e repositories. |
| **TASK-ADV-02** | **Engine Narrativa & Avaliador de Entrada Livre** | Serviços `EnglishAdventureService`, `AdventureNarrativeEngine` e `AdventureDialogueEvaluator` com processamento de texto livre, fala e intenções. |
| **TASK-ADV-03** | **Roteiro Canônico: The Missing Witness** | Modelagem de todos os nós, pistas, diálogos e bifurcações da história piloto de investigação criminal. |
| **TASK-ADV-04** | **Roteiros Canônicos: Survival & Alpine Travel** | Modelagem completa de *Stranded on the North Sea Coast* e *The Alpine Midnight Connection*. |
| **TASK-ADV-05** | **Frontend: Adventure Hub & Cinematic Player** | Interface rica com ambientação visual, balões de fala, suporte a microfone, áudio TTS por personagem e seletor de aventuras. |
| **TASK-ADV-06** | **Frontend: Case Notebook Integrado** | Gaveta lateral retrátil com abas de *Clues*, *Characters*, *Objectives*, *Journal* e *Vocabulary* sincronizado com o FSRS v4. |
| **TASK-ADV-07** | **Testes E2E, Homologação e Build Final** | Execução de bateria de testes no backend, build do Vite e validação de sessão retomada. |

---

*Documento formalizado e pronto para apreciação.*
