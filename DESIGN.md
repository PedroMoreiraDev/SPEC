---
version: "2.0.0"
name: "SPEC — Noir Cinematográfico (A24 Dark-First) & Editorial Atelier"
description: "Identidade visual cinematográfica de prestígio para a plataforma SPEC. Dark-First em obsidiana-esmeralda (#070E0B), superfícies jade translúcidas (#0E1A15), destaque em latão escovado/âmbar (#E5A93C), grão sutil de filme 35mm, tipografia editorial Playfair Display + Plus Jakarta Sans + JetBrains Mono, e física cinética Awwwards (Motion 9/10) com acessibilidade WCAG 2.2 AA."
colors:
  # Dark-First Primary Palette (Noir Cinematográfico)
  dark-background: "#070E0B"
  dark-surface: "#0E1A15"
  dark-surface-elevated: "#13221C"
  dark-surface-muted: "#182A23"
  dark-surface-border: "#20372E"
  dark-surface-hover: "#1A2F27"

  dark-text-primary: "#F4F5F0"
  dark-text-secondary: "#9FB0A8"
  dark-text-muted: "#64786F"
  dark-text-inverted: "#070E0B"

  dark-primary: "#2D7A5E"
  dark-primary-hover: "#379472"
  dark-primary-light: "#142D23"
  dark-primary-dark: "#49B58C"

  dark-accent: "#E5A93C"
  dark-accent-hover: "#F0BA54"
  dark-accent-light: "#2B200B"

  # Light Theme Optional (Editorial Atelier Paper)
  background: "#F6F3EC"
  surface: "#FFFFFF"
  surface-muted: "#ECE7DC"
  surface-border: "#DFD9CC"
  surface-hover: "#F1ECE2"

  text-primary: "#14251E"
  text-secondary: "#4D5F57"
  text-muted: "#778880"
  text-inverted: "#FFFFFF"

  primary: "#1C4F3C"
  primary-hover: "#153D2E"
  primary-light: "#E4EFE9"
  primary-dark: "#102E23"

  accent: "#C98A1F"
  accent-light: "#FDF2D8"

  # Pedagogical Semantic Colors (Zero Purple/Indigo)
  success: "#2D8A68"
  success-light: "#122C22"
  warning: "#E5A93C"
  warning-light: "#2B200B"
  error: "#E05252"
  error-light: "#2F1515"
  info: "#3A7CA5"
  info-light: "#122430"

  # SRS Rating Colors (FSRS Evaluation Buttons)
  srs-again: "#E05252"
  srs-hard: "#E5A93C"
  srs-good: "#2D8A68"
  srs-easy: "#3A7CA5"

typography:
  font-family-serif: "'Playfair Display', Georgia, serif"
  font-family-sans: "'Plus Jakarta Sans', -apple-system, BlinkMacSystemFont, sans-serif"
  font-family-mono: "'JetBrains Mono', monospace"
  
  heading-xl:
    fontFamily: "{typography.font-family-sans}"
    fontSize: "32px"
    fontWeight: 700
    lineHeight: 1.2
    letterSpacing: "-0.025em"
  heading-lg:
    fontFamily: "{typography.font-family-sans}"
    fontSize: "24px"
    fontWeight: 600
    lineHeight: 1.3
    letterSpacing: "-0.02em"
  heading-md:
    fontFamily: "{typography.font-family-sans}"
    fontSize: "20px"
    fontWeight: 600
    lineHeight: 1.4
    letterSpacing: "-0.015em"
  body-md:
    fontFamily: "{typography.font-family-sans}"
    fontSize: "16px"
    fontWeight: 400
    lineHeight: 1.6
    letterSpacing: "0em"
  body-sm:
    fontFamily: "{typography.font-family-sans}"
    fontSize: "14px"
    fontWeight: 400
    lineHeight: 1.5
    letterSpacing: "0em"
  caption:
    fontFamily: "{typography.font-family-sans}"
    fontSize: "12px"
    fontWeight: 500
    lineHeight: 1.4
    letterSpacing: "0.01em"

spacing:
  xs: "4px"
  sm: "8px"
  md: "16px"
  lg: "24px"
  xl: "32px"
  xxl: "48px"

rounded:
  sm: "4px"
  md: "8px"
  lg: "12px"
  xl: "16px"
  full: "9999px"

components:
  card:
    backgroundColor: "{colors.surface}"
    rounded: "{rounded.lg}"
    padding: "{spacing.lg}"
    borderColor: "{colors.surface-border}"
  button-primary:
    backgroundColor: "{colors.primary}"
    textColor: "{colors.surface}"
    rounded: "{rounded.md}"
    padding: "10px 18px"
  button-mic-idle:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.primary}"
    borderColor: "{colors.primary}"
    rounded: "{rounded.full}"
    size: "64px"
  button-mic-recording:
    backgroundColor: "{colors.error}"
    textColor: "{colors.text-inverted}"
    rounded: "{rounded.full}"
    size: "64px"
  chat-bubble-tutor:
    backgroundColor: "{colors.surface-muted}"
    textColor: "{colors.text-primary}"
    rounded: "{rounded.lg}"
    padding: "14px 18px"
  chat-bubble-student:
    backgroundColor: "{colors.primary-light}"
    textColor: "{colors.text-primary}"
    borderColor: "{colors.primary-accent}"
    rounded: "{rounded.lg}"
    padding: "14px 18px"
  feedback-card:
    backgroundColor: "{colors.surface}"
    borderColor: "{colors.warning}"
    rounded: "{rounded.md}"
    padding: "12px 16px"
  interactive-word:
    textColor: "{colors.primary-dark}"
    hoverBackground: "{colors.surface-muted}"
    rounded: "{rounded.sm}"
    padding: "2px 4px"
  flashcard:
    backgroundColor: "{colors.surface}"
    rounded: "{rounded.xl}"
    padding: "{spacing.xl}"
    borderColor: "{colors.surface-border}"
    minHeight: "260px"
---

# Diretrizes de Design da Interface (DESIGN.md)

## Overview
A plataforma adota um estilo visual limpo, moderno e sóbrio, inspirado nos melhores produtos SaaS de alta produtividade (Linear, Notion, Stripe). O objetivo é criar um ambiente de imersão que transmita inteligência, calma e rigor pedagógico, eliminando distrações visuais, ilustrações infantis ou esquemas de cores cansativos.

A interface opera em dois modos:
1. **Dashboard & Gestão:** Visão ampla em grid com cartões de progresso, rotina diária e métricas de domínio.
2. **Zen Learning Mode (Foco Total):** Modo imersivo ativado durante lições, escuta de áudio e conversação com a IA, onde barras laterais colapsam e a área de estudo se concentra em uma única coluna ergonômica de 768px (`max-w-3xl`).

---

## Colors

### 1. Identidade & Paleta Dupla (Oxford Modern & Scholar Noir)
A identidade do **SPEC** baseia-se em um ateliê de alta cultura e aprendizagem: serena, estruturada e intelectual, inspirada em edições nobres e bibliotecas acadêmicas contemporâneas (Oxford, Cambridge, Notion).

#### A. Modo Claro (Oxford Modern Editorial)
- **Canvas / Background (`#F7F6F2`):** Papel nobre leitoso/linho com textura visual descansada, eliminando o ofuscamento dos monitores.
- **Superfície / Cards (`#FFFFFF`):** Contêineres elevados e nítidos delimitados por divisores discretos `#E6E4DD`.
- **Tipografia Principal (`#1B3029`):** Verde pinheiro britânico quase preto. Taxa de contraste de **13:1** (WCAG AAA).
- **Tipografia Secundária (`#566760`):** Sálvia médio-escuro para metadados, legendas e textos auxiliares.
- **Ação Primária / CTA (`#245A46`):** Racing Green tradicional para botões principais, links ativos e navegação de lições.
- **Streak & Destaques (`#D97706`):** Âmbar acadêmico clássico para metas diárias e chamas de frequência.

#### B. Modo Escuro (Oxford Scholar Noir)
- **Canvas Noturno (`#0E1714`):** Preto cipreste profundo orgânico. Zero ofuscamento e preto perfeito para conforto prolongado.
- **Superfície / Cards (`#162420`):** Painéis noturnos com profundidade e bordas sutis `#273E36`.
- **Tipografia Principal (`#F3F4F1`):** Branco pergaminho suave com contraste de **14.5:1** (WCAG AAA).
- **Tipografia Secundária (`#9BA8A2`):** Prata sálvia suave para legendas e suporte.
- **Ação Primária / CTA (`#2D7359`):** Verde esmeralda luminoso com alto contraste sobre superfícies escuras.
- **Streak & Destaques (`#F59E0B`):** Âmbar luminoso para sinalizadores de atividade.

### 2. Semântica Pedagógica
- **Forest Green (`#267258`):** Conquistas, palavras dominadas e conclusões de aula.
- **Warm Amber (`#D97706`):** Atenção construtiva, dicas do tutor e itens com revisão espaçada pendente.
- **Coral Red (`#DC2626`):** Reservado estritamente para estado de gravação ativa (rec) e alertas de sistema. **Nunca usado para tachar erros do aluno.**
- **Slate Navy (`#2B5773`):** Notas gramaticais e informações complementares.

---

## Typography

- **Família Tipográfica:** `Inter` (UI e corpo) e `JetBrains Mono` (apenas para métricas temporais ou códigos fonéticos IPA).
- **Escala Hierárquica:**
  - `heading-xl` (32px, bold, -0.025em): Títulos de seções principais do Dashboard.
  - `heading-lg` (24px, semibold, -0.02em): Título da lição em andamento.
  - `heading-md` (20px, semibold, -0.015em): Cabeçalhos de cards e tópicos didáticos.
  - `body-md` (16px, regular, 1.6 de entrelinha): Textos de leitura, histórias e balões de diálogo.
  - `body-sm` (14px, regular, 1.5 de entrelinha): Explicações de vocabulário e legendas.
  - `caption` (12px, medium): Tags de nível CEFR (ex: `A2.1`) e metadados.

---

## Layout

### 1. Grid Responsivo e Áreas Seguras
- **Desktop (>= 1024px):** Layout de 12 colunas, largura máxima de 1280px (`max-w-7xl`), espaçamento horizontal de 32px.
- **Tablet (768px a 1023px):** Navegação recolhida em menu lateral compacto ou topo deslizante.
- **Mobile (< 768px):** Coluna única fluida com margens de 16px e área segura na base (`env(safe-area-inset-bottom)`) para garantir que botões de microfone não colidam com a barra de navegação do sistema operacional.

### 2. Zen Mode (Modo Lição)
Durante a execução de um exercício ou conversa com a IA:
- Barra de navegação global é ocultada, deixando apenas um indicador de progresso no topo e o botão discreto "Salvar e Sair".
- O conteúdo é restrito à largura máxima de 768px (`max-w-3xl`) centralizado, eliminando movimentos oculares laterais cansativos.

---

## Elevation & Depth

Sombras sutis e multicamadas (*Ambient Occlusion* leve):
- **Level 1 (Cards estáticos):** `0 1px 3px 0 rgba(15, 23, 42, 0.05), 0 1px 2px -1px rgba(15, 23, 42, 0.05)`.
- **Level 2 (Cards interativos em hover / Balões):** `0 4px 6px -1px rgba(15, 23, 42, 0.07), 0 2px 4px -2px rgba(15, 23, 42, 0.05)`.
- **Level 3 (Modais / Popovers de Vocabulário):** `0 20px 25px -5px rgba(15, 23, 42, 0.1), 0 8px 10px -6px rgba(15, 23, 42, 0.05)`.

---

## Shapes

- Botões e inputs: `rounded-md` (8px).
- Cards e containers de conteúdo: `rounded-lg` (12px).
- Flashcards de vocabulário: `rounded-xl` (16px).
- Badges, botões de ação circular (microfone, play/pause): `rounded-full` (9999px).

---

## Components

### 1. Botão de Microfone (Speaking Control)
- **Dimensões:** 64x64px no desktop, 72x72px no mobile (alvo de toque generoso).
- **Estado Repouso:** Fundo branco, ícone de microfone em `#0369A1`, borda sutil de 2px.
- **Estado Gravando:** Fundo vermelho `#DC2626`, ícone de stop em branco, envolto por 2 anéis pulsantes translúcidos que reagem à amplitude sonora.
- **Estado Processando:** Desabilitado com spinner suave central de 24px.

### 2. Transcrição Interativa (Word Tapping)
- Palavras ou expressões clicáveis possuem um sublinhado pontilhado muito sutil (`border-b border-dashed border-slate-300`).
- Ao passar o cursor (ou tocar no mobile), ganha fundo suave (`#E0F2FE`) e cursor de ponteiro.
- Ao clicar, abre um **Popover de Vocabulário** exibindo:
  1. Pronúncia nativa em áudio (botão de reprodução rápida).
  2. Tradução funcional contextualizada.
  3. Botão com 1 clique: *"Adicionar ao Vocabulário (+SRS)"*.

### 3. Sala de Conversação com o Professor IA
- **Balão do Tutor:** Alinhado à esquerda, fundo cinza suave (`#F1F5F9`), avatar com foto realista e amigável de 36px.
- **Balão do Aluno:** Alinhado à direita, fundo azul suave (`#E0F2FE`), texto escuro legível.
- **Card Lateral de Feedback:**
  - Card colapsável que não empurra o chat.
  - Borda lateral esquerda em âmbar (`#D97706`).
  - Título: *"Dica do Professor Alex"*.
  - Exibe a sugestão em tom positivo (*"Você disse X... Experimente dizer Y para soar mais natural!"*).

### 4. Cartão de Vocabulário FSRS (Flashcard)
- Efeito de virada 3D suave (*Perspective 1000px, Transform rotateY 180deg*) com transição de 300ms.
- **Frente:** Expressão destacada (24px semibold), botão de ouvir áudio nativo, frase de contexto com a palavra em negrito.
- **Verso:** Tradução funcional em português, nota de uso e **4 botões ergonômicos de autoavaliação FSRS**:
  - `Errei` (Again - Vermelho)
  - `Difícil` (Hard - Laranja)
  - `Bom` (Good - Verde)
  - `Fácil` (Easy - Azul)

---

## Especificações de UX para as Experiências do Learning Intelligence Engine

### 1. Painel de Evolução Individual (My Progress)
- **Radar Multidimensional de Habilidades:** Gráfico sereno com as 4 competências desacopladas (Listening, Reading, Speaking, Writing) em verde bosque escuro e coordenadas em bege editorial.
- **Linha do Tempo de Fluência:** Histórico de subníveis CEFR comprovados com cards comemorativos discretos e sem confetes espalhafatosos.
- **Contador de Vocabulário FSRS Ativo:** Métricas divididas em *Novos*, *Em Revisão* e *Memória Consolidada (30+ dias)*.

### 2. Laboratório de Erros Fósseis (My Mistakes)
- **Visualização Empática:** Cards categorizados por tipo de erro (ex: *Transferência do Português*, *Preposições*, *Passado Irregular*).
- **Badge de Status:** *Ativo (Âmbar)* vs *Superado (Verde Bosque)* com contador de acertos recentes.
- **Botão Direto de Treino:** *"Treinar esta estrutura agora"* que inicia uma micro-prática guiada com a IA.

### 3. Sala de Conversação Avançada (Speaking Studio)
- **Controle de Velocidade Nativa:** Seletor de velocidade de fala do tutor (0.8x, 1.0x, 1.2x).
- **Indicador de Onda Sonora (Audio Visualizer):** Barra de ondas discretas com preenchimento em `#245A46` / `#2D7359` durante a reprodução da voz sintetizada.
- **Card Lateral de Recasting:** Explicação pedagógica contextualizada que não distrai da fala.

### 4. Desafios de Associação Direta (Think in English)
- **Sem Tradução Visual:** Telas baseadas em imagens, cenas situacionais e áudio nativo, com tempo de reação cronometrado para desestimular a tradução mental para o português.

---

## Do's and Don'ts

### ✅ O que FAZER (Do's)
- Manter o foco e a calma visual em todas as telas de lição.
- Fornecer feedback visual instantâneo (< 50ms) ao tocar no microfone ou no áudio.
- Garantir que qualquer áudio possa ser pausado e ouvido em velocidade 0.75x para alunos em fase inicial.
- Testar todos os fluxos com navegação exclusiva por teclado (`Tab`, `Shift+Tab`, `Space`, `Enter`).

### ❌ O que NÃO FAZER (Don'ts)
- **PROIBIÇÃO ABSOLUTA:** Jamais utilizar gradientes roxos/violetas genéricos típicos de templates amadores de IA.
- Jamais usar cores punitivas (telas vermelhas piscantes) quando o aluno cometer um erro de pronúncia ou sintaxe.
- Jamais quebrar o layout com barras de rolagem horizontais em telas mobile.
- Jamais esconder o botão de reproduzir áudio atrás de menus complexos.
