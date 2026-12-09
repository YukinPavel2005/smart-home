package com.smarthome.service;

import com.smarthome.dto.DeviceTargetDTO;
import com.smarthome.dto.ModeRequest;
import com.smarthome.dto.ModeResponse;
import com.smarthome.entity.Device;
import com.smarthome.entity.Mode;
import com.smarthome.entity.ModeSetting;
import com.smarthome.entity.Room;
import com.smarthome.exception.AlreadyExistsException;
import com.smarthome.exception.NotFoundException;
import com.smarthome.repository.DeviceRepository;
import com.smarthome.repository.ModeRepository;
import com.smarthome.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

// логика режимов: CRUD, настройки и импорт из yaml
@Slf4j
@Service
@RequiredArgsConstructor
public class ModeService {

    private final ModeRepository modeRepository;
    private final DeviceRepository deviceRepository;
    private final RoomRepository roomRepository;
    private final NotificationService notificationService;
    private final ModeApplyService modeApplyService;

    @Transactional(readOnly = true)
    public List<ModeResponse> findAll() {
        return modeRepository.findAll(Sort.by("id")).stream().map(ModeResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ModeResponse findById(Long id) {
        return ModeResponse.from(getMode(id));
    }

    @Transactional
    public ModeResponse create(ModeRequest request) {
        if (modeRepository.existsByType(request.type())) {
            throw new AlreadyExistsException("Режим " + request.type() + " уже есть");
        }
        Mode mode = new Mode();
        mode.setType(request.type());
        mode.setDevices(loadDevices(request.deviceIds()));
        mode.setSettings(toSettings(request.settings()));
        modeRepository.save(mode);
        log.info("Created mode id={} type={}", mode.getId(), mode.getType());
        return ModeResponse.from(mode);
    }

    @Transactional
    public ModeResponse update(Long id, ModeRequest request) {
        modeRepository.findByType(request.type())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new AlreadyExistsException("Режим " + request.type() + " уже есть");
                });
        Mode mode = getMode(id);
        mode.setType(request.type());
        mode.setDevices(loadDevices(request.deviceIds()));
        if (request.settings() != null) {
            mode.setSettings(toSettings(request.settings()));
        }
        log.info("Updated mode id={}", id);
        return ModeResponse.from(mode);
    }

    @Transactional
    public void delete(Long id) {
        Mode mode = getMode(id);
        for (Room room : roomRepository.findByModeId(id)) {
            room.setMode(null);
        }
        modeRepository.delete(mode);
        log.info("Deleted mode id={}", id);
    }

    // PUT /api/mode/{id}/settings - новые настройки и сразу применяем их в комнатах, где режим включён
    @Transactional
    public ModeResponse updateSettings(Long id, List<DeviceTargetDTO> targets) {
        Mode mode = getMode(id);
        mode.setSettings(toSettings(targets));
        log.info("Settings of mode {} changed: {}", mode.getType(), targets);
        notificationService.send("MODE_SETTINGS", "Изменены настройки режима " + mode.getType());
        // если режим уже включён в комнатах, сразу применяем новые настройки
        for (Room room : roomRepository.findByModeId(id)) {
            modeApplyService.apply(room, mode);
        }
        return ModeResponse.from(mode);
    }

    public Mode getMode(Long id) {
        return modeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("режим", id));
    }

    private List<Device> loadDevices(List<Long> ids) {
        List<Device> devices = new ArrayList<>();
        if (ids == null) {
            return devices;
        }
        for (Long deviceId : ids) {
            devices.add(deviceRepository.findById(deviceId)
                    .orElseThrow(() -> new NotFoundException("устройство", deviceId)));
        }
        return devices;
    }

    private List<ModeSetting> toSettings(List<DeviceTargetDTO> targets) {
        List<ModeSetting> settings = new ArrayList<>();
        if (targets != null) {
            for (DeviceTargetDTO target : targets) {
                settings.add(new ModeSetting(target.getDeviceType(), target.getValue()));
            }
        }
        return settings;
    }
}
