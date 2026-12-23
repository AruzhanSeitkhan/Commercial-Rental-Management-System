package com.diploma.diploma_backend.property.dto;

import com.diploma.diploma_backend.property.PropertyType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PropertyRequest(
        @NotBlank(message = "Property name is required")
        String name,

        @NotBlank(message = "Address is required")
        String address,

        @NotBlank(message = "Location/district is required")
        String location,

        @NotNull(message = "Property type is required")
        PropertyType propertyType
) {
}
