package com.diploma.diploma_backend.tenant.dto;

import com.diploma.diploma_backend.agreement.AgreementStatus;
import com.diploma.diploma_backend.agreement.LeaseAgreement;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TenantAgreementSummary(
        Long id,
        String agreementNumber,
        Long premiseId,
        String premiseCode,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal monthlyRentKzt,
        AgreementStatus status
) {
    public static TenantAgreementSummary from(LeaseAgreement a) {
        return new TenantAgreementSummary(
                a.getId(),
                a.getAgreementNumber(),
                a.getPremise().getId(),
                a.getPremise().getCode(),
                a.getStartDate(),
                a.getEndDate(),
                a.getMonthlyRentKzt(),
                a.getStatus()
        );
    }
}
