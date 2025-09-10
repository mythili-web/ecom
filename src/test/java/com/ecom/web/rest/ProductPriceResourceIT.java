package com.ecom.web.rest;

import static com.ecom.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.Country;
import com.ecom.domain.Product;
import com.ecom.domain.ProductPrice;
import com.ecom.domain.ProductVariant;
import com.ecom.domain.State;
import com.ecom.domain.User;
import com.ecom.domain.enumeration.PriceType;
import com.ecom.repository.ProductPriceRepository;
import com.ecom.repository.search.ProductPriceSearchRepository;
import com.ecom.service.criteria.ProductPriceCriteria;
import com.ecom.service.dto.ProductPriceDTO;
import com.ecom.service.mapper.ProductPriceMapper;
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
 * Integration tests for the {@link ProductPriceResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ProductPriceResourceIT {

    private static final BigDecimal DEFAULT_BASE_PRICE = new BigDecimal(0);
    private static final BigDecimal UPDATED_BASE_PRICE = new BigDecimal(1);
    private static final BigDecimal SMALLER_BASE_PRICE = new BigDecimal(0 - 1);

    private static final BigDecimal DEFAULT_SALE_PRICE = new BigDecimal(0);
    private static final BigDecimal UPDATED_SALE_PRICE = new BigDecimal(1);
    private static final BigDecimal SMALLER_SALE_PRICE = new BigDecimal(0 - 1);

    private static final String DEFAULT_CURRENCY = "AAA";
    private static final String UPDATED_CURRENCY = "BBB";

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final Instant DEFAULT_START_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_START_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_END_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_END_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final PriceType DEFAULT_PRICE_TYPE = PriceType.REGULAR;
    private static final PriceType UPDATED_PRICE_TYPE = PriceType.WHOLESALE;

    private static final Integer DEFAULT_MINIMUM_QUANTITY = 1;
    private static final Integer UPDATED_MINIMUM_QUANTITY = 2;
    private static final Integer SMALLER_MINIMUM_QUANTITY = 1 - 1;

    private static final Integer DEFAULT_MAXIMUM_QUANTITY = 1;
    private static final Integer UPDATED_MAXIMUM_QUANTITY = 2;
    private static final Integer SMALLER_MAXIMUM_QUANTITY = 1 - 1;

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_MODIFIED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_MODIFIED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/product-prices";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/product-prices";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ProductPriceRepository productPriceRepository;

    @Autowired
    private ProductPriceMapper productPriceMapper;

    @Autowired
    private ProductPriceSearchRepository productPriceSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restProductPriceMockMvc;

    private ProductPrice productPrice;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ProductPrice createEntity(EntityManager em) {
        ProductPrice productPrice = new ProductPrice()
            .basePrice(DEFAULT_BASE_PRICE)
            .salePrice(DEFAULT_SALE_PRICE)
            .currency(DEFAULT_CURRENCY)
            .isActive(DEFAULT_IS_ACTIVE)
            .startDate(DEFAULT_START_DATE)
            .endDate(DEFAULT_END_DATE)
            .priceType(DEFAULT_PRICE_TYPE)
            .minimumQuantity(DEFAULT_MINIMUM_QUANTITY)
            .maximumQuantity(DEFAULT_MAXIMUM_QUANTITY)
            .createdDate(DEFAULT_CREATED_DATE)
            .modifiedDate(DEFAULT_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        productPrice.setCreatedBy(user);
        return productPrice;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ProductPrice createUpdatedEntity(EntityManager em) {
        ProductPrice productPrice = new ProductPrice()
            .basePrice(UPDATED_BASE_PRICE)
            .salePrice(UPDATED_SALE_PRICE)
            .currency(UPDATED_CURRENCY)
            .isActive(UPDATED_IS_ACTIVE)
            .startDate(UPDATED_START_DATE)
            .endDate(UPDATED_END_DATE)
            .priceType(UPDATED_PRICE_TYPE)
            .minimumQuantity(UPDATED_MINIMUM_QUANTITY)
            .maximumQuantity(UPDATED_MAXIMUM_QUANTITY)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        productPrice.setCreatedBy(user);
        return productPrice;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        productPriceSearchRepository.deleteAll();
        assertThat(productPriceSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        productPrice = createEntity(em);
    }

    @Test
    @Transactional
    void createProductPrice() throws Exception {
        int databaseSizeBeforeCreate = productPriceRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productPriceSearchRepository.findAll());
        // Create the ProductPrice
        ProductPriceDTO productPriceDTO = productPriceMapper.toDto(productPrice);
        restProductPriceMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(productPriceDTO))
            )
            .andExpect(status().isCreated());

        // Validate the ProductPrice in the database
        List<ProductPrice> productPriceList = productPriceRepository.findAll();
        assertThat(productPriceList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(productPriceSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        ProductPrice testProductPrice = productPriceList.get(productPriceList.size() - 1);
        assertThat(testProductPrice.getBasePrice()).isEqualByComparingTo(DEFAULT_BASE_PRICE);
        assertThat(testProductPrice.getSalePrice()).isEqualByComparingTo(DEFAULT_SALE_PRICE);
        assertThat(testProductPrice.getCurrency()).isEqualTo(DEFAULT_CURRENCY);
        assertThat(testProductPrice.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testProductPrice.getStartDate()).isEqualTo(DEFAULT_START_DATE);
        assertThat(testProductPrice.getEndDate()).isEqualTo(DEFAULT_END_DATE);
        assertThat(testProductPrice.getPriceType()).isEqualTo(DEFAULT_PRICE_TYPE);
        assertThat(testProductPrice.getMinimumQuantity()).isEqualTo(DEFAULT_MINIMUM_QUANTITY);
        assertThat(testProductPrice.getMaximumQuantity()).isEqualTo(DEFAULT_MAXIMUM_QUANTITY);
        assertThat(testProductPrice.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testProductPrice.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void createProductPriceWithExistingId() throws Exception {
        // Create the ProductPrice with an existing ID
        productPrice.setId(1L);
        ProductPriceDTO productPriceDTO = productPriceMapper.toDto(productPrice);

        int databaseSizeBeforeCreate = productPriceRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productPriceSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restProductPriceMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(productPriceDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductPrice in the database
        List<ProductPrice> productPriceList = productPriceRepository.findAll();
        assertThat(productPriceList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productPriceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkBasePriceIsRequired() throws Exception {
        int databaseSizeBeforeTest = productPriceRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productPriceSearchRepository.findAll());
        // set the field null
        productPrice.setBasePrice(null);

        // Create the ProductPrice, which fails.
        ProductPriceDTO productPriceDTO = productPriceMapper.toDto(productPrice);

        restProductPriceMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(productPriceDTO))
            )
            .andExpect(status().isBadRequest());

        List<ProductPrice> productPriceList = productPriceRepository.findAll();
        assertThat(productPriceList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productPriceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCurrencyIsRequired() throws Exception {
        int databaseSizeBeforeTest = productPriceRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productPriceSearchRepository.findAll());
        // set the field null
        productPrice.setCurrency(null);

        // Create the ProductPrice, which fails.
        ProductPriceDTO productPriceDTO = productPriceMapper.toDto(productPrice);

        restProductPriceMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(productPriceDTO))
            )
            .andExpect(status().isBadRequest());

        List<ProductPrice> productPriceList = productPriceRepository.findAll();
        assertThat(productPriceList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productPriceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = productPriceRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productPriceSearchRepository.findAll());
        // set the field null
        productPrice.setIsActive(null);

        // Create the ProductPrice, which fails.
        ProductPriceDTO productPriceDTO = productPriceMapper.toDto(productPrice);

        restProductPriceMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(productPriceDTO))
            )
            .andExpect(status().isBadRequest());

        List<ProductPrice> productPriceList = productPriceRepository.findAll();
        assertThat(productPriceList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productPriceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkPriceTypeIsRequired() throws Exception {
        int databaseSizeBeforeTest = productPriceRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productPriceSearchRepository.findAll());
        // set the field null
        productPrice.setPriceType(null);

        // Create the ProductPrice, which fails.
        ProductPriceDTO productPriceDTO = productPriceMapper.toDto(productPrice);

        restProductPriceMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(productPriceDTO))
            )
            .andExpect(status().isBadRequest());

        List<ProductPrice> productPriceList = productPriceRepository.findAll();
        assertThat(productPriceList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productPriceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = productPriceRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productPriceSearchRepository.findAll());
        // set the field null
        productPrice.setCreatedDate(null);

        // Create the ProductPrice, which fails.
        ProductPriceDTO productPriceDTO = productPriceMapper.toDto(productPrice);

        restProductPriceMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(productPriceDTO))
            )
            .andExpect(status().isBadRequest());

        List<ProductPrice> productPriceList = productPriceRepository.findAll();
        assertThat(productPriceList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productPriceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllProductPrices() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList
        restProductPriceMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(productPrice.getId().intValue())))
            .andExpect(jsonPath("$.[*].basePrice").value(hasItem(sameNumber(DEFAULT_BASE_PRICE))))
            .andExpect(jsonPath("$.[*].salePrice").value(hasItem(sameNumber(DEFAULT_SALE_PRICE))))
            .andExpect(jsonPath("$.[*].currency").value(hasItem(DEFAULT_CURRENCY)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].startDate").value(hasItem(DEFAULT_START_DATE.toString())))
            .andExpect(jsonPath("$.[*].endDate").value(hasItem(DEFAULT_END_DATE.toString())))
            .andExpect(jsonPath("$.[*].priceType").value(hasItem(DEFAULT_PRICE_TYPE.toString())))
            .andExpect(jsonPath("$.[*].minimumQuantity").value(hasItem(DEFAULT_MINIMUM_QUANTITY)))
            .andExpect(jsonPath("$.[*].maximumQuantity").value(hasItem(DEFAULT_MAXIMUM_QUANTITY)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }

    @Test
    @Transactional
    void getProductPrice() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get the productPrice
        restProductPriceMockMvc
            .perform(get(ENTITY_API_URL_ID, productPrice.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(productPrice.getId().intValue()))
            .andExpect(jsonPath("$.basePrice").value(sameNumber(DEFAULT_BASE_PRICE)))
            .andExpect(jsonPath("$.salePrice").value(sameNumber(DEFAULT_SALE_PRICE)))
            .andExpect(jsonPath("$.currency").value(DEFAULT_CURRENCY))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.startDate").value(DEFAULT_START_DATE.toString()))
            .andExpect(jsonPath("$.endDate").value(DEFAULT_END_DATE.toString()))
            .andExpect(jsonPath("$.priceType").value(DEFAULT_PRICE_TYPE.toString()))
            .andExpect(jsonPath("$.minimumQuantity").value(DEFAULT_MINIMUM_QUANTITY))
            .andExpect(jsonPath("$.maximumQuantity").value(DEFAULT_MAXIMUM_QUANTITY))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.modifiedDate").value(DEFAULT_MODIFIED_DATE.toString()));
    }

    @Test
    @Transactional
    void getProductPricesByIdFiltering() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        Long id = productPrice.getId();

        defaultProductPriceShouldBeFound("id.equals=" + id);
        defaultProductPriceShouldNotBeFound("id.notEquals=" + id);

        defaultProductPriceShouldBeFound("id.greaterThanOrEqual=" + id);
        defaultProductPriceShouldNotBeFound("id.greaterThan=" + id);

        defaultProductPriceShouldBeFound("id.lessThanOrEqual=" + id);
        defaultProductPriceShouldNotBeFound("id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllProductPricesByBasePriceIsEqualToSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where basePrice equals to DEFAULT_BASE_PRICE
        defaultProductPriceShouldBeFound("basePrice.equals=" + DEFAULT_BASE_PRICE);

        // Get all the productPriceList where basePrice equals to UPDATED_BASE_PRICE
        defaultProductPriceShouldNotBeFound("basePrice.equals=" + UPDATED_BASE_PRICE);
    }

    @Test
    @Transactional
    void getAllProductPricesByBasePriceIsInShouldWork() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where basePrice in DEFAULT_BASE_PRICE or UPDATED_BASE_PRICE
        defaultProductPriceShouldBeFound("basePrice.in=" + DEFAULT_BASE_PRICE + "," + UPDATED_BASE_PRICE);

        // Get all the productPriceList where basePrice equals to UPDATED_BASE_PRICE
        defaultProductPriceShouldNotBeFound("basePrice.in=" + UPDATED_BASE_PRICE);
    }

    @Test
    @Transactional
    void getAllProductPricesByBasePriceIsNullOrNotNull() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where basePrice is not null
        defaultProductPriceShouldBeFound("basePrice.specified=true");

        // Get all the productPriceList where basePrice is null
        defaultProductPriceShouldNotBeFound("basePrice.specified=false");
    }

    @Test
    @Transactional
    void getAllProductPricesByBasePriceIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where basePrice is greater than or equal to DEFAULT_BASE_PRICE
        defaultProductPriceShouldBeFound("basePrice.greaterThanOrEqual=" + DEFAULT_BASE_PRICE);

        // Get all the productPriceList where basePrice is greater than or equal to UPDATED_BASE_PRICE
        defaultProductPriceShouldNotBeFound("basePrice.greaterThanOrEqual=" + UPDATED_BASE_PRICE);
    }

    @Test
    @Transactional
    void getAllProductPricesByBasePriceIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where basePrice is less than or equal to DEFAULT_BASE_PRICE
        defaultProductPriceShouldBeFound("basePrice.lessThanOrEqual=" + DEFAULT_BASE_PRICE);

        // Get all the productPriceList where basePrice is less than or equal to SMALLER_BASE_PRICE
        defaultProductPriceShouldNotBeFound("basePrice.lessThanOrEqual=" + SMALLER_BASE_PRICE);
    }

    @Test
    @Transactional
    void getAllProductPricesByBasePriceIsLessThanSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where basePrice is less than DEFAULT_BASE_PRICE
        defaultProductPriceShouldNotBeFound("basePrice.lessThan=" + DEFAULT_BASE_PRICE);

        // Get all the productPriceList where basePrice is less than UPDATED_BASE_PRICE
        defaultProductPriceShouldBeFound("basePrice.lessThan=" + UPDATED_BASE_PRICE);
    }

    @Test
    @Transactional
    void getAllProductPricesByBasePriceIsGreaterThanSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where basePrice is greater than DEFAULT_BASE_PRICE
        defaultProductPriceShouldNotBeFound("basePrice.greaterThan=" + DEFAULT_BASE_PRICE);

        // Get all the productPriceList where basePrice is greater than SMALLER_BASE_PRICE
        defaultProductPriceShouldBeFound("basePrice.greaterThan=" + SMALLER_BASE_PRICE);
    }

    @Test
    @Transactional
    void getAllProductPricesBySalePriceIsEqualToSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where salePrice equals to DEFAULT_SALE_PRICE
        defaultProductPriceShouldBeFound("salePrice.equals=" + DEFAULT_SALE_PRICE);

        // Get all the productPriceList where salePrice equals to UPDATED_SALE_PRICE
        defaultProductPriceShouldNotBeFound("salePrice.equals=" + UPDATED_SALE_PRICE);
    }

    @Test
    @Transactional
    void getAllProductPricesBySalePriceIsInShouldWork() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where salePrice in DEFAULT_SALE_PRICE or UPDATED_SALE_PRICE
        defaultProductPriceShouldBeFound("salePrice.in=" + DEFAULT_SALE_PRICE + "," + UPDATED_SALE_PRICE);

        // Get all the productPriceList where salePrice equals to UPDATED_SALE_PRICE
        defaultProductPriceShouldNotBeFound("salePrice.in=" + UPDATED_SALE_PRICE);
    }

    @Test
    @Transactional
    void getAllProductPricesBySalePriceIsNullOrNotNull() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where salePrice is not null
        defaultProductPriceShouldBeFound("salePrice.specified=true");

        // Get all the productPriceList where salePrice is null
        defaultProductPriceShouldNotBeFound("salePrice.specified=false");
    }

    @Test
    @Transactional
    void getAllProductPricesBySalePriceIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where salePrice is greater than or equal to DEFAULT_SALE_PRICE
        defaultProductPriceShouldBeFound("salePrice.greaterThanOrEqual=" + DEFAULT_SALE_PRICE);

        // Get all the productPriceList where salePrice is greater than or equal to UPDATED_SALE_PRICE
        defaultProductPriceShouldNotBeFound("salePrice.greaterThanOrEqual=" + UPDATED_SALE_PRICE);
    }

    @Test
    @Transactional
    void getAllProductPricesBySalePriceIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where salePrice is less than or equal to DEFAULT_SALE_PRICE
        defaultProductPriceShouldBeFound("salePrice.lessThanOrEqual=" + DEFAULT_SALE_PRICE);

        // Get all the productPriceList where salePrice is less than or equal to SMALLER_SALE_PRICE
        defaultProductPriceShouldNotBeFound("salePrice.lessThanOrEqual=" + SMALLER_SALE_PRICE);
    }

    @Test
    @Transactional
    void getAllProductPricesBySalePriceIsLessThanSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where salePrice is less than DEFAULT_SALE_PRICE
        defaultProductPriceShouldNotBeFound("salePrice.lessThan=" + DEFAULT_SALE_PRICE);

        // Get all the productPriceList where salePrice is less than UPDATED_SALE_PRICE
        defaultProductPriceShouldBeFound("salePrice.lessThan=" + UPDATED_SALE_PRICE);
    }

    @Test
    @Transactional
    void getAllProductPricesBySalePriceIsGreaterThanSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where salePrice is greater than DEFAULT_SALE_PRICE
        defaultProductPriceShouldNotBeFound("salePrice.greaterThan=" + DEFAULT_SALE_PRICE);

        // Get all the productPriceList where salePrice is greater than SMALLER_SALE_PRICE
        defaultProductPriceShouldBeFound("salePrice.greaterThan=" + SMALLER_SALE_PRICE);
    }

    @Test
    @Transactional
    void getAllProductPricesByCurrencyIsEqualToSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where currency equals to DEFAULT_CURRENCY
        defaultProductPriceShouldBeFound("currency.equals=" + DEFAULT_CURRENCY);

        // Get all the productPriceList where currency equals to UPDATED_CURRENCY
        defaultProductPriceShouldNotBeFound("currency.equals=" + UPDATED_CURRENCY);
    }

    @Test
    @Transactional
    void getAllProductPricesByCurrencyIsInShouldWork() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where currency in DEFAULT_CURRENCY or UPDATED_CURRENCY
        defaultProductPriceShouldBeFound("currency.in=" + DEFAULT_CURRENCY + "," + UPDATED_CURRENCY);

        // Get all the productPriceList where currency equals to UPDATED_CURRENCY
        defaultProductPriceShouldNotBeFound("currency.in=" + UPDATED_CURRENCY);
    }

    @Test
    @Transactional
    void getAllProductPricesByCurrencyIsNullOrNotNull() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where currency is not null
        defaultProductPriceShouldBeFound("currency.specified=true");

        // Get all the productPriceList where currency is null
        defaultProductPriceShouldNotBeFound("currency.specified=false");
    }

    @Test
    @Transactional
    void getAllProductPricesByCurrencyContainsSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where currency contains DEFAULT_CURRENCY
        defaultProductPriceShouldBeFound("currency.contains=" + DEFAULT_CURRENCY);

        // Get all the productPriceList where currency contains UPDATED_CURRENCY
        defaultProductPriceShouldNotBeFound("currency.contains=" + UPDATED_CURRENCY);
    }

    @Test
    @Transactional
    void getAllProductPricesByCurrencyNotContainsSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where currency does not contain DEFAULT_CURRENCY
        defaultProductPriceShouldNotBeFound("currency.doesNotContain=" + DEFAULT_CURRENCY);

        // Get all the productPriceList where currency does not contain UPDATED_CURRENCY
        defaultProductPriceShouldBeFound("currency.doesNotContain=" + UPDATED_CURRENCY);
    }

    @Test
    @Transactional
    void getAllProductPricesByIsActiveIsEqualToSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where isActive equals to DEFAULT_IS_ACTIVE
        defaultProductPriceShouldBeFound("isActive.equals=" + DEFAULT_IS_ACTIVE);

        // Get all the productPriceList where isActive equals to UPDATED_IS_ACTIVE
        defaultProductPriceShouldNotBeFound("isActive.equals=" + UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void getAllProductPricesByIsActiveIsInShouldWork() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where isActive in DEFAULT_IS_ACTIVE or UPDATED_IS_ACTIVE
        defaultProductPriceShouldBeFound("isActive.in=" + DEFAULT_IS_ACTIVE + "," + UPDATED_IS_ACTIVE);

        // Get all the productPriceList where isActive equals to UPDATED_IS_ACTIVE
        defaultProductPriceShouldNotBeFound("isActive.in=" + UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void getAllProductPricesByIsActiveIsNullOrNotNull() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where isActive is not null
        defaultProductPriceShouldBeFound("isActive.specified=true");

        // Get all the productPriceList where isActive is null
        defaultProductPriceShouldNotBeFound("isActive.specified=false");
    }

    @Test
    @Transactional
    void getAllProductPricesByStartDateIsEqualToSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where startDate equals to DEFAULT_START_DATE
        defaultProductPriceShouldBeFound("startDate.equals=" + DEFAULT_START_DATE);

        // Get all the productPriceList where startDate equals to UPDATED_START_DATE
        defaultProductPriceShouldNotBeFound("startDate.equals=" + UPDATED_START_DATE);
    }

    @Test
    @Transactional
    void getAllProductPricesByStartDateIsInShouldWork() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where startDate in DEFAULT_START_DATE or UPDATED_START_DATE
        defaultProductPriceShouldBeFound("startDate.in=" + DEFAULT_START_DATE + "," + UPDATED_START_DATE);

        // Get all the productPriceList where startDate equals to UPDATED_START_DATE
        defaultProductPriceShouldNotBeFound("startDate.in=" + UPDATED_START_DATE);
    }

    @Test
    @Transactional
    void getAllProductPricesByStartDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where startDate is not null
        defaultProductPriceShouldBeFound("startDate.specified=true");

        // Get all the productPriceList where startDate is null
        defaultProductPriceShouldNotBeFound("startDate.specified=false");
    }

    @Test
    @Transactional
    void getAllProductPricesByEndDateIsEqualToSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where endDate equals to DEFAULT_END_DATE
        defaultProductPriceShouldBeFound("endDate.equals=" + DEFAULT_END_DATE);

        // Get all the productPriceList where endDate equals to UPDATED_END_DATE
        defaultProductPriceShouldNotBeFound("endDate.equals=" + UPDATED_END_DATE);
    }

    @Test
    @Transactional
    void getAllProductPricesByEndDateIsInShouldWork() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where endDate in DEFAULT_END_DATE or UPDATED_END_DATE
        defaultProductPriceShouldBeFound("endDate.in=" + DEFAULT_END_DATE + "," + UPDATED_END_DATE);

        // Get all the productPriceList where endDate equals to UPDATED_END_DATE
        defaultProductPriceShouldNotBeFound("endDate.in=" + UPDATED_END_DATE);
    }

    @Test
    @Transactional
    void getAllProductPricesByEndDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where endDate is not null
        defaultProductPriceShouldBeFound("endDate.specified=true");

        // Get all the productPriceList where endDate is null
        defaultProductPriceShouldNotBeFound("endDate.specified=false");
    }

    @Test
    @Transactional
    void getAllProductPricesByPriceTypeIsEqualToSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where priceType equals to DEFAULT_PRICE_TYPE
        defaultProductPriceShouldBeFound("priceType.equals=" + DEFAULT_PRICE_TYPE);

        // Get all the productPriceList where priceType equals to UPDATED_PRICE_TYPE
        defaultProductPriceShouldNotBeFound("priceType.equals=" + UPDATED_PRICE_TYPE);
    }

    @Test
    @Transactional
    void getAllProductPricesByPriceTypeIsInShouldWork() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where priceType in DEFAULT_PRICE_TYPE or UPDATED_PRICE_TYPE
        defaultProductPriceShouldBeFound("priceType.in=" + DEFAULT_PRICE_TYPE + "," + UPDATED_PRICE_TYPE);

        // Get all the productPriceList where priceType equals to UPDATED_PRICE_TYPE
        defaultProductPriceShouldNotBeFound("priceType.in=" + UPDATED_PRICE_TYPE);
    }

    @Test
    @Transactional
    void getAllProductPricesByPriceTypeIsNullOrNotNull() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where priceType is not null
        defaultProductPriceShouldBeFound("priceType.specified=true");

        // Get all the productPriceList where priceType is null
        defaultProductPriceShouldNotBeFound("priceType.specified=false");
    }

    @Test
    @Transactional
    void getAllProductPricesByMinimumQuantityIsEqualToSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where minimumQuantity equals to DEFAULT_MINIMUM_QUANTITY
        defaultProductPriceShouldBeFound("minimumQuantity.equals=" + DEFAULT_MINIMUM_QUANTITY);

        // Get all the productPriceList where minimumQuantity equals to UPDATED_MINIMUM_QUANTITY
        defaultProductPriceShouldNotBeFound("minimumQuantity.equals=" + UPDATED_MINIMUM_QUANTITY);
    }

    @Test
    @Transactional
    void getAllProductPricesByMinimumQuantityIsInShouldWork() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where minimumQuantity in DEFAULT_MINIMUM_QUANTITY or UPDATED_MINIMUM_QUANTITY
        defaultProductPriceShouldBeFound("minimumQuantity.in=" + DEFAULT_MINIMUM_QUANTITY + "," + UPDATED_MINIMUM_QUANTITY);

        // Get all the productPriceList where minimumQuantity equals to UPDATED_MINIMUM_QUANTITY
        defaultProductPriceShouldNotBeFound("minimumQuantity.in=" + UPDATED_MINIMUM_QUANTITY);
    }

    @Test
    @Transactional
    void getAllProductPricesByMinimumQuantityIsNullOrNotNull() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where minimumQuantity is not null
        defaultProductPriceShouldBeFound("minimumQuantity.specified=true");

        // Get all the productPriceList where minimumQuantity is null
        defaultProductPriceShouldNotBeFound("minimumQuantity.specified=false");
    }

    @Test
    @Transactional
    void getAllProductPricesByMinimumQuantityIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where minimumQuantity is greater than or equal to DEFAULT_MINIMUM_QUANTITY
        defaultProductPriceShouldBeFound("minimumQuantity.greaterThanOrEqual=" + DEFAULT_MINIMUM_QUANTITY);

        // Get all the productPriceList where minimumQuantity is greater than or equal to UPDATED_MINIMUM_QUANTITY
        defaultProductPriceShouldNotBeFound("minimumQuantity.greaterThanOrEqual=" + UPDATED_MINIMUM_QUANTITY);
    }

    @Test
    @Transactional
    void getAllProductPricesByMinimumQuantityIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where minimumQuantity is less than or equal to DEFAULT_MINIMUM_QUANTITY
        defaultProductPriceShouldBeFound("minimumQuantity.lessThanOrEqual=" + DEFAULT_MINIMUM_QUANTITY);

        // Get all the productPriceList where minimumQuantity is less than or equal to SMALLER_MINIMUM_QUANTITY
        defaultProductPriceShouldNotBeFound("minimumQuantity.lessThanOrEqual=" + SMALLER_MINIMUM_QUANTITY);
    }

    @Test
    @Transactional
    void getAllProductPricesByMinimumQuantityIsLessThanSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where minimumQuantity is less than DEFAULT_MINIMUM_QUANTITY
        defaultProductPriceShouldNotBeFound("minimumQuantity.lessThan=" + DEFAULT_MINIMUM_QUANTITY);

        // Get all the productPriceList where minimumQuantity is less than UPDATED_MINIMUM_QUANTITY
        defaultProductPriceShouldBeFound("minimumQuantity.lessThan=" + UPDATED_MINIMUM_QUANTITY);
    }

    @Test
    @Transactional
    void getAllProductPricesByMinimumQuantityIsGreaterThanSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where minimumQuantity is greater than DEFAULT_MINIMUM_QUANTITY
        defaultProductPriceShouldNotBeFound("minimumQuantity.greaterThan=" + DEFAULT_MINIMUM_QUANTITY);

        // Get all the productPriceList where minimumQuantity is greater than SMALLER_MINIMUM_QUANTITY
        defaultProductPriceShouldBeFound("minimumQuantity.greaterThan=" + SMALLER_MINIMUM_QUANTITY);
    }

    @Test
    @Transactional
    void getAllProductPricesByMaximumQuantityIsEqualToSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where maximumQuantity equals to DEFAULT_MAXIMUM_QUANTITY
        defaultProductPriceShouldBeFound("maximumQuantity.equals=" + DEFAULT_MAXIMUM_QUANTITY);

        // Get all the productPriceList where maximumQuantity equals to UPDATED_MAXIMUM_QUANTITY
        defaultProductPriceShouldNotBeFound("maximumQuantity.equals=" + UPDATED_MAXIMUM_QUANTITY);
    }

    @Test
    @Transactional
    void getAllProductPricesByMaximumQuantityIsInShouldWork() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where maximumQuantity in DEFAULT_MAXIMUM_QUANTITY or UPDATED_MAXIMUM_QUANTITY
        defaultProductPriceShouldBeFound("maximumQuantity.in=" + DEFAULT_MAXIMUM_QUANTITY + "," + UPDATED_MAXIMUM_QUANTITY);

        // Get all the productPriceList where maximumQuantity equals to UPDATED_MAXIMUM_QUANTITY
        defaultProductPriceShouldNotBeFound("maximumQuantity.in=" + UPDATED_MAXIMUM_QUANTITY);
    }

    @Test
    @Transactional
    void getAllProductPricesByMaximumQuantityIsNullOrNotNull() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where maximumQuantity is not null
        defaultProductPriceShouldBeFound("maximumQuantity.specified=true");

        // Get all the productPriceList where maximumQuantity is null
        defaultProductPriceShouldNotBeFound("maximumQuantity.specified=false");
    }

    @Test
    @Transactional
    void getAllProductPricesByMaximumQuantityIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where maximumQuantity is greater than or equal to DEFAULT_MAXIMUM_QUANTITY
        defaultProductPriceShouldBeFound("maximumQuantity.greaterThanOrEqual=" + DEFAULT_MAXIMUM_QUANTITY);

        // Get all the productPriceList where maximumQuantity is greater than or equal to UPDATED_MAXIMUM_QUANTITY
        defaultProductPriceShouldNotBeFound("maximumQuantity.greaterThanOrEqual=" + UPDATED_MAXIMUM_QUANTITY);
    }

    @Test
    @Transactional
    void getAllProductPricesByMaximumQuantityIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where maximumQuantity is less than or equal to DEFAULT_MAXIMUM_QUANTITY
        defaultProductPriceShouldBeFound("maximumQuantity.lessThanOrEqual=" + DEFAULT_MAXIMUM_QUANTITY);

        // Get all the productPriceList where maximumQuantity is less than or equal to SMALLER_MAXIMUM_QUANTITY
        defaultProductPriceShouldNotBeFound("maximumQuantity.lessThanOrEqual=" + SMALLER_MAXIMUM_QUANTITY);
    }

    @Test
    @Transactional
    void getAllProductPricesByMaximumQuantityIsLessThanSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where maximumQuantity is less than DEFAULT_MAXIMUM_QUANTITY
        defaultProductPriceShouldNotBeFound("maximumQuantity.lessThan=" + DEFAULT_MAXIMUM_QUANTITY);

        // Get all the productPriceList where maximumQuantity is less than UPDATED_MAXIMUM_QUANTITY
        defaultProductPriceShouldBeFound("maximumQuantity.lessThan=" + UPDATED_MAXIMUM_QUANTITY);
    }

    @Test
    @Transactional
    void getAllProductPricesByMaximumQuantityIsGreaterThanSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where maximumQuantity is greater than DEFAULT_MAXIMUM_QUANTITY
        defaultProductPriceShouldNotBeFound("maximumQuantity.greaterThan=" + DEFAULT_MAXIMUM_QUANTITY);

        // Get all the productPriceList where maximumQuantity is greater than SMALLER_MAXIMUM_QUANTITY
        defaultProductPriceShouldBeFound("maximumQuantity.greaterThan=" + SMALLER_MAXIMUM_QUANTITY);
    }

    @Test
    @Transactional
    void getAllProductPricesByCreatedDateIsEqualToSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where createdDate equals to DEFAULT_CREATED_DATE
        defaultProductPriceShouldBeFound("createdDate.equals=" + DEFAULT_CREATED_DATE);

        // Get all the productPriceList where createdDate equals to UPDATED_CREATED_DATE
        defaultProductPriceShouldNotBeFound("createdDate.equals=" + UPDATED_CREATED_DATE);
    }

    @Test
    @Transactional
    void getAllProductPricesByCreatedDateIsInShouldWork() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where createdDate in DEFAULT_CREATED_DATE or UPDATED_CREATED_DATE
        defaultProductPriceShouldBeFound("createdDate.in=" + DEFAULT_CREATED_DATE + "," + UPDATED_CREATED_DATE);

        // Get all the productPriceList where createdDate equals to UPDATED_CREATED_DATE
        defaultProductPriceShouldNotBeFound("createdDate.in=" + UPDATED_CREATED_DATE);
    }

    @Test
    @Transactional
    void getAllProductPricesByCreatedDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where createdDate is not null
        defaultProductPriceShouldBeFound("createdDate.specified=true");

        // Get all the productPriceList where createdDate is null
        defaultProductPriceShouldNotBeFound("createdDate.specified=false");
    }

    @Test
    @Transactional
    void getAllProductPricesByModifiedDateIsEqualToSomething() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where modifiedDate equals to DEFAULT_MODIFIED_DATE
        defaultProductPriceShouldBeFound("modifiedDate.equals=" + DEFAULT_MODIFIED_DATE);

        // Get all the productPriceList where modifiedDate equals to UPDATED_MODIFIED_DATE
        defaultProductPriceShouldNotBeFound("modifiedDate.equals=" + UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void getAllProductPricesByModifiedDateIsInShouldWork() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where modifiedDate in DEFAULT_MODIFIED_DATE or UPDATED_MODIFIED_DATE
        defaultProductPriceShouldBeFound("modifiedDate.in=" + DEFAULT_MODIFIED_DATE + "," + UPDATED_MODIFIED_DATE);

        // Get all the productPriceList where modifiedDate equals to UPDATED_MODIFIED_DATE
        defaultProductPriceShouldNotBeFound("modifiedDate.in=" + UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void getAllProductPricesByModifiedDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        // Get all the productPriceList where modifiedDate is not null
        defaultProductPriceShouldBeFound("modifiedDate.specified=true");

        // Get all the productPriceList where modifiedDate is null
        defaultProductPriceShouldNotBeFound("modifiedDate.specified=false");
    }

    @Test
    @Transactional
    void getAllProductPricesByVariantIsEqualToSomething() throws Exception {
        ProductVariant variant;
        if (TestUtil.findAll(em, ProductVariant.class).isEmpty()) {
            productPriceRepository.saveAndFlush(productPrice);
            variant = ProductVariantResourceIT.createEntity(em);
        } else {
            variant = TestUtil.findAll(em, ProductVariant.class).get(0);
        }
        em.persist(variant);
        em.flush();
        productPrice.setVariant(variant);
        productPriceRepository.saveAndFlush(productPrice);
        Long variantId = variant.getId();

        // Get all the productPriceList where variant equals to variantId
        defaultProductPriceShouldBeFound("variantId.equals=" + variantId);

        // Get all the productPriceList where variant equals to (variantId + 1)
        defaultProductPriceShouldNotBeFound("variantId.equals=" + (variantId + 1));
    }

    @Test
    @Transactional
    void getAllProductPricesByCreatedByIsEqualToSomething() throws Exception {
        User createdBy;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            productPriceRepository.saveAndFlush(productPrice);
            createdBy = UserResourceIT.createEntity(em);
        } else {
            createdBy = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(createdBy);
        em.flush();
        productPrice.setCreatedBy(createdBy);
        productPriceRepository.saveAndFlush(productPrice);
        Long createdById = createdBy.getId();

        // Get all the productPriceList where createdBy equals to createdById
        defaultProductPriceShouldBeFound("createdById.equals=" + createdById);

        // Get all the productPriceList where createdBy equals to (createdById + 1)
        defaultProductPriceShouldNotBeFound("createdById.equals=" + (createdById + 1));
    }

    @Test
    @Transactional
    void getAllProductPricesByModifiedByIsEqualToSomething() throws Exception {
        User modifiedBy;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            productPriceRepository.saveAndFlush(productPrice);
            modifiedBy = UserResourceIT.createEntity(em);
        } else {
            modifiedBy = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(modifiedBy);
        em.flush();
        productPrice.setModifiedBy(modifiedBy);
        productPriceRepository.saveAndFlush(productPrice);
        Long modifiedById = modifiedBy.getId();

        // Get all the productPriceList where modifiedBy equals to modifiedById
        defaultProductPriceShouldBeFound("modifiedById.equals=" + modifiedById);

        // Get all the productPriceList where modifiedBy equals to (modifiedById + 1)
        defaultProductPriceShouldNotBeFound("modifiedById.equals=" + (modifiedById + 1));
    }

    @Test
    @Transactional
    void getAllProductPricesByProductIsEqualToSomething() throws Exception {
        Product product;
        if (TestUtil.findAll(em, Product.class).isEmpty()) {
            productPriceRepository.saveAndFlush(productPrice);
            product = ProductResourceIT.createEntity(em);
        } else {
            product = TestUtil.findAll(em, Product.class).get(0);
        }
        em.persist(product);
        em.flush();
        productPrice.setProduct(product);
        productPriceRepository.saveAndFlush(productPrice);
        Long productId = product.getId();

        // Get all the productPriceList where product equals to productId
        defaultProductPriceShouldBeFound("productId.equals=" + productId);

        // Get all the productPriceList where product equals to (productId + 1)
        defaultProductPriceShouldNotBeFound("productId.equals=" + (productId + 1));
    }

    @Test
    @Transactional
    void getAllProductPricesByCountryIsEqualToSomething() throws Exception {
        Country country;
        if (TestUtil.findAll(em, Country.class).isEmpty()) {
            productPriceRepository.saveAndFlush(productPrice);
            country = CountryResourceIT.createEntity(em);
        } else {
            country = TestUtil.findAll(em, Country.class).get(0);
        }
        em.persist(country);
        em.flush();
        productPrice.setCountry(country);
        productPriceRepository.saveAndFlush(productPrice);
        Long countryId = country.getId();

        // Get all the productPriceList where country equals to countryId
        defaultProductPriceShouldBeFound("countryId.equals=" + countryId);

        // Get all the productPriceList where country equals to (countryId + 1)
        defaultProductPriceShouldNotBeFound("countryId.equals=" + (countryId + 1));
    }

    @Test
    @Transactional
    void getAllProductPricesByStateIsEqualToSomething() throws Exception {
        State state;
        if (TestUtil.findAll(em, State.class).isEmpty()) {
            productPriceRepository.saveAndFlush(productPrice);
            state = StateResourceIT.createEntity(em);
        } else {
            state = TestUtil.findAll(em, State.class).get(0);
        }
        em.persist(state);
        em.flush();
        productPrice.setState(state);
        productPriceRepository.saveAndFlush(productPrice);
        Long stateId = state.getId();

        // Get all the productPriceList where state equals to stateId
        defaultProductPriceShouldBeFound("stateId.equals=" + stateId);

        // Get all the productPriceList where state equals to (stateId + 1)
        defaultProductPriceShouldNotBeFound("stateId.equals=" + (stateId + 1));
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultProductPriceShouldBeFound(String filter) throws Exception {
        restProductPriceMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(productPrice.getId().intValue())))
            .andExpect(jsonPath("$.[*].basePrice").value(hasItem(sameNumber(DEFAULT_BASE_PRICE))))
            .andExpect(jsonPath("$.[*].salePrice").value(hasItem(sameNumber(DEFAULT_SALE_PRICE))))
            .andExpect(jsonPath("$.[*].currency").value(hasItem(DEFAULT_CURRENCY)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].startDate").value(hasItem(DEFAULT_START_DATE.toString())))
            .andExpect(jsonPath("$.[*].endDate").value(hasItem(DEFAULT_END_DATE.toString())))
            .andExpect(jsonPath("$.[*].priceType").value(hasItem(DEFAULT_PRICE_TYPE.toString())))
            .andExpect(jsonPath("$.[*].minimumQuantity").value(hasItem(DEFAULT_MINIMUM_QUANTITY)))
            .andExpect(jsonPath("$.[*].maximumQuantity").value(hasItem(DEFAULT_MAXIMUM_QUANTITY)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));

        // Check, that the count call also returns 1
        restProductPriceMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultProductPriceShouldNotBeFound(String filter) throws Exception {
        restProductPriceMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restProductPriceMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingProductPrice() throws Exception {
        // Get the productPrice
        restProductPriceMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingProductPrice() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        int databaseSizeBeforeUpdate = productPriceRepository.findAll().size();
        productPriceSearchRepository.save(productPrice);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productPriceSearchRepository.findAll());

        // Update the productPrice
        ProductPrice updatedProductPrice = productPriceRepository.findById(productPrice.getId()).get();
        // Disconnect from session so that the updates on updatedProductPrice are not directly saved in db
        em.detach(updatedProductPrice);
        updatedProductPrice
            .basePrice(UPDATED_BASE_PRICE)
            .salePrice(UPDATED_SALE_PRICE)
            .currency(UPDATED_CURRENCY)
            .isActive(UPDATED_IS_ACTIVE)
            .startDate(UPDATED_START_DATE)
            .endDate(UPDATED_END_DATE)
            .priceType(UPDATED_PRICE_TYPE)
            .minimumQuantity(UPDATED_MINIMUM_QUANTITY)
            .maximumQuantity(UPDATED_MAXIMUM_QUANTITY)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        ProductPriceDTO productPriceDTO = productPriceMapper.toDto(updatedProductPrice);

        restProductPriceMockMvc
            .perform(
                put(ENTITY_API_URL_ID, productPriceDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productPriceDTO))
            )
            .andExpect(status().isOk());

        // Validate the ProductPrice in the database
        List<ProductPrice> productPriceList = productPriceRepository.findAll();
        assertThat(productPriceList).hasSize(databaseSizeBeforeUpdate);
        ProductPrice testProductPrice = productPriceList.get(productPriceList.size() - 1);
        assertThat(testProductPrice.getBasePrice()).isEqualByComparingTo(UPDATED_BASE_PRICE);
        assertThat(testProductPrice.getSalePrice()).isEqualByComparingTo(UPDATED_SALE_PRICE);
        assertThat(testProductPrice.getCurrency()).isEqualTo(UPDATED_CURRENCY);
        assertThat(testProductPrice.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testProductPrice.getStartDate()).isEqualTo(UPDATED_START_DATE);
        assertThat(testProductPrice.getEndDate()).isEqualTo(UPDATED_END_DATE);
        assertThat(testProductPrice.getPriceType()).isEqualTo(UPDATED_PRICE_TYPE);
        assertThat(testProductPrice.getMinimumQuantity()).isEqualTo(UPDATED_MINIMUM_QUANTITY);
        assertThat(testProductPrice.getMaximumQuantity()).isEqualTo(UPDATED_MAXIMUM_QUANTITY);
        assertThat(testProductPrice.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testProductPrice.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(productPriceSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<ProductPrice> productPriceSearchList = IterableUtils.toList(productPriceSearchRepository.findAll());
                ProductPrice testProductPriceSearch = productPriceSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testProductPriceSearch.getBasePrice()).isEqualByComparingTo(UPDATED_BASE_PRICE);
                assertThat(testProductPriceSearch.getSalePrice()).isEqualByComparingTo(UPDATED_SALE_PRICE);
                assertThat(testProductPriceSearch.getCurrency()).isEqualTo(UPDATED_CURRENCY);
                assertThat(testProductPriceSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testProductPriceSearch.getStartDate()).isEqualTo(UPDATED_START_DATE);
                assertThat(testProductPriceSearch.getEndDate()).isEqualTo(UPDATED_END_DATE);
                assertThat(testProductPriceSearch.getPriceType()).isEqualTo(UPDATED_PRICE_TYPE);
                assertThat(testProductPriceSearch.getMinimumQuantity()).isEqualTo(UPDATED_MINIMUM_QUANTITY);
                assertThat(testProductPriceSearch.getMaximumQuantity()).isEqualTo(UPDATED_MAXIMUM_QUANTITY);
                assertThat(testProductPriceSearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testProductPriceSearch.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
            });
    }

    @Test
    @Transactional
    void putNonExistingProductPrice() throws Exception {
        int databaseSizeBeforeUpdate = productPriceRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productPriceSearchRepository.findAll());
        productPrice.setId(count.incrementAndGet());

        // Create the ProductPrice
        ProductPriceDTO productPriceDTO = productPriceMapper.toDto(productPrice);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restProductPriceMockMvc
            .perform(
                put(ENTITY_API_URL_ID, productPriceDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productPriceDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductPrice in the database
        List<ProductPrice> productPriceList = productPriceRepository.findAll();
        assertThat(productPriceList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productPriceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchProductPrice() throws Exception {
        int databaseSizeBeforeUpdate = productPriceRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productPriceSearchRepository.findAll());
        productPrice.setId(count.incrementAndGet());

        // Create the ProductPrice
        ProductPriceDTO productPriceDTO = productPriceMapper.toDto(productPrice);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductPriceMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productPriceDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductPrice in the database
        List<ProductPrice> productPriceList = productPriceRepository.findAll();
        assertThat(productPriceList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productPriceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamProductPrice() throws Exception {
        int databaseSizeBeforeUpdate = productPriceRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productPriceSearchRepository.findAll());
        productPrice.setId(count.incrementAndGet());

        // Create the ProductPrice
        ProductPriceDTO productPriceDTO = productPriceMapper.toDto(productPrice);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductPriceMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(productPriceDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the ProductPrice in the database
        List<ProductPrice> productPriceList = productPriceRepository.findAll();
        assertThat(productPriceList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productPriceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateProductPriceWithPatch() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        int databaseSizeBeforeUpdate = productPriceRepository.findAll().size();

        // Update the productPrice using partial update
        ProductPrice partialUpdatedProductPrice = new ProductPrice();
        partialUpdatedProductPrice.setId(productPrice.getId());

        partialUpdatedProductPrice
            .salePrice(UPDATED_SALE_PRICE)
            .currency(UPDATED_CURRENCY)
            .priceType(UPDATED_PRICE_TYPE)
            .minimumQuantity(UPDATED_MINIMUM_QUANTITY)
            .maximumQuantity(UPDATED_MAXIMUM_QUANTITY)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restProductPriceMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedProductPrice.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedProductPrice))
            )
            .andExpect(status().isOk());

        // Validate the ProductPrice in the database
        List<ProductPrice> productPriceList = productPriceRepository.findAll();
        assertThat(productPriceList).hasSize(databaseSizeBeforeUpdate);
        ProductPrice testProductPrice = productPriceList.get(productPriceList.size() - 1);
        assertThat(testProductPrice.getBasePrice()).isEqualByComparingTo(DEFAULT_BASE_PRICE);
        assertThat(testProductPrice.getSalePrice()).isEqualByComparingTo(UPDATED_SALE_PRICE);
        assertThat(testProductPrice.getCurrency()).isEqualTo(UPDATED_CURRENCY);
        assertThat(testProductPrice.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testProductPrice.getStartDate()).isEqualTo(DEFAULT_START_DATE);
        assertThat(testProductPrice.getEndDate()).isEqualTo(DEFAULT_END_DATE);
        assertThat(testProductPrice.getPriceType()).isEqualTo(UPDATED_PRICE_TYPE);
        assertThat(testProductPrice.getMinimumQuantity()).isEqualTo(UPDATED_MINIMUM_QUANTITY);
        assertThat(testProductPrice.getMaximumQuantity()).isEqualTo(UPDATED_MAXIMUM_QUANTITY);
        assertThat(testProductPrice.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testProductPrice.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void fullUpdateProductPriceWithPatch() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);

        int databaseSizeBeforeUpdate = productPriceRepository.findAll().size();

        // Update the productPrice using partial update
        ProductPrice partialUpdatedProductPrice = new ProductPrice();
        partialUpdatedProductPrice.setId(productPrice.getId());

        partialUpdatedProductPrice
            .basePrice(UPDATED_BASE_PRICE)
            .salePrice(UPDATED_SALE_PRICE)
            .currency(UPDATED_CURRENCY)
            .isActive(UPDATED_IS_ACTIVE)
            .startDate(UPDATED_START_DATE)
            .endDate(UPDATED_END_DATE)
            .priceType(UPDATED_PRICE_TYPE)
            .minimumQuantity(UPDATED_MINIMUM_QUANTITY)
            .maximumQuantity(UPDATED_MAXIMUM_QUANTITY)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restProductPriceMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedProductPrice.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedProductPrice))
            )
            .andExpect(status().isOk());

        // Validate the ProductPrice in the database
        List<ProductPrice> productPriceList = productPriceRepository.findAll();
        assertThat(productPriceList).hasSize(databaseSizeBeforeUpdate);
        ProductPrice testProductPrice = productPriceList.get(productPriceList.size() - 1);
        assertThat(testProductPrice.getBasePrice()).isEqualByComparingTo(UPDATED_BASE_PRICE);
        assertThat(testProductPrice.getSalePrice()).isEqualByComparingTo(UPDATED_SALE_PRICE);
        assertThat(testProductPrice.getCurrency()).isEqualTo(UPDATED_CURRENCY);
        assertThat(testProductPrice.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testProductPrice.getStartDate()).isEqualTo(UPDATED_START_DATE);
        assertThat(testProductPrice.getEndDate()).isEqualTo(UPDATED_END_DATE);
        assertThat(testProductPrice.getPriceType()).isEqualTo(UPDATED_PRICE_TYPE);
        assertThat(testProductPrice.getMinimumQuantity()).isEqualTo(UPDATED_MINIMUM_QUANTITY);
        assertThat(testProductPrice.getMaximumQuantity()).isEqualTo(UPDATED_MAXIMUM_QUANTITY);
        assertThat(testProductPrice.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testProductPrice.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void patchNonExistingProductPrice() throws Exception {
        int databaseSizeBeforeUpdate = productPriceRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productPriceSearchRepository.findAll());
        productPrice.setId(count.incrementAndGet());

        // Create the ProductPrice
        ProductPriceDTO productPriceDTO = productPriceMapper.toDto(productPrice);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restProductPriceMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, productPriceDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(productPriceDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductPrice in the database
        List<ProductPrice> productPriceList = productPriceRepository.findAll();
        assertThat(productPriceList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productPriceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchProductPrice() throws Exception {
        int databaseSizeBeforeUpdate = productPriceRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productPriceSearchRepository.findAll());
        productPrice.setId(count.incrementAndGet());

        // Create the ProductPrice
        ProductPriceDTO productPriceDTO = productPriceMapper.toDto(productPrice);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductPriceMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(productPriceDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductPrice in the database
        List<ProductPrice> productPriceList = productPriceRepository.findAll();
        assertThat(productPriceList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productPriceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamProductPrice() throws Exception {
        int databaseSizeBeforeUpdate = productPriceRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productPriceSearchRepository.findAll());
        productPrice.setId(count.incrementAndGet());

        // Create the ProductPrice
        ProductPriceDTO productPriceDTO = productPriceMapper.toDto(productPrice);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductPriceMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(productPriceDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the ProductPrice in the database
        List<ProductPrice> productPriceList = productPriceRepository.findAll();
        assertThat(productPriceList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productPriceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteProductPrice() throws Exception {
        // Initialize the database
        productPriceRepository.saveAndFlush(productPrice);
        productPriceRepository.save(productPrice);
        productPriceSearchRepository.save(productPrice);

        int databaseSizeBeforeDelete = productPriceRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productPriceSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the productPrice
        restProductPriceMockMvc
            .perform(delete(ENTITY_API_URL_ID, productPrice.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<ProductPrice> productPriceList = productPriceRepository.findAll();
        assertThat(productPriceList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productPriceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchProductPrice() throws Exception {
        // Initialize the database
        productPrice = productPriceRepository.saveAndFlush(productPrice);
        productPriceSearchRepository.save(productPrice);

        // Search the productPrice
        restProductPriceMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + productPrice.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(productPrice.getId().intValue())))
            .andExpect(jsonPath("$.[*].basePrice").value(hasItem(sameNumber(DEFAULT_BASE_PRICE))))
            .andExpect(jsonPath("$.[*].salePrice").value(hasItem(sameNumber(DEFAULT_SALE_PRICE))))
            .andExpect(jsonPath("$.[*].currency").value(hasItem(DEFAULT_CURRENCY)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].startDate").value(hasItem(DEFAULT_START_DATE.toString())))
            .andExpect(jsonPath("$.[*].endDate").value(hasItem(DEFAULT_END_DATE.toString())))
            .andExpect(jsonPath("$.[*].priceType").value(hasItem(DEFAULT_PRICE_TYPE.toString())))
            .andExpect(jsonPath("$.[*].minimumQuantity").value(hasItem(DEFAULT_MINIMUM_QUANTITY)))
            .andExpect(jsonPath("$.[*].maximumQuantity").value(hasItem(DEFAULT_MAXIMUM_QUANTITY)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }
}
