package com.smarthome.repository;

import com.smarthome.entity.Mode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ModeRepository extends JpaRepository<Mode, Long> {

    List<Mode> findByDevicesId(Long deviceId);
}
