package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.OtpVerification;
import com.ecom.domain.User;
import com.ecom.domain.enumeration.OtpPurpose;
import com.ecom.domain.enumeration.OtpType;
import com.ecom.repository.OtpVerificationRepository;
import com.ecom.repository.search.OtpVerificationSearchRepository;
import com.ecom.service.dto.OtpVerificationDTO;
import com.ecom.service.mapper.OtpVerificationMapper;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import javax.persistence.EntityManager;
import org.apache.commons.collections4.IterableUtils;
import org.assertj.core.util.IterableUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link OtpVerificationResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class OtpVerificationResourceIT {

    private static final String DEFAULT_IDENTIFIER = "AAAAAAAAAA";
    private static final String UPDATED_IDENTIFIER = "BBBBBBBBBB";

    private static final String DEFAULT_OTP = "AAAAAAAAAA";
    private static final String UPDATED_OTP = "BBBBBBBBBB";

    private static final OtpType DEFAULT_OTP_TYPE = OtpType.SMS;
    private static final OtpType UPDATED_OTP_TYPE = OtpType.EMAIL;

    private static final OtpPurpose DEFAULT_PURPOSE = OtpPurpose.LOGIN;
    private static final OtpPurpose UPDATED_PURPOSE = OtpPurpose.REGISTRATION;

    private static final Boolean DEFAULT_IS_USED = false;
    private static final Boolean UPDATED_IS_USED = true;

    private static final Integer DEFAULT_ATTEMPTS_COUNT = 0;
    private static final Integer UPDATED_ATTEMPTS_COUNT = 1;

    private static final Integer DEFAULT_MAX_ATTEMPTS = 1;
    private static final Integer UPDATED_MAX_ATTEMPTS = 2;

    private static final Instant DEFAULT_GENERATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_GENERATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_EXPIRES_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_EXPIRES_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_VERIFIED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_VERIFIED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_IP_ADDRESS = "AAAAAAAAAA";
    private static final String UPDATED_IP_ADDRESS = "BBBBBBBBBB";

    private static final String DEFAULT_USER_AGENT = "AAAAAAAAAA";
    private static final String UPDATED_USER_AGENT = "BBBBBBBBBB";

    private static final String DEFAULT_DEVICE_FINGERPRINT = "AAAAAAAAAA";
    private static final String UPDATED_DEVICE_FINGERPRINT = "BBBBBBBBBB";

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_MODIFIED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_MODIFIED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/otp-verifications";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/otp-verifications";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private OtpVerificationRepository otpVerificationRepository;

    @Autowired
    private OtpVerificationMapper otpVerificationMapper;

    @Autowired
    private OtpVerificationSearchRepository otpVerificationSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restOtpVerificationMockMvc;

    private OtpVerification otpVerification;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static OtpVerification createEntity(EntityManager em) {
        OtpVerification otpVerification = new OtpVerification()
            .identifier(DEFAULT_IDENTIFIER)
            .otp(DEFAULT_OTP)
            .otpType(DEFAULT_OTP_TYPE)
            .purpose(DEFAULT_PURPOSE)
            .isUsed(DEFAULT_IS_USED)
            .attemptsCount(DEFAULT_ATTEMPTS_COUNT)
            .maxAttempts(DEFAULT_MAX_ATTEMPTS)
            .generatedAt(DEFAULT_GENERATED_AT)
            .expiresAt(DEFAULT_EXPIRES_AT)
            .verifiedAt(DEFAULT_VERIFIED_AT)
            .ipAddress(DEFAULT_IP_ADDRESS)
            .userAgent(DEFAULT_USER_AGENT)
            .deviceFingerprint(DEFAULT_DEVICE_FINGERPRINT)
            .createdDate(DEFAULT_CREATED_DATE)
            .modifiedDate(DEFAULT_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        otpVerification.setCreatedBy(user);
        return otpVerification;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static OtpVerification createUpdatedEntity(EntityManager em) {
        OtpVerification otpVerification = new OtpVerification()
            .identifier(UPDATED_IDENTIFIER)
            .otp(UPDATED_OTP)
            .otpType(UPDATED_OTP_TYPE)
            .purpose(UPDATED_PURPOSE)
            .isUsed(UPDATED_IS_USED)
            .attemptsCount(UPDATED_ATTEMPTS_COUNT)
            .maxAttempts(UPDATED_MAX_ATTEMPTS)
            .generatedAt(UPDATED_GENERATED_AT)
            .expiresAt(UPDATED_EXPIRES_AT)
            .verifiedAt(UPDATED_VERIFIED_AT)
            .ipAddress(UPDATED_IP_ADDRESS)
            .userAgent(UPDATED_USER_AGENT)
            .deviceFingerprint(UPDATED_DEVICE_FINGERPRINT)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        otpVerification.setCreatedBy(user);
        return otpVerification;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        otpVerificationSearchRepository.deleteAll();
        assertThat(otpVerificationSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        otpVerification = createEntity(em);
    }

    @Test
    @Transactional
    void createOtpVerification() throws Exception {
        int databaseSizeBeforeCreate = otpVerificationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        // Create the OtpVerification
        OtpVerificationDTO otpVerificationDTO = otpVerificationMapper.toDto(otpVerification);
        restOtpVerificationMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(otpVerificationDTO))
            )
            .andExpect(status().isCreated());

        // Validate the OtpVerification in the database
        List<OtpVerification> otpVerificationList = otpVerificationRepository.findAll();
        assertThat(otpVerificationList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        OtpVerification testOtpVerification = otpVerificationList.get(otpVerificationList.size() - 1);
        assertThat(testOtpVerification.getIdentifier()).isEqualTo(DEFAULT_IDENTIFIER);
        assertThat(testOtpVerification.getOtp()).isEqualTo(DEFAULT_OTP);
        assertThat(testOtpVerification.getOtpType()).isEqualTo(DEFAULT_OTP_TYPE);
        assertThat(testOtpVerification.getPurpose()).isEqualTo(DEFAULT_PURPOSE);
        assertThat(testOtpVerification.getIsUsed()).isEqualTo(DEFAULT_IS_USED);
        assertThat(testOtpVerification.getAttemptsCount()).isEqualTo(DEFAULT_ATTEMPTS_COUNT);
        assertThat(testOtpVerification.getMaxAttempts()).isEqualTo(DEFAULT_MAX_ATTEMPTS);
        assertThat(testOtpVerification.getGeneratedAt()).isEqualTo(DEFAULT_GENERATED_AT);
        assertThat(testOtpVerification.getExpiresAt()).isEqualTo(DEFAULT_EXPIRES_AT);
        assertThat(testOtpVerification.getVerifiedAt()).isEqualTo(DEFAULT_VERIFIED_AT);
        assertThat(testOtpVerification.getIpAddress()).isEqualTo(DEFAULT_IP_ADDRESS);
        assertThat(testOtpVerification.getUserAgent()).isEqualTo(DEFAULT_USER_AGENT);
        assertThat(testOtpVerification.getDeviceFingerprint()).isEqualTo(DEFAULT_DEVICE_FINGERPRINT);
        assertThat(testOtpVerification.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testOtpVerification.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void createOtpVerificationWithExistingId() throws Exception {
        // Create the OtpVerification with an existing ID
        otpVerification.setId(1L);
        OtpVerificationDTO otpVerificationDTO = otpVerificationMapper.toDto(otpVerification);

        int databaseSizeBeforeCreate = otpVerificationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restOtpVerificationMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(otpVerificationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OtpVerification in the database
        List<OtpVerification> otpVerificationList = otpVerificationRepository.findAll();
        assertThat(otpVerificationList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIdentifierIsRequired() throws Exception {
        int databaseSizeBeforeTest = otpVerificationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        // set the field null
        otpVerification.setIdentifier(null);

        // Create the OtpVerification, which fails.
        OtpVerificationDTO otpVerificationDTO = otpVerificationMapper.toDto(otpVerification);

        restOtpVerificationMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(otpVerificationDTO))
            )
            .andExpect(status().isBadRequest());

        List<OtpVerification> otpVerificationList = otpVerificationRepository.findAll();
        assertThat(otpVerificationList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkOtpIsRequired() throws Exception {
        int databaseSizeBeforeTest = otpVerificationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        // set the field null
        otpVerification.setOtp(null);

        // Create the OtpVerification, which fails.
        OtpVerificationDTO otpVerificationDTO = otpVerificationMapper.toDto(otpVerification);

        restOtpVerificationMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(otpVerificationDTO))
            )
            .andExpect(status().isBadRequest());

        List<OtpVerification> otpVerificationList = otpVerificationRepository.findAll();
        assertThat(otpVerificationList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkOtpTypeIsRequired() throws Exception {
        int databaseSizeBeforeTest = otpVerificationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        // set the field null
        otpVerification.setOtpType(null);

        // Create the OtpVerification, which fails.
        OtpVerificationDTO otpVerificationDTO = otpVerificationMapper.toDto(otpVerification);

        restOtpVerificationMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(otpVerificationDTO))
            )
            .andExpect(status().isBadRequest());

        List<OtpVerification> otpVerificationList = otpVerificationRepository.findAll();
        assertThat(otpVerificationList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkPurposeIsRequired() throws Exception {
        int databaseSizeBeforeTest = otpVerificationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        // set the field null
        otpVerification.setPurpose(null);

        // Create the OtpVerification, which fails.
        OtpVerificationDTO otpVerificationDTO = otpVerificationMapper.toDto(otpVerification);

        restOtpVerificationMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(otpVerificationDTO))
            )
            .andExpect(status().isBadRequest());

        List<OtpVerification> otpVerificationList = otpVerificationRepository.findAll();
        assertThat(otpVerificationList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsUsedIsRequired() throws Exception {
        int databaseSizeBeforeTest = otpVerificationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        // set the field null
        otpVerification.setIsUsed(null);

        // Create the OtpVerification, which fails.
        OtpVerificationDTO otpVerificationDTO = otpVerificationMapper.toDto(otpVerification);

        restOtpVerificationMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(otpVerificationDTO))
            )
            .andExpect(status().isBadRequest());

        List<OtpVerification> otpVerificationList = otpVerificationRepository.findAll();
        assertThat(otpVerificationList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkGeneratedAtIsRequired() throws Exception {
        int databaseSizeBeforeTest = otpVerificationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        // set the field null
        otpVerification.setGeneratedAt(null);

        // Create the OtpVerification, which fails.
        OtpVerificationDTO otpVerificationDTO = otpVerificationMapper.toDto(otpVerification);

        restOtpVerificationMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(otpVerificationDTO))
            )
            .andExpect(status().isBadRequest());

        List<OtpVerification> otpVerificationList = otpVerificationRepository.findAll();
        assertThat(otpVerificationList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkExpiresAtIsRequired() throws Exception {
        int databaseSizeBeforeTest = otpVerificationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        // set the field null
        otpVerification.setExpiresAt(null);

        // Create the OtpVerification, which fails.
        OtpVerificationDTO otpVerificationDTO = otpVerificationMapper.toDto(otpVerification);

        restOtpVerificationMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(otpVerificationDTO))
            )
            .andExpect(status().isBadRequest());

        List<OtpVerification> otpVerificationList = otpVerificationRepository.findAll();
        assertThat(otpVerificationList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = otpVerificationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        // set the field null
        otpVerification.setCreatedDate(null);

        // Create the OtpVerification, which fails.
        OtpVerificationDTO otpVerificationDTO = otpVerificationMapper.toDto(otpVerification);

        restOtpVerificationMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(otpVerificationDTO))
            )
            .andExpect(status().isBadRequest());

        List<OtpVerification> otpVerificationList = otpVerificationRepository.findAll();
        assertThat(otpVerificationList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllOtpVerifications() throws Exception {
        // Initialize the database
        otpVerificationRepository.saveAndFlush(otpVerification);

        // Get all the otpVerificationList
        restOtpVerificationMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(otpVerification.getId().intValue())))
            .andExpect(jsonPath("$.[*].identifier").value(hasItem(DEFAULT_IDENTIFIER)))
            .andExpect(jsonPath("$.[*].otp").value(hasItem(DEFAULT_OTP)))
            .andExpect(jsonPath("$.[*].otpType").value(hasItem(DEFAULT_OTP_TYPE.toString())))
            .andExpect(jsonPath("$.[*].purpose").value(hasItem(DEFAULT_PURPOSE.toString())))
            .andExpect(jsonPath("$.[*].isUsed").value(hasItem(DEFAULT_IS_USED.booleanValue())))
            .andExpect(jsonPath("$.[*].attemptsCount").value(hasItem(DEFAULT_ATTEMPTS_COUNT)))
            .andExpect(jsonPath("$.[*].maxAttempts").value(hasItem(DEFAULT_MAX_ATTEMPTS)))
            .andExpect(jsonPath("$.[*].generatedAt").value(hasItem(DEFAULT_GENERATED_AT.toString())))
            .andExpect(jsonPath("$.[*].expiresAt").value(hasItem(DEFAULT_EXPIRES_AT.toString())))
            .andExpect(jsonPath("$.[*].verifiedAt").value(hasItem(DEFAULT_VERIFIED_AT.toString())))
            .andExpect(jsonPath("$.[*].ipAddress").value(hasItem(DEFAULT_IP_ADDRESS)))
            .andExpect(jsonPath("$.[*].userAgent").value(hasItem(DEFAULT_USER_AGENT)))
            .andExpect(jsonPath("$.[*].deviceFingerprint").value(hasItem(DEFAULT_DEVICE_FINGERPRINT)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }

    @Test
    @Transactional
    void getOtpVerification() throws Exception {
        // Initialize the database
        otpVerificationRepository.saveAndFlush(otpVerification);

        // Get the otpVerification
        restOtpVerificationMockMvc
            .perform(get(ENTITY_API_URL_ID, otpVerification.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(otpVerification.getId().intValue()))
            .andExpect(jsonPath("$.identifier").value(DEFAULT_IDENTIFIER))
            .andExpect(jsonPath("$.otp").value(DEFAULT_OTP))
            .andExpect(jsonPath("$.otpType").value(DEFAULT_OTP_TYPE.toString()))
            .andExpect(jsonPath("$.purpose").value(DEFAULT_PURPOSE.toString()))
            .andExpect(jsonPath("$.isUsed").value(DEFAULT_IS_USED.booleanValue()))
            .andExpect(jsonPath("$.attemptsCount").value(DEFAULT_ATTEMPTS_COUNT))
            .andExpect(jsonPath("$.maxAttempts").value(DEFAULT_MAX_ATTEMPTS))
            .andExpect(jsonPath("$.generatedAt").value(DEFAULT_GENERATED_AT.toString()))
            .andExpect(jsonPath("$.expiresAt").value(DEFAULT_EXPIRES_AT.toString()))
            .andExpect(jsonPath("$.verifiedAt").value(DEFAULT_VERIFIED_AT.toString()))
            .andExpect(jsonPath("$.ipAddress").value(DEFAULT_IP_ADDRESS))
            .andExpect(jsonPath("$.userAgent").value(DEFAULT_USER_AGENT))
            .andExpect(jsonPath("$.deviceFingerprint").value(DEFAULT_DEVICE_FINGERPRINT))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.modifiedDate").value(DEFAULT_MODIFIED_DATE.toString()));
    }

    @Test
    @Transactional
    void getNonExistingOtpVerification() throws Exception {
        // Get the otpVerification
        restOtpVerificationMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingOtpVerification() throws Exception {
        // Initialize the database
        otpVerificationRepository.saveAndFlush(otpVerification);

        int databaseSizeBeforeUpdate = otpVerificationRepository.findAll().size();
        otpVerificationSearchRepository.save(otpVerification);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());

        // Update the otpVerification
        OtpVerification updatedOtpVerification = otpVerificationRepository.findById(otpVerification.getId()).get();
        // Disconnect from session so that the updates on updatedOtpVerification are not directly saved in db
        em.detach(updatedOtpVerification);
        updatedOtpVerification
            .identifier(UPDATED_IDENTIFIER)
            .otp(UPDATED_OTP)
            .otpType(UPDATED_OTP_TYPE)
            .purpose(UPDATED_PURPOSE)
            .isUsed(UPDATED_IS_USED)
            .attemptsCount(UPDATED_ATTEMPTS_COUNT)
            .maxAttempts(UPDATED_MAX_ATTEMPTS)
            .generatedAt(UPDATED_GENERATED_AT)
            .expiresAt(UPDATED_EXPIRES_AT)
            .verifiedAt(UPDATED_VERIFIED_AT)
            .ipAddress(UPDATED_IP_ADDRESS)
            .userAgent(UPDATED_USER_AGENT)
            .deviceFingerprint(UPDATED_DEVICE_FINGERPRINT)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        OtpVerificationDTO otpVerificationDTO = otpVerificationMapper.toDto(updatedOtpVerification);

        restOtpVerificationMockMvc
            .perform(
                put(ENTITY_API_URL_ID, otpVerificationDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(otpVerificationDTO))
            )
            .andExpect(status().isOk());

        // Validate the OtpVerification in the database
        List<OtpVerification> otpVerificationList = otpVerificationRepository.findAll();
        assertThat(otpVerificationList).hasSize(databaseSizeBeforeUpdate);
        OtpVerification testOtpVerification = otpVerificationList.get(otpVerificationList.size() - 1);
        assertThat(testOtpVerification.getIdentifier()).isEqualTo(UPDATED_IDENTIFIER);
        assertThat(testOtpVerification.getOtp()).isEqualTo(UPDATED_OTP);
        assertThat(testOtpVerification.getOtpType()).isEqualTo(UPDATED_OTP_TYPE);
        assertThat(testOtpVerification.getPurpose()).isEqualTo(UPDATED_PURPOSE);
        assertThat(testOtpVerification.getIsUsed()).isEqualTo(UPDATED_IS_USED);
        assertThat(testOtpVerification.getAttemptsCount()).isEqualTo(UPDATED_ATTEMPTS_COUNT);
        assertThat(testOtpVerification.getMaxAttempts()).isEqualTo(UPDATED_MAX_ATTEMPTS);
        assertThat(testOtpVerification.getGeneratedAt()).isEqualTo(UPDATED_GENERATED_AT);
        assertThat(testOtpVerification.getExpiresAt()).isEqualTo(UPDATED_EXPIRES_AT);
        assertThat(testOtpVerification.getVerifiedAt()).isEqualTo(UPDATED_VERIFIED_AT);
        assertThat(testOtpVerification.getIpAddress()).isEqualTo(UPDATED_IP_ADDRESS);
        assertThat(testOtpVerification.getUserAgent()).isEqualTo(UPDATED_USER_AGENT);
        assertThat(testOtpVerification.getDeviceFingerprint()).isEqualTo(UPDATED_DEVICE_FINGERPRINT);
        assertThat(testOtpVerification.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testOtpVerification.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<OtpVerification> otpVerificationSearchList = IterableUtils.toList(otpVerificationSearchRepository.findAll());
                OtpVerification testOtpVerificationSearch = otpVerificationSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testOtpVerificationSearch.getIdentifier()).isEqualTo(UPDATED_IDENTIFIER);
                assertThat(testOtpVerificationSearch.getOtp()).isEqualTo(UPDATED_OTP);
                assertThat(testOtpVerificationSearch.getOtpType()).isEqualTo(UPDATED_OTP_TYPE);
                assertThat(testOtpVerificationSearch.getPurpose()).isEqualTo(UPDATED_PURPOSE);
                assertThat(testOtpVerificationSearch.getIsUsed()).isEqualTo(UPDATED_IS_USED);
                assertThat(testOtpVerificationSearch.getAttemptsCount()).isEqualTo(UPDATED_ATTEMPTS_COUNT);
                assertThat(testOtpVerificationSearch.getMaxAttempts()).isEqualTo(UPDATED_MAX_ATTEMPTS);
                assertThat(testOtpVerificationSearch.getGeneratedAt()).isEqualTo(UPDATED_GENERATED_AT);
                assertThat(testOtpVerificationSearch.getExpiresAt()).isEqualTo(UPDATED_EXPIRES_AT);
                assertThat(testOtpVerificationSearch.getVerifiedAt()).isEqualTo(UPDATED_VERIFIED_AT);
                assertThat(testOtpVerificationSearch.getIpAddress()).isEqualTo(UPDATED_IP_ADDRESS);
                assertThat(testOtpVerificationSearch.getUserAgent()).isEqualTo(UPDATED_USER_AGENT);
                assertThat(testOtpVerificationSearch.getDeviceFingerprint()).isEqualTo(UPDATED_DEVICE_FINGERPRINT);
                assertThat(testOtpVerificationSearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testOtpVerificationSearch.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
            });
    }

    @Test
    @Transactional
    void putNonExistingOtpVerification() throws Exception {
        int databaseSizeBeforeUpdate = otpVerificationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        otpVerification.setId(count.incrementAndGet());

        // Create the OtpVerification
        OtpVerificationDTO otpVerificationDTO = otpVerificationMapper.toDto(otpVerification);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restOtpVerificationMockMvc
            .perform(
                put(ENTITY_API_URL_ID, otpVerificationDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(otpVerificationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OtpVerification in the database
        List<OtpVerification> otpVerificationList = otpVerificationRepository.findAll();
        assertThat(otpVerificationList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchOtpVerification() throws Exception {
        int databaseSizeBeforeUpdate = otpVerificationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        otpVerification.setId(count.incrementAndGet());

        // Create the OtpVerification
        OtpVerificationDTO otpVerificationDTO = otpVerificationMapper.toDto(otpVerification);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOtpVerificationMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(otpVerificationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OtpVerification in the database
        List<OtpVerification> otpVerificationList = otpVerificationRepository.findAll();
        assertThat(otpVerificationList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamOtpVerification() throws Exception {
        int databaseSizeBeforeUpdate = otpVerificationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        otpVerification.setId(count.incrementAndGet());

        // Create the OtpVerification
        OtpVerificationDTO otpVerificationDTO = otpVerificationMapper.toDto(otpVerification);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOtpVerificationMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(otpVerificationDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the OtpVerification in the database
        List<OtpVerification> otpVerificationList = otpVerificationRepository.findAll();
        assertThat(otpVerificationList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateOtpVerificationWithPatch() throws Exception {
        // Initialize the database
        otpVerificationRepository.saveAndFlush(otpVerification);

        int databaseSizeBeforeUpdate = otpVerificationRepository.findAll().size();

        // Update the otpVerification using partial update
        OtpVerification partialUpdatedOtpVerification = new OtpVerification();
        partialUpdatedOtpVerification.setId(otpVerification.getId());

        partialUpdatedOtpVerification
            .otp(UPDATED_OTP)
            .isUsed(UPDATED_IS_USED)
            .generatedAt(UPDATED_GENERATED_AT)
            .expiresAt(UPDATED_EXPIRES_AT)
            .ipAddress(UPDATED_IP_ADDRESS);

        restOtpVerificationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedOtpVerification.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedOtpVerification))
            )
            .andExpect(status().isOk());

        // Validate the OtpVerification in the database
        List<OtpVerification> otpVerificationList = otpVerificationRepository.findAll();
        assertThat(otpVerificationList).hasSize(databaseSizeBeforeUpdate);
        OtpVerification testOtpVerification = otpVerificationList.get(otpVerificationList.size() - 1);
        assertThat(testOtpVerification.getIdentifier()).isEqualTo(DEFAULT_IDENTIFIER);
        assertThat(testOtpVerification.getOtp()).isEqualTo(UPDATED_OTP);
        assertThat(testOtpVerification.getOtpType()).isEqualTo(DEFAULT_OTP_TYPE);
        assertThat(testOtpVerification.getPurpose()).isEqualTo(DEFAULT_PURPOSE);
        assertThat(testOtpVerification.getIsUsed()).isEqualTo(UPDATED_IS_USED);
        assertThat(testOtpVerification.getAttemptsCount()).isEqualTo(DEFAULT_ATTEMPTS_COUNT);
        assertThat(testOtpVerification.getMaxAttempts()).isEqualTo(DEFAULT_MAX_ATTEMPTS);
        assertThat(testOtpVerification.getGeneratedAt()).isEqualTo(UPDATED_GENERATED_AT);
        assertThat(testOtpVerification.getExpiresAt()).isEqualTo(UPDATED_EXPIRES_AT);
        assertThat(testOtpVerification.getVerifiedAt()).isEqualTo(DEFAULT_VERIFIED_AT);
        assertThat(testOtpVerification.getIpAddress()).isEqualTo(UPDATED_IP_ADDRESS);
        assertThat(testOtpVerification.getUserAgent()).isEqualTo(DEFAULT_USER_AGENT);
        assertThat(testOtpVerification.getDeviceFingerprint()).isEqualTo(DEFAULT_DEVICE_FINGERPRINT);
        assertThat(testOtpVerification.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testOtpVerification.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void fullUpdateOtpVerificationWithPatch() throws Exception {
        // Initialize the database
        otpVerificationRepository.saveAndFlush(otpVerification);

        int databaseSizeBeforeUpdate = otpVerificationRepository.findAll().size();

        // Update the otpVerification using partial update
        OtpVerification partialUpdatedOtpVerification = new OtpVerification();
        partialUpdatedOtpVerification.setId(otpVerification.getId());

        partialUpdatedOtpVerification
            .identifier(UPDATED_IDENTIFIER)
            .otp(UPDATED_OTP)
            .otpType(UPDATED_OTP_TYPE)
            .purpose(UPDATED_PURPOSE)
            .isUsed(UPDATED_IS_USED)
            .attemptsCount(UPDATED_ATTEMPTS_COUNT)
            .maxAttempts(UPDATED_MAX_ATTEMPTS)
            .generatedAt(UPDATED_GENERATED_AT)
            .expiresAt(UPDATED_EXPIRES_AT)
            .verifiedAt(UPDATED_VERIFIED_AT)
            .ipAddress(UPDATED_IP_ADDRESS)
            .userAgent(UPDATED_USER_AGENT)
            .deviceFingerprint(UPDATED_DEVICE_FINGERPRINT)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restOtpVerificationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedOtpVerification.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedOtpVerification))
            )
            .andExpect(status().isOk());

        // Validate the OtpVerification in the database
        List<OtpVerification> otpVerificationList = otpVerificationRepository.findAll();
        assertThat(otpVerificationList).hasSize(databaseSizeBeforeUpdate);
        OtpVerification testOtpVerification = otpVerificationList.get(otpVerificationList.size() - 1);
        assertThat(testOtpVerification.getIdentifier()).isEqualTo(UPDATED_IDENTIFIER);
        assertThat(testOtpVerification.getOtp()).isEqualTo(UPDATED_OTP);
        assertThat(testOtpVerification.getOtpType()).isEqualTo(UPDATED_OTP_TYPE);
        assertThat(testOtpVerification.getPurpose()).isEqualTo(UPDATED_PURPOSE);
        assertThat(testOtpVerification.getIsUsed()).isEqualTo(UPDATED_IS_USED);
        assertThat(testOtpVerification.getAttemptsCount()).isEqualTo(UPDATED_ATTEMPTS_COUNT);
        assertThat(testOtpVerification.getMaxAttempts()).isEqualTo(UPDATED_MAX_ATTEMPTS);
        assertThat(testOtpVerification.getGeneratedAt()).isEqualTo(UPDATED_GENERATED_AT);
        assertThat(testOtpVerification.getExpiresAt()).isEqualTo(UPDATED_EXPIRES_AT);
        assertThat(testOtpVerification.getVerifiedAt()).isEqualTo(UPDATED_VERIFIED_AT);
        assertThat(testOtpVerification.getIpAddress()).isEqualTo(UPDATED_IP_ADDRESS);
        assertThat(testOtpVerification.getUserAgent()).isEqualTo(UPDATED_USER_AGENT);
        assertThat(testOtpVerification.getDeviceFingerprint()).isEqualTo(UPDATED_DEVICE_FINGERPRINT);
        assertThat(testOtpVerification.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testOtpVerification.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void patchNonExistingOtpVerification() throws Exception {
        int databaseSizeBeforeUpdate = otpVerificationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        otpVerification.setId(count.incrementAndGet());

        // Create the OtpVerification
        OtpVerificationDTO otpVerificationDTO = otpVerificationMapper.toDto(otpVerification);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restOtpVerificationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, otpVerificationDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(otpVerificationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OtpVerification in the database
        List<OtpVerification> otpVerificationList = otpVerificationRepository.findAll();
        assertThat(otpVerificationList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchOtpVerification() throws Exception {
        int databaseSizeBeforeUpdate = otpVerificationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        otpVerification.setId(count.incrementAndGet());

        // Create the OtpVerification
        OtpVerificationDTO otpVerificationDTO = otpVerificationMapper.toDto(otpVerification);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOtpVerificationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(otpVerificationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OtpVerification in the database
        List<OtpVerification> otpVerificationList = otpVerificationRepository.findAll();
        assertThat(otpVerificationList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamOtpVerification() throws Exception {
        int databaseSizeBeforeUpdate = otpVerificationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        otpVerification.setId(count.incrementAndGet());

        // Create the OtpVerification
        OtpVerificationDTO otpVerificationDTO = otpVerificationMapper.toDto(otpVerification);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOtpVerificationMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(otpVerificationDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the OtpVerification in the database
        List<OtpVerification> otpVerificationList = otpVerificationRepository.findAll();
        assertThat(otpVerificationList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteOtpVerification() throws Exception {
        // Initialize the database
        otpVerificationRepository.saveAndFlush(otpVerification);
        otpVerificationRepository.save(otpVerification);
        otpVerificationSearchRepository.save(otpVerification);

        int databaseSizeBeforeDelete = otpVerificationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the otpVerification
        restOtpVerificationMockMvc
            .perform(delete(ENTITY_API_URL_ID, otpVerification.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<OtpVerification> otpVerificationList = otpVerificationRepository.findAll();
        assertThat(otpVerificationList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(otpVerificationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchOtpVerification() throws Exception {
        // Initialize the database
        otpVerification = otpVerificationRepository.saveAndFlush(otpVerification);
        otpVerificationSearchRepository.save(otpVerification);

        // Search the otpVerification
        restOtpVerificationMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + otpVerification.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(otpVerification.getId().intValue())))
            .andExpect(jsonPath("$.[*].identifier").value(hasItem(DEFAULT_IDENTIFIER)))
            .andExpect(jsonPath("$.[*].otp").value(hasItem(DEFAULT_OTP)))
            .andExpect(jsonPath("$.[*].otpType").value(hasItem(DEFAULT_OTP_TYPE.toString())))
            .andExpect(jsonPath("$.[*].purpose").value(hasItem(DEFAULT_PURPOSE.toString())))
            .andExpect(jsonPath("$.[*].isUsed").value(hasItem(DEFAULT_IS_USED.booleanValue())))
            .andExpect(jsonPath("$.[*].attemptsCount").value(hasItem(DEFAULT_ATTEMPTS_COUNT)))
            .andExpect(jsonPath("$.[*].maxAttempts").value(hasItem(DEFAULT_MAX_ATTEMPTS)))
            .andExpect(jsonPath("$.[*].generatedAt").value(hasItem(DEFAULT_GENERATED_AT.toString())))
            .andExpect(jsonPath("$.[*].expiresAt").value(hasItem(DEFAULT_EXPIRES_AT.toString())))
            .andExpect(jsonPath("$.[*].verifiedAt").value(hasItem(DEFAULT_VERIFIED_AT.toString())))
            .andExpect(jsonPath("$.[*].ipAddress").value(hasItem(DEFAULT_IP_ADDRESS)))
            .andExpect(jsonPath("$.[*].userAgent").value(hasItem(DEFAULT_USER_AGENT)))
            .andExpect(jsonPath("$.[*].deviceFingerprint").value(hasItem(DEFAULT_DEVICE_FINGERPRINT)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }
}
