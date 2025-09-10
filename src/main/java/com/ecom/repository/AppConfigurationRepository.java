package com.ecom.repository;

import com.ecom.domain.AppConfiguration;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the AppConfiguration entity.
 */
@SuppressWarnings("unused")
@Repository
public interface AppConfigurationRepository extends JpaRepository<AppConfiguration, Long> {
    @Query("select appConfiguration from AppConfiguration appConfiguration where appConfiguration.createdBy.login = ?#{principal.username}")
    List<AppConfiguration> findByCreatedByIsCurrentUser();

    @Query(
        "select appConfiguration from AppConfiguration appConfiguration where appConfiguration.modifiedBy.login = ?#{principal.username}"
    )
    List<AppConfiguration> findByModifiedByIsCurrentUser();
}
