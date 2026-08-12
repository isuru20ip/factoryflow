package com.factoryflow.identity.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank
        @Size(min = 3, max = 50)
        String username,

        @NotBlank
        @Email
        String email,

        @NotBlank
        @Size(min = 8, max = 20)
        String password,

        @NotNull
        Role role

) {
    /**
     * The roles that a self-registering user may request.
     *
     * <p>This is intentionally a <strong>subset</strong> of {@link com.factoryflow.identity.entity.enums.RoleName}.
     * Only buyer-facing roles are allowed during self-registration.
     * Privileged roles ({@code OWNER}, {@code MANAGER}, {@code WAREHOUSE}, {@code DELIVERY})
     * must be assigned by an administrator after account creation.
     */
    public enum Role {
        BUYER_LOCAL,
        BUYER_OVERSEAS
    }
}