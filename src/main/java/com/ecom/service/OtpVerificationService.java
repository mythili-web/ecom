package com.ecom.service;

import com.ecom.domain.OtpVerification;
import com.ecom.domain.User;
import com.ecom.domain.enumeration.OtpPurpose;
import com.ecom.domain.enumeration.OtpType;
import com.ecom.repository.OtpVerificationRepository;
import com.ecom.repository.UserRepository;
import com.ecom.repository.search.OtpVerificationSearchRepository;
import com.ecom.service.dto.OtpSendResponseDTO;
import com.ecom.service.dto.OtpVerificationDTO;
import com.ecom.service.dto.SendOtpRequestDTO;
import com.ecom.service.mapper.OtpVerificationMapper;
import com.ecom.util.AppHelperUtil;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.config.JHipsterProperties;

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

    @Autowired
    private MailService mailService;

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

    /**
     * Generate OTP, save it, send to email for registration, and return response DTO with id and message.
     * @param email the email to send OTP to
     * @return OtpSendResponseDTO with id and message
     */
    public OtpSendResponseDTO generateOtpAndSendToEmail(SendOtpRequestDTO requestDTO) {
        String email = requestDTO.getEmail().trim().toLowerCase();
        String otp = String.format("%06d", new Random().nextInt(999999));
        OtpVerification otpVerification = new OtpVerification();
        otpVerification.setIdentifier(email);
        otpVerification.setOtp(otp);
        otpVerification.setGeneratedAt(Instant.now());
        otpVerification.setExpiresAt(Instant.now().plusSeconds(OTP_EXPIRY_MINUTES * 60));
        otpVerification.setAttemptsCount(0);
        otpVerification.setPurpose(OtpPurpose.valueOf(requestDTO.getOtpPurpose().toUpperCase()));
        otpVerification.setOtpType(OtpType.EMAIL);
        otpVerification.setIsUsed(false);
        otpVerification.setMaxAttempts(MAX_ATTEMPTS);
        otpVerification.setCreatedDate(Instant.now());
        otpVerificationRepository.save(otpVerification);

        try {
            Long id = otpVerification.getId();
            mailService.sendUserRegistrationOtpEmail(email.trim(), otpVerification.getOtp(), null, otpVerification.getPurpose());
            return new OtpSendResponseDTO(id, "OTP sent successfully");
        } catch (Exception e) {
            log.error("Failed to send OTP email", e);
            return new OtpSendResponseDTO(null, "Failed to send OTP email");
        }
    }

    /**
     * Verify OTP for registration (email).
     * @param id the OTP record id
     * @param email the email
     * @param otp the OTP value
     * @return "SUCCESS" if verified, otherwise error message
     */
    public String verifyEmailOtp(Long id, String email, String otp) {
        Optional<OtpVerification> otpOpt = otpVerificationRepository.findById(id);
        if (!otpOpt.isPresent()) {
            return "Invalid OTP request: record not found";
        }
        OtpVerification otpVerification = otpOpt.get();
        if (!email.equalsIgnoreCase(otpVerification.getIdentifier())) {
            return "Email does not match";
        }
        if (!otp.equals(otpVerification.getOtp())) {
            return "OTP is incorrect";
        }
        if (Boolean.TRUE.equals(otpVerification.getIsUsed())) {
            return "OTP has already been used";
        }
        if (Instant.now().isAfter(otpVerification.getExpiresAt())) {
            return "OTP has expired";
        }
        // Mark OTP as used
        otpVerification.setIsUsed(true);
        otpVerificationRepository.save(otpVerification);
        return "SUCCESS";
    }
}
