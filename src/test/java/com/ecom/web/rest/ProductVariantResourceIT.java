package com.ecom.web.rest;

import static com.ecom.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.ProductVariant;
import com.ecom.domain.User;
import com.ecom.repository.ProductVariantRepository;
import com.ecom.repository.search.ProductVariantSearchRepository;
import com.ecom.service.dto.ProductVariantDTO;
import com.ecom.service.mapper.ProductVariantMapper;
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
 * Integration tests for the {@link ProductVariantResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ProductVariantResourceIT {

    private static final String DEFAULT_SKU = "AAAAAAAAAA";
    private static final String UPDATED_SKU = "BBBBBBBBBB";

    private static final BigDecimal DEFAULT_PRICE = new BigDecimal(0);
    private static final BigDecimal UPDATED_PRICE = new BigDecimal(1);

    private static final BigDecimal DEFAULT_DISCOUNT_PRICE = new BigDecimal(0);
    private static final BigDecimal UPDATED_DISCOUNT_PRICE = new BigDecimal(1);

    private static final Integer DEFAULT_STOCK_QUANTITY = 0;
    private static final Integer UPDATED_STOCK_QUANTITY = 1;

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final String DEFAULT_VARIANT_VALUES = "AAAAAAAAAA";
    private static final String UPDATED_VARIANT_VALUES = "BBBBBBBBBB";

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_MODIFIED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_MODIFIED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/product-variants";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/product-variants";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ProductVariantRepository productVariantRepository;

    @Autowired
    private ProductVariantMapper productVariantMapper;

    @Autowired
    private ProductVariantSearchRepository productVariantSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restProductVariantMockMvc;

    private ProductVariant productVariant;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ProductVariant createEntity(EntityManager em) {
        ProductVariant productVariant = new ProductVariant()
            .sku(DEFAULT_SKU)
            .price(DEFAULT_PRICE)
            .discountPrice(DEFAULT_DISCOUNT_PRICE)
            .stockQuantity(DEFAULT_STOCK_QUANTITY)
            .isActive(DEFAULT_IS_ACTIVE)
            .variantValues(DEFAULT_VARIANT_VALUES)
            .createdDate(DEFAULT_CREATED_DATE)
            .modifiedDate(DEFAULT_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        productVariant.setCreatedBy(user);
        return productVariant;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ProductVariant createUpdatedEntity(EntityManager em) {
        ProductVariant productVariant = new ProductVariant()
            .sku(UPDATED_SKU)
            .price(UPDATED_PRICE)
            .discountPrice(UPDATED_DISCOUNT_PRICE)
            .stockQuantity(UPDATED_STOCK_QUANTITY)
            .isActive(UPDATED_IS_ACTIVE)
            .variantValues(UPDATED_VARIANT_VALUES)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        productVariant.setCreatedBy(user);
        return productVariant;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        productVariantSearchRepository.deleteAll();
        assertThat(productVariantSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        productVariant = createEntity(em);
    }

    @Test
    @Transactional
    void createProductVariant() throws Exception {
        int databaseSizeBeforeCreate = productVariantRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productVariantSearchRepository.findAll());
        // Create the ProductVariant
        ProductVariantDTO productVariantDTO = productVariantMapper.toDto(productVariant);
        restProductVariantMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(productVariantDTO))
            )
            .andExpect(status().isCreated());

        // Validate the ProductVariant in the database
        List<ProductVariant> productVariantList = productVariantRepository.findAll();
        assertThat(productVariantList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(productVariantSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        ProductVariant testProductVariant = productVariantList.get(productVariantList.size() - 1);
        assertThat(testProductVariant.getSku()).isEqualTo(DEFAULT_SKU);
        assertThat(testProductVariant.getPrice()).isEqualByComparingTo(DEFAULT_PRICE);
        assertThat(testProductVariant.getDiscountPrice()).isEqualByComparingTo(DEFAULT_DISCOUNT_PRICE);
        assertThat(testProductVariant.getStockQuantity()).isEqualTo(DEFAULT_STOCK_QUANTITY);
        assertThat(testProductVariant.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testProductVariant.getVariantValues()).isEqualTo(DEFAULT_VARIANT_VALUES);
        assertThat(testProductVariant.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testProductVariant.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void createProductVariantWithExistingId() throws Exception {
        // Create the ProductVariant with an existing ID
        productVariant.setId(1L);
        ProductVariantDTO productVariantDTO = productVariantMapper.toDto(productVariant);

        int databaseSizeBeforeCreate = productVariantRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productVariantSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restProductVariantMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(productVariantDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductVariant in the database
        List<ProductVariant> productVariantList = productVariantRepository.findAll();
        assertThat(productVariantList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productVariantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkSkuIsRequired() throws Exception {
        int databaseSizeBeforeTest = productVariantRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productVariantSearchRepository.findAll());
        // set the field null
        productVariant.setSku(null);

        // Create the ProductVariant, which fails.
        ProductVariantDTO productVariantDTO = productVariantMapper.toDto(productVariant);

        restProductVariantMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(productVariantDTO))
            )
            .andExpect(status().isBadRequest());

        List<ProductVariant> productVariantList = productVariantRepository.findAll();
        assertThat(productVariantList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productVariantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkPriceIsRequired() throws Exception {
        int databaseSizeBeforeTest = productVariantRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productVariantSearchRepository.findAll());
        // set the field null
        productVariant.setPrice(null);

        // Create the ProductVariant, which fails.
        ProductVariantDTO productVariantDTO = productVariantMapper.toDto(productVariant);

        restProductVariantMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(productVariantDTO))
            )
            .andExpect(status().isBadRequest());

        List<ProductVariant> productVariantList = productVariantRepository.findAll();
        assertThat(productVariantList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productVariantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = productVariantRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productVariantSearchRepository.findAll());
        // set the field null
        productVariant.setIsActive(null);

        // Create the ProductVariant, which fails.
        ProductVariantDTO productVariantDTO = productVariantMapper.toDto(productVariant);

        restProductVariantMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(productVariantDTO))
            )
            .andExpect(status().isBadRequest());

        List<ProductVariant> productVariantList = productVariantRepository.findAll();
        assertThat(productVariantList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productVariantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = productVariantRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productVariantSearchRepository.findAll());
        // set the field null
        productVariant.setCreatedDate(null);

        // Create the ProductVariant, which fails.
        ProductVariantDTO productVariantDTO = productVariantMapper.toDto(productVariant);

        restProductVariantMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(productVariantDTO))
            )
            .andExpect(status().isBadRequest());

        List<ProductVariant> productVariantList = productVariantRepository.findAll();
        assertThat(productVariantList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productVariantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllProductVariants() throws Exception {
        // Initialize the database
        productVariantRepository.saveAndFlush(productVariant);

        // Get all the productVariantList
        restProductVariantMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(productVariant.getId().intValue())))
            .andExpect(jsonPath("$.[*].sku").value(hasItem(DEFAULT_SKU)))
            .andExpect(jsonPath("$.[*].price").value(hasItem(sameNumber(DEFAULT_PRICE))))
            .andExpect(jsonPath("$.[*].discountPrice").value(hasItem(sameNumber(DEFAULT_DISCOUNT_PRICE))))
            .andExpect(jsonPath("$.[*].stockQuantity").value(hasItem(DEFAULT_STOCK_QUANTITY)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].variantValues").value(hasItem(DEFAULT_VARIANT_VALUES)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }

    @Test
    @Transactional
    void getProductVariant() throws Exception {
        // Initialize the database
        productVariantRepository.saveAndFlush(productVariant);

        // Get the productVariant
        restProductVariantMockMvc
            .perform(get(ENTITY_API_URL_ID, productVariant.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(productVariant.getId().intValue()))
            .andExpect(jsonPath("$.sku").value(DEFAULT_SKU))
            .andExpect(jsonPath("$.price").value(sameNumber(DEFAULT_PRICE)))
            .andExpect(jsonPath("$.discountPrice").value(sameNumber(DEFAULT_DISCOUNT_PRICE)))
            .andExpect(jsonPath("$.stockQuantity").value(DEFAULT_STOCK_QUANTITY))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.variantValues").value(DEFAULT_VARIANT_VALUES))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.modifiedDate").value(DEFAULT_MODIFIED_DATE.toString()));
    }

    @Test
    @Transactional
    void getNonExistingProductVariant() throws Exception {
        // Get the productVariant
        restProductVariantMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingProductVariant() throws Exception {
        // Initialize the database
        productVariantRepository.saveAndFlush(productVariant);

        int databaseSizeBeforeUpdate = productVariantRepository.findAll().size();
        productVariantSearchRepository.save(productVariant);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productVariantSearchRepository.findAll());

        // Update the productVariant
        ProductVariant updatedProductVariant = productVariantRepository.findById(productVariant.getId()).get();
        // Disconnect from session so that the updates on updatedProductVariant are not directly saved in db
        em.detach(updatedProductVariant);
        updatedProductVariant
            .sku(UPDATED_SKU)
            .price(UPDATED_PRICE)
            .discountPrice(UPDATED_DISCOUNT_PRICE)
            .stockQuantity(UPDATED_STOCK_QUANTITY)
            .isActive(UPDATED_IS_ACTIVE)
            .variantValues(UPDATED_VARIANT_VALUES)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        ProductVariantDTO productVariantDTO = productVariantMapper.toDto(updatedProductVariant);

        restProductVariantMockMvc
            .perform(
                put(ENTITY_API_URL_ID, productVariantDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productVariantDTO))
            )
            .andExpect(status().isOk());

        // Validate the ProductVariant in the database
        List<ProductVariant> productVariantList = productVariantRepository.findAll();
        assertThat(productVariantList).hasSize(databaseSizeBeforeUpdate);
        ProductVariant testProductVariant = productVariantList.get(productVariantList.size() - 1);
        assertThat(testProductVariant.getSku()).isEqualTo(UPDATED_SKU);
        assertThat(testProductVariant.getPrice()).isEqualByComparingTo(UPDATED_PRICE);
        assertThat(testProductVariant.getDiscountPrice()).isEqualByComparingTo(UPDATED_DISCOUNT_PRICE);
        assertThat(testProductVariant.getStockQuantity()).isEqualTo(UPDATED_STOCK_QUANTITY);
        assertThat(testProductVariant.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testProductVariant.getVariantValues()).isEqualTo(UPDATED_VARIANT_VALUES);
        assertThat(testProductVariant.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testProductVariant.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(productVariantSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<ProductVariant> productVariantSearchList = IterableUtils.toList(productVariantSearchRepository.findAll());
                ProductVariant testProductVariantSearch = productVariantSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testProductVariantSearch.getSku()).isEqualTo(UPDATED_SKU);
                assertThat(testProductVariantSearch.getPrice()).isEqualByComparingTo(UPDATED_PRICE);
                assertThat(testProductVariantSearch.getDiscountPrice()).isEqualByComparingTo(UPDATED_DISCOUNT_PRICE);
                assertThat(testProductVariantSearch.getStockQuantity()).isEqualTo(UPDATED_STOCK_QUANTITY);
                assertThat(testProductVariantSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testProductVariantSearch.getVariantValues()).isEqualTo(UPDATED_VARIANT_VALUES);
                assertThat(testProductVariantSearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testProductVariantSearch.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
            });
    }

    @Test
    @Transactional
    void putNonExistingProductVariant() throws Exception {
        int databaseSizeBeforeUpdate = productVariantRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productVariantSearchRepository.findAll());
        productVariant.setId(count.incrementAndGet());

        // Create the ProductVariant
        ProductVariantDTO productVariantDTO = productVariantMapper.toDto(productVariant);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restProductVariantMockMvc
            .perform(
                put(ENTITY_API_URL_ID, productVariantDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productVariantDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductVariant in the database
        List<ProductVariant> productVariantList = productVariantRepository.findAll();
        assertThat(productVariantList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productVariantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchProductVariant() throws Exception {
        int databaseSizeBeforeUpdate = productVariantRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productVariantSearchRepository.findAll());
        productVariant.setId(count.incrementAndGet());

        // Create the ProductVariant
        ProductVariantDTO productVariantDTO = productVariantMapper.toDto(productVariant);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductVariantMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productVariantDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductVariant in the database
        List<ProductVariant> productVariantList = productVariantRepository.findAll();
        assertThat(productVariantList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productVariantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamProductVariant() throws Exception {
        int databaseSizeBeforeUpdate = productVariantRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productVariantSearchRepository.findAll());
        productVariant.setId(count.incrementAndGet());

        // Create the ProductVariant
        ProductVariantDTO productVariantDTO = productVariantMapper.toDto(productVariant);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductVariantMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(productVariantDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the ProductVariant in the database
        List<ProductVariant> productVariantList = productVariantRepository.findAll();
        assertThat(productVariantList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productVariantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateProductVariantWithPatch() throws Exception {
        // Initialize the database
        productVariantRepository.saveAndFlush(productVariant);

        int databaseSizeBeforeUpdate = productVariantRepository.findAll().size();

        // Update the productVariant using partial update
        ProductVariant partialUpdatedProductVariant = new ProductVariant();
        partialUpdatedProductVariant.setId(productVariant.getId());

        partialUpdatedProductVariant.price(UPDATED_PRICE).stockQuantity(UPDATED_STOCK_QUANTITY).modifiedDate(UPDATED_MODIFIED_DATE);

        restProductVariantMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedProductVariant.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedProductVariant))
            )
            .andExpect(status().isOk());

        // Validate the ProductVariant in the database
        List<ProductVariant> productVariantList = productVariantRepository.findAll();
        assertThat(productVariantList).hasSize(databaseSizeBeforeUpdate);
        ProductVariant testProductVariant = productVariantList.get(productVariantList.size() - 1);
        assertThat(testProductVariant.getSku()).isEqualTo(DEFAULT_SKU);
        assertThat(testProductVariant.getPrice()).isEqualByComparingTo(UPDATED_PRICE);
        assertThat(testProductVariant.getDiscountPrice()).isEqualByComparingTo(DEFAULT_DISCOUNT_PRICE);
        assertThat(testProductVariant.getStockQuantity()).isEqualTo(UPDATED_STOCK_QUANTITY);
        assertThat(testProductVariant.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testProductVariant.getVariantValues()).isEqualTo(DEFAULT_VARIANT_VALUES);
        assertThat(testProductVariant.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testProductVariant.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void fullUpdateProductVariantWithPatch() throws Exception {
        // Initialize the database
        productVariantRepository.saveAndFlush(productVariant);

        int databaseSizeBeforeUpdate = productVariantRepository.findAll().size();

        // Update the productVariant using partial update
        ProductVariant partialUpdatedProductVariant = new ProductVariant();
        partialUpdatedProductVariant.setId(productVariant.getId());

        partialUpdatedProductVariant
            .sku(UPDATED_SKU)
            .price(UPDATED_PRICE)
            .discountPrice(UPDATED_DISCOUNT_PRICE)
            .stockQuantity(UPDATED_STOCK_QUANTITY)
            .isActive(UPDATED_IS_ACTIVE)
            .variantValues(UPDATED_VARIANT_VALUES)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restProductVariantMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedProductVariant.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedProductVariant))
            )
            .andExpect(status().isOk());

        // Validate the ProductVariant in the database
        List<ProductVariant> productVariantList = productVariantRepository.findAll();
        assertThat(productVariantList).hasSize(databaseSizeBeforeUpdate);
        ProductVariant testProductVariant = productVariantList.get(productVariantList.size() - 1);
        assertThat(testProductVariant.getSku()).isEqualTo(UPDATED_SKU);
        assertThat(testProductVariant.getPrice()).isEqualByComparingTo(UPDATED_PRICE);
        assertThat(testProductVariant.getDiscountPrice()).isEqualByComparingTo(UPDATED_DISCOUNT_PRICE);
        assertThat(testProductVariant.getStockQuantity()).isEqualTo(UPDATED_STOCK_QUANTITY);
        assertThat(testProductVariant.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testProductVariant.getVariantValues()).isEqualTo(UPDATED_VARIANT_VALUES);
        assertThat(testProductVariant.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testProductVariant.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void patchNonExistingProductVariant() throws Exception {
        int databaseSizeBeforeUpdate = productVariantRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productVariantSearchRepository.findAll());
        productVariant.setId(count.incrementAndGet());

        // Create the ProductVariant
        ProductVariantDTO productVariantDTO = productVariantMapper.toDto(productVariant);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restProductVariantMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, productVariantDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(productVariantDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductVariant in the database
        List<ProductVariant> productVariantList = productVariantRepository.findAll();
        assertThat(productVariantList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productVariantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchProductVariant() throws Exception {
        int databaseSizeBeforeUpdate = productVariantRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productVariantSearchRepository.findAll());
        productVariant.setId(count.incrementAndGet());

        // Create the ProductVariant
        ProductVariantDTO productVariantDTO = productVariantMapper.toDto(productVariant);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductVariantMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(productVariantDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductVariant in the database
        List<ProductVariant> productVariantList = productVariantRepository.findAll();
        assertThat(productVariantList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productVariantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamProductVariant() throws Exception {
        int databaseSizeBeforeUpdate = productVariantRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productVariantSearchRepository.findAll());
        productVariant.setId(count.incrementAndGet());

        // Create the ProductVariant
        ProductVariantDTO productVariantDTO = productVariantMapper.toDto(productVariant);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductVariantMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(productVariantDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the ProductVariant in the database
        List<ProductVariant> productVariantList = productVariantRepository.findAll();
        assertThat(productVariantList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productVariantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteProductVariant() throws Exception {
        // Initialize the database
        productVariantRepository.saveAndFlush(productVariant);
        productVariantRepository.save(productVariant);
        productVariantSearchRepository.save(productVariant);

        int databaseSizeBeforeDelete = productVariantRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productVariantSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the productVariant
        restProductVariantMockMvc
            .perform(delete(ENTITY_API_URL_ID, productVariant.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<ProductVariant> productVariantList = productVariantRepository.findAll();
        assertThat(productVariantList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productVariantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchProductVariant() throws Exception {
        // Initialize the database
        productVariant = productVariantRepository.saveAndFlush(productVariant);
        productVariantSearchRepository.save(productVariant);

        // Search the productVariant
        restProductVariantMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + productVariant.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(productVariant.getId().intValue())))
            .andExpect(jsonPath("$.[*].sku").value(hasItem(DEFAULT_SKU)))
            .andExpect(jsonPath("$.[*].price").value(hasItem(sameNumber(DEFAULT_PRICE))))
            .andExpect(jsonPath("$.[*].discountPrice").value(hasItem(sameNumber(DEFAULT_DISCOUNT_PRICE))))
            .andExpect(jsonPath("$.[*].stockQuantity").value(hasItem(DEFAULT_STOCK_QUANTITY)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].variantValues").value(hasItem(DEFAULT_VARIANT_VALUES)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }
}
