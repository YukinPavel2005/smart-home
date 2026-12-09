package com.smarthome.dto;

import java.time.LocalDateTime;

public record NotificationDto(long id, String type, String message, LocalDateTime createdAt) {
}
