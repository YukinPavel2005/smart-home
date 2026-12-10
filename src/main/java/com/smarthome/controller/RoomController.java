package com.smarthome.controller;

import com.smarthome.dto.EnergyResponse;
import com.smarthome.dto.RoomRequest;
import com.smarthome.dto.RoomResponse;
import com.smarthome.dto.RoomStatusResponse;
import com.smarthome.exception.BadRequestException;
import com.smarthome.service.ChartService;
import com.smarthome.service.ReportService;
import com.smarthome.service.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

// комнаты: CRUD, статус устройств, включение режима, график и расход энергии
// @PreAuthorize у каждого метода: если у пользователя нет нужного права, будет 403
@Tag(name = "Комнаты", description = "Комнаты, их устройства и текущий режим")
@RestController
@RequestMapping("/api/room")
@RequiredArgsConstructor
public class RoomController {

    private final RoomService roomService;
    private final ChartService chartService;
    private final ReportService reportService;

    @Operation(summary = "Все комнаты")
    @GetMapping
    @PreAuthorize("hasAuthority('ROOM:READ')")
    public List<RoomResponse> getAll() {
        return roomService.findAll();
    }

    // по заданию: GET /api/room/status?roomId=1, последнее состояние устройств комнаты
    @Operation(summary = "Последнее состояние устройств в комнате")
    @GetMapping("/status")
    @PreAuthorize("hasAuthority('ROOM:READ')")
    public RoomStatusResponse status(@RequestParam Long roomId) {
        return roomService.status(roomId);
    }

    @Operation(summary = "Комната по id")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROOM:READ')")
    public RoomResponse getById(@PathVariable Long id) {
        return roomService.findById(id);
    }

    @Operation(summary = "Создать комнату")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('ROOM:WRITE')")
    public RoomResponse create(@Valid @RequestBody RoomRequest request) {
        return roomService.create(request);
    }

    @Operation(summary = "Изменить комнату")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROOM:WRITE')")
    public RoomResponse update(@PathVariable Long id, @Valid @RequestBody RoomRequest request) {
        return roomService.update(id, request);
    }

    // включить режим в комнате, устройства сразу получают уровни из настроек режима
    @Operation(summary = "Включить режим в комнате")
    @PutMapping("/{id}/mode/{modeId}")
    @PreAuthorize("hasAuthority('ROOM:WRITE')")
    public RoomResponse setMode(@PathVariable Long id, @PathVariable Long modeId) {
        return roomService.setMode(id, modeId);
    }

    // график мощности всех устройств комнаты, картинка PNG
    @Operation(summary = "График мощности всех устройств комнаты (PNG)")
    @GetMapping(value = "/{id}/chart", produces = MediaType.IMAGE_PNG_VALUE)
    @PreAuthorize("hasAuthority('ROOM:READ')")
    public byte[] chart(@PathVariable Long id,
                        @RequestParam(defaultValue = "24") @Min(value = 1, message = "Минимум 1 час")
                        @Max(value = 720, message = "Максимум 720 часов (30 дней)") int hours) {
        return chartService.roomChart(id, hours);
    }

    // сколько энергии потратила комната за период и сколько это стоит
    @Operation(summary = "Энергия и её стоимость за период, по умолчанию за сегодня")
    @GetMapping("/{id}/energy")
    @PreAuthorize("hasAuthority('ROOM:READ')")
    public EnergyResponse energy(@PathVariable Long id,
                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDate start = from != null ? from : LocalDate.now();
        LocalDate end = to != null ? to : start;
        if (start.isAfter(end)) {
            throw new BadRequestException("Дата начала позже даты конца");
        }
        return reportService.roomEnergy(id, start.atStartOfDay(), end.plusDays(1).atStartOfDay());
    }

    @Operation(summary = "Удалить комнату")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('ROOM:DELETE')")
    public void delete(@PathVariable Long id) {
        roomService.delete(id);
    }
}
