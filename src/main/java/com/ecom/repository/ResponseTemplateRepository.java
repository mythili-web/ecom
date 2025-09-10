package com.ecom.repository;

import com.ecom.domain.ResponseTemplate;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ResponseTemplate entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ResponseTemplateRepository extends JpaRepository<ResponseTemplate, Long> {
    @Query("select responseTemplate from ResponseTemplate responseTemplate where responseTemplate.createdBy.login = ?#{principal.username}")
    List<ResponseTemplate> findByCreatedByIsCurrentUser();

    @Query(
        "select responseTemplate from ResponseTemplate responseTemplate where responseTemplate.modifiedBy.login = ?#{principal.username}"
    )
    List<ResponseTemplate> findByModifiedByIsCurrentUser();
}
