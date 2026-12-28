package com.krewtrip.user.dto;

import com.krewtrip.enums.AccountStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateUserAccountStatusRequest(
        @NotNull(message = "Account status is required")
        AccountStatus status
) {
}
