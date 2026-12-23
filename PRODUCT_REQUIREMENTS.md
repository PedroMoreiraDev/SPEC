# Especificação de Requisitos de Produto (PRODUCT_REQUIREMENTS.md)
## Plataforma SPEC — Requisitos Funcionais, Não Funcionais e Regras de Negócio

---

## 1. Visão Geral dos Requisitos

Este documento consolida e expande os requisitos operacionais da SPEC, incorporando as capacidades do **Learning Intelligence Engine (LIE)** e garantindo que todas as experiências de aprendizagem sejam rastreáveis e verificáveis.

---

## 2. Requisitos Funcionais (RF)

### 2.1 Módulo: Gestão de Identidade e Perfil de Aprendizagem
- **RF-001 (Autenticação Segura):** O sistema deve autenticar usuários via e-mail e senha com JWT assinado (Access Token de 15 minutos e Refresh Token em Cookie HttpOnly com rotação de 7 dias).
- **RF-002 (Perfil Multidimensional do Aluno):** O sistema deve manter registro detalhado de proficiência por habilidade (Reading, Listening, Speaking, Writing), meta diária em minutos (15, 30, 45 ou 60), histórico de streak e preferências de interesses temáticos.
- **RF-003 (Diagnóstico Inicial Multi-Habilidade):** Avaliação de entrada com 4 etapas:
  1. *Listening Comprehension* (áudio autêntico sem transcrição prévia).
  2. *Reading & Inference* (texto contextualizado com interpretação de sentido).
  3. *Language in Use* (reconstrução de sentenças e tempos verbais).
  4. *Speaking Check* (gravação de 30 a 60 segundos com transcrição e análise fonética).
- **RF-004 (Cálculo de Entrada CEFR):** Atribuição de subnível inicial calibrado (A1, A2, B1, B2) orientada por pontuação determinística nos testes de entrada.

### 2.2 Módulo: Learning Intelligence Engine (LIE)
- **RF-005 (Cálculo de Domínio por Competência):** O motor deve calcular o índice de domínio $M_c \in [0.0, 1.0]$ para cada nó curricular com base no histórico de tentativas e fator de decaimento temporal.
- **RF-006 (Detecção e Catálogo de Erros):** O sistema deve interceptar erros cometidos em exercícios ou conversas com o tutor, categorizá-los (gramática, L1 transfer, pronúncia) e sinalizar como *Erro Fóssil* se houver $\ge 3$ repetições em 7 dias.
- **RF-007 (Plano Diário Adaptativo):** O sistema deve gerar diariamente uma sequência priorizada de atividades baseada em:
  1. Vocabulário pendente de revisão no FSRS.
  2. Erros fósseis ativos a superar.
  3. Próxima lição da trilha curricular canônica.
  4. Prática de conversação com o Tutor IA.

### 2.3 Módulo: Currículo e Lições Estruturadas
- **RF-008 (Navegação Canônica da Trilha):** O aluno deve ter acesso ao catálogo de cursos e módulos organizados do nível A1 ao C2.
- **RF-009 (Player de Lição em 11 Etapas Didáticas):** O player deve suportar o fluxo completo de aprendizagem: Objetivos $\rightarrow$ Contexto $\rightarrow$ Input $\rightarrow$ Vocabulário $\rightarrow$ Listening $\rightarrow$ Compreensão $\rightarrow$ Prática Guiada $\rightarrow$ Recall Ativo $\rightarrow$ Produção $\rightarrow$ Avaliação $\rightarrow$ Registro de Aprendizagem.
- **RF-010 (Word Tapping & Salvamento Rápido):** Ao selecionar qualquer palavra ou expressão em lições ou artigos de imersão, o sistema deve apresentar a tradução contextual e permitir salvá-la no FSRS com 1 clique.

### 2.4 Módulo: Vocabulário Inteligente (FSRS)
- **RF-011 (Agendamento Matemático FSRS):** O sistema deve calcular intervalos de revisão e estados dos cartões (`NEW`, `LEARNING`, `REVIEW`, `RELEARNING`) a partir das 4 avaliações: *Again (1)*, *Hard (2)*, *Good (3)* e *Easy (4)*.
- **RF-012 (Sessão de Revisão de Vocabulário):** Interface de flashcard com áudio nativo pronunciado, frase de contexto e contagem regressiva de cards pendentes para o dia.

### 2.5 Módulo: Professor Particular IA (Speaking & Conversação)
- **RF-013 (Modos de Diálogo do Tutor):**
  1. *Simulação Situacional:* Papéis da vida real (entrevista, aeroporto, reunião de negócios).
  2. *Prática da Lição:* Conversa focada estritamente no vocabulário aprendido na lição do dia.
  3. *Conversação Livre:* Diálogo aberto orientado pelos interesses do aluno.
- **RF-014 (Comunicação por Voz em Tempo Real):** Gravação de áudio do microfone, transcrição em nuvem (STT Whisper) e reprodução de voz de alta naturalidade (TTS).
- **RF-015 (Feedback Pedagógico Não Intrusivo):** A IA deve responder em áudio mantendo o foco na conversa (com *recasting* orgânico sutil) e exibir a explicação do erro de forma visual e discreta em um card lateral (máximo 1 erro por turno).
- **RF-016 (Injeção de Vocabulário Alvo no Diálogo):** O prompt do tutor deve receber até 3 palavras pendentes de revisão do FSRS do aluno para utilizá-las naturalmente na fala nativa.

### 2.6 Módulo: Imersão Personalizada por Tópico (Explore)
- **RF-017 (Geração de Artigos por Interesse):** Geração de textos ricos adaptados ao nível CEFR sobre qualquer tema digitado pelo aluno (ex: games, carros, cinema, negócios).
- **RF-018 (Dicionário Léxico Dinâmico com Zero Bloqueio de Bot):** Lookup em tempo real de expressões selecionadas utilizando API de extensão de dicionário e fallback inteligente.
- **RF-019 (Exercícios de Compreensão do Artigo):** Geração automática de questões com validação de gabarito e feedback explicativo.

---

## 3. Requisitos Não Funcionais (RNF)

- **RNF-001 (Latência de Conversação de Voz):** O tempo total de resposta de voz (desde o término da fala do aluno até o início da reprodução do áudio da IA) não deve ultrapassar **1.8 segundos** em conexões de banda larga estáveis.
- **RNF-002 (Disponibilidade e Resiliência):** SLA mínimo de $99.5\%$ de disponibilidade da aplicação, com fallback gracioso automático caso o provedor externo de LLM ou áudio oscile.
- **RNF-003 (Segurança e Privacidade):** Nenhuma informação confidencial, credencial de IA ou gravação de voz deve transitar de forma insegura. Conformidade com a LGPD e GDPR (nenhum dado de voz de usuário utilizado para treinamento de modelos de terceiros).
- **RNF-004 (Design Responsivo e Sem Layout Shifts):** Interface 100% responsiva para desktop, tablets e smartphones (Chrome, Safari, Edge, Firefox), com CLS (*Cumulative Layout Shift*) $< 0.1$.
- **RNF-005 (Conformidade Visual com DESIGN.md):** Proibição estrita de templates genéricos e gradientes roxos. Aplicação integral dos temas Oxford Modern (Light) e Scholar Noir (Dark), com contraste mínimo WCAG 2.2 AA (4.5:1 para texto normal).

---

---

## 5. Cenários de Teste e Validação do Learning Intelligence Engine

Para assegurar a robustez do sistema antes e durante a implementação, definimos os seguintes cenários de aceitação:

### Cenário 1: Aluno com Leitura Avançada (B2) e Fala Básica (A2)
- **Entrada:** Aluno com pontuação $0.85$ no teste de Reading e $0.48$ no teste de Speaking.
- **Processamento do LIE:** `student_skill_profiles` registra `reading_cefr = 'B2'` e `speaking_cefr = 'A2'`.
- **Comportamento Esperado:** Textos de leitura recomendam artigos B2 sem simplificação. Diálogos com o Tutor IA utilizam frases curtas e vocabulário A2, com sentence-starters e suporte de scaffolding. O sistema **não** atribui uma média genérica "B1" que frustraria o aluno em ambos os lados.

### Cenário 2: Aluno que Esquece Vocabulário Após Período sem Estudar
- **Entrada:** Aluno com 40 cartões no FSRS que ficou 18 dias sem acessar a plataforma.
- **Processamento do LIE:** O algoritmo FSRS calcula que a probabilidade de recordação ($R$) caiu para $< 0.80$ em 28 cartões.
- **Comportamento Esperado:** O plano adaptativo diário agenda como primeira atividade uma sessão de revisão rápida de vocabulário de até 5 minutos (`Urgency_fsrs = 1.0`). Se o aluno marcar `AGAIN`, a estabilidade é recalculada com segurança e o cartão entra em `RELEARNING`.

### Cenário 3: Aluno que Repete um Erro em Diferentes Situações (Erro Fóssil)
- **Entrada:** Aluno omite o sujeito formal (*"Is very good today"*) em uma lição de gramática e repete o mesmo padrão duas vezes em uma conversa com o tutor ao longo de 5 dias (3 erros em 4 oportunidades $\rightarrow 75\%$ de taxa de erro).
- **Processamento do LIE:** O `MistakeIntelligenceService` eleva o desvio para `is_fossilized = true` na tabela `student_mistake_logs`.
- **Comportamento Esperado:** O plano diário do dia seguinte injeta uma micro-atividade de indução contrastiva (*"Noticing the dummy subject 'it'"*) e orienta o prompt do tutor a verificar essa estrutura na fala oral.

### Cenário 4: Aluno que Comete um Erro Isolado (Desvio Pontual de Desatenção)
- **Entrada:** Aluno com histórico de $90\%$ de acertos em Simple Past comete um deslize isolado (*"Yesterday I go"*) em uma conversa informal.
- **Processamento do LIE:** A taxa de erro histórica permanece em $< 10\%$. Não há reincidência nos últimos 7 dias.
- **Comportamento Esperado:** O tutor realiza um *recasting* orgânico sutil na fala. O erro é logado com `is_fossilized = false`. O sistema **não** altera o plano diário do aluno nem gera atividades corretivas desnecessárias.

### Cenário 5: Aluno que Reconhece Palavras na Leitura, mas Não Consegue Utilizá-las na Fala
- **Entrada:** Aluno avaliou como `GOOD` no FSRS os termos *"on the fence"* e *"touch base"*, mas durante 3 diálogos orais com o tutor onde esses termos eram ideais, o aluno usou palavras genéricas (*"undecided"*, *"talk"*).
- **Processamento do LIE:** Os termos são mantidos no estado `PASSIVE_RECOGNITION`. O status `ACTIVE_PRODUCTION` não é concedido.
- **Comportamento Esperado:** O prompt do tutor IA injeta uma pergunta aberta provocativa especificamente desenhada para incentivar o uso do chunk: *"Are you decided about the job offer, or are you still on the...?"*.

### Cenário 6: Aluno com Boa Conversação Oral (B2), mas Dificuldades de Escrita (A2/B1)
- **Entrada:** Aluno fluente verbalmente, mas que comete erros frequentes de pontuação, ortografia e conectivos em textos escritos.
- **Processamento do LIE:** `student_skill_profiles` mantém `speaking_cefr = 'B2'` e `writing_cefr = 'A2'`.
- **Comportamento Esperado:** As lições orais continuam desafiadoras e situacionais. As atividades de escrita oferecem suporte gradual (*scaffolding* de parágrafos, conectivos sugeridos e correção contextualizada de ortografia).

### Cenário 7: Aluno que Interrompe os Estudos por Vários Dias (Ausência de Prática vs Erro)
- **Entrada:** Aluno que dominava o nó `SIMPLE_PAST_IRREGULAR` ($D_c = 0.90$) passa 45 dias sem acessar a plataforma ($\Delta t = 45$).
- **Processamento do LIE:** A retenção calculada pelo modelo definitivo é $M_c(45) = 0.90 \cdot (0.40 + 0.60 \cdot e^{-0.45}) = 0.90 \cdot 0.7826 = \mathbf{0.704}$.
- **Comportamento Esperado:** A competência não é zerada nem rotulada como "não aprendida". Ela muda de status para `IN_PROGRESS` (precisa de reativação). Na primeira sessão de retorno, o plano diário insere uma breve questão de aquecimento de 2 minutos que restabelece $M_c \ge 0.85$.

### Cenário 8: Aluno que Evolui em uma Competência e Apresenta Regressão em Outra
- **Entrada:** Aluno pratica intensamente *Present Perfect* durante duas semanas (subindo para $M_c = 0.88$), mas deixa de praticar *Conditionals*, que sofre decaimento e novos erros no diálogo.
- **Processamento do LIE:** O motor atualiza independentemente os registros em `student_mastery_records`.
- **Comportamento Esperado:** O gerador de planos não comemora uma "evolução global falsa". Ele reconhece a vitória no Present Perfect e equilibra o plano recomendando um micro-treino focado em Conditionals para estancar a regressão.

### Cenário 9: Resposta Parcialmente Correta com Crédito Proporcional
- **Entrada:** Aluno escreve: *"She go to the store yesterday because she needed milk"* em uma atividade aberta de escrita ($C_k = 0.85$). O objetivo incluía Simple Past e conectivo de causa.
- **Processamento do LIE:** A avaliação atribui escore parcial $s_i = 0.60$ (a oração comunicou o motivo perfeitamente, mas falhou na flexão de *"went"*).
- **Comportamento Esperado:** A evidência em `student_skill_evidence` registra `score = 0.60` com Demanda Cognitiva $0.85$. O nó de causa (`CONJUNCTION_BECAUSE`) recebe evidência positiva, enquanto o nó `SIMPLE_PAST_IRREGULAR` recebe evidência com valor moderadamente negativo, sem penalizar o aluno como se tivesse errado $100\%$.

### Cenário 10: Falso Positivo da IA (Alucinação ou Rejeição de Variação Válida)
- **Entrada:** Aluno fala *"At the weekend I stayed home"*. O tutor virtual sinaliza incorretamente como erro de preposição sugerindo *"On the weekend"*.
- **Processamento do LIE:** O filtro de confiança determinístico do `MistakeIntelligenceService` consulta a base de equivalências UK/US e detecta que *"at the weekend"* é padrão britânico legítimo.
- **Comportamento Esperado:** O log em `student_mistake_occurrences` é marcado como `is_valid = false` com motivo `"VALID_REGIONAL_VARIATION_UK"`. O padrão de erros fósseis do aluno permanece intacto.

### Cenário 11: Erro de Transcrição de Microfone (STT Glitch)
- **Entrada:** Aluno pronuncia claramente *"I would like a cup of tea"*, mas um ruído ambiente faz o Whisper transcrever *"I wood like"*.
- **Processamento do LIE:** O tutor identifica o homófono. Caso o sistema crie um desvio temporário, a interface permite que o usuário toque em *"Minha fala foi transcrita errada"*.
- **Comportamento Esperado:** O endpoint `/api/v1/mistakes/{id}/invalidate` marca `is_valid = false` na ocorrência. O `SkillsMasteryService` reprocessa o nó e restaura a pontuação anterior imediatamente.

### Cenário 12: Reprocessamento de Evidências Históricas (Event Sourcing)
- **Entrada:** A equipe pedagógica refina o valor da Demanda Cognitiva ($C_k$) de uma atividade específica de 0.55 para 0.70.
- **Processamento do LIE:** O comando administrativo `recalculateStudentMastery(studentId)` lê todas as linhas de `student_skill_evidence` onde `is_valid = true` e recalcula `D_c` e `M_c(t)`.
- **Comportamento Esperado:** O estado de `student_mastery_records` é atualizado com exatidão matemática a partir dos dados brutos originais, sem divergência de histórico.

### Cenário 13: Mudança Futura na Fórmula de Domínio
- **Entrada:** Atualização do algoritmo de cálculo de proficiência (ex: migração para novo modelo bayesiano v2).
- **Processamento do LIE:** Como toda a base de evidências está armazenada em `student_skill_evidence` com os dados brutos de score, demanda e confiança, a nova fórmula é executada em lote sem perda de informação.
- **Comportamento Esperado:** Transição suave entre versões de software, com rastreabilidade do campo `evaluator_version`.

### Cenário 14: Concorrência entre Duas Sessões Simultâneas do Mesmo Estudante
- **Entrada:** Aluno realiza revisão de flashcards no celular enquanto mantém uma lição aberta no navegador desktop, submetendo eventos de aprendizagem simultâneos.
- **Processamento do LIE:** O campo `version BIGINT` em `student_mastery_records` utiliza `@Version` (Optimistic Locking do JPA).
- **Comportamento Esperado:** O Hibernate detecta o conflito na segunda transação e o Spring `@Retryable` reexecuta a projeção da evidência em menos de 50ms, garantindo consistência ACID sem corrupção de dados.

### Cenário 15: Exclusão ou Correção Manual de Evidência Incorreta
- **Entrada:** Um exercício de lição foi publicado com gabarito trocado e 50 alunos receberam nota zero indevidamente.
- **Processamento do LIE:** Um script corretivo marca `is_valid = false` em lote para as evidências daquele `source_reference_id` com o motivo `"DEFECTIVE_QUESTION_KEY"`.
- **Comportamento Esperado:** O recálculo automático restaura o domínio dos 50 alunos como se a questão defeituosa nunca tivesse sido computada negativamente.
