package com.ecom.web.rest;

import static com.ecom.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.OrderHistory;
import com.ecom.domain.enumeration.EventSource;
import com.ecom.domain.enumeration.OrderEventType;
import com.ecom.domain.enumeration.OrderStatus;
import com.ecom.domain.enumeration.OrderStatus;
import com.ecom.repository.OrderHistoryRepository;
import com.ecom.repository.search.OrderHistorySearchRepository;
import com.ecom.service.dto.OrderHistoryDTO;
import com.ecom.service.mapper.OrderHistoryMapper;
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
import org.springframework.util.Base64Utils;

/**
 * Integration tests for the {@link OrderHistoryResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class OrderHistoryResourceIT {

    private static final OrderEventType DEFAULT_EVENT_TYPE = OrderEventType.ORDER_CREATED;
    private static final OrderEventType UPDATED_EVENT_TYPE = OrderEventType.ORDER_CONFIRMED;

    private static final OrderStatus DEFAULT_PREVIOUS_STATUS = OrderStatus.PENDING;
    private static final OrderStatus UPDATED_PREVIOUS_STATUS = OrderStatus.CONFIRMED;

    private static final OrderStatus DEFAULT_NEW_STATUS = OrderStatus.PENDING;
    private static final OrderStatus UPDATED_NEW_STATUS = OrderStatus.CONFIRMED;

    private static final Instant DEFAULT_EVENT_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_EVENT_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);
    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);
    private static final Instant DEFAULT_MODIFIED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_MODIFIED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final EventSource DEFAULT_EVENT_SOURCE = EventSource.CUSTOMER;
    private static final EventSource UPDATED_EVENT_SOURCE = EventSource.ADMIN;

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final String DEFAULT_NOTES = "AAAAAAAAAA";
    private static final String UPDATED_NOTES = "BBBBBBBBBB";

    private static final String DEFAULT_METADATA = "AAAAAAAAAA";
    private static final String UPDATED_METADATA = "BBBBBBBBBB";

    private static final String DEFAULT_IP_ADDRESS = "AAAAAAAAAA";
    private static final String UPDATED_IP_ADDRESS = "BBBBBBBBBB";

    private static final String DEFAULT_USER_AGENT = "AAAAAAAAAA";
    private static final String UPDATED_USER_AGENT = "BBBBBBBBBB";

    private static final String DEFAULT_LOCATION = "AAAAAAAAAA";
    private static final String UPDATED_LOCATION = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_SYSTEM_EVENT = false;
    private static final Boolean UPDATED_IS_SYSTEM_EVENT = true;

    private static final Boolean DEFAULT_IS_PUBLIC_VISIBLE = false;
    private static final Boolean UPDATED_IS_PUBLIC_VISIBLE = true;

    private static final Boolean DEFAULT_NOTIFICATION_SENT = false;
    private static final Boolean UPDATED_NOTIFICATION_SENT = true;

    private static final String DEFAULT_REFERENCE_NUMBER = "AAAAAAAAAA";
    private static final String UPDATED_REFERENCE_NUMBER = "BBBBBBBBBB";

    private static final BigDecimal DEFAULT_AMOUNT = new BigDecimal(1);
    private static final BigDecimal UPDATED_AMOUNT = new BigDecimal(2);

    private static final String DEFAULT_CURRENCY = "AAA";
    private static final String UPDATED_CURRENCY = "BBB";

    private static final String DEFAULT_ATTACHMENTS = "AAAAAAAAAA";
    private static final String UPDATED_ATTACHMENTS = "BBBBBBBBBB";

    private static final Integer DEFAULT_DURATION = 1;
    private static final Integer UPDATED_DURATION = 2;

    private static final String DEFAULT_ERROR_CODE = "AAAAAAAAAA";
    private static final String UPDATED_ERROR_CODE = "BBBBBBBBBB";

    private static final String DEFAULT_ERROR_MESSAGE = "AAAAAAAAAA";
    private static final String UPDATED_ERROR_MESSAGE = "BBBBBBBBBB";

    private static final Integer DEFAULT_RETRY_COUNT = 0;
    private static final Integer UPDATED_RETRY_COUNT = 1;

    private static final Boolean DEFAULT_IS_REVERSIBLE = false;
    private static final Boolean UPDATED_IS_REVERSIBLE = true;

    private static final Instant DEFAULT_REVERSED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_REVERSED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_REVERSAL_REASON = "AAAAAAAAAA";
    private static final String UPDATED_REVERSAL_REASON = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/order-histories";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/order-histories";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private OrderHistoryRepository orderHistoryRepository;

    @Autowired
    private OrderHistoryMapper orderHistoryMapper;

    @Autowired
    private OrderHistorySearchRepository orderHistorySearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restOrderHistoryMockMvc;

    private OrderHistory orderHistory;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static OrderHistory createEntity(EntityManager em) {
        OrderHistory orderHistory = new OrderHistory()
            .eventType(DEFAULT_EVENT_TYPE)
            .previousStatus(DEFAULT_PREVIOUS_STATUS)
            .newStatus(DEFAULT_NEW_STATUS)
            .eventDate(DEFAULT_EVENT_DATE)
            .eventSource(DEFAULT_EVENT_SOURCE)
            .description(DEFAULT_DESCRIPTION)
            .notes(DEFAULT_NOTES)
            .metadata(DEFAULT_METADATA)
            .ipAddress(DEFAULT_IP_ADDRESS)
            .userAgent(DEFAULT_USER_AGENT)
            .location(DEFAULT_LOCATION)
            .isSystemEvent(DEFAULT_IS_SYSTEM_EVENT)
            .isPublicVisible(DEFAULT_IS_PUBLIC_VISIBLE)
            .notificationSent(DEFAULT_NOTIFICATION_SENT)
            .referenceNumber(DEFAULT_REFERENCE_NUMBER)
            .amount(DEFAULT_AMOUNT)
            .currency(DEFAULT_CURRENCY)
            .attachments(DEFAULT_ATTACHMENTS)
            .duration(DEFAULT_DURATION)
            .errorCode(DEFAULT_ERROR_CODE)
            .errorMessage(DEFAULT_ERROR_MESSAGE)
            .retryCount(DEFAULT_RETRY_COUNT)
            .isReversible(DEFAULT_IS_REVERSIBLE)
            .reversedAt(DEFAULT_REVERSED_AT)
            .reversalReason(DEFAULT_REVERSAL_REASON);
        orderHistory.setCreatedDate(DEFAULT_CREATED_DATE);
        orderHistory.setModifiedDate(DEFAULT_MODIFIED_DATE);
        return orderHistory;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static OrderHistory createUpdatedEntity(EntityManager em) {
        OrderHistory orderHistory = new OrderHistory()
            .eventType(UPDATED_EVENT_TYPE)
            .previousStatus(UPDATED_PREVIOUS_STATUS)
            .newStatus(UPDATED_NEW_STATUS)
            .eventDate(UPDATED_EVENT_DATE)
            .eventSource(UPDATED_EVENT_SOURCE)
            .description(UPDATED_DESCRIPTION)
            .notes(UPDATED_NOTES)
            .metadata(UPDATED_METADATA)
            .ipAddress(UPDATED_IP_ADDRESS)
            .userAgent(UPDATED_USER_AGENT)
            .location(UPDATED_LOCATION)
            .isSystemEvent(UPDATED_IS_SYSTEM_EVENT)
            .isPublicVisible(UPDATED_IS_PUBLIC_VISIBLE)
            .notificationSent(UPDATED_NOTIFICATION_SENT)
            .referenceNumber(UPDATED_REFERENCE_NUMBER)
            .amount(UPDATED_AMOUNT)
            .currency(UPDATED_CURRENCY)
            .attachments(UPDATED_ATTACHMENTS)
            .duration(UPDATED_DURATION)
            .errorCode(UPDATED_ERROR_CODE)
            .errorMessage(UPDATED_ERROR_MESSAGE)
            .retryCount(UPDATED_RETRY_COUNT)
            .isReversible(UPDATED_IS_REVERSIBLE)
            .reversedAt(UPDATED_REVERSED_AT)
            .reversalReason(UPDATED_REVERSAL_REASON);
        orderHistory.setCreatedDate(UPDATED_CREATED_DATE);
        orderHistory.setModifiedDate(UPDATED_MODIFIED_DATE);
        return orderHistory;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        orderHistorySearchRepository.deleteAll();
        assertThat(orderHistorySearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        orderHistory = createEntity(em);
    }

    @Test
    @Transactional
    void createOrderHistory() throws Exception {
        int databaseSizeBeforeCreate = orderHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
        // Create the OrderHistory
        OrderHistoryDTO orderHistoryDTO = orderHistoryMapper.toDto(orderHistory);
        restOrderHistoryMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderHistoryDTO))
            )
            .andExpect(status().isCreated());

        // Validate the OrderHistory in the database
        List<OrderHistory> orderHistoryList = orderHistoryRepository.findAll();
        assertThat(orderHistoryList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        OrderHistory testOrderHistory = orderHistoryList.get(orderHistoryList.size() - 1);
        assertThat(testOrderHistory.getEventType()).isEqualTo(DEFAULT_EVENT_TYPE);
        assertThat(testOrderHistory.getPreviousStatus()).isEqualTo(DEFAULT_PREVIOUS_STATUS);
        assertThat(testOrderHistory.getNewStatus()).isEqualTo(DEFAULT_NEW_STATUS);
        assertThat(testOrderHistory.getEventDate()).isEqualTo(DEFAULT_EVENT_DATE);
        assertThat(testOrderHistory.getEventSource()).isEqualTo(DEFAULT_EVENT_SOURCE);
        assertThat(testOrderHistory.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testOrderHistory.getNotes()).isEqualTo(DEFAULT_NOTES);
        assertThat(testOrderHistory.getMetadata()).isEqualTo(DEFAULT_METADATA);
        assertThat(testOrderHistory.getIpAddress()).isEqualTo(DEFAULT_IP_ADDRESS);
        assertThat(testOrderHistory.getUserAgent()).isEqualTo(DEFAULT_USER_AGENT);
        assertThat(testOrderHistory.getLocation()).isEqualTo(DEFAULT_LOCATION);
        assertThat(testOrderHistory.getIsSystemEvent()).isEqualTo(DEFAULT_IS_SYSTEM_EVENT);
        assertThat(testOrderHistory.getIsPublicVisible()).isEqualTo(DEFAULT_IS_PUBLIC_VISIBLE);
        assertThat(testOrderHistory.getNotificationSent()).isEqualTo(DEFAULT_NOTIFICATION_SENT);
        assertThat(testOrderHistory.getReferenceNumber()).isEqualTo(DEFAULT_REFERENCE_NUMBER);
        assertThat(testOrderHistory.getAmount()).isEqualByComparingTo(DEFAULT_AMOUNT);
        assertThat(testOrderHistory.getCurrency()).isEqualTo(DEFAULT_CURRENCY);
        assertThat(testOrderHistory.getAttachments()).isEqualTo(DEFAULT_ATTACHMENTS);
        assertThat(testOrderHistory.getDuration()).isEqualTo(DEFAULT_DURATION);
        assertThat(testOrderHistory.getErrorCode()).isEqualTo(DEFAULT_ERROR_CODE);
        assertThat(testOrderHistory.getErrorMessage()).isEqualTo(DEFAULT_ERROR_MESSAGE);
        assertThat(testOrderHistory.getRetryCount()).isEqualTo(DEFAULT_RETRY_COUNT);
        assertThat(testOrderHistory.getIsReversible()).isEqualTo(DEFAULT_IS_REVERSIBLE);
        assertThat(testOrderHistory.getReversedAt()).isEqualTo(DEFAULT_REVERSED_AT);
        assertThat(testOrderHistory.getReversalReason()).isEqualTo(DEFAULT_REVERSAL_REASON);
        assertThat(testOrderHistory.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testOrderHistory.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void createOrderHistoryWithExistingId() throws Exception {
        // Create the OrderHistory with an existing ID
        orderHistory.setId(1L);
        OrderHistoryDTO orderHistoryDTO = orderHistoryMapper.toDto(orderHistory);

        int databaseSizeBeforeCreate = orderHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restOrderHistoryMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OrderHistory in the database
        List<OrderHistory> orderHistoryList = orderHistoryRepository.findAll();
        assertThat(orderHistoryList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkEventTypeIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
        // set the field null
        orderHistory.setEventType(null);

        // Create the OrderHistory, which fails.
        OrderHistoryDTO orderHistoryDTO = orderHistoryMapper.toDto(orderHistory);

        restOrderHistoryMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        List<OrderHistory> orderHistoryList = orderHistoryRepository.findAll();
        assertThat(orderHistoryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkEventDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
        // set the field null
        orderHistory.setEventDate(null);

        // Create the OrderHistory, which fails.
        OrderHistoryDTO orderHistoryDTO = orderHistoryMapper.toDto(orderHistory);

        restOrderHistoryMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        List<OrderHistory> orderHistoryList = orderHistoryRepository.findAll();
        assertThat(orderHistoryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkEventSourceIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
        // set the field null
        orderHistory.setEventSource(null);

        // Create the OrderHistory, which fails.
        OrderHistoryDTO orderHistoryDTO = orderHistoryMapper.toDto(orderHistory);

        restOrderHistoryMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        List<OrderHistory> orderHistoryList = orderHistoryRepository.findAll();
        assertThat(orderHistoryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDescriptionIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
        // set the field null
        orderHistory.setDescription(null);

        // Create the OrderHistory, which fails.
        OrderHistoryDTO orderHistoryDTO = orderHistoryMapper.toDto(orderHistory);

        restOrderHistoryMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        List<OrderHistory> orderHistoryList = orderHistoryRepository.findAll();
        assertThat(orderHistoryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsSystemEventIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
        // set the field null
        orderHistory.setIsSystemEvent(null);

        // Create the OrderHistory, which fails.
        OrderHistoryDTO orderHistoryDTO = orderHistoryMapper.toDto(orderHistory);

        restOrderHistoryMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        List<OrderHistory> orderHistoryList = orderHistoryRepository.findAll();
        assertThat(orderHistoryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsPublicVisibleIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
        // set the field null
        orderHistory.setIsPublicVisible(null);

        // Create the OrderHistory, which fails.
        OrderHistoryDTO orderHistoryDTO = orderHistoryMapper.toDto(orderHistory);

        restOrderHistoryMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        List<OrderHistory> orderHistoryList = orderHistoryRepository.findAll();
        assertThat(orderHistoryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllOrderHistories() throws Exception {
        // Initialize the database
        orderHistoryRepository.saveAndFlush(orderHistory);

        // Get all the orderHistoryList
        restOrderHistoryMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(orderHistory.getId().intValue())))
            .andExpect(jsonPath("$.[*].eventType").value(hasItem(DEFAULT_EVENT_TYPE.toString())))
            .andExpect(jsonPath("$.[*].previousStatus").value(hasItem(DEFAULT_PREVIOUS_STATUS.toString())))
            .andExpect(jsonPath("$.[*].newStatus").value(hasItem(DEFAULT_NEW_STATUS.toString())))
            .andExpect(jsonPath("$.[*].eventDate").value(hasItem(DEFAULT_EVENT_DATE.toString())))
            .andExpect(jsonPath("$.[*].eventSource").value(hasItem(DEFAULT_EVENT_SOURCE.toString())))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES.toString())))
            .andExpect(jsonPath("$.[*].metadata").value(hasItem(DEFAULT_METADATA)))
            .andExpect(jsonPath("$.[*].ipAddress").value(hasItem(DEFAULT_IP_ADDRESS)))
            .andExpect(jsonPath("$.[*].userAgent").value(hasItem(DEFAULT_USER_AGENT)))
            .andExpect(jsonPath("$.[*].location").value(hasItem(DEFAULT_LOCATION)))
            .andExpect(jsonPath("$.[*].isSystemEvent").value(hasItem(DEFAULT_IS_SYSTEM_EVENT.booleanValue())))
            .andExpect(jsonPath("$.[*].isPublicVisible").value(hasItem(DEFAULT_IS_PUBLIC_VISIBLE.booleanValue())))
            .andExpect(jsonPath("$.[*].notificationSent").value(hasItem(DEFAULT_NOTIFICATION_SENT.booleanValue())))
            .andExpect(jsonPath("$.[*].referenceNumber").value(hasItem(DEFAULT_REFERENCE_NUMBER)))
            .andExpect(jsonPath("$.[*].amount").value(hasItem(sameNumber(DEFAULT_AMOUNT))))
            .andExpect(jsonPath("$.[*].currency").value(hasItem(DEFAULT_CURRENCY)))
            .andExpect(jsonPath("$.[*].attachments").value(hasItem(DEFAULT_ATTACHMENTS)))
            .andExpect(jsonPath("$.[*].duration").value(hasItem(DEFAULT_DURATION)))
            .andExpect(jsonPath("$.[*].errorCode").value(hasItem(DEFAULT_ERROR_CODE)))
            .andExpect(jsonPath("$.[*].errorMessage").value(hasItem(DEFAULT_ERROR_MESSAGE)))
            .andExpect(jsonPath("$.[*].retryCount").value(hasItem(DEFAULT_RETRY_COUNT)))
            .andExpect(jsonPath("$.[*].isReversible").value(hasItem(DEFAULT_IS_REVERSIBLE.booleanValue())))
            .andExpect(jsonPath("$.[*].reversedAt").value(hasItem(DEFAULT_REVERSED_AT.toString())))
            .andExpect(jsonPath("$.[*].reversalReason").value(hasItem(DEFAULT_REVERSAL_REASON)));
    }

    @Test
    @Transactional
    void getOrderHistory() throws Exception {
        // Initialize the database
        orderHistoryRepository.saveAndFlush(orderHistory);

        // Get the orderHistory
        restOrderHistoryMockMvc
            .perform(get(ENTITY_API_URL_ID, orderHistory.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(orderHistory.getId().intValue()))
            .andExpect(jsonPath("$.eventType").value(DEFAULT_EVENT_TYPE.toString()))
            .andExpect(jsonPath("$.previousStatus").value(DEFAULT_PREVIOUS_STATUS.toString()))
            .andExpect(jsonPath("$.newStatus").value(DEFAULT_NEW_STATUS.toString()))
            .andExpect(jsonPath("$.eventDate").value(DEFAULT_EVENT_DATE.toString()))
            .andExpect(jsonPath("$.eventSource").value(DEFAULT_EVENT_SOURCE.toString()))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.notes").value(DEFAULT_NOTES.toString()))
            .andExpect(jsonPath("$.metadata").value(DEFAULT_METADATA))
            .andExpect(jsonPath("$.ipAddress").value(DEFAULT_IP_ADDRESS))
            .andExpect(jsonPath("$.userAgent").value(DEFAULT_USER_AGENT))
            .andExpect(jsonPath("$.location").value(DEFAULT_LOCATION))
            .andExpect(jsonPath("$.isSystemEvent").value(DEFAULT_IS_SYSTEM_EVENT.booleanValue()))
            .andExpect(jsonPath("$.isPublicVisible").value(DEFAULT_IS_PUBLIC_VISIBLE.booleanValue()))
            .andExpect(jsonPath("$.notificationSent").value(DEFAULT_NOTIFICATION_SENT.booleanValue()))
            .andExpect(jsonPath("$.referenceNumber").value(DEFAULT_REFERENCE_NUMBER))
            .andExpect(jsonPath("$.amount").value(sameNumber(DEFAULT_AMOUNT)))
            .andExpect(jsonPath("$.currency").value(DEFAULT_CURRENCY))
            .andExpect(jsonPath("$.attachments").value(DEFAULT_ATTACHMENTS))
            .andExpect(jsonPath("$.duration").value(DEFAULT_DURATION))
            .andExpect(jsonPath("$.errorCode").value(DEFAULT_ERROR_CODE))
            .andExpect(jsonPath("$.errorMessage").value(DEFAULT_ERROR_MESSAGE))
            .andExpect(jsonPath("$.retryCount").value(DEFAULT_RETRY_COUNT))
            .andExpect(jsonPath("$.isReversible").value(DEFAULT_IS_REVERSIBLE.booleanValue()))
            .andExpect(jsonPath("$.reversedAt").value(DEFAULT_REVERSED_AT.toString()))
            .andExpect(jsonPath("$.reversalReason").value(DEFAULT_REVERSAL_REASON));
    }

    @Test
    @Transactional
    void getNonExistingOrderHistory() throws Exception {
        // Get the orderHistory
        restOrderHistoryMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingOrderHistory() throws Exception {
        // Initialize the database
        orderHistoryRepository.saveAndFlush(orderHistory);

        int databaseSizeBeforeUpdate = orderHistoryRepository.findAll().size();
        orderHistorySearchRepository.save(orderHistory);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());

        // Update the orderHistory
        OrderHistory updatedOrderHistory = orderHistoryRepository.findById(orderHistory.getId()).get();
        // Disconnect from session so that the updates on updatedOrderHistory are not directly saved in db
        em.detach(updatedOrderHistory);
        updatedOrderHistory
            .eventType(UPDATED_EVENT_TYPE)
            .previousStatus(UPDATED_PREVIOUS_STATUS)
            .newStatus(UPDATED_NEW_STATUS)
            .eventDate(UPDATED_EVENT_DATE)
            .eventSource(UPDATED_EVENT_SOURCE)
            .description(UPDATED_DESCRIPTION)
            .notes(UPDATED_NOTES)
            .metadata(UPDATED_METADATA)
            .ipAddress(UPDATED_IP_ADDRESS)
            .userAgent(UPDATED_USER_AGENT)
            .location(UPDATED_LOCATION)
            .isSystemEvent(UPDATED_IS_SYSTEM_EVENT)
            .isPublicVisible(UPDATED_IS_PUBLIC_VISIBLE)
            .notificationSent(UPDATED_NOTIFICATION_SENT)
            .referenceNumber(UPDATED_REFERENCE_NUMBER)
            .amount(UPDATED_AMOUNT)
            .currency(UPDATED_CURRENCY)
            .attachments(UPDATED_ATTACHMENTS)
            .duration(UPDATED_DURATION)
            .errorCode(UPDATED_ERROR_CODE)
            .errorMessage(UPDATED_ERROR_MESSAGE)
            .retryCount(UPDATED_RETRY_COUNT)
            .isReversible(UPDATED_IS_REVERSIBLE)
            .reversedAt(UPDATED_REVERSED_AT)
            .reversalReason(UPDATED_REVERSAL_REASON);
        OrderHistoryDTO orderHistoryDTO = orderHistoryMapper.toDto(updatedOrderHistory);

        restOrderHistoryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, orderHistoryDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(orderHistoryDTO))
            )
            .andExpect(status().isOk());

        // Validate the OrderHistory in the database
        List<OrderHistory> orderHistoryList = orderHistoryRepository.findAll();
        assertThat(orderHistoryList).hasSize(databaseSizeBeforeUpdate);
        OrderHistory testOrderHistory = orderHistoryList.get(orderHistoryList.size() - 1);
        assertThat(testOrderHistory.getEventType()).isEqualTo(UPDATED_EVENT_TYPE);
        assertThat(testOrderHistory.getPreviousStatus()).isEqualTo(UPDATED_PREVIOUS_STATUS);
        assertThat(testOrderHistory.getNewStatus()).isEqualTo(UPDATED_NEW_STATUS);
        assertThat(testOrderHistory.getEventDate()).isEqualTo(UPDATED_EVENT_DATE);
        assertThat(testOrderHistory.getEventSource()).isEqualTo(UPDATED_EVENT_SOURCE);
        assertThat(testOrderHistory.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testOrderHistory.getNotes()).isEqualTo(UPDATED_NOTES);
        assertThat(testOrderHistory.getMetadata()).isEqualTo(UPDATED_METADATA);
        assertThat(testOrderHistory.getIpAddress()).isEqualTo(UPDATED_IP_ADDRESS);
        assertThat(testOrderHistory.getUserAgent()).isEqualTo(UPDATED_USER_AGENT);
        assertThat(testOrderHistory.getLocation()).isEqualTo(UPDATED_LOCATION);
        assertThat(testOrderHistory.getIsSystemEvent()).isEqualTo(UPDATED_IS_SYSTEM_EVENT);
        assertThat(testOrderHistory.getIsPublicVisible()).isEqualTo(UPDATED_IS_PUBLIC_VISIBLE);
        assertThat(testOrderHistory.getNotificationSent()).isEqualTo(UPDATED_NOTIFICATION_SENT);
        assertThat(testOrderHistory.getReferenceNumber()).isEqualTo(UPDATED_REFERENCE_NUMBER);
        assertThat(testOrderHistory.getAmount()).isEqualByComparingTo(UPDATED_AMOUNT);
        assertThat(testOrderHistory.getCurrency()).isEqualTo(UPDATED_CURRENCY);
        assertThat(testOrderHistory.getAttachments()).isEqualTo(UPDATED_ATTACHMENTS);
        assertThat(testOrderHistory.getDuration()).isEqualTo(UPDATED_DURATION);
        assertThat(testOrderHistory.getErrorCode()).isEqualTo(UPDATED_ERROR_CODE);
        assertThat(testOrderHistory.getErrorMessage()).isEqualTo(UPDATED_ERROR_MESSAGE);
        assertThat(testOrderHistory.getRetryCount()).isEqualTo(UPDATED_RETRY_COUNT);
        assertThat(testOrderHistory.getIsReversible()).isEqualTo(UPDATED_IS_REVERSIBLE);
        assertThat(testOrderHistory.getReversedAt()).isEqualTo(UPDATED_REVERSED_AT);
        assertThat(testOrderHistory.getReversalReason()).isEqualTo(UPDATED_REVERSAL_REASON);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<OrderHistory> orderHistorySearchList = IterableUtils.toList(orderHistorySearchRepository.findAll());
                OrderHistory testOrderHistorySearch = orderHistorySearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testOrderHistorySearch.getEventType()).isEqualTo(UPDATED_EVENT_TYPE);
                assertThat(testOrderHistorySearch.getPreviousStatus()).isEqualTo(UPDATED_PREVIOUS_STATUS);
                assertThat(testOrderHistorySearch.getNewStatus()).isEqualTo(UPDATED_NEW_STATUS);
                assertThat(testOrderHistorySearch.getEventDate()).isEqualTo(UPDATED_EVENT_DATE);
                assertThat(testOrderHistorySearch.getEventSource()).isEqualTo(UPDATED_EVENT_SOURCE);
                assertThat(testOrderHistorySearch.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
                assertThat(testOrderHistorySearch.getNotes()).isEqualTo(UPDATED_NOTES);
                assertThat(testOrderHistorySearch.getMetadata()).isEqualTo(UPDATED_METADATA);
                assertThat(testOrderHistorySearch.getIpAddress()).isEqualTo(UPDATED_IP_ADDRESS);
                assertThat(testOrderHistorySearch.getUserAgent()).isEqualTo(UPDATED_USER_AGENT);
                assertThat(testOrderHistorySearch.getLocation()).isEqualTo(UPDATED_LOCATION);
                assertThat(testOrderHistorySearch.getIsSystemEvent()).isEqualTo(UPDATED_IS_SYSTEM_EVENT);
                assertThat(testOrderHistorySearch.getIsPublicVisible()).isEqualTo(UPDATED_IS_PUBLIC_VISIBLE);
                assertThat(testOrderHistorySearch.getNotificationSent()).isEqualTo(UPDATED_NOTIFICATION_SENT);
                assertThat(testOrderHistorySearch.getReferenceNumber()).isEqualTo(UPDATED_REFERENCE_NUMBER);
                assertThat(testOrderHistorySearch.getAmount()).isEqualByComparingTo(UPDATED_AMOUNT);
                assertThat(testOrderHistorySearch.getCurrency()).isEqualTo(UPDATED_CURRENCY);
                assertThat(testOrderHistorySearch.getAttachments()).isEqualTo(UPDATED_ATTACHMENTS);
                assertThat(testOrderHistorySearch.getDuration()).isEqualTo(UPDATED_DURATION);
                assertThat(testOrderHistorySearch.getErrorCode()).isEqualTo(UPDATED_ERROR_CODE);
                assertThat(testOrderHistorySearch.getErrorMessage()).isEqualTo(UPDATED_ERROR_MESSAGE);
                assertThat(testOrderHistorySearch.getRetryCount()).isEqualTo(UPDATED_RETRY_COUNT);
                assertThat(testOrderHistorySearch.getIsReversible()).isEqualTo(UPDATED_IS_REVERSIBLE);
                assertThat(testOrderHistorySearch.getReversedAt()).isEqualTo(UPDATED_REVERSED_AT);
                assertThat(testOrderHistorySearch.getReversalReason()).isEqualTo(UPDATED_REVERSAL_REASON);
            });
    }

    @Test
    @Transactional
    void putNonExistingOrderHistory() throws Exception {
        int databaseSizeBeforeUpdate = orderHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
        orderHistory.setId(count.incrementAndGet());

        // Create the OrderHistory
        OrderHistoryDTO orderHistoryDTO = orderHistoryMapper.toDto(orderHistory);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restOrderHistoryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, orderHistoryDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(orderHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OrderHistory in the database
        List<OrderHistory> orderHistoryList = orderHistoryRepository.findAll();
        assertThat(orderHistoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchOrderHistory() throws Exception {
        int databaseSizeBeforeUpdate = orderHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
        orderHistory.setId(count.incrementAndGet());

        // Create the OrderHistory
        OrderHistoryDTO orderHistoryDTO = orderHistoryMapper.toDto(orderHistory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOrderHistoryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(orderHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OrderHistory in the database
        List<OrderHistory> orderHistoryList = orderHistoryRepository.findAll();
        assertThat(orderHistoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamOrderHistory() throws Exception {
        int databaseSizeBeforeUpdate = orderHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
        orderHistory.setId(count.incrementAndGet());

        // Create the OrderHistory
        OrderHistoryDTO orderHistoryDTO = orderHistoryMapper.toDto(orderHistory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOrderHistoryMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderHistoryDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the OrderHistory in the database
        List<OrderHistory> orderHistoryList = orderHistoryRepository.findAll();
        assertThat(orderHistoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateOrderHistoryWithPatch() throws Exception {
        // Initialize the database
        orderHistoryRepository.saveAndFlush(orderHistory);

        int databaseSizeBeforeUpdate = orderHistoryRepository.findAll().size();

        // Update the orderHistory using partial update
        OrderHistory partialUpdatedOrderHistory = new OrderHistory();
        partialUpdatedOrderHistory.setId(orderHistory.getId());

        partialUpdatedOrderHistory
            .eventType(UPDATED_EVENT_TYPE)
            .previousStatus(UPDATED_PREVIOUS_STATUS)
            .newStatus(UPDATED_NEW_STATUS)
            .eventSource(UPDATED_EVENT_SOURCE)
            .metadata(UPDATED_METADATA)
            .ipAddress(UPDATED_IP_ADDRESS)
            .referenceNumber(UPDATED_REFERENCE_NUMBER)
            .amount(UPDATED_AMOUNT)
            .attachments(UPDATED_ATTACHMENTS)
            .duration(UPDATED_DURATION)
            .errorCode(UPDATED_ERROR_CODE)
            .retryCount(UPDATED_RETRY_COUNT)
            .isReversible(UPDATED_IS_REVERSIBLE)
            .reversalReason(UPDATED_REVERSAL_REASON);

        restOrderHistoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedOrderHistory.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedOrderHistory))
            )
            .andExpect(status().isOk());

        // Validate the OrderHistory in the database
        List<OrderHistory> orderHistoryList = orderHistoryRepository.findAll();
        assertThat(orderHistoryList).hasSize(databaseSizeBeforeUpdate);
        OrderHistory testOrderHistory = orderHistoryList.get(orderHistoryList.size() - 1);
        assertThat(testOrderHistory.getEventType()).isEqualTo(UPDATED_EVENT_TYPE);
        assertThat(testOrderHistory.getPreviousStatus()).isEqualTo(UPDATED_PREVIOUS_STATUS);
        assertThat(testOrderHistory.getNewStatus()).isEqualTo(UPDATED_NEW_STATUS);
        assertThat(testOrderHistory.getEventDate()).isEqualTo(DEFAULT_EVENT_DATE);
        assertThat(testOrderHistory.getEventSource()).isEqualTo(UPDATED_EVENT_SOURCE);
        assertThat(testOrderHistory.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testOrderHistory.getNotes()).isEqualTo(DEFAULT_NOTES);
        assertThat(testOrderHistory.getMetadata()).isEqualTo(UPDATED_METADATA);
        assertThat(testOrderHistory.getIpAddress()).isEqualTo(UPDATED_IP_ADDRESS);
        assertThat(testOrderHistory.getUserAgent()).isEqualTo(DEFAULT_USER_AGENT);
        assertThat(testOrderHistory.getLocation()).isEqualTo(DEFAULT_LOCATION);
        assertThat(testOrderHistory.getIsSystemEvent()).isEqualTo(DEFAULT_IS_SYSTEM_EVENT);
        assertThat(testOrderHistory.getIsPublicVisible()).isEqualTo(DEFAULT_IS_PUBLIC_VISIBLE);
        assertThat(testOrderHistory.getNotificationSent()).isEqualTo(DEFAULT_NOTIFICATION_SENT);
        assertThat(testOrderHistory.getReferenceNumber()).isEqualTo(UPDATED_REFERENCE_NUMBER);
        assertThat(testOrderHistory.getAmount()).isEqualByComparingTo(UPDATED_AMOUNT);
        assertThat(testOrderHistory.getCurrency()).isEqualTo(DEFAULT_CURRENCY);
        assertThat(testOrderHistory.getAttachments()).isEqualTo(UPDATED_ATTACHMENTS);
        assertThat(testOrderHistory.getDuration()).isEqualTo(UPDATED_DURATION);
        assertThat(testOrderHistory.getErrorCode()).isEqualTo(UPDATED_ERROR_CODE);
        assertThat(testOrderHistory.getErrorMessage()).isEqualTo(DEFAULT_ERROR_MESSAGE);
        assertThat(testOrderHistory.getRetryCount()).isEqualTo(UPDATED_RETRY_COUNT);
        assertThat(testOrderHistory.getIsReversible()).isEqualTo(UPDATED_IS_REVERSIBLE);
        assertThat(testOrderHistory.getReversedAt()).isEqualTo(DEFAULT_REVERSED_AT);
        assertThat(testOrderHistory.getReversalReason()).isEqualTo(UPDATED_REVERSAL_REASON);
    }

    @Test
    @Transactional
    void fullUpdateOrderHistoryWithPatch() throws Exception {
        // Initialize the database
        orderHistoryRepository.saveAndFlush(orderHistory);

        int databaseSizeBeforeUpdate = orderHistoryRepository.findAll().size();

        // Update the orderHistory using partial update
        OrderHistory partialUpdatedOrderHistory = new OrderHistory();
        partialUpdatedOrderHistory.setId(orderHistory.getId());

        partialUpdatedOrderHistory
            .eventType(UPDATED_EVENT_TYPE)
            .previousStatus(UPDATED_PREVIOUS_STATUS)
            .newStatus(UPDATED_NEW_STATUS)
            .eventDate(UPDATED_EVENT_DATE)
            .eventSource(UPDATED_EVENT_SOURCE)
            .description(UPDATED_DESCRIPTION)
            .notes(UPDATED_NOTES)
            .metadata(UPDATED_METADATA)
            .ipAddress(UPDATED_IP_ADDRESS)
            .userAgent(UPDATED_USER_AGENT)
            .location(UPDATED_LOCATION)
            .isSystemEvent(UPDATED_IS_SYSTEM_EVENT)
            .isPublicVisible(UPDATED_IS_PUBLIC_VISIBLE)
            .notificationSent(UPDATED_NOTIFICATION_SENT)
            .referenceNumber(UPDATED_REFERENCE_NUMBER)
            .amount(UPDATED_AMOUNT)
            .currency(UPDATED_CURRENCY)
            .attachments(UPDATED_ATTACHMENTS)
            .duration(UPDATED_DURATION)
            .errorCode(UPDATED_ERROR_CODE)
            .errorMessage(UPDATED_ERROR_MESSAGE)
            .retryCount(UPDATED_RETRY_COUNT)
            .isReversible(UPDATED_IS_REVERSIBLE)
            .reversedAt(UPDATED_REVERSED_AT)
            .reversalReason(UPDATED_REVERSAL_REASON);

        restOrderHistoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedOrderHistory.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedOrderHistory))
            )
            .andExpect(status().isOk());

        // Validate the OrderHistory in the database
        List<OrderHistory> orderHistoryList = orderHistoryRepository.findAll();
        assertThat(orderHistoryList).hasSize(databaseSizeBeforeUpdate);
        OrderHistory testOrderHistory = orderHistoryList.get(orderHistoryList.size() - 1);
        assertThat(testOrderHistory.getEventType()).isEqualTo(UPDATED_EVENT_TYPE);
        assertThat(testOrderHistory.getPreviousStatus()).isEqualTo(UPDATED_PREVIOUS_STATUS);
        assertThat(testOrderHistory.getNewStatus()).isEqualTo(UPDATED_NEW_STATUS);
        assertThat(testOrderHistory.getEventDate()).isEqualTo(UPDATED_EVENT_DATE);
        assertThat(testOrderHistory.getEventSource()).isEqualTo(UPDATED_EVENT_SOURCE);
        assertThat(testOrderHistory.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testOrderHistory.getNotes()).isEqualTo(UPDATED_NOTES);
        assertThat(testOrderHistory.getMetadata()).isEqualTo(UPDATED_METADATA);
        assertThat(testOrderHistory.getIpAddress()).isEqualTo(UPDATED_IP_ADDRESS);
        assertThat(testOrderHistory.getUserAgent()).isEqualTo(UPDATED_USER_AGENT);
        assertThat(testOrderHistory.getLocation()).isEqualTo(UPDATED_LOCATION);
        assertThat(testOrderHistory.getIsSystemEvent()).isEqualTo(UPDATED_IS_SYSTEM_EVENT);
        assertThat(testOrderHistory.getIsPublicVisible()).isEqualTo(UPDATED_IS_PUBLIC_VISIBLE);
        assertThat(testOrderHistory.getNotificationSent()).isEqualTo(UPDATED_NOTIFICATION_SENT);
        assertThat(testOrderHistory.getReferenceNumber()).isEqualTo(UPDATED_REFERENCE_NUMBER);
        assertThat(testOrderHistory.getAmount()).isEqualByComparingTo(UPDATED_AMOUNT);
        assertThat(testOrderHistory.getCurrency()).isEqualTo(UPDATED_CURRENCY);
        assertThat(testOrderHistory.getAttachments()).isEqualTo(UPDATED_ATTACHMENTS);
        assertThat(testOrderHistory.getDuration()).isEqualTo(UPDATED_DURATION);
        assertThat(testOrderHistory.getErrorCode()).isEqualTo(UPDATED_ERROR_CODE);
        assertThat(testOrderHistory.getErrorMessage()).isEqualTo(UPDATED_ERROR_MESSAGE);
        assertThat(testOrderHistory.getRetryCount()).isEqualTo(UPDATED_RETRY_COUNT);
        assertThat(testOrderHistory.getIsReversible()).isEqualTo(UPDATED_IS_REVERSIBLE);
        assertThat(testOrderHistory.getReversedAt()).isEqualTo(UPDATED_REVERSED_AT);
        assertThat(testOrderHistory.getReversalReason()).isEqualTo(UPDATED_REVERSAL_REASON);
    }

    @Test
    @Transactional
    void patchNonExistingOrderHistory() throws Exception {
        int databaseSizeBeforeUpdate = orderHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
        orderHistory.setId(count.incrementAndGet());

        // Create the OrderHistory
        OrderHistoryDTO orderHistoryDTO = orderHistoryMapper.toDto(orderHistory);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restOrderHistoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, orderHistoryDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(orderHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OrderHistory in the database
        List<OrderHistory> orderHistoryList = orderHistoryRepository.findAll();
        assertThat(orderHistoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchOrderHistory() throws Exception {
        int databaseSizeBeforeUpdate = orderHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
        orderHistory.setId(count.incrementAndGet());

        // Create the OrderHistory
        OrderHistoryDTO orderHistoryDTO = orderHistoryMapper.toDto(orderHistory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOrderHistoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(orderHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OrderHistory in the database
        List<OrderHistory> orderHistoryList = orderHistoryRepository.findAll();
        assertThat(orderHistoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamOrderHistory() throws Exception {
        int databaseSizeBeforeUpdate = orderHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
        orderHistory.setId(count.incrementAndGet());

        // Create the OrderHistory
        OrderHistoryDTO orderHistoryDTO = orderHistoryMapper.toDto(orderHistory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOrderHistoryMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(orderHistoryDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the OrderHistory in the database
        List<OrderHistory> orderHistoryList = orderHistoryRepository.findAll();
        assertThat(orderHistoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteOrderHistory() throws Exception {
        // Initialize the database
        orderHistoryRepository.saveAndFlush(orderHistory);
        orderHistoryRepository.save(orderHistory);
        orderHistorySearchRepository.save(orderHistory);

        int databaseSizeBeforeDelete = orderHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the orderHistory
        restOrderHistoryMockMvc
            .perform(delete(ENTITY_API_URL_ID, orderHistory.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<OrderHistory> orderHistoryList = orderHistoryRepository.findAll();
        assertThat(orderHistoryList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchOrderHistory() throws Exception {
        // Initialize the database
        orderHistory = orderHistoryRepository.saveAndFlush(orderHistory);
        orderHistorySearchRepository.save(orderHistory);

        // Search the orderHistory
        restOrderHistoryMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + orderHistory.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(orderHistory.getId().intValue())))
            .andExpect(jsonPath("$.[*].eventType").value(hasItem(DEFAULT_EVENT_TYPE.toString())))
            .andExpect(jsonPath("$.[*].previousStatus").value(hasItem(DEFAULT_PREVIOUS_STATUS.toString())))
            .andExpect(jsonPath("$.[*].newStatus").value(hasItem(DEFAULT_NEW_STATUS.toString())))
            .andExpect(jsonPath("$.[*].eventDate").value(hasItem(DEFAULT_EVENT_DATE.toString())))
            .andExpect(jsonPath("$.[*].eventSource").value(hasItem(DEFAULT_EVENT_SOURCE.toString())))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES.toString())))
            .andExpect(jsonPath("$.[*].metadata").value(hasItem(DEFAULT_METADATA)))
            .andExpect(jsonPath("$.[*].ipAddress").value(hasItem(DEFAULT_IP_ADDRESS)))
            .andExpect(jsonPath("$.[*].userAgent").value(hasItem(DEFAULT_USER_AGENT)))
            .andExpect(jsonPath("$.[*].location").value(hasItem(DEFAULT_LOCATION)))
            .andExpect(jsonPath("$.[*].isSystemEvent").value(hasItem(DEFAULT_IS_SYSTEM_EVENT.booleanValue())))
            .andExpect(jsonPath("$.[*].isPublicVisible").value(hasItem(DEFAULT_IS_PUBLIC_VISIBLE.booleanValue())))
            .andExpect(jsonPath("$.[*].notificationSent").value(hasItem(DEFAULT_NOTIFICATION_SENT.booleanValue())))
            .andExpect(jsonPath("$.[*].referenceNumber").value(hasItem(DEFAULT_REFERENCE_NUMBER)))
            .andExpect(jsonPath("$.[*].amount").value(hasItem(sameNumber(DEFAULT_AMOUNT))))
            .andExpect(jsonPath("$.[*].currency").value(hasItem(DEFAULT_CURRENCY)))
            .andExpect(jsonPath("$.[*].attachments").value(hasItem(DEFAULT_ATTACHMENTS)))
            .andExpect(jsonPath("$.[*].duration").value(hasItem(DEFAULT_DURATION)))
            .andExpect(jsonPath("$.[*].errorCode").value(hasItem(DEFAULT_ERROR_CODE)))
            .andExpect(jsonPath("$.[*].errorMessage").value(hasItem(DEFAULT_ERROR_MESSAGE)))
            .andExpect(jsonPath("$.[*].retryCount").value(hasItem(DEFAULT_RETRY_COUNT)))
            .andExpect(jsonPath("$.[*].isReversible").value(hasItem(DEFAULT_IS_REVERSIBLE.booleanValue())))
            .andExpect(jsonPath("$.[*].reversedAt").value(hasItem(DEFAULT_REVERSED_AT.toString())))
            .andExpect(jsonPath("$.[*].reversalReason").value(hasItem(DEFAULT_REVERSAL_REASON)));
    }
}
