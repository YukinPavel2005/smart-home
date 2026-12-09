package com.smarthome.service;

import com.smarthome.dto.DeviceDataRequest;
import com.smarthome.dto.DeviceRequest;
import com.smarthome.dto.DeviceResponse;
import com.smarthome.entity.Device;
import com.smarthome.entity.Mode;
import com.smarthome.entity.Room;
import com.smarthome.exception.NotFoundException;
import com.smarthome.repository.DeviceReadingRepository;
import com.smarthome.repository.DeviceRepository;
import com.smarthome.repository.ModeRepository;
import com.smarthome.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// логика устройств: при каждом изменении пишем показание, шлём уведомление и проверяем лимит мощности
@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final RoomRepository roomRepository;
    private final ModeRepository modeRepository;
    private final DeviceReadingRepository readingRepository;
    private final ReadingService readingService;
    private final NotificationService notificationService;
    private final AutomationService automationService;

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
        readingService.record(device, nominal(device));
        log.info("Created device id={} type={}", device.getId(), device.getType());
        notificationService.send("DEVICE_ADDED", "Добавлено устройство «" + device.getTitle() + "»");
        return DeviceResponse.from(device);
    }

    @Transactional
    public DeviceResponse update(Long id, DeviceRequest request) {
        Device device = getDevice(id);
        boolean wasActive = device.isActive();
        fill(device, request);
        if (wasActive != device.isActive()) {
            readingService.record(device, nominal(device));
            notifyState(device);
            checkLimit(device);
        }
        log.info("Updated device id={}", id);
        return DeviceResponse.from(device);
    }

    // данные, которые присылает само устройство: состояние и текущая мощность
    @Transactional
    public DeviceResponse receiveData(Long id, DeviceDataRequest data) {
        Device device = getDevice(id);
        boolean wasActive = device.isActive();
        device.setActive(data.active());
        double power = data.power() != null ? data.power() : nominal(device);
        readingService.record(device, power);
        log.info("Data from device {}: active={}, power={}", id, data.active(), power);
        if (wasActive != device.isActive()) {
            notifyState(device);
        }
        checkLimit(device);
        return DeviceResponse.from(device);
    }

    @Transactional
    public void delete(Long id) {
        Device device = getDevice(id);
        for (Mode mode : modeRepository.findByDevicesId(id)) {
            mode.getDevices().remove(device);
        }
        readingRepository.deleteAllByDeviceId(id);
        deviceRepository.delete(device);
        log.info("Deleted device id={}", id);
    }

    public Device getDevice(Long id) {
        return deviceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("устройство", id));
    }

    private void notifyState(Device device) {
        String state = device.isActive() ? "включено" : "выключено";
        notificationService.send("DEVICE_STATE", "Устройство «" + device.getTitle() + "» " + state);
    }

    // если в комнате теперь слишком большая мощность, автоматика что-нибудь выключит
    private void checkLimit(Device device) {
        if (device.getRoom() != null) {
            automationService.checkPowerLimit(device.getRoom());
        }
    }

    private double nominal(Device device) {
        return device.getPower() != null ? device.getPower() : 0;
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
