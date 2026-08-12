package com.factoryflow.order.service;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@Component
public class OrderNumberGenerator {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private final SecureRandom secureRandom = new SecureRandom();

    public String generate() {
        String timestamp = LocalDateTime.now(ZoneOffset.UTC).format(FORMATTER);
        int suffix = secureRandom.nextInt(9000) + 1000;

        return "ORD-%s-%d".formatted(timestamp, suffix);
    }
}
