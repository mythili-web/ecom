package com.ecom.repository;

import com.ecom.domain.RegionalPaymentMethod;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the RegionalPaymentMethod entity.
 */
@SuppressWarnings("unused")
@Repository
public interface RegionalPaymentMethodRepository extends JpaRepository<RegionalPaymentMethod, Long> {}
