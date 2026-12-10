package com.smarthome.controller;

import com.smarthome.exception.BadRequestException;
import com.smarthome.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// отчёты по устройствам и комнатам за период, файл xlsx или csv (параметр format)
@Tag(name = "Отчёты", description = "Выгрузка отчётов в Excel (xlsx) или CSV")
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('REPORT:READ')")
public class ReportController {

    private static final MediaType XLSX =
            MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final ReportService reportService;

    @Operation(summary = "Отчёт по устройствам: потребление за период")
    @GetMapping("/devices")
    public ResponseEntity<byte[]> devices(
            @Parameter(description = "Начало периода, по умолчанию неделю назад")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(description = "Конец периода включительно, по умолчанию сегодня")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @Parameter(description = "xlsx или csv")
            @RequestParam(defaultValue = "xlsx") String format) {
        LocalDateTime[] period = period(from, to);
        String fmt = checkFormat(format);
        return file(reportService.devicesReport(period[0], period[1], fmt), "devices", fmt);
    }

    @Operation(summary = "Отчёт по комнатам: устройства, режим и потребление за период")
    @GetMapping("/rooms")
    public ResponseEntity<byte[]> rooms(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "xlsx") String format) {
        LocalDateTime[] period = period(from, to);
        String fmt = checkFormat(format);
        return file(reportService.roomsReport(period[0], period[1], fmt), "rooms", fmt);
    }

    private LocalDateTime[] period(LocalDate from, LocalDate to) {
        LocalDate end = to != null ? to : LocalDate.now();
        LocalDate start = from != null ? from : end.minusDays(7);
        if (start.isAfter(end)) {
            throw new BadRequestException("Дата начала позже даты конца");
        }
        return new LocalDateTime[]{start.atStartOfDay(), end.plusDays(1).atStartOfDay()};
    }

    private String checkFormat(String format) {
        String fmt = format.toLowerCase();
        if (!fmt.equals("xlsx") && !fmt.equals("csv")) {
            throw new BadRequestException("Формат отчёта: xlsx или csv");
        }
        return fmt;
    }

    private ResponseEntity<byte[]> file(byte[] data, String name, String format) {
        String fileName = "report-" + name + "-" + LocalDate.now().format(DateTimeFormatter.ISO_DATE) + "." + format;
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(fileName, StandardCharsets.UTF_8).build().toString())
                .contentType(format.equals("csv") ? new MediaType("text", "csv", StandardCharsets.UTF_8) : XLSX)
                .body(data);
    }
}
