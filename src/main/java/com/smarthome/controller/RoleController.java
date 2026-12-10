package com.smarthome.controller;

import com.smarthome.dto.RoleRequest;
import com.smarthome.dto.RoleResponse;
import com.smarthome.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// CRUD ролей, у роли есть список прав
@Tag(name = "Роли", description = "Роли пользователей и их права")
@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @Operation(summary = "Все роли")
    @GetMapping
    @PreAuthorize("hasAuthority('ROLE:READ')")
    public List<RoleResponse> getAll() {
        return roleService.findAllRoles();
    }

    @Operation(summary = "Роль по id")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE:READ')")
    public RoleResponse getById(@PathVariable Long id) {
        return roleService.findRole(id);
    }

    @Operation(summary = "Создать роль")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('ROLE:WRITE')")
    public RoleResponse create(@Valid @RequestBody RoleRequest request) {
        return roleService.createRole(request);
    }

    @Operation(summary = "Изменить роль и её права")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE:WRITE')")
    public RoleResponse update(@PathVariable Long id, @Valid @RequestBody RoleRequest request) {
        return roleService.updateRole(id, request);
    }

    @Operation(summary = "Удалить роль")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('ROLE:DELETE')")
    public void delete(@PathVariable Long id) {
        roleService.deleteRole(id);
    }
}
