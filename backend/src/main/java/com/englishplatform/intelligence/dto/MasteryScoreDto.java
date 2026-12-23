package com.englishplatform.intelligence.dto;

import com.englishplatform.intelligence.domain.MasteryStatus;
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
public class MasteryScoreDto {

    private UUID id;
    private UUID studentProfileId;
    private String competenceId;
    private String competenceTitle;
    private String skillCategory;
    private String targetCefr;
    private Float masteryScore;
    private float confidenceScore;
    private int totalAttempts;
    private int successfulAttempts;
    private int consecutiveSuccesses;
    private int highDemandAttempts;
    private MasteryStatus status;
    private Instant lastEvaluatedAt;
    private int daysSinceLastPractice;
    private Float decayedMasteryScore; // Decaimento calculado dinamicamente no momento da consulta
}
