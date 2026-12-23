package com.englishplatform.intelligence.dto.assessment;

import java.util.Map;

public record AssessmentSubmissionRequest(
    String assessmentId,
    Map<String, Integer> answers, // questionId -> selectedOptionIndex
    int timeSpentSeconds
) {}
