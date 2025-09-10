package com.ecom.web.rest;

import static com.ecom.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.CouponUsage;
import com.ecom.repository.CouponUsageRepository;
import com.ecom.repository.search.CouponUsageSearchRepository;
import com.ecom.service.dto.CouponUsageDTO;
import com.ecom.service.mapper.CouponUsageMapper;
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
 * Integration tests for the {@link CouponUsageResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class CouponUsageResourceIT {

    private static final Instant DEFAULT_USAGE_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_USAGE_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final BigDecimal DEFAULT_DISCOUNT_AMOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_DISCOUNT_AMOUNT = new BigDecimal(1);

    private static final BigDecimal DEFAULT_ORDER_AMOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_ORDER_AMOUNT = new BigDecimal(1);

    private static final String ENTITY_API_URL = "/api/coupon-usages";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/coupon-usages";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private CouponUsageRepository couponUsageRepository;

    @Autowired
    private CouponUsageMapper couponUsageMapper;

    @Autowired
    private CouponUsageSearchRepository couponUsageSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restCouponUsageMockMvc;

    private CouponUsage couponUsage;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static CouponUsage createEntity(EntityManager em) {
        CouponUsage couponUsage = new CouponUsage()
            .usageDate(DEFAULT_USAGE_DATE)
            .discountAmount(DEFAULT_DISCOUNT_AMOUNT)
            .orderAmount(DEFAULT_ORDER_AMOUNT);
        return couponUsage;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static CouponUsage createUpdatedEntity(EntityManager em) {
        CouponUsage couponUsage = new CouponUsage()
            .usageDate(UPDATED_USAGE_DATE)
            .discountAmount(UPDATED_DISCOUNT_AMOUNT)
            .orderAmount(UPDATED_ORDER_AMOUNT);
        return couponUsage;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        couponUsageSearchRepository.deleteAll();
        assertThat(couponUsageSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        couponUsage = createEntity(em);
    }

    @Test
    @Transactional
    void createCouponUsage() throws Exception {
        int databaseSizeBeforeCreate = couponUsageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponUsageSearchRepository.findAll());
        // Create the CouponUsage
        CouponUsageDTO couponUsageDTO = couponUsageMapper.toDto(couponUsage);
        restCouponUsageMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(couponUsageDTO))
            )
            .andExpect(status().isCreated());

        // Validate the CouponUsage in the database
        List<CouponUsage> couponUsageList = couponUsageRepository.findAll();
        assertThat(couponUsageList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponUsageSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        CouponUsage testCouponUsage = couponUsageList.get(couponUsageList.size() - 1);
        assertThat(testCouponUsage.getUsageDate()).isEqualTo(DEFAULT_USAGE_DATE);
        assertThat(testCouponUsage.getDiscountAmount()).isEqualByComparingTo(DEFAULT_DISCOUNT_AMOUNT);
        assertThat(testCouponUsage.getOrderAmount()).isEqualByComparingTo(DEFAULT_ORDER_AMOUNT);
    }

    @Test
    @Transactional
    void createCouponUsageWithExistingId() throws Exception {
        // Create the CouponUsage with an existing ID
        couponUsage.setId(1L);
        CouponUsageDTO couponUsageDTO = couponUsageMapper.toDto(couponUsage);

        int databaseSizeBeforeCreate = couponUsageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponUsageSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restCouponUsageMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(couponUsageDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CouponUsage in the database
        List<CouponUsage> couponUsageList = couponUsageRepository.findAll();
        assertThat(couponUsageList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponUsageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkUsageDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = couponUsageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponUsageSearchRepository.findAll());
        // set the field null
        couponUsage.setUsageDate(null);

        // Create the CouponUsage, which fails.
        CouponUsageDTO couponUsageDTO = couponUsageMapper.toDto(couponUsage);

        restCouponUsageMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(couponUsageDTO))
            )
            .andExpect(status().isBadRequest());

        List<CouponUsage> couponUsageList = couponUsageRepository.findAll();
        assertThat(couponUsageList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponUsageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDiscountAmountIsRequired() throws Exception {
        int databaseSizeBeforeTest = couponUsageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponUsageSearchRepository.findAll());
        // set the field null
        couponUsage.setDiscountAmount(null);

        // Create the CouponUsage, which fails.
        CouponUsageDTO couponUsageDTO = couponUsageMapper.toDto(couponUsage);

        restCouponUsageMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(couponUsageDTO))
            )
            .andExpect(status().isBadRequest());

        List<CouponUsage> couponUsageList = couponUsageRepository.findAll();
        assertThat(couponUsageList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponUsageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkOrderAmountIsRequired() throws Exception {
        int databaseSizeBeforeTest = couponUsageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponUsageSearchRepository.findAll());
        // set the field null
        couponUsage.setOrderAmount(null);

        // Create the CouponUsage, which fails.
        CouponUsageDTO couponUsageDTO = couponUsageMapper.toDto(couponUsage);

        restCouponUsageMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(couponUsageDTO))
            )
            .andExpect(status().isBadRequest());

        List<CouponUsage> couponUsageList = couponUsageRepository.findAll();
        assertThat(couponUsageList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponUsageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllCouponUsages() throws Exception {
        // Initialize the database
        couponUsageRepository.saveAndFlush(couponUsage);

        // Get all the couponUsageList
        restCouponUsageMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(couponUsage.getId().intValue())))
            .andExpect(jsonPath("$.[*].usageDate").value(hasItem(DEFAULT_USAGE_DATE.toString())))
            .andExpect(jsonPath("$.[*].discountAmount").value(hasItem(sameNumber(DEFAULT_DISCOUNT_AMOUNT))))
            .andExpect(jsonPath("$.[*].orderAmount").value(hasItem(sameNumber(DEFAULT_ORDER_AMOUNT))));
    }

    @Test
    @Transactional
    void getCouponUsage() throws Exception {
        // Initialize the database
        couponUsageRepository.saveAndFlush(couponUsage);

        // Get the couponUsage
        restCouponUsageMockMvc
            .perform(get(ENTITY_API_URL_ID, couponUsage.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(couponUsage.getId().intValue()))
            .andExpect(jsonPath("$.usageDate").value(DEFAULT_USAGE_DATE.toString()))
            .andExpect(jsonPath("$.discountAmount").value(sameNumber(DEFAULT_DISCOUNT_AMOUNT)))
            .andExpect(jsonPath("$.orderAmount").value(sameNumber(DEFAULT_ORDER_AMOUNT)));
    }

    @Test
    @Transactional
    void getNonExistingCouponUsage() throws Exception {
        // Get the couponUsage
        restCouponUsageMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingCouponUsage() throws Exception {
        // Initialize the database
        couponUsageRepository.saveAndFlush(couponUsage);

        int databaseSizeBeforeUpdate = couponUsageRepository.findAll().size();
        couponUsageSearchRepository.save(couponUsage);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponUsageSearchRepository.findAll());

        // Update the couponUsage
        CouponUsage updatedCouponUsage = couponUsageRepository.findById(couponUsage.getId()).get();
        // Disconnect from session so that the updates on updatedCouponUsage are not directly saved in db
        em.detach(updatedCouponUsage);
        updatedCouponUsage.usageDate(UPDATED_USAGE_DATE).discountAmount(UPDATED_DISCOUNT_AMOUNT).orderAmount(UPDATED_ORDER_AMOUNT);
        CouponUsageDTO couponUsageDTO = couponUsageMapper.toDto(updatedCouponUsage);

        restCouponUsageMockMvc
            .perform(
                put(ENTITY_API_URL_ID, couponUsageDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(couponUsageDTO))
            )
            .andExpect(status().isOk());

        // Validate the CouponUsage in the database
        List<CouponUsage> couponUsageList = couponUsageRepository.findAll();
        assertThat(couponUsageList).hasSize(databaseSizeBeforeUpdate);
        CouponUsage testCouponUsage = couponUsageList.get(couponUsageList.size() - 1);
        assertThat(testCouponUsage.getUsageDate()).isEqualTo(UPDATED_USAGE_DATE);
        assertThat(testCouponUsage.getDiscountAmount()).isEqualByComparingTo(UPDATED_DISCOUNT_AMOUNT);
        assertThat(testCouponUsage.getOrderAmount()).isEqualByComparingTo(UPDATED_ORDER_AMOUNT);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponUsageSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<CouponUsage> couponUsageSearchList = IterableUtils.toList(couponUsageSearchRepository.findAll());
                CouponUsage testCouponUsageSearch = couponUsageSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testCouponUsageSearch.getUsageDate()).isEqualTo(UPDATED_USAGE_DATE);
                assertThat(testCouponUsageSearch.getDiscountAmount()).isEqualByComparingTo(UPDATED_DISCOUNT_AMOUNT);
                assertThat(testCouponUsageSearch.getOrderAmount()).isEqualByComparingTo(UPDATED_ORDER_AMOUNT);
            });
    }

    @Test
    @Transactional
    void putNonExistingCouponUsage() throws Exception {
        int databaseSizeBeforeUpdate = couponUsageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponUsageSearchRepository.findAll());
        couponUsage.setId(count.incrementAndGet());

        // Create the CouponUsage
        CouponUsageDTO couponUsageDTO = couponUsageMapper.toDto(couponUsage);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCouponUsageMockMvc
            .perform(
                put(ENTITY_API_URL_ID, couponUsageDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(couponUsageDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CouponUsage in the database
        List<CouponUsage> couponUsageList = couponUsageRepository.findAll();
        assertThat(couponUsageList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponUsageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchCouponUsage() throws Exception {
        int databaseSizeBeforeUpdate = couponUsageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponUsageSearchRepository.findAll());
        couponUsage.setId(count.incrementAndGet());

        // Create the CouponUsage
        CouponUsageDTO couponUsageDTO = couponUsageMapper.toDto(couponUsage);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCouponUsageMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(couponUsageDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CouponUsage in the database
        List<CouponUsage> couponUsageList = couponUsageRepository.findAll();
        assertThat(couponUsageList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponUsageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamCouponUsage() throws Exception {
        int databaseSizeBeforeUpdate = couponUsageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponUsageSearchRepository.findAll());
        couponUsage.setId(count.incrementAndGet());

        // Create the CouponUsage
        CouponUsageDTO couponUsageDTO = couponUsageMapper.toDto(couponUsage);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCouponUsageMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(couponUsageDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the CouponUsage in the database
        List<CouponUsage> couponUsageList = couponUsageRepository.findAll();
        assertThat(couponUsageList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponUsageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateCouponUsageWithPatch() throws Exception {
        // Initialize the database
        couponUsageRepository.saveAndFlush(couponUsage);

        int databaseSizeBeforeUpdate = couponUsageRepository.findAll().size();

        // Update the couponUsage using partial update
        CouponUsage partialUpdatedCouponUsage = new CouponUsage();
        partialUpdatedCouponUsage.setId(couponUsage.getId());

        partialUpdatedCouponUsage.usageDate(UPDATED_USAGE_DATE).discountAmount(UPDATED_DISCOUNT_AMOUNT);

        restCouponUsageMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCouponUsage.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedCouponUsage))
            )
            .andExpect(status().isOk());

        // Validate the CouponUsage in the database
        List<CouponUsage> couponUsageList = couponUsageRepository.findAll();
        assertThat(couponUsageList).hasSize(databaseSizeBeforeUpdate);
        CouponUsage testCouponUsage = couponUsageList.get(couponUsageList.size() - 1);
        assertThat(testCouponUsage.getUsageDate()).isEqualTo(UPDATED_USAGE_DATE);
        assertThat(testCouponUsage.getDiscountAmount()).isEqualByComparingTo(UPDATED_DISCOUNT_AMOUNT);
        assertThat(testCouponUsage.getOrderAmount()).isEqualByComparingTo(DEFAULT_ORDER_AMOUNT);
    }

    @Test
    @Transactional
    void fullUpdateCouponUsageWithPatch() throws Exception {
        // Initialize the database
        couponUsageRepository.saveAndFlush(couponUsage);

        int databaseSizeBeforeUpdate = couponUsageRepository.findAll().size();

        // Update the couponUsage using partial update
        CouponUsage partialUpdatedCouponUsage = new CouponUsage();
        partialUpdatedCouponUsage.setId(couponUsage.getId());

        partialUpdatedCouponUsage.usageDate(UPDATED_USAGE_DATE).discountAmount(UPDATED_DISCOUNT_AMOUNT).orderAmount(UPDATED_ORDER_AMOUNT);

        restCouponUsageMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCouponUsage.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedCouponUsage))
            )
            .andExpect(status().isOk());

        // Validate the CouponUsage in the database
        List<CouponUsage> couponUsageList = couponUsageRepository.findAll();
        assertThat(couponUsageList).hasSize(databaseSizeBeforeUpdate);
        CouponUsage testCouponUsage = couponUsageList.get(couponUsageList.size() - 1);
        assertThat(testCouponUsage.getUsageDate()).isEqualTo(UPDATED_USAGE_DATE);
        assertThat(testCouponUsage.getDiscountAmount()).isEqualByComparingTo(UPDATED_DISCOUNT_AMOUNT);
        assertThat(testCouponUsage.getOrderAmount()).isEqualByComparingTo(UPDATED_ORDER_AMOUNT);
    }

    @Test
    @Transactional
    void patchNonExistingCouponUsage() throws Exception {
        int databaseSizeBeforeUpdate = couponUsageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponUsageSearchRepository.findAll());
        couponUsage.setId(count.incrementAndGet());

        // Create the CouponUsage
        CouponUsageDTO couponUsageDTO = couponUsageMapper.toDto(couponUsage);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCouponUsageMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, couponUsageDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(couponUsageDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CouponUsage in the database
        List<CouponUsage> couponUsageList = couponUsageRepository.findAll();
        assertThat(couponUsageList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponUsageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchCouponUsage() throws Exception {
        int databaseSizeBeforeUpdate = couponUsageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponUsageSearchRepository.findAll());
        couponUsage.setId(count.incrementAndGet());

        // Create the CouponUsage
        CouponUsageDTO couponUsageDTO = couponUsageMapper.toDto(couponUsage);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCouponUsageMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(couponUsageDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CouponUsage in the database
        List<CouponUsage> couponUsageList = couponUsageRepository.findAll();
        assertThat(couponUsageList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponUsageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamCouponUsage() throws Exception {
        int databaseSizeBeforeUpdate = couponUsageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponUsageSearchRepository.findAll());
        couponUsage.setId(count.incrementAndGet());

        // Create the CouponUsage
        CouponUsageDTO couponUsageDTO = couponUsageMapper.toDto(couponUsage);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCouponUsageMockMvc
            .perform(
                patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(TestUtil.convertObjectToJsonBytes(couponUsageDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the CouponUsage in the database
        List<CouponUsage> couponUsageList = couponUsageRepository.findAll();
        assertThat(couponUsageList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponUsageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteCouponUsage() throws Exception {
        // Initialize the database
        couponUsageRepository.saveAndFlush(couponUsage);
        couponUsageRepository.save(couponUsage);
        couponUsageSearchRepository.save(couponUsage);

        int databaseSizeBeforeDelete = couponUsageRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(couponUsageSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the couponUsage
        restCouponUsageMockMvc
            .perform(delete(ENTITY_API_URL_ID, couponUsage.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<CouponUsage> couponUsageList = couponUsageRepository.findAll();
        assertThat(couponUsageList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(couponUsageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchCouponUsage() throws Exception {
        // Initialize the database
        couponUsage = couponUsageRepository.saveAndFlush(couponUsage);
        couponUsageSearchRepository.save(couponUsage);

        // Search the couponUsage
        restCouponUsageMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + couponUsage.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(couponUsage.getId().intValue())))
            .andExpect(jsonPath("$.[*].usageDate").value(hasItem(DEFAULT_USAGE_DATE.toString())))
            .andExpect(jsonPath("$.[*].discountAmount").value(hasItem(sameNumber(DEFAULT_DISCOUNT_AMOUNT))))
            .andExpect(jsonPath("$.[*].orderAmount").value(hasItem(sameNumber(DEFAULT_ORDER_AMOUNT))));
    }
}
