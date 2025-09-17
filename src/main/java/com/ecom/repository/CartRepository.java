package com.ecom.repository;

import com.ecom.domain.Cart;
import com.ecom.domain.enumeration.CartStatus;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Cart entity.
 */
@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {
    Optional<Cart> findByUserIdAndStatus(Long userId, CartStatus status);
    Optional<Cart> findBySessionIdAndStatus(String sessionId, CartStatus status);
}
