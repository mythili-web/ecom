package com.ecom.repository;

import com.ecom.domain.ShippingMethod;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ShippingMethod entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ShippingMethodRepository extends JpaRepository<ShippingMethod, Long>, JpaSpecificationExecutor<ShippingMethod> {}
