package com.ecom.repository;

import com.ecom.domain.TicketMessage;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the TicketMessage entity.
 */
@SuppressWarnings("unused")
@Repository
public interface TicketMessageRepository extends JpaRepository<TicketMessage, Long> {
    @Query("select ticketMessage from TicketMessage ticketMessage where ticketMessage.createdBy.login = ?#{principal.username}")
    List<TicketMessage> findByCreatedByIsCurrentUser();

    @Query("select ticketMessage from TicketMessage ticketMessage where ticketMessage.modifiedBy.login = ?#{principal.username}")
    List<TicketMessage> findByModifiedByIsCurrentUser();

    @Query("select ticketMessage from TicketMessage ticketMessage where ticketMessage.sender.login = ?#{principal.username}")
    List<TicketMessage> findBySenderIsCurrentUser();

    @Query("select ticketMessage from TicketMessage ticketMessage where ticketMessage.editedByUser.login = ?#{principal.username}")
    List<TicketMessage> findByEditedByUserIsCurrentUser();
}
