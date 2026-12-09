package com.smarthome.service;

import com.smarthome.dto.UserRequest;
import com.smarthome.dto.UserResponse;
import com.smarthome.entity.Role;
import com.smarthome.entity.Room;
import com.smarthome.entity.User;
import com.smarthome.exception.AlreadyExistsException;
import com.smarthome.exception.BadRequestException;
import com.smarthome.exception.NotFoundException;
import com.smarthome.repository.RefreshTokenRepository;
import com.smarthome.repository.RoleRepository;
import com.smarthome.repository.RoomRepository;
import com.smarthome.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

// CRUD пользователей, пароль перед сохранением шифруем BCrypt
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RoomRepository roomRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return userRepository.findAll(Sort.by("id")).stream().map(UserResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        return UserResponse.from(getUser(id));
    }

    @Transactional
    public UserResponse create(UserRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new AlreadyExistsException("Пользователь " + request.username() + " уже существует");
        }
        if (request.password() == null || request.password().isBlank()) {
            throw new BadRequestException("Пароль обязателен");
        }
        User user = new User();
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setEnabled(request.enabled());
        user.setRoles(loadRoles(request.roleIds()));
        userRepository.save(user);
        log.info("Created user id={} username={}", user.getId(), user.getUsername());
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse update(Long id, UserRequest request, String currentUsername) {
        User user = getUser(id);
        if (user.getUsername().equals(currentUsername) && !request.enabled()) {
            throw new BadRequestException("Нельзя заблокировать самого себя");
        }
        userRepository.findByUsername(request.username())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new AlreadyExistsException("Пользователь " + request.username() + " уже существует");
                });
        user.setUsername(request.username());
        if (request.password() != null && !request.password().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.password()));
        }
        user.setEnabled(request.enabled());
        user.setRoles(loadRoles(request.roleIds()));
        if (!user.isEnabled()) {
            // заблокированный пользователь больше не сможет обновить токены
            refreshTokenRepository.revokeAllByUserId(id);
        }
        log.info("Updated user id={}", id);
        return UserResponse.from(user);
    }

    @Transactional
    public void delete(Long id, String currentUsername) {
        User user = getUser(id);
        if (user.getUsername().equals(currentUsername)) {
            throw new BadRequestException("Нельзя удалить самого себя");
        }
        for (Room room : roomRepository.findByManagerId(id)) {
            room.setManager(null);
        }
        refreshTokenRepository.deleteAllByUserId(id);
        userRepository.delete(user);
        log.info("Deleted user id={}", id);
    }

    private User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("пользователь", id));
    }

    private Set<Role> loadRoles(Set<Long> ids) {
        Set<Role> roles = new HashSet<>();
        if (ids == null) {
            return roles;
        }
        for (Long roleId : ids) {
            roles.add(roleRepository.findById(roleId)
                    .orElseThrow(() -> new NotFoundException("роль", roleId)));
        }
        return roles;
    }
}
