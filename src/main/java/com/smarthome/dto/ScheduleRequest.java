package com.smarthome.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;

public record ScheduleRequest(
        @NotNull(message = "Комната обязательна")
        @Schema(example = "1")
        Long roomId,

        @NotNull(message = "Режим обязателен")
        @Schema(example = "2")
        Long modeId,

        @NotNull(message = "Время обязательно")
        @JsonFormat(pattern = "HH:mm")
        @Schema(type = "string", example = "07:00")
        LocalTime time,

        @NotEmpty(message = "Выберите хотя бы один день")
        @Schema(example = "[\"MONDAY\", \"TUESDAY\", \"WEDNESDAY\", \"THURSDAY\", \"FRIDAY\"]")
        Set<DayOfWeek> days,

        @Schema(example = "true")
        boolean enabled
) {
}
