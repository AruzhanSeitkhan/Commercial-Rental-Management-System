package com.diploma.diploma_backend.tenant;

import com.diploma.diploma_backend.agreement.LeaseAgreementRepository;
import com.diploma.diploma_backend.common.exception.ApiException;
import com.diploma.diploma_backend.tenant.dto.TenantAgreementSummary;
import com.diploma.diploma_backend.tenant.dto.TenantRequest;
import com.diploma.diploma_backend.tenant.dto.TenantResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TenantService {

    private final TenantRepository tenantRepository;
    private final LeaseAgreementRepository leaseAgreementRepository;

    @Transactional(readOnly = true)
    public List<TenantResponse> search(String search) {
        String normalized = (search == null || search.isBlank()) ? null : search.trim();
        return tenantRepository.search(normalized).stream()
                .map(t -> TenantResponse.from(t, List.of()))
                .toList();
    }

    @Transactional(readOnly = true)
    public TenantResponse findById(Long id) {
        Tenant tenant = getTenant(id);
        List<TenantAgreementSummary> agreements = leaseAgreementRepository.findByTenantIdOrderByStartDateDesc(id)
                .stream()
                .map(TenantAgreementSummary::from)
                .toList();
        return TenantResponse.from(tenant, agreements);
    }

    @Transactional
    public TenantResponse create(TenantRequest req) {
        validateContacts(req);
        Tenant tenant = Tenant.builder()
                .name(req.name().trim())
                .phone(trimOrNull(req.phone()))
                .email(trimOrNull(req.email()))
                .contactPerson(trimOrNull(req.contactPerson()))
                .notes(trimOrNull(req.notes()))
                .build();
        return TenantResponse.from(tenantRepository.save(tenant), List.of());
    }

    @Transactional
    public TenantResponse update(Long id, TenantRequest req) {
        validateContacts(req);
        Tenant tenant = getTenant(id);
        tenant.setName(req.name().trim());
        tenant.setPhone(trimOrNull(req.phone()));
        tenant.setEmail(trimOrNull(req.email()));
        tenant.setContactPerson(trimOrNull(req.contactPerson()));
        tenant.setNotes(trimOrNull(req.notes()));
        Tenant saved = tenantRepository.save(tenant);

        List<TenantAgreementSummary> agreements = leaseAgreementRepository.findByTenantIdOrderByStartDateDesc(id)
                .stream()
                .map(TenantAgreementSummary::from)
                .toList();
        return TenantResponse.from(saved, agreements);
    }

    private void validateContacts(TenantRequest req) {
        boolean hasPhone = req.phone() != null && !req.phone().isBlank();
        boolean hasEmail = req.email() != null && !req.email().isBlank();
        boolean hasContactPerson = req.contactPerson() != null && !req.contactPerson().isBlank();
        if (!hasPhone && !hasEmail && !hasContactPerson) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "At least one contact detail (phone, email, or contact person) is required");
        }
    }

    private Tenant getTenant(Long id) {
        return tenantRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tenant not found"));
    }

    private String trimOrNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
