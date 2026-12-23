# Regras e Instruções para Agentes — Plataforma SPEC
## Governança Técnica, Pedagógica e Operacional

> Este documento define a conduta obrigatória para qualquer agente de IA, desenvolvedor ou automação atuando no repositório da plataforma SPEC.

---

## 1. Princípios Inegociáveis

1. **Sem Implementações Fictícias / Mocks Vazios:** Nenhum endpoint, botão ou componente deve ser deixado como simulação visual ou "stub" que não funciona. Toda funcionalidade apresentada na UI deve persistir e recuperar dados reais.
2. **Sem Atalhos Arquiteturais:** O backend é um **Monólito Modular** estruturado em Java 21 com Spring Boot 3 e separação estrita de domínio (DDD). Nenhuma regra de negócio deve vazar para a camada de visualização ou ser acoplada prematuramente.
3. **Soberania do Learning Intelligence Engine (LIE):** A IA atua na geração contextual, transcrição fonética, síntese de voz e escuta ativa. O progresso acadêmico, o avanço de níveis CEFR e o cálculo de domínio pertencem ao **Learning Intelligence Engine determinístico** baseado em evidências observáveis. A IA nunca altera níveis arbitrariamente.
4. **Sem Degradação Pedagógica:** Qualquer geração de exercício, diálogo ou feedback deve passar por critérios de controle de qualidade, regras de *Noticing*, *Recasting* orgânico e calibração estrita por nível CEFR ($i+1$).
5. **Sem Vazamento de Segredos:** Chaves de API de LLM, STT e TTS nunca devem ser expostas no frontend nem transitadas para o cliente web. Devem ser consumidas exclusivamente no backend via variáveis de ambiente seguras.
6. **Idioma dos Agentes e Documentação:** Toda a documentação e respostas no chat devem ser rigorosamente em **Português do Brasil**. Código, nomes de variáveis, classes e comentários técnicos devem ser em **Inglês**.
7. **Design Sem Clichês (Oxford Modern / Scholar Noir):** Proibido o uso de templates genéricos com gradientes roxos/violetas. Seguir rigorosamente o arquivo `DESIGN.md`, preservando foco cognitivo, tipografia editorial e acessibilidade WCAG 2.2 AA.

---

## 2. Divisão de Papéis e Documentos Canônicos de Referência

| Agente / Persona | Responsabilidade Principal | Documento Canônico de Referência |
| :--- | :--- | :--- |
| **Product Manager (CPO)** | Visão de produto, KPIs de aprendizagem e retenção, priorização de roadmap | `PRODUCT_STRATEGY.md`, `PRODUCT_REQUIREMENTS.md` |
| **Applied Linguist (LXD)** | Metodologia pedagógica (SLA), matriz curricular CEFR, gestão do erro e FSRS | `PEDAGOGICAL_FRAMEWORK.md`, `CURRICULUM.md` |
| **Learning Intelligence Architect** | Regras determinísticas do LIE, cálculo de decaimento ($M_c$), erros fósseis e planos adaptativos | `LEARNING_INTELLIGENCE_ENGINE.md` |
| **AI Engineer** | Orquestração do Professor IA, controle de latência (< 1.8s), prompts estruturados e economia de tokens | `AI_STRATEGY.md` |
| **Software Architect** | Padrões de engenharia, arquitetura de monólito modular, contratos de API e resiliência | `ARCHITECTURE.md` |
| **Database Architect** | Modelagem relacional PostgreSQL 16, scripts Flyway, índices e integridade referencial | `DATA_MODEL.md` |
| **UX/UI & Product Designer** | Design tokens, psicologia cognitiva, fluxos de áudio e acessibilidade WCAG 2.2 | `DESIGN.md` |
| **Backend Engineer** | Lógica de negócios no Spring Boot 3, migrations Flyway, testes unitários e de integração | `ARCHITECTURE.md`, `DATA_MODEL.md` |
| **Frontend Engineer** | Implementação de UI acessível em React 19 + TypeScript + Tailwind v4, Web Audio e Zustand | `DESIGN.md`, `PRODUCT_REQUIREMENTS.md` |
| **QA Engineer** | Testes automatizados, verificação de regressão e validação E2E | `TASKS.md` |

---

## 3. Protocolo de Verificação Antes de Finalizar Tarefas

Antes de marcar qualquer tarefa como concluída em `TASKS.md`:
1. Executar testes unitários e de integração aplicáveis (`mvn test` e `npm test` quando configurado).
2. Verificar que não há erros de tipagem no TypeScript (`npx tsc --noEmit` no diretório `frontend`).
3. Validar se novos termos ou entidades de banco foram devidamente versionados via Flyway em `backend/src/main/resources/db/migration`.
4. Garantir que a compilação do jar (`mvn compile jar:jar`) execute com zero erros.
5. Atualizar o status correspondente em `TASKS.md`.
