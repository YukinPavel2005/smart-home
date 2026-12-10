package com.smarthome.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record PermissionRequest(
        @NotBlank(message = "Ресурс обязателен")
        @Pattern(regexp = "^[A-Z_]{2,50}$", message = "Ресурс: заглавные латинские буквы, например ROOM")
        @Schema(example = "ROOM")
        String permission,

        @NotBlank(message = "Операция обязательна")
        @Pattern(regexp = "^(READ|WRITE|DELETE)$", message = "Операция: READ, WRITE или DELETE")
        @Schema(example = "READ")
        String operation
) {
}
