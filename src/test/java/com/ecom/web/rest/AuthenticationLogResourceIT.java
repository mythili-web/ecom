package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.AuthenticationLog;
import com.ecom.domain.User;
import com.ecom.domain.enumeration.AuthMethod;
import com.ecom.domain.enumeration.AuthStatus;
import com.ecom.repository.AuthenticationLogRepository;
import com.ecom.repository.search.AuthenticationLogSearchRepository;
import com.ecom.service.dto.AuthenticationLogDTO;
import com.ecom.service.mapper.AuthenticationLogMapper;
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
 * Integration tests for the {@link AuthenticationLogResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class AuthenticationLogResourceIT {

    private static final String DEFAULT_USERNAME = "AAAAAAAAAA";
    private static final String UPDATED_USERNAME = "BBBBBBBBBB";

    private static final AuthMethod DEFAULT_AUTH_METHOD = AuthMethod.EMAIL;
    private static final AuthMethod UPDATED_AUTH_METHOD = AuthMethod.PHONE;

    private static final String DEFAULT_PROVIDER = "AAAAAAAAAA";
    private static final String UPDATED_PROVIDER = "BBBBBBBBBB";

    private static final AuthStatus DEFAULT_STATUS = AuthStatus.SUCCESS;
    private static final AuthStatus UPDATED_STATUS = AuthStatus.FAILED;

    private static final String DEFAULT_IP_ADDRESS = "AAAAAAAAAA";
    private static final String UPDATED_IP_ADDRESS = "BBBBBBBBBB";

    private static final String DEFAULT_USER_AGENT = "AAAAAAAAAA";
    private static final String UPDATED_USER_AGENT = "BBBBBBBBBB";

    private static final String DEFAULT_LOCATION = "AAAAAAAAAA";
    private static final String UPDATED_LOCATION = "BBBBBBBBBB";

    private static final String DEFAULT_DEVICE_INFO = "AAAAAAAAAA";
    private static final String UPDATED_DEVICE_INFO = "BBBBBBBBBB";

    private static final String DEFAULT_FAILURE_REASON = "AAAAAAAAAA";
    private static final String UPDATED_FAILURE_REASON = "BBBBBBBBBB";

    private static final String DEFAULT_SESSION_ID = "AAAAAAAAAA";
    private static final String UPDATED_SESSION_ID = "BBBBBBBBBB";

    private static final Instant DEFAULT_ATTEMPTED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_ATTEMPTED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_COMPLETED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_COMPLETED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Boolean DEFAULT_IS_SUCCESSFUL = false;
    private static final Boolean UPDATED_IS_SUCCESSFUL = true;

    private static final Boolean DEFAULT_TWO_FACTOR_USED = false;
    private static final Boolean UPDATED_TWO_FACTOR_USED = true;

    private static final Double DEFAULT_RISK_SCORE = 0D;
    private static final Double UPDATED_RISK_SCORE = 1D;

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_MODIFIED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_MODIFIED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/authentication-logs";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/authentication-logs";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private AuthenticationLogRepository authenticationLogRepository;

    @Autowired
    private AuthenticationLogMapper authenticationLogMapper;

    @Autowired
    private AuthenticationLogSearchRepository authenticationLogSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restAuthenticationLogMockMvc;

    private AuthenticationLog authenticationLog;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AuthenticationLog createEntity(EntityManager em) {
        AuthenticationLog authenticationLog = new AuthenticationLog()
            .username(DEFAULT_USERNAME)
            .authMethod(DEFAULT_AUTH_METHOD)
            .provider(DEFAULT_PROVIDER)
            .status(DEFAULT_STATUS)
            .ipAddress(DEFAULT_IP_ADDRESS)
            .userAgent(DEFAULT_USER_AGENT)
            .location(DEFAULT_LOCATION)
            .deviceInfo(DEFAULT_DEVICE_INFO)
            .failureReason(DEFAULT_FAILURE_REASON)
            .sessionId(DEFAULT_SESSION_ID)
            .attemptedAt(DEFAULT_ATTEMPTED_AT)
            .completedAt(DEFAULT_COMPLETED_AT)
            .isSuccessful(DEFAULT_IS_SUCCESSFUL)
            .twoFactorUsed(DEFAULT_TWO_FACTOR_USED)
            .riskScore(DEFAULT_RISK_SCORE)
            .createdDate(DEFAULT_CREATED_DATE)
            .modifiedDate(DEFAULT_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        authenticationLog.setCreatedBy(user);
        return authenticationLog;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AuthenticationLog createUpdatedEntity(EntityManager em) {
        AuthenticationLog authenticationLog = new AuthenticationLog()
            .username(UPDATED_USERNAME)
            .authMethod(UPDATED_AUTH_METHOD)
            .provider(UPDATED_PROVIDER)
            .status(UPDATED_STATUS)
            .ipAddress(UPDATED_IP_ADDRESS)
            .userAgent(UPDATED_USER_AGENT)
            .location(UPDATED_LOCATION)
            .deviceInfo(UPDATED_DEVICE_INFO)
            .failureReason(UPDATED_FAILURE_REASON)
            .sessionId(UPDATED_SESSION_ID)
            .attemptedAt(UPDATED_ATTEMPTED_AT)
            .completedAt(UPDATED_COMPLETED_AT)
            .isSuccessful(UPDATED_IS_SUCCESSFUL)
            .twoFactorUsed(UPDATED_TWO_FACTOR_USED)
            .riskScore(UPDATED_RISK_SCORE)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        authenticationLog.setCreatedBy(user);
        return authenticationLog;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        authenticationLogSearchRepository.deleteAll();
        assertThat(authenticationLogSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        authenticationLog = createEntity(em);
    }

    @Test
    @Transactional
    void createAuthenticationLog() throws Exception {
        int databaseSizeBeforeCreate = authenticationLogRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
        // Create the AuthenticationLog
        AuthenticationLogDTO authenticationLogDTO = authenticationLogMapper.toDto(authenticationLog);
        restAuthenticationLogMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(authenticationLogDTO))
            )
            .andExpect(status().isCreated());

        // Validate the AuthenticationLog in the database
        List<AuthenticationLog> authenticationLogList = authenticationLogRepository.findAll();
        assertThat(authenticationLogList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        AuthenticationLog testAuthenticationLog = authenticationLogList.get(authenticationLogList.size() - 1);
        assertThat(testAuthenticationLog.getUsername()).isEqualTo(DEFAULT_USERNAME);
        assertThat(testAuthenticationLog.getAuthMethod()).isEqualTo(DEFAULT_AUTH_METHOD);
        assertThat(testAuthenticationLog.getProvider()).isEqualTo(DEFAULT_PROVIDER);
        assertThat(testAuthenticationLog.getStatus()).isEqualTo(DEFAULT_STATUS);
        assertThat(testAuthenticationLog.getIpAddress()).isEqualTo(DEFAULT_IP_ADDRESS);
        assertThat(testAuthenticationLog.getUserAgent()).isEqualTo(DEFAULT_USER_AGENT);
        assertThat(testAuthenticationLog.getLocation()).isEqualTo(DEFAULT_LOCATION);
        assertThat(testAuthenticationLog.getDeviceInfo()).isEqualTo(DEFAULT_DEVICE_INFO);
        assertThat(testAuthenticationLog.getFailureReason()).isEqualTo(DEFAULT_FAILURE_REASON);
        assertThat(testAuthenticationLog.getSessionId()).isEqualTo(DEFAULT_SESSION_ID);
        assertThat(testAuthenticationLog.getAttemptedAt()).isEqualTo(DEFAULT_ATTEMPTED_AT);
        assertThat(testAuthenticationLog.getCompletedAt()).isEqualTo(DEFAULT_COMPLETED_AT);
        assertThat(testAuthenticationLog.getIsSuccessful()).isEqualTo(DEFAULT_IS_SUCCESSFUL);
        assertThat(testAuthenticationLog.getTwoFactorUsed()).isEqualTo(DEFAULT_TWO_FACTOR_USED);
        assertThat(testAuthenticationLog.getRiskScore()).isEqualTo(DEFAULT_RISK_SCORE);
        assertThat(testAuthenticationLog.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testAuthenticationLog.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void createAuthenticationLogWithExistingId() throws Exception {
        // Create the AuthenticationLog with an existing ID
        authenticationLog.setId(1L);
        AuthenticationLogDTO authenticationLogDTO = authenticationLogMapper.toDto(authenticationLog);

        int databaseSizeBeforeCreate = authenticationLogRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restAuthenticationLogMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(authenticationLogDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AuthenticationLog in the database
        List<AuthenticationLog> authenticationLogList = authenticationLogRepository.findAll();
        assertThat(authenticationLogList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkUsernameIsRequired() throws Exception {
        int databaseSizeBeforeTest = authenticationLogRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
        // set the field null
        authenticationLog.setUsername(null);

        // Create the AuthenticationLog, which fails.
        AuthenticationLogDTO authenticationLogDTO = authenticationLogMapper.toDto(authenticationLog);

        restAuthenticationLogMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(authenticationLogDTO))
            )
            .andExpect(status().isBadRequest());

        List<AuthenticationLog> authenticationLogList = authenticationLogRepository.findAll();
        assertThat(authenticationLogList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkAuthMethodIsRequired() throws Exception {
        int databaseSizeBeforeTest = authenticationLogRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
        // set the field null
        authenticationLog.setAuthMethod(null);

        // Create the AuthenticationLog, which fails.
        AuthenticationLogDTO authenticationLogDTO = authenticationLogMapper.toDto(authenticationLog);

        restAuthenticationLogMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(authenticationLogDTO))
            )
            .andExpect(status().isBadRequest());

        List<AuthenticationLog> authenticationLogList = authenticationLogRepository.findAll();
        assertThat(authenticationLogList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        int databaseSizeBeforeTest = authenticationLogRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
        // set the field null
        authenticationLog.setStatus(null);

        // Create the AuthenticationLog, which fails.
        AuthenticationLogDTO authenticationLogDTO = authenticationLogMapper.toDto(authenticationLog);

        restAuthenticationLogMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(authenticationLogDTO))
            )
            .andExpect(status().isBadRequest());

        List<AuthenticationLog> authenticationLogList = authenticationLogRepository.findAll();
        assertThat(authenticationLogList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkAttemptedAtIsRequired() throws Exception {
        int databaseSizeBeforeTest = authenticationLogRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
        // set the field null
        authenticationLog.setAttemptedAt(null);

        // Create the AuthenticationLog, which fails.
        AuthenticationLogDTO authenticationLogDTO = authenticationLogMapper.toDto(authenticationLog);

        restAuthenticationLogMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(authenticationLogDTO))
            )
            .andExpect(status().isBadRequest());

        List<AuthenticationLog> authenticationLogList = authenticationLogRepository.findAll();
        assertThat(authenticationLogList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsSuccessfulIsRequired() throws Exception {
        int databaseSizeBeforeTest = authenticationLogRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
        // set the field null
        authenticationLog.setIsSuccessful(null);

        // Create the AuthenticationLog, which fails.
        AuthenticationLogDTO authenticationLogDTO = authenticationLogMapper.toDto(authenticationLog);

        restAuthenticationLogMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(authenticationLogDTO))
            )
            .andExpect(status().isBadRequest());

        List<AuthenticationLog> authenticationLogList = authenticationLogRepository.findAll();
        assertThat(authenticationLogList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = authenticationLogRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
        // set the field null
        authenticationLog.setCreatedDate(null);

        // Create the AuthenticationLog, which fails.
        AuthenticationLogDTO authenticationLogDTO = authenticationLogMapper.toDto(authenticationLog);

        restAuthenticationLogMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(authenticationLogDTO))
            )
            .andExpect(status().isBadRequest());

        List<AuthenticationLog> authenticationLogList = authenticationLogRepository.findAll();
        assertThat(authenticationLogList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllAuthenticationLogs() throws Exception {
        // Initialize the database
        authenticationLogRepository.saveAndFlush(authenticationLog);

        // Get all the authenticationLogList
        restAuthenticationLogMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(authenticationLog.getId().intValue())))
            .andExpect(jsonPath("$.[*].username").value(hasItem(DEFAULT_USERNAME)))
            .andExpect(jsonPath("$.[*].authMethod").value(hasItem(DEFAULT_AUTH_METHOD.toString())))
            .andExpect(jsonPath("$.[*].provider").value(hasItem(DEFAULT_PROVIDER)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].ipAddress").value(hasItem(DEFAULT_IP_ADDRESS)))
            .andExpect(jsonPath("$.[*].userAgent").value(hasItem(DEFAULT_USER_AGENT)))
            .andExpect(jsonPath("$.[*].location").value(hasItem(DEFAULT_LOCATION)))
            .andExpect(jsonPath("$.[*].deviceInfo").value(hasItem(DEFAULT_DEVICE_INFO)))
            .andExpect(jsonPath("$.[*].failureReason").value(hasItem(DEFAULT_FAILURE_REASON)))
            .andExpect(jsonPath("$.[*].sessionId").value(hasItem(DEFAULT_SESSION_ID)))
            .andExpect(jsonPath("$.[*].attemptedAt").value(hasItem(DEFAULT_ATTEMPTED_AT.toString())))
            .andExpect(jsonPath("$.[*].completedAt").value(hasItem(DEFAULT_COMPLETED_AT.toString())))
            .andExpect(jsonPath("$.[*].isSuccessful").value(hasItem(DEFAULT_IS_SUCCESSFUL.booleanValue())))
            .andExpect(jsonPath("$.[*].twoFactorUsed").value(hasItem(DEFAULT_TWO_FACTOR_USED.booleanValue())))
            .andExpect(jsonPath("$.[*].riskScore").value(hasItem(DEFAULT_RISK_SCORE.doubleValue())))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }

    @Test
    @Transactional
    void getAuthenticationLog() throws Exception {
        // Initialize the database
        authenticationLogRepository.saveAndFlush(authenticationLog);

        // Get the authenticationLog
        restAuthenticationLogMockMvc
            .perform(get(ENTITY_API_URL_ID, authenticationLog.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(authenticationLog.getId().intValue()))
            .andExpect(jsonPath("$.username").value(DEFAULT_USERNAME))
            .andExpect(jsonPath("$.authMethod").value(DEFAULT_AUTH_METHOD.toString()))
            .andExpect(jsonPath("$.provider").value(DEFAULT_PROVIDER))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.ipAddress").value(DEFAULT_IP_ADDRESS))
            .andExpect(jsonPath("$.userAgent").value(DEFAULT_USER_AGENT))
            .andExpect(jsonPath("$.location").value(DEFAULT_LOCATION))
            .andExpect(jsonPath("$.deviceInfo").value(DEFAULT_DEVICE_INFO))
            .andExpect(jsonPath("$.failureReason").value(DEFAULT_FAILURE_REASON))
            .andExpect(jsonPath("$.sessionId").value(DEFAULT_SESSION_ID))
            .andExpect(jsonPath("$.attemptedAt").value(DEFAULT_ATTEMPTED_AT.toString()))
            .andExpect(jsonPath("$.completedAt").value(DEFAULT_COMPLETED_AT.toString()))
            .andExpect(jsonPath("$.isSuccessful").value(DEFAULT_IS_SUCCESSFUL.booleanValue()))
            .andExpect(jsonPath("$.twoFactorUsed").value(DEFAULT_TWO_FACTOR_USED.booleanValue()))
            .andExpect(jsonPath("$.riskScore").value(DEFAULT_RISK_SCORE.doubleValue()))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.modifiedDate").value(DEFAULT_MODIFIED_DATE.toString()));
    }

    @Test
    @Transactional
    void getNonExistingAuthenticationLog() throws Exception {
        // Get the authenticationLog
        restAuthenticationLogMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingAuthenticationLog() throws Exception {
        // Initialize the database
        authenticationLogRepository.saveAndFlush(authenticationLog);

        int databaseSizeBeforeUpdate = authenticationLogRepository.findAll().size();
        authenticationLogSearchRepository.save(authenticationLog);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());

        // Update the authenticationLog
        AuthenticationLog updatedAuthenticationLog = authenticationLogRepository.findById(authenticationLog.getId()).get();
        // Disconnect from session so that the updates on updatedAuthenticationLog are not directly saved in db
        em.detach(updatedAuthenticationLog);
        updatedAuthenticationLog
            .username(UPDATED_USERNAME)
            .authMethod(UPDATED_AUTH_METHOD)
            .provider(UPDATED_PROVIDER)
            .status(UPDATED_STATUS)
            .ipAddress(UPDATED_IP_ADDRESS)
            .userAgent(UPDATED_USER_AGENT)
            .location(UPDATED_LOCATION)
            .deviceInfo(UPDATED_DEVICE_INFO)
            .failureReason(UPDATED_FAILURE_REASON)
            .sessionId(UPDATED_SESSION_ID)
            .attemptedAt(UPDATED_ATTEMPTED_AT)
            .completedAt(UPDATED_COMPLETED_AT)
            .isSuccessful(UPDATED_IS_SUCCESSFUL)
            .twoFactorUsed(UPDATED_TWO_FACTOR_USED)
            .riskScore(UPDATED_RISK_SCORE)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        AuthenticationLogDTO authenticationLogDTO = authenticationLogMapper.toDto(updatedAuthenticationLog);

        restAuthenticationLogMockMvc
            .perform(
                put(ENTITY_API_URL_ID, authenticationLogDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(authenticationLogDTO))
            )
            .andExpect(status().isOk());

        // Validate the AuthenticationLog in the database
        List<AuthenticationLog> authenticationLogList = authenticationLogRepository.findAll();
        assertThat(authenticationLogList).hasSize(databaseSizeBeforeUpdate);
        AuthenticationLog testAuthenticationLog = authenticationLogList.get(authenticationLogList.size() - 1);
        assertThat(testAuthenticationLog.getUsername()).isEqualTo(UPDATED_USERNAME);
        assertThat(testAuthenticationLog.getAuthMethod()).isEqualTo(UPDATED_AUTH_METHOD);
        assertThat(testAuthenticationLog.getProvider()).isEqualTo(UPDATED_PROVIDER);
        assertThat(testAuthenticationLog.getStatus()).isEqualTo(UPDATED_STATUS);
        assertThat(testAuthenticationLog.getIpAddress()).isEqualTo(UPDATED_IP_ADDRESS);
        assertThat(testAuthenticationLog.getUserAgent()).isEqualTo(UPDATED_USER_AGENT);
        assertThat(testAuthenticationLog.getLocation()).isEqualTo(UPDATED_LOCATION);
        assertThat(testAuthenticationLog.getDeviceInfo()).isEqualTo(UPDATED_DEVICE_INFO);
        assertThat(testAuthenticationLog.getFailureReason()).isEqualTo(UPDATED_FAILURE_REASON);
        assertThat(testAuthenticationLog.getSessionId()).isEqualTo(UPDATED_SESSION_ID);
        assertThat(testAuthenticationLog.getAttemptedAt()).isEqualTo(UPDATED_ATTEMPTED_AT);
        assertThat(testAuthenticationLog.getCompletedAt()).isEqualTo(UPDATED_COMPLETED_AT);
        assertThat(testAuthenticationLog.getIsSuccessful()).isEqualTo(UPDATED_IS_SUCCESSFUL);
        assertThat(testAuthenticationLog.getTwoFactorUsed()).isEqualTo(UPDATED_TWO_FACTOR_USED);
        assertThat(testAuthenticationLog.getRiskScore()).isEqualTo(UPDATED_RISK_SCORE);
        assertThat(testAuthenticationLog.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testAuthenticationLog.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<AuthenticationLog> authenticationLogSearchList = IterableUtils.toList(authenticationLogSearchRepository.findAll());
                AuthenticationLog testAuthenticationLogSearch = authenticationLogSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testAuthenticationLogSearch.getUsername()).isEqualTo(UPDATED_USERNAME);
                assertThat(testAuthenticationLogSearch.getAuthMethod()).isEqualTo(UPDATED_AUTH_METHOD);
                assertThat(testAuthenticationLogSearch.getProvider()).isEqualTo(UPDATED_PROVIDER);
                assertThat(testAuthenticationLogSearch.getStatus()).isEqualTo(UPDATED_STATUS);
                assertThat(testAuthenticationLogSearch.getIpAddress()).isEqualTo(UPDATED_IP_ADDRESS);
                assertThat(testAuthenticationLogSearch.getUserAgent()).isEqualTo(UPDATED_USER_AGENT);
                assertThat(testAuthenticationLogSearch.getLocation()).isEqualTo(UPDATED_LOCATION);
                assertThat(testAuthenticationLogSearch.getDeviceInfo()).isEqualTo(UPDATED_DEVICE_INFO);
                assertThat(testAuthenticationLogSearch.getFailureReason()).isEqualTo(UPDATED_FAILURE_REASON);
                assertThat(testAuthenticationLogSearch.getSessionId()).isEqualTo(UPDATED_SESSION_ID);
                assertThat(testAuthenticationLogSearch.getAttemptedAt()).isEqualTo(UPDATED_ATTEMPTED_AT);
                assertThat(testAuthenticationLogSearch.getCompletedAt()).isEqualTo(UPDATED_COMPLETED_AT);
                assertThat(testAuthenticationLogSearch.getIsSuccessful()).isEqualTo(UPDATED_IS_SUCCESSFUL);
                assertThat(testAuthenticationLogSearch.getTwoFactorUsed()).isEqualTo(UPDATED_TWO_FACTOR_USED);
                assertThat(testAuthenticationLogSearch.getRiskScore()).isEqualTo(UPDATED_RISK_SCORE);
                assertThat(testAuthenticationLogSearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testAuthenticationLogSearch.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
            });
    }

    @Test
    @Transactional
    void putNonExistingAuthenticationLog() throws Exception {
        int databaseSizeBeforeUpdate = authenticationLogRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
        authenticationLog.setId(count.incrementAndGet());

        // Create the AuthenticationLog
        AuthenticationLogDTO authenticationLogDTO = authenticationLogMapper.toDto(authenticationLog);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAuthenticationLogMockMvc
            .perform(
                put(ENTITY_API_URL_ID, authenticationLogDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(authenticationLogDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AuthenticationLog in the database
        List<AuthenticationLog> authenticationLogList = authenticationLogRepository.findAll();
        assertThat(authenticationLogList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchAuthenticationLog() throws Exception {
        int databaseSizeBeforeUpdate = authenticationLogRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
        authenticationLog.setId(count.incrementAndGet());

        // Create the AuthenticationLog
        AuthenticationLogDTO authenticationLogDTO = authenticationLogMapper.toDto(authenticationLog);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAuthenticationLogMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(authenticationLogDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AuthenticationLog in the database
        List<AuthenticationLog> authenticationLogList = authenticationLogRepository.findAll();
        assertThat(authenticationLogList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamAuthenticationLog() throws Exception {
        int databaseSizeBeforeUpdate = authenticationLogRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
        authenticationLog.setId(count.incrementAndGet());

        // Create the AuthenticationLog
        AuthenticationLogDTO authenticationLogDTO = authenticationLogMapper.toDto(authenticationLog);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAuthenticationLogMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(authenticationLogDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the AuthenticationLog in the database
        List<AuthenticationLog> authenticationLogList = authenticationLogRepository.findAll();
        assertThat(authenticationLogList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateAuthenticationLogWithPatch() throws Exception {
        // Initialize the database
        authenticationLogRepository.saveAndFlush(authenticationLog);

        int databaseSizeBeforeUpdate = authenticationLogRepository.findAll().size();

        // Update the authenticationLog using partial update
        AuthenticationLog partialUpdatedAuthenticationLog = new AuthenticationLog();
        partialUpdatedAuthenticationLog.setId(authenticationLog.getId());

        partialUpdatedAuthenticationLog
            .username(UPDATED_USERNAME)
            .authMethod(UPDATED_AUTH_METHOD)
            .userAgent(UPDATED_USER_AGENT)
            .failureReason(UPDATED_FAILURE_REASON)
            .sessionId(UPDATED_SESSION_ID)
            .isSuccessful(UPDATED_IS_SUCCESSFUL)
            .twoFactorUsed(UPDATED_TWO_FACTOR_USED)
            .riskScore(UPDATED_RISK_SCORE)
            .createdDate(UPDATED_CREATED_DATE);

        restAuthenticationLogMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAuthenticationLog.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedAuthenticationLog))
            )
            .andExpect(status().isOk());

        // Validate the AuthenticationLog in the database
        List<AuthenticationLog> authenticationLogList = authenticationLogRepository.findAll();
        assertThat(authenticationLogList).hasSize(databaseSizeBeforeUpdate);
        AuthenticationLog testAuthenticationLog = authenticationLogList.get(authenticationLogList.size() - 1);
        assertThat(testAuthenticationLog.getUsername()).isEqualTo(UPDATED_USERNAME);
        assertThat(testAuthenticationLog.getAuthMethod()).isEqualTo(UPDATED_AUTH_METHOD);
        assertThat(testAuthenticationLog.getProvider()).isEqualTo(DEFAULT_PROVIDER);
        assertThat(testAuthenticationLog.getStatus()).isEqualTo(DEFAULT_STATUS);
        assertThat(testAuthenticationLog.getIpAddress()).isEqualTo(DEFAULT_IP_ADDRESS);
        assertThat(testAuthenticationLog.getUserAgent()).isEqualTo(UPDATED_USER_AGENT);
        assertThat(testAuthenticationLog.getLocation()).isEqualTo(DEFAULT_LOCATION);
        assertThat(testAuthenticationLog.getDeviceInfo()).isEqualTo(DEFAULT_DEVICE_INFO);
        assertThat(testAuthenticationLog.getFailureReason()).isEqualTo(UPDATED_FAILURE_REASON);
        assertThat(testAuthenticationLog.getSessionId()).isEqualTo(UPDATED_SESSION_ID);
        assertThat(testAuthenticationLog.getAttemptedAt()).isEqualTo(DEFAULT_ATTEMPTED_AT);
        assertThat(testAuthenticationLog.getCompletedAt()).isEqualTo(DEFAULT_COMPLETED_AT);
        assertThat(testAuthenticationLog.getIsSuccessful()).isEqualTo(UPDATED_IS_SUCCESSFUL);
        assertThat(testAuthenticationLog.getTwoFactorUsed()).isEqualTo(UPDATED_TWO_FACTOR_USED);
        assertThat(testAuthenticationLog.getRiskScore()).isEqualTo(UPDATED_RISK_SCORE);
        assertThat(testAuthenticationLog.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testAuthenticationLog.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void fullUpdateAuthenticationLogWithPatch() throws Exception {
        // Initialize the database
        authenticationLogRepository.saveAndFlush(authenticationLog);

        int databaseSizeBeforeUpdate = authenticationLogRepository.findAll().size();

        // Update the authenticationLog using partial update
        AuthenticationLog partialUpdatedAuthenticationLog = new AuthenticationLog();
        partialUpdatedAuthenticationLog.setId(authenticationLog.getId());

        partialUpdatedAuthenticationLog
            .username(UPDATED_USERNAME)
            .authMethod(UPDATED_AUTH_METHOD)
            .provider(UPDATED_PROVIDER)
            .status(UPDATED_STATUS)
            .ipAddress(UPDATED_IP_ADDRESS)
            .userAgent(UPDATED_USER_AGENT)
            .location(UPDATED_LOCATION)
            .deviceInfo(UPDATED_DEVICE_INFO)
            .failureReason(UPDATED_FAILURE_REASON)
            .sessionId(UPDATED_SESSION_ID)
            .attemptedAt(UPDATED_ATTEMPTED_AT)
            .completedAt(UPDATED_COMPLETED_AT)
            .isSuccessful(UPDATED_IS_SUCCESSFUL)
            .twoFactorUsed(UPDATED_TWO_FACTOR_USED)
            .riskScore(UPDATED_RISK_SCORE)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restAuthenticationLogMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAuthenticationLog.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedAuthenticationLog))
            )
            .andExpect(status().isOk());

        // Validate the AuthenticationLog in the database
        List<AuthenticationLog> authenticationLogList = authenticationLogRepository.findAll();
        assertThat(authenticationLogList).hasSize(databaseSizeBeforeUpdate);
        AuthenticationLog testAuthenticationLog = authenticationLogList.get(authenticationLogList.size() - 1);
        assertThat(testAuthenticationLog.getUsername()).isEqualTo(UPDATED_USERNAME);
        assertThat(testAuthenticationLog.getAuthMethod()).isEqualTo(UPDATED_AUTH_METHOD);
        assertThat(testAuthenticationLog.getProvider()).isEqualTo(UPDATED_PROVIDER);
        assertThat(testAuthenticationLog.getStatus()).isEqualTo(UPDATED_STATUS);
        assertThat(testAuthenticationLog.getIpAddress()).isEqualTo(UPDATED_IP_ADDRESS);
        assertThat(testAuthenticationLog.getUserAgent()).isEqualTo(UPDATED_USER_AGENT);
        assertThat(testAuthenticationLog.getLocation()).isEqualTo(UPDATED_LOCATION);
        assertThat(testAuthenticationLog.getDeviceInfo()).isEqualTo(UPDATED_DEVICE_INFO);
        assertThat(testAuthenticationLog.getFailureReason()).isEqualTo(UPDATED_FAILURE_REASON);
        assertThat(testAuthenticationLog.getSessionId()).isEqualTo(UPDATED_SESSION_ID);
        assertThat(testAuthenticationLog.getAttemptedAt()).isEqualTo(UPDATED_ATTEMPTED_AT);
        assertThat(testAuthenticationLog.getCompletedAt()).isEqualTo(UPDATED_COMPLETED_AT);
        assertThat(testAuthenticationLog.getIsSuccessful()).isEqualTo(UPDATED_IS_SUCCESSFUL);
        assertThat(testAuthenticationLog.getTwoFactorUsed()).isEqualTo(UPDATED_TWO_FACTOR_USED);
        assertThat(testAuthenticationLog.getRiskScore()).isEqualTo(UPDATED_RISK_SCORE);
        assertThat(testAuthenticationLog.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testAuthenticationLog.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void patchNonExistingAuthenticationLog() throws Exception {
        int databaseSizeBeforeUpdate = authenticationLogRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
        authenticationLog.setId(count.incrementAndGet());

        // Create the AuthenticationLog
        AuthenticationLogDTO authenticationLogDTO = authenticationLogMapper.toDto(authenticationLog);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAuthenticationLogMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, authenticationLogDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(authenticationLogDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AuthenticationLog in the database
        List<AuthenticationLog> authenticationLogList = authenticationLogRepository.findAll();
        assertThat(authenticationLogList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchAuthenticationLog() throws Exception {
        int databaseSizeBeforeUpdate = authenticationLogRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
        authenticationLog.setId(count.incrementAndGet());

        // Create the AuthenticationLog
        AuthenticationLogDTO authenticationLogDTO = authenticationLogMapper.toDto(authenticationLog);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAuthenticationLogMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(authenticationLogDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AuthenticationLog in the database
        List<AuthenticationLog> authenticationLogList = authenticationLogRepository.findAll();
        assertThat(authenticationLogList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamAuthenticationLog() throws Exception {
        int databaseSizeBeforeUpdate = authenticationLogRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
        authenticationLog.setId(count.incrementAndGet());

        // Create the AuthenticationLog
        AuthenticationLogDTO authenticationLogDTO = authenticationLogMapper.toDto(authenticationLog);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAuthenticationLogMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(authenticationLogDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the AuthenticationLog in the database
        List<AuthenticationLog> authenticationLogList = authenticationLogRepository.findAll();
        assertThat(authenticationLogList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteAuthenticationLog() throws Exception {
        // Initialize the database
        authenticationLogRepository.saveAndFlush(authenticationLog);
        authenticationLogRepository.save(authenticationLog);
        authenticationLogSearchRepository.save(authenticationLog);

        int databaseSizeBeforeDelete = authenticationLogRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the authenticationLog
        restAuthenticationLogMockMvc
            .perform(delete(ENTITY_API_URL_ID, authenticationLog.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<AuthenticationLog> authenticationLogList = authenticationLogRepository.findAll();
        assertThat(authenticationLogList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(authenticationLogSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchAuthenticationLog() throws Exception {
        // Initialize the database
        authenticationLog = authenticationLogRepository.saveAndFlush(authenticationLog);
        authenticationLogSearchRepository.save(authenticationLog);

        // Search the authenticationLog
        restAuthenticationLogMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + authenticationLog.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(authenticationLog.getId().intValue())))
            .andExpect(jsonPath("$.[*].username").value(hasItem(DEFAULT_USERNAME)))
            .andExpect(jsonPath("$.[*].authMethod").value(hasItem(DEFAULT_AUTH_METHOD.toString())))
            .andExpect(jsonPath("$.[*].provider").value(hasItem(DEFAULT_PROVIDER)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].ipAddress").value(hasItem(DEFAULT_IP_ADDRESS)))
            .andExpect(jsonPath("$.[*].userAgent").value(hasItem(DEFAULT_USER_AGENT)))
            .andExpect(jsonPath("$.[*].location").value(hasItem(DEFAULT_LOCATION)))
            .andExpect(jsonPath("$.[*].deviceInfo").value(hasItem(DEFAULT_DEVICE_INFO)))
            .andExpect(jsonPath("$.[*].failureReason").value(hasItem(DEFAULT_FAILURE_REASON)))
            .andExpect(jsonPath("$.[*].sessionId").value(hasItem(DEFAULT_SESSION_ID)))
            .andExpect(jsonPath("$.[*].attemptedAt").value(hasItem(DEFAULT_ATTEMPTED_AT.toString())))
            .andExpect(jsonPath("$.[*].completedAt").value(hasItem(DEFAULT_COMPLETED_AT.toString())))
            .andExpect(jsonPath("$.[*].isSuccessful").value(hasItem(DEFAULT_IS_SUCCESSFUL.booleanValue())))
            .andExpect(jsonPath("$.[*].twoFactorUsed").value(hasItem(DEFAULT_TWO_FACTOR_USED.booleanValue())))
            .andExpect(jsonPath("$.[*].riskScore").value(hasItem(DEFAULT_RISK_SCORE.doubleValue())))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }
}
