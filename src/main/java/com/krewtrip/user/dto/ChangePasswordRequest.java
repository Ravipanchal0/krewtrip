package com.krewtrip.user.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ChangePasswordRequest(
        @NotBlank(message = "Old Password is required")
        String oldPassword,
        @NotBlank(message = "New Password is required")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^a-zA-Z0-9])\\S{8,64}$",
                message = "Password must be 8-64 characters with uppercase, lowercase, number and special character, and no spaces")
        String newPassword,

        @NotBlank(message = "Confirm Password is required")
        String confirmPassword
) {
        @AssertTrue(message = "New password and confirm password do not match")
        public boolean isPasswordConfirmed() {
                return newPassword != null && newPassword.equals(confirmPassword);
        }
}
