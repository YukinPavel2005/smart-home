package com.smarthome.dto;

import com.smarthome.entity.Role;

import java.util.List;

public record RoleResponse(Long id, String title, List<PermissionResponse> permissions) {

    public static RoleResponse from(Role role) {
        List<PermissionResponse> permissions = role.getPermissions().stream()
                .map(PermissionResponse::from)
                .sorted((a, b) -> a.authority().compareTo(b.authority()))
                .toList();
        return new RoleResponse(role.getId(), role.getTitle(), permissions);
    }
}
