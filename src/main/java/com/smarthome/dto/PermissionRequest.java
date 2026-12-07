package com.smarthome.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record PermissionRequest(
        @NotBlank(message = "Ресурс обязателен")
        @Pattern(regexp = "^[A-Z_]{2,50}$", message = "Ресурс: заглавные латинские буквы, например ROOM")
        String permission,

        @NotBlank(message = "Операция обязательна")
        @Pattern(regexp = "^(READ|WRITE|DELETE)$", message = "Операция: READ, WRITE или DELETE")
        String operation
) {
}
