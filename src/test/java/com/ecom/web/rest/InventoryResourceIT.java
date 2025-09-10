package com.ecom.web.rest;

import static com.ecom.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.Inventory;
import com.ecom.domain.User;
import com.ecom.repository.InventoryRepository;
import com.ecom.repository.search.InventorySearchRepository;
import com.ecom.service.dto.InventoryDTO;
import com.ecom.service.mapper.InventoryMapper;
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

/**
 * Integration tests for the {@link InventoryResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class InventoryResourceIT {

    private static final String DEFAULT_SKU = "AAAAAAAAAA";
    private static final String UPDATED_SKU = "BBBBBBBBBB";

    private static final Integer DEFAULT_QUANTITY = 0;
    private static final Integer UPDATED_QUANTITY = 1;

    private static final Integer DEFAULT_RESERVED_QUANTITY = 0;
    private static final Integer UPDATED_RESERVED_QUANTITY = 1;

    private static final Integer DEFAULT_AVAILABLE_QUANTITY = 0;
    private static final Integer UPDATED_AVAILABLE_QUANTITY = 1;

    private static final Integer DEFAULT_REORDER_LEVEL = 0;
    private static final Integer UPDATED_REORDER_LEVEL = 1;

    private static final Integer DEFAULT_MAX_STOCK_LEVEL = 1;
    private static final Integer UPDATED_MAX_STOCK_LEVEL = 2;

    private static final Instant DEFAULT_LAST_RESTOCKED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_LAST_RESTOCKED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_LAST_SOLD_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_LAST_SOLD_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_LOCATION = "AAAAAAAAAA";
    private static final String UPDATED_LOCATION = "BBBBBBBBBB";

    private static final String DEFAULT_BATCH_NUMBER = "AAAAAAAAAA";
    private static final String UPDATED_BATCH_NUMBER = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_EXPIRY_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_EXPIRY_DATE = LocalDate.now(ZoneId.systemDefault());

    private static final BigDecimal DEFAULT_COST_PRICE = new BigDecimal(0);
    private static final BigDecimal UPDATED_COST_PRICE = new BigDecimal(1);

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_MODIFIED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_MODIFIED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/inventories";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/inventories";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private InventoryMapper inventoryMapper;

    @Autowired
    private InventorySearchRepository inventorySearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restInventoryMockMvc;

    private Inventory inventory;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Inventory createEntity(EntityManager em) {
        Inventory inventory = new Inventory()
            .sku(DEFAULT_SKU)
            .quantity(DEFAULT_QUANTITY)
            .reservedQuantity(DEFAULT_RESERVED_QUANTITY)
            .availableQuantity(DEFAULT_AVAILABLE_QUANTITY)
            .reorderLevel(DEFAULT_REORDER_LEVEL)
            .maxStockLevel(DEFAULT_MAX_STOCK_LEVEL)
            .lastRestockedAt(DEFAULT_LAST_RESTOCKED_AT)
            .lastSoldAt(DEFAULT_LAST_SOLD_AT)
            .location(DEFAULT_LOCATION)
            .batchNumber(DEFAULT_BATCH_NUMBER)
            .expiryDate(DEFAULT_EXPIRY_DATE)
            .costPrice(DEFAULT_COST_PRICE)
            .createdDate(DEFAULT_CREATED_DATE)
            .modifiedDate(DEFAULT_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        inventory.setCreatedBy(user);
        return inventory;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Inventory createUpdatedEntity(EntityManager em) {
        Inventory inventory = new Inventory()
            .sku(UPDATED_SKU)
            .quantity(UPDATED_QUANTITY)
            .reservedQuantity(UPDATED_RESERVED_QUANTITY)
            .availableQuantity(UPDATED_AVAILABLE_QUANTITY)
            .reorderLevel(UPDATED_REORDER_LEVEL)
            .maxStockLevel(UPDATED_MAX_STOCK_LEVEL)
            .lastRestockedAt(UPDATED_LAST_RESTOCKED_AT)
            .lastSoldAt(UPDATED_LAST_SOLD_AT)
            .location(UPDATED_LOCATION)
            .batchNumber(UPDATED_BATCH_NUMBER)
            .expiryDate(UPDATED_EXPIRY_DATE)
            .costPrice(UPDATED_COST_PRICE)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        inventory.setCreatedBy(user);
        return inventory;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        inventorySearchRepository.deleteAll();
        assertThat(inventorySearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        inventory = createEntity(em);
    }

    @Test
    @Transactional
    void createInventory() throws Exception {
        int databaseSizeBeforeCreate = inventoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(inventorySearchRepository.findAll());
        // Create the Inventory
        InventoryDTO inventoryDTO = inventoryMapper.toDto(inventory);
        restInventoryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(inventoryDTO)))
            .andExpect(status().isCreated());

        // Validate the Inventory in the database
        List<Inventory> inventoryList = inventoryRepository.findAll();
        assertThat(inventoryList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(inventorySearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        Inventory testInventory = inventoryList.get(inventoryList.size() - 1);
        assertThat(testInventory.getSku()).isEqualTo(DEFAULT_SKU);
        assertThat(testInventory.getQuantity()).isEqualTo(DEFAULT_QUANTITY);
        assertThat(testInventory.getReservedQuantity()).isEqualTo(DEFAULT_RESERVED_QUANTITY);
        assertThat(testInventory.getAvailableQuantity()).isEqualTo(DEFAULT_AVAILABLE_QUANTITY);
        assertThat(testInventory.getReorderLevel()).isEqualTo(DEFAULT_REORDER_LEVEL);
        assertThat(testInventory.getMaxStockLevel()).isEqualTo(DEFAULT_MAX_STOCK_LEVEL);
        assertThat(testInventory.getLastRestockedAt()).isEqualTo(DEFAULT_LAST_RESTOCKED_AT);
        assertThat(testInventory.getLastSoldAt()).isEqualTo(DEFAULT_LAST_SOLD_AT);
        assertThat(testInventory.getLocation()).isEqualTo(DEFAULT_LOCATION);
        assertThat(testInventory.getBatchNumber()).isEqualTo(DEFAULT_BATCH_NUMBER);
        assertThat(testInventory.getExpiryDate()).isEqualTo(DEFAULT_EXPIRY_DATE);
        assertThat(testInventory.getCostPrice()).isEqualByComparingTo(DEFAULT_COST_PRICE);
        assertThat(testInventory.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testInventory.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void createInventoryWithExistingId() throws Exception {
        // Create the Inventory with an existing ID
        inventory.setId(1L);
        InventoryDTO inventoryDTO = inventoryMapper.toDto(inventory);

        int databaseSizeBeforeCreate = inventoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(inventorySearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restInventoryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(inventoryDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Inventory in the database
        List<Inventory> inventoryList = inventoryRepository.findAll();
        assertThat(inventoryList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(inventorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkSkuIsRequired() throws Exception {
        int databaseSizeBeforeTest = inventoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(inventorySearchRepository.findAll());
        // set the field null
        inventory.setSku(null);

        // Create the Inventory, which fails.
        InventoryDTO inventoryDTO = inventoryMapper.toDto(inventory);

        restInventoryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(inventoryDTO)))
            .andExpect(status().isBadRequest());

        List<Inventory> inventoryList = inventoryRepository.findAll();
        assertThat(inventoryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(inventorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkQuantityIsRequired() throws Exception {
        int databaseSizeBeforeTest = inventoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(inventorySearchRepository.findAll());
        // set the field null
        inventory.setQuantity(null);

        // Create the Inventory, which fails.
        InventoryDTO inventoryDTO = inventoryMapper.toDto(inventory);

        restInventoryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(inventoryDTO)))
            .andExpect(status().isBadRequest());

        List<Inventory> inventoryList = inventoryRepository.findAll();
        assertThat(inventoryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(inventorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = inventoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(inventorySearchRepository.findAll());
        // set the field null
        inventory.setCreatedDate(null);

        // Create the Inventory, which fails.
        InventoryDTO inventoryDTO = inventoryMapper.toDto(inventory);

        restInventoryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(inventoryDTO)))
            .andExpect(status().isBadRequest());

        List<Inventory> inventoryList = inventoryRepository.findAll();
        assertThat(inventoryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(inventorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllInventories() throws Exception {
        // Initialize the database
        inventoryRepository.saveAndFlush(inventory);

        // Get all the inventoryList
        restInventoryMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(inventory.getId().intValue())))
            .andExpect(jsonPath("$.[*].sku").value(hasItem(DEFAULT_SKU)))
            .andExpect(jsonPath("$.[*].quantity").value(hasItem(DEFAULT_QUANTITY)))
            .andExpect(jsonPath("$.[*].reservedQuantity").value(hasItem(DEFAULT_RESERVED_QUANTITY)))
            .andExpect(jsonPath("$.[*].availableQuantity").value(hasItem(DEFAULT_AVAILABLE_QUANTITY)))
            .andExpect(jsonPath("$.[*].reorderLevel").value(hasItem(DEFAULT_REORDER_LEVEL)))
            .andExpect(jsonPath("$.[*].maxStockLevel").value(hasItem(DEFAULT_MAX_STOCK_LEVEL)))
            .andExpect(jsonPath("$.[*].lastRestockedAt").value(hasItem(DEFAULT_LAST_RESTOCKED_AT.toString())))
            .andExpect(jsonPath("$.[*].lastSoldAt").value(hasItem(DEFAULT_LAST_SOLD_AT.toString())))
            .andExpect(jsonPath("$.[*].location").value(hasItem(DEFAULT_LOCATION)))
            .andExpect(jsonPath("$.[*].batchNumber").value(hasItem(DEFAULT_BATCH_NUMBER)))
            .andExpect(jsonPath("$.[*].expiryDate").value(hasItem(DEFAULT_EXPIRY_DATE.toString())))
            .andExpect(jsonPath("$.[*].costPrice").value(hasItem(sameNumber(DEFAULT_COST_PRICE))))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }

    @Test
    @Transactional
    void getInventory() throws Exception {
        // Initialize the database
        inventoryRepository.saveAndFlush(inventory);

        // Get the inventory
        restInventoryMockMvc
            .perform(get(ENTITY_API_URL_ID, inventory.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(inventory.getId().intValue()))
            .andExpect(jsonPath("$.sku").value(DEFAULT_SKU))
            .andExpect(jsonPath("$.quantity").value(DEFAULT_QUANTITY))
            .andExpect(jsonPath("$.reservedQuantity").value(DEFAULT_RESERVED_QUANTITY))
            .andExpect(jsonPath("$.availableQuantity").value(DEFAULT_AVAILABLE_QUANTITY))
            .andExpect(jsonPath("$.reorderLevel").value(DEFAULT_REORDER_LEVEL))
            .andExpect(jsonPath("$.maxStockLevel").value(DEFAULT_MAX_STOCK_LEVEL))
            .andExpect(jsonPath("$.lastRestockedAt").value(DEFAULT_LAST_RESTOCKED_AT.toString()))
            .andExpect(jsonPath("$.lastSoldAt").value(DEFAULT_LAST_SOLD_AT.toString()))
            .andExpect(jsonPath("$.location").value(DEFAULT_LOCATION))
            .andExpect(jsonPath("$.batchNumber").value(DEFAULT_BATCH_NUMBER))
            .andExpect(jsonPath("$.expiryDate").value(DEFAULT_EXPIRY_DATE.toString()))
            .andExpect(jsonPath("$.costPrice").value(sameNumber(DEFAULT_COST_PRICE)))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.modifiedDate").value(DEFAULT_MODIFIED_DATE.toString()));
    }

    @Test
    @Transactional
    void getNonExistingInventory() throws Exception {
        // Get the inventory
        restInventoryMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingInventory() throws Exception {
        // Initialize the database
        inventoryRepository.saveAndFlush(inventory);

        int databaseSizeBeforeUpdate = inventoryRepository.findAll().size();
        inventorySearchRepository.save(inventory);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(inventorySearchRepository.findAll());

        // Update the inventory
        Inventory updatedInventory = inventoryRepository.findById(inventory.getId()).get();
        // Disconnect from session so that the updates on updatedInventory are not directly saved in db
        em.detach(updatedInventory);
        updatedInventory
            .sku(UPDATED_SKU)
            .quantity(UPDATED_QUANTITY)
            .reservedQuantity(UPDATED_RESERVED_QUANTITY)
            .availableQuantity(UPDATED_AVAILABLE_QUANTITY)
            .reorderLevel(UPDATED_REORDER_LEVEL)
            .maxStockLevel(UPDATED_MAX_STOCK_LEVEL)
            .lastRestockedAt(UPDATED_LAST_RESTOCKED_AT)
            .lastSoldAt(UPDATED_LAST_SOLD_AT)
            .location(UPDATED_LOCATION)
            .batchNumber(UPDATED_BATCH_NUMBER)
            .expiryDate(UPDATED_EXPIRY_DATE)
            .costPrice(UPDATED_COST_PRICE)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        InventoryDTO inventoryDTO = inventoryMapper.toDto(updatedInventory);

        restInventoryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, inventoryDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(inventoryDTO))
            )
            .andExpect(status().isOk());

        // Validate the Inventory in the database
        List<Inventory> inventoryList = inventoryRepository.findAll();
        assertThat(inventoryList).hasSize(databaseSizeBeforeUpdate);
        Inventory testInventory = inventoryList.get(inventoryList.size() - 1);
        assertThat(testInventory.getSku()).isEqualTo(UPDATED_SKU);
        assertThat(testInventory.getQuantity()).isEqualTo(UPDATED_QUANTITY);
        assertThat(testInventory.getReservedQuantity()).isEqualTo(UPDATED_RESERVED_QUANTITY);
        assertThat(testInventory.getAvailableQuantity()).isEqualTo(UPDATED_AVAILABLE_QUANTITY);
        assertThat(testInventory.getReorderLevel()).isEqualTo(UPDATED_REORDER_LEVEL);
        assertThat(testInventory.getMaxStockLevel()).isEqualTo(UPDATED_MAX_STOCK_LEVEL);
        assertThat(testInventory.getLastRestockedAt()).isEqualTo(UPDATED_LAST_RESTOCKED_AT);
        assertThat(testInventory.getLastSoldAt()).isEqualTo(UPDATED_LAST_SOLD_AT);
        assertThat(testInventory.getLocation()).isEqualTo(UPDATED_LOCATION);
        assertThat(testInventory.getBatchNumber()).isEqualTo(UPDATED_BATCH_NUMBER);
        assertThat(testInventory.getExpiryDate()).isEqualTo(UPDATED_EXPIRY_DATE);
        assertThat(testInventory.getCostPrice()).isEqualByComparingTo(UPDATED_COST_PRICE);
        assertThat(testInventory.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testInventory.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(inventorySearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<Inventory> inventorySearchList = IterableUtils.toList(inventorySearchRepository.findAll());
                Inventory testInventorySearch = inventorySearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testInventorySearch.getSku()).isEqualTo(UPDATED_SKU);
                assertThat(testInventorySearch.getQuantity()).isEqualTo(UPDATED_QUANTITY);
                assertThat(testInventorySearch.getReservedQuantity()).isEqualTo(UPDATED_RESERVED_QUANTITY);
                assertThat(testInventorySearch.getAvailableQuantity()).isEqualTo(UPDATED_AVAILABLE_QUANTITY);
                assertThat(testInventorySearch.getReorderLevel()).isEqualTo(UPDATED_REORDER_LEVEL);
                assertThat(testInventorySearch.getMaxStockLevel()).isEqualTo(UPDATED_MAX_STOCK_LEVEL);
                assertThat(testInventorySearch.getLastRestockedAt()).isEqualTo(UPDATED_LAST_RESTOCKED_AT);
                assertThat(testInventorySearch.getLastSoldAt()).isEqualTo(UPDATED_LAST_SOLD_AT);
                assertThat(testInventorySearch.getLocation()).isEqualTo(UPDATED_LOCATION);
                assertThat(testInventorySearch.getBatchNumber()).isEqualTo(UPDATED_BATCH_NUMBER);
                assertThat(testInventorySearch.getExpiryDate()).isEqualTo(UPDATED_EXPIRY_DATE);
                assertThat(testInventorySearch.getCostPrice()).isEqualByComparingTo(UPDATED_COST_PRICE);
                assertThat(testInventorySearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testInventorySearch.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
            });
    }

    @Test
    @Transactional
    void putNonExistingInventory() throws Exception {
        int databaseSizeBeforeUpdate = inventoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(inventorySearchRepository.findAll());
        inventory.setId(count.incrementAndGet());

        // Create the Inventory
        InventoryDTO inventoryDTO = inventoryMapper.toDto(inventory);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restInventoryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, inventoryDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(inventoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Inventory in the database
        List<Inventory> inventoryList = inventoryRepository.findAll();
        assertThat(inventoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(inventorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchInventory() throws Exception {
        int databaseSizeBeforeUpdate = inventoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(inventorySearchRepository.findAll());
        inventory.setId(count.incrementAndGet());

        // Create the Inventory
        InventoryDTO inventoryDTO = inventoryMapper.toDto(inventory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restInventoryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(inventoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Inventory in the database
        List<Inventory> inventoryList = inventoryRepository.findAll();
        assertThat(inventoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(inventorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamInventory() throws Exception {
        int databaseSizeBeforeUpdate = inventoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(inventorySearchRepository.findAll());
        inventory.setId(count.incrementAndGet());

        // Create the Inventory
        InventoryDTO inventoryDTO = inventoryMapper.toDto(inventory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restInventoryMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(inventoryDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Inventory in the database
        List<Inventory> inventoryList = inventoryRepository.findAll();
        assertThat(inventoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(inventorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateInventoryWithPatch() throws Exception {
        // Initialize the database
        inventoryRepository.saveAndFlush(inventory);

        int databaseSizeBeforeUpdate = inventoryRepository.findAll().size();

        // Update the inventory using partial update
        Inventory partialUpdatedInventory = new Inventory();
        partialUpdatedInventory.setId(inventory.getId());

        partialUpdatedInventory
            .quantity(UPDATED_QUANTITY)
            .reservedQuantity(UPDATED_RESERVED_QUANTITY)
            .lastSoldAt(UPDATED_LAST_SOLD_AT)
            .location(UPDATED_LOCATION)
            .batchNumber(UPDATED_BATCH_NUMBER)
            .expiryDate(UPDATED_EXPIRY_DATE)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restInventoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedInventory.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedInventory))
            )
            .andExpect(status().isOk());

        // Validate the Inventory in the database
        List<Inventory> inventoryList = inventoryRepository.findAll();
        assertThat(inventoryList).hasSize(databaseSizeBeforeUpdate);
        Inventory testInventory = inventoryList.get(inventoryList.size() - 1);
        assertThat(testInventory.getSku()).isEqualTo(DEFAULT_SKU);
        assertThat(testInventory.getQuantity()).isEqualTo(UPDATED_QUANTITY);
        assertThat(testInventory.getReservedQuantity()).isEqualTo(UPDATED_RESERVED_QUANTITY);
        assertThat(testInventory.getAvailableQuantity()).isEqualTo(DEFAULT_AVAILABLE_QUANTITY);
        assertThat(testInventory.getReorderLevel()).isEqualTo(DEFAULT_REORDER_LEVEL);
        assertThat(testInventory.getMaxStockLevel()).isEqualTo(DEFAULT_MAX_STOCK_LEVEL);
        assertThat(testInventory.getLastRestockedAt()).isEqualTo(DEFAULT_LAST_RESTOCKED_AT);
        assertThat(testInventory.getLastSoldAt()).isEqualTo(UPDATED_LAST_SOLD_AT);
        assertThat(testInventory.getLocation()).isEqualTo(UPDATED_LOCATION);
        assertThat(testInventory.getBatchNumber()).isEqualTo(UPDATED_BATCH_NUMBER);
        assertThat(testInventory.getExpiryDate()).isEqualTo(UPDATED_EXPIRY_DATE);
        assertThat(testInventory.getCostPrice()).isEqualByComparingTo(DEFAULT_COST_PRICE);
        assertThat(testInventory.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testInventory.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void fullUpdateInventoryWithPatch() throws Exception {
        // Initialize the database
        inventoryRepository.saveAndFlush(inventory);

        int databaseSizeBeforeUpdate = inventoryRepository.findAll().size();

        // Update the inventory using partial update
        Inventory partialUpdatedInventory = new Inventory();
        partialUpdatedInventory.setId(inventory.getId());

        partialUpdatedInventory
            .sku(UPDATED_SKU)
            .quantity(UPDATED_QUANTITY)
            .reservedQuantity(UPDATED_RESERVED_QUANTITY)
            .availableQuantity(UPDATED_AVAILABLE_QUANTITY)
            .reorderLevel(UPDATED_REORDER_LEVEL)
            .maxStockLevel(UPDATED_MAX_STOCK_LEVEL)
            .lastRestockedAt(UPDATED_LAST_RESTOCKED_AT)
            .lastSoldAt(UPDATED_LAST_SOLD_AT)
            .location(UPDATED_LOCATION)
            .batchNumber(UPDATED_BATCH_NUMBER)
            .expiryDate(UPDATED_EXPIRY_DATE)
            .costPrice(UPDATED_COST_PRICE)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restInventoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedInventory.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedInventory))
            )
            .andExpect(status().isOk());

        // Validate the Inventory in the database
        List<Inventory> inventoryList = inventoryRepository.findAll();
        assertThat(inventoryList).hasSize(databaseSizeBeforeUpdate);
        Inventory testInventory = inventoryList.get(inventoryList.size() - 1);
        assertThat(testInventory.getSku()).isEqualTo(UPDATED_SKU);
        assertThat(testInventory.getQuantity()).isEqualTo(UPDATED_QUANTITY);
        assertThat(testInventory.getReservedQuantity()).isEqualTo(UPDATED_RESERVED_QUANTITY);
        assertThat(testInventory.getAvailableQuantity()).isEqualTo(UPDATED_AVAILABLE_QUANTITY);
        assertThat(testInventory.getReorderLevel()).isEqualTo(UPDATED_REORDER_LEVEL);
        assertThat(testInventory.getMaxStockLevel()).isEqualTo(UPDATED_MAX_STOCK_LEVEL);
        assertThat(testInventory.getLastRestockedAt()).isEqualTo(UPDATED_LAST_RESTOCKED_AT);
        assertThat(testInventory.getLastSoldAt()).isEqualTo(UPDATED_LAST_SOLD_AT);
        assertThat(testInventory.getLocation()).isEqualTo(UPDATED_LOCATION);
        assertThat(testInventory.getBatchNumber()).isEqualTo(UPDATED_BATCH_NUMBER);
        assertThat(testInventory.getExpiryDate()).isEqualTo(UPDATED_EXPIRY_DATE);
        assertThat(testInventory.getCostPrice()).isEqualByComparingTo(UPDATED_COST_PRICE);
        assertThat(testInventory.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testInventory.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void patchNonExistingInventory() throws Exception {
        int databaseSizeBeforeUpdate = inventoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(inventorySearchRepository.findAll());
        inventory.setId(count.incrementAndGet());

        // Create the Inventory
        InventoryDTO inventoryDTO = inventoryMapper.toDto(inventory);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restInventoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, inventoryDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(inventoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Inventory in the database
        List<Inventory> inventoryList = inventoryRepository.findAll();
        assertThat(inventoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(inventorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchInventory() throws Exception {
        int databaseSizeBeforeUpdate = inventoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(inventorySearchRepository.findAll());
        inventory.setId(count.incrementAndGet());

        // Create the Inventory
        InventoryDTO inventoryDTO = inventoryMapper.toDto(inventory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restInventoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(inventoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Inventory in the database
        List<Inventory> inventoryList = inventoryRepository.findAll();
        assertThat(inventoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(inventorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamInventory() throws Exception {
        int databaseSizeBeforeUpdate = inventoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(inventorySearchRepository.findAll());
        inventory.setId(count.incrementAndGet());

        // Create the Inventory
        InventoryDTO inventoryDTO = inventoryMapper.toDto(inventory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restInventoryMockMvc
            .perform(
                patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(TestUtil.convertObjectToJsonBytes(inventoryDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the Inventory in the database
        List<Inventory> inventoryList = inventoryRepository.findAll();
        assertThat(inventoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(inventorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteInventory() throws Exception {
        // Initialize the database
        inventoryRepository.saveAndFlush(inventory);
        inventoryRepository.save(inventory);
        inventorySearchRepository.save(inventory);

        int databaseSizeBeforeDelete = inventoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(inventorySearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the inventory
        restInventoryMockMvc
            .perform(delete(ENTITY_API_URL_ID, inventory.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<Inventory> inventoryList = inventoryRepository.findAll();
        assertThat(inventoryList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(inventorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchInventory() throws Exception {
        // Initialize the database
        inventory = inventoryRepository.saveAndFlush(inventory);
        inventorySearchRepository.save(inventory);

        // Search the inventory
        restInventoryMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + inventory.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(inventory.getId().intValue())))
            .andExpect(jsonPath("$.[*].sku").value(hasItem(DEFAULT_SKU)))
            .andExpect(jsonPath("$.[*].quantity").value(hasItem(DEFAULT_QUANTITY)))
            .andExpect(jsonPath("$.[*].reservedQuantity").value(hasItem(DEFAULT_RESERVED_QUANTITY)))
            .andExpect(jsonPath("$.[*].availableQuantity").value(hasItem(DEFAULT_AVAILABLE_QUANTITY)))
            .andExpect(jsonPath("$.[*].reorderLevel").value(hasItem(DEFAULT_REORDER_LEVEL)))
            .andExpect(jsonPath("$.[*].maxStockLevel").value(hasItem(DEFAULT_MAX_STOCK_LEVEL)))
            .andExpect(jsonPath("$.[*].lastRestockedAt").value(hasItem(DEFAULT_LAST_RESTOCKED_AT.toString())))
            .andExpect(jsonPath("$.[*].lastSoldAt").value(hasItem(DEFAULT_LAST_SOLD_AT.toString())))
            .andExpect(jsonPath("$.[*].location").value(hasItem(DEFAULT_LOCATION)))
            .andExpect(jsonPath("$.[*].batchNumber").value(hasItem(DEFAULT_BATCH_NUMBER)))
            .andExpect(jsonPath("$.[*].expiryDate").value(hasItem(DEFAULT_EXPIRY_DATE.toString())))
            .andExpect(jsonPath("$.[*].costPrice").value(hasItem(sameNumber(DEFAULT_COST_PRICE))))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }
}
