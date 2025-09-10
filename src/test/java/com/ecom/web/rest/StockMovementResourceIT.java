package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.StockMovement;
import com.ecom.domain.User;
import com.ecom.domain.enumeration.MovementType;
import com.ecom.repository.StockMovementRepository;
import com.ecom.repository.search.StockMovementSearchRepository;
import com.ecom.service.dto.StockMovementDTO;
import com.ecom.service.mapper.StockMovementMapper;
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
 * Integration tests for the {@link StockMovementResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class StockMovementResourceIT {

    private static final MovementType DEFAULT_MOVEMENT_TYPE = MovementType.STOCK_IN;
    private static final MovementType UPDATED_MOVEMENT_TYPE = MovementType.STOCK_OUT;

    private static final Integer DEFAULT_QUANTITY = 1;
    private static final Integer UPDATED_QUANTITY = 2;

    private static final Integer DEFAULT_PREVIOUS_STOCK = 1;
    private static final Integer UPDATED_PREVIOUS_STOCK = 2;

    private static final Integer DEFAULT_CURRENT_STOCK = 1;
    private static final Integer UPDATED_CURRENT_STOCK = 2;

    private static final String DEFAULT_REASON = "AAAAAAAAAA";
    private static final String UPDATED_REASON = "BBBBBBBBBB";

    private static final String DEFAULT_REFERENCE_NUMBER = "AAAAAAAAAA";
    private static final String UPDATED_REFERENCE_NUMBER = "BBBBBBBBBB";

    private static final Instant DEFAULT_MOVEMENT_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_MOVEMENT_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_NOTES = "AAAAAAAAAA";
    private static final String UPDATED_NOTES = "BBBBBBBBBB";

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_MODIFIED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_MODIFIED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/stock-movements";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/stock-movements";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private StockMovementRepository stockMovementRepository;

    @Autowired
    private StockMovementMapper stockMovementMapper;

    @Autowired
    private StockMovementSearchRepository stockMovementSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restStockMovementMockMvc;

    private StockMovement stockMovement;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static StockMovement createEntity(EntityManager em) {
        StockMovement stockMovement = new StockMovement()
            .movementType(DEFAULT_MOVEMENT_TYPE)
            .quantity(DEFAULT_QUANTITY)
            .previousStock(DEFAULT_PREVIOUS_STOCK)
            .currentStock(DEFAULT_CURRENT_STOCK)
            .reason(DEFAULT_REASON)
            .referenceNumber(DEFAULT_REFERENCE_NUMBER)
            .movementDate(DEFAULT_MOVEMENT_DATE)
            .notes(DEFAULT_NOTES)
            .createdDate(DEFAULT_CREATED_DATE)
            .modifiedDate(DEFAULT_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        stockMovement.setCreatedBy(user);
        return stockMovement;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static StockMovement createUpdatedEntity(EntityManager em) {
        StockMovement stockMovement = new StockMovement()
            .movementType(UPDATED_MOVEMENT_TYPE)
            .quantity(UPDATED_QUANTITY)
            .previousStock(UPDATED_PREVIOUS_STOCK)
            .currentStock(UPDATED_CURRENT_STOCK)
            .reason(UPDATED_REASON)
            .referenceNumber(UPDATED_REFERENCE_NUMBER)
            .movementDate(UPDATED_MOVEMENT_DATE)
            .notes(UPDATED_NOTES)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        stockMovement.setCreatedBy(user);
        return stockMovement;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        stockMovementSearchRepository.deleteAll();
        assertThat(stockMovementSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        stockMovement = createEntity(em);
    }

    @Test
    @Transactional
    void createStockMovement() throws Exception {
        int databaseSizeBeforeCreate = stockMovementRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(stockMovementSearchRepository.findAll());
        // Create the StockMovement
        StockMovementDTO stockMovementDTO = stockMovementMapper.toDto(stockMovement);
        restStockMovementMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(stockMovementDTO))
            )
            .andExpect(status().isCreated());

        // Validate the StockMovement in the database
        List<StockMovement> stockMovementList = stockMovementRepository.findAll();
        assertThat(stockMovementList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(stockMovementSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        StockMovement testStockMovement = stockMovementList.get(stockMovementList.size() - 1);
        assertThat(testStockMovement.getMovementType()).isEqualTo(DEFAULT_MOVEMENT_TYPE);
        assertThat(testStockMovement.getQuantity()).isEqualTo(DEFAULT_QUANTITY);
        assertThat(testStockMovement.getPreviousStock()).isEqualTo(DEFAULT_PREVIOUS_STOCK);
        assertThat(testStockMovement.getCurrentStock()).isEqualTo(DEFAULT_CURRENT_STOCK);
        assertThat(testStockMovement.getReason()).isEqualTo(DEFAULT_REASON);
        assertThat(testStockMovement.getReferenceNumber()).isEqualTo(DEFAULT_REFERENCE_NUMBER);
        assertThat(testStockMovement.getMovementDate()).isEqualTo(DEFAULT_MOVEMENT_DATE);
        assertThat(testStockMovement.getNotes()).isEqualTo(DEFAULT_NOTES);
        assertThat(testStockMovement.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testStockMovement.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void createStockMovementWithExistingId() throws Exception {
        // Create the StockMovement with an existing ID
        stockMovement.setId(1L);
        StockMovementDTO stockMovementDTO = stockMovementMapper.toDto(stockMovement);

        int databaseSizeBeforeCreate = stockMovementRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(stockMovementSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restStockMovementMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(stockMovementDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the StockMovement in the database
        List<StockMovement> stockMovementList = stockMovementRepository.findAll();
        assertThat(stockMovementList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(stockMovementSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkMovementTypeIsRequired() throws Exception {
        int databaseSizeBeforeTest = stockMovementRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(stockMovementSearchRepository.findAll());
        // set the field null
        stockMovement.setMovementType(null);

        // Create the StockMovement, which fails.
        StockMovementDTO stockMovementDTO = stockMovementMapper.toDto(stockMovement);

        restStockMovementMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(stockMovementDTO))
            )
            .andExpect(status().isBadRequest());

        List<StockMovement> stockMovementList = stockMovementRepository.findAll();
        assertThat(stockMovementList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(stockMovementSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkQuantityIsRequired() throws Exception {
        int databaseSizeBeforeTest = stockMovementRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(stockMovementSearchRepository.findAll());
        // set the field null
        stockMovement.setQuantity(null);

        // Create the StockMovement, which fails.
        StockMovementDTO stockMovementDTO = stockMovementMapper.toDto(stockMovement);

        restStockMovementMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(stockMovementDTO))
            )
            .andExpect(status().isBadRequest());

        List<StockMovement> stockMovementList = stockMovementRepository.findAll();
        assertThat(stockMovementList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(stockMovementSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkMovementDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = stockMovementRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(stockMovementSearchRepository.findAll());
        // set the field null
        stockMovement.setMovementDate(null);

        // Create the StockMovement, which fails.
        StockMovementDTO stockMovementDTO = stockMovementMapper.toDto(stockMovement);

        restStockMovementMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(stockMovementDTO))
            )
            .andExpect(status().isBadRequest());

        List<StockMovement> stockMovementList = stockMovementRepository.findAll();
        assertThat(stockMovementList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(stockMovementSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = stockMovementRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(stockMovementSearchRepository.findAll());
        // set the field null
        stockMovement.setCreatedDate(null);

        // Create the StockMovement, which fails.
        StockMovementDTO stockMovementDTO = stockMovementMapper.toDto(stockMovement);

        restStockMovementMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(stockMovementDTO))
            )
            .andExpect(status().isBadRequest());

        List<StockMovement> stockMovementList = stockMovementRepository.findAll();
        assertThat(stockMovementList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(stockMovementSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllStockMovements() throws Exception {
        // Initialize the database
        stockMovementRepository.saveAndFlush(stockMovement);

        // Get all the stockMovementList
        restStockMovementMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(stockMovement.getId().intValue())))
            .andExpect(jsonPath("$.[*].movementType").value(hasItem(DEFAULT_MOVEMENT_TYPE.toString())))
            .andExpect(jsonPath("$.[*].quantity").value(hasItem(DEFAULT_QUANTITY)))
            .andExpect(jsonPath("$.[*].previousStock").value(hasItem(DEFAULT_PREVIOUS_STOCK)))
            .andExpect(jsonPath("$.[*].currentStock").value(hasItem(DEFAULT_CURRENT_STOCK)))
            .andExpect(jsonPath("$.[*].reason").value(hasItem(DEFAULT_REASON)))
            .andExpect(jsonPath("$.[*].referenceNumber").value(hasItem(DEFAULT_REFERENCE_NUMBER)))
            .andExpect(jsonPath("$.[*].movementDate").value(hasItem(DEFAULT_MOVEMENT_DATE.toString())))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }

    @Test
    @Transactional
    void getStockMovement() throws Exception {
        // Initialize the database
        stockMovementRepository.saveAndFlush(stockMovement);

        // Get the stockMovement
        restStockMovementMockMvc
            .perform(get(ENTITY_API_URL_ID, stockMovement.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(stockMovement.getId().intValue()))
            .andExpect(jsonPath("$.movementType").value(DEFAULT_MOVEMENT_TYPE.toString()))
            .andExpect(jsonPath("$.quantity").value(DEFAULT_QUANTITY))
            .andExpect(jsonPath("$.previousStock").value(DEFAULT_PREVIOUS_STOCK))
            .andExpect(jsonPath("$.currentStock").value(DEFAULT_CURRENT_STOCK))
            .andExpect(jsonPath("$.reason").value(DEFAULT_REASON))
            .andExpect(jsonPath("$.referenceNumber").value(DEFAULT_REFERENCE_NUMBER))
            .andExpect(jsonPath("$.movementDate").value(DEFAULT_MOVEMENT_DATE.toString()))
            .andExpect(jsonPath("$.notes").value(DEFAULT_NOTES))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.modifiedDate").value(DEFAULT_MODIFIED_DATE.toString()));
    }

    @Test
    @Transactional
    void getNonExistingStockMovement() throws Exception {
        // Get the stockMovement
        restStockMovementMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingStockMovement() throws Exception {
        // Initialize the database
        stockMovementRepository.saveAndFlush(stockMovement);

        int databaseSizeBeforeUpdate = stockMovementRepository.findAll().size();
        stockMovementSearchRepository.save(stockMovement);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(stockMovementSearchRepository.findAll());

        // Update the stockMovement
        StockMovement updatedStockMovement = stockMovementRepository.findById(stockMovement.getId()).get();
        // Disconnect from session so that the updates on updatedStockMovement are not directly saved in db
        em.detach(updatedStockMovement);
        updatedStockMovement
            .movementType(UPDATED_MOVEMENT_TYPE)
            .quantity(UPDATED_QUANTITY)
            .previousStock(UPDATED_PREVIOUS_STOCK)
            .currentStock(UPDATED_CURRENT_STOCK)
            .reason(UPDATED_REASON)
            .referenceNumber(UPDATED_REFERENCE_NUMBER)
            .movementDate(UPDATED_MOVEMENT_DATE)
            .notes(UPDATED_NOTES)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        StockMovementDTO stockMovementDTO = stockMovementMapper.toDto(updatedStockMovement);

        restStockMovementMockMvc
            .perform(
                put(ENTITY_API_URL_ID, stockMovementDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(stockMovementDTO))
            )
            .andExpect(status().isOk());

        // Validate the StockMovement in the database
        List<StockMovement> stockMovementList = stockMovementRepository.findAll();
        assertThat(stockMovementList).hasSize(databaseSizeBeforeUpdate);
        StockMovement testStockMovement = stockMovementList.get(stockMovementList.size() - 1);
        assertThat(testStockMovement.getMovementType()).isEqualTo(UPDATED_MOVEMENT_TYPE);
        assertThat(testStockMovement.getQuantity()).isEqualTo(UPDATED_QUANTITY);
        assertThat(testStockMovement.getPreviousStock()).isEqualTo(UPDATED_PREVIOUS_STOCK);
        assertThat(testStockMovement.getCurrentStock()).isEqualTo(UPDATED_CURRENT_STOCK);
        assertThat(testStockMovement.getReason()).isEqualTo(UPDATED_REASON);
        assertThat(testStockMovement.getReferenceNumber()).isEqualTo(UPDATED_REFERENCE_NUMBER);
        assertThat(testStockMovement.getMovementDate()).isEqualTo(UPDATED_MOVEMENT_DATE);
        assertThat(testStockMovement.getNotes()).isEqualTo(UPDATED_NOTES);
        assertThat(testStockMovement.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testStockMovement.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(stockMovementSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<StockMovement> stockMovementSearchList = IterableUtils.toList(stockMovementSearchRepository.findAll());
                StockMovement testStockMovementSearch = stockMovementSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testStockMovementSearch.getMovementType()).isEqualTo(UPDATED_MOVEMENT_TYPE);
                assertThat(testStockMovementSearch.getQuantity()).isEqualTo(UPDATED_QUANTITY);
                assertThat(testStockMovementSearch.getPreviousStock()).isEqualTo(UPDATED_PREVIOUS_STOCK);
                assertThat(testStockMovementSearch.getCurrentStock()).isEqualTo(UPDATED_CURRENT_STOCK);
                assertThat(testStockMovementSearch.getReason()).isEqualTo(UPDATED_REASON);
                assertThat(testStockMovementSearch.getReferenceNumber()).isEqualTo(UPDATED_REFERENCE_NUMBER);
                assertThat(testStockMovementSearch.getMovementDate()).isEqualTo(UPDATED_MOVEMENT_DATE);
                assertThat(testStockMovementSearch.getNotes()).isEqualTo(UPDATED_NOTES);
                assertThat(testStockMovementSearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testStockMovementSearch.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
            });
    }

    @Test
    @Transactional
    void putNonExistingStockMovement() throws Exception {
        int databaseSizeBeforeUpdate = stockMovementRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(stockMovementSearchRepository.findAll());
        stockMovement.setId(count.incrementAndGet());

        // Create the StockMovement
        StockMovementDTO stockMovementDTO = stockMovementMapper.toDto(stockMovement);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restStockMovementMockMvc
            .perform(
                put(ENTITY_API_URL_ID, stockMovementDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(stockMovementDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the StockMovement in the database
        List<StockMovement> stockMovementList = stockMovementRepository.findAll();
        assertThat(stockMovementList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(stockMovementSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchStockMovement() throws Exception {
        int databaseSizeBeforeUpdate = stockMovementRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(stockMovementSearchRepository.findAll());
        stockMovement.setId(count.incrementAndGet());

        // Create the StockMovement
        StockMovementDTO stockMovementDTO = stockMovementMapper.toDto(stockMovement);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStockMovementMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(stockMovementDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the StockMovement in the database
        List<StockMovement> stockMovementList = stockMovementRepository.findAll();
        assertThat(stockMovementList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(stockMovementSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamStockMovement() throws Exception {
        int databaseSizeBeforeUpdate = stockMovementRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(stockMovementSearchRepository.findAll());
        stockMovement.setId(count.incrementAndGet());

        // Create the StockMovement
        StockMovementDTO stockMovementDTO = stockMovementMapper.toDto(stockMovement);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStockMovementMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(stockMovementDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the StockMovement in the database
        List<StockMovement> stockMovementList = stockMovementRepository.findAll();
        assertThat(stockMovementList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(stockMovementSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateStockMovementWithPatch() throws Exception {
        // Initialize the database
        stockMovementRepository.saveAndFlush(stockMovement);

        int databaseSizeBeforeUpdate = stockMovementRepository.findAll().size();

        // Update the stockMovement using partial update
        StockMovement partialUpdatedStockMovement = new StockMovement();
        partialUpdatedStockMovement.setId(stockMovement.getId());

        partialUpdatedStockMovement.quantity(UPDATED_QUANTITY).currentStock(UPDATED_CURRENT_STOCK).modifiedDate(UPDATED_MODIFIED_DATE);

        restStockMovementMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedStockMovement.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedStockMovement))
            )
            .andExpect(status().isOk());

        // Validate the StockMovement in the database
        List<StockMovement> stockMovementList = stockMovementRepository.findAll();
        assertThat(stockMovementList).hasSize(databaseSizeBeforeUpdate);
        StockMovement testStockMovement = stockMovementList.get(stockMovementList.size() - 1);
        assertThat(testStockMovement.getMovementType()).isEqualTo(DEFAULT_MOVEMENT_TYPE);
        assertThat(testStockMovement.getQuantity()).isEqualTo(UPDATED_QUANTITY);
        assertThat(testStockMovement.getPreviousStock()).isEqualTo(DEFAULT_PREVIOUS_STOCK);
        assertThat(testStockMovement.getCurrentStock()).isEqualTo(UPDATED_CURRENT_STOCK);
        assertThat(testStockMovement.getReason()).isEqualTo(DEFAULT_REASON);
        assertThat(testStockMovement.getReferenceNumber()).isEqualTo(DEFAULT_REFERENCE_NUMBER);
        assertThat(testStockMovement.getMovementDate()).isEqualTo(DEFAULT_MOVEMENT_DATE);
        assertThat(testStockMovement.getNotes()).isEqualTo(DEFAULT_NOTES);
        assertThat(testStockMovement.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testStockMovement.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void fullUpdateStockMovementWithPatch() throws Exception {
        // Initialize the database
        stockMovementRepository.saveAndFlush(stockMovement);

        int databaseSizeBeforeUpdate = stockMovementRepository.findAll().size();

        // Update the stockMovement using partial update
        StockMovement partialUpdatedStockMovement = new StockMovement();
        partialUpdatedStockMovement.setId(stockMovement.getId());

        partialUpdatedStockMovement
            .movementType(UPDATED_MOVEMENT_TYPE)
            .quantity(UPDATED_QUANTITY)
            .previousStock(UPDATED_PREVIOUS_STOCK)
            .currentStock(UPDATED_CURRENT_STOCK)
            .reason(UPDATED_REASON)
            .referenceNumber(UPDATED_REFERENCE_NUMBER)
            .movementDate(UPDATED_MOVEMENT_DATE)
            .notes(UPDATED_NOTES)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restStockMovementMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedStockMovement.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedStockMovement))
            )
            .andExpect(status().isOk());

        // Validate the StockMovement in the database
        List<StockMovement> stockMovementList = stockMovementRepository.findAll();
        assertThat(stockMovementList).hasSize(databaseSizeBeforeUpdate);
        StockMovement testStockMovement = stockMovementList.get(stockMovementList.size() - 1);
        assertThat(testStockMovement.getMovementType()).isEqualTo(UPDATED_MOVEMENT_TYPE);
        assertThat(testStockMovement.getQuantity()).isEqualTo(UPDATED_QUANTITY);
        assertThat(testStockMovement.getPreviousStock()).isEqualTo(UPDATED_PREVIOUS_STOCK);
        assertThat(testStockMovement.getCurrentStock()).isEqualTo(UPDATED_CURRENT_STOCK);
        assertThat(testStockMovement.getReason()).isEqualTo(UPDATED_REASON);
        assertThat(testStockMovement.getReferenceNumber()).isEqualTo(UPDATED_REFERENCE_NUMBER);
        assertThat(testStockMovement.getMovementDate()).isEqualTo(UPDATED_MOVEMENT_DATE);
        assertThat(testStockMovement.getNotes()).isEqualTo(UPDATED_NOTES);
        assertThat(testStockMovement.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testStockMovement.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void patchNonExistingStockMovement() throws Exception {
        int databaseSizeBeforeUpdate = stockMovementRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(stockMovementSearchRepository.findAll());
        stockMovement.setId(count.incrementAndGet());

        // Create the StockMovement
        StockMovementDTO stockMovementDTO = stockMovementMapper.toDto(stockMovement);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restStockMovementMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, stockMovementDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(stockMovementDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the StockMovement in the database
        List<StockMovement> stockMovementList = stockMovementRepository.findAll();
        assertThat(stockMovementList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(stockMovementSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchStockMovement() throws Exception {
        int databaseSizeBeforeUpdate = stockMovementRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(stockMovementSearchRepository.findAll());
        stockMovement.setId(count.incrementAndGet());

        // Create the StockMovement
        StockMovementDTO stockMovementDTO = stockMovementMapper.toDto(stockMovement);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStockMovementMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(stockMovementDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the StockMovement in the database
        List<StockMovement> stockMovementList = stockMovementRepository.findAll();
        assertThat(stockMovementList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(stockMovementSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamStockMovement() throws Exception {
        int databaseSizeBeforeUpdate = stockMovementRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(stockMovementSearchRepository.findAll());
        stockMovement.setId(count.incrementAndGet());

        // Create the StockMovement
        StockMovementDTO stockMovementDTO = stockMovementMapper.toDto(stockMovement);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStockMovementMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(stockMovementDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the StockMovement in the database
        List<StockMovement> stockMovementList = stockMovementRepository.findAll();
        assertThat(stockMovementList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(stockMovementSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteStockMovement() throws Exception {
        // Initialize the database
        stockMovementRepository.saveAndFlush(stockMovement);
        stockMovementRepository.save(stockMovement);
        stockMovementSearchRepository.save(stockMovement);

        int databaseSizeBeforeDelete = stockMovementRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(stockMovementSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the stockMovement
        restStockMovementMockMvc
            .perform(delete(ENTITY_API_URL_ID, stockMovement.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<StockMovement> stockMovementList = stockMovementRepository.findAll();
        assertThat(stockMovementList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(stockMovementSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchStockMovement() throws Exception {
        // Initialize the database
        stockMovement = stockMovementRepository.saveAndFlush(stockMovement);
        stockMovementSearchRepository.save(stockMovement);

        // Search the stockMovement
        restStockMovementMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + stockMovement.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(stockMovement.getId().intValue())))
            .andExpect(jsonPath("$.[*].movementType").value(hasItem(DEFAULT_MOVEMENT_TYPE.toString())))
            .andExpect(jsonPath("$.[*].quantity").value(hasItem(DEFAULT_QUANTITY)))
            .andExpect(jsonPath("$.[*].previousStock").value(hasItem(DEFAULT_PREVIOUS_STOCK)))
            .andExpect(jsonPath("$.[*].currentStock").value(hasItem(DEFAULT_CURRENT_STOCK)))
            .andExpect(jsonPath("$.[*].reason").value(hasItem(DEFAULT_REASON)))
            .andExpect(jsonPath("$.[*].referenceNumber").value(hasItem(DEFAULT_REFERENCE_NUMBER)))
            .andExpect(jsonPath("$.[*].movementDate").value(hasItem(DEFAULT_MOVEMENT_DATE.toString())))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }
}
