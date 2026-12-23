package com.diploma.diploma_backend.property.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record UnavailablePeriodRequest(
        @NotNull(message = "Start date is required")
        LocalDate startDate,

        @NotNull(message = "End date is required")
        LocalDate endDate,

        String reason
) {
}
