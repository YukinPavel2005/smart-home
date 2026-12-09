package com.smarthome.config;

import com.smarthome.entity.DeviceType;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;

// настройки автоматики из application.yml, раздел app.automation
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.automation")
public class AutomationProperties {

    private Map<DeviceType, Integer> autoOffMinutes = new EnumMap<>(DeviceType.class);

    private double roomPowerLimit = 4000;
}
