package com.smarthome.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDateTime;

public record ReadingRequest(
        @NotNull(message = "Нужно указать устройство")
        Long deviceId,

        @NotNull(message = "Мощность обязательна")
        @PositiveOrZero(message = "Мощность не может быть отрицательной")
        Double power,
        boolean active,

        @PastOrPresent(message = "Время показания не может быть в будущем")
        LocalDateTime createdAt
) {
}
