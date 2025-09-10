package com.ecom.repository;

import com.ecom.domain.OrderHistory;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the OrderHistory entity.
 */
@SuppressWarnings("unused")
@Repository
public interface OrderHistoryRepository extends JpaRepository<OrderHistory, Long> {
    @Query("select orderHistory from OrderHistory orderHistory where orderHistory.eventBy.login = ?#{principal.username}")
    List<OrderHistory> findByEventByIsCurrentUser();

    @Query("select orderHistory from OrderHistory orderHistory where orderHistory.reversedBy.login = ?#{principal.username}")
    List<OrderHistory> findByReversedByIsCurrentUser();
}
