package com.englishplatform.intelligence.dto.adventure;

public record AdventureDecisionRequest(
    String selectedChoiceId,
    String studentSpokenText,
    Long reactionTimeMs
) {}
