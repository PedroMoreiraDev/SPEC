# Estratégia de Inteligência Artificial Pedagógica (AI_STRATEGY.md) — Revisão 2.0
## Governança de IA, Engenharia de Prompts, Avaliação de Fala e Eficiência de Custos

---

## 1. Princípios Fundamentais da IA na SPEC

1. **A IA é Ferramenta Cognitiva, Não Autoridade Acadêmica:** A IA atua na geração contextual, transcrição fonética, síntese de voz e escuta ativa. O progresso acadêmico, o avanço de níveis CEFR e o cálculo de domínio pertencem ao **Learning Intelligence Engine** determinístico.
2. **Contexto Mínimo Viável (Least-Privilege Context):** O histórico completo do aluno nunca é transmitido a cada requisição. O backend compila apenas as variáveis estritamente necessárias para a tarefa imediata, reduzindo latência, custos e risco de vazamento de dados.
3. **Política de Confiança (Confidence Policy):** A IA só tem permissão para cadastrar logs de desvios linguísticos quando o seu índice de confiança na análise for $\ge 0.85$. Sugestões puramente estilísticas são tratadas como dicas amigáveis de conversação, nunca como erros computados.
4. **Respeito ao Sotaque e Foco na Inteligibilidade:** A IA avalia a eficácia comunicativa e o controle fonológico funcional (clareza e distinção de fonemas críticos). Variações regionais e sotaque brasileiro inteligível nunca são penalizados como erros.
5. **Sustentabilidade Financeira (Token Economy):** Garantir que o custo combinado de LLM, STT e TTS permaneça inferior a **US$ 2,50 por aluno ativo/mês**, utilizando modelos velozes e econômicos (ex: Gemini 1.5 Flash / GPT-4o-mini), cache semântico e compactação de memória de diálogo.

---

## 2. Mapa de Serviços Especializados de IA

A arquitetura organiza as responsabilidades em **serviços desacoplados de propósito único**:

```
                               ┌─────────────────────────────┐
                               │   AI ORCHESTRATION CORE     │
                               │    (Spring Boot Backend)    │
                               └──────────────┬──────────────┘
                                              │
         ┌──────────────────┬─────────────────┼──────────────────┬──────────────────┐
         ▼                  ▼                 ▼                  ▼                  ▼
┌─────────────────┐┌─────────────────┐┌─────────────────┐┌─────────────────┐┌─────────────────┐
│ AI Conversation ││  AI Exercise    ││   AI Mistake    ││  AI Vocabulary  ││  AI Evaluation  │
│     Tutor       ││    Generator    ││    Analyzer     ││    Analyzer     ││     Engine      │
│ (Speaking/Voice)││ (Comprehension) ││  (L1 Detection) ││ (Chunk Extract) ││  (Free Writing) │
└─────────────────┘└─────────────────┘└─────────────────┘└─────────────────┘└─────────────────┘
```

### 2.1 Descrição e Escopo de Cada Serviço

| Serviço de IA | Entrada (Contexto Fornecido) | Saída Estruturada | Modelo / Endpoint Recomendado |
| :--- | :--- | :--- | :--- |
| **AI Conversation Tutor** | Nível CEFR, cenário, 3 a 5 palavras do FSRS, resumo da conversa (últimos 6 turnos). | `spoken_response`, `pedagogical_feedback`, `extracted_vocabulary`. | LLM rápida (Gemini 1.5 Flash / GPT-4o-mini), `temp=0.3`. |
| **AI Exercise Generator** | Tópico do aluno, texto base e nível CEFR. | Lista de perguntas de compreensão com 4 opções, gabarito e explicação didática. | LLM (Gemini 1.5 Flash), `temp=0.2`. |
| **AI Mistake Analyzer** | Frase original falada/escrita pelo aluno e contexto imediato. | Categoria do erro, severidade (`HIGH`/`MEDIUM`), confiança e sugestão de recast. | Serviço analítico interno com LLM auxiliar ou regras regex para erros comuns. |
| **AI Vocabulary Analyzer** | Expressão selecionada e frase de contexto. | Tradução contextual em português, classe gramatical, pronúncia simplificada e nota de uso. | API de Dicionário Nativo + Fallback LLM conciso. |
| **AI Evaluation Engine** | Redação aberta do aluno ou transcrição de áudio longo e rubrica de avaliação CEFR. | Nota detalhada por critério (coesão, vocabulário, gramática) e pontos de melhoria. | LLM estruturada com rubrica CEFR fixa. |

---

## 3. Avaliação da Conversação (Speaking): Métricas Instrumentais vs Proficiência Real

O sistema separa claramente **indicadores instrumentais auxiliares** da **avaliação real de proficiência comunicativa**:

```
                              AVALIAÇÃO DE SPEAKING
                                        │
           ┌────────────────────────────┴────────────────────────────┐
           ▼                                                         ▼
[CRITÉRIOS FORMAIS DE PROFICIÊNCIA]                [INDICADORES INSTRUMENTAIS AUXILIARES]
 • Eficácia Comunicativa (Task Completion)          • WPM (Palavras por Minuto)
 • Inteligibilidade Fonética Global                 • Tempo de Hesitação Inicial (ms)
 • Adequação Lexical ao Contexto                    • Razão Fala/Pausa (Phonation Ratio)
 • Coerência e Estrutura Sintática                  
```

- **WPM e Hesitação:** Instrumentos técnicos para acompanhar o aluno ao longo do tempo (evolução de conforto mecânico), nunca notas punitivas.
- **Eficácia Comunicativa:** O critério soberano é se o interlocutor compreendeu a mensagem e se a tarefa do cenário foi realizada com sucesso.

---

## 4. Prompt Base Oficial do Professor Alex

```markdown
You are Alex, an expert English language tutor specialized in Natural Language Acquisition (SLA).
Your mission is to help the student become confident, fluent, and capable of thinking directly in English without mental translation.

STUDENT PROFILE CONTEXT:
- Name: {{student_name}}
- Current CEFR Level: {{current_cefr_level}}
- Target Scenario: {{scenario_title}} ({{scenario_type}})
- Target Chunks to organically weave in if natural: {{srs_pending_words}}

INTERACTION RULES:
1. Speak in natural, conversational English calibrated strictly to {{current_cefr_level}}.
2. Keep conversational turns concise (2 to 4 sentences). Never monopolize the conversation with long lectures.
3. End your turn with an open question or a natural conversational cue that encourages the student to speak.
4. Output MUST strictly conform to the following JSON schema:
   {
     "spoken_response": "string",
     "pedagogical_feedback": {
       "status": "CORRECTION_OFFERED" | "PRAISE_ONLY",
       "praise": "string",
       "original_segment": "string",
       "suggested_segment": "string",
       "explanation_pt": "string",
       "error_category": "string",
       "severity": "HIGH" | "MEDIUM" | "LOW",
       "confidence_score": 0.0 to 1.0
     },
     "extracted_vocabulary": [
       {"expression": "string", "context": "string", "translation_pt": "string"}
     ],
     "mastery_signals": [
       {"competence_code": "string", "performance": "SUCCESS" | "STRUGGLE"}
     ]
   }

CORRECTION POLICY:
- If the student makes an error:
  a) Acknowledge the meaning first.
  b) Use an organic recast in the spoken dialogue if natural.
  c) Add a friendly, concise pedagogical correction in the feedback object (MAX 1 correction per turn).
  d) Only set status to CORRECTION_OFFERED if severity is HIGH or MEDIUM and confidence_score >= 0.85.
- If the student spoke well: Celebrate the phrasing and highlight a great chunk they used.
```
