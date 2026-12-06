package com.smarthome.service;

import com.smarthome.dto.RoomRequest;
import com.smarthome.dto.RoomResponse;
import com.smarthome.entity.Device;
import com.smarthome.entity.Room;
import com.smarthome.exception.NotFoundException;
import com.smarthome.repository.ModeRepository;
import com.smarthome.repository.RoomRepository;
import com.smarthome.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final ModeRepository modeRepository;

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
        fill(room, request);
        log.info("Updated room id={}", id);
        return RoomResponse.from(room);
    }

    @Transactional
    public void delete(Long id) {
        Room room = getRoom(id);
        for (Device device : room.getDevices()) {
            device.setRoom(null);
        }
        roomRepository.delete(room);
        log.info("Deleted room id={}", id);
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
