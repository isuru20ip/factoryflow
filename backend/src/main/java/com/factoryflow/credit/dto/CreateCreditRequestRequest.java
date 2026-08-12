package com.factoryflow.credit.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateCreditRequestRequest(

        @NotNull
        @Positive
        Long requestedAmountMinor,

        @NotBlank
        @Pattern(regexp = "^[A-Z]{3}$")
        String currency,

        @Size(max = 2000)
        String reason,

        UUID orderId

) {
}
