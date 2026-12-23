package com.englishplatform.curriculum.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompleteLessonRequest {

    @Min(0)
    @Max(100)
    @Builder.Default
    private int overallScore = 85;

    @Min(1)
    @Max(120)
    @Builder.Default
    private int durationMinutes = 15;

    @Min(0)
    @Builder.Default
    private int chunksSaved = 0;

    private String productionText;
}
