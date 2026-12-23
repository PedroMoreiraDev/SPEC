package com.englishplatform.curriculum.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ListeningSubmissionDto {
    private int selectedOptionIndex;
    private String transcribedText; // Para validação de Shadowing
    private double recordedDurationSeconds;
}
