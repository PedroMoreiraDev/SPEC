package com.englishplatform.intelligence.dto.writing;

public record RubricScoreDto(
    String dimensionName,
    int score, // 0 - 100
    String levelCefr, // e.g. "B1", "B2", "C1"
    String criteriaExplanation
) {}
