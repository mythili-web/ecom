package com.ecom.repository;

import com.ecom.domain.State;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the State entity.
 */
@SuppressWarnings("unused")
@Repository
public interface StateRepository extends JpaRepository<State, Long> {
    @Query("select state from State state where state.createdBy.login = ?#{principal.username}")
    List<State> findByCreatedByIsCurrentUser();

    @Query("select state from State state where state.modifiedBy.login = ?#{principal.username}")
    List<State> findByModifiedByIsCurrentUser();
}
