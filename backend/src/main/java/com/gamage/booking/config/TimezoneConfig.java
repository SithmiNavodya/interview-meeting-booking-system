package com.gamage.booking.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;
import java.util.TimeZone;

/**
 * Configures the application default timezone to Asia/Colombo.
 */
@Configuration
public class TimezoneConfig {

    @Value("${app.timezone:Asia/Colombo}")
    private String appTimezone;

    @PostConstruct
    public void init() {
        TimeZone.setDefault(TimeZone.getTimeZone(appTimezone));
    }

    @Bean
    public ZoneId appZoneId() {
        return ZoneId.of(appTimezone);
    }

    @Bean
    public Clock appClock(ZoneId appZoneId) {
        return Clock.system(appZoneId);
    }
}
