package com.ecom.repository;

import com.ecom.domain.AuthenticationLog;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the AuthenticationLog entity.
 */
@SuppressWarnings("unused")
@Repository
public interface AuthenticationLogRepository extends JpaRepository<AuthenticationLog, Long> {
    @Query(
        "select authenticationLog from AuthenticationLog authenticationLog where authenticationLog.createdBy.login = ?#{principal.username}"
    )
    List<AuthenticationLog> findByCreatedByIsCurrentUser();

    @Query(
        "select authenticationLog from AuthenticationLog authenticationLog where authenticationLog.modifiedBy.login = ?#{principal.username}"
    )
    List<AuthenticationLog> findByModifiedByIsCurrentUser();
}
