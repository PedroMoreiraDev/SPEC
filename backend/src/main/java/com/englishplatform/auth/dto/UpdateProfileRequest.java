package com.englishplatform.auth.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProfileRequest {

    @NotBlank(message = "Informe o seu nome completo.")
    @Size(min = 2, max = 150, message = "O nome deve ter entre 2 e 150 caracteres.")
    private String fullName;

    @Min(value = 5, message = "A meta diária mínima é de 5 minutos.")
    @Max(value = 240, message = "A meta diária máxima é de 240 minutos.")
    private int dailyGoalMinutes;
}
