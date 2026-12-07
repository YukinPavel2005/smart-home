package com.smarthome.dto;

import com.smarthome.entity.Role;
import com.smarthome.entity.User;

import java.util.List;

public record UserResponse(Long id, String username, boolean enabled, List<String> roles) {

    public static UserResponse from(User user) {
        List<String> roles = user.getRoles().stream().map(Role::getTitle).sorted().toList();
        return new UserResponse(user.getId(), user.getUsername(), user.isEnabled(), roles);
    }
}
