package com.smarthome.repository;

import com.smarthome.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalTime;
import java.util.List;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    List<Schedule> findByEnabledTrueAndTime(LocalTime time);

    List<Schedule> findByRoomId(Long roomId);

    List<Schedule> findByModeId(Long modeId);

    List<Schedule> findAllByOrderByTime();
}
