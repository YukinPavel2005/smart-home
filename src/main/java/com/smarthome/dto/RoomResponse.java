package com.smarthome.dto;

import com.smarthome.entity.ModeType;
import com.smarthome.entity.Room;

import java.util.List;

public record RoomResponse(Long id, String location, Long managerId, String managerUsername,
                           Long modeId, ModeType modeType, List<DeviceResponse> devices) {

    public static RoomResponse from(Room room) {
        Long managerId = null;
        String managerUsername = null;
        if (room.getManager() != null) {
            managerId = room.getManager().getId();
            managerUsername = room.getManager().getUsername();
        }
        Long modeId = null;
        ModeType modeType = null;
        if (room.getMode() != null) {
            modeId = room.getMode().getId();
            modeType = room.getMode().getType();
        }
        List<DeviceResponse> devices = room.getDevices().stream().map(DeviceResponse::from).toList();
        return new RoomResponse(room.getId(), room.getLocation(), managerId, managerUsername, modeId, modeType, devices);
    }
}
