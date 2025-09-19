package com.ecom.repository;

import com.ecom.domain.OrderAddress;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the OrderAddress entity.
 */
@SuppressWarnings("unused")
@Repository
public interface OrderAddressRepository extends JpaRepository<OrderAddress, Long> {
    List<OrderAddress> findByOrderId(Long orderId);
}
