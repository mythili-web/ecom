package com.ecom.repository;

import com.ecom.domain.GiftCardTransaction;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the GiftCardTransaction entity.
 */
@SuppressWarnings("unused")
@Repository
public interface GiftCardTransactionRepository extends JpaRepository<GiftCardTransaction, Long> {
    @Query(
        "select giftCardTransaction from GiftCardTransaction giftCardTransaction where giftCardTransaction.reversedBy.login = ?#{principal.username}"
    )
    List<GiftCardTransaction> findByReversedByIsCurrentUser();
}
