package com.ecom.repository;

import com.ecom.domain.Banner;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Banner entity.
 */
@SuppressWarnings("unused")
@Repository
public interface BannerRepository extends JpaRepository<Banner, Long> {
    /**
     * Find banners by position and active status.
     *
     * @param position the banner position.
     * @param isActive the active status.
     * @return the list of banners.
     */
    List<Banner> findByPositionAndIsActive(String position, Boolean isActive);
}
