package com.ecom.repository;

import com.ecom.domain.ShippingRate;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ShippingRate entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ShippingRateRepository extends JpaRepository<ShippingRate, Long> {}
