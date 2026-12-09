package com.smarthome.controller;

import com.smarthome.dto.NotificationDto;
import com.smarthome.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
// уведомления: /stream держит соединение открытым и присылает события (SSE)
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        return notificationService.subscribe();
    }
    // последние события списком, если ленту открыли не сразу
    @GetMapping
    public List<NotificationDto> last() {
        return notificationService.getLast();
    }
}
