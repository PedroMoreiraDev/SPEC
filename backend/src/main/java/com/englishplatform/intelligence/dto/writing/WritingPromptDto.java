package com.englishplatform.intelligence.dto.writing;

import java.util.List;

public record WritingPromptDto(
    String id,
    String title,
    String promptInstructions,
    String genre, // e.g. "BUSINESS_EMAIL", "ACADEMIC_ESSAY", "EXECUTIVE_REPORT"
    String targetCefr,
    int minWords,
    int maxWords,
    String contextScenario,
    List<String> suggestedKeywords
) {}
