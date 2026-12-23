package com.englishplatform.auth.dto;

import com.englishplatform.student.domain.CefrLevel;
import jakarta.validation.constraints.Email;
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
public class RegisterRequest {

    @NotBlank(message = "O e-mail é obrigatório.")
    @Email(message = "Forneça um endereço de e-mail válido.")
    private String email;

    @NotBlank(message = "A senha é obrigatória.")
    @Size(min = 8, max = 100, message = "A senha deve conter no mínimo 8 caracteres.")
    private String password;

    @NotBlank(message = "O nome completo é obrigatório.")
    @Size(min = 2, max = 150, message = "O nome deve conter entre 2 e 150 caracteres.")
    private String fullName;

    @Builder.Default
    private int dailyGoalMinutes = 30;

    @Builder.Default
    private CefrLevel initialCefrLevel = CefrLevel.A1;
}

