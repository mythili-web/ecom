package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.ChatMessage;
import com.ecom.domain.ChatSession;
import com.ecom.domain.SupportAgent;
import com.ecom.domain.User;
import com.ecom.domain.UserProfile;
import com.ecom.domain.enumeration.ChatSource;
import com.ecom.domain.enumeration.ChatStatus;
import com.ecom.repository.ChatSessionRepository;
import com.ecom.repository.search.ChatSessionSearchRepository;
import com.ecom.service.criteria.ChatSessionCriteria;
import com.ecom.service.dto.ChatSessionDTO;
import com.ecom.service.mapper.ChatSessionMapper;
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
 * Integration tests for the {@link ChatSessionResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ChatSessionResourceIT {

    private static final String DEFAULT_SESSION_ID = "AAAAAAAAAA";
    private static final String UPDATED_SESSION_ID = "BBBBBBBBBB";

    private static final ChatStatus DEFAULT_SESSION_STATUS = ChatStatus.QUEUED;
    private static final ChatStatus UPDATED_SESSION_STATUS = ChatStatus.ACTIVE;

    private static final Instant DEFAULT_START_TIME = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_START_TIME = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_END_TIME = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_END_TIME = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Integer DEFAULT_WAIT_TIME = 0;
    private static final Integer UPDATED_WAIT_TIME = 1;
    private static final Integer SMALLER_WAIT_TIME = 0 - 1;

    private static final Integer DEFAULT_RESPONSE_TIME = 0;
    private static final Integer UPDATED_RESPONSE_TIME = 1;
    private static final Integer SMALLER_RESPONSE_TIME = 0 - 1;

    private static final Integer DEFAULT_CUSTOMER_SATISFACTION_RATING = 1;
    private static final Integer UPDATED_CUSTOMER_SATISFACTION_RATING = 2;
    private static final Integer SMALLER_CUSTOMER_SATISFACTION_RATING = 1 - 1;

    private static final String DEFAULT_CHAT_TRANSCRIPT = "AAAAAAAAAA";
    private static final String UPDATED_CHAT_TRANSCRIPT = "BBBBBBBBBB";

    private static final String DEFAULT_TAGS = "AAAAAAAAAA";
    private static final String UPDATED_TAGS = "BBBBBBBBBB";

    private static final Integer DEFAULT_TRANSFER_COUNT = 0;
    private static final Integer UPDATED_TRANSFER_COUNT = 1;
    private static final Integer SMALLER_TRANSFER_COUNT = 0 - 1;

    private static final String DEFAULT_TRANSFER_REASON = "AAAAAAAAAA";
    private static final String UPDATED_TRANSFER_REASON = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_PROACTIVE = false;
    private static final Boolean UPDATED_IS_PROACTIVE = true;

    private static final ChatSource DEFAULT_SOURCE = ChatSource.WEBSITE;
    private static final ChatSource UPDATED_SOURCE = ChatSource.MOBILE_APP;

    private static final String DEFAULT_IP_ADDRESS = "AAAAAAAAAA";
    private static final String UPDATED_IP_ADDRESS = "BBBBBBBBBB";

    private static final String DEFAULT_USER_AGENT = "AAAAAAAAAA";
    private static final String UPDATED_USER_AGENT = "BBBBBBBBBB";

    private static final String DEFAULT_REFERRER_URL = "AAAAAAAAAA";
    private static final String UPDATED_REFERRER_URL = "BBBBBBBBBB";

    private static final Long DEFAULT_GEO_LOCATION_ID = 1L;
    private static final Long UPDATED_GEO_LOCATION_ID = 2L;
    private static final Long SMALLER_GEO_LOCATION_ID = 1L - 1L;

    private static final String DEFAULT_LANGUAGE = "AAAAAAAAAA";
    private static final String UPDATED_LANGUAGE = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_UPDATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_UPDATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/chat-sessions";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/chat-sessions";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ChatSessionRepository chatSessionRepository;

    @Autowired
    private ChatSessionMapper chatSessionMapper;

    @Autowired
    private ChatSessionSearchRepository chatSessionSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restChatSessionMockMvc;

    private ChatSession chatSession;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ChatSession createEntity(EntityManager em) {
        ChatSession chatSession = new ChatSession()
            .sessionId(DEFAULT_SESSION_ID)
            .sessionStatus(DEFAULT_SESSION_STATUS)
            .startTime(DEFAULT_START_TIME)
            .endTime(DEFAULT_END_TIME)
            .waitTime(DEFAULT_WAIT_TIME)
            .responseTime(DEFAULT_RESPONSE_TIME)
            .customerSatisfactionRating(DEFAULT_CUSTOMER_SATISFACTION_RATING)
            .chatTranscript(DEFAULT_CHAT_TRANSCRIPT)
            .tags(DEFAULT_TAGS)
            .transferCount(DEFAULT_TRANSFER_COUNT)
            .transferReason(DEFAULT_TRANSFER_REASON)
            .isProactive(DEFAULT_IS_PROACTIVE)
            .source(DEFAULT_SOURCE)
            .ipAddress(DEFAULT_IP_ADDRESS)
            .userAgent(DEFAULT_USER_AGENT)
            .referrerUrl(DEFAULT_REFERRER_URL)
            .geoLocationId(DEFAULT_GEO_LOCATION_ID)
            .language(DEFAULT_LANGUAGE)
            .isActive(DEFAULT_IS_ACTIVE)
            .createdDate(DEFAULT_CREATED_DATE)
            .updatedDate(DEFAULT_UPDATED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        chatSession.setCreatedBy(user);
        return chatSession;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ChatSession createUpdatedEntity(EntityManager em) {
        ChatSession chatSession = new ChatSession()
            .sessionId(UPDATED_SESSION_ID)
            .sessionStatus(UPDATED_SESSION_STATUS)
            .startTime(UPDATED_START_TIME)
            .endTime(UPDATED_END_TIME)
            .waitTime(UPDATED_WAIT_TIME)
            .responseTime(UPDATED_RESPONSE_TIME)
            .customerSatisfactionRating(UPDATED_CUSTOMER_SATISFACTION_RATING)
            .chatTranscript(UPDATED_CHAT_TRANSCRIPT)
            .tags(UPDATED_TAGS)
            .transferCount(UPDATED_TRANSFER_COUNT)
            .transferReason(UPDATED_TRANSFER_REASON)
            .isProactive(UPDATED_IS_PROACTIVE)
            .source(UPDATED_SOURCE)
            .ipAddress(UPDATED_IP_ADDRESS)
            .userAgent(UPDATED_USER_AGENT)
            .referrerUrl(UPDATED_REFERRER_URL)
            .geoLocationId(UPDATED_GEO_LOCATION_ID)
            .language(UPDATED_LANGUAGE)
            .isActive(UPDATED_IS_ACTIVE)
            .createdDate(UPDATED_CREATED_DATE)
            .updatedDate(UPDATED_UPDATED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        chatSession.setCreatedBy(user);
        return chatSession;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        chatSessionSearchRepository.deleteAll();
        assertThat(chatSessionSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        chatSession = createEntity(em);
    }

    @Test
    @Transactional
    void createChatSession() throws Exception {
        int databaseSizeBeforeCreate = chatSessionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        // Create the ChatSession
        ChatSessionDTO chatSessionDTO = chatSessionMapper.toDto(chatSession);
        restChatSessionMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(chatSessionDTO))
            )
            .andExpect(status().isCreated());

        // Validate the ChatSession in the database
        List<ChatSession> chatSessionList = chatSessionRepository.findAll();
        assertThat(chatSessionList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        ChatSession testChatSession = chatSessionList.get(chatSessionList.size() - 1);
        assertThat(testChatSession.getSessionId()).isEqualTo(DEFAULT_SESSION_ID);
        assertThat(testChatSession.getSessionStatus()).isEqualTo(DEFAULT_SESSION_STATUS);
        assertThat(testChatSession.getStartTime()).isEqualTo(DEFAULT_START_TIME);
        assertThat(testChatSession.getEndTime()).isEqualTo(DEFAULT_END_TIME);
        assertThat(testChatSession.getWaitTime()).isEqualTo(DEFAULT_WAIT_TIME);
        assertThat(testChatSession.getResponseTime()).isEqualTo(DEFAULT_RESPONSE_TIME);
        assertThat(testChatSession.getCustomerSatisfactionRating()).isEqualTo(DEFAULT_CUSTOMER_SATISFACTION_RATING);
        assertThat(testChatSession.getChatTranscript()).isEqualTo(DEFAULT_CHAT_TRANSCRIPT);
        assertThat(testChatSession.getTags()).isEqualTo(DEFAULT_TAGS);
        assertThat(testChatSession.getTransferCount()).isEqualTo(DEFAULT_TRANSFER_COUNT);
        assertThat(testChatSession.getTransferReason()).isEqualTo(DEFAULT_TRANSFER_REASON);
        assertThat(testChatSession.getIsProactive()).isEqualTo(DEFAULT_IS_PROACTIVE);
        assertThat(testChatSession.getSource()).isEqualTo(DEFAULT_SOURCE);
        assertThat(testChatSession.getIpAddress()).isEqualTo(DEFAULT_IP_ADDRESS);
        assertThat(testChatSession.getUserAgent()).isEqualTo(DEFAULT_USER_AGENT);
        assertThat(testChatSession.getReferrerUrl()).isEqualTo(DEFAULT_REFERRER_URL);
        assertThat(testChatSession.getGeoLocationId()).isEqualTo(DEFAULT_GEO_LOCATION_ID);
        assertThat(testChatSession.getLanguage()).isEqualTo(DEFAULT_LANGUAGE);
        assertThat(testChatSession.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testChatSession.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testChatSession.getUpdatedDate()).isEqualTo(DEFAULT_UPDATED_DATE);
    }

    @Test
    @Transactional
    void createChatSessionWithExistingId() throws Exception {
        // Create the ChatSession with an existing ID
        chatSession.setId(1L);
        ChatSessionDTO chatSessionDTO = chatSessionMapper.toDto(chatSession);

        int databaseSizeBeforeCreate = chatSessionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restChatSessionMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(chatSessionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ChatSession in the database
        List<ChatSession> chatSessionList = chatSessionRepository.findAll();
        assertThat(chatSessionList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkSessionIdIsRequired() throws Exception {
        int databaseSizeBeforeTest = chatSessionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        // set the field null
        chatSession.setSessionId(null);

        // Create the ChatSession, which fails.
        ChatSessionDTO chatSessionDTO = chatSessionMapper.toDto(chatSession);

        restChatSessionMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(chatSessionDTO))
            )
            .andExpect(status().isBadRequest());

        List<ChatSession> chatSessionList = chatSessionRepository.findAll();
        assertThat(chatSessionList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkSessionStatusIsRequired() throws Exception {
        int databaseSizeBeforeTest = chatSessionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        // set the field null
        chatSession.setSessionStatus(null);

        // Create the ChatSession, which fails.
        ChatSessionDTO chatSessionDTO = chatSessionMapper.toDto(chatSession);

        restChatSessionMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(chatSessionDTO))
            )
            .andExpect(status().isBadRequest());

        List<ChatSession> chatSessionList = chatSessionRepository.findAll();
        assertThat(chatSessionList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkStartTimeIsRequired() throws Exception {
        int databaseSizeBeforeTest = chatSessionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        // set the field null
        chatSession.setStartTime(null);

        // Create the ChatSession, which fails.
        ChatSessionDTO chatSessionDTO = chatSessionMapper.toDto(chatSession);

        restChatSessionMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(chatSessionDTO))
            )
            .andExpect(status().isBadRequest());

        List<ChatSession> chatSessionList = chatSessionRepository.findAll();
        assertThat(chatSessionList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsProactiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = chatSessionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        // set the field null
        chatSession.setIsProactive(null);

        // Create the ChatSession, which fails.
        ChatSessionDTO chatSessionDTO = chatSessionMapper.toDto(chatSession);

        restChatSessionMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(chatSessionDTO))
            )
            .andExpect(status().isBadRequest());

        List<ChatSession> chatSessionList = chatSessionRepository.findAll();
        assertThat(chatSessionList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkSourceIsRequired() throws Exception {
        int databaseSizeBeforeTest = chatSessionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        // set the field null
        chatSession.setSource(null);

        // Create the ChatSession, which fails.
        ChatSessionDTO chatSessionDTO = chatSessionMapper.toDto(chatSession);

        restChatSessionMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(chatSessionDTO))
            )
            .andExpect(status().isBadRequest());

        List<ChatSession> chatSessionList = chatSessionRepository.findAll();
        assertThat(chatSessionList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = chatSessionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        // set the field null
        chatSession.setIsActive(null);

        // Create the ChatSession, which fails.
        ChatSessionDTO chatSessionDTO = chatSessionMapper.toDto(chatSession);

        restChatSessionMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(chatSessionDTO))
            )
            .andExpect(status().isBadRequest());

        List<ChatSession> chatSessionList = chatSessionRepository.findAll();
        assertThat(chatSessionList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = chatSessionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        // set the field null
        chatSession.setCreatedDate(null);

        // Create the ChatSession, which fails.
        ChatSessionDTO chatSessionDTO = chatSessionMapper.toDto(chatSession);

        restChatSessionMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(chatSessionDTO))
            )
            .andExpect(status().isBadRequest());

        List<ChatSession> chatSessionList = chatSessionRepository.findAll();
        assertThat(chatSessionList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllChatSessions() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList
        restChatSessionMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(chatSession.getId().intValue())))
            .andExpect(jsonPath("$.[*].sessionId").value(hasItem(DEFAULT_SESSION_ID)))
            .andExpect(jsonPath("$.[*].sessionStatus").value(hasItem(DEFAULT_SESSION_STATUS.toString())))
            .andExpect(jsonPath("$.[*].startTime").value(hasItem(DEFAULT_START_TIME.toString())))
            .andExpect(jsonPath("$.[*].endTime").value(hasItem(DEFAULT_END_TIME.toString())))
            .andExpect(jsonPath("$.[*].waitTime").value(hasItem(DEFAULT_WAIT_TIME)))
            .andExpect(jsonPath("$.[*].responseTime").value(hasItem(DEFAULT_RESPONSE_TIME)))
            .andExpect(jsonPath("$.[*].customerSatisfactionRating").value(hasItem(DEFAULT_CUSTOMER_SATISFACTION_RATING)))
            .andExpect(jsonPath("$.[*].chatTranscript").value(hasItem(DEFAULT_CHAT_TRANSCRIPT)))
            .andExpect(jsonPath("$.[*].tags").value(hasItem(DEFAULT_TAGS)))
            .andExpect(jsonPath("$.[*].transferCount").value(hasItem(DEFAULT_TRANSFER_COUNT)))
            .andExpect(jsonPath("$.[*].transferReason").value(hasItem(DEFAULT_TRANSFER_REASON)))
            .andExpect(jsonPath("$.[*].isProactive").value(hasItem(DEFAULT_IS_PROACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].source").value(hasItem(DEFAULT_SOURCE.toString())))
            .andExpect(jsonPath("$.[*].ipAddress").value(hasItem(DEFAULT_IP_ADDRESS)))
            .andExpect(jsonPath("$.[*].userAgent").value(hasItem(DEFAULT_USER_AGENT)))
            .andExpect(jsonPath("$.[*].referrerUrl").value(hasItem(DEFAULT_REFERRER_URL)))
            .andExpect(jsonPath("$.[*].geoLocationId").value(hasItem(DEFAULT_GEO_LOCATION_ID.intValue())))
            .andExpect(jsonPath("$.[*].language").value(hasItem(DEFAULT_LANGUAGE)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].updatedDate").value(hasItem(DEFAULT_UPDATED_DATE.toString())));
    }

    @Test
    @Transactional
    void getChatSession() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get the chatSession
        restChatSessionMockMvc
            .perform(get(ENTITY_API_URL_ID, chatSession.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(chatSession.getId().intValue()))
            .andExpect(jsonPath("$.sessionId").value(DEFAULT_SESSION_ID))
            .andExpect(jsonPath("$.sessionStatus").value(DEFAULT_SESSION_STATUS.toString()))
            .andExpect(jsonPath("$.startTime").value(DEFAULT_START_TIME.toString()))
            .andExpect(jsonPath("$.endTime").value(DEFAULT_END_TIME.toString()))
            .andExpect(jsonPath("$.waitTime").value(DEFAULT_WAIT_TIME))
            .andExpect(jsonPath("$.responseTime").value(DEFAULT_RESPONSE_TIME))
            .andExpect(jsonPath("$.customerSatisfactionRating").value(DEFAULT_CUSTOMER_SATISFACTION_RATING))
            .andExpect(jsonPath("$.chatTranscript").value(DEFAULT_CHAT_TRANSCRIPT))
            .andExpect(jsonPath("$.tags").value(DEFAULT_TAGS))
            .andExpect(jsonPath("$.transferCount").value(DEFAULT_TRANSFER_COUNT))
            .andExpect(jsonPath("$.transferReason").value(DEFAULT_TRANSFER_REASON))
            .andExpect(jsonPath("$.isProactive").value(DEFAULT_IS_PROACTIVE.booleanValue()))
            .andExpect(jsonPath("$.source").value(DEFAULT_SOURCE.toString()))
            .andExpect(jsonPath("$.ipAddress").value(DEFAULT_IP_ADDRESS))
            .andExpect(jsonPath("$.userAgent").value(DEFAULT_USER_AGENT))
            .andExpect(jsonPath("$.referrerUrl").value(DEFAULT_REFERRER_URL))
            .andExpect(jsonPath("$.geoLocationId").value(DEFAULT_GEO_LOCATION_ID.intValue()))
            .andExpect(jsonPath("$.language").value(DEFAULT_LANGUAGE))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.updatedDate").value(DEFAULT_UPDATED_DATE.toString()));
    }

    @Test
    @Transactional
    void getChatSessionsByIdFiltering() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        Long id = chatSession.getId();

        defaultChatSessionShouldBeFound("id.equals=" + id);
        defaultChatSessionShouldNotBeFound("id.notEquals=" + id);

        defaultChatSessionShouldBeFound("id.greaterThanOrEqual=" + id);
        defaultChatSessionShouldNotBeFound("id.greaterThan=" + id);

        defaultChatSessionShouldBeFound("id.lessThanOrEqual=" + id);
        defaultChatSessionShouldNotBeFound("id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllChatSessionsBySessionIdIsEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where sessionId equals to DEFAULT_SESSION_ID
        defaultChatSessionShouldBeFound("sessionId.equals=" + DEFAULT_SESSION_ID);

        // Get all the chatSessionList where sessionId equals to UPDATED_SESSION_ID
        defaultChatSessionShouldNotBeFound("sessionId.equals=" + UPDATED_SESSION_ID);
    }

    @Test
    @Transactional
    void getAllChatSessionsBySessionIdIsInShouldWork() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where sessionId in DEFAULT_SESSION_ID or UPDATED_SESSION_ID
        defaultChatSessionShouldBeFound("sessionId.in=" + DEFAULT_SESSION_ID + "," + UPDATED_SESSION_ID);

        // Get all the chatSessionList where sessionId equals to UPDATED_SESSION_ID
        defaultChatSessionShouldNotBeFound("sessionId.in=" + UPDATED_SESSION_ID);
    }

    @Test
    @Transactional
    void getAllChatSessionsBySessionIdIsNullOrNotNull() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where sessionId is not null
        defaultChatSessionShouldBeFound("sessionId.specified=true");

        // Get all the chatSessionList where sessionId is null
        defaultChatSessionShouldNotBeFound("sessionId.specified=false");
    }

    @Test
    @Transactional
    void getAllChatSessionsBySessionIdContainsSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where sessionId contains DEFAULT_SESSION_ID
        defaultChatSessionShouldBeFound("sessionId.contains=" + DEFAULT_SESSION_ID);

        // Get all the chatSessionList where sessionId contains UPDATED_SESSION_ID
        defaultChatSessionShouldNotBeFound("sessionId.contains=" + UPDATED_SESSION_ID);
    }

    @Test
    @Transactional
    void getAllChatSessionsBySessionIdNotContainsSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where sessionId does not contain DEFAULT_SESSION_ID
        defaultChatSessionShouldNotBeFound("sessionId.doesNotContain=" + DEFAULT_SESSION_ID);

        // Get all the chatSessionList where sessionId does not contain UPDATED_SESSION_ID
        defaultChatSessionShouldBeFound("sessionId.doesNotContain=" + UPDATED_SESSION_ID);
    }

    @Test
    @Transactional
    void getAllChatSessionsBySessionStatusIsEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where sessionStatus equals to DEFAULT_SESSION_STATUS
        defaultChatSessionShouldBeFound("sessionStatus.equals=" + DEFAULT_SESSION_STATUS);

        // Get all the chatSessionList where sessionStatus equals to UPDATED_SESSION_STATUS
        defaultChatSessionShouldNotBeFound("sessionStatus.equals=" + UPDATED_SESSION_STATUS);
    }

    @Test
    @Transactional
    void getAllChatSessionsBySessionStatusIsInShouldWork() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where sessionStatus in DEFAULT_SESSION_STATUS or UPDATED_SESSION_STATUS
        defaultChatSessionShouldBeFound("sessionStatus.in=" + DEFAULT_SESSION_STATUS + "," + UPDATED_SESSION_STATUS);

        // Get all the chatSessionList where sessionStatus equals to UPDATED_SESSION_STATUS
        defaultChatSessionShouldNotBeFound("sessionStatus.in=" + UPDATED_SESSION_STATUS);
    }

    @Test
    @Transactional
    void getAllChatSessionsBySessionStatusIsNullOrNotNull() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where sessionStatus is not null
        defaultChatSessionShouldBeFound("sessionStatus.specified=true");

        // Get all the chatSessionList where sessionStatus is null
        defaultChatSessionShouldNotBeFound("sessionStatus.specified=false");
    }

    @Test
    @Transactional
    void getAllChatSessionsByStartTimeIsEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where startTime equals to DEFAULT_START_TIME
        defaultChatSessionShouldBeFound("startTime.equals=" + DEFAULT_START_TIME);

        // Get all the chatSessionList where startTime equals to UPDATED_START_TIME
        defaultChatSessionShouldNotBeFound("startTime.equals=" + UPDATED_START_TIME);
    }

    @Test
    @Transactional
    void getAllChatSessionsByStartTimeIsInShouldWork() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where startTime in DEFAULT_START_TIME or UPDATED_START_TIME
        defaultChatSessionShouldBeFound("startTime.in=" + DEFAULT_START_TIME + "," + UPDATED_START_TIME);

        // Get all the chatSessionList where startTime equals to UPDATED_START_TIME
        defaultChatSessionShouldNotBeFound("startTime.in=" + UPDATED_START_TIME);
    }

    @Test
    @Transactional
    void getAllChatSessionsByStartTimeIsNullOrNotNull() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where startTime is not null
        defaultChatSessionShouldBeFound("startTime.specified=true");

        // Get all the chatSessionList where startTime is null
        defaultChatSessionShouldNotBeFound("startTime.specified=false");
    }

    @Test
    @Transactional
    void getAllChatSessionsByEndTimeIsEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where endTime equals to DEFAULT_END_TIME
        defaultChatSessionShouldBeFound("endTime.equals=" + DEFAULT_END_TIME);

        // Get all the chatSessionList where endTime equals to UPDATED_END_TIME
        defaultChatSessionShouldNotBeFound("endTime.equals=" + UPDATED_END_TIME);
    }

    @Test
    @Transactional
    void getAllChatSessionsByEndTimeIsInShouldWork() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where endTime in DEFAULT_END_TIME or UPDATED_END_TIME
        defaultChatSessionShouldBeFound("endTime.in=" + DEFAULT_END_TIME + "," + UPDATED_END_TIME);

        // Get all the chatSessionList where endTime equals to UPDATED_END_TIME
        defaultChatSessionShouldNotBeFound("endTime.in=" + UPDATED_END_TIME);
    }

    @Test
    @Transactional
    void getAllChatSessionsByEndTimeIsNullOrNotNull() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where endTime is not null
        defaultChatSessionShouldBeFound("endTime.specified=true");

        // Get all the chatSessionList where endTime is null
        defaultChatSessionShouldNotBeFound("endTime.specified=false");
    }

    @Test
    @Transactional
    void getAllChatSessionsByWaitTimeIsEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where waitTime equals to DEFAULT_WAIT_TIME
        defaultChatSessionShouldBeFound("waitTime.equals=" + DEFAULT_WAIT_TIME);

        // Get all the chatSessionList where waitTime equals to UPDATED_WAIT_TIME
        defaultChatSessionShouldNotBeFound("waitTime.equals=" + UPDATED_WAIT_TIME);
    }

    @Test
    @Transactional
    void getAllChatSessionsByWaitTimeIsInShouldWork() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where waitTime in DEFAULT_WAIT_TIME or UPDATED_WAIT_TIME
        defaultChatSessionShouldBeFound("waitTime.in=" + DEFAULT_WAIT_TIME + "," + UPDATED_WAIT_TIME);

        // Get all the chatSessionList where waitTime equals to UPDATED_WAIT_TIME
        defaultChatSessionShouldNotBeFound("waitTime.in=" + UPDATED_WAIT_TIME);
    }

    @Test
    @Transactional
    void getAllChatSessionsByWaitTimeIsNullOrNotNull() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where waitTime is not null
        defaultChatSessionShouldBeFound("waitTime.specified=true");

        // Get all the chatSessionList where waitTime is null
        defaultChatSessionShouldNotBeFound("waitTime.specified=false");
    }

    @Test
    @Transactional
    void getAllChatSessionsByWaitTimeIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where waitTime is greater than or equal to DEFAULT_WAIT_TIME
        defaultChatSessionShouldBeFound("waitTime.greaterThanOrEqual=" + DEFAULT_WAIT_TIME);

        // Get all the chatSessionList where waitTime is greater than or equal to UPDATED_WAIT_TIME
        defaultChatSessionShouldNotBeFound("waitTime.greaterThanOrEqual=" + UPDATED_WAIT_TIME);
    }

    @Test
    @Transactional
    void getAllChatSessionsByWaitTimeIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where waitTime is less than or equal to DEFAULT_WAIT_TIME
        defaultChatSessionShouldBeFound("waitTime.lessThanOrEqual=" + DEFAULT_WAIT_TIME);

        // Get all the chatSessionList where waitTime is less than or equal to SMALLER_WAIT_TIME
        defaultChatSessionShouldNotBeFound("waitTime.lessThanOrEqual=" + SMALLER_WAIT_TIME);
    }

    @Test
    @Transactional
    void getAllChatSessionsByWaitTimeIsLessThanSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where waitTime is less than DEFAULT_WAIT_TIME
        defaultChatSessionShouldNotBeFound("waitTime.lessThan=" + DEFAULT_WAIT_TIME);

        // Get all the chatSessionList where waitTime is less than UPDATED_WAIT_TIME
        defaultChatSessionShouldBeFound("waitTime.lessThan=" + UPDATED_WAIT_TIME);
    }

    @Test
    @Transactional
    void getAllChatSessionsByWaitTimeIsGreaterThanSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where waitTime is greater than DEFAULT_WAIT_TIME
        defaultChatSessionShouldNotBeFound("waitTime.greaterThan=" + DEFAULT_WAIT_TIME);

        // Get all the chatSessionList where waitTime is greater than SMALLER_WAIT_TIME
        defaultChatSessionShouldBeFound("waitTime.greaterThan=" + SMALLER_WAIT_TIME);
    }

    @Test
    @Transactional
    void getAllChatSessionsByResponseTimeIsEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where responseTime equals to DEFAULT_RESPONSE_TIME
        defaultChatSessionShouldBeFound("responseTime.equals=" + DEFAULT_RESPONSE_TIME);

        // Get all the chatSessionList where responseTime equals to UPDATED_RESPONSE_TIME
        defaultChatSessionShouldNotBeFound("responseTime.equals=" + UPDATED_RESPONSE_TIME);
    }

    @Test
    @Transactional
    void getAllChatSessionsByResponseTimeIsInShouldWork() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where responseTime in DEFAULT_RESPONSE_TIME or UPDATED_RESPONSE_TIME
        defaultChatSessionShouldBeFound("responseTime.in=" + DEFAULT_RESPONSE_TIME + "," + UPDATED_RESPONSE_TIME);

        // Get all the chatSessionList where responseTime equals to UPDATED_RESPONSE_TIME
        defaultChatSessionShouldNotBeFound("responseTime.in=" + UPDATED_RESPONSE_TIME);
    }

    @Test
    @Transactional
    void getAllChatSessionsByResponseTimeIsNullOrNotNull() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where responseTime is not null
        defaultChatSessionShouldBeFound("responseTime.specified=true");

        // Get all the chatSessionList where responseTime is null
        defaultChatSessionShouldNotBeFound("responseTime.specified=false");
    }

    @Test
    @Transactional
    void getAllChatSessionsByResponseTimeIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where responseTime is greater than or equal to DEFAULT_RESPONSE_TIME
        defaultChatSessionShouldBeFound("responseTime.greaterThanOrEqual=" + DEFAULT_RESPONSE_TIME);

        // Get all the chatSessionList where responseTime is greater than or equal to UPDATED_RESPONSE_TIME
        defaultChatSessionShouldNotBeFound("responseTime.greaterThanOrEqual=" + UPDATED_RESPONSE_TIME);
    }

    @Test
    @Transactional
    void getAllChatSessionsByResponseTimeIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where responseTime is less than or equal to DEFAULT_RESPONSE_TIME
        defaultChatSessionShouldBeFound("responseTime.lessThanOrEqual=" + DEFAULT_RESPONSE_TIME);

        // Get all the chatSessionList where responseTime is less than or equal to SMALLER_RESPONSE_TIME
        defaultChatSessionShouldNotBeFound("responseTime.lessThanOrEqual=" + SMALLER_RESPONSE_TIME);
    }

    @Test
    @Transactional
    void getAllChatSessionsByResponseTimeIsLessThanSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where responseTime is less than DEFAULT_RESPONSE_TIME
        defaultChatSessionShouldNotBeFound("responseTime.lessThan=" + DEFAULT_RESPONSE_TIME);

        // Get all the chatSessionList where responseTime is less than UPDATED_RESPONSE_TIME
        defaultChatSessionShouldBeFound("responseTime.lessThan=" + UPDATED_RESPONSE_TIME);
    }

    @Test
    @Transactional
    void getAllChatSessionsByResponseTimeIsGreaterThanSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where responseTime is greater than DEFAULT_RESPONSE_TIME
        defaultChatSessionShouldNotBeFound("responseTime.greaterThan=" + DEFAULT_RESPONSE_TIME);

        // Get all the chatSessionList where responseTime is greater than SMALLER_RESPONSE_TIME
        defaultChatSessionShouldBeFound("responseTime.greaterThan=" + SMALLER_RESPONSE_TIME);
    }

    @Test
    @Transactional
    void getAllChatSessionsByCustomerSatisfactionRatingIsEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where customerSatisfactionRating equals to DEFAULT_CUSTOMER_SATISFACTION_RATING
        defaultChatSessionShouldBeFound("customerSatisfactionRating.equals=" + DEFAULT_CUSTOMER_SATISFACTION_RATING);

        // Get all the chatSessionList where customerSatisfactionRating equals to UPDATED_CUSTOMER_SATISFACTION_RATING
        defaultChatSessionShouldNotBeFound("customerSatisfactionRating.equals=" + UPDATED_CUSTOMER_SATISFACTION_RATING);
    }

    @Test
    @Transactional
    void getAllChatSessionsByCustomerSatisfactionRatingIsInShouldWork() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where customerSatisfactionRating in DEFAULT_CUSTOMER_SATISFACTION_RATING or UPDATED_CUSTOMER_SATISFACTION_RATING
        defaultChatSessionShouldBeFound(
            "customerSatisfactionRating.in=" + DEFAULT_CUSTOMER_SATISFACTION_RATING + "," + UPDATED_CUSTOMER_SATISFACTION_RATING
        );

        // Get all the chatSessionList where customerSatisfactionRating equals to UPDATED_CUSTOMER_SATISFACTION_RATING
        defaultChatSessionShouldNotBeFound("customerSatisfactionRating.in=" + UPDATED_CUSTOMER_SATISFACTION_RATING);
    }

    @Test
    @Transactional
    void getAllChatSessionsByCustomerSatisfactionRatingIsNullOrNotNull() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where customerSatisfactionRating is not null
        defaultChatSessionShouldBeFound("customerSatisfactionRating.specified=true");

        // Get all the chatSessionList where customerSatisfactionRating is null
        defaultChatSessionShouldNotBeFound("customerSatisfactionRating.specified=false");
    }

    @Test
    @Transactional
    void getAllChatSessionsByCustomerSatisfactionRatingIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where customerSatisfactionRating is greater than or equal to DEFAULT_CUSTOMER_SATISFACTION_RATING
        defaultChatSessionShouldBeFound("customerSatisfactionRating.greaterThanOrEqual=" + DEFAULT_CUSTOMER_SATISFACTION_RATING);

        // Get all the chatSessionList where customerSatisfactionRating is greater than or equal to (DEFAULT_CUSTOMER_SATISFACTION_RATING + 1)
        defaultChatSessionShouldNotBeFound("customerSatisfactionRating.greaterThanOrEqual=" + (DEFAULT_CUSTOMER_SATISFACTION_RATING + 1));
    }

    @Test
    @Transactional
    void getAllChatSessionsByCustomerSatisfactionRatingIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where customerSatisfactionRating is less than or equal to DEFAULT_CUSTOMER_SATISFACTION_RATING
        defaultChatSessionShouldBeFound("customerSatisfactionRating.lessThanOrEqual=" + DEFAULT_CUSTOMER_SATISFACTION_RATING);

        // Get all the chatSessionList where customerSatisfactionRating is less than or equal to SMALLER_CUSTOMER_SATISFACTION_RATING
        defaultChatSessionShouldNotBeFound("customerSatisfactionRating.lessThanOrEqual=" + SMALLER_CUSTOMER_SATISFACTION_RATING);
    }

    @Test
    @Transactional
    void getAllChatSessionsByCustomerSatisfactionRatingIsLessThanSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where customerSatisfactionRating is less than DEFAULT_CUSTOMER_SATISFACTION_RATING
        defaultChatSessionShouldNotBeFound("customerSatisfactionRating.lessThan=" + DEFAULT_CUSTOMER_SATISFACTION_RATING);

        // Get all the chatSessionList where customerSatisfactionRating is less than (DEFAULT_CUSTOMER_SATISFACTION_RATING + 1)
        defaultChatSessionShouldBeFound("customerSatisfactionRating.lessThan=" + (DEFAULT_CUSTOMER_SATISFACTION_RATING + 1));
    }

    @Test
    @Transactional
    void getAllChatSessionsByCustomerSatisfactionRatingIsGreaterThanSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where customerSatisfactionRating is greater than DEFAULT_CUSTOMER_SATISFACTION_RATING
        defaultChatSessionShouldNotBeFound("customerSatisfactionRating.greaterThan=" + DEFAULT_CUSTOMER_SATISFACTION_RATING);

        // Get all the chatSessionList where customerSatisfactionRating is greater than SMALLER_CUSTOMER_SATISFACTION_RATING
        defaultChatSessionShouldBeFound("customerSatisfactionRating.greaterThan=" + SMALLER_CUSTOMER_SATISFACTION_RATING);
    }

    @Test
    @Transactional
    void getAllChatSessionsByChatTranscriptIsEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where chatTranscript equals to DEFAULT_CHAT_TRANSCRIPT
        defaultChatSessionShouldBeFound("chatTranscript.equals=" + DEFAULT_CHAT_TRANSCRIPT);

        // Get all the chatSessionList where chatTranscript equals to UPDATED_CHAT_TRANSCRIPT
        defaultChatSessionShouldNotBeFound("chatTranscript.equals=" + UPDATED_CHAT_TRANSCRIPT);
    }

    @Test
    @Transactional
    void getAllChatSessionsByChatTranscriptIsInShouldWork() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where chatTranscript in DEFAULT_CHAT_TRANSCRIPT or UPDATED_CHAT_TRANSCRIPT
        defaultChatSessionShouldBeFound("chatTranscript.in=" + DEFAULT_CHAT_TRANSCRIPT + "," + UPDATED_CHAT_TRANSCRIPT);

        // Get all the chatSessionList where chatTranscript equals to UPDATED_CHAT_TRANSCRIPT
        defaultChatSessionShouldNotBeFound("chatTranscript.in=" + UPDATED_CHAT_TRANSCRIPT);
    }

    @Test
    @Transactional
    void getAllChatSessionsByChatTranscriptIsNullOrNotNull() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where chatTranscript is not null
        defaultChatSessionShouldBeFound("chatTranscript.specified=true");

        // Get all the chatSessionList where chatTranscript is null
        defaultChatSessionShouldNotBeFound("chatTranscript.specified=false");
    }

    @Test
    @Transactional
    void getAllChatSessionsByChatTranscriptContainsSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where chatTranscript contains DEFAULT_CHAT_TRANSCRIPT
        defaultChatSessionShouldBeFound("chatTranscript.contains=" + DEFAULT_CHAT_TRANSCRIPT);

        // Get all the chatSessionList where chatTranscript contains UPDATED_CHAT_TRANSCRIPT
        defaultChatSessionShouldNotBeFound("chatTranscript.contains=" + UPDATED_CHAT_TRANSCRIPT);
    }

    @Test
    @Transactional
    void getAllChatSessionsByChatTranscriptNotContainsSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where chatTranscript does not contain DEFAULT_CHAT_TRANSCRIPT
        defaultChatSessionShouldNotBeFound("chatTranscript.doesNotContain=" + DEFAULT_CHAT_TRANSCRIPT);

        // Get all the chatSessionList where chatTranscript does not contain UPDATED_CHAT_TRANSCRIPT
        defaultChatSessionShouldBeFound("chatTranscript.doesNotContain=" + UPDATED_CHAT_TRANSCRIPT);
    }

    @Test
    @Transactional
    void getAllChatSessionsByTagsIsEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where tags equals to DEFAULT_TAGS
        defaultChatSessionShouldBeFound("tags.equals=" + DEFAULT_TAGS);

        // Get all the chatSessionList where tags equals to UPDATED_TAGS
        defaultChatSessionShouldNotBeFound("tags.equals=" + UPDATED_TAGS);
    }

    @Test
    @Transactional
    void getAllChatSessionsByTagsIsInShouldWork() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where tags in DEFAULT_TAGS or UPDATED_TAGS
        defaultChatSessionShouldBeFound("tags.in=" + DEFAULT_TAGS + "," + UPDATED_TAGS);

        // Get all the chatSessionList where tags equals to UPDATED_TAGS
        defaultChatSessionShouldNotBeFound("tags.in=" + UPDATED_TAGS);
    }

    @Test
    @Transactional
    void getAllChatSessionsByTagsIsNullOrNotNull() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where tags is not null
        defaultChatSessionShouldBeFound("tags.specified=true");

        // Get all the chatSessionList where tags is null
        defaultChatSessionShouldNotBeFound("tags.specified=false");
    }

    @Test
    @Transactional
    void getAllChatSessionsByTagsContainsSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where tags contains DEFAULT_TAGS
        defaultChatSessionShouldBeFound("tags.contains=" + DEFAULT_TAGS);

        // Get all the chatSessionList where tags contains UPDATED_TAGS
        defaultChatSessionShouldNotBeFound("tags.contains=" + UPDATED_TAGS);
    }

    @Test
    @Transactional
    void getAllChatSessionsByTagsNotContainsSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where tags does not contain DEFAULT_TAGS
        defaultChatSessionShouldNotBeFound("tags.doesNotContain=" + DEFAULT_TAGS);

        // Get all the chatSessionList where tags does not contain UPDATED_TAGS
        defaultChatSessionShouldBeFound("tags.doesNotContain=" + UPDATED_TAGS);
    }

    @Test
    @Transactional
    void getAllChatSessionsByTransferCountIsEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where transferCount equals to DEFAULT_TRANSFER_COUNT
        defaultChatSessionShouldBeFound("transferCount.equals=" + DEFAULT_TRANSFER_COUNT);

        // Get all the chatSessionList where transferCount equals to UPDATED_TRANSFER_COUNT
        defaultChatSessionShouldNotBeFound("transferCount.equals=" + UPDATED_TRANSFER_COUNT);
    }

    @Test
    @Transactional
    void getAllChatSessionsByTransferCountIsInShouldWork() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where transferCount in DEFAULT_TRANSFER_COUNT or UPDATED_TRANSFER_COUNT
        defaultChatSessionShouldBeFound("transferCount.in=" + DEFAULT_TRANSFER_COUNT + "," + UPDATED_TRANSFER_COUNT);

        // Get all the chatSessionList where transferCount equals to UPDATED_TRANSFER_COUNT
        defaultChatSessionShouldNotBeFound("transferCount.in=" + UPDATED_TRANSFER_COUNT);
    }

    @Test
    @Transactional
    void getAllChatSessionsByTransferCountIsNullOrNotNull() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where transferCount is not null
        defaultChatSessionShouldBeFound("transferCount.specified=true");

        // Get all the chatSessionList where transferCount is null
        defaultChatSessionShouldNotBeFound("transferCount.specified=false");
    }

    @Test
    @Transactional
    void getAllChatSessionsByTransferCountIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where transferCount is greater than or equal to DEFAULT_TRANSFER_COUNT
        defaultChatSessionShouldBeFound("transferCount.greaterThanOrEqual=" + DEFAULT_TRANSFER_COUNT);

        // Get all the chatSessionList where transferCount is greater than or equal to UPDATED_TRANSFER_COUNT
        defaultChatSessionShouldNotBeFound("transferCount.greaterThanOrEqual=" + UPDATED_TRANSFER_COUNT);
    }

    @Test
    @Transactional
    void getAllChatSessionsByTransferCountIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where transferCount is less than or equal to DEFAULT_TRANSFER_COUNT
        defaultChatSessionShouldBeFound("transferCount.lessThanOrEqual=" + DEFAULT_TRANSFER_COUNT);

        // Get all the chatSessionList where transferCount is less than or equal to SMALLER_TRANSFER_COUNT
        defaultChatSessionShouldNotBeFound("transferCount.lessThanOrEqual=" + SMALLER_TRANSFER_COUNT);
    }

    @Test
    @Transactional
    void getAllChatSessionsByTransferCountIsLessThanSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where transferCount is less than DEFAULT_TRANSFER_COUNT
        defaultChatSessionShouldNotBeFound("transferCount.lessThan=" + DEFAULT_TRANSFER_COUNT);

        // Get all the chatSessionList where transferCount is less than UPDATED_TRANSFER_COUNT
        defaultChatSessionShouldBeFound("transferCount.lessThan=" + UPDATED_TRANSFER_COUNT);
    }

    @Test
    @Transactional
    void getAllChatSessionsByTransferCountIsGreaterThanSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where transferCount is greater than DEFAULT_TRANSFER_COUNT
        defaultChatSessionShouldNotBeFound("transferCount.greaterThan=" + DEFAULT_TRANSFER_COUNT);

        // Get all the chatSessionList where transferCount is greater than SMALLER_TRANSFER_COUNT
        defaultChatSessionShouldBeFound("transferCount.greaterThan=" + SMALLER_TRANSFER_COUNT);
    }

    @Test
    @Transactional
    void getAllChatSessionsByTransferReasonIsEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where transferReason equals to DEFAULT_TRANSFER_REASON
        defaultChatSessionShouldBeFound("transferReason.equals=" + DEFAULT_TRANSFER_REASON);

        // Get all the chatSessionList where transferReason equals to UPDATED_TRANSFER_REASON
        defaultChatSessionShouldNotBeFound("transferReason.equals=" + UPDATED_TRANSFER_REASON);
    }

    @Test
    @Transactional
    void getAllChatSessionsByTransferReasonIsInShouldWork() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where transferReason in DEFAULT_TRANSFER_REASON or UPDATED_TRANSFER_REASON
        defaultChatSessionShouldBeFound("transferReason.in=" + DEFAULT_TRANSFER_REASON + "," + UPDATED_TRANSFER_REASON);

        // Get all the chatSessionList where transferReason equals to UPDATED_TRANSFER_REASON
        defaultChatSessionShouldNotBeFound("transferReason.in=" + UPDATED_TRANSFER_REASON);
    }

    @Test
    @Transactional
    void getAllChatSessionsByTransferReasonIsNullOrNotNull() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where transferReason is not null
        defaultChatSessionShouldBeFound("transferReason.specified=true");

        // Get all the chatSessionList where transferReason is null
        defaultChatSessionShouldNotBeFound("transferReason.specified=false");
    }

    @Test
    @Transactional
    void getAllChatSessionsByTransferReasonContainsSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where transferReason contains DEFAULT_TRANSFER_REASON
        defaultChatSessionShouldBeFound("transferReason.contains=" + DEFAULT_TRANSFER_REASON);

        // Get all the chatSessionList where transferReason contains UPDATED_TRANSFER_REASON
        defaultChatSessionShouldNotBeFound("transferReason.contains=" + UPDATED_TRANSFER_REASON);
    }

    @Test
    @Transactional
    void getAllChatSessionsByTransferReasonNotContainsSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where transferReason does not contain DEFAULT_TRANSFER_REASON
        defaultChatSessionShouldNotBeFound("transferReason.doesNotContain=" + DEFAULT_TRANSFER_REASON);

        // Get all the chatSessionList where transferReason does not contain UPDATED_TRANSFER_REASON
        defaultChatSessionShouldBeFound("transferReason.doesNotContain=" + UPDATED_TRANSFER_REASON);
    }

    @Test
    @Transactional
    void getAllChatSessionsByIsProactiveIsEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where isProactive equals to DEFAULT_IS_PROACTIVE
        defaultChatSessionShouldBeFound("isProactive.equals=" + DEFAULT_IS_PROACTIVE);

        // Get all the chatSessionList where isProactive equals to UPDATED_IS_PROACTIVE
        defaultChatSessionShouldNotBeFound("isProactive.equals=" + UPDATED_IS_PROACTIVE);
    }

    @Test
    @Transactional
    void getAllChatSessionsByIsProactiveIsInShouldWork() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where isProactive in DEFAULT_IS_PROACTIVE or UPDATED_IS_PROACTIVE
        defaultChatSessionShouldBeFound("isProactive.in=" + DEFAULT_IS_PROACTIVE + "," + UPDATED_IS_PROACTIVE);

        // Get all the chatSessionList where isProactive equals to UPDATED_IS_PROACTIVE
        defaultChatSessionShouldNotBeFound("isProactive.in=" + UPDATED_IS_PROACTIVE);
    }

    @Test
    @Transactional
    void getAllChatSessionsByIsProactiveIsNullOrNotNull() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where isProactive is not null
        defaultChatSessionShouldBeFound("isProactive.specified=true");

        // Get all the chatSessionList where isProactive is null
        defaultChatSessionShouldNotBeFound("isProactive.specified=false");
    }

    @Test
    @Transactional
    void getAllChatSessionsBySourceIsEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where source equals to DEFAULT_SOURCE
        defaultChatSessionShouldBeFound("source.equals=" + DEFAULT_SOURCE);

        // Get all the chatSessionList where source equals to UPDATED_SOURCE
        defaultChatSessionShouldNotBeFound("source.equals=" + UPDATED_SOURCE);
    }

    @Test
    @Transactional
    void getAllChatSessionsBySourceIsInShouldWork() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where source in DEFAULT_SOURCE or UPDATED_SOURCE
        defaultChatSessionShouldBeFound("source.in=" + DEFAULT_SOURCE + "," + UPDATED_SOURCE);

        // Get all the chatSessionList where source equals to UPDATED_SOURCE
        defaultChatSessionShouldNotBeFound("source.in=" + UPDATED_SOURCE);
    }

    @Test
    @Transactional
    void getAllChatSessionsBySourceIsNullOrNotNull() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where source is not null
        defaultChatSessionShouldBeFound("source.specified=true");

        // Get all the chatSessionList where source is null
        defaultChatSessionShouldNotBeFound("source.specified=false");
    }

    @Test
    @Transactional
    void getAllChatSessionsByIpAddressIsEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where ipAddress equals to DEFAULT_IP_ADDRESS
        defaultChatSessionShouldBeFound("ipAddress.equals=" + DEFAULT_IP_ADDRESS);

        // Get all the chatSessionList where ipAddress equals to UPDATED_IP_ADDRESS
        defaultChatSessionShouldNotBeFound("ipAddress.equals=" + UPDATED_IP_ADDRESS);
    }

    @Test
    @Transactional
    void getAllChatSessionsByIpAddressIsInShouldWork() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where ipAddress in DEFAULT_IP_ADDRESS or UPDATED_IP_ADDRESS
        defaultChatSessionShouldBeFound("ipAddress.in=" + DEFAULT_IP_ADDRESS + "," + UPDATED_IP_ADDRESS);

        // Get all the chatSessionList where ipAddress equals to UPDATED_IP_ADDRESS
        defaultChatSessionShouldNotBeFound("ipAddress.in=" + UPDATED_IP_ADDRESS);
    }

    @Test
    @Transactional
    void getAllChatSessionsByIpAddressIsNullOrNotNull() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where ipAddress is not null
        defaultChatSessionShouldBeFound("ipAddress.specified=true");

        // Get all the chatSessionList where ipAddress is null
        defaultChatSessionShouldNotBeFound("ipAddress.specified=false");
    }

    @Test
    @Transactional
    void getAllChatSessionsByIpAddressContainsSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where ipAddress contains DEFAULT_IP_ADDRESS
        defaultChatSessionShouldBeFound("ipAddress.contains=" + DEFAULT_IP_ADDRESS);

        // Get all the chatSessionList where ipAddress contains UPDATED_IP_ADDRESS
        defaultChatSessionShouldNotBeFound("ipAddress.contains=" + UPDATED_IP_ADDRESS);
    }

    @Test
    @Transactional
    void getAllChatSessionsByIpAddressNotContainsSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where ipAddress does not contain DEFAULT_IP_ADDRESS
        defaultChatSessionShouldNotBeFound("ipAddress.doesNotContain=" + DEFAULT_IP_ADDRESS);

        // Get all the chatSessionList where ipAddress does not contain UPDATED_IP_ADDRESS
        defaultChatSessionShouldBeFound("ipAddress.doesNotContain=" + UPDATED_IP_ADDRESS);
    }

    @Test
    @Transactional
    void getAllChatSessionsByUserAgentIsEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where userAgent equals to DEFAULT_USER_AGENT
        defaultChatSessionShouldBeFound("userAgent.equals=" + DEFAULT_USER_AGENT);

        // Get all the chatSessionList where userAgent equals to UPDATED_USER_AGENT
        defaultChatSessionShouldNotBeFound("userAgent.equals=" + UPDATED_USER_AGENT);
    }

    @Test
    @Transactional
    void getAllChatSessionsByUserAgentIsInShouldWork() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where userAgent in DEFAULT_USER_AGENT or UPDATED_USER_AGENT
        defaultChatSessionShouldBeFound("userAgent.in=" + DEFAULT_USER_AGENT + "," + UPDATED_USER_AGENT);

        // Get all the chatSessionList where userAgent equals to UPDATED_USER_AGENT
        defaultChatSessionShouldNotBeFound("userAgent.in=" + UPDATED_USER_AGENT);
    }

    @Test
    @Transactional
    void getAllChatSessionsByUserAgentIsNullOrNotNull() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where userAgent is not null
        defaultChatSessionShouldBeFound("userAgent.specified=true");

        // Get all the chatSessionList where userAgent is null
        defaultChatSessionShouldNotBeFound("userAgent.specified=false");
    }

    @Test
    @Transactional
    void getAllChatSessionsByUserAgentContainsSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where userAgent contains DEFAULT_USER_AGENT
        defaultChatSessionShouldBeFound("userAgent.contains=" + DEFAULT_USER_AGENT);

        // Get all the chatSessionList where userAgent contains UPDATED_USER_AGENT
        defaultChatSessionShouldNotBeFound("userAgent.contains=" + UPDATED_USER_AGENT);
    }

    @Test
    @Transactional
    void getAllChatSessionsByUserAgentNotContainsSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where userAgent does not contain DEFAULT_USER_AGENT
        defaultChatSessionShouldNotBeFound("userAgent.doesNotContain=" + DEFAULT_USER_AGENT);

        // Get all the chatSessionList where userAgent does not contain UPDATED_USER_AGENT
        defaultChatSessionShouldBeFound("userAgent.doesNotContain=" + UPDATED_USER_AGENT);
    }

    @Test
    @Transactional
    void getAllChatSessionsByReferrerUrlIsEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where referrerUrl equals to DEFAULT_REFERRER_URL
        defaultChatSessionShouldBeFound("referrerUrl.equals=" + DEFAULT_REFERRER_URL);

        // Get all the chatSessionList where referrerUrl equals to UPDATED_REFERRER_URL
        defaultChatSessionShouldNotBeFound("referrerUrl.equals=" + UPDATED_REFERRER_URL);
    }

    @Test
    @Transactional
    void getAllChatSessionsByReferrerUrlIsInShouldWork() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where referrerUrl in DEFAULT_REFERRER_URL or UPDATED_REFERRER_URL
        defaultChatSessionShouldBeFound("referrerUrl.in=" + DEFAULT_REFERRER_URL + "," + UPDATED_REFERRER_URL);

        // Get all the chatSessionList where referrerUrl equals to UPDATED_REFERRER_URL
        defaultChatSessionShouldNotBeFound("referrerUrl.in=" + UPDATED_REFERRER_URL);
    }

    @Test
    @Transactional
    void getAllChatSessionsByReferrerUrlIsNullOrNotNull() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where referrerUrl is not null
        defaultChatSessionShouldBeFound("referrerUrl.specified=true");

        // Get all the chatSessionList where referrerUrl is null
        defaultChatSessionShouldNotBeFound("referrerUrl.specified=false");
    }

    @Test
    @Transactional
    void getAllChatSessionsByReferrerUrlContainsSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where referrerUrl contains DEFAULT_REFERRER_URL
        defaultChatSessionShouldBeFound("referrerUrl.contains=" + DEFAULT_REFERRER_URL);

        // Get all the chatSessionList where referrerUrl contains UPDATED_REFERRER_URL
        defaultChatSessionShouldNotBeFound("referrerUrl.contains=" + UPDATED_REFERRER_URL);
    }

    @Test
    @Transactional
    void getAllChatSessionsByReferrerUrlNotContainsSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where referrerUrl does not contain DEFAULT_REFERRER_URL
        defaultChatSessionShouldNotBeFound("referrerUrl.doesNotContain=" + DEFAULT_REFERRER_URL);

        // Get all the chatSessionList where referrerUrl does not contain UPDATED_REFERRER_URL
        defaultChatSessionShouldBeFound("referrerUrl.doesNotContain=" + UPDATED_REFERRER_URL);
    }

    @Test
    @Transactional
    void getAllChatSessionsByGeoLocationIdIsEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where geoLocationId equals to DEFAULT_GEO_LOCATION_ID
        defaultChatSessionShouldBeFound("geoLocationId.equals=" + DEFAULT_GEO_LOCATION_ID);

        // Get all the chatSessionList where geoLocationId equals to UPDATED_GEO_LOCATION_ID
        defaultChatSessionShouldNotBeFound("geoLocationId.equals=" + UPDATED_GEO_LOCATION_ID);
    }

    @Test
    @Transactional
    void getAllChatSessionsByGeoLocationIdIsInShouldWork() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where geoLocationId in DEFAULT_GEO_LOCATION_ID or UPDATED_GEO_LOCATION_ID
        defaultChatSessionShouldBeFound("geoLocationId.in=" + DEFAULT_GEO_LOCATION_ID + "," + UPDATED_GEO_LOCATION_ID);

        // Get all the chatSessionList where geoLocationId equals to UPDATED_GEO_LOCATION_ID
        defaultChatSessionShouldNotBeFound("geoLocationId.in=" + UPDATED_GEO_LOCATION_ID);
    }

    @Test
    @Transactional
    void getAllChatSessionsByGeoLocationIdIsNullOrNotNull() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where geoLocationId is not null
        defaultChatSessionShouldBeFound("geoLocationId.specified=true");

        // Get all the chatSessionList where geoLocationId is null
        defaultChatSessionShouldNotBeFound("geoLocationId.specified=false");
    }

    @Test
    @Transactional
    void getAllChatSessionsByGeoLocationIdIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where geoLocationId is greater than or equal to DEFAULT_GEO_LOCATION_ID
        defaultChatSessionShouldBeFound("geoLocationId.greaterThanOrEqual=" + DEFAULT_GEO_LOCATION_ID);

        // Get all the chatSessionList where geoLocationId is greater than or equal to UPDATED_GEO_LOCATION_ID
        defaultChatSessionShouldNotBeFound("geoLocationId.greaterThanOrEqual=" + UPDATED_GEO_LOCATION_ID);
    }

    @Test
    @Transactional
    void getAllChatSessionsByGeoLocationIdIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where geoLocationId is less than or equal to DEFAULT_GEO_LOCATION_ID
        defaultChatSessionShouldBeFound("geoLocationId.lessThanOrEqual=" + DEFAULT_GEO_LOCATION_ID);

        // Get all the chatSessionList where geoLocationId is less than or equal to SMALLER_GEO_LOCATION_ID
        defaultChatSessionShouldNotBeFound("geoLocationId.lessThanOrEqual=" + SMALLER_GEO_LOCATION_ID);
    }

    @Test
    @Transactional
    void getAllChatSessionsByGeoLocationIdIsLessThanSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where geoLocationId is less than DEFAULT_GEO_LOCATION_ID
        defaultChatSessionShouldNotBeFound("geoLocationId.lessThan=" + DEFAULT_GEO_LOCATION_ID);

        // Get all the chatSessionList where geoLocationId is less than UPDATED_GEO_LOCATION_ID
        defaultChatSessionShouldBeFound("geoLocationId.lessThan=" + UPDATED_GEO_LOCATION_ID);
    }

    @Test
    @Transactional
    void getAllChatSessionsByGeoLocationIdIsGreaterThanSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where geoLocationId is greater than DEFAULT_GEO_LOCATION_ID
        defaultChatSessionShouldNotBeFound("geoLocationId.greaterThan=" + DEFAULT_GEO_LOCATION_ID);

        // Get all the chatSessionList where geoLocationId is greater than SMALLER_GEO_LOCATION_ID
        defaultChatSessionShouldBeFound("geoLocationId.greaterThan=" + SMALLER_GEO_LOCATION_ID);
    }

    @Test
    @Transactional
    void getAllChatSessionsByLanguageIsEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where language equals to DEFAULT_LANGUAGE
        defaultChatSessionShouldBeFound("language.equals=" + DEFAULT_LANGUAGE);

        // Get all the chatSessionList where language equals to UPDATED_LANGUAGE
        defaultChatSessionShouldNotBeFound("language.equals=" + UPDATED_LANGUAGE);
    }

    @Test
    @Transactional
    void getAllChatSessionsByLanguageIsInShouldWork() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where language in DEFAULT_LANGUAGE or UPDATED_LANGUAGE
        defaultChatSessionShouldBeFound("language.in=" + DEFAULT_LANGUAGE + "," + UPDATED_LANGUAGE);

        // Get all the chatSessionList where language equals to UPDATED_LANGUAGE
        defaultChatSessionShouldNotBeFound("language.in=" + UPDATED_LANGUAGE);
    }

    @Test
    @Transactional
    void getAllChatSessionsByLanguageIsNullOrNotNull() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where language is not null
        defaultChatSessionShouldBeFound("language.specified=true");

        // Get all the chatSessionList where language is null
        defaultChatSessionShouldNotBeFound("language.specified=false");
    }

    @Test
    @Transactional
    void getAllChatSessionsByLanguageContainsSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where language contains DEFAULT_LANGUAGE
        defaultChatSessionShouldBeFound("language.contains=" + DEFAULT_LANGUAGE);

        // Get all the chatSessionList where language contains UPDATED_LANGUAGE
        defaultChatSessionShouldNotBeFound("language.contains=" + UPDATED_LANGUAGE);
    }

    @Test
    @Transactional
    void getAllChatSessionsByLanguageNotContainsSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where language does not contain DEFAULT_LANGUAGE
        defaultChatSessionShouldNotBeFound("language.doesNotContain=" + DEFAULT_LANGUAGE);

        // Get all the chatSessionList where language does not contain UPDATED_LANGUAGE
        defaultChatSessionShouldBeFound("language.doesNotContain=" + UPDATED_LANGUAGE);
    }

    @Test
    @Transactional
    void getAllChatSessionsByIsActiveIsEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where isActive equals to DEFAULT_IS_ACTIVE
        defaultChatSessionShouldBeFound("isActive.equals=" + DEFAULT_IS_ACTIVE);

        // Get all the chatSessionList where isActive equals to UPDATED_IS_ACTIVE
        defaultChatSessionShouldNotBeFound("isActive.equals=" + UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void getAllChatSessionsByIsActiveIsInShouldWork() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where isActive in DEFAULT_IS_ACTIVE or UPDATED_IS_ACTIVE
        defaultChatSessionShouldBeFound("isActive.in=" + DEFAULT_IS_ACTIVE + "," + UPDATED_IS_ACTIVE);

        // Get all the chatSessionList where isActive equals to UPDATED_IS_ACTIVE
        defaultChatSessionShouldNotBeFound("isActive.in=" + UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void getAllChatSessionsByIsActiveIsNullOrNotNull() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where isActive is not null
        defaultChatSessionShouldBeFound("isActive.specified=true");

        // Get all the chatSessionList where isActive is null
        defaultChatSessionShouldNotBeFound("isActive.specified=false");
    }

    @Test
    @Transactional
    void getAllChatSessionsByCreatedDateIsEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where createdDate equals to DEFAULT_CREATED_DATE
        defaultChatSessionShouldBeFound("createdDate.equals=" + DEFAULT_CREATED_DATE);

        // Get all the chatSessionList where createdDate equals to UPDATED_CREATED_DATE
        defaultChatSessionShouldNotBeFound("createdDate.equals=" + UPDATED_CREATED_DATE);
    }

    @Test
    @Transactional
    void getAllChatSessionsByCreatedDateIsInShouldWork() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where createdDate in DEFAULT_CREATED_DATE or UPDATED_CREATED_DATE
        defaultChatSessionShouldBeFound("createdDate.in=" + DEFAULT_CREATED_DATE + "," + UPDATED_CREATED_DATE);

        // Get all the chatSessionList where createdDate equals to UPDATED_CREATED_DATE
        defaultChatSessionShouldNotBeFound("createdDate.in=" + UPDATED_CREATED_DATE);
    }

    @Test
    @Transactional
    void getAllChatSessionsByCreatedDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where createdDate is not null
        defaultChatSessionShouldBeFound("createdDate.specified=true");

        // Get all the chatSessionList where createdDate is null
        defaultChatSessionShouldNotBeFound("createdDate.specified=false");
    }

    @Test
    @Transactional
    void getAllChatSessionsByUpdatedDateIsEqualToSomething() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where updatedDate equals to DEFAULT_UPDATED_DATE
        defaultChatSessionShouldBeFound("updatedDate.equals=" + DEFAULT_UPDATED_DATE);

        // Get all the chatSessionList where updatedDate equals to UPDATED_UPDATED_DATE
        defaultChatSessionShouldNotBeFound("updatedDate.equals=" + UPDATED_UPDATED_DATE);
    }

    @Test
    @Transactional
    void getAllChatSessionsByUpdatedDateIsInShouldWork() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where updatedDate in DEFAULT_UPDATED_DATE or UPDATED_UPDATED_DATE
        defaultChatSessionShouldBeFound("updatedDate.in=" + DEFAULT_UPDATED_DATE + "," + UPDATED_UPDATED_DATE);

        // Get all the chatSessionList where updatedDate equals to UPDATED_UPDATED_DATE
        defaultChatSessionShouldNotBeFound("updatedDate.in=" + UPDATED_UPDATED_DATE);
    }

    @Test
    @Transactional
    void getAllChatSessionsByUpdatedDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        // Get all the chatSessionList where updatedDate is not null
        defaultChatSessionShouldBeFound("updatedDate.specified=true");

        // Get all the chatSessionList where updatedDate is null
        defaultChatSessionShouldNotBeFound("updatedDate.specified=false");
    }

    @Test
    @Transactional
    void getAllChatSessionsByMessagesIsEqualToSomething() throws Exception {
        ChatMessage messages;
        if (TestUtil.findAll(em, ChatMessage.class).isEmpty()) {
            chatSessionRepository.saveAndFlush(chatSession);
            messages = ChatMessageResourceIT.createEntity(em);
        } else {
            messages = TestUtil.findAll(em, ChatMessage.class).get(0);
        }
        em.persist(messages);
        em.flush();
        chatSession.addMessages(messages);
        chatSessionRepository.saveAndFlush(chatSession);
        Long messagesId = messages.getId();

        // Get all the chatSessionList where messages equals to messagesId
        defaultChatSessionShouldBeFound("messagesId.equals=" + messagesId);

        // Get all the chatSessionList where messages equals to (messagesId + 1)
        defaultChatSessionShouldNotBeFound("messagesId.equals=" + (messagesId + 1));
    }

    @Test
    @Transactional
    void getAllChatSessionsByCreatedByIsEqualToSomething() throws Exception {
        User createdBy;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            chatSessionRepository.saveAndFlush(chatSession);
            createdBy = UserResourceIT.createEntity(em);
        } else {
            createdBy = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(createdBy);
        em.flush();
        chatSession.setCreatedBy(createdBy);
        chatSessionRepository.saveAndFlush(chatSession);
        Long createdById = createdBy.getId();

        // Get all the chatSessionList where createdBy equals to createdById
        defaultChatSessionShouldBeFound("createdById.equals=" + createdById);

        // Get all the chatSessionList where createdBy equals to (createdById + 1)
        defaultChatSessionShouldNotBeFound("createdById.equals=" + (createdById + 1));
    }

    @Test
    @Transactional
    void getAllChatSessionsByModifiedByIsEqualToSomething() throws Exception {
        User modifiedBy;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            chatSessionRepository.saveAndFlush(chatSession);
            modifiedBy = UserResourceIT.createEntity(em);
        } else {
            modifiedBy = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(modifiedBy);
        em.flush();
        chatSession.setModifiedBy(modifiedBy);
        chatSessionRepository.saveAndFlush(chatSession);
        Long modifiedById = modifiedBy.getId();

        // Get all the chatSessionList where modifiedBy equals to modifiedById
        defaultChatSessionShouldBeFound("modifiedById.equals=" + modifiedById);

        // Get all the chatSessionList where modifiedBy equals to (modifiedById + 1)
        defaultChatSessionShouldNotBeFound("modifiedById.equals=" + (modifiedById + 1));
    }

    @Test
    @Transactional
    void getAllChatSessionsByCustomerIsEqualToSomething() throws Exception {
        UserProfile customer;
        if (TestUtil.findAll(em, UserProfile.class).isEmpty()) {
            chatSessionRepository.saveAndFlush(chatSession);
            customer = UserProfileResourceIT.createEntity(em);
        } else {
            customer = TestUtil.findAll(em, UserProfile.class).get(0);
        }
        em.persist(customer);
        em.flush();
        chatSession.setCustomer(customer);
        chatSessionRepository.saveAndFlush(chatSession);
        Long customerId = customer.getId();

        // Get all the chatSessionList where customer equals to customerId
        defaultChatSessionShouldBeFound("customerId.equals=" + customerId);

        // Get all the chatSessionList where customer equals to (customerId + 1)
        defaultChatSessionShouldNotBeFound("customerId.equals=" + (customerId + 1));
    }

    @Test
    @Transactional
    void getAllChatSessionsByAgentIsEqualToSomething() throws Exception {
        SupportAgent agent;
        if (TestUtil.findAll(em, SupportAgent.class).isEmpty()) {
            chatSessionRepository.saveAndFlush(chatSession);
            agent = SupportAgentResourceIT.createEntity(em);
        } else {
            agent = TestUtil.findAll(em, SupportAgent.class).get(0);
        }
        em.persist(agent);
        em.flush();
        chatSession.setAgent(agent);
        chatSessionRepository.saveAndFlush(chatSession);
        Long agentId = agent.getId();

        // Get all the chatSessionList where agent equals to agentId
        defaultChatSessionShouldBeFound("agentId.equals=" + agentId);

        // Get all the chatSessionList where agent equals to (agentId + 1)
        defaultChatSessionShouldNotBeFound("agentId.equals=" + (agentId + 1));
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultChatSessionShouldBeFound(String filter) throws Exception {
        restChatSessionMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(chatSession.getId().intValue())))
            .andExpect(jsonPath("$.[*].sessionId").value(hasItem(DEFAULT_SESSION_ID)))
            .andExpect(jsonPath("$.[*].sessionStatus").value(hasItem(DEFAULT_SESSION_STATUS.toString())))
            .andExpect(jsonPath("$.[*].startTime").value(hasItem(DEFAULT_START_TIME.toString())))
            .andExpect(jsonPath("$.[*].endTime").value(hasItem(DEFAULT_END_TIME.toString())))
            .andExpect(jsonPath("$.[*].waitTime").value(hasItem(DEFAULT_WAIT_TIME)))
            .andExpect(jsonPath("$.[*].responseTime").value(hasItem(DEFAULT_RESPONSE_TIME)))
            .andExpect(jsonPath("$.[*].customerSatisfactionRating").value(hasItem(DEFAULT_CUSTOMER_SATISFACTION_RATING)))
            .andExpect(jsonPath("$.[*].chatTranscript").value(hasItem(DEFAULT_CHAT_TRANSCRIPT)))
            .andExpect(jsonPath("$.[*].tags").value(hasItem(DEFAULT_TAGS)))
            .andExpect(jsonPath("$.[*].transferCount").value(hasItem(DEFAULT_TRANSFER_COUNT)))
            .andExpect(jsonPath("$.[*].transferReason").value(hasItem(DEFAULT_TRANSFER_REASON)))
            .andExpect(jsonPath("$.[*].isProactive").value(hasItem(DEFAULT_IS_PROACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].source").value(hasItem(DEFAULT_SOURCE.toString())))
            .andExpect(jsonPath("$.[*].ipAddress").value(hasItem(DEFAULT_IP_ADDRESS)))
            .andExpect(jsonPath("$.[*].userAgent").value(hasItem(DEFAULT_USER_AGENT)))
            .andExpect(jsonPath("$.[*].referrerUrl").value(hasItem(DEFAULT_REFERRER_URL)))
            .andExpect(jsonPath("$.[*].geoLocationId").value(hasItem(DEFAULT_GEO_LOCATION_ID.intValue())))
            .andExpect(jsonPath("$.[*].language").value(hasItem(DEFAULT_LANGUAGE)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].updatedDate").value(hasItem(DEFAULT_UPDATED_DATE.toString())));

        // Check, that the count call also returns 1
        restChatSessionMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultChatSessionShouldNotBeFound(String filter) throws Exception {
        restChatSessionMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restChatSessionMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingChatSession() throws Exception {
        // Get the chatSession
        restChatSessionMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingChatSession() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        int databaseSizeBeforeUpdate = chatSessionRepository.findAll().size();
        chatSessionSearchRepository.save(chatSession);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());

        // Update the chatSession
        ChatSession updatedChatSession = chatSessionRepository.findById(chatSession.getId()).get();
        // Disconnect from session so that the updates on updatedChatSession are not directly saved in db
        em.detach(updatedChatSession);
        updatedChatSession
            .sessionId(UPDATED_SESSION_ID)
            .sessionStatus(UPDATED_SESSION_STATUS)
            .startTime(UPDATED_START_TIME)
            .endTime(UPDATED_END_TIME)
            .waitTime(UPDATED_WAIT_TIME)
            .responseTime(UPDATED_RESPONSE_TIME)
            .customerSatisfactionRating(UPDATED_CUSTOMER_SATISFACTION_RATING)
            .chatTranscript(UPDATED_CHAT_TRANSCRIPT)
            .tags(UPDATED_TAGS)
            .transferCount(UPDATED_TRANSFER_COUNT)
            .transferReason(UPDATED_TRANSFER_REASON)
            .isProactive(UPDATED_IS_PROACTIVE)
            .source(UPDATED_SOURCE)
            .ipAddress(UPDATED_IP_ADDRESS)
            .userAgent(UPDATED_USER_AGENT)
            .referrerUrl(UPDATED_REFERRER_URL)
            .geoLocationId(UPDATED_GEO_LOCATION_ID)
            .language(UPDATED_LANGUAGE)
            .isActive(UPDATED_IS_ACTIVE)
            .createdDate(UPDATED_CREATED_DATE)
            .updatedDate(UPDATED_UPDATED_DATE);
        ChatSessionDTO chatSessionDTO = chatSessionMapper.toDto(updatedChatSession);

        restChatSessionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, chatSessionDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(chatSessionDTO))
            )
            .andExpect(status().isOk());

        // Validate the ChatSession in the database
        List<ChatSession> chatSessionList = chatSessionRepository.findAll();
        assertThat(chatSessionList).hasSize(databaseSizeBeforeUpdate);
        ChatSession testChatSession = chatSessionList.get(chatSessionList.size() - 1);
        assertThat(testChatSession.getSessionId()).isEqualTo(UPDATED_SESSION_ID);
        assertThat(testChatSession.getSessionStatus()).isEqualTo(UPDATED_SESSION_STATUS);
        assertThat(testChatSession.getStartTime()).isEqualTo(UPDATED_START_TIME);
        assertThat(testChatSession.getEndTime()).isEqualTo(UPDATED_END_TIME);
        assertThat(testChatSession.getWaitTime()).isEqualTo(UPDATED_WAIT_TIME);
        assertThat(testChatSession.getResponseTime()).isEqualTo(UPDATED_RESPONSE_TIME);
        assertThat(testChatSession.getCustomerSatisfactionRating()).isEqualTo(UPDATED_CUSTOMER_SATISFACTION_RATING);
        assertThat(testChatSession.getChatTranscript()).isEqualTo(UPDATED_CHAT_TRANSCRIPT);
        assertThat(testChatSession.getTags()).isEqualTo(UPDATED_TAGS);
        assertThat(testChatSession.getTransferCount()).isEqualTo(UPDATED_TRANSFER_COUNT);
        assertThat(testChatSession.getTransferReason()).isEqualTo(UPDATED_TRANSFER_REASON);
        assertThat(testChatSession.getIsProactive()).isEqualTo(UPDATED_IS_PROACTIVE);
        assertThat(testChatSession.getSource()).isEqualTo(UPDATED_SOURCE);
        assertThat(testChatSession.getIpAddress()).isEqualTo(UPDATED_IP_ADDRESS);
        assertThat(testChatSession.getUserAgent()).isEqualTo(UPDATED_USER_AGENT);
        assertThat(testChatSession.getReferrerUrl()).isEqualTo(UPDATED_REFERRER_URL);
        assertThat(testChatSession.getGeoLocationId()).isEqualTo(UPDATED_GEO_LOCATION_ID);
        assertThat(testChatSession.getLanguage()).isEqualTo(UPDATED_LANGUAGE);
        assertThat(testChatSession.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testChatSession.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testChatSession.getUpdatedDate()).isEqualTo(UPDATED_UPDATED_DATE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<ChatSession> chatSessionSearchList = IterableUtils.toList(chatSessionSearchRepository.findAll());
                ChatSession testChatSessionSearch = chatSessionSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testChatSessionSearch.getSessionId()).isEqualTo(UPDATED_SESSION_ID);
                assertThat(testChatSessionSearch.getSessionStatus()).isEqualTo(UPDATED_SESSION_STATUS);
                assertThat(testChatSessionSearch.getStartTime()).isEqualTo(UPDATED_START_TIME);
                assertThat(testChatSessionSearch.getEndTime()).isEqualTo(UPDATED_END_TIME);
                assertThat(testChatSessionSearch.getWaitTime()).isEqualTo(UPDATED_WAIT_TIME);
                assertThat(testChatSessionSearch.getResponseTime()).isEqualTo(UPDATED_RESPONSE_TIME);
                assertThat(testChatSessionSearch.getCustomerSatisfactionRating()).isEqualTo(UPDATED_CUSTOMER_SATISFACTION_RATING);
                assertThat(testChatSessionSearch.getChatTranscript()).isEqualTo(UPDATED_CHAT_TRANSCRIPT);
                assertThat(testChatSessionSearch.getTags()).isEqualTo(UPDATED_TAGS);
                assertThat(testChatSessionSearch.getTransferCount()).isEqualTo(UPDATED_TRANSFER_COUNT);
                assertThat(testChatSessionSearch.getTransferReason()).isEqualTo(UPDATED_TRANSFER_REASON);
                assertThat(testChatSessionSearch.getIsProactive()).isEqualTo(UPDATED_IS_PROACTIVE);
                assertThat(testChatSessionSearch.getSource()).isEqualTo(UPDATED_SOURCE);
                assertThat(testChatSessionSearch.getIpAddress()).isEqualTo(UPDATED_IP_ADDRESS);
                assertThat(testChatSessionSearch.getUserAgent()).isEqualTo(UPDATED_USER_AGENT);
                assertThat(testChatSessionSearch.getReferrerUrl()).isEqualTo(UPDATED_REFERRER_URL);
                assertThat(testChatSessionSearch.getGeoLocationId()).isEqualTo(UPDATED_GEO_LOCATION_ID);
                assertThat(testChatSessionSearch.getLanguage()).isEqualTo(UPDATED_LANGUAGE);
                assertThat(testChatSessionSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testChatSessionSearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testChatSessionSearch.getUpdatedDate()).isEqualTo(UPDATED_UPDATED_DATE);
            });
    }

    @Test
    @Transactional
    void putNonExistingChatSession() throws Exception {
        int databaseSizeBeforeUpdate = chatSessionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        chatSession.setId(count.incrementAndGet());

        // Create the ChatSession
        ChatSessionDTO chatSessionDTO = chatSessionMapper.toDto(chatSession);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restChatSessionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, chatSessionDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(chatSessionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ChatSession in the database
        List<ChatSession> chatSessionList = chatSessionRepository.findAll();
        assertThat(chatSessionList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchChatSession() throws Exception {
        int databaseSizeBeforeUpdate = chatSessionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        chatSession.setId(count.incrementAndGet());

        // Create the ChatSession
        ChatSessionDTO chatSessionDTO = chatSessionMapper.toDto(chatSession);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restChatSessionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(chatSessionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ChatSession in the database
        List<ChatSession> chatSessionList = chatSessionRepository.findAll();
        assertThat(chatSessionList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamChatSession() throws Exception {
        int databaseSizeBeforeUpdate = chatSessionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        chatSession.setId(count.incrementAndGet());

        // Create the ChatSession
        ChatSessionDTO chatSessionDTO = chatSessionMapper.toDto(chatSession);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restChatSessionMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(chatSessionDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ChatSession in the database
        List<ChatSession> chatSessionList = chatSessionRepository.findAll();
        assertThat(chatSessionList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateChatSessionWithPatch() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        int databaseSizeBeforeUpdate = chatSessionRepository.findAll().size();

        // Update the chatSession using partial update
        ChatSession partialUpdatedChatSession = new ChatSession();
        partialUpdatedChatSession.setId(chatSession.getId());

        partialUpdatedChatSession
            .sessionId(UPDATED_SESSION_ID)
            .waitTime(UPDATED_WAIT_TIME)
            .customerSatisfactionRating(UPDATED_CUSTOMER_SATISFACTION_RATING)
            .chatTranscript(UPDATED_CHAT_TRANSCRIPT)
            .tags(UPDATED_TAGS)
            .transferReason(UPDATED_TRANSFER_REASON)
            .referrerUrl(UPDATED_REFERRER_URL)
            .geoLocationId(UPDATED_GEO_LOCATION_ID)
            .isActive(UPDATED_IS_ACTIVE)
            .createdDate(UPDATED_CREATED_DATE);

        restChatSessionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedChatSession.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedChatSession))
            )
            .andExpect(status().isOk());

        // Validate the ChatSession in the database
        List<ChatSession> chatSessionList = chatSessionRepository.findAll();
        assertThat(chatSessionList).hasSize(databaseSizeBeforeUpdate);
        ChatSession testChatSession = chatSessionList.get(chatSessionList.size() - 1);
        assertThat(testChatSession.getSessionId()).isEqualTo(UPDATED_SESSION_ID);
        assertThat(testChatSession.getSessionStatus()).isEqualTo(DEFAULT_SESSION_STATUS);
        assertThat(testChatSession.getStartTime()).isEqualTo(DEFAULT_START_TIME);
        assertThat(testChatSession.getEndTime()).isEqualTo(DEFAULT_END_TIME);
        assertThat(testChatSession.getWaitTime()).isEqualTo(UPDATED_WAIT_TIME);
        assertThat(testChatSession.getResponseTime()).isEqualTo(DEFAULT_RESPONSE_TIME);
        assertThat(testChatSession.getCustomerSatisfactionRating()).isEqualTo(UPDATED_CUSTOMER_SATISFACTION_RATING);
        assertThat(testChatSession.getChatTranscript()).isEqualTo(UPDATED_CHAT_TRANSCRIPT);
        assertThat(testChatSession.getTags()).isEqualTo(UPDATED_TAGS);
        assertThat(testChatSession.getTransferCount()).isEqualTo(DEFAULT_TRANSFER_COUNT);
        assertThat(testChatSession.getTransferReason()).isEqualTo(UPDATED_TRANSFER_REASON);
        assertThat(testChatSession.getIsProactive()).isEqualTo(DEFAULT_IS_PROACTIVE);
        assertThat(testChatSession.getSource()).isEqualTo(DEFAULT_SOURCE);
        assertThat(testChatSession.getIpAddress()).isEqualTo(DEFAULT_IP_ADDRESS);
        assertThat(testChatSession.getUserAgent()).isEqualTo(DEFAULT_USER_AGENT);
        assertThat(testChatSession.getReferrerUrl()).isEqualTo(UPDATED_REFERRER_URL);
        assertThat(testChatSession.getGeoLocationId()).isEqualTo(UPDATED_GEO_LOCATION_ID);
        assertThat(testChatSession.getLanguage()).isEqualTo(DEFAULT_LANGUAGE);
        assertThat(testChatSession.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testChatSession.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testChatSession.getUpdatedDate()).isEqualTo(DEFAULT_UPDATED_DATE);
    }

    @Test
    @Transactional
    void fullUpdateChatSessionWithPatch() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);

        int databaseSizeBeforeUpdate = chatSessionRepository.findAll().size();

        // Update the chatSession using partial update
        ChatSession partialUpdatedChatSession = new ChatSession();
        partialUpdatedChatSession.setId(chatSession.getId());

        partialUpdatedChatSession
            .sessionId(UPDATED_SESSION_ID)
            .sessionStatus(UPDATED_SESSION_STATUS)
            .startTime(UPDATED_START_TIME)
            .endTime(UPDATED_END_TIME)
            .waitTime(UPDATED_WAIT_TIME)
            .responseTime(UPDATED_RESPONSE_TIME)
            .customerSatisfactionRating(UPDATED_CUSTOMER_SATISFACTION_RATING)
            .chatTranscript(UPDATED_CHAT_TRANSCRIPT)
            .tags(UPDATED_TAGS)
            .transferCount(UPDATED_TRANSFER_COUNT)
            .transferReason(UPDATED_TRANSFER_REASON)
            .isProactive(UPDATED_IS_PROACTIVE)
            .source(UPDATED_SOURCE)
            .ipAddress(UPDATED_IP_ADDRESS)
            .userAgent(UPDATED_USER_AGENT)
            .referrerUrl(UPDATED_REFERRER_URL)
            .geoLocationId(UPDATED_GEO_LOCATION_ID)
            .language(UPDATED_LANGUAGE)
            .isActive(UPDATED_IS_ACTIVE)
            .createdDate(UPDATED_CREATED_DATE)
            .updatedDate(UPDATED_UPDATED_DATE);

        restChatSessionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedChatSession.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedChatSession))
            )
            .andExpect(status().isOk());

        // Validate the ChatSession in the database
        List<ChatSession> chatSessionList = chatSessionRepository.findAll();
        assertThat(chatSessionList).hasSize(databaseSizeBeforeUpdate);
        ChatSession testChatSession = chatSessionList.get(chatSessionList.size() - 1);
        assertThat(testChatSession.getSessionId()).isEqualTo(UPDATED_SESSION_ID);
        assertThat(testChatSession.getSessionStatus()).isEqualTo(UPDATED_SESSION_STATUS);
        assertThat(testChatSession.getStartTime()).isEqualTo(UPDATED_START_TIME);
        assertThat(testChatSession.getEndTime()).isEqualTo(UPDATED_END_TIME);
        assertThat(testChatSession.getWaitTime()).isEqualTo(UPDATED_WAIT_TIME);
        assertThat(testChatSession.getResponseTime()).isEqualTo(UPDATED_RESPONSE_TIME);
        assertThat(testChatSession.getCustomerSatisfactionRating()).isEqualTo(UPDATED_CUSTOMER_SATISFACTION_RATING);
        assertThat(testChatSession.getChatTranscript()).isEqualTo(UPDATED_CHAT_TRANSCRIPT);
        assertThat(testChatSession.getTags()).isEqualTo(UPDATED_TAGS);
        assertThat(testChatSession.getTransferCount()).isEqualTo(UPDATED_TRANSFER_COUNT);
        assertThat(testChatSession.getTransferReason()).isEqualTo(UPDATED_TRANSFER_REASON);
        assertThat(testChatSession.getIsProactive()).isEqualTo(UPDATED_IS_PROACTIVE);
        assertThat(testChatSession.getSource()).isEqualTo(UPDATED_SOURCE);
        assertThat(testChatSession.getIpAddress()).isEqualTo(UPDATED_IP_ADDRESS);
        assertThat(testChatSession.getUserAgent()).isEqualTo(UPDATED_USER_AGENT);
        assertThat(testChatSession.getReferrerUrl()).isEqualTo(UPDATED_REFERRER_URL);
        assertThat(testChatSession.getGeoLocationId()).isEqualTo(UPDATED_GEO_LOCATION_ID);
        assertThat(testChatSession.getLanguage()).isEqualTo(UPDATED_LANGUAGE);
        assertThat(testChatSession.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testChatSession.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testChatSession.getUpdatedDate()).isEqualTo(UPDATED_UPDATED_DATE);
    }

    @Test
    @Transactional
    void patchNonExistingChatSession() throws Exception {
        int databaseSizeBeforeUpdate = chatSessionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        chatSession.setId(count.incrementAndGet());

        // Create the ChatSession
        ChatSessionDTO chatSessionDTO = chatSessionMapper.toDto(chatSession);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restChatSessionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, chatSessionDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(chatSessionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ChatSession in the database
        List<ChatSession> chatSessionList = chatSessionRepository.findAll();
        assertThat(chatSessionList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchChatSession() throws Exception {
        int databaseSizeBeforeUpdate = chatSessionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        chatSession.setId(count.incrementAndGet());

        // Create the ChatSession
        ChatSessionDTO chatSessionDTO = chatSessionMapper.toDto(chatSession);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restChatSessionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(chatSessionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ChatSession in the database
        List<ChatSession> chatSessionList = chatSessionRepository.findAll();
        assertThat(chatSessionList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamChatSession() throws Exception {
        int databaseSizeBeforeUpdate = chatSessionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        chatSession.setId(count.incrementAndGet());

        // Create the ChatSession
        ChatSessionDTO chatSessionDTO = chatSessionMapper.toDto(chatSession);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restChatSessionMockMvc
            .perform(
                patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(TestUtil.convertObjectToJsonBytes(chatSessionDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the ChatSession in the database
        List<ChatSession> chatSessionList = chatSessionRepository.findAll();
        assertThat(chatSessionList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteChatSession() throws Exception {
        // Initialize the database
        chatSessionRepository.saveAndFlush(chatSession);
        chatSessionRepository.save(chatSession);
        chatSessionSearchRepository.save(chatSession);

        int databaseSizeBeforeDelete = chatSessionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the chatSession
        restChatSessionMockMvc
            .perform(delete(ENTITY_API_URL_ID, chatSession.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<ChatSession> chatSessionList = chatSessionRepository.findAll();
        assertThat(chatSessionList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatSessionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchChatSession() throws Exception {
        // Initialize the database
        chatSession = chatSessionRepository.saveAndFlush(chatSession);
        chatSessionSearchRepository.save(chatSession);

        // Search the chatSession
        restChatSessionMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + chatSession.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(chatSession.getId().intValue())))
            .andExpect(jsonPath("$.[*].sessionId").value(hasItem(DEFAULT_SESSION_ID)))
            .andExpect(jsonPath("$.[*].sessionStatus").value(hasItem(DEFAULT_SESSION_STATUS.toString())))
            .andExpect(jsonPath("$.[*].startTime").value(hasItem(DEFAULT_START_TIME.toString())))
            .andExpect(jsonPath("$.[*].endTime").value(hasItem(DEFAULT_END_TIME.toString())))
            .andExpect(jsonPath("$.[*].waitTime").value(hasItem(DEFAULT_WAIT_TIME)))
            .andExpect(jsonPath("$.[*].responseTime").value(hasItem(DEFAULT_RESPONSE_TIME)))
            .andExpect(jsonPath("$.[*].customerSatisfactionRating").value(hasItem(DEFAULT_CUSTOMER_SATISFACTION_RATING)))
            .andExpect(jsonPath("$.[*].chatTranscript").value(hasItem(DEFAULT_CHAT_TRANSCRIPT)))
            .andExpect(jsonPath("$.[*].tags").value(hasItem(DEFAULT_TAGS)))
            .andExpect(jsonPath("$.[*].transferCount").value(hasItem(DEFAULT_TRANSFER_COUNT)))
            .andExpect(jsonPath("$.[*].transferReason").value(hasItem(DEFAULT_TRANSFER_REASON)))
            .andExpect(jsonPath("$.[*].isProactive").value(hasItem(DEFAULT_IS_PROACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].source").value(hasItem(DEFAULT_SOURCE.toString())))
            .andExpect(jsonPath("$.[*].ipAddress").value(hasItem(DEFAULT_IP_ADDRESS)))
            .andExpect(jsonPath("$.[*].userAgent").value(hasItem(DEFAULT_USER_AGENT)))
            .andExpect(jsonPath("$.[*].referrerUrl").value(hasItem(DEFAULT_REFERRER_URL)))
            .andExpect(jsonPath("$.[*].geoLocationId").value(hasItem(DEFAULT_GEO_LOCATION_ID.intValue())))
            .andExpect(jsonPath("$.[*].language").value(hasItem(DEFAULT_LANGUAGE)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].updatedDate").value(hasItem(DEFAULT_UPDATED_DATE.toString())));
    }
}
