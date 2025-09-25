package com.ecom.repository;

import com.ecom.domain.UserProfile;
import com.ecom.domain.Vendor;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Vendor entity.
 */
@SuppressWarnings("unused")
@Repository
public interface VendorRepository extends JpaRepository<Vendor, Long>, JpaSpecificationExecutor<Vendor> {
    Optional<Vendor> findByEmailIgnoreCase(String email);
    Optional<Vendor> findByUserProfile(UserProfile userProfile);

    Optional<Vendor> findByUserProfileAndIsActiveIsFalseAndIsVerifiedFalse(UserProfile userProfile);
}
