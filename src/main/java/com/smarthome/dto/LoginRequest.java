package com.smarthome.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Логин обязателен")
        @Schema(example = "admin")
        String username,

        @NotBlank(message = "Пароль обязателен")
        @Schema(example = "admin123")
        String password
) {
}
