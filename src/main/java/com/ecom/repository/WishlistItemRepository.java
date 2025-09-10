package com.ecom.repository;

import com.ecom.domain.WishlistItem;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the WishlistItem entity.
 */
@SuppressWarnings("unused")
@Repository
public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {}
