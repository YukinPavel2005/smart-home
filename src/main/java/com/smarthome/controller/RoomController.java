package com.smarthome.controller;

import com.smarthome.dto.RoomRequest;
import com.smarthome.dto.RoomResponse;
import com.smarthome.dto.RoomStatusResponse;
import com.smarthome.service.RoomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// комнаты: CRUD, статус устройств, включение режима, график и расход энергии
// @PreAuthorize у каждого метода: если у пользователя нет нужного права, будет 403
@RestController
@RequestMapping("/api/room")
@RequiredArgsConstructor
public class RoomController {

    private final RoomService roomService;

    @GetMapping
    @PreAuthorize("hasAuthority('ROOM:READ')")
    public List<RoomResponse> getAll() {
        return roomService.findAll();
    }

    // по заданию: GET /api/room/status?roomId=1, последнее состояние устройств комнаты
    @GetMapping("/status")
    @PreAuthorize("hasAuthority('ROOM:READ')")
    public RoomStatusResponse status(@RequestParam Long roomId) {
        return roomService.status(roomId);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROOM:READ')")
    public RoomResponse getById(@PathVariable Long id) {
        return roomService.findById(id);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROOM:WRITE')")
    @ResponseStatus(HttpStatus.CREATED)
    public RoomResponse create(@Valid @RequestBody RoomRequest request) {
        return roomService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROOM:WRITE')")
    public RoomResponse update(@PathVariable Long id, @Valid @RequestBody RoomRequest request) {
        return roomService.update(id, request);
    }

    // включить режим в комнате, устройства сразу получают уровни из настроек режима
    @PutMapping("/{id}/mode/{modeId}")
    @PreAuthorize("hasAuthority('ROOM:WRITE')")
    public RoomResponse setMode(@PathVariable Long id, @PathVariable Long modeId) {
        return roomService.setMode(id, modeId);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROOM:DELETE')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        roomService.delete(id);
    }
}
