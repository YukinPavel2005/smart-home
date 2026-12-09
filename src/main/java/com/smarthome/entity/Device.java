package com.smarthome.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// устройство в комнате: свет, кофемашина, колонки, чайник, микроволновка
@Entity
@Table(name = "devices")
@Getter
@Setter
@NoArgsConstructor
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id")
    private Room room;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeviceType type;

    // мощность в ваттах, когда устройство работает на 100%
    private Double power;

    // в задании поле называется isActive, у меня active,
    // тогда Lombok делает обычный геттер isActive(), а в базе колонка is_active
    @Column(name = "is_active")
    private boolean active;
}
