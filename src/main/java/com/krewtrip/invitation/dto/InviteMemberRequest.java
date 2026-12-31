package com.krewtrip.invitation.dto;

import com.krewtrip.enums.TripMemberRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record InviteMemberRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Enter valid email")
        String email,

        @NotNull(message = "Invitee role is required")
        TripMemberRole role
) {
}
