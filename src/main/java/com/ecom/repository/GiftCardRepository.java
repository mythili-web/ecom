package com.ecom.repository;

import com.ecom.domain.GiftCard;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the GiftCard entity.
 */
@SuppressWarnings("unused")
@Repository
public interface GiftCardRepository extends JpaRepository<GiftCard, Long>, JpaSpecificationExecutor<GiftCard> {}
