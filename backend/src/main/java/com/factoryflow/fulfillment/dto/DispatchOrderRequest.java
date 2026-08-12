package com.factoryflow.fulfillment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DispatchOrderRequest(

        @NotBlank
        @Size(max = 100)
        String courier,

        @NotBlank
        @Size(max = 100)
        String trackingNumber

) {
}
