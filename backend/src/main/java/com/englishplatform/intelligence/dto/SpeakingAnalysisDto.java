package com.englishplatform.intelligence.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SpeakingAnalysisDto {
    private int fluencyScore; // 0 a 100
    private double wpm; // Palavras por minuto
    private long hesitationMs; // Latência de hesitação em ms
    private int wordCount;
    private String fluencyBand; // NATIVE_LIKE, FLUENT, CONTROLLED, HESITANT
    private String hesitationAssessment; // Ótima automatização, busca controlada, hesitação excessiva
    private String pedagogicalFeedback;
    private List<String> usedTargetVocabulary;
    private LinguisticFeedbackDto aiFeedback;
}
