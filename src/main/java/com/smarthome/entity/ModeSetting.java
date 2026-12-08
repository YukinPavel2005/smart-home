package com.smarthome.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// настройка режима: какой тип устройства на какой уровень (0 - выключить, 100 - на полную)
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ModeSetting {

    @Enumerated(EnumType.STRING)
    @Column(name = "device_type", nullable = false)
    private DeviceType deviceType;

    @Column(name = "target_value", nullable = false)
    private Double value;
}
