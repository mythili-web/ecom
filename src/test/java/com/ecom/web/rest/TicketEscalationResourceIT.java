package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.TicketEscalation;
import com.ecom.domain.User;
import com.ecom.domain.enumeration.EscalationReason;
import com.ecom.domain.enumeration.TicketPriority;
import com.ecom.repository.TicketEscalationRepository;
import com.ecom.repository.search.TicketEscalationSearchRepository;
import com.ecom.service.dto.TicketEscalationDTO;
import com.ecom.service.mapper.TicketEscalationMapper;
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
 * Integration tests for the {@link TicketEscalationResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class TicketEscalationResourceIT {

    private static final EscalationReason DEFAULT_ESCALATION_REASON = EscalationReason.TECHNICAL_COMPLEXITY;
    private static final EscalationReason UPDATED_ESCALATION_REASON = EscalationReason.CUSTOMER_VIP;

    private static final Integer DEFAULT_ESCALATION_LEVEL = 1;
    private static final Integer UPDATED_ESCALATION_LEVEL = 2;

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final TicketPriority DEFAULT_PRIORITY = TicketPriority.LOW;
    private static final TicketPriority UPDATED_PRIORITY = TicketPriority.MEDIUM;

    private static final Instant DEFAULT_ESCALATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_ESCALATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_ACKNOWLEDGED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_ACKNOWLEDGED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_RESOLVED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_RESOLVED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_NOTES = "AAAAAAAAAA";
    private static final String UPDATED_NOTES = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final String ENTITY_API_URL = "/api/ticket-escalations";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/ticket-escalations";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private TicketEscalationRepository ticketEscalationRepository;

    @Autowired
    private TicketEscalationMapper ticketEscalationMapper;

    @Autowired
    private TicketEscalationSearchRepository ticketEscalationSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restTicketEscalationMockMvc;

    private TicketEscalation ticketEscalation;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static TicketEscalation createEntity(EntityManager em) {
        TicketEscalation ticketEscalation = new TicketEscalation()
            .escalationReason(DEFAULT_ESCALATION_REASON)
            .escalationLevel(DEFAULT_ESCALATION_LEVEL)
            .description(DEFAULT_DESCRIPTION)
            .priority(DEFAULT_PRIORITY)
            .escalatedDate(DEFAULT_ESCALATED_DATE)
            .acknowledgedDate(DEFAULT_ACKNOWLEDGED_DATE)
            .resolvedDate(DEFAULT_RESOLVED_DATE)
            .notes(DEFAULT_NOTES)
            .isActive(DEFAULT_IS_ACTIVE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        ticketEscalation.setCreatedBy(user);
        return ticketEscalation;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static TicketEscalation createUpdatedEntity(EntityManager em) {
        TicketEscalation ticketEscalation = new TicketEscalation()
            .escalationReason(UPDATED_ESCALATION_REASON)
            .escalationLevel(UPDATED_ESCALATION_LEVEL)
            .description(UPDATED_DESCRIPTION)
            .priority(UPDATED_PRIORITY)
            .escalatedDate(UPDATED_ESCALATED_DATE)
            .acknowledgedDate(UPDATED_ACKNOWLEDGED_DATE)
            .resolvedDate(UPDATED_RESOLVED_DATE)
            .notes(UPDATED_NOTES)
            .isActive(UPDATED_IS_ACTIVE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        ticketEscalation.setCreatedBy(user);
        return ticketEscalation;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        ticketEscalationSearchRepository.deleteAll();
        assertThat(ticketEscalationSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        ticketEscalation = createEntity(em);
    }

    @Test
    @Transactional
    void createTicketEscalation() throws Exception {
        int databaseSizeBeforeCreate = ticketEscalationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketEscalationSearchRepository.findAll());
        // Create the TicketEscalation
        TicketEscalationDTO ticketEscalationDTO = ticketEscalationMapper.toDto(ticketEscalation);
        restTicketEscalationMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(ticketEscalationDTO))
            )
            .andExpect(status().isCreated());

        // Validate the TicketEscalation in the database
        List<TicketEscalation> ticketEscalationList = ticketEscalationRepository.findAll();
        assertThat(ticketEscalationList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketEscalationSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        TicketEscalation testTicketEscalation = ticketEscalationList.get(ticketEscalationList.size() - 1);
        assertThat(testTicketEscalation.getEscalationReason()).isEqualTo(DEFAULT_ESCALATION_REASON);
        assertThat(testTicketEscalation.getEscalationLevel()).isEqualTo(DEFAULT_ESCALATION_LEVEL);
        assertThat(testTicketEscalation.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testTicketEscalation.getPriority()).isEqualTo(DEFAULT_PRIORITY);
        assertThat(testTicketEscalation.getEscalatedDate()).isEqualTo(DEFAULT_ESCALATED_DATE);
        assertThat(testTicketEscalation.getAcknowledgedDate()).isEqualTo(DEFAULT_ACKNOWLEDGED_DATE);
        assertThat(testTicketEscalation.getResolvedDate()).isEqualTo(DEFAULT_RESOLVED_DATE);
        assertThat(testTicketEscalation.getNotes()).isEqualTo(DEFAULT_NOTES);
        assertThat(testTicketEscalation.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
    }

    @Test
    @Transactional
    void createTicketEscalationWithExistingId() throws Exception {
        // Create the TicketEscalation with an existing ID
        ticketEscalation.setId(1L);
        TicketEscalationDTO ticketEscalationDTO = ticketEscalationMapper.toDto(ticketEscalation);

        int databaseSizeBeforeCreate = ticketEscalationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketEscalationSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restTicketEscalationMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(ticketEscalationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TicketEscalation in the database
        List<TicketEscalation> ticketEscalationList = ticketEscalationRepository.findAll();
        assertThat(ticketEscalationList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketEscalationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkEscalationReasonIsRequired() throws Exception {
        int databaseSizeBeforeTest = ticketEscalationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketEscalationSearchRepository.findAll());
        // set the field null
        ticketEscalation.setEscalationReason(null);

        // Create the TicketEscalation, which fails.
        TicketEscalationDTO ticketEscalationDTO = ticketEscalationMapper.toDto(ticketEscalation);

        restTicketEscalationMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(ticketEscalationDTO))
            )
            .andExpect(status().isBadRequest());

        List<TicketEscalation> ticketEscalationList = ticketEscalationRepository.findAll();
        assertThat(ticketEscalationList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketEscalationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkPriorityIsRequired() throws Exception {
        int databaseSizeBeforeTest = ticketEscalationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketEscalationSearchRepository.findAll());
        // set the field null
        ticketEscalation.setPriority(null);

        // Create the TicketEscalation, which fails.
        TicketEscalationDTO ticketEscalationDTO = ticketEscalationMapper.toDto(ticketEscalation);

        restTicketEscalationMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(ticketEscalationDTO))
            )
            .andExpect(status().isBadRequest());

        List<TicketEscalation> ticketEscalationList = ticketEscalationRepository.findAll();
        assertThat(ticketEscalationList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketEscalationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkEscalatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = ticketEscalationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketEscalationSearchRepository.findAll());
        // set the field null
        ticketEscalation.setEscalatedDate(null);

        // Create the TicketEscalation, which fails.
        TicketEscalationDTO ticketEscalationDTO = ticketEscalationMapper.toDto(ticketEscalation);

        restTicketEscalationMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(ticketEscalationDTO))
            )
            .andExpect(status().isBadRequest());

        List<TicketEscalation> ticketEscalationList = ticketEscalationRepository.findAll();
        assertThat(ticketEscalationList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketEscalationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = ticketEscalationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketEscalationSearchRepository.findAll());
        // set the field null
        ticketEscalation.setIsActive(null);

        // Create the TicketEscalation, which fails.
        TicketEscalationDTO ticketEscalationDTO = ticketEscalationMapper.toDto(ticketEscalation);

        restTicketEscalationMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(ticketEscalationDTO))
            )
            .andExpect(status().isBadRequest());

        List<TicketEscalation> ticketEscalationList = ticketEscalationRepository.findAll();
        assertThat(ticketEscalationList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketEscalationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllTicketEscalations() throws Exception {
        // Initialize the database
        ticketEscalationRepository.saveAndFlush(ticketEscalation);

        // Get all the ticketEscalationList
        restTicketEscalationMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(ticketEscalation.getId().intValue())))
            .andExpect(jsonPath("$.[*].escalationReason").value(hasItem(DEFAULT_ESCALATION_REASON.toString())))
            .andExpect(jsonPath("$.[*].escalationLevel").value(hasItem(DEFAULT_ESCALATION_LEVEL)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].priority").value(hasItem(DEFAULT_PRIORITY.toString())))
            .andExpect(jsonPath("$.[*].escalatedDate").value(hasItem(DEFAULT_ESCALATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].acknowledgedDate").value(hasItem(DEFAULT_ACKNOWLEDGED_DATE.toString())))
            .andExpect(jsonPath("$.[*].resolvedDate").value(hasItem(DEFAULT_RESOLVED_DATE.toString())))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())));
    }

    @Test
    @Transactional
    void getTicketEscalation() throws Exception {
        // Initialize the database
        ticketEscalationRepository.saveAndFlush(ticketEscalation);

        // Get the ticketEscalation
        restTicketEscalationMockMvc
            .perform(get(ENTITY_API_URL_ID, ticketEscalation.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(ticketEscalation.getId().intValue()))
            .andExpect(jsonPath("$.escalationReason").value(DEFAULT_ESCALATION_REASON.toString()))
            .andExpect(jsonPath("$.escalationLevel").value(DEFAULT_ESCALATION_LEVEL))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.priority").value(DEFAULT_PRIORITY.toString()))
            .andExpect(jsonPath("$.escalatedDate").value(DEFAULT_ESCALATED_DATE.toString()))
            .andExpect(jsonPath("$.acknowledgedDate").value(DEFAULT_ACKNOWLEDGED_DATE.toString()))
            .andExpect(jsonPath("$.resolvedDate").value(DEFAULT_RESOLVED_DATE.toString()))
            .andExpect(jsonPath("$.notes").value(DEFAULT_NOTES))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()));
    }

    @Test
    @Transactional
    void getNonExistingTicketEscalation() throws Exception {
        // Get the ticketEscalation
        restTicketEscalationMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingTicketEscalation() throws Exception {
        // Initialize the database
        ticketEscalationRepository.saveAndFlush(ticketEscalation);

        int databaseSizeBeforeUpdate = ticketEscalationRepository.findAll().size();
        ticketEscalationSearchRepository.save(ticketEscalation);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketEscalationSearchRepository.findAll());

        // Update the ticketEscalation
        TicketEscalation updatedTicketEscalation = ticketEscalationRepository.findById(ticketEscalation.getId()).get();
        // Disconnect from session so that the updates on updatedTicketEscalation are not directly saved in db
        em.detach(updatedTicketEscalation);
        updatedTicketEscalation
            .escalationReason(UPDATED_ESCALATION_REASON)
            .escalationLevel(UPDATED_ESCALATION_LEVEL)
            .description(UPDATED_DESCRIPTION)
            .priority(UPDATED_PRIORITY)
            .escalatedDate(UPDATED_ESCALATED_DATE)
            .acknowledgedDate(UPDATED_ACKNOWLEDGED_DATE)
            .resolvedDate(UPDATED_RESOLVED_DATE)
            .notes(UPDATED_NOTES)
            .isActive(UPDATED_IS_ACTIVE);
        TicketEscalationDTO ticketEscalationDTO = ticketEscalationMapper.toDto(updatedTicketEscalation);

        restTicketEscalationMockMvc
            .perform(
                put(ENTITY_API_URL_ID, ticketEscalationDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(ticketEscalationDTO))
            )
            .andExpect(status().isOk());

        // Validate the TicketEscalation in the database
        List<TicketEscalation> ticketEscalationList = ticketEscalationRepository.findAll();
        assertThat(ticketEscalationList).hasSize(databaseSizeBeforeUpdate);
        TicketEscalation testTicketEscalation = ticketEscalationList.get(ticketEscalationList.size() - 1);
        assertThat(testTicketEscalation.getEscalationReason()).isEqualTo(UPDATED_ESCALATION_REASON);
        assertThat(testTicketEscalation.getEscalationLevel()).isEqualTo(UPDATED_ESCALATION_LEVEL);
        assertThat(testTicketEscalation.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testTicketEscalation.getPriority()).isEqualTo(UPDATED_PRIORITY);
        assertThat(testTicketEscalation.getEscalatedDate()).isEqualTo(UPDATED_ESCALATED_DATE);
        assertThat(testTicketEscalation.getAcknowledgedDate()).isEqualTo(UPDATED_ACKNOWLEDGED_DATE);
        assertThat(testTicketEscalation.getResolvedDate()).isEqualTo(UPDATED_RESOLVED_DATE);
        assertThat(testTicketEscalation.getNotes()).isEqualTo(UPDATED_NOTES);
        assertThat(testTicketEscalation.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketEscalationSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<TicketEscalation> ticketEscalationSearchList = IterableUtils.toList(ticketEscalationSearchRepository.findAll());
                TicketEscalation testTicketEscalationSearch = ticketEscalationSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testTicketEscalationSearch.getEscalationReason()).isEqualTo(UPDATED_ESCALATION_REASON);
                assertThat(testTicketEscalationSearch.getEscalationLevel()).isEqualTo(UPDATED_ESCALATION_LEVEL);
                assertThat(testTicketEscalationSearch.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
                assertThat(testTicketEscalationSearch.getPriority()).isEqualTo(UPDATED_PRIORITY);
                assertThat(testTicketEscalationSearch.getEscalatedDate()).isEqualTo(UPDATED_ESCALATED_DATE);
                assertThat(testTicketEscalationSearch.getAcknowledgedDate()).isEqualTo(UPDATED_ACKNOWLEDGED_DATE);
                assertThat(testTicketEscalationSearch.getResolvedDate()).isEqualTo(UPDATED_RESOLVED_DATE);
                assertThat(testTicketEscalationSearch.getNotes()).isEqualTo(UPDATED_NOTES);
                assertThat(testTicketEscalationSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
            });
    }

    @Test
    @Transactional
    void putNonExistingTicketEscalation() throws Exception {
        int databaseSizeBeforeUpdate = ticketEscalationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketEscalationSearchRepository.findAll());
        ticketEscalation.setId(count.incrementAndGet());

        // Create the TicketEscalation
        TicketEscalationDTO ticketEscalationDTO = ticketEscalationMapper.toDto(ticketEscalation);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTicketEscalationMockMvc
            .perform(
                put(ENTITY_API_URL_ID, ticketEscalationDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(ticketEscalationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TicketEscalation in the database
        List<TicketEscalation> ticketEscalationList = ticketEscalationRepository.findAll();
        assertThat(ticketEscalationList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketEscalationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchTicketEscalation() throws Exception {
        int databaseSizeBeforeUpdate = ticketEscalationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketEscalationSearchRepository.findAll());
        ticketEscalation.setId(count.incrementAndGet());

        // Create the TicketEscalation
        TicketEscalationDTO ticketEscalationDTO = ticketEscalationMapper.toDto(ticketEscalation);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTicketEscalationMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(ticketEscalationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TicketEscalation in the database
        List<TicketEscalation> ticketEscalationList = ticketEscalationRepository.findAll();
        assertThat(ticketEscalationList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketEscalationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamTicketEscalation() throws Exception {
        int databaseSizeBeforeUpdate = ticketEscalationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketEscalationSearchRepository.findAll());
        ticketEscalation.setId(count.incrementAndGet());

        // Create the TicketEscalation
        TicketEscalationDTO ticketEscalationDTO = ticketEscalationMapper.toDto(ticketEscalation);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTicketEscalationMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(ticketEscalationDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the TicketEscalation in the database
        List<TicketEscalation> ticketEscalationList = ticketEscalationRepository.findAll();
        assertThat(ticketEscalationList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketEscalationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateTicketEscalationWithPatch() throws Exception {
        // Initialize the database
        ticketEscalationRepository.saveAndFlush(ticketEscalation);

        int databaseSizeBeforeUpdate = ticketEscalationRepository.findAll().size();

        // Update the ticketEscalation using partial update
        TicketEscalation partialUpdatedTicketEscalation = new TicketEscalation();
        partialUpdatedTicketEscalation.setId(ticketEscalation.getId());

        partialUpdatedTicketEscalation
            .escalationLevel(UPDATED_ESCALATION_LEVEL)
            .priority(UPDATED_PRIORITY)
            .escalatedDate(UPDATED_ESCALATED_DATE)
            .resolvedDate(UPDATED_RESOLVED_DATE)
            .isActive(UPDATED_IS_ACTIVE);

        restTicketEscalationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTicketEscalation.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedTicketEscalation))
            )
            .andExpect(status().isOk());

        // Validate the TicketEscalation in the database
        List<TicketEscalation> ticketEscalationList = ticketEscalationRepository.findAll();
        assertThat(ticketEscalationList).hasSize(databaseSizeBeforeUpdate);
        TicketEscalation testTicketEscalation = ticketEscalationList.get(ticketEscalationList.size() - 1);
        assertThat(testTicketEscalation.getEscalationReason()).isEqualTo(DEFAULT_ESCALATION_REASON);
        assertThat(testTicketEscalation.getEscalationLevel()).isEqualTo(UPDATED_ESCALATION_LEVEL);
        assertThat(testTicketEscalation.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testTicketEscalation.getPriority()).isEqualTo(UPDATED_PRIORITY);
        assertThat(testTicketEscalation.getEscalatedDate()).isEqualTo(UPDATED_ESCALATED_DATE);
        assertThat(testTicketEscalation.getAcknowledgedDate()).isEqualTo(DEFAULT_ACKNOWLEDGED_DATE);
        assertThat(testTicketEscalation.getResolvedDate()).isEqualTo(UPDATED_RESOLVED_DATE);
        assertThat(testTicketEscalation.getNotes()).isEqualTo(DEFAULT_NOTES);
        assertThat(testTicketEscalation.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void fullUpdateTicketEscalationWithPatch() throws Exception {
        // Initialize the database
        ticketEscalationRepository.saveAndFlush(ticketEscalation);

        int databaseSizeBeforeUpdate = ticketEscalationRepository.findAll().size();

        // Update the ticketEscalation using partial update
        TicketEscalation partialUpdatedTicketEscalation = new TicketEscalation();
        partialUpdatedTicketEscalation.setId(ticketEscalation.getId());

        partialUpdatedTicketEscalation
            .escalationReason(UPDATED_ESCALATION_REASON)
            .escalationLevel(UPDATED_ESCALATION_LEVEL)
            .description(UPDATED_DESCRIPTION)
            .priority(UPDATED_PRIORITY)
            .escalatedDate(UPDATED_ESCALATED_DATE)
            .acknowledgedDate(UPDATED_ACKNOWLEDGED_DATE)
            .resolvedDate(UPDATED_RESOLVED_DATE)
            .notes(UPDATED_NOTES)
            .isActive(UPDATED_IS_ACTIVE);

        restTicketEscalationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTicketEscalation.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedTicketEscalation))
            )
            .andExpect(status().isOk());

        // Validate the TicketEscalation in the database
        List<TicketEscalation> ticketEscalationList = ticketEscalationRepository.findAll();
        assertThat(ticketEscalationList).hasSize(databaseSizeBeforeUpdate);
        TicketEscalation testTicketEscalation = ticketEscalationList.get(ticketEscalationList.size() - 1);
        assertThat(testTicketEscalation.getEscalationReason()).isEqualTo(UPDATED_ESCALATION_REASON);
        assertThat(testTicketEscalation.getEscalationLevel()).isEqualTo(UPDATED_ESCALATION_LEVEL);
        assertThat(testTicketEscalation.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testTicketEscalation.getPriority()).isEqualTo(UPDATED_PRIORITY);
        assertThat(testTicketEscalation.getEscalatedDate()).isEqualTo(UPDATED_ESCALATED_DATE);
        assertThat(testTicketEscalation.getAcknowledgedDate()).isEqualTo(UPDATED_ACKNOWLEDGED_DATE);
        assertThat(testTicketEscalation.getResolvedDate()).isEqualTo(UPDATED_RESOLVED_DATE);
        assertThat(testTicketEscalation.getNotes()).isEqualTo(UPDATED_NOTES);
        assertThat(testTicketEscalation.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void patchNonExistingTicketEscalation() throws Exception {
        int databaseSizeBeforeUpdate = ticketEscalationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketEscalationSearchRepository.findAll());
        ticketEscalation.setId(count.incrementAndGet());

        // Create the TicketEscalation
        TicketEscalationDTO ticketEscalationDTO = ticketEscalationMapper.toDto(ticketEscalation);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTicketEscalationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, ticketEscalationDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(ticketEscalationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TicketEscalation in the database
        List<TicketEscalation> ticketEscalationList = ticketEscalationRepository.findAll();
        assertThat(ticketEscalationList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketEscalationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchTicketEscalation() throws Exception {
        int databaseSizeBeforeUpdate = ticketEscalationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketEscalationSearchRepository.findAll());
        ticketEscalation.setId(count.incrementAndGet());

        // Create the TicketEscalation
        TicketEscalationDTO ticketEscalationDTO = ticketEscalationMapper.toDto(ticketEscalation);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTicketEscalationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(ticketEscalationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TicketEscalation in the database
        List<TicketEscalation> ticketEscalationList = ticketEscalationRepository.findAll();
        assertThat(ticketEscalationList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketEscalationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamTicketEscalation() throws Exception {
        int databaseSizeBeforeUpdate = ticketEscalationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketEscalationSearchRepository.findAll());
        ticketEscalation.setId(count.incrementAndGet());

        // Create the TicketEscalation
        TicketEscalationDTO ticketEscalationDTO = ticketEscalationMapper.toDto(ticketEscalation);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTicketEscalationMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(ticketEscalationDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the TicketEscalation in the database
        List<TicketEscalation> ticketEscalationList = ticketEscalationRepository.findAll();
        assertThat(ticketEscalationList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketEscalationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteTicketEscalation() throws Exception {
        // Initialize the database
        ticketEscalationRepository.saveAndFlush(ticketEscalation);
        ticketEscalationRepository.save(ticketEscalation);
        ticketEscalationSearchRepository.save(ticketEscalation);

        int databaseSizeBeforeDelete = ticketEscalationRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketEscalationSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the ticketEscalation
        restTicketEscalationMockMvc
            .perform(delete(ENTITY_API_URL_ID, ticketEscalation.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<TicketEscalation> ticketEscalationList = ticketEscalationRepository.findAll();
        assertThat(ticketEscalationList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketEscalationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchTicketEscalation() throws Exception {
        // Initialize the database
        ticketEscalation = ticketEscalationRepository.saveAndFlush(ticketEscalation);
        ticketEscalationSearchRepository.save(ticketEscalation);

        // Search the ticketEscalation
        restTicketEscalationMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + ticketEscalation.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(ticketEscalation.getId().intValue())))
            .andExpect(jsonPath("$.[*].escalationReason").value(hasItem(DEFAULT_ESCALATION_REASON.toString())))
            .andExpect(jsonPath("$.[*].escalationLevel").value(hasItem(DEFAULT_ESCALATION_LEVEL)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].priority").value(hasItem(DEFAULT_PRIORITY.toString())))
            .andExpect(jsonPath("$.[*].escalatedDate").value(hasItem(DEFAULT_ESCALATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].acknowledgedDate").value(hasItem(DEFAULT_ACKNOWLEDGED_DATE.toString())))
            .andExpect(jsonPath("$.[*].resolvedDate").value(hasItem(DEFAULT_RESOLVED_DATE.toString())))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())));
    }
}
