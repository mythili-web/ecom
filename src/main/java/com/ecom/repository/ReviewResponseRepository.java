package com.ecom.repository;

import com.ecom.domain.ReviewResponse;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ReviewResponse entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ReviewResponseRepository extends JpaRepository<ReviewResponse, Long> {}
