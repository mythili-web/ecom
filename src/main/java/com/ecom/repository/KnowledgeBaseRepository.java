package com.ecom.repository;

import com.ecom.domain.KnowledgeBase;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the KnowledgeBase entity.
 */
@SuppressWarnings("unused")
@Repository
public interface KnowledgeBaseRepository extends JpaRepository<KnowledgeBase, Long>, JpaSpecificationExecutor<KnowledgeBase> {
    @Query("select knowledgeBase from KnowledgeBase knowledgeBase where knowledgeBase.createdBy.login = ?#{principal.username}")
    List<KnowledgeBase> findByCreatedByIsCurrentUser();
}
