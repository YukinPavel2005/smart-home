package com.smarthome.service;

import com.smarthome.dto.LoginRequest;
import com.smarthome.dto.RegisterRequest;
import com.smarthome.dto.UserResponse;
import com.smarthome.entity.RefreshToken;
import com.smarthome.entity.Role;
import com.smarthome.entity.User;
import com.smarthome.exception.AlreadyExistsException;
import com.smarthome.exception.NotFoundException;
import com.smarthome.exception.UnauthorizedException;
import com.smarthome.repository.RefreshTokenRepository;
import com.smarthome.repository.RoleRepository;
import com.smarthome.repository.UserRepository;
import com.smarthome.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Set;

// регистрация, вход и всё про токены
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    public static final String DEFAULT_ROLE = "USER";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final SecureRandom random = new SecureRandom();

    @Value("${app.jwt.refresh-ttl}")
    private Duration refreshTtl;

    // пара токенов: access уходит в cookie как есть, refresh - тоже в cookie, а в базу только его хэш
    public record Tokens(String accessToken, String refreshToken, User user) {
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new AlreadyExistsException("Пользователь " + request.username() + " уже существует");
        }
        Role role = roleRepository.findByTitle(DEFAULT_ROLE)
                .orElseThrow(() -> new NotFoundException("Роль " + DEFAULT_ROLE + " не найдена"));
        User user = new User();
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRoles(Set.of(role));
        userRepository.save(user);
        log.info("Registered user {}", user.getUsername());
        return UserResponse.from(user);
    }

    // на неверный логин и неверный пароль одно сообщение, чтобы нельзя было подбирать логины
    @Transactional
    public Tokens login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new UnauthorizedException("Неверный логин или пароль"));
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            log.warn("Wrong password for user {}", request.username());
            throw new UnauthorizedException("Неверный логин или пароль");
        }
        if (!user.isEnabled()) {
            throw new UnauthorizedException("Пользователь заблокирован");
        }
        log.info("User {} logged in", user.getUsername());
        return issueTokens(user);
    }

    @Transactional
    public Tokens refresh(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new UnauthorizedException("Нет refresh-токена");
        }
        RefreshToken stored = refreshTokenRepository.findByTokenHash(hash(refreshToken))
                .orElseThrow(() -> new UnauthorizedException("Refresh-токен не найден"));
        if (stored.isRevoked() || stored.getExpiresAt().isBefore(Instant.now())) {
            throw new UnauthorizedException("Refresh-токен недействителен");
        }
        User user = stored.getUser();
        if (!user.isEnabled()) {
            throw new UnauthorizedException("Пользователь заблокирован");
        }
        // старый refresh больше не работает, выдаём новый
        stored.setRevoked(true);
        log.info("Tokens refreshed for user {}", user.getUsername());
        return issueTokens(user);
    }

    @Transactional
    public void logout(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return;
        }
        refreshTokenRepository.findByTokenHash(hash(refreshToken)).ifPresent(token -> {
            token.setRevoked(true);
            log.info("User {} logged out", token.getUser().getUsername());
        });
    }

    // все права пользователя из всех его ролей, без повторов
    public List<String> authoritiesOf(User user) {
        return user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(p -> p.getAuthority())
                .distinct()
                .sorted()
                .toList();
    }

    public Duration getRefreshTtl() {
        return refreshTtl;
    }

    public Duration getAccessTtl() {
        return jwtService.getAccessTtl();
    }

    // каждую ночь в 3:00 удаляем просроченные и отозванные refresh-токены
    @Scheduled(cron = "0 0 3 * * *")
    @Transactional
    public void cleanOldTokens() {
        int deleted = refreshTokenRepository.deleteOld(Instant.now());
        log.info("Removed {} old refresh tokens", deleted);
    }

    // refresh это просто 32 случайных байта, в базу пишем только его хэш
    private Tokens issueTokens(User user) {
        String access = jwtService.generateAccessToken(user, authoritiesOf(user));

        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String refresh = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        RefreshToken token = new RefreshToken();
        token.setUser(user);
        token.setTokenHash(hash(refresh));
        token.setExpiresAt(Instant.now().plus(refreshTtl));
        refreshTokenRepository.save(token);
        return new Tokens(access, refresh, user);
    }

    // SHA-256 от refresh-токена
    private String hash(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
