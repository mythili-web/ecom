package com.ecom.repository;

import com.ecom.domain.PaymentMethodType;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the PaymentMethodType entity.
 */
@SuppressWarnings("unused")
@Repository
public interface PaymentMethodTypeRepository extends JpaRepository<PaymentMethodType, Long> {
    @Query(
        "select paymentMethodType from PaymentMethodType paymentMethodType where paymentMethodType.createdBy.login = ?#{principal.username}"
    )
    List<PaymentMethodType> findByCreatedByIsCurrentUser();

    @Query(
        "select paymentMethodType from PaymentMethodType paymentMethodType where paymentMethodType.modifiedBy.login = ?#{principal.username}"
    )
    List<PaymentMethodType> findByModifiedByIsCurrentUser();

    @Query(
        "select distinct p from PaymentMethodType p join RegionalPaymentMethod r on r.paymentMethodType = p where r.country.id = :countryId and p.isActive = true and r.isActive = true order by r.displayOrder asc"
    )
    List<PaymentMethodType> findActiveByCountryId(@Param("countryId") Long countryId);
}
