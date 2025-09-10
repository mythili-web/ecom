package com.ecom.repository;

import com.ecom.domain.ProductAvailability;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ProductAvailability entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ProductAvailabilityRepository
    extends JpaRepository<ProductAvailability, Long>, JpaSpecificationExecutor<ProductAvailability> {
    @Query(
        "select productAvailability from ProductAvailability productAvailability where productAvailability.createdBy.login = ?#{principal.username}"
    )
    List<ProductAvailability> findByCreatedByIsCurrentUser();

    @Query(
        "select productAvailability from ProductAvailability productAvailability where productAvailability.modifiedBy.login = ?#{principal.username}"
    )
    List<ProductAvailability> findByModifiedByIsCurrentUser();
}
