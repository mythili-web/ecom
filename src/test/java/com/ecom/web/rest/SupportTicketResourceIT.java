package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.Order;
import com.ecom.domain.Product;
import com.ecom.domain.SupportAgent;
import com.ecom.domain.SupportTeam;
import com.ecom.domain.SupportTicket;
import com.ecom.domain.TicketEscalation;
import com.ecom.domain.TicketMessage;
import com.ecom.domain.User;
import com.ecom.domain.UserProfile;
import com.ecom.domain.enumeration.SupportCategory;
import com.ecom.domain.enumeration.TicketPriority;
import com.ecom.domain.enumeration.TicketSource;
import com.ecom.domain.enumeration.TicketStatus;
import com.ecom.repository.SupportTicketRepository;
import com.ecom.repository.search.SupportTicketSearchRepository;
import com.ecom.service.criteria.SupportTicketCriteria;
import com.ecom.service.dto.SupportTicketDTO;
import com.ecom.service.mapper.SupportTicketMapper;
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
 * Integration tests for the {@link SupportTicketResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class SupportTicketResourceIT {

    private static final String DEFAULT_TICKET_NUMBER = "AAAAAAAAAA";
    private static final String UPDATED_TICKET_NUMBER = "BBBBBBBBBB";

    private static final String DEFAULT_SUBJECT = "AAAAAAAAAA";
    private static final String UPDATED_SUBJECT = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final TicketPriority DEFAULT_PRIORITY = TicketPriority.LOW;
    private static final TicketPriority UPDATED_PRIORITY = TicketPriority.MEDIUM;

    private static final TicketStatus DEFAULT_STATUS = TicketStatus.OPEN;
    private static final TicketStatus UPDATED_STATUS = TicketStatus.IN_PROGRESS;

    private static final SupportCategory DEFAULT_CATEGORY = SupportCategory.PRODUCT_INQUIRY;
    private static final SupportCategory UPDATED_CATEGORY = SupportCategory.ORDER_ISSUE;

    private static final String DEFAULT_SUB_CATEGORY = "AAAAAAAAAA";
    private static final String UPDATED_SUB_CATEGORY = "BBBBBBBBBB";

    private static final TicketSource DEFAULT_SOURCE = TicketSource.EMAIL;
    private static final TicketSource UPDATED_SOURCE = TicketSource.PHONE;

    private static final Instant DEFAULT_ESTIMATED_RESOLUTION_TIME = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_ESTIMATED_RESOLUTION_TIME = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_ACTUAL_RESOLUTION_TIME = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_ACTUAL_RESOLUTION_TIME = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Integer DEFAULT_CUSTOMER_SATISFACTION_RATING = 1;
    private static final Integer UPDATED_CUSTOMER_SATISFACTION_RATING = 2;
    private static final Integer SMALLER_CUSTOMER_SATISFACTION_RATING = 1 - 1;

    private static final String DEFAULT_CUSTOMER_FEEDBACK = "AAAAAAAAAA";
    private static final String UPDATED_CUSTOMER_FEEDBACK = "BBBBBBBBBB";

    private static final String DEFAULT_INTERNAL_NOTES = "AAAAAAAAAA";
    private static final String UPDATED_INTERNAL_NOTES = "BBBBBBBBBB";

    private static final String DEFAULT_TAGS = "AAAAAAAAAA";
    private static final String UPDATED_TAGS = "BBBBBBBBBB";

    private static final String DEFAULT_ATTACHMENTS = "AAAAAAAAAA";
    private static final String UPDATED_ATTACHMENTS = "BBBBBBBBBB";

    private static final Integer DEFAULT_ESCALATION_LEVEL = 1;
    private static final Integer UPDATED_ESCALATION_LEVEL = 2;
    private static final Integer SMALLER_ESCALATION_LEVEL = 1 - 1;

    private static final Boolean DEFAULT_IS_ESCALATED = false;
    private static final Boolean UPDATED_IS_ESCALATED = true;

    private static final Instant DEFAULT_LAST_ACTIVITY = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_LAST_ACTIVITY = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_UPDATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_UPDATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_RESOLVED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_RESOLVED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_CLOSED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CLOSED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final Long DEFAULT_GEO_LOCATION_ID = 1L;
    private static final Long UPDATED_GEO_LOCATION_ID = 2L;
    private static final Long SMALLER_GEO_LOCATION_ID = 1L - 1L;

    private static final String ENTITY_API_URL = "/api/support-tickets";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/support-tickets";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private SupportTicketRepository supportTicketRepository;

    @Autowired
    private SupportTicketMapper supportTicketMapper;

    @Autowired
    private SupportTicketSearchRepository supportTicketSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restSupportTicketMockMvc;

    private SupportTicket supportTicket;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SupportTicket createEntity(EntityManager em) {
        SupportTicket supportTicket = new SupportTicket()
            .ticketNumber(DEFAULT_TICKET_NUMBER)
            .subject(DEFAULT_SUBJECT)
            .description(DEFAULT_DESCRIPTION)
            .priority(DEFAULT_PRIORITY)
            .status(DEFAULT_STATUS)
            .category(DEFAULT_CATEGORY)
            .subCategory(DEFAULT_SUB_CATEGORY)
            .source(DEFAULT_SOURCE)
            .estimatedResolutionTime(DEFAULT_ESTIMATED_RESOLUTION_TIME)
            .actualResolutionTime(DEFAULT_ACTUAL_RESOLUTION_TIME)
            .customerSatisfactionRating(DEFAULT_CUSTOMER_SATISFACTION_RATING)
            .customerFeedback(DEFAULT_CUSTOMER_FEEDBACK)
            .internalNotes(DEFAULT_INTERNAL_NOTES)
            .tags(DEFAULT_TAGS)
            .attachments(DEFAULT_ATTACHMENTS)
            .escalationLevel(DEFAULT_ESCALATION_LEVEL)
            .isEscalated(DEFAULT_IS_ESCALATED)
            .lastActivity(DEFAULT_LAST_ACTIVITY)
            .createdDate(DEFAULT_CREATED_DATE)
            .updatedDate(DEFAULT_UPDATED_DATE)
            .resolvedDate(DEFAULT_RESOLVED_DATE)
            .closedDate(DEFAULT_CLOSED_DATE)
            .isActive(DEFAULT_IS_ACTIVE)
            .geoLocationId(DEFAULT_GEO_LOCATION_ID);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        supportTicket.setCreatedBy(user);
        return supportTicket;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SupportTicket createUpdatedEntity(EntityManager em) {
        SupportTicket supportTicket = new SupportTicket()
            .ticketNumber(UPDATED_TICKET_NUMBER)
            .subject(UPDATED_SUBJECT)
            .description(UPDATED_DESCRIPTION)
            .priority(UPDATED_PRIORITY)
            .status(UPDATED_STATUS)
            .category(UPDATED_CATEGORY)
            .subCategory(UPDATED_SUB_CATEGORY)
            .source(UPDATED_SOURCE)
            .estimatedResolutionTime(UPDATED_ESTIMATED_RESOLUTION_TIME)
            .actualResolutionTime(UPDATED_ACTUAL_RESOLUTION_TIME)
            .customerSatisfactionRating(UPDATED_CUSTOMER_SATISFACTION_RATING)
            .customerFeedback(UPDATED_CUSTOMER_FEEDBACK)
            .internalNotes(UPDATED_INTERNAL_NOTES)
            .tags(UPDATED_TAGS)
            .attachments(UPDATED_ATTACHMENTS)
            .escalationLevel(UPDATED_ESCALATION_LEVEL)
            .isEscalated(UPDATED_IS_ESCALATED)
            .lastActivity(UPDATED_LAST_ACTIVITY)
            .createdDate(UPDATED_CREATED_DATE)
            .updatedDate(UPDATED_UPDATED_DATE)
            .resolvedDate(UPDATED_RESOLVED_DATE)
            .closedDate(UPDATED_CLOSED_DATE)
            .isActive(UPDATED_IS_ACTIVE)
            .geoLocationId(UPDATED_GEO_LOCATION_ID);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        supportTicket.setCreatedBy(user);
        return supportTicket;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        supportTicketSearchRepository.deleteAll();
        assertThat(supportTicketSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        supportTicket = createEntity(em);
    }

    @Test
    @Transactional
    void createSupportTicket() throws Exception {
        int databaseSizeBeforeCreate = supportTicketRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        // Create the SupportTicket
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(supportTicket);
        restSupportTicketMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportTicketDTO))
            )
            .andExpect(status().isCreated());

        // Validate the SupportTicket in the database
        List<SupportTicket> supportTicketList = supportTicketRepository.findAll();
        assertThat(supportTicketList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        SupportTicket testSupportTicket = supportTicketList.get(supportTicketList.size() - 1);
        assertThat(testSupportTicket.getTicketNumber()).isEqualTo(DEFAULT_TICKET_NUMBER);
        assertThat(testSupportTicket.getSubject()).isEqualTo(DEFAULT_SUBJECT);
        assertThat(testSupportTicket.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testSupportTicket.getPriority()).isEqualTo(DEFAULT_PRIORITY);
        assertThat(testSupportTicket.getStatus()).isEqualTo(DEFAULT_STATUS);
        assertThat(testSupportTicket.getCategory()).isEqualTo(DEFAULT_CATEGORY);
        assertThat(testSupportTicket.getSubCategory()).isEqualTo(DEFAULT_SUB_CATEGORY);
        assertThat(testSupportTicket.getSource()).isEqualTo(DEFAULT_SOURCE);
        assertThat(testSupportTicket.getEstimatedResolutionTime()).isEqualTo(DEFAULT_ESTIMATED_RESOLUTION_TIME);
        assertThat(testSupportTicket.getActualResolutionTime()).isEqualTo(DEFAULT_ACTUAL_RESOLUTION_TIME);
        assertThat(testSupportTicket.getCustomerSatisfactionRating()).isEqualTo(DEFAULT_CUSTOMER_SATISFACTION_RATING);
        assertThat(testSupportTicket.getCustomerFeedback()).isEqualTo(DEFAULT_CUSTOMER_FEEDBACK);
        assertThat(testSupportTicket.getInternalNotes()).isEqualTo(DEFAULT_INTERNAL_NOTES);
        assertThat(testSupportTicket.getTags()).isEqualTo(DEFAULT_TAGS);
        assertThat(testSupportTicket.getAttachments()).isEqualTo(DEFAULT_ATTACHMENTS);
        assertThat(testSupportTicket.getEscalationLevel()).isEqualTo(DEFAULT_ESCALATION_LEVEL);
        assertThat(testSupportTicket.getIsEscalated()).isEqualTo(DEFAULT_IS_ESCALATED);
        assertThat(testSupportTicket.getLastActivity()).isEqualTo(DEFAULT_LAST_ACTIVITY);
        assertThat(testSupportTicket.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testSupportTicket.getUpdatedDate()).isEqualTo(DEFAULT_UPDATED_DATE);
        assertThat(testSupportTicket.getResolvedDate()).isEqualTo(DEFAULT_RESOLVED_DATE);
        assertThat(testSupportTicket.getClosedDate()).isEqualTo(DEFAULT_CLOSED_DATE);
        assertThat(testSupportTicket.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testSupportTicket.getGeoLocationId()).isEqualTo(DEFAULT_GEO_LOCATION_ID);
    }

    @Test
    @Transactional
    void createSupportTicketWithExistingId() throws Exception {
        // Create the SupportTicket with an existing ID
        supportTicket.setId(1L);
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(supportTicket);

        int databaseSizeBeforeCreate = supportTicketRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restSupportTicketMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportTicketDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SupportTicket in the database
        List<SupportTicket> supportTicketList = supportTicketRepository.findAll();
        assertThat(supportTicketList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkTicketNumberIsRequired() throws Exception {
        int databaseSizeBeforeTest = supportTicketRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        // set the field null
        supportTicket.setTicketNumber(null);

        // Create the SupportTicket, which fails.
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(supportTicket);

        restSupportTicketMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportTicketDTO))
            )
            .andExpect(status().isBadRequest());

        List<SupportTicket> supportTicketList = supportTicketRepository.findAll();
        assertThat(supportTicketList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkSubjectIsRequired() throws Exception {
        int databaseSizeBeforeTest = supportTicketRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        // set the field null
        supportTicket.setSubject(null);

        // Create the SupportTicket, which fails.
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(supportTicket);

        restSupportTicketMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportTicketDTO))
            )
            .andExpect(status().isBadRequest());

        List<SupportTicket> supportTicketList = supportTicketRepository.findAll();
        assertThat(supportTicketList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDescriptionIsRequired() throws Exception {
        int databaseSizeBeforeTest = supportTicketRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        // set the field null
        supportTicket.setDescription(null);

        // Create the SupportTicket, which fails.
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(supportTicket);

        restSupportTicketMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportTicketDTO))
            )
            .andExpect(status().isBadRequest());

        List<SupportTicket> supportTicketList = supportTicketRepository.findAll();
        assertThat(supportTicketList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkPriorityIsRequired() throws Exception {
        int databaseSizeBeforeTest = supportTicketRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        // set the field null
        supportTicket.setPriority(null);

        // Create the SupportTicket, which fails.
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(supportTicket);

        restSupportTicketMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportTicketDTO))
            )
            .andExpect(status().isBadRequest());

        List<SupportTicket> supportTicketList = supportTicketRepository.findAll();
        assertThat(supportTicketList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        int databaseSizeBeforeTest = supportTicketRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        // set the field null
        supportTicket.setStatus(null);

        // Create the SupportTicket, which fails.
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(supportTicket);

        restSupportTicketMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportTicketDTO))
            )
            .andExpect(status().isBadRequest());

        List<SupportTicket> supportTicketList = supportTicketRepository.findAll();
        assertThat(supportTicketList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCategoryIsRequired() throws Exception {
        int databaseSizeBeforeTest = supportTicketRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        // set the field null
        supportTicket.setCategory(null);

        // Create the SupportTicket, which fails.
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(supportTicket);

        restSupportTicketMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportTicketDTO))
            )
            .andExpect(status().isBadRequest());

        List<SupportTicket> supportTicketList = supportTicketRepository.findAll();
        assertThat(supportTicketList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkSourceIsRequired() throws Exception {
        int databaseSizeBeforeTest = supportTicketRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        // set the field null
        supportTicket.setSource(null);

        // Create the SupportTicket, which fails.
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(supportTicket);

        restSupportTicketMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportTicketDTO))
            )
            .andExpect(status().isBadRequest());

        List<SupportTicket> supportTicketList = supportTicketRepository.findAll();
        assertThat(supportTicketList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsEscalatedIsRequired() throws Exception {
        int databaseSizeBeforeTest = supportTicketRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        // set the field null
        supportTicket.setIsEscalated(null);

        // Create the SupportTicket, which fails.
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(supportTicket);

        restSupportTicketMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportTicketDTO))
            )
            .andExpect(status().isBadRequest());

        List<SupportTicket> supportTicketList = supportTicketRepository.findAll();
        assertThat(supportTicketList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = supportTicketRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        // set the field null
        supportTicket.setCreatedDate(null);

        // Create the SupportTicket, which fails.
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(supportTicket);

        restSupportTicketMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportTicketDTO))
            )
            .andExpect(status().isBadRequest());

        List<SupportTicket> supportTicketList = supportTicketRepository.findAll();
        assertThat(supportTicketList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = supportTicketRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        // set the field null
        supportTicket.setIsActive(null);

        // Create the SupportTicket, which fails.
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(supportTicket);

        restSupportTicketMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportTicketDTO))
            )
            .andExpect(status().isBadRequest());

        List<SupportTicket> supportTicketList = supportTicketRepository.findAll();
        assertThat(supportTicketList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllSupportTickets() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList
        restSupportTicketMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(supportTicket.getId().intValue())))
            .andExpect(jsonPath("$.[*].ticketNumber").value(hasItem(DEFAULT_TICKET_NUMBER)))
            .andExpect(jsonPath("$.[*].subject").value(hasItem(DEFAULT_SUBJECT)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].priority").value(hasItem(DEFAULT_PRIORITY.toString())))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].category").value(hasItem(DEFAULT_CATEGORY.toString())))
            .andExpect(jsonPath("$.[*].subCategory").value(hasItem(DEFAULT_SUB_CATEGORY)))
            .andExpect(jsonPath("$.[*].source").value(hasItem(DEFAULT_SOURCE.toString())))
            .andExpect(jsonPath("$.[*].estimatedResolutionTime").value(hasItem(DEFAULT_ESTIMATED_RESOLUTION_TIME.toString())))
            .andExpect(jsonPath("$.[*].actualResolutionTime").value(hasItem(DEFAULT_ACTUAL_RESOLUTION_TIME.toString())))
            .andExpect(jsonPath("$.[*].customerSatisfactionRating").value(hasItem(DEFAULT_CUSTOMER_SATISFACTION_RATING)))
            .andExpect(jsonPath("$.[*].customerFeedback").value(hasItem(DEFAULT_CUSTOMER_FEEDBACK)))
            .andExpect(jsonPath("$.[*].internalNotes").value(hasItem(DEFAULT_INTERNAL_NOTES)))
            .andExpect(jsonPath("$.[*].tags").value(hasItem(DEFAULT_TAGS)))
            .andExpect(jsonPath("$.[*].attachments").value(hasItem(DEFAULT_ATTACHMENTS)))
            .andExpect(jsonPath("$.[*].escalationLevel").value(hasItem(DEFAULT_ESCALATION_LEVEL)))
            .andExpect(jsonPath("$.[*].isEscalated").value(hasItem(DEFAULT_IS_ESCALATED.booleanValue())))
            .andExpect(jsonPath("$.[*].lastActivity").value(hasItem(DEFAULT_LAST_ACTIVITY.toString())))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].updatedDate").value(hasItem(DEFAULT_UPDATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].resolvedDate").value(hasItem(DEFAULT_RESOLVED_DATE.toString())))
            .andExpect(jsonPath("$.[*].closedDate").value(hasItem(DEFAULT_CLOSED_DATE.toString())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].geoLocationId").value(hasItem(DEFAULT_GEO_LOCATION_ID.intValue())));
    }

    @Test
    @Transactional
    void getSupportTicket() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get the supportTicket
        restSupportTicketMockMvc
            .perform(get(ENTITY_API_URL_ID, supportTicket.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(supportTicket.getId().intValue()))
            .andExpect(jsonPath("$.ticketNumber").value(DEFAULT_TICKET_NUMBER))
            .andExpect(jsonPath("$.subject").value(DEFAULT_SUBJECT))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.priority").value(DEFAULT_PRIORITY.toString()))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.category").value(DEFAULT_CATEGORY.toString()))
            .andExpect(jsonPath("$.subCategory").value(DEFAULT_SUB_CATEGORY))
            .andExpect(jsonPath("$.source").value(DEFAULT_SOURCE.toString()))
            .andExpect(jsonPath("$.estimatedResolutionTime").value(DEFAULT_ESTIMATED_RESOLUTION_TIME.toString()))
            .andExpect(jsonPath("$.actualResolutionTime").value(DEFAULT_ACTUAL_RESOLUTION_TIME.toString()))
            .andExpect(jsonPath("$.customerSatisfactionRating").value(DEFAULT_CUSTOMER_SATISFACTION_RATING))
            .andExpect(jsonPath("$.customerFeedback").value(DEFAULT_CUSTOMER_FEEDBACK))
            .andExpect(jsonPath("$.internalNotes").value(DEFAULT_INTERNAL_NOTES))
            .andExpect(jsonPath("$.tags").value(DEFAULT_TAGS))
            .andExpect(jsonPath("$.attachments").value(DEFAULT_ATTACHMENTS))
            .andExpect(jsonPath("$.escalationLevel").value(DEFAULT_ESCALATION_LEVEL))
            .andExpect(jsonPath("$.isEscalated").value(DEFAULT_IS_ESCALATED.booleanValue()))
            .andExpect(jsonPath("$.lastActivity").value(DEFAULT_LAST_ACTIVITY.toString()))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.updatedDate").value(DEFAULT_UPDATED_DATE.toString()))
            .andExpect(jsonPath("$.resolvedDate").value(DEFAULT_RESOLVED_DATE.toString()))
            .andExpect(jsonPath("$.closedDate").value(DEFAULT_CLOSED_DATE.toString()))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.geoLocationId").value(DEFAULT_GEO_LOCATION_ID.intValue()));
    }

    @Test
    @Transactional
    void getSupportTicketsByIdFiltering() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        Long id = supportTicket.getId();

        defaultSupportTicketShouldBeFound("id.equals=" + id);
        defaultSupportTicketShouldNotBeFound("id.notEquals=" + id);

        defaultSupportTicketShouldBeFound("id.greaterThanOrEqual=" + id);
        defaultSupportTicketShouldNotBeFound("id.greaterThan=" + id);

        defaultSupportTicketShouldBeFound("id.lessThanOrEqual=" + id);
        defaultSupportTicketShouldNotBeFound("id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByTicketNumberIsEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where ticketNumber equals to DEFAULT_TICKET_NUMBER
        defaultSupportTicketShouldBeFound("ticketNumber.equals=" + DEFAULT_TICKET_NUMBER);

        // Get all the supportTicketList where ticketNumber equals to UPDATED_TICKET_NUMBER
        defaultSupportTicketShouldNotBeFound("ticketNumber.equals=" + UPDATED_TICKET_NUMBER);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByTicketNumberIsInShouldWork() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where ticketNumber in DEFAULT_TICKET_NUMBER or UPDATED_TICKET_NUMBER
        defaultSupportTicketShouldBeFound("ticketNumber.in=" + DEFAULT_TICKET_NUMBER + "," + UPDATED_TICKET_NUMBER);

        // Get all the supportTicketList where ticketNumber equals to UPDATED_TICKET_NUMBER
        defaultSupportTicketShouldNotBeFound("ticketNumber.in=" + UPDATED_TICKET_NUMBER);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByTicketNumberIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where ticketNumber is not null
        defaultSupportTicketShouldBeFound("ticketNumber.specified=true");

        // Get all the supportTicketList where ticketNumber is null
        defaultSupportTicketShouldNotBeFound("ticketNumber.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsByTicketNumberContainsSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where ticketNumber contains DEFAULT_TICKET_NUMBER
        defaultSupportTicketShouldBeFound("ticketNumber.contains=" + DEFAULT_TICKET_NUMBER);

        // Get all the supportTicketList where ticketNumber contains UPDATED_TICKET_NUMBER
        defaultSupportTicketShouldNotBeFound("ticketNumber.contains=" + UPDATED_TICKET_NUMBER);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByTicketNumberNotContainsSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where ticketNumber does not contain DEFAULT_TICKET_NUMBER
        defaultSupportTicketShouldNotBeFound("ticketNumber.doesNotContain=" + DEFAULT_TICKET_NUMBER);

        // Get all the supportTicketList where ticketNumber does not contain UPDATED_TICKET_NUMBER
        defaultSupportTicketShouldBeFound("ticketNumber.doesNotContain=" + UPDATED_TICKET_NUMBER);
    }

    @Test
    @Transactional
    void getAllSupportTicketsBySubjectIsEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where subject equals to DEFAULT_SUBJECT
        defaultSupportTicketShouldBeFound("subject.equals=" + DEFAULT_SUBJECT);

        // Get all the supportTicketList where subject equals to UPDATED_SUBJECT
        defaultSupportTicketShouldNotBeFound("subject.equals=" + UPDATED_SUBJECT);
    }

    @Test
    @Transactional
    void getAllSupportTicketsBySubjectIsInShouldWork() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where subject in DEFAULT_SUBJECT or UPDATED_SUBJECT
        defaultSupportTicketShouldBeFound("subject.in=" + DEFAULT_SUBJECT + "," + UPDATED_SUBJECT);

        // Get all the supportTicketList where subject equals to UPDATED_SUBJECT
        defaultSupportTicketShouldNotBeFound("subject.in=" + UPDATED_SUBJECT);
    }

    @Test
    @Transactional
    void getAllSupportTicketsBySubjectIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where subject is not null
        defaultSupportTicketShouldBeFound("subject.specified=true");

        // Get all the supportTicketList where subject is null
        defaultSupportTicketShouldNotBeFound("subject.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsBySubjectContainsSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where subject contains DEFAULT_SUBJECT
        defaultSupportTicketShouldBeFound("subject.contains=" + DEFAULT_SUBJECT);

        // Get all the supportTicketList where subject contains UPDATED_SUBJECT
        defaultSupportTicketShouldNotBeFound("subject.contains=" + UPDATED_SUBJECT);
    }

    @Test
    @Transactional
    void getAllSupportTicketsBySubjectNotContainsSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where subject does not contain DEFAULT_SUBJECT
        defaultSupportTicketShouldNotBeFound("subject.doesNotContain=" + DEFAULT_SUBJECT);

        // Get all the supportTicketList where subject does not contain UPDATED_SUBJECT
        defaultSupportTicketShouldBeFound("subject.doesNotContain=" + UPDATED_SUBJECT);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByDescriptionIsEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where description equals to DEFAULT_DESCRIPTION
        defaultSupportTicketShouldBeFound("description.equals=" + DEFAULT_DESCRIPTION);

        // Get all the supportTicketList where description equals to UPDATED_DESCRIPTION
        defaultSupportTicketShouldNotBeFound("description.equals=" + UPDATED_DESCRIPTION);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByDescriptionIsInShouldWork() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where description in DEFAULT_DESCRIPTION or UPDATED_DESCRIPTION
        defaultSupportTicketShouldBeFound("description.in=" + DEFAULT_DESCRIPTION + "," + UPDATED_DESCRIPTION);

        // Get all the supportTicketList where description equals to UPDATED_DESCRIPTION
        defaultSupportTicketShouldNotBeFound("description.in=" + UPDATED_DESCRIPTION);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByDescriptionIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where description is not null
        defaultSupportTicketShouldBeFound("description.specified=true");

        // Get all the supportTicketList where description is null
        defaultSupportTicketShouldNotBeFound("description.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsByDescriptionContainsSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where description contains DEFAULT_DESCRIPTION
        defaultSupportTicketShouldBeFound("description.contains=" + DEFAULT_DESCRIPTION);

        // Get all the supportTicketList where description contains UPDATED_DESCRIPTION
        defaultSupportTicketShouldNotBeFound("description.contains=" + UPDATED_DESCRIPTION);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByDescriptionNotContainsSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where description does not contain DEFAULT_DESCRIPTION
        defaultSupportTicketShouldNotBeFound("description.doesNotContain=" + DEFAULT_DESCRIPTION);

        // Get all the supportTicketList where description does not contain UPDATED_DESCRIPTION
        defaultSupportTicketShouldBeFound("description.doesNotContain=" + UPDATED_DESCRIPTION);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByPriorityIsEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where priority equals to DEFAULT_PRIORITY
        defaultSupportTicketShouldBeFound("priority.equals=" + DEFAULT_PRIORITY);

        // Get all the supportTicketList where priority equals to UPDATED_PRIORITY
        defaultSupportTicketShouldNotBeFound("priority.equals=" + UPDATED_PRIORITY);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByPriorityIsInShouldWork() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where priority in DEFAULT_PRIORITY or UPDATED_PRIORITY
        defaultSupportTicketShouldBeFound("priority.in=" + DEFAULT_PRIORITY + "," + UPDATED_PRIORITY);

        // Get all the supportTicketList where priority equals to UPDATED_PRIORITY
        defaultSupportTicketShouldNotBeFound("priority.in=" + UPDATED_PRIORITY);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByPriorityIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where priority is not null
        defaultSupportTicketShouldBeFound("priority.specified=true");

        // Get all the supportTicketList where priority is null
        defaultSupportTicketShouldNotBeFound("priority.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsByStatusIsEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where status equals to DEFAULT_STATUS
        defaultSupportTicketShouldBeFound("status.equals=" + DEFAULT_STATUS);

        // Get all the supportTicketList where status equals to UPDATED_STATUS
        defaultSupportTicketShouldNotBeFound("status.equals=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByStatusIsInShouldWork() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where status in DEFAULT_STATUS or UPDATED_STATUS
        defaultSupportTicketShouldBeFound("status.in=" + DEFAULT_STATUS + "," + UPDATED_STATUS);

        // Get all the supportTicketList where status equals to UPDATED_STATUS
        defaultSupportTicketShouldNotBeFound("status.in=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByStatusIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where status is not null
        defaultSupportTicketShouldBeFound("status.specified=true");

        // Get all the supportTicketList where status is null
        defaultSupportTicketShouldNotBeFound("status.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsByCategoryIsEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where category equals to DEFAULT_CATEGORY
        defaultSupportTicketShouldBeFound("category.equals=" + DEFAULT_CATEGORY);

        // Get all the supportTicketList where category equals to UPDATED_CATEGORY
        defaultSupportTicketShouldNotBeFound("category.equals=" + UPDATED_CATEGORY);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByCategoryIsInShouldWork() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where category in DEFAULT_CATEGORY or UPDATED_CATEGORY
        defaultSupportTicketShouldBeFound("category.in=" + DEFAULT_CATEGORY + "," + UPDATED_CATEGORY);

        // Get all the supportTicketList where category equals to UPDATED_CATEGORY
        defaultSupportTicketShouldNotBeFound("category.in=" + UPDATED_CATEGORY);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByCategoryIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where category is not null
        defaultSupportTicketShouldBeFound("category.specified=true");

        // Get all the supportTicketList where category is null
        defaultSupportTicketShouldNotBeFound("category.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsBySubCategoryIsEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where subCategory equals to DEFAULT_SUB_CATEGORY
        defaultSupportTicketShouldBeFound("subCategory.equals=" + DEFAULT_SUB_CATEGORY);

        // Get all the supportTicketList where subCategory equals to UPDATED_SUB_CATEGORY
        defaultSupportTicketShouldNotBeFound("subCategory.equals=" + UPDATED_SUB_CATEGORY);
    }

    @Test
    @Transactional
    void getAllSupportTicketsBySubCategoryIsInShouldWork() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where subCategory in DEFAULT_SUB_CATEGORY or UPDATED_SUB_CATEGORY
        defaultSupportTicketShouldBeFound("subCategory.in=" + DEFAULT_SUB_CATEGORY + "," + UPDATED_SUB_CATEGORY);

        // Get all the supportTicketList where subCategory equals to UPDATED_SUB_CATEGORY
        defaultSupportTicketShouldNotBeFound("subCategory.in=" + UPDATED_SUB_CATEGORY);
    }

    @Test
    @Transactional
    void getAllSupportTicketsBySubCategoryIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where subCategory is not null
        defaultSupportTicketShouldBeFound("subCategory.specified=true");

        // Get all the supportTicketList where subCategory is null
        defaultSupportTicketShouldNotBeFound("subCategory.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsBySubCategoryContainsSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where subCategory contains DEFAULT_SUB_CATEGORY
        defaultSupportTicketShouldBeFound("subCategory.contains=" + DEFAULT_SUB_CATEGORY);

        // Get all the supportTicketList where subCategory contains UPDATED_SUB_CATEGORY
        defaultSupportTicketShouldNotBeFound("subCategory.contains=" + UPDATED_SUB_CATEGORY);
    }

    @Test
    @Transactional
    void getAllSupportTicketsBySubCategoryNotContainsSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where subCategory does not contain DEFAULT_SUB_CATEGORY
        defaultSupportTicketShouldNotBeFound("subCategory.doesNotContain=" + DEFAULT_SUB_CATEGORY);

        // Get all the supportTicketList where subCategory does not contain UPDATED_SUB_CATEGORY
        defaultSupportTicketShouldBeFound("subCategory.doesNotContain=" + UPDATED_SUB_CATEGORY);
    }

    @Test
    @Transactional
    void getAllSupportTicketsBySourceIsEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where source equals to DEFAULT_SOURCE
        defaultSupportTicketShouldBeFound("source.equals=" + DEFAULT_SOURCE);

        // Get all the supportTicketList where source equals to UPDATED_SOURCE
        defaultSupportTicketShouldNotBeFound("source.equals=" + UPDATED_SOURCE);
    }

    @Test
    @Transactional
    void getAllSupportTicketsBySourceIsInShouldWork() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where source in DEFAULT_SOURCE or UPDATED_SOURCE
        defaultSupportTicketShouldBeFound("source.in=" + DEFAULT_SOURCE + "," + UPDATED_SOURCE);

        // Get all the supportTicketList where source equals to UPDATED_SOURCE
        defaultSupportTicketShouldNotBeFound("source.in=" + UPDATED_SOURCE);
    }

    @Test
    @Transactional
    void getAllSupportTicketsBySourceIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where source is not null
        defaultSupportTicketShouldBeFound("source.specified=true");

        // Get all the supportTicketList where source is null
        defaultSupportTicketShouldNotBeFound("source.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsByEstimatedResolutionTimeIsEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where estimatedResolutionTime equals to DEFAULT_ESTIMATED_RESOLUTION_TIME
        defaultSupportTicketShouldBeFound("estimatedResolutionTime.equals=" + DEFAULT_ESTIMATED_RESOLUTION_TIME);

        // Get all the supportTicketList where estimatedResolutionTime equals to UPDATED_ESTIMATED_RESOLUTION_TIME
        defaultSupportTicketShouldNotBeFound("estimatedResolutionTime.equals=" + UPDATED_ESTIMATED_RESOLUTION_TIME);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByEstimatedResolutionTimeIsInShouldWork() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where estimatedResolutionTime in DEFAULT_ESTIMATED_RESOLUTION_TIME or UPDATED_ESTIMATED_RESOLUTION_TIME
        defaultSupportTicketShouldBeFound(
            "estimatedResolutionTime.in=" + DEFAULT_ESTIMATED_RESOLUTION_TIME + "," + UPDATED_ESTIMATED_RESOLUTION_TIME
        );

        // Get all the supportTicketList where estimatedResolutionTime equals to UPDATED_ESTIMATED_RESOLUTION_TIME
        defaultSupportTicketShouldNotBeFound("estimatedResolutionTime.in=" + UPDATED_ESTIMATED_RESOLUTION_TIME);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByEstimatedResolutionTimeIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where estimatedResolutionTime is not null
        defaultSupportTicketShouldBeFound("estimatedResolutionTime.specified=true");

        // Get all the supportTicketList where estimatedResolutionTime is null
        defaultSupportTicketShouldNotBeFound("estimatedResolutionTime.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsByActualResolutionTimeIsEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where actualResolutionTime equals to DEFAULT_ACTUAL_RESOLUTION_TIME
        defaultSupportTicketShouldBeFound("actualResolutionTime.equals=" + DEFAULT_ACTUAL_RESOLUTION_TIME);

        // Get all the supportTicketList where actualResolutionTime equals to UPDATED_ACTUAL_RESOLUTION_TIME
        defaultSupportTicketShouldNotBeFound("actualResolutionTime.equals=" + UPDATED_ACTUAL_RESOLUTION_TIME);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByActualResolutionTimeIsInShouldWork() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where actualResolutionTime in DEFAULT_ACTUAL_RESOLUTION_TIME or UPDATED_ACTUAL_RESOLUTION_TIME
        defaultSupportTicketShouldBeFound(
            "actualResolutionTime.in=" + DEFAULT_ACTUAL_RESOLUTION_TIME + "," + UPDATED_ACTUAL_RESOLUTION_TIME
        );

        // Get all the supportTicketList where actualResolutionTime equals to UPDATED_ACTUAL_RESOLUTION_TIME
        defaultSupportTicketShouldNotBeFound("actualResolutionTime.in=" + UPDATED_ACTUAL_RESOLUTION_TIME);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByActualResolutionTimeIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where actualResolutionTime is not null
        defaultSupportTicketShouldBeFound("actualResolutionTime.specified=true");

        // Get all the supportTicketList where actualResolutionTime is null
        defaultSupportTicketShouldNotBeFound("actualResolutionTime.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsByCustomerSatisfactionRatingIsEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where customerSatisfactionRating equals to DEFAULT_CUSTOMER_SATISFACTION_RATING
        defaultSupportTicketShouldBeFound("customerSatisfactionRating.equals=" + DEFAULT_CUSTOMER_SATISFACTION_RATING);

        // Get all the supportTicketList where customerSatisfactionRating equals to UPDATED_CUSTOMER_SATISFACTION_RATING
        defaultSupportTicketShouldNotBeFound("customerSatisfactionRating.equals=" + UPDATED_CUSTOMER_SATISFACTION_RATING);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByCustomerSatisfactionRatingIsInShouldWork() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where customerSatisfactionRating in DEFAULT_CUSTOMER_SATISFACTION_RATING or UPDATED_CUSTOMER_SATISFACTION_RATING
        defaultSupportTicketShouldBeFound(
            "customerSatisfactionRating.in=" + DEFAULT_CUSTOMER_SATISFACTION_RATING + "," + UPDATED_CUSTOMER_SATISFACTION_RATING
        );

        // Get all the supportTicketList where customerSatisfactionRating equals to UPDATED_CUSTOMER_SATISFACTION_RATING
        defaultSupportTicketShouldNotBeFound("customerSatisfactionRating.in=" + UPDATED_CUSTOMER_SATISFACTION_RATING);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByCustomerSatisfactionRatingIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where customerSatisfactionRating is not null
        defaultSupportTicketShouldBeFound("customerSatisfactionRating.specified=true");

        // Get all the supportTicketList where customerSatisfactionRating is null
        defaultSupportTicketShouldNotBeFound("customerSatisfactionRating.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsByCustomerSatisfactionRatingIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where customerSatisfactionRating is greater than or equal to DEFAULT_CUSTOMER_SATISFACTION_RATING
        defaultSupportTicketShouldBeFound("customerSatisfactionRating.greaterThanOrEqual=" + DEFAULT_CUSTOMER_SATISFACTION_RATING);

        // Get all the supportTicketList where customerSatisfactionRating is greater than or equal to (DEFAULT_CUSTOMER_SATISFACTION_RATING + 1)
        defaultSupportTicketShouldNotBeFound("customerSatisfactionRating.greaterThanOrEqual=" + (DEFAULT_CUSTOMER_SATISFACTION_RATING + 1));
    }

    @Test
    @Transactional
    void getAllSupportTicketsByCustomerSatisfactionRatingIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where customerSatisfactionRating is less than or equal to DEFAULT_CUSTOMER_SATISFACTION_RATING
        defaultSupportTicketShouldBeFound("customerSatisfactionRating.lessThanOrEqual=" + DEFAULT_CUSTOMER_SATISFACTION_RATING);

        // Get all the supportTicketList where customerSatisfactionRating is less than or equal to SMALLER_CUSTOMER_SATISFACTION_RATING
        defaultSupportTicketShouldNotBeFound("customerSatisfactionRating.lessThanOrEqual=" + SMALLER_CUSTOMER_SATISFACTION_RATING);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByCustomerSatisfactionRatingIsLessThanSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where customerSatisfactionRating is less than DEFAULT_CUSTOMER_SATISFACTION_RATING
        defaultSupportTicketShouldNotBeFound("customerSatisfactionRating.lessThan=" + DEFAULT_CUSTOMER_SATISFACTION_RATING);

        // Get all the supportTicketList where customerSatisfactionRating is less than (DEFAULT_CUSTOMER_SATISFACTION_RATING + 1)
        defaultSupportTicketShouldBeFound("customerSatisfactionRating.lessThan=" + (DEFAULT_CUSTOMER_SATISFACTION_RATING + 1));
    }

    @Test
    @Transactional
    void getAllSupportTicketsByCustomerSatisfactionRatingIsGreaterThanSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where customerSatisfactionRating is greater than DEFAULT_CUSTOMER_SATISFACTION_RATING
        defaultSupportTicketShouldNotBeFound("customerSatisfactionRating.greaterThan=" + DEFAULT_CUSTOMER_SATISFACTION_RATING);

        // Get all the supportTicketList where customerSatisfactionRating is greater than SMALLER_CUSTOMER_SATISFACTION_RATING
        defaultSupportTicketShouldBeFound("customerSatisfactionRating.greaterThan=" + SMALLER_CUSTOMER_SATISFACTION_RATING);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByCustomerFeedbackIsEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where customerFeedback equals to DEFAULT_CUSTOMER_FEEDBACK
        defaultSupportTicketShouldBeFound("customerFeedback.equals=" + DEFAULT_CUSTOMER_FEEDBACK);

        // Get all the supportTicketList where customerFeedback equals to UPDATED_CUSTOMER_FEEDBACK
        defaultSupportTicketShouldNotBeFound("customerFeedback.equals=" + UPDATED_CUSTOMER_FEEDBACK);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByCustomerFeedbackIsInShouldWork() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where customerFeedback in DEFAULT_CUSTOMER_FEEDBACK or UPDATED_CUSTOMER_FEEDBACK
        defaultSupportTicketShouldBeFound("customerFeedback.in=" + DEFAULT_CUSTOMER_FEEDBACK + "," + UPDATED_CUSTOMER_FEEDBACK);

        // Get all the supportTicketList where customerFeedback equals to UPDATED_CUSTOMER_FEEDBACK
        defaultSupportTicketShouldNotBeFound("customerFeedback.in=" + UPDATED_CUSTOMER_FEEDBACK);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByCustomerFeedbackIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where customerFeedback is not null
        defaultSupportTicketShouldBeFound("customerFeedback.specified=true");

        // Get all the supportTicketList where customerFeedback is null
        defaultSupportTicketShouldNotBeFound("customerFeedback.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsByCustomerFeedbackContainsSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where customerFeedback contains DEFAULT_CUSTOMER_FEEDBACK
        defaultSupportTicketShouldBeFound("customerFeedback.contains=" + DEFAULT_CUSTOMER_FEEDBACK);

        // Get all the supportTicketList where customerFeedback contains UPDATED_CUSTOMER_FEEDBACK
        defaultSupportTicketShouldNotBeFound("customerFeedback.contains=" + UPDATED_CUSTOMER_FEEDBACK);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByCustomerFeedbackNotContainsSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where customerFeedback does not contain DEFAULT_CUSTOMER_FEEDBACK
        defaultSupportTicketShouldNotBeFound("customerFeedback.doesNotContain=" + DEFAULT_CUSTOMER_FEEDBACK);

        // Get all the supportTicketList where customerFeedback does not contain UPDATED_CUSTOMER_FEEDBACK
        defaultSupportTicketShouldBeFound("customerFeedback.doesNotContain=" + UPDATED_CUSTOMER_FEEDBACK);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByInternalNotesIsEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where internalNotes equals to DEFAULT_INTERNAL_NOTES
        defaultSupportTicketShouldBeFound("internalNotes.equals=" + DEFAULT_INTERNAL_NOTES);

        // Get all the supportTicketList where internalNotes equals to UPDATED_INTERNAL_NOTES
        defaultSupportTicketShouldNotBeFound("internalNotes.equals=" + UPDATED_INTERNAL_NOTES);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByInternalNotesIsInShouldWork() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where internalNotes in DEFAULT_INTERNAL_NOTES or UPDATED_INTERNAL_NOTES
        defaultSupportTicketShouldBeFound("internalNotes.in=" + DEFAULT_INTERNAL_NOTES + "," + UPDATED_INTERNAL_NOTES);

        // Get all the supportTicketList where internalNotes equals to UPDATED_INTERNAL_NOTES
        defaultSupportTicketShouldNotBeFound("internalNotes.in=" + UPDATED_INTERNAL_NOTES);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByInternalNotesIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where internalNotes is not null
        defaultSupportTicketShouldBeFound("internalNotes.specified=true");

        // Get all the supportTicketList where internalNotes is null
        defaultSupportTicketShouldNotBeFound("internalNotes.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsByInternalNotesContainsSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where internalNotes contains DEFAULT_INTERNAL_NOTES
        defaultSupportTicketShouldBeFound("internalNotes.contains=" + DEFAULT_INTERNAL_NOTES);

        // Get all the supportTicketList where internalNotes contains UPDATED_INTERNAL_NOTES
        defaultSupportTicketShouldNotBeFound("internalNotes.contains=" + UPDATED_INTERNAL_NOTES);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByInternalNotesNotContainsSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where internalNotes does not contain DEFAULT_INTERNAL_NOTES
        defaultSupportTicketShouldNotBeFound("internalNotes.doesNotContain=" + DEFAULT_INTERNAL_NOTES);

        // Get all the supportTicketList where internalNotes does not contain UPDATED_INTERNAL_NOTES
        defaultSupportTicketShouldBeFound("internalNotes.doesNotContain=" + UPDATED_INTERNAL_NOTES);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByTagsIsEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where tags equals to DEFAULT_TAGS
        defaultSupportTicketShouldBeFound("tags.equals=" + DEFAULT_TAGS);

        // Get all the supportTicketList where tags equals to UPDATED_TAGS
        defaultSupportTicketShouldNotBeFound("tags.equals=" + UPDATED_TAGS);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByTagsIsInShouldWork() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where tags in DEFAULT_TAGS or UPDATED_TAGS
        defaultSupportTicketShouldBeFound("tags.in=" + DEFAULT_TAGS + "," + UPDATED_TAGS);

        // Get all the supportTicketList where tags equals to UPDATED_TAGS
        defaultSupportTicketShouldNotBeFound("tags.in=" + UPDATED_TAGS);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByTagsIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where tags is not null
        defaultSupportTicketShouldBeFound("tags.specified=true");

        // Get all the supportTicketList where tags is null
        defaultSupportTicketShouldNotBeFound("tags.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsByTagsContainsSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where tags contains DEFAULT_TAGS
        defaultSupportTicketShouldBeFound("tags.contains=" + DEFAULT_TAGS);

        // Get all the supportTicketList where tags contains UPDATED_TAGS
        defaultSupportTicketShouldNotBeFound("tags.contains=" + UPDATED_TAGS);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByTagsNotContainsSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where tags does not contain DEFAULT_TAGS
        defaultSupportTicketShouldNotBeFound("tags.doesNotContain=" + DEFAULT_TAGS);

        // Get all the supportTicketList where tags does not contain UPDATED_TAGS
        defaultSupportTicketShouldBeFound("tags.doesNotContain=" + UPDATED_TAGS);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByAttachmentsIsEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where attachments equals to DEFAULT_ATTACHMENTS
        defaultSupportTicketShouldBeFound("attachments.equals=" + DEFAULT_ATTACHMENTS);

        // Get all the supportTicketList where attachments equals to UPDATED_ATTACHMENTS
        defaultSupportTicketShouldNotBeFound("attachments.equals=" + UPDATED_ATTACHMENTS);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByAttachmentsIsInShouldWork() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where attachments in DEFAULT_ATTACHMENTS or UPDATED_ATTACHMENTS
        defaultSupportTicketShouldBeFound("attachments.in=" + DEFAULT_ATTACHMENTS + "," + UPDATED_ATTACHMENTS);

        // Get all the supportTicketList where attachments equals to UPDATED_ATTACHMENTS
        defaultSupportTicketShouldNotBeFound("attachments.in=" + UPDATED_ATTACHMENTS);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByAttachmentsIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where attachments is not null
        defaultSupportTicketShouldBeFound("attachments.specified=true");

        // Get all the supportTicketList where attachments is null
        defaultSupportTicketShouldNotBeFound("attachments.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsByAttachmentsContainsSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where attachments contains DEFAULT_ATTACHMENTS
        defaultSupportTicketShouldBeFound("attachments.contains=" + DEFAULT_ATTACHMENTS);

        // Get all the supportTicketList where attachments contains UPDATED_ATTACHMENTS
        defaultSupportTicketShouldNotBeFound("attachments.contains=" + UPDATED_ATTACHMENTS);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByAttachmentsNotContainsSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where attachments does not contain DEFAULT_ATTACHMENTS
        defaultSupportTicketShouldNotBeFound("attachments.doesNotContain=" + DEFAULT_ATTACHMENTS);

        // Get all the supportTicketList where attachments does not contain UPDATED_ATTACHMENTS
        defaultSupportTicketShouldBeFound("attachments.doesNotContain=" + UPDATED_ATTACHMENTS);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByEscalationLevelIsEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where escalationLevel equals to DEFAULT_ESCALATION_LEVEL
        defaultSupportTicketShouldBeFound("escalationLevel.equals=" + DEFAULT_ESCALATION_LEVEL);

        // Get all the supportTicketList where escalationLevel equals to UPDATED_ESCALATION_LEVEL
        defaultSupportTicketShouldNotBeFound("escalationLevel.equals=" + UPDATED_ESCALATION_LEVEL);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByEscalationLevelIsInShouldWork() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where escalationLevel in DEFAULT_ESCALATION_LEVEL or UPDATED_ESCALATION_LEVEL
        defaultSupportTicketShouldBeFound("escalationLevel.in=" + DEFAULT_ESCALATION_LEVEL + "," + UPDATED_ESCALATION_LEVEL);

        // Get all the supportTicketList where escalationLevel equals to UPDATED_ESCALATION_LEVEL
        defaultSupportTicketShouldNotBeFound("escalationLevel.in=" + UPDATED_ESCALATION_LEVEL);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByEscalationLevelIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where escalationLevel is not null
        defaultSupportTicketShouldBeFound("escalationLevel.specified=true");

        // Get all the supportTicketList where escalationLevel is null
        defaultSupportTicketShouldNotBeFound("escalationLevel.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsByEscalationLevelIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where escalationLevel is greater than or equal to DEFAULT_ESCALATION_LEVEL
        defaultSupportTicketShouldBeFound("escalationLevel.greaterThanOrEqual=" + DEFAULT_ESCALATION_LEVEL);

        // Get all the supportTicketList where escalationLevel is greater than or equal to (DEFAULT_ESCALATION_LEVEL + 1)
        defaultSupportTicketShouldNotBeFound("escalationLevel.greaterThanOrEqual=" + (DEFAULT_ESCALATION_LEVEL + 1));
    }

    @Test
    @Transactional
    void getAllSupportTicketsByEscalationLevelIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where escalationLevel is less than or equal to DEFAULT_ESCALATION_LEVEL
        defaultSupportTicketShouldBeFound("escalationLevel.lessThanOrEqual=" + DEFAULT_ESCALATION_LEVEL);

        // Get all the supportTicketList where escalationLevel is less than or equal to SMALLER_ESCALATION_LEVEL
        defaultSupportTicketShouldNotBeFound("escalationLevel.lessThanOrEqual=" + SMALLER_ESCALATION_LEVEL);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByEscalationLevelIsLessThanSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where escalationLevel is less than DEFAULT_ESCALATION_LEVEL
        defaultSupportTicketShouldNotBeFound("escalationLevel.lessThan=" + DEFAULT_ESCALATION_LEVEL);

        // Get all the supportTicketList where escalationLevel is less than (DEFAULT_ESCALATION_LEVEL + 1)
        defaultSupportTicketShouldBeFound("escalationLevel.lessThan=" + (DEFAULT_ESCALATION_LEVEL + 1));
    }

    @Test
    @Transactional
    void getAllSupportTicketsByEscalationLevelIsGreaterThanSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where escalationLevel is greater than DEFAULT_ESCALATION_LEVEL
        defaultSupportTicketShouldNotBeFound("escalationLevel.greaterThan=" + DEFAULT_ESCALATION_LEVEL);

        // Get all the supportTicketList where escalationLevel is greater than SMALLER_ESCALATION_LEVEL
        defaultSupportTicketShouldBeFound("escalationLevel.greaterThan=" + SMALLER_ESCALATION_LEVEL);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByIsEscalatedIsEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where isEscalated equals to DEFAULT_IS_ESCALATED
        defaultSupportTicketShouldBeFound("isEscalated.equals=" + DEFAULT_IS_ESCALATED);

        // Get all the supportTicketList where isEscalated equals to UPDATED_IS_ESCALATED
        defaultSupportTicketShouldNotBeFound("isEscalated.equals=" + UPDATED_IS_ESCALATED);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByIsEscalatedIsInShouldWork() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where isEscalated in DEFAULT_IS_ESCALATED or UPDATED_IS_ESCALATED
        defaultSupportTicketShouldBeFound("isEscalated.in=" + DEFAULT_IS_ESCALATED + "," + UPDATED_IS_ESCALATED);

        // Get all the supportTicketList where isEscalated equals to UPDATED_IS_ESCALATED
        defaultSupportTicketShouldNotBeFound("isEscalated.in=" + UPDATED_IS_ESCALATED);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByIsEscalatedIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where isEscalated is not null
        defaultSupportTicketShouldBeFound("isEscalated.specified=true");

        // Get all the supportTicketList where isEscalated is null
        defaultSupportTicketShouldNotBeFound("isEscalated.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsByLastActivityIsEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where lastActivity equals to DEFAULT_LAST_ACTIVITY
        defaultSupportTicketShouldBeFound("lastActivity.equals=" + DEFAULT_LAST_ACTIVITY);

        // Get all the supportTicketList where lastActivity equals to UPDATED_LAST_ACTIVITY
        defaultSupportTicketShouldNotBeFound("lastActivity.equals=" + UPDATED_LAST_ACTIVITY);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByLastActivityIsInShouldWork() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where lastActivity in DEFAULT_LAST_ACTIVITY or UPDATED_LAST_ACTIVITY
        defaultSupportTicketShouldBeFound("lastActivity.in=" + DEFAULT_LAST_ACTIVITY + "," + UPDATED_LAST_ACTIVITY);

        // Get all the supportTicketList where lastActivity equals to UPDATED_LAST_ACTIVITY
        defaultSupportTicketShouldNotBeFound("lastActivity.in=" + UPDATED_LAST_ACTIVITY);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByLastActivityIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where lastActivity is not null
        defaultSupportTicketShouldBeFound("lastActivity.specified=true");

        // Get all the supportTicketList where lastActivity is null
        defaultSupportTicketShouldNotBeFound("lastActivity.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsByCreatedDateIsEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where createdDate equals to DEFAULT_CREATED_DATE
        defaultSupportTicketShouldBeFound("createdDate.equals=" + DEFAULT_CREATED_DATE);

        // Get all the supportTicketList where createdDate equals to UPDATED_CREATED_DATE
        defaultSupportTicketShouldNotBeFound("createdDate.equals=" + UPDATED_CREATED_DATE);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByCreatedDateIsInShouldWork() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where createdDate in DEFAULT_CREATED_DATE or UPDATED_CREATED_DATE
        defaultSupportTicketShouldBeFound("createdDate.in=" + DEFAULT_CREATED_DATE + "," + UPDATED_CREATED_DATE);

        // Get all the supportTicketList where createdDate equals to UPDATED_CREATED_DATE
        defaultSupportTicketShouldNotBeFound("createdDate.in=" + UPDATED_CREATED_DATE);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByCreatedDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where createdDate is not null
        defaultSupportTicketShouldBeFound("createdDate.specified=true");

        // Get all the supportTicketList where createdDate is null
        defaultSupportTicketShouldNotBeFound("createdDate.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsByUpdatedDateIsEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where updatedDate equals to DEFAULT_UPDATED_DATE
        defaultSupportTicketShouldBeFound("updatedDate.equals=" + DEFAULT_UPDATED_DATE);

        // Get all the supportTicketList where updatedDate equals to UPDATED_UPDATED_DATE
        defaultSupportTicketShouldNotBeFound("updatedDate.equals=" + UPDATED_UPDATED_DATE);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByUpdatedDateIsInShouldWork() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where updatedDate in DEFAULT_UPDATED_DATE or UPDATED_UPDATED_DATE
        defaultSupportTicketShouldBeFound("updatedDate.in=" + DEFAULT_UPDATED_DATE + "," + UPDATED_UPDATED_DATE);

        // Get all the supportTicketList where updatedDate equals to UPDATED_UPDATED_DATE
        defaultSupportTicketShouldNotBeFound("updatedDate.in=" + UPDATED_UPDATED_DATE);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByUpdatedDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where updatedDate is not null
        defaultSupportTicketShouldBeFound("updatedDate.specified=true");

        // Get all the supportTicketList where updatedDate is null
        defaultSupportTicketShouldNotBeFound("updatedDate.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsByResolvedDateIsEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where resolvedDate equals to DEFAULT_RESOLVED_DATE
        defaultSupportTicketShouldBeFound("resolvedDate.equals=" + DEFAULT_RESOLVED_DATE);

        // Get all the supportTicketList where resolvedDate equals to UPDATED_RESOLVED_DATE
        defaultSupportTicketShouldNotBeFound("resolvedDate.equals=" + UPDATED_RESOLVED_DATE);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByResolvedDateIsInShouldWork() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where resolvedDate in DEFAULT_RESOLVED_DATE or UPDATED_RESOLVED_DATE
        defaultSupportTicketShouldBeFound("resolvedDate.in=" + DEFAULT_RESOLVED_DATE + "," + UPDATED_RESOLVED_DATE);

        // Get all the supportTicketList where resolvedDate equals to UPDATED_RESOLVED_DATE
        defaultSupportTicketShouldNotBeFound("resolvedDate.in=" + UPDATED_RESOLVED_DATE);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByResolvedDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where resolvedDate is not null
        defaultSupportTicketShouldBeFound("resolvedDate.specified=true");

        // Get all the supportTicketList where resolvedDate is null
        defaultSupportTicketShouldNotBeFound("resolvedDate.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsByClosedDateIsEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where closedDate equals to DEFAULT_CLOSED_DATE
        defaultSupportTicketShouldBeFound("closedDate.equals=" + DEFAULT_CLOSED_DATE);

        // Get all the supportTicketList where closedDate equals to UPDATED_CLOSED_DATE
        defaultSupportTicketShouldNotBeFound("closedDate.equals=" + UPDATED_CLOSED_DATE);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByClosedDateIsInShouldWork() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where closedDate in DEFAULT_CLOSED_DATE or UPDATED_CLOSED_DATE
        defaultSupportTicketShouldBeFound("closedDate.in=" + DEFAULT_CLOSED_DATE + "," + UPDATED_CLOSED_DATE);

        // Get all the supportTicketList where closedDate equals to UPDATED_CLOSED_DATE
        defaultSupportTicketShouldNotBeFound("closedDate.in=" + UPDATED_CLOSED_DATE);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByClosedDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where closedDate is not null
        defaultSupportTicketShouldBeFound("closedDate.specified=true");

        // Get all the supportTicketList where closedDate is null
        defaultSupportTicketShouldNotBeFound("closedDate.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsByIsActiveIsEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where isActive equals to DEFAULT_IS_ACTIVE
        defaultSupportTicketShouldBeFound("isActive.equals=" + DEFAULT_IS_ACTIVE);

        // Get all the supportTicketList where isActive equals to UPDATED_IS_ACTIVE
        defaultSupportTicketShouldNotBeFound("isActive.equals=" + UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByIsActiveIsInShouldWork() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where isActive in DEFAULT_IS_ACTIVE or UPDATED_IS_ACTIVE
        defaultSupportTicketShouldBeFound("isActive.in=" + DEFAULT_IS_ACTIVE + "," + UPDATED_IS_ACTIVE);

        // Get all the supportTicketList where isActive equals to UPDATED_IS_ACTIVE
        defaultSupportTicketShouldNotBeFound("isActive.in=" + UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByIsActiveIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where isActive is not null
        defaultSupportTicketShouldBeFound("isActive.specified=true");

        // Get all the supportTicketList where isActive is null
        defaultSupportTicketShouldNotBeFound("isActive.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsByGeoLocationIdIsEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where geoLocationId equals to DEFAULT_GEO_LOCATION_ID
        defaultSupportTicketShouldBeFound("geoLocationId.equals=" + DEFAULT_GEO_LOCATION_ID);

        // Get all the supportTicketList where geoLocationId equals to UPDATED_GEO_LOCATION_ID
        defaultSupportTicketShouldNotBeFound("geoLocationId.equals=" + UPDATED_GEO_LOCATION_ID);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByGeoLocationIdIsInShouldWork() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where geoLocationId in DEFAULT_GEO_LOCATION_ID or UPDATED_GEO_LOCATION_ID
        defaultSupportTicketShouldBeFound("geoLocationId.in=" + DEFAULT_GEO_LOCATION_ID + "," + UPDATED_GEO_LOCATION_ID);

        // Get all the supportTicketList where geoLocationId equals to UPDATED_GEO_LOCATION_ID
        defaultSupportTicketShouldNotBeFound("geoLocationId.in=" + UPDATED_GEO_LOCATION_ID);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByGeoLocationIdIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where geoLocationId is not null
        defaultSupportTicketShouldBeFound("geoLocationId.specified=true");

        // Get all the supportTicketList where geoLocationId is null
        defaultSupportTicketShouldNotBeFound("geoLocationId.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsByGeoLocationIdIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where geoLocationId is greater than or equal to DEFAULT_GEO_LOCATION_ID
        defaultSupportTicketShouldBeFound("geoLocationId.greaterThanOrEqual=" + DEFAULT_GEO_LOCATION_ID);

        // Get all the supportTicketList where geoLocationId is greater than or equal to UPDATED_GEO_LOCATION_ID
        defaultSupportTicketShouldNotBeFound("geoLocationId.greaterThanOrEqual=" + UPDATED_GEO_LOCATION_ID);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByGeoLocationIdIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where geoLocationId is less than or equal to DEFAULT_GEO_LOCATION_ID
        defaultSupportTicketShouldBeFound("geoLocationId.lessThanOrEqual=" + DEFAULT_GEO_LOCATION_ID);

        // Get all the supportTicketList where geoLocationId is less than or equal to SMALLER_GEO_LOCATION_ID
        defaultSupportTicketShouldNotBeFound("geoLocationId.lessThanOrEqual=" + SMALLER_GEO_LOCATION_ID);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByGeoLocationIdIsLessThanSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where geoLocationId is less than DEFAULT_GEO_LOCATION_ID
        defaultSupportTicketShouldNotBeFound("geoLocationId.lessThan=" + DEFAULT_GEO_LOCATION_ID);

        // Get all the supportTicketList where geoLocationId is less than UPDATED_GEO_LOCATION_ID
        defaultSupportTicketShouldBeFound("geoLocationId.lessThan=" + UPDATED_GEO_LOCATION_ID);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByGeoLocationIdIsGreaterThanSomething() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where geoLocationId is greater than DEFAULT_GEO_LOCATION_ID
        defaultSupportTicketShouldNotBeFound("geoLocationId.greaterThan=" + DEFAULT_GEO_LOCATION_ID);

        // Get all the supportTicketList where geoLocationId is greater than SMALLER_GEO_LOCATION_ID
        defaultSupportTicketShouldBeFound("geoLocationId.greaterThan=" + SMALLER_GEO_LOCATION_ID);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByMessagesIsEqualToSomething() throws Exception {
        TicketMessage messages;
        if (TestUtil.findAll(em, TicketMessage.class).isEmpty()) {
            supportTicketRepository.saveAndFlush(supportTicket);
            messages = TicketMessageResourceIT.createEntity(em);
        } else {
            messages = TestUtil.findAll(em, TicketMessage.class).get(0);
        }
        em.persist(messages);
        em.flush();
        supportTicket.addMessages(messages);
        supportTicketRepository.saveAndFlush(supportTicket);
        Long messagesId = messages.getId();

        // Get all the supportTicketList where messages equals to messagesId
        defaultSupportTicketShouldBeFound("messagesId.equals=" + messagesId);

        // Get all the supportTicketList where messages equals to (messagesId + 1)
        defaultSupportTicketShouldNotBeFound("messagesId.equals=" + (messagesId + 1));
    }

    @Test
    @Transactional
    void getAllSupportTicketsByEscalationsIsEqualToSomething() throws Exception {
        TicketEscalation escalations;
        if (TestUtil.findAll(em, TicketEscalation.class).isEmpty()) {
            supportTicketRepository.saveAndFlush(supportTicket);
            escalations = TicketEscalationResourceIT.createEntity(em);
        } else {
            escalations = TestUtil.findAll(em, TicketEscalation.class).get(0);
        }
        em.persist(escalations);
        em.flush();
        supportTicket.addEscalations(escalations);
        supportTicketRepository.saveAndFlush(supportTicket);
        Long escalationsId = escalations.getId();

        // Get all the supportTicketList where escalations equals to escalationsId
        defaultSupportTicketShouldBeFound("escalationsId.equals=" + escalationsId);

        // Get all the supportTicketList where escalations equals to (escalationsId + 1)
        defaultSupportTicketShouldNotBeFound("escalationsId.equals=" + (escalationsId + 1));
    }

    @Test
    @Transactional
    void getAllSupportTicketsByCreatedByIsEqualToSomething() throws Exception {
        User createdBy;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            supportTicketRepository.saveAndFlush(supportTicket);
            createdBy = UserResourceIT.createEntity(em);
        } else {
            createdBy = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(createdBy);
        em.flush();
        supportTicket.setCreatedBy(createdBy);
        supportTicketRepository.saveAndFlush(supportTicket);
        Long createdById = createdBy.getId();

        // Get all the supportTicketList where createdBy equals to createdById
        defaultSupportTicketShouldBeFound("createdById.equals=" + createdById);

        // Get all the supportTicketList where createdBy equals to (createdById + 1)
        defaultSupportTicketShouldNotBeFound("createdById.equals=" + (createdById + 1));
    }

    @Test
    @Transactional
    void getAllSupportTicketsByAssignedAgentIsEqualToSomething() throws Exception {
        SupportAgent assignedAgent;
        if (TestUtil.findAll(em, SupportAgent.class).isEmpty()) {
            supportTicketRepository.saveAndFlush(supportTicket);
            assignedAgent = SupportAgentResourceIT.createEntity(em);
        } else {
            assignedAgent = TestUtil.findAll(em, SupportAgent.class).get(0);
        }
        em.persist(assignedAgent);
        em.flush();
        supportTicket.setAssignedAgent(assignedAgent);
        supportTicketRepository.saveAndFlush(supportTicket);
        Long assignedAgentId = assignedAgent.getId();

        // Get all the supportTicketList where assignedAgent equals to assignedAgentId
        defaultSupportTicketShouldBeFound("assignedAgentId.equals=" + assignedAgentId);

        // Get all the supportTicketList where assignedAgent equals to (assignedAgentId + 1)
        defaultSupportTicketShouldNotBeFound("assignedAgentId.equals=" + (assignedAgentId + 1));
    }

    @Test
    @Transactional
    void getAllSupportTicketsByAssignedTeamIsEqualToSomething() throws Exception {
        SupportTeam assignedTeam;
        if (TestUtil.findAll(em, SupportTeam.class).isEmpty()) {
            supportTicketRepository.saveAndFlush(supportTicket);
            assignedTeam = SupportTeamResourceIT.createEntity(em);
        } else {
            assignedTeam = TestUtil.findAll(em, SupportTeam.class).get(0);
        }
        em.persist(assignedTeam);
        em.flush();
        supportTicket.setAssignedTeam(assignedTeam);
        supportTicketRepository.saveAndFlush(supportTicket);
        Long assignedTeamId = assignedTeam.getId();

        // Get all the supportTicketList where assignedTeam equals to assignedTeamId
        defaultSupportTicketShouldBeFound("assignedTeamId.equals=" + assignedTeamId);

        // Get all the supportTicketList where assignedTeam equals to (assignedTeamId + 1)
        defaultSupportTicketShouldNotBeFound("assignedTeamId.equals=" + (assignedTeamId + 1));
    }

    @Test
    @Transactional
    void getAllSupportTicketsByCustomerIsEqualToSomething() throws Exception {
        UserProfile customer;
        if (TestUtil.findAll(em, UserProfile.class).isEmpty()) {
            supportTicketRepository.saveAndFlush(supportTicket);
            customer = UserProfileResourceIT.createEntity(em);
        } else {
            customer = TestUtil.findAll(em, UserProfile.class).get(0);
        }
        em.persist(customer);
        em.flush();
        supportTicket.setCustomer(customer);
        supportTicketRepository.saveAndFlush(supportTicket);
        Long customerId = customer.getId();

        // Get all the supportTicketList where customer equals to customerId
        defaultSupportTicketShouldBeFound("customerId.equals=" + customerId);

        // Get all the supportTicketList where customer equals to (customerId + 1)
        defaultSupportTicketShouldNotBeFound("customerId.equals=" + (customerId + 1));
    }

    @Test
    @Transactional
    void getAllSupportTicketsByProductIsEqualToSomething() throws Exception {
        Product product;
        if (TestUtil.findAll(em, Product.class).isEmpty()) {
            supportTicketRepository.saveAndFlush(supportTicket);
            product = ProductResourceIT.createEntity(em);
        } else {
            product = TestUtil.findAll(em, Product.class).get(0);
        }
        em.persist(product);
        em.flush();
        supportTicket.setProduct(product);
        supportTicketRepository.saveAndFlush(supportTicket);
        Long productId = product.getId();

        // Get all the supportTicketList where product equals to productId
        defaultSupportTicketShouldBeFound("productId.equals=" + productId);

        // Get all the supportTicketList where product equals to (productId + 1)
        defaultSupportTicketShouldNotBeFound("productId.equals=" + (productId + 1));
    }

    @Test
    @Transactional
    void getAllSupportTicketsByOrderIsEqualToSomething() throws Exception {
        Order order;
        if (TestUtil.findAll(em, Order.class).isEmpty()) {
            supportTicketRepository.saveAndFlush(supportTicket);
            order = OrderResourceIT.createEntity(em);
        } else {
            order = TestUtil.findAll(em, Order.class).get(0);
        }
        em.persist(order);
        em.flush();
        supportTicket.setOrder(order);
        supportTicketRepository.saveAndFlush(supportTicket);
        Long orderId = order.getId();

        // Get all the supportTicketList where order equals to orderId
        defaultSupportTicketShouldBeFound("orderId.equals=" + orderId);

        // Get all the supportTicketList where order equals to (orderId + 1)
        defaultSupportTicketShouldNotBeFound("orderId.equals=" + (orderId + 1));
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultSupportTicketShouldBeFound(String filter) throws Exception {
        restSupportTicketMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(supportTicket.getId().intValue())))
            .andExpect(jsonPath("$.[*].ticketNumber").value(hasItem(DEFAULT_TICKET_NUMBER)))
            .andExpect(jsonPath("$.[*].subject").value(hasItem(DEFAULT_SUBJECT)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].priority").value(hasItem(DEFAULT_PRIORITY.toString())))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].category").value(hasItem(DEFAULT_CATEGORY.toString())))
            .andExpect(jsonPath("$.[*].subCategory").value(hasItem(DEFAULT_SUB_CATEGORY)))
            .andExpect(jsonPath("$.[*].source").value(hasItem(DEFAULT_SOURCE.toString())))
            .andExpect(jsonPath("$.[*].estimatedResolutionTime").value(hasItem(DEFAULT_ESTIMATED_RESOLUTION_TIME.toString())))
            .andExpect(jsonPath("$.[*].actualResolutionTime").value(hasItem(DEFAULT_ACTUAL_RESOLUTION_TIME.toString())))
            .andExpect(jsonPath("$.[*].customerSatisfactionRating").value(hasItem(DEFAULT_CUSTOMER_SATISFACTION_RATING)))
            .andExpect(jsonPath("$.[*].customerFeedback").value(hasItem(DEFAULT_CUSTOMER_FEEDBACK)))
            .andExpect(jsonPath("$.[*].internalNotes").value(hasItem(DEFAULT_INTERNAL_NOTES)))
            .andExpect(jsonPath("$.[*].tags").value(hasItem(DEFAULT_TAGS)))
            .andExpect(jsonPath("$.[*].attachments").value(hasItem(DEFAULT_ATTACHMENTS)))
            .andExpect(jsonPath("$.[*].escalationLevel").value(hasItem(DEFAULT_ESCALATION_LEVEL)))
            .andExpect(jsonPath("$.[*].isEscalated").value(hasItem(DEFAULT_IS_ESCALATED.booleanValue())))
            .andExpect(jsonPath("$.[*].lastActivity").value(hasItem(DEFAULT_LAST_ACTIVITY.toString())))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].updatedDate").value(hasItem(DEFAULT_UPDATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].resolvedDate").value(hasItem(DEFAULT_RESOLVED_DATE.toString())))
            .andExpect(jsonPath("$.[*].closedDate").value(hasItem(DEFAULT_CLOSED_DATE.toString())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].geoLocationId").value(hasItem(DEFAULT_GEO_LOCATION_ID.intValue())));

        // Check, that the count call also returns 1
        restSupportTicketMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultSupportTicketShouldNotBeFound(String filter) throws Exception {
        restSupportTicketMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restSupportTicketMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingSupportTicket() throws Exception {
        // Get the supportTicket
        restSupportTicketMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingSupportTicket() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        int databaseSizeBeforeUpdate = supportTicketRepository.findAll().size();
        supportTicketSearchRepository.save(supportTicket);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());

        // Update the supportTicket
        SupportTicket updatedSupportTicket = supportTicketRepository.findById(supportTicket.getId()).get();
        // Disconnect from session so that the updates on updatedSupportTicket are not directly saved in db
        em.detach(updatedSupportTicket);
        updatedSupportTicket
            .ticketNumber(UPDATED_TICKET_NUMBER)
            .subject(UPDATED_SUBJECT)
            .description(UPDATED_DESCRIPTION)
            .priority(UPDATED_PRIORITY)
            .status(UPDATED_STATUS)
            .category(UPDATED_CATEGORY)
            .subCategory(UPDATED_SUB_CATEGORY)
            .source(UPDATED_SOURCE)
            .estimatedResolutionTime(UPDATED_ESTIMATED_RESOLUTION_TIME)
            .actualResolutionTime(UPDATED_ACTUAL_RESOLUTION_TIME)
            .customerSatisfactionRating(UPDATED_CUSTOMER_SATISFACTION_RATING)
            .customerFeedback(UPDATED_CUSTOMER_FEEDBACK)
            .internalNotes(UPDATED_INTERNAL_NOTES)
            .tags(UPDATED_TAGS)
            .attachments(UPDATED_ATTACHMENTS)
            .escalationLevel(UPDATED_ESCALATION_LEVEL)
            .isEscalated(UPDATED_IS_ESCALATED)
            .lastActivity(UPDATED_LAST_ACTIVITY)
            .createdDate(UPDATED_CREATED_DATE)
            .updatedDate(UPDATED_UPDATED_DATE)
            .resolvedDate(UPDATED_RESOLVED_DATE)
            .closedDate(UPDATED_CLOSED_DATE)
            .isActive(UPDATED_IS_ACTIVE)
            .geoLocationId(UPDATED_GEO_LOCATION_ID);
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(updatedSupportTicket);

        restSupportTicketMockMvc
            .perform(
                put(ENTITY_API_URL_ID, supportTicketDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(supportTicketDTO))
            )
            .andExpect(status().isOk());

        // Validate the SupportTicket in the database
        List<SupportTicket> supportTicketList = supportTicketRepository.findAll();
        assertThat(supportTicketList).hasSize(databaseSizeBeforeUpdate);
        SupportTicket testSupportTicket = supportTicketList.get(supportTicketList.size() - 1);
        assertThat(testSupportTicket.getTicketNumber()).isEqualTo(UPDATED_TICKET_NUMBER);
        assertThat(testSupportTicket.getSubject()).isEqualTo(UPDATED_SUBJECT);
        assertThat(testSupportTicket.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testSupportTicket.getPriority()).isEqualTo(UPDATED_PRIORITY);
        assertThat(testSupportTicket.getStatus()).isEqualTo(UPDATED_STATUS);
        assertThat(testSupportTicket.getCategory()).isEqualTo(UPDATED_CATEGORY);
        assertThat(testSupportTicket.getSubCategory()).isEqualTo(UPDATED_SUB_CATEGORY);
        assertThat(testSupportTicket.getSource()).isEqualTo(UPDATED_SOURCE);
        assertThat(testSupportTicket.getEstimatedResolutionTime()).isEqualTo(UPDATED_ESTIMATED_RESOLUTION_TIME);
        assertThat(testSupportTicket.getActualResolutionTime()).isEqualTo(UPDATED_ACTUAL_RESOLUTION_TIME);
        assertThat(testSupportTicket.getCustomerSatisfactionRating()).isEqualTo(UPDATED_CUSTOMER_SATISFACTION_RATING);
        assertThat(testSupportTicket.getCustomerFeedback()).isEqualTo(UPDATED_CUSTOMER_FEEDBACK);
        assertThat(testSupportTicket.getInternalNotes()).isEqualTo(UPDATED_INTERNAL_NOTES);
        assertThat(testSupportTicket.getTags()).isEqualTo(UPDATED_TAGS);
        assertThat(testSupportTicket.getAttachments()).isEqualTo(UPDATED_ATTACHMENTS);
        assertThat(testSupportTicket.getEscalationLevel()).isEqualTo(UPDATED_ESCALATION_LEVEL);
        assertThat(testSupportTicket.getIsEscalated()).isEqualTo(UPDATED_IS_ESCALATED);
        assertThat(testSupportTicket.getLastActivity()).isEqualTo(UPDATED_LAST_ACTIVITY);
        assertThat(testSupportTicket.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testSupportTicket.getUpdatedDate()).isEqualTo(UPDATED_UPDATED_DATE);
        assertThat(testSupportTicket.getResolvedDate()).isEqualTo(UPDATED_RESOLVED_DATE);
        assertThat(testSupportTicket.getClosedDate()).isEqualTo(UPDATED_CLOSED_DATE);
        assertThat(testSupportTicket.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testSupportTicket.getGeoLocationId()).isEqualTo(UPDATED_GEO_LOCATION_ID);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<SupportTicket> supportTicketSearchList = IterableUtils.toList(supportTicketSearchRepository.findAll());
                SupportTicket testSupportTicketSearch = supportTicketSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testSupportTicketSearch.getTicketNumber()).isEqualTo(UPDATED_TICKET_NUMBER);
                assertThat(testSupportTicketSearch.getSubject()).isEqualTo(UPDATED_SUBJECT);
                assertThat(testSupportTicketSearch.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
                assertThat(testSupportTicketSearch.getPriority()).isEqualTo(UPDATED_PRIORITY);
                assertThat(testSupportTicketSearch.getStatus()).isEqualTo(UPDATED_STATUS);
                assertThat(testSupportTicketSearch.getCategory()).isEqualTo(UPDATED_CATEGORY);
                assertThat(testSupportTicketSearch.getSubCategory()).isEqualTo(UPDATED_SUB_CATEGORY);
                assertThat(testSupportTicketSearch.getSource()).isEqualTo(UPDATED_SOURCE);
                assertThat(testSupportTicketSearch.getEstimatedResolutionTime()).isEqualTo(UPDATED_ESTIMATED_RESOLUTION_TIME);
                assertThat(testSupportTicketSearch.getActualResolutionTime()).isEqualTo(UPDATED_ACTUAL_RESOLUTION_TIME);
                assertThat(testSupportTicketSearch.getCustomerSatisfactionRating()).isEqualTo(UPDATED_CUSTOMER_SATISFACTION_RATING);
                assertThat(testSupportTicketSearch.getCustomerFeedback()).isEqualTo(UPDATED_CUSTOMER_FEEDBACK);
                assertThat(testSupportTicketSearch.getInternalNotes()).isEqualTo(UPDATED_INTERNAL_NOTES);
                assertThat(testSupportTicketSearch.getTags()).isEqualTo(UPDATED_TAGS);
                assertThat(testSupportTicketSearch.getAttachments()).isEqualTo(UPDATED_ATTACHMENTS);
                assertThat(testSupportTicketSearch.getEscalationLevel()).isEqualTo(UPDATED_ESCALATION_LEVEL);
                assertThat(testSupportTicketSearch.getIsEscalated()).isEqualTo(UPDATED_IS_ESCALATED);
                assertThat(testSupportTicketSearch.getLastActivity()).isEqualTo(UPDATED_LAST_ACTIVITY);
                assertThat(testSupportTicketSearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testSupportTicketSearch.getUpdatedDate()).isEqualTo(UPDATED_UPDATED_DATE);
                assertThat(testSupportTicketSearch.getResolvedDate()).isEqualTo(UPDATED_RESOLVED_DATE);
                assertThat(testSupportTicketSearch.getClosedDate()).isEqualTo(UPDATED_CLOSED_DATE);
                assertThat(testSupportTicketSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testSupportTicketSearch.getGeoLocationId()).isEqualTo(UPDATED_GEO_LOCATION_ID);
            });
    }

    @Test
    @Transactional
    void putNonExistingSupportTicket() throws Exception {
        int databaseSizeBeforeUpdate = supportTicketRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        supportTicket.setId(count.incrementAndGet());

        // Create the SupportTicket
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(supportTicket);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSupportTicketMockMvc
            .perform(
                put(ENTITY_API_URL_ID, supportTicketDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(supportTicketDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SupportTicket in the database
        List<SupportTicket> supportTicketList = supportTicketRepository.findAll();
        assertThat(supportTicketList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchSupportTicket() throws Exception {
        int databaseSizeBeforeUpdate = supportTicketRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        supportTicket.setId(count.incrementAndGet());

        // Create the SupportTicket
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(supportTicket);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSupportTicketMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(supportTicketDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SupportTicket in the database
        List<SupportTicket> supportTicketList = supportTicketRepository.findAll();
        assertThat(supportTicketList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamSupportTicket() throws Exception {
        int databaseSizeBeforeUpdate = supportTicketRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        supportTicket.setId(count.incrementAndGet());

        // Create the SupportTicket
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(supportTicket);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSupportTicketMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportTicketDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the SupportTicket in the database
        List<SupportTicket> supportTicketList = supportTicketRepository.findAll();
        assertThat(supportTicketList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateSupportTicketWithPatch() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        int databaseSizeBeforeUpdate = supportTicketRepository.findAll().size();

        // Update the supportTicket using partial update
        SupportTicket partialUpdatedSupportTicket = new SupportTicket();
        partialUpdatedSupportTicket.setId(supportTicket.getId());

        partialUpdatedSupportTicket
            .status(UPDATED_STATUS)
            .category(UPDATED_CATEGORY)
            .source(UPDATED_SOURCE)
            .customerSatisfactionRating(UPDATED_CUSTOMER_SATISFACTION_RATING)
            .customerFeedback(UPDATED_CUSTOMER_FEEDBACK)
            .tags(UPDATED_TAGS)
            .createdDate(UPDATED_CREATED_DATE)
            .resolvedDate(UPDATED_RESOLVED_DATE)
            .geoLocationId(UPDATED_GEO_LOCATION_ID);

        restSupportTicketMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSupportTicket.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedSupportTicket))
            )
            .andExpect(status().isOk());

        // Validate the SupportTicket in the database
        List<SupportTicket> supportTicketList = supportTicketRepository.findAll();
        assertThat(supportTicketList).hasSize(databaseSizeBeforeUpdate);
        SupportTicket testSupportTicket = supportTicketList.get(supportTicketList.size() - 1);
        assertThat(testSupportTicket.getTicketNumber()).isEqualTo(DEFAULT_TICKET_NUMBER);
        assertThat(testSupportTicket.getSubject()).isEqualTo(DEFAULT_SUBJECT);
        assertThat(testSupportTicket.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testSupportTicket.getPriority()).isEqualTo(DEFAULT_PRIORITY);
        assertThat(testSupportTicket.getStatus()).isEqualTo(UPDATED_STATUS);
        assertThat(testSupportTicket.getCategory()).isEqualTo(UPDATED_CATEGORY);
        assertThat(testSupportTicket.getSubCategory()).isEqualTo(DEFAULT_SUB_CATEGORY);
        assertThat(testSupportTicket.getSource()).isEqualTo(UPDATED_SOURCE);
        assertThat(testSupportTicket.getEstimatedResolutionTime()).isEqualTo(DEFAULT_ESTIMATED_RESOLUTION_TIME);
        assertThat(testSupportTicket.getActualResolutionTime()).isEqualTo(DEFAULT_ACTUAL_RESOLUTION_TIME);
        assertThat(testSupportTicket.getCustomerSatisfactionRating()).isEqualTo(UPDATED_CUSTOMER_SATISFACTION_RATING);
        assertThat(testSupportTicket.getCustomerFeedback()).isEqualTo(UPDATED_CUSTOMER_FEEDBACK);
        assertThat(testSupportTicket.getInternalNotes()).isEqualTo(DEFAULT_INTERNAL_NOTES);
        assertThat(testSupportTicket.getTags()).isEqualTo(UPDATED_TAGS);
        assertThat(testSupportTicket.getAttachments()).isEqualTo(DEFAULT_ATTACHMENTS);
        assertThat(testSupportTicket.getEscalationLevel()).isEqualTo(DEFAULT_ESCALATION_LEVEL);
        assertThat(testSupportTicket.getIsEscalated()).isEqualTo(DEFAULT_IS_ESCALATED);
        assertThat(testSupportTicket.getLastActivity()).isEqualTo(DEFAULT_LAST_ACTIVITY);
        assertThat(testSupportTicket.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testSupportTicket.getUpdatedDate()).isEqualTo(DEFAULT_UPDATED_DATE);
        assertThat(testSupportTicket.getResolvedDate()).isEqualTo(UPDATED_RESOLVED_DATE);
        assertThat(testSupportTicket.getClosedDate()).isEqualTo(DEFAULT_CLOSED_DATE);
        assertThat(testSupportTicket.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testSupportTicket.getGeoLocationId()).isEqualTo(UPDATED_GEO_LOCATION_ID);
    }

    @Test
    @Transactional
    void fullUpdateSupportTicketWithPatch() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);

        int databaseSizeBeforeUpdate = supportTicketRepository.findAll().size();

        // Update the supportTicket using partial update
        SupportTicket partialUpdatedSupportTicket = new SupportTicket();
        partialUpdatedSupportTicket.setId(supportTicket.getId());

        partialUpdatedSupportTicket
            .ticketNumber(UPDATED_TICKET_NUMBER)
            .subject(UPDATED_SUBJECT)
            .description(UPDATED_DESCRIPTION)
            .priority(UPDATED_PRIORITY)
            .status(UPDATED_STATUS)
            .category(UPDATED_CATEGORY)
            .subCategory(UPDATED_SUB_CATEGORY)
            .source(UPDATED_SOURCE)
            .estimatedResolutionTime(UPDATED_ESTIMATED_RESOLUTION_TIME)
            .actualResolutionTime(UPDATED_ACTUAL_RESOLUTION_TIME)
            .customerSatisfactionRating(UPDATED_CUSTOMER_SATISFACTION_RATING)
            .customerFeedback(UPDATED_CUSTOMER_FEEDBACK)
            .internalNotes(UPDATED_INTERNAL_NOTES)
            .tags(UPDATED_TAGS)
            .attachments(UPDATED_ATTACHMENTS)
            .escalationLevel(UPDATED_ESCALATION_LEVEL)
            .isEscalated(UPDATED_IS_ESCALATED)
            .lastActivity(UPDATED_LAST_ACTIVITY)
            .createdDate(UPDATED_CREATED_DATE)
            .updatedDate(UPDATED_UPDATED_DATE)
            .resolvedDate(UPDATED_RESOLVED_DATE)
            .closedDate(UPDATED_CLOSED_DATE)
            .isActive(UPDATED_IS_ACTIVE)
            .geoLocationId(UPDATED_GEO_LOCATION_ID);

        restSupportTicketMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSupportTicket.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedSupportTicket))
            )
            .andExpect(status().isOk());

        // Validate the SupportTicket in the database
        List<SupportTicket> supportTicketList = supportTicketRepository.findAll();
        assertThat(supportTicketList).hasSize(databaseSizeBeforeUpdate);
        SupportTicket testSupportTicket = supportTicketList.get(supportTicketList.size() - 1);
        assertThat(testSupportTicket.getTicketNumber()).isEqualTo(UPDATED_TICKET_NUMBER);
        assertThat(testSupportTicket.getSubject()).isEqualTo(UPDATED_SUBJECT);
        assertThat(testSupportTicket.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testSupportTicket.getPriority()).isEqualTo(UPDATED_PRIORITY);
        assertThat(testSupportTicket.getStatus()).isEqualTo(UPDATED_STATUS);
        assertThat(testSupportTicket.getCategory()).isEqualTo(UPDATED_CATEGORY);
        assertThat(testSupportTicket.getSubCategory()).isEqualTo(UPDATED_SUB_CATEGORY);
        assertThat(testSupportTicket.getSource()).isEqualTo(UPDATED_SOURCE);
        assertThat(testSupportTicket.getEstimatedResolutionTime()).isEqualTo(UPDATED_ESTIMATED_RESOLUTION_TIME);
        assertThat(testSupportTicket.getActualResolutionTime()).isEqualTo(UPDATED_ACTUAL_RESOLUTION_TIME);
        assertThat(testSupportTicket.getCustomerSatisfactionRating()).isEqualTo(UPDATED_CUSTOMER_SATISFACTION_RATING);
        assertThat(testSupportTicket.getCustomerFeedback()).isEqualTo(UPDATED_CUSTOMER_FEEDBACK);
        assertThat(testSupportTicket.getInternalNotes()).isEqualTo(UPDATED_INTERNAL_NOTES);
        assertThat(testSupportTicket.getTags()).isEqualTo(UPDATED_TAGS);
        assertThat(testSupportTicket.getAttachments()).isEqualTo(UPDATED_ATTACHMENTS);
        assertThat(testSupportTicket.getEscalationLevel()).isEqualTo(UPDATED_ESCALATION_LEVEL);
        assertThat(testSupportTicket.getIsEscalated()).isEqualTo(UPDATED_IS_ESCALATED);
        assertThat(testSupportTicket.getLastActivity()).isEqualTo(UPDATED_LAST_ACTIVITY);
        assertThat(testSupportTicket.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testSupportTicket.getUpdatedDate()).isEqualTo(UPDATED_UPDATED_DATE);
        assertThat(testSupportTicket.getResolvedDate()).isEqualTo(UPDATED_RESOLVED_DATE);
        assertThat(testSupportTicket.getClosedDate()).isEqualTo(UPDATED_CLOSED_DATE);
        assertThat(testSupportTicket.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testSupportTicket.getGeoLocationId()).isEqualTo(UPDATED_GEO_LOCATION_ID);
    }

    @Test
    @Transactional
    void patchNonExistingSupportTicket() throws Exception {
        int databaseSizeBeforeUpdate = supportTicketRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        supportTicket.setId(count.incrementAndGet());

        // Create the SupportTicket
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(supportTicket);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSupportTicketMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, supportTicketDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(supportTicketDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SupportTicket in the database
        List<SupportTicket> supportTicketList = supportTicketRepository.findAll();
        assertThat(supportTicketList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchSupportTicket() throws Exception {
        int databaseSizeBeforeUpdate = supportTicketRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        supportTicket.setId(count.incrementAndGet());

        // Create the SupportTicket
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(supportTicket);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSupportTicketMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(supportTicketDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SupportTicket in the database
        List<SupportTicket> supportTicketList = supportTicketRepository.findAll();
        assertThat(supportTicketList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamSupportTicket() throws Exception {
        int databaseSizeBeforeUpdate = supportTicketRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        supportTicket.setId(count.incrementAndGet());

        // Create the SupportTicket
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(supportTicket);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSupportTicketMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(supportTicketDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the SupportTicket in the database
        List<SupportTicket> supportTicketList = supportTicketRepository.findAll();
        assertThat(supportTicketList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteSupportTicket() throws Exception {
        // Initialize the database
        supportTicketRepository.saveAndFlush(supportTicket);
        supportTicketRepository.save(supportTicket);
        supportTicketSearchRepository.save(supportTicket);

        int databaseSizeBeforeDelete = supportTicketRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the supportTicket
        restSupportTicketMockMvc
            .perform(delete(ENTITY_API_URL_ID, supportTicket.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<SupportTicket> supportTicketList = supportTicketRepository.findAll();
        assertThat(supportTicketList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportTicketSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchSupportTicket() throws Exception {
        // Initialize the database
        supportTicket = supportTicketRepository.saveAndFlush(supportTicket);
        supportTicketSearchRepository.save(supportTicket);

        // Search the supportTicket
        restSupportTicketMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + supportTicket.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(supportTicket.getId().intValue())))
            .andExpect(jsonPath("$.[*].ticketNumber").value(hasItem(DEFAULT_TICKET_NUMBER)))
            .andExpect(jsonPath("$.[*].subject").value(hasItem(DEFAULT_SUBJECT)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].priority").value(hasItem(DEFAULT_PRIORITY.toString())))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].category").value(hasItem(DEFAULT_CATEGORY.toString())))
            .andExpect(jsonPath("$.[*].subCategory").value(hasItem(DEFAULT_SUB_CATEGORY)))
            .andExpect(jsonPath("$.[*].source").value(hasItem(DEFAULT_SOURCE.toString())))
            .andExpect(jsonPath("$.[*].estimatedResolutionTime").value(hasItem(DEFAULT_ESTIMATED_RESOLUTION_TIME.toString())))
            .andExpect(jsonPath("$.[*].actualResolutionTime").value(hasItem(DEFAULT_ACTUAL_RESOLUTION_TIME.toString())))
            .andExpect(jsonPath("$.[*].customerSatisfactionRating").value(hasItem(DEFAULT_CUSTOMER_SATISFACTION_RATING)))
            .andExpect(jsonPath("$.[*].customerFeedback").value(hasItem(DEFAULT_CUSTOMER_FEEDBACK)))
            .andExpect(jsonPath("$.[*].internalNotes").value(hasItem(DEFAULT_INTERNAL_NOTES)))
            .andExpect(jsonPath("$.[*].tags").value(hasItem(DEFAULT_TAGS)))
            .andExpect(jsonPath("$.[*].attachments").value(hasItem(DEFAULT_ATTACHMENTS)))
            .andExpect(jsonPath("$.[*].escalationLevel").value(hasItem(DEFAULT_ESCALATION_LEVEL)))
            .andExpect(jsonPath("$.[*].isEscalated").value(hasItem(DEFAULT_IS_ESCALATED.booleanValue())))
            .andExpect(jsonPath("$.[*].lastActivity").value(hasItem(DEFAULT_LAST_ACTIVITY.toString())))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].updatedDate").value(hasItem(DEFAULT_UPDATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].resolvedDate").value(hasItem(DEFAULT_RESOLVED_DATE.toString())))
            .andExpect(jsonPath("$.[*].closedDate").value(hasItem(DEFAULT_CLOSED_DATE.toString())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].geoLocationId").value(hasItem(DEFAULT_GEO_LOCATION_ID.intValue())));
    }
}
