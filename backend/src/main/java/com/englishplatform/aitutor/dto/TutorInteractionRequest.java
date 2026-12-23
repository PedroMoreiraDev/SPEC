package com.englishplatform.aitutor.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TutorInteractionRequest {

    @NotBlank(message = "A mensagem não pode estar vazia.")
    private String message;
}

