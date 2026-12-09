package com.smarthome.service;

import com.smarthome.dto.ReadingRequest;
import com.smarthome.dto.ReadingResponse;
import com.smarthome.entity.Device;
import com.smarthome.entity.DeviceReading;
import com.smarthome.exception.NotFoundException;
import com.smarthome.repository.DeviceReadingRepository;
import com.smarthome.repository.DeviceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

// показания устройств: CRUD и запись нового показания
@Slf4j
@Service
@RequiredArgsConstructor
public class ReadingService {

    private final DeviceReadingRepository readingRepository;
    private final DeviceRepository deviceRepository;

    @Transactional(readOnly = true)
    public List<ReadingResponse> findAll(Long deviceId) {
        if (deviceId != null && !deviceRepository.existsById(deviceId)) {
            throw new NotFoundException("устройство", deviceId);
        }
        List<DeviceReading> readings = deviceId == null
                ? readingRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))
                : readingRepository.findByDeviceIdOrderByCreatedAtDesc(deviceId);
        return readings.stream().map(ReadingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ReadingResponse findById(Long id) {
        return ReadingResponse.from(getReading(id));
    }

    @Transactional
    public ReadingResponse create(ReadingRequest request) {
        DeviceReading reading = new DeviceReading();
        fill(reading, request);
        readingRepository.save(reading);
        log.info("Created reading id={} for device {}", reading.getId(), request.deviceId());
        return ReadingResponse.from(reading);
    }

    @Transactional
    public ReadingResponse update(Long id, ReadingRequest request) {
        DeviceReading reading = getReading(id);
        fill(reading, request);
        log.info("Updated reading id={}", id);
        return ReadingResponse.from(reading);
    }

    @Transactional
    public void delete(Long id) {
        readingRepository.delete(getReading(id));
        log.info("Deleted reading id={}", id);
    }

    // записать текущее состояние устройства, вызывается при любом его изменении
    @Transactional
    public void record(Device device, double power) {
        DeviceReading reading = new DeviceReading();
        reading.setDevice(device);
        reading.setActive(device.isActive());
        reading.setPower(device.isActive() ? power : 0.0);
        reading.setCreatedAt(LocalDateTime.now());
        readingRepository.save(reading);
        log.debug("Recorded reading for device {}: active={}, power={}", device.getId(), reading.isActive(), reading.getPower());
    }

    private DeviceReading getReading(Long id) {
        return readingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("показание", id));
    }

    private void fill(DeviceReading reading, ReadingRequest request) {
        Device device = deviceRepository.findById(request.deviceId())
                .orElseThrow(() -> new NotFoundException("устройство", request.deviceId()));
        reading.setDevice(device);
        reading.setPower(request.power());
        reading.setActive(request.active());
        reading.setCreatedAt(request.createdAt() != null ? request.createdAt() : LocalDateTime.now());
    }
}
