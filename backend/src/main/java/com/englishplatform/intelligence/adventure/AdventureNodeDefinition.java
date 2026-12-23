package com.englishplatform.intelligence.adventure;

import lombok.Builder;

import java.util.List;

@Builder
public record AdventureNodeDefinition(
        String nodeId,
        String storyId,
        String sceneTitle,
        String locationName,
        String characterName,
        String characterPersona,
        List<String> knownFacts,
        String initialDialogue,
        List<AdventureIntentDefinition> validIntents,
        boolean isTerminal,
        String resolutionType,
        String sceneImageUrl,
        String characterAvatarUrl
) {}
