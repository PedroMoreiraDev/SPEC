package com.englishplatform.intelligence.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LearningPlanDto {
    private UUID id;
    private UUID studentProfileId;
    private LocalDate planDate;
    private String focusObjective;
    private int estimatedTotalMinutes;
    private boolean completed;
    @Builder.Default
    private List<PlannedActivityDto> activities = new ArrayList<>();
}
