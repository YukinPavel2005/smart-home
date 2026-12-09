package com.smarthome.dto;

import com.smarthome.entity.DeviceType;

import java.time.LocalDateTime;

public record DeviceStatus(Long id, String title, DeviceType type, boolean active,
                           Double currentPower, LocalDateTime updatedAt) {
}
