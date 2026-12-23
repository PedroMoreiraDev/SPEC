package com.englishplatform.intelligence.dto.adventure;

import lombok.Builder;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Builder
public record AdventureDialogueTurnResult(
        UUID sessionId,
        Integer attemptNumber,
        String characterName,
        String characterResponse,
        String recastedSentence,
        boolean needsClarification,
        String pedagogicalNote,
        List<String> suggestedExpressions,

        // 5 Dimensões Independentes de Avaliação Pedagógica
        String communicativeIntent,
        Double comprehensionScore,
        Double linguisticAccuracyScore,
        Double pragmaticAppropriatenessScore,
        Double clarityScore,

        // Estado Narrativo Validado pelo Backend
        AdventureNodeDto currentNode,
        List<Map<String, Object>> unlockedClues,
        List<String> discoveredVocabulary,
        boolean isTerminal,
        String resolutionType,
        boolean lieEvidenceRecorded
) {}
