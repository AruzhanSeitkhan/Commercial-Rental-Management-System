package com.diploma.diploma_backend.property;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PropertyRepository extends JpaRepository<Property, Long> {

    @Query("""
            SELECT p FROM Property p
            WHERE (:search IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(p.address) LIKE LOWER(CONCAT('%', :search, '%')))
              AND (:location IS NULL OR LOWER(p.location) = LOWER(:location))
              AND (:propertyType IS NULL OR p.propertyType = :propertyType)
            ORDER BY p.name ASC
            """)
    List<Property> search(
            @Param("search") String search,
            @Param("location") String location,
            @Param("propertyType") PropertyType propertyType
    );
}
