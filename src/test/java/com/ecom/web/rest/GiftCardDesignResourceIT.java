package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.GiftCardDesign;
import com.ecom.domain.enumeration.GiftCardCategory;
import com.ecom.repository.GiftCardDesignRepository;
import com.ecom.repository.search.GiftCardDesignSearchRepository;
import com.ecom.service.dto.GiftCardDesignDTO;
import com.ecom.service.mapper.GiftCardDesignMapper;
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
 * Integration tests for the {@link GiftCardDesignResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class GiftCardDesignResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final String DEFAULT_IMAGE_URL = "AAAAAAAAAA";
    private static final String UPDATED_IMAGE_URL = "BBBBBBBBBB";

    private static final String DEFAULT_THUMBNAIL_URL = "AAAAAAAAAA";
    private static final String UPDATED_THUMBNAIL_URL = "BBBBBBBBBB";

    private static final GiftCardCategory DEFAULT_CATEGORY = GiftCardCategory.BIRTHDAY;
    private static final GiftCardCategory UPDATED_CATEGORY = GiftCardCategory.CHRISTMAS;

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final Boolean DEFAULT_IS_DEFAULT = false;
    private static final Boolean UPDATED_IS_DEFAULT = true;

    private static final Integer DEFAULT_SORT_ORDER = 1;
    private static final Integer UPDATED_SORT_ORDER = 2;

    private static final String DEFAULT_OCCASION_TAGS = "AAAAAAAAAA";
    private static final String UPDATED_OCCASION_TAGS = "BBBBBBBBBB";

    private static final String DEFAULT_COLOR_SCHEME = "AAAAAAAAAA";
    private static final String UPDATED_COLOR_SCHEME = "BBBBBBBBBB";

    private static final String DEFAULT_DESIGN_TEMPLATE = "AAAAAAAAAA";
    private static final String UPDATED_DESIGN_TEMPLATE = "BBBBBBBBBB";

    private static final Instant DEFAULT_CREATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/gift-card-designs";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/gift-card-designs";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private GiftCardDesignRepository giftCardDesignRepository;

    @Autowired
    private GiftCardDesignMapper giftCardDesignMapper;

    @Autowired
    private GiftCardDesignSearchRepository giftCardDesignSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restGiftCardDesignMockMvc;

    private GiftCardDesign giftCardDesign;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static GiftCardDesign createEntity(EntityManager em) {
        GiftCardDesign giftCardDesign = new GiftCardDesign()
            .name(DEFAULT_NAME)
            .description(DEFAULT_DESCRIPTION)
            .imageUrl(DEFAULT_IMAGE_URL)
            .thumbnailUrl(DEFAULT_THUMBNAIL_URL)
            .category(DEFAULT_CATEGORY)
            .isActive(DEFAULT_IS_ACTIVE)
            .isDefault(DEFAULT_IS_DEFAULT)
            .sortOrder(DEFAULT_SORT_ORDER)
            .occasionTags(DEFAULT_OCCASION_TAGS)
            .colorScheme(DEFAULT_COLOR_SCHEME)
            .designTemplate(DEFAULT_DESIGN_TEMPLATE)
            .createdAt(DEFAULT_CREATED_AT);
        return giftCardDesign;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static GiftCardDesign createUpdatedEntity(EntityManager em) {
        GiftCardDesign giftCardDesign = new GiftCardDesign()
            .name(UPDATED_NAME)
            .description(UPDATED_DESCRIPTION)
            .imageUrl(UPDATED_IMAGE_URL)
            .thumbnailUrl(UPDATED_THUMBNAIL_URL)
            .category(UPDATED_CATEGORY)
            .isActive(UPDATED_IS_ACTIVE)
            .isDefault(UPDATED_IS_DEFAULT)
            .sortOrder(UPDATED_SORT_ORDER)
            .occasionTags(UPDATED_OCCASION_TAGS)
            .colorScheme(UPDATED_COLOR_SCHEME)
            .designTemplate(UPDATED_DESIGN_TEMPLATE)
            .createdAt(UPDATED_CREATED_AT);
        return giftCardDesign;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        giftCardDesignSearchRepository.deleteAll();
        assertThat(giftCardDesignSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        giftCardDesign = createEntity(em);
    }

    @Test
    @Transactional
    void createGiftCardDesign() throws Exception {
        int databaseSizeBeforeCreate = giftCardDesignRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardDesignSearchRepository.findAll());
        // Create the GiftCardDesign
        GiftCardDesignDTO giftCardDesignDTO = giftCardDesignMapper.toDto(giftCardDesign);
        restGiftCardDesignMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(giftCardDesignDTO))
            )
            .andExpect(status().isCreated());

        // Validate the GiftCardDesign in the database
        List<GiftCardDesign> giftCardDesignList = giftCardDesignRepository.findAll();
        assertThat(giftCardDesignList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardDesignSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        GiftCardDesign testGiftCardDesign = giftCardDesignList.get(giftCardDesignList.size() - 1);
        assertThat(testGiftCardDesign.getName()).isEqualTo(DEFAULT_NAME);
        assertThat(testGiftCardDesign.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testGiftCardDesign.getImageUrl()).isEqualTo(DEFAULT_IMAGE_URL);
        assertThat(testGiftCardDesign.getThumbnailUrl()).isEqualTo(DEFAULT_THUMBNAIL_URL);
        assertThat(testGiftCardDesign.getCategory()).isEqualTo(DEFAULT_CATEGORY);
        assertThat(testGiftCardDesign.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testGiftCardDesign.getIsDefault()).isEqualTo(DEFAULT_IS_DEFAULT);
        assertThat(testGiftCardDesign.getSortOrder()).isEqualTo(DEFAULT_SORT_ORDER);
        assertThat(testGiftCardDesign.getOccasionTags()).isEqualTo(DEFAULT_OCCASION_TAGS);
        assertThat(testGiftCardDesign.getColorScheme()).isEqualTo(DEFAULT_COLOR_SCHEME);
        assertThat(testGiftCardDesign.getDesignTemplate()).isEqualTo(DEFAULT_DESIGN_TEMPLATE);
        assertThat(testGiftCardDesign.getCreatedAt()).isEqualTo(DEFAULT_CREATED_AT);
    }

    @Test
    @Transactional
    void createGiftCardDesignWithExistingId() throws Exception {
        // Create the GiftCardDesign with an existing ID
        giftCardDesign.setId(1L);
        GiftCardDesignDTO giftCardDesignDTO = giftCardDesignMapper.toDto(giftCardDesign);

        int databaseSizeBeforeCreate = giftCardDesignRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardDesignSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restGiftCardDesignMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(giftCardDesignDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GiftCardDesign in the database
        List<GiftCardDesign> giftCardDesignList = giftCardDesignRepository.findAll();
        assertThat(giftCardDesignList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardDesignSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        int databaseSizeBeforeTest = giftCardDesignRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardDesignSearchRepository.findAll());
        // set the field null
        giftCardDesign.setName(null);

        // Create the GiftCardDesign, which fails.
        GiftCardDesignDTO giftCardDesignDTO = giftCardDesignMapper.toDto(giftCardDesign);

        restGiftCardDesignMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(giftCardDesignDTO))
            )
            .andExpect(status().isBadRequest());

        List<GiftCardDesign> giftCardDesignList = giftCardDesignRepository.findAll();
        assertThat(giftCardDesignList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardDesignSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkImageUrlIsRequired() throws Exception {
        int databaseSizeBeforeTest = giftCardDesignRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardDesignSearchRepository.findAll());
        // set the field null
        giftCardDesign.setImageUrl(null);

        // Create the GiftCardDesign, which fails.
        GiftCardDesignDTO giftCardDesignDTO = giftCardDesignMapper.toDto(giftCardDesign);

        restGiftCardDesignMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(giftCardDesignDTO))
            )
            .andExpect(status().isBadRequest());

        List<GiftCardDesign> giftCardDesignList = giftCardDesignRepository.findAll();
        assertThat(giftCardDesignList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardDesignSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCategoryIsRequired() throws Exception {
        int databaseSizeBeforeTest = giftCardDesignRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardDesignSearchRepository.findAll());
        // set the field null
        giftCardDesign.setCategory(null);

        // Create the GiftCardDesign, which fails.
        GiftCardDesignDTO giftCardDesignDTO = giftCardDesignMapper.toDto(giftCardDesign);

        restGiftCardDesignMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(giftCardDesignDTO))
            )
            .andExpect(status().isBadRequest());

        List<GiftCardDesign> giftCardDesignList = giftCardDesignRepository.findAll();
        assertThat(giftCardDesignList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardDesignSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = giftCardDesignRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardDesignSearchRepository.findAll());
        // set the field null
        giftCardDesign.setIsActive(null);

        // Create the GiftCardDesign, which fails.
        GiftCardDesignDTO giftCardDesignDTO = giftCardDesignMapper.toDto(giftCardDesign);

        restGiftCardDesignMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(giftCardDesignDTO))
            )
            .andExpect(status().isBadRequest());

        List<GiftCardDesign> giftCardDesignList = giftCardDesignRepository.findAll();
        assertThat(giftCardDesignList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardDesignSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllGiftCardDesigns() throws Exception {
        // Initialize the database
        giftCardDesignRepository.saveAndFlush(giftCardDesign);

        // Get all the giftCardDesignList
        restGiftCardDesignMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(giftCardDesign.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].imageUrl").value(hasItem(DEFAULT_IMAGE_URL)))
            .andExpect(jsonPath("$.[*].thumbnailUrl").value(hasItem(DEFAULT_THUMBNAIL_URL)))
            .andExpect(jsonPath("$.[*].category").value(hasItem(DEFAULT_CATEGORY.toString())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].isDefault").value(hasItem(DEFAULT_IS_DEFAULT.booleanValue())))
            .andExpect(jsonPath("$.[*].sortOrder").value(hasItem(DEFAULT_SORT_ORDER)))
            .andExpect(jsonPath("$.[*].occasionTags").value(hasItem(DEFAULT_OCCASION_TAGS)))
            .andExpect(jsonPath("$.[*].colorScheme").value(hasItem(DEFAULT_COLOR_SCHEME)))
            .andExpect(jsonPath("$.[*].designTemplate").value(hasItem(DEFAULT_DESIGN_TEMPLATE)))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())));
    }

    @Test
    @Transactional
    void getGiftCardDesign() throws Exception {
        // Initialize the database
        giftCardDesignRepository.saveAndFlush(giftCardDesign);

        // Get the giftCardDesign
        restGiftCardDesignMockMvc
            .perform(get(ENTITY_API_URL_ID, giftCardDesign.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(giftCardDesign.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.imageUrl").value(DEFAULT_IMAGE_URL))
            .andExpect(jsonPath("$.thumbnailUrl").value(DEFAULT_THUMBNAIL_URL))
            .andExpect(jsonPath("$.category").value(DEFAULT_CATEGORY.toString()))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.isDefault").value(DEFAULT_IS_DEFAULT.booleanValue()))
            .andExpect(jsonPath("$.sortOrder").value(DEFAULT_SORT_ORDER))
            .andExpect(jsonPath("$.occasionTags").value(DEFAULT_OCCASION_TAGS))
            .andExpect(jsonPath("$.colorScheme").value(DEFAULT_COLOR_SCHEME))
            .andExpect(jsonPath("$.designTemplate").value(DEFAULT_DESIGN_TEMPLATE))
            .andExpect(jsonPath("$.createdAt").value(DEFAULT_CREATED_AT.toString()));
    }

    @Test
    @Transactional
    void getNonExistingGiftCardDesign() throws Exception {
        // Get the giftCardDesign
        restGiftCardDesignMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingGiftCardDesign() throws Exception {
        // Initialize the database
        giftCardDesignRepository.saveAndFlush(giftCardDesign);

        int databaseSizeBeforeUpdate = giftCardDesignRepository.findAll().size();
        giftCardDesignSearchRepository.save(giftCardDesign);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardDesignSearchRepository.findAll());

        // Update the giftCardDesign
        GiftCardDesign updatedGiftCardDesign = giftCardDesignRepository.findById(giftCardDesign.getId()).get();
        // Disconnect from session so that the updates on updatedGiftCardDesign are not directly saved in db
        em.detach(updatedGiftCardDesign);
        updatedGiftCardDesign
            .name(UPDATED_NAME)
            .description(UPDATED_DESCRIPTION)
            .imageUrl(UPDATED_IMAGE_URL)
            .thumbnailUrl(UPDATED_THUMBNAIL_URL)
            .category(UPDATED_CATEGORY)
            .isActive(UPDATED_IS_ACTIVE)
            .isDefault(UPDATED_IS_DEFAULT)
            .sortOrder(UPDATED_SORT_ORDER)
            .occasionTags(UPDATED_OCCASION_TAGS)
            .colorScheme(UPDATED_COLOR_SCHEME)
            .designTemplate(UPDATED_DESIGN_TEMPLATE)
            .createdAt(UPDATED_CREATED_AT);
        GiftCardDesignDTO giftCardDesignDTO = giftCardDesignMapper.toDto(updatedGiftCardDesign);

        restGiftCardDesignMockMvc
            .perform(
                put(ENTITY_API_URL_ID, giftCardDesignDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(giftCardDesignDTO))
            )
            .andExpect(status().isOk());

        // Validate the GiftCardDesign in the database
        List<GiftCardDesign> giftCardDesignList = giftCardDesignRepository.findAll();
        assertThat(giftCardDesignList).hasSize(databaseSizeBeforeUpdate);
        GiftCardDesign testGiftCardDesign = giftCardDesignList.get(giftCardDesignList.size() - 1);
        assertThat(testGiftCardDesign.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testGiftCardDesign.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testGiftCardDesign.getImageUrl()).isEqualTo(UPDATED_IMAGE_URL);
        assertThat(testGiftCardDesign.getThumbnailUrl()).isEqualTo(UPDATED_THUMBNAIL_URL);
        assertThat(testGiftCardDesign.getCategory()).isEqualTo(UPDATED_CATEGORY);
        assertThat(testGiftCardDesign.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testGiftCardDesign.getIsDefault()).isEqualTo(UPDATED_IS_DEFAULT);
        assertThat(testGiftCardDesign.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
        assertThat(testGiftCardDesign.getOccasionTags()).isEqualTo(UPDATED_OCCASION_TAGS);
        assertThat(testGiftCardDesign.getColorScheme()).isEqualTo(UPDATED_COLOR_SCHEME);
        assertThat(testGiftCardDesign.getDesignTemplate()).isEqualTo(UPDATED_DESIGN_TEMPLATE);
        assertThat(testGiftCardDesign.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardDesignSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<GiftCardDesign> giftCardDesignSearchList = IterableUtils.toList(giftCardDesignSearchRepository.findAll());
                GiftCardDesign testGiftCardDesignSearch = giftCardDesignSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testGiftCardDesignSearch.getName()).isEqualTo(UPDATED_NAME);
                assertThat(testGiftCardDesignSearch.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
                assertThat(testGiftCardDesignSearch.getImageUrl()).isEqualTo(UPDATED_IMAGE_URL);
                assertThat(testGiftCardDesignSearch.getThumbnailUrl()).isEqualTo(UPDATED_THUMBNAIL_URL);
                assertThat(testGiftCardDesignSearch.getCategory()).isEqualTo(UPDATED_CATEGORY);
                assertThat(testGiftCardDesignSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testGiftCardDesignSearch.getIsDefault()).isEqualTo(UPDATED_IS_DEFAULT);
                assertThat(testGiftCardDesignSearch.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
                assertThat(testGiftCardDesignSearch.getOccasionTags()).isEqualTo(UPDATED_OCCASION_TAGS);
                assertThat(testGiftCardDesignSearch.getColorScheme()).isEqualTo(UPDATED_COLOR_SCHEME);
                assertThat(testGiftCardDesignSearch.getDesignTemplate()).isEqualTo(UPDATED_DESIGN_TEMPLATE);
                assertThat(testGiftCardDesignSearch.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
            });
    }

    @Test
    @Transactional
    void putNonExistingGiftCardDesign() throws Exception {
        int databaseSizeBeforeUpdate = giftCardDesignRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardDesignSearchRepository.findAll());
        giftCardDesign.setId(count.incrementAndGet());

        // Create the GiftCardDesign
        GiftCardDesignDTO giftCardDesignDTO = giftCardDesignMapper.toDto(giftCardDesign);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restGiftCardDesignMockMvc
            .perform(
                put(ENTITY_API_URL_ID, giftCardDesignDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(giftCardDesignDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GiftCardDesign in the database
        List<GiftCardDesign> giftCardDesignList = giftCardDesignRepository.findAll();
        assertThat(giftCardDesignList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardDesignSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchGiftCardDesign() throws Exception {
        int databaseSizeBeforeUpdate = giftCardDesignRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardDesignSearchRepository.findAll());
        giftCardDesign.setId(count.incrementAndGet());

        // Create the GiftCardDesign
        GiftCardDesignDTO giftCardDesignDTO = giftCardDesignMapper.toDto(giftCardDesign);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGiftCardDesignMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(giftCardDesignDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GiftCardDesign in the database
        List<GiftCardDesign> giftCardDesignList = giftCardDesignRepository.findAll();
        assertThat(giftCardDesignList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardDesignSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamGiftCardDesign() throws Exception {
        int databaseSizeBeforeUpdate = giftCardDesignRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardDesignSearchRepository.findAll());
        giftCardDesign.setId(count.incrementAndGet());

        // Create the GiftCardDesign
        GiftCardDesignDTO giftCardDesignDTO = giftCardDesignMapper.toDto(giftCardDesign);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGiftCardDesignMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(giftCardDesignDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the GiftCardDesign in the database
        List<GiftCardDesign> giftCardDesignList = giftCardDesignRepository.findAll();
        assertThat(giftCardDesignList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardDesignSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateGiftCardDesignWithPatch() throws Exception {
        // Initialize the database
        giftCardDesignRepository.saveAndFlush(giftCardDesign);

        int databaseSizeBeforeUpdate = giftCardDesignRepository.findAll().size();

        // Update the giftCardDesign using partial update
        GiftCardDesign partialUpdatedGiftCardDesign = new GiftCardDesign();
        partialUpdatedGiftCardDesign.setId(giftCardDesign.getId());

        partialUpdatedGiftCardDesign
            .name(UPDATED_NAME)
            .imageUrl(UPDATED_IMAGE_URL)
            .thumbnailUrl(UPDATED_THUMBNAIL_URL)
            .sortOrder(UPDATED_SORT_ORDER)
            .colorScheme(UPDATED_COLOR_SCHEME)
            .designTemplate(UPDATED_DESIGN_TEMPLATE)
            .createdAt(UPDATED_CREATED_AT);

        restGiftCardDesignMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedGiftCardDesign.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedGiftCardDesign))
            )
            .andExpect(status().isOk());

        // Validate the GiftCardDesign in the database
        List<GiftCardDesign> giftCardDesignList = giftCardDesignRepository.findAll();
        assertThat(giftCardDesignList).hasSize(databaseSizeBeforeUpdate);
        GiftCardDesign testGiftCardDesign = giftCardDesignList.get(giftCardDesignList.size() - 1);
        assertThat(testGiftCardDesign.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testGiftCardDesign.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testGiftCardDesign.getImageUrl()).isEqualTo(UPDATED_IMAGE_URL);
        assertThat(testGiftCardDesign.getThumbnailUrl()).isEqualTo(UPDATED_THUMBNAIL_URL);
        assertThat(testGiftCardDesign.getCategory()).isEqualTo(DEFAULT_CATEGORY);
        assertThat(testGiftCardDesign.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testGiftCardDesign.getIsDefault()).isEqualTo(DEFAULT_IS_DEFAULT);
        assertThat(testGiftCardDesign.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
        assertThat(testGiftCardDesign.getOccasionTags()).isEqualTo(DEFAULT_OCCASION_TAGS);
        assertThat(testGiftCardDesign.getColorScheme()).isEqualTo(UPDATED_COLOR_SCHEME);
        assertThat(testGiftCardDesign.getDesignTemplate()).isEqualTo(UPDATED_DESIGN_TEMPLATE);
        assertThat(testGiftCardDesign.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
    }

    @Test
    @Transactional
    void fullUpdateGiftCardDesignWithPatch() throws Exception {
        // Initialize the database
        giftCardDesignRepository.saveAndFlush(giftCardDesign);

        int databaseSizeBeforeUpdate = giftCardDesignRepository.findAll().size();

        // Update the giftCardDesign using partial update
        GiftCardDesign partialUpdatedGiftCardDesign = new GiftCardDesign();
        partialUpdatedGiftCardDesign.setId(giftCardDesign.getId());

        partialUpdatedGiftCardDesign
            .name(UPDATED_NAME)
            .description(UPDATED_DESCRIPTION)
            .imageUrl(UPDATED_IMAGE_URL)
            .thumbnailUrl(UPDATED_THUMBNAIL_URL)
            .category(UPDATED_CATEGORY)
            .isActive(UPDATED_IS_ACTIVE)
            .isDefault(UPDATED_IS_DEFAULT)
            .sortOrder(UPDATED_SORT_ORDER)
            .occasionTags(UPDATED_OCCASION_TAGS)
            .colorScheme(UPDATED_COLOR_SCHEME)
            .designTemplate(UPDATED_DESIGN_TEMPLATE)
            .createdAt(UPDATED_CREATED_AT);

        restGiftCardDesignMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedGiftCardDesign.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedGiftCardDesign))
            )
            .andExpect(status().isOk());

        // Validate the GiftCardDesign in the database
        List<GiftCardDesign> giftCardDesignList = giftCardDesignRepository.findAll();
        assertThat(giftCardDesignList).hasSize(databaseSizeBeforeUpdate);
        GiftCardDesign testGiftCardDesign = giftCardDesignList.get(giftCardDesignList.size() - 1);
        assertThat(testGiftCardDesign.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testGiftCardDesign.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testGiftCardDesign.getImageUrl()).isEqualTo(UPDATED_IMAGE_URL);
        assertThat(testGiftCardDesign.getThumbnailUrl()).isEqualTo(UPDATED_THUMBNAIL_URL);
        assertThat(testGiftCardDesign.getCategory()).isEqualTo(UPDATED_CATEGORY);
        assertThat(testGiftCardDesign.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testGiftCardDesign.getIsDefault()).isEqualTo(UPDATED_IS_DEFAULT);
        assertThat(testGiftCardDesign.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
        assertThat(testGiftCardDesign.getOccasionTags()).isEqualTo(UPDATED_OCCASION_TAGS);
        assertThat(testGiftCardDesign.getColorScheme()).isEqualTo(UPDATED_COLOR_SCHEME);
        assertThat(testGiftCardDesign.getDesignTemplate()).isEqualTo(UPDATED_DESIGN_TEMPLATE);
        assertThat(testGiftCardDesign.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
    }

    @Test
    @Transactional
    void patchNonExistingGiftCardDesign() throws Exception {
        int databaseSizeBeforeUpdate = giftCardDesignRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardDesignSearchRepository.findAll());
        giftCardDesign.setId(count.incrementAndGet());

        // Create the GiftCardDesign
        GiftCardDesignDTO giftCardDesignDTO = giftCardDesignMapper.toDto(giftCardDesign);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restGiftCardDesignMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, giftCardDesignDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(giftCardDesignDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GiftCardDesign in the database
        List<GiftCardDesign> giftCardDesignList = giftCardDesignRepository.findAll();
        assertThat(giftCardDesignList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardDesignSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchGiftCardDesign() throws Exception {
        int databaseSizeBeforeUpdate = giftCardDesignRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardDesignSearchRepository.findAll());
        giftCardDesign.setId(count.incrementAndGet());

        // Create the GiftCardDesign
        GiftCardDesignDTO giftCardDesignDTO = giftCardDesignMapper.toDto(giftCardDesign);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGiftCardDesignMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(giftCardDesignDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GiftCardDesign in the database
        List<GiftCardDesign> giftCardDesignList = giftCardDesignRepository.findAll();
        assertThat(giftCardDesignList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardDesignSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamGiftCardDesign() throws Exception {
        int databaseSizeBeforeUpdate = giftCardDesignRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardDesignSearchRepository.findAll());
        giftCardDesign.setId(count.incrementAndGet());

        // Create the GiftCardDesign
        GiftCardDesignDTO giftCardDesignDTO = giftCardDesignMapper.toDto(giftCardDesign);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGiftCardDesignMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(giftCardDesignDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the GiftCardDesign in the database
        List<GiftCardDesign> giftCardDesignList = giftCardDesignRepository.findAll();
        assertThat(giftCardDesignList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardDesignSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteGiftCardDesign() throws Exception {
        // Initialize the database
        giftCardDesignRepository.saveAndFlush(giftCardDesign);
        giftCardDesignRepository.save(giftCardDesign);
        giftCardDesignSearchRepository.save(giftCardDesign);

        int databaseSizeBeforeDelete = giftCardDesignRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardDesignSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the giftCardDesign
        restGiftCardDesignMockMvc
            .perform(delete(ENTITY_API_URL_ID, giftCardDesign.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<GiftCardDesign> giftCardDesignList = giftCardDesignRepository.findAll();
        assertThat(giftCardDesignList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardDesignSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchGiftCardDesign() throws Exception {
        // Initialize the database
        giftCardDesign = giftCardDesignRepository.saveAndFlush(giftCardDesign);
        giftCardDesignSearchRepository.save(giftCardDesign);

        // Search the giftCardDesign
        restGiftCardDesignMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + giftCardDesign.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(giftCardDesign.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].imageUrl").value(hasItem(DEFAULT_IMAGE_URL)))
            .andExpect(jsonPath("$.[*].thumbnailUrl").value(hasItem(DEFAULT_THUMBNAIL_URL)))
            .andExpect(jsonPath("$.[*].category").value(hasItem(DEFAULT_CATEGORY.toString())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].isDefault").value(hasItem(DEFAULT_IS_DEFAULT.booleanValue())))
            .andExpect(jsonPath("$.[*].sortOrder").value(hasItem(DEFAULT_SORT_ORDER)))
            .andExpect(jsonPath("$.[*].occasionTags").value(hasItem(DEFAULT_OCCASION_TAGS)))
            .andExpect(jsonPath("$.[*].colorScheme").value(hasItem(DEFAULT_COLOR_SCHEME)))
            .andExpect(jsonPath("$.[*].designTemplate").value(hasItem(DEFAULT_DESIGN_TEMPLATE)))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())));
    }
}
