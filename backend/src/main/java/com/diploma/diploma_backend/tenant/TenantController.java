package com.diploma.diploma_backend.tenant;

import com.diploma.diploma_backend.tenant.dto.TenantRequest;
import com.diploma.diploma_backend.tenant.dto.TenantResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tenants")
@RequiredArgsConstructor
@Tag(name = "Tenants (FR03, FR04)", description = "Tenant profiles and related lease agreements")
public class TenantController {

    private final TenantService tenantService;

    @GetMapping
    public List<TenantResponse> search(@RequestParam(required = false) String search) {
        return tenantService.search(search);
    }

    @GetMapping("/{id}")
    public TenantResponse getById(@PathVariable Long id) {
        return tenantService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('RENTAL_MANAGER')")
    public TenantResponse create(@Valid @RequestBody TenantRequest request) {
        return tenantService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('RENTAL_MANAGER')")
    public TenantResponse update(@PathVariable Long id, @Valid @RequestBody TenantRequest request) {
        return tenantService.update(id, request);
    }
}
