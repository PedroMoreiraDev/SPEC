package com.englishplatform.immersion.dto;

import com.englishplatform.student.domain.CefrLevel;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImmersionRequest {

    @NotBlank(message = "O tema de interesse é obrigatório.")
    private String topic;

    private CefrLevel targetCefr;
}

