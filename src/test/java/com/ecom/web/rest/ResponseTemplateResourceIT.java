package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.ResponseTemplate;
import com.ecom.domain.User;
import com.ecom.domain.enumeration.SupportCategory;
import com.ecom.domain.enumeration.TemplateType;
import com.ecom.repository.ResponseTemplateRepository;
import com.ecom.repository.search.ResponseTemplateSearchRepository;
import com.ecom.service.dto.ResponseTemplateDTO;
import com.ecom.service.mapper.ResponseTemplateMapper;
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
 * Integration tests for the {@link ResponseTemplateResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ResponseTemplateResourceIT {

    private static final String DEFAULT_TEMPLATE_NAME = "AAAAAAAAAA";
    private static final String UPDATED_TEMPLATE_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_SUBJECT = "AAAAAAAAAA";
    private static final String UPDATED_SUBJECT = "BBBBBBBBBB";

    private static final String DEFAULT_CONTENT = "AAAAAAAAAA";
    private static final String UPDATED_CONTENT = "BBBBBBBBBB";

    private static final TemplateType DEFAULT_TEMPLATE_TYPE = TemplateType.EMAIL_RESPONSE;
    private static final TemplateType UPDATED_TEMPLATE_TYPE = TemplateType.CHAT_RESPONSE;

    private static final SupportCategory DEFAULT_CATEGORY = SupportCategory.PRODUCT_INQUIRY;
    private static final SupportCategory UPDATED_CATEGORY = SupportCategory.ORDER_ISSUE;

    private static final String DEFAULT_LANGUAGE = "AAAAAAAAAA";
    private static final String UPDATED_LANGUAGE = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_PUBLIC = false;
    private static final Boolean UPDATED_IS_PUBLIC = true;

    private static final Integer DEFAULT_USAGE_COUNT = 0;
    private static final Integer UPDATED_USAGE_COUNT = 1;

    private static final Instant DEFAULT_LAST_USED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_LAST_USED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_TAGS = "AAAAAAAAAA";
    private static final String UPDATED_TAGS = "BBBBBBBBBB";

    private static final String DEFAULT_VARIABLES = "AAAAAAAAAA";
    private static final String UPDATED_VARIABLES = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_UPDATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_UPDATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/response-templates";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/response-templates";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ResponseTemplateRepository responseTemplateRepository;

    @Autowired
    private ResponseTemplateMapper responseTemplateMapper;

    @Autowired
    private ResponseTemplateSearchRepository responseTemplateSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restResponseTemplateMockMvc;

    private ResponseTemplate responseTemplate;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ResponseTemplate createEntity(EntityManager em) {
        ResponseTemplate responseTemplate = new ResponseTemplate()
            .templateName(DEFAULT_TEMPLATE_NAME)
            .subject(DEFAULT_SUBJECT)
            .content(DEFAULT_CONTENT)
            .templateType(DEFAULT_TEMPLATE_TYPE)
            .category(DEFAULT_CATEGORY)
            .language(DEFAULT_LANGUAGE)
            .isPublic(DEFAULT_IS_PUBLIC)
            .usageCount(DEFAULT_USAGE_COUNT)
            .lastUsedDate(DEFAULT_LAST_USED_DATE)
            .tags(DEFAULT_TAGS)
            .variables(DEFAULT_VARIABLES)
            .isActive(DEFAULT_IS_ACTIVE)
            .createdDate(DEFAULT_CREATED_DATE)
            .updatedDate(DEFAULT_UPDATED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        responseTemplate.setCreatedBy(user);
        return responseTemplate;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ResponseTemplate createUpdatedEntity(EntityManager em) {
        ResponseTemplate responseTemplate = new ResponseTemplate()
            .templateName(UPDATED_TEMPLATE_NAME)
            .subject(UPDATED_SUBJECT)
            .content(UPDATED_CONTENT)
            .templateType(UPDATED_TEMPLATE_TYPE)
            .category(UPDATED_CATEGORY)
            .language(UPDATED_LANGUAGE)
            .isPublic(UPDATED_IS_PUBLIC)
            .usageCount(UPDATED_USAGE_COUNT)
            .lastUsedDate(UPDATED_LAST_USED_DATE)
            .tags(UPDATED_TAGS)
            .variables(UPDATED_VARIABLES)
            .isActive(UPDATED_IS_ACTIVE)
            .createdDate(UPDATED_CREATED_DATE)
            .updatedDate(UPDATED_UPDATED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        responseTemplate.setCreatedBy(user);
        return responseTemplate;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        responseTemplateSearchRepository.deleteAll();
        assertThat(responseTemplateSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        responseTemplate = createEntity(em);
    }

    @Test
    @Transactional
    void createResponseTemplate() throws Exception {
        int databaseSizeBeforeCreate = responseTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        // Create the ResponseTemplate
        ResponseTemplateDTO responseTemplateDTO = responseTemplateMapper.toDto(responseTemplate);
        restResponseTemplateMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(responseTemplateDTO))
            )
            .andExpect(status().isCreated());

        // Validate the ResponseTemplate in the database
        List<ResponseTemplate> responseTemplateList = responseTemplateRepository.findAll();
        assertThat(responseTemplateList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        ResponseTemplate testResponseTemplate = responseTemplateList.get(responseTemplateList.size() - 1);
        assertThat(testResponseTemplate.getTemplateName()).isEqualTo(DEFAULT_TEMPLATE_NAME);
        assertThat(testResponseTemplate.getSubject()).isEqualTo(DEFAULT_SUBJECT);
        assertThat(testResponseTemplate.getContent()).isEqualTo(DEFAULT_CONTENT);
        assertThat(testResponseTemplate.getTemplateType()).isEqualTo(DEFAULT_TEMPLATE_TYPE);
        assertThat(testResponseTemplate.getCategory()).isEqualTo(DEFAULT_CATEGORY);
        assertThat(testResponseTemplate.getLanguage()).isEqualTo(DEFAULT_LANGUAGE);
        assertThat(testResponseTemplate.getIsPublic()).isEqualTo(DEFAULT_IS_PUBLIC);
        assertThat(testResponseTemplate.getUsageCount()).isEqualTo(DEFAULT_USAGE_COUNT);
        assertThat(testResponseTemplate.getLastUsedDate()).isEqualTo(DEFAULT_LAST_USED_DATE);
        assertThat(testResponseTemplate.getTags()).isEqualTo(DEFAULT_TAGS);
        assertThat(testResponseTemplate.getVariables()).isEqualTo(DEFAULT_VARIABLES);
        assertThat(testResponseTemplate.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testResponseTemplate.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testResponseTemplate.getUpdatedDate()).isEqualTo(DEFAULT_UPDATED_DATE);
    }

    @Test
    @Transactional
    void createResponseTemplateWithExistingId() throws Exception {
        // Create the ResponseTemplate with an existing ID
        responseTemplate.setId(1L);
        ResponseTemplateDTO responseTemplateDTO = responseTemplateMapper.toDto(responseTemplate);

        int databaseSizeBeforeCreate = responseTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restResponseTemplateMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(responseTemplateDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ResponseTemplate in the database
        List<ResponseTemplate> responseTemplateList = responseTemplateRepository.findAll();
        assertThat(responseTemplateList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkTemplateNameIsRequired() throws Exception {
        int databaseSizeBeforeTest = responseTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        // set the field null
        responseTemplate.setTemplateName(null);

        // Create the ResponseTemplate, which fails.
        ResponseTemplateDTO responseTemplateDTO = responseTemplateMapper.toDto(responseTemplate);

        restResponseTemplateMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(responseTemplateDTO))
            )
            .andExpect(status().isBadRequest());

        List<ResponseTemplate> responseTemplateList = responseTemplateRepository.findAll();
        assertThat(responseTemplateList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkContentIsRequired() throws Exception {
        int databaseSizeBeforeTest = responseTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        // set the field null
        responseTemplate.setContent(null);

        // Create the ResponseTemplate, which fails.
        ResponseTemplateDTO responseTemplateDTO = responseTemplateMapper.toDto(responseTemplate);

        restResponseTemplateMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(responseTemplateDTO))
            )
            .andExpect(status().isBadRequest());

        List<ResponseTemplate> responseTemplateList = responseTemplateRepository.findAll();
        assertThat(responseTemplateList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkTemplateTypeIsRequired() throws Exception {
        int databaseSizeBeforeTest = responseTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        // set the field null
        responseTemplate.setTemplateType(null);

        // Create the ResponseTemplate, which fails.
        ResponseTemplateDTO responseTemplateDTO = responseTemplateMapper.toDto(responseTemplate);

        restResponseTemplateMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(responseTemplateDTO))
            )
            .andExpect(status().isBadRequest());

        List<ResponseTemplate> responseTemplateList = responseTemplateRepository.findAll();
        assertThat(responseTemplateList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCategoryIsRequired() throws Exception {
        int databaseSizeBeforeTest = responseTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        // set the field null
        responseTemplate.setCategory(null);

        // Create the ResponseTemplate, which fails.
        ResponseTemplateDTO responseTemplateDTO = responseTemplateMapper.toDto(responseTemplate);

        restResponseTemplateMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(responseTemplateDTO))
            )
            .andExpect(status().isBadRequest());

        List<ResponseTemplate> responseTemplateList = responseTemplateRepository.findAll();
        assertThat(responseTemplateList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsPublicIsRequired() throws Exception {
        int databaseSizeBeforeTest = responseTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        // set the field null
        responseTemplate.setIsPublic(null);

        // Create the ResponseTemplate, which fails.
        ResponseTemplateDTO responseTemplateDTO = responseTemplateMapper.toDto(responseTemplate);

        restResponseTemplateMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(responseTemplateDTO))
            )
            .andExpect(status().isBadRequest());

        List<ResponseTemplate> responseTemplateList = responseTemplateRepository.findAll();
        assertThat(responseTemplateList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = responseTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        // set the field null
        responseTemplate.setIsActive(null);

        // Create the ResponseTemplate, which fails.
        ResponseTemplateDTO responseTemplateDTO = responseTemplateMapper.toDto(responseTemplate);

        restResponseTemplateMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(responseTemplateDTO))
            )
            .andExpect(status().isBadRequest());

        List<ResponseTemplate> responseTemplateList = responseTemplateRepository.findAll();
        assertThat(responseTemplateList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = responseTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        // set the field null
        responseTemplate.setCreatedDate(null);

        // Create the ResponseTemplate, which fails.
        ResponseTemplateDTO responseTemplateDTO = responseTemplateMapper.toDto(responseTemplate);

        restResponseTemplateMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(responseTemplateDTO))
            )
            .andExpect(status().isBadRequest());

        List<ResponseTemplate> responseTemplateList = responseTemplateRepository.findAll();
        assertThat(responseTemplateList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllResponseTemplates() throws Exception {
        // Initialize the database
        responseTemplateRepository.saveAndFlush(responseTemplate);

        // Get all the responseTemplateList
        restResponseTemplateMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(responseTemplate.getId().intValue())))
            .andExpect(jsonPath("$.[*].templateName").value(hasItem(DEFAULT_TEMPLATE_NAME)))
            .andExpect(jsonPath("$.[*].subject").value(hasItem(DEFAULT_SUBJECT)))
            .andExpect(jsonPath("$.[*].content").value(hasItem(DEFAULT_CONTENT)))
            .andExpect(jsonPath("$.[*].templateType").value(hasItem(DEFAULT_TEMPLATE_TYPE.toString())))
            .andExpect(jsonPath("$.[*].category").value(hasItem(DEFAULT_CATEGORY.toString())))
            .andExpect(jsonPath("$.[*].language").value(hasItem(DEFAULT_LANGUAGE)))
            .andExpect(jsonPath("$.[*].isPublic").value(hasItem(DEFAULT_IS_PUBLIC.booleanValue())))
            .andExpect(jsonPath("$.[*].usageCount").value(hasItem(DEFAULT_USAGE_COUNT)))
            .andExpect(jsonPath("$.[*].lastUsedDate").value(hasItem(DEFAULT_LAST_USED_DATE.toString())))
            .andExpect(jsonPath("$.[*].tags").value(hasItem(DEFAULT_TAGS)))
            .andExpect(jsonPath("$.[*].variables").value(hasItem(DEFAULT_VARIABLES)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].updatedDate").value(hasItem(DEFAULT_UPDATED_DATE.toString())));
    }

    @Test
    @Transactional
    void getResponseTemplate() throws Exception {
        // Initialize the database
        responseTemplateRepository.saveAndFlush(responseTemplate);

        // Get the responseTemplate
        restResponseTemplateMockMvc
            .perform(get(ENTITY_API_URL_ID, responseTemplate.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(responseTemplate.getId().intValue()))
            .andExpect(jsonPath("$.templateName").value(DEFAULT_TEMPLATE_NAME))
            .andExpect(jsonPath("$.subject").value(DEFAULT_SUBJECT))
            .andExpect(jsonPath("$.content").value(DEFAULT_CONTENT))
            .andExpect(jsonPath("$.templateType").value(DEFAULT_TEMPLATE_TYPE.toString()))
            .andExpect(jsonPath("$.category").value(DEFAULT_CATEGORY.toString()))
            .andExpect(jsonPath("$.language").value(DEFAULT_LANGUAGE))
            .andExpect(jsonPath("$.isPublic").value(DEFAULT_IS_PUBLIC.booleanValue()))
            .andExpect(jsonPath("$.usageCount").value(DEFAULT_USAGE_COUNT))
            .andExpect(jsonPath("$.lastUsedDate").value(DEFAULT_LAST_USED_DATE.toString()))
            .andExpect(jsonPath("$.tags").value(DEFAULT_TAGS))
            .andExpect(jsonPath("$.variables").value(DEFAULT_VARIABLES))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.updatedDate").value(DEFAULT_UPDATED_DATE.toString()));
    }

    @Test
    @Transactional
    void getNonExistingResponseTemplate() throws Exception {
        // Get the responseTemplate
        restResponseTemplateMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingResponseTemplate() throws Exception {
        // Initialize the database
        responseTemplateRepository.saveAndFlush(responseTemplate);

        int databaseSizeBeforeUpdate = responseTemplateRepository.findAll().size();
        responseTemplateSearchRepository.save(responseTemplate);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());

        // Update the responseTemplate
        ResponseTemplate updatedResponseTemplate = responseTemplateRepository.findById(responseTemplate.getId()).get();
        // Disconnect from session so that the updates on updatedResponseTemplate are not directly saved in db
        em.detach(updatedResponseTemplate);
        updatedResponseTemplate
            .templateName(UPDATED_TEMPLATE_NAME)
            .subject(UPDATED_SUBJECT)
            .content(UPDATED_CONTENT)
            .templateType(UPDATED_TEMPLATE_TYPE)
            .category(UPDATED_CATEGORY)
            .language(UPDATED_LANGUAGE)
            .isPublic(UPDATED_IS_PUBLIC)
            .usageCount(UPDATED_USAGE_COUNT)
            .lastUsedDate(UPDATED_LAST_USED_DATE)
            .tags(UPDATED_TAGS)
            .variables(UPDATED_VARIABLES)
            .isActive(UPDATED_IS_ACTIVE)
            .createdDate(UPDATED_CREATED_DATE)
            .updatedDate(UPDATED_UPDATED_DATE);
        ResponseTemplateDTO responseTemplateDTO = responseTemplateMapper.toDto(updatedResponseTemplate);

        restResponseTemplateMockMvc
            .perform(
                put(ENTITY_API_URL_ID, responseTemplateDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(responseTemplateDTO))
            )
            .andExpect(status().isOk());

        // Validate the ResponseTemplate in the database
        List<ResponseTemplate> responseTemplateList = responseTemplateRepository.findAll();
        assertThat(responseTemplateList).hasSize(databaseSizeBeforeUpdate);
        ResponseTemplate testResponseTemplate = responseTemplateList.get(responseTemplateList.size() - 1);
        assertThat(testResponseTemplate.getTemplateName()).isEqualTo(UPDATED_TEMPLATE_NAME);
        assertThat(testResponseTemplate.getSubject()).isEqualTo(UPDATED_SUBJECT);
        assertThat(testResponseTemplate.getContent()).isEqualTo(UPDATED_CONTENT);
        assertThat(testResponseTemplate.getTemplateType()).isEqualTo(UPDATED_TEMPLATE_TYPE);
        assertThat(testResponseTemplate.getCategory()).isEqualTo(UPDATED_CATEGORY);
        assertThat(testResponseTemplate.getLanguage()).isEqualTo(UPDATED_LANGUAGE);
        assertThat(testResponseTemplate.getIsPublic()).isEqualTo(UPDATED_IS_PUBLIC);
        assertThat(testResponseTemplate.getUsageCount()).isEqualTo(UPDATED_USAGE_COUNT);
        assertThat(testResponseTemplate.getLastUsedDate()).isEqualTo(UPDATED_LAST_USED_DATE);
        assertThat(testResponseTemplate.getTags()).isEqualTo(UPDATED_TAGS);
        assertThat(testResponseTemplate.getVariables()).isEqualTo(UPDATED_VARIABLES);
        assertThat(testResponseTemplate.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testResponseTemplate.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testResponseTemplate.getUpdatedDate()).isEqualTo(UPDATED_UPDATED_DATE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<ResponseTemplate> responseTemplateSearchList = IterableUtils.toList(responseTemplateSearchRepository.findAll());
                ResponseTemplate testResponseTemplateSearch = responseTemplateSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testResponseTemplateSearch.getTemplateName()).isEqualTo(UPDATED_TEMPLATE_NAME);
                assertThat(testResponseTemplateSearch.getSubject()).isEqualTo(UPDATED_SUBJECT);
                assertThat(testResponseTemplateSearch.getContent()).isEqualTo(UPDATED_CONTENT);
                assertThat(testResponseTemplateSearch.getTemplateType()).isEqualTo(UPDATED_TEMPLATE_TYPE);
                assertThat(testResponseTemplateSearch.getCategory()).isEqualTo(UPDATED_CATEGORY);
                assertThat(testResponseTemplateSearch.getLanguage()).isEqualTo(UPDATED_LANGUAGE);
                assertThat(testResponseTemplateSearch.getIsPublic()).isEqualTo(UPDATED_IS_PUBLIC);
                assertThat(testResponseTemplateSearch.getUsageCount()).isEqualTo(UPDATED_USAGE_COUNT);
                assertThat(testResponseTemplateSearch.getLastUsedDate()).isEqualTo(UPDATED_LAST_USED_DATE);
                assertThat(testResponseTemplateSearch.getTags()).isEqualTo(UPDATED_TAGS);
                assertThat(testResponseTemplateSearch.getVariables()).isEqualTo(UPDATED_VARIABLES);
                assertThat(testResponseTemplateSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testResponseTemplateSearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testResponseTemplateSearch.getUpdatedDate()).isEqualTo(UPDATED_UPDATED_DATE);
            });
    }

    @Test
    @Transactional
    void putNonExistingResponseTemplate() throws Exception {
        int databaseSizeBeforeUpdate = responseTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        responseTemplate.setId(count.incrementAndGet());

        // Create the ResponseTemplate
        ResponseTemplateDTO responseTemplateDTO = responseTemplateMapper.toDto(responseTemplate);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restResponseTemplateMockMvc
            .perform(
                put(ENTITY_API_URL_ID, responseTemplateDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(responseTemplateDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ResponseTemplate in the database
        List<ResponseTemplate> responseTemplateList = responseTemplateRepository.findAll();
        assertThat(responseTemplateList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchResponseTemplate() throws Exception {
        int databaseSizeBeforeUpdate = responseTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        responseTemplate.setId(count.incrementAndGet());

        // Create the ResponseTemplate
        ResponseTemplateDTO responseTemplateDTO = responseTemplateMapper.toDto(responseTemplate);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restResponseTemplateMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(responseTemplateDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ResponseTemplate in the database
        List<ResponseTemplate> responseTemplateList = responseTemplateRepository.findAll();
        assertThat(responseTemplateList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamResponseTemplate() throws Exception {
        int databaseSizeBeforeUpdate = responseTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        responseTemplate.setId(count.incrementAndGet());

        // Create the ResponseTemplate
        ResponseTemplateDTO responseTemplateDTO = responseTemplateMapper.toDto(responseTemplate);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restResponseTemplateMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(responseTemplateDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the ResponseTemplate in the database
        List<ResponseTemplate> responseTemplateList = responseTemplateRepository.findAll();
        assertThat(responseTemplateList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateResponseTemplateWithPatch() throws Exception {
        // Initialize the database
        responseTemplateRepository.saveAndFlush(responseTemplate);

        int databaseSizeBeforeUpdate = responseTemplateRepository.findAll().size();

        // Update the responseTemplate using partial update
        ResponseTemplate partialUpdatedResponseTemplate = new ResponseTemplate();
        partialUpdatedResponseTemplate.setId(responseTemplate.getId());

        partialUpdatedResponseTemplate
            .templateType(UPDATED_TEMPLATE_TYPE)
            .language(UPDATED_LANGUAGE)
            .isPublic(UPDATED_IS_PUBLIC)
            .usageCount(UPDATED_USAGE_COUNT)
            .lastUsedDate(UPDATED_LAST_USED_DATE)
            .tags(UPDATED_TAGS)
            .isActive(UPDATED_IS_ACTIVE);

        restResponseTemplateMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedResponseTemplate.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedResponseTemplate))
            )
            .andExpect(status().isOk());

        // Validate the ResponseTemplate in the database
        List<ResponseTemplate> responseTemplateList = responseTemplateRepository.findAll();
        assertThat(responseTemplateList).hasSize(databaseSizeBeforeUpdate);
        ResponseTemplate testResponseTemplate = responseTemplateList.get(responseTemplateList.size() - 1);
        assertThat(testResponseTemplate.getTemplateName()).isEqualTo(DEFAULT_TEMPLATE_NAME);
        assertThat(testResponseTemplate.getSubject()).isEqualTo(DEFAULT_SUBJECT);
        assertThat(testResponseTemplate.getContent()).isEqualTo(DEFAULT_CONTENT);
        assertThat(testResponseTemplate.getTemplateType()).isEqualTo(UPDATED_TEMPLATE_TYPE);
        assertThat(testResponseTemplate.getCategory()).isEqualTo(DEFAULT_CATEGORY);
        assertThat(testResponseTemplate.getLanguage()).isEqualTo(UPDATED_LANGUAGE);
        assertThat(testResponseTemplate.getIsPublic()).isEqualTo(UPDATED_IS_PUBLIC);
        assertThat(testResponseTemplate.getUsageCount()).isEqualTo(UPDATED_USAGE_COUNT);
        assertThat(testResponseTemplate.getLastUsedDate()).isEqualTo(UPDATED_LAST_USED_DATE);
        assertThat(testResponseTemplate.getTags()).isEqualTo(UPDATED_TAGS);
        assertThat(testResponseTemplate.getVariables()).isEqualTo(DEFAULT_VARIABLES);
        assertThat(testResponseTemplate.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testResponseTemplate.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testResponseTemplate.getUpdatedDate()).isEqualTo(DEFAULT_UPDATED_DATE);
    }

    @Test
    @Transactional
    void fullUpdateResponseTemplateWithPatch() throws Exception {
        // Initialize the database
        responseTemplateRepository.saveAndFlush(responseTemplate);

        int databaseSizeBeforeUpdate = responseTemplateRepository.findAll().size();

        // Update the responseTemplate using partial update
        ResponseTemplate partialUpdatedResponseTemplate = new ResponseTemplate();
        partialUpdatedResponseTemplate.setId(responseTemplate.getId());

        partialUpdatedResponseTemplate
            .templateName(UPDATED_TEMPLATE_NAME)
            .subject(UPDATED_SUBJECT)
            .content(UPDATED_CONTENT)
            .templateType(UPDATED_TEMPLATE_TYPE)
            .category(UPDATED_CATEGORY)
            .language(UPDATED_LANGUAGE)
            .isPublic(UPDATED_IS_PUBLIC)
            .usageCount(UPDATED_USAGE_COUNT)
            .lastUsedDate(UPDATED_LAST_USED_DATE)
            .tags(UPDATED_TAGS)
            .variables(UPDATED_VARIABLES)
            .isActive(UPDATED_IS_ACTIVE)
            .createdDate(UPDATED_CREATED_DATE)
            .updatedDate(UPDATED_UPDATED_DATE);

        restResponseTemplateMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedResponseTemplate.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedResponseTemplate))
            )
            .andExpect(status().isOk());

        // Validate the ResponseTemplate in the database
        List<ResponseTemplate> responseTemplateList = responseTemplateRepository.findAll();
        assertThat(responseTemplateList).hasSize(databaseSizeBeforeUpdate);
        ResponseTemplate testResponseTemplate = responseTemplateList.get(responseTemplateList.size() - 1);
        assertThat(testResponseTemplate.getTemplateName()).isEqualTo(UPDATED_TEMPLATE_NAME);
        assertThat(testResponseTemplate.getSubject()).isEqualTo(UPDATED_SUBJECT);
        assertThat(testResponseTemplate.getContent()).isEqualTo(UPDATED_CONTENT);
        assertThat(testResponseTemplate.getTemplateType()).isEqualTo(UPDATED_TEMPLATE_TYPE);
        assertThat(testResponseTemplate.getCategory()).isEqualTo(UPDATED_CATEGORY);
        assertThat(testResponseTemplate.getLanguage()).isEqualTo(UPDATED_LANGUAGE);
        assertThat(testResponseTemplate.getIsPublic()).isEqualTo(UPDATED_IS_PUBLIC);
        assertThat(testResponseTemplate.getUsageCount()).isEqualTo(UPDATED_USAGE_COUNT);
        assertThat(testResponseTemplate.getLastUsedDate()).isEqualTo(UPDATED_LAST_USED_DATE);
        assertThat(testResponseTemplate.getTags()).isEqualTo(UPDATED_TAGS);
        assertThat(testResponseTemplate.getVariables()).isEqualTo(UPDATED_VARIABLES);
        assertThat(testResponseTemplate.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testResponseTemplate.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testResponseTemplate.getUpdatedDate()).isEqualTo(UPDATED_UPDATED_DATE);
    }

    @Test
    @Transactional
    void patchNonExistingResponseTemplate() throws Exception {
        int databaseSizeBeforeUpdate = responseTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        responseTemplate.setId(count.incrementAndGet());

        // Create the ResponseTemplate
        ResponseTemplateDTO responseTemplateDTO = responseTemplateMapper.toDto(responseTemplate);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restResponseTemplateMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, responseTemplateDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(responseTemplateDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ResponseTemplate in the database
        List<ResponseTemplate> responseTemplateList = responseTemplateRepository.findAll();
        assertThat(responseTemplateList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchResponseTemplate() throws Exception {
        int databaseSizeBeforeUpdate = responseTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        responseTemplate.setId(count.incrementAndGet());

        // Create the ResponseTemplate
        ResponseTemplateDTO responseTemplateDTO = responseTemplateMapper.toDto(responseTemplate);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restResponseTemplateMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(responseTemplateDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ResponseTemplate in the database
        List<ResponseTemplate> responseTemplateList = responseTemplateRepository.findAll();
        assertThat(responseTemplateList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamResponseTemplate() throws Exception {
        int databaseSizeBeforeUpdate = responseTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        responseTemplate.setId(count.incrementAndGet());

        // Create the ResponseTemplate
        ResponseTemplateDTO responseTemplateDTO = responseTemplateMapper.toDto(responseTemplate);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restResponseTemplateMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(responseTemplateDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the ResponseTemplate in the database
        List<ResponseTemplate> responseTemplateList = responseTemplateRepository.findAll();
        assertThat(responseTemplateList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteResponseTemplate() throws Exception {
        // Initialize the database
        responseTemplateRepository.saveAndFlush(responseTemplate);
        responseTemplateRepository.save(responseTemplate);
        responseTemplateSearchRepository.save(responseTemplate);

        int databaseSizeBeforeDelete = responseTemplateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the responseTemplate
        restResponseTemplateMockMvc
            .perform(delete(ENTITY_API_URL_ID, responseTemplate.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<ResponseTemplate> responseTemplateList = responseTemplateRepository.findAll();
        assertThat(responseTemplateList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(responseTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchResponseTemplate() throws Exception {
        // Initialize the database
        responseTemplate = responseTemplateRepository.saveAndFlush(responseTemplate);
        responseTemplateSearchRepository.save(responseTemplate);

        // Search the responseTemplate
        restResponseTemplateMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + responseTemplate.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(responseTemplate.getId().intValue())))
            .andExpect(jsonPath("$.[*].templateName").value(hasItem(DEFAULT_TEMPLATE_NAME)))
            .andExpect(jsonPath("$.[*].subject").value(hasItem(DEFAULT_SUBJECT)))
            .andExpect(jsonPath("$.[*].content").value(hasItem(DEFAULT_CONTENT)))
            .andExpect(jsonPath("$.[*].templateType").value(hasItem(DEFAULT_TEMPLATE_TYPE.toString())))
            .andExpect(jsonPath("$.[*].category").value(hasItem(DEFAULT_CATEGORY.toString())))
            .andExpect(jsonPath("$.[*].language").value(hasItem(DEFAULT_LANGUAGE)))
            .andExpect(jsonPath("$.[*].isPublic").value(hasItem(DEFAULT_IS_PUBLIC.booleanValue())))
            .andExpect(jsonPath("$.[*].usageCount").value(hasItem(DEFAULT_USAGE_COUNT)))
            .andExpect(jsonPath("$.[*].lastUsedDate").value(hasItem(DEFAULT_LAST_USED_DATE.toString())))
            .andExpect(jsonPath("$.[*].tags").value(hasItem(DEFAULT_TAGS)))
            .andExpect(jsonPath("$.[*].variables").value(hasItem(DEFAULT_VARIABLES)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].updatedDate").value(hasItem(DEFAULT_UPDATED_DATE.toString())));
    }
}
