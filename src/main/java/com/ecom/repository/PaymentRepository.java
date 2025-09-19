package com.ecom.repository;

import com.ecom.domain.Payment;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Payment entity.
 */
@SuppressWarnings("unused")
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    @Query("select payment from Payment payment where payment.createdBy.login = ?#{principal.username}")
    List<Payment> findByCreatedByIsCurrentUser();

    @Query("select payment from Payment payment where payment.modifiedBy.login = ?#{principal.username}")
    List<Payment> findByModifiedByIsCurrentUser();

    List<Payment> findByOrderId(Long orderId);
}
