package com.smarthome.service;

import com.smarthome.dto.DeviceRequest;
import com.smarthome.dto.DeviceResponse;
import com.smarthome.entity.Device;
import com.smarthome.entity.Mode;
import com.smarthome.entity.Room;
import com.smarthome.exception.NotFoundException;
import com.smarthome.repository.DeviceRepository;
import com.smarthome.repository.ModeRepository;
import com.smarthome.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final RoomRepository roomRepository;
    private final ModeRepository modeRepository;

    @Transactional(readOnly = true)
    public List<DeviceResponse> findAll(Long roomId) {
        List<Device> devices = roomId == null ? deviceRepository.findAll(Sort.by("id")) : deviceRepository.findByRoomIdOrderById(roomId);
        return devices.stream().map(DeviceResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public DeviceResponse findById(Long id) {
        return DeviceResponse.from(getDevice(id));
    }

    @Transactional
    public DeviceResponse create(DeviceRequest request) {
        Device device = new Device();
        fill(device, request);
        deviceRepository.save(device);
        log.info("Created device id={} type={}", device.getId(), device.getType());
        return DeviceResponse.from(device);
    }

    @Transactional
    public DeviceResponse update(Long id, DeviceRequest request) {
        Device device = getDevice(id);
        fill(device, request);
        log.info("Updated device id={}", id);
        return DeviceResponse.from(device);
    }

    @Transactional
    public void delete(Long id) {
        Device device = getDevice(id);
        for (Mode mode : modeRepository.findByDevicesId(id)) {
            mode.getDevices().remove(device);
        }
        deviceRepository.delete(device);
        log.info("Deleted device id={}", id);
    }

    public Device getDevice(Long id) {
        return deviceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("устройство", id));
    }

    private void fill(Device device, DeviceRequest request) {
        device.setTitle(request.title());
        device.setType(request.type());
        device.setPower(request.power());
        device.setActive(request.active());
        Room room = null;
        if (request.roomId() != null) {
            room = roomRepository.findById(request.roomId())
                    .orElseThrow(() -> new NotFoundException("комната", request.roomId()));
        }
        device.setRoom(room);
    }
}
