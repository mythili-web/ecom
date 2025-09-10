package com.ecom.repository;

import com.ecom.domain.StatusHistory;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the StatusHistory entity.
 */
@SuppressWarnings("unused")
@Repository
public interface StatusHistoryRepository extends JpaRepository<StatusHistory, Long> {
    @Query("select statusHistory from StatusHistory statusHistory where statusHistory.createdBy.login = ?#{principal.username}")
    List<StatusHistory> findByCreatedByIsCurrentUser();

    @Query("select statusHistory from StatusHistory statusHistory where statusHistory.modifiedBy.login = ?#{principal.username}")
    List<StatusHistory> findByModifiedByIsCurrentUser();

    @Query("select statusHistory from StatusHistory statusHistory where statusHistory.changedBy.login = ?#{principal.username}")
    List<StatusHistory> findByChangedByIsCurrentUser();
}
