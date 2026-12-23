package com.englishplatform.intelligence.dto.assessment;

import java.util.List;

public record MilestoneAssessmentDto(
    String id,
    String targetCefr,
    String title,
    String description,
    int timeLimitMinutes,
    int passingScorePercentage,
    int totalQuestions,
    List<AssessmentQuestionDto> questions
) {}
