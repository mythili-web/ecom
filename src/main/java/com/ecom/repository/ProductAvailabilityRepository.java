package com.ecom.repository;

import com.ecom.domain.ProductAvailability;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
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

    @Query("select pa from ProductAvailability pa where pa.product.id = :productId and pa.country.id = :countryId")
    Optional<ProductAvailability> findByProductIdAndCountryId(@Param("productId") Long productId, @Param("countryId") Long countryId);
}
