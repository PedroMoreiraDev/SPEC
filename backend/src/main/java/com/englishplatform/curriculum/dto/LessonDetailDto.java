package com.englishplatform.curriculum.dto;

import com.englishplatform.student.domain.CefrLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LessonDetailDto {
    private UUID id;
    private String title;
    private String contextScenario;
    private int estimatedDurationMin;
    private int sortOrder;
    private String moduleTitle;
    private String courseTitle;
    private CefrLevel targetCefrLevel;
    @Builder.Default
    private boolean completed = false;
    private Integer bestScore;
    private Instant lastCompletedAt;
    private List<LessonStepDto> steps;
}

