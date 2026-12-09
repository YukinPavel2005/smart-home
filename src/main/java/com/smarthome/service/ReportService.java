package com.smarthome.service;

import com.smarthome.dto.EnergyResponse;
import com.smarthome.entity.Device;
import com.smarthome.entity.DeviceReading;
import com.smarthome.entity.Room;
import com.smarthome.exception.NotFoundException;
import com.smarthome.repository.DeviceReadingRepository;
import com.smarthome.repository.DeviceRepository;
import com.smarthome.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// отчёты по устройствам и комнатам: потребление энергии за период, выгрузка в Excel или CSV
@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {

    private final DeviceRepository deviceRepository;
    private final RoomRepository roomRepository;
    private final DeviceReadingRepository readingRepository;

    // тариф за электроэнергию, руб. за кВт·ч
    @Value("${app.energy.price:6.5}")
    private double price;

    // сколько энергии потратила комната за период и сколько это стоит
    @Transactional(readOnly = true)
    public EnergyResponse roomEnergy(Long roomId, LocalDateTime from, LocalDateTime to) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new NotFoundException("комната", roomId));
        double energy = 0;
        for (Device device : room.getDevices()) {
            energy += energyKwh(device, from, to);
        }
        return new EnergyResponse(from, to, round(energy), price, money(energy * price));
    }

    @Transactional(readOnly = true)
    public byte[] devicesReport(LocalDateTime from, LocalDateTime to, String format) {
        List<String> header = List.of("ID", "Устройство", "Тип", "Комната", "Мощность, Вт", "Включено",
                "Показаний за период", "Энергия, кВт·ч", "Стоимость, руб.");
        List<List<Object>> rows = new ArrayList<>();
        for (Device device : deviceRepository.findAll(Sort.by("id"))) {
            List<DeviceReading> readings = readingRepository
                    .findByDeviceIdAndCreatedAtBetweenOrderByCreatedAt(device.getId(), from, to);
            double energy = energyKwh(device, from, to);
            rows.add(List.of(
                    device.getId(),
                    device.getTitle(),
                    device.getType().name(),
                    device.getRoom() != null ? device.getRoom().getLocation() : "-",
                    device.getPower() != null ? device.getPower() : 0.0,
                    device.isActive() ? "да" : "нет",
                    readings.size(),
                    round(energy),
                    money(energy * price)));
        }
        log.info("Devices report {} - {}, rows={}, format={}", from, to, rows.size(), format);
        return build("Устройства", header, rows, format);
    }

    @Transactional(readOnly = true)
    public byte[] roomsReport(LocalDateTime from, LocalDateTime to, String format) {
        List<String> header = List.of("ID", "Комната", "Менеджер", "Режим", "Устройств", "Включено сейчас",
                "Энергия, кВт·ч", "Стоимость, руб.");
        List<List<Object>> rows = new ArrayList<>();
        for (Room room : roomRepository.findAll(Sort.by("id"))) {
            double energy = 0;
            int active = 0;
            for (Device device : room.getDevices()) {
                energy += energyKwh(device, from, to);
                if (device.isActive()) {
                    active++;
                }
            }
            rows.add(List.of(
                    room.getId(),
                    room.getLocation(),
                    room.getManager() != null ? room.getManager().getUsername() : "-",
                    room.getMode() != null ? room.getMode().getType().name() : "-",
                    room.getDevices().size(),
                    active,
                    round(energy),
                    money(energy * price)));
        }
        log.info("Rooms report {} - {}, rows={}, format={}", from, to, rows.size(), format);
        return build("Комнаты", header, rows, format);
    }

    // энергия = сумма (мощность * сколько времени она держалась)
    private double energyKwh(Device device, LocalDateTime from, LocalDateTime to) {
        List<DeviceReading> readings = new ArrayList<>();
        readingRepository.findFirstByDeviceIdAndCreatedAtBeforeOrderByCreatedAtDesc(device.getId(), from)
                .ifPresent(readings::add);
        readings.addAll(readingRepository.findByDeviceIdAndCreatedAtBetweenOrderByCreatedAt(device.getId(), from, to));

        LocalDateTime end = to.isAfter(LocalDateTime.now()) ? LocalDateTime.now() : to;
        double wattHours = 0;
        for (int i = 0; i < readings.size(); i++) {
            DeviceReading reading = readings.get(i);
            LocalDateTime start = reading.getCreatedAt().isBefore(from) ? from : reading.getCreatedAt();
            LocalDateTime finish = i + 1 < readings.size() ? readings.get(i + 1).getCreatedAt() : end;
            if (finish.isAfter(start) && reading.getPower() != null) {
                wattHours += reading.getPower() * Duration.between(start, finish).toSeconds() / 3600.0;
            }
        }
        return wattHours / 1000.0;
    }

    private double money(double value) {
        return Math.round(value * 100) / 100.0;
    }

    private double round(double value) {
        return Math.round(value * 1000) / 1000.0;
    }

    private byte[] build(String title, List<String> header, List<List<Object>> rows, String format) {
        return "csv".equals(format) ? csv(header, rows) : xlsx(title, header, rows);
    }

    private byte[] csv(List<String> header, List<List<Object>> rows) {
        StringBuilder sb = new StringBuilder();
        sb.append('﻿'); // чтобы Excel открыл кириллицу нормально
        sb.append(String.join(";", header)).append("\n");
        for (List<Object> row : rows) {
            List<String> cells = new ArrayList<>();
            for (Object cell : row) {
                String value = String.valueOf(cell);
                if (value.contains(";") || value.contains("\"")) {
                    value = "\"" + value.replace("\"", "\"\"") + "\"";
                }
                cells.add(value);
            }
            sb.append(String.join(";", cells)).append("\n");
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private byte[] xlsx(String title, List<String> header, List<List<Object>> rows) {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet(title);
            CellStyle headerStyle = workbook.createCellStyle();
            Font bold = workbook.createFont();
            bold.setBold(true);
            headerStyle.setFont(bold);

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < header.size(); i++) {
                headerRow.createCell(i).setCellValue(header.get(i));
                headerRow.getCell(i).setCellStyle(headerStyle);
            }
            for (int r = 0; r < rows.size(); r++) {
                Row row = sheet.createRow(r + 1);
                List<Object> values = rows.get(r);
                for (int c = 0; c < values.size(); c++) {
                    Object value = values.get(c);
                    if (value instanceof Number number) {
                        row.createCell(c).setCellValue(number.doubleValue());
                    } else {
                        row.createCell(c).setCellValue(String.valueOf(value));
                    }
                }
            }
            for (int i = 0; i < header.size(); i++) {
                sheet.autoSizeColumn(i);
            }
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
