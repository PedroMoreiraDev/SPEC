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
 * Complete CEFR A1 course seed: 5 survival and everyday foundation lessons with 8 pedagogical cycles each.
 * Explicitly targets Brazilian Portuguese L1 transfer traps (hidden subject "It's...", "There is/are" vs "Have").
 */
public final class A1CurriculumContent {

    private A1CurriculumContent() {
    }

    public static CourseSeed buildCourse() {
        return new CourseSeed(
                CefrLevel.A1,
                "Foundations & First Real Conversations",
                "Construa segurança absoluta do zero: apresentações pessoais, direções na cidade, pedidos em restaurantes, compras e estratégias reais para quando você não entender algo.",
                1,
                List.of(
                        new ModuleSeed(
                                "First Contacts & City Survival",
                                "Quebre a barreira inicial falando sobre sua rotina, pedindo direções e pedindo esclarecimentos com naturalidade.",
                                1,
                                List.of(
                                        new LessonSeed(
                                                "Introducing Yourself & Daily Routine",
                                                "Você conhece um novo vizinho em Toronto. Apresente-se, fale de onde veio, compartilhe sua rotina diária e evite omitir o sujeito ('It is...').",
                                                15,
                                                1,
                                                A1CurriculumContent::buildIntroducingYourselfSteps
                                        ),
                                        new LessonSeed(
                                                "Asking for Directions & Getting Around",
                                                "Você saiu da estação central e precisa encontrar o museu e a parada de metrô mais próxima usando 'Is there...?' em vez do erro comum 'Have...?'.",
                                                15,
                                                2,
                                                A1CurriculumContent::buildDirectionsSteps
                                        ),
                                        new LessonSeed(
                                                "When You Don't Understand: Clarification Strategies",
                                                "Um atendente falou rápido demais no aeroporto. Peça educadamente para repetir, falar mais devagar e soletrar informações essenciais sem travar.",
                                                15,
                                                3,
                                                A1CurriculumContent::buildClarificationSteps
                                        )
                                )
                        ),
                        new ModuleSeed(
                                "Dining & Everyday Shopping",
                                "Peça refeições com restrições alimentares, pergunte preços, experimente roupas e pague a conta sem depender de tradução mental.",
                                2,
                                List.of(
                                        new LessonSeed(
                                                "At the Restaurant & Dietary Preferences",
                                                "Você janta em um bistrô em Nova York com amigos. Peça mesa, informe uma alergia alimentar, faça seu pedido e peça a conta com naturalidade.",
                                                15,
                                                1,
                                                A1CurriculumContent::buildRestaurantSteps
                                        ),
                                        new LessonSeed(
                                                "Shopping, Prices & Trying Things On",
                                                "Em uma loja de roupas, informe que está apenas olhando, pergunte o preço de um casaco, peça outro tamanho e pergunte onde fica o provador.",
                                                15,
                                                2,
                                                A1CurriculumContent::buildShoppingSteps
                                        )
                                )
                        )
                )
        );
    }

    // =========================================================================
    // A1 LESSON 1: INTRODUCING YOURSELF & DAILY ROUTINE
    // =========================================================================
    private static List<LessonStep> buildIntroducingYourselfSteps(Lesson lesson) {
        return List.of(
                step(lesson, StepType.INPUT_READING, 1, "Cenário & Metas Comunicativas",
                        "Você acabou de se mudar para um prédio novo em Toronto e encontra sua vizinha Emma no corredor.",
                        mapOf(
                                "paragraphs", List.of(
                                        "Ao começar a falar inglês, o maior erro de brasileiros é traduzir frases sem sujeito do português: dizer 'Is very nice here' em vez de 'It's very nice here'. Em inglês, praticamente toda frase exige um sujeito explícito (I, you, it, they).",
                                        "Nesta lição A1 de 15 minutos, você vai dominar apresentações calorosas, falar de sua rotina no Present Simple e usar o sujeito 'it' automaticamente."
                                ),
                                "goals", List.of(
                                        "Usar o sujeito obrigatório 'It is / It's' em comentários sobre lugares e clima (evitando 'Is good').",
                                        "Apresentar nome, origem e ocupação de forma natural ('I'm from...', 'I work as...').",
                                        "Descrever hábitos diários simples com Present Simple ('I wake up at...', 'I usually...').",
                                        "Conduzir uma apresentação completa de 2 turnos com um novo vizinho."
                                )
                        )),
                step(lesson, StepType.INPUT_LISTENING, 2, "Listening Ativo (Global)",
                        "Emma: Hi! Are you my new neighbor? I'm Emma. Lucas: Hi Emma! Yes, I'm Lucas. Nice to meet you! I'm from Brazil. Emma: Welcome to Toronto! Do you like the neighborhood so far? Lucas: Yes, it's really quiet and friendly. I work from home, so I usually wake up at seven and walk to the park in the morning.",
                        mapOf(
                                "lines", List.of(
                                        mapOf("speaker", "Emma", "text", "Hi! Are you my new neighbor? I'm Emma."),
                                        mapOf("speaker", "Lucas", "text", "Hi Emma! Yes, I'm Lucas. Nice to meet you! I'm from Brazil."),
                                        mapOf("speaker", "Emma", "text", "Welcome to Toronto! Do you like the neighborhood so far?"),
                                        mapOf("speaker", "Lucas", "text", "Yes, it's really quiet and friendly. I work from home, so I usually wake up at seven and walk to the park in the morning.")
                                ),
                                "highlights", List.of(
                                        mapOf("expr", "Nice to meet you", "trans", "Prazer em conhecer você", "ctx", "Hi Emma! I'm Lucas. Nice to meet you!"),
                                        mapOf("expr", "so far", "trans", "até agora", "ctx", "Do you like the neighborhood so far?"),
                                        mapOf("expr", "it's really quiet", "trans", "é muito tranquilo (sempre com 'it')", "ctx", "Yes, it's really quiet and friendly."),
                                        mapOf("expr", "work from home", "trans", "trabalhar de casa (home office)", "ctx", "I work from home, so I usually wake up at seven.")
                                )
                        )),
                step(lesson, StepType.COMPREHENSION, 3, "Compreensão Situacional",
                        "Responda às 3 perguntas para confirmar que captou os detalhes da conversa.",
                        mapOf("questions", List.of(
                                mapOf("id", 1, "prompt", "1. Quem é Emma na conversa?", "options", List.of(
                                        mapOf("text", "A nova vizinha de Lucas em Toronto.", "correct", true, "explanation", "Correto! Ela pergunta: 'Are you my new neighbor? I'm Emma.'"),
                                        mapOf("text", "A gerente do parque onde Lucas caminha.", "correct", false, "explanation", "Incorreto: Eles se conhecem como vizinhos do prédio."),
                                        mapOf("text", "Uma colega brasileira que viajou com ele.", "correct", false, "explanation", "Incorreto: Lucas diz que veio do Brasil, e Emma lhe dá boas-vindas a Toronto.")
                                )),
                                mapOf("id", 2, "prompt", "2. Como Lucas descreve o bairro até agora?", "options", List.of(
                                        mapOf("text", "Muito tranquilo e acolhedor ('really quiet and friendly').", "correct", true, "explanation", "Exato! Observe o sujeito explícito: 'It's really quiet and friendly'."),
                                        mapOf("text", "Barulhento e muito caro.", "correct", false, "explanation", "Incorreto: Ele faz um elogio positivo ao bairro."),
                                        mapOf("text", "Longe de qualquer parque.", "correct", false, "explanation", "Incorreto: Ele vai caminhando ao parque pela manhã.")
                                )),
                                mapOf("id", 3, "prompt", "3. Qual é a rotina matinal de Lucas?", "options", List.of(
                                        mapOf("text", "Acorda às 7h e caminha até o parque, pois trabalha de casa.", "correct", true, "explanation", "Perfeito! 'I work from home, so I usually wake up at seven and walk to the park'."),
                                        mapOf("text", "Pega o metrô às 6h para ir ao escritório.", "correct", false, "explanation", "Incorreto: Ele trabalha em casa ('work from home')."),
                                        mapOf("text", "Dorme até meio-dia todos os dias.", "correct", false, "explanation", "Incorreto: Ele costuma acordar às sete.")
                                ))
                        ))),
                step(lesson, StepType.CHUNKS, 4, "Laboratório de Chunks & FSRS",
                        "Ouça cada bloco de alta frequência e salve no seu deck FSRS v4.",
                        mapOf("chunks", List.of(
                                mapOf("id", "a1l1c1", "expression", "Nice to meet you", "translation", "Prazer em conhecer você", "context", "Hi, I'm Lucas. Nice to meet you!", "phoneticTip", "Use na primeira vez em que conhece alguém; depois diga 'Nice to see you'"),
                                mapOf("id", "a1l1c2", "expression", "so far", "translation", "até agora / por enquanto", "context", "How do you like Toronto so far?", "phoneticTip", "Expressão curtíssima que soa imediatamente natural"),
                                mapOf("id", "a1l1c3", "expression", "It's really...", "translation", "É muito... (sempre com sujeito 'It')", "context", "It's really quiet and friendly here.", "phoneticTip", "Atenção ao erro brasileiro: nunca diga apenas 'Is really quiet'"),
                                mapOf("id", "a1l1c4", "expression", "work from home", "translation", "trabalhar de casa (remoto)", "context", "I work from home three days a week.", "phoneticTip", "Nativos não costumam dizer 'I do home office'; usam 'work from home'"),
                                mapOf("id", "a1l1c5", "expression", "I usually wake up at...", "translation", "Eu geralmente acordo às...", "context", "I usually wake up at seven in the morning.", "phoneticTip", "Ligue 'wake' + 'up' suavemente: /weɪk ʌp/")
                        ))),
                step(lesson, StepType.LISTENING_BLANKS, 5, "Treino Auditivo Lacunado",
                        "Ouça o áudio e escolha a palavra exata que completa cada frase.",
                        mapOf("blanks", List.of(
                                mapOf("id", 1, "audioText", "Yes, it's really quiet and friendly.", "maskedSentence", "Yes, ________ really quiet and friendly.", "missingWord", "it's", "hint", "Contração obrigatória de sujeito + verbo 'is'", "options", List.of("it's", "is", "has", "there")),
                                mapOf("id", 2, "audioText", "I usually wake up at seven in the morning.", "maskedSentence", "I usually ________ up at seven in the morning.", "missingWord", "wake", "hint", "Verbo do phrasal verb para 'acordar'", "options", List.of("wake", "walk", "work", "wait"))
                        ))),
                step(lesson, StepType.PRACTICE, 6, "Prática de Precisão (Armadilhas PT → EN)",
                        "Escolha a opção natural em inglês, evitando traduções literais do português.",
                        mapOf("scenarios", List.of(
                                mapOf("id", 1, "title", "Cenário 1: Comentando sobre a cidade", "instruction", "Alguém pergunta se você está gostando do bairro. Qual resposta está correta?", "options", List.of(
                                        mapOf("text", "Yes! It's very nice and quiet here.", "correct", true, "explanation", "Correto! 'It's' traz o sujeito obrigatório antes do verbo 'is'."),
                                        mapOf("text", "Yes! Is very nice and quiet here.", "correct", false, "explanation", "Armadilha PT→EN: em português omitimos o sujeito ('É muito bom'), mas em inglês 'It's' é obrigatório.")
                                )),
                                mapOf("id", 2, "title", "Cenário 2: Falando sobre trabalho remoto", "instruction", "Como dizer naturalmente que você trabalha de casa?", "options", List.of(
                                        mapOf("text", "I work from home most days.", "correct", true, "explanation", "Perfeito! 'Work from home' é a colocação real usada por nativos."),
                                        mapOf("text", "I make home office most days.", "correct", false, "explanation", "Armadilha PT→EN: 'home office' em inglês significa o cômodo/escritório em casa, não o ato de trabalhar remoto.")
                                )),
                                mapOf("id", 3, "title", "Cenário 3: Falando sua idade e origem", "instruction", "Como dizer sua nacionalidade e rotina corretamente?", "options", List.of(
                                        mapOf("text", "I'm from Brazil and I live near the park.", "correct", true, "explanation", "Excelente! Estrutura clara e correta no Present Simple."),
                                        mapOf("text", "I have from Brazil and live near the park.", "correct", false, "explanation", "Incorreto: Para origem usamos o verbo 'to be' ('I'm from...'), nunca 'have'.")
                                ))
                        ))),
                step(lesson, StepType.ROLEPLAY, 7, "Simulação Ativa com a Vizinha",
                        "Conduza 2 turnos de apresentação natural com Emma.",
                        mapOf(
                                "partnerName", "Emma (Neighbor in Toronto)",
                                "turns", List.of(
                                        mapOf(
                                                "partnerLine", "Hi there! Are you new in the building? I'm Emma from apartment 4B.",
                                                "promptLabel", "Apresente-se e diga de onde você é:",
                                                "choices", List.of(
                                                        mapOf("label", "Hi Emma! I'm Alex, nice to meet you! I'm from Brazil.", "correct", true, "feedback", "Caloroso, claro e natural!"),
                                                        mapOf("label", "Yes. Apartment 4A. Bye.", "correct", false, "feedback", "Frio demais! Cumprimente de volta com 'Nice to meet you!'."),
                                                        mapOf("label", "I have Brazil, good morning.", "correct", false, "feedback", "Para origem, use sempre 'I'm from Brazil'.")
                                                )
                                        ),
                                        mapOf(
                                                "partnerLine", "Welcome! How do you like the neighborhood so far? Do you work nearby?",
                                                "promptLabel", "Responda sobre o bairro (com 'It's') e sua rotina:",
                                                "choices", List.of(
                                                        mapOf("label", "It's really nice and quiet! I work from home, so I usually walk to the park in the morning.", "correct", true, "feedback", "Perfeito! Você usou 'It's', 'work from home' e rotina no Present Simple."),
                                                        mapOf("label", "Is very good. I do home office.", "correct", false, "feedback", "Duas armadilhas brasileiras: use 'It's very good' e 'I work from home'."),
                                                        mapOf("label", "I don't know, I am sleeping now.", "correct", false, "feedback", "Fora do contexto da conversa no corredor.")
                                                )
                                        )
                                )
                        )),
                step(lesson, StepType.PRODUCTION, 8, "Produção Ativa Avaliada pelo LIE",
                        "Escreva uma apresentação curta de 2 a 3 frases sobre você, de onde é e qual é sua rotina diária.",
                        mapOf(
                                "rubricPrompt", "Você acabou de conhecer um novo vizinho. Escreva 2 a 3 frases em inglês dizendo seu nome, de onde você é ('I'm from...'), um comentário sobre a cidade usando 'It's...' e um hábito da sua rotina ('I usually...' ou 'I work...').",
                                "placeholder", "Ex: Hi! I'm Maria, nice to meet you. I'm from Brazil and I live here now. It's really nice! I work from home and I usually wake up at seven.",
                                "criteriaHint", "Critérios LIE: Saudação + origem ('I'm from'), uso explícito de 'It's / It is' e rotina no Present Simple.",
                                "intentKeywords", List.of("i'm", "i am", "from", "live", "work", "study", "wake up", "morning", "usually"),
                                "accuracyKeywords", List.of("it's", "it is", "i'm from", "i work", "i usually", "wake up"),
                                "pragmaticKeywords", List.of("hi", "hello", "nice to meet", "please", "thank", "really"),
                                "successComment", "Excelente começo no A1! Você usou o sujeito explícito ('It's'), apresentou-se com simpatia e descreveu sua rotina claramente.",
                                "partialComment", "Boa produção aprovada! Para nota máxima, inclua explicitamente 'It's...' para descrever o lugar e 'Nice to meet you'.",
                                "retryComment", "Inclua seu nome, de onde você vem ('I'm from...'), um comentário com 'It's...' e uma ação da sua rotina ('I usually...' / 'I work...')."
                        ))
        );
    }

    // =========================================================================
    // A1 LESSON 2: ASKING FOR DIRECTIONS & GETTING AROUND
    // =========================================================================
    private static List<LessonStep> buildDirectionsSteps(Lesson lesson) {
        return List.of(
                step(lesson, StepType.INPUT_READING, 1, "Cenário & Metas Comunicativas",
                        "Você está visitando Londres e precisa encontrar a estação de metrô e o museu mais próximos.",
                        mapOf(
                                "paragraphs", List.of(
                                        "Uma das armadilhas mais persistentes para falantes de português é traduzir 'Tem um metrô aqui perto?' como 'Have a subway near here?'. Em inglês, para existência usamos SEMPRE 'There is / Is there' (singular) e 'There are / Are there' (plural).",
                                        "Nesta lição de 15 minutos, você vai aprender a abordar pessoas educadamente na rua com 'Excuse me', perguntar sobre locais com 'Is there...?' e entender instruções simples de trajeto."
                                ),
                                "goals", List.of(
                                        "Substituir definitivamente 'Have...?' por 'Is there a... near here?' ao perguntar sobre lugares.",
                                        "Abordar desconhecidos com cortesia usando 'Excuse me'.",
                                        "Compreender comandos de navegação ('go straight', 'turn left/right', 'across from', 'on your right').",
                                        "Conduzir um pedido de direção completo em 2 turnos na rua."
                                )
                        )),
                step(lesson, StepType.INPUT_LISTENING, 2, "Listening Ativo (Global)",
                        "Tourist: Excuse me, is there a subway station near here? Local: Yes, there's one just five minutes away. Go straight for two blocks and turn left at the traffic light. Tourist: Turn left at the traffic light — got it! Is the museum close to the station? Local: Yes, it's right across from the station, on your right. You can't miss it!",
                        mapOf(
                                "lines", List.of(
                                        mapOf("speaker", "Tourist", "text", "Excuse me, is there a subway station near here?"),
                                        mapOf("speaker", "Local", "text", "Yes, there's one just five minutes away. Go straight for two blocks and turn left at the traffic light."),
                                        mapOf("speaker", "Tourist", "text", "Turn left at the traffic light — got it! Is the museum close to the station?"),
                                        mapOf("speaker", "Local", "text", "Yes, it's right across from the station, on your right. You can't miss it!")
                                ),
                                "highlights", List.of(
                                        mapOf("expr", "Excuse me", "trans", "Com licença (para chamar atenção)", "ctx", "Excuse me, is there a subway station near here?"),
                                        mapOf("expr", "is there a... near here?", "trans", "existe / tem um(a)... por aqui?", "ctx", "Is there a pharmacy near here?"),
                                        mapOf("expr", "Go straight", "trans", "Siga em frente / reto", "ctx", "Go straight for two blocks and turn left."),
                                        mapOf("expr", "across from", "trans", "em frente a / do outro lado da rua", "ctx", "It's right across from the station.")
                                )
                        )),
                step(lesson, StepType.COMPREHENSION, 3, "Compreensão Situacional",
                        "Verifique se você entendeu o trajeto exato informado pelo morador.",
                        mapOf("questions", List.of(
                                mapOf("id", 1, "prompt", "1. A que distância fica a estação de metrô?", "options", List.of(
                                        mapOf("text", "A apenas cinco minutos de caminhada.", "correct", true, "explanation", "Correto! 'just five minutes away'."),
                                        mapOf("text", "A meia hora de ônibus.", "correct", false, "explanation", "Incorreto: Fica bem perto — cinco minutos a pé."),
                                        mapOf("text", "Está fechada hoje para manutenção.", "correct", false, "explanation", "Incorreto: Não há nenhuma menção a fechamento.")
                                )),
                                mapOf("id", 2, "prompt", "2. O que o turista deve fazer depois de seguir reto por dois quarteirões?", "options", List.of(
                                        mapOf("text", "Virar à esquerda no semáforo ('turn left at the traffic light').", "correct", true, "explanation", "Exato! 'Go straight for two blocks and turn left at the traffic light'."),
                                        mapOf("text", "Virar à direita na ponte.", "correct", false, "explanation", "Incorreto: A instrução é virar à esquerda no semáforo."),
                                        mapOf("text", "Voltar para o hotel.", "correct", false, "explanation", "Incorreto: Ele segue em frente por dois quarteirões.")
                                )),
                                mapOf("id", 3, "prompt", "3. Onde fica o museu em relação à estação?", "options", List.of(
                                        mapOf("text", "Bem em frente à estação (do outro lado da rua), à direita.", "correct", true, "explanation", "Perfeito! 'right across from the station, on your right'."),
                                        mapOf("text", "Dentro da estação de metrô.", "correct", false, "explanation", "Incorreto: 'Across from' significa do outro lado / em frente."),
                                        mapOf("text", "A dez quarteirões de distância.", "correct", false, "explanation", "Incorreto: Fica bem ao lado/em frente à estação.")
                                ))
                        ))),
                step(lesson, StepType.CHUNKS, 4, "Laboratório de Chunks & FSRS",
                        "Salve os 5 blocos fundamentais de orientação urbana no seu FSRS v4.",
                        mapOf("chunks", List.of(
                                mapOf("id", "a1l2c1", "expression", "Is there a... near here?", "translation", "Tem um(a)... aqui perto?", "context", "Excuse me, is there a subway station near here?", "phoneticTip", "Nunca use 'Have a subway?' — existência é sempre 'Is there / There is'"),
                                mapOf("id", "a1l2c2", "expression", "Go straight for two blocks", "translation", "Siga reto por dois quarteirões", "context", "Go straight for two blocks and you'll see the sign.", "phoneticTip", "Em inglês 'straight' tem som de /streɪt/ (o 'gh' é mudo)"),
                                mapOf("id", "a1l2c3", "expression", "turn left / turn right", "translation", "vire à esquerda / vire à direita", "context", "Turn left at the traffic light.", "phoneticTip", "Use 'at' para pontos de referência: 'at the corner', 'at the traffic light'"),
                                mapOf("id", "a1l2c4", "expression", "across from", "translation", "em frente a / do outro lado da rua", "context", "The museum is right across from the station.", "phoneticTip", "Mais natural que 'in front of' quando há uma rua entre dois prédios"),
                                mapOf("id", "a1l2c5", "expression", "You can't miss it", "translation", "Não tem erro / você vai ver fácil", "context", "It's a big glass building — you can't miss it!", "phoneticTip", "Expressão nativa super frequente no fim de uma direção")
                        ))),
                step(lesson, StepType.LISTENING_BLANKS, 5, "Treino Auditivo Lacunado",
                        "Ouça as instruções e escolha a palavra exata que preenche cada lacuna.",
                        mapOf("blanks", List.of(
                                mapOf("id", 1, "audioText", "Excuse me, is there a subway station near here?", "maskedSentence", "Excuse me, is ________ a subway station near here?", "missingWord", "there", "hint", "Palavra usada com 'is' para indicar existência ('tem/existe')", "options", List.of("there", "have", "here", "where")),
                                mapOf("id", 2, "audioText", "Go straight for two blocks and turn left.", "maskedSentence", "Go ________ for two blocks and turn left.", "missingWord", "straight", "hint", "Direção que significa 'em frente / reto'", "options", List.of("straight", "street", "strong", "strange"))
                        ))),
                step(lesson, StepType.PRACTICE, 6, "Prática de Navegação & Precisão",
                        "Escolha a forma correta e natural de perguntar e confirmar caminhos.",
                        mapOf("scenarios", List.of(
                                mapOf("id", 1, "title", "Cenário 1: Perguntando se há um banco por perto", "instruction", "Você precisa achar um caixa eletrônico/banco perto de onde está:", "options", List.of(
                                        mapOf("text", "Excuse me, is there a bank near here?", "correct", true, "explanation", "Perfeito! 'Excuse me' + 'is there a... near here?' é o padrão exato."),
                                        mapOf("text", "Hey, have a bank near here?", "correct", false, "explanation", "Armadilha PT→EN: nunca traduza 'tem' por 'have' para lugares — use 'is there'.")
                                )),
                                mapOf("id", 2, "title", "Cenário 2: Confirmando que entendeu o caminho", "instruction", "O morador explicou o trajeto e você quer confirmar com simpatia:", "options", List.of(
                                        mapOf("text", "Two blocks straight and turn left — got it! Thank you so much.", "correct", true, "explanation", "Excelente! Repetir brevemente o trajeto + 'got it!' evita erros e soa muito natural."),
                                        mapOf("text", "Okay, walk now.", "correct", false, "explanation", "Curto demais e sem agradecimento.")
                                )),
                                mapOf("id", 3, "title", "Cenário 3: Perguntando distância a pé", "instruction", "Você quer saber se dá para ir andando até o parque:", "options", List.of(
                                        mapOf("text", "Is it far from here, or can I walk there?", "correct", true, "explanation", "Ótimo! Simples, claro e educado."),
                                        mapOf("text", "Walk is possible or very long?", "correct", false, "explanation", "Estrutura literal e sem sujeito — prefira 'Is it far...' / 'Can I walk there?'.")
                                ))
                        ))),
                step(lesson, StepType.ROLEPLAY, 7, "Simulação Ativa na Rua",
                        "Peça direções para a estação de trem e o museu em 2 turnos.",
                        mapOf(
                                "partnerName", "Local Resident (City Center)",
                                "turns", List.of(
                                        mapOf(
                                                "partnerLine", "Hi! You look a bit lost. Can I help you find something?",
                                                "promptLabel", "Pergunte se há uma estação de metrô por perto:",
                                                "choices", List.of(
                                                        mapOf("label", "Excuse me, yes! Is there a subway station near here?", "correct", true, "feedback", "Impecável! Educado e gramaticalmente preciso."),
                                                        mapOf("label", "Have subway here?", "correct", false, "feedback", "Lembre-se: use 'Is there a subway station near here?'."),
                                                        mapOf("label", "I like trains very much.", "correct", false, "feedback", "Não perguntou onde fica a estação.")
                                                )
                                        ),
                                        mapOf(
                                                "partnerLine", "Sure! Go straight for two blocks, turn left at the traffic light, and it's right across from the museum.",
                                                "promptLabel", "Confirme o caminho e agradeça:",
                                                "choices", List.of(
                                                        mapOf("label", "Go straight two blocks and turn left — got it! Thank you so much!", "correct", true, "feedback", "Perfeito! Você confirmou o trajeto e agradeceu como um viajante experiente."),
                                                        mapOf("label", "Turn back and go home.", "correct", false, "feedback", "Não corresponde às direções dadas."),
                                                        mapOf("label", "Give me a map now.", "correct", false, "feedback", "Tom imperativo desnecessário com alguém que está ajudando.")
                                                )
                                        )
                                )
                        )),
                step(lesson, StepType.PRODUCTION, 8, "Produção Ativa Avaliada pelo LIE",
                        "Escreva como você abordaria alguém na rua para perguntar onde fica um supermercado ou farmácia e agradecer pelas direções.",
                        mapOf(
                                "rubricPrompt", "Você precisa achar uma farmácia ou estação de metrô. Escreva 2 a 3 frases em inglês usando 'Excuse me', perguntando se existe uma por perto ('Is there a... near here?'), perguntando se fica longe ('Is it far?') e agradecendo.",
                                "placeholder", "Ex: Excuse me! Is there a pharmacy near here? Is it far from this street, or can I walk there? Thank you so much!",
                                "criteriaHint", "Critérios LIE: 'Excuse me', uso correto de 'Is there' (nunca 'have') e pergunta de distância ou agradecimento.",
                                "intentKeywords", List.of("pharmacy", "subway", "station", "museum", "supermarket", "bank", "near here", "far", "walk"),
                                "accuracyKeywords", List.of("is there", "where is", "can i walk", "is it far"),
                                "pragmaticKeywords", List.of("excuse me", "thank", "please", "sorry"),
                                "successComment", "Excelente! Você eliminou o erro 'have' e pediu direções com clareza e cortesia nativa.",
                                "partialComment", "Boa produção aprovada! Para nota máxima, combine 'Excuse me' com 'Is there a... near here?'.",
                                "retryComment", "Comece com 'Excuse me', use 'Is there a... near here?' (em vez de 'have') e finalize agradecendo."
                        ))
        );
    }

    // =========================================================================
    // A1 LESSON 3: WHEN YOU DON'T UNDERSTAND: CLARIFICATION STRATEGIES
    // =========================================================================
    private static List<LessonStep> buildClarificationSteps(Lesson lesson) {
        return List.of(
                step(lesson, StepType.INPUT_READING, 1, "Cenário & Metas Comunicativas",
                        "Você está no balcão de informações do aeroporto e o atendente fala rápido com sotaque diferente.",
                        mapOf(
                                "paragraphs", List.of(
                                        "A habilidade mais libertadora do nível A1 não é saber todas as palavras — é saber controlar o ritmo da conversa quando você não entende algo! Em vez de sorrir sem entender ou dizer um seco 'What?', existem fórmulas polidas que fazem qualquer nativo desacelerar imediatamente.",
                                        "Nesta lição de 15 minutos, você vai dominar frases de sobrevivência real: pedir para repetir, pedir para falar mais devagar e pedir para soletrar nomes ou códigos."
                                ),
                                "goals", List.of(
                                        "Substituir o brusco 'What?' por 'Sorry, could you say that again?' ou 'Pardon?'.",
                                        "Pedir redução de velocidade com elegância: 'Could you speak a bit more slowly, please?'.",
                                        "Solicitar soletração com 'How do you spell that?' e confirmar significados com 'What does ... mean?'.",
                                        "Conduzir um atendimento de balcão pedindo esclarecimento sem perder a calma."
                                )
                        )),
                step(lesson, StepType.INPUT_LISTENING, 2, "Listening Ativo (Global)",
                        "Agent: Your shuttle departs from Bay Twelve near the West Concourse at quarter past four. Traveler: Sorry, I didn't catch that. Could you speak a bit more slowly, please? Agent: Of course! Your bus leaves from Gate Twelve at four fifteen. Traveler: Gate Twelve at four fifteen — thank you! And what does 'concourse' mean? Agent: It just means the main hall of the terminal.",
                        mapOf(
                                "lines", List.of(
                                        mapOf("speaker", "Agent", "text", "Your shuttle departs from Bay Twelve near the West Concourse at quarter past four."),
                                        mapOf("speaker", "Traveler", "text", "Sorry, I didn't catch that. Could you speak a bit more slowly, please?"),
                                        mapOf("speaker", "Agent", "text", "Of course! Your bus leaves from Gate Twelve at four fifteen."),
                                        mapOf("speaker", "Traveler", "text", "Gate Twelve at four fifteen — thank you! And what does 'concourse' mean?"),
                                        mapOf("speaker", "Agent", "text", "It just means the main hall of the terminal.")
                                ),
                                "highlights", List.of(
                                        mapOf("expr", "I didn't catch that", "trans", "Não consegui captar / ouvir direito", "ctx", "Sorry, I didn't catch that."),
                                        mapOf("expr", "speak a bit more slowly", "trans", "falar um pouco mais devagar", "ctx", "Could you speak a bit more slowly, please?"),
                                        mapOf("expr", "What does ... mean?", "trans", "O que significa ...?", "ctx", "What does 'concourse' mean?"),
                                        mapOf("expr", "How do you spell that?", "trans", "Como se soletra isso?", "ctx", "Sorry, how do you spell your last name?")
                                )
                        )),
                step(lesson, StepType.COMPREHENSION, 3, "Compreensão Situacional",
                        "Confirme que você captou as informações após o esclarecimento.",
                        mapOf("questions", List.of(
                                mapOf("id", 1, "prompt", "1. Que estratégia o viajante usou quando não entendeu a primeira frase?", "options", List.of(
                                        mapOf("text", "Disse 'Sorry, I didn't catch that' e pediu para falar mais devagar.", "correct", true, "explanation", "Correto! Essa combinação faz o interlocutor reformular em inglês mais claro e pausado."),
                                        mapOf("text", "Fingiu que entendeu e foi embora.", "correct", false, "explanation", "Incorreto: Ele pediu esclarecimento com calma e confiança."),
                                        mapOf("text", "Gritou 'What?!' para o atendente.", "correct", false, "explanation", "Incorreto: Ele foi muito polido.")
                                )),
                                mapOf("id", 2, "prompt", "2. De onde e a que horas sai o ônibus (shuttle)?", "options", List.of(
                                        mapOf("text", "Do Portão 12 (Gate 12) às 16h15 (four fifteen).", "correct", true, "explanation", "Exato! 'quarter past four' equivale a 'four fifteen' (4:15)."),
                                        mapOf("text", "Do Portão 4 às 12h00.", "correct", false, "explanation", "Incorreto: Portão 12, horário 4:15."),
                                        mapOf("text", "Do estacionamento externo às 17h00.", "correct", false, "explanation", "Incorreto: Sai do Gate 12 às 4:15.")
                                )),
                                mapOf("id", 3, "prompt", "3. O que significa a palavra 'concourse' segundo o atendente?", "options", List.of(
                                        mapOf("text", "O saguão principal do terminal ('the main hall of the terminal').", "correct", true, "explanation", "Perfeito! Perguntar 'What does X mean?' resolve vocabulário desconhecido na hora."),
                                        mapOf("text", "Um concurso de música no aeroporto.", "correct", false, "explanation", "Cuidado com o falso cognato! Em aeroportos, 'concourse' é o saguão/corredor de embarque."),
                                        mapOf("text", "A taxa extra de bagagem.", "correct", false, "explanation", "Incorreto: Refere-se à área principal do terminal.")
                                ))
                        ))),
                step(lesson, StepType.CHUNKS, 4, "Laboratório de Chunks & FSRS",
                        "Guarde estas 5 chaves de sobrevivência no seu deck FSRS v4.",
                        mapOf("chunks", List.of(
                                mapOf("id", "a1l3c1", "expression", "Sorry, I didn't catch that", "translation", "Desculpe, não peguei / não entendi essa parte", "context", "Sorry, I didn't catch that — could you repeat it?", "phoneticTip", "Muito mais natural que dizer 'I don't understand' repetidamente"),
                                mapOf("id", "a1l3c2", "expression", "Could you speak a bit more slowly?", "translation", "Poderia falar um pouco mais devagar?", "context", "Could you speak a bit more slowly, please?", "phoneticTip", "'a bit more' suaviza o pedido com muita educação"),
                                mapOf("id", "a1l3c3", "expression", "Could you say that again?", "translation", "Poderia dizer isso novamente?", "context", "Sorry, could you say that again, please?", "phoneticTip", "Alternativa perfeita ao brusco 'Repeat!'"),
                                mapOf("id", "a1l3c4", "expression", "What does ... mean?", "translation", "O que ... significa?", "context", "Excuse me, what does 'departure' mean?", "phoneticTip", "Lembre-se do auxiliar 'does' antes da palavra no singular"),
                                mapOf("id", "a1l3c5", "expression", "How do you spell that?", "translation", "Como se soletra isso?", "context", "How do you spell the street name, please?", "phoneticTip", "Essencial para endereços, sobrenomes e senhas de Wi-Fi")
                        ))),
                step(lesson, StepType.LISTENING_BLANKS, 5, "Treino Auditivo Lacunado",
                        "Ouça as frases de esclarecimento e complete a palavra exata.",
                        mapOf("blanks", List.of(
                                mapOf("id", 1, "audioText", "Sorry, I didn't catch that.", "maskedSentence", "Sorry, I didn't ________ that.", "missingWord", "catch", "hint", "Verbo que significa 'captar / pegar' o que foi dito", "options", List.of("catch", "watch", "match", "touch")),
                                mapOf("id", 2, "audioText", "Could you speak a bit more slowly, please?", "maskedSentence", "Could you speak a bit more ________, please?", "missingWord", "slowly", "hint", "Advérbio que significa 'devagar'", "options", List.of("slowly", "loudly", "quickly", "quietly"))
                        ))),
                step(lesson, StepType.PRACTICE, 6, "Prática de Cortesia em Esclarecimentos",
                        "Selecione a abordagem que mantém o diálogo respeitoso e eficiente.",
                        mapOf("scenarios", List.of(
                                mapOf("id", 1, "title", "Cenário 1: O atendente falou muito rápido", "instruction", "Você não entendeu o número do portão. Como pedir para repetir?", "options", List.of(
                                        mapOf("text", "Sorry, I didn't catch the gate number. Could you say that again, please?", "correct", true, "explanation", "Perfeito! Mostra exatamente o que faltou ouvir e pede repetição com polidez."),
                                        mapOf("text", "What?! Talk slow!", "correct", false, "explanation", "Inadequado: 'What?!' e 'Talk slow!' soam ríspidos e agressivos.")
                                )),
                                mapOf("id", 2, "title", "Cenário 2: Uma palavra nova apareceu em uma placa", "instruction", "Como perguntar o significado de uma palavra educadamente?", "options", List.of(
                                        mapOf("text", "Excuse me, what does 'boarding' mean?", "correct", true, "explanation", "Correto! Estrutura exata: 'What does [palavra] mean?'."),
                                        mapOf("text", "What means 'boarding'?", "correct", false, "explanation", "Armadilha PT→EN: em perguntas no presente precisamos do auxiliar 'does' ('What does ... mean?').")
                                )),
                                mapOf("id", 3, "title", "Cenário 3: Anotando o nome de uma rua", "instruction", "O nome da rua parece difícil de escrever:", "options", List.of(
                                        mapOf("text", "Could you spell that for me, please?", "correct", true, "explanation", "Excelente! Direto, claro e educado."),
                                        mapOf("text", "Say the letters one by one now.", "correct", false, "explanation", "Inadequado: Tom de ordem em vez de pedido cordial.")
                                ))
                        ))),
                step(lesson, StepType.ROLEPLAY, 7, "Simulação Ativa no Balcão de Informações",
                        "Peça esclarecimento ao atendente do aeroporto em 2 turnos reais.",
                        mapOf(
                                "partnerName", "Airport Info Agent",
                                "turns", List.of(
                                        mapOf(
                                                "partnerLine", "Your connecting coach leaves from Platform Nine B near the South Concourse at half past three.",
                                                "promptLabel", "Peça para falar mais devagar e repetir:",
                                                "choices", List.of(
                                                        mapOf("label", "Sorry, I didn't catch that. Could you speak a bit more slowly, please?", "correct", true, "feedback", "Ótimo controle de conversa! Polido e eficaz."),
                                                        mapOf("label", "What? Stop talking fast!", "correct", false, "feedback", "Ríspido demais — use 'Sorry, could you speak a bit more slowly?'."),
                                                        mapOf("label", "Yes, thank you very much.", "correct", false, "feedback", "Não finja que entendeu quando precisa confirmar portão e horário!")
                                                )
                                        ),
                                        mapOf(
                                                "partnerLine", "Sure thing! Bus Platform Nine B, at three thirty. Take the elevator to Level Two — it's near the mezzanine.",
                                                "promptLabel", "Confirme o horário e pergunte o que significa 'mezzanine' ou como soletrar:",
                                                "choices", List.of(
                                                        mapOf("label", "Platform Nine B at three thirty — got it! Excuse me, what does 'mezzanine' mean?", "correct", true, "feedback", "Excelente! Você confirmou os dados essenciais e perguntou o significado sem travar."),
                                                        mapOf("label", "What means mezzanine?", "correct", false, "feedback", "Quase lá! Lembre-se do auxiliar 'does': 'What does mezzanine mean?'."),
                                                        mapOf("label", "I don't want the bus anymore.", "correct", false, "feedback", "Basta pedir explicação de uma palavra para resolver a dúvida!")
                                                )
                                        )
                                )
                        )),
                step(lesson, StepType.PRODUCTION, 8, "Produção Ativa Avaliada pelo LIE",
                        "Escreva 2 a 3 frases educadas para dizer que não entendeu o endereço de um hotel, pedindo para falar mais devagar e soletrar o nome da rua.",
                        mapOf(
                                "rubricPrompt", "Um atendente passou um endereço rápido demais. Escreva 2 a 3 frases em inglês dizendo que não captou ('Sorry, I didn't catch that'), pedindo para falar mais devagar ('speak a bit more slowly') e pedindo para soletrar o nome da rua ('spell').",
                                "placeholder", "Ex: Sorry, I didn't catch that. Could you speak a bit more slowly, please? Also, how do you spell the street name?",
                                "criteriaHint", "Critérios LIE: Pedido polido ('Sorry' / 'Could you'), pedido de ritmo ('more slowly' / 'again') e soletração ('spell').",
                                "intentKeywords", List.of("catch", "understand", "repeat", "again", "slowly", "spell", "street", "address", "mean"),
                                "accuracyKeywords", List.of("could you", "how do you spell", "more slowly", "say that again", "didn't catch"),
                                "pragmaticKeywords", List.of("sorry", "excuse me", "please", "thank"),
                                "successComment", "Excelente autonomia comunicativa! Você sabe desacelerar qualquer conversa em inglês com educação e segurança.",
                                "partialComment", "Boa produção aprovada! Para nota máxima, inclua tanto o pedido para falar mais devagar quanto o pedido de soletração ('spell').",
                                "retryComment", "Use 'Sorry' + 'Could you speak a bit more slowly, please?' e peça para soletrar usando 'How do you spell...' ou 'Could you spell...'."
                        ))
        );
    }

    // =========================================================================
    // A1 LESSON 4: AT THE RESTAURANT & DIETARY PREFERENCES
    // =========================================================================
    private static List<LessonStep> buildRestaurantSteps(Lesson lesson) {
        return List.of(
                step(lesson, StepType.INPUT_READING, 1, "Cenário & Metas Comunicativas",
                        "Você entra em um restaurante acolhedor em Nova York para jantar com um amigo.",
                        mapOf(
                                "paragraphs", List.of(
                                        "Pedir comida em inglês vai muito além de apontar para o cardápio. Saber informar alergias ou preferências alimentares ('I'm allergic to...', 'vegetarian options') e pedir a conta ('Could we get the check?') garante uma experiência tranquila em qualquer país.",
                                        "Nesta aula de 15 minutos, você aprenderá a escolher pratos com polidez usando 'I'll have...', tirar dúvidas sobre ingredientes e fechar a refeição com naturalidade."
                                ),
                                "goals", List.of(
                                        "Pedir pratos e bebidas com as fórmulas naturais 'I'll have...' e 'I'd like...'.",
                                        "Comunicar restrições alimentares claramente ('I'm allergic to nuts', 'Does this have dairy?').",
                                        "Solicitar água da casa ou ajustes simples ('on the side', 'without onions').",
                                        "Pedir a conta corretamente ('Could we get the check / the bill, please?')."
                                )
                        )),
                step(lesson, StepType.INPUT_LISTENING, 2, "Listening Ativo (Global)",
                        "Server: Good evening! Are you ready to order, or do you need a few more minutes? Guest: We're ready, thank you! Does the pasta have nuts? I'm allergic to peanuts. Server: No nuts at all, it's completely safe. Guest: Great! Then I'll have the tomato pasta and a glass of still water, please. Server: Perfect. I'll bring that right out for you.",
                        mapOf(
                                "lines", List.of(
                                        mapOf("speaker", "Server", "text", "Good evening! Are you ready to order, or do you need a few more minutes?"),
                                        mapOf("speaker", "Guest", "text", "We're ready, thank you! Does the pasta have nuts? I'm allergic to peanuts."),
                                        mapOf("speaker", "Server", "text", "No nuts at all, it's completely safe."),
                                        mapOf("speaker", "Guest", "text", "Great! Then I'll have the tomato pasta and a glass of still water, please."),
                                        mapOf("speaker", "Server", "text", "Perfect. I'll bring that right out for you.")
                                ),
                                "highlights", List.of(
                                        mapOf("expr", "ready to order", "trans", "pronto(a) para fazer o pedido", "ctx", "Are you ready to order?"),
                                        mapOf("expr", "I'm allergic to...", "trans", "Eu tenho alergia a...", "ctx", "I'm allergic to peanuts."),
                                        mapOf("expr", "I'll have...", "trans", "Eu vou querer / pedir... (em restaurante)", "ctx", "I'll have the tomato pasta, please."),
                                        mapOf("expr", "still water", "trans", "água sem gás (contraste: sparkling water)", "ctx", "A glass of still water, please.")
                                )
                        )),
                step(lesson, StepType.COMPREHENSION, 3, "Compreensão Situacional",
                        "Confirme sua compreensão dos detalhes do pedido no restaurante.",
                        mapOf("questions", List.of(
                                mapOf("id", 1, "prompt", "1. Que restrição alimentar o cliente informou antes de pedir?", "options", List.of(
                                        mapOf("text", "Ele é alérgico a amendoim ('allergic to peanuts').", "correct", true, "explanation", "Correto! Ele perguntou 'Does the pasta have nuts? I'm allergic to peanuts.'"),
                                        mapOf("text", "Ele não come tomate.", "correct", false, "explanation", "Incorreto: Ele pediu justamente a massa ao molho de tomate."),
                                        mapOf("text", "Ele só bebe refrigerante.", "correct", false, "explanation", "Incorreto: Ele pediu água sem gás ('still water').")
                                )),
                                mapOf("id", 2, "prompt", "2. O que o cliente escolheu para comer e beber?", "options", List.of(
                                        mapOf("text", "A massa de tomate e um copo de água sem gás.", "correct", true, "explanation", "Exato! 'the tomato pasta and a glass of still water'."),
                                        mapOf("text", "Um bife malpassado e água com gás.", "correct", false, "explanation", "Incorreto: 'Still water' é água sem gás; água com gás é 'sparkling water'."),
                                        mapOf("text", "Apenas uma sobremesa e café.", "correct", false, "explanation", "Incorreto: Ele pediu o prato principal de massa.")
                                )),
                                mapOf("id", 3, "prompt", "3. O que significa a frase do garçom 'I'll bring that right out'?", "options", List.of(
                                        mapOf("text", "Trarei o seu pedido em seguida / já estou providenciando.", "correct", true, "explanation", "Perfeito! Expressão super comum de atendimento em restaurantes."),
                                        mapOf("text", "Você precisa ir buscar na cozinha.", "correct", false, "explanation", "Incorreto: O garçom traz à mesa."),
                                        mapOf("text", "O restaurante está fechando agora.", "correct", false, "explanation", "Incorreto: É uma confirmação cordial de que o pedido sairá logo.")
                                ))
                        ))),
                step(lesson, StepType.CHUNKS, 4, "Laboratório de Chunks & FSRS",
                        "Salve os 5 chunks essenciais de restaurante no FSRS v4.",
                        mapOf("chunks", List.of(
                                mapOf("id", "a1l4c1", "expression", "I'll have...", "translation", "Eu vou querer / pedir... (decisão no momento)", "context", "I'll have the grilled salmon and a side salad, please.", "phoneticTip", "Em inglês usamos 'will' ('I'll have') para decisões tomadas na hora!"),
                                mapOf("id", "a1l4c2", "expression", "I'm allergic to...", "translation", "Eu tenho alergia a...", "context", "Does this soup have shellfish? I'm allergic to shrimp.", "phoneticTip", "Atenção: não diga 'I have allergic'; use 'I'm allergic to...'"),
                                mapOf("id", "a1l4c3", "expression", "still / sparkling water", "translation", "água sem gás / água com gás", "context", "Could I have a bottle of still water, please?", "phoneticTip", "Evite 'water without gas' — nativos sempre dizem 'still water'"),
                                mapOf("id", "a1l4c4", "expression", "on the side", "translation", "à parte (molho ou acompanhamento separado)", "context", "Could I get the dressing on the side, please?", "phoneticTip", "Útil para molhos, pimenta ou acompanhamentos"),
                                mapOf("id", "a1l4c5", "expression", "Could we get the check, please?", "translation", "Poderíamos ver a conta, por favor?", "context", "Everything was delicious! Could we get the check, please?", "phoneticTip", "Nos EUA: 'the check'; no Reino Unido/Irlanda: 'the bill'")
                        ))),
                step(lesson, StepType.LISTENING_BLANKS, 5, "Treino Auditivo Lacunado",
                        "Ouça as frases do restaurante e escolha a palavra exata.",
                        mapOf("blanks", List.of(
                                mapOf("id", 1, "audioText", "I'll have the tomato pasta and still water, please.", "maskedSentence", "I'll ________ the tomato pasta and still water, please.", "missingWord", "have", "hint", "Verbo padrão em pedidos de comida após 'I'll'", "options", List.of("have", "eat", "buy", "do")),
                                mapOf("id", 2, "audioText", "I am allergic to peanuts.", "maskedSentence", "I am ________ to peanuts.", "missingWord", "allergic", "hint", "Adjetivo para indicar alergia alimentar", "options", List.of("allergic", "hungry", "thirsty", "careful"))
                        ))),
                step(lesson, StepType.PRACTICE, 6, "Prática de Etiqueta à Mesa",
                        "Escolha a formulação correta para cada momento no restaurante.",
                        mapOf("scenarios", List.of(
                                mapOf("id", 1, "title", "Cenário 1: Pedindo água sem gás", "instruction", "O garçom pergunta que tipo de água você prefere:", "options", List.of(
                                        mapOf("text", "Still water, please.", "correct", true, "explanation", "Exato! 'Still water' (sem gás) vs 'Sparkling water' (com gás)."),
                                        mapOf("text", "Water without gas, please.", "correct", false, "explanation", "Armadilha PT→EN: 'gas' nos EUA significa gasolina! Use sempre 'still water'.")
                                )),
                                mapOf("id", 2, "title", "Cenário 2: Avisando sobre uma alergia", "instruction", "Você quer confirmar se o prato contém lactose antes de pedir:", "options", List.of(
                                        mapOf("text", "Excuse me, does this dish have dairy? I'm lactose intolerant.", "correct", true, "explanation", "Perfeito! Claro, educado e direto."),
                                        mapOf("text", "I have allergic milk, take out!", "correct", false, "explanation", "Incorreto: use 'I'm allergic to...' ou 'I'm lactose intolerant'.")
                                )),
                                mapOf("id", 3, "title", "Cenário 3: Pedindo a conta ao final", "instruction", "Vocês terminaram de jantar e querem pagar:", "options", List.of(
                                        mapOf("text", "Everything was great! Could we get the check, please?", "correct", true, "explanation", "Excelente! Elogio breve + pedido polido da conta."),
                                        mapOf("text", "Give me the account now.", "correct", false, "explanation", "Armadilha PT→EN: 'account' é conta bancária ou de usuário; no restaurante é 'the check' ou 'the bill'.")
                                ))
                        ))),
                step(lesson, StepType.ROLEPLAY, 7, "Simulação Ativa no Restaurante",
                        "Conduza seu pedido e o fechamento da conta em 2 turnos.",
                        mapOf(
                                "partnerName", "Server (Bistro in New York)",
                                "turns", List.of(
                                        mapOf(
                                                "partnerLine", "Good evening! Welcome in. Are you ready to order, or would you like a few more minutes?",
                                                "promptLabel", "Confirme alergia e faça seu pedido de comida e bebida:",
                                                "choices", List.of(
                                                        mapOf("label", "We're ready! Does the pasta have nuts? If not, I'll have the pasta and a glass of still water, please.", "correct", true, "feedback", "Impecável! Seguro, natural e polido."),
                                                        mapOf("label", "Bring food and water without gas.", "correct", false, "feedback", "Evite 'without gas' e imperativo! Use 'I'll have...' e 'still water'."),
                                                        mapOf("label", "I am very hungry today.", "correct", false, "feedback", "Faltou especificar o prato e a bebida ao garçom.")
                                                )
                                        ),
                                        mapOf(
                                                "partnerLine", "How was everything tonight? Can I get you any dessert or coffee?",
                                                "promptLabel", "Agradeça e peça a conta:",
                                                "choices", List.of(
                                                        mapOf("label", "Everything was delicious, thank you! Just the check, please.", "correct", true, "feedback", "Fechamento perfeito de restaurante!"),
                                                        mapOf("label", "No. Give the account.", "correct", false, "feedback", "Use 'the check' ou 'the bill' — nunca 'account' — com 'please'."),
                                                        mapOf("label", "I don't know where is the kitchen.", "correct", false, "feedback", "Fora de contexto: ele ofereceu sobremesa/café.")
                                                )
                                        )
                                )
                        )),
                step(lesson, StepType.PRODUCTION, 8, "Produção Ativa Avaliada pelo LIE",
                        "Escreva seu pedido completo no restaurante mencionando um prato, água sem/com gás, uma preferência/alergia e pedindo a conta ao final.",
                        mapOf(
                                "rubricPrompt", "Simule sua fala no restaurante: peça um prato usando 'I'll have...' ou 'I'd like...', escolha água ('still' ou 'sparkling'), mencione uma preferência ou alergia ('without...' / 'on the side' / 'allergic') e escreva como pediria a conta ('the check' ou 'the bill').",
                                "placeholder", "Ex: Good evening! I'll have the grilled chicken with salad on the side and a glass of still water, please. Does it have peanuts? Later: Could we get the check, please?",
                                "criteriaHint", "Critérios LIE: Pedido com 'I'll have / I'd like', água ('still/sparkling'), preferência/alergia e pedido da conta ('check/bill').",
                                "intentKeywords", List.of("pasta", "salad", "chicken", "fish", "water", "still", "sparkling", "allergic", "without", "on the side"),
                                "accuracyKeywords", List.of("i'll have", "i'd like", "could we", "can we", "check", "bill"),
                                "pragmaticKeywords", List.of("please", "thank", "good evening", "delicious", "excuse me"),
                                "successComment", "Pedido digno de viajante experiente! Você dominou 'I'll have', 'still water' e 'the check' sem traduções literais.",
                                "partialComment", "Boa produção aprovada! Para nota máxima, inclua também o pedido da conta ('Could we get the check/bill, please?').",
                                "retryComment", "Inclua 'I'll have...' ou 'I'd like...', especifique a bebida ('still/sparkling water') e finalize pedindo 'the check' ou 'the bill' com 'please'."
                        ))
        );
    }

    // =========================================================================
    // A1 LESSON 5: SHOPPING, PRICES & TRYING THINGS ON
    // =========================================================================
    private static List<LessonStep> buildShoppingSteps(Lesson lesson) {
        return List.of(
                step(lesson, StepType.INPUT_READING, 1, "Cenário & Metas Comunicativas",
                        "Você entra em uma loja de roupas em Chicago para procurar uma jaqueta leve para o outono.",
                        mapOf(
                                "paragraphs", List.of(
                                        "Entrar em uma loja no exterior fica muito mais tranquilo quando você domina cinco frases-chave: dizer que está só olhando ('I'm just looking'), perguntar preço no singular ou plural ('How much is this / are these?'), pedir outro tamanho e localizar o provador ('fitting rooms').",
                                        "Nesta lição A1 de 15 minutos, você praticará toda a jornada de compra sem depender de gestos ou calculadora."
                                ),
                                "goals", List.of(
                                        "Responder cordialmente ao vendedor com 'I'm just looking, thank you'.",
                                        "Distinguir singular e plural em preços: 'How much is this jacket?' vs 'How much are these shoes?'.",
                                        "Pedir outro tamanho e perguntar pelo provador ('fitting rooms' / 'try this on').",
                                        "Concluir a compra com a fórmula nativa 'I'll take it!'."
                                )
                        )),
                step(lesson, StepType.INPUT_LISTENING, 2, "Listening Ativo (Global)",
                        "Assistant: Hi! Welcome in. Are you looking for anything in particular today? Shopper: Hi, thanks! I'm just looking at these jackets. Actually, how much is this green one? Assistant: That one is sixty-five dollars, and it's twenty percent off today. Shopper: Nice! Do you have this in a medium? Can I try it on? Assistant: Sure! Here's a medium. The fitting rooms are right over there on the left.",
                        mapOf(
                                "lines", List.of(
                                        mapOf("speaker", "Assistant", "text", "Hi! Welcome in. Are you looking for anything in particular today?"),
                                        mapOf("speaker", "Shopper", "text", "Hi, thanks! I'm just looking at these jackets. Actually, how much is this green one?"),
                                        mapOf("speaker", "Assistant", "text", "That one is sixty-five dollars, and it's twenty percent off today."),
                                        mapOf("speaker", "Shopper", "text", "Nice! Do you have this in a medium? Can I try it on?"),
                                        mapOf("speaker", "Assistant", "text", "Sure! Here's a medium. The fitting rooms are right over there on the left.")
                                ),
                                "highlights", List.of(
                                        mapOf("expr", "I'm just looking", "trans", "Estou apenas dando uma olhada", "ctx", "Thanks, I'm just looking right now."),
                                        mapOf("expr", "How much is this...?", "trans", "Quanto custa este(a)...?", "ctx", "How much is this green jacket?"),
                                        mapOf("expr", "try it on", "trans", "experimentar (roupa/calçado)", "ctx", "Can I try it on?"),
                                        mapOf("expr", "fitting rooms", "trans", "provadores", "ctx", "The fitting rooms are right over there.")
                                )
                        )),
                step(lesson, StepType.COMPREHENSION, 3, "Compreensão Situacional",
                        "Verifique sua compreensão dos preços, tamanhos e orientações na loja.",
                        mapOf("questions", List.of(
                                mapOf("id", 1, "prompt", "1. Qual é o preço da jaqueta verde e que condição especial ela tem hoje?", "options", List.of(
                                        mapOf("text", "Custa 65 dólares e está com 20% de desconto hoje.", "correct", true, "explanation", "Correto! 'sixty-five dollars, and it's twenty percent off today'."),
                                        mapOf("text", "Custa 20 dólares sem desconto.", "correct", false, "explanation", "Incorreto: 20% é o desconto ('twenty percent off')."),
                                        mapOf("text", "Está esgotada e não pode ser vendida.", "correct", false, "explanation", "Incorreto: O atendente entrega o tamanho médio.")
                                )),
                                mapOf("id", 2, "prompt", "2. Que tamanho o cliente pediu para experimentar?", "options", List.of(
                                        mapOf("text", "Tamanho médio ('a medium').", "correct", true, "explanation", "Exato! 'Do you have this in a medium?'."),
                                        mapOf("text", "Tamanho extra grande ('extra large').", "correct", false, "explanation", "Incorreto: Ele solicitou tamanho M (medium)."),
                                        mapOf("text", "Tamanho pequeno ('small').", "correct", false, "explanation", "Incorreto: Ele pediu 'medium'.")
                                )),
                                mapOf("id", 3, "prompt", "3. Onde ficam os provadores (fitting rooms)?", "options", List.of(
                                        mapOf("text", "Logo ali à esquerda ('right over there on the left').", "correct", true, "explanation", "Perfeito! 'fitting rooms' (ou 'changing rooms' no UK) são os provadores."),
                                        mapOf("text", "No segundo andar ao lado do caixa.", "correct", false, "explanation", "Incorreto: Ficam no mesmo andar, à esquerda."),
                                        mapOf("text", "A loja não possui provadores.", "correct", false, "explanation", "Incorreto: O vendedor indica exatamente onde ficam.")
                                ))
                        ))),
                step(lesson, StepType.CHUNKS, 4, "Laboratório de Chunks & FSRS",
                        "Salve os 5 blocos mais úteis para compras no seu FSRS v4.",
                        mapOf("chunks", List.of(
                                mapOf("id", "a1l5c1", "expression", "I'm just looking, thanks", "translation", "Estou só olhando, obrigado(a)", "context", "Can I help you? — I'm just looking, thanks!", "phoneticTip", "Frase mágica e super educada ao entrar em qualquer loja"),
                                mapOf("id", "a1l5c2", "expression", "How much is this / are these?", "translation", "Quanto custa isto / custam estes?", "context", "How much is this jacket? / How much are these sneakers?", "phoneticTip", "Singular = 'is this'; plural (sapatos, calças) = 'are these'"),
                                mapOf("id", "a1l5c3", "expression", "Do you have this in a medium?", "translation", "Vocês têm isso no tamanho M?", "context", "I love this shirt — do you have it in a medium?", "phoneticTip", "Use 'in a small / medium / large'"),
                                mapOf("id", "a1l5c4", "expression", "Can I try it on?", "translation", "Posso experimentar?", "context", "Can I try it on? Where are the fitting rooms?", "phoneticTip", "Para roupas, sempre use 'try on' (não 'prove' nem 'experiment')"),
                                mapOf("id", "a1l5c5", "expression", "I'll take it!", "translation", "Vou levar!", "context", "It fits great — I'll take it!", "phoneticTip", "Fórmula natural no caixa ou ao sair do provador")
                        ))),
                step(lesson, StepType.LISTENING_BLANKS, 5, "Treino Auditivo Lacunado",
                        "Ouça as frases da loja e escolha a palavra exata ouvida.",
                        mapOf("blanks", List.of(
                                mapOf("id", 1, "audioText", "Do you have this in a medium? Can I try it on?", "maskedSentence", "Do you have this in a medium? Can I ________ it on?", "missingWord", "try", "hint", "Verbo do phrasal verb para 'experimentar roupas'", "options", List.of("try", "prove", "test", "wear")),
                                mapOf("id", 2, "audioText", "The fitting rooms are right over there on the left.", "maskedSentence", "The ________ rooms are right over there on the left.", "missingWord", "fitting", "hint", "Palavra usada antes de 'rooms' para 'provadores'", "options", List.of("fitting", "sitting", "meeting", "waiting"))
                        ))),
                step(lesson, StepType.PRACTICE, 6, "Prática de Compras (Armadilhas PT → EN)",
                        "Escolha a opção natural e evite falsos cognatos como 'experiment' ou 'prove'.",
                        mapOf("scenarios", List.of(
                                mapOf("id", 1, "title", "Cenário 1: Pedindo para experimentar um casaco", "instruction", "Como perguntar se você pode provar uma jaqueta?", "options", List.of(
                                        mapOf("text", "Excuse me, can I try this jacket on?", "correct", true, "explanation", "Perfeito! 'Try ... on' é o único phrasal verb natural para experimentar roupas."),
                                        mapOf("text", "Excuse me, can I prove this jacket?", "correct", false, "explanation", "Falso amigo! 'Prove' significa provar um fato/teorema, nunca experimentar roupas.")
                                )),
                                mapOf("id", 2, "title", "Cenário 2: Perguntando o preço de um par de tênis", "instruction", "Como perguntar o preço de tênis (plural) corretamente?", "options", List.of(
                                        mapOf("text", "How much are these sneakers?", "correct", true, "explanation", "Exato! 'Sneakers' está no plural, então usamos 'are these'."),
                                        mapOf("text", "How much is this sneakers?", "correct", false, "explanation", "Atenção à concordância: itens em par (shoes, sneakers, jeans) usam plural 'are these'.")
                                )),
                                mapOf("id", 3, "title", "Cenário 3: Decidindo comprar após experimentar", "instruction", "A peça serviu perfeitamente e você quer comprá-la:", "options", List.of(
                                        mapOf("text", "It fits great! I'll take it.", "correct", true, "explanation", "Naturalíssimo! 'It fits great' (serviu muito bem) + 'I'll take it' (vou levar)."),
                                        mapOf("text", "It serves good! I will carry it.", "correct", false, "explanation", "Armadilha PT→EN: roupa que serve usa o verbo 'fit' ('It fits'), e comprar usa 'I'll take it'.")
                                ))
                        ))),
                step(lesson, StepType.ROLEPLAY, 7, "Simulação Ativa na Loja de Roupas",
                        "Conduza a conversa com o atendente em 2 turnos completos.",
                        mapOf(
                                "partnerName", "Store Assistant (Chicago)",
                                "turns", List.of(
                                        mapOf(
                                                "partnerLine", "Hi there! Welcome to Lakefront Apparel. Can I help you find anything today?",
                                                "promptLabel", "Pergunte o preço da jaqueta e se há tamanho médio:",
                                                "choices", List.of(
                                                        mapOf("label", "Hi, thanks! How much is this blue jacket, and do you have it in a medium?", "correct", true, "feedback", "Excelente! Direto, cordial e preciso."),
                                                        mapOf("label", "How many money for jacket?", "correct", false, "feedback", "Para preço usamos sempre 'How much is this...?'."),
                                                        mapOf("label", "No, I hate jackets.", "correct", false, "feedback", "Se não precisar de ajuda, basta dizer 'I'm just looking, thanks!'.")
                                                )
                                        ),
                                        mapOf(
                                                "partnerLine", "It's fifty-nine dollars, and yes, here's a medium! Would you like to try it on?",
                                                "promptLabel", "Confirme que quer experimentar e pergunte onde fica o provador:",
                                                "choices", List.of(
                                                        mapOf("label", "Yes, please! Where are the fitting rooms?", "correct", true, "feedback", "Perfeito! Você perguntou pelo provador como um nativo."),
                                                        mapOf("label", "Yes, I want to prove it now.", "correct", false, "feedback", "Evite 'prove' para roupas — use 'try it on' e 'fitting rooms'."),
                                                        mapOf("label", "It is too expensive, goodbye.", "correct", false, "feedback", "Se preferir não levar, diga 'I'll think about it, thank you!'.")
                                                )
                                        )
                                )
                        )),
                step(lesson, StepType.PRODUCTION, 8, "Produção Ativa Avaliada pelo LIE",
                        "Escreva 2 a 3 frases em inglês perguntando o preço de uma roupa, pedindo outro tamanho e perguntando se pode experimentar.",
                        mapOf(
                                "rubricPrompt", "Você gostou de uma camisa ou jaqueta na loja. Escreva 2 a 3 frases em inglês perguntando o preço ('How much is/are...'), perguntando se há no seu tamanho ('Do you have this in a...') e pedindo para experimentar ('try it on' / 'fitting rooms').",
                                "placeholder", "Ex: Excuse me, how much is this jacket? Do you have it in a medium? Can I try it on? Where are the fitting rooms?",
                                "criteriaHint", "Critérios LIE: Preço ('How much'), tamanho ('in a small/medium/large') e 'try it on' ou 'fitting rooms'.",
                                "intentKeywords", List.of("jacket", "shirt", "shoes", "jeans", "small", "medium", "large", "size", "fitting room"),
                                "accuracyKeywords", List.of("how much", "do you have", "try it on", "try this on", "i'll take"),
                                "pragmaticKeywords", List.of("excuse me", "please", "thank", "hi"),
                                "successComment", "Compras nota dez! Você usou 'How much', tamanho correto e 'try it on' sem cair em nenhum falso cognato.",
                                "partialComment", "Boa produção aprovada! Para nota máxima, inclua também 'Can I try it on?' ou 'Where are the fitting rooms?'.",
                                "retryComment", "Inclua 'How much is/are...', peça um tamanho ('in a medium/large') e pergunte se pode experimentar ('Can I try it on?')."
                        ))
        );
    }
}
