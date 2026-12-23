package com.englishplatform.intelligence.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DirectAssociationResultDto {
    private int totalItems;
    private int correctAnswers;
    private long averageReactionTimeMs;
    private int automatizationScore; // 0 a 100
    private String automatizationLevel; // REFLEXIVE, CONTROLLED, TRANSLATION_INHIBITED
    private String pedagogicalDiagnosis;
}
