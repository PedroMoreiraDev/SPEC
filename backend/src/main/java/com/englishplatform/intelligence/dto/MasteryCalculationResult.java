package com.englishplatform.intelligence.dto;

import com.englishplatform.intelligence.domain.MasteryStatus;
import lombok.Builder;

import java.time.Instant;

@Builder
public record MasteryCalculationResult(
        String competenceId,
        int totalAttempts,
        int successfulAttempts,
        int consecutiveSuccesses,
        int highDemandAttempts,
        double effectiveSampleSize, // n_eff de Kish
        double weightedEvidence,     // \bar{E}
        double regularizedEvidence,  // \bar{E}_reg
        double intrinsicMastery,     // D_c
        double retentionFactor,      // R(\Delta t)
        Double currentMastery,       // M_c(t) (NULL quando NOT_EVALUATED)
        double evaluatorConfidence,  // \bar{\kappa}
        double diversityFactor,      // H_div(c)
        double confidenceScore,      // Conf_c
        MasteryStatus status,
        int daysSinceLastPractice,
        Instant lastEvaluatedAt
) {
}
