package com.ecom.repository;

import com.ecom.domain.ProductMediaVariant;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ProductMediaVariant entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ProductMediaVariantRepository extends JpaRepository<ProductMediaVariant, Long> {
    @Query(
        "select productMediaVariant from ProductMediaVariant productMediaVariant where productMediaVariant.createdBy.login = ?#{principal.username}"
    )
    List<ProductMediaVariant> findByCreatedByIsCurrentUser();

    @Query(
        "select productMediaVariant from ProductMediaVariant productMediaVariant where productMediaVariant.modifiedBy.login = ?#{principal.username}"
    )
    List<ProductMediaVariant> findByModifiedByIsCurrentUser();
}
