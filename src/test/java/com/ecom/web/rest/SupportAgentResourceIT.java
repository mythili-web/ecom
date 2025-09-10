package com.ecom.web.rest;

import static com.ecom.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.ChatSession;
import com.ecom.domain.SupportAgent;
import com.ecom.domain.SupportMetrics;
import com.ecom.domain.SupportTeam;
import com.ecom.domain.SupportTicket;
import com.ecom.domain.User;
import com.ecom.domain.enumeration.AgentStatus;
import com.ecom.domain.enumeration.ShiftType;
import com.ecom.repository.SupportAgentRepository;
import com.ecom.repository.search.SupportAgentSearchRepository;
import com.ecom.service.SupportAgentService;
import com.ecom.service.criteria.SupportAgentCriteria;
import com.ecom.service.dto.SupportAgentDTO;
import com.ecom.service.mapper.SupportAgentMapper;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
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
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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
 * Integration tests for the {@link SupportAgentResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class SupportAgentResourceIT {

    private static final String DEFAULT_FIRST_NAME = "AAAAAAAAAA";
    private static final String UPDATED_FIRST_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_LAST_NAME = "AAAAAAAAAA";
    private static final String UPDATED_LAST_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_EMAIL = "AAAAAAAAAA";
    private static final String UPDATED_EMAIL = "BBBBBBBBBB";

    private static final String DEFAULT_PHONE = "AAAAAAAAAA";
    private static final String UPDATED_PHONE = "BBBBBBBBBB";

    private static final String DEFAULT_SKILLS = "AAAAAAAAAA";
    private static final String UPDATED_SKILLS = "BBBBBBBBBB";

    private static final String DEFAULT_LANGUAGES = "AAAAAAAAAA";
    private static final String UPDATED_LANGUAGES = "BBBBBBBBBB";

    private static final String DEFAULT_SPECIALIZATIONS = "AAAAAAAAAA";
    private static final String UPDATED_SPECIALIZATIONS = "BBBBBBBBBB";

    private static final Integer DEFAULT_MAX_CONCURRENT_TICKETS = 1;
    private static final Integer UPDATED_MAX_CONCURRENT_TICKETS = 2;
    private static final Integer SMALLER_MAX_CONCURRENT_TICKETS = 1 - 1;

    private static final Integer DEFAULT_CURRENT_TICKET_COUNT = 0;
    private static final Integer UPDATED_CURRENT_TICKET_COUNT = 1;
    private static final Integer SMALLER_CURRENT_TICKET_COUNT = 0 - 1;

    private static final AgentStatus DEFAULT_STATUS = AgentStatus.AVAILABLE;
    private static final AgentStatus UPDATED_STATUS = AgentStatus.BUSY;

    private static final ShiftType DEFAULT_SHIFT = ShiftType.MORNING;
    private static final ShiftType UPDATED_SHIFT = ShiftType.AFTERNOON;

    private static final String DEFAULT_TIMEZONE = "AAAAAAAAAA";
    private static final String UPDATED_TIMEZONE = "BBBBBBBBBB";

    private static final BigDecimal DEFAULT_AVERAGE_RESOLUTION_TIME = new BigDecimal(1);
    private static final BigDecimal UPDATED_AVERAGE_RESOLUTION_TIME = new BigDecimal(2);
    private static final BigDecimal SMALLER_AVERAGE_RESOLUTION_TIME = new BigDecimal(1 - 1);

    private static final BigDecimal DEFAULT_CUSTOMER_SATISFACTION_RATING = new BigDecimal(0);
    private static final BigDecimal UPDATED_CUSTOMER_SATISFACTION_RATING = new BigDecimal(1);
    private static final BigDecimal SMALLER_CUSTOMER_SATISFACTION_RATING = new BigDecimal(0 - 1);

    private static final Integer DEFAULT_TOTAL_TICKETS_RESOLVED = 0;
    private static final Integer UPDATED_TOTAL_TICKETS_RESOLVED = 1;
    private static final Integer SMALLER_TOTAL_TICKETS_RESOLVED = 0 - 1;

    private static final BigDecimal DEFAULT_ESCALATION_RATE = new BigDecimal(0);
    private static final BigDecimal UPDATED_ESCALATION_RATE = new BigDecimal(1);
    private static final BigDecimal SMALLER_ESCALATION_RATE = new BigDecimal(0 - 1);

    private static final LocalDate DEFAULT_HIRE_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_HIRE_DATE = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_HIRE_DATE = LocalDate.ofEpochDay(-1L);

    private static final Instant DEFAULT_LAST_LOGIN_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_LAST_LOGIN_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Boolean DEFAULT_IS_ONLINE = false;
    private static final Boolean UPDATED_IS_ONLINE = true;

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_UPDATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_UPDATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_GEO_LOCATION_IDS = "AAAAAAAAAA";
    private static final String UPDATED_GEO_LOCATION_IDS = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/support-agents";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/support-agents";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private SupportAgentRepository supportAgentRepository;

    @Mock
    private SupportAgentRepository supportAgentRepositoryMock;

    @Autowired
    private SupportAgentMapper supportAgentMapper;

    @Mock
    private SupportAgentService supportAgentServiceMock;

    @Autowired
    private SupportAgentSearchRepository supportAgentSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restSupportAgentMockMvc;

    private SupportAgent supportAgent;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SupportAgent createEntity(EntityManager em) {
        SupportAgent supportAgent = new SupportAgent()
            .firstName(DEFAULT_FIRST_NAME)
            .lastName(DEFAULT_LAST_NAME)
            .email(DEFAULT_EMAIL)
            .phone(DEFAULT_PHONE)
            .skills(DEFAULT_SKILLS)
            .languages(DEFAULT_LANGUAGES)
            .specializations(DEFAULT_SPECIALIZATIONS)
            .maxConcurrentTickets(DEFAULT_MAX_CONCURRENT_TICKETS)
            .currentTicketCount(DEFAULT_CURRENT_TICKET_COUNT)
            .status(DEFAULT_STATUS)
            .shift(DEFAULT_SHIFT)
            .timezone(DEFAULT_TIMEZONE)
            .averageResolutionTime(DEFAULT_AVERAGE_RESOLUTION_TIME)
            .customerSatisfactionRating(DEFAULT_CUSTOMER_SATISFACTION_RATING)
            .totalTicketsResolved(DEFAULT_TOTAL_TICKETS_RESOLVED)
            .escalationRate(DEFAULT_ESCALATION_RATE)
            .hireDate(DEFAULT_HIRE_DATE)
            .lastLoginDate(DEFAULT_LAST_LOGIN_DATE)
            .isOnline(DEFAULT_IS_ONLINE)
            .isActive(DEFAULT_IS_ACTIVE)
            .createdDate(DEFAULT_CREATED_DATE)
            .updatedDate(DEFAULT_UPDATED_DATE)
            .geoLocationIds(DEFAULT_GEO_LOCATION_IDS);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        supportAgent.setCreatedBy(user);
        return supportAgent;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SupportAgent createUpdatedEntity(EntityManager em) {
        SupportAgent supportAgent = new SupportAgent()
            .firstName(UPDATED_FIRST_NAME)
            .lastName(UPDATED_LAST_NAME)
            .email(UPDATED_EMAIL)
            .phone(UPDATED_PHONE)
            .skills(UPDATED_SKILLS)
            .languages(UPDATED_LANGUAGES)
            .specializations(UPDATED_SPECIALIZATIONS)
            .maxConcurrentTickets(UPDATED_MAX_CONCURRENT_TICKETS)
            .currentTicketCount(UPDATED_CURRENT_TICKET_COUNT)
            .status(UPDATED_STATUS)
            .shift(UPDATED_SHIFT)
            .timezone(UPDATED_TIMEZONE)
            .averageResolutionTime(UPDATED_AVERAGE_RESOLUTION_TIME)
            .customerSatisfactionRating(UPDATED_CUSTOMER_SATISFACTION_RATING)
            .totalTicketsResolved(UPDATED_TOTAL_TICKETS_RESOLVED)
            .escalationRate(UPDATED_ESCALATION_RATE)
            .hireDate(UPDATED_HIRE_DATE)
            .lastLoginDate(UPDATED_LAST_LOGIN_DATE)
            .isOnline(UPDATED_IS_ONLINE)
            .isActive(UPDATED_IS_ACTIVE)
            .createdDate(UPDATED_CREATED_DATE)
            .updatedDate(UPDATED_UPDATED_DATE)
            .geoLocationIds(UPDATED_GEO_LOCATION_IDS);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        supportAgent.setCreatedBy(user);
        return supportAgent;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        supportAgentSearchRepository.deleteAll();
        assertThat(supportAgentSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        supportAgent = createEntity(em);
    }

    @Test
    @Transactional
    void createSupportAgent() throws Exception {
        int databaseSizeBeforeCreate = supportAgentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        // Create the SupportAgent
        SupportAgentDTO supportAgentDTO = supportAgentMapper.toDto(supportAgent);
        restSupportAgentMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportAgentDTO))
            )
            .andExpect(status().isCreated());

        // Validate the SupportAgent in the database
        List<SupportAgent> supportAgentList = supportAgentRepository.findAll();
        assertThat(supportAgentList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        SupportAgent testSupportAgent = supportAgentList.get(supportAgentList.size() - 1);
        assertThat(testSupportAgent.getFirstName()).isEqualTo(DEFAULT_FIRST_NAME);
        assertThat(testSupportAgent.getLastName()).isEqualTo(DEFAULT_LAST_NAME);
        assertThat(testSupportAgent.getEmail()).isEqualTo(DEFAULT_EMAIL);
        assertThat(testSupportAgent.getPhone()).isEqualTo(DEFAULT_PHONE);
        assertThat(testSupportAgent.getSkills()).isEqualTo(DEFAULT_SKILLS);
        assertThat(testSupportAgent.getLanguages()).isEqualTo(DEFAULT_LANGUAGES);
        assertThat(testSupportAgent.getSpecializations()).isEqualTo(DEFAULT_SPECIALIZATIONS);
        assertThat(testSupportAgent.getMaxConcurrentTickets()).isEqualTo(DEFAULT_MAX_CONCURRENT_TICKETS);
        assertThat(testSupportAgent.getCurrentTicketCount()).isEqualTo(DEFAULT_CURRENT_TICKET_COUNT);
        assertThat(testSupportAgent.getStatus()).isEqualTo(DEFAULT_STATUS);
        assertThat(testSupportAgent.getShift()).isEqualTo(DEFAULT_SHIFT);
        assertThat(testSupportAgent.getTimezone()).isEqualTo(DEFAULT_TIMEZONE);
        assertThat(testSupportAgent.getAverageResolutionTime()).isEqualByComparingTo(DEFAULT_AVERAGE_RESOLUTION_TIME);
        assertThat(testSupportAgent.getCustomerSatisfactionRating()).isEqualByComparingTo(DEFAULT_CUSTOMER_SATISFACTION_RATING);
        assertThat(testSupportAgent.getTotalTicketsResolved()).isEqualTo(DEFAULT_TOTAL_TICKETS_RESOLVED);
        assertThat(testSupportAgent.getEscalationRate()).isEqualByComparingTo(DEFAULT_ESCALATION_RATE);
        assertThat(testSupportAgent.getHireDate()).isEqualTo(DEFAULT_HIRE_DATE);
        assertThat(testSupportAgent.getLastLoginDate()).isEqualTo(DEFAULT_LAST_LOGIN_DATE);
        assertThat(testSupportAgent.getIsOnline()).isEqualTo(DEFAULT_IS_ONLINE);
        assertThat(testSupportAgent.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testSupportAgent.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testSupportAgent.getUpdatedDate()).isEqualTo(DEFAULT_UPDATED_DATE);
        assertThat(testSupportAgent.getGeoLocationIds()).isEqualTo(DEFAULT_GEO_LOCATION_IDS);
    }

    @Test
    @Transactional
    void createSupportAgentWithExistingId() throws Exception {
        // Create the SupportAgent with an existing ID
        supportAgent.setId(1L);
        SupportAgentDTO supportAgentDTO = supportAgentMapper.toDto(supportAgent);

        int databaseSizeBeforeCreate = supportAgentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restSupportAgentMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportAgentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SupportAgent in the database
        List<SupportAgent> supportAgentList = supportAgentRepository.findAll();
        assertThat(supportAgentList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkFirstNameIsRequired() throws Exception {
        int databaseSizeBeforeTest = supportAgentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        // set the field null
        supportAgent.setFirstName(null);

        // Create the SupportAgent, which fails.
        SupportAgentDTO supportAgentDTO = supportAgentMapper.toDto(supportAgent);

        restSupportAgentMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportAgentDTO))
            )
            .andExpect(status().isBadRequest());

        List<SupportAgent> supportAgentList = supportAgentRepository.findAll();
        assertThat(supportAgentList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkLastNameIsRequired() throws Exception {
        int databaseSizeBeforeTest = supportAgentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        // set the field null
        supportAgent.setLastName(null);

        // Create the SupportAgent, which fails.
        SupportAgentDTO supportAgentDTO = supportAgentMapper.toDto(supportAgent);

        restSupportAgentMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportAgentDTO))
            )
            .andExpect(status().isBadRequest());

        List<SupportAgent> supportAgentList = supportAgentRepository.findAll();
        assertThat(supportAgentList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkEmailIsRequired() throws Exception {
        int databaseSizeBeforeTest = supportAgentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        // set the field null
        supportAgent.setEmail(null);

        // Create the SupportAgent, which fails.
        SupportAgentDTO supportAgentDTO = supportAgentMapper.toDto(supportAgent);

        restSupportAgentMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportAgentDTO))
            )
            .andExpect(status().isBadRequest());

        List<SupportAgent> supportAgentList = supportAgentRepository.findAll();
        assertThat(supportAgentList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        int databaseSizeBeforeTest = supportAgentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        // set the field null
        supportAgent.setStatus(null);

        // Create the SupportAgent, which fails.
        SupportAgentDTO supportAgentDTO = supportAgentMapper.toDto(supportAgent);

        restSupportAgentMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportAgentDTO))
            )
            .andExpect(status().isBadRequest());

        List<SupportAgent> supportAgentList = supportAgentRepository.findAll();
        assertThat(supportAgentList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkShiftIsRequired() throws Exception {
        int databaseSizeBeforeTest = supportAgentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        // set the field null
        supportAgent.setShift(null);

        // Create the SupportAgent, which fails.
        SupportAgentDTO supportAgentDTO = supportAgentMapper.toDto(supportAgent);

        restSupportAgentMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportAgentDTO))
            )
            .andExpect(status().isBadRequest());

        List<SupportAgent> supportAgentList = supportAgentRepository.findAll();
        assertThat(supportAgentList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsOnlineIsRequired() throws Exception {
        int databaseSizeBeforeTest = supportAgentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        // set the field null
        supportAgent.setIsOnline(null);

        // Create the SupportAgent, which fails.
        SupportAgentDTO supportAgentDTO = supportAgentMapper.toDto(supportAgent);

        restSupportAgentMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportAgentDTO))
            )
            .andExpect(status().isBadRequest());

        List<SupportAgent> supportAgentList = supportAgentRepository.findAll();
        assertThat(supportAgentList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = supportAgentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        // set the field null
        supportAgent.setIsActive(null);

        // Create the SupportAgent, which fails.
        SupportAgentDTO supportAgentDTO = supportAgentMapper.toDto(supportAgent);

        restSupportAgentMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportAgentDTO))
            )
            .andExpect(status().isBadRequest());

        List<SupportAgent> supportAgentList = supportAgentRepository.findAll();
        assertThat(supportAgentList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = supportAgentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        // set the field null
        supportAgent.setCreatedDate(null);

        // Create the SupportAgent, which fails.
        SupportAgentDTO supportAgentDTO = supportAgentMapper.toDto(supportAgent);

        restSupportAgentMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportAgentDTO))
            )
            .andExpect(status().isBadRequest());

        List<SupportAgent> supportAgentList = supportAgentRepository.findAll();
        assertThat(supportAgentList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllSupportAgents() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList
        restSupportAgentMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(supportAgent.getId().intValue())))
            .andExpect(jsonPath("$.[*].firstName").value(hasItem(DEFAULT_FIRST_NAME)))
            .andExpect(jsonPath("$.[*].lastName").value(hasItem(DEFAULT_LAST_NAME)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)))
            .andExpect(jsonPath("$.[*].phone").value(hasItem(DEFAULT_PHONE)))
            .andExpect(jsonPath("$.[*].skills").value(hasItem(DEFAULT_SKILLS)))
            .andExpect(jsonPath("$.[*].languages").value(hasItem(DEFAULT_LANGUAGES)))
            .andExpect(jsonPath("$.[*].specializations").value(hasItem(DEFAULT_SPECIALIZATIONS)))
            .andExpect(jsonPath("$.[*].maxConcurrentTickets").value(hasItem(DEFAULT_MAX_CONCURRENT_TICKETS)))
            .andExpect(jsonPath("$.[*].currentTicketCount").value(hasItem(DEFAULT_CURRENT_TICKET_COUNT)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].shift").value(hasItem(DEFAULT_SHIFT.toString())))
            .andExpect(jsonPath("$.[*].timezone").value(hasItem(DEFAULT_TIMEZONE)))
            .andExpect(jsonPath("$.[*].averageResolutionTime").value(hasItem(sameNumber(DEFAULT_AVERAGE_RESOLUTION_TIME))))
            .andExpect(jsonPath("$.[*].customerSatisfactionRating").value(hasItem(sameNumber(DEFAULT_CUSTOMER_SATISFACTION_RATING))))
            .andExpect(jsonPath("$.[*].totalTicketsResolved").value(hasItem(DEFAULT_TOTAL_TICKETS_RESOLVED)))
            .andExpect(jsonPath("$.[*].escalationRate").value(hasItem(sameNumber(DEFAULT_ESCALATION_RATE))))
            .andExpect(jsonPath("$.[*].hireDate").value(hasItem(DEFAULT_HIRE_DATE.toString())))
            .andExpect(jsonPath("$.[*].lastLoginDate").value(hasItem(DEFAULT_LAST_LOGIN_DATE.toString())))
            .andExpect(jsonPath("$.[*].isOnline").value(hasItem(DEFAULT_IS_ONLINE.booleanValue())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].updatedDate").value(hasItem(DEFAULT_UPDATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].geoLocationIds").value(hasItem(DEFAULT_GEO_LOCATION_IDS)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllSupportAgentsWithEagerRelationshipsIsEnabled() throws Exception {
        when(supportAgentServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restSupportAgentMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(supportAgentServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllSupportAgentsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(supportAgentServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restSupportAgentMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(supportAgentRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getSupportAgent() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get the supportAgent
        restSupportAgentMockMvc
            .perform(get(ENTITY_API_URL_ID, supportAgent.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(supportAgent.getId().intValue()))
            .andExpect(jsonPath("$.firstName").value(DEFAULT_FIRST_NAME))
            .andExpect(jsonPath("$.lastName").value(DEFAULT_LAST_NAME))
            .andExpect(jsonPath("$.email").value(DEFAULT_EMAIL))
            .andExpect(jsonPath("$.phone").value(DEFAULT_PHONE))
            .andExpect(jsonPath("$.skills").value(DEFAULT_SKILLS))
            .andExpect(jsonPath("$.languages").value(DEFAULT_LANGUAGES))
            .andExpect(jsonPath("$.specializations").value(DEFAULT_SPECIALIZATIONS))
            .andExpect(jsonPath("$.maxConcurrentTickets").value(DEFAULT_MAX_CONCURRENT_TICKETS))
            .andExpect(jsonPath("$.currentTicketCount").value(DEFAULT_CURRENT_TICKET_COUNT))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.shift").value(DEFAULT_SHIFT.toString()))
            .andExpect(jsonPath("$.timezone").value(DEFAULT_TIMEZONE))
            .andExpect(jsonPath("$.averageResolutionTime").value(sameNumber(DEFAULT_AVERAGE_RESOLUTION_TIME)))
            .andExpect(jsonPath("$.customerSatisfactionRating").value(sameNumber(DEFAULT_CUSTOMER_SATISFACTION_RATING)))
            .andExpect(jsonPath("$.totalTicketsResolved").value(DEFAULT_TOTAL_TICKETS_RESOLVED))
            .andExpect(jsonPath("$.escalationRate").value(sameNumber(DEFAULT_ESCALATION_RATE)))
            .andExpect(jsonPath("$.hireDate").value(DEFAULT_HIRE_DATE.toString()))
            .andExpect(jsonPath("$.lastLoginDate").value(DEFAULT_LAST_LOGIN_DATE.toString()))
            .andExpect(jsonPath("$.isOnline").value(DEFAULT_IS_ONLINE.booleanValue()))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.updatedDate").value(DEFAULT_UPDATED_DATE.toString()))
            .andExpect(jsonPath("$.geoLocationIds").value(DEFAULT_GEO_LOCATION_IDS));
    }

    @Test
    @Transactional
    void getSupportAgentsByIdFiltering() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        Long id = supportAgent.getId();

        defaultSupportAgentShouldBeFound("id.equals=" + id);
        defaultSupportAgentShouldNotBeFound("id.notEquals=" + id);

        defaultSupportAgentShouldBeFound("id.greaterThanOrEqual=" + id);
        defaultSupportAgentShouldNotBeFound("id.greaterThan=" + id);

        defaultSupportAgentShouldBeFound("id.lessThanOrEqual=" + id);
        defaultSupportAgentShouldNotBeFound("id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByFirstNameIsEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where firstName equals to DEFAULT_FIRST_NAME
        defaultSupportAgentShouldBeFound("firstName.equals=" + DEFAULT_FIRST_NAME);

        // Get all the supportAgentList where firstName equals to UPDATED_FIRST_NAME
        defaultSupportAgentShouldNotBeFound("firstName.equals=" + UPDATED_FIRST_NAME);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByFirstNameIsInShouldWork() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where firstName in DEFAULT_FIRST_NAME or UPDATED_FIRST_NAME
        defaultSupportAgentShouldBeFound("firstName.in=" + DEFAULT_FIRST_NAME + "," + UPDATED_FIRST_NAME);

        // Get all the supportAgentList where firstName equals to UPDATED_FIRST_NAME
        defaultSupportAgentShouldNotBeFound("firstName.in=" + UPDATED_FIRST_NAME);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByFirstNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where firstName is not null
        defaultSupportAgentShouldBeFound("firstName.specified=true");

        // Get all the supportAgentList where firstName is null
        defaultSupportAgentShouldNotBeFound("firstName.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportAgentsByFirstNameContainsSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where firstName contains DEFAULT_FIRST_NAME
        defaultSupportAgentShouldBeFound("firstName.contains=" + DEFAULT_FIRST_NAME);

        // Get all the supportAgentList where firstName contains UPDATED_FIRST_NAME
        defaultSupportAgentShouldNotBeFound("firstName.contains=" + UPDATED_FIRST_NAME);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByFirstNameNotContainsSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where firstName does not contain DEFAULT_FIRST_NAME
        defaultSupportAgentShouldNotBeFound("firstName.doesNotContain=" + DEFAULT_FIRST_NAME);

        // Get all the supportAgentList where firstName does not contain UPDATED_FIRST_NAME
        defaultSupportAgentShouldBeFound("firstName.doesNotContain=" + UPDATED_FIRST_NAME);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByLastNameIsEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where lastName equals to DEFAULT_LAST_NAME
        defaultSupportAgentShouldBeFound("lastName.equals=" + DEFAULT_LAST_NAME);

        // Get all the supportAgentList where lastName equals to UPDATED_LAST_NAME
        defaultSupportAgentShouldNotBeFound("lastName.equals=" + UPDATED_LAST_NAME);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByLastNameIsInShouldWork() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where lastName in DEFAULT_LAST_NAME or UPDATED_LAST_NAME
        defaultSupportAgentShouldBeFound("lastName.in=" + DEFAULT_LAST_NAME + "," + UPDATED_LAST_NAME);

        // Get all the supportAgentList where lastName equals to UPDATED_LAST_NAME
        defaultSupportAgentShouldNotBeFound("lastName.in=" + UPDATED_LAST_NAME);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByLastNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where lastName is not null
        defaultSupportAgentShouldBeFound("lastName.specified=true");

        // Get all the supportAgentList where lastName is null
        defaultSupportAgentShouldNotBeFound("lastName.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportAgentsByLastNameContainsSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where lastName contains DEFAULT_LAST_NAME
        defaultSupportAgentShouldBeFound("lastName.contains=" + DEFAULT_LAST_NAME);

        // Get all the supportAgentList where lastName contains UPDATED_LAST_NAME
        defaultSupportAgentShouldNotBeFound("lastName.contains=" + UPDATED_LAST_NAME);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByLastNameNotContainsSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where lastName does not contain DEFAULT_LAST_NAME
        defaultSupportAgentShouldNotBeFound("lastName.doesNotContain=" + DEFAULT_LAST_NAME);

        // Get all the supportAgentList where lastName does not contain UPDATED_LAST_NAME
        defaultSupportAgentShouldBeFound("lastName.doesNotContain=" + UPDATED_LAST_NAME);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByEmailIsEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where email equals to DEFAULT_EMAIL
        defaultSupportAgentShouldBeFound("email.equals=" + DEFAULT_EMAIL);

        // Get all the supportAgentList where email equals to UPDATED_EMAIL
        defaultSupportAgentShouldNotBeFound("email.equals=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByEmailIsInShouldWork() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where email in DEFAULT_EMAIL or UPDATED_EMAIL
        defaultSupportAgentShouldBeFound("email.in=" + DEFAULT_EMAIL + "," + UPDATED_EMAIL);

        // Get all the supportAgentList where email equals to UPDATED_EMAIL
        defaultSupportAgentShouldNotBeFound("email.in=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByEmailIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where email is not null
        defaultSupportAgentShouldBeFound("email.specified=true");

        // Get all the supportAgentList where email is null
        defaultSupportAgentShouldNotBeFound("email.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportAgentsByEmailContainsSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where email contains DEFAULT_EMAIL
        defaultSupportAgentShouldBeFound("email.contains=" + DEFAULT_EMAIL);

        // Get all the supportAgentList where email contains UPDATED_EMAIL
        defaultSupportAgentShouldNotBeFound("email.contains=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByEmailNotContainsSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where email does not contain DEFAULT_EMAIL
        defaultSupportAgentShouldNotBeFound("email.doesNotContain=" + DEFAULT_EMAIL);

        // Get all the supportAgentList where email does not contain UPDATED_EMAIL
        defaultSupportAgentShouldBeFound("email.doesNotContain=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByPhoneIsEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where phone equals to DEFAULT_PHONE
        defaultSupportAgentShouldBeFound("phone.equals=" + DEFAULT_PHONE);

        // Get all the supportAgentList where phone equals to UPDATED_PHONE
        defaultSupportAgentShouldNotBeFound("phone.equals=" + UPDATED_PHONE);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByPhoneIsInShouldWork() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where phone in DEFAULT_PHONE or UPDATED_PHONE
        defaultSupportAgentShouldBeFound("phone.in=" + DEFAULT_PHONE + "," + UPDATED_PHONE);

        // Get all the supportAgentList where phone equals to UPDATED_PHONE
        defaultSupportAgentShouldNotBeFound("phone.in=" + UPDATED_PHONE);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByPhoneIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where phone is not null
        defaultSupportAgentShouldBeFound("phone.specified=true");

        // Get all the supportAgentList where phone is null
        defaultSupportAgentShouldNotBeFound("phone.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportAgentsByPhoneContainsSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where phone contains DEFAULT_PHONE
        defaultSupportAgentShouldBeFound("phone.contains=" + DEFAULT_PHONE);

        // Get all the supportAgentList where phone contains UPDATED_PHONE
        defaultSupportAgentShouldNotBeFound("phone.contains=" + UPDATED_PHONE);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByPhoneNotContainsSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where phone does not contain DEFAULT_PHONE
        defaultSupportAgentShouldNotBeFound("phone.doesNotContain=" + DEFAULT_PHONE);

        // Get all the supportAgentList where phone does not contain UPDATED_PHONE
        defaultSupportAgentShouldBeFound("phone.doesNotContain=" + UPDATED_PHONE);
    }

    @Test
    @Transactional
    void getAllSupportAgentsBySkillsIsEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where skills equals to DEFAULT_SKILLS
        defaultSupportAgentShouldBeFound("skills.equals=" + DEFAULT_SKILLS);

        // Get all the supportAgentList where skills equals to UPDATED_SKILLS
        defaultSupportAgentShouldNotBeFound("skills.equals=" + UPDATED_SKILLS);
    }

    @Test
    @Transactional
    void getAllSupportAgentsBySkillsIsInShouldWork() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where skills in DEFAULT_SKILLS or UPDATED_SKILLS
        defaultSupportAgentShouldBeFound("skills.in=" + DEFAULT_SKILLS + "," + UPDATED_SKILLS);

        // Get all the supportAgentList where skills equals to UPDATED_SKILLS
        defaultSupportAgentShouldNotBeFound("skills.in=" + UPDATED_SKILLS);
    }

    @Test
    @Transactional
    void getAllSupportAgentsBySkillsIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where skills is not null
        defaultSupportAgentShouldBeFound("skills.specified=true");

        // Get all the supportAgentList where skills is null
        defaultSupportAgentShouldNotBeFound("skills.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportAgentsBySkillsContainsSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where skills contains DEFAULT_SKILLS
        defaultSupportAgentShouldBeFound("skills.contains=" + DEFAULT_SKILLS);

        // Get all the supportAgentList where skills contains UPDATED_SKILLS
        defaultSupportAgentShouldNotBeFound("skills.contains=" + UPDATED_SKILLS);
    }

    @Test
    @Transactional
    void getAllSupportAgentsBySkillsNotContainsSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where skills does not contain DEFAULT_SKILLS
        defaultSupportAgentShouldNotBeFound("skills.doesNotContain=" + DEFAULT_SKILLS);

        // Get all the supportAgentList where skills does not contain UPDATED_SKILLS
        defaultSupportAgentShouldBeFound("skills.doesNotContain=" + UPDATED_SKILLS);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByLanguagesIsEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where languages equals to DEFAULT_LANGUAGES
        defaultSupportAgentShouldBeFound("languages.equals=" + DEFAULT_LANGUAGES);

        // Get all the supportAgentList where languages equals to UPDATED_LANGUAGES
        defaultSupportAgentShouldNotBeFound("languages.equals=" + UPDATED_LANGUAGES);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByLanguagesIsInShouldWork() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where languages in DEFAULT_LANGUAGES or UPDATED_LANGUAGES
        defaultSupportAgentShouldBeFound("languages.in=" + DEFAULT_LANGUAGES + "," + UPDATED_LANGUAGES);

        // Get all the supportAgentList where languages equals to UPDATED_LANGUAGES
        defaultSupportAgentShouldNotBeFound("languages.in=" + UPDATED_LANGUAGES);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByLanguagesIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where languages is not null
        defaultSupportAgentShouldBeFound("languages.specified=true");

        // Get all the supportAgentList where languages is null
        defaultSupportAgentShouldNotBeFound("languages.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportAgentsByLanguagesContainsSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where languages contains DEFAULT_LANGUAGES
        defaultSupportAgentShouldBeFound("languages.contains=" + DEFAULT_LANGUAGES);

        // Get all the supportAgentList where languages contains UPDATED_LANGUAGES
        defaultSupportAgentShouldNotBeFound("languages.contains=" + UPDATED_LANGUAGES);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByLanguagesNotContainsSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where languages does not contain DEFAULT_LANGUAGES
        defaultSupportAgentShouldNotBeFound("languages.doesNotContain=" + DEFAULT_LANGUAGES);

        // Get all the supportAgentList where languages does not contain UPDATED_LANGUAGES
        defaultSupportAgentShouldBeFound("languages.doesNotContain=" + UPDATED_LANGUAGES);
    }

    @Test
    @Transactional
    void getAllSupportAgentsBySpecializationsIsEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where specializations equals to DEFAULT_SPECIALIZATIONS
        defaultSupportAgentShouldBeFound("specializations.equals=" + DEFAULT_SPECIALIZATIONS);

        // Get all the supportAgentList where specializations equals to UPDATED_SPECIALIZATIONS
        defaultSupportAgentShouldNotBeFound("specializations.equals=" + UPDATED_SPECIALIZATIONS);
    }

    @Test
    @Transactional
    void getAllSupportAgentsBySpecializationsIsInShouldWork() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where specializations in DEFAULT_SPECIALIZATIONS or UPDATED_SPECIALIZATIONS
        defaultSupportAgentShouldBeFound("specializations.in=" + DEFAULT_SPECIALIZATIONS + "," + UPDATED_SPECIALIZATIONS);

        // Get all the supportAgentList where specializations equals to UPDATED_SPECIALIZATIONS
        defaultSupportAgentShouldNotBeFound("specializations.in=" + UPDATED_SPECIALIZATIONS);
    }

    @Test
    @Transactional
    void getAllSupportAgentsBySpecializationsIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where specializations is not null
        defaultSupportAgentShouldBeFound("specializations.specified=true");

        // Get all the supportAgentList where specializations is null
        defaultSupportAgentShouldNotBeFound("specializations.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportAgentsBySpecializationsContainsSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where specializations contains DEFAULT_SPECIALIZATIONS
        defaultSupportAgentShouldBeFound("specializations.contains=" + DEFAULT_SPECIALIZATIONS);

        // Get all the supportAgentList where specializations contains UPDATED_SPECIALIZATIONS
        defaultSupportAgentShouldNotBeFound("specializations.contains=" + UPDATED_SPECIALIZATIONS);
    }

    @Test
    @Transactional
    void getAllSupportAgentsBySpecializationsNotContainsSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where specializations does not contain DEFAULT_SPECIALIZATIONS
        defaultSupportAgentShouldNotBeFound("specializations.doesNotContain=" + DEFAULT_SPECIALIZATIONS);

        // Get all the supportAgentList where specializations does not contain UPDATED_SPECIALIZATIONS
        defaultSupportAgentShouldBeFound("specializations.doesNotContain=" + UPDATED_SPECIALIZATIONS);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByMaxConcurrentTicketsIsEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where maxConcurrentTickets equals to DEFAULT_MAX_CONCURRENT_TICKETS
        defaultSupportAgentShouldBeFound("maxConcurrentTickets.equals=" + DEFAULT_MAX_CONCURRENT_TICKETS);

        // Get all the supportAgentList where maxConcurrentTickets equals to UPDATED_MAX_CONCURRENT_TICKETS
        defaultSupportAgentShouldNotBeFound("maxConcurrentTickets.equals=" + UPDATED_MAX_CONCURRENT_TICKETS);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByMaxConcurrentTicketsIsInShouldWork() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where maxConcurrentTickets in DEFAULT_MAX_CONCURRENT_TICKETS or UPDATED_MAX_CONCURRENT_TICKETS
        defaultSupportAgentShouldBeFound(
            "maxConcurrentTickets.in=" + DEFAULT_MAX_CONCURRENT_TICKETS + "," + UPDATED_MAX_CONCURRENT_TICKETS
        );

        // Get all the supportAgentList where maxConcurrentTickets equals to UPDATED_MAX_CONCURRENT_TICKETS
        defaultSupportAgentShouldNotBeFound("maxConcurrentTickets.in=" + UPDATED_MAX_CONCURRENT_TICKETS);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByMaxConcurrentTicketsIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where maxConcurrentTickets is not null
        defaultSupportAgentShouldBeFound("maxConcurrentTickets.specified=true");

        // Get all the supportAgentList where maxConcurrentTickets is null
        defaultSupportAgentShouldNotBeFound("maxConcurrentTickets.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportAgentsByMaxConcurrentTicketsIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where maxConcurrentTickets is greater than or equal to DEFAULT_MAX_CONCURRENT_TICKETS
        defaultSupportAgentShouldBeFound("maxConcurrentTickets.greaterThanOrEqual=" + DEFAULT_MAX_CONCURRENT_TICKETS);

        // Get all the supportAgentList where maxConcurrentTickets is greater than or equal to (DEFAULT_MAX_CONCURRENT_TICKETS + 1)
        defaultSupportAgentShouldNotBeFound("maxConcurrentTickets.greaterThanOrEqual=" + (DEFAULT_MAX_CONCURRENT_TICKETS + 1));
    }

    @Test
    @Transactional
    void getAllSupportAgentsByMaxConcurrentTicketsIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where maxConcurrentTickets is less than or equal to DEFAULT_MAX_CONCURRENT_TICKETS
        defaultSupportAgentShouldBeFound("maxConcurrentTickets.lessThanOrEqual=" + DEFAULT_MAX_CONCURRENT_TICKETS);

        // Get all the supportAgentList where maxConcurrentTickets is less than or equal to SMALLER_MAX_CONCURRENT_TICKETS
        defaultSupportAgentShouldNotBeFound("maxConcurrentTickets.lessThanOrEqual=" + SMALLER_MAX_CONCURRENT_TICKETS);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByMaxConcurrentTicketsIsLessThanSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where maxConcurrentTickets is less than DEFAULT_MAX_CONCURRENT_TICKETS
        defaultSupportAgentShouldNotBeFound("maxConcurrentTickets.lessThan=" + DEFAULT_MAX_CONCURRENT_TICKETS);

        // Get all the supportAgentList where maxConcurrentTickets is less than (DEFAULT_MAX_CONCURRENT_TICKETS + 1)
        defaultSupportAgentShouldBeFound("maxConcurrentTickets.lessThan=" + (DEFAULT_MAX_CONCURRENT_TICKETS + 1));
    }

    @Test
    @Transactional
    void getAllSupportAgentsByMaxConcurrentTicketsIsGreaterThanSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where maxConcurrentTickets is greater than DEFAULT_MAX_CONCURRENT_TICKETS
        defaultSupportAgentShouldNotBeFound("maxConcurrentTickets.greaterThan=" + DEFAULT_MAX_CONCURRENT_TICKETS);

        // Get all the supportAgentList where maxConcurrentTickets is greater than SMALLER_MAX_CONCURRENT_TICKETS
        defaultSupportAgentShouldBeFound("maxConcurrentTickets.greaterThan=" + SMALLER_MAX_CONCURRENT_TICKETS);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByCurrentTicketCountIsEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where currentTicketCount equals to DEFAULT_CURRENT_TICKET_COUNT
        defaultSupportAgentShouldBeFound("currentTicketCount.equals=" + DEFAULT_CURRENT_TICKET_COUNT);

        // Get all the supportAgentList where currentTicketCount equals to UPDATED_CURRENT_TICKET_COUNT
        defaultSupportAgentShouldNotBeFound("currentTicketCount.equals=" + UPDATED_CURRENT_TICKET_COUNT);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByCurrentTicketCountIsInShouldWork() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where currentTicketCount in DEFAULT_CURRENT_TICKET_COUNT or UPDATED_CURRENT_TICKET_COUNT
        defaultSupportAgentShouldBeFound("currentTicketCount.in=" + DEFAULT_CURRENT_TICKET_COUNT + "," + UPDATED_CURRENT_TICKET_COUNT);

        // Get all the supportAgentList where currentTicketCount equals to UPDATED_CURRENT_TICKET_COUNT
        defaultSupportAgentShouldNotBeFound("currentTicketCount.in=" + UPDATED_CURRENT_TICKET_COUNT);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByCurrentTicketCountIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where currentTicketCount is not null
        defaultSupportAgentShouldBeFound("currentTicketCount.specified=true");

        // Get all the supportAgentList where currentTicketCount is null
        defaultSupportAgentShouldNotBeFound("currentTicketCount.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportAgentsByCurrentTicketCountIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where currentTicketCount is greater than or equal to DEFAULT_CURRENT_TICKET_COUNT
        defaultSupportAgentShouldBeFound("currentTicketCount.greaterThanOrEqual=" + DEFAULT_CURRENT_TICKET_COUNT);

        // Get all the supportAgentList where currentTicketCount is greater than or equal to UPDATED_CURRENT_TICKET_COUNT
        defaultSupportAgentShouldNotBeFound("currentTicketCount.greaterThanOrEqual=" + UPDATED_CURRENT_TICKET_COUNT);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByCurrentTicketCountIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where currentTicketCount is less than or equal to DEFAULT_CURRENT_TICKET_COUNT
        defaultSupportAgentShouldBeFound("currentTicketCount.lessThanOrEqual=" + DEFAULT_CURRENT_TICKET_COUNT);

        // Get all the supportAgentList where currentTicketCount is less than or equal to SMALLER_CURRENT_TICKET_COUNT
        defaultSupportAgentShouldNotBeFound("currentTicketCount.lessThanOrEqual=" + SMALLER_CURRENT_TICKET_COUNT);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByCurrentTicketCountIsLessThanSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where currentTicketCount is less than DEFAULT_CURRENT_TICKET_COUNT
        defaultSupportAgentShouldNotBeFound("currentTicketCount.lessThan=" + DEFAULT_CURRENT_TICKET_COUNT);

        // Get all the supportAgentList where currentTicketCount is less than UPDATED_CURRENT_TICKET_COUNT
        defaultSupportAgentShouldBeFound("currentTicketCount.lessThan=" + UPDATED_CURRENT_TICKET_COUNT);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByCurrentTicketCountIsGreaterThanSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where currentTicketCount is greater than DEFAULT_CURRENT_TICKET_COUNT
        defaultSupportAgentShouldNotBeFound("currentTicketCount.greaterThan=" + DEFAULT_CURRENT_TICKET_COUNT);

        // Get all the supportAgentList where currentTicketCount is greater than SMALLER_CURRENT_TICKET_COUNT
        defaultSupportAgentShouldBeFound("currentTicketCount.greaterThan=" + SMALLER_CURRENT_TICKET_COUNT);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByStatusIsEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where status equals to DEFAULT_STATUS
        defaultSupportAgentShouldBeFound("status.equals=" + DEFAULT_STATUS);

        // Get all the supportAgentList where status equals to UPDATED_STATUS
        defaultSupportAgentShouldNotBeFound("status.equals=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByStatusIsInShouldWork() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where status in DEFAULT_STATUS or UPDATED_STATUS
        defaultSupportAgentShouldBeFound("status.in=" + DEFAULT_STATUS + "," + UPDATED_STATUS);

        // Get all the supportAgentList where status equals to UPDATED_STATUS
        defaultSupportAgentShouldNotBeFound("status.in=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByStatusIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where status is not null
        defaultSupportAgentShouldBeFound("status.specified=true");

        // Get all the supportAgentList where status is null
        defaultSupportAgentShouldNotBeFound("status.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportAgentsByShiftIsEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where shift equals to DEFAULT_SHIFT
        defaultSupportAgentShouldBeFound("shift.equals=" + DEFAULT_SHIFT);

        // Get all the supportAgentList where shift equals to UPDATED_SHIFT
        defaultSupportAgentShouldNotBeFound("shift.equals=" + UPDATED_SHIFT);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByShiftIsInShouldWork() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where shift in DEFAULT_SHIFT or UPDATED_SHIFT
        defaultSupportAgentShouldBeFound("shift.in=" + DEFAULT_SHIFT + "," + UPDATED_SHIFT);

        // Get all the supportAgentList where shift equals to UPDATED_SHIFT
        defaultSupportAgentShouldNotBeFound("shift.in=" + UPDATED_SHIFT);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByShiftIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where shift is not null
        defaultSupportAgentShouldBeFound("shift.specified=true");

        // Get all the supportAgentList where shift is null
        defaultSupportAgentShouldNotBeFound("shift.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportAgentsByTimezoneIsEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where timezone equals to DEFAULT_TIMEZONE
        defaultSupportAgentShouldBeFound("timezone.equals=" + DEFAULT_TIMEZONE);

        // Get all the supportAgentList where timezone equals to UPDATED_TIMEZONE
        defaultSupportAgentShouldNotBeFound("timezone.equals=" + UPDATED_TIMEZONE);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByTimezoneIsInShouldWork() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where timezone in DEFAULT_TIMEZONE or UPDATED_TIMEZONE
        defaultSupportAgentShouldBeFound("timezone.in=" + DEFAULT_TIMEZONE + "," + UPDATED_TIMEZONE);

        // Get all the supportAgentList where timezone equals to UPDATED_TIMEZONE
        defaultSupportAgentShouldNotBeFound("timezone.in=" + UPDATED_TIMEZONE);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByTimezoneIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where timezone is not null
        defaultSupportAgentShouldBeFound("timezone.specified=true");

        // Get all the supportAgentList where timezone is null
        defaultSupportAgentShouldNotBeFound("timezone.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportAgentsByTimezoneContainsSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where timezone contains DEFAULT_TIMEZONE
        defaultSupportAgentShouldBeFound("timezone.contains=" + DEFAULT_TIMEZONE);

        // Get all the supportAgentList where timezone contains UPDATED_TIMEZONE
        defaultSupportAgentShouldNotBeFound("timezone.contains=" + UPDATED_TIMEZONE);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByTimezoneNotContainsSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where timezone does not contain DEFAULT_TIMEZONE
        defaultSupportAgentShouldNotBeFound("timezone.doesNotContain=" + DEFAULT_TIMEZONE);

        // Get all the supportAgentList where timezone does not contain UPDATED_TIMEZONE
        defaultSupportAgentShouldBeFound("timezone.doesNotContain=" + UPDATED_TIMEZONE);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByAverageResolutionTimeIsEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where averageResolutionTime equals to DEFAULT_AVERAGE_RESOLUTION_TIME
        defaultSupportAgentShouldBeFound("averageResolutionTime.equals=" + DEFAULT_AVERAGE_RESOLUTION_TIME);

        // Get all the supportAgentList where averageResolutionTime equals to UPDATED_AVERAGE_RESOLUTION_TIME
        defaultSupportAgentShouldNotBeFound("averageResolutionTime.equals=" + UPDATED_AVERAGE_RESOLUTION_TIME);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByAverageResolutionTimeIsInShouldWork() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where averageResolutionTime in DEFAULT_AVERAGE_RESOLUTION_TIME or UPDATED_AVERAGE_RESOLUTION_TIME
        defaultSupportAgentShouldBeFound(
            "averageResolutionTime.in=" + DEFAULT_AVERAGE_RESOLUTION_TIME + "," + UPDATED_AVERAGE_RESOLUTION_TIME
        );

        // Get all the supportAgentList where averageResolutionTime equals to UPDATED_AVERAGE_RESOLUTION_TIME
        defaultSupportAgentShouldNotBeFound("averageResolutionTime.in=" + UPDATED_AVERAGE_RESOLUTION_TIME);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByAverageResolutionTimeIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where averageResolutionTime is not null
        defaultSupportAgentShouldBeFound("averageResolutionTime.specified=true");

        // Get all the supportAgentList where averageResolutionTime is null
        defaultSupportAgentShouldNotBeFound("averageResolutionTime.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportAgentsByAverageResolutionTimeIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where averageResolutionTime is greater than or equal to DEFAULT_AVERAGE_RESOLUTION_TIME
        defaultSupportAgentShouldBeFound("averageResolutionTime.greaterThanOrEqual=" + DEFAULT_AVERAGE_RESOLUTION_TIME);

        // Get all the supportAgentList where averageResolutionTime is greater than or equal to UPDATED_AVERAGE_RESOLUTION_TIME
        defaultSupportAgentShouldNotBeFound("averageResolutionTime.greaterThanOrEqual=" + UPDATED_AVERAGE_RESOLUTION_TIME);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByAverageResolutionTimeIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where averageResolutionTime is less than or equal to DEFAULT_AVERAGE_RESOLUTION_TIME
        defaultSupportAgentShouldBeFound("averageResolutionTime.lessThanOrEqual=" + DEFAULT_AVERAGE_RESOLUTION_TIME);

        // Get all the supportAgentList where averageResolutionTime is less than or equal to SMALLER_AVERAGE_RESOLUTION_TIME
        defaultSupportAgentShouldNotBeFound("averageResolutionTime.lessThanOrEqual=" + SMALLER_AVERAGE_RESOLUTION_TIME);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByAverageResolutionTimeIsLessThanSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where averageResolutionTime is less than DEFAULT_AVERAGE_RESOLUTION_TIME
        defaultSupportAgentShouldNotBeFound("averageResolutionTime.lessThan=" + DEFAULT_AVERAGE_RESOLUTION_TIME);

        // Get all the supportAgentList where averageResolutionTime is less than UPDATED_AVERAGE_RESOLUTION_TIME
        defaultSupportAgentShouldBeFound("averageResolutionTime.lessThan=" + UPDATED_AVERAGE_RESOLUTION_TIME);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByAverageResolutionTimeIsGreaterThanSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where averageResolutionTime is greater than DEFAULT_AVERAGE_RESOLUTION_TIME
        defaultSupportAgentShouldNotBeFound("averageResolutionTime.greaterThan=" + DEFAULT_AVERAGE_RESOLUTION_TIME);

        // Get all the supportAgentList where averageResolutionTime is greater than SMALLER_AVERAGE_RESOLUTION_TIME
        defaultSupportAgentShouldBeFound("averageResolutionTime.greaterThan=" + SMALLER_AVERAGE_RESOLUTION_TIME);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByCustomerSatisfactionRatingIsEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where customerSatisfactionRating equals to DEFAULT_CUSTOMER_SATISFACTION_RATING
        defaultSupportAgentShouldBeFound("customerSatisfactionRating.equals=" + DEFAULT_CUSTOMER_SATISFACTION_RATING);

        // Get all the supportAgentList where customerSatisfactionRating equals to UPDATED_CUSTOMER_SATISFACTION_RATING
        defaultSupportAgentShouldNotBeFound("customerSatisfactionRating.equals=" + UPDATED_CUSTOMER_SATISFACTION_RATING);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByCustomerSatisfactionRatingIsInShouldWork() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where customerSatisfactionRating in DEFAULT_CUSTOMER_SATISFACTION_RATING or UPDATED_CUSTOMER_SATISFACTION_RATING
        defaultSupportAgentShouldBeFound(
            "customerSatisfactionRating.in=" + DEFAULT_CUSTOMER_SATISFACTION_RATING + "," + UPDATED_CUSTOMER_SATISFACTION_RATING
        );

        // Get all the supportAgentList where customerSatisfactionRating equals to UPDATED_CUSTOMER_SATISFACTION_RATING
        defaultSupportAgentShouldNotBeFound("customerSatisfactionRating.in=" + UPDATED_CUSTOMER_SATISFACTION_RATING);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByCustomerSatisfactionRatingIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where customerSatisfactionRating is not null
        defaultSupportAgentShouldBeFound("customerSatisfactionRating.specified=true");

        // Get all the supportAgentList where customerSatisfactionRating is null
        defaultSupportAgentShouldNotBeFound("customerSatisfactionRating.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportAgentsByCustomerSatisfactionRatingIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where customerSatisfactionRating is greater than or equal to DEFAULT_CUSTOMER_SATISFACTION_RATING
        defaultSupportAgentShouldBeFound("customerSatisfactionRating.greaterThanOrEqual=" + DEFAULT_CUSTOMER_SATISFACTION_RATING);

        // Get all the supportAgentList where customerSatisfactionRating is greater than or equal to (DEFAULT_CUSTOMER_SATISFACTION_RATING.add(BigDecimal.ONE))
        defaultSupportAgentShouldNotBeFound(
            "customerSatisfactionRating.greaterThanOrEqual=" + (DEFAULT_CUSTOMER_SATISFACTION_RATING.add(BigDecimal.ONE))
        );
    }

    @Test
    @Transactional
    void getAllSupportAgentsByCustomerSatisfactionRatingIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where customerSatisfactionRating is less than or equal to DEFAULT_CUSTOMER_SATISFACTION_RATING
        defaultSupportAgentShouldBeFound("customerSatisfactionRating.lessThanOrEqual=" + DEFAULT_CUSTOMER_SATISFACTION_RATING);

        // Get all the supportAgentList where customerSatisfactionRating is less than or equal to SMALLER_CUSTOMER_SATISFACTION_RATING
        defaultSupportAgentShouldNotBeFound("customerSatisfactionRating.lessThanOrEqual=" + SMALLER_CUSTOMER_SATISFACTION_RATING);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByCustomerSatisfactionRatingIsLessThanSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where customerSatisfactionRating is less than DEFAULT_CUSTOMER_SATISFACTION_RATING
        defaultSupportAgentShouldNotBeFound("customerSatisfactionRating.lessThan=" + DEFAULT_CUSTOMER_SATISFACTION_RATING);

        // Get all the supportAgentList where customerSatisfactionRating is less than (DEFAULT_CUSTOMER_SATISFACTION_RATING.add(BigDecimal.ONE))
        defaultSupportAgentShouldBeFound(
            "customerSatisfactionRating.lessThan=" + (DEFAULT_CUSTOMER_SATISFACTION_RATING.add(BigDecimal.ONE))
        );
    }

    @Test
    @Transactional
    void getAllSupportAgentsByCustomerSatisfactionRatingIsGreaterThanSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where customerSatisfactionRating is greater than DEFAULT_CUSTOMER_SATISFACTION_RATING
        defaultSupportAgentShouldNotBeFound("customerSatisfactionRating.greaterThan=" + DEFAULT_CUSTOMER_SATISFACTION_RATING);

        // Get all the supportAgentList where customerSatisfactionRating is greater than SMALLER_CUSTOMER_SATISFACTION_RATING
        defaultSupportAgentShouldBeFound("customerSatisfactionRating.greaterThan=" + SMALLER_CUSTOMER_SATISFACTION_RATING);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByTotalTicketsResolvedIsEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where totalTicketsResolved equals to DEFAULT_TOTAL_TICKETS_RESOLVED
        defaultSupportAgentShouldBeFound("totalTicketsResolved.equals=" + DEFAULT_TOTAL_TICKETS_RESOLVED);

        // Get all the supportAgentList where totalTicketsResolved equals to UPDATED_TOTAL_TICKETS_RESOLVED
        defaultSupportAgentShouldNotBeFound("totalTicketsResolved.equals=" + UPDATED_TOTAL_TICKETS_RESOLVED);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByTotalTicketsResolvedIsInShouldWork() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where totalTicketsResolved in DEFAULT_TOTAL_TICKETS_RESOLVED or UPDATED_TOTAL_TICKETS_RESOLVED
        defaultSupportAgentShouldBeFound(
            "totalTicketsResolved.in=" + DEFAULT_TOTAL_TICKETS_RESOLVED + "," + UPDATED_TOTAL_TICKETS_RESOLVED
        );

        // Get all the supportAgentList where totalTicketsResolved equals to UPDATED_TOTAL_TICKETS_RESOLVED
        defaultSupportAgentShouldNotBeFound("totalTicketsResolved.in=" + UPDATED_TOTAL_TICKETS_RESOLVED);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByTotalTicketsResolvedIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where totalTicketsResolved is not null
        defaultSupportAgentShouldBeFound("totalTicketsResolved.specified=true");

        // Get all the supportAgentList where totalTicketsResolved is null
        defaultSupportAgentShouldNotBeFound("totalTicketsResolved.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportAgentsByTotalTicketsResolvedIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where totalTicketsResolved is greater than or equal to DEFAULT_TOTAL_TICKETS_RESOLVED
        defaultSupportAgentShouldBeFound("totalTicketsResolved.greaterThanOrEqual=" + DEFAULT_TOTAL_TICKETS_RESOLVED);

        // Get all the supportAgentList where totalTicketsResolved is greater than or equal to UPDATED_TOTAL_TICKETS_RESOLVED
        defaultSupportAgentShouldNotBeFound("totalTicketsResolved.greaterThanOrEqual=" + UPDATED_TOTAL_TICKETS_RESOLVED);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByTotalTicketsResolvedIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where totalTicketsResolved is less than or equal to DEFAULT_TOTAL_TICKETS_RESOLVED
        defaultSupportAgentShouldBeFound("totalTicketsResolved.lessThanOrEqual=" + DEFAULT_TOTAL_TICKETS_RESOLVED);

        // Get all the supportAgentList where totalTicketsResolved is less than or equal to SMALLER_TOTAL_TICKETS_RESOLVED
        defaultSupportAgentShouldNotBeFound("totalTicketsResolved.lessThanOrEqual=" + SMALLER_TOTAL_TICKETS_RESOLVED);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByTotalTicketsResolvedIsLessThanSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where totalTicketsResolved is less than DEFAULT_TOTAL_TICKETS_RESOLVED
        defaultSupportAgentShouldNotBeFound("totalTicketsResolved.lessThan=" + DEFAULT_TOTAL_TICKETS_RESOLVED);

        // Get all the supportAgentList where totalTicketsResolved is less than UPDATED_TOTAL_TICKETS_RESOLVED
        defaultSupportAgentShouldBeFound("totalTicketsResolved.lessThan=" + UPDATED_TOTAL_TICKETS_RESOLVED);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByTotalTicketsResolvedIsGreaterThanSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where totalTicketsResolved is greater than DEFAULT_TOTAL_TICKETS_RESOLVED
        defaultSupportAgentShouldNotBeFound("totalTicketsResolved.greaterThan=" + DEFAULT_TOTAL_TICKETS_RESOLVED);

        // Get all the supportAgentList where totalTicketsResolved is greater than SMALLER_TOTAL_TICKETS_RESOLVED
        defaultSupportAgentShouldBeFound("totalTicketsResolved.greaterThan=" + SMALLER_TOTAL_TICKETS_RESOLVED);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByEscalationRateIsEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where escalationRate equals to DEFAULT_ESCALATION_RATE
        defaultSupportAgentShouldBeFound("escalationRate.equals=" + DEFAULT_ESCALATION_RATE);

        // Get all the supportAgentList where escalationRate equals to UPDATED_ESCALATION_RATE
        defaultSupportAgentShouldNotBeFound("escalationRate.equals=" + UPDATED_ESCALATION_RATE);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByEscalationRateIsInShouldWork() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where escalationRate in DEFAULT_ESCALATION_RATE or UPDATED_ESCALATION_RATE
        defaultSupportAgentShouldBeFound("escalationRate.in=" + DEFAULT_ESCALATION_RATE + "," + UPDATED_ESCALATION_RATE);

        // Get all the supportAgentList where escalationRate equals to UPDATED_ESCALATION_RATE
        defaultSupportAgentShouldNotBeFound("escalationRate.in=" + UPDATED_ESCALATION_RATE);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByEscalationRateIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where escalationRate is not null
        defaultSupportAgentShouldBeFound("escalationRate.specified=true");

        // Get all the supportAgentList where escalationRate is null
        defaultSupportAgentShouldNotBeFound("escalationRate.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportAgentsByEscalationRateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where escalationRate is greater than or equal to DEFAULT_ESCALATION_RATE
        defaultSupportAgentShouldBeFound("escalationRate.greaterThanOrEqual=" + DEFAULT_ESCALATION_RATE);

        // Get all the supportAgentList where escalationRate is greater than or equal to (DEFAULT_ESCALATION_RATE.add(BigDecimal.ONE))
        defaultSupportAgentShouldNotBeFound("escalationRate.greaterThanOrEqual=" + (DEFAULT_ESCALATION_RATE.add(BigDecimal.ONE)));
    }

    @Test
    @Transactional
    void getAllSupportAgentsByEscalationRateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where escalationRate is less than or equal to DEFAULT_ESCALATION_RATE
        defaultSupportAgentShouldBeFound("escalationRate.lessThanOrEqual=" + DEFAULT_ESCALATION_RATE);

        // Get all the supportAgentList where escalationRate is less than or equal to SMALLER_ESCALATION_RATE
        defaultSupportAgentShouldNotBeFound("escalationRate.lessThanOrEqual=" + SMALLER_ESCALATION_RATE);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByEscalationRateIsLessThanSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where escalationRate is less than DEFAULT_ESCALATION_RATE
        defaultSupportAgentShouldNotBeFound("escalationRate.lessThan=" + DEFAULT_ESCALATION_RATE);

        // Get all the supportAgentList where escalationRate is less than (DEFAULT_ESCALATION_RATE.add(BigDecimal.ONE))
        defaultSupportAgentShouldBeFound("escalationRate.lessThan=" + (DEFAULT_ESCALATION_RATE.add(BigDecimal.ONE)));
    }

    @Test
    @Transactional
    void getAllSupportAgentsByEscalationRateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where escalationRate is greater than DEFAULT_ESCALATION_RATE
        defaultSupportAgentShouldNotBeFound("escalationRate.greaterThan=" + DEFAULT_ESCALATION_RATE);

        // Get all the supportAgentList where escalationRate is greater than SMALLER_ESCALATION_RATE
        defaultSupportAgentShouldBeFound("escalationRate.greaterThan=" + SMALLER_ESCALATION_RATE);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByHireDateIsEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where hireDate equals to DEFAULT_HIRE_DATE
        defaultSupportAgentShouldBeFound("hireDate.equals=" + DEFAULT_HIRE_DATE);

        // Get all the supportAgentList where hireDate equals to UPDATED_HIRE_DATE
        defaultSupportAgentShouldNotBeFound("hireDate.equals=" + UPDATED_HIRE_DATE);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByHireDateIsInShouldWork() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where hireDate in DEFAULT_HIRE_DATE or UPDATED_HIRE_DATE
        defaultSupportAgentShouldBeFound("hireDate.in=" + DEFAULT_HIRE_DATE + "," + UPDATED_HIRE_DATE);

        // Get all the supportAgentList where hireDate equals to UPDATED_HIRE_DATE
        defaultSupportAgentShouldNotBeFound("hireDate.in=" + UPDATED_HIRE_DATE);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByHireDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where hireDate is not null
        defaultSupportAgentShouldBeFound("hireDate.specified=true");

        // Get all the supportAgentList where hireDate is null
        defaultSupportAgentShouldNotBeFound("hireDate.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportAgentsByHireDateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where hireDate is greater than or equal to DEFAULT_HIRE_DATE
        defaultSupportAgentShouldBeFound("hireDate.greaterThanOrEqual=" + DEFAULT_HIRE_DATE);

        // Get all the supportAgentList where hireDate is greater than or equal to UPDATED_HIRE_DATE
        defaultSupportAgentShouldNotBeFound("hireDate.greaterThanOrEqual=" + UPDATED_HIRE_DATE);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByHireDateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where hireDate is less than or equal to DEFAULT_HIRE_DATE
        defaultSupportAgentShouldBeFound("hireDate.lessThanOrEqual=" + DEFAULT_HIRE_DATE);

        // Get all the supportAgentList where hireDate is less than or equal to SMALLER_HIRE_DATE
        defaultSupportAgentShouldNotBeFound("hireDate.lessThanOrEqual=" + SMALLER_HIRE_DATE);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByHireDateIsLessThanSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where hireDate is less than DEFAULT_HIRE_DATE
        defaultSupportAgentShouldNotBeFound("hireDate.lessThan=" + DEFAULT_HIRE_DATE);

        // Get all the supportAgentList where hireDate is less than UPDATED_HIRE_DATE
        defaultSupportAgentShouldBeFound("hireDate.lessThan=" + UPDATED_HIRE_DATE);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByHireDateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where hireDate is greater than DEFAULT_HIRE_DATE
        defaultSupportAgentShouldNotBeFound("hireDate.greaterThan=" + DEFAULT_HIRE_DATE);

        // Get all the supportAgentList where hireDate is greater than SMALLER_HIRE_DATE
        defaultSupportAgentShouldBeFound("hireDate.greaterThan=" + SMALLER_HIRE_DATE);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByLastLoginDateIsEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where lastLoginDate equals to DEFAULT_LAST_LOGIN_DATE
        defaultSupportAgentShouldBeFound("lastLoginDate.equals=" + DEFAULT_LAST_LOGIN_DATE);

        // Get all the supportAgentList where lastLoginDate equals to UPDATED_LAST_LOGIN_DATE
        defaultSupportAgentShouldNotBeFound("lastLoginDate.equals=" + UPDATED_LAST_LOGIN_DATE);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByLastLoginDateIsInShouldWork() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where lastLoginDate in DEFAULT_LAST_LOGIN_DATE or UPDATED_LAST_LOGIN_DATE
        defaultSupportAgentShouldBeFound("lastLoginDate.in=" + DEFAULT_LAST_LOGIN_DATE + "," + UPDATED_LAST_LOGIN_DATE);

        // Get all the supportAgentList where lastLoginDate equals to UPDATED_LAST_LOGIN_DATE
        defaultSupportAgentShouldNotBeFound("lastLoginDate.in=" + UPDATED_LAST_LOGIN_DATE);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByLastLoginDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where lastLoginDate is not null
        defaultSupportAgentShouldBeFound("lastLoginDate.specified=true");

        // Get all the supportAgentList where lastLoginDate is null
        defaultSupportAgentShouldNotBeFound("lastLoginDate.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportAgentsByIsOnlineIsEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where isOnline equals to DEFAULT_IS_ONLINE
        defaultSupportAgentShouldBeFound("isOnline.equals=" + DEFAULT_IS_ONLINE);

        // Get all the supportAgentList where isOnline equals to UPDATED_IS_ONLINE
        defaultSupportAgentShouldNotBeFound("isOnline.equals=" + UPDATED_IS_ONLINE);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByIsOnlineIsInShouldWork() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where isOnline in DEFAULT_IS_ONLINE or UPDATED_IS_ONLINE
        defaultSupportAgentShouldBeFound("isOnline.in=" + DEFAULT_IS_ONLINE + "," + UPDATED_IS_ONLINE);

        // Get all the supportAgentList where isOnline equals to UPDATED_IS_ONLINE
        defaultSupportAgentShouldNotBeFound("isOnline.in=" + UPDATED_IS_ONLINE);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByIsOnlineIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where isOnline is not null
        defaultSupportAgentShouldBeFound("isOnline.specified=true");

        // Get all the supportAgentList where isOnline is null
        defaultSupportAgentShouldNotBeFound("isOnline.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportAgentsByIsActiveIsEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where isActive equals to DEFAULT_IS_ACTIVE
        defaultSupportAgentShouldBeFound("isActive.equals=" + DEFAULT_IS_ACTIVE);

        // Get all the supportAgentList where isActive equals to UPDATED_IS_ACTIVE
        defaultSupportAgentShouldNotBeFound("isActive.equals=" + UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByIsActiveIsInShouldWork() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where isActive in DEFAULT_IS_ACTIVE or UPDATED_IS_ACTIVE
        defaultSupportAgentShouldBeFound("isActive.in=" + DEFAULT_IS_ACTIVE + "," + UPDATED_IS_ACTIVE);

        // Get all the supportAgentList where isActive equals to UPDATED_IS_ACTIVE
        defaultSupportAgentShouldNotBeFound("isActive.in=" + UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByIsActiveIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where isActive is not null
        defaultSupportAgentShouldBeFound("isActive.specified=true");

        // Get all the supportAgentList where isActive is null
        defaultSupportAgentShouldNotBeFound("isActive.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportAgentsByCreatedDateIsEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where createdDate equals to DEFAULT_CREATED_DATE
        defaultSupportAgentShouldBeFound("createdDate.equals=" + DEFAULT_CREATED_DATE);

        // Get all the supportAgentList where createdDate equals to UPDATED_CREATED_DATE
        defaultSupportAgentShouldNotBeFound("createdDate.equals=" + UPDATED_CREATED_DATE);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByCreatedDateIsInShouldWork() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where createdDate in DEFAULT_CREATED_DATE or UPDATED_CREATED_DATE
        defaultSupportAgentShouldBeFound("createdDate.in=" + DEFAULT_CREATED_DATE + "," + UPDATED_CREATED_DATE);

        // Get all the supportAgentList where createdDate equals to UPDATED_CREATED_DATE
        defaultSupportAgentShouldNotBeFound("createdDate.in=" + UPDATED_CREATED_DATE);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByCreatedDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where createdDate is not null
        defaultSupportAgentShouldBeFound("createdDate.specified=true");

        // Get all the supportAgentList where createdDate is null
        defaultSupportAgentShouldNotBeFound("createdDate.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportAgentsByUpdatedDateIsEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where updatedDate equals to DEFAULT_UPDATED_DATE
        defaultSupportAgentShouldBeFound("updatedDate.equals=" + DEFAULT_UPDATED_DATE);

        // Get all the supportAgentList where updatedDate equals to UPDATED_UPDATED_DATE
        defaultSupportAgentShouldNotBeFound("updatedDate.equals=" + UPDATED_UPDATED_DATE);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByUpdatedDateIsInShouldWork() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where updatedDate in DEFAULT_UPDATED_DATE or UPDATED_UPDATED_DATE
        defaultSupportAgentShouldBeFound("updatedDate.in=" + DEFAULT_UPDATED_DATE + "," + UPDATED_UPDATED_DATE);

        // Get all the supportAgentList where updatedDate equals to UPDATED_UPDATED_DATE
        defaultSupportAgentShouldNotBeFound("updatedDate.in=" + UPDATED_UPDATED_DATE);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByUpdatedDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where updatedDate is not null
        defaultSupportAgentShouldBeFound("updatedDate.specified=true");

        // Get all the supportAgentList where updatedDate is null
        defaultSupportAgentShouldNotBeFound("updatedDate.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportAgentsByGeoLocationIdsIsEqualToSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where geoLocationIds equals to DEFAULT_GEO_LOCATION_IDS
        defaultSupportAgentShouldBeFound("geoLocationIds.equals=" + DEFAULT_GEO_LOCATION_IDS);

        // Get all the supportAgentList where geoLocationIds equals to UPDATED_GEO_LOCATION_IDS
        defaultSupportAgentShouldNotBeFound("geoLocationIds.equals=" + UPDATED_GEO_LOCATION_IDS);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByGeoLocationIdsIsInShouldWork() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where geoLocationIds in DEFAULT_GEO_LOCATION_IDS or UPDATED_GEO_LOCATION_IDS
        defaultSupportAgentShouldBeFound("geoLocationIds.in=" + DEFAULT_GEO_LOCATION_IDS + "," + UPDATED_GEO_LOCATION_IDS);

        // Get all the supportAgentList where geoLocationIds equals to UPDATED_GEO_LOCATION_IDS
        defaultSupportAgentShouldNotBeFound("geoLocationIds.in=" + UPDATED_GEO_LOCATION_IDS);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByGeoLocationIdsIsNullOrNotNull() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where geoLocationIds is not null
        defaultSupportAgentShouldBeFound("geoLocationIds.specified=true");

        // Get all the supportAgentList where geoLocationIds is null
        defaultSupportAgentShouldNotBeFound("geoLocationIds.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportAgentsByGeoLocationIdsContainsSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where geoLocationIds contains DEFAULT_GEO_LOCATION_IDS
        defaultSupportAgentShouldBeFound("geoLocationIds.contains=" + DEFAULT_GEO_LOCATION_IDS);

        // Get all the supportAgentList where geoLocationIds contains UPDATED_GEO_LOCATION_IDS
        defaultSupportAgentShouldNotBeFound("geoLocationIds.contains=" + UPDATED_GEO_LOCATION_IDS);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByGeoLocationIdsNotContainsSomething() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        // Get all the supportAgentList where geoLocationIds does not contain DEFAULT_GEO_LOCATION_IDS
        defaultSupportAgentShouldNotBeFound("geoLocationIds.doesNotContain=" + DEFAULT_GEO_LOCATION_IDS);

        // Get all the supportAgentList where geoLocationIds does not contain UPDATED_GEO_LOCATION_IDS
        defaultSupportAgentShouldBeFound("geoLocationIds.doesNotContain=" + UPDATED_GEO_LOCATION_IDS);
    }

    @Test
    @Transactional
    void getAllSupportAgentsByUserIsEqualToSomething() throws Exception {
        User user;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            supportAgentRepository.saveAndFlush(supportAgent);
            user = UserResourceIT.createEntity(em);
        } else {
            user = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(user);
        em.flush();
        supportAgent.setUser(user);
        supportAgentRepository.saveAndFlush(supportAgent);
        Long userId = user.getId();

        // Get all the supportAgentList where user equals to userId
        defaultSupportAgentShouldBeFound("userId.equals=" + userId);

        // Get all the supportAgentList where user equals to (userId + 1)
        defaultSupportAgentShouldNotBeFound("userId.equals=" + (userId + 1));
    }

    @Test
    @Transactional
    void getAllSupportAgentsByAssignedTicketsIsEqualToSomething() throws Exception {
        SupportTicket assignedTickets;
        if (TestUtil.findAll(em, SupportTicket.class).isEmpty()) {
            supportAgentRepository.saveAndFlush(supportAgent);
            assignedTickets = SupportTicketResourceIT.createEntity(em);
        } else {
            assignedTickets = TestUtil.findAll(em, SupportTicket.class).get(0);
        }
        em.persist(assignedTickets);
        em.flush();
        supportAgent.addAssignedTickets(assignedTickets);
        supportAgentRepository.saveAndFlush(supportAgent);
        Long assignedTicketsId = assignedTickets.getId();

        // Get all the supportAgentList where assignedTickets equals to assignedTicketsId
        defaultSupportAgentShouldBeFound("assignedTicketsId.equals=" + assignedTicketsId);

        // Get all the supportAgentList where assignedTickets equals to (assignedTicketsId + 1)
        defaultSupportAgentShouldNotBeFound("assignedTicketsId.equals=" + (assignedTicketsId + 1));
    }

    @Test
    @Transactional
    void getAllSupportAgentsByAgentMetricsIsEqualToSomething() throws Exception {
        SupportMetrics agentMetrics;
        if (TestUtil.findAll(em, SupportMetrics.class).isEmpty()) {
            supportAgentRepository.saveAndFlush(supportAgent);
            agentMetrics = SupportMetricsResourceIT.createEntity(em);
        } else {
            agentMetrics = TestUtil.findAll(em, SupportMetrics.class).get(0);
        }
        em.persist(agentMetrics);
        em.flush();
        supportAgent.addAgentMetrics(agentMetrics);
        supportAgentRepository.saveAndFlush(supportAgent);
        Long agentMetricsId = agentMetrics.getId();

        // Get all the supportAgentList where agentMetrics equals to agentMetricsId
        defaultSupportAgentShouldBeFound("agentMetricsId.equals=" + agentMetricsId);

        // Get all the supportAgentList where agentMetrics equals to (agentMetricsId + 1)
        defaultSupportAgentShouldNotBeFound("agentMetricsId.equals=" + (agentMetricsId + 1));
    }

    @Test
    @Transactional
    void getAllSupportAgentsByChatSessionsIsEqualToSomething() throws Exception {
        ChatSession chatSessions;
        if (TestUtil.findAll(em, ChatSession.class).isEmpty()) {
            supportAgentRepository.saveAndFlush(supportAgent);
            chatSessions = ChatSessionResourceIT.createEntity(em);
        } else {
            chatSessions = TestUtil.findAll(em, ChatSession.class).get(0);
        }
        em.persist(chatSessions);
        em.flush();
        supportAgent.addChatSessions(chatSessions);
        supportAgentRepository.saveAndFlush(supportAgent);
        Long chatSessionsId = chatSessions.getId();

        // Get all the supportAgentList where chatSessions equals to chatSessionsId
        defaultSupportAgentShouldBeFound("chatSessionsId.equals=" + chatSessionsId);

        // Get all the supportAgentList where chatSessions equals to (chatSessionsId + 1)
        defaultSupportAgentShouldNotBeFound("chatSessionsId.equals=" + (chatSessionsId + 1));
    }

    @Test
    @Transactional
    void getAllSupportAgentsByCreatedByIsEqualToSomething() throws Exception {
        User createdBy;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            supportAgentRepository.saveAndFlush(supportAgent);
            createdBy = UserResourceIT.createEntity(em);
        } else {
            createdBy = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(createdBy);
        em.flush();
        supportAgent.setCreatedBy(createdBy);
        supportAgentRepository.saveAndFlush(supportAgent);
        Long createdById = createdBy.getId();

        // Get all the supportAgentList where createdBy equals to createdById
        defaultSupportAgentShouldBeFound("createdById.equals=" + createdById);

        // Get all the supportAgentList where createdBy equals to (createdById + 1)
        defaultSupportAgentShouldNotBeFound("createdById.equals=" + (createdById + 1));
    }

    @Test
    @Transactional
    void getAllSupportAgentsByModifiedByIsEqualToSomething() throws Exception {
        User modifiedBy;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            supportAgentRepository.saveAndFlush(supportAgent);
            modifiedBy = UserResourceIT.createEntity(em);
        } else {
            modifiedBy = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(modifiedBy);
        em.flush();
        supportAgent.setModifiedBy(modifiedBy);
        supportAgentRepository.saveAndFlush(supportAgent);
        Long modifiedById = modifiedBy.getId();

        // Get all the supportAgentList where modifiedBy equals to modifiedById
        defaultSupportAgentShouldBeFound("modifiedById.equals=" + modifiedById);

        // Get all the supportAgentList where modifiedBy equals to (modifiedById + 1)
        defaultSupportAgentShouldNotBeFound("modifiedById.equals=" + (modifiedById + 1));
    }

    @Test
    @Transactional
    void getAllSupportAgentsByTeamIsEqualToSomething() throws Exception {
        SupportTeam team;
        if (TestUtil.findAll(em, SupportTeam.class).isEmpty()) {
            supportAgentRepository.saveAndFlush(supportAgent);
            team = SupportTeamResourceIT.createEntity(em);
        } else {
            team = TestUtil.findAll(em, SupportTeam.class).get(0);
        }
        em.persist(team);
        em.flush();
        supportAgent.setTeam(team);
        supportAgentRepository.saveAndFlush(supportAgent);
        Long teamId = team.getId();

        // Get all the supportAgentList where team equals to teamId
        defaultSupportAgentShouldBeFound("teamId.equals=" + teamId);

        // Get all the supportAgentList where team equals to (teamId + 1)
        defaultSupportAgentShouldNotBeFound("teamId.equals=" + (teamId + 1));
    }

    @Test
    @Transactional
    void getAllSupportAgentsByTeamIsEqualToSomething() throws Exception {
        SupportTeam team;
        if (TestUtil.findAll(em, SupportTeam.class).isEmpty()) {
            supportAgentRepository.saveAndFlush(supportAgent);
            team = SupportTeamResourceIT.createEntity(em);
        } else {
            team = TestUtil.findAll(em, SupportTeam.class).get(0);
        }
        em.persist(team);
        em.flush();
        supportAgent.setTeam(team);
        supportAgentRepository.saveAndFlush(supportAgent);
        Long teamId = team.getId();

        // Get all the supportAgentList where team equals to teamId
        defaultSupportAgentShouldBeFound("teamId.equals=" + teamId);

        // Get all the supportAgentList where team equals to (teamId + 1)
        defaultSupportAgentShouldNotBeFound("teamId.equals=" + (teamId + 1));
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultSupportAgentShouldBeFound(String filter) throws Exception {
        restSupportAgentMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(supportAgent.getId().intValue())))
            .andExpect(jsonPath("$.[*].firstName").value(hasItem(DEFAULT_FIRST_NAME)))
            .andExpect(jsonPath("$.[*].lastName").value(hasItem(DEFAULT_LAST_NAME)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)))
            .andExpect(jsonPath("$.[*].phone").value(hasItem(DEFAULT_PHONE)))
            .andExpect(jsonPath("$.[*].skills").value(hasItem(DEFAULT_SKILLS)))
            .andExpect(jsonPath("$.[*].languages").value(hasItem(DEFAULT_LANGUAGES)))
            .andExpect(jsonPath("$.[*].specializations").value(hasItem(DEFAULT_SPECIALIZATIONS)))
            .andExpect(jsonPath("$.[*].maxConcurrentTickets").value(hasItem(DEFAULT_MAX_CONCURRENT_TICKETS)))
            .andExpect(jsonPath("$.[*].currentTicketCount").value(hasItem(DEFAULT_CURRENT_TICKET_COUNT)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].shift").value(hasItem(DEFAULT_SHIFT.toString())))
            .andExpect(jsonPath("$.[*].timezone").value(hasItem(DEFAULT_TIMEZONE)))
            .andExpect(jsonPath("$.[*].averageResolutionTime").value(hasItem(sameNumber(DEFAULT_AVERAGE_RESOLUTION_TIME))))
            .andExpect(jsonPath("$.[*].customerSatisfactionRating").value(hasItem(sameNumber(DEFAULT_CUSTOMER_SATISFACTION_RATING))))
            .andExpect(jsonPath("$.[*].totalTicketsResolved").value(hasItem(DEFAULT_TOTAL_TICKETS_RESOLVED)))
            .andExpect(jsonPath("$.[*].escalationRate").value(hasItem(sameNumber(DEFAULT_ESCALATION_RATE))))
            .andExpect(jsonPath("$.[*].hireDate").value(hasItem(DEFAULT_HIRE_DATE.toString())))
            .andExpect(jsonPath("$.[*].lastLoginDate").value(hasItem(DEFAULT_LAST_LOGIN_DATE.toString())))
            .andExpect(jsonPath("$.[*].isOnline").value(hasItem(DEFAULT_IS_ONLINE.booleanValue())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].updatedDate").value(hasItem(DEFAULT_UPDATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].geoLocationIds").value(hasItem(DEFAULT_GEO_LOCATION_IDS)));

        // Check, that the count call also returns 1
        restSupportAgentMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultSupportAgentShouldNotBeFound(String filter) throws Exception {
        restSupportAgentMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restSupportAgentMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingSupportAgent() throws Exception {
        // Get the supportAgent
        restSupportAgentMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingSupportAgent() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        int databaseSizeBeforeUpdate = supportAgentRepository.findAll().size();
        supportAgentSearchRepository.save(supportAgent);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());

        // Update the supportAgent
        SupportAgent updatedSupportAgent = supportAgentRepository.findById(supportAgent.getId()).get();
        // Disconnect from session so that the updates on updatedSupportAgent are not directly saved in db
        em.detach(updatedSupportAgent);
        updatedSupportAgent
            .firstName(UPDATED_FIRST_NAME)
            .lastName(UPDATED_LAST_NAME)
            .email(UPDATED_EMAIL)
            .phone(UPDATED_PHONE)
            .skills(UPDATED_SKILLS)
            .languages(UPDATED_LANGUAGES)
            .specializations(UPDATED_SPECIALIZATIONS)
            .maxConcurrentTickets(UPDATED_MAX_CONCURRENT_TICKETS)
            .currentTicketCount(UPDATED_CURRENT_TICKET_COUNT)
            .status(UPDATED_STATUS)
            .shift(UPDATED_SHIFT)
            .timezone(UPDATED_TIMEZONE)
            .averageResolutionTime(UPDATED_AVERAGE_RESOLUTION_TIME)
            .customerSatisfactionRating(UPDATED_CUSTOMER_SATISFACTION_RATING)
            .totalTicketsResolved(UPDATED_TOTAL_TICKETS_RESOLVED)
            .escalationRate(UPDATED_ESCALATION_RATE)
            .hireDate(UPDATED_HIRE_DATE)
            .lastLoginDate(UPDATED_LAST_LOGIN_DATE)
            .isOnline(UPDATED_IS_ONLINE)
            .isActive(UPDATED_IS_ACTIVE)
            .createdDate(UPDATED_CREATED_DATE)
            .updatedDate(UPDATED_UPDATED_DATE)
            .geoLocationIds(UPDATED_GEO_LOCATION_IDS);
        SupportAgentDTO supportAgentDTO = supportAgentMapper.toDto(updatedSupportAgent);

        restSupportAgentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, supportAgentDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(supportAgentDTO))
            )
            .andExpect(status().isOk());

        // Validate the SupportAgent in the database
        List<SupportAgent> supportAgentList = supportAgentRepository.findAll();
        assertThat(supportAgentList).hasSize(databaseSizeBeforeUpdate);
        SupportAgent testSupportAgent = supportAgentList.get(supportAgentList.size() - 1);
        assertThat(testSupportAgent.getFirstName()).isEqualTo(UPDATED_FIRST_NAME);
        assertThat(testSupportAgent.getLastName()).isEqualTo(UPDATED_LAST_NAME);
        assertThat(testSupportAgent.getEmail()).isEqualTo(UPDATED_EMAIL);
        assertThat(testSupportAgent.getPhone()).isEqualTo(UPDATED_PHONE);
        assertThat(testSupportAgent.getSkills()).isEqualTo(UPDATED_SKILLS);
        assertThat(testSupportAgent.getLanguages()).isEqualTo(UPDATED_LANGUAGES);
        assertThat(testSupportAgent.getSpecializations()).isEqualTo(UPDATED_SPECIALIZATIONS);
        assertThat(testSupportAgent.getMaxConcurrentTickets()).isEqualTo(UPDATED_MAX_CONCURRENT_TICKETS);
        assertThat(testSupportAgent.getCurrentTicketCount()).isEqualTo(UPDATED_CURRENT_TICKET_COUNT);
        assertThat(testSupportAgent.getStatus()).isEqualTo(UPDATED_STATUS);
        assertThat(testSupportAgent.getShift()).isEqualTo(UPDATED_SHIFT);
        assertThat(testSupportAgent.getTimezone()).isEqualTo(UPDATED_TIMEZONE);
        assertThat(testSupportAgent.getAverageResolutionTime()).isEqualByComparingTo(UPDATED_AVERAGE_RESOLUTION_TIME);
        assertThat(testSupportAgent.getCustomerSatisfactionRating()).isEqualByComparingTo(UPDATED_CUSTOMER_SATISFACTION_RATING);
        assertThat(testSupportAgent.getTotalTicketsResolved()).isEqualTo(UPDATED_TOTAL_TICKETS_RESOLVED);
        assertThat(testSupportAgent.getEscalationRate()).isEqualByComparingTo(UPDATED_ESCALATION_RATE);
        assertThat(testSupportAgent.getHireDate()).isEqualTo(UPDATED_HIRE_DATE);
        assertThat(testSupportAgent.getLastLoginDate()).isEqualTo(UPDATED_LAST_LOGIN_DATE);
        assertThat(testSupportAgent.getIsOnline()).isEqualTo(UPDATED_IS_ONLINE);
        assertThat(testSupportAgent.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testSupportAgent.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testSupportAgent.getUpdatedDate()).isEqualTo(UPDATED_UPDATED_DATE);
        assertThat(testSupportAgent.getGeoLocationIds()).isEqualTo(UPDATED_GEO_LOCATION_IDS);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<SupportAgent> supportAgentSearchList = IterableUtils.toList(supportAgentSearchRepository.findAll());
                SupportAgent testSupportAgentSearch = supportAgentSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testSupportAgentSearch.getFirstName()).isEqualTo(UPDATED_FIRST_NAME);
                assertThat(testSupportAgentSearch.getLastName()).isEqualTo(UPDATED_LAST_NAME);
                assertThat(testSupportAgentSearch.getEmail()).isEqualTo(UPDATED_EMAIL);
                assertThat(testSupportAgentSearch.getPhone()).isEqualTo(UPDATED_PHONE);
                assertThat(testSupportAgentSearch.getSkills()).isEqualTo(UPDATED_SKILLS);
                assertThat(testSupportAgentSearch.getLanguages()).isEqualTo(UPDATED_LANGUAGES);
                assertThat(testSupportAgentSearch.getSpecializations()).isEqualTo(UPDATED_SPECIALIZATIONS);
                assertThat(testSupportAgentSearch.getMaxConcurrentTickets()).isEqualTo(UPDATED_MAX_CONCURRENT_TICKETS);
                assertThat(testSupportAgentSearch.getCurrentTicketCount()).isEqualTo(UPDATED_CURRENT_TICKET_COUNT);
                assertThat(testSupportAgentSearch.getStatus()).isEqualTo(UPDATED_STATUS);
                assertThat(testSupportAgentSearch.getShift()).isEqualTo(UPDATED_SHIFT);
                assertThat(testSupportAgentSearch.getTimezone()).isEqualTo(UPDATED_TIMEZONE);
                assertThat(testSupportAgentSearch.getAverageResolutionTime()).isEqualByComparingTo(UPDATED_AVERAGE_RESOLUTION_TIME);
                assertThat(testSupportAgentSearch.getCustomerSatisfactionRating())
                    .isEqualByComparingTo(UPDATED_CUSTOMER_SATISFACTION_RATING);
                assertThat(testSupportAgentSearch.getTotalTicketsResolved()).isEqualTo(UPDATED_TOTAL_TICKETS_RESOLVED);
                assertThat(testSupportAgentSearch.getEscalationRate()).isEqualByComparingTo(UPDATED_ESCALATION_RATE);
                assertThat(testSupportAgentSearch.getHireDate()).isEqualTo(UPDATED_HIRE_DATE);
                assertThat(testSupportAgentSearch.getLastLoginDate()).isEqualTo(UPDATED_LAST_LOGIN_DATE);
                assertThat(testSupportAgentSearch.getIsOnline()).isEqualTo(UPDATED_IS_ONLINE);
                assertThat(testSupportAgentSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testSupportAgentSearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testSupportAgentSearch.getUpdatedDate()).isEqualTo(UPDATED_UPDATED_DATE);
                assertThat(testSupportAgentSearch.getGeoLocationIds()).isEqualTo(UPDATED_GEO_LOCATION_IDS);
            });
    }

    @Test
    @Transactional
    void putNonExistingSupportAgent() throws Exception {
        int databaseSizeBeforeUpdate = supportAgentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        supportAgent.setId(count.incrementAndGet());

        // Create the SupportAgent
        SupportAgentDTO supportAgentDTO = supportAgentMapper.toDto(supportAgent);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSupportAgentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, supportAgentDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(supportAgentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SupportAgent in the database
        List<SupportAgent> supportAgentList = supportAgentRepository.findAll();
        assertThat(supportAgentList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchSupportAgent() throws Exception {
        int databaseSizeBeforeUpdate = supportAgentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        supportAgent.setId(count.incrementAndGet());

        // Create the SupportAgent
        SupportAgentDTO supportAgentDTO = supportAgentMapper.toDto(supportAgent);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSupportAgentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(supportAgentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SupportAgent in the database
        List<SupportAgent> supportAgentList = supportAgentRepository.findAll();
        assertThat(supportAgentList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamSupportAgent() throws Exception {
        int databaseSizeBeforeUpdate = supportAgentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        supportAgent.setId(count.incrementAndGet());

        // Create the SupportAgent
        SupportAgentDTO supportAgentDTO = supportAgentMapper.toDto(supportAgent);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSupportAgentMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportAgentDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the SupportAgent in the database
        List<SupportAgent> supportAgentList = supportAgentRepository.findAll();
        assertThat(supportAgentList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateSupportAgentWithPatch() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        int databaseSizeBeforeUpdate = supportAgentRepository.findAll().size();

        // Update the supportAgent using partial update
        SupportAgent partialUpdatedSupportAgent = new SupportAgent();
        partialUpdatedSupportAgent.setId(supportAgent.getId());

        partialUpdatedSupportAgent
            .firstName(UPDATED_FIRST_NAME)
            .email(UPDATED_EMAIL)
            .skills(UPDATED_SKILLS)
            .languages(UPDATED_LANGUAGES)
            .maxConcurrentTickets(UPDATED_MAX_CONCURRENT_TICKETS)
            .shift(UPDATED_SHIFT)
            .timezone(UPDATED_TIMEZONE)
            .totalTicketsResolved(UPDATED_TOTAL_TICKETS_RESOLVED)
            .escalationRate(UPDATED_ESCALATION_RATE)
            .isOnline(UPDATED_IS_ONLINE)
            .createdDate(UPDATED_CREATED_DATE)
            .updatedDate(UPDATED_UPDATED_DATE);

        restSupportAgentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSupportAgent.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedSupportAgent))
            )
            .andExpect(status().isOk());

        // Validate the SupportAgent in the database
        List<SupportAgent> supportAgentList = supportAgentRepository.findAll();
        assertThat(supportAgentList).hasSize(databaseSizeBeforeUpdate);
        SupportAgent testSupportAgent = supportAgentList.get(supportAgentList.size() - 1);
        assertThat(testSupportAgent.getFirstName()).isEqualTo(UPDATED_FIRST_NAME);
        assertThat(testSupportAgent.getLastName()).isEqualTo(DEFAULT_LAST_NAME);
        assertThat(testSupportAgent.getEmail()).isEqualTo(UPDATED_EMAIL);
        assertThat(testSupportAgent.getPhone()).isEqualTo(DEFAULT_PHONE);
        assertThat(testSupportAgent.getSkills()).isEqualTo(UPDATED_SKILLS);
        assertThat(testSupportAgent.getLanguages()).isEqualTo(UPDATED_LANGUAGES);
        assertThat(testSupportAgent.getSpecializations()).isEqualTo(DEFAULT_SPECIALIZATIONS);
        assertThat(testSupportAgent.getMaxConcurrentTickets()).isEqualTo(UPDATED_MAX_CONCURRENT_TICKETS);
        assertThat(testSupportAgent.getCurrentTicketCount()).isEqualTo(DEFAULT_CURRENT_TICKET_COUNT);
        assertThat(testSupportAgent.getStatus()).isEqualTo(DEFAULT_STATUS);
        assertThat(testSupportAgent.getShift()).isEqualTo(UPDATED_SHIFT);
        assertThat(testSupportAgent.getTimezone()).isEqualTo(UPDATED_TIMEZONE);
        assertThat(testSupportAgent.getAverageResolutionTime()).isEqualByComparingTo(DEFAULT_AVERAGE_RESOLUTION_TIME);
        assertThat(testSupportAgent.getCustomerSatisfactionRating()).isEqualByComparingTo(DEFAULT_CUSTOMER_SATISFACTION_RATING);
        assertThat(testSupportAgent.getTotalTicketsResolved()).isEqualTo(UPDATED_TOTAL_TICKETS_RESOLVED);
        assertThat(testSupportAgent.getEscalationRate()).isEqualByComparingTo(UPDATED_ESCALATION_RATE);
        assertThat(testSupportAgent.getHireDate()).isEqualTo(DEFAULT_HIRE_DATE);
        assertThat(testSupportAgent.getLastLoginDate()).isEqualTo(DEFAULT_LAST_LOGIN_DATE);
        assertThat(testSupportAgent.getIsOnline()).isEqualTo(UPDATED_IS_ONLINE);
        assertThat(testSupportAgent.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testSupportAgent.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testSupportAgent.getUpdatedDate()).isEqualTo(UPDATED_UPDATED_DATE);
        assertThat(testSupportAgent.getGeoLocationIds()).isEqualTo(DEFAULT_GEO_LOCATION_IDS);
    }

    @Test
    @Transactional
    void fullUpdateSupportAgentWithPatch() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);

        int databaseSizeBeforeUpdate = supportAgentRepository.findAll().size();

        // Update the supportAgent using partial update
        SupportAgent partialUpdatedSupportAgent = new SupportAgent();
        partialUpdatedSupportAgent.setId(supportAgent.getId());

        partialUpdatedSupportAgent
            .firstName(UPDATED_FIRST_NAME)
            .lastName(UPDATED_LAST_NAME)
            .email(UPDATED_EMAIL)
            .phone(UPDATED_PHONE)
            .skills(UPDATED_SKILLS)
            .languages(UPDATED_LANGUAGES)
            .specializations(UPDATED_SPECIALIZATIONS)
            .maxConcurrentTickets(UPDATED_MAX_CONCURRENT_TICKETS)
            .currentTicketCount(UPDATED_CURRENT_TICKET_COUNT)
            .status(UPDATED_STATUS)
            .shift(UPDATED_SHIFT)
            .timezone(UPDATED_TIMEZONE)
            .averageResolutionTime(UPDATED_AVERAGE_RESOLUTION_TIME)
            .customerSatisfactionRating(UPDATED_CUSTOMER_SATISFACTION_RATING)
            .totalTicketsResolved(UPDATED_TOTAL_TICKETS_RESOLVED)
            .escalationRate(UPDATED_ESCALATION_RATE)
            .hireDate(UPDATED_HIRE_DATE)
            .lastLoginDate(UPDATED_LAST_LOGIN_DATE)
            .isOnline(UPDATED_IS_ONLINE)
            .isActive(UPDATED_IS_ACTIVE)
            .createdDate(UPDATED_CREATED_DATE)
            .updatedDate(UPDATED_UPDATED_DATE)
            .geoLocationIds(UPDATED_GEO_LOCATION_IDS);

        restSupportAgentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSupportAgent.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedSupportAgent))
            )
            .andExpect(status().isOk());

        // Validate the SupportAgent in the database
        List<SupportAgent> supportAgentList = supportAgentRepository.findAll();
        assertThat(supportAgentList).hasSize(databaseSizeBeforeUpdate);
        SupportAgent testSupportAgent = supportAgentList.get(supportAgentList.size() - 1);
        assertThat(testSupportAgent.getFirstName()).isEqualTo(UPDATED_FIRST_NAME);
        assertThat(testSupportAgent.getLastName()).isEqualTo(UPDATED_LAST_NAME);
        assertThat(testSupportAgent.getEmail()).isEqualTo(UPDATED_EMAIL);
        assertThat(testSupportAgent.getPhone()).isEqualTo(UPDATED_PHONE);
        assertThat(testSupportAgent.getSkills()).isEqualTo(UPDATED_SKILLS);
        assertThat(testSupportAgent.getLanguages()).isEqualTo(UPDATED_LANGUAGES);
        assertThat(testSupportAgent.getSpecializations()).isEqualTo(UPDATED_SPECIALIZATIONS);
        assertThat(testSupportAgent.getMaxConcurrentTickets()).isEqualTo(UPDATED_MAX_CONCURRENT_TICKETS);
        assertThat(testSupportAgent.getCurrentTicketCount()).isEqualTo(UPDATED_CURRENT_TICKET_COUNT);
        assertThat(testSupportAgent.getStatus()).isEqualTo(UPDATED_STATUS);
        assertThat(testSupportAgent.getShift()).isEqualTo(UPDATED_SHIFT);
        assertThat(testSupportAgent.getTimezone()).isEqualTo(UPDATED_TIMEZONE);
        assertThat(testSupportAgent.getAverageResolutionTime()).isEqualByComparingTo(UPDATED_AVERAGE_RESOLUTION_TIME);
        assertThat(testSupportAgent.getCustomerSatisfactionRating()).isEqualByComparingTo(UPDATED_CUSTOMER_SATISFACTION_RATING);
        assertThat(testSupportAgent.getTotalTicketsResolved()).isEqualTo(UPDATED_TOTAL_TICKETS_RESOLVED);
        assertThat(testSupportAgent.getEscalationRate()).isEqualByComparingTo(UPDATED_ESCALATION_RATE);
        assertThat(testSupportAgent.getHireDate()).isEqualTo(UPDATED_HIRE_DATE);
        assertThat(testSupportAgent.getLastLoginDate()).isEqualTo(UPDATED_LAST_LOGIN_DATE);
        assertThat(testSupportAgent.getIsOnline()).isEqualTo(UPDATED_IS_ONLINE);
        assertThat(testSupportAgent.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testSupportAgent.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testSupportAgent.getUpdatedDate()).isEqualTo(UPDATED_UPDATED_DATE);
        assertThat(testSupportAgent.getGeoLocationIds()).isEqualTo(UPDATED_GEO_LOCATION_IDS);
    }

    @Test
    @Transactional
    void patchNonExistingSupportAgent() throws Exception {
        int databaseSizeBeforeUpdate = supportAgentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        supportAgent.setId(count.incrementAndGet());

        // Create the SupportAgent
        SupportAgentDTO supportAgentDTO = supportAgentMapper.toDto(supportAgent);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSupportAgentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, supportAgentDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(supportAgentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SupportAgent in the database
        List<SupportAgent> supportAgentList = supportAgentRepository.findAll();
        assertThat(supportAgentList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchSupportAgent() throws Exception {
        int databaseSizeBeforeUpdate = supportAgentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        supportAgent.setId(count.incrementAndGet());

        // Create the SupportAgent
        SupportAgentDTO supportAgentDTO = supportAgentMapper.toDto(supportAgent);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSupportAgentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(supportAgentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SupportAgent in the database
        List<SupportAgent> supportAgentList = supportAgentRepository.findAll();
        assertThat(supportAgentList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamSupportAgent() throws Exception {
        int databaseSizeBeforeUpdate = supportAgentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        supportAgent.setId(count.incrementAndGet());

        // Create the SupportAgent
        SupportAgentDTO supportAgentDTO = supportAgentMapper.toDto(supportAgent);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSupportAgentMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(supportAgentDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the SupportAgent in the database
        List<SupportAgent> supportAgentList = supportAgentRepository.findAll();
        assertThat(supportAgentList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteSupportAgent() throws Exception {
        // Initialize the database
        supportAgentRepository.saveAndFlush(supportAgent);
        supportAgentRepository.save(supportAgent);
        supportAgentSearchRepository.save(supportAgent);

        int databaseSizeBeforeDelete = supportAgentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the supportAgent
        restSupportAgentMockMvc
            .perform(delete(ENTITY_API_URL_ID, supportAgent.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<SupportAgent> supportAgentList = supportAgentRepository.findAll();
        assertThat(supportAgentList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportAgentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchSupportAgent() throws Exception {
        // Initialize the database
        supportAgent = supportAgentRepository.saveAndFlush(supportAgent);
        supportAgentSearchRepository.save(supportAgent);

        // Search the supportAgent
        restSupportAgentMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + supportAgent.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(supportAgent.getId().intValue())))
            .andExpect(jsonPath("$.[*].firstName").value(hasItem(DEFAULT_FIRST_NAME)))
            .andExpect(jsonPath("$.[*].lastName").value(hasItem(DEFAULT_LAST_NAME)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)))
            .andExpect(jsonPath("$.[*].phone").value(hasItem(DEFAULT_PHONE)))
            .andExpect(jsonPath("$.[*].skills").value(hasItem(DEFAULT_SKILLS)))
            .andExpect(jsonPath("$.[*].languages").value(hasItem(DEFAULT_LANGUAGES)))
            .andExpect(jsonPath("$.[*].specializations").value(hasItem(DEFAULT_SPECIALIZATIONS)))
            .andExpect(jsonPath("$.[*].maxConcurrentTickets").value(hasItem(DEFAULT_MAX_CONCURRENT_TICKETS)))
            .andExpect(jsonPath("$.[*].currentTicketCount").value(hasItem(DEFAULT_CURRENT_TICKET_COUNT)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].shift").value(hasItem(DEFAULT_SHIFT.toString())))
            .andExpect(jsonPath("$.[*].timezone").value(hasItem(DEFAULT_TIMEZONE)))
            .andExpect(jsonPath("$.[*].averageResolutionTime").value(hasItem(sameNumber(DEFAULT_AVERAGE_RESOLUTION_TIME))))
            .andExpect(jsonPath("$.[*].customerSatisfactionRating").value(hasItem(sameNumber(DEFAULT_CUSTOMER_SATISFACTION_RATING))))
            .andExpect(jsonPath("$.[*].totalTicketsResolved").value(hasItem(DEFAULT_TOTAL_TICKETS_RESOLVED)))
            .andExpect(jsonPath("$.[*].escalationRate").value(hasItem(sameNumber(DEFAULT_ESCALATION_RATE))))
            .andExpect(jsonPath("$.[*].hireDate").value(hasItem(DEFAULT_HIRE_DATE.toString())))
            .andExpect(jsonPath("$.[*].lastLoginDate").value(hasItem(DEFAULT_LAST_LOGIN_DATE.toString())))
            .andExpect(jsonPath("$.[*].isOnline").value(hasItem(DEFAULT_IS_ONLINE.booleanValue())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].updatedDate").value(hasItem(DEFAULT_UPDATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].geoLocationIds").value(hasItem(DEFAULT_GEO_LOCATION_IDS)));
    }
}
