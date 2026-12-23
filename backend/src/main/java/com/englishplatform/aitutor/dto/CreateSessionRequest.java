package com.englishplatform.aitutor.dto;

import com.englishplatform.aitutor.domain.ScenarioType;
import com.englishplatform.student.domain.CefrLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSessionRequest {

    @NotNull(message = "O tipo de cenário é obrigatório.")
    private ScenarioType scenarioType;

    @NotBlank(message = "O tópico é obrigatório.")
    private String topic;

    private CefrLevel targetCefr;
}

