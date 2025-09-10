package com.ecom.repository;

import com.ecom.domain.Product;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Product entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    @Query("select product from Product product where product.createdBy.login = ?#{principal.username}")
    List<Product> findByCreatedByIsCurrentUser();

    @Query("select product from Product product where product.modifiedBy.login = ?#{principal.username}")
    List<Product> findByModifiedByIsCurrentUser();
}
