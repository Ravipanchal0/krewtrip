package com.krewtrip.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UpdateUserRequest(
        @NotBlank(message = "fullName is required")
        String fullName,
        @NotBlank(message = "email is required")
        @Email(message = "Invalid email format")
        String email
) {
}
