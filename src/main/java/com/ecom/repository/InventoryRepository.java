package com.ecom.repository;

import com.ecom.domain.Inventory;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Inventory entity.
 */
@SuppressWarnings("unused")
@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    @Query("select inventory from Inventory inventory where inventory.createdBy.login = ?#{principal.username}")
    List<Inventory> findByCreatedByIsCurrentUser();

    @Query("select inventory from Inventory inventory where inventory.modifiedBy.login = ?#{principal.username}")
    List<Inventory> findByModifiedByIsCurrentUser();
}
