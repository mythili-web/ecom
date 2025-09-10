package com.ecom.web.rest;

import static com.ecom.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.City;
import com.ecom.domain.Country;
import com.ecom.domain.Product;
import com.ecom.domain.ProductAvailability;
import com.ecom.domain.ProductVariant;
import com.ecom.domain.State;
import com.ecom.domain.User;
import com.ecom.repository.ProductAvailabilityRepository;
import com.ecom.repository.search.ProductAvailabilitySearchRepository;
import com.ecom.service.criteria.ProductAvailabilityCriteria;
import com.ecom.service.dto.ProductAvailabilityDTO;
import com.ecom.service.mapper.ProductAvailabilityMapper;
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
 * Integration tests for the {@link ProductAvailabilityResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ProductAvailabilityResourceIT {

    private static final Boolean DEFAULT_IS_AVAILABLE = false;
    private static final Boolean UPDATED_IS_AVAILABLE = true;

    private static final Instant DEFAULT_AVAILABLE_FROM_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_AVAILABLE_FROM_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_AVAILABLE_TO_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_AVAILABLE_TO_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Boolean DEFAULT_IS_SHIPPING_ALLOWED = false;
    private static final Boolean UPDATED_IS_SHIPPING_ALLOWED = true;

    private static final Boolean DEFAULT_IS_COD_ALLOWED = false;
    private static final Boolean UPDATED_IS_COD_ALLOWED = true;

    private static final Integer DEFAULT_DELIVERY_TIME = 1;
    private static final Integer UPDATED_DELIVERY_TIME = 2;
    private static final Integer SMALLER_DELIVERY_TIME = 1 - 1;

    private static final BigDecimal DEFAULT_SHIPPING_COST = new BigDecimal(0);
    private static final BigDecimal UPDATED_SHIPPING_COST = new BigDecimal(1);
    private static final BigDecimal SMALLER_SHIPPING_COST = new BigDecimal(0 - 1);

    private static final BigDecimal DEFAULT_FREE_SHIPPING_THRESHOLD = new BigDecimal(0);
    private static final BigDecimal UPDATED_FREE_SHIPPING_THRESHOLD = new BigDecimal(1);
    private static final BigDecimal SMALLER_FREE_SHIPPING_THRESHOLD = new BigDecimal(0 - 1);

    private static final Double DEFAULT_TAX_RATE = 0D;
    private static final Double UPDATED_TAX_RATE = 1D;
    private static final Double SMALLER_TAX_RATE = 0D - 1D;

    private static final Double DEFAULT_CUSTOM_DUTY = 0D;
    private static final Double UPDATED_CUSTOM_DUTY = 1D;
    private static final Double SMALLER_CUSTOM_DUTY = 0D - 1D;

    private static final String DEFAULT_IMPORT_RESTRICTIONS = "AAAAAAAAAA";
    private static final String UPDATED_IMPORT_RESTRICTIONS = "BBBBBBBBBB";

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_MODIFIED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_MODIFIED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/product-availabilities";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/product-availabilities";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ProductAvailabilityRepository productAvailabilityRepository;

    @Autowired
    private ProductAvailabilityMapper productAvailabilityMapper;

    @Autowired
    private ProductAvailabilitySearchRepository productAvailabilitySearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restProductAvailabilityMockMvc;

    private ProductAvailability productAvailability;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ProductAvailability createEntity(EntityManager em) {
        ProductAvailability productAvailability = new ProductAvailability()
            .isAvailable(DEFAULT_IS_AVAILABLE)
            .availableFromDate(DEFAULT_AVAILABLE_FROM_DATE)
            .availableToDate(DEFAULT_AVAILABLE_TO_DATE)
            .isShippingAllowed(DEFAULT_IS_SHIPPING_ALLOWED)
            .isCodAllowed(DEFAULT_IS_COD_ALLOWED)
            .deliveryTime(DEFAULT_DELIVERY_TIME)
            .shippingCost(DEFAULT_SHIPPING_COST)
            .freeShippingThreshold(DEFAULT_FREE_SHIPPING_THRESHOLD)
            .taxRate(DEFAULT_TAX_RATE)
            .customDuty(DEFAULT_CUSTOM_DUTY)
            .importRestrictions(DEFAULT_IMPORT_RESTRICTIONS)
            .createdDate(DEFAULT_CREATED_DATE)
            .modifiedDate(DEFAULT_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        productAvailability.setCreatedBy(user);
        return productAvailability;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ProductAvailability createUpdatedEntity(EntityManager em) {
        ProductAvailability productAvailability = new ProductAvailability()
            .isAvailable(UPDATED_IS_AVAILABLE)
            .availableFromDate(UPDATED_AVAILABLE_FROM_DATE)
            .availableToDate(UPDATED_AVAILABLE_TO_DATE)
            .isShippingAllowed(UPDATED_IS_SHIPPING_ALLOWED)
            .isCodAllowed(UPDATED_IS_COD_ALLOWED)
            .deliveryTime(UPDATED_DELIVERY_TIME)
            .shippingCost(UPDATED_SHIPPING_COST)
            .freeShippingThreshold(UPDATED_FREE_SHIPPING_THRESHOLD)
            .taxRate(UPDATED_TAX_RATE)
            .customDuty(UPDATED_CUSTOM_DUTY)
            .importRestrictions(UPDATED_IMPORT_RESTRICTIONS)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        productAvailability.setCreatedBy(user);
        return productAvailability;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        productAvailabilitySearchRepository.deleteAll();
        assertThat(productAvailabilitySearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        productAvailability = createEntity(em);
    }

    @Test
    @Transactional
    void createProductAvailability() throws Exception {
        int databaseSizeBeforeCreate = productAvailabilityRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productAvailabilitySearchRepository.findAll());
        // Create the ProductAvailability
        ProductAvailabilityDTO productAvailabilityDTO = productAvailabilityMapper.toDto(productAvailability);
        restProductAvailabilityMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productAvailabilityDTO))
            )
            .andExpect(status().isCreated());

        // Validate the ProductAvailability in the database
        List<ProductAvailability> productAvailabilityList = productAvailabilityRepository.findAll();
        assertThat(productAvailabilityList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(productAvailabilitySearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        ProductAvailability testProductAvailability = productAvailabilityList.get(productAvailabilityList.size() - 1);
        assertThat(testProductAvailability.getIsAvailable()).isEqualTo(DEFAULT_IS_AVAILABLE);
        assertThat(testProductAvailability.getAvailableFromDate()).isEqualTo(DEFAULT_AVAILABLE_FROM_DATE);
        assertThat(testProductAvailability.getAvailableToDate()).isEqualTo(DEFAULT_AVAILABLE_TO_DATE);
        assertThat(testProductAvailability.getIsShippingAllowed()).isEqualTo(DEFAULT_IS_SHIPPING_ALLOWED);
        assertThat(testProductAvailability.getIsCodAllowed()).isEqualTo(DEFAULT_IS_COD_ALLOWED);
        assertThat(testProductAvailability.getDeliveryTime()).isEqualTo(DEFAULT_DELIVERY_TIME);
        assertThat(testProductAvailability.getShippingCost()).isEqualByComparingTo(DEFAULT_SHIPPING_COST);
        assertThat(testProductAvailability.getFreeShippingThreshold()).isEqualByComparingTo(DEFAULT_FREE_SHIPPING_THRESHOLD);
        assertThat(testProductAvailability.getTaxRate()).isEqualTo(DEFAULT_TAX_RATE);
        assertThat(testProductAvailability.getCustomDuty()).isEqualTo(DEFAULT_CUSTOM_DUTY);
        assertThat(testProductAvailability.getImportRestrictions()).isEqualTo(DEFAULT_IMPORT_RESTRICTIONS);
        assertThat(testProductAvailability.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testProductAvailability.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void createProductAvailabilityWithExistingId() throws Exception {
        // Create the ProductAvailability with an existing ID
        productAvailability.setId(1L);
        ProductAvailabilityDTO productAvailabilityDTO = productAvailabilityMapper.toDto(productAvailability);

        int databaseSizeBeforeCreate = productAvailabilityRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productAvailabilitySearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restProductAvailabilityMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productAvailabilityDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductAvailability in the database
        List<ProductAvailability> productAvailabilityList = productAvailabilityRepository.findAll();
        assertThat(productAvailabilityList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productAvailabilitySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsAvailableIsRequired() throws Exception {
        int databaseSizeBeforeTest = productAvailabilityRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productAvailabilitySearchRepository.findAll());
        // set the field null
        productAvailability.setIsAvailable(null);

        // Create the ProductAvailability, which fails.
        ProductAvailabilityDTO productAvailabilityDTO = productAvailabilityMapper.toDto(productAvailability);

        restProductAvailabilityMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productAvailabilityDTO))
            )
            .andExpect(status().isBadRequest());

        List<ProductAvailability> productAvailabilityList = productAvailabilityRepository.findAll();
        assertThat(productAvailabilityList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productAvailabilitySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = productAvailabilityRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productAvailabilitySearchRepository.findAll());
        // set the field null
        productAvailability.setCreatedDate(null);

        // Create the ProductAvailability, which fails.
        ProductAvailabilityDTO productAvailabilityDTO = productAvailabilityMapper.toDto(productAvailability);

        restProductAvailabilityMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productAvailabilityDTO))
            )
            .andExpect(status().isBadRequest());

        List<ProductAvailability> productAvailabilityList = productAvailabilityRepository.findAll();
        assertThat(productAvailabilityList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productAvailabilitySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllProductAvailabilities() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList
        restProductAvailabilityMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(productAvailability.getId().intValue())))
            .andExpect(jsonPath("$.[*].isAvailable").value(hasItem(DEFAULT_IS_AVAILABLE.booleanValue())))
            .andExpect(jsonPath("$.[*].availableFromDate").value(hasItem(DEFAULT_AVAILABLE_FROM_DATE.toString())))
            .andExpect(jsonPath("$.[*].availableToDate").value(hasItem(DEFAULT_AVAILABLE_TO_DATE.toString())))
            .andExpect(jsonPath("$.[*].isShippingAllowed").value(hasItem(DEFAULT_IS_SHIPPING_ALLOWED.booleanValue())))
            .andExpect(jsonPath("$.[*].isCodAllowed").value(hasItem(DEFAULT_IS_COD_ALLOWED.booleanValue())))
            .andExpect(jsonPath("$.[*].deliveryTime").value(hasItem(DEFAULT_DELIVERY_TIME)))
            .andExpect(jsonPath("$.[*].shippingCost").value(hasItem(sameNumber(DEFAULT_SHIPPING_COST))))
            .andExpect(jsonPath("$.[*].freeShippingThreshold").value(hasItem(sameNumber(DEFAULT_FREE_SHIPPING_THRESHOLD))))
            .andExpect(jsonPath("$.[*].taxRate").value(hasItem(DEFAULT_TAX_RATE.doubleValue())))
            .andExpect(jsonPath("$.[*].customDuty").value(hasItem(DEFAULT_CUSTOM_DUTY.doubleValue())))
            .andExpect(jsonPath("$.[*].importRestrictions").value(hasItem(DEFAULT_IMPORT_RESTRICTIONS)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }

    @Test
    @Transactional
    void getProductAvailability() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get the productAvailability
        restProductAvailabilityMockMvc
            .perform(get(ENTITY_API_URL_ID, productAvailability.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(productAvailability.getId().intValue()))
            .andExpect(jsonPath("$.isAvailable").value(DEFAULT_IS_AVAILABLE.booleanValue()))
            .andExpect(jsonPath("$.availableFromDate").value(DEFAULT_AVAILABLE_FROM_DATE.toString()))
            .andExpect(jsonPath("$.availableToDate").value(DEFAULT_AVAILABLE_TO_DATE.toString()))
            .andExpect(jsonPath("$.isShippingAllowed").value(DEFAULT_IS_SHIPPING_ALLOWED.booleanValue()))
            .andExpect(jsonPath("$.isCodAllowed").value(DEFAULT_IS_COD_ALLOWED.booleanValue()))
            .andExpect(jsonPath("$.deliveryTime").value(DEFAULT_DELIVERY_TIME))
            .andExpect(jsonPath("$.shippingCost").value(sameNumber(DEFAULT_SHIPPING_COST)))
            .andExpect(jsonPath("$.freeShippingThreshold").value(sameNumber(DEFAULT_FREE_SHIPPING_THRESHOLD)))
            .andExpect(jsonPath("$.taxRate").value(DEFAULT_TAX_RATE.doubleValue()))
            .andExpect(jsonPath("$.customDuty").value(DEFAULT_CUSTOM_DUTY.doubleValue()))
            .andExpect(jsonPath("$.importRestrictions").value(DEFAULT_IMPORT_RESTRICTIONS))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.modifiedDate").value(DEFAULT_MODIFIED_DATE.toString()));
    }

    @Test
    @Transactional
    void getProductAvailabilitiesByIdFiltering() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        Long id = productAvailability.getId();

        defaultProductAvailabilityShouldBeFound("id.equals=" + id);
        defaultProductAvailabilityShouldNotBeFound("id.notEquals=" + id);

        defaultProductAvailabilityShouldBeFound("id.greaterThanOrEqual=" + id);
        defaultProductAvailabilityShouldNotBeFound("id.greaterThan=" + id);

        defaultProductAvailabilityShouldBeFound("id.lessThanOrEqual=" + id);
        defaultProductAvailabilityShouldNotBeFound("id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByIsAvailableIsEqualToSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where isAvailable equals to DEFAULT_IS_AVAILABLE
        defaultProductAvailabilityShouldBeFound("isAvailable.equals=" + DEFAULT_IS_AVAILABLE);

        // Get all the productAvailabilityList where isAvailable equals to UPDATED_IS_AVAILABLE
        defaultProductAvailabilityShouldNotBeFound("isAvailable.equals=" + UPDATED_IS_AVAILABLE);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByIsAvailableIsInShouldWork() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where isAvailable in DEFAULT_IS_AVAILABLE or UPDATED_IS_AVAILABLE
        defaultProductAvailabilityShouldBeFound("isAvailable.in=" + DEFAULT_IS_AVAILABLE + "," + UPDATED_IS_AVAILABLE);

        // Get all the productAvailabilityList where isAvailable equals to UPDATED_IS_AVAILABLE
        defaultProductAvailabilityShouldNotBeFound("isAvailable.in=" + UPDATED_IS_AVAILABLE);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByIsAvailableIsNullOrNotNull() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where isAvailable is not null
        defaultProductAvailabilityShouldBeFound("isAvailable.specified=true");

        // Get all the productAvailabilityList where isAvailable is null
        defaultProductAvailabilityShouldNotBeFound("isAvailable.specified=false");
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByAvailableFromDateIsEqualToSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where availableFromDate equals to DEFAULT_AVAILABLE_FROM_DATE
        defaultProductAvailabilityShouldBeFound("availableFromDate.equals=" + DEFAULT_AVAILABLE_FROM_DATE);

        // Get all the productAvailabilityList where availableFromDate equals to UPDATED_AVAILABLE_FROM_DATE
        defaultProductAvailabilityShouldNotBeFound("availableFromDate.equals=" + UPDATED_AVAILABLE_FROM_DATE);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByAvailableFromDateIsInShouldWork() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where availableFromDate in DEFAULT_AVAILABLE_FROM_DATE or UPDATED_AVAILABLE_FROM_DATE
        defaultProductAvailabilityShouldBeFound("availableFromDate.in=" + DEFAULT_AVAILABLE_FROM_DATE + "," + UPDATED_AVAILABLE_FROM_DATE);

        // Get all the productAvailabilityList where availableFromDate equals to UPDATED_AVAILABLE_FROM_DATE
        defaultProductAvailabilityShouldNotBeFound("availableFromDate.in=" + UPDATED_AVAILABLE_FROM_DATE);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByAvailableFromDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where availableFromDate is not null
        defaultProductAvailabilityShouldBeFound("availableFromDate.specified=true");

        // Get all the productAvailabilityList where availableFromDate is null
        defaultProductAvailabilityShouldNotBeFound("availableFromDate.specified=false");
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByAvailableToDateIsEqualToSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where availableToDate equals to DEFAULT_AVAILABLE_TO_DATE
        defaultProductAvailabilityShouldBeFound("availableToDate.equals=" + DEFAULT_AVAILABLE_TO_DATE);

        // Get all the productAvailabilityList where availableToDate equals to UPDATED_AVAILABLE_TO_DATE
        defaultProductAvailabilityShouldNotBeFound("availableToDate.equals=" + UPDATED_AVAILABLE_TO_DATE);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByAvailableToDateIsInShouldWork() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where availableToDate in DEFAULT_AVAILABLE_TO_DATE or UPDATED_AVAILABLE_TO_DATE
        defaultProductAvailabilityShouldBeFound("availableToDate.in=" + DEFAULT_AVAILABLE_TO_DATE + "," + UPDATED_AVAILABLE_TO_DATE);

        // Get all the productAvailabilityList where availableToDate equals to UPDATED_AVAILABLE_TO_DATE
        defaultProductAvailabilityShouldNotBeFound("availableToDate.in=" + UPDATED_AVAILABLE_TO_DATE);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByAvailableToDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where availableToDate is not null
        defaultProductAvailabilityShouldBeFound("availableToDate.specified=true");

        // Get all the productAvailabilityList where availableToDate is null
        defaultProductAvailabilityShouldNotBeFound("availableToDate.specified=false");
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByIsShippingAllowedIsEqualToSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where isShippingAllowed equals to DEFAULT_IS_SHIPPING_ALLOWED
        defaultProductAvailabilityShouldBeFound("isShippingAllowed.equals=" + DEFAULT_IS_SHIPPING_ALLOWED);

        // Get all the productAvailabilityList where isShippingAllowed equals to UPDATED_IS_SHIPPING_ALLOWED
        defaultProductAvailabilityShouldNotBeFound("isShippingAllowed.equals=" + UPDATED_IS_SHIPPING_ALLOWED);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByIsShippingAllowedIsInShouldWork() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where isShippingAllowed in DEFAULT_IS_SHIPPING_ALLOWED or UPDATED_IS_SHIPPING_ALLOWED
        defaultProductAvailabilityShouldBeFound("isShippingAllowed.in=" + DEFAULT_IS_SHIPPING_ALLOWED + "," + UPDATED_IS_SHIPPING_ALLOWED);

        // Get all the productAvailabilityList where isShippingAllowed equals to UPDATED_IS_SHIPPING_ALLOWED
        defaultProductAvailabilityShouldNotBeFound("isShippingAllowed.in=" + UPDATED_IS_SHIPPING_ALLOWED);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByIsShippingAllowedIsNullOrNotNull() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where isShippingAllowed is not null
        defaultProductAvailabilityShouldBeFound("isShippingAllowed.specified=true");

        // Get all the productAvailabilityList where isShippingAllowed is null
        defaultProductAvailabilityShouldNotBeFound("isShippingAllowed.specified=false");
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByIsCodAllowedIsEqualToSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where isCodAllowed equals to DEFAULT_IS_COD_ALLOWED
        defaultProductAvailabilityShouldBeFound("isCodAllowed.equals=" + DEFAULT_IS_COD_ALLOWED);

        // Get all the productAvailabilityList where isCodAllowed equals to UPDATED_IS_COD_ALLOWED
        defaultProductAvailabilityShouldNotBeFound("isCodAllowed.equals=" + UPDATED_IS_COD_ALLOWED);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByIsCodAllowedIsInShouldWork() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where isCodAllowed in DEFAULT_IS_COD_ALLOWED or UPDATED_IS_COD_ALLOWED
        defaultProductAvailabilityShouldBeFound("isCodAllowed.in=" + DEFAULT_IS_COD_ALLOWED + "," + UPDATED_IS_COD_ALLOWED);

        // Get all the productAvailabilityList where isCodAllowed equals to UPDATED_IS_COD_ALLOWED
        defaultProductAvailabilityShouldNotBeFound("isCodAllowed.in=" + UPDATED_IS_COD_ALLOWED);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByIsCodAllowedIsNullOrNotNull() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where isCodAllowed is not null
        defaultProductAvailabilityShouldBeFound("isCodAllowed.specified=true");

        // Get all the productAvailabilityList where isCodAllowed is null
        defaultProductAvailabilityShouldNotBeFound("isCodAllowed.specified=false");
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByDeliveryTimeIsEqualToSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where deliveryTime equals to DEFAULT_DELIVERY_TIME
        defaultProductAvailabilityShouldBeFound("deliveryTime.equals=" + DEFAULT_DELIVERY_TIME);

        // Get all the productAvailabilityList where deliveryTime equals to UPDATED_DELIVERY_TIME
        defaultProductAvailabilityShouldNotBeFound("deliveryTime.equals=" + UPDATED_DELIVERY_TIME);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByDeliveryTimeIsInShouldWork() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where deliveryTime in DEFAULT_DELIVERY_TIME or UPDATED_DELIVERY_TIME
        defaultProductAvailabilityShouldBeFound("deliveryTime.in=" + DEFAULT_DELIVERY_TIME + "," + UPDATED_DELIVERY_TIME);

        // Get all the productAvailabilityList where deliveryTime equals to UPDATED_DELIVERY_TIME
        defaultProductAvailabilityShouldNotBeFound("deliveryTime.in=" + UPDATED_DELIVERY_TIME);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByDeliveryTimeIsNullOrNotNull() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where deliveryTime is not null
        defaultProductAvailabilityShouldBeFound("deliveryTime.specified=true");

        // Get all the productAvailabilityList where deliveryTime is null
        defaultProductAvailabilityShouldNotBeFound("deliveryTime.specified=false");
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByDeliveryTimeIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where deliveryTime is greater than or equal to DEFAULT_DELIVERY_TIME
        defaultProductAvailabilityShouldBeFound("deliveryTime.greaterThanOrEqual=" + DEFAULT_DELIVERY_TIME);

        // Get all the productAvailabilityList where deliveryTime is greater than or equal to UPDATED_DELIVERY_TIME
        defaultProductAvailabilityShouldNotBeFound("deliveryTime.greaterThanOrEqual=" + UPDATED_DELIVERY_TIME);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByDeliveryTimeIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where deliveryTime is less than or equal to DEFAULT_DELIVERY_TIME
        defaultProductAvailabilityShouldBeFound("deliveryTime.lessThanOrEqual=" + DEFAULT_DELIVERY_TIME);

        // Get all the productAvailabilityList where deliveryTime is less than or equal to SMALLER_DELIVERY_TIME
        defaultProductAvailabilityShouldNotBeFound("deliveryTime.lessThanOrEqual=" + SMALLER_DELIVERY_TIME);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByDeliveryTimeIsLessThanSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where deliveryTime is less than DEFAULT_DELIVERY_TIME
        defaultProductAvailabilityShouldNotBeFound("deliveryTime.lessThan=" + DEFAULT_DELIVERY_TIME);

        // Get all the productAvailabilityList where deliveryTime is less than UPDATED_DELIVERY_TIME
        defaultProductAvailabilityShouldBeFound("deliveryTime.lessThan=" + UPDATED_DELIVERY_TIME);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByDeliveryTimeIsGreaterThanSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where deliveryTime is greater than DEFAULT_DELIVERY_TIME
        defaultProductAvailabilityShouldNotBeFound("deliveryTime.greaterThan=" + DEFAULT_DELIVERY_TIME);

        // Get all the productAvailabilityList where deliveryTime is greater than SMALLER_DELIVERY_TIME
        defaultProductAvailabilityShouldBeFound("deliveryTime.greaterThan=" + SMALLER_DELIVERY_TIME);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByShippingCostIsEqualToSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where shippingCost equals to DEFAULT_SHIPPING_COST
        defaultProductAvailabilityShouldBeFound("shippingCost.equals=" + DEFAULT_SHIPPING_COST);

        // Get all the productAvailabilityList where shippingCost equals to UPDATED_SHIPPING_COST
        defaultProductAvailabilityShouldNotBeFound("shippingCost.equals=" + UPDATED_SHIPPING_COST);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByShippingCostIsInShouldWork() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where shippingCost in DEFAULT_SHIPPING_COST or UPDATED_SHIPPING_COST
        defaultProductAvailabilityShouldBeFound("shippingCost.in=" + DEFAULT_SHIPPING_COST + "," + UPDATED_SHIPPING_COST);

        // Get all the productAvailabilityList where shippingCost equals to UPDATED_SHIPPING_COST
        defaultProductAvailabilityShouldNotBeFound("shippingCost.in=" + UPDATED_SHIPPING_COST);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByShippingCostIsNullOrNotNull() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where shippingCost is not null
        defaultProductAvailabilityShouldBeFound("shippingCost.specified=true");

        // Get all the productAvailabilityList where shippingCost is null
        defaultProductAvailabilityShouldNotBeFound("shippingCost.specified=false");
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByShippingCostIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where shippingCost is greater than or equal to DEFAULT_SHIPPING_COST
        defaultProductAvailabilityShouldBeFound("shippingCost.greaterThanOrEqual=" + DEFAULT_SHIPPING_COST);

        // Get all the productAvailabilityList where shippingCost is greater than or equal to UPDATED_SHIPPING_COST
        defaultProductAvailabilityShouldNotBeFound("shippingCost.greaterThanOrEqual=" + UPDATED_SHIPPING_COST);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByShippingCostIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where shippingCost is less than or equal to DEFAULT_SHIPPING_COST
        defaultProductAvailabilityShouldBeFound("shippingCost.lessThanOrEqual=" + DEFAULT_SHIPPING_COST);

        // Get all the productAvailabilityList where shippingCost is less than or equal to SMALLER_SHIPPING_COST
        defaultProductAvailabilityShouldNotBeFound("shippingCost.lessThanOrEqual=" + SMALLER_SHIPPING_COST);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByShippingCostIsLessThanSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where shippingCost is less than DEFAULT_SHIPPING_COST
        defaultProductAvailabilityShouldNotBeFound("shippingCost.lessThan=" + DEFAULT_SHIPPING_COST);

        // Get all the productAvailabilityList where shippingCost is less than UPDATED_SHIPPING_COST
        defaultProductAvailabilityShouldBeFound("shippingCost.lessThan=" + UPDATED_SHIPPING_COST);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByShippingCostIsGreaterThanSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where shippingCost is greater than DEFAULT_SHIPPING_COST
        defaultProductAvailabilityShouldNotBeFound("shippingCost.greaterThan=" + DEFAULT_SHIPPING_COST);

        // Get all the productAvailabilityList where shippingCost is greater than SMALLER_SHIPPING_COST
        defaultProductAvailabilityShouldBeFound("shippingCost.greaterThan=" + SMALLER_SHIPPING_COST);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByFreeShippingThresholdIsEqualToSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where freeShippingThreshold equals to DEFAULT_FREE_SHIPPING_THRESHOLD
        defaultProductAvailabilityShouldBeFound("freeShippingThreshold.equals=" + DEFAULT_FREE_SHIPPING_THRESHOLD);

        // Get all the productAvailabilityList where freeShippingThreshold equals to UPDATED_FREE_SHIPPING_THRESHOLD
        defaultProductAvailabilityShouldNotBeFound("freeShippingThreshold.equals=" + UPDATED_FREE_SHIPPING_THRESHOLD);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByFreeShippingThresholdIsInShouldWork() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where freeShippingThreshold in DEFAULT_FREE_SHIPPING_THRESHOLD or UPDATED_FREE_SHIPPING_THRESHOLD
        defaultProductAvailabilityShouldBeFound(
            "freeShippingThreshold.in=" + DEFAULT_FREE_SHIPPING_THRESHOLD + "," + UPDATED_FREE_SHIPPING_THRESHOLD
        );

        // Get all the productAvailabilityList where freeShippingThreshold equals to UPDATED_FREE_SHIPPING_THRESHOLD
        defaultProductAvailabilityShouldNotBeFound("freeShippingThreshold.in=" + UPDATED_FREE_SHIPPING_THRESHOLD);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByFreeShippingThresholdIsNullOrNotNull() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where freeShippingThreshold is not null
        defaultProductAvailabilityShouldBeFound("freeShippingThreshold.specified=true");

        // Get all the productAvailabilityList where freeShippingThreshold is null
        defaultProductAvailabilityShouldNotBeFound("freeShippingThreshold.specified=false");
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByFreeShippingThresholdIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where freeShippingThreshold is greater than or equal to DEFAULT_FREE_SHIPPING_THRESHOLD
        defaultProductAvailabilityShouldBeFound("freeShippingThreshold.greaterThanOrEqual=" + DEFAULT_FREE_SHIPPING_THRESHOLD);

        // Get all the productAvailabilityList where freeShippingThreshold is greater than or equal to UPDATED_FREE_SHIPPING_THRESHOLD
        defaultProductAvailabilityShouldNotBeFound("freeShippingThreshold.greaterThanOrEqual=" + UPDATED_FREE_SHIPPING_THRESHOLD);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByFreeShippingThresholdIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where freeShippingThreshold is less than or equal to DEFAULT_FREE_SHIPPING_THRESHOLD
        defaultProductAvailabilityShouldBeFound("freeShippingThreshold.lessThanOrEqual=" + DEFAULT_FREE_SHIPPING_THRESHOLD);

        // Get all the productAvailabilityList where freeShippingThreshold is less than or equal to SMALLER_FREE_SHIPPING_THRESHOLD
        defaultProductAvailabilityShouldNotBeFound("freeShippingThreshold.lessThanOrEqual=" + SMALLER_FREE_SHIPPING_THRESHOLD);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByFreeShippingThresholdIsLessThanSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where freeShippingThreshold is less than DEFAULT_FREE_SHIPPING_THRESHOLD
        defaultProductAvailabilityShouldNotBeFound("freeShippingThreshold.lessThan=" + DEFAULT_FREE_SHIPPING_THRESHOLD);

        // Get all the productAvailabilityList where freeShippingThreshold is less than UPDATED_FREE_SHIPPING_THRESHOLD
        defaultProductAvailabilityShouldBeFound("freeShippingThreshold.lessThan=" + UPDATED_FREE_SHIPPING_THRESHOLD);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByFreeShippingThresholdIsGreaterThanSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where freeShippingThreshold is greater than DEFAULT_FREE_SHIPPING_THRESHOLD
        defaultProductAvailabilityShouldNotBeFound("freeShippingThreshold.greaterThan=" + DEFAULT_FREE_SHIPPING_THRESHOLD);

        // Get all the productAvailabilityList where freeShippingThreshold is greater than SMALLER_FREE_SHIPPING_THRESHOLD
        defaultProductAvailabilityShouldBeFound("freeShippingThreshold.greaterThan=" + SMALLER_FREE_SHIPPING_THRESHOLD);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByTaxRateIsEqualToSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where taxRate equals to DEFAULT_TAX_RATE
        defaultProductAvailabilityShouldBeFound("taxRate.equals=" + DEFAULT_TAX_RATE);

        // Get all the productAvailabilityList where taxRate equals to UPDATED_TAX_RATE
        defaultProductAvailabilityShouldNotBeFound("taxRate.equals=" + UPDATED_TAX_RATE);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByTaxRateIsInShouldWork() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where taxRate in DEFAULT_TAX_RATE or UPDATED_TAX_RATE
        defaultProductAvailabilityShouldBeFound("taxRate.in=" + DEFAULT_TAX_RATE + "," + UPDATED_TAX_RATE);

        // Get all the productAvailabilityList where taxRate equals to UPDATED_TAX_RATE
        defaultProductAvailabilityShouldNotBeFound("taxRate.in=" + UPDATED_TAX_RATE);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByTaxRateIsNullOrNotNull() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where taxRate is not null
        defaultProductAvailabilityShouldBeFound("taxRate.specified=true");

        // Get all the productAvailabilityList where taxRate is null
        defaultProductAvailabilityShouldNotBeFound("taxRate.specified=false");
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByTaxRateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where taxRate is greater than or equal to DEFAULT_TAX_RATE
        defaultProductAvailabilityShouldBeFound("taxRate.greaterThanOrEqual=" + DEFAULT_TAX_RATE);

        // Get all the productAvailabilityList where taxRate is greater than or equal to (DEFAULT_TAX_RATE + 1)
        defaultProductAvailabilityShouldNotBeFound("taxRate.greaterThanOrEqual=" + (DEFAULT_TAX_RATE + 1));
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByTaxRateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where taxRate is less than or equal to DEFAULT_TAX_RATE
        defaultProductAvailabilityShouldBeFound("taxRate.lessThanOrEqual=" + DEFAULT_TAX_RATE);

        // Get all the productAvailabilityList where taxRate is less than or equal to SMALLER_TAX_RATE
        defaultProductAvailabilityShouldNotBeFound("taxRate.lessThanOrEqual=" + SMALLER_TAX_RATE);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByTaxRateIsLessThanSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where taxRate is less than DEFAULT_TAX_RATE
        defaultProductAvailabilityShouldNotBeFound("taxRate.lessThan=" + DEFAULT_TAX_RATE);

        // Get all the productAvailabilityList where taxRate is less than (DEFAULT_TAX_RATE + 1)
        defaultProductAvailabilityShouldBeFound("taxRate.lessThan=" + (DEFAULT_TAX_RATE + 1));
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByTaxRateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where taxRate is greater than DEFAULT_TAX_RATE
        defaultProductAvailabilityShouldNotBeFound("taxRate.greaterThan=" + DEFAULT_TAX_RATE);

        // Get all the productAvailabilityList where taxRate is greater than SMALLER_TAX_RATE
        defaultProductAvailabilityShouldBeFound("taxRate.greaterThan=" + SMALLER_TAX_RATE);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByCustomDutyIsEqualToSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where customDuty equals to DEFAULT_CUSTOM_DUTY
        defaultProductAvailabilityShouldBeFound("customDuty.equals=" + DEFAULT_CUSTOM_DUTY);

        // Get all the productAvailabilityList where customDuty equals to UPDATED_CUSTOM_DUTY
        defaultProductAvailabilityShouldNotBeFound("customDuty.equals=" + UPDATED_CUSTOM_DUTY);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByCustomDutyIsInShouldWork() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where customDuty in DEFAULT_CUSTOM_DUTY or UPDATED_CUSTOM_DUTY
        defaultProductAvailabilityShouldBeFound("customDuty.in=" + DEFAULT_CUSTOM_DUTY + "," + UPDATED_CUSTOM_DUTY);

        // Get all the productAvailabilityList where customDuty equals to UPDATED_CUSTOM_DUTY
        defaultProductAvailabilityShouldNotBeFound("customDuty.in=" + UPDATED_CUSTOM_DUTY);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByCustomDutyIsNullOrNotNull() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where customDuty is not null
        defaultProductAvailabilityShouldBeFound("customDuty.specified=true");

        // Get all the productAvailabilityList where customDuty is null
        defaultProductAvailabilityShouldNotBeFound("customDuty.specified=false");
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByCustomDutyIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where customDuty is greater than or equal to DEFAULT_CUSTOM_DUTY
        defaultProductAvailabilityShouldBeFound("customDuty.greaterThanOrEqual=" + DEFAULT_CUSTOM_DUTY);

        // Get all the productAvailabilityList where customDuty is greater than or equal to (DEFAULT_CUSTOM_DUTY + 1)
        defaultProductAvailabilityShouldNotBeFound("customDuty.greaterThanOrEqual=" + (DEFAULT_CUSTOM_DUTY + 1));
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByCustomDutyIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where customDuty is less than or equal to DEFAULT_CUSTOM_DUTY
        defaultProductAvailabilityShouldBeFound("customDuty.lessThanOrEqual=" + DEFAULT_CUSTOM_DUTY);

        // Get all the productAvailabilityList where customDuty is less than or equal to SMALLER_CUSTOM_DUTY
        defaultProductAvailabilityShouldNotBeFound("customDuty.lessThanOrEqual=" + SMALLER_CUSTOM_DUTY);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByCustomDutyIsLessThanSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where customDuty is less than DEFAULT_CUSTOM_DUTY
        defaultProductAvailabilityShouldNotBeFound("customDuty.lessThan=" + DEFAULT_CUSTOM_DUTY);

        // Get all the productAvailabilityList where customDuty is less than (DEFAULT_CUSTOM_DUTY + 1)
        defaultProductAvailabilityShouldBeFound("customDuty.lessThan=" + (DEFAULT_CUSTOM_DUTY + 1));
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByCustomDutyIsGreaterThanSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where customDuty is greater than DEFAULT_CUSTOM_DUTY
        defaultProductAvailabilityShouldNotBeFound("customDuty.greaterThan=" + DEFAULT_CUSTOM_DUTY);

        // Get all the productAvailabilityList where customDuty is greater than SMALLER_CUSTOM_DUTY
        defaultProductAvailabilityShouldBeFound("customDuty.greaterThan=" + SMALLER_CUSTOM_DUTY);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByImportRestrictionsIsEqualToSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where importRestrictions equals to DEFAULT_IMPORT_RESTRICTIONS
        defaultProductAvailabilityShouldBeFound("importRestrictions.equals=" + DEFAULT_IMPORT_RESTRICTIONS);

        // Get all the productAvailabilityList where importRestrictions equals to UPDATED_IMPORT_RESTRICTIONS
        defaultProductAvailabilityShouldNotBeFound("importRestrictions.equals=" + UPDATED_IMPORT_RESTRICTIONS);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByImportRestrictionsIsInShouldWork() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where importRestrictions in DEFAULT_IMPORT_RESTRICTIONS or UPDATED_IMPORT_RESTRICTIONS
        defaultProductAvailabilityShouldBeFound("importRestrictions.in=" + DEFAULT_IMPORT_RESTRICTIONS + "," + UPDATED_IMPORT_RESTRICTIONS);

        // Get all the productAvailabilityList where importRestrictions equals to UPDATED_IMPORT_RESTRICTIONS
        defaultProductAvailabilityShouldNotBeFound("importRestrictions.in=" + UPDATED_IMPORT_RESTRICTIONS);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByImportRestrictionsIsNullOrNotNull() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where importRestrictions is not null
        defaultProductAvailabilityShouldBeFound("importRestrictions.specified=true");

        // Get all the productAvailabilityList where importRestrictions is null
        defaultProductAvailabilityShouldNotBeFound("importRestrictions.specified=false");
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByImportRestrictionsContainsSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where importRestrictions contains DEFAULT_IMPORT_RESTRICTIONS
        defaultProductAvailabilityShouldBeFound("importRestrictions.contains=" + DEFAULT_IMPORT_RESTRICTIONS);

        // Get all the productAvailabilityList where importRestrictions contains UPDATED_IMPORT_RESTRICTIONS
        defaultProductAvailabilityShouldNotBeFound("importRestrictions.contains=" + UPDATED_IMPORT_RESTRICTIONS);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByImportRestrictionsNotContainsSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where importRestrictions does not contain DEFAULT_IMPORT_RESTRICTIONS
        defaultProductAvailabilityShouldNotBeFound("importRestrictions.doesNotContain=" + DEFAULT_IMPORT_RESTRICTIONS);

        // Get all the productAvailabilityList where importRestrictions does not contain UPDATED_IMPORT_RESTRICTIONS
        defaultProductAvailabilityShouldBeFound("importRestrictions.doesNotContain=" + UPDATED_IMPORT_RESTRICTIONS);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByCreatedDateIsEqualToSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where createdDate equals to DEFAULT_CREATED_DATE
        defaultProductAvailabilityShouldBeFound("createdDate.equals=" + DEFAULT_CREATED_DATE);

        // Get all the productAvailabilityList where createdDate equals to UPDATED_CREATED_DATE
        defaultProductAvailabilityShouldNotBeFound("createdDate.equals=" + UPDATED_CREATED_DATE);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByCreatedDateIsInShouldWork() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where createdDate in DEFAULT_CREATED_DATE or UPDATED_CREATED_DATE
        defaultProductAvailabilityShouldBeFound("createdDate.in=" + DEFAULT_CREATED_DATE + "," + UPDATED_CREATED_DATE);

        // Get all the productAvailabilityList where createdDate equals to UPDATED_CREATED_DATE
        defaultProductAvailabilityShouldNotBeFound("createdDate.in=" + UPDATED_CREATED_DATE);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByCreatedDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where createdDate is not null
        defaultProductAvailabilityShouldBeFound("createdDate.specified=true");

        // Get all the productAvailabilityList where createdDate is null
        defaultProductAvailabilityShouldNotBeFound("createdDate.specified=false");
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByModifiedDateIsEqualToSomething() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where modifiedDate equals to DEFAULT_MODIFIED_DATE
        defaultProductAvailabilityShouldBeFound("modifiedDate.equals=" + DEFAULT_MODIFIED_DATE);

        // Get all the productAvailabilityList where modifiedDate equals to UPDATED_MODIFIED_DATE
        defaultProductAvailabilityShouldNotBeFound("modifiedDate.equals=" + UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByModifiedDateIsInShouldWork() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where modifiedDate in DEFAULT_MODIFIED_DATE or UPDATED_MODIFIED_DATE
        defaultProductAvailabilityShouldBeFound("modifiedDate.in=" + DEFAULT_MODIFIED_DATE + "," + UPDATED_MODIFIED_DATE);

        // Get all the productAvailabilityList where modifiedDate equals to UPDATED_MODIFIED_DATE
        defaultProductAvailabilityShouldNotBeFound("modifiedDate.in=" + UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByModifiedDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        // Get all the productAvailabilityList where modifiedDate is not null
        defaultProductAvailabilityShouldBeFound("modifiedDate.specified=true");

        // Get all the productAvailabilityList where modifiedDate is null
        defaultProductAvailabilityShouldNotBeFound("modifiedDate.specified=false");
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByVariantIsEqualToSomething() throws Exception {
        ProductVariant variant;
        if (TestUtil.findAll(em, ProductVariant.class).isEmpty()) {
            productAvailabilityRepository.saveAndFlush(productAvailability);
            variant = ProductVariantResourceIT.createEntity(em);
        } else {
            variant = TestUtil.findAll(em, ProductVariant.class).get(0);
        }
        em.persist(variant);
        em.flush();
        productAvailability.setVariant(variant);
        productAvailabilityRepository.saveAndFlush(productAvailability);
        Long variantId = variant.getId();

        // Get all the productAvailabilityList where variant equals to variantId
        defaultProductAvailabilityShouldBeFound("variantId.equals=" + variantId);

        // Get all the productAvailabilityList where variant equals to (variantId + 1)
        defaultProductAvailabilityShouldNotBeFound("variantId.equals=" + (variantId + 1));
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByCreatedByIsEqualToSomething() throws Exception {
        User createdBy;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            productAvailabilityRepository.saveAndFlush(productAvailability);
            createdBy = UserResourceIT.createEntity(em);
        } else {
            createdBy = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(createdBy);
        em.flush();
        productAvailability.setCreatedBy(createdBy);
        productAvailabilityRepository.saveAndFlush(productAvailability);
        Long createdById = createdBy.getId();

        // Get all the productAvailabilityList where createdBy equals to createdById
        defaultProductAvailabilityShouldBeFound("createdById.equals=" + createdById);

        // Get all the productAvailabilityList where createdBy equals to (createdById + 1)
        defaultProductAvailabilityShouldNotBeFound("createdById.equals=" + (createdById + 1));
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByModifiedByIsEqualToSomething() throws Exception {
        User modifiedBy;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            productAvailabilityRepository.saveAndFlush(productAvailability);
            modifiedBy = UserResourceIT.createEntity(em);
        } else {
            modifiedBy = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(modifiedBy);
        em.flush();
        productAvailability.setModifiedBy(modifiedBy);
        productAvailabilityRepository.saveAndFlush(productAvailability);
        Long modifiedById = modifiedBy.getId();

        // Get all the productAvailabilityList where modifiedBy equals to modifiedById
        defaultProductAvailabilityShouldBeFound("modifiedById.equals=" + modifiedById);

        // Get all the productAvailabilityList where modifiedBy equals to (modifiedById + 1)
        defaultProductAvailabilityShouldNotBeFound("modifiedById.equals=" + (modifiedById + 1));
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByProductIsEqualToSomething() throws Exception {
        Product product;
        if (TestUtil.findAll(em, Product.class).isEmpty()) {
            productAvailabilityRepository.saveAndFlush(productAvailability);
            product = ProductResourceIT.createEntity(em);
        } else {
            product = TestUtil.findAll(em, Product.class).get(0);
        }
        em.persist(product);
        em.flush();
        productAvailability.setProduct(product);
        productAvailabilityRepository.saveAndFlush(productAvailability);
        Long productId = product.getId();

        // Get all the productAvailabilityList where product equals to productId
        defaultProductAvailabilityShouldBeFound("productId.equals=" + productId);

        // Get all the productAvailabilityList where product equals to (productId + 1)
        defaultProductAvailabilityShouldNotBeFound("productId.equals=" + (productId + 1));
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByCountryIsEqualToSomething() throws Exception {
        Country country;
        if (TestUtil.findAll(em, Country.class).isEmpty()) {
            productAvailabilityRepository.saveAndFlush(productAvailability);
            country = CountryResourceIT.createEntity(em);
        } else {
            country = TestUtil.findAll(em, Country.class).get(0);
        }
        em.persist(country);
        em.flush();
        productAvailability.setCountry(country);
        productAvailabilityRepository.saveAndFlush(productAvailability);
        Long countryId = country.getId();

        // Get all the productAvailabilityList where country equals to countryId
        defaultProductAvailabilityShouldBeFound("countryId.equals=" + countryId);

        // Get all the productAvailabilityList where country equals to (countryId + 1)
        defaultProductAvailabilityShouldNotBeFound("countryId.equals=" + (countryId + 1));
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByStateIsEqualToSomething() throws Exception {
        State state;
        if (TestUtil.findAll(em, State.class).isEmpty()) {
            productAvailabilityRepository.saveAndFlush(productAvailability);
            state = StateResourceIT.createEntity(em);
        } else {
            state = TestUtil.findAll(em, State.class).get(0);
        }
        em.persist(state);
        em.flush();
        productAvailability.setState(state);
        productAvailabilityRepository.saveAndFlush(productAvailability);
        Long stateId = state.getId();

        // Get all the productAvailabilityList where state equals to stateId
        defaultProductAvailabilityShouldBeFound("stateId.equals=" + stateId);

        // Get all the productAvailabilityList where state equals to (stateId + 1)
        defaultProductAvailabilityShouldNotBeFound("stateId.equals=" + (stateId + 1));
    }

    @Test
    @Transactional
    void getAllProductAvailabilitiesByCityIsEqualToSomething() throws Exception {
        City city;
        if (TestUtil.findAll(em, City.class).isEmpty()) {
            productAvailabilityRepository.saveAndFlush(productAvailability);
            city = CityResourceIT.createEntity(em);
        } else {
            city = TestUtil.findAll(em, City.class).get(0);
        }
        em.persist(city);
        em.flush();
        productAvailability.setCity(city);
        productAvailabilityRepository.saveAndFlush(productAvailability);
        Long cityId = city.getId();

        // Get all the productAvailabilityList where city equals to cityId
        defaultProductAvailabilityShouldBeFound("cityId.equals=" + cityId);

        // Get all the productAvailabilityList where city equals to (cityId + 1)
        defaultProductAvailabilityShouldNotBeFound("cityId.equals=" + (cityId + 1));
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultProductAvailabilityShouldBeFound(String filter) throws Exception {
        restProductAvailabilityMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(productAvailability.getId().intValue())))
            .andExpect(jsonPath("$.[*].isAvailable").value(hasItem(DEFAULT_IS_AVAILABLE.booleanValue())))
            .andExpect(jsonPath("$.[*].availableFromDate").value(hasItem(DEFAULT_AVAILABLE_FROM_DATE.toString())))
            .andExpect(jsonPath("$.[*].availableToDate").value(hasItem(DEFAULT_AVAILABLE_TO_DATE.toString())))
            .andExpect(jsonPath("$.[*].isShippingAllowed").value(hasItem(DEFAULT_IS_SHIPPING_ALLOWED.booleanValue())))
            .andExpect(jsonPath("$.[*].isCodAllowed").value(hasItem(DEFAULT_IS_COD_ALLOWED.booleanValue())))
            .andExpect(jsonPath("$.[*].deliveryTime").value(hasItem(DEFAULT_DELIVERY_TIME)))
            .andExpect(jsonPath("$.[*].shippingCost").value(hasItem(sameNumber(DEFAULT_SHIPPING_COST))))
            .andExpect(jsonPath("$.[*].freeShippingThreshold").value(hasItem(sameNumber(DEFAULT_FREE_SHIPPING_THRESHOLD))))
            .andExpect(jsonPath("$.[*].taxRate").value(hasItem(DEFAULT_TAX_RATE.doubleValue())))
            .andExpect(jsonPath("$.[*].customDuty").value(hasItem(DEFAULT_CUSTOM_DUTY.doubleValue())))
            .andExpect(jsonPath("$.[*].importRestrictions").value(hasItem(DEFAULT_IMPORT_RESTRICTIONS)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));

        // Check, that the count call also returns 1
        restProductAvailabilityMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultProductAvailabilityShouldNotBeFound(String filter) throws Exception {
        restProductAvailabilityMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restProductAvailabilityMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingProductAvailability() throws Exception {
        // Get the productAvailability
        restProductAvailabilityMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingProductAvailability() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        int databaseSizeBeforeUpdate = productAvailabilityRepository.findAll().size();
        productAvailabilitySearchRepository.save(productAvailability);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productAvailabilitySearchRepository.findAll());

        // Update the productAvailability
        ProductAvailability updatedProductAvailability = productAvailabilityRepository.findById(productAvailability.getId()).get();
        // Disconnect from session so that the updates on updatedProductAvailability are not directly saved in db
        em.detach(updatedProductAvailability);
        updatedProductAvailability
            .isAvailable(UPDATED_IS_AVAILABLE)
            .availableFromDate(UPDATED_AVAILABLE_FROM_DATE)
            .availableToDate(UPDATED_AVAILABLE_TO_DATE)
            .isShippingAllowed(UPDATED_IS_SHIPPING_ALLOWED)
            .isCodAllowed(UPDATED_IS_COD_ALLOWED)
            .deliveryTime(UPDATED_DELIVERY_TIME)
            .shippingCost(UPDATED_SHIPPING_COST)
            .freeShippingThreshold(UPDATED_FREE_SHIPPING_THRESHOLD)
            .taxRate(UPDATED_TAX_RATE)
            .customDuty(UPDATED_CUSTOM_DUTY)
            .importRestrictions(UPDATED_IMPORT_RESTRICTIONS)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        ProductAvailabilityDTO productAvailabilityDTO = productAvailabilityMapper.toDto(updatedProductAvailability);

        restProductAvailabilityMockMvc
            .perform(
                put(ENTITY_API_URL_ID, productAvailabilityDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productAvailabilityDTO))
            )
            .andExpect(status().isOk());

        // Validate the ProductAvailability in the database
        List<ProductAvailability> productAvailabilityList = productAvailabilityRepository.findAll();
        assertThat(productAvailabilityList).hasSize(databaseSizeBeforeUpdate);
        ProductAvailability testProductAvailability = productAvailabilityList.get(productAvailabilityList.size() - 1);
        assertThat(testProductAvailability.getIsAvailable()).isEqualTo(UPDATED_IS_AVAILABLE);
        assertThat(testProductAvailability.getAvailableFromDate()).isEqualTo(UPDATED_AVAILABLE_FROM_DATE);
        assertThat(testProductAvailability.getAvailableToDate()).isEqualTo(UPDATED_AVAILABLE_TO_DATE);
        assertThat(testProductAvailability.getIsShippingAllowed()).isEqualTo(UPDATED_IS_SHIPPING_ALLOWED);
        assertThat(testProductAvailability.getIsCodAllowed()).isEqualTo(UPDATED_IS_COD_ALLOWED);
        assertThat(testProductAvailability.getDeliveryTime()).isEqualTo(UPDATED_DELIVERY_TIME);
        assertThat(testProductAvailability.getShippingCost()).isEqualByComparingTo(UPDATED_SHIPPING_COST);
        assertThat(testProductAvailability.getFreeShippingThreshold()).isEqualByComparingTo(UPDATED_FREE_SHIPPING_THRESHOLD);
        assertThat(testProductAvailability.getTaxRate()).isEqualTo(UPDATED_TAX_RATE);
        assertThat(testProductAvailability.getCustomDuty()).isEqualTo(UPDATED_CUSTOM_DUTY);
        assertThat(testProductAvailability.getImportRestrictions()).isEqualTo(UPDATED_IMPORT_RESTRICTIONS);
        assertThat(testProductAvailability.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testProductAvailability.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(productAvailabilitySearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<ProductAvailability> productAvailabilitySearchList = IterableUtils.toList(
                    productAvailabilitySearchRepository.findAll()
                );
                ProductAvailability testProductAvailabilitySearch = productAvailabilitySearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testProductAvailabilitySearch.getIsAvailable()).isEqualTo(UPDATED_IS_AVAILABLE);
                assertThat(testProductAvailabilitySearch.getAvailableFromDate()).isEqualTo(UPDATED_AVAILABLE_FROM_DATE);
                assertThat(testProductAvailabilitySearch.getAvailableToDate()).isEqualTo(UPDATED_AVAILABLE_TO_DATE);
                assertThat(testProductAvailabilitySearch.getIsShippingAllowed()).isEqualTo(UPDATED_IS_SHIPPING_ALLOWED);
                assertThat(testProductAvailabilitySearch.getIsCodAllowed()).isEqualTo(UPDATED_IS_COD_ALLOWED);
                assertThat(testProductAvailabilitySearch.getDeliveryTime()).isEqualTo(UPDATED_DELIVERY_TIME);
                assertThat(testProductAvailabilitySearch.getShippingCost()).isEqualByComparingTo(UPDATED_SHIPPING_COST);
                assertThat(testProductAvailabilitySearch.getFreeShippingThreshold()).isEqualByComparingTo(UPDATED_FREE_SHIPPING_THRESHOLD);
                assertThat(testProductAvailabilitySearch.getTaxRate()).isEqualTo(UPDATED_TAX_RATE);
                assertThat(testProductAvailabilitySearch.getCustomDuty()).isEqualTo(UPDATED_CUSTOM_DUTY);
                assertThat(testProductAvailabilitySearch.getImportRestrictions()).isEqualTo(UPDATED_IMPORT_RESTRICTIONS);
                assertThat(testProductAvailabilitySearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testProductAvailabilitySearch.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
            });
    }

    @Test
    @Transactional
    void putNonExistingProductAvailability() throws Exception {
        int databaseSizeBeforeUpdate = productAvailabilityRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productAvailabilitySearchRepository.findAll());
        productAvailability.setId(count.incrementAndGet());

        // Create the ProductAvailability
        ProductAvailabilityDTO productAvailabilityDTO = productAvailabilityMapper.toDto(productAvailability);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restProductAvailabilityMockMvc
            .perform(
                put(ENTITY_API_URL_ID, productAvailabilityDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productAvailabilityDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductAvailability in the database
        List<ProductAvailability> productAvailabilityList = productAvailabilityRepository.findAll();
        assertThat(productAvailabilityList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productAvailabilitySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchProductAvailability() throws Exception {
        int databaseSizeBeforeUpdate = productAvailabilityRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productAvailabilitySearchRepository.findAll());
        productAvailability.setId(count.incrementAndGet());

        // Create the ProductAvailability
        ProductAvailabilityDTO productAvailabilityDTO = productAvailabilityMapper.toDto(productAvailability);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductAvailabilityMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productAvailabilityDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductAvailability in the database
        List<ProductAvailability> productAvailabilityList = productAvailabilityRepository.findAll();
        assertThat(productAvailabilityList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productAvailabilitySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamProductAvailability() throws Exception {
        int databaseSizeBeforeUpdate = productAvailabilityRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productAvailabilitySearchRepository.findAll());
        productAvailability.setId(count.incrementAndGet());

        // Create the ProductAvailability
        ProductAvailabilityDTO productAvailabilityDTO = productAvailabilityMapper.toDto(productAvailability);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductAvailabilityMockMvc
            .perform(
                put(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productAvailabilityDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the ProductAvailability in the database
        List<ProductAvailability> productAvailabilityList = productAvailabilityRepository.findAll();
        assertThat(productAvailabilityList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productAvailabilitySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateProductAvailabilityWithPatch() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        int databaseSizeBeforeUpdate = productAvailabilityRepository.findAll().size();

        // Update the productAvailability using partial update
        ProductAvailability partialUpdatedProductAvailability = new ProductAvailability();
        partialUpdatedProductAvailability.setId(productAvailability.getId());

        partialUpdatedProductAvailability
            .isAvailable(UPDATED_IS_AVAILABLE)
            .availableFromDate(UPDATED_AVAILABLE_FROM_DATE)
            .freeShippingThreshold(UPDATED_FREE_SHIPPING_THRESHOLD)
            .importRestrictions(UPDATED_IMPORT_RESTRICTIONS)
            .createdDate(UPDATED_CREATED_DATE);

        restProductAvailabilityMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedProductAvailability.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedProductAvailability))
            )
            .andExpect(status().isOk());

        // Validate the ProductAvailability in the database
        List<ProductAvailability> productAvailabilityList = productAvailabilityRepository.findAll();
        assertThat(productAvailabilityList).hasSize(databaseSizeBeforeUpdate);
        ProductAvailability testProductAvailability = productAvailabilityList.get(productAvailabilityList.size() - 1);
        assertThat(testProductAvailability.getIsAvailable()).isEqualTo(UPDATED_IS_AVAILABLE);
        assertThat(testProductAvailability.getAvailableFromDate()).isEqualTo(UPDATED_AVAILABLE_FROM_DATE);
        assertThat(testProductAvailability.getAvailableToDate()).isEqualTo(DEFAULT_AVAILABLE_TO_DATE);
        assertThat(testProductAvailability.getIsShippingAllowed()).isEqualTo(DEFAULT_IS_SHIPPING_ALLOWED);
        assertThat(testProductAvailability.getIsCodAllowed()).isEqualTo(DEFAULT_IS_COD_ALLOWED);
        assertThat(testProductAvailability.getDeliveryTime()).isEqualTo(DEFAULT_DELIVERY_TIME);
        assertThat(testProductAvailability.getShippingCost()).isEqualByComparingTo(DEFAULT_SHIPPING_COST);
        assertThat(testProductAvailability.getFreeShippingThreshold()).isEqualByComparingTo(UPDATED_FREE_SHIPPING_THRESHOLD);
        assertThat(testProductAvailability.getTaxRate()).isEqualTo(DEFAULT_TAX_RATE);
        assertThat(testProductAvailability.getCustomDuty()).isEqualTo(DEFAULT_CUSTOM_DUTY);
        assertThat(testProductAvailability.getImportRestrictions()).isEqualTo(UPDATED_IMPORT_RESTRICTIONS);
        assertThat(testProductAvailability.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testProductAvailability.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void fullUpdateProductAvailabilityWithPatch() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);

        int databaseSizeBeforeUpdate = productAvailabilityRepository.findAll().size();

        // Update the productAvailability using partial update
        ProductAvailability partialUpdatedProductAvailability = new ProductAvailability();
        partialUpdatedProductAvailability.setId(productAvailability.getId());

        partialUpdatedProductAvailability
            .isAvailable(UPDATED_IS_AVAILABLE)
            .availableFromDate(UPDATED_AVAILABLE_FROM_DATE)
            .availableToDate(UPDATED_AVAILABLE_TO_DATE)
            .isShippingAllowed(UPDATED_IS_SHIPPING_ALLOWED)
            .isCodAllowed(UPDATED_IS_COD_ALLOWED)
            .deliveryTime(UPDATED_DELIVERY_TIME)
            .shippingCost(UPDATED_SHIPPING_COST)
            .freeShippingThreshold(UPDATED_FREE_SHIPPING_THRESHOLD)
            .taxRate(UPDATED_TAX_RATE)
            .customDuty(UPDATED_CUSTOM_DUTY)
            .importRestrictions(UPDATED_IMPORT_RESTRICTIONS)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restProductAvailabilityMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedProductAvailability.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedProductAvailability))
            )
            .andExpect(status().isOk());

        // Validate the ProductAvailability in the database
        List<ProductAvailability> productAvailabilityList = productAvailabilityRepository.findAll();
        assertThat(productAvailabilityList).hasSize(databaseSizeBeforeUpdate);
        ProductAvailability testProductAvailability = productAvailabilityList.get(productAvailabilityList.size() - 1);
        assertThat(testProductAvailability.getIsAvailable()).isEqualTo(UPDATED_IS_AVAILABLE);
        assertThat(testProductAvailability.getAvailableFromDate()).isEqualTo(UPDATED_AVAILABLE_FROM_DATE);
        assertThat(testProductAvailability.getAvailableToDate()).isEqualTo(UPDATED_AVAILABLE_TO_DATE);
        assertThat(testProductAvailability.getIsShippingAllowed()).isEqualTo(UPDATED_IS_SHIPPING_ALLOWED);
        assertThat(testProductAvailability.getIsCodAllowed()).isEqualTo(UPDATED_IS_COD_ALLOWED);
        assertThat(testProductAvailability.getDeliveryTime()).isEqualTo(UPDATED_DELIVERY_TIME);
        assertThat(testProductAvailability.getShippingCost()).isEqualByComparingTo(UPDATED_SHIPPING_COST);
        assertThat(testProductAvailability.getFreeShippingThreshold()).isEqualByComparingTo(UPDATED_FREE_SHIPPING_THRESHOLD);
        assertThat(testProductAvailability.getTaxRate()).isEqualTo(UPDATED_TAX_RATE);
        assertThat(testProductAvailability.getCustomDuty()).isEqualTo(UPDATED_CUSTOM_DUTY);
        assertThat(testProductAvailability.getImportRestrictions()).isEqualTo(UPDATED_IMPORT_RESTRICTIONS);
        assertThat(testProductAvailability.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testProductAvailability.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void patchNonExistingProductAvailability() throws Exception {
        int databaseSizeBeforeUpdate = productAvailabilityRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productAvailabilitySearchRepository.findAll());
        productAvailability.setId(count.incrementAndGet());

        // Create the ProductAvailability
        ProductAvailabilityDTO productAvailabilityDTO = productAvailabilityMapper.toDto(productAvailability);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restProductAvailabilityMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, productAvailabilityDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(productAvailabilityDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductAvailability in the database
        List<ProductAvailability> productAvailabilityList = productAvailabilityRepository.findAll();
        assertThat(productAvailabilityList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productAvailabilitySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchProductAvailability() throws Exception {
        int databaseSizeBeforeUpdate = productAvailabilityRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productAvailabilitySearchRepository.findAll());
        productAvailability.setId(count.incrementAndGet());

        // Create the ProductAvailability
        ProductAvailabilityDTO productAvailabilityDTO = productAvailabilityMapper.toDto(productAvailability);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductAvailabilityMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(productAvailabilityDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductAvailability in the database
        List<ProductAvailability> productAvailabilityList = productAvailabilityRepository.findAll();
        assertThat(productAvailabilityList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productAvailabilitySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamProductAvailability() throws Exception {
        int databaseSizeBeforeUpdate = productAvailabilityRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productAvailabilitySearchRepository.findAll());
        productAvailability.setId(count.incrementAndGet());

        // Create the ProductAvailability
        ProductAvailabilityDTO productAvailabilityDTO = productAvailabilityMapper.toDto(productAvailability);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductAvailabilityMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(productAvailabilityDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the ProductAvailability in the database
        List<ProductAvailability> productAvailabilityList = productAvailabilityRepository.findAll();
        assertThat(productAvailabilityList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productAvailabilitySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteProductAvailability() throws Exception {
        // Initialize the database
        productAvailabilityRepository.saveAndFlush(productAvailability);
        productAvailabilityRepository.save(productAvailability);
        productAvailabilitySearchRepository.save(productAvailability);

        int databaseSizeBeforeDelete = productAvailabilityRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productAvailabilitySearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the productAvailability
        restProductAvailabilityMockMvc
            .perform(delete(ENTITY_API_URL_ID, productAvailability.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<ProductAvailability> productAvailabilityList = productAvailabilityRepository.findAll();
        assertThat(productAvailabilityList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productAvailabilitySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchProductAvailability() throws Exception {
        // Initialize the database
        productAvailability = productAvailabilityRepository.saveAndFlush(productAvailability);
        productAvailabilitySearchRepository.save(productAvailability);

        // Search the productAvailability
        restProductAvailabilityMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + productAvailability.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(productAvailability.getId().intValue())))
            .andExpect(jsonPath("$.[*].isAvailable").value(hasItem(DEFAULT_IS_AVAILABLE.booleanValue())))
            .andExpect(jsonPath("$.[*].availableFromDate").value(hasItem(DEFAULT_AVAILABLE_FROM_DATE.toString())))
            .andExpect(jsonPath("$.[*].availableToDate").value(hasItem(DEFAULT_AVAILABLE_TO_DATE.toString())))
            .andExpect(jsonPath("$.[*].isShippingAllowed").value(hasItem(DEFAULT_IS_SHIPPING_ALLOWED.booleanValue())))
            .andExpect(jsonPath("$.[*].isCodAllowed").value(hasItem(DEFAULT_IS_COD_ALLOWED.booleanValue())))
            .andExpect(jsonPath("$.[*].deliveryTime").value(hasItem(DEFAULT_DELIVERY_TIME)))
            .andExpect(jsonPath("$.[*].shippingCost").value(hasItem(sameNumber(DEFAULT_SHIPPING_COST))))
            .andExpect(jsonPath("$.[*].freeShippingThreshold").value(hasItem(sameNumber(DEFAULT_FREE_SHIPPING_THRESHOLD))))
            .andExpect(jsonPath("$.[*].taxRate").value(hasItem(DEFAULT_TAX_RATE.doubleValue())))
            .andExpect(jsonPath("$.[*].customDuty").value(hasItem(DEFAULT_CUSTOM_DUTY.doubleValue())))
            .andExpect(jsonPath("$.[*].importRestrictions").value(hasItem(DEFAULT_IMPORT_RESTRICTIONS)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }
}
