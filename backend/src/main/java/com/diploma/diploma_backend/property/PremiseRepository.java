package com.diploma.diploma_backend.property;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PremiseRepository extends JpaRepository<Premise, Long> {

    boolean existsByPropertyIdAndCodeIgnoreCase(Long propertyId, String code);

    boolean existsByPropertyIdAndCodeIgnoreCaseAndIdNot(Long propertyId, String code, Long id);

    @Query("""
            SELECT pr FROM Premise pr JOIN FETCH pr.property
            WHERE (:propertyId IS NULL OR pr.property.id = :propertyId)
              AND (:premiseType IS NULL OR pr.premiseType = :premiseType)
              AND (:code IS NULL OR LOWER(pr.code) LIKE LOWER(CONCAT('%', :code, '%')))
            ORDER BY pr.property.id ASC, pr.code ASC
            """)
    List<Premise> search(
            @Param("propertyId") Long propertyId,
            @Param("premiseType") PremiseType premiseType,
            @Param("code") String code
    );
}
