package com.ecom.repository;

import com.ecom.domain.CouponUsage;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the CouponUsage entity.
 */
@SuppressWarnings("unused")
@Repository
public interface CouponUsageRepository extends JpaRepository<CouponUsage, Long> {}
