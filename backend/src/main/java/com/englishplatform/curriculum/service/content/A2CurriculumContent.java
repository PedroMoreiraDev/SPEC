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
 * Complete CEFR A2 course seed: 5 everyday fluency lessons with 8 pedagogical cycles each.
 * Preserves the original 3 A2 lessons and adds 2 high-utility real-world lessons (Pharmacy & Weekend Plans).
 */
public final class A2CurriculumContent {

    private A2CurriculumContent() {
    }

    public static CourseSeed buildCourse() {
        return new CourseSeed(
                CefrLevel.A2,
                "Everyday Fluency & Conversational Mastery",
                "Domine interações essenciais da vida cotidiana: cafeterias, hotéis, saúde na farmácia, conversas sociais e planos de fim de semana com fluidez natural.",
                2,
                List.of(
                        new ModuleSeed(
                                "Arrival & City Navigation",
                                "Aprenda a se virar com confiança imediata ao desembarcar em qualquer cidade de língua inglesa — incluindo saúde e imprevistos.",
                                1,
                                List.of(
                                        new LessonSeed(
                                                "Ordering Coffee at Grafton Street",
                                                "Você acabou de pousar em Dublin e foi a uma cafeteria próxima à Grafton Street. Seu objetivo é pedir um café, escolher o tipo de leite e pedir para viagem de maneira educada.",
                                                15,
                                                1,
                                                A2CurriculumContent::buildCoffeeSteps
                                        ),
                                        new LessonSeed(
                                                "Checking into Temple Bar Hotel",
                                                "Você chega à recepção do hotel após uma longa viagem. Precisa confirmar sua reserva, pedir a senha do Wi-Fi e saber o horário do café da manhã.",
                                                15,
                                                2,
                                                A2CurriculumContent::buildHotelSteps
                                        ),
                                        new LessonSeed(
                                                "At the Pharmacy & Describing Symptoms",
                                                "Você acordou com dor de garganta e febre leve durante uma viagem. Explique seus sintomas ao farmacêutico usando 'I have a...' em vez de 'I am with...'.",
                                                15,
                                                3,
                                                A2CurriculumContent::buildPharmacySteps
                                        )
                                )
                        ),
                        new ModuleSeed(
                                "Social Connections & Everyday Conversations",
                                "Conecte-se com pessoas reais, faça amigos, combine programas de fim de semana e domine colocações essenciais ('make vs do').",
                                2,
                                List.of(
                                        new LessonSeed(
                                                "Making Small Talk at an International Meetup",
                                                "Você está em um evento de networking em Londres. Quebre o gelo com outros participantes falando de onde veio e o que faz sem soar ensaiado.",
                                                20,
                                                1,
                                                A2CurriculumContent::buildMeetupSteps
                                        ),
                                        new LessonSeed(
                                                "Weekend Plans & Making Invitations",
                                                "Você combina o fim de semana com amigos internacionais. Faça convites naturais, aceite ou recuse com elegância e domine 'make vs do' e 'going to'.",
                                                15,
                                                2,
                                                A2CurriculumContent::buildWeekendPlansSteps
                                        )
                                )
                        )
                )
        );
    }

    // =========================================================================
    // A2 LESSON 1: ORDERING COFFEE AT GRAFTON STREET
    // =========================================================================
    private static List<LessonStep> buildCoffeeSteps(Lesson lesson) {
        return List.of(
                step(lesson, StepType.INPUT_READING, 1, "Cenário & Metas Comunicativas",
                        "Você acabou de desembarcar em Dublin e entrou em uma cafeteria movimentada perto da Grafton Street.",
                        mapOf(
                                "paragraphs", List.of(
                                        "Você acabou de desembarcar em Dublin e foi a uma cafeteria movimentada perto do Trinity College. Em balcões de países anglófonos, as transações são rápidas, diretas e exigem fórmulas específicas de polidez.",
                                        "O objetivo desta aula de 15 minutos é capacitar você a pedir exatamente o que deseja, personalizar ingredientes (como tipo de leite) e lidar com pagamento ou consumo para viagem sem hesitação."
                                ),
                                "goals", List.of(
                                        "Dominar o chunk idiomático de cortesia \"I'd like to have...\" em substituição ao imperativo \"I want\".",
                                        "Discriminar auditivamente sotaque nativo e connected speech em atendimento rápido.",
                                        "Praticar a expressão \"to go\" e a etiqueta de gorjeta com \"keep the change\".",
                                        "Completar uma simulação ativa de 2 turnos no balcão com o barista."
                                )
                        )),
                step(lesson, StepType.INPUT_LISTENING, 2, "Listening Ativo (Global)",
                        "Barista: Hi there! What can I get for you today? Customer: Hello! I'd like to have a flat white with oat milk, to go, please. Barista: Perfect. That will be four twenty. Customer: Here's a five. You can keep the change!",
                        mapOf(
                                "lines", List.of(
                                        mapOf("speaker", "Barista", "text", "Hi there! What can I get for you today?"),
                                        mapOf("speaker", "Customer", "text", "Hello! I'd like to have a flat white with oat milk, to go, please."),
                                        mapOf("speaker", "Barista", "text", "Perfect. That will be €4.20."),
                                        mapOf("speaker", "Customer", "text", "Here's a five. You can keep the change!")
                                ),
                                "highlights", List.of(
                                        mapOf("expr", "I'd like to have", "trans", "Eu gostaria de pedir / tomar", "ctx", "I'd like to have a flat white, please."),
                                        mapOf("expr", "to go", "trans", "para viagem (levar embora)", "ctx", "Is that for here or to go?"),
                                        mapOf("expr", "keep the change", "trans", "fique com o troco", "ctx", "Here's a five, you can keep the change!")
                                )
                        )),
                step(lesson, StepType.COMPREHENSION, 3, "Compreensão Situacional",
                        "Responda às 3 perguntas para confirmar que captou todos os dados factuais e pragmáticos do diálogo.",
                        mapOf("questions", List.of(
                                mapOf("id", 1, "prompt", "1. Qual foi a bebida e a especificação exata pedida pelo cliente?", "options", List.of(
                                        mapOf("text", "Um flat white preparado com leite de aveia.", "correct", true, "explanation", "Correto! O cliente solicitou especificamente: 'a flat white with oat milk'."),
                                        mapOf("text", "Um café expresso duplo com leite integral quente.", "correct", false, "explanation", "Incorreto: Ele pediu um 'flat white', e não um expresso duplo."),
                                        mapOf("text", "Um cappuccino grande com calda de baunilha.", "correct", false, "explanation", "Incorreto: Ele não mencionou calda nem pediu cappuccino.")
                                )),
                                mapOf("id", 2, "prompt", "2. Como foi realizado o pagamento e o tratamento do troco?", "options", List.of(
                                        mapOf("text", "Pagou com nota de 5 euros e dispensou o troco com 'keep the change'.", "correct", true, "explanation", "Exato! O total foi €4.20, ele entregou €5 e disse 'You can keep the change!'."),
                                        mapOf("text", "Pediu desconto de estudante e pagou com moedas exatas.", "correct", false, "explanation", "Incorreto: Não houve pedido de desconto nem moedas exatas."),
                                        mapOf("text", "Usou cartão de crédito por aproximação.", "correct", false, "explanation", "Incorreto: Ele pagou em dinheiro vivo ('Here's a five').")
                                )),
                                mapOf("id", 3, "prompt", "3. O que a expressão 'to go' comunicou ao barista?", "options", List.of(
                                        mapOf("text", "Que a bebida deve ser servida para viagem, e não consumida no local.", "correct", true, "explanation", "Perfeito! 'To go' é o padrão de consumo para viagem em cafeterias anglófonas."),
                                        mapOf("text", "Que o cliente queria cancelar o pedido.", "correct", false, "explanation", "Incorreto: 'To go' define a embalagem para viagem."),
                                        mapOf("text", "Que a bebida deveria ser entregue em seu hotel.", "correct", false, "explanation", "Incorreto: 'To go' equivale a 'take away', não delivery.")
                                ))
                        ))),
                step(lesson, StepType.CHUNKS, 4, "Laboratório de Chunks & FSRS",
                        "Ouça a pronúncia fonética e salve as expressões essenciais no seu deck FSRS v4.",
                        mapOf("chunks", List.of(
                                mapOf("id", "c1", "expression", "I'd like to have", "translation", "Eu gostaria de tomar / pedir", "context", "I'd like to have a flat white with oat milk, please.", "phoneticTip", "Unidade rítmica única: /aɪd laɪk tə hæv/"),
                                mapOf("id", "c2", "expression", "to go", "translation", "para viagem (levar embora)", "context", "Is that for here or to go? — To go, please.", "phoneticTip", "Conectado e direto: /tə ɡoʊ/"),
                                mapOf("id", "c3", "expression", "keep the change", "translation", "fique com o troco (gorjeta)", "context", "Here's a five euro note, you can keep the change!", "phoneticTip", "Conexão suave do 'p' com 'th': /kiːp ðə tʃeɪndʒ/"),
                                mapOf("id", "c4", "expression", "What can I get for you?", "translation", "O que posso lhe servir?", "context", "Hi there! What can I get for you today?", "phoneticTip", "Fórmula padrão de balcões britânicos e irlandeses"),
                                mapOf("id", "c5", "expression", "Could I get...", "translation", "Você poderia me ver... / Poderia ser...", "context", "Could I get a glass of tap water as well, please?", "phoneticTip", "Polidez indireta de alto valor pragmático: /kəd aɪ ɡet/")
                        ))),
                step(lesson, StepType.LISTENING_BLANKS, 5, "Treino Auditivo Lacunado",
                        "Ouça o trecho e selecione a palavra exata que preenche a lacuna de connected speech.",
                        mapOf("blanks", List.of(
                                mapOf("id", 1, "audioText", "Hi there! What can I get for you today?", "maskedSentence", "Hi there! What can I ________ for you today?", "missingWord", "get", "hint", "Verbo muito comum para 'pegar / servir' no pedido", "options", List.of("get", "take", "bring", "make")),
                                mapOf("id", 2, "audioText", "Perfect. That will be four twenty.", "maskedSentence", "Perfect. That will ________ four twenty.", "missingWord", "be", "hint", "Forma usada em 'That will be' ao informar o preço total", "options", List.of("be", "cost", "make", "give"))
                        ))),
                step(lesson, StepType.PRACTICE, 6, "Prática de Pragmática & Cortesia",
                        "Em cada cenário real no balcão, selecione a formulação que soa mais polida e natural.",
                        mapOf("scenarios", List.of(
                                mapOf("id", 1, "title", "Cenário 1: Pedindo a bebida com cortesia nativa", "instruction", "Selecione a formulação mais natural ao barista:", "options", List.of(
                                        mapOf("text", "I'd like to have a flat white with oat milk, to go, please.", "correct", true, "explanation", "Excelente! 'I'd like to have' combinado com 'please' soa educado e natural."),
                                        mapOf("text", "I want flat white with oat milk right now.", "correct", false, "explanation", "Inadequado: 'I want' soa imperativo e ríspido em um balcão anglófono.")
                                )),
                                mapOf("id", 2, "title", "Cenário 2: Solicitando troca de ingrediente", "instruction", "Como pedir educadamente para substituir o leite integral por leite vegetal?", "options", List.of(
                                        mapOf("text", "Could I get that with oat milk instead of dairy milk, if possible?", "correct", true, "explanation", "Perfeito! 'Could I get... instead of...' com 'if possible' é o padrão nativo de atenuação."),
                                        mapOf("text", "Change the milk to oat milk.", "correct", false, "explanation", "Inadequado: Ordem direta sem marcador de cortesia.")
                                )),
                                mapOf("id", 3, "title", "Cenário 3: Dispensando o troco", "instruction", "A conta deu €4.20 e você entrega €5.00 deixando a diferença de gorjeta:", "options", List.of(
                                        mapOf("text", "Here's five euros. You can keep the change, thanks!", "correct", true, "explanation", "Perfeito! 'Keep the change' é a fórmula consagrada para dispensar o troco."),
                                        mapOf("text", "Take all the money and don't give me back.", "correct", false, "explanation", "Inadequado: Tradução literal que causa estranheza ao atendente.")
                                ))
                        ))),
                step(lesson, StepType.ROLEPLAY, 7, "Simulação Ativa com o Barista",
                        "Conduza os 2 turnos reais da compra no balcão em Dublin.",
                        mapOf(
                                "partnerName", "Barista (Dublin)",
                                "turns", List.of(
                                        mapOf(
                                                "partnerLine", "Hi there! Welcome to Grafton Coffee. What can I get started for you today?",
                                                "promptLabel", "Sua réplica no balcão:",
                                                "choices", List.of(
                                                        mapOf("label", "Hello! I'd like to have a flat white with oat milk, please.", "correct", true, "feedback", "Ótimo registro! Polidez natural e pedido claro."),
                                                        mapOf("label", "Give me one coffee immediately.", "correct", false, "feedback", "Muito imperativo! Prefira 'I'd like to have...' ou 'Could I get...'."),
                                                        mapOf("label", "Yes, I am a tourist from Brazil.", "correct", false, "feedback", "Não respondeu à pergunta do barista sobre o pedido.")
                                                )
                                        ),
                                        mapOf(
                                                "partnerLine", "Lovely choice! Is that going to be for here or to go?",
                                                "promptLabel", "Sua confirmação de consumo:",
                                                "choices", List.of(
                                                        mapOf("label", "To go, please! And here's a five, you can keep the change.", "correct", true, "feedback", "Perfeito! Você fechou a transação como um nativo."),
                                                        mapOf("label", "I don't know where is the hotel.", "correct", false, "feedback", "Fora de contexto: ele perguntou se é para consumir aqui ou para viagem."),
                                                        mapOf("label", "Yes, I drink coffee every day.", "correct", false, "feedback", "Ele espera saber 'for here' ou 'to go'.")
                                                )
                                        )
                                )
                        )),
                step(lesson, StepType.PRODUCTION, 8, "Produção Ativa Avaliada pelo LIE",
                        "Redija um pedido completo em inglês solicitando duas bebidas, especificando leite vegetal em uma delas, pedindo para viagem e finalizando com cortesia.",
                        mapOf(
                                "rubricPrompt", "Você e um colega entraram na cafeteria. Redija um pedido completo em inglês solicitando duas bebidas (ex.: cappuccino e espresso), especificando leite vegetal (oat/almond milk), pedindo para viagem e usando cortesia nativa.",
                                "placeholder", "Ex: Good morning! I'd like to have a flat white with oat milk and a double espresso, both to go, please. Keep the change!",
                                "criteriaHint", "Critérios LIE: Cortesia polida (I'd like / Could I / please), itens do pedido e consumo (to go / for here).",
                                "intentKeywords", List.of("coffee", "espresso", "cappuccino", "latte", "flat white", "tea", "milk", "oat", "almond"),
                                "accuracyKeywords", List.of("i'd like", "could i", "may i", "can i get", "please"),
                                "pragmaticKeywords", List.of("to go", "take away", "for here", "keep the change", "thank", "please"),
                                "successComment", "Produção Excepcional! Você combinou os chunks pragmáticos ('I'd like to have', 'to go', 'please') com fluidez e naturalidade.",
                                "partialComment", "Boa produção aprovada! Para nota máxima, inclua explicitamente 'to go' ou 'for here' e finalize com cortesia.",
                                "retryComment", "Sua frase ficou direta demais ou incompleta. Use 'I'd like to have' / 'Could I get', mencione as bebidas/leite e adicione 'to go, please'."
                        ))
        );
    }

    // =========================================================================
    // A2 LESSON 2: CHECKING INTO TEMPLE BAR HOTEL
    // =========================================================================
    private static List<LessonStep> buildHotelSteps(Lesson lesson) {
        return List.of(
                step(lesson, StepType.INPUT_READING, 1, "Cenário & Metas Comunicativas",
                        "Você acabou de chegar ao Temple Bar Hotel em Dublin após um voo longo e precisa realizar o check-in completo.",
                        mapOf(
                                "paragraphs", List.of(
                                        "Chegar cansado à recepção de um hotel internacional exige clareza: você precisa confirmar sua reserva pelo sobrenome, entender solicitações de caução (deposit) e checar serviços essenciais como Wi-Fi e café da manhã.",
                                        "Nesta aula de 15 minutos, você dominará expressões naturais de hospitalidade que tornam qualquer check-in rápido, cordial e livre de mal-entendidos."
                                ),
                                "goals", List.of(
                                        "Confirmar reservas com a preposição correta: \"I have a reservation under...\".",
                                        "Usar transições naturais como \"By the way\" para acrescentar perguntas úteis.",
                                        "Entregar documentos com elegância usando \"Here you go\" em vez de silêncio ou tradução literal.",
                                        "Conduzir um check-in real de 2 turnos solicitando informações de café da manhã e late checkout."
                                )
                        )),
                step(lesson, StepType.INPUT_LISTENING, 2, "Listening Ativo (Global)",
                        "Receptionist: Welcome to Temple Bar Hotel! Are you checking in today? Guest: Yes, I have a reservation under Pedro Silva for three nights. Receptionist: Excellent. Could I see your passport and a credit card for the deposit? Guest: Here you go. By the way, what time is breakfast served? Receptionist: Breakfast is on the first floor from seven to ten thirty, and the Wi-Fi password is on your keycard sleeve.",
                        mapOf(
                                "lines", List.of(
                                        mapOf("speaker", "Receptionist", "text", "Welcome to Temple Bar Hotel! Are you checking in today?"),
                                        mapOf("speaker", "Guest", "text", "Yes, I have a reservation under Pedro Silva for three nights."),
                                        mapOf("speaker", "Receptionist", "text", "Excellent. Could I see your passport and a credit card for the deposit?"),
                                        mapOf("speaker", "Guest", "text", "Here you go. By the way, what time is breakfast served?"),
                                        mapOf("speaker", "Receptionist", "text", "Breakfast is on the first floor from 7:00 to 10:30 AM, and the Wi-Fi password is on your keycard sleeve.")
                                ),
                                "highlights", List.of(
                                        mapOf("expr", "reservation under", "trans", "reserva em nome de", "ctx", "I have a reservation under Pedro Silva."),
                                        mapOf("expr", "Here you go", "trans", "Aqui está / pode pegar", "ctx", "Here you go — my passport and credit card."),
                                        mapOf("expr", "By the way", "trans", "A propósito / por falar nisso", "ctx", "By the way, what time is breakfast served?")
                                )
                        )),
                step(lesson, StepType.COMPREHENSION, 3, "Compreensão Situacional",
                        "Verifique se você captou todos os detalhes críticos do check-in.",
                        mapOf("questions", List.of(
                                mapOf("id", 1, "prompt", "1. Por quantas noites a reserva foi feita e sob qual nome?", "options", List.of(
                                        mapOf("text", "Três noites, em nome de Pedro Silva.", "correct", true, "explanation", "Correto! 'under Pedro Silva for three nights'."),
                                        mapOf("text", "Duas noites, em nome da empresa.", "correct", false, "explanation", "Incorreto: Ele especificou 'for three nights'."),
                                        mapOf("text", "Uma semana completa sem reserva prévia.", "correct", false, "explanation", "Incorreto: Ele já possuía reserva confirmada.")
                                )),
                                mapOf("id", 2, "prompt", "2. Para que a recepcionista pediu um cartão de crédito?", "options", List.of(
                                        mapOf("text", "Para a caução / garantia incidental do quarto (deposit).", "correct", true, "explanation", "Exato! 'a credit card for the deposit' é padrão em hotéis internacionais."),
                                        mapOf("text", "Para cobrar o café da manhã adiantado.", "correct", false, "explanation", "Incorreto: O pedido foi exclusivamente para o 'deposit'."),
                                        mapOf("text", "Para liberar o acesso ao elevador.", "correct", false, "explanation", "Incorreto: A chave do quarto (keycard) libera o elevador.")
                                )),
                                mapOf("id", 3, "prompt", "3. Onde o hóspede encontrará a senha do Wi-Fi?", "options", List.of(
                                        mapOf("text", "Impressa no envelope do cartão-chave (keycard sleeve).", "correct", true, "explanation", "Perfeito! 'on your keycard sleeve'."),
                                        mapOf("text", "No refeitório do primeiro andar.", "correct", false, "explanation", "Incorreto: O primeiro andar é onde o café da manhã é servido."),
                                        mapOf("text", "Enviada por SMS apenas no dia seguinte.", "correct", false, "explanation", "Incorreto: Ela já está disponível no porta-cartão entregue na recepção.")
                                ))
                        ))),
                step(lesson, StepType.CHUNKS, 4, "Laboratório de Chunks & FSRS",
                        "Domine as 5 estruturas essenciais de check-in e adicione-as ao seu FSRS v4.",
                        mapOf("chunks", List.of(
                                mapOf("id", "h1", "expression", "a reservation under", "translation", "uma reserva em nome de", "context", "I have a reservation under Silva for three nights.", "phoneticTip", "Nunca diga 'in the name of' em balcão — use 'under'"),
                                mapOf("id", "h2", "expression", "Here you go", "translation", "Aqui está (ao entregar algo)", "context", "Here you go, that's my passport and card.", "phoneticTip", "Ritmo leve e cordial: /hɪər jə ɡoʊ/"),
                                mapOf("id", "h3", "expression", "By the way", "translation", "A propósito / aproveitando", "context", "By the way, what time is breakfast served?", "phoneticTip", "Ótimo conector para emendar uma pergunta extra sem soar brusco"),
                                mapOf("id", "h4", "expression", "for the deposit", "translation", "para a caução / garantia", "context", "Could I take a credit card for the security deposit?", "phoneticTip", "Tônica na segunda sílaba: /dɪˈpɒzɪt/"),
                                mapOf("id", "h5", "expression", "late checkout", "translation", "saída estendida após o horário padrão", "context", "Would it be possible to request a late checkout on Sunday?", "phoneticTip", "Chunk indispensável para voos noturnos")
                        ))),
                step(lesson, StepType.LISTENING_BLANKS, 5, "Treino Auditivo Lacunado",
                        "Ouça as frases da recepção e escolha a palavra exata ouvida no áudio.",
                        mapOf("blanks", List.of(
                                mapOf("id", 1, "audioText", "Yes, I have a reservation under Pedro Silva for three nights.", "maskedSentence", "Yes, I have a reservation ________ Pedro Silva for three nights.", "missingWord", "under", "hint", "Preposição usada em inglês para indicar o titular de uma reserva", "options", List.of("under", "with", "into", "over")),
                                mapOf("id", 2, "audioText", "By the way, what time is breakfast served?", "maskedSentence", "By the way, what time is breakfast ________?", "missingWord", "served", "hint", "Particípio passado do verbo 'servir'", "options", List.of("served", "made", "eaten", "opened"))
                        ))),
                step(lesson, StepType.PRACTICE, 6, "Prática de Pragmática & Cortesia",
                        "Escolha a forma mais natural de lidar com cada momento na recepção do hotel.",
                        mapOf("scenarios", List.of(
                                mapOf("id", 1, "title", "Cenário 1: Identificando sua reserva", "instruction", "Como informar seu nome na recepção de maneira natural?", "options", List.of(
                                        mapOf("text", "Hi, I'm checking in. I have a reservation under Marina Costa.", "correct", true, "explanation", "Perfeito! Direto, idiomático e natural."),
                                        mapOf("text", "I bought room here with name Marina Costa.", "correct", false, "explanation", "Inadequado: Em inglês não 'compramos' um quarto na recepção — usamos 'have a reservation under'.")
                                )),
                                mapOf("id", 2, "title", "Cenário 2: Pedindo senha do Wi-Fi", "instruction", "Você quer saber a senha da internet sem interromper bruscamente:", "options", List.of(
                                        mapOf("text", "By the way, could you let me know the Wi-Fi password?", "correct", true, "explanation", "Excelente! 'By the way' + 'could you let me know' soa super polido."),
                                        mapOf("text", "Tell me Wi-Fi password now.", "correct", false, "explanation", "Inadequado: Imperativo brusco e sem artigo.")
                                )),
                                mapOf("id", 3, "title", "Cenário 3: Solicitando late checkout", "instruction", "Seu voo sai à noite e você quer ficar no quarto até 14h:", "options", List.of(
                                        mapOf("text", "Would it be possible to arrange a late checkout around 2 PM?", "correct", true, "explanation", "Excelente! 'Would it be possible to...' abre portas na hotelaria."),
                                        mapOf("text", "I will stay until 2 PM because my flight is late.", "correct", false, "explanation", "Inadequado: Impor o horário em vez de solicitar gera atrito com a recepção.")
                                ))
                        ))),
                step(lesson, StepType.ROLEPLAY, 7, "Simulação Ativa na Recepção",
                        "Conduza os 2 turnos do check-in no Temple Bar Hotel.",
                        mapOf(
                                "partnerName", "Receptionist (Temple Bar Hotel)",
                                "turns", List.of(
                                        mapOf(
                                                "partnerLine", "Good evening! Welcome to Temple Bar Hotel. Are you checking in with us tonight?",
                                                "promptLabel", "Sua resposta na recepção:",
                                                "choices", List.of(
                                                        mapOf("label", "Yes, good evening! I have a reservation under my name for three nights.", "correct", true, "feedback", "Impecável! Claro, cordial e no padrão da hotelaria."),
                                                        mapOf("label", "Where is my bed? Give me the key.", "correct", false, "feedback", "Agressivo demais — primeiro confirme sua reserva com cortesia."),
                                                        mapOf("label", "No, I like Dublin very much.", "correct", false, "feedback", "Não confirmou o check-in nem a reserva.")
                                                )
                                        ),
                                        mapOf(
                                                "partnerLine", "Found it! Here is your keycard for room 304. Is there anything else I can help you with?",
                                                "promptLabel", "Aproveite para perguntar sobre café da manhã e Wi-Fi:",
                                                "choices", List.of(
                                                        mapOf("label", "Thank you! By the way, what time is breakfast served and what's the Wi-Fi password?", "correct", true, "feedback", "Excelente! Você usou 'By the way' e resolveu duas dúvidas de forma super fluida."),
                                                        mapOf("label", "Breakfast and internet, tell me.", "correct", false, "feedback", "Muito telegráfico — use uma pergunta completa com 'what time is...'."),
                                                        mapOf("label", "I already ate on the airplane yesterday.", "correct", false, "feedback", "Não solicitou as informações úteis para sua estadia.")
                                                )
                                        )
                                )
                        )),
                step(lesson, StepType.PRODUCTION, 8, "Produção Ativa Avaliada pelo LIE",
                        "Escreva sua fala completa de check-in confirmando a reserva, entregando o passaporte e perguntando sobre café da manhã ou Wi-Fi.",
                        mapOf(
                                "rubricPrompt", "Você chegou à recepção do hotel. Escreva uma resposta completa em inglês confirmando que tem uma reserva em seu nome, entregando o passaporte ('Here you go') e perguntando educadamente sobre o horário do café da manhã ou a senha do Wi-Fi.",
                                "placeholder", "Ex: Good evening! I have a reservation under Lucas Ferreira for two nights. Here you go, my passport. By the way, what time is breakfast served and could I get the Wi-Fi password?",
                                "criteriaHint", "Critérios LIE: 'reservation under', entrega cordial ('Here you go') e pergunta polida sobre breakfast/Wi-Fi.",
                                "intentKeywords", List.of("reservation", "check in", "checking in", "passport", "nights", "breakfast", "wi-fi", "wifi"),
                                "accuracyKeywords", List.of("under", "what time", "could i", "would it", "is breakfast"),
                                "pragmaticKeywords", List.of("here you go", "by the way", "please", "thank", "good evening", "hello"),
                                "successComment", "Check-in nota máxima! Você aplicou 'reservation under', 'Here you go' e 'By the way' com naturalidade de viajante experiente.",
                                "partialComment", "Ótima produção aprovada! Para nota máxima, inclua também 'By the way' ou 'Here you go' para soar ainda mais fluente.",
                                "retryComment", "Faltaram elementos essenciais do check-in. Inclua 'I have a reservation under...', mencione breakfast ou Wi-Fi e use marcadores de cortesia."
                        ))
        );
    }

    // =========================================================================
    // A2 LESSON 3 (NEW): AT THE PHARMACY & DESCRIBING SYMPTOMS
    // =========================================================================
    private static List<LessonStep> buildPharmacySteps(Lesson lesson) {
        return List.of(
                step(lesson, StepType.INPUT_READING, 1, "Cenário & Metas Comunicativas",
                        "Você está viajando no exterior, acordou com dor de garganta e febre baixa, e precisa de orientação em uma farmácia.",
                        mapOf(
                                "paragraphs", List.of(
                                        "Em português dizemos 'Estou com febre' ou 'Estou com dor de cabeça'. A tradução literal 'I am with fever' é um dos erros L1 mais clássicos de brasileiros! Em inglês, sintomas usam SEMPRE o verbo 'have' + artigo indefinido: 'I have a fever', 'I have a sore throat', 'I have a headache'.",
                                        "Nesta aula A2 de 15 minutos, você aprenderá a descrever sintomas com clareza, pedir medicamentos sem receita ('over-the-counter') e confirmar dosagem e contraindicações com o farmacêutico."
                                ),
                                "goals", List.of(
                                        "Eliminar 'I am with...' substituindo por 'I have a fever / a headache / a sore throat'.",
                                        "Informar há quanto tempo os sintomas começaram ('since yesterday', 'for two days').",
                                        "Pedir recomendação de medicamento sem receita ('over-the-counter medicine').",
                                        "Confirmar a posologia correta ('How often should I take this?')."
                                )
                        )),
                step(lesson, StepType.INPUT_LISTENING, 2, "Listening Ativo (Global)",
                        "Pharmacist: Hello! How can I help you today? Customer: Hi! I'm not feeling well. I've had a sore throat and a mild fever since yesterday morning. Pharmacist: I'm sorry to hear that. Do you have any drug allergies? Customer: No allergies at all. Could you recommend something over the counter? Pharmacist: Sure — take two of these tablets every six hours with water, and avoid driving if they make you drowsy.",
                        mapOf(
                                "lines", List.of(
                                        mapOf("speaker", "Pharmacist", "text", "Hello! How can I help you today?"),
                                        mapOf("speaker", "Customer", "text", "Hi! I'm not feeling well. I've had a sore throat and a mild fever since yesterday morning."),
                                        mapOf("speaker", "Pharmacist", "text", "I'm sorry to hear that. Do you have any drug allergies?"),
                                        mapOf("speaker", "Customer", "text", "No allergies at all. Could you recommend something over the counter?"),
                                        mapOf("speaker", "Pharmacist", "text", "Sure — take two of these tablets every six hours with water, and avoid driving if they make you drowsy.")
                                ),
                                "highlights", List.of(
                                        mapOf("expr", "a sore throat", "trans", "dor de garganta", "ctx", "I have a sore throat and a mild fever."),
                                        mapOf("expr", "over the counter", "trans", "sem necessidade de receita médica", "ctx", "Could you recommend something over the counter?"),
                                        mapOf("expr", "every six hours", "trans", "a cada seis horas", "ctx", "Take two tablets every six hours with water."),
                                        mapOf("expr", "make you drowsy", "trans", "dar sono / causar sonolência", "ctx", "Avoid driving if these tablets make you drowsy.")
                                )
                        )),
                step(lesson, StepType.COMPREHENSION, 3, "Compreensão Situacional",
                        "Confirme sua compreensão dos sintomas e das orientações médicas.",
                        mapOf("questions", List.of(
                                mapOf("id", 1, "prompt", "1. Quais sintomas o cliente descreveu e desde quando os sente?", "options", List.of(
                                        mapOf("text", "Dor de garganta e febre leve desde ontem de manhã.", "correct", true, "explanation", "Correto! 'a sore throat and a mild fever since yesterday morning'."),
                                        mapOf("text", "Dor de dente forte há duas semanas.", "correct", false, "explanation", "Incorreto: Os sintomas são dor de garganta e febre leve desde ontem."),
                                        mapOf("text", "Alergia na pele após comer frutos do mar.", "correct", false, "explanation", "Incorreto: Ele afirmou não ter nenhuma alergia a medicamentos.")
                                )),
                                mapOf("id", 2, "prompt", "2. O que significa pedir um remédio 'over the counter'?", "options", List.of(
                                        mapOf("text", "Um medicamento vendido livremente sem receita médica.", "correct", true, "explanation", "Exato! 'Over-the-counter (OTC)' contrasta com 'prescription medicine' (com receita)."),
                                        mapOf("text", "Um remédio gratuito distribuído pelo hospital.", "correct", false, "explanation", "Incorreto: Refere-se à dispensa de receita médica."),
                                        mapOf("text", "Um remédio que deve ser tomado em pé no balcão.", "correct", false, "explanation", "Incorreto: É uma expressão idiomática do setor farmacêutico.")
                                )),
                                mapOf("id", 3, "prompt", "3. Qual foi a orientação de segurança dada pelo farmacêutico?", "options", List.of(
                                        mapOf("text", "Tomar 2 comprimidos a cada 6 horas com água e evitar dirigir se sentir sonolência.", "correct", true, "explanation", "Perfeito! 'drowsy' significa sonolento — aviso clássico em bulas em inglês."),
                                        mapOf("text", "Tomar 6 comprimidos de uma vez antes de dormir.", "correct", false, "explanation", "Incorreto: São 2 comprimidos a cada 6 horas."),
                                        mapOf("text", "Evitar beber água durante o tratamento.", "correct", false, "explanation", "Incorreto: Ele instruiu tomar 'with water'.")
                                ))
                        ))),
                step(lesson, StepType.CHUNKS, 4, "Laboratório de Chunks & FSRS",
                        "Adicione ao seu FSRS v4 os 5 blocos essenciais de saúde em viagem.",
                        mapOf("chunks", List.of(
                                mapOf("id", "a2l3c1", "expression", "I have a sore throat / a fever", "translation", "Estou com dor de garganta / febre", "context", "I have a sore throat and a mild fever.", "phoneticTip", "Nunca diga 'I am with fever' — sintomas usam 'I have a...'"),
                                mapOf("id", "a2l3c2", "expression", "over the counter", "translation", "sem receita médica (venda livre)", "context", "Is there anything over the counter for a headache?", "phoneticTip", "Sigla muito vista em farmácias nos EUA/UK: OTC"),
                                mapOf("id", "a2l3c3", "expression", "How often should I take this?", "translation", "Com que frequência devo tomar isto?", "context", "Thanks! How often should I take these tablets?", "phoneticTip", "Use 'take' (nunca 'drink' ou 'eat') para remédios!"),
                                mapOf("id", "a2l3c4", "expression", "Does it cause drowsiness?", "translation", "Isso dá sono / causa sonolência?", "context", "I have a flight today — does this cause drowsiness?", "phoneticTip", "Procure 'non-drowsy' na caixa se quiser remédio que não dá sono"),
                                mapOf("id", "a2l3c5", "expression", "since yesterday morning", "translation", "desde ontem de manhã", "context", "I've had this cough since yesterday morning.", "phoneticTip", "'Since' + ponto de início; 'for' + duração ('for two days')")
                        ))),
                step(lesson, StepType.LISTENING_BLANKS, 5, "Treino Auditivo Lacunado",
                        "Ouça as falas na farmácia e escolha a palavra exata.",
                        mapOf("blanks", List.of(
                                mapOf("id", 1, "audioText", "I have a sore throat and a mild fever.", "maskedSentence", "I have a ________ throat and a mild fever.", "missingWord", "sore", "hint", "Adjetivo usado para garganta inflamada/dolorida", "options", List.of("sore", "pain", "hurt", "sick")),
                                mapOf("id", 2, "audioText", "Take two tablets every six hours with water.", "maskedSentence", "________ two tablets every six hours with water.", "missingWord", "Take", "hint", "Verbo correto em inglês para 'tomar remédio'", "options", List.of("Take", "Drink", "Eat", "Make"))
                        ))),
                step(lesson, StepType.PRACTICE, 6, "Prática de Precisão Médica (PT → EN)",
                        "Evite traduções literais perigosas ao falar de sintomas e medicamentos.",
                        mapOf("scenarios", List.of(
                                mapOf("id", 1, "title", "Cenário 1: Descrevendo febre e dor de cabeça", "instruction", "Como informar corretamente seus sintomas no balcão da farmácia?", "options", List.of(
                                        mapOf("text", "I have a bad headache and a mild fever since yesterday.", "correct", true, "explanation", "Perfeito! 'I have a...' + artigo indefinido 'a' é o padrão exato."),
                                        mapOf("text", "I am with pain of head and fever.", "correct", false, "explanation", "Armadilha PT→EN: nunca traduza 'estou com' como 'I am with' para sintomas.")
                                )),
                                mapOf("id", 2, "title", "Cenário 2: Perguntando sobre a dosagem", "instruction", "Você quer saber se precisa tomar o remédio com comida:", "options", List.of(
                                        mapOf("text", "Should I take this with food, and how often?", "correct", true, "explanation", "Excelente! Em inglês sempre 'take medicine' — nunca 'drink medicine'."),
                                        mapOf("text", "Do I drink this pill with lunch?", "correct", false, "explanation", "Incorreto: Em inglês não 'bebemos' comprimidos — usamos sempre o verbo 'take'.")
                                )),
                                mapOf("id", 3, "title", "Cenário 3: Pedindo versão que não dá sono", "instruction", "Você precisa trabalhar hoje e quer um antialérgico sem sonolência:", "options", List.of(
                                        mapOf("text", "Do you have a non-drowsy option over the counter?", "correct", true, "explanation", "Perfeito! 'Non-drowsy' é exatamente o termo impresso nas embalagens."),
                                        mapOf("text", "Give me medicine without sleep.", "correct", false, "explanation", "Inadequado: Muito literal — prefira 'non-drowsy option'.")
                                ))
                        ))),
                step(lesson, StepType.ROLEPLAY, 7, "Simulação Ativa na Farmácia",
                        "Descreva seus sintomas e tire dúvidas de dosagem em 2 turnos.",
                        mapOf(
                                "partnerName", "Pharmacist (City Pharmacy)",
                                "turns", List.of(
                                        mapOf(
                                                "partnerLine", "Hi there! Welcome to the pharmacy. What seems to be the trouble today?",
                                                "promptLabel", "Explique seus sintomas e peça algo sem receita:",
                                                "choices", List.of(
                                                        mapOf("label", "Hi! I have a sore throat and a mild fever since yesterday. Could you recommend something over the counter?", "correct", true, "feedback", "Impecável! Sintomas claros, sem erro L1 e pedido polido."),
                                                        mapOf("label", "I am with fever and throat pain. Give medicine.", "correct", false, "feedback", "Evite 'I am with' e imperativo: use 'I have a sore throat and a fever'."),
                                                        mapOf("label", "I'm fine, just walking around.", "correct", false, "feedback", "Você precisa descrever seus sintomas para receber orientação.")
                                                )
                                        ),
                                        mapOf(
                                                "partnerLine", "These lozenges and fever tablets work really well. Do you have any allergies or questions about the dosage?",
                                                "promptLabel", "Confirme alergias e pergunte frequência e sonolência:",
                                                "choices", List.of(
                                                        mapOf("label", "No allergies! How often should I take them, and do they cause drowsiness?", "correct", true, "feedback", "Excelente! Você usou 'take', 'How often' e 'drowsiness' com total segurança."),
                                                        mapOf("label", "How many times I drink this?", "correct", false, "feedback", "Use 'How often should I take them?' — nunca 'drink' para comprimidos."),
                                                        mapOf("label", "I don't care about dosage.", "correct", false, "feedback", "Confirmar posologia é essencial na farmácia!")
                                                )
                                        )
                                )
                        )),
                step(lesson, StepType.PRODUCTION, 8, "Produção Ativa Avaliada pelo LIE",
                        "Escreva 2 a 3 frases explicando seus sintomas ao farmacêutico, pedindo um medicamento sem receita e perguntando a frequência de uso.",
                        mapOf(
                                "rubricPrompt", "Você entrou em uma farmácia no exterior sentindo dor de garganta ou dor de cabeça desde ontem. Escreva 2 a 3 frases em inglês descrevendo seus sintomas com 'I have a...', pedindo algo 'over the counter' e perguntando 'How often should I take...'.",
                                "placeholder", "Ex: Hello! I have a sore throat and a headache since yesterday. Could you recommend something over the counter? How often should I take it?",
                                "criteriaHint", "Critérios LIE: Sintomas corretos ('I have a...'), pedido 'over the counter' e pergunta com 'take' / 'how often'.",
                                "intentKeywords", List.of("sore throat", "fever", "headache", "cough", "cold", "symptoms", "allergy", "allergies", "drowsy"),
                                "accuracyKeywords", List.of("i have a", "i've had", "over the counter", "how often", "should i take"),
                                "pragmaticKeywords", List.of("hello", "hi", "could you", "please", "thank", "recommend"),
                                "successComment", "Excelente precisão! Você superou a armadilha 'I am with' e conduziu uma consulta farmacêutica completa em inglês.",
                                "partialComment", "Boa produção aprovada! Para nota máxima, pergunte explicitamente a frequência usando 'How often should I take...'.",
                                "retryComment", "Descreva os sintomas com 'I have a sore throat / fever / headache', peça algo 'over the counter' e pergunte 'How often should I take it?'."
                        ))
        );
    }

    // =========================================================================
    // A2 LESSON 4: MAKING SMALL TALK AT AN INTERNATIONAL MEETUP
    // =========================================================================
    private static List<LessonStep> buildMeetupSteps(Lesson lesson) {
        return List.of(
                step(lesson, StepType.INPUT_READING, 1, "Cenário & Metas Comunicativas",
                        "Você está em um meetup internacional de tecnologia e design em Londres e quer iniciar conversas genuínas.",
                        mapOf(
                                "paragraphs", List.of(
                                        "Em eventos internacionais em Londres ou Nova York, começar uma conversa com 'What is your job?' soa frio e burocrático. Nativos usam abridores leves baseados no contexto do evento e devolvem perguntas abertas.",
                                        "Nesta aula de 20 minutos, você aprenderá a quebrar o gelo com naturalidade, explicar sua área sem parecer um currículo falado e encerrar conversas com elegância."
                                ),
                                "goals", List.of(
                                        "Usar abridores naturais como \"What brings you to this event?\" em vez de perguntas robóticas.",
                                        "Apresentar seu trabalho com fluência usando \"I work in...\" / \"I'm based in...\".",
                                        "Demonstrar escuta ativa com reações genuínas (\"That sounds fascinating!\", \"How did you get into that?\").",
                                        "Fazer uma transição educada para circular pelo evento sem constrangimento."
                                )
                        )),
                step(lesson, StepType.INPUT_LISTENING, 2, "Listening Ativo (Global)",
                        "Claire: Hi there! Mind if I join this table? Great keynote, wasn't it? You: Not at all, please! Yes, it was super insightful. I'm Alex, by the way. What brings you to the meetup? Claire: Nice to meet you, Alex! I'm Claire. I work in product design here in London, and I came to connect with AI builders. What about you? You: I'm a software engineer based in São Paulo, visiting London for the week. How did you get into product design?",
                        mapOf(
                                "lines", List.of(
                                        mapOf("speaker", "Claire", "text", "Hi there! Mind if I join this table? Great keynote, wasn't it?"),
                                        mapOf("speaker", "Alex", "text", "Not at all, please! Yes, it was super insightful. I'm Alex, by the way. What brings you to the meetup?"),
                                        mapOf("speaker", "Claire", "text", "Nice to meet you, Alex! I'm Claire. I work in product design here in London, and I came to connect with AI builders. What about you?"),
                                        mapOf("speaker", "Alex", "text", "I'm a software engineer based in São Paulo, visiting London for the week. How did you get into product design?")
                                ),
                                "highlights", List.of(
                                        mapOf("expr", "Mind if I join", "trans", "Se importa se eu me juntar?", "ctx", "Mind if I join this table?"),
                                        mapOf("expr", "What brings you", "trans", "O que te traz aqui?", "ctx", "What brings you to the meetup tonight?"),
                                        mapOf("expr", "based in", "trans", "morando / sediado em", "ctx", "I'm a software engineer based in São Paulo.")
                                )
                        )),
                step(lesson, StepType.COMPREHENSION, 3, "Compreensão Situacional",
                        "Confirme sua leitura dos sinais sociais e informações do diálogo.",
                        mapOf("questions", List.of(
                                mapOf("id", 1, "prompt", "1. Como Claire quebrou o gelo ao se aproximar da mesa?", "options", List.of(
                                        mapOf("text", "Pediu licença educadamente e comentou sobre a palestra principal (keynote).", "correct", true, "explanation", "Correto! Comentar algo compartilhado no ambiente ('Great keynote, wasn't it?') é o melhor quebra-gelo."),
                                        mapOf("text", "Perguntou imediatamente o salário e a empresa de Alex.", "correct", false, "explanation", "Incorreto: Ela começou com leveza comentando a palestra."),
                                        mapOf("text", "Entregou um panfleto comercial sem se apresentar.", "correct", false, "explanation", "Incorreto: Ela puxou conversa genuína primeiro.")
                                )),
                                mapOf("id", 2, "prompt", "2. Por que Claire compareceu ao meetup?", "options", List.of(
                                        mapOf("text", "Para se conectar com pessoas construindo projetos de IA.", "correct", true, "explanation", "Exato! 'I came to connect with AI builders'."),
                                        mapOf("text", "Porque ela era a palestrante de abertura.", "correct", false, "explanation", "Incorreto: Ela elogiou a palestra como participante."),
                                        mapOf("text", "Porque estava procurando um hotel perto dali.", "correct", false, "explanation", "Incorreto: Ela mora e trabalha em Londres.")
                                )),
                                mapOf("id", 3, "prompt", "3. Que estratégia Alex usou para manter a conversa viva ao final?", "options", List.of(
                                        mapOf("text", "Fez uma pergunta aberta sobre a trajetória dela ('How did you get into...').", "correct", true, "explanation", "Perfeito! Perguntas de trajetória convidam histórias reais em vez de respostas 'sim/não'."),
                                        mapOf("text", "Respondeu apenas 'Yes' e olhou para o celular.", "correct", false, "explanation", "Incorreto: Ele devolveu uma pergunta engajada."),
                                        mapOf("text", "Mudou de assunto falando do clima de forma abrupta.", "correct", false, "explanation", "Incorreto: Ele aprofundou o interesse profissional que ela compartilhou.")
                                ))
                        ))),
                step(lesson, StepType.CHUNKS, 4, "Laboratório de Chunks & FSRS",
                        "Salve os 5 chunks mais naturais para networking global no FSRS v4.",
                        mapOf("chunks", List.of(
                                mapOf("id", "m1", "expression", "What brings you here?", "translation", "O que te traz aqui?", "context", "What brings you to the London meetup tonight?", "phoneticTip", "Muito mais leve e caloroso que 'Why did you come?'"),
                                mapOf("id", "m2", "expression", "Mind if I join you?", "translation", "Se importa se eu me juntar a vocês?", "context", "Hi there! Mind if I join this table?", "phoneticTip", "Lembre-se: a resposta positiva é 'Not at all!' (De jeito nenhum!)"),
                                mapOf("id", "m3", "expression", "I'm based in...", "translation", "Eu moro / atuo a partir de...", "context", "I'm based in São Paulo, working with remote teams.", "phoneticTip", "Padrão executivo e remoto global: /aɪm beɪst ɪn/"),
                                mapOf("id", "m4", "expression", "How did you get into...?", "translation", "Como você começou na área de...?", "context", "How did you get into product design?", "phoneticTip", "Gera conversa rica com qualquer interlocutor"),
                                mapOf("id", "m5", "expression", "It was lovely chatting with you", "translation", "Foi ótimo conversar com você", "context", "It was lovely chatting with you — let's stay in touch on LinkedIn!", "phoneticTip", "Fechamento elegante para circular pelo evento")
                        ))),
                step(lesson, StepType.LISTENING_BLANKS, 5, "Treino Auditivo Lacunado",
                        "Identifique a palavra exata em dois trechos rápidos de networking.",
                        mapOf("blanks", List.of(
                                mapOf("id", 1, "audioText", "What brings you to the meetup tonight?", "maskedSentence", "What ________ you to the meetup tonight?", "missingWord", "brings", "hint", "Verbo que significa 'traz' no abridor clássico de eventos", "options", List.of("brings", "takes", "puts", "carries")),
                                mapOf("id", 2, "audioText", "I am a software engineer based in London.", "maskedSentence", "I am a software engineer ________ in London.", "missingWord", "based", "hint", "Adjetivo/particípio usado para dizer onde você reside/atua", "options", List.of("based", "lived", "stayed", "worked"))
                        ))),
                step(lesson, StepType.PRACTICE, 6, "Prática de Pragmática Social",
                        "Escolha a resposta socialmente mais hábil em cada situação do evento.",
                        mapOf("scenarios", List.of(
                                mapOf("id", 1, "title", "Cenário 1: Respondendo a 'Mind if I join you?'", "instruction", "Alguém pergunta se você se importa caso ela sente à sua mesa e você QUER que ela sente:", "options", List.of(
                                        mapOf("text", "Not at all, please go ahead!", "correct", true, "explanation", "Exato! 'Not at all' significa 'Não me importo nem um pouco — fique à vontade!'."),
                                        mapOf("text", "Yes, I mind! Sit here.", "correct", false, "explanation", "Atenção ao falso amigo pragmático: 'Yes, I mind' significa que você SE incomoda!")
                                )),
                                mapOf("id", 2, "title", "Cenário 2: Perguntando sobre a área da pessoa", "instruction", "Como perguntar o que a pessoa faz sem soar como um interrogatório?", "options", List.of(
                                        mapOf("text", "So what kind of projects have you been working on lately?", "correct", true, "explanation", "Brilhante! Pergunta aberta, acolhedora e moderna."),
                                        mapOf("text", "What is your profession and company name?", "correct", false, "explanation", "Inadequado: Soa como formulário de imigração.")
                                )),
                                mapOf("id", 3, "title", "Cenário 3: Encerrando a conversa com classe", "instruction", "Você quer buscar uma água e conversar com outras pessoas mantendo a simpatia:", "options", List.of(
                                        mapOf("text", "It was lovely chatting with you! Let's connect on LinkedIn before I grab a quick drink.", "correct", true, "explanation", "Perfeito! Valoriza o papo, cria ponte futura e sai com elegância."),
                                        mapOf("text", "I am going to talk to other people now, bye.", "correct", false, "explanation", "Inadequado: Direto demais, pode soar desinteressado.")
                                ))
                        ))),
                step(lesson, StepType.ROLEPLAY, 7, "Simulação Ativa no Meetup",
                        "Conduza 2 turnos espontâneos de networking em Londres.",
                        mapOf(
                                "partnerName", "Claire (Product Designer, London)",
                                "turns", List.of(
                                        mapOf(
                                                "partnerLine", "Hi there! Mind if I join this table? That AI keynote was fascinating, wasn't it?",
                                                "promptLabel", "Sua resposta acolhedora e apresentação:",
                                                "choices", List.of(
                                                        mapOf("label", "Not at all, please! Yes, it was super insightful. What brings you to the meetup tonight?", "correct", true, "feedback", "Excelente! Acolhedor, natural e já devolve a bola com elegância."),
                                                        mapOf("label", "Yes, I mind. The speech was loud.", "correct", false, "feedback", "'Yes, I mind' indica que você não quer companhia! Use 'Not at all'."),
                                                        mapOf("label", "My name is Alex. Good night.", "correct", false, "feedback", "'Good night' soa como despedida! Prefira 'Good evening' ou 'Hi there'.")
                                                )
                                        ),
                                        mapOf(
                                                "partnerLine", "I work in product design here in Shoreditch. What about you — are you based in London too?",
                                                "promptLabel", "Compartilhe de onde vem e aprofunde a conversa:",
                                                "choices", List.of(
                                                        mapOf("label", "I'm actually based in Brazil, just visiting London this week! How did you get into product design?", "correct", true, "feedback", "Perfeito! Você usou 'based in' e fez uma ótima pergunta aberta."),
                                                        mapOf("label", "No, I live far away.", "correct", false, "feedback", "Resposta curta demais — fechou a conversa sem convidar continuidade."),
                                                        mapOf("label", "Design is drawing pictures, right?", "correct", false, "feedback", "Tom reducionista que quebra o rapport em um evento profissional.")
                                                )
                                        )
                                )
                        )),
                step(lesson, StepType.PRODUCTION, 8, "Produção Ativa Avaliada pelo LIE",
                        "Escreva uma apresentação natural de 2 a 3 frases para iniciar conversa no meetup, dizendo onde você atua e devolvendo uma pergunta aberta.",
                        mapOf(
                                "rubricPrompt", "Imagine que você acabou de conhecer um profissional internacional em Londres. Escreva uma fala natural de 2 a 3 frases apresentando-se, dizendo onde você é baseado ('based in') ou com o que trabalha, e devolvendo uma pergunta aberta ('What brings you...' ou 'How did you get into...').",
                                "placeholder", "Ex: Hi there! I'm Pedro, a developer based in São Paulo visiting London for the conference. What brings you to the meetup tonight?",
                                "criteriaHint", "Critérios LIE: Apresentação leve, 'based in' / 'work in' e uma pergunta aberta de conexão.",
                                "intentKeywords", List.of("based in", "work in", "work as", "visiting", "meetup", "event", "conference", "developer", "engineer", "designer", "student"),
                                "accuracyKeywords", List.of("what brings you", "how did you", "what about you", "what kind of", "are you"),
                                "pragmaticKeywords", List.of("hi", "hello", "nice to meet", "lovely", "by the way", "great"),
                                "successComment", "Excelente fluência social! Sua apresentação soa calorosa, confiante e convida uma conversa genuína.",
                                "partialComment", "Boa produção aprovada! Para nota máxima, capriche na pergunta aberta de retorno ('What brings you...').",
                                "retryComment", "Inclua uma saudação calorosa, diga onde é baseado ('based in') ou sua área, e faça uma pergunta aberta para o interlocutor."
                        ))
        );
    }

    // =========================================================================
    // A2 LESSON 5 (NEW): WEEKEND PLANS & MAKING INVITATIONS
    // =========================================================================
    private static List<LessonStep> buildWeekendPlansSteps(Lesson lesson) {
        return List.of(
                step(lesson, StepType.INPUT_READING, 1, "Cenário & Metas Comunicativas",
                        "É sexta-feira à tarde e você conversa com seu colega Sam sobre planos para o fim de semana.",
                        mapOf(
                                "paragraphs", List.of(
                                        "Combinar planos sociais em inglês traz dois desafios centrais no nível A2: usar 'be going to' para planos já decididos e dominar a diferença entre 'make' e 'do' ('make plans', 'make dinner', 'do the laundry', 'do some exercise') — já que ambos viram 'fazer' em português.",
                                        "Nesta lição de 15 minutos, você vai aprender a convidar alguém sem pressão ('Are you up for...?'), aceitar com entusiasmo ('Sounds great!') e recusar com elegância deixando a porta aberta ('Rain check?')."
                                ),
                                "goals", List.of(
                                        "Diferenciar colocações essenciais de 'make' ('make plans', 'make dinner') vs 'do' ('do laundry', 'do yoga').",
                                        "Expressar intenções futuras com 'be going to' ('I'm going to visit...').",
                                        "Fazer convites leves usando 'Would you like to...?' ou 'Are you up for...?'.",
                                        "Recusar um convite educadamente propondo outra data ('I'd love to, but... How about next week?')."
                                )
                        )),
                step(lesson, StepType.INPUT_LISTENING, 2, "Listening Ativo (Global)",
                        "Sam: Hey! Have you made any plans for the weekend yet? Nina: Nothing huge — on Saturday morning I'm going to do some laundry and go for a run. In the evening I'm going to make dinner for a few friends. Sam: Nice! Are you up for catching a movie on Sunday afternoon? Nina: That sounds great! Let's check the showtimes and grab a bite afterwards.",
                        mapOf(
                                "lines", List.of(
                                        mapOf("speaker", "Sam", "text", "Hey! Have you made any plans for the weekend yet?"),
                                        mapOf("speaker", "Nina", "text", "Nothing huge — on Saturday morning I'm going to do some laundry and go for a run. In the evening I'm going to make dinner for a few friends."),
                                        mapOf("speaker", "Sam", "text", "Nice! Are you up for catching a movie on Sunday afternoon?"),
                                        mapOf("speaker", "Nina", "text", "That sounds great! Let's check the showtimes and grab a bite afterwards.")
                                ),
                                "highlights", List.of(
                                        mapOf("expr", "make plans", "trans", "fazer planos (sempre com 'make')", "ctx", "Have you made any plans for the weekend?"),
                                        mapOf("expr", "do some laundry", "trans", "lavar roupa (tarefas domésticas usam 'do')", "ctx", "I'm going to do some laundry on Saturday."),
                                        mapOf("expr", "Are you up for...?", "trans", "Você anima / topa...?", "ctx", "Are you up for catching a movie on Sunday?"),
                                        mapOf("expr", "grab a bite", "trans", "comer algo rápido / fazer um lanche", "ctx", "Let's grab a bite after the movie.")
                                )
                        )),
                step(lesson, StepType.COMPREHENSION, 3, "Compreensão Situacional",
                        "Confirme sua compreensão dos planos de sábado e domingo.",
                        mapOf("questions", List.of(
                                mapOf("id", 1, "prompt", "1. O que Nina planeja fazer no sábado de manhã e à noite?", "options", List.of(
                                        mapOf("text", "De manhã lavar roupa e correr; à noite preparar jantar para amigos.", "correct", true, "explanation", "Correto! 'do some laundry and go for a run' + 'make dinner for a few friends'."),
                                        mapOf("text", "Trabalhar o dia inteiro no escritório.", "correct", false, "explanation", "Incorreto: Ela tem planos pessoais e sociais no sábado."),
                                        mapOf("text", "Viajar para a praia de madrugada.", "correct", false, "explanation", "Incorreto: Ela ficará na cidade e verá Sam no domingo.")
                                )),
                                mapOf("id", 2, "prompt", "2. Que convite Sam fez para domingo à tarde?", "options", List.of(
                                        mapOf("text", "Ir assistir a um filme no cinema ('catching a movie').", "correct", true, "explanation", "Exato! 'Are you up for catching a movie on Sunday afternoon?'."),
                                        mapOf("text", "Ajudá-lo a fazer mudança de apartamento.", "correct", false, "explanation", "Incorreto: O convite é para ir ao cinema."),
                                        mapOf("text", "Jogar futebol no sábado de manhã.", "correct", false, "explanation", "Incorreto: O convite é para domingo à tarde.")
                                )),
                                mapOf("id", 3, "prompt", "3. O que significa 'grab a bite afterwards'?", "options", List.of(
                                        mapOf("text", "Comer alguma coisa / fazer um lanche depois do filme.", "correct", true, "explanation", "Perfeito! 'Grab a bite' é uma das expressões mais usadas no inglês cotidiano."),
                                        mapOf("text", "Voltar imediatamente para casa sem jantar.", "correct", false, "explanation", "Incorreto: Eles combinam de comer algo juntos depois."),
                                        mapOf("text", "Comprar pipoca antes do filme começar.", "correct", false, "explanation", "Incorreto: 'Afterwards' significa depois.")
                                ))
                        ))),
                step(lesson, StepType.CHUNKS, 4, "Laboratório de Chunks & FSRS",
                        "Salve os 5 chunks sociais e de colocações 'make vs do' no FSRS v4.",
                        mapOf("chunks", List.of(
                                mapOf("id", "a2l5c1", "expression", "make plans / make dinner", "translation", "fazer planos / preparar o jantar", "context", "I haven't made any plans for Sunday yet.", "phoneticTip", "'Make' = criar ou planejar algo novo (plans, dinner, coffee, a decision)"),
                                mapOf("id", "a2l5c2", "expression", "do laundry / do exercise", "translation", "lavar roupa / fazer exercício", "context", "I need to do some laundry before going out.", "phoneticTip", "'Do' = tarefas, rotina e atividades (laundry, dishes, homework, yoga)"),
                                mapOf("id", "a2l5c3", "expression", "Are you up for...?", "translation", "Você topa / está a fim de...?", "context", "Are you up for grabbing coffee on Saturday?", "phoneticTip", "Após 'for', o verbo seguinte sempre termina em '-ing' ('catching', 'grabbing')"),
                                mapOf("id", "a2l5c4", "expression", "grab a bite", "translation", "comer alguma coisa / fazer um lanche", "context", "Let's grab a bite after the movie!", "phoneticTip", "Natural e descontraído entre amigos ou colegas"),
                                mapOf("id", "a2l5c5", "expression", "I'd love to, but...", "translation", "Eu adoraria, mas...", "context", "I'd love to, but I'm visiting my family — how about next weekend?", "phoneticTip", "A maneira mais cordial de recusar um convite sem soar frio")
                        ))),
                step(lesson, StepType.LISTENING_BLANKS, 5, "Treino Auditivo Lacunado",
                        "Ouça as frases sobre planos e escolha a colocação correta ('make' vs 'do').",
                        mapOf("blanks", List.of(
                                mapOf("id", 1, "audioText", "Have you made any plans for the weekend yet?", "maskedSentence", "Have you ________ any plans for the weekend yet?", "missingWord", "made", "hint", "Particípio do verbo que combina com 'plans'", "options", List.of("made", "done", "created", "built")),
                                mapOf("id", 2, "audioText", "Are you up for catching a movie on Sunday?", "maskedSentence", "Are you ________ for catching a movie on Sunday?", "missingWord", "up", "hint", "Preposição da expressão 'estar a fim / topar'", "options", List.of("up", "on", "in", "out"))
                        ))),
                step(lesson, StepType.PRACTICE, 6, "Prática de Make vs Do & Convites",
                        "Escolha a opção natural em cada situação social.",
                        mapOf("scenarios", List.of(
                                mapOf("id", 1, "title", "Cenário 1: Escolhendo 'make' ou 'do'", "instruction", "Qual frase usa corretamente 'make' e 'do' para falar do sábado?", "options", List.of(
                                        mapOf("text", "First I'll do the laundry, then I'm going to make dinner.", "correct", true, "explanation", "Impecável! Tarefa doméstica = 'do the laundry'; cozinhar/criar refeição = 'make dinner'."),
                                        mapOf("text", "First I'll make the laundry, then I'm going to do dinner.", "correct", false, "explanation", "Invertido! 'Laundry' sempre usa 'do' e 'dinner' usa 'make'.")
                                )),
                                mapOf("id", 2, "title", "Cenário 2: Recusando um convite com elegância", "instruction", "Um amigo convida você para sair no sábado, mas você já tem compromisso:", "options", List.of(
                                        mapOf("text", "I'd love to, but I'm already booked on Saturday. How about Sunday instead?", "correct", true, "explanation", "Perfeito! Demonstra interesse ('I'd love to') e já propõe alternativa."),
                                        mapOf("text", "No, I can't. Busy.", "correct", false, "explanation", "Seco demais — pode parecer falta de interesse na amizade.")
                                )),
                                mapOf("id", 3, "title", "Cenário 3: Convidando um colega para almoçar", "instruction", "Como convidar de maneira leve e natural?", "options", List.of(
                                        mapOf("text", "Hey, are you up for grabbing a bite after work?", "correct", true, "explanation", "Excelente! 'Are you up for' + '-ing' + 'grabbing a bite' é 100% nativo."),
                                        mapOf("text", "Do you want eat food with me after work?", "correct", false, "explanation", "Falta o 'to' ('want to eat') e soa bem menos natural que 'grab a bite'.")
                                ))
                        ))),
                step(lesson, StepType.ROLEPLAY, 7, "Simulação Ativa: Combinando o Fim de Semana",
                        "Converse com Sam sobre seus planos e combine um encontro em 2 turnos.",
                        mapOf(
                                "partnerName", "Sam (Colleague)",
                                "turns", List.of(
                                        mapOf(
                                                "partnerLine", "Finally Friday! Have you made any plans for the weekend yet?",
                                                "promptLabel", "Compartilhe um plano de sábado usando 'going to' e 'make/do':",
                                                "choices", List.of(
                                                        mapOf("label", "Nothing crazy! On Saturday I'm going to do some laundry and make dinner at home. What about you?", "correct", true, "feedback", "Excelente! Uso impecável de 'going to', 'do laundry' e 'make dinner'."),
                                                        mapOf("label", "Yes, I will make laundry and do plans.", "correct", false, "feedback", "Cuidado com 'make vs do': usamos 'do laundry' e 'make plans'!"),
                                                        mapOf("label", "Weekend is two days.", "correct", false, "feedback", "Responda contando seus planos e devolva a pergunta!")
                                                )
                                        ),
                                        mapOf(
                                                "partnerLine", "I'm pretty free on Sunday! Are you up for catching a movie and grabbing a bite afterwards?",
                                                "promptLabel", "Aceite com entusiasmo ou proponha outro horário com elegância:",
                                                "choices", List.of(
                                                        mapOf("label", "That sounds great! Let's check the showtimes for Sunday afternoon.", "correct", true, "feedback", "Perfeito! Espontâneo, caloroso e prático."),
                                                        mapOf("label", "Yes, I am up on the movie.", "correct", false, "feedback", "A expressão fixa é 'Are you up for...' e a resposta natural é 'That sounds great!' ou 'I'm in!'."),
                                                        mapOf("label", "No, I hate Sunday.", "correct", false, "feedback", "Se não puder, diga 'I'd love to, but I'm busy — how about next weekend?'.")
                                                )
                                        )
                                )
                        )),
                step(lesson, StepType.PRODUCTION, 8, "Produção Ativa Avaliada pelo LIE",
                        "Escreva 2 a 3 frases contando seus planos para o fim de semana (usando 'going to' e 'make' ou 'do') e convidando um amigo para fazer algo junto.",
                        mapOf(
                                "rubricPrompt", "Um amigo perguntou o que você vai fazer no fim de semana. Escreva 2 a 3 frases em inglês contando um plano com 'I'm going to...', usando corretamente 'make' ou 'do' (ex.: 'make dinner', 'do laundry', 'make plans') e convidando seu amigo com 'Are you up for...?' ou 'Would you like to...?'.",
                                "placeholder", "Ex: On Saturday morning I'm going to do some exercise and make lunch at home. Are you up for catching a movie or grabbing a bite on Sunday?",
                                "criteriaHint", "Critérios LIE: Plano futuro ('going to'), colocação correta ('make/do') e convite natural ('Are you up for' / 'Would you like').",
                                "intentKeywords", List.of("saturday", "sunday", "weekend", "movie", "dinner", "lunch", "coffee", "bite", "park", "laundry", "exercise"),
                                "accuracyKeywords", List.of("going to", "make dinner", "make lunch", "make plans", "do laundry", "do some", "do exercise", "are you up for", "would you like"),
                                "pragmaticKeywords", List.of("sounds great", "are you up for", "would you like", "let's", "how about", "grab a bite"),
                                "successComment", "Fluência social de alto nível! Você combinou 'going to', colocações corretas de 'make/do' e um convite 100% natural.",
                                "partialComment", "Boa produção aprovada! Para nota máxima, inclua também um convite direto como 'Are you up for...?' ou 'How about...?'.",
                                "retryComment", "Inclua um plano com 'I'm going to...', use 'make' ou 'do' corretamente (ex.: 'make dinner', 'do laundry') e faça um convite ('Are you up for...?' / 'Would you like to...?')."
                        ))
        );
    }
}
