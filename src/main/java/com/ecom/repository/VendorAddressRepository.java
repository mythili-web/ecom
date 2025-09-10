package com.ecom.repository;

import com.ecom.domain.VendorAddress;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the VendorAddress entity.
 */
@SuppressWarnings("unused")
@Repository
public interface VendorAddressRepository extends JpaRepository<VendorAddress, Long> {}
