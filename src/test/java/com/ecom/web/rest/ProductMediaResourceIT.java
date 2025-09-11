package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.ProductMedia;
import com.ecom.domain.User;
import com.ecom.domain.enumeration.MediaType;
import com.ecom.repository.ProductMediaRepository;
import com.ecom.repository.search.ProductMediaSearchRepository;
import com.ecom.service.dto.ProductMediaDTO;
import com.ecom.service.mapper.ProductMediaMapper;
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
// import org.springframework.http.MediaType; // Removed import statement
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link ProductMediaResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ProductMediaResourceIT {

    private static final String DEFAULT_MEDIA_URL = "AAAAAAAAAA";
    private static final String UPDATED_MEDIA_URL = "BBBBBBBBBB";

    private static final MediaType DEFAULT_MEDIA_TYPE = MediaType.IMAGE;
    private static final MediaType UPDATED_MEDIA_TYPE = MediaType.VIDEO;

    private static final String DEFAULT_ALT_TEXT = "AAAAAAAAAA";
    private static final String UPDATED_ALT_TEXT = "BBBBBBBBBB";

    private static final String DEFAULT_TITLE = "AAAAAAAAAA";
    private static final String UPDATED_TITLE = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_MAIN = false;
    private static final Boolean UPDATED_IS_MAIN = true;

    private static final Integer DEFAULT_SORT_ORDER = 1;
    private static final Integer UPDATED_SORT_ORDER = 2;

    private static final Long DEFAULT_FILE_SIZE = 1L;
    private static final Long UPDATED_FILE_SIZE = 2L;

    private static final String DEFAULT_MIME_TYPE = "AAAAAAAAAA";
    private static final String UPDATED_MIME_TYPE = "BBBBBBBBBB";

    private static final Integer DEFAULT_WIDTH = 1;
    private static final Integer UPDATED_WIDTH = 2;

    private static final Integer DEFAULT_HEIGHT = 1;
    private static final Integer UPDATED_HEIGHT = 2;

    private static final Integer DEFAULT_DURATION = 1;
    private static final Integer UPDATED_DURATION = 2;

    private static final String DEFAULT_THUMBNAIL_URL = "AAAAAAAAAA";
    private static final String UPDATED_THUMBNAIL_URL = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final Boolean DEFAULT_IS_VARIANT_SPECIFIC = false;
    private static final Boolean UPDATED_IS_VARIANT_SPECIFIC = true;

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_MODIFIED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_MODIFIED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/product-medias";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/product-medias";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ProductMediaRepository productMediaRepository;

    @Autowired
    private ProductMediaMapper productMediaMapper;

    @Autowired
    private ProductMediaSearchRepository productMediaSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restProductMediaMockMvc;

    private ProductMedia productMedia;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ProductMedia createEntity(EntityManager em) {
        ProductMedia productMedia = new ProductMedia()
            .mediaUrl(DEFAULT_MEDIA_URL)
            .mediaType(DEFAULT_MEDIA_TYPE)
            .altText(DEFAULT_ALT_TEXT)
            .title(DEFAULT_TITLE)
            .description(DEFAULT_DESCRIPTION)
            .isMain(DEFAULT_IS_MAIN)
            .sortOrder(DEFAULT_SORT_ORDER)
            .fileSize(DEFAULT_FILE_SIZE)
            .mimeType(DEFAULT_MIME_TYPE)
            .width(DEFAULT_WIDTH)
            .height(DEFAULT_HEIGHT)
            .duration(DEFAULT_DURATION)
            .thumbnailUrl(DEFAULT_THUMBNAIL_URL)
            .isActive(DEFAULT_IS_ACTIVE)
            .isVariantSpecific(DEFAULT_IS_VARIANT_SPECIFIC)
            .createdDate(DEFAULT_CREATED_DATE)
            .modifiedDate(DEFAULT_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        productMedia.setCreatedBy(user);
        return productMedia;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ProductMedia createUpdatedEntity(EntityManager em) {
        ProductMedia productMedia = new ProductMedia()
            .mediaUrl(UPDATED_MEDIA_URL)
            .mediaType(UPDATED_MEDIA_TYPE)
            .altText(UPDATED_ALT_TEXT)
            .title(UPDATED_TITLE)
            .description(UPDATED_DESCRIPTION)
            .isMain(UPDATED_IS_MAIN)
            .sortOrder(UPDATED_SORT_ORDER)
            .fileSize(UPDATED_FILE_SIZE)
            .mimeType(UPDATED_MIME_TYPE)
            .width(UPDATED_WIDTH)
            .height(UPDATED_HEIGHT)
            .duration(UPDATED_DURATION)
            .thumbnailUrl(UPDATED_THUMBNAIL_URL)
            .isActive(UPDATED_IS_ACTIVE)
            .isVariantSpecific(UPDATED_IS_VARIANT_SPECIFIC)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        productMedia.setCreatedBy(user);
        return productMedia;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        productMediaSearchRepository.deleteAll();
        assertThat(productMediaSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        productMedia = createEntity(em);
    }

    @Test
    @Transactional
    void createProductMedia() throws Exception {
        int databaseSizeBeforeCreate = productMediaRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productMediaSearchRepository.findAll());
        // Create the ProductMedia
        ProductMediaDTO productMediaDTO = productMediaMapper.toDto(productMedia);
        restProductMediaMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productMediaDTO))
            )
            .andExpect(status().isCreated());

        // Validate the ProductMedia in the database
        List<ProductMedia> productMediaList = productMediaRepository.findAll();
        assertThat(productMediaList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(productMediaSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        ProductMedia testProductMedia = productMediaList.get(productMediaList.size() - 1);
        assertThat(testProductMedia.getMediaUrl()).isEqualTo(DEFAULT_MEDIA_URL);
        assertThat(testProductMedia.getMediaType()).isEqualTo(DEFAULT_MEDIA_TYPE);
        assertThat(testProductMedia.getAltText()).isEqualTo(DEFAULT_ALT_TEXT);
        assertThat(testProductMedia.getTitle()).isEqualTo(DEFAULT_TITLE);
        assertThat(testProductMedia.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testProductMedia.getIsMain()).isEqualTo(DEFAULT_IS_MAIN);
        assertThat(testProductMedia.getSortOrder()).isEqualTo(DEFAULT_SORT_ORDER);
        assertThat(testProductMedia.getFileSize()).isEqualTo(DEFAULT_FILE_SIZE);
        assertThat(testProductMedia.getMimeType()).isEqualTo(DEFAULT_MIME_TYPE);
        assertThat(testProductMedia.getWidth()).isEqualTo(DEFAULT_WIDTH);
        assertThat(testProductMedia.getHeight()).isEqualTo(DEFAULT_HEIGHT);
        assertThat(testProductMedia.getDuration()).isEqualTo(DEFAULT_DURATION);
        assertThat(testProductMedia.getThumbnailUrl()).isEqualTo(DEFAULT_THUMBNAIL_URL);
        assertThat(testProductMedia.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testProductMedia.getIsVariantSpecific()).isEqualTo(DEFAULT_IS_VARIANT_SPECIFIC);
        assertThat(testProductMedia.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testProductMedia.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void createProductMediaWithExistingId() throws Exception {
        // Create the ProductMedia with an existing ID
        productMedia.setId(1L);
        ProductMediaDTO productMediaDTO = productMediaMapper.toDto(productMedia);

        int databaseSizeBeforeCreate = productMediaRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productMediaSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restProductMediaMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productMediaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductMedia in the database
        List<ProductMedia> productMediaList = productMediaRepository.findAll();
        assertThat(productMediaList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productMediaSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkMediaUrlIsRequired() throws Exception {
        int databaseSizeBeforeTest = productMediaRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productMediaSearchRepository.findAll());
        // set the field null
        productMedia.setMediaUrl(null);

        // Create the ProductMedia, which fails.
        ProductMediaDTO productMediaDTO = productMediaMapper.toDto(productMedia);

        restProductMediaMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productMediaDTO))
            )
            .andExpect(status().isBadRequest());

        List<ProductMedia> productMediaList = productMediaRepository.findAll();
        assertThat(productMediaList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productMediaSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkMediaTypeIsRequired() throws Exception {
        int databaseSizeBeforeTest = productMediaRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productMediaSearchRepository.findAll());
        // set the field null
        productMedia.setMediaType(null);

        // Create the ProductMedia, which fails.
        ProductMediaDTO productMediaDTO = productMediaMapper.toDto(productMedia);

        restProductMediaMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productMediaDTO))
            )
            .andExpect(status().isBadRequest());

        List<ProductMedia> productMediaList = productMediaRepository.findAll();
        assertThat(productMediaList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productMediaSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = productMediaRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productMediaSearchRepository.findAll());
        // set the field null
        productMedia.setIsActive(null);

        // Create the ProductMedia, which fails.
        ProductMediaDTO productMediaDTO = productMediaMapper.toDto(productMedia);

        restProductMediaMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productMediaDTO))
            )
            .andExpect(status().isBadRequest());

        List<ProductMedia> productMediaList = productMediaRepository.findAll();
        assertThat(productMediaList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productMediaSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = productMediaRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productMediaSearchRepository.findAll());
        // set the field null
        productMedia.setCreatedDate(null);

        // Create the ProductMedia, which fails.
        ProductMediaDTO productMediaDTO = productMediaMapper.toDto(productMedia);

        restProductMediaMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productMediaDTO))
            )
            .andExpect(status().isBadRequest());

        List<ProductMedia> productMediaList = productMediaRepository.findAll();
        assertThat(productMediaList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productMediaSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllProductMedias() throws Exception {
        // Initialize the database
        productMediaRepository.saveAndFlush(productMedia);

        // Get all the productMediaList
        restProductMediaMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(org.springframework.http.MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(productMedia.getId().intValue())))
            .andExpect(jsonPath("$.[*].mediaUrl").value(hasItem(DEFAULT_MEDIA_URL)))
            .andExpect(jsonPath("$.[*].mediaType").value(hasItem(DEFAULT_MEDIA_TYPE.toString())))
            .andExpect(jsonPath("$.[*].altText").value(hasItem(DEFAULT_ALT_TEXT)))
            .andExpect(jsonPath("$.[*].title").value(hasItem(DEFAULT_TITLE)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].isMain").value(hasItem(DEFAULT_IS_MAIN.booleanValue())))
            .andExpect(jsonPath("$.[*].sortOrder").value(hasItem(DEFAULT_SORT_ORDER)))
            .andExpect(jsonPath("$.[*].fileSize").value(hasItem(DEFAULT_FILE_SIZE.intValue())))
            .andExpect(jsonPath("$.[*].mimeType").value(hasItem(DEFAULT_MIME_TYPE)))
            .andExpect(jsonPath("$.[*].width").value(hasItem(DEFAULT_WIDTH)))
            .andExpect(jsonPath("$.[*].height").value(hasItem(DEFAULT_HEIGHT)))
            .andExpect(jsonPath("$.[*].duration").value(hasItem(DEFAULT_DURATION)))
            .andExpect(jsonPath("$.[*].thumbnailUrl").value(hasItem(DEFAULT_THUMBNAIL_URL)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].isVariantSpecific").value(hasItem(DEFAULT_IS_VARIANT_SPECIFIC.booleanValue())))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }

    @Test
    @Transactional
    void getProductMedia() throws Exception {
        // Initialize the database
        productMediaRepository.saveAndFlush(productMedia);

        // Get the productMedia
        restProductMediaMockMvc
            .perform(get(ENTITY_API_URL_ID, productMedia.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(org.springframework.http.MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(productMedia.getId().intValue()))
            .andExpect(jsonPath("$.mediaUrl").value(DEFAULT_MEDIA_URL))
            .andExpect(jsonPath("$.mediaType").value(DEFAULT_MEDIA_TYPE.toString()))
            .andExpect(jsonPath("$.altText").value(DEFAULT_ALT_TEXT))
            .andExpect(jsonPath("$.title").value(DEFAULT_TITLE))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.isMain").value(DEFAULT_IS_MAIN.booleanValue()))
            .andExpect(jsonPath("$.sortOrder").value(DEFAULT_SORT_ORDER))
            .andExpect(jsonPath("$.fileSize").value(DEFAULT_FILE_SIZE.intValue()))
            .andExpect(jsonPath("$.mimeType").value(DEFAULT_MIME_TYPE))
            .andExpect(jsonPath("$.width").value(DEFAULT_WIDTH))
            .andExpect(jsonPath("$.height").value(DEFAULT_HEIGHT))
            .andExpect(jsonPath("$.duration").value(DEFAULT_DURATION))
            .andExpect(jsonPath("$.thumbnailUrl").value(DEFAULT_THUMBNAIL_URL))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.isVariantSpecific").value(DEFAULT_IS_VARIANT_SPECIFIC.booleanValue()))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.modifiedDate").value(DEFAULT_MODIFIED_DATE.toString()));
    }

    @Test
    @Transactional
    void getNonExistingProductMedia() throws Exception {
        // Get the productMedia
        restProductMediaMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingProductMedia() throws Exception {
        // ...existing code...

        int databaseSizeBeforeUpdate = productMediaRepository.findAll().size();
        productMediaSearchRepository.save(productMedia);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productMediaSearchRepository.findAll());

        // Update the productMedia
        ProductMedia updatedProductMedia = productMediaRepository.findById(productMedia.getId()).get();
        // Disconnect from session so that the updates on updatedProductMedia are not directly saved in db
        em.detach(updatedProductMedia);
        updatedProductMedia
            .mediaUrl(UPDATED_MEDIA_URL)
            .mediaType(UPDATED_MEDIA_TYPE)
            .altText(UPDATED_ALT_TEXT)
            .title(UPDATED_TITLE)
            .description(UPDATED_DESCRIPTION)
            .fileSize(UPDATED_FILE_SIZE)
            .mimeType(UPDATED_MIME_TYPE)
            .width(UPDATED_WIDTH)
            .height(UPDATED_HEIGHT)
            .duration(UPDATED_DURATION)
            .thumbnailUrl(UPDATED_THUMBNAIL_URL)
            .isActive(UPDATED_IS_ACTIVE)
            .isVariantSpecific(UPDATED_IS_VARIANT_SPECIFIC)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        ProductMediaDTO productMediaDTO = productMediaMapper.toDto(updatedProductMedia);

        restProductMediaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, productMediaDTO.getId())
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productMediaDTO))
            )
            .andExpect(status().isOk());

        // Validate the ProductMedia in the database
        List<ProductMedia> productMediaList = productMediaRepository.findAll();
        assertThat(productMediaList).hasSize(databaseSizeBeforeUpdate);
        ProductMedia testProductMedia = productMediaList.get(productMediaList.size() - 1);
        assertThat(testProductMedia.getMediaUrl()).isEqualTo(UPDATED_MEDIA_URL);
        assertThat(testProductMedia.getMediaType()).isEqualTo(UPDATED_MEDIA_TYPE);
        assertThat(testProductMedia.getAltText()).isEqualTo(UPDATED_ALT_TEXT);
        assertThat(testProductMedia.getTitle()).isEqualTo(UPDATED_TITLE);
        assertThat(testProductMedia.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testProductMedia.getIsMain()).isEqualTo(UPDATED_IS_MAIN);
        assertThat(testProductMedia.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
        assertThat(testProductMedia.getFileSize()).isEqualTo(UPDATED_FILE_SIZE);
        assertThat(testProductMedia.getMimeType()).isEqualTo(UPDATED_MIME_TYPE);
        assertThat(testProductMedia.getWidth()).isEqualTo(UPDATED_WIDTH);
        assertThat(testProductMedia.getHeight()).isEqualTo(UPDATED_HEIGHT);
        assertThat(testProductMedia.getDuration()).isEqualTo(UPDATED_DURATION);
        assertThat(testProductMedia.getThumbnailUrl()).isEqualTo(UPDATED_THUMBNAIL_URL);
        assertThat(testProductMedia.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testProductMedia.getIsVariantSpecific()).isEqualTo(UPDATED_IS_VARIANT_SPECIFIC);
        assertThat(testProductMedia.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testProductMedia.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(productMediaSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<ProductMedia> productMediaSearchList = IterableUtils.toList(productMediaSearchRepository.findAll());
                ProductMedia testProductMediaSearch = productMediaSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testProductMediaSearch.getMediaUrl()).isEqualTo(UPDATED_MEDIA_URL);
                assertThat(testProductMediaSearch.getMediaType()).isEqualTo(UPDATED_MEDIA_TYPE);
                assertThat(testProductMediaSearch.getAltText()).isEqualTo(UPDATED_ALT_TEXT);
                assertThat(testProductMediaSearch.getTitle()).isEqualTo(UPDATED_TITLE);
                assertThat(testProductMediaSearch.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
                assertThat(testProductMediaSearch.getIsMain()).isEqualTo(UPDATED_IS_MAIN);
                assertThat(testProductMediaSearch.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
                assertThat(testProductMediaSearch.getFileSize()).isEqualTo(UPDATED_FILE_SIZE);
                assertThat(testProductMediaSearch.getMimeType()).isEqualTo(UPDATED_MIME_TYPE);
                assertThat(testProductMediaSearch.getWidth()).isEqualTo(UPDATED_WIDTH);
                assertThat(testProductMediaSearch.getHeight()).isEqualTo(UPDATED_HEIGHT);
                assertThat(testProductMediaSearch.getDuration()).isEqualTo(UPDATED_DURATION);
                assertThat(testProductMediaSearch.getThumbnailUrl()).isEqualTo(UPDATED_THUMBNAIL_URL);
                assertThat(testProductMediaSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testProductMediaSearch.getIsVariantSpecific()).isEqualTo(UPDATED_IS_VARIANT_SPECIFIC);
                assertThat(testProductMediaSearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testProductMediaSearch.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
            });
    }

    @Test
    @Transactional
    void putNonExistingProductMedia() throws Exception {
        int databaseSizeBeforeUpdate = productMediaRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productMediaSearchRepository.findAll());
        productMedia.setId(count.incrementAndGet());

        // Create the ProductMedia
        ProductMediaDTO productMediaDTO = productMediaMapper.toDto(productMedia);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restProductMediaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, productMediaDTO.getId())
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productMediaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductMedia in the database
        List<ProductMedia> productMediaList = productMediaRepository.findAll();
        assertThat(productMediaList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productMediaSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchProductMedia() throws Exception {
        int databaseSizeBeforeUpdate = productMediaRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productMediaSearchRepository.findAll());
        productMedia.setId(count.incrementAndGet());

        // Create the ProductMedia
        ProductMediaDTO productMediaDTO = productMediaMapper.toDto(productMedia);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductMediaMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productMediaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductMedia in the database
        List<ProductMedia> productMediaList = productMediaRepository.findAll();
        assertThat(productMediaList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productMediaSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamProductMedia() throws Exception {
        int databaseSizeBeforeUpdate = productMediaRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productMediaSearchRepository.findAll());
        productMedia.setId(count.incrementAndGet());

        // Create the ProductMedia
        ProductMediaDTO productMediaDTO = productMediaMapper.toDto(productMedia);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductMediaMockMvc
            .perform(
                put(ENTITY_API_URL)
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productMediaDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the ProductMedia in the database
        List<ProductMedia> productMediaList = productMediaRepository.findAll();
        assertThat(productMediaList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productMediaSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateProductMediaWithPatch() throws Exception {
        // Initialize the database
        productMediaRepository.saveAndFlush(productMedia);

        int databaseSizeBeforeUpdate = productMediaRepository.findAll().size();

        // Update the productMedia using partial update
        ProductMedia partialUpdatedProductMedia = new ProductMedia();
        partialUpdatedProductMedia.setId(productMedia.getId());

        partialUpdatedProductMedia
            .title(UPDATED_TITLE)
            .sortOrder(UPDATED_SORT_ORDER)
            .fileSize(UPDATED_FILE_SIZE)
            .duration(UPDATED_DURATION)
            .thumbnailUrl(UPDATED_THUMBNAIL_URL)
            .isActive(UPDATED_IS_ACTIVE);

        restProductMediaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedProductMedia.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedProductMedia))
            )
            .andExpect(status().isOk());

        // Validate the ProductMedia in the database
        List<ProductMedia> productMediaList = productMediaRepository.findAll();
        assertThat(productMediaList).hasSize(databaseSizeBeforeUpdate);
        ProductMedia testProductMedia = productMediaList.get(productMediaList.size() - 1);
        assertThat(testProductMedia.getMediaUrl()).isEqualTo(DEFAULT_MEDIA_URL);
        assertThat(testProductMedia.getMediaType()).isEqualTo(DEFAULT_MEDIA_TYPE);
        assertThat(testProductMedia.getAltText()).isEqualTo(DEFAULT_ALT_TEXT);
        assertThat(testProductMedia.getTitle()).isEqualTo(UPDATED_TITLE);
        assertThat(testProductMedia.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testProductMedia.getIsMain()).isEqualTo(DEFAULT_IS_MAIN);
        assertThat(testProductMedia.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
        assertThat(testProductMedia.getFileSize()).isEqualTo(UPDATED_FILE_SIZE);
        assertThat(testProductMedia.getMimeType()).isEqualTo(DEFAULT_MIME_TYPE);
        assertThat(testProductMedia.getWidth()).isEqualTo(DEFAULT_WIDTH);
        assertThat(testProductMedia.getHeight()).isEqualTo(DEFAULT_HEIGHT);
        assertThat(testProductMedia.getDuration()).isEqualTo(UPDATED_DURATION);
        assertThat(testProductMedia.getThumbnailUrl()).isEqualTo(UPDATED_THUMBNAIL_URL);
        assertThat(testProductMedia.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testProductMedia.getIsVariantSpecific()).isEqualTo(DEFAULT_IS_VARIANT_SPECIFIC);
        assertThat(testProductMedia.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testProductMedia.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void fullUpdateProductMediaWithPatch() throws Exception {
        // Initialize the database
        productMediaRepository.saveAndFlush(productMedia);

        int databaseSizeBeforeUpdate = productMediaRepository.findAll().size();

        // Update the productMedia using partial update
        ProductMedia partialUpdatedProductMedia = new ProductMedia();
        partialUpdatedProductMedia.setId(productMedia.getId());

        partialUpdatedProductMedia
            .mediaUrl(UPDATED_MEDIA_URL)
            .mediaType(UPDATED_MEDIA_TYPE)
            .altText(UPDATED_ALT_TEXT)
            .title(UPDATED_TITLE)
            .description(UPDATED_DESCRIPTION)
            .isMain(UPDATED_IS_MAIN)
            .sortOrder(UPDATED_SORT_ORDER)
            .fileSize(UPDATED_FILE_SIZE)
            .mimeType(UPDATED_MIME_TYPE)
            .width(UPDATED_WIDTH)
            .height(UPDATED_HEIGHT)
            .duration(UPDATED_DURATION)
            .thumbnailUrl(UPDATED_THUMBNAIL_URL)
            .isActive(UPDATED_IS_ACTIVE)
            .isVariantSpecific(UPDATED_IS_VARIANT_SPECIFIC)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restProductMediaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedProductMedia.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedProductMedia))
            )
            .andExpect(status().isOk());

        // Validate the ProductMedia in the database
        List<ProductMedia> productMediaList = productMediaRepository.findAll();
        assertThat(productMediaList).hasSize(databaseSizeBeforeUpdate);
        ProductMedia testProductMedia = productMediaList.get(productMediaList.size() - 1);
        assertThat(testProductMedia.getMediaUrl()).isEqualTo(UPDATED_MEDIA_URL);
        assertThat(testProductMedia.getMediaType()).isEqualTo(UPDATED_MEDIA_TYPE);
        assertThat(testProductMedia.getAltText()).isEqualTo(UPDATED_ALT_TEXT);
        assertThat(testProductMedia.getTitle()).isEqualTo(UPDATED_TITLE);
        assertThat(testProductMedia.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testProductMedia.getIsMain()).isEqualTo(UPDATED_IS_MAIN);
        assertThat(testProductMedia.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
        assertThat(testProductMedia.getFileSize()).isEqualTo(UPDATED_FILE_SIZE);
        assertThat(testProductMedia.getMimeType()).isEqualTo(UPDATED_MIME_TYPE);
        assertThat(testProductMedia.getWidth()).isEqualTo(UPDATED_WIDTH);
        assertThat(testProductMedia.getHeight()).isEqualTo(UPDATED_HEIGHT);
        assertThat(testProductMedia.getDuration()).isEqualTo(UPDATED_DURATION);
        assertThat(testProductMedia.getThumbnailUrl()).isEqualTo(UPDATED_THUMBNAIL_URL);
        assertThat(testProductMedia.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testProductMedia.getIsVariantSpecific()).isEqualTo(UPDATED_IS_VARIANT_SPECIFIC);
        assertThat(testProductMedia.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testProductMedia.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void patchNonExistingProductMedia() throws Exception {
        int databaseSizeBeforeUpdate = productMediaRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productMediaSearchRepository.findAll());
        productMedia.setId(count.incrementAndGet());

        // Create the ProductMedia
        ProductMediaDTO productMediaDTO = productMediaMapper.toDto(productMedia);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restProductMediaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, productMediaDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(productMediaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductMedia in the database
        List<ProductMedia> productMediaList = productMediaRepository.findAll();
        assertThat(productMediaList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productMediaSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchProductMedia() throws Exception {
        int databaseSizeBeforeUpdate = productMediaRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productMediaSearchRepository.findAll());
        productMedia.setId(count.incrementAndGet());

        // Create the ProductMedia
        ProductMediaDTO productMediaDTO = productMediaMapper.toDto(productMedia);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductMediaMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(productMediaDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductMedia in the database
        List<ProductMedia> productMediaList = productMediaRepository.findAll();
        assertThat(productMediaList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productMediaSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamProductMedia() throws Exception {
        int databaseSizeBeforeUpdate = productMediaRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productMediaSearchRepository.findAll());
        productMedia.setId(count.incrementAndGet());

        // Create the ProductMedia
        ProductMediaDTO productMediaDTO = productMediaMapper.toDto(productMedia);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductMediaMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(productMediaDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the ProductMedia in the database
        List<ProductMedia> productMediaList = productMediaRepository.findAll();
        assertThat(productMediaList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productMediaSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteProductMedia() throws Exception {
        // Initialize the database
        productMediaRepository.saveAndFlush(productMedia);
        productMediaRepository.save(productMedia);
        productMediaSearchRepository.save(productMedia);

        int databaseSizeBeforeDelete = productMediaRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productMediaSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the productMedia
        restProductMediaMockMvc
            .perform(delete(ENTITY_API_URL_ID, productMedia.getId()).accept(org.springframework.http.MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<ProductMedia> productMediaList = productMediaRepository.findAll();
        assertThat(productMediaList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productMediaSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchProductMedia() throws Exception {
        // Initialize the database
        productMedia = productMediaRepository.saveAndFlush(productMedia);
        productMediaSearchRepository.save(productMedia);

        // Search the productMedia
        restProductMediaMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + productMedia.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(org.springframework.http.MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(productMedia.getId().intValue())))
            .andExpect(jsonPath("$.[*].mediaUrl").value(hasItem(DEFAULT_MEDIA_URL)))
            .andExpect(jsonPath("$.[*].mediaType").value(hasItem(DEFAULT_MEDIA_TYPE.toString())))
            .andExpect(jsonPath("$.[*].altText").value(hasItem(DEFAULT_ALT_TEXT)))
            .andExpect(jsonPath("$.[*].title").value(hasItem(DEFAULT_TITLE)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].isMain").value(hasItem(DEFAULT_IS_MAIN.booleanValue())))
            .andExpect(jsonPath("$.[*].sortOrder").value(hasItem(DEFAULT_SORT_ORDER)))
            .andExpect(jsonPath("$.[*].fileSize").value(hasItem(DEFAULT_FILE_SIZE.intValue())))
            .andExpect(jsonPath("$.[*].mimeType").value(hasItem(DEFAULT_MIME_TYPE)))
            .andExpect(jsonPath("$.[*].width").value(hasItem(DEFAULT_WIDTH)))
            .andExpect(jsonPath("$.[*].height").value(hasItem(DEFAULT_HEIGHT)))
            .andExpect(jsonPath("$.[*].duration").value(hasItem(DEFAULT_DURATION)))
            .andExpect(jsonPath("$.[*].thumbnailUrl").value(hasItem(DEFAULT_THUMBNAIL_URL)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].isVariantSpecific").value(hasItem(DEFAULT_IS_VARIANT_SPECIFIC.booleanValue())))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }
}
