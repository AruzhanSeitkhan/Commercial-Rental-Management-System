package com.diploma.diploma_backend.property.dto;

import com.diploma.diploma_backend.property.UnavailablePeriod;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record UnavailablePeriodResponse(
        Long id,
        Long premiseId,
        LocalDate startDate,
        LocalDate endDate,
        String reason,
        OffsetDateTime createdAt
) {
    public static UnavailablePeriodResponse from(UnavailablePeriod u) {
        return new UnavailablePeriodResponse(
                u.getId(),
                u.getPremise().getId(),
                u.getStartDate(),
                u.getEndDate(),
                u.getReason(),
                u.getCreatedAt()
        );
    }
}
