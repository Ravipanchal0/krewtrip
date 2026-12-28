package com.krewtrip.auth.dto;

public record AuthResponse(
        String accessToken,
        String tokenType
) {
}
