package com.smarthome.service;

import com.smarthome.dto.PermissionRequest;
import com.smarthome.dto.PermissionResponse;
import com.smarthome.dto.RoleRequest;
import com.smarthome.dto.RoleResponse;
import com.smarthome.entity.Permission;
import com.smarthome.entity.Role;
import com.smarthome.entity.User;
import com.smarthome.exception.AlreadyExistsException;
import com.smarthome.exception.BadRequestException;
import com.smarthome.exception.NotFoundException;
import com.smarthome.repository.PermissionRepository;
import com.smarthome.repository.RoleRepository;
import com.smarthome.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

// роли и права в одном сервисе, они всегда меняются вместе
@Slf4j
@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<RoleResponse> findAllRoles() {
        return roleRepository.findAll(Sort.by("id")).stream().map(RoleResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public RoleResponse findRole(Long id) {
        return RoleResponse.from(getRole(id));
    }

    @Transactional
    public RoleResponse createRole(RoleRequest request) {
        if (roleRepository.existsByTitle(request.title())) {
            throw new AlreadyExistsException("Роль " + request.title() + " уже есть");
        }
        Role role = new Role(request.title());
        role.setPermissions(loadPermissions(request.permissionIds()));
        roleRepository.save(role);
        log.info("Created role {}", role.getTitle());
        return RoleResponse.from(role);
    }

    @Transactional
    public RoleResponse updateRole(Long id, RoleRequest request) {
        Role role = getRole(id);
        roleRepository.findByTitle(request.title())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new AlreadyExistsException("Роль " + request.title() + " уже есть");
                });
        role.setTitle(request.title());
        role.setPermissions(loadPermissions(request.permissionIds()));
        log.info("Updated role id={}", id);
        return RoleResponse.from(role);
    }

    @Transactional
    public void deleteRole(Long id) {
        Role role = getRole(id);
        if ("ADMIN".equals(role.getTitle())) {
            throw new BadRequestException("Роль ADMIN удалить нельзя, иначе некому будет управлять системой");
        }
        for (User user : userRepository.findByRolesId(id)) {
            user.getRoles().remove(role);
        }
        roleRepository.delete(role);
        log.info("Deleted role id={}", id);
    }

    @Transactional(readOnly = true)
    public List<PermissionResponse> findAllPermissions() {
        return permissionRepository.findAll(Sort.by("id")).stream().map(PermissionResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public PermissionResponse findPermission(Long id) {
        return PermissionResponse.from(getPermission(id));
    }

    @Transactional
    public PermissionResponse createPermission(PermissionRequest request) {
        if (permissionRepository.existsByPermissionAndOperation(request.permission(), request.operation())) {
            throw new AlreadyExistsException("Право " + request.permission() + ":" + request.operation() + " уже есть");
        }
        Permission permission = permissionRepository.save(new Permission(request.permission(), request.operation()));
        log.info("Created permission {}", permission.getAuthority());
        return PermissionResponse.from(permission);
    }

    @Transactional
    public PermissionResponse updatePermission(Long id, PermissionRequest request) {
        Permission permission = getPermission(id);
        permissionRepository.findByPermissionAndOperation(request.permission(), request.operation())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new AlreadyExistsException("Такое право уже есть");
                });
        permission.setPermission(request.permission());
        permission.setOperation(request.operation());
        log.info("Updated permission id={}", id);
        return PermissionResponse.from(permission);
    }

    @Transactional
    public void deletePermission(Long id) {
        Permission permission = getPermission(id);
        for (Role role : roleRepository.findByPermissionsId(id)) {
            role.getPermissions().remove(permission);
        }
        permissionRepository.delete(permission);
        log.info("Deleted permission id={}", id);
    }

    private Role getRole(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("роль", id));
    }

    private Permission getPermission(Long id) {
        return permissionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("право", id));
    }

    private Set<Permission> loadPermissions(Set<Long> ids) {
        Set<Permission> permissions = new HashSet<>();
        if (ids == null) {
            return permissions;
        }
        for (Long permissionId : ids) {
            permissions.add(getPermission(permissionId));
        }
        return permissions;
    }
}
