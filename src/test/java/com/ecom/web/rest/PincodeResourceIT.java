package com.ecom.web.rest;

import static com.ecom.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.Pincode;
import com.ecom.domain.User;
import com.ecom.domain.enumeration.ServiceQuality;
import com.ecom.repository.PincodeRepository;
import com.ecom.repository.search.PincodeSearchRepository;
import com.ecom.service.dto.PincodeDTO;
import com.ecom.service.mapper.PincodeMapper;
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
 * Integration tests for the {@link PincodeResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class PincodeResourceIT {

    private static final String DEFAULT_CODE = "AAAAAAAAAA";
    private static final String UPDATED_CODE = "BBBBBBBBBB";

    private static final String DEFAULT_AREA = "AAAAAAAAAA";
    private static final String UPDATED_AREA = "BBBBBBBBBB";

    private static final String DEFAULT_DISTRICT = "AAAAAAAAAA";
    private static final String UPDATED_DISTRICT = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final Boolean DEFAULT_DELIVERY_AVAILABLE = false;
    private static final Boolean UPDATED_DELIVERY_AVAILABLE = true;

    private static final Boolean DEFAULT_EXPRESS_DELIVERY_AVAILABLE = false;
    private static final Boolean UPDATED_EXPRESS_DELIVERY_AVAILABLE = true;

    private static final Boolean DEFAULT_SAME_DAY_DELIVERY_AVAILABLE = false;
    private static final Boolean UPDATED_SAME_DAY_DELIVERY_AVAILABLE = true;

    private static final Boolean DEFAULT_COD_AVAILABLE = false;
    private static final Boolean UPDATED_COD_AVAILABLE = true;

    private static final Integer DEFAULT_STANDARD_DELIVERY_DAYS = 1;
    private static final Integer UPDATED_STANDARD_DELIVERY_DAYS = 2;

    private static final Integer DEFAULT_EXPRESS_DELIVERY_DAYS = 1;
    private static final Integer UPDATED_EXPRESS_DELIVERY_DAYS = 2;

    private static final String DEFAULT_SAME_DAY_DELIVERY_CUTOFF = "AAAAAAAAAA";
    private static final String UPDATED_SAME_DAY_DELIVERY_CUTOFF = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_URBAN = false;
    private static final Boolean UPDATED_IS_URBAN = true;

    private static final ServiceQuality DEFAULT_SERVICE_LEVEL = ServiceQuality.PREMIUM;
    private static final ServiceQuality UPDATED_SERVICE_LEVEL = ServiceQuality.STANDARD;

    private static final String DEFAULT_LAST_MILE_PARTNER = "AAAAAAAAAA";
    private static final String UPDATED_LAST_MILE_PARTNER = "BBBBBBBBBB";

    private static final Double DEFAULT_HUB_DISTANCE = 0D;
    private static final Double UPDATED_HUB_DISTANCE = 1D;

    private static final BigDecimal DEFAULT_STANDARD_DELIVERY_CHARGE = new BigDecimal(0);
    private static final BigDecimal UPDATED_STANDARD_DELIVERY_CHARGE = new BigDecimal(1);

    private static final BigDecimal DEFAULT_EXPRESS_DELIVERY_CHARGE = new BigDecimal(0);
    private static final BigDecimal UPDATED_EXPRESS_DELIVERY_CHARGE = new BigDecimal(1);

    private static final BigDecimal DEFAULT_SAME_DAY_DELIVERY_CHARGE = new BigDecimal(0);
    private static final BigDecimal UPDATED_SAME_DAY_DELIVERY_CHARGE = new BigDecimal(1);

    private static final BigDecimal DEFAULT_FREE_DELIVERY_THRESHOLD = new BigDecimal(0);
    private static final BigDecimal UPDATED_FREE_DELIVERY_THRESHOLD = new BigDecimal(1);

    private static final BigDecimal DEFAULT_COD_CHARGE = new BigDecimal(0);
    private static final BigDecimal UPDATED_COD_CHARGE = new BigDecimal(1);

    private static final Double DEFAULT_LATITUDE = 1D;
    private static final Double UPDATED_LATITUDE = 2D;

    private static final Double DEFAULT_LONGITUDE = 1D;
    private static final Double UPDATED_LONGITUDE = 2D;

    private static final String DEFAULT_DELIVERY_RESTRICTIONS = "AAAAAAAAAA";
    private static final String UPDATED_DELIVERY_RESTRICTIONS = "BBBBBBBBBB";

    private static final String DEFAULT_SPECIAL_INSTRUCTIONS = "AAAAAAAAAA";
    private static final String UPDATED_SPECIAL_INSTRUCTIONS = "BBBBBBBBBB";

    private static final String DEFAULT_BLACKLISTED_CATEGORIES = "AAAAAAAAAA";
    private static final String UPDATED_BLACKLISTED_CATEGORIES = "BBBBBBBBBB";

    private static final Boolean DEFAULT_HOLIDAY_DELIVERY = false;
    private static final Boolean UPDATED_HOLIDAY_DELIVERY = true;

    private static final Boolean DEFAULT_WEEKEND_DELIVERY = false;
    private static final Boolean UPDATED_WEEKEND_DELIVERY = true;

    private static final String DEFAULT_DELIVERY_TIME_SLOTS = "AAAAAAAAAA";
    private static final String UPDATED_DELIVERY_TIME_SLOTS = "BBBBBBBBBB";

    private static final Boolean DEFAULT_HIGH_RISK_AREA = false;
    private static final Boolean UPDATED_HIGH_RISK_AREA = true;

    private static final BigDecimal DEFAULT_SECURITY_DEPOSIT = new BigDecimal(0);
    private static final BigDecimal UPDATED_SECURITY_DEPOSIT = new BigDecimal(1);

    private static final Boolean DEFAULT_VERIFICATION_REQUIRED = false;
    private static final Boolean UPDATED_VERIFICATION_REQUIRED = true;

    private static final Double DEFAULT_AVERAGE_DELIVERY_RATING = 0D;
    private static final Double UPDATED_AVERAGE_DELIVERY_RATING = 1D;

    private static final Integer DEFAULT_DELIVERY_ATTEMPTS = 0;
    private static final Integer UPDATED_DELIVERY_ATTEMPTS = 1;

    private static final Integer DEFAULT_SUCCESSFUL_DELIVERIES = 0;
    private static final Integer UPDATED_SUCCESSFUL_DELIVERIES = 1;

    private static final Double DEFAULT_RTO_RATE = 0D;
    private static final Double UPDATED_RTO_RATE = 1D;

    private static final Double DEFAULT_CUSTOMER_COMPLAINT_RATE = 0D;
    private static final Double UPDATED_CUSTOMER_COMPLAINT_RATE = 1D;

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_MODIFIED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_MODIFIED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/pincodes";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/pincodes";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private PincodeRepository pincodeRepository;

    @Autowired
    private PincodeMapper pincodeMapper;

    @Autowired
    private PincodeSearchRepository pincodeSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restPincodeMockMvc;

    private Pincode pincode;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Pincode createEntity(EntityManager em) {
        Pincode pincode = new Pincode()
            .code(DEFAULT_CODE)
            .area(DEFAULT_AREA)
            .district(DEFAULT_DISTRICT)
            .isActive(DEFAULT_IS_ACTIVE)
            .deliveryAvailable(DEFAULT_DELIVERY_AVAILABLE)
            .expressDeliveryAvailable(DEFAULT_EXPRESS_DELIVERY_AVAILABLE)
            .sameDayDeliveryAvailable(DEFAULT_SAME_DAY_DELIVERY_AVAILABLE)
            .codAvailable(DEFAULT_COD_AVAILABLE)
            .standardDeliveryDays(DEFAULT_STANDARD_DELIVERY_DAYS)
            .expressDeliveryDays(DEFAULT_EXPRESS_DELIVERY_DAYS)
            .sameDayDeliveryCutoff(DEFAULT_SAME_DAY_DELIVERY_CUTOFF)
            .isUrban(DEFAULT_IS_URBAN)
            .serviceLevel(DEFAULT_SERVICE_LEVEL)
            .lastMilePartner(DEFAULT_LAST_MILE_PARTNER)
            .hubDistance(DEFAULT_HUB_DISTANCE)
            .standardDeliveryCharge(DEFAULT_STANDARD_DELIVERY_CHARGE)
            .expressDeliveryCharge(DEFAULT_EXPRESS_DELIVERY_CHARGE)
            .sameDayDeliveryCharge(DEFAULT_SAME_DAY_DELIVERY_CHARGE)
            .freeDeliveryThreshold(DEFAULT_FREE_DELIVERY_THRESHOLD)
            .codCharge(DEFAULT_COD_CHARGE)
            .latitude(DEFAULT_LATITUDE)
            .longitude(DEFAULT_LONGITUDE)
            .deliveryRestrictions(DEFAULT_DELIVERY_RESTRICTIONS)
            .specialInstructions(DEFAULT_SPECIAL_INSTRUCTIONS)
            .blacklistedCategories(DEFAULT_BLACKLISTED_CATEGORIES)
            .holidayDelivery(DEFAULT_HOLIDAY_DELIVERY)
            .weekendDelivery(DEFAULT_WEEKEND_DELIVERY)
            .deliveryTimeSlots(DEFAULT_DELIVERY_TIME_SLOTS)
            .highRiskArea(DEFAULT_HIGH_RISK_AREA)
            .securityDeposit(DEFAULT_SECURITY_DEPOSIT)
            .verificationRequired(DEFAULT_VERIFICATION_REQUIRED)
            .averageDeliveryRating(DEFAULT_AVERAGE_DELIVERY_RATING)
            .deliveryAttempts(DEFAULT_DELIVERY_ATTEMPTS)
            .successfulDeliveries(DEFAULT_SUCCESSFUL_DELIVERIES)
            .rtoRate(DEFAULT_RTO_RATE)
            .customerComplaintRate(DEFAULT_CUSTOMER_COMPLAINT_RATE)
            .createdDate(DEFAULT_CREATED_DATE)
            .modifiedDate(DEFAULT_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        pincode.setCreatedBy(user);
        return pincode;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Pincode createUpdatedEntity(EntityManager em) {
        Pincode pincode = new Pincode()
            .code(UPDATED_CODE)
            .area(UPDATED_AREA)
            .district(UPDATED_DISTRICT)
            .isActive(UPDATED_IS_ACTIVE)
            .deliveryAvailable(UPDATED_DELIVERY_AVAILABLE)
            .expressDeliveryAvailable(UPDATED_EXPRESS_DELIVERY_AVAILABLE)
            .sameDayDeliveryAvailable(UPDATED_SAME_DAY_DELIVERY_AVAILABLE)
            .codAvailable(UPDATED_COD_AVAILABLE)
            .standardDeliveryDays(UPDATED_STANDARD_DELIVERY_DAYS)
            .expressDeliveryDays(UPDATED_EXPRESS_DELIVERY_DAYS)
            .sameDayDeliveryCutoff(UPDATED_SAME_DAY_DELIVERY_CUTOFF)
            .isUrban(UPDATED_IS_URBAN)
            .serviceLevel(UPDATED_SERVICE_LEVEL)
            .lastMilePartner(UPDATED_LAST_MILE_PARTNER)
            .hubDistance(UPDATED_HUB_DISTANCE)
            .standardDeliveryCharge(UPDATED_STANDARD_DELIVERY_CHARGE)
            .expressDeliveryCharge(UPDATED_EXPRESS_DELIVERY_CHARGE)
            .sameDayDeliveryCharge(UPDATED_SAME_DAY_DELIVERY_CHARGE)
            .freeDeliveryThreshold(UPDATED_FREE_DELIVERY_THRESHOLD)
            .codCharge(UPDATED_COD_CHARGE)
            .latitude(UPDATED_LATITUDE)
            .longitude(UPDATED_LONGITUDE)
            .deliveryRestrictions(UPDATED_DELIVERY_RESTRICTIONS)
            .specialInstructions(UPDATED_SPECIAL_INSTRUCTIONS)
            .blacklistedCategories(UPDATED_BLACKLISTED_CATEGORIES)
            .holidayDelivery(UPDATED_HOLIDAY_DELIVERY)
            .weekendDelivery(UPDATED_WEEKEND_DELIVERY)
            .deliveryTimeSlots(UPDATED_DELIVERY_TIME_SLOTS)
            .highRiskArea(UPDATED_HIGH_RISK_AREA)
            .securityDeposit(UPDATED_SECURITY_DEPOSIT)
            .verificationRequired(UPDATED_VERIFICATION_REQUIRED)
            .averageDeliveryRating(UPDATED_AVERAGE_DELIVERY_RATING)
            .deliveryAttempts(UPDATED_DELIVERY_ATTEMPTS)
            .successfulDeliveries(UPDATED_SUCCESSFUL_DELIVERIES)
            .rtoRate(UPDATED_RTO_RATE)
            .customerComplaintRate(UPDATED_CUSTOMER_COMPLAINT_RATE)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        pincode.setCreatedBy(user);
        return pincode;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        pincodeSearchRepository.deleteAll();
        assertThat(pincodeSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        pincode = createEntity(em);
    }

    @Test
    @Transactional
    void createPincode() throws Exception {
        int databaseSizeBeforeCreate = pincodeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
        // Create the Pincode
        PincodeDTO pincodeDTO = pincodeMapper.toDto(pincode);
        restPincodeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(pincodeDTO)))
            .andExpect(status().isCreated());

        // Validate the Pincode in the database
        List<Pincode> pincodeList = pincodeRepository.findAll();
        assertThat(pincodeList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        Pincode testPincode = pincodeList.get(pincodeList.size() - 1);
        assertThat(testPincode.getCode()).isEqualTo(DEFAULT_CODE);
        assertThat(testPincode.getArea()).isEqualTo(DEFAULT_AREA);
        assertThat(testPincode.getDistrict()).isEqualTo(DEFAULT_DISTRICT);
        assertThat(testPincode.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testPincode.getDeliveryAvailable()).isEqualTo(DEFAULT_DELIVERY_AVAILABLE);
        assertThat(testPincode.getExpressDeliveryAvailable()).isEqualTo(DEFAULT_EXPRESS_DELIVERY_AVAILABLE);
        assertThat(testPincode.getSameDayDeliveryAvailable()).isEqualTo(DEFAULT_SAME_DAY_DELIVERY_AVAILABLE);
        assertThat(testPincode.getCodAvailable()).isEqualTo(DEFAULT_COD_AVAILABLE);
        assertThat(testPincode.getStandardDeliveryDays()).isEqualTo(DEFAULT_STANDARD_DELIVERY_DAYS);
        assertThat(testPincode.getExpressDeliveryDays()).isEqualTo(DEFAULT_EXPRESS_DELIVERY_DAYS);
        assertThat(testPincode.getSameDayDeliveryCutoff()).isEqualTo(DEFAULT_SAME_DAY_DELIVERY_CUTOFF);
        assertThat(testPincode.getIsUrban()).isEqualTo(DEFAULT_IS_URBAN);
        assertThat(testPincode.getServiceLevel()).isEqualTo(DEFAULT_SERVICE_LEVEL);
        assertThat(testPincode.getLastMilePartner()).isEqualTo(DEFAULT_LAST_MILE_PARTNER);
        assertThat(testPincode.getHubDistance()).isEqualTo(DEFAULT_HUB_DISTANCE);
        assertThat(testPincode.getStandardDeliveryCharge()).isEqualByComparingTo(DEFAULT_STANDARD_DELIVERY_CHARGE);
        assertThat(testPincode.getExpressDeliveryCharge()).isEqualByComparingTo(DEFAULT_EXPRESS_DELIVERY_CHARGE);
        assertThat(testPincode.getSameDayDeliveryCharge()).isEqualByComparingTo(DEFAULT_SAME_DAY_DELIVERY_CHARGE);
        assertThat(testPincode.getFreeDeliveryThreshold()).isEqualByComparingTo(DEFAULT_FREE_DELIVERY_THRESHOLD);
        assertThat(testPincode.getCodCharge()).isEqualByComparingTo(DEFAULT_COD_CHARGE);
        assertThat(testPincode.getLatitude()).isEqualTo(DEFAULT_LATITUDE);
        assertThat(testPincode.getLongitude()).isEqualTo(DEFAULT_LONGITUDE);
        assertThat(testPincode.getDeliveryRestrictions()).isEqualTo(DEFAULT_DELIVERY_RESTRICTIONS);
        assertThat(testPincode.getSpecialInstructions()).isEqualTo(DEFAULT_SPECIAL_INSTRUCTIONS);
        assertThat(testPincode.getBlacklistedCategories()).isEqualTo(DEFAULT_BLACKLISTED_CATEGORIES);
        assertThat(testPincode.getHolidayDelivery()).isEqualTo(DEFAULT_HOLIDAY_DELIVERY);
        assertThat(testPincode.getWeekendDelivery()).isEqualTo(DEFAULT_WEEKEND_DELIVERY);
        assertThat(testPincode.getDeliveryTimeSlots()).isEqualTo(DEFAULT_DELIVERY_TIME_SLOTS);
        assertThat(testPincode.getHighRiskArea()).isEqualTo(DEFAULT_HIGH_RISK_AREA);
        assertThat(testPincode.getSecurityDeposit()).isEqualByComparingTo(DEFAULT_SECURITY_DEPOSIT);
        assertThat(testPincode.getVerificationRequired()).isEqualTo(DEFAULT_VERIFICATION_REQUIRED);
        assertThat(testPincode.getAverageDeliveryRating()).isEqualTo(DEFAULT_AVERAGE_DELIVERY_RATING);
        assertThat(testPincode.getDeliveryAttempts()).isEqualTo(DEFAULT_DELIVERY_ATTEMPTS);
        assertThat(testPincode.getSuccessfulDeliveries()).isEqualTo(DEFAULT_SUCCESSFUL_DELIVERIES);
        assertThat(testPincode.getRtoRate()).isEqualTo(DEFAULT_RTO_RATE);
        assertThat(testPincode.getCustomerComplaintRate()).isEqualTo(DEFAULT_CUSTOMER_COMPLAINT_RATE);
        assertThat(testPincode.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testPincode.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void createPincodeWithExistingId() throws Exception {
        // Create the Pincode with an existing ID
        pincode.setId(1L);
        PincodeDTO pincodeDTO = pincodeMapper.toDto(pincode);

        int databaseSizeBeforeCreate = pincodeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pincodeSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restPincodeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(pincodeDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Pincode in the database
        List<Pincode> pincodeList = pincodeRepository.findAll();
        assertThat(pincodeList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCodeIsRequired() throws Exception {
        int databaseSizeBeforeTest = pincodeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
        // set the field null
        pincode.setCode(null);

        // Create the Pincode, which fails.
        PincodeDTO pincodeDTO = pincodeMapper.toDto(pincode);

        restPincodeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(pincodeDTO)))
            .andExpect(status().isBadRequest());

        List<Pincode> pincodeList = pincodeRepository.findAll();
        assertThat(pincodeList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = pincodeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
        // set the field null
        pincode.setIsActive(null);

        // Create the Pincode, which fails.
        PincodeDTO pincodeDTO = pincodeMapper.toDto(pincode);

        restPincodeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(pincodeDTO)))
            .andExpect(status().isBadRequest());

        List<Pincode> pincodeList = pincodeRepository.findAll();
        assertThat(pincodeList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDeliveryAvailableIsRequired() throws Exception {
        int databaseSizeBeforeTest = pincodeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
        // set the field null
        pincode.setDeliveryAvailable(null);

        // Create the Pincode, which fails.
        PincodeDTO pincodeDTO = pincodeMapper.toDto(pincode);

        restPincodeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(pincodeDTO)))
            .andExpect(status().isBadRequest());

        List<Pincode> pincodeList = pincodeRepository.findAll();
        assertThat(pincodeList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCodAvailableIsRequired() throws Exception {
        int databaseSizeBeforeTest = pincodeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
        // set the field null
        pincode.setCodAvailable(null);

        // Create the Pincode, which fails.
        PincodeDTO pincodeDTO = pincodeMapper.toDto(pincode);

        restPincodeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(pincodeDTO)))
            .andExpect(status().isBadRequest());

        List<Pincode> pincodeList = pincodeRepository.findAll();
        assertThat(pincodeList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkServiceLevelIsRequired() throws Exception {
        int databaseSizeBeforeTest = pincodeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
        // set the field null
        pincode.setServiceLevel(null);

        // Create the Pincode, which fails.
        PincodeDTO pincodeDTO = pincodeMapper.toDto(pincode);

        restPincodeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(pincodeDTO)))
            .andExpect(status().isBadRequest());

        List<Pincode> pincodeList = pincodeRepository.findAll();
        assertThat(pincodeList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = pincodeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
        // set the field null
        pincode.setCreatedDate(null);

        // Create the Pincode, which fails.
        PincodeDTO pincodeDTO = pincodeMapper.toDto(pincode);

        restPincodeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(pincodeDTO)))
            .andExpect(status().isBadRequest());

        List<Pincode> pincodeList = pincodeRepository.findAll();
        assertThat(pincodeList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllPincodes() throws Exception {
        // Initialize the database
        pincodeRepository.saveAndFlush(pincode);

        // Get all the pincodeList
        restPincodeMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(pincode.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].area").value(hasItem(DEFAULT_AREA)))
            .andExpect(jsonPath("$.[*].district").value(hasItem(DEFAULT_DISTRICT)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].deliveryAvailable").value(hasItem(DEFAULT_DELIVERY_AVAILABLE.booleanValue())))
            .andExpect(jsonPath("$.[*].expressDeliveryAvailable").value(hasItem(DEFAULT_EXPRESS_DELIVERY_AVAILABLE.booleanValue())))
            .andExpect(jsonPath("$.[*].sameDayDeliveryAvailable").value(hasItem(DEFAULT_SAME_DAY_DELIVERY_AVAILABLE.booleanValue())))
            .andExpect(jsonPath("$.[*].codAvailable").value(hasItem(DEFAULT_COD_AVAILABLE.booleanValue())))
            .andExpect(jsonPath("$.[*].standardDeliveryDays").value(hasItem(DEFAULT_STANDARD_DELIVERY_DAYS)))
            .andExpect(jsonPath("$.[*].expressDeliveryDays").value(hasItem(DEFAULT_EXPRESS_DELIVERY_DAYS)))
            .andExpect(jsonPath("$.[*].sameDayDeliveryCutoff").value(hasItem(DEFAULT_SAME_DAY_DELIVERY_CUTOFF)))
            .andExpect(jsonPath("$.[*].isUrban").value(hasItem(DEFAULT_IS_URBAN.booleanValue())))
            .andExpect(jsonPath("$.[*].serviceLevel").value(hasItem(DEFAULT_SERVICE_LEVEL.toString())))
            .andExpect(jsonPath("$.[*].lastMilePartner").value(hasItem(DEFAULT_LAST_MILE_PARTNER)))
            .andExpect(jsonPath("$.[*].hubDistance").value(hasItem(DEFAULT_HUB_DISTANCE.doubleValue())))
            .andExpect(jsonPath("$.[*].standardDeliveryCharge").value(hasItem(sameNumber(DEFAULT_STANDARD_DELIVERY_CHARGE))))
            .andExpect(jsonPath("$.[*].expressDeliveryCharge").value(hasItem(sameNumber(DEFAULT_EXPRESS_DELIVERY_CHARGE))))
            .andExpect(jsonPath("$.[*].sameDayDeliveryCharge").value(hasItem(sameNumber(DEFAULT_SAME_DAY_DELIVERY_CHARGE))))
            .andExpect(jsonPath("$.[*].freeDeliveryThreshold").value(hasItem(sameNumber(DEFAULT_FREE_DELIVERY_THRESHOLD))))
            .andExpect(jsonPath("$.[*].codCharge").value(hasItem(sameNumber(DEFAULT_COD_CHARGE))))
            .andExpect(jsonPath("$.[*].latitude").value(hasItem(DEFAULT_LATITUDE.doubleValue())))
            .andExpect(jsonPath("$.[*].longitude").value(hasItem(DEFAULT_LONGITUDE.doubleValue())))
            .andExpect(jsonPath("$.[*].deliveryRestrictions").value(hasItem(DEFAULT_DELIVERY_RESTRICTIONS)))
            .andExpect(jsonPath("$.[*].specialInstructions").value(hasItem(DEFAULT_SPECIAL_INSTRUCTIONS)))
            .andExpect(jsonPath("$.[*].blacklistedCategories").value(hasItem(DEFAULT_BLACKLISTED_CATEGORIES)))
            .andExpect(jsonPath("$.[*].holidayDelivery").value(hasItem(DEFAULT_HOLIDAY_DELIVERY.booleanValue())))
            .andExpect(jsonPath("$.[*].weekendDelivery").value(hasItem(DEFAULT_WEEKEND_DELIVERY.booleanValue())))
            .andExpect(jsonPath("$.[*].deliveryTimeSlots").value(hasItem(DEFAULT_DELIVERY_TIME_SLOTS)))
            .andExpect(jsonPath("$.[*].highRiskArea").value(hasItem(DEFAULT_HIGH_RISK_AREA.booleanValue())))
            .andExpect(jsonPath("$.[*].securityDeposit").value(hasItem(sameNumber(DEFAULT_SECURITY_DEPOSIT))))
            .andExpect(jsonPath("$.[*].verificationRequired").value(hasItem(DEFAULT_VERIFICATION_REQUIRED.booleanValue())))
            .andExpect(jsonPath("$.[*].averageDeliveryRating").value(hasItem(DEFAULT_AVERAGE_DELIVERY_RATING.doubleValue())))
            .andExpect(jsonPath("$.[*].deliveryAttempts").value(hasItem(DEFAULT_DELIVERY_ATTEMPTS)))
            .andExpect(jsonPath("$.[*].successfulDeliveries").value(hasItem(DEFAULT_SUCCESSFUL_DELIVERIES)))
            .andExpect(jsonPath("$.[*].rtoRate").value(hasItem(DEFAULT_RTO_RATE.doubleValue())))
            .andExpect(jsonPath("$.[*].customerComplaintRate").value(hasItem(DEFAULT_CUSTOMER_COMPLAINT_RATE.doubleValue())))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }

    @Test
    @Transactional
    void getPincode() throws Exception {
        // Initialize the database
        pincodeRepository.saveAndFlush(pincode);

        // Get the pincode
        restPincodeMockMvc
            .perform(get(ENTITY_API_URL_ID, pincode.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(pincode.getId().intValue()))
            .andExpect(jsonPath("$.code").value(DEFAULT_CODE))
            .andExpect(jsonPath("$.area").value(DEFAULT_AREA))
            .andExpect(jsonPath("$.district").value(DEFAULT_DISTRICT))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.deliveryAvailable").value(DEFAULT_DELIVERY_AVAILABLE.booleanValue()))
            .andExpect(jsonPath("$.expressDeliveryAvailable").value(DEFAULT_EXPRESS_DELIVERY_AVAILABLE.booleanValue()))
            .andExpect(jsonPath("$.sameDayDeliveryAvailable").value(DEFAULT_SAME_DAY_DELIVERY_AVAILABLE.booleanValue()))
            .andExpect(jsonPath("$.codAvailable").value(DEFAULT_COD_AVAILABLE.booleanValue()))
            .andExpect(jsonPath("$.standardDeliveryDays").value(DEFAULT_STANDARD_DELIVERY_DAYS))
            .andExpect(jsonPath("$.expressDeliveryDays").value(DEFAULT_EXPRESS_DELIVERY_DAYS))
            .andExpect(jsonPath("$.sameDayDeliveryCutoff").value(DEFAULT_SAME_DAY_DELIVERY_CUTOFF))
            .andExpect(jsonPath("$.isUrban").value(DEFAULT_IS_URBAN.booleanValue()))
            .andExpect(jsonPath("$.serviceLevel").value(DEFAULT_SERVICE_LEVEL.toString()))
            .andExpect(jsonPath("$.lastMilePartner").value(DEFAULT_LAST_MILE_PARTNER))
            .andExpect(jsonPath("$.hubDistance").value(DEFAULT_HUB_DISTANCE.doubleValue()))
            .andExpect(jsonPath("$.standardDeliveryCharge").value(sameNumber(DEFAULT_STANDARD_DELIVERY_CHARGE)))
            .andExpect(jsonPath("$.expressDeliveryCharge").value(sameNumber(DEFAULT_EXPRESS_DELIVERY_CHARGE)))
            .andExpect(jsonPath("$.sameDayDeliveryCharge").value(sameNumber(DEFAULT_SAME_DAY_DELIVERY_CHARGE)))
            .andExpect(jsonPath("$.freeDeliveryThreshold").value(sameNumber(DEFAULT_FREE_DELIVERY_THRESHOLD)))
            .andExpect(jsonPath("$.codCharge").value(sameNumber(DEFAULT_COD_CHARGE)))
            .andExpect(jsonPath("$.latitude").value(DEFAULT_LATITUDE.doubleValue()))
            .andExpect(jsonPath("$.longitude").value(DEFAULT_LONGITUDE.doubleValue()))
            .andExpect(jsonPath("$.deliveryRestrictions").value(DEFAULT_DELIVERY_RESTRICTIONS))
            .andExpect(jsonPath("$.specialInstructions").value(DEFAULT_SPECIAL_INSTRUCTIONS))
            .andExpect(jsonPath("$.blacklistedCategories").value(DEFAULT_BLACKLISTED_CATEGORIES))
            .andExpect(jsonPath("$.holidayDelivery").value(DEFAULT_HOLIDAY_DELIVERY.booleanValue()))
            .andExpect(jsonPath("$.weekendDelivery").value(DEFAULT_WEEKEND_DELIVERY.booleanValue()))
            .andExpect(jsonPath("$.deliveryTimeSlots").value(DEFAULT_DELIVERY_TIME_SLOTS))
            .andExpect(jsonPath("$.highRiskArea").value(DEFAULT_HIGH_RISK_AREA.booleanValue()))
            .andExpect(jsonPath("$.securityDeposit").value(sameNumber(DEFAULT_SECURITY_DEPOSIT)))
            .andExpect(jsonPath("$.verificationRequired").value(DEFAULT_VERIFICATION_REQUIRED.booleanValue()))
            .andExpect(jsonPath("$.averageDeliveryRating").value(DEFAULT_AVERAGE_DELIVERY_RATING.doubleValue()))
            .andExpect(jsonPath("$.deliveryAttempts").value(DEFAULT_DELIVERY_ATTEMPTS))
            .andExpect(jsonPath("$.successfulDeliveries").value(DEFAULT_SUCCESSFUL_DELIVERIES))
            .andExpect(jsonPath("$.rtoRate").value(DEFAULT_RTO_RATE.doubleValue()))
            .andExpect(jsonPath("$.customerComplaintRate").value(DEFAULT_CUSTOMER_COMPLAINT_RATE.doubleValue()))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.modifiedDate").value(DEFAULT_MODIFIED_DATE.toString()));
    }

    @Test
    @Transactional
    void getNonExistingPincode() throws Exception {
        // Get the pincode
        restPincodeMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingPincode() throws Exception {
        // Initialize the database
        pincodeRepository.saveAndFlush(pincode);

        int databaseSizeBeforeUpdate = pincodeRepository.findAll().size();
        pincodeSearchRepository.save(pincode);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pincodeSearchRepository.findAll());

        // Update the pincode
        Pincode updatedPincode = pincodeRepository.findById(pincode.getId()).get();
        // Disconnect from session so that the updates on updatedPincode are not directly saved in db
        em.detach(updatedPincode);
        updatedPincode
            .code(UPDATED_CODE)
            .area(UPDATED_AREA)
            .district(UPDATED_DISTRICT)
            .isActive(UPDATED_IS_ACTIVE)
            .deliveryAvailable(UPDATED_DELIVERY_AVAILABLE)
            .expressDeliveryAvailable(UPDATED_EXPRESS_DELIVERY_AVAILABLE)
            .sameDayDeliveryAvailable(UPDATED_SAME_DAY_DELIVERY_AVAILABLE)
            .codAvailable(UPDATED_COD_AVAILABLE)
            .standardDeliveryDays(UPDATED_STANDARD_DELIVERY_DAYS)
            .expressDeliveryDays(UPDATED_EXPRESS_DELIVERY_DAYS)
            .sameDayDeliveryCutoff(UPDATED_SAME_DAY_DELIVERY_CUTOFF)
            .isUrban(UPDATED_IS_URBAN)
            .serviceLevel(UPDATED_SERVICE_LEVEL)
            .lastMilePartner(UPDATED_LAST_MILE_PARTNER)
            .hubDistance(UPDATED_HUB_DISTANCE)
            .standardDeliveryCharge(UPDATED_STANDARD_DELIVERY_CHARGE)
            .expressDeliveryCharge(UPDATED_EXPRESS_DELIVERY_CHARGE)
            .sameDayDeliveryCharge(UPDATED_SAME_DAY_DELIVERY_CHARGE)
            .freeDeliveryThreshold(UPDATED_FREE_DELIVERY_THRESHOLD)
            .codCharge(UPDATED_COD_CHARGE)
            .latitude(UPDATED_LATITUDE)
            .longitude(UPDATED_LONGITUDE)
            .deliveryRestrictions(UPDATED_DELIVERY_RESTRICTIONS)
            .specialInstructions(UPDATED_SPECIAL_INSTRUCTIONS)
            .blacklistedCategories(UPDATED_BLACKLISTED_CATEGORIES)
            .holidayDelivery(UPDATED_HOLIDAY_DELIVERY)
            .weekendDelivery(UPDATED_WEEKEND_DELIVERY)
            .deliveryTimeSlots(UPDATED_DELIVERY_TIME_SLOTS)
            .highRiskArea(UPDATED_HIGH_RISK_AREA)
            .securityDeposit(UPDATED_SECURITY_DEPOSIT)
            .verificationRequired(UPDATED_VERIFICATION_REQUIRED)
            .averageDeliveryRating(UPDATED_AVERAGE_DELIVERY_RATING)
            .deliveryAttempts(UPDATED_DELIVERY_ATTEMPTS)
            .successfulDeliveries(UPDATED_SUCCESSFUL_DELIVERIES)
            .rtoRate(UPDATED_RTO_RATE)
            .customerComplaintRate(UPDATED_CUSTOMER_COMPLAINT_RATE)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        PincodeDTO pincodeDTO = pincodeMapper.toDto(updatedPincode);

        restPincodeMockMvc
            .perform(
                put(ENTITY_API_URL_ID, pincodeDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(pincodeDTO))
            )
            .andExpect(status().isOk());

        // Validate the Pincode in the database
        List<Pincode> pincodeList = pincodeRepository.findAll();
        assertThat(pincodeList).hasSize(databaseSizeBeforeUpdate);
        Pincode testPincode = pincodeList.get(pincodeList.size() - 1);
        assertThat(testPincode.getCode()).isEqualTo(UPDATED_CODE);
        assertThat(testPincode.getArea()).isEqualTo(UPDATED_AREA);
        assertThat(testPincode.getDistrict()).isEqualTo(UPDATED_DISTRICT);
        assertThat(testPincode.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testPincode.getDeliveryAvailable()).isEqualTo(UPDATED_DELIVERY_AVAILABLE);
        assertThat(testPincode.getExpressDeliveryAvailable()).isEqualTo(UPDATED_EXPRESS_DELIVERY_AVAILABLE);
        assertThat(testPincode.getSameDayDeliveryAvailable()).isEqualTo(UPDATED_SAME_DAY_DELIVERY_AVAILABLE);
        assertThat(testPincode.getCodAvailable()).isEqualTo(UPDATED_COD_AVAILABLE);
        assertThat(testPincode.getStandardDeliveryDays()).isEqualTo(UPDATED_STANDARD_DELIVERY_DAYS);
        assertThat(testPincode.getExpressDeliveryDays()).isEqualTo(UPDATED_EXPRESS_DELIVERY_DAYS);
        assertThat(testPincode.getSameDayDeliveryCutoff()).isEqualTo(UPDATED_SAME_DAY_DELIVERY_CUTOFF);
        assertThat(testPincode.getIsUrban()).isEqualTo(UPDATED_IS_URBAN);
        assertThat(testPincode.getServiceLevel()).isEqualTo(UPDATED_SERVICE_LEVEL);
        assertThat(testPincode.getLastMilePartner()).isEqualTo(UPDATED_LAST_MILE_PARTNER);
        assertThat(testPincode.getHubDistance()).isEqualTo(UPDATED_HUB_DISTANCE);
        assertThat(testPincode.getStandardDeliveryCharge()).isEqualByComparingTo(UPDATED_STANDARD_DELIVERY_CHARGE);
        assertThat(testPincode.getExpressDeliveryCharge()).isEqualByComparingTo(UPDATED_EXPRESS_DELIVERY_CHARGE);
        assertThat(testPincode.getSameDayDeliveryCharge()).isEqualByComparingTo(UPDATED_SAME_DAY_DELIVERY_CHARGE);
        assertThat(testPincode.getFreeDeliveryThreshold()).isEqualByComparingTo(UPDATED_FREE_DELIVERY_THRESHOLD);
        assertThat(testPincode.getCodCharge()).isEqualByComparingTo(UPDATED_COD_CHARGE);
        assertThat(testPincode.getLatitude()).isEqualTo(UPDATED_LATITUDE);
        assertThat(testPincode.getLongitude()).isEqualTo(UPDATED_LONGITUDE);
        assertThat(testPincode.getDeliveryRestrictions()).isEqualTo(UPDATED_DELIVERY_RESTRICTIONS);
        assertThat(testPincode.getSpecialInstructions()).isEqualTo(UPDATED_SPECIAL_INSTRUCTIONS);
        assertThat(testPincode.getBlacklistedCategories()).isEqualTo(UPDATED_BLACKLISTED_CATEGORIES);
        assertThat(testPincode.getHolidayDelivery()).isEqualTo(UPDATED_HOLIDAY_DELIVERY);
        assertThat(testPincode.getWeekendDelivery()).isEqualTo(UPDATED_WEEKEND_DELIVERY);
        assertThat(testPincode.getDeliveryTimeSlots()).isEqualTo(UPDATED_DELIVERY_TIME_SLOTS);
        assertThat(testPincode.getHighRiskArea()).isEqualTo(UPDATED_HIGH_RISK_AREA);
        assertThat(testPincode.getSecurityDeposit()).isEqualByComparingTo(UPDATED_SECURITY_DEPOSIT);
        assertThat(testPincode.getVerificationRequired()).isEqualTo(UPDATED_VERIFICATION_REQUIRED);
        assertThat(testPincode.getAverageDeliveryRating()).isEqualTo(UPDATED_AVERAGE_DELIVERY_RATING);
        assertThat(testPincode.getDeliveryAttempts()).isEqualTo(UPDATED_DELIVERY_ATTEMPTS);
        assertThat(testPincode.getSuccessfulDeliveries()).isEqualTo(UPDATED_SUCCESSFUL_DELIVERIES);
        assertThat(testPincode.getRtoRate()).isEqualTo(UPDATED_RTO_RATE);
        assertThat(testPincode.getCustomerComplaintRate()).isEqualTo(UPDATED_CUSTOMER_COMPLAINT_RATE);
        assertThat(testPincode.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testPincode.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<Pincode> pincodeSearchList = IterableUtils.toList(pincodeSearchRepository.findAll());
                Pincode testPincodeSearch = pincodeSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testPincodeSearch.getCode()).isEqualTo(UPDATED_CODE);
                assertThat(testPincodeSearch.getArea()).isEqualTo(UPDATED_AREA);
                assertThat(testPincodeSearch.getDistrict()).isEqualTo(UPDATED_DISTRICT);
                assertThat(testPincodeSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testPincodeSearch.getDeliveryAvailable()).isEqualTo(UPDATED_DELIVERY_AVAILABLE);
                assertThat(testPincodeSearch.getExpressDeliveryAvailable()).isEqualTo(UPDATED_EXPRESS_DELIVERY_AVAILABLE);
                assertThat(testPincodeSearch.getSameDayDeliveryAvailable()).isEqualTo(UPDATED_SAME_DAY_DELIVERY_AVAILABLE);
                assertThat(testPincodeSearch.getCodAvailable()).isEqualTo(UPDATED_COD_AVAILABLE);
                assertThat(testPincodeSearch.getStandardDeliveryDays()).isEqualTo(UPDATED_STANDARD_DELIVERY_DAYS);
                assertThat(testPincodeSearch.getExpressDeliveryDays()).isEqualTo(UPDATED_EXPRESS_DELIVERY_DAYS);
                assertThat(testPincodeSearch.getSameDayDeliveryCutoff()).isEqualTo(UPDATED_SAME_DAY_DELIVERY_CUTOFF);
                assertThat(testPincodeSearch.getIsUrban()).isEqualTo(UPDATED_IS_URBAN);
                assertThat(testPincodeSearch.getServiceLevel()).isEqualTo(UPDATED_SERVICE_LEVEL);
                assertThat(testPincodeSearch.getLastMilePartner()).isEqualTo(UPDATED_LAST_MILE_PARTNER);
                assertThat(testPincodeSearch.getHubDistance()).isEqualTo(UPDATED_HUB_DISTANCE);
                assertThat(testPincodeSearch.getStandardDeliveryCharge()).isEqualByComparingTo(UPDATED_STANDARD_DELIVERY_CHARGE);
                assertThat(testPincodeSearch.getExpressDeliveryCharge()).isEqualByComparingTo(UPDATED_EXPRESS_DELIVERY_CHARGE);
                assertThat(testPincodeSearch.getSameDayDeliveryCharge()).isEqualByComparingTo(UPDATED_SAME_DAY_DELIVERY_CHARGE);
                assertThat(testPincodeSearch.getFreeDeliveryThreshold()).isEqualByComparingTo(UPDATED_FREE_DELIVERY_THRESHOLD);
                assertThat(testPincodeSearch.getCodCharge()).isEqualByComparingTo(UPDATED_COD_CHARGE);
                assertThat(testPincodeSearch.getLatitude()).isEqualTo(UPDATED_LATITUDE);
                assertThat(testPincodeSearch.getLongitude()).isEqualTo(UPDATED_LONGITUDE);
                assertThat(testPincodeSearch.getDeliveryRestrictions()).isEqualTo(UPDATED_DELIVERY_RESTRICTIONS);
                assertThat(testPincodeSearch.getSpecialInstructions()).isEqualTo(UPDATED_SPECIAL_INSTRUCTIONS);
                assertThat(testPincodeSearch.getBlacklistedCategories()).isEqualTo(UPDATED_BLACKLISTED_CATEGORIES);
                assertThat(testPincodeSearch.getHolidayDelivery()).isEqualTo(UPDATED_HOLIDAY_DELIVERY);
                assertThat(testPincodeSearch.getWeekendDelivery()).isEqualTo(UPDATED_WEEKEND_DELIVERY);
                assertThat(testPincodeSearch.getDeliveryTimeSlots()).isEqualTo(UPDATED_DELIVERY_TIME_SLOTS);
                assertThat(testPincodeSearch.getHighRiskArea()).isEqualTo(UPDATED_HIGH_RISK_AREA);
                assertThat(testPincodeSearch.getSecurityDeposit()).isEqualByComparingTo(UPDATED_SECURITY_DEPOSIT);
                assertThat(testPincodeSearch.getVerificationRequired()).isEqualTo(UPDATED_VERIFICATION_REQUIRED);
                assertThat(testPincodeSearch.getAverageDeliveryRating()).isEqualTo(UPDATED_AVERAGE_DELIVERY_RATING);
                assertThat(testPincodeSearch.getDeliveryAttempts()).isEqualTo(UPDATED_DELIVERY_ATTEMPTS);
                assertThat(testPincodeSearch.getSuccessfulDeliveries()).isEqualTo(UPDATED_SUCCESSFUL_DELIVERIES);
                assertThat(testPincodeSearch.getRtoRate()).isEqualTo(UPDATED_RTO_RATE);
                assertThat(testPincodeSearch.getCustomerComplaintRate()).isEqualTo(UPDATED_CUSTOMER_COMPLAINT_RATE);
                assertThat(testPincodeSearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testPincodeSearch.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
            });
    }

    @Test
    @Transactional
    void putNonExistingPincode() throws Exception {
        int databaseSizeBeforeUpdate = pincodeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
        pincode.setId(count.incrementAndGet());

        // Create the Pincode
        PincodeDTO pincodeDTO = pincodeMapper.toDto(pincode);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPincodeMockMvc
            .perform(
                put(ENTITY_API_URL_ID, pincodeDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(pincodeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Pincode in the database
        List<Pincode> pincodeList = pincodeRepository.findAll();
        assertThat(pincodeList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchPincode() throws Exception {
        int databaseSizeBeforeUpdate = pincodeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
        pincode.setId(count.incrementAndGet());

        // Create the Pincode
        PincodeDTO pincodeDTO = pincodeMapper.toDto(pincode);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPincodeMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(pincodeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Pincode in the database
        List<Pincode> pincodeList = pincodeRepository.findAll();
        assertThat(pincodeList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamPincode() throws Exception {
        int databaseSizeBeforeUpdate = pincodeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
        pincode.setId(count.incrementAndGet());

        // Create the Pincode
        PincodeDTO pincodeDTO = pincodeMapper.toDto(pincode);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPincodeMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(pincodeDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Pincode in the database
        List<Pincode> pincodeList = pincodeRepository.findAll();
        assertThat(pincodeList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdatePincodeWithPatch() throws Exception {
        // Initialize the database
        pincodeRepository.saveAndFlush(pincode);

        int databaseSizeBeforeUpdate = pincodeRepository.findAll().size();

        // Update the pincode using partial update
        Pincode partialUpdatedPincode = new Pincode();
        partialUpdatedPincode.setId(pincode.getId());

        partialUpdatedPincode
            .area(UPDATED_AREA)
            .district(UPDATED_DISTRICT)
            .deliveryAvailable(UPDATED_DELIVERY_AVAILABLE)
            .standardDeliveryDays(UPDATED_STANDARD_DELIVERY_DAYS)
            .serviceLevel(UPDATED_SERVICE_LEVEL)
            .lastMilePartner(UPDATED_LAST_MILE_PARTNER)
            .standardDeliveryCharge(UPDATED_STANDARD_DELIVERY_CHARGE)
            .codCharge(UPDATED_COD_CHARGE)
            .latitude(UPDATED_LATITUDE)
            .longitude(UPDATED_LONGITUDE)
            .deliveryTimeSlots(UPDATED_DELIVERY_TIME_SLOTS)
            .securityDeposit(UPDATED_SECURITY_DEPOSIT)
            .verificationRequired(UPDATED_VERIFICATION_REQUIRED)
            .averageDeliveryRating(UPDATED_AVERAGE_DELIVERY_RATING)
            .deliveryAttempts(UPDATED_DELIVERY_ATTEMPTS)
            .rtoRate(UPDATED_RTO_RATE)
            .customerComplaintRate(UPDATED_CUSTOMER_COMPLAINT_RATE)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restPincodeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPincode.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedPincode))
            )
            .andExpect(status().isOk());

        // Validate the Pincode in the database
        List<Pincode> pincodeList = pincodeRepository.findAll();
        assertThat(pincodeList).hasSize(databaseSizeBeforeUpdate);
        Pincode testPincode = pincodeList.get(pincodeList.size() - 1);
        assertThat(testPincode.getCode()).isEqualTo(DEFAULT_CODE);
        assertThat(testPincode.getArea()).isEqualTo(UPDATED_AREA);
        assertThat(testPincode.getDistrict()).isEqualTo(UPDATED_DISTRICT);
        assertThat(testPincode.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testPincode.getDeliveryAvailable()).isEqualTo(UPDATED_DELIVERY_AVAILABLE);
        assertThat(testPincode.getExpressDeliveryAvailable()).isEqualTo(DEFAULT_EXPRESS_DELIVERY_AVAILABLE);
        assertThat(testPincode.getSameDayDeliveryAvailable()).isEqualTo(DEFAULT_SAME_DAY_DELIVERY_AVAILABLE);
        assertThat(testPincode.getCodAvailable()).isEqualTo(DEFAULT_COD_AVAILABLE);
        assertThat(testPincode.getStandardDeliveryDays()).isEqualTo(UPDATED_STANDARD_DELIVERY_DAYS);
        assertThat(testPincode.getExpressDeliveryDays()).isEqualTo(DEFAULT_EXPRESS_DELIVERY_DAYS);
        assertThat(testPincode.getSameDayDeliveryCutoff()).isEqualTo(DEFAULT_SAME_DAY_DELIVERY_CUTOFF);
        assertThat(testPincode.getIsUrban()).isEqualTo(DEFAULT_IS_URBAN);
        assertThat(testPincode.getServiceLevel()).isEqualTo(UPDATED_SERVICE_LEVEL);
        assertThat(testPincode.getLastMilePartner()).isEqualTo(UPDATED_LAST_MILE_PARTNER);
        assertThat(testPincode.getHubDistance()).isEqualTo(DEFAULT_HUB_DISTANCE);
        assertThat(testPincode.getStandardDeliveryCharge()).isEqualByComparingTo(UPDATED_STANDARD_DELIVERY_CHARGE);
        assertThat(testPincode.getExpressDeliveryCharge()).isEqualByComparingTo(DEFAULT_EXPRESS_DELIVERY_CHARGE);
        assertThat(testPincode.getSameDayDeliveryCharge()).isEqualByComparingTo(DEFAULT_SAME_DAY_DELIVERY_CHARGE);
        assertThat(testPincode.getFreeDeliveryThreshold()).isEqualByComparingTo(DEFAULT_FREE_DELIVERY_THRESHOLD);
        assertThat(testPincode.getCodCharge()).isEqualByComparingTo(UPDATED_COD_CHARGE);
        assertThat(testPincode.getLatitude()).isEqualTo(UPDATED_LATITUDE);
        assertThat(testPincode.getLongitude()).isEqualTo(UPDATED_LONGITUDE);
        assertThat(testPincode.getDeliveryRestrictions()).isEqualTo(DEFAULT_DELIVERY_RESTRICTIONS);
        assertThat(testPincode.getSpecialInstructions()).isEqualTo(DEFAULT_SPECIAL_INSTRUCTIONS);
        assertThat(testPincode.getBlacklistedCategories()).isEqualTo(DEFAULT_BLACKLISTED_CATEGORIES);
        assertThat(testPincode.getHolidayDelivery()).isEqualTo(DEFAULT_HOLIDAY_DELIVERY);
        assertThat(testPincode.getWeekendDelivery()).isEqualTo(DEFAULT_WEEKEND_DELIVERY);
        assertThat(testPincode.getDeliveryTimeSlots()).isEqualTo(UPDATED_DELIVERY_TIME_SLOTS);
        assertThat(testPincode.getHighRiskArea()).isEqualTo(DEFAULT_HIGH_RISK_AREA);
        assertThat(testPincode.getSecurityDeposit()).isEqualByComparingTo(UPDATED_SECURITY_DEPOSIT);
        assertThat(testPincode.getVerificationRequired()).isEqualTo(UPDATED_VERIFICATION_REQUIRED);
        assertThat(testPincode.getAverageDeliveryRating()).isEqualTo(UPDATED_AVERAGE_DELIVERY_RATING);
        assertThat(testPincode.getDeliveryAttempts()).isEqualTo(UPDATED_DELIVERY_ATTEMPTS);
        assertThat(testPincode.getSuccessfulDeliveries()).isEqualTo(DEFAULT_SUCCESSFUL_DELIVERIES);
        assertThat(testPincode.getRtoRate()).isEqualTo(UPDATED_RTO_RATE);
        assertThat(testPincode.getCustomerComplaintRate()).isEqualTo(UPDATED_CUSTOMER_COMPLAINT_RATE);
        assertThat(testPincode.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testPincode.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void fullUpdatePincodeWithPatch() throws Exception {
        // Initialize the database
        pincodeRepository.saveAndFlush(pincode);

        int databaseSizeBeforeUpdate = pincodeRepository.findAll().size();

        // Update the pincode using partial update
        Pincode partialUpdatedPincode = new Pincode();
        partialUpdatedPincode.setId(pincode.getId());

        partialUpdatedPincode
            .code(UPDATED_CODE)
            .area(UPDATED_AREA)
            .district(UPDATED_DISTRICT)
            .isActive(UPDATED_IS_ACTIVE)
            .deliveryAvailable(UPDATED_DELIVERY_AVAILABLE)
            .expressDeliveryAvailable(UPDATED_EXPRESS_DELIVERY_AVAILABLE)
            .sameDayDeliveryAvailable(UPDATED_SAME_DAY_DELIVERY_AVAILABLE)
            .codAvailable(UPDATED_COD_AVAILABLE)
            .standardDeliveryDays(UPDATED_STANDARD_DELIVERY_DAYS)
            .expressDeliveryDays(UPDATED_EXPRESS_DELIVERY_DAYS)
            .sameDayDeliveryCutoff(UPDATED_SAME_DAY_DELIVERY_CUTOFF)
            .isUrban(UPDATED_IS_URBAN)
            .serviceLevel(UPDATED_SERVICE_LEVEL)
            .lastMilePartner(UPDATED_LAST_MILE_PARTNER)
            .hubDistance(UPDATED_HUB_DISTANCE)
            .standardDeliveryCharge(UPDATED_STANDARD_DELIVERY_CHARGE)
            .expressDeliveryCharge(UPDATED_EXPRESS_DELIVERY_CHARGE)
            .sameDayDeliveryCharge(UPDATED_SAME_DAY_DELIVERY_CHARGE)
            .freeDeliveryThreshold(UPDATED_FREE_DELIVERY_THRESHOLD)
            .codCharge(UPDATED_COD_CHARGE)
            .latitude(UPDATED_LATITUDE)
            .longitude(UPDATED_LONGITUDE)
            .deliveryRestrictions(UPDATED_DELIVERY_RESTRICTIONS)
            .specialInstructions(UPDATED_SPECIAL_INSTRUCTIONS)
            .blacklistedCategories(UPDATED_BLACKLISTED_CATEGORIES)
            .holidayDelivery(UPDATED_HOLIDAY_DELIVERY)
            .weekendDelivery(UPDATED_WEEKEND_DELIVERY)
            .deliveryTimeSlots(UPDATED_DELIVERY_TIME_SLOTS)
            .highRiskArea(UPDATED_HIGH_RISK_AREA)
            .securityDeposit(UPDATED_SECURITY_DEPOSIT)
            .verificationRequired(UPDATED_VERIFICATION_REQUIRED)
            .averageDeliveryRating(UPDATED_AVERAGE_DELIVERY_RATING)
            .deliveryAttempts(UPDATED_DELIVERY_ATTEMPTS)
            .successfulDeliveries(UPDATED_SUCCESSFUL_DELIVERIES)
            .rtoRate(UPDATED_RTO_RATE)
            .customerComplaintRate(UPDATED_CUSTOMER_COMPLAINT_RATE)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restPincodeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPincode.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedPincode))
            )
            .andExpect(status().isOk());

        // Validate the Pincode in the database
        List<Pincode> pincodeList = pincodeRepository.findAll();
        assertThat(pincodeList).hasSize(databaseSizeBeforeUpdate);
        Pincode testPincode = pincodeList.get(pincodeList.size() - 1);
        assertThat(testPincode.getCode()).isEqualTo(UPDATED_CODE);
        assertThat(testPincode.getArea()).isEqualTo(UPDATED_AREA);
        assertThat(testPincode.getDistrict()).isEqualTo(UPDATED_DISTRICT);
        assertThat(testPincode.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testPincode.getDeliveryAvailable()).isEqualTo(UPDATED_DELIVERY_AVAILABLE);
        assertThat(testPincode.getExpressDeliveryAvailable()).isEqualTo(UPDATED_EXPRESS_DELIVERY_AVAILABLE);
        assertThat(testPincode.getSameDayDeliveryAvailable()).isEqualTo(UPDATED_SAME_DAY_DELIVERY_AVAILABLE);
        assertThat(testPincode.getCodAvailable()).isEqualTo(UPDATED_COD_AVAILABLE);
        assertThat(testPincode.getStandardDeliveryDays()).isEqualTo(UPDATED_STANDARD_DELIVERY_DAYS);
        assertThat(testPincode.getExpressDeliveryDays()).isEqualTo(UPDATED_EXPRESS_DELIVERY_DAYS);
        assertThat(testPincode.getSameDayDeliveryCutoff()).isEqualTo(UPDATED_SAME_DAY_DELIVERY_CUTOFF);
        assertThat(testPincode.getIsUrban()).isEqualTo(UPDATED_IS_URBAN);
        assertThat(testPincode.getServiceLevel()).isEqualTo(UPDATED_SERVICE_LEVEL);
        assertThat(testPincode.getLastMilePartner()).isEqualTo(UPDATED_LAST_MILE_PARTNER);
        assertThat(testPincode.getHubDistance()).isEqualTo(UPDATED_HUB_DISTANCE);
        assertThat(testPincode.getStandardDeliveryCharge()).isEqualByComparingTo(UPDATED_STANDARD_DELIVERY_CHARGE);
        assertThat(testPincode.getExpressDeliveryCharge()).isEqualByComparingTo(UPDATED_EXPRESS_DELIVERY_CHARGE);
        assertThat(testPincode.getSameDayDeliveryCharge()).isEqualByComparingTo(UPDATED_SAME_DAY_DELIVERY_CHARGE);
        assertThat(testPincode.getFreeDeliveryThreshold()).isEqualByComparingTo(UPDATED_FREE_DELIVERY_THRESHOLD);
        assertThat(testPincode.getCodCharge()).isEqualByComparingTo(UPDATED_COD_CHARGE);
        assertThat(testPincode.getLatitude()).isEqualTo(UPDATED_LATITUDE);
        assertThat(testPincode.getLongitude()).isEqualTo(UPDATED_LONGITUDE);
        assertThat(testPincode.getDeliveryRestrictions()).isEqualTo(UPDATED_DELIVERY_RESTRICTIONS);
        assertThat(testPincode.getSpecialInstructions()).isEqualTo(UPDATED_SPECIAL_INSTRUCTIONS);
        assertThat(testPincode.getBlacklistedCategories()).isEqualTo(UPDATED_BLACKLISTED_CATEGORIES);
        assertThat(testPincode.getHolidayDelivery()).isEqualTo(UPDATED_HOLIDAY_DELIVERY);
        assertThat(testPincode.getWeekendDelivery()).isEqualTo(UPDATED_WEEKEND_DELIVERY);
        assertThat(testPincode.getDeliveryTimeSlots()).isEqualTo(UPDATED_DELIVERY_TIME_SLOTS);
        assertThat(testPincode.getHighRiskArea()).isEqualTo(UPDATED_HIGH_RISK_AREA);
        assertThat(testPincode.getSecurityDeposit()).isEqualByComparingTo(UPDATED_SECURITY_DEPOSIT);
        assertThat(testPincode.getVerificationRequired()).isEqualTo(UPDATED_VERIFICATION_REQUIRED);
        assertThat(testPincode.getAverageDeliveryRating()).isEqualTo(UPDATED_AVERAGE_DELIVERY_RATING);
        assertThat(testPincode.getDeliveryAttempts()).isEqualTo(UPDATED_DELIVERY_ATTEMPTS);
        assertThat(testPincode.getSuccessfulDeliveries()).isEqualTo(UPDATED_SUCCESSFUL_DELIVERIES);
        assertThat(testPincode.getRtoRate()).isEqualTo(UPDATED_RTO_RATE);
        assertThat(testPincode.getCustomerComplaintRate()).isEqualTo(UPDATED_CUSTOMER_COMPLAINT_RATE);
        assertThat(testPincode.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testPincode.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void patchNonExistingPincode() throws Exception {
        int databaseSizeBeforeUpdate = pincodeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
        pincode.setId(count.incrementAndGet());

        // Create the Pincode
        PincodeDTO pincodeDTO = pincodeMapper.toDto(pincode);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPincodeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, pincodeDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(pincodeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Pincode in the database
        List<Pincode> pincodeList = pincodeRepository.findAll();
        assertThat(pincodeList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchPincode() throws Exception {
        int databaseSizeBeforeUpdate = pincodeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
        pincode.setId(count.incrementAndGet());

        // Create the Pincode
        PincodeDTO pincodeDTO = pincodeMapper.toDto(pincode);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPincodeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(pincodeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Pincode in the database
        List<Pincode> pincodeList = pincodeRepository.findAll();
        assertThat(pincodeList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamPincode() throws Exception {
        int databaseSizeBeforeUpdate = pincodeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
        pincode.setId(count.incrementAndGet());

        // Create the Pincode
        PincodeDTO pincodeDTO = pincodeMapper.toDto(pincode);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPincodeMockMvc
            .perform(
                patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(TestUtil.convertObjectToJsonBytes(pincodeDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the Pincode in the database
        List<Pincode> pincodeList = pincodeRepository.findAll();
        assertThat(pincodeList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deletePincode() throws Exception {
        // Initialize the database
        pincodeRepository.saveAndFlush(pincode);
        pincodeRepository.save(pincode);
        pincodeSearchRepository.save(pincode);

        int databaseSizeBeforeDelete = pincodeRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the pincode
        restPincodeMockMvc
            .perform(delete(ENTITY_API_URL_ID, pincode.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<Pincode> pincodeList = pincodeRepository.findAll();
        assertThat(pincodeList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pincodeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchPincode() throws Exception {
        // Initialize the database
        pincode = pincodeRepository.saveAndFlush(pincode);
        pincodeSearchRepository.save(pincode);

        // Search the pincode
        restPincodeMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + pincode.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(pincode.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].area").value(hasItem(DEFAULT_AREA)))
            .andExpect(jsonPath("$.[*].district").value(hasItem(DEFAULT_DISTRICT)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].deliveryAvailable").value(hasItem(DEFAULT_DELIVERY_AVAILABLE.booleanValue())))
            .andExpect(jsonPath("$.[*].expressDeliveryAvailable").value(hasItem(DEFAULT_EXPRESS_DELIVERY_AVAILABLE.booleanValue())))
            .andExpect(jsonPath("$.[*].sameDayDeliveryAvailable").value(hasItem(DEFAULT_SAME_DAY_DELIVERY_AVAILABLE.booleanValue())))
            .andExpect(jsonPath("$.[*].codAvailable").value(hasItem(DEFAULT_COD_AVAILABLE.booleanValue())))
            .andExpect(jsonPath("$.[*].standardDeliveryDays").value(hasItem(DEFAULT_STANDARD_DELIVERY_DAYS)))
            .andExpect(jsonPath("$.[*].expressDeliveryDays").value(hasItem(DEFAULT_EXPRESS_DELIVERY_DAYS)))
            .andExpect(jsonPath("$.[*].sameDayDeliveryCutoff").value(hasItem(DEFAULT_SAME_DAY_DELIVERY_CUTOFF)))
            .andExpect(jsonPath("$.[*].isUrban").value(hasItem(DEFAULT_IS_URBAN.booleanValue())))
            .andExpect(jsonPath("$.[*].serviceLevel").value(hasItem(DEFAULT_SERVICE_LEVEL.toString())))
            .andExpect(jsonPath("$.[*].lastMilePartner").value(hasItem(DEFAULT_LAST_MILE_PARTNER)))
            .andExpect(jsonPath("$.[*].hubDistance").value(hasItem(DEFAULT_HUB_DISTANCE.doubleValue())))
            .andExpect(jsonPath("$.[*].standardDeliveryCharge").value(hasItem(sameNumber(DEFAULT_STANDARD_DELIVERY_CHARGE))))
            .andExpect(jsonPath("$.[*].expressDeliveryCharge").value(hasItem(sameNumber(DEFAULT_EXPRESS_DELIVERY_CHARGE))))
            .andExpect(jsonPath("$.[*].sameDayDeliveryCharge").value(hasItem(sameNumber(DEFAULT_SAME_DAY_DELIVERY_CHARGE))))
            .andExpect(jsonPath("$.[*].freeDeliveryThreshold").value(hasItem(sameNumber(DEFAULT_FREE_DELIVERY_THRESHOLD))))
            .andExpect(jsonPath("$.[*].codCharge").value(hasItem(sameNumber(DEFAULT_COD_CHARGE))))
            .andExpect(jsonPath("$.[*].latitude").value(hasItem(DEFAULT_LATITUDE.doubleValue())))
            .andExpect(jsonPath("$.[*].longitude").value(hasItem(DEFAULT_LONGITUDE.doubleValue())))
            .andExpect(jsonPath("$.[*].deliveryRestrictions").value(hasItem(DEFAULT_DELIVERY_RESTRICTIONS)))
            .andExpect(jsonPath("$.[*].specialInstructions").value(hasItem(DEFAULT_SPECIAL_INSTRUCTIONS)))
            .andExpect(jsonPath("$.[*].blacklistedCategories").value(hasItem(DEFAULT_BLACKLISTED_CATEGORIES)))
            .andExpect(jsonPath("$.[*].holidayDelivery").value(hasItem(DEFAULT_HOLIDAY_DELIVERY.booleanValue())))
            .andExpect(jsonPath("$.[*].weekendDelivery").value(hasItem(DEFAULT_WEEKEND_DELIVERY.booleanValue())))
            .andExpect(jsonPath("$.[*].deliveryTimeSlots").value(hasItem(DEFAULT_DELIVERY_TIME_SLOTS)))
            .andExpect(jsonPath("$.[*].highRiskArea").value(hasItem(DEFAULT_HIGH_RISK_AREA.booleanValue())))
            .andExpect(jsonPath("$.[*].securityDeposit").value(hasItem(sameNumber(DEFAULT_SECURITY_DEPOSIT))))
            .andExpect(jsonPath("$.[*].verificationRequired").value(hasItem(DEFAULT_VERIFICATION_REQUIRED.booleanValue())))
            .andExpect(jsonPath("$.[*].averageDeliveryRating").value(hasItem(DEFAULT_AVERAGE_DELIVERY_RATING.doubleValue())))
            .andExpect(jsonPath("$.[*].deliveryAttempts").value(hasItem(DEFAULT_DELIVERY_ATTEMPTS)))
            .andExpect(jsonPath("$.[*].successfulDeliveries").value(hasItem(DEFAULT_SUCCESSFUL_DELIVERIES)))
            .andExpect(jsonPath("$.[*].rtoRate").value(hasItem(DEFAULT_RTO_RATE.doubleValue())))
            .andExpect(jsonPath("$.[*].customerComplaintRate").value(hasItem(DEFAULT_CUSTOMER_COMPLAINT_RATE.doubleValue())))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }
}
