package com.smarthome.dto;

import com.smarthome.entity.ModeType;

import java.util.List;

public record RoomStatusResponse(Long roomId, String location, ModeType mode, int activeDevices,
                                 int totalDevices, double totalPower, List<DeviceStatus> devices) {
}
