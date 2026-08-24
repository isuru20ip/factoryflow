package com.factoryflow.catalog.dto;

import java.util.List;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String sku,
        String name,
        String description,
        boolean active,
        String imageUrl,
        List<ProductPriceResponse> prices
) {
}
