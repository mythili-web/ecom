package com.ecom.repository;

import com.ecom.domain.FAQ;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the FAQ entity.
 */
@SuppressWarnings("unused")
@Repository
public interface FAQRepository extends JpaRepository<FAQ, Long> {}
