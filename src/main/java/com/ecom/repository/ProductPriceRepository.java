package com.ecom.repository;

import com.ecom.domain.ProductPrice;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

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
}
