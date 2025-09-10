package com.ecom.repository;

import com.ecom.domain.Pincode;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Pincode entity.
 */
@SuppressWarnings("unused")
@Repository
public interface PincodeRepository extends JpaRepository<Pincode, Long> {
    @Query("select pincode from Pincode pincode where pincode.createdBy.login = ?#{principal.username}")
    List<Pincode> findByCreatedByIsCurrentUser();

    @Query("select pincode from Pincode pincode where pincode.modifiedBy.login = ?#{principal.username}")
    List<Pincode> findByModifiedByIsCurrentUser();
}
