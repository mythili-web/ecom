package com.ecom.web.rest;

import static com.ecom.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.ReturnOrder;
import com.ecom.domain.User;
import com.ecom.domain.enumeration.RefundMethod;
import com.ecom.domain.enumeration.ReturnReason;
import com.ecom.domain.enumeration.ReturnStatus;
import com.ecom.repository.ReturnOrderRepository;
import com.ecom.repository.search.ReturnOrderSearchRepository;
import com.ecom.service.dto.ReturnOrderDTO;
import com.ecom.service.mapper.ReturnOrderMapper;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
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
 * Integration tests for the {@link ReturnOrderResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ReturnOrderResourceIT {

    private static final String DEFAULT_RETURN_NUMBER = "AAAAAAAAAA";
    private static final String UPDATED_RETURN_NUMBER = "BBBBBBBBBB";

    private static final Instant DEFAULT_RETURN_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_RETURN_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final ReturnReason DEFAULT_REASON = ReturnReason.DEFECTIVE_PRODUCT;
    private static final ReturnReason UPDATED_REASON = ReturnReason.DAMAGED_PRODUCT;

    private static final ReturnStatus DEFAULT_STATUS = ReturnStatus.REQUESTED;
    private static final ReturnStatus UPDATED_STATUS = ReturnStatus.APPROVED;

    private static final BigDecimal DEFAULT_RETURN_AMOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_RETURN_AMOUNT = new BigDecimal(1);

    private static final BigDecimal DEFAULT_REFUND_AMOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_REFUND_AMOUNT = new BigDecimal(1);

    private static final RefundMethod DEFAULT_REFUND_METHOD = RefundMethod.ORIGINAL_PAYMENT;
    private static final RefundMethod UPDATED_REFUND_METHOD = RefundMethod.STORE_CREDIT;

    private static final Instant DEFAULT_REFUND_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_REFUND_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Boolean DEFAULT_IS_PICKUP_REQUIRED = false;
    private static final Boolean UPDATED_IS_PICKUP_REQUIRED = true;

    private static final LocalDate DEFAULT_PICKUP_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_PICKUP_DATE = LocalDate.now(ZoneId.systemDefault());

    private static final String DEFAULT_NOTES = "AAAAAAAAAA";
    private static final String UPDATED_NOTES = "BBBBBBBBBB";

    private static final String DEFAULT_IMAGES = "AAAAAAAAAA";
    private static final String UPDATED_IMAGES = "BBBBBBBBBB";

    private static final String DEFAULT_ADMIN_NOTES = "AAAAAAAAAA";
    private static final String UPDATED_ADMIN_NOTES = "BBBBBBBBBB";

    private static final Instant DEFAULT_PROCESSED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_PROCESSED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_MODIFIED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_MODIFIED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/return-orders";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/return-orders";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ReturnOrderRepository returnOrderRepository;

    @Autowired
    private ReturnOrderMapper returnOrderMapper;

    @Autowired
    private ReturnOrderSearchRepository returnOrderSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restReturnOrderMockMvc;

    private ReturnOrder returnOrder;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ReturnOrder createEntity(EntityManager em) {
        ReturnOrder returnOrder = new ReturnOrder()
            .returnNumber(DEFAULT_RETURN_NUMBER)
            .returnDate(DEFAULT_RETURN_DATE)
            .reason(DEFAULT_REASON)
            .status(DEFAULT_STATUS)
            .returnAmount(DEFAULT_RETURN_AMOUNT)
            .refundAmount(DEFAULT_REFUND_AMOUNT)
            .refundMethod(DEFAULT_REFUND_METHOD)
            .refundDate(DEFAULT_REFUND_DATE)
            .isPickupRequired(DEFAULT_IS_PICKUP_REQUIRED)
            .pickupDate(DEFAULT_PICKUP_DATE)
            .notes(DEFAULT_NOTES)
            .images(DEFAULT_IMAGES)
            .adminNotes(DEFAULT_ADMIN_NOTES)
            .processedDate(DEFAULT_PROCESSED_DATE)
            .createdDate(DEFAULT_CREATED_DATE)
            .modifiedDate(DEFAULT_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        returnOrder.setCreatedBy(user);
        return returnOrder;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ReturnOrder createUpdatedEntity(EntityManager em) {
        ReturnOrder returnOrder = new ReturnOrder()
            .returnNumber(UPDATED_RETURN_NUMBER)
            .returnDate(UPDATED_RETURN_DATE)
            .reason(UPDATED_REASON)
            .status(UPDATED_STATUS)
            .returnAmount(UPDATED_RETURN_AMOUNT)
            .refundAmount(UPDATED_REFUND_AMOUNT)
            .refundMethod(UPDATED_REFUND_METHOD)
            .refundDate(UPDATED_REFUND_DATE)
            .isPickupRequired(UPDATED_IS_PICKUP_REQUIRED)
            .pickupDate(UPDATED_PICKUP_DATE)
            .notes(UPDATED_NOTES)
            .images(UPDATED_IMAGES)
            .adminNotes(UPDATED_ADMIN_NOTES)
            .processedDate(UPDATED_PROCESSED_DATE)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        returnOrder.setCreatedBy(user);
        return returnOrder;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        returnOrderSearchRepository.deleteAll();
        assertThat(returnOrderSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        returnOrder = createEntity(em);
    }

    @Test
    @Transactional
    void createReturnOrder() throws Exception {
        int databaseSizeBeforeCreate = returnOrderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
        // Create the ReturnOrder
        ReturnOrderDTO returnOrderDTO = returnOrderMapper.toDto(returnOrder);
        restReturnOrderMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(returnOrderDTO))
            )
            .andExpect(status().isCreated());

        // Validate the ReturnOrder in the database
        List<ReturnOrder> returnOrderList = returnOrderRepository.findAll();
        assertThat(returnOrderList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        ReturnOrder testReturnOrder = returnOrderList.get(returnOrderList.size() - 1);
        assertThat(testReturnOrder.getReturnNumber()).isEqualTo(DEFAULT_RETURN_NUMBER);
        assertThat(testReturnOrder.getReturnDate()).isEqualTo(DEFAULT_RETURN_DATE);
        assertThat(testReturnOrder.getReason()).isEqualTo(DEFAULT_REASON);
        assertThat(testReturnOrder.getStatus()).isEqualTo(DEFAULT_STATUS);
        assertThat(testReturnOrder.getReturnAmount()).isEqualByComparingTo(DEFAULT_RETURN_AMOUNT);
        assertThat(testReturnOrder.getRefundAmount()).isEqualByComparingTo(DEFAULT_REFUND_AMOUNT);
        assertThat(testReturnOrder.getRefundMethod()).isEqualTo(DEFAULT_REFUND_METHOD);
        assertThat(testReturnOrder.getRefundDate()).isEqualTo(DEFAULT_REFUND_DATE);
        assertThat(testReturnOrder.getIsPickupRequired()).isEqualTo(DEFAULT_IS_PICKUP_REQUIRED);
        assertThat(testReturnOrder.getPickupDate()).isEqualTo(DEFAULT_PICKUP_DATE);
        assertThat(testReturnOrder.getNotes()).isEqualTo(DEFAULT_NOTES);
        assertThat(testReturnOrder.getImages()).isEqualTo(DEFAULT_IMAGES);
        assertThat(testReturnOrder.getAdminNotes()).isEqualTo(DEFAULT_ADMIN_NOTES);
        assertThat(testReturnOrder.getProcessedDate()).isEqualTo(DEFAULT_PROCESSED_DATE);
        assertThat(testReturnOrder.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testReturnOrder.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void createReturnOrderWithExistingId() throws Exception {
        // Create the ReturnOrder with an existing ID
        returnOrder.setId(1L);
        ReturnOrderDTO returnOrderDTO = returnOrderMapper.toDto(returnOrder);

        int databaseSizeBeforeCreate = returnOrderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restReturnOrderMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(returnOrderDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReturnOrder in the database
        List<ReturnOrder> returnOrderList = returnOrderRepository.findAll();
        assertThat(returnOrderList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkReturnNumberIsRequired() throws Exception {
        int databaseSizeBeforeTest = returnOrderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
        // set the field null
        returnOrder.setReturnNumber(null);

        // Create the ReturnOrder, which fails.
        ReturnOrderDTO returnOrderDTO = returnOrderMapper.toDto(returnOrder);

        restReturnOrderMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(returnOrderDTO))
            )
            .andExpect(status().isBadRequest());

        List<ReturnOrder> returnOrderList = returnOrderRepository.findAll();
        assertThat(returnOrderList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkReturnDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = returnOrderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
        // set the field null
        returnOrder.setReturnDate(null);

        // Create the ReturnOrder, which fails.
        ReturnOrderDTO returnOrderDTO = returnOrderMapper.toDto(returnOrder);

        restReturnOrderMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(returnOrderDTO))
            )
            .andExpect(status().isBadRequest());

        List<ReturnOrder> returnOrderList = returnOrderRepository.findAll();
        assertThat(returnOrderList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkReasonIsRequired() throws Exception {
        int databaseSizeBeforeTest = returnOrderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
        // set the field null
        returnOrder.setReason(null);

        // Create the ReturnOrder, which fails.
        ReturnOrderDTO returnOrderDTO = returnOrderMapper.toDto(returnOrder);

        restReturnOrderMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(returnOrderDTO))
            )
            .andExpect(status().isBadRequest());

        List<ReturnOrder> returnOrderList = returnOrderRepository.findAll();
        assertThat(returnOrderList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        int databaseSizeBeforeTest = returnOrderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
        // set the field null
        returnOrder.setStatus(null);

        // Create the ReturnOrder, which fails.
        ReturnOrderDTO returnOrderDTO = returnOrderMapper.toDto(returnOrder);

        restReturnOrderMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(returnOrderDTO))
            )
            .andExpect(status().isBadRequest());

        List<ReturnOrder> returnOrderList = returnOrderRepository.findAll();
        assertThat(returnOrderList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkReturnAmountIsRequired() throws Exception {
        int databaseSizeBeforeTest = returnOrderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
        // set the field null
        returnOrder.setReturnAmount(null);

        // Create the ReturnOrder, which fails.
        ReturnOrderDTO returnOrderDTO = returnOrderMapper.toDto(returnOrder);

        restReturnOrderMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(returnOrderDTO))
            )
            .andExpect(status().isBadRequest());

        List<ReturnOrder> returnOrderList = returnOrderRepository.findAll();
        assertThat(returnOrderList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = returnOrderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
        // set the field null
        returnOrder.setCreatedDate(null);

        // Create the ReturnOrder, which fails.
        ReturnOrderDTO returnOrderDTO = returnOrderMapper.toDto(returnOrder);

        restReturnOrderMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(returnOrderDTO))
            )
            .andExpect(status().isBadRequest());

        List<ReturnOrder> returnOrderList = returnOrderRepository.findAll();
        assertThat(returnOrderList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllReturnOrders() throws Exception {
        // Initialize the database
        returnOrderRepository.saveAndFlush(returnOrder);

        // Get all the returnOrderList
        restReturnOrderMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(returnOrder.getId().intValue())))
            .andExpect(jsonPath("$.[*].returnNumber").value(hasItem(DEFAULT_RETURN_NUMBER)))
            .andExpect(jsonPath("$.[*].returnDate").value(hasItem(DEFAULT_RETURN_DATE.toString())))
            .andExpect(jsonPath("$.[*].reason").value(hasItem(DEFAULT_REASON.toString())))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].returnAmount").value(hasItem(sameNumber(DEFAULT_RETURN_AMOUNT))))
            .andExpect(jsonPath("$.[*].refundAmount").value(hasItem(sameNumber(DEFAULT_REFUND_AMOUNT))))
            .andExpect(jsonPath("$.[*].refundMethod").value(hasItem(DEFAULT_REFUND_METHOD.toString())))
            .andExpect(jsonPath("$.[*].refundDate").value(hasItem(DEFAULT_REFUND_DATE.toString())))
            .andExpect(jsonPath("$.[*].isPickupRequired").value(hasItem(DEFAULT_IS_PICKUP_REQUIRED.booleanValue())))
            .andExpect(jsonPath("$.[*].pickupDate").value(hasItem(DEFAULT_PICKUP_DATE.toString())))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES.toString())))
            .andExpect(jsonPath("$.[*].images").value(hasItem(DEFAULT_IMAGES)))
            .andExpect(jsonPath("$.[*].adminNotes").value(hasItem(DEFAULT_ADMIN_NOTES.toString())))
            .andExpect(jsonPath("$.[*].processedDate").value(hasItem(DEFAULT_PROCESSED_DATE.toString())))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }

    @Test
    @Transactional
    void getReturnOrder() throws Exception {
        // Initialize the database
        returnOrderRepository.saveAndFlush(returnOrder);

        // Get the returnOrder
        restReturnOrderMockMvc
            .perform(get(ENTITY_API_URL_ID, returnOrder.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(returnOrder.getId().intValue()))
            .andExpect(jsonPath("$.returnNumber").value(DEFAULT_RETURN_NUMBER))
            .andExpect(jsonPath("$.returnDate").value(DEFAULT_RETURN_DATE.toString()))
            .andExpect(jsonPath("$.reason").value(DEFAULT_REASON.toString()))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.returnAmount").value(sameNumber(DEFAULT_RETURN_AMOUNT)))
            .andExpect(jsonPath("$.refundAmount").value(sameNumber(DEFAULT_REFUND_AMOUNT)))
            .andExpect(jsonPath("$.refundMethod").value(DEFAULT_REFUND_METHOD.toString()))
            .andExpect(jsonPath("$.refundDate").value(DEFAULT_REFUND_DATE.toString()))
            .andExpect(jsonPath("$.isPickupRequired").value(DEFAULT_IS_PICKUP_REQUIRED.booleanValue()))
            .andExpect(jsonPath("$.pickupDate").value(DEFAULT_PICKUP_DATE.toString()))
            .andExpect(jsonPath("$.notes").value(DEFAULT_NOTES.toString()))
            .andExpect(jsonPath("$.images").value(DEFAULT_IMAGES))
            .andExpect(jsonPath("$.adminNotes").value(DEFAULT_ADMIN_NOTES.toString()))
            .andExpect(jsonPath("$.processedDate").value(DEFAULT_PROCESSED_DATE.toString()))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.modifiedDate").value(DEFAULT_MODIFIED_DATE.toString()));
    }

    @Test
    @Transactional
    void getNonExistingReturnOrder() throws Exception {
        // Get the returnOrder
        restReturnOrderMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingReturnOrder() throws Exception {
        // Initialize the database
        returnOrderRepository.saveAndFlush(returnOrder);

        int databaseSizeBeforeUpdate = returnOrderRepository.findAll().size();
        returnOrderSearchRepository.save(returnOrder);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());

        // Update the returnOrder
        ReturnOrder updatedReturnOrder = returnOrderRepository.findById(returnOrder.getId()).get();
        // Disconnect from session so that the updates on updatedReturnOrder are not directly saved in db
        em.detach(updatedReturnOrder);
        updatedReturnOrder
            .returnNumber(UPDATED_RETURN_NUMBER)
            .returnDate(UPDATED_RETURN_DATE)
            .reason(UPDATED_REASON)
            .status(UPDATED_STATUS)
            .returnAmount(UPDATED_RETURN_AMOUNT)
            .refundAmount(UPDATED_REFUND_AMOUNT)
            .refundMethod(UPDATED_REFUND_METHOD)
            .refundDate(UPDATED_REFUND_DATE)
            .isPickupRequired(UPDATED_IS_PICKUP_REQUIRED)
            .pickupDate(UPDATED_PICKUP_DATE)
            .notes(UPDATED_NOTES)
            .images(UPDATED_IMAGES)
            .adminNotes(UPDATED_ADMIN_NOTES)
            .processedDate(UPDATED_PROCESSED_DATE)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        ReturnOrderDTO returnOrderDTO = returnOrderMapper.toDto(updatedReturnOrder);

        restReturnOrderMockMvc
            .perform(
                put(ENTITY_API_URL_ID, returnOrderDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(returnOrderDTO))
            )
            .andExpect(status().isOk());

        // Validate the ReturnOrder in the database
        List<ReturnOrder> returnOrderList = returnOrderRepository.findAll();
        assertThat(returnOrderList).hasSize(databaseSizeBeforeUpdate);
        ReturnOrder testReturnOrder = returnOrderList.get(returnOrderList.size() - 1);
        assertThat(testReturnOrder.getReturnNumber()).isEqualTo(UPDATED_RETURN_NUMBER);
        assertThat(testReturnOrder.getReturnDate()).isEqualTo(UPDATED_RETURN_DATE);
        assertThat(testReturnOrder.getReason()).isEqualTo(UPDATED_REASON);
        assertThat(testReturnOrder.getStatus()).isEqualTo(UPDATED_STATUS);
        assertThat(testReturnOrder.getReturnAmount()).isEqualByComparingTo(UPDATED_RETURN_AMOUNT);
        assertThat(testReturnOrder.getRefundAmount()).isEqualByComparingTo(UPDATED_REFUND_AMOUNT);
        assertThat(testReturnOrder.getRefundMethod()).isEqualTo(UPDATED_REFUND_METHOD);
        assertThat(testReturnOrder.getRefundDate()).isEqualTo(UPDATED_REFUND_DATE);
        assertThat(testReturnOrder.getIsPickupRequired()).isEqualTo(UPDATED_IS_PICKUP_REQUIRED);
        assertThat(testReturnOrder.getPickupDate()).isEqualTo(UPDATED_PICKUP_DATE);
        assertThat(testReturnOrder.getNotes()).isEqualTo(UPDATED_NOTES);
        assertThat(testReturnOrder.getImages()).isEqualTo(UPDATED_IMAGES);
        assertThat(testReturnOrder.getAdminNotes()).isEqualTo(UPDATED_ADMIN_NOTES);
        assertThat(testReturnOrder.getProcessedDate()).isEqualTo(UPDATED_PROCESSED_DATE);
        assertThat(testReturnOrder.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testReturnOrder.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<ReturnOrder> returnOrderSearchList = IterableUtils.toList(returnOrderSearchRepository.findAll());
                ReturnOrder testReturnOrderSearch = returnOrderSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testReturnOrderSearch.getReturnNumber()).isEqualTo(UPDATED_RETURN_NUMBER);
                assertThat(testReturnOrderSearch.getReturnDate()).isEqualTo(UPDATED_RETURN_DATE);
                assertThat(testReturnOrderSearch.getReason()).isEqualTo(UPDATED_REASON);
                assertThat(testReturnOrderSearch.getStatus()).isEqualTo(UPDATED_STATUS);
                assertThat(testReturnOrderSearch.getReturnAmount()).isEqualByComparingTo(UPDATED_RETURN_AMOUNT);
                assertThat(testReturnOrderSearch.getRefundAmount()).isEqualByComparingTo(UPDATED_REFUND_AMOUNT);
                assertThat(testReturnOrderSearch.getRefundMethod()).isEqualTo(UPDATED_REFUND_METHOD);
                assertThat(testReturnOrderSearch.getRefundDate()).isEqualTo(UPDATED_REFUND_DATE);
                assertThat(testReturnOrderSearch.getIsPickupRequired()).isEqualTo(UPDATED_IS_PICKUP_REQUIRED);
                assertThat(testReturnOrderSearch.getPickupDate()).isEqualTo(UPDATED_PICKUP_DATE);
                assertThat(testReturnOrderSearch.getNotes()).isEqualTo(UPDATED_NOTES);
                assertThat(testReturnOrderSearch.getImages()).isEqualTo(UPDATED_IMAGES);
                assertThat(testReturnOrderSearch.getAdminNotes()).isEqualTo(UPDATED_ADMIN_NOTES);
                assertThat(testReturnOrderSearch.getProcessedDate()).isEqualTo(UPDATED_PROCESSED_DATE);
                assertThat(testReturnOrderSearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testReturnOrderSearch.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
            });
    }

    @Test
    @Transactional
    void putNonExistingReturnOrder() throws Exception {
        int databaseSizeBeforeUpdate = returnOrderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
        returnOrder.setId(count.incrementAndGet());

        // Create the ReturnOrder
        ReturnOrderDTO returnOrderDTO = returnOrderMapper.toDto(returnOrder);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restReturnOrderMockMvc
            .perform(
                put(ENTITY_API_URL_ID, returnOrderDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(returnOrderDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReturnOrder in the database
        List<ReturnOrder> returnOrderList = returnOrderRepository.findAll();
        assertThat(returnOrderList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchReturnOrder() throws Exception {
        int databaseSizeBeforeUpdate = returnOrderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
        returnOrder.setId(count.incrementAndGet());

        // Create the ReturnOrder
        ReturnOrderDTO returnOrderDTO = returnOrderMapper.toDto(returnOrder);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReturnOrderMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(returnOrderDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReturnOrder in the database
        List<ReturnOrder> returnOrderList = returnOrderRepository.findAll();
        assertThat(returnOrderList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamReturnOrder() throws Exception {
        int databaseSizeBeforeUpdate = returnOrderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
        returnOrder.setId(count.incrementAndGet());

        // Create the ReturnOrder
        ReturnOrderDTO returnOrderDTO = returnOrderMapper.toDto(returnOrder);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReturnOrderMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(returnOrderDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ReturnOrder in the database
        List<ReturnOrder> returnOrderList = returnOrderRepository.findAll();
        assertThat(returnOrderList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateReturnOrderWithPatch() throws Exception {
        // Initialize the database
        returnOrderRepository.saveAndFlush(returnOrder);

        int databaseSizeBeforeUpdate = returnOrderRepository.findAll().size();

        // Update the returnOrder using partial update
        ReturnOrder partialUpdatedReturnOrder = new ReturnOrder();
        partialUpdatedReturnOrder.setId(returnOrder.getId());

        partialUpdatedReturnOrder
            .status(UPDATED_STATUS)
            .returnAmount(UPDATED_RETURN_AMOUNT)
            .isPickupRequired(UPDATED_IS_PICKUP_REQUIRED)
            .notes(UPDATED_NOTES)
            .createdDate(UPDATED_CREATED_DATE);

        restReturnOrderMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedReturnOrder.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedReturnOrder))
            )
            .andExpect(status().isOk());

        // Validate the ReturnOrder in the database
        List<ReturnOrder> returnOrderList = returnOrderRepository.findAll();
        assertThat(returnOrderList).hasSize(databaseSizeBeforeUpdate);
        ReturnOrder testReturnOrder = returnOrderList.get(returnOrderList.size() - 1);
        assertThat(testReturnOrder.getReturnNumber()).isEqualTo(DEFAULT_RETURN_NUMBER);
        assertThat(testReturnOrder.getReturnDate()).isEqualTo(DEFAULT_RETURN_DATE);
        assertThat(testReturnOrder.getReason()).isEqualTo(DEFAULT_REASON);
        assertThat(testReturnOrder.getStatus()).isEqualTo(UPDATED_STATUS);
        assertThat(testReturnOrder.getReturnAmount()).isEqualByComparingTo(UPDATED_RETURN_AMOUNT);
        assertThat(testReturnOrder.getRefundAmount()).isEqualByComparingTo(DEFAULT_REFUND_AMOUNT);
        assertThat(testReturnOrder.getRefundMethod()).isEqualTo(DEFAULT_REFUND_METHOD);
        assertThat(testReturnOrder.getRefundDate()).isEqualTo(DEFAULT_REFUND_DATE);
        assertThat(testReturnOrder.getIsPickupRequired()).isEqualTo(UPDATED_IS_PICKUP_REQUIRED);
        assertThat(testReturnOrder.getPickupDate()).isEqualTo(DEFAULT_PICKUP_DATE);
        assertThat(testReturnOrder.getNotes()).isEqualTo(UPDATED_NOTES);
        assertThat(testReturnOrder.getImages()).isEqualTo(DEFAULT_IMAGES);
        assertThat(testReturnOrder.getAdminNotes()).isEqualTo(DEFAULT_ADMIN_NOTES);
        assertThat(testReturnOrder.getProcessedDate()).isEqualTo(DEFAULT_PROCESSED_DATE);
        assertThat(testReturnOrder.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testReturnOrder.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void fullUpdateReturnOrderWithPatch() throws Exception {
        // Initialize the database
        returnOrderRepository.saveAndFlush(returnOrder);

        int databaseSizeBeforeUpdate = returnOrderRepository.findAll().size();

        // Update the returnOrder using partial update
        ReturnOrder partialUpdatedReturnOrder = new ReturnOrder();
        partialUpdatedReturnOrder.setId(returnOrder.getId());

        partialUpdatedReturnOrder
            .returnNumber(UPDATED_RETURN_NUMBER)
            .returnDate(UPDATED_RETURN_DATE)
            .reason(UPDATED_REASON)
            .status(UPDATED_STATUS)
            .returnAmount(UPDATED_RETURN_AMOUNT)
            .refundAmount(UPDATED_REFUND_AMOUNT)
            .refundMethod(UPDATED_REFUND_METHOD)
            .refundDate(UPDATED_REFUND_DATE)
            .isPickupRequired(UPDATED_IS_PICKUP_REQUIRED)
            .pickupDate(UPDATED_PICKUP_DATE)
            .notes(UPDATED_NOTES)
            .images(UPDATED_IMAGES)
            .adminNotes(UPDATED_ADMIN_NOTES)
            .processedDate(UPDATED_PROCESSED_DATE)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restReturnOrderMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedReturnOrder.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedReturnOrder))
            )
            .andExpect(status().isOk());

        // Validate the ReturnOrder in the database
        List<ReturnOrder> returnOrderList = returnOrderRepository.findAll();
        assertThat(returnOrderList).hasSize(databaseSizeBeforeUpdate);
        ReturnOrder testReturnOrder = returnOrderList.get(returnOrderList.size() - 1);
        assertThat(testReturnOrder.getReturnNumber()).isEqualTo(UPDATED_RETURN_NUMBER);
        assertThat(testReturnOrder.getReturnDate()).isEqualTo(UPDATED_RETURN_DATE);
        assertThat(testReturnOrder.getReason()).isEqualTo(UPDATED_REASON);
        assertThat(testReturnOrder.getStatus()).isEqualTo(UPDATED_STATUS);
        assertThat(testReturnOrder.getReturnAmount()).isEqualByComparingTo(UPDATED_RETURN_AMOUNT);
        assertThat(testReturnOrder.getRefundAmount()).isEqualByComparingTo(UPDATED_REFUND_AMOUNT);
        assertThat(testReturnOrder.getRefundMethod()).isEqualTo(UPDATED_REFUND_METHOD);
        assertThat(testReturnOrder.getRefundDate()).isEqualTo(UPDATED_REFUND_DATE);
        assertThat(testReturnOrder.getIsPickupRequired()).isEqualTo(UPDATED_IS_PICKUP_REQUIRED);
        assertThat(testReturnOrder.getPickupDate()).isEqualTo(UPDATED_PICKUP_DATE);
        assertThat(testReturnOrder.getNotes()).isEqualTo(UPDATED_NOTES);
        assertThat(testReturnOrder.getImages()).isEqualTo(UPDATED_IMAGES);
        assertThat(testReturnOrder.getAdminNotes()).isEqualTo(UPDATED_ADMIN_NOTES);
        assertThat(testReturnOrder.getProcessedDate()).isEqualTo(UPDATED_PROCESSED_DATE);
        assertThat(testReturnOrder.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testReturnOrder.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void patchNonExistingReturnOrder() throws Exception {
        int databaseSizeBeforeUpdate = returnOrderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
        returnOrder.setId(count.incrementAndGet());

        // Create the ReturnOrder
        ReturnOrderDTO returnOrderDTO = returnOrderMapper.toDto(returnOrder);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restReturnOrderMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, returnOrderDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(returnOrderDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReturnOrder in the database
        List<ReturnOrder> returnOrderList = returnOrderRepository.findAll();
        assertThat(returnOrderList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchReturnOrder() throws Exception {
        int databaseSizeBeforeUpdate = returnOrderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
        returnOrder.setId(count.incrementAndGet());

        // Create the ReturnOrder
        ReturnOrderDTO returnOrderDTO = returnOrderMapper.toDto(returnOrder);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReturnOrderMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(returnOrderDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReturnOrder in the database
        List<ReturnOrder> returnOrderList = returnOrderRepository.findAll();
        assertThat(returnOrderList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamReturnOrder() throws Exception {
        int databaseSizeBeforeUpdate = returnOrderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
        returnOrder.setId(count.incrementAndGet());

        // Create the ReturnOrder
        ReturnOrderDTO returnOrderDTO = returnOrderMapper.toDto(returnOrder);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReturnOrderMockMvc
            .perform(
                patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(TestUtil.convertObjectToJsonBytes(returnOrderDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the ReturnOrder in the database
        List<ReturnOrder> returnOrderList = returnOrderRepository.findAll();
        assertThat(returnOrderList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteReturnOrder() throws Exception {
        // Initialize the database
        returnOrderRepository.saveAndFlush(returnOrder);
        returnOrderRepository.save(returnOrder);
        returnOrderSearchRepository.save(returnOrder);

        int databaseSizeBeforeDelete = returnOrderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the returnOrder
        restReturnOrderMockMvc
            .perform(delete(ENTITY_API_URL_ID, returnOrder.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<ReturnOrder> returnOrderList = returnOrderRepository.findAll();
        assertThat(returnOrderList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchReturnOrder() throws Exception {
        // Initialize the database
        returnOrder = returnOrderRepository.saveAndFlush(returnOrder);
        returnOrderSearchRepository.save(returnOrder);

        // Search the returnOrder
        restReturnOrderMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + returnOrder.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(returnOrder.getId().intValue())))
            .andExpect(jsonPath("$.[*].returnNumber").value(hasItem(DEFAULT_RETURN_NUMBER)))
            .andExpect(jsonPath("$.[*].returnDate").value(hasItem(DEFAULT_RETURN_DATE.toString())))
            .andExpect(jsonPath("$.[*].reason").value(hasItem(DEFAULT_REASON.toString())))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].returnAmount").value(hasItem(sameNumber(DEFAULT_RETURN_AMOUNT))))
            .andExpect(jsonPath("$.[*].refundAmount").value(hasItem(sameNumber(DEFAULT_REFUND_AMOUNT))))
            .andExpect(jsonPath("$.[*].refundMethod").value(hasItem(DEFAULT_REFUND_METHOD.toString())))
            .andExpect(jsonPath("$.[*].refundDate").value(hasItem(DEFAULT_REFUND_DATE.toString())))
            .andExpect(jsonPath("$.[*].isPickupRequired").value(hasItem(DEFAULT_IS_PICKUP_REQUIRED.booleanValue())))
            .andExpect(jsonPath("$.[*].pickupDate").value(hasItem(DEFAULT_PICKUP_DATE.toString())))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES.toString())))
            .andExpect(jsonPath("$.[*].images").value(hasItem(DEFAULT_IMAGES)))
            .andExpect(jsonPath("$.[*].adminNotes").value(hasItem(DEFAULT_ADMIN_NOTES.toString())))
            .andExpect(jsonPath("$.[*].processedDate").value(hasItem(DEFAULT_PROCESSED_DATE.toString())))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }
}
