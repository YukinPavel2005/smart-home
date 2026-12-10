package com.smarthome.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RoomRequest(
        @NotBlank(message = "Расположение комнаты обязательно")
        @Size(max = 100, message = "Расположение не длиннее 100 символов")
        @Schema(example = "Кухня-гостиная")
        String location,

        @Schema(example = "2")
        Long managerId,

        @Schema(example = "1")
        Long modeId
) {
}
