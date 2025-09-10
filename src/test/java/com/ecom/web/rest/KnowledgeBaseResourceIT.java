package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.KnowledgeBase;
import com.ecom.domain.User;
import com.ecom.domain.UserProfile;
import com.ecom.domain.enumeration.KBCategory;
import com.ecom.domain.enumeration.KBDifficulty;
import com.ecom.domain.enumeration.ReviewStatus;
import com.ecom.repository.KnowledgeBaseRepository;
import com.ecom.repository.search.KnowledgeBaseSearchRepository;
import com.ecom.service.criteria.KnowledgeBaseCriteria;
import com.ecom.service.dto.KnowledgeBaseDTO;
import com.ecom.service.mapper.KnowledgeBaseMapper;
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
 * Integration tests for the {@link KnowledgeBaseResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class KnowledgeBaseResourceIT {

    private static final String DEFAULT_TITLE = "AAAAAAAAAA";
    private static final String UPDATED_TITLE = "BBBBBBBBBB";

    private static final String DEFAULT_CONTENT = "AAAAAAAAAA";
    private static final String UPDATED_CONTENT = "BBBBBBBBBB";

    private static final String DEFAULT_SUMMARY = "AAAAAAAAAA";
    private static final String UPDATED_SUMMARY = "BBBBBBBBBB";

    private static final KBCategory DEFAULT_CATEGORY = KBCategory.PRODUCT_GUIDE;
    private static final KBCategory UPDATED_CATEGORY = KBCategory.TROUBLESHOOTING;

    private static final String DEFAULT_SUB_CATEGORY = "AAAAAAAAAA";
    private static final String UPDATED_SUB_CATEGORY = "BBBBBBBBBB";

    private static final String DEFAULT_TAGS = "AAAAAAAAAA";
    private static final String UPDATED_TAGS = "BBBBBBBBBB";

    private static final String DEFAULT_KEYWORDS = "AAAAAAAAAA";
    private static final String UPDATED_KEYWORDS = "BBBBBBBBBB";

    private static final KBDifficulty DEFAULT_DIFFICULTY = KBDifficulty.BEGINNER;
    private static final KBDifficulty UPDATED_DIFFICULTY = KBDifficulty.INTERMEDIATE;

    private static final Integer DEFAULT_VIEW_COUNT = 0;
    private static final Integer UPDATED_VIEW_COUNT = 1;
    private static final Integer SMALLER_VIEW_COUNT = 0 - 1;

    private static final Integer DEFAULT_LIKE_COUNT = 0;
    private static final Integer UPDATED_LIKE_COUNT = 1;
    private static final Integer SMALLER_LIKE_COUNT = 0 - 1;

    private static final Integer DEFAULT_DISLIKE_COUNT = 0;
    private static final Integer UPDATED_DISLIKE_COUNT = 1;
    private static final Integer SMALLER_DISLIKE_COUNT = 0 - 1;

    private static final Boolean DEFAULT_IS_PUBLIC = false;
    private static final Boolean UPDATED_IS_PUBLIC = true;

    private static final Boolean DEFAULT_IS_PINNED = false;
    private static final Boolean UPDATED_IS_PINNED = true;

    private static final Boolean DEFAULT_IS_FEATURED = false;
    private static final Boolean UPDATED_IS_FEATURED = true;

    private static final String DEFAULT_ATTACHMENTS = "AAAAAAAAAA";
    private static final String UPDATED_ATTACHMENTS = "BBBBBBBBBB";

    private static final String DEFAULT_RELATED_ARTICLES = "AAAAAAAAAA";
    private static final String UPDATED_RELATED_ARTICLES = "BBBBBBBBBB";

    private static final ReviewStatus DEFAULT_REVIEW_STATUS = ReviewStatus.DRAFT;
    private static final ReviewStatus UPDATED_REVIEW_STATUS = ReviewStatus.PENDING_REVIEW;

    private static final String DEFAULT_REVIEW_NOTES = "AAAAAAAAAA";
    private static final String UPDATED_REVIEW_NOTES = "BBBBBBBBBB";

    private static final Instant DEFAULT_LAST_REVIEW_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_LAST_REVIEW_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_PUBLISH_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_PUBLISH_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_EXPIRY_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_EXPIRY_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Integer DEFAULT_VERSION = 1;
    private static final Integer UPDATED_VERSION = 2;
    private static final Integer SMALLER_VERSION = 1 - 1;

    private static final String DEFAULT_LANGUAGE = "AAAAAAAAAA";
    private static final String UPDATED_LANGUAGE = "BBBBBBBBBB";

    private static final String DEFAULT_GEO_RESTRICTIONS = "AAAAAAAAAA";
    private static final String UPDATED_GEO_RESTRICTIONS = "BBBBBBBBBB";

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_UPDATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_UPDATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final String ENTITY_API_URL = "/api/knowledge-bases";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/knowledge-bases";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private KnowledgeBaseRepository knowledgeBaseRepository;

    @Autowired
    private KnowledgeBaseMapper knowledgeBaseMapper;

    @Autowired
    private KnowledgeBaseSearchRepository knowledgeBaseSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restKnowledgeBaseMockMvc;

    private KnowledgeBase knowledgeBase;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static KnowledgeBase createEntity(EntityManager em) {
        KnowledgeBase knowledgeBase = new KnowledgeBase()
            .title(DEFAULT_TITLE)
            .content(DEFAULT_CONTENT)
            .summary(DEFAULT_SUMMARY)
            .category(DEFAULT_CATEGORY)
            .subCategory(DEFAULT_SUB_CATEGORY)
            .tags(DEFAULT_TAGS)
            .keywords(DEFAULT_KEYWORDS)
            .difficulty(DEFAULT_DIFFICULTY)
            .viewCount(DEFAULT_VIEW_COUNT)
            .likeCount(DEFAULT_LIKE_COUNT)
            .dislikeCount(DEFAULT_DISLIKE_COUNT)
            .isPublic(DEFAULT_IS_PUBLIC)
            .isPinned(DEFAULT_IS_PINNED)
            .isFeatured(DEFAULT_IS_FEATURED)
            .attachments(DEFAULT_ATTACHMENTS)
            .relatedArticles(DEFAULT_RELATED_ARTICLES)
            .reviewStatus(DEFAULT_REVIEW_STATUS)
            .reviewNotes(DEFAULT_REVIEW_NOTES)
            .lastReviewDate(DEFAULT_LAST_REVIEW_DATE)
            .publishDate(DEFAULT_PUBLISH_DATE)
            .expiryDate(DEFAULT_EXPIRY_DATE)
            .version(DEFAULT_VERSION)
            .language(DEFAULT_LANGUAGE)
            .geoRestrictions(DEFAULT_GEO_RESTRICTIONS)
            .createdDate(DEFAULT_CREATED_DATE)
            .updatedDate(DEFAULT_UPDATED_DATE)
            .isActive(DEFAULT_IS_ACTIVE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        knowledgeBase.setCreatedBy(user);
        return knowledgeBase;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static KnowledgeBase createUpdatedEntity(EntityManager em) {
        KnowledgeBase knowledgeBase = new KnowledgeBase()
            .title(UPDATED_TITLE)
            .content(UPDATED_CONTENT)
            .summary(UPDATED_SUMMARY)
            .category(UPDATED_CATEGORY)
            .subCategory(UPDATED_SUB_CATEGORY)
            .tags(UPDATED_TAGS)
            .keywords(UPDATED_KEYWORDS)
            .difficulty(UPDATED_DIFFICULTY)
            .viewCount(UPDATED_VIEW_COUNT)
            .likeCount(UPDATED_LIKE_COUNT)
            .dislikeCount(UPDATED_DISLIKE_COUNT)
            .isPublic(UPDATED_IS_PUBLIC)
            .isPinned(UPDATED_IS_PINNED)
            .isFeatured(UPDATED_IS_FEATURED)
            .attachments(UPDATED_ATTACHMENTS)
            .relatedArticles(UPDATED_RELATED_ARTICLES)
            .reviewStatus(UPDATED_REVIEW_STATUS)
            .reviewNotes(UPDATED_REVIEW_NOTES)
            .lastReviewDate(UPDATED_LAST_REVIEW_DATE)
            .publishDate(UPDATED_PUBLISH_DATE)
            .expiryDate(UPDATED_EXPIRY_DATE)
            .version(UPDATED_VERSION)
            .language(UPDATED_LANGUAGE)
            .geoRestrictions(UPDATED_GEO_RESTRICTIONS)
            .createdDate(UPDATED_CREATED_DATE)
            .updatedDate(UPDATED_UPDATED_DATE)
            .isActive(UPDATED_IS_ACTIVE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        knowledgeBase.setCreatedBy(user);
        return knowledgeBase;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        knowledgeBaseSearchRepository.deleteAll();
        assertThat(knowledgeBaseSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        knowledgeBase = createEntity(em);
    }

    @Test
    @Transactional
    void createKnowledgeBase() throws Exception {
        int databaseSizeBeforeCreate = knowledgeBaseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        // Create the KnowledgeBase
        KnowledgeBaseDTO knowledgeBaseDTO = knowledgeBaseMapper.toDto(knowledgeBase);
        restKnowledgeBaseMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(knowledgeBaseDTO))
            )
            .andExpect(status().isCreated());

        // Validate the KnowledgeBase in the database
        List<KnowledgeBase> knowledgeBaseList = knowledgeBaseRepository.findAll();
        assertThat(knowledgeBaseList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        KnowledgeBase testKnowledgeBase = knowledgeBaseList.get(knowledgeBaseList.size() - 1);
        assertThat(testKnowledgeBase.getTitle()).isEqualTo(DEFAULT_TITLE);
        assertThat(testKnowledgeBase.getContent()).isEqualTo(DEFAULT_CONTENT);
        assertThat(testKnowledgeBase.getSummary()).isEqualTo(DEFAULT_SUMMARY);
        assertThat(testKnowledgeBase.getCategory()).isEqualTo(DEFAULT_CATEGORY);
        assertThat(testKnowledgeBase.getSubCategory()).isEqualTo(DEFAULT_SUB_CATEGORY);
        assertThat(testKnowledgeBase.getTags()).isEqualTo(DEFAULT_TAGS);
        assertThat(testKnowledgeBase.getKeywords()).isEqualTo(DEFAULT_KEYWORDS);
        assertThat(testKnowledgeBase.getDifficulty()).isEqualTo(DEFAULT_DIFFICULTY);
        assertThat(testKnowledgeBase.getViewCount()).isEqualTo(DEFAULT_VIEW_COUNT);
        assertThat(testKnowledgeBase.getLikeCount()).isEqualTo(DEFAULT_LIKE_COUNT);
        assertThat(testKnowledgeBase.getDislikeCount()).isEqualTo(DEFAULT_DISLIKE_COUNT);
        assertThat(testKnowledgeBase.getIsPublic()).isEqualTo(DEFAULT_IS_PUBLIC);
        assertThat(testKnowledgeBase.getIsPinned()).isEqualTo(DEFAULT_IS_PINNED);
        assertThat(testKnowledgeBase.getIsFeatured()).isEqualTo(DEFAULT_IS_FEATURED);
        assertThat(testKnowledgeBase.getAttachments()).isEqualTo(DEFAULT_ATTACHMENTS);
        assertThat(testKnowledgeBase.getRelatedArticles()).isEqualTo(DEFAULT_RELATED_ARTICLES);
        assertThat(testKnowledgeBase.getReviewStatus()).isEqualTo(DEFAULT_REVIEW_STATUS);
        assertThat(testKnowledgeBase.getReviewNotes()).isEqualTo(DEFAULT_REVIEW_NOTES);
        assertThat(testKnowledgeBase.getLastReviewDate()).isEqualTo(DEFAULT_LAST_REVIEW_DATE);
        assertThat(testKnowledgeBase.getPublishDate()).isEqualTo(DEFAULT_PUBLISH_DATE);
        assertThat(testKnowledgeBase.getExpiryDate()).isEqualTo(DEFAULT_EXPIRY_DATE);
        assertThat(testKnowledgeBase.getVersion()).isEqualTo(DEFAULT_VERSION);
        assertThat(testKnowledgeBase.getLanguage()).isEqualTo(DEFAULT_LANGUAGE);
        assertThat(testKnowledgeBase.getGeoRestrictions()).isEqualTo(DEFAULT_GEO_RESTRICTIONS);
        assertThat(testKnowledgeBase.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testKnowledgeBase.getUpdatedDate()).isEqualTo(DEFAULT_UPDATED_DATE);
        assertThat(testKnowledgeBase.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
    }

    @Test
    @Transactional
    void createKnowledgeBaseWithExistingId() throws Exception {
        // Create the KnowledgeBase with an existing ID
        knowledgeBase.setId(1L);
        KnowledgeBaseDTO knowledgeBaseDTO = knowledgeBaseMapper.toDto(knowledgeBase);

        int databaseSizeBeforeCreate = knowledgeBaseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restKnowledgeBaseMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(knowledgeBaseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the KnowledgeBase in the database
        List<KnowledgeBase> knowledgeBaseList = knowledgeBaseRepository.findAll();
        assertThat(knowledgeBaseList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkTitleIsRequired() throws Exception {
        int databaseSizeBeforeTest = knowledgeBaseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        // set the field null
        knowledgeBase.setTitle(null);

        // Create the KnowledgeBase, which fails.
        KnowledgeBaseDTO knowledgeBaseDTO = knowledgeBaseMapper.toDto(knowledgeBase);

        restKnowledgeBaseMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(knowledgeBaseDTO))
            )
            .andExpect(status().isBadRequest());

        List<KnowledgeBase> knowledgeBaseList = knowledgeBaseRepository.findAll();
        assertThat(knowledgeBaseList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkContentIsRequired() throws Exception {
        int databaseSizeBeforeTest = knowledgeBaseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        // set the field null
        knowledgeBase.setContent(null);

        // Create the KnowledgeBase, which fails.
        KnowledgeBaseDTO knowledgeBaseDTO = knowledgeBaseMapper.toDto(knowledgeBase);

        restKnowledgeBaseMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(knowledgeBaseDTO))
            )
            .andExpect(status().isBadRequest());

        List<KnowledgeBase> knowledgeBaseList = knowledgeBaseRepository.findAll();
        assertThat(knowledgeBaseList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCategoryIsRequired() throws Exception {
        int databaseSizeBeforeTest = knowledgeBaseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        // set the field null
        knowledgeBase.setCategory(null);

        // Create the KnowledgeBase, which fails.
        KnowledgeBaseDTO knowledgeBaseDTO = knowledgeBaseMapper.toDto(knowledgeBase);

        restKnowledgeBaseMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(knowledgeBaseDTO))
            )
            .andExpect(status().isBadRequest());

        List<KnowledgeBase> knowledgeBaseList = knowledgeBaseRepository.findAll();
        assertThat(knowledgeBaseList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDifficultyIsRequired() throws Exception {
        int databaseSizeBeforeTest = knowledgeBaseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        // set the field null
        knowledgeBase.setDifficulty(null);

        // Create the KnowledgeBase, which fails.
        KnowledgeBaseDTO knowledgeBaseDTO = knowledgeBaseMapper.toDto(knowledgeBase);

        restKnowledgeBaseMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(knowledgeBaseDTO))
            )
            .andExpect(status().isBadRequest());

        List<KnowledgeBase> knowledgeBaseList = knowledgeBaseRepository.findAll();
        assertThat(knowledgeBaseList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsPublicIsRequired() throws Exception {
        int databaseSizeBeforeTest = knowledgeBaseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        // set the field null
        knowledgeBase.setIsPublic(null);

        // Create the KnowledgeBase, which fails.
        KnowledgeBaseDTO knowledgeBaseDTO = knowledgeBaseMapper.toDto(knowledgeBase);

        restKnowledgeBaseMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(knowledgeBaseDTO))
            )
            .andExpect(status().isBadRequest());

        List<KnowledgeBase> knowledgeBaseList = knowledgeBaseRepository.findAll();
        assertThat(knowledgeBaseList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsPinnedIsRequired() throws Exception {
        int databaseSizeBeforeTest = knowledgeBaseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        // set the field null
        knowledgeBase.setIsPinned(null);

        // Create the KnowledgeBase, which fails.
        KnowledgeBaseDTO knowledgeBaseDTO = knowledgeBaseMapper.toDto(knowledgeBase);

        restKnowledgeBaseMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(knowledgeBaseDTO))
            )
            .andExpect(status().isBadRequest());

        List<KnowledgeBase> knowledgeBaseList = knowledgeBaseRepository.findAll();
        assertThat(knowledgeBaseList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsFeaturedIsRequired() throws Exception {
        int databaseSizeBeforeTest = knowledgeBaseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        // set the field null
        knowledgeBase.setIsFeatured(null);

        // Create the KnowledgeBase, which fails.
        KnowledgeBaseDTO knowledgeBaseDTO = knowledgeBaseMapper.toDto(knowledgeBase);

        restKnowledgeBaseMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(knowledgeBaseDTO))
            )
            .andExpect(status().isBadRequest());

        List<KnowledgeBase> knowledgeBaseList = knowledgeBaseRepository.findAll();
        assertThat(knowledgeBaseList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkReviewStatusIsRequired() throws Exception {
        int databaseSizeBeforeTest = knowledgeBaseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        // set the field null
        knowledgeBase.setReviewStatus(null);

        // Create the KnowledgeBase, which fails.
        KnowledgeBaseDTO knowledgeBaseDTO = knowledgeBaseMapper.toDto(knowledgeBase);

        restKnowledgeBaseMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(knowledgeBaseDTO))
            )
            .andExpect(status().isBadRequest());

        List<KnowledgeBase> knowledgeBaseList = knowledgeBaseRepository.findAll();
        assertThat(knowledgeBaseList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = knowledgeBaseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        // set the field null
        knowledgeBase.setCreatedDate(null);

        // Create the KnowledgeBase, which fails.
        KnowledgeBaseDTO knowledgeBaseDTO = knowledgeBaseMapper.toDto(knowledgeBase);

        restKnowledgeBaseMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(knowledgeBaseDTO))
            )
            .andExpect(status().isBadRequest());

        List<KnowledgeBase> knowledgeBaseList = knowledgeBaseRepository.findAll();
        assertThat(knowledgeBaseList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = knowledgeBaseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        // set the field null
        knowledgeBase.setIsActive(null);

        // Create the KnowledgeBase, which fails.
        KnowledgeBaseDTO knowledgeBaseDTO = knowledgeBaseMapper.toDto(knowledgeBase);

        restKnowledgeBaseMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(knowledgeBaseDTO))
            )
            .andExpect(status().isBadRequest());

        List<KnowledgeBase> knowledgeBaseList = knowledgeBaseRepository.findAll();
        assertThat(knowledgeBaseList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllKnowledgeBases() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList
        restKnowledgeBaseMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(knowledgeBase.getId().intValue())))
            .andExpect(jsonPath("$.[*].title").value(hasItem(DEFAULT_TITLE)))
            .andExpect(jsonPath("$.[*].content").value(hasItem(DEFAULT_CONTENT)))
            .andExpect(jsonPath("$.[*].summary").value(hasItem(DEFAULT_SUMMARY)))
            .andExpect(jsonPath("$.[*].category").value(hasItem(DEFAULT_CATEGORY.toString())))
            .andExpect(jsonPath("$.[*].subCategory").value(hasItem(DEFAULT_SUB_CATEGORY)))
            .andExpect(jsonPath("$.[*].tags").value(hasItem(DEFAULT_TAGS)))
            .andExpect(jsonPath("$.[*].keywords").value(hasItem(DEFAULT_KEYWORDS)))
            .andExpect(jsonPath("$.[*].difficulty").value(hasItem(DEFAULT_DIFFICULTY.toString())))
            .andExpect(jsonPath("$.[*].viewCount").value(hasItem(DEFAULT_VIEW_COUNT)))
            .andExpect(jsonPath("$.[*].likeCount").value(hasItem(DEFAULT_LIKE_COUNT)))
            .andExpect(jsonPath("$.[*].dislikeCount").value(hasItem(DEFAULT_DISLIKE_COUNT)))
            .andExpect(jsonPath("$.[*].isPublic").value(hasItem(DEFAULT_IS_PUBLIC.booleanValue())))
            .andExpect(jsonPath("$.[*].isPinned").value(hasItem(DEFAULT_IS_PINNED.booleanValue())))
            .andExpect(jsonPath("$.[*].isFeatured").value(hasItem(DEFAULT_IS_FEATURED.booleanValue())))
            .andExpect(jsonPath("$.[*].attachments").value(hasItem(DEFAULT_ATTACHMENTS)))
            .andExpect(jsonPath("$.[*].relatedArticles").value(hasItem(DEFAULT_RELATED_ARTICLES)))
            .andExpect(jsonPath("$.[*].reviewStatus").value(hasItem(DEFAULT_REVIEW_STATUS.toString())))
            .andExpect(jsonPath("$.[*].reviewNotes").value(hasItem(DEFAULT_REVIEW_NOTES)))
            .andExpect(jsonPath("$.[*].lastReviewDate").value(hasItem(DEFAULT_LAST_REVIEW_DATE.toString())))
            .andExpect(jsonPath("$.[*].publishDate").value(hasItem(DEFAULT_PUBLISH_DATE.toString())))
            .andExpect(jsonPath("$.[*].expiryDate").value(hasItem(DEFAULT_EXPIRY_DATE.toString())))
            .andExpect(jsonPath("$.[*].version").value(hasItem(DEFAULT_VERSION)))
            .andExpect(jsonPath("$.[*].language").value(hasItem(DEFAULT_LANGUAGE)))
            .andExpect(jsonPath("$.[*].geoRestrictions").value(hasItem(DEFAULT_GEO_RESTRICTIONS)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].updatedDate").value(hasItem(DEFAULT_UPDATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())));
    }

    @Test
    @Transactional
    void getKnowledgeBase() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get the knowledgeBase
        restKnowledgeBaseMockMvc
            .perform(get(ENTITY_API_URL_ID, knowledgeBase.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(knowledgeBase.getId().intValue()))
            .andExpect(jsonPath("$.title").value(DEFAULT_TITLE))
            .andExpect(jsonPath("$.content").value(DEFAULT_CONTENT))
            .andExpect(jsonPath("$.summary").value(DEFAULT_SUMMARY))
            .andExpect(jsonPath("$.category").value(DEFAULT_CATEGORY.toString()))
            .andExpect(jsonPath("$.subCategory").value(DEFAULT_SUB_CATEGORY))
            .andExpect(jsonPath("$.tags").value(DEFAULT_TAGS))
            .andExpect(jsonPath("$.keywords").value(DEFAULT_KEYWORDS))
            .andExpect(jsonPath("$.difficulty").value(DEFAULT_DIFFICULTY.toString()))
            .andExpect(jsonPath("$.viewCount").value(DEFAULT_VIEW_COUNT))
            .andExpect(jsonPath("$.likeCount").value(DEFAULT_LIKE_COUNT))
            .andExpect(jsonPath("$.dislikeCount").value(DEFAULT_DISLIKE_COUNT))
            .andExpect(jsonPath("$.isPublic").value(DEFAULT_IS_PUBLIC.booleanValue()))
            .andExpect(jsonPath("$.isPinned").value(DEFAULT_IS_PINNED.booleanValue()))
            .andExpect(jsonPath("$.isFeatured").value(DEFAULT_IS_FEATURED.booleanValue()))
            .andExpect(jsonPath("$.attachments").value(DEFAULT_ATTACHMENTS))
            .andExpect(jsonPath("$.relatedArticles").value(DEFAULT_RELATED_ARTICLES))
            .andExpect(jsonPath("$.reviewStatus").value(DEFAULT_REVIEW_STATUS.toString()))
            .andExpect(jsonPath("$.reviewNotes").value(DEFAULT_REVIEW_NOTES))
            .andExpect(jsonPath("$.lastReviewDate").value(DEFAULT_LAST_REVIEW_DATE.toString()))
            .andExpect(jsonPath("$.publishDate").value(DEFAULT_PUBLISH_DATE.toString()))
            .andExpect(jsonPath("$.expiryDate").value(DEFAULT_EXPIRY_DATE.toString()))
            .andExpect(jsonPath("$.version").value(DEFAULT_VERSION))
            .andExpect(jsonPath("$.language").value(DEFAULT_LANGUAGE))
            .andExpect(jsonPath("$.geoRestrictions").value(DEFAULT_GEO_RESTRICTIONS))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.updatedDate").value(DEFAULT_UPDATED_DATE.toString()))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()));
    }

    @Test
    @Transactional
    void getKnowledgeBasesByIdFiltering() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        Long id = knowledgeBase.getId();

        defaultKnowledgeBaseShouldBeFound("id.equals=" + id);
        defaultKnowledgeBaseShouldNotBeFound("id.notEquals=" + id);

        defaultKnowledgeBaseShouldBeFound("id.greaterThanOrEqual=" + id);
        defaultKnowledgeBaseShouldNotBeFound("id.greaterThan=" + id);

        defaultKnowledgeBaseShouldBeFound("id.lessThanOrEqual=" + id);
        defaultKnowledgeBaseShouldNotBeFound("id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByTitleIsEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where title equals to DEFAULT_TITLE
        defaultKnowledgeBaseShouldBeFound("title.equals=" + DEFAULT_TITLE);

        // Get all the knowledgeBaseList where title equals to UPDATED_TITLE
        defaultKnowledgeBaseShouldNotBeFound("title.equals=" + UPDATED_TITLE);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByTitleIsInShouldWork() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where title in DEFAULT_TITLE or UPDATED_TITLE
        defaultKnowledgeBaseShouldBeFound("title.in=" + DEFAULT_TITLE + "," + UPDATED_TITLE);

        // Get all the knowledgeBaseList where title equals to UPDATED_TITLE
        defaultKnowledgeBaseShouldNotBeFound("title.in=" + UPDATED_TITLE);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByTitleIsNullOrNotNull() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where title is not null
        defaultKnowledgeBaseShouldBeFound("title.specified=true");

        // Get all the knowledgeBaseList where title is null
        defaultKnowledgeBaseShouldNotBeFound("title.specified=false");
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByTitleContainsSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where title contains DEFAULT_TITLE
        defaultKnowledgeBaseShouldBeFound("title.contains=" + DEFAULT_TITLE);

        // Get all the knowledgeBaseList where title contains UPDATED_TITLE
        defaultKnowledgeBaseShouldNotBeFound("title.contains=" + UPDATED_TITLE);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByTitleNotContainsSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where title does not contain DEFAULT_TITLE
        defaultKnowledgeBaseShouldNotBeFound("title.doesNotContain=" + DEFAULT_TITLE);

        // Get all the knowledgeBaseList where title does not contain UPDATED_TITLE
        defaultKnowledgeBaseShouldBeFound("title.doesNotContain=" + UPDATED_TITLE);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByContentIsEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where content equals to DEFAULT_CONTENT
        defaultKnowledgeBaseShouldBeFound("content.equals=" + DEFAULT_CONTENT);

        // Get all the knowledgeBaseList where content equals to UPDATED_CONTENT
        defaultKnowledgeBaseShouldNotBeFound("content.equals=" + UPDATED_CONTENT);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByContentIsInShouldWork() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where content in DEFAULT_CONTENT or UPDATED_CONTENT
        defaultKnowledgeBaseShouldBeFound("content.in=" + DEFAULT_CONTENT + "," + UPDATED_CONTENT);

        // Get all the knowledgeBaseList where content equals to UPDATED_CONTENT
        defaultKnowledgeBaseShouldNotBeFound("content.in=" + UPDATED_CONTENT);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByContentIsNullOrNotNull() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where content is not null
        defaultKnowledgeBaseShouldBeFound("content.specified=true");

        // Get all the knowledgeBaseList where content is null
        defaultKnowledgeBaseShouldNotBeFound("content.specified=false");
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByContentContainsSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where content contains DEFAULT_CONTENT
        defaultKnowledgeBaseShouldBeFound("content.contains=" + DEFAULT_CONTENT);

        // Get all the knowledgeBaseList where content contains UPDATED_CONTENT
        defaultKnowledgeBaseShouldNotBeFound("content.contains=" + UPDATED_CONTENT);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByContentNotContainsSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where content does not contain DEFAULT_CONTENT
        defaultKnowledgeBaseShouldNotBeFound("content.doesNotContain=" + DEFAULT_CONTENT);

        // Get all the knowledgeBaseList where content does not contain UPDATED_CONTENT
        defaultKnowledgeBaseShouldBeFound("content.doesNotContain=" + UPDATED_CONTENT);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesBySummaryIsEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where summary equals to DEFAULT_SUMMARY
        defaultKnowledgeBaseShouldBeFound("summary.equals=" + DEFAULT_SUMMARY);

        // Get all the knowledgeBaseList where summary equals to UPDATED_SUMMARY
        defaultKnowledgeBaseShouldNotBeFound("summary.equals=" + UPDATED_SUMMARY);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesBySummaryIsInShouldWork() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where summary in DEFAULT_SUMMARY or UPDATED_SUMMARY
        defaultKnowledgeBaseShouldBeFound("summary.in=" + DEFAULT_SUMMARY + "," + UPDATED_SUMMARY);

        // Get all the knowledgeBaseList where summary equals to UPDATED_SUMMARY
        defaultKnowledgeBaseShouldNotBeFound("summary.in=" + UPDATED_SUMMARY);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesBySummaryIsNullOrNotNull() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where summary is not null
        defaultKnowledgeBaseShouldBeFound("summary.specified=true");

        // Get all the knowledgeBaseList where summary is null
        defaultKnowledgeBaseShouldNotBeFound("summary.specified=false");
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesBySummaryContainsSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where summary contains DEFAULT_SUMMARY
        defaultKnowledgeBaseShouldBeFound("summary.contains=" + DEFAULT_SUMMARY);

        // Get all the knowledgeBaseList where summary contains UPDATED_SUMMARY
        defaultKnowledgeBaseShouldNotBeFound("summary.contains=" + UPDATED_SUMMARY);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesBySummaryNotContainsSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where summary does not contain DEFAULT_SUMMARY
        defaultKnowledgeBaseShouldNotBeFound("summary.doesNotContain=" + DEFAULT_SUMMARY);

        // Get all the knowledgeBaseList where summary does not contain UPDATED_SUMMARY
        defaultKnowledgeBaseShouldBeFound("summary.doesNotContain=" + UPDATED_SUMMARY);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByCategoryIsEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where category equals to DEFAULT_CATEGORY
        defaultKnowledgeBaseShouldBeFound("category.equals=" + DEFAULT_CATEGORY);

        // Get all the knowledgeBaseList where category equals to UPDATED_CATEGORY
        defaultKnowledgeBaseShouldNotBeFound("category.equals=" + UPDATED_CATEGORY);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByCategoryIsInShouldWork() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where category in DEFAULT_CATEGORY or UPDATED_CATEGORY
        defaultKnowledgeBaseShouldBeFound("category.in=" + DEFAULT_CATEGORY + "," + UPDATED_CATEGORY);

        // Get all the knowledgeBaseList where category equals to UPDATED_CATEGORY
        defaultKnowledgeBaseShouldNotBeFound("category.in=" + UPDATED_CATEGORY);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByCategoryIsNullOrNotNull() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where category is not null
        defaultKnowledgeBaseShouldBeFound("category.specified=true");

        // Get all the knowledgeBaseList where category is null
        defaultKnowledgeBaseShouldNotBeFound("category.specified=false");
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesBySubCategoryIsEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where subCategory equals to DEFAULT_SUB_CATEGORY
        defaultKnowledgeBaseShouldBeFound("subCategory.equals=" + DEFAULT_SUB_CATEGORY);

        // Get all the knowledgeBaseList where subCategory equals to UPDATED_SUB_CATEGORY
        defaultKnowledgeBaseShouldNotBeFound("subCategory.equals=" + UPDATED_SUB_CATEGORY);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesBySubCategoryIsInShouldWork() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where subCategory in DEFAULT_SUB_CATEGORY or UPDATED_SUB_CATEGORY
        defaultKnowledgeBaseShouldBeFound("subCategory.in=" + DEFAULT_SUB_CATEGORY + "," + UPDATED_SUB_CATEGORY);

        // Get all the knowledgeBaseList where subCategory equals to UPDATED_SUB_CATEGORY
        defaultKnowledgeBaseShouldNotBeFound("subCategory.in=" + UPDATED_SUB_CATEGORY);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesBySubCategoryIsNullOrNotNull() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where subCategory is not null
        defaultKnowledgeBaseShouldBeFound("subCategory.specified=true");

        // Get all the knowledgeBaseList where subCategory is null
        defaultKnowledgeBaseShouldNotBeFound("subCategory.specified=false");
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesBySubCategoryContainsSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where subCategory contains DEFAULT_SUB_CATEGORY
        defaultKnowledgeBaseShouldBeFound("subCategory.contains=" + DEFAULT_SUB_CATEGORY);

        // Get all the knowledgeBaseList where subCategory contains UPDATED_SUB_CATEGORY
        defaultKnowledgeBaseShouldNotBeFound("subCategory.contains=" + UPDATED_SUB_CATEGORY);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesBySubCategoryNotContainsSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where subCategory does not contain DEFAULT_SUB_CATEGORY
        defaultKnowledgeBaseShouldNotBeFound("subCategory.doesNotContain=" + DEFAULT_SUB_CATEGORY);

        // Get all the knowledgeBaseList where subCategory does not contain UPDATED_SUB_CATEGORY
        defaultKnowledgeBaseShouldBeFound("subCategory.doesNotContain=" + UPDATED_SUB_CATEGORY);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByTagsIsEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where tags equals to DEFAULT_TAGS
        defaultKnowledgeBaseShouldBeFound("tags.equals=" + DEFAULT_TAGS);

        // Get all the knowledgeBaseList where tags equals to UPDATED_TAGS
        defaultKnowledgeBaseShouldNotBeFound("tags.equals=" + UPDATED_TAGS);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByTagsIsInShouldWork() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where tags in DEFAULT_TAGS or UPDATED_TAGS
        defaultKnowledgeBaseShouldBeFound("tags.in=" + DEFAULT_TAGS + "," + UPDATED_TAGS);

        // Get all the knowledgeBaseList where tags equals to UPDATED_TAGS
        defaultKnowledgeBaseShouldNotBeFound("tags.in=" + UPDATED_TAGS);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByTagsIsNullOrNotNull() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where tags is not null
        defaultKnowledgeBaseShouldBeFound("tags.specified=true");

        // Get all the knowledgeBaseList where tags is null
        defaultKnowledgeBaseShouldNotBeFound("tags.specified=false");
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByTagsContainsSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where tags contains DEFAULT_TAGS
        defaultKnowledgeBaseShouldBeFound("tags.contains=" + DEFAULT_TAGS);

        // Get all the knowledgeBaseList where tags contains UPDATED_TAGS
        defaultKnowledgeBaseShouldNotBeFound("tags.contains=" + UPDATED_TAGS);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByTagsNotContainsSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where tags does not contain DEFAULT_TAGS
        defaultKnowledgeBaseShouldNotBeFound("tags.doesNotContain=" + DEFAULT_TAGS);

        // Get all the knowledgeBaseList where tags does not contain UPDATED_TAGS
        defaultKnowledgeBaseShouldBeFound("tags.doesNotContain=" + UPDATED_TAGS);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByKeywordsIsEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where keywords equals to DEFAULT_KEYWORDS
        defaultKnowledgeBaseShouldBeFound("keywords.equals=" + DEFAULT_KEYWORDS);

        // Get all the knowledgeBaseList where keywords equals to UPDATED_KEYWORDS
        defaultKnowledgeBaseShouldNotBeFound("keywords.equals=" + UPDATED_KEYWORDS);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByKeywordsIsInShouldWork() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where keywords in DEFAULT_KEYWORDS or UPDATED_KEYWORDS
        defaultKnowledgeBaseShouldBeFound("keywords.in=" + DEFAULT_KEYWORDS + "," + UPDATED_KEYWORDS);

        // Get all the knowledgeBaseList where keywords equals to UPDATED_KEYWORDS
        defaultKnowledgeBaseShouldNotBeFound("keywords.in=" + UPDATED_KEYWORDS);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByKeywordsIsNullOrNotNull() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where keywords is not null
        defaultKnowledgeBaseShouldBeFound("keywords.specified=true");

        // Get all the knowledgeBaseList where keywords is null
        defaultKnowledgeBaseShouldNotBeFound("keywords.specified=false");
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByKeywordsContainsSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where keywords contains DEFAULT_KEYWORDS
        defaultKnowledgeBaseShouldBeFound("keywords.contains=" + DEFAULT_KEYWORDS);

        // Get all the knowledgeBaseList where keywords contains UPDATED_KEYWORDS
        defaultKnowledgeBaseShouldNotBeFound("keywords.contains=" + UPDATED_KEYWORDS);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByKeywordsNotContainsSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where keywords does not contain DEFAULT_KEYWORDS
        defaultKnowledgeBaseShouldNotBeFound("keywords.doesNotContain=" + DEFAULT_KEYWORDS);

        // Get all the knowledgeBaseList where keywords does not contain UPDATED_KEYWORDS
        defaultKnowledgeBaseShouldBeFound("keywords.doesNotContain=" + UPDATED_KEYWORDS);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByDifficultyIsEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where difficulty equals to DEFAULT_DIFFICULTY
        defaultKnowledgeBaseShouldBeFound("difficulty.equals=" + DEFAULT_DIFFICULTY);

        // Get all the knowledgeBaseList where difficulty equals to UPDATED_DIFFICULTY
        defaultKnowledgeBaseShouldNotBeFound("difficulty.equals=" + UPDATED_DIFFICULTY);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByDifficultyIsInShouldWork() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where difficulty in DEFAULT_DIFFICULTY or UPDATED_DIFFICULTY
        defaultKnowledgeBaseShouldBeFound("difficulty.in=" + DEFAULT_DIFFICULTY + "," + UPDATED_DIFFICULTY);

        // Get all the knowledgeBaseList where difficulty equals to UPDATED_DIFFICULTY
        defaultKnowledgeBaseShouldNotBeFound("difficulty.in=" + UPDATED_DIFFICULTY);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByDifficultyIsNullOrNotNull() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where difficulty is not null
        defaultKnowledgeBaseShouldBeFound("difficulty.specified=true");

        // Get all the knowledgeBaseList where difficulty is null
        defaultKnowledgeBaseShouldNotBeFound("difficulty.specified=false");
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByViewCountIsEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where viewCount equals to DEFAULT_VIEW_COUNT
        defaultKnowledgeBaseShouldBeFound("viewCount.equals=" + DEFAULT_VIEW_COUNT);

        // Get all the knowledgeBaseList where viewCount equals to UPDATED_VIEW_COUNT
        defaultKnowledgeBaseShouldNotBeFound("viewCount.equals=" + UPDATED_VIEW_COUNT);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByViewCountIsInShouldWork() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where viewCount in DEFAULT_VIEW_COUNT or UPDATED_VIEW_COUNT
        defaultKnowledgeBaseShouldBeFound("viewCount.in=" + DEFAULT_VIEW_COUNT + "," + UPDATED_VIEW_COUNT);

        // Get all the knowledgeBaseList where viewCount equals to UPDATED_VIEW_COUNT
        defaultKnowledgeBaseShouldNotBeFound("viewCount.in=" + UPDATED_VIEW_COUNT);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByViewCountIsNullOrNotNull() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where viewCount is not null
        defaultKnowledgeBaseShouldBeFound("viewCount.specified=true");

        // Get all the knowledgeBaseList where viewCount is null
        defaultKnowledgeBaseShouldNotBeFound("viewCount.specified=false");
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByViewCountIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where viewCount is greater than or equal to DEFAULT_VIEW_COUNT
        defaultKnowledgeBaseShouldBeFound("viewCount.greaterThanOrEqual=" + DEFAULT_VIEW_COUNT);

        // Get all the knowledgeBaseList where viewCount is greater than or equal to UPDATED_VIEW_COUNT
        defaultKnowledgeBaseShouldNotBeFound("viewCount.greaterThanOrEqual=" + UPDATED_VIEW_COUNT);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByViewCountIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where viewCount is less than or equal to DEFAULT_VIEW_COUNT
        defaultKnowledgeBaseShouldBeFound("viewCount.lessThanOrEqual=" + DEFAULT_VIEW_COUNT);

        // Get all the knowledgeBaseList where viewCount is less than or equal to SMALLER_VIEW_COUNT
        defaultKnowledgeBaseShouldNotBeFound("viewCount.lessThanOrEqual=" + SMALLER_VIEW_COUNT);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByViewCountIsLessThanSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where viewCount is less than DEFAULT_VIEW_COUNT
        defaultKnowledgeBaseShouldNotBeFound("viewCount.lessThan=" + DEFAULT_VIEW_COUNT);

        // Get all the knowledgeBaseList where viewCount is less than UPDATED_VIEW_COUNT
        defaultKnowledgeBaseShouldBeFound("viewCount.lessThan=" + UPDATED_VIEW_COUNT);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByViewCountIsGreaterThanSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where viewCount is greater than DEFAULT_VIEW_COUNT
        defaultKnowledgeBaseShouldNotBeFound("viewCount.greaterThan=" + DEFAULT_VIEW_COUNT);

        // Get all the knowledgeBaseList where viewCount is greater than SMALLER_VIEW_COUNT
        defaultKnowledgeBaseShouldBeFound("viewCount.greaterThan=" + SMALLER_VIEW_COUNT);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByLikeCountIsEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where likeCount equals to DEFAULT_LIKE_COUNT
        defaultKnowledgeBaseShouldBeFound("likeCount.equals=" + DEFAULT_LIKE_COUNT);

        // Get all the knowledgeBaseList where likeCount equals to UPDATED_LIKE_COUNT
        defaultKnowledgeBaseShouldNotBeFound("likeCount.equals=" + UPDATED_LIKE_COUNT);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByLikeCountIsInShouldWork() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where likeCount in DEFAULT_LIKE_COUNT or UPDATED_LIKE_COUNT
        defaultKnowledgeBaseShouldBeFound("likeCount.in=" + DEFAULT_LIKE_COUNT + "," + UPDATED_LIKE_COUNT);

        // Get all the knowledgeBaseList where likeCount equals to UPDATED_LIKE_COUNT
        defaultKnowledgeBaseShouldNotBeFound("likeCount.in=" + UPDATED_LIKE_COUNT);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByLikeCountIsNullOrNotNull() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where likeCount is not null
        defaultKnowledgeBaseShouldBeFound("likeCount.specified=true");

        // Get all the knowledgeBaseList where likeCount is null
        defaultKnowledgeBaseShouldNotBeFound("likeCount.specified=false");
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByLikeCountIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where likeCount is greater than or equal to DEFAULT_LIKE_COUNT
        defaultKnowledgeBaseShouldBeFound("likeCount.greaterThanOrEqual=" + DEFAULT_LIKE_COUNT);

        // Get all the knowledgeBaseList where likeCount is greater than or equal to UPDATED_LIKE_COUNT
        defaultKnowledgeBaseShouldNotBeFound("likeCount.greaterThanOrEqual=" + UPDATED_LIKE_COUNT);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByLikeCountIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where likeCount is less than or equal to DEFAULT_LIKE_COUNT
        defaultKnowledgeBaseShouldBeFound("likeCount.lessThanOrEqual=" + DEFAULT_LIKE_COUNT);

        // Get all the knowledgeBaseList where likeCount is less than or equal to SMALLER_LIKE_COUNT
        defaultKnowledgeBaseShouldNotBeFound("likeCount.lessThanOrEqual=" + SMALLER_LIKE_COUNT);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByLikeCountIsLessThanSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where likeCount is less than DEFAULT_LIKE_COUNT
        defaultKnowledgeBaseShouldNotBeFound("likeCount.lessThan=" + DEFAULT_LIKE_COUNT);

        // Get all the knowledgeBaseList where likeCount is less than UPDATED_LIKE_COUNT
        defaultKnowledgeBaseShouldBeFound("likeCount.lessThan=" + UPDATED_LIKE_COUNT);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByLikeCountIsGreaterThanSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where likeCount is greater than DEFAULT_LIKE_COUNT
        defaultKnowledgeBaseShouldNotBeFound("likeCount.greaterThan=" + DEFAULT_LIKE_COUNT);

        // Get all the knowledgeBaseList where likeCount is greater than SMALLER_LIKE_COUNT
        defaultKnowledgeBaseShouldBeFound("likeCount.greaterThan=" + SMALLER_LIKE_COUNT);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByDislikeCountIsEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where dislikeCount equals to DEFAULT_DISLIKE_COUNT
        defaultKnowledgeBaseShouldBeFound("dislikeCount.equals=" + DEFAULT_DISLIKE_COUNT);

        // Get all the knowledgeBaseList where dislikeCount equals to UPDATED_DISLIKE_COUNT
        defaultKnowledgeBaseShouldNotBeFound("dislikeCount.equals=" + UPDATED_DISLIKE_COUNT);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByDislikeCountIsInShouldWork() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where dislikeCount in DEFAULT_DISLIKE_COUNT or UPDATED_DISLIKE_COUNT
        defaultKnowledgeBaseShouldBeFound("dislikeCount.in=" + DEFAULT_DISLIKE_COUNT + "," + UPDATED_DISLIKE_COUNT);

        // Get all the knowledgeBaseList where dislikeCount equals to UPDATED_DISLIKE_COUNT
        defaultKnowledgeBaseShouldNotBeFound("dislikeCount.in=" + UPDATED_DISLIKE_COUNT);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByDislikeCountIsNullOrNotNull() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where dislikeCount is not null
        defaultKnowledgeBaseShouldBeFound("dislikeCount.specified=true");

        // Get all the knowledgeBaseList where dislikeCount is null
        defaultKnowledgeBaseShouldNotBeFound("dislikeCount.specified=false");
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByDislikeCountIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where dislikeCount is greater than or equal to DEFAULT_DISLIKE_COUNT
        defaultKnowledgeBaseShouldBeFound("dislikeCount.greaterThanOrEqual=" + DEFAULT_DISLIKE_COUNT);

        // Get all the knowledgeBaseList where dislikeCount is greater than or equal to UPDATED_DISLIKE_COUNT
        defaultKnowledgeBaseShouldNotBeFound("dislikeCount.greaterThanOrEqual=" + UPDATED_DISLIKE_COUNT);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByDislikeCountIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where dislikeCount is less than or equal to DEFAULT_DISLIKE_COUNT
        defaultKnowledgeBaseShouldBeFound("dislikeCount.lessThanOrEqual=" + DEFAULT_DISLIKE_COUNT);

        // Get all the knowledgeBaseList where dislikeCount is less than or equal to SMALLER_DISLIKE_COUNT
        defaultKnowledgeBaseShouldNotBeFound("dislikeCount.lessThanOrEqual=" + SMALLER_DISLIKE_COUNT);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByDislikeCountIsLessThanSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where dislikeCount is less than DEFAULT_DISLIKE_COUNT
        defaultKnowledgeBaseShouldNotBeFound("dislikeCount.lessThan=" + DEFAULT_DISLIKE_COUNT);

        // Get all the knowledgeBaseList where dislikeCount is less than UPDATED_DISLIKE_COUNT
        defaultKnowledgeBaseShouldBeFound("dislikeCount.lessThan=" + UPDATED_DISLIKE_COUNT);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByDislikeCountIsGreaterThanSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where dislikeCount is greater than DEFAULT_DISLIKE_COUNT
        defaultKnowledgeBaseShouldNotBeFound("dislikeCount.greaterThan=" + DEFAULT_DISLIKE_COUNT);

        // Get all the knowledgeBaseList where dislikeCount is greater than SMALLER_DISLIKE_COUNT
        defaultKnowledgeBaseShouldBeFound("dislikeCount.greaterThan=" + SMALLER_DISLIKE_COUNT);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByIsPublicIsEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where isPublic equals to DEFAULT_IS_PUBLIC
        defaultKnowledgeBaseShouldBeFound("isPublic.equals=" + DEFAULT_IS_PUBLIC);

        // Get all the knowledgeBaseList where isPublic equals to UPDATED_IS_PUBLIC
        defaultKnowledgeBaseShouldNotBeFound("isPublic.equals=" + UPDATED_IS_PUBLIC);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByIsPublicIsInShouldWork() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where isPublic in DEFAULT_IS_PUBLIC or UPDATED_IS_PUBLIC
        defaultKnowledgeBaseShouldBeFound("isPublic.in=" + DEFAULT_IS_PUBLIC + "," + UPDATED_IS_PUBLIC);

        // Get all the knowledgeBaseList where isPublic equals to UPDATED_IS_PUBLIC
        defaultKnowledgeBaseShouldNotBeFound("isPublic.in=" + UPDATED_IS_PUBLIC);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByIsPublicIsNullOrNotNull() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where isPublic is not null
        defaultKnowledgeBaseShouldBeFound("isPublic.specified=true");

        // Get all the knowledgeBaseList where isPublic is null
        defaultKnowledgeBaseShouldNotBeFound("isPublic.specified=false");
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByIsPinnedIsEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where isPinned equals to DEFAULT_IS_PINNED
        defaultKnowledgeBaseShouldBeFound("isPinned.equals=" + DEFAULT_IS_PINNED);

        // Get all the knowledgeBaseList where isPinned equals to UPDATED_IS_PINNED
        defaultKnowledgeBaseShouldNotBeFound("isPinned.equals=" + UPDATED_IS_PINNED);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByIsPinnedIsInShouldWork() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where isPinned in DEFAULT_IS_PINNED or UPDATED_IS_PINNED
        defaultKnowledgeBaseShouldBeFound("isPinned.in=" + DEFAULT_IS_PINNED + "," + UPDATED_IS_PINNED);

        // Get all the knowledgeBaseList where isPinned equals to UPDATED_IS_PINNED
        defaultKnowledgeBaseShouldNotBeFound("isPinned.in=" + UPDATED_IS_PINNED);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByIsPinnedIsNullOrNotNull() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where isPinned is not null
        defaultKnowledgeBaseShouldBeFound("isPinned.specified=true");

        // Get all the knowledgeBaseList where isPinned is null
        defaultKnowledgeBaseShouldNotBeFound("isPinned.specified=false");
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByIsFeaturedIsEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where isFeatured equals to DEFAULT_IS_FEATURED
        defaultKnowledgeBaseShouldBeFound("isFeatured.equals=" + DEFAULT_IS_FEATURED);

        // Get all the knowledgeBaseList where isFeatured equals to UPDATED_IS_FEATURED
        defaultKnowledgeBaseShouldNotBeFound("isFeatured.equals=" + UPDATED_IS_FEATURED);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByIsFeaturedIsInShouldWork() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where isFeatured in DEFAULT_IS_FEATURED or UPDATED_IS_FEATURED
        defaultKnowledgeBaseShouldBeFound("isFeatured.in=" + DEFAULT_IS_FEATURED + "," + UPDATED_IS_FEATURED);

        // Get all the knowledgeBaseList where isFeatured equals to UPDATED_IS_FEATURED
        defaultKnowledgeBaseShouldNotBeFound("isFeatured.in=" + UPDATED_IS_FEATURED);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByIsFeaturedIsNullOrNotNull() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where isFeatured is not null
        defaultKnowledgeBaseShouldBeFound("isFeatured.specified=true");

        // Get all the knowledgeBaseList where isFeatured is null
        defaultKnowledgeBaseShouldNotBeFound("isFeatured.specified=false");
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByAttachmentsIsEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where attachments equals to DEFAULT_ATTACHMENTS
        defaultKnowledgeBaseShouldBeFound("attachments.equals=" + DEFAULT_ATTACHMENTS);

        // Get all the knowledgeBaseList where attachments equals to UPDATED_ATTACHMENTS
        defaultKnowledgeBaseShouldNotBeFound("attachments.equals=" + UPDATED_ATTACHMENTS);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByAttachmentsIsInShouldWork() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where attachments in DEFAULT_ATTACHMENTS or UPDATED_ATTACHMENTS
        defaultKnowledgeBaseShouldBeFound("attachments.in=" + DEFAULT_ATTACHMENTS + "," + UPDATED_ATTACHMENTS);

        // Get all the knowledgeBaseList where attachments equals to UPDATED_ATTACHMENTS
        defaultKnowledgeBaseShouldNotBeFound("attachments.in=" + UPDATED_ATTACHMENTS);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByAttachmentsIsNullOrNotNull() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where attachments is not null
        defaultKnowledgeBaseShouldBeFound("attachments.specified=true");

        // Get all the knowledgeBaseList where attachments is null
        defaultKnowledgeBaseShouldNotBeFound("attachments.specified=false");
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByAttachmentsContainsSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where attachments contains DEFAULT_ATTACHMENTS
        defaultKnowledgeBaseShouldBeFound("attachments.contains=" + DEFAULT_ATTACHMENTS);

        // Get all the knowledgeBaseList where attachments contains UPDATED_ATTACHMENTS
        defaultKnowledgeBaseShouldNotBeFound("attachments.contains=" + UPDATED_ATTACHMENTS);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByAttachmentsNotContainsSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where attachments does not contain DEFAULT_ATTACHMENTS
        defaultKnowledgeBaseShouldNotBeFound("attachments.doesNotContain=" + DEFAULT_ATTACHMENTS);

        // Get all the knowledgeBaseList where attachments does not contain UPDATED_ATTACHMENTS
        defaultKnowledgeBaseShouldBeFound("attachments.doesNotContain=" + UPDATED_ATTACHMENTS);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByRelatedArticlesIsEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where relatedArticles equals to DEFAULT_RELATED_ARTICLES
        defaultKnowledgeBaseShouldBeFound("relatedArticles.equals=" + DEFAULT_RELATED_ARTICLES);

        // Get all the knowledgeBaseList where relatedArticles equals to UPDATED_RELATED_ARTICLES
        defaultKnowledgeBaseShouldNotBeFound("relatedArticles.equals=" + UPDATED_RELATED_ARTICLES);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByRelatedArticlesIsInShouldWork() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where relatedArticles in DEFAULT_RELATED_ARTICLES or UPDATED_RELATED_ARTICLES
        defaultKnowledgeBaseShouldBeFound("relatedArticles.in=" + DEFAULT_RELATED_ARTICLES + "," + UPDATED_RELATED_ARTICLES);

        // Get all the knowledgeBaseList where relatedArticles equals to UPDATED_RELATED_ARTICLES
        defaultKnowledgeBaseShouldNotBeFound("relatedArticles.in=" + UPDATED_RELATED_ARTICLES);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByRelatedArticlesIsNullOrNotNull() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where relatedArticles is not null
        defaultKnowledgeBaseShouldBeFound("relatedArticles.specified=true");

        // Get all the knowledgeBaseList where relatedArticles is null
        defaultKnowledgeBaseShouldNotBeFound("relatedArticles.specified=false");
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByRelatedArticlesContainsSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where relatedArticles contains DEFAULT_RELATED_ARTICLES
        defaultKnowledgeBaseShouldBeFound("relatedArticles.contains=" + DEFAULT_RELATED_ARTICLES);

        // Get all the knowledgeBaseList where relatedArticles contains UPDATED_RELATED_ARTICLES
        defaultKnowledgeBaseShouldNotBeFound("relatedArticles.contains=" + UPDATED_RELATED_ARTICLES);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByRelatedArticlesNotContainsSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where relatedArticles does not contain DEFAULT_RELATED_ARTICLES
        defaultKnowledgeBaseShouldNotBeFound("relatedArticles.doesNotContain=" + DEFAULT_RELATED_ARTICLES);

        // Get all the knowledgeBaseList where relatedArticles does not contain UPDATED_RELATED_ARTICLES
        defaultKnowledgeBaseShouldBeFound("relatedArticles.doesNotContain=" + UPDATED_RELATED_ARTICLES);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByReviewStatusIsEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where reviewStatus equals to DEFAULT_REVIEW_STATUS
        defaultKnowledgeBaseShouldBeFound("reviewStatus.equals=" + DEFAULT_REVIEW_STATUS);

        // Get all the knowledgeBaseList where reviewStatus equals to UPDATED_REVIEW_STATUS
        defaultKnowledgeBaseShouldNotBeFound("reviewStatus.equals=" + UPDATED_REVIEW_STATUS);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByReviewStatusIsInShouldWork() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where reviewStatus in DEFAULT_REVIEW_STATUS or UPDATED_REVIEW_STATUS
        defaultKnowledgeBaseShouldBeFound("reviewStatus.in=" + DEFAULT_REVIEW_STATUS + "," + UPDATED_REVIEW_STATUS);

        // Get all the knowledgeBaseList where reviewStatus equals to UPDATED_REVIEW_STATUS
        defaultKnowledgeBaseShouldNotBeFound("reviewStatus.in=" + UPDATED_REVIEW_STATUS);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByReviewStatusIsNullOrNotNull() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where reviewStatus is not null
        defaultKnowledgeBaseShouldBeFound("reviewStatus.specified=true");

        // Get all the knowledgeBaseList where reviewStatus is null
        defaultKnowledgeBaseShouldNotBeFound("reviewStatus.specified=false");
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByReviewNotesIsEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where reviewNotes equals to DEFAULT_REVIEW_NOTES
        defaultKnowledgeBaseShouldBeFound("reviewNotes.equals=" + DEFAULT_REVIEW_NOTES);

        // Get all the knowledgeBaseList where reviewNotes equals to UPDATED_REVIEW_NOTES
        defaultKnowledgeBaseShouldNotBeFound("reviewNotes.equals=" + UPDATED_REVIEW_NOTES);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByReviewNotesIsInShouldWork() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where reviewNotes in DEFAULT_REVIEW_NOTES or UPDATED_REVIEW_NOTES
        defaultKnowledgeBaseShouldBeFound("reviewNotes.in=" + DEFAULT_REVIEW_NOTES + "," + UPDATED_REVIEW_NOTES);

        // Get all the knowledgeBaseList where reviewNotes equals to UPDATED_REVIEW_NOTES
        defaultKnowledgeBaseShouldNotBeFound("reviewNotes.in=" + UPDATED_REVIEW_NOTES);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByReviewNotesIsNullOrNotNull() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where reviewNotes is not null
        defaultKnowledgeBaseShouldBeFound("reviewNotes.specified=true");

        // Get all the knowledgeBaseList where reviewNotes is null
        defaultKnowledgeBaseShouldNotBeFound("reviewNotes.specified=false");
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByReviewNotesContainsSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where reviewNotes contains DEFAULT_REVIEW_NOTES
        defaultKnowledgeBaseShouldBeFound("reviewNotes.contains=" + DEFAULT_REVIEW_NOTES);

        // Get all the knowledgeBaseList where reviewNotes contains UPDATED_REVIEW_NOTES
        defaultKnowledgeBaseShouldNotBeFound("reviewNotes.contains=" + UPDATED_REVIEW_NOTES);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByReviewNotesNotContainsSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where reviewNotes does not contain DEFAULT_REVIEW_NOTES
        defaultKnowledgeBaseShouldNotBeFound("reviewNotes.doesNotContain=" + DEFAULT_REVIEW_NOTES);

        // Get all the knowledgeBaseList where reviewNotes does not contain UPDATED_REVIEW_NOTES
        defaultKnowledgeBaseShouldBeFound("reviewNotes.doesNotContain=" + UPDATED_REVIEW_NOTES);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByLastReviewDateIsEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where lastReviewDate equals to DEFAULT_LAST_REVIEW_DATE
        defaultKnowledgeBaseShouldBeFound("lastReviewDate.equals=" + DEFAULT_LAST_REVIEW_DATE);

        // Get all the knowledgeBaseList where lastReviewDate equals to UPDATED_LAST_REVIEW_DATE
        defaultKnowledgeBaseShouldNotBeFound("lastReviewDate.equals=" + UPDATED_LAST_REVIEW_DATE);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByLastReviewDateIsInShouldWork() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where lastReviewDate in DEFAULT_LAST_REVIEW_DATE or UPDATED_LAST_REVIEW_DATE
        defaultKnowledgeBaseShouldBeFound("lastReviewDate.in=" + DEFAULT_LAST_REVIEW_DATE + "," + UPDATED_LAST_REVIEW_DATE);

        // Get all the knowledgeBaseList where lastReviewDate equals to UPDATED_LAST_REVIEW_DATE
        defaultKnowledgeBaseShouldNotBeFound("lastReviewDate.in=" + UPDATED_LAST_REVIEW_DATE);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByLastReviewDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where lastReviewDate is not null
        defaultKnowledgeBaseShouldBeFound("lastReviewDate.specified=true");

        // Get all the knowledgeBaseList where lastReviewDate is null
        defaultKnowledgeBaseShouldNotBeFound("lastReviewDate.specified=false");
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByPublishDateIsEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where publishDate equals to DEFAULT_PUBLISH_DATE
        defaultKnowledgeBaseShouldBeFound("publishDate.equals=" + DEFAULT_PUBLISH_DATE);

        // Get all the knowledgeBaseList where publishDate equals to UPDATED_PUBLISH_DATE
        defaultKnowledgeBaseShouldNotBeFound("publishDate.equals=" + UPDATED_PUBLISH_DATE);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByPublishDateIsInShouldWork() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where publishDate in DEFAULT_PUBLISH_DATE or UPDATED_PUBLISH_DATE
        defaultKnowledgeBaseShouldBeFound("publishDate.in=" + DEFAULT_PUBLISH_DATE + "," + UPDATED_PUBLISH_DATE);

        // Get all the knowledgeBaseList where publishDate equals to UPDATED_PUBLISH_DATE
        defaultKnowledgeBaseShouldNotBeFound("publishDate.in=" + UPDATED_PUBLISH_DATE);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByPublishDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where publishDate is not null
        defaultKnowledgeBaseShouldBeFound("publishDate.specified=true");

        // Get all the knowledgeBaseList where publishDate is null
        defaultKnowledgeBaseShouldNotBeFound("publishDate.specified=false");
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByExpiryDateIsEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where expiryDate equals to DEFAULT_EXPIRY_DATE
        defaultKnowledgeBaseShouldBeFound("expiryDate.equals=" + DEFAULT_EXPIRY_DATE);

        // Get all the knowledgeBaseList where expiryDate equals to UPDATED_EXPIRY_DATE
        defaultKnowledgeBaseShouldNotBeFound("expiryDate.equals=" + UPDATED_EXPIRY_DATE);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByExpiryDateIsInShouldWork() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where expiryDate in DEFAULT_EXPIRY_DATE or UPDATED_EXPIRY_DATE
        defaultKnowledgeBaseShouldBeFound("expiryDate.in=" + DEFAULT_EXPIRY_DATE + "," + UPDATED_EXPIRY_DATE);

        // Get all the knowledgeBaseList where expiryDate equals to UPDATED_EXPIRY_DATE
        defaultKnowledgeBaseShouldNotBeFound("expiryDate.in=" + UPDATED_EXPIRY_DATE);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByExpiryDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where expiryDate is not null
        defaultKnowledgeBaseShouldBeFound("expiryDate.specified=true");

        // Get all the knowledgeBaseList where expiryDate is null
        defaultKnowledgeBaseShouldNotBeFound("expiryDate.specified=false");
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByVersionIsEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where version equals to DEFAULT_VERSION
        defaultKnowledgeBaseShouldBeFound("version.equals=" + DEFAULT_VERSION);

        // Get all the knowledgeBaseList where version equals to UPDATED_VERSION
        defaultKnowledgeBaseShouldNotBeFound("version.equals=" + UPDATED_VERSION);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByVersionIsInShouldWork() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where version in DEFAULT_VERSION or UPDATED_VERSION
        defaultKnowledgeBaseShouldBeFound("version.in=" + DEFAULT_VERSION + "," + UPDATED_VERSION);

        // Get all the knowledgeBaseList where version equals to UPDATED_VERSION
        defaultKnowledgeBaseShouldNotBeFound("version.in=" + UPDATED_VERSION);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByVersionIsNullOrNotNull() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where version is not null
        defaultKnowledgeBaseShouldBeFound("version.specified=true");

        // Get all the knowledgeBaseList where version is null
        defaultKnowledgeBaseShouldNotBeFound("version.specified=false");
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByVersionIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where version is greater than or equal to DEFAULT_VERSION
        defaultKnowledgeBaseShouldBeFound("version.greaterThanOrEqual=" + DEFAULT_VERSION);

        // Get all the knowledgeBaseList where version is greater than or equal to UPDATED_VERSION
        defaultKnowledgeBaseShouldNotBeFound("version.greaterThanOrEqual=" + UPDATED_VERSION);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByVersionIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where version is less than or equal to DEFAULT_VERSION
        defaultKnowledgeBaseShouldBeFound("version.lessThanOrEqual=" + DEFAULT_VERSION);

        // Get all the knowledgeBaseList where version is less than or equal to SMALLER_VERSION
        defaultKnowledgeBaseShouldNotBeFound("version.lessThanOrEqual=" + SMALLER_VERSION);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByVersionIsLessThanSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where version is less than DEFAULT_VERSION
        defaultKnowledgeBaseShouldNotBeFound("version.lessThan=" + DEFAULT_VERSION);

        // Get all the knowledgeBaseList where version is less than UPDATED_VERSION
        defaultKnowledgeBaseShouldBeFound("version.lessThan=" + UPDATED_VERSION);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByVersionIsGreaterThanSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where version is greater than DEFAULT_VERSION
        defaultKnowledgeBaseShouldNotBeFound("version.greaterThan=" + DEFAULT_VERSION);

        // Get all the knowledgeBaseList where version is greater than SMALLER_VERSION
        defaultKnowledgeBaseShouldBeFound("version.greaterThan=" + SMALLER_VERSION);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByLanguageIsEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where language equals to DEFAULT_LANGUAGE
        defaultKnowledgeBaseShouldBeFound("language.equals=" + DEFAULT_LANGUAGE);

        // Get all the knowledgeBaseList where language equals to UPDATED_LANGUAGE
        defaultKnowledgeBaseShouldNotBeFound("language.equals=" + UPDATED_LANGUAGE);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByLanguageIsInShouldWork() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where language in DEFAULT_LANGUAGE or UPDATED_LANGUAGE
        defaultKnowledgeBaseShouldBeFound("language.in=" + DEFAULT_LANGUAGE + "," + UPDATED_LANGUAGE);

        // Get all the knowledgeBaseList where language equals to UPDATED_LANGUAGE
        defaultKnowledgeBaseShouldNotBeFound("language.in=" + UPDATED_LANGUAGE);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByLanguageIsNullOrNotNull() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where language is not null
        defaultKnowledgeBaseShouldBeFound("language.specified=true");

        // Get all the knowledgeBaseList where language is null
        defaultKnowledgeBaseShouldNotBeFound("language.specified=false");
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByLanguageContainsSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where language contains DEFAULT_LANGUAGE
        defaultKnowledgeBaseShouldBeFound("language.contains=" + DEFAULT_LANGUAGE);

        // Get all the knowledgeBaseList where language contains UPDATED_LANGUAGE
        defaultKnowledgeBaseShouldNotBeFound("language.contains=" + UPDATED_LANGUAGE);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByLanguageNotContainsSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where language does not contain DEFAULT_LANGUAGE
        defaultKnowledgeBaseShouldNotBeFound("language.doesNotContain=" + DEFAULT_LANGUAGE);

        // Get all the knowledgeBaseList where language does not contain UPDATED_LANGUAGE
        defaultKnowledgeBaseShouldBeFound("language.doesNotContain=" + UPDATED_LANGUAGE);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByGeoRestrictionsIsEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where geoRestrictions equals to DEFAULT_GEO_RESTRICTIONS
        defaultKnowledgeBaseShouldBeFound("geoRestrictions.equals=" + DEFAULT_GEO_RESTRICTIONS);

        // Get all the knowledgeBaseList where geoRestrictions equals to UPDATED_GEO_RESTRICTIONS
        defaultKnowledgeBaseShouldNotBeFound("geoRestrictions.equals=" + UPDATED_GEO_RESTRICTIONS);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByGeoRestrictionsIsInShouldWork() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where geoRestrictions in DEFAULT_GEO_RESTRICTIONS or UPDATED_GEO_RESTRICTIONS
        defaultKnowledgeBaseShouldBeFound("geoRestrictions.in=" + DEFAULT_GEO_RESTRICTIONS + "," + UPDATED_GEO_RESTRICTIONS);

        // Get all the knowledgeBaseList where geoRestrictions equals to UPDATED_GEO_RESTRICTIONS
        defaultKnowledgeBaseShouldNotBeFound("geoRestrictions.in=" + UPDATED_GEO_RESTRICTIONS);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByGeoRestrictionsIsNullOrNotNull() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where geoRestrictions is not null
        defaultKnowledgeBaseShouldBeFound("geoRestrictions.specified=true");

        // Get all the knowledgeBaseList where geoRestrictions is null
        defaultKnowledgeBaseShouldNotBeFound("geoRestrictions.specified=false");
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByGeoRestrictionsContainsSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where geoRestrictions contains DEFAULT_GEO_RESTRICTIONS
        defaultKnowledgeBaseShouldBeFound("geoRestrictions.contains=" + DEFAULT_GEO_RESTRICTIONS);

        // Get all the knowledgeBaseList where geoRestrictions contains UPDATED_GEO_RESTRICTIONS
        defaultKnowledgeBaseShouldNotBeFound("geoRestrictions.contains=" + UPDATED_GEO_RESTRICTIONS);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByGeoRestrictionsNotContainsSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where geoRestrictions does not contain DEFAULT_GEO_RESTRICTIONS
        defaultKnowledgeBaseShouldNotBeFound("geoRestrictions.doesNotContain=" + DEFAULT_GEO_RESTRICTIONS);

        // Get all the knowledgeBaseList where geoRestrictions does not contain UPDATED_GEO_RESTRICTIONS
        defaultKnowledgeBaseShouldBeFound("geoRestrictions.doesNotContain=" + UPDATED_GEO_RESTRICTIONS);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByCreatedDateIsEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where createdDate equals to DEFAULT_CREATED_DATE
        defaultKnowledgeBaseShouldBeFound("createdDate.equals=" + DEFAULT_CREATED_DATE);

        // Get all the knowledgeBaseList where createdDate equals to UPDATED_CREATED_DATE
        defaultKnowledgeBaseShouldNotBeFound("createdDate.equals=" + UPDATED_CREATED_DATE);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByCreatedDateIsInShouldWork() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where createdDate in DEFAULT_CREATED_DATE or UPDATED_CREATED_DATE
        defaultKnowledgeBaseShouldBeFound("createdDate.in=" + DEFAULT_CREATED_DATE + "," + UPDATED_CREATED_DATE);

        // Get all the knowledgeBaseList where createdDate equals to UPDATED_CREATED_DATE
        defaultKnowledgeBaseShouldNotBeFound("createdDate.in=" + UPDATED_CREATED_DATE);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByCreatedDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where createdDate is not null
        defaultKnowledgeBaseShouldBeFound("createdDate.specified=true");

        // Get all the knowledgeBaseList where createdDate is null
        defaultKnowledgeBaseShouldNotBeFound("createdDate.specified=false");
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByUpdatedDateIsEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where updatedDate equals to DEFAULT_UPDATED_DATE
        defaultKnowledgeBaseShouldBeFound("updatedDate.equals=" + DEFAULT_UPDATED_DATE);

        // Get all the knowledgeBaseList where updatedDate equals to UPDATED_UPDATED_DATE
        defaultKnowledgeBaseShouldNotBeFound("updatedDate.equals=" + UPDATED_UPDATED_DATE);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByUpdatedDateIsInShouldWork() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where updatedDate in DEFAULT_UPDATED_DATE or UPDATED_UPDATED_DATE
        defaultKnowledgeBaseShouldBeFound("updatedDate.in=" + DEFAULT_UPDATED_DATE + "," + UPDATED_UPDATED_DATE);

        // Get all the knowledgeBaseList where updatedDate equals to UPDATED_UPDATED_DATE
        defaultKnowledgeBaseShouldNotBeFound("updatedDate.in=" + UPDATED_UPDATED_DATE);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByUpdatedDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where updatedDate is not null
        defaultKnowledgeBaseShouldBeFound("updatedDate.specified=true");

        // Get all the knowledgeBaseList where updatedDate is null
        defaultKnowledgeBaseShouldNotBeFound("updatedDate.specified=false");
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByIsActiveIsEqualToSomething() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where isActive equals to DEFAULT_IS_ACTIVE
        defaultKnowledgeBaseShouldBeFound("isActive.equals=" + DEFAULT_IS_ACTIVE);

        // Get all the knowledgeBaseList where isActive equals to UPDATED_IS_ACTIVE
        defaultKnowledgeBaseShouldNotBeFound("isActive.equals=" + UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByIsActiveIsInShouldWork() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where isActive in DEFAULT_IS_ACTIVE or UPDATED_IS_ACTIVE
        defaultKnowledgeBaseShouldBeFound("isActive.in=" + DEFAULT_IS_ACTIVE + "," + UPDATED_IS_ACTIVE);

        // Get all the knowledgeBaseList where isActive equals to UPDATED_IS_ACTIVE
        defaultKnowledgeBaseShouldNotBeFound("isActive.in=" + UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByIsActiveIsNullOrNotNull() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        // Get all the knowledgeBaseList where isActive is not null
        defaultKnowledgeBaseShouldBeFound("isActive.specified=true");

        // Get all the knowledgeBaseList where isActive is null
        defaultKnowledgeBaseShouldNotBeFound("isActive.specified=false");
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByCreatedByIsEqualToSomething() throws Exception {
        User createdBy;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            knowledgeBaseRepository.saveAndFlush(knowledgeBase);
            createdBy = UserResourceIT.createEntity(em);
        } else {
            createdBy = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(createdBy);
        em.flush();
        knowledgeBase.setCreatedBy(createdBy);
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);
        Long createdById = createdBy.getId();

        // Get all the knowledgeBaseList where createdBy equals to createdById
        defaultKnowledgeBaseShouldBeFound("createdById.equals=" + createdById);

        // Get all the knowledgeBaseList where createdBy equals to (createdById + 1)
        defaultKnowledgeBaseShouldNotBeFound("createdById.equals=" + (createdById + 1));
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByAuthorIsEqualToSomething() throws Exception {
        UserProfile author;
        if (TestUtil.findAll(em, UserProfile.class).isEmpty()) {
            knowledgeBaseRepository.saveAndFlush(knowledgeBase);
            author = UserProfileResourceIT.createEntity(em);
        } else {
            author = TestUtil.findAll(em, UserProfile.class).get(0);
        }
        em.persist(author);
        em.flush();
        knowledgeBase.setAuthor(author);
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);
        Long authorId = author.getId();

        // Get all the knowledgeBaseList where author equals to authorId
        defaultKnowledgeBaseShouldBeFound("authorId.equals=" + authorId);

        // Get all the knowledgeBaseList where author equals to (authorId + 1)
        defaultKnowledgeBaseShouldNotBeFound("authorId.equals=" + (authorId + 1));
    }

    @Test
    @Transactional
    void getAllKnowledgeBasesByReviewerIsEqualToSomething() throws Exception {
        UserProfile reviewer;
        if (TestUtil.findAll(em, UserProfile.class).isEmpty()) {
            knowledgeBaseRepository.saveAndFlush(knowledgeBase);
            reviewer = UserProfileResourceIT.createEntity(em);
        } else {
            reviewer = TestUtil.findAll(em, UserProfile.class).get(0);
        }
        em.persist(reviewer);
        em.flush();
        knowledgeBase.setReviewer(reviewer);
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);
        Long reviewerId = reviewer.getId();

        // Get all the knowledgeBaseList where reviewer equals to reviewerId
        defaultKnowledgeBaseShouldBeFound("reviewerId.equals=" + reviewerId);

        // Get all the knowledgeBaseList where reviewer equals to (reviewerId + 1)
        defaultKnowledgeBaseShouldNotBeFound("reviewerId.equals=" + (reviewerId + 1));
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultKnowledgeBaseShouldBeFound(String filter) throws Exception {
        restKnowledgeBaseMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(knowledgeBase.getId().intValue())))
            .andExpect(jsonPath("$.[*].title").value(hasItem(DEFAULT_TITLE)))
            .andExpect(jsonPath("$.[*].content").value(hasItem(DEFAULT_CONTENT)))
            .andExpect(jsonPath("$.[*].summary").value(hasItem(DEFAULT_SUMMARY)))
            .andExpect(jsonPath("$.[*].category").value(hasItem(DEFAULT_CATEGORY.toString())))
            .andExpect(jsonPath("$.[*].subCategory").value(hasItem(DEFAULT_SUB_CATEGORY)))
            .andExpect(jsonPath("$.[*].tags").value(hasItem(DEFAULT_TAGS)))
            .andExpect(jsonPath("$.[*].keywords").value(hasItem(DEFAULT_KEYWORDS)))
            .andExpect(jsonPath("$.[*].difficulty").value(hasItem(DEFAULT_DIFFICULTY.toString())))
            .andExpect(jsonPath("$.[*].viewCount").value(hasItem(DEFAULT_VIEW_COUNT)))
            .andExpect(jsonPath("$.[*].likeCount").value(hasItem(DEFAULT_LIKE_COUNT)))
            .andExpect(jsonPath("$.[*].dislikeCount").value(hasItem(DEFAULT_DISLIKE_COUNT)))
            .andExpect(jsonPath("$.[*].isPublic").value(hasItem(DEFAULT_IS_PUBLIC.booleanValue())))
            .andExpect(jsonPath("$.[*].isPinned").value(hasItem(DEFAULT_IS_PINNED.booleanValue())))
            .andExpect(jsonPath("$.[*].isFeatured").value(hasItem(DEFAULT_IS_FEATURED.booleanValue())))
            .andExpect(jsonPath("$.[*].attachments").value(hasItem(DEFAULT_ATTACHMENTS)))
            .andExpect(jsonPath("$.[*].relatedArticles").value(hasItem(DEFAULT_RELATED_ARTICLES)))
            .andExpect(jsonPath("$.[*].reviewStatus").value(hasItem(DEFAULT_REVIEW_STATUS.toString())))
            .andExpect(jsonPath("$.[*].reviewNotes").value(hasItem(DEFAULT_REVIEW_NOTES)))
            .andExpect(jsonPath("$.[*].lastReviewDate").value(hasItem(DEFAULT_LAST_REVIEW_DATE.toString())))
            .andExpect(jsonPath("$.[*].publishDate").value(hasItem(DEFAULT_PUBLISH_DATE.toString())))
            .andExpect(jsonPath("$.[*].expiryDate").value(hasItem(DEFAULT_EXPIRY_DATE.toString())))
            .andExpect(jsonPath("$.[*].version").value(hasItem(DEFAULT_VERSION)))
            .andExpect(jsonPath("$.[*].language").value(hasItem(DEFAULT_LANGUAGE)))
            .andExpect(jsonPath("$.[*].geoRestrictions").value(hasItem(DEFAULT_GEO_RESTRICTIONS)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].updatedDate").value(hasItem(DEFAULT_UPDATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())));

        // Check, that the count call also returns 1
        restKnowledgeBaseMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultKnowledgeBaseShouldNotBeFound(String filter) throws Exception {
        restKnowledgeBaseMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restKnowledgeBaseMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingKnowledgeBase() throws Exception {
        // Get the knowledgeBase
        restKnowledgeBaseMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingKnowledgeBase() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        int databaseSizeBeforeUpdate = knowledgeBaseRepository.findAll().size();
        knowledgeBaseSearchRepository.save(knowledgeBase);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());

        // Update the knowledgeBase
        KnowledgeBase updatedKnowledgeBase = knowledgeBaseRepository.findById(knowledgeBase.getId()).get();
        // Disconnect from session so that the updates on updatedKnowledgeBase are not directly saved in db
        em.detach(updatedKnowledgeBase);
        updatedKnowledgeBase
            .title(UPDATED_TITLE)
            .content(UPDATED_CONTENT)
            .summary(UPDATED_SUMMARY)
            .category(UPDATED_CATEGORY)
            .subCategory(UPDATED_SUB_CATEGORY)
            .tags(UPDATED_TAGS)
            .keywords(UPDATED_KEYWORDS)
            .difficulty(UPDATED_DIFFICULTY)
            .viewCount(UPDATED_VIEW_COUNT)
            .likeCount(UPDATED_LIKE_COUNT)
            .dislikeCount(UPDATED_DISLIKE_COUNT)
            .isPublic(UPDATED_IS_PUBLIC)
            .isPinned(UPDATED_IS_PINNED)
            .isFeatured(UPDATED_IS_FEATURED)
            .attachments(UPDATED_ATTACHMENTS)
            .relatedArticles(UPDATED_RELATED_ARTICLES)
            .reviewStatus(UPDATED_REVIEW_STATUS)
            .reviewNotes(UPDATED_REVIEW_NOTES)
            .lastReviewDate(UPDATED_LAST_REVIEW_DATE)
            .publishDate(UPDATED_PUBLISH_DATE)
            .expiryDate(UPDATED_EXPIRY_DATE)
            .version(UPDATED_VERSION)
            .language(UPDATED_LANGUAGE)
            .geoRestrictions(UPDATED_GEO_RESTRICTIONS)
            .createdDate(UPDATED_CREATED_DATE)
            .updatedDate(UPDATED_UPDATED_DATE)
            .isActive(UPDATED_IS_ACTIVE);
        KnowledgeBaseDTO knowledgeBaseDTO = knowledgeBaseMapper.toDto(updatedKnowledgeBase);

        restKnowledgeBaseMockMvc
            .perform(
                put(ENTITY_API_URL_ID, knowledgeBaseDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(knowledgeBaseDTO))
            )
            .andExpect(status().isOk());

        // Validate the KnowledgeBase in the database
        List<KnowledgeBase> knowledgeBaseList = knowledgeBaseRepository.findAll();
        assertThat(knowledgeBaseList).hasSize(databaseSizeBeforeUpdate);
        KnowledgeBase testKnowledgeBase = knowledgeBaseList.get(knowledgeBaseList.size() - 1);
        assertThat(testKnowledgeBase.getTitle()).isEqualTo(UPDATED_TITLE);
        assertThat(testKnowledgeBase.getContent()).isEqualTo(UPDATED_CONTENT);
        assertThat(testKnowledgeBase.getSummary()).isEqualTo(UPDATED_SUMMARY);
        assertThat(testKnowledgeBase.getCategory()).isEqualTo(UPDATED_CATEGORY);
        assertThat(testKnowledgeBase.getSubCategory()).isEqualTo(UPDATED_SUB_CATEGORY);
        assertThat(testKnowledgeBase.getTags()).isEqualTo(UPDATED_TAGS);
        assertThat(testKnowledgeBase.getKeywords()).isEqualTo(UPDATED_KEYWORDS);
        assertThat(testKnowledgeBase.getDifficulty()).isEqualTo(UPDATED_DIFFICULTY);
        assertThat(testKnowledgeBase.getViewCount()).isEqualTo(UPDATED_VIEW_COUNT);
        assertThat(testKnowledgeBase.getLikeCount()).isEqualTo(UPDATED_LIKE_COUNT);
        assertThat(testKnowledgeBase.getDislikeCount()).isEqualTo(UPDATED_DISLIKE_COUNT);
        assertThat(testKnowledgeBase.getIsPublic()).isEqualTo(UPDATED_IS_PUBLIC);
        assertThat(testKnowledgeBase.getIsPinned()).isEqualTo(UPDATED_IS_PINNED);
        assertThat(testKnowledgeBase.getIsFeatured()).isEqualTo(UPDATED_IS_FEATURED);
        assertThat(testKnowledgeBase.getAttachments()).isEqualTo(UPDATED_ATTACHMENTS);
        assertThat(testKnowledgeBase.getRelatedArticles()).isEqualTo(UPDATED_RELATED_ARTICLES);
        assertThat(testKnowledgeBase.getReviewStatus()).isEqualTo(UPDATED_REVIEW_STATUS);
        assertThat(testKnowledgeBase.getReviewNotes()).isEqualTo(UPDATED_REVIEW_NOTES);
        assertThat(testKnowledgeBase.getLastReviewDate()).isEqualTo(UPDATED_LAST_REVIEW_DATE);
        assertThat(testKnowledgeBase.getPublishDate()).isEqualTo(UPDATED_PUBLISH_DATE);
        assertThat(testKnowledgeBase.getExpiryDate()).isEqualTo(UPDATED_EXPIRY_DATE);
        assertThat(testKnowledgeBase.getVersion()).isEqualTo(UPDATED_VERSION);
        assertThat(testKnowledgeBase.getLanguage()).isEqualTo(UPDATED_LANGUAGE);
        assertThat(testKnowledgeBase.getGeoRestrictions()).isEqualTo(UPDATED_GEO_RESTRICTIONS);
        assertThat(testKnowledgeBase.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testKnowledgeBase.getUpdatedDate()).isEqualTo(UPDATED_UPDATED_DATE);
        assertThat(testKnowledgeBase.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<KnowledgeBase> knowledgeBaseSearchList = IterableUtils.toList(knowledgeBaseSearchRepository.findAll());
                KnowledgeBase testKnowledgeBaseSearch = knowledgeBaseSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testKnowledgeBaseSearch.getTitle()).isEqualTo(UPDATED_TITLE);
                assertThat(testKnowledgeBaseSearch.getContent()).isEqualTo(UPDATED_CONTENT);
                assertThat(testKnowledgeBaseSearch.getSummary()).isEqualTo(UPDATED_SUMMARY);
                assertThat(testKnowledgeBaseSearch.getCategory()).isEqualTo(UPDATED_CATEGORY);
                assertThat(testKnowledgeBaseSearch.getSubCategory()).isEqualTo(UPDATED_SUB_CATEGORY);
                assertThat(testKnowledgeBaseSearch.getTags()).isEqualTo(UPDATED_TAGS);
                assertThat(testKnowledgeBaseSearch.getKeywords()).isEqualTo(UPDATED_KEYWORDS);
                assertThat(testKnowledgeBaseSearch.getDifficulty()).isEqualTo(UPDATED_DIFFICULTY);
                assertThat(testKnowledgeBaseSearch.getViewCount()).isEqualTo(UPDATED_VIEW_COUNT);
                assertThat(testKnowledgeBaseSearch.getLikeCount()).isEqualTo(UPDATED_LIKE_COUNT);
                assertThat(testKnowledgeBaseSearch.getDislikeCount()).isEqualTo(UPDATED_DISLIKE_COUNT);
                assertThat(testKnowledgeBaseSearch.getIsPublic()).isEqualTo(UPDATED_IS_PUBLIC);
                assertThat(testKnowledgeBaseSearch.getIsPinned()).isEqualTo(UPDATED_IS_PINNED);
                assertThat(testKnowledgeBaseSearch.getIsFeatured()).isEqualTo(UPDATED_IS_FEATURED);
                assertThat(testKnowledgeBaseSearch.getAttachments()).isEqualTo(UPDATED_ATTACHMENTS);
                assertThat(testKnowledgeBaseSearch.getRelatedArticles()).isEqualTo(UPDATED_RELATED_ARTICLES);
                assertThat(testKnowledgeBaseSearch.getReviewStatus()).isEqualTo(UPDATED_REVIEW_STATUS);
                assertThat(testKnowledgeBaseSearch.getReviewNotes()).isEqualTo(UPDATED_REVIEW_NOTES);
                assertThat(testKnowledgeBaseSearch.getLastReviewDate()).isEqualTo(UPDATED_LAST_REVIEW_DATE);
                assertThat(testKnowledgeBaseSearch.getPublishDate()).isEqualTo(UPDATED_PUBLISH_DATE);
                assertThat(testKnowledgeBaseSearch.getExpiryDate()).isEqualTo(UPDATED_EXPIRY_DATE);
                assertThat(testKnowledgeBaseSearch.getVersion()).isEqualTo(UPDATED_VERSION);
                assertThat(testKnowledgeBaseSearch.getLanguage()).isEqualTo(UPDATED_LANGUAGE);
                assertThat(testKnowledgeBaseSearch.getGeoRestrictions()).isEqualTo(UPDATED_GEO_RESTRICTIONS);
                assertThat(testKnowledgeBaseSearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testKnowledgeBaseSearch.getUpdatedDate()).isEqualTo(UPDATED_UPDATED_DATE);
                assertThat(testKnowledgeBaseSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
            });
    }

    @Test
    @Transactional
    void putNonExistingKnowledgeBase() throws Exception {
        int databaseSizeBeforeUpdate = knowledgeBaseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        knowledgeBase.setId(count.incrementAndGet());

        // Create the KnowledgeBase
        KnowledgeBaseDTO knowledgeBaseDTO = knowledgeBaseMapper.toDto(knowledgeBase);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restKnowledgeBaseMockMvc
            .perform(
                put(ENTITY_API_URL_ID, knowledgeBaseDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(knowledgeBaseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the KnowledgeBase in the database
        List<KnowledgeBase> knowledgeBaseList = knowledgeBaseRepository.findAll();
        assertThat(knowledgeBaseList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchKnowledgeBase() throws Exception {
        int databaseSizeBeforeUpdate = knowledgeBaseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        knowledgeBase.setId(count.incrementAndGet());

        // Create the KnowledgeBase
        KnowledgeBaseDTO knowledgeBaseDTO = knowledgeBaseMapper.toDto(knowledgeBase);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restKnowledgeBaseMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(knowledgeBaseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the KnowledgeBase in the database
        List<KnowledgeBase> knowledgeBaseList = knowledgeBaseRepository.findAll();
        assertThat(knowledgeBaseList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamKnowledgeBase() throws Exception {
        int databaseSizeBeforeUpdate = knowledgeBaseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        knowledgeBase.setId(count.incrementAndGet());

        // Create the KnowledgeBase
        KnowledgeBaseDTO knowledgeBaseDTO = knowledgeBaseMapper.toDto(knowledgeBase);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restKnowledgeBaseMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(knowledgeBaseDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the KnowledgeBase in the database
        List<KnowledgeBase> knowledgeBaseList = knowledgeBaseRepository.findAll();
        assertThat(knowledgeBaseList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateKnowledgeBaseWithPatch() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        int databaseSizeBeforeUpdate = knowledgeBaseRepository.findAll().size();

        // Update the knowledgeBase using partial update
        KnowledgeBase partialUpdatedKnowledgeBase = new KnowledgeBase();
        partialUpdatedKnowledgeBase.setId(knowledgeBase.getId());

        partialUpdatedKnowledgeBase
            .title(UPDATED_TITLE)
            .content(UPDATED_CONTENT)
            .tags(UPDATED_TAGS)
            .keywords(UPDATED_KEYWORDS)
            .difficulty(UPDATED_DIFFICULTY)
            .viewCount(UPDATED_VIEW_COUNT)
            .dislikeCount(UPDATED_DISLIKE_COUNT)
            .isPublic(UPDATED_IS_PUBLIC)
            .isFeatured(UPDATED_IS_FEATURED)
            .attachments(UPDATED_ATTACHMENTS)
            .relatedArticles(UPDATED_RELATED_ARTICLES)
            .reviewNotes(UPDATED_REVIEW_NOTES)
            .lastReviewDate(UPDATED_LAST_REVIEW_DATE)
            .expiryDate(UPDATED_EXPIRY_DATE)
            .version(UPDATED_VERSION);

        restKnowledgeBaseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedKnowledgeBase.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedKnowledgeBase))
            )
            .andExpect(status().isOk());

        // Validate the KnowledgeBase in the database
        List<KnowledgeBase> knowledgeBaseList = knowledgeBaseRepository.findAll();
        assertThat(knowledgeBaseList).hasSize(databaseSizeBeforeUpdate);
        KnowledgeBase testKnowledgeBase = knowledgeBaseList.get(knowledgeBaseList.size() - 1);
        assertThat(testKnowledgeBase.getTitle()).isEqualTo(UPDATED_TITLE);
        assertThat(testKnowledgeBase.getContent()).isEqualTo(UPDATED_CONTENT);
        assertThat(testKnowledgeBase.getSummary()).isEqualTo(DEFAULT_SUMMARY);
        assertThat(testKnowledgeBase.getCategory()).isEqualTo(DEFAULT_CATEGORY);
        assertThat(testKnowledgeBase.getSubCategory()).isEqualTo(DEFAULT_SUB_CATEGORY);
        assertThat(testKnowledgeBase.getTags()).isEqualTo(UPDATED_TAGS);
        assertThat(testKnowledgeBase.getKeywords()).isEqualTo(UPDATED_KEYWORDS);
        assertThat(testKnowledgeBase.getDifficulty()).isEqualTo(UPDATED_DIFFICULTY);
        assertThat(testKnowledgeBase.getViewCount()).isEqualTo(UPDATED_VIEW_COUNT);
        assertThat(testKnowledgeBase.getLikeCount()).isEqualTo(DEFAULT_LIKE_COUNT);
        assertThat(testKnowledgeBase.getDislikeCount()).isEqualTo(UPDATED_DISLIKE_COUNT);
        assertThat(testKnowledgeBase.getIsPublic()).isEqualTo(UPDATED_IS_PUBLIC);
        assertThat(testKnowledgeBase.getIsPinned()).isEqualTo(DEFAULT_IS_PINNED);
        assertThat(testKnowledgeBase.getIsFeatured()).isEqualTo(UPDATED_IS_FEATURED);
        assertThat(testKnowledgeBase.getAttachments()).isEqualTo(UPDATED_ATTACHMENTS);
        assertThat(testKnowledgeBase.getRelatedArticles()).isEqualTo(UPDATED_RELATED_ARTICLES);
        assertThat(testKnowledgeBase.getReviewStatus()).isEqualTo(DEFAULT_REVIEW_STATUS);
        assertThat(testKnowledgeBase.getReviewNotes()).isEqualTo(UPDATED_REVIEW_NOTES);
        assertThat(testKnowledgeBase.getLastReviewDate()).isEqualTo(UPDATED_LAST_REVIEW_DATE);
        assertThat(testKnowledgeBase.getPublishDate()).isEqualTo(DEFAULT_PUBLISH_DATE);
        assertThat(testKnowledgeBase.getExpiryDate()).isEqualTo(UPDATED_EXPIRY_DATE);
        assertThat(testKnowledgeBase.getVersion()).isEqualTo(UPDATED_VERSION);
        assertThat(testKnowledgeBase.getLanguage()).isEqualTo(DEFAULT_LANGUAGE);
        assertThat(testKnowledgeBase.getGeoRestrictions()).isEqualTo(DEFAULT_GEO_RESTRICTIONS);
        assertThat(testKnowledgeBase.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testKnowledgeBase.getUpdatedDate()).isEqualTo(DEFAULT_UPDATED_DATE);
        assertThat(testKnowledgeBase.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
    }

    @Test
    @Transactional
    void fullUpdateKnowledgeBaseWithPatch() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);

        int databaseSizeBeforeUpdate = knowledgeBaseRepository.findAll().size();

        // Update the knowledgeBase using partial update
        KnowledgeBase partialUpdatedKnowledgeBase = new KnowledgeBase();
        partialUpdatedKnowledgeBase.setId(knowledgeBase.getId());

        partialUpdatedKnowledgeBase
            .title(UPDATED_TITLE)
            .content(UPDATED_CONTENT)
            .summary(UPDATED_SUMMARY)
            .category(UPDATED_CATEGORY)
            .subCategory(UPDATED_SUB_CATEGORY)
            .tags(UPDATED_TAGS)
            .keywords(UPDATED_KEYWORDS)
            .difficulty(UPDATED_DIFFICULTY)
            .viewCount(UPDATED_VIEW_COUNT)
            .likeCount(UPDATED_LIKE_COUNT)
            .dislikeCount(UPDATED_DISLIKE_COUNT)
            .isPublic(UPDATED_IS_PUBLIC)
            .isPinned(UPDATED_IS_PINNED)
            .isFeatured(UPDATED_IS_FEATURED)
            .attachments(UPDATED_ATTACHMENTS)
            .relatedArticles(UPDATED_RELATED_ARTICLES)
            .reviewStatus(UPDATED_REVIEW_STATUS)
            .reviewNotes(UPDATED_REVIEW_NOTES)
            .lastReviewDate(UPDATED_LAST_REVIEW_DATE)
            .publishDate(UPDATED_PUBLISH_DATE)
            .expiryDate(UPDATED_EXPIRY_DATE)
            .version(UPDATED_VERSION)
            .language(UPDATED_LANGUAGE)
            .geoRestrictions(UPDATED_GEO_RESTRICTIONS)
            .createdDate(UPDATED_CREATED_DATE)
            .updatedDate(UPDATED_UPDATED_DATE)
            .isActive(UPDATED_IS_ACTIVE);

        restKnowledgeBaseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedKnowledgeBase.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedKnowledgeBase))
            )
            .andExpect(status().isOk());

        // Validate the KnowledgeBase in the database
        List<KnowledgeBase> knowledgeBaseList = knowledgeBaseRepository.findAll();
        assertThat(knowledgeBaseList).hasSize(databaseSizeBeforeUpdate);
        KnowledgeBase testKnowledgeBase = knowledgeBaseList.get(knowledgeBaseList.size() - 1);
        assertThat(testKnowledgeBase.getTitle()).isEqualTo(UPDATED_TITLE);
        assertThat(testKnowledgeBase.getContent()).isEqualTo(UPDATED_CONTENT);
        assertThat(testKnowledgeBase.getSummary()).isEqualTo(UPDATED_SUMMARY);
        assertThat(testKnowledgeBase.getCategory()).isEqualTo(UPDATED_CATEGORY);
        assertThat(testKnowledgeBase.getSubCategory()).isEqualTo(UPDATED_SUB_CATEGORY);
        assertThat(testKnowledgeBase.getTags()).isEqualTo(UPDATED_TAGS);
        assertThat(testKnowledgeBase.getKeywords()).isEqualTo(UPDATED_KEYWORDS);
        assertThat(testKnowledgeBase.getDifficulty()).isEqualTo(UPDATED_DIFFICULTY);
        assertThat(testKnowledgeBase.getViewCount()).isEqualTo(UPDATED_VIEW_COUNT);
        assertThat(testKnowledgeBase.getLikeCount()).isEqualTo(UPDATED_LIKE_COUNT);
        assertThat(testKnowledgeBase.getDislikeCount()).isEqualTo(UPDATED_DISLIKE_COUNT);
        assertThat(testKnowledgeBase.getIsPublic()).isEqualTo(UPDATED_IS_PUBLIC);
        assertThat(testKnowledgeBase.getIsPinned()).isEqualTo(UPDATED_IS_PINNED);
        assertThat(testKnowledgeBase.getIsFeatured()).isEqualTo(UPDATED_IS_FEATURED);
        assertThat(testKnowledgeBase.getAttachments()).isEqualTo(UPDATED_ATTACHMENTS);
        assertThat(testKnowledgeBase.getRelatedArticles()).isEqualTo(UPDATED_RELATED_ARTICLES);
        assertThat(testKnowledgeBase.getReviewStatus()).isEqualTo(UPDATED_REVIEW_STATUS);
        assertThat(testKnowledgeBase.getReviewNotes()).isEqualTo(UPDATED_REVIEW_NOTES);
        assertThat(testKnowledgeBase.getLastReviewDate()).isEqualTo(UPDATED_LAST_REVIEW_DATE);
        assertThat(testKnowledgeBase.getPublishDate()).isEqualTo(UPDATED_PUBLISH_DATE);
        assertThat(testKnowledgeBase.getExpiryDate()).isEqualTo(UPDATED_EXPIRY_DATE);
        assertThat(testKnowledgeBase.getVersion()).isEqualTo(UPDATED_VERSION);
        assertThat(testKnowledgeBase.getLanguage()).isEqualTo(UPDATED_LANGUAGE);
        assertThat(testKnowledgeBase.getGeoRestrictions()).isEqualTo(UPDATED_GEO_RESTRICTIONS);
        assertThat(testKnowledgeBase.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testKnowledgeBase.getUpdatedDate()).isEqualTo(UPDATED_UPDATED_DATE);
        assertThat(testKnowledgeBase.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void patchNonExistingKnowledgeBase() throws Exception {
        int databaseSizeBeforeUpdate = knowledgeBaseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        knowledgeBase.setId(count.incrementAndGet());

        // Create the KnowledgeBase
        KnowledgeBaseDTO knowledgeBaseDTO = knowledgeBaseMapper.toDto(knowledgeBase);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restKnowledgeBaseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, knowledgeBaseDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(knowledgeBaseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the KnowledgeBase in the database
        List<KnowledgeBase> knowledgeBaseList = knowledgeBaseRepository.findAll();
        assertThat(knowledgeBaseList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchKnowledgeBase() throws Exception {
        int databaseSizeBeforeUpdate = knowledgeBaseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        knowledgeBase.setId(count.incrementAndGet());

        // Create the KnowledgeBase
        KnowledgeBaseDTO knowledgeBaseDTO = knowledgeBaseMapper.toDto(knowledgeBase);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restKnowledgeBaseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(knowledgeBaseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the KnowledgeBase in the database
        List<KnowledgeBase> knowledgeBaseList = knowledgeBaseRepository.findAll();
        assertThat(knowledgeBaseList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamKnowledgeBase() throws Exception {
        int databaseSizeBeforeUpdate = knowledgeBaseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        knowledgeBase.setId(count.incrementAndGet());

        // Create the KnowledgeBase
        KnowledgeBaseDTO knowledgeBaseDTO = knowledgeBaseMapper.toDto(knowledgeBase);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restKnowledgeBaseMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(knowledgeBaseDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the KnowledgeBase in the database
        List<KnowledgeBase> knowledgeBaseList = knowledgeBaseRepository.findAll();
        assertThat(knowledgeBaseList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteKnowledgeBase() throws Exception {
        // Initialize the database
        knowledgeBaseRepository.saveAndFlush(knowledgeBase);
        knowledgeBaseRepository.save(knowledgeBase);
        knowledgeBaseSearchRepository.save(knowledgeBase);

        int databaseSizeBeforeDelete = knowledgeBaseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the knowledgeBase
        restKnowledgeBaseMockMvc
            .perform(delete(ENTITY_API_URL_ID, knowledgeBase.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<KnowledgeBase> knowledgeBaseList = knowledgeBaseRepository.findAll();
        assertThat(knowledgeBaseList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(knowledgeBaseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchKnowledgeBase() throws Exception {
        // Initialize the database
        knowledgeBase = knowledgeBaseRepository.saveAndFlush(knowledgeBase);
        knowledgeBaseSearchRepository.save(knowledgeBase);

        // Search the knowledgeBase
        restKnowledgeBaseMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + knowledgeBase.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(knowledgeBase.getId().intValue())))
            .andExpect(jsonPath("$.[*].title").value(hasItem(DEFAULT_TITLE)))
            .andExpect(jsonPath("$.[*].content").value(hasItem(DEFAULT_CONTENT)))
            .andExpect(jsonPath("$.[*].summary").value(hasItem(DEFAULT_SUMMARY)))
            .andExpect(jsonPath("$.[*].category").value(hasItem(DEFAULT_CATEGORY.toString())))
            .andExpect(jsonPath("$.[*].subCategory").value(hasItem(DEFAULT_SUB_CATEGORY)))
            .andExpect(jsonPath("$.[*].tags").value(hasItem(DEFAULT_TAGS)))
            .andExpect(jsonPath("$.[*].keywords").value(hasItem(DEFAULT_KEYWORDS)))
            .andExpect(jsonPath("$.[*].difficulty").value(hasItem(DEFAULT_DIFFICULTY.toString())))
            .andExpect(jsonPath("$.[*].viewCount").value(hasItem(DEFAULT_VIEW_COUNT)))
            .andExpect(jsonPath("$.[*].likeCount").value(hasItem(DEFAULT_LIKE_COUNT)))
            .andExpect(jsonPath("$.[*].dislikeCount").value(hasItem(DEFAULT_DISLIKE_COUNT)))
            .andExpect(jsonPath("$.[*].isPublic").value(hasItem(DEFAULT_IS_PUBLIC.booleanValue())))
            .andExpect(jsonPath("$.[*].isPinned").value(hasItem(DEFAULT_IS_PINNED.booleanValue())))
            .andExpect(jsonPath("$.[*].isFeatured").value(hasItem(DEFAULT_IS_FEATURED.booleanValue())))
            .andExpect(jsonPath("$.[*].attachments").value(hasItem(DEFAULT_ATTACHMENTS)))
            .andExpect(jsonPath("$.[*].relatedArticles").value(hasItem(DEFAULT_RELATED_ARTICLES)))
            .andExpect(jsonPath("$.[*].reviewStatus").value(hasItem(DEFAULT_REVIEW_STATUS.toString())))
            .andExpect(jsonPath("$.[*].reviewNotes").value(hasItem(DEFAULT_REVIEW_NOTES)))
            .andExpect(jsonPath("$.[*].lastReviewDate").value(hasItem(DEFAULT_LAST_REVIEW_DATE.toString())))
            .andExpect(jsonPath("$.[*].publishDate").value(hasItem(DEFAULT_PUBLISH_DATE.toString())))
            .andExpect(jsonPath("$.[*].expiryDate").value(hasItem(DEFAULT_EXPIRY_DATE.toString())))
            .andExpect(jsonPath("$.[*].version").value(hasItem(DEFAULT_VERSION)))
            .andExpect(jsonPath("$.[*].language").value(hasItem(DEFAULT_LANGUAGE)))
            .andExpect(jsonPath("$.[*].geoRestrictions").value(hasItem(DEFAULT_GEO_RESTRICTIONS)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].updatedDate").value(hasItem(DEFAULT_UPDATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())));
    }
}
