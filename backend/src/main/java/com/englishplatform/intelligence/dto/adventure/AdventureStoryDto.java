package com.englishplatform.intelligence.dto.adventure;

public record AdventureStoryDto(
    String id,
    String title,
    String synopsis,
    String targetCefr,
    String genre,
    String setting,
    int estimatedMinutes,
    int totalNodes,
    String initialNodeId,
    String coverImageUrl
) {
    public AdventureStoryDto(
            String id,
            String title,
            String synopsis,
            String targetCefr,
            String genre,
            String setting,
            int estimatedMinutes,
            int totalNodes,
            String initialNodeId
    ) {
        this(id, title, synopsis, targetCefr, genre, setting, estimatedMinutes, totalNodes, initialNodeId, null);
    }
}
