package com.ecom.web.rest;

import com.ecom.repository.OtpVerificationRepository;
import com.ecom.service.OtpVerificationService;
import com.ecom.service.dto.OtpSendResponseDTO;
import com.ecom.service.dto.OtpVerificationDTO;
import com.ecom.service.dto.SendOtpRequestDTO;
import com.ecom.service.dto.VerifyOtpRequestDTO;
import com.ecom.util.AppHelperUtil;
import com.ecom.web.rest.errors.BadRequestAlertException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.ecom.domain.OtpVerification}.
 */
@RestController
@RequestMapping("/api")
public class OtpVerificationResource {

    private final Logger log = LoggerFactory.getLogger(OtpVerificationResource.class);

    private static final String ENTITY_NAME = "otpVerification";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final OtpVerificationService otpVerificationService;

    private final OtpVerificationRepository otpVerificationRepository;

    public OtpVerificationResource(OtpVerificationService otpVerificationService, OtpVerificationRepository otpVerificationRepository) {
        this.otpVerificationService = otpVerificationService;
        this.otpVerificationRepository = otpVerificationRepository;
    }

    /**
     * {@code POST  /otp-verifications} : Create a new otpVerification.
     *
     * @param otpVerificationDTO the otpVerificationDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new otpVerificationDTO, or with status {@code 400 (Bad Request)} if the otpVerification has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/otp-verifications")
    public ResponseEntity<OtpVerificationDTO> createOtpVerification(@Valid @RequestBody OtpVerificationDTO otpVerificationDTO)
        throws URISyntaxException {
        log.debug("REST request to save OtpVerification : {}", otpVerificationDTO);
        if (otpVerificationDTO.getId() != null) {
            throw new BadRequestAlertException("A new otpVerification cannot already have an ID", ENTITY_NAME, "idexists");
        }
        OtpVerificationDTO result = otpVerificationService.save(otpVerificationDTO);
        return ResponseEntity
            .created(new URI("/api/otp-verifications/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /otp-verifications/:id} : Updates an existing otpVerification.
     *
     * @param id the id of the otpVerificationDTO to save.
     * @param otpVerificationDTO the otpVerificationDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated otpVerificationDTO,
     * or with status {@code 400 (Bad Request)} if the otpVerificationDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the otpVerificationDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/otp-verifications/{id}")
    public ResponseEntity<OtpVerificationDTO> updateOtpVerification(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody OtpVerificationDTO otpVerificationDTO
    ) throws URISyntaxException {
        log.debug("REST request to update OtpVerification : {}, {}", id, otpVerificationDTO);
        if (otpVerificationDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, otpVerificationDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!otpVerificationRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        OtpVerificationDTO result = otpVerificationService.update(otpVerificationDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, otpVerificationDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /otp-verifications/:id} : Partial updates given fields of an existing otpVerification, field will ignore if it is null
     *
     * @param id the id of the otpVerificationDTO to save.
     * @param otpVerificationDTO the otpVerificationDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated otpVerificationDTO,
     * or with status {@code 400 (Bad Request)} if the otpVerificationDTO is not valid,
     * or with status {@code 404 (Not Found)} if the otpVerificationDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the otpVerificationDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/otp-verifications/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<OtpVerificationDTO> partialUpdateOtpVerification(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody OtpVerificationDTO otpVerificationDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update OtpVerification partially : {}, {}", id, otpVerificationDTO);
        if (otpVerificationDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, otpVerificationDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!otpVerificationRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<OtpVerificationDTO> result = otpVerificationService.partialUpdate(otpVerificationDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, otpVerificationDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /otp-verifications} : get all the otpVerifications.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of otpVerifications in body.
     */
    @GetMapping("/otp-verifications")
    public ResponseEntity<List<OtpVerificationDTO>> getAllOtpVerifications(
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get a page of OtpVerifications");
        Page<OtpVerificationDTO> page = otpVerificationService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /otp-verifications/:id} : get the "id" otpVerification.
     *
     * @param id the id of the otpVerificationDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the otpVerificationDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/otp-verifications/{id}")
    public ResponseEntity<OtpVerificationDTO> getOtpVerification(@PathVariable Long id) {
        log.debug("REST request to get OtpVerification : {}", id);
        Optional<OtpVerificationDTO> otpVerificationDTO = otpVerificationService.findOne(id);
        return ResponseUtil.wrapOrNotFound(otpVerificationDTO);
    }

    /**
     * {@code DELETE  /otp-verifications/:id} : delete the "id" otpVerification.
     *
     * @param id the id of the otpVerificationDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/otp-verifications/{id}")
    public ResponseEntity<Void> deleteOtpVerification(@PathVariable Long id) {
        log.debug("REST request to delete OtpVerification : {}", id);
        otpVerificationService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/otp-verifications?query=:query} : search for the otpVerification corresponding
     * to the query.
     *
     * @param query the query of the otpVerification search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/otp-verifications")
    public ResponseEntity<List<OtpVerificationDTO>> searchOtpVerifications(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of OtpVerifications for query {}", query);
        Page<OtpVerificationDTO> page = otpVerificationService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code POST  /send-otp-to-email} : Send OTP to email for registration.
     *
     * @param requestDTO the request containing the email.
     * @return ApiResponseDTO with success or error message.
     */
    @PostMapping("/send-otp-to-email")
    public ResponseEntity<Object> sendOtpToEmail(@Valid @RequestBody SendOtpRequestDTO requestDTO) {
        log.debug("REST request to send OTP to email: {}", requestDTO.getEmail());
        OtpSendResponseDTO responseDTO = otpVerificationService.generateOtpAndSendToEmail(requestDTO.getEmail());
        if (responseDTO != null && responseDTO.getId() != null) {
            return AppHelperUtil.prepareSuccessResponse(HttpStatus.OK.value(), responseDTO);
        } else {
            String errorMsg = responseDTO != null ? responseDTO.getMessage() : "Failed to send OTP";
            return AppHelperUtil.prepareErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), responseDTO);
        }
    }

    /**
     * {@code POST  /verify-email-otp} : Verify OTP for registration.
     *
     * @param requestDTO the request containing id, email, and otp.
     * @return ApiResponseDTO with success or error message.
     */
    @PostMapping("/verify-email-otp")
    public ResponseEntity<Object> verifyEmailOtp(@Valid @RequestBody VerifyOtpRequestDTO requestDTO) {
        log.debug("REST request to verify OTP: id={}, email={}", requestDTO.getId(), requestDTO.getEmail());
        String result = otpVerificationService.verifyEmailOtp(requestDTO.getId(), requestDTO.getEmail(), requestDTO.getOtp());
        if ("SUCCESS".equals(result)) {
            return AppHelperUtil.prepareSuccessResponse(HttpStatus.OK.value(), "OTP verified successfully");
        } else {
            return AppHelperUtil.prepareErrorResponse(HttpStatus.BAD_REQUEST.value(), result);
        }
    }
}
