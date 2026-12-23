package com.diploma.diploma_backend.property.dto;

import com.diploma.diploma_backend.property.Premise;
import com.diploma.diploma_backend.property.PremiseStatus;
import com.diploma.diploma_backend.property.PremiseType;
import com.diploma.diploma_backend.property.RenovationCondition;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record PremiseResponse(
        Long id,
        Long propertyId,
        String propertyName,
        String propertyLocation,
        String code,
        PremiseType premiseType,
        BigDecimal areaSqm,
        Integer floor,
        RenovationCondition renovationCondition,
        PremiseStatus currentStatus,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static PremiseResponse from(Premise pr, PremiseStatus status) {
        return new PremiseResponse(
                pr.getId(),
                pr.getProperty().getId(),
                pr.getProperty().getName(),
                pr.getProperty().getLocation(),
                pr.getCode(),
                pr.getPremiseType(),
                pr.getAreaSqm(),
                pr.getFloor(),
                pr.getRenovationCondition(),
                status,
                pr.getCreatedAt(),
                pr.getUpdatedAt()
        );
    }
}
