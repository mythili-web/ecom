package com.ecom.repository;

import com.ecom.domain.UserAddress;
import com.ecom.domain.UserProfile;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the UserAddress entity.
 */
@SuppressWarnings("unused")
@Repository
public interface UserAddressRepository extends JpaRepository<UserAddress, Long> {
    @Query("select userAddress from UserAddress userAddress where userAddress.createdBy.login = ?#{principal.username}")
    List<UserAddress> findByCreatedByIsCurrentUser();

    @Query("select userAddress from UserAddress userAddress where userAddress.modifiedBy.login = ?#{principal.username}")
    List<UserAddress> findByModifiedByIsCurrentUser();

    /**
     * Find active addresses for a given user profile and order so that default addresses come first.
     */
    List<UserAddress> findByUserAndIsActiveTrueOrderByIsDefaultDesc(UserProfile user);

    /**
     * Unset default flag for all active addresses of a user.
     */
    @Modifying
    @Query("update UserAddress ua set ua.isDefault = false where ua.user = :userProfile and ua.isActive = true")
    void unsetDefaultForUser(@Param("userProfile") UserProfile userProfile);
}
