package com.smarthome.controller;

import com.smarthome.dto.ScheduleRequest;
import com.smarthome.dto.ScheduleResponse;
import com.smarthome.service.ScheduleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// права те же, что у режимов: расписание это способ включать режим
@RestController
@RequestMapping("/api/schedules")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;

    @GetMapping
    @PreAuthorize("hasAuthority('MODE:READ')")
    public List<ScheduleResponse> getAll() {
        return scheduleService.findAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('MODE:READ')")
    public ScheduleResponse getById(@PathVariable Long id) {
        return scheduleService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('MODE:WRITE')")
    public ScheduleResponse create(@Valid @RequestBody ScheduleRequest request) {
        return scheduleService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('MODE:WRITE')")
    public ScheduleResponse update(@PathVariable Long id, @Valid @RequestBody ScheduleRequest request) {
        return scheduleService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('MODE:DELETE')")
    public void delete(@PathVariable Long id) {
        scheduleService.delete(id);
    }
}
