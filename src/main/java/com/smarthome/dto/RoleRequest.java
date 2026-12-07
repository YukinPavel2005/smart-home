package com.smarthome.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.Set;

public record RoleRequest(
        @NotBlank(message = "Название роли обязательно")
        @Pattern(regexp = "^[A-Z_]{2,50}$", message = "Название роли: заглавные латинские буквы и _")
        String title,
        Set<Long> permissionIds
) {
}
