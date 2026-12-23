package com.diploma.diploma_backend.agreement;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface LeaseAgreementRepository extends JpaRepository<LeaseAgreement, Long> {

    List<LeaseAgreement> findByTenantIdOrderByStartDateDesc(Long tenantId);

    @Query("""
            SELECT COUNT(a) > 0 FROM LeaseAgreement a
            WHERE a.premise.id = :premiseId
              AND a.status = 'CONFIRMED'
              AND a.startDate <= :endDate
              AND a.endDate >= :startDate
            """)
    boolean existsOverlappingConfirmed(
            @Param("premiseId") Long premiseId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
