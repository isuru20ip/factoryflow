package com.factoryflow.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.scheduling")
public record SchedulingProperties(
        int defaultDailyCapacityUnits,
        int standardPriority,
        int fastTrackPriority,
        long standardMultiplierBasisPoints,
        long fastTrackMultiplierBasisPoints,
        int maxLookaheadDays
) {
}
