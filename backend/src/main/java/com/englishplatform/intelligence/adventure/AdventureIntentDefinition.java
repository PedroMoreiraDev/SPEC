package com.englishplatform.intelligence.adventure;

import lombok.Builder;

import java.util.List;
import java.util.Map;

@Builder
public record AdventureIntentDefinition(
        String intentKey,
        String description,
        List<String> keywords,
        String targetNodeId,
        List<Map<String, Object>> unlockedClues,
        List<String> targetVocabulary,
        double minPragmaticScoreRequired,
        String narrativeConsequence,
        String recastingTemplate
) {}
