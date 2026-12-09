package com.smarthome.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

// показание устройства, из них строятся графики и отчёты
@Entity
@Table(name = "device_readings", indexes = @Index(columnList = "device_id, created_at"))
@Getter
@Setter
@NoArgsConstructor
public class DeviceReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "device_id")
    private Device device;

    private Double power;

    private boolean active;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
