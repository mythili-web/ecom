package com.ecom.repository;

import com.ecom.domain.PaymentCategory;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the PaymentCategory entity.
 */
@SuppressWarnings("unused")
@Repository
public interface PaymentCategoryRepository extends JpaRepository<PaymentCategory, Long> {
    @Query("select paymentCategory from PaymentCategory paymentCategory where paymentCategory.createdBy.login = ?#{principal.username}")
    List<PaymentCategory> findByCreatedByIsCurrentUser();

    @Query("select paymentCategory from PaymentCategory paymentCategory where paymentCategory.modifiedBy.login = ?#{principal.username}")
    List<PaymentCategory> findByModifiedByIsCurrentUser();
}
