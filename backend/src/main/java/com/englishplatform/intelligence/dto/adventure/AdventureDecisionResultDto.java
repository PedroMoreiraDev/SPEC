package com.englishplatform.intelligence.dto.adventure;

public record AdventureDecisionResultDto(
    AdventureNodeDto nextNode,
    String feedback,
    double pragmaticMatchScore,
    boolean usedTargetChunk,
    String feedbackTitle,
    boolean lieEvidenceRecorded
) {}
