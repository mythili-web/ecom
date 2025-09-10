package com.ecom.repository;

import com.ecom.domain.UserAddress;
import java.util.List;
import org.springframework.data.jpa.repository.*;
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
}
