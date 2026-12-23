package com.diploma.diploma_backend.tenant.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record TenantRequest(
        @NotBlank(message = "Tenant name is required")
        String name,

        String phone,

        @Email(message = "Invalid email format")
        String email,

        String contactPerson,

        String notes
) {
}
