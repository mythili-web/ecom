package com.ecom.repository;

import com.ecom.domain.SupportTicket;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the SupportTicket entity.
 */
@SuppressWarnings("unused")
@Repository
public interface SupportTicketRepository extends JpaRepository<SupportTicket, Long>, JpaSpecificationExecutor<SupportTicket> {
    @Query("select supportTicket from SupportTicket supportTicket where supportTicket.createdBy.login = ?#{principal.username}")
    List<SupportTicket> findByCreatedByIsCurrentUser();
}
