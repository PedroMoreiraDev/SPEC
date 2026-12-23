package com.englishplatform.curriculum.dto;

import com.englishplatform.student.domain.CefrLevel;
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
public class LessonSummaryDto {
    private UUID id;
    private UUID moduleId;
    private String moduleTitle;
    private String courseTitle;
    private CefrLevel targetCefrLevel;
    private String title;
    private String contextScenario;
    private int estimatedDurationMin;
    private int sortOrder;
    private int totalSteps;
    @Builder.Default
    private boolean completed = false;
    private Integer bestScore;
    private Instant lastCompletedAt;
}
