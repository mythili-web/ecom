package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.ReviewResponse;
import com.ecom.domain.enumeration.ResponderType;
import com.ecom.repository.ReviewResponseRepository;
import com.ecom.repository.search.ReviewResponseSearchRepository;
import com.ecom.service.dto.ReviewResponseDTO;
import com.ecom.service.mapper.ReviewResponseMapper;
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
 * Integration tests for the {@link ReviewResponseResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ReviewResponseResourceIT {

    private static final String DEFAULT_RESPONSE = "AAAAAAAAAA";
    private static final String UPDATED_RESPONSE = "BBBBBBBBBB";

    private static final Instant DEFAULT_RESPONSE_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_RESPONSE_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final ResponderType DEFAULT_RESPONDER_TYPE = ResponderType.VENDOR;
    private static final ResponderType UPDATED_RESPONDER_TYPE = ResponderType.ADMIN;

    private static final Boolean DEFAULT_IS_PUBLIC = false;
    private static final Boolean UPDATED_IS_PUBLIC = true;

    private static final String ENTITY_API_URL = "/api/review-responses";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/review-responses";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ReviewResponseRepository reviewResponseRepository;

    @Autowired
    private ReviewResponseMapper reviewResponseMapper;

    @Autowired
    private ReviewResponseSearchRepository reviewResponseSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restReviewResponseMockMvc;

    private ReviewResponse reviewResponse;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ReviewResponse createEntity(EntityManager em) {
        ReviewResponse reviewResponse = new ReviewResponse()
            .response(DEFAULT_RESPONSE)
            .responseDate(DEFAULT_RESPONSE_DATE)
            .responderType(DEFAULT_RESPONDER_TYPE)
            .isPublic(DEFAULT_IS_PUBLIC);
        return reviewResponse;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ReviewResponse createUpdatedEntity(EntityManager em) {
        ReviewResponse reviewResponse = new ReviewResponse()
            .response(UPDATED_RESPONSE)
            .responseDate(UPDATED_RESPONSE_DATE)
            .responderType(UPDATED_RESPONDER_TYPE)
            .isPublic(UPDATED_IS_PUBLIC);
        return reviewResponse;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        reviewResponseSearchRepository.deleteAll();
        assertThat(reviewResponseSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        reviewResponse = createEntity(em);
    }

    @Test
    @Transactional
    void createReviewResponse() throws Exception {
        int databaseSizeBeforeCreate = reviewResponseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(reviewResponseSearchRepository.findAll());
        // Create the ReviewResponse
        ReviewResponseDTO reviewResponseDTO = reviewResponseMapper.toDto(reviewResponse);
        restReviewResponseMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(reviewResponseDTO))
            )
            .andExpect(status().isCreated());

        // Validate the ReviewResponse in the database
        List<ReviewResponse> reviewResponseList = reviewResponseRepository.findAll();
        assertThat(reviewResponseList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(reviewResponseSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        ReviewResponse testReviewResponse = reviewResponseList.get(reviewResponseList.size() - 1);
        assertThat(testReviewResponse.getResponse()).isEqualTo(DEFAULT_RESPONSE);
        assertThat(testReviewResponse.getResponseDate()).isEqualTo(DEFAULT_RESPONSE_DATE);
        assertThat(testReviewResponse.getResponderType()).isEqualTo(DEFAULT_RESPONDER_TYPE);
        assertThat(testReviewResponse.getIsPublic()).isEqualTo(DEFAULT_IS_PUBLIC);
    }

    @Test
    @Transactional
    void createReviewResponseWithExistingId() throws Exception {
        // Create the ReviewResponse with an existing ID
        reviewResponse.setId(1L);
        ReviewResponseDTO reviewResponseDTO = reviewResponseMapper.toDto(reviewResponse);

        int databaseSizeBeforeCreate = reviewResponseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(reviewResponseSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restReviewResponseMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(reviewResponseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReviewResponse in the database
        List<ReviewResponse> reviewResponseList = reviewResponseRepository.findAll();
        assertThat(reviewResponseList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(reviewResponseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkResponseDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = reviewResponseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(reviewResponseSearchRepository.findAll());
        // set the field null
        reviewResponse.setResponseDate(null);

        // Create the ReviewResponse, which fails.
        ReviewResponseDTO reviewResponseDTO = reviewResponseMapper.toDto(reviewResponse);

        restReviewResponseMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(reviewResponseDTO))
            )
            .andExpect(status().isBadRequest());

        List<ReviewResponse> reviewResponseList = reviewResponseRepository.findAll();
        assertThat(reviewResponseList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(reviewResponseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkResponderTypeIsRequired() throws Exception {
        int databaseSizeBeforeTest = reviewResponseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(reviewResponseSearchRepository.findAll());
        // set the field null
        reviewResponse.setResponderType(null);

        // Create the ReviewResponse, which fails.
        ReviewResponseDTO reviewResponseDTO = reviewResponseMapper.toDto(reviewResponse);

        restReviewResponseMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(reviewResponseDTO))
            )
            .andExpect(status().isBadRequest());

        List<ReviewResponse> reviewResponseList = reviewResponseRepository.findAll();
        assertThat(reviewResponseList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(reviewResponseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllReviewResponses() throws Exception {
        // Initialize the database
        reviewResponseRepository.saveAndFlush(reviewResponse);

        // Get all the reviewResponseList
        restReviewResponseMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(reviewResponse.getId().intValue())))
            .andExpect(jsonPath("$.[*].response").value(hasItem(DEFAULT_RESPONSE.toString())))
            .andExpect(jsonPath("$.[*].responseDate").value(hasItem(DEFAULT_RESPONSE_DATE.toString())))
            .andExpect(jsonPath("$.[*].responderType").value(hasItem(DEFAULT_RESPONDER_TYPE.toString())))
            .andExpect(jsonPath("$.[*].isPublic").value(hasItem(DEFAULT_IS_PUBLIC.booleanValue())));
    }

    @Test
    @Transactional
    void getReviewResponse() throws Exception {
        // Initialize the database
        reviewResponseRepository.saveAndFlush(reviewResponse);

        // Get the reviewResponse
        restReviewResponseMockMvc
            .perform(get(ENTITY_API_URL_ID, reviewResponse.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(reviewResponse.getId().intValue()))
            .andExpect(jsonPath("$.response").value(DEFAULT_RESPONSE.toString()))
            .andExpect(jsonPath("$.responseDate").value(DEFAULT_RESPONSE_DATE.toString()))
            .andExpect(jsonPath("$.responderType").value(DEFAULT_RESPONDER_TYPE.toString()))
            .andExpect(jsonPath("$.isPublic").value(DEFAULT_IS_PUBLIC.booleanValue()));
    }

    @Test
    @Transactional
    void getNonExistingReviewResponse() throws Exception {
        // Get the reviewResponse
        restReviewResponseMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingReviewResponse() throws Exception {
        // Initialize the database
        reviewResponseRepository.saveAndFlush(reviewResponse);

        int databaseSizeBeforeUpdate = reviewResponseRepository.findAll().size();
        reviewResponseSearchRepository.save(reviewResponse);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(reviewResponseSearchRepository.findAll());

        // Update the reviewResponse
        ReviewResponse updatedReviewResponse = reviewResponseRepository.findById(reviewResponse.getId()).get();
        // Disconnect from session so that the updates on updatedReviewResponse are not directly saved in db
        em.detach(updatedReviewResponse);
        updatedReviewResponse
            .response(UPDATED_RESPONSE)
            .responseDate(UPDATED_RESPONSE_DATE)
            .responderType(UPDATED_RESPONDER_TYPE)
            .isPublic(UPDATED_IS_PUBLIC);
        ReviewResponseDTO reviewResponseDTO = reviewResponseMapper.toDto(updatedReviewResponse);

        restReviewResponseMockMvc
            .perform(
                put(ENTITY_API_URL_ID, reviewResponseDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(reviewResponseDTO))
            )
            .andExpect(status().isOk());

        // Validate the ReviewResponse in the database
        List<ReviewResponse> reviewResponseList = reviewResponseRepository.findAll();
        assertThat(reviewResponseList).hasSize(databaseSizeBeforeUpdate);
        ReviewResponse testReviewResponse = reviewResponseList.get(reviewResponseList.size() - 1);
        assertThat(testReviewResponse.getResponse()).isEqualTo(UPDATED_RESPONSE);
        assertThat(testReviewResponse.getResponseDate()).isEqualTo(UPDATED_RESPONSE_DATE);
        assertThat(testReviewResponse.getResponderType()).isEqualTo(UPDATED_RESPONDER_TYPE);
        assertThat(testReviewResponse.getIsPublic()).isEqualTo(UPDATED_IS_PUBLIC);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(reviewResponseSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<ReviewResponse> reviewResponseSearchList = IterableUtils.toList(reviewResponseSearchRepository.findAll());
                ReviewResponse testReviewResponseSearch = reviewResponseSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testReviewResponseSearch.getResponse()).isEqualTo(UPDATED_RESPONSE);
                assertThat(testReviewResponseSearch.getResponseDate()).isEqualTo(UPDATED_RESPONSE_DATE);
                assertThat(testReviewResponseSearch.getResponderType()).isEqualTo(UPDATED_RESPONDER_TYPE);
                assertThat(testReviewResponseSearch.getIsPublic()).isEqualTo(UPDATED_IS_PUBLIC);
            });
    }

    @Test
    @Transactional
    void putNonExistingReviewResponse() throws Exception {
        int databaseSizeBeforeUpdate = reviewResponseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(reviewResponseSearchRepository.findAll());
        reviewResponse.setId(count.incrementAndGet());

        // Create the ReviewResponse
        ReviewResponseDTO reviewResponseDTO = reviewResponseMapper.toDto(reviewResponse);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restReviewResponseMockMvc
            .perform(
                put(ENTITY_API_URL_ID, reviewResponseDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(reviewResponseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReviewResponse in the database
        List<ReviewResponse> reviewResponseList = reviewResponseRepository.findAll();
        assertThat(reviewResponseList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(reviewResponseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchReviewResponse() throws Exception {
        int databaseSizeBeforeUpdate = reviewResponseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(reviewResponseSearchRepository.findAll());
        reviewResponse.setId(count.incrementAndGet());

        // Create the ReviewResponse
        ReviewResponseDTO reviewResponseDTO = reviewResponseMapper.toDto(reviewResponse);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReviewResponseMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(reviewResponseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReviewResponse in the database
        List<ReviewResponse> reviewResponseList = reviewResponseRepository.findAll();
        assertThat(reviewResponseList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(reviewResponseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamReviewResponse() throws Exception {
        int databaseSizeBeforeUpdate = reviewResponseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(reviewResponseSearchRepository.findAll());
        reviewResponse.setId(count.incrementAndGet());

        // Create the ReviewResponse
        ReviewResponseDTO reviewResponseDTO = reviewResponseMapper.toDto(reviewResponse);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReviewResponseMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(reviewResponseDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the ReviewResponse in the database
        List<ReviewResponse> reviewResponseList = reviewResponseRepository.findAll();
        assertThat(reviewResponseList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(reviewResponseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateReviewResponseWithPatch() throws Exception {
        // Initialize the database
        reviewResponseRepository.saveAndFlush(reviewResponse);

        int databaseSizeBeforeUpdate = reviewResponseRepository.findAll().size();

        // Update the reviewResponse using partial update
        ReviewResponse partialUpdatedReviewResponse = new ReviewResponse();
        partialUpdatedReviewResponse.setId(reviewResponse.getId());

        partialUpdatedReviewResponse.response(UPDATED_RESPONSE).responderType(UPDATED_RESPONDER_TYPE).isPublic(UPDATED_IS_PUBLIC);

        restReviewResponseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedReviewResponse.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedReviewResponse))
            )
            .andExpect(status().isOk());

        // Validate the ReviewResponse in the database
        List<ReviewResponse> reviewResponseList = reviewResponseRepository.findAll();
        assertThat(reviewResponseList).hasSize(databaseSizeBeforeUpdate);
        ReviewResponse testReviewResponse = reviewResponseList.get(reviewResponseList.size() - 1);
        assertThat(testReviewResponse.getResponse()).isEqualTo(UPDATED_RESPONSE);
        assertThat(testReviewResponse.getResponseDate()).isEqualTo(DEFAULT_RESPONSE_DATE);
        assertThat(testReviewResponse.getResponderType()).isEqualTo(UPDATED_RESPONDER_TYPE);
        assertThat(testReviewResponse.getIsPublic()).isEqualTo(UPDATED_IS_PUBLIC);
    }

    @Test
    @Transactional
    void fullUpdateReviewResponseWithPatch() throws Exception {
        // Initialize the database
        reviewResponseRepository.saveAndFlush(reviewResponse);

        int databaseSizeBeforeUpdate = reviewResponseRepository.findAll().size();

        // Update the reviewResponse using partial update
        ReviewResponse partialUpdatedReviewResponse = new ReviewResponse();
        partialUpdatedReviewResponse.setId(reviewResponse.getId());

        partialUpdatedReviewResponse
            .response(UPDATED_RESPONSE)
            .responseDate(UPDATED_RESPONSE_DATE)
            .responderType(UPDATED_RESPONDER_TYPE)
            .isPublic(UPDATED_IS_PUBLIC);

        restReviewResponseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedReviewResponse.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedReviewResponse))
            )
            .andExpect(status().isOk());

        // Validate the ReviewResponse in the database
        List<ReviewResponse> reviewResponseList = reviewResponseRepository.findAll();
        assertThat(reviewResponseList).hasSize(databaseSizeBeforeUpdate);
        ReviewResponse testReviewResponse = reviewResponseList.get(reviewResponseList.size() - 1);
        assertThat(testReviewResponse.getResponse()).isEqualTo(UPDATED_RESPONSE);
        assertThat(testReviewResponse.getResponseDate()).isEqualTo(UPDATED_RESPONSE_DATE);
        assertThat(testReviewResponse.getResponderType()).isEqualTo(UPDATED_RESPONDER_TYPE);
        assertThat(testReviewResponse.getIsPublic()).isEqualTo(UPDATED_IS_PUBLIC);
    }

    @Test
    @Transactional
    void patchNonExistingReviewResponse() throws Exception {
        int databaseSizeBeforeUpdate = reviewResponseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(reviewResponseSearchRepository.findAll());
        reviewResponse.setId(count.incrementAndGet());

        // Create the ReviewResponse
        ReviewResponseDTO reviewResponseDTO = reviewResponseMapper.toDto(reviewResponse);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restReviewResponseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, reviewResponseDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(reviewResponseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReviewResponse in the database
        List<ReviewResponse> reviewResponseList = reviewResponseRepository.findAll();
        assertThat(reviewResponseList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(reviewResponseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchReviewResponse() throws Exception {
        int databaseSizeBeforeUpdate = reviewResponseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(reviewResponseSearchRepository.findAll());
        reviewResponse.setId(count.incrementAndGet());

        // Create the ReviewResponse
        ReviewResponseDTO reviewResponseDTO = reviewResponseMapper.toDto(reviewResponse);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReviewResponseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(reviewResponseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReviewResponse in the database
        List<ReviewResponse> reviewResponseList = reviewResponseRepository.findAll();
        assertThat(reviewResponseList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(reviewResponseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamReviewResponse() throws Exception {
        int databaseSizeBeforeUpdate = reviewResponseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(reviewResponseSearchRepository.findAll());
        reviewResponse.setId(count.incrementAndGet());

        // Create the ReviewResponse
        ReviewResponseDTO reviewResponseDTO = reviewResponseMapper.toDto(reviewResponse);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReviewResponseMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(reviewResponseDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the ReviewResponse in the database
        List<ReviewResponse> reviewResponseList = reviewResponseRepository.findAll();
        assertThat(reviewResponseList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(reviewResponseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteReviewResponse() throws Exception {
        // Initialize the database
        reviewResponseRepository.saveAndFlush(reviewResponse);
        reviewResponseRepository.save(reviewResponse);
        reviewResponseSearchRepository.save(reviewResponse);

        int databaseSizeBeforeDelete = reviewResponseRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(reviewResponseSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the reviewResponse
        restReviewResponseMockMvc
            .perform(delete(ENTITY_API_URL_ID, reviewResponse.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<ReviewResponse> reviewResponseList = reviewResponseRepository.findAll();
        assertThat(reviewResponseList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(reviewResponseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchReviewResponse() throws Exception {
        // Initialize the database
        reviewResponse = reviewResponseRepository.saveAndFlush(reviewResponse);
        reviewResponseSearchRepository.save(reviewResponse);

        // Search the reviewResponse
        restReviewResponseMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + reviewResponse.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(reviewResponse.getId().intValue())))
            .andExpect(jsonPath("$.[*].response").value(hasItem(DEFAULT_RESPONSE.toString())))
            .andExpect(jsonPath("$.[*].responseDate").value(hasItem(DEFAULT_RESPONSE_DATE.toString())))
            .andExpect(jsonPath("$.[*].responderType").value(hasItem(DEFAULT_RESPONDER_TYPE.toString())))
            .andExpect(jsonPath("$.[*].isPublic").value(hasItem(DEFAULT_IS_PUBLIC.booleanValue())));
    }
}
