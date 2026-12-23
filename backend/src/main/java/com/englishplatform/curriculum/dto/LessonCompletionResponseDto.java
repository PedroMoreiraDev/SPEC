package com.englishplatform.curriculum.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LessonCompletionResponseDto {
    private UUID lessonId;
    private String lessonTitle;
    private boolean completed;
    private int overallScore;
    private int bestScore;
    private int durationMinutes;
    private int attemptsCount;
    private int todayStudiedMinutes;
    private int currentStreakDays;
    private boolean lieEvidenceRecorded;
    private Instant completedAt;
}
