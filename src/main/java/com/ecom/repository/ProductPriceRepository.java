package com.ecom.repository;

import com.ecom.domain.ProductPrice;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Spring Data JPA repository for the ProductPrice entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ProductPriceRepository extends JpaRepository<ProductPrice, Long>, JpaSpecificationExecutor<ProductPrice> {
    @Query("select productPrice from ProductPrice productPrice where productPrice.createdBy.login = ?#{principal.username}")
    List<ProductPrice> findByCreatedByIsCurrentUser();

    @Query("select productPrice from ProductPrice productPrice where productPrice.modifiedBy.login = ?#{principal.username}")
    List<ProductPrice> findByModifiedByIsCurrentUser();

    @Query("SELECT p FROM ProductPrice p WHERE p.product.id = :productId AND p.country.id = :countryId AND p.isActive = true")
    Optional<ProductPrice> findActiveByProductIdAndCountryId(@Param("productId") Long productId, @Param("countryId") Long countryId);
}
