package com.ecom.repository;

import com.ecom.domain.City;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the City entity.
 */
@SuppressWarnings("unused")
@Repository
public interface CityRepository extends JpaRepository<City, Long> {
    @Query("select city from City city where city.createdBy.login = ?#{principal.username}")
    List<City> findByCreatedByIsCurrentUser();

    @Query("select city from City city where city.modifiedBy.login = ?#{principal.username}")
    List<City> findByModifiedByIsCurrentUser();
}
