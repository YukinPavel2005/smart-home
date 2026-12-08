package com.smarthome.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

// в тестах отключается, чтобы задачи по времени не мешали
@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "app.scheduling", havingValue = "true", matchIfMissing = true)
public class SchedulingConfig {
}
