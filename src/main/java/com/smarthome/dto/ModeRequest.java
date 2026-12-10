package com.smarthome.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import com.smarthome.entity.ModeType;
import com.smarthome.validation.UniqueDeviceTypes;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ModeRequest(
        @NotNull(message = "Тип режима обязателен")
        @Schema(example = "DINNER")
        ModeType type,

        @Schema(example = "[]")
        List<Long> deviceIds,

        @Valid
        @UniqueDeviceTypes
        List<DeviceTargetDTO> settings
) {
}
