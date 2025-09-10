package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.NotificationTemplate;
import com.ecom.domain.enumeration.NotificationChannel;
import com.ecom.domain.enumeration.NotificationType;
import com.ecom.repository.NotificationTemplateRepository;
import com.ecom.repository.search.NotificationTemplateSearchRepository;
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
 * Integration tests for the {@link NotificationTemplateResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class NotificationTemplateResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final NotificationType DEFAULT_TYPE = NotificationType.ORDER_CONFIRMATION;
    private static final NotificationType UPDATED_TYPE = NotificationType.PAYMENT_SUCCESS;

    private static final NotificationChannel DEFAULT_CHANNEL = NotificationChannel.EMAIL;
    private static final NotificationChannel UPDATED_CHANNEL = NotificationChannel.SMS;

    private static final String DEFAULT_SUBJECT = "AAAAAAAAAA";
    private static final String UPDATED_SUBJECT = "BBBBBBBBBB";

    private static final String DEFAULT_CONTENT = "AAAAAAAAAA";
    private static final String UPDATED_CONTENT = "BBBBBBBBBB";

    private static final String DEFAULT_VARIABLES = "AAAAAAAAAA";
    private static final String UPDATED_VARIABLES = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final String DEFAULT_LANGUAGE = "AAAAA";
    private static final String UPDATED_LANGUAGE = "BBBBB";

    private static final String ENTITY_API_URL = "/api/notification-templates";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/notification-templates";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private NotificationTemplateRepository notificationTemplateRepository;

    @Autowired
    private NotificationTemplateSearchRepository notificationTemplateSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restNotificationTemplateMockMvc;

    private NotificationTemplate notificationTemplate;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static NotificationTemplate createEntity(EntityManager em) {
        NotificationTemplate notificationTemplate = new NotificationTemplate()
            .name(DEFAULT_NAME)
            .type(DEFAULT_TYPE)
            .channel(DEFAULT_CHANNEL)
            .subject(DEFAULT_SUBJECT)
            .content(DEFAULT_CONTENT)
            .variables(DEFAULT_VARIABLES)
            .isActive(DEFAULT_IS_ACTIVE)
            .language(DEFAULT_LANGUAGE);
        return notificationTemplate;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static NotificationTemplate createUpdatedEntity(EntityManager em) {
        NotificationTemplate notificationTemplate = new NotificationTemplate()
            .name(UPDATED_NAME)
            .type(UPDATED_TYPE)
            .channel(UPDATED_CHANNEL)
            .subject(UPDATED_SUBJECT)
            .content(UPDATED_CONTENT)
            .variables(UPDATED_VARIABLES)
            .isActive(UPDATED_IS_ACTIVE)
            .language(UPDATED_LANGUAGE);
        return notificationTemplate;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        notificationTemplateSearchRepository.deleteAll();
        assertThat(notificationTemplateSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        notificationTemplate = createEntity(em);
    }

    @Test
    @Transactional
    void createNotificationTemplate() throws Exception {
        int databaseSizeBeforeCreate = notificationTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(notificationTemplateSearchRepository.findAll());
        // Create the NotificationTemplate
        restNotificationTemplateMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(notificationTemplate))
            )
            .andExpect(status().isCreated());

        // Validate the NotificationTemplate in the database
        List<NotificationTemplate> notificationTemplateList = notificationTemplateRepository.findAll();
        assertThat(notificationTemplateList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(notificationTemplateSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        NotificationTemplate testNotificationTemplate = notificationTemplateList.get(notificationTemplateList.size() - 1);
        assertThat(testNotificationTemplate.getName()).isEqualTo(DEFAULT_NAME);
        assertThat(testNotificationTemplate.getType()).isEqualTo(DEFAULT_TYPE);
        assertThat(testNotificationTemplate.getChannel()).isEqualTo(DEFAULT_CHANNEL);
        assertThat(testNotificationTemplate.getSubject()).isEqualTo(DEFAULT_SUBJECT);
        assertThat(testNotificationTemplate.getContent()).isEqualTo(DEFAULT_CONTENT);
        assertThat(testNotificationTemplate.getVariables()).isEqualTo(DEFAULT_VARIABLES);
        assertThat(testNotificationTemplate.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testNotificationTemplate.getLanguage()).isEqualTo(DEFAULT_LANGUAGE);
    }

    @Test
    @Transactional
    void createNotificationTemplateWithExistingId() throws Exception {
        // Create the NotificationTemplate with an existing ID
        notificationTemplate.setId(1L);

        int databaseSizeBeforeCreate = notificationTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(notificationTemplateSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restNotificationTemplateMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(notificationTemplate))
            )
            .andExpect(status().isBadRequest());

        // Validate the NotificationTemplate in the database
        List<NotificationTemplate> notificationTemplateList = notificationTemplateRepository.findAll();
        assertThat(notificationTemplateList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(notificationTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        int databaseSizeBeforeTest = notificationTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(notificationTemplateSearchRepository.findAll());
        // set the field null
        notificationTemplate.setName(null);

        // Create the NotificationTemplate, which fails.

        restNotificationTemplateMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(notificationTemplate))
            )
            .andExpect(status().isBadRequest());

        List<NotificationTemplate> notificationTemplateList = notificationTemplateRepository.findAll();
        assertThat(notificationTemplateList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(notificationTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkTypeIsRequired() throws Exception {
        int databaseSizeBeforeTest = notificationTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(notificationTemplateSearchRepository.findAll());
        // set the field null
        notificationTemplate.setType(null);

        // Create the NotificationTemplate, which fails.

        restNotificationTemplateMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(notificationTemplate))
            )
            .andExpect(status().isBadRequest());

        List<NotificationTemplate> notificationTemplateList = notificationTemplateRepository.findAll();
        assertThat(notificationTemplateList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(notificationTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkChannelIsRequired() throws Exception {
        int databaseSizeBeforeTest = notificationTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(notificationTemplateSearchRepository.findAll());
        // set the field null
        notificationTemplate.setChannel(null);

        // Create the NotificationTemplate, which fails.

        restNotificationTemplateMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(notificationTemplate))
            )
            .andExpect(status().isBadRequest());

        List<NotificationTemplate> notificationTemplateList = notificationTemplateRepository.findAll();
        assertThat(notificationTemplateList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(notificationTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = notificationTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(notificationTemplateSearchRepository.findAll());
        // set the field null
        notificationTemplate.setIsActive(null);

        // Create the NotificationTemplate, which fails.

        restNotificationTemplateMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(notificationTemplate))
            )
            .andExpect(status().isBadRequest());

        List<NotificationTemplate> notificationTemplateList = notificationTemplateRepository.findAll();
        assertThat(notificationTemplateList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(notificationTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllNotificationTemplates() throws Exception {
        // Initialize the database
        notificationTemplateRepository.saveAndFlush(notificationTemplate);

        // Get all the notificationTemplateList
        restNotificationTemplateMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(notificationTemplate.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].type").value(hasItem(DEFAULT_TYPE.toString())))
            .andExpect(jsonPath("$.[*].channel").value(hasItem(DEFAULT_CHANNEL.toString())))
            .andExpect(jsonPath("$.[*].subject").value(hasItem(DEFAULT_SUBJECT)))
            .andExpect(jsonPath("$.[*].content").value(hasItem(DEFAULT_CONTENT.toString())))
            .andExpect(jsonPath("$.[*].variables").value(hasItem(DEFAULT_VARIABLES)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].language").value(hasItem(DEFAULT_LANGUAGE)));
    }

    @Test
    @Transactional
    void getNotificationTemplate() throws Exception {
        // Initialize the database
        notificationTemplateRepository.saveAndFlush(notificationTemplate);

        // Get the notificationTemplate
        restNotificationTemplateMockMvc
            .perform(get(ENTITY_API_URL_ID, notificationTemplate.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(notificationTemplate.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.type").value(DEFAULT_TYPE.toString()))
            .andExpect(jsonPath("$.channel").value(DEFAULT_CHANNEL.toString()))
            .andExpect(jsonPath("$.subject").value(DEFAULT_SUBJECT))
            .andExpect(jsonPath("$.content").value(DEFAULT_CONTENT.toString()))
            .andExpect(jsonPath("$.variables").value(DEFAULT_VARIABLES))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.language").value(DEFAULT_LANGUAGE));
    }

    @Test
    @Transactional
    void getNonExistingNotificationTemplate() throws Exception {
        // Get the notificationTemplate
        restNotificationTemplateMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingNotificationTemplate() throws Exception {
        // Initialize the database
        notificationTemplateRepository.saveAndFlush(notificationTemplate);

        int databaseSizeBeforeUpdate = notificationTemplateRepository.findAll().size();
        notificationTemplateSearchRepository.save(notificationTemplate);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(notificationTemplateSearchRepository.findAll());

        // Update the notificationTemplate
        NotificationTemplate updatedNotificationTemplate = notificationTemplateRepository.findById(notificationTemplate.getId()).get();
        // Disconnect from session so that the updates on updatedNotificationTemplate are not directly saved in db
        em.detach(updatedNotificationTemplate);
        updatedNotificationTemplate
            .name(UPDATED_NAME)
            .type(UPDATED_TYPE)
            .channel(UPDATED_CHANNEL)
            .subject(UPDATED_SUBJECT)
            .content(UPDATED_CONTENT)
            .variables(UPDATED_VARIABLES)
            .isActive(UPDATED_IS_ACTIVE)
            .language(UPDATED_LANGUAGE);

        restNotificationTemplateMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedNotificationTemplate.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(updatedNotificationTemplate))
            )
            .andExpect(status().isOk());

        // Validate the NotificationTemplate in the database
        List<NotificationTemplate> notificationTemplateList = notificationTemplateRepository.findAll();
        assertThat(notificationTemplateList).hasSize(databaseSizeBeforeUpdate);
        NotificationTemplate testNotificationTemplate = notificationTemplateList.get(notificationTemplateList.size() - 1);
        assertThat(testNotificationTemplate.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testNotificationTemplate.getType()).isEqualTo(UPDATED_TYPE);
        assertThat(testNotificationTemplate.getChannel()).isEqualTo(UPDATED_CHANNEL);
        assertThat(testNotificationTemplate.getSubject()).isEqualTo(UPDATED_SUBJECT);
        assertThat(testNotificationTemplate.getContent()).isEqualTo(UPDATED_CONTENT);
        assertThat(testNotificationTemplate.getVariables()).isEqualTo(UPDATED_VARIABLES);
        assertThat(testNotificationTemplate.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testNotificationTemplate.getLanguage()).isEqualTo(UPDATED_LANGUAGE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(notificationTemplateSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<NotificationTemplate> notificationTemplateSearchList = IterableUtils.toList(
                    notificationTemplateSearchRepository.findAll()
                );
                NotificationTemplate testNotificationTemplateSearch = notificationTemplateSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testNotificationTemplateSearch.getName()).isEqualTo(UPDATED_NAME);
                assertThat(testNotificationTemplateSearch.getType()).isEqualTo(UPDATED_TYPE);
                assertThat(testNotificationTemplateSearch.getChannel()).isEqualTo(UPDATED_CHANNEL);
                assertThat(testNotificationTemplateSearch.getSubject()).isEqualTo(UPDATED_SUBJECT);
                assertThat(testNotificationTemplateSearch.getContent()).isEqualTo(UPDATED_CONTENT);
                assertThat(testNotificationTemplateSearch.getVariables()).isEqualTo(UPDATED_VARIABLES);
                assertThat(testNotificationTemplateSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testNotificationTemplateSearch.getLanguage()).isEqualTo(UPDATED_LANGUAGE);
            });
    }

    @Test
    @Transactional
    void putNonExistingNotificationTemplate() throws Exception {
        int databaseSizeBeforeUpdate = notificationTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(notificationTemplateSearchRepository.findAll());
        notificationTemplate.setId(count.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restNotificationTemplateMockMvc
            .perform(
                put(ENTITY_API_URL_ID, notificationTemplate.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(notificationTemplate))
            )
            .andExpect(status().isBadRequest());

        // Validate the NotificationTemplate in the database
        List<NotificationTemplate> notificationTemplateList = notificationTemplateRepository.findAll();
        assertThat(notificationTemplateList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(notificationTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchNotificationTemplate() throws Exception {
        int databaseSizeBeforeUpdate = notificationTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(notificationTemplateSearchRepository.findAll());
        notificationTemplate.setId(count.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restNotificationTemplateMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(notificationTemplate))
            )
            .andExpect(status().isBadRequest());

        // Validate the NotificationTemplate in the database
        List<NotificationTemplate> notificationTemplateList = notificationTemplateRepository.findAll();
        assertThat(notificationTemplateList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(notificationTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamNotificationTemplate() throws Exception {
        int databaseSizeBeforeUpdate = notificationTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(notificationTemplateSearchRepository.findAll());
        notificationTemplate.setId(count.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restNotificationTemplateMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(notificationTemplate))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the NotificationTemplate in the database
        List<NotificationTemplate> notificationTemplateList = notificationTemplateRepository.findAll();
        assertThat(notificationTemplateList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(notificationTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateNotificationTemplateWithPatch() throws Exception {
        // Initialize the database
        notificationTemplateRepository.saveAndFlush(notificationTemplate);

        int databaseSizeBeforeUpdate = notificationTemplateRepository.findAll().size();

        // Update the notificationTemplate using partial update
        NotificationTemplate partialUpdatedNotificationTemplate = new NotificationTemplate();
        partialUpdatedNotificationTemplate.setId(notificationTemplate.getId());

        partialUpdatedNotificationTemplate.content(UPDATED_CONTENT).variables(UPDATED_VARIABLES).isActive(UPDATED_IS_ACTIVE);

        restNotificationTemplateMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedNotificationTemplate.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedNotificationTemplate))
            )
            .andExpect(status().isOk());

        // Validate the NotificationTemplate in the database
        List<NotificationTemplate> notificationTemplateList = notificationTemplateRepository.findAll();
        assertThat(notificationTemplateList).hasSize(databaseSizeBeforeUpdate);
        NotificationTemplate testNotificationTemplate = notificationTemplateList.get(notificationTemplateList.size() - 1);
        assertThat(testNotificationTemplate.getName()).isEqualTo(DEFAULT_NAME);
        assertThat(testNotificationTemplate.getType()).isEqualTo(DEFAULT_TYPE);
        assertThat(testNotificationTemplate.getChannel()).isEqualTo(DEFAULT_CHANNEL);
        assertThat(testNotificationTemplate.getSubject()).isEqualTo(DEFAULT_SUBJECT);
        assertThat(testNotificationTemplate.getContent()).isEqualTo(UPDATED_CONTENT);
        assertThat(testNotificationTemplate.getVariables()).isEqualTo(UPDATED_VARIABLES);
        assertThat(testNotificationTemplate.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testNotificationTemplate.getLanguage()).isEqualTo(DEFAULT_LANGUAGE);
    }

    @Test
    @Transactional
    void fullUpdateNotificationTemplateWithPatch() throws Exception {
        // Initialize the database
        notificationTemplateRepository.saveAndFlush(notificationTemplate);

        int databaseSizeBeforeUpdate = notificationTemplateRepository.findAll().size();

        // Update the notificationTemplate using partial update
        NotificationTemplate partialUpdatedNotificationTemplate = new NotificationTemplate();
        partialUpdatedNotificationTemplate.setId(notificationTemplate.getId());

        partialUpdatedNotificationTemplate
            .name(UPDATED_NAME)
            .type(UPDATED_TYPE)
            .channel(UPDATED_CHANNEL)
            .subject(UPDATED_SUBJECT)
            .content(UPDATED_CONTENT)
            .variables(UPDATED_VARIABLES)
            .isActive(UPDATED_IS_ACTIVE)
            .language(UPDATED_LANGUAGE);

        restNotificationTemplateMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedNotificationTemplate.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedNotificationTemplate))
            )
            .andExpect(status().isOk());

        // Validate the NotificationTemplate in the database
        List<NotificationTemplate> notificationTemplateList = notificationTemplateRepository.findAll();
        assertThat(notificationTemplateList).hasSize(databaseSizeBeforeUpdate);
        NotificationTemplate testNotificationTemplate = notificationTemplateList.get(notificationTemplateList.size() - 1);
        assertThat(testNotificationTemplate.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testNotificationTemplate.getType()).isEqualTo(UPDATED_TYPE);
        assertThat(testNotificationTemplate.getChannel()).isEqualTo(UPDATED_CHANNEL);
        assertThat(testNotificationTemplate.getSubject()).isEqualTo(UPDATED_SUBJECT);
        assertThat(testNotificationTemplate.getContent()).isEqualTo(UPDATED_CONTENT);
        assertThat(testNotificationTemplate.getVariables()).isEqualTo(UPDATED_VARIABLES);
        assertThat(testNotificationTemplate.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testNotificationTemplate.getLanguage()).isEqualTo(UPDATED_LANGUAGE);
    }

    @Test
    @Transactional
    void patchNonExistingNotificationTemplate() throws Exception {
        int databaseSizeBeforeUpdate = notificationTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(notificationTemplateSearchRepository.findAll());
        notificationTemplate.setId(count.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restNotificationTemplateMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, notificationTemplate.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(notificationTemplate))
            )
            .andExpect(status().isBadRequest());

        // Validate the NotificationTemplate in the database
        List<NotificationTemplate> notificationTemplateList = notificationTemplateRepository.findAll();
        assertThat(notificationTemplateList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(notificationTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchNotificationTemplate() throws Exception {
        int databaseSizeBeforeUpdate = notificationTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(notificationTemplateSearchRepository.findAll());
        notificationTemplate.setId(count.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restNotificationTemplateMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(notificationTemplate))
            )
            .andExpect(status().isBadRequest());

        // Validate the NotificationTemplate in the database
        List<NotificationTemplate> notificationTemplateList = notificationTemplateRepository.findAll();
        assertThat(notificationTemplateList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(notificationTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamNotificationTemplate() throws Exception {
        int databaseSizeBeforeUpdate = notificationTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(notificationTemplateSearchRepository.findAll());
        notificationTemplate.setId(count.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restNotificationTemplateMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(notificationTemplate))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the NotificationTemplate in the database
        List<NotificationTemplate> notificationTemplateList = notificationTemplateRepository.findAll();
        assertThat(notificationTemplateList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(notificationTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteNotificationTemplate() throws Exception {
        // Initialize the database
        notificationTemplateRepository.saveAndFlush(notificationTemplate);
        notificationTemplateRepository.save(notificationTemplate);
        notificationTemplateSearchRepository.save(notificationTemplate);

        int databaseSizeBeforeDelete = notificationTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(notificationTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the notificationTemplate
        restNotificationTemplateMockMvc
            .perform(delete(ENTITY_API_URL_ID, notificationTemplate.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<NotificationTemplate> notificationTemplateList = notificationTemplateRepository.findAll();
        assertThat(notificationTemplateList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(notificationTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchNotificationTemplate() throws Exception {
        // Initialize the database
        notificationTemplate = notificationTemplateRepository.saveAndFlush(notificationTemplate);
        notificationTemplateSearchRepository.save(notificationTemplate);

        // Search the notificationTemplate
        restNotificationTemplateMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + notificationTemplate.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(notificationTemplate.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].type").value(hasItem(DEFAULT_TYPE.toString())))
            .andExpect(jsonPath("$.[*].channel").value(hasItem(DEFAULT_CHANNEL.toString())))
            .andExpect(jsonPath("$.[*].subject").value(hasItem(DEFAULT_SUBJECT)))
            .andExpect(jsonPath("$.[*].content").value(hasItem(DEFAULT_CONTENT.toString())))
            .andExpect(jsonPath("$.[*].variables").value(hasItem(DEFAULT_VARIABLES)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].language").value(hasItem(DEFAULT_LANGUAGE)));
    }
}
