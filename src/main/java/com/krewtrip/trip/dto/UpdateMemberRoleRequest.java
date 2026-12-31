package com.krewtrip.trip.dto;

import com.krewtrip.enums.TripMemberRole;
import jakarta.validation.constraints.NotNull;

public record UpdateMemberRoleRequest(
        @NotNull(message = "Role is required")
        TripMemberRole role

) {
}
