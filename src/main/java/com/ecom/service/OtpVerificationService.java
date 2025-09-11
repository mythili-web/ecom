package com.ecom.service;

import com.ecom.domain.OtpVerification;
import com.ecom.domain.User;
import com.ecom.domain.enumeration.OtpPurpose;
import com.ecom.domain.enumeration.OtpType;
import com.ecom.repository.OtpVerificationRepository;
import com.ecom.repository.UserRepository;
import com.ecom.repository.search.OtpVerificationSearchRepository;
import com.ecom.service.dto.OtpVerificationDTO;
import com.ecom.service.dto.SendOtpRequestDTO;
import com.ecom.service.dto.VerifyOtpRequestDTO;
import com.ecom.service.mapper.OtpVerificationMapper;
import com.ecom.web.rest.dto.VerifyOtpResponseDTO;
import com.sm.util.AppHelperUtil;
import java.time.Instant;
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

    public long sendOtp(SendOtpRequestDTO request) {
        // Generate OTP
        String otp = String.format("%06d", new Random().nextInt(999999));
        OtpVerification verification = new OtpVerification();
        verification.setIdentifier(request.getEmail());
        verification.setOtp(otp);
        verification.setOtpType(OtpType.EMAIL);
        verification.setPurpose(OtpPurpose.valueOf(request.getPurpose()));
        verification.setIsUsed(false);
        verification.setAttemptsCount(0);
        verification.setMaxAttempts(MAX_ATTEMPTS);
        verification.setGeneratedAt(Instant.now());
        verification.setExpiresAt(Instant.now().plusSeconds(OTP_EXPIRY_MINUTES * 60));
        verification.setCreatedDate(Instant.now());
        verification = otpVerificationRepository.save(verification);
        // Send registration verification email using new template
        try {
            Optional<User> userOpt = userRepository.findOneByEmailIgnoreCase(request.getEmail());
            if (userOpt.isPresent()) {
                mailService.sendRegistrationEmail(userOpt.get(), otp, request.getPurpose());
            } else {
                log.warn("No user found for email {}. Registration email not sent.", request.getEmail());
            }
        } catch (Exception e) {
            log.error("Failed to send registration email to {}: {}", request.getEmail(), e.getMessage());
        }
        return verification.getId();
    }

    public ResponseEntity<Object> verifyOtp(VerifyOtpRequestDTO verifyOtpRequestDTO) {
        Optional<OtpVerification> verificationOpt = otpVerificationRepository.findById(verifyOtpRequestDTO.getId());
        if (verificationOpt.isEmpty() || !verificationOpt.get().getIdentifier().equals(verifyOtpRequestDTO.getEmail())) {
            return AppHelperUtil.prepareErrorResponse(404, "OTP record not found for given id and email");
        }
        OtpVerification verification = verificationOpt.get();

        if (verification.getIsUsed()) {
            return AppHelperUtil.prepareErrorResponse(400, "OTP already used");
        }
        if (verification.getExpiresAt().isBefore(Instant.now())) {
            return AppHelperUtil.prepareErrorResponse(400, "OTP expired");
        }
        if (!verification.getOtp().equals(verifyOtpRequestDTO.getOtp())) {
            verification.setAttemptsCount(verification.getAttemptsCount() + 1);
            otpVerificationRepository.save(verification);
            return AppHelperUtil.prepareErrorResponse(400, "Invalid OTP");
        }
        verification.setIsUsed(true);
        verification.setVerifiedAt(Instant.now());
        verification.setAttemptsCount(verification.getAttemptsCount() + 1);
        otpVerificationRepository.save(verification);
        VerifyOtpResponseDTO responseDTO = new VerifyOtpResponseDTO(true, "success");
        return AppHelperUtil.prepareSuccessResponse(200, responseDTO);
    }
}
