package com.ecom.repository;

import com.ecom.domain.SupportTeam;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the SupportTeam entity.
 */
@SuppressWarnings("unused")
@Repository
public interface SupportTeamRepository extends JpaRepository<SupportTeam, Long> {
    @Query("select supportTeam from SupportTeam supportTeam where supportTeam.createdBy.login = ?#{principal.username}")
    List<SupportTeam> findByCreatedByIsCurrentUser();

    @Query("select supportTeam from SupportTeam supportTeam where supportTeam.modifiedBy.login = ?#{principal.username}")
    List<SupportTeam> findByModifiedByIsCurrentUser();
}
