package com.smarthome.controller;

import com.smarthome.dto.ReadingRequest;
import com.smarthome.dto.ReadingResponse;
import com.smarthome.service.ReadingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
// CRUD показаний устройств, права те же, что у устройств
@RestController
@RequestMapping("/api/readings")
@RequiredArgsConstructor
public class ReadingController {

    private final ReadingService readingService;
    @GetMapping
    @PreAuthorize("hasAuthority('DEVICE:READ')")
    public List<ReadingResponse> getAll(@RequestParam(required = false) Long deviceId) {
        return readingService.findAll(deviceId);
    }
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('DEVICE:READ')")
    public ReadingResponse getById(@PathVariable Long id) {
        return readingService.findById(id);
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('DEVICE:WRITE')")
    public ReadingResponse create(@Valid @RequestBody ReadingRequest request) {
        return readingService.create(request);
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('DEVICE:WRITE')")
    public ReadingResponse update(@PathVariable Long id, @Valid @RequestBody ReadingRequest request) {
        return readingService.update(id, request);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('DEVICE:DELETE')")
    public void delete(@PathVariable Long id) {
        readingService.delete(id);
    }
}
