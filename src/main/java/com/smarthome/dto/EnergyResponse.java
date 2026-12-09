package com.smarthome.dto;

import java.time.LocalDateTime;

// энергия в кВт·ч, тариф в руб. за кВт·ч, стоимость в рублях
public record EnergyResponse(LocalDateTime from, LocalDateTime to, double energyKwh, double price, double cost) {
}
