package com.smarthome.controller;

import com.smarthome.dto.PermissionRequest;
import com.smarthome.dto.PermissionResponse;
import com.smarthome.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// CRUD прав, право это пара ресурс + операция (ROOM + READ)
@Tag(name = "Права", description = "Права вида РЕСУРС:ОПЕРАЦИЯ, например ROOM:WRITE")
@RestController
@RequestMapping("/api/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private final RoleService roleService;

    @Operation(summary = "Все права")
    @GetMapping
    @PreAuthorize("hasAuthority('ROLE:READ')")
    public List<PermissionResponse> getAll() {
        return roleService.findAllPermissions();
    }

    @Operation(summary = "Право по id")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE:READ')")
    public PermissionResponse getById(@PathVariable Long id) {
        return roleService.findPermission(id);
    }

    @Operation(summary = "Создать право")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('ROLE:WRITE')")
    public PermissionResponse create(@Valid @RequestBody PermissionRequest request) {
        return roleService.createPermission(request);
    }

    @Operation(summary = "Изменить право")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE:WRITE')")
    public PermissionResponse update(@PathVariable Long id, @Valid @RequestBody PermissionRequest request) {
        return roleService.updatePermission(id, request);
    }

    @Operation(summary = "Удалить право")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('ROLE:DELETE')")
    public void delete(@PathVariable Long id) {
        roleService.deletePermission(id);
    }
}
