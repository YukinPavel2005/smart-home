package com.smarthome.dto;

import com.smarthome.entity.Permission;

public record PermissionResponse(Long id, String permission, String operation, String authority) {

    public static PermissionResponse from(Permission p) {
        return new PermissionResponse(p.getId(), p.getPermission(), p.getOperation(), p.getAuthority());
    }
}
