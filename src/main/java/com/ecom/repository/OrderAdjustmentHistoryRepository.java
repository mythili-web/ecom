package com.ecom.repository;

import com.ecom.domain.OrderAdjustmentHistory;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the OrderAdjustmentHistory entity.
 */
@SuppressWarnings("unused")
@Repository
public interface OrderAdjustmentHistoryRepository extends JpaRepository<OrderAdjustmentHistory, Long> {
    @Query(
        "select orderAdjustmentHistory from OrderAdjustmentHistory orderAdjustmentHistory where orderAdjustmentHistory.appliedBy.login = ?#{principal.username}"
    )
    List<OrderAdjustmentHistory> findByAppliedByIsCurrentUser();

    @Query(
        "select orderAdjustmentHistory from OrderAdjustmentHistory orderAdjustmentHistory where orderAdjustmentHistory.reversedBy.login = ?#{principal.username}"
    )
    List<OrderAdjustmentHistory> findByReversedByIsCurrentUser();

    @Query(
        "select orderAdjustmentHistory from OrderAdjustmentHistory orderAdjustmentHistory where orderAdjustmentHistory.createdBy.login = ?#{principal.username}"
    )
    List<OrderAdjustmentHistory> findByCreatedByIsCurrentUser();

    @Query(
        "select orderAdjustmentHistory from OrderAdjustmentHistory orderAdjustmentHistory where orderAdjustmentHistory.modifiedBy.login = ?#{principal.username}"
    )
    List<OrderAdjustmentHistory> findByModifiedByIsCurrentUser();
}
