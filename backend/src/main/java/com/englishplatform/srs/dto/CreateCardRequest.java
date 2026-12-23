package com.englishplatform.srs.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateCardRequest {

    @NotBlank(message = "A expressão é obrigatória.")
    private String expression;

    @NotBlank(message = "A tradução em português é obrigatória.")
    private String translationPt;

    @NotBlank(message = "A frase de contexto é obrigatória.")
    private String contextSentence;

    private String audioUrl;
    private String notes;
}

