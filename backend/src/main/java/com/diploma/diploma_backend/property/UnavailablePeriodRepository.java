package com.diploma.diploma_backend.property;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface UnavailablePeriodRepository extends JpaRepository<UnavailablePeriod, Long> {

    List<UnavailablePeriod> findByPremiseIdOrderByStartDateAsc(Long premiseId);

    @Query("""
            SELECT COUNT(u) > 0 FROM UnavailablePeriod u
            WHERE u.premise.id = :premiseId
              AND u.startDate <= :endDate
              AND u.endDate >= :startDate
            """)
    boolean existsOverlapping(
            @Param("premiseId") Long premiseId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
