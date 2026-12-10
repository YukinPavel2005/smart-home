package com.smarthome.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import com.smarthome.entity.DeviceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

// что приходит при добавлении или изменении устройства, проверки через аннотации валидации
public record DeviceRequest(
        @NotBlank(message = "Название устройства обязательно")
        @Size(max = 100, message = "Название не длиннее 100 символов")
        @Schema(example = "Чайник")
        String title,

        @Schema(example = "1")
        Long roomId,

        @NotNull(message = "Тип устройства обязателен")
        @Schema(example = "KETTLE")
        DeviceType type,

        @PositiveOrZero(message = "Мощность не может быть отрицательной")
        @Schema(example = "2200")
        Double power,

        @Schema(example = "false")
        boolean active
) {
}
