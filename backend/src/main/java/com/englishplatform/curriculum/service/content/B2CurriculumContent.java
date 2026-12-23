package com.englishplatform.curriculum.service.content;

import com.englishplatform.curriculum.domain.Lesson;
import com.englishplatform.curriculum.domain.LessonStep;
import com.englishplatform.curriculum.domain.StepType;
import com.englishplatform.curriculum.service.content.CurriculumStepBuilder.CourseSeed;
import com.englishplatform.curriculum.service.content.CurriculumStepBuilder.LessonSeed;
import com.englishplatform.curriculum.service.content.CurriculumStepBuilder.ModuleSeed;
import com.englishplatform.student.domain.CefrLevel;

import java.util.List;

import static com.englishplatform.curriculum.service.content.CurriculumStepBuilder.mapOf;
import static com.englishplatform.curriculum.service.content.CurriculumStepBuilder.step;

/**
 * Complete CEFR B2 course seed: 5 professional & executive mastery lessons with 8 pedagogical cycles each.
 * Preserves the original 2 B2 lessons and adds 3 universal leadership, data storytelling, and cross-cultural lessons.
 */
public final class B2CurriculumContent {

    private B2CurriculumContent() {
    }

    public static CourseSeed buildCourse() {
        return new CourseSeed(
                CefrLevel.B2,
                "Professional & Academic English for Global Careers",
                "Comunicação executiva e acadêmica de alto impacto: reuniões ágeis, feedback construtivo sem atrito, storytelling com dados, negociação diplomática e leitura de nuances interculturais.",
                4,
                List.of(
                        new ModuleSeed(
                                "High-Impact Workplace Communication",
                                "Participe com autoridade de reuniões globais, dê feedback diplomático e apresente resultados de forma persuasiva.",
                                1,
                                List.of(
                                        new LessonSeed(
                                                "Leading an Agile Standup & Status Updates",
                                                "Você é responsável por atualizar o time distribuído sobre o progresso da sprint, dependências e impedimentos (blockers).",
                                                20,
                                                1,
                                                B2CurriculumContent::buildStandupSteps
                                        ),
                                        new LessonSeed(
                                                "Giving Constructive Feedback Without Friction",
                                                "Você precisa apontar falhas em uma entrega de um colega internacional preservando a confiança psicológica com hedging diplomático.",
                                                20,
                                                2,
                                                B2CurriculumContent::buildFeedbackSteps
                                        ),
                                        new LessonSeed(
                                                "Presenting Data & Persuasive Storytelling",
                                                "Em uma reunião trimestral, guie executivos por gráficos de desempenho usando transições fluidas, causa e efeito e recomendações claras.",
                                                20,
                                                3,
                                                B2CurriculumContent::buildDataStorytellingSteps
                                        )
                                )
                        ),
                        new ModuleSeed(
                                "Negotiation, Objections & Pitching",
                                "Defenda suas decisões, negocie prazos com elegância e decodifique sutilezas entre culturas britânica e americana.",
                                2,
                                List.of(
                                        new LessonSeed(
                                                "Handling Client Objections & Deadlines",
                                                "O cliente pediu uma mudança de escopo inesperada na reta final. Responda diplomaticamente preservando a relação comercial e o cronograma.",
                                                25,
                                                1,
                                                B2CurriculumContent::buildNegotiationSteps
                                        ),
                                        new LessonSeed(
                                                "Cross-Cultural Nuances: Reading Between the Lines",
                                                "Decodifique o understatement britânico ('With the greatest respect', 'A bit concerning') vs a franqueza americana em reuniões internacionais.",
                                                25,
                                                2,
                                                B2CurriculumContent::buildCrossCulturalSteps
                                        )
                                )
                        )
                )
        );
    }

    // =========================================================================
    // B2 LESSON 1: LEADING AN AGILE STANDUP & STATUS UPDATES
    // =========================================================================
    private static List<LessonStep> buildStandupSteps(Lesson lesson) {
        return List.of(
                step(lesson, StepType.INPUT_READING, 1, "Cenário & Metas Comunicativas",
                        "Você lidera o status técnico em uma daily standup internacional com engenheiros em Londres, Berlim e São Francisco.",
                        mapOf(
                                "paragraphs", List.of(
                                        "Em times globais de engenharia e produto, um bom standup dura menos de 90 segundos por pessoa: comunica o que foi entregue, o foco do dia e qualquer dependência crítica sem divagar.",
                                        "Nesta aula B2 de 20 minutos, você dominará expressões idiomáticas de ambiente ágil ('on your plate', 'blockers', 'on my end', 'loop someone in') para soar claro e sênior."
                                ),
                                "goals", List.of(
                                        "Estruturar updates concisos usando passado simples (entrega), presente contínuo (foco hoje) e dependências.",
                                        "Usar vocabulário ágil nativo: \"on my plate\", \"no blockers on my end\" e \"sign-off / code review\".",
                                        "Sinalizar riscos e dependências de forma objetiva sem culpar colegas de equipe.",
                                        "Conduzir um alinhamento de 2 turnos em standup internacional."
                                )
                        )),
                step(lesson, StepType.INPUT_LISTENING, 2, "Listening Ativo (Global)",
                        "Scrum Master: Morning everyone! Alex, what's on your plate today? Alex: Morning! Yesterday I wrapped up the payment gateway refactoring and pushed the pull request. Today I'm focusing on the webhook integration tests. No blockers on my end, though I'll need a quick code review from Sarah before merging to main. Scrum Master: Great, let's loop Sarah in right after standup so we stay on track for Friday's release.",
                        mapOf(
                                "lines", List.of(
                                        mapOf("speaker", "Scrum Master", "text", "Morning everyone! Alex, what's on your plate today?"),
                                        mapOf("speaker", "Alex", "text", "Morning! Yesterday I wrapped up the payment gateway refactoring and pushed the pull request."),
                                        mapOf("speaker", "Alex", "text", "Today I'm focusing on the webhook integration tests. No blockers on my end, though I'll need a quick code review from Sarah before merging to main."),
                                        mapOf("speaker", "Scrum Master", "text", "Great, let's loop Sarah in right after standup so we stay on track for Friday's release.")
                                ),
                                "highlights", List.of(
                                        mapOf("expr", "on your plate", "trans", "na sua fila / sob sua responsabilidade", "ctx", "What's on your plate today?"),
                                        mapOf("expr", "wrapped up", "trans", "concluiu / finalizou", "ctx", "Yesterday I wrapped up the refactoring."),
                                        mapOf("expr", "No blockers on my end", "trans", "Sem impedimentos da minha parte", "ctx", "No blockers on my end, just waiting on a quick review."),
                                        mapOf("expr", "loop Sarah in", "trans", "incluir a Sarah na conversa", "ctx", "Let's loop Sarah in right after standup.")
                                )
                        )),
                step(lesson, StepType.COMPREHENSION, 3, "Compreensão Situacional",
                        "Valide sua precisão sobre entregas, dependências e prazos da sprint.",
                        mapOf("questions", List.of(
                                mapOf("id", 1, "prompt", "1. O que Alex concluiu ontem e qual é o foco de hoje?", "options", List.of(
                                        mapOf("text", "Ontem concluiu a refatoração do gateway de pagamento; hoje foca nos testes de integração de webhooks.", "correct", true, "explanation", "Exato! 'wrapped up the payment gateway refactoring' e 'focusing on the webhook integration tests'."),
                                        mapOf("text", "Ontem fez o deploy de sexta-feira; hoje está de folga.", "correct", false, "explanation", "Incorreto: O release é apenas na sexta-feira."),
                                        mapOf("text", "Ontem travou em um bug crítico e não conseguiu abrir PR.", "correct", false, "explanation", "Incorreto: Ele abriu o PR e afirmou 'No blockers on my end'.")
                                )),
                                mapOf("id", 2, "prompt", "2. De que dependência Alex precisa antes de fazer merge na branch main?", "options", List.of(
                                        mapOf("text", "De um code review rápido da Sarah.", "correct", true, "explanation", "Correto! 'I'll need a quick code review from Sarah before merging to main'."),
                                        mapOf("text", "De aprovação do departamento jurídico.", "correct", false, "explanation", "Incorreto: A dependência é estritamente técnica (code review)."),
                                        mapOf("text", "De novas credenciais de produção.", "correct", false, "explanation", "Incorreto: Nenhuma credencial foi mencionada.")
                                )),
                                mapOf("id", 3, "prompt", "3. O que significa 'let's loop Sarah in right after standup'?", "options", List.of(
                                        mapOf("text", "Vamos incluir a Sarah na conversa/alinhamento logo após a daily.", "correct", true, "explanation", "Perfeito! 'Loop someone in' é expressão padrão corporativa para trazer alguém ao contexto."),
                                        mapOf("text", "Vamos remover a Sarah do projeto temporariamente.", "correct", false, "explanation", "Incorreto: 'Loop in' significa incluir, nunca remover."),
                                        mapOf("text", "Vamos colocar o código dela em loop infinito.", "correct", false, "explanation", "Incorreto: É um phrasal verb corporativo, não literal de programação.")
                                ))
                        ))),
                step(lesson, StepType.CHUNKS, 4, "Laboratório de Chunks & FSRS",
                        "Adicione ao seu FSRS v4 os 5 chunks de comunicação executiva ágil.",
                        mapOf("chunks", List.of(
                                mapOf("id", "s1", "expression", "on my plate", "translation", "na minha fila de tarefas / pauta", "context", "I have two API migrations on my plate this week.", "phoneticTip", "Usado em inglês corporativo global para carga de trabalho"),
                                mapOf("id", "s2", "expression", "wrap up", "translation", "finalizar / encerrar uma tarefa", "context", "I'll wrap up the unit tests before lunch.", "phoneticTip", "Mais natural e idiomático que repetir 'finish' o tempo todo"),
                                mapOf("id", "s3", "expression", "No blockers on my end", "translation", "Sem impedimentos da minha parte", "context", "No blockers on my end, ready to move forward.", "phoneticTip", "'on my end' comunica responsabilidade clara pelo seu escopo"),
                                mapOf("id", "s4", "expression", "loop someone in", "translation", "envolver / colocar alguém a par", "context", "Let's loop the DevOps lead in before deploying.", "phoneticTip", "Sempre separe quando usar pronome: 'loop her in'"),
                                mapOf("id", "s5", "expression", "stay on track", "translation", "manter-se dentro do cronograma", "context", "We are on track for Friday's production release.", "phoneticTip", "Contraste com 'behind schedule' (atrasado)")
                        ))),
                step(lesson, StepType.LISTENING_BLANKS, 5, "Treino Auditivo Lacunado",
                        "Capte os verbos e expressões idiomáticas do standup em velocidade nativa.",
                        mapOf("blanks", List.of(
                                mapOf("id", 1, "audioText", "Yesterday I wrapped up the payment gateway refactoring.", "maskedSentence", "Yesterday I ________ up the payment gateway refactoring.", "missingWord", "wrapped", "hint", "Passado de 'wrap' no phrasal verb para 'concluir'", "options", List.of("wrapped", "picked", "kept", "made")),
                                mapOf("id", 2, "audioText", "Let us loop Sarah in right after standup so we stay on track.", "maskedSentence", "Let's ________ Sarah in right after standup so we stay on track.", "missingWord", "loop", "hint", "Verbo usado na expressão 'incluir alguém na conversa'", "options", List.of("loop", "pull", "lock", "hold"))
                        ))),
                step(lesson, StepType.PRACTICE, 6, "Prática de Pragmática Executiva",
                        "Escolha a formulação mais clara, colaborativa e sênior para cada situação da daily.",
                        mapOf("scenarios", List.of(
                                mapOf("id", 1, "title", "Cenário 1: Reportando dependência sem apontar dedos", "instruction", "Você está travado aguardando a API de outro time. Como comunicar com maturidade?", "options", List.of(
                                        mapOf("text", "I'm currently blocked on the staging API contract — could we sync for 5 minutes after standup to unblock it?", "correct", true, "explanation", "Excelente! Foca na solução ('unblock it') e propõe ação objetiva sem culpar ninguém."),
                                        mapOf("text", "The backend team didn't do their job so I did nothing yesterday.", "correct", false, "explanation", "Inadequado: Tom acusatório quebra a confiança psicológica do time.")
                                )),
                                mapOf("id", 2, "title", "Cenário 2: Evitando aprofundar debate técnico na daily", "instruction", "Uma discussão de arquitetura começou a tomar tempo demais no standup:", "options", List.of(
                                        mapOf("text", "Great point — let's take this offline right after standup so we keep the daily focused.", "correct", true, "explanation", "Perfeito! 'Take this offline' é o padrão ouro de facilitação em times globais."),
                                        mapOf("text", "Stop talking about this now, we have no time.", "correct", false, "explanation", "Inadequado: Ríspido demais para liderança colaborativa.")
                                )),
                                mapOf("id", 3, "title", "Cenário 3: Pedindo revisão de PR com clareza", "instruction", "Você precisa que um colega revise seu Pull Request antes do fim do dia:", "options", List.of(
                                        mapOf("text", "Whenever you have a moment today, I'd really appreciate a quick code review on PR #412 so we stay on track.", "correct", true, "explanation", "Excelente! Educado, específico e conectado ao objetivo da sprint."),
                                        mapOf("text", "Review my code fast because I want to merge.", "correct", false, "explanation", "Inadequado: Tom imperativo sem consideração pela agenda do colega.")
                                ))
                        ))),
                step(lesson, StepType.ROLEPLAY, 7, "Simulação Ativa de Daily Standup",
                        "Responda ao Scrum Master e conduza o alinhamento em 2 turnos.",
                        mapOf(
                                "partnerName", "Tech Lead (London)",
                                "turns", List.of(
                                        mapOf(
                                                "partnerLine", "Morning! Thanks for joining. What's on your plate today, and how did yesterday's task go?",
                                                "promptLabel", "Seu status update estruturado:",
                                                "choices", List.of(
                                                        mapOf("label", "Morning! Yesterday I wrapped up the auth migration, and today I'm focusing on end-to-end tests. No blockers on my end.", "correct", true, "feedback", "Update impecável! Conciso, claro e com vocabulário sênior."),
                                                        mapOf("label", "Yesterday was difficult and I worked on many files in the computer.", "correct", false, "feedback", "Vago demais — especifique a entrega e o foco do dia."),
                                                        mapOf("label", "I have nothing to say today.", "correct", false, "feedback", "Em standups globais, sempre compartilhe contexto e próximo passo.")
                                                )
                                        ),
                                        mapOf(
                                                "partnerLine", "Sounds solid! Do you think we're still on track for Friday's release, or do we need to loop QA in early?",
                                                "promptLabel", "Sua avaliação de risco e coordenação:",
                                                "choices", List.of(
                                                        mapOf("label", "We're on track, though looping QA in this afternoon for a quick smoke test would de-risk Friday's deploy.", "correct", true, "feedback", "Postura de liderança técnica! Proativo e orientado a risco."),
                                                        mapOf("label", "Maybe yes, maybe no, let's see on Friday.", "correct", false, "feedback", "Falta previsibilidade — sinalize ações concretas para manter o prazo."),
                                                        mapOf("label", "QA always delays everything, better not call them.", "correct", false, "feedback", "Postura defensiva que prejudica a colaboração do time.")
                                                )
                                        )
                                )
                        )),
                step(lesson, StepType.PRODUCTION, 8, "Produção Ativa Avaliada pelo LIE",
                        "Redija seu daily standup completo em inglês (ontem, hoje, blockers e eventual alinhamento).",
                        mapOf(
                                "rubricPrompt", "É a sua vez no daily standup internacional. Escreva um update completo (3 a 4 frases) informando: (1) o que você finalizou ontem ('wrapped up' / 'finished'), (2) em que está focado hoje, (3) se há blockers ('on my end') e (4) uma nota sobre prazo ('on track') ou review.",
                                "placeholder", "Ex: Yesterday I wrapped up the database indexing optimization. Today I'm focusing on the API latency benchmarks. No blockers on my end, though I'll need a quick review before merging so we stay on track for Friday.",
                                "criteriaHint", "Critérios LIE: Estrutura ontem/hoje, status de blockers ('on my end') e clareza executiva ('on track' / 'review' / 'loop in').",
                                "intentKeywords", List.of("yesterday", "today", "focusing", "working on", "wrapped up", "finished", "completed"),
                                "accuracyKeywords", List.of("blocker", "blockers", "on my end", "review", "merge", "deploy", "release"),
                                "pragmaticKeywords", List.of("on track", "loop", "sync", "offline", "appreciate", "please", "quick"),
                                "successComment", "Excelente comunicação executiva B2! Seu update é enxuto, acionável e soa exatamente como um engenheiro sênior em time global.",
                                "partialComment", "Bom update aprovado! Para nível executivo máximo, conecte sua entrega ao prazo ('stay on track') ou peça um sync objetivo.",
                                "retryComment", "Estruture melhor seu standup: inclua o que fez ontem (Yesterday...), o foco de hoje (Today I'm...) e o status de impedimentos (blockers)."
                        ))
        );
    }

    // =========================================================================
    // B2 LESSON 2 (NEW): GIVING CONSTRUCTIVE FEEDBACK WITHOUT FRICTION
    // =========================================================================
    private static List<LessonStep> buildFeedbackSteps(Lesson lesson) {
        return List.of(
                step(lesson, StepType.INPUT_READING, 1, "Cenário & Metas Comunicativas",
                        "Um colega enviou um rascunho de relatório estratégico com dados inconsistentes antes da apresentação à diretoria.",
                        mapOf(
                                "paragraphs", List.of(
                                        "Em ambientes profissionais globais, dar feedback construtivo em inglês exige equilíbrio preciso entre clareza e tato (hedging). Dizer 'Your report is confusing and wrong' gera defensividade imediata; por outro lado, suavizar demais esconde o problema real. Líderes B2/C1 usam observação factual + impacto + convite colaborativo.",
                                        "Nesta aula de 20 minutos, você dominará expressões de feedback de alta maturidade ('I really appreciate the effort on...', 'One area where we could tighten this up...', 'Have you considered...?', 'How does that sound to you?')."
                                ),
                                "goals", List.of(
                                        "Abrir com reconhecimento genuíno e específico antes da crítica construtiva.",
                                        "Usar hedging diplomático para apontar lacunas sem atacar a pessoa ('One area we could strengthen...').",
                                        "Formular sugestões orientadas à ação ('What if we...', 'It might be worth...').",
                                        "Conduzir um feedback 1-on-1 produtivo de 2 turnos com um par internacional."
                                )
                        )),
                step(lesson, StepType.INPUT_LISTENING, 2, "Listening Ativo (Global)",
                        "Manager: Thanks for putting this quarterly deck together so quickly, Daniel — the executive summary is super crisp. One area where we could tighten things up is Slide Four: the revenue chart mixes projected and actual numbers, which might confuse the board. What if we separate those into two clean columns and add a short takeaway at the top? Daniel: Good catch — I hadn't noticed how ambiguous that looked. I'll split the chart and send an updated version by three. Manager: That would be great, thanks for being so receptive!",
                        mapOf(
                                "lines", List.of(
                                        mapOf("speaker", "Manager", "text", "Thanks for putting this quarterly deck together so quickly, Daniel — the executive summary is super crisp."),
                                        mapOf("speaker", "Manager", "text", "One area where we could tighten things up is Slide Four: the revenue chart mixes projected and actual numbers, which might confuse the board."),
                                        mapOf("speaker", "Manager", "text", "What if we separate those into two clean columns and add a short takeaway at the top?"),
                                        mapOf("speaker", "Daniel", "text", "Good catch — I hadn't noticed how ambiguous that looked. I'll split the chart and send an updated version by three."),
                                        mapOf("speaker", "Manager", "text", "That would be great, thanks for being so receptive!")
                                ),
                                "highlights", List.of(
                                        mapOf("expr", "tighten things up", "trans", "ajustar / refinar / deixar mais preciso", "ctx", "One area where we could tighten things up is Slide Four."),
                                        mapOf("expr", "which might confuse", "trans", "o que poderia confundir (hedging)", "ctx", "Mixing actuals and forecasts might confuse the board."),
                                        mapOf("expr", "What if we...", "trans", "E se nós... (sugestão colaborativa)", "ctx", "What if we separate those into two clean columns?"),
                                        mapOf("expr", "Good catch", "trans", "Boa observação / bem observado", "ctx", "Good catch — I'll fix that right away.")
                                )
                        )),
                step(lesson, StepType.COMPREHENSION, 3, "Compreensão Situacional",
                        "Avalie a estrutura psicológica e linguística do feedback apresentado.",
                        mapOf("questions", List.of(
                                mapOf("id", 1, "prompt", "1. Qual problema específico foi identificado no Slide 4?", "options", List.of(
                                        mapOf("text", "O gráfico de receita mistura números projetados com números realizados, podendo confundir o conselho.", "correct", true, "explanation", "Correto! Foco no artefato ('the revenue chart') e no impacto ('might confuse the board'), nunca na pessoa."),
                                        mapOf("text", "O slide tinha erros de ortografia no título.", "correct", false, "explanation", "Incorreto: O problema era misturar 'projected and actual numbers'."),
                                        mapOf("text", "O resumo executivo estava longo demais.", "correct", false, "explanation", "Incorreto: O resumo executivo foi elogiado como 'super crisp'.")
                                )),
                                mapOf("id", 2, "prompt", "2. Por que o gestor usou 'we could tighten things up' e 'What if we...' em vez de 'You must fix...'?", "options", List.of(
                                        mapOf("text", "Para enquadrar a melhoria como responsabilidade compartilhada ('we'), reduzindo defensividade.", "correct", true, "explanation", "Exato! Pronomes inclusivos ('we') e sugestões abertas ('What if we...') geram adesão imediata."),
                                        mapOf("text", "Porque o gestor não tinha certeza se havia um erro.", "correct", false, "explanation", "Incorreto: O erro foi apontado com total clareza — apenas entregue com inteligência emocional."),
                                        mapOf("text", "Porque ele queria que outra pessoa fizesse o slide.", "correct", false, "explanation", "Incorreto: Daniel assumiu o ajuste voluntariamente e com rapidez.")
                                )),
                                mapOf("id", 3, "prompt", "3. O que a expressão 'Good catch!' comunicou na resposta de Daniel?", "options", List.of(
                                        mapOf("text", "Reconhecimento positivo de que o colega percebeu um detalhe importante que havia passado despercebido.", "correct", true, "explanation", "Perfeito! 'Good catch' é a reação mais elegante ao receber feedback técnico ou editorial."),
                                        mapOf("text", "Que ele ficou irritado com a correção.", "correct", false, "explanation", "Incorreto: É uma expressão calorosa e colaborativa."),
                                        mapOf("text", "Que ele discordou totalmente da mudança.", "correct", false, "explanation", "Incorreto: Ele concordou em dividir o gráfico até as 15h.")
                                ))
                        ))),
                step(lesson, StepType.CHUNKS, 4, "Laboratório de Chunks & FSRS",
                        "Salve os 5 blocos de feedback diplomático B2 no FSRS v4.",
                        mapOf("chunks", List.of(
                                mapOf("id", "b2l2c1", "expression", "One area where we could tighten things up", "translation", "Um ponto onde poderíamos refinar/melhorar", "context", "One area where we could tighten things up is the opening timeline.", "phoneticTip", "Foca no trabalho ('area') e convida colaboração ('we could')"),
                                mapOf("id", "b2l2c2", "expression", "It might be worth + -ing", "translation", "Talvez valha a pena...", "context", "It might be worth adding a brief summary slide for non-technical stakeholders.", "phoneticTip", "Hedging clássico de liderança britânica e americana"),
                                mapOf("id", "b2l2c3", "expression", "Have you considered...?", "translation", "Você já chegou a considerar...?", "context", "Have you considered breaking the budget down by quarter?", "phoneticTip", "Transforma uma correção em reflexão autônoma do colega"),
                                mapOf("id", "b2l2c4", "expression", "Good catch!", "translation", "Boa sacada / bem observado!", "context", "Good catch — I'll update those figures before sending it out.", "phoneticTip", "Mostra maturidade profissional ao receber uma correção"),
                                mapOf("id", "b2l2c5", "expression", "How does that sound to you?", "translation", "O que você acha dessa ideia?", "context", "What if we simplify Slide 4 and add a headline takeaway? How does that sound to you?", "phoneticTip", "Fecha o feedback devolvendo voz e protagonismo ao interlocutor")
                        ))),
                step(lesson, StepType.LISTENING_BLANKS, 5, "Treino Auditivo Lacunado",
                        "Ouça as frases de feedback e complete os termos exatos.",
                        mapOf("blanks", List.of(
                                mapOf("id", 1, "audioText", "One area where we could tighten things up is Slide Four.", "maskedSentence", "One area where we could ________ things up is Slide Four.", "missingWord", "tighten", "hint", "Verbo do phrasal verb que significa 'refinar / ajustar / deixar mais enxuto'", "options", List.of("tighten", "lighten", "brighten", "shorten")),
                                mapOf("id", 2, "audioText", "It might be worth adding a short takeaway at the top.", "maskedSentence", "It might be ________ adding a short takeaway at the top.", "missingWord", "worth", "hint", "Palavra usada na expressão 'valer a pena'", "options", List.of("worth", "worse", "word", "work"))
                        ))),
                step(lesson, StepType.PRACTICE, 6, "Prática de Feedback Diplomático",
                        "Selecione a formulação que corrige o problema mantendo o engajamento da equipe.",
                        mapOf("scenarios", List.of(
                                mapOf("id", 1, "title", "Cenário 1: Um colega interrompeu clientes duas vezes na call", "instruction", "Como abordar esse comportamento no 1-on-1 logo após a reunião?", "options", List.of(
                                        mapOf("text", "You brought great energy to the call; one thing to watch is giving the client a beat to finish their thought before jumping in — it might help us uncover more objections.", "correct", true, "explanation", "Brilhante! Comportamento específico + impacto no negócio + sugestão acionável."),
                                        mapOf("text", "You talk too much and embarrassed us in front of the client.", "correct", false, "explanation", "Inadequado: Ataque pessoal gera vergonha e fecha o canal de aprendizado.")
                                )),
                                mapOf("id", 2, "title", "Cenário 2: Revisando uma proposta comercial muito técnica", "instruction", "O texto está preciso, mas difícil de entender para diretores financeiros:", "options", List.of(
                                        mapOf("text", "The technical analysis is rock-solid. It might be worth simplifying the jargon in section two so the finance team can scan the ROI immediately.", "correct", true, "explanation", "Perfeito! Reconhecimento real + sugestão focada na audiência."),
                                        mapOf("text", "Nobody will understand this messy document, rewrite it.", "correct", false, "explanation", "Inadequado: Falta respeito e direcionamento objetivo.")
                                )),
                                mapOf("id", 3, "title", "Cenário 3: Recebendo um feedback justo de um par", "instruction", "Um colega apontou um erro de cálculo na sua planilha antes do envio:", "options", List.of(
                                        mapOf("text", "Good catch — thanks for flagging that! I'll recalculate column C right now.", "correct", true, "explanation", "Excelente! Maturidade, gratidão e ação imediata."),
                                        mapOf("text", "It's not my fault, Excel did that.", "correct", false, "explanation", "Postura defensiva que reduz credibilidade.")
                                ))
                        ))),
                step(lesson, StepType.ROLEPLAY, 7, "Simulação Ativa: Conversa de Feedback 1-on-1",
                        "Conduza um feedback construtivo em 2 turnos preservando confiança e clareza.",
                        mapOf(
                                "partnerName", "Daniel (Senior Analyst)",
                                "turns", List.of(
                                        mapOf(
                                                "partnerLine", "Hey! Did you get a chance to look over the quarterly deck I sent earlier? Any thoughts before tomorrow's board meeting?",
                                                "promptLabel", "Elogie algo específico e aponte o ajuste necessário com hedging:",
                                                "choices", List.of(
                                                        mapOf("label", "Thanks for putting it together so quickly — the summary is super crisp! One area where we could tighten things up is Slide Four, since mixing projected and actual figures might confuse the board.", "correct", true, "feedback", "Liderança impecável! Específico, empático e direto ao ponto."),
                                                        mapOf("label", "Yes, Slide Four is completely wrong and confusing. Fix it.", "correct", false, "feedback", "Faltou reconhecimento e hedging — o tom ríspido gera resistência."),
                                                        mapOf("label", "Everything is amazing, no changes needed at all!", "correct", false, "feedback", "Evitar feedback necessário prejudica o colega diante do conselho amanhã!")
                                                )
                                        ),
                                        mapOf(
                                                "partnerLine", "Oh, good catch! I was trying to fit everything on one chart. How would you recommend presenting those numbers instead?",
                                                "promptLabel", "Proponha uma melhoria concreta de forma colaborativa:",
                                                "choices", List.of(
                                                        mapOf("label", "What if we split them into two clean columns and add a one-line takeaway at the top? How does that sound to you?", "correct", true, "feedback", "Perfeito! Sugestão clara + fechamento colaborativo."),
                                                        mapOf("label", "Just figure it out yourself, I don't have time.", "correct", false, "feedback", "Abandonar a colaboração enfraquece a confiança do time."),
                                                        mapOf("label", "Delete the numbers completely.", "correct", false, "feedback", "Os dados são essenciais — o ajuste é apenas de clareza visual.")
                                                )
                                        )
                                )
                        )),
                step(lesson, StepType.PRODUCTION, 8, "Produção Ativa Avaliada pelo LIE",
                        "Redija um feedback construtivo (3 a 4 frases) elogiando um ponto forte, apontando uma melhoria com hedging e convidando o colega a alinhar.",
                        mapOf(
                                "rubricPrompt", "Um colega enviou uma apresentação muito boa no conteúdo, mas com slides carregados de texto antes de uma reunião importante. Escreva 3 a 4 frases em inglês: (1) reconheça um ponto forte, (2) aponte a melhoria com hedging ('One area where we could...', 'It might be worth...'), (3) proponha uma solução ('What if we...') e feche colaborativamente ('How does that sound?').",
                                "placeholder", "Ex: Thanks for putting this presentation together — the research insights are really strong. One area where we could tighten things up is the text density on slides 3 to 5, which might distract the audience. It might be worth condensing them into short bullet points with one clear takeaway per slide. How does that sound to you?",
                                "criteriaHint", "Critérios LIE: Reconhecimento específico, hedging diplomático ('might be worth' / 'tighten up' / 'one area') e proposta colaborativa ('what if we' / 'how does that sound').",
                                "intentKeywords", List.of("presentation", "slides", "report", "text", "clear", "audience", "summary", "takeaway", "feedback"),
                                "accuracyKeywords", List.of("might be worth", "tighten", "one area", "have you considered", "what if we", "could"),
                                "pragmaticKeywords", List.of("thanks", "appreciate", "strong", "great", "how does that sound", "thoughts"),
                                "successComment", "Feedback de nível executivo B2/C1! Você equilibrou clareza absoluta com segurança psicológica impecável.",
                                "partialComment", "Ótimo feedback aprovado! Para nota máxima, inclua uma pergunta aberta final como 'How does that sound to you?'.",
                                "retryComment", "Estruture seu feedback em 3 blocos: elogio genuíno, melhoria com hedging ('One area we could tighten up' / 'It might be worth') e sugestão colaborativa."
                        ))
        );
    }

    // =========================================================================
    // B2 LESSON 3 (NEW): PRESENTING DATA & PERSUASIVE STORYTELLING
    // =========================================================================
    private static List<LessonStep> buildDataStorytellingSteps(Lesson lesson) {
        return List.of(
                step(lesson, StepType.INPUT_READING, 1, "Cenário & Metas Comunicativas",
                        "Você apresenta os resultados do trimestre para lideranças internacionais e precisa transformar números em narrativa clara.",
                        mapOf(
                                "paragraphs", List.of(
                                        "Apresentações em inglês costumam falhar quando o palestrante apenas lê números ('January was 10, February was 12...'). Comunicadores B2/C1 usam linguagem de tendência ('rose sharply', 'leveled off', 'outperformed'), conectores de causa e efeito ('largely driven by', 'as a result') e guiam o olhar da audiência ('As you can see from this chart...').",
                                        "Nesta lição de 20 minutos, você aprenderá a apresentar gráficos e indicadores de qualquer área (negócios, ciência, finanças ou produto) com fluidez executiva."
                                ),
                                "goals", List.of(
                                        "Guiar a atenção da audiência para dados visuais ('If we turn to the next slide...', 'What stands out here is...').",
                                        "Descrever tendências com precisão ('surged by', 'leveled off', 'dipped slightly', 'remained steady').",
                                        "Conectar causas a resultados ('largely driven by...', 'which translates into...').",
                                        "Concluir um slide com uma recomendação executiva clara ('The key takeaway is...')."
                                )
                        )),
                step(lesson, StepType.INPUT_LISTENING, 2, "Listening Ativo (Global)",
                        "Presenter: Turning to Q3 performance, what really stands out on this chart is our recurring revenue, which surged by twenty-two percent quarter-over-quarter. This growth was largely driven by higher retention in mid-market accounts, while customer acquisition costs remained steady. Although onboarding times dipped slightly in August due to seasonal volume, they bounced back in September. The key takeaway is clear: investing in customer success directly translates into sustainable margin expansion.",
                        mapOf(
                                "lines", List.of(
                                        mapOf("speaker", "Presenter", "text", "Turning to Q3 performance, what really stands out on this chart is our recurring revenue, which surged by 22% quarter-over-quarter."),
                                        mapOf("speaker", "Presenter", "text", "This growth was largely driven by higher retention in mid-market accounts, while customer acquisition costs remained steady."),
                                        mapOf("speaker", "Presenter", "text", "Although onboarding times dipped slightly in August due to seasonal volume, they bounced back in September."),
                                        mapOf("speaker", "Presenter", "text", "The key takeaway is clear: investing in customer success directly translates into sustainable margin expansion.")
                                ),
                                "highlights", List.of(
                                        mapOf("expr", "what really stands out", "trans", "o que realmente se destaca", "ctx", "What really stands out on this chart is retention."),
                                        mapOf("expr", "surged by 22%", "trans", "disparou / cresceu fortemente em 22%", "ctx", "Revenue surged by 22% quarter-over-quarter."),
                                        mapOf("expr", "largely driven by", "trans", "impulsionado em grande parte por", "ctx", "Growth was largely driven by higher retention."),
                                        mapOf("expr", "The key takeaway is", "trans", "A conclusão central / lição principal é", "ctx", "The key takeaway is that retention drives margin.")
                                )
                        )),
                step(lesson, StepType.COMPREHENSION, 3, "Compreensão Situacional",
                        "Verifique sua leitura das tendências, causas e conclusão executiva.",
                        mapOf("questions", List.of(
                                mapOf("id", 1, "prompt", "1. Qual foi o principal motor do crescimento de 22% da receita recorrente?", "options", List.of(
                                        mapOf("text", "Maior retenção em contas de médio porte ('higher retention in mid-market accounts').", "correct", true, "explanation", "Correto! 'largely driven by higher retention in mid-market accounts'."),
                                        mapOf("text", "Um corte drástico nos salários da equipe.", "correct", false, "explanation", "Incorreto: O foco foi retenção e estabilidade no custo de aquisição."),
                                        mapOf("text", "Um aumento de preços de 50% em agosto.", "correct", false, "explanation", "Incorreto: Nenhuma mudança de preço foi citada.")
                                )),
                                mapOf("id", 2, "prompt", "2. O que aconteceu com os indicadores em agosto e setembro?", "options", List.of(
                                        mapOf("text", "Houve uma leve queda em agosto por sazonalidade, mas se recuperaram em setembro ('bounced back').", "correct", true, "explanation", "Exato! 'dipped slightly' (leve queda) + 'bounced back' (recuperou rapidamente)."),
                                        mapOf("text", "Caíram permanentemente até o fim do ano.", "correct", false, "explanation", "Incorreto: Eles se recuperaram já em setembro."),
                                        mapOf("text", "Não foram medidos no terceiro trimestre.", "correct", false, "explanation", "Incorreto: Foram monitorados mês a mês.")
                                )),
                                mapOf("id", 3, "prompt", "3. Qual é a função retórica da frase 'The key takeaway is clear...'?", "options", List.of(
                                        mapOf("text", "Sintetizar em uma frase acionável o que os executivos precisam lembrar do slide.", "correct", true, "explanation", "Perfeito! Em apresentações globais, cada slide deve fechar com um 'key takeaway'."),
                                        mapOf("text", "Pedir comida para viagem após a reunião.", "correct", false, "explanation", "Atenção ao duplo sentido: em cafeterias 'takeaway' é para viagem; em reuniões, 'key takeaway' é a conclusão principal!"),
                                        mapOf("text", "Encerrar a apresentação sem responder perguntas.", "correct", false, "explanation", "Incorreto: Serve para fixar a mensagem estratégica.")
                                ))
                        ))),
                step(lesson, StepType.CHUNKS, 4, "Laboratório de Chunks & FSRS",
                        "Adicione ao seu FSRS v4 os 5 blocos de apresentação de dados.",
                        mapOf("chunks", List.of(
                                mapOf("id", "b2l3c1", "expression", "What really stands out is...", "translation", "O que realmente se destaca é...", "context", "What really stands out on this slide is the jump in mobile engagement.", "phoneticTip", "Direciona o olhar da audiência antes que ela se perca nos números"),
                                mapOf("id", "b2l3c2", "expression", "largely driven by", "translation", "impulsionado principalmente por", "context", "The Q3 surge was largely driven by organic referrals.", "phoneticTip", "Conector executivo de causa e efeito muito mais rico que 'because of'"),
                                mapOf("id", "b2l3c3", "expression", "remained steady / leveled off", "translation", "permaneceu estável / estabilizou-se", "context", "Operating expenses remained steady while output grew.", "phoneticTip", "Essencial para contrastar estabilidade com crescimento"),
                                mapOf("id", "b2l3c4", "expression", "bounced back", "translation", "recuperou-se / voltou ao patamar anterior", "context", "After a brief dip in July, conversion rates bounced back in August.", "phoneticTip", "Phrasal verb vívido e natural para recuperações de métricas"),
                                mapOf("id", "b2l3c5", "expression", "The key takeaway is...", "translation", "A mensagem central / conclusão principal é...", "context", "The key takeaway is that focusing on onboarding directly improves retention.", "phoneticTip", "Evita que a audiência saia perguntando 'E daí?'")
                        ))),
                step(lesson, StepType.LISTENING_BLANKS, 5, "Treino Auditivo Lacunado",
                        "Ouça os trechos da apresentação executiva e complete as palavras exatas.",
                        mapOf("blanks", List.of(
                                mapOf("id", 1, "audioText", "This growth was largely driven by higher retention.", "maskedSentence", "This growth was largely ________ by higher retention.", "missingWord", "driven", "hint", "Particípio de 'drive' usado em 'impulsionado por'", "options", List.of("driven", "drawn", "dropped", "done")),
                                mapOf("id", 2, "audioText", "Although metrics dipped slightly in August, they bounced back in September.", "maskedSentence", "Although metrics dipped slightly in August, they ________ back in September.", "missingWord", "bounced", "hint", "Passado do phrasal verb para 'se recuperar rapidamente'", "options", List.of("bounced", "brought", "backed", "built"))
                        ))),
                step(lesson, StepType.PRACTICE, 6, "Prática de Storytelling Executivo",
                        "Escolha a narração que soa mais clara, persuasiva e fluente em reuniões internacionais.",
                        mapOf("scenarios", List.of(
                                mapOf("id", 1, "title", "Cenário 1: Introduzindo o gráfico principal do trimestre", "instruction", "Como conduzir a audiência ao dado mais importante sem ler tabela linha por linha?", "options", List.of(
                                        mapOf("text", "Turning to Q3, what really stands out here is a 22% surge in recurring revenue, largely driven by improved retention.", "correct", true, "explanation", "Impecável! Transição + destaque visual + causa raiz em uma única frase limpa."),
                                        mapOf("text", "Look at slide. Month one was 100, month two was 110, month three was 122.", "correct", false, "explanation", "Leitura mecânica de números faz executivos perderem o foco em segundos.")
                                )),
                                mapOf("id", 2, "title", "Cenário 2: Explicando uma queda temporária sem gerar pânico", "instruction", "As vendas caíram 4% em julho, mas já voltaram ao recorde em agosto:", "options", List.of(
                                        mapOf("text", "While volume dipped slightly in July due to seasonal holidays, it bounced back strongly in August.", "correct", true, "explanation", "Excelente! Contextualiza a queda ('dipped slightly') e enfatiza a recuperação ('bounced back')."),
                                        mapOf("text", "July was very bad and went down, August went up again.", "correct", false, "explanation", "Vocabulário básico demais para uma apresentação B2.")
                                )),
                                mapOf("id", 3, "title", "Cenário 3: Fechando a apresentação com chamada à decisão", "instruction", "Você quer resumir a implicação estratégica dos dados antes de abrir para perguntas:", "options", List.of(
                                        mapOf("text", "The key takeaway is that doubling down on onboarding translates directly into higher margins. I'd be glad to take any questions.", "correct", true, "explanation", "Fechamento padrão ouro de keynote/board meeting!"),
                                        mapOf("text", "That is all my slides. Any questions?", "correct", false, "explanation", "Perdeu a chance de fixar a recomendação principal na memória da sala.")
                                ))
                        ))),
                step(lesson, StepType.ROLEPLAY, 7, "Simulação Ativa: Apresentação ao Board",
                        "Conduza 2 turnos de uma apresentação de resultados para executivos globais.",
                        mapOf(
                                "partnerName", "CFO (Global Board Meeting)",
                                "turns", List.of(
                                        mapOf(
                                                "partnerLine", "Thanks for sharing the Q3 dashboard. Looking at this chart, what's the biggest headline we should focus on first?",
                                                "promptLabel", "Destaque a tendência principal e sua causa raiz:",
                                                "choices", List.of(
                                                        mapOf("label", "What really stands out is that recurring revenue surged by 22% this quarter, largely driven by stronger retention while acquisition costs remained steady.", "correct", true, "feedback", "Execução impecável! Clareza de C-level."),
                                                        mapOf("label", "The numbers went up a lot because people liked us.", "correct", false, "feedback", "Informal e impreciso — use 'surged by...', 'largely driven by' e 'remained steady'."),
                                                        mapOf("label", "You can read all the 40 cells in the spreadsheet.", "correct", false, "feedback", "Seu papel como apresentador é sintetizar o sinal em meio ao ruído!")
                                                )
                                        ),
                                        mapOf(
                                                "partnerLine", "Encouraging! I noticed a small dip in August — should we be concerned, and what's the key takeaway for Q4?",
                                                "promptLabel", "Contextualize a queda temporária e entregue o key takeaway:",
                                                "choices", List.of(
                                                        mapOf("label", "That slight dip in August was purely seasonal and bounced back in September. The key takeaway for Q4 is that investing in onboarding translates directly into sustainable growth.", "correct", true, "feedback", "Brilhante! Tranquilizou o CFO com dados e fechou com recomendação clara."),
                                                        mapOf("label", "Yes, August was terrible and I hope Q4 is lucky.", "correct", false, "feedback", "Faltou leitura analítica e recomendação acionável."),
                                                        mapOf("label", "Don't look at August, look only at September.", "correct", false, "feedback", "Transparência analítica constrói credibilidade no board.")
                                                )
                                        )
                                )
                        )),
                step(lesson, StepType.PRODUCTION, 8, "Produção Ativa Avaliada pelo LIE",
                        "Redija uma mini-apresentação de dados (3 a 4 frases) destacando uma tendência, explicando sua causa e fechando com um key takeaway.",
                        mapOf(
                                "rubricPrompt", "Imagine que você está apresentando resultados de um projeto ou trimestre. Escreva 3 a 4 frases em inglês contendo: (1) destaque visual ('What really stands out...'), (2) tendência com verbo preciso ('surged by / remained steady / bounced back'), (3) causa ('largely driven by') e (4) conclusão ('The key takeaway is...').",
                                "placeholder", "Ex: Turning to this quarter's results, what really stands out is that user retention surged by 18%, largely driven by our redesigned onboarding flow. While support tickets dipped slightly in July, response speed remained steady. The key takeaway is that clearer guidance directly translates into long-term loyalty.",
                                "criteriaHint", "Critérios LIE: Abertura guiada ('stands out' / 'turning to'), verbo de tendência + causa ('driven by') e síntese ('key takeaway').",
                                "intentKeywords", List.of("revenue", "retention", "growth", "sales", "users", "costs", "quarter", "chart", "results", "performance"),
                                "accuracyKeywords", List.of("stands out", "driven by", "surged", "remained steady", "bounced back", "dipped", "key takeaway"),
                                "pragmaticKeywords", List.of("turning to", "while", "although", "translates into", "clear", "sustainable"),
                                "successComment", "Storytelling executivo nota dez! Você transformou métricas em uma narrativa clara, confiante e convincente.",
                                "partialComment", "Boa apresentação aprovada! Para nota máxima, feche explicitamente com 'The key takeaway is...'.",
                                "retryComment", "Combine: 'What really stands out is...', uma tendência ('surged / remained steady / bounced back'), a causa ('largely driven by') e 'The key takeaway is...'."
                        ))
        );
    }

    // =========================================================================
    // B2 LESSON 4: HANDLING CLIENT OBJECTIONS & DEADLINES
    // =========================================================================
    private static List<LessonStep> buildNegotiationSteps(Lesson lesson) {
        return List.of(
                step(lesson, StepType.INPUT_READING, 1, "Cenário & Metas Comunicativas",
                        "Um cliente estratégico pediu uma funcionalidade extra crítica a apenas cinco dias do lançamento.",
                        mapOf(
                                "paragraphs", List.of(
                                        "Dizer simplesmente 'No, that's impossible' para um cliente executivo cria atrito imediato; dizer 'Yes' sem negociar destrói a qualidade e o prazo. A negociação B2/C1 em inglês usa validação empática + transparência de trade-offs + opções estruturadas.",
                                        "Nesta aula de 25 minutos, você dominará fórmulas diplomáticas ('I completely understand the urgency', 'trade-off', 'phased rollout', 'without compromising quality') para proteger o cronograma mantendo a confiança do cliente."
                                ),
                                "goals", List.of(
                                        "Validar a prioridade do cliente antes de apresentar restrições técnicas (softening).",
                                        "Explicar trade-offs de escopo e prazo com transparência executiva em vez de recusas secas.",
                                        "Propor entregas faseadas ('Phase 1 / Phase 2' ou 'phased rollout') mantendo o lançamento no prazo.",
                                        "Conduzir uma negociação diplomática de 2 turnos com um diretor de conta."
                                )
                        )),
                step(lesson, StepType.INPUT_LISTENING, 2, "Listening Ativo (Global)",
                        "Client: We really need custom PDF reporting included before Monday's board launch. Can your team squeeze it in? Lead: I completely understand how valuable custom reporting is for Monday's board meeting. To be fully transparent, squeezing it into this sprint would create a trade-off with our security QA sign-off. What I can propose is a phased rollout: we launch on Monday with CSV exports rock-solid, and deliver the automated PDF module in Phase Two next Wednesday without compromising quality.",
                        mapOf(
                                "lines", List.of(
                                        mapOf("speaker", "Client", "text", "We really need custom PDF reporting included before Monday's board launch. Can your team squeeze it in?"),
                                        mapOf("speaker", "Lead", "text", "I completely understand how valuable custom reporting is for Monday's board meeting."),
                                        mapOf("speaker", "Lead", "text", "To be fully transparent, squeezing it into this sprint would create a trade-off with our security QA sign-off."),
                                        mapOf("speaker", "Lead", "text", "What I can propose is a phased rollout: we launch on Monday with CSV exports rock-solid, and deliver the automated PDF module in Phase Two next Wednesday without compromising quality.")
                                ),
                                "highlights", List.of(
                                        mapOf("expr", "squeeze it in", "trans", "encaixar em cima da hora", "ctx", "Can your team squeeze it in before Monday?"),
                                        mapOf("expr", "To be fully transparent", "trans", "Para ser totalmente transparente", "ctx", "To be fully transparent, adding this now affects QA."),
                                        mapOf("expr", "trade-off", "trans", "escolha de concessão / contrapartida", "ctx", "Squeezing it in creates a trade-off with security QA."),
                                        mapOf("expr", "phased rollout", "trans", "entrega em fases / liberação gradual", "ctx", "What I can propose is a phased rollout.")
                                )
                        )),
                step(lesson, StepType.COMPREHENSION, 3, "Compreensão Situacional",
                        "Analise os argumentos e a arquitetura diplomática da negociação.",
                        mapOf("questions", List.of(
                                mapOf("id", 1, "prompt", "1. Qual risco real o líder identificou ao tentar encaixar o PDF antes de segunda-feira?", "options", List.of(
                                        mapOf("text", "Comprometer a etapa final de QA de segurança (security QA sign-off).", "correct", true, "explanation", "Correto! Ele mostrou um impacto objetivo de risco, não uma recusa arbitrária."),
                                        mapOf("text", "Falta de licença de software para abrir PDFs.", "correct", false, "explanation", "Incorreto: O trade-off envolve o tempo de QA de segurança."),
                                        mapOf("text", "Férias coletivas de toda a equipe na terça-feira.", "correct", false, "explanation", "Incorreto: A equipe entrega a Fase 2 já na quarta-feira seguinte.")
                                )),
                                mapOf("id", 2, "prompt", "2. Qual alternativa construtiva foi proposta ao cliente?", "options", List.of(
                                        mapOf("text", "Entrega faseada: lançar segunda com exportação CSV estável e entregar o PDF na quarta-feira (Fase 2).", "correct", true, "explanation", "Exato! 'phased rollout' resolve a reunião de segunda e protege a qualidade."),
                                        mapOf("text", "Adiar todo o projeto por dois meses.", "correct", false, "explanation", "Incorreto: O lançamento de segunda-feira foi preservado."),
                                        mapOf("text", "Remover os testes de segurança para agradar o conselho.", "correct", false, "explanation", "Incorreto: Ele enfatizou 'without compromising quality'.")
                                )),
                                mapOf("id", 3, "prompt", "3. Por que o líder abriu dizendo 'I completely understand how valuable...'?", "options", List.of(
                                        mapOf("text", "Para validar a necessidade de negócio do cliente e desarmar defensividade antes de apresentar a restrição.", "correct", true, "explanation", "Perfeito! Em pragmática executiva, empatia estratégica precede o alinhamento de limites."),
                                        mapOf("text", "Para ganhar tempo enquanto pensava em uma desculpa.", "correct", false, "explanation", "Incorreto: Ele já tinha um plano alternativo concreto."),
                                        mapOf("text", "Para concordar em fazer tudo até segunda-feira.", "correct", false, "explanation", "Incorreto: Validar importância não significa aceitar escopo inviável.")
                                ))
                        ))),
                step(lesson, StepType.CHUNKS, 4, "Laboratório de Chunks & FSRS",
                        "Incorpore os 5 chunks de negociação executiva no seu FSRS v4.",
                        mapOf("chunks", List.of(
                                mapOf("id", "n1", "expression", "squeeze it in", "translation", "encaixar algo em uma agenda apertada", "context", "Can we squeeze one more feature into this sprint?", "phoneticTip", "Expressão muito frequente em calls com stakeholders"),
                                mapOf("id", "n2", "expression", "To be fully transparent", "translation", "Para ser totalmente transparente", "context", "To be fully transparent, adding this will push QA back by two days.", "phoneticTip", "Gera credibilidade imediata antes de dar uma má notícia"),
                                mapOf("id", "n3", "expression", "trade-off", "translation", "concessão / contrapartida entre opções", "context", "There is a clear trade-off between speed and test coverage.", "phoneticTip", "Substantivo composto: pronuncie com ênfase em 'trade'"),
                                mapOf("id", "n4", "expression", "phased rollout", "translation", "lançamento / entrega em fases", "context", "I recommend a phased rollout so we hit Monday's launch cleanly.", "phoneticTip", "Solução clássica para scope creep de última hora"),
                                mapOf("id", "n5", "expression", "without compromising quality", "translation", "sem comprometer a qualidade", "context", "This timeline lets us deliver on time without compromising quality.", "phoneticTip", "Ancora sua recusa em proteção ao próprio cliente")
                        ))),
                step(lesson, StepType.LISTENING_BLANKS, 5, "Treino Auditivo Lacunado",
                        "Identifique as palavras-chave da negociação no áudio nativo.",
                        mapOf("blanks", List.of(
                                mapOf("id", 1, "audioText", "Squeezing it into this sprint would create a trade-off with security.", "maskedSentence", "Squeezing it into this sprint would create a ________ with security.", "missingWord", "trade-off", "hint", "Substantivo para 'contrapartida / concessão' entre duas prioridades", "options", List.of("trade-off", "break-up", "turn-on", "lay-off")),
                                mapOf("id", 2, "audioText", "What I can propose is a phased rollout starting Monday.", "maskedSentence", "What I can propose is a ________ rollout starting Monday.", "missingWord", "phased", "hint", "Adjetivo que significa 'em fases / gradual'", "options", List.of("phased", "paused", "placed", "forced"))
                        ))),
                step(lesson, StepType.PRACTICE, 6, "Prática de Pragmática em Negociação",
                        "Selecione a abordagem mais diplomática e eficaz diante de pressão comercial.",
                        mapOf("scenarios", List.of(
                                mapOf("id", 1, "title", "Cenário 1: Recusando scope creep sem dizer 'não' seco", "instruction", "O cliente pede uma integração nova 48h antes do go-live:", "options", List.of(
                                        mapOf("text", "I understand why that integration matters; to protect Monday's stability, let's schedule it as our top priority for Phase Two.", "correct", true, "explanation", "Brilhante! Valida o valor, protege a estabilidade e dá um compromisso concreto."),
                                        mapOf("text", "No, that is outside the contract and impossible.", "correct", false, "explanation", "Inadequado: Defensivo e burocrático — escala tensão desnecessariamente.")
                                )),
                                mapOf("id", 2, "title", "Cenário 2: Apresentando opções de trade-off", "instruction", "Você quer devolver a decisão de prioridade ao cliente com transparência:", "options", List.of(
                                        mapOf("text", "We have two options: keep Monday's launch with the current scope, or include the new module and shift launch to Thursday. Which works best for your board?", "correct", true, "explanation", "Excelente! Empodera o cliente com clareza executiva."),
                                        mapOf("text", "You have to choose because my team is tired.", "correct", false, "explanation", "Inadequado: Foca na queixa interna em vez do valor de negócio.")
                                )),
                                mapOf("id", 3, "title", "Cenário 3: Fechando o acordo por escrito", "instruction", "Após alinhar na call, como confirmar os próximos passos com clareza?", "options", List.of(
                                        mapOf("text", "I'll follow up with a brief summary email confirming Monday's scope and Wednesday's Phase Two milestone.", "correct", true, "explanation", "Padrão ouro de gestão de stakeholders!"),
                                        mapOf("text", "Okay, hope everyone remembers what we said.", "correct", false, "explanation", "Inadequado: Falta de formalização gera desalinhamento futuro.")
                                ))
                        ))),
                step(lesson, StepType.ROLEPLAY, 7, "Simulação Ativa com o Cliente",
                        "Conduza a negociação de prazo e escopo em 2 turnos de alto nível.",
                        mapOf(
                                "partnerName", "VP of Operations (Client)",
                                "turns", List.of(
                                        mapOf(
                                                "partnerLine", "Our board just asked for custom PDF exports before Monday's launch. Can your team squeeze that in?",
                                                "promptLabel", "Sua resposta diplomática com transparência:",
                                                "choices", List.of(
                                                        mapOf("label", "I completely understand how valuable that is for the board. To be transparent, squeezing it in creates a trade-off with security QA — could we do a phased rollout instead?", "correct", true, "feedback", "Negociação de nível C-suite! Empatia, transparência e solução construtiva."),
                                                        mapOf("label", "Impossible! You didn't ask for this last month.", "correct", false, "feedback", "Tom confrontador que desgasta o relacionamento comercial."),
                                                        mapOf("label", "Sure, we'll skip all testing and hope nothing breaks.", "correct", false, "feedback", "Ceder sem proteger qualidade gera crises graves em produção.")
                                                )
                                        ),
                                        mapOf(
                                                "partnerLine", "Fair enough — security matters to us too. How quickly could Phase Two land if we go live on Monday with CSV?",
                                                "promptLabel", "Seu compromisso claro de entrega:",
                                                "choices", List.of(
                                                        mapOf("label", "We can lock in Wednesday afternoon for the automated PDF module without compromising quality, and I'll send a written recap right after this call.", "correct", true, "feedback", "Impecável! Prazo claro, garantia de qualidade e formalização imediata."),
                                                        mapOf("label", "Probably sometime next month if we have time.", "correct", false, "feedback", "Vago demais — o cliente precisa de previsibilidade concreta."),
                                                        mapOf("label", "Just use Excel forever, PDF is overrated.", "correct", false, "feedback", "Desconsidera a necessidade legítima do cliente.")
                                                )
                                        )
                                )
                        )),
                step(lesson, StepType.PRODUCTION, 8, "Produção Ativa Avaliada pelo LIE",
                        "Redija sua resposta executiva ao cliente negociando o pedido de última hora com empatia, trade-off e proposta faseada.",
                        mapOf(
                                "rubricPrompt", "Um cliente pediu uma nova feature a 3 dias do lançamento. Redija uma resposta executiva em inglês (3 a 4 frases) que: (1) valide a importância do pedido, (2) explique o trade-off com transparência ('transparent' / 'trade-off' / 'quality') e (3) proponha um lançamento faseado ('phased rollout' / 'Phase Two' / 'options').",
                                "placeholder", "Ex: I completely understand how important this feature is for Monday's launch. To be fully transparent, squeezing it in now creates a trade-off with our QA sign-off. What I propose is a phased rollout so we launch on time without compromising quality.",
                                "criteriaHint", "Critérios LIE: Validação empática, transparência de trade-off/qualidade e alternativa concreta (phased rollout / options).",
                                "intentKeywords", List.of("understand", "valuable", "important", "priority", "monday", "launch", "deadline", "scope", "timeline"),
                                "accuracyKeywords", List.of("transparent", "trade-off", "tradeoff", "quality", "qa", "risk", "testing", "compromis"),
                                "pragmaticKeywords", List.of("phased", "phase two", "phase 2", "propose", "option", "options", "follow up", "without compromising"),
                                "successComment", "Negociação executiva impecável! Você equilibrou empatia comercial, transparência de risco e proposta construtiva de alto nível.",
                                "partialComment", "Boa resposta aprovada! Para nota máxima, nomeie explicitamente o 'trade-off' ou proponha um 'phased rollout'.",
                                "retryComment", "Sua resposta precisa combinar 3 pilares: validar a urgência do cliente, explicar o impacto na qualidade/prazo e propor uma alternativa faseada."
                        ))
        );
    }

    // =========================================================================
    // B2 LESSON 5 (NEW): CROSS-CULTURAL NUANCES: READING BETWEEN THE LINES
    // =========================================================================
    private static List<LessonStep> buildCrossCulturalSteps(Lesson lesson) {
        return List.of(
                step(lesson, StepType.INPUT_READING, 1, "Cenário & Metas Comunicativas",
                        "Você participa de um comitê com executivos de Londres e Nova York e precisa ler nas entrelinhas o que cada cultura realmente quer dizer.",
                        mapOf(
                                "paragraphs", List.of(
                                        "Falar inglês no nível B2+ não é apenas gramática — é inteligência pragmática intercultural! Quando um diretor britânico diz 'That's a rather bold proposal' ou 'With the greatest respect, I'm a tiny bit concerned', ele provavelmente está levantando um sinal vermelho sério. Já um parceiro americano tende a ser bem mais direto ('Let's push back on this').",
                                        "Nesta lição de 25 minutos, você aprenderá a decodificar o understatement britânico, calibrar seu próprio nível de franqueza e fazer perguntas de verificação para nunca perder o subtexto real de uma reunião global."
                                ),
                                "goals", List.of(
                                        "Decodificar sinais de alerta no understatement britânico ('a bit concerning', 'with the greatest respect', 'quite challenging').",
                                        "Navegar a franqueza direta norte-americana sem interpretá-la erroneamente como hostilidade pessoal.",
                                        "Usar perguntas de checagem diplomática ('Just to make sure we're aligned...', 'Could you unpack your concern?').",
                                        "Mediar uma conversa intercultural real de 2 turnos com maestria pragmática."
                                )
                        )),
                step(lesson, StepType.INPUT_LISTENING, 2, "Listening Ativo (Global)",
                        "Oliver (London): With the greatest respect, the proposed launch timeline feels a tiny bit ambitious, and I'm mildly concerned about legal sign-off. Rachel (New York): Appreciate the flag, Oliver — just to make sure I'm reading you right, are you saying legal won't clear us by Friday? Oliver: Quite possibly, yes. I'd hate for us to overlook compliance. Rachel: Got it — let's pull legal into a quick huddle today so we get a hard yes or no before committing.",
                        mapOf(
                                "lines", List.of(
                                        mapOf("speaker", "Oliver (London)", "text", "With the greatest respect, the proposed launch timeline feels a tiny bit ambitious, and I'm mildly concerned about legal sign-off."),
                                        mapOf("speaker", "Rachel (New York)", "text", "Appreciate the flag, Oliver — just to make sure I'm reading you right, are you saying legal won't clear us by Friday?"),
                                        mapOf("speaker", "Oliver (London)", "text", "Quite possibly, yes. I'd hate for us to overlook compliance."),
                                        mapOf("speaker", "Rachel (New York)", "text", "Got it — let's pull legal into a quick huddle today so we get a hard yes or no before committing.")
                                ),
                                "highlights", List.of(
                                        mapOf("expr", "With the greatest respect", "trans", "Com todo respeito (alerta: forte discordância!)", "ctx", "With the greatest respect, that timeline feels unrealistic."),
                                        mapOf("expr", "a tiny bit ambitious", "trans", "understatement britânico para 'irreal / arriscado demais'", "ctx", "The schedule looks a tiny bit ambitious."),
                                        mapOf("expr", "just to make sure I'm reading you right", "trans", "só para garantir que estou captando seu ponto", "ctx", "Just to make sure I'm reading you right, are you flagging a blocker?"),
                                        mapOf("expr", "unpack your concern", "trans", "detalhar / explorar sua preocupação", "ctx", "Could you unpack your main concern about compliance?")
                                )
                        )),
                step(lesson, StepType.COMPREHENSION, 3, "Compreensão Situacional",
                        "Decodifique o subtexto cultural e a habilidade de mediação no diálogo.",
                        mapOf("questions", List.of(
                                mapOf("id", 1, "prompt", "1. O que Oliver (Londres) realmente quis sinalizar ao dizer 'feels a tiny bit ambitious, and I'm mildly concerned'?", "options", List.of(
                                        mapOf("text", "Que o prazo é seriamente arriscado e há grande chance de o jurídico barrar o lançamento.", "correct", true, "explanation", "Exato! No inglês britânico corporativo, 'a tiny bit ambitious' e 'mildly concerned' sinalizam um risco real e grave."),
                                        mapOf("text", "Que ele adorou o prazo e não tem nenhuma objeção relevante.", "correct", false, "explanation", "Armadilha cultural! Tomar understatement britânico ao pé da letra leva a surpresas caras."),
                                        mapOf("text", "Que ele quer adiantar o lançamento para amanhã.", "correct", false, "explanation", "Incorreto: Ele alerta que o prazo já está apertado demais.")
                                )),
                                mapOf("id", 2, "prompt", "2. Que técnica inteligente Rachel (Nova York) usou para traduzir o subtexto em clareza objetiva?", "options", List.of(
                                        mapOf("text", "Validou o alerta ('Appreciate the flag') e parafraseou diretamente ('just to make sure I'm reading you right, are you saying...?').", "correct", true, "explanation", "Brilhante! Essa pergunta ponte remove ambiguidade sem desrespeitar o estilo indireto de Oliver."),
                                        mapOf("text", "Ignorou o comentário de Oliver porque pareceu pequeno.", "correct", false, "explanation", "Incorreto: Ela captou o sinal imediatamente e agiu."),
                                        mapOf("text", "Disse que o estilo britânico é confuso demais.", "correct", false, "explanation", "Incorreto: Ela usou inteligência intercultural exemplar.")
                                )),
                                mapOf("id", 3, "prompt", "3. O que significa 'get a hard yes or no before committing'?", "options", List.of(
                                        mapOf("text", "Obter uma resposta definitiva e inequívoca (sim ou não) antes de assumir o compromisso.", "correct", true, "explanation", "Perfeito! 'Hard yes or no' é expressão executiva muito usada nos EUA para eliminar zonas cinzentas."),
                                        mapOf("text", "Forçar o jurídico a dizer sim à força.", "correct", false, "explanation", "Incorreto: Significa buscar clareza definitiva, seja positiva ou negativa."),
                                        mapOf("text", "Escrever um contrato muito difícil de ler.", "correct", false, "explanation", "Incorreto: 'Hard' aqui significa firme/definitivo.")
                                ))
                        ))),
                step(lesson, StepType.CHUNKS, 4, "Laboratório de Chunks & FSRS",
                        "Salve os 5 chunks de inteligência intercultural B2+ no FSRS v4.",
                        mapOf("chunks", List.of(
                                mapOf("id", "b2l5c1", "expression", "Just to make sure I'm reading you right", "translation", "Só para garantir que estou te entendendo bem", "context", "Just to make sure I'm reading you right, are you suggesting we postpone launch?", "phoneticTip", "Ponte de ouro entre culturas de alto contexto (UK/Ásia) e baixo contexto (EUA)"),
                                mapOf("id", "b2l5c2", "expression", "Appreciate the flag", "translation", "Obrigado por levantar esse alerta / sinalizar isso", "context", "Appreciate the flag, Oliver — let's check with legal today.", "phoneticTip", "Valoriza quem aponta riscos cedo"),
                                mapOf("id", "b2l5c3", "expression", "unpack that concern", "translation", "detalhar / destrinchar essa preocupação", "context", "Could you help us unpack that compliance concern?", "phoneticTip", "Verbo 'unpack' = abrir um assunto complexo em partes claras"),
                                mapOf("id", "b2l5c4", "expression", "a bit ambitious / mildly concerned", "translation", "understatement para 'muito arriscado / seriamente preocupado'", "context", "When a British stakeholder says 'mildly concerned', treat it as a real risk!", "phoneticTip", "Saiba reconhecer o subtexto para reagir na hora certa"),
                                mapOf("id", "b2l5c5", "expression", "get a hard yes or no", "translation", "obter uma confirmação definitiva (sim ou não)", "context", "Let's sync with finance so we get a hard yes or no by Thursday.", "phoneticTip", "Transforma conversas vagas em decisões executivas")
                        ))),
                step(lesson, StepType.LISTENING_BLANKS, 5, "Treino Auditivo Lacunado",
                        "Ouça as nuances interculturais e preencha a palavra exata.",
                        mapOf("blanks", List.of(
                                mapOf("id", 1, "audioText", "Just to make sure I am reading you right, are you flagging a blocker?", "maskedSentence", "Just to make sure I am ________ you right, are you flagging a blocker?", "missingWord", "reading", "hint", "Verbo que significa 'interpretar / ler nas entrelinhas' alguém", "options", List.of("reading", "writing", "reaching", "leading")),
                                mapOf("id", 2, "audioText", "Let us get a hard yes or no before committing.", "maskedSentence", "Let's get a ________ yes or no before committing.", "missingWord", "hard", "hint", "Adjetivo que significa 'definitivo / firme' antes de 'yes or no'", "options", List.of("hard", "heavy", "high", "harsh"))
                        ))),
                step(lesson, StepType.PRACTICE, 6, "Prática de Decodificação Intercultural",
                        "Interprete corretamente os sinais culturais e responda com inteligência executiva.",
                        mapOf("scenarios", List.of(
                                mapOf("id", 1, "title", "Cenário 1: Decodificando um cliente britânico", "instruction", "Um diretor em Londres diz: 'That's a very interesting approach, though I have a few minor reservations about the budget.' Como você responde?", "options", List.of(
                                        mapOf("text", "Appreciate you sharing that — could you help us unpack your main budget reservations so we can address them head-on?", "correct", true, "explanation", "Perfeito! Você leu o subtexto ('minor reservations' = objeção séria) e abriu espaço seguro para resolvê-la."),
                                        mapOf("text", "Awesome! Since they are just minor, let's sign the contract right now.", "correct", false, "explanation", "Erro intercultural grave: ignorar 'minor reservations' no UK costuma travar o negócio depois.")
                                )),
                                mapOf("id", 2, "title", "Cenário 2: Lidando com feedback super direto de um par americano", "instruction", "Um colega de Nova York diz: 'Honestly, this pricing model doesn't hold up — we need to rethink tier two.' Como reagir com maturidade?", "options", List.of(
                                        mapOf("text", "Appreciate the directness! Just to make sure I'm reading you right, is the main gap the margin on tier two or the positioning?", "correct", true, "explanation", "Brilhante! Não levou para o pessoal e converteu a franqueza direta em diagnóstico preciso."),
                                        mapOf("text", "Why are you being so rude and attacking me personally?", "correct", false, "explanation", "Na cultura corporativa americana, franqueza sobre ideias raramente é ataque pessoal.")
                                )),
                                mapOf("id", 3, "title", "Cenário 3: Fechando alinhamento entre equipes globais", "instruction", "A reunião teve opiniões sutis demais e você precisa garantir decisão clara antes de encerrar:", "options", List.of(
                                        mapOf("text", "Before we wrap up, let's confirm we're all aligned on the Thursday checkpoint so we get a hard yes or no on launch.", "correct", true, "explanation", "Impecável! Clareza diplomática que funciona em qualquer fuso horário."),
                                        mapOf("text", "Okay, everyone probably agrees, see you next week.", "correct", false, "explanation", "Sair sem checar alinhamento explícito é a causa nº 1 de retrabalho em times globais.")
                                ))
                        ))),
                step(lesson, StepType.ROLEPLAY, 7, "Simulação Ativa: Comitê Londres–Nova York",
                        "Medie um alinhamento intercultural em 2 turnos de alto nível.",
                        mapOf(
                                "partnerName", "Oliver (Managing Director, London)",
                                "turns", List.of(
                                        mapOf(
                                                "partnerLine", "With the greatest respect, the proposed launch date feels a tiny bit optimistic — I'm mildly concerned compliance hasn't signed off yet.",
                                                "promptLabel", "Valide o alerta e cheque o subtexto real com tato:",
                                                "choices", List.of(
                                                        mapOf("label", "Appreciate the flag, Oliver. Just to make sure I'm reading you right, do you see a realistic risk that compliance won't clear us in time?", "correct", true, "feedback", "Maestria intercultural! Você captou o alerta sério sob o understatement e perguntou com elegância."),
                                                        mapOf("label", "Great, so you're only mildly concerned! Let's launch as planned.", "correct", false, "feedback", "Cuidado: 'mildly concerned' no UK quase sempre significa uma objeção crítica!"),
                                                        mapOf("label", "Why don't you just say no directly?", "correct", false, "feedback", "Questionar o estilo cultural do interlocutor gera atrito imediato.")
                                                )
                                        ),
                                        mapOf(
                                                "partnerLine", "Precisely — I'd hate for us to expose the firm to unnecessary risk. Perhaps we could revisit the timeline once legal weighs in?",
                                                "promptLabel", "Proponha uma ação objetiva para obter decisão clara:",
                                                "choices", List.of(
                                                        mapOf("label", "Makes complete sense. Let's pull legal into a quick huddle today to unpack any open items and get a hard yes or no before committing to the date.", "correct", true, "feedback", "Excelente mediação B2/C1! Uniu o cuidado britânico com a objetividade decisória."),
                                                        mapOf("label", "Maybe someday legal will email us back.", "correct", false, "feedback", "Faltou proatividade para destravar a decisão."),
                                                        mapOf("label", "Compliance always slows everything down, let's skip them.", "correct", false, "feedback", "Desrespeita a preocupação legítima de governança levantada pelo diretor.")
                                                )
                                        )
                                )
                        )),
                step(lesson, StepType.PRODUCTION, 8, "Produção Ativa Avaliada pelo LIE",
                        "Escreva 3 a 4 frases respondendo a um diretor britânico que disse 'I have a few minor reservations', validando o alerta, checando o subtexto e propondo próximo passo claro.",
                        mapOf(
                                "rubricPrompt", "Um executivo britânico disse na call: 'That's a rather bold proposal, though I have a few minor reservations about the timeline.' Escreva 3 a 4 frases em inglês: (1) agradeça o alerta ('Appreciate the flag' / 'Thank you for raising'), (2) verifique o subtexto com tato ('Just to make sure I'm reading you right' / 'unpack your reservations') e (3) proponha uma ação para alinhar com clareza ('hard yes or no' / 'aligned').",
                                "placeholder", "Ex: Appreciate the flag! Just to make sure I'm reading you right, are your main reservations around legal sign-off or team capacity? I'd love to unpack those concerns together today so we're fully aligned and can get a hard yes or no before committing to Friday.",
                                "criteriaHint", "Critérios LIE: Validação ('appreciate the flag'), checagem de subtexto ('reading you right' / 'unpack') e fechamento objetivo ('aligned' / 'hard yes or no').",
                                "intentKeywords", List.of("reservations", "concern", "concerns", "timeline", "risk", "legal", "compliance", "proposal", "deadline"),
                                "accuracyKeywords", List.of("reading you right", "unpack", "appreciate the flag", "aligned", "hard yes or no", "make sure"),
                                "pragmaticKeywords", List.of("appreciate", "thank", "together", "before committing", "makes sense", "flag"),
                                "successComment", "Domínio pragmático B2/C1 excepcional! Você decodificou o subtexto cultural e conduziu o alinhamento com diplomacia e precisão.",
                                "partialComment", "Boa resposta aprovada! Para nota máxima, use 'Just to make sure I'm reading you right' ou 'unpack those concerns' e proponha um alinhamento concreto.",
                                "retryComment", "Combine 3 movimentos: agradeça o alerta ('Appreciate the flag'), peça para esclarecer o subtexto ('reading you right' / 'unpack') e proponha um passo objetivo ('aligned' / 'hard yes or no')."
                        ))
        );
    }
}
