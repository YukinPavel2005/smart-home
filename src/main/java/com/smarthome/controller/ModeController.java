package com.smarthome.controller;

import com.smarthome.dto.DeviceTargetDTO;
import com.smarthome.dto.ModeImportResult;
import com.smarthome.dto.ModeRequest;
import com.smarthome.dto.ModeResponse;
import com.smarthome.exception.FileImportException;
import com.smarthome.service.ModeService;
import com.smarthome.validation.UniqueDeviceTypes;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

// режимы: CRUD, настройки и загрузка из yaml
@Tag(name = "Режимы", description = "Ужин, утро, учёба: настройки устройств для каждого режима")
@RestController
@RequestMapping("/api/mode")
@RequiredArgsConstructor
public class ModeController {

    private final ModeService modeService;

    @Operation(summary = "Все режимы")
    @GetMapping
    @PreAuthorize("hasAuthority('MODE:READ')")
    public List<ModeResponse> getAll() {
        return modeService.findAll();
    }

    @Operation(summary = "Режим по id")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('MODE:READ')")
    public ModeResponse getById(@PathVariable Long id) {
        return modeService.findById(id);
    }

    @Operation(summary = "Создать режим")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('MODE:WRITE')")
    public ModeResponse create(@Valid @RequestBody ModeRequest request) {
        return modeService.create(request);
    }

    @Operation(summary = "Изменить режим")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('MODE:WRITE')")
    public ModeResponse update(@PathVariable Long id, @Valid @RequestBody ModeRequest request) {
        return modeService.update(id, request);
    }

    // по заданию: PUT /api/mode/{id}/settings, в теле список DeviceTargetDTO
    // @UniqueDeviceTypes это моя валидация: один тип устройства можно указать только раз
    @Operation(summary = "Изменить настройки режима",
            description = "Список DeviceTargetDTO: тип устройства и уровень 0-100. Сразу применяется в комнатах с этим режимом")
    @PutMapping("/{id}/settings")
    @PreAuthorize("hasAuthority('MODE:WRITE')")
    public ModeResponse updateSettings(@PathVariable Long id,
                                       @RequestBody @NotEmpty(message = "Список настроек пустой")
                                       @UniqueDeviceTypes List<@Valid DeviceTargetDTO> settings) {
        return modeService.updateSettings(id, settings);
    }

    // загрузка режимов из yaml: новые добавляются, существующие обновляются
    @Operation(summary = "Добавить и обновить режимы из yaml-файла")
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('MODE:WRITE')")
    public ModeImportResult importYaml(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new FileImportException("Файл пустой");
        }
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        if (!name.endsWith(".yaml") && !name.endsWith(".yml")) {
            throw new FileImportException("Нужен файл .yaml или .yml");
        }
        try {
            return modeService.importYaml(file.getInputStream());
        } catch (IOException e) {
            throw new FileImportException("Не удалось прочитать файл", e);
        }
    }

    @Operation(summary = "Удалить режим")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('MODE:DELETE')")
    public void delete(@PathVariable Long id) {
        modeService.delete(id);
    }
}
