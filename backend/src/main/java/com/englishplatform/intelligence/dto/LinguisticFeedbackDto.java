package com.englishplatform.intelligence.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Deep linguistic feedback combining deterministic LIE guardrails with Gemini 2.5 Flash
 * "Portugles vs Natural English" L1-transfer coaching.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LinguisticFeedbackDto {

    private int communicativeIntent;
    private int linguisticAccuracy;
    private int pragmaticAppropriateness;
    private int overallScore;
    private String demonstratedCefr;
    private boolean passed;
    private boolean poweredByAi;
    private String coachSummaryPtBr;

    @Builder.Default
    private List<String> strengths = new ArrayList<>();

    @Builder.Default
    private List<L1TrapCorrectionDto> l1TrapsDetected = new ArrayList<>();

    private String upgradedVersion;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class L1TrapCorrectionDto {
        private String portugles;
        private String naturalEnglish;
        private String explanationPtBr;
    }
}
