package com.smarthome.dto;

import com.smarthome.entity.Mode;
import com.smarthome.entity.ModeType;

import java.util.List;

public record ModeResponse(Long id, ModeType type, List<DeviceResponse> devices) {

    public static ModeResponse from(Mode mode) {
        return new ModeResponse(mode.getId(), mode.getType(),
                mode.getDevices().stream().map(DeviceResponse::from).toList());
    }
}
