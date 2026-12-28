package com.krewtrip.user.dto;

import com.krewtrip.enums.AccountStatus;
import com.krewtrip.enums.Role;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        Role role,
        AccountStatus status
) {
}
