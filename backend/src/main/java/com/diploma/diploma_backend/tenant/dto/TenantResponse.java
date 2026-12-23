package com.diploma.diploma_backend.tenant.dto;

import com.diploma.diploma_backend.tenant.Tenant;

import java.time.OffsetDateTime;
import java.util.List;

public record TenantResponse(
        Long id,
        String name,
        String phone,
        String email,
        String contactPerson,
        String notes,
        List<TenantAgreementSummary> agreements,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static TenantResponse from(Tenant t, List<TenantAgreementSummary> agreements) {
        return new TenantResponse(
                t.getId(),
                t.getName(),
                t.getPhone(),
                t.getEmail(),
                t.getContactPerson(),
                t.getNotes(),
                agreements,
                t.getCreatedAt(),
                t.getUpdatedAt()
        );
    }
}
