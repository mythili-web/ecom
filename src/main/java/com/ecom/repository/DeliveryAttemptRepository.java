package com.ecom.repository;

import com.ecom.domain.DeliveryAttempt;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the DeliveryAttempt entity.
 */
@SuppressWarnings("unused")
@Repository
public interface DeliveryAttemptRepository extends JpaRepository<DeliveryAttempt, Long> {
    @Query("select deliveryAttempt from DeliveryAttempt deliveryAttempt where deliveryAttempt.createdBy.login = ?#{principal.username}")
    List<DeliveryAttempt> findByCreatedByIsCurrentUser();

    @Query("select deliveryAttempt from DeliveryAttempt deliveryAttempt where deliveryAttempt.modifiedBy.login = ?#{principal.username}")
    List<DeliveryAttempt> findByModifiedByIsCurrentUser();
}
