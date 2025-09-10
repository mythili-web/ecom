package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.Country;
import com.ecom.domain.User;
import com.ecom.domain.enumeration.AuthMethod;
import com.ecom.domain.enumeration.AuthMethod;
import com.ecom.repository.CountryRepository;
import com.ecom.repository.search.CountrySearchRepository;
import com.ecom.service.dto.CountryDTO;
import com.ecom.service.mapper.CountryMapper;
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
 * Integration tests for the {@link CountryResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class CountryResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_CODE = "AAA";
    private static final String UPDATED_CODE = "BBB";

    private static final String DEFAULT_PHONE_CODE = "AAAAA";
    private static final String UPDATED_PHONE_CODE = "BBBBB";

    private static final String DEFAULT_CURRENCY = "AAA";
    private static final String UPDATED_CURRENCY = "BBB";

    private static final String DEFAULT_TIMEZONE = "AAAAAAAAAA";
    private static final String UPDATED_TIMEZONE = "BBBBBBBBBB";

    private static final String DEFAULT_DATE_FORMAT = "AAAAAAAAAA";
    private static final String UPDATED_DATE_FORMAT = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final String DEFAULT_SUPPORTED_PAYMENT_GATEWAYS = "AAAAAAAAAA";
    private static final String UPDATED_SUPPORTED_PAYMENT_GATEWAYS = "BBBBBBBBBB";

    private static final String DEFAULT_SUPPORTED_LANGUAGES = "AAAAAAAAAA";
    private static final String UPDATED_SUPPORTED_LANGUAGES = "BBBBBBBBBB";

    private static final Double DEFAULT_TAX_RATE = 1D;
    private static final Double UPDATED_TAX_RATE = 2D;

    private static final AuthMethod DEFAULT_PRIMARY_AUTH_METHOD = AuthMethod.EMAIL;
    private static final AuthMethod UPDATED_PRIMARY_AUTH_METHOD = AuthMethod.PHONE;

    private static final AuthMethod DEFAULT_SECONDARY_AUTH_METHOD = AuthMethod.EMAIL;
    private static final AuthMethod UPDATED_SECONDARY_AUTH_METHOD = AuthMethod.PHONE;

    private static final String DEFAULT_PHONE_NUMBER_FORMAT = "AAAAAAAAAA";
    private static final String UPDATED_PHONE_NUMBER_FORMAT = "BBBBBBBBBB";

    private static final Boolean DEFAULT_REQUIRE_PHONE_VERIFICATION = false;
    private static final Boolean UPDATED_REQUIRE_PHONE_VERIFICATION = true;

    private static final Boolean DEFAULT_REQUIRE_EMAIL_VERIFICATION = false;
    private static final Boolean UPDATED_REQUIRE_EMAIL_VERIFICATION = true;

    private static final Boolean DEFAULT_ALLOW_SOCIAL_LOGIN = false;
    private static final Boolean UPDATED_ALLOW_SOCIAL_LOGIN = true;

    private static final String DEFAULT_SUPPORTED_SOCIAL_PROVIDERS = "AAAAAAAAAA";
    private static final String UPDATED_SUPPORTED_SOCIAL_PROVIDERS = "BBBBBBBBBB";

    private static final Integer DEFAULT_OTP_LENGTH = 4;
    private static final Integer UPDATED_OTP_LENGTH = 5;

    private static final Integer DEFAULT_OTP_EXPIRY_MINUTES = 1;
    private static final Integer UPDATED_OTP_EXPIRY_MINUTES = 2;

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_MODIFIED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_MODIFIED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/countries";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/countries";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private CountryRepository countryRepository;

    @Autowired
    private CountryMapper countryMapper;

    @Autowired
    private CountrySearchRepository countrySearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restCountryMockMvc;

    private Country country;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Country createEntity(EntityManager em) {
        Country country = new Country()
            .name(DEFAULT_NAME)
            .code(DEFAULT_CODE)
            .phoneCode(DEFAULT_PHONE_CODE)
            .currency(DEFAULT_CURRENCY)
            .timezone(DEFAULT_TIMEZONE)
            .dateFormat(DEFAULT_DATE_FORMAT)
            .isActive(DEFAULT_IS_ACTIVE)
            .supportedPaymentGateways(DEFAULT_SUPPORTED_PAYMENT_GATEWAYS)
            .supportedLanguages(DEFAULT_SUPPORTED_LANGUAGES)
            .taxRate(DEFAULT_TAX_RATE)
            .primaryAuthMethod(DEFAULT_PRIMARY_AUTH_METHOD)
            .secondaryAuthMethod(DEFAULT_SECONDARY_AUTH_METHOD)
            .phoneNumberFormat(DEFAULT_PHONE_NUMBER_FORMAT)
            .requirePhoneVerification(DEFAULT_REQUIRE_PHONE_VERIFICATION)
            .requireEmailVerification(DEFAULT_REQUIRE_EMAIL_VERIFICATION)
            .allowSocialLogin(DEFAULT_ALLOW_SOCIAL_LOGIN)
            .supportedSocialProviders(DEFAULT_SUPPORTED_SOCIAL_PROVIDERS)
            .otpLength(DEFAULT_OTP_LENGTH)
            .otpExpiryMinutes(DEFAULT_OTP_EXPIRY_MINUTES)
            .createdDate(DEFAULT_CREATED_DATE)
            .modifiedDate(DEFAULT_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        country.setCreatedBy(user);
        return country;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Country createUpdatedEntity(EntityManager em) {
        Country country = new Country()
            .name(UPDATED_NAME)
            .code(UPDATED_CODE)
            .phoneCode(UPDATED_PHONE_CODE)
            .currency(UPDATED_CURRENCY)
            .timezone(UPDATED_TIMEZONE)
            .dateFormat(UPDATED_DATE_FORMAT)
            .isActive(UPDATED_IS_ACTIVE)
            .supportedPaymentGateways(UPDATED_SUPPORTED_PAYMENT_GATEWAYS)
            .supportedLanguages(UPDATED_SUPPORTED_LANGUAGES)
            .taxRate(UPDATED_TAX_RATE)
            .primaryAuthMethod(UPDATED_PRIMARY_AUTH_METHOD)
            .secondaryAuthMethod(UPDATED_SECONDARY_AUTH_METHOD)
            .phoneNumberFormat(UPDATED_PHONE_NUMBER_FORMAT)
            .requirePhoneVerification(UPDATED_REQUIRE_PHONE_VERIFICATION)
            .requireEmailVerification(UPDATED_REQUIRE_EMAIL_VERIFICATION)
            .allowSocialLogin(UPDATED_ALLOW_SOCIAL_LOGIN)
            .supportedSocialProviders(UPDATED_SUPPORTED_SOCIAL_PROVIDERS)
            .otpLength(UPDATED_OTP_LENGTH)
            .otpExpiryMinutes(UPDATED_OTP_EXPIRY_MINUTES)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        country.setCreatedBy(user);
        return country;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        countrySearchRepository.deleteAll();
        assertThat(countrySearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        country = createEntity(em);
    }

    @Test
    @Transactional
    void createCountry() throws Exception {
        int databaseSizeBeforeCreate = countryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(countrySearchRepository.findAll());
        // Create the Country
        CountryDTO countryDTO = countryMapper.toDto(country);
        restCountryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(countryDTO)))
            .andExpect(status().isCreated());

        // Validate the Country in the database
        List<Country> countryList = countryRepository.findAll();
        assertThat(countryList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(countrySearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        Country testCountry = countryList.get(countryList.size() - 1);
        assertThat(testCountry.getName()).isEqualTo(DEFAULT_NAME);
        assertThat(testCountry.getCode()).isEqualTo(DEFAULT_CODE);
        assertThat(testCountry.getPhoneCode()).isEqualTo(DEFAULT_PHONE_CODE);
        assertThat(testCountry.getCurrency()).isEqualTo(DEFAULT_CURRENCY);
        assertThat(testCountry.getTimezone()).isEqualTo(DEFAULT_TIMEZONE);
        assertThat(testCountry.getDateFormat()).isEqualTo(DEFAULT_DATE_FORMAT);
        assertThat(testCountry.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testCountry.getSupportedPaymentGateways()).isEqualTo(DEFAULT_SUPPORTED_PAYMENT_GATEWAYS);
        assertThat(testCountry.getSupportedLanguages()).isEqualTo(DEFAULT_SUPPORTED_LANGUAGES);
        assertThat(testCountry.getTaxRate()).isEqualTo(DEFAULT_TAX_RATE);
        assertThat(testCountry.getPrimaryAuthMethod()).isEqualTo(DEFAULT_PRIMARY_AUTH_METHOD);
        assertThat(testCountry.getSecondaryAuthMethod()).isEqualTo(DEFAULT_SECONDARY_AUTH_METHOD);
        assertThat(testCountry.getPhoneNumberFormat()).isEqualTo(DEFAULT_PHONE_NUMBER_FORMAT);
        assertThat(testCountry.getRequirePhoneVerification()).isEqualTo(DEFAULT_REQUIRE_PHONE_VERIFICATION);
        assertThat(testCountry.getRequireEmailVerification()).isEqualTo(DEFAULT_REQUIRE_EMAIL_VERIFICATION);
        assertThat(testCountry.getAllowSocialLogin()).isEqualTo(DEFAULT_ALLOW_SOCIAL_LOGIN);
        assertThat(testCountry.getSupportedSocialProviders()).isEqualTo(DEFAULT_SUPPORTED_SOCIAL_PROVIDERS);
        assertThat(testCountry.getOtpLength()).isEqualTo(DEFAULT_OTP_LENGTH);
        assertThat(testCountry.getOtpExpiryMinutes()).isEqualTo(DEFAULT_OTP_EXPIRY_MINUTES);
        assertThat(testCountry.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testCountry.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void createCountryWithExistingId() throws Exception {
        // Create the Country with an existing ID
        country.setId(1L);
        CountryDTO countryDTO = countryMapper.toDto(country);

        int databaseSizeBeforeCreate = countryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(countrySearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restCountryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(countryDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Country in the database
        List<Country> countryList = countryRepository.findAll();
        assertThat(countryList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(countrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        int databaseSizeBeforeTest = countryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(countrySearchRepository.findAll());
        // set the field null
        country.setName(null);

        // Create the Country, which fails.
        CountryDTO countryDTO = countryMapper.toDto(country);

        restCountryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(countryDTO)))
            .andExpect(status().isBadRequest());

        List<Country> countryList = countryRepository.findAll();
        assertThat(countryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(countrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCodeIsRequired() throws Exception {
        int databaseSizeBeforeTest = countryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(countrySearchRepository.findAll());
        // set the field null
        country.setCode(null);

        // Create the Country, which fails.
        CountryDTO countryDTO = countryMapper.toDto(country);

        restCountryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(countryDTO)))
            .andExpect(status().isBadRequest());

        List<Country> countryList = countryRepository.findAll();
        assertThat(countryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(countrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkPhoneCodeIsRequired() throws Exception {
        int databaseSizeBeforeTest = countryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(countrySearchRepository.findAll());
        // set the field null
        country.setPhoneCode(null);

        // Create the Country, which fails.
        CountryDTO countryDTO = countryMapper.toDto(country);

        restCountryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(countryDTO)))
            .andExpect(status().isBadRequest());

        List<Country> countryList = countryRepository.findAll();
        assertThat(countryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(countrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCurrencyIsRequired() throws Exception {
        int databaseSizeBeforeTest = countryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(countrySearchRepository.findAll());
        // set the field null
        country.setCurrency(null);

        // Create the Country, which fails.
        CountryDTO countryDTO = countryMapper.toDto(country);

        restCountryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(countryDTO)))
            .andExpect(status().isBadRequest());

        List<Country> countryList = countryRepository.findAll();
        assertThat(countryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(countrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkTimezoneIsRequired() throws Exception {
        int databaseSizeBeforeTest = countryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(countrySearchRepository.findAll());
        // set the field null
        country.setTimezone(null);

        // Create the Country, which fails.
        CountryDTO countryDTO = countryMapper.toDto(country);

        restCountryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(countryDTO)))
            .andExpect(status().isBadRequest());

        List<Country> countryList = countryRepository.findAll();
        assertThat(countryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(countrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDateFormatIsRequired() throws Exception {
        int databaseSizeBeforeTest = countryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(countrySearchRepository.findAll());
        // set the field null
        country.setDateFormat(null);

        // Create the Country, which fails.
        CountryDTO countryDTO = countryMapper.toDto(country);

        restCountryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(countryDTO)))
            .andExpect(status().isBadRequest());

        List<Country> countryList = countryRepository.findAll();
        assertThat(countryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(countrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = countryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(countrySearchRepository.findAll());
        // set the field null
        country.setIsActive(null);

        // Create the Country, which fails.
        CountryDTO countryDTO = countryMapper.toDto(country);

        restCountryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(countryDTO)))
            .andExpect(status().isBadRequest());

        List<Country> countryList = countryRepository.findAll();
        assertThat(countryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(countrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkPrimaryAuthMethodIsRequired() throws Exception {
        int databaseSizeBeforeTest = countryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(countrySearchRepository.findAll());
        // set the field null
        country.setPrimaryAuthMethod(null);

        // Create the Country, which fails.
        CountryDTO countryDTO = countryMapper.toDto(country);

        restCountryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(countryDTO)))
            .andExpect(status().isBadRequest());

        List<Country> countryList = countryRepository.findAll();
        assertThat(countryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(countrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkRequirePhoneVerificationIsRequired() throws Exception {
        int databaseSizeBeforeTest = countryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(countrySearchRepository.findAll());
        // set the field null
        country.setRequirePhoneVerification(null);

        // Create the Country, which fails.
        CountryDTO countryDTO = countryMapper.toDto(country);

        restCountryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(countryDTO)))
            .andExpect(status().isBadRequest());

        List<Country> countryList = countryRepository.findAll();
        assertThat(countryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(countrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkRequireEmailVerificationIsRequired() throws Exception {
        int databaseSizeBeforeTest = countryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(countrySearchRepository.findAll());
        // set the field null
        country.setRequireEmailVerification(null);

        // Create the Country, which fails.
        CountryDTO countryDTO = countryMapper.toDto(country);

        restCountryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(countryDTO)))
            .andExpect(status().isBadRequest());

        List<Country> countryList = countryRepository.findAll();
        assertThat(countryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(countrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkAllowSocialLoginIsRequired() throws Exception {
        int databaseSizeBeforeTest = countryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(countrySearchRepository.findAll());
        // set the field null
        country.setAllowSocialLogin(null);

        // Create the Country, which fails.
        CountryDTO countryDTO = countryMapper.toDto(country);

        restCountryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(countryDTO)))
            .andExpect(status().isBadRequest());

        List<Country> countryList = countryRepository.findAll();
        assertThat(countryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(countrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = countryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(countrySearchRepository.findAll());
        // set the field null
        country.setCreatedDate(null);

        // Create the Country, which fails.
        CountryDTO countryDTO = countryMapper.toDto(country);

        restCountryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(countryDTO)))
            .andExpect(status().isBadRequest());

        List<Country> countryList = countryRepository.findAll();
        assertThat(countryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(countrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllCountries() throws Exception {
        // Initialize the database
        countryRepository.saveAndFlush(country);

        // Get all the countryList
        restCountryMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(country.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].phoneCode").value(hasItem(DEFAULT_PHONE_CODE)))
            .andExpect(jsonPath("$.[*].currency").value(hasItem(DEFAULT_CURRENCY)))
            .andExpect(jsonPath("$.[*].timezone").value(hasItem(DEFAULT_TIMEZONE)))
            .andExpect(jsonPath("$.[*].dateFormat").value(hasItem(DEFAULT_DATE_FORMAT)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].supportedPaymentGateways").value(hasItem(DEFAULT_SUPPORTED_PAYMENT_GATEWAYS)))
            .andExpect(jsonPath("$.[*].supportedLanguages").value(hasItem(DEFAULT_SUPPORTED_LANGUAGES)))
            .andExpect(jsonPath("$.[*].taxRate").value(hasItem(DEFAULT_TAX_RATE.doubleValue())))
            .andExpect(jsonPath("$.[*].primaryAuthMethod").value(hasItem(DEFAULT_PRIMARY_AUTH_METHOD.toString())))
            .andExpect(jsonPath("$.[*].secondaryAuthMethod").value(hasItem(DEFAULT_SECONDARY_AUTH_METHOD.toString())))
            .andExpect(jsonPath("$.[*].phoneNumberFormat").value(hasItem(DEFAULT_PHONE_NUMBER_FORMAT)))
            .andExpect(jsonPath("$.[*].requirePhoneVerification").value(hasItem(DEFAULT_REQUIRE_PHONE_VERIFICATION.booleanValue())))
            .andExpect(jsonPath("$.[*].requireEmailVerification").value(hasItem(DEFAULT_REQUIRE_EMAIL_VERIFICATION.booleanValue())))
            .andExpect(jsonPath("$.[*].allowSocialLogin").value(hasItem(DEFAULT_ALLOW_SOCIAL_LOGIN.booleanValue())))
            .andExpect(jsonPath("$.[*].supportedSocialProviders").value(hasItem(DEFAULT_SUPPORTED_SOCIAL_PROVIDERS)))
            .andExpect(jsonPath("$.[*].otpLength").value(hasItem(DEFAULT_OTP_LENGTH)))
            .andExpect(jsonPath("$.[*].otpExpiryMinutes").value(hasItem(DEFAULT_OTP_EXPIRY_MINUTES)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }

    @Test
    @Transactional
    void getCountry() throws Exception {
        // Initialize the database
        countryRepository.saveAndFlush(country);

        // Get the country
        restCountryMockMvc
            .perform(get(ENTITY_API_URL_ID, country.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(country.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.code").value(DEFAULT_CODE))
            .andExpect(jsonPath("$.phoneCode").value(DEFAULT_PHONE_CODE))
            .andExpect(jsonPath("$.currency").value(DEFAULT_CURRENCY))
            .andExpect(jsonPath("$.timezone").value(DEFAULT_TIMEZONE))
            .andExpect(jsonPath("$.dateFormat").value(DEFAULT_DATE_FORMAT))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.supportedPaymentGateways").value(DEFAULT_SUPPORTED_PAYMENT_GATEWAYS))
            .andExpect(jsonPath("$.supportedLanguages").value(DEFAULT_SUPPORTED_LANGUAGES))
            .andExpect(jsonPath("$.taxRate").value(DEFAULT_TAX_RATE.doubleValue()))
            .andExpect(jsonPath("$.primaryAuthMethod").value(DEFAULT_PRIMARY_AUTH_METHOD.toString()))
            .andExpect(jsonPath("$.secondaryAuthMethod").value(DEFAULT_SECONDARY_AUTH_METHOD.toString()))
            .andExpect(jsonPath("$.phoneNumberFormat").value(DEFAULT_PHONE_NUMBER_FORMAT))
            .andExpect(jsonPath("$.requirePhoneVerification").value(DEFAULT_REQUIRE_PHONE_VERIFICATION.booleanValue()))
            .andExpect(jsonPath("$.requireEmailVerification").value(DEFAULT_REQUIRE_EMAIL_VERIFICATION.booleanValue()))
            .andExpect(jsonPath("$.allowSocialLogin").value(DEFAULT_ALLOW_SOCIAL_LOGIN.booleanValue()))
            .andExpect(jsonPath("$.supportedSocialProviders").value(DEFAULT_SUPPORTED_SOCIAL_PROVIDERS))
            .andExpect(jsonPath("$.otpLength").value(DEFAULT_OTP_LENGTH))
            .andExpect(jsonPath("$.otpExpiryMinutes").value(DEFAULT_OTP_EXPIRY_MINUTES))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.modifiedDate").value(DEFAULT_MODIFIED_DATE.toString()));
    }

    @Test
    @Transactional
    void getNonExistingCountry() throws Exception {
        // Get the country
        restCountryMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingCountry() throws Exception {
        // Initialize the database
        countryRepository.saveAndFlush(country);

        int databaseSizeBeforeUpdate = countryRepository.findAll().size();
        countrySearchRepository.save(country);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(countrySearchRepository.findAll());

        // Update the country
        Country updatedCountry = countryRepository.findById(country.getId()).get();
        // Disconnect from session so that the updates on updatedCountry are not directly saved in db
        em.detach(updatedCountry);
        updatedCountry
            .name(UPDATED_NAME)
            .code(UPDATED_CODE)
            .phoneCode(UPDATED_PHONE_CODE)
            .currency(UPDATED_CURRENCY)
            .timezone(UPDATED_TIMEZONE)
            .dateFormat(UPDATED_DATE_FORMAT)
            .isActive(UPDATED_IS_ACTIVE)
            .supportedPaymentGateways(UPDATED_SUPPORTED_PAYMENT_GATEWAYS)
            .supportedLanguages(UPDATED_SUPPORTED_LANGUAGES)
            .taxRate(UPDATED_TAX_RATE)
            .primaryAuthMethod(UPDATED_PRIMARY_AUTH_METHOD)
            .secondaryAuthMethod(UPDATED_SECONDARY_AUTH_METHOD)
            .phoneNumberFormat(UPDATED_PHONE_NUMBER_FORMAT)
            .requirePhoneVerification(UPDATED_REQUIRE_PHONE_VERIFICATION)
            .requireEmailVerification(UPDATED_REQUIRE_EMAIL_VERIFICATION)
            .allowSocialLogin(UPDATED_ALLOW_SOCIAL_LOGIN)
            .supportedSocialProviders(UPDATED_SUPPORTED_SOCIAL_PROVIDERS)
            .otpLength(UPDATED_OTP_LENGTH)
            .otpExpiryMinutes(UPDATED_OTP_EXPIRY_MINUTES)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        CountryDTO countryDTO = countryMapper.toDto(updatedCountry);

        restCountryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, countryDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(countryDTO))
            )
            .andExpect(status().isOk());

        // Validate the Country in the database
        List<Country> countryList = countryRepository.findAll();
        assertThat(countryList).hasSize(databaseSizeBeforeUpdate);
        Country testCountry = countryList.get(countryList.size() - 1);
        assertThat(testCountry.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testCountry.getCode()).isEqualTo(UPDATED_CODE);
        assertThat(testCountry.getPhoneCode()).isEqualTo(UPDATED_PHONE_CODE);
        assertThat(testCountry.getCurrency()).isEqualTo(UPDATED_CURRENCY);
        assertThat(testCountry.getTimezone()).isEqualTo(UPDATED_TIMEZONE);
        assertThat(testCountry.getDateFormat()).isEqualTo(UPDATED_DATE_FORMAT);
        assertThat(testCountry.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testCountry.getSupportedPaymentGateways()).isEqualTo(UPDATED_SUPPORTED_PAYMENT_GATEWAYS);
        assertThat(testCountry.getSupportedLanguages()).isEqualTo(UPDATED_SUPPORTED_LANGUAGES);
        assertThat(testCountry.getTaxRate()).isEqualTo(UPDATED_TAX_RATE);
        assertThat(testCountry.getPrimaryAuthMethod()).isEqualTo(UPDATED_PRIMARY_AUTH_METHOD);
        assertThat(testCountry.getSecondaryAuthMethod()).isEqualTo(UPDATED_SECONDARY_AUTH_METHOD);
        assertThat(testCountry.getPhoneNumberFormat()).isEqualTo(UPDATED_PHONE_NUMBER_FORMAT);
        assertThat(testCountry.getRequirePhoneVerification()).isEqualTo(UPDATED_REQUIRE_PHONE_VERIFICATION);
        assertThat(testCountry.getRequireEmailVerification()).isEqualTo(UPDATED_REQUIRE_EMAIL_VERIFICATION);
        assertThat(testCountry.getAllowSocialLogin()).isEqualTo(UPDATED_ALLOW_SOCIAL_LOGIN);
        assertThat(testCountry.getSupportedSocialProviders()).isEqualTo(UPDATED_SUPPORTED_SOCIAL_PROVIDERS);
        assertThat(testCountry.getOtpLength()).isEqualTo(UPDATED_OTP_LENGTH);
        assertThat(testCountry.getOtpExpiryMinutes()).isEqualTo(UPDATED_OTP_EXPIRY_MINUTES);
        assertThat(testCountry.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testCountry.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(countrySearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<Country> countrySearchList = IterableUtils.toList(countrySearchRepository.findAll());
                Country testCountrySearch = countrySearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testCountrySearch.getName()).isEqualTo(UPDATED_NAME);
                assertThat(testCountrySearch.getCode()).isEqualTo(UPDATED_CODE);
                assertThat(testCountrySearch.getPhoneCode()).isEqualTo(UPDATED_PHONE_CODE);
                assertThat(testCountrySearch.getCurrency()).isEqualTo(UPDATED_CURRENCY);
                assertThat(testCountrySearch.getTimezone()).isEqualTo(UPDATED_TIMEZONE);
                assertThat(testCountrySearch.getDateFormat()).isEqualTo(UPDATED_DATE_FORMAT);
                assertThat(testCountrySearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testCountrySearch.getSupportedPaymentGateways()).isEqualTo(UPDATED_SUPPORTED_PAYMENT_GATEWAYS);
                assertThat(testCountrySearch.getSupportedLanguages()).isEqualTo(UPDATED_SUPPORTED_LANGUAGES);
                assertThat(testCountrySearch.getTaxRate()).isEqualTo(UPDATED_TAX_RATE);
                assertThat(testCountrySearch.getPrimaryAuthMethod()).isEqualTo(UPDATED_PRIMARY_AUTH_METHOD);
                assertThat(testCountrySearch.getSecondaryAuthMethod()).isEqualTo(UPDATED_SECONDARY_AUTH_METHOD);
                assertThat(testCountrySearch.getPhoneNumberFormat()).isEqualTo(UPDATED_PHONE_NUMBER_FORMAT);
                assertThat(testCountrySearch.getRequirePhoneVerification()).isEqualTo(UPDATED_REQUIRE_PHONE_VERIFICATION);
                assertThat(testCountrySearch.getRequireEmailVerification()).isEqualTo(UPDATED_REQUIRE_EMAIL_VERIFICATION);
                assertThat(testCountrySearch.getAllowSocialLogin()).isEqualTo(UPDATED_ALLOW_SOCIAL_LOGIN);
                assertThat(testCountrySearch.getSupportedSocialProviders()).isEqualTo(UPDATED_SUPPORTED_SOCIAL_PROVIDERS);
                assertThat(testCountrySearch.getOtpLength()).isEqualTo(UPDATED_OTP_LENGTH);
                assertThat(testCountrySearch.getOtpExpiryMinutes()).isEqualTo(UPDATED_OTP_EXPIRY_MINUTES);
                assertThat(testCountrySearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testCountrySearch.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
            });
    }

    @Test
    @Transactional
    void putNonExistingCountry() throws Exception {
        int databaseSizeBeforeUpdate = countryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(countrySearchRepository.findAll());
        country.setId(count.incrementAndGet());

        // Create the Country
        CountryDTO countryDTO = countryMapper.toDto(country);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCountryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, countryDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(countryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Country in the database
        List<Country> countryList = countryRepository.findAll();
        assertThat(countryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(countrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchCountry() throws Exception {
        int databaseSizeBeforeUpdate = countryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(countrySearchRepository.findAll());
        country.setId(count.incrementAndGet());

        // Create the Country
        CountryDTO countryDTO = countryMapper.toDto(country);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCountryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(countryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Country in the database
        List<Country> countryList = countryRepository.findAll();
        assertThat(countryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(countrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamCountry() throws Exception {
        int databaseSizeBeforeUpdate = countryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(countrySearchRepository.findAll());
        country.setId(count.incrementAndGet());

        // Create the Country
        CountryDTO countryDTO = countryMapper.toDto(country);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCountryMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(countryDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Country in the database
        List<Country> countryList = countryRepository.findAll();
        assertThat(countryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(countrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateCountryWithPatch() throws Exception {
        // Initialize the database
        countryRepository.saveAndFlush(country);

        int databaseSizeBeforeUpdate = countryRepository.findAll().size();

        // Update the country using partial update
        Country partialUpdatedCountry = new Country();
        partialUpdatedCountry.setId(country.getId());

        partialUpdatedCountry
            .name(UPDATED_NAME)
            .code(UPDATED_CODE)
            .phoneCode(UPDATED_PHONE_CODE)
            .currency(UPDATED_CURRENCY)
            .isActive(UPDATED_IS_ACTIVE)
            .supportedPaymentGateways(UPDATED_SUPPORTED_PAYMENT_GATEWAYS)
            .supportedLanguages(UPDATED_SUPPORTED_LANGUAGES)
            .primaryAuthMethod(UPDATED_PRIMARY_AUTH_METHOD)
            .phoneNumberFormat(UPDATED_PHONE_NUMBER_FORMAT)
            .requireEmailVerification(UPDATED_REQUIRE_EMAIL_VERIFICATION)
            .supportedSocialProviders(UPDATED_SUPPORTED_SOCIAL_PROVIDERS)
            .createdDate(UPDATED_CREATED_DATE);

        restCountryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCountry.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedCountry))
            )
            .andExpect(status().isOk());

        // Validate the Country in the database
        List<Country> countryList = countryRepository.findAll();
        assertThat(countryList).hasSize(databaseSizeBeforeUpdate);
        Country testCountry = countryList.get(countryList.size() - 1);
        assertThat(testCountry.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testCountry.getCode()).isEqualTo(UPDATED_CODE);
        assertThat(testCountry.getPhoneCode()).isEqualTo(UPDATED_PHONE_CODE);
        assertThat(testCountry.getCurrency()).isEqualTo(UPDATED_CURRENCY);
        assertThat(testCountry.getTimezone()).isEqualTo(DEFAULT_TIMEZONE);
        assertThat(testCountry.getDateFormat()).isEqualTo(DEFAULT_DATE_FORMAT);
        assertThat(testCountry.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testCountry.getSupportedPaymentGateways()).isEqualTo(UPDATED_SUPPORTED_PAYMENT_GATEWAYS);
        assertThat(testCountry.getSupportedLanguages()).isEqualTo(UPDATED_SUPPORTED_LANGUAGES);
        assertThat(testCountry.getTaxRate()).isEqualTo(DEFAULT_TAX_RATE);
        assertThat(testCountry.getPrimaryAuthMethod()).isEqualTo(UPDATED_PRIMARY_AUTH_METHOD);
        assertThat(testCountry.getSecondaryAuthMethod()).isEqualTo(DEFAULT_SECONDARY_AUTH_METHOD);
        assertThat(testCountry.getPhoneNumberFormat()).isEqualTo(UPDATED_PHONE_NUMBER_FORMAT);
        assertThat(testCountry.getRequirePhoneVerification()).isEqualTo(DEFAULT_REQUIRE_PHONE_VERIFICATION);
        assertThat(testCountry.getRequireEmailVerification()).isEqualTo(UPDATED_REQUIRE_EMAIL_VERIFICATION);
        assertThat(testCountry.getAllowSocialLogin()).isEqualTo(DEFAULT_ALLOW_SOCIAL_LOGIN);
        assertThat(testCountry.getSupportedSocialProviders()).isEqualTo(UPDATED_SUPPORTED_SOCIAL_PROVIDERS);
        assertThat(testCountry.getOtpLength()).isEqualTo(DEFAULT_OTP_LENGTH);
        assertThat(testCountry.getOtpExpiryMinutes()).isEqualTo(DEFAULT_OTP_EXPIRY_MINUTES);
        assertThat(testCountry.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testCountry.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void fullUpdateCountryWithPatch() throws Exception {
        // Initialize the database
        countryRepository.saveAndFlush(country);

        int databaseSizeBeforeUpdate = countryRepository.findAll().size();

        // Update the country using partial update
        Country partialUpdatedCountry = new Country();
        partialUpdatedCountry.setId(country.getId());

        partialUpdatedCountry
            .name(UPDATED_NAME)
            .code(UPDATED_CODE)
            .phoneCode(UPDATED_PHONE_CODE)
            .currency(UPDATED_CURRENCY)
            .timezone(UPDATED_TIMEZONE)
            .dateFormat(UPDATED_DATE_FORMAT)
            .isActive(UPDATED_IS_ACTIVE)
            .supportedPaymentGateways(UPDATED_SUPPORTED_PAYMENT_GATEWAYS)
            .supportedLanguages(UPDATED_SUPPORTED_LANGUAGES)
            .taxRate(UPDATED_TAX_RATE)
            .primaryAuthMethod(UPDATED_PRIMARY_AUTH_METHOD)
            .secondaryAuthMethod(UPDATED_SECONDARY_AUTH_METHOD)
            .phoneNumberFormat(UPDATED_PHONE_NUMBER_FORMAT)
            .requirePhoneVerification(UPDATED_REQUIRE_PHONE_VERIFICATION)
            .requireEmailVerification(UPDATED_REQUIRE_EMAIL_VERIFICATION)
            .allowSocialLogin(UPDATED_ALLOW_SOCIAL_LOGIN)
            .supportedSocialProviders(UPDATED_SUPPORTED_SOCIAL_PROVIDERS)
            .otpLength(UPDATED_OTP_LENGTH)
            .otpExpiryMinutes(UPDATED_OTP_EXPIRY_MINUTES)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restCountryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCountry.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedCountry))
            )
            .andExpect(status().isOk());

        // Validate the Country in the database
        List<Country> countryList = countryRepository.findAll();
        assertThat(countryList).hasSize(databaseSizeBeforeUpdate);
        Country testCountry = countryList.get(countryList.size() - 1);
        assertThat(testCountry.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testCountry.getCode()).isEqualTo(UPDATED_CODE);
        assertThat(testCountry.getPhoneCode()).isEqualTo(UPDATED_PHONE_CODE);
        assertThat(testCountry.getCurrency()).isEqualTo(UPDATED_CURRENCY);
        assertThat(testCountry.getTimezone()).isEqualTo(UPDATED_TIMEZONE);
        assertThat(testCountry.getDateFormat()).isEqualTo(UPDATED_DATE_FORMAT);
        assertThat(testCountry.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testCountry.getSupportedPaymentGateways()).isEqualTo(UPDATED_SUPPORTED_PAYMENT_GATEWAYS);
        assertThat(testCountry.getSupportedLanguages()).isEqualTo(UPDATED_SUPPORTED_LANGUAGES);
        assertThat(testCountry.getTaxRate()).isEqualTo(UPDATED_TAX_RATE);
        assertThat(testCountry.getPrimaryAuthMethod()).isEqualTo(UPDATED_PRIMARY_AUTH_METHOD);
        assertThat(testCountry.getSecondaryAuthMethod()).isEqualTo(UPDATED_SECONDARY_AUTH_METHOD);
        assertThat(testCountry.getPhoneNumberFormat()).isEqualTo(UPDATED_PHONE_NUMBER_FORMAT);
        assertThat(testCountry.getRequirePhoneVerification()).isEqualTo(UPDATED_REQUIRE_PHONE_VERIFICATION);
        assertThat(testCountry.getRequireEmailVerification()).isEqualTo(UPDATED_REQUIRE_EMAIL_VERIFICATION);
        assertThat(testCountry.getAllowSocialLogin()).isEqualTo(UPDATED_ALLOW_SOCIAL_LOGIN);
        assertThat(testCountry.getSupportedSocialProviders()).isEqualTo(UPDATED_SUPPORTED_SOCIAL_PROVIDERS);
        assertThat(testCountry.getOtpLength()).isEqualTo(UPDATED_OTP_LENGTH);
        assertThat(testCountry.getOtpExpiryMinutes()).isEqualTo(UPDATED_OTP_EXPIRY_MINUTES);
        assertThat(testCountry.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testCountry.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void patchNonExistingCountry() throws Exception {
        int databaseSizeBeforeUpdate = countryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(countrySearchRepository.findAll());
        country.setId(count.incrementAndGet());

        // Create the Country
        CountryDTO countryDTO = countryMapper.toDto(country);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCountryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, countryDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(countryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Country in the database
        List<Country> countryList = countryRepository.findAll();
        assertThat(countryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(countrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchCountry() throws Exception {
        int databaseSizeBeforeUpdate = countryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(countrySearchRepository.findAll());
        country.setId(count.incrementAndGet());

        // Create the Country
        CountryDTO countryDTO = countryMapper.toDto(country);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCountryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(countryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Country in the database
        List<Country> countryList = countryRepository.findAll();
        assertThat(countryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(countrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamCountry() throws Exception {
        int databaseSizeBeforeUpdate = countryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(countrySearchRepository.findAll());
        country.setId(count.incrementAndGet());

        // Create the Country
        CountryDTO countryDTO = countryMapper.toDto(country);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCountryMockMvc
            .perform(
                patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(TestUtil.convertObjectToJsonBytes(countryDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the Country in the database
        List<Country> countryList = countryRepository.findAll();
        assertThat(countryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(countrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteCountry() throws Exception {
        // Initialize the database
        countryRepository.saveAndFlush(country);
        countryRepository.save(country);
        countrySearchRepository.save(country);

        int databaseSizeBeforeDelete = countryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(countrySearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the country
        restCountryMockMvc
            .perform(delete(ENTITY_API_URL_ID, country.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<Country> countryList = countryRepository.findAll();
        assertThat(countryList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(countrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchCountry() throws Exception {
        // Initialize the database
        country = countryRepository.saveAndFlush(country);
        countrySearchRepository.save(country);

        // Search the country
        restCountryMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + country.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(country.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].phoneCode").value(hasItem(DEFAULT_PHONE_CODE)))
            .andExpect(jsonPath("$.[*].currency").value(hasItem(DEFAULT_CURRENCY)))
            .andExpect(jsonPath("$.[*].timezone").value(hasItem(DEFAULT_TIMEZONE)))
            .andExpect(jsonPath("$.[*].dateFormat").value(hasItem(DEFAULT_DATE_FORMAT)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].supportedPaymentGateways").value(hasItem(DEFAULT_SUPPORTED_PAYMENT_GATEWAYS)))
            .andExpect(jsonPath("$.[*].supportedLanguages").value(hasItem(DEFAULT_SUPPORTED_LANGUAGES)))
            .andExpect(jsonPath("$.[*].taxRate").value(hasItem(DEFAULT_TAX_RATE.doubleValue())))
            .andExpect(jsonPath("$.[*].primaryAuthMethod").value(hasItem(DEFAULT_PRIMARY_AUTH_METHOD.toString())))
            .andExpect(jsonPath("$.[*].secondaryAuthMethod").value(hasItem(DEFAULT_SECONDARY_AUTH_METHOD.toString())))
            .andExpect(jsonPath("$.[*].phoneNumberFormat").value(hasItem(DEFAULT_PHONE_NUMBER_FORMAT)))
            .andExpect(jsonPath("$.[*].requirePhoneVerification").value(hasItem(DEFAULT_REQUIRE_PHONE_VERIFICATION.booleanValue())))
            .andExpect(jsonPath("$.[*].requireEmailVerification").value(hasItem(DEFAULT_REQUIRE_EMAIL_VERIFICATION.booleanValue())))
            .andExpect(jsonPath("$.[*].allowSocialLogin").value(hasItem(DEFAULT_ALLOW_SOCIAL_LOGIN.booleanValue())))
            .andExpect(jsonPath("$.[*].supportedSocialProviders").value(hasItem(DEFAULT_SUPPORTED_SOCIAL_PROVIDERS)))
            .andExpect(jsonPath("$.[*].otpLength").value(hasItem(DEFAULT_OTP_LENGTH)))
            .andExpect(jsonPath("$.[*].otpExpiryMinutes").value(hasItem(DEFAULT_OTP_EXPIRY_MINUTES)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }
}
