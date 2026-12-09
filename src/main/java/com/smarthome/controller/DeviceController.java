package com.smarthome.controller;

import com.smarthome.dto.DeviceDataRequest;
import com.smarthome.dto.DeviceRequest;
import com.smarthome.dto.DeviceResponse;
import com.smarthome.service.DeviceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// устройства: CRUD, данные с устройств и график
@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;

    @GetMapping
    @PreAuthorize("hasAuthority('DEVICE:READ')")
    public List<DeviceResponse> getAll(@RequestParam(required = false) Long roomId) {
        return deviceService.findAll(roomId);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('DEVICE:READ')")
    public DeviceResponse getById(@PathVariable Long id) {
        return deviceService.findById(id);
    }

    // по заданию POST /api/devices: устройство присылает свои данные (тип, мощность, состояние) и добавляется в систему
    @PostMapping
    @PreAuthorize("hasAuthority('DEVICE:WRITE')")
    @ResponseStatus(HttpStatus.CREATED)
    public DeviceResponse create(@Valid @RequestBody DeviceRequest request) {
        return deviceService.create(request);
    }

    // текущие данные от уже добавленного устройства: включено ли и какая мощность
    @PostMapping("/{id}/data")
    @PreAuthorize("hasAuthority('DEVICE:WRITE')")
    public DeviceResponse receiveData(@PathVariable Long id, @Valid @RequestBody DeviceDataRequest data) {
        return deviceService.receiveData(id, data);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('DEVICE:WRITE')")
    public DeviceResponse update(@PathVariable Long id, @Valid @RequestBody DeviceRequest request) {
        return deviceService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('DEVICE:DELETE')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        deviceService.delete(id);
    }
}
