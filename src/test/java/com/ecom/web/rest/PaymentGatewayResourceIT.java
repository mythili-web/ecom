package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.PaymentGateway;
import com.ecom.domain.User;
import com.ecom.repository.PaymentGatewayRepository;
import com.ecom.repository.search.PaymentGatewaySearchRepository;
import com.ecom.service.dto.PaymentGatewayDTO;
import com.ecom.service.mapper.PaymentGatewayMapper;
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
 * Integration tests for the {@link PaymentGatewayResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class PaymentGatewayResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_CODE = "AAAAAAAAAA";
    private static final String UPDATED_CODE = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final String DEFAULT_SUPPORTED_CURRENCIES = "AAAAAAAAAA";
    private static final String UPDATED_SUPPORTED_CURRENCIES = "BBBBBBBBBB";

    private static final String DEFAULT_SUPPORTED_COUNTRIES = "AAAAAAAAAA";
    private static final String UPDATED_SUPPORTED_COUNTRIES = "BBBBBBBBBB";

    private static final String DEFAULT_LOGO_URL = "AAAAAAAAAA";
    private static final String UPDATED_LOGO_URL = "BBBBBBBBBB";

    private static final String DEFAULT_WEBSITE_URL = "AAAAAAAAAA";
    private static final String UPDATED_WEBSITE_URL = "BBBBBBBBBB";

    private static final String DEFAULT_API_VERSION = "AAAAAAAAAA";
    private static final String UPDATED_API_VERSION = "BBBBBBBBBB";

    private static final Boolean DEFAULT_TEST_MODE = false;
    private static final Boolean UPDATED_TEST_MODE = true;

    private static final String DEFAULT_CONFIGURATION = "AAAAAAAAAA";
    private static final String UPDATED_CONFIGURATION = "BBBBBBBBBB";

    private static final String DEFAULT_PROCESSING_TIME = "AAAAAAAAAA";
    private static final String UPDATED_PROCESSING_TIME = "BBBBBBBBBB";

    private static final Integer DEFAULT_SORT_ORDER = 1;
    private static final Integer UPDATED_SORT_ORDER = 2;

    private static final String DEFAULT_GLOBAL_FEES = "AAAAAAAAAA";
    private static final String UPDATED_GLOBAL_FEES = "BBBBBBBBBB";

    private static final Boolean DEFAULT_REQUIRES_SSL = false;
    private static final Boolean UPDATED_REQUIRES_SSL = true;

    private static final String DEFAULT_WEBHOOK_URL = "AAAAAAAAAA";
    private static final String UPDATED_WEBHOOK_URL = "BBBBBBBBBB";

    private static final String DEFAULT_SUPPORT_EMAIL = "AAAAAAAAAA";
    private static final String UPDATED_SUPPORT_EMAIL = "BBBBBBBBBB";

    private static final String DEFAULT_SUPPORT_PHONE = "AAAAAAAAAA";
    private static final String UPDATED_SUPPORT_PHONE = "BBBBBBBBBB";

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_MODIFIED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_MODIFIED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/payment-gateways";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/payment-gateways";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private PaymentGatewayRepository paymentGatewayRepository;

    @Autowired
    private PaymentGatewayMapper paymentGatewayMapper;

    @Autowired
    private PaymentGatewaySearchRepository paymentGatewaySearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restPaymentGatewayMockMvc;

    private PaymentGateway paymentGateway;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static PaymentGateway createEntity(EntityManager em) {
        PaymentGateway paymentGateway = new PaymentGateway()
            .name(DEFAULT_NAME)
            .code(DEFAULT_CODE)
            .description(DEFAULT_DESCRIPTION)
            .isActive(DEFAULT_IS_ACTIVE)
            .supportedCurrencies(DEFAULT_SUPPORTED_CURRENCIES)
            .supportedCountries(DEFAULT_SUPPORTED_COUNTRIES)
            .logoUrl(DEFAULT_LOGO_URL)
            .websiteUrl(DEFAULT_WEBSITE_URL)
            .apiVersion(DEFAULT_API_VERSION)
            .testMode(DEFAULT_TEST_MODE)
            .configuration(DEFAULT_CONFIGURATION)
            .processingTime(DEFAULT_PROCESSING_TIME)
            .sortOrder(DEFAULT_SORT_ORDER)
            .globalFees(DEFAULT_GLOBAL_FEES)
            .requiresSsl(DEFAULT_REQUIRES_SSL)
            .webhookUrl(DEFAULT_WEBHOOK_URL)
            .supportEmail(DEFAULT_SUPPORT_EMAIL)
            .supportPhone(DEFAULT_SUPPORT_PHONE)
            .createdDate(DEFAULT_CREATED_DATE)
            .modifiedDate(DEFAULT_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        paymentGateway.setCreatedBy(user);
        return paymentGateway;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static PaymentGateway createUpdatedEntity(EntityManager em) {
        PaymentGateway paymentGateway = new PaymentGateway()
            .name(UPDATED_NAME)
            .code(UPDATED_CODE)
            .description(UPDATED_DESCRIPTION)
            .isActive(UPDATED_IS_ACTIVE)
            .supportedCurrencies(UPDATED_SUPPORTED_CURRENCIES)
            .supportedCountries(UPDATED_SUPPORTED_COUNTRIES)
            .logoUrl(UPDATED_LOGO_URL)
            .websiteUrl(UPDATED_WEBSITE_URL)
            .apiVersion(UPDATED_API_VERSION)
            .testMode(UPDATED_TEST_MODE)
            .configuration(UPDATED_CONFIGURATION)
            .processingTime(UPDATED_PROCESSING_TIME)
            .sortOrder(UPDATED_SORT_ORDER)
            .globalFees(UPDATED_GLOBAL_FEES)
            .requiresSsl(UPDATED_REQUIRES_SSL)
            .webhookUrl(UPDATED_WEBHOOK_URL)
            .supportEmail(UPDATED_SUPPORT_EMAIL)
            .supportPhone(UPDATED_SUPPORT_PHONE)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        paymentGateway.setCreatedBy(user);
        return paymentGateway;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        paymentGatewaySearchRepository.deleteAll();
        assertThat(paymentGatewaySearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        paymentGateway = createEntity(em);
    }

    @Test
    @Transactional
    void createPaymentGateway() throws Exception {
        int databaseSizeBeforeCreate = paymentGatewayRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentGatewaySearchRepository.findAll());
        // Create the PaymentGateway
        PaymentGatewayDTO paymentGatewayDTO = paymentGatewayMapper.toDto(paymentGateway);
        restPaymentGatewayMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(paymentGatewayDTO))
            )
            .andExpect(status().isCreated());

        // Validate the PaymentGateway in the database
        List<PaymentGateway> paymentGatewayList = paymentGatewayRepository.findAll();
        assertThat(paymentGatewayList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentGatewaySearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        PaymentGateway testPaymentGateway = paymentGatewayList.get(paymentGatewayList.size() - 1);
        assertThat(testPaymentGateway.getName()).isEqualTo(DEFAULT_NAME);
        assertThat(testPaymentGateway.getCode()).isEqualTo(DEFAULT_CODE);
        assertThat(testPaymentGateway.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testPaymentGateway.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testPaymentGateway.getSupportedCurrencies()).isEqualTo(DEFAULT_SUPPORTED_CURRENCIES);
        assertThat(testPaymentGateway.getSupportedCountries()).isEqualTo(DEFAULT_SUPPORTED_COUNTRIES);
        assertThat(testPaymentGateway.getLogoUrl()).isEqualTo(DEFAULT_LOGO_URL);
        assertThat(testPaymentGateway.getWebsiteUrl()).isEqualTo(DEFAULT_WEBSITE_URL);
        assertThat(testPaymentGateway.getApiVersion()).isEqualTo(DEFAULT_API_VERSION);
        assertThat(testPaymentGateway.getTestMode()).isEqualTo(DEFAULT_TEST_MODE);
        assertThat(testPaymentGateway.getConfiguration()).isEqualTo(DEFAULT_CONFIGURATION);
        assertThat(testPaymentGateway.getProcessingTime()).isEqualTo(DEFAULT_PROCESSING_TIME);
        assertThat(testPaymentGateway.getSortOrder()).isEqualTo(DEFAULT_SORT_ORDER);
        assertThat(testPaymentGateway.getGlobalFees()).isEqualTo(DEFAULT_GLOBAL_FEES);
        assertThat(testPaymentGateway.getRequiresSsl()).isEqualTo(DEFAULT_REQUIRES_SSL);
        assertThat(testPaymentGateway.getWebhookUrl()).isEqualTo(DEFAULT_WEBHOOK_URL);
        assertThat(testPaymentGateway.getSupportEmail()).isEqualTo(DEFAULT_SUPPORT_EMAIL);
        assertThat(testPaymentGateway.getSupportPhone()).isEqualTo(DEFAULT_SUPPORT_PHONE);
        assertThat(testPaymentGateway.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testPaymentGateway.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void createPaymentGatewayWithExistingId() throws Exception {
        // Create the PaymentGateway with an existing ID
        paymentGateway.setId(1L);
        PaymentGatewayDTO paymentGatewayDTO = paymentGatewayMapper.toDto(paymentGateway);

        int databaseSizeBeforeCreate = paymentGatewayRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentGatewaySearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restPaymentGatewayMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(paymentGatewayDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PaymentGateway in the database
        List<PaymentGateway> paymentGatewayList = paymentGatewayRepository.findAll();
        assertThat(paymentGatewayList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentGatewaySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        int databaseSizeBeforeTest = paymentGatewayRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentGatewaySearchRepository.findAll());
        // set the field null
        paymentGateway.setName(null);

        // Create the PaymentGateway, which fails.
        PaymentGatewayDTO paymentGatewayDTO = paymentGatewayMapper.toDto(paymentGateway);

        restPaymentGatewayMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(paymentGatewayDTO))
            )
            .andExpect(status().isBadRequest());

        List<PaymentGateway> paymentGatewayList = paymentGatewayRepository.findAll();
        assertThat(paymentGatewayList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentGatewaySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCodeIsRequired() throws Exception {
        int databaseSizeBeforeTest = paymentGatewayRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentGatewaySearchRepository.findAll());
        // set the field null
        paymentGateway.setCode(null);

        // Create the PaymentGateway, which fails.
        PaymentGatewayDTO paymentGatewayDTO = paymentGatewayMapper.toDto(paymentGateway);

        restPaymentGatewayMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(paymentGatewayDTO))
            )
            .andExpect(status().isBadRequest());

        List<PaymentGateway> paymentGatewayList = paymentGatewayRepository.findAll();
        assertThat(paymentGatewayList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentGatewaySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = paymentGatewayRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentGatewaySearchRepository.findAll());
        // set the field null
        paymentGateway.setIsActive(null);

        // Create the PaymentGateway, which fails.
        PaymentGatewayDTO paymentGatewayDTO = paymentGatewayMapper.toDto(paymentGateway);

        restPaymentGatewayMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(paymentGatewayDTO))
            )
            .andExpect(status().isBadRequest());

        List<PaymentGateway> paymentGatewayList = paymentGatewayRepository.findAll();
        assertThat(paymentGatewayList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentGatewaySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = paymentGatewayRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentGatewaySearchRepository.findAll());
        // set the field null
        paymentGateway.setCreatedDate(null);

        // Create the PaymentGateway, which fails.
        PaymentGatewayDTO paymentGatewayDTO = paymentGatewayMapper.toDto(paymentGateway);

        restPaymentGatewayMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(paymentGatewayDTO))
            )
            .andExpect(status().isBadRequest());

        List<PaymentGateway> paymentGatewayList = paymentGatewayRepository.findAll();
        assertThat(paymentGatewayList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentGatewaySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllPaymentGateways() throws Exception {
        // Initialize the database
        paymentGatewayRepository.saveAndFlush(paymentGateway);

        // Get all the paymentGatewayList
        restPaymentGatewayMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(paymentGateway.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].supportedCurrencies").value(hasItem(DEFAULT_SUPPORTED_CURRENCIES)))
            .andExpect(jsonPath("$.[*].supportedCountries").value(hasItem(DEFAULT_SUPPORTED_COUNTRIES)))
            .andExpect(jsonPath("$.[*].logoUrl").value(hasItem(DEFAULT_LOGO_URL)))
            .andExpect(jsonPath("$.[*].websiteUrl").value(hasItem(DEFAULT_WEBSITE_URL)))
            .andExpect(jsonPath("$.[*].apiVersion").value(hasItem(DEFAULT_API_VERSION)))
            .andExpect(jsonPath("$.[*].testMode").value(hasItem(DEFAULT_TEST_MODE.booleanValue())))
            .andExpect(jsonPath("$.[*].configuration").value(hasItem(DEFAULT_CONFIGURATION)))
            .andExpect(jsonPath("$.[*].processingTime").value(hasItem(DEFAULT_PROCESSING_TIME)))
            .andExpect(jsonPath("$.[*].sortOrder").value(hasItem(DEFAULT_SORT_ORDER)))
            .andExpect(jsonPath("$.[*].globalFees").value(hasItem(DEFAULT_GLOBAL_FEES)))
            .andExpect(jsonPath("$.[*].requiresSsl").value(hasItem(DEFAULT_REQUIRES_SSL.booleanValue())))
            .andExpect(jsonPath("$.[*].webhookUrl").value(hasItem(DEFAULT_WEBHOOK_URL)))
            .andExpect(jsonPath("$.[*].supportEmail").value(hasItem(DEFAULT_SUPPORT_EMAIL)))
            .andExpect(jsonPath("$.[*].supportPhone").value(hasItem(DEFAULT_SUPPORT_PHONE)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }

    @Test
    @Transactional
    void getPaymentGateway() throws Exception {
        // Initialize the database
        paymentGatewayRepository.saveAndFlush(paymentGateway);

        // Get the paymentGateway
        restPaymentGatewayMockMvc
            .perform(get(ENTITY_API_URL_ID, paymentGateway.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(paymentGateway.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.code").value(DEFAULT_CODE))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.supportedCurrencies").value(DEFAULT_SUPPORTED_CURRENCIES))
            .andExpect(jsonPath("$.supportedCountries").value(DEFAULT_SUPPORTED_COUNTRIES))
            .andExpect(jsonPath("$.logoUrl").value(DEFAULT_LOGO_URL))
            .andExpect(jsonPath("$.websiteUrl").value(DEFAULT_WEBSITE_URL))
            .andExpect(jsonPath("$.apiVersion").value(DEFAULT_API_VERSION))
            .andExpect(jsonPath("$.testMode").value(DEFAULT_TEST_MODE.booleanValue()))
            .andExpect(jsonPath("$.configuration").value(DEFAULT_CONFIGURATION))
            .andExpect(jsonPath("$.processingTime").value(DEFAULT_PROCESSING_TIME))
            .andExpect(jsonPath("$.sortOrder").value(DEFAULT_SORT_ORDER))
            .andExpect(jsonPath("$.globalFees").value(DEFAULT_GLOBAL_FEES))
            .andExpect(jsonPath("$.requiresSsl").value(DEFAULT_REQUIRES_SSL.booleanValue()))
            .andExpect(jsonPath("$.webhookUrl").value(DEFAULT_WEBHOOK_URL))
            .andExpect(jsonPath("$.supportEmail").value(DEFAULT_SUPPORT_EMAIL))
            .andExpect(jsonPath("$.supportPhone").value(DEFAULT_SUPPORT_PHONE))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.modifiedDate").value(DEFAULT_MODIFIED_DATE.toString()));
    }

    @Test
    @Transactional
    void getNonExistingPaymentGateway() throws Exception {
        // Get the paymentGateway
        restPaymentGatewayMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingPaymentGateway() throws Exception {
        // Initialize the database
        paymentGatewayRepository.saveAndFlush(paymentGateway);

        int databaseSizeBeforeUpdate = paymentGatewayRepository.findAll().size();
        paymentGatewaySearchRepository.save(paymentGateway);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentGatewaySearchRepository.findAll());

        // Update the paymentGateway
        PaymentGateway updatedPaymentGateway = paymentGatewayRepository.findById(paymentGateway.getId()).get();
        // Disconnect from session so that the updates on updatedPaymentGateway are not directly saved in db
        em.detach(updatedPaymentGateway);
        updatedPaymentGateway
            .name(UPDATED_NAME)
            .code(UPDATED_CODE)
            .description(UPDATED_DESCRIPTION)
            .isActive(UPDATED_IS_ACTIVE)
            .supportedCurrencies(UPDATED_SUPPORTED_CURRENCIES)
            .supportedCountries(UPDATED_SUPPORTED_COUNTRIES)
            .logoUrl(UPDATED_LOGO_URL)
            .websiteUrl(UPDATED_WEBSITE_URL)
            .apiVersion(UPDATED_API_VERSION)
            .testMode(UPDATED_TEST_MODE)
            .configuration(UPDATED_CONFIGURATION)
            .processingTime(UPDATED_PROCESSING_TIME)
            .sortOrder(UPDATED_SORT_ORDER)
            .globalFees(UPDATED_GLOBAL_FEES)
            .requiresSsl(UPDATED_REQUIRES_SSL)
            .webhookUrl(UPDATED_WEBHOOK_URL)
            .supportEmail(UPDATED_SUPPORT_EMAIL)
            .supportPhone(UPDATED_SUPPORT_PHONE)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        PaymentGatewayDTO paymentGatewayDTO = paymentGatewayMapper.toDto(updatedPaymentGateway);

        restPaymentGatewayMockMvc
            .perform(
                put(ENTITY_API_URL_ID, paymentGatewayDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(paymentGatewayDTO))
            )
            .andExpect(status().isOk());

        // Validate the PaymentGateway in the database
        List<PaymentGateway> paymentGatewayList = paymentGatewayRepository.findAll();
        assertThat(paymentGatewayList).hasSize(databaseSizeBeforeUpdate);
        PaymentGateway testPaymentGateway = paymentGatewayList.get(paymentGatewayList.size() - 1);
        assertThat(testPaymentGateway.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testPaymentGateway.getCode()).isEqualTo(UPDATED_CODE);
        assertThat(testPaymentGateway.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testPaymentGateway.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testPaymentGateway.getSupportedCurrencies()).isEqualTo(UPDATED_SUPPORTED_CURRENCIES);
        assertThat(testPaymentGateway.getSupportedCountries()).isEqualTo(UPDATED_SUPPORTED_COUNTRIES);
        assertThat(testPaymentGateway.getLogoUrl()).isEqualTo(UPDATED_LOGO_URL);
        assertThat(testPaymentGateway.getWebsiteUrl()).isEqualTo(UPDATED_WEBSITE_URL);
        assertThat(testPaymentGateway.getApiVersion()).isEqualTo(UPDATED_API_VERSION);
        assertThat(testPaymentGateway.getTestMode()).isEqualTo(UPDATED_TEST_MODE);
        assertThat(testPaymentGateway.getConfiguration()).isEqualTo(UPDATED_CONFIGURATION);
        assertThat(testPaymentGateway.getProcessingTime()).isEqualTo(UPDATED_PROCESSING_TIME);
        assertThat(testPaymentGateway.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
        assertThat(testPaymentGateway.getGlobalFees()).isEqualTo(UPDATED_GLOBAL_FEES);
        assertThat(testPaymentGateway.getRequiresSsl()).isEqualTo(UPDATED_REQUIRES_SSL);
        assertThat(testPaymentGateway.getWebhookUrl()).isEqualTo(UPDATED_WEBHOOK_URL);
        assertThat(testPaymentGateway.getSupportEmail()).isEqualTo(UPDATED_SUPPORT_EMAIL);
        assertThat(testPaymentGateway.getSupportPhone()).isEqualTo(UPDATED_SUPPORT_PHONE);
        assertThat(testPaymentGateway.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testPaymentGateway.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentGatewaySearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<PaymentGateway> paymentGatewaySearchList = IterableUtils.toList(paymentGatewaySearchRepository.findAll());
                PaymentGateway testPaymentGatewaySearch = paymentGatewaySearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testPaymentGatewaySearch.getName()).isEqualTo(UPDATED_NAME);
                assertThat(testPaymentGatewaySearch.getCode()).isEqualTo(UPDATED_CODE);
                assertThat(testPaymentGatewaySearch.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
                assertThat(testPaymentGatewaySearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testPaymentGatewaySearch.getSupportedCurrencies()).isEqualTo(UPDATED_SUPPORTED_CURRENCIES);
                assertThat(testPaymentGatewaySearch.getSupportedCountries()).isEqualTo(UPDATED_SUPPORTED_COUNTRIES);
                assertThat(testPaymentGatewaySearch.getLogoUrl()).isEqualTo(UPDATED_LOGO_URL);
                assertThat(testPaymentGatewaySearch.getWebsiteUrl()).isEqualTo(UPDATED_WEBSITE_URL);
                assertThat(testPaymentGatewaySearch.getApiVersion()).isEqualTo(UPDATED_API_VERSION);
                assertThat(testPaymentGatewaySearch.getTestMode()).isEqualTo(UPDATED_TEST_MODE);
                assertThat(testPaymentGatewaySearch.getConfiguration()).isEqualTo(UPDATED_CONFIGURATION);
                assertThat(testPaymentGatewaySearch.getProcessingTime()).isEqualTo(UPDATED_PROCESSING_TIME);
                assertThat(testPaymentGatewaySearch.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
                assertThat(testPaymentGatewaySearch.getGlobalFees()).isEqualTo(UPDATED_GLOBAL_FEES);
                assertThat(testPaymentGatewaySearch.getRequiresSsl()).isEqualTo(UPDATED_REQUIRES_SSL);
                assertThat(testPaymentGatewaySearch.getWebhookUrl()).isEqualTo(UPDATED_WEBHOOK_URL);
                assertThat(testPaymentGatewaySearch.getSupportEmail()).isEqualTo(UPDATED_SUPPORT_EMAIL);
                assertThat(testPaymentGatewaySearch.getSupportPhone()).isEqualTo(UPDATED_SUPPORT_PHONE);
                assertThat(testPaymentGatewaySearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testPaymentGatewaySearch.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
            });
    }

    @Test
    @Transactional
    void putNonExistingPaymentGateway() throws Exception {
        int databaseSizeBeforeUpdate = paymentGatewayRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentGatewaySearchRepository.findAll());
        paymentGateway.setId(count.incrementAndGet());

        // Create the PaymentGateway
        PaymentGatewayDTO paymentGatewayDTO = paymentGatewayMapper.toDto(paymentGateway);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPaymentGatewayMockMvc
            .perform(
                put(ENTITY_API_URL_ID, paymentGatewayDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(paymentGatewayDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PaymentGateway in the database
        List<PaymentGateway> paymentGatewayList = paymentGatewayRepository.findAll();
        assertThat(paymentGatewayList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentGatewaySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchPaymentGateway() throws Exception {
        int databaseSizeBeforeUpdate = paymentGatewayRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentGatewaySearchRepository.findAll());
        paymentGateway.setId(count.incrementAndGet());

        // Create the PaymentGateway
        PaymentGatewayDTO paymentGatewayDTO = paymentGatewayMapper.toDto(paymentGateway);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPaymentGatewayMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(paymentGatewayDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PaymentGateway in the database
        List<PaymentGateway> paymentGatewayList = paymentGatewayRepository.findAll();
        assertThat(paymentGatewayList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentGatewaySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamPaymentGateway() throws Exception {
        int databaseSizeBeforeUpdate = paymentGatewayRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentGatewaySearchRepository.findAll());
        paymentGateway.setId(count.incrementAndGet());

        // Create the PaymentGateway
        PaymentGatewayDTO paymentGatewayDTO = paymentGatewayMapper.toDto(paymentGateway);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPaymentGatewayMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(paymentGatewayDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the PaymentGateway in the database
        List<PaymentGateway> paymentGatewayList = paymentGatewayRepository.findAll();
        assertThat(paymentGatewayList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentGatewaySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdatePaymentGatewayWithPatch() throws Exception {
        // Initialize the database
        paymentGatewayRepository.saveAndFlush(paymentGateway);

        int databaseSizeBeforeUpdate = paymentGatewayRepository.findAll().size();

        // Update the paymentGateway using partial update
        PaymentGateway partialUpdatedPaymentGateway = new PaymentGateway();
        partialUpdatedPaymentGateway.setId(paymentGateway.getId());

        partialUpdatedPaymentGateway
            .name(UPDATED_NAME)
            .description(UPDATED_DESCRIPTION)
            .isActive(UPDATED_IS_ACTIVE)
            .logoUrl(UPDATED_LOGO_URL)
            .websiteUrl(UPDATED_WEBSITE_URL)
            .apiVersion(UPDATED_API_VERSION)
            .configuration(UPDATED_CONFIGURATION)
            .processingTime(UPDATED_PROCESSING_TIME)
            .globalFees(UPDATED_GLOBAL_FEES)
            .requiresSsl(UPDATED_REQUIRES_SSL)
            .supportPhone(UPDATED_SUPPORT_PHONE)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restPaymentGatewayMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPaymentGateway.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedPaymentGateway))
            )
            .andExpect(status().isOk());

        // Validate the PaymentGateway in the database
        List<PaymentGateway> paymentGatewayList = paymentGatewayRepository.findAll();
        assertThat(paymentGatewayList).hasSize(databaseSizeBeforeUpdate);
        PaymentGateway testPaymentGateway = paymentGatewayList.get(paymentGatewayList.size() - 1);
        assertThat(testPaymentGateway.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testPaymentGateway.getCode()).isEqualTo(DEFAULT_CODE);
        assertThat(testPaymentGateway.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testPaymentGateway.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testPaymentGateway.getSupportedCurrencies()).isEqualTo(DEFAULT_SUPPORTED_CURRENCIES);
        assertThat(testPaymentGateway.getSupportedCountries()).isEqualTo(DEFAULT_SUPPORTED_COUNTRIES);
        assertThat(testPaymentGateway.getLogoUrl()).isEqualTo(UPDATED_LOGO_URL);
        assertThat(testPaymentGateway.getWebsiteUrl()).isEqualTo(UPDATED_WEBSITE_URL);
        assertThat(testPaymentGateway.getApiVersion()).isEqualTo(UPDATED_API_VERSION);
        assertThat(testPaymentGateway.getTestMode()).isEqualTo(DEFAULT_TEST_MODE);
        assertThat(testPaymentGateway.getConfiguration()).isEqualTo(UPDATED_CONFIGURATION);
        assertThat(testPaymentGateway.getProcessingTime()).isEqualTo(UPDATED_PROCESSING_TIME);
        assertThat(testPaymentGateway.getSortOrder()).isEqualTo(DEFAULT_SORT_ORDER);
        assertThat(testPaymentGateway.getGlobalFees()).isEqualTo(UPDATED_GLOBAL_FEES);
        assertThat(testPaymentGateway.getRequiresSsl()).isEqualTo(UPDATED_REQUIRES_SSL);
        assertThat(testPaymentGateway.getWebhookUrl()).isEqualTo(DEFAULT_WEBHOOK_URL);
        assertThat(testPaymentGateway.getSupportEmail()).isEqualTo(DEFAULT_SUPPORT_EMAIL);
        assertThat(testPaymentGateway.getSupportPhone()).isEqualTo(UPDATED_SUPPORT_PHONE);
        assertThat(testPaymentGateway.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testPaymentGateway.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void fullUpdatePaymentGatewayWithPatch() throws Exception {
        // Initialize the database
        paymentGatewayRepository.saveAndFlush(paymentGateway);

        int databaseSizeBeforeUpdate = paymentGatewayRepository.findAll().size();

        // Update the paymentGateway using partial update
        PaymentGateway partialUpdatedPaymentGateway = new PaymentGateway();
        partialUpdatedPaymentGateway.setId(paymentGateway.getId());

        partialUpdatedPaymentGateway
            .name(UPDATED_NAME)
            .code(UPDATED_CODE)
            .description(UPDATED_DESCRIPTION)
            .isActive(UPDATED_IS_ACTIVE)
            .supportedCurrencies(UPDATED_SUPPORTED_CURRENCIES)
            .supportedCountries(UPDATED_SUPPORTED_COUNTRIES)
            .logoUrl(UPDATED_LOGO_URL)
            .websiteUrl(UPDATED_WEBSITE_URL)
            .apiVersion(UPDATED_API_VERSION)
            .testMode(UPDATED_TEST_MODE)
            .configuration(UPDATED_CONFIGURATION)
            .processingTime(UPDATED_PROCESSING_TIME)
            .sortOrder(UPDATED_SORT_ORDER)
            .globalFees(UPDATED_GLOBAL_FEES)
            .requiresSsl(UPDATED_REQUIRES_SSL)
            .webhookUrl(UPDATED_WEBHOOK_URL)
            .supportEmail(UPDATED_SUPPORT_EMAIL)
            .supportPhone(UPDATED_SUPPORT_PHONE)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restPaymentGatewayMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPaymentGateway.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedPaymentGateway))
            )
            .andExpect(status().isOk());

        // Validate the PaymentGateway in the database
        List<PaymentGateway> paymentGatewayList = paymentGatewayRepository.findAll();
        assertThat(paymentGatewayList).hasSize(databaseSizeBeforeUpdate);
        PaymentGateway testPaymentGateway = paymentGatewayList.get(paymentGatewayList.size() - 1);
        assertThat(testPaymentGateway.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testPaymentGateway.getCode()).isEqualTo(UPDATED_CODE);
        assertThat(testPaymentGateway.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testPaymentGateway.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testPaymentGateway.getSupportedCurrencies()).isEqualTo(UPDATED_SUPPORTED_CURRENCIES);
        assertThat(testPaymentGateway.getSupportedCountries()).isEqualTo(UPDATED_SUPPORTED_COUNTRIES);
        assertThat(testPaymentGateway.getLogoUrl()).isEqualTo(UPDATED_LOGO_URL);
        assertThat(testPaymentGateway.getWebsiteUrl()).isEqualTo(UPDATED_WEBSITE_URL);
        assertThat(testPaymentGateway.getApiVersion()).isEqualTo(UPDATED_API_VERSION);
        assertThat(testPaymentGateway.getTestMode()).isEqualTo(UPDATED_TEST_MODE);
        assertThat(testPaymentGateway.getConfiguration()).isEqualTo(UPDATED_CONFIGURATION);
        assertThat(testPaymentGateway.getProcessingTime()).isEqualTo(UPDATED_PROCESSING_TIME);
        assertThat(testPaymentGateway.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
        assertThat(testPaymentGateway.getGlobalFees()).isEqualTo(UPDATED_GLOBAL_FEES);
        assertThat(testPaymentGateway.getRequiresSsl()).isEqualTo(UPDATED_REQUIRES_SSL);
        assertThat(testPaymentGateway.getWebhookUrl()).isEqualTo(UPDATED_WEBHOOK_URL);
        assertThat(testPaymentGateway.getSupportEmail()).isEqualTo(UPDATED_SUPPORT_EMAIL);
        assertThat(testPaymentGateway.getSupportPhone()).isEqualTo(UPDATED_SUPPORT_PHONE);
        assertThat(testPaymentGateway.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testPaymentGateway.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void patchNonExistingPaymentGateway() throws Exception {
        int databaseSizeBeforeUpdate = paymentGatewayRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentGatewaySearchRepository.findAll());
        paymentGateway.setId(count.incrementAndGet());

        // Create the PaymentGateway
        PaymentGatewayDTO paymentGatewayDTO = paymentGatewayMapper.toDto(paymentGateway);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPaymentGatewayMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, paymentGatewayDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(paymentGatewayDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PaymentGateway in the database
        List<PaymentGateway> paymentGatewayList = paymentGatewayRepository.findAll();
        assertThat(paymentGatewayList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentGatewaySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchPaymentGateway() throws Exception {
        int databaseSizeBeforeUpdate = paymentGatewayRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentGatewaySearchRepository.findAll());
        paymentGateway.setId(count.incrementAndGet());

        // Create the PaymentGateway
        PaymentGatewayDTO paymentGatewayDTO = paymentGatewayMapper.toDto(paymentGateway);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPaymentGatewayMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(paymentGatewayDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PaymentGateway in the database
        List<PaymentGateway> paymentGatewayList = paymentGatewayRepository.findAll();
        assertThat(paymentGatewayList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentGatewaySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamPaymentGateway() throws Exception {
        int databaseSizeBeforeUpdate = paymentGatewayRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentGatewaySearchRepository.findAll());
        paymentGateway.setId(count.incrementAndGet());

        // Create the PaymentGateway
        PaymentGatewayDTO paymentGatewayDTO = paymentGatewayMapper.toDto(paymentGateway);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPaymentGatewayMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(paymentGatewayDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the PaymentGateway in the database
        List<PaymentGateway> paymentGatewayList = paymentGatewayRepository.findAll();
        assertThat(paymentGatewayList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentGatewaySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deletePaymentGateway() throws Exception {
        // Initialize the database
        paymentGatewayRepository.saveAndFlush(paymentGateway);
        paymentGatewayRepository.save(paymentGateway);
        paymentGatewaySearchRepository.save(paymentGateway);

        int databaseSizeBeforeDelete = paymentGatewayRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentGatewaySearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the paymentGateway
        restPaymentGatewayMockMvc
            .perform(delete(ENTITY_API_URL_ID, paymentGateway.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<PaymentGateway> paymentGatewayList = paymentGatewayRepository.findAll();
        assertThat(paymentGatewayList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentGatewaySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchPaymentGateway() throws Exception {
        // Initialize the database
        paymentGateway = paymentGatewayRepository.saveAndFlush(paymentGateway);
        paymentGatewaySearchRepository.save(paymentGateway);

        // Search the paymentGateway
        restPaymentGatewayMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + paymentGateway.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(paymentGateway.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].supportedCurrencies").value(hasItem(DEFAULT_SUPPORTED_CURRENCIES)))
            .andExpect(jsonPath("$.[*].supportedCountries").value(hasItem(DEFAULT_SUPPORTED_COUNTRIES)))
            .andExpect(jsonPath("$.[*].logoUrl").value(hasItem(DEFAULT_LOGO_URL)))
            .andExpect(jsonPath("$.[*].websiteUrl").value(hasItem(DEFAULT_WEBSITE_URL)))
            .andExpect(jsonPath("$.[*].apiVersion").value(hasItem(DEFAULT_API_VERSION)))
            .andExpect(jsonPath("$.[*].testMode").value(hasItem(DEFAULT_TEST_MODE.booleanValue())))
            .andExpect(jsonPath("$.[*].configuration").value(hasItem(DEFAULT_CONFIGURATION)))
            .andExpect(jsonPath("$.[*].processingTime").value(hasItem(DEFAULT_PROCESSING_TIME)))
            .andExpect(jsonPath("$.[*].sortOrder").value(hasItem(DEFAULT_SORT_ORDER)))
            .andExpect(jsonPath("$.[*].globalFees").value(hasItem(DEFAULT_GLOBAL_FEES)))
            .andExpect(jsonPath("$.[*].requiresSsl").value(hasItem(DEFAULT_REQUIRES_SSL.booleanValue())))
            .andExpect(jsonPath("$.[*].webhookUrl").value(hasItem(DEFAULT_WEBHOOK_URL)))
            .andExpect(jsonPath("$.[*].supportEmail").value(hasItem(DEFAULT_SUPPORT_EMAIL)))
            .andExpect(jsonPath("$.[*].supportPhone").value(hasItem(DEFAULT_SUPPORT_PHONE)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }
}
