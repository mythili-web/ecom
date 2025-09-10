package com.ecom.repository;

import com.ecom.domain.ProductAttribute;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ProductAttribute entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ProductAttributeRepository extends JpaRepository<ProductAttribute, Long> {
    @Query("select productAttribute from ProductAttribute productAttribute where productAttribute.createdBy.login = ?#{principal.username}")
    List<ProductAttribute> findByCreatedByIsCurrentUser();

    @Query(
        "select productAttribute from ProductAttribute productAttribute where productAttribute.modifiedBy.login = ?#{principal.username}"
    )
    List<ProductAttribute> findByModifiedByIsCurrentUser();
}
