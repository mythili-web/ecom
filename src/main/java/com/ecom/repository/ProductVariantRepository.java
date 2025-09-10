package com.ecom.repository;

import com.ecom.domain.ProductVariant;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ProductVariant entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ProductVariantRepository extends JpaRepository<ProductVariant, Long> {
    @Query("select productVariant from ProductVariant productVariant where productVariant.createdBy.login = ?#{principal.username}")
    List<ProductVariant> findByCreatedByIsCurrentUser();

    @Query("select productVariant from ProductVariant productVariant where productVariant.modifiedBy.login = ?#{principal.username}")
    List<ProductVariant> findByModifiedByIsCurrentUser();
}
