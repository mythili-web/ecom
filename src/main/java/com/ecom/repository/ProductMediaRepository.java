package com.ecom.repository;

import com.ecom.domain.ProductMedia;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ProductMedia entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ProductMediaRepository extends JpaRepository<ProductMedia, Long> {
    @Query("select productMedia from ProductMedia productMedia where productMedia.createdBy.login = ?#{principal.username}")
    List<ProductMedia> findByCreatedByIsCurrentUser();

    @Query("select productMedia from ProductMedia productMedia where productMedia.modifiedBy.login = ?#{principal.username}")
    List<ProductMedia> findByModifiedByIsCurrentUser();

    @Query("SELECT m FROM ProductMedia m WHERE m.product.id = :productId AND m.isActive = true")
    List<ProductMedia> findActiveByProductId(Long productId);
}
