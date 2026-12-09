package com.smarthome.repository;

import com.smarthome.entity.DeviceReading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

// Spring Data сам строит запрос по названию метода, SQL писать не нужно
public interface DeviceReadingRepository extends JpaRepository<DeviceReading, Long> {

    List<DeviceReading> findByDeviceIdOrderByCreatedAtDesc(Long deviceId);

    List<DeviceReading> findByDeviceIdAndCreatedAtBetweenOrderByCreatedAt(Long deviceId, LocalDateTime from, LocalDateTime to);

    Optional<DeviceReading> findFirstByDeviceIdOrderByCreatedAtDesc(Long deviceId);

    Optional<DeviceReading> findFirstByDeviceIdAndCreatedAtBeforeOrderByCreatedAtDesc(Long deviceId, LocalDateTime before);

    Optional<DeviceReading> findFirstByDeviceIdAndActiveFalseOrderByCreatedAtDesc(Long deviceId);

    Optional<DeviceReading> findFirstByDeviceIdAndActiveTrueAndCreatedAtAfterOrderByCreatedAt(Long deviceId, LocalDateTime after);

    Optional<DeviceReading> findFirstByDeviceIdAndActiveTrueOrderByCreatedAt(Long deviceId);

    @Modifying
    @Query("delete from DeviceReading r where r.device.id = :deviceId")
    void deleteAllByDeviceId(Long deviceId);
}
