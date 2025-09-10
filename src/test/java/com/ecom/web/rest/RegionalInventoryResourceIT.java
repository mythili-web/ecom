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
import com.ecom.domain.Product;
import com.ecom.domain.ProductVariant;
import com.ecom.domain.RegionalInventory;
import com.ecom.domain.State;
import com.ecom.repository.RegionalInventoryRepository;
import com.ecom.repository.search.RegionalInventorySearchRepository;
import com.ecom.service.criteria.RegionalInventoryCriteria;
import com.ecom.service.dto.RegionalInventoryDTO;
import com.ecom.service.mapper.RegionalInventoryMapper;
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
 * Integration tests for the {@link RegionalInventoryResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class RegionalInventoryResourceIT {

    private static final String DEFAULT_SKU = "AAAAAAAAAA";
    private static final String UPDATED_SKU = "BBBBBBBBBB";

    private static final Integer DEFAULT_QUANTITY = 0;
    private static final Integer UPDATED_QUANTITY = 1;
    private static final Integer SMALLER_QUANTITY = 0 - 1;

    private static final Integer DEFAULT_RESERVED_QUANTITY = 0;
    private static final Integer UPDATED_RESERVED_QUANTITY = 1;
    private static final Integer SMALLER_RESERVED_QUANTITY = 0 - 1;

    private static final Integer DEFAULT_AVAILABLE_QUANTITY = 0;
    private static final Integer UPDATED_AVAILABLE_QUANTITY = 1;
    private static final Integer SMALLER_AVAILABLE_QUANTITY = 0 - 1;

    private static final Integer DEFAULT_IN_TRANSIT_QUANTITY = 0;
    private static final Integer UPDATED_IN_TRANSIT_QUANTITY = 1;
    private static final Integer SMALLER_IN_TRANSIT_QUANTITY = 0 - 1;

    private static final Integer DEFAULT_REORDER_LEVEL = 0;
    private static final Integer UPDATED_REORDER_LEVEL = 1;
    private static final Integer SMALLER_REORDER_LEVEL = 0 - 1;

    private static final Integer DEFAULT_MAX_STOCK_LEVEL = 1;
    private static final Integer UPDATED_MAX_STOCK_LEVEL = 2;
    private static final Integer SMALLER_MAX_STOCK_LEVEL = 1 - 1;

    private static final Integer DEFAULT_SAFETY_STOCK = 0;
    private static final Integer UPDATED_SAFETY_STOCK = 1;
    private static final Integer SMALLER_SAFETY_STOCK = 0 - 1;

    private static final Integer DEFAULT_LEAD_TIME = 1;
    private static final Integer UPDATED_LEAD_TIME = 2;
    private static final Integer SMALLER_LEAD_TIME = 1 - 1;

    private static final Instant DEFAULT_LAST_RESTOCKED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_LAST_RESTOCKED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_LAST_SOLD_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_LAST_SOLD_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_WAREHOUSE_CODE = "AAAAAAAAAA";
    private static final String UPDATED_WAREHOUSE_CODE = "BBBBBBBBBB";

    private static final String DEFAULT_BIN_LOCATION = "AAAAAAAAAA";
    private static final String UPDATED_BIN_LOCATION = "BBBBBBBBBB";

    private static final String DEFAULT_BATCH_NUMBER = "AAAAAAAAAA";
    private static final String UPDATED_BATCH_NUMBER = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_EXPIRY_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_EXPIRY_DATE = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_EXPIRY_DATE = LocalDate.ofEpochDay(-1L);

    private static final BigDecimal DEFAULT_COST_PRICE = new BigDecimal(0);
    private static final BigDecimal UPDATED_COST_PRICE = new BigDecimal(1);
    private static final BigDecimal SMALLER_COST_PRICE = new BigDecimal(0 - 1);

    private static final Integer DEFAULT_SUPPLIER_LEAD_TIME = 1;
    private static final Integer UPDATED_SUPPLIER_LEAD_TIME = 2;
    private static final Integer SMALLER_SUPPLIER_LEAD_TIME = 1 - 1;

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final String ENTITY_API_URL = "/api/regional-inventories";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/regional-inventories";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private RegionalInventoryRepository regionalInventoryRepository;

    @Autowired
    private RegionalInventoryMapper regionalInventoryMapper;

    @Autowired
    private RegionalInventorySearchRepository regionalInventorySearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restRegionalInventoryMockMvc;

    private RegionalInventory regionalInventory;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static RegionalInventory createEntity(EntityManager em) {
        RegionalInventory regionalInventory = new RegionalInventory()
            .sku(DEFAULT_SKU)
            .quantity(DEFAULT_QUANTITY)
            .reservedQuantity(DEFAULT_RESERVED_QUANTITY)
            .availableQuantity(DEFAULT_AVAILABLE_QUANTITY)
            .inTransitQuantity(DEFAULT_IN_TRANSIT_QUANTITY)
            .reorderLevel(DEFAULT_REORDER_LEVEL)
            .maxStockLevel(DEFAULT_MAX_STOCK_LEVEL)
            .safetyStock(DEFAULT_SAFETY_STOCK)
            .leadTime(DEFAULT_LEAD_TIME)
            .lastRestockedAt(DEFAULT_LAST_RESTOCKED_AT)
            .lastSoldAt(DEFAULT_LAST_SOLD_AT)
            .warehouseCode(DEFAULT_WAREHOUSE_CODE)
            .binLocation(DEFAULT_BIN_LOCATION)
            .batchNumber(DEFAULT_BATCH_NUMBER)
            .expiryDate(DEFAULT_EXPIRY_DATE)
            .costPrice(DEFAULT_COST_PRICE)
            .supplierLeadTime(DEFAULT_SUPPLIER_LEAD_TIME)
            .isActive(DEFAULT_IS_ACTIVE);
        return regionalInventory;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static RegionalInventory createUpdatedEntity(EntityManager em) {
        RegionalInventory regionalInventory = new RegionalInventory()
            .sku(UPDATED_SKU)
            .quantity(UPDATED_QUANTITY)
            .reservedQuantity(UPDATED_RESERVED_QUANTITY)
            .availableQuantity(UPDATED_AVAILABLE_QUANTITY)
            .inTransitQuantity(UPDATED_IN_TRANSIT_QUANTITY)
            .reorderLevel(UPDATED_REORDER_LEVEL)
            .maxStockLevel(UPDATED_MAX_STOCK_LEVEL)
            .safetyStock(UPDATED_SAFETY_STOCK)
            .leadTime(UPDATED_LEAD_TIME)
            .lastRestockedAt(UPDATED_LAST_RESTOCKED_AT)
            .lastSoldAt(UPDATED_LAST_SOLD_AT)
            .warehouseCode(UPDATED_WAREHOUSE_CODE)
            .binLocation(UPDATED_BIN_LOCATION)
            .batchNumber(UPDATED_BATCH_NUMBER)
            .expiryDate(UPDATED_EXPIRY_DATE)
            .costPrice(UPDATED_COST_PRICE)
            .supplierLeadTime(UPDATED_SUPPLIER_LEAD_TIME)
            .isActive(UPDATED_IS_ACTIVE);
        return regionalInventory;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        regionalInventorySearchRepository.deleteAll();
        assertThat(regionalInventorySearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        regionalInventory = createEntity(em);
    }

    @Test
    @Transactional
    void createRegionalInventory() throws Exception {
        int databaseSizeBeforeCreate = regionalInventoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(regionalInventorySearchRepository.findAll());
        // Create the RegionalInventory
        RegionalInventoryDTO regionalInventoryDTO = regionalInventoryMapper.toDto(regionalInventory);
        restRegionalInventoryMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(regionalInventoryDTO))
            )
            .andExpect(status().isCreated());

        // Validate the RegionalInventory in the database
        List<RegionalInventory> regionalInventoryList = regionalInventoryRepository.findAll();
        assertThat(regionalInventoryList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(regionalInventorySearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        RegionalInventory testRegionalInventory = regionalInventoryList.get(regionalInventoryList.size() - 1);
        assertThat(testRegionalInventory.getSku()).isEqualTo(DEFAULT_SKU);
        assertThat(testRegionalInventory.getQuantity()).isEqualTo(DEFAULT_QUANTITY);
        assertThat(testRegionalInventory.getReservedQuantity()).isEqualTo(DEFAULT_RESERVED_QUANTITY);
        assertThat(testRegionalInventory.getAvailableQuantity()).isEqualTo(DEFAULT_AVAILABLE_QUANTITY);
        assertThat(testRegionalInventory.getInTransitQuantity()).isEqualTo(DEFAULT_IN_TRANSIT_QUANTITY);
        assertThat(testRegionalInventory.getReorderLevel()).isEqualTo(DEFAULT_REORDER_LEVEL);
        assertThat(testRegionalInventory.getMaxStockLevel()).isEqualTo(DEFAULT_MAX_STOCK_LEVEL);
        assertThat(testRegionalInventory.getSafetyStock()).isEqualTo(DEFAULT_SAFETY_STOCK);
        assertThat(testRegionalInventory.getLeadTime()).isEqualTo(DEFAULT_LEAD_TIME);
        assertThat(testRegionalInventory.getLastRestockedAt()).isEqualTo(DEFAULT_LAST_RESTOCKED_AT);
        assertThat(testRegionalInventory.getLastSoldAt()).isEqualTo(DEFAULT_LAST_SOLD_AT);
        assertThat(testRegionalInventory.getWarehouseCode()).isEqualTo(DEFAULT_WAREHOUSE_CODE);
        assertThat(testRegionalInventory.getBinLocation()).isEqualTo(DEFAULT_BIN_LOCATION);
        assertThat(testRegionalInventory.getBatchNumber()).isEqualTo(DEFAULT_BATCH_NUMBER);
        assertThat(testRegionalInventory.getExpiryDate()).isEqualTo(DEFAULT_EXPIRY_DATE);
        assertThat(testRegionalInventory.getCostPrice()).isEqualByComparingTo(DEFAULT_COST_PRICE);
        assertThat(testRegionalInventory.getSupplierLeadTime()).isEqualTo(DEFAULT_SUPPLIER_LEAD_TIME);
        assertThat(testRegionalInventory.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
    }

    @Test
    @Transactional
    void createRegionalInventoryWithExistingId() throws Exception {
        // Create the RegionalInventory with an existing ID
        regionalInventory.setId(1L);
        RegionalInventoryDTO regionalInventoryDTO = regionalInventoryMapper.toDto(regionalInventory);

        int databaseSizeBeforeCreate = regionalInventoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(regionalInventorySearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restRegionalInventoryMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(regionalInventoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the RegionalInventory in the database
        List<RegionalInventory> regionalInventoryList = regionalInventoryRepository.findAll();
        assertThat(regionalInventoryList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(regionalInventorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkSkuIsRequired() throws Exception {
        int databaseSizeBeforeTest = regionalInventoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(regionalInventorySearchRepository.findAll());
        // set the field null
        regionalInventory.setSku(null);

        // Create the RegionalInventory, which fails.
        RegionalInventoryDTO regionalInventoryDTO = regionalInventoryMapper.toDto(regionalInventory);

        restRegionalInventoryMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(regionalInventoryDTO))
            )
            .andExpect(status().isBadRequest());

        List<RegionalInventory> regionalInventoryList = regionalInventoryRepository.findAll();
        assertThat(regionalInventoryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(regionalInventorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkQuantityIsRequired() throws Exception {
        int databaseSizeBeforeTest = regionalInventoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(regionalInventorySearchRepository.findAll());
        // set the field null
        regionalInventory.setQuantity(null);

        // Create the RegionalInventory, which fails.
        RegionalInventoryDTO regionalInventoryDTO = regionalInventoryMapper.toDto(regionalInventory);

        restRegionalInventoryMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(regionalInventoryDTO))
            )
            .andExpect(status().isBadRequest());

        List<RegionalInventory> regionalInventoryList = regionalInventoryRepository.findAll();
        assertThat(regionalInventoryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(regionalInventorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = regionalInventoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(regionalInventorySearchRepository.findAll());
        // set the field null
        regionalInventory.setIsActive(null);

        // Create the RegionalInventory, which fails.
        RegionalInventoryDTO regionalInventoryDTO = regionalInventoryMapper.toDto(regionalInventory);

        restRegionalInventoryMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(regionalInventoryDTO))
            )
            .andExpect(status().isBadRequest());

        List<RegionalInventory> regionalInventoryList = regionalInventoryRepository.findAll();
        assertThat(regionalInventoryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(regionalInventorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllRegionalInventories() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList
        restRegionalInventoryMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(regionalInventory.getId().intValue())))
            .andExpect(jsonPath("$.[*].sku").value(hasItem(DEFAULT_SKU)))
            .andExpect(jsonPath("$.[*].quantity").value(hasItem(DEFAULT_QUANTITY)))
            .andExpect(jsonPath("$.[*].reservedQuantity").value(hasItem(DEFAULT_RESERVED_QUANTITY)))
            .andExpect(jsonPath("$.[*].availableQuantity").value(hasItem(DEFAULT_AVAILABLE_QUANTITY)))
            .andExpect(jsonPath("$.[*].inTransitQuantity").value(hasItem(DEFAULT_IN_TRANSIT_QUANTITY)))
            .andExpect(jsonPath("$.[*].reorderLevel").value(hasItem(DEFAULT_REORDER_LEVEL)))
            .andExpect(jsonPath("$.[*].maxStockLevel").value(hasItem(DEFAULT_MAX_STOCK_LEVEL)))
            .andExpect(jsonPath("$.[*].safetyStock").value(hasItem(DEFAULT_SAFETY_STOCK)))
            .andExpect(jsonPath("$.[*].leadTime").value(hasItem(DEFAULT_LEAD_TIME)))
            .andExpect(jsonPath("$.[*].lastRestockedAt").value(hasItem(DEFAULT_LAST_RESTOCKED_AT.toString())))
            .andExpect(jsonPath("$.[*].lastSoldAt").value(hasItem(DEFAULT_LAST_SOLD_AT.toString())))
            .andExpect(jsonPath("$.[*].warehouseCode").value(hasItem(DEFAULT_WAREHOUSE_CODE)))
            .andExpect(jsonPath("$.[*].binLocation").value(hasItem(DEFAULT_BIN_LOCATION)))
            .andExpect(jsonPath("$.[*].batchNumber").value(hasItem(DEFAULT_BATCH_NUMBER)))
            .andExpect(jsonPath("$.[*].expiryDate").value(hasItem(DEFAULT_EXPIRY_DATE.toString())))
            .andExpect(jsonPath("$.[*].costPrice").value(hasItem(sameNumber(DEFAULT_COST_PRICE))))
            .andExpect(jsonPath("$.[*].supplierLeadTime").value(hasItem(DEFAULT_SUPPLIER_LEAD_TIME)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())));
    }

    @Test
    @Transactional
    void getRegionalInventory() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get the regionalInventory
        restRegionalInventoryMockMvc
            .perform(get(ENTITY_API_URL_ID, regionalInventory.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(regionalInventory.getId().intValue()))
            .andExpect(jsonPath("$.sku").value(DEFAULT_SKU))
            .andExpect(jsonPath("$.quantity").value(DEFAULT_QUANTITY))
            .andExpect(jsonPath("$.reservedQuantity").value(DEFAULT_RESERVED_QUANTITY))
            .andExpect(jsonPath("$.availableQuantity").value(DEFAULT_AVAILABLE_QUANTITY))
            .andExpect(jsonPath("$.inTransitQuantity").value(DEFAULT_IN_TRANSIT_QUANTITY))
            .andExpect(jsonPath("$.reorderLevel").value(DEFAULT_REORDER_LEVEL))
            .andExpect(jsonPath("$.maxStockLevel").value(DEFAULT_MAX_STOCK_LEVEL))
            .andExpect(jsonPath("$.safetyStock").value(DEFAULT_SAFETY_STOCK))
            .andExpect(jsonPath("$.leadTime").value(DEFAULT_LEAD_TIME))
            .andExpect(jsonPath("$.lastRestockedAt").value(DEFAULT_LAST_RESTOCKED_AT.toString()))
            .andExpect(jsonPath("$.lastSoldAt").value(DEFAULT_LAST_SOLD_AT.toString()))
            .andExpect(jsonPath("$.warehouseCode").value(DEFAULT_WAREHOUSE_CODE))
            .andExpect(jsonPath("$.binLocation").value(DEFAULT_BIN_LOCATION))
            .andExpect(jsonPath("$.batchNumber").value(DEFAULT_BATCH_NUMBER))
            .andExpect(jsonPath("$.expiryDate").value(DEFAULT_EXPIRY_DATE.toString()))
            .andExpect(jsonPath("$.costPrice").value(sameNumber(DEFAULT_COST_PRICE)))
            .andExpect(jsonPath("$.supplierLeadTime").value(DEFAULT_SUPPLIER_LEAD_TIME))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()));
    }

    @Test
    @Transactional
    void getRegionalInventoriesByIdFiltering() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        Long id = regionalInventory.getId();

        defaultRegionalInventoryShouldBeFound("id.equals=" + id);
        defaultRegionalInventoryShouldNotBeFound("id.notEquals=" + id);

        defaultRegionalInventoryShouldBeFound("id.greaterThanOrEqual=" + id);
        defaultRegionalInventoryShouldNotBeFound("id.greaterThan=" + id);

        defaultRegionalInventoryShouldBeFound("id.lessThanOrEqual=" + id);
        defaultRegionalInventoryShouldNotBeFound("id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesBySkuIsEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where sku equals to DEFAULT_SKU
        defaultRegionalInventoryShouldBeFound("sku.equals=" + DEFAULT_SKU);

        // Get all the regionalInventoryList where sku equals to UPDATED_SKU
        defaultRegionalInventoryShouldNotBeFound("sku.equals=" + UPDATED_SKU);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesBySkuIsInShouldWork() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where sku in DEFAULT_SKU or UPDATED_SKU
        defaultRegionalInventoryShouldBeFound("sku.in=" + DEFAULT_SKU + "," + UPDATED_SKU);

        // Get all the regionalInventoryList where sku equals to UPDATED_SKU
        defaultRegionalInventoryShouldNotBeFound("sku.in=" + UPDATED_SKU);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesBySkuIsNullOrNotNull() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where sku is not null
        defaultRegionalInventoryShouldBeFound("sku.specified=true");

        // Get all the regionalInventoryList where sku is null
        defaultRegionalInventoryShouldNotBeFound("sku.specified=false");
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesBySkuContainsSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where sku contains DEFAULT_SKU
        defaultRegionalInventoryShouldBeFound("sku.contains=" + DEFAULT_SKU);

        // Get all the regionalInventoryList where sku contains UPDATED_SKU
        defaultRegionalInventoryShouldNotBeFound("sku.contains=" + UPDATED_SKU);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesBySkuNotContainsSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where sku does not contain DEFAULT_SKU
        defaultRegionalInventoryShouldNotBeFound("sku.doesNotContain=" + DEFAULT_SKU);

        // Get all the regionalInventoryList where sku does not contain UPDATED_SKU
        defaultRegionalInventoryShouldBeFound("sku.doesNotContain=" + UPDATED_SKU);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByQuantityIsEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where quantity equals to DEFAULT_QUANTITY
        defaultRegionalInventoryShouldBeFound("quantity.equals=" + DEFAULT_QUANTITY);

        // Get all the regionalInventoryList where quantity equals to UPDATED_QUANTITY
        defaultRegionalInventoryShouldNotBeFound("quantity.equals=" + UPDATED_QUANTITY);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByQuantityIsInShouldWork() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where quantity in DEFAULT_QUANTITY or UPDATED_QUANTITY
        defaultRegionalInventoryShouldBeFound("quantity.in=" + DEFAULT_QUANTITY + "," + UPDATED_QUANTITY);

        // Get all the regionalInventoryList where quantity equals to UPDATED_QUANTITY
        defaultRegionalInventoryShouldNotBeFound("quantity.in=" + UPDATED_QUANTITY);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByQuantityIsNullOrNotNull() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where quantity is not null
        defaultRegionalInventoryShouldBeFound("quantity.specified=true");

        // Get all the regionalInventoryList where quantity is null
        defaultRegionalInventoryShouldNotBeFound("quantity.specified=false");
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByQuantityIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where quantity is greater than or equal to DEFAULT_QUANTITY
        defaultRegionalInventoryShouldBeFound("quantity.greaterThanOrEqual=" + DEFAULT_QUANTITY);

        // Get all the regionalInventoryList where quantity is greater than or equal to UPDATED_QUANTITY
        defaultRegionalInventoryShouldNotBeFound("quantity.greaterThanOrEqual=" + UPDATED_QUANTITY);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByQuantityIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where quantity is less than or equal to DEFAULT_QUANTITY
        defaultRegionalInventoryShouldBeFound("quantity.lessThanOrEqual=" + DEFAULT_QUANTITY);

        // Get all the regionalInventoryList where quantity is less than or equal to SMALLER_QUANTITY
        defaultRegionalInventoryShouldNotBeFound("quantity.lessThanOrEqual=" + SMALLER_QUANTITY);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByQuantityIsLessThanSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where quantity is less than DEFAULT_QUANTITY
        defaultRegionalInventoryShouldNotBeFound("quantity.lessThan=" + DEFAULT_QUANTITY);

        // Get all the regionalInventoryList where quantity is less than UPDATED_QUANTITY
        defaultRegionalInventoryShouldBeFound("quantity.lessThan=" + UPDATED_QUANTITY);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByQuantityIsGreaterThanSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where quantity is greater than DEFAULT_QUANTITY
        defaultRegionalInventoryShouldNotBeFound("quantity.greaterThan=" + DEFAULT_QUANTITY);

        // Get all the regionalInventoryList where quantity is greater than SMALLER_QUANTITY
        defaultRegionalInventoryShouldBeFound("quantity.greaterThan=" + SMALLER_QUANTITY);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByReservedQuantityIsEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where reservedQuantity equals to DEFAULT_RESERVED_QUANTITY
        defaultRegionalInventoryShouldBeFound("reservedQuantity.equals=" + DEFAULT_RESERVED_QUANTITY);

        // Get all the regionalInventoryList where reservedQuantity equals to UPDATED_RESERVED_QUANTITY
        defaultRegionalInventoryShouldNotBeFound("reservedQuantity.equals=" + UPDATED_RESERVED_QUANTITY);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByReservedQuantityIsInShouldWork() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where reservedQuantity in DEFAULT_RESERVED_QUANTITY or UPDATED_RESERVED_QUANTITY
        defaultRegionalInventoryShouldBeFound("reservedQuantity.in=" + DEFAULT_RESERVED_QUANTITY + "," + UPDATED_RESERVED_QUANTITY);

        // Get all the regionalInventoryList where reservedQuantity equals to UPDATED_RESERVED_QUANTITY
        defaultRegionalInventoryShouldNotBeFound("reservedQuantity.in=" + UPDATED_RESERVED_QUANTITY);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByReservedQuantityIsNullOrNotNull() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where reservedQuantity is not null
        defaultRegionalInventoryShouldBeFound("reservedQuantity.specified=true");

        // Get all the regionalInventoryList where reservedQuantity is null
        defaultRegionalInventoryShouldNotBeFound("reservedQuantity.specified=false");
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByReservedQuantityIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where reservedQuantity is greater than or equal to DEFAULT_RESERVED_QUANTITY
        defaultRegionalInventoryShouldBeFound("reservedQuantity.greaterThanOrEqual=" + DEFAULT_RESERVED_QUANTITY);

        // Get all the regionalInventoryList where reservedQuantity is greater than or equal to UPDATED_RESERVED_QUANTITY
        defaultRegionalInventoryShouldNotBeFound("reservedQuantity.greaterThanOrEqual=" + UPDATED_RESERVED_QUANTITY);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByReservedQuantityIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where reservedQuantity is less than or equal to DEFAULT_RESERVED_QUANTITY
        defaultRegionalInventoryShouldBeFound("reservedQuantity.lessThanOrEqual=" + DEFAULT_RESERVED_QUANTITY);

        // Get all the regionalInventoryList where reservedQuantity is less than or equal to SMALLER_RESERVED_QUANTITY
        defaultRegionalInventoryShouldNotBeFound("reservedQuantity.lessThanOrEqual=" + SMALLER_RESERVED_QUANTITY);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByReservedQuantityIsLessThanSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where reservedQuantity is less than DEFAULT_RESERVED_QUANTITY
        defaultRegionalInventoryShouldNotBeFound("reservedQuantity.lessThan=" + DEFAULT_RESERVED_QUANTITY);

        // Get all the regionalInventoryList where reservedQuantity is less than UPDATED_RESERVED_QUANTITY
        defaultRegionalInventoryShouldBeFound("reservedQuantity.lessThan=" + UPDATED_RESERVED_QUANTITY);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByReservedQuantityIsGreaterThanSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where reservedQuantity is greater than DEFAULT_RESERVED_QUANTITY
        defaultRegionalInventoryShouldNotBeFound("reservedQuantity.greaterThan=" + DEFAULT_RESERVED_QUANTITY);

        // Get all the regionalInventoryList where reservedQuantity is greater than SMALLER_RESERVED_QUANTITY
        defaultRegionalInventoryShouldBeFound("reservedQuantity.greaterThan=" + SMALLER_RESERVED_QUANTITY);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByAvailableQuantityIsEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where availableQuantity equals to DEFAULT_AVAILABLE_QUANTITY
        defaultRegionalInventoryShouldBeFound("availableQuantity.equals=" + DEFAULT_AVAILABLE_QUANTITY);

        // Get all the regionalInventoryList where availableQuantity equals to UPDATED_AVAILABLE_QUANTITY
        defaultRegionalInventoryShouldNotBeFound("availableQuantity.equals=" + UPDATED_AVAILABLE_QUANTITY);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByAvailableQuantityIsInShouldWork() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where availableQuantity in DEFAULT_AVAILABLE_QUANTITY or UPDATED_AVAILABLE_QUANTITY
        defaultRegionalInventoryShouldBeFound("availableQuantity.in=" + DEFAULT_AVAILABLE_QUANTITY + "," + UPDATED_AVAILABLE_QUANTITY);

        // Get all the regionalInventoryList where availableQuantity equals to UPDATED_AVAILABLE_QUANTITY
        defaultRegionalInventoryShouldNotBeFound("availableQuantity.in=" + UPDATED_AVAILABLE_QUANTITY);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByAvailableQuantityIsNullOrNotNull() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where availableQuantity is not null
        defaultRegionalInventoryShouldBeFound("availableQuantity.specified=true");

        // Get all the regionalInventoryList where availableQuantity is null
        defaultRegionalInventoryShouldNotBeFound("availableQuantity.specified=false");
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByAvailableQuantityIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where availableQuantity is greater than or equal to DEFAULT_AVAILABLE_QUANTITY
        defaultRegionalInventoryShouldBeFound("availableQuantity.greaterThanOrEqual=" + DEFAULT_AVAILABLE_QUANTITY);

        // Get all the regionalInventoryList where availableQuantity is greater than or equal to UPDATED_AVAILABLE_QUANTITY
        defaultRegionalInventoryShouldNotBeFound("availableQuantity.greaterThanOrEqual=" + UPDATED_AVAILABLE_QUANTITY);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByAvailableQuantityIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where availableQuantity is less than or equal to DEFAULT_AVAILABLE_QUANTITY
        defaultRegionalInventoryShouldBeFound("availableQuantity.lessThanOrEqual=" + DEFAULT_AVAILABLE_QUANTITY);

        // Get all the regionalInventoryList where availableQuantity is less than or equal to SMALLER_AVAILABLE_QUANTITY
        defaultRegionalInventoryShouldNotBeFound("availableQuantity.lessThanOrEqual=" + SMALLER_AVAILABLE_QUANTITY);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByAvailableQuantityIsLessThanSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where availableQuantity is less than DEFAULT_AVAILABLE_QUANTITY
        defaultRegionalInventoryShouldNotBeFound("availableQuantity.lessThan=" + DEFAULT_AVAILABLE_QUANTITY);

        // Get all the regionalInventoryList where availableQuantity is less than UPDATED_AVAILABLE_QUANTITY
        defaultRegionalInventoryShouldBeFound("availableQuantity.lessThan=" + UPDATED_AVAILABLE_QUANTITY);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByAvailableQuantityIsGreaterThanSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where availableQuantity is greater than DEFAULT_AVAILABLE_QUANTITY
        defaultRegionalInventoryShouldNotBeFound("availableQuantity.greaterThan=" + DEFAULT_AVAILABLE_QUANTITY);

        // Get all the regionalInventoryList where availableQuantity is greater than SMALLER_AVAILABLE_QUANTITY
        defaultRegionalInventoryShouldBeFound("availableQuantity.greaterThan=" + SMALLER_AVAILABLE_QUANTITY);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByInTransitQuantityIsEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where inTransitQuantity equals to DEFAULT_IN_TRANSIT_QUANTITY
        defaultRegionalInventoryShouldBeFound("inTransitQuantity.equals=" + DEFAULT_IN_TRANSIT_QUANTITY);

        // Get all the regionalInventoryList where inTransitQuantity equals to UPDATED_IN_TRANSIT_QUANTITY
        defaultRegionalInventoryShouldNotBeFound("inTransitQuantity.equals=" + UPDATED_IN_TRANSIT_QUANTITY);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByInTransitQuantityIsInShouldWork() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where inTransitQuantity in DEFAULT_IN_TRANSIT_QUANTITY or UPDATED_IN_TRANSIT_QUANTITY
        defaultRegionalInventoryShouldBeFound("inTransitQuantity.in=" + DEFAULT_IN_TRANSIT_QUANTITY + "," + UPDATED_IN_TRANSIT_QUANTITY);

        // Get all the regionalInventoryList where inTransitQuantity equals to UPDATED_IN_TRANSIT_QUANTITY
        defaultRegionalInventoryShouldNotBeFound("inTransitQuantity.in=" + UPDATED_IN_TRANSIT_QUANTITY);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByInTransitQuantityIsNullOrNotNull() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where inTransitQuantity is not null
        defaultRegionalInventoryShouldBeFound("inTransitQuantity.specified=true");

        // Get all the regionalInventoryList where inTransitQuantity is null
        defaultRegionalInventoryShouldNotBeFound("inTransitQuantity.specified=false");
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByInTransitQuantityIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where inTransitQuantity is greater than or equal to DEFAULT_IN_TRANSIT_QUANTITY
        defaultRegionalInventoryShouldBeFound("inTransitQuantity.greaterThanOrEqual=" + DEFAULT_IN_TRANSIT_QUANTITY);

        // Get all the regionalInventoryList where inTransitQuantity is greater than or equal to UPDATED_IN_TRANSIT_QUANTITY
        defaultRegionalInventoryShouldNotBeFound("inTransitQuantity.greaterThanOrEqual=" + UPDATED_IN_TRANSIT_QUANTITY);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByInTransitQuantityIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where inTransitQuantity is less than or equal to DEFAULT_IN_TRANSIT_QUANTITY
        defaultRegionalInventoryShouldBeFound("inTransitQuantity.lessThanOrEqual=" + DEFAULT_IN_TRANSIT_QUANTITY);

        // Get all the regionalInventoryList where inTransitQuantity is less than or equal to SMALLER_IN_TRANSIT_QUANTITY
        defaultRegionalInventoryShouldNotBeFound("inTransitQuantity.lessThanOrEqual=" + SMALLER_IN_TRANSIT_QUANTITY);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByInTransitQuantityIsLessThanSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where inTransitQuantity is less than DEFAULT_IN_TRANSIT_QUANTITY
        defaultRegionalInventoryShouldNotBeFound("inTransitQuantity.lessThan=" + DEFAULT_IN_TRANSIT_QUANTITY);

        // Get all the regionalInventoryList where inTransitQuantity is less than UPDATED_IN_TRANSIT_QUANTITY
        defaultRegionalInventoryShouldBeFound("inTransitQuantity.lessThan=" + UPDATED_IN_TRANSIT_QUANTITY);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByInTransitQuantityIsGreaterThanSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where inTransitQuantity is greater than DEFAULT_IN_TRANSIT_QUANTITY
        defaultRegionalInventoryShouldNotBeFound("inTransitQuantity.greaterThan=" + DEFAULT_IN_TRANSIT_QUANTITY);

        // Get all the regionalInventoryList where inTransitQuantity is greater than SMALLER_IN_TRANSIT_QUANTITY
        defaultRegionalInventoryShouldBeFound("inTransitQuantity.greaterThan=" + SMALLER_IN_TRANSIT_QUANTITY);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByReorderLevelIsEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where reorderLevel equals to DEFAULT_REORDER_LEVEL
        defaultRegionalInventoryShouldBeFound("reorderLevel.equals=" + DEFAULT_REORDER_LEVEL);

        // Get all the regionalInventoryList where reorderLevel equals to UPDATED_REORDER_LEVEL
        defaultRegionalInventoryShouldNotBeFound("reorderLevel.equals=" + UPDATED_REORDER_LEVEL);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByReorderLevelIsInShouldWork() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where reorderLevel in DEFAULT_REORDER_LEVEL or UPDATED_REORDER_LEVEL
        defaultRegionalInventoryShouldBeFound("reorderLevel.in=" + DEFAULT_REORDER_LEVEL + "," + UPDATED_REORDER_LEVEL);

        // Get all the regionalInventoryList where reorderLevel equals to UPDATED_REORDER_LEVEL
        defaultRegionalInventoryShouldNotBeFound("reorderLevel.in=" + UPDATED_REORDER_LEVEL);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByReorderLevelIsNullOrNotNull() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where reorderLevel is not null
        defaultRegionalInventoryShouldBeFound("reorderLevel.specified=true");

        // Get all the regionalInventoryList where reorderLevel is null
        defaultRegionalInventoryShouldNotBeFound("reorderLevel.specified=false");
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByReorderLevelIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where reorderLevel is greater than or equal to DEFAULT_REORDER_LEVEL
        defaultRegionalInventoryShouldBeFound("reorderLevel.greaterThanOrEqual=" + DEFAULT_REORDER_LEVEL);

        // Get all the regionalInventoryList where reorderLevel is greater than or equal to UPDATED_REORDER_LEVEL
        defaultRegionalInventoryShouldNotBeFound("reorderLevel.greaterThanOrEqual=" + UPDATED_REORDER_LEVEL);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByReorderLevelIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where reorderLevel is less than or equal to DEFAULT_REORDER_LEVEL
        defaultRegionalInventoryShouldBeFound("reorderLevel.lessThanOrEqual=" + DEFAULT_REORDER_LEVEL);

        // Get all the regionalInventoryList where reorderLevel is less than or equal to SMALLER_REORDER_LEVEL
        defaultRegionalInventoryShouldNotBeFound("reorderLevel.lessThanOrEqual=" + SMALLER_REORDER_LEVEL);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByReorderLevelIsLessThanSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where reorderLevel is less than DEFAULT_REORDER_LEVEL
        defaultRegionalInventoryShouldNotBeFound("reorderLevel.lessThan=" + DEFAULT_REORDER_LEVEL);

        // Get all the regionalInventoryList where reorderLevel is less than UPDATED_REORDER_LEVEL
        defaultRegionalInventoryShouldBeFound("reorderLevel.lessThan=" + UPDATED_REORDER_LEVEL);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByReorderLevelIsGreaterThanSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where reorderLevel is greater than DEFAULT_REORDER_LEVEL
        defaultRegionalInventoryShouldNotBeFound("reorderLevel.greaterThan=" + DEFAULT_REORDER_LEVEL);

        // Get all the regionalInventoryList where reorderLevel is greater than SMALLER_REORDER_LEVEL
        defaultRegionalInventoryShouldBeFound("reorderLevel.greaterThan=" + SMALLER_REORDER_LEVEL);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByMaxStockLevelIsEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where maxStockLevel equals to DEFAULT_MAX_STOCK_LEVEL
        defaultRegionalInventoryShouldBeFound("maxStockLevel.equals=" + DEFAULT_MAX_STOCK_LEVEL);

        // Get all the regionalInventoryList where maxStockLevel equals to UPDATED_MAX_STOCK_LEVEL
        defaultRegionalInventoryShouldNotBeFound("maxStockLevel.equals=" + UPDATED_MAX_STOCK_LEVEL);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByMaxStockLevelIsInShouldWork() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where maxStockLevel in DEFAULT_MAX_STOCK_LEVEL or UPDATED_MAX_STOCK_LEVEL
        defaultRegionalInventoryShouldBeFound("maxStockLevel.in=" + DEFAULT_MAX_STOCK_LEVEL + "," + UPDATED_MAX_STOCK_LEVEL);

        // Get all the regionalInventoryList where maxStockLevel equals to UPDATED_MAX_STOCK_LEVEL
        defaultRegionalInventoryShouldNotBeFound("maxStockLevel.in=" + UPDATED_MAX_STOCK_LEVEL);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByMaxStockLevelIsNullOrNotNull() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where maxStockLevel is not null
        defaultRegionalInventoryShouldBeFound("maxStockLevel.specified=true");

        // Get all the regionalInventoryList where maxStockLevel is null
        defaultRegionalInventoryShouldNotBeFound("maxStockLevel.specified=false");
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByMaxStockLevelIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where maxStockLevel is greater than or equal to DEFAULT_MAX_STOCK_LEVEL
        defaultRegionalInventoryShouldBeFound("maxStockLevel.greaterThanOrEqual=" + DEFAULT_MAX_STOCK_LEVEL);

        // Get all the regionalInventoryList where maxStockLevel is greater than or equal to UPDATED_MAX_STOCK_LEVEL
        defaultRegionalInventoryShouldNotBeFound("maxStockLevel.greaterThanOrEqual=" + UPDATED_MAX_STOCK_LEVEL);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByMaxStockLevelIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where maxStockLevel is less than or equal to DEFAULT_MAX_STOCK_LEVEL
        defaultRegionalInventoryShouldBeFound("maxStockLevel.lessThanOrEqual=" + DEFAULT_MAX_STOCK_LEVEL);

        // Get all the regionalInventoryList where maxStockLevel is less than or equal to SMALLER_MAX_STOCK_LEVEL
        defaultRegionalInventoryShouldNotBeFound("maxStockLevel.lessThanOrEqual=" + SMALLER_MAX_STOCK_LEVEL);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByMaxStockLevelIsLessThanSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where maxStockLevel is less than DEFAULT_MAX_STOCK_LEVEL
        defaultRegionalInventoryShouldNotBeFound("maxStockLevel.lessThan=" + DEFAULT_MAX_STOCK_LEVEL);

        // Get all the regionalInventoryList where maxStockLevel is less than UPDATED_MAX_STOCK_LEVEL
        defaultRegionalInventoryShouldBeFound("maxStockLevel.lessThan=" + UPDATED_MAX_STOCK_LEVEL);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByMaxStockLevelIsGreaterThanSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where maxStockLevel is greater than DEFAULT_MAX_STOCK_LEVEL
        defaultRegionalInventoryShouldNotBeFound("maxStockLevel.greaterThan=" + DEFAULT_MAX_STOCK_LEVEL);

        // Get all the regionalInventoryList where maxStockLevel is greater than SMALLER_MAX_STOCK_LEVEL
        defaultRegionalInventoryShouldBeFound("maxStockLevel.greaterThan=" + SMALLER_MAX_STOCK_LEVEL);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesBySafetyStockIsEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where safetyStock equals to DEFAULT_SAFETY_STOCK
        defaultRegionalInventoryShouldBeFound("safetyStock.equals=" + DEFAULT_SAFETY_STOCK);

        // Get all the regionalInventoryList where safetyStock equals to UPDATED_SAFETY_STOCK
        defaultRegionalInventoryShouldNotBeFound("safetyStock.equals=" + UPDATED_SAFETY_STOCK);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesBySafetyStockIsInShouldWork() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where safetyStock in DEFAULT_SAFETY_STOCK or UPDATED_SAFETY_STOCK
        defaultRegionalInventoryShouldBeFound("safetyStock.in=" + DEFAULT_SAFETY_STOCK + "," + UPDATED_SAFETY_STOCK);

        // Get all the regionalInventoryList where safetyStock equals to UPDATED_SAFETY_STOCK
        defaultRegionalInventoryShouldNotBeFound("safetyStock.in=" + UPDATED_SAFETY_STOCK);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesBySafetyStockIsNullOrNotNull() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where safetyStock is not null
        defaultRegionalInventoryShouldBeFound("safetyStock.specified=true");

        // Get all the regionalInventoryList where safetyStock is null
        defaultRegionalInventoryShouldNotBeFound("safetyStock.specified=false");
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesBySafetyStockIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where safetyStock is greater than or equal to DEFAULT_SAFETY_STOCK
        defaultRegionalInventoryShouldBeFound("safetyStock.greaterThanOrEqual=" + DEFAULT_SAFETY_STOCK);

        // Get all the regionalInventoryList where safetyStock is greater than or equal to UPDATED_SAFETY_STOCK
        defaultRegionalInventoryShouldNotBeFound("safetyStock.greaterThanOrEqual=" + UPDATED_SAFETY_STOCK);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesBySafetyStockIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where safetyStock is less than or equal to DEFAULT_SAFETY_STOCK
        defaultRegionalInventoryShouldBeFound("safetyStock.lessThanOrEqual=" + DEFAULT_SAFETY_STOCK);

        // Get all the regionalInventoryList where safetyStock is less than or equal to SMALLER_SAFETY_STOCK
        defaultRegionalInventoryShouldNotBeFound("safetyStock.lessThanOrEqual=" + SMALLER_SAFETY_STOCK);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesBySafetyStockIsLessThanSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where safetyStock is less than DEFAULT_SAFETY_STOCK
        defaultRegionalInventoryShouldNotBeFound("safetyStock.lessThan=" + DEFAULT_SAFETY_STOCK);

        // Get all the regionalInventoryList where safetyStock is less than UPDATED_SAFETY_STOCK
        defaultRegionalInventoryShouldBeFound("safetyStock.lessThan=" + UPDATED_SAFETY_STOCK);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesBySafetyStockIsGreaterThanSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where safetyStock is greater than DEFAULT_SAFETY_STOCK
        defaultRegionalInventoryShouldNotBeFound("safetyStock.greaterThan=" + DEFAULT_SAFETY_STOCK);

        // Get all the regionalInventoryList where safetyStock is greater than SMALLER_SAFETY_STOCK
        defaultRegionalInventoryShouldBeFound("safetyStock.greaterThan=" + SMALLER_SAFETY_STOCK);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByLeadTimeIsEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where leadTime equals to DEFAULT_LEAD_TIME
        defaultRegionalInventoryShouldBeFound("leadTime.equals=" + DEFAULT_LEAD_TIME);

        // Get all the regionalInventoryList where leadTime equals to UPDATED_LEAD_TIME
        defaultRegionalInventoryShouldNotBeFound("leadTime.equals=" + UPDATED_LEAD_TIME);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByLeadTimeIsInShouldWork() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where leadTime in DEFAULT_LEAD_TIME or UPDATED_LEAD_TIME
        defaultRegionalInventoryShouldBeFound("leadTime.in=" + DEFAULT_LEAD_TIME + "," + UPDATED_LEAD_TIME);

        // Get all the regionalInventoryList where leadTime equals to UPDATED_LEAD_TIME
        defaultRegionalInventoryShouldNotBeFound("leadTime.in=" + UPDATED_LEAD_TIME);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByLeadTimeIsNullOrNotNull() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where leadTime is not null
        defaultRegionalInventoryShouldBeFound("leadTime.specified=true");

        // Get all the regionalInventoryList where leadTime is null
        defaultRegionalInventoryShouldNotBeFound("leadTime.specified=false");
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByLeadTimeIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where leadTime is greater than or equal to DEFAULT_LEAD_TIME
        defaultRegionalInventoryShouldBeFound("leadTime.greaterThanOrEqual=" + DEFAULT_LEAD_TIME);

        // Get all the regionalInventoryList where leadTime is greater than or equal to UPDATED_LEAD_TIME
        defaultRegionalInventoryShouldNotBeFound("leadTime.greaterThanOrEqual=" + UPDATED_LEAD_TIME);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByLeadTimeIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where leadTime is less than or equal to DEFAULT_LEAD_TIME
        defaultRegionalInventoryShouldBeFound("leadTime.lessThanOrEqual=" + DEFAULT_LEAD_TIME);

        // Get all the regionalInventoryList where leadTime is less than or equal to SMALLER_LEAD_TIME
        defaultRegionalInventoryShouldNotBeFound("leadTime.lessThanOrEqual=" + SMALLER_LEAD_TIME);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByLeadTimeIsLessThanSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where leadTime is less than DEFAULT_LEAD_TIME
        defaultRegionalInventoryShouldNotBeFound("leadTime.lessThan=" + DEFAULT_LEAD_TIME);

        // Get all the regionalInventoryList where leadTime is less than UPDATED_LEAD_TIME
        defaultRegionalInventoryShouldBeFound("leadTime.lessThan=" + UPDATED_LEAD_TIME);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByLeadTimeIsGreaterThanSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where leadTime is greater than DEFAULT_LEAD_TIME
        defaultRegionalInventoryShouldNotBeFound("leadTime.greaterThan=" + DEFAULT_LEAD_TIME);

        // Get all the regionalInventoryList where leadTime is greater than SMALLER_LEAD_TIME
        defaultRegionalInventoryShouldBeFound("leadTime.greaterThan=" + SMALLER_LEAD_TIME);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByLastRestockedAtIsEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where lastRestockedAt equals to DEFAULT_LAST_RESTOCKED_AT
        defaultRegionalInventoryShouldBeFound("lastRestockedAt.equals=" + DEFAULT_LAST_RESTOCKED_AT);

        // Get all the regionalInventoryList where lastRestockedAt equals to UPDATED_LAST_RESTOCKED_AT
        defaultRegionalInventoryShouldNotBeFound("lastRestockedAt.equals=" + UPDATED_LAST_RESTOCKED_AT);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByLastRestockedAtIsInShouldWork() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where lastRestockedAt in DEFAULT_LAST_RESTOCKED_AT or UPDATED_LAST_RESTOCKED_AT
        defaultRegionalInventoryShouldBeFound("lastRestockedAt.in=" + DEFAULT_LAST_RESTOCKED_AT + "," + UPDATED_LAST_RESTOCKED_AT);

        // Get all the regionalInventoryList where lastRestockedAt equals to UPDATED_LAST_RESTOCKED_AT
        defaultRegionalInventoryShouldNotBeFound("lastRestockedAt.in=" + UPDATED_LAST_RESTOCKED_AT);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByLastRestockedAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where lastRestockedAt is not null
        defaultRegionalInventoryShouldBeFound("lastRestockedAt.specified=true");

        // Get all the regionalInventoryList where lastRestockedAt is null
        defaultRegionalInventoryShouldNotBeFound("lastRestockedAt.specified=false");
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByLastSoldAtIsEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where lastSoldAt equals to DEFAULT_LAST_SOLD_AT
        defaultRegionalInventoryShouldBeFound("lastSoldAt.equals=" + DEFAULT_LAST_SOLD_AT);

        // Get all the regionalInventoryList where lastSoldAt equals to UPDATED_LAST_SOLD_AT
        defaultRegionalInventoryShouldNotBeFound("lastSoldAt.equals=" + UPDATED_LAST_SOLD_AT);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByLastSoldAtIsInShouldWork() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where lastSoldAt in DEFAULT_LAST_SOLD_AT or UPDATED_LAST_SOLD_AT
        defaultRegionalInventoryShouldBeFound("lastSoldAt.in=" + DEFAULT_LAST_SOLD_AT + "," + UPDATED_LAST_SOLD_AT);

        // Get all the regionalInventoryList where lastSoldAt equals to UPDATED_LAST_SOLD_AT
        defaultRegionalInventoryShouldNotBeFound("lastSoldAt.in=" + UPDATED_LAST_SOLD_AT);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByLastSoldAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where lastSoldAt is not null
        defaultRegionalInventoryShouldBeFound("lastSoldAt.specified=true");

        // Get all the regionalInventoryList where lastSoldAt is null
        defaultRegionalInventoryShouldNotBeFound("lastSoldAt.specified=false");
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByWarehouseCodeIsEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where warehouseCode equals to DEFAULT_WAREHOUSE_CODE
        defaultRegionalInventoryShouldBeFound("warehouseCode.equals=" + DEFAULT_WAREHOUSE_CODE);

        // Get all the regionalInventoryList where warehouseCode equals to UPDATED_WAREHOUSE_CODE
        defaultRegionalInventoryShouldNotBeFound("warehouseCode.equals=" + UPDATED_WAREHOUSE_CODE);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByWarehouseCodeIsInShouldWork() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where warehouseCode in DEFAULT_WAREHOUSE_CODE or UPDATED_WAREHOUSE_CODE
        defaultRegionalInventoryShouldBeFound("warehouseCode.in=" + DEFAULT_WAREHOUSE_CODE + "," + UPDATED_WAREHOUSE_CODE);

        // Get all the regionalInventoryList where warehouseCode equals to UPDATED_WAREHOUSE_CODE
        defaultRegionalInventoryShouldNotBeFound("warehouseCode.in=" + UPDATED_WAREHOUSE_CODE);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByWarehouseCodeIsNullOrNotNull() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where warehouseCode is not null
        defaultRegionalInventoryShouldBeFound("warehouseCode.specified=true");

        // Get all the regionalInventoryList where warehouseCode is null
        defaultRegionalInventoryShouldNotBeFound("warehouseCode.specified=false");
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByWarehouseCodeContainsSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where warehouseCode contains DEFAULT_WAREHOUSE_CODE
        defaultRegionalInventoryShouldBeFound("warehouseCode.contains=" + DEFAULT_WAREHOUSE_CODE);

        // Get all the regionalInventoryList where warehouseCode contains UPDATED_WAREHOUSE_CODE
        defaultRegionalInventoryShouldNotBeFound("warehouseCode.contains=" + UPDATED_WAREHOUSE_CODE);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByWarehouseCodeNotContainsSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where warehouseCode does not contain DEFAULT_WAREHOUSE_CODE
        defaultRegionalInventoryShouldNotBeFound("warehouseCode.doesNotContain=" + DEFAULT_WAREHOUSE_CODE);

        // Get all the regionalInventoryList where warehouseCode does not contain UPDATED_WAREHOUSE_CODE
        defaultRegionalInventoryShouldBeFound("warehouseCode.doesNotContain=" + UPDATED_WAREHOUSE_CODE);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByBinLocationIsEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where binLocation equals to DEFAULT_BIN_LOCATION
        defaultRegionalInventoryShouldBeFound("binLocation.equals=" + DEFAULT_BIN_LOCATION);

        // Get all the regionalInventoryList where binLocation equals to UPDATED_BIN_LOCATION
        defaultRegionalInventoryShouldNotBeFound("binLocation.equals=" + UPDATED_BIN_LOCATION);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByBinLocationIsInShouldWork() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where binLocation in DEFAULT_BIN_LOCATION or UPDATED_BIN_LOCATION
        defaultRegionalInventoryShouldBeFound("binLocation.in=" + DEFAULT_BIN_LOCATION + "," + UPDATED_BIN_LOCATION);

        // Get all the regionalInventoryList where binLocation equals to UPDATED_BIN_LOCATION
        defaultRegionalInventoryShouldNotBeFound("binLocation.in=" + UPDATED_BIN_LOCATION);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByBinLocationIsNullOrNotNull() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where binLocation is not null
        defaultRegionalInventoryShouldBeFound("binLocation.specified=true");

        // Get all the regionalInventoryList where binLocation is null
        defaultRegionalInventoryShouldNotBeFound("binLocation.specified=false");
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByBinLocationContainsSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where binLocation contains DEFAULT_BIN_LOCATION
        defaultRegionalInventoryShouldBeFound("binLocation.contains=" + DEFAULT_BIN_LOCATION);

        // Get all the regionalInventoryList where binLocation contains UPDATED_BIN_LOCATION
        defaultRegionalInventoryShouldNotBeFound("binLocation.contains=" + UPDATED_BIN_LOCATION);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByBinLocationNotContainsSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where binLocation does not contain DEFAULT_BIN_LOCATION
        defaultRegionalInventoryShouldNotBeFound("binLocation.doesNotContain=" + DEFAULT_BIN_LOCATION);

        // Get all the regionalInventoryList where binLocation does not contain UPDATED_BIN_LOCATION
        defaultRegionalInventoryShouldBeFound("binLocation.doesNotContain=" + UPDATED_BIN_LOCATION);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByBatchNumberIsEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where batchNumber equals to DEFAULT_BATCH_NUMBER
        defaultRegionalInventoryShouldBeFound("batchNumber.equals=" + DEFAULT_BATCH_NUMBER);

        // Get all the regionalInventoryList where batchNumber equals to UPDATED_BATCH_NUMBER
        defaultRegionalInventoryShouldNotBeFound("batchNumber.equals=" + UPDATED_BATCH_NUMBER);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByBatchNumberIsInShouldWork() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where batchNumber in DEFAULT_BATCH_NUMBER or UPDATED_BATCH_NUMBER
        defaultRegionalInventoryShouldBeFound("batchNumber.in=" + DEFAULT_BATCH_NUMBER + "," + UPDATED_BATCH_NUMBER);

        // Get all the regionalInventoryList where batchNumber equals to UPDATED_BATCH_NUMBER
        defaultRegionalInventoryShouldNotBeFound("batchNumber.in=" + UPDATED_BATCH_NUMBER);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByBatchNumberIsNullOrNotNull() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where batchNumber is not null
        defaultRegionalInventoryShouldBeFound("batchNumber.specified=true");

        // Get all the regionalInventoryList where batchNumber is null
        defaultRegionalInventoryShouldNotBeFound("batchNumber.specified=false");
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByBatchNumberContainsSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where batchNumber contains DEFAULT_BATCH_NUMBER
        defaultRegionalInventoryShouldBeFound("batchNumber.contains=" + DEFAULT_BATCH_NUMBER);

        // Get all the regionalInventoryList where batchNumber contains UPDATED_BATCH_NUMBER
        defaultRegionalInventoryShouldNotBeFound("batchNumber.contains=" + UPDATED_BATCH_NUMBER);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByBatchNumberNotContainsSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where batchNumber does not contain DEFAULT_BATCH_NUMBER
        defaultRegionalInventoryShouldNotBeFound("batchNumber.doesNotContain=" + DEFAULT_BATCH_NUMBER);

        // Get all the regionalInventoryList where batchNumber does not contain UPDATED_BATCH_NUMBER
        defaultRegionalInventoryShouldBeFound("batchNumber.doesNotContain=" + UPDATED_BATCH_NUMBER);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByExpiryDateIsEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where expiryDate equals to DEFAULT_EXPIRY_DATE
        defaultRegionalInventoryShouldBeFound("expiryDate.equals=" + DEFAULT_EXPIRY_DATE);

        // Get all the regionalInventoryList where expiryDate equals to UPDATED_EXPIRY_DATE
        defaultRegionalInventoryShouldNotBeFound("expiryDate.equals=" + UPDATED_EXPIRY_DATE);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByExpiryDateIsInShouldWork() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where expiryDate in DEFAULT_EXPIRY_DATE or UPDATED_EXPIRY_DATE
        defaultRegionalInventoryShouldBeFound("expiryDate.in=" + DEFAULT_EXPIRY_DATE + "," + UPDATED_EXPIRY_DATE);

        // Get all the regionalInventoryList where expiryDate equals to UPDATED_EXPIRY_DATE
        defaultRegionalInventoryShouldNotBeFound("expiryDate.in=" + UPDATED_EXPIRY_DATE);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByExpiryDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where expiryDate is not null
        defaultRegionalInventoryShouldBeFound("expiryDate.specified=true");

        // Get all the regionalInventoryList where expiryDate is null
        defaultRegionalInventoryShouldNotBeFound("expiryDate.specified=false");
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByExpiryDateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where expiryDate is greater than or equal to DEFAULT_EXPIRY_DATE
        defaultRegionalInventoryShouldBeFound("expiryDate.greaterThanOrEqual=" + DEFAULT_EXPIRY_DATE);

        // Get all the regionalInventoryList where expiryDate is greater than or equal to UPDATED_EXPIRY_DATE
        defaultRegionalInventoryShouldNotBeFound("expiryDate.greaterThanOrEqual=" + UPDATED_EXPIRY_DATE);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByExpiryDateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where expiryDate is less than or equal to DEFAULT_EXPIRY_DATE
        defaultRegionalInventoryShouldBeFound("expiryDate.lessThanOrEqual=" + DEFAULT_EXPIRY_DATE);

        // Get all the regionalInventoryList where expiryDate is less than or equal to SMALLER_EXPIRY_DATE
        defaultRegionalInventoryShouldNotBeFound("expiryDate.lessThanOrEqual=" + SMALLER_EXPIRY_DATE);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByExpiryDateIsLessThanSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where expiryDate is less than DEFAULT_EXPIRY_DATE
        defaultRegionalInventoryShouldNotBeFound("expiryDate.lessThan=" + DEFAULT_EXPIRY_DATE);

        // Get all the regionalInventoryList where expiryDate is less than UPDATED_EXPIRY_DATE
        defaultRegionalInventoryShouldBeFound("expiryDate.lessThan=" + UPDATED_EXPIRY_DATE);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByExpiryDateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where expiryDate is greater than DEFAULT_EXPIRY_DATE
        defaultRegionalInventoryShouldNotBeFound("expiryDate.greaterThan=" + DEFAULT_EXPIRY_DATE);

        // Get all the regionalInventoryList where expiryDate is greater than SMALLER_EXPIRY_DATE
        defaultRegionalInventoryShouldBeFound("expiryDate.greaterThan=" + SMALLER_EXPIRY_DATE);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByCostPriceIsEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where costPrice equals to DEFAULT_COST_PRICE
        defaultRegionalInventoryShouldBeFound("costPrice.equals=" + DEFAULT_COST_PRICE);

        // Get all the regionalInventoryList where costPrice equals to UPDATED_COST_PRICE
        defaultRegionalInventoryShouldNotBeFound("costPrice.equals=" + UPDATED_COST_PRICE);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByCostPriceIsInShouldWork() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where costPrice in DEFAULT_COST_PRICE or UPDATED_COST_PRICE
        defaultRegionalInventoryShouldBeFound("costPrice.in=" + DEFAULT_COST_PRICE + "," + UPDATED_COST_PRICE);

        // Get all the regionalInventoryList where costPrice equals to UPDATED_COST_PRICE
        defaultRegionalInventoryShouldNotBeFound("costPrice.in=" + UPDATED_COST_PRICE);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByCostPriceIsNullOrNotNull() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where costPrice is not null
        defaultRegionalInventoryShouldBeFound("costPrice.specified=true");

        // Get all the regionalInventoryList where costPrice is null
        defaultRegionalInventoryShouldNotBeFound("costPrice.specified=false");
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByCostPriceIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where costPrice is greater than or equal to DEFAULT_COST_PRICE
        defaultRegionalInventoryShouldBeFound("costPrice.greaterThanOrEqual=" + DEFAULT_COST_PRICE);

        // Get all the regionalInventoryList where costPrice is greater than or equal to UPDATED_COST_PRICE
        defaultRegionalInventoryShouldNotBeFound("costPrice.greaterThanOrEqual=" + UPDATED_COST_PRICE);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByCostPriceIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where costPrice is less than or equal to DEFAULT_COST_PRICE
        defaultRegionalInventoryShouldBeFound("costPrice.lessThanOrEqual=" + DEFAULT_COST_PRICE);

        // Get all the regionalInventoryList where costPrice is less than or equal to SMALLER_COST_PRICE
        defaultRegionalInventoryShouldNotBeFound("costPrice.lessThanOrEqual=" + SMALLER_COST_PRICE);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByCostPriceIsLessThanSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where costPrice is less than DEFAULT_COST_PRICE
        defaultRegionalInventoryShouldNotBeFound("costPrice.lessThan=" + DEFAULT_COST_PRICE);

        // Get all the regionalInventoryList where costPrice is less than UPDATED_COST_PRICE
        defaultRegionalInventoryShouldBeFound("costPrice.lessThan=" + UPDATED_COST_PRICE);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByCostPriceIsGreaterThanSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where costPrice is greater than DEFAULT_COST_PRICE
        defaultRegionalInventoryShouldNotBeFound("costPrice.greaterThan=" + DEFAULT_COST_PRICE);

        // Get all the regionalInventoryList where costPrice is greater than SMALLER_COST_PRICE
        defaultRegionalInventoryShouldBeFound("costPrice.greaterThan=" + SMALLER_COST_PRICE);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesBySupplierLeadTimeIsEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where supplierLeadTime equals to DEFAULT_SUPPLIER_LEAD_TIME
        defaultRegionalInventoryShouldBeFound("supplierLeadTime.equals=" + DEFAULT_SUPPLIER_LEAD_TIME);

        // Get all the regionalInventoryList where supplierLeadTime equals to UPDATED_SUPPLIER_LEAD_TIME
        defaultRegionalInventoryShouldNotBeFound("supplierLeadTime.equals=" + UPDATED_SUPPLIER_LEAD_TIME);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesBySupplierLeadTimeIsInShouldWork() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where supplierLeadTime in DEFAULT_SUPPLIER_LEAD_TIME or UPDATED_SUPPLIER_LEAD_TIME
        defaultRegionalInventoryShouldBeFound("supplierLeadTime.in=" + DEFAULT_SUPPLIER_LEAD_TIME + "," + UPDATED_SUPPLIER_LEAD_TIME);

        // Get all the regionalInventoryList where supplierLeadTime equals to UPDATED_SUPPLIER_LEAD_TIME
        defaultRegionalInventoryShouldNotBeFound("supplierLeadTime.in=" + UPDATED_SUPPLIER_LEAD_TIME);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesBySupplierLeadTimeIsNullOrNotNull() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where supplierLeadTime is not null
        defaultRegionalInventoryShouldBeFound("supplierLeadTime.specified=true");

        // Get all the regionalInventoryList where supplierLeadTime is null
        defaultRegionalInventoryShouldNotBeFound("supplierLeadTime.specified=false");
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesBySupplierLeadTimeIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where supplierLeadTime is greater than or equal to DEFAULT_SUPPLIER_LEAD_TIME
        defaultRegionalInventoryShouldBeFound("supplierLeadTime.greaterThanOrEqual=" + DEFAULT_SUPPLIER_LEAD_TIME);

        // Get all the regionalInventoryList where supplierLeadTime is greater than or equal to UPDATED_SUPPLIER_LEAD_TIME
        defaultRegionalInventoryShouldNotBeFound("supplierLeadTime.greaterThanOrEqual=" + UPDATED_SUPPLIER_LEAD_TIME);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesBySupplierLeadTimeIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where supplierLeadTime is less than or equal to DEFAULT_SUPPLIER_LEAD_TIME
        defaultRegionalInventoryShouldBeFound("supplierLeadTime.lessThanOrEqual=" + DEFAULT_SUPPLIER_LEAD_TIME);

        // Get all the regionalInventoryList where supplierLeadTime is less than or equal to SMALLER_SUPPLIER_LEAD_TIME
        defaultRegionalInventoryShouldNotBeFound("supplierLeadTime.lessThanOrEqual=" + SMALLER_SUPPLIER_LEAD_TIME);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesBySupplierLeadTimeIsLessThanSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where supplierLeadTime is less than DEFAULT_SUPPLIER_LEAD_TIME
        defaultRegionalInventoryShouldNotBeFound("supplierLeadTime.lessThan=" + DEFAULT_SUPPLIER_LEAD_TIME);

        // Get all the regionalInventoryList where supplierLeadTime is less than UPDATED_SUPPLIER_LEAD_TIME
        defaultRegionalInventoryShouldBeFound("supplierLeadTime.lessThan=" + UPDATED_SUPPLIER_LEAD_TIME);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesBySupplierLeadTimeIsGreaterThanSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where supplierLeadTime is greater than DEFAULT_SUPPLIER_LEAD_TIME
        defaultRegionalInventoryShouldNotBeFound("supplierLeadTime.greaterThan=" + DEFAULT_SUPPLIER_LEAD_TIME);

        // Get all the regionalInventoryList where supplierLeadTime is greater than SMALLER_SUPPLIER_LEAD_TIME
        defaultRegionalInventoryShouldBeFound("supplierLeadTime.greaterThan=" + SMALLER_SUPPLIER_LEAD_TIME);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByIsActiveIsEqualToSomething() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where isActive equals to DEFAULT_IS_ACTIVE
        defaultRegionalInventoryShouldBeFound("isActive.equals=" + DEFAULT_IS_ACTIVE);

        // Get all the regionalInventoryList where isActive equals to UPDATED_IS_ACTIVE
        defaultRegionalInventoryShouldNotBeFound("isActive.equals=" + UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByIsActiveIsInShouldWork() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where isActive in DEFAULT_IS_ACTIVE or UPDATED_IS_ACTIVE
        defaultRegionalInventoryShouldBeFound("isActive.in=" + DEFAULT_IS_ACTIVE + "," + UPDATED_IS_ACTIVE);

        // Get all the regionalInventoryList where isActive equals to UPDATED_IS_ACTIVE
        defaultRegionalInventoryShouldNotBeFound("isActive.in=" + UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByIsActiveIsNullOrNotNull() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        // Get all the regionalInventoryList where isActive is not null
        defaultRegionalInventoryShouldBeFound("isActive.specified=true");

        // Get all the regionalInventoryList where isActive is null
        defaultRegionalInventoryShouldNotBeFound("isActive.specified=false");
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByVariantIsEqualToSomething() throws Exception {
        ProductVariant variant;
        if (TestUtil.findAll(em, ProductVariant.class).isEmpty()) {
            regionalInventoryRepository.saveAndFlush(regionalInventory);
            variant = ProductVariantResourceIT.createEntity(em);
        } else {
            variant = TestUtil.findAll(em, ProductVariant.class).get(0);
        }
        em.persist(variant);
        em.flush();
        regionalInventory.setVariant(variant);
        regionalInventoryRepository.saveAndFlush(regionalInventory);
        Long variantId = variant.getId();

        // Get all the regionalInventoryList where variant equals to variantId
        defaultRegionalInventoryShouldBeFound("variantId.equals=" + variantId);

        // Get all the regionalInventoryList where variant equals to (variantId + 1)
        defaultRegionalInventoryShouldNotBeFound("variantId.equals=" + (variantId + 1));
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByProductIsEqualToSomething() throws Exception {
        Product product;
        if (TestUtil.findAll(em, Product.class).isEmpty()) {
            regionalInventoryRepository.saveAndFlush(regionalInventory);
            product = ProductResourceIT.createEntity(em);
        } else {
            product = TestUtil.findAll(em, Product.class).get(0);
        }
        em.persist(product);
        em.flush();
        regionalInventory.setProduct(product);
        regionalInventoryRepository.saveAndFlush(regionalInventory);
        Long productId = product.getId();

        // Get all the regionalInventoryList where product equals to productId
        defaultRegionalInventoryShouldBeFound("productId.equals=" + productId);

        // Get all the regionalInventoryList where product equals to (productId + 1)
        defaultRegionalInventoryShouldNotBeFound("productId.equals=" + (productId + 1));
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByStateIsEqualToSomething() throws Exception {
        State state;
        if (TestUtil.findAll(em, State.class).isEmpty()) {
            regionalInventoryRepository.saveAndFlush(regionalInventory);
            state = StateResourceIT.createEntity(em);
        } else {
            state = TestUtil.findAll(em, State.class).get(0);
        }
        em.persist(state);
        em.flush();
        regionalInventory.setState(state);
        regionalInventoryRepository.saveAndFlush(regionalInventory);
        Long stateId = state.getId();

        // Get all the regionalInventoryList where state equals to stateId
        defaultRegionalInventoryShouldBeFound("stateId.equals=" + stateId);

        // Get all the regionalInventoryList where state equals to (stateId + 1)
        defaultRegionalInventoryShouldNotBeFound("stateId.equals=" + (stateId + 1));
    }

    @Test
    @Transactional
    void getAllRegionalInventoriesByCityIsEqualToSomething() throws Exception {
        City city;
        if (TestUtil.findAll(em, City.class).isEmpty()) {
            regionalInventoryRepository.saveAndFlush(regionalInventory);
            city = CityResourceIT.createEntity(em);
        } else {
            city = TestUtil.findAll(em, City.class).get(0);
        }
        em.persist(city);
        em.flush();
        regionalInventory.setCity(city);
        regionalInventoryRepository.saveAndFlush(regionalInventory);
        Long cityId = city.getId();

        // Get all the regionalInventoryList where city equals to cityId
        defaultRegionalInventoryShouldBeFound("cityId.equals=" + cityId);

        // Get all the regionalInventoryList where city equals to (cityId + 1)
        defaultRegionalInventoryShouldNotBeFound("cityId.equals=" + (cityId + 1));
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultRegionalInventoryShouldBeFound(String filter) throws Exception {
        restRegionalInventoryMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(regionalInventory.getId().intValue())))
            .andExpect(jsonPath("$.[*].sku").value(hasItem(DEFAULT_SKU)))
            .andExpect(jsonPath("$.[*].quantity").value(hasItem(DEFAULT_QUANTITY)))
            .andExpect(jsonPath("$.[*].reservedQuantity").value(hasItem(DEFAULT_RESERVED_QUANTITY)))
            .andExpect(jsonPath("$.[*].availableQuantity").value(hasItem(DEFAULT_AVAILABLE_QUANTITY)))
            .andExpect(jsonPath("$.[*].inTransitQuantity").value(hasItem(DEFAULT_IN_TRANSIT_QUANTITY)))
            .andExpect(jsonPath("$.[*].reorderLevel").value(hasItem(DEFAULT_REORDER_LEVEL)))
            .andExpect(jsonPath("$.[*].maxStockLevel").value(hasItem(DEFAULT_MAX_STOCK_LEVEL)))
            .andExpect(jsonPath("$.[*].safetyStock").value(hasItem(DEFAULT_SAFETY_STOCK)))
            .andExpect(jsonPath("$.[*].leadTime").value(hasItem(DEFAULT_LEAD_TIME)))
            .andExpect(jsonPath("$.[*].lastRestockedAt").value(hasItem(DEFAULT_LAST_RESTOCKED_AT.toString())))
            .andExpect(jsonPath("$.[*].lastSoldAt").value(hasItem(DEFAULT_LAST_SOLD_AT.toString())))
            .andExpect(jsonPath("$.[*].warehouseCode").value(hasItem(DEFAULT_WAREHOUSE_CODE)))
            .andExpect(jsonPath("$.[*].binLocation").value(hasItem(DEFAULT_BIN_LOCATION)))
            .andExpect(jsonPath("$.[*].batchNumber").value(hasItem(DEFAULT_BATCH_NUMBER)))
            .andExpect(jsonPath("$.[*].expiryDate").value(hasItem(DEFAULT_EXPIRY_DATE.toString())))
            .andExpect(jsonPath("$.[*].costPrice").value(hasItem(sameNumber(DEFAULT_COST_PRICE))))
            .andExpect(jsonPath("$.[*].supplierLeadTime").value(hasItem(DEFAULT_SUPPLIER_LEAD_TIME)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())));

        // Check, that the count call also returns 1
        restRegionalInventoryMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultRegionalInventoryShouldNotBeFound(String filter) throws Exception {
        restRegionalInventoryMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restRegionalInventoryMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingRegionalInventory() throws Exception {
        // Get the regionalInventory
        restRegionalInventoryMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingRegionalInventory() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        int databaseSizeBeforeUpdate = regionalInventoryRepository.findAll().size();
        regionalInventorySearchRepository.save(regionalInventory);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(regionalInventorySearchRepository.findAll());

        // Update the regionalInventory
        RegionalInventory updatedRegionalInventory = regionalInventoryRepository.findById(regionalInventory.getId()).get();
        // Disconnect from session so that the updates on updatedRegionalInventory are not directly saved in db
        em.detach(updatedRegionalInventory);
        updatedRegionalInventory
            .sku(UPDATED_SKU)
            .quantity(UPDATED_QUANTITY)
            .reservedQuantity(UPDATED_RESERVED_QUANTITY)
            .availableQuantity(UPDATED_AVAILABLE_QUANTITY)
            .inTransitQuantity(UPDATED_IN_TRANSIT_QUANTITY)
            .reorderLevel(UPDATED_REORDER_LEVEL)
            .maxStockLevel(UPDATED_MAX_STOCK_LEVEL)
            .safetyStock(UPDATED_SAFETY_STOCK)
            .leadTime(UPDATED_LEAD_TIME)
            .lastRestockedAt(UPDATED_LAST_RESTOCKED_AT)
            .lastSoldAt(UPDATED_LAST_SOLD_AT)
            .warehouseCode(UPDATED_WAREHOUSE_CODE)
            .binLocation(UPDATED_BIN_LOCATION)
            .batchNumber(UPDATED_BATCH_NUMBER)
            .expiryDate(UPDATED_EXPIRY_DATE)
            .costPrice(UPDATED_COST_PRICE)
            .supplierLeadTime(UPDATED_SUPPLIER_LEAD_TIME)
            .isActive(UPDATED_IS_ACTIVE);
        RegionalInventoryDTO regionalInventoryDTO = regionalInventoryMapper.toDto(updatedRegionalInventory);

        restRegionalInventoryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, regionalInventoryDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(regionalInventoryDTO))
            )
            .andExpect(status().isOk());

        // Validate the RegionalInventory in the database
        List<RegionalInventory> regionalInventoryList = regionalInventoryRepository.findAll();
        assertThat(regionalInventoryList).hasSize(databaseSizeBeforeUpdate);
        RegionalInventory testRegionalInventory = regionalInventoryList.get(regionalInventoryList.size() - 1);
        assertThat(testRegionalInventory.getSku()).isEqualTo(UPDATED_SKU);
        assertThat(testRegionalInventory.getQuantity()).isEqualTo(UPDATED_QUANTITY);
        assertThat(testRegionalInventory.getReservedQuantity()).isEqualTo(UPDATED_RESERVED_QUANTITY);
        assertThat(testRegionalInventory.getAvailableQuantity()).isEqualTo(UPDATED_AVAILABLE_QUANTITY);
        assertThat(testRegionalInventory.getInTransitQuantity()).isEqualTo(UPDATED_IN_TRANSIT_QUANTITY);
        assertThat(testRegionalInventory.getReorderLevel()).isEqualTo(UPDATED_REORDER_LEVEL);
        assertThat(testRegionalInventory.getMaxStockLevel()).isEqualTo(UPDATED_MAX_STOCK_LEVEL);
        assertThat(testRegionalInventory.getSafetyStock()).isEqualTo(UPDATED_SAFETY_STOCK);
        assertThat(testRegionalInventory.getLeadTime()).isEqualTo(UPDATED_LEAD_TIME);
        assertThat(testRegionalInventory.getLastRestockedAt()).isEqualTo(UPDATED_LAST_RESTOCKED_AT);
        assertThat(testRegionalInventory.getLastSoldAt()).isEqualTo(UPDATED_LAST_SOLD_AT);
        assertThat(testRegionalInventory.getWarehouseCode()).isEqualTo(UPDATED_WAREHOUSE_CODE);
        assertThat(testRegionalInventory.getBinLocation()).isEqualTo(UPDATED_BIN_LOCATION);
        assertThat(testRegionalInventory.getBatchNumber()).isEqualTo(UPDATED_BATCH_NUMBER);
        assertThat(testRegionalInventory.getExpiryDate()).isEqualTo(UPDATED_EXPIRY_DATE);
        assertThat(testRegionalInventory.getCostPrice()).isEqualByComparingTo(UPDATED_COST_PRICE);
        assertThat(testRegionalInventory.getSupplierLeadTime()).isEqualTo(UPDATED_SUPPLIER_LEAD_TIME);
        assertThat(testRegionalInventory.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(regionalInventorySearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<RegionalInventory> regionalInventorySearchList = IterableUtils.toList(regionalInventorySearchRepository.findAll());
                RegionalInventory testRegionalInventorySearch = regionalInventorySearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testRegionalInventorySearch.getSku()).isEqualTo(UPDATED_SKU);
                assertThat(testRegionalInventorySearch.getQuantity()).isEqualTo(UPDATED_QUANTITY);
                assertThat(testRegionalInventorySearch.getReservedQuantity()).isEqualTo(UPDATED_RESERVED_QUANTITY);
                assertThat(testRegionalInventorySearch.getAvailableQuantity()).isEqualTo(UPDATED_AVAILABLE_QUANTITY);
                assertThat(testRegionalInventorySearch.getInTransitQuantity()).isEqualTo(UPDATED_IN_TRANSIT_QUANTITY);
                assertThat(testRegionalInventorySearch.getReorderLevel()).isEqualTo(UPDATED_REORDER_LEVEL);
                assertThat(testRegionalInventorySearch.getMaxStockLevel()).isEqualTo(UPDATED_MAX_STOCK_LEVEL);
                assertThat(testRegionalInventorySearch.getSafetyStock()).isEqualTo(UPDATED_SAFETY_STOCK);
                assertThat(testRegionalInventorySearch.getLeadTime()).isEqualTo(UPDATED_LEAD_TIME);
                assertThat(testRegionalInventorySearch.getLastRestockedAt()).isEqualTo(UPDATED_LAST_RESTOCKED_AT);
                assertThat(testRegionalInventorySearch.getLastSoldAt()).isEqualTo(UPDATED_LAST_SOLD_AT);
                assertThat(testRegionalInventorySearch.getWarehouseCode()).isEqualTo(UPDATED_WAREHOUSE_CODE);
                assertThat(testRegionalInventorySearch.getBinLocation()).isEqualTo(UPDATED_BIN_LOCATION);
                assertThat(testRegionalInventorySearch.getBatchNumber()).isEqualTo(UPDATED_BATCH_NUMBER);
                assertThat(testRegionalInventorySearch.getExpiryDate()).isEqualTo(UPDATED_EXPIRY_DATE);
                assertThat(testRegionalInventorySearch.getCostPrice()).isEqualByComparingTo(UPDATED_COST_PRICE);
                assertThat(testRegionalInventorySearch.getSupplierLeadTime()).isEqualTo(UPDATED_SUPPLIER_LEAD_TIME);
                assertThat(testRegionalInventorySearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
            });
    }

    @Test
    @Transactional
    void putNonExistingRegionalInventory() throws Exception {
        int databaseSizeBeforeUpdate = regionalInventoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(regionalInventorySearchRepository.findAll());
        regionalInventory.setId(count.incrementAndGet());

        // Create the RegionalInventory
        RegionalInventoryDTO regionalInventoryDTO = regionalInventoryMapper.toDto(regionalInventory);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restRegionalInventoryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, regionalInventoryDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(regionalInventoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the RegionalInventory in the database
        List<RegionalInventory> regionalInventoryList = regionalInventoryRepository.findAll();
        assertThat(regionalInventoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(regionalInventorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchRegionalInventory() throws Exception {
        int databaseSizeBeforeUpdate = regionalInventoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(regionalInventorySearchRepository.findAll());
        regionalInventory.setId(count.incrementAndGet());

        // Create the RegionalInventory
        RegionalInventoryDTO regionalInventoryDTO = regionalInventoryMapper.toDto(regionalInventory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restRegionalInventoryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(regionalInventoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the RegionalInventory in the database
        List<RegionalInventory> regionalInventoryList = regionalInventoryRepository.findAll();
        assertThat(regionalInventoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(regionalInventorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamRegionalInventory() throws Exception {
        int databaseSizeBeforeUpdate = regionalInventoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(regionalInventorySearchRepository.findAll());
        regionalInventory.setId(count.incrementAndGet());

        // Create the RegionalInventory
        RegionalInventoryDTO regionalInventoryDTO = regionalInventoryMapper.toDto(regionalInventory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restRegionalInventoryMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(regionalInventoryDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the RegionalInventory in the database
        List<RegionalInventory> regionalInventoryList = regionalInventoryRepository.findAll();
        assertThat(regionalInventoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(regionalInventorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateRegionalInventoryWithPatch() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        int databaseSizeBeforeUpdate = regionalInventoryRepository.findAll().size();

        // Update the regionalInventory using partial update
        RegionalInventory partialUpdatedRegionalInventory = new RegionalInventory();
        partialUpdatedRegionalInventory.setId(regionalInventory.getId());

        partialUpdatedRegionalInventory
            .sku(UPDATED_SKU)
            .quantity(UPDATED_QUANTITY)
            .reorderLevel(UPDATED_REORDER_LEVEL)
            .safetyStock(UPDATED_SAFETY_STOCK)
            .leadTime(UPDATED_LEAD_TIME)
            .lastSoldAt(UPDATED_LAST_SOLD_AT)
            .batchNumber(UPDATED_BATCH_NUMBER);

        restRegionalInventoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedRegionalInventory.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedRegionalInventory))
            )
            .andExpect(status().isOk());

        // Validate the RegionalInventory in the database
        List<RegionalInventory> regionalInventoryList = regionalInventoryRepository.findAll();
        assertThat(regionalInventoryList).hasSize(databaseSizeBeforeUpdate);
        RegionalInventory testRegionalInventory = regionalInventoryList.get(regionalInventoryList.size() - 1);
        assertThat(testRegionalInventory.getSku()).isEqualTo(UPDATED_SKU);
        assertThat(testRegionalInventory.getQuantity()).isEqualTo(UPDATED_QUANTITY);
        assertThat(testRegionalInventory.getReservedQuantity()).isEqualTo(DEFAULT_RESERVED_QUANTITY);
        assertThat(testRegionalInventory.getAvailableQuantity()).isEqualTo(DEFAULT_AVAILABLE_QUANTITY);
        assertThat(testRegionalInventory.getInTransitQuantity()).isEqualTo(DEFAULT_IN_TRANSIT_QUANTITY);
        assertThat(testRegionalInventory.getReorderLevel()).isEqualTo(UPDATED_REORDER_LEVEL);
        assertThat(testRegionalInventory.getMaxStockLevel()).isEqualTo(DEFAULT_MAX_STOCK_LEVEL);
        assertThat(testRegionalInventory.getSafetyStock()).isEqualTo(UPDATED_SAFETY_STOCK);
        assertThat(testRegionalInventory.getLeadTime()).isEqualTo(UPDATED_LEAD_TIME);
        assertThat(testRegionalInventory.getLastRestockedAt()).isEqualTo(DEFAULT_LAST_RESTOCKED_AT);
        assertThat(testRegionalInventory.getLastSoldAt()).isEqualTo(UPDATED_LAST_SOLD_AT);
        assertThat(testRegionalInventory.getWarehouseCode()).isEqualTo(DEFAULT_WAREHOUSE_CODE);
        assertThat(testRegionalInventory.getBinLocation()).isEqualTo(DEFAULT_BIN_LOCATION);
        assertThat(testRegionalInventory.getBatchNumber()).isEqualTo(UPDATED_BATCH_NUMBER);
        assertThat(testRegionalInventory.getExpiryDate()).isEqualTo(DEFAULT_EXPIRY_DATE);
        assertThat(testRegionalInventory.getCostPrice()).isEqualByComparingTo(DEFAULT_COST_PRICE);
        assertThat(testRegionalInventory.getSupplierLeadTime()).isEqualTo(DEFAULT_SUPPLIER_LEAD_TIME);
        assertThat(testRegionalInventory.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
    }

    @Test
    @Transactional
    void fullUpdateRegionalInventoryWithPatch() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);

        int databaseSizeBeforeUpdate = regionalInventoryRepository.findAll().size();

        // Update the regionalInventory using partial update
        RegionalInventory partialUpdatedRegionalInventory = new RegionalInventory();
        partialUpdatedRegionalInventory.setId(regionalInventory.getId());

        partialUpdatedRegionalInventory
            .sku(UPDATED_SKU)
            .quantity(UPDATED_QUANTITY)
            .reservedQuantity(UPDATED_RESERVED_QUANTITY)
            .availableQuantity(UPDATED_AVAILABLE_QUANTITY)
            .inTransitQuantity(UPDATED_IN_TRANSIT_QUANTITY)
            .reorderLevel(UPDATED_REORDER_LEVEL)
            .maxStockLevel(UPDATED_MAX_STOCK_LEVEL)
            .safetyStock(UPDATED_SAFETY_STOCK)
            .leadTime(UPDATED_LEAD_TIME)
            .lastRestockedAt(UPDATED_LAST_RESTOCKED_AT)
            .lastSoldAt(UPDATED_LAST_SOLD_AT)
            .warehouseCode(UPDATED_WAREHOUSE_CODE)
            .binLocation(UPDATED_BIN_LOCATION)
            .batchNumber(UPDATED_BATCH_NUMBER)
            .expiryDate(UPDATED_EXPIRY_DATE)
            .costPrice(UPDATED_COST_PRICE)
            .supplierLeadTime(UPDATED_SUPPLIER_LEAD_TIME)
            .isActive(UPDATED_IS_ACTIVE);

        restRegionalInventoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedRegionalInventory.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedRegionalInventory))
            )
            .andExpect(status().isOk());

        // Validate the RegionalInventory in the database
        List<RegionalInventory> regionalInventoryList = regionalInventoryRepository.findAll();
        assertThat(regionalInventoryList).hasSize(databaseSizeBeforeUpdate);
        RegionalInventory testRegionalInventory = regionalInventoryList.get(regionalInventoryList.size() - 1);
        assertThat(testRegionalInventory.getSku()).isEqualTo(UPDATED_SKU);
        assertThat(testRegionalInventory.getQuantity()).isEqualTo(UPDATED_QUANTITY);
        assertThat(testRegionalInventory.getReservedQuantity()).isEqualTo(UPDATED_RESERVED_QUANTITY);
        assertThat(testRegionalInventory.getAvailableQuantity()).isEqualTo(UPDATED_AVAILABLE_QUANTITY);
        assertThat(testRegionalInventory.getInTransitQuantity()).isEqualTo(UPDATED_IN_TRANSIT_QUANTITY);
        assertThat(testRegionalInventory.getReorderLevel()).isEqualTo(UPDATED_REORDER_LEVEL);
        assertThat(testRegionalInventory.getMaxStockLevel()).isEqualTo(UPDATED_MAX_STOCK_LEVEL);
        assertThat(testRegionalInventory.getSafetyStock()).isEqualTo(UPDATED_SAFETY_STOCK);
        assertThat(testRegionalInventory.getLeadTime()).isEqualTo(UPDATED_LEAD_TIME);
        assertThat(testRegionalInventory.getLastRestockedAt()).isEqualTo(UPDATED_LAST_RESTOCKED_AT);
        assertThat(testRegionalInventory.getLastSoldAt()).isEqualTo(UPDATED_LAST_SOLD_AT);
        assertThat(testRegionalInventory.getWarehouseCode()).isEqualTo(UPDATED_WAREHOUSE_CODE);
        assertThat(testRegionalInventory.getBinLocation()).isEqualTo(UPDATED_BIN_LOCATION);
        assertThat(testRegionalInventory.getBatchNumber()).isEqualTo(UPDATED_BATCH_NUMBER);
        assertThat(testRegionalInventory.getExpiryDate()).isEqualTo(UPDATED_EXPIRY_DATE);
        assertThat(testRegionalInventory.getCostPrice()).isEqualByComparingTo(UPDATED_COST_PRICE);
        assertThat(testRegionalInventory.getSupplierLeadTime()).isEqualTo(UPDATED_SUPPLIER_LEAD_TIME);
        assertThat(testRegionalInventory.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void patchNonExistingRegionalInventory() throws Exception {
        int databaseSizeBeforeUpdate = regionalInventoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(regionalInventorySearchRepository.findAll());
        regionalInventory.setId(count.incrementAndGet());

        // Create the RegionalInventory
        RegionalInventoryDTO regionalInventoryDTO = regionalInventoryMapper.toDto(regionalInventory);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restRegionalInventoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, regionalInventoryDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(regionalInventoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the RegionalInventory in the database
        List<RegionalInventory> regionalInventoryList = regionalInventoryRepository.findAll();
        assertThat(regionalInventoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(regionalInventorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchRegionalInventory() throws Exception {
        int databaseSizeBeforeUpdate = regionalInventoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(regionalInventorySearchRepository.findAll());
        regionalInventory.setId(count.incrementAndGet());

        // Create the RegionalInventory
        RegionalInventoryDTO regionalInventoryDTO = regionalInventoryMapper.toDto(regionalInventory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restRegionalInventoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(regionalInventoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the RegionalInventory in the database
        List<RegionalInventory> regionalInventoryList = regionalInventoryRepository.findAll();
        assertThat(regionalInventoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(regionalInventorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamRegionalInventory() throws Exception {
        int databaseSizeBeforeUpdate = regionalInventoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(regionalInventorySearchRepository.findAll());
        regionalInventory.setId(count.incrementAndGet());

        // Create the RegionalInventory
        RegionalInventoryDTO regionalInventoryDTO = regionalInventoryMapper.toDto(regionalInventory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restRegionalInventoryMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(regionalInventoryDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the RegionalInventory in the database
        List<RegionalInventory> regionalInventoryList = regionalInventoryRepository.findAll();
        assertThat(regionalInventoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(regionalInventorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteRegionalInventory() throws Exception {
        // Initialize the database
        regionalInventoryRepository.saveAndFlush(regionalInventory);
        regionalInventoryRepository.save(regionalInventory);
        regionalInventorySearchRepository.save(regionalInventory);

        int databaseSizeBeforeDelete = regionalInventoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(regionalInventorySearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the regionalInventory
        restRegionalInventoryMockMvc
            .perform(delete(ENTITY_API_URL_ID, regionalInventory.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<RegionalInventory> regionalInventoryList = regionalInventoryRepository.findAll();
        assertThat(regionalInventoryList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(regionalInventorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchRegionalInventory() throws Exception {
        // Initialize the database
        regionalInventory = regionalInventoryRepository.saveAndFlush(regionalInventory);
        regionalInventorySearchRepository.save(regionalInventory);

        // Search the regionalInventory
        restRegionalInventoryMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + regionalInventory.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(regionalInventory.getId().intValue())))
            .andExpect(jsonPath("$.[*].sku").value(hasItem(DEFAULT_SKU)))
            .andExpect(jsonPath("$.[*].quantity").value(hasItem(DEFAULT_QUANTITY)))
            .andExpect(jsonPath("$.[*].reservedQuantity").value(hasItem(DEFAULT_RESERVED_QUANTITY)))
            .andExpect(jsonPath("$.[*].availableQuantity").value(hasItem(DEFAULT_AVAILABLE_QUANTITY)))
            .andExpect(jsonPath("$.[*].inTransitQuantity").value(hasItem(DEFAULT_IN_TRANSIT_QUANTITY)))
            .andExpect(jsonPath("$.[*].reorderLevel").value(hasItem(DEFAULT_REORDER_LEVEL)))
            .andExpect(jsonPath("$.[*].maxStockLevel").value(hasItem(DEFAULT_MAX_STOCK_LEVEL)))
            .andExpect(jsonPath("$.[*].safetyStock").value(hasItem(DEFAULT_SAFETY_STOCK)))
            .andExpect(jsonPath("$.[*].leadTime").value(hasItem(DEFAULT_LEAD_TIME)))
            .andExpect(jsonPath("$.[*].lastRestockedAt").value(hasItem(DEFAULT_LAST_RESTOCKED_AT.toString())))
            .andExpect(jsonPath("$.[*].lastSoldAt").value(hasItem(DEFAULT_LAST_SOLD_AT.toString())))
            .andExpect(jsonPath("$.[*].warehouseCode").value(hasItem(DEFAULT_WAREHOUSE_CODE)))
            .andExpect(jsonPath("$.[*].binLocation").value(hasItem(DEFAULT_BIN_LOCATION)))
            .andExpect(jsonPath("$.[*].batchNumber").value(hasItem(DEFAULT_BATCH_NUMBER)))
            .andExpect(jsonPath("$.[*].expiryDate").value(hasItem(DEFAULT_EXPIRY_DATE.toString())))
            .andExpect(jsonPath("$.[*].costPrice").value(hasItem(sameNumber(DEFAULT_COST_PRICE))))
            .andExpect(jsonPath("$.[*].supplierLeadTime").value(hasItem(DEFAULT_SUPPLIER_LEAD_TIME)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())));
    }
}
