package com.englishplatform.aitutor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TtsRequest {

    @NotBlank(message = "O texto para síntese de voz não pode estar vazio.")
    @Size(max = 1600, message = "O texto para síntese de voz deve ter no máximo 1600 caracteres.")
    private String text;

    private String voice;

    @Builder.Default
    private double speed = 1.0;
}
