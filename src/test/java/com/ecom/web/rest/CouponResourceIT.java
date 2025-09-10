package com.ecom.web.rest;

import static com.ecom.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.Coupon;
import com.ecom.domain.enumeration.CustomerType;
import com.ecom.domain.enumeration.DiscountType;
import com.ecom.repository.CouponRepository;
import com.ecom.repository.search.CouponSearchRepository;
import com.ecom.service.dto.CouponDTO;
import com.ecom.service.mapper.CouponMapper;
import java.math.BigDecimal;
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
 * Integration tests for the {@link CouponResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class CouponResourceIT {

    private static final String DEFAULT_CODE = "AAAAAAAAAA";
    private static final String UPDATED_CODE = "BBBBBBBBBB";

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final DiscountType DEFAULT_DISCOUNT_TYPE = DiscountType.PERCENTAGE;
    private static final DiscountType UPDATED_DISCOUNT_TYPE = DiscountType.FIXED_AMOUNT;

    private static final BigDecimal DEFAULT_DISCOUNT_VALUE = new BigDecimal(0);
    private static final BigDecimal UPDATED_DISCOUNT_VALUE = new BigDecimal(1);

    private static final BigDecimal DEFAULT_MINIMUM_AMOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_MINIMUM_AMOUNT = new BigDecimal(1);

    private static final BigDecimal DEFAULT_MAXIMUM_DISCOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_MAXIMUM_DISCOUNT = new BigDecimal(1);

    private static final Integer DEFAULT_USAGE_LIMIT = 1;
    private static final Integer UPDATED_USAGE_LIMIT = 2;

    private static final Integer DEFAULT_USAGE_COUNT = 0;
    private static final Integer UPDATED_USAGE_COUNT = 1;

    private static final Integer DEFAULT_USER_USAGE_LIMIT = 1;
    private static final Integer UPDATED_USER_USAGE_LIMIT = 2;

    private static final Instant DEFAULT_START_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_START_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_END_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_END_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final String DEFAULT_APPLICABLE_PRODUCTS = "AAAAAAAAAA";
    private static final String UPDATED_APPLICABLE_PRODUCTS = "BBBBBBBBBB";

    private static final String DEFAULT_APPLICABLE_CATEGORIES = "AAAAAAAAAA";
    private static final String UPDATED_APPLICABLE_CATEGORIES = "BBBBBBBBBB";

    private static final String DEFAULT_EXCLUDED_PRODUCTS = "AAAAAAAAAA";
    private static final String UPDATED_EXCLUDED_PRODUCTS = "BBBBBBBBBB";

    private static final CustomerType DEFAULT_CUSTOMER_TYPE = CustomerType.B2C;
    private static final CustomerType UPDATED_CUSTOMER_TYPE = CustomerType.B2B;

    private static final Boolean DEFAULT_FIRST_TIME_ONLY = false;
    private static final Boolean UPDATED_FIRST_TIME_ONLY = true;

    private static final Boolean DEFAULT_STACKABLE = false;
    private static final Boolean UPDATED_STACKABLE = true;

    private static final String ENTITY_API_URL = "/api/coupons";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/coupons";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private CouponRepository couponRepository;

    @Autowired
    private CouponMapper couponMapper;

    @Autowired
    private CouponSearchRepository couponSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restCouponMockMvc;

    private Coupon coupon;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Coupon createEntity(EntityManager em) {
        Coupon coupon = new Coupon()
            .code(DEFAULT_CODE)
            .name(DEFAULT_NAME)
            .description(DEFAULT_DESCRIPTION)
            .discountType(DEFAULT_DISCOUNT_TYPE)
            .discountValue(DEFAULT_DISCOUNT_VALUE)
            .minimumAmount(DEFAULT_MINIMUM_AMOUNT)
            .maximumDiscount(DEFAULT_MAXIMUM_DISCOUNT)
            .usageLimit(DEFAULT_USAGE_LIMIT)
            .usageCount(DEFAULT_USAGE_COUNT)
            .userUsageLimit(DEFAULT_USER_USAGE_LIMIT)
            .startDate(DEFAULT_START_DATE)
            .endDate(DEFAULT_END_DATE)
            .isActive(DEFAULT_IS_ACTIVE)
            .applicableProducts(DEFAULT_APPLICABLE_PRODUCTS)
            .applicableCategories(DEFAULT_APPLICABLE_CATEGORIES)
            .excludedProducts(DEFAULT_EXCLUDED_PRODUCTS)
            .customerType(DEFAULT_CUSTOMER_TYPE)
            .firstTimeOnly(DEFAULT_FIRST_TIME_ONLY)
            .stackable(DEFAULT_STACKABLE);
        return coupon;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Coupon createUpdatedEntity(EntityManager em) {
        Coupon coupon = new Coupon()
            .code(UPDATED_CODE)
            .name(UPDATED_NAME)
            .description(UPDATED_DESCRIPTION)
            .discountType(UPDATED_DISCOUNT_TYPE)
            .discountValue(UPDATED_DISCOUNT_VALUE)
            .minimumAmount(UPDATED_MINIMUM_AMOUNT)
            .maximumDiscount(UPDATED_MAXIMUM_DISCOUNT)
            .usageLimit(UPDATED_USAGE_LIMIT)
            .usageCount(UPDATED_USAGE_COUNT)
            .userUsageLimit(UPDATED_USER_USAGE_LIMIT)
            .startDate(UPDATED_START_DATE)
            .endDate(UPDATED_END_DATE)
            .isActive(UPDATED_IS_ACTIVE)
            .applicableProducts(UPDATED_APPLICABLE_PRODUCTS)
            .applicableCategories(UPDATED_APPLICABLE_CATEGORIES)
            .excludedProducts(UPDATED_EXCLUDED_PRODUCTS)
            .customerType(UPDATED_CUSTOMER_TYPE)
            .firstTimeOnly(UPDATED_FIRST_TIME_ONLY)
            .stackable(UPDATED_STACKABLE);
        return coupon;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        couponSearchRepository.deleteAll();
        assertThat(couponSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        coupon = createEntity(em);
    }

    @Test
    @Transactional
    void createCoupon() throws Exception {
        int databaseSizeBeforeCreate = couponRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponSearchRepository.findAll());
        // Create the Coupon
        CouponDTO couponDTO = couponMapper.toDto(coupon);
        restCouponMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(couponDTO)))
            .andExpect(status().isCreated());

        // Validate the Coupon in the database
        List<Coupon> couponList = couponRepository.findAll();
        assertThat(couponList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        Coupon testCoupon = couponList.get(couponList.size() - 1);
        assertThat(testCoupon.getCode()).isEqualTo(DEFAULT_CODE);
        assertThat(testCoupon.getName()).isEqualTo(DEFAULT_NAME);
        assertThat(testCoupon.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testCoupon.getDiscountType()).isEqualTo(DEFAULT_DISCOUNT_TYPE);
        assertThat(testCoupon.getDiscountValue()).isEqualByComparingTo(DEFAULT_DISCOUNT_VALUE);
        assertThat(testCoupon.getMinimumAmount()).isEqualByComparingTo(DEFAULT_MINIMUM_AMOUNT);
        assertThat(testCoupon.getMaximumDiscount()).isEqualByComparingTo(DEFAULT_MAXIMUM_DISCOUNT);
        assertThat(testCoupon.getUsageLimit()).isEqualTo(DEFAULT_USAGE_LIMIT);
        assertThat(testCoupon.getUsageCount()).isEqualTo(DEFAULT_USAGE_COUNT);
        assertThat(testCoupon.getUserUsageLimit()).isEqualTo(DEFAULT_USER_USAGE_LIMIT);
        assertThat(testCoupon.getStartDate()).isEqualTo(DEFAULT_START_DATE);
        assertThat(testCoupon.getEndDate()).isEqualTo(DEFAULT_END_DATE);
        assertThat(testCoupon.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testCoupon.getApplicableProducts()).isEqualTo(DEFAULT_APPLICABLE_PRODUCTS);
        assertThat(testCoupon.getApplicableCategories()).isEqualTo(DEFAULT_APPLICABLE_CATEGORIES);
        assertThat(testCoupon.getExcludedProducts()).isEqualTo(DEFAULT_EXCLUDED_PRODUCTS);
        assertThat(testCoupon.getCustomerType()).isEqualTo(DEFAULT_CUSTOMER_TYPE);
        assertThat(testCoupon.getFirstTimeOnly()).isEqualTo(DEFAULT_FIRST_TIME_ONLY);
        assertThat(testCoupon.getStackable()).isEqualTo(DEFAULT_STACKABLE);
    }

    @Test
    @Transactional
    void createCouponWithExistingId() throws Exception {
        // Create the Coupon with an existing ID
        coupon.setId(1L);
        CouponDTO couponDTO = couponMapper.toDto(coupon);

        int databaseSizeBeforeCreate = couponRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restCouponMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(couponDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Coupon in the database
        List<Coupon> couponList = couponRepository.findAll();
        assertThat(couponList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCodeIsRequired() throws Exception {
        int databaseSizeBeforeTest = couponRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponSearchRepository.findAll());
        // set the field null
        coupon.setCode(null);

        // Create the Coupon, which fails.
        CouponDTO couponDTO = couponMapper.toDto(coupon);

        restCouponMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(couponDTO)))
            .andExpect(status().isBadRequest());

        List<Coupon> couponList = couponRepository.findAll();
        assertThat(couponList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        int databaseSizeBeforeTest = couponRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponSearchRepository.findAll());
        // set the field null
        coupon.setName(null);

        // Create the Coupon, which fails.
        CouponDTO couponDTO = couponMapper.toDto(coupon);

        restCouponMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(couponDTO)))
            .andExpect(status().isBadRequest());

        List<Coupon> couponList = couponRepository.findAll();
        assertThat(couponList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDiscountTypeIsRequired() throws Exception {
        int databaseSizeBeforeTest = couponRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponSearchRepository.findAll());
        // set the field null
        coupon.setDiscountType(null);

        // Create the Coupon, which fails.
        CouponDTO couponDTO = couponMapper.toDto(coupon);

        restCouponMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(couponDTO)))
            .andExpect(status().isBadRequest());

        List<Coupon> couponList = couponRepository.findAll();
        assertThat(couponList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDiscountValueIsRequired() throws Exception {
        int databaseSizeBeforeTest = couponRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponSearchRepository.findAll());
        // set the field null
        coupon.setDiscountValue(null);

        // Create the Coupon, which fails.
        CouponDTO couponDTO = couponMapper.toDto(coupon);

        restCouponMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(couponDTO)))
            .andExpect(status().isBadRequest());

        List<Coupon> couponList = couponRepository.findAll();
        assertThat(couponList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkStartDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = couponRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponSearchRepository.findAll());
        // set the field null
        coupon.setStartDate(null);

        // Create the Coupon, which fails.
        CouponDTO couponDTO = couponMapper.toDto(coupon);

        restCouponMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(couponDTO)))
            .andExpect(status().isBadRequest());

        List<Coupon> couponList = couponRepository.findAll();
        assertThat(couponList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkEndDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = couponRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponSearchRepository.findAll());
        // set the field null
        coupon.setEndDate(null);

        // Create the Coupon, which fails.
        CouponDTO couponDTO = couponMapper.toDto(coupon);

        restCouponMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(couponDTO)))
            .andExpect(status().isBadRequest());

        List<Coupon> couponList = couponRepository.findAll();
        assertThat(couponList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = couponRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponSearchRepository.findAll());
        // set the field null
        coupon.setIsActive(null);

        // Create the Coupon, which fails.
        CouponDTO couponDTO = couponMapper.toDto(coupon);

        restCouponMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(couponDTO)))
            .andExpect(status().isBadRequest());

        List<Coupon> couponList = couponRepository.findAll();
        assertThat(couponList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllCoupons() throws Exception {
        // Initialize the database
        couponRepository.saveAndFlush(coupon);

        // Get all the couponList
        restCouponMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(coupon.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].discountType").value(hasItem(DEFAULT_DISCOUNT_TYPE.toString())))
            .andExpect(jsonPath("$.[*].discountValue").value(hasItem(sameNumber(DEFAULT_DISCOUNT_VALUE))))
            .andExpect(jsonPath("$.[*].minimumAmount").value(hasItem(sameNumber(DEFAULT_MINIMUM_AMOUNT))))
            .andExpect(jsonPath("$.[*].maximumDiscount").value(hasItem(sameNumber(DEFAULT_MAXIMUM_DISCOUNT))))
            .andExpect(jsonPath("$.[*].usageLimit").value(hasItem(DEFAULT_USAGE_LIMIT)))
            .andExpect(jsonPath("$.[*].usageCount").value(hasItem(DEFAULT_USAGE_COUNT)))
            .andExpect(jsonPath("$.[*].userUsageLimit").value(hasItem(DEFAULT_USER_USAGE_LIMIT)))
            .andExpect(jsonPath("$.[*].startDate").value(hasItem(DEFAULT_START_DATE.toString())))
            .andExpect(jsonPath("$.[*].endDate").value(hasItem(DEFAULT_END_DATE.toString())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].applicableProducts").value(hasItem(DEFAULT_APPLICABLE_PRODUCTS)))
            .andExpect(jsonPath("$.[*].applicableCategories").value(hasItem(DEFAULT_APPLICABLE_CATEGORIES)))
            .andExpect(jsonPath("$.[*].excludedProducts").value(hasItem(DEFAULT_EXCLUDED_PRODUCTS)))
            .andExpect(jsonPath("$.[*].customerType").value(hasItem(DEFAULT_CUSTOMER_TYPE.toString())))
            .andExpect(jsonPath("$.[*].firstTimeOnly").value(hasItem(DEFAULT_FIRST_TIME_ONLY.booleanValue())))
            .andExpect(jsonPath("$.[*].stackable").value(hasItem(DEFAULT_STACKABLE.booleanValue())));
    }

    @Test
    @Transactional
    void getCoupon() throws Exception {
        // Initialize the database
        couponRepository.saveAndFlush(coupon);

        // Get the coupon
        restCouponMockMvc
            .perform(get(ENTITY_API_URL_ID, coupon.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(coupon.getId().intValue()))
            .andExpect(jsonPath("$.code").value(DEFAULT_CODE))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.discountType").value(DEFAULT_DISCOUNT_TYPE.toString()))
            .andExpect(jsonPath("$.discountValue").value(sameNumber(DEFAULT_DISCOUNT_VALUE)))
            .andExpect(jsonPath("$.minimumAmount").value(sameNumber(DEFAULT_MINIMUM_AMOUNT)))
            .andExpect(jsonPath("$.maximumDiscount").value(sameNumber(DEFAULT_MAXIMUM_DISCOUNT)))
            .andExpect(jsonPath("$.usageLimit").value(DEFAULT_USAGE_LIMIT))
            .andExpect(jsonPath("$.usageCount").value(DEFAULT_USAGE_COUNT))
            .andExpect(jsonPath("$.userUsageLimit").value(DEFAULT_USER_USAGE_LIMIT))
            .andExpect(jsonPath("$.startDate").value(DEFAULT_START_DATE.toString()))
            .andExpect(jsonPath("$.endDate").value(DEFAULT_END_DATE.toString()))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.applicableProducts").value(DEFAULT_APPLICABLE_PRODUCTS))
            .andExpect(jsonPath("$.applicableCategories").value(DEFAULT_APPLICABLE_CATEGORIES))
            .andExpect(jsonPath("$.excludedProducts").value(DEFAULT_EXCLUDED_PRODUCTS))
            .andExpect(jsonPath("$.customerType").value(DEFAULT_CUSTOMER_TYPE.toString()))
            .andExpect(jsonPath("$.firstTimeOnly").value(DEFAULT_FIRST_TIME_ONLY.booleanValue()))
            .andExpect(jsonPath("$.stackable").value(DEFAULT_STACKABLE.booleanValue()));
    }

    @Test
    @Transactional
    void getNonExistingCoupon() throws Exception {
        // Get the coupon
        restCouponMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingCoupon() throws Exception {
        // Initialize the database
        couponRepository.saveAndFlush(coupon);

        int databaseSizeBeforeUpdate = couponRepository.findAll().size();
        couponSearchRepository.save(coupon);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponSearchRepository.findAll());

        // Update the coupon
        Coupon updatedCoupon = couponRepository.findById(coupon.getId()).get();
        // Disconnect from session so that the updates on updatedCoupon are not directly saved in db
        em.detach(updatedCoupon);
        updatedCoupon
            .code(UPDATED_CODE)
            .name(UPDATED_NAME)
            .description(UPDATED_DESCRIPTION)
            .discountType(UPDATED_DISCOUNT_TYPE)
            .discountValue(UPDATED_DISCOUNT_VALUE)
            .minimumAmount(UPDATED_MINIMUM_AMOUNT)
            .maximumDiscount(UPDATED_MAXIMUM_DISCOUNT)
            .usageLimit(UPDATED_USAGE_LIMIT)
            .usageCount(UPDATED_USAGE_COUNT)
            .userUsageLimit(UPDATED_USER_USAGE_LIMIT)
            .startDate(UPDATED_START_DATE)
            .endDate(UPDATED_END_DATE)
            .isActive(UPDATED_IS_ACTIVE)
            .applicableProducts(UPDATED_APPLICABLE_PRODUCTS)
            .applicableCategories(UPDATED_APPLICABLE_CATEGORIES)
            .excludedProducts(UPDATED_EXCLUDED_PRODUCTS)
            .customerType(UPDATED_CUSTOMER_TYPE)
            .firstTimeOnly(UPDATED_FIRST_TIME_ONLY)
            .stackable(UPDATED_STACKABLE);
        CouponDTO couponDTO = couponMapper.toDto(updatedCoupon);

        restCouponMockMvc
            .perform(
                put(ENTITY_API_URL_ID, couponDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(couponDTO))
            )
            .andExpect(status().isOk());

        // Validate the Coupon in the database
        List<Coupon> couponList = couponRepository.findAll();
        assertThat(couponList).hasSize(databaseSizeBeforeUpdate);
        Coupon testCoupon = couponList.get(couponList.size() - 1);
        assertThat(testCoupon.getCode()).isEqualTo(UPDATED_CODE);
        assertThat(testCoupon.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testCoupon.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testCoupon.getDiscountType()).isEqualTo(UPDATED_DISCOUNT_TYPE);
        assertThat(testCoupon.getDiscountValue()).isEqualByComparingTo(UPDATED_DISCOUNT_VALUE);
        assertThat(testCoupon.getMinimumAmount()).isEqualByComparingTo(UPDATED_MINIMUM_AMOUNT);
        assertThat(testCoupon.getMaximumDiscount()).isEqualByComparingTo(UPDATED_MAXIMUM_DISCOUNT);
        assertThat(testCoupon.getUsageLimit()).isEqualTo(UPDATED_USAGE_LIMIT);
        assertThat(testCoupon.getUsageCount()).isEqualTo(UPDATED_USAGE_COUNT);
        assertThat(testCoupon.getUserUsageLimit()).isEqualTo(UPDATED_USER_USAGE_LIMIT);
        assertThat(testCoupon.getStartDate()).isEqualTo(UPDATED_START_DATE);
        assertThat(testCoupon.getEndDate()).isEqualTo(UPDATED_END_DATE);
        assertThat(testCoupon.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testCoupon.getApplicableProducts()).isEqualTo(UPDATED_APPLICABLE_PRODUCTS);
        assertThat(testCoupon.getApplicableCategories()).isEqualTo(UPDATED_APPLICABLE_CATEGORIES);
        assertThat(testCoupon.getExcludedProducts()).isEqualTo(UPDATED_EXCLUDED_PRODUCTS);
        assertThat(testCoupon.getCustomerType()).isEqualTo(UPDATED_CUSTOMER_TYPE);
        assertThat(testCoupon.getFirstTimeOnly()).isEqualTo(UPDATED_FIRST_TIME_ONLY);
        assertThat(testCoupon.getStackable()).isEqualTo(UPDATED_STACKABLE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<Coupon> couponSearchList = IterableUtils.toList(couponSearchRepository.findAll());
                Coupon testCouponSearch = couponSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testCouponSearch.getCode()).isEqualTo(UPDATED_CODE);
                assertThat(testCouponSearch.getName()).isEqualTo(UPDATED_NAME);
                assertThat(testCouponSearch.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
                assertThat(testCouponSearch.getDiscountType()).isEqualTo(UPDATED_DISCOUNT_TYPE);
                assertThat(testCouponSearch.getDiscountValue()).isEqualByComparingTo(UPDATED_DISCOUNT_VALUE);
                assertThat(testCouponSearch.getMinimumAmount()).isEqualByComparingTo(UPDATED_MINIMUM_AMOUNT);
                assertThat(testCouponSearch.getMaximumDiscount()).isEqualByComparingTo(UPDATED_MAXIMUM_DISCOUNT);
                assertThat(testCouponSearch.getUsageLimit()).isEqualTo(UPDATED_USAGE_LIMIT);
                assertThat(testCouponSearch.getUsageCount()).isEqualTo(UPDATED_USAGE_COUNT);
                assertThat(testCouponSearch.getUserUsageLimit()).isEqualTo(UPDATED_USER_USAGE_LIMIT);
                assertThat(testCouponSearch.getStartDate()).isEqualTo(UPDATED_START_DATE);
                assertThat(testCouponSearch.getEndDate()).isEqualTo(UPDATED_END_DATE);
                assertThat(testCouponSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testCouponSearch.getApplicableProducts()).isEqualTo(UPDATED_APPLICABLE_PRODUCTS);
                assertThat(testCouponSearch.getApplicableCategories()).isEqualTo(UPDATED_APPLICABLE_CATEGORIES);
                assertThat(testCouponSearch.getExcludedProducts()).isEqualTo(UPDATED_EXCLUDED_PRODUCTS);
                assertThat(testCouponSearch.getCustomerType()).isEqualTo(UPDATED_CUSTOMER_TYPE);
                assertThat(testCouponSearch.getFirstTimeOnly()).isEqualTo(UPDATED_FIRST_TIME_ONLY);
                assertThat(testCouponSearch.getStackable()).isEqualTo(UPDATED_STACKABLE);
            });
    }

    @Test
    @Transactional
    void putNonExistingCoupon() throws Exception {
        int databaseSizeBeforeUpdate = couponRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponSearchRepository.findAll());
        coupon.setId(count.incrementAndGet());

        // Create the Coupon
        CouponDTO couponDTO = couponMapper.toDto(coupon);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCouponMockMvc
            .perform(
                put(ENTITY_API_URL_ID, couponDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(couponDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Coupon in the database
        List<Coupon> couponList = couponRepository.findAll();
        assertThat(couponList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchCoupon() throws Exception {
        int databaseSizeBeforeUpdate = couponRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponSearchRepository.findAll());
        coupon.setId(count.incrementAndGet());

        // Create the Coupon
        CouponDTO couponDTO = couponMapper.toDto(coupon);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCouponMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(couponDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Coupon in the database
        List<Coupon> couponList = couponRepository.findAll();
        assertThat(couponList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamCoupon() throws Exception {
        int databaseSizeBeforeUpdate = couponRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponSearchRepository.findAll());
        coupon.setId(count.incrementAndGet());

        // Create the Coupon
        CouponDTO couponDTO = couponMapper.toDto(coupon);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCouponMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(couponDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Coupon in the database
        List<Coupon> couponList = couponRepository.findAll();
        assertThat(couponList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateCouponWithPatch() throws Exception {
        // Initialize the database
        couponRepository.saveAndFlush(coupon);

        int databaseSizeBeforeUpdate = couponRepository.findAll().size();

        // Update the coupon using partial update
        Coupon partialUpdatedCoupon = new Coupon();
        partialUpdatedCoupon.setId(coupon.getId());

        partialUpdatedCoupon
            .code(UPDATED_CODE)
            .name(UPDATED_NAME)
            .discountType(UPDATED_DISCOUNT_TYPE)
            .discountValue(UPDATED_DISCOUNT_VALUE)
            .usageLimit(UPDATED_USAGE_LIMIT)
            .usageCount(UPDATED_USAGE_COUNT)
            .userUsageLimit(UPDATED_USER_USAGE_LIMIT)
            .startDate(UPDATED_START_DATE)
            .isActive(UPDATED_IS_ACTIVE)
            .firstTimeOnly(UPDATED_FIRST_TIME_ONLY)
            .stackable(UPDATED_STACKABLE);

        restCouponMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCoupon.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedCoupon))
            )
            .andExpect(status().isOk());

        // Validate the Coupon in the database
        List<Coupon> couponList = couponRepository.findAll();
        assertThat(couponList).hasSize(databaseSizeBeforeUpdate);
        Coupon testCoupon = couponList.get(couponList.size() - 1);
        assertThat(testCoupon.getCode()).isEqualTo(UPDATED_CODE);
        assertThat(testCoupon.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testCoupon.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testCoupon.getDiscountType()).isEqualTo(UPDATED_DISCOUNT_TYPE);
        assertThat(testCoupon.getDiscountValue()).isEqualByComparingTo(UPDATED_DISCOUNT_VALUE);
        assertThat(testCoupon.getMinimumAmount()).isEqualByComparingTo(DEFAULT_MINIMUM_AMOUNT);
        assertThat(testCoupon.getMaximumDiscount()).isEqualByComparingTo(DEFAULT_MAXIMUM_DISCOUNT);
        assertThat(testCoupon.getUsageLimit()).isEqualTo(UPDATED_USAGE_LIMIT);
        assertThat(testCoupon.getUsageCount()).isEqualTo(UPDATED_USAGE_COUNT);
        assertThat(testCoupon.getUserUsageLimit()).isEqualTo(UPDATED_USER_USAGE_LIMIT);
        assertThat(testCoupon.getStartDate()).isEqualTo(UPDATED_START_DATE);
        assertThat(testCoupon.getEndDate()).isEqualTo(DEFAULT_END_DATE);
        assertThat(testCoupon.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testCoupon.getApplicableProducts()).isEqualTo(DEFAULT_APPLICABLE_PRODUCTS);
        assertThat(testCoupon.getApplicableCategories()).isEqualTo(DEFAULT_APPLICABLE_CATEGORIES);
        assertThat(testCoupon.getExcludedProducts()).isEqualTo(DEFAULT_EXCLUDED_PRODUCTS);
        assertThat(testCoupon.getCustomerType()).isEqualTo(DEFAULT_CUSTOMER_TYPE);
        assertThat(testCoupon.getFirstTimeOnly()).isEqualTo(UPDATED_FIRST_TIME_ONLY);
        assertThat(testCoupon.getStackable()).isEqualTo(UPDATED_STACKABLE);
    }

    @Test
    @Transactional
    void fullUpdateCouponWithPatch() throws Exception {
        // Initialize the database
        couponRepository.saveAndFlush(coupon);

        int databaseSizeBeforeUpdate = couponRepository.findAll().size();

        // Update the coupon using partial update
        Coupon partialUpdatedCoupon = new Coupon();
        partialUpdatedCoupon.setId(coupon.getId());

        partialUpdatedCoupon
            .code(UPDATED_CODE)
            .name(UPDATED_NAME)
            .description(UPDATED_DESCRIPTION)
            .discountType(UPDATED_DISCOUNT_TYPE)
            .discountValue(UPDATED_DISCOUNT_VALUE)
            .minimumAmount(UPDATED_MINIMUM_AMOUNT)
            .maximumDiscount(UPDATED_MAXIMUM_DISCOUNT)
            .usageLimit(UPDATED_USAGE_LIMIT)
            .usageCount(UPDATED_USAGE_COUNT)
            .userUsageLimit(UPDATED_USER_USAGE_LIMIT)
            .startDate(UPDATED_START_DATE)
            .endDate(UPDATED_END_DATE)
            .isActive(UPDATED_IS_ACTIVE)
            .applicableProducts(UPDATED_APPLICABLE_PRODUCTS)
            .applicableCategories(UPDATED_APPLICABLE_CATEGORIES)
            .excludedProducts(UPDATED_EXCLUDED_PRODUCTS)
            .customerType(UPDATED_CUSTOMER_TYPE)
            .firstTimeOnly(UPDATED_FIRST_TIME_ONLY)
            .stackable(UPDATED_STACKABLE);

        restCouponMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCoupon.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedCoupon))
            )
            .andExpect(status().isOk());

        // Validate the Coupon in the database
        List<Coupon> couponList = couponRepository.findAll();
        assertThat(couponList).hasSize(databaseSizeBeforeUpdate);
        Coupon testCoupon = couponList.get(couponList.size() - 1);
        assertThat(testCoupon.getCode()).isEqualTo(UPDATED_CODE);
        assertThat(testCoupon.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testCoupon.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testCoupon.getDiscountType()).isEqualTo(UPDATED_DISCOUNT_TYPE);
        assertThat(testCoupon.getDiscountValue()).isEqualByComparingTo(UPDATED_DISCOUNT_VALUE);
        assertThat(testCoupon.getMinimumAmount()).isEqualByComparingTo(UPDATED_MINIMUM_AMOUNT);
        assertThat(testCoupon.getMaximumDiscount()).isEqualByComparingTo(UPDATED_MAXIMUM_DISCOUNT);
        assertThat(testCoupon.getUsageLimit()).isEqualTo(UPDATED_USAGE_LIMIT);
        assertThat(testCoupon.getUsageCount()).isEqualTo(UPDATED_USAGE_COUNT);
        assertThat(testCoupon.getUserUsageLimit()).isEqualTo(UPDATED_USER_USAGE_LIMIT);
        assertThat(testCoupon.getStartDate()).isEqualTo(UPDATED_START_DATE);
        assertThat(testCoupon.getEndDate()).isEqualTo(UPDATED_END_DATE);
        assertThat(testCoupon.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testCoupon.getApplicableProducts()).isEqualTo(UPDATED_APPLICABLE_PRODUCTS);
        assertThat(testCoupon.getApplicableCategories()).isEqualTo(UPDATED_APPLICABLE_CATEGORIES);
        assertThat(testCoupon.getExcludedProducts()).isEqualTo(UPDATED_EXCLUDED_PRODUCTS);
        assertThat(testCoupon.getCustomerType()).isEqualTo(UPDATED_CUSTOMER_TYPE);
        assertThat(testCoupon.getFirstTimeOnly()).isEqualTo(UPDATED_FIRST_TIME_ONLY);
        assertThat(testCoupon.getStackable()).isEqualTo(UPDATED_STACKABLE);
    }

    @Test
    @Transactional
    void patchNonExistingCoupon() throws Exception {
        int databaseSizeBeforeUpdate = couponRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponSearchRepository.findAll());
        coupon.setId(count.incrementAndGet());

        // Create the Coupon
        CouponDTO couponDTO = couponMapper.toDto(coupon);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCouponMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, couponDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(couponDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Coupon in the database
        List<Coupon> couponList = couponRepository.findAll();
        assertThat(couponList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchCoupon() throws Exception {
        int databaseSizeBeforeUpdate = couponRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponSearchRepository.findAll());
        coupon.setId(count.incrementAndGet());

        // Create the Coupon
        CouponDTO couponDTO = couponMapper.toDto(coupon);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCouponMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(couponDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Coupon in the database
        List<Coupon> couponList = couponRepository.findAll();
        assertThat(couponList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamCoupon() throws Exception {
        int databaseSizeBeforeUpdate = couponRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponSearchRepository.findAll());
        coupon.setId(count.incrementAndGet());

        // Create the Coupon
        CouponDTO couponDTO = couponMapper.toDto(coupon);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCouponMockMvc
            .perform(
                patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(TestUtil.convertObjectToJsonBytes(couponDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the Coupon in the database
        List<Coupon> couponList = couponRepository.findAll();
        assertThat(couponList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteCoupon() throws Exception {
        // Initialize the database
        couponRepository.saveAndFlush(coupon);
        couponRepository.save(coupon);
        couponSearchRepository.save(coupon);

        int databaseSizeBeforeDelete = couponRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the coupon
        restCouponMockMvc
            .perform(delete(ENTITY_API_URL_ID, coupon.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<Coupon> couponList = couponRepository.findAll();
        assertThat(couponList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchCoupon() throws Exception {
        // Initialize the database
        coupon = couponRepository.saveAndFlush(coupon);
        couponSearchRepository.save(coupon);

        // Search the coupon
        restCouponMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + coupon.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(coupon.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].discountType").value(hasItem(DEFAULT_DISCOUNT_TYPE.toString())))
            .andExpect(jsonPath("$.[*].discountValue").value(hasItem(sameNumber(DEFAULT_DISCOUNT_VALUE))))
            .andExpect(jsonPath("$.[*].minimumAmount").value(hasItem(sameNumber(DEFAULT_MINIMUM_AMOUNT))))
            .andExpect(jsonPath("$.[*].maximumDiscount").value(hasItem(sameNumber(DEFAULT_MAXIMUM_DISCOUNT))))
            .andExpect(jsonPath("$.[*].usageLimit").value(hasItem(DEFAULT_USAGE_LIMIT)))
            .andExpect(jsonPath("$.[*].usageCount").value(hasItem(DEFAULT_USAGE_COUNT)))
            .andExpect(jsonPath("$.[*].userUsageLimit").value(hasItem(DEFAULT_USER_USAGE_LIMIT)))
            .andExpect(jsonPath("$.[*].startDate").value(hasItem(DEFAULT_START_DATE.toString())))
            .andExpect(jsonPath("$.[*].endDate").value(hasItem(DEFAULT_END_DATE.toString())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].applicableProducts").value(hasItem(DEFAULT_APPLICABLE_PRODUCTS)))
            .andExpect(jsonPath("$.[*].applicableCategories").value(hasItem(DEFAULT_APPLICABLE_CATEGORIES)))
            .andExpect(jsonPath("$.[*].excludedProducts").value(hasItem(DEFAULT_EXCLUDED_PRODUCTS)))
            .andExpect(jsonPath("$.[*].customerType").value(hasItem(DEFAULT_CUSTOMER_TYPE.toString())))
            .andExpect(jsonPath("$.[*].firstTimeOnly").value(hasItem(DEFAULT_FIRST_TIME_ONLY.booleanValue())))
            .andExpect(jsonPath("$.[*].stackable").value(hasItem(DEFAULT_STACKABLE.booleanValue())));
    }
}
