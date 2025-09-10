package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.ChatMessage;
import com.ecom.domain.User;
import com.ecom.domain.enumeration.SenderType;
import com.ecom.repository.ChatMessageRepository;
import com.ecom.repository.search.ChatMessageSearchRepository;
import com.ecom.service.dto.ChatMessageDTO;
import com.ecom.service.mapper.ChatMessageMapper;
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
 * Integration tests for the {@link ChatMessageResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ChatMessageResourceIT {

    private static final String DEFAULT_MESSAGE_TEXT = "AAAAAAAAAA";
    private static final String UPDATED_MESSAGE_TEXT = "BBBBBBBBBB";

    private static final SenderType DEFAULT_SENDER_TYPE = SenderType.CUSTOMER;
    private static final SenderType UPDATED_SENDER_TYPE = SenderType.AGENT;

    private static final String DEFAULT_SENDER_NAME = "AAAAAAAAAA";
    private static final String UPDATED_SENDER_NAME = "BBBBBBBBBB";

    private static final Instant DEFAULT_MESSAGE_TIME = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_MESSAGE_TIME = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Boolean DEFAULT_IS_READ = false;
    private static final Boolean UPDATED_IS_READ = true;

    private static final Instant DEFAULT_READ_TIME = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_READ_TIME = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_ATTACHMENTS = "AAAAAAAAAA";
    private static final String UPDATED_ATTACHMENTS = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_SYSTEM_MESSAGE = false;
    private static final Boolean UPDATED_IS_SYSTEM_MESSAGE = true;

    private static final Integer DEFAULT_MESSAGE_SEQUENCE = 1;
    private static final Integer UPDATED_MESSAGE_SEQUENCE = 2;

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final String ENTITY_API_URL = "/api/chat-messages";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/chat-messages";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private ChatMessageMapper chatMessageMapper;

    @Autowired
    private ChatMessageSearchRepository chatMessageSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restChatMessageMockMvc;

    private ChatMessage chatMessage;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ChatMessage createEntity(EntityManager em) {
        ChatMessage chatMessage = new ChatMessage()
            .messageText(DEFAULT_MESSAGE_TEXT)
            .senderType(DEFAULT_SENDER_TYPE)
            .senderName(DEFAULT_SENDER_NAME)
            .messageTime(DEFAULT_MESSAGE_TIME)
            .isRead(DEFAULT_IS_READ)
            .readTime(DEFAULT_READ_TIME)
            .attachments(DEFAULT_ATTACHMENTS)
            .isSystemMessage(DEFAULT_IS_SYSTEM_MESSAGE)
            .messageSequence(DEFAULT_MESSAGE_SEQUENCE)
            .isActive(DEFAULT_IS_ACTIVE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        chatMessage.setCreatedBy(user);
        return chatMessage;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ChatMessage createUpdatedEntity(EntityManager em) {
        ChatMessage chatMessage = new ChatMessage()
            .messageText(UPDATED_MESSAGE_TEXT)
            .senderType(UPDATED_SENDER_TYPE)
            .senderName(UPDATED_SENDER_NAME)
            .messageTime(UPDATED_MESSAGE_TIME)
            .isRead(UPDATED_IS_READ)
            .readTime(UPDATED_READ_TIME)
            .attachments(UPDATED_ATTACHMENTS)
            .isSystemMessage(UPDATED_IS_SYSTEM_MESSAGE)
            .messageSequence(UPDATED_MESSAGE_SEQUENCE)
            .isActive(UPDATED_IS_ACTIVE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        chatMessage.setCreatedBy(user);
        return chatMessage;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        chatMessageSearchRepository.deleteAll();
        assertThat(chatMessageSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        chatMessage = createEntity(em);
    }

    @Test
    @Transactional
    void createChatMessage() throws Exception {
        int databaseSizeBeforeCreate = chatMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
        // Create the ChatMessage
        ChatMessageDTO chatMessageDTO = chatMessageMapper.toDto(chatMessage);
        restChatMessageMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(chatMessageDTO))
            )
            .andExpect(status().isCreated());

        // Validate the ChatMessage in the database
        List<ChatMessage> chatMessageList = chatMessageRepository.findAll();
        assertThat(chatMessageList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        ChatMessage testChatMessage = chatMessageList.get(chatMessageList.size() - 1);
        assertThat(testChatMessage.getMessageText()).isEqualTo(DEFAULT_MESSAGE_TEXT);
        assertThat(testChatMessage.getSenderType()).isEqualTo(DEFAULT_SENDER_TYPE);
        assertThat(testChatMessage.getSenderName()).isEqualTo(DEFAULT_SENDER_NAME);
        assertThat(testChatMessage.getMessageTime()).isEqualTo(DEFAULT_MESSAGE_TIME);
        assertThat(testChatMessage.getIsRead()).isEqualTo(DEFAULT_IS_READ);
        assertThat(testChatMessage.getReadTime()).isEqualTo(DEFAULT_READ_TIME);
        assertThat(testChatMessage.getAttachments()).isEqualTo(DEFAULT_ATTACHMENTS);
        assertThat(testChatMessage.getIsSystemMessage()).isEqualTo(DEFAULT_IS_SYSTEM_MESSAGE);
        assertThat(testChatMessage.getMessageSequence()).isEqualTo(DEFAULT_MESSAGE_SEQUENCE);
        assertThat(testChatMessage.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
    }

    @Test
    @Transactional
    void createChatMessageWithExistingId() throws Exception {
        // Create the ChatMessage with an existing ID
        chatMessage.setId(1L);
        ChatMessageDTO chatMessageDTO = chatMessageMapper.toDto(chatMessage);

        int databaseSizeBeforeCreate = chatMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restChatMessageMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(chatMessageDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ChatMessage in the database
        List<ChatMessage> chatMessageList = chatMessageRepository.findAll();
        assertThat(chatMessageList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkMessageTextIsRequired() throws Exception {
        int databaseSizeBeforeTest = chatMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
        // set the field null
        chatMessage.setMessageText(null);

        // Create the ChatMessage, which fails.
        ChatMessageDTO chatMessageDTO = chatMessageMapper.toDto(chatMessage);

        restChatMessageMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(chatMessageDTO))
            )
            .andExpect(status().isBadRequest());

        List<ChatMessage> chatMessageList = chatMessageRepository.findAll();
        assertThat(chatMessageList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkSenderTypeIsRequired() throws Exception {
        int databaseSizeBeforeTest = chatMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
        // set the field null
        chatMessage.setSenderType(null);

        // Create the ChatMessage, which fails.
        ChatMessageDTO chatMessageDTO = chatMessageMapper.toDto(chatMessage);

        restChatMessageMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(chatMessageDTO))
            )
            .andExpect(status().isBadRequest());

        List<ChatMessage> chatMessageList = chatMessageRepository.findAll();
        assertThat(chatMessageList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkMessageTimeIsRequired() throws Exception {
        int databaseSizeBeforeTest = chatMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
        // set the field null
        chatMessage.setMessageTime(null);

        // Create the ChatMessage, which fails.
        ChatMessageDTO chatMessageDTO = chatMessageMapper.toDto(chatMessage);

        restChatMessageMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(chatMessageDTO))
            )
            .andExpect(status().isBadRequest());

        List<ChatMessage> chatMessageList = chatMessageRepository.findAll();
        assertThat(chatMessageList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsReadIsRequired() throws Exception {
        int databaseSizeBeforeTest = chatMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
        // set the field null
        chatMessage.setIsRead(null);

        // Create the ChatMessage, which fails.
        ChatMessageDTO chatMessageDTO = chatMessageMapper.toDto(chatMessage);

        restChatMessageMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(chatMessageDTO))
            )
            .andExpect(status().isBadRequest());

        List<ChatMessage> chatMessageList = chatMessageRepository.findAll();
        assertThat(chatMessageList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsSystemMessageIsRequired() throws Exception {
        int databaseSizeBeforeTest = chatMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
        // set the field null
        chatMessage.setIsSystemMessage(null);

        // Create the ChatMessage, which fails.
        ChatMessageDTO chatMessageDTO = chatMessageMapper.toDto(chatMessage);

        restChatMessageMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(chatMessageDTO))
            )
            .andExpect(status().isBadRequest());

        List<ChatMessage> chatMessageList = chatMessageRepository.findAll();
        assertThat(chatMessageList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = chatMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
        // set the field null
        chatMessage.setIsActive(null);

        // Create the ChatMessage, which fails.
        ChatMessageDTO chatMessageDTO = chatMessageMapper.toDto(chatMessage);

        restChatMessageMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(chatMessageDTO))
            )
            .andExpect(status().isBadRequest());

        List<ChatMessage> chatMessageList = chatMessageRepository.findAll();
        assertThat(chatMessageList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllChatMessages() throws Exception {
        // Initialize the database
        chatMessageRepository.saveAndFlush(chatMessage);

        // Get all the chatMessageList
        restChatMessageMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(chatMessage.getId().intValue())))
            .andExpect(jsonPath("$.[*].messageText").value(hasItem(DEFAULT_MESSAGE_TEXT)))
            .andExpect(jsonPath("$.[*].senderType").value(hasItem(DEFAULT_SENDER_TYPE.toString())))
            .andExpect(jsonPath("$.[*].senderName").value(hasItem(DEFAULT_SENDER_NAME)))
            .andExpect(jsonPath("$.[*].messageTime").value(hasItem(DEFAULT_MESSAGE_TIME.toString())))
            .andExpect(jsonPath("$.[*].isRead").value(hasItem(DEFAULT_IS_READ.booleanValue())))
            .andExpect(jsonPath("$.[*].readTime").value(hasItem(DEFAULT_READ_TIME.toString())))
            .andExpect(jsonPath("$.[*].attachments").value(hasItem(DEFAULT_ATTACHMENTS)))
            .andExpect(jsonPath("$.[*].isSystemMessage").value(hasItem(DEFAULT_IS_SYSTEM_MESSAGE.booleanValue())))
            .andExpect(jsonPath("$.[*].messageSequence").value(hasItem(DEFAULT_MESSAGE_SEQUENCE)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())));
    }

    @Test
    @Transactional
    void getChatMessage() throws Exception {
        // Initialize the database
        chatMessageRepository.saveAndFlush(chatMessage);

        // Get the chatMessage
        restChatMessageMockMvc
            .perform(get(ENTITY_API_URL_ID, chatMessage.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(chatMessage.getId().intValue()))
            .andExpect(jsonPath("$.messageText").value(DEFAULT_MESSAGE_TEXT))
            .andExpect(jsonPath("$.senderType").value(DEFAULT_SENDER_TYPE.toString()))
            .andExpect(jsonPath("$.senderName").value(DEFAULT_SENDER_NAME))
            .andExpect(jsonPath("$.messageTime").value(DEFAULT_MESSAGE_TIME.toString()))
            .andExpect(jsonPath("$.isRead").value(DEFAULT_IS_READ.booleanValue()))
            .andExpect(jsonPath("$.readTime").value(DEFAULT_READ_TIME.toString()))
            .andExpect(jsonPath("$.attachments").value(DEFAULT_ATTACHMENTS))
            .andExpect(jsonPath("$.isSystemMessage").value(DEFAULT_IS_SYSTEM_MESSAGE.booleanValue()))
            .andExpect(jsonPath("$.messageSequence").value(DEFAULT_MESSAGE_SEQUENCE))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()));
    }

    @Test
    @Transactional
    void getNonExistingChatMessage() throws Exception {
        // Get the chatMessage
        restChatMessageMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingChatMessage() throws Exception {
        // Initialize the database
        chatMessageRepository.saveAndFlush(chatMessage);

        int databaseSizeBeforeUpdate = chatMessageRepository.findAll().size();
        chatMessageSearchRepository.save(chatMessage);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());

        // Update the chatMessage
        ChatMessage updatedChatMessage = chatMessageRepository.findById(chatMessage.getId()).get();
        // Disconnect from session so that the updates on updatedChatMessage are not directly saved in db
        em.detach(updatedChatMessage);
        updatedChatMessage
            .messageText(UPDATED_MESSAGE_TEXT)
            .senderType(UPDATED_SENDER_TYPE)
            .senderName(UPDATED_SENDER_NAME)
            .messageTime(UPDATED_MESSAGE_TIME)
            .isRead(UPDATED_IS_READ)
            .readTime(UPDATED_READ_TIME)
            .attachments(UPDATED_ATTACHMENTS)
            .isSystemMessage(UPDATED_IS_SYSTEM_MESSAGE)
            .messageSequence(UPDATED_MESSAGE_SEQUENCE)
            .isActive(UPDATED_IS_ACTIVE);
        ChatMessageDTO chatMessageDTO = chatMessageMapper.toDto(updatedChatMessage);

        restChatMessageMockMvc
            .perform(
                put(ENTITY_API_URL_ID, chatMessageDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(chatMessageDTO))
            )
            .andExpect(status().isOk());

        // Validate the ChatMessage in the database
        List<ChatMessage> chatMessageList = chatMessageRepository.findAll();
        assertThat(chatMessageList).hasSize(databaseSizeBeforeUpdate);
        ChatMessage testChatMessage = chatMessageList.get(chatMessageList.size() - 1);
        assertThat(testChatMessage.getMessageText()).isEqualTo(UPDATED_MESSAGE_TEXT);
        assertThat(testChatMessage.getSenderType()).isEqualTo(UPDATED_SENDER_TYPE);
        assertThat(testChatMessage.getSenderName()).isEqualTo(UPDATED_SENDER_NAME);
        assertThat(testChatMessage.getMessageTime()).isEqualTo(UPDATED_MESSAGE_TIME);
        assertThat(testChatMessage.getIsRead()).isEqualTo(UPDATED_IS_READ);
        assertThat(testChatMessage.getReadTime()).isEqualTo(UPDATED_READ_TIME);
        assertThat(testChatMessage.getAttachments()).isEqualTo(UPDATED_ATTACHMENTS);
        assertThat(testChatMessage.getIsSystemMessage()).isEqualTo(UPDATED_IS_SYSTEM_MESSAGE);
        assertThat(testChatMessage.getMessageSequence()).isEqualTo(UPDATED_MESSAGE_SEQUENCE);
        assertThat(testChatMessage.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<ChatMessage> chatMessageSearchList = IterableUtils.toList(chatMessageSearchRepository.findAll());
                ChatMessage testChatMessageSearch = chatMessageSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testChatMessageSearch.getMessageText()).isEqualTo(UPDATED_MESSAGE_TEXT);
                assertThat(testChatMessageSearch.getSenderType()).isEqualTo(UPDATED_SENDER_TYPE);
                assertThat(testChatMessageSearch.getSenderName()).isEqualTo(UPDATED_SENDER_NAME);
                assertThat(testChatMessageSearch.getMessageTime()).isEqualTo(UPDATED_MESSAGE_TIME);
                assertThat(testChatMessageSearch.getIsRead()).isEqualTo(UPDATED_IS_READ);
                assertThat(testChatMessageSearch.getReadTime()).isEqualTo(UPDATED_READ_TIME);
                assertThat(testChatMessageSearch.getAttachments()).isEqualTo(UPDATED_ATTACHMENTS);
                assertThat(testChatMessageSearch.getIsSystemMessage()).isEqualTo(UPDATED_IS_SYSTEM_MESSAGE);
                assertThat(testChatMessageSearch.getMessageSequence()).isEqualTo(UPDATED_MESSAGE_SEQUENCE);
                assertThat(testChatMessageSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
            });
    }

    @Test
    @Transactional
    void putNonExistingChatMessage() throws Exception {
        int databaseSizeBeforeUpdate = chatMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
        chatMessage.setId(count.incrementAndGet());

        // Create the ChatMessage
        ChatMessageDTO chatMessageDTO = chatMessageMapper.toDto(chatMessage);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restChatMessageMockMvc
            .perform(
                put(ENTITY_API_URL_ID, chatMessageDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(chatMessageDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ChatMessage in the database
        List<ChatMessage> chatMessageList = chatMessageRepository.findAll();
        assertThat(chatMessageList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchChatMessage() throws Exception {
        int databaseSizeBeforeUpdate = chatMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
        chatMessage.setId(count.incrementAndGet());

        // Create the ChatMessage
        ChatMessageDTO chatMessageDTO = chatMessageMapper.toDto(chatMessage);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restChatMessageMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(chatMessageDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ChatMessage in the database
        List<ChatMessage> chatMessageList = chatMessageRepository.findAll();
        assertThat(chatMessageList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamChatMessage() throws Exception {
        int databaseSizeBeforeUpdate = chatMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
        chatMessage.setId(count.incrementAndGet());

        // Create the ChatMessage
        ChatMessageDTO chatMessageDTO = chatMessageMapper.toDto(chatMessage);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restChatMessageMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(chatMessageDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ChatMessage in the database
        List<ChatMessage> chatMessageList = chatMessageRepository.findAll();
        assertThat(chatMessageList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateChatMessageWithPatch() throws Exception {
        // Initialize the database
        chatMessageRepository.saveAndFlush(chatMessage);

        int databaseSizeBeforeUpdate = chatMessageRepository.findAll().size();

        // Update the chatMessage using partial update
        ChatMessage partialUpdatedChatMessage = new ChatMessage();
        partialUpdatedChatMessage.setId(chatMessage.getId());

        partialUpdatedChatMessage
            .senderType(UPDATED_SENDER_TYPE)
            .senderName(UPDATED_SENDER_NAME)
            .isRead(UPDATED_IS_READ)
            .attachments(UPDATED_ATTACHMENTS)
            .messageSequence(UPDATED_MESSAGE_SEQUENCE)
            .isActive(UPDATED_IS_ACTIVE);

        restChatMessageMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedChatMessage.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedChatMessage))
            )
            .andExpect(status().isOk());

        // Validate the ChatMessage in the database
        List<ChatMessage> chatMessageList = chatMessageRepository.findAll();
        assertThat(chatMessageList).hasSize(databaseSizeBeforeUpdate);
        ChatMessage testChatMessage = chatMessageList.get(chatMessageList.size() - 1);
        assertThat(testChatMessage.getMessageText()).isEqualTo(DEFAULT_MESSAGE_TEXT);
        assertThat(testChatMessage.getSenderType()).isEqualTo(UPDATED_SENDER_TYPE);
        assertThat(testChatMessage.getSenderName()).isEqualTo(UPDATED_SENDER_NAME);
        assertThat(testChatMessage.getMessageTime()).isEqualTo(DEFAULT_MESSAGE_TIME);
        assertThat(testChatMessage.getIsRead()).isEqualTo(UPDATED_IS_READ);
        assertThat(testChatMessage.getReadTime()).isEqualTo(DEFAULT_READ_TIME);
        assertThat(testChatMessage.getAttachments()).isEqualTo(UPDATED_ATTACHMENTS);
        assertThat(testChatMessage.getIsSystemMessage()).isEqualTo(DEFAULT_IS_SYSTEM_MESSAGE);
        assertThat(testChatMessage.getMessageSequence()).isEqualTo(UPDATED_MESSAGE_SEQUENCE);
        assertThat(testChatMessage.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void fullUpdateChatMessageWithPatch() throws Exception {
        // Initialize the database
        chatMessageRepository.saveAndFlush(chatMessage);

        int databaseSizeBeforeUpdate = chatMessageRepository.findAll().size();

        // Update the chatMessage using partial update
        ChatMessage partialUpdatedChatMessage = new ChatMessage();
        partialUpdatedChatMessage.setId(chatMessage.getId());

        partialUpdatedChatMessage
            .messageText(UPDATED_MESSAGE_TEXT)
            .senderType(UPDATED_SENDER_TYPE)
            .senderName(UPDATED_SENDER_NAME)
            .messageTime(UPDATED_MESSAGE_TIME)
            .isRead(UPDATED_IS_READ)
            .readTime(UPDATED_READ_TIME)
            .attachments(UPDATED_ATTACHMENTS)
            .isSystemMessage(UPDATED_IS_SYSTEM_MESSAGE)
            .messageSequence(UPDATED_MESSAGE_SEQUENCE)
            .isActive(UPDATED_IS_ACTIVE);

        restChatMessageMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedChatMessage.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedChatMessage))
            )
            .andExpect(status().isOk());

        // Validate the ChatMessage in the database
        List<ChatMessage> chatMessageList = chatMessageRepository.findAll();
        assertThat(chatMessageList).hasSize(databaseSizeBeforeUpdate);
        ChatMessage testChatMessage = chatMessageList.get(chatMessageList.size() - 1);
        assertThat(testChatMessage.getMessageText()).isEqualTo(UPDATED_MESSAGE_TEXT);
        assertThat(testChatMessage.getSenderType()).isEqualTo(UPDATED_SENDER_TYPE);
        assertThat(testChatMessage.getSenderName()).isEqualTo(UPDATED_SENDER_NAME);
        assertThat(testChatMessage.getMessageTime()).isEqualTo(UPDATED_MESSAGE_TIME);
        assertThat(testChatMessage.getIsRead()).isEqualTo(UPDATED_IS_READ);
        assertThat(testChatMessage.getReadTime()).isEqualTo(UPDATED_READ_TIME);
        assertThat(testChatMessage.getAttachments()).isEqualTo(UPDATED_ATTACHMENTS);
        assertThat(testChatMessage.getIsSystemMessage()).isEqualTo(UPDATED_IS_SYSTEM_MESSAGE);
        assertThat(testChatMessage.getMessageSequence()).isEqualTo(UPDATED_MESSAGE_SEQUENCE);
        assertThat(testChatMessage.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void patchNonExistingChatMessage() throws Exception {
        int databaseSizeBeforeUpdate = chatMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
        chatMessage.setId(count.incrementAndGet());

        // Create the ChatMessage
        ChatMessageDTO chatMessageDTO = chatMessageMapper.toDto(chatMessage);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restChatMessageMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, chatMessageDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(chatMessageDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ChatMessage in the database
        List<ChatMessage> chatMessageList = chatMessageRepository.findAll();
        assertThat(chatMessageList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchChatMessage() throws Exception {
        int databaseSizeBeforeUpdate = chatMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
        chatMessage.setId(count.incrementAndGet());

        // Create the ChatMessage
        ChatMessageDTO chatMessageDTO = chatMessageMapper.toDto(chatMessage);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restChatMessageMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(chatMessageDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ChatMessage in the database
        List<ChatMessage> chatMessageList = chatMessageRepository.findAll();
        assertThat(chatMessageList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamChatMessage() throws Exception {
        int databaseSizeBeforeUpdate = chatMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
        chatMessage.setId(count.incrementAndGet());

        // Create the ChatMessage
        ChatMessageDTO chatMessageDTO = chatMessageMapper.toDto(chatMessage);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restChatMessageMockMvc
            .perform(
                patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(TestUtil.convertObjectToJsonBytes(chatMessageDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the ChatMessage in the database
        List<ChatMessage> chatMessageList = chatMessageRepository.findAll();
        assertThat(chatMessageList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteChatMessage() throws Exception {
        // Initialize the database
        chatMessageRepository.saveAndFlush(chatMessage);
        chatMessageRepository.save(chatMessage);
        chatMessageSearchRepository.save(chatMessage);

        int databaseSizeBeforeDelete = chatMessageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the chatMessage
        restChatMessageMockMvc
            .perform(delete(ENTITY_API_URL_ID, chatMessage.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<ChatMessage> chatMessageList = chatMessageRepository.findAll();
        assertThat(chatMessageList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(chatMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchChatMessage() throws Exception {
        // Initialize the database
        chatMessage = chatMessageRepository.saveAndFlush(chatMessage);
        chatMessageSearchRepository.save(chatMessage);

        // Search the chatMessage
        restChatMessageMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + chatMessage.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(chatMessage.getId().intValue())))
            .andExpect(jsonPath("$.[*].messageText").value(hasItem(DEFAULT_MESSAGE_TEXT)))
            .andExpect(jsonPath("$.[*].senderType").value(hasItem(DEFAULT_SENDER_TYPE.toString())))
            .andExpect(jsonPath("$.[*].senderName").value(hasItem(DEFAULT_SENDER_NAME)))
            .andExpect(jsonPath("$.[*].messageTime").value(hasItem(DEFAULT_MESSAGE_TIME.toString())))
            .andExpect(jsonPath("$.[*].isRead").value(hasItem(DEFAULT_IS_READ.booleanValue())))
            .andExpect(jsonPath("$.[*].readTime").value(hasItem(DEFAULT_READ_TIME.toString())))
            .andExpect(jsonPath("$.[*].attachments").value(hasItem(DEFAULT_ATTACHMENTS)))
            .andExpect(jsonPath("$.[*].isSystemMessage").value(hasItem(DEFAULT_IS_SYSTEM_MESSAGE.booleanValue())))
            .andExpect(jsonPath("$.[*].messageSequence").value(hasItem(DEFAULT_MESSAGE_SEQUENCE)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())));
    }
}
