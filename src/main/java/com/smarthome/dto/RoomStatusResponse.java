package com.smarthome.dto;

import com.smarthome.entity.ModeType;

import java.util.List;

// ответ на GET /api/room/status: комната, режим, сколько включено и общая мощность
public record RoomStatusResponse(Long roomId, String location, ModeType mode, int activeDevices,
                                 int totalDevices, double totalPower, List<DeviceStatus> devices) {
}
