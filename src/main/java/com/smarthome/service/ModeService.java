package com.smarthome.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.smarthome.dto.DeviceTargetDTO;
import com.smarthome.dto.ModeImportResult;
import com.smarthome.dto.ModeRequest;
import com.smarthome.dto.ModeResponse;
import com.smarthome.dto.ModesYaml;
import com.smarthome.entity.Device;
import com.smarthome.entity.DeviceType;
import com.smarthome.entity.Mode;
import com.smarthome.entity.ModeSetting;
import com.smarthome.entity.ModeType;
import com.smarthome.entity.Room;
import com.smarthome.exception.AlreadyExistsException;
import com.smarthome.exception.FileImportException;
import com.smarthome.exception.NotFoundException;
import com.smarthome.repository.ScheduleRepository;
import com.smarthome.repository.DeviceRepository;
import com.smarthome.repository.ModeRepository;
import com.smarthome.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// логика режимов: CRUD, настройки и импорт из yaml
@Slf4j
@Service
@RequiredArgsConstructor
public class ModeService {

    private final ScheduleRepository scheduleRepository;
    private final ModeRepository modeRepository;
    private final DeviceRepository deviceRepository;
    private final RoomRepository roomRepository;
    private final ModeApplyService modeApplyService;
    private final NotificationService notificationService;

    private final ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory());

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
        Mode mode = getMode(id);
        modeRepository.findByType(request.type())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new AlreadyExistsException("Режим " + request.type() + " уже есть");
                });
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
        scheduleRepository.deleteAll(scheduleRepository.findByModeId(id));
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
        for (Room room : roomRepository.findByModeId(id)) {
            modeApplyService.apply(room, mode);
        }
        return ModeResponse.from(mode);
    }

    // yaml читаем через Jackson, режим ищем по типу: есть, обновляем, нет, создаём
    @Transactional
    public ModeImportResult importYaml(InputStream input) {
        ModesYaml file;
        try {
            file = yamlMapper.readValue(input, ModesYaml.class);
        } catch (IOException e) {
            log.warn("Can not parse yaml: {}", e.getMessage());
            String reason = e instanceof JsonProcessingException json ? json.getOriginalMessage() : e.getMessage();
            throw new FileImportException("Не удалось прочитать yaml: " + reason, e);
        }
        if (file == null || file.getModes() == null || file.getModes().isEmpty()) {
            throw new FileImportException("В файле нет режимов (ожидается список modes)");
        }

        int created = 0;
        int updated = 0;
        List<ModeResponse> result = new ArrayList<>();
        for (ModesYaml.ModeItem item : file.getModes()) {
            ModeType type = parseEnum(ModeType.class, item.getType(), "режима");
            List<ModeSetting> settings = new ArrayList<>();
            for (Map.Entry<String, Double> entry : item.getSettings().entrySet()) {
                DeviceType deviceType = parseEnum(DeviceType.class, entry.getKey(), "устройства");
                Double value = entry.getValue();
                if (value == null || value < 0 || value > 100) {
                    throw new FileImportException("Режим " + item.getType() + ": значение для "
                            + entry.getKey() + " должно быть от 0 до 100");
                }
                settings.add(new ModeSetting(deviceType, value));
            }

            Mode mode = modeRepository.findByType(type).orElse(null);
            if (mode == null) {
                mode = new Mode();
                mode.setType(type);
                created++;
            } else {
                updated++;
            }
            mode.setSettings(settings);
            modeRepository.save(mode);
            result.add(ModeResponse.from(mode));
        }
        log.info("Imported modes from yaml: created={}, updated={}", created, updated);
        notificationService.send("MODES_IMPORTED",
                "Режимы загружены из yaml: добавлено " + created + ", обновлено " + updated);
        return new ModeImportResult(created, updated, result);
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

    private <E extends Enum<E>> E parseEnum(Class<E> enumClass, String value, String what) {
        if (value == null) {
            throw new FileImportException("Не указан тип " + what);
        }
        try {
            return Enum.valueOf(enumClass, value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new FileImportException("Неизвестный тип " + what + ": " + value);
        }
    }
}
