package com.ecom.repository;

import com.ecom.domain.GiftCardDesign;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the GiftCardDesign entity.
 */
@SuppressWarnings("unused")
@Repository
public interface GiftCardDesignRepository extends JpaRepository<GiftCardDesign, Long> {}
