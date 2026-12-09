package com.smarthome.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

// режим (ужин, утро, учёба): на какой уровень поставить каждый тип устройств
@Entity
@Table(name = "modes")
@Getter
@Setter
@NoArgsConstructor
public class Mode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ModeType type;

    // если список пустой, режим действует на все устройства комнаты
    @ManyToMany
    @JoinTable(name = "mode_devices",
            joinColumns = @JoinColumn(name = "mode_id"),
            inverseJoinColumns = @JoinColumn(name = "device_id"))
    private List<Device> devices = new ArrayList<>();

    // настройки лежат в отдельной таблице mode_settings, своей сущности у них нет
    @ElementCollection
    @CollectionTable(name = "mode_settings", joinColumns = @JoinColumn(name = "mode_id"))
    private List<ModeSetting> settings = new ArrayList<>();
}
