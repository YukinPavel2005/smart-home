package com.smarthome.controller;

import com.smarthome.dto.LoginRequest;
import com.smarthome.dto.MeResponse;
import com.smarthome.dto.RegisterRequest;
import com.smarthome.dto.UserResponse;
import com.smarthome.security.CookieService;
import com.smarthome.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;
// вход, регистрация, обновление токенов и выход
// токены не отдаём в теле ответа, а ставим в HttpOnly cookie
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final CookieService cookieService;
    // новый пользователь сразу получает роль USER
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }
    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@Valid @RequestBody LoginRequest request) {
        return withCookies(authService.login(request));
    }
    // access живёт 15 минут, потом клиент вызывает refresh и получает новую пару токенов
    @PostMapping("/refresh")
    public ResponseEntity<UserResponse> refresh(HttpServletRequest request) {
        String refresh = cookieService.read(request, CookieService.REFRESH_COOKIE);
        return withCookies(authService.refresh(refresh));
    }
    // отзываем refresh в базе и стираем обе cookie
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        authService.logout(cookieService.read(request, CookieService.REFRESH_COOKIE));
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookieService.clearAccess().toString())
                .header(HttpHeaders.SET_COOKIE, cookieService.clearRefresh().toString())
                .build();
    }
    // кто сейчас вошёл и какие у него права
    @GetMapping("/me")
    public MeResponse me(Authentication authentication) {
        return new MeResponse(authentication.getName(),
                authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList());
    }

    private ResponseEntity<UserResponse> withCookies(AuthService.Tokens tokens) {
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE,
                        cookieService.accessCookie(tokens.accessToken(), authService.getAccessTtl()).toString())
                .header(HttpHeaders.SET_COOKIE,
                        cookieService.refreshCookie(tokens.refreshToken(), authService.getRefreshTtl()).toString())
                .body(UserResponse.from(tokens.user()));
    }
}
