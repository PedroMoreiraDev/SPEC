package com.englishplatform.intelligence.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SpeakingSubmissionDto {
    private UUID promptId;
    private String transcribedText;
    private long hesitationMs;
    private double durationSeconds;
    private double calculatedWpm;
}
