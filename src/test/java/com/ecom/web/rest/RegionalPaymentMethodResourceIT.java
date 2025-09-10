package com.ecom.web.rest;

import static com.ecom.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.RegionalPaymentMethod;
import com.ecom.repository.RegionalPaymentMethodRepository;
import com.ecom.repository.search.RegionalPaymentMethodSearchRepository;
import com.ecom.service.dto.RegionalPaymentMethodDTO;
import com.ecom.service.mapper.RegionalPaymentMethodMapper;
import java.math.BigDecimal;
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
 * Integration tests for the {@link RegionalPaymentMethodResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class RegionalPaymentMethodResourceIT {

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final Boolean DEFAULT_IS_DEFAULT = false;
    private static final Boolean UPDATED_IS_DEFAULT = true;

    private static final Boolean DEFAULT_IS_POPULAR = false;
    private static final Boolean UPDATED_IS_POPULAR = true;

    private static final Integer DEFAULT_DISPLAY_ORDER = 1;
    private static final Integer UPDATED_DISPLAY_ORDER = 2;

    private static final String DEFAULT_LOCAL_NAME = "AAAAAAAAAA";
    private static final String UPDATED_LOCAL_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_LOCAL_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_LOCAL_DESCRIPTION = "BBBBBBBBBB";

    private static final BigDecimal DEFAULT_MINIMUM_AMOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_MINIMUM_AMOUNT = new BigDecimal(1);

    private static final BigDecimal DEFAULT_MAXIMUM_AMOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_MAXIMUM_AMOUNT = new BigDecimal(1);

    private static final BigDecimal DEFAULT_DAILY_LIMIT = new BigDecimal(0);
    private static final BigDecimal UPDATED_DAILY_LIMIT = new BigDecimal(1);

    private static final BigDecimal DEFAULT_MONTHLY_LIMIT = new BigDecimal(0);
    private static final BigDecimal UPDATED_MONTHLY_LIMIT = new BigDecimal(1);

    private static final String DEFAULT_FEES = "AAAAAAAAAA";
    private static final String UPDATED_FEES = "BBBBBBBBBB";

    private static final String DEFAULT_PROMOTIONAL_OFFER = "AAAAAAAAAA";
    private static final String UPDATED_PROMOTIONAL_OFFER = "BBBBBBBBBB";

    private static final String DEFAULT_COMPLIANCE_NOTES = "AAAAAAAAAA";
    private static final String UPDATED_COMPLIANCE_NOTES = "BBBBBBBBBB";

    private static final Boolean DEFAULT_KYC_REQUIRED = false;
    private static final Boolean UPDATED_KYC_REQUIRED = true;

    private static final Boolean DEFAULT_TAX_APPLICABLE = false;
    private static final Boolean UPDATED_TAX_APPLICABLE = true;

    private static final String DEFAULT_HOLIDAY_RESTRICTIONS = "AAAAAAAAAA";
    private static final String UPDATED_HOLIDAY_RESTRICTIONS = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/regional-payment-methods";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/regional-payment-methods";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private RegionalPaymentMethodRepository regionalPaymentMethodRepository;

    @Autowired
    private RegionalPaymentMethodMapper regionalPaymentMethodMapper;

    @Autowired
    private RegionalPaymentMethodSearchRepository regionalPaymentMethodSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restRegionalPaymentMethodMockMvc;

    private RegionalPaymentMethod regionalPaymentMethod;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static RegionalPaymentMethod createEntity(EntityManager em) {
        RegionalPaymentMethod regionalPaymentMethod = new RegionalPaymentMethod()
            .isActive(DEFAULT_IS_ACTIVE)
            .isDefault(DEFAULT_IS_DEFAULT)
            .isPopular(DEFAULT_IS_POPULAR)
            .displayOrder(DEFAULT_DISPLAY_ORDER)
            .localName(DEFAULT_LOCAL_NAME)
            .localDescription(DEFAULT_LOCAL_DESCRIPTION)
            .minimumAmount(DEFAULT_MINIMUM_AMOUNT)
            .maximumAmount(DEFAULT_MAXIMUM_AMOUNT)
            .dailyLimit(DEFAULT_DAILY_LIMIT)
            .monthlyLimit(DEFAULT_MONTHLY_LIMIT)
            .fees(DEFAULT_FEES)
            .promotionalOffer(DEFAULT_PROMOTIONAL_OFFER)
            .complianceNotes(DEFAULT_COMPLIANCE_NOTES)
            .kycRequired(DEFAULT_KYC_REQUIRED)
            .taxApplicable(DEFAULT_TAX_APPLICABLE)
            .holidayRestrictions(DEFAULT_HOLIDAY_RESTRICTIONS);
        return regionalPaymentMethod;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static RegionalPaymentMethod createUpdatedEntity(EntityManager em) {
        RegionalPaymentMethod regionalPaymentMethod = new RegionalPaymentMethod()
            .isActive(UPDATED_IS_ACTIVE)
            .isDefault(UPDATED_IS_DEFAULT)
            .isPopular(UPDATED_IS_POPULAR)
            .displayOrder(UPDATED_DISPLAY_ORDER)
            .localName(UPDATED_LOCAL_NAME)
            .localDescription(UPDATED_LOCAL_DESCRIPTION)
            .minimumAmount(UPDATED_MINIMUM_AMOUNT)
            .maximumAmount(UPDATED_MAXIMUM_AMOUNT)
            .dailyLimit(UPDATED_DAILY_LIMIT)
            .monthlyLimit(UPDATED_MONTHLY_LIMIT)
            .fees(UPDATED_FEES)
            .promotionalOffer(UPDATED_PROMOTIONAL_OFFER)
            .complianceNotes(UPDATED_COMPLIANCE_NOTES)
            .kycRequired(UPDATED_KYC_REQUIRED)
            .taxApplicable(UPDATED_TAX_APPLICABLE)
            .holidayRestrictions(UPDATED_HOLIDAY_RESTRICTIONS);
        return regionalPaymentMethod;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        regionalPaymentMethodSearchRepository.deleteAll();
        assertThat(regionalPaymentMethodSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        regionalPaymentMethod = createEntity(em);
    }

    @Test
    @Transactional
    void createRegionalPaymentMethod() throws Exception {
        int databaseSizeBeforeCreate = regionalPaymentMethodRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(regionalPaymentMethodSearchRepository.findAll());
        // Create the RegionalPaymentMethod
        RegionalPaymentMethodDTO regionalPaymentMethodDTO = regionalPaymentMethodMapper.toDto(regionalPaymentMethod);
        restRegionalPaymentMethodMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(regionalPaymentMethodDTO))
            )
            .andExpect(status().isCreated());

        // Validate the RegionalPaymentMethod in the database
        List<RegionalPaymentMethod> regionalPaymentMethodList = regionalPaymentMethodRepository.findAll();
        assertThat(regionalPaymentMethodList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(regionalPaymentMethodSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        RegionalPaymentMethod testRegionalPaymentMethod = regionalPaymentMethodList.get(regionalPaymentMethodList.size() - 1);
        assertThat(testRegionalPaymentMethod.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testRegionalPaymentMethod.getIsDefault()).isEqualTo(DEFAULT_IS_DEFAULT);
        assertThat(testRegionalPaymentMethod.getIsPopular()).isEqualTo(DEFAULT_IS_POPULAR);
        assertThat(testRegionalPaymentMethod.getDisplayOrder()).isEqualTo(DEFAULT_DISPLAY_ORDER);
        assertThat(testRegionalPaymentMethod.getLocalName()).isEqualTo(DEFAULT_LOCAL_NAME);
        assertThat(testRegionalPaymentMethod.getLocalDescription()).isEqualTo(DEFAULT_LOCAL_DESCRIPTION);
        assertThat(testRegionalPaymentMethod.getMinimumAmount()).isEqualByComparingTo(DEFAULT_MINIMUM_AMOUNT);
        assertThat(testRegionalPaymentMethod.getMaximumAmount()).isEqualByComparingTo(DEFAULT_MAXIMUM_AMOUNT);
        assertThat(testRegionalPaymentMethod.getDailyLimit()).isEqualByComparingTo(DEFAULT_DAILY_LIMIT);
        assertThat(testRegionalPaymentMethod.getMonthlyLimit()).isEqualByComparingTo(DEFAULT_MONTHLY_LIMIT);
        assertThat(testRegionalPaymentMethod.getFees()).isEqualTo(DEFAULT_FEES);
        assertThat(testRegionalPaymentMethod.getPromotionalOffer()).isEqualTo(DEFAULT_PROMOTIONAL_OFFER);
        assertThat(testRegionalPaymentMethod.getComplianceNotes()).isEqualTo(DEFAULT_COMPLIANCE_NOTES);
        assertThat(testRegionalPaymentMethod.getKycRequired()).isEqualTo(DEFAULT_KYC_REQUIRED);
        assertThat(testRegionalPaymentMethod.getTaxApplicable()).isEqualTo(DEFAULT_TAX_APPLICABLE);
        assertThat(testRegionalPaymentMethod.getHolidayRestrictions()).isEqualTo(DEFAULT_HOLIDAY_RESTRICTIONS);
    }

    @Test
    @Transactional
    void createRegionalPaymentMethodWithExistingId() throws Exception {
        // Create the RegionalPaymentMethod with an existing ID
        regionalPaymentMethod.setId(1L);
        RegionalPaymentMethodDTO regionalPaymentMethodDTO = regionalPaymentMethodMapper.toDto(regionalPaymentMethod);

        int databaseSizeBeforeCreate = regionalPaymentMethodRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(regionalPaymentMethodSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restRegionalPaymentMethodMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(regionalPaymentMethodDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the RegionalPaymentMethod in the database
        List<RegionalPaymentMethod> regionalPaymentMethodList = regionalPaymentMethodRepository.findAll();
        assertThat(regionalPaymentMethodList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(regionalPaymentMethodSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = regionalPaymentMethodRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(regionalPaymentMethodSearchRepository.findAll());
        // set the field null
        regionalPaymentMethod.setIsActive(null);

        // Create the RegionalPaymentMethod, which fails.
        RegionalPaymentMethodDTO regionalPaymentMethodDTO = regionalPaymentMethodMapper.toDto(regionalPaymentMethod);

        restRegionalPaymentMethodMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(regionalPaymentMethodDTO))
            )
            .andExpect(status().isBadRequest());

        List<RegionalPaymentMethod> regionalPaymentMethodList = regionalPaymentMethodRepository.findAll();
        assertThat(regionalPaymentMethodList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(regionalPaymentMethodSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllRegionalPaymentMethods() throws Exception {
        // Initialize the database
        regionalPaymentMethodRepository.saveAndFlush(regionalPaymentMethod);

        // Get all the regionalPaymentMethodList
        restRegionalPaymentMethodMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(regionalPaymentMethod.getId().intValue())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].isDefault").value(hasItem(DEFAULT_IS_DEFAULT.booleanValue())))
            .andExpect(jsonPath("$.[*].isPopular").value(hasItem(DEFAULT_IS_POPULAR.booleanValue())))
            .andExpect(jsonPath("$.[*].displayOrder").value(hasItem(DEFAULT_DISPLAY_ORDER)))
            .andExpect(jsonPath("$.[*].localName").value(hasItem(DEFAULT_LOCAL_NAME)))
            .andExpect(jsonPath("$.[*].localDescription").value(hasItem(DEFAULT_LOCAL_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].minimumAmount").value(hasItem(sameNumber(DEFAULT_MINIMUM_AMOUNT))))
            .andExpect(jsonPath("$.[*].maximumAmount").value(hasItem(sameNumber(DEFAULT_MAXIMUM_AMOUNT))))
            .andExpect(jsonPath("$.[*].dailyLimit").value(hasItem(sameNumber(DEFAULT_DAILY_LIMIT))))
            .andExpect(jsonPath("$.[*].monthlyLimit").value(hasItem(sameNumber(DEFAULT_MONTHLY_LIMIT))))
            .andExpect(jsonPath("$.[*].fees").value(hasItem(DEFAULT_FEES)))
            .andExpect(jsonPath("$.[*].promotionalOffer").value(hasItem(DEFAULT_PROMOTIONAL_OFFER)))
            .andExpect(jsonPath("$.[*].complianceNotes").value(hasItem(DEFAULT_COMPLIANCE_NOTES)))
            .andExpect(jsonPath("$.[*].kycRequired").value(hasItem(DEFAULT_KYC_REQUIRED.booleanValue())))
            .andExpect(jsonPath("$.[*].taxApplicable").value(hasItem(DEFAULT_TAX_APPLICABLE.booleanValue())))
            .andExpect(jsonPath("$.[*].holidayRestrictions").value(hasItem(DEFAULT_HOLIDAY_RESTRICTIONS)));
    }

    @Test
    @Transactional
    void getRegionalPaymentMethod() throws Exception {
        // Initialize the database
        regionalPaymentMethodRepository.saveAndFlush(regionalPaymentMethod);

        // Get the regionalPaymentMethod
        restRegionalPaymentMethodMockMvc
            .perform(get(ENTITY_API_URL_ID, regionalPaymentMethod.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(regionalPaymentMethod.getId().intValue()))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.isDefault").value(DEFAULT_IS_DEFAULT.booleanValue()))
            .andExpect(jsonPath("$.isPopular").value(DEFAULT_IS_POPULAR.booleanValue()))
            .andExpect(jsonPath("$.displayOrder").value(DEFAULT_DISPLAY_ORDER))
            .andExpect(jsonPath("$.localName").value(DEFAULT_LOCAL_NAME))
            .andExpect(jsonPath("$.localDescription").value(DEFAULT_LOCAL_DESCRIPTION))
            .andExpect(jsonPath("$.minimumAmount").value(sameNumber(DEFAULT_MINIMUM_AMOUNT)))
            .andExpect(jsonPath("$.maximumAmount").value(sameNumber(DEFAULT_MAXIMUM_AMOUNT)))
            .andExpect(jsonPath("$.dailyLimit").value(sameNumber(DEFAULT_DAILY_LIMIT)))
            .andExpect(jsonPath("$.monthlyLimit").value(sameNumber(DEFAULT_MONTHLY_LIMIT)))
            .andExpect(jsonPath("$.fees").value(DEFAULT_FEES))
            .andExpect(jsonPath("$.promotionalOffer").value(DEFAULT_PROMOTIONAL_OFFER))
            .andExpect(jsonPath("$.complianceNotes").value(DEFAULT_COMPLIANCE_NOTES))
            .andExpect(jsonPath("$.kycRequired").value(DEFAULT_KYC_REQUIRED.booleanValue()))
            .andExpect(jsonPath("$.taxApplicable").value(DEFAULT_TAX_APPLICABLE.booleanValue()))
            .andExpect(jsonPath("$.holidayRestrictions").value(DEFAULT_HOLIDAY_RESTRICTIONS));
    }

    @Test
    @Transactional
    void getNonExistingRegionalPaymentMethod() throws Exception {
        // Get the regionalPaymentMethod
        restRegionalPaymentMethodMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingRegionalPaymentMethod() throws Exception {
        // Initialize the database
        regionalPaymentMethodRepository.saveAndFlush(regionalPaymentMethod);

        int databaseSizeBeforeUpdate = regionalPaymentMethodRepository.findAll().size();
        regionalPaymentMethodSearchRepository.save(regionalPaymentMethod);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(regionalPaymentMethodSearchRepository.findAll());

        // Update the regionalPaymentMethod
        RegionalPaymentMethod updatedRegionalPaymentMethod = regionalPaymentMethodRepository.findById(regionalPaymentMethod.getId()).get();
        // Disconnect from session so that the updates on updatedRegionalPaymentMethod are not directly saved in db
        em.detach(updatedRegionalPaymentMethod);
        updatedRegionalPaymentMethod
            .isActive(UPDATED_IS_ACTIVE)
            .isDefault(UPDATED_IS_DEFAULT)
            .isPopular(UPDATED_IS_POPULAR)
            .displayOrder(UPDATED_DISPLAY_ORDER)
            .localName(UPDATED_LOCAL_NAME)
            .localDescription(UPDATED_LOCAL_DESCRIPTION)
            .minimumAmount(UPDATED_MINIMUM_AMOUNT)
            .maximumAmount(UPDATED_MAXIMUM_AMOUNT)
            .dailyLimit(UPDATED_DAILY_LIMIT)
            .monthlyLimit(UPDATED_MONTHLY_LIMIT)
            .fees(UPDATED_FEES)
            .promotionalOffer(UPDATED_PROMOTIONAL_OFFER)
            .complianceNotes(UPDATED_COMPLIANCE_NOTES)
            .kycRequired(UPDATED_KYC_REQUIRED)
            .taxApplicable(UPDATED_TAX_APPLICABLE)
            .holidayRestrictions(UPDATED_HOLIDAY_RESTRICTIONS);
        RegionalPaymentMethodDTO regionalPaymentMethodDTO = regionalPaymentMethodMapper.toDto(updatedRegionalPaymentMethod);

        restRegionalPaymentMethodMockMvc
            .perform(
                put(ENTITY_API_URL_ID, regionalPaymentMethodDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(regionalPaymentMethodDTO))
            )
            .andExpect(status().isOk());

        // Validate the RegionalPaymentMethod in the database
        List<RegionalPaymentMethod> regionalPaymentMethodList = regionalPaymentMethodRepository.findAll();
        assertThat(regionalPaymentMethodList).hasSize(databaseSizeBeforeUpdate);
        RegionalPaymentMethod testRegionalPaymentMethod = regionalPaymentMethodList.get(regionalPaymentMethodList.size() - 1);
        assertThat(testRegionalPaymentMethod.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testRegionalPaymentMethod.getIsDefault()).isEqualTo(UPDATED_IS_DEFAULT);
        assertThat(testRegionalPaymentMethod.getIsPopular()).isEqualTo(UPDATED_IS_POPULAR);
        assertThat(testRegionalPaymentMethod.getDisplayOrder()).isEqualTo(UPDATED_DISPLAY_ORDER);
        assertThat(testRegionalPaymentMethod.getLocalName()).isEqualTo(UPDATED_LOCAL_NAME);
        assertThat(testRegionalPaymentMethod.getLocalDescription()).isEqualTo(UPDATED_LOCAL_DESCRIPTION);
        assertThat(testRegionalPaymentMethod.getMinimumAmount()).isEqualByComparingTo(UPDATED_MINIMUM_AMOUNT);
        assertThat(testRegionalPaymentMethod.getMaximumAmount()).isEqualByComparingTo(UPDATED_MAXIMUM_AMOUNT);
        assertThat(testRegionalPaymentMethod.getDailyLimit()).isEqualByComparingTo(UPDATED_DAILY_LIMIT);
        assertThat(testRegionalPaymentMethod.getMonthlyLimit()).isEqualByComparingTo(UPDATED_MONTHLY_LIMIT);
        assertThat(testRegionalPaymentMethod.getFees()).isEqualTo(UPDATED_FEES);
        assertThat(testRegionalPaymentMethod.getPromotionalOffer()).isEqualTo(UPDATED_PROMOTIONAL_OFFER);
        assertThat(testRegionalPaymentMethod.getComplianceNotes()).isEqualTo(UPDATED_COMPLIANCE_NOTES);
        assertThat(testRegionalPaymentMethod.getKycRequired()).isEqualTo(UPDATED_KYC_REQUIRED);
        assertThat(testRegionalPaymentMethod.getTaxApplicable()).isEqualTo(UPDATED_TAX_APPLICABLE);
        assertThat(testRegionalPaymentMethod.getHolidayRestrictions()).isEqualTo(UPDATED_HOLIDAY_RESTRICTIONS);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(regionalPaymentMethodSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<RegionalPaymentMethod> regionalPaymentMethodSearchList = IterableUtils.toList(
                    regionalPaymentMethodSearchRepository.findAll()
                );
                RegionalPaymentMethod testRegionalPaymentMethodSearch = regionalPaymentMethodSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testRegionalPaymentMethodSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testRegionalPaymentMethodSearch.getIsDefault()).isEqualTo(UPDATED_IS_DEFAULT);
                assertThat(testRegionalPaymentMethodSearch.getIsPopular()).isEqualTo(UPDATED_IS_POPULAR);
                assertThat(testRegionalPaymentMethodSearch.getDisplayOrder()).isEqualTo(UPDATED_DISPLAY_ORDER);
                assertThat(testRegionalPaymentMethodSearch.getLocalName()).isEqualTo(UPDATED_LOCAL_NAME);
                assertThat(testRegionalPaymentMethodSearch.getLocalDescription()).isEqualTo(UPDATED_LOCAL_DESCRIPTION);
                assertThat(testRegionalPaymentMethodSearch.getMinimumAmount()).isEqualByComparingTo(UPDATED_MINIMUM_AMOUNT);
                assertThat(testRegionalPaymentMethodSearch.getMaximumAmount()).isEqualByComparingTo(UPDATED_MAXIMUM_AMOUNT);
                assertThat(testRegionalPaymentMethodSearch.getDailyLimit()).isEqualByComparingTo(UPDATED_DAILY_LIMIT);
                assertThat(testRegionalPaymentMethodSearch.getMonthlyLimit()).isEqualByComparingTo(UPDATED_MONTHLY_LIMIT);
                assertThat(testRegionalPaymentMethodSearch.getFees()).isEqualTo(UPDATED_FEES);
                assertThat(testRegionalPaymentMethodSearch.getPromotionalOffer()).isEqualTo(UPDATED_PROMOTIONAL_OFFER);
                assertThat(testRegionalPaymentMethodSearch.getComplianceNotes()).isEqualTo(UPDATED_COMPLIANCE_NOTES);
                assertThat(testRegionalPaymentMethodSearch.getKycRequired()).isEqualTo(UPDATED_KYC_REQUIRED);
                assertThat(testRegionalPaymentMethodSearch.getTaxApplicable()).isEqualTo(UPDATED_TAX_APPLICABLE);
                assertThat(testRegionalPaymentMethodSearch.getHolidayRestrictions()).isEqualTo(UPDATED_HOLIDAY_RESTRICTIONS);
            });
    }

    @Test
    @Transactional
    void putNonExistingRegionalPaymentMethod() throws Exception {
        int databaseSizeBeforeUpdate = regionalPaymentMethodRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(regionalPaymentMethodSearchRepository.findAll());
        regionalPaymentMethod.setId(count.incrementAndGet());

        // Create the RegionalPaymentMethod
        RegionalPaymentMethodDTO regionalPaymentMethodDTO = regionalPaymentMethodMapper.toDto(regionalPaymentMethod);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restRegionalPaymentMethodMockMvc
            .perform(
                put(ENTITY_API_URL_ID, regionalPaymentMethodDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(regionalPaymentMethodDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the RegionalPaymentMethod in the database
        List<RegionalPaymentMethod> regionalPaymentMethodList = regionalPaymentMethodRepository.findAll();
        assertThat(regionalPaymentMethodList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(regionalPaymentMethodSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchRegionalPaymentMethod() throws Exception {
        int databaseSizeBeforeUpdate = regionalPaymentMethodRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(regionalPaymentMethodSearchRepository.findAll());
        regionalPaymentMethod.setId(count.incrementAndGet());

        // Create the RegionalPaymentMethod
        RegionalPaymentMethodDTO regionalPaymentMethodDTO = regionalPaymentMethodMapper.toDto(regionalPaymentMethod);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restRegionalPaymentMethodMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(regionalPaymentMethodDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the RegionalPaymentMethod in the database
        List<RegionalPaymentMethod> regionalPaymentMethodList = regionalPaymentMethodRepository.findAll();
        assertThat(regionalPaymentMethodList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(regionalPaymentMethodSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamRegionalPaymentMethod() throws Exception {
        int databaseSizeBeforeUpdate = regionalPaymentMethodRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(regionalPaymentMethodSearchRepository.findAll());
        regionalPaymentMethod.setId(count.incrementAndGet());

        // Create the RegionalPaymentMethod
        RegionalPaymentMethodDTO regionalPaymentMethodDTO = regionalPaymentMethodMapper.toDto(regionalPaymentMethod);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restRegionalPaymentMethodMockMvc
            .perform(
                put(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(regionalPaymentMethodDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the RegionalPaymentMethod in the database
        List<RegionalPaymentMethod> regionalPaymentMethodList = regionalPaymentMethodRepository.findAll();
        assertThat(regionalPaymentMethodList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(regionalPaymentMethodSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateRegionalPaymentMethodWithPatch() throws Exception {
        // Initialize the database
        regionalPaymentMethodRepository.saveAndFlush(regionalPaymentMethod);

        int databaseSizeBeforeUpdate = regionalPaymentMethodRepository.findAll().size();

        // Update the regionalPaymentMethod using partial update
        RegionalPaymentMethod partialUpdatedRegionalPaymentMethod = new RegionalPaymentMethod();
        partialUpdatedRegionalPaymentMethod.setId(regionalPaymentMethod.getId());

        partialUpdatedRegionalPaymentMethod
            .isActive(UPDATED_IS_ACTIVE)
            .isDefault(UPDATED_IS_DEFAULT)
            .isPopular(UPDATED_IS_POPULAR)
            .displayOrder(UPDATED_DISPLAY_ORDER)
            .localDescription(UPDATED_LOCAL_DESCRIPTION)
            .minimumAmount(UPDATED_MINIMUM_AMOUNT)
            .maximumAmount(UPDATED_MAXIMUM_AMOUNT)
            .monthlyLimit(UPDATED_MONTHLY_LIMIT)
            .promotionalOffer(UPDATED_PROMOTIONAL_OFFER)
            .complianceNotes(UPDATED_COMPLIANCE_NOTES)
            .kycRequired(UPDATED_KYC_REQUIRED)
            .holidayRestrictions(UPDATED_HOLIDAY_RESTRICTIONS);

        restRegionalPaymentMethodMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedRegionalPaymentMethod.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedRegionalPaymentMethod))
            )
            .andExpect(status().isOk());

        // Validate the RegionalPaymentMethod in the database
        List<RegionalPaymentMethod> regionalPaymentMethodList = regionalPaymentMethodRepository.findAll();
        assertThat(regionalPaymentMethodList).hasSize(databaseSizeBeforeUpdate);
        RegionalPaymentMethod testRegionalPaymentMethod = regionalPaymentMethodList.get(regionalPaymentMethodList.size() - 1);
        assertThat(testRegionalPaymentMethod.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testRegionalPaymentMethod.getIsDefault()).isEqualTo(UPDATED_IS_DEFAULT);
        assertThat(testRegionalPaymentMethod.getIsPopular()).isEqualTo(UPDATED_IS_POPULAR);
        assertThat(testRegionalPaymentMethod.getDisplayOrder()).isEqualTo(UPDATED_DISPLAY_ORDER);
        assertThat(testRegionalPaymentMethod.getLocalName()).isEqualTo(DEFAULT_LOCAL_NAME);
        assertThat(testRegionalPaymentMethod.getLocalDescription()).isEqualTo(UPDATED_LOCAL_DESCRIPTION);
        assertThat(testRegionalPaymentMethod.getMinimumAmount()).isEqualByComparingTo(UPDATED_MINIMUM_AMOUNT);
        assertThat(testRegionalPaymentMethod.getMaximumAmount()).isEqualByComparingTo(UPDATED_MAXIMUM_AMOUNT);
        assertThat(testRegionalPaymentMethod.getDailyLimit()).isEqualByComparingTo(DEFAULT_DAILY_LIMIT);
        assertThat(testRegionalPaymentMethod.getMonthlyLimit()).isEqualByComparingTo(UPDATED_MONTHLY_LIMIT);
        assertThat(testRegionalPaymentMethod.getFees()).isEqualTo(DEFAULT_FEES);
        assertThat(testRegionalPaymentMethod.getPromotionalOffer()).isEqualTo(UPDATED_PROMOTIONAL_OFFER);
        assertThat(testRegionalPaymentMethod.getComplianceNotes()).isEqualTo(UPDATED_COMPLIANCE_NOTES);
        assertThat(testRegionalPaymentMethod.getKycRequired()).isEqualTo(UPDATED_KYC_REQUIRED);
        assertThat(testRegionalPaymentMethod.getTaxApplicable()).isEqualTo(DEFAULT_TAX_APPLICABLE);
        assertThat(testRegionalPaymentMethod.getHolidayRestrictions()).isEqualTo(UPDATED_HOLIDAY_RESTRICTIONS);
    }

    @Test
    @Transactional
    void fullUpdateRegionalPaymentMethodWithPatch() throws Exception {
        // Initialize the database
        regionalPaymentMethodRepository.saveAndFlush(regionalPaymentMethod);

        int databaseSizeBeforeUpdate = regionalPaymentMethodRepository.findAll().size();

        // Update the regionalPaymentMethod using partial update
        RegionalPaymentMethod partialUpdatedRegionalPaymentMethod = new RegionalPaymentMethod();
        partialUpdatedRegionalPaymentMethod.setId(regionalPaymentMethod.getId());

        partialUpdatedRegionalPaymentMethod
            .isActive(UPDATED_IS_ACTIVE)
            .isDefault(UPDATED_IS_DEFAULT)
            .isPopular(UPDATED_IS_POPULAR)
            .displayOrder(UPDATED_DISPLAY_ORDER)
            .localName(UPDATED_LOCAL_NAME)
            .localDescription(UPDATED_LOCAL_DESCRIPTION)
            .minimumAmount(UPDATED_MINIMUM_AMOUNT)
            .maximumAmount(UPDATED_MAXIMUM_AMOUNT)
            .dailyLimit(UPDATED_DAILY_LIMIT)
            .monthlyLimit(UPDATED_MONTHLY_LIMIT)
            .fees(UPDATED_FEES)
            .promotionalOffer(UPDATED_PROMOTIONAL_OFFER)
            .complianceNotes(UPDATED_COMPLIANCE_NOTES)
            .kycRequired(UPDATED_KYC_REQUIRED)
            .taxApplicable(UPDATED_TAX_APPLICABLE)
            .holidayRestrictions(UPDATED_HOLIDAY_RESTRICTIONS);

        restRegionalPaymentMethodMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedRegionalPaymentMethod.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedRegionalPaymentMethod))
            )
            .andExpect(status().isOk());

        // Validate the RegionalPaymentMethod in the database
        List<RegionalPaymentMethod> regionalPaymentMethodList = regionalPaymentMethodRepository.findAll();
        assertThat(regionalPaymentMethodList).hasSize(databaseSizeBeforeUpdate);
        RegionalPaymentMethod testRegionalPaymentMethod = regionalPaymentMethodList.get(regionalPaymentMethodList.size() - 1);
        assertThat(testRegionalPaymentMethod.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testRegionalPaymentMethod.getIsDefault()).isEqualTo(UPDATED_IS_DEFAULT);
        assertThat(testRegionalPaymentMethod.getIsPopular()).isEqualTo(UPDATED_IS_POPULAR);
        assertThat(testRegionalPaymentMethod.getDisplayOrder()).isEqualTo(UPDATED_DISPLAY_ORDER);
        assertThat(testRegionalPaymentMethod.getLocalName()).isEqualTo(UPDATED_LOCAL_NAME);
        assertThat(testRegionalPaymentMethod.getLocalDescription()).isEqualTo(UPDATED_LOCAL_DESCRIPTION);
        assertThat(testRegionalPaymentMethod.getMinimumAmount()).isEqualByComparingTo(UPDATED_MINIMUM_AMOUNT);
        assertThat(testRegionalPaymentMethod.getMaximumAmount()).isEqualByComparingTo(UPDATED_MAXIMUM_AMOUNT);
        assertThat(testRegionalPaymentMethod.getDailyLimit()).isEqualByComparingTo(UPDATED_DAILY_LIMIT);
        assertThat(testRegionalPaymentMethod.getMonthlyLimit()).isEqualByComparingTo(UPDATED_MONTHLY_LIMIT);
        assertThat(testRegionalPaymentMethod.getFees()).isEqualTo(UPDATED_FEES);
        assertThat(testRegionalPaymentMethod.getPromotionalOffer()).isEqualTo(UPDATED_PROMOTIONAL_OFFER);
        assertThat(testRegionalPaymentMethod.getComplianceNotes()).isEqualTo(UPDATED_COMPLIANCE_NOTES);
        assertThat(testRegionalPaymentMethod.getKycRequired()).isEqualTo(UPDATED_KYC_REQUIRED);
        assertThat(testRegionalPaymentMethod.getTaxApplicable()).isEqualTo(UPDATED_TAX_APPLICABLE);
        assertThat(testRegionalPaymentMethod.getHolidayRestrictions()).isEqualTo(UPDATED_HOLIDAY_RESTRICTIONS);
    }

    @Test
    @Transactional
    void patchNonExistingRegionalPaymentMethod() throws Exception {
        int databaseSizeBeforeUpdate = regionalPaymentMethodRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(regionalPaymentMethodSearchRepository.findAll());
        regionalPaymentMethod.setId(count.incrementAndGet());

        // Create the RegionalPaymentMethod
        RegionalPaymentMethodDTO regionalPaymentMethodDTO = regionalPaymentMethodMapper.toDto(regionalPaymentMethod);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restRegionalPaymentMethodMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, regionalPaymentMethodDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(regionalPaymentMethodDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the RegionalPaymentMethod in the database
        List<RegionalPaymentMethod> regionalPaymentMethodList = regionalPaymentMethodRepository.findAll();
        assertThat(regionalPaymentMethodList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(regionalPaymentMethodSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchRegionalPaymentMethod() throws Exception {
        int databaseSizeBeforeUpdate = regionalPaymentMethodRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(regionalPaymentMethodSearchRepository.findAll());
        regionalPaymentMethod.setId(count.incrementAndGet());

        // Create the RegionalPaymentMethod
        RegionalPaymentMethodDTO regionalPaymentMethodDTO = regionalPaymentMethodMapper.toDto(regionalPaymentMethod);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restRegionalPaymentMethodMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(regionalPaymentMethodDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the RegionalPaymentMethod in the database
        List<RegionalPaymentMethod> regionalPaymentMethodList = regionalPaymentMethodRepository.findAll();
        assertThat(regionalPaymentMethodList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(regionalPaymentMethodSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamRegionalPaymentMethod() throws Exception {
        int databaseSizeBeforeUpdate = regionalPaymentMethodRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(regionalPaymentMethodSearchRepository.findAll());
        regionalPaymentMethod.setId(count.incrementAndGet());

        // Create the RegionalPaymentMethod
        RegionalPaymentMethodDTO regionalPaymentMethodDTO = regionalPaymentMethodMapper.toDto(regionalPaymentMethod);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restRegionalPaymentMethodMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(regionalPaymentMethodDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the RegionalPaymentMethod in the database
        List<RegionalPaymentMethod> regionalPaymentMethodList = regionalPaymentMethodRepository.findAll();
        assertThat(regionalPaymentMethodList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(regionalPaymentMethodSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteRegionalPaymentMethod() throws Exception {
        // Initialize the database
        regionalPaymentMethodRepository.saveAndFlush(regionalPaymentMethod);
        regionalPaymentMethodRepository.save(regionalPaymentMethod);
        regionalPaymentMethodSearchRepository.save(regionalPaymentMethod);

        int databaseSizeBeforeDelete = regionalPaymentMethodRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(regionalPaymentMethodSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the regionalPaymentMethod
        restRegionalPaymentMethodMockMvc
            .perform(delete(ENTITY_API_URL_ID, regionalPaymentMethod.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<RegionalPaymentMethod> regionalPaymentMethodList = regionalPaymentMethodRepository.findAll();
        assertThat(regionalPaymentMethodList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(regionalPaymentMethodSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchRegionalPaymentMethod() throws Exception {
        // Initialize the database
        regionalPaymentMethod = regionalPaymentMethodRepository.saveAndFlush(regionalPaymentMethod);
        regionalPaymentMethodSearchRepository.save(regionalPaymentMethod);

        // Search the regionalPaymentMethod
        restRegionalPaymentMethodMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + regionalPaymentMethod.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(regionalPaymentMethod.getId().intValue())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].isDefault").value(hasItem(DEFAULT_IS_DEFAULT.booleanValue())))
            .andExpect(jsonPath("$.[*].isPopular").value(hasItem(DEFAULT_IS_POPULAR.booleanValue())))
            .andExpect(jsonPath("$.[*].displayOrder").value(hasItem(DEFAULT_DISPLAY_ORDER)))
            .andExpect(jsonPath("$.[*].localName").value(hasItem(DEFAULT_LOCAL_NAME)))
            .andExpect(jsonPath("$.[*].localDescription").value(hasItem(DEFAULT_LOCAL_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].minimumAmount").value(hasItem(sameNumber(DEFAULT_MINIMUM_AMOUNT))))
            .andExpect(jsonPath("$.[*].maximumAmount").value(hasItem(sameNumber(DEFAULT_MAXIMUM_AMOUNT))))
            .andExpect(jsonPath("$.[*].dailyLimit").value(hasItem(sameNumber(DEFAULT_DAILY_LIMIT))))
            .andExpect(jsonPath("$.[*].monthlyLimit").value(hasItem(sameNumber(DEFAULT_MONTHLY_LIMIT))))
            .andExpect(jsonPath("$.[*].fees").value(hasItem(DEFAULT_FEES)))
            .andExpect(jsonPath("$.[*].promotionalOffer").value(hasItem(DEFAULT_PROMOTIONAL_OFFER)))
            .andExpect(jsonPath("$.[*].complianceNotes").value(hasItem(DEFAULT_COMPLIANCE_NOTES)))
            .andExpect(jsonPath("$.[*].kycRequired").value(hasItem(DEFAULT_KYC_REQUIRED.booleanValue())))
            .andExpect(jsonPath("$.[*].taxApplicable").value(hasItem(DEFAULT_TAX_APPLICABLE.booleanValue())))
            .andExpect(jsonPath("$.[*].holidayRestrictions").value(hasItem(DEFAULT_HOLIDAY_RESTRICTIONS)));
    }
}
