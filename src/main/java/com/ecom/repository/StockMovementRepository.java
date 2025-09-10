package com.ecom.repository;

import com.ecom.domain.StockMovement;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the StockMovement entity.
 */
@SuppressWarnings("unused")
@Repository
public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    @Query("select stockMovement from StockMovement stockMovement where stockMovement.createdBy.login = ?#{principal.username}")
    List<StockMovement> findByCreatedByIsCurrentUser();

    @Query("select stockMovement from StockMovement stockMovement where stockMovement.modifiedBy.login = ?#{principal.username}")
    List<StockMovement> findByModifiedByIsCurrentUser();
}
