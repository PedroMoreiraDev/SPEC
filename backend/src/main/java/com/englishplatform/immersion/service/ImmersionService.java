package com.englishplatform.immersion.service;

import com.englishplatform.aitutor.service.LlmClient;
import com.englishplatform.immersion.dto.ImmersionContentResponse;
import com.englishplatform.immersion.dto.ImmersionExerciseDto;
import com.englishplatform.immersion.dto.ImmersionRequest;
import com.englishplatform.immersion.dto.VocabularyChunkDto;
import com.englishplatform.student.domain.CefrLevel;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class ImmersionService {

    private static final int MAX_CACHE_ENTRIES = 64;

    private static final String ARTICLE_SYSTEM_PROMPT = """
            You are an Applied Linguist and Editorial Writer creating engaging English immersion articles for Brazilian Portuguese (PT-BR) learners.
            Given a user topic and target CEFR level (A1, A2, B1, B2, or C1), write a genuinely interesting, factual, modern English article calibrated STRICTLY to that CEFR level (Krashen i+1):
            - A1: Short, concrete sentences (8-12 words avg), everyday high-frequency vocabulary, Present Simple / simple past.
            - A2: Clear, engaging everyday narrative, common phrasal verbs, straightforward connectors (because, so, however).
            - B1: Rich connected paragraphs, natural collocations, idiomatic everyday expressions, varied tenses.
            - B2: Nuanced editorial prose, discourse markers (nevertheless, consequently), natural idioms and precision vocabulary.
            - C1: Sophisticated magazine-grade writing, subtle stylistic register, high-impact academic/professional collocations.

            Return ONLY valid JSON matching this exact schema (no markdown fences):
            {
              "title": "Engaging English editorial headline about the topic",
              "summary": "1-sentence English teaser calibrated to the target CEFR level",
              "readTimeMinutes": 3,
              "paragraphs": [
                "Paragraph 1 in authentic English (3-4 sentences)",
                "Paragraph 2 in authentic English (3-4 sentences)",
                "Paragraph 3 in authentic English (3-4 sentences)"
              ],
              "highlightedVocabulary": [
                {
                  "expression": "exact phrase or word that appears verbatim inside one of the paragraphs above",
                  "translationPt": "natural Brazilian Portuguese translation",
                  "contextSentence": "the exact sentence from the paragraphs containing the expression",
                  "explanation": "concise pedagogical tip in Brazilian Portuguese explaining nuance or usage"
                }
              ],
              "exercises": [
                {
                  "id": "q1",
                  "question": "Reading comprehension or vocabulary-in-context question written in Brazilian Portuguese",
                  "options": ["Option A in PT-BR or EN", "Option B", "Option C", "Option D"],
                  "correctOptionIndex": 0,
                  "explanation": "Clear explanation in Brazilian Portuguese referencing the article"
                }
              ]
            }

            Strict rules:
            - NEVER write generic meta-paragraphs about "learning English". Write an actual engaging article about the requested topic!
            - Include 5 to 6 items in highlightedVocabulary, and every expression MUST appear verbatim (case-insensitive) inside paragraphs.
            - Include exactly 3 items in exercises with 4 plausible options each and accurate correctOptionIndex (0-3).
            """;

    private static final String LOOKUP_SYSTEM_PROMPT = """
            You are a bilingual English -> Brazilian Portuguese (PT-BR) Applied Linguist dictionary assistant.
            Given an English word or phrase and the sentence where it appeared, return ONLY valid JSON:
            {
              "translationPt": "concise, natural PT-BR translation matching this exact context",
              "explanation": "1 concise sentence in PT-BR explaining how native speakers use this expression in context"
            }
            """;

    private final ObjectMapper objectMapper;
    private final LlmClient llmClient;
    private final RestClient restClient;
    private final Map<String, ImmersionContentResponse> articleCache = Collections.synchronizedMap(
            new LinkedHashMap<>(MAX_CACHE_ENTRIES, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, ImmersionContentResponse> eldest) {
                    return size() > MAX_CACHE_ENTRIES;
                }
            }
    );

    public ImmersionService(ObjectMapper objectMapper, LlmClient llmClient) {
        this.objectMapper = objectMapper;
        this.llmClient = llmClient;
        this.restClient = RestClient.builder().build();
    }

    public ImmersionContentResponse generateContent(ImmersionRequest request) {
        String cleanTopic = request.getTopic().trim();
        CefrLevel level = request.getTargetCefr() != null ? request.getTargetCefr() : CefrLevel.B1;
        String lower = cleanTopic.toLowerCase();
        String cacheKey = lower + "::" + level.name();

        log.info("Generating immersion content for topic: '{}' at level: {}", cleanTopic, level);

        ImmersionContentResponse cached = articleCache.get(cacheKey);
        if (cached != null) {
            log.debug("Explore cache HIT for '{}'", cacheKey);
            return cached;
        }

        // 1. Try real on-demand Gemini 2.5 Flash CEFR-calibrated article generation
        Optional<ImmersionContentResponse> aiArticle = generateWithGemini(cleanTopic, level);
        if (aiArticle.isPresent()) {
            articleCache.put(cacheKey, aiArticle.get());
            return aiArticle.get();
        }

        // 2. Graceful curated fallback when GEMINI_API_KEY is absent (e.g. test profile / offline)
        if (lower.contains("gta") || lower.contains("grand theft auto") || lower.contains("vice city")) {
            return buildGta6Content(cleanTopic, level);
        } else if (lower.contains("formula 1") || lower.contains("f1") || lower.contains("racing")) {
            return buildFormula1Content(cleanTopic, level);
        } else if (lower.contains("space") || lower.contains("spacex") || lower.contains("nasa") || lower.contains("mars")) {
            return buildSpaceContent(cleanTopic, level);
        } else if (lower.contains("ai") || lower.contains("artificial intelligence") || lower.contains("cyberpunk") || lower.contains("tech")) {
            return buildAiTechContent(cleanTopic, level);
        } else {
            return buildGenericCustomContent(cleanTopic, level);
        }
    }

    private Optional<ImmersionContentResponse> generateWithGemini(String topic, CefrLevel level) {
        String userPrompt = String.format(
                "Topic: %s\nTarget CEFR Level: %s\nGenerate an authentic, engaging 3-paragraph English article strictly calibrated to CEFR %s, with 5-6 highlighted vocabulary chunks that appear verbatim in the text and 3 comprehension exercises.",
                topic, level.name(), level.name()
        );

        Optional<AiImmersionPayload> payloadOpt = llmClient.generateStructuredJson(
                ARTICLE_SYSTEM_PROMPT,
                userPrompt,
                AiImmersionPayload.class
        );

        if (payloadOpt.isEmpty()) {
            return Optional.empty();
        }

        AiImmersionPayload p = payloadOpt.get();
        if (p.getTitle() == null || p.getTitle().isBlank()
                || p.getParagraphs() == null || p.getParagraphs().isEmpty()) {
            return Optional.empty();
        }

        List<String> paragraphs = p.getParagraphs().stream()
                .filter(s -> s != null && !s.isBlank())
                .toList();
        if (paragraphs.isEmpty()) {
            return Optional.empty();
        }

        List<VocabularyChunkDto> vocab = new ArrayList<>();
        if (p.getHighlightedVocabulary() != null) {
            for (AiVocabItem item : p.getHighlightedVocabulary()) {
                if (item != null && item.getExpression() != null && !item.getExpression().isBlank()
                        && item.getTranslationPt() != null && !item.getTranslationPt().isBlank()) {
                    vocab.add(VocabularyChunkDto.builder()
                            .expression(item.getExpression().trim())
                            .translationPt(item.getTranslationPt().trim())
                            .contextSentence(item.getContextSentence() != null && !item.getContextSentence().isBlank()
                                    ? item.getContextSentence().trim()
                                    : paragraphs.get(0))
                            .explanation(item.getExplanation() != null ? item.getExplanation().trim() : "")
                            .build());
                }
            }
        }

        List<ImmersionExerciseDto> exercises = new ArrayList<>();
        if (p.getExercises() != null) {
            int idx = 1;
            for (AiExerciseItem ex : p.getExercises()) {
                if (ex != null && ex.getQuestion() != null && !ex.getQuestion().isBlank()
                        && ex.getOptions() != null && ex.getOptions().size() >= 2) {
                    int safeCorrectIdx = Math.max(0, Math.min(ex.getOptions().size() - 1, ex.getCorrectOptionIndex()));
                    exercises.add(ImmersionExerciseDto.builder()
                            .id(ex.getId() != null && !ex.getId().isBlank() ? ex.getId() : "ai-q" + idx)
                            .question(ex.getQuestion().trim())
                            .options(ex.getOptions())
                            .correctOptionIndex(safeCorrectIdx)
                            .explanation(ex.getExplanation() != null ? ex.getExplanation().trim() : "")
                            .build());
                    idx++;
                }
            }
        }

        int readMinutes = p.getReadTimeMinutes() > 0 && p.getReadTimeMinutes() <= 15
                ? p.getReadTimeMinutes()
                : Math.max(2, (int) Math.ceil(paragraphs.stream().mapToInt(s -> s.split("\\s+").length).sum() / 130.0));

        return Optional.of(ImmersionContentResponse.builder()
                .id(UUID.randomUUID().toString())
                .topic(topic)
                .title(p.getTitle().trim())
                .cefrLevel(level)
                .readTimeMinutes(readMinutes)
                .summary(p.getSummary() != null && !p.getSummary().isBlank()
                        ? p.getSummary().trim()
                        : "Artigo de imersão calibrado ao nível CEFR " + level.name() + " sobre " + topic + ".")
                .paragraphs(paragraphs)
                .youtubeVideoId(resolveCuratedYoutubeId(topic))
                .highlightedVocabulary(vocab)
                .exercises(exercises)
                .poweredByAi(true)
                .build());
    }

    private String resolveCuratedYoutubeId(String topic) {
        String lower = topic.toLowerCase();
        if (lower.contains("gta") || lower.contains("grand theft auto") || lower.contains("vice city")) {
            return "QdBZY2fkU-0";
        } else if (lower.contains("formula 1") || lower.contains("f1")) {
            return "gL3F6Kx0Y9s";
        } else if (lower.contains("spacex") || lower.contains("starship")) {
            return "921VbEMA65I";
        } else if (lower.contains("artificial intelligence") || lower.contains("llm")) {
            return "aircAruvnKk";
        }
        return null;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    static class AiImmersionPayload {
        private String title;
        private String summary;
        private int readTimeMinutes;
        private List<String> paragraphs;
        private List<AiVocabItem> highlightedVocabulary;
        private List<AiExerciseItem> exercises;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    static class AiVocabItem {
        private String expression;
        private String translationPt;
        private String contextSentence;
        private String explanation;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    static class AiExerciseItem {
        private String id;
        private String question;
        private List<String> options;
        private int correctOptionIndex;
        private String explanation;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    static class AiLookupPayload {
        private String translationPt;
        private String explanation;
    }

    public List<String> getTrendingTopics() {
        return List.of(
                "GTA 6: Vice City & The Next Generation of Open-World",
                "Formula 1: The Science of High-Speed Pit Stops",
                "SpaceX Starship: Humanity's Journey to Mars",
                "Artificial Intelligence: How LLMs Think and Reason",
                "Street Food Culture in Tokyo & Kyoto Night Markets",
                "Cyberpunk Cities: Fiction vs Modern Mega-Metropolises"
        );
    }

    private ImmersionContentResponse buildGta6Content(String topic, CefrLevel level) {
        List<String> paragraphs = List.of(
                "Rockstar Games is preparing to launch Grand Theft Auto VI, arguably the most anticipated video game release in entertainment history. Set in the fictional sun-soaked state of Leonida—anchored by the neon streets of Vice City—the game aims to redefine open-world immersion with unprecedented fidelity and reactive artificial intelligence.",
                "The narrative centers around Lucia and her partner in crime, marking the franchise's first modern female protagonist in a Bonnie and Clyde-inspired crime saga. Players will navigate through modern satirical takes on social media culture, sprawling tropical wetlands, and densely populated urban environments where every NPC has believable daily routines.",
                "Industry analysts point out that the benchmark set by GTA V over a decade ago leaves little room for error. Gamers around the globe are eager to experience the physics improvements, next-generation lighting engines, and living ecosystem that could push contemporary hardware to its absolute limits."
        );

        List<VocabularyChunkDto> vocab = List.of(
                VocabularyChunkDto.builder()
                        .expression("unprecedented fidelity")
                        .translationPt("fidelidade sem precedentes")
                        .contextSentence("The game aims to redefine open-world immersion with unprecedented fidelity.")
                        .explanation("Usado para descrever níveis extremos de detalhes visuais e técnicos nunca antes vistos.")
                        .build(),
                VocabularyChunkDto.builder()
                        .expression("partner in crime")
                        .translationPt("cúmplice / parceiro de aventuras")
                        .contextSentence("The narrative centers around Lucia and her partner in crime.")
                        .explanation("Expressão idiomática popular em inglês para designar amigos íntimos ou cúmplices inseparáveis.")
                        .build(),
                VocabularyChunkDto.builder()
                        .expression("little room for error")
                        .translationPt("pouca margem para erro")
                        .contextSentence("The high expectations leave little room for error.")
                        .explanation("Expressão comum em ambientes de alta cobrança onde a perfeição é esperada.")
                        .build(),
                VocabularyChunkDto.builder()
                        .expression("living ecosystem")
                        .translationPt("ecossistema vivo / dinâmico")
                        .contextSentence("Players will explore a living ecosystem with reactive wildlife.")
                        .explanation("Termo de design de jogos para ambientes onde animais e pessoas agem espontaneamente.")
                        .build()
        );

        List<ImmersionExerciseDto> exercises = List.of(
                ImmersionExerciseDto.builder()
                        .id("gta-q1")
                        .question("O que a expressão idiomática 'partner in crime' significa no contexto do texto?")
                        .options(List.of(
                                "Um parceiro ou parceira que faz travessuras ou crimes em conjunto com alguém.",
                                "Um policial encarregado de investigar assaltos armados.",
                                "Um advogado de defesa em casos criminais complexos.",
                                "Um rival que disputa território na mesma cidade."
                        ))
                        .correctOptionIndex(0)
                        .explanation("'Partner in crime' descreve duas pessoas que agem juntas como cúmplices em aventuras ou delitos.")
                        .build(),
                ImmersionExerciseDto.builder()
                        .id("gta-q2")
                        .question("De acordo com o artigo, onde se passa o enredo principal do jogo?")
                        .options(List.of(
                                "Nas ruas chuvosas de Liberty City e Alderney.",
                                "No estado fictício de Leonida, que inclui a cidade de Vice City.",
                                "Na cidade de San Fierro durante a década de 1990.",
                                "Em uma ilha caribenha isolada do continente."
                        ))
                        .correctOptionIndex(1)
                        .explanation("O texto afirma expressamente: 'Set in the fictional sun-soaked state of Leonida—anchored by the neon streets of Vice City'.")
                        .build(),
                ImmersionExerciseDto.builder()
                        .id("gta-q3")
                        .question("Escolha a frase que melhor substitui 'little room for error':")
                        .options(List.of(
                                "The company has complete freedom to fail.",
                                "Any mistake could disappoint millions of expectant players.",
                                "Errors are welcomed as natural learning experiments.",
                                "The developers are working with zero deadlines."
                        ))
                        .correctOptionIndex(1)
                        .explanation("'Little room for error' significa que a tolerância a falhas é mínima perante a alta expectativa.")
                        .build()
        );

        return ImmersionContentResponse.builder()
                .id(UUID.randomUUID().toString())
                .topic(topic)
                .title("GTA VI: Inside the Most Anticipated Game in Entertainment History")
                .cefrLevel(level)
                .readTimeMinutes(4)
                .summary("Explore the Vice City setting, narrative innovations, and key entertainment vocabulary surrounding the launch of Grand Theft Auto VI.")
                .paragraphs(paragraphs)
                .youtubeVideoId("QdBZY2fkU-0") // Trailer oficial 1
                .highlightedVocabulary(vocab)
                .exercises(exercises)
                .build();
    }

    private ImmersionContentResponse buildFormula1Content(String topic, CefrLevel level) {
        List<String> paragraphs = List.of(
                "Formula 1 represents the pinnacle of automotive engineering, where milliseconds determine victory and aerodynamic downforce dictates high-speed cornering stability. Teams invest hundreds of millions in carbon-fiber chassis, hybrid power units, and real-time telemetry analysis.",
                "During a grand prix, executing the 'undercut' strategy requires flawless pit crew coordination. In less than two seconds, twenty mechanics swap four scorching tires while the driver holds the car poised on clutch and throttle, waiting for the release green light.",
                "Beyond the track, modern F1 has captivated a global audience through digital storytelling, high-stakes driver market rivalries, and the intense battle between engineers pushing the technical regulations to their razor edge."
        );

        List<VocabularyChunkDto> vocab = List.of(
                VocabularyChunkDto.builder()
                        .expression("pinnacle of engineering")
                        .translationPt("ápice / ponto mais alto da engenharia")
                        .contextSentence("Formula 1 represents the pinnacle of automotive engineering.")
                        .explanation("Expressão elegante para definir o auge do desenvolvimento técnico em uma área.")
                        .build(),
                VocabularyChunkDto.builder()
                        .expression("undercut strategy")
                        .translationPt("estratégia de antecipação de parada (undercut)")
                        .contextSentence("Executing the undercut strategy requires stopping a lap earlier on fresh tires.")
                        .explanation("Tática do automobilismo em que o piloto entra no box antes do rival para ultrapassá-lo na pista limpa.")
                        .build(),
                VocabularyChunkDto.builder()
                        .expression("high-stakes")
                        .translationPt("de alto risco / onde muito está em jogo")
                        .contextSentence("The drivers compete in a high-stakes championship.")
                        .explanation("Palavra amplamente usada em negócios, esportes e política para situações de alto risco e recompensa.")
                        .build()
        );

        List<ImmersionExerciseDto> exercises = List.of(
                ImmersionExerciseDto.builder()
                        .id("f1-q1")
                        .question("O termo 'high-stakes' reflete que a competição:")
                        .options(List.of(
                                "Envolve riscos e consequências gigantescas para os competidores.",
                                "É um esporte exclusivamente amador sem prêmios em dinheiro.",
                                "Acontece apenas em pistas com cercas de proteção altas.",
                                "Não exige pressão nem resultados imediatos das equipes."
                        ))
                        .correctOptionIndex(0)
                        .explanation("'High-stakes' significa que os riscos e investimentos envolvidos são elevadíssimos.")
                        .build()
        );

        return ImmersionContentResponse.builder()
                .id(UUID.randomUUID().toString())
                .topic(topic)
                .title("Formula 1: High-Speed Aerodynamics & Split-Second Pit Stops")
                .cefrLevel(level)
                .readTimeMinutes(3)
                .summary("Understand the technical vocabulary and strategic pressure behind modern Formula 1 racing.")
                .paragraphs(paragraphs)
                .youtubeVideoId("gL3F6Kx0Y9s")
                .highlightedVocabulary(vocab)
                .exercises(exercises)
                .build();
    }

    private ImmersionContentResponse buildSpaceContent(String topic, CefrLevel level) {
        List<String> paragraphs = List.of(
                "Space exploration is undergoing a revolutionary paradigm shift. With reusable rockets capable of upright booster landings, the cost of putting mass into low Earth orbit has dropped dramatically over the past decade.",
                "Engineers and astrophysicists are now turning their gaze toward deep space architectures. The vision of self-sustaining colonies on the Moon and Mars demands closed-loop life support systems, in-situ resource utilization, and nuclear propulsion methods.",
                "As commercial enterprises collaborate with national agencies, the global space economy is projected to exceed a trillion dollars, inspiring a new generation of scientists to reach for the stars."
        );

        List<VocabularyChunkDto> vocab = List.of(
                VocabularyChunkDto.builder()
                        .expression("paradigm shift")
                        .translationPt("mudança de paradigma / transformação radical")
                        .contextSentence("Space exploration is undergoing a revolutionary paradigm shift.")
                        .explanation("Conceito essencial em ciência e negócios para mudanças profundas de modelo de pensamento.")
                        .build(),
                VocabularyChunkDto.builder()
                        .expression("self-sustaining")
                        .translationPt("autossustentável")
                        .contextSentence("Building self-sustaining colonies on Mars requires local oxygen production.")
                        .explanation("Capaz de se manter por recursos próprios sem depender de remessas da Terra.")
                        .build()
        );

        List<ImmersionExerciseDto> exercises = List.of(
                ImmersionExerciseDto.builder()
                        .id("space-q1")
                        .question("Qual foi a principal causa para a redução do custo de lançamento espacial?")
                        .options(List.of(
                                "O uso de foguetes reutilizáveis que pousam verticalmente.",
                                "A diminuição do tamanho dos satélites comerciais.",
                                "O cancelamento de todas as missões tripuladas à Lua.",
                                "A descoberta de combustíveis fósseis em asteroides."
                        ))
                        .correctOptionIndex(0)
                        .explanation("O texto destaca: 'With reusable rockets capable of upright booster landings, the cost has dropped dramatically'.")
                        .build()
        );

        return ImmersionContentResponse.builder()
                .id(UUID.randomUUID().toString())
                .topic(topic)
                .title("Beyond Earth: Reusable Rockets and Interplanetary Architecture")
                .cefrLevel(level)
                .readTimeMinutes(3)
                .summary("Master scientific, aerospace, and futurist terminology while exploring deep space exploration.")
                .paragraphs(paragraphs)
                .youtubeVideoId("921VbEMA65I")
                .highlightedVocabulary(vocab)
                .exercises(exercises)
                .build();
    }

    private ImmersionContentResponse buildAiTechContent(String topic, CefrLevel level) {
        List<String> paragraphs = List.of(
                "Artificial Intelligence has rapidly evolved from theoretical neural network research into an everyday engine of software development, creative synthesis, and complex problem solving.",
                "Large Language Models (LLMs) operate by identifying intricate statistical patterns across billions of parameters. Instead of merely retrieving pre-written answers, they demonstrate reasoning heuristics and contextual adaptability.",
                "As autonomous agents begin executing multi-step workflows, questions surrounding safety guardrails, intellectual property, and human-AI collaboration have become paramount across global industries."
        );

        List<VocabularyChunkDto> vocab = List.of(
                VocabularyChunkDto.builder()
                        .expression("intricate statistical patterns")
                        .translationPt("padrões estatísticos complexos / intrincados")
                        .contextSentence("Models operate by identifying intricate statistical patterns across datasets.")
                        .explanation("Refere-se a conexões sutis e sofisticadas em grandes volumes de dados.")
                        .build(),
                VocabularyChunkDto.builder()
                        .expression("paramount")
                        .translationPt("de suma importância / primordial")
                        .contextSentence("Safety guardrails have become paramount in modern AI development.")
                        .explanation("Adjetivo formal de alto nível muito comum em artigos e ensaios em inglês.")
                        .build()
        );

        List<ImmersionExerciseDto> exercises = List.of(
                ImmersionExerciseDto.builder()
                        .id("ai-q1")
                        .question("O adjetivo 'paramount' é sinônimo direto de:")
                        .options(List.of(
                                "Extremely important / supreme",
                                "Minor / negligible",
                                "Temporary / fleeting",
                                "Unpredictable / random"
                        ))
                        .correctOptionIndex(0)
                        .explanation("'Paramount' significa algo da maior relevância ou prioridade máxima.")
                        .build()
        );

        return ImmersionContentResponse.builder()
                .id(UUID.randomUUID().toString())
                .topic(topic)
                .title("Artificial Intelligence: The Frontiers of Machine Reasoning & Agents")
                .cefrLevel(level)
                .readTimeMinutes(3)
                .summary("Learn cutting-edge terminology for artificial intelligence, machine learning, and technological ethics.")
                .paragraphs(paragraphs)
                .youtubeVideoId("aircAruvnKk")
                .highlightedVocabulary(vocab)
                .exercises(exercises)
                .build();
    }

    private ImmersionContentResponse buildGenericCustomContent(String topic, CefrLevel level) {
        String capitalized = topic.substring(0, 1).toUpperCase() + topic.substring(1);
        List<String> paragraphs = List.of(
                String.format("Delving into the world of %s reveals a fascinating blend of passion, modern culture, and evolving perspectives. Enthusiasts and newcomers alike are constantly discovering fresh ways to engage with this subject, sharing insights across international communities.", capitalized),
                String.format("From a pedagogical viewpoint, exploring %s in English allows you to absorb authentic phrasing naturally. Instead of memorizing isolated grammar rules, you encounter vocabulary embedded in realistic, compelling contexts that speak directly to your curiosity.", capitalized),
                String.format("As you read and reflect on %s, notice the natural transition words, descriptive adjectives, and specialized terms that native speakers instinctively use when discussing their favorite passions.", capitalized)
        );

        List<VocabularyChunkDto> vocab = List.of(
                VocabularyChunkDto.builder()
                        .expression("delving into")
                        .translationPt("aprofundar-se / mergulhar em")
                        .contextSentence(String.format("Delving into the world of %s reveals fresh perspectives.", topic))
                        .explanation("Phrasal verb elegante para investigar ou explorar a fundo um tema.")
                        .build(),
                VocabularyChunkDto.builder()
                        .expression("compelling contexts")
                        .translationPt("contextos cativantes / irresistíveis")
                        .contextSentence("Language is acquired best when embedded in compelling contexts.")
                        .explanation("Contextos que prendem a atenção do aluno e reduzem a barreira do aprendizado.")
                        .build(),
                VocabularyChunkDto.builder()
                        .expression("instinctively use")
                        .translationPt("usam instintivamente / naturalmente")
                        .contextSentence("Native speakers instinctively use specialized terms.")
                        .explanation("Habilidade de falar e escolher palavras sem tradução mental consciente.")
                        .build()
        );

        List<ImmersionExerciseDto> exercises = List.of(
                ImmersionExerciseDto.builder()
                        .id("custom-q1")
                        .question(String.format("Qual é a tradução mais precisa para o phrasal verb 'delve into' no contexto de '%s'?", topic))
                        .options(List.of(
                                "Mergulhar fundo / investigar detalhadamente um assunto.",
                                "Abandonar um projeto por falta de tempo.",
                                "Criticar duramente a opinião de outras pessoas.",
                                "Memorizar uma lista de palavras sem entender o sentido."
                        ))
                        .correctOptionIndex(0)
                        .explanation("'To delve into' significa investigar, examinar ou aprofundar-se em um determinado tópico.")
                        .build(),
                ImmersionExerciseDto.builder()
                        .id("custom-q2")
                        .question("Por que o texto sugere que ler sobre tópicos de interesse pessoal acelera o aprendizado?")
                        .options(List.of(
                                "Porque as palavras são aprendidas em contextos cativantes e relevantes para o aluno.",
                                "Porque elimina completamente a necessidade de praticar pronúncia.",
                                "Porque textos curtos não exigem esforço de atenção.",
                                "Porque todas as palavras em inglês têm tradução idêntica ao português."
                        ))
                        .correctOptionIndex(0)
                        .explanation("O aprendizado com 'compelling contexts' torna a absorção lexical orgânica e duradoura.")
                        .build()
        );

        return ImmersionContentResponse.builder()
                .id(UUID.randomUUID().toString())
                .topic(topic)
                .title(String.format("Exploring %s: An Immersive Journey Through Contemporary English", capitalized))
                .cefrLevel(level)
                .readTimeMinutes(3)
                .summary(String.format("Discover natural vocabulary and communicative expressions centered around %s.", topic))
                .paragraphs(paragraphs)
                .youtubeVideoId(null)
                .highlightedVocabulary(vocab)
                .exercises(exercises)
                .build();
    }

    public VocabularyChunkDto lookupExpression(com.englishplatform.immersion.dto.LookupWordRequest request) {
        String raw = request.getExpression() != null ? request.getExpression().trim() : "";
        // Limpa caracteres especiais nas pontas
        String cleaned = raw.replaceAll("^[^a-zA-Z0-9]+|[^a-zA-Z0-9]+$", "");
        if (cleaned.isBlank()) {
            cleaned = raw;
        }

        String lower = cleaned.toLowerCase();
        String context = request.getContextSentence() != null && !request.getContextSentence().isBlank()
                ? request.getContextSentence().trim()
                : String.format("Found in natural reading context: \"%s\"", cleaned);

        // 1. Verifica dicionário local calibrado com explicações pedagógicas ricas
        java.util.Map<String, String[]> dictionary = getStaticDictionary();
        if (dictionary.containsKey(lower)) {
            String[] entry = dictionary.get(lower);
            return VocabularyChunkDto.builder()
                    .expression(cleaned)
                    .translationPt(entry[0])
                    .contextSentence(context)
                    .explanation(entry[1])
                    .build();
        }

        // 1.5 Tradução contextual com Gemini 2.5 Flash quando configurado
        Optional<AiLookupPayload> aiLookup = llmClient.generateStructuredJson(
                LOOKUP_SYSTEM_PROMPT,
                String.format("Expression: \"%s\"\nContext Sentence: \"%s\"", cleaned, context),
                AiLookupPayload.class
        );
        if (aiLookup.isPresent()
                && aiLookup.get().getTranslationPt() != null
                && !aiLookup.get().getTranslationPt().isBlank()) {
            return VocabularyChunkDto.builder()
                    .expression(cleaned)
                    .translationPt(aiLookup.get().getTranslationPt().trim())
                    .contextSentence(context)
                    .explanation(aiLookup.get().getExplanation() != null && !aiLookup.get().getExplanation().isBlank()
                            ? aiLookup.get().getExplanation().trim()
                            : String.format("Tradução contextualizada por IA para \"%s\".", cleaned))
                    .build();
        }

        // 2. Tradução em tempo real de qualquer palavra ou frase selecionada
        String liveTranslation = translateText(cleaned);
        if (liveTranslation != null && !liveTranslation.isBlank() && !liveTranslation.equalsIgnoreCase(cleaned)) {
            return VocabularyChunkDto.builder()
                    .expression(cleaned)
                    .translationPt(liveTranslation)
                    .contextSentence(context)
                    .explanation(String.format("Expressão extraída do texto. Tradução: \"%s\".", liveTranslation))
                    .build();
        }

        // 3. Procura correspondência de expressões idiomáticas contidas na seleção do usuário
        for (java.util.Map.Entry<String, String[]> e : dictionary.entrySet()) {
            if (lower.contains(e.getKey())) {
                return VocabularyChunkDto.builder()
                        .expression(cleaned)
                        .translationPt(e.getValue()[0])
                        .contextSentence(context)
                        .explanation(e.getValue()[1])
                        .build();
            }
        }

        // 4. Fallback se estiver offline ou sem retorno
        String fallbackTranslation = translateHeuristically(cleaned);
        return VocabularyChunkDto.builder()
                .expression(cleaned)
                .translationPt(fallbackTranslation)
                .contextSentence(context)
                .explanation(String.format("Termo extraído do texto de imersão: \"%s\".", cleaned))
                .build();
    }

    private String translateText(String text) {
        String res = translateWithGoogle(text);
        if (res != null && !res.isBlank() && !res.equalsIgnoreCase(text)) {
            return res;
        }
        res = translateWithMyMemory(text);
        if (res != null && !res.isBlank() && !res.equalsIgnoreCase(text)) {
            return res;
        }
        return null;
    }

    private String translateWithGoogle(String text) {
        try {
            String encoded = URLEncoder.encode(text, StandardCharsets.UTF_8);
            String url = "https://clients5.google.com/translate_a/t?client=dict-chrome-ex&sl=en&tl=pt&q=" + encoded;
            String rawJson = restClient.get()
                    .uri(url)
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .retrieve()
                    .body(String.class);

            if (rawJson != null && !rawJson.isBlank()) {
                JsonNode root = objectMapper.readTree(rawJson);
                if (root.isArray() && !root.isEmpty() && root.get(0).isTextual()) {
                    String res = root.get(0).asText().trim();
                    if (!res.isBlank()) {
                        return res;
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Google Chrome Translate indisponível para '{}': {}", text, e.getMessage());
        }
        return null;
    }

    private String translateWithMyMemory(String text) {
        try {
            String encoded = URLEncoder.encode(text, StandardCharsets.UTF_8);
            String url = "https://api.mymemory.translated.net/get?q=" + encoded + "&langpair=en|pt-BR";
            String rawJson = restClient.get()
                    .uri(url)
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .retrieve()
                    .body(String.class);

            if (rawJson != null && !rawJson.isBlank()) {
                JsonNode root = objectMapper.readTree(rawJson);
                boolean isSingleWord = text.trim().split("\\s+").length == 1;

                // Se for palavra única, procura nas correspondências por uma tradução concisa (1 ou 2 palavras)
                if (isSingleWord && root.has("matches") && root.get("matches").isArray()) {
                    for (JsonNode match : root.get("matches")) {
                        String trans = match.path("translation").asText().trim();
                        if (!trans.isBlank() && trans.split("\\s+").length <= 2) {
                            return trans.toLowerCase();
                        }
                    }
                }

                JsonNode responseData = root.path("responseData");
                if (responseData != null && responseData.has("translatedText")) {
                    String res = responseData.path("translatedText").asText().trim();
                    if (!res.isBlank()) {
                        return java.net.URLDecoder.decode(res, StandardCharsets.UTF_8).replace("%2C", ",");
                    }
                }
            }
        } catch (Exception e) {
            log.warn("MyMemory indisponível para '{}': {}", text, e.getMessage());
        }
        return null;
    }

    private String translateHeuristically(String term) {
        String lower = term.toLowerCase().trim();
        java.util.Map<String, String[]> dict = getStaticDictionary();
        if (dict.containsKey(lower)) {
            return dict.get(lower)[0];
        }

        // Tentar tradução composta palavra por palavra se for frase
        String[] words = lower.split("\\s+");
        if (words.length > 1) {
            StringBuilder sb = new StringBuilder();
            for (String w : words) {
                if (dict.containsKey(w)) {
                    if (!sb.isEmpty()) sb.append(" ");
                    sb.append(dict.get(w)[0].split("/")[0].trim());
                } else {
                    if (!sb.isEmpty()) sb.append(" ");
                    sb.append(w);
                }
            }
            if (!sb.isEmpty()) {
                return sb.toString();
            }
        }

        if (lower.endsWith("ly")) {
            return "de modo " + lower.replace("ly", "") + " / expressamente";
        } else if (lower.endsWith("ing")) {
            return "ação de " + lower.replace("ing", "") + " / em andamento";
        } else if (lower.endsWith("tion")) {
            return lower.replace("tion", "ção");
        } else if (lower.endsWith("ment")) {
            return lower.replace("ment", "mento");
        } else if (lower.endsWith("able") || lower.endsWith("ible")) {
            return "capaz de ser " + lower.replaceAll("able|ible", "ado");
        }
        return "expressão: " + term + " (tradução contextual)";
    }

    private java.util.Map<String, String[]> getStaticDictionary() {
        java.util.Map<String, String[]> dict = new java.util.HashMap<>();
        dict.put("reveals a fascinating blend", new String[]{"revela uma combinação fascinante", "Expressão indicando a descoberta de elementos harmoniosos reunidos."});
        dict.put("fascinating blend", new String[]{"combinação fascinante / mistura envolvente", "Junção rica de diferentes elementos ou conceitos."});
        dict.put("reveals", new String[]{"revela / expõe / demonstra", "Verbo que indica tornar visível ou compreensível."});
        dict.put("fascinating", new String[]{"fascinante / encantador", "Que atrai e prende fortemente a atenção."});
        dict.put("blend", new String[]{"mistura / fusão / combinação harmoniosa", "Integração equilibrada de elementos."});
        dict.put("delving into", new String[]{"aprofundar-se / mergulhar em", "Phrasal verb que indica exploração profunda de um tema."});
        dict.put("delve into", new String[]{"aprofundar-se / mergulhar em", "Investigar minuciosamente ou pesquisar a fundo."});
        dict.put("compelling contexts", new String[]{"contextos cativantes / irresistíveis", "Colocação que descreve narrativas que prendem a atenção."});
        dict.put("compelling", new String[]{"convincente / cativante / irresistível", "Adjetivo para algo que atrai fortemente ou persuade com força."});
        dict.put("instinctively use", new String[]{"usam instintivamente / naturalmente", "Expressão indicando uso fluente e sem esforço consciente."});
        dict.put("instinctively", new String[]{"instintivamente / de forma espontânea", "Advérbio que expressa reação natural ou intuitiva."});
        dict.put("pedagogical viewpoint", new String[]{"ponto de vista pedagógico", "Perspectiva voltada ao processo de ensino e aquisição linguística."});
        dict.put("rules", new String[]{"regras / normas", "Normas, regulamentos ou diretrizes estabelecidas."});
        dict.put("rule", new String[]{"regra / norma", "Princípio regulador, norma ou determinação."});
        dict.put("absorb authentic phrasing", new String[]{"absorver frases autênticas", "Aprender expressões reais utilizadas no dia a dia por nativos."});
        dict.put("isolated grammar rules", new String[]{"regras gramaticais isoladas", "Regras aprendidas fora de um contexto comunicativo real."});
        dict.put("transition words", new String[]{"palavras de transição / conectivos", "Termos usados para encadear ideias com coerência."});
        dict.put("descriptive adjectives", new String[]{"adjetivos descritivos", "Palavras que enriquecem a caracterização de objetos e pessoas."});
        dict.put("specialized terms", new String[]{"termos especializados / vocabulário técnico", "Palavras específicas de uma determinada área do conhecimento."});
        dict.put("unprecedented fidelity", new String[]{"fidelidade sem precedentes / realismo inédito", "Expressão que denota nível de detalhes e gráficos nunca antes visto."});
        dict.put("unprecedented", new String[]{"sem precedentes / inédito", "Algo que nunca aconteceu antes com tal magnitude."});
        dict.put("fidelity", new String[]{"fidelidade / exatidão / realismo", "Grau de precisão ou realismo de reprodução."});
        dict.put("partner in crime", new String[]{"parceiro no crime / cúmplice / amigo inseparável", "Expressão idiomática para amigos inseparáveis em qualquer aventura."});
        dict.put("little room for error", new String[]{"pouca margem para erro / tolerância zero a falhas", "Indica que qualquer deslize gerará consequências perceptíveis."});
        dict.put("room for error", new String[]{"margem para erro", "Espaço de tolerância a imprevistos ou falhas."});
        dict.put("sprawling", new String[]{"extenso / espalhado / vasto", "Que se estende por grandes áreas de modo amplo."});
        dict.put("protagonist", new String[]{"protagonista / personagem central", "Figura principal de uma narrativa ou jogo."});
        dict.put("benchmark", new String[]{"ponto de referência / padrão de excelência", "Critério utilizado para medir desempenho ou qualidade."});
        dict.put("ecosystem", new String[]{"ecossistema / ambiente interconectado", "Conjunto de elementos dinâmicos que convivem organicamente."});
        dict.put("living ecosystem", new String[]{"ecossistema vivo e dinâmico", "Mundo em que todos os elementos reagem e operam autonomamente."});
        dict.put("high-speed", new String[]{"alta velocidade / ritmo acelerado", "Que ocorre ou opera em velocidade extrema."});
        dict.put("downforce", new String[]{"pressão aerodinâmica descendente", "Força vertical criada pela aerodinâmica que 'cola' o carro no chão."});
        dict.put("pit crew", new String[]{"equipe de box", "Grupo de mecânicos que executa serviços ultrarrápidos no carro."});
        dict.put("undercut", new String[]{"estratégia de parada antecipada no box", "Estratégia no automobilismo de parar antes para ganhar posição com pneus novos."});
        dict.put("razor edge", new String[]{"fio da navalha / limite estreito", "Situação de extremo risco ou precisão cirúrgica."});
        dict.put("telemetry", new String[]{"telemetria / coleta de dados em tempo real", "Transmissão automática de medições e estatísticas de sistemas."});
        dict.put("reusable rocketry", new String[]{"foguetes reutilizáveis", "Tecnologia aeroespacial onde estágios retornam intactos à Terra."});
        dict.put("orbital velocity", new String[]{"velocidade orbital", "Velocidade necessária para um corpo se manter em órbita contínua."});
        dict.put("payload capacity", new String[]{"capacidade de carga útil", "Peso máximo de carga ou satélites que uma nave pode transportar."});
        dict.put("unfathomable", new String[]{"incompreensível / incomensurável", "Tão vasto ou complexo que não pode ser facilmente medido ou entendido."});
        dict.put("neural networks", new String[]{"redes neurais artificiais", "Modelos computacionais inspirados no funcionamento de neurônios biológicos."});
        dict.put("hallucination", new String[]{"alucinação / resposta fictícia de IA", "Fenômeno em que um modelo de linguagem gera fatos inverídicos com confiança."});
        dict.put("probabilistic", new String[]{"probabilístico / baseado em probabilidades", "Que toma decisões ou gera dados com base na probabilidade matemática."});
        dict.put("breakthrough", new String[]{"avanço decisivo / grande descoberta", "Progresso científico ou tecnológico notável."});
        dict.put("cutting edge", new String[]{"tecnologia de ponta / na vanguarda", "No nível mais avançado de desenvolvimento disponível."});
        dict.put("figure out", new String[]{"descobrir / desvendar / solucionar", "Compreender algo após reflexão ou investigação."});
        dict.put("point out", new String[]{"apontar / destacar / salientar", "Chamar a atenção para um detalhe ou fato importante."});
        dict.put("look forward to", new String[]{"aguardar ansiosamente por", "Esperar com entusiasmo por algo futuro."});
        dict.put("come across", new String[]{"deparar-se com / encontrar por acaso", "Topar com algo ou alguém inesperadamente."});
        dict.put("bring up", new String[]{"mencionar / trazer à tona", "Introduzir um assunto em uma conversa ou texto."});
        dict.put("carry out", new String[]{"executar / realizar / pôr em prática", "Concluir ou realizar uma tarefa ou experimento."});
        dict.put("set up", new String[]{"configurar / preparar / estabelecer", "Organizar a estrutura de algo para funcionamento."});
        dict.put("turn out", new String[]{"revelar-se / resultar em", "Acontecer de certa maneira ou ter determinado desfecho."});
        return dict;
    }
}


