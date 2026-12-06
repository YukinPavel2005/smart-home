package com.smarthome.dto;

import com.smarthome.entity.Device;
import com.smarthome.entity.DeviceType;

public record DeviceResponse(Long id, String title, Long roomId, DeviceType type, Double power, boolean active) {

    public static DeviceResponse from(Device device) {
        Long roomId = device.getRoom() != null ? device.getRoom().getId() : null;
        return new DeviceResponse(device.getId(), device.getTitle(), roomId,
                device.getType(), device.getPower(), device.isActive());
    }
}
