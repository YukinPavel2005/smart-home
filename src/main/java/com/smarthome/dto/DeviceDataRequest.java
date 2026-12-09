package com.smarthome.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

// то, что присылает само устройство: включено ли и сколько сейчас потребляет
public record DeviceDataRequest(
        @NotNull(message = "Нужно указать, включено ли устройство")
        Boolean active,

        @PositiveOrZero(message = "Мощность не может быть отрицательной")
        Double power
) {
}
