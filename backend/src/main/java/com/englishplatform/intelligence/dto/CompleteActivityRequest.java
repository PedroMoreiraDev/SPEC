package com.englishplatform.intelligence.dto;

import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompleteActivityRequest {
    @Positive(message = "Minutes studied must be positive")
    private Integer actualMinutesStudied;
}
