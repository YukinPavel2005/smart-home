package com.smarthome.dto;

import com.smarthome.entity.ModeType;
import com.smarthome.validation.UniqueDeviceTypes;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ModeRequest(
        @NotNull(message = "Тип режима обязателен")
        ModeType type,
        List<Long> deviceIds,

        @Valid
        @UniqueDeviceTypes
        List<DeviceTargetDTO> settings
) {
}
