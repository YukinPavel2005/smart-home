package com.smarthome.service;

import com.smarthome.dto.DeviceStatus;
import com.smarthome.dto.RoomRequest;
import com.smarthome.dto.RoomResponse;
import com.smarthome.dto.RoomStatusResponse;
import com.smarthome.entity.Device;
import com.smarthome.entity.DeviceReading;
import com.smarthome.entity.Mode;
import com.smarthome.entity.Room;
import com.smarthome.exception.NotFoundException;
import com.smarthome.repository.ScheduleRepository;
import com.smarthome.repository.DeviceReadingRepository;
import com.smarthome.repository.ModeRepository;
import com.smarthome.repository.RoomRepository;
import com.smarthome.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// логика комнат: CRUD, включение режима и статус устройств
@Slf4j
@Service
@RequiredArgsConstructor
public class RoomService {

    private final ScheduleRepository scheduleRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final ModeRepository modeRepository;
    private final DeviceReadingRepository readingRepository;
    private final ModeApplyService modeApplyService;

    @Transactional(readOnly = true)
    public List<RoomResponse> findAll() {
        return roomRepository.findAll(Sort.by("id")).stream().map(RoomResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public RoomResponse findById(Long id) {
        return RoomResponse.from(getRoom(id));
    }

    @Transactional
    public RoomResponse create(RoomRequest request) {
        Room room = new Room();
        fill(room, request);
        roomRepository.save(room);
        log.info("Created room id={} location={}", room.getId(), room.getLocation());
        return RoomResponse.from(room);
    }

    @Transactional
    public RoomResponse update(Long id, RoomRequest request) {
        Room room = getRoom(id);
        Long oldModeId = room.getMode() != null ? room.getMode().getId() : null;
        fill(room, request);
        if (room.getMode() != null && !Objects.equals(oldModeId, room.getMode().getId())) {
            modeApplyService.apply(room, room.getMode());
        }
        log.info("Updated room id={}", id);
        return RoomResponse.from(room);
    }

    @Transactional
    public RoomResponse setMode(Long roomId, Long modeId) {
        Room room = getRoom(roomId);
        Mode mode = modeRepository.findById(modeId)
                .orElseThrow(() -> new NotFoundException("режим", modeId));
        room.setMode(mode);
        modeApplyService.apply(room, mode);
        return RoomResponse.from(room);
    }

    @Transactional
    public void delete(Long id) {
        Room room = getRoom(id);
        scheduleRepository.deleteAll(scheduleRepository.findByRoomId(id));
        for (Device device : room.getDevices()) {
            device.setRoom(null);
        }
        roomRepository.delete(room);
        log.info("Deleted room id={}", id);
    }

    // GET /api/room/status - последнее состояние всех устройств комнаты
    @Transactional(readOnly = true)
    public RoomStatusResponse status(Long roomId) {
        Room room = getRoom(roomId);
        List<DeviceStatus> devices = new ArrayList<>();
        int active = 0;
        double totalPower = 0;
        for (Device device : room.getDevices()) {
            DeviceReading last = readingRepository.findFirstByDeviceIdOrderByCreatedAtDesc(device.getId()).orElse(null);
            double power = 0;
            if (device.isActive()) {
                active++;
                if (last != null && last.getPower() != null) {
                    power = last.getPower();
                } else if (device.getPower() != null) {
                    power = device.getPower();
                }
            }
            totalPower += power;
            devices.add(new DeviceStatus(device.getId(), device.getTitle(), device.getType(), device.isActive(),
                    power, last != null ? last.getCreatedAt() : null));
        }
        log.debug("Status of room {}: {} of {} devices active", roomId, active, devices.size());
        return new RoomStatusResponse(room.getId(), room.getLocation(),
                room.getMode() != null ? room.getMode().getType() : null,
                active, devices.size(), totalPower, devices);
    }

    public Room getRoom(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("комната", id));
    }

    private void fill(Room room, RoomRequest request) {
        room.setLocation(request.location());
        if (request.managerId() != null) {
            room.setManager(userRepository.findById(request.managerId())
                    .orElseThrow(() -> new NotFoundException("пользователь", request.managerId())));
        } else {
            room.setManager(null);
        }
        if (request.modeId() != null) {
            room.setMode(modeRepository.findById(request.modeId())
                    .orElseThrow(() -> new NotFoundException("режим", request.modeId())));
        } else {
            room.setMode(null);
        }
    }
}
