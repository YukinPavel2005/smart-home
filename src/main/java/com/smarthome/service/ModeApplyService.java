package com.smarthome.service;

import com.smarthome.entity.Device;
import com.smarthome.entity.Mode;
import com.smarthome.entity.ModeSetting;
import com.smarthome.entity.Room;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

// включение режима в комнате: каждому устройству ставим уровень из настроек режима по его типу
@Slf4j
@Service
@RequiredArgsConstructor
public class ModeApplyService {

    private final ReadingService readingService;
    private final NotificationService notificationService;
    private final AutomationService automationService;

    @Transactional
    public int apply(Room room, Mode mode) {
        int changed = 0;
        for (Device device : room.getDevices()) {
            // если у режима задан список устройств, трогаем только их
            if (!mode.getDevices().isEmpty() && !mode.getDevices().contains(device)) {
                continue;
            }
            Optional<ModeSetting> setting = mode.getSettings().stream()
                    .filter(s -> s.getDeviceType() == device.getType())
                    .findFirst();
            if (setting.isEmpty()) {
                continue;
            }
            double level = setting.get().getValue();
            double nominal = device.getPower() != null ? device.getPower() : 0;
            device.setActive(level > 0);
            readingService.record(device, nominal * level / 100.0);
            changed++;
        }
        log.info("Mode {} applied to room {}, changed {} devices", mode.getType(), room.getId(), changed);
        notificationService.send("MODE_APPLIED",
                "В комнате «" + room.getLocation() + "» включён режим " + mode.getType() + ", изменено устройств: " + changed);
        automationService.checkPowerLimit(room);
        return changed;
    }
}
