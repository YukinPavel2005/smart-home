package com.smarthome.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Логин обязателен")
        @Size(min = 3, max = 50, message = "Логин от 3 до 50 символов")
        @Pattern(regexp = "^[a-zA-Z0-9_.]+$", message = "Логин: только латиница, цифры, точка и _")
        String username,

        @NotBlank(message = "Пароль обязателен")
        @Size(min = 6, message = "Пароль не короче 6 символов")
        String password
) {
}
