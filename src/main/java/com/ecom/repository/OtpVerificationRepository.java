package com.ecom.repository;

import com.ecom.domain.OtpVerification;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the OtpVerification entity.
 */
@SuppressWarnings("unused")
@Repository
public interface OtpVerificationRepository extends JpaRepository<OtpVerification, Long> {
    @Query("select otpVerification from OtpVerification otpVerification where otpVerification.createdBy.login = ?#{principal.username}")
    List<OtpVerification> findByCreatedByIsCurrentUser();

    @Query("select otpVerification from OtpVerification otpVerification where otpVerification.modifiedBy.login = ?#{principal.username}")
    List<OtpVerification> findByModifiedByIsCurrentUser();

    List<OtpVerification> findByIdentifierAndPurposeAndIsUsed(
        String identifier,
        com.ecom.domain.enumeration.OtpPurpose purpose,
        Boolean isUsed
    );
    List<OtpVerification> findByIdentifierAndPurposeOrderByGeneratedAtDesc(
        String identifier,
        com.ecom.domain.enumeration.OtpPurpose purpose
    );
}
