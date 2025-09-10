package com.ecom.repository;

import com.ecom.domain.ShipmentTracking;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ShipmentTracking entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ShipmentTrackingRepository extends JpaRepository<ShipmentTracking, Long> {}
