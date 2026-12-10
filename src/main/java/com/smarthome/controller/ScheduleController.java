package com.smarthome.controller;

import com.smarthome.dto.ScheduleRequest;
import com.smarthome.dto.ScheduleResponse;
import com.smarthome.service.ScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// права те же, что у режимов: расписание это способ включать режим
@Tag(name = "Расписание", description = "Автоматическое включение режимов по времени и дням недели")
@RestController
@RequestMapping("/api/schedules")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;

    @Operation(summary = "Все расписания, у каждого время следующего запуска")
    @GetMapping
    @PreAuthorize("hasAuthority('MODE:READ')")
    public List<ScheduleResponse> getAll() {
        return scheduleService.findAll();
    }

    @Operation(summary = "Расписание по id")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('MODE:READ')")
    public ScheduleResponse getById(@PathVariable Long id) {
        return scheduleService.findById(id);
    }

    @Operation(summary = "Создать расписание")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('MODE:WRITE')")
    public ScheduleResponse create(@Valid @RequestBody ScheduleRequest request) {
        return scheduleService.create(request);
    }

    @Operation(summary = "Изменить расписание")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('MODE:WRITE')")
    public ScheduleResponse update(@PathVariable Long id, @Valid @RequestBody ScheduleRequest request) {
        return scheduleService.update(id, request);
    }

    @Operation(summary = "Удалить расписание")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('MODE:DELETE')")
    public void delete(@PathVariable Long id) {
        scheduleService.delete(id);
    }
}
