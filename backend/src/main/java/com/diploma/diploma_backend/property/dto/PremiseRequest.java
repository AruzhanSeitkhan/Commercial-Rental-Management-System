package com.diploma.diploma_backend.property.dto;

import com.diploma.diploma_backend.property.PremiseType;
import com.diploma.diploma_backend.property.RenovationCondition;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record PremiseRequest(
        @NotNull(message = "Property ID is required")
        Long propertyId,

        @NotBlank(message = "Premise code is required")
        String code,

        @NotNull(message = "Premise type is required")
        PremiseType premiseType,

        @NotNull(message = "Area is required")
        @DecimalMin(value = "0.01", message = "Area must be positive")
        BigDecimal areaSqm,

        Integer floor,

        RenovationCondition renovationCondition
) {
}
