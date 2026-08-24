package com.factoryflow.catalog.dto;

public record ProductPriceResponse(
        String currency,
        long unitPriceMinor
) {
}
