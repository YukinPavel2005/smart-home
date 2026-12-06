package com.smarthome.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RoomRequest(
        @NotBlank(message = "Расположение комнаты обязательно")
        @Size(max = 100, message = "Расположение не длиннее 100 символов")
        String location,

        Long managerId,

        Long modeId
) {
}
