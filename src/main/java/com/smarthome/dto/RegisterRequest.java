package com.smarthome.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import com.smarthome.validation.StrongPassword;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Логин обязателен")
        @Size(min = 3, max = 50, message = "Логин от 3 до 50 символов")
        @Pattern(regexp = "^[a-zA-Z0-9_.]+$", message = "Логин: только латиница, цифры, точка и _")
        @Schema(example = "ivan")
        String username,

        @NotBlank(message = "Пароль обязателен")
        @StrongPassword
        @Schema(example = "ivan2026")
        String password
) {
}
