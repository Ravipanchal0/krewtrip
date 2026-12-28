package com.krewtrip.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank
        @Email(message = "Email is not valid")
        String username,

        @NotBlank
        String password
) {
}
