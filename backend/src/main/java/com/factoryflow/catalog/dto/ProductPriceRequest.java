package com.factoryflow.catalog.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProductPriceRequest(
        @NotBlank
        @Size(min = 3, max = 3)
        String currency,

        @Min(0)
        long unitPriceMinor
) {
}
