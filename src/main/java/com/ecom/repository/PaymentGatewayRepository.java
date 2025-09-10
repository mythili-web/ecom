package com.ecom.repository;

import com.ecom.domain.PaymentGateway;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the PaymentGateway entity.
 */
@SuppressWarnings("unused")
@Repository
public interface PaymentGatewayRepository extends JpaRepository<PaymentGateway, Long> {
    @Query("select paymentGateway from PaymentGateway paymentGateway where paymentGateway.createdBy.login = ?#{principal.username}")
    List<PaymentGateway> findByCreatedByIsCurrentUser();

    @Query("select paymentGateway from PaymentGateway paymentGateway where paymentGateway.modifiedBy.login = ?#{principal.username}")
    List<PaymentGateway> findByModifiedByIsCurrentUser();
}
