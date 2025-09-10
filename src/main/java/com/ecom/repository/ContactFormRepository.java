package com.ecom.repository;

import com.ecom.domain.ContactForm;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ContactForm entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ContactFormRepository extends JpaRepository<ContactForm, Long> {
    @Query("select contactForm from ContactForm contactForm where contactForm.createdBy.login = ?#{principal.username}")
    List<ContactForm> findByCreatedByIsCurrentUser();

    @Query("select contactForm from ContactForm contactForm where contactForm.modifiedBy.login = ?#{principal.username}")
    List<ContactForm> findByModifiedByIsCurrentUser();
}
