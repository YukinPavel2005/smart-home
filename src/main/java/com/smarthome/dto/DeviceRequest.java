package com.smarthome.dto;

import com.smarthome.entity.DeviceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

// что приходит при добавлении или изменении устройства, проверки через аннотации валидации
public record DeviceRequest(
        @NotBlank(message = "Название устройства обязательно")
        @Size(max = 100, message = "Название не длиннее 100 символов")
        String title,

        Long roomId,

        @NotNull(message = "Тип устройства обязателен")
        DeviceType type,

        @PositiveOrZero(message = "Мощность не может быть отрицательной")
        Double power,

        boolean active
) {
}
