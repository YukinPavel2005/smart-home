package com.smarthome.repository;

import com.smarthome.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Long> {

    List<Room> findByManagerId(Long managerId);

    List<Room> findByModeId(Long modeId);
}
