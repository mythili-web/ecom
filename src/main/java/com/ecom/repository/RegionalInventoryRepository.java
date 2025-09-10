package com.ecom.repository;

import com.ecom.domain.RegionalInventory;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the RegionalInventory entity.
 */
@SuppressWarnings("unused")
@Repository
public interface RegionalInventoryRepository extends JpaRepository<RegionalInventory, Long>, JpaSpecificationExecutor<RegionalInventory> {}
