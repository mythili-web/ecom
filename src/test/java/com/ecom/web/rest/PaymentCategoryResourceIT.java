package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.PaymentCategory;
import com.ecom.domain.User;
import com.ecom.repository.PaymentCategoryRepository;
import com.ecom.repository.search.PaymentCategorySearchRepository;
import com.ecom.service.dto.PaymentCategoryDTO;
import com.ecom.service.mapper.PaymentCategoryMapper;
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
 * Integration tests for the {@link PaymentCategoryResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class PaymentCategoryResourceIT {

    private static final String DEFAULT_CODE = "AAAAAAAAAA";
    private static final String UPDATED_CODE = "BBBBBBBBBB";

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_DISPLAY_NAME = "AAAAAAAAAA";
    private static final String UPDATED_DISPLAY_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final String DEFAULT_ICON = "AAAAAAAAAA";
    private static final String UPDATED_ICON = "BBBBBBBBBB";

    private static final String DEFAULT_COLOR = "AAAAAAAAAA";
    private static final String UPDATED_COLOR = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final Integer DEFAULT_SORT_ORDER = 1;
    private static final Integer UPDATED_SORT_ORDER = 2;

    private static final Boolean DEFAULT_IS_POPULAR = false;
    private static final Boolean UPDATED_IS_POPULAR = true;

    private static final Boolean DEFAULT_REGION_SPECIFIC = false;
    private static final Boolean UPDATED_REGION_SPECIFIC = true;

    private static final String DEFAULT_SUPPORTED_REGIONS = "AAAAAAAAAA";
    private static final String UPDATED_SUPPORTED_REGIONS = "BBBBBBBBBB";

    private static final Instant DEFAULT_CREATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_UPDATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_UPDATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/payment-categories";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/payment-categories";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private PaymentCategoryRepository paymentCategoryRepository;

    @Autowired
    private PaymentCategoryMapper paymentCategoryMapper;

    @Autowired
    private PaymentCategorySearchRepository paymentCategorySearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restPaymentCategoryMockMvc;

    private PaymentCategory paymentCategory;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static PaymentCategory createEntity(EntityManager em) {
        PaymentCategory paymentCategory = new PaymentCategory()
            .code(DEFAULT_CODE)
            .name(DEFAULT_NAME)
            .displayName(DEFAULT_DISPLAY_NAME)
            .description(DEFAULT_DESCRIPTION)
            .icon(DEFAULT_ICON)
            .color(DEFAULT_COLOR)
            .isActive(DEFAULT_IS_ACTIVE)
            .sortOrder(DEFAULT_SORT_ORDER)
            .isPopular(DEFAULT_IS_POPULAR)
            .regionSpecific(DEFAULT_REGION_SPECIFIC)
            .supportedRegions(DEFAULT_SUPPORTED_REGIONS)
            .createdAt(DEFAULT_CREATED_AT)
            .updatedAt(DEFAULT_UPDATED_AT);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        paymentCategory.setCreatedBy(user);
        return paymentCategory;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static PaymentCategory createUpdatedEntity(EntityManager em) {
        PaymentCategory paymentCategory = new PaymentCategory()
            .code(UPDATED_CODE)
            .name(UPDATED_NAME)
            .displayName(UPDATED_DISPLAY_NAME)
            .description(UPDATED_DESCRIPTION)
            .icon(UPDATED_ICON)
            .color(UPDATED_COLOR)
            .isActive(UPDATED_IS_ACTIVE)
            .sortOrder(UPDATED_SORT_ORDER)
            .isPopular(UPDATED_IS_POPULAR)
            .regionSpecific(UPDATED_REGION_SPECIFIC)
            .supportedRegions(UPDATED_SUPPORTED_REGIONS)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        paymentCategory.setCreatedBy(user);
        return paymentCategory;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        paymentCategorySearchRepository.deleteAll();
        assertThat(paymentCategorySearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        paymentCategory = createEntity(em);
    }

    @Test
    @Transactional
    void createPaymentCategory() throws Exception {
        int databaseSizeBeforeCreate = paymentCategoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentCategorySearchRepository.findAll());
        // Create the PaymentCategory
        PaymentCategoryDTO paymentCategoryDTO = paymentCategoryMapper.toDto(paymentCategory);
        restPaymentCategoryMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(paymentCategoryDTO))
            )
            .andExpect(status().isCreated());

        // Validate the PaymentCategory in the database
        List<PaymentCategory> paymentCategoryList = paymentCategoryRepository.findAll();
        assertThat(paymentCategoryList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentCategorySearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        PaymentCategory testPaymentCategory = paymentCategoryList.get(paymentCategoryList.size() - 1);
        assertThat(testPaymentCategory.getCode()).isEqualTo(DEFAULT_CODE);
        assertThat(testPaymentCategory.getName()).isEqualTo(DEFAULT_NAME);
        assertThat(testPaymentCategory.getDisplayName()).isEqualTo(DEFAULT_DISPLAY_NAME);
        assertThat(testPaymentCategory.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testPaymentCategory.getIcon()).isEqualTo(DEFAULT_ICON);
        assertThat(testPaymentCategory.getColor()).isEqualTo(DEFAULT_COLOR);
        assertThat(testPaymentCategory.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testPaymentCategory.getSortOrder()).isEqualTo(DEFAULT_SORT_ORDER);
        assertThat(testPaymentCategory.getIsPopular()).isEqualTo(DEFAULT_IS_POPULAR);
        assertThat(testPaymentCategory.getRegionSpecific()).isEqualTo(DEFAULT_REGION_SPECIFIC);
        assertThat(testPaymentCategory.getSupportedRegions()).isEqualTo(DEFAULT_SUPPORTED_REGIONS);
        assertThat(testPaymentCategory.getCreatedAt()).isEqualTo(DEFAULT_CREATED_AT);
        assertThat(testPaymentCategory.getUpdatedAt()).isEqualTo(DEFAULT_UPDATED_AT);
    }

    @Test
    @Transactional
    void createPaymentCategoryWithExistingId() throws Exception {
        // Create the PaymentCategory with an existing ID
        paymentCategory.setId(1L);
        PaymentCategoryDTO paymentCategoryDTO = paymentCategoryMapper.toDto(paymentCategory);

        int databaseSizeBeforeCreate = paymentCategoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentCategorySearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restPaymentCategoryMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(paymentCategoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PaymentCategory in the database
        List<PaymentCategory> paymentCategoryList = paymentCategoryRepository.findAll();
        assertThat(paymentCategoryList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentCategorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCodeIsRequired() throws Exception {
        int databaseSizeBeforeTest = paymentCategoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentCategorySearchRepository.findAll());
        // set the field null
        paymentCategory.setCode(null);

        // Create the PaymentCategory, which fails.
        PaymentCategoryDTO paymentCategoryDTO = paymentCategoryMapper.toDto(paymentCategory);

        restPaymentCategoryMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(paymentCategoryDTO))
            )
            .andExpect(status().isBadRequest());

        List<PaymentCategory> paymentCategoryList = paymentCategoryRepository.findAll();
        assertThat(paymentCategoryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentCategorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        int databaseSizeBeforeTest = paymentCategoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentCategorySearchRepository.findAll());
        // set the field null
        paymentCategory.setName(null);

        // Create the PaymentCategory, which fails.
        PaymentCategoryDTO paymentCategoryDTO = paymentCategoryMapper.toDto(paymentCategory);

        restPaymentCategoryMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(paymentCategoryDTO))
            )
            .andExpect(status().isBadRequest());

        List<PaymentCategory> paymentCategoryList = paymentCategoryRepository.findAll();
        assertThat(paymentCategoryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentCategorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDisplayNameIsRequired() throws Exception {
        int databaseSizeBeforeTest = paymentCategoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentCategorySearchRepository.findAll());
        // set the field null
        paymentCategory.setDisplayName(null);

        // Create the PaymentCategory, which fails.
        PaymentCategoryDTO paymentCategoryDTO = paymentCategoryMapper.toDto(paymentCategory);

        restPaymentCategoryMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(paymentCategoryDTO))
            )
            .andExpect(status().isBadRequest());

        List<PaymentCategory> paymentCategoryList = paymentCategoryRepository.findAll();
        assertThat(paymentCategoryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentCategorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = paymentCategoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentCategorySearchRepository.findAll());
        // set the field null
        paymentCategory.setIsActive(null);

        // Create the PaymentCategory, which fails.
        PaymentCategoryDTO paymentCategoryDTO = paymentCategoryMapper.toDto(paymentCategory);

        restPaymentCategoryMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(paymentCategoryDTO))
            )
            .andExpect(status().isBadRequest());

        List<PaymentCategory> paymentCategoryList = paymentCategoryRepository.findAll();
        assertThat(paymentCategoryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentCategorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllPaymentCategories() throws Exception {
        // Initialize the database
        paymentCategoryRepository.saveAndFlush(paymentCategory);

        // Get all the paymentCategoryList
        restPaymentCategoryMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(paymentCategory.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].displayName").value(hasItem(DEFAULT_DISPLAY_NAME)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].icon").value(hasItem(DEFAULT_ICON)))
            .andExpect(jsonPath("$.[*].color").value(hasItem(DEFAULT_COLOR)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].sortOrder").value(hasItem(DEFAULT_SORT_ORDER)))
            .andExpect(jsonPath("$.[*].isPopular").value(hasItem(DEFAULT_IS_POPULAR.booleanValue())))
            .andExpect(jsonPath("$.[*].regionSpecific").value(hasItem(DEFAULT_REGION_SPECIFIC.booleanValue())))
            .andExpect(jsonPath("$.[*].supportedRegions").value(hasItem(DEFAULT_SUPPORTED_REGIONS)))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())))
            .andExpect(jsonPath("$.[*].updatedAt").value(hasItem(DEFAULT_UPDATED_AT.toString())));
    }

    @Test
    @Transactional
    void getPaymentCategory() throws Exception {
        // Initialize the database
        paymentCategoryRepository.saveAndFlush(paymentCategory);

        // Get the paymentCategory
        restPaymentCategoryMockMvc
            .perform(get(ENTITY_API_URL_ID, paymentCategory.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(paymentCategory.getId().intValue()))
            .andExpect(jsonPath("$.code").value(DEFAULT_CODE))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.displayName").value(DEFAULT_DISPLAY_NAME))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.icon").value(DEFAULT_ICON))
            .andExpect(jsonPath("$.color").value(DEFAULT_COLOR))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.sortOrder").value(DEFAULT_SORT_ORDER))
            .andExpect(jsonPath("$.isPopular").value(DEFAULT_IS_POPULAR.booleanValue()))
            .andExpect(jsonPath("$.regionSpecific").value(DEFAULT_REGION_SPECIFIC.booleanValue()))
            .andExpect(jsonPath("$.supportedRegions").value(DEFAULT_SUPPORTED_REGIONS))
            .andExpect(jsonPath("$.createdAt").value(DEFAULT_CREATED_AT.toString()))
            .andExpect(jsonPath("$.updatedAt").value(DEFAULT_UPDATED_AT.toString()));
    }

    @Test
    @Transactional
    void getNonExistingPaymentCategory() throws Exception {
        // Get the paymentCategory
        restPaymentCategoryMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingPaymentCategory() throws Exception {
        // Initialize the database
        paymentCategoryRepository.saveAndFlush(paymentCategory);

        int databaseSizeBeforeUpdate = paymentCategoryRepository.findAll().size();
        paymentCategorySearchRepository.save(paymentCategory);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentCategorySearchRepository.findAll());

        // Update the paymentCategory
        PaymentCategory updatedPaymentCategory = paymentCategoryRepository.findById(paymentCategory.getId()).get();
        // Disconnect from session so that the updates on updatedPaymentCategory are not directly saved in db
        em.detach(updatedPaymentCategory);
        updatedPaymentCategory
            .code(UPDATED_CODE)
            .name(UPDATED_NAME)
            .displayName(UPDATED_DISPLAY_NAME)
            .description(UPDATED_DESCRIPTION)
            .icon(UPDATED_ICON)
            .color(UPDATED_COLOR)
            .isActive(UPDATED_IS_ACTIVE)
            .sortOrder(UPDATED_SORT_ORDER)
            .isPopular(UPDATED_IS_POPULAR)
            .regionSpecific(UPDATED_REGION_SPECIFIC)
            .supportedRegions(UPDATED_SUPPORTED_REGIONS)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT);
        PaymentCategoryDTO paymentCategoryDTO = paymentCategoryMapper.toDto(updatedPaymentCategory);

        restPaymentCategoryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, paymentCategoryDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(paymentCategoryDTO))
            )
            .andExpect(status().isOk());

        // Validate the PaymentCategory in the database
        List<PaymentCategory> paymentCategoryList = paymentCategoryRepository.findAll();
        assertThat(paymentCategoryList).hasSize(databaseSizeBeforeUpdate);
        PaymentCategory testPaymentCategory = paymentCategoryList.get(paymentCategoryList.size() - 1);
        assertThat(testPaymentCategory.getCode()).isEqualTo(UPDATED_CODE);
        assertThat(testPaymentCategory.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testPaymentCategory.getDisplayName()).isEqualTo(UPDATED_DISPLAY_NAME);
        assertThat(testPaymentCategory.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testPaymentCategory.getIcon()).isEqualTo(UPDATED_ICON);
        assertThat(testPaymentCategory.getColor()).isEqualTo(UPDATED_COLOR);
        assertThat(testPaymentCategory.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testPaymentCategory.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
        assertThat(testPaymentCategory.getIsPopular()).isEqualTo(UPDATED_IS_POPULAR);
        assertThat(testPaymentCategory.getRegionSpecific()).isEqualTo(UPDATED_REGION_SPECIFIC);
        assertThat(testPaymentCategory.getSupportedRegions()).isEqualTo(UPDATED_SUPPORTED_REGIONS);
        assertThat(testPaymentCategory.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
        assertThat(testPaymentCategory.getUpdatedAt()).isEqualTo(UPDATED_UPDATED_AT);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentCategorySearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<PaymentCategory> paymentCategorySearchList = IterableUtils.toList(paymentCategorySearchRepository.findAll());
                PaymentCategory testPaymentCategorySearch = paymentCategorySearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testPaymentCategorySearch.getCode()).isEqualTo(UPDATED_CODE);
                assertThat(testPaymentCategorySearch.getName()).isEqualTo(UPDATED_NAME);
                assertThat(testPaymentCategorySearch.getDisplayName()).isEqualTo(UPDATED_DISPLAY_NAME);
                assertThat(testPaymentCategorySearch.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
                assertThat(testPaymentCategorySearch.getIcon()).isEqualTo(UPDATED_ICON);
                assertThat(testPaymentCategorySearch.getColor()).isEqualTo(UPDATED_COLOR);
                assertThat(testPaymentCategorySearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testPaymentCategorySearch.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
                assertThat(testPaymentCategorySearch.getIsPopular()).isEqualTo(UPDATED_IS_POPULAR);
                assertThat(testPaymentCategorySearch.getRegionSpecific()).isEqualTo(UPDATED_REGION_SPECIFIC);
                assertThat(testPaymentCategorySearch.getSupportedRegions()).isEqualTo(UPDATED_SUPPORTED_REGIONS);
                assertThat(testPaymentCategorySearch.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
                assertThat(testPaymentCategorySearch.getUpdatedAt()).isEqualTo(UPDATED_UPDATED_AT);
            });
    }

    @Test
    @Transactional
    void putNonExistingPaymentCategory() throws Exception {
        int databaseSizeBeforeUpdate = paymentCategoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentCategorySearchRepository.findAll());
        paymentCategory.setId(count.incrementAndGet());

        // Create the PaymentCategory
        PaymentCategoryDTO paymentCategoryDTO = paymentCategoryMapper.toDto(paymentCategory);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPaymentCategoryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, paymentCategoryDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(paymentCategoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PaymentCategory in the database
        List<PaymentCategory> paymentCategoryList = paymentCategoryRepository.findAll();
        assertThat(paymentCategoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentCategorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchPaymentCategory() throws Exception {
        int databaseSizeBeforeUpdate = paymentCategoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentCategorySearchRepository.findAll());
        paymentCategory.setId(count.incrementAndGet());

        // Create the PaymentCategory
        PaymentCategoryDTO paymentCategoryDTO = paymentCategoryMapper.toDto(paymentCategory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPaymentCategoryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(paymentCategoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PaymentCategory in the database
        List<PaymentCategory> paymentCategoryList = paymentCategoryRepository.findAll();
        assertThat(paymentCategoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentCategorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamPaymentCategory() throws Exception {
        int databaseSizeBeforeUpdate = paymentCategoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentCategorySearchRepository.findAll());
        paymentCategory.setId(count.incrementAndGet());

        // Create the PaymentCategory
        PaymentCategoryDTO paymentCategoryDTO = paymentCategoryMapper.toDto(paymentCategory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPaymentCategoryMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(paymentCategoryDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the PaymentCategory in the database
        List<PaymentCategory> paymentCategoryList = paymentCategoryRepository.findAll();
        assertThat(paymentCategoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentCategorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdatePaymentCategoryWithPatch() throws Exception {
        // Initialize the database
        paymentCategoryRepository.saveAndFlush(paymentCategory);

        int databaseSizeBeforeUpdate = paymentCategoryRepository.findAll().size();

        // Update the paymentCategory using partial update
        PaymentCategory partialUpdatedPaymentCategory = new PaymentCategory();
        partialUpdatedPaymentCategory.setId(paymentCategory.getId());

        partialUpdatedPaymentCategory
            .code(UPDATED_CODE)
            .name(UPDATED_NAME)
            .displayName(UPDATED_DISPLAY_NAME)
            .description(UPDATED_DESCRIPTION)
            .sortOrder(UPDATED_SORT_ORDER)
            .isPopular(UPDATED_IS_POPULAR)
            .supportedRegions(UPDATED_SUPPORTED_REGIONS)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT);

        restPaymentCategoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPaymentCategory.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedPaymentCategory))
            )
            .andExpect(status().isOk());

        // Validate the PaymentCategory in the database
        List<PaymentCategory> paymentCategoryList = paymentCategoryRepository.findAll();
        assertThat(paymentCategoryList).hasSize(databaseSizeBeforeUpdate);
        PaymentCategory testPaymentCategory = paymentCategoryList.get(paymentCategoryList.size() - 1);
        assertThat(testPaymentCategory.getCode()).isEqualTo(UPDATED_CODE);
        assertThat(testPaymentCategory.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testPaymentCategory.getDisplayName()).isEqualTo(UPDATED_DISPLAY_NAME);
        assertThat(testPaymentCategory.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testPaymentCategory.getIcon()).isEqualTo(DEFAULT_ICON);
        assertThat(testPaymentCategory.getColor()).isEqualTo(DEFAULT_COLOR);
        assertThat(testPaymentCategory.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testPaymentCategory.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
        assertThat(testPaymentCategory.getIsPopular()).isEqualTo(UPDATED_IS_POPULAR);
        assertThat(testPaymentCategory.getRegionSpecific()).isEqualTo(DEFAULT_REGION_SPECIFIC);
        assertThat(testPaymentCategory.getSupportedRegions()).isEqualTo(UPDATED_SUPPORTED_REGIONS);
        assertThat(testPaymentCategory.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
        assertThat(testPaymentCategory.getUpdatedAt()).isEqualTo(UPDATED_UPDATED_AT);
    }

    @Test
    @Transactional
    void fullUpdatePaymentCategoryWithPatch() throws Exception {
        // Initialize the database
        paymentCategoryRepository.saveAndFlush(paymentCategory);

        int databaseSizeBeforeUpdate = paymentCategoryRepository.findAll().size();

        // Update the paymentCategory using partial update
        PaymentCategory partialUpdatedPaymentCategory = new PaymentCategory();
        partialUpdatedPaymentCategory.setId(paymentCategory.getId());

        partialUpdatedPaymentCategory
            .code(UPDATED_CODE)
            .name(UPDATED_NAME)
            .displayName(UPDATED_DISPLAY_NAME)
            .description(UPDATED_DESCRIPTION)
            .icon(UPDATED_ICON)
            .color(UPDATED_COLOR)
            .isActive(UPDATED_IS_ACTIVE)
            .sortOrder(UPDATED_SORT_ORDER)
            .isPopular(UPDATED_IS_POPULAR)
            .regionSpecific(UPDATED_REGION_SPECIFIC)
            .supportedRegions(UPDATED_SUPPORTED_REGIONS)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT);

        restPaymentCategoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPaymentCategory.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedPaymentCategory))
            )
            .andExpect(status().isOk());

        // Validate the PaymentCategory in the database
        List<PaymentCategory> paymentCategoryList = paymentCategoryRepository.findAll();
        assertThat(paymentCategoryList).hasSize(databaseSizeBeforeUpdate);
        PaymentCategory testPaymentCategory = paymentCategoryList.get(paymentCategoryList.size() - 1);
        assertThat(testPaymentCategory.getCode()).isEqualTo(UPDATED_CODE);
        assertThat(testPaymentCategory.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testPaymentCategory.getDisplayName()).isEqualTo(UPDATED_DISPLAY_NAME);
        assertThat(testPaymentCategory.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testPaymentCategory.getIcon()).isEqualTo(UPDATED_ICON);
        assertThat(testPaymentCategory.getColor()).isEqualTo(UPDATED_COLOR);
        assertThat(testPaymentCategory.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testPaymentCategory.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
        assertThat(testPaymentCategory.getIsPopular()).isEqualTo(UPDATED_IS_POPULAR);
        assertThat(testPaymentCategory.getRegionSpecific()).isEqualTo(UPDATED_REGION_SPECIFIC);
        assertThat(testPaymentCategory.getSupportedRegions()).isEqualTo(UPDATED_SUPPORTED_REGIONS);
        assertThat(testPaymentCategory.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
        assertThat(testPaymentCategory.getUpdatedAt()).isEqualTo(UPDATED_UPDATED_AT);
    }

    @Test
    @Transactional
    void patchNonExistingPaymentCategory() throws Exception {
        int databaseSizeBeforeUpdate = paymentCategoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentCategorySearchRepository.findAll());
        paymentCategory.setId(count.incrementAndGet());

        // Create the PaymentCategory
        PaymentCategoryDTO paymentCategoryDTO = paymentCategoryMapper.toDto(paymentCategory);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPaymentCategoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, paymentCategoryDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(paymentCategoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PaymentCategory in the database
        List<PaymentCategory> paymentCategoryList = paymentCategoryRepository.findAll();
        assertThat(paymentCategoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentCategorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchPaymentCategory() throws Exception {
        int databaseSizeBeforeUpdate = paymentCategoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentCategorySearchRepository.findAll());
        paymentCategory.setId(count.incrementAndGet());

        // Create the PaymentCategory
        PaymentCategoryDTO paymentCategoryDTO = paymentCategoryMapper.toDto(paymentCategory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPaymentCategoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(paymentCategoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PaymentCategory in the database
        List<PaymentCategory> paymentCategoryList = paymentCategoryRepository.findAll();
        assertThat(paymentCategoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentCategorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamPaymentCategory() throws Exception {
        int databaseSizeBeforeUpdate = paymentCategoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentCategorySearchRepository.findAll());
        paymentCategory.setId(count.incrementAndGet());

        // Create the PaymentCategory
        PaymentCategoryDTO paymentCategoryDTO = paymentCategoryMapper.toDto(paymentCategory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPaymentCategoryMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(paymentCategoryDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the PaymentCategory in the database
        List<PaymentCategory> paymentCategoryList = paymentCategoryRepository.findAll();
        assertThat(paymentCategoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentCategorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deletePaymentCategory() throws Exception {
        // Initialize the database
        paymentCategoryRepository.saveAndFlush(paymentCategory);
        paymentCategoryRepository.save(paymentCategory);
        paymentCategorySearchRepository.save(paymentCategory);

        int databaseSizeBeforeDelete = paymentCategoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentCategorySearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the paymentCategory
        restPaymentCategoryMockMvc
            .perform(delete(ENTITY_API_URL_ID, paymentCategory.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<PaymentCategory> paymentCategoryList = paymentCategoryRepository.findAll();
        assertThat(paymentCategoryList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentCategorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchPaymentCategory() throws Exception {
        // Initialize the database
        paymentCategory = paymentCategoryRepository.saveAndFlush(paymentCategory);
        paymentCategorySearchRepository.save(paymentCategory);

        // Search the paymentCategory
        restPaymentCategoryMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + paymentCategory.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(paymentCategory.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].displayName").value(hasItem(DEFAULT_DISPLAY_NAME)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].icon").value(hasItem(DEFAULT_ICON)))
            .andExpect(jsonPath("$.[*].color").value(hasItem(DEFAULT_COLOR)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].sortOrder").value(hasItem(DEFAULT_SORT_ORDER)))
            .andExpect(jsonPath("$.[*].isPopular").value(hasItem(DEFAULT_IS_POPULAR.booleanValue())))
            .andExpect(jsonPath("$.[*].regionSpecific").value(hasItem(DEFAULT_REGION_SPECIFIC.booleanValue())))
            .andExpect(jsonPath("$.[*].supportedRegions").value(hasItem(DEFAULT_SUPPORTED_REGIONS)))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())))
            .andExpect(jsonPath("$.[*].updatedAt").value(hasItem(DEFAULT_UPDATED_AT.toString())));
    }
}
