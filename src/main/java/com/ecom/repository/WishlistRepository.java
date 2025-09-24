package com.ecom.repository;

import com.ecom.domain.Wishlist;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Wishlist entity.
 */
@SuppressWarnings("unused")
@Repository
public interface WishlistRepository extends JpaRepository<Wishlist, Long> {
    @Query("SELECT w FROM Wishlist w LEFT JOIN FETCH w.user WHERE w.user.id = :userId")
    List<Wishlist> findByUserId(@Param("userId") Long userId);

    @Query("SELECT w FROM Wishlist w LEFT JOIN FETCH w.user WHERE w.user.id = :userId AND w.id = :id")
    Optional<Wishlist> findByUserIdAndId(@Param("userId") Long userId, @Param("id") Long id);

    @Query("SELECT w FROM Wishlist w LEFT JOIN FETCH w.user WHERE w.user.id = :userId AND w.isDefault = true")
    Optional<Wishlist> findByUserIdAndIsDefaultTrue(@Param("userId") Long userId);
}
