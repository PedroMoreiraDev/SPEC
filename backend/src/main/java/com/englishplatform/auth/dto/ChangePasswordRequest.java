package com.englishplatform.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChangePasswordRequest {

    @NotBlank(message = "Informe sua senha atual.")
    private String currentPassword;

    @NotBlank(message = "Informe a nova senha.")
    @Size(min = 8, max = 128, message = "A nova senha deve ter entre 8 e 128 caracteres.")
    private String newPassword;
}
