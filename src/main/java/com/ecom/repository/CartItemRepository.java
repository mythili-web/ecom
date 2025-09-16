package com.ecom.repository;

import com.ecom.domain.CartItem;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the CartItem entity.
 */
@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByCartId(Long cartId);
    List<CartItem> findByCartIdOrderByItemSeqId(Long cartId);
    void deleteByCartId(Long cartId);
}
