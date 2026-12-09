package com.smarthome.controller;

import com.smarthome.dto.RoleRequest;
import com.smarthome.dto.RoleResponse;
import com.smarthome.service.RoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
// CRUD ролей, у роли есть список прав
@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;
    @GetMapping
    @PreAuthorize("hasAuthority('ROLE:READ')")
    public List<RoleResponse> getAll() {
        return roleService.findAllRoles();
    }
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE:READ')")
    public RoleResponse getById(@PathVariable Long id) {
        return roleService.findRole(id);
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('ROLE:WRITE')")
    public RoleResponse create(@Valid @RequestBody RoleRequest request) {
        return roleService.createRole(request);
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE:WRITE')")
    public RoleResponse update(@PathVariable Long id, @Valid @RequestBody RoleRequest request) {
        return roleService.updateRole(id, request);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('ROLE:DELETE')")
    public void delete(@PathVariable Long id) {
        roleService.deleteRole(id);
    }
}
