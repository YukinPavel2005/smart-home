package com.smarthome.dto;

import com.smarthome.entity.DeviceReading;

import java.time.LocalDateTime;

public record ReadingResponse(Long id, Long deviceId, Double power, boolean active, LocalDateTime createdAt) {

    public static ReadingResponse from(DeviceReading reading) {
        return new ReadingResponse(reading.getId(), reading.getDevice().getId(), reading.getPower(),
                reading.isActive(), reading.getCreatedAt());
    }
}
