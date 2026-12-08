package com.smarthome.repository;

import com.smarthome.entity.Mode;
import com.smarthome.entity.ModeType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ModeRepository extends JpaRepository<Mode, Long> {

    List<Mode> findByDevicesId(Long deviceId);

    Optional<Mode> findByType(ModeType type);

    boolean existsByType(ModeType type);
}
