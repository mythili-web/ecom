package com.ecom.repository;

import com.ecom.domain.ChatMessage;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ChatMessage entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    @Query("select chatMessage from ChatMessage chatMessage where chatMessage.createdBy.login = ?#{principal.username}")
    List<ChatMessage> findByCreatedByIsCurrentUser();

    @Query("select chatMessage from ChatMessage chatMessage where chatMessage.modifiedBy.login = ?#{principal.username}")
    List<ChatMessage> findByModifiedByIsCurrentUser();

    @Query("select chatMessage from ChatMessage chatMessage where chatMessage.sender.login = ?#{principal.username}")
    List<ChatMessage> findBySenderIsCurrentUser();
}
