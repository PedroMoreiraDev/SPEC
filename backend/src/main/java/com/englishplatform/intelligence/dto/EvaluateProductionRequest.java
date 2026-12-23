package com.englishplatform.intelligence.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EvaluateProductionRequest {

    @NotBlank(message = "Texto do estudante é obrigatório.")
    @Size(max = 4000, message = "O texto não pode exceder 4000 caracteres.")
    private String studentText;

    private String contextPrompt;
    private String targetCefr;
    private String activityMode; // LESSON_PRODUCTION, WRITING_STUDIO, SPEAKING_STUDIO, DIAGNOSTIC
    private List<String> expectedKeywords;
}
