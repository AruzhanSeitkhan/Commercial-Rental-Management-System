package com.diploma.diploma_backend.property.dto;

import com.diploma.diploma_backend.property.Property;
import com.diploma.diploma_backend.property.PropertyType;

import java.time.OffsetDateTime;

public record PropertyResponse(
        Long id,
        String name,
        String address,
        String location,
        PropertyType propertyType,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static PropertyResponse from(Property p) {
        return new PropertyResponse(
                p.getId(),
                p.getName(),
                p.getAddress(),
                p.getLocation(),
                p.getPropertyType(),
                p.getCreatedAt(),
                p.getUpdatedAt()
        );
    }
}
