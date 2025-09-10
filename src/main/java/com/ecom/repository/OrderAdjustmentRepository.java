package com.ecom.repository;

import com.ecom.domain.OrderAdjustment;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the OrderAdjustment entity.
 */
@SuppressWarnings("unused")
@Repository
public interface OrderAdjustmentRepository extends JpaRepository<OrderAdjustment, Long> {
    @Query("select orderAdjustment from OrderAdjustment orderAdjustment where orderAdjustment.createdBy.login = ?#{principal.username}")
    List<OrderAdjustment> findByCreatedByIsCurrentUser();

    @Query("select orderAdjustment from OrderAdjustment orderAdjustment where orderAdjustment.approvedBy.login = ?#{principal.username}")
    List<OrderAdjustment> findByApprovedByIsCurrentUser();
}
