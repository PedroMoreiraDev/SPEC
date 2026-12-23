# Product Requirements Document (PRD) — Plataforma Inteligente de Aprendizagem de Inglês

> **Nota de Evolução:** Para a visão estratégica completa e os requisitos consolidados com o *Learning Intelligence Engine*, consulte os documentos canônicos [PRODUCT_STRATEGY.md](file:///c:/Users/Pedro/OneDrive/Área%20de%20Trabalho/SPEC/PRODUCT_STRATEGY.md) e [PRODUCT_REQUIREMENTS.md](file:///c:/Users/Pedro/OneDrive/Área%20de%20Trabalho/SPEC/PRODUCT_REQUIREMENTS.md).

---

## 1. Visão Executiva do Produto
A **Plataforma Inteligente de Aprendizagem de Inglês** é um ecossistema SaaS web desenhado para adultos e profissionais que buscam fluência e competência comunicativa autêntica em inglês. Ao unir a ciência da aquisição natural de segunda língua (SLA) a um motor de Inteligência Artificial pedagógico, a plataforma atua simultaneamente como curso estruturado, tutor particular 24/7 com voz e cérebro adaptativo.

A premissa central é: **o aluno não estuda regras para depois tentar falar; ele vivencia o idioma de forma compreensível e produz ativamente desde o primeiro dia.**

---

## 2. Objetivos e Métricas de Sucesso (KPIs)

### Métricas de Aprendizagem e Retenção
- **Taxa de Retenção D30:** > 40% (superior à média do setor de EdTech de ~15%).
- **Taxa de Conclusão da Meta Diária (Consistency Rate):** > 75% dos alunos ativos completando sua meta diária de 15, 30 ou 45 min pelo menos 4 dias por semana.
- **Índice de Retenção de Vocabulário no FSRS:** > 85% de retenção medida nas revisões espaçadas a cada 30 dias.
- **Avanço Mensurável de Nível:** Alunos avançando pelo menos 1 subnível CEFR a cada 60–90 horas de estudo ativo comprovado.

### Métricas de Negócio e SaaS
- **Conversão de Teste Gratuito / Freemium para Assinante:** > 4.5%.
- **Margem Bruta por Aluno:** > 75% (custos combinados de tokens LLM + TTS + STT abaixo de US$ 3,00 por aluno ativo/mês).

---

## 3. Público-Alvo e Personas

### Persona Primária: O Profissional em Transição / Carreira Global (Ex: Carlos, 31 anos)
- **Perfil:** Analista ou engenheiro de software, já estudou gramática em escolas tradicionais, lê razoavelmente, mas "trava" ao falar em reuniões ou entrevistas em inglês.
- **Dor Central:** Medo de errar, falta de oportunidade para praticar speaking sem julgamentos, pouco tempo contínuo disponível.
- **Necessidade:** Sessões de 15 a 30 minutos por dia com foco em speaking profissional, simulações de reuniões e correções em tempo real.

### Persona Secundária: O Iniciante Ambicioso (Ex: Mariana, 26 anos)
- **Perfil:** Nível A1/A2, quer aprender inglês para viajar e ter autonomia. Acha o Duolingo superficial e aulas particulares caras demais.
- **Dor Central:** Dificuldade em entender o inglês falado em velocidade normal (Listening) e vocabulário limitado.
- **Necessidade:** Histórias simples com áudio nativo, explicação bilíngue acolhedora nos momentos certos e repetição espaçada de frases reais.

---

## 4. Requisitos Funcionais do Produto

### RF-01: Autenticação e Gestão de Contas
- Cadastro por e-mail e senha com validação de força.
- Login com JWT (Access Token curto + Refresh Token em Cookie HttpOnly).
- Recuperação de senha com token expirável por e-mail.
- Configuração de perfil: meta diária de tempo (15, 30, 45 ou 60 minutos), interesses e sotaque de preferência.

### RF-02: Diagnóstico Inicial e Nivelamento Adaptativo
- Avaliação multi-habilidade cobrindo:
  1. *Listening Comprehension* (áudio curto sem transcrição inicial).
  2. *Reading & Inference* (pequeno texto contextualizado).
  3. *Language in Use* (reconstrução de sentenças e uso correto de tempos verbais).
  4. *Speaking Check* (gravação curta de apresentação pessoal).
- Atribuição automática do nível CEFR de entrada (A1, A2, B1, B2) e geração da trilha recomendada.

### RF-03: Dashboard Adaptativo do Aluno
- Exibição em tempo real do progresso da meta diária (minutos cumpridos hoje).
- Sequência de dias consistentes (*streak* baseado em hábitos saudáveis).
- Card de "Próximo Passo Recomendado" acionável com 1 clique.
- Acesso rápido à revisão diária de vocabulário e à sala do Professor IA.

### RF-04: Módulos e Lições Estruturadas
- Trilha curricular organizada em Unidades temáticas alinhadas ao CEFR.
- Ciclo pedagógico em 6 etapas por lição:
  1. *Contexto*: Cenário do mundo real.
  2. *Input*: Áudio nativo gravado e texto interativo.
  3. *Compreensão*: Validação de entendimento da mensagem.
  4. *Vocabulário*: Identificação e salvamento de *chunks* lexicais.
  5. *Prática Guiada*: Exercícios ativos de recomposição de fala/texto.
  6. *Produção*: Resposta oral ou escrita aberta avaliada pelo motor pedagógico.

### RF-05: Motor de Repetição Espaçada (FSRS Vocabulário)
- Possibilidade de salvar qualquer expressão durante lições ou conversas com o tutor.
- Agendamento matemático de revisões baseado no algoritmo FSRS (estabilidade e dificuldade por card).
- Sessão de revisão interativa com áudio nativo pronunciado e contexto de uso.

### RF-06: Professor Particular IA (Speaking & Conversação)
- Modos de conversa:
  1. *Simulação Situacional* (restaurante, entrevista, hotel, reunião).
  2. *Prática da Lição* (conversa aplicando o tema estudado no dia).
  3. *Conversação Livre*.
- Entrada por voz (gravação de microfone e transcrição via STT).
- Resposta falada gerada por síntese de voz (TTS) de alta naturalidade.
- Feedback pedagógico não intrusivo em card lateral (recasting sutil e foco em apenas 1 erro crítico por vez).

### RF-07: Relatórios de Domínio e Competência Real
- Mapa de calor de competências por habilidade (Listening, Reading, Speaking, Grammar, Vocabulary).
- Lista de erros recorrentes identificados e superados ao longo do tempo.
- Prova de marco de subnível (*Milestone Assessment*) para avanço de nível CEFR.

---

## 5. Requisitos Não Funcionais

- **RNF-01 (Latência de Conversação):** O tempo total de resposta no modo voz (desde o término da fala do aluno até o início do áudio da IA) não deve ultrapassar 1.8 segundos em conexões de banda larga estáveis.
- **RNF-02 (Disponibilidade e Resiliência):** SLA de 99.5% de disponibilidade com *fallbacks* automáticos em caso de indisponibilidade transitória de provedores de LLM.
- **RNF-03 (Segurança e Privacidade):** Nenhuma gravação de áudio do usuário deve ser utilizada para treinamento de modelos públicos sem consentimento explícito (conformidade com LGPD/GDPR). Criptografia em repouso e trânsito (TLS 1.3).
- **RNF-04 (Compatibilidade de Dispositivos):** Design 100% responsivo para navegadores desktop e mobile modernos (Chrome, Safari, Firefox, Edge).

