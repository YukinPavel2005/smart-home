package com.smarthome.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.Set;

public record RoleRequest(
        @NotBlank(message = "Название роли обязательно")
        @Pattern(regexp = "^[A-Z_]{2,50}$", message = "Название роли: заглавные латинские буквы и _")
        @Schema(example = "OPERATOR")
        String title,

        @Schema(example = "[1, 4, 7]")
        Set<Long> permissionIds
) {
}
