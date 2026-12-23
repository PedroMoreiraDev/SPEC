package com.englishplatform.intelligence.adventure;

import com.englishplatform.intelligence.domain.*;
import com.englishplatform.intelligence.dto.RecordEvidenceRequest;
import com.englishplatform.intelligence.dto.adventure.*;
import com.englishplatform.intelligence.repository.AdventureStoryRepository;
import com.englishplatform.intelligence.repository.AdventureVocabularyEncounterRepository;
import com.englishplatform.intelligence.repository.CurriculumCompetenceRepository;
import com.englishplatform.intelligence.repository.StudentAdventureSessionRepository;
import com.englishplatform.intelligence.service.SkillsMasteryService;
import com.englishplatform.srs.domain.SrsCard;
import com.englishplatform.srs.dto.CreateCardRequest;
import com.englishplatform.srs.dto.SrsCardDto;
import com.englishplatform.srs.repository.SrsCardRepository;
import com.englishplatform.srs.service.SrsService;
import com.englishplatform.student.domain.CefrLevel;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdventureNarrativeEngine {

    private final StudentAdventureSessionRepository sessionRepository;
    private final AdventureStoryRepository storyRepository;
    private final AdventureVocabularyEncounterRepository vocabRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final CurriculumCompetenceRepository competenceRepository;
    private final SkillsMasteryService skillsMasteryService;
    private final AdventureDialogueEvaluator dialogueEvaluator;
    private final SrsService srsService;
    private final SrsCardRepository srsCardRepository;

    private final Map<String, Map<String, AdventureNodeDefinition>> nodeGraphCatalog = initNodeGraphCatalog();

    @Transactional
    public StudentAdventureSession getOrCreateActiveSession(UUID studentProfileId, String storyId) {
        StudentProfile profile = studentProfileRepository.findById(studentProfileId)
                .orElseThrow(() -> new IllegalArgumentException("Perfil do estudante não encontrado: " + studentProfileId));

        AdventureStory story = storyRepository.findById(storyId)
                .orElseThrow(() -> new IllegalArgumentException("História não encontrada: " + storyId));

        return sessionRepository.findByStudentProfileIdAndStoryIdAndStatus(studentProfileId, storyId, AdventureSessionStatus.IN_PROGRESS)
                .orElseGet(() -> {
                    long previousAttempts = sessionRepository.countByStudentProfileIdAndStoryId(studentProfileId, storyId);
                    int nextAttempt = (int) previousAttempts + 1;

                    return sessionRepository.save(StudentAdventureSession.builder()
                            .studentProfile(profile)
                            .story(story)
                            .attemptNumber(nextAttempt)
                            .currentNodeId(story.getInitialNodeId())
                            .status(AdventureSessionStatus.IN_PROGRESS)
                            .totalDecisions(0)
                            .cluesCollected(new ArrayList<>())
                            .charactersMet(new ArrayList<>())
                            .journalEntries(new ArrayList<>())
                            .decisionHistory(new ArrayList<>())
                            .freeInputDialogueLog(new ArrayList<>())
                            .vocabularyDiscovered(new ArrayList<>())
                            .build());
                });
    }

    @Transactional
    public AdventureDialogueTurnResult processFreeInput(
            UUID studentProfileId,
            String storyId,
            FreeInputInteractionRequest request
    ) {
        StudentAdventureSession session = getOrCreateActiveSession(studentProfileId, storyId);
        String currentNodeId = session.getCurrentNodeId();

        AdventureNodeDefinition currentNodeDef = getNodeDefinition(storyId, currentNodeId);

        // 1. Avaliação nas 5 Dimensões Independentes
        AdventureDialogueEvaluator.EvaluationOutput eval = dialogueEvaluator.evaluateInteraction(
                currentNodeDef,
                request.studentInputText(),
                List.of()
        );

        // 2. Validação Exclusiva do Backend sobre Transições Narrativas
        String nextNodeId = currentNodeId;
        List<Map<String, Object>> newClues = new ArrayList<>();
        List<String> newVocabulary = new ArrayList<>();
        boolean stateTransitionAuthorized = false;

        AdventureIntentDefinition matchedIntent = currentNodeDef.validIntents().stream()
                .filter(i -> i.intentKey().equalsIgnoreCase(eval.intentKey()))
                .findFirst()
                .orElse(null);

        if (matchedIntent != null) {
            // O backend exige pontuação pragmática mínima para liberar a pista e avançar
            if (eval.pragmaticAppropriatenessScore() >= matchedIntent.minPragmaticScoreRequired()) {
                stateTransitionAuthorized = true;
                nextNodeId = matchedIntent.targetNodeId();

                if (matchedIntent.unlockedClues() != null) {
                    newClues.addAll(matchedIntent.unlockedClues());
                }
                if (matchedIntent.targetVocabulary() != null) {
                    newVocabulary.addAll(matchedIntent.targetVocabulary());
                }
            } else {
                log.info("Transição bloqueada por adequação pragmática insuficiente: {} < {}",
                        eval.pragmaticAppropriatenessScore(), matchedIntent.minPragmaticScoreRequired());
            }
        }

        // 3. Atualização Transacional da Sessão e Case Notebook
        session.setTotalDecisions(session.getTotalDecisions() + 1);

        // Log de fala livre
        session.getFreeInputDialogueLog().add(Map.of(
                "timestamp", Instant.now().toString(),
                "nodeId", currentNodeId,
                "studentText", request.studentInputText(),
                "intent", eval.intentKey(),
                "comprehensionScore", eval.comprehensionScore(),
                "accuracyScore", eval.linguisticAccuracyScore(),
                "pragmaticScore", eval.pragmaticAppropriatenessScore(),
                "characterResponse", eval.characterSpokenResponse()
        ));

        // Incorporação de novas pistas sem duplicidade
        if (!newClues.isEmpty()) {
            for (Map<String, Object> clue : newClues) {
                boolean alreadyCollected = session.getCluesCollected().stream()
                        .anyMatch(c -> Objects.equals(c.get("id"), clue.get("id")));
                if (!alreadyCollected) {
                    session.getCluesCollected().add(clue);
                }
            }
        }

        // Incorporação de novo vocabulário
        for (String vocab : newVocabulary) {
            boolean alreadyDiscovered = session.getVocabularyDiscovered().stream()
                    .anyMatch(v -> Objects.equals(v.get("word"), vocab));
            if (!alreadyDiscovered) {
                session.getVocabularyDiscovered().add(Map.of(
                        "word", vocab,
                        "discoveredAt", Instant.now().toString(),
                        "contextNode", currentNodeId
                ));
                try {
                    vocabRepository.save(AdventureVocabularyEncounter.builder()
                            .session(session)
                            .studentProfile(session.getStudentProfile())
                            .wordOrChunk(vocab)
                            .cefrLevel(CefrLevel.B1)
                            .contextSentence(eval.characterSpokenResponse())
                            .isMastered(false)
                            .sentToSrs(false)
                            .build());
                } catch (Exception ex) {
                    log.warn("Erro ao registrar vocabulário da aventura: {}", ex.getMessage());
                }
            }
        }

        if (stateTransitionAuthorized && !nextNodeId.equals(currentNodeId)) {
            session.setCurrentNodeId(nextNodeId);
            session.getDecisionHistory().add(Map.of(
                    "fromNode", currentNodeId,
                    "toNode", nextNodeId,
                    "intent", eval.intentKey(),
                    "timestamp", Instant.now().toString()
            ));
        }

        // 4. Integração Seletiva com o Learning Intelligence Engine (LIE)
        boolean lieRecorded = false;
        if (!"OFF_TOPIC".equals(eval.intentKey()) 
                && !"MALICIOUS_INJECTION".equals(eval.intentKey()) 
                && !"EMPTY_INPUT".equals(eval.intentKey())) {
            try {
                ensureAdventureCompetenceExists();
                double compositeScore = (eval.comprehensionScore() * 0.4) + (eval.pragmaticAppropriatenessScore() * 0.6);
                skillsMasteryService.recordEvidence(RecordEvidenceRequest.builder()
                        .studentProfileId(studentProfileId)
                        .competenceId("speaking.pragmatics")
                        .interactionChannel("VOICE".equalsIgnoreCase(request.inputChannel()) ? InteractionChannel.AUDIO_INPUT : InteractionChannel.TEXT_INPUT)
                        .activityType(ActivityType.ORAL_CONVERSATION)
                        .score((float) compositeScore)
                        .contextSource("ENGLISH_ADVENTURE")
                        .sourceReferenceId(storyId + ":" + currentNodeId + ":" + eval.intentKey())
                        .build());
                lieRecorded = true;
            } catch (Exception ex) {
                log.warn("Falha ao registrar evidência no LIE: {}", ex.getMessage());
            }
        }

        AdventureNodeDefinition nextNodeDef = getNodeDefinition(storyId, session.getCurrentNodeId());
        if (nextNodeDef.isTerminal()) {
            session.setStatus("VICTORY_DEAL".equalsIgnoreCase(nextNodeDef.resolutionType()) 
                    ? AdventureSessionStatus.COMPLETED 
                    : AdventureSessionStatus.FAILED);
            session.setCompletedAt(Instant.now());
        }

        sessionRepository.save(session);

        // 5. Montagem do Resultado do Turno
        AdventureNodeDto currentNodeDto = new AdventureNodeDto(
                nextNodeDef.nodeId(),
                nextNodeDef.sceneTitle(),
                nextNodeDef.locationName(),
                nextNodeDef.characterName(),
                nextNodeDef.initialDialogue(),
                nextNodeDef.initialDialogue(),
                List.of(),
                nextNodeDef.isTerminal(),
                nextNodeDef.resolutionType(),
                nextNodeDef.sceneImageUrl(),
                nextNodeDef.characterAvatarUrl()
        );

        return AdventureDialogueTurnResult.builder()
                .sessionId(session.getId())
                .attemptNumber(session.getAttemptNumber())
                .characterName(currentNodeDef.characterName())
                .characterResponse(eval.characterSpokenResponse())
                .recastedSentence(eval.recastedSentence())
                .needsClarification(eval.needsClarification())
                .pedagogicalNote(eval.pedagogicalExplanation())
                .suggestedExpressions(eval.suggestedExpressions())
                .communicativeIntent(eval.intentKey())
                .comprehensionScore(eval.comprehensionScore())
                .linguisticAccuracyScore(eval.linguisticAccuracyScore())
                .pragmaticAppropriatenessScore(eval.pragmaticAppropriatenessScore())
                .clarityScore(eval.clarityScore())
                .currentNode(currentNodeDto)
                .unlockedClues(newClues)
                .discoveredVocabulary(newVocabulary)
                .isTerminal(nextNodeDef.isTerminal())
                .resolutionType(nextNodeDef.resolutionType())
                .lieEvidenceRecorded(lieRecorded)
                .build();
    }

    public AdventureNodeDefinition getNodeDefinition(String storyId, String nodeId) {
        Map<String, AdventureNodeDefinition> storyNodes = nodeGraphCatalog.get(storyId);
        if (storyNodes == null) {
            storyNodes = nodeGraphCatalog.values().iterator().next();
        }
        AdventureNodeDefinition node = storyNodes.get(nodeId);
        if (node == null) {
            node = storyNodes.values().iterator().next();
        }
        return node;
    }

    @Transactional
    public boolean sendVocabularyToSrs(UUID studentProfileId, String wordOrChunk) {
        if (studentProfileId == null || wordOrChunk == null || wordOrChunk.isBlank()) {
            return false;
        }

        String trimmed = wordOrChunk.trim();

        // 1. Cria ou reutiliza no FSRS evitando duplicatas no deck
        SrsCard card;
        if (!srsCardRepository.existsByStudentProfileIdAndExpressionIgnoreCase(studentProfileId, trimmed)) {
            SrsCardDto dto = srsService.createCard(studentProfileId, CreateCardRequest.builder()
                    .expression(trimmed)
                    .translationPt("Vocabulário autêntico da aventura")
                    .contextSentence("Encontrado durante a investigação narrativa no English Adventures.")
                    .notes("Origem: English Adventures (Case Notebook)")
                    .build());
            card = srsCardRepository.findById(dto.getId()).orElse(null);
        } else {
            card = srsCardRepository.findByStudentProfileId(studentProfileId).stream()
                    .filter(c -> c.getExpression().equalsIgnoreCase(trimmed))
                    .findFirst()
                    .orElse(null);
        }

        // 2. Atualiza registro em AdventureVocabularyEncounter
        Optional<AdventureVocabularyEncounter> encounterOpt = vocabRepository.findByStudentProfileIdAndWordOrChunk(studentProfileId, trimmed);
        if (encounterOpt.isPresent()) {
            AdventureVocabularyEncounter encounter = encounterOpt.get();
            encounter.setSentToSrs(true);
            if (card != null) {
                encounter.setSrsCard(card);
            }
            vocabRepository.save(encounter);
        }

        // 3. Atualiza estado em sessões ativas do estudante
        List<StudentAdventureSession> activeSessions = sessionRepository.findByStudentProfileId(studentProfileId);
        for (StudentAdventureSession s : activeSessions) {
            if (s.getStatus() == AdventureSessionStatus.IN_PROGRESS && s.getVocabularyDiscovered() != null) {
                for (Map<String, Object> vMap : s.getVocabularyDiscovered()) {
                    if (trimmed.equalsIgnoreCase(String.valueOf(vMap.get("word")))) {
                        vMap.put("sentToSrs", true);
                    }
                }
                sessionRepository.save(s);
            }
        }

        return true;
    }

    private void ensureAdventureCompetenceExists() {
        if (!competenceRepository.existsById("speaking.pragmatics")) {
            competenceRepository.save(CurriculumCompetence.builder()
                    .id("speaking.pragmatics")
                    .skillCategory(SkillCategory.SPEAKING)
                    .targetCefr(CefrLevel.B1)
                    .title("Pragmatics & Conversational Decision-Making")
                    .description("Capacity to adapt communicative register, diplomatic tone and discourse strategies in interactive narrative scenarios.")
                    .build());
        }
    }

    private static Map<String, Map<String, AdventureNodeDefinition>> initNodeGraphCatalog() {
        Map<String, Map<String, AdventureNodeDefinition>> map = new LinkedHashMap<>();

        // Catálogo Piloto Canônico: The Missing Witness
        Map<String, AdventureNodeDefinition> witnessNodes = new LinkedHashMap<>();

        witnessNodes.put("soho-interview", AdventureNodeDefinition.builder()
                .nodeId("soho-interview")
                .storyId("adv-missing-witness")
                .sceneTitle("Scene 1: The First Interview")
                .locationName("Bloomsbury / Soho Apartment Corridor")
                .characterName("Sarah Lin")
                .characterPersona("Nervous neighbor, observant, cautious with strangers, speaks with hesitation.")
                .sceneImageUrl("/images/adventures/scenes/adv-missing-witness/soho-interview.jpg")
                .characterAvatarUrl("/images/adventures/characters/sarah-lin.jpg")
                .knownFacts(List.of(
                        "Saw Julian leaving the building around midnight.",
                        "Julian received a phone call before leaving.",
                        "Julian seemed very nervous and was holding a charcoal briefcase."
                ))
                .initialDialogue("I saw him leaving the building around midnight. He seemed very nervous.")
                .validIntents(List.of(
                        AdventureIntentDefinition.builder()
                                .intentKey("INQUIRE_NERVOUSNESS")
                                .description("Perguntar o motivo do nervosismo de Julian.")
                                .keywords(List.of("why", "nervous", "reason", "fear", "worried", "scared", "phone", "call"))
                                .targetNodeId("soho-clue-discovery")
                                .minPragmaticScoreRequired(0.60)
                                .narrativeConsequence("He said someone called him warning that auditors were inspecting the Swiss server logs. He whispered something about Vault 14.")
                                .recastingTemplate("Why was he nervous")
                                .unlockedClues(List.of(Map.of(
                                        "id", "clue-phone-warning",
                                        "title", "Phone Warning & Vault 14",
                                        "description", "Sarah heard Julian talking about Swiss audit logs and Vault 14 before fleeing."
                                )))
                                .targetVocabulary(List.of("audit logs", "vault", "warning"))
                                .build(),
                        AdventureIntentDefinition.builder()
                                .intentKey("INQUIRE_DEPARTURE_DETAILS")
                                .description("Perguntar sobre o horário, transporte ou roupas.")
                                .keywords(List.of("time", "midnight", "wearing", "taxi", "car", "clothes", "direction", "where"))
                                .targetNodeId("soho-clue-discovery")
                                .minPragmaticScoreRequired(0.60)
                                .narrativeConsequence("He was wearing a dark raincoat and walked quickly towards St. Giles Circus, not taking a taxi.")
                                .recastingTemplate("Which direction did he take")
                                .unlockedClues(List.of(Map.of(
                                        "id", "clue-walking-direction",
                                        "title", "Departure Direction",
                                        "description", "Julian walked toward St. Giles Circus on foot without hailing a cab."
                                )))
                                .targetVocabulary(List.of("on foot", "raincoat", "direction"))
                                .build(),
                        AdventureIntentDefinition.builder()
                                .intentKey("OFFER_PROTECTION_AND_INQUIRE_CONTACT")
                                .description("Oferecer garantia de discrição e perguntar por contatos ou associados.")
                                .keywords(List.of("protect", "safe", "help", "contact", "friend", "associate", "trust", "guarantee"))
                                .targetNodeId("docklands-informant")
                                .minPragmaticScoreRequired(0.70)
                                .narrativeConsequence("Sarah sighs with relief: 'Julian kept repeating one name... Arthur Finch at The Rusty Anchor Pub in Canary Wharf. He said Finch had the ledger!'")
                                .recastingTemplate("You can trust me to protect him")
                                .unlockedClues(List.of(Map.of(
                                        "id", "clue-finch-contact",
                                        "title", "Arthur Finch at Canary Wharf",
                                        "description", "Julian confided in a former auditor named Arthur Finch, often seen at The Rusty Anchor Pub."
                                )))
                                .targetVocabulary(List.of("confidential", "informant", "whistleblower"))
                                .build(),
                        AdventureIntentDefinition.builder()
                                .intentKey("PRESSURE_CHARACTER")
                                .description("Pressionar agressivamente Sarah por respostas.")
                                .keywords(List.of("tell me", "now", "lying", "hide", "truth", "police", "shout", "shut up"))
                                .targetNodeId("soho-interview") // Mantém no mesmo nó para dar chance de recuperação
                                .minPragmaticScoreRequired(0.90) // Intenção com bloqueio por pragmática hostil
                                .narrativeConsequence("Please stop shouting at me! I am trying to help, but if you treat me like a suspect I won't say another word.")
                                .recastingTemplate(null)
                                .build()
                ))
                .isTerminal(false)
                .build());

        witnessNodes.put("soho-clue-discovery", AdventureNodeDefinition.builder()
                .nodeId("soho-clue-discovery")
                .storyId("adv-missing-witness")
                .sceneTitle("Scene 2: Following the Clues")
                .locationName("Julian's ransacked apartment")
                .characterName("Officer Davies")
                .characterPersona("Metropolitan Police detective, strict, bureaucrat, values procedure.")
                .sceneImageUrl("/images/adventures/covers/adv-missing-witness.jpg")
                .characterAvatarUrl("/images/adventures/characters/officer-davies.jpg")
                .knownFacts(List.of("Apartment door was left unlocked", "A shredded train ticket was found on the rug", "A pub matchbook on the desk"))
                .initialDialogue("Detective, we secured the perimeter. We found a torn ticket stub and a pub matchbook near the desk.")
                .validIntents(List.of(
                        AdventureIntentDefinition.builder()
                                .intentKey("INSPECT_TICKET")
                                .description("Examinar o bilhete de trem e os horários.")
                                .keywords(List.of("ticket", "stub", "train", "platform", "destination", "read", "examine", "hours"))
                                .targetNodeId("kings-cross-interception")
                                .minPragmaticScoreRequired(0.60)
                                .narrativeConsequence("The stub confirms a Nightjet sleeper train departure from King's Cross to Vienna departing at 01:15!")
                                .recastingTemplate("Could I inspect the ticket stub")
                                .unlockedClues(List.of(Map.of(
                                        "id", "clue-train-stub",
                                        "title", "King's Cross Train Stub",
                                        "description", "Julian booked berth 24 on the 01:15 train to Central Europe."
                                )))
                                .targetVocabulary(List.of("ticket stub", "departure time", "sleeper train"))
                                .build(),
                        AdventureIntentDefinition.builder()
                                .intentKey("INVESTIGATE_MATCHBOOK")
                                .description("Investigar a caixa de fósforos do pub The Rusty Anchor.")
                                .keywords(List.of("matchbook", "pub", "anchor", "rusty", "bar", "canary", "wharf", "match"))
                                .targetNodeId("docklands-informant")
                                .minPragmaticScoreRequired(0.60)
                                .narrativeConsequence("The matchbook has handwriting inside: 'Finch - Midnight booth'. That points directly to Canary Wharf!")
                                .recastingTemplate("Let's look at the pub matchbook")
                                .unlockedClues(List.of(Map.of(
                                        "id", "clue-matchbook-note",
                                        "title", "Rusty Anchor Matchbook Note",
                                        "description", "Handwritten note inside indicates a midnight meeting with Finch in Canary Wharf."
                                )))
                                .targetVocabulary(List.of("matchbook", "handwriting", "waterfront"))
                                .build()
                ))
                .isTerminal(false)
                .build());

        witnessNodes.put("docklands-informant", AdventureNodeDefinition.builder()
                .nodeId("docklands-informant")
                .storyId("adv-missing-witness")
                .sceneTitle("Scene 3: The Waterfront Informant")
                .locationName("The Rusty Anchor Pub, Canary Wharf")
                .characterName("Arthur Finch")
                .characterPersona("Cynical veteran accountant, defensive, chain-smoker, demands proof of discretion.")
                .sceneImageUrl("/images/adventures/covers/adv-missing-witness.jpg")
                .knownFacts(List.of("Julian copied financial evidence onto a secure flash drive", "Julian is heading to King's Cross to escape"))
                .initialDialogue("London is cold tonight, detective, and curious people catch pneumonia. What makes you think I know anything about Julian?")
                .validIntents(List.of(
                        AdventureIntentDefinition.builder()
                                .intentKey("PRESENT_PROOF_OF_CONFIDENTIALITY")
                                .description("Apresentar credenciais com tom polido e oferecer proteção judicial.")
                                .keywords(List.of("detective", "help", "protect", "court", "evidence", "vance", "safe", "investigation", "justice"))
                                .targetNodeId("kings-cross-interception")
                                .minPragmaticScoreRequired(0.70)
                                .narrativeConsequence("Finch lowers his voice: 'Julian has the encrypted drive with every Swiss offshore account. He is at King's Cross Station right now waiting for the Vienna Nightjet. Hurry before the board sends their fixers!'")
                                .recastingTemplate("I am here to ensure your safety and Julian's")
                                .unlockedClues(List.of(Map.of(
                                        "id", "clue-encrypted-ledger",
                                        "title", "Encrypted Swiss Offshore Ledger",
                                        "description", "Julian holds a hardware-encrypted drive with undeniable evidence of executive money laundering."
                                )))
                                .targetVocabulary(List.of("offshore account", "money laundering", "hardware encryption"))
                                .build(),
                        AdventureIntentDefinition.builder()
                                .intentKey("THREATEN_INFORMANT")
                                .description("Ameaçar prender Finch por cumplicidade.")
                                .keywords(List.of("arrest", "jail", "prison", "cuffs", "charge", "suspect"))
                                .targetNodeId("docklands-informant")
                                .minPragmaticScoreRequired(0.95)
                                .narrativeConsequence("Finch sneers: 'Go ahead and try, detective. Without a warrant, you have nothing on me. Either speak like a professional or get lost.'")
                                .recastingTemplate(null)
                                .build()
                ))
                .isTerminal(false)
                .build());

        witnessNodes.put("kings-cross-interception", AdventureNodeDefinition.builder()
                .nodeId("kings-cross-interception")
                .storyId("adv-missing-witness")
                .sceneTitle("Scene 4: The Platform Confrontation")
                .locationName("King's Cross Platform 3, London")
                .characterName("Julian Vance")
                .characterPersona("Exhausted whistleblower, terrified, holding a locked briefcase, looking for a way out.")
                .sceneImageUrl("/images/adventures/covers/adv-alpine-connection.jpg")
                .knownFacts(List.of("Possesses the master drive", "Afraid of assassination before trial"))
                .initialDialogue("Are you the investigator? I have the encrypted drive, but people are watching. If I stay in London, I won't make it to morning.")
                .validIntents(List.of(
                        AdventureIntentDefinition.builder()
                                .intentKey("OFFER_WITNESS_PROTECTION")
                                .description("Oferecer custódia e proteção federal imediata em troca do depoimento.")
                                .keywords(List.of("protection", "safe", "custody", "scotland", "yard", "testify", "police", "guarantee", "trial"))
                                .targetNodeId("scotland-yard-triumph")
                                .minPragmaticScoreRequired(0.65)
                                .narrativeConsequence("Julian exhales in deep relief and hands over the titanium drive: 'Take it. I'll testify under full protective custody.'")
                                .recastingTemplate("We have secured full witness protection for you")
                                .unlockedClues(List.of(Map.of(
                                        "id", "clue-titanium-drive",
                                        "title", "Titanium Master Evidence Drive",
                                        "description", "Decrypted files contain wire transfers, signed shell company agreements and board resolutions."
                                )))
                                .targetVocabulary(List.of("protective custody", "testimony", "indictment"))
                                .build(),
                        AdventureIntentDefinition.builder()
                                .intentKey("ADVISE_FLIGHT_ABROAD")
                                .description("Aconselhar Julian a embarcar e fugir para o exílio em Viena.")
                                .keywords(List.of("board", "train", "leave", "vienna", "escape", "run", "flee", "ticket"))
                                .targetNodeId("vienna-exile-escape")
                                .minPragmaticScoreRequired(0.60)
                                .narrativeConsequence("Julian steps onto carriage 7: 'Perhaps you're right. Stay safe, detective.' The doors hiss shut and the train rolls into the night.")
                                .recastingTemplate("You should board the train and stay safe abroad")
                                .unlockedClues(List.of(Map.of(
                                        "id", "clue-vienna-flight",
                                        "title", "Julian's Safe Exile",
                                        "description", "Julian left the country unharmed, sending digital copies from abroad."
                                )))
                                .targetVocabulary(List.of("exile", "neutral territory", "extradition"))
                                .build()
                ))
                .isTerminal(false)
                .build());

        // Alias legado para compatibilidade com testes anteriores
        witnessNodes.put("kings-cross-resolution", witnessNodes.get("kings-cross-interception"));

        witnessNodes.put("scotland-yard-triumph", AdventureNodeDefinition.builder()
                .nodeId("scotland-yard-triumph")
                .storyId("adv-missing-witness")
                .sceneTitle("Resolution: Justice Served")
                .locationName("Metropolitan Police Headquarters, New Scotland Yard")
                .characterName("Chief Inspector Sterling")
                .characterPersona("Senior commander, pragmatic, appreciative of rigorous evidence.")
                .sceneImageUrl("/images/adventures/covers/adv-missing-witness.jpg")
                .knownFacts(List.of("Julian is safe", "Corporate ringleaders are under arrest"))
                .initialDialogue("Brilliant detective work. The master drive holds indisputable evidence. Julian Vance is secure under witness protection and arrest warrants have just been served across the City.")
                .validIntents(List.of())
                .isTerminal(true)
                .resolutionType("VICTORY_DEAL")
                .build());

        witnessNodes.put("vienna-exile-escape", AdventureNodeDefinition.builder()
                .nodeId("vienna-exile-escape")
                .storyId("adv-missing-witness")
                .sceneTitle("Resolution: The Shadow Departure")
                .locationName("King's Cross Platform 3 Departure Gates")
                .characterName("Officer Davies")
                .characterPersona("Metropolitan Police detective, observing the empty tracks.")
                .sceneImageUrl("/images/adventures/covers/adv-vienna-express.jpg")
                .characterAvatarUrl("/images/adventures/characters/officer-davies.jpg")
                .knownFacts(List.of("Julian slipped away safely abroad"))
                .initialDialogue("The train has cleared the station limits. Julian is out of reach of the syndicate. A quiet outcome, but the whistleblower lives to fight another day.")
                .validIntents(List.of())
                .isTerminal(true)
                .resolutionType("EXILE_COMPROMISE")
                .build());

        map.put("adv-missing-witness", witnessNodes);

        // ====================================================================
        // HISTÓRIA 02: Stranded on the North Sea Coast (Survival - CEFR A2)
        // ====================================================================
        Map<String, AdventureNodeDefinition> seaSurvivalNodes = new LinkedHashMap<>();

        seaSurvivalNodes.put("cold-shore-arrival", AdventureNodeDefinition.builder()
                .nodeId("cold-shore-arrival")
                .storyId("adv-north-sea-survival")
                .sceneTitle("Scene 1: The Wreckage Shore")
                .locationName("Black Rock Cove, Scottish Coast")
                .characterName("Captain Murdoch")
                .characterPersona("Weathered Scottish fisherman, injured shoulder, practical survivalist.")
                .sceneImageUrl("/images/adventures/scenes/adv-north-sea-survival/cold-shore-arrival.jpg")
                .characterAvatarUrl(null)
                .knownFacts(List.of("Boat engine stalled in the gale", "Hypothermia risk within two hours", "Old lighthouse visible on the bluff"))
                .initialDialogue("Our engine is completely flooded! The gale is getting worse and night is falling. We need to find shelter before hypothermia sets in!")
                .validIntents(List.of(
                        AdventureIntentDefinition.builder()
                                .intentKey("HEAD_TO_LIGHTHOUSE")
                                .description("Sugerir subir o penhasco em direção ao farol para abrigo.")
                                .keywords(List.of("lighthouse", "shelter", "climb", "bluff", "rock", "go", "walk", "cabin"))
                                .targetNodeId("abandoned-lighthouse")
                                .minPragmaticScoreRequired(0.50)
                                .narrativeConsequence("Murdoch nods through chattering teeth: 'Aye, the old lighthouse has thick granite walls. Follow the path up the rocks!'")
                                .recastingTemplate("Let us climb up to the lighthouse")
                                .unlockedClues(List.of(Map.of(
                                        "id", "clue-lighthouse-shelter",
                                        "title", "Granite Lighthouse Shelter",
                                        "description", "A Victorian lighthouse situated 200 feet above the crashing waves."
                                )))
                                .targetVocabulary(List.of("shelter", "hypothermia", "path", "rocks"))
                                .build(),
                        AdventureIntentDefinition.builder()
                                .intentKey("SALVAGE_BOAT_SUPPLIES")
                                .description("Verificar a caixa de emergência do barco antes de sair.")
                                .keywords(List.of("boat", "box", "supplies", "flares", "first aid", "kit", "check", "salvage"))
                                .targetNodeId("abandoned-lighthouse")
                                .minPragmaticScoreRequired(0.50)
                                .narrativeConsequence("You grab two watertight marine flares and a dry woolen blanket before the surge claims the hull!")
                                .recastingTemplate("Let us check the boat for emergency supplies")
                                .unlockedClues(List.of(Map.of(
                                        "id", "clue-marine-flares",
                                        "title", "Red Distress Flares & Blanket",
                                        "description", "Two functional pyrotechnic flares capable of signaling search aircraft."
                                )))
                                .targetVocabulary(List.of("flares", "blanket", "supplies"))
                                .build()
                ))
                .isTerminal(false)
                .build());

        seaSurvivalNodes.put("abandoned-lighthouse", AdventureNodeDefinition.builder()
                .nodeId("abandoned-lighthouse")
                .storyId("adv-north-sea-survival")
                .sceneTitle("Scene 2: Inside the Granite Tower")
                .locationName("Lighthouse Ground Keeper Quarters")
                .characterName("Captain Murdoch")
                .characterPersona("Recovering from chills, inspecting old equipment.")
                .sceneImageUrl("/images/adventures/scenes/adv-north-sea-survival/abandoned-lighthouse.jpg")
                .characterAvatarUrl(null)
                .knownFacts(List.of("Dry driftwood in the hearth", "Backup diesel generator on the upper deck"))
                .initialDialogue("The granite walls block the gale, but my hands are shivering. We must build a fire and check if the radio transmitter still has battery.")
                .validIntents(List.of(
                        AdventureIntentDefinition.builder()
                                .intentKey("START_EMERGENCY_FIRE")
                                .description("Acender a fogueira com a madeira seca para se aquecer.")
                                .keywords(List.of("fire", "wood", "match", "spark", "burn", "warmth", "light"))
                                .targetNodeId("radio-transmitter-tower")
                                .minPragmaticScoreRequired(0.55)
                                .narrativeConsequence("The hearth crackles to life! Murdoch's shivering subsides and the warm smoke guides your way up the spiral stairs.")
                                .recastingTemplate("I will start a fire with the dry wood")
                                .unlockedClues(List.of(Map.of(
                                        "id", "clue-warmth-stabilized",
                                        "title", "Core Temperature Restored",
                                        "description", "Hypothermia averted; physical mobility restored."
                                )))
                                .targetVocabulary(List.of("driftwood", "fireplace", "warmth", "shivering"))
                                .build(),
                        AdventureIntentDefinition.builder()
                                .intentKey("INSPECT_UPPER_TOWER")
                                .description("Subir imediatamente para verificar o transmissor de rádio.")
                                .keywords(List.of("radio", "stairs", "tower", "upstairs", "generator", "battery", "signal"))
                                .targetNodeId("radio-transmitter-tower")
                                .minPragmaticScoreRequired(0.55)
                                .narrativeConsequence("Up in the lantern room, you discover a heavy VHF marine radio wired to a solar battery array!")
                                .recastingTemplate("Let us go upstairs to inspect the radio transmitter")
                                .unlockedClues(List.of(Map.of(
                                        "id", "clue-vhf-radio-found",
                                        "title", "Operational VHF Marine Radio",
                                        "description", "Emergency channel 16 is accessible on the backup frequency."
                                )))
                                .targetVocabulary(List.of("transmitter", "battery", "frequency"))
                                .build()
                ))
                .isTerminal(false)
                .build());

        seaSurvivalNodes.put("radio-transmitter-tower", AdventureNodeDefinition.builder()
                .nodeId("radio-transmitter-tower")
                .storyId("adv-north-sea-survival")
                .sceneTitle("Scene 3: The Mayday Transmission")
                .locationName("Lighthouse Lantern Gallery")
                .characterName("Captain Murdoch")
                .characterPersona("Focused, coaching the student through radio protocol.")
                .sceneImageUrl("/images/adventures/covers/adv-north-sea-survival.jpg")
                .knownFacts(List.of("Channel 16 is monitored by Coast Guard", "Coordinates are 58 degrees North"))
                .initialDialogue("The meter shows green on emergency Channel 16! Press the microphone key and state our Mayday distress call clearly!")
                .validIntents(List.of(
                        AdventureIntentDefinition.builder()
                                .intentKey("TRANSMIT_MAYDAY")
                                .description("Transmitir o chamado de socorro Mayday com clareza e coordenadas.")
                                .keywords(List.of("mayday", "coast guard", "distress", "help", "emergency", "stranded", "lighthouse", "rescue"))
                                .targetNodeId("rescue-evacuation-victory")
                                .minPragmaticScoreRequired(0.60)
                                .narrativeConsequence("The radio crackles with static, then a clear voice breaks through: 'Mayday received, Black Rock Lighthouse. Coast Guard Helicopter Rescue 193 is en route, ETA 15 minutes!'")
                                .recastingTemplate("Mayday, Mayday, we are stranded at Black Rock Lighthouse")
                                .unlockedClues(List.of(Map.of(
                                        "id", "clue-coast-guard-eta",
                                        "title", "Coast Guard SAR Inbound",
                                        "description", "Helicopter Rescue 193 dispatched from Aberdeen with winching gear."
                                )))
                                .targetVocabulary(List.of("Mayday", "distress call", "coordinates", "en route"))
                                .build()
                ))
                .isTerminal(false)
                .build());

        seaSurvivalNodes.put("rescue-evacuation-victory", AdventureNodeDefinition.builder()
                .nodeId("rescue-evacuation-victory")
                .storyId("adv-north-sea-survival")
                .sceneTitle("Resolution: Coastal Salvation")
                .locationName("Lighthouse Helipad Platform")
                .characterName("Flight Paramedic Ross")
                .characterPersona("Professional Search & Rescue medic.")
                .sceneImageUrl("/images/adventures/covers/adv-north-sea-survival.jpg")
                .knownFacts(List.of("Both survivors safe and warm"))
                .initialDialogue("Stand clear of the rotor wash! Fantastic discipline down there. You secured shelter, stabilized body heat and gave perfect radio coordinates. You're heading home safe!")
                .validIntents(List.of())
                .isTerminal(true)
                .resolutionType("VICTORY_DEAL")
                .build());

        map.put("adv-north-sea-survival", seaSurvivalNodes);

        // ====================================================================
        // HISTÓRIA 03: The Alpine Midnight Connection (Travel - CEFR B1/B2)
        // ====================================================================
        Map<String, AdventureNodeDefinition> alpineNodes = new LinkedHashMap<>();

        alpineNodes.put("couchette-dispute", AdventureNodeDefinition.builder()
                .nodeId("couchette-dispute")
                .storyId("adv-alpine-connection")
                .sceneTitle("Scene 1: The Disputed Couchette")
                .locationName("Nightjet Express Train, Munich to Vienna, Carriage 12")
                .characterName("Herr Weber")
                .characterPersona("Polite but firm Austrian business executive holding a reservation slip.")
                .sceneImageUrl("/images/adventures/scenes/adv-alpine-connection/couchette-dispute.jpg")
                .characterAvatarUrl(null)
                .knownFacts(List.of("Both passengers hold tickets for Berth 42", "System glitch occurred at Munich Central Station"))
                .initialDialogue("Excuse me! I believe there is an error. You are occupying Berth 42, but my reservation printout clearly states this berth was assigned to me in Munich.")
                .validIntents(List.of(
                        AdventureIntentDefinition.builder()
                                .intentKey("DIPLOMATIC_COMPARISON")
                                .description("Propor conferir os bilhetes com calma e chamar o condutor.")
                                .keywords(List.of("check", "compare", "ticket", "conductor", "reservation", "polite", "misunderstanding", "please"))
                                .targetNodeId("conductor-negotiation")
                                .minPragmaticScoreRequired(0.65)
                                .narrativeConsequence("Herr Weber smiles diplomatically: 'You are quite right. Let us look at both boarding passes together and consult the train manager.'")
                                .recastingTemplate("Could we compare our reservation slips and ask the conductor for assistance?")
                                .unlockedClues(List.of(Map.of(
                                        "id", "clue-duplicate-ticket-receipt",
                                        "title", "Duplicate Digital Booking Code",
                                        "description", "Both passes share identical travel date with conflicting compartment seat numbers."
                                )))
                                .targetVocabulary(List.of("boarding pass", "compartment", "misunderstanding", "diplomatic"))
                                .build(),
                        AdventureIntentDefinition.builder()
                                .intentKey("HOSTILE_REFUSAL")
                                .description("Recusar de forma ríspida sair do leito.")
                                .keywords(List.of("mine", "move", "go away", "leave", "first", "not moving"))
                                .targetNodeId("couchette-dispute")
                                .minPragmaticScoreRequired(0.90)
                                .narrativeConsequence("Herr Weber frowns deeply: 'There is no need for hostility, sir. If you refuse to discuss this civilly, I shall summon the rail police.'")
                                .recastingTemplate(null)
                                .build()
                ))
                .isTerminal(false)
                .build());

        alpineNodes.put("conductor-negotiation", AdventureNodeDefinition.builder()
                .nodeId("conductor-negotiation")
                .storyId("adv-alpine-connection")
                .sceneTitle("Scene 2: The Conductor's Dilemma")
                .locationName("Carriage Corridor between Cars 11 and 12")
                .characterName("Conductor Franz")
                .characterPersona("Experienced Austrian Federal Railways steward, values courtesy and customer calm.")
                .sceneImageUrl("/images/adventures/scenes/adv-vienna-express/couchette-dispute.jpg")
                .characterAvatarUrl(null)
                .knownFacts(List.of("Standard couchettes are 100% booked", "A single Deluxe Sleeper compartment is vacant in First Class"))
                .initialDialogue("Guten Abend. I see the central booking server duplicated Berth 42. Unfortunately, all standard berths in this carriage are occupied.")
                .validIntents(List.of(
                        AdventureIntentDefinition.builder()
                                .intentKey("REQUEST_COMPLIMENTARY_UPGRADE")
                                .description("Solicitar cortesmente um upgrade de cortesia para a primeira classe devido à falha técnica.")
                                .keywords(List.of("upgrade", "first class", "sleeper", "courtesy", "available", "solution", "deluxe", "complimentary"))
                                .targetNodeId("border-customs-check")
                                .minPragmaticScoreRequired(0.70)
                                .narrativeConsequence("Franz smiles warmly: 'Because you have been so courteous and patient, I am authorizing a complimentary upgrade to the Deluxe Sleeper in Car 14 with private shower!'")
                                .recastingTemplate("Would it be possible to arrange a complimentary upgrade given the booking error?")
                                .unlockedClues(List.of(Map.of(
                                        "id", "clue-deluxe-sleeper-key",
                                        "title", "Deluxe Sleeper Keycard",
                                        "description", "Upgraded private first-class cabin with alpine panoramic window."
                                )))
                                .targetVocabulary(List.of("complimentary upgrade", "first class", "deluxe sleeper", "courtesy"))
                                .build()
                ))
                .isTerminal(false)
                .build());

        alpineNodes.put("border-customs-check", AdventureNodeDefinition.builder()
                .nodeId("border-customs-check")
                .storyId("adv-alpine-connection")
                .sceneTitle("Scene 3: Alpine Border Crossing")
                .locationName("Salzburg Frontier Checkpoint")
                .characterName("Officer Schmidt")
                .characterPersona("Austrian Border Police officer, thorough, professional, inspecting travel documents.")
                .sceneImageUrl("/images/adventures/covers/adv-alpine-connection.jpg")
                .knownFacts(List.of("Entering Schengen Austrian territory", "Routine customs declaration"))
                .initialDialogue("Guten Abend. Austrian Border Control. Please state the primary purpose of your trip to Vienna and present your identification.")
                .validIntents(List.of(
                        AdventureIntentDefinition.builder()
                                .intentKey("DECLARE_TRAVEL_PURPOSE")
                                .description("Apresentar passaporte e declarar o propósito de turismo/negócios com clareza executiva.")
                                .keywords(List.of("passport", "tourism", "business", "conference", "vienna", "stay", "hotel", "travel", "purpose"))
                                .targetNodeId("vienna-hauptbahnhof-triumph")
                                .minPragmaticScoreRequired(0.65)
                                .narrativeConsequence("Officer Schmidt stamps your document with an approving nod: 'Everything is in order. Enjoy your time in the Austrian capital!'")
                                .recastingTemplate("I am traveling to Vienna for business and cultural exploration")
                                .unlockedClues(List.of(Map.of(
                                        "id", "clue-austrian-entry-stamp",
                                        "title", "Official Austrian Customs Clearance",
                                        "description", "Unrestricted entry stamp into Austrian territory."
                                )))
                                .targetVocabulary(List.of("purpose of stay", "customs declaration", "valid passport"))
                                .build()
                ))
                .isTerminal(false)
                .build());

        alpineNodes.put("vienna-hauptbahnhof-triumph", AdventureNodeDefinition.builder()
                .nodeId("vienna-hauptbahnhof-triumph")
                .storyId("adv-alpine-connection")
                .sceneTitle("Resolution: The Ringstrasse Morning")
                .locationName("Vienna Central Station (Wien Hauptbahnhof)")
                .characterName("Conductor Franz")
                .characterPersona("Wishing the passenger farewell on Platform 7.")
                .sceneImageUrl("/images/adventures/covers/adv-vienna-express.jpg")
                .knownFacts(List.of("Arrival right on schedule at 07:12"))
                .initialDialogue("Here we are, Vienna Central Station! Thank you for handling last night's misunderstanding with such exemplary elegance and English fluency. Welcome to Vienna!")
                .validIntents(List.of())
                .isTerminal(true)
                .resolutionType("VICTORY_DEAL")
                .build());

        map.put("adv-alpine-connection", alpineNodes);

        return map;
    }
}
