package com.ecom.repository;

import com.ecom.domain.WishlistItem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the WishlistItem entity.
 */
@SuppressWarnings("unused")
@Repository
public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {
    @Query("SELECT wi FROM WishlistItem wi LEFT JOIN FETCH wi.product LEFT JOIN FETCH wi.wishlist WHERE wi.wishlist.user.id = :userId")
    List<WishlistItem> findByWishlistUserId(@Param("userId") Long userId);

    @Query(
        "SELECT wi FROM WishlistItem wi LEFT JOIN FETCH wi.product LEFT JOIN FETCH wi.wishlist WHERE wi.wishlist.user.id = :userId AND wi.product.id = :productId"
    )
    Optional<WishlistItem> findByWishlistUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);

    @Query("SELECT wi FROM WishlistItem wi LEFT JOIN FETCH wi.product LEFT JOIN FETCH wi.wishlist WHERE wi.wishlist.id = :wishlistId")
    List<WishlistItem> findByWishlistId(@Param("wishlistId") Long wishlistId);

    @Query("SELECT COUNT(wi) FROM WishlistItem wi WHERE wi.wishlist.user.id = :userId")
    Long countByWishlistUserId(@Param("userId") Long userId);
}
