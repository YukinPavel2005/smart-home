package com.smarthome.dto;

import com.smarthome.entity.Mode;
import com.smarthome.entity.ModeType;

import java.util.List;

public record ModeResponse(Long id, ModeType type, List<DeviceResponse> devices, List<DeviceTargetDTO> settings) {

    public static ModeResponse from(Mode mode) {
        List<DeviceTargetDTO> settings = mode.getSettings().stream()
                .map(s -> new DeviceTargetDTO(s.getDeviceType(), s.getValue()))
                .toList();
        return new ModeResponse(mode.getId(), mode.getType(),
                mode.getDevices().stream().map(DeviceResponse::from).toList(), settings);
    }
}
