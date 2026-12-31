package com.krewtrip.trip.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CreateTripRequest(
        @NotBlank(message = "Title is required")
        String title,

        String description,

        @NotBlank(message = "Destination is required")
        String destination,

        @NotNull(message = "Start date is required")
        LocalDate startDate,

        LocalDate endDate
) {
}
