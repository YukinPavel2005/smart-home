package com.smarthome.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;

public record ScheduleRequest(
        @NotNull(message = "Комната обязательна")
        Long roomId,

        @NotNull(message = "Режим обязателен")
        Long modeId,

        @NotNull(message = "Время обязательно")
        @JsonFormat(pattern = "HH:mm")
        LocalTime time,

        @NotEmpty(message = "Выберите хотя бы один день")
        Set<DayOfWeek> days,

        boolean enabled
) {
}
