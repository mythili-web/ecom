package com.ecom.web.rest;

import static com.ecom.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.SupportMetrics;
import com.ecom.domain.User;
import com.ecom.repository.SupportMetricsRepository;
import com.ecom.repository.search.SupportMetricsSearchRepository;
import com.ecom.service.dto.SupportMetricsDTO;
import com.ecom.service.mapper.SupportMetricsMapper;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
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
 * Integration tests for the {@link SupportMetricsResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class SupportMetricsResourceIT {

    private static final LocalDate DEFAULT_METRIC_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_METRIC_DATE = LocalDate.now(ZoneId.systemDefault());

    private static final Integer DEFAULT_TOTAL_TICKETS = 0;
    private static final Integer UPDATED_TOTAL_TICKETS = 1;

    private static final Integer DEFAULT_RESOLVED_TICKETS = 0;
    private static final Integer UPDATED_RESOLVED_TICKETS = 1;

    private static final Integer DEFAULT_PENDING_TICKETS = 0;
    private static final Integer UPDATED_PENDING_TICKETS = 1;

    private static final Integer DEFAULT_ESCALATED_TICKETS = 0;
    private static final Integer UPDATED_ESCALATED_TICKETS = 1;

    private static final BigDecimal DEFAULT_AVERAGE_RESOLUTION_TIME = new BigDecimal(1);
    private static final BigDecimal UPDATED_AVERAGE_RESOLUTION_TIME = new BigDecimal(2);

    private static final BigDecimal DEFAULT_AVERAGE_RESPONSE_TIME = new BigDecimal(1);
    private static final BigDecimal UPDATED_AVERAGE_RESPONSE_TIME = new BigDecimal(2);

    private static final BigDecimal DEFAULT_FIRST_CONTACT_RESOLUTION_RATE = new BigDecimal(0);
    private static final BigDecimal UPDATED_FIRST_CONTACT_RESOLUTION_RATE = new BigDecimal(1);

    private static final BigDecimal DEFAULT_CUSTOMER_SATISFACTION_SCORE = new BigDecimal(0);
    private static final BigDecimal UPDATED_CUSTOMER_SATISFACTION_SCORE = new BigDecimal(1);

    private static final Integer DEFAULT_CHAT_SESSIONS = 0;
    private static final Integer UPDATED_CHAT_SESSIONS = 1;

    private static final BigDecimal DEFAULT_AVERAGE_CHAT_DURATION = new BigDecimal(1);
    private static final BigDecimal UPDATED_AVERAGE_CHAT_DURATION = new BigDecimal(2);

    private static final BigDecimal DEFAULT_CHAT_ABANDONMENT_RATE = new BigDecimal(0);
    private static final BigDecimal UPDATED_CHAT_ABANDONMENT_RATE = new BigDecimal(1);

    private static final Integer DEFAULT_KB_ARTICLE_VIEWS = 0;
    private static final Integer UPDATED_KB_ARTICLE_VIEWS = 1;

    private static final BigDecimal DEFAULT_KB_ARTICLE_RATING = new BigDecimal(0);
    private static final BigDecimal UPDATED_KB_ARTICLE_RATING = new BigDecimal(1);

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final String ENTITY_API_URL = "/api/support-metrics";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/support-metrics";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private SupportMetricsRepository supportMetricsRepository;

    @Autowired
    private SupportMetricsMapper supportMetricsMapper;

    @Autowired
    private SupportMetricsSearchRepository supportMetricsSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restSupportMetricsMockMvc;

    private SupportMetrics supportMetrics;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SupportMetrics createEntity(EntityManager em) {
        SupportMetrics supportMetrics = new SupportMetrics()
            .metricDate(DEFAULT_METRIC_DATE)
            .totalTickets(DEFAULT_TOTAL_TICKETS)
            .resolvedTickets(DEFAULT_RESOLVED_TICKETS)
            .pendingTickets(DEFAULT_PENDING_TICKETS)
            .escalatedTickets(DEFAULT_ESCALATED_TICKETS)
            .averageResolutionTime(DEFAULT_AVERAGE_RESOLUTION_TIME)
            .averageResponseTime(DEFAULT_AVERAGE_RESPONSE_TIME)
            .firstContactResolutionRate(DEFAULT_FIRST_CONTACT_RESOLUTION_RATE)
            .customerSatisfactionScore(DEFAULT_CUSTOMER_SATISFACTION_SCORE)
            .chatSessions(DEFAULT_CHAT_SESSIONS)
            .averageChatDuration(DEFAULT_AVERAGE_CHAT_DURATION)
            .chatAbandonmentRate(DEFAULT_CHAT_ABANDONMENT_RATE)
            .kbArticleViews(DEFAULT_KB_ARTICLE_VIEWS)
            .kbArticleRating(DEFAULT_KB_ARTICLE_RATING)
            .createdDate(DEFAULT_CREATED_DATE)
            .isActive(DEFAULT_IS_ACTIVE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        supportMetrics.setCreatedBy(user);
        return supportMetrics;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SupportMetrics createUpdatedEntity(EntityManager em) {
        SupportMetrics supportMetrics = new SupportMetrics()
            .metricDate(UPDATED_METRIC_DATE)
            .totalTickets(UPDATED_TOTAL_TICKETS)
            .resolvedTickets(UPDATED_RESOLVED_TICKETS)
            .pendingTickets(UPDATED_PENDING_TICKETS)
            .escalatedTickets(UPDATED_ESCALATED_TICKETS)
            .averageResolutionTime(UPDATED_AVERAGE_RESOLUTION_TIME)
            .averageResponseTime(UPDATED_AVERAGE_RESPONSE_TIME)
            .firstContactResolutionRate(UPDATED_FIRST_CONTACT_RESOLUTION_RATE)
            .customerSatisfactionScore(UPDATED_CUSTOMER_SATISFACTION_SCORE)
            .chatSessions(UPDATED_CHAT_SESSIONS)
            .averageChatDuration(UPDATED_AVERAGE_CHAT_DURATION)
            .chatAbandonmentRate(UPDATED_CHAT_ABANDONMENT_RATE)
            .kbArticleViews(UPDATED_KB_ARTICLE_VIEWS)
            .kbArticleRating(UPDATED_KB_ARTICLE_RATING)
            .createdDate(UPDATED_CREATED_DATE)
            .isActive(UPDATED_IS_ACTIVE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        supportMetrics.setCreatedBy(user);
        return supportMetrics;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        supportMetricsSearchRepository.deleteAll();
        assertThat(supportMetricsSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        supportMetrics = createEntity(em);
    }

    @Test
    @Transactional
    void createSupportMetrics() throws Exception {
        int databaseSizeBeforeCreate = supportMetricsRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportMetricsSearchRepository.findAll());
        // Create the SupportMetrics
        SupportMetricsDTO supportMetricsDTO = supportMetricsMapper.toDto(supportMetrics);
        restSupportMetricsMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportMetricsDTO))
            )
            .andExpect(status().isCreated());

        // Validate the SupportMetrics in the database
        List<SupportMetrics> supportMetricsList = supportMetricsRepository.findAll();
        assertThat(supportMetricsList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportMetricsSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        SupportMetrics testSupportMetrics = supportMetricsList.get(supportMetricsList.size() - 1);
        assertThat(testSupportMetrics.getMetricDate()).isEqualTo(DEFAULT_METRIC_DATE);
        assertThat(testSupportMetrics.getTotalTickets()).isEqualTo(DEFAULT_TOTAL_TICKETS);
        assertThat(testSupportMetrics.getResolvedTickets()).isEqualTo(DEFAULT_RESOLVED_TICKETS);
        assertThat(testSupportMetrics.getPendingTickets()).isEqualTo(DEFAULT_PENDING_TICKETS);
        assertThat(testSupportMetrics.getEscalatedTickets()).isEqualTo(DEFAULT_ESCALATED_TICKETS);
        assertThat(testSupportMetrics.getAverageResolutionTime()).isEqualByComparingTo(DEFAULT_AVERAGE_RESOLUTION_TIME);
        assertThat(testSupportMetrics.getAverageResponseTime()).isEqualByComparingTo(DEFAULT_AVERAGE_RESPONSE_TIME);
        assertThat(testSupportMetrics.getFirstContactResolutionRate()).isEqualByComparingTo(DEFAULT_FIRST_CONTACT_RESOLUTION_RATE);
        assertThat(testSupportMetrics.getCustomerSatisfactionScore()).isEqualByComparingTo(DEFAULT_CUSTOMER_SATISFACTION_SCORE);
        assertThat(testSupportMetrics.getChatSessions()).isEqualTo(DEFAULT_CHAT_SESSIONS);
        assertThat(testSupportMetrics.getAverageChatDuration()).isEqualByComparingTo(DEFAULT_AVERAGE_CHAT_DURATION);
        assertThat(testSupportMetrics.getChatAbandonmentRate()).isEqualByComparingTo(DEFAULT_CHAT_ABANDONMENT_RATE);
        assertThat(testSupportMetrics.getKbArticleViews()).isEqualTo(DEFAULT_KB_ARTICLE_VIEWS);
        assertThat(testSupportMetrics.getKbArticleRating()).isEqualByComparingTo(DEFAULT_KB_ARTICLE_RATING);
        assertThat(testSupportMetrics.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testSupportMetrics.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
    }

    @Test
    @Transactional
    void createSupportMetricsWithExistingId() throws Exception {
        // Create the SupportMetrics with an existing ID
        supportMetrics.setId(1L);
        SupportMetricsDTO supportMetricsDTO = supportMetricsMapper.toDto(supportMetrics);

        int databaseSizeBeforeCreate = supportMetricsRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportMetricsSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restSupportMetricsMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportMetricsDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SupportMetrics in the database
        List<SupportMetrics> supportMetricsList = supportMetricsRepository.findAll();
        assertThat(supportMetricsList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportMetricsSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkMetricDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = supportMetricsRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportMetricsSearchRepository.findAll());
        // set the field null
        supportMetrics.setMetricDate(null);

        // Create the SupportMetrics, which fails.
        SupportMetricsDTO supportMetricsDTO = supportMetricsMapper.toDto(supportMetrics);

        restSupportMetricsMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportMetricsDTO))
            )
            .andExpect(status().isBadRequest());

        List<SupportMetrics> supportMetricsList = supportMetricsRepository.findAll();
        assertThat(supportMetricsList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportMetricsSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = supportMetricsRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportMetricsSearchRepository.findAll());
        // set the field null
        supportMetrics.setCreatedDate(null);

        // Create the SupportMetrics, which fails.
        SupportMetricsDTO supportMetricsDTO = supportMetricsMapper.toDto(supportMetrics);

        restSupportMetricsMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportMetricsDTO))
            )
            .andExpect(status().isBadRequest());

        List<SupportMetrics> supportMetricsList = supportMetricsRepository.findAll();
        assertThat(supportMetricsList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportMetricsSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = supportMetricsRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportMetricsSearchRepository.findAll());
        // set the field null
        supportMetrics.setIsActive(null);

        // Create the SupportMetrics, which fails.
        SupportMetricsDTO supportMetricsDTO = supportMetricsMapper.toDto(supportMetrics);

        restSupportMetricsMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportMetricsDTO))
            )
            .andExpect(status().isBadRequest());

        List<SupportMetrics> supportMetricsList = supportMetricsRepository.findAll();
        assertThat(supportMetricsList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportMetricsSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllSupportMetrics() throws Exception {
        // Initialize the database
        supportMetricsRepository.saveAndFlush(supportMetrics);

        // Get all the supportMetricsList
        restSupportMetricsMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(supportMetrics.getId().intValue())))
            .andExpect(jsonPath("$.[*].metricDate").value(hasItem(DEFAULT_METRIC_DATE.toString())))
            .andExpect(jsonPath("$.[*].totalTickets").value(hasItem(DEFAULT_TOTAL_TICKETS)))
            .andExpect(jsonPath("$.[*].resolvedTickets").value(hasItem(DEFAULT_RESOLVED_TICKETS)))
            .andExpect(jsonPath("$.[*].pendingTickets").value(hasItem(DEFAULT_PENDING_TICKETS)))
            .andExpect(jsonPath("$.[*].escalatedTickets").value(hasItem(DEFAULT_ESCALATED_TICKETS)))
            .andExpect(jsonPath("$.[*].averageResolutionTime").value(hasItem(sameNumber(DEFAULT_AVERAGE_RESOLUTION_TIME))))
            .andExpect(jsonPath("$.[*].averageResponseTime").value(hasItem(sameNumber(DEFAULT_AVERAGE_RESPONSE_TIME))))
            .andExpect(jsonPath("$.[*].firstContactResolutionRate").value(hasItem(sameNumber(DEFAULT_FIRST_CONTACT_RESOLUTION_RATE))))
            .andExpect(jsonPath("$.[*].customerSatisfactionScore").value(hasItem(sameNumber(DEFAULT_CUSTOMER_SATISFACTION_SCORE))))
            .andExpect(jsonPath("$.[*].chatSessions").value(hasItem(DEFAULT_CHAT_SESSIONS)))
            .andExpect(jsonPath("$.[*].averageChatDuration").value(hasItem(sameNumber(DEFAULT_AVERAGE_CHAT_DURATION))))
            .andExpect(jsonPath("$.[*].chatAbandonmentRate").value(hasItem(sameNumber(DEFAULT_CHAT_ABANDONMENT_RATE))))
            .andExpect(jsonPath("$.[*].kbArticleViews").value(hasItem(DEFAULT_KB_ARTICLE_VIEWS)))
            .andExpect(jsonPath("$.[*].kbArticleRating").value(hasItem(sameNumber(DEFAULT_KB_ARTICLE_RATING))))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())));
    }

    @Test
    @Transactional
    void getSupportMetrics() throws Exception {
        // Initialize the database
        supportMetricsRepository.saveAndFlush(supportMetrics);

        // Get the supportMetrics
        restSupportMetricsMockMvc
            .perform(get(ENTITY_API_URL_ID, supportMetrics.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(supportMetrics.getId().intValue()))
            .andExpect(jsonPath("$.metricDate").value(DEFAULT_METRIC_DATE.toString()))
            .andExpect(jsonPath("$.totalTickets").value(DEFAULT_TOTAL_TICKETS))
            .andExpect(jsonPath("$.resolvedTickets").value(DEFAULT_RESOLVED_TICKETS))
            .andExpect(jsonPath("$.pendingTickets").value(DEFAULT_PENDING_TICKETS))
            .andExpect(jsonPath("$.escalatedTickets").value(DEFAULT_ESCALATED_TICKETS))
            .andExpect(jsonPath("$.averageResolutionTime").value(sameNumber(DEFAULT_AVERAGE_RESOLUTION_TIME)))
            .andExpect(jsonPath("$.averageResponseTime").value(sameNumber(DEFAULT_AVERAGE_RESPONSE_TIME)))
            .andExpect(jsonPath("$.firstContactResolutionRate").value(sameNumber(DEFAULT_FIRST_CONTACT_RESOLUTION_RATE)))
            .andExpect(jsonPath("$.customerSatisfactionScore").value(sameNumber(DEFAULT_CUSTOMER_SATISFACTION_SCORE)))
            .andExpect(jsonPath("$.chatSessions").value(DEFAULT_CHAT_SESSIONS))
            .andExpect(jsonPath("$.averageChatDuration").value(sameNumber(DEFAULT_AVERAGE_CHAT_DURATION)))
            .andExpect(jsonPath("$.chatAbandonmentRate").value(sameNumber(DEFAULT_CHAT_ABANDONMENT_RATE)))
            .andExpect(jsonPath("$.kbArticleViews").value(DEFAULT_KB_ARTICLE_VIEWS))
            .andExpect(jsonPath("$.kbArticleRating").value(sameNumber(DEFAULT_KB_ARTICLE_RATING)))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()));
    }

    @Test
    @Transactional
    void getNonExistingSupportMetrics() throws Exception {
        // Get the supportMetrics
        restSupportMetricsMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingSupportMetrics() throws Exception {
        // Initialize the database
        supportMetricsRepository.saveAndFlush(supportMetrics);

        int databaseSizeBeforeUpdate = supportMetricsRepository.findAll().size();
        supportMetricsSearchRepository.save(supportMetrics);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportMetricsSearchRepository.findAll());

        // Update the supportMetrics
        SupportMetrics updatedSupportMetrics = supportMetricsRepository.findById(supportMetrics.getId()).get();
        // Disconnect from session so that the updates on updatedSupportMetrics are not directly saved in db
        em.detach(updatedSupportMetrics);
        updatedSupportMetrics
            .metricDate(UPDATED_METRIC_DATE)
            .totalTickets(UPDATED_TOTAL_TICKETS)
            .resolvedTickets(UPDATED_RESOLVED_TICKETS)
            .pendingTickets(UPDATED_PENDING_TICKETS)
            .escalatedTickets(UPDATED_ESCALATED_TICKETS)
            .averageResolutionTime(UPDATED_AVERAGE_RESOLUTION_TIME)
            .averageResponseTime(UPDATED_AVERAGE_RESPONSE_TIME)
            .firstContactResolutionRate(UPDATED_FIRST_CONTACT_RESOLUTION_RATE)
            .customerSatisfactionScore(UPDATED_CUSTOMER_SATISFACTION_SCORE)
            .chatSessions(UPDATED_CHAT_SESSIONS)
            .averageChatDuration(UPDATED_AVERAGE_CHAT_DURATION)
            .chatAbandonmentRate(UPDATED_CHAT_ABANDONMENT_RATE)
            .kbArticleViews(UPDATED_KB_ARTICLE_VIEWS)
            .kbArticleRating(UPDATED_KB_ARTICLE_RATING)
            .createdDate(UPDATED_CREATED_DATE)
            .isActive(UPDATED_IS_ACTIVE);
        SupportMetricsDTO supportMetricsDTO = supportMetricsMapper.toDto(updatedSupportMetrics);

        restSupportMetricsMockMvc
            .perform(
                put(ENTITY_API_URL_ID, supportMetricsDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(supportMetricsDTO))
            )
            .andExpect(status().isOk());

        // Validate the SupportMetrics in the database
        List<SupportMetrics> supportMetricsList = supportMetricsRepository.findAll();
        assertThat(supportMetricsList).hasSize(databaseSizeBeforeUpdate);
        SupportMetrics testSupportMetrics = supportMetricsList.get(supportMetricsList.size() - 1);
        assertThat(testSupportMetrics.getMetricDate()).isEqualTo(UPDATED_METRIC_DATE);
        assertThat(testSupportMetrics.getTotalTickets()).isEqualTo(UPDATED_TOTAL_TICKETS);
        assertThat(testSupportMetrics.getResolvedTickets()).isEqualTo(UPDATED_RESOLVED_TICKETS);
        assertThat(testSupportMetrics.getPendingTickets()).isEqualTo(UPDATED_PENDING_TICKETS);
        assertThat(testSupportMetrics.getEscalatedTickets()).isEqualTo(UPDATED_ESCALATED_TICKETS);
        assertThat(testSupportMetrics.getAverageResolutionTime()).isEqualByComparingTo(UPDATED_AVERAGE_RESOLUTION_TIME);
        assertThat(testSupportMetrics.getAverageResponseTime()).isEqualByComparingTo(UPDATED_AVERAGE_RESPONSE_TIME);
        assertThat(testSupportMetrics.getFirstContactResolutionRate()).isEqualByComparingTo(UPDATED_FIRST_CONTACT_RESOLUTION_RATE);
        assertThat(testSupportMetrics.getCustomerSatisfactionScore()).isEqualByComparingTo(UPDATED_CUSTOMER_SATISFACTION_SCORE);
        assertThat(testSupportMetrics.getChatSessions()).isEqualTo(UPDATED_CHAT_SESSIONS);
        assertThat(testSupportMetrics.getAverageChatDuration()).isEqualByComparingTo(UPDATED_AVERAGE_CHAT_DURATION);
        assertThat(testSupportMetrics.getChatAbandonmentRate()).isEqualByComparingTo(UPDATED_CHAT_ABANDONMENT_RATE);
        assertThat(testSupportMetrics.getKbArticleViews()).isEqualTo(UPDATED_KB_ARTICLE_VIEWS);
        assertThat(testSupportMetrics.getKbArticleRating()).isEqualByComparingTo(UPDATED_KB_ARTICLE_RATING);
        assertThat(testSupportMetrics.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testSupportMetrics.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportMetricsSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<SupportMetrics> supportMetricsSearchList = IterableUtils.toList(supportMetricsSearchRepository.findAll());
                SupportMetrics testSupportMetricsSearch = supportMetricsSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testSupportMetricsSearch.getMetricDate()).isEqualTo(UPDATED_METRIC_DATE);
                assertThat(testSupportMetricsSearch.getTotalTickets()).isEqualTo(UPDATED_TOTAL_TICKETS);
                assertThat(testSupportMetricsSearch.getResolvedTickets()).isEqualTo(UPDATED_RESOLVED_TICKETS);
                assertThat(testSupportMetricsSearch.getPendingTickets()).isEqualTo(UPDATED_PENDING_TICKETS);
                assertThat(testSupportMetricsSearch.getEscalatedTickets()).isEqualTo(UPDATED_ESCALATED_TICKETS);
                assertThat(testSupportMetricsSearch.getAverageResolutionTime()).isEqualByComparingTo(UPDATED_AVERAGE_RESOLUTION_TIME);
                assertThat(testSupportMetricsSearch.getAverageResponseTime()).isEqualByComparingTo(UPDATED_AVERAGE_RESPONSE_TIME);
                assertThat(testSupportMetricsSearch.getFirstContactResolutionRate())
                    .isEqualByComparingTo(UPDATED_FIRST_CONTACT_RESOLUTION_RATE);
                assertThat(testSupportMetricsSearch.getCustomerSatisfactionScore())
                    .isEqualByComparingTo(UPDATED_CUSTOMER_SATISFACTION_SCORE);
                assertThat(testSupportMetricsSearch.getChatSessions()).isEqualTo(UPDATED_CHAT_SESSIONS);
                assertThat(testSupportMetricsSearch.getAverageChatDuration()).isEqualByComparingTo(UPDATED_AVERAGE_CHAT_DURATION);
                assertThat(testSupportMetricsSearch.getChatAbandonmentRate()).isEqualByComparingTo(UPDATED_CHAT_ABANDONMENT_RATE);
                assertThat(testSupportMetricsSearch.getKbArticleViews()).isEqualTo(UPDATED_KB_ARTICLE_VIEWS);
                assertThat(testSupportMetricsSearch.getKbArticleRating()).isEqualByComparingTo(UPDATED_KB_ARTICLE_RATING);
                assertThat(testSupportMetricsSearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testSupportMetricsSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
            });
    }

    @Test
    @Transactional
    void putNonExistingSupportMetrics() throws Exception {
        int databaseSizeBeforeUpdate = supportMetricsRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportMetricsSearchRepository.findAll());
        supportMetrics.setId(count.incrementAndGet());

        // Create the SupportMetrics
        SupportMetricsDTO supportMetricsDTO = supportMetricsMapper.toDto(supportMetrics);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSupportMetricsMockMvc
            .perform(
                put(ENTITY_API_URL_ID, supportMetricsDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(supportMetricsDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SupportMetrics in the database
        List<SupportMetrics> supportMetricsList = supportMetricsRepository.findAll();
        assertThat(supportMetricsList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportMetricsSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchSupportMetrics() throws Exception {
        int databaseSizeBeforeUpdate = supportMetricsRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportMetricsSearchRepository.findAll());
        supportMetrics.setId(count.incrementAndGet());

        // Create the SupportMetrics
        SupportMetricsDTO supportMetricsDTO = supportMetricsMapper.toDto(supportMetrics);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSupportMetricsMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(supportMetricsDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SupportMetrics in the database
        List<SupportMetrics> supportMetricsList = supportMetricsRepository.findAll();
        assertThat(supportMetricsList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportMetricsSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamSupportMetrics() throws Exception {
        int databaseSizeBeforeUpdate = supportMetricsRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportMetricsSearchRepository.findAll());
        supportMetrics.setId(count.incrementAndGet());

        // Create the SupportMetrics
        SupportMetricsDTO supportMetricsDTO = supportMetricsMapper.toDto(supportMetrics);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSupportMetricsMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(supportMetricsDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the SupportMetrics in the database
        List<SupportMetrics> supportMetricsList = supportMetricsRepository.findAll();
        assertThat(supportMetricsList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportMetricsSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateSupportMetricsWithPatch() throws Exception {
        // Initialize the database
        supportMetricsRepository.saveAndFlush(supportMetrics);

        int databaseSizeBeforeUpdate = supportMetricsRepository.findAll().size();

        // Update the supportMetrics using partial update
        SupportMetrics partialUpdatedSupportMetrics = new SupportMetrics();
        partialUpdatedSupportMetrics.setId(supportMetrics.getId());

        partialUpdatedSupportMetrics
            .metricDate(UPDATED_METRIC_DATE)
            .totalTickets(UPDATED_TOTAL_TICKETS)
            .resolvedTickets(UPDATED_RESOLVED_TICKETS)
            .averageResolutionTime(UPDATED_AVERAGE_RESOLUTION_TIME)
            .averageResponseTime(UPDATED_AVERAGE_RESPONSE_TIME)
            .firstContactResolutionRate(UPDATED_FIRST_CONTACT_RESOLUTION_RATE)
            .customerSatisfactionScore(UPDATED_CUSTOMER_SATISFACTION_SCORE)
            .chatSessions(UPDATED_CHAT_SESSIONS)
            .kbArticleViews(UPDATED_KB_ARTICLE_VIEWS)
            .kbArticleRating(UPDATED_KB_ARTICLE_RATING)
            .createdDate(UPDATED_CREATED_DATE)
            .isActive(UPDATED_IS_ACTIVE);

        restSupportMetricsMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSupportMetrics.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedSupportMetrics))
            )
            .andExpect(status().isOk());

        // Validate the SupportMetrics in the database
        List<SupportMetrics> supportMetricsList = supportMetricsRepository.findAll();
        assertThat(supportMetricsList).hasSize(databaseSizeBeforeUpdate);
        SupportMetrics testSupportMetrics = supportMetricsList.get(supportMetricsList.size() - 1);
        assertThat(testSupportMetrics.getMetricDate()).isEqualTo(UPDATED_METRIC_DATE);
        assertThat(testSupportMetrics.getTotalTickets()).isEqualTo(UPDATED_TOTAL_TICKETS);
        assertThat(testSupportMetrics.getResolvedTickets()).isEqualTo(UPDATED_RESOLVED_TICKETS);
        assertThat(testSupportMetrics.getPendingTickets()).isEqualTo(DEFAULT_PENDING_TICKETS);
        assertThat(testSupportMetrics.getEscalatedTickets()).isEqualTo(DEFAULT_ESCALATED_TICKETS);
        assertThat(testSupportMetrics.getAverageResolutionTime()).isEqualByComparingTo(UPDATED_AVERAGE_RESOLUTION_TIME);
        assertThat(testSupportMetrics.getAverageResponseTime()).isEqualByComparingTo(UPDATED_AVERAGE_RESPONSE_TIME);
        assertThat(testSupportMetrics.getFirstContactResolutionRate()).isEqualByComparingTo(UPDATED_FIRST_CONTACT_RESOLUTION_RATE);
        assertThat(testSupportMetrics.getCustomerSatisfactionScore()).isEqualByComparingTo(UPDATED_CUSTOMER_SATISFACTION_SCORE);
        assertThat(testSupportMetrics.getChatSessions()).isEqualTo(UPDATED_CHAT_SESSIONS);
        assertThat(testSupportMetrics.getAverageChatDuration()).isEqualByComparingTo(DEFAULT_AVERAGE_CHAT_DURATION);
        assertThat(testSupportMetrics.getChatAbandonmentRate()).isEqualByComparingTo(DEFAULT_CHAT_ABANDONMENT_RATE);
        assertThat(testSupportMetrics.getKbArticleViews()).isEqualTo(UPDATED_KB_ARTICLE_VIEWS);
        assertThat(testSupportMetrics.getKbArticleRating()).isEqualByComparingTo(UPDATED_KB_ARTICLE_RATING);
        assertThat(testSupportMetrics.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testSupportMetrics.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void fullUpdateSupportMetricsWithPatch() throws Exception {
        // Initialize the database
        supportMetricsRepository.saveAndFlush(supportMetrics);

        int databaseSizeBeforeUpdate = supportMetricsRepository.findAll().size();

        // Update the supportMetrics using partial update
        SupportMetrics partialUpdatedSupportMetrics = new SupportMetrics();
        partialUpdatedSupportMetrics.setId(supportMetrics.getId());

        partialUpdatedSupportMetrics
            .metricDate(UPDATED_METRIC_DATE)
            .totalTickets(UPDATED_TOTAL_TICKETS)
            .resolvedTickets(UPDATED_RESOLVED_TICKETS)
            .pendingTickets(UPDATED_PENDING_TICKETS)
            .escalatedTickets(UPDATED_ESCALATED_TICKETS)
            .averageResolutionTime(UPDATED_AVERAGE_RESOLUTION_TIME)
            .averageResponseTime(UPDATED_AVERAGE_RESPONSE_TIME)
            .firstContactResolutionRate(UPDATED_FIRST_CONTACT_RESOLUTION_RATE)
            .customerSatisfactionScore(UPDATED_CUSTOMER_SATISFACTION_SCORE)
            .chatSessions(UPDATED_CHAT_SESSIONS)
            .averageChatDuration(UPDATED_AVERAGE_CHAT_DURATION)
            .chatAbandonmentRate(UPDATED_CHAT_ABANDONMENT_RATE)
            .kbArticleViews(UPDATED_KB_ARTICLE_VIEWS)
            .kbArticleRating(UPDATED_KB_ARTICLE_RATING)
            .createdDate(UPDATED_CREATED_DATE)
            .isActive(UPDATED_IS_ACTIVE);

        restSupportMetricsMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSupportMetrics.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedSupportMetrics))
            )
            .andExpect(status().isOk());

        // Validate the SupportMetrics in the database
        List<SupportMetrics> supportMetricsList = supportMetricsRepository.findAll();
        assertThat(supportMetricsList).hasSize(databaseSizeBeforeUpdate);
        SupportMetrics testSupportMetrics = supportMetricsList.get(supportMetricsList.size() - 1);
        assertThat(testSupportMetrics.getMetricDate()).isEqualTo(UPDATED_METRIC_DATE);
        assertThat(testSupportMetrics.getTotalTickets()).isEqualTo(UPDATED_TOTAL_TICKETS);
        assertThat(testSupportMetrics.getResolvedTickets()).isEqualTo(UPDATED_RESOLVED_TICKETS);
        assertThat(testSupportMetrics.getPendingTickets()).isEqualTo(UPDATED_PENDING_TICKETS);
        assertThat(testSupportMetrics.getEscalatedTickets()).isEqualTo(UPDATED_ESCALATED_TICKETS);
        assertThat(testSupportMetrics.getAverageResolutionTime()).isEqualByComparingTo(UPDATED_AVERAGE_RESOLUTION_TIME);
        assertThat(testSupportMetrics.getAverageResponseTime()).isEqualByComparingTo(UPDATED_AVERAGE_RESPONSE_TIME);
        assertThat(testSupportMetrics.getFirstContactResolutionRate()).isEqualByComparingTo(UPDATED_FIRST_CONTACT_RESOLUTION_RATE);
        assertThat(testSupportMetrics.getCustomerSatisfactionScore()).isEqualByComparingTo(UPDATED_CUSTOMER_SATISFACTION_SCORE);
        assertThat(testSupportMetrics.getChatSessions()).isEqualTo(UPDATED_CHAT_SESSIONS);
        assertThat(testSupportMetrics.getAverageChatDuration()).isEqualByComparingTo(UPDATED_AVERAGE_CHAT_DURATION);
        assertThat(testSupportMetrics.getChatAbandonmentRate()).isEqualByComparingTo(UPDATED_CHAT_ABANDONMENT_RATE);
        assertThat(testSupportMetrics.getKbArticleViews()).isEqualTo(UPDATED_KB_ARTICLE_VIEWS);
        assertThat(testSupportMetrics.getKbArticleRating()).isEqualByComparingTo(UPDATED_KB_ARTICLE_RATING);
        assertThat(testSupportMetrics.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testSupportMetrics.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void patchNonExistingSupportMetrics() throws Exception {
        int databaseSizeBeforeUpdate = supportMetricsRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportMetricsSearchRepository.findAll());
        supportMetrics.setId(count.incrementAndGet());

        // Create the SupportMetrics
        SupportMetricsDTO supportMetricsDTO = supportMetricsMapper.toDto(supportMetrics);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSupportMetricsMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, supportMetricsDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(supportMetricsDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SupportMetrics in the database
        List<SupportMetrics> supportMetricsList = supportMetricsRepository.findAll();
        assertThat(supportMetricsList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportMetricsSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchSupportMetrics() throws Exception {
        int databaseSizeBeforeUpdate = supportMetricsRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportMetricsSearchRepository.findAll());
        supportMetrics.setId(count.incrementAndGet());

        // Create the SupportMetrics
        SupportMetricsDTO supportMetricsDTO = supportMetricsMapper.toDto(supportMetrics);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSupportMetricsMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(supportMetricsDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SupportMetrics in the database
        List<SupportMetrics> supportMetricsList = supportMetricsRepository.findAll();
        assertThat(supportMetricsList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportMetricsSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamSupportMetrics() throws Exception {
        int databaseSizeBeforeUpdate = supportMetricsRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportMetricsSearchRepository.findAll());
        supportMetrics.setId(count.incrementAndGet());

        // Create the SupportMetrics
        SupportMetricsDTO supportMetricsDTO = supportMetricsMapper.toDto(supportMetrics);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSupportMetricsMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(supportMetricsDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the SupportMetrics in the database
        List<SupportMetrics> supportMetricsList = supportMetricsRepository.findAll();
        assertThat(supportMetricsList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportMetricsSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteSupportMetrics() throws Exception {
        // Initialize the database
        supportMetricsRepository.saveAndFlush(supportMetrics);
        supportMetricsRepository.save(supportMetrics);
        supportMetricsSearchRepository.save(supportMetrics);

        int databaseSizeBeforeDelete = supportMetricsRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(supportMetricsSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the supportMetrics
        restSupportMetricsMockMvc
            .perform(delete(ENTITY_API_URL_ID, supportMetrics.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<SupportMetrics> supportMetricsList = supportMetricsRepository.findAll();
        assertThat(supportMetricsList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(supportMetricsSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchSupportMetrics() throws Exception {
        // Initialize the database
        supportMetrics = supportMetricsRepository.saveAndFlush(supportMetrics);
        supportMetricsSearchRepository.save(supportMetrics);

        // Search the supportMetrics
        restSupportMetricsMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + supportMetrics.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(supportMetrics.getId().intValue())))
            .andExpect(jsonPath("$.[*].metricDate").value(hasItem(DEFAULT_METRIC_DATE.toString())))
            .andExpect(jsonPath("$.[*].totalTickets").value(hasItem(DEFAULT_TOTAL_TICKETS)))
            .andExpect(jsonPath("$.[*].resolvedTickets").value(hasItem(DEFAULT_RESOLVED_TICKETS)))
            .andExpect(jsonPath("$.[*].pendingTickets").value(hasItem(DEFAULT_PENDING_TICKETS)))
            .andExpect(jsonPath("$.[*].escalatedTickets").value(hasItem(DEFAULT_ESCALATED_TICKETS)))
            .andExpect(jsonPath("$.[*].averageResolutionTime").value(hasItem(sameNumber(DEFAULT_AVERAGE_RESOLUTION_TIME))))
            .andExpect(jsonPath("$.[*].averageResponseTime").value(hasItem(sameNumber(DEFAULT_AVERAGE_RESPONSE_TIME))))
            .andExpect(jsonPath("$.[*].firstContactResolutionRate").value(hasItem(sameNumber(DEFAULT_FIRST_CONTACT_RESOLUTION_RATE))))
            .andExpect(jsonPath("$.[*].customerSatisfactionScore").value(hasItem(sameNumber(DEFAULT_CUSTOMER_SATISFACTION_SCORE))))
            .andExpect(jsonPath("$.[*].chatSessions").value(hasItem(DEFAULT_CHAT_SESSIONS)))
            .andExpect(jsonPath("$.[*].averageChatDuration").value(hasItem(sameNumber(DEFAULT_AVERAGE_CHAT_DURATION))))
            .andExpect(jsonPath("$.[*].chatAbandonmentRate").value(hasItem(sameNumber(DEFAULT_CHAT_ABANDONMENT_RATE))))
            .andExpect(jsonPath("$.[*].kbArticleViews").value(hasItem(DEFAULT_KB_ARTICLE_VIEWS)))
            .andExpect(jsonPath("$.[*].kbArticleRating").value(hasItem(sameNumber(DEFAULT_KB_ARTICLE_RATING))))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())));
    }
}
