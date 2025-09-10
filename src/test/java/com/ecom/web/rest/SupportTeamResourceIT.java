package com.ecom.web.rest;

import static com.ecom.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.SupportTeam;
import com.ecom.domain.User;
import com.ecom.domain.enumeration.TeamType;
import com.ecom.repository.SupportTeamRepository;
import com.ecom.repository.search.SupportTeamSearchRepository;
import com.ecom.service.dto.SupportTeamDTO;
import com.ecom.service.mapper.SupportTeamMapper;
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
 * Integration tests for the {@link SupportTeamResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class SupportTeamResourceIT {

    private static final String DEFAULT_TEAM_NAME = "AAAAAAAAAA";
    private static final String UPDATED_TEAM_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final TeamType DEFAULT_TEAM_TYPE = TeamType.GENERAL_SUPPORT;
    private static final TeamType UPDATED_TEAM_TYPE = TeamType.TECHNICAL_SUPPORT;

    private static final Integer DEFAULT_MAX_MEMBERS = 1;
    private static final Integer UPDATED_MAX_MEMBERS = 2;

    private static final Integer DEFAULT_CURRENT_MEMBER_COUNT = 0;
    private static final Integer UPDATED_CURRENT_MEMBER_COUNT = 1;

    private static final String DEFAULT_MANAGER_IDS = "AAAAAAAAAA";
    private static final String UPDATED_MANAGER_IDS = "BBBBBBBBBB";

    private static final String DEFAULT_SKILLS = "AAAAAAAAAA";
    private static final String UPDATED_SKILLS = "BBBBBBBBBB";

    private static final String DEFAULT_CATEGORIES = "AAAAAAAAAA";
    private static final String UPDATED_CATEGORIES = "BBBBBBBBBB";

    private static final String DEFAULT_OPERATING_HOURS = "AAAAAAAAAA";
    private static final String UPDATED_OPERATING_HOURS = "BBBBBBBBBB";

    private static final BigDecimal DEFAULT_AVERAGE_RESOLUTION_TIME = new BigDecimal(1);
    private static final BigDecimal UPDATED_AVERAGE_RESOLUTION_TIME = new BigDecimal(2);

    private static final BigDecimal DEFAULT_CUSTOMER_SATISFACTION_RATING = new BigDecimal(0);
    private static final BigDecimal UPDATED_CUSTOMER_SATISFACTION_RATING = new BigDecimal(1);

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_UPDATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_UPDATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_GEO_LOCATION_IDS = "AAAAAAAAAA";
    private static final String UPDATED_GEO_LOCATION_IDS = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/support-teams";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/support-teams";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private SupportTeamRepository supportTeamRepository;

    @Autowired
    private SupportTeamMapper supportTeamMapper;

    @Autowired
    private SupportTeamSearchRepository supportTeamSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restSupportTeamMockMvc;

    private SupportTeam supportTeam;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SupportTeam createEntity(EntityManager em) {
        SupportTeam supportTeam = new SupportTeam()
            .teamName(DEFAULT_TEAM_NAME)
            .description(DEFAULT_DESCRIPTION)
            .teamType(DEFAULT_TEAM_TYPE)
            .maxMembers(DEFAULT_MAX_MEMBERS)
            .currentMemberCount(DEFAULT_CURRENT_MEMBER_COUNT)
            .managerIds(DEFAULT_MANAGER_IDS)
            .skills(DEFAULT_SKILLS)
            .categories(DEFAULT_CATEGORIES)
            .operatingHours(DEFAULT_OPERATING_HOURS)
            .averageResolutionTime(DEFAULT_AVERAGE_RESOLUTION_TIME)
            .customerSatisfactionRating(DEFAULT_CUSTOMER_SATISFACTION_RATING)
            .isActive(DEFAULT_IS_ACTIVE)
            .createdDate(DEFAULT_CREATED_DATE)
            .updatedDate(DEFAULT_UPDATED_DATE)
            .geoLocationIds(DEFAULT_GEO_LOCATION_IDS);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        supportTeam.setCreatedBy(user);
        return supportTeam;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SupportTeam createUpdatedEntity(EntityManager em) {
        SupportTeam supportTeam = new SupportTeam()
            .teamName(UPDATED_TEAM_NAME)
            .description(UPDATED_DESCRIPTION)
            .teamType(UPDATED_TEAM_TYPE)
            .maxMembers(UPDATED_MAX_MEMBERS)
            .currentMemberCount(UPDATED_CURRENT_MEMBER_COUNT)
            .managerIds(UPDATED_MANAGER_IDS)
            .skills(UPDATED_SKILLS)
            .categories(UPDATED_CATEGORIES)
            .operatingHours(UPDATED_OPERATING_HOURS)
            .averageResolutionTime(UPDATED_AVERAGE_RESOLUTION_TIME)
            .customerSatisfactionRating(UPDATED_CUSTOMER_SATISFACTION_RATING)
            .isActive(UPDATED_IS_ACTIVE)
            .createdDate(UPDATED_CREATED_DATE)
            .updatedDate(UPDATED_UPDATED_DATE)
            .geoLocationIds(UPDATED_GEO_LOCATION_IDS);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        supportTeam.setCreatedBy(user);
        return supportTeam;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        supportTeamSearchRepository.deleteAll();
        assertThat(supportTeamSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        supportTeam = createEntity(em);
    }

    @Test
    @Transactional
    void createSupportTeam() throws Exception {
        int databaseSizeBeforeCreate = supportTeamRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTeamSearchRepository.findAll());
        // Create the SupportTeam
        SupportTeamDTO supportTeamDTO = supportTeamMapper.toDto(supportTeam);
        restSupportTeamMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportTeamDTO))
            )
            .andExpect(status().isCreated());

        // Validate the SupportTeam in the database
        List<SupportTeam> supportTeamList = supportTeamRepository.findAll();
        assertThat(supportTeamList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTeamSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        SupportTeam testSupportTeam = supportTeamList.get(supportTeamList.size() - 1);
        assertThat(testSupportTeam.getTeamName()).isEqualTo(DEFAULT_TEAM_NAME);
        assertThat(testSupportTeam.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testSupportTeam.getTeamType()).isEqualTo(DEFAULT_TEAM_TYPE);
        assertThat(testSupportTeam.getMaxMembers()).isEqualTo(DEFAULT_MAX_MEMBERS);
        assertThat(testSupportTeam.getCurrentMemberCount()).isEqualTo(DEFAULT_CURRENT_MEMBER_COUNT);
        assertThat(testSupportTeam.getManagerIds()).isEqualTo(DEFAULT_MANAGER_IDS);
        assertThat(testSupportTeam.getSkills()).isEqualTo(DEFAULT_SKILLS);
        assertThat(testSupportTeam.getCategories()).isEqualTo(DEFAULT_CATEGORIES);
        assertThat(testSupportTeam.getOperatingHours()).isEqualTo(DEFAULT_OPERATING_HOURS);
        assertThat(testSupportTeam.getAverageResolutionTime()).isEqualByComparingTo(DEFAULT_AVERAGE_RESOLUTION_TIME);
        assertThat(testSupportTeam.getCustomerSatisfactionRating()).isEqualByComparingTo(DEFAULT_CUSTOMER_SATISFACTION_RATING);
        assertThat(testSupportTeam.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testSupportTeam.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testSupportTeam.getUpdatedDate()).isEqualTo(DEFAULT_UPDATED_DATE);
        assertThat(testSupportTeam.getGeoLocationIds()).isEqualTo(DEFAULT_GEO_LOCATION_IDS);
    }

    @Test
    @Transactional
    void createSupportTeamWithExistingId() throws Exception {
        // Create the SupportTeam with an existing ID
        supportTeam.setId(1L);
        SupportTeamDTO supportTeamDTO = supportTeamMapper.toDto(supportTeam);

        int databaseSizeBeforeCreate = supportTeamRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTeamSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restSupportTeamMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportTeamDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SupportTeam in the database
        List<SupportTeam> supportTeamList = supportTeamRepository.findAll();
        assertThat(supportTeamList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTeamSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkTeamNameIsRequired() throws Exception {
        int databaseSizeBeforeTest = supportTeamRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTeamSearchRepository.findAll());
        // set the field null
        supportTeam.setTeamName(null);

        // Create the SupportTeam, which fails.
        SupportTeamDTO supportTeamDTO = supportTeamMapper.toDto(supportTeam);

        restSupportTeamMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportTeamDTO))
            )
            .andExpect(status().isBadRequest());

        List<SupportTeam> supportTeamList = supportTeamRepository.findAll();
        assertThat(supportTeamList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTeamSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkTeamTypeIsRequired() throws Exception {
        int databaseSizeBeforeTest = supportTeamRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTeamSearchRepository.findAll());
        // set the field null
        supportTeam.setTeamType(null);

        // Create the SupportTeam, which fails.
        SupportTeamDTO supportTeamDTO = supportTeamMapper.toDto(supportTeam);

        restSupportTeamMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportTeamDTO))
            )
            .andExpect(status().isBadRequest());

        List<SupportTeam> supportTeamList = supportTeamRepository.findAll();
        assertThat(supportTeamList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTeamSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = supportTeamRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTeamSearchRepository.findAll());
        // set the field null
        supportTeam.setIsActive(null);

        // Create the SupportTeam, which fails.
        SupportTeamDTO supportTeamDTO = supportTeamMapper.toDto(supportTeam);

        restSupportTeamMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportTeamDTO))
            )
            .andExpect(status().isBadRequest());

        List<SupportTeam> supportTeamList = supportTeamRepository.findAll();
        assertThat(supportTeamList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTeamSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = supportTeamRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTeamSearchRepository.findAll());
        // set the field null
        supportTeam.setCreatedDate(null);

        // Create the SupportTeam, which fails.
        SupportTeamDTO supportTeamDTO = supportTeamMapper.toDto(supportTeam);

        restSupportTeamMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportTeamDTO))
            )
            .andExpect(status().isBadRequest());

        List<SupportTeam> supportTeamList = supportTeamRepository.findAll();
        assertThat(supportTeamList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTeamSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllSupportTeams() throws Exception {
        // Initialize the database
        supportTeamRepository.saveAndFlush(supportTeam);

        // Get all the supportTeamList
        restSupportTeamMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(supportTeam.getId().intValue())))
            .andExpect(jsonPath("$.[*].teamName").value(hasItem(DEFAULT_TEAM_NAME)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].teamType").value(hasItem(DEFAULT_TEAM_TYPE.toString())))
            .andExpect(jsonPath("$.[*].maxMembers").value(hasItem(DEFAULT_MAX_MEMBERS)))
            .andExpect(jsonPath("$.[*].currentMemberCount").value(hasItem(DEFAULT_CURRENT_MEMBER_COUNT)))
            .andExpect(jsonPath("$.[*].managerIds").value(hasItem(DEFAULT_MANAGER_IDS)))
            .andExpect(jsonPath("$.[*].skills").value(hasItem(DEFAULT_SKILLS)))
            .andExpect(jsonPath("$.[*].categories").value(hasItem(DEFAULT_CATEGORIES)))
            .andExpect(jsonPath("$.[*].operatingHours").value(hasItem(DEFAULT_OPERATING_HOURS)))
            .andExpect(jsonPath("$.[*].averageResolutionTime").value(hasItem(sameNumber(DEFAULT_AVERAGE_RESOLUTION_TIME))))
            .andExpect(jsonPath("$.[*].customerSatisfactionRating").value(hasItem(sameNumber(DEFAULT_CUSTOMER_SATISFACTION_RATING))))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].updatedDate").value(hasItem(DEFAULT_UPDATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].geoLocationIds").value(hasItem(DEFAULT_GEO_LOCATION_IDS)));
    }

    @Test
    @Transactional
    void getSupportTeam() throws Exception {
        // Initialize the database
        supportTeamRepository.saveAndFlush(supportTeam);

        // Get the supportTeam
        restSupportTeamMockMvc
            .perform(get(ENTITY_API_URL_ID, supportTeam.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(supportTeam.getId().intValue()))
            .andExpect(jsonPath("$.teamName").value(DEFAULT_TEAM_NAME))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.teamType").value(DEFAULT_TEAM_TYPE.toString()))
            .andExpect(jsonPath("$.maxMembers").value(DEFAULT_MAX_MEMBERS))
            .andExpect(jsonPath("$.currentMemberCount").value(DEFAULT_CURRENT_MEMBER_COUNT))
            .andExpect(jsonPath("$.managerIds").value(DEFAULT_MANAGER_IDS))
            .andExpect(jsonPath("$.skills").value(DEFAULT_SKILLS))
            .andExpect(jsonPath("$.categories").value(DEFAULT_CATEGORIES))
            .andExpect(jsonPath("$.operatingHours").value(DEFAULT_OPERATING_HOURS))
            .andExpect(jsonPath("$.averageResolutionTime").value(sameNumber(DEFAULT_AVERAGE_RESOLUTION_TIME)))
            .andExpect(jsonPath("$.customerSatisfactionRating").value(sameNumber(DEFAULT_CUSTOMER_SATISFACTION_RATING)))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.updatedDate").value(DEFAULT_UPDATED_DATE.toString()))
            .andExpect(jsonPath("$.geoLocationIds").value(DEFAULT_GEO_LOCATION_IDS));
    }

    @Test
    @Transactional
    void getNonExistingSupportTeam() throws Exception {
        // Get the supportTeam
        restSupportTeamMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingSupportTeam() throws Exception {
        // Initialize the database
        supportTeamRepository.saveAndFlush(supportTeam);

        int databaseSizeBeforeUpdate = supportTeamRepository.findAll().size();
        supportTeamSearchRepository.save(supportTeam);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTeamSearchRepository.findAll());

        // Update the supportTeam
        SupportTeam updatedSupportTeam = supportTeamRepository.findById(supportTeam.getId()).get();
        // Disconnect from session so that the updates on updatedSupportTeam are not directly saved in db
        em.detach(updatedSupportTeam);
        updatedSupportTeam
            .teamName(UPDATED_TEAM_NAME)
            .description(UPDATED_DESCRIPTION)
            .teamType(UPDATED_TEAM_TYPE)
            .maxMembers(UPDATED_MAX_MEMBERS)
            .currentMemberCount(UPDATED_CURRENT_MEMBER_COUNT)
            .managerIds(UPDATED_MANAGER_IDS)
            .skills(UPDATED_SKILLS)
            .categories(UPDATED_CATEGORIES)
            .operatingHours(UPDATED_OPERATING_HOURS)
            .averageResolutionTime(UPDATED_AVERAGE_RESOLUTION_TIME)
            .customerSatisfactionRating(UPDATED_CUSTOMER_SATISFACTION_RATING)
            .isActive(UPDATED_IS_ACTIVE)
            .createdDate(UPDATED_CREATED_DATE)
            .updatedDate(UPDATED_UPDATED_DATE)
            .geoLocationIds(UPDATED_GEO_LOCATION_IDS);
        SupportTeamDTO supportTeamDTO = supportTeamMapper.toDto(updatedSupportTeam);

        restSupportTeamMockMvc
            .perform(
                put(ENTITY_API_URL_ID, supportTeamDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(supportTeamDTO))
            )
            .andExpect(status().isOk());

        // Validate the SupportTeam in the database
        List<SupportTeam> supportTeamList = supportTeamRepository.findAll();
        assertThat(supportTeamList).hasSize(databaseSizeBeforeUpdate);
        SupportTeam testSupportTeam = supportTeamList.get(supportTeamList.size() - 1);
        assertThat(testSupportTeam.getTeamName()).isEqualTo(UPDATED_TEAM_NAME);
        assertThat(testSupportTeam.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testSupportTeam.getTeamType()).isEqualTo(UPDATED_TEAM_TYPE);
        assertThat(testSupportTeam.getMaxMembers()).isEqualTo(UPDATED_MAX_MEMBERS);
        assertThat(testSupportTeam.getCurrentMemberCount()).isEqualTo(UPDATED_CURRENT_MEMBER_COUNT);
        assertThat(testSupportTeam.getManagerIds()).isEqualTo(UPDATED_MANAGER_IDS);
        assertThat(testSupportTeam.getSkills()).isEqualTo(UPDATED_SKILLS);
        assertThat(testSupportTeam.getCategories()).isEqualTo(UPDATED_CATEGORIES);
        assertThat(testSupportTeam.getOperatingHours()).isEqualTo(UPDATED_OPERATING_HOURS);
        assertThat(testSupportTeam.getAverageResolutionTime()).isEqualByComparingTo(UPDATED_AVERAGE_RESOLUTION_TIME);
        assertThat(testSupportTeam.getCustomerSatisfactionRating()).isEqualByComparingTo(UPDATED_CUSTOMER_SATISFACTION_RATING);
        assertThat(testSupportTeam.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testSupportTeam.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testSupportTeam.getUpdatedDate()).isEqualTo(UPDATED_UPDATED_DATE);
        assertThat(testSupportTeam.getGeoLocationIds()).isEqualTo(UPDATED_GEO_LOCATION_IDS);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTeamSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<SupportTeam> supportTeamSearchList = IterableUtils.toList(supportTeamSearchRepository.findAll());
                SupportTeam testSupportTeamSearch = supportTeamSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testSupportTeamSearch.getTeamName()).isEqualTo(UPDATED_TEAM_NAME);
                assertThat(testSupportTeamSearch.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
                assertThat(testSupportTeamSearch.getTeamType()).isEqualTo(UPDATED_TEAM_TYPE);
                assertThat(testSupportTeamSearch.getMaxMembers()).isEqualTo(UPDATED_MAX_MEMBERS);
                assertThat(testSupportTeamSearch.getCurrentMemberCount()).isEqualTo(UPDATED_CURRENT_MEMBER_COUNT);
                assertThat(testSupportTeamSearch.getManagerIds()).isEqualTo(UPDATED_MANAGER_IDS);
                assertThat(testSupportTeamSearch.getSkills()).isEqualTo(UPDATED_SKILLS);
                assertThat(testSupportTeamSearch.getCategories()).isEqualTo(UPDATED_CATEGORIES);
                assertThat(testSupportTeamSearch.getOperatingHours()).isEqualTo(UPDATED_OPERATING_HOURS);
                assertThat(testSupportTeamSearch.getAverageResolutionTime()).isEqualByComparingTo(UPDATED_AVERAGE_RESOLUTION_TIME);
                assertThat(testSupportTeamSearch.getCustomerSatisfactionRating())
                    .isEqualByComparingTo(UPDATED_CUSTOMER_SATISFACTION_RATING);
                assertThat(testSupportTeamSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testSupportTeamSearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testSupportTeamSearch.getUpdatedDate()).isEqualTo(UPDATED_UPDATED_DATE);
                assertThat(testSupportTeamSearch.getGeoLocationIds()).isEqualTo(UPDATED_GEO_LOCATION_IDS);
            });
    }

    @Test
    @Transactional
    void putNonExistingSupportTeam() throws Exception {
        int databaseSizeBeforeUpdate = supportTeamRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTeamSearchRepository.findAll());
        supportTeam.setId(count.incrementAndGet());

        // Create the SupportTeam
        SupportTeamDTO supportTeamDTO = supportTeamMapper.toDto(supportTeam);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSupportTeamMockMvc
            .perform(
                put(ENTITY_API_URL_ID, supportTeamDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(supportTeamDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SupportTeam in the database
        List<SupportTeam> supportTeamList = supportTeamRepository.findAll();
        assertThat(supportTeamList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTeamSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchSupportTeam() throws Exception {
        int databaseSizeBeforeUpdate = supportTeamRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTeamSearchRepository.findAll());
        supportTeam.setId(count.incrementAndGet());

        // Create the SupportTeam
        SupportTeamDTO supportTeamDTO = supportTeamMapper.toDto(supportTeam);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSupportTeamMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(supportTeamDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SupportTeam in the database
        List<SupportTeam> supportTeamList = supportTeamRepository.findAll();
        assertThat(supportTeamList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTeamSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamSupportTeam() throws Exception {
        int databaseSizeBeforeUpdate = supportTeamRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTeamSearchRepository.findAll());
        supportTeam.setId(count.incrementAndGet());

        // Create the SupportTeam
        SupportTeamDTO supportTeamDTO = supportTeamMapper.toDto(supportTeam);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSupportTeamMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportTeamDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the SupportTeam in the database
        List<SupportTeam> supportTeamList = supportTeamRepository.findAll();
        assertThat(supportTeamList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTeamSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateSupportTeamWithPatch() throws Exception {
        // Initialize the database
        supportTeamRepository.saveAndFlush(supportTeam);

        int databaseSizeBeforeUpdate = supportTeamRepository.findAll().size();

        // Update the supportTeam using partial update
        SupportTeam partialUpdatedSupportTeam = new SupportTeam();
        partialUpdatedSupportTeam.setId(supportTeam.getId());

        partialUpdatedSupportTeam
            .description(UPDATED_DESCRIPTION)
            .teamType(UPDATED_TEAM_TYPE)
            .maxMembers(UPDATED_MAX_MEMBERS)
            .currentMemberCount(UPDATED_CURRENT_MEMBER_COUNT)
            .averageResolutionTime(UPDATED_AVERAGE_RESOLUTION_TIME)
            .customerSatisfactionRating(UPDATED_CUSTOMER_SATISFACTION_RATING)
            .isActive(UPDATED_IS_ACTIVE)
            .createdDate(UPDATED_CREATED_DATE)
            .updatedDate(UPDATED_UPDATED_DATE)
            .geoLocationIds(UPDATED_GEO_LOCATION_IDS);

        restSupportTeamMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSupportTeam.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedSupportTeam))
            )
            .andExpect(status().isOk());

        // Validate the SupportTeam in the database
        List<SupportTeam> supportTeamList = supportTeamRepository.findAll();
        assertThat(supportTeamList).hasSize(databaseSizeBeforeUpdate);
        SupportTeam testSupportTeam = supportTeamList.get(supportTeamList.size() - 1);
        assertThat(testSupportTeam.getTeamName()).isEqualTo(DEFAULT_TEAM_NAME);
        assertThat(testSupportTeam.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testSupportTeam.getTeamType()).isEqualTo(UPDATED_TEAM_TYPE);
        assertThat(testSupportTeam.getMaxMembers()).isEqualTo(UPDATED_MAX_MEMBERS);
        assertThat(testSupportTeam.getCurrentMemberCount()).isEqualTo(UPDATED_CURRENT_MEMBER_COUNT);
        assertThat(testSupportTeam.getManagerIds()).isEqualTo(DEFAULT_MANAGER_IDS);
        assertThat(testSupportTeam.getSkills()).isEqualTo(DEFAULT_SKILLS);
        assertThat(testSupportTeam.getCategories()).isEqualTo(DEFAULT_CATEGORIES);
        assertThat(testSupportTeam.getOperatingHours()).isEqualTo(DEFAULT_OPERATING_HOURS);
        assertThat(testSupportTeam.getAverageResolutionTime()).isEqualByComparingTo(UPDATED_AVERAGE_RESOLUTION_TIME);
        assertThat(testSupportTeam.getCustomerSatisfactionRating()).isEqualByComparingTo(UPDATED_CUSTOMER_SATISFACTION_RATING);
        assertThat(testSupportTeam.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testSupportTeam.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testSupportTeam.getUpdatedDate()).isEqualTo(UPDATED_UPDATED_DATE);
        assertThat(testSupportTeam.getGeoLocationIds()).isEqualTo(UPDATED_GEO_LOCATION_IDS);
    }

    @Test
    @Transactional
    void fullUpdateSupportTeamWithPatch() throws Exception {
        // Initialize the database
        supportTeamRepository.saveAndFlush(supportTeam);

        int databaseSizeBeforeUpdate = supportTeamRepository.findAll().size();

        // Update the supportTeam using partial update
        SupportTeam partialUpdatedSupportTeam = new SupportTeam();
        partialUpdatedSupportTeam.setId(supportTeam.getId());

        partialUpdatedSupportTeam
            .teamName(UPDATED_TEAM_NAME)
            .description(UPDATED_DESCRIPTION)
            .teamType(UPDATED_TEAM_TYPE)
            .maxMembers(UPDATED_MAX_MEMBERS)
            .currentMemberCount(UPDATED_CURRENT_MEMBER_COUNT)
            .managerIds(UPDATED_MANAGER_IDS)
            .skills(UPDATED_SKILLS)
            .categories(UPDATED_CATEGORIES)
            .operatingHours(UPDATED_OPERATING_HOURS)
            .averageResolutionTime(UPDATED_AVERAGE_RESOLUTION_TIME)
            .customerSatisfactionRating(UPDATED_CUSTOMER_SATISFACTION_RATING)
            .isActive(UPDATED_IS_ACTIVE)
            .createdDate(UPDATED_CREATED_DATE)
            .updatedDate(UPDATED_UPDATED_DATE)
            .geoLocationIds(UPDATED_GEO_LOCATION_IDS);

        restSupportTeamMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSupportTeam.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedSupportTeam))
            )
            .andExpect(status().isOk());

        // Validate the SupportTeam in the database
        List<SupportTeam> supportTeamList = supportTeamRepository.findAll();
        assertThat(supportTeamList).hasSize(databaseSizeBeforeUpdate);
        SupportTeam testSupportTeam = supportTeamList.get(supportTeamList.size() - 1);
        assertThat(testSupportTeam.getTeamName()).isEqualTo(UPDATED_TEAM_NAME);
        assertThat(testSupportTeam.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testSupportTeam.getTeamType()).isEqualTo(UPDATED_TEAM_TYPE);
        assertThat(testSupportTeam.getMaxMembers()).isEqualTo(UPDATED_MAX_MEMBERS);
        assertThat(testSupportTeam.getCurrentMemberCount()).isEqualTo(UPDATED_CURRENT_MEMBER_COUNT);
        assertThat(testSupportTeam.getManagerIds()).isEqualTo(UPDATED_MANAGER_IDS);
        assertThat(testSupportTeam.getSkills()).isEqualTo(UPDATED_SKILLS);
        assertThat(testSupportTeam.getCategories()).isEqualTo(UPDATED_CATEGORIES);
        assertThat(testSupportTeam.getOperatingHours()).isEqualTo(UPDATED_OPERATING_HOURS);
        assertThat(testSupportTeam.getAverageResolutionTime()).isEqualByComparingTo(UPDATED_AVERAGE_RESOLUTION_TIME);
        assertThat(testSupportTeam.getCustomerSatisfactionRating()).isEqualByComparingTo(UPDATED_CUSTOMER_SATISFACTION_RATING);
        assertThat(testSupportTeam.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testSupportTeam.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testSupportTeam.getUpdatedDate()).isEqualTo(UPDATED_UPDATED_DATE);
        assertThat(testSupportTeam.getGeoLocationIds()).isEqualTo(UPDATED_GEO_LOCATION_IDS);
    }

    @Test
    @Transactional
    void patchNonExistingSupportTeam() throws Exception {
        int databaseSizeBeforeUpdate = supportTeamRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTeamSearchRepository.findAll());
        supportTeam.setId(count.incrementAndGet());

        // Create the SupportTeam
        SupportTeamDTO supportTeamDTO = supportTeamMapper.toDto(supportTeam);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSupportTeamMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, supportTeamDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(supportTeamDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SupportTeam in the database
        List<SupportTeam> supportTeamList = supportTeamRepository.findAll();
        assertThat(supportTeamList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTeamSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchSupportTeam() throws Exception {
        int databaseSizeBeforeUpdate = supportTeamRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTeamSearchRepository.findAll());
        supportTeam.setId(count.incrementAndGet());

        // Create the SupportTeam
        SupportTeamDTO supportTeamDTO = supportTeamMapper.toDto(supportTeam);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSupportTeamMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(supportTeamDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SupportTeam in the database
        List<SupportTeam> supportTeamList = supportTeamRepository.findAll();
        assertThat(supportTeamList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTeamSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamSupportTeam() throws Exception {
        int databaseSizeBeforeUpdate = supportTeamRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTeamSearchRepository.findAll());
        supportTeam.setId(count.incrementAndGet());

        // Create the SupportTeam
        SupportTeamDTO supportTeamDTO = supportTeamMapper.toDto(supportTeam);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSupportTeamMockMvc
            .perform(
                patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(TestUtil.convertObjectToJsonBytes(supportTeamDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the SupportTeam in the database
        List<SupportTeam> supportTeamList = supportTeamRepository.findAll();
        assertThat(supportTeamList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTeamSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteSupportTeam() throws Exception {
        // Initialize the database
        supportTeamRepository.saveAndFlush(supportTeam);
        supportTeamRepository.save(supportTeam);
        supportTeamSearchRepository.save(supportTeam);

        int databaseSizeBeforeDelete = supportTeamRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTeamSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the supportTeam
        restSupportTeamMockMvc
            .perform(delete(ENTITY_API_URL_ID, supportTeam.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<SupportTeam> supportTeamList = supportTeamRepository.findAll();
        assertThat(supportTeamList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTeamSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchSupportTeam() throws Exception {
        // Initialize the database
        supportTeam = supportTeamRepository.saveAndFlush(supportTeam);
        supportTeamSearchRepository.save(supportTeam);

        // Search the supportTeam
        restSupportTeamMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + supportTeam.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(supportTeam.getId().intValue())))
            .andExpect(jsonPath("$.[*].teamName").value(hasItem(DEFAULT_TEAM_NAME)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].teamType").value(hasItem(DEFAULT_TEAM_TYPE.toString())))
            .andExpect(jsonPath("$.[*].maxMembers").value(hasItem(DEFAULT_MAX_MEMBERS)))
            .andExpect(jsonPath("$.[*].currentMemberCount").value(hasItem(DEFAULT_CURRENT_MEMBER_COUNT)))
            .andExpect(jsonPath("$.[*].managerIds").value(hasItem(DEFAULT_MANAGER_IDS)))
            .andExpect(jsonPath("$.[*].skills").value(hasItem(DEFAULT_SKILLS)))
            .andExpect(jsonPath("$.[*].categories").value(hasItem(DEFAULT_CATEGORIES)))
            .andExpect(jsonPath("$.[*].operatingHours").value(hasItem(DEFAULT_OPERATING_HOURS)))
            .andExpect(jsonPath("$.[*].averageResolutionTime").value(hasItem(sameNumber(DEFAULT_AVERAGE_RESOLUTION_TIME))))
            .andExpect(jsonPath("$.[*].customerSatisfactionRating").value(hasItem(sameNumber(DEFAULT_CUSTOMER_SATISFACTION_RATING))))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].updatedDate").value(hasItem(DEFAULT_UPDATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].geoLocationIds").value(hasItem(DEFAULT_GEO_LOCATION_IDS)));
    }
}
