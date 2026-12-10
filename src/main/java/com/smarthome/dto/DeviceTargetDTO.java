package com.smarthome.dto;

import com.smarthome.entity.DeviceType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeviceTargetDTO {

    @NotNull(message = "Тип устройства обязателен")
    @Schema(example = "LIGHT")
    private DeviceType deviceType;

    // уровень в процентах: 0 - выключить, 100 - на полную
    @NotNull(message = "Значение обязательно")
    @DecimalMin(value = "0", message = "Значение не меньше 0")
    @DecimalMax(value = "100", message = "Значение не больше 100")
    @Schema(example = "40")
    private Double value;
}
