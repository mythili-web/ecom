package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.TicketMessage;
import com.ecom.domain.User;
import com.ecom.domain.enumeration.MessageType;
import com.ecom.domain.enumeration.SenderType;
import com.ecom.repository.TicketMessageRepository;
import com.ecom.repository.search.TicketMessageSearchRepository;
import com.ecom.service.dto.TicketMessageDTO;
import com.ecom.service.mapper.TicketMessageMapper;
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
 * Integration tests for the {@link TicketMessageResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class TicketMessageResourceIT {

    private static final String DEFAULT_MESSAGE_TEXT = "AAAAAAAAAA";
    private static final String UPDATED_MESSAGE_TEXT = "BBBBBBBBBB";

    private static final MessageType DEFAULT_MESSAGE_TYPE = MessageType.TEXT;
    private static final MessageType UPDATED_MESSAGE_TYPE = MessageType.ATTACHMENT;

    private static final SenderType DEFAULT_SENDER_TYPE = SenderType.CUSTOMER;
    private static final SenderType UPDATED_SENDER_TYPE = SenderType.AGENT;

    private static final String DEFAULT_SENDER_NAME = "AAAAAAAAAA";
    private static final String UPDATED_SENDER_NAME = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_INTERNAL = false;
    private static final Boolean UPDATED_IS_INTERNAL = true;

    private static final String DEFAULT_ATTACHMENTS = "AAAAAAAAAA";
    private static final String UPDATED_ATTACHMENTS = "BBBBBBBBBB";

    private static final Boolean DEFAULT_READ_BY_CUSTOMER = false;
    private static final Boolean UPDATED_READ_BY_CUSTOMER = true;

    private static final Boolean DEFAULT_READ_BY_AGENT = false;
    private static final Boolean UPDATED_READ_BY_AGENT = true;

    private static final Instant DEFAULT_READ_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_READ_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Boolean DEFAULT_IS_EDITED = false;
    private static final Boolean UPDATED_IS_EDITED = true;

    private static final Instant DEFAULT_EDITED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_EDITED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final String ENTITY_API_URL = "/api/ticket-messages";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/ticket-messages";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private TicketMessageRepository ticketMessageRepository;

    @Autowired
    private TicketMessageMapper ticketMessageMapper;

    @Autowired
    private TicketMessageSearchRepository ticketMessageSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restTicketMessageMockMvc;

    private TicketMessage ticketMessage;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static TicketMessage createEntity(EntityManager em) {
        TicketMessage ticketMessage = new TicketMessage()
            .messageText(DEFAULT_MESSAGE_TEXT)
            .messageType(DEFAULT_MESSAGE_TYPE)
            .senderType(DEFAULT_SENDER_TYPE)
            .senderName(DEFAULT_SENDER_NAME)
            .isInternal(DEFAULT_IS_INTERNAL)
            .attachments(DEFAULT_ATTACHMENTS)
            .readByCustomer(DEFAULT_READ_BY_CUSTOMER)
            .readByAgent(DEFAULT_READ_BY_AGENT)
            .readDate(DEFAULT_READ_DATE)
            .isEdited(DEFAULT_IS_EDITED)
            .editedDate(DEFAULT_EDITED_DATE)
            .createdDate(DEFAULT_CREATED_DATE)
            .isActive(DEFAULT_IS_ACTIVE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        ticketMessage.setCreatedBy(user);
        return ticketMessage;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static TicketMessage createUpdatedEntity(EntityManager em) {
        TicketMessage ticketMessage = new TicketMessage()
            .messageText(UPDATED_MESSAGE_TEXT)
            .messageType(UPDATED_MESSAGE_TYPE)
            .senderType(UPDATED_SENDER_TYPE)
            .senderName(UPDATED_SENDER_NAME)
            .isInternal(UPDATED_IS_INTERNAL)
            .attachments(UPDATED_ATTACHMENTS)
            .readByCustomer(UPDATED_READ_BY_CUSTOMER)
            .readByAgent(UPDATED_READ_BY_AGENT)
            .readDate(UPDATED_READ_DATE)
            .isEdited(UPDATED_IS_EDITED)
            .editedDate(UPDATED_EDITED_DATE)
            .createdDate(UPDATED_CREATED_DATE)
            .isActive(UPDATED_IS_ACTIVE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        ticketMessage.setCreatedBy(user);
        return ticketMessage;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        ticketMessageSearchRepository.deleteAll();
        assertThat(ticketMessageSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        ticketMessage = createEntity(em);
    }

    @Test
    @Transactional
    void createTicketMessage() throws Exception {
        int databaseSizeBeforeCreate = ticketMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        // Create the TicketMessage
        TicketMessageDTO ticketMessageDTO = ticketMessageMapper.toDto(ticketMessage);
        restTicketMessageMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(ticketMessageDTO))
            )
            .andExpect(status().isCreated());

        // Validate the TicketMessage in the database
        List<TicketMessage> ticketMessageList = ticketMessageRepository.findAll();
        assertThat(ticketMessageList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        TicketMessage testTicketMessage = ticketMessageList.get(ticketMessageList.size() - 1);
        assertThat(testTicketMessage.getMessageText()).isEqualTo(DEFAULT_MESSAGE_TEXT);
        assertThat(testTicketMessage.getMessageType()).isEqualTo(DEFAULT_MESSAGE_TYPE);
        assertThat(testTicketMessage.getSenderType()).isEqualTo(DEFAULT_SENDER_TYPE);
        assertThat(testTicketMessage.getSenderName()).isEqualTo(DEFAULT_SENDER_NAME);
        assertThat(testTicketMessage.getIsInternal()).isEqualTo(DEFAULT_IS_INTERNAL);
        assertThat(testTicketMessage.getAttachments()).isEqualTo(DEFAULT_ATTACHMENTS);
        assertThat(testTicketMessage.getReadByCustomer()).isEqualTo(DEFAULT_READ_BY_CUSTOMER);
        assertThat(testTicketMessage.getReadByAgent()).isEqualTo(DEFAULT_READ_BY_AGENT);
        assertThat(testTicketMessage.getReadDate()).isEqualTo(DEFAULT_READ_DATE);
        assertThat(testTicketMessage.getIsEdited()).isEqualTo(DEFAULT_IS_EDITED);
        assertThat(testTicketMessage.getEditedDate()).isEqualTo(DEFAULT_EDITED_DATE);
        assertThat(testTicketMessage.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testTicketMessage.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
    }

    @Test
    @Transactional
    void createTicketMessageWithExistingId() throws Exception {
        // Create the TicketMessage with an existing ID
        ticketMessage.setId(1L);
        TicketMessageDTO ticketMessageDTO = ticketMessageMapper.toDto(ticketMessage);

        int databaseSizeBeforeCreate = ticketMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restTicketMessageMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(ticketMessageDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TicketMessage in the database
        List<TicketMessage> ticketMessageList = ticketMessageRepository.findAll();
        assertThat(ticketMessageList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkMessageTextIsRequired() throws Exception {
        int databaseSizeBeforeTest = ticketMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        // set the field null
        ticketMessage.setMessageText(null);

        // Create the TicketMessage, which fails.
        TicketMessageDTO ticketMessageDTO = ticketMessageMapper.toDto(ticketMessage);

        restTicketMessageMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(ticketMessageDTO))
            )
            .andExpect(status().isBadRequest());

        List<TicketMessage> ticketMessageList = ticketMessageRepository.findAll();
        assertThat(ticketMessageList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkMessageTypeIsRequired() throws Exception {
        int databaseSizeBeforeTest = ticketMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        // set the field null
        ticketMessage.setMessageType(null);

        // Create the TicketMessage, which fails.
        TicketMessageDTO ticketMessageDTO = ticketMessageMapper.toDto(ticketMessage);

        restTicketMessageMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(ticketMessageDTO))
            )
            .andExpect(status().isBadRequest());

        List<TicketMessage> ticketMessageList = ticketMessageRepository.findAll();
        assertThat(ticketMessageList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkSenderTypeIsRequired() throws Exception {
        int databaseSizeBeforeTest = ticketMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        // set the field null
        ticketMessage.setSenderType(null);

        // Create the TicketMessage, which fails.
        TicketMessageDTO ticketMessageDTO = ticketMessageMapper.toDto(ticketMessage);

        restTicketMessageMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(ticketMessageDTO))
            )
            .andExpect(status().isBadRequest());

        List<TicketMessage> ticketMessageList = ticketMessageRepository.findAll();
        assertThat(ticketMessageList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsInternalIsRequired() throws Exception {
        int databaseSizeBeforeTest = ticketMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        // set the field null
        ticketMessage.setIsInternal(null);

        // Create the TicketMessage, which fails.
        TicketMessageDTO ticketMessageDTO = ticketMessageMapper.toDto(ticketMessage);

        restTicketMessageMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(ticketMessageDTO))
            )
            .andExpect(status().isBadRequest());

        List<TicketMessage> ticketMessageList = ticketMessageRepository.findAll();
        assertThat(ticketMessageList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkReadByCustomerIsRequired() throws Exception {
        int databaseSizeBeforeTest = ticketMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        // set the field null
        ticketMessage.setReadByCustomer(null);

        // Create the TicketMessage, which fails.
        TicketMessageDTO ticketMessageDTO = ticketMessageMapper.toDto(ticketMessage);

        restTicketMessageMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(ticketMessageDTO))
            )
            .andExpect(status().isBadRequest());

        List<TicketMessage> ticketMessageList = ticketMessageRepository.findAll();
        assertThat(ticketMessageList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkReadByAgentIsRequired() throws Exception {
        int databaseSizeBeforeTest = ticketMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        // set the field null
        ticketMessage.setReadByAgent(null);

        // Create the TicketMessage, which fails.
        TicketMessageDTO ticketMessageDTO = ticketMessageMapper.toDto(ticketMessage);

        restTicketMessageMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(ticketMessageDTO))
            )
            .andExpect(status().isBadRequest());

        List<TicketMessage> ticketMessageList = ticketMessageRepository.findAll();
        assertThat(ticketMessageList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsEditedIsRequired() throws Exception {
        int databaseSizeBeforeTest = ticketMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        // set the field null
        ticketMessage.setIsEdited(null);

        // Create the TicketMessage, which fails.
        TicketMessageDTO ticketMessageDTO = ticketMessageMapper.toDto(ticketMessage);

        restTicketMessageMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(ticketMessageDTO))
            )
            .andExpect(status().isBadRequest());

        List<TicketMessage> ticketMessageList = ticketMessageRepository.findAll();
        assertThat(ticketMessageList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = ticketMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        // set the field null
        ticketMessage.setCreatedDate(null);

        // Create the TicketMessage, which fails.
        TicketMessageDTO ticketMessageDTO = ticketMessageMapper.toDto(ticketMessage);

        restTicketMessageMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(ticketMessageDTO))
            )
            .andExpect(status().isBadRequest());

        List<TicketMessage> ticketMessageList = ticketMessageRepository.findAll();
        assertThat(ticketMessageList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = ticketMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        // set the field null
        ticketMessage.setIsActive(null);

        // Create the TicketMessage, which fails.
        TicketMessageDTO ticketMessageDTO = ticketMessageMapper.toDto(ticketMessage);

        restTicketMessageMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(ticketMessageDTO))
            )
            .andExpect(status().isBadRequest());

        List<TicketMessage> ticketMessageList = ticketMessageRepository.findAll();
        assertThat(ticketMessageList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllTicketMessages() throws Exception {
        // Initialize the database
        ticketMessageRepository.saveAndFlush(ticketMessage);

        // Get all the ticketMessageList
        restTicketMessageMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(ticketMessage.getId().intValue())))
            .andExpect(jsonPath("$.[*].messageText").value(hasItem(DEFAULT_MESSAGE_TEXT)))
            .andExpect(jsonPath("$.[*].messageType").value(hasItem(DEFAULT_MESSAGE_TYPE.toString())))
            .andExpect(jsonPath("$.[*].senderType").value(hasItem(DEFAULT_SENDER_TYPE.toString())))
            .andExpect(jsonPath("$.[*].senderName").value(hasItem(DEFAULT_SENDER_NAME)))
            .andExpect(jsonPath("$.[*].isInternal").value(hasItem(DEFAULT_IS_INTERNAL.booleanValue())))
            .andExpect(jsonPath("$.[*].attachments").value(hasItem(DEFAULT_ATTACHMENTS)))
            .andExpect(jsonPath("$.[*].readByCustomer").value(hasItem(DEFAULT_READ_BY_CUSTOMER.booleanValue())))
            .andExpect(jsonPath("$.[*].readByAgent").value(hasItem(DEFAULT_READ_BY_AGENT.booleanValue())))
            .andExpect(jsonPath("$.[*].readDate").value(hasItem(DEFAULT_READ_DATE.toString())))
            .andExpect(jsonPath("$.[*].isEdited").value(hasItem(DEFAULT_IS_EDITED.booleanValue())))
            .andExpect(jsonPath("$.[*].editedDate").value(hasItem(DEFAULT_EDITED_DATE.toString())))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())));
    }

    @Test
    @Transactional
    void getTicketMessage() throws Exception {
        // Initialize the database
        ticketMessageRepository.saveAndFlush(ticketMessage);

        // Get the ticketMessage
        restTicketMessageMockMvc
            .perform(get(ENTITY_API_URL_ID, ticketMessage.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(ticketMessage.getId().intValue()))
            .andExpect(jsonPath("$.messageText").value(DEFAULT_MESSAGE_TEXT))
            .andExpect(jsonPath("$.messageType").value(DEFAULT_MESSAGE_TYPE.toString()))
            .andExpect(jsonPath("$.senderType").value(DEFAULT_SENDER_TYPE.toString()))
            .andExpect(jsonPath("$.senderName").value(DEFAULT_SENDER_NAME))
            .andExpect(jsonPath("$.isInternal").value(DEFAULT_IS_INTERNAL.booleanValue()))
            .andExpect(jsonPath("$.attachments").value(DEFAULT_ATTACHMENTS))
            .andExpect(jsonPath("$.readByCustomer").value(DEFAULT_READ_BY_CUSTOMER.booleanValue()))
            .andExpect(jsonPath("$.readByAgent").value(DEFAULT_READ_BY_AGENT.booleanValue()))
            .andExpect(jsonPath("$.readDate").value(DEFAULT_READ_DATE.toString()))
            .andExpect(jsonPath("$.isEdited").value(DEFAULT_IS_EDITED.booleanValue()))
            .andExpect(jsonPath("$.editedDate").value(DEFAULT_EDITED_DATE.toString()))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()));
    }

    @Test
    @Transactional
    void getNonExistingTicketMessage() throws Exception {
        // Get the ticketMessage
        restTicketMessageMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingTicketMessage() throws Exception {
        // Initialize the database
        ticketMessageRepository.saveAndFlush(ticketMessage);

        int databaseSizeBeforeUpdate = ticketMessageRepository.findAll().size();
        ticketMessageSearchRepository.save(ticketMessage);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());

        // Update the ticketMessage
        TicketMessage updatedTicketMessage = ticketMessageRepository.findById(ticketMessage.getId()).get();
        // Disconnect from session so that the updates on updatedTicketMessage are not directly saved in db
        em.detach(updatedTicketMessage);
        updatedTicketMessage
            .messageText(UPDATED_MESSAGE_TEXT)
            .messageType(UPDATED_MESSAGE_TYPE)
            .senderType(UPDATED_SENDER_TYPE)
            .senderName(UPDATED_SENDER_NAME)
            .isInternal(UPDATED_IS_INTERNAL)
            .attachments(UPDATED_ATTACHMENTS)
            .readByCustomer(UPDATED_READ_BY_CUSTOMER)
            .readByAgent(UPDATED_READ_BY_AGENT)
            .readDate(UPDATED_READ_DATE)
            .isEdited(UPDATED_IS_EDITED)
            .editedDate(UPDATED_EDITED_DATE)
            .createdDate(UPDATED_CREATED_DATE)
            .isActive(UPDATED_IS_ACTIVE);
        TicketMessageDTO ticketMessageDTO = ticketMessageMapper.toDto(updatedTicketMessage);

        restTicketMessageMockMvc
            .perform(
                put(ENTITY_API_URL_ID, ticketMessageDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(ticketMessageDTO))
            )
            .andExpect(status().isOk());

        // Validate the TicketMessage in the database
        List<TicketMessage> ticketMessageList = ticketMessageRepository.findAll();
        assertThat(ticketMessageList).hasSize(databaseSizeBeforeUpdate);
        TicketMessage testTicketMessage = ticketMessageList.get(ticketMessageList.size() - 1);
        assertThat(testTicketMessage.getMessageText()).isEqualTo(UPDATED_MESSAGE_TEXT);
        assertThat(testTicketMessage.getMessageType()).isEqualTo(UPDATED_MESSAGE_TYPE);
        assertThat(testTicketMessage.getSenderType()).isEqualTo(UPDATED_SENDER_TYPE);
        assertThat(testTicketMessage.getSenderName()).isEqualTo(UPDATED_SENDER_NAME);
        assertThat(testTicketMessage.getIsInternal()).isEqualTo(UPDATED_IS_INTERNAL);
        assertThat(testTicketMessage.getAttachments()).isEqualTo(UPDATED_ATTACHMENTS);
        assertThat(testTicketMessage.getReadByCustomer()).isEqualTo(UPDATED_READ_BY_CUSTOMER);
        assertThat(testTicketMessage.getReadByAgent()).isEqualTo(UPDATED_READ_BY_AGENT);
        assertThat(testTicketMessage.getReadDate()).isEqualTo(UPDATED_READ_DATE);
        assertThat(testTicketMessage.getIsEdited()).isEqualTo(UPDATED_IS_EDITED);
        assertThat(testTicketMessage.getEditedDate()).isEqualTo(UPDATED_EDITED_DATE);
        assertThat(testTicketMessage.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testTicketMessage.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<TicketMessage> ticketMessageSearchList = IterableUtils.toList(ticketMessageSearchRepository.findAll());
                TicketMessage testTicketMessageSearch = ticketMessageSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testTicketMessageSearch.getMessageText()).isEqualTo(UPDATED_MESSAGE_TEXT);
                assertThat(testTicketMessageSearch.getMessageType()).isEqualTo(UPDATED_MESSAGE_TYPE);
                assertThat(testTicketMessageSearch.getSenderType()).isEqualTo(UPDATED_SENDER_TYPE);
                assertThat(testTicketMessageSearch.getSenderName()).isEqualTo(UPDATED_SENDER_NAME);
                assertThat(testTicketMessageSearch.getIsInternal()).isEqualTo(UPDATED_IS_INTERNAL);
                assertThat(testTicketMessageSearch.getAttachments()).isEqualTo(UPDATED_ATTACHMENTS);
                assertThat(testTicketMessageSearch.getReadByCustomer()).isEqualTo(UPDATED_READ_BY_CUSTOMER);
                assertThat(testTicketMessageSearch.getReadByAgent()).isEqualTo(UPDATED_READ_BY_AGENT);
                assertThat(testTicketMessageSearch.getReadDate()).isEqualTo(UPDATED_READ_DATE);
                assertThat(testTicketMessageSearch.getIsEdited()).isEqualTo(UPDATED_IS_EDITED);
                assertThat(testTicketMessageSearch.getEditedDate()).isEqualTo(UPDATED_EDITED_DATE);
                assertThat(testTicketMessageSearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testTicketMessageSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
            });
    }

    @Test
    @Transactional
    void putNonExistingTicketMessage() throws Exception {
        int databaseSizeBeforeUpdate = ticketMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        ticketMessage.setId(count.incrementAndGet());

        // Create the TicketMessage
        TicketMessageDTO ticketMessageDTO = ticketMessageMapper.toDto(ticketMessage);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTicketMessageMockMvc
            .perform(
                put(ENTITY_API_URL_ID, ticketMessageDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(ticketMessageDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TicketMessage in the database
        List<TicketMessage> ticketMessageList = ticketMessageRepository.findAll();
        assertThat(ticketMessageList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchTicketMessage() throws Exception {
        int databaseSizeBeforeUpdate = ticketMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        ticketMessage.setId(count.incrementAndGet());

        // Create the TicketMessage
        TicketMessageDTO ticketMessageDTO = ticketMessageMapper.toDto(ticketMessage);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTicketMessageMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(ticketMessageDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TicketMessage in the database
        List<TicketMessage> ticketMessageList = ticketMessageRepository.findAll();
        assertThat(ticketMessageList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamTicketMessage() throws Exception {
        int databaseSizeBeforeUpdate = ticketMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        ticketMessage.setId(count.incrementAndGet());

        // Create the TicketMessage
        TicketMessageDTO ticketMessageDTO = ticketMessageMapper.toDto(ticketMessage);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTicketMessageMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(ticketMessageDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the TicketMessage in the database
        List<TicketMessage> ticketMessageList = ticketMessageRepository.findAll();
        assertThat(ticketMessageList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateTicketMessageWithPatch() throws Exception {
        // Initialize the database
        ticketMessageRepository.saveAndFlush(ticketMessage);

        int databaseSizeBeforeUpdate = ticketMessageRepository.findAll().size();

        // Update the ticketMessage using partial update
        TicketMessage partialUpdatedTicketMessage = new TicketMessage();
        partialUpdatedTicketMessage.setId(ticketMessage.getId());

        partialUpdatedTicketMessage
            .messageText(UPDATED_MESSAGE_TEXT)
            .attachments(UPDATED_ATTACHMENTS)
            .readByCustomer(UPDATED_READ_BY_CUSTOMER)
            .isEdited(UPDATED_IS_EDITED)
            .createdDate(UPDATED_CREATED_DATE);

        restTicketMessageMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTicketMessage.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedTicketMessage))
            )
            .andExpect(status().isOk());

        // Validate the TicketMessage in the database
        List<TicketMessage> ticketMessageList = ticketMessageRepository.findAll();
        assertThat(ticketMessageList).hasSize(databaseSizeBeforeUpdate);
        TicketMessage testTicketMessage = ticketMessageList.get(ticketMessageList.size() - 1);
        assertThat(testTicketMessage.getMessageText()).isEqualTo(UPDATED_MESSAGE_TEXT);
        assertThat(testTicketMessage.getMessageType()).isEqualTo(DEFAULT_MESSAGE_TYPE);
        assertThat(testTicketMessage.getSenderType()).isEqualTo(DEFAULT_SENDER_TYPE);
        assertThat(testTicketMessage.getSenderName()).isEqualTo(DEFAULT_SENDER_NAME);
        assertThat(testTicketMessage.getIsInternal()).isEqualTo(DEFAULT_IS_INTERNAL);
        assertThat(testTicketMessage.getAttachments()).isEqualTo(UPDATED_ATTACHMENTS);
        assertThat(testTicketMessage.getReadByCustomer()).isEqualTo(UPDATED_READ_BY_CUSTOMER);
        assertThat(testTicketMessage.getReadByAgent()).isEqualTo(DEFAULT_READ_BY_AGENT);
        assertThat(testTicketMessage.getReadDate()).isEqualTo(DEFAULT_READ_DATE);
        assertThat(testTicketMessage.getIsEdited()).isEqualTo(UPDATED_IS_EDITED);
        assertThat(testTicketMessage.getEditedDate()).isEqualTo(DEFAULT_EDITED_DATE);
        assertThat(testTicketMessage.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testTicketMessage.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
    }

    @Test
    @Transactional
    void fullUpdateTicketMessageWithPatch() throws Exception {
        // Initialize the database
        ticketMessageRepository.saveAndFlush(ticketMessage);

        int databaseSizeBeforeUpdate = ticketMessageRepository.findAll().size();

        // Update the ticketMessage using partial update
        TicketMessage partialUpdatedTicketMessage = new TicketMessage();
        partialUpdatedTicketMessage.setId(ticketMessage.getId());

        partialUpdatedTicketMessage
            .messageText(UPDATED_MESSAGE_TEXT)
            .messageType(UPDATED_MESSAGE_TYPE)
            .senderType(UPDATED_SENDER_TYPE)
            .senderName(UPDATED_SENDER_NAME)
            .isInternal(UPDATED_IS_INTERNAL)
            .attachments(UPDATED_ATTACHMENTS)
            .readByCustomer(UPDATED_READ_BY_CUSTOMER)
            .readByAgent(UPDATED_READ_BY_AGENT)
            .readDate(UPDATED_READ_DATE)
            .isEdited(UPDATED_IS_EDITED)
            .editedDate(UPDATED_EDITED_DATE)
            .createdDate(UPDATED_CREATED_DATE)
            .isActive(UPDATED_IS_ACTIVE);

        restTicketMessageMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTicketMessage.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedTicketMessage))
            )
            .andExpect(status().isOk());

        // Validate the TicketMessage in the database
        List<TicketMessage> ticketMessageList = ticketMessageRepository.findAll();
        assertThat(ticketMessageList).hasSize(databaseSizeBeforeUpdate);
        TicketMessage testTicketMessage = ticketMessageList.get(ticketMessageList.size() - 1);
        assertThat(testTicketMessage.getMessageText()).isEqualTo(UPDATED_MESSAGE_TEXT);
        assertThat(testTicketMessage.getMessageType()).isEqualTo(UPDATED_MESSAGE_TYPE);
        assertThat(testTicketMessage.getSenderType()).isEqualTo(UPDATED_SENDER_TYPE);
        assertThat(testTicketMessage.getSenderName()).isEqualTo(UPDATED_SENDER_NAME);
        assertThat(testTicketMessage.getIsInternal()).isEqualTo(UPDATED_IS_INTERNAL);
        assertThat(testTicketMessage.getAttachments()).isEqualTo(UPDATED_ATTACHMENTS);
        assertThat(testTicketMessage.getReadByCustomer()).isEqualTo(UPDATED_READ_BY_CUSTOMER);
        assertThat(testTicketMessage.getReadByAgent()).isEqualTo(UPDATED_READ_BY_AGENT);
        assertThat(testTicketMessage.getReadDate()).isEqualTo(UPDATED_READ_DATE);
        assertThat(testTicketMessage.getIsEdited()).isEqualTo(UPDATED_IS_EDITED);
        assertThat(testTicketMessage.getEditedDate()).isEqualTo(UPDATED_EDITED_DATE);
        assertThat(testTicketMessage.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testTicketMessage.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void patchNonExistingTicketMessage() throws Exception {
        int databaseSizeBeforeUpdate = ticketMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        ticketMessage.setId(count.incrementAndGet());

        // Create the TicketMessage
        TicketMessageDTO ticketMessageDTO = ticketMessageMapper.toDto(ticketMessage);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTicketMessageMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, ticketMessageDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(ticketMessageDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TicketMessage in the database
        List<TicketMessage> ticketMessageList = ticketMessageRepository.findAll();
        assertThat(ticketMessageList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchTicketMessage() throws Exception {
        int databaseSizeBeforeUpdate = ticketMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        ticketMessage.setId(count.incrementAndGet());

        // Create the TicketMessage
        TicketMessageDTO ticketMessageDTO = ticketMessageMapper.toDto(ticketMessage);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTicketMessageMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(ticketMessageDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TicketMessage in the database
        List<TicketMessage> ticketMessageList = ticketMessageRepository.findAll();
        assertThat(ticketMessageList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamTicketMessage() throws Exception {
        int databaseSizeBeforeUpdate = ticketMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        ticketMessage.setId(count.incrementAndGet());

        // Create the TicketMessage
        TicketMessageDTO ticketMessageDTO = ticketMessageMapper.toDto(ticketMessage);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTicketMessageMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(ticketMessageDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the TicketMessage in the database
        List<TicketMessage> ticketMessageList = ticketMessageRepository.findAll();
        assertThat(ticketMessageList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteTicketMessage() throws Exception {
        // Initialize the database
        ticketMessageRepository.saveAndFlush(ticketMessage);
        ticketMessageRepository.save(ticketMessage);
        ticketMessageSearchRepository.save(ticketMessage);

        int databaseSizeBeforeDelete = ticketMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the ticketMessage
        restTicketMessageMockMvc
            .perform(delete(ENTITY_API_URL_ID, ticketMessage.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<TicketMessage> ticketMessageList = ticketMessageRepository.findAll();
        assertThat(ticketMessageList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchTicketMessage() throws Exception {
        // Initialize the database
        ticketMessage = ticketMessageRepository.saveAndFlush(ticketMessage);
        ticketMessageSearchRepository.save(ticketMessage);

        // Search the ticketMessage
        restTicketMessageMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + ticketMessage.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(ticketMessage.getId().intValue())))
            .andExpect(jsonPath("$.[*].messageText").value(hasItem(DEFAULT_MESSAGE_TEXT)))
            .andExpect(jsonPath("$.[*].messageType").value(hasItem(DEFAULT_MESSAGE_TYPE.toString())))
            .andExpect(jsonPath("$.[*].senderType").value(hasItem(DEFAULT_SENDER_TYPE.toString())))
            .andExpect(jsonPath("$.[*].senderName").value(hasItem(DEFAULT_SENDER_NAME)))
            .andExpect(jsonPath("$.[*].isInternal").value(hasItem(DEFAULT_IS_INTERNAL.booleanValue())))
            .andExpect(jsonPath("$.[*].attachments").value(hasItem(DEFAULT_ATTACHMENTS)))
            .andExpect(jsonPath("$.[*].readByCustomer").value(hasItem(DEFAULT_READ_BY_CUSTOMER.booleanValue())))
            .andExpect(jsonPath("$.[*].readByAgent").value(hasItem(DEFAULT_READ_BY_AGENT.booleanValue())))
            .andExpect(jsonPath("$.[*].readDate").value(hasItem(DEFAULT_READ_DATE.toString())))
            .andExpect(jsonPath("$.[*].isEdited").value(hasItem(DEFAULT_IS_EDITED.booleanValue())))
            .andExpect(jsonPath("$.[*].editedDate").value(hasItem(DEFAULT_EDITED_DATE.toString())))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())));
    }
}
