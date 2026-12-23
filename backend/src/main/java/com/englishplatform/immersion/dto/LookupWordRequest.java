package com.englishplatform.immersion.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LookupWordRequest {

    @NotBlank(message = "A expressão a ser traduzida é obrigatória.")
    private String expression;

    private String contextSentence;
}

