package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.config.Constants;
import com.ecom.domain.OtpVerification;
import com.ecom.domain.User;
import com.ecom.domain.enumeration.OtpPurpose;
import com.ecom.domain.enumeration.OtpType;
import com.ecom.repository.OtpVerificationRepository;
import com.ecom.repository.UserRepository;
import com.ecom.repository.search.OtpVerificationSearchRepository;
import com.ecom.service.dto.OtpVerificationDTO;
import com.ecom.service.mapper.OtpVerificationMapper;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link OtpVerification}.
 */
@Service
@Transactional
public class OtpVerificationService {

    private final Logger log = LoggerFactory.getLogger(OtpVerificationService.class);

    private final OtpVerificationRepository otpVerificationRepository;

    private final OtpVerificationMapper otpVerificationMapper;

    private final OtpVerificationSearchRepository otpVerificationSearchRepository;

    @Autowired
    private UserRepository userRepository;

    private static final int OTP_EXPIRY_MINUTES = 10;
    private static final int MAX_ATTEMPTS = 5;

    public OtpVerificationService(
        OtpVerificationRepository otpVerificationRepository,
        OtpVerificationMapper otpVerificationMapper,
        OtpVerificationSearchRepository otpVerificationSearchRepository
    ) {
        this.otpVerificationRepository = otpVerificationRepository;
        this.otpVerificationMapper = otpVerificationMapper;
        this.otpVerificationSearchRepository = otpVerificationSearchRepository;
    }

    /**
     * Save a otpVerification.
     *
     * @param otpVerificationDTO the entity to save.
     * @return the persisted entity.
     */
    public OtpVerificationDTO save(OtpVerificationDTO otpVerificationDTO) {
        log.debug("Request to save OtpVerification : {}", otpVerificationDTO);
        OtpVerification otpVerification = otpVerificationMapper.toEntity(otpVerificationDTO);
        otpVerification = otpVerificationRepository.save(otpVerification);
        OtpVerificationDTO result = otpVerificationMapper.toDto(otpVerification);
        otpVerificationSearchRepository.index(otpVerification);
        return result;
    }

    /**
     * Update a otpVerification.
     *
     * @param otpVerificationDTO the entity to save.
     * @return the persisted entity.
     */
    public OtpVerificationDTO update(OtpVerificationDTO otpVerificationDTO) {
        log.debug("Request to update OtpVerification : {}", otpVerificationDTO);
        OtpVerification otpVerification = otpVerificationMapper.toEntity(otpVerificationDTO);
        otpVerification = otpVerificationRepository.save(otpVerification);
        OtpVerificationDTO result = otpVerificationMapper.toDto(otpVerification);
        otpVerificationSearchRepository.index(otpVerification);
        return result;
    }

    /**
     * Partially update a otpVerification.
     *
     * @param otpVerificationDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<OtpVerificationDTO> partialUpdate(OtpVerificationDTO otpVerificationDTO) {
        log.debug("Request to partially update OtpVerification : {}", otpVerificationDTO);

        return otpVerificationRepository
            .findById(otpVerificationDTO.getId())
            .map(existingOtpVerification -> {
                otpVerificationMapper.partialUpdate(existingOtpVerification, otpVerificationDTO);

                return existingOtpVerification;
            })
            .map(otpVerificationRepository::save)
            .map(savedOtpVerification -> {
                otpVerificationSearchRepository.save(savedOtpVerification);

                return savedOtpVerification;
            })
            .map(otpVerificationMapper::toDto);
    }

    /**
     * Get all the otpVerifications.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<OtpVerificationDTO> findAll(Pageable pageable) {
        log.debug("Request to get all OtpVerifications");
        return otpVerificationRepository.findAll(pageable).map(otpVerificationMapper::toDto);
    }

    /**
     * Get one otpVerification by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<OtpVerificationDTO> findOne(Long id) {
        log.debug("Request to get OtpVerification : {}", id);
        return otpVerificationRepository.findById(id).map(otpVerificationMapper::toDto);
    }

    /**
     * Delete the otpVerification by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete OtpVerification : {}", id);
        otpVerificationRepository.deleteById(id);
        otpVerificationSearchRepository.deleteById(id);
    }

    /**
     * Search for the otpVerification corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<OtpVerificationDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of OtpVerifications for query {}", query);
        return otpVerificationSearchRepository.search(query, pageable).map(otpVerificationMapper::toDto);
    }

    public void sendOtp(String email, String purpose) {
        // Generate OTP
        String otp = String.format("%06d", new Random().nextInt(999999));
        OtpVerification verification = new OtpVerification();
        verification.setIdentifier(email);
        verification.setOtp(otp);
        verification.setOtpType(OtpType.EMAIL);
        verification.setPurpose(OtpPurpose.valueOf(purpose));
        // Set createdBy to system user
        Optional<User> systemUserOpt = userRepository.findOneByLogin(Constants.SYSTEM_USER);
        if (systemUserOpt.isPresent()) {
            verification.setCreatedBy(systemUserOpt.get());
        } else {
            throw new IllegalStateException("System user not found. Please create a user with login '" + Constants.SYSTEM_USER + "'.");
        }
        verification.setIsUsed(false);
        verification.setAttemptsCount(0);
        verification.setMaxAttempts(MAX_ATTEMPTS);
        verification.setGeneratedAt(Instant.now());
        verification.setExpiresAt(Instant.now().plusSeconds(OTP_EXPIRY_MINUTES * 60));
        verification.setCreatedDate(Instant.now());
        // TODO: persist verification as before
        otpVerificationRepository.save(verification);
        // TODO: Send OTP to email
    }

    public void verifyOtp(String email, String otp, String purpose) {
        List<OtpVerification> otps = otpVerificationRepository.findByIdentifierAndPurposeOrderByGeneratedAtDesc(
            email,
            OtpPurpose.valueOf(purpose)
        );
        if (otps.isEmpty()) throw new RuntimeException("OTP not found");
        OtpVerification verification = otps.get(0);
        if (verification.getIsUsed() || verification.getExpiresAt().isBefore(Instant.now())) throw new RuntimeException(
            "OTP expired or used"
        );
        if (!verification.getOtp().equals(otp)) throw new RuntimeException("Invalid OTP");
        verification.setIsUsed(true);
        verification.setVerifiedAt(Instant.now());
        verification.setAttemptsCount(verification.getAttemptsCount() + 1);
        otpVerificationRepository.save(verification);
    }
}
