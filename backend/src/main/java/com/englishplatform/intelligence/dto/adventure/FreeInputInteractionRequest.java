package com.englishplatform.intelligence.dto.adventure;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record FreeInputInteractionRequest(
        @NotBlank(message = "A mensagem do estudante não pode ser vazia.")
        @Size(max = 800, message = "A entrada livre não pode exceder 800 caracteres.")
        String studentInputText,

        String inputChannel, // "TEXT" ou "VOICE"

        Integer reactionTimeMs
) {
}
