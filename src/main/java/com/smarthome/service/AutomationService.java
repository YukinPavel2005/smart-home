package com.smarthome.service;

import com.smarthome.config.AutomationProperties;
import com.smarthome.entity.Device;
import com.smarthome.entity.DeviceReading;
import com.smarthome.entity.DeviceType;
import com.smarthome.entity.Room;
import com.smarthome.repository.DeviceReadingRepository;
import com.smarthome.repository.DeviceRepository;
import com.smarthome.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

// автоматический режим: смотрим на данные с устройств и сами выключаем то, что нужно
// 1) чайник, микроволновка и кофемашина выключаются, если работают дольше заданного времени
// 2) если в комнате превышен лимит мощности, выключаем самое мощное устройство (кроме света)
@Slf4j
@Service
@RequiredArgsConstructor
public class AutomationService {

    private final AutomationProperties properties;
    private final DeviceRepository deviceRepository;
    private final RoomRepository roomRepository;
    private final DeviceReadingRepository readingRepository;
    private final ReadingService readingService;
    private final NotificationService notificationService;

    // раз в 30 секунд проверяем всё сразу
    @Scheduled(fixedDelay = 30000, initialDelay = 30000)
    @Transactional
    public void checkAll() {
        checkAutoOff();
        for (Room room : roomRepository.findAll()) {
            checkPowerLimit(room);
        }
    }

    @Transactional
    public void checkAutoOff() {
        List<Device> devices = deviceRepository.findByActiveTrueAndTypeIn(
                new ArrayList<>(properties.getAutoOffMinutes().keySet()));
        for (Device device : devices) {
            int limit = properties.getAutoOffMinutes().get(device.getType());
            LocalDateTime since = activeSince(device);
            if (since == null) {
                continue;
            }
            long minutes = Duration.between(since, LocalDateTime.now()).toMinutes();
            if (minutes >= limit) {
                device.setActive(false);
                readingService.record(device, 0);
                log.info("Auto-off: device {} was active for {} min (limit {})", device.getId(), minutes, limit);
                notificationService.send("AUTO_OFF",
                        "Устройство «" + device.getTitle() + "» выключено автоматически, работало " + minutes + " мин");
            }
        }
    }

    // вызывается после любого изменения в комнате и по расписанию
    @Transactional
    public void checkPowerLimit(Room room) {
        double limit = properties.getRoomPowerLimit();
        double total = currentPower(room);
        while (total > limit) {
            Optional<Device> biggest = room.getDevices().stream()
                    .filter(Device::isActive)
                    .filter(d -> d.getType() != DeviceType.LIGHT)
                    .max(Comparator.comparingDouble(this::currentPower));
            if (biggest.isEmpty()) {
                return;
            }
            Device device = biggest.get();
            double before = total;
            device.setActive(false);
            readingService.record(device, 0);
            total = currentPower(room);
            log.info("Power limit in room {}: {} W > {} W, turned off device {}", room.getId(), before, limit, device.getId());
            notificationService.send("POWER_LIMIT",
                    "В комнате «" + room.getLocation() + "» превышен лимит " + Math.round(limit) + " Вт ("
                            + Math.round(before) + " Вт), выключено «" + device.getTitle() + "»");
        }
    }

    public double currentPower(Room room) {
        return room.getDevices().stream().mapToDouble(this::currentPower).sum();
    }

    private double currentPower(Device device) {
        if (!device.isActive()) {
            return 0;
        }
        return readingRepository.findFirstByDeviceIdOrderByCreatedAtDesc(device.getId())
                .map(DeviceReading::getPower)
                .orElse(device.getPower() != null ? device.getPower() : 0);
    }

    // с какого момента устройство включено: первое показание «включено» после последнего «выключено»
    private LocalDateTime activeSince(Device device) {
        Optional<DeviceReading> lastOff = readingRepository.findFirstByDeviceIdAndActiveFalseOrderByCreatedAtDesc(device.getId());
        Optional<DeviceReading> firstOn = lastOff.isPresent()
                ? readingRepository.findFirstByDeviceIdAndActiveTrueAndCreatedAtAfterOrderByCreatedAt(device.getId(), lastOff.get().getCreatedAt())
                : readingRepository.findFirstByDeviceIdAndActiveTrueOrderByCreatedAt(device.getId());
        return firstOn.map(DeviceReading::getCreatedAt).orElse(null);
    }
}
