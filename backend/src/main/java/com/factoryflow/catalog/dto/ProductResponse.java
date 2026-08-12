package com.factoryflow.catalog.dto;

import java.util.UUID;

public record ProductResponse(
        UUID id,
        String sku,
        String name,
        String description,
        boolean active
) {
}
