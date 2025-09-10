package com.ecom.web.rest;

import static com.ecom.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.PaymentMethodType;
import com.ecom.domain.User;
import com.ecom.repository.PaymentMethodTypeRepository;
import com.ecom.repository.search.PaymentMethodTypeSearchRepository;
import com.ecom.service.dto.PaymentMethodTypeDTO;
import com.ecom.service.mapper.PaymentMethodTypeMapper;
import java.math.BigDecimal;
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
 * Integration tests for the {@link PaymentMethodTypeResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class PaymentMethodTypeResourceIT {

    private static final String DEFAULT_CODE = "AAAAAAAAAA";
    private static final String UPDATED_CODE = "BBBBBBBBBB";

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_DISPLAY_NAME = "AAAAAAAAAA";
    private static final String UPDATED_DISPLAY_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_DIGITAL = false;
    private static final Boolean UPDATED_IS_DIGITAL = true;

    private static final Boolean DEFAULT_REQUIRES_KYC = false;
    private static final Boolean UPDATED_REQUIRES_KYC = true;

    private static final Boolean DEFAULT_IS_INSTANT = false;
    private static final Boolean UPDATED_IS_INSTANT = true;

    private static final String DEFAULT_LOGO_URL = "AAAAAAAAAA";
    private static final String UPDATED_LOGO_URL = "BBBBBBBBBB";

    private static final String DEFAULT_ICON_URL = "AAAAAAAAAA";
    private static final String UPDATED_ICON_URL = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final String DEFAULT_SUPPORTED_CURRENCIES = "AAAAAAAAAA";
    private static final String UPDATED_SUPPORTED_CURRENCIES = "BBBBBBBBBB";

    private static final BigDecimal DEFAULT_MINIMUM_AMOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_MINIMUM_AMOUNT = new BigDecimal(1);

    private static final BigDecimal DEFAULT_MAXIMUM_AMOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_MAXIMUM_AMOUNT = new BigDecimal(1);

    private static final String DEFAULT_PROCESSING_TIME = "AAAAAAAAAA";
    private static final String UPDATED_PROCESSING_TIME = "BBBBBBBBBB";

    private static final String DEFAULT_FEES = "AAAAAAAAAA";
    private static final String UPDATED_FEES = "BBBBBBBBBB";

    private static final Integer DEFAULT_POPULARITY = 0;
    private static final Integer UPDATED_POPULARITY = 1;

    private static final Integer DEFAULT_AGE_RESTRICTION = 1;
    private static final Integer UPDATED_AGE_RESTRICTION = 2;

    private static final Integer DEFAULT_SORT_ORDER = 1;
    private static final Integer UPDATED_SORT_ORDER = 2;

    private static final Instant DEFAULT_CREATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_UPDATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_UPDATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/payment-method-types";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/payment-method-types";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private PaymentMethodTypeRepository paymentMethodTypeRepository;

    @Autowired
    private PaymentMethodTypeMapper paymentMethodTypeMapper;

    @Autowired
    private PaymentMethodTypeSearchRepository paymentMethodTypeSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restPaymentMethodTypeMockMvc;

    private PaymentMethodType paymentMethodType;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static PaymentMethodType createEntity(EntityManager em) {
        PaymentMethodType paymentMethodType = new PaymentMethodType()
            .code(DEFAULT_CODE)
            .name(DEFAULT_NAME)
            .displayName(DEFAULT_DISPLAY_NAME)
            .description(DEFAULT_DESCRIPTION)
            .isDigital(DEFAULT_IS_DIGITAL)
            .requiresKyc(DEFAULT_REQUIRES_KYC)
            .isInstant(DEFAULT_IS_INSTANT)
            .logoUrl(DEFAULT_LOGO_URL)
            .iconUrl(DEFAULT_ICON_URL)
            .isActive(DEFAULT_IS_ACTIVE)
            .supportedCurrencies(DEFAULT_SUPPORTED_CURRENCIES)
            .minimumAmount(DEFAULT_MINIMUM_AMOUNT)
            .maximumAmount(DEFAULT_MAXIMUM_AMOUNT)
            .processingTime(DEFAULT_PROCESSING_TIME)
            .fees(DEFAULT_FEES)
            .popularity(DEFAULT_POPULARITY)
            .ageRestriction(DEFAULT_AGE_RESTRICTION)
            .sortOrder(DEFAULT_SORT_ORDER)
            .createdAt(DEFAULT_CREATED_AT)
            .updatedAt(DEFAULT_UPDATED_AT);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        paymentMethodType.setCreatedBy(user);
        return paymentMethodType;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static PaymentMethodType createUpdatedEntity(EntityManager em) {
        PaymentMethodType paymentMethodType = new PaymentMethodType()
            .code(UPDATED_CODE)
            .name(UPDATED_NAME)
            .displayName(UPDATED_DISPLAY_NAME)
            .description(UPDATED_DESCRIPTION)
            .isDigital(UPDATED_IS_DIGITAL)
            .requiresKyc(UPDATED_REQUIRES_KYC)
            .isInstant(UPDATED_IS_INSTANT)
            .logoUrl(UPDATED_LOGO_URL)
            .iconUrl(UPDATED_ICON_URL)
            .isActive(UPDATED_IS_ACTIVE)
            .supportedCurrencies(UPDATED_SUPPORTED_CURRENCIES)
            .minimumAmount(UPDATED_MINIMUM_AMOUNT)
            .maximumAmount(UPDATED_MAXIMUM_AMOUNT)
            .processingTime(UPDATED_PROCESSING_TIME)
            .fees(UPDATED_FEES)
            .popularity(UPDATED_POPULARITY)
            .ageRestriction(UPDATED_AGE_RESTRICTION)
            .sortOrder(UPDATED_SORT_ORDER)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        paymentMethodType.setCreatedBy(user);
        return paymentMethodType;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        paymentMethodTypeSearchRepository.deleteAll();
        assertThat(paymentMethodTypeSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        paymentMethodType = createEntity(em);
    }

    @Test
    @Transactional
    void createPaymentMethodType() throws Exception {
        int databaseSizeBeforeCreate = paymentMethodTypeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());
        // Create the PaymentMethodType
        PaymentMethodTypeDTO paymentMethodTypeDTO = paymentMethodTypeMapper.toDto(paymentMethodType);
        restPaymentMethodTypeMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(paymentMethodTypeDTO))
            )
            .andExpect(status().isCreated());

        // Validate the PaymentMethodType in the database
        List<PaymentMethodType> paymentMethodTypeList = paymentMethodTypeRepository.findAll();
        assertThat(paymentMethodTypeList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        PaymentMethodType testPaymentMethodType = paymentMethodTypeList.get(paymentMethodTypeList.size() - 1);
        assertThat(testPaymentMethodType.getCode()).isEqualTo(DEFAULT_CODE);
        assertThat(testPaymentMethodType.getName()).isEqualTo(DEFAULT_NAME);
        assertThat(testPaymentMethodType.getDisplayName()).isEqualTo(DEFAULT_DISPLAY_NAME);
        assertThat(testPaymentMethodType.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testPaymentMethodType.getIsDigital()).isEqualTo(DEFAULT_IS_DIGITAL);
        assertThat(testPaymentMethodType.getRequiresKyc()).isEqualTo(DEFAULT_REQUIRES_KYC);
        assertThat(testPaymentMethodType.getIsInstant()).isEqualTo(DEFAULT_IS_INSTANT);
        assertThat(testPaymentMethodType.getLogoUrl()).isEqualTo(DEFAULT_LOGO_URL);
        assertThat(testPaymentMethodType.getIconUrl()).isEqualTo(DEFAULT_ICON_URL);
        assertThat(testPaymentMethodType.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testPaymentMethodType.getSupportedCurrencies()).isEqualTo(DEFAULT_SUPPORTED_CURRENCIES);
        assertThat(testPaymentMethodType.getMinimumAmount()).isEqualByComparingTo(DEFAULT_MINIMUM_AMOUNT);
        assertThat(testPaymentMethodType.getMaximumAmount()).isEqualByComparingTo(DEFAULT_MAXIMUM_AMOUNT);
        assertThat(testPaymentMethodType.getProcessingTime()).isEqualTo(DEFAULT_PROCESSING_TIME);
        assertThat(testPaymentMethodType.getFees()).isEqualTo(DEFAULT_FEES);
        assertThat(testPaymentMethodType.getPopularity()).isEqualTo(DEFAULT_POPULARITY);
        assertThat(testPaymentMethodType.getAgeRestriction()).isEqualTo(DEFAULT_AGE_RESTRICTION);
        assertThat(testPaymentMethodType.getSortOrder()).isEqualTo(DEFAULT_SORT_ORDER);
        assertThat(testPaymentMethodType.getCreatedAt()).isEqualTo(DEFAULT_CREATED_AT);
        assertThat(testPaymentMethodType.getUpdatedAt()).isEqualTo(DEFAULT_UPDATED_AT);
    }

    @Test
    @Transactional
    void createPaymentMethodTypeWithExistingId() throws Exception {
        // Create the PaymentMethodType with an existing ID
        paymentMethodType.setId(1L);
        PaymentMethodTypeDTO paymentMethodTypeDTO = paymentMethodTypeMapper.toDto(paymentMethodType);

        int databaseSizeBeforeCreate = paymentMethodTypeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restPaymentMethodTypeMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(paymentMethodTypeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PaymentMethodType in the database
        List<PaymentMethodType> paymentMethodTypeList = paymentMethodTypeRepository.findAll();
        assertThat(paymentMethodTypeList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCodeIsRequired() throws Exception {
        int databaseSizeBeforeTest = paymentMethodTypeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());
        // set the field null
        paymentMethodType.setCode(null);

        // Create the PaymentMethodType, which fails.
        PaymentMethodTypeDTO paymentMethodTypeDTO = paymentMethodTypeMapper.toDto(paymentMethodType);

        restPaymentMethodTypeMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(paymentMethodTypeDTO))
            )
            .andExpect(status().isBadRequest());

        List<PaymentMethodType> paymentMethodTypeList = paymentMethodTypeRepository.findAll();
        assertThat(paymentMethodTypeList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        int databaseSizeBeforeTest = paymentMethodTypeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());
        // set the field null
        paymentMethodType.setName(null);

        // Create the PaymentMethodType, which fails.
        PaymentMethodTypeDTO paymentMethodTypeDTO = paymentMethodTypeMapper.toDto(paymentMethodType);

        restPaymentMethodTypeMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(paymentMethodTypeDTO))
            )
            .andExpect(status().isBadRequest());

        List<PaymentMethodType> paymentMethodTypeList = paymentMethodTypeRepository.findAll();
        assertThat(paymentMethodTypeList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDisplayNameIsRequired() throws Exception {
        int databaseSizeBeforeTest = paymentMethodTypeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());
        // set the field null
        paymentMethodType.setDisplayName(null);

        // Create the PaymentMethodType, which fails.
        PaymentMethodTypeDTO paymentMethodTypeDTO = paymentMethodTypeMapper.toDto(paymentMethodType);

        restPaymentMethodTypeMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(paymentMethodTypeDTO))
            )
            .andExpect(status().isBadRequest());

        List<PaymentMethodType> paymentMethodTypeList = paymentMethodTypeRepository.findAll();
        assertThat(paymentMethodTypeList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsDigitalIsRequired() throws Exception {
        int databaseSizeBeforeTest = paymentMethodTypeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());
        // set the field null
        paymentMethodType.setIsDigital(null);

        // Create the PaymentMethodType, which fails.
        PaymentMethodTypeDTO paymentMethodTypeDTO = paymentMethodTypeMapper.toDto(paymentMethodType);

        restPaymentMethodTypeMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(paymentMethodTypeDTO))
            )
            .andExpect(status().isBadRequest());

        List<PaymentMethodType> paymentMethodTypeList = paymentMethodTypeRepository.findAll();
        assertThat(paymentMethodTypeList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = paymentMethodTypeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());
        // set the field null
        paymentMethodType.setIsActive(null);

        // Create the PaymentMethodType, which fails.
        PaymentMethodTypeDTO paymentMethodTypeDTO = paymentMethodTypeMapper.toDto(paymentMethodType);

        restPaymentMethodTypeMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(paymentMethodTypeDTO))
            )
            .andExpect(status().isBadRequest());

        List<PaymentMethodType> paymentMethodTypeList = paymentMethodTypeRepository.findAll();
        assertThat(paymentMethodTypeList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllPaymentMethodTypes() throws Exception {
        // Initialize the database
        paymentMethodTypeRepository.saveAndFlush(paymentMethodType);

        // Get all the paymentMethodTypeList
        restPaymentMethodTypeMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(paymentMethodType.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].displayName").value(hasItem(DEFAULT_DISPLAY_NAME)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].isDigital").value(hasItem(DEFAULT_IS_DIGITAL.booleanValue())))
            .andExpect(jsonPath("$.[*].requiresKyc").value(hasItem(DEFAULT_REQUIRES_KYC.booleanValue())))
            .andExpect(jsonPath("$.[*].isInstant").value(hasItem(DEFAULT_IS_INSTANT.booleanValue())))
            .andExpect(jsonPath("$.[*].logoUrl").value(hasItem(DEFAULT_LOGO_URL)))
            .andExpect(jsonPath("$.[*].iconUrl").value(hasItem(DEFAULT_ICON_URL)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].supportedCurrencies").value(hasItem(DEFAULT_SUPPORTED_CURRENCIES)))
            .andExpect(jsonPath("$.[*].minimumAmount").value(hasItem(sameNumber(DEFAULT_MINIMUM_AMOUNT))))
            .andExpect(jsonPath("$.[*].maximumAmount").value(hasItem(sameNumber(DEFAULT_MAXIMUM_AMOUNT))))
            .andExpect(jsonPath("$.[*].processingTime").value(hasItem(DEFAULT_PROCESSING_TIME)))
            .andExpect(jsonPath("$.[*].fees").value(hasItem(DEFAULT_FEES)))
            .andExpect(jsonPath("$.[*].popularity").value(hasItem(DEFAULT_POPULARITY)))
            .andExpect(jsonPath("$.[*].ageRestriction").value(hasItem(DEFAULT_AGE_RESTRICTION)))
            .andExpect(jsonPath("$.[*].sortOrder").value(hasItem(DEFAULT_SORT_ORDER)))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())))
            .andExpect(jsonPath("$.[*].updatedAt").value(hasItem(DEFAULT_UPDATED_AT.toString())));
    }

    @Test
    @Transactional
    void getPaymentMethodType() throws Exception {
        // Initialize the database
        paymentMethodTypeRepository.saveAndFlush(paymentMethodType);

        // Get the paymentMethodType
        restPaymentMethodTypeMockMvc
            .perform(get(ENTITY_API_URL_ID, paymentMethodType.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(paymentMethodType.getId().intValue()))
            .andExpect(jsonPath("$.code").value(DEFAULT_CODE))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.displayName").value(DEFAULT_DISPLAY_NAME))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.isDigital").value(DEFAULT_IS_DIGITAL.booleanValue()))
            .andExpect(jsonPath("$.requiresKyc").value(DEFAULT_REQUIRES_KYC.booleanValue()))
            .andExpect(jsonPath("$.isInstant").value(DEFAULT_IS_INSTANT.booleanValue()))
            .andExpect(jsonPath("$.logoUrl").value(DEFAULT_LOGO_URL))
            .andExpect(jsonPath("$.iconUrl").value(DEFAULT_ICON_URL))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.supportedCurrencies").value(DEFAULT_SUPPORTED_CURRENCIES))
            .andExpect(jsonPath("$.minimumAmount").value(sameNumber(DEFAULT_MINIMUM_AMOUNT)))
            .andExpect(jsonPath("$.maximumAmount").value(sameNumber(DEFAULT_MAXIMUM_AMOUNT)))
            .andExpect(jsonPath("$.processingTime").value(DEFAULT_PROCESSING_TIME))
            .andExpect(jsonPath("$.fees").value(DEFAULT_FEES))
            .andExpect(jsonPath("$.popularity").value(DEFAULT_POPULARITY))
            .andExpect(jsonPath("$.ageRestriction").value(DEFAULT_AGE_RESTRICTION))
            .andExpect(jsonPath("$.sortOrder").value(DEFAULT_SORT_ORDER))
            .andExpect(jsonPath("$.createdAt").value(DEFAULT_CREATED_AT.toString()))
            .andExpect(jsonPath("$.updatedAt").value(DEFAULT_UPDATED_AT.toString()));
    }

    @Test
    @Transactional
    void getNonExistingPaymentMethodType() throws Exception {
        // Get the paymentMethodType
        restPaymentMethodTypeMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingPaymentMethodType() throws Exception {
        // Initialize the database
        paymentMethodTypeRepository.saveAndFlush(paymentMethodType);

        int databaseSizeBeforeUpdate = paymentMethodTypeRepository.findAll().size();
        paymentMethodTypeSearchRepository.save(paymentMethodType);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());

        // Update the paymentMethodType
        PaymentMethodType updatedPaymentMethodType = paymentMethodTypeRepository.findById(paymentMethodType.getId()).get();
        // Disconnect from session so that the updates on updatedPaymentMethodType are not directly saved in db
        em.detach(updatedPaymentMethodType);
        updatedPaymentMethodType
            .code(UPDATED_CODE)
            .name(UPDATED_NAME)
            .displayName(UPDATED_DISPLAY_NAME)
            .description(UPDATED_DESCRIPTION)
            .isDigital(UPDATED_IS_DIGITAL)
            .requiresKyc(UPDATED_REQUIRES_KYC)
            .isInstant(UPDATED_IS_INSTANT)
            .logoUrl(UPDATED_LOGO_URL)
            .iconUrl(UPDATED_ICON_URL)
            .isActive(UPDATED_IS_ACTIVE)
            .supportedCurrencies(UPDATED_SUPPORTED_CURRENCIES)
            .minimumAmount(UPDATED_MINIMUM_AMOUNT)
            .maximumAmount(UPDATED_MAXIMUM_AMOUNT)
            .processingTime(UPDATED_PROCESSING_TIME)
            .fees(UPDATED_FEES)
            .popularity(UPDATED_POPULARITY)
            .ageRestriction(UPDATED_AGE_RESTRICTION)
            .sortOrder(UPDATED_SORT_ORDER)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT);
        PaymentMethodTypeDTO paymentMethodTypeDTO = paymentMethodTypeMapper.toDto(updatedPaymentMethodType);

        restPaymentMethodTypeMockMvc
            .perform(
                put(ENTITY_API_URL_ID, paymentMethodTypeDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(paymentMethodTypeDTO))
            )
            .andExpect(status().isOk());

        // Validate the PaymentMethodType in the database
        List<PaymentMethodType> paymentMethodTypeList = paymentMethodTypeRepository.findAll();
        assertThat(paymentMethodTypeList).hasSize(databaseSizeBeforeUpdate);
        PaymentMethodType testPaymentMethodType = paymentMethodTypeList.get(paymentMethodTypeList.size() - 1);
        assertThat(testPaymentMethodType.getCode()).isEqualTo(UPDATED_CODE);
        assertThat(testPaymentMethodType.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testPaymentMethodType.getDisplayName()).isEqualTo(UPDATED_DISPLAY_NAME);
        assertThat(testPaymentMethodType.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testPaymentMethodType.getIsDigital()).isEqualTo(UPDATED_IS_DIGITAL);
        assertThat(testPaymentMethodType.getRequiresKyc()).isEqualTo(UPDATED_REQUIRES_KYC);
        assertThat(testPaymentMethodType.getIsInstant()).isEqualTo(UPDATED_IS_INSTANT);
        assertThat(testPaymentMethodType.getLogoUrl()).isEqualTo(UPDATED_LOGO_URL);
        assertThat(testPaymentMethodType.getIconUrl()).isEqualTo(UPDATED_ICON_URL);
        assertThat(testPaymentMethodType.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testPaymentMethodType.getSupportedCurrencies()).isEqualTo(UPDATED_SUPPORTED_CURRENCIES);
        assertThat(testPaymentMethodType.getMinimumAmount()).isEqualByComparingTo(UPDATED_MINIMUM_AMOUNT);
        assertThat(testPaymentMethodType.getMaximumAmount()).isEqualByComparingTo(UPDATED_MAXIMUM_AMOUNT);
        assertThat(testPaymentMethodType.getProcessingTime()).isEqualTo(UPDATED_PROCESSING_TIME);
        assertThat(testPaymentMethodType.getFees()).isEqualTo(UPDATED_FEES);
        assertThat(testPaymentMethodType.getPopularity()).isEqualTo(UPDATED_POPULARITY);
        assertThat(testPaymentMethodType.getAgeRestriction()).isEqualTo(UPDATED_AGE_RESTRICTION);
        assertThat(testPaymentMethodType.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
        assertThat(testPaymentMethodType.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
        assertThat(testPaymentMethodType.getUpdatedAt()).isEqualTo(UPDATED_UPDATED_AT);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<PaymentMethodType> paymentMethodTypeSearchList = IterableUtils.toList(paymentMethodTypeSearchRepository.findAll());
                PaymentMethodType testPaymentMethodTypeSearch = paymentMethodTypeSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testPaymentMethodTypeSearch.getCode()).isEqualTo(UPDATED_CODE);
                assertThat(testPaymentMethodTypeSearch.getName()).isEqualTo(UPDATED_NAME);
                assertThat(testPaymentMethodTypeSearch.getDisplayName()).isEqualTo(UPDATED_DISPLAY_NAME);
                assertThat(testPaymentMethodTypeSearch.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
                assertThat(testPaymentMethodTypeSearch.getIsDigital()).isEqualTo(UPDATED_IS_DIGITAL);
                assertThat(testPaymentMethodTypeSearch.getRequiresKyc()).isEqualTo(UPDATED_REQUIRES_KYC);
                assertThat(testPaymentMethodTypeSearch.getIsInstant()).isEqualTo(UPDATED_IS_INSTANT);
                assertThat(testPaymentMethodTypeSearch.getLogoUrl()).isEqualTo(UPDATED_LOGO_URL);
                assertThat(testPaymentMethodTypeSearch.getIconUrl()).isEqualTo(UPDATED_ICON_URL);
                assertThat(testPaymentMethodTypeSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testPaymentMethodTypeSearch.getSupportedCurrencies()).isEqualTo(UPDATED_SUPPORTED_CURRENCIES);
                assertThat(testPaymentMethodTypeSearch.getMinimumAmount()).isEqualByComparingTo(UPDATED_MINIMUM_AMOUNT);
                assertThat(testPaymentMethodTypeSearch.getMaximumAmount()).isEqualByComparingTo(UPDATED_MAXIMUM_AMOUNT);
                assertThat(testPaymentMethodTypeSearch.getProcessingTime()).isEqualTo(UPDATED_PROCESSING_TIME);
                assertThat(testPaymentMethodTypeSearch.getFees()).isEqualTo(UPDATED_FEES);
                assertThat(testPaymentMethodTypeSearch.getPopularity()).isEqualTo(UPDATED_POPULARITY);
                assertThat(testPaymentMethodTypeSearch.getAgeRestriction()).isEqualTo(UPDATED_AGE_RESTRICTION);
                assertThat(testPaymentMethodTypeSearch.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
                assertThat(testPaymentMethodTypeSearch.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
                assertThat(testPaymentMethodTypeSearch.getUpdatedAt()).isEqualTo(UPDATED_UPDATED_AT);
            });
    }

    @Test
    @Transactional
    void putNonExistingPaymentMethodType() throws Exception {
        int databaseSizeBeforeUpdate = paymentMethodTypeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());
        paymentMethodType.setId(count.incrementAndGet());

        // Create the PaymentMethodType
        PaymentMethodTypeDTO paymentMethodTypeDTO = paymentMethodTypeMapper.toDto(paymentMethodType);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPaymentMethodTypeMockMvc
            .perform(
                put(ENTITY_API_URL_ID, paymentMethodTypeDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(paymentMethodTypeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PaymentMethodType in the database
        List<PaymentMethodType> paymentMethodTypeList = paymentMethodTypeRepository.findAll();
        assertThat(paymentMethodTypeList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchPaymentMethodType() throws Exception {
        int databaseSizeBeforeUpdate = paymentMethodTypeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());
        paymentMethodType.setId(count.incrementAndGet());

        // Create the PaymentMethodType
        PaymentMethodTypeDTO paymentMethodTypeDTO = paymentMethodTypeMapper.toDto(paymentMethodType);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPaymentMethodTypeMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(paymentMethodTypeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PaymentMethodType in the database
        List<PaymentMethodType> paymentMethodTypeList = paymentMethodTypeRepository.findAll();
        assertThat(paymentMethodTypeList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamPaymentMethodType() throws Exception {
        int databaseSizeBeforeUpdate = paymentMethodTypeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());
        paymentMethodType.setId(count.incrementAndGet());

        // Create the PaymentMethodType
        PaymentMethodTypeDTO paymentMethodTypeDTO = paymentMethodTypeMapper.toDto(paymentMethodType);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPaymentMethodTypeMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(paymentMethodTypeDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the PaymentMethodType in the database
        List<PaymentMethodType> paymentMethodTypeList = paymentMethodTypeRepository.findAll();
        assertThat(paymentMethodTypeList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdatePaymentMethodTypeWithPatch() throws Exception {
        // Initialize the database
        paymentMethodTypeRepository.saveAndFlush(paymentMethodType);

        int databaseSizeBeforeUpdate = paymentMethodTypeRepository.findAll().size();

        // Update the paymentMethodType using partial update
        PaymentMethodType partialUpdatedPaymentMethodType = new PaymentMethodType();
        partialUpdatedPaymentMethodType.setId(paymentMethodType.getId());

        partialUpdatedPaymentMethodType
            .name(UPDATED_NAME)
            .displayName(UPDATED_DISPLAY_NAME)
            .isDigital(UPDATED_IS_DIGITAL)
            .logoUrl(UPDATED_LOGO_URL)
            .supportedCurrencies(UPDATED_SUPPORTED_CURRENCIES)
            .minimumAmount(UPDATED_MINIMUM_AMOUNT)
            .maximumAmount(UPDATED_MAXIMUM_AMOUNT)
            .fees(UPDATED_FEES)
            .popularity(UPDATED_POPULARITY)
            .sortOrder(UPDATED_SORT_ORDER);

        restPaymentMethodTypeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPaymentMethodType.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedPaymentMethodType))
            )
            .andExpect(status().isOk());

        // Validate the PaymentMethodType in the database
        List<PaymentMethodType> paymentMethodTypeList = paymentMethodTypeRepository.findAll();
        assertThat(paymentMethodTypeList).hasSize(databaseSizeBeforeUpdate);
        PaymentMethodType testPaymentMethodType = paymentMethodTypeList.get(paymentMethodTypeList.size() - 1);
        assertThat(testPaymentMethodType.getCode()).isEqualTo(DEFAULT_CODE);
        assertThat(testPaymentMethodType.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testPaymentMethodType.getDisplayName()).isEqualTo(UPDATED_DISPLAY_NAME);
        assertThat(testPaymentMethodType.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testPaymentMethodType.getIsDigital()).isEqualTo(UPDATED_IS_DIGITAL);
        assertThat(testPaymentMethodType.getRequiresKyc()).isEqualTo(DEFAULT_REQUIRES_KYC);
        assertThat(testPaymentMethodType.getIsInstant()).isEqualTo(DEFAULT_IS_INSTANT);
        assertThat(testPaymentMethodType.getLogoUrl()).isEqualTo(UPDATED_LOGO_URL);
        assertThat(testPaymentMethodType.getIconUrl()).isEqualTo(DEFAULT_ICON_URL);
        assertThat(testPaymentMethodType.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testPaymentMethodType.getSupportedCurrencies()).isEqualTo(UPDATED_SUPPORTED_CURRENCIES);
        assertThat(testPaymentMethodType.getMinimumAmount()).isEqualByComparingTo(UPDATED_MINIMUM_AMOUNT);
        assertThat(testPaymentMethodType.getMaximumAmount()).isEqualByComparingTo(UPDATED_MAXIMUM_AMOUNT);
        assertThat(testPaymentMethodType.getProcessingTime()).isEqualTo(DEFAULT_PROCESSING_TIME);
        assertThat(testPaymentMethodType.getFees()).isEqualTo(UPDATED_FEES);
        assertThat(testPaymentMethodType.getPopularity()).isEqualTo(UPDATED_POPULARITY);
        assertThat(testPaymentMethodType.getAgeRestriction()).isEqualTo(DEFAULT_AGE_RESTRICTION);
        assertThat(testPaymentMethodType.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
        assertThat(testPaymentMethodType.getCreatedAt()).isEqualTo(DEFAULT_CREATED_AT);
        assertThat(testPaymentMethodType.getUpdatedAt()).isEqualTo(DEFAULT_UPDATED_AT);
    }

    @Test
    @Transactional
    void fullUpdatePaymentMethodTypeWithPatch() throws Exception {
        // Initialize the database
        paymentMethodTypeRepository.saveAndFlush(paymentMethodType);

        int databaseSizeBeforeUpdate = paymentMethodTypeRepository.findAll().size();

        // Update the paymentMethodType using partial update
        PaymentMethodType partialUpdatedPaymentMethodType = new PaymentMethodType();
        partialUpdatedPaymentMethodType.setId(paymentMethodType.getId());

        partialUpdatedPaymentMethodType
            .code(UPDATED_CODE)
            .name(UPDATED_NAME)
            .displayName(UPDATED_DISPLAY_NAME)
            .description(UPDATED_DESCRIPTION)
            .isDigital(UPDATED_IS_DIGITAL)
            .requiresKyc(UPDATED_REQUIRES_KYC)
            .isInstant(UPDATED_IS_INSTANT)
            .logoUrl(UPDATED_LOGO_URL)
            .iconUrl(UPDATED_ICON_URL)
            .isActive(UPDATED_IS_ACTIVE)
            .supportedCurrencies(UPDATED_SUPPORTED_CURRENCIES)
            .minimumAmount(UPDATED_MINIMUM_AMOUNT)
            .maximumAmount(UPDATED_MAXIMUM_AMOUNT)
            .processingTime(UPDATED_PROCESSING_TIME)
            .fees(UPDATED_FEES)
            .popularity(UPDATED_POPULARITY)
            .ageRestriction(UPDATED_AGE_RESTRICTION)
            .sortOrder(UPDATED_SORT_ORDER)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT);

        restPaymentMethodTypeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPaymentMethodType.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedPaymentMethodType))
            )
            .andExpect(status().isOk());

        // Validate the PaymentMethodType in the database
        List<PaymentMethodType> paymentMethodTypeList = paymentMethodTypeRepository.findAll();
        assertThat(paymentMethodTypeList).hasSize(databaseSizeBeforeUpdate);
        PaymentMethodType testPaymentMethodType = paymentMethodTypeList.get(paymentMethodTypeList.size() - 1);
        assertThat(testPaymentMethodType.getCode()).isEqualTo(UPDATED_CODE);
        assertThat(testPaymentMethodType.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testPaymentMethodType.getDisplayName()).isEqualTo(UPDATED_DISPLAY_NAME);
        assertThat(testPaymentMethodType.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testPaymentMethodType.getIsDigital()).isEqualTo(UPDATED_IS_DIGITAL);
        assertThat(testPaymentMethodType.getRequiresKyc()).isEqualTo(UPDATED_REQUIRES_KYC);
        assertThat(testPaymentMethodType.getIsInstant()).isEqualTo(UPDATED_IS_INSTANT);
        assertThat(testPaymentMethodType.getLogoUrl()).isEqualTo(UPDATED_LOGO_URL);
        assertThat(testPaymentMethodType.getIconUrl()).isEqualTo(UPDATED_ICON_URL);
        assertThat(testPaymentMethodType.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testPaymentMethodType.getSupportedCurrencies()).isEqualTo(UPDATED_SUPPORTED_CURRENCIES);
        assertThat(testPaymentMethodType.getMinimumAmount()).isEqualByComparingTo(UPDATED_MINIMUM_AMOUNT);
        assertThat(testPaymentMethodType.getMaximumAmount()).isEqualByComparingTo(UPDATED_MAXIMUM_AMOUNT);
        assertThat(testPaymentMethodType.getProcessingTime()).isEqualTo(UPDATED_PROCESSING_TIME);
        assertThat(testPaymentMethodType.getFees()).isEqualTo(UPDATED_FEES);
        assertThat(testPaymentMethodType.getPopularity()).isEqualTo(UPDATED_POPULARITY);
        assertThat(testPaymentMethodType.getAgeRestriction()).isEqualTo(UPDATED_AGE_RESTRICTION);
        assertThat(testPaymentMethodType.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
        assertThat(testPaymentMethodType.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
        assertThat(testPaymentMethodType.getUpdatedAt()).isEqualTo(UPDATED_UPDATED_AT);
    }

    @Test
    @Transactional
    void patchNonExistingPaymentMethodType() throws Exception {
        int databaseSizeBeforeUpdate = paymentMethodTypeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());
        paymentMethodType.setId(count.incrementAndGet());

        // Create the PaymentMethodType
        PaymentMethodTypeDTO paymentMethodTypeDTO = paymentMethodTypeMapper.toDto(paymentMethodType);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPaymentMethodTypeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, paymentMethodTypeDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(paymentMethodTypeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PaymentMethodType in the database
        List<PaymentMethodType> paymentMethodTypeList = paymentMethodTypeRepository.findAll();
        assertThat(paymentMethodTypeList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchPaymentMethodType() throws Exception {
        int databaseSizeBeforeUpdate = paymentMethodTypeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());
        paymentMethodType.setId(count.incrementAndGet());

        // Create the PaymentMethodType
        PaymentMethodTypeDTO paymentMethodTypeDTO = paymentMethodTypeMapper.toDto(paymentMethodType);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPaymentMethodTypeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(paymentMethodTypeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PaymentMethodType in the database
        List<PaymentMethodType> paymentMethodTypeList = paymentMethodTypeRepository.findAll();
        assertThat(paymentMethodTypeList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamPaymentMethodType() throws Exception {
        int databaseSizeBeforeUpdate = paymentMethodTypeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());
        paymentMethodType.setId(count.incrementAndGet());

        // Create the PaymentMethodType
        PaymentMethodTypeDTO paymentMethodTypeDTO = paymentMethodTypeMapper.toDto(paymentMethodType);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPaymentMethodTypeMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(paymentMethodTypeDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the PaymentMethodType in the database
        List<PaymentMethodType> paymentMethodTypeList = paymentMethodTypeRepository.findAll();
        assertThat(paymentMethodTypeList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deletePaymentMethodType() throws Exception {
        // Initialize the database
        paymentMethodTypeRepository.saveAndFlush(paymentMethodType);
        paymentMethodTypeRepository.save(paymentMethodType);
        paymentMethodTypeSearchRepository.save(paymentMethodType);

        int databaseSizeBeforeDelete = paymentMethodTypeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the paymentMethodType
        restPaymentMethodTypeMockMvc
            .perform(delete(ENTITY_API_URL_ID, paymentMethodType.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<PaymentMethodType> paymentMethodTypeList = paymentMethodTypeRepository.findAll();
        assertThat(paymentMethodTypeList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentMethodTypeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchPaymentMethodType() throws Exception {
        // Initialize the database
        paymentMethodType = paymentMethodTypeRepository.saveAndFlush(paymentMethodType);
        paymentMethodTypeSearchRepository.save(paymentMethodType);

        // Search the paymentMethodType
        restPaymentMethodTypeMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + paymentMethodType.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(paymentMethodType.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].displayName").value(hasItem(DEFAULT_DISPLAY_NAME)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].isDigital").value(hasItem(DEFAULT_IS_DIGITAL.booleanValue())))
            .andExpect(jsonPath("$.[*].requiresKyc").value(hasItem(DEFAULT_REQUIRES_KYC.booleanValue())))
            .andExpect(jsonPath("$.[*].isInstant").value(hasItem(DEFAULT_IS_INSTANT.booleanValue())))
            .andExpect(jsonPath("$.[*].logoUrl").value(hasItem(DEFAULT_LOGO_URL)))
            .andExpect(jsonPath("$.[*].iconUrl").value(hasItem(DEFAULT_ICON_URL)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].supportedCurrencies").value(hasItem(DEFAULT_SUPPORTED_CURRENCIES)))
            .andExpect(jsonPath("$.[*].minimumAmount").value(hasItem(sameNumber(DEFAULT_MINIMUM_AMOUNT))))
            .andExpect(jsonPath("$.[*].maximumAmount").value(hasItem(sameNumber(DEFAULT_MAXIMUM_AMOUNT))))
            .andExpect(jsonPath("$.[*].processingTime").value(hasItem(DEFAULT_PROCESSING_TIME)))
            .andExpect(jsonPath("$.[*].fees").value(hasItem(DEFAULT_FEES)))
            .andExpect(jsonPath("$.[*].popularity").value(hasItem(DEFAULT_POPULARITY)))
            .andExpect(jsonPath("$.[*].ageRestriction").value(hasItem(DEFAULT_AGE_RESTRICTION)))
            .andExpect(jsonPath("$.[*].sortOrder").value(hasItem(DEFAULT_SORT_ORDER)))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())))
            .andExpect(jsonPath("$.[*].updatedAt").value(hasItem(DEFAULT_UPDATED_AT.toString())));
    }
}
