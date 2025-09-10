package com.ecom.web.rest;

import static com.ecom.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.OrderAdjustment;
import com.ecom.domain.User;
import com.ecom.domain.enumeration.AdjustmentScope;
import com.ecom.domain.enumeration.AdjustmentType;
import com.ecom.repository.OrderAdjustmentRepository;
import com.ecom.repository.search.OrderAdjustmentSearchRepository;
import com.ecom.service.dto.OrderAdjustmentDTO;
import com.ecom.service.mapper.OrderAdjustmentMapper;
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
 * Integration tests for the {@link OrderAdjustmentResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class OrderAdjustmentResourceIT {

    private static final AdjustmentType DEFAULT_ADJUSTMENT_TYPE = AdjustmentType.DISCOUNT;
    private static final AdjustmentType UPDATED_ADJUSTMENT_TYPE = AdjustmentType.SURCHARGE;

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final BigDecimal DEFAULT_AMOUNT = new BigDecimal(1);
    private static final BigDecimal UPDATED_AMOUNT = new BigDecimal(2);

    private static final Double DEFAULT_PERCENTAGE = 0D;
    private static final Double UPDATED_PERCENTAGE = 1D;

    private static final Boolean DEFAULT_IS_PERCENTAGE = false;
    private static final Boolean UPDATED_IS_PERCENTAGE = true;

    private static final AdjustmentScope DEFAULT_ADJUSTMENT_SCOPE = AdjustmentScope.ORDER_LEVEL;
    private static final AdjustmentScope UPDATED_ADJUSTMENT_SCOPE = AdjustmentScope.ITEM_LEVEL;

    private static final Integer DEFAULT_PRIORITY = 1;
    private static final Integer UPDATED_PRIORITY = 2;

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final Boolean DEFAULT_IS_AUTO_APPLIED = false;
    private static final Boolean UPDATED_IS_AUTO_APPLIED = true;

    private static final String DEFAULT_CONDITIONS = "AAAAAAAAAA";
    private static final String UPDATED_CONDITIONS = "BBBBBBBBBB";

    private static final Integer DEFAULT_MAX_USAGE_COUNT = 1;
    private static final Integer UPDATED_MAX_USAGE_COUNT = 2;

    private static final Integer DEFAULT_CURRENT_USAGE_COUNT = 0;
    private static final Integer UPDATED_CURRENT_USAGE_COUNT = 1;

    private static final String DEFAULT_APPLICABLE_USER_TYPES = "AAAAAAAAAA";
    private static final String UPDATED_APPLICABLE_USER_TYPES = "BBBBBBBBBB";

    private static final BigDecimal DEFAULT_MINIMUM_ORDER_VALUE = new BigDecimal(0);
    private static final BigDecimal UPDATED_MINIMUM_ORDER_VALUE = new BigDecimal(1);

    private static final BigDecimal DEFAULT_MAXIMUM_DISCOUNT_AMOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_MAXIMUM_DISCOUNT_AMOUNT = new BigDecimal(1);

    private static final Instant DEFAULT_START_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_START_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_END_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_END_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_APPROVED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_APPROVED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_MODIFIED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_MODIFIED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/order-adjustments";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/order-adjustments";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private OrderAdjustmentRepository orderAdjustmentRepository;

    @Autowired
    private OrderAdjustmentMapper orderAdjustmentMapper;

    @Autowired
    private OrderAdjustmentSearchRepository orderAdjustmentSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restOrderAdjustmentMockMvc;

    private OrderAdjustment orderAdjustment;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static OrderAdjustment createEntity(EntityManager em) {
        OrderAdjustment orderAdjustment = new OrderAdjustment()
            .adjustmentType(DEFAULT_ADJUSTMENT_TYPE)
            .name(DEFAULT_NAME)
            .description(DEFAULT_DESCRIPTION)
            .amount(DEFAULT_AMOUNT)
            .percentage(DEFAULT_PERCENTAGE)
            .isPercentage(DEFAULT_IS_PERCENTAGE)
            .adjustmentScope(DEFAULT_ADJUSTMENT_SCOPE)
            .priority(DEFAULT_PRIORITY)
            .isActive(DEFAULT_IS_ACTIVE)
            .isAutoApplied(DEFAULT_IS_AUTO_APPLIED)
            .conditions(DEFAULT_CONDITIONS)
            .maxUsageCount(DEFAULT_MAX_USAGE_COUNT)
            .currentUsageCount(DEFAULT_CURRENT_USAGE_COUNT)
            .applicableUserTypes(DEFAULT_APPLICABLE_USER_TYPES)
            .minimumOrderValue(DEFAULT_MINIMUM_ORDER_VALUE)
            .maximumDiscountAmount(DEFAULT_MAXIMUM_DISCOUNT_AMOUNT)
            .startDate(DEFAULT_START_DATE)
            .endDate(DEFAULT_END_DATE)
            .approvedAt(DEFAULT_APPROVED_AT)
            .createdDate(DEFAULT_CREATED_DATE)
            .modifiedDate(DEFAULT_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        orderAdjustment.setCreatedBy(user);
        return orderAdjustment;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static OrderAdjustment createUpdatedEntity(EntityManager em) {
        OrderAdjustment orderAdjustment = new OrderAdjustment()
            .adjustmentType(UPDATED_ADJUSTMENT_TYPE)
            .name(UPDATED_NAME)
            .description(UPDATED_DESCRIPTION)
            .amount(UPDATED_AMOUNT)
            .percentage(UPDATED_PERCENTAGE)
            .isPercentage(UPDATED_IS_PERCENTAGE)
            .adjustmentScope(UPDATED_ADJUSTMENT_SCOPE)
            .priority(UPDATED_PRIORITY)
            .isActive(UPDATED_IS_ACTIVE)
            .isAutoApplied(UPDATED_IS_AUTO_APPLIED)
            .conditions(UPDATED_CONDITIONS)
            .maxUsageCount(UPDATED_MAX_USAGE_COUNT)
            .currentUsageCount(UPDATED_CURRENT_USAGE_COUNT)
            .applicableUserTypes(UPDATED_APPLICABLE_USER_TYPES)
            .minimumOrderValue(UPDATED_MINIMUM_ORDER_VALUE)
            .maximumDiscountAmount(UPDATED_MAXIMUM_DISCOUNT_AMOUNT)
            .startDate(UPDATED_START_DATE)
            .endDate(UPDATED_END_DATE)
            .approvedAt(UPDATED_APPROVED_AT)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        orderAdjustment.setCreatedBy(user);
        return orderAdjustment;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        orderAdjustmentSearchRepository.deleteAll();
        assertThat(orderAdjustmentSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        orderAdjustment = createEntity(em);
    }

    @Test
    @Transactional
    void createOrderAdjustment() throws Exception {
        int databaseSizeBeforeCreate = orderAdjustmentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        // Create the OrderAdjustment
        OrderAdjustmentDTO orderAdjustmentDTO = orderAdjustmentMapper.toDto(orderAdjustment);
        restOrderAdjustmentMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderAdjustmentDTO))
            )
            .andExpect(status().isCreated());

        // Validate the OrderAdjustment in the database
        List<OrderAdjustment> orderAdjustmentList = orderAdjustmentRepository.findAll();
        assertThat(orderAdjustmentList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        OrderAdjustment testOrderAdjustment = orderAdjustmentList.get(orderAdjustmentList.size() - 1);
        assertThat(testOrderAdjustment.getAdjustmentType()).isEqualTo(DEFAULT_ADJUSTMENT_TYPE);
        assertThat(testOrderAdjustment.getName()).isEqualTo(DEFAULT_NAME);
        assertThat(testOrderAdjustment.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testOrderAdjustment.getAmount()).isEqualByComparingTo(DEFAULT_AMOUNT);
        assertThat(testOrderAdjustment.getPercentage()).isEqualTo(DEFAULT_PERCENTAGE);
        assertThat(testOrderAdjustment.getIsPercentage()).isEqualTo(DEFAULT_IS_PERCENTAGE);
        assertThat(testOrderAdjustment.getAdjustmentScope()).isEqualTo(DEFAULT_ADJUSTMENT_SCOPE);
        assertThat(testOrderAdjustment.getPriority()).isEqualTo(DEFAULT_PRIORITY);
        assertThat(testOrderAdjustment.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testOrderAdjustment.getIsAutoApplied()).isEqualTo(DEFAULT_IS_AUTO_APPLIED);
        assertThat(testOrderAdjustment.getConditions()).isEqualTo(DEFAULT_CONDITIONS);
        assertThat(testOrderAdjustment.getMaxUsageCount()).isEqualTo(DEFAULT_MAX_USAGE_COUNT);
        assertThat(testOrderAdjustment.getCurrentUsageCount()).isEqualTo(DEFAULT_CURRENT_USAGE_COUNT);
        assertThat(testOrderAdjustment.getApplicableUserTypes()).isEqualTo(DEFAULT_APPLICABLE_USER_TYPES);
        assertThat(testOrderAdjustment.getMinimumOrderValue()).isEqualByComparingTo(DEFAULT_MINIMUM_ORDER_VALUE);
        assertThat(testOrderAdjustment.getMaximumDiscountAmount()).isEqualByComparingTo(DEFAULT_MAXIMUM_DISCOUNT_AMOUNT);
        assertThat(testOrderAdjustment.getStartDate()).isEqualTo(DEFAULT_START_DATE);
        assertThat(testOrderAdjustment.getEndDate()).isEqualTo(DEFAULT_END_DATE);
        assertThat(testOrderAdjustment.getApprovedAt()).isEqualTo(DEFAULT_APPROVED_AT);
        assertThat(testOrderAdjustment.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testOrderAdjustment.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void createOrderAdjustmentWithExistingId() throws Exception {
        // Create the OrderAdjustment with an existing ID
        orderAdjustment.setId(1L);
        OrderAdjustmentDTO orderAdjustmentDTO = orderAdjustmentMapper.toDto(orderAdjustment);

        int databaseSizeBeforeCreate = orderAdjustmentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restOrderAdjustmentMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderAdjustmentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OrderAdjustment in the database
        List<OrderAdjustment> orderAdjustmentList = orderAdjustmentRepository.findAll();
        assertThat(orderAdjustmentList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkAdjustmentTypeIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderAdjustmentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        // set the field null
        orderAdjustment.setAdjustmentType(null);

        // Create the OrderAdjustment, which fails.
        OrderAdjustmentDTO orderAdjustmentDTO = orderAdjustmentMapper.toDto(orderAdjustment);

        restOrderAdjustmentMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderAdjustmentDTO))
            )
            .andExpect(status().isBadRequest());

        List<OrderAdjustment> orderAdjustmentList = orderAdjustmentRepository.findAll();
        assertThat(orderAdjustmentList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderAdjustmentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        // set the field null
        orderAdjustment.setName(null);

        // Create the OrderAdjustment, which fails.
        OrderAdjustmentDTO orderAdjustmentDTO = orderAdjustmentMapper.toDto(orderAdjustment);

        restOrderAdjustmentMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderAdjustmentDTO))
            )
            .andExpect(status().isBadRequest());

        List<OrderAdjustment> orderAdjustmentList = orderAdjustmentRepository.findAll();
        assertThat(orderAdjustmentList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkAmountIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderAdjustmentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        // set the field null
        orderAdjustment.setAmount(null);

        // Create the OrderAdjustment, which fails.
        OrderAdjustmentDTO orderAdjustmentDTO = orderAdjustmentMapper.toDto(orderAdjustment);

        restOrderAdjustmentMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderAdjustmentDTO))
            )
            .andExpect(status().isBadRequest());

        List<OrderAdjustment> orderAdjustmentList = orderAdjustmentRepository.findAll();
        assertThat(orderAdjustmentList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsPercentageIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderAdjustmentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        // set the field null
        orderAdjustment.setIsPercentage(null);

        // Create the OrderAdjustment, which fails.
        OrderAdjustmentDTO orderAdjustmentDTO = orderAdjustmentMapper.toDto(orderAdjustment);

        restOrderAdjustmentMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderAdjustmentDTO))
            )
            .andExpect(status().isBadRequest());

        List<OrderAdjustment> orderAdjustmentList = orderAdjustmentRepository.findAll();
        assertThat(orderAdjustmentList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkAdjustmentScopeIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderAdjustmentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        // set the field null
        orderAdjustment.setAdjustmentScope(null);

        // Create the OrderAdjustment, which fails.
        OrderAdjustmentDTO orderAdjustmentDTO = orderAdjustmentMapper.toDto(orderAdjustment);

        restOrderAdjustmentMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderAdjustmentDTO))
            )
            .andExpect(status().isBadRequest());

        List<OrderAdjustment> orderAdjustmentList = orderAdjustmentRepository.findAll();
        assertThat(orderAdjustmentList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderAdjustmentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        // set the field null
        orderAdjustment.setIsActive(null);

        // Create the OrderAdjustment, which fails.
        OrderAdjustmentDTO orderAdjustmentDTO = orderAdjustmentMapper.toDto(orderAdjustment);

        restOrderAdjustmentMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderAdjustmentDTO))
            )
            .andExpect(status().isBadRequest());

        List<OrderAdjustment> orderAdjustmentList = orderAdjustmentRepository.findAll();
        assertThat(orderAdjustmentList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderAdjustmentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        // set the field null
        orderAdjustment.setCreatedDate(null);

        // Create the OrderAdjustment, which fails.
        OrderAdjustmentDTO orderAdjustmentDTO = orderAdjustmentMapper.toDto(orderAdjustment);

        restOrderAdjustmentMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderAdjustmentDTO))
            )
            .andExpect(status().isBadRequest());

        List<OrderAdjustment> orderAdjustmentList = orderAdjustmentRepository.findAll();
        assertThat(orderAdjustmentList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllOrderAdjustments() throws Exception {
        // Initialize the database
        orderAdjustmentRepository.saveAndFlush(orderAdjustment);

        // Get all the orderAdjustmentList
        restOrderAdjustmentMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(orderAdjustment.getId().intValue())))
            .andExpect(jsonPath("$.[*].adjustmentType").value(hasItem(DEFAULT_ADJUSTMENT_TYPE.toString())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].amount").value(hasItem(sameNumber(DEFAULT_AMOUNT))))
            .andExpect(jsonPath("$.[*].percentage").value(hasItem(DEFAULT_PERCENTAGE.doubleValue())))
            .andExpect(jsonPath("$.[*].isPercentage").value(hasItem(DEFAULT_IS_PERCENTAGE.booleanValue())))
            .andExpect(jsonPath("$.[*].adjustmentScope").value(hasItem(DEFAULT_ADJUSTMENT_SCOPE.toString())))
            .andExpect(jsonPath("$.[*].priority").value(hasItem(DEFAULT_PRIORITY)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].isAutoApplied").value(hasItem(DEFAULT_IS_AUTO_APPLIED.booleanValue())))
            .andExpect(jsonPath("$.[*].conditions").value(hasItem(DEFAULT_CONDITIONS)))
            .andExpect(jsonPath("$.[*].maxUsageCount").value(hasItem(DEFAULT_MAX_USAGE_COUNT)))
            .andExpect(jsonPath("$.[*].currentUsageCount").value(hasItem(DEFAULT_CURRENT_USAGE_COUNT)))
            .andExpect(jsonPath("$.[*].applicableUserTypes").value(hasItem(DEFAULT_APPLICABLE_USER_TYPES)))
            .andExpect(jsonPath("$.[*].minimumOrderValue").value(hasItem(sameNumber(DEFAULT_MINIMUM_ORDER_VALUE))))
            .andExpect(jsonPath("$.[*].maximumDiscountAmount").value(hasItem(sameNumber(DEFAULT_MAXIMUM_DISCOUNT_AMOUNT))))
            .andExpect(jsonPath("$.[*].startDate").value(hasItem(DEFAULT_START_DATE.toString())))
            .andExpect(jsonPath("$.[*].endDate").value(hasItem(DEFAULT_END_DATE.toString())))
            .andExpect(jsonPath("$.[*].approvedAt").value(hasItem(DEFAULT_APPROVED_AT.toString())))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }

    @Test
    @Transactional
    void getOrderAdjustment() throws Exception {
        // Initialize the database
        orderAdjustmentRepository.saveAndFlush(orderAdjustment);

        // Get the orderAdjustment
        restOrderAdjustmentMockMvc
            .perform(get(ENTITY_API_URL_ID, orderAdjustment.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(orderAdjustment.getId().intValue()))
            .andExpect(jsonPath("$.adjustmentType").value(DEFAULT_ADJUSTMENT_TYPE.toString()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.amount").value(sameNumber(DEFAULT_AMOUNT)))
            .andExpect(jsonPath("$.percentage").value(DEFAULT_PERCENTAGE.doubleValue()))
            .andExpect(jsonPath("$.isPercentage").value(DEFAULT_IS_PERCENTAGE.booleanValue()))
            .andExpect(jsonPath("$.adjustmentScope").value(DEFAULT_ADJUSTMENT_SCOPE.toString()))
            .andExpect(jsonPath("$.priority").value(DEFAULT_PRIORITY))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.isAutoApplied").value(DEFAULT_IS_AUTO_APPLIED.booleanValue()))
            .andExpect(jsonPath("$.conditions").value(DEFAULT_CONDITIONS))
            .andExpect(jsonPath("$.maxUsageCount").value(DEFAULT_MAX_USAGE_COUNT))
            .andExpect(jsonPath("$.currentUsageCount").value(DEFAULT_CURRENT_USAGE_COUNT))
            .andExpect(jsonPath("$.applicableUserTypes").value(DEFAULT_APPLICABLE_USER_TYPES))
            .andExpect(jsonPath("$.minimumOrderValue").value(sameNumber(DEFAULT_MINIMUM_ORDER_VALUE)))
            .andExpect(jsonPath("$.maximumDiscountAmount").value(sameNumber(DEFAULT_MAXIMUM_DISCOUNT_AMOUNT)))
            .andExpect(jsonPath("$.startDate").value(DEFAULT_START_DATE.toString()))
            .andExpect(jsonPath("$.endDate").value(DEFAULT_END_DATE.toString()))
            .andExpect(jsonPath("$.approvedAt").value(DEFAULT_APPROVED_AT.toString()))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.modifiedDate").value(DEFAULT_MODIFIED_DATE.toString()));
    }

    @Test
    @Transactional
    void getNonExistingOrderAdjustment() throws Exception {
        // Get the orderAdjustment
        restOrderAdjustmentMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingOrderAdjustment() throws Exception {
        // Initialize the database
        orderAdjustmentRepository.saveAndFlush(orderAdjustment);

        int databaseSizeBeforeUpdate = orderAdjustmentRepository.findAll().size();
        orderAdjustmentSearchRepository.save(orderAdjustment);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());

        // Update the orderAdjustment
        OrderAdjustment updatedOrderAdjustment = orderAdjustmentRepository.findById(orderAdjustment.getId()).get();
        // Disconnect from session so that the updates on updatedOrderAdjustment are not directly saved in db
        em.detach(updatedOrderAdjustment);
        updatedOrderAdjustment
            .adjustmentType(UPDATED_ADJUSTMENT_TYPE)
            .name(UPDATED_NAME)
            .description(UPDATED_DESCRIPTION)
            .amount(UPDATED_AMOUNT)
            .percentage(UPDATED_PERCENTAGE)
            .isPercentage(UPDATED_IS_PERCENTAGE)
            .adjustmentScope(UPDATED_ADJUSTMENT_SCOPE)
            .priority(UPDATED_PRIORITY)
            .isActive(UPDATED_IS_ACTIVE)
            .isAutoApplied(UPDATED_IS_AUTO_APPLIED)
            .conditions(UPDATED_CONDITIONS)
            .maxUsageCount(UPDATED_MAX_USAGE_COUNT)
            .currentUsageCount(UPDATED_CURRENT_USAGE_COUNT)
            .applicableUserTypes(UPDATED_APPLICABLE_USER_TYPES)
            .minimumOrderValue(UPDATED_MINIMUM_ORDER_VALUE)
            .maximumDiscountAmount(UPDATED_MAXIMUM_DISCOUNT_AMOUNT)
            .startDate(UPDATED_START_DATE)
            .endDate(UPDATED_END_DATE)
            .approvedAt(UPDATED_APPROVED_AT)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        OrderAdjustmentDTO orderAdjustmentDTO = orderAdjustmentMapper.toDto(updatedOrderAdjustment);

        restOrderAdjustmentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, orderAdjustmentDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(orderAdjustmentDTO))
            )
            .andExpect(status().isOk());

        // Validate the OrderAdjustment in the database
        List<OrderAdjustment> orderAdjustmentList = orderAdjustmentRepository.findAll();
        assertThat(orderAdjustmentList).hasSize(databaseSizeBeforeUpdate);
        OrderAdjustment testOrderAdjustment = orderAdjustmentList.get(orderAdjustmentList.size() - 1);
        assertThat(testOrderAdjustment.getAdjustmentType()).isEqualTo(UPDATED_ADJUSTMENT_TYPE);
        assertThat(testOrderAdjustment.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testOrderAdjustment.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testOrderAdjustment.getAmount()).isEqualByComparingTo(UPDATED_AMOUNT);
        assertThat(testOrderAdjustment.getPercentage()).isEqualTo(UPDATED_PERCENTAGE);
        assertThat(testOrderAdjustment.getIsPercentage()).isEqualTo(UPDATED_IS_PERCENTAGE);
        assertThat(testOrderAdjustment.getAdjustmentScope()).isEqualTo(UPDATED_ADJUSTMENT_SCOPE);
        assertThat(testOrderAdjustment.getPriority()).isEqualTo(UPDATED_PRIORITY);
        assertThat(testOrderAdjustment.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testOrderAdjustment.getIsAutoApplied()).isEqualTo(UPDATED_IS_AUTO_APPLIED);
        assertThat(testOrderAdjustment.getConditions()).isEqualTo(UPDATED_CONDITIONS);
        assertThat(testOrderAdjustment.getMaxUsageCount()).isEqualTo(UPDATED_MAX_USAGE_COUNT);
        assertThat(testOrderAdjustment.getCurrentUsageCount()).isEqualTo(UPDATED_CURRENT_USAGE_COUNT);
        assertThat(testOrderAdjustment.getApplicableUserTypes()).isEqualTo(UPDATED_APPLICABLE_USER_TYPES);
        assertThat(testOrderAdjustment.getMinimumOrderValue()).isEqualByComparingTo(UPDATED_MINIMUM_ORDER_VALUE);
        assertThat(testOrderAdjustment.getMaximumDiscountAmount()).isEqualByComparingTo(UPDATED_MAXIMUM_DISCOUNT_AMOUNT);
        assertThat(testOrderAdjustment.getStartDate()).isEqualTo(UPDATED_START_DATE);
        assertThat(testOrderAdjustment.getEndDate()).isEqualTo(UPDATED_END_DATE);
        assertThat(testOrderAdjustment.getApprovedAt()).isEqualTo(UPDATED_APPROVED_AT);
        assertThat(testOrderAdjustment.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testOrderAdjustment.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<OrderAdjustment> orderAdjustmentSearchList = IterableUtils.toList(orderAdjustmentSearchRepository.findAll());
                OrderAdjustment testOrderAdjustmentSearch = orderAdjustmentSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testOrderAdjustmentSearch.getAdjustmentType()).isEqualTo(UPDATED_ADJUSTMENT_TYPE);
                assertThat(testOrderAdjustmentSearch.getName()).isEqualTo(UPDATED_NAME);
                assertThat(testOrderAdjustmentSearch.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
                assertThat(testOrderAdjustmentSearch.getAmount()).isEqualByComparingTo(UPDATED_AMOUNT);
                assertThat(testOrderAdjustmentSearch.getPercentage()).isEqualTo(UPDATED_PERCENTAGE);
                assertThat(testOrderAdjustmentSearch.getIsPercentage()).isEqualTo(UPDATED_IS_PERCENTAGE);
                assertThat(testOrderAdjustmentSearch.getAdjustmentScope()).isEqualTo(UPDATED_ADJUSTMENT_SCOPE);
                assertThat(testOrderAdjustmentSearch.getPriority()).isEqualTo(UPDATED_PRIORITY);
                assertThat(testOrderAdjustmentSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testOrderAdjustmentSearch.getIsAutoApplied()).isEqualTo(UPDATED_IS_AUTO_APPLIED);
                assertThat(testOrderAdjustmentSearch.getConditions()).isEqualTo(UPDATED_CONDITIONS);
                assertThat(testOrderAdjustmentSearch.getMaxUsageCount()).isEqualTo(UPDATED_MAX_USAGE_COUNT);
                assertThat(testOrderAdjustmentSearch.getCurrentUsageCount()).isEqualTo(UPDATED_CURRENT_USAGE_COUNT);
                assertThat(testOrderAdjustmentSearch.getApplicableUserTypes()).isEqualTo(UPDATED_APPLICABLE_USER_TYPES);
                assertThat(testOrderAdjustmentSearch.getMinimumOrderValue()).isEqualByComparingTo(UPDATED_MINIMUM_ORDER_VALUE);
                assertThat(testOrderAdjustmentSearch.getMaximumDiscountAmount()).isEqualByComparingTo(UPDATED_MAXIMUM_DISCOUNT_AMOUNT);
                assertThat(testOrderAdjustmentSearch.getStartDate()).isEqualTo(UPDATED_START_DATE);
                assertThat(testOrderAdjustmentSearch.getEndDate()).isEqualTo(UPDATED_END_DATE);
                assertThat(testOrderAdjustmentSearch.getApprovedAt()).isEqualTo(UPDATED_APPROVED_AT);
                assertThat(testOrderAdjustmentSearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testOrderAdjustmentSearch.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
            });
    }

    @Test
    @Transactional
    void putNonExistingOrderAdjustment() throws Exception {
        int databaseSizeBeforeUpdate = orderAdjustmentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        orderAdjustment.setId(count.incrementAndGet());

        // Create the OrderAdjustment
        OrderAdjustmentDTO orderAdjustmentDTO = orderAdjustmentMapper.toDto(orderAdjustment);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restOrderAdjustmentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, orderAdjustmentDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(orderAdjustmentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OrderAdjustment in the database
        List<OrderAdjustment> orderAdjustmentList = orderAdjustmentRepository.findAll();
        assertThat(orderAdjustmentList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchOrderAdjustment() throws Exception {
        int databaseSizeBeforeUpdate = orderAdjustmentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        orderAdjustment.setId(count.incrementAndGet());

        // Create the OrderAdjustment
        OrderAdjustmentDTO orderAdjustmentDTO = orderAdjustmentMapper.toDto(orderAdjustment);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOrderAdjustmentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(orderAdjustmentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OrderAdjustment in the database
        List<OrderAdjustment> orderAdjustmentList = orderAdjustmentRepository.findAll();
        assertThat(orderAdjustmentList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamOrderAdjustment() throws Exception {
        int databaseSizeBeforeUpdate = orderAdjustmentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        orderAdjustment.setId(count.incrementAndGet());

        // Create the OrderAdjustment
        OrderAdjustmentDTO orderAdjustmentDTO = orderAdjustmentMapper.toDto(orderAdjustment);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOrderAdjustmentMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderAdjustmentDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the OrderAdjustment in the database
        List<OrderAdjustment> orderAdjustmentList = orderAdjustmentRepository.findAll();
        assertThat(orderAdjustmentList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateOrderAdjustmentWithPatch() throws Exception {
        // Initialize the database
        orderAdjustmentRepository.saveAndFlush(orderAdjustment);

        int databaseSizeBeforeUpdate = orderAdjustmentRepository.findAll().size();

        // Update the orderAdjustment using partial update
        OrderAdjustment partialUpdatedOrderAdjustment = new OrderAdjustment();
        partialUpdatedOrderAdjustment.setId(orderAdjustment.getId());

        partialUpdatedOrderAdjustment
            .description(UPDATED_DESCRIPTION)
            .minimumOrderValue(UPDATED_MINIMUM_ORDER_VALUE)
            .maximumDiscountAmount(UPDATED_MAXIMUM_DISCOUNT_AMOUNT)
            .startDate(UPDATED_START_DATE);

        restOrderAdjustmentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedOrderAdjustment.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedOrderAdjustment))
            )
            .andExpect(status().isOk());

        // Validate the OrderAdjustment in the database
        List<OrderAdjustment> orderAdjustmentList = orderAdjustmentRepository.findAll();
        assertThat(orderAdjustmentList).hasSize(databaseSizeBeforeUpdate);
        OrderAdjustment testOrderAdjustment = orderAdjustmentList.get(orderAdjustmentList.size() - 1);
        assertThat(testOrderAdjustment.getAdjustmentType()).isEqualTo(DEFAULT_ADJUSTMENT_TYPE);
        assertThat(testOrderAdjustment.getName()).isEqualTo(DEFAULT_NAME);
        assertThat(testOrderAdjustment.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testOrderAdjustment.getAmount()).isEqualByComparingTo(DEFAULT_AMOUNT);
        assertThat(testOrderAdjustment.getPercentage()).isEqualTo(DEFAULT_PERCENTAGE);
        assertThat(testOrderAdjustment.getIsPercentage()).isEqualTo(DEFAULT_IS_PERCENTAGE);
        assertThat(testOrderAdjustment.getAdjustmentScope()).isEqualTo(DEFAULT_ADJUSTMENT_SCOPE);
        assertThat(testOrderAdjustment.getPriority()).isEqualTo(DEFAULT_PRIORITY);
        assertThat(testOrderAdjustment.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testOrderAdjustment.getIsAutoApplied()).isEqualTo(DEFAULT_IS_AUTO_APPLIED);
        assertThat(testOrderAdjustment.getConditions()).isEqualTo(DEFAULT_CONDITIONS);
        assertThat(testOrderAdjustment.getMaxUsageCount()).isEqualTo(DEFAULT_MAX_USAGE_COUNT);
        assertThat(testOrderAdjustment.getCurrentUsageCount()).isEqualTo(DEFAULT_CURRENT_USAGE_COUNT);
        assertThat(testOrderAdjustment.getApplicableUserTypes()).isEqualTo(DEFAULT_APPLICABLE_USER_TYPES);
        assertThat(testOrderAdjustment.getMinimumOrderValue()).isEqualByComparingTo(UPDATED_MINIMUM_ORDER_VALUE);
        assertThat(testOrderAdjustment.getMaximumDiscountAmount()).isEqualByComparingTo(UPDATED_MAXIMUM_DISCOUNT_AMOUNT);
        assertThat(testOrderAdjustment.getStartDate()).isEqualTo(UPDATED_START_DATE);
        assertThat(testOrderAdjustment.getEndDate()).isEqualTo(DEFAULT_END_DATE);
        assertThat(testOrderAdjustment.getApprovedAt()).isEqualTo(DEFAULT_APPROVED_AT);
        assertThat(testOrderAdjustment.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testOrderAdjustment.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void fullUpdateOrderAdjustmentWithPatch() throws Exception {
        // Initialize the database
        orderAdjustmentRepository.saveAndFlush(orderAdjustment);

        int databaseSizeBeforeUpdate = orderAdjustmentRepository.findAll().size();

        // Update the orderAdjustment using partial update
        OrderAdjustment partialUpdatedOrderAdjustment = new OrderAdjustment();
        partialUpdatedOrderAdjustment.setId(orderAdjustment.getId());

        partialUpdatedOrderAdjustment
            .adjustmentType(UPDATED_ADJUSTMENT_TYPE)
            .name(UPDATED_NAME)
            .description(UPDATED_DESCRIPTION)
            .amount(UPDATED_AMOUNT)
            .percentage(UPDATED_PERCENTAGE)
            .isPercentage(UPDATED_IS_PERCENTAGE)
            .adjustmentScope(UPDATED_ADJUSTMENT_SCOPE)
            .priority(UPDATED_PRIORITY)
            .isActive(UPDATED_IS_ACTIVE)
            .isAutoApplied(UPDATED_IS_AUTO_APPLIED)
            .conditions(UPDATED_CONDITIONS)
            .maxUsageCount(UPDATED_MAX_USAGE_COUNT)
            .currentUsageCount(UPDATED_CURRENT_USAGE_COUNT)
            .applicableUserTypes(UPDATED_APPLICABLE_USER_TYPES)
            .minimumOrderValue(UPDATED_MINIMUM_ORDER_VALUE)
            .maximumDiscountAmount(UPDATED_MAXIMUM_DISCOUNT_AMOUNT)
            .startDate(UPDATED_START_DATE)
            .endDate(UPDATED_END_DATE)
            .approvedAt(UPDATED_APPROVED_AT)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restOrderAdjustmentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedOrderAdjustment.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedOrderAdjustment))
            )
            .andExpect(status().isOk());

        // Validate the OrderAdjustment in the database
        List<OrderAdjustment> orderAdjustmentList = orderAdjustmentRepository.findAll();
        assertThat(orderAdjustmentList).hasSize(databaseSizeBeforeUpdate);
        OrderAdjustment testOrderAdjustment = orderAdjustmentList.get(orderAdjustmentList.size() - 1);
        assertThat(testOrderAdjustment.getAdjustmentType()).isEqualTo(UPDATED_ADJUSTMENT_TYPE);
        assertThat(testOrderAdjustment.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testOrderAdjustment.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testOrderAdjustment.getAmount()).isEqualByComparingTo(UPDATED_AMOUNT);
        assertThat(testOrderAdjustment.getPercentage()).isEqualTo(UPDATED_PERCENTAGE);
        assertThat(testOrderAdjustment.getIsPercentage()).isEqualTo(UPDATED_IS_PERCENTAGE);
        assertThat(testOrderAdjustment.getAdjustmentScope()).isEqualTo(UPDATED_ADJUSTMENT_SCOPE);
        assertThat(testOrderAdjustment.getPriority()).isEqualTo(UPDATED_PRIORITY);
        assertThat(testOrderAdjustment.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testOrderAdjustment.getIsAutoApplied()).isEqualTo(UPDATED_IS_AUTO_APPLIED);
        assertThat(testOrderAdjustment.getConditions()).isEqualTo(UPDATED_CONDITIONS);
        assertThat(testOrderAdjustment.getMaxUsageCount()).isEqualTo(UPDATED_MAX_USAGE_COUNT);
        assertThat(testOrderAdjustment.getCurrentUsageCount()).isEqualTo(UPDATED_CURRENT_USAGE_COUNT);
        assertThat(testOrderAdjustment.getApplicableUserTypes()).isEqualTo(UPDATED_APPLICABLE_USER_TYPES);
        assertThat(testOrderAdjustment.getMinimumOrderValue()).isEqualByComparingTo(UPDATED_MINIMUM_ORDER_VALUE);
        assertThat(testOrderAdjustment.getMaximumDiscountAmount()).isEqualByComparingTo(UPDATED_MAXIMUM_DISCOUNT_AMOUNT);
        assertThat(testOrderAdjustment.getStartDate()).isEqualTo(UPDATED_START_DATE);
        assertThat(testOrderAdjustment.getEndDate()).isEqualTo(UPDATED_END_DATE);
        assertThat(testOrderAdjustment.getApprovedAt()).isEqualTo(UPDATED_APPROVED_AT);
        assertThat(testOrderAdjustment.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testOrderAdjustment.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void patchNonExistingOrderAdjustment() throws Exception {
        int databaseSizeBeforeUpdate = orderAdjustmentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        orderAdjustment.setId(count.incrementAndGet());

        // Create the OrderAdjustment
        OrderAdjustmentDTO orderAdjustmentDTO = orderAdjustmentMapper.toDto(orderAdjustment);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restOrderAdjustmentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, orderAdjustmentDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(orderAdjustmentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OrderAdjustment in the database
        List<OrderAdjustment> orderAdjustmentList = orderAdjustmentRepository.findAll();
        assertThat(orderAdjustmentList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchOrderAdjustment() throws Exception {
        int databaseSizeBeforeUpdate = orderAdjustmentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        orderAdjustment.setId(count.incrementAndGet());

        // Create the OrderAdjustment
        OrderAdjustmentDTO orderAdjustmentDTO = orderAdjustmentMapper.toDto(orderAdjustment);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOrderAdjustmentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(orderAdjustmentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OrderAdjustment in the database
        List<OrderAdjustment> orderAdjustmentList = orderAdjustmentRepository.findAll();
        assertThat(orderAdjustmentList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamOrderAdjustment() throws Exception {
        int databaseSizeBeforeUpdate = orderAdjustmentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        orderAdjustment.setId(count.incrementAndGet());

        // Create the OrderAdjustment
        OrderAdjustmentDTO orderAdjustmentDTO = orderAdjustmentMapper.toDto(orderAdjustment);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOrderAdjustmentMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(orderAdjustmentDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the OrderAdjustment in the database
        List<OrderAdjustment> orderAdjustmentList = orderAdjustmentRepository.findAll();
        assertThat(orderAdjustmentList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteOrderAdjustment() throws Exception {
        // Initialize the database
        orderAdjustmentRepository.saveAndFlush(orderAdjustment);
        orderAdjustmentRepository.save(orderAdjustment);
        orderAdjustmentSearchRepository.save(orderAdjustment);

        int databaseSizeBeforeDelete = orderAdjustmentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the orderAdjustment
        restOrderAdjustmentMockMvc
            .perform(delete(ENTITY_API_URL_ID, orderAdjustment.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<OrderAdjustment> orderAdjustmentList = orderAdjustmentRepository.findAll();
        assertThat(orderAdjustmentList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchOrderAdjustment() throws Exception {
        // Initialize the database
        orderAdjustment = orderAdjustmentRepository.saveAndFlush(orderAdjustment);
        orderAdjustmentSearchRepository.save(orderAdjustment);

        // Search the orderAdjustment
        restOrderAdjustmentMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + orderAdjustment.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(orderAdjustment.getId().intValue())))
            .andExpect(jsonPath("$.[*].adjustmentType").value(hasItem(DEFAULT_ADJUSTMENT_TYPE.toString())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].amount").value(hasItem(sameNumber(DEFAULT_AMOUNT))))
            .andExpect(jsonPath("$.[*].percentage").value(hasItem(DEFAULT_PERCENTAGE.doubleValue())))
            .andExpect(jsonPath("$.[*].isPercentage").value(hasItem(DEFAULT_IS_PERCENTAGE.booleanValue())))
            .andExpect(jsonPath("$.[*].adjustmentScope").value(hasItem(DEFAULT_ADJUSTMENT_SCOPE.toString())))
            .andExpect(jsonPath("$.[*].priority").value(hasItem(DEFAULT_PRIORITY)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].isAutoApplied").value(hasItem(DEFAULT_IS_AUTO_APPLIED.booleanValue())))
            .andExpect(jsonPath("$.[*].conditions").value(hasItem(DEFAULT_CONDITIONS)))
            .andExpect(jsonPath("$.[*].maxUsageCount").value(hasItem(DEFAULT_MAX_USAGE_COUNT)))
            .andExpect(jsonPath("$.[*].currentUsageCount").value(hasItem(DEFAULT_CURRENT_USAGE_COUNT)))
            .andExpect(jsonPath("$.[*].applicableUserTypes").value(hasItem(DEFAULT_APPLICABLE_USER_TYPES)))
            .andExpect(jsonPath("$.[*].minimumOrderValue").value(hasItem(sameNumber(DEFAULT_MINIMUM_ORDER_VALUE))))
            .andExpect(jsonPath("$.[*].maximumDiscountAmount").value(hasItem(sameNumber(DEFAULT_MAXIMUM_DISCOUNT_AMOUNT))))
            .andExpect(jsonPath("$.[*].startDate").value(hasItem(DEFAULT_START_DATE.toString())))
            .andExpect(jsonPath("$.[*].endDate").value(hasItem(DEFAULT_END_DATE.toString())))
            .andExpect(jsonPath("$.[*].approvedAt").value(hasItem(DEFAULT_APPROVED_AT.toString())))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }
}
