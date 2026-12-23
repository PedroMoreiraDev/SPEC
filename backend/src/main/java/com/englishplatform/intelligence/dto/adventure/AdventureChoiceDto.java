package com.englishplatform.intelligence.dto.adventure;

public record AdventureChoiceDto(
    String choiceId,
    String label,
    String spokenPrompt,
    String targetRegister, // e.g. "DIPLOMATIC", "ASSERTIVE", "CASUAL", "INVESTIGATIVE"
    String targetChunk,
    String nextNodeId,
    String consequenceSummary
) {}
