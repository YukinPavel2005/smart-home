package com.smarthome.controller;

import com.smarthome.dto.NotificationDto;
import com.smarthome.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

// уведомления: /stream держит соединение открытым и присылает события (SSE)
@Tag(name = "Уведомления", description = "SSE-лента событий в реальном времени")
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @Operation(summary = "Подписка на события (text/event-stream)")
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        return notificationService.subscribe();
    }

    // последние события списком, если ленту открыли не сразу
    @Operation(summary = "Последние 50 уведомлений")
    @GetMapping
    public List<NotificationDto> last() {
        return notificationService.getLast();
    }
}
