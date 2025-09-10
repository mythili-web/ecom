package com.ecom.repository;

import com.ecom.domain.ReturnOrder;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ReturnOrder entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ReturnOrderRepository extends JpaRepository<ReturnOrder, Long> {
    @Query("select returnOrder from ReturnOrder returnOrder where returnOrder.createdBy.login = ?#{principal.username}")
    List<ReturnOrder> findByCreatedByIsCurrentUser();

    @Query("select returnOrder from ReturnOrder returnOrder where returnOrder.modifiedBy.login = ?#{principal.username}")
    List<ReturnOrder> findByModifiedByIsCurrentUser();
}
