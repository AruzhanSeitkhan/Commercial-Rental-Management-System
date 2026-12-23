package com.diploma.diploma_backend.tenant;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TenantRepository extends JpaRepository<Tenant, Long> {

    @Query("""
            SELECT t FROM Tenant t
            WHERE (:search IS NULL OR LOWER(t.name) LIKE LOWER(CONCAT('%', :search, '%')))
            ORDER BY t.name ASC
            """)
    List<Tenant> search(@Param("search") String search);
}
