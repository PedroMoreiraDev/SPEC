package com.englishplatform.intelligence.dto;

import com.englishplatform.intelligence.domain.ErrorCategory;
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
public class FossilizedPatternDto {
    private UUID id;
    private UUID studentProfileId;
    private ErrorCategory errorCategory;
    private String subCategory;
    private int occurrenceCount;
    private int opportunityCount;
    private float errorRate;
    private boolean fossilized;
    private int consecutiveCorrectUses;
    private boolean resolved;
    private Instant firstDetectedAt;
    private Instant lastDetectedAt;
    private Instant resolvedAt;
}
