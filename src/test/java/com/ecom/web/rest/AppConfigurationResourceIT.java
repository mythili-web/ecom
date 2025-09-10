package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.AppConfiguration;
import com.ecom.domain.User;
import com.ecom.domain.enumeration.ConfigDataType;
import com.ecom.repository.AppConfigurationRepository;
import com.ecom.repository.search.AppConfigurationSearchRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import javax.persistence.EntityManager;
import org.apache.commons.collections4.IterableUtils;
import org.assertj.core.util.IterableUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Base64Utils;

/**
 * Integration tests for the {@link AppConfigurationResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class AppConfigurationResourceIT {

    private static final String DEFAULT_KEY = "AAAAAAAAAA";
    private static final String UPDATED_KEY = "BBBBBBBBBB";

    private static final String DEFAULT_VALUE = "AAAAAAAAAA";
    private static final String UPDATED_VALUE = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final String DEFAULT_CATEGORY = "AAAAAAAAAA";
    private static final String UPDATED_CATEGORY = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_PUBLIC = false;
    private static final Boolean UPDATED_IS_PUBLIC = true;

    private static final ConfigDataType DEFAULT_DATA_TYPE = ConfigDataType.STRING;
    private static final ConfigDataType UPDATED_DATA_TYPE = ConfigDataType.INTEGER;

    private static final String DEFAULT_VALIDATION = "AAAAAAAAAA";
    private static final String UPDATED_VALIDATION = "BBBBBBBBBB";

    private static final String DEFAULT_DEFAULT_VALUE = "AAAAAAAAAA";
    private static final String UPDATED_DEFAULT_VALUE = "BBBBBBBBBB";

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_MODIFIED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_MODIFIED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/app-configurations";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/app-configurations";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private AppConfigurationRepository appConfigurationRepository;

    @Autowired
    private AppConfigurationSearchRepository appConfigurationSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restAppConfigurationMockMvc;

    private AppConfiguration appConfiguration;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AppConfiguration createEntity(EntityManager em) {
        AppConfiguration appConfiguration = new AppConfiguration()
            .key(DEFAULT_KEY)
            .value(DEFAULT_VALUE)
            .description(DEFAULT_DESCRIPTION)
            .category(DEFAULT_CATEGORY)
            .isPublic(DEFAULT_IS_PUBLIC)
            .dataType(DEFAULT_DATA_TYPE)
            .validation(DEFAULT_VALIDATION)
            .defaultValue(DEFAULT_DEFAULT_VALUE)
            .createdDate(DEFAULT_CREATED_DATE)
            .modifiedDate(DEFAULT_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        appConfiguration.setCreatedBy(user);
        return appConfiguration;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AppConfiguration createUpdatedEntity(EntityManager em) {
        AppConfiguration appConfiguration = new AppConfiguration()
            .key(UPDATED_KEY)
            .value(UPDATED_VALUE)
            .description(UPDATED_DESCRIPTION)
            .category(UPDATED_CATEGORY)
            .isPublic(UPDATED_IS_PUBLIC)
            .dataType(UPDATED_DATA_TYPE)
            .validation(UPDATED_VALIDATION)
            .defaultValue(UPDATED_DEFAULT_VALUE)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        appConfiguration.setCreatedBy(user);
        return appConfiguration;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        appConfigurationSearchRepository.deleteAll();
        assertThat(appConfigurationSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        appConfiguration = createEntity(em);
    }

    @Test
    @Transactional
    void createAppConfiguration() throws Exception {
        int databaseSizeBeforeCreate = appConfigurationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(appConfigurationSearchRepository.findAll());
        // Create the AppConfiguration
        restAppConfigurationMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(appConfiguration))
            )
            .andExpect(status().isCreated());

        // Validate the AppConfiguration in the database
        List<AppConfiguration> appConfigurationList = appConfigurationRepository.findAll();
        assertThat(appConfigurationList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(appConfigurationSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        AppConfiguration testAppConfiguration = appConfigurationList.get(appConfigurationList.size() - 1);
        assertThat(testAppConfiguration.getKey()).isEqualTo(DEFAULT_KEY);
        assertThat(testAppConfiguration.getValue()).isEqualTo(DEFAULT_VALUE);
        assertThat(testAppConfiguration.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testAppConfiguration.getCategory()).isEqualTo(DEFAULT_CATEGORY);
        assertThat(testAppConfiguration.getIsPublic()).isEqualTo(DEFAULT_IS_PUBLIC);
        assertThat(testAppConfiguration.getDataType()).isEqualTo(DEFAULT_DATA_TYPE);
        assertThat(testAppConfiguration.getValidation()).isEqualTo(DEFAULT_VALIDATION);
        assertThat(testAppConfiguration.getDefaultValue()).isEqualTo(DEFAULT_DEFAULT_VALUE);
        assertThat(testAppConfiguration.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testAppConfiguration.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void createAppConfigurationWithExistingId() throws Exception {
        // Create the AppConfiguration with an existing ID
        appConfiguration.setId(1L);

        int databaseSizeBeforeCreate = appConfigurationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(appConfigurationSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restAppConfigurationMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(appConfiguration))
            )
            .andExpect(status().isBadRequest());

        // Validate the AppConfiguration in the database
        List<AppConfiguration> appConfigurationList = appConfigurationRepository.findAll();
        assertThat(appConfigurationList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(appConfigurationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkKeyIsRequired() throws Exception {
        int databaseSizeBeforeTest = appConfigurationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(appConfigurationSearchRepository.findAll());
        // set the field null
        appConfiguration.setKey(null);

        // Create the AppConfiguration, which fails.

        restAppConfigurationMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(appConfiguration))
            )
            .andExpect(status().isBadRequest());

        List<AppConfiguration> appConfigurationList = appConfigurationRepository.findAll();
        assertThat(appConfigurationList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(appConfigurationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDataTypeIsRequired() throws Exception {
        int databaseSizeBeforeTest = appConfigurationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(appConfigurationSearchRepository.findAll());
        // set the field null
        appConfiguration.setDataType(null);

        // Create the AppConfiguration, which fails.

        restAppConfigurationMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(appConfiguration))
            )
            .andExpect(status().isBadRequest());

        List<AppConfiguration> appConfigurationList = appConfigurationRepository.findAll();
        assertThat(appConfigurationList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(appConfigurationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = appConfigurationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(appConfigurationSearchRepository.findAll());
        // set the field null
        appConfiguration.setCreatedDate(null);

        // Create the AppConfiguration, which fails.

        restAppConfigurationMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(appConfiguration))
            )
            .andExpect(status().isBadRequest());

        List<AppConfiguration> appConfigurationList = appConfigurationRepository.findAll();
        assertThat(appConfigurationList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(appConfigurationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllAppConfigurations() throws Exception {
        // Initialize the database
        appConfigurationRepository.saveAndFlush(appConfiguration);

        // Get all the appConfigurationList
        restAppConfigurationMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(appConfiguration.getId().intValue())))
            .andExpect(jsonPath("$.[*].key").value(hasItem(DEFAULT_KEY)))
            .andExpect(jsonPath("$.[*].value").value(hasItem(DEFAULT_VALUE.toString())))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].category").value(hasItem(DEFAULT_CATEGORY)))
            .andExpect(jsonPath("$.[*].isPublic").value(hasItem(DEFAULT_IS_PUBLIC.booleanValue())))
            .andExpect(jsonPath("$.[*].dataType").value(hasItem(DEFAULT_DATA_TYPE.toString())))
            .andExpect(jsonPath("$.[*].validation").value(hasItem(DEFAULT_VALIDATION)))
            .andExpect(jsonPath("$.[*].defaultValue").value(hasItem(DEFAULT_DEFAULT_VALUE)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }

    @Test
    @Transactional
    void getAppConfiguration() throws Exception {
        // Initialize the database
        appConfigurationRepository.saveAndFlush(appConfiguration);

        // Get the appConfiguration
        restAppConfigurationMockMvc
            .perform(get(ENTITY_API_URL_ID, appConfiguration.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(appConfiguration.getId().intValue()))
            .andExpect(jsonPath("$.key").value(DEFAULT_KEY))
            .andExpect(jsonPath("$.value").value(DEFAULT_VALUE.toString()))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.category").value(DEFAULT_CATEGORY))
            .andExpect(jsonPath("$.isPublic").value(DEFAULT_IS_PUBLIC.booleanValue()))
            .andExpect(jsonPath("$.dataType").value(DEFAULT_DATA_TYPE.toString()))
            .andExpect(jsonPath("$.validation").value(DEFAULT_VALIDATION))
            .andExpect(jsonPath("$.defaultValue").value(DEFAULT_DEFAULT_VALUE))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.modifiedDate").value(DEFAULT_MODIFIED_DATE.toString()));
    }

    @Test
    @Transactional
    void getNonExistingAppConfiguration() throws Exception {
        // Get the appConfiguration
        restAppConfigurationMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingAppConfiguration() throws Exception {
        // Initialize the database
        appConfigurationRepository.saveAndFlush(appConfiguration);

        int databaseSizeBeforeUpdate = appConfigurationRepository.findAll().size();
        appConfigurationSearchRepository.save(appConfiguration);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(appConfigurationSearchRepository.findAll());

        // Update the appConfiguration
        AppConfiguration updatedAppConfiguration = appConfigurationRepository.findById(appConfiguration.getId()).get();
        // Disconnect from session so that the updates on updatedAppConfiguration are not directly saved in db
        em.detach(updatedAppConfiguration);
        updatedAppConfiguration
            .key(UPDATED_KEY)
            .value(UPDATED_VALUE)
            .description(UPDATED_DESCRIPTION)
            .category(UPDATED_CATEGORY)
            .isPublic(UPDATED_IS_PUBLIC)
            .dataType(UPDATED_DATA_TYPE)
            .validation(UPDATED_VALIDATION)
            .defaultValue(UPDATED_DEFAULT_VALUE)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restAppConfigurationMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedAppConfiguration.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(updatedAppConfiguration))
            )
            .andExpect(status().isOk());

        // Validate the AppConfiguration in the database
        List<AppConfiguration> appConfigurationList = appConfigurationRepository.findAll();
        assertThat(appConfigurationList).hasSize(databaseSizeBeforeUpdate);
        AppConfiguration testAppConfiguration = appConfigurationList.get(appConfigurationList.size() - 1);
        assertThat(testAppConfiguration.getKey()).isEqualTo(UPDATED_KEY);
        assertThat(testAppConfiguration.getValue()).isEqualTo(UPDATED_VALUE);
        assertThat(testAppConfiguration.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testAppConfiguration.getCategory()).isEqualTo(UPDATED_CATEGORY);
        assertThat(testAppConfiguration.getIsPublic()).isEqualTo(UPDATED_IS_PUBLIC);
        assertThat(testAppConfiguration.getDataType()).isEqualTo(UPDATED_DATA_TYPE);
        assertThat(testAppConfiguration.getValidation()).isEqualTo(UPDATED_VALIDATION);
        assertThat(testAppConfiguration.getDefaultValue()).isEqualTo(UPDATED_DEFAULT_VALUE);
        assertThat(testAppConfiguration.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testAppConfiguration.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(appConfigurationSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<AppConfiguration> appConfigurationSearchList = IterableUtils.toList(appConfigurationSearchRepository.findAll());
                AppConfiguration testAppConfigurationSearch = appConfigurationSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testAppConfigurationSearch.getKey()).isEqualTo(UPDATED_KEY);
                assertThat(testAppConfigurationSearch.getValue()).isEqualTo(UPDATED_VALUE);
                assertThat(testAppConfigurationSearch.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
                assertThat(testAppConfigurationSearch.getCategory()).isEqualTo(UPDATED_CATEGORY);
                assertThat(testAppConfigurationSearch.getIsPublic()).isEqualTo(UPDATED_IS_PUBLIC);
                assertThat(testAppConfigurationSearch.getDataType()).isEqualTo(UPDATED_DATA_TYPE);
                assertThat(testAppConfigurationSearch.getValidation()).isEqualTo(UPDATED_VALIDATION);
                assertThat(testAppConfigurationSearch.getDefaultValue()).isEqualTo(UPDATED_DEFAULT_VALUE);
                assertThat(testAppConfigurationSearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testAppConfigurationSearch.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
            });
    }

    @Test
    @Transactional
    void putNonExistingAppConfiguration() throws Exception {
        int databaseSizeBeforeUpdate = appConfigurationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(appConfigurationSearchRepository.findAll());
        appConfiguration.setId(count.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAppConfigurationMockMvc
            .perform(
                put(ENTITY_API_URL_ID, appConfiguration.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(appConfiguration))
            )
            .andExpect(status().isBadRequest());

        // Validate the AppConfiguration in the database
        List<AppConfiguration> appConfigurationList = appConfigurationRepository.findAll();
        assertThat(appConfigurationList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(appConfigurationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchAppConfiguration() throws Exception {
        int databaseSizeBeforeUpdate = appConfigurationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(appConfigurationSearchRepository.findAll());
        appConfiguration.setId(count.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAppConfigurationMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(appConfiguration))
            )
            .andExpect(status().isBadRequest());

        // Validate the AppConfiguration in the database
        List<AppConfiguration> appConfigurationList = appConfigurationRepository.findAll();
        assertThat(appConfigurationList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(appConfigurationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamAppConfiguration() throws Exception {
        int databaseSizeBeforeUpdate = appConfigurationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(appConfigurationSearchRepository.findAll());
        appConfiguration.setId(count.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAppConfigurationMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(appConfiguration))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the AppConfiguration in the database
        List<AppConfiguration> appConfigurationList = appConfigurationRepository.findAll();
        assertThat(appConfigurationList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(appConfigurationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateAppConfigurationWithPatch() throws Exception {
        // Initialize the database
        appConfigurationRepository.saveAndFlush(appConfiguration);

        int databaseSizeBeforeUpdate = appConfigurationRepository.findAll().size();

        // Update the appConfiguration using partial update
        AppConfiguration partialUpdatedAppConfiguration = new AppConfiguration();
        partialUpdatedAppConfiguration.setId(appConfiguration.getId());

        partialUpdatedAppConfiguration
            .key(UPDATED_KEY)
            .value(UPDATED_VALUE)
            .validation(UPDATED_VALIDATION)
            .defaultValue(UPDATED_DEFAULT_VALUE);

        restAppConfigurationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAppConfiguration.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedAppConfiguration))
            )
            .andExpect(status().isOk());

        // Validate the AppConfiguration in the database
        List<AppConfiguration> appConfigurationList = appConfigurationRepository.findAll();
        assertThat(appConfigurationList).hasSize(databaseSizeBeforeUpdate);
        AppConfiguration testAppConfiguration = appConfigurationList.get(appConfigurationList.size() - 1);
        assertThat(testAppConfiguration.getKey()).isEqualTo(UPDATED_KEY);
        assertThat(testAppConfiguration.getValue()).isEqualTo(UPDATED_VALUE);
        assertThat(testAppConfiguration.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testAppConfiguration.getCategory()).isEqualTo(DEFAULT_CATEGORY);
        assertThat(testAppConfiguration.getIsPublic()).isEqualTo(DEFAULT_IS_PUBLIC);
        assertThat(testAppConfiguration.getDataType()).isEqualTo(DEFAULT_DATA_TYPE);
        assertThat(testAppConfiguration.getValidation()).isEqualTo(UPDATED_VALIDATION);
        assertThat(testAppConfiguration.getDefaultValue()).isEqualTo(UPDATED_DEFAULT_VALUE);
        assertThat(testAppConfiguration.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testAppConfiguration.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void fullUpdateAppConfigurationWithPatch() throws Exception {
        // Initialize the database
        appConfigurationRepository.saveAndFlush(appConfiguration);

        int databaseSizeBeforeUpdate = appConfigurationRepository.findAll().size();

        // Update the appConfiguration using partial update
        AppConfiguration partialUpdatedAppConfiguration = new AppConfiguration();
        partialUpdatedAppConfiguration.setId(appConfiguration.getId());

        partialUpdatedAppConfiguration
            .key(UPDATED_KEY)
            .value(UPDATED_VALUE)
            .description(UPDATED_DESCRIPTION)
            .category(UPDATED_CATEGORY)
            .isPublic(UPDATED_IS_PUBLIC)
            .dataType(UPDATED_DATA_TYPE)
            .validation(UPDATED_VALIDATION)
            .defaultValue(UPDATED_DEFAULT_VALUE)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restAppConfigurationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAppConfiguration.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedAppConfiguration))
            )
            .andExpect(status().isOk());

        // Validate the AppConfiguration in the database
        List<AppConfiguration> appConfigurationList = appConfigurationRepository.findAll();
        assertThat(appConfigurationList).hasSize(databaseSizeBeforeUpdate);
        AppConfiguration testAppConfiguration = appConfigurationList.get(appConfigurationList.size() - 1);
        assertThat(testAppConfiguration.getKey()).isEqualTo(UPDATED_KEY);
        assertThat(testAppConfiguration.getValue()).isEqualTo(UPDATED_VALUE);
        assertThat(testAppConfiguration.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testAppConfiguration.getCategory()).isEqualTo(UPDATED_CATEGORY);
        assertThat(testAppConfiguration.getIsPublic()).isEqualTo(UPDATED_IS_PUBLIC);
        assertThat(testAppConfiguration.getDataType()).isEqualTo(UPDATED_DATA_TYPE);
        assertThat(testAppConfiguration.getValidation()).isEqualTo(UPDATED_VALIDATION);
        assertThat(testAppConfiguration.getDefaultValue()).isEqualTo(UPDATED_DEFAULT_VALUE);
        assertThat(testAppConfiguration.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testAppConfiguration.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void patchNonExistingAppConfiguration() throws Exception {
        int databaseSizeBeforeUpdate = appConfigurationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(appConfigurationSearchRepository.findAll());
        appConfiguration.setId(count.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAppConfigurationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, appConfiguration.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(appConfiguration))
            )
            .andExpect(status().isBadRequest());

        // Validate the AppConfiguration in the database
        List<AppConfiguration> appConfigurationList = appConfigurationRepository.findAll();
        assertThat(appConfigurationList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(appConfigurationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchAppConfiguration() throws Exception {
        int databaseSizeBeforeUpdate = appConfigurationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(appConfigurationSearchRepository.findAll());
        appConfiguration.setId(count.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAppConfigurationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(appConfiguration))
            )
            .andExpect(status().isBadRequest());

        // Validate the AppConfiguration in the database
        List<AppConfiguration> appConfigurationList = appConfigurationRepository.findAll();
        assertThat(appConfigurationList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(appConfigurationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamAppConfiguration() throws Exception {
        int databaseSizeBeforeUpdate = appConfigurationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(appConfigurationSearchRepository.findAll());
        appConfiguration.setId(count.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAppConfigurationMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(appConfiguration))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the AppConfiguration in the database
        List<AppConfiguration> appConfigurationList = appConfigurationRepository.findAll();
        assertThat(appConfigurationList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(appConfigurationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteAppConfiguration() throws Exception {
        // Initialize the database
        appConfigurationRepository.saveAndFlush(appConfiguration);
        appConfigurationRepository.save(appConfiguration);
        appConfigurationSearchRepository.save(appConfiguration);

        int databaseSizeBeforeDelete = appConfigurationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(appConfigurationSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the appConfiguration
        restAppConfigurationMockMvc
            .perform(delete(ENTITY_API_URL_ID, appConfiguration.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<AppConfiguration> appConfigurationList = appConfigurationRepository.findAll();
        assertThat(appConfigurationList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(appConfigurationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchAppConfiguration() throws Exception {
        // Initialize the database
        appConfiguration = appConfigurationRepository.saveAndFlush(appConfiguration);
        appConfigurationSearchRepository.save(appConfiguration);

        // Search the appConfiguration
        restAppConfigurationMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + appConfiguration.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(appConfiguration.getId().intValue())))
            .andExpect(jsonPath("$.[*].key").value(hasItem(DEFAULT_KEY)))
            .andExpect(jsonPath("$.[*].value").value(hasItem(DEFAULT_VALUE.toString())))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].category").value(hasItem(DEFAULT_CATEGORY)))
            .andExpect(jsonPath("$.[*].isPublic").value(hasItem(DEFAULT_IS_PUBLIC.booleanValue())))
            .andExpect(jsonPath("$.[*].dataType").value(hasItem(DEFAULT_DATA_TYPE.toString())))
            .andExpect(jsonPath("$.[*].validation").value(hasItem(DEFAULT_VALIDATION)))
            .andExpect(jsonPath("$.[*].defaultValue").value(hasItem(DEFAULT_DEFAULT_VALUE)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }
}
