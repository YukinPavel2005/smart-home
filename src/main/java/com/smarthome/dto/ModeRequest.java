package com.smarthome.dto;

import com.smarthome.entity.ModeType;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ModeRequest(
        @NotNull(message = "Тип режима обязателен")
        ModeType type,

        List<Long> deviceIds
) {
}
