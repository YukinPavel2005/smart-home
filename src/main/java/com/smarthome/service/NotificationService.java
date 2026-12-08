package com.smarthome.service;

import com.smarthome.dto.NotificationDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

// уведомления: рассылаем всем подписчикам по SSE и пишем в лог вместо реальной отправки
@Slf4j
@Service
public class NotificationService {

    private static final int HISTORY_SIZE = 50;

    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();
    private final Deque<NotificationDto> history = new ConcurrentLinkedDeque<>();
    private final AtomicLong counter = new AtomicLong();

    public SseEmitter subscribe() {
        SseEmitter emitter = new SseEmitter(0L);
        emitters.add(emitter);
        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError(e -> emitters.remove(emitter));
        try {
            emitter.send(SseEmitter.event().name("connected").data("ok"));
        } catch (IOException e) {
            emitters.remove(emitter);
        }
        log.info("New SSE subscriber, total {}", emitters.size());
        return emitter;
    }

    public void send(String type, String message) {
        NotificationDto notification =
                new NotificationDto(counter.incrementAndGet(), type, message, LocalDateTime.now());
        history.addFirst(notification);
        while (history.size() > HISTORY_SIZE) {
            history.removeLast();
        }
        log.info("Notification [{}]: {}", type, message);

        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event()
                        .id(String.valueOf(notification.id()))
                        .name("notification")
                        .data(notification, MediaType.APPLICATION_JSON));
            } catch (IOException | IllegalStateException e) {
                emitters.remove(emitter);
            }
        }
    }

    public List<NotificationDto> getLast() {
        return new ArrayList<>(history);
    }

    // пинг раз в 30 секунд, чтобы соединение не закрывалось
    @Scheduled(fixedRate = 30000)
    public void ping() {
        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event().comment("ping"));
            } catch (IOException | IllegalStateException e) {
                emitters.remove(emitter);
            }
        }
    }
}
