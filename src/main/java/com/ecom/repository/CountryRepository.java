package com.ecom.repository;

import com.ecom.domain.Country;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Country entity.
 */
@SuppressWarnings("unused")
@Repository
public interface CountryRepository extends JpaRepository<Country, Long> {
    @Query("select country from Country country where lower(country.name) = lower(:name)")
    Country findByNameIgnoreCase(@Param("name") String name);
}
