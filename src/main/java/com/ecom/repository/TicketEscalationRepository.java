package com.ecom.repository;

import com.ecom.domain.TicketEscalation;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the TicketEscalation entity.
 */
@SuppressWarnings("unused")
@Repository
public interface TicketEscalationRepository extends JpaRepository<TicketEscalation, Long> {
    @Query("select ticketEscalation from TicketEscalation ticketEscalation where ticketEscalation.createdBy.login = ?#{principal.username}")
    List<TicketEscalation> findByCreatedByIsCurrentUser();

    @Query(
        "select ticketEscalation from TicketEscalation ticketEscalation where ticketEscalation.modifiedBy.login = ?#{principal.username}"
    )
    List<TicketEscalation> findByModifiedByIsCurrentUser();

    @Query(
        "select ticketEscalation from TicketEscalation ticketEscalation where ticketEscalation.escalatedByUser.login = ?#{principal.username}"
    )
    List<TicketEscalation> findByEscalatedByUserIsCurrentUser();

    @Query(
        "select ticketEscalation from TicketEscalation ticketEscalation where ticketEscalation.acknowledgedByUser.login = ?#{principal.username}"
    )
    List<TicketEscalation> findByAcknowledgedByUserIsCurrentUser();
}
