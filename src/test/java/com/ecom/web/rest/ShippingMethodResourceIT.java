package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.Country;
import com.ecom.domain.ShippingMethod;
import com.ecom.domain.ShippingRate;
import com.ecom.domain.enumeration.ServiceLevel;
import com.ecom.repository.ShippingMethodRepository;
import com.ecom.repository.search.ShippingMethodSearchRepository;
import com.ecom.service.criteria.ShippingMethodCriteria;
import com.ecom.service.dto.ShippingMethodDTO;
import com.ecom.service.mapper.ShippingMethodMapper;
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
 * Integration tests for the {@link ShippingMethodResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ShippingMethodResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_CODE = "AAAAAAAAAA";
    private static final String UPDATED_CODE = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final String DEFAULT_CARRIER = "AAAAAAAAAA";
    private static final String UPDATED_CARRIER = "BBBBBBBBBB";

    private static final String DEFAULT_DELIVERY_TIME = "AAAAAAAAAA";
    private static final String UPDATED_DELIVERY_TIME = "BBBBBBBBBB";

    private static final Boolean DEFAULT_TRACKING_REQUIRED = false;
    private static final Boolean UPDATED_TRACKING_REQUIRED = true;

    private static final Boolean DEFAULT_SIGNATURE_REQUIRED = false;
    private static final Boolean UPDATED_SIGNATURE_REQUIRED = true;

    private static final Boolean DEFAULT_INSURANCE_AVAILABLE = false;
    private static final Boolean UPDATED_INSURANCE_AVAILABLE = true;

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final Integer DEFAULT_SORT_ORDER = 1;
    private static final Integer UPDATED_SORT_ORDER = 2;
    private static final Integer SMALLER_SORT_ORDER = 1 - 1;

    private static final Integer DEFAULT_ESTIMATED_MIN_DAYS = 1;
    private static final Integer UPDATED_ESTIMATED_MIN_DAYS = 2;
    private static final Integer SMALLER_ESTIMATED_MIN_DAYS = 1 - 1;

    private static final Integer DEFAULT_ESTIMATED_MAX_DAYS = 1;
    private static final Integer UPDATED_ESTIMATED_MAX_DAYS = 2;
    private static final Integer SMALLER_ESTIMATED_MAX_DAYS = 1 - 1;

    private static final Boolean DEFAULT_IS_DEFAULT = false;
    private static final Boolean UPDATED_IS_DEFAULT = true;

    private static final Boolean DEFAULT_AVAILABLE_FOR_COD = false;
    private static final Boolean UPDATED_AVAILABLE_FOR_COD = true;

    private static final Double DEFAULT_MAX_WEIGHT = 0D;
    private static final Double UPDATED_MAX_WEIGHT = 1D;
    private static final Double SMALLER_MAX_WEIGHT = 0D - 1D;

    private static final String DEFAULT_MAX_DIMENSIONS = "AAAAAAAAAA";
    private static final String UPDATED_MAX_DIMENSIONS = "BBBBBBBBBB";

    private static final ServiceLevel DEFAULT_SERVICE_LEVEL = ServiceLevel.STANDARD;
    private static final ServiceLevel UPDATED_SERVICE_LEVEL = ServiceLevel.EXPRESS;

    private static final Instant DEFAULT_CREATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_UPDATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_UPDATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/shipping-methods";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/shipping-methods";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ShippingMethodRepository shippingMethodRepository;

    @Autowired
    private ShippingMethodMapper shippingMethodMapper;

    @Autowired
    private ShippingMethodSearchRepository shippingMethodSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restShippingMethodMockMvc;

    private ShippingMethod shippingMethod;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ShippingMethod createEntity(EntityManager em) {
        ShippingMethod shippingMethod = new ShippingMethod()
            .name(DEFAULT_NAME)
            .code(DEFAULT_CODE)
            .description(DEFAULT_DESCRIPTION)
            .carrier(DEFAULT_CARRIER)
            .deliveryTime(DEFAULT_DELIVERY_TIME)
            .trackingRequired(DEFAULT_TRACKING_REQUIRED)
            .signatureRequired(DEFAULT_SIGNATURE_REQUIRED)
            .insuranceAvailable(DEFAULT_INSURANCE_AVAILABLE)
            .isActive(DEFAULT_IS_ACTIVE)
            .sortOrder(DEFAULT_SORT_ORDER)
            .estimatedMinDays(DEFAULT_ESTIMATED_MIN_DAYS)
            .estimatedMaxDays(DEFAULT_ESTIMATED_MAX_DAYS)
            .isDefault(DEFAULT_IS_DEFAULT)
            .availableForCod(DEFAULT_AVAILABLE_FOR_COD)
            .maxWeight(DEFAULT_MAX_WEIGHT)
            .maxDimensions(DEFAULT_MAX_DIMENSIONS)
            .serviceLevel(DEFAULT_SERVICE_LEVEL)
            .createdAt(DEFAULT_CREATED_AT)
            .updatedAt(DEFAULT_UPDATED_AT);
        return shippingMethod;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ShippingMethod createUpdatedEntity(EntityManager em) {
        ShippingMethod shippingMethod = new ShippingMethod()
            .name(UPDATED_NAME)
            .code(UPDATED_CODE)
            .description(UPDATED_DESCRIPTION)
            .carrier(UPDATED_CARRIER)
            .deliveryTime(UPDATED_DELIVERY_TIME)
            .trackingRequired(UPDATED_TRACKING_REQUIRED)
            .signatureRequired(UPDATED_SIGNATURE_REQUIRED)
            .insuranceAvailable(UPDATED_INSURANCE_AVAILABLE)
            .isActive(UPDATED_IS_ACTIVE)
            .sortOrder(UPDATED_SORT_ORDER)
            .estimatedMinDays(UPDATED_ESTIMATED_MIN_DAYS)
            .estimatedMaxDays(UPDATED_ESTIMATED_MAX_DAYS)
            .isDefault(UPDATED_IS_DEFAULT)
            .availableForCod(UPDATED_AVAILABLE_FOR_COD)
            .maxWeight(UPDATED_MAX_WEIGHT)
            .maxDimensions(UPDATED_MAX_DIMENSIONS)
            .serviceLevel(UPDATED_SERVICE_LEVEL)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT);
        return shippingMethod;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        shippingMethodSearchRepository.deleteAll();
        assertThat(shippingMethodSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        shippingMethod = createEntity(em);
    }

    @Test
    @Transactional
    void createShippingMethod() throws Exception {
        int databaseSizeBeforeCreate = shippingMethodRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shippingMethodSearchRepository.findAll());
        // Create the ShippingMethod
        ShippingMethodDTO shippingMethodDTO = shippingMethodMapper.toDto(shippingMethod);
        restShippingMethodMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(shippingMethodDTO))
            )
            .andExpect(status().isCreated());

        // Validate the ShippingMethod in the database
        List<ShippingMethod> shippingMethodList = shippingMethodRepository.findAll();
        assertThat(shippingMethodList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(shippingMethodSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        ShippingMethod testShippingMethod = shippingMethodList.get(shippingMethodList.size() - 1);
        assertThat(testShippingMethod.getName()).isEqualTo(DEFAULT_NAME);
        assertThat(testShippingMethod.getCode()).isEqualTo(DEFAULT_CODE);
        assertThat(testShippingMethod.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testShippingMethod.getCarrier()).isEqualTo(DEFAULT_CARRIER);
        assertThat(testShippingMethod.getDeliveryTime()).isEqualTo(DEFAULT_DELIVERY_TIME);
        assertThat(testShippingMethod.getTrackingRequired()).isEqualTo(DEFAULT_TRACKING_REQUIRED);
        assertThat(testShippingMethod.getSignatureRequired()).isEqualTo(DEFAULT_SIGNATURE_REQUIRED);
        assertThat(testShippingMethod.getInsuranceAvailable()).isEqualTo(DEFAULT_INSURANCE_AVAILABLE);
        assertThat(testShippingMethod.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testShippingMethod.getSortOrder()).isEqualTo(DEFAULT_SORT_ORDER);
        assertThat(testShippingMethod.getEstimatedMinDays()).isEqualTo(DEFAULT_ESTIMATED_MIN_DAYS);
        assertThat(testShippingMethod.getEstimatedMaxDays()).isEqualTo(DEFAULT_ESTIMATED_MAX_DAYS);
        assertThat(testShippingMethod.getIsDefault()).isEqualTo(DEFAULT_IS_DEFAULT);
        assertThat(testShippingMethod.getAvailableForCod()).isEqualTo(DEFAULT_AVAILABLE_FOR_COD);
        assertThat(testShippingMethod.getMaxWeight()).isEqualTo(DEFAULT_MAX_WEIGHT);
        assertThat(testShippingMethod.getMaxDimensions()).isEqualTo(DEFAULT_MAX_DIMENSIONS);
        assertThat(testShippingMethod.getServiceLevel()).isEqualTo(DEFAULT_SERVICE_LEVEL);
        assertThat(testShippingMethod.getCreatedAt()).isEqualTo(DEFAULT_CREATED_AT);
        assertThat(testShippingMethod.getUpdatedAt()).isEqualTo(DEFAULT_UPDATED_AT);
    }

    @Test
    @Transactional
    void createShippingMethodWithExistingId() throws Exception {
        // Create the ShippingMethod with an existing ID
        shippingMethod.setId(1L);
        ShippingMethodDTO shippingMethodDTO = shippingMethodMapper.toDto(shippingMethod);

        int databaseSizeBeforeCreate = shippingMethodRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shippingMethodSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restShippingMethodMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(shippingMethodDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ShippingMethod in the database
        List<ShippingMethod> shippingMethodList = shippingMethodRepository.findAll();
        assertThat(shippingMethodList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shippingMethodSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        int databaseSizeBeforeTest = shippingMethodRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shippingMethodSearchRepository.findAll());
        // set the field null
        shippingMethod.setName(null);

        // Create the ShippingMethod, which fails.
        ShippingMethodDTO shippingMethodDTO = shippingMethodMapper.toDto(shippingMethod);

        restShippingMethodMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(shippingMethodDTO))
            )
            .andExpect(status().isBadRequest());

        List<ShippingMethod> shippingMethodList = shippingMethodRepository.findAll();
        assertThat(shippingMethodList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shippingMethodSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCodeIsRequired() throws Exception {
        int databaseSizeBeforeTest = shippingMethodRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shippingMethodSearchRepository.findAll());
        // set the field null
        shippingMethod.setCode(null);

        // Create the ShippingMethod, which fails.
        ShippingMethodDTO shippingMethodDTO = shippingMethodMapper.toDto(shippingMethod);

        restShippingMethodMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(shippingMethodDTO))
            )
            .andExpect(status().isBadRequest());

        List<ShippingMethod> shippingMethodList = shippingMethodRepository.findAll();
        assertThat(shippingMethodList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shippingMethodSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = shippingMethodRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shippingMethodSearchRepository.findAll());
        // set the field null
        shippingMethod.setIsActive(null);

        // Create the ShippingMethod, which fails.
        ShippingMethodDTO shippingMethodDTO = shippingMethodMapper.toDto(shippingMethod);

        restShippingMethodMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(shippingMethodDTO))
            )
            .andExpect(status().isBadRequest());

        List<ShippingMethod> shippingMethodList = shippingMethodRepository.findAll();
        assertThat(shippingMethodList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shippingMethodSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkServiceLevelIsRequired() throws Exception {
        int databaseSizeBeforeTest = shippingMethodRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shippingMethodSearchRepository.findAll());
        // set the field null
        shippingMethod.setServiceLevel(null);

        // Create the ShippingMethod, which fails.
        ShippingMethodDTO shippingMethodDTO = shippingMethodMapper.toDto(shippingMethod);

        restShippingMethodMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(shippingMethodDTO))
            )
            .andExpect(status().isBadRequest());

        List<ShippingMethod> shippingMethodList = shippingMethodRepository.findAll();
        assertThat(shippingMethodList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shippingMethodSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllShippingMethods() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList
        restShippingMethodMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(shippingMethod.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].carrier").value(hasItem(DEFAULT_CARRIER)))
            .andExpect(jsonPath("$.[*].deliveryTime").value(hasItem(DEFAULT_DELIVERY_TIME)))
            .andExpect(jsonPath("$.[*].trackingRequired").value(hasItem(DEFAULT_TRACKING_REQUIRED.booleanValue())))
            .andExpect(jsonPath("$.[*].signatureRequired").value(hasItem(DEFAULT_SIGNATURE_REQUIRED.booleanValue())))
            .andExpect(jsonPath("$.[*].insuranceAvailable").value(hasItem(DEFAULT_INSURANCE_AVAILABLE.booleanValue())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].sortOrder").value(hasItem(DEFAULT_SORT_ORDER)))
            .andExpect(jsonPath("$.[*].estimatedMinDays").value(hasItem(DEFAULT_ESTIMATED_MIN_DAYS)))
            .andExpect(jsonPath("$.[*].estimatedMaxDays").value(hasItem(DEFAULT_ESTIMATED_MAX_DAYS)))
            .andExpect(jsonPath("$.[*].isDefault").value(hasItem(DEFAULT_IS_DEFAULT.booleanValue())))
            .andExpect(jsonPath("$.[*].availableForCod").value(hasItem(DEFAULT_AVAILABLE_FOR_COD.booleanValue())))
            .andExpect(jsonPath("$.[*].maxWeight").value(hasItem(DEFAULT_MAX_WEIGHT.doubleValue())))
            .andExpect(jsonPath("$.[*].maxDimensions").value(hasItem(DEFAULT_MAX_DIMENSIONS)))
            .andExpect(jsonPath("$.[*].serviceLevel").value(hasItem(DEFAULT_SERVICE_LEVEL.toString())))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())))
            .andExpect(jsonPath("$.[*].updatedAt").value(hasItem(DEFAULT_UPDATED_AT.toString())));
    }

    @Test
    @Transactional
    void getShippingMethod() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get the shippingMethod
        restShippingMethodMockMvc
            .perform(get(ENTITY_API_URL_ID, shippingMethod.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(shippingMethod.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.code").value(DEFAULT_CODE))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.carrier").value(DEFAULT_CARRIER))
            .andExpect(jsonPath("$.deliveryTime").value(DEFAULT_DELIVERY_TIME))
            .andExpect(jsonPath("$.trackingRequired").value(DEFAULT_TRACKING_REQUIRED.booleanValue()))
            .andExpect(jsonPath("$.signatureRequired").value(DEFAULT_SIGNATURE_REQUIRED.booleanValue()))
            .andExpect(jsonPath("$.insuranceAvailable").value(DEFAULT_INSURANCE_AVAILABLE.booleanValue()))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.sortOrder").value(DEFAULT_SORT_ORDER))
            .andExpect(jsonPath("$.estimatedMinDays").value(DEFAULT_ESTIMATED_MIN_DAYS))
            .andExpect(jsonPath("$.estimatedMaxDays").value(DEFAULT_ESTIMATED_MAX_DAYS))
            .andExpect(jsonPath("$.isDefault").value(DEFAULT_IS_DEFAULT.booleanValue()))
            .andExpect(jsonPath("$.availableForCod").value(DEFAULT_AVAILABLE_FOR_COD.booleanValue()))
            .andExpect(jsonPath("$.maxWeight").value(DEFAULT_MAX_WEIGHT.doubleValue()))
            .andExpect(jsonPath("$.maxDimensions").value(DEFAULT_MAX_DIMENSIONS))
            .andExpect(jsonPath("$.serviceLevel").value(DEFAULT_SERVICE_LEVEL.toString()))
            .andExpect(jsonPath("$.createdAt").value(DEFAULT_CREATED_AT.toString()))
            .andExpect(jsonPath("$.updatedAt").value(DEFAULT_UPDATED_AT.toString()));
    }

    @Test
    @Transactional
    void getShippingMethodsByIdFiltering() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        Long id = shippingMethod.getId();

        defaultShippingMethodShouldBeFound("id.equals=" + id);
        defaultShippingMethodShouldNotBeFound("id.notEquals=" + id);

        defaultShippingMethodShouldBeFound("id.greaterThanOrEqual=" + id);
        defaultShippingMethodShouldNotBeFound("id.greaterThan=" + id);

        defaultShippingMethodShouldBeFound("id.lessThanOrEqual=" + id);
        defaultShippingMethodShouldNotBeFound("id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByNameIsEqualToSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where name equals to DEFAULT_NAME
        defaultShippingMethodShouldBeFound("name.equals=" + DEFAULT_NAME);

        // Get all the shippingMethodList where name equals to UPDATED_NAME
        defaultShippingMethodShouldNotBeFound("name.equals=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByNameIsInShouldWork() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where name in DEFAULT_NAME or UPDATED_NAME
        defaultShippingMethodShouldBeFound("name.in=" + DEFAULT_NAME + "," + UPDATED_NAME);

        // Get all the shippingMethodList where name equals to UPDATED_NAME
        defaultShippingMethodShouldNotBeFound("name.in=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where name is not null
        defaultShippingMethodShouldBeFound("name.specified=true");

        // Get all the shippingMethodList where name is null
        defaultShippingMethodShouldNotBeFound("name.specified=false");
    }

    @Test
    @Transactional
    void getAllShippingMethodsByNameContainsSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where name contains DEFAULT_NAME
        defaultShippingMethodShouldBeFound("name.contains=" + DEFAULT_NAME);

        // Get all the shippingMethodList where name contains UPDATED_NAME
        defaultShippingMethodShouldNotBeFound("name.contains=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByNameNotContainsSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where name does not contain DEFAULT_NAME
        defaultShippingMethodShouldNotBeFound("name.doesNotContain=" + DEFAULT_NAME);

        // Get all the shippingMethodList where name does not contain UPDATED_NAME
        defaultShippingMethodShouldBeFound("name.doesNotContain=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByCodeIsEqualToSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where code equals to DEFAULT_CODE
        defaultShippingMethodShouldBeFound("code.equals=" + DEFAULT_CODE);

        // Get all the shippingMethodList where code equals to UPDATED_CODE
        defaultShippingMethodShouldNotBeFound("code.equals=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByCodeIsInShouldWork() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where code in DEFAULT_CODE or UPDATED_CODE
        defaultShippingMethodShouldBeFound("code.in=" + DEFAULT_CODE + "," + UPDATED_CODE);

        // Get all the shippingMethodList where code equals to UPDATED_CODE
        defaultShippingMethodShouldNotBeFound("code.in=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByCodeIsNullOrNotNull() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where code is not null
        defaultShippingMethodShouldBeFound("code.specified=true");

        // Get all the shippingMethodList where code is null
        defaultShippingMethodShouldNotBeFound("code.specified=false");
    }

    @Test
    @Transactional
    void getAllShippingMethodsByCodeContainsSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where code contains DEFAULT_CODE
        defaultShippingMethodShouldBeFound("code.contains=" + DEFAULT_CODE);

        // Get all the shippingMethodList where code contains UPDATED_CODE
        defaultShippingMethodShouldNotBeFound("code.contains=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByCodeNotContainsSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where code does not contain DEFAULT_CODE
        defaultShippingMethodShouldNotBeFound("code.doesNotContain=" + DEFAULT_CODE);

        // Get all the shippingMethodList where code does not contain UPDATED_CODE
        defaultShippingMethodShouldBeFound("code.doesNotContain=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByDescriptionIsEqualToSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where description equals to DEFAULT_DESCRIPTION
        defaultShippingMethodShouldBeFound("description.equals=" + DEFAULT_DESCRIPTION);

        // Get all the shippingMethodList where description equals to UPDATED_DESCRIPTION
        defaultShippingMethodShouldNotBeFound("description.equals=" + UPDATED_DESCRIPTION);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByDescriptionIsInShouldWork() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where description in DEFAULT_DESCRIPTION or UPDATED_DESCRIPTION
        defaultShippingMethodShouldBeFound("description.in=" + DEFAULT_DESCRIPTION + "," + UPDATED_DESCRIPTION);

        // Get all the shippingMethodList where description equals to UPDATED_DESCRIPTION
        defaultShippingMethodShouldNotBeFound("description.in=" + UPDATED_DESCRIPTION);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByDescriptionIsNullOrNotNull() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where description is not null
        defaultShippingMethodShouldBeFound("description.specified=true");

        // Get all the shippingMethodList where description is null
        defaultShippingMethodShouldNotBeFound("description.specified=false");
    }

    @Test
    @Transactional
    void getAllShippingMethodsByDescriptionContainsSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where description contains DEFAULT_DESCRIPTION
        defaultShippingMethodShouldBeFound("description.contains=" + DEFAULT_DESCRIPTION);

        // Get all the shippingMethodList where description contains UPDATED_DESCRIPTION
        defaultShippingMethodShouldNotBeFound("description.contains=" + UPDATED_DESCRIPTION);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByDescriptionNotContainsSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where description does not contain DEFAULT_DESCRIPTION
        defaultShippingMethodShouldNotBeFound("description.doesNotContain=" + DEFAULT_DESCRIPTION);

        // Get all the shippingMethodList where description does not contain UPDATED_DESCRIPTION
        defaultShippingMethodShouldBeFound("description.doesNotContain=" + UPDATED_DESCRIPTION);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByCarrierIsEqualToSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where carrier equals to DEFAULT_CARRIER
        defaultShippingMethodShouldBeFound("carrier.equals=" + DEFAULT_CARRIER);

        // Get all the shippingMethodList where carrier equals to UPDATED_CARRIER
        defaultShippingMethodShouldNotBeFound("carrier.equals=" + UPDATED_CARRIER);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByCarrierIsInShouldWork() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where carrier in DEFAULT_CARRIER or UPDATED_CARRIER
        defaultShippingMethodShouldBeFound("carrier.in=" + DEFAULT_CARRIER + "," + UPDATED_CARRIER);

        // Get all the shippingMethodList where carrier equals to UPDATED_CARRIER
        defaultShippingMethodShouldNotBeFound("carrier.in=" + UPDATED_CARRIER);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByCarrierIsNullOrNotNull() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where carrier is not null
        defaultShippingMethodShouldBeFound("carrier.specified=true");

        // Get all the shippingMethodList where carrier is null
        defaultShippingMethodShouldNotBeFound("carrier.specified=false");
    }

    @Test
    @Transactional
    void getAllShippingMethodsByCarrierContainsSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where carrier contains DEFAULT_CARRIER
        defaultShippingMethodShouldBeFound("carrier.contains=" + DEFAULT_CARRIER);

        // Get all the shippingMethodList where carrier contains UPDATED_CARRIER
        defaultShippingMethodShouldNotBeFound("carrier.contains=" + UPDATED_CARRIER);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByCarrierNotContainsSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where carrier does not contain DEFAULT_CARRIER
        defaultShippingMethodShouldNotBeFound("carrier.doesNotContain=" + DEFAULT_CARRIER);

        // Get all the shippingMethodList where carrier does not contain UPDATED_CARRIER
        defaultShippingMethodShouldBeFound("carrier.doesNotContain=" + UPDATED_CARRIER);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByDeliveryTimeIsEqualToSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where deliveryTime equals to DEFAULT_DELIVERY_TIME
        defaultShippingMethodShouldBeFound("deliveryTime.equals=" + DEFAULT_DELIVERY_TIME);

        // Get all the shippingMethodList where deliveryTime equals to UPDATED_DELIVERY_TIME
        defaultShippingMethodShouldNotBeFound("deliveryTime.equals=" + UPDATED_DELIVERY_TIME);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByDeliveryTimeIsInShouldWork() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where deliveryTime in DEFAULT_DELIVERY_TIME or UPDATED_DELIVERY_TIME
        defaultShippingMethodShouldBeFound("deliveryTime.in=" + DEFAULT_DELIVERY_TIME + "," + UPDATED_DELIVERY_TIME);

        // Get all the shippingMethodList where deliveryTime equals to UPDATED_DELIVERY_TIME
        defaultShippingMethodShouldNotBeFound("deliveryTime.in=" + UPDATED_DELIVERY_TIME);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByDeliveryTimeIsNullOrNotNull() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where deliveryTime is not null
        defaultShippingMethodShouldBeFound("deliveryTime.specified=true");

        // Get all the shippingMethodList where deliveryTime is null
        defaultShippingMethodShouldNotBeFound("deliveryTime.specified=false");
    }

    @Test
    @Transactional
    void getAllShippingMethodsByDeliveryTimeContainsSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where deliveryTime contains DEFAULT_DELIVERY_TIME
        defaultShippingMethodShouldBeFound("deliveryTime.contains=" + DEFAULT_DELIVERY_TIME);

        // Get all the shippingMethodList where deliveryTime contains UPDATED_DELIVERY_TIME
        defaultShippingMethodShouldNotBeFound("deliveryTime.contains=" + UPDATED_DELIVERY_TIME);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByDeliveryTimeNotContainsSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where deliveryTime does not contain DEFAULT_DELIVERY_TIME
        defaultShippingMethodShouldNotBeFound("deliveryTime.doesNotContain=" + DEFAULT_DELIVERY_TIME);

        // Get all the shippingMethodList where deliveryTime does not contain UPDATED_DELIVERY_TIME
        defaultShippingMethodShouldBeFound("deliveryTime.doesNotContain=" + UPDATED_DELIVERY_TIME);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByTrackingRequiredIsEqualToSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where trackingRequired equals to DEFAULT_TRACKING_REQUIRED
        defaultShippingMethodShouldBeFound("trackingRequired.equals=" + DEFAULT_TRACKING_REQUIRED);

        // Get all the shippingMethodList where trackingRequired equals to UPDATED_TRACKING_REQUIRED
        defaultShippingMethodShouldNotBeFound("trackingRequired.equals=" + UPDATED_TRACKING_REQUIRED);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByTrackingRequiredIsInShouldWork() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where trackingRequired in DEFAULT_TRACKING_REQUIRED or UPDATED_TRACKING_REQUIRED
        defaultShippingMethodShouldBeFound("trackingRequired.in=" + DEFAULT_TRACKING_REQUIRED + "," + UPDATED_TRACKING_REQUIRED);

        // Get all the shippingMethodList where trackingRequired equals to UPDATED_TRACKING_REQUIRED
        defaultShippingMethodShouldNotBeFound("trackingRequired.in=" + UPDATED_TRACKING_REQUIRED);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByTrackingRequiredIsNullOrNotNull() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where trackingRequired is not null
        defaultShippingMethodShouldBeFound("trackingRequired.specified=true");

        // Get all the shippingMethodList where trackingRequired is null
        defaultShippingMethodShouldNotBeFound("trackingRequired.specified=false");
    }

    @Test
    @Transactional
    void getAllShippingMethodsBySignatureRequiredIsEqualToSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where signatureRequired equals to DEFAULT_SIGNATURE_REQUIRED
        defaultShippingMethodShouldBeFound("signatureRequired.equals=" + DEFAULT_SIGNATURE_REQUIRED);

        // Get all the shippingMethodList where signatureRequired equals to UPDATED_SIGNATURE_REQUIRED
        defaultShippingMethodShouldNotBeFound("signatureRequired.equals=" + UPDATED_SIGNATURE_REQUIRED);
    }

    @Test
    @Transactional
    void getAllShippingMethodsBySignatureRequiredIsInShouldWork() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where signatureRequired in DEFAULT_SIGNATURE_REQUIRED or UPDATED_SIGNATURE_REQUIRED
        defaultShippingMethodShouldBeFound("signatureRequired.in=" + DEFAULT_SIGNATURE_REQUIRED + "," + UPDATED_SIGNATURE_REQUIRED);

        // Get all the shippingMethodList where signatureRequired equals to UPDATED_SIGNATURE_REQUIRED
        defaultShippingMethodShouldNotBeFound("signatureRequired.in=" + UPDATED_SIGNATURE_REQUIRED);
    }

    @Test
    @Transactional
    void getAllShippingMethodsBySignatureRequiredIsNullOrNotNull() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where signatureRequired is not null
        defaultShippingMethodShouldBeFound("signatureRequired.specified=true");

        // Get all the shippingMethodList where signatureRequired is null
        defaultShippingMethodShouldNotBeFound("signatureRequired.specified=false");
    }

    @Test
    @Transactional
    void getAllShippingMethodsByInsuranceAvailableIsEqualToSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where insuranceAvailable equals to DEFAULT_INSURANCE_AVAILABLE
        defaultShippingMethodShouldBeFound("insuranceAvailable.equals=" + DEFAULT_INSURANCE_AVAILABLE);

        // Get all the shippingMethodList where insuranceAvailable equals to UPDATED_INSURANCE_AVAILABLE
        defaultShippingMethodShouldNotBeFound("insuranceAvailable.equals=" + UPDATED_INSURANCE_AVAILABLE);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByInsuranceAvailableIsInShouldWork() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where insuranceAvailable in DEFAULT_INSURANCE_AVAILABLE or UPDATED_INSURANCE_AVAILABLE
        defaultShippingMethodShouldBeFound("insuranceAvailable.in=" + DEFAULT_INSURANCE_AVAILABLE + "," + UPDATED_INSURANCE_AVAILABLE);

        // Get all the shippingMethodList where insuranceAvailable equals to UPDATED_INSURANCE_AVAILABLE
        defaultShippingMethodShouldNotBeFound("insuranceAvailable.in=" + UPDATED_INSURANCE_AVAILABLE);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByInsuranceAvailableIsNullOrNotNull() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where insuranceAvailable is not null
        defaultShippingMethodShouldBeFound("insuranceAvailable.specified=true");

        // Get all the shippingMethodList where insuranceAvailable is null
        defaultShippingMethodShouldNotBeFound("insuranceAvailable.specified=false");
    }

    @Test
    @Transactional
    void getAllShippingMethodsByIsActiveIsEqualToSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where isActive equals to DEFAULT_IS_ACTIVE
        defaultShippingMethodShouldBeFound("isActive.equals=" + DEFAULT_IS_ACTIVE);

        // Get all the shippingMethodList where isActive equals to UPDATED_IS_ACTIVE
        defaultShippingMethodShouldNotBeFound("isActive.equals=" + UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByIsActiveIsInShouldWork() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where isActive in DEFAULT_IS_ACTIVE or UPDATED_IS_ACTIVE
        defaultShippingMethodShouldBeFound("isActive.in=" + DEFAULT_IS_ACTIVE + "," + UPDATED_IS_ACTIVE);

        // Get all the shippingMethodList where isActive equals to UPDATED_IS_ACTIVE
        defaultShippingMethodShouldNotBeFound("isActive.in=" + UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByIsActiveIsNullOrNotNull() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where isActive is not null
        defaultShippingMethodShouldBeFound("isActive.specified=true");

        // Get all the shippingMethodList where isActive is null
        defaultShippingMethodShouldNotBeFound("isActive.specified=false");
    }

    @Test
    @Transactional
    void getAllShippingMethodsBySortOrderIsEqualToSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where sortOrder equals to DEFAULT_SORT_ORDER
        defaultShippingMethodShouldBeFound("sortOrder.equals=" + DEFAULT_SORT_ORDER);

        // Get all the shippingMethodList where sortOrder equals to UPDATED_SORT_ORDER
        defaultShippingMethodShouldNotBeFound("sortOrder.equals=" + UPDATED_SORT_ORDER);
    }

    @Test
    @Transactional
    void getAllShippingMethodsBySortOrderIsInShouldWork() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where sortOrder in DEFAULT_SORT_ORDER or UPDATED_SORT_ORDER
        defaultShippingMethodShouldBeFound("sortOrder.in=" + DEFAULT_SORT_ORDER + "," + UPDATED_SORT_ORDER);

        // Get all the shippingMethodList where sortOrder equals to UPDATED_SORT_ORDER
        defaultShippingMethodShouldNotBeFound("sortOrder.in=" + UPDATED_SORT_ORDER);
    }

    @Test
    @Transactional
    void getAllShippingMethodsBySortOrderIsNullOrNotNull() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where sortOrder is not null
        defaultShippingMethodShouldBeFound("sortOrder.specified=true");

        // Get all the shippingMethodList where sortOrder is null
        defaultShippingMethodShouldNotBeFound("sortOrder.specified=false");
    }

    @Test
    @Transactional
    void getAllShippingMethodsBySortOrderIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where sortOrder is greater than or equal to DEFAULT_SORT_ORDER
        defaultShippingMethodShouldBeFound("sortOrder.greaterThanOrEqual=" + DEFAULT_SORT_ORDER);

        // Get all the shippingMethodList where sortOrder is greater than or equal to UPDATED_SORT_ORDER
        defaultShippingMethodShouldNotBeFound("sortOrder.greaterThanOrEqual=" + UPDATED_SORT_ORDER);
    }

    @Test
    @Transactional
    void getAllShippingMethodsBySortOrderIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where sortOrder is less than or equal to DEFAULT_SORT_ORDER
        defaultShippingMethodShouldBeFound("sortOrder.lessThanOrEqual=" + DEFAULT_SORT_ORDER);

        // Get all the shippingMethodList where sortOrder is less than or equal to SMALLER_SORT_ORDER
        defaultShippingMethodShouldNotBeFound("sortOrder.lessThanOrEqual=" + SMALLER_SORT_ORDER);
    }

    @Test
    @Transactional
    void getAllShippingMethodsBySortOrderIsLessThanSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where sortOrder is less than DEFAULT_SORT_ORDER
        defaultShippingMethodShouldNotBeFound("sortOrder.lessThan=" + DEFAULT_SORT_ORDER);

        // Get all the shippingMethodList where sortOrder is less than UPDATED_SORT_ORDER
        defaultShippingMethodShouldBeFound("sortOrder.lessThan=" + UPDATED_SORT_ORDER);
    }

    @Test
    @Transactional
    void getAllShippingMethodsBySortOrderIsGreaterThanSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where sortOrder is greater than DEFAULT_SORT_ORDER
        defaultShippingMethodShouldNotBeFound("sortOrder.greaterThan=" + DEFAULT_SORT_ORDER);

        // Get all the shippingMethodList where sortOrder is greater than SMALLER_SORT_ORDER
        defaultShippingMethodShouldBeFound("sortOrder.greaterThan=" + SMALLER_SORT_ORDER);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByEstimatedMinDaysIsEqualToSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where estimatedMinDays equals to DEFAULT_ESTIMATED_MIN_DAYS
        defaultShippingMethodShouldBeFound("estimatedMinDays.equals=" + DEFAULT_ESTIMATED_MIN_DAYS);

        // Get all the shippingMethodList where estimatedMinDays equals to UPDATED_ESTIMATED_MIN_DAYS
        defaultShippingMethodShouldNotBeFound("estimatedMinDays.equals=" + UPDATED_ESTIMATED_MIN_DAYS);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByEstimatedMinDaysIsInShouldWork() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where estimatedMinDays in DEFAULT_ESTIMATED_MIN_DAYS or UPDATED_ESTIMATED_MIN_DAYS
        defaultShippingMethodShouldBeFound("estimatedMinDays.in=" + DEFAULT_ESTIMATED_MIN_DAYS + "," + UPDATED_ESTIMATED_MIN_DAYS);

        // Get all the shippingMethodList where estimatedMinDays equals to UPDATED_ESTIMATED_MIN_DAYS
        defaultShippingMethodShouldNotBeFound("estimatedMinDays.in=" + UPDATED_ESTIMATED_MIN_DAYS);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByEstimatedMinDaysIsNullOrNotNull() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where estimatedMinDays is not null
        defaultShippingMethodShouldBeFound("estimatedMinDays.specified=true");

        // Get all the shippingMethodList where estimatedMinDays is null
        defaultShippingMethodShouldNotBeFound("estimatedMinDays.specified=false");
    }

    @Test
    @Transactional
    void getAllShippingMethodsByEstimatedMinDaysIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where estimatedMinDays is greater than or equal to DEFAULT_ESTIMATED_MIN_DAYS
        defaultShippingMethodShouldBeFound("estimatedMinDays.greaterThanOrEqual=" + DEFAULT_ESTIMATED_MIN_DAYS);

        // Get all the shippingMethodList where estimatedMinDays is greater than or equal to UPDATED_ESTIMATED_MIN_DAYS
        defaultShippingMethodShouldNotBeFound("estimatedMinDays.greaterThanOrEqual=" + UPDATED_ESTIMATED_MIN_DAYS);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByEstimatedMinDaysIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where estimatedMinDays is less than or equal to DEFAULT_ESTIMATED_MIN_DAYS
        defaultShippingMethodShouldBeFound("estimatedMinDays.lessThanOrEqual=" + DEFAULT_ESTIMATED_MIN_DAYS);

        // Get all the shippingMethodList where estimatedMinDays is less than or equal to SMALLER_ESTIMATED_MIN_DAYS
        defaultShippingMethodShouldNotBeFound("estimatedMinDays.lessThanOrEqual=" + SMALLER_ESTIMATED_MIN_DAYS);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByEstimatedMinDaysIsLessThanSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where estimatedMinDays is less than DEFAULT_ESTIMATED_MIN_DAYS
        defaultShippingMethodShouldNotBeFound("estimatedMinDays.lessThan=" + DEFAULT_ESTIMATED_MIN_DAYS);

        // Get all the shippingMethodList where estimatedMinDays is less than UPDATED_ESTIMATED_MIN_DAYS
        defaultShippingMethodShouldBeFound("estimatedMinDays.lessThan=" + UPDATED_ESTIMATED_MIN_DAYS);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByEstimatedMinDaysIsGreaterThanSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where estimatedMinDays is greater than DEFAULT_ESTIMATED_MIN_DAYS
        defaultShippingMethodShouldNotBeFound("estimatedMinDays.greaterThan=" + DEFAULT_ESTIMATED_MIN_DAYS);

        // Get all the shippingMethodList where estimatedMinDays is greater than SMALLER_ESTIMATED_MIN_DAYS
        defaultShippingMethodShouldBeFound("estimatedMinDays.greaterThan=" + SMALLER_ESTIMATED_MIN_DAYS);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByEstimatedMaxDaysIsEqualToSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where estimatedMaxDays equals to DEFAULT_ESTIMATED_MAX_DAYS
        defaultShippingMethodShouldBeFound("estimatedMaxDays.equals=" + DEFAULT_ESTIMATED_MAX_DAYS);

        // Get all the shippingMethodList where estimatedMaxDays equals to UPDATED_ESTIMATED_MAX_DAYS
        defaultShippingMethodShouldNotBeFound("estimatedMaxDays.equals=" + UPDATED_ESTIMATED_MAX_DAYS);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByEstimatedMaxDaysIsInShouldWork() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where estimatedMaxDays in DEFAULT_ESTIMATED_MAX_DAYS or UPDATED_ESTIMATED_MAX_DAYS
        defaultShippingMethodShouldBeFound("estimatedMaxDays.in=" + DEFAULT_ESTIMATED_MAX_DAYS + "," + UPDATED_ESTIMATED_MAX_DAYS);

        // Get all the shippingMethodList where estimatedMaxDays equals to UPDATED_ESTIMATED_MAX_DAYS
        defaultShippingMethodShouldNotBeFound("estimatedMaxDays.in=" + UPDATED_ESTIMATED_MAX_DAYS);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByEstimatedMaxDaysIsNullOrNotNull() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where estimatedMaxDays is not null
        defaultShippingMethodShouldBeFound("estimatedMaxDays.specified=true");

        // Get all the shippingMethodList where estimatedMaxDays is null
        defaultShippingMethodShouldNotBeFound("estimatedMaxDays.specified=false");
    }

    @Test
    @Transactional
    void getAllShippingMethodsByEstimatedMaxDaysIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where estimatedMaxDays is greater than or equal to DEFAULT_ESTIMATED_MAX_DAYS
        defaultShippingMethodShouldBeFound("estimatedMaxDays.greaterThanOrEqual=" + DEFAULT_ESTIMATED_MAX_DAYS);

        // Get all the shippingMethodList where estimatedMaxDays is greater than or equal to UPDATED_ESTIMATED_MAX_DAYS
        defaultShippingMethodShouldNotBeFound("estimatedMaxDays.greaterThanOrEqual=" + UPDATED_ESTIMATED_MAX_DAYS);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByEstimatedMaxDaysIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where estimatedMaxDays is less than or equal to DEFAULT_ESTIMATED_MAX_DAYS
        defaultShippingMethodShouldBeFound("estimatedMaxDays.lessThanOrEqual=" + DEFAULT_ESTIMATED_MAX_DAYS);

        // Get all the shippingMethodList where estimatedMaxDays is less than or equal to SMALLER_ESTIMATED_MAX_DAYS
        defaultShippingMethodShouldNotBeFound("estimatedMaxDays.lessThanOrEqual=" + SMALLER_ESTIMATED_MAX_DAYS);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByEstimatedMaxDaysIsLessThanSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where estimatedMaxDays is less than DEFAULT_ESTIMATED_MAX_DAYS
        defaultShippingMethodShouldNotBeFound("estimatedMaxDays.lessThan=" + DEFAULT_ESTIMATED_MAX_DAYS);

        // Get all the shippingMethodList where estimatedMaxDays is less than UPDATED_ESTIMATED_MAX_DAYS
        defaultShippingMethodShouldBeFound("estimatedMaxDays.lessThan=" + UPDATED_ESTIMATED_MAX_DAYS);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByEstimatedMaxDaysIsGreaterThanSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where estimatedMaxDays is greater than DEFAULT_ESTIMATED_MAX_DAYS
        defaultShippingMethodShouldNotBeFound("estimatedMaxDays.greaterThan=" + DEFAULT_ESTIMATED_MAX_DAYS);

        // Get all the shippingMethodList where estimatedMaxDays is greater than SMALLER_ESTIMATED_MAX_DAYS
        defaultShippingMethodShouldBeFound("estimatedMaxDays.greaterThan=" + SMALLER_ESTIMATED_MAX_DAYS);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByIsDefaultIsEqualToSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where isDefault equals to DEFAULT_IS_DEFAULT
        defaultShippingMethodShouldBeFound("isDefault.equals=" + DEFAULT_IS_DEFAULT);

        // Get all the shippingMethodList where isDefault equals to UPDATED_IS_DEFAULT
        defaultShippingMethodShouldNotBeFound("isDefault.equals=" + UPDATED_IS_DEFAULT);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByIsDefaultIsInShouldWork() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where isDefault in DEFAULT_IS_DEFAULT or UPDATED_IS_DEFAULT
        defaultShippingMethodShouldBeFound("isDefault.in=" + DEFAULT_IS_DEFAULT + "," + UPDATED_IS_DEFAULT);

        // Get all the shippingMethodList where isDefault equals to UPDATED_IS_DEFAULT
        defaultShippingMethodShouldNotBeFound("isDefault.in=" + UPDATED_IS_DEFAULT);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByIsDefaultIsNullOrNotNull() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where isDefault is not null
        defaultShippingMethodShouldBeFound("isDefault.specified=true");

        // Get all the shippingMethodList where isDefault is null
        defaultShippingMethodShouldNotBeFound("isDefault.specified=false");
    }

    @Test
    @Transactional
    void getAllShippingMethodsByAvailableForCodIsEqualToSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where availableForCod equals to DEFAULT_AVAILABLE_FOR_COD
        defaultShippingMethodShouldBeFound("availableForCod.equals=" + DEFAULT_AVAILABLE_FOR_COD);

        // Get all the shippingMethodList where availableForCod equals to UPDATED_AVAILABLE_FOR_COD
        defaultShippingMethodShouldNotBeFound("availableForCod.equals=" + UPDATED_AVAILABLE_FOR_COD);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByAvailableForCodIsInShouldWork() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where availableForCod in DEFAULT_AVAILABLE_FOR_COD or UPDATED_AVAILABLE_FOR_COD
        defaultShippingMethodShouldBeFound("availableForCod.in=" + DEFAULT_AVAILABLE_FOR_COD + "," + UPDATED_AVAILABLE_FOR_COD);

        // Get all the shippingMethodList where availableForCod equals to UPDATED_AVAILABLE_FOR_COD
        defaultShippingMethodShouldNotBeFound("availableForCod.in=" + UPDATED_AVAILABLE_FOR_COD);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByAvailableForCodIsNullOrNotNull() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where availableForCod is not null
        defaultShippingMethodShouldBeFound("availableForCod.specified=true");

        // Get all the shippingMethodList where availableForCod is null
        defaultShippingMethodShouldNotBeFound("availableForCod.specified=false");
    }

    @Test
    @Transactional
    void getAllShippingMethodsByMaxWeightIsEqualToSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where maxWeight equals to DEFAULT_MAX_WEIGHT
        defaultShippingMethodShouldBeFound("maxWeight.equals=" + DEFAULT_MAX_WEIGHT);

        // Get all the shippingMethodList where maxWeight equals to UPDATED_MAX_WEIGHT
        defaultShippingMethodShouldNotBeFound("maxWeight.equals=" + UPDATED_MAX_WEIGHT);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByMaxWeightIsInShouldWork() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where maxWeight in DEFAULT_MAX_WEIGHT or UPDATED_MAX_WEIGHT
        defaultShippingMethodShouldBeFound("maxWeight.in=" + DEFAULT_MAX_WEIGHT + "," + UPDATED_MAX_WEIGHT);

        // Get all the shippingMethodList where maxWeight equals to UPDATED_MAX_WEIGHT
        defaultShippingMethodShouldNotBeFound("maxWeight.in=" + UPDATED_MAX_WEIGHT);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByMaxWeightIsNullOrNotNull() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where maxWeight is not null
        defaultShippingMethodShouldBeFound("maxWeight.specified=true");

        // Get all the shippingMethodList where maxWeight is null
        defaultShippingMethodShouldNotBeFound("maxWeight.specified=false");
    }

    @Test
    @Transactional
    void getAllShippingMethodsByMaxWeightIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where maxWeight is greater than or equal to DEFAULT_MAX_WEIGHT
        defaultShippingMethodShouldBeFound("maxWeight.greaterThanOrEqual=" + DEFAULT_MAX_WEIGHT);

        // Get all the shippingMethodList where maxWeight is greater than or equal to UPDATED_MAX_WEIGHT
        defaultShippingMethodShouldNotBeFound("maxWeight.greaterThanOrEqual=" + UPDATED_MAX_WEIGHT);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByMaxWeightIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where maxWeight is less than or equal to DEFAULT_MAX_WEIGHT
        defaultShippingMethodShouldBeFound("maxWeight.lessThanOrEqual=" + DEFAULT_MAX_WEIGHT);

        // Get all the shippingMethodList where maxWeight is less than or equal to SMALLER_MAX_WEIGHT
        defaultShippingMethodShouldNotBeFound("maxWeight.lessThanOrEqual=" + SMALLER_MAX_WEIGHT);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByMaxWeightIsLessThanSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where maxWeight is less than DEFAULT_MAX_WEIGHT
        defaultShippingMethodShouldNotBeFound("maxWeight.lessThan=" + DEFAULT_MAX_WEIGHT);

        // Get all the shippingMethodList where maxWeight is less than UPDATED_MAX_WEIGHT
        defaultShippingMethodShouldBeFound("maxWeight.lessThan=" + UPDATED_MAX_WEIGHT);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByMaxWeightIsGreaterThanSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where maxWeight is greater than DEFAULT_MAX_WEIGHT
        defaultShippingMethodShouldNotBeFound("maxWeight.greaterThan=" + DEFAULT_MAX_WEIGHT);

        // Get all the shippingMethodList where maxWeight is greater than SMALLER_MAX_WEIGHT
        defaultShippingMethodShouldBeFound("maxWeight.greaterThan=" + SMALLER_MAX_WEIGHT);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByMaxDimensionsIsEqualToSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where maxDimensions equals to DEFAULT_MAX_DIMENSIONS
        defaultShippingMethodShouldBeFound("maxDimensions.equals=" + DEFAULT_MAX_DIMENSIONS);

        // Get all the shippingMethodList where maxDimensions equals to UPDATED_MAX_DIMENSIONS
        defaultShippingMethodShouldNotBeFound("maxDimensions.equals=" + UPDATED_MAX_DIMENSIONS);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByMaxDimensionsIsInShouldWork() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where maxDimensions in DEFAULT_MAX_DIMENSIONS or UPDATED_MAX_DIMENSIONS
        defaultShippingMethodShouldBeFound("maxDimensions.in=" + DEFAULT_MAX_DIMENSIONS + "," + UPDATED_MAX_DIMENSIONS);

        // Get all the shippingMethodList where maxDimensions equals to UPDATED_MAX_DIMENSIONS
        defaultShippingMethodShouldNotBeFound("maxDimensions.in=" + UPDATED_MAX_DIMENSIONS);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByMaxDimensionsIsNullOrNotNull() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where maxDimensions is not null
        defaultShippingMethodShouldBeFound("maxDimensions.specified=true");

        // Get all the shippingMethodList where maxDimensions is null
        defaultShippingMethodShouldNotBeFound("maxDimensions.specified=false");
    }

    @Test
    @Transactional
    void getAllShippingMethodsByMaxDimensionsContainsSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where maxDimensions contains DEFAULT_MAX_DIMENSIONS
        defaultShippingMethodShouldBeFound("maxDimensions.contains=" + DEFAULT_MAX_DIMENSIONS);

        // Get all the shippingMethodList where maxDimensions contains UPDATED_MAX_DIMENSIONS
        defaultShippingMethodShouldNotBeFound("maxDimensions.contains=" + UPDATED_MAX_DIMENSIONS);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByMaxDimensionsNotContainsSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where maxDimensions does not contain DEFAULT_MAX_DIMENSIONS
        defaultShippingMethodShouldNotBeFound("maxDimensions.doesNotContain=" + DEFAULT_MAX_DIMENSIONS);

        // Get all the shippingMethodList where maxDimensions does not contain UPDATED_MAX_DIMENSIONS
        defaultShippingMethodShouldBeFound("maxDimensions.doesNotContain=" + UPDATED_MAX_DIMENSIONS);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByServiceLevelIsEqualToSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where serviceLevel equals to DEFAULT_SERVICE_LEVEL
        defaultShippingMethodShouldBeFound("serviceLevel.equals=" + DEFAULT_SERVICE_LEVEL);

        // Get all the shippingMethodList where serviceLevel equals to UPDATED_SERVICE_LEVEL
        defaultShippingMethodShouldNotBeFound("serviceLevel.equals=" + UPDATED_SERVICE_LEVEL);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByServiceLevelIsInShouldWork() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where serviceLevel in DEFAULT_SERVICE_LEVEL or UPDATED_SERVICE_LEVEL
        defaultShippingMethodShouldBeFound("serviceLevel.in=" + DEFAULT_SERVICE_LEVEL + "," + UPDATED_SERVICE_LEVEL);

        // Get all the shippingMethodList where serviceLevel equals to UPDATED_SERVICE_LEVEL
        defaultShippingMethodShouldNotBeFound("serviceLevel.in=" + UPDATED_SERVICE_LEVEL);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByServiceLevelIsNullOrNotNull() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where serviceLevel is not null
        defaultShippingMethodShouldBeFound("serviceLevel.specified=true");

        // Get all the shippingMethodList where serviceLevel is null
        defaultShippingMethodShouldNotBeFound("serviceLevel.specified=false");
    }

    @Test
    @Transactional
    void getAllShippingMethodsByCreatedAtIsEqualToSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where createdAt equals to DEFAULT_CREATED_AT
        defaultShippingMethodShouldBeFound("createdAt.equals=" + DEFAULT_CREATED_AT);

        // Get all the shippingMethodList where createdAt equals to UPDATED_CREATED_AT
        defaultShippingMethodShouldNotBeFound("createdAt.equals=" + UPDATED_CREATED_AT);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByCreatedAtIsInShouldWork() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where createdAt in DEFAULT_CREATED_AT or UPDATED_CREATED_AT
        defaultShippingMethodShouldBeFound("createdAt.in=" + DEFAULT_CREATED_AT + "," + UPDATED_CREATED_AT);

        // Get all the shippingMethodList where createdAt equals to UPDATED_CREATED_AT
        defaultShippingMethodShouldNotBeFound("createdAt.in=" + UPDATED_CREATED_AT);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByCreatedAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where createdAt is not null
        defaultShippingMethodShouldBeFound("createdAt.specified=true");

        // Get all the shippingMethodList where createdAt is null
        defaultShippingMethodShouldNotBeFound("createdAt.specified=false");
    }

    @Test
    @Transactional
    void getAllShippingMethodsByUpdatedAtIsEqualToSomething() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where updatedAt equals to DEFAULT_UPDATED_AT
        defaultShippingMethodShouldBeFound("updatedAt.equals=" + DEFAULT_UPDATED_AT);

        // Get all the shippingMethodList where updatedAt equals to UPDATED_UPDATED_AT
        defaultShippingMethodShouldNotBeFound("updatedAt.equals=" + UPDATED_UPDATED_AT);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByUpdatedAtIsInShouldWork() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where updatedAt in DEFAULT_UPDATED_AT or UPDATED_UPDATED_AT
        defaultShippingMethodShouldBeFound("updatedAt.in=" + DEFAULT_UPDATED_AT + "," + UPDATED_UPDATED_AT);

        // Get all the shippingMethodList where updatedAt equals to UPDATED_UPDATED_AT
        defaultShippingMethodShouldNotBeFound("updatedAt.in=" + UPDATED_UPDATED_AT);
    }

    @Test
    @Transactional
    void getAllShippingMethodsByUpdatedAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        // Get all the shippingMethodList where updatedAt is not null
        defaultShippingMethodShouldBeFound("updatedAt.specified=true");

        // Get all the shippingMethodList where updatedAt is null
        defaultShippingMethodShouldNotBeFound("updatedAt.specified=false");
    }

    @Test
    @Transactional
    void getAllShippingMethodsByRatesIsEqualToSomething() throws Exception {
        ShippingRate rates;
        if (TestUtil.findAll(em, ShippingRate.class).isEmpty()) {
            shippingMethodRepository.saveAndFlush(shippingMethod);
            rates = ShippingRateResourceIT.createEntity(em);
        } else {
            rates = TestUtil.findAll(em, ShippingRate.class).get(0);
        }
        em.persist(rates);
        em.flush();
        shippingMethod.addRates(rates);
        shippingMethodRepository.saveAndFlush(shippingMethod);
        Long ratesId = rates.getId();

        // Get all the shippingMethodList where rates equals to ratesId
        defaultShippingMethodShouldBeFound("ratesId.equals=" + ratesId);

        // Get all the shippingMethodList where rates equals to (ratesId + 1)
        defaultShippingMethodShouldNotBeFound("ratesId.equals=" + (ratesId + 1));
    }

    @Test
    @Transactional
    void getAllShippingMethodsByCountryIsEqualToSomething() throws Exception {
        Country country;
        if (TestUtil.findAll(em, Country.class).isEmpty()) {
            shippingMethodRepository.saveAndFlush(shippingMethod);
            country = CountryResourceIT.createEntity(em);
        } else {
            country = TestUtil.findAll(em, Country.class).get(0);
        }
        em.persist(country);
        em.flush();
        shippingMethod.setCountry(country);
        shippingMethodRepository.saveAndFlush(shippingMethod);
        Long countryId = country.getId();

        // Get all the shippingMethodList where country equals to countryId
        defaultShippingMethodShouldBeFound("countryId.equals=" + countryId);

        // Get all the shippingMethodList where country equals to (countryId + 1)
        defaultShippingMethodShouldNotBeFound("countryId.equals=" + (countryId + 1));
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultShippingMethodShouldBeFound(String filter) throws Exception {
        restShippingMethodMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(shippingMethod.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].carrier").value(hasItem(DEFAULT_CARRIER)))
            .andExpect(jsonPath("$.[*].deliveryTime").value(hasItem(DEFAULT_DELIVERY_TIME)))
            .andExpect(jsonPath("$.[*].trackingRequired").value(hasItem(DEFAULT_TRACKING_REQUIRED.booleanValue())))
            .andExpect(jsonPath("$.[*].signatureRequired").value(hasItem(DEFAULT_SIGNATURE_REQUIRED.booleanValue())))
            .andExpect(jsonPath("$.[*].insuranceAvailable").value(hasItem(DEFAULT_INSURANCE_AVAILABLE.booleanValue())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].sortOrder").value(hasItem(DEFAULT_SORT_ORDER)))
            .andExpect(jsonPath("$.[*].estimatedMinDays").value(hasItem(DEFAULT_ESTIMATED_MIN_DAYS)))
            .andExpect(jsonPath("$.[*].estimatedMaxDays").value(hasItem(DEFAULT_ESTIMATED_MAX_DAYS)))
            .andExpect(jsonPath("$.[*].isDefault").value(hasItem(DEFAULT_IS_DEFAULT.booleanValue())))
            .andExpect(jsonPath("$.[*].availableForCod").value(hasItem(DEFAULT_AVAILABLE_FOR_COD.booleanValue())))
            .andExpect(jsonPath("$.[*].maxWeight").value(hasItem(DEFAULT_MAX_WEIGHT.doubleValue())))
            .andExpect(jsonPath("$.[*].maxDimensions").value(hasItem(DEFAULT_MAX_DIMENSIONS)))
            .andExpect(jsonPath("$.[*].serviceLevel").value(hasItem(DEFAULT_SERVICE_LEVEL.toString())))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())))
            .andExpect(jsonPath("$.[*].updatedAt").value(hasItem(DEFAULT_UPDATED_AT.toString())));

        // Check, that the count call also returns 1
        restShippingMethodMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultShippingMethodShouldNotBeFound(String filter) throws Exception {
        restShippingMethodMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restShippingMethodMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingShippingMethod() throws Exception {
        // Get the shippingMethod
        restShippingMethodMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingShippingMethod() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        int databaseSizeBeforeUpdate = shippingMethodRepository.findAll().size();
        shippingMethodSearchRepository.save(shippingMethod);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shippingMethodSearchRepository.findAll());

        // Update the shippingMethod
        ShippingMethod updatedShippingMethod = shippingMethodRepository.findById(shippingMethod.getId()).get();
        // Disconnect from session so that the updates on updatedShippingMethod are not directly saved in db
        em.detach(updatedShippingMethod);
        updatedShippingMethod
            .name(UPDATED_NAME)
            .code(UPDATED_CODE)
            .description(UPDATED_DESCRIPTION)
            .carrier(UPDATED_CARRIER)
            .deliveryTime(UPDATED_DELIVERY_TIME)
            .trackingRequired(UPDATED_TRACKING_REQUIRED)
            .signatureRequired(UPDATED_SIGNATURE_REQUIRED)
            .insuranceAvailable(UPDATED_INSURANCE_AVAILABLE)
            .isActive(UPDATED_IS_ACTIVE)
            .sortOrder(UPDATED_SORT_ORDER)
            .estimatedMinDays(UPDATED_ESTIMATED_MIN_DAYS)
            .estimatedMaxDays(UPDATED_ESTIMATED_MAX_DAYS)
            .isDefault(UPDATED_IS_DEFAULT)
            .availableForCod(UPDATED_AVAILABLE_FOR_COD)
            .maxWeight(UPDATED_MAX_WEIGHT)
            .maxDimensions(UPDATED_MAX_DIMENSIONS)
            .serviceLevel(UPDATED_SERVICE_LEVEL)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT);
        ShippingMethodDTO shippingMethodDTO = shippingMethodMapper.toDto(updatedShippingMethod);

        restShippingMethodMockMvc
            .perform(
                put(ENTITY_API_URL_ID, shippingMethodDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(shippingMethodDTO))
            )
            .andExpect(status().isOk());

        // Validate the ShippingMethod in the database
        List<ShippingMethod> shippingMethodList = shippingMethodRepository.findAll();
        assertThat(shippingMethodList).hasSize(databaseSizeBeforeUpdate);
        ShippingMethod testShippingMethod = shippingMethodList.get(shippingMethodList.size() - 1);
        assertThat(testShippingMethod.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testShippingMethod.getCode()).isEqualTo(UPDATED_CODE);
        assertThat(testShippingMethod.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testShippingMethod.getCarrier()).isEqualTo(UPDATED_CARRIER);
        assertThat(testShippingMethod.getDeliveryTime()).isEqualTo(UPDATED_DELIVERY_TIME);
        assertThat(testShippingMethod.getTrackingRequired()).isEqualTo(UPDATED_TRACKING_REQUIRED);
        assertThat(testShippingMethod.getSignatureRequired()).isEqualTo(UPDATED_SIGNATURE_REQUIRED);
        assertThat(testShippingMethod.getInsuranceAvailable()).isEqualTo(UPDATED_INSURANCE_AVAILABLE);
        assertThat(testShippingMethod.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testShippingMethod.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
        assertThat(testShippingMethod.getEstimatedMinDays()).isEqualTo(UPDATED_ESTIMATED_MIN_DAYS);
        assertThat(testShippingMethod.getEstimatedMaxDays()).isEqualTo(UPDATED_ESTIMATED_MAX_DAYS);
        assertThat(testShippingMethod.getIsDefault()).isEqualTo(UPDATED_IS_DEFAULT);
        assertThat(testShippingMethod.getAvailableForCod()).isEqualTo(UPDATED_AVAILABLE_FOR_COD);
        assertThat(testShippingMethod.getMaxWeight()).isEqualTo(UPDATED_MAX_WEIGHT);
        assertThat(testShippingMethod.getMaxDimensions()).isEqualTo(UPDATED_MAX_DIMENSIONS);
        assertThat(testShippingMethod.getServiceLevel()).isEqualTo(UPDATED_SERVICE_LEVEL);
        assertThat(testShippingMethod.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
        assertThat(testShippingMethod.getUpdatedAt()).isEqualTo(UPDATED_UPDATED_AT);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(shippingMethodSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<ShippingMethod> shippingMethodSearchList = IterableUtils.toList(shippingMethodSearchRepository.findAll());
                ShippingMethod testShippingMethodSearch = shippingMethodSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testShippingMethodSearch.getName()).isEqualTo(UPDATED_NAME);
                assertThat(testShippingMethodSearch.getCode()).isEqualTo(UPDATED_CODE);
                assertThat(testShippingMethodSearch.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
                assertThat(testShippingMethodSearch.getCarrier()).isEqualTo(UPDATED_CARRIER);
                assertThat(testShippingMethodSearch.getDeliveryTime()).isEqualTo(UPDATED_DELIVERY_TIME);
                assertThat(testShippingMethodSearch.getTrackingRequired()).isEqualTo(UPDATED_TRACKING_REQUIRED);
                assertThat(testShippingMethodSearch.getSignatureRequired()).isEqualTo(UPDATED_SIGNATURE_REQUIRED);
                assertThat(testShippingMethodSearch.getInsuranceAvailable()).isEqualTo(UPDATED_INSURANCE_AVAILABLE);
                assertThat(testShippingMethodSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testShippingMethodSearch.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
                assertThat(testShippingMethodSearch.getEstimatedMinDays()).isEqualTo(UPDATED_ESTIMATED_MIN_DAYS);
                assertThat(testShippingMethodSearch.getEstimatedMaxDays()).isEqualTo(UPDATED_ESTIMATED_MAX_DAYS);
                assertThat(testShippingMethodSearch.getIsDefault()).isEqualTo(UPDATED_IS_DEFAULT);
                assertThat(testShippingMethodSearch.getAvailableForCod()).isEqualTo(UPDATED_AVAILABLE_FOR_COD);
                assertThat(testShippingMethodSearch.getMaxWeight()).isEqualTo(UPDATED_MAX_WEIGHT);
                assertThat(testShippingMethodSearch.getMaxDimensions()).isEqualTo(UPDATED_MAX_DIMENSIONS);
                assertThat(testShippingMethodSearch.getServiceLevel()).isEqualTo(UPDATED_SERVICE_LEVEL);
                assertThat(testShippingMethodSearch.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
                assertThat(testShippingMethodSearch.getUpdatedAt()).isEqualTo(UPDATED_UPDATED_AT);
            });
    }

    @Test
    @Transactional
    void putNonExistingShippingMethod() throws Exception {
        int databaseSizeBeforeUpdate = shippingMethodRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shippingMethodSearchRepository.findAll());
        shippingMethod.setId(count.incrementAndGet());

        // Create the ShippingMethod
        ShippingMethodDTO shippingMethodDTO = shippingMethodMapper.toDto(shippingMethod);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restShippingMethodMockMvc
            .perform(
                put(ENTITY_API_URL_ID, shippingMethodDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(shippingMethodDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ShippingMethod in the database
        List<ShippingMethod> shippingMethodList = shippingMethodRepository.findAll();
        assertThat(shippingMethodList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shippingMethodSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchShippingMethod() throws Exception {
        int databaseSizeBeforeUpdate = shippingMethodRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shippingMethodSearchRepository.findAll());
        shippingMethod.setId(count.incrementAndGet());

        // Create the ShippingMethod
        ShippingMethodDTO shippingMethodDTO = shippingMethodMapper.toDto(shippingMethod);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restShippingMethodMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(shippingMethodDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ShippingMethod in the database
        List<ShippingMethod> shippingMethodList = shippingMethodRepository.findAll();
        assertThat(shippingMethodList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shippingMethodSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamShippingMethod() throws Exception {
        int databaseSizeBeforeUpdate = shippingMethodRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shippingMethodSearchRepository.findAll());
        shippingMethod.setId(count.incrementAndGet());

        // Create the ShippingMethod
        ShippingMethodDTO shippingMethodDTO = shippingMethodMapper.toDto(shippingMethod);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restShippingMethodMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(shippingMethodDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the ShippingMethod in the database
        List<ShippingMethod> shippingMethodList = shippingMethodRepository.findAll();
        assertThat(shippingMethodList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shippingMethodSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateShippingMethodWithPatch() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        int databaseSizeBeforeUpdate = shippingMethodRepository.findAll().size();

        // Update the shippingMethod using partial update
        ShippingMethod partialUpdatedShippingMethod = new ShippingMethod();
        partialUpdatedShippingMethod.setId(shippingMethod.getId());

        partialUpdatedShippingMethod
            .name(UPDATED_NAME)
            .trackingRequired(UPDATED_TRACKING_REQUIRED)
            .signatureRequired(UPDATED_SIGNATURE_REQUIRED)
            .insuranceAvailable(UPDATED_INSURANCE_AVAILABLE)
            .isActive(UPDATED_IS_ACTIVE)
            .sortOrder(UPDATED_SORT_ORDER)
            .estimatedMinDays(UPDATED_ESTIMATED_MIN_DAYS)
            .isDefault(UPDATED_IS_DEFAULT)
            .availableForCod(UPDATED_AVAILABLE_FOR_COD)
            .serviceLevel(UPDATED_SERVICE_LEVEL);

        restShippingMethodMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedShippingMethod.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedShippingMethod))
            )
            .andExpect(status().isOk());

        // Validate the ShippingMethod in the database
        List<ShippingMethod> shippingMethodList = shippingMethodRepository.findAll();
        assertThat(shippingMethodList).hasSize(databaseSizeBeforeUpdate);
        ShippingMethod testShippingMethod = shippingMethodList.get(shippingMethodList.size() - 1);
        assertThat(testShippingMethod.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testShippingMethod.getCode()).isEqualTo(DEFAULT_CODE);
        assertThat(testShippingMethod.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testShippingMethod.getCarrier()).isEqualTo(DEFAULT_CARRIER);
        assertThat(testShippingMethod.getDeliveryTime()).isEqualTo(DEFAULT_DELIVERY_TIME);
        assertThat(testShippingMethod.getTrackingRequired()).isEqualTo(UPDATED_TRACKING_REQUIRED);
        assertThat(testShippingMethod.getSignatureRequired()).isEqualTo(UPDATED_SIGNATURE_REQUIRED);
        assertThat(testShippingMethod.getInsuranceAvailable()).isEqualTo(UPDATED_INSURANCE_AVAILABLE);
        assertThat(testShippingMethod.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testShippingMethod.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
        assertThat(testShippingMethod.getEstimatedMinDays()).isEqualTo(UPDATED_ESTIMATED_MIN_DAYS);
        assertThat(testShippingMethod.getEstimatedMaxDays()).isEqualTo(DEFAULT_ESTIMATED_MAX_DAYS);
        assertThat(testShippingMethod.getIsDefault()).isEqualTo(UPDATED_IS_DEFAULT);
        assertThat(testShippingMethod.getAvailableForCod()).isEqualTo(UPDATED_AVAILABLE_FOR_COD);
        assertThat(testShippingMethod.getMaxWeight()).isEqualTo(DEFAULT_MAX_WEIGHT);
        assertThat(testShippingMethod.getMaxDimensions()).isEqualTo(DEFAULT_MAX_DIMENSIONS);
        assertThat(testShippingMethod.getServiceLevel()).isEqualTo(UPDATED_SERVICE_LEVEL);
        assertThat(testShippingMethod.getCreatedAt()).isEqualTo(DEFAULT_CREATED_AT);
        assertThat(testShippingMethod.getUpdatedAt()).isEqualTo(DEFAULT_UPDATED_AT);
    }

    @Test
    @Transactional
    void fullUpdateShippingMethodWithPatch() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);

        int databaseSizeBeforeUpdate = shippingMethodRepository.findAll().size();

        // Update the shippingMethod using partial update
        ShippingMethod partialUpdatedShippingMethod = new ShippingMethod();
        partialUpdatedShippingMethod.setId(shippingMethod.getId());

        partialUpdatedShippingMethod
            .name(UPDATED_NAME)
            .code(UPDATED_CODE)
            .description(UPDATED_DESCRIPTION)
            .carrier(UPDATED_CARRIER)
            .deliveryTime(UPDATED_DELIVERY_TIME)
            .trackingRequired(UPDATED_TRACKING_REQUIRED)
            .signatureRequired(UPDATED_SIGNATURE_REQUIRED)
            .insuranceAvailable(UPDATED_INSURANCE_AVAILABLE)
            .isActive(UPDATED_IS_ACTIVE)
            .sortOrder(UPDATED_SORT_ORDER)
            .estimatedMinDays(UPDATED_ESTIMATED_MIN_DAYS)
            .estimatedMaxDays(UPDATED_ESTIMATED_MAX_DAYS)
            .isDefault(UPDATED_IS_DEFAULT)
            .availableForCod(UPDATED_AVAILABLE_FOR_COD)
            .maxWeight(UPDATED_MAX_WEIGHT)
            .maxDimensions(UPDATED_MAX_DIMENSIONS)
            .serviceLevel(UPDATED_SERVICE_LEVEL)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT);

        restShippingMethodMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedShippingMethod.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedShippingMethod))
            )
            .andExpect(status().isOk());

        // Validate the ShippingMethod in the database
        List<ShippingMethod> shippingMethodList = shippingMethodRepository.findAll();
        assertThat(shippingMethodList).hasSize(databaseSizeBeforeUpdate);
        ShippingMethod testShippingMethod = shippingMethodList.get(shippingMethodList.size() - 1);
        assertThat(testShippingMethod.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testShippingMethod.getCode()).isEqualTo(UPDATED_CODE);
        assertThat(testShippingMethod.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testShippingMethod.getCarrier()).isEqualTo(UPDATED_CARRIER);
        assertThat(testShippingMethod.getDeliveryTime()).isEqualTo(UPDATED_DELIVERY_TIME);
        assertThat(testShippingMethod.getTrackingRequired()).isEqualTo(UPDATED_TRACKING_REQUIRED);
        assertThat(testShippingMethod.getSignatureRequired()).isEqualTo(UPDATED_SIGNATURE_REQUIRED);
        assertThat(testShippingMethod.getInsuranceAvailable()).isEqualTo(UPDATED_INSURANCE_AVAILABLE);
        assertThat(testShippingMethod.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testShippingMethod.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
        assertThat(testShippingMethod.getEstimatedMinDays()).isEqualTo(UPDATED_ESTIMATED_MIN_DAYS);
        assertThat(testShippingMethod.getEstimatedMaxDays()).isEqualTo(UPDATED_ESTIMATED_MAX_DAYS);
        assertThat(testShippingMethod.getIsDefault()).isEqualTo(UPDATED_IS_DEFAULT);
        assertThat(testShippingMethod.getAvailableForCod()).isEqualTo(UPDATED_AVAILABLE_FOR_COD);
        assertThat(testShippingMethod.getMaxWeight()).isEqualTo(UPDATED_MAX_WEIGHT);
        assertThat(testShippingMethod.getMaxDimensions()).isEqualTo(UPDATED_MAX_DIMENSIONS);
        assertThat(testShippingMethod.getServiceLevel()).isEqualTo(UPDATED_SERVICE_LEVEL);
        assertThat(testShippingMethod.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
        assertThat(testShippingMethod.getUpdatedAt()).isEqualTo(UPDATED_UPDATED_AT);
    }

    @Test
    @Transactional
    void patchNonExistingShippingMethod() throws Exception {
        int databaseSizeBeforeUpdate = shippingMethodRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shippingMethodSearchRepository.findAll());
        shippingMethod.setId(count.incrementAndGet());

        // Create the ShippingMethod
        ShippingMethodDTO shippingMethodDTO = shippingMethodMapper.toDto(shippingMethod);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restShippingMethodMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, shippingMethodDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(shippingMethodDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ShippingMethod in the database
        List<ShippingMethod> shippingMethodList = shippingMethodRepository.findAll();
        assertThat(shippingMethodList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shippingMethodSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchShippingMethod() throws Exception {
        int databaseSizeBeforeUpdate = shippingMethodRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shippingMethodSearchRepository.findAll());
        shippingMethod.setId(count.incrementAndGet());

        // Create the ShippingMethod
        ShippingMethodDTO shippingMethodDTO = shippingMethodMapper.toDto(shippingMethod);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restShippingMethodMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(shippingMethodDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ShippingMethod in the database
        List<ShippingMethod> shippingMethodList = shippingMethodRepository.findAll();
        assertThat(shippingMethodList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shippingMethodSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamShippingMethod() throws Exception {
        int databaseSizeBeforeUpdate = shippingMethodRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shippingMethodSearchRepository.findAll());
        shippingMethod.setId(count.incrementAndGet());

        // Create the ShippingMethod
        ShippingMethodDTO shippingMethodDTO = shippingMethodMapper.toDto(shippingMethod);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restShippingMethodMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(shippingMethodDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the ShippingMethod in the database
        List<ShippingMethod> shippingMethodList = shippingMethodRepository.findAll();
        assertThat(shippingMethodList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shippingMethodSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteShippingMethod() throws Exception {
        // Initialize the database
        shippingMethodRepository.saveAndFlush(shippingMethod);
        shippingMethodRepository.save(shippingMethod);
        shippingMethodSearchRepository.save(shippingMethod);

        int databaseSizeBeforeDelete = shippingMethodRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shippingMethodSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the shippingMethod
        restShippingMethodMockMvc
            .perform(delete(ENTITY_API_URL_ID, shippingMethod.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<ShippingMethod> shippingMethodList = shippingMethodRepository.findAll();
        assertThat(shippingMethodList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shippingMethodSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchShippingMethod() throws Exception {
        // Initialize the database
        shippingMethod = shippingMethodRepository.saveAndFlush(shippingMethod);
        shippingMethodSearchRepository.save(shippingMethod);

        // Search the shippingMethod
        restShippingMethodMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + shippingMethod.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(shippingMethod.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].carrier").value(hasItem(DEFAULT_CARRIER)))
            .andExpect(jsonPath("$.[*].deliveryTime").value(hasItem(DEFAULT_DELIVERY_TIME)))
            .andExpect(jsonPath("$.[*].trackingRequired").value(hasItem(DEFAULT_TRACKING_REQUIRED.booleanValue())))
            .andExpect(jsonPath("$.[*].signatureRequired").value(hasItem(DEFAULT_SIGNATURE_REQUIRED.booleanValue())))
            .andExpect(jsonPath("$.[*].insuranceAvailable").value(hasItem(DEFAULT_INSURANCE_AVAILABLE.booleanValue())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].sortOrder").value(hasItem(DEFAULT_SORT_ORDER)))
            .andExpect(jsonPath("$.[*].estimatedMinDays").value(hasItem(DEFAULT_ESTIMATED_MIN_DAYS)))
            .andExpect(jsonPath("$.[*].estimatedMaxDays").value(hasItem(DEFAULT_ESTIMATED_MAX_DAYS)))
            .andExpect(jsonPath("$.[*].isDefault").value(hasItem(DEFAULT_IS_DEFAULT.booleanValue())))
            .andExpect(jsonPath("$.[*].availableForCod").value(hasItem(DEFAULT_AVAILABLE_FOR_COD.booleanValue())))
            .andExpect(jsonPath("$.[*].maxWeight").value(hasItem(DEFAULT_MAX_WEIGHT.doubleValue())))
            .andExpect(jsonPath("$.[*].maxDimensions").value(hasItem(DEFAULT_MAX_DIMENSIONS)))
            .andExpect(jsonPath("$.[*].serviceLevel").value(hasItem(DEFAULT_SERVICE_LEVEL.toString())))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())))
            .andExpect(jsonPath("$.[*].updatedAt").value(hasItem(DEFAULT_UPDATED_AT.toString())));
    }
}
