package com.smarthome.service;

import com.smarthome.repository.RoomRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

// в демо-данных: по будням в 07:00 на кухне режим MORNING
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ScheduleServiceTest {

    @Autowired
    private ScheduleService scheduleService;

    @Autowired
    private RoomRepository roomRepository;

    // 7 декабря 2026 это понедельник, 12 декабря суббота
    private static final LocalDateTime MONDAY_7_00 = LocalDateTime.of(2026, 12, 7, 7, 0, 5);

    @Test
    void runsOnWeekdayAtTime() {
        assertThat(scheduleService.runDue(MONDAY_7_00)).isEqualTo(1);
        assertThat(roomRepository.findById(1L).orElseThrow().getMode().getType().name()).isEqualTo("MORNING");
    }

    @Test
    void runsOnlyOncePerDay() {
        scheduleService.runDue(MONDAY_7_00);
        assertThat(scheduleService.runDue(MONDAY_7_00.plusSeconds(30))).isZero();
    }

    @Test
    void doesNotRunOnSaturday() {
        assertThat(scheduleService.runDue(LocalDateTime.of(2026, 12, 12, 7, 0))).isZero();
    }

    @Test
    void doesNotRunAtOtherTime() {
        assertThat(scheduleService.runDue(MONDAY_7_00.plusMinutes(1))).isZero();
    }
}
