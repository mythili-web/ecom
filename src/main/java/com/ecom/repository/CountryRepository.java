package com.ecom.repository;

import com.ecom.domain.Country;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Country entity.
 */
@SuppressWarnings("unused")
@Repository
public interface CountryRepository extends JpaRepository<Country, Long> {
    @Query("select country from Country country where country.createdBy.login = ?#{principal.username}")
    List<Country> findByCreatedByIsCurrentUser();

    @Query("select country from Country country where country.modifiedBy.login = ?#{principal.username}")
    List<Country> findByModifiedByIsCurrentUser();
}
