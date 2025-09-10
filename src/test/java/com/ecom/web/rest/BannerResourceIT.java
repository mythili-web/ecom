package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.Banner;
import com.ecom.domain.enumeration.BannerPosition;
import com.ecom.domain.enumeration.LinkType;
import com.ecom.repository.BannerRepository;
import com.ecom.repository.search.BannerSearchRepository;
import com.ecom.service.dto.BannerDTO;
import com.ecom.service.mapper.BannerMapper;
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
 * Integration tests for the {@link BannerResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class BannerResourceIT {

    private static final String DEFAULT_TITLE = "AAAAAAAAAA";
    private static final String UPDATED_TITLE = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final String DEFAULT_IMAGE_URL = "AAAAAAAAAA";
    private static final String UPDATED_IMAGE_URL = "BBBBBBBBBB";

    private static final String DEFAULT_MOBILE_IMAGE_URL = "AAAAAAAAAA";
    private static final String UPDATED_MOBILE_IMAGE_URL = "BBBBBBBBBB";

    private static final String DEFAULT_LINK_URL = "AAAAAAAAAA";
    private static final String UPDATED_LINK_URL = "BBBBBBBBBB";

    private static final LinkType DEFAULT_LINK_TYPE = LinkType.PRODUCT;
    private static final LinkType UPDATED_LINK_TYPE = LinkType.CATEGORY;

    private static final BannerPosition DEFAULT_POSITION = BannerPosition.HOME_HERO;
    private static final BannerPosition UPDATED_POSITION = BannerPosition.HOME_SECONDARY;

    private static final Instant DEFAULT_START_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_START_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_END_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_END_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final Integer DEFAULT_PRIORITY = 1;
    private static final Integer UPDATED_PRIORITY = 2;

    private static final Integer DEFAULT_CLICK_COUNT = 0;
    private static final Integer UPDATED_CLICK_COUNT = 1;

    private static final Integer DEFAULT_IMPRESSION_COUNT = 0;
    private static final Integer UPDATED_IMPRESSION_COUNT = 1;

    private static final String DEFAULT_TARGET_AUDIENCE = "AAAAAAAAAA";
    private static final String UPDATED_TARGET_AUDIENCE = "BBBBBBBBBB";

    private static final String DEFAULT_DEVICE_TYPE = "AAAAAAAAAA";
    private static final String UPDATED_DEVICE_TYPE = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/banners";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/banners";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private BannerRepository bannerRepository;

    @Autowired
    private BannerMapper bannerMapper;

    @Autowired
    private BannerSearchRepository bannerSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restBannerMockMvc;

    private Banner banner;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Banner createEntity(EntityManager em) {
        Banner banner = new Banner()
            .title(DEFAULT_TITLE)
            .description(DEFAULT_DESCRIPTION)
            .imageUrl(DEFAULT_IMAGE_URL)
            .mobileImageUrl(DEFAULT_MOBILE_IMAGE_URL)
            .linkUrl(DEFAULT_LINK_URL)
            .linkType(DEFAULT_LINK_TYPE)
            .position(DEFAULT_POSITION)
            .startDate(DEFAULT_START_DATE)
            .endDate(DEFAULT_END_DATE)
            .isActive(DEFAULT_IS_ACTIVE)
            .priority(DEFAULT_PRIORITY)
            .clickCount(DEFAULT_CLICK_COUNT)
            .impressionCount(DEFAULT_IMPRESSION_COUNT)
            .targetAudience(DEFAULT_TARGET_AUDIENCE)
            .deviceType(DEFAULT_DEVICE_TYPE);
        return banner;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Banner createUpdatedEntity(EntityManager em) {
        Banner banner = new Banner()
            .title(UPDATED_TITLE)
            .description(UPDATED_DESCRIPTION)
            .imageUrl(UPDATED_IMAGE_URL)
            .mobileImageUrl(UPDATED_MOBILE_IMAGE_URL)
            .linkUrl(UPDATED_LINK_URL)
            .linkType(UPDATED_LINK_TYPE)
            .position(UPDATED_POSITION)
            .startDate(UPDATED_START_DATE)
            .endDate(UPDATED_END_DATE)
            .isActive(UPDATED_IS_ACTIVE)
            .priority(UPDATED_PRIORITY)
            .clickCount(UPDATED_CLICK_COUNT)
            .impressionCount(UPDATED_IMPRESSION_COUNT)
            .targetAudience(UPDATED_TARGET_AUDIENCE)
            .deviceType(UPDATED_DEVICE_TYPE);
        return banner;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        bannerSearchRepository.deleteAll();
        assertThat(bannerSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        banner = createEntity(em);
    }

    @Test
    @Transactional
    void createBanner() throws Exception {
        int databaseSizeBeforeCreate = bannerRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bannerSearchRepository.findAll());
        // Create the Banner
        BannerDTO bannerDTO = bannerMapper.toDto(banner);
        restBannerMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(bannerDTO)))
            .andExpect(status().isCreated());

        // Validate the Banner in the database
        List<Banner> bannerList = bannerRepository.findAll();
        assertThat(bannerList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(bannerSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        Banner testBanner = bannerList.get(bannerList.size() - 1);
        assertThat(testBanner.getTitle()).isEqualTo(DEFAULT_TITLE);
        assertThat(testBanner.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testBanner.getImageUrl()).isEqualTo(DEFAULT_IMAGE_URL);
        assertThat(testBanner.getMobileImageUrl()).isEqualTo(DEFAULT_MOBILE_IMAGE_URL);
        assertThat(testBanner.getLinkUrl()).isEqualTo(DEFAULT_LINK_URL);
        assertThat(testBanner.getLinkType()).isEqualTo(DEFAULT_LINK_TYPE);
        assertThat(testBanner.getPosition()).isEqualTo(DEFAULT_POSITION);
        assertThat(testBanner.getStartDate()).isEqualTo(DEFAULT_START_DATE);
        assertThat(testBanner.getEndDate()).isEqualTo(DEFAULT_END_DATE);
        assertThat(testBanner.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testBanner.getPriority()).isEqualTo(DEFAULT_PRIORITY);
        assertThat(testBanner.getClickCount()).isEqualTo(DEFAULT_CLICK_COUNT);
        assertThat(testBanner.getImpressionCount()).isEqualTo(DEFAULT_IMPRESSION_COUNT);
        assertThat(testBanner.getTargetAudience()).isEqualTo(DEFAULT_TARGET_AUDIENCE);
        assertThat(testBanner.getDeviceType()).isEqualTo(DEFAULT_DEVICE_TYPE);
    }

    @Test
    @Transactional
    void createBannerWithExistingId() throws Exception {
        // Create the Banner with an existing ID
        banner.setId(1L);
        BannerDTO bannerDTO = bannerMapper.toDto(banner);

        int databaseSizeBeforeCreate = bannerRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bannerSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restBannerMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(bannerDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Banner in the database
        List<Banner> bannerList = bannerRepository.findAll();
        assertThat(bannerList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bannerSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkTitleIsRequired() throws Exception {
        int databaseSizeBeforeTest = bannerRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bannerSearchRepository.findAll());
        // set the field null
        banner.setTitle(null);

        // Create the Banner, which fails.
        BannerDTO bannerDTO = bannerMapper.toDto(banner);

        restBannerMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(bannerDTO)))
            .andExpect(status().isBadRequest());

        List<Banner> bannerList = bannerRepository.findAll();
        assertThat(bannerList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bannerSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkImageUrlIsRequired() throws Exception {
        int databaseSizeBeforeTest = bannerRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bannerSearchRepository.findAll());
        // set the field null
        banner.setImageUrl(null);

        // Create the Banner, which fails.
        BannerDTO bannerDTO = bannerMapper.toDto(banner);

        restBannerMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(bannerDTO)))
            .andExpect(status().isBadRequest());

        List<Banner> bannerList = bannerRepository.findAll();
        assertThat(bannerList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bannerSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkPositionIsRequired() throws Exception {
        int databaseSizeBeforeTest = bannerRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bannerSearchRepository.findAll());
        // set the field null
        banner.setPosition(null);

        // Create the Banner, which fails.
        BannerDTO bannerDTO = bannerMapper.toDto(banner);

        restBannerMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(bannerDTO)))
            .andExpect(status().isBadRequest());

        List<Banner> bannerList = bannerRepository.findAll();
        assertThat(bannerList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bannerSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = bannerRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bannerSearchRepository.findAll());
        // set the field null
        banner.setIsActive(null);

        // Create the Banner, which fails.
        BannerDTO bannerDTO = bannerMapper.toDto(banner);

        restBannerMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(bannerDTO)))
            .andExpect(status().isBadRequest());

        List<Banner> bannerList = bannerRepository.findAll();
        assertThat(bannerList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bannerSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllBanners() throws Exception {
        // Initialize the database
        bannerRepository.saveAndFlush(banner);

        // Get all the bannerList
        restBannerMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(banner.getId().intValue())))
            .andExpect(jsonPath("$.[*].title").value(hasItem(DEFAULT_TITLE)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].imageUrl").value(hasItem(DEFAULT_IMAGE_URL)))
            .andExpect(jsonPath("$.[*].mobileImageUrl").value(hasItem(DEFAULT_MOBILE_IMAGE_URL)))
            .andExpect(jsonPath("$.[*].linkUrl").value(hasItem(DEFAULT_LINK_URL)))
            .andExpect(jsonPath("$.[*].linkType").value(hasItem(DEFAULT_LINK_TYPE.toString())))
            .andExpect(jsonPath("$.[*].position").value(hasItem(DEFAULT_POSITION.toString())))
            .andExpect(jsonPath("$.[*].startDate").value(hasItem(DEFAULT_START_DATE.toString())))
            .andExpect(jsonPath("$.[*].endDate").value(hasItem(DEFAULT_END_DATE.toString())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].priority").value(hasItem(DEFAULT_PRIORITY)))
            .andExpect(jsonPath("$.[*].clickCount").value(hasItem(DEFAULT_CLICK_COUNT)))
            .andExpect(jsonPath("$.[*].impressionCount").value(hasItem(DEFAULT_IMPRESSION_COUNT)))
            .andExpect(jsonPath("$.[*].targetAudience").value(hasItem(DEFAULT_TARGET_AUDIENCE)))
            .andExpect(jsonPath("$.[*].deviceType").value(hasItem(DEFAULT_DEVICE_TYPE)));
    }

    @Test
    @Transactional
    void getBanner() throws Exception {
        // Initialize the database
        bannerRepository.saveAndFlush(banner);

        // Get the banner
        restBannerMockMvc
            .perform(get(ENTITY_API_URL_ID, banner.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(banner.getId().intValue()))
            .andExpect(jsonPath("$.title").value(DEFAULT_TITLE))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.imageUrl").value(DEFAULT_IMAGE_URL))
            .andExpect(jsonPath("$.mobileImageUrl").value(DEFAULT_MOBILE_IMAGE_URL))
            .andExpect(jsonPath("$.linkUrl").value(DEFAULT_LINK_URL))
            .andExpect(jsonPath("$.linkType").value(DEFAULT_LINK_TYPE.toString()))
            .andExpect(jsonPath("$.position").value(DEFAULT_POSITION.toString()))
            .andExpect(jsonPath("$.startDate").value(DEFAULT_START_DATE.toString()))
            .andExpect(jsonPath("$.endDate").value(DEFAULT_END_DATE.toString()))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.priority").value(DEFAULT_PRIORITY))
            .andExpect(jsonPath("$.clickCount").value(DEFAULT_CLICK_COUNT))
            .andExpect(jsonPath("$.impressionCount").value(DEFAULT_IMPRESSION_COUNT))
            .andExpect(jsonPath("$.targetAudience").value(DEFAULT_TARGET_AUDIENCE))
            .andExpect(jsonPath("$.deviceType").value(DEFAULT_DEVICE_TYPE));
    }

    @Test
    @Transactional
    void getNonExistingBanner() throws Exception {
        // Get the banner
        restBannerMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingBanner() throws Exception {
        // Initialize the database
        bannerRepository.saveAndFlush(banner);

        int databaseSizeBeforeUpdate = bannerRepository.findAll().size();
        bannerSearchRepository.save(banner);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bannerSearchRepository.findAll());

        // Update the banner
        Banner updatedBanner = bannerRepository.findById(banner.getId()).get();
        // Disconnect from session so that the updates on updatedBanner are not directly saved in db
        em.detach(updatedBanner);
        updatedBanner
            .title(UPDATED_TITLE)
            .description(UPDATED_DESCRIPTION)
            .imageUrl(UPDATED_IMAGE_URL)
            .mobileImageUrl(UPDATED_MOBILE_IMAGE_URL)
            .linkUrl(UPDATED_LINK_URL)
            .linkType(UPDATED_LINK_TYPE)
            .position(UPDATED_POSITION)
            .startDate(UPDATED_START_DATE)
            .endDate(UPDATED_END_DATE)
            .isActive(UPDATED_IS_ACTIVE)
            .priority(UPDATED_PRIORITY)
            .clickCount(UPDATED_CLICK_COUNT)
            .impressionCount(UPDATED_IMPRESSION_COUNT)
            .targetAudience(UPDATED_TARGET_AUDIENCE)
            .deviceType(UPDATED_DEVICE_TYPE);
        BannerDTO bannerDTO = bannerMapper.toDto(updatedBanner);

        restBannerMockMvc
            .perform(
                put(ENTITY_API_URL_ID, bannerDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(bannerDTO))
            )
            .andExpect(status().isOk());

        // Validate the Banner in the database
        List<Banner> bannerList = bannerRepository.findAll();
        assertThat(bannerList).hasSize(databaseSizeBeforeUpdate);
        Banner testBanner = bannerList.get(bannerList.size() - 1);
        assertThat(testBanner.getTitle()).isEqualTo(UPDATED_TITLE);
        assertThat(testBanner.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testBanner.getImageUrl()).isEqualTo(UPDATED_IMAGE_URL);
        assertThat(testBanner.getMobileImageUrl()).isEqualTo(UPDATED_MOBILE_IMAGE_URL);
        assertThat(testBanner.getLinkUrl()).isEqualTo(UPDATED_LINK_URL);
        assertThat(testBanner.getLinkType()).isEqualTo(UPDATED_LINK_TYPE);
        assertThat(testBanner.getPosition()).isEqualTo(UPDATED_POSITION);
        assertThat(testBanner.getStartDate()).isEqualTo(UPDATED_START_DATE);
        assertThat(testBanner.getEndDate()).isEqualTo(UPDATED_END_DATE);
        assertThat(testBanner.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testBanner.getPriority()).isEqualTo(UPDATED_PRIORITY);
        assertThat(testBanner.getClickCount()).isEqualTo(UPDATED_CLICK_COUNT);
        assertThat(testBanner.getImpressionCount()).isEqualTo(UPDATED_IMPRESSION_COUNT);
        assertThat(testBanner.getTargetAudience()).isEqualTo(UPDATED_TARGET_AUDIENCE);
        assertThat(testBanner.getDeviceType()).isEqualTo(UPDATED_DEVICE_TYPE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(bannerSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<Banner> bannerSearchList = IterableUtils.toList(bannerSearchRepository.findAll());
                Banner testBannerSearch = bannerSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testBannerSearch.getTitle()).isEqualTo(UPDATED_TITLE);
                assertThat(testBannerSearch.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
                assertThat(testBannerSearch.getImageUrl()).isEqualTo(UPDATED_IMAGE_URL);
                assertThat(testBannerSearch.getMobileImageUrl()).isEqualTo(UPDATED_MOBILE_IMAGE_URL);
                assertThat(testBannerSearch.getLinkUrl()).isEqualTo(UPDATED_LINK_URL);
                assertThat(testBannerSearch.getLinkType()).isEqualTo(UPDATED_LINK_TYPE);
                assertThat(testBannerSearch.getPosition()).isEqualTo(UPDATED_POSITION);
                assertThat(testBannerSearch.getStartDate()).isEqualTo(UPDATED_START_DATE);
                assertThat(testBannerSearch.getEndDate()).isEqualTo(UPDATED_END_DATE);
                assertThat(testBannerSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testBannerSearch.getPriority()).isEqualTo(UPDATED_PRIORITY);
                assertThat(testBannerSearch.getClickCount()).isEqualTo(UPDATED_CLICK_COUNT);
                assertThat(testBannerSearch.getImpressionCount()).isEqualTo(UPDATED_IMPRESSION_COUNT);
                assertThat(testBannerSearch.getTargetAudience()).isEqualTo(UPDATED_TARGET_AUDIENCE);
                assertThat(testBannerSearch.getDeviceType()).isEqualTo(UPDATED_DEVICE_TYPE);
            });
    }

    @Test
    @Transactional
    void putNonExistingBanner() throws Exception {
        int databaseSizeBeforeUpdate = bannerRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bannerSearchRepository.findAll());
        banner.setId(count.incrementAndGet());

        // Create the Banner
        BannerDTO bannerDTO = bannerMapper.toDto(banner);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restBannerMockMvc
            .perform(
                put(ENTITY_API_URL_ID, bannerDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(bannerDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Banner in the database
        List<Banner> bannerList = bannerRepository.findAll();
        assertThat(bannerList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bannerSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchBanner() throws Exception {
        int databaseSizeBeforeUpdate = bannerRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bannerSearchRepository.findAll());
        banner.setId(count.incrementAndGet());

        // Create the Banner
        BannerDTO bannerDTO = bannerMapper.toDto(banner);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBannerMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(bannerDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Banner in the database
        List<Banner> bannerList = bannerRepository.findAll();
        assertThat(bannerList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bannerSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamBanner() throws Exception {
        int databaseSizeBeforeUpdate = bannerRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bannerSearchRepository.findAll());
        banner.setId(count.incrementAndGet());

        // Create the Banner
        BannerDTO bannerDTO = bannerMapper.toDto(banner);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBannerMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(bannerDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Banner in the database
        List<Banner> bannerList = bannerRepository.findAll();
        assertThat(bannerList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bannerSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateBannerWithPatch() throws Exception {
        // Initialize the database
        bannerRepository.saveAndFlush(banner);

        int databaseSizeBeforeUpdate = bannerRepository.findAll().size();

        // Update the banner using partial update
        Banner partialUpdatedBanner = new Banner();
        partialUpdatedBanner.setId(banner.getId());

        partialUpdatedBanner
            .title(UPDATED_TITLE)
            .description(UPDATED_DESCRIPTION)
            .imageUrl(UPDATED_IMAGE_URL)
            .mobileImageUrl(UPDATED_MOBILE_IMAGE_URL)
            .position(UPDATED_POSITION)
            .isActive(UPDATED_IS_ACTIVE)
            .targetAudience(UPDATED_TARGET_AUDIENCE)
            .deviceType(UPDATED_DEVICE_TYPE);

        restBannerMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedBanner.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedBanner))
            )
            .andExpect(status().isOk());

        // Validate the Banner in the database
        List<Banner> bannerList = bannerRepository.findAll();
        assertThat(bannerList).hasSize(databaseSizeBeforeUpdate);
        Banner testBanner = bannerList.get(bannerList.size() - 1);
        assertThat(testBanner.getTitle()).isEqualTo(UPDATED_TITLE);
        assertThat(testBanner.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testBanner.getImageUrl()).isEqualTo(UPDATED_IMAGE_URL);
        assertThat(testBanner.getMobileImageUrl()).isEqualTo(UPDATED_MOBILE_IMAGE_URL);
        assertThat(testBanner.getLinkUrl()).isEqualTo(DEFAULT_LINK_URL);
        assertThat(testBanner.getLinkType()).isEqualTo(DEFAULT_LINK_TYPE);
        assertThat(testBanner.getPosition()).isEqualTo(UPDATED_POSITION);
        assertThat(testBanner.getStartDate()).isEqualTo(DEFAULT_START_DATE);
        assertThat(testBanner.getEndDate()).isEqualTo(DEFAULT_END_DATE);
        assertThat(testBanner.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testBanner.getPriority()).isEqualTo(DEFAULT_PRIORITY);
        assertThat(testBanner.getClickCount()).isEqualTo(DEFAULT_CLICK_COUNT);
        assertThat(testBanner.getImpressionCount()).isEqualTo(DEFAULT_IMPRESSION_COUNT);
        assertThat(testBanner.getTargetAudience()).isEqualTo(UPDATED_TARGET_AUDIENCE);
        assertThat(testBanner.getDeviceType()).isEqualTo(UPDATED_DEVICE_TYPE);
    }

    @Test
    @Transactional
    void fullUpdateBannerWithPatch() throws Exception {
        // Initialize the database
        bannerRepository.saveAndFlush(banner);

        int databaseSizeBeforeUpdate = bannerRepository.findAll().size();

        // Update the banner using partial update
        Banner partialUpdatedBanner = new Banner();
        partialUpdatedBanner.setId(banner.getId());

        partialUpdatedBanner
            .title(UPDATED_TITLE)
            .description(UPDATED_DESCRIPTION)
            .imageUrl(UPDATED_IMAGE_URL)
            .mobileImageUrl(UPDATED_MOBILE_IMAGE_URL)
            .linkUrl(UPDATED_LINK_URL)
            .linkType(UPDATED_LINK_TYPE)
            .position(UPDATED_POSITION)
            .startDate(UPDATED_START_DATE)
            .endDate(UPDATED_END_DATE)
            .isActive(UPDATED_IS_ACTIVE)
            .priority(UPDATED_PRIORITY)
            .clickCount(UPDATED_CLICK_COUNT)
            .impressionCount(UPDATED_IMPRESSION_COUNT)
            .targetAudience(UPDATED_TARGET_AUDIENCE)
            .deviceType(UPDATED_DEVICE_TYPE);

        restBannerMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedBanner.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedBanner))
            )
            .andExpect(status().isOk());

        // Validate the Banner in the database
        List<Banner> bannerList = bannerRepository.findAll();
        assertThat(bannerList).hasSize(databaseSizeBeforeUpdate);
        Banner testBanner = bannerList.get(bannerList.size() - 1);
        assertThat(testBanner.getTitle()).isEqualTo(UPDATED_TITLE);
        assertThat(testBanner.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testBanner.getImageUrl()).isEqualTo(UPDATED_IMAGE_URL);
        assertThat(testBanner.getMobileImageUrl()).isEqualTo(UPDATED_MOBILE_IMAGE_URL);
        assertThat(testBanner.getLinkUrl()).isEqualTo(UPDATED_LINK_URL);
        assertThat(testBanner.getLinkType()).isEqualTo(UPDATED_LINK_TYPE);
        assertThat(testBanner.getPosition()).isEqualTo(UPDATED_POSITION);
        assertThat(testBanner.getStartDate()).isEqualTo(UPDATED_START_DATE);
        assertThat(testBanner.getEndDate()).isEqualTo(UPDATED_END_DATE);
        assertThat(testBanner.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testBanner.getPriority()).isEqualTo(UPDATED_PRIORITY);
        assertThat(testBanner.getClickCount()).isEqualTo(UPDATED_CLICK_COUNT);
        assertThat(testBanner.getImpressionCount()).isEqualTo(UPDATED_IMPRESSION_COUNT);
        assertThat(testBanner.getTargetAudience()).isEqualTo(UPDATED_TARGET_AUDIENCE);
        assertThat(testBanner.getDeviceType()).isEqualTo(UPDATED_DEVICE_TYPE);
    }

    @Test
    @Transactional
    void patchNonExistingBanner() throws Exception {
        int databaseSizeBeforeUpdate = bannerRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bannerSearchRepository.findAll());
        banner.setId(count.incrementAndGet());

        // Create the Banner
        BannerDTO bannerDTO = bannerMapper.toDto(banner);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restBannerMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, bannerDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(bannerDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Banner in the database
        List<Banner> bannerList = bannerRepository.findAll();
        assertThat(bannerList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bannerSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchBanner() throws Exception {
        int databaseSizeBeforeUpdate = bannerRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bannerSearchRepository.findAll());
        banner.setId(count.incrementAndGet());

        // Create the Banner
        BannerDTO bannerDTO = bannerMapper.toDto(banner);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBannerMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(bannerDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Banner in the database
        List<Banner> bannerList = bannerRepository.findAll();
        assertThat(bannerList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bannerSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamBanner() throws Exception {
        int databaseSizeBeforeUpdate = bannerRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bannerSearchRepository.findAll());
        banner.setId(count.incrementAndGet());

        // Create the Banner
        BannerDTO bannerDTO = bannerMapper.toDto(banner);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBannerMockMvc
            .perform(
                patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(TestUtil.convertObjectToJsonBytes(bannerDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the Banner in the database
        List<Banner> bannerList = bannerRepository.findAll();
        assertThat(bannerList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bannerSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteBanner() throws Exception {
        // Initialize the database
        bannerRepository.saveAndFlush(banner);
        bannerRepository.save(banner);
        bannerSearchRepository.save(banner);

        int databaseSizeBeforeDelete = bannerRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bannerSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the banner
        restBannerMockMvc
            .perform(delete(ENTITY_API_URL_ID, banner.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<Banner> bannerList = bannerRepository.findAll();
        assertThat(bannerList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bannerSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchBanner() throws Exception {
        // Initialize the database
        banner = bannerRepository.saveAndFlush(banner);
        bannerSearchRepository.save(banner);

        // Search the banner
        restBannerMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + banner.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(banner.getId().intValue())))
            .andExpect(jsonPath("$.[*].title").value(hasItem(DEFAULT_TITLE)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].imageUrl").value(hasItem(DEFAULT_IMAGE_URL)))
            .andExpect(jsonPath("$.[*].mobileImageUrl").value(hasItem(DEFAULT_MOBILE_IMAGE_URL)))
            .andExpect(jsonPath("$.[*].linkUrl").value(hasItem(DEFAULT_LINK_URL)))
            .andExpect(jsonPath("$.[*].linkType").value(hasItem(DEFAULT_LINK_TYPE.toString())))
            .andExpect(jsonPath("$.[*].position").value(hasItem(DEFAULT_POSITION.toString())))
            .andExpect(jsonPath("$.[*].startDate").value(hasItem(DEFAULT_START_DATE.toString())))
            .andExpect(jsonPath("$.[*].endDate").value(hasItem(DEFAULT_END_DATE.toString())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].priority").value(hasItem(DEFAULT_PRIORITY)))
            .andExpect(jsonPath("$.[*].clickCount").value(hasItem(DEFAULT_CLICK_COUNT)))
            .andExpect(jsonPath("$.[*].impressionCount").value(hasItem(DEFAULT_IMPRESSION_COUNT)))
            .andExpect(jsonPath("$.[*].targetAudience").value(hasItem(DEFAULT_TARGET_AUDIENCE)))
            .andExpect(jsonPath("$.[*].deviceType").value(hasItem(DEFAULT_DEVICE_TYPE)));
    }
}
