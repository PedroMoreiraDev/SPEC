package com.englishplatform.student.dto;

import com.englishplatform.student.domain.CefrLevel;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCefrLevelRequest {

    @NotNull(message = "O nível CEFR é obrigatório.")
    private CefrLevel cefrLevel;

    private Integer score;
}
