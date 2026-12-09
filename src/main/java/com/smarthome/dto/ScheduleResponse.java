package com.smarthome.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.smarthome.entity.ModeType;
import com.smarthome.entity.Schedule;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public record ScheduleResponse(Long id, Long roomId, String roomLocation, Long modeId, ModeType modeType,
                               @JsonFormat(pattern = "HH:mm") LocalTime time, List<DayOfWeek> days,
                               boolean enabled, LocalDate lastRun, LocalDateTime nextRun) {

    public static ScheduleResponse from(Schedule s, LocalDateTime now) {
        List<DayOfWeek> days = s.getDays().stream().sorted().toList();
        return new ScheduleResponse(s.getId(), s.getRoom().getId(), s.getRoom().getLocation(),
                s.getMode().getId(), s.getMode().getType(), s.getTime(), days, s.isEnabled(), s.getLastRun(),
                s.isEnabled() ? nextRun(s, now) : null);
    }

    // ближайший запуск: ищем подходящий день на неделю вперёд
    static LocalDateTime nextRun(Schedule s, LocalDateTime now) {
        for (int i = 0; i <= 7; i++) {
            LocalDate date = now.toLocalDate().plusDays(i);
            if (!s.getDays().contains(date.getDayOfWeek())) {
                continue;
            }
            LocalDateTime run = LocalDateTime.of(date, s.getTime());
            if (run.isAfter(now)) {
                return run;
            }
        }
        return null;
    }
}
