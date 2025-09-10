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
import com.ecom.domain.Review;
import com.ecom.domain.ReviewResponse;
import com.ecom.domain.UserProfile;
import com.ecom.repository.ReviewRepository;
import com.ecom.repository.search.ReviewSearchRepository;
import com.ecom.service.criteria.ReviewCriteria;
import com.ecom.service.dto.ReviewDTO;
import com.ecom.service.mapper.ReviewMapper;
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
 * Integration tests for the {@link ReviewResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ReviewResourceIT {

    private static final Integer DEFAULT_RATING = 1;
    private static final Integer UPDATED_RATING = 2;
    private static final Integer SMALLER_RATING = 1 - 1;

    private static final String DEFAULT_TITLE = "AAAAAAAAAA";
    private static final String UPDATED_TITLE = "BBBBBBBBBB";

    private static final String DEFAULT_COMMENT = "AAAAAAAAAA";
    private static final String UPDATED_COMMENT = "BBBBBBBBBB";

    private static final Instant DEFAULT_REVIEW_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_REVIEW_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Boolean DEFAULT_IS_VERIFIED = false;
    private static final Boolean UPDATED_IS_VERIFIED = true;

    private static final Boolean DEFAULT_IS_APPROVED = false;
    private static final Boolean UPDATED_IS_APPROVED = true;

    private static final Integer DEFAULT_HELPFUL_COUNT = 0;
    private static final Integer UPDATED_HELPFUL_COUNT = 1;
    private static final Integer SMALLER_HELPFUL_COUNT = 0 - 1;

    private static final String DEFAULT_IMAGES = "AAAAAAAAAA";
    private static final String UPDATED_IMAGES = "BBBBBBBBBB";

    private static final String DEFAULT_PROS = "AAAAAAAAAA";
    private static final String UPDATED_PROS = "BBBBBBBBBB";

    private static final String DEFAULT_CONS = "AAAAAAAAAA";
    private static final String UPDATED_CONS = "BBBBBBBBBB";

    private static final String DEFAULT_RECOMMENDATION = "AAAAAAAAAA";
    private static final String UPDATED_RECOMMENDATION = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/reviews";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/reviews";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private ReviewSearchRepository reviewSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restReviewMockMvc;

    private Review review;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Review createEntity(EntityManager em) {
        Review review = new Review()
            .rating(DEFAULT_RATING)
            .title(DEFAULT_TITLE)
            .comment(DEFAULT_COMMENT)
            .reviewDate(DEFAULT_REVIEW_DATE)
            .isVerified(DEFAULT_IS_VERIFIED)
            .isApproved(DEFAULT_IS_APPROVED)
            .helpfulCount(DEFAULT_HELPFUL_COUNT)
            .images(DEFAULT_IMAGES)
            .pros(DEFAULT_PROS)
            .cons(DEFAULT_CONS)
            .recommendation(DEFAULT_RECOMMENDATION);
        return review;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Review createUpdatedEntity(EntityManager em) {
        Review review = new Review()
            .rating(UPDATED_RATING)
            .title(UPDATED_TITLE)
            .comment(UPDATED_COMMENT)
            .reviewDate(UPDATED_REVIEW_DATE)
            .isVerified(UPDATED_IS_VERIFIED)
            .isApproved(UPDATED_IS_APPROVED)
            .helpfulCount(UPDATED_HELPFUL_COUNT)
            .images(UPDATED_IMAGES)
            .pros(UPDATED_PROS)
            .cons(UPDATED_CONS)
            .recommendation(UPDATED_RECOMMENDATION);
        return review;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        reviewSearchRepository.deleteAll();
        assertThat(reviewSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        review = createEntity(em);
    }

    @Test
    @Transactional
    void createReview() throws Exception {
        int databaseSizeBeforeCreate = reviewRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(reviewSearchRepository.findAll());
        // Create the Review
        ReviewDTO reviewDTO = reviewMapper.toDto(review);
        restReviewMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(reviewDTO)))
            .andExpect(status().isCreated());

        // Validate the Review in the database
        List<Review> reviewList = reviewRepository.findAll();
        assertThat(reviewList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(reviewSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        Review testReview = reviewList.get(reviewList.size() - 1);
        assertThat(testReview.getRating()).isEqualTo(DEFAULT_RATING);
        assertThat(testReview.getTitle()).isEqualTo(DEFAULT_TITLE);
        assertThat(testReview.getComment()).isEqualTo(DEFAULT_COMMENT);
        assertThat(testReview.getReviewDate()).isEqualTo(DEFAULT_REVIEW_DATE);
        assertThat(testReview.getIsVerified()).isEqualTo(DEFAULT_IS_VERIFIED);
        assertThat(testReview.getIsApproved()).isEqualTo(DEFAULT_IS_APPROVED);
        assertThat(testReview.getHelpfulCount()).isEqualTo(DEFAULT_HELPFUL_COUNT);
        assertThat(testReview.getImages()).isEqualTo(DEFAULT_IMAGES);
        assertThat(testReview.getPros()).isEqualTo(DEFAULT_PROS);
        assertThat(testReview.getCons()).isEqualTo(DEFAULT_CONS);
        assertThat(testReview.getRecommendation()).isEqualTo(DEFAULT_RECOMMENDATION);
    }

    @Test
    @Transactional
    void createReviewWithExistingId() throws Exception {
        // Create the Review with an existing ID
        review.setId(1L);
        ReviewDTO reviewDTO = reviewMapper.toDto(review);

        int databaseSizeBeforeCreate = reviewRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(reviewSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restReviewMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(reviewDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Review in the database
        List<Review> reviewList = reviewRepository.findAll();
        assertThat(reviewList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(reviewSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkRatingIsRequired() throws Exception {
        int databaseSizeBeforeTest = reviewRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(reviewSearchRepository.findAll());
        // set the field null
        review.setRating(null);

        // Create the Review, which fails.
        ReviewDTO reviewDTO = reviewMapper.toDto(review);

        restReviewMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(reviewDTO)))
            .andExpect(status().isBadRequest());

        List<Review> reviewList = reviewRepository.findAll();
        assertThat(reviewList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(reviewSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkReviewDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = reviewRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(reviewSearchRepository.findAll());
        // set the field null
        review.setReviewDate(null);

        // Create the Review, which fails.
        ReviewDTO reviewDTO = reviewMapper.toDto(review);

        restReviewMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(reviewDTO)))
            .andExpect(status().isBadRequest());

        List<Review> reviewList = reviewRepository.findAll();
        assertThat(reviewList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(reviewSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllReviews() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList
        restReviewMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(review.getId().intValue())))
            .andExpect(jsonPath("$.[*].rating").value(hasItem(DEFAULT_RATING)))
            .andExpect(jsonPath("$.[*].title").value(hasItem(DEFAULT_TITLE)))
            .andExpect(jsonPath("$.[*].comment").value(hasItem(DEFAULT_COMMENT.toString())))
            .andExpect(jsonPath("$.[*].reviewDate").value(hasItem(DEFAULT_REVIEW_DATE.toString())))
            .andExpect(jsonPath("$.[*].isVerified").value(hasItem(DEFAULT_IS_VERIFIED.booleanValue())))
            .andExpect(jsonPath("$.[*].isApproved").value(hasItem(DEFAULT_IS_APPROVED.booleanValue())))
            .andExpect(jsonPath("$.[*].helpfulCount").value(hasItem(DEFAULT_HELPFUL_COUNT)))
            .andExpect(jsonPath("$.[*].images").value(hasItem(DEFAULT_IMAGES)))
            .andExpect(jsonPath("$.[*].pros").value(hasItem(DEFAULT_PROS)))
            .andExpect(jsonPath("$.[*].cons").value(hasItem(DEFAULT_CONS)))
            .andExpect(jsonPath("$.[*].recommendation").value(hasItem(DEFAULT_RECOMMENDATION)));
    }

    @Test
    @Transactional
    void getReview() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get the review
        restReviewMockMvc
            .perform(get(ENTITY_API_URL_ID, review.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(review.getId().intValue()))
            .andExpect(jsonPath("$.rating").value(DEFAULT_RATING))
            .andExpect(jsonPath("$.title").value(DEFAULT_TITLE))
            .andExpect(jsonPath("$.comment").value(DEFAULT_COMMENT.toString()))
            .andExpect(jsonPath("$.reviewDate").value(DEFAULT_REVIEW_DATE.toString()))
            .andExpect(jsonPath("$.isVerified").value(DEFAULT_IS_VERIFIED.booleanValue()))
            .andExpect(jsonPath("$.isApproved").value(DEFAULT_IS_APPROVED.booleanValue()))
            .andExpect(jsonPath("$.helpfulCount").value(DEFAULT_HELPFUL_COUNT))
            .andExpect(jsonPath("$.images").value(DEFAULT_IMAGES))
            .andExpect(jsonPath("$.pros").value(DEFAULT_PROS))
            .andExpect(jsonPath("$.cons").value(DEFAULT_CONS))
            .andExpect(jsonPath("$.recommendation").value(DEFAULT_RECOMMENDATION));
    }

    @Test
    @Transactional
    void getReviewsByIdFiltering() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        Long id = review.getId();

        defaultReviewShouldBeFound("id.equals=" + id);
        defaultReviewShouldNotBeFound("id.notEquals=" + id);

        defaultReviewShouldBeFound("id.greaterThanOrEqual=" + id);
        defaultReviewShouldNotBeFound("id.greaterThan=" + id);

        defaultReviewShouldBeFound("id.lessThanOrEqual=" + id);
        defaultReviewShouldNotBeFound("id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllReviewsByRatingIsEqualToSomething() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where rating equals to DEFAULT_RATING
        defaultReviewShouldBeFound("rating.equals=" + DEFAULT_RATING);

        // Get all the reviewList where rating equals to UPDATED_RATING
        defaultReviewShouldNotBeFound("rating.equals=" + UPDATED_RATING);
    }

    @Test
    @Transactional
    void getAllReviewsByRatingIsInShouldWork() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where rating in DEFAULT_RATING or UPDATED_RATING
        defaultReviewShouldBeFound("rating.in=" + DEFAULT_RATING + "," + UPDATED_RATING);

        // Get all the reviewList where rating equals to UPDATED_RATING
        defaultReviewShouldNotBeFound("rating.in=" + UPDATED_RATING);
    }

    @Test
    @Transactional
    void getAllReviewsByRatingIsNullOrNotNull() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where rating is not null
        defaultReviewShouldBeFound("rating.specified=true");

        // Get all the reviewList where rating is null
        defaultReviewShouldNotBeFound("rating.specified=false");
    }

    @Test
    @Transactional
    void getAllReviewsByRatingIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where rating is greater than or equal to DEFAULT_RATING
        defaultReviewShouldBeFound("rating.greaterThanOrEqual=" + DEFAULT_RATING);

        // Get all the reviewList where rating is greater than or equal to (DEFAULT_RATING + 1)
        defaultReviewShouldNotBeFound("rating.greaterThanOrEqual=" + (DEFAULT_RATING + 1));
    }

    @Test
    @Transactional
    void getAllReviewsByRatingIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where rating is less than or equal to DEFAULT_RATING
        defaultReviewShouldBeFound("rating.lessThanOrEqual=" + DEFAULT_RATING);

        // Get all the reviewList where rating is less than or equal to SMALLER_RATING
        defaultReviewShouldNotBeFound("rating.lessThanOrEqual=" + SMALLER_RATING);
    }

    @Test
    @Transactional
    void getAllReviewsByRatingIsLessThanSomething() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where rating is less than DEFAULT_RATING
        defaultReviewShouldNotBeFound("rating.lessThan=" + DEFAULT_RATING);

        // Get all the reviewList where rating is less than (DEFAULT_RATING + 1)
        defaultReviewShouldBeFound("rating.lessThan=" + (DEFAULT_RATING + 1));
    }

    @Test
    @Transactional
    void getAllReviewsByRatingIsGreaterThanSomething() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where rating is greater than DEFAULT_RATING
        defaultReviewShouldNotBeFound("rating.greaterThan=" + DEFAULT_RATING);

        // Get all the reviewList where rating is greater than SMALLER_RATING
        defaultReviewShouldBeFound("rating.greaterThan=" + SMALLER_RATING);
    }

    @Test
    @Transactional
    void getAllReviewsByTitleIsEqualToSomething() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where title equals to DEFAULT_TITLE
        defaultReviewShouldBeFound("title.equals=" + DEFAULT_TITLE);

        // Get all the reviewList where title equals to UPDATED_TITLE
        defaultReviewShouldNotBeFound("title.equals=" + UPDATED_TITLE);
    }

    @Test
    @Transactional
    void getAllReviewsByTitleIsInShouldWork() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where title in DEFAULT_TITLE or UPDATED_TITLE
        defaultReviewShouldBeFound("title.in=" + DEFAULT_TITLE + "," + UPDATED_TITLE);

        // Get all the reviewList where title equals to UPDATED_TITLE
        defaultReviewShouldNotBeFound("title.in=" + UPDATED_TITLE);
    }

    @Test
    @Transactional
    void getAllReviewsByTitleIsNullOrNotNull() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where title is not null
        defaultReviewShouldBeFound("title.specified=true");

        // Get all the reviewList where title is null
        defaultReviewShouldNotBeFound("title.specified=false");
    }

    @Test
    @Transactional
    void getAllReviewsByTitleContainsSomething() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where title contains DEFAULT_TITLE
        defaultReviewShouldBeFound("title.contains=" + DEFAULT_TITLE);

        // Get all the reviewList where title contains UPDATED_TITLE
        defaultReviewShouldNotBeFound("title.contains=" + UPDATED_TITLE);
    }

    @Test
    @Transactional
    void getAllReviewsByTitleNotContainsSomething() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where title does not contain DEFAULT_TITLE
        defaultReviewShouldNotBeFound("title.doesNotContain=" + DEFAULT_TITLE);

        // Get all the reviewList where title does not contain UPDATED_TITLE
        defaultReviewShouldBeFound("title.doesNotContain=" + UPDATED_TITLE);
    }

    @Test
    @Transactional
    void getAllReviewsByReviewDateIsEqualToSomething() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where reviewDate equals to DEFAULT_REVIEW_DATE
        defaultReviewShouldBeFound("reviewDate.equals=" + DEFAULT_REVIEW_DATE);

        // Get all the reviewList where reviewDate equals to UPDATED_REVIEW_DATE
        defaultReviewShouldNotBeFound("reviewDate.equals=" + UPDATED_REVIEW_DATE);
    }

    @Test
    @Transactional
    void getAllReviewsByReviewDateIsInShouldWork() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where reviewDate in DEFAULT_REVIEW_DATE or UPDATED_REVIEW_DATE
        defaultReviewShouldBeFound("reviewDate.in=" + DEFAULT_REVIEW_DATE + "," + UPDATED_REVIEW_DATE);

        // Get all the reviewList where reviewDate equals to UPDATED_REVIEW_DATE
        defaultReviewShouldNotBeFound("reviewDate.in=" + UPDATED_REVIEW_DATE);
    }

    @Test
    @Transactional
    void getAllReviewsByReviewDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where reviewDate is not null
        defaultReviewShouldBeFound("reviewDate.specified=true");

        // Get all the reviewList where reviewDate is null
        defaultReviewShouldNotBeFound("reviewDate.specified=false");
    }

    @Test
    @Transactional
    void getAllReviewsByIsVerifiedIsEqualToSomething() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where isVerified equals to DEFAULT_IS_VERIFIED
        defaultReviewShouldBeFound("isVerified.equals=" + DEFAULT_IS_VERIFIED);

        // Get all the reviewList where isVerified equals to UPDATED_IS_VERIFIED
        defaultReviewShouldNotBeFound("isVerified.equals=" + UPDATED_IS_VERIFIED);
    }

    @Test
    @Transactional
    void getAllReviewsByIsVerifiedIsInShouldWork() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where isVerified in DEFAULT_IS_VERIFIED or UPDATED_IS_VERIFIED
        defaultReviewShouldBeFound("isVerified.in=" + DEFAULT_IS_VERIFIED + "," + UPDATED_IS_VERIFIED);

        // Get all the reviewList where isVerified equals to UPDATED_IS_VERIFIED
        defaultReviewShouldNotBeFound("isVerified.in=" + UPDATED_IS_VERIFIED);
    }

    @Test
    @Transactional
    void getAllReviewsByIsVerifiedIsNullOrNotNull() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where isVerified is not null
        defaultReviewShouldBeFound("isVerified.specified=true");

        // Get all the reviewList where isVerified is null
        defaultReviewShouldNotBeFound("isVerified.specified=false");
    }

    @Test
    @Transactional
    void getAllReviewsByIsApprovedIsEqualToSomething() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where isApproved equals to DEFAULT_IS_APPROVED
        defaultReviewShouldBeFound("isApproved.equals=" + DEFAULT_IS_APPROVED);

        // Get all the reviewList where isApproved equals to UPDATED_IS_APPROVED
        defaultReviewShouldNotBeFound("isApproved.equals=" + UPDATED_IS_APPROVED);
    }

    @Test
    @Transactional
    void getAllReviewsByIsApprovedIsInShouldWork() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where isApproved in DEFAULT_IS_APPROVED or UPDATED_IS_APPROVED
        defaultReviewShouldBeFound("isApproved.in=" + DEFAULT_IS_APPROVED + "," + UPDATED_IS_APPROVED);

        // Get all the reviewList where isApproved equals to UPDATED_IS_APPROVED
        defaultReviewShouldNotBeFound("isApproved.in=" + UPDATED_IS_APPROVED);
    }

    @Test
    @Transactional
    void getAllReviewsByIsApprovedIsNullOrNotNull() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where isApproved is not null
        defaultReviewShouldBeFound("isApproved.specified=true");

        // Get all the reviewList where isApproved is null
        defaultReviewShouldNotBeFound("isApproved.specified=false");
    }

    @Test
    @Transactional
    void getAllReviewsByHelpfulCountIsEqualToSomething() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where helpfulCount equals to DEFAULT_HELPFUL_COUNT
        defaultReviewShouldBeFound("helpfulCount.equals=" + DEFAULT_HELPFUL_COUNT);

        // Get all the reviewList where helpfulCount equals to UPDATED_HELPFUL_COUNT
        defaultReviewShouldNotBeFound("helpfulCount.equals=" + UPDATED_HELPFUL_COUNT);
    }

    @Test
    @Transactional
    void getAllReviewsByHelpfulCountIsInShouldWork() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where helpfulCount in DEFAULT_HELPFUL_COUNT or UPDATED_HELPFUL_COUNT
        defaultReviewShouldBeFound("helpfulCount.in=" + DEFAULT_HELPFUL_COUNT + "," + UPDATED_HELPFUL_COUNT);

        // Get all the reviewList where helpfulCount equals to UPDATED_HELPFUL_COUNT
        defaultReviewShouldNotBeFound("helpfulCount.in=" + UPDATED_HELPFUL_COUNT);
    }

    @Test
    @Transactional
    void getAllReviewsByHelpfulCountIsNullOrNotNull() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where helpfulCount is not null
        defaultReviewShouldBeFound("helpfulCount.specified=true");

        // Get all the reviewList where helpfulCount is null
        defaultReviewShouldNotBeFound("helpfulCount.specified=false");
    }

    @Test
    @Transactional
    void getAllReviewsByHelpfulCountIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where helpfulCount is greater than or equal to DEFAULT_HELPFUL_COUNT
        defaultReviewShouldBeFound("helpfulCount.greaterThanOrEqual=" + DEFAULT_HELPFUL_COUNT);

        // Get all the reviewList where helpfulCount is greater than or equal to UPDATED_HELPFUL_COUNT
        defaultReviewShouldNotBeFound("helpfulCount.greaterThanOrEqual=" + UPDATED_HELPFUL_COUNT);
    }

    @Test
    @Transactional
    void getAllReviewsByHelpfulCountIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where helpfulCount is less than or equal to DEFAULT_HELPFUL_COUNT
        defaultReviewShouldBeFound("helpfulCount.lessThanOrEqual=" + DEFAULT_HELPFUL_COUNT);

        // Get all the reviewList where helpfulCount is less than or equal to SMALLER_HELPFUL_COUNT
        defaultReviewShouldNotBeFound("helpfulCount.lessThanOrEqual=" + SMALLER_HELPFUL_COUNT);
    }

    @Test
    @Transactional
    void getAllReviewsByHelpfulCountIsLessThanSomething() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where helpfulCount is less than DEFAULT_HELPFUL_COUNT
        defaultReviewShouldNotBeFound("helpfulCount.lessThan=" + DEFAULT_HELPFUL_COUNT);

        // Get all the reviewList where helpfulCount is less than UPDATED_HELPFUL_COUNT
        defaultReviewShouldBeFound("helpfulCount.lessThan=" + UPDATED_HELPFUL_COUNT);
    }

    @Test
    @Transactional
    void getAllReviewsByHelpfulCountIsGreaterThanSomething() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where helpfulCount is greater than DEFAULT_HELPFUL_COUNT
        defaultReviewShouldNotBeFound("helpfulCount.greaterThan=" + DEFAULT_HELPFUL_COUNT);

        // Get all the reviewList where helpfulCount is greater than SMALLER_HELPFUL_COUNT
        defaultReviewShouldBeFound("helpfulCount.greaterThan=" + SMALLER_HELPFUL_COUNT);
    }

    @Test
    @Transactional
    void getAllReviewsByImagesIsEqualToSomething() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where images equals to DEFAULT_IMAGES
        defaultReviewShouldBeFound("images.equals=" + DEFAULT_IMAGES);

        // Get all the reviewList where images equals to UPDATED_IMAGES
        defaultReviewShouldNotBeFound("images.equals=" + UPDATED_IMAGES);
    }

    @Test
    @Transactional
    void getAllReviewsByImagesIsInShouldWork() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where images in DEFAULT_IMAGES or UPDATED_IMAGES
        defaultReviewShouldBeFound("images.in=" + DEFAULT_IMAGES + "," + UPDATED_IMAGES);

        // Get all the reviewList where images equals to UPDATED_IMAGES
        defaultReviewShouldNotBeFound("images.in=" + UPDATED_IMAGES);
    }

    @Test
    @Transactional
    void getAllReviewsByImagesIsNullOrNotNull() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where images is not null
        defaultReviewShouldBeFound("images.specified=true");

        // Get all the reviewList where images is null
        defaultReviewShouldNotBeFound("images.specified=false");
    }

    @Test
    @Transactional
    void getAllReviewsByImagesContainsSomething() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where images contains DEFAULT_IMAGES
        defaultReviewShouldBeFound("images.contains=" + DEFAULT_IMAGES);

        // Get all the reviewList where images contains UPDATED_IMAGES
        defaultReviewShouldNotBeFound("images.contains=" + UPDATED_IMAGES);
    }

    @Test
    @Transactional
    void getAllReviewsByImagesNotContainsSomething() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where images does not contain DEFAULT_IMAGES
        defaultReviewShouldNotBeFound("images.doesNotContain=" + DEFAULT_IMAGES);

        // Get all the reviewList where images does not contain UPDATED_IMAGES
        defaultReviewShouldBeFound("images.doesNotContain=" + UPDATED_IMAGES);
    }

    @Test
    @Transactional
    void getAllReviewsByProsIsEqualToSomething() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where pros equals to DEFAULT_PROS
        defaultReviewShouldBeFound("pros.equals=" + DEFAULT_PROS);

        // Get all the reviewList where pros equals to UPDATED_PROS
        defaultReviewShouldNotBeFound("pros.equals=" + UPDATED_PROS);
    }

    @Test
    @Transactional
    void getAllReviewsByProsIsInShouldWork() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where pros in DEFAULT_PROS or UPDATED_PROS
        defaultReviewShouldBeFound("pros.in=" + DEFAULT_PROS + "," + UPDATED_PROS);

        // Get all the reviewList where pros equals to UPDATED_PROS
        defaultReviewShouldNotBeFound("pros.in=" + UPDATED_PROS);
    }

    @Test
    @Transactional
    void getAllReviewsByProsIsNullOrNotNull() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where pros is not null
        defaultReviewShouldBeFound("pros.specified=true");

        // Get all the reviewList where pros is null
        defaultReviewShouldNotBeFound("pros.specified=false");
    }

    @Test
    @Transactional
    void getAllReviewsByProsContainsSomething() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where pros contains DEFAULT_PROS
        defaultReviewShouldBeFound("pros.contains=" + DEFAULT_PROS);

        // Get all the reviewList where pros contains UPDATED_PROS
        defaultReviewShouldNotBeFound("pros.contains=" + UPDATED_PROS);
    }

    @Test
    @Transactional
    void getAllReviewsByProsNotContainsSomething() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where pros does not contain DEFAULT_PROS
        defaultReviewShouldNotBeFound("pros.doesNotContain=" + DEFAULT_PROS);

        // Get all the reviewList where pros does not contain UPDATED_PROS
        defaultReviewShouldBeFound("pros.doesNotContain=" + UPDATED_PROS);
    }

    @Test
    @Transactional
    void getAllReviewsByConsIsEqualToSomething() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where cons equals to DEFAULT_CONS
        defaultReviewShouldBeFound("cons.equals=" + DEFAULT_CONS);

        // Get all the reviewList where cons equals to UPDATED_CONS
        defaultReviewShouldNotBeFound("cons.equals=" + UPDATED_CONS);
    }

    @Test
    @Transactional
    void getAllReviewsByConsIsInShouldWork() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where cons in DEFAULT_CONS or UPDATED_CONS
        defaultReviewShouldBeFound("cons.in=" + DEFAULT_CONS + "," + UPDATED_CONS);

        // Get all the reviewList where cons equals to UPDATED_CONS
        defaultReviewShouldNotBeFound("cons.in=" + UPDATED_CONS);
    }

    @Test
    @Transactional
    void getAllReviewsByConsIsNullOrNotNull() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where cons is not null
        defaultReviewShouldBeFound("cons.specified=true");

        // Get all the reviewList where cons is null
        defaultReviewShouldNotBeFound("cons.specified=false");
    }

    @Test
    @Transactional
    void getAllReviewsByConsContainsSomething() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where cons contains DEFAULT_CONS
        defaultReviewShouldBeFound("cons.contains=" + DEFAULT_CONS);

        // Get all the reviewList where cons contains UPDATED_CONS
        defaultReviewShouldNotBeFound("cons.contains=" + UPDATED_CONS);
    }

    @Test
    @Transactional
    void getAllReviewsByConsNotContainsSomething() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where cons does not contain DEFAULT_CONS
        defaultReviewShouldNotBeFound("cons.doesNotContain=" + DEFAULT_CONS);

        // Get all the reviewList where cons does not contain UPDATED_CONS
        defaultReviewShouldBeFound("cons.doesNotContain=" + UPDATED_CONS);
    }

    @Test
    @Transactional
    void getAllReviewsByRecommendationIsEqualToSomething() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where recommendation equals to DEFAULT_RECOMMENDATION
        defaultReviewShouldBeFound("recommendation.equals=" + DEFAULT_RECOMMENDATION);

        // Get all the reviewList where recommendation equals to UPDATED_RECOMMENDATION
        defaultReviewShouldNotBeFound("recommendation.equals=" + UPDATED_RECOMMENDATION);
    }

    @Test
    @Transactional
    void getAllReviewsByRecommendationIsInShouldWork() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where recommendation in DEFAULT_RECOMMENDATION or UPDATED_RECOMMENDATION
        defaultReviewShouldBeFound("recommendation.in=" + DEFAULT_RECOMMENDATION + "," + UPDATED_RECOMMENDATION);

        // Get all the reviewList where recommendation equals to UPDATED_RECOMMENDATION
        defaultReviewShouldNotBeFound("recommendation.in=" + UPDATED_RECOMMENDATION);
    }

    @Test
    @Transactional
    void getAllReviewsByRecommendationIsNullOrNotNull() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where recommendation is not null
        defaultReviewShouldBeFound("recommendation.specified=true");

        // Get all the reviewList where recommendation is null
        defaultReviewShouldNotBeFound("recommendation.specified=false");
    }

    @Test
    @Transactional
    void getAllReviewsByRecommendationContainsSomething() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where recommendation contains DEFAULT_RECOMMENDATION
        defaultReviewShouldBeFound("recommendation.contains=" + DEFAULT_RECOMMENDATION);

        // Get all the reviewList where recommendation contains UPDATED_RECOMMENDATION
        defaultReviewShouldNotBeFound("recommendation.contains=" + UPDATED_RECOMMENDATION);
    }

    @Test
    @Transactional
    void getAllReviewsByRecommendationNotContainsSomething() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        // Get all the reviewList where recommendation does not contain DEFAULT_RECOMMENDATION
        defaultReviewShouldNotBeFound("recommendation.doesNotContain=" + DEFAULT_RECOMMENDATION);

        // Get all the reviewList where recommendation does not contain UPDATED_RECOMMENDATION
        defaultReviewShouldBeFound("recommendation.doesNotContain=" + UPDATED_RECOMMENDATION);
    }

    @Test
    @Transactional
    void getAllReviewsByResponsesIsEqualToSomething() throws Exception {
        ReviewResponse responses;
        if (TestUtil.findAll(em, ReviewResponse.class).isEmpty()) {
            reviewRepository.saveAndFlush(review);
            responses = ReviewResponseResourceIT.createEntity(em);
        } else {
            responses = TestUtil.findAll(em, ReviewResponse.class).get(0);
        }
        em.persist(responses);
        em.flush();
        review.addResponses(responses);
        reviewRepository.saveAndFlush(review);
        Long responsesId = responses.getId();

        // Get all the reviewList where responses equals to responsesId
        defaultReviewShouldBeFound("responsesId.equals=" + responsesId);

        // Get all the reviewList where responses equals to (responsesId + 1)
        defaultReviewShouldNotBeFound("responsesId.equals=" + (responsesId + 1));
    }

    @Test
    @Transactional
    void getAllReviewsByUserIsEqualToSomething() throws Exception {
        UserProfile user;
        if (TestUtil.findAll(em, UserProfile.class).isEmpty()) {
            reviewRepository.saveAndFlush(review);
            user = UserProfileResourceIT.createEntity(em);
        } else {
            user = TestUtil.findAll(em, UserProfile.class).get(0);
        }
        em.persist(user);
        em.flush();
        review.setUser(user);
        reviewRepository.saveAndFlush(review);
        Long userId = user.getId();

        // Get all the reviewList where user equals to userId
        defaultReviewShouldBeFound("userId.equals=" + userId);

        // Get all the reviewList where user equals to (userId + 1)
        defaultReviewShouldNotBeFound("userId.equals=" + (userId + 1));
    }

    @Test
    @Transactional
    void getAllReviewsByOrderIsEqualToSomething() throws Exception {
        Order order;
        if (TestUtil.findAll(em, Order.class).isEmpty()) {
            reviewRepository.saveAndFlush(review);
            order = OrderResourceIT.createEntity(em);
        } else {
            order = TestUtil.findAll(em, Order.class).get(0);
        }
        em.persist(order);
        em.flush();
        review.setOrder(order);
        reviewRepository.saveAndFlush(review);
        Long orderId = order.getId();

        // Get all the reviewList where order equals to orderId
        defaultReviewShouldBeFound("orderId.equals=" + orderId);

        // Get all the reviewList where order equals to (orderId + 1)
        defaultReviewShouldNotBeFound("orderId.equals=" + (orderId + 1));
    }

    @Test
    @Transactional
    void getAllReviewsByProductIsEqualToSomething() throws Exception {
        Product product;
        if (TestUtil.findAll(em, Product.class).isEmpty()) {
            reviewRepository.saveAndFlush(review);
            product = ProductResourceIT.createEntity(em);
        } else {
            product = TestUtil.findAll(em, Product.class).get(0);
        }
        em.persist(product);
        em.flush();
        review.setProduct(product);
        reviewRepository.saveAndFlush(review);
        Long productId = product.getId();

        // Get all the reviewList where product equals to productId
        defaultReviewShouldBeFound("productId.equals=" + productId);

        // Get all the reviewList where product equals to (productId + 1)
        defaultReviewShouldNotBeFound("productId.equals=" + (productId + 1));
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultReviewShouldBeFound(String filter) throws Exception {
        restReviewMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(review.getId().intValue())))
            .andExpect(jsonPath("$.[*].rating").value(hasItem(DEFAULT_RATING)))
            .andExpect(jsonPath("$.[*].title").value(hasItem(DEFAULT_TITLE)))
            .andExpect(jsonPath("$.[*].comment").value(hasItem(DEFAULT_COMMENT.toString())))
            .andExpect(jsonPath("$.[*].reviewDate").value(hasItem(DEFAULT_REVIEW_DATE.toString())))
            .andExpect(jsonPath("$.[*].isVerified").value(hasItem(DEFAULT_IS_VERIFIED.booleanValue())))
            .andExpect(jsonPath("$.[*].isApproved").value(hasItem(DEFAULT_IS_APPROVED.booleanValue())))
            .andExpect(jsonPath("$.[*].helpfulCount").value(hasItem(DEFAULT_HELPFUL_COUNT)))
            .andExpect(jsonPath("$.[*].images").value(hasItem(DEFAULT_IMAGES)))
            .andExpect(jsonPath("$.[*].pros").value(hasItem(DEFAULT_PROS)))
            .andExpect(jsonPath("$.[*].cons").value(hasItem(DEFAULT_CONS)))
            .andExpect(jsonPath("$.[*].recommendation").value(hasItem(DEFAULT_RECOMMENDATION)));

        // Check, that the count call also returns 1
        restReviewMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultReviewShouldNotBeFound(String filter) throws Exception {
        restReviewMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restReviewMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingReview() throws Exception {
        // Get the review
        restReviewMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingReview() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        int databaseSizeBeforeUpdate = reviewRepository.findAll().size();
        reviewSearchRepository.save(review);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(reviewSearchRepository.findAll());

        // Update the review
        Review updatedReview = reviewRepository.findById(review.getId()).get();
        // Disconnect from session so that the updates on updatedReview are not directly saved in db
        em.detach(updatedReview);
        updatedReview
            .rating(UPDATED_RATING)
            .title(UPDATED_TITLE)
            .comment(UPDATED_COMMENT)
            .reviewDate(UPDATED_REVIEW_DATE)
            .isVerified(UPDATED_IS_VERIFIED)
            .isApproved(UPDATED_IS_APPROVED)
            .helpfulCount(UPDATED_HELPFUL_COUNT)
            .images(UPDATED_IMAGES)
            .pros(UPDATED_PROS)
            .cons(UPDATED_CONS)
            .recommendation(UPDATED_RECOMMENDATION);
        ReviewDTO reviewDTO = reviewMapper.toDto(updatedReview);

        restReviewMockMvc
            .perform(
                put(ENTITY_API_URL_ID, reviewDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(reviewDTO))
            )
            .andExpect(status().isOk());

        // Validate the Review in the database
        List<Review> reviewList = reviewRepository.findAll();
        assertThat(reviewList).hasSize(databaseSizeBeforeUpdate);
        Review testReview = reviewList.get(reviewList.size() - 1);
        assertThat(testReview.getRating()).isEqualTo(UPDATED_RATING);
        assertThat(testReview.getTitle()).isEqualTo(UPDATED_TITLE);
        assertThat(testReview.getComment()).isEqualTo(UPDATED_COMMENT);
        assertThat(testReview.getReviewDate()).isEqualTo(UPDATED_REVIEW_DATE);
        assertThat(testReview.getIsVerified()).isEqualTo(UPDATED_IS_VERIFIED);
        assertThat(testReview.getIsApproved()).isEqualTo(UPDATED_IS_APPROVED);
        assertThat(testReview.getHelpfulCount()).isEqualTo(UPDATED_HELPFUL_COUNT);
        assertThat(testReview.getImages()).isEqualTo(UPDATED_IMAGES);
        assertThat(testReview.getPros()).isEqualTo(UPDATED_PROS);
        assertThat(testReview.getCons()).isEqualTo(UPDATED_CONS);
        assertThat(testReview.getRecommendation()).isEqualTo(UPDATED_RECOMMENDATION);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(reviewSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<Review> reviewSearchList = IterableUtils.toList(reviewSearchRepository.findAll());
                Review testReviewSearch = reviewSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testReviewSearch.getRating()).isEqualTo(UPDATED_RATING);
                assertThat(testReviewSearch.getTitle()).isEqualTo(UPDATED_TITLE);
                assertThat(testReviewSearch.getComment()).isEqualTo(UPDATED_COMMENT);
                assertThat(testReviewSearch.getReviewDate()).isEqualTo(UPDATED_REVIEW_DATE);
                assertThat(testReviewSearch.getIsVerified()).isEqualTo(UPDATED_IS_VERIFIED);
                assertThat(testReviewSearch.getIsApproved()).isEqualTo(UPDATED_IS_APPROVED);
                assertThat(testReviewSearch.getHelpfulCount()).isEqualTo(UPDATED_HELPFUL_COUNT);
                assertThat(testReviewSearch.getImages()).isEqualTo(UPDATED_IMAGES);
                assertThat(testReviewSearch.getPros()).isEqualTo(UPDATED_PROS);
                assertThat(testReviewSearch.getCons()).isEqualTo(UPDATED_CONS);
                assertThat(testReviewSearch.getRecommendation()).isEqualTo(UPDATED_RECOMMENDATION);
            });
    }

    @Test
    @Transactional
    void putNonExistingReview() throws Exception {
        int databaseSizeBeforeUpdate = reviewRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(reviewSearchRepository.findAll());
        review.setId(count.incrementAndGet());

        // Create the Review
        ReviewDTO reviewDTO = reviewMapper.toDto(review);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restReviewMockMvc
            .perform(
                put(ENTITY_API_URL_ID, reviewDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(reviewDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Review in the database
        List<Review> reviewList = reviewRepository.findAll();
        assertThat(reviewList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(reviewSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchReview() throws Exception {
        int databaseSizeBeforeUpdate = reviewRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(reviewSearchRepository.findAll());
        review.setId(count.incrementAndGet());

        // Create the Review
        ReviewDTO reviewDTO = reviewMapper.toDto(review);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReviewMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(reviewDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Review in the database
        List<Review> reviewList = reviewRepository.findAll();
        assertThat(reviewList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(reviewSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamReview() throws Exception {
        int databaseSizeBeforeUpdate = reviewRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(reviewSearchRepository.findAll());
        review.setId(count.incrementAndGet());

        // Create the Review
        ReviewDTO reviewDTO = reviewMapper.toDto(review);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReviewMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(reviewDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Review in the database
        List<Review> reviewList = reviewRepository.findAll();
        assertThat(reviewList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(reviewSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateReviewWithPatch() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        int databaseSizeBeforeUpdate = reviewRepository.findAll().size();

        // Update the review using partial update
        Review partialUpdatedReview = new Review();
        partialUpdatedReview.setId(review.getId());

        partialUpdatedReview.comment(UPDATED_COMMENT).reviewDate(UPDATED_REVIEW_DATE).isVerified(UPDATED_IS_VERIFIED).cons(UPDATED_CONS);

        restReviewMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedReview.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedReview))
            )
            .andExpect(status().isOk());

        // Validate the Review in the database
        List<Review> reviewList = reviewRepository.findAll();
        assertThat(reviewList).hasSize(databaseSizeBeforeUpdate);
        Review testReview = reviewList.get(reviewList.size() - 1);
        assertThat(testReview.getRating()).isEqualTo(DEFAULT_RATING);
        assertThat(testReview.getTitle()).isEqualTo(DEFAULT_TITLE);
        assertThat(testReview.getComment()).isEqualTo(UPDATED_COMMENT);
        assertThat(testReview.getReviewDate()).isEqualTo(UPDATED_REVIEW_DATE);
        assertThat(testReview.getIsVerified()).isEqualTo(UPDATED_IS_VERIFIED);
        assertThat(testReview.getIsApproved()).isEqualTo(DEFAULT_IS_APPROVED);
        assertThat(testReview.getHelpfulCount()).isEqualTo(DEFAULT_HELPFUL_COUNT);
        assertThat(testReview.getImages()).isEqualTo(DEFAULT_IMAGES);
        assertThat(testReview.getPros()).isEqualTo(DEFAULT_PROS);
        assertThat(testReview.getCons()).isEqualTo(UPDATED_CONS);
        assertThat(testReview.getRecommendation()).isEqualTo(DEFAULT_RECOMMENDATION);
    }

    @Test
    @Transactional
    void fullUpdateReviewWithPatch() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);

        int databaseSizeBeforeUpdate = reviewRepository.findAll().size();

        // Update the review using partial update
        Review partialUpdatedReview = new Review();
        partialUpdatedReview.setId(review.getId());

        partialUpdatedReview
            .rating(UPDATED_RATING)
            .title(UPDATED_TITLE)
            .comment(UPDATED_COMMENT)
            .reviewDate(UPDATED_REVIEW_DATE)
            .isVerified(UPDATED_IS_VERIFIED)
            .isApproved(UPDATED_IS_APPROVED)
            .helpfulCount(UPDATED_HELPFUL_COUNT)
            .images(UPDATED_IMAGES)
            .pros(UPDATED_PROS)
            .cons(UPDATED_CONS)
            .recommendation(UPDATED_RECOMMENDATION);

        restReviewMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedReview.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedReview))
            )
            .andExpect(status().isOk());

        // Validate the Review in the database
        List<Review> reviewList = reviewRepository.findAll();
        assertThat(reviewList).hasSize(databaseSizeBeforeUpdate);
        Review testReview = reviewList.get(reviewList.size() - 1);
        assertThat(testReview.getRating()).isEqualTo(UPDATED_RATING);
        assertThat(testReview.getTitle()).isEqualTo(UPDATED_TITLE);
        assertThat(testReview.getComment()).isEqualTo(UPDATED_COMMENT);
        assertThat(testReview.getReviewDate()).isEqualTo(UPDATED_REVIEW_DATE);
        assertThat(testReview.getIsVerified()).isEqualTo(UPDATED_IS_VERIFIED);
        assertThat(testReview.getIsApproved()).isEqualTo(UPDATED_IS_APPROVED);
        assertThat(testReview.getHelpfulCount()).isEqualTo(UPDATED_HELPFUL_COUNT);
        assertThat(testReview.getImages()).isEqualTo(UPDATED_IMAGES);
        assertThat(testReview.getPros()).isEqualTo(UPDATED_PROS);
        assertThat(testReview.getCons()).isEqualTo(UPDATED_CONS);
        assertThat(testReview.getRecommendation()).isEqualTo(UPDATED_RECOMMENDATION);
    }

    @Test
    @Transactional
    void patchNonExistingReview() throws Exception {
        int databaseSizeBeforeUpdate = reviewRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(reviewSearchRepository.findAll());
        review.setId(count.incrementAndGet());

        // Create the Review
        ReviewDTO reviewDTO = reviewMapper.toDto(review);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restReviewMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, reviewDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(reviewDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Review in the database
        List<Review> reviewList = reviewRepository.findAll();
        assertThat(reviewList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(reviewSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchReview() throws Exception {
        int databaseSizeBeforeUpdate = reviewRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(reviewSearchRepository.findAll());
        review.setId(count.incrementAndGet());

        // Create the Review
        ReviewDTO reviewDTO = reviewMapper.toDto(review);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReviewMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(reviewDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Review in the database
        List<Review> reviewList = reviewRepository.findAll();
        assertThat(reviewList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(reviewSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamReview() throws Exception {
        int databaseSizeBeforeUpdate = reviewRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(reviewSearchRepository.findAll());
        review.setId(count.incrementAndGet());

        // Create the Review
        ReviewDTO reviewDTO = reviewMapper.toDto(review);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReviewMockMvc
            .perform(
                patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(TestUtil.convertObjectToJsonBytes(reviewDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the Review in the database
        List<Review> reviewList = reviewRepository.findAll();
        assertThat(reviewList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(reviewSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteReview() throws Exception {
        // Initialize the database
        reviewRepository.saveAndFlush(review);
        reviewRepository.save(review);
        reviewSearchRepository.save(review);

        int databaseSizeBeforeDelete = reviewRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(reviewSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the review
        restReviewMockMvc
            .perform(delete(ENTITY_API_URL_ID, review.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<Review> reviewList = reviewRepository.findAll();
        assertThat(reviewList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(reviewSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchReview() throws Exception {
        // Initialize the database
        review = reviewRepository.saveAndFlush(review);
        reviewSearchRepository.save(review);

        // Search the review
        restReviewMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + review.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(review.getId().intValue())))
            .andExpect(jsonPath("$.[*].rating").value(hasItem(DEFAULT_RATING)))
            .andExpect(jsonPath("$.[*].title").value(hasItem(DEFAULT_TITLE)))
            .andExpect(jsonPath("$.[*].comment").value(hasItem(DEFAULT_COMMENT.toString())))
            .andExpect(jsonPath("$.[*].reviewDate").value(hasItem(DEFAULT_REVIEW_DATE.toString())))
            .andExpect(jsonPath("$.[*].isVerified").value(hasItem(DEFAULT_IS_VERIFIED.booleanValue())))
            .andExpect(jsonPath("$.[*].isApproved").value(hasItem(DEFAULT_IS_APPROVED.booleanValue())))
            .andExpect(jsonPath("$.[*].helpfulCount").value(hasItem(DEFAULT_HELPFUL_COUNT)))
            .andExpect(jsonPath("$.[*].images").value(hasItem(DEFAULT_IMAGES)))
            .andExpect(jsonPath("$.[*].pros").value(hasItem(DEFAULT_PROS)))
            .andExpect(jsonPath("$.[*].cons").value(hasItem(DEFAULT_CONS)))
            .andExpect(jsonPath("$.[*].recommendation").value(hasItem(DEFAULT_RECOMMENDATION)));
    }
}
