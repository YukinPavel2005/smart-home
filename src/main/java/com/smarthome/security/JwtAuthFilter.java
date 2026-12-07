package com.smarthome.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

// берём access-токен из HttpOnly cookie, проверяем подпись и кладём пользователя в контекст.
// на сервере токен нигде не хранится, все права зашиты в сам токен
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CookieService cookieService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String token = cookieService.read(request, CookieService.ACCESS_COOKIE);
        if (token != null && !token.isBlank()) {
            try {
                Claims claims = jwtService.parse(token);
                List<?> raw = claims.get("authorities", List.class);
                List<SimpleGrantedAuthority> authorities = raw == null ? List.of()
                        : raw.stream().map(a -> new SimpleGrantedAuthority(a.toString())).toList();
                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(claims.getSubject(), null, authorities);
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (JwtException e) {
                log.debug("Invalid access token: {}", e.getMessage());
            }
        }
        chain.doFilter(request, response);
    }
}
