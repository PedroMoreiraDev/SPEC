package com.englishplatform.student.dto;

import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LogStudyTimeRequest {

    @Min(value = 1, message = "Os minutos estudados devem ser no mínimo 1.")
    private int minutes;

    private String activity;
}

