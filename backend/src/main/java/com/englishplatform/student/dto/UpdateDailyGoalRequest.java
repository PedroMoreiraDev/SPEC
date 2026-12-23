package com.englishplatform.student.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateDailyGoalRequest {

    @Min(value = 5, message = "A meta diária mínima é de 5 minutos.")
    @Max(value = 180, message = "A meta diária máxima é de 180 minutos.")
    private int dailyGoalMinutes;
}

