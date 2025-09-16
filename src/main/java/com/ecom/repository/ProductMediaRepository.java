package com.ecom.repository;

import com.ecom.domain.ProductMedia;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ProductMedia entity.
 */
@Repository
public interface ProductMediaRepository extends JpaRepository<ProductMedia, Long> {
    @Query("select productMedia from ProductMedia productMedia where productMedia.createdBy.login = ?#{principal.username}")
    List<ProductMedia> findByCreatedByIsCurrentUser();

    @Query("select productMedia from ProductMedia productMedia where productMedia.modifiedBy.login = ?#{principal.username}")
    List<ProductMedia> findByModifiedByIsCurrentUser();

    List<ProductMedia> findByProductIdAndIsActiveOrderBySortOrderAsc(Long productId, Boolean isActive);

    @Query(
        "SELECT pm FROM ProductMedia pm WHERE pm.product.id = :productId AND pm.isActive = true AND pm.isMain = true ORDER BY pm.sortOrder ASC"
    )
    List<ProductMedia> findMainByProductId(@Param("productId") Long productId);

    @Query(
        "SELECT pm FROM ProductMedia pm WHERE pm.product.id IN :productIds AND pm.isActive = true AND pm.isMain = true ORDER BY pm.product.id, pm.sortOrder ASC"
    )
    List<ProductMedia> findMainByProductIds(@Param("productIds") List<Long> productIds);
}
