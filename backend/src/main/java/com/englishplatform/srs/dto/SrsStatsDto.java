package com.englishplatform.srs.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SrsStatsDto {
    private long dueCardsCount;
    private long totalCardsCount;
}

