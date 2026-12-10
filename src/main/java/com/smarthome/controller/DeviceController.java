package com.smarthome.controller;

import com.smarthome.dto.DeviceDataRequest;
import com.smarthome.dto.DeviceRequest;
import com.smarthome.dto.DeviceResponse;
import com.smarthome.service.ChartService;
import com.smarthome.service.DeviceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// устройства: CRUD, данные с устройств и график
@Tag(name = "Устройства", description = "Свет, кофемашина, колонки, чайник, микроволновка")
@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;
    private final ChartService chartService;

    @Operation(summary = "Все устройства, можно отфильтровать по комнате")
    @GetMapping
    @PreAuthorize("hasAuthority('DEVICE:READ')")
    public List<DeviceResponse> getAll(@RequestParam(required = false) Long roomId) {
        return deviceService.findAll(roomId);
    }

    @Operation(summary = "Устройство по id")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('DEVICE:READ')")
    public DeviceResponse getById(@PathVariable Long id) {
        return deviceService.findById(id);
    }

    // по заданию POST /api/devices: устройство присылает свои данные (тип, мощность, состояние) и добавляется в систему
    @Operation(summary = "Данные с устройства: регистрация устройства с его параметрами")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('DEVICE:WRITE')")
    public DeviceResponse create(@Valid @RequestBody DeviceRequest request) {
        return deviceService.create(request);
    }

    // текущие данные от уже добавленного устройства: включено ли и какая мощность
    @Operation(summary = "Текущие показания устройства: включено ли и сколько потребляет")
    @PostMapping("/{id}/data")
    @PreAuthorize("hasAuthority('DEVICE:WRITE')")
    public DeviceResponse receiveData(@PathVariable Long id, @Valid @RequestBody DeviceDataRequest data) {
        return deviceService.receiveData(id, data);
    }

    @Operation(summary = "Изменить устройство (в том числе включить или выключить вручную)")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('DEVICE:WRITE')")
    public DeviceResponse update(@PathVariable Long id, @Valid @RequestBody DeviceRequest request) {
        return deviceService.update(id, request);
    }

    // график мощности устройства за последние hours часов, картинка PNG
    @Operation(summary = "График мощности устройства (PNG)")
    @GetMapping(value = "/{id}/chart", produces = MediaType.IMAGE_PNG_VALUE)
    @PreAuthorize("hasAuthority('DEVICE:READ')")
    public byte[] chart(@PathVariable Long id,
                        @RequestParam(defaultValue = "24") @Min(value = 1, message = "Минимум 1 час")
                        @Max(value = 720, message = "Максимум 720 часов (30 дней)") int hours) {
        return chartService.deviceChart(id, hours);
    }

    @Operation(summary = "Удалить устройство")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('DEVICE:DELETE')")
    public void delete(@PathVariable Long id) {
        deviceService.delete(id);
    }
}
