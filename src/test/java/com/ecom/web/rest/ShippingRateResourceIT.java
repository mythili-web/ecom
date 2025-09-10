package com.ecom.web.rest;

import static com.ecom.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.ShippingRate;
import com.ecom.repository.ShippingRateRepository;
import com.ecom.repository.search.ShippingRateSearchRepository;
import com.ecom.service.dto.ShippingRateDTO;
import com.ecom.service.mapper.ShippingRateMapper;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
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
 * Integration tests for the {@link ShippingRateResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ShippingRateResourceIT {

    private static final Double DEFAULT_MIN_WEIGHT = 0D;
    private static final Double UPDATED_MIN_WEIGHT = 1D;

    private static final Double DEFAULT_MAX_WEIGHT = 0D;
    private static final Double UPDATED_MAX_WEIGHT = 1D;

    private static final BigDecimal DEFAULT_MIN_ORDER_VALUE = new BigDecimal(0);
    private static final BigDecimal UPDATED_MIN_ORDER_VALUE = new BigDecimal(1);

    private static final BigDecimal DEFAULT_MAX_ORDER_VALUE = new BigDecimal(1);
    private static final BigDecimal UPDATED_MAX_ORDER_VALUE = new BigDecimal(2);

    private static final BigDecimal DEFAULT_RATE = new BigDecimal(0);
    private static final BigDecimal UPDATED_RATE = new BigDecimal(1);

    private static final BigDecimal DEFAULT_FREE_SHIPPING_THRESHOLD = new BigDecimal(0);
    private static final BigDecimal UPDATED_FREE_SHIPPING_THRESHOLD = new BigDecimal(1);

    private static final BigDecimal DEFAULT_ADDITIONAL_ITEM_RATE = new BigDecimal(0);
    private static final BigDecimal UPDATED_ADDITIONAL_ITEM_RATE = new BigDecimal(1);

    private static final BigDecimal DEFAULT_HANDLING_FEE = new BigDecimal(0);
    private static final BigDecimal UPDATED_HANDLING_FEE = new BigDecimal(1);

    private static final Double DEFAULT_FUEL_SURCHARGE = 0D;
    private static final Double UPDATED_FUEL_SURCHARGE = 1D;

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final Integer DEFAULT_PRIORITY = 1;
    private static final Integer UPDATED_PRIORITY = 2;

    private static final String DEFAULT_CONDITIONS = "AAAAAAAAAA";
    private static final String UPDATED_CONDITIONS = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_VALID_FROM = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_VALID_FROM = LocalDate.now(ZoneId.systemDefault());

    private static final LocalDate DEFAULT_VALID_UNTIL = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_VALID_UNTIL = LocalDate.now(ZoneId.systemDefault());

    private static final Instant DEFAULT_CREATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/shipping-rates";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/shipping-rates";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ShippingRateRepository shippingRateRepository;

    @Autowired
    private ShippingRateMapper shippingRateMapper;

    @Autowired
    private ShippingRateSearchRepository shippingRateSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restShippingRateMockMvc;

    private ShippingRate shippingRate;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ShippingRate createEntity(EntityManager em) {
        ShippingRate shippingRate = new ShippingRate()
            .minWeight(DEFAULT_MIN_WEIGHT)
            .maxWeight(DEFAULT_MAX_WEIGHT)
            .minOrderValue(DEFAULT_MIN_ORDER_VALUE)
            .maxOrderValue(DEFAULT_MAX_ORDER_VALUE)
            .rate(DEFAULT_RATE)
            .freeShippingThreshold(DEFAULT_FREE_SHIPPING_THRESHOLD)
            .additionalItemRate(DEFAULT_ADDITIONAL_ITEM_RATE)
            .handlingFee(DEFAULT_HANDLING_FEE)
            .fuelSurcharge(DEFAULT_FUEL_SURCHARGE)
            .isActive(DEFAULT_IS_ACTIVE)
            .priority(DEFAULT_PRIORITY)
            .conditions(DEFAULT_CONDITIONS)
            .validFrom(DEFAULT_VALID_FROM)
            .validUntil(DEFAULT_VALID_UNTIL)
            .createdAt(DEFAULT_CREATED_AT);
        return shippingRate;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ShippingRate createUpdatedEntity(EntityManager em) {
        ShippingRate shippingRate = new ShippingRate()
            .minWeight(UPDATED_MIN_WEIGHT)
            .maxWeight(UPDATED_MAX_WEIGHT)
            .minOrderValue(UPDATED_MIN_ORDER_VALUE)
            .maxOrderValue(UPDATED_MAX_ORDER_VALUE)
            .rate(UPDATED_RATE)
            .freeShippingThreshold(UPDATED_FREE_SHIPPING_THRESHOLD)
            .additionalItemRate(UPDATED_ADDITIONAL_ITEM_RATE)
            .handlingFee(UPDATED_HANDLING_FEE)
            .fuelSurcharge(UPDATED_FUEL_SURCHARGE)
            .isActive(UPDATED_IS_ACTIVE)
            .priority(UPDATED_PRIORITY)
            .conditions(UPDATED_CONDITIONS)
            .validFrom(UPDATED_VALID_FROM)
            .validUntil(UPDATED_VALID_UNTIL)
            .createdAt(UPDATED_CREATED_AT);
        return shippingRate;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        shippingRateSearchRepository.deleteAll();
        assertThat(shippingRateSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        shippingRate = createEntity(em);
    }

    @Test
    @Transactional
    void createShippingRate() throws Exception {
        int databaseSizeBeforeCreate = shippingRateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shippingRateSearchRepository.findAll());
        // Create the ShippingRate
        ShippingRateDTO shippingRateDTO = shippingRateMapper.toDto(shippingRate);
        restShippingRateMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(shippingRateDTO))
            )
            .andExpect(status().isCreated());

        // Validate the ShippingRate in the database
        List<ShippingRate> shippingRateList = shippingRateRepository.findAll();
        assertThat(shippingRateList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(shippingRateSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        ShippingRate testShippingRate = shippingRateList.get(shippingRateList.size() - 1);
        assertThat(testShippingRate.getMinWeight()).isEqualTo(DEFAULT_MIN_WEIGHT);
        assertThat(testShippingRate.getMaxWeight()).isEqualTo(DEFAULT_MAX_WEIGHT);
        assertThat(testShippingRate.getMinOrderValue()).isEqualByComparingTo(DEFAULT_MIN_ORDER_VALUE);
        assertThat(testShippingRate.getMaxOrderValue()).isEqualByComparingTo(DEFAULT_MAX_ORDER_VALUE);
        assertThat(testShippingRate.getRate()).isEqualByComparingTo(DEFAULT_RATE);
        assertThat(testShippingRate.getFreeShippingThreshold()).isEqualByComparingTo(DEFAULT_FREE_SHIPPING_THRESHOLD);
        assertThat(testShippingRate.getAdditionalItemRate()).isEqualByComparingTo(DEFAULT_ADDITIONAL_ITEM_RATE);
        assertThat(testShippingRate.getHandlingFee()).isEqualByComparingTo(DEFAULT_HANDLING_FEE);
        assertThat(testShippingRate.getFuelSurcharge()).isEqualTo(DEFAULT_FUEL_SURCHARGE);
        assertThat(testShippingRate.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testShippingRate.getPriority()).isEqualTo(DEFAULT_PRIORITY);
        assertThat(testShippingRate.getConditions()).isEqualTo(DEFAULT_CONDITIONS);
        assertThat(testShippingRate.getValidFrom()).isEqualTo(DEFAULT_VALID_FROM);
        assertThat(testShippingRate.getValidUntil()).isEqualTo(DEFAULT_VALID_UNTIL);
        assertThat(testShippingRate.getCreatedAt()).isEqualTo(DEFAULT_CREATED_AT);
    }

    @Test
    @Transactional
    void createShippingRateWithExistingId() throws Exception {
        // Create the ShippingRate with an existing ID
        shippingRate.setId(1L);
        ShippingRateDTO shippingRateDTO = shippingRateMapper.toDto(shippingRate);

        int databaseSizeBeforeCreate = shippingRateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shippingRateSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restShippingRateMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(shippingRateDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ShippingRate in the database
        List<ShippingRate> shippingRateList = shippingRateRepository.findAll();
        assertThat(shippingRateList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shippingRateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkRateIsRequired() throws Exception {
        int databaseSizeBeforeTest = shippingRateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shippingRateSearchRepository.findAll());
        // set the field null
        shippingRate.setRate(null);

        // Create the ShippingRate, which fails.
        ShippingRateDTO shippingRateDTO = shippingRateMapper.toDto(shippingRate);

        restShippingRateMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(shippingRateDTO))
            )
            .andExpect(status().isBadRequest());

        List<ShippingRate> shippingRateList = shippingRateRepository.findAll();
        assertThat(shippingRateList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shippingRateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = shippingRateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shippingRateSearchRepository.findAll());
        // set the field null
        shippingRate.setIsActive(null);

        // Create the ShippingRate, which fails.
        ShippingRateDTO shippingRateDTO = shippingRateMapper.toDto(shippingRate);

        restShippingRateMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(shippingRateDTO))
            )
            .andExpect(status().isBadRequest());

        List<ShippingRate> shippingRateList = shippingRateRepository.findAll();
        assertThat(shippingRateList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shippingRateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllShippingRates() throws Exception {
        // Initialize the database
        shippingRateRepository.saveAndFlush(shippingRate);

        // Get all the shippingRateList
        restShippingRateMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(shippingRate.getId().intValue())))
            .andExpect(jsonPath("$.[*].minWeight").value(hasItem(DEFAULT_MIN_WEIGHT.doubleValue())))
            .andExpect(jsonPath("$.[*].maxWeight").value(hasItem(DEFAULT_MAX_WEIGHT.doubleValue())))
            .andExpect(jsonPath("$.[*].minOrderValue").value(hasItem(sameNumber(DEFAULT_MIN_ORDER_VALUE))))
            .andExpect(jsonPath("$.[*].maxOrderValue").value(hasItem(sameNumber(DEFAULT_MAX_ORDER_VALUE))))
            .andExpect(jsonPath("$.[*].rate").value(hasItem(sameNumber(DEFAULT_RATE))))
            .andExpect(jsonPath("$.[*].freeShippingThreshold").value(hasItem(sameNumber(DEFAULT_FREE_SHIPPING_THRESHOLD))))
            .andExpect(jsonPath("$.[*].additionalItemRate").value(hasItem(sameNumber(DEFAULT_ADDITIONAL_ITEM_RATE))))
            .andExpect(jsonPath("$.[*].handlingFee").value(hasItem(sameNumber(DEFAULT_HANDLING_FEE))))
            .andExpect(jsonPath("$.[*].fuelSurcharge").value(hasItem(DEFAULT_FUEL_SURCHARGE.doubleValue())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].priority").value(hasItem(DEFAULT_PRIORITY)))
            .andExpect(jsonPath("$.[*].conditions").value(hasItem(DEFAULT_CONDITIONS)))
            .andExpect(jsonPath("$.[*].validFrom").value(hasItem(DEFAULT_VALID_FROM.toString())))
            .andExpect(jsonPath("$.[*].validUntil").value(hasItem(DEFAULT_VALID_UNTIL.toString())))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())));
    }

    @Test
    @Transactional
    void getShippingRate() throws Exception {
        // Initialize the database
        shippingRateRepository.saveAndFlush(shippingRate);

        // Get the shippingRate
        restShippingRateMockMvc
            .perform(get(ENTITY_API_URL_ID, shippingRate.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(shippingRate.getId().intValue()))
            .andExpect(jsonPath("$.minWeight").value(DEFAULT_MIN_WEIGHT.doubleValue()))
            .andExpect(jsonPath("$.maxWeight").value(DEFAULT_MAX_WEIGHT.doubleValue()))
            .andExpect(jsonPath("$.minOrderValue").value(sameNumber(DEFAULT_MIN_ORDER_VALUE)))
            .andExpect(jsonPath("$.maxOrderValue").value(sameNumber(DEFAULT_MAX_ORDER_VALUE)))
            .andExpect(jsonPath("$.rate").value(sameNumber(DEFAULT_RATE)))
            .andExpect(jsonPath("$.freeShippingThreshold").value(sameNumber(DEFAULT_FREE_SHIPPING_THRESHOLD)))
            .andExpect(jsonPath("$.additionalItemRate").value(sameNumber(DEFAULT_ADDITIONAL_ITEM_RATE)))
            .andExpect(jsonPath("$.handlingFee").value(sameNumber(DEFAULT_HANDLING_FEE)))
            .andExpect(jsonPath("$.fuelSurcharge").value(DEFAULT_FUEL_SURCHARGE.doubleValue()))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.priority").value(DEFAULT_PRIORITY))
            .andExpect(jsonPath("$.conditions").value(DEFAULT_CONDITIONS))
            .andExpect(jsonPath("$.validFrom").value(DEFAULT_VALID_FROM.toString()))
            .andExpect(jsonPath("$.validUntil").value(DEFAULT_VALID_UNTIL.toString()))
            .andExpect(jsonPath("$.createdAt").value(DEFAULT_CREATED_AT.toString()));
    }

    @Test
    @Transactional
    void getNonExistingShippingRate() throws Exception {
        // Get the shippingRate
        restShippingRateMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingShippingRate() throws Exception {
        // Initialize the database
        shippingRateRepository.saveAndFlush(shippingRate);

        int databaseSizeBeforeUpdate = shippingRateRepository.findAll().size();
        shippingRateSearchRepository.save(shippingRate);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shippingRateSearchRepository.findAll());

        // Update the shippingRate
        ShippingRate updatedShippingRate = shippingRateRepository.findById(shippingRate.getId()).get();
        // Disconnect from session so that the updates on updatedShippingRate are not directly saved in db
        em.detach(updatedShippingRate);
        updatedShippingRate
            .minWeight(UPDATED_MIN_WEIGHT)
            .maxWeight(UPDATED_MAX_WEIGHT)
            .minOrderValue(UPDATED_MIN_ORDER_VALUE)
            .maxOrderValue(UPDATED_MAX_ORDER_VALUE)
            .rate(UPDATED_RATE)
            .freeShippingThreshold(UPDATED_FREE_SHIPPING_THRESHOLD)
            .additionalItemRate(UPDATED_ADDITIONAL_ITEM_RATE)
            .handlingFee(UPDATED_HANDLING_FEE)
            .fuelSurcharge(UPDATED_FUEL_SURCHARGE)
            .isActive(UPDATED_IS_ACTIVE)
            .priority(UPDATED_PRIORITY)
            .conditions(UPDATED_CONDITIONS)
            .validFrom(UPDATED_VALID_FROM)
            .validUntil(UPDATED_VALID_UNTIL)
            .createdAt(UPDATED_CREATED_AT);
        ShippingRateDTO shippingRateDTO = shippingRateMapper.toDto(updatedShippingRate);

        restShippingRateMockMvc
            .perform(
                put(ENTITY_API_URL_ID, shippingRateDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(shippingRateDTO))
            )
            .andExpect(status().isOk());

        // Validate the ShippingRate in the database
        List<ShippingRate> shippingRateList = shippingRateRepository.findAll();
        assertThat(shippingRateList).hasSize(databaseSizeBeforeUpdate);
        ShippingRate testShippingRate = shippingRateList.get(shippingRateList.size() - 1);
        assertThat(testShippingRate.getMinWeight()).isEqualTo(UPDATED_MIN_WEIGHT);
        assertThat(testShippingRate.getMaxWeight()).isEqualTo(UPDATED_MAX_WEIGHT);
        assertThat(testShippingRate.getMinOrderValue()).isEqualByComparingTo(UPDATED_MIN_ORDER_VALUE);
        assertThat(testShippingRate.getMaxOrderValue()).isEqualByComparingTo(UPDATED_MAX_ORDER_VALUE);
        assertThat(testShippingRate.getRate()).isEqualByComparingTo(UPDATED_RATE);
        assertThat(testShippingRate.getFreeShippingThreshold()).isEqualByComparingTo(UPDATED_FREE_SHIPPING_THRESHOLD);
        assertThat(testShippingRate.getAdditionalItemRate()).isEqualByComparingTo(UPDATED_ADDITIONAL_ITEM_RATE);
        assertThat(testShippingRate.getHandlingFee()).isEqualByComparingTo(UPDATED_HANDLING_FEE);
        assertThat(testShippingRate.getFuelSurcharge()).isEqualTo(UPDATED_FUEL_SURCHARGE);
        assertThat(testShippingRate.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testShippingRate.getPriority()).isEqualTo(UPDATED_PRIORITY);
        assertThat(testShippingRate.getConditions()).isEqualTo(UPDATED_CONDITIONS);
        assertThat(testShippingRate.getValidFrom()).isEqualTo(UPDATED_VALID_FROM);
        assertThat(testShippingRate.getValidUntil()).isEqualTo(UPDATED_VALID_UNTIL);
        assertThat(testShippingRate.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(shippingRateSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<ShippingRate> shippingRateSearchList = IterableUtils.toList(shippingRateSearchRepository.findAll());
                ShippingRate testShippingRateSearch = shippingRateSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testShippingRateSearch.getMinWeight()).isEqualTo(UPDATED_MIN_WEIGHT);
                assertThat(testShippingRateSearch.getMaxWeight()).isEqualTo(UPDATED_MAX_WEIGHT);
                assertThat(testShippingRateSearch.getMinOrderValue()).isEqualByComparingTo(UPDATED_MIN_ORDER_VALUE);
                assertThat(testShippingRateSearch.getMaxOrderValue()).isEqualByComparingTo(UPDATED_MAX_ORDER_VALUE);
                assertThat(testShippingRateSearch.getRate()).isEqualByComparingTo(UPDATED_RATE);
                assertThat(testShippingRateSearch.getFreeShippingThreshold()).isEqualByComparingTo(UPDATED_FREE_SHIPPING_THRESHOLD);
                assertThat(testShippingRateSearch.getAdditionalItemRate()).isEqualByComparingTo(UPDATED_ADDITIONAL_ITEM_RATE);
                assertThat(testShippingRateSearch.getHandlingFee()).isEqualByComparingTo(UPDATED_HANDLING_FEE);
                assertThat(testShippingRateSearch.getFuelSurcharge()).isEqualTo(UPDATED_FUEL_SURCHARGE);
                assertThat(testShippingRateSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testShippingRateSearch.getPriority()).isEqualTo(UPDATED_PRIORITY);
                assertThat(testShippingRateSearch.getConditions()).isEqualTo(UPDATED_CONDITIONS);
                assertThat(testShippingRateSearch.getValidFrom()).isEqualTo(UPDATED_VALID_FROM);
                assertThat(testShippingRateSearch.getValidUntil()).isEqualTo(UPDATED_VALID_UNTIL);
                assertThat(testShippingRateSearch.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
            });
    }

    @Test
    @Transactional
    void putNonExistingShippingRate() throws Exception {
        int databaseSizeBeforeUpdate = shippingRateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shippingRateSearchRepository.findAll());
        shippingRate.setId(count.incrementAndGet());

        // Create the ShippingRate
        ShippingRateDTO shippingRateDTO = shippingRateMapper.toDto(shippingRate);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restShippingRateMockMvc
            .perform(
                put(ENTITY_API_URL_ID, shippingRateDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(shippingRateDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ShippingRate in the database
        List<ShippingRate> shippingRateList = shippingRateRepository.findAll();
        assertThat(shippingRateList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shippingRateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchShippingRate() throws Exception {
        int databaseSizeBeforeUpdate = shippingRateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shippingRateSearchRepository.findAll());
        shippingRate.setId(count.incrementAndGet());

        // Create the ShippingRate
        ShippingRateDTO shippingRateDTO = shippingRateMapper.toDto(shippingRate);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restShippingRateMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(shippingRateDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ShippingRate in the database
        List<ShippingRate> shippingRateList = shippingRateRepository.findAll();
        assertThat(shippingRateList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shippingRateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamShippingRate() throws Exception {
        int databaseSizeBeforeUpdate = shippingRateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shippingRateSearchRepository.findAll());
        shippingRate.setId(count.incrementAndGet());

        // Create the ShippingRate
        ShippingRateDTO shippingRateDTO = shippingRateMapper.toDto(shippingRate);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restShippingRateMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(shippingRateDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the ShippingRate in the database
        List<ShippingRate> shippingRateList = shippingRateRepository.findAll();
        assertThat(shippingRateList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shippingRateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateShippingRateWithPatch() throws Exception {
        // Initialize the database
        shippingRateRepository.saveAndFlush(shippingRate);

        int databaseSizeBeforeUpdate = shippingRateRepository.findAll().size();

        // Update the shippingRate using partial update
        ShippingRate partialUpdatedShippingRate = new ShippingRate();
        partialUpdatedShippingRate.setId(shippingRate.getId());

        partialUpdatedShippingRate
            .minWeight(UPDATED_MIN_WEIGHT)
            .maxWeight(UPDATED_MAX_WEIGHT)
            .rate(UPDATED_RATE)
            .freeShippingThreshold(UPDATED_FREE_SHIPPING_THRESHOLD)
            .handlingFee(UPDATED_HANDLING_FEE)
            .isActive(UPDATED_IS_ACTIVE)
            .priority(UPDATED_PRIORITY)
            .validFrom(UPDATED_VALID_FROM)
            .validUntil(UPDATED_VALID_UNTIL)
            .createdAt(UPDATED_CREATED_AT);

        restShippingRateMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedShippingRate.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedShippingRate))
            )
            .andExpect(status().isOk());

        // Validate the ShippingRate in the database
        List<ShippingRate> shippingRateList = shippingRateRepository.findAll();
        assertThat(shippingRateList).hasSize(databaseSizeBeforeUpdate);
        ShippingRate testShippingRate = shippingRateList.get(shippingRateList.size() - 1);
        assertThat(testShippingRate.getMinWeight()).isEqualTo(UPDATED_MIN_WEIGHT);
        assertThat(testShippingRate.getMaxWeight()).isEqualTo(UPDATED_MAX_WEIGHT);
        assertThat(testShippingRate.getMinOrderValue()).isEqualByComparingTo(DEFAULT_MIN_ORDER_VALUE);
        assertThat(testShippingRate.getMaxOrderValue()).isEqualByComparingTo(DEFAULT_MAX_ORDER_VALUE);
        assertThat(testShippingRate.getRate()).isEqualByComparingTo(UPDATED_RATE);
        assertThat(testShippingRate.getFreeShippingThreshold()).isEqualByComparingTo(UPDATED_FREE_SHIPPING_THRESHOLD);
        assertThat(testShippingRate.getAdditionalItemRate()).isEqualByComparingTo(DEFAULT_ADDITIONAL_ITEM_RATE);
        assertThat(testShippingRate.getHandlingFee()).isEqualByComparingTo(UPDATED_HANDLING_FEE);
        assertThat(testShippingRate.getFuelSurcharge()).isEqualTo(DEFAULT_FUEL_SURCHARGE);
        assertThat(testShippingRate.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testShippingRate.getPriority()).isEqualTo(UPDATED_PRIORITY);
        assertThat(testShippingRate.getConditions()).isEqualTo(DEFAULT_CONDITIONS);
        assertThat(testShippingRate.getValidFrom()).isEqualTo(UPDATED_VALID_FROM);
        assertThat(testShippingRate.getValidUntil()).isEqualTo(UPDATED_VALID_UNTIL);
        assertThat(testShippingRate.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
    }

    @Test
    @Transactional
    void fullUpdateShippingRateWithPatch() throws Exception {
        // Initialize the database
        shippingRateRepository.saveAndFlush(shippingRate);

        int databaseSizeBeforeUpdate = shippingRateRepository.findAll().size();

        // Update the shippingRate using partial update
        ShippingRate partialUpdatedShippingRate = new ShippingRate();
        partialUpdatedShippingRate.setId(shippingRate.getId());

        partialUpdatedShippingRate
            .minWeight(UPDATED_MIN_WEIGHT)
            .maxWeight(UPDATED_MAX_WEIGHT)
            .minOrderValue(UPDATED_MIN_ORDER_VALUE)
            .maxOrderValue(UPDATED_MAX_ORDER_VALUE)
            .rate(UPDATED_RATE)
            .freeShippingThreshold(UPDATED_FREE_SHIPPING_THRESHOLD)
            .additionalItemRate(UPDATED_ADDITIONAL_ITEM_RATE)
            .handlingFee(UPDATED_HANDLING_FEE)
            .fuelSurcharge(UPDATED_FUEL_SURCHARGE)
            .isActive(UPDATED_IS_ACTIVE)
            .priority(UPDATED_PRIORITY)
            .conditions(UPDATED_CONDITIONS)
            .validFrom(UPDATED_VALID_FROM)
            .validUntil(UPDATED_VALID_UNTIL)
            .createdAt(UPDATED_CREATED_AT);

        restShippingRateMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedShippingRate.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedShippingRate))
            )
            .andExpect(status().isOk());

        // Validate the ShippingRate in the database
        List<ShippingRate> shippingRateList = shippingRateRepository.findAll();
        assertThat(shippingRateList).hasSize(databaseSizeBeforeUpdate);
        ShippingRate testShippingRate = shippingRateList.get(shippingRateList.size() - 1);
        assertThat(testShippingRate.getMinWeight()).isEqualTo(UPDATED_MIN_WEIGHT);
        assertThat(testShippingRate.getMaxWeight()).isEqualTo(UPDATED_MAX_WEIGHT);
        assertThat(testShippingRate.getMinOrderValue()).isEqualByComparingTo(UPDATED_MIN_ORDER_VALUE);
        assertThat(testShippingRate.getMaxOrderValue()).isEqualByComparingTo(UPDATED_MAX_ORDER_VALUE);
        assertThat(testShippingRate.getRate()).isEqualByComparingTo(UPDATED_RATE);
        assertThat(testShippingRate.getFreeShippingThreshold()).isEqualByComparingTo(UPDATED_FREE_SHIPPING_THRESHOLD);
        assertThat(testShippingRate.getAdditionalItemRate()).isEqualByComparingTo(UPDATED_ADDITIONAL_ITEM_RATE);
        assertThat(testShippingRate.getHandlingFee()).isEqualByComparingTo(UPDATED_HANDLING_FEE);
        assertThat(testShippingRate.getFuelSurcharge()).isEqualTo(UPDATED_FUEL_SURCHARGE);
        assertThat(testShippingRate.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testShippingRate.getPriority()).isEqualTo(UPDATED_PRIORITY);
        assertThat(testShippingRate.getConditions()).isEqualTo(UPDATED_CONDITIONS);
        assertThat(testShippingRate.getValidFrom()).isEqualTo(UPDATED_VALID_FROM);
        assertThat(testShippingRate.getValidUntil()).isEqualTo(UPDATED_VALID_UNTIL);
        assertThat(testShippingRate.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
    }

    @Test
    @Transactional
    void patchNonExistingShippingRate() throws Exception {
        int databaseSizeBeforeUpdate = shippingRateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shippingRateSearchRepository.findAll());
        shippingRate.setId(count.incrementAndGet());

        // Create the ShippingRate
        ShippingRateDTO shippingRateDTO = shippingRateMapper.toDto(shippingRate);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restShippingRateMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, shippingRateDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(shippingRateDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ShippingRate in the database
        List<ShippingRate> shippingRateList = shippingRateRepository.findAll();
        assertThat(shippingRateList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shippingRateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchShippingRate() throws Exception {
        int databaseSizeBeforeUpdate = shippingRateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shippingRateSearchRepository.findAll());
        shippingRate.setId(count.incrementAndGet());

        // Create the ShippingRate
        ShippingRateDTO shippingRateDTO = shippingRateMapper.toDto(shippingRate);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restShippingRateMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(shippingRateDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ShippingRate in the database
        List<ShippingRate> shippingRateList = shippingRateRepository.findAll();
        assertThat(shippingRateList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shippingRateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamShippingRate() throws Exception {
        int databaseSizeBeforeUpdate = shippingRateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shippingRateSearchRepository.findAll());
        shippingRate.setId(count.incrementAndGet());

        // Create the ShippingRate
        ShippingRateDTO shippingRateDTO = shippingRateMapper.toDto(shippingRate);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restShippingRateMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(shippingRateDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the ShippingRate in the database
        List<ShippingRate> shippingRateList = shippingRateRepository.findAll();
        assertThat(shippingRateList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shippingRateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteShippingRate() throws Exception {
        // Initialize the database
        shippingRateRepository.saveAndFlush(shippingRate);
        shippingRateRepository.save(shippingRate);
        shippingRateSearchRepository.save(shippingRate);

        int databaseSizeBeforeDelete = shippingRateRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shippingRateSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the shippingRate
        restShippingRateMockMvc
            .perform(delete(ENTITY_API_URL_ID, shippingRate.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<ShippingRate> shippingRateList = shippingRateRepository.findAll();
        assertThat(shippingRateList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shippingRateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchShippingRate() throws Exception {
        // Initialize the database
        shippingRate = shippingRateRepository.saveAndFlush(shippingRate);
        shippingRateSearchRepository.save(shippingRate);

        // Search the shippingRate
        restShippingRateMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + shippingRate.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(shippingRate.getId().intValue())))
            .andExpect(jsonPath("$.[*].minWeight").value(hasItem(DEFAULT_MIN_WEIGHT.doubleValue())))
            .andExpect(jsonPath("$.[*].maxWeight").value(hasItem(DEFAULT_MAX_WEIGHT.doubleValue())))
            .andExpect(jsonPath("$.[*].minOrderValue").value(hasItem(sameNumber(DEFAULT_MIN_ORDER_VALUE))))
            .andExpect(jsonPath("$.[*].maxOrderValue").value(hasItem(sameNumber(DEFAULT_MAX_ORDER_VALUE))))
            .andExpect(jsonPath("$.[*].rate").value(hasItem(sameNumber(DEFAULT_RATE))))
            .andExpect(jsonPath("$.[*].freeShippingThreshold").value(hasItem(sameNumber(DEFAULT_FREE_SHIPPING_THRESHOLD))))
            .andExpect(jsonPath("$.[*].additionalItemRate").value(hasItem(sameNumber(DEFAULT_ADDITIONAL_ITEM_RATE))))
            .andExpect(jsonPath("$.[*].handlingFee").value(hasItem(sameNumber(DEFAULT_HANDLING_FEE))))
            .andExpect(jsonPath("$.[*].fuelSurcharge").value(hasItem(DEFAULT_FUEL_SURCHARGE.doubleValue())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].priority").value(hasItem(DEFAULT_PRIORITY)))
            .andExpect(jsonPath("$.[*].conditions").value(hasItem(DEFAULT_CONDITIONS)))
            .andExpect(jsonPath("$.[*].validFrom").value(hasItem(DEFAULT_VALID_FROM.toString())))
            .andExpect(jsonPath("$.[*].validUntil").value(hasItem(DEFAULT_VALID_UNTIL.toString())))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())));
    }
}
