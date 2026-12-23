package com.englishplatform.intelligence.dto.adventure;

import java.util.List;

public record AdventureNodeDto(
    String nodeId,
    String sceneTitle,
    String locationName,
    String characterName,
    String narrativeText,
    String audioPromptText,
    List<AdventureChoiceDto> choices,
    boolean isTerminal,
    String resolutionType, // e.g. "VICTORY_DEAL", "DIPLOMATIC_SUCCESS", "MYSTERY_SOLVED", "DEAD_END"
    String sceneImageUrl,
    String characterAvatarUrl
) {
    public AdventureNodeDto(
            String nodeId,
            String sceneTitle,
            String locationName,
            String characterName,
            String narrativeText,
            String audioPromptText,
            List<AdventureChoiceDto> choices,
            boolean isTerminal,
            String resolutionType
    ) {
        this(nodeId, sceneTitle, locationName, characterName, narrativeText, audioPromptText, choices, isTerminal, resolutionType, null, null);
    }
}
