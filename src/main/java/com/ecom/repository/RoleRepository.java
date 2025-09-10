package com.ecom.repository;

import com.ecom.domain.Role;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Role entity.
 */
@SuppressWarnings("unused")
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    @Query("select role from Role role where role.createdBy.login = ?#{principal.username}")
    List<Role> findByCreatedByIsCurrentUser();

    @Query("select role from Role role where role.modifiedBy.login = ?#{principal.username}")
    List<Role> findByModifiedByIsCurrentUser();
}
