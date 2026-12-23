package com.englishplatform.intelligence.dto;

import com.englishplatform.intelligence.domain.ActivityType;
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
public class PlannedActivityDto {
    private UUID id;
    private ActivityType activityType;
    private String referenceId;
    private String title;
    private int estimatedMinutes;
    private int actualMinutesStudied;
    private int priorityOrder;
    private boolean completed;
    private Instant completedAt;
}
