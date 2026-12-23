package com.englishplatform.intelligence.dto.assessment;

import java.util.List;

public record AssessmentQuestionDto(
    String questionId,
    String sectionType, // "LISTENING", "READING", "GRAMMAR", "PRAGMATICS"
    String promptText,
    String audioPromptText,
    List<String> options,
    int correctOptionIndex,
    String competenceKey
) {}
