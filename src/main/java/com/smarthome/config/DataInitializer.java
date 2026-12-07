package com.smarthome.config;

import com.smarthome.entity.Permission;
import com.smarthome.entity.Role;
import com.smarthome.entity.User;
import com.smarthome.repository.PermissionRepository;
import com.smarthome.repository.RoleRepository;
import com.smarthome.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

// заполняет пустую базу: права, роли и пользователи
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final List<String> RESOURCES = List.of("ROOM", "DEVICE", "MODE", "REPORT", "USER", "ROLE");
    private static final List<String> OPERATIONS = List.of("READ", "WRITE", "DELETE");

    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (permissionRepository.count() > 0) {
            log.info("Database already has data, skip init");
            return;
        }
        log.info("Empty database, creating roles and users");
        Map<String, Permission> permissions = new HashMap<>();
        for (String resource : RESOURCES) {
            for (String operation : OPERATIONS) {
                Permission p = permissionRepository.save(new Permission(resource, operation));
                permissions.put(p.getAuthority(), p);
            }
        }

        Role admin = role("ADMIN", permissions.values());
        Role manager = role("MANAGER", pick(permissions, "ROOM:READ", "ROOM:WRITE", "DEVICE:READ", "DEVICE:WRITE",
                "DEVICE:DELETE", "MODE:READ", "MODE:WRITE", "REPORT:READ"));
        Role user = role("USER", pick(permissions, "ROOM:READ", "DEVICE:READ", "MODE:READ"));

        user("admin", "admin123", admin);
        user("manager", "manager123", manager);
        user("user", "user1234", user);
    }

    private Role role(String title, Collection<Permission> permissions) {
        Role role = new Role(title);
        role.setPermissions(new HashSet<>(permissions));
        return roleRepository.save(role);
    }

    private List<Permission> pick(Map<String, Permission> all, String... names) {
        return Arrays.stream(names).map(all::get).toList();
    }

    private User user(String username, String password, Role role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRoles(new HashSet<>(Set.of(role)));
        return userRepository.save(user);
    }
}
