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

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROOM:DELETE')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        roomService.delete(id);
    }
}
