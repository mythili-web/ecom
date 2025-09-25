package com.ecom.repository;

import com.ecom.domain.UserProfile;
import com.ecom.domain.UserRole;
import com.ecom.domain.enumeration.RoleCode;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the UserRole entity.
 */
@SuppressWarnings("unused")
@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, Long> {
    @Query("select userRole from UserRole userRole where userRole.createdBy.login = ?#{principal.username}")
    List<UserRole> findByCreatedByIsCurrentUser();

    @Query("select userRole from UserRole userRole where userRole.modifiedBy.login = ?#{principal.username}")
    List<UserRole> findByModifiedByIsCurrentUser();

    @Query("select userRole from UserRole userRole where userRole.assignedBy.login = ?#{principal.username}")
    List<UserRole> findByAssignedByIsCurrentUser();

    @Query("select userRole from UserRole userRole where userRole.suspendedBy.login = ?#{principal.username}")
    List<UserRole> findBySuspendedByIsCurrentUser();

    @Query("select userRole from UserRole userRole where userRole.approvedBy.login = ?#{principal.username}")
    List<UserRole> findByApprovedByIsCurrentUser();

    @Query("select userRole from UserRole userRole where userRole.revokedBy.login = ?#{principal.username}")
    List<UserRole> findByRevokedByIsCurrentUser();

    List<UserRole> findByUserAndIsActiveTrue(UserProfile user);

    @Query(
        "select userRole from UserRole userRole where userRole.user = :user and userRole.role.code = :roleCode and userRole.isActive = false"
    )
    Optional<UserRole> findByUserAndRoleCodeAndIsActiveIsFalse(@Param("user") UserProfile user, @Param("roleCode") String roleCode);
}
