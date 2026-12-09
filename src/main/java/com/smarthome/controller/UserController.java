package com.smarthome.controller;

import com.smarthome.dto.UserRequest;
import com.smarthome.dto.UserResponse;
import com.smarthome.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
// CRUD пользователей, доступно только админу (права USER:...)
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    @GetMapping
    @PreAuthorize("hasAuthority('USER:READ')")
    public List<UserResponse> getAll() {
        return userService.findAll();
    }
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('USER:READ')")
    public UserResponse getById(@PathVariable Long id) {
        return userService.findById(id);
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('USER:WRITE')")
    public UserResponse create(@Valid @RequestBody UserRequest request) {
        return userService.create(request);
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('USER:WRITE')")
    public UserResponse update(@PathVariable Long id, @Valid @RequestBody UserRequest request,
                               Authentication authentication) {
        return userService.update(id, request, authentication.getName());
    }
    // удалить самого себя нельзя, иначе можно остаться без админа
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('USER:DELETE')")
    public void delete(@PathVariable Long id, Authentication authentication) {
        userService.delete(id, authentication.getName());
    }
}
