package com.smarthome.repository;

import com.smarthome.entity.Device;
import com.smarthome.entity.DeviceType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeviceRepository extends JpaRepository<Device, Long> {

    List<Device> findByRoomIdOrderById(Long roomId);

    List<Device> findByActiveTrueAndTypeIn(List<DeviceType> types);
}
