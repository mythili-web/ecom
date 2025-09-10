package com.ecom.repository;

import com.ecom.domain.SupportMetrics;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the SupportMetrics entity.
 */
@SuppressWarnings("unused")
@Repository
public interface SupportMetricsRepository extends JpaRepository<SupportMetrics, Long> {
    @Query("select supportMetrics from SupportMetrics supportMetrics where supportMetrics.createdBy.login = ?#{principal.username}")
    List<SupportMetrics> findByCreatedByIsCurrentUser();

    @Query("select supportMetrics from SupportMetrics supportMetrics where supportMetrics.modifiedBy.login = ?#{principal.username}")
    List<SupportMetrics> findByModifiedByIsCurrentUser();
}
