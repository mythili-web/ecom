package com.ecom.repository;

import com.ecom.domain.Role;
import com.ecom.domain.enumeration.RoleCategory;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Role entity.
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    @Query("select role from Role role where role.createdBy.login = ?#{principal.username}")
    List<Role> findByCreatedByIsCurrentUser();

    @Query("select role from Role role where role.modifiedBy.login = ?#{principal.username}")
    List<Role> findByModifiedByIsCurrentUser();

    Optional<Role> findByCode(String code);

    Optional<Role> findByCodeAndCategory(String code, RoleCategory category);
}
