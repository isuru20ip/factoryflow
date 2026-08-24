package com.factoryflow.identity.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request body for updating the currently authenticated user's profile.
 * At least one of {@code email} or {@code newPassword} should be provided,
 * but {@code currentPassword} is always required for identity confirmation.
 */
public record UpdateMeRequest(

        @Email(message = "Must be a valid email address.")
        @Size(max = 255, message = "Email must not exceed 255 characters.")
        String email,

        @Size(min = 8, max = 128, message = "New password must be between 8 and 128 characters.")
        String newPassword,

        @NotBlank(message = "Current password is required to confirm your identity.")
        String currentPassword
) {
}
