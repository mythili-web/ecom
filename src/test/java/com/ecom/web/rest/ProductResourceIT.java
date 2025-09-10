package com.ecom.web.rest;

import static com.ecom.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.CartItem;
import com.ecom.domain.Category;
import com.ecom.domain.Inventory;
import com.ecom.domain.Product;
import com.ecom.domain.ProductAttribute;
import com.ecom.domain.ProductAvailability;
import com.ecom.domain.ProductMedia;
import com.ecom.domain.ProductPrice;
import com.ecom.domain.ProductVariant;
import com.ecom.domain.RegionalInventory;
import com.ecom.domain.Review;
import com.ecom.domain.SupportTicket;
import com.ecom.domain.User;
import com.ecom.domain.Vendor;
import com.ecom.domain.WishlistItem;
import com.ecom.domain.enumeration.ProductVisibility;
import com.ecom.domain.enumeration.StockStatus;
import com.ecom.repository.ProductRepository;
import com.ecom.repository.search.ProductSearchRepository;
import com.ecom.service.criteria.ProductCriteria;
import com.ecom.service.dto.ProductDTO;
import com.ecom.service.mapper.ProductMapper;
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
 * Integration tests for the {@link ProductResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ProductResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final String DEFAULT_SHORT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_SHORT_DESCRIPTION = "BBBBBBBBBB";

    private static final String DEFAULT_SKU = "AAAAAAAAAA";
    private static final String UPDATED_SKU = "BBBBBBBBBB";

    private static final String DEFAULT_BARCODE = "AAAAAAAAAA";
    private static final String UPDATED_BARCODE = "BBBBBBBBBB";

    private static final BigDecimal DEFAULT_PRICE = new BigDecimal(0);
    private static final BigDecimal UPDATED_PRICE = new BigDecimal(1);
    private static final BigDecimal SMALLER_PRICE = new BigDecimal(0 - 1);

    private static final BigDecimal DEFAULT_DISCOUNT_PRICE = new BigDecimal(0);
    private static final BigDecimal UPDATED_DISCOUNT_PRICE = new BigDecimal(1);
    private static final BigDecimal SMALLER_DISCOUNT_PRICE = new BigDecimal(0 - 1);

    private static final Double DEFAULT_WEIGHT = 1D;
    private static final Double UPDATED_WEIGHT = 2D;
    private static final Double SMALLER_WEIGHT = 1D - 1D;

    private static final String DEFAULT_DIMENSIONS = "AAAAAAAAAA";
    private static final String UPDATED_DIMENSIONS = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final Boolean DEFAULT_IS_FEATURED = false;
    private static final Boolean UPDATED_IS_FEATURED = true;

    private static final Boolean DEFAULT_IS_DIGITAL = false;
    private static final Boolean UPDATED_IS_DIGITAL = true;

    private static final Boolean DEFAULT_IS_VIRTUAL = false;
    private static final Boolean UPDATED_IS_VIRTUAL = true;

    private static final Boolean DEFAULT_ALLOW_BACKORDER = false;
    private static final Boolean UPDATED_ALLOW_BACKORDER = true;

    private static final Boolean DEFAULT_TRACK_QUANTITY = false;
    private static final Boolean UPDATED_TRACK_QUANTITY = true;

    private static final Integer DEFAULT_MINIMUM_QUANTITY = 0;
    private static final Integer UPDATED_MINIMUM_QUANTITY = 1;
    private static final Integer SMALLER_MINIMUM_QUANTITY = 0 - 1;

    private static final Integer DEFAULT_MAXIMUM_QUANTITY = 1;
    private static final Integer UPDATED_MAXIMUM_QUANTITY = 2;
    private static final Integer SMALLER_MAXIMUM_QUANTITY = 1 - 1;

    private static final StockStatus DEFAULT_STOCK_STATUS = StockStatus.IN_STOCK;
    private static final StockStatus UPDATED_STOCK_STATUS = StockStatus.OUT_OF_STOCK;

    private static final ProductVisibility DEFAULT_VISIBILITY = ProductVisibility.PUBLIC;
    private static final ProductVisibility UPDATED_VISIBILITY = ProductVisibility.PRIVATE;

    private static final String DEFAULT_META_TITLE = "AAAAAAAAAA";
    private static final String UPDATED_META_TITLE = "BBBBBBBBBB";

    private static final String DEFAULT_META_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_META_DESCRIPTION = "BBBBBBBBBB";

    private static final String DEFAULT_META_KEYWORDS = "AAAAAAAAAA";
    private static final String UPDATED_META_KEYWORDS = "BBBBBBBBBB";

    private static final String DEFAULT_TAGS = "AAAAAAAAAA";
    private static final String UPDATED_TAGS = "BBBBBBBBBB";

    private static final Double DEFAULT_AVERAGE_RATING = 0D;
    private static final Double UPDATED_AVERAGE_RATING = 1D;
    private static final Double SMALLER_AVERAGE_RATING = 0D - 1D;

    private static final Integer DEFAULT_TOTAL_REVIEWS = 0;
    private static final Integer UPDATED_TOTAL_REVIEWS = 1;
    private static final Integer SMALLER_TOTAL_REVIEWS = 0 - 1;

    private static final Integer DEFAULT_TOTAL_SALES = 0;
    private static final Integer UPDATED_TOTAL_SALES = 1;
    private static final Integer SMALLER_TOTAL_SALES = 0 - 1;

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_MODIFIED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_MODIFIED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/products";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/products";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private ProductSearchRepository productSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restProductMockMvc;

    private Product product;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Product createEntity(EntityManager em) {
        Product product = new Product()
            .name(DEFAULT_NAME)
            .description(DEFAULT_DESCRIPTION)
            .shortDescription(DEFAULT_SHORT_DESCRIPTION)
            .sku(DEFAULT_SKU)
            .barcode(DEFAULT_BARCODE)
            .price(DEFAULT_PRICE)
            .discountPrice(DEFAULT_DISCOUNT_PRICE)
            .weight(DEFAULT_WEIGHT)
            .dimensions(DEFAULT_DIMENSIONS)
            .isActive(DEFAULT_IS_ACTIVE)
            .isFeatured(DEFAULT_IS_FEATURED)
            .isDigital(DEFAULT_IS_DIGITAL)
            .isVirtual(DEFAULT_IS_VIRTUAL)
            .allowBackorder(DEFAULT_ALLOW_BACKORDER)
            .trackQuantity(DEFAULT_TRACK_QUANTITY)
            .minimumQuantity(DEFAULT_MINIMUM_QUANTITY)
            .maximumQuantity(DEFAULT_MAXIMUM_QUANTITY)
            .stockStatus(DEFAULT_STOCK_STATUS)
            .visibility(DEFAULT_VISIBILITY)
            .metaTitle(DEFAULT_META_TITLE)
            .metaDescription(DEFAULT_META_DESCRIPTION)
            .metaKeywords(DEFAULT_META_KEYWORDS)
            .tags(DEFAULT_TAGS)
            .averageRating(DEFAULT_AVERAGE_RATING)
            .totalReviews(DEFAULT_TOTAL_REVIEWS)
            .totalSales(DEFAULT_TOTAL_SALES)
            .createdDate(DEFAULT_CREATED_DATE)
            .modifiedDate(DEFAULT_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        product.setCreatedBy(user);
        return product;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Product createUpdatedEntity(EntityManager em) {
        Product product = new Product()
            .name(UPDATED_NAME)
            .description(UPDATED_DESCRIPTION)
            .shortDescription(UPDATED_SHORT_DESCRIPTION)
            .sku(UPDATED_SKU)
            .barcode(UPDATED_BARCODE)
            .price(UPDATED_PRICE)
            .discountPrice(UPDATED_DISCOUNT_PRICE)
            .weight(UPDATED_WEIGHT)
            .dimensions(UPDATED_DIMENSIONS)
            .isActive(UPDATED_IS_ACTIVE)
            .isFeatured(UPDATED_IS_FEATURED)
            .isDigital(UPDATED_IS_DIGITAL)
            .isVirtual(UPDATED_IS_VIRTUAL)
            .allowBackorder(UPDATED_ALLOW_BACKORDER)
            .trackQuantity(UPDATED_TRACK_QUANTITY)
            .minimumQuantity(UPDATED_MINIMUM_QUANTITY)
            .maximumQuantity(UPDATED_MAXIMUM_QUANTITY)
            .stockStatus(UPDATED_STOCK_STATUS)
            .visibility(UPDATED_VISIBILITY)
            .metaTitle(UPDATED_META_TITLE)
            .metaDescription(UPDATED_META_DESCRIPTION)
            .metaKeywords(UPDATED_META_KEYWORDS)
            .tags(UPDATED_TAGS)
            .averageRating(UPDATED_AVERAGE_RATING)
            .totalReviews(UPDATED_TOTAL_REVIEWS)
            .totalSales(UPDATED_TOTAL_SALES)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        product.setCreatedBy(user);
        return product;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        productSearchRepository.deleteAll();
        assertThat(productSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        product = createEntity(em);
    }

    @Test
    @Transactional
    void createProduct() throws Exception {
        int databaseSizeBeforeCreate = productRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productSearchRepository.findAll());
        // Create the Product
        ProductDTO productDTO = productMapper.toDto(product);
        restProductMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(productDTO)))
            .andExpect(status().isCreated());

        // Validate the Product in the database
        List<Product> productList = productRepository.findAll();
        assertThat(productList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(productSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        Product testProduct = productList.get(productList.size() - 1);
        assertThat(testProduct.getName()).isEqualTo(DEFAULT_NAME);
        assertThat(testProduct.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testProduct.getShortDescription()).isEqualTo(DEFAULT_SHORT_DESCRIPTION);
        assertThat(testProduct.getSku()).isEqualTo(DEFAULT_SKU);
        assertThat(testProduct.getBarcode()).isEqualTo(DEFAULT_BARCODE);
        assertThat(testProduct.getPrice()).isEqualByComparingTo(DEFAULT_PRICE);
        assertThat(testProduct.getDiscountPrice()).isEqualByComparingTo(DEFAULT_DISCOUNT_PRICE);
        assertThat(testProduct.getWeight()).isEqualTo(DEFAULT_WEIGHT);
        assertThat(testProduct.getDimensions()).isEqualTo(DEFAULT_DIMENSIONS);
        assertThat(testProduct.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testProduct.getIsFeatured()).isEqualTo(DEFAULT_IS_FEATURED);
        assertThat(testProduct.getIsDigital()).isEqualTo(DEFAULT_IS_DIGITAL);
        assertThat(testProduct.getIsVirtual()).isEqualTo(DEFAULT_IS_VIRTUAL);
        assertThat(testProduct.getAllowBackorder()).isEqualTo(DEFAULT_ALLOW_BACKORDER);
        assertThat(testProduct.getTrackQuantity()).isEqualTo(DEFAULT_TRACK_QUANTITY);
        assertThat(testProduct.getMinimumQuantity()).isEqualTo(DEFAULT_MINIMUM_QUANTITY);
        assertThat(testProduct.getMaximumQuantity()).isEqualTo(DEFAULT_MAXIMUM_QUANTITY);
        assertThat(testProduct.getStockStatus()).isEqualTo(DEFAULT_STOCK_STATUS);
        assertThat(testProduct.getVisibility()).isEqualTo(DEFAULT_VISIBILITY);
        assertThat(testProduct.getMetaTitle()).isEqualTo(DEFAULT_META_TITLE);
        assertThat(testProduct.getMetaDescription()).isEqualTo(DEFAULT_META_DESCRIPTION);
        assertThat(testProduct.getMetaKeywords()).isEqualTo(DEFAULT_META_KEYWORDS);
        assertThat(testProduct.getTags()).isEqualTo(DEFAULT_TAGS);
        assertThat(testProduct.getAverageRating()).isEqualTo(DEFAULT_AVERAGE_RATING);
        assertThat(testProduct.getTotalReviews()).isEqualTo(DEFAULT_TOTAL_REVIEWS);
        assertThat(testProduct.getTotalSales()).isEqualTo(DEFAULT_TOTAL_SALES);
        assertThat(testProduct.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testProduct.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void createProductWithExistingId() throws Exception {
        // Create the Product with an existing ID
        product.setId(1L);
        ProductDTO productDTO = productMapper.toDto(product);

        int databaseSizeBeforeCreate = productRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restProductMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(productDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Product in the database
        List<Product> productList = productRepository.findAll();
        assertThat(productList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        int databaseSizeBeforeTest = productRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productSearchRepository.findAll());
        // set the field null
        product.setName(null);

        // Create the Product, which fails.
        ProductDTO productDTO = productMapper.toDto(product);

        restProductMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(productDTO)))
            .andExpect(status().isBadRequest());

        List<Product> productList = productRepository.findAll();
        assertThat(productList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkSkuIsRequired() throws Exception {
        int databaseSizeBeforeTest = productRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productSearchRepository.findAll());
        // set the field null
        product.setSku(null);

        // Create the Product, which fails.
        ProductDTO productDTO = productMapper.toDto(product);

        restProductMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(productDTO)))
            .andExpect(status().isBadRequest());

        List<Product> productList = productRepository.findAll();
        assertThat(productList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkPriceIsRequired() throws Exception {
        int databaseSizeBeforeTest = productRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productSearchRepository.findAll());
        // set the field null
        product.setPrice(null);

        // Create the Product, which fails.
        ProductDTO productDTO = productMapper.toDto(product);

        restProductMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(productDTO)))
            .andExpect(status().isBadRequest());

        List<Product> productList = productRepository.findAll();
        assertThat(productList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = productRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productSearchRepository.findAll());
        // set the field null
        product.setIsActive(null);

        // Create the Product, which fails.
        ProductDTO productDTO = productMapper.toDto(product);

        restProductMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(productDTO)))
            .andExpect(status().isBadRequest());

        List<Product> productList = productRepository.findAll();
        assertThat(productList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = productRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productSearchRepository.findAll());
        // set the field null
        product.setCreatedDate(null);

        // Create the Product, which fails.
        ProductDTO productDTO = productMapper.toDto(product);

        restProductMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(productDTO)))
            .andExpect(status().isBadRequest());

        List<Product> productList = productRepository.findAll();
        assertThat(productList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllProducts() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList
        restProductMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(product.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION.toString())))
            .andExpect(jsonPath("$.[*].shortDescription").value(hasItem(DEFAULT_SHORT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].sku").value(hasItem(DEFAULT_SKU)))
            .andExpect(jsonPath("$.[*].barcode").value(hasItem(DEFAULT_BARCODE)))
            .andExpect(jsonPath("$.[*].price").value(hasItem(sameNumber(DEFAULT_PRICE))))
            .andExpect(jsonPath("$.[*].discountPrice").value(hasItem(sameNumber(DEFAULT_DISCOUNT_PRICE))))
            .andExpect(jsonPath("$.[*].weight").value(hasItem(DEFAULT_WEIGHT.doubleValue())))
            .andExpect(jsonPath("$.[*].dimensions").value(hasItem(DEFAULT_DIMENSIONS)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].isFeatured").value(hasItem(DEFAULT_IS_FEATURED.booleanValue())))
            .andExpect(jsonPath("$.[*].isDigital").value(hasItem(DEFAULT_IS_DIGITAL.booleanValue())))
            .andExpect(jsonPath("$.[*].isVirtual").value(hasItem(DEFAULT_IS_VIRTUAL.booleanValue())))
            .andExpect(jsonPath("$.[*].allowBackorder").value(hasItem(DEFAULT_ALLOW_BACKORDER.booleanValue())))
            .andExpect(jsonPath("$.[*].trackQuantity").value(hasItem(DEFAULT_TRACK_QUANTITY.booleanValue())))
            .andExpect(jsonPath("$.[*].minimumQuantity").value(hasItem(DEFAULT_MINIMUM_QUANTITY)))
            .andExpect(jsonPath("$.[*].maximumQuantity").value(hasItem(DEFAULT_MAXIMUM_QUANTITY)))
            .andExpect(jsonPath("$.[*].stockStatus").value(hasItem(DEFAULT_STOCK_STATUS.toString())))
            .andExpect(jsonPath("$.[*].visibility").value(hasItem(DEFAULT_VISIBILITY.toString())))
            .andExpect(jsonPath("$.[*].metaTitle").value(hasItem(DEFAULT_META_TITLE)))
            .andExpect(jsonPath("$.[*].metaDescription").value(hasItem(DEFAULT_META_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].metaKeywords").value(hasItem(DEFAULT_META_KEYWORDS)))
            .andExpect(jsonPath("$.[*].tags").value(hasItem(DEFAULT_TAGS)))
            .andExpect(jsonPath("$.[*].averageRating").value(hasItem(DEFAULT_AVERAGE_RATING.doubleValue())))
            .andExpect(jsonPath("$.[*].totalReviews").value(hasItem(DEFAULT_TOTAL_REVIEWS)))
            .andExpect(jsonPath("$.[*].totalSales").value(hasItem(DEFAULT_TOTAL_SALES)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }

    @Test
    @Transactional
    void getProduct() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get the product
        restProductMockMvc
            .perform(get(ENTITY_API_URL_ID, product.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(product.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION.toString()))
            .andExpect(jsonPath("$.shortDescription").value(DEFAULT_SHORT_DESCRIPTION))
            .andExpect(jsonPath("$.sku").value(DEFAULT_SKU))
            .andExpect(jsonPath("$.barcode").value(DEFAULT_BARCODE))
            .andExpect(jsonPath("$.price").value(sameNumber(DEFAULT_PRICE)))
            .andExpect(jsonPath("$.discountPrice").value(sameNumber(DEFAULT_DISCOUNT_PRICE)))
            .andExpect(jsonPath("$.weight").value(DEFAULT_WEIGHT.doubleValue()))
            .andExpect(jsonPath("$.dimensions").value(DEFAULT_DIMENSIONS))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.isFeatured").value(DEFAULT_IS_FEATURED.booleanValue()))
            .andExpect(jsonPath("$.isDigital").value(DEFAULT_IS_DIGITAL.booleanValue()))
            .andExpect(jsonPath("$.isVirtual").value(DEFAULT_IS_VIRTUAL.booleanValue()))
            .andExpect(jsonPath("$.allowBackorder").value(DEFAULT_ALLOW_BACKORDER.booleanValue()))
            .andExpect(jsonPath("$.trackQuantity").value(DEFAULT_TRACK_QUANTITY.booleanValue()))
            .andExpect(jsonPath("$.minimumQuantity").value(DEFAULT_MINIMUM_QUANTITY))
            .andExpect(jsonPath("$.maximumQuantity").value(DEFAULT_MAXIMUM_QUANTITY))
            .andExpect(jsonPath("$.stockStatus").value(DEFAULT_STOCK_STATUS.toString()))
            .andExpect(jsonPath("$.visibility").value(DEFAULT_VISIBILITY.toString()))
            .andExpect(jsonPath("$.metaTitle").value(DEFAULT_META_TITLE))
            .andExpect(jsonPath("$.metaDescription").value(DEFAULT_META_DESCRIPTION))
            .andExpect(jsonPath("$.metaKeywords").value(DEFAULT_META_KEYWORDS))
            .andExpect(jsonPath("$.tags").value(DEFAULT_TAGS))
            .andExpect(jsonPath("$.averageRating").value(DEFAULT_AVERAGE_RATING.doubleValue()))
            .andExpect(jsonPath("$.totalReviews").value(DEFAULT_TOTAL_REVIEWS))
            .andExpect(jsonPath("$.totalSales").value(DEFAULT_TOTAL_SALES))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.modifiedDate").value(DEFAULT_MODIFIED_DATE.toString()));
    }

    @Test
    @Transactional
    void getProductsByIdFiltering() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        Long id = product.getId();

        defaultProductShouldBeFound("id.equals=" + id);
        defaultProductShouldNotBeFound("id.notEquals=" + id);

        defaultProductShouldBeFound("id.greaterThanOrEqual=" + id);
        defaultProductShouldNotBeFound("id.greaterThan=" + id);

        defaultProductShouldBeFound("id.lessThanOrEqual=" + id);
        defaultProductShouldNotBeFound("id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllProductsByNameIsEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where name equals to DEFAULT_NAME
        defaultProductShouldBeFound("name.equals=" + DEFAULT_NAME);

        // Get all the productList where name equals to UPDATED_NAME
        defaultProductShouldNotBeFound("name.equals=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllProductsByNameIsInShouldWork() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where name in DEFAULT_NAME or UPDATED_NAME
        defaultProductShouldBeFound("name.in=" + DEFAULT_NAME + "," + UPDATED_NAME);

        // Get all the productList where name equals to UPDATED_NAME
        defaultProductShouldNotBeFound("name.in=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllProductsByNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where name is not null
        defaultProductShouldBeFound("name.specified=true");

        // Get all the productList where name is null
        defaultProductShouldNotBeFound("name.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByNameContainsSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where name contains DEFAULT_NAME
        defaultProductShouldBeFound("name.contains=" + DEFAULT_NAME);

        // Get all the productList where name contains UPDATED_NAME
        defaultProductShouldNotBeFound("name.contains=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllProductsByNameNotContainsSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where name does not contain DEFAULT_NAME
        defaultProductShouldNotBeFound("name.doesNotContain=" + DEFAULT_NAME);

        // Get all the productList where name does not contain UPDATED_NAME
        defaultProductShouldBeFound("name.doesNotContain=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllProductsByShortDescriptionIsEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where shortDescription equals to DEFAULT_SHORT_DESCRIPTION
        defaultProductShouldBeFound("shortDescription.equals=" + DEFAULT_SHORT_DESCRIPTION);

        // Get all the productList where shortDescription equals to UPDATED_SHORT_DESCRIPTION
        defaultProductShouldNotBeFound("shortDescription.equals=" + UPDATED_SHORT_DESCRIPTION);
    }

    @Test
    @Transactional
    void getAllProductsByShortDescriptionIsInShouldWork() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where shortDescription in DEFAULT_SHORT_DESCRIPTION or UPDATED_SHORT_DESCRIPTION
        defaultProductShouldBeFound("shortDescription.in=" + DEFAULT_SHORT_DESCRIPTION + "," + UPDATED_SHORT_DESCRIPTION);

        // Get all the productList where shortDescription equals to UPDATED_SHORT_DESCRIPTION
        defaultProductShouldNotBeFound("shortDescription.in=" + UPDATED_SHORT_DESCRIPTION);
    }

    @Test
    @Transactional
    void getAllProductsByShortDescriptionIsNullOrNotNull() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where shortDescription is not null
        defaultProductShouldBeFound("shortDescription.specified=true");

        // Get all the productList where shortDescription is null
        defaultProductShouldNotBeFound("shortDescription.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByShortDescriptionContainsSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where shortDescription contains DEFAULT_SHORT_DESCRIPTION
        defaultProductShouldBeFound("shortDescription.contains=" + DEFAULT_SHORT_DESCRIPTION);

        // Get all the productList where shortDescription contains UPDATED_SHORT_DESCRIPTION
        defaultProductShouldNotBeFound("shortDescription.contains=" + UPDATED_SHORT_DESCRIPTION);
    }

    @Test
    @Transactional
    void getAllProductsByShortDescriptionNotContainsSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where shortDescription does not contain DEFAULT_SHORT_DESCRIPTION
        defaultProductShouldNotBeFound("shortDescription.doesNotContain=" + DEFAULT_SHORT_DESCRIPTION);

        // Get all the productList where shortDescription does not contain UPDATED_SHORT_DESCRIPTION
        defaultProductShouldBeFound("shortDescription.doesNotContain=" + UPDATED_SHORT_DESCRIPTION);
    }

    @Test
    @Transactional
    void getAllProductsBySkuIsEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where sku equals to DEFAULT_SKU
        defaultProductShouldBeFound("sku.equals=" + DEFAULT_SKU);

        // Get all the productList where sku equals to UPDATED_SKU
        defaultProductShouldNotBeFound("sku.equals=" + UPDATED_SKU);
    }

    @Test
    @Transactional
    void getAllProductsBySkuIsInShouldWork() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where sku in DEFAULT_SKU or UPDATED_SKU
        defaultProductShouldBeFound("sku.in=" + DEFAULT_SKU + "," + UPDATED_SKU);

        // Get all the productList where sku equals to UPDATED_SKU
        defaultProductShouldNotBeFound("sku.in=" + UPDATED_SKU);
    }

    @Test
    @Transactional
    void getAllProductsBySkuIsNullOrNotNull() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where sku is not null
        defaultProductShouldBeFound("sku.specified=true");

        // Get all the productList where sku is null
        defaultProductShouldNotBeFound("sku.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsBySkuContainsSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where sku contains DEFAULT_SKU
        defaultProductShouldBeFound("sku.contains=" + DEFAULT_SKU);

        // Get all the productList where sku contains UPDATED_SKU
        defaultProductShouldNotBeFound("sku.contains=" + UPDATED_SKU);
    }

    @Test
    @Transactional
    void getAllProductsBySkuNotContainsSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where sku does not contain DEFAULT_SKU
        defaultProductShouldNotBeFound("sku.doesNotContain=" + DEFAULT_SKU);

        // Get all the productList where sku does not contain UPDATED_SKU
        defaultProductShouldBeFound("sku.doesNotContain=" + UPDATED_SKU);
    }

    @Test
    @Transactional
    void getAllProductsByBarcodeIsEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where barcode equals to DEFAULT_BARCODE
        defaultProductShouldBeFound("barcode.equals=" + DEFAULT_BARCODE);

        // Get all the productList where barcode equals to UPDATED_BARCODE
        defaultProductShouldNotBeFound("barcode.equals=" + UPDATED_BARCODE);
    }

    @Test
    @Transactional
    void getAllProductsByBarcodeIsInShouldWork() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where barcode in DEFAULT_BARCODE or UPDATED_BARCODE
        defaultProductShouldBeFound("barcode.in=" + DEFAULT_BARCODE + "," + UPDATED_BARCODE);

        // Get all the productList where barcode equals to UPDATED_BARCODE
        defaultProductShouldNotBeFound("barcode.in=" + UPDATED_BARCODE);
    }

    @Test
    @Transactional
    void getAllProductsByBarcodeIsNullOrNotNull() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where barcode is not null
        defaultProductShouldBeFound("barcode.specified=true");

        // Get all the productList where barcode is null
        defaultProductShouldNotBeFound("barcode.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByBarcodeContainsSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where barcode contains DEFAULT_BARCODE
        defaultProductShouldBeFound("barcode.contains=" + DEFAULT_BARCODE);

        // Get all the productList where barcode contains UPDATED_BARCODE
        defaultProductShouldNotBeFound("barcode.contains=" + UPDATED_BARCODE);
    }

    @Test
    @Transactional
    void getAllProductsByBarcodeNotContainsSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where barcode does not contain DEFAULT_BARCODE
        defaultProductShouldNotBeFound("barcode.doesNotContain=" + DEFAULT_BARCODE);

        // Get all the productList where barcode does not contain UPDATED_BARCODE
        defaultProductShouldBeFound("barcode.doesNotContain=" + UPDATED_BARCODE);
    }

    @Test
    @Transactional
    void getAllProductsByPriceIsEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where price equals to DEFAULT_PRICE
        defaultProductShouldBeFound("price.equals=" + DEFAULT_PRICE);

        // Get all the productList where price equals to UPDATED_PRICE
        defaultProductShouldNotBeFound("price.equals=" + UPDATED_PRICE);
    }

    @Test
    @Transactional
    void getAllProductsByPriceIsInShouldWork() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where price in DEFAULT_PRICE or UPDATED_PRICE
        defaultProductShouldBeFound("price.in=" + DEFAULT_PRICE + "," + UPDATED_PRICE);

        // Get all the productList where price equals to UPDATED_PRICE
        defaultProductShouldNotBeFound("price.in=" + UPDATED_PRICE);
    }

    @Test
    @Transactional
    void getAllProductsByPriceIsNullOrNotNull() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where price is not null
        defaultProductShouldBeFound("price.specified=true");

        // Get all the productList where price is null
        defaultProductShouldNotBeFound("price.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByPriceIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where price is greater than or equal to DEFAULT_PRICE
        defaultProductShouldBeFound("price.greaterThanOrEqual=" + DEFAULT_PRICE);

        // Get all the productList where price is greater than or equal to UPDATED_PRICE
        defaultProductShouldNotBeFound("price.greaterThanOrEqual=" + UPDATED_PRICE);
    }

    @Test
    @Transactional
    void getAllProductsByPriceIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where price is less than or equal to DEFAULT_PRICE
        defaultProductShouldBeFound("price.lessThanOrEqual=" + DEFAULT_PRICE);

        // Get all the productList where price is less than or equal to SMALLER_PRICE
        defaultProductShouldNotBeFound("price.lessThanOrEqual=" + SMALLER_PRICE);
    }

    @Test
    @Transactional
    void getAllProductsByPriceIsLessThanSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where price is less than DEFAULT_PRICE
        defaultProductShouldNotBeFound("price.lessThan=" + DEFAULT_PRICE);

        // Get all the productList where price is less than UPDATED_PRICE
        defaultProductShouldBeFound("price.lessThan=" + UPDATED_PRICE);
    }

    @Test
    @Transactional
    void getAllProductsByPriceIsGreaterThanSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where price is greater than DEFAULT_PRICE
        defaultProductShouldNotBeFound("price.greaterThan=" + DEFAULT_PRICE);

        // Get all the productList where price is greater than SMALLER_PRICE
        defaultProductShouldBeFound("price.greaterThan=" + SMALLER_PRICE);
    }

    @Test
    @Transactional
    void getAllProductsByDiscountPriceIsEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where discountPrice equals to DEFAULT_DISCOUNT_PRICE
        defaultProductShouldBeFound("discountPrice.equals=" + DEFAULT_DISCOUNT_PRICE);

        // Get all the productList where discountPrice equals to UPDATED_DISCOUNT_PRICE
        defaultProductShouldNotBeFound("discountPrice.equals=" + UPDATED_DISCOUNT_PRICE);
    }

    @Test
    @Transactional
    void getAllProductsByDiscountPriceIsInShouldWork() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where discountPrice in DEFAULT_DISCOUNT_PRICE or UPDATED_DISCOUNT_PRICE
        defaultProductShouldBeFound("discountPrice.in=" + DEFAULT_DISCOUNT_PRICE + "," + UPDATED_DISCOUNT_PRICE);

        // Get all the productList where discountPrice equals to UPDATED_DISCOUNT_PRICE
        defaultProductShouldNotBeFound("discountPrice.in=" + UPDATED_DISCOUNT_PRICE);
    }

    @Test
    @Transactional
    void getAllProductsByDiscountPriceIsNullOrNotNull() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where discountPrice is not null
        defaultProductShouldBeFound("discountPrice.specified=true");

        // Get all the productList where discountPrice is null
        defaultProductShouldNotBeFound("discountPrice.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByDiscountPriceIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where discountPrice is greater than or equal to DEFAULT_DISCOUNT_PRICE
        defaultProductShouldBeFound("discountPrice.greaterThanOrEqual=" + DEFAULT_DISCOUNT_PRICE);

        // Get all the productList where discountPrice is greater than or equal to UPDATED_DISCOUNT_PRICE
        defaultProductShouldNotBeFound("discountPrice.greaterThanOrEqual=" + UPDATED_DISCOUNT_PRICE);
    }

    @Test
    @Transactional
    void getAllProductsByDiscountPriceIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where discountPrice is less than or equal to DEFAULT_DISCOUNT_PRICE
        defaultProductShouldBeFound("discountPrice.lessThanOrEqual=" + DEFAULT_DISCOUNT_PRICE);

        // Get all the productList where discountPrice is less than or equal to SMALLER_DISCOUNT_PRICE
        defaultProductShouldNotBeFound("discountPrice.lessThanOrEqual=" + SMALLER_DISCOUNT_PRICE);
    }

    @Test
    @Transactional
    void getAllProductsByDiscountPriceIsLessThanSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where discountPrice is less than DEFAULT_DISCOUNT_PRICE
        defaultProductShouldNotBeFound("discountPrice.lessThan=" + DEFAULT_DISCOUNT_PRICE);

        // Get all the productList where discountPrice is less than UPDATED_DISCOUNT_PRICE
        defaultProductShouldBeFound("discountPrice.lessThan=" + UPDATED_DISCOUNT_PRICE);
    }

    @Test
    @Transactional
    void getAllProductsByDiscountPriceIsGreaterThanSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where discountPrice is greater than DEFAULT_DISCOUNT_PRICE
        defaultProductShouldNotBeFound("discountPrice.greaterThan=" + DEFAULT_DISCOUNT_PRICE);

        // Get all the productList where discountPrice is greater than SMALLER_DISCOUNT_PRICE
        defaultProductShouldBeFound("discountPrice.greaterThan=" + SMALLER_DISCOUNT_PRICE);
    }

    @Test
    @Transactional
    void getAllProductsByWeightIsEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where weight equals to DEFAULT_WEIGHT
        defaultProductShouldBeFound("weight.equals=" + DEFAULT_WEIGHT);

        // Get all the productList where weight equals to UPDATED_WEIGHT
        defaultProductShouldNotBeFound("weight.equals=" + UPDATED_WEIGHT);
    }

    @Test
    @Transactional
    void getAllProductsByWeightIsInShouldWork() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where weight in DEFAULT_WEIGHT or UPDATED_WEIGHT
        defaultProductShouldBeFound("weight.in=" + DEFAULT_WEIGHT + "," + UPDATED_WEIGHT);

        // Get all the productList where weight equals to UPDATED_WEIGHT
        defaultProductShouldNotBeFound("weight.in=" + UPDATED_WEIGHT);
    }

    @Test
    @Transactional
    void getAllProductsByWeightIsNullOrNotNull() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where weight is not null
        defaultProductShouldBeFound("weight.specified=true");

        // Get all the productList where weight is null
        defaultProductShouldNotBeFound("weight.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByWeightIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where weight is greater than or equal to DEFAULT_WEIGHT
        defaultProductShouldBeFound("weight.greaterThanOrEqual=" + DEFAULT_WEIGHT);

        // Get all the productList where weight is greater than or equal to UPDATED_WEIGHT
        defaultProductShouldNotBeFound("weight.greaterThanOrEqual=" + UPDATED_WEIGHT);
    }

    @Test
    @Transactional
    void getAllProductsByWeightIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where weight is less than or equal to DEFAULT_WEIGHT
        defaultProductShouldBeFound("weight.lessThanOrEqual=" + DEFAULT_WEIGHT);

        // Get all the productList where weight is less than or equal to SMALLER_WEIGHT
        defaultProductShouldNotBeFound("weight.lessThanOrEqual=" + SMALLER_WEIGHT);
    }

    @Test
    @Transactional
    void getAllProductsByWeightIsLessThanSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where weight is less than DEFAULT_WEIGHT
        defaultProductShouldNotBeFound("weight.lessThan=" + DEFAULT_WEIGHT);

        // Get all the productList where weight is less than UPDATED_WEIGHT
        defaultProductShouldBeFound("weight.lessThan=" + UPDATED_WEIGHT);
    }

    @Test
    @Transactional
    void getAllProductsByWeightIsGreaterThanSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where weight is greater than DEFAULT_WEIGHT
        defaultProductShouldNotBeFound("weight.greaterThan=" + DEFAULT_WEIGHT);

        // Get all the productList where weight is greater than SMALLER_WEIGHT
        defaultProductShouldBeFound("weight.greaterThan=" + SMALLER_WEIGHT);
    }

    @Test
    @Transactional
    void getAllProductsByDimensionsIsEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where dimensions equals to DEFAULT_DIMENSIONS
        defaultProductShouldBeFound("dimensions.equals=" + DEFAULT_DIMENSIONS);

        // Get all the productList where dimensions equals to UPDATED_DIMENSIONS
        defaultProductShouldNotBeFound("dimensions.equals=" + UPDATED_DIMENSIONS);
    }

    @Test
    @Transactional
    void getAllProductsByDimensionsIsInShouldWork() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where dimensions in DEFAULT_DIMENSIONS or UPDATED_DIMENSIONS
        defaultProductShouldBeFound("dimensions.in=" + DEFAULT_DIMENSIONS + "," + UPDATED_DIMENSIONS);

        // Get all the productList where dimensions equals to UPDATED_DIMENSIONS
        defaultProductShouldNotBeFound("dimensions.in=" + UPDATED_DIMENSIONS);
    }

    @Test
    @Transactional
    void getAllProductsByDimensionsIsNullOrNotNull() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where dimensions is not null
        defaultProductShouldBeFound("dimensions.specified=true");

        // Get all the productList where dimensions is null
        defaultProductShouldNotBeFound("dimensions.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByDimensionsContainsSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where dimensions contains DEFAULT_DIMENSIONS
        defaultProductShouldBeFound("dimensions.contains=" + DEFAULT_DIMENSIONS);

        // Get all the productList where dimensions contains UPDATED_DIMENSIONS
        defaultProductShouldNotBeFound("dimensions.contains=" + UPDATED_DIMENSIONS);
    }

    @Test
    @Transactional
    void getAllProductsByDimensionsNotContainsSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where dimensions does not contain DEFAULT_DIMENSIONS
        defaultProductShouldNotBeFound("dimensions.doesNotContain=" + DEFAULT_DIMENSIONS);

        // Get all the productList where dimensions does not contain UPDATED_DIMENSIONS
        defaultProductShouldBeFound("dimensions.doesNotContain=" + UPDATED_DIMENSIONS);
    }

    @Test
    @Transactional
    void getAllProductsByIsActiveIsEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where isActive equals to DEFAULT_IS_ACTIVE
        defaultProductShouldBeFound("isActive.equals=" + DEFAULT_IS_ACTIVE);

        // Get all the productList where isActive equals to UPDATED_IS_ACTIVE
        defaultProductShouldNotBeFound("isActive.equals=" + UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void getAllProductsByIsActiveIsInShouldWork() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where isActive in DEFAULT_IS_ACTIVE or UPDATED_IS_ACTIVE
        defaultProductShouldBeFound("isActive.in=" + DEFAULT_IS_ACTIVE + "," + UPDATED_IS_ACTIVE);

        // Get all the productList where isActive equals to UPDATED_IS_ACTIVE
        defaultProductShouldNotBeFound("isActive.in=" + UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void getAllProductsByIsActiveIsNullOrNotNull() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where isActive is not null
        defaultProductShouldBeFound("isActive.specified=true");

        // Get all the productList where isActive is null
        defaultProductShouldNotBeFound("isActive.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByIsFeaturedIsEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where isFeatured equals to DEFAULT_IS_FEATURED
        defaultProductShouldBeFound("isFeatured.equals=" + DEFAULT_IS_FEATURED);

        // Get all the productList where isFeatured equals to UPDATED_IS_FEATURED
        defaultProductShouldNotBeFound("isFeatured.equals=" + UPDATED_IS_FEATURED);
    }

    @Test
    @Transactional
    void getAllProductsByIsFeaturedIsInShouldWork() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where isFeatured in DEFAULT_IS_FEATURED or UPDATED_IS_FEATURED
        defaultProductShouldBeFound("isFeatured.in=" + DEFAULT_IS_FEATURED + "," + UPDATED_IS_FEATURED);

        // Get all the productList where isFeatured equals to UPDATED_IS_FEATURED
        defaultProductShouldNotBeFound("isFeatured.in=" + UPDATED_IS_FEATURED);
    }

    @Test
    @Transactional
    void getAllProductsByIsFeaturedIsNullOrNotNull() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where isFeatured is not null
        defaultProductShouldBeFound("isFeatured.specified=true");

        // Get all the productList where isFeatured is null
        defaultProductShouldNotBeFound("isFeatured.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByIsDigitalIsEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where isDigital equals to DEFAULT_IS_DIGITAL
        defaultProductShouldBeFound("isDigital.equals=" + DEFAULT_IS_DIGITAL);

        // Get all the productList where isDigital equals to UPDATED_IS_DIGITAL
        defaultProductShouldNotBeFound("isDigital.equals=" + UPDATED_IS_DIGITAL);
    }

    @Test
    @Transactional
    void getAllProductsByIsDigitalIsInShouldWork() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where isDigital in DEFAULT_IS_DIGITAL or UPDATED_IS_DIGITAL
        defaultProductShouldBeFound("isDigital.in=" + DEFAULT_IS_DIGITAL + "," + UPDATED_IS_DIGITAL);

        // Get all the productList where isDigital equals to UPDATED_IS_DIGITAL
        defaultProductShouldNotBeFound("isDigital.in=" + UPDATED_IS_DIGITAL);
    }

    @Test
    @Transactional
    void getAllProductsByIsDigitalIsNullOrNotNull() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where isDigital is not null
        defaultProductShouldBeFound("isDigital.specified=true");

        // Get all the productList where isDigital is null
        defaultProductShouldNotBeFound("isDigital.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByIsVirtualIsEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where isVirtual equals to DEFAULT_IS_VIRTUAL
        defaultProductShouldBeFound("isVirtual.equals=" + DEFAULT_IS_VIRTUAL);

        // Get all the productList where isVirtual equals to UPDATED_IS_VIRTUAL
        defaultProductShouldNotBeFound("isVirtual.equals=" + UPDATED_IS_VIRTUAL);
    }

    @Test
    @Transactional
    void getAllProductsByIsVirtualIsInShouldWork() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where isVirtual in DEFAULT_IS_VIRTUAL or UPDATED_IS_VIRTUAL
        defaultProductShouldBeFound("isVirtual.in=" + DEFAULT_IS_VIRTUAL + "," + UPDATED_IS_VIRTUAL);

        // Get all the productList where isVirtual equals to UPDATED_IS_VIRTUAL
        defaultProductShouldNotBeFound("isVirtual.in=" + UPDATED_IS_VIRTUAL);
    }

    @Test
    @Transactional
    void getAllProductsByIsVirtualIsNullOrNotNull() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where isVirtual is not null
        defaultProductShouldBeFound("isVirtual.specified=true");

        // Get all the productList where isVirtual is null
        defaultProductShouldNotBeFound("isVirtual.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByAllowBackorderIsEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where allowBackorder equals to DEFAULT_ALLOW_BACKORDER
        defaultProductShouldBeFound("allowBackorder.equals=" + DEFAULT_ALLOW_BACKORDER);

        // Get all the productList where allowBackorder equals to UPDATED_ALLOW_BACKORDER
        defaultProductShouldNotBeFound("allowBackorder.equals=" + UPDATED_ALLOW_BACKORDER);
    }

    @Test
    @Transactional
    void getAllProductsByAllowBackorderIsInShouldWork() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where allowBackorder in DEFAULT_ALLOW_BACKORDER or UPDATED_ALLOW_BACKORDER
        defaultProductShouldBeFound("allowBackorder.in=" + DEFAULT_ALLOW_BACKORDER + "," + UPDATED_ALLOW_BACKORDER);

        // Get all the productList where allowBackorder equals to UPDATED_ALLOW_BACKORDER
        defaultProductShouldNotBeFound("allowBackorder.in=" + UPDATED_ALLOW_BACKORDER);
    }

    @Test
    @Transactional
    void getAllProductsByAllowBackorderIsNullOrNotNull() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where allowBackorder is not null
        defaultProductShouldBeFound("allowBackorder.specified=true");

        // Get all the productList where allowBackorder is null
        defaultProductShouldNotBeFound("allowBackorder.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByTrackQuantityIsEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where trackQuantity equals to DEFAULT_TRACK_QUANTITY
        defaultProductShouldBeFound("trackQuantity.equals=" + DEFAULT_TRACK_QUANTITY);

        // Get all the productList where trackQuantity equals to UPDATED_TRACK_QUANTITY
        defaultProductShouldNotBeFound("trackQuantity.equals=" + UPDATED_TRACK_QUANTITY);
    }

    @Test
    @Transactional
    void getAllProductsByTrackQuantityIsInShouldWork() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where trackQuantity in DEFAULT_TRACK_QUANTITY or UPDATED_TRACK_QUANTITY
        defaultProductShouldBeFound("trackQuantity.in=" + DEFAULT_TRACK_QUANTITY + "," + UPDATED_TRACK_QUANTITY);

        // Get all the productList where trackQuantity equals to UPDATED_TRACK_QUANTITY
        defaultProductShouldNotBeFound("trackQuantity.in=" + UPDATED_TRACK_QUANTITY);
    }

    @Test
    @Transactional
    void getAllProductsByTrackQuantityIsNullOrNotNull() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where trackQuantity is not null
        defaultProductShouldBeFound("trackQuantity.specified=true");

        // Get all the productList where trackQuantity is null
        defaultProductShouldNotBeFound("trackQuantity.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByMinimumQuantityIsEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where minimumQuantity equals to DEFAULT_MINIMUM_QUANTITY
        defaultProductShouldBeFound("minimumQuantity.equals=" + DEFAULT_MINIMUM_QUANTITY);

        // Get all the productList where minimumQuantity equals to UPDATED_MINIMUM_QUANTITY
        defaultProductShouldNotBeFound("minimumQuantity.equals=" + UPDATED_MINIMUM_QUANTITY);
    }

    @Test
    @Transactional
    void getAllProductsByMinimumQuantityIsInShouldWork() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where minimumQuantity in DEFAULT_MINIMUM_QUANTITY or UPDATED_MINIMUM_QUANTITY
        defaultProductShouldBeFound("minimumQuantity.in=" + DEFAULT_MINIMUM_QUANTITY + "," + UPDATED_MINIMUM_QUANTITY);

        // Get all the productList where minimumQuantity equals to UPDATED_MINIMUM_QUANTITY
        defaultProductShouldNotBeFound("minimumQuantity.in=" + UPDATED_MINIMUM_QUANTITY);
    }

    @Test
    @Transactional
    void getAllProductsByMinimumQuantityIsNullOrNotNull() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where minimumQuantity is not null
        defaultProductShouldBeFound("minimumQuantity.specified=true");

        // Get all the productList where minimumQuantity is null
        defaultProductShouldNotBeFound("minimumQuantity.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByMinimumQuantityIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where minimumQuantity is greater than or equal to DEFAULT_MINIMUM_QUANTITY
        defaultProductShouldBeFound("minimumQuantity.greaterThanOrEqual=" + DEFAULT_MINIMUM_QUANTITY);

        // Get all the productList where minimumQuantity is greater than or equal to UPDATED_MINIMUM_QUANTITY
        defaultProductShouldNotBeFound("minimumQuantity.greaterThanOrEqual=" + UPDATED_MINIMUM_QUANTITY);
    }

    @Test
    @Transactional
    void getAllProductsByMinimumQuantityIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where minimumQuantity is less than or equal to DEFAULT_MINIMUM_QUANTITY
        defaultProductShouldBeFound("minimumQuantity.lessThanOrEqual=" + DEFAULT_MINIMUM_QUANTITY);

        // Get all the productList where minimumQuantity is less than or equal to SMALLER_MINIMUM_QUANTITY
        defaultProductShouldNotBeFound("minimumQuantity.lessThanOrEqual=" + SMALLER_MINIMUM_QUANTITY);
    }

    @Test
    @Transactional
    void getAllProductsByMinimumQuantityIsLessThanSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where minimumQuantity is less than DEFAULT_MINIMUM_QUANTITY
        defaultProductShouldNotBeFound("minimumQuantity.lessThan=" + DEFAULT_MINIMUM_QUANTITY);

        // Get all the productList where minimumQuantity is less than UPDATED_MINIMUM_QUANTITY
        defaultProductShouldBeFound("minimumQuantity.lessThan=" + UPDATED_MINIMUM_QUANTITY);
    }

    @Test
    @Transactional
    void getAllProductsByMinimumQuantityIsGreaterThanSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where minimumQuantity is greater than DEFAULT_MINIMUM_QUANTITY
        defaultProductShouldNotBeFound("minimumQuantity.greaterThan=" + DEFAULT_MINIMUM_QUANTITY);

        // Get all the productList where minimumQuantity is greater than SMALLER_MINIMUM_QUANTITY
        defaultProductShouldBeFound("minimumQuantity.greaterThan=" + SMALLER_MINIMUM_QUANTITY);
    }

    @Test
    @Transactional
    void getAllProductsByMaximumQuantityIsEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where maximumQuantity equals to DEFAULT_MAXIMUM_QUANTITY
        defaultProductShouldBeFound("maximumQuantity.equals=" + DEFAULT_MAXIMUM_QUANTITY);

        // Get all the productList where maximumQuantity equals to UPDATED_MAXIMUM_QUANTITY
        defaultProductShouldNotBeFound("maximumQuantity.equals=" + UPDATED_MAXIMUM_QUANTITY);
    }

    @Test
    @Transactional
    void getAllProductsByMaximumQuantityIsInShouldWork() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where maximumQuantity in DEFAULT_MAXIMUM_QUANTITY or UPDATED_MAXIMUM_QUANTITY
        defaultProductShouldBeFound("maximumQuantity.in=" + DEFAULT_MAXIMUM_QUANTITY + "," + UPDATED_MAXIMUM_QUANTITY);

        // Get all the productList where maximumQuantity equals to UPDATED_MAXIMUM_QUANTITY
        defaultProductShouldNotBeFound("maximumQuantity.in=" + UPDATED_MAXIMUM_QUANTITY);
    }

    @Test
    @Transactional
    void getAllProductsByMaximumQuantityIsNullOrNotNull() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where maximumQuantity is not null
        defaultProductShouldBeFound("maximumQuantity.specified=true");

        // Get all the productList where maximumQuantity is null
        defaultProductShouldNotBeFound("maximumQuantity.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByMaximumQuantityIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where maximumQuantity is greater than or equal to DEFAULT_MAXIMUM_QUANTITY
        defaultProductShouldBeFound("maximumQuantity.greaterThanOrEqual=" + DEFAULT_MAXIMUM_QUANTITY);

        // Get all the productList where maximumQuantity is greater than or equal to UPDATED_MAXIMUM_QUANTITY
        defaultProductShouldNotBeFound("maximumQuantity.greaterThanOrEqual=" + UPDATED_MAXIMUM_QUANTITY);
    }

    @Test
    @Transactional
    void getAllProductsByMaximumQuantityIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where maximumQuantity is less than or equal to DEFAULT_MAXIMUM_QUANTITY
        defaultProductShouldBeFound("maximumQuantity.lessThanOrEqual=" + DEFAULT_MAXIMUM_QUANTITY);

        // Get all the productList where maximumQuantity is less than or equal to SMALLER_MAXIMUM_QUANTITY
        defaultProductShouldNotBeFound("maximumQuantity.lessThanOrEqual=" + SMALLER_MAXIMUM_QUANTITY);
    }

    @Test
    @Transactional
    void getAllProductsByMaximumQuantityIsLessThanSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where maximumQuantity is less than DEFAULT_MAXIMUM_QUANTITY
        defaultProductShouldNotBeFound("maximumQuantity.lessThan=" + DEFAULT_MAXIMUM_QUANTITY);

        // Get all the productList where maximumQuantity is less than UPDATED_MAXIMUM_QUANTITY
        defaultProductShouldBeFound("maximumQuantity.lessThan=" + UPDATED_MAXIMUM_QUANTITY);
    }

    @Test
    @Transactional
    void getAllProductsByMaximumQuantityIsGreaterThanSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where maximumQuantity is greater than DEFAULT_MAXIMUM_QUANTITY
        defaultProductShouldNotBeFound("maximumQuantity.greaterThan=" + DEFAULT_MAXIMUM_QUANTITY);

        // Get all the productList where maximumQuantity is greater than SMALLER_MAXIMUM_QUANTITY
        defaultProductShouldBeFound("maximumQuantity.greaterThan=" + SMALLER_MAXIMUM_QUANTITY);
    }

    @Test
    @Transactional
    void getAllProductsByStockStatusIsEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where stockStatus equals to DEFAULT_STOCK_STATUS
        defaultProductShouldBeFound("stockStatus.equals=" + DEFAULT_STOCK_STATUS);

        // Get all the productList where stockStatus equals to UPDATED_STOCK_STATUS
        defaultProductShouldNotBeFound("stockStatus.equals=" + UPDATED_STOCK_STATUS);
    }

    @Test
    @Transactional
    void getAllProductsByStockStatusIsInShouldWork() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where stockStatus in DEFAULT_STOCK_STATUS or UPDATED_STOCK_STATUS
        defaultProductShouldBeFound("stockStatus.in=" + DEFAULT_STOCK_STATUS + "," + UPDATED_STOCK_STATUS);

        // Get all the productList where stockStatus equals to UPDATED_STOCK_STATUS
        defaultProductShouldNotBeFound("stockStatus.in=" + UPDATED_STOCK_STATUS);
    }

    @Test
    @Transactional
    void getAllProductsByStockStatusIsNullOrNotNull() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where stockStatus is not null
        defaultProductShouldBeFound("stockStatus.specified=true");

        // Get all the productList where stockStatus is null
        defaultProductShouldNotBeFound("stockStatus.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByVisibilityIsEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where visibility equals to DEFAULT_VISIBILITY
        defaultProductShouldBeFound("visibility.equals=" + DEFAULT_VISIBILITY);

        // Get all the productList where visibility equals to UPDATED_VISIBILITY
        defaultProductShouldNotBeFound("visibility.equals=" + UPDATED_VISIBILITY);
    }

    @Test
    @Transactional
    void getAllProductsByVisibilityIsInShouldWork() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where visibility in DEFAULT_VISIBILITY or UPDATED_VISIBILITY
        defaultProductShouldBeFound("visibility.in=" + DEFAULT_VISIBILITY + "," + UPDATED_VISIBILITY);

        // Get all the productList where visibility equals to UPDATED_VISIBILITY
        defaultProductShouldNotBeFound("visibility.in=" + UPDATED_VISIBILITY);
    }

    @Test
    @Transactional
    void getAllProductsByVisibilityIsNullOrNotNull() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where visibility is not null
        defaultProductShouldBeFound("visibility.specified=true");

        // Get all the productList where visibility is null
        defaultProductShouldNotBeFound("visibility.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByMetaTitleIsEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where metaTitle equals to DEFAULT_META_TITLE
        defaultProductShouldBeFound("metaTitle.equals=" + DEFAULT_META_TITLE);

        // Get all the productList where metaTitle equals to UPDATED_META_TITLE
        defaultProductShouldNotBeFound("metaTitle.equals=" + UPDATED_META_TITLE);
    }

    @Test
    @Transactional
    void getAllProductsByMetaTitleIsInShouldWork() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where metaTitle in DEFAULT_META_TITLE or UPDATED_META_TITLE
        defaultProductShouldBeFound("metaTitle.in=" + DEFAULT_META_TITLE + "," + UPDATED_META_TITLE);

        // Get all the productList where metaTitle equals to UPDATED_META_TITLE
        defaultProductShouldNotBeFound("metaTitle.in=" + UPDATED_META_TITLE);
    }

    @Test
    @Transactional
    void getAllProductsByMetaTitleIsNullOrNotNull() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where metaTitle is not null
        defaultProductShouldBeFound("metaTitle.specified=true");

        // Get all the productList where metaTitle is null
        defaultProductShouldNotBeFound("metaTitle.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByMetaTitleContainsSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where metaTitle contains DEFAULT_META_TITLE
        defaultProductShouldBeFound("metaTitle.contains=" + DEFAULT_META_TITLE);

        // Get all the productList where metaTitle contains UPDATED_META_TITLE
        defaultProductShouldNotBeFound("metaTitle.contains=" + UPDATED_META_TITLE);
    }

    @Test
    @Transactional
    void getAllProductsByMetaTitleNotContainsSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where metaTitle does not contain DEFAULT_META_TITLE
        defaultProductShouldNotBeFound("metaTitle.doesNotContain=" + DEFAULT_META_TITLE);

        // Get all the productList where metaTitle does not contain UPDATED_META_TITLE
        defaultProductShouldBeFound("metaTitle.doesNotContain=" + UPDATED_META_TITLE);
    }

    @Test
    @Transactional
    void getAllProductsByMetaDescriptionIsEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where metaDescription equals to DEFAULT_META_DESCRIPTION
        defaultProductShouldBeFound("metaDescription.equals=" + DEFAULT_META_DESCRIPTION);

        // Get all the productList where metaDescription equals to UPDATED_META_DESCRIPTION
        defaultProductShouldNotBeFound("metaDescription.equals=" + UPDATED_META_DESCRIPTION);
    }

    @Test
    @Transactional
    void getAllProductsByMetaDescriptionIsInShouldWork() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where metaDescription in DEFAULT_META_DESCRIPTION or UPDATED_META_DESCRIPTION
        defaultProductShouldBeFound("metaDescription.in=" + DEFAULT_META_DESCRIPTION + "," + UPDATED_META_DESCRIPTION);

        // Get all the productList where metaDescription equals to UPDATED_META_DESCRIPTION
        defaultProductShouldNotBeFound("metaDescription.in=" + UPDATED_META_DESCRIPTION);
    }

    @Test
    @Transactional
    void getAllProductsByMetaDescriptionIsNullOrNotNull() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where metaDescription is not null
        defaultProductShouldBeFound("metaDescription.specified=true");

        // Get all the productList where metaDescription is null
        defaultProductShouldNotBeFound("metaDescription.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByMetaDescriptionContainsSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where metaDescription contains DEFAULT_META_DESCRIPTION
        defaultProductShouldBeFound("metaDescription.contains=" + DEFAULT_META_DESCRIPTION);

        // Get all the productList where metaDescription contains UPDATED_META_DESCRIPTION
        defaultProductShouldNotBeFound("metaDescription.contains=" + UPDATED_META_DESCRIPTION);
    }

    @Test
    @Transactional
    void getAllProductsByMetaDescriptionNotContainsSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where metaDescription does not contain DEFAULT_META_DESCRIPTION
        defaultProductShouldNotBeFound("metaDescription.doesNotContain=" + DEFAULT_META_DESCRIPTION);

        // Get all the productList where metaDescription does not contain UPDATED_META_DESCRIPTION
        defaultProductShouldBeFound("metaDescription.doesNotContain=" + UPDATED_META_DESCRIPTION);
    }

    @Test
    @Transactional
    void getAllProductsByMetaKeywordsIsEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where metaKeywords equals to DEFAULT_META_KEYWORDS
        defaultProductShouldBeFound("metaKeywords.equals=" + DEFAULT_META_KEYWORDS);

        // Get all the productList where metaKeywords equals to UPDATED_META_KEYWORDS
        defaultProductShouldNotBeFound("metaKeywords.equals=" + UPDATED_META_KEYWORDS);
    }

    @Test
    @Transactional
    void getAllProductsByMetaKeywordsIsInShouldWork() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where metaKeywords in DEFAULT_META_KEYWORDS or UPDATED_META_KEYWORDS
        defaultProductShouldBeFound("metaKeywords.in=" + DEFAULT_META_KEYWORDS + "," + UPDATED_META_KEYWORDS);

        // Get all the productList where metaKeywords equals to UPDATED_META_KEYWORDS
        defaultProductShouldNotBeFound("metaKeywords.in=" + UPDATED_META_KEYWORDS);
    }

    @Test
    @Transactional
    void getAllProductsByMetaKeywordsIsNullOrNotNull() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where metaKeywords is not null
        defaultProductShouldBeFound("metaKeywords.specified=true");

        // Get all the productList where metaKeywords is null
        defaultProductShouldNotBeFound("metaKeywords.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByMetaKeywordsContainsSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where metaKeywords contains DEFAULT_META_KEYWORDS
        defaultProductShouldBeFound("metaKeywords.contains=" + DEFAULT_META_KEYWORDS);

        // Get all the productList where metaKeywords contains UPDATED_META_KEYWORDS
        defaultProductShouldNotBeFound("metaKeywords.contains=" + UPDATED_META_KEYWORDS);
    }

    @Test
    @Transactional
    void getAllProductsByMetaKeywordsNotContainsSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where metaKeywords does not contain DEFAULT_META_KEYWORDS
        defaultProductShouldNotBeFound("metaKeywords.doesNotContain=" + DEFAULT_META_KEYWORDS);

        // Get all the productList where metaKeywords does not contain UPDATED_META_KEYWORDS
        defaultProductShouldBeFound("metaKeywords.doesNotContain=" + UPDATED_META_KEYWORDS);
    }

    @Test
    @Transactional
    void getAllProductsByTagsIsEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where tags equals to DEFAULT_TAGS
        defaultProductShouldBeFound("tags.equals=" + DEFAULT_TAGS);

        // Get all the productList where tags equals to UPDATED_TAGS
        defaultProductShouldNotBeFound("tags.equals=" + UPDATED_TAGS);
    }

    @Test
    @Transactional
    void getAllProductsByTagsIsInShouldWork() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where tags in DEFAULT_TAGS or UPDATED_TAGS
        defaultProductShouldBeFound("tags.in=" + DEFAULT_TAGS + "," + UPDATED_TAGS);

        // Get all the productList where tags equals to UPDATED_TAGS
        defaultProductShouldNotBeFound("tags.in=" + UPDATED_TAGS);
    }

    @Test
    @Transactional
    void getAllProductsByTagsIsNullOrNotNull() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where tags is not null
        defaultProductShouldBeFound("tags.specified=true");

        // Get all the productList where tags is null
        defaultProductShouldNotBeFound("tags.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByTagsContainsSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where tags contains DEFAULT_TAGS
        defaultProductShouldBeFound("tags.contains=" + DEFAULT_TAGS);

        // Get all the productList where tags contains UPDATED_TAGS
        defaultProductShouldNotBeFound("tags.contains=" + UPDATED_TAGS);
    }

    @Test
    @Transactional
    void getAllProductsByTagsNotContainsSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where tags does not contain DEFAULT_TAGS
        defaultProductShouldNotBeFound("tags.doesNotContain=" + DEFAULT_TAGS);

        // Get all the productList where tags does not contain UPDATED_TAGS
        defaultProductShouldBeFound("tags.doesNotContain=" + UPDATED_TAGS);
    }

    @Test
    @Transactional
    void getAllProductsByAverageRatingIsEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where averageRating equals to DEFAULT_AVERAGE_RATING
        defaultProductShouldBeFound("averageRating.equals=" + DEFAULT_AVERAGE_RATING);

        // Get all the productList where averageRating equals to UPDATED_AVERAGE_RATING
        defaultProductShouldNotBeFound("averageRating.equals=" + UPDATED_AVERAGE_RATING);
    }

    @Test
    @Transactional
    void getAllProductsByAverageRatingIsInShouldWork() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where averageRating in DEFAULT_AVERAGE_RATING or UPDATED_AVERAGE_RATING
        defaultProductShouldBeFound("averageRating.in=" + DEFAULT_AVERAGE_RATING + "," + UPDATED_AVERAGE_RATING);

        // Get all the productList where averageRating equals to UPDATED_AVERAGE_RATING
        defaultProductShouldNotBeFound("averageRating.in=" + UPDATED_AVERAGE_RATING);
    }

    @Test
    @Transactional
    void getAllProductsByAverageRatingIsNullOrNotNull() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where averageRating is not null
        defaultProductShouldBeFound("averageRating.specified=true");

        // Get all the productList where averageRating is null
        defaultProductShouldNotBeFound("averageRating.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByAverageRatingIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where averageRating is greater than or equal to DEFAULT_AVERAGE_RATING
        defaultProductShouldBeFound("averageRating.greaterThanOrEqual=" + DEFAULT_AVERAGE_RATING);

        // Get all the productList where averageRating is greater than or equal to (DEFAULT_AVERAGE_RATING + 1)
        defaultProductShouldNotBeFound("averageRating.greaterThanOrEqual=" + (DEFAULT_AVERAGE_RATING + 1));
    }

    @Test
    @Transactional
    void getAllProductsByAverageRatingIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where averageRating is less than or equal to DEFAULT_AVERAGE_RATING
        defaultProductShouldBeFound("averageRating.lessThanOrEqual=" + DEFAULT_AVERAGE_RATING);

        // Get all the productList where averageRating is less than or equal to SMALLER_AVERAGE_RATING
        defaultProductShouldNotBeFound("averageRating.lessThanOrEqual=" + SMALLER_AVERAGE_RATING);
    }

    @Test
    @Transactional
    void getAllProductsByAverageRatingIsLessThanSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where averageRating is less than DEFAULT_AVERAGE_RATING
        defaultProductShouldNotBeFound("averageRating.lessThan=" + DEFAULT_AVERAGE_RATING);

        // Get all the productList where averageRating is less than (DEFAULT_AVERAGE_RATING + 1)
        defaultProductShouldBeFound("averageRating.lessThan=" + (DEFAULT_AVERAGE_RATING + 1));
    }

    @Test
    @Transactional
    void getAllProductsByAverageRatingIsGreaterThanSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where averageRating is greater than DEFAULT_AVERAGE_RATING
        defaultProductShouldNotBeFound("averageRating.greaterThan=" + DEFAULT_AVERAGE_RATING);

        // Get all the productList where averageRating is greater than SMALLER_AVERAGE_RATING
        defaultProductShouldBeFound("averageRating.greaterThan=" + SMALLER_AVERAGE_RATING);
    }

    @Test
    @Transactional
    void getAllProductsByTotalReviewsIsEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where totalReviews equals to DEFAULT_TOTAL_REVIEWS
        defaultProductShouldBeFound("totalReviews.equals=" + DEFAULT_TOTAL_REVIEWS);

        // Get all the productList where totalReviews equals to UPDATED_TOTAL_REVIEWS
        defaultProductShouldNotBeFound("totalReviews.equals=" + UPDATED_TOTAL_REVIEWS);
    }

    @Test
    @Transactional
    void getAllProductsByTotalReviewsIsInShouldWork() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where totalReviews in DEFAULT_TOTAL_REVIEWS or UPDATED_TOTAL_REVIEWS
        defaultProductShouldBeFound("totalReviews.in=" + DEFAULT_TOTAL_REVIEWS + "," + UPDATED_TOTAL_REVIEWS);

        // Get all the productList where totalReviews equals to UPDATED_TOTAL_REVIEWS
        defaultProductShouldNotBeFound("totalReviews.in=" + UPDATED_TOTAL_REVIEWS);
    }

    @Test
    @Transactional
    void getAllProductsByTotalReviewsIsNullOrNotNull() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where totalReviews is not null
        defaultProductShouldBeFound("totalReviews.specified=true");

        // Get all the productList where totalReviews is null
        defaultProductShouldNotBeFound("totalReviews.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByTotalReviewsIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where totalReviews is greater than or equal to DEFAULT_TOTAL_REVIEWS
        defaultProductShouldBeFound("totalReviews.greaterThanOrEqual=" + DEFAULT_TOTAL_REVIEWS);

        // Get all the productList where totalReviews is greater than or equal to UPDATED_TOTAL_REVIEWS
        defaultProductShouldNotBeFound("totalReviews.greaterThanOrEqual=" + UPDATED_TOTAL_REVIEWS);
    }

    @Test
    @Transactional
    void getAllProductsByTotalReviewsIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where totalReviews is less than or equal to DEFAULT_TOTAL_REVIEWS
        defaultProductShouldBeFound("totalReviews.lessThanOrEqual=" + DEFAULT_TOTAL_REVIEWS);

        // Get all the productList where totalReviews is less than or equal to SMALLER_TOTAL_REVIEWS
        defaultProductShouldNotBeFound("totalReviews.lessThanOrEqual=" + SMALLER_TOTAL_REVIEWS);
    }

    @Test
    @Transactional
    void getAllProductsByTotalReviewsIsLessThanSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where totalReviews is less than DEFAULT_TOTAL_REVIEWS
        defaultProductShouldNotBeFound("totalReviews.lessThan=" + DEFAULT_TOTAL_REVIEWS);

        // Get all the productList where totalReviews is less than UPDATED_TOTAL_REVIEWS
        defaultProductShouldBeFound("totalReviews.lessThan=" + UPDATED_TOTAL_REVIEWS);
    }

    @Test
    @Transactional
    void getAllProductsByTotalReviewsIsGreaterThanSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where totalReviews is greater than DEFAULT_TOTAL_REVIEWS
        defaultProductShouldNotBeFound("totalReviews.greaterThan=" + DEFAULT_TOTAL_REVIEWS);

        // Get all the productList where totalReviews is greater than SMALLER_TOTAL_REVIEWS
        defaultProductShouldBeFound("totalReviews.greaterThan=" + SMALLER_TOTAL_REVIEWS);
    }

    @Test
    @Transactional
    void getAllProductsByTotalSalesIsEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where totalSales equals to DEFAULT_TOTAL_SALES
        defaultProductShouldBeFound("totalSales.equals=" + DEFAULT_TOTAL_SALES);

        // Get all the productList where totalSales equals to UPDATED_TOTAL_SALES
        defaultProductShouldNotBeFound("totalSales.equals=" + UPDATED_TOTAL_SALES);
    }

    @Test
    @Transactional
    void getAllProductsByTotalSalesIsInShouldWork() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where totalSales in DEFAULT_TOTAL_SALES or UPDATED_TOTAL_SALES
        defaultProductShouldBeFound("totalSales.in=" + DEFAULT_TOTAL_SALES + "," + UPDATED_TOTAL_SALES);

        // Get all the productList where totalSales equals to UPDATED_TOTAL_SALES
        defaultProductShouldNotBeFound("totalSales.in=" + UPDATED_TOTAL_SALES);
    }

    @Test
    @Transactional
    void getAllProductsByTotalSalesIsNullOrNotNull() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where totalSales is not null
        defaultProductShouldBeFound("totalSales.specified=true");

        // Get all the productList where totalSales is null
        defaultProductShouldNotBeFound("totalSales.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByTotalSalesIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where totalSales is greater than or equal to DEFAULT_TOTAL_SALES
        defaultProductShouldBeFound("totalSales.greaterThanOrEqual=" + DEFAULT_TOTAL_SALES);

        // Get all the productList where totalSales is greater than or equal to UPDATED_TOTAL_SALES
        defaultProductShouldNotBeFound("totalSales.greaterThanOrEqual=" + UPDATED_TOTAL_SALES);
    }

    @Test
    @Transactional
    void getAllProductsByTotalSalesIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where totalSales is less than or equal to DEFAULT_TOTAL_SALES
        defaultProductShouldBeFound("totalSales.lessThanOrEqual=" + DEFAULT_TOTAL_SALES);

        // Get all the productList where totalSales is less than or equal to SMALLER_TOTAL_SALES
        defaultProductShouldNotBeFound("totalSales.lessThanOrEqual=" + SMALLER_TOTAL_SALES);
    }

    @Test
    @Transactional
    void getAllProductsByTotalSalesIsLessThanSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where totalSales is less than DEFAULT_TOTAL_SALES
        defaultProductShouldNotBeFound("totalSales.lessThan=" + DEFAULT_TOTAL_SALES);

        // Get all the productList where totalSales is less than UPDATED_TOTAL_SALES
        defaultProductShouldBeFound("totalSales.lessThan=" + UPDATED_TOTAL_SALES);
    }

    @Test
    @Transactional
    void getAllProductsByTotalSalesIsGreaterThanSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where totalSales is greater than DEFAULT_TOTAL_SALES
        defaultProductShouldNotBeFound("totalSales.greaterThan=" + DEFAULT_TOTAL_SALES);

        // Get all the productList where totalSales is greater than SMALLER_TOTAL_SALES
        defaultProductShouldBeFound("totalSales.greaterThan=" + SMALLER_TOTAL_SALES);
    }

    @Test
    @Transactional
    void getAllProductsByCreatedDateIsEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where createdDate equals to DEFAULT_CREATED_DATE
        defaultProductShouldBeFound("createdDate.equals=" + DEFAULT_CREATED_DATE);

        // Get all the productList where createdDate equals to UPDATED_CREATED_DATE
        defaultProductShouldNotBeFound("createdDate.equals=" + UPDATED_CREATED_DATE);
    }

    @Test
    @Transactional
    void getAllProductsByCreatedDateIsInShouldWork() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where createdDate in DEFAULT_CREATED_DATE or UPDATED_CREATED_DATE
        defaultProductShouldBeFound("createdDate.in=" + DEFAULT_CREATED_DATE + "," + UPDATED_CREATED_DATE);

        // Get all the productList where createdDate equals to UPDATED_CREATED_DATE
        defaultProductShouldNotBeFound("createdDate.in=" + UPDATED_CREATED_DATE);
    }

    @Test
    @Transactional
    void getAllProductsByCreatedDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where createdDate is not null
        defaultProductShouldBeFound("createdDate.specified=true");

        // Get all the productList where createdDate is null
        defaultProductShouldNotBeFound("createdDate.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByModifiedDateIsEqualToSomething() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where modifiedDate equals to DEFAULT_MODIFIED_DATE
        defaultProductShouldBeFound("modifiedDate.equals=" + DEFAULT_MODIFIED_DATE);

        // Get all the productList where modifiedDate equals to UPDATED_MODIFIED_DATE
        defaultProductShouldNotBeFound("modifiedDate.equals=" + UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void getAllProductsByModifiedDateIsInShouldWork() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where modifiedDate in DEFAULT_MODIFIED_DATE or UPDATED_MODIFIED_DATE
        defaultProductShouldBeFound("modifiedDate.in=" + DEFAULT_MODIFIED_DATE + "," + UPDATED_MODIFIED_DATE);

        // Get all the productList where modifiedDate equals to UPDATED_MODIFIED_DATE
        defaultProductShouldNotBeFound("modifiedDate.in=" + UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void getAllProductsByModifiedDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        // Get all the productList where modifiedDate is not null
        defaultProductShouldBeFound("modifiedDate.specified=true");

        // Get all the productList where modifiedDate is null
        defaultProductShouldNotBeFound("modifiedDate.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByMediaIsEqualToSomething() throws Exception {
        ProductMedia media;
        if (TestUtil.findAll(em, ProductMedia.class).isEmpty()) {
            productRepository.saveAndFlush(product);
            media = ProductMediaResourceIT.createEntity(em);
        } else {
            media = TestUtil.findAll(em, ProductMedia.class).get(0);
        }
        em.persist(media);
        em.flush();
        product.addMedia(media);
        productRepository.saveAndFlush(product);
        Long mediaId = media.getId();

        // Get all the productList where media equals to mediaId
        defaultProductShouldBeFound("mediaId.equals=" + mediaId);

        // Get all the productList where media equals to (mediaId + 1)
        defaultProductShouldNotBeFound("mediaId.equals=" + (mediaId + 1));
    }

    @Test
    @Transactional
    void getAllProductsByVariantsIsEqualToSomething() throws Exception {
        ProductVariant variants;
        if (TestUtil.findAll(em, ProductVariant.class).isEmpty()) {
            productRepository.saveAndFlush(product);
            variants = ProductVariantResourceIT.createEntity(em);
        } else {
            variants = TestUtil.findAll(em, ProductVariant.class).get(0);
        }
        em.persist(variants);
        em.flush();
        product.addVariants(variants);
        productRepository.saveAndFlush(product);
        Long variantsId = variants.getId();

        // Get all the productList where variants equals to variantsId
        defaultProductShouldBeFound("variantsId.equals=" + variantsId);

        // Get all the productList where variants equals to (variantsId + 1)
        defaultProductShouldNotBeFound("variantsId.equals=" + (variantsId + 1));
    }

    @Test
    @Transactional
    void getAllProductsByAttributesIsEqualToSomething() throws Exception {
        ProductAttribute attributes;
        if (TestUtil.findAll(em, ProductAttribute.class).isEmpty()) {
            productRepository.saveAndFlush(product);
            attributes = ProductAttributeResourceIT.createEntity(em);
        } else {
            attributes = TestUtil.findAll(em, ProductAttribute.class).get(0);
        }
        em.persist(attributes);
        em.flush();
        product.addAttributes(attributes);
        productRepository.saveAndFlush(product);
        Long attributesId = attributes.getId();

        // Get all the productList where attributes equals to attributesId
        defaultProductShouldBeFound("attributesId.equals=" + attributesId);

        // Get all the productList where attributes equals to (attributesId + 1)
        defaultProductShouldNotBeFound("attributesId.equals=" + (attributesId + 1));
    }

    @Test
    @Transactional
    void getAllProductsByInventoriesIsEqualToSomething() throws Exception {
        Inventory inventories;
        if (TestUtil.findAll(em, Inventory.class).isEmpty()) {
            productRepository.saveAndFlush(product);
            inventories = InventoryResourceIT.createEntity(em);
        } else {
            inventories = TestUtil.findAll(em, Inventory.class).get(0);
        }
        em.persist(inventories);
        em.flush();
        product.addInventories(inventories);
        productRepository.saveAndFlush(product);
        Long inventoriesId = inventories.getId();

        // Get all the productList where inventories equals to inventoriesId
        defaultProductShouldBeFound("inventoriesId.equals=" + inventoriesId);

        // Get all the productList where inventories equals to (inventoriesId + 1)
        defaultProductShouldNotBeFound("inventoriesId.equals=" + (inventoriesId + 1));
    }

    @Test
    @Transactional
    void getAllProductsByPricesIsEqualToSomething() throws Exception {
        ProductPrice prices;
        if (TestUtil.findAll(em, ProductPrice.class).isEmpty()) {
            productRepository.saveAndFlush(product);
            prices = ProductPriceResourceIT.createEntity(em);
        } else {
            prices = TestUtil.findAll(em, ProductPrice.class).get(0);
        }
        em.persist(prices);
        em.flush();
        product.addPrices(prices);
        productRepository.saveAndFlush(product);
        Long pricesId = prices.getId();

        // Get all the productList where prices equals to pricesId
        defaultProductShouldBeFound("pricesId.equals=" + pricesId);

        // Get all the productList where prices equals to (pricesId + 1)
        defaultProductShouldNotBeFound("pricesId.equals=" + (pricesId + 1));
    }

    @Test
    @Transactional
    void getAllProductsByAvailabilitiesIsEqualToSomething() throws Exception {
        ProductAvailability availabilities;
        if (TestUtil.findAll(em, ProductAvailability.class).isEmpty()) {
            productRepository.saveAndFlush(product);
            availabilities = ProductAvailabilityResourceIT.createEntity(em);
        } else {
            availabilities = TestUtil.findAll(em, ProductAvailability.class).get(0);
        }
        em.persist(availabilities);
        em.flush();
        product.addAvailabilities(availabilities);
        productRepository.saveAndFlush(product);
        Long availabilitiesId = availabilities.getId();

        // Get all the productList where availabilities equals to availabilitiesId
        defaultProductShouldBeFound("availabilitiesId.equals=" + availabilitiesId);

        // Get all the productList where availabilities equals to (availabilitiesId + 1)
        defaultProductShouldNotBeFound("availabilitiesId.equals=" + (availabilitiesId + 1));
    }

    @Test
    @Transactional
    void getAllProductsByRegionalInventoriesIsEqualToSomething() throws Exception {
        RegionalInventory regionalInventories;
        if (TestUtil.findAll(em, RegionalInventory.class).isEmpty()) {
            productRepository.saveAndFlush(product);
            regionalInventories = RegionalInventoryResourceIT.createEntity(em);
        } else {
            regionalInventories = TestUtil.findAll(em, RegionalInventory.class).get(0);
        }
        em.persist(regionalInventories);
        em.flush();
        product.addRegionalInventories(regionalInventories);
        productRepository.saveAndFlush(product);
        Long regionalInventoriesId = regionalInventories.getId();

        // Get all the productList where regionalInventories equals to regionalInventoriesId
        defaultProductShouldBeFound("regionalInventoriesId.equals=" + regionalInventoriesId);

        // Get all the productList where regionalInventories equals to (regionalInventoriesId + 1)
        defaultProductShouldNotBeFound("regionalInventoriesId.equals=" + (regionalInventoriesId + 1));
    }

    @Test
    @Transactional
    void getAllProductsByReviewsIsEqualToSomething() throws Exception {
        Review reviews;
        if (TestUtil.findAll(em, Review.class).isEmpty()) {
            productRepository.saveAndFlush(product);
            reviews = ReviewResourceIT.createEntity(em);
        } else {
            reviews = TestUtil.findAll(em, Review.class).get(0);
        }
        em.persist(reviews);
        em.flush();
        product.addReviews(reviews);
        productRepository.saveAndFlush(product);
        Long reviewsId = reviews.getId();

        // Get all the productList where reviews equals to reviewsId
        defaultProductShouldBeFound("reviewsId.equals=" + reviewsId);

        // Get all the productList where reviews equals to (reviewsId + 1)
        defaultProductShouldNotBeFound("reviewsId.equals=" + (reviewsId + 1));
    }

    @Test
    @Transactional
    void getAllProductsByCartItemsIsEqualToSomething() throws Exception {
        CartItem cartItems;
        if (TestUtil.findAll(em, CartItem.class).isEmpty()) {
            productRepository.saveAndFlush(product);
            cartItems = CartItemResourceIT.createEntity(em);
        } else {
            cartItems = TestUtil.findAll(em, CartItem.class).get(0);
        }
        em.persist(cartItems);
        em.flush();
        product.addCartItems(cartItems);
        productRepository.saveAndFlush(product);
        Long cartItemsId = cartItems.getId();

        // Get all the productList where cartItems equals to cartItemsId
        defaultProductShouldBeFound("cartItemsId.equals=" + cartItemsId);

        // Get all the productList where cartItems equals to (cartItemsId + 1)
        defaultProductShouldNotBeFound("cartItemsId.equals=" + (cartItemsId + 1));
    }

    @Test
    @Transactional
    void getAllProductsByWishlistItemsIsEqualToSomething() throws Exception {
        WishlistItem wishlistItems;
        if (TestUtil.findAll(em, WishlistItem.class).isEmpty()) {
            productRepository.saveAndFlush(product);
            wishlistItems = WishlistItemResourceIT.createEntity(em);
        } else {
            wishlistItems = TestUtil.findAll(em, WishlistItem.class).get(0);
        }
        em.persist(wishlistItems);
        em.flush();
        product.addWishlistItems(wishlistItems);
        productRepository.saveAndFlush(product);
        Long wishlistItemsId = wishlistItems.getId();

        // Get all the productList where wishlistItems equals to wishlistItemsId
        defaultProductShouldBeFound("wishlistItemsId.equals=" + wishlistItemsId);

        // Get all the productList where wishlistItems equals to (wishlistItemsId + 1)
        defaultProductShouldNotBeFound("wishlistItemsId.equals=" + (wishlistItemsId + 1));
    }

    @Test
    @Transactional
    void getAllProductsBySupportTicketsIsEqualToSomething() throws Exception {
        SupportTicket supportTickets;
        if (TestUtil.findAll(em, SupportTicket.class).isEmpty()) {
            productRepository.saveAndFlush(product);
            supportTickets = SupportTicketResourceIT.createEntity(em);
        } else {
            supportTickets = TestUtil.findAll(em, SupportTicket.class).get(0);
        }
        em.persist(supportTickets);
        em.flush();
        product.addSupportTickets(supportTickets);
        productRepository.saveAndFlush(product);
        Long supportTicketsId = supportTickets.getId();

        // Get all the productList where supportTickets equals to supportTicketsId
        defaultProductShouldBeFound("supportTicketsId.equals=" + supportTicketsId);

        // Get all the productList where supportTickets equals to (supportTicketsId + 1)
        defaultProductShouldNotBeFound("supportTicketsId.equals=" + (supportTicketsId + 1));
    }

    @Test
    @Transactional
    void getAllProductsByCreatedByIsEqualToSomething() throws Exception {
        User createdBy;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            productRepository.saveAndFlush(product);
            createdBy = UserResourceIT.createEntity(em);
        } else {
            createdBy = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(createdBy);
        em.flush();
        product.setCreatedBy(createdBy);
        productRepository.saveAndFlush(product);
        Long createdById = createdBy.getId();

        // Get all the productList where createdBy equals to createdById
        defaultProductShouldBeFound("createdById.equals=" + createdById);

        // Get all the productList where createdBy equals to (createdById + 1)
        defaultProductShouldNotBeFound("createdById.equals=" + (createdById + 1));
    }

    @Test
    @Transactional
    void getAllProductsByModifiedByIsEqualToSomething() throws Exception {
        User modifiedBy;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            productRepository.saveAndFlush(product);
            modifiedBy = UserResourceIT.createEntity(em);
        } else {
            modifiedBy = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(modifiedBy);
        em.flush();
        product.setModifiedBy(modifiedBy);
        productRepository.saveAndFlush(product);
        Long modifiedById = modifiedBy.getId();

        // Get all the productList where modifiedBy equals to modifiedById
        defaultProductShouldBeFound("modifiedById.equals=" + modifiedById);

        // Get all the productList where modifiedBy equals to (modifiedById + 1)
        defaultProductShouldNotBeFound("modifiedById.equals=" + (modifiedById + 1));
    }

    @Test
    @Transactional
    void getAllProductsByCategoryIsEqualToSomething() throws Exception {
        Category category;
        if (TestUtil.findAll(em, Category.class).isEmpty()) {
            productRepository.saveAndFlush(product);
            category = CategoryResourceIT.createEntity(em);
        } else {
            category = TestUtil.findAll(em, Category.class).get(0);
        }
        em.persist(category);
        em.flush();
        product.setCategory(category);
        productRepository.saveAndFlush(product);
        Long categoryId = category.getId();

        // Get all the productList where category equals to categoryId
        defaultProductShouldBeFound("categoryId.equals=" + categoryId);

        // Get all the productList where category equals to (categoryId + 1)
        defaultProductShouldNotBeFound("categoryId.equals=" + (categoryId + 1));
    }

    @Test
    @Transactional
    void getAllProductsByVendorIsEqualToSomething() throws Exception {
        Vendor vendor;
        if (TestUtil.findAll(em, Vendor.class).isEmpty()) {
            productRepository.saveAndFlush(product);
            vendor = VendorResourceIT.createEntity(em);
        } else {
            vendor = TestUtil.findAll(em, Vendor.class).get(0);
        }
        em.persist(vendor);
        em.flush();
        product.setVendor(vendor);
        productRepository.saveAndFlush(product);
        Long vendorId = vendor.getId();

        // Get all the productList where vendor equals to vendorId
        defaultProductShouldBeFound("vendorId.equals=" + vendorId);

        // Get all the productList where vendor equals to (vendorId + 1)
        defaultProductShouldNotBeFound("vendorId.equals=" + (vendorId + 1));
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultProductShouldBeFound(String filter) throws Exception {
        restProductMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(product.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION.toString())))
            .andExpect(jsonPath("$.[*].shortDescription").value(hasItem(DEFAULT_SHORT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].sku").value(hasItem(DEFAULT_SKU)))
            .andExpect(jsonPath("$.[*].barcode").value(hasItem(DEFAULT_BARCODE)))
            .andExpect(jsonPath("$.[*].price").value(hasItem(sameNumber(DEFAULT_PRICE))))
            .andExpect(jsonPath("$.[*].discountPrice").value(hasItem(sameNumber(DEFAULT_DISCOUNT_PRICE))))
            .andExpect(jsonPath("$.[*].weight").value(hasItem(DEFAULT_WEIGHT.doubleValue())))
            .andExpect(jsonPath("$.[*].dimensions").value(hasItem(DEFAULT_DIMENSIONS)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].isFeatured").value(hasItem(DEFAULT_IS_FEATURED.booleanValue())))
            .andExpect(jsonPath("$.[*].isDigital").value(hasItem(DEFAULT_IS_DIGITAL.booleanValue())))
            .andExpect(jsonPath("$.[*].isVirtual").value(hasItem(DEFAULT_IS_VIRTUAL.booleanValue())))
            .andExpect(jsonPath("$.[*].allowBackorder").value(hasItem(DEFAULT_ALLOW_BACKORDER.booleanValue())))
            .andExpect(jsonPath("$.[*].trackQuantity").value(hasItem(DEFAULT_TRACK_QUANTITY.booleanValue())))
            .andExpect(jsonPath("$.[*].minimumQuantity").value(hasItem(DEFAULT_MINIMUM_QUANTITY)))
            .andExpect(jsonPath("$.[*].maximumQuantity").value(hasItem(DEFAULT_MAXIMUM_QUANTITY)))
            .andExpect(jsonPath("$.[*].stockStatus").value(hasItem(DEFAULT_STOCK_STATUS.toString())))
            .andExpect(jsonPath("$.[*].visibility").value(hasItem(DEFAULT_VISIBILITY.toString())))
            .andExpect(jsonPath("$.[*].metaTitle").value(hasItem(DEFAULT_META_TITLE)))
            .andExpect(jsonPath("$.[*].metaDescription").value(hasItem(DEFAULT_META_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].metaKeywords").value(hasItem(DEFAULT_META_KEYWORDS)))
            .andExpect(jsonPath("$.[*].tags").value(hasItem(DEFAULT_TAGS)))
            .andExpect(jsonPath("$.[*].averageRating").value(hasItem(DEFAULT_AVERAGE_RATING.doubleValue())))
            .andExpect(jsonPath("$.[*].totalReviews").value(hasItem(DEFAULT_TOTAL_REVIEWS)))
            .andExpect(jsonPath("$.[*].totalSales").value(hasItem(DEFAULT_TOTAL_SALES)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));

        // Check, that the count call also returns 1
        restProductMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultProductShouldNotBeFound(String filter) throws Exception {
        restProductMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restProductMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingProduct() throws Exception {
        // Get the product
        restProductMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingProduct() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        int databaseSizeBeforeUpdate = productRepository.findAll().size();
        productSearchRepository.save(product);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productSearchRepository.findAll());

        // Update the product
        Product updatedProduct = productRepository.findById(product.getId()).get();
        // Disconnect from session so that the updates on updatedProduct are not directly saved in db
        em.detach(updatedProduct);
        updatedProduct
            .name(UPDATED_NAME)
            .description(UPDATED_DESCRIPTION)
            .shortDescription(UPDATED_SHORT_DESCRIPTION)
            .sku(UPDATED_SKU)
            .barcode(UPDATED_BARCODE)
            .price(UPDATED_PRICE)
            .discountPrice(UPDATED_DISCOUNT_PRICE)
            .weight(UPDATED_WEIGHT)
            .dimensions(UPDATED_DIMENSIONS)
            .isActive(UPDATED_IS_ACTIVE)
            .isFeatured(UPDATED_IS_FEATURED)
            .isDigital(UPDATED_IS_DIGITAL)
            .isVirtual(UPDATED_IS_VIRTUAL)
            .allowBackorder(UPDATED_ALLOW_BACKORDER)
            .trackQuantity(UPDATED_TRACK_QUANTITY)
            .minimumQuantity(UPDATED_MINIMUM_QUANTITY)
            .maximumQuantity(UPDATED_MAXIMUM_QUANTITY)
            .stockStatus(UPDATED_STOCK_STATUS)
            .visibility(UPDATED_VISIBILITY)
            .metaTitle(UPDATED_META_TITLE)
            .metaDescription(UPDATED_META_DESCRIPTION)
            .metaKeywords(UPDATED_META_KEYWORDS)
            .tags(UPDATED_TAGS)
            .averageRating(UPDATED_AVERAGE_RATING)
            .totalReviews(UPDATED_TOTAL_REVIEWS)
            .totalSales(UPDATED_TOTAL_SALES)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        ProductDTO productDTO = productMapper.toDto(updatedProduct);

        restProductMockMvc
            .perform(
                put(ENTITY_API_URL_ID, productDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productDTO))
            )
            .andExpect(status().isOk());

        // Validate the Product in the database
        List<Product> productList = productRepository.findAll();
        assertThat(productList).hasSize(databaseSizeBeforeUpdate);
        Product testProduct = productList.get(productList.size() - 1);
        assertThat(testProduct.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testProduct.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testProduct.getShortDescription()).isEqualTo(UPDATED_SHORT_DESCRIPTION);
        assertThat(testProduct.getSku()).isEqualTo(UPDATED_SKU);
        assertThat(testProduct.getBarcode()).isEqualTo(UPDATED_BARCODE);
        assertThat(testProduct.getPrice()).isEqualByComparingTo(UPDATED_PRICE);
        assertThat(testProduct.getDiscountPrice()).isEqualByComparingTo(UPDATED_DISCOUNT_PRICE);
        assertThat(testProduct.getWeight()).isEqualTo(UPDATED_WEIGHT);
        assertThat(testProduct.getDimensions()).isEqualTo(UPDATED_DIMENSIONS);
        assertThat(testProduct.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testProduct.getIsFeatured()).isEqualTo(UPDATED_IS_FEATURED);
        assertThat(testProduct.getIsDigital()).isEqualTo(UPDATED_IS_DIGITAL);
        assertThat(testProduct.getIsVirtual()).isEqualTo(UPDATED_IS_VIRTUAL);
        assertThat(testProduct.getAllowBackorder()).isEqualTo(UPDATED_ALLOW_BACKORDER);
        assertThat(testProduct.getTrackQuantity()).isEqualTo(UPDATED_TRACK_QUANTITY);
        assertThat(testProduct.getMinimumQuantity()).isEqualTo(UPDATED_MINIMUM_QUANTITY);
        assertThat(testProduct.getMaximumQuantity()).isEqualTo(UPDATED_MAXIMUM_QUANTITY);
        assertThat(testProduct.getStockStatus()).isEqualTo(UPDATED_STOCK_STATUS);
        assertThat(testProduct.getVisibility()).isEqualTo(UPDATED_VISIBILITY);
        assertThat(testProduct.getMetaTitle()).isEqualTo(UPDATED_META_TITLE);
        assertThat(testProduct.getMetaDescription()).isEqualTo(UPDATED_META_DESCRIPTION);
        assertThat(testProduct.getMetaKeywords()).isEqualTo(UPDATED_META_KEYWORDS);
        assertThat(testProduct.getTags()).isEqualTo(UPDATED_TAGS);
        assertThat(testProduct.getAverageRating()).isEqualTo(UPDATED_AVERAGE_RATING);
        assertThat(testProduct.getTotalReviews()).isEqualTo(UPDATED_TOTAL_REVIEWS);
        assertThat(testProduct.getTotalSales()).isEqualTo(UPDATED_TOTAL_SALES);
        assertThat(testProduct.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testProduct.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(productSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<Product> productSearchList = IterableUtils.toList(productSearchRepository.findAll());
                Product testProductSearch = productSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testProductSearch.getName()).isEqualTo(UPDATED_NAME);
                assertThat(testProductSearch.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
                assertThat(testProductSearch.getShortDescription()).isEqualTo(UPDATED_SHORT_DESCRIPTION);
                assertThat(testProductSearch.getSku()).isEqualTo(UPDATED_SKU);
                assertThat(testProductSearch.getBarcode()).isEqualTo(UPDATED_BARCODE);
                assertThat(testProductSearch.getPrice()).isEqualByComparingTo(UPDATED_PRICE);
                assertThat(testProductSearch.getDiscountPrice()).isEqualByComparingTo(UPDATED_DISCOUNT_PRICE);
                assertThat(testProductSearch.getWeight()).isEqualTo(UPDATED_WEIGHT);
                assertThat(testProductSearch.getDimensions()).isEqualTo(UPDATED_DIMENSIONS);
                assertThat(testProductSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testProductSearch.getIsFeatured()).isEqualTo(UPDATED_IS_FEATURED);
                assertThat(testProductSearch.getIsDigital()).isEqualTo(UPDATED_IS_DIGITAL);
                assertThat(testProductSearch.getIsVirtual()).isEqualTo(UPDATED_IS_VIRTUAL);
                assertThat(testProductSearch.getAllowBackorder()).isEqualTo(UPDATED_ALLOW_BACKORDER);
                assertThat(testProductSearch.getTrackQuantity()).isEqualTo(UPDATED_TRACK_QUANTITY);
                assertThat(testProductSearch.getMinimumQuantity()).isEqualTo(UPDATED_MINIMUM_QUANTITY);
                assertThat(testProductSearch.getMaximumQuantity()).isEqualTo(UPDATED_MAXIMUM_QUANTITY);
                assertThat(testProductSearch.getStockStatus()).isEqualTo(UPDATED_STOCK_STATUS);
                assertThat(testProductSearch.getVisibility()).isEqualTo(UPDATED_VISIBILITY);
                assertThat(testProductSearch.getMetaTitle()).isEqualTo(UPDATED_META_TITLE);
                assertThat(testProductSearch.getMetaDescription()).isEqualTo(UPDATED_META_DESCRIPTION);
                assertThat(testProductSearch.getMetaKeywords()).isEqualTo(UPDATED_META_KEYWORDS);
                assertThat(testProductSearch.getTags()).isEqualTo(UPDATED_TAGS);
                assertThat(testProductSearch.getAverageRating()).isEqualTo(UPDATED_AVERAGE_RATING);
                assertThat(testProductSearch.getTotalReviews()).isEqualTo(UPDATED_TOTAL_REVIEWS);
                assertThat(testProductSearch.getTotalSales()).isEqualTo(UPDATED_TOTAL_SALES);
                assertThat(testProductSearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testProductSearch.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
            });
    }

    @Test
    @Transactional
    void putNonExistingProduct() throws Exception {
        int databaseSizeBeforeUpdate = productRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productSearchRepository.findAll());
        product.setId(count.incrementAndGet());

        // Create the Product
        ProductDTO productDTO = productMapper.toDto(product);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restProductMockMvc
            .perform(
                put(ENTITY_API_URL_ID, productDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Product in the database
        List<Product> productList = productRepository.findAll();
        assertThat(productList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchProduct() throws Exception {
        int databaseSizeBeforeUpdate = productRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productSearchRepository.findAll());
        product.setId(count.incrementAndGet());

        // Create the Product
        ProductDTO productDTO = productMapper.toDto(product);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Product in the database
        List<Product> productList = productRepository.findAll();
        assertThat(productList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamProduct() throws Exception {
        int databaseSizeBeforeUpdate = productRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productSearchRepository.findAll());
        product.setId(count.incrementAndGet());

        // Create the Product
        ProductDTO productDTO = productMapper.toDto(product);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(productDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Product in the database
        List<Product> productList = productRepository.findAll();
        assertThat(productList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateProductWithPatch() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        int databaseSizeBeforeUpdate = productRepository.findAll().size();

        // Update the product using partial update
        Product partialUpdatedProduct = new Product();
        partialUpdatedProduct.setId(product.getId());

        partialUpdatedProduct
            .barcode(UPDATED_BARCODE)
            .price(UPDATED_PRICE)
            .isFeatured(UPDATED_IS_FEATURED)
            .allowBackorder(UPDATED_ALLOW_BACKORDER)
            .stockStatus(UPDATED_STOCK_STATUS)
            .visibility(UPDATED_VISIBILITY)
            .metaTitle(UPDATED_META_TITLE)
            .metaKeywords(UPDATED_META_KEYWORDS)
            .averageRating(UPDATED_AVERAGE_RATING)
            .totalSales(UPDATED_TOTAL_SALES)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restProductMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedProduct.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedProduct))
            )
            .andExpect(status().isOk());

        // Validate the Product in the database
        List<Product> productList = productRepository.findAll();
        assertThat(productList).hasSize(databaseSizeBeforeUpdate);
        Product testProduct = productList.get(productList.size() - 1);
        assertThat(testProduct.getName()).isEqualTo(DEFAULT_NAME);
        assertThat(testProduct.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testProduct.getShortDescription()).isEqualTo(DEFAULT_SHORT_DESCRIPTION);
        assertThat(testProduct.getSku()).isEqualTo(DEFAULT_SKU);
        assertThat(testProduct.getBarcode()).isEqualTo(UPDATED_BARCODE);
        assertThat(testProduct.getPrice()).isEqualByComparingTo(UPDATED_PRICE);
        assertThat(testProduct.getDiscountPrice()).isEqualByComparingTo(DEFAULT_DISCOUNT_PRICE);
        assertThat(testProduct.getWeight()).isEqualTo(DEFAULT_WEIGHT);
        assertThat(testProduct.getDimensions()).isEqualTo(DEFAULT_DIMENSIONS);
        assertThat(testProduct.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testProduct.getIsFeatured()).isEqualTo(UPDATED_IS_FEATURED);
        assertThat(testProduct.getIsDigital()).isEqualTo(DEFAULT_IS_DIGITAL);
        assertThat(testProduct.getIsVirtual()).isEqualTo(DEFAULT_IS_VIRTUAL);
        assertThat(testProduct.getAllowBackorder()).isEqualTo(UPDATED_ALLOW_BACKORDER);
        assertThat(testProduct.getTrackQuantity()).isEqualTo(DEFAULT_TRACK_QUANTITY);
        assertThat(testProduct.getMinimumQuantity()).isEqualTo(DEFAULT_MINIMUM_QUANTITY);
        assertThat(testProduct.getMaximumQuantity()).isEqualTo(DEFAULT_MAXIMUM_QUANTITY);
        assertThat(testProduct.getStockStatus()).isEqualTo(UPDATED_STOCK_STATUS);
        assertThat(testProduct.getVisibility()).isEqualTo(UPDATED_VISIBILITY);
        assertThat(testProduct.getMetaTitle()).isEqualTo(UPDATED_META_TITLE);
        assertThat(testProduct.getMetaDescription()).isEqualTo(DEFAULT_META_DESCRIPTION);
        assertThat(testProduct.getMetaKeywords()).isEqualTo(UPDATED_META_KEYWORDS);
        assertThat(testProduct.getTags()).isEqualTo(DEFAULT_TAGS);
        assertThat(testProduct.getAverageRating()).isEqualTo(UPDATED_AVERAGE_RATING);
        assertThat(testProduct.getTotalReviews()).isEqualTo(DEFAULT_TOTAL_REVIEWS);
        assertThat(testProduct.getTotalSales()).isEqualTo(UPDATED_TOTAL_SALES);
        assertThat(testProduct.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testProduct.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void fullUpdateProductWithPatch() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);

        int databaseSizeBeforeUpdate = productRepository.findAll().size();

        // Update the product using partial update
        Product partialUpdatedProduct = new Product();
        partialUpdatedProduct.setId(product.getId());

        partialUpdatedProduct
            .name(UPDATED_NAME)
            .description(UPDATED_DESCRIPTION)
            .shortDescription(UPDATED_SHORT_DESCRIPTION)
            .sku(UPDATED_SKU)
            .barcode(UPDATED_BARCODE)
            .price(UPDATED_PRICE)
            .discountPrice(UPDATED_DISCOUNT_PRICE)
            .weight(UPDATED_WEIGHT)
            .dimensions(UPDATED_DIMENSIONS)
            .isActive(UPDATED_IS_ACTIVE)
            .isFeatured(UPDATED_IS_FEATURED)
            .isDigital(UPDATED_IS_DIGITAL)
            .isVirtual(UPDATED_IS_VIRTUAL)
            .allowBackorder(UPDATED_ALLOW_BACKORDER)
            .trackQuantity(UPDATED_TRACK_QUANTITY)
            .minimumQuantity(UPDATED_MINIMUM_QUANTITY)
            .maximumQuantity(UPDATED_MAXIMUM_QUANTITY)
            .stockStatus(UPDATED_STOCK_STATUS)
            .visibility(UPDATED_VISIBILITY)
            .metaTitle(UPDATED_META_TITLE)
            .metaDescription(UPDATED_META_DESCRIPTION)
            .metaKeywords(UPDATED_META_KEYWORDS)
            .tags(UPDATED_TAGS)
            .averageRating(UPDATED_AVERAGE_RATING)
            .totalReviews(UPDATED_TOTAL_REVIEWS)
            .totalSales(UPDATED_TOTAL_SALES)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restProductMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedProduct.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedProduct))
            )
            .andExpect(status().isOk());

        // Validate the Product in the database
        List<Product> productList = productRepository.findAll();
        assertThat(productList).hasSize(databaseSizeBeforeUpdate);
        Product testProduct = productList.get(productList.size() - 1);
        assertThat(testProduct.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testProduct.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testProduct.getShortDescription()).isEqualTo(UPDATED_SHORT_DESCRIPTION);
        assertThat(testProduct.getSku()).isEqualTo(UPDATED_SKU);
        assertThat(testProduct.getBarcode()).isEqualTo(UPDATED_BARCODE);
        assertThat(testProduct.getPrice()).isEqualByComparingTo(UPDATED_PRICE);
        assertThat(testProduct.getDiscountPrice()).isEqualByComparingTo(UPDATED_DISCOUNT_PRICE);
        assertThat(testProduct.getWeight()).isEqualTo(UPDATED_WEIGHT);
        assertThat(testProduct.getDimensions()).isEqualTo(UPDATED_DIMENSIONS);
        assertThat(testProduct.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testProduct.getIsFeatured()).isEqualTo(UPDATED_IS_FEATURED);
        assertThat(testProduct.getIsDigital()).isEqualTo(UPDATED_IS_DIGITAL);
        assertThat(testProduct.getIsVirtual()).isEqualTo(UPDATED_IS_VIRTUAL);
        assertThat(testProduct.getAllowBackorder()).isEqualTo(UPDATED_ALLOW_BACKORDER);
        assertThat(testProduct.getTrackQuantity()).isEqualTo(UPDATED_TRACK_QUANTITY);
        assertThat(testProduct.getMinimumQuantity()).isEqualTo(UPDATED_MINIMUM_QUANTITY);
        assertThat(testProduct.getMaximumQuantity()).isEqualTo(UPDATED_MAXIMUM_QUANTITY);
        assertThat(testProduct.getStockStatus()).isEqualTo(UPDATED_STOCK_STATUS);
        assertThat(testProduct.getVisibility()).isEqualTo(UPDATED_VISIBILITY);
        assertThat(testProduct.getMetaTitle()).isEqualTo(UPDATED_META_TITLE);
        assertThat(testProduct.getMetaDescription()).isEqualTo(UPDATED_META_DESCRIPTION);
        assertThat(testProduct.getMetaKeywords()).isEqualTo(UPDATED_META_KEYWORDS);
        assertThat(testProduct.getTags()).isEqualTo(UPDATED_TAGS);
        assertThat(testProduct.getAverageRating()).isEqualTo(UPDATED_AVERAGE_RATING);
        assertThat(testProduct.getTotalReviews()).isEqualTo(UPDATED_TOTAL_REVIEWS);
        assertThat(testProduct.getTotalSales()).isEqualTo(UPDATED_TOTAL_SALES);
        assertThat(testProduct.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testProduct.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void patchNonExistingProduct() throws Exception {
        int databaseSizeBeforeUpdate = productRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productSearchRepository.findAll());
        product.setId(count.incrementAndGet());

        // Create the Product
        ProductDTO productDTO = productMapper.toDto(product);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restProductMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, productDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(productDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Product in the database
        List<Product> productList = productRepository.findAll();
        assertThat(productList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchProduct() throws Exception {
        int databaseSizeBeforeUpdate = productRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productSearchRepository.findAll());
        product.setId(count.incrementAndGet());

        // Create the Product
        ProductDTO productDTO = productMapper.toDto(product);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(productDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Product in the database
        List<Product> productList = productRepository.findAll();
        assertThat(productList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamProduct() throws Exception {
        int databaseSizeBeforeUpdate = productRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productSearchRepository.findAll());
        product.setId(count.incrementAndGet());

        // Create the Product
        ProductDTO productDTO = productMapper.toDto(product);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductMockMvc
            .perform(
                patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(TestUtil.convertObjectToJsonBytes(productDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the Product in the database
        List<Product> productList = productRepository.findAll();
        assertThat(productList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteProduct() throws Exception {
        // Initialize the database
        productRepository.saveAndFlush(product);
        productRepository.save(product);
        productSearchRepository.save(product);

        int databaseSizeBeforeDelete = productRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the product
        restProductMockMvc
            .perform(delete(ENTITY_API_URL_ID, product.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<Product> productList = productRepository.findAll();
        assertThat(productList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchProduct() throws Exception {
        // Initialize the database
        product = productRepository.saveAndFlush(product);
        productSearchRepository.save(product);

        // Search the product
        restProductMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + product.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(product.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION.toString())))
            .andExpect(jsonPath("$.[*].shortDescription").value(hasItem(DEFAULT_SHORT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].sku").value(hasItem(DEFAULT_SKU)))
            .andExpect(jsonPath("$.[*].barcode").value(hasItem(DEFAULT_BARCODE)))
            .andExpect(jsonPath("$.[*].price").value(hasItem(sameNumber(DEFAULT_PRICE))))
            .andExpect(jsonPath("$.[*].discountPrice").value(hasItem(sameNumber(DEFAULT_DISCOUNT_PRICE))))
            .andExpect(jsonPath("$.[*].weight").value(hasItem(DEFAULT_WEIGHT.doubleValue())))
            .andExpect(jsonPath("$.[*].dimensions").value(hasItem(DEFAULT_DIMENSIONS)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].isFeatured").value(hasItem(DEFAULT_IS_FEATURED.booleanValue())))
            .andExpect(jsonPath("$.[*].isDigital").value(hasItem(DEFAULT_IS_DIGITAL.booleanValue())))
            .andExpect(jsonPath("$.[*].isVirtual").value(hasItem(DEFAULT_IS_VIRTUAL.booleanValue())))
            .andExpect(jsonPath("$.[*].allowBackorder").value(hasItem(DEFAULT_ALLOW_BACKORDER.booleanValue())))
            .andExpect(jsonPath("$.[*].trackQuantity").value(hasItem(DEFAULT_TRACK_QUANTITY.booleanValue())))
            .andExpect(jsonPath("$.[*].minimumQuantity").value(hasItem(DEFAULT_MINIMUM_QUANTITY)))
            .andExpect(jsonPath("$.[*].maximumQuantity").value(hasItem(DEFAULT_MAXIMUM_QUANTITY)))
            .andExpect(jsonPath("$.[*].stockStatus").value(hasItem(DEFAULT_STOCK_STATUS.toString())))
            .andExpect(jsonPath("$.[*].visibility").value(hasItem(DEFAULT_VISIBILITY.toString())))
            .andExpect(jsonPath("$.[*].metaTitle").value(hasItem(DEFAULT_META_TITLE)))
            .andExpect(jsonPath("$.[*].metaDescription").value(hasItem(DEFAULT_META_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].metaKeywords").value(hasItem(DEFAULT_META_KEYWORDS)))
            .andExpect(jsonPath("$.[*].tags").value(hasItem(DEFAULT_TAGS)))
            .andExpect(jsonPath("$.[*].averageRating").value(hasItem(DEFAULT_AVERAGE_RATING.doubleValue())))
            .andExpect(jsonPath("$.[*].totalReviews").value(hasItem(DEFAULT_TOTAL_REVIEWS)))
            .andExpect(jsonPath("$.[*].totalSales").value(hasItem(DEFAULT_TOTAL_SALES)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }
}
