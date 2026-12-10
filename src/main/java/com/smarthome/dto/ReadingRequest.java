package com.smarthome.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDateTime;

public record ReadingRequest(
        @NotNull(message = "Нужно указать устройство")
        @Schema(example = "1")
        Long deviceId,

        @NotNull(message = "Мощность обязательна")
        @PositiveOrZero(message = "Мощность не может быть отрицательной")
        @Schema(example = "45")
        Double power,

        @Schema(example = "true")
        boolean active,

        @PastOrPresent(message = "Время показания не может быть в будущем")
        LocalDateTime createdAt
) {
}
