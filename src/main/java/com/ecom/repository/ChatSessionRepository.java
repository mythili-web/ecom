package com.ecom.repository;

import com.ecom.domain.ChatSession;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ChatSession entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ChatSessionRepository extends JpaRepository<ChatSession, Long>, JpaSpecificationExecutor<ChatSession> {
    @Query("select chatSession from ChatSession chatSession where chatSession.createdBy.login = ?#{principal.username}")
    List<ChatSession> findByCreatedByIsCurrentUser();

    @Query("select chatSession from ChatSession chatSession where chatSession.modifiedBy.login = ?#{principal.username}")
    List<ChatSession> findByModifiedByIsCurrentUser();
}
