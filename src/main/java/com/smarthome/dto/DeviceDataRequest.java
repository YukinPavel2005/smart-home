package com.smarthome.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

// то, что присылает само устройство: включено ли и сколько сейчас потребляет
public record DeviceDataRequest(
        @NotNull(message = "Нужно указать, включено ли устройство")
        @Schema(example = "true")
        Boolean active,

        @PositiveOrZero(message = "Мощность не может быть отрицательной")
        @Schema(example = "1800")
        Double power
) {
}
