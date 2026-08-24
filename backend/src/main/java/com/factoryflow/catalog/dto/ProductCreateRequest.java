package com.factoryflow.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProductCreateRequest(
        @NotBlank
        @Size(max = 100)
        String sku,

        @NotBlank
        String name,

        String description,

        @org.hibernate.validator.constraints.URL(message = "Image URL must be a valid URL.")
        @Size(max = 2048, message = "Image URL must not exceed 2048 characters.")
        String imageUrl
) {
}
