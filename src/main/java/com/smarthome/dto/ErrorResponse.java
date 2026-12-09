package com.smarthome.dto;

import java.time.LocalDateTime;
import java.util.Map;

// так выглядит любая ошибка в ответе, errors заполняется только при ошибках валидации
public record ErrorResponse(LocalDateTime timestamp, int status, String message, Map<String, String> errors) {

    public ErrorResponse(int status, String message) {
        this(LocalDateTime.now(), status, message, null);
    }
}
