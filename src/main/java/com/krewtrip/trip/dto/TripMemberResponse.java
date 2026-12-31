package com.krewtrip.trip.dto;

import com.krewtrip.enums.TripMemberRole;

import java.time.LocalDateTime;

public record TripMemberResponse(
        Long id,
        String fullName,
        String email,
        TripMemberRole role,
        LocalDateTime joinedAt

) {
}
