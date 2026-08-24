package com.factoryflow.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductUpdateRequest(
        @NotBlank
        String name,

        String description,

        @NotNull
        Boolean active,

        @org.hibernate.validator.constraints.URL(message = "Image URL must be a valid URL.")
        @Size(max = 2048, message = "Image URL must not exceed 2048 characters.")
        String imageUrl
) {
}
