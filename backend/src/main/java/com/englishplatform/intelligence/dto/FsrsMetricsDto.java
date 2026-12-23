package com.englishplatform.intelligence.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FsrsMetricsDto {
    private long totalCards;
    private long dueCardsToday;
    private long consolidatedCards; // estabilidade >= 21 dias
    private long learningCards;
    private float averageStabilityDays;
    private int estimatedRetentionRate; // 0 a 100%
}
