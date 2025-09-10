package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.StatusHistory;
import com.ecom.domain.User;
import com.ecom.domain.enumeration.EntityType;
import com.ecom.repository.StatusHistoryRepository;
import com.ecom.repository.search.StatusHistorySearchRepository;
import com.ecom.service.dto.StatusHistoryDTO;
import com.ecom.service.mapper.StatusHistoryMapper;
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
import org.springframework.util.Base64Utils;

/**
 * Integration tests for the {@link StatusHistoryResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class StatusHistoryResourceIT {

    private static final EntityType DEFAULT_ENTITY_TYPE = EntityType.ORDER;
    private static final EntityType UPDATED_ENTITY_TYPE = EntityType.PRODUCT;

    private static final String DEFAULT_PREVIOUS_STATUS = "AAAAAAAAAA";
    private static final String UPDATED_PREVIOUS_STATUS = "BBBBBBBBBB";

    private static final String DEFAULT_NEW_STATUS = "AAAAAAAAAA";
    private static final String UPDATED_NEW_STATUS = "BBBBBBBBBB";

    private static final Instant DEFAULT_CHANGED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CHANGED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_REASON = "AAAAAAAAAA";
    private static final String UPDATED_REASON = "BBBBBBBBBB";

    private static final String DEFAULT_NOTES = "AAAAAAAAAA";
    private static final String UPDATED_NOTES = "BBBBBBBBBB";

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_MODIFIED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_MODIFIED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/status-histories";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/status-histories";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private StatusHistoryRepository statusHistoryRepository;

    @Autowired
    private StatusHistoryMapper statusHistoryMapper;

    @Autowired
    private StatusHistorySearchRepository statusHistorySearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restStatusHistoryMockMvc;

    private StatusHistory statusHistory;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static StatusHistory createEntity(EntityManager em) {
        StatusHistory statusHistory = new StatusHistory()
            .entityType(DEFAULT_ENTITY_TYPE)
            .previousStatus(DEFAULT_PREVIOUS_STATUS)
            .newStatus(DEFAULT_NEW_STATUS)
            .changedAt(DEFAULT_CHANGED_AT)
            .reason(DEFAULT_REASON)
            .notes(DEFAULT_NOTES)
            .createdDate(DEFAULT_CREATED_DATE)
            .modifiedDate(DEFAULT_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        statusHistory.setCreatedBy(user);
        return statusHistory;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static StatusHistory createUpdatedEntity(EntityManager em) {
        StatusHistory statusHistory = new StatusHistory()
            .entityType(UPDATED_ENTITY_TYPE)
            .previousStatus(UPDATED_PREVIOUS_STATUS)
            .newStatus(UPDATED_NEW_STATUS)
            .changedAt(UPDATED_CHANGED_AT)
            .reason(UPDATED_REASON)
            .notes(UPDATED_NOTES)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        statusHistory.setCreatedBy(user);
        return statusHistory;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        statusHistorySearchRepository.deleteAll();
        assertThat(statusHistorySearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        statusHistory = createEntity(em);
    }

    @Test
    @Transactional
    void createStatusHistory() throws Exception {
        int databaseSizeBeforeCreate = statusHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(statusHistorySearchRepository.findAll());
        // Create the StatusHistory
        StatusHistoryDTO statusHistoryDTO = statusHistoryMapper.toDto(statusHistory);
        restStatusHistoryMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(statusHistoryDTO))
            )
            .andExpect(status().isCreated());

        // Validate the StatusHistory in the database
        List<StatusHistory> statusHistoryList = statusHistoryRepository.findAll();
        assertThat(statusHistoryList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(statusHistorySearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        StatusHistory testStatusHistory = statusHistoryList.get(statusHistoryList.size() - 1);
        assertThat(testStatusHistory.getEntityType()).isEqualTo(DEFAULT_ENTITY_TYPE);
        assertThat(testStatusHistory.getPreviousStatus()).isEqualTo(DEFAULT_PREVIOUS_STATUS);
        assertThat(testStatusHistory.getNewStatus()).isEqualTo(DEFAULT_NEW_STATUS);
        assertThat(testStatusHistory.getChangedAt()).isEqualTo(DEFAULT_CHANGED_AT);
        assertThat(testStatusHistory.getReason()).isEqualTo(DEFAULT_REASON);
        assertThat(testStatusHistory.getNotes()).isEqualTo(DEFAULT_NOTES);
        assertThat(testStatusHistory.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testStatusHistory.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void createStatusHistoryWithExistingId() throws Exception {
        // Create the StatusHistory with an existing ID
        statusHistory.setId(1L);
        StatusHistoryDTO statusHistoryDTO = statusHistoryMapper.toDto(statusHistory);

        int databaseSizeBeforeCreate = statusHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(statusHistorySearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restStatusHistoryMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(statusHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the StatusHistory in the database
        List<StatusHistory> statusHistoryList = statusHistoryRepository.findAll();
        assertThat(statusHistoryList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(statusHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkEntityTypeIsRequired() throws Exception {
        int databaseSizeBeforeTest = statusHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(statusHistorySearchRepository.findAll());
        // set the field null
        statusHistory.setEntityType(null);

        // Create the StatusHistory, which fails.
        StatusHistoryDTO statusHistoryDTO = statusHistoryMapper.toDto(statusHistory);

        restStatusHistoryMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(statusHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        List<StatusHistory> statusHistoryList = statusHistoryRepository.findAll();
        assertThat(statusHistoryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(statusHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkNewStatusIsRequired() throws Exception {
        int databaseSizeBeforeTest = statusHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(statusHistorySearchRepository.findAll());
        // set the field null
        statusHistory.setNewStatus(null);

        // Create the StatusHistory, which fails.
        StatusHistoryDTO statusHistoryDTO = statusHistoryMapper.toDto(statusHistory);

        restStatusHistoryMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(statusHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        List<StatusHistory> statusHistoryList = statusHistoryRepository.findAll();
        assertThat(statusHistoryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(statusHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkChangedAtIsRequired() throws Exception {
        int databaseSizeBeforeTest = statusHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(statusHistorySearchRepository.findAll());
        // set the field null
        statusHistory.setChangedAt(null);

        // Create the StatusHistory, which fails.
        StatusHistoryDTO statusHistoryDTO = statusHistoryMapper.toDto(statusHistory);

        restStatusHistoryMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(statusHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        List<StatusHistory> statusHistoryList = statusHistoryRepository.findAll();
        assertThat(statusHistoryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(statusHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = statusHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(statusHistorySearchRepository.findAll());
        // set the field null
        statusHistory.setCreatedDate(null);

        // Create the StatusHistory, which fails.
        StatusHistoryDTO statusHistoryDTO = statusHistoryMapper.toDto(statusHistory);

        restStatusHistoryMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(statusHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        List<StatusHistory> statusHistoryList = statusHistoryRepository.findAll();
        assertThat(statusHistoryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(statusHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllStatusHistories() throws Exception {
        // Initialize the database
        statusHistoryRepository.saveAndFlush(statusHistory);

        // Get all the statusHistoryList
        restStatusHistoryMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(statusHistory.getId().intValue())))
            .andExpect(jsonPath("$.[*].entityType").value(hasItem(DEFAULT_ENTITY_TYPE.toString())))
            .andExpect(jsonPath("$.[*].previousStatus").value(hasItem(DEFAULT_PREVIOUS_STATUS)))
            .andExpect(jsonPath("$.[*].newStatus").value(hasItem(DEFAULT_NEW_STATUS)))
            .andExpect(jsonPath("$.[*].changedAt").value(hasItem(DEFAULT_CHANGED_AT.toString())))
            .andExpect(jsonPath("$.[*].reason").value(hasItem(DEFAULT_REASON)))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES.toString())))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }

    @Test
    @Transactional
    void getStatusHistory() throws Exception {
        // Initialize the database
        statusHistoryRepository.saveAndFlush(statusHistory);

        // Get the statusHistory
        restStatusHistoryMockMvc
            .perform(get(ENTITY_API_URL_ID, statusHistory.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(statusHistory.getId().intValue()))
            .andExpect(jsonPath("$.entityType").value(DEFAULT_ENTITY_TYPE.toString()))
            .andExpect(jsonPath("$.previousStatus").value(DEFAULT_PREVIOUS_STATUS))
            .andExpect(jsonPath("$.newStatus").value(DEFAULT_NEW_STATUS))
            .andExpect(jsonPath("$.changedAt").value(DEFAULT_CHANGED_AT.toString()))
            .andExpect(jsonPath("$.reason").value(DEFAULT_REASON))
            .andExpect(jsonPath("$.notes").value(DEFAULT_NOTES.toString()))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.modifiedDate").value(DEFAULT_MODIFIED_DATE.toString()));
    }

    @Test
    @Transactional
    void getNonExistingStatusHistory() throws Exception {
        // Get the statusHistory
        restStatusHistoryMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingStatusHistory() throws Exception {
        // Initialize the database
        statusHistoryRepository.saveAndFlush(statusHistory);

        int databaseSizeBeforeUpdate = statusHistoryRepository.findAll().size();
        statusHistorySearchRepository.save(statusHistory);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(statusHistorySearchRepository.findAll());

        // Update the statusHistory
        StatusHistory updatedStatusHistory = statusHistoryRepository.findById(statusHistory.getId()).get();
        // Disconnect from session so that the updates on updatedStatusHistory are not directly saved in db
        em.detach(updatedStatusHistory);
        updatedStatusHistory
            .entityType(UPDATED_ENTITY_TYPE)
            .previousStatus(UPDATED_PREVIOUS_STATUS)
            .newStatus(UPDATED_NEW_STATUS)
            .changedAt(UPDATED_CHANGED_AT)
            .reason(UPDATED_REASON)
            .notes(UPDATED_NOTES)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        StatusHistoryDTO statusHistoryDTO = statusHistoryMapper.toDto(updatedStatusHistory);

        restStatusHistoryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, statusHistoryDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(statusHistoryDTO))
            )
            .andExpect(status().isOk());

        // Validate the StatusHistory in the database
        List<StatusHistory> statusHistoryList = statusHistoryRepository.findAll();
        assertThat(statusHistoryList).hasSize(databaseSizeBeforeUpdate);
        StatusHistory testStatusHistory = statusHistoryList.get(statusHistoryList.size() - 1);
        assertThat(testStatusHistory.getEntityType()).isEqualTo(UPDATED_ENTITY_TYPE);
        assertThat(testStatusHistory.getPreviousStatus()).isEqualTo(UPDATED_PREVIOUS_STATUS);
        assertThat(testStatusHistory.getNewStatus()).isEqualTo(UPDATED_NEW_STATUS);
        assertThat(testStatusHistory.getChangedAt()).isEqualTo(UPDATED_CHANGED_AT);
        assertThat(testStatusHistory.getReason()).isEqualTo(UPDATED_REASON);
        assertThat(testStatusHistory.getNotes()).isEqualTo(UPDATED_NOTES);
        assertThat(testStatusHistory.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testStatusHistory.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(statusHistorySearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<StatusHistory> statusHistorySearchList = IterableUtils.toList(statusHistorySearchRepository.findAll());
                StatusHistory testStatusHistorySearch = statusHistorySearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testStatusHistorySearch.getEntityType()).isEqualTo(UPDATED_ENTITY_TYPE);
                assertThat(testStatusHistorySearch.getPreviousStatus()).isEqualTo(UPDATED_PREVIOUS_STATUS);
                assertThat(testStatusHistorySearch.getNewStatus()).isEqualTo(UPDATED_NEW_STATUS);
                assertThat(testStatusHistorySearch.getChangedAt()).isEqualTo(UPDATED_CHANGED_AT);
                assertThat(testStatusHistorySearch.getReason()).isEqualTo(UPDATED_REASON);
                assertThat(testStatusHistorySearch.getNotes()).isEqualTo(UPDATED_NOTES);
                assertThat(testStatusHistorySearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testStatusHistorySearch.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
            });
    }

    @Test
    @Transactional
    void putNonExistingStatusHistory() throws Exception {
        int databaseSizeBeforeUpdate = statusHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(statusHistorySearchRepository.findAll());
        statusHistory.setId(count.incrementAndGet());

        // Create the StatusHistory
        StatusHistoryDTO statusHistoryDTO = statusHistoryMapper.toDto(statusHistory);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restStatusHistoryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, statusHistoryDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(statusHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the StatusHistory in the database
        List<StatusHistory> statusHistoryList = statusHistoryRepository.findAll();
        assertThat(statusHistoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(statusHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchStatusHistory() throws Exception {
        int databaseSizeBeforeUpdate = statusHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(statusHistorySearchRepository.findAll());
        statusHistory.setId(count.incrementAndGet());

        // Create the StatusHistory
        StatusHistoryDTO statusHistoryDTO = statusHistoryMapper.toDto(statusHistory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStatusHistoryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(statusHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the StatusHistory in the database
        List<StatusHistory> statusHistoryList = statusHistoryRepository.findAll();
        assertThat(statusHistoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(statusHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamStatusHistory() throws Exception {
        int databaseSizeBeforeUpdate = statusHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(statusHistorySearchRepository.findAll());
        statusHistory.setId(count.incrementAndGet());

        // Create the StatusHistory
        StatusHistoryDTO statusHistoryDTO = statusHistoryMapper.toDto(statusHistory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStatusHistoryMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(statusHistoryDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the StatusHistory in the database
        List<StatusHistory> statusHistoryList = statusHistoryRepository.findAll();
        assertThat(statusHistoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(statusHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateStatusHistoryWithPatch() throws Exception {
        // Initialize the database
        statusHistoryRepository.saveAndFlush(statusHistory);

        int databaseSizeBeforeUpdate = statusHistoryRepository.findAll().size();

        // Update the statusHistory using partial update
        StatusHistory partialUpdatedStatusHistory = new StatusHistory();
        partialUpdatedStatusHistory.setId(statusHistory.getId());

        partialUpdatedStatusHistory
            .previousStatus(UPDATED_PREVIOUS_STATUS)
            .newStatus(UPDATED_NEW_STATUS)
            .reason(UPDATED_REASON)
            .notes(UPDATED_NOTES);

        restStatusHistoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedStatusHistory.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedStatusHistory))
            )
            .andExpect(status().isOk());

        // Validate the StatusHistory in the database
        List<StatusHistory> statusHistoryList = statusHistoryRepository.findAll();
        assertThat(statusHistoryList).hasSize(databaseSizeBeforeUpdate);
        StatusHistory testStatusHistory = statusHistoryList.get(statusHistoryList.size() - 1);
        assertThat(testStatusHistory.getEntityType()).isEqualTo(DEFAULT_ENTITY_TYPE);
        assertThat(testStatusHistory.getPreviousStatus()).isEqualTo(UPDATED_PREVIOUS_STATUS);
        assertThat(testStatusHistory.getNewStatus()).isEqualTo(UPDATED_NEW_STATUS);
        assertThat(testStatusHistory.getChangedAt()).isEqualTo(DEFAULT_CHANGED_AT);
        assertThat(testStatusHistory.getReason()).isEqualTo(UPDATED_REASON);
        assertThat(testStatusHistory.getNotes()).isEqualTo(UPDATED_NOTES);
        assertThat(testStatusHistory.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testStatusHistory.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void fullUpdateStatusHistoryWithPatch() throws Exception {
        // Initialize the database
        statusHistoryRepository.saveAndFlush(statusHistory);

        int databaseSizeBeforeUpdate = statusHistoryRepository.findAll().size();

        // Update the statusHistory using partial update
        StatusHistory partialUpdatedStatusHistory = new StatusHistory();
        partialUpdatedStatusHistory.setId(statusHistory.getId());

        partialUpdatedStatusHistory
            .entityType(UPDATED_ENTITY_TYPE)
            .previousStatus(UPDATED_PREVIOUS_STATUS)
            .newStatus(UPDATED_NEW_STATUS)
            .changedAt(UPDATED_CHANGED_AT)
            .reason(UPDATED_REASON)
            .notes(UPDATED_NOTES)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restStatusHistoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedStatusHistory.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedStatusHistory))
            )
            .andExpect(status().isOk());

        // Validate the StatusHistory in the database
        List<StatusHistory> statusHistoryList = statusHistoryRepository.findAll();
        assertThat(statusHistoryList).hasSize(databaseSizeBeforeUpdate);
        StatusHistory testStatusHistory = statusHistoryList.get(statusHistoryList.size() - 1);
        assertThat(testStatusHistory.getEntityType()).isEqualTo(UPDATED_ENTITY_TYPE);
        assertThat(testStatusHistory.getPreviousStatus()).isEqualTo(UPDATED_PREVIOUS_STATUS);
        assertThat(testStatusHistory.getNewStatus()).isEqualTo(UPDATED_NEW_STATUS);
        assertThat(testStatusHistory.getChangedAt()).isEqualTo(UPDATED_CHANGED_AT);
        assertThat(testStatusHistory.getReason()).isEqualTo(UPDATED_REASON);
        assertThat(testStatusHistory.getNotes()).isEqualTo(UPDATED_NOTES);
        assertThat(testStatusHistory.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testStatusHistory.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void patchNonExistingStatusHistory() throws Exception {
        int databaseSizeBeforeUpdate = statusHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(statusHistorySearchRepository.findAll());
        statusHistory.setId(count.incrementAndGet());

        // Create the StatusHistory
        StatusHistoryDTO statusHistoryDTO = statusHistoryMapper.toDto(statusHistory);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restStatusHistoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, statusHistoryDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(statusHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the StatusHistory in the database
        List<StatusHistory> statusHistoryList = statusHistoryRepository.findAll();
        assertThat(statusHistoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(statusHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchStatusHistory() throws Exception {
        int databaseSizeBeforeUpdate = statusHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(statusHistorySearchRepository.findAll());
        statusHistory.setId(count.incrementAndGet());

        // Create the StatusHistory
        StatusHistoryDTO statusHistoryDTO = statusHistoryMapper.toDto(statusHistory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStatusHistoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(statusHistoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the StatusHistory in the database
        List<StatusHistory> statusHistoryList = statusHistoryRepository.findAll();
        assertThat(statusHistoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(statusHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamStatusHistory() throws Exception {
        int databaseSizeBeforeUpdate = statusHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(statusHistorySearchRepository.findAll());
        statusHistory.setId(count.incrementAndGet());

        // Create the StatusHistory
        StatusHistoryDTO statusHistoryDTO = statusHistoryMapper.toDto(statusHistory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStatusHistoryMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(statusHistoryDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the StatusHistory in the database
        List<StatusHistory> statusHistoryList = statusHistoryRepository.findAll();
        assertThat(statusHistoryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(statusHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteStatusHistory() throws Exception {
        // Initialize the database
        statusHistoryRepository.saveAndFlush(statusHistory);
        statusHistoryRepository.save(statusHistory);
        statusHistorySearchRepository.save(statusHistory);

        int databaseSizeBeforeDelete = statusHistoryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(statusHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the statusHistory
        restStatusHistoryMockMvc
            .perform(delete(ENTITY_API_URL_ID, statusHistory.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<StatusHistory> statusHistoryList = statusHistoryRepository.findAll();
        assertThat(statusHistoryList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(statusHistorySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchStatusHistory() throws Exception {
        // Initialize the database
        statusHistory = statusHistoryRepository.saveAndFlush(statusHistory);
        statusHistorySearchRepository.save(statusHistory);

        // Search the statusHistory
        restStatusHistoryMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + statusHistory.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(statusHistory.getId().intValue())))
            .andExpect(jsonPath("$.[*].entityType").value(hasItem(DEFAULT_ENTITY_TYPE.toString())))
            .andExpect(jsonPath("$.[*].previousStatus").value(hasItem(DEFAULT_PREVIOUS_STATUS)))
            .andExpect(jsonPath("$.[*].newStatus").value(hasItem(DEFAULT_NEW_STATUS)))
            .andExpect(jsonPath("$.[*].changedAt").value(hasItem(DEFAULT_CHANGED_AT.toString())))
            .andExpect(jsonPath("$.[*].reason").value(hasItem(DEFAULT_REASON)))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES.toString())))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }
}
