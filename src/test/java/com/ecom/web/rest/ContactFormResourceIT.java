package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.ContactForm;
import com.ecom.domain.User;
import com.ecom.domain.enumeration.ContactStatus;
import com.ecom.domain.enumeration.ContactType;
import com.ecom.domain.enumeration.Priority;
import com.ecom.repository.ContactFormRepository;
import com.ecom.repository.search.ContactFormSearchRepository;
import com.ecom.service.dto.ContactFormDTO;
import com.ecom.service.mapper.ContactFormMapper;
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
 * Integration tests for the {@link ContactFormResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ContactFormResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_EMAIL = "AAAAAAAAAA";
    private static final String UPDATED_EMAIL = "BBBBBBBBBB";

    private static final String DEFAULT_PHONE = "AAAAAAAAAA";
    private static final String UPDATED_PHONE = "BBBBBBBBBB";

    private static final String DEFAULT_SUBJECT = "AAAAAAAAAA";
    private static final String UPDATED_SUBJECT = "BBBBBBBBBB";

    private static final String DEFAULT_MESSAGE = "AAAAAAAAAA";
    private static final String UPDATED_MESSAGE = "BBBBBBBBBB";

    private static final ContactType DEFAULT_TYPE = ContactType.GENERAL_INQUIRY;
    private static final ContactType UPDATED_TYPE = ContactType.PRODUCT_INQUIRY;

    private static final ContactStatus DEFAULT_STATUS = ContactStatus.NEW;
    private static final ContactStatus UPDATED_STATUS = ContactStatus.IN_PROGRESS;

    private static final Priority DEFAULT_PRIORITY = Priority.LOW;
    private static final Priority UPDATED_PRIORITY = Priority.MEDIUM;

    private static final Instant DEFAULT_SUBMITTED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_SUBMITTED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_RESPONDED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_RESPONDED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_RESPONSE = "AAAAAAAAAA";
    private static final String UPDATED_RESPONSE = "BBBBBBBBBB";

    private static final String DEFAULT_IP_ADDRESS = "AAAAAAAAAA";
    private static final String UPDATED_IP_ADDRESS = "BBBBBBBBBB";

    private static final String DEFAULT_USER_AGENT = "AAAAAAAAAA";
    private static final String UPDATED_USER_AGENT = "BBBBBBBBBB";

    private static final String DEFAULT_SOURCE = "AAAAAAAAAA";
    private static final String UPDATED_SOURCE = "BBBBBBBBBB";

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_MODIFIED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_MODIFIED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/contact-forms";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/contact-forms";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ContactFormRepository contactFormRepository;

    @Autowired
    private ContactFormMapper contactFormMapper;

    @Autowired
    private ContactFormSearchRepository contactFormSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restContactFormMockMvc;

    private ContactForm contactForm;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ContactForm createEntity(EntityManager em) {
        ContactForm contactForm = new ContactForm()
            .name(DEFAULT_NAME)
            .email(DEFAULT_EMAIL)
            .phone(DEFAULT_PHONE)
            .subject(DEFAULT_SUBJECT)
            .message(DEFAULT_MESSAGE)
            .type(DEFAULT_TYPE)
            .status(DEFAULT_STATUS)
            .priority(DEFAULT_PRIORITY)
            .submittedAt(DEFAULT_SUBMITTED_AT)
            .respondedAt(DEFAULT_RESPONDED_AT)
            .response(DEFAULT_RESPONSE)
            .ipAddress(DEFAULT_IP_ADDRESS)
            .userAgent(DEFAULT_USER_AGENT)
            .source(DEFAULT_SOURCE)
            .createdDate(DEFAULT_CREATED_DATE)
            .modifiedDate(DEFAULT_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        contactForm.setCreatedBy(user);
        return contactForm;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ContactForm createUpdatedEntity(EntityManager em) {
        ContactForm contactForm = new ContactForm()
            .name(UPDATED_NAME)
            .email(UPDATED_EMAIL)
            .phone(UPDATED_PHONE)
            .subject(UPDATED_SUBJECT)
            .message(UPDATED_MESSAGE)
            .type(UPDATED_TYPE)
            .status(UPDATED_STATUS)
            .priority(UPDATED_PRIORITY)
            .submittedAt(UPDATED_SUBMITTED_AT)
            .respondedAt(UPDATED_RESPONDED_AT)
            .response(UPDATED_RESPONSE)
            .ipAddress(UPDATED_IP_ADDRESS)
            .userAgent(UPDATED_USER_AGENT)
            .source(UPDATED_SOURCE)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        contactForm.setCreatedBy(user);
        return contactForm;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        contactFormSearchRepository.deleteAll();
        assertThat(contactFormSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        contactForm = createEntity(em);
    }

    @Test
    @Transactional
    void createContactForm() throws Exception {
        int databaseSizeBeforeCreate = contactFormRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        // Create the ContactForm
        ContactFormDTO contactFormDTO = contactFormMapper.toDto(contactForm);
        restContactFormMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(contactFormDTO))
            )
            .andExpect(status().isCreated());

        // Validate the ContactForm in the database
        List<ContactForm> contactFormList = contactFormRepository.findAll();
        assertThat(contactFormList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        ContactForm testContactForm = contactFormList.get(contactFormList.size() - 1);
        assertThat(testContactForm.getName()).isEqualTo(DEFAULT_NAME);
        assertThat(testContactForm.getEmail()).isEqualTo(DEFAULT_EMAIL);
        assertThat(testContactForm.getPhone()).isEqualTo(DEFAULT_PHONE);
        assertThat(testContactForm.getSubject()).isEqualTo(DEFAULT_SUBJECT);
        assertThat(testContactForm.getMessage()).isEqualTo(DEFAULT_MESSAGE);
        assertThat(testContactForm.getType()).isEqualTo(DEFAULT_TYPE);
        assertThat(testContactForm.getStatus()).isEqualTo(DEFAULT_STATUS);
        assertThat(testContactForm.getPriority()).isEqualTo(DEFAULT_PRIORITY);
        assertThat(testContactForm.getSubmittedAt()).isEqualTo(DEFAULT_SUBMITTED_AT);
        assertThat(testContactForm.getRespondedAt()).isEqualTo(DEFAULT_RESPONDED_AT);
        assertThat(testContactForm.getResponse()).isEqualTo(DEFAULT_RESPONSE);
        assertThat(testContactForm.getIpAddress()).isEqualTo(DEFAULT_IP_ADDRESS);
        assertThat(testContactForm.getUserAgent()).isEqualTo(DEFAULT_USER_AGENT);
        assertThat(testContactForm.getSource()).isEqualTo(DEFAULT_SOURCE);
        assertThat(testContactForm.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testContactForm.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void createContactFormWithExistingId() throws Exception {
        // Create the ContactForm with an existing ID
        contactForm.setId(1L);
        ContactFormDTO contactFormDTO = contactFormMapper.toDto(contactForm);

        int databaseSizeBeforeCreate = contactFormRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(contactFormSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restContactFormMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(contactFormDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ContactForm in the database
        List<ContactForm> contactFormList = contactFormRepository.findAll();
        assertThat(contactFormList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        int databaseSizeBeforeTest = contactFormRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        // set the field null
        contactForm.setName(null);

        // Create the ContactForm, which fails.
        ContactFormDTO contactFormDTO = contactFormMapper.toDto(contactForm);

        restContactFormMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(contactFormDTO))
            )
            .andExpect(status().isBadRequest());

        List<ContactForm> contactFormList = contactFormRepository.findAll();
        assertThat(contactFormList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkEmailIsRequired() throws Exception {
        int databaseSizeBeforeTest = contactFormRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        // set the field null
        contactForm.setEmail(null);

        // Create the ContactForm, which fails.
        ContactFormDTO contactFormDTO = contactFormMapper.toDto(contactForm);

        restContactFormMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(contactFormDTO))
            )
            .andExpect(status().isBadRequest());

        List<ContactForm> contactFormList = contactFormRepository.findAll();
        assertThat(contactFormList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkSubjectIsRequired() throws Exception {
        int databaseSizeBeforeTest = contactFormRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        // set the field null
        contactForm.setSubject(null);

        // Create the ContactForm, which fails.
        ContactFormDTO contactFormDTO = contactFormMapper.toDto(contactForm);

        restContactFormMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(contactFormDTO))
            )
            .andExpect(status().isBadRequest());

        List<ContactForm> contactFormList = contactFormRepository.findAll();
        assertThat(contactFormList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkTypeIsRequired() throws Exception {
        int databaseSizeBeforeTest = contactFormRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        // set the field null
        contactForm.setType(null);

        // Create the ContactForm, which fails.
        ContactFormDTO contactFormDTO = contactFormMapper.toDto(contactForm);

        restContactFormMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(contactFormDTO))
            )
            .andExpect(status().isBadRequest());

        List<ContactForm> contactFormList = contactFormRepository.findAll();
        assertThat(contactFormList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        int databaseSizeBeforeTest = contactFormRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        // set the field null
        contactForm.setStatus(null);

        // Create the ContactForm, which fails.
        ContactFormDTO contactFormDTO = contactFormMapper.toDto(contactForm);

        restContactFormMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(contactFormDTO))
            )
            .andExpect(status().isBadRequest());

        List<ContactForm> contactFormList = contactFormRepository.findAll();
        assertThat(contactFormList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkSubmittedAtIsRequired() throws Exception {
        int databaseSizeBeforeTest = contactFormRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        // set the field null
        contactForm.setSubmittedAt(null);

        // Create the ContactForm, which fails.
        ContactFormDTO contactFormDTO = contactFormMapper.toDto(contactForm);

        restContactFormMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(contactFormDTO))
            )
            .andExpect(status().isBadRequest());

        List<ContactForm> contactFormList = contactFormRepository.findAll();
        assertThat(contactFormList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = contactFormRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        // set the field null
        contactForm.setCreatedDate(null);

        // Create the ContactForm, which fails.
        ContactFormDTO contactFormDTO = contactFormMapper.toDto(contactForm);

        restContactFormMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(contactFormDTO))
            )
            .andExpect(status().isBadRequest());

        List<ContactForm> contactFormList = contactFormRepository.findAll();
        assertThat(contactFormList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllContactForms() throws Exception {
        // Initialize the database
        contactFormRepository.saveAndFlush(contactForm);

        // Get all the contactFormList
        restContactFormMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(contactForm.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)))
            .andExpect(jsonPath("$.[*].phone").value(hasItem(DEFAULT_PHONE)))
            .andExpect(jsonPath("$.[*].subject").value(hasItem(DEFAULT_SUBJECT)))
            .andExpect(jsonPath("$.[*].message").value(hasItem(DEFAULT_MESSAGE.toString())))
            .andExpect(jsonPath("$.[*].type").value(hasItem(DEFAULT_TYPE.toString())))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].priority").value(hasItem(DEFAULT_PRIORITY.toString())))
            .andExpect(jsonPath("$.[*].submittedAt").value(hasItem(DEFAULT_SUBMITTED_AT.toString())))
            .andExpect(jsonPath("$.[*].respondedAt").value(hasItem(DEFAULT_RESPONDED_AT.toString())))
            .andExpect(jsonPath("$.[*].response").value(hasItem(DEFAULT_RESPONSE.toString())))
            .andExpect(jsonPath("$.[*].ipAddress").value(hasItem(DEFAULT_IP_ADDRESS)))
            .andExpect(jsonPath("$.[*].userAgent").value(hasItem(DEFAULT_USER_AGENT)))
            .andExpect(jsonPath("$.[*].source").value(hasItem(DEFAULT_SOURCE)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }

    @Test
    @Transactional
    void getContactForm() throws Exception {
        // Initialize the database
        contactFormRepository.saveAndFlush(contactForm);

        // Get the contactForm
        restContactFormMockMvc
            .perform(get(ENTITY_API_URL_ID, contactForm.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(contactForm.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.email").value(DEFAULT_EMAIL))
            .andExpect(jsonPath("$.phone").value(DEFAULT_PHONE))
            .andExpect(jsonPath("$.subject").value(DEFAULT_SUBJECT))
            .andExpect(jsonPath("$.message").value(DEFAULT_MESSAGE.toString()))
            .andExpect(jsonPath("$.type").value(DEFAULT_TYPE.toString()))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.priority").value(DEFAULT_PRIORITY.toString()))
            .andExpect(jsonPath("$.submittedAt").value(DEFAULT_SUBMITTED_AT.toString()))
            .andExpect(jsonPath("$.respondedAt").value(DEFAULT_RESPONDED_AT.toString()))
            .andExpect(jsonPath("$.response").value(DEFAULT_RESPONSE.toString()))
            .andExpect(jsonPath("$.ipAddress").value(DEFAULT_IP_ADDRESS))
            .andExpect(jsonPath("$.userAgent").value(DEFAULT_USER_AGENT))
            .andExpect(jsonPath("$.source").value(DEFAULT_SOURCE))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.modifiedDate").value(DEFAULT_MODIFIED_DATE.toString()));
    }

    @Test
    @Transactional
    void getNonExistingContactForm() throws Exception {
        // Get the contactForm
        restContactFormMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingContactForm() throws Exception {
        // Initialize the database
        contactFormRepository.saveAndFlush(contactForm);

        int databaseSizeBeforeUpdate = contactFormRepository.findAll().size();
        contactFormSearchRepository.save(contactForm);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(contactFormSearchRepository.findAll());

        // Update the contactForm
        ContactForm updatedContactForm = contactFormRepository.findById(contactForm.getId()).get();
        // Disconnect from session so that the updates on updatedContactForm are not directly saved in db
        em.detach(updatedContactForm);
        updatedContactForm
            .name(UPDATED_NAME)
            .email(UPDATED_EMAIL)
            .phone(UPDATED_PHONE)
            .subject(UPDATED_SUBJECT)
            .message(UPDATED_MESSAGE)
            .type(UPDATED_TYPE)
            .status(UPDATED_STATUS)
            .priority(UPDATED_PRIORITY)
            .submittedAt(UPDATED_SUBMITTED_AT)
            .respondedAt(UPDATED_RESPONDED_AT)
            .response(UPDATED_RESPONSE)
            .ipAddress(UPDATED_IP_ADDRESS)
            .userAgent(UPDATED_USER_AGENT)
            .source(UPDATED_SOURCE)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        ContactFormDTO contactFormDTO = contactFormMapper.toDto(updatedContactForm);

        restContactFormMockMvc
            .perform(
                put(ENTITY_API_URL_ID, contactFormDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(contactFormDTO))
            )
            .andExpect(status().isOk());

        // Validate the ContactForm in the database
        List<ContactForm> contactFormList = contactFormRepository.findAll();
        assertThat(contactFormList).hasSize(databaseSizeBeforeUpdate);
        ContactForm testContactForm = contactFormList.get(contactFormList.size() - 1);
        assertThat(testContactForm.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testContactForm.getEmail()).isEqualTo(UPDATED_EMAIL);
        assertThat(testContactForm.getPhone()).isEqualTo(UPDATED_PHONE);
        assertThat(testContactForm.getSubject()).isEqualTo(UPDATED_SUBJECT);
        assertThat(testContactForm.getMessage()).isEqualTo(UPDATED_MESSAGE);
        assertThat(testContactForm.getType()).isEqualTo(UPDATED_TYPE);
        assertThat(testContactForm.getStatus()).isEqualTo(UPDATED_STATUS);
        assertThat(testContactForm.getPriority()).isEqualTo(UPDATED_PRIORITY);
        assertThat(testContactForm.getSubmittedAt()).isEqualTo(UPDATED_SUBMITTED_AT);
        assertThat(testContactForm.getRespondedAt()).isEqualTo(UPDATED_RESPONDED_AT);
        assertThat(testContactForm.getResponse()).isEqualTo(UPDATED_RESPONSE);
        assertThat(testContactForm.getIpAddress()).isEqualTo(UPDATED_IP_ADDRESS);
        assertThat(testContactForm.getUserAgent()).isEqualTo(UPDATED_USER_AGENT);
        assertThat(testContactForm.getSource()).isEqualTo(UPDATED_SOURCE);
        assertThat(testContactForm.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testContactForm.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<ContactForm> contactFormSearchList = IterableUtils.toList(contactFormSearchRepository.findAll());
                ContactForm testContactFormSearch = contactFormSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testContactFormSearch.getName()).isEqualTo(UPDATED_NAME);
                assertThat(testContactFormSearch.getEmail()).isEqualTo(UPDATED_EMAIL);
                assertThat(testContactFormSearch.getPhone()).isEqualTo(UPDATED_PHONE);
                assertThat(testContactFormSearch.getSubject()).isEqualTo(UPDATED_SUBJECT);
                assertThat(testContactFormSearch.getMessage()).isEqualTo(UPDATED_MESSAGE);
                assertThat(testContactFormSearch.getType()).isEqualTo(UPDATED_TYPE);
                assertThat(testContactFormSearch.getStatus()).isEqualTo(UPDATED_STATUS);
                assertThat(testContactFormSearch.getPriority()).isEqualTo(UPDATED_PRIORITY);
                assertThat(testContactFormSearch.getSubmittedAt()).isEqualTo(UPDATED_SUBMITTED_AT);
                assertThat(testContactFormSearch.getRespondedAt()).isEqualTo(UPDATED_RESPONDED_AT);
                assertThat(testContactFormSearch.getResponse()).isEqualTo(UPDATED_RESPONSE);
                assertThat(testContactFormSearch.getIpAddress()).isEqualTo(UPDATED_IP_ADDRESS);
                assertThat(testContactFormSearch.getUserAgent()).isEqualTo(UPDATED_USER_AGENT);
                assertThat(testContactFormSearch.getSource()).isEqualTo(UPDATED_SOURCE);
                assertThat(testContactFormSearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testContactFormSearch.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
            });
    }

    @Test
    @Transactional
    void putNonExistingContactForm() throws Exception {
        int databaseSizeBeforeUpdate = contactFormRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        contactForm.setId(count.incrementAndGet());

        // Create the ContactForm
        ContactFormDTO contactFormDTO = contactFormMapper.toDto(contactForm);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restContactFormMockMvc
            .perform(
                put(ENTITY_API_URL_ID, contactFormDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(contactFormDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ContactForm in the database
        List<ContactForm> contactFormList = contactFormRepository.findAll();
        assertThat(contactFormList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchContactForm() throws Exception {
        int databaseSizeBeforeUpdate = contactFormRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        contactForm.setId(count.incrementAndGet());

        // Create the ContactForm
        ContactFormDTO contactFormDTO = contactFormMapper.toDto(contactForm);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restContactFormMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(contactFormDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ContactForm in the database
        List<ContactForm> contactFormList = contactFormRepository.findAll();
        assertThat(contactFormList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamContactForm() throws Exception {
        int databaseSizeBeforeUpdate = contactFormRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        contactForm.setId(count.incrementAndGet());

        // Create the ContactForm
        ContactFormDTO contactFormDTO = contactFormMapper.toDto(contactForm);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restContactFormMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(contactFormDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ContactForm in the database
        List<ContactForm> contactFormList = contactFormRepository.findAll();
        assertThat(contactFormList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateContactFormWithPatch() throws Exception {
        // Initialize the database
        contactFormRepository.saveAndFlush(contactForm);

        int databaseSizeBeforeUpdate = contactFormRepository.findAll().size();

        // Update the contactForm using partial update
        ContactForm partialUpdatedContactForm = new ContactForm();
        partialUpdatedContactForm.setId(contactForm.getId());

        partialUpdatedContactForm
            .name(UPDATED_NAME)
            .email(UPDATED_EMAIL)
            .status(UPDATED_STATUS)
            .response(UPDATED_RESPONSE)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restContactFormMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedContactForm.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedContactForm))
            )
            .andExpect(status().isOk());

        // Validate the ContactForm in the database
        List<ContactForm> contactFormList = contactFormRepository.findAll();
        assertThat(contactFormList).hasSize(databaseSizeBeforeUpdate);
        ContactForm testContactForm = contactFormList.get(contactFormList.size() - 1);
        assertThat(testContactForm.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testContactForm.getEmail()).isEqualTo(UPDATED_EMAIL);
        assertThat(testContactForm.getPhone()).isEqualTo(DEFAULT_PHONE);
        assertThat(testContactForm.getSubject()).isEqualTo(DEFAULT_SUBJECT);
        assertThat(testContactForm.getMessage()).isEqualTo(DEFAULT_MESSAGE);
        assertThat(testContactForm.getType()).isEqualTo(DEFAULT_TYPE);
        assertThat(testContactForm.getStatus()).isEqualTo(UPDATED_STATUS);
        assertThat(testContactForm.getPriority()).isEqualTo(DEFAULT_PRIORITY);
        assertThat(testContactForm.getSubmittedAt()).isEqualTo(DEFAULT_SUBMITTED_AT);
        assertThat(testContactForm.getRespondedAt()).isEqualTo(DEFAULT_RESPONDED_AT);
        assertThat(testContactForm.getResponse()).isEqualTo(UPDATED_RESPONSE);
        assertThat(testContactForm.getIpAddress()).isEqualTo(DEFAULT_IP_ADDRESS);
        assertThat(testContactForm.getUserAgent()).isEqualTo(DEFAULT_USER_AGENT);
        assertThat(testContactForm.getSource()).isEqualTo(DEFAULT_SOURCE);
        assertThat(testContactForm.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testContactForm.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void fullUpdateContactFormWithPatch() throws Exception {
        // Initialize the database
        contactFormRepository.saveAndFlush(contactForm);

        int databaseSizeBeforeUpdate = contactFormRepository.findAll().size();

        // Update the contactForm using partial update
        ContactForm partialUpdatedContactForm = new ContactForm();
        partialUpdatedContactForm.setId(contactForm.getId());

        partialUpdatedContactForm
            .name(UPDATED_NAME)
            .email(UPDATED_EMAIL)
            .phone(UPDATED_PHONE)
            .subject(UPDATED_SUBJECT)
            .message(UPDATED_MESSAGE)
            .type(UPDATED_TYPE)
            .status(UPDATED_STATUS)
            .priority(UPDATED_PRIORITY)
            .submittedAt(UPDATED_SUBMITTED_AT)
            .respondedAt(UPDATED_RESPONDED_AT)
            .response(UPDATED_RESPONSE)
            .ipAddress(UPDATED_IP_ADDRESS)
            .userAgent(UPDATED_USER_AGENT)
            .source(UPDATED_SOURCE)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restContactFormMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedContactForm.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedContactForm))
            )
            .andExpect(status().isOk());

        // Validate the ContactForm in the database
        List<ContactForm> contactFormList = contactFormRepository.findAll();
        assertThat(contactFormList).hasSize(databaseSizeBeforeUpdate);
        ContactForm testContactForm = contactFormList.get(contactFormList.size() - 1);
        assertThat(testContactForm.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testContactForm.getEmail()).isEqualTo(UPDATED_EMAIL);
        assertThat(testContactForm.getPhone()).isEqualTo(UPDATED_PHONE);
        assertThat(testContactForm.getSubject()).isEqualTo(UPDATED_SUBJECT);
        assertThat(testContactForm.getMessage()).isEqualTo(UPDATED_MESSAGE);
        assertThat(testContactForm.getType()).isEqualTo(UPDATED_TYPE);
        assertThat(testContactForm.getStatus()).isEqualTo(UPDATED_STATUS);
        assertThat(testContactForm.getPriority()).isEqualTo(UPDATED_PRIORITY);
        assertThat(testContactForm.getSubmittedAt()).isEqualTo(UPDATED_SUBMITTED_AT);
        assertThat(testContactForm.getRespondedAt()).isEqualTo(UPDATED_RESPONDED_AT);
        assertThat(testContactForm.getResponse()).isEqualTo(UPDATED_RESPONSE);
        assertThat(testContactForm.getIpAddress()).isEqualTo(UPDATED_IP_ADDRESS);
        assertThat(testContactForm.getUserAgent()).isEqualTo(UPDATED_USER_AGENT);
        assertThat(testContactForm.getSource()).isEqualTo(UPDATED_SOURCE);
        assertThat(testContactForm.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testContactForm.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void patchNonExistingContactForm() throws Exception {
        int databaseSizeBeforeUpdate = contactFormRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        contactForm.setId(count.incrementAndGet());

        // Create the ContactForm
        ContactFormDTO contactFormDTO = contactFormMapper.toDto(contactForm);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restContactFormMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, contactFormDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(contactFormDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ContactForm in the database
        List<ContactForm> contactFormList = contactFormRepository.findAll();
        assertThat(contactFormList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchContactForm() throws Exception {
        int databaseSizeBeforeUpdate = contactFormRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        contactForm.setId(count.incrementAndGet());

        // Create the ContactForm
        ContactFormDTO contactFormDTO = contactFormMapper.toDto(contactForm);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restContactFormMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(contactFormDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ContactForm in the database
        List<ContactForm> contactFormList = contactFormRepository.findAll();
        assertThat(contactFormList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamContactForm() throws Exception {
        int databaseSizeBeforeUpdate = contactFormRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        contactForm.setId(count.incrementAndGet());

        // Create the ContactForm
        ContactFormDTO contactFormDTO = contactFormMapper.toDto(contactForm);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restContactFormMockMvc
            .perform(
                patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(TestUtil.convertObjectToJsonBytes(contactFormDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the ContactForm in the database
        List<ContactForm> contactFormList = contactFormRepository.findAll();
        assertThat(contactFormList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteContactForm() throws Exception {
        // Initialize the database
        contactFormRepository.saveAndFlush(contactForm);
        contactFormRepository.save(contactForm);
        contactFormSearchRepository.save(contactForm);

        int databaseSizeBeforeDelete = contactFormRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the contactForm
        restContactFormMockMvc
            .perform(delete(ENTITY_API_URL_ID, contactForm.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<ContactForm> contactFormList = contactFormRepository.findAll();
        assertThat(contactFormList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(contactFormSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchContactForm() throws Exception {
        // Initialize the database
        contactForm = contactFormRepository.saveAndFlush(contactForm);
        contactFormSearchRepository.save(contactForm);

        // Search the contactForm
        restContactFormMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + contactForm.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(contactForm.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)))
            .andExpect(jsonPath("$.[*].phone").value(hasItem(DEFAULT_PHONE)))
            .andExpect(jsonPath("$.[*].subject").value(hasItem(DEFAULT_SUBJECT)))
            .andExpect(jsonPath("$.[*].message").value(hasItem(DEFAULT_MESSAGE.toString())))
            .andExpect(jsonPath("$.[*].type").value(hasItem(DEFAULT_TYPE.toString())))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].priority").value(hasItem(DEFAULT_PRIORITY.toString())))
            .andExpect(jsonPath("$.[*].submittedAt").value(hasItem(DEFAULT_SUBMITTED_AT.toString())))
            .andExpect(jsonPath("$.[*].respondedAt").value(hasItem(DEFAULT_RESPONDED_AT.toString())))
            .andExpect(jsonPath("$.[*].response").value(hasItem(DEFAULT_RESPONSE.toString())))
            .andExpect(jsonPath("$.[*].ipAddress").value(hasItem(DEFAULT_IP_ADDRESS)))
            .andExpect(jsonPath("$.[*].userAgent").value(hasItem(DEFAULT_USER_AGENT)))
            .andExpect(jsonPath("$.[*].source").value(hasItem(DEFAULT_SOURCE)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }
}
