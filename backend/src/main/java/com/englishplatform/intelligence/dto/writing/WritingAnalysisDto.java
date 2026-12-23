package com.englishplatform.intelligence.dto.writing;

import com.englishplatform.intelligence.dto.LinguisticFeedbackDto;

import java.util.List;

public record WritingAnalysisDto(
    int overallScore,
    String estimatedCefr,
    int wordCount,
    List<RubricScoreDto> rubricScores,
    List<String> cohesionConnectorsDetected,
    List<String> vocabularySuggestions,
    String pedagogicalFeedback,
    boolean lieEvidenceRecorded,
    LinguisticFeedbackDto aiFeedback
) {}
