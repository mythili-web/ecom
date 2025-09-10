package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.SecurityLevel;
import com.ecom.repository.SecurityLevelRepository;
import com.ecom.repository.search.SecurityLevelSearchRepository;
import com.ecom.service.dto.SecurityLevelDTO;
import com.ecom.service.mapper.SecurityLevelMapper;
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
 * Integration tests for the {@link SecurityLevelResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class SecurityLevelResourceIT {

    private static final String DEFAULT_CODE = "AAAAAAAAAA";
    private static final String UPDATED_CODE = "BBBBBBBBBB";

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final String DEFAULT_REQUIREMENTS_LIST = "AAAAAAAAAA";
    private static final String UPDATED_REQUIREMENTS_LIST = "BBBBBBBBBB";

    private static final Integer DEFAULT_RISK_SCORE = 0;
    private static final Integer UPDATED_RISK_SCORE = 1;

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final Integer DEFAULT_SORT_ORDER = 1;
    private static final Integer UPDATED_SORT_ORDER = 2;

    private static final Instant DEFAULT_CREATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_UPDATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_UPDATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/security-levels";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/security-levels";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private SecurityLevelRepository securityLevelRepository;

    @Autowired
    private SecurityLevelMapper securityLevelMapper;

    @Autowired
    private SecurityLevelSearchRepository securityLevelSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restSecurityLevelMockMvc;

    private SecurityLevel securityLevel;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SecurityLevel createEntity(EntityManager em) {
        SecurityLevel securityLevel = new SecurityLevel()
            .code(DEFAULT_CODE)
            .name(DEFAULT_NAME)
            .description(DEFAULT_DESCRIPTION)
            .requirementsList(DEFAULT_REQUIREMENTS_LIST)
            .riskScore(DEFAULT_RISK_SCORE)
            .isActive(DEFAULT_IS_ACTIVE)
            .sortOrder(DEFAULT_SORT_ORDER)
            .createdAt(DEFAULT_CREATED_AT)
            .updatedAt(DEFAULT_UPDATED_AT);
        return securityLevel;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SecurityLevel createUpdatedEntity(EntityManager em) {
        SecurityLevel securityLevel = new SecurityLevel()
            .code(UPDATED_CODE)
            .name(UPDATED_NAME)
            .description(UPDATED_DESCRIPTION)
            .requirementsList(UPDATED_REQUIREMENTS_LIST)
            .riskScore(UPDATED_RISK_SCORE)
            .isActive(UPDATED_IS_ACTIVE)
            .sortOrder(UPDATED_SORT_ORDER)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT);
        return securityLevel;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        securityLevelSearchRepository.deleteAll();
        assertThat(securityLevelSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        securityLevel = createEntity(em);
    }

    @Test
    @Transactional
    void createSecurityLevel() throws Exception {
        int databaseSizeBeforeCreate = securityLevelRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(securityLevelSearchRepository.findAll());
        // Create the SecurityLevel
        SecurityLevelDTO securityLevelDTO = securityLevelMapper.toDto(securityLevel);
        restSecurityLevelMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(securityLevelDTO))
            )
            .andExpect(status().isCreated());

        // Validate the SecurityLevel in the database
        List<SecurityLevel> securityLevelList = securityLevelRepository.findAll();
        assertThat(securityLevelList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(securityLevelSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        SecurityLevel testSecurityLevel = securityLevelList.get(securityLevelList.size() - 1);
        assertThat(testSecurityLevel.getCode()).isEqualTo(DEFAULT_CODE);
        assertThat(testSecurityLevel.getName()).isEqualTo(DEFAULT_NAME);
        assertThat(testSecurityLevel.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testSecurityLevel.getRequirementsList()).isEqualTo(DEFAULT_REQUIREMENTS_LIST);
        assertThat(testSecurityLevel.getRiskScore()).isEqualTo(DEFAULT_RISK_SCORE);
        assertThat(testSecurityLevel.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testSecurityLevel.getSortOrder()).isEqualTo(DEFAULT_SORT_ORDER);
        assertThat(testSecurityLevel.getCreatedAt()).isEqualTo(DEFAULT_CREATED_AT);
        assertThat(testSecurityLevel.getUpdatedAt()).isEqualTo(DEFAULT_UPDATED_AT);
    }

    @Test
    @Transactional
    void createSecurityLevelWithExistingId() throws Exception {
        // Create the SecurityLevel with an existing ID
        securityLevel.setId(1L);
        SecurityLevelDTO securityLevelDTO = securityLevelMapper.toDto(securityLevel);

        int databaseSizeBeforeCreate = securityLevelRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(securityLevelSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restSecurityLevelMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(securityLevelDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SecurityLevel in the database
        List<SecurityLevel> securityLevelList = securityLevelRepository.findAll();
        assertThat(securityLevelList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(securityLevelSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCodeIsRequired() throws Exception {
        int databaseSizeBeforeTest = securityLevelRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(securityLevelSearchRepository.findAll());
        // set the field null
        securityLevel.setCode(null);

        // Create the SecurityLevel, which fails.
        SecurityLevelDTO securityLevelDTO = securityLevelMapper.toDto(securityLevel);

        restSecurityLevelMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(securityLevelDTO))
            )
            .andExpect(status().isBadRequest());

        List<SecurityLevel> securityLevelList = securityLevelRepository.findAll();
        assertThat(securityLevelList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(securityLevelSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        int databaseSizeBeforeTest = securityLevelRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(securityLevelSearchRepository.findAll());
        // set the field null
        securityLevel.setName(null);

        // Create the SecurityLevel, which fails.
        SecurityLevelDTO securityLevelDTO = securityLevelMapper.toDto(securityLevel);

        restSecurityLevelMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(securityLevelDTO))
            )
            .andExpect(status().isBadRequest());

        List<SecurityLevel> securityLevelList = securityLevelRepository.findAll();
        assertThat(securityLevelList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(securityLevelSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = securityLevelRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(securityLevelSearchRepository.findAll());
        // set the field null
        securityLevel.setIsActive(null);

        // Create the SecurityLevel, which fails.
        SecurityLevelDTO securityLevelDTO = securityLevelMapper.toDto(securityLevel);

        restSecurityLevelMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(securityLevelDTO))
            )
            .andExpect(status().isBadRequest());

        List<SecurityLevel> securityLevelList = securityLevelRepository.findAll();
        assertThat(securityLevelList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(securityLevelSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllSecurityLevels() throws Exception {
        // Initialize the database
        securityLevelRepository.saveAndFlush(securityLevel);

        // Get all the securityLevelList
        restSecurityLevelMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(securityLevel.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].requirementsList").value(hasItem(DEFAULT_REQUIREMENTS_LIST)))
            .andExpect(jsonPath("$.[*].riskScore").value(hasItem(DEFAULT_RISK_SCORE)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].sortOrder").value(hasItem(DEFAULT_SORT_ORDER)))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())))
            .andExpect(jsonPath("$.[*].updatedAt").value(hasItem(DEFAULT_UPDATED_AT.toString())));
    }

    @Test
    @Transactional
    void getSecurityLevel() throws Exception {
        // Initialize the database
        securityLevelRepository.saveAndFlush(securityLevel);

        // Get the securityLevel
        restSecurityLevelMockMvc
            .perform(get(ENTITY_API_URL_ID, securityLevel.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(securityLevel.getId().intValue()))
            .andExpect(jsonPath("$.code").value(DEFAULT_CODE))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.requirementsList").value(DEFAULT_REQUIREMENTS_LIST))
            .andExpect(jsonPath("$.riskScore").value(DEFAULT_RISK_SCORE))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.sortOrder").value(DEFAULT_SORT_ORDER))
            .andExpect(jsonPath("$.createdAt").value(DEFAULT_CREATED_AT.toString()))
            .andExpect(jsonPath("$.updatedAt").value(DEFAULT_UPDATED_AT.toString()));
    }

    @Test
    @Transactional
    void getNonExistingSecurityLevel() throws Exception {
        // Get the securityLevel
        restSecurityLevelMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingSecurityLevel() throws Exception {
        // Initialize the database
        securityLevelRepository.saveAndFlush(securityLevel);

        int databaseSizeBeforeUpdate = securityLevelRepository.findAll().size();
        securityLevelSearchRepository.save(securityLevel);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(securityLevelSearchRepository.findAll());

        // Update the securityLevel
        SecurityLevel updatedSecurityLevel = securityLevelRepository.findById(securityLevel.getId()).get();
        // Disconnect from session so that the updates on updatedSecurityLevel are not directly saved in db
        em.detach(updatedSecurityLevel);
        updatedSecurityLevel
            .code(UPDATED_CODE)
            .name(UPDATED_NAME)
            .description(UPDATED_DESCRIPTION)
            .requirementsList(UPDATED_REQUIREMENTS_LIST)
            .riskScore(UPDATED_RISK_SCORE)
            .isActive(UPDATED_IS_ACTIVE)
            .sortOrder(UPDATED_SORT_ORDER)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT);
        SecurityLevelDTO securityLevelDTO = securityLevelMapper.toDto(updatedSecurityLevel);

        restSecurityLevelMockMvc
            .perform(
                put(ENTITY_API_URL_ID, securityLevelDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(securityLevelDTO))
            )
            .andExpect(status().isOk());

        // Validate the SecurityLevel in the database
        List<SecurityLevel> securityLevelList = securityLevelRepository.findAll();
        assertThat(securityLevelList).hasSize(databaseSizeBeforeUpdate);
        SecurityLevel testSecurityLevel = securityLevelList.get(securityLevelList.size() - 1);
        assertThat(testSecurityLevel.getCode()).isEqualTo(UPDATED_CODE);
        assertThat(testSecurityLevel.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testSecurityLevel.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testSecurityLevel.getRequirementsList()).isEqualTo(UPDATED_REQUIREMENTS_LIST);
        assertThat(testSecurityLevel.getRiskScore()).isEqualTo(UPDATED_RISK_SCORE);
        assertThat(testSecurityLevel.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testSecurityLevel.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
        assertThat(testSecurityLevel.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
        assertThat(testSecurityLevel.getUpdatedAt()).isEqualTo(UPDATED_UPDATED_AT);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(securityLevelSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<SecurityLevel> securityLevelSearchList = IterableUtils.toList(securityLevelSearchRepository.findAll());
                SecurityLevel testSecurityLevelSearch = securityLevelSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testSecurityLevelSearch.getCode()).isEqualTo(UPDATED_CODE);
                assertThat(testSecurityLevelSearch.getName()).isEqualTo(UPDATED_NAME);
                assertThat(testSecurityLevelSearch.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
                assertThat(testSecurityLevelSearch.getRequirementsList()).isEqualTo(UPDATED_REQUIREMENTS_LIST);
                assertThat(testSecurityLevelSearch.getRiskScore()).isEqualTo(UPDATED_RISK_SCORE);
                assertThat(testSecurityLevelSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testSecurityLevelSearch.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
                assertThat(testSecurityLevelSearch.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
                assertThat(testSecurityLevelSearch.getUpdatedAt()).isEqualTo(UPDATED_UPDATED_AT);
            });
    }

    @Test
    @Transactional
    void putNonExistingSecurityLevel() throws Exception {
        int databaseSizeBeforeUpdate = securityLevelRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(securityLevelSearchRepository.findAll());
        securityLevel.setId(count.incrementAndGet());

        // Create the SecurityLevel
        SecurityLevelDTO securityLevelDTO = securityLevelMapper.toDto(securityLevel);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSecurityLevelMockMvc
            .perform(
                put(ENTITY_API_URL_ID, securityLevelDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(securityLevelDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SecurityLevel in the database
        List<SecurityLevel> securityLevelList = securityLevelRepository.findAll();
        assertThat(securityLevelList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(securityLevelSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchSecurityLevel() throws Exception {
        int databaseSizeBeforeUpdate = securityLevelRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(securityLevelSearchRepository.findAll());
        securityLevel.setId(count.incrementAndGet());

        // Create the SecurityLevel
        SecurityLevelDTO securityLevelDTO = securityLevelMapper.toDto(securityLevel);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSecurityLevelMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(securityLevelDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SecurityLevel in the database
        List<SecurityLevel> securityLevelList = securityLevelRepository.findAll();
        assertThat(securityLevelList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(securityLevelSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamSecurityLevel() throws Exception {
        int databaseSizeBeforeUpdate = securityLevelRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(securityLevelSearchRepository.findAll());
        securityLevel.setId(count.incrementAndGet());

        // Create the SecurityLevel
        SecurityLevelDTO securityLevelDTO = securityLevelMapper.toDto(securityLevel);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSecurityLevelMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(securityLevelDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the SecurityLevel in the database
        List<SecurityLevel> securityLevelList = securityLevelRepository.findAll();
        assertThat(securityLevelList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(securityLevelSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateSecurityLevelWithPatch() throws Exception {
        // Initialize the database
        securityLevelRepository.saveAndFlush(securityLevel);

        int databaseSizeBeforeUpdate = securityLevelRepository.findAll().size();

        // Update the securityLevel using partial update
        SecurityLevel partialUpdatedSecurityLevel = new SecurityLevel();
        partialUpdatedSecurityLevel.setId(securityLevel.getId());

        partialUpdatedSecurityLevel.name(UPDATED_NAME).sortOrder(UPDATED_SORT_ORDER);

        restSecurityLevelMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSecurityLevel.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedSecurityLevel))
            )
            .andExpect(status().isOk());

        // Validate the SecurityLevel in the database
        List<SecurityLevel> securityLevelList = securityLevelRepository.findAll();
        assertThat(securityLevelList).hasSize(databaseSizeBeforeUpdate);
        SecurityLevel testSecurityLevel = securityLevelList.get(securityLevelList.size() - 1);
        assertThat(testSecurityLevel.getCode()).isEqualTo(DEFAULT_CODE);
        assertThat(testSecurityLevel.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testSecurityLevel.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testSecurityLevel.getRequirementsList()).isEqualTo(DEFAULT_REQUIREMENTS_LIST);
        assertThat(testSecurityLevel.getRiskScore()).isEqualTo(DEFAULT_RISK_SCORE);
        assertThat(testSecurityLevel.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testSecurityLevel.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
        assertThat(testSecurityLevel.getCreatedAt()).isEqualTo(DEFAULT_CREATED_AT);
        assertThat(testSecurityLevel.getUpdatedAt()).isEqualTo(DEFAULT_UPDATED_AT);
    }

    @Test
    @Transactional
    void fullUpdateSecurityLevelWithPatch() throws Exception {
        // Initialize the database
        securityLevelRepository.saveAndFlush(securityLevel);

        int databaseSizeBeforeUpdate = securityLevelRepository.findAll().size();

        // Update the securityLevel using partial update
        SecurityLevel partialUpdatedSecurityLevel = new SecurityLevel();
        partialUpdatedSecurityLevel.setId(securityLevel.getId());

        partialUpdatedSecurityLevel
            .code(UPDATED_CODE)
            .name(UPDATED_NAME)
            .description(UPDATED_DESCRIPTION)
            .requirementsList(UPDATED_REQUIREMENTS_LIST)
            .riskScore(UPDATED_RISK_SCORE)
            .isActive(UPDATED_IS_ACTIVE)
            .sortOrder(UPDATED_SORT_ORDER)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT);

        restSecurityLevelMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSecurityLevel.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedSecurityLevel))
            )
            .andExpect(status().isOk());

        // Validate the SecurityLevel in the database
        List<SecurityLevel> securityLevelList = securityLevelRepository.findAll();
        assertThat(securityLevelList).hasSize(databaseSizeBeforeUpdate);
        SecurityLevel testSecurityLevel = securityLevelList.get(securityLevelList.size() - 1);
        assertThat(testSecurityLevel.getCode()).isEqualTo(UPDATED_CODE);
        assertThat(testSecurityLevel.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testSecurityLevel.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testSecurityLevel.getRequirementsList()).isEqualTo(UPDATED_REQUIREMENTS_LIST);
        assertThat(testSecurityLevel.getRiskScore()).isEqualTo(UPDATED_RISK_SCORE);
        assertThat(testSecurityLevel.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testSecurityLevel.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
        assertThat(testSecurityLevel.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
        assertThat(testSecurityLevel.getUpdatedAt()).isEqualTo(UPDATED_UPDATED_AT);
    }

    @Test
    @Transactional
    void patchNonExistingSecurityLevel() throws Exception {
        int databaseSizeBeforeUpdate = securityLevelRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(securityLevelSearchRepository.findAll());
        securityLevel.setId(count.incrementAndGet());

        // Create the SecurityLevel
        SecurityLevelDTO securityLevelDTO = securityLevelMapper.toDto(securityLevel);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSecurityLevelMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, securityLevelDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(securityLevelDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SecurityLevel in the database
        List<SecurityLevel> securityLevelList = securityLevelRepository.findAll();
        assertThat(securityLevelList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(securityLevelSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchSecurityLevel() throws Exception {
        int databaseSizeBeforeUpdate = securityLevelRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(securityLevelSearchRepository.findAll());
        securityLevel.setId(count.incrementAndGet());

        // Create the SecurityLevel
        SecurityLevelDTO securityLevelDTO = securityLevelMapper.toDto(securityLevel);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSecurityLevelMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(securityLevelDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SecurityLevel in the database
        List<SecurityLevel> securityLevelList = securityLevelRepository.findAll();
        assertThat(securityLevelList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(securityLevelSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamSecurityLevel() throws Exception {
        int databaseSizeBeforeUpdate = securityLevelRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(securityLevelSearchRepository.findAll());
        securityLevel.setId(count.incrementAndGet());

        // Create the SecurityLevel
        SecurityLevelDTO securityLevelDTO = securityLevelMapper.toDto(securityLevel);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSecurityLevelMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(securityLevelDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the SecurityLevel in the database
        List<SecurityLevel> securityLevelList = securityLevelRepository.findAll();
        assertThat(securityLevelList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(securityLevelSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteSecurityLevel() throws Exception {
        // Initialize the database
        securityLevelRepository.saveAndFlush(securityLevel);
        securityLevelRepository.save(securityLevel);
        securityLevelSearchRepository.save(securityLevel);

        int databaseSizeBeforeDelete = securityLevelRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(securityLevelSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the securityLevel
        restSecurityLevelMockMvc
            .perform(delete(ENTITY_API_URL_ID, securityLevel.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<SecurityLevel> securityLevelList = securityLevelRepository.findAll();
        assertThat(securityLevelList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(securityLevelSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchSecurityLevel() throws Exception {
        // Initialize the database
        securityLevel = securityLevelRepository.saveAndFlush(securityLevel);
        securityLevelSearchRepository.save(securityLevel);

        // Search the securityLevel
        restSecurityLevelMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + securityLevel.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(securityLevel.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].requirementsList").value(hasItem(DEFAULT_REQUIREMENTS_LIST)))
            .andExpect(jsonPath("$.[*].riskScore").value(hasItem(DEFAULT_RISK_SCORE)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].sortOrder").value(hasItem(DEFAULT_SORT_ORDER)))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())))
            .andExpect(jsonPath("$.[*].updatedAt").value(hasItem(DEFAULT_UPDATED_AT.toString())));
    }
}
