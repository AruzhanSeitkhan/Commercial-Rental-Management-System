package com.diploma.diploma_backend.property;

import com.diploma.diploma_backend.property.dto.PremiseRequest;
import com.diploma.diploma_backend.property.dto.PremiseResponse;
import com.diploma.diploma_backend.property.dto.UnavailablePeriodRequest;
import com.diploma.diploma_backend.property.dto.UnavailablePeriodResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/premises")
@RequiredArgsConstructor
@Tag(name = "Premises & Availability (FR02, FR04)", description = "Commercial premises, unavailable periods, and availability search")
public class PremiseController {

    private final PremiseService premiseService;

    @GetMapping
    public List<PremiseResponse> search(
            @RequestParam(required = false) Long propertyId,
            @RequestParam(required = false) PremiseType premiseType,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate availableFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate availableTo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate statusDate
    ) {
        return premiseService.search(propertyId, premiseType, code, availableFrom, availableTo, statusDate);
    }

    @GetMapping("/{id}")
    public PremiseResponse getById(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate statusDate
    ) {
        return premiseService.findById(id, statusDate);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('PROPERTY_OWNER', 'RENTAL_MANAGER')")
    public PremiseResponse create(@Valid @RequestBody PremiseRequest request) {
        return premiseService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PROPERTY_OWNER', 'RENTAL_MANAGER')")
    public PremiseResponse update(@PathVariable Long id, @Valid @RequestBody PremiseRequest request) {
        return premiseService.update(id, request);
    }

    @GetMapping("/{id}/unavailable-periods")
    public List<UnavailablePeriodResponse> getUnavailablePeriods(@PathVariable Long id) {
        return premiseService.getUnavailablePeriods(id);
    }

    @PostMapping("/{id}/unavailable-periods")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('PROPERTY_OWNER', 'RENTAL_MANAGER')")
    public UnavailablePeriodResponse addUnavailablePeriod(
            @PathVariable Long id,
            @Valid @RequestBody UnavailablePeriodRequest request
    ) {
        return premiseService.addUnavailablePeriod(id, request);
    }

    @DeleteMapping("/{id}/unavailable-periods/{periodId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('PROPERTY_OWNER', 'RENTAL_MANAGER')")
    public void deleteUnavailablePeriod(@PathVariable Long id, @PathVariable Long periodId) {
        premiseService.deleteUnavailablePeriod(id, periodId);
    }
}
