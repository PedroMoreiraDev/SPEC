package com.englishplatform.intelligence.service;

import com.englishplatform.intelligence.domain.*;
import com.englishplatform.intelligence.dto.RecordEvidenceRequest;
import com.englishplatform.intelligence.dto.adventure.*;
import com.englishplatform.intelligence.repository.AdventureStoryRepository;
import com.englishplatform.intelligence.repository.CurriculumCompetenceRepository;
import com.englishplatform.intelligence.repository.StudentAdventureEndingRepository;
import com.englishplatform.intelligence.repository.StudentAdventureSessionRepository;
import com.englishplatform.intelligence.service.adventure.AdventureCoreOriginalsCatalog;
import com.englishplatform.intelligence.service.adventure.AdventureGenreCatalog;
import com.englishplatform.intelligence.service.adventure.AdventureSequelsCatalog;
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
public class EnglishAdventureService {

    private final SkillsMasteryService skillsMasteryService;
    private final CurriculumCompetenceRepository competenceRepository;
    private final StudentAdventureEndingRepository endingRepository;
    private final StudentAdventureSessionRepository sessionRepository;
    private final AdventureStoryRepository adventureStoryRepository;
    private final StudentProfileRepository studentProfileRepository;

    private final Map<String, Map<String, AdventureNodeDto>> nodeCatalog = initNodes();
    private final Map<String, AdventureStoryDto> storyCatalog = initStories(nodeCatalog);

    public List<AdventureStoryDto> listStories() {
        return new ArrayList<>(storyCatalog.values());
    }

    public Map<String, Map<String, AdventureNodeDto>> getNodeCatalogSnapshot() {
        return Collections.unmodifiableMap(nodeCatalog);
    }

    public AdventureStoryDto getStory(String storyId) {
        AdventureStoryDto story = storyCatalog.get(storyId);
        if (story == null) {
            return storyCatalog.values().iterator().next();
        }
        return story;
    }

    public AdventureNodeDto getNode(String storyId, String nodeId) {
        Map<String, AdventureNodeDto> nodes = nodeCatalog.get(storyId);
        if (nodes == null) {
            nodes = nodeCatalog.values().iterator().next();
        }
        AdventureNodeDto node = nodes.get(nodeId);
        if (node == null) {
            return nodes.values().iterator().next();
        }
        return node;
    }

    @Transactional(readOnly = true)
    public AdventureProgressDto getStudentProgress(UUID studentProfileId) {
        if (studentProfileId == null) {
            return new AdventureProgressDto(Collections.emptyMap(), Collections.emptyMap(), 0, 0);
        }

        List<StudentAdventureEnding> endings = endingRepository.findByStudentProfileId(studentProfileId);
        Map<String, List<String>> unlockedEndingsByStory = new LinkedHashMap<>();
        for (StudentAdventureEnding ending : endings) {
            unlockedEndingsByStory
                    .computeIfAbsent(ending.getStoryId(), k -> new ArrayList<>())
                    .add(ending.getEndingNodeId());
        }

        List<StudentAdventureSession> allSessions = sessionRepository.findByStudentProfileIdOrderByUpdatedAtDesc(studentProfileId);
        Map<String, AdventureActiveSessionDto> activeSessionsByStory = new LinkedHashMap<>();
        int totalDecisionsMade = 0;

        for (StudentAdventureSession session : allSessions) {
            totalDecisionsMade += session.getTotalDecisions() != null ? session.getTotalDecisions() : 0;
            if (session.getStatus() == AdventureSessionStatus.IN_PROGRESS && session.getStory() != null) {
                String sId = session.getStory().getId();
                activeSessionsByStory.putIfAbsent(sId, new AdventureActiveSessionDto(
                        sId,
                        session.getCurrentNodeId(),
                        session.getTotalDecisions() != null ? session.getTotalDecisions() : 0,
                        session.getAttemptNumber() != null ? session.getAttemptNumber() : 1,
                        session.getDecisionHistory() != null ? new ArrayList<>(session.getDecisionHistory()) : List.of(),
                        session.getUpdatedAt()
                ));
            }
        }

        return new AdventureProgressDto(
                unlockedEndingsByStory,
                activeSessionsByStory,
                endings.size(),
                totalDecisionsMade
        );
    }

    @Transactional
    public void resetActiveSession(UUID studentProfileId, String storyId) {
        if (studentProfileId == null || storyId == null) return;
        sessionRepository.findByStudentProfileIdAndStoryIdAndStatus(
                studentProfileId, storyId, AdventureSessionStatus.IN_PROGRESS
        ).ifPresent(active -> {
            active.setStatus(AdventureSessionStatus.COMPLETED);
            active.setCompletedAt(Instant.now());
            sessionRepository.save(active);
        });
    }

    @Transactional
    public AdventureDecisionResultDto processDecision(
            UUID studentProfileId,
            String storyId,
            String currentNodeId,
            AdventureDecisionRequest request
    ) {
        AdventureNodeDto currentNode = getNode(storyId, currentNodeId);
        AdventureChoiceDto selectedChoice = currentNode.choices().stream()
                .filter(c -> c.choiceId().equalsIgnoreCase(request.selectedChoiceId()))
                .findFirst()
                .orElse(currentNode.choices().isEmpty() ? null : currentNode.choices().get(0));

        if (selectedChoice == null) {
            return new AdventureDecisionResultDto(
                    currentNode,
                    "Decisão não reconhecida no contexto atual.",
                    0.0,
                    false,
                    "Ação Inconclusiva",
                    false
            );
        }

        // Avaliação de correspondência pragmática e uso de chunks comunicativos
        String spoken = request.studentSpokenText() != null ? request.studentSpokenText().trim().toLowerCase() : "";
        String chunk = selectedChoice.targetChunk() != null ? selectedChoice.targetChunk().toLowerCase() : "";

        boolean usedChunk = !chunk.isEmpty() && spoken.contains(chunk);
        double pragmaticScore = 0.85;

        if (!spoken.isEmpty()) {
            if (usedChunk) {
                pragmaticScore = 1.0;
            } else if (spoken.split("\\s+").length >= 4) {
                pragmaticScore = 0.75;
            } else {
                pragmaticScore = 0.50;
            }
        }

        // Obter o próximo nó correspondente à escolha
        AdventureNodeDto nextNode = getNode(storyId, selectedChoice.nextNodeId());

        // Registro de Evidência Pedagógica no LIE e Persistência de Sessão + Finais no Banco
        boolean lieEvidenceRecorded = false;
        if (studentProfileId != null) {
            try {
                ensureAdventureCompetenceExists();
                skillsMasteryService.recordEvidence(RecordEvidenceRequest.builder()
                        .studentProfileId(studentProfileId)
                        .competenceId("speaking.pragmatics")
                        .interactionChannel(spoken.isEmpty() ? InteractionChannel.TEXT_INPUT : InteractionChannel.AUDIO_INPUT)
                        .activityType(ActivityType.ORAL_CONVERSATION)
                        .score((float) pragmaticScore)
                        .contextSource("ENGLISH_ADVENTURE")
                        .sourceReferenceId(storyId + ":" + currentNodeId + ":" + selectedChoice.choiceId())
                        .build());
                lieEvidenceRecorded = true;
            } catch (Exception ex) {
                log.warn("Erro ao registrar evidência no English Adventure: {}", ex.getMessage());
            }

            persistAdventureDecisionAndEnding(studentProfileId, storyId, currentNodeId, selectedChoice, nextNode);
        }

        String feedbackTitle = usedChunk ? "Excelente Adequação Pragmática!" : "Decisão Registrada";
        String feedback = selectedChoice.consequenceSummary();
        if (usedChunk) {
            feedback += " Você utilizou com maestria a expressão-chave: '" + selectedChoice.targetChunk() + "'.";
        }

        return new AdventureDecisionResultDto(
                nextNode,
                feedback,
                pragmaticScore,
                usedChunk,
                feedbackTitle,
                lieEvidenceRecorded
        );
    }

    private void persistAdventureDecisionAndEnding(
            UUID studentProfileId,
            String storyId,
            String currentNodeId,
            AdventureChoiceDto selectedChoice,
            AdventureNodeDto nextNode
    ) {
        try {
            StudentProfile profile = studentProfileRepository.findById(studentProfileId).orElse(null);
            if (profile == null) return;

            AdventureStory persistedStory = ensureStoryPersisted(storyId);
            if (persistedStory == null) return;

            StudentAdventureSession session = sessionRepository
                    .findByStudentProfileIdAndStoryIdAndStatus(studentProfileId, storyId, AdventureSessionStatus.IN_PROGRESS)
                    .orElseGet(() -> {
                        long attempts = sessionRepository.countByStudentProfileIdAndStoryId(studentProfileId, storyId);
                        return StudentAdventureSession.builder()
                                .studentProfile(profile)
                                .story(persistedStory)
                                .attemptNumber((int) attempts + 1)
                                .currentNodeId(currentNodeId)
                                .status(AdventureSessionStatus.IN_PROGRESS)
                                .totalDecisions(0)
                                .cluesCollected(new ArrayList<>())
                                .charactersMet(new ArrayList<>())
                                .journalEntries(new ArrayList<>())
                                .decisionHistory(new ArrayList<>())
                                .freeInputDialogueLog(new ArrayList<>())
                                .vocabularyDiscovered(new ArrayList<>())
                                .build();
                    });

            Map<String, Object> historyEntry = new LinkedHashMap<>();
            historyEntry.put("fromNodeId", currentNodeId);
            historyEntry.put("choiceId", selectedChoice.choiceId());
            historyEntry.put("label", selectedChoice.label());
            historyEntry.put("targetRegister", selectedChoice.targetRegister());
            historyEntry.put("targetChunk", selectedChoice.targetChunk());
            historyEntry.put("nextNodeId", nextNode.nodeId());
            historyEntry.put("timestamp", Instant.now().toString());

            if (session.getDecisionHistory() == null) {
                session.setDecisionHistory(new ArrayList<>());
            }
            session.getDecisionHistory().add(historyEntry);
            session.setTotalDecisions((session.getTotalDecisions() != null ? session.getTotalDecisions() : 0) + 1);
            session.setCurrentNodeId(nextNode.nodeId());

            if (nextNode.isTerminal()) {
                session.setStatus("DEAD_END".equalsIgnoreCase(nextNode.resolutionType())
                        ? AdventureSessionStatus.FAILED
                        : AdventureSessionStatus.COMPLETED);
                session.setCompletedAt(Instant.now());

                if (endingRepository.findByStudentProfileIdAndStoryIdAndEndingNodeId(
                        studentProfileId, storyId, nextNode.nodeId()).isEmpty()) {
                    endingRepository.save(StudentAdventureEnding.builder()
                            .studentProfile(profile)
                            .storyId(storyId)
                            .endingNodeId(nextNode.nodeId())
                            .resolutionType(nextNode.resolutionType())
                            .build());
                }
            }

            sessionRepository.save(session);
        } catch (Exception ex) {
            log.warn("Erro ao persistir progresso da aventura {} no banco: {}", storyId, ex.getMessage());
        }
    }

    private AdventureStory ensureStoryPersisted(String storyId) {
        return adventureStoryRepository.findById(storyId).orElseGet(() -> {
            AdventureStoryDto dto = storyCatalog.get(storyId);
            if (dto == null) return null;
            return adventureStoryRepository.save(AdventureStory.builder()
                    .id(dto.id())
                    .title(dto.title())
                    .synopsis(dto.synopsis())
                    .genre(mapToAdventureGenre(dto.genre()))
                    .targetCefr(parseCefr(dto.targetCefr()))
                    .coverImageUrl(dto.coverImageUrl())
                    .estimatedMinutes(dto.estimatedMinutes())
                    .initialNodeId(dto.initialNodeId())
                    .totalNodes(dto.totalNodes())
                    .build());
        });
    }

    private AdventureGenre mapToAdventureGenre(String rawGenre) {
        if (rawGenre == null) return AdventureGenre.ADVENTURE;
        String upper = rawGenre.trim().toUpperCase();
        try {
            return AdventureGenre.valueOf(upper);
        } catch (IllegalArgumentException ignored) {
            if (upper.contains("FANTASY")) return AdventureGenre.FANTASY;
            if (upper.contains("SCI")) return AdventureGenre.SCI_FI;
            if (upper.contains("SURVIVAL")) return AdventureGenre.SURVIVAL;
            if (upper.contains("HISTORICAL")) return AdventureGenre.HISTORICAL;
            if (upper.contains("ESPIONAGE") || upper.contains("SPY")) return AdventureGenre.ESPIONAGE;
            if (upper.contains("HORROR")) return AdventureGenre.HORROR;
            if (upper.contains("ROMANCE") || upper.contains("DRAMA")) return AdventureGenre.ROMANCE_DRAMA;
            if (upper.contains("COMEDY") || upper.contains("SLICE")) return AdventureGenre.COMEDY_SLICE_OF_LIFE;
            if (upper.contains("CRIME") || upper.contains("LEGAL") || upper.contains("MYSTERY")) return AdventureGenre.CRIME_LEGAL;
            if (upper.contains("TRAVEL") || upper.contains("ADVENTURE")) return AdventureGenre.ADVENTURE;
            return AdventureGenre.COMEDY_SLICE_OF_LIFE;
        }
    }

    private CefrLevel parseCefr(String rawCefr) {
        try {
            return CefrLevel.valueOf(rawCefr);
        } catch (Exception e) {
            return CefrLevel.B1;
        }
    }

    private void ensureAdventureCompetenceExists() {
        if (!competenceRepository.existsById("speaking.pragmatics")) {
            competenceRepository.save(CurriculumCompetence.builder()
                    .id("speaking.pragmatics")
                    .skillCategory(SkillCategory.SPEAKING)
                    .targetCefr(com.englishplatform.student.domain.CefrLevel.B1)
                    .title("Pragmatics & Conversational Decision-Making")
                    .description("Capacity to adapt communicative register, diplomatic tone and discourse strategies in interactive narrative scenarios.")
                    .build());
        }
    }

    private static Map<String, AdventureStoryDto> initStories(Map<String, Map<String, AdventureNodeDto>> nodeCatalog) {
        Map<String, AdventureStoryDto> map = new LinkedHashMap<>();

        // Histórias Canônicas Originais (Expandidas para 5 Atos — mantendo ordem prioritária para contratos)
        map.put("adv-heathrow-01", new AdventureStoryDto(
                "adv-heathrow-01",
                "The Heathrow Lost Prototype",
                "A high-stakes investigative mystery at London Heathrow Terminal 5. Track a stolen prototype briefcase through CCTV rooms, VIP lounges, and tarmac gates before the Zurich flight departs.",
                "B1",
                "MYSTERY_INVESTIGATION",
                "London Heathrow Airport (LHR)",
                18,
                12,
                "lost-property-desk",
                "/images/adventures/covers/adv-heathrow-01.jpg"
        ));

        map.put("adv-silicon-pitch", new AdventureStoryDto(
                "adv-silicon-pitch",
                "The Sand Hill Road Pitch",
                "Present your AI startup to senior venture capital partners in Silicon Valley. Survive aggressive diligence, a rival leak, and tense term-sheet diplomacy to close your Series A.",
                "B2",
                "BUSINESS_NEGOTIATION",
                "Menlo Park, California",
                20,
                12,
                "partner-opening",
                "/images/adventures/covers/adv-silicon-pitch.jpg"
        ));

        map.put("adv-dublin-morning", new AdventureStoryDto(
                "adv-dublin-morning",
                "First Morning in Dublin",
                "Your very first morning in Ireland! Navigate Dublin's bus plaza, chat with locals at a Temple Bar café, solve a hilarious backpack mix-up along the Liffey, and feel right at home.",
                "A1",
                "EVERYDAY_SURVIVAL",
                "Ha'penny Bridge & Temple Bar, Dublin",
                15,
                12,
                "bus-plaza-arrival",
                "/images/adventures/covers/adv-dublin-morning.jpg"
        ));

        // Novas Histórias Canônicas Mestre (Migration V9 — Expandidas para 5 Atos)
        map.put("adv-missing-witness", new AdventureStoryDto(
                "adv-missing-witness",
                "The Missing Witness",
                "A high-stakes investigative mystery in rain-slicked London. As private detective Vance, interrogate key witnesses, uncover forged flight manifests, and protect a whistleblower before trial.",
                "B1",
                "MYSTERY",
                "Soho & Canary Wharf, London",
                22,
                12,
                "soho-interview",
                "/images/adventures/covers/adv-missing-witness.jpg"
        ));

        map.put("adv-north-sea-survival", new AdventureStoryDto(
                "adv-north-sea-survival",
                "Stranded on the North Sea Coast",
                "After your boat engine stalls in a violent gale off the Scottish coast, battle freezing surf, restore an abandoned lighthouse generator, and guide a dawn rescue through the storm.",
                "A2",
                "SURVIVAL",
                "Black Rock Cove, Scottish Coast",
                20,
                12,
                "cold-shore-arrival",
                "/images/adventures/covers/adv-north-sea-survival.jpg"
        ));

        map.put("adv-alpine-connection", new AdventureStoryDto(
                "adv-alpine-connection",
                "The Alpine Midnight Connection",
                "Travel through Central Europe on an overnight sleeper train. Navigate a double-booked couchette, a missing diplomatic pouch in the dining car, and an Alpine border inspection.",
                "B1",
                "ADVENTURE",
                "Munich-Vienna Nightjet Train",
                20,
                12,
                "couchette-dispute",
                "/images/adventures/covers/adv-alpine-connection.jpg"
        ));

        // 10 Gêneros Cinematográficos Expandidos (A1 -> C1, 5 Atos cada)
        AdventureGenreCatalog.registerStories(map);

        // Séries com Personagens Recorrentes (Episódio 2) e Histórias CEFR C2 (5 Atos cada)
        AdventureSequelsCatalog.registerStories(map);

        // Sincroniza dinamicamente o total real de nós de cada história com o grafo carregado
        Map<String, AdventureStoryDto> synced = new LinkedHashMap<>();
        for (Map.Entry<String, AdventureStoryDto> entry : map.entrySet()) {
            AdventureStoryDto dto = entry.getValue();
            Map<String, AdventureNodeDto> nodes = nodeCatalog.get(entry.getKey());
            int actualNodes = nodes != null ? nodes.size() : dto.totalNodes();
            synced.put(entry.getKey(), new AdventureStoryDto(
                    dto.id(),
                    dto.title(),
                    dto.synopsis(),
                    dto.targetCefr(),
                    dto.genre(),
                    dto.setting(),
                    dto.estimatedMinutes(),
                    actualNodes,
                    dto.initialNodeId(),
                    dto.coverImageUrl()
            ));
        }

        return synced;
    }

    private static Map<String, Map<String, AdventureNodeDto>> initNodes() {
        Map<String, Map<String, AdventureNodeDto>> catalog = new LinkedHashMap<>();

        // 6 Histórias Canônicas Originais (Expandidas para 5 Atos / 12+ nós cada)
        AdventureCoreOriginalsCatalog.registerNodes(catalog);

        // 10 Gêneros Expandidos (Pack A + Pack B — 5 Atos / 12+ nós cada)
        AdventureGenreCatalog.registerNodes(catalog);

        // 4 Histórias de Séries Ep. 2 e CEFR C2 (5 Atos / 12+ nós cada)
        AdventureSequelsCatalog.registerNodes(catalog);

        return catalog;
    }
}
