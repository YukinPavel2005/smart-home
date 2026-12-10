package com.smarthome.controller;

import com.smarthome.dto.ReadingRequest;
import com.smarthome.dto.ReadingResponse;
import com.smarthome.service.ReadingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// CRUD показаний устройств, права те же, что у устройств
@Tag(name = "Показания устройств", description = "История состояний, из неё строятся графики и отчёты")
@RestController
@RequestMapping("/api/readings")
@RequiredArgsConstructor
public class ReadingController {

    private final ReadingService readingService;

    @Operation(summary = "Все показания, можно отфильтровать по устройству")
    @GetMapping
    @PreAuthorize("hasAuthority('DEVICE:READ')")
    public List<ReadingResponse> getAll(@RequestParam(required = false) Long deviceId) {
        return readingService.findAll(deviceId);
    }

    @Operation(summary = "Показание по id")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('DEVICE:READ')")
    public ReadingResponse getById(@PathVariable Long id) {
        return readingService.findById(id);
    }

    @Operation(summary = "Добавить показание вручную")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('DEVICE:WRITE')")
    public ReadingResponse create(@Valid @RequestBody ReadingRequest request) {
        return readingService.create(request);
    }

    @Operation(summary = "Изменить показание")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('DEVICE:WRITE')")
    public ReadingResponse update(@PathVariable Long id, @Valid @RequestBody ReadingRequest request) {
        return readingService.update(id, request);
    }

    @Operation(summary = "Удалить показание")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('DEVICE:DELETE')")
    public void delete(@PathVariable Long id) {
        readingService.delete(id);
    }
}
