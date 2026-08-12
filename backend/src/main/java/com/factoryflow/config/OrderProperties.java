package com.factoryflow.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.order")
public record OrderProperties(
        String baseCurrency,
        long fastTrackFeeBasisPoints
) {
}
