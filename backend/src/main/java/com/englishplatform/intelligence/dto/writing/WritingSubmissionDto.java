package com.englishplatform.intelligence.dto.writing;

public record WritingSubmissionDto(
    String promptId,
    String studentText,
    int writingTimeSeconds
) {}
