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
 * Complete CEFR B1 course seed: 5 independent-user autonomy lessons with 8 pedagogical cycles each.
 * Bridges the A2 -> B2 gap with travel problem-solving, housing, opinions, universal job interviews,
 * and Brazilian Portuguese false friends.
 */
public final class B1CurriculumContent {

    private B1CurriculumContent() {
    }

    public static CourseSeed buildCourse() {
        return new CourseSeed(
                CefrLevel.B1,
                "Independent Communication & Real-World Autonomy",
                "Conquiste independência real em inglês: resolva crises de viagem, negocie aluguel e manutenção, defenda opiniões com educação, brilhe em entrevistas e desarme falsos cognatos brasileiros.",
                3,
                List.of(
                        new ModuleSeed(
                                "Travel Crises & Living Abroad",
                                "Lide com imprevistos reais sem perder a compostura: voos cancelados, reembolsos, aluguel de imóveis e solicitações de reparo.",
                                1,
                                List.of(
                                        new LessonSeed(
                                                "Flight Cancelled: Handling Travel Disruptions",
                                                "Seu voo de conexão foi cancelado devido ao mau tempo. Solicite remarcação prioritária, voucher de alimentação e hospedagem com firmeza e cortesia.",
                                                20,
                                                1,
                                                B1CurriculumContent::buildFlightCancelledSteps
                                        ),
                                        new LessonSeed(
                                                "Renting an Apartment & Reporting Maintenance Issues",
                                                "O aquecedor do seu apartamento alugado parou de funcionar no inverno. Comunique o problema ao proprietário/imobiliária e negocie prazo de reparo.",
                                                20,
                                                2,
                                                B1CurriculumContent::buildApartmentSteps
                                        )
                                )
                        ),
                        new ModuleSeed(
                                "Opinions, Interviews & L1 Precision",
                                "Expresse pontos de vista articulados, narre sua experiência profissional com Present Perfect vs Past Simple e elimine falsos amigos clássicos.",
                                2,
                                List.of(
                                        new LessonSeed(
                                                "Sharing Opinions & Disagreeing Politely",
                                                "Em uma conversa sobre trabalho remoto e cultura digital, defenda seu ponto de vista, valide argumentos opostos e discorde sem gerar atrito.",
                                                20,
                                                1,
                                                B1CurriculumContent::buildOpinionsSteps
                                        ),
                                        new LessonSeed(
                                                "Job Interview: Talking About Your Experience",
                                                "Prepare-se para entrevistas internacionais em qualquer área: domine Present Perfect para trajetória atual vs Past Simple para projetos concluídos.",
                                                20,
                                                2,
                                                B1CurriculumContent::buildInterviewSteps
                                        ),
                                        new LessonSeed(
                                                "False Friends & Brazilian L1 Traps in Conversation",
                                                "Desarme os 7 falsos cognatos que mais causam mal-entendidos reais: actually, pretend, attend, parents, push, intend e support.",
                                                20,
                                                3,
                                                B1CurriculumContent::buildFalseFriendsSteps
                                        )
                                )
                        )
                )
        );
    }

    // =========================================================================
    // B1 LESSON 1: FLIGHT CANCELLED: HANDLING TRAVEL DISRUPTIONS
    // =========================================================================
    private static List<LessonStep> buildFlightCancelledSteps(Lesson lesson) {
        return List.of(
                step(lesson, StepType.INPUT_READING, 1, "Cenário & Metas Comunicativas",
                        "Você está no aeroporto de Heathrow e seu voo de conexão foi cancelado inesperadamente.",
                        mapOf(
                                "paragraphs", List.of(
                                        "Quando um voo é cancelado, passageiros que perdem a paciência geralmente recebem menos ajuda; quem combina calma, vocabulário preciso ('rebook', 'next available flight', 'meal voucher', 'overnight accommodation') e pedidos claros resolve o problema muito mais rápido.",
                                        "Nesta lição B1 de 20 minutos, você aprenderá a defender seus direitos de passageiro em inglês com assertividade elegante."
                                ),
                                "goals", List.of(
                                        "Pedir remarcação imediata usando 'Could you rebook me on the next available flight?'.",
                                        "Checar se sua bagagem despachada será transferida automaticamente ('checked luggage').",
                                        "Solicitar assistência de alimentação ou hotel ('meal voucher', 'overnight accommodation').",
                                        "Conduzir uma negociação calma de 2 turnos no balcão da companhia aérea."
                                )
                        )),
                step(lesson, StepType.INPUT_LISTENING, 2, "Listening Ativo (Global)",
                        "Passenger: Excuse me, my connecting flight to Lisbon was just cancelled. Could you rebook me on the next available flight? Agent: Let me check your booking reference. The next direct flight isn't until tomorrow morning at eight, or there's a seat via Madrid tonight at nine. Passenger: I'd prefer the flight via Madrid tonight if my checked luggage can make the connection. Also, am I eligible for a meal voucher during the wait? Agent: Yes, your bag will be transferred automatically, and here's a fifteen-pound meal voucher for the terminal.",
                        mapOf(
                                "lines", List.of(
                                        mapOf("speaker", "Passenger", "text", "Excuse me, my connecting flight to Lisbon was just cancelled. Could you rebook me on the next available flight?"),
                                        mapOf("speaker", "Agent", "text", "Let me check your booking reference. The next direct flight isn't until tomorrow morning at eight, or there's a seat via Madrid tonight at nine."),
                                        mapOf("speaker", "Passenger", "text", "I'd prefer the flight via Madrid tonight if my checked luggage can make the connection. Also, am I eligible for a meal voucher during the wait?"),
                                        mapOf("speaker", "Agent", "text", "Yes, your bag will be transferred automatically, and here's a £15 meal voucher for the terminal.")
                                ),
                                "highlights", List.of(
                                        mapOf("expr", "rebook me on", "trans", "me realocar / remarcar no voo", "ctx", "Could you rebook me on the next available flight?"),
                                        mapOf("expr", "booking reference", "trans", "código localizador da reserva", "ctx", "Let me check your booking reference."),
                                        mapOf("expr", "checked luggage", "trans", "bagagem despachada", "ctx", "Will my checked luggage be transferred automatically?"),
                                        mapOf("expr", "eligible for a meal voucher", "trans", "ter direito a um vale-refeição", "ctx", "Am I eligible for a meal voucher during the wait?")
                                )
                        )),
                step(lesson, StepType.COMPREHENSION, 3, "Compreensão Situacional",
                        "Verifique sua leitura das opções de voo e assistência ao passageiro.",
                        mapOf("questions", List.of(
                                mapOf("id", 1, "prompt", "1. Quais duas alternativas o atendente ofereceu ao passageiro?", "options", List.of(
                                        mapOf("text", "Voo direto amanhã às 8h ou voo com escala em Madrid hoje às 21h.", "correct", true, "explanation", "Correto! 'direct flight tomorrow morning at eight, or a seat via Madrid tonight at nine'."),
                                        mapOf("text", "Voltar para casa de trem ou esperar uma semana.", "correct", false, "explanation", "Incorreto: Ambas as opções são voos entre hoje à noite e amanhã de manhã."),
                                        mapOf("text", "Apenas reembolso em dinheiro sem nenhum voo.", "correct", false, "explanation", "Incorreto: Ele ofereceu remarcação em dois voos.")
                                )),
                                mapOf("id", 2, "prompt", "2. Qual condição o passageiro colocou para escolher o voo via Madrid?", "options", List.of(
                                        mapOf("text", "Que sua bagagem despachada conseguisse fazer a conexão ('make the connection').", "correct", true, "explanation", "Exato! Verificar se a mala acompanha a remarcação evita extravios."),
                                        mapOf("text", "Que o assento fosse na primeira classe.", "correct", false, "explanation", "Incorreto: Ele não pediu upgrade de cabine."),
                                        mapOf("text", "Que o voo saísse antes do meio-dia.", "correct", false, "explanation", "Incorreto: O voo via Madrid sai às 21h.")
                                )),
                                mapOf("id", 3, "prompt", "3. O que o passageiro recebeu ao perguntar 'Am I eligible for a meal voucher?'?", "options", List.of(
                                        mapOf("text", "Um vale-refeição de £15 para usar no terminal durante a espera.", "correct", true, "explanation", "Perfeito! Perguntar com 'Am I eligible for...?' soa profissional e assertivo."),
                                        mapOf("text", "Uma recusa educada porque não havia atraso.", "correct", false, "explanation", "Incorreto: O atendente entregou o voucher de £15 imediatamente."),
                                        mapOf("text", "Uma multa por remarcar a passagem.", "correct", false, "explanation", "Incorreto: O cancelamento foi da companhia aérea.")
                                ))
                        ))),
                step(lesson, StepType.CHUNKS, 4, "Laboratório de Chunks & FSRS",
                        "Salve os 5 chunks de sobrevivência aeroportuária B1 no FSRS v4.",
                        mapOf("chunks", List.of(
                                mapOf("id", "b1l1c1", "expression", "rebook me on the next available flight", "translation", "me realocar no próximo voo disponível", "context", "My flight was cancelled — could you rebook me on the next available flight?", "phoneticTip", "Verbo exato da aviação: 'rebook' (muito mais natural que 'change my plane')"),
                                mapOf("id", "b1l1c2", "expression", "booking reference", "translation", "código localizador da reserva", "context", "Here's my passport and my booking reference.", "phoneticTip", "Também chamado de 'confirmation number' nos EUA"),
                                mapOf("id", "b1l1c3", "expression", "make the connection", "translation", "conseguir pegar a conexão a tempo", "context", "Do we have enough time to make the connection?", "phoneticTip", "Usado tanto para pessoas quanto para bagagens despachadas"),
                                mapOf("id", "b1l1c4", "expression", "Am I eligible for...?", "translation", "Eu tenho direito a / sou elegível para...?", "context", "Since the delay is over four hours, am I eligible for a meal voucher?", "phoneticTip", "Fórmula diplomática e firme para reivindicar direitos sem agressividade"),
                                mapOf("id", "b1l1c5", "expression", "overnight accommodation", "translation", "hospedagem / pernoite em hotel", "context", "If the next flight is tomorrow, does the airline cover overnight accommodation?", "phoneticTip", "Chunk indispensável para cancelamentos noturnos")
                        ))),
                step(lesson, StepType.LISTENING_BLANKS, 5, "Treino Auditivo Lacunado",
                        "Ouça as falas no aeroporto e complete as palavras-chave.",
                        mapOf("blanks", List.of(
                                mapOf("id", 1, "audioText", "Could you rebook me on the next available flight?", "maskedSentence", "Could you ________ me on the next available flight?", "missingWord", "rebook", "hint", "Verbo que significa 'remarcar / realocar' passagem", "options", List.of("rebook", "return", "replace", "remove")),
                                mapOf("id", 2, "audioText", "Am I eligible for a meal voucher during the wait?", "maskedSentence", "Am I ________ for a meal voucher during the wait?", "missingWord", "eligible", "hint", "Adjetivo formal para 'ter direito / ser elegível'", "options", List.of("eligible", "available", "possible", "capable"))
                        ))),
                step(lesson, StepType.PRACTICE, 6, "Prática de Assertividade Calma",
                        "Escolha a formulação mais eficaz para resolver problemas no balcão da companhia aérea.",
                        mapOf("scenarios", List.of(
                                mapOf("id", 1, "title", "Cenário 1: Solicitando hospedagem em cancelamento noturno", "instruction", "O próximo voo só sai amanhã às 7h. Como solicitar o hotel da companhia?", "options", List.of(
                                        mapOf("text", "Since the next flight isn't until tomorrow morning, am I eligible for overnight accommodation and a meal voucher?", "correct", true, "explanation", "Excelente! Firme, objetivo e baseado em fatos ('Since...')."),
                                        mapOf("text", "You ruined my trip! Pay my hotel right now!", "correct", false, "explanation", "Inadequado: Confrontar o atendente dificulta receber a melhor solução disponível.")
                                )),
                                mapOf("id", 2, "title", "Cenário 2: Verificando sua bagagem despachada", "instruction", "Você aceitou um voo alternativo e quer confirmar o destino da sua mala:", "options", List.of(
                                        mapOf("text", "Will my checked luggage be transferred automatically, or do I need to collect and re-check it?", "correct", true, "explanation", "Perfeito! Pergunta completa e cirúrgica que evita dores de cabeça."),
                                        mapOf("text", "Where is my bag going? Don't lose it!", "correct", false, "explanation", "Inadequado: Impreciso e defensivo.")
                                )),
                                mapOf("id", 3, "title", "Cenário 3: Pedindo comprovante de atraso para seguro viagem", "instruction", "Você precisa de uma declaração oficial do cancelamento:", "options", List.of(
                                        mapOf("text", "Could I also get a written confirmation of the cancellation for my travel insurance?", "correct", true, "explanation", "Brilhante! Muito útil na vida real e super bem articulado."),
                                        mapOf("text", "Write paper saying plane broke.", "correct", false, "explanation", "Inadequado: Telegráfico e informal demais.")
                                ))
                        ))),
                step(lesson, StepType.ROLEPLAY, 7, "Simulação Ativa no Balcão da Companhia Aérea",
                        "Negocie sua remarcação e assistência em 2 turnos reais.",
                        mapOf(
                                "partnerName", "Airline Customer Agent",
                                "turns", List.of(
                                        mapOf(
                                                "partnerLine", "I'm very sorry for the inconvenience — flight 412 has been cancelled due to weather. How can I assist you?",
                                                "promptLabel", "Peça remarcação no próximo voo e informe sua preferência:",
                                                "choices", List.of(
                                                        mapOf("label", "Thank you. Here is my booking reference — could you rebook me on the next available flight tonight, even with a connection?", "correct", true, "feedback", "Assertividade exemplar! Claro, calmo e orientado à solução."),
                                                        mapOf("label", "This company is terrible, give me another airplane!", "correct", false, "feedback", "Perder a calma no balcão raramente ajuda — use 'Could you rebook me on...'."),
                                                        mapOf("label", "Okay, I'll sleep on the airport floor.", "correct", false, "feedback", "Você tem direito a remarcação e assistência — peça com clareza!")
                                                )
                                        ),
                                        mapOf(
                                                "partnerLine", "I've found a seat via Madrid departing in four hours. Is there anything else I can check for you?",
                                                "promptLabel", "Confirme bagagem despachada e pergunte sobre voucher:",
                                                "choices", List.of(
                                                        mapOf("label", "That works! Will my checked luggage be transferred automatically, and am I eligible for a meal voucher during the wait?", "correct", true, "feedback", "Perfeito! Você garantiu mala + alimentação com elegância de viajante B1+."),
                                                        mapOf("label", "Give me food money and don't lose my suitcase.", "correct", false, "feedback", "Prefira 'Am I eligible for a meal voucher?' e 'transferred automatically'."),
                                                        mapOf("label", "No, I have no questions at all.", "correct", false, "feedback", "Em conexões remarcadas, sempre confirme bagagem e voucher!")
                                                )
                                        )
                                )
                        )),
                step(lesson, StepType.PRODUCTION, 8, "Produção Ativa Avaliada pelo LIE",
                        "Escreva 3 frases pedindo remarcação após cancelamento, verificando a bagagem despachada e perguntando sobre voucher ou hotel.",
                        mapOf(
                                "rubricPrompt", "Seu voo foi cancelado e o próximo só sai amanhã cedo. Redija 3 frases em inglês para o atendente: (1) peça para ser remarcado ('rebook me on the next available flight'), (2) verifique sua bagagem despachada ('checked luggage') e (3) pergunte com elegância se tem direito a hotel ou vale-refeição ('Am I eligible for...').",
                                "placeholder", "Ex: Excuse me, my flight was cancelled. Could you rebook me on the next available flight? Will my checked luggage be transferred automatically, and am I eligible for overnight accommodation and a meal voucher?",
                                "criteriaHint", "Critérios LIE: Pedido de remarcação ('rebook'), checagem de bagagem ('luggage/bag') e direito a assistência ('eligible / voucher / accommodation').",
                                "intentKeywords", List.of("cancelled", "canceled", "flight", "luggage", "bag", "hotel", "accommodation", "voucher", "meal"),
                                "accuracyKeywords", List.of("rebook", "next available", "eligible", "transferred", "automatically"),
                                "pragmaticKeywords", List.of("excuse me", "could you", "please", "thank", "would it"),
                                "successComment", "Excelente postura B1! Você conduziu uma crise real de viagem com calma, vocabulário técnico exato e firmeza polida.",
                                "partialComment", "Boa produção aprovada! Para nota máxima, use explicitamente 'rebook' e 'Am I eligible for...'.",
                                "retryComment", "Combine os 3 elementos: peça para 'rebook' no próximo voo, pergunte sobre 'checked luggage' e use 'Am I eligible for a meal voucher / accommodation?'."
                        ))
        );
    }

    // =========================================================================
    // B1 LESSON 2: RENTING AN APARTMENT & REPORTING MAINTENANCE ISSUES
    // =========================================================================
    private static List<LessonStep> buildApartmentSteps(Lesson lesson) {
        return List.of(
                step(lesson, StepType.INPUT_READING, 1, "Cenário & Metas Comunicativas",
                        "Você alugou um apartamento no exterior e o aquecedor parou de funcionar justamente numa semana fria.",
                        mapOf(
                                "paragraphs", List.of(
                                        "Morar fora (ou ficar em aluguel de temporada) exige saber relatar problemas de manutenção com clareza: vazamentos ('leak'), aquecimento ('heating'), contrato ('lease') e caução ('security deposit'). Saber ser firme sem ser rude acelera o atendimento do proprietário (landlord).",
                                        "Nesta aula B1 de 20 minutos, você aprenderá a relatar defeitos, descrever desde quando ocorrem e combinar um horário concreto para o técnico."
                                ),
                                "goals", List.of(
                                        "Relatar falhas domésticas com naturalidade ('the heating has stopped working', 'there's a leak under the sink').",
                                        "Negociar urgência e agendamento ('Could you send a technician as soon as possible?').",
                                        "Usar vocabulário preciso de moradia: 'landlord', 'lease', 'utilities', 'maintenance'.",
                                        "Conduzir uma ligação objetiva de 2 turnos com o proprietário ou imobiliária."
                                )
                        )),
                step(lesson, StepType.INPUT_LISTENING, 2, "Listening Ativo (Global)",
                        "Tenant: Hi David, this is Clara from Apartment 3C. I'm calling because the heating has stopped working since last night, and there's also a small leak under the kitchen sink. Landlord: Oh, I'm sorry about that, Clara. Have you checked the thermostat battery? Tenant: Yes, I already replaced it, so I think it's a boiler issue. Given how cold it is this week, could you arrange for a technician to come by tomorrow morning? Landlord: Absolutely — I'll schedule a plumber between nine and eleven AM and text you to confirm.",
                        mapOf(
                                "lines", List.of(
                                        mapOf("speaker", "Tenant", "text", "Hi David, this is Clara from Apartment 3C. I'm calling because the heating has stopped working since last night, and there's also a small leak under the kitchen sink."),
                                        mapOf("speaker", "Landlord", "text", "Oh, I'm sorry about that, Clara. Have you checked the thermostat battery?"),
                                        mapOf("speaker", "Tenant", "text", "Yes, I already replaced it, so I think it's a boiler issue. Given how cold it is this week, could you arrange for a technician to come by tomorrow morning?"),
                                        mapOf("speaker", "Landlord", "text", "Absolutely — I'll schedule a plumber between 9 and 11 AM and text you to confirm.")
                                ),
                                "highlights", List.of(
                                        mapOf("expr", "has stopped working", "trans", "parou de funcionar (efeito presente)", "ctx", "The heating has stopped working since last night."),
                                        mapOf("expr", "a small leak", "trans", "um pequeno vazamento", "ctx", "There's a small leak under the kitchen sink."),
                                        mapOf("expr", "arrange for a technician", "trans", "providenciar um técnico", "ctx", "Could you arrange for a technician to come by?"),
                                        mapOf("expr", "come by", "trans", "passar aqui / vir visitar", "ctx", "Can the plumber come by tomorrow morning?")
                                )
                        )),
                step(lesson, StepType.COMPREHENSION, 3, "Compreensão Situacional",
                        "Confirme os fatos relatados pela inquilina e o acordo feito.",
                        mapOf("questions", List.of(
                                mapOf("id", 1, "prompt", "1. Quais dois problemas Clara relatou ao proprietário?", "options", List.of(
                                        mapOf("text", "O aquecedor parou de funcionar desde a noite anterior e há um vazamento sob a pia da cozinha.", "correct", true, "explanation", "Correto! 'the heating has stopped working' + 'a small leak under the kitchen sink'."),
                                        mapOf("text", "A internet caiu e a chave da porta quebrou.", "correct", false, "explanation", "Incorreto: Os problemas são de aquecimento e encanamento."),
                                        mapOf("text", "O aluguel subiu sem aviso prévio.", "correct", false, "explanation", "Incorreto: A ligação é exclusivamente sobre manutenção urgente.")
                                )),
                                mapOf("id", 2, "prompt", "2. O que Clara já tentou fazer antes de ligar?", "options", List.of(
                                        mapOf("text", "Ela já trocou a bateria do termostato.", "correct", true, "explanation", "Exato! 'Yes, I already replaced it, so I think it's a boiler issue'."),
                                        mapOf("text", "Ela desmontou a caldeira sozinha.", "correct", false, "explanation", "Incorreto: Ela apenas checou e trocou a pilha do termostato."),
                                        mapOf("text", "Ela ainda não verificou nada.", "correct", false, "explanation", "Incorreto: Mostrar o que você já testou acelera o envio do técnico.")
                                )),
                                mapOf("id", 3, "prompt", "3. O que o proprietário se comprometeu a fazer?", "options", List.of(
                                        mapOf("text", "Agendar um encanador entre 9h e 11h da manhã seguinte e confirmar por mensagem.", "correct", true, "explanation", "Perfeito! 'schedule a plumber between 9 and 11 AM and text you to confirm'."),
                                        mapOf("text", "Enviar um novo contrato de aluguel.", "correct", false, "explanation", "Incorreto: Ele vai agendar o reparo."),
                                        mapOf("text", "Pedir que ela contrate e pague tudo sozinha.", "correct", false, "explanation", "Incorreto: Ele assumiu a responsabilidade imediatamente.")
                                ))
                        ))),
                step(lesson, StepType.CHUNKS, 4, "Laboratório de Chunks & FSRS",
                        "Salve os 5 chunks essenciais de moradia e manutenção no FSRS v4.",
                        mapOf("chunks", List.of(
                                mapOf("id", "b1l2c1", "expression", "has stopped working", "translation", "parou de funcionar (e continua parado)", "context", "The heating has stopped working since yesterday evening.", "phoneticTip", "Present Perfect destaca um problema recente que ainda afeta o presente"),
                                mapOf("id", "b1l2c2", "expression", "there's a leak under...", "translation", "há um vazamento embaixo de...", "context", "There's a leak under the bathroom sink.", "phoneticTip", "Atenção à pronúncia longa /liːk/ (diferente de 'lick')"),
                                mapOf("id", "b1l2c3", "expression", "arrange for a technician", "translation", "providenciar / agendar um técnico", "context", "Could you arrange for a technician to take a look?", "phoneticTip", "Muito mais educado e natural que 'Send someone now'"),
                                mapOf("id", "b1l2c4", "expression", "come by", "translation", "passar no local / dar uma passada", "context", "I'll be home if the plumber can come by between 9 and 11.", "phoneticTip", "Phrasal verb indispensável para visitas e entregas"),
                                mapOf("id", "b1l2c5", "expression", "utilities included", "translation", "contas de água/luz/gás incluídas", "context", "Before signing the lease, are utilities included in the rent?", "phoneticTip", "'Utilities' engloba água, eletricidade, aquecimento e às vezes internet")
                        ))),
                step(lesson, StepType.LISTENING_BLANKS, 5, "Treino Auditivo Lacunado",
                        "Ouça as falas da manutenção e preencha a palavra exata.",
                        mapOf("blanks", List.of(
                                mapOf("id", 1, "audioText", "There is a small leak under the kitchen sink.", "maskedSentence", "There is a small ________ under the kitchen sink.", "missingWord", "leak", "hint", "Substantivo para 'vazamento' de água", "options", List.of("leak", "lake", "lock", "lack")),
                                mapOf("id", 2, "audioText", "Could you arrange for a technician to come by tomorrow?", "maskedSentence", "Could you ________ for a technician to come by tomorrow?", "missingWord", "arrange", "hint", "Verbo formal/cordial para 'providenciar / organizar'", "options", List.of("arrange", "order", "force", "allow"))
                        ))),
                step(lesson, StepType.PRACTICE, 6, "Prática de Comunicação com Landlord",
                        "Selecione a abordagem mais clara e persuasiva para resolver problemas domésticos.",
                        mapOf("scenarios", List.of(
                                mapOf("id", 1, "title", "Cenário 1: Relatando urgência sem agressividade", "instruction", "O apartamento está sem água quente há 24 horas:", "options", List.of(
                                        mapOf("text", "Hi, we've had no hot water since yesterday. Could you arrange for a plumber to come by as soon as possible?", "correct", true, "explanation", "Excelente! Direto ao ponto, urgente e respeitoso."),
                                        mapOf("text", "No hot water here! Fix today or I don't pay rent!", "correct", false, "explanation", "Inadequado: Ameaçar imediatamente cria hostilidade antes mesmo de dar chance de solução.")
                                )),
                                mapOf("id", 2, "title", "Cenário 2: Perguntando sobre despesas antes de assinar o contrato", "instruction", "Você está visitando um apartamento para alugar e quer saber se água e luz estão no valor:", "options", List.of(
                                        mapOf("text", "Are utilities included in the monthly rent, and how much is the security deposit?", "correct", true, "explanation", "Perfeito! Usa exatamente os termos do mercado imobiliário ('utilities', 'security deposit')."),
                                        mapOf("text", "Water and light are inside the house price?", "correct", false, "explanation", "Tradução literal demais — use 'utilities included in the rent'.")
                                )),
                                mapOf("id", 3, "title", "Cenário 3: Combinando janela de horário", "instruction", "Você trabalha de casa na terça de manhã e pode receber o técnico:", "options", List.of(
                                        mapOf("text", "I'll be working from home on Tuesday morning, so anytime between 9 and 12 works great for me.", "correct", true, "explanation", "Impecável! Facilita a logística e evita desencontros."),
                                        mapOf("text", "Come Tuesday, maybe I am there.", "correct", false, "explanation", "Vago demais — técnicos precisam de uma janela confirmada.")
                                ))
                        ))),
                step(lesson, StepType.ROLEPLAY, 7, "Simulação Ativa com o Proprietário",
                        "Relate o problema de manutenção e agende o reparo em 2 turnos.",
                        mapOf(
                                "partnerName", "David (Landlord)",
                                "turns", List.of(
                                        mapOf(
                                                "partnerLine", "Hi! David speaking. Everything okay at Apartment 3C?",
                                                "promptLabel", "Relate o problema de aquecimento ou vazamento com clareza:",
                                                "choices", List.of(
                                                        mapOf("label", "Hi David! I'm calling because the heating has stopped working since last night, and there's a small leak under the sink.", "correct", true, "feedback", "Clareza impecável! Você comunicou os dois fatos de forma calma e precisa."),
                                                        mapOf("label", "Your house is broken and cold, fix it!", "correct", false, "feedback", "Tom acusatório — descreva o problema específico com 'has stopped working'."),
                                                        mapOf("label", "Everything is fine, just calling to say hi.", "correct", false, "feedback", "Você precisa reportar a falha de manutenção.")
                                                )
                                        ),
                                        mapOf(
                                                "partnerLine", "Thanks for letting me know right away. Would tomorrow morning between 9 and 11 work if I send a technician?",
                                                "promptLabel", "Confirme sua disponibilidade e peça confirmação por mensagem:",
                                                "choices", List.of(
                                                        mapOf("label", "Yes, 9 to 11 tomorrow morning works great! Could you please text me once the technician is confirmed?", "correct", true, "feedback", "Perfeito! Profissional, claro e garante previsibilidade."),
                                                        mapOf("label", "I don't know, just knock on the door any day.", "correct", false, "feedback", "Combine sempre uma janela concreta e peça confirmação."),
                                                        mapOf("label", "No, wait until next winter.", "correct", false, "feedback", "O problema precisa ser resolvido agora!")
                                                )
                                        )
                                )
                        )),
                step(lesson, StepType.PRODUCTION, 8, "Produção Ativa Avaliada pelo LIE",
                        "Redija uma mensagem de 3 frases para seu proprietário relatando um problema no apartamento e combinando um horário para o técnico.",
                        mapOf(
                                "rubricPrompt", "Escreva uma mensagem clara e polida (3 frases) para seu landlord relatando que algo parou de funcionar ('has stopped working') ou está vazando ('leak'), pedindo para providenciar um técnico ('arrange for a technician' / 'plumber') e informando o horário em que você estará em casa.",
                                "placeholder", "Ex: Hi David, the heating in Apartment 3C has stopped working since last night and there's a small leak under the kitchen sink. Could you arrange for a technician to come by tomorrow morning? I'll be home between 9 and 11 AM.",
                                "criteriaHint", "Critérios LIE: Relato claro do problema ('stopped working' / 'leak'), pedido polido ('arrange' / 'technician' / 'plumber') e disponibilidade de horário.",
                                "intentKeywords", List.of("heating", "sink", "water", "leak", "broken", "apartment", "technician", "plumber", "morning", "home"),
                                "accuracyKeywords", List.of("stopped working", "there's a leak", "there is a leak", "arrange", "come by", "between"),
                                "pragmaticKeywords", List.of("hi", "hello", "could you", "please", "thank", "works great"),
                                "successComment", "Mensagem digna de morador fluente! Clara, respeitosa, objetiva e fácil de o proprietário agir rápido.",
                                "partialComment", "Boa produção aprovada! Para nota máxima, inclua também sua janela de disponibilidade ('between 9 and 11' / 'I'll be home').",
                                "retryComment", "Inclua o defeito ('has stopped working' ou 'leak'), peça para enviar um técnico/encanador ('arrange for a technician') e informe quando estará disponível."
                        ))
        );
    }

    // =========================================================================
    // B1 LESSON 3: SHARING OPINIONS & DISAGREEING POLITELY
    // =========================================================================
    private static List<LessonStep> buildOpinionsSteps(Lesson lesson) {
        return List.of(
                step(lesson, StepType.INPUT_READING, 1, "Cenário & Metas Comunicativas",
                        "Você participa de um debate descontraído com colegas internacionais sobre trabalho remoto versus escritório presencial.",
                        mapOf(
                                "paragraphs", List.of(
                                        "No nível B1, uma das maiores evoluções comunicativas é sair do 'I agree / I disagree' seco. Em culturas anglófonas, dizer diretamente 'You're wrong' ou 'I disagree' sem amortecimento soa confrontador. Nativos validam parte do argumento alheio antes de apresentar o contraponto ('I see your point, however...').",
                                        "Nesta aula de 20 minutos, você vai dominar conectores de opinião, concessão e discordância elegante aplicáveis a debates sobre cultura, trabalho, cinema ou cotidiano."
                                ),
                                "goals", List.of(
                                        "Introduzir opiniões com variedade além de 'I think' ('From my perspective', 'The way I see it').",
                                        "Discordar com classe usando concessão parcial ('I see your point, however...', 'That's fair, though...').",
                                        "Evitar o erro brasileiro 'I am agree' (o correto é sempre o verbo 'I agree' / 'I don't agree').",
                                        "Defender uma posição equilibrada em 2 turnos de debate real."
                                )
                        )),
                step(lesson, StepType.INPUT_LISTENING, 2, "Listening Ativo (Global)",
                        "Liam: Honestly, I think working in the office every day builds much stronger team culture. Sofia: I see your point, Liam, especially when onboarding new people. However, from my perspective, remote work gives people far better focus and saves hours of commuting. Liam: That's a fair point — commuting can be exhausting. Still, don't you feel spontaneous brainstorming is harder online? Sofia: To some extent, yes. That's why I tend to favor a hybrid model: two days together for collaboration and three days remote for deep work.",
                        mapOf(
                                "lines", List.of(
                                        mapOf("speaker", "Liam", "text", "Honestly, I think working in the office every day builds much stronger team culture."),
                                        mapOf("speaker", "Sofia", "text", "I see your point, Liam, especially when onboarding new people. However, from my perspective, remote work gives people far better focus and saves hours of commuting."),
                                        mapOf("speaker", "Liam", "text", "That's a fair point — commuting can be exhausting. Still, don't you feel spontaneous brainstorming is harder online?"),
                                        mapOf("speaker", "Sofia", "text", "To some extent, yes. That's why I tend to favor a hybrid model: two days together for collaboration and three days remote for deep work.")
                                ),
                                "highlights", List.of(
                                        mapOf("expr", "I see your point, however...", "trans", "Entendo seu ponto, porém...", "ctx", "I see your point, however remote work saves hours."),
                                        mapOf("expr", "from my perspective", "trans", "na minha perspectiva / visão", "ctx", "From my perspective, focus matters just as much."),
                                        mapOf("expr", "That's a fair point", "trans", "É um ponto justo / válido", "ctx", "That's a fair point — commuting can be exhausting."),
                                        mapOf("expr", "To some extent", "trans", "Até certo ponto", "ctx", "To some extent, yes, brainstorming feels different online.")
                                )
                        )),
                step(lesson, StepType.COMPREHENSION, 3, "Compreensão Situacional",
                        "Analise os argumentos e as estratégias diplomáticas do diálogo.",
                        mapOf("questions", List.of(
                                mapOf("id", 1, "prompt", "1. Como Sofia reagiu antes de apresentar sua visão favorável ao trabalho remoto?", "options", List.of(
                                        mapOf("text", "Validou o ponto de Liam ('I see your point'), citando integração de novos membros, antes de usar 'However'.", "correct", true, "explanation", "Correto! Validar antes de contrastar transforma confronto em diálogo construtivo."),
                                        mapOf("text", "Disse que ele estava completamente errado.", "correct", false, "explanation", "Incorreto: Ela foi elegante e equilibrada."),
                                        mapOf("text", "Mudou de assunto imediatamente.", "correct", false, "explanation", "Incorreto: Ela engajou diretamente no argumento dele.")
                                )),
                                mapOf("id", 2, "prompt", "2. Que concessão Liam fez ao argumento de Sofia?", "options", List.of(
                                        mapOf("text", "Reconheceu que o deslocamento diário (commuting) pode ser exaustivo.", "correct", true, "explanation", "Exato! 'That's a fair point — commuting can be exhausting'."),
                                        mapOf("text", "Disse que odeia trabalhar com pessoas.", "correct", false, "explanation", "Incorreto: Ele defende o valor do contato presencial para cultura e brainstorming."),
                                        mapOf("text", "Decidiu fechar o escritório amanhã.", "correct", false, "explanation", "Incorreto: Ele apenas validou o desgaste do transporte.")
                                )),
                                mapOf("id", 3, "prompt", "3. Qual solução intermediária Sofia defendeu ao final?", "options", List.of(
                                        mapOf("text", "Modelo híbrido: dois dias presenciais para colaboração e três remotos para foco profundo.", "correct", true, "explanation", "Perfeito! 'tend to favor a hybrid model' é linguagem B1/B2 super articulada."),
                                        mapOf("text", "100% presencial de segunda a sábado.", "correct", false, "explanation", "Incorreto: Ela propôs o equilíbrio híbrido."),
                                        mapOf("text", "Abolir reuniões para sempre.", "correct", false, "explanation", "Incorreto: Ela reservou dois dias presenciais justamente para colaboração.")
                                ))
                        ))),
                step(lesson, StepType.CHUNKS, 4, "Laboratório de Chunks & FSRS",
                        "Salve os 5 conectores de opinião e discordância educada no FSRS v4.",
                        mapOf("chunks", List.of(
                                mapOf("id", "b1l3c1", "expression", "I see your point, however...", "translation", "Entendo seu ponto de vista, porém...", "context", "I see your point, however I think flexibility matters more.", "phoneticTip", "Estrutura clássica de discordância diplomática em reuniões e debates"),
                                mapOf("id", "b1l3c2", "expression", "From my perspective", "translation", "Na minha perspectiva / do meu ponto de vista", "context", "From my perspective, a hybrid schedule gets the best of both worlds.", "phoneticTip", "Alternativa madura para não repetir 'I think' em todas as frases"),
                                mapOf("id", "b1l3c3", "expression", "That's a fair point", "translation", "É um argumento justo / faz sentido", "context", "That's a fair point — I hadn't thought about that angle.", "phoneticTip", "Mostra escuta ativa genuína e eleva o nível da conversa"),
                                mapOf("id", "b1l3c4", "expression", "To some extent", "translation", "Até certo ponto", "context", "I agree with you to some extent, though there are exceptions.", "phoneticTip", "Perfeito para concordâncias parciais sem parecer indeciso"),
                                mapOf("id", "b1l3c5", "expression", "I tend to favor...", "translation", "Eu tendo a preferir / favorecer...", "context", "I tend to favor smaller groups for creative discussions.", "phoneticTip", "Atenua a opinião com sofisticação ('tend to')")
                        ))),
                step(lesson, StepType.LISTENING_BLANKS, 5, "Treino Auditivo Lacunado",
                        "Ouça as falas do debate e preencha os marcadores discursivos exatos.",
                        mapOf("blanks", List.of(
                                mapOf("id", 1, "audioText", "I see your point, however remote work saves hours.", "maskedSentence", "I see your ________, however remote work saves hours.", "missingWord", "point", "hint", "Substantivo usado na expressão 'entendo o que você quer dizer'", "options", List.of("point", "place", "part", "plan")),
                                mapOf("id", 2, "audioText", "To some extent, yes, brainstorming feels harder online.", "maskedSentence", "To some ________, yes, brainstorming feels harder online.", "missingWord", "extent", "hint", "Palavra que significa 'grau / medida' em 'até certo ponto'", "options", List.of("extent", "effect", "event", "effort"))
                        ))),
                step(lesson, StepType.PRACTICE, 6, "Prática de Debate & Precisão (PT → EN)",
                        "Escolha a formulação mais elegante e evite o erro clássico 'I am agree'.",
                        mapOf("scenarios", List.of(
                                mapOf("id", 1, "title", "Cenário 1: Concordando corretamente", "instruction", "Qual frase está gramaticalmente correta ao concordar com alguém?", "options", List.of(
                                        mapOf("text", "I totally agree with you on that — flexibility boosts morale.", "correct", true, "explanation", "Correto! 'Agree' é verbo principal, nunca adjetivo — não usa 'am'."),
                                        mapOf("text", "I am totally agree with you on that.", "correct", false, "explanation", "Armadilha PT→EN ('Eu estou de acordo'): em inglês dizemos 'I agree' (nunca 'I am agree').")
                                )),
                                mapOf("id", 2, "title", "Cenário 2: Discordando de um colega sem criar clima tenso", "instruction", "Um amigo diz que filmes antigos são sempre melhores que os atuais, mas você pensa diferente:", "options", List.of(
                                        mapOf("text", "I see what you mean, though from my perspective modern cinema also has brilliant storytelling.", "correct", true, "explanation", "Brilhante! Valida e apresenta o contraponto com naturalidade."),
                                        mapOf("text", "No, you are completely wrong about movies.", "correct", false, "explanation", "Direto e combativo demais para uma conversa amigável.")
                                )),
                                mapOf("id", 3, "title", "Cenário 3: Concordando parcialmente", "instruction", "Você concorda com parte da ideia, mas vê uma limitação:", "options", List.of(
                                        mapOf("text", "I agree to some extent, yet we shouldn't overlook the cost.", "correct", true, "explanation", "Excelente! Uso preciso de 'to some extent' + contraste."),
                                        mapOf("text", "Maybe yes and maybe no, I don't know.", "correct", false, "explanation", "Vago demais — em B1 já conseguimos articular exatamente a nuance.")
                                ))
                        ))),
                step(lesson, StepType.ROLEPLAY, 7, "Simulação Ativa de Debate",
                        "Participe de uma discussão sobre trabalho remoto e IA em 2 turnos diplomáticos.",
                        mapOf(
                                "partnerName", "Liam (Team Peer)",
                                "turns", List.of(
                                        mapOf(
                                                "partnerLine", "Honestly, I believe working in the office five days a week is the only way to keep teams connected.",
                                                "promptLabel", "Valide parte do argumento e apresente sua perspectiva:",
                                                "choices", List.of(
                                                        mapOf("label", "I see your point about team connection; however, from my perspective remote days protect deep focus and cut exhausting commutes.", "correct", true, "feedback", "Debate de alto nível! Você validou antes de contrastar."),
                                                        mapOf("label", "I am not agree, that is a bad idea.", "correct", false, "feedback", "Dois ajustes: nunca diga 'I am not agree' (use 'I don't agree') e suavize com 'I see your point'."),
                                                        mapOf("label", "Whatever you say, I don't care.", "correct", false, "feedback", "Desengajar quebra o diálogo construtivo.")
                                                )
                                        ),
                                        mapOf(
                                                "partnerLine", "That's a fair point about commuting! So what balance would you actually recommend?",
                                                "promptLabel", "Defenda uma proposta equilibrada com 'tend to favor' ou 'to some extent':",
                                                "choices", List.of(
                                                        mapOf("label", "I agree to some extent that in-person days matter, so I tend to favor a hybrid model: two collaborative days and three remote days.", "correct", true, "feedback", "Impecável! Articulação clara, persuasiva e madura."),
                                                        mapOf("label", "Always stay at home and never see colleagues.", "correct", false, "feedback", "Ignora o ponto válido que você acabou de reconhecer."),
                                                        mapOf("label", "I think yes, hybrid is word.", "correct", false, "feedback", "Faltou clareza estrutural para sustentar sua opinião.")
                                                )
                                        )
                                )
                        )),
                step(lesson, StepType.PRODUCTION, 8, "Produção Ativa Avaliada pelo LIE",
                        "Escreva 3 frases respondendo a uma opinião com a qual você discorda parcialmente, usando concessão, perspectiva própria e justificativa.",
                        mapOf(
                                "rubricPrompt", "Um colega disse: 'Social media has zero positive impact on society.' Escreva 3 frases em inglês concordando apenas parcialmente ('To some extent' / 'I see your point'), apresentando sua visão ('From my perspective' / 'However') e dando um exemplo concreto.",
                                "placeholder", "Ex: I see your point about distraction and misinformation. However, from my perspective social media also connects communities and helps small businesses grow. To some extent, it depends on how intentionally we use it.",
                                "criteriaHint", "Critérios LIE: Concessão diplomática ('I see your point' / 'fair point' / 'to some extent'), contraste ('however' / 'though') e opinião estruturada ('from my perspective' / 'I tend to').",
                                "intentKeywords", List.of("social media", "remote", "office", "technology", "society", "people", "work", "balance", "depends"),
                                "accuracyKeywords", List.of("i see your point", "from my perspective", "to some extent", "fair point", "tend to", "however", "though"),
                                "pragmaticKeywords", List.of("however", "although", "though", "agree", "perspective", "example"),
                                "successComment", "Argumentação B1 brilhante! Você discordou com elegância, usou conectores de concessão e sustentou seu ponto com clareza.",
                                "partialComment", "Boa produção aprovada! Para nota máxima, combine explicitamente 'I see your point' ou 'To some extent' com 'however / from my perspective'.",
                                "retryComment", "Evite 'I am agree' e construa 3 fases: valide um ponto ('I see your point'), contraste ('however, from my perspective...') e justifique com um exemplo."
                        ))
        );
    }

    // =========================================================================
    // B1 LESSON 4: JOB INTERVIEW: TALKING ABOUT YOUR EXPERIENCE
    // =========================================================================
    private static List<LessonStep> buildInterviewSteps(Lesson lesson) {
        return List.of(
                step(lesson, StepType.INPUT_READING, 1, "Cenário & Metas Comunicativas",
                        "Você está em uma entrevista em inglês para uma vaga internacional (em qualquer profissão) e precisa apresentar sua trajetória.",
                        mapOf(
                                "paragraphs", List.of(
                                        "O erro gramatical mais notado por recrutadores internacionais em candidatos brasileiros é misturar Present Perfect com Past Simple: dizer 'I work here since 2022' (errado) em vez de 'I've worked here since 2022', ou dizer 'I have graduated in 2020' (errado!) quando há data fechada no passado ('I graduated in 2020').",
                                        "Nesta aula B1 de 20 minutos, você aprenderá a estruturar respostas de entrevista com clareza universal (método STAR simplificado), combinando trajetória contínua ('I've been working...') com conquistas concluídas ('Last year I led...')."
                                ),
                                "goals", List.of(
                                        "Usar Present Perfect ('I have worked / I've been working for/since...') para experiências que continuam no presente.",
                                        "Usar Past Simple ('In 2023 I led...', 'Last year I launched...') sempre que mencionar um período passado fechado.",
                                        "Apresentar resultados concretos com verbos de impacto ('led', 'improved', 'reduced', 'managed').",
                                        "Responder às 2 perguntas mais clássicas de entrevista internacional com confiança."
                                )
                        )),
                step(lesson, StepType.INPUT_LISTENING, 2, "Listening Ativo (Global)",
                        "Recruiter: Thanks for joining us today! Could you walk me through your background and recent experience? Candidate: Of course! I've been working in operations and customer success for the past four years. Before my current role, I graduated in Business in 2020 and joined a retail startup, where I managed a team of six. Last year, I redesigned our onboarding process and reduced response times by thirty percent. That's what excites me about this international role.",
                        mapOf(
                                "lines", List.of(
                                        mapOf("speaker", "Recruiter", "text", "Thanks for joining us today! Could you walk me through your background and recent experience?"),
                                        mapOf("speaker", "Candidate", "text", "Of course! I've been working in operations and customer success for the past four years."),
                                        mapOf("speaker", "Candidate", "text", "Before my current role, I graduated in Business in 2020 and joined a retail startup, where I managed a team of six."),
                                        mapOf("speaker", "Candidate", "text", "Last year, I redesigned our onboarding process and reduced response times by thirty percent. That's what excites me about this international role.")
                                ),
                                "highlights", List.of(
                                        mapOf("expr", "walk me through", "trans", "me conte / me guie por", "ctx", "Could you walk me through your background?"),
                                        mapOf("expr", "I've been working... for", "trans", "venho trabalhando há... (até hoje)", "ctx", "I've been working in operations for four years."),
                                        mapOf("expr", "in 2020 / Last year, I...", "trans", "tempo fechado = Past Simple", "ctx", "Last year, I redesigned our onboarding process."),
                                        mapOf("expr", "reduced ... by 30%", "trans", "reduzi ... em 30% (sempre 'by')", "ctx", "I reduced response times by thirty percent.")
                                )
                        )),
                step(lesson, StepType.COMPREHENSION, 3, "Compreensão Situacional",
                        "Analise os tempos verbais e os resultados comunicados pelo candidato.",
                        mapOf("questions", List.of(
                                mapOf("id", 1, "prompt", "1. Por que o candidato usou 'I've been working... for four years' e depois 'I graduated in 2020'?", "options", List.of(
                                        mapOf("text", "Porque o trabalho continua até hoje (Present Perfect), enquanto a graduação em 2020 é um marco fechado no passado (Past Simple).", "correct", true, "explanation", "Exato! Essa distinção é o coração da fluência gramatical no nível B1."),
                                        mapOf("text", "Porque ambos significam exatamente a mesma coisa e podem ser trocados livremente.", "correct", false, "explanation", "Incorreto: Nunca usamos Present Perfect com data fechada como 'in 2020' ou 'last year'."),
                                        mapOf("text", "Porque ele já saiu da área de operações há quatro anos.", "correct", false, "explanation", "Incorreto: 'have been working' indica continuidade até o presente.")
                                )),
                                mapOf("id", 2, "prompt", "2. Qual resultado quantitativo o candidato destacou do último ano?", "options", List.of(
                                        mapOf("text", "Redesenhou o processo de onboarding e reduziu o tempo de resposta em 30%.", "correct", true, "explanation", "Correto! 'reduced response times by thirty percent' — note a preposição 'by' antes de percentuais!"),
                                        mapOf("text", "Contratou trinta gerentes em uma semana.", "correct", false, "explanation", "Incorreto: Ele gerenciou uma equipe de seis e reduziu tempos em 30%."),
                                        mapOf("text", "Abriu uma empresa própria em 2020.", "correct", false, "explanation", "Incorreto: Em 2020 ele se formou e entrou em uma startup.")
                                )),
                                mapOf("id", 3, "prompt", "3. O que o recrutador quis dizer com 'Could you walk me through your background?'?", "options", List.of(
                                        mapOf("text", "Você poderia me apresentar um resumo organizado da sua trajetória?", "correct", true, "explanation", "Perfeito! 'Walk someone through' significa guiar/explicar passo a passo."),
                                        mapOf("text", "Você pode caminhar pelo escritório comigo agora?", "correct", false, "explanation", "Incorreto: É uma expressão idiomática corporativa muito comum."),
                                        mapOf("text", "Você pode enviar seu diploma por correio?", "correct", false, "explanation", "Incorreto: É o pedido de apresentação oral no início da entrevista.")
                                ))
                        ))),
                step(lesson, StepType.CHUNKS, 4, "Laboratório de Chunks & FSRS",
                        "Salve os 5 blocos de ouro para entrevistas internacionais no FSRS v4.",
                        mapOf("chunks", List.of(
                                mapOf("id", "b1l4c1", "expression", "I've been working in... for...", "translation", "Venho trabalhando em... há...", "context", "I've been working in marketing for three years.", "phoneticTip", "Use 'for' + duração ('for 3 years'); 'since' + ponto inicial ('since 2023')"),
                                mapOf("id", "b1l4c2", "expression", "walk you through", "translation", "explicar passo a passo / guiar você por", "context", "I'd be happy to walk you through my most recent project.", "phoneticTip", "Funciona em entrevistas, apresentações e reuniões"),
                                mapOf("id", "b1l4c3", "expression", "responsible for + -ing", "translation", "responsável por...", "context", "In that role, I was responsible for managing key client accounts.", "phoneticTip", "Após 'for', o verbo sempre vem no gerúndio ('managing', 'leading')"),
                                mapOf("id", "b1l4c4", "expression", "reduced / increased ... by X%", "translation", "reduziu / aumentou ... em X%", "context", "Our team increased customer retention by twenty percent.", "phoneticTip", "Armadilha PT→EN: em inglês aumentamos/reduzimos 'BY 20%', nunca 'IN 20%'"),
                                mapOf("id", "b1l4c5", "expression", "What excites me about this role", "translation", "O que me entusiasma nesta vaga", "context", "What excites me about this role is the chance to work with global teams.", "phoneticTip", "Fechamento perfeito para conectar seu passado ao futuro na empresa")
                        ))),
                step(lesson, StepType.LISTENING_BLANKS, 5, "Treino Auditivo Lacunado",
                        "Ouça as frases da entrevista e escolha a estrutura exata.",
                        mapOf("blanks", List.of(
                                mapOf("id", 1, "audioText", "I have been working in operations for the past four years.", "maskedSentence", "I have been working in operations ________ the past four years.", "missingWord", "for", "hint", "Preposição usada antes de uma duração ('4 anos')", "options", List.of("for", "since", "during", "from")),
                                mapOf("id", 2, "audioText", "Last year, I reduced response times by thirty percent.", "maskedSentence", "Last year, I reduced response times ________ thirty percent.", "missingWord", "by", "hint", "Preposição correta antes de porcentagens de redução/aumento", "options", List.of("by", "in", "on", "to"))
                        ))),
                step(lesson, StepType.PRACTICE, 6, "Prática de Present Perfect vs Past Simple",
                        "Escolha a opção gramaticalmente impecável para entrevistas em inglês.",
                        mapOf("scenarios", List.of(
                                mapOf("id", 1, "title", "Cenário 1: Falando há quanto tempo você atua na área", "instruction", "Você começou em 2021 e continua trabalhando na mesma área hoje:", "options", List.of(
                                        mapOf("text", "I've been working in healthcare administration since 2021.", "correct", true, "explanation", "Perfeito! Ação iniciada no passado e ativa até hoje exige Present Perfect + 'since 2021'."),
                                        mapOf("text", "I work in healthcare administration since 2021.", "correct", false, "explanation", "Armadilha PT→EN: em inglês nunca combinamos Present Simple ('I work') com 'since'!")
                                )),
                                mapOf("id", 2, "title", "Cenário 2: Citando um projeto com ano específico", "instruction", "Você quer citar uma conquista que aconteceu em 2023:", "options", List.of(
                                        mapOf("text", "In 2023, I led a cross-functional project that increased sales by 15%.", "correct", true, "explanation", "Impecável! 'In 2023' é tempo fechado → Past Simple ('led', 'increased') + 'by 15%'."),
                                        mapOf("text", "In 2023, I have led a project that increased sales in 15%.", "correct", false, "explanation", "Dois erros clássicos: 'In 2023' não aceita 'have led', e percentuais usam 'by 15%', não 'in 15%'.")
                                )),
                                mapOf("id", 3, "title", "Cenário 3: Descrevendo suas responsabilidades", "instruction", "Como descrever sua principal responsabilidade no cargo anterior?", "options", List.of(
                                        mapOf("text", "I was responsible for training new hires and tracking monthly KPIs.", "correct", true, "explanation", "Correto! 'Responsible for' seguido de verbos com '-ing'."),
                                        mapOf("text", "I was responsible for train new hires.", "correct", false, "explanation", "Após preposição ('for'), use sempre gerúndio: 'for training'.")
                                ))
                        ))),
                step(lesson, StepType.ROLEPLAY, 7, "Simulação Ativa de Entrevista Internacional",
                        "Responda ao recrutador em 2 turnos usando Present Perfect, Past Simple e resultados concretos.",
                        mapOf(
                                "partnerName", "Hiring Manager (Global Role)",
                                "turns", List.of(
                                        mapOf(
                                                "partnerLine", "Great to meet you! To kick things off, could you walk me through your background and current role?",
                                                "promptLabel", "Apresente sua trajetória contínua + experiência anterior:",
                                                "choices", List.of(
                                                        mapOf("label", "Thanks for having me! I've been working in my field for over three years, and previously I managed client operations at a growing company.", "correct", true, "feedback", "Abertura de ouro! Present Perfect para duração atual + Past Simple para cargo anterior."),
                                                        mapOf("label", "I work in my area since three years and I have graduated in 2021.", "correct", false, "feedback", "Corrija os dois tempos: 'I've been working... for three years' e 'I graduated in 2021'."),
                                                        mapOf("label", "Everything is written on my resume, you can read it.", "correct", false, "feedback", "Entrevistas avaliam sua capacidade de síntese e comunicação oral!")
                                                )
                                        ),
                                        mapOf(
                                                "partnerLine", "Impressive! Could you share one specific achievement from the past year that you're proud of?",
                                                "promptLabel", "Narre uma conquista fechada no passado com métrica ('by X%'):",
                                                "choices", List.of(
                                                        mapOf("label", "Sure! Last year, I redesigned our weekly reporting workflow, which reduced manual errors by 25% and saved the team four hours a week.", "correct", true, "feedback", "Resposta nível sênior! Past Simple preciso, verbo de impacto e resultado mensurável ('by 25%')."),
                                                        mapOf("label", "Last year I have worked very hard and I am a perfectionist.", "correct", false, "feedback", "Evite 'Last year + have worked' e traga um resultado concreto em vez de clichê."),
                                                        mapOf("label", "I never make mistakes so everything is always good.", "correct", false, "feedback", "Recrutadores buscam evidências concretas de impacto, não generalizações.")
                                                )
                                        )
                                )
                        )),
                step(lesson, StepType.PRODUCTION, 8, "Produção Ativa Avaliada pelo LIE",
                        "Escreva seu pitch de entrevista (3 a 4 frases) combinando tempo de experiência (Present Perfect), uma conquista passada (Past Simple) e interesse na vaga.",
                        mapOf(
                                "rubricPrompt", "Responda à pergunta 'Walk me through your background'. Escreva 3 a 4 frases em inglês contendo: (1) sua experiência contínua com Present Perfect ('I've been working...' ou 'I've worked... for/since'), (2) uma realização no Past Simple ('Last year I led/improved/reduced... by X%') e (3) o que te anima em um cargo internacional.",
                                "placeholder", "Ex: I've been working in project management for three years. Last year, I led a process redesign that reduced delivery delays by 20%. What excites me about this role is collaborating with an international team.",
                                "criteriaHint", "Critérios LIE: Present Perfect ('I've worked / I've been working' + for/since), Past Simple com conquista e fechamento motivacional.",
                                "intentKeywords", List.of("working", "worked", "experience", "role", "team", "project", "managed", "led", "improved", "reduced", "increased"),
                                "accuracyKeywords", List.of("i've been", "i have been", "i've worked", "i have worked", "for", "since", "last year", "in 20", "by "),
                                "pragmaticKeywords", List.of("excites me", "responsible for", "walk", "happy to", "international", "global", "thanks"),
                                "successComment", "Pitch de entrevista brilhante! Você dominou a fronteira entre Present Perfect e Past Simple com impacto real.",
                                "partialComment", "Boa produção aprovada! Para nota máxima, inclua uma métrica usando 'by X%' ou conecte ao que te motiva na vaga ('What excites me...').",
                                "retryComment", "Combine: Present Perfect ('I've been working... for/since'), uma realização concluída no Past Simple ('Last year I...') e sua motivação para a vaga."
                        ))
        );
    }

    // =========================================================================
    // B1 LESSON 5: FALSE FRIENDS & BRAZILIAN L1 TRAPS IN CONVERSATION
    // =========================================================================
    private static List<LessonStep> buildFalseFriendsSteps(Lesson lesson) {
        return List.of(
                step(lesson, StepType.INPUT_READING, 1, "Cenário & Metas Comunicativas",
                        "Você conversa com colegas internacionais sobre sua família, estudos e planos — um terreno cheio de falsos cognatos para brasileiros.",
                        mapOf(
                                "paragraphs", List.of(
                                        "Falsos cognatos (False Friends) são palavras parecidas com o português, mas com significados completamente diferentes: 'actually' = na verdade (não atualmente), 'pretend' = fingir (não pretender), 'attend' = comparecer/frequentar (não atender), 'parents' = pais (não parentes), 'push' = empurrar (não puxar), 'support' = apoiar/sustentar (não suportar alguém chato).",
                                        "Nesta aula B1 de 20 minutos, você vai desarmar de uma vez por todas esses 7 falsos amigos em situações reais de conversa e trabalho."
                                ),
                                "goals", List.of(
                                        "Distinguir 'actually' (na verdade) de 'currently' (atualmente) e 'intend/plan to' (pretender) de 'pretend' (fingir).",
                                        "Usar corretamente 'attend a meeting/course' (participar/frequentar) vs 'answer the phone' (atender).",
                                        "Diferenciar 'parents' (pai e mãe) de 'relatives' (parentes) e 'push' (empurrar) de 'pull' (puxar).",
                                        "Conduzir um diálogo real de 2 turnos sem cair em nenhuma armadilha de tradução."
                                )
                        )),
                step(lesson, StepType.INPUT_LISTENING, 2, "Listening Ativo (Global)",
                        "Maya: Are you currently taking any classes outside work? Gabriel: Actually, yes! I attend an evening photography workshop twice a week. I intend to build a small portfolio this year. Maya: That's awesome! Do your parents live nearby to see your exhibition? Gabriel: My parents live in another city, though a few relatives live here in Boston and always support my projects!",
                        mapOf(
                                "lines", List.of(
                                        mapOf("speaker", "Maya", "text", "Are you currently taking any classes outside work?"),
                                        mapOf("speaker", "Gabriel", "text", "Actually, yes! I attend an evening photography workshop twice a week. I intend to build a small portfolio this year."),
                                        mapOf("speaker", "Maya", "text", "That's awesome! Do your parents live nearby to see your exhibition?"),
                                        mapOf("speaker", "Gabriel", "text", "My parents live in another city, though a few relatives live here in Boston and always support my projects!")
                                ),
                                "highlights", List.of(
                                        mapOf("expr", "currently vs actually", "trans", "atualmente vs na verdade", "ctx", "Currently I work in Boston. Actually, I moved here last year."),
                                        mapOf("expr", "attend a workshop", "trans", "frequentar / participar de um workshop", "ctx", "I attend an evening photography workshop."),
                                        mapOf("expr", "intend to", "trans", "pretender / ter intenção de (não 'pretend'!)", "ctx", "I intend to build a small portfolio this year."),
                                        mapOf("expr", "parents vs relatives", "trans", "pai e mãe vs parentes em geral", "ctx", "My parents live away, but some relatives live nearby.")
                                )
                        )),
                step(lesson, StepType.COMPREHENSION, 3, "Compreensão Situacional",
                        "Teste sua leitura sem cair em falsos amigos!",
                        mapOf("questions", List.of(
                                mapOf("id", 1, "prompt", "1. O que Gabriel quis dizer com 'Actually, yes! I attend an evening photography workshop'?", "options", List.of(
                                        mapOf("text", "Na verdade, sim! Ele frequenta/participa de um workshop noturno de fotografia.", "correct", true, "explanation", "Perfeito! 'Actually' = na verdade; 'attend' = participar/frequentar."),
                                        mapOf("text", "Atualmente, sim! Ele atende clientes em uma loja de fotografia.", "correct", false, "explanation", "Cuidado com os dois falsos cognatos! 'Atualmente' é 'currently' e 'atender' cliente é 'assist/help'."),
                                        mapOf("text", "Ele finge que gosta de fotografia à noite.", "correct", false, "explanation", "Incorreto: Fingir seria 'pretend', e ele disse 'intend to' (pretender).")
                                )),
                                mapOf("id", 2, "prompt", "2. Quem mora perto de Gabriel em Boston?", "options", List.of(
                                        mapOf("text", "Alguns parentes (relatives), enquanto seus pais (parents) moram em outra cidade.", "correct", true, "explanation", "Exato! 'Parents' = mãe e pai; tios/primos/avós = 'relatives'."),
                                        mapOf("text", "Seus pais moram com ele em Boston.", "correct", false, "explanation", "Incorreto: 'My parents live in another city'."),
                                        mapOf("text", "Nenhum familiar dele mora em Boston.", "correct", false, "explanation", "Incorreto: Alguns parentes ('a few relatives') moram em Boston.")
                                )),
                                mapOf("id", 3, "prompt", "3. O que significa 'I intend to build a small portfolio'?", "options", List.of(
                                        mapOf("text", "Eu pretendo / tenho a intenção de montar um pequeno portfólio.", "correct", true, "explanation", "Correto! 'Intend to' = pretender; já 'pretend to' significa fingir!"),
                                        mapOf("text", "Eu finjo que tenho um portfólio.", "correct", false, "explanation", "Incorreto: Isso seria 'pretend'."),
                                        mapOf("text", "Eu entendo como fazer portfólios.", "correct", false, "explanation", "Incorreto: Entender é 'understand'; 'intend' é pretender.")
                                ))
                        ))),
                step(lesson, StepType.CHUNKS, 4, "Laboratório de Chunks & FSRS",
                        "Salve os 5 pares de falsos amigos mais críticos no seu FSRS v4.",
                        mapOf("chunks", List.of(
                                mapOf("id", "b1l5c1", "expression", "currently (atualmente) vs actually (na verdade)", "translation", "atualmente vs na verdade / na realidade", "context", "I'm currently living in Austin. Actually, I moved here in March.", "phoneticTip", "Use 'currently' ou 'nowadays' para 'atualmente' — nunca 'actually'!"),
                                mapOf("id", "b1l5c2", "expression", "intend to (pretender) vs pretend (fingir)", "translation", "pretender / planejar vs fingir", "context", "I intend to study abroad next year (not pretend!).", "phoneticTip", "Dizer 'I pretend to travel' significa 'Eu finjo viajar'!"),
                                mapOf("id", "b1l5c3", "expression", "attend (participar) vs answer (atender)", "translation", "comparecer/frequentar vs atender telefone/porta", "context", "I'll attend the conference, and please answer the phone if it rings.", "phoneticTip", "'Attend' = estar presente (reunião, aula, evento)"),
                                mapOf("id", "b1l5c4", "expression", "parents (pais) vs relatives (parentes)", "translation", "pai e mãe vs parentes (tios, primos)", "context", "My parents are retired, and I have relatives in Portugal.", "phoneticTip", "'Parents' refere-se exclusivamente a mãe e pai"),
                                mapOf("id", "b1l5c5", "expression", "can't stand (não suportar) vs support (apoiar)", "translation", "não aguentar/suportar vs apoiar/dar suporte", "context", "I can't stand heavy traffic, but I really support public transit.", "phoneticTip", "Não diga 'I can't support traffic' — use 'I can't stand...'!")
                        ))),
                step(lesson, StepType.LISTENING_BLANKS, 5, "Treino Auditivo Lacunado",
                        "Ouça as frases e selecione o termo verdadeiro (sem cair no falso cognato!).",
                        mapOf("blanks", List.of(
                                mapOf("id", 1, "audioText", "I intend to build a small portfolio this year.", "maskedSentence", "I ________ to build a small portfolio this year.", "missingWord", "intend", "hint", "Verbo correto em inglês para 'pretender / ter intenção'", "options", List.of("intend", "pretend", "attend", "extend")),
                                mapOf("id", 2, "audioText", "A few relatives live here in Boston and always support my projects.", "maskedSentence", "A few ________ live here in Boston and always support my projects.", "missingWord", "relatives", "hint", "Palavra correta para 'parentes' (tios, primos, família estendida)", "options", List.of("relatives", "parents", "partners", "neighbors"))
                        ))),
                step(lesson, StepType.PRACTICE, 6, "Prática Anti-Falsos Amigos",
                        "Escolha a frase que realmente comunica o que você quer dizer em inglês.",
                        mapOf("scenarios", List.of(
                                mapOf("id", 1, "title", "Cenário 1: Dizendo seus planos de viagem", "instruction", "Você quer dizer: 'Atualmente moro em Curitiba, mas pretendo morar no Canadá ano que vem':", "options", List.of(
                                        mapOf("text", "I currently live in Curitiba, and I intend to move to Canada next year.", "correct", true, "explanation", "Perfeito! 'Currently' (atualmente) + 'intend to' (pretendo)."),
                                        mapOf("text", "Actually I live in Curitiba, and I pretend to move to Canada next year.", "correct", false, "explanation", "Dois falsos amigos! Isso soa como 'Na verdade moro em Curitiba e finjo que vou me mudar'.")
                                )),
                                mapOf("id", 2, "title", "Cenário 2: Falando sobre família e trabalho", "instruction", "Você quer dizer: 'Vou participar de um congresso e visitar meus parentes':", "options", List.of(
                                        mapOf("text", "I'm going to attend a conference and visit my relatives.", "correct", true, "explanation", "Exato! 'Attend' = participar/comparecer; 'relatives' = parentes."),
                                        mapOf("text", "I'm going to assist a conference and visit my parents.", "correct", false, "explanation", "Atenção: 'Assist' é ajudar/auxiliar (não assistir/participar), e 'parents' significa apenas pai e mãe.")
                                )),
                                mapOf("id", 3, "title", "Cenário 3: Reclamando de barulho", "instruction", "Você quer dizer: 'Não suporto esse barulho de obra o dia inteiro':", "options", List.of(
                                        mapOf("text", "I can't stand this construction noise all day.", "correct", true, "explanation", "Naturalíssimo! 'Can't stand' = não suportar/tolerar."),
                                        mapOf("text", "I can't support this construction noise all day.", "correct", false, "explanation", "Falso amigo: 'Support' significa apoiar ou sustentar financeiramente.")
                                ))
                        ))),
                step(lesson, StepType.ROLEPLAY, 7, "Simulação Ativa: Sem Falsos Cognatos",
                        "Converse com Maya em 2 turnos usando o vocabulário verdadeiro.",
                        mapOf(
                                "partnerName", "Maya (Colleague in Boston)",
                                "turns", List.of(
                                        mapOf(
                                                "partnerLine", "Hey! Are you currently taking any courses, and what do you plan to do next year?",
                                                "promptLabel", "Responda usando 'currently/actually', 'attend' e 'intend/plan to':",
                                                "choices", List.of(
                                                        mapOf("label", "Actually, yes! I currently attend a design workshop, and I intend to apply for an international project next year.", "correct", true, "feedback", "Impecável! Todos os falsos amigos desarmados com precisão cirúrgica."),
                                                        mapOf("label", "Actually I work here, and I pretend to assist a course next year.", "correct", false, "feedback", "Três falsos amigos de uma vez: use 'currently', 'intend to' e 'attend'!"),
                                                        mapOf("label", "I don't like courses.", "correct", false, "feedback", "Responda de forma completa e natural sobre seus planos.")
                                                )
                                        ),
                                        mapOf(
                                                "partnerLine", "Nice! Do you have family around here? Also, how do you handle Boston's winter?",
                                                "promptLabel", "Diferencie 'parents/relatives' e use 'can't stand' ou 'support':",
                                                "choices", List.of(
                                                        mapOf("label", "My parents live in Brazil, though a few relatives live nearby. Honestly, I can't stand freezing wind, but I love the snow!", "correct", true, "feedback", "Excelente! 'Parents', 'relatives' e 'can't stand' usados com perfeição."),
                                                        mapOf("label", "My parents are my cousins here, and I can't support the cold.", "correct", false, "feedback", "Primos são 'relatives' (não 'parents'), e não aguentar o frio é 'can't stand' (não 'support')."),
                                                        mapOf("label", "Push the door when it snows.", "correct", false, "feedback", "Fora do contexto da pergunta sobre família e inverno.")
                                                )
                                        )
                                )
                        )),
                step(lesson, StepType.PRODUCTION, 8, "Produção Ativa Avaliada pelo LIE",
                        "Escreva 3 frases sobre sua vida atual, algo que pretende fazer e sobre seus pais ou parentes usando corretamente as palavras verdadeiras.",
                        mapOf(
                                "rubricPrompt", "Escreva 3 frases em inglês usando corretamente pelo menos 3 destas palavras sem cair nos falsos cognatos: 'currently' (atualmente), 'actually' (na verdade), 'intend to / plan to' (pretender), 'attend' (participar/frequentar), 'relatives' (parentes) ou 'can't stand' (não suportar).",
                                "placeholder", "Ex: I currently work in São Paulo and attend an English class twice a week. Next year, I intend to travel abroad to visit some relatives. Actually, I can't stand long flights, but it's totally worth it!",
                                "criteriaHint", "Critérios LIE: Uso autêntico de 'currently', 'intend to', 'attend', 'relatives', 'actually' ou 'can't stand' no sentido correto.",
                                "intentKeywords", List.of("work", "study", "class", "course", "travel", "visit", "family", "project", "meeting", "event", "noise", "traffic"),
                                "accuracyKeywords", List.of("currently", "intend to", "attend", "relatives", "can't stand", "actually", "parents"),
                                "pragmaticKeywords", List.of("actually", "honestly", "next year", "twice", "always", "worth"),
                                "successComment", "Blindagem completa contra falsos cognatos! Suas frases soam genuinamente naturais e livres de interferência PT→EN.",
                                "partialComment", "Boa produção aprovada! Para nota máxima, combine pelo menos 3 termos verdadeiros ('currently', 'intend to', 'attend', 'relatives', 'can't stand').",
                                "retryComment", "Use pelo menos 3 palavras corretas: 'currently' (atualmente), 'intend to' (pretender), 'attend' (frequentar), 'relatives' (parentes) ou 'can't stand' (não suportar)."
                        ))
        );
    }
}
