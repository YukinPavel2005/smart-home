package com.smarthome.service;

import com.smarthome.dto.ScheduleRequest;
import com.smarthome.dto.ScheduleResponse;
import com.smarthome.entity.Mode;
import com.smarthome.entity.Room;
import com.smarthome.entity.Schedule;
import com.smarthome.exception.NotFoundException;
import com.smarthome.repository.ModeRepository;
import com.smarthome.repository.RoomRepository;
import com.smarthome.repository.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;

// расписание: раз в минуту смотрим, какой режим пора включить
@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final RoomRepository roomRepository;
    private final ModeRepository modeRepository;
    private final ModeApplyService modeApplyService;
    private final NotificationService notificationService;

    @Transactional(readOnly = true)
    public List<ScheduleResponse> findAll() {
        LocalDateTime now = LocalDateTime.now();
        return scheduleRepository.findAllByOrderByTime().stream().map(s -> ScheduleResponse.from(s, now)).toList();
    }

    @Transactional(readOnly = true)
    public ScheduleResponse findById(Long id) {
        return ScheduleResponse.from(getSchedule(id), LocalDateTime.now());
    }

    @Transactional
    public ScheduleResponse create(ScheduleRequest request) {
        Schedule schedule = new Schedule();
        fill(schedule, request);
        scheduleRepository.save(schedule);
        log.info("Created schedule id={} {} at {}", schedule.getId(), schedule.getMode().getType(), schedule.getTime());
        return ScheduleResponse.from(schedule, LocalDateTime.now());
    }

    @Transactional
    public ScheduleResponse update(Long id, ScheduleRequest request) {
        Schedule schedule = getSchedule(id);
        fill(schedule, request);
        log.info("Updated schedule id={}", id);
        return ScheduleResponse.from(schedule, LocalDateTime.now());
    }

    @Transactional
    public void delete(Long id) {
        scheduleRepository.delete(getSchedule(id));
        log.info("Deleted schedule id={}", id);
    }

    // проверка раз в минуту, в начале минуты
    @Scheduled(cron = "0 * * * * *")
    @Transactional
    public void runDue() {
        runDue(LocalDateTime.now());
    }

    // время передаётся параметром, чтобы можно было проверить в тесте
    @Transactional
    public int runDue(LocalDateTime now) {
        LocalTime minute = now.toLocalTime().truncatedTo(ChronoUnit.MINUTES);
        int started = 0;
        for (Schedule schedule : scheduleRepository.findByEnabledTrueAndTime(minute)) {
            if (!schedule.getDays().contains(now.getDayOfWeek()) || now.toLocalDate().equals(schedule.getLastRun())) {
                continue;
            }
            Room room = schedule.getRoom();
            room.setMode(schedule.getMode());
            modeApplyService.apply(room, schedule.getMode());
            schedule.setLastRun(now.toLocalDate());
            notificationService.send("SCHEDULE", "По расписанию в " + minute + " в комнате «" + room.getLocation()
                    + "» включён режим " + schedule.getMode().getType());
            started++;
        }
        if (started > 0) {
            log.info("Schedules started: {}", started);
        }
        return started;
    }

    private void fill(Schedule schedule, ScheduleRequest request) {
        Room room = roomRepository.findById(request.roomId())
                .orElseThrow(() -> new NotFoundException("комната", request.roomId()));
        Mode mode = modeRepository.findById(request.modeId())
                .orElseThrow(() -> new NotFoundException("режим", request.modeId()));
        schedule.setRoom(room);
        schedule.setMode(mode);
        schedule.setTime(request.time().truncatedTo(ChronoUnit.MINUTES));
        schedule.setDays(new HashSet<>(request.days()));
        schedule.setEnabled(request.enabled());
    }

    private Schedule getSchedule(Long id) {
        return scheduleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("расписание", id));
    }
}
