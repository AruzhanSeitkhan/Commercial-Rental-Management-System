package com.diploma.diploma_backend.property;

import com.diploma.diploma_backend.agreement.LeaseAgreementRepository;
import com.diploma.diploma_backend.common.exception.ApiException;
import com.diploma.diploma_backend.property.dto.PremiseRequest;
import com.diploma.diploma_backend.property.dto.PremiseResponse;
import com.diploma.diploma_backend.property.dto.UnavailablePeriodRequest;
import com.diploma.diploma_backend.property.dto.UnavailablePeriodResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PremiseService {

    private final PremiseRepository premiseRepository;
    private final PropertyRepository propertyRepository;
    private final UnavailablePeriodRepository unavailablePeriodRepository;
    private final LeaseAgreementRepository leaseAgreementRepository;

    @Transactional(readOnly = true)
    public List<PremiseResponse> search(
            Long propertyId,
            PremiseType premiseType,
            String code,
            LocalDate availableFrom,
            LocalDate availableTo,
            LocalDate statusDate
    ) {
        if ((availableFrom != null && availableTo == null) || (availableFrom == null && availableTo != null)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Both availableFrom and availableTo must be provided together");
        }
        if (availableFrom != null && availableTo.isBefore(availableFrom)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "availableTo must be on or after availableFrom");
        }

        LocalDate checkDate = (statusDate != null) ? statusDate : LocalDate.now();
        String normalizedCode = (code == null || code.isBlank()) ? null : code.trim();

        return premiseRepository.search(propertyId, premiseType, normalizedCode).stream()
                .filter(premise -> {
                    if (availableFrom == null) {
                        return true;
                    }
                    boolean hasOverlapLease = leaseAgreementRepository.existsOverlappingConfirmed(
                            premise.getId(), availableFrom, availableTo);
                    boolean hasUnavailable = unavailablePeriodRepository.existsOverlapping(
                            premise.getId(), availableFrom, availableTo);
                    return !hasOverlapLease && !hasUnavailable;
                })
                .map(premise -> PremiseResponse.from(premise, computeStatus(premise.getId(), checkDate)))
                .toList();
    }

    @Transactional(readOnly = true)
    public PremiseResponse findById(Long id, LocalDate statusDate) {
        Premise premise = getPremise(id);
        LocalDate checkDate = (statusDate != null) ? statusDate : LocalDate.now();
        return PremiseResponse.from(premise, computeStatus(premise.getId(), checkDate));
    }

    @Transactional
    public PremiseResponse create(PremiseRequest req) {
        Property property = propertyRepository.findById(req.propertyId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Property not found"));

        String normalizedCode = req.code().trim();
        if (premiseRepository.existsByPropertyIdAndCodeIgnoreCase(property.getId(), normalizedCode)) {
            throw new ApiException(HttpStatus.CONFLICT, "Premise code already exists in this property");
        }

        Premise premise = Premise.builder()
                .property(property)
                .code(normalizedCode)
                .premiseType(req.premiseType())
                .areaSqm(req.areaSqm())
                .floor(req.floor())
                .renovationCondition(req.renovationCondition())
                .build();

        Premise saved = premiseRepository.save(premise);
        return PremiseResponse.from(saved, PremiseStatus.AVAILABLE);
    }

    @Transactional
    public PremiseResponse update(Long id, PremiseRequest req) {
        Premise premise = getPremise(id);
        Property property = propertyRepository.findById(req.propertyId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Property not found"));

        String normalizedCode = req.code().trim();
        if (premiseRepository.existsByPropertyIdAndCodeIgnoreCaseAndIdNot(property.getId(), normalizedCode, id)) {
            throw new ApiException(HttpStatus.CONFLICT, "Premise code already exists in this property");
        }

        premise.setProperty(property);
        premise.setCode(normalizedCode);
        premise.setPremiseType(req.premiseType());
        premise.setAreaSqm(req.areaSqm());
        premise.setFloor(req.floor());
        premise.setRenovationCondition(req.renovationCondition());

        Premise saved = premiseRepository.save(premise);
        return PremiseResponse.from(saved, computeStatus(saved.getId(), LocalDate.now()));
    }

    @Transactional(readOnly = true)
    public List<UnavailablePeriodResponse> getUnavailablePeriods(Long premiseId) {
        getPremise(premiseId);
        return unavailablePeriodRepository.findByPremiseIdOrderByStartDateAsc(premiseId).stream()
                .map(UnavailablePeriodResponse::from)
                .toList();
    }

    @Transactional
    public UnavailablePeriodResponse addUnavailablePeriod(Long premiseId, UnavailablePeriodRequest req) {
        Premise premise = getPremise(premiseId);
        if (req.endDate().isBefore(req.startDate())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "End date must be on or after start date");
        }
        if (leaseAgreementRepository.existsOverlappingConfirmed(premiseId, req.startDate(), req.endDate())) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Unavailable period conflicts with an existing confirmed lease agreement");
        }

        UnavailablePeriod period = UnavailablePeriod.builder()
                .premise(premise)
                .startDate(req.startDate())
                .endDate(req.endDate())
                .reason(req.reason() != null ? req.reason().trim() : null)
                .build();
        return UnavailablePeriodResponse.from(unavailablePeriodRepository.save(period));
    }

    @Transactional
    public void deleteUnavailablePeriod(Long premiseId, Long periodId) {
        UnavailablePeriod period = unavailablePeriodRepository.findById(periodId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Unavailable period not found"));
        if (!period.getPremise().getId().equals(premiseId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Unavailable period does not belong to this premise");
        }
        unavailablePeriodRepository.delete(period);
    }

    private PremiseStatus computeStatus(Long premiseId, LocalDate date) {
        if (unavailablePeriodRepository.existsOverlapping(premiseId, date, date)) {
            return PremiseStatus.UNAVAILABLE;
        }
        if (leaseAgreementRepository.existsOverlappingConfirmed(premiseId, date, date)) {
            return PremiseStatus.OCCUPIED;
        }
        return PremiseStatus.AVAILABLE;
    }

    private Premise getPremise(Long id) {
        return premiseRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Premise not found"));
    }
}
