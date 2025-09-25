package com.ecom.repository;

import com.ecom.domain.UserProfile;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the UserProfile entity.
 */
@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
    @Query("select userProfile from UserProfile userProfile where userProfile.createdBy.login = ?#{principal.username}")
    List<UserProfile> findByCreatedByIsCurrentUser();

    @Query("select userProfile from UserProfile userProfile where userProfile.modifiedBy.login = ?#{principal.username}")
    List<UserProfile> findByModifiedByIsCurrentUser();

    default Optional<UserProfile> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<UserProfile> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<UserProfile> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select distinct userProfile from UserProfile userProfile left join fetch userProfile.user",
        countQuery = "select count(distinct userProfile) from UserProfile userProfile"
    )
    Page<UserProfile> findAllWithToOneRelationships(Pageable pageable);

    @Query("select distinct userProfile from UserProfile userProfile left join fetch userProfile.user")
    List<UserProfile> findAllWithToOneRelationships();

    @Query("select userProfile from UserProfile userProfile left join fetch userProfile.user where userProfile.id =:id")
    Optional<UserProfile> findOneWithToOneRelationships(@Param("id") Long id);

    // Find a UserProfile by the associated User's login (case-insensitive)
    Optional<UserProfile> findByUserLoginIgnoreCase(String login);

    @Query("select userProfile from UserProfile userProfile left join fetch userProfile.userRoles where userProfile.user.login = :login")
    Optional<UserProfile> findByUserLoginIgnoreCaseWithRoles(@Param("login") String login);

    Optional<UserProfile> findByUserIdAndIsActiveIsFalse(Long id);
}
