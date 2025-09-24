package com.ecom.repository;

import com.ecom.domain.WishlistItem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the WishlistItem entity.
 */
@SuppressWarnings("unused")
@Repository
public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {
    List<WishlistItem> findByWishlistUserId(Long userId);

    Optional<WishlistItem> findByWishlistUserIdAndProductId(Long userId, Long productId);

    List<WishlistItem> findByWishlistId(Long wishlistId);
}
