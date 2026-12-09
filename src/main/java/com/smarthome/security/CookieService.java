package com.smarthome.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;

// ставим, читаем и стираем cookie с токенами
// HttpOnly: из JavaScript в браузере токен прочитать нельзя
@Component
public class CookieService {

    public static final String ACCESS_COOKIE = "access_token";
    public static final String REFRESH_COOKIE = "refresh_token";
    // refresh-cookie браузер отправляет только на /api/auth/..., на остальные запросы она не уходит
    private static final String REFRESH_PATH = "/api/auth";

    // secure=true нужен для https, локально работаем по http, поэтому в yml стоит false
    private final boolean secure;

    public CookieService(@Value("${app.cookie.secure}") boolean secure) {
        this.secure = secure;
    }

    public ResponseCookie accessCookie(String token, Duration ttl) {
        return build(ACCESS_COOKIE, token, "/", ttl);
    }

    public ResponseCookie refreshCookie(String token, Duration ttl) {
        return build(REFRESH_COOKIE, token, REFRESH_PATH, ttl);
    }

    public ResponseCookie clearAccess() {
        return build(ACCESS_COOKIE, "", "/", Duration.ZERO);
    }

    public ResponseCookie clearRefresh() {
        return build(REFRESH_COOKIE, "", REFRESH_PATH, Duration.ZERO);
    }

    public String read(HttpServletRequest request, String name) {
        if (request.getCookies() == null) {
            return null;
        }
        for (Cookie cookie : request.getCookies()) {
            if (name.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }

    private ResponseCookie build(String name, String value, String path, Duration ttl) {
        return ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(secure)
                .sameSite("Lax")
                .path(path)
                .maxAge(ttl)
                .build();
    }
}
