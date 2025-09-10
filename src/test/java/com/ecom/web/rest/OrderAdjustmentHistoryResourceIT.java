package com.ecom.web.rest;

import static com.ecom.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.OrderAdjustmentHistory;
import com.ecom.domain.User;
import com.ecom.repository.OrderAdjustmentHistoryRepository;
import com.ecom.repository.search.OrderAdjustmentHistorySearchRepository;
import com.ecom.service.dto.OrderAdjustmentHistoryDTO;
import com.ecom.service.mapper.OrderAdjustmentHistoryMapper;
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
 * Integration tests for the {@link OrderAdjustmentHistoryResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class OrderAdjustmentHistoryResourceIT {

    private static final BigDecimal DEFAULT_ORIGINAL_AMOUNT = new BigDecimal(1);
    private static final BigDecimal UPDATED_ORIGINAL_AMOUNT = new BigDecimal(2);

    private static final BigDecimal DEFAULT_ADJUSTED_AMOUNT = new BigDecimal(1);
    private static final BigDecimal UPDATED_ADJUSTED_AMOUNT = new BigDecimal(2);

    private static final BigDecimal DEFAULT_ADJUSTMENT_VALUE = new BigDecimal(1);
    private static final BigDecimal UPDATED_ADJUSTMENT_VALUE = new BigDecimal(2);

    private static final String DEFAULT_CALCULATION_DETAILS = "AAAAAAAAAA";
    private static final String UPDATED_CALCULATION_DETAILS = "BBBBBBBBBB";

    private static final Instant DEFAULT_APPLIED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_APPLIED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_REASON = "AAAAAAAAAA";
    private static final String UPDATED_REASON = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_REVERSED = false;
    private static final Boolean UPDATED_IS_REVERSED = true;

    private static final Instant DEFAULT_REVERSED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_REVERSED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_REVERSAL_REASON = "AAAAAAAAAA";
    private static final String UPDATED_REVERSAL_REASON = "BBBBBBBBBB";

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_MODIFIED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_MODIFIED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/order-adjustment-histories";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/order-adjustment-histories";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private OrderAdjustmentHistoryRepository orderAdjustmentHistoryRepository;

    @Autowired
    private OrderAdjustmentHistoryMapper orderAdjustmentHistoryMapper;

    @Autowired
    private OrderAdjustmentHistorySearchRepository orderAdjustmentHistorySearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restOrderAdjustmentHistoryMockMvc;

    private OrderAdjustmentHistory orderAdjustmentHistory;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static OrderAdjustmentHistory createEntity(EntityManager em) {
        OrderAdjustmentHistory orderAdjustmentHistory = new OrderAdjustmentHistory()
            .originalAmount(DEFAULT_ORIGINAL_AMOUNT)
            .adjustedAmount(DEFAULT_ADJUSTED_AMOUNT)
            .adjustmentValue(DEFAULT_ADJUSTMENT_VALUE)
            .calculationDetails(DEFAULT_CALCULATION_DETAILS)
            .appliedAt(DEFAULT_APPLIED_AT)
            .reason(DEFAULT_REASON)
            .isReversed(DEFAULT_IS_REVERSED)
            .reversedAt(DEFAULT_REVERSED_AT)
            .reversalReason(DEFAULT_REVERSAL_REASON)
            .createdDate(DEFAULT_CREATED_DATE)
            .modifiedDate(DEFAULT_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        orderAdjustmentHistory.setCreatedBy(user);
        return orderAdjustmentHistory;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static OrderAdjustmentHistory createUpdatedEntity(EntityManager em) {
        OrderAdjustmentHistory orderAdjustmentHistory = new OrderAdjustmentHistory()
            .originalAmount(UPDATED_ORIGINAL_AMOUNT)
            .adjustedAmount(UPDATED_ADJUSTED_AMOUNT)
            .adjustmentValue(UPDATED_ADJUSTMENT_VALUE)
            .calculationDetails(UPDATED_CALCULATION_DETAILS)
            .appliedAt(UPDATED_APPLIED_AT)
            .reason(UPDATED_REASON)
            .isReversed(UPDATED_IS_REVERSED)
            .reversedAt(UPDATED_REVERSED_AT)
            .reversalReason(UPDATED_REVERSAL_REASON)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        orderAdjustmentHistory.setCreatedBy(user);
        return orderAdjustmentHistory;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        orderAdjustmentHistorySearchRepository.deleteAll();
        assertThat(orderAdjustmentHistorySearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        orderAdjustmentHistory = createEntity(em);
    }

    @Test
    @Transactional
    void createOrderAdjustmentHistory() throws Exception {
        int databaseSizeBeforeCreate = orderAdjustmentHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());
        // Create the OrderAdjustmentHistory
        OrderAdjustmentHistoryDTO orderAdjustmentHistoryDTO = orderAdjustmentHistoryMapper.toDto(orderAdjustmentHistory);
        restOrderAdjustmentHistoryMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(orderAdjustmentHistoryDTO))
            )
            .andExpect(status().isCreated());

        // Validate the OrderAdjustmentHistory in the database
        List<OrderAdjustmentHistory> orderAdjustmentHistoryList = orderAdjustmentHistoryRepository.findAll();
        assertThat(orderAdjustmentHistoryList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        OrderAdjustmentHistory testOrderAdjustmentHistory = orderAdjustmentHistoryList.get(orderAdjustmentHistoryList.size() - 1);
        assertThat(testOrderAdjustmentHistory.getOriginalAmount()).isEqualByComparingTo(DEFAULT_ORIGINAL_AMOUNT);
        assertThat(testOrderAdjustmentHistory.getAdjustedAmount()).isEqualByComparingTo(DEFAULT_ADJUSTED_AMOUNT);
        assertThat(testOrderAdjustmentHistory.getAdjustmentValue()).isEqualByComparingTo(DEFAULT_ADJUSTMENT_VALUE);
        assertThat(testOrderAdjustmentHistory.getCalculationDetails()).isEqualTo(DEFAULT_CALCULATION_DETAILS);
        assertThat(testOrderAdjustmentHistory.getAppliedAt()).isEqualTo(DEFAULT_APPLIED_AT);
        assertThat(testOrderAdjustmentHistory.getReason()).isEqualTo(DEFAULT_REASON);
        assertThat(testOrderAdjustmentHistory.getIsReversed()).isEqualTo(DEFAULT_IS_REVERSED);
        assertThat(testOrderAdjustmentHistory.getReversedAt()).isEqualTo(DEFAULT_REVERSED_AT);
        assertThat(testOrderAdjustmentHistory.getReversalReason()).isEqualTo(DEFAULT_REVERSAL_REASON);
        assertThat(testOrderAdjustmentHistory.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testOrderAdjustmentHistory.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void createOrderAdjustmentHistoryWithExistingId() throws Exception {
        // Create the OrderAdjustmentHistory with an existing ID
        orderAdjustmentHistory.setId(1L);
        OrderAdjustmentHistoryDTO orderAdjustmentHistoryDTO = orderAdjustmentHistoryMapper.toDto(orderAdjustmentHistory);

        int databaseSizeBeforeCreate = orderAdjustmentHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restOrderAdjustmentHistoryMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(orderAdjustmentHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OrderAdjustmentHistory in the database
        List<OrderAdjustmentHistory> orderAdjustmentHistoryList = orderAdjustmentHistoryRepository.findAll();
        assertThat(orderAdjustmentHistoryList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkOriginalAmountIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderAdjustmentHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());
        // set the field null
        orderAdjustmentHistory.setOriginalAmount(null);

        // Create the OrderAdjustmentHistory, which fails.
        OrderAdjustmentHistoryDTO orderAdjustmentHistoryDTO = orderAdjustmentHistoryMapper.toDto(orderAdjustmentHistory);

        restOrderAdjustmentHistoryMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(orderAdjustmentHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        List<OrderAdjustmentHistory> orderAdjustmentHistoryList = orderAdjustmentHistoryRepository.findAll();
        assertThat(orderAdjustmentHistoryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkAdjustedAmountIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderAdjustmentHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());
        // set the field null
        orderAdjustmentHistory.setAdjustedAmount(null);

        // Create the OrderAdjustmentHistory, which fails.
        OrderAdjustmentHistoryDTO orderAdjustmentHistoryDTO = orderAdjustmentHistoryMapper.toDto(orderAdjustmentHistory);

        restOrderAdjustmentHistoryMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(orderAdjustmentHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        List<OrderAdjustmentHistory> orderAdjustmentHistoryList = orderAdjustmentHistoryRepository.findAll();
        assertThat(orderAdjustmentHistoryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkAdjustmentValueIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderAdjustmentHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());
        // set the field null
        orderAdjustmentHistory.setAdjustmentValue(null);

        // Create the OrderAdjustmentHistory, which fails.
        OrderAdjustmentHistoryDTO orderAdjustmentHistoryDTO = orderAdjustmentHistoryMapper.toDto(orderAdjustmentHistory);

        restOrderAdjustmentHistoryMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(orderAdjustmentHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        List<OrderAdjustmentHistory> orderAdjustmentHistoryList = orderAdjustmentHistoryRepository.findAll();
        assertThat(orderAdjustmentHistoryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkAppliedAtIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderAdjustmentHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());
        // set the field null
        orderAdjustmentHistory.setAppliedAt(null);

        // Create the OrderAdjustmentHistory, which fails.
        OrderAdjustmentHistoryDTO orderAdjustmentHistoryDTO = orderAdjustmentHistoryMapper.toDto(orderAdjustmentHistory);

        restOrderAdjustmentHistoryMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(orderAdjustmentHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        List<OrderAdjustmentHistory> orderAdjustmentHistoryList = orderAdjustmentHistoryRepository.findAll();
        assertThat(orderAdjustmentHistoryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderAdjustmentHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());
        // set the field null
        orderAdjustmentHistory.setCreatedDate(null);

        // Create the OrderAdjustmentHistory, which fails.
        OrderAdjustmentHistoryDTO orderAdjustmentHistoryDTO = orderAdjustmentHistoryMapper.toDto(orderAdjustmentHistory);

        restOrderAdjustmentHistoryMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(orderAdjustmentHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        List<OrderAdjustmentHistory> orderAdjustmentHistoryList = orderAdjustmentHistoryRepository.findAll();
        assertThat(orderAdjustmentHistoryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllOrderAdjustmentHistories() throws Exception {
        // Initialize the database
        orderAdjustmentHistoryRepository.saveAndFlush(orderAdjustmentHistory);

        // Get all the orderAdjustmentHistoryList
        restOrderAdjustmentHistoryMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(orderAdjustmentHistory.getId().intValue())))
            .andExpect(jsonPath("$.[*].originalAmount").value(hasItem(sameNumber(DEFAULT_ORIGINAL_AMOUNT))))
            .andExpect(jsonPath("$.[*].adjustedAmount").value(hasItem(sameNumber(DEFAULT_ADJUSTED_AMOUNT))))
            .andExpect(jsonPath("$.[*].adjustmentValue").value(hasItem(sameNumber(DEFAULT_ADJUSTMENT_VALUE))))
            .andExpect(jsonPath("$.[*].calculationDetails").value(hasItem(DEFAULT_CALCULATION_DETAILS)))
            .andExpect(jsonPath("$.[*].appliedAt").value(hasItem(DEFAULT_APPLIED_AT.toString())))
            .andExpect(jsonPath("$.[*].reason").value(hasItem(DEFAULT_REASON)))
            .andExpect(jsonPath("$.[*].isReversed").value(hasItem(DEFAULT_IS_REVERSED.booleanValue())))
            .andExpect(jsonPath("$.[*].reversedAt").value(hasItem(DEFAULT_REVERSED_AT.toString())))
            .andExpect(jsonPath("$.[*].reversalReason").value(hasItem(DEFAULT_REVERSAL_REASON)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }

    @Test
    @Transactional
    void getOrderAdjustmentHistory() throws Exception {
        // Initialize the database
        orderAdjustmentHistoryRepository.saveAndFlush(orderAdjustmentHistory);

        // Get the orderAdjustmentHistory
        restOrderAdjustmentHistoryMockMvc
            .perform(get(ENTITY_API_URL_ID, orderAdjustmentHistory.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(orderAdjustmentHistory.getId().intValue()))
            .andExpect(jsonPath("$.originalAmount").value(sameNumber(DEFAULT_ORIGINAL_AMOUNT)))
            .andExpect(jsonPath("$.adjustedAmount").value(sameNumber(DEFAULT_ADJUSTED_AMOUNT)))
            .andExpect(jsonPath("$.adjustmentValue").value(sameNumber(DEFAULT_ADJUSTMENT_VALUE)))
            .andExpect(jsonPath("$.calculationDetails").value(DEFAULT_CALCULATION_DETAILS))
            .andExpect(jsonPath("$.appliedAt").value(DEFAULT_APPLIED_AT.toString()))
            .andExpect(jsonPath("$.reason").value(DEFAULT_REASON))
            .andExpect(jsonPath("$.isReversed").value(DEFAULT_IS_REVERSED.booleanValue()))
            .andExpect(jsonPath("$.reversedAt").value(DEFAULT_REVERSED_AT.toString()))
            .andExpect(jsonPath("$.reversalReason").value(DEFAULT_REVERSAL_REASON))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.modifiedDate").value(DEFAULT_MODIFIED_DATE.toString()));
    }

    @Test
    @Transactional
    void getNonExistingOrderAdjustmentHistory() throws Exception {
        // Get the orderAdjustmentHistory
        restOrderAdjustmentHistoryMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingOrderAdjustmentHistory() throws Exception {
        // Initialize the database
        orderAdjustmentHistoryRepository.saveAndFlush(orderAdjustmentHistory);

        int databaseSizeBeforeUpdate = orderAdjustmentHistoryRepository.findAll().size();
        orderAdjustmentHistorySearchRepository.save(orderAdjustmentHistory);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());

        // Update the orderAdjustmentHistory
        OrderAdjustmentHistory updatedOrderAdjustmentHistory = orderAdjustmentHistoryRepository
            .findById(orderAdjustmentHistory.getId())
            .get();
        // Disconnect from session so that the updates on updatedOrderAdjustmentHistory are not directly saved in db
        em.detach(updatedOrderAdjustmentHistory);
        updatedOrderAdjustmentHistory
            .originalAmount(UPDATED_ORIGINAL_AMOUNT)
            .adjustedAmount(UPDATED_ADJUSTED_AMOUNT)
            .adjustmentValue(UPDATED_ADJUSTMENT_VALUE)
            .calculationDetails(UPDATED_CALCULATION_DETAILS)
            .appliedAt(UPDATED_APPLIED_AT)
            .reason(UPDATED_REASON)
            .isReversed(UPDATED_IS_REVERSED)
            .reversedAt(UPDATED_REVERSED_AT)
            .reversalReason(UPDATED_REVERSAL_REASON)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        OrderAdjustmentHistoryDTO orderAdjustmentHistoryDTO = orderAdjustmentHistoryMapper.toDto(updatedOrderAdjustmentHistory);

        restOrderAdjustmentHistoryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, orderAdjustmentHistoryDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(orderAdjustmentHistoryDTO))
            )
            .andExpect(status().isOk());

        // Validate the OrderAdjustmentHistory in the database
        List<OrderAdjustmentHistory> orderAdjustmentHistoryList = orderAdjustmentHistoryRepository.findAll();
        assertThat(orderAdjustmentHistoryList).hasSize(databaseSizeBeforeUpdate);
        OrderAdjustmentHistory testOrderAdjustmentHistory = orderAdjustmentHistoryList.get(orderAdjustmentHistoryList.size() - 1);
        assertThat(testOrderAdjustmentHistory.getOriginalAmount()).isEqualByComparingTo(UPDATED_ORIGINAL_AMOUNT);
        assertThat(testOrderAdjustmentHistory.getAdjustedAmount()).isEqualByComparingTo(UPDATED_ADJUSTED_AMOUNT);
        assertThat(testOrderAdjustmentHistory.getAdjustmentValue()).isEqualByComparingTo(UPDATED_ADJUSTMENT_VALUE);
        assertThat(testOrderAdjustmentHistory.getCalculationDetails()).isEqualTo(UPDATED_CALCULATION_DETAILS);
        assertThat(testOrderAdjustmentHistory.getAppliedAt()).isEqualTo(UPDATED_APPLIED_AT);
        assertThat(testOrderAdjustmentHistory.getReason()).isEqualTo(UPDATED_REASON);
        assertThat(testOrderAdjustmentHistory.getIsReversed()).isEqualTo(UPDATED_IS_REVERSED);
        assertThat(testOrderAdjustmentHistory.getReversedAt()).isEqualTo(UPDATED_REVERSED_AT);
        assertThat(testOrderAdjustmentHistory.getReversalReason()).isEqualTo(UPDATED_REVERSAL_REASON);
        assertThat(testOrderAdjustmentHistory.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testOrderAdjustmentHistory.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<OrderAdjustmentHistory> orderAdjustmentHistorySearchList = IterableUtils.toList(
                    orderAdjustmentHistorySearchRepository.findAll()
                );
                OrderAdjustmentHistory testOrderAdjustmentHistorySearch = orderAdjustmentHistorySearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testOrderAdjustmentHistorySearch.getOriginalAmount()).isEqualByComparingTo(UPDATED_ORIGINAL_AMOUNT);
                assertThat(testOrderAdjustmentHistorySearch.getAdjustedAmount()).isEqualByComparingTo(UPDATED_ADJUSTED_AMOUNT);
                assertThat(testOrderAdjustmentHistorySearch.getAdjustmentValue()).isEqualByComparingTo(UPDATED_ADJUSTMENT_VALUE);
                assertThat(testOrderAdjustmentHistorySearch.getCalculationDetails()).isEqualTo(UPDATED_CALCULATION_DETAILS);
                assertThat(testOrderAdjustmentHistorySearch.getAppliedAt()).isEqualTo(UPDATED_APPLIED_AT);
                assertThat(testOrderAdjustmentHistorySearch.getReason()).isEqualTo(UPDATED_REASON);
                assertThat(testOrderAdjustmentHistorySearch.getIsReversed()).isEqualTo(UPDATED_IS_REVERSED);
                assertThat(testOrderAdjustmentHistorySearch.getReversedAt()).isEqualTo(UPDATED_REVERSED_AT);
                assertThat(testOrderAdjustmentHistorySearch.getReversalReason()).isEqualTo(UPDATED_REVERSAL_REASON);
                assertThat(testOrderAdjustmentHistorySearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testOrderAdjustmentHistorySearch.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
            });
    }

    @Test
    @Transactional
    void putNonExistingOrderAdjustmentHistory() throws Exception {
        int databaseSizeBeforeUpdate = orderAdjustmentHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());
        orderAdjustmentHistory.setId(count.incrementAndGet());

        // Create the OrderAdjustmentHistory
        OrderAdjustmentHistoryDTO orderAdjustmentHistoryDTO = orderAdjustmentHistoryMapper.toDto(orderAdjustmentHistory);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restOrderAdjustmentHistoryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, orderAdjustmentHistoryDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(orderAdjustmentHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OrderAdjustmentHistory in the database
        List<OrderAdjustmentHistory> orderAdjustmentHistoryList = orderAdjustmentHistoryRepository.findAll();
        assertThat(orderAdjustmentHistoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchOrderAdjustmentHistory() throws Exception {
        int databaseSizeBeforeUpdate = orderAdjustmentHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());
        orderAdjustmentHistory.setId(count.incrementAndGet());

        // Create the OrderAdjustmentHistory
        OrderAdjustmentHistoryDTO orderAdjustmentHistoryDTO = orderAdjustmentHistoryMapper.toDto(orderAdjustmentHistory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOrderAdjustmentHistoryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(orderAdjustmentHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OrderAdjustmentHistory in the database
        List<OrderAdjustmentHistory> orderAdjustmentHistoryList = orderAdjustmentHistoryRepository.findAll();
        assertThat(orderAdjustmentHistoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamOrderAdjustmentHistory() throws Exception {
        int databaseSizeBeforeUpdate = orderAdjustmentHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());
        orderAdjustmentHistory.setId(count.incrementAndGet());

        // Create the OrderAdjustmentHistory
        OrderAdjustmentHistoryDTO orderAdjustmentHistoryDTO = orderAdjustmentHistoryMapper.toDto(orderAdjustmentHistory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOrderAdjustmentHistoryMockMvc
            .perform(
                put(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(orderAdjustmentHistoryDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the OrderAdjustmentHistory in the database
        List<OrderAdjustmentHistory> orderAdjustmentHistoryList = orderAdjustmentHistoryRepository.findAll();
        assertThat(orderAdjustmentHistoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateOrderAdjustmentHistoryWithPatch() throws Exception {
        // Initialize the database
        orderAdjustmentHistoryRepository.saveAndFlush(orderAdjustmentHistory);

        int databaseSizeBeforeUpdate = orderAdjustmentHistoryRepository.findAll().size();

        // Update the orderAdjustmentHistory using partial update
        OrderAdjustmentHistory partialUpdatedOrderAdjustmentHistory = new OrderAdjustmentHistory();
        partialUpdatedOrderAdjustmentHistory.setId(orderAdjustmentHistory.getId());

        partialUpdatedOrderAdjustmentHistory
            .originalAmount(UPDATED_ORIGINAL_AMOUNT)
            .adjustedAmount(UPDATED_ADJUSTED_AMOUNT)
            .calculationDetails(UPDATED_CALCULATION_DETAILS)
            .appliedAt(UPDATED_APPLIED_AT)
            .reason(UPDATED_REASON)
            .isReversed(UPDATED_IS_REVERSED)
            .reversalReason(UPDATED_REVERSAL_REASON)
            .createdDate(UPDATED_CREATED_DATE);

        restOrderAdjustmentHistoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedOrderAdjustmentHistory.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedOrderAdjustmentHistory))
            )
            .andExpect(status().isOk());

        // Validate the OrderAdjustmentHistory in the database
        List<OrderAdjustmentHistory> orderAdjustmentHistoryList = orderAdjustmentHistoryRepository.findAll();
        assertThat(orderAdjustmentHistoryList).hasSize(databaseSizeBeforeUpdate);
        OrderAdjustmentHistory testOrderAdjustmentHistory = orderAdjustmentHistoryList.get(orderAdjustmentHistoryList.size() - 1);
        assertThat(testOrderAdjustmentHistory.getOriginalAmount()).isEqualByComparingTo(UPDATED_ORIGINAL_AMOUNT);
        assertThat(testOrderAdjustmentHistory.getAdjustedAmount()).isEqualByComparingTo(UPDATED_ADJUSTED_AMOUNT);
        assertThat(testOrderAdjustmentHistory.getAdjustmentValue()).isEqualByComparingTo(DEFAULT_ADJUSTMENT_VALUE);
        assertThat(testOrderAdjustmentHistory.getCalculationDetails()).isEqualTo(UPDATED_CALCULATION_DETAILS);
        assertThat(testOrderAdjustmentHistory.getAppliedAt()).isEqualTo(UPDATED_APPLIED_AT);
        assertThat(testOrderAdjustmentHistory.getReason()).isEqualTo(UPDATED_REASON);
        assertThat(testOrderAdjustmentHistory.getIsReversed()).isEqualTo(UPDATED_IS_REVERSED);
        assertThat(testOrderAdjustmentHistory.getReversedAt()).isEqualTo(DEFAULT_REVERSED_AT);
        assertThat(testOrderAdjustmentHistory.getReversalReason()).isEqualTo(UPDATED_REVERSAL_REASON);
        assertThat(testOrderAdjustmentHistory.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testOrderAdjustmentHistory.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void fullUpdateOrderAdjustmentHistoryWithPatch() throws Exception {
        // Initialize the database
        orderAdjustmentHistoryRepository.saveAndFlush(orderAdjustmentHistory);

        int databaseSizeBeforeUpdate = orderAdjustmentHistoryRepository.findAll().size();

        // Update the orderAdjustmentHistory using partial update
        OrderAdjustmentHistory partialUpdatedOrderAdjustmentHistory = new OrderAdjustmentHistory();
        partialUpdatedOrderAdjustmentHistory.setId(orderAdjustmentHistory.getId());

        partialUpdatedOrderAdjustmentHistory
            .originalAmount(UPDATED_ORIGINAL_AMOUNT)
            .adjustedAmount(UPDATED_ADJUSTED_AMOUNT)
            .adjustmentValue(UPDATED_ADJUSTMENT_VALUE)
            .calculationDetails(UPDATED_CALCULATION_DETAILS)
            .appliedAt(UPDATED_APPLIED_AT)
            .reason(UPDATED_REASON)
            .isReversed(UPDATED_IS_REVERSED)
            .reversedAt(UPDATED_REVERSED_AT)
            .reversalReason(UPDATED_REVERSAL_REASON)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restOrderAdjustmentHistoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedOrderAdjustmentHistory.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedOrderAdjustmentHistory))
            )
            .andExpect(status().isOk());

        // Validate the OrderAdjustmentHistory in the database
        List<OrderAdjustmentHistory> orderAdjustmentHistoryList = orderAdjustmentHistoryRepository.findAll();
        assertThat(orderAdjustmentHistoryList).hasSize(databaseSizeBeforeUpdate);
        OrderAdjustmentHistory testOrderAdjustmentHistory = orderAdjustmentHistoryList.get(orderAdjustmentHistoryList.size() - 1);
        assertThat(testOrderAdjustmentHistory.getOriginalAmount()).isEqualByComparingTo(UPDATED_ORIGINAL_AMOUNT);
        assertThat(testOrderAdjustmentHistory.getAdjustedAmount()).isEqualByComparingTo(UPDATED_ADJUSTED_AMOUNT);
        assertThat(testOrderAdjustmentHistory.getAdjustmentValue()).isEqualByComparingTo(UPDATED_ADJUSTMENT_VALUE);
        assertThat(testOrderAdjustmentHistory.getCalculationDetails()).isEqualTo(UPDATED_CALCULATION_DETAILS);
        assertThat(testOrderAdjustmentHistory.getAppliedAt()).isEqualTo(UPDATED_APPLIED_AT);
        assertThat(testOrderAdjustmentHistory.getReason()).isEqualTo(UPDATED_REASON);
        assertThat(testOrderAdjustmentHistory.getIsReversed()).isEqualTo(UPDATED_IS_REVERSED);
        assertThat(testOrderAdjustmentHistory.getReversedAt()).isEqualTo(UPDATED_REVERSED_AT);
        assertThat(testOrderAdjustmentHistory.getReversalReason()).isEqualTo(UPDATED_REVERSAL_REASON);
        assertThat(testOrderAdjustmentHistory.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testOrderAdjustmentHistory.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void patchNonExistingOrderAdjustmentHistory() throws Exception {
        int databaseSizeBeforeUpdate = orderAdjustmentHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());
        orderAdjustmentHistory.setId(count.incrementAndGet());

        // Create the OrderAdjustmentHistory
        OrderAdjustmentHistoryDTO orderAdjustmentHistoryDTO = orderAdjustmentHistoryMapper.toDto(orderAdjustmentHistory);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restOrderAdjustmentHistoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, orderAdjustmentHistoryDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(orderAdjustmentHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OrderAdjustmentHistory in the database
        List<OrderAdjustmentHistory> orderAdjustmentHistoryList = orderAdjustmentHistoryRepository.findAll();
        assertThat(orderAdjustmentHistoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchOrderAdjustmentHistory() throws Exception {
        int databaseSizeBeforeUpdate = orderAdjustmentHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());
        orderAdjustmentHistory.setId(count.incrementAndGet());

        // Create the OrderAdjustmentHistory
        OrderAdjustmentHistoryDTO orderAdjustmentHistoryDTO = orderAdjustmentHistoryMapper.toDto(orderAdjustmentHistory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOrderAdjustmentHistoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(orderAdjustmentHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OrderAdjustmentHistory in the database
        List<OrderAdjustmentHistory> orderAdjustmentHistoryList = orderAdjustmentHistoryRepository.findAll();
        assertThat(orderAdjustmentHistoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamOrderAdjustmentHistory() throws Exception {
        int databaseSizeBeforeUpdate = orderAdjustmentHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());
        orderAdjustmentHistory.setId(count.incrementAndGet());

        // Create the OrderAdjustmentHistory
        OrderAdjustmentHistoryDTO orderAdjustmentHistoryDTO = orderAdjustmentHistoryMapper.toDto(orderAdjustmentHistory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOrderAdjustmentHistoryMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(orderAdjustmentHistoryDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the OrderAdjustmentHistory in the database
        List<OrderAdjustmentHistory> orderAdjustmentHistoryList = orderAdjustmentHistoryRepository.findAll();
        assertThat(orderAdjustmentHistoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteOrderAdjustmentHistory() throws Exception {
        // Initialize the database
        orderAdjustmentHistoryRepository.saveAndFlush(orderAdjustmentHistory);
        orderAdjustmentHistoryRepository.save(orderAdjustmentHistory);
        orderAdjustmentHistorySearchRepository.save(orderAdjustmentHistory);

        int databaseSizeBeforeDelete = orderAdjustmentHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the orderAdjustmentHistory
        restOrderAdjustmentHistoryMockMvc
            .perform(delete(ENTITY_API_URL_ID, orderAdjustmentHistory.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<OrderAdjustmentHistory> orderAdjustmentHistoryList = orderAdjustmentHistoryRepository.findAll();
        assertThat(orderAdjustmentHistoryList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAdjustmentHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchOrderAdjustmentHistory() throws Exception {
        // Initialize the database
        orderAdjustmentHistory = orderAdjustmentHistoryRepository.saveAndFlush(orderAdjustmentHistory);
        orderAdjustmentHistorySearchRepository.save(orderAdjustmentHistory);

        // Search the orderAdjustmentHistory
        restOrderAdjustmentHistoryMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + orderAdjustmentHistory.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(orderAdjustmentHistory.getId().intValue())))
            .andExpect(jsonPath("$.[*].originalAmount").value(hasItem(sameNumber(DEFAULT_ORIGINAL_AMOUNT))))
            .andExpect(jsonPath("$.[*].adjustedAmount").value(hasItem(sameNumber(DEFAULT_ADJUSTED_AMOUNT))))
            .andExpect(jsonPath("$.[*].adjustmentValue").value(hasItem(sameNumber(DEFAULT_ADJUSTMENT_VALUE))))
            .andExpect(jsonPath("$.[*].calculationDetails").value(hasItem(DEFAULT_CALCULATION_DETAILS)))
            .andExpect(jsonPath("$.[*].appliedAt").value(hasItem(DEFAULT_APPLIED_AT.toString())))
            .andExpect(jsonPath("$.[*].reason").value(hasItem(DEFAULT_REASON)))
            .andExpect(jsonPath("$.[*].isReversed").value(hasItem(DEFAULT_IS_REVERSED.booleanValue())))
            .andExpect(jsonPath("$.[*].reversedAt").value(hasItem(DEFAULT_REVERSED_AT.toString())))
            .andExpect(jsonPath("$.[*].reversalReason").value(hasItem(DEFAULT_REVERSAL_REASON)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }
}
