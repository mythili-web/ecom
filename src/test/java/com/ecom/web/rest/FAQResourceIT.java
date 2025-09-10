package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.FAQ;
import com.ecom.repository.FAQRepository;
import com.ecom.repository.search.FAQSearchRepository;
import com.ecom.service.dto.FAQDTO;
import com.ecom.service.mapper.FAQMapper;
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
 * Integration tests for the {@link FAQResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class FAQResourceIT {

    private static final String DEFAULT_QUESTION = "AAAAAAAAAA";
    private static final String UPDATED_QUESTION = "BBBBBBBBBB";

    private static final String DEFAULT_ANSWER = "AAAAAAAAAA";
    private static final String UPDATED_ANSWER = "BBBBBBBBBB";

    private static final String DEFAULT_CATEGORY = "AAAAAAAAAA";
    private static final String UPDATED_CATEGORY = "BBBBBBBBBB";

    private static final String DEFAULT_TAGS = "AAAAAAAAAA";
    private static final String UPDATED_TAGS = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final Integer DEFAULT_VIEW_COUNT = 0;
    private static final Integer UPDATED_VIEW_COUNT = 1;

    private static final Integer DEFAULT_HELPFUL_COUNT = 0;
    private static final Integer UPDATED_HELPFUL_COUNT = 1;

    private static final Integer DEFAULT_SORT_ORDER = 1;
    private static final Integer UPDATED_SORT_ORDER = 2;

    private static final String DEFAULT_LANGUAGE = "AAAAA";
    private static final String UPDATED_LANGUAGE = "BBBBB";

    private static final String ENTITY_API_URL = "/api/faqs";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/faqs";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private FAQRepository fAQRepository;

    @Autowired
    private FAQMapper fAQMapper;

    @Autowired
    private FAQSearchRepository fAQSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restFAQMockMvc;

    private FAQ fAQ;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static FAQ createEntity(EntityManager em) {
        FAQ fAQ = new FAQ()
            .question(DEFAULT_QUESTION)
            .answer(DEFAULT_ANSWER)
            .category(DEFAULT_CATEGORY)
            .tags(DEFAULT_TAGS)
            .isActive(DEFAULT_IS_ACTIVE)
            .viewCount(DEFAULT_VIEW_COUNT)
            .helpfulCount(DEFAULT_HELPFUL_COUNT)
            .sortOrder(DEFAULT_SORT_ORDER)
            .language(DEFAULT_LANGUAGE);
        return fAQ;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static FAQ createUpdatedEntity(EntityManager em) {
        FAQ fAQ = new FAQ()
            .question(UPDATED_QUESTION)
            .answer(UPDATED_ANSWER)
            .category(UPDATED_CATEGORY)
            .tags(UPDATED_TAGS)
            .isActive(UPDATED_IS_ACTIVE)
            .viewCount(UPDATED_VIEW_COUNT)
            .helpfulCount(UPDATED_HELPFUL_COUNT)
            .sortOrder(UPDATED_SORT_ORDER)
            .language(UPDATED_LANGUAGE);
        return fAQ;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        fAQSearchRepository.deleteAll();
        assertThat(fAQSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        fAQ = createEntity(em);
    }

    @Test
    @Transactional
    void createFAQ() throws Exception {
        int databaseSizeBeforeCreate = fAQRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(fAQSearchRepository.findAll());
        // Create the FAQ
        FAQDTO fAQDTO = fAQMapper.toDto(fAQ);
        restFAQMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(fAQDTO)))
            .andExpect(status().isCreated());

        // Validate the FAQ in the database
        List<FAQ> fAQList = fAQRepository.findAll();
        assertThat(fAQList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(fAQSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        FAQ testFAQ = fAQList.get(fAQList.size() - 1);
        assertThat(testFAQ.getQuestion()).isEqualTo(DEFAULT_QUESTION);
        assertThat(testFAQ.getAnswer()).isEqualTo(DEFAULT_ANSWER);
        assertThat(testFAQ.getCategory()).isEqualTo(DEFAULT_CATEGORY);
        assertThat(testFAQ.getTags()).isEqualTo(DEFAULT_TAGS);
        assertThat(testFAQ.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testFAQ.getViewCount()).isEqualTo(DEFAULT_VIEW_COUNT);
        assertThat(testFAQ.getHelpfulCount()).isEqualTo(DEFAULT_HELPFUL_COUNT);
        assertThat(testFAQ.getSortOrder()).isEqualTo(DEFAULT_SORT_ORDER);
        assertThat(testFAQ.getLanguage()).isEqualTo(DEFAULT_LANGUAGE);
    }

    @Test
    @Transactional
    void createFAQWithExistingId() throws Exception {
        // Create the FAQ with an existing ID
        fAQ.setId(1L);
        FAQDTO fAQDTO = fAQMapper.toDto(fAQ);

        int databaseSizeBeforeCreate = fAQRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(fAQSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restFAQMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(fAQDTO)))
            .andExpect(status().isBadRequest());

        // Validate the FAQ in the database
        List<FAQ> fAQList = fAQRepository.findAll();
        assertThat(fAQList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(fAQSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkQuestionIsRequired() throws Exception {
        int databaseSizeBeforeTest = fAQRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(fAQSearchRepository.findAll());
        // set the field null
        fAQ.setQuestion(null);

        // Create the FAQ, which fails.
        FAQDTO fAQDTO = fAQMapper.toDto(fAQ);

        restFAQMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(fAQDTO)))
            .andExpect(status().isBadRequest());

        List<FAQ> fAQList = fAQRepository.findAll();
        assertThat(fAQList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(fAQSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = fAQRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(fAQSearchRepository.findAll());
        // set the field null
        fAQ.setIsActive(null);

        // Create the FAQ, which fails.
        FAQDTO fAQDTO = fAQMapper.toDto(fAQ);

        restFAQMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(fAQDTO)))
            .andExpect(status().isBadRequest());

        List<FAQ> fAQList = fAQRepository.findAll();
        assertThat(fAQList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(fAQSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllFAQS() throws Exception {
        // Initialize the database
        fAQRepository.saveAndFlush(fAQ);

        // Get all the fAQList
        restFAQMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(fAQ.getId().intValue())))
            .andExpect(jsonPath("$.[*].question").value(hasItem(DEFAULT_QUESTION)))
            .andExpect(jsonPath("$.[*].answer").value(hasItem(DEFAULT_ANSWER.toString())))
            .andExpect(jsonPath("$.[*].category").value(hasItem(DEFAULT_CATEGORY)))
            .andExpect(jsonPath("$.[*].tags").value(hasItem(DEFAULT_TAGS)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].viewCount").value(hasItem(DEFAULT_VIEW_COUNT)))
            .andExpect(jsonPath("$.[*].helpfulCount").value(hasItem(DEFAULT_HELPFUL_COUNT)))
            .andExpect(jsonPath("$.[*].sortOrder").value(hasItem(DEFAULT_SORT_ORDER)))
            .andExpect(jsonPath("$.[*].language").value(hasItem(DEFAULT_LANGUAGE)));
    }

    @Test
    @Transactional
    void getFAQ() throws Exception {
        // Initialize the database
        fAQRepository.saveAndFlush(fAQ);

        // Get the fAQ
        restFAQMockMvc
            .perform(get(ENTITY_API_URL_ID, fAQ.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(fAQ.getId().intValue()))
            .andExpect(jsonPath("$.question").value(DEFAULT_QUESTION))
            .andExpect(jsonPath("$.answer").value(DEFAULT_ANSWER.toString()))
            .andExpect(jsonPath("$.category").value(DEFAULT_CATEGORY))
            .andExpect(jsonPath("$.tags").value(DEFAULT_TAGS))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.viewCount").value(DEFAULT_VIEW_COUNT))
            .andExpect(jsonPath("$.helpfulCount").value(DEFAULT_HELPFUL_COUNT))
            .andExpect(jsonPath("$.sortOrder").value(DEFAULT_SORT_ORDER))
            .andExpect(jsonPath("$.language").value(DEFAULT_LANGUAGE));
    }

    @Test
    @Transactional
    void getNonExistingFAQ() throws Exception {
        // Get the fAQ
        restFAQMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingFAQ() throws Exception {
        // Initialize the database
        fAQRepository.saveAndFlush(fAQ);

        int databaseSizeBeforeUpdate = fAQRepository.findAll().size();
        fAQSearchRepository.save(fAQ);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(fAQSearchRepository.findAll());

        // Update the fAQ
        FAQ updatedFAQ = fAQRepository.findById(fAQ.getId()).get();
        // Disconnect from session so that the updates on updatedFAQ are not directly saved in db
        em.detach(updatedFAQ);
        updatedFAQ
            .question(UPDATED_QUESTION)
            .answer(UPDATED_ANSWER)
            .category(UPDATED_CATEGORY)
            .tags(UPDATED_TAGS)
            .isActive(UPDATED_IS_ACTIVE)
            .viewCount(UPDATED_VIEW_COUNT)
            .helpfulCount(UPDATED_HELPFUL_COUNT)
            .sortOrder(UPDATED_SORT_ORDER)
            .language(UPDATED_LANGUAGE);
        FAQDTO fAQDTO = fAQMapper.toDto(updatedFAQ);

        restFAQMockMvc
            .perform(
                put(ENTITY_API_URL_ID, fAQDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(fAQDTO))
            )
            .andExpect(status().isOk());

        // Validate the FAQ in the database
        List<FAQ> fAQList = fAQRepository.findAll();
        assertThat(fAQList).hasSize(databaseSizeBeforeUpdate);
        FAQ testFAQ = fAQList.get(fAQList.size() - 1);
        assertThat(testFAQ.getQuestion()).isEqualTo(UPDATED_QUESTION);
        assertThat(testFAQ.getAnswer()).isEqualTo(UPDATED_ANSWER);
        assertThat(testFAQ.getCategory()).isEqualTo(UPDATED_CATEGORY);
        assertThat(testFAQ.getTags()).isEqualTo(UPDATED_TAGS);
        assertThat(testFAQ.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testFAQ.getViewCount()).isEqualTo(UPDATED_VIEW_COUNT);
        assertThat(testFAQ.getHelpfulCount()).isEqualTo(UPDATED_HELPFUL_COUNT);
        assertThat(testFAQ.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
        assertThat(testFAQ.getLanguage()).isEqualTo(UPDATED_LANGUAGE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(fAQSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<FAQ> fAQSearchList = IterableUtils.toList(fAQSearchRepository.findAll());
                FAQ testFAQSearch = fAQSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testFAQSearch.getQuestion()).isEqualTo(UPDATED_QUESTION);
                assertThat(testFAQSearch.getAnswer()).isEqualTo(UPDATED_ANSWER);
                assertThat(testFAQSearch.getCategory()).isEqualTo(UPDATED_CATEGORY);
                assertThat(testFAQSearch.getTags()).isEqualTo(UPDATED_TAGS);
                assertThat(testFAQSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testFAQSearch.getViewCount()).isEqualTo(UPDATED_VIEW_COUNT);
                assertThat(testFAQSearch.getHelpfulCount()).isEqualTo(UPDATED_HELPFUL_COUNT);
                assertThat(testFAQSearch.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
                assertThat(testFAQSearch.getLanguage()).isEqualTo(UPDATED_LANGUAGE);
            });
    }

    @Test
    @Transactional
    void putNonExistingFAQ() throws Exception {
        int databaseSizeBeforeUpdate = fAQRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(fAQSearchRepository.findAll());
        fAQ.setId(count.incrementAndGet());

        // Create the FAQ
        FAQDTO fAQDTO = fAQMapper.toDto(fAQ);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restFAQMockMvc
            .perform(
                put(ENTITY_API_URL_ID, fAQDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(fAQDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the FAQ in the database
        List<FAQ> fAQList = fAQRepository.findAll();
        assertThat(fAQList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(fAQSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchFAQ() throws Exception {
        int databaseSizeBeforeUpdate = fAQRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(fAQSearchRepository.findAll());
        fAQ.setId(count.incrementAndGet());

        // Create the FAQ
        FAQDTO fAQDTO = fAQMapper.toDto(fAQ);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restFAQMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(fAQDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the FAQ in the database
        List<FAQ> fAQList = fAQRepository.findAll();
        assertThat(fAQList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(fAQSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamFAQ() throws Exception {
        int databaseSizeBeforeUpdate = fAQRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(fAQSearchRepository.findAll());
        fAQ.setId(count.incrementAndGet());

        // Create the FAQ
        FAQDTO fAQDTO = fAQMapper.toDto(fAQ);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restFAQMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(fAQDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the FAQ in the database
        List<FAQ> fAQList = fAQRepository.findAll();
        assertThat(fAQList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(fAQSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateFAQWithPatch() throws Exception {
        // Initialize the database
        fAQRepository.saveAndFlush(fAQ);

        int databaseSizeBeforeUpdate = fAQRepository.findAll().size();

        // Update the fAQ using partial update
        FAQ partialUpdatedFAQ = new FAQ();
        partialUpdatedFAQ.setId(fAQ.getId());

        partialUpdatedFAQ
            .question(UPDATED_QUESTION)
            .category(UPDATED_CATEGORY)
            .isActive(UPDATED_IS_ACTIVE)
            .viewCount(UPDATED_VIEW_COUNT)
            .sortOrder(UPDATED_SORT_ORDER)
            .language(UPDATED_LANGUAGE);

        restFAQMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedFAQ.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedFAQ))
            )
            .andExpect(status().isOk());

        // Validate the FAQ in the database
        List<FAQ> fAQList = fAQRepository.findAll();
        assertThat(fAQList).hasSize(databaseSizeBeforeUpdate);
        FAQ testFAQ = fAQList.get(fAQList.size() - 1);
        assertThat(testFAQ.getQuestion()).isEqualTo(UPDATED_QUESTION);
        assertThat(testFAQ.getAnswer()).isEqualTo(DEFAULT_ANSWER);
        assertThat(testFAQ.getCategory()).isEqualTo(UPDATED_CATEGORY);
        assertThat(testFAQ.getTags()).isEqualTo(DEFAULT_TAGS);
        assertThat(testFAQ.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testFAQ.getViewCount()).isEqualTo(UPDATED_VIEW_COUNT);
        assertThat(testFAQ.getHelpfulCount()).isEqualTo(DEFAULT_HELPFUL_COUNT);
        assertThat(testFAQ.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
        assertThat(testFAQ.getLanguage()).isEqualTo(UPDATED_LANGUAGE);
    }

    @Test
    @Transactional
    void fullUpdateFAQWithPatch() throws Exception {
        // Initialize the database
        fAQRepository.saveAndFlush(fAQ);

        int databaseSizeBeforeUpdate = fAQRepository.findAll().size();

        // Update the fAQ using partial update
        FAQ partialUpdatedFAQ = new FAQ();
        partialUpdatedFAQ.setId(fAQ.getId());

        partialUpdatedFAQ
            .question(UPDATED_QUESTION)
            .answer(UPDATED_ANSWER)
            .category(UPDATED_CATEGORY)
            .tags(UPDATED_TAGS)
            .isActive(UPDATED_IS_ACTIVE)
            .viewCount(UPDATED_VIEW_COUNT)
            .helpfulCount(UPDATED_HELPFUL_COUNT)
            .sortOrder(UPDATED_SORT_ORDER)
            .language(UPDATED_LANGUAGE);

        restFAQMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedFAQ.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedFAQ))
            )
            .andExpect(status().isOk());

        // Validate the FAQ in the database
        List<FAQ> fAQList = fAQRepository.findAll();
        assertThat(fAQList).hasSize(databaseSizeBeforeUpdate);
        FAQ testFAQ = fAQList.get(fAQList.size() - 1);
        assertThat(testFAQ.getQuestion()).isEqualTo(UPDATED_QUESTION);
        assertThat(testFAQ.getAnswer()).isEqualTo(UPDATED_ANSWER);
        assertThat(testFAQ.getCategory()).isEqualTo(UPDATED_CATEGORY);
        assertThat(testFAQ.getTags()).isEqualTo(UPDATED_TAGS);
        assertThat(testFAQ.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testFAQ.getViewCount()).isEqualTo(UPDATED_VIEW_COUNT);
        assertThat(testFAQ.getHelpfulCount()).isEqualTo(UPDATED_HELPFUL_COUNT);
        assertThat(testFAQ.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
        assertThat(testFAQ.getLanguage()).isEqualTo(UPDATED_LANGUAGE);
    }

    @Test
    @Transactional
    void patchNonExistingFAQ() throws Exception {
        int databaseSizeBeforeUpdate = fAQRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(fAQSearchRepository.findAll());
        fAQ.setId(count.incrementAndGet());

        // Create the FAQ
        FAQDTO fAQDTO = fAQMapper.toDto(fAQ);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restFAQMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, fAQDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(fAQDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the FAQ in the database
        List<FAQ> fAQList = fAQRepository.findAll();
        assertThat(fAQList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(fAQSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchFAQ() throws Exception {
        int databaseSizeBeforeUpdate = fAQRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(fAQSearchRepository.findAll());
        fAQ.setId(count.incrementAndGet());

        // Create the FAQ
        FAQDTO fAQDTO = fAQMapper.toDto(fAQ);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restFAQMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(fAQDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the FAQ in the database
        List<FAQ> fAQList = fAQRepository.findAll();
        assertThat(fAQList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(fAQSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamFAQ() throws Exception {
        int databaseSizeBeforeUpdate = fAQRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(fAQSearchRepository.findAll());
        fAQ.setId(count.incrementAndGet());

        // Create the FAQ
        FAQDTO fAQDTO = fAQMapper.toDto(fAQ);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restFAQMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(TestUtil.convertObjectToJsonBytes(fAQDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the FAQ in the database
        List<FAQ> fAQList = fAQRepository.findAll();
        assertThat(fAQList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(fAQSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteFAQ() throws Exception {
        // Initialize the database
        fAQRepository.saveAndFlush(fAQ);
        fAQRepository.save(fAQ);
        fAQSearchRepository.save(fAQ);

        int databaseSizeBeforeDelete = fAQRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(fAQSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the fAQ
        restFAQMockMvc.perform(delete(ENTITY_API_URL_ID, fAQ.getId()).accept(MediaType.APPLICATION_JSON)).andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<FAQ> fAQList = fAQRepository.findAll();
        assertThat(fAQList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(fAQSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchFAQ() throws Exception {
        // Initialize the database
        fAQ = fAQRepository.saveAndFlush(fAQ);
        fAQSearchRepository.save(fAQ);

        // Search the fAQ
        restFAQMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + fAQ.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(fAQ.getId().intValue())))
            .andExpect(jsonPath("$.[*].question").value(hasItem(DEFAULT_QUESTION)))
            .andExpect(jsonPath("$.[*].answer").value(hasItem(DEFAULT_ANSWER.toString())))
            .andExpect(jsonPath("$.[*].category").value(hasItem(DEFAULT_CATEGORY)))
            .andExpect(jsonPath("$.[*].tags").value(hasItem(DEFAULT_TAGS)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].viewCount").value(hasItem(DEFAULT_VIEW_COUNT)))
            .andExpect(jsonPath("$.[*].helpfulCount").value(hasItem(DEFAULT_HELPFUL_COUNT)))
            .andExpect(jsonPath("$.[*].sortOrder").value(hasItem(DEFAULT_SORT_ORDER)))
            .andExpect(jsonPath("$.[*].language").value(hasItem(DEFAULT_LANGUAGE)));
    }
}
