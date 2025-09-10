package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.Notification;
import com.ecom.domain.Product;
import com.ecom.domain.Vendor;
import com.ecom.domain.VendorAddress;
import com.ecom.domain.enumeration.BusinessType;
import com.ecom.repository.VendorRepository;
import com.ecom.repository.search.VendorSearchRepository;
import com.ecom.service.criteria.VendorCriteria;
import com.ecom.service.dto.VendorDTO;
import com.ecom.service.mapper.VendorMapper;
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
 * Integration tests for the {@link VendorResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class VendorResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_COMPANY_NAME = "AAAAAAAAAA";
    private static final String UPDATED_COMPANY_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_EMAIL = "AAAAAAAAAA";
    private static final String UPDATED_EMAIL = "BBBBBBBBBB";

    private static final String DEFAULT_PHONE = "AAAAAAAAAA";
    private static final String UPDATED_PHONE = "BBBBBBBBBB";

    private static final String DEFAULT_WEBSITE = "AAAAAAAAAA";
    private static final String UPDATED_WEBSITE = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final String DEFAULT_LOGO = "AAAAAAAAAA";
    private static final String UPDATED_LOGO = "BBBBBBBBBB";

    private static final Double DEFAULT_RATING = 0D;
    private static final Double UPDATED_RATING = 1D;
    private static final Double SMALLER_RATING = 0D - 1D;

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final Boolean DEFAULT_IS_VERIFIED = false;
    private static final Boolean UPDATED_IS_VERIFIED = true;

    private static final Instant DEFAULT_VERIFICATION_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_VERIFICATION_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Double DEFAULT_COMMISSION_RATE = 0D;
    private static final Double UPDATED_COMMISSION_RATE = 1D;
    private static final Double SMALLER_COMMISSION_RATE = 0D - 1D;

    private static final BusinessType DEFAULT_BUSINESS_TYPE = BusinessType.INDIVIDUAL;
    private static final BusinessType UPDATED_BUSINESS_TYPE = BusinessType.PARTNERSHIP;

    private static final String DEFAULT_TAX_NUMBER = "AAAAAAAAAA";
    private static final String UPDATED_TAX_NUMBER = "BBBBBBBBBB";

    private static final String DEFAULT_BUSINESS_LICENSE = "AAAAAAAAAA";
    private static final String UPDATED_BUSINESS_LICENSE = "BBBBBBBBBB";

    private static final String DEFAULT_BANK_ACCOUNT_DETAILS = "AAAAAAAAAA";
    private static final String UPDATED_BANK_ACCOUNT_DETAILS = "BBBBBBBBBB";

    private static final Instant DEFAULT_JOINED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_JOINED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_LAST_ACTIVE_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_LAST_ACTIVE_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/vendors";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/vendors";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private VendorRepository vendorRepository;

    @Autowired
    private VendorMapper vendorMapper;

    @Autowired
    private VendorSearchRepository vendorSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restVendorMockMvc;

    private Vendor vendor;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Vendor createEntity(EntityManager em) {
        Vendor vendor = new Vendor()
            .name(DEFAULT_NAME)
            .companyName(DEFAULT_COMPANY_NAME)
            .email(DEFAULT_EMAIL)
            .phone(DEFAULT_PHONE)
            .website(DEFAULT_WEBSITE)
            .description(DEFAULT_DESCRIPTION)
            .logo(DEFAULT_LOGO)
            .rating(DEFAULT_RATING)
            .isActive(DEFAULT_IS_ACTIVE)
            .isVerified(DEFAULT_IS_VERIFIED)
            .verificationDate(DEFAULT_VERIFICATION_DATE)
            .commissionRate(DEFAULT_COMMISSION_RATE)
            .businessType(DEFAULT_BUSINESS_TYPE)
            .taxNumber(DEFAULT_TAX_NUMBER)
            .businessLicense(DEFAULT_BUSINESS_LICENSE)
            .bankAccountDetails(DEFAULT_BANK_ACCOUNT_DETAILS)
            .joinedDate(DEFAULT_JOINED_DATE)
            .lastActiveDate(DEFAULT_LAST_ACTIVE_DATE);
        return vendor;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Vendor createUpdatedEntity(EntityManager em) {
        Vendor vendor = new Vendor()
            .name(UPDATED_NAME)
            .companyName(UPDATED_COMPANY_NAME)
            .email(UPDATED_EMAIL)
            .phone(UPDATED_PHONE)
            .website(UPDATED_WEBSITE)
            .description(UPDATED_DESCRIPTION)
            .logo(UPDATED_LOGO)
            .rating(UPDATED_RATING)
            .isActive(UPDATED_IS_ACTIVE)
            .isVerified(UPDATED_IS_VERIFIED)
            .verificationDate(UPDATED_VERIFICATION_DATE)
            .commissionRate(UPDATED_COMMISSION_RATE)
            .businessType(UPDATED_BUSINESS_TYPE)
            .taxNumber(UPDATED_TAX_NUMBER)
            .businessLicense(UPDATED_BUSINESS_LICENSE)
            .bankAccountDetails(UPDATED_BANK_ACCOUNT_DETAILS)
            .joinedDate(UPDATED_JOINED_DATE)
            .lastActiveDate(UPDATED_LAST_ACTIVE_DATE);
        return vendor;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        vendorSearchRepository.deleteAll();
        assertThat(vendorSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        vendor = createEntity(em);
    }

    @Test
    @Transactional
    void createVendor() throws Exception {
        int databaseSizeBeforeCreate = vendorRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(vendorSearchRepository.findAll());
        // Create the Vendor
        VendorDTO vendorDTO = vendorMapper.toDto(vendor);
        restVendorMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(vendorDTO)))
            .andExpect(status().isCreated());

        // Validate the Vendor in the database
        List<Vendor> vendorList = vendorRepository.findAll();
        assertThat(vendorList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(vendorSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        Vendor testVendor = vendorList.get(vendorList.size() - 1);
        assertThat(testVendor.getName()).isEqualTo(DEFAULT_NAME);
        assertThat(testVendor.getCompanyName()).isEqualTo(DEFAULT_COMPANY_NAME);
        assertThat(testVendor.getEmail()).isEqualTo(DEFAULT_EMAIL);
        assertThat(testVendor.getPhone()).isEqualTo(DEFAULT_PHONE);
        assertThat(testVendor.getWebsite()).isEqualTo(DEFAULT_WEBSITE);
        assertThat(testVendor.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testVendor.getLogo()).isEqualTo(DEFAULT_LOGO);
        assertThat(testVendor.getRating()).isEqualTo(DEFAULT_RATING);
        assertThat(testVendor.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testVendor.getIsVerified()).isEqualTo(DEFAULT_IS_VERIFIED);
        assertThat(testVendor.getVerificationDate()).isEqualTo(DEFAULT_VERIFICATION_DATE);
        assertThat(testVendor.getCommissionRate()).isEqualTo(DEFAULT_COMMISSION_RATE);
        assertThat(testVendor.getBusinessType()).isEqualTo(DEFAULT_BUSINESS_TYPE);
        assertThat(testVendor.getTaxNumber()).isEqualTo(DEFAULT_TAX_NUMBER);
        assertThat(testVendor.getBusinessLicense()).isEqualTo(DEFAULT_BUSINESS_LICENSE);
        assertThat(testVendor.getBankAccountDetails()).isEqualTo(DEFAULT_BANK_ACCOUNT_DETAILS);
        assertThat(testVendor.getJoinedDate()).isEqualTo(DEFAULT_JOINED_DATE);
        assertThat(testVendor.getLastActiveDate()).isEqualTo(DEFAULT_LAST_ACTIVE_DATE);
    }

    @Test
    @Transactional
    void createVendorWithExistingId() throws Exception {
        // Create the Vendor with an existing ID
        vendor.setId(1L);
        VendorDTO vendorDTO = vendorMapper.toDto(vendor);

        int databaseSizeBeforeCreate = vendorRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(vendorSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restVendorMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(vendorDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Vendor in the database
        List<Vendor> vendorList = vendorRepository.findAll();
        assertThat(vendorList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(vendorSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        int databaseSizeBeforeTest = vendorRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(vendorSearchRepository.findAll());
        // set the field null
        vendor.setName(null);

        // Create the Vendor, which fails.
        VendorDTO vendorDTO = vendorMapper.toDto(vendor);

        restVendorMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(vendorDTO)))
            .andExpect(status().isBadRequest());

        List<Vendor> vendorList = vendorRepository.findAll();
        assertThat(vendorList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(vendorSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkEmailIsRequired() throws Exception {
        int databaseSizeBeforeTest = vendorRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(vendorSearchRepository.findAll());
        // set the field null
        vendor.setEmail(null);

        // Create the Vendor, which fails.
        VendorDTO vendorDTO = vendorMapper.toDto(vendor);

        restVendorMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(vendorDTO)))
            .andExpect(status().isBadRequest());

        List<Vendor> vendorList = vendorRepository.findAll();
        assertThat(vendorList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(vendorSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkPhoneIsRequired() throws Exception {
        int databaseSizeBeforeTest = vendorRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(vendorSearchRepository.findAll());
        // set the field null
        vendor.setPhone(null);

        // Create the Vendor, which fails.
        VendorDTO vendorDTO = vendorMapper.toDto(vendor);

        restVendorMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(vendorDTO)))
            .andExpect(status().isBadRequest());

        List<Vendor> vendorList = vendorRepository.findAll();
        assertThat(vendorList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(vendorSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = vendorRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(vendorSearchRepository.findAll());
        // set the field null
        vendor.setIsActive(null);

        // Create the Vendor, which fails.
        VendorDTO vendorDTO = vendorMapper.toDto(vendor);

        restVendorMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(vendorDTO)))
            .andExpect(status().isBadRequest());

        List<Vendor> vendorList = vendorRepository.findAll();
        assertThat(vendorList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(vendorSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllVendors() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList
        restVendorMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(vendor.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].companyName").value(hasItem(DEFAULT_COMPANY_NAME)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)))
            .andExpect(jsonPath("$.[*].phone").value(hasItem(DEFAULT_PHONE)))
            .andExpect(jsonPath("$.[*].website").value(hasItem(DEFAULT_WEBSITE)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION.toString())))
            .andExpect(jsonPath("$.[*].logo").value(hasItem(DEFAULT_LOGO)))
            .andExpect(jsonPath("$.[*].rating").value(hasItem(DEFAULT_RATING.doubleValue())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].isVerified").value(hasItem(DEFAULT_IS_VERIFIED.booleanValue())))
            .andExpect(jsonPath("$.[*].verificationDate").value(hasItem(DEFAULT_VERIFICATION_DATE.toString())))
            .andExpect(jsonPath("$.[*].commissionRate").value(hasItem(DEFAULT_COMMISSION_RATE.doubleValue())))
            .andExpect(jsonPath("$.[*].businessType").value(hasItem(DEFAULT_BUSINESS_TYPE.toString())))
            .andExpect(jsonPath("$.[*].taxNumber").value(hasItem(DEFAULT_TAX_NUMBER)))
            .andExpect(jsonPath("$.[*].businessLicense").value(hasItem(DEFAULT_BUSINESS_LICENSE)))
            .andExpect(jsonPath("$.[*].bankAccountDetails").value(hasItem(DEFAULT_BANK_ACCOUNT_DETAILS)))
            .andExpect(jsonPath("$.[*].joinedDate").value(hasItem(DEFAULT_JOINED_DATE.toString())))
            .andExpect(jsonPath("$.[*].lastActiveDate").value(hasItem(DEFAULT_LAST_ACTIVE_DATE.toString())));
    }

    @Test
    @Transactional
    void getVendor() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get the vendor
        restVendorMockMvc
            .perform(get(ENTITY_API_URL_ID, vendor.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(vendor.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.companyName").value(DEFAULT_COMPANY_NAME))
            .andExpect(jsonPath("$.email").value(DEFAULT_EMAIL))
            .andExpect(jsonPath("$.phone").value(DEFAULT_PHONE))
            .andExpect(jsonPath("$.website").value(DEFAULT_WEBSITE))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION.toString()))
            .andExpect(jsonPath("$.logo").value(DEFAULT_LOGO))
            .andExpect(jsonPath("$.rating").value(DEFAULT_RATING.doubleValue()))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.isVerified").value(DEFAULT_IS_VERIFIED.booleanValue()))
            .andExpect(jsonPath("$.verificationDate").value(DEFAULT_VERIFICATION_DATE.toString()))
            .andExpect(jsonPath("$.commissionRate").value(DEFAULT_COMMISSION_RATE.doubleValue()))
            .andExpect(jsonPath("$.businessType").value(DEFAULT_BUSINESS_TYPE.toString()))
            .andExpect(jsonPath("$.taxNumber").value(DEFAULT_TAX_NUMBER))
            .andExpect(jsonPath("$.businessLicense").value(DEFAULT_BUSINESS_LICENSE))
            .andExpect(jsonPath("$.bankAccountDetails").value(DEFAULT_BANK_ACCOUNT_DETAILS))
            .andExpect(jsonPath("$.joinedDate").value(DEFAULT_JOINED_DATE.toString()))
            .andExpect(jsonPath("$.lastActiveDate").value(DEFAULT_LAST_ACTIVE_DATE.toString()));
    }

    @Test
    @Transactional
    void getVendorsByIdFiltering() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        Long id = vendor.getId();

        defaultVendorShouldBeFound("id.equals=" + id);
        defaultVendorShouldNotBeFound("id.notEquals=" + id);

        defaultVendorShouldBeFound("id.greaterThanOrEqual=" + id);
        defaultVendorShouldNotBeFound("id.greaterThan=" + id);

        defaultVendorShouldBeFound("id.lessThanOrEqual=" + id);
        defaultVendorShouldNotBeFound("id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllVendorsByNameIsEqualToSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where name equals to DEFAULT_NAME
        defaultVendorShouldBeFound("name.equals=" + DEFAULT_NAME);

        // Get all the vendorList where name equals to UPDATED_NAME
        defaultVendorShouldNotBeFound("name.equals=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllVendorsByNameIsInShouldWork() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where name in DEFAULT_NAME or UPDATED_NAME
        defaultVendorShouldBeFound("name.in=" + DEFAULT_NAME + "," + UPDATED_NAME);

        // Get all the vendorList where name equals to UPDATED_NAME
        defaultVendorShouldNotBeFound("name.in=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllVendorsByNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where name is not null
        defaultVendorShouldBeFound("name.specified=true");

        // Get all the vendorList where name is null
        defaultVendorShouldNotBeFound("name.specified=false");
    }

    @Test
    @Transactional
    void getAllVendorsByNameContainsSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where name contains DEFAULT_NAME
        defaultVendorShouldBeFound("name.contains=" + DEFAULT_NAME);

        // Get all the vendorList where name contains UPDATED_NAME
        defaultVendorShouldNotBeFound("name.contains=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllVendorsByNameNotContainsSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where name does not contain DEFAULT_NAME
        defaultVendorShouldNotBeFound("name.doesNotContain=" + DEFAULT_NAME);

        // Get all the vendorList where name does not contain UPDATED_NAME
        defaultVendorShouldBeFound("name.doesNotContain=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllVendorsByCompanyNameIsEqualToSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where companyName equals to DEFAULT_COMPANY_NAME
        defaultVendorShouldBeFound("companyName.equals=" + DEFAULT_COMPANY_NAME);

        // Get all the vendorList where companyName equals to UPDATED_COMPANY_NAME
        defaultVendorShouldNotBeFound("companyName.equals=" + UPDATED_COMPANY_NAME);
    }

    @Test
    @Transactional
    void getAllVendorsByCompanyNameIsInShouldWork() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where companyName in DEFAULT_COMPANY_NAME or UPDATED_COMPANY_NAME
        defaultVendorShouldBeFound("companyName.in=" + DEFAULT_COMPANY_NAME + "," + UPDATED_COMPANY_NAME);

        // Get all the vendorList where companyName equals to UPDATED_COMPANY_NAME
        defaultVendorShouldNotBeFound("companyName.in=" + UPDATED_COMPANY_NAME);
    }

    @Test
    @Transactional
    void getAllVendorsByCompanyNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where companyName is not null
        defaultVendorShouldBeFound("companyName.specified=true");

        // Get all the vendorList where companyName is null
        defaultVendorShouldNotBeFound("companyName.specified=false");
    }

    @Test
    @Transactional
    void getAllVendorsByCompanyNameContainsSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where companyName contains DEFAULT_COMPANY_NAME
        defaultVendorShouldBeFound("companyName.contains=" + DEFAULT_COMPANY_NAME);

        // Get all the vendorList where companyName contains UPDATED_COMPANY_NAME
        defaultVendorShouldNotBeFound("companyName.contains=" + UPDATED_COMPANY_NAME);
    }

    @Test
    @Transactional
    void getAllVendorsByCompanyNameNotContainsSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where companyName does not contain DEFAULT_COMPANY_NAME
        defaultVendorShouldNotBeFound("companyName.doesNotContain=" + DEFAULT_COMPANY_NAME);

        // Get all the vendorList where companyName does not contain UPDATED_COMPANY_NAME
        defaultVendorShouldBeFound("companyName.doesNotContain=" + UPDATED_COMPANY_NAME);
    }

    @Test
    @Transactional
    void getAllVendorsByEmailIsEqualToSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where email equals to DEFAULT_EMAIL
        defaultVendorShouldBeFound("email.equals=" + DEFAULT_EMAIL);

        // Get all the vendorList where email equals to UPDATED_EMAIL
        defaultVendorShouldNotBeFound("email.equals=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllVendorsByEmailIsInShouldWork() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where email in DEFAULT_EMAIL or UPDATED_EMAIL
        defaultVendorShouldBeFound("email.in=" + DEFAULT_EMAIL + "," + UPDATED_EMAIL);

        // Get all the vendorList where email equals to UPDATED_EMAIL
        defaultVendorShouldNotBeFound("email.in=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllVendorsByEmailIsNullOrNotNull() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where email is not null
        defaultVendorShouldBeFound("email.specified=true");

        // Get all the vendorList where email is null
        defaultVendorShouldNotBeFound("email.specified=false");
    }

    @Test
    @Transactional
    void getAllVendorsByEmailContainsSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where email contains DEFAULT_EMAIL
        defaultVendorShouldBeFound("email.contains=" + DEFAULT_EMAIL);

        // Get all the vendorList where email contains UPDATED_EMAIL
        defaultVendorShouldNotBeFound("email.contains=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllVendorsByEmailNotContainsSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where email does not contain DEFAULT_EMAIL
        defaultVendorShouldNotBeFound("email.doesNotContain=" + DEFAULT_EMAIL);

        // Get all the vendorList where email does not contain UPDATED_EMAIL
        defaultVendorShouldBeFound("email.doesNotContain=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllVendorsByPhoneIsEqualToSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where phone equals to DEFAULT_PHONE
        defaultVendorShouldBeFound("phone.equals=" + DEFAULT_PHONE);

        // Get all the vendorList where phone equals to UPDATED_PHONE
        defaultVendorShouldNotBeFound("phone.equals=" + UPDATED_PHONE);
    }

    @Test
    @Transactional
    void getAllVendorsByPhoneIsInShouldWork() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where phone in DEFAULT_PHONE or UPDATED_PHONE
        defaultVendorShouldBeFound("phone.in=" + DEFAULT_PHONE + "," + UPDATED_PHONE);

        // Get all the vendorList where phone equals to UPDATED_PHONE
        defaultVendorShouldNotBeFound("phone.in=" + UPDATED_PHONE);
    }

    @Test
    @Transactional
    void getAllVendorsByPhoneIsNullOrNotNull() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where phone is not null
        defaultVendorShouldBeFound("phone.specified=true");

        // Get all the vendorList where phone is null
        defaultVendorShouldNotBeFound("phone.specified=false");
    }

    @Test
    @Transactional
    void getAllVendorsByPhoneContainsSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where phone contains DEFAULT_PHONE
        defaultVendorShouldBeFound("phone.contains=" + DEFAULT_PHONE);

        // Get all the vendorList where phone contains UPDATED_PHONE
        defaultVendorShouldNotBeFound("phone.contains=" + UPDATED_PHONE);
    }

    @Test
    @Transactional
    void getAllVendorsByPhoneNotContainsSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where phone does not contain DEFAULT_PHONE
        defaultVendorShouldNotBeFound("phone.doesNotContain=" + DEFAULT_PHONE);

        // Get all the vendorList where phone does not contain UPDATED_PHONE
        defaultVendorShouldBeFound("phone.doesNotContain=" + UPDATED_PHONE);
    }

    @Test
    @Transactional
    void getAllVendorsByWebsiteIsEqualToSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where website equals to DEFAULT_WEBSITE
        defaultVendorShouldBeFound("website.equals=" + DEFAULT_WEBSITE);

        // Get all the vendorList where website equals to UPDATED_WEBSITE
        defaultVendorShouldNotBeFound("website.equals=" + UPDATED_WEBSITE);
    }

    @Test
    @Transactional
    void getAllVendorsByWebsiteIsInShouldWork() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where website in DEFAULT_WEBSITE or UPDATED_WEBSITE
        defaultVendorShouldBeFound("website.in=" + DEFAULT_WEBSITE + "," + UPDATED_WEBSITE);

        // Get all the vendorList where website equals to UPDATED_WEBSITE
        defaultVendorShouldNotBeFound("website.in=" + UPDATED_WEBSITE);
    }

    @Test
    @Transactional
    void getAllVendorsByWebsiteIsNullOrNotNull() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where website is not null
        defaultVendorShouldBeFound("website.specified=true");

        // Get all the vendorList where website is null
        defaultVendorShouldNotBeFound("website.specified=false");
    }

    @Test
    @Transactional
    void getAllVendorsByWebsiteContainsSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where website contains DEFAULT_WEBSITE
        defaultVendorShouldBeFound("website.contains=" + DEFAULT_WEBSITE);

        // Get all the vendorList where website contains UPDATED_WEBSITE
        defaultVendorShouldNotBeFound("website.contains=" + UPDATED_WEBSITE);
    }

    @Test
    @Transactional
    void getAllVendorsByWebsiteNotContainsSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where website does not contain DEFAULT_WEBSITE
        defaultVendorShouldNotBeFound("website.doesNotContain=" + DEFAULT_WEBSITE);

        // Get all the vendorList where website does not contain UPDATED_WEBSITE
        defaultVendorShouldBeFound("website.doesNotContain=" + UPDATED_WEBSITE);
    }

    @Test
    @Transactional
    void getAllVendorsByLogoIsEqualToSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where logo equals to DEFAULT_LOGO
        defaultVendorShouldBeFound("logo.equals=" + DEFAULT_LOGO);

        // Get all the vendorList where logo equals to UPDATED_LOGO
        defaultVendorShouldNotBeFound("logo.equals=" + UPDATED_LOGO);
    }

    @Test
    @Transactional
    void getAllVendorsByLogoIsInShouldWork() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where logo in DEFAULT_LOGO or UPDATED_LOGO
        defaultVendorShouldBeFound("logo.in=" + DEFAULT_LOGO + "," + UPDATED_LOGO);

        // Get all the vendorList where logo equals to UPDATED_LOGO
        defaultVendorShouldNotBeFound("logo.in=" + UPDATED_LOGO);
    }

    @Test
    @Transactional
    void getAllVendorsByLogoIsNullOrNotNull() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where logo is not null
        defaultVendorShouldBeFound("logo.specified=true");

        // Get all the vendorList where logo is null
        defaultVendorShouldNotBeFound("logo.specified=false");
    }

    @Test
    @Transactional
    void getAllVendorsByLogoContainsSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where logo contains DEFAULT_LOGO
        defaultVendorShouldBeFound("logo.contains=" + DEFAULT_LOGO);

        // Get all the vendorList where logo contains UPDATED_LOGO
        defaultVendorShouldNotBeFound("logo.contains=" + UPDATED_LOGO);
    }

    @Test
    @Transactional
    void getAllVendorsByLogoNotContainsSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where logo does not contain DEFAULT_LOGO
        defaultVendorShouldNotBeFound("logo.doesNotContain=" + DEFAULT_LOGO);

        // Get all the vendorList where logo does not contain UPDATED_LOGO
        defaultVendorShouldBeFound("logo.doesNotContain=" + UPDATED_LOGO);
    }

    @Test
    @Transactional
    void getAllVendorsByRatingIsEqualToSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where rating equals to DEFAULT_RATING
        defaultVendorShouldBeFound("rating.equals=" + DEFAULT_RATING);

        // Get all the vendorList where rating equals to UPDATED_RATING
        defaultVendorShouldNotBeFound("rating.equals=" + UPDATED_RATING);
    }

    @Test
    @Transactional
    void getAllVendorsByRatingIsInShouldWork() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where rating in DEFAULT_RATING or UPDATED_RATING
        defaultVendorShouldBeFound("rating.in=" + DEFAULT_RATING + "," + UPDATED_RATING);

        // Get all the vendorList where rating equals to UPDATED_RATING
        defaultVendorShouldNotBeFound("rating.in=" + UPDATED_RATING);
    }

    @Test
    @Transactional
    void getAllVendorsByRatingIsNullOrNotNull() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where rating is not null
        defaultVendorShouldBeFound("rating.specified=true");

        // Get all the vendorList where rating is null
        defaultVendorShouldNotBeFound("rating.specified=false");
    }

    @Test
    @Transactional
    void getAllVendorsByRatingIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where rating is greater than or equal to DEFAULT_RATING
        defaultVendorShouldBeFound("rating.greaterThanOrEqual=" + DEFAULT_RATING);

        // Get all the vendorList where rating is greater than or equal to (DEFAULT_RATING + 1)
        defaultVendorShouldNotBeFound("rating.greaterThanOrEqual=" + (DEFAULT_RATING + 1));
    }

    @Test
    @Transactional
    void getAllVendorsByRatingIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where rating is less than or equal to DEFAULT_RATING
        defaultVendorShouldBeFound("rating.lessThanOrEqual=" + DEFAULT_RATING);

        // Get all the vendorList where rating is less than or equal to SMALLER_RATING
        defaultVendorShouldNotBeFound("rating.lessThanOrEqual=" + SMALLER_RATING);
    }

    @Test
    @Transactional
    void getAllVendorsByRatingIsLessThanSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where rating is less than DEFAULT_RATING
        defaultVendorShouldNotBeFound("rating.lessThan=" + DEFAULT_RATING);

        // Get all the vendorList where rating is less than (DEFAULT_RATING + 1)
        defaultVendorShouldBeFound("rating.lessThan=" + (DEFAULT_RATING + 1));
    }

    @Test
    @Transactional
    void getAllVendorsByRatingIsGreaterThanSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where rating is greater than DEFAULT_RATING
        defaultVendorShouldNotBeFound("rating.greaterThan=" + DEFAULT_RATING);

        // Get all the vendorList where rating is greater than SMALLER_RATING
        defaultVendorShouldBeFound("rating.greaterThan=" + SMALLER_RATING);
    }

    @Test
    @Transactional
    void getAllVendorsByIsActiveIsEqualToSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where isActive equals to DEFAULT_IS_ACTIVE
        defaultVendorShouldBeFound("isActive.equals=" + DEFAULT_IS_ACTIVE);

        // Get all the vendorList where isActive equals to UPDATED_IS_ACTIVE
        defaultVendorShouldNotBeFound("isActive.equals=" + UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void getAllVendorsByIsActiveIsInShouldWork() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where isActive in DEFAULT_IS_ACTIVE or UPDATED_IS_ACTIVE
        defaultVendorShouldBeFound("isActive.in=" + DEFAULT_IS_ACTIVE + "," + UPDATED_IS_ACTIVE);

        // Get all the vendorList where isActive equals to UPDATED_IS_ACTIVE
        defaultVendorShouldNotBeFound("isActive.in=" + UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void getAllVendorsByIsActiveIsNullOrNotNull() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where isActive is not null
        defaultVendorShouldBeFound("isActive.specified=true");

        // Get all the vendorList where isActive is null
        defaultVendorShouldNotBeFound("isActive.specified=false");
    }

    @Test
    @Transactional
    void getAllVendorsByIsVerifiedIsEqualToSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where isVerified equals to DEFAULT_IS_VERIFIED
        defaultVendorShouldBeFound("isVerified.equals=" + DEFAULT_IS_VERIFIED);

        // Get all the vendorList where isVerified equals to UPDATED_IS_VERIFIED
        defaultVendorShouldNotBeFound("isVerified.equals=" + UPDATED_IS_VERIFIED);
    }

    @Test
    @Transactional
    void getAllVendorsByIsVerifiedIsInShouldWork() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where isVerified in DEFAULT_IS_VERIFIED or UPDATED_IS_VERIFIED
        defaultVendorShouldBeFound("isVerified.in=" + DEFAULT_IS_VERIFIED + "," + UPDATED_IS_VERIFIED);

        // Get all the vendorList where isVerified equals to UPDATED_IS_VERIFIED
        defaultVendorShouldNotBeFound("isVerified.in=" + UPDATED_IS_VERIFIED);
    }

    @Test
    @Transactional
    void getAllVendorsByIsVerifiedIsNullOrNotNull() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where isVerified is not null
        defaultVendorShouldBeFound("isVerified.specified=true");

        // Get all the vendorList where isVerified is null
        defaultVendorShouldNotBeFound("isVerified.specified=false");
    }

    @Test
    @Transactional
    void getAllVendorsByVerificationDateIsEqualToSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where verificationDate equals to DEFAULT_VERIFICATION_DATE
        defaultVendorShouldBeFound("verificationDate.equals=" + DEFAULT_VERIFICATION_DATE);

        // Get all the vendorList where verificationDate equals to UPDATED_VERIFICATION_DATE
        defaultVendorShouldNotBeFound("verificationDate.equals=" + UPDATED_VERIFICATION_DATE);
    }

    @Test
    @Transactional
    void getAllVendorsByVerificationDateIsInShouldWork() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where verificationDate in DEFAULT_VERIFICATION_DATE or UPDATED_VERIFICATION_DATE
        defaultVendorShouldBeFound("verificationDate.in=" + DEFAULT_VERIFICATION_DATE + "," + UPDATED_VERIFICATION_DATE);

        // Get all the vendorList where verificationDate equals to UPDATED_VERIFICATION_DATE
        defaultVendorShouldNotBeFound("verificationDate.in=" + UPDATED_VERIFICATION_DATE);
    }

    @Test
    @Transactional
    void getAllVendorsByVerificationDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where verificationDate is not null
        defaultVendorShouldBeFound("verificationDate.specified=true");

        // Get all the vendorList where verificationDate is null
        defaultVendorShouldNotBeFound("verificationDate.specified=false");
    }

    @Test
    @Transactional
    void getAllVendorsByCommissionRateIsEqualToSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where commissionRate equals to DEFAULT_COMMISSION_RATE
        defaultVendorShouldBeFound("commissionRate.equals=" + DEFAULT_COMMISSION_RATE);

        // Get all the vendorList where commissionRate equals to UPDATED_COMMISSION_RATE
        defaultVendorShouldNotBeFound("commissionRate.equals=" + UPDATED_COMMISSION_RATE);
    }

    @Test
    @Transactional
    void getAllVendorsByCommissionRateIsInShouldWork() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where commissionRate in DEFAULT_COMMISSION_RATE or UPDATED_COMMISSION_RATE
        defaultVendorShouldBeFound("commissionRate.in=" + DEFAULT_COMMISSION_RATE + "," + UPDATED_COMMISSION_RATE);

        // Get all the vendorList where commissionRate equals to UPDATED_COMMISSION_RATE
        defaultVendorShouldNotBeFound("commissionRate.in=" + UPDATED_COMMISSION_RATE);
    }

    @Test
    @Transactional
    void getAllVendorsByCommissionRateIsNullOrNotNull() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where commissionRate is not null
        defaultVendorShouldBeFound("commissionRate.specified=true");

        // Get all the vendorList where commissionRate is null
        defaultVendorShouldNotBeFound("commissionRate.specified=false");
    }

    @Test
    @Transactional
    void getAllVendorsByCommissionRateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where commissionRate is greater than or equal to DEFAULT_COMMISSION_RATE
        defaultVendorShouldBeFound("commissionRate.greaterThanOrEqual=" + DEFAULT_COMMISSION_RATE);

        // Get all the vendorList where commissionRate is greater than or equal to (DEFAULT_COMMISSION_RATE + 1)
        defaultVendorShouldNotBeFound("commissionRate.greaterThanOrEqual=" + (DEFAULT_COMMISSION_RATE + 1));
    }

    @Test
    @Transactional
    void getAllVendorsByCommissionRateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where commissionRate is less than or equal to DEFAULT_COMMISSION_RATE
        defaultVendorShouldBeFound("commissionRate.lessThanOrEqual=" + DEFAULT_COMMISSION_RATE);

        // Get all the vendorList where commissionRate is less than or equal to SMALLER_COMMISSION_RATE
        defaultVendorShouldNotBeFound("commissionRate.lessThanOrEqual=" + SMALLER_COMMISSION_RATE);
    }

    @Test
    @Transactional
    void getAllVendorsByCommissionRateIsLessThanSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where commissionRate is less than DEFAULT_COMMISSION_RATE
        defaultVendorShouldNotBeFound("commissionRate.lessThan=" + DEFAULT_COMMISSION_RATE);

        // Get all the vendorList where commissionRate is less than (DEFAULT_COMMISSION_RATE + 1)
        defaultVendorShouldBeFound("commissionRate.lessThan=" + (DEFAULT_COMMISSION_RATE + 1));
    }

    @Test
    @Transactional
    void getAllVendorsByCommissionRateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where commissionRate is greater than DEFAULT_COMMISSION_RATE
        defaultVendorShouldNotBeFound("commissionRate.greaterThan=" + DEFAULT_COMMISSION_RATE);

        // Get all the vendorList where commissionRate is greater than SMALLER_COMMISSION_RATE
        defaultVendorShouldBeFound("commissionRate.greaterThan=" + SMALLER_COMMISSION_RATE);
    }

    @Test
    @Transactional
    void getAllVendorsByBusinessTypeIsEqualToSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where businessType equals to DEFAULT_BUSINESS_TYPE
        defaultVendorShouldBeFound("businessType.equals=" + DEFAULT_BUSINESS_TYPE);

        // Get all the vendorList where businessType equals to UPDATED_BUSINESS_TYPE
        defaultVendorShouldNotBeFound("businessType.equals=" + UPDATED_BUSINESS_TYPE);
    }

    @Test
    @Transactional
    void getAllVendorsByBusinessTypeIsInShouldWork() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where businessType in DEFAULT_BUSINESS_TYPE or UPDATED_BUSINESS_TYPE
        defaultVendorShouldBeFound("businessType.in=" + DEFAULT_BUSINESS_TYPE + "," + UPDATED_BUSINESS_TYPE);

        // Get all the vendorList where businessType equals to UPDATED_BUSINESS_TYPE
        defaultVendorShouldNotBeFound("businessType.in=" + UPDATED_BUSINESS_TYPE);
    }

    @Test
    @Transactional
    void getAllVendorsByBusinessTypeIsNullOrNotNull() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where businessType is not null
        defaultVendorShouldBeFound("businessType.specified=true");

        // Get all the vendorList where businessType is null
        defaultVendorShouldNotBeFound("businessType.specified=false");
    }

    @Test
    @Transactional
    void getAllVendorsByTaxNumberIsEqualToSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where taxNumber equals to DEFAULT_TAX_NUMBER
        defaultVendorShouldBeFound("taxNumber.equals=" + DEFAULT_TAX_NUMBER);

        // Get all the vendorList where taxNumber equals to UPDATED_TAX_NUMBER
        defaultVendorShouldNotBeFound("taxNumber.equals=" + UPDATED_TAX_NUMBER);
    }

    @Test
    @Transactional
    void getAllVendorsByTaxNumberIsInShouldWork() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where taxNumber in DEFAULT_TAX_NUMBER or UPDATED_TAX_NUMBER
        defaultVendorShouldBeFound("taxNumber.in=" + DEFAULT_TAX_NUMBER + "," + UPDATED_TAX_NUMBER);

        // Get all the vendorList where taxNumber equals to UPDATED_TAX_NUMBER
        defaultVendorShouldNotBeFound("taxNumber.in=" + UPDATED_TAX_NUMBER);
    }

    @Test
    @Transactional
    void getAllVendorsByTaxNumberIsNullOrNotNull() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where taxNumber is not null
        defaultVendorShouldBeFound("taxNumber.specified=true");

        // Get all the vendorList where taxNumber is null
        defaultVendorShouldNotBeFound("taxNumber.specified=false");
    }

    @Test
    @Transactional
    void getAllVendorsByTaxNumberContainsSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where taxNumber contains DEFAULT_TAX_NUMBER
        defaultVendorShouldBeFound("taxNumber.contains=" + DEFAULT_TAX_NUMBER);

        // Get all the vendorList where taxNumber contains UPDATED_TAX_NUMBER
        defaultVendorShouldNotBeFound("taxNumber.contains=" + UPDATED_TAX_NUMBER);
    }

    @Test
    @Transactional
    void getAllVendorsByTaxNumberNotContainsSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where taxNumber does not contain DEFAULT_TAX_NUMBER
        defaultVendorShouldNotBeFound("taxNumber.doesNotContain=" + DEFAULT_TAX_NUMBER);

        // Get all the vendorList where taxNumber does not contain UPDATED_TAX_NUMBER
        defaultVendorShouldBeFound("taxNumber.doesNotContain=" + UPDATED_TAX_NUMBER);
    }

    @Test
    @Transactional
    void getAllVendorsByBusinessLicenseIsEqualToSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where businessLicense equals to DEFAULT_BUSINESS_LICENSE
        defaultVendorShouldBeFound("businessLicense.equals=" + DEFAULT_BUSINESS_LICENSE);

        // Get all the vendorList where businessLicense equals to UPDATED_BUSINESS_LICENSE
        defaultVendorShouldNotBeFound("businessLicense.equals=" + UPDATED_BUSINESS_LICENSE);
    }

    @Test
    @Transactional
    void getAllVendorsByBusinessLicenseIsInShouldWork() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where businessLicense in DEFAULT_BUSINESS_LICENSE or UPDATED_BUSINESS_LICENSE
        defaultVendorShouldBeFound("businessLicense.in=" + DEFAULT_BUSINESS_LICENSE + "," + UPDATED_BUSINESS_LICENSE);

        // Get all the vendorList where businessLicense equals to UPDATED_BUSINESS_LICENSE
        defaultVendorShouldNotBeFound("businessLicense.in=" + UPDATED_BUSINESS_LICENSE);
    }

    @Test
    @Transactional
    void getAllVendorsByBusinessLicenseIsNullOrNotNull() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where businessLicense is not null
        defaultVendorShouldBeFound("businessLicense.specified=true");

        // Get all the vendorList where businessLicense is null
        defaultVendorShouldNotBeFound("businessLicense.specified=false");
    }

    @Test
    @Transactional
    void getAllVendorsByBusinessLicenseContainsSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where businessLicense contains DEFAULT_BUSINESS_LICENSE
        defaultVendorShouldBeFound("businessLicense.contains=" + DEFAULT_BUSINESS_LICENSE);

        // Get all the vendorList where businessLicense contains UPDATED_BUSINESS_LICENSE
        defaultVendorShouldNotBeFound("businessLicense.contains=" + UPDATED_BUSINESS_LICENSE);
    }

    @Test
    @Transactional
    void getAllVendorsByBusinessLicenseNotContainsSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where businessLicense does not contain DEFAULT_BUSINESS_LICENSE
        defaultVendorShouldNotBeFound("businessLicense.doesNotContain=" + DEFAULT_BUSINESS_LICENSE);

        // Get all the vendorList where businessLicense does not contain UPDATED_BUSINESS_LICENSE
        defaultVendorShouldBeFound("businessLicense.doesNotContain=" + UPDATED_BUSINESS_LICENSE);
    }

    @Test
    @Transactional
    void getAllVendorsByBankAccountDetailsIsEqualToSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where bankAccountDetails equals to DEFAULT_BANK_ACCOUNT_DETAILS
        defaultVendorShouldBeFound("bankAccountDetails.equals=" + DEFAULT_BANK_ACCOUNT_DETAILS);

        // Get all the vendorList where bankAccountDetails equals to UPDATED_BANK_ACCOUNT_DETAILS
        defaultVendorShouldNotBeFound("bankAccountDetails.equals=" + UPDATED_BANK_ACCOUNT_DETAILS);
    }

    @Test
    @Transactional
    void getAllVendorsByBankAccountDetailsIsInShouldWork() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where bankAccountDetails in DEFAULT_BANK_ACCOUNT_DETAILS or UPDATED_BANK_ACCOUNT_DETAILS
        defaultVendorShouldBeFound("bankAccountDetails.in=" + DEFAULT_BANK_ACCOUNT_DETAILS + "," + UPDATED_BANK_ACCOUNT_DETAILS);

        // Get all the vendorList where bankAccountDetails equals to UPDATED_BANK_ACCOUNT_DETAILS
        defaultVendorShouldNotBeFound("bankAccountDetails.in=" + UPDATED_BANK_ACCOUNT_DETAILS);
    }

    @Test
    @Transactional
    void getAllVendorsByBankAccountDetailsIsNullOrNotNull() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where bankAccountDetails is not null
        defaultVendorShouldBeFound("bankAccountDetails.specified=true");

        // Get all the vendorList where bankAccountDetails is null
        defaultVendorShouldNotBeFound("bankAccountDetails.specified=false");
    }

    @Test
    @Transactional
    void getAllVendorsByBankAccountDetailsContainsSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where bankAccountDetails contains DEFAULT_BANK_ACCOUNT_DETAILS
        defaultVendorShouldBeFound("bankAccountDetails.contains=" + DEFAULT_BANK_ACCOUNT_DETAILS);

        // Get all the vendorList where bankAccountDetails contains UPDATED_BANK_ACCOUNT_DETAILS
        defaultVendorShouldNotBeFound("bankAccountDetails.contains=" + UPDATED_BANK_ACCOUNT_DETAILS);
    }

    @Test
    @Transactional
    void getAllVendorsByBankAccountDetailsNotContainsSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where bankAccountDetails does not contain DEFAULT_BANK_ACCOUNT_DETAILS
        defaultVendorShouldNotBeFound("bankAccountDetails.doesNotContain=" + DEFAULT_BANK_ACCOUNT_DETAILS);

        // Get all the vendorList where bankAccountDetails does not contain UPDATED_BANK_ACCOUNT_DETAILS
        defaultVendorShouldBeFound("bankAccountDetails.doesNotContain=" + UPDATED_BANK_ACCOUNT_DETAILS);
    }

    @Test
    @Transactional
    void getAllVendorsByJoinedDateIsEqualToSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where joinedDate equals to DEFAULT_JOINED_DATE
        defaultVendorShouldBeFound("joinedDate.equals=" + DEFAULT_JOINED_DATE);

        // Get all the vendorList where joinedDate equals to UPDATED_JOINED_DATE
        defaultVendorShouldNotBeFound("joinedDate.equals=" + UPDATED_JOINED_DATE);
    }

    @Test
    @Transactional
    void getAllVendorsByJoinedDateIsInShouldWork() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where joinedDate in DEFAULT_JOINED_DATE or UPDATED_JOINED_DATE
        defaultVendorShouldBeFound("joinedDate.in=" + DEFAULT_JOINED_DATE + "," + UPDATED_JOINED_DATE);

        // Get all the vendorList where joinedDate equals to UPDATED_JOINED_DATE
        defaultVendorShouldNotBeFound("joinedDate.in=" + UPDATED_JOINED_DATE);
    }

    @Test
    @Transactional
    void getAllVendorsByJoinedDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where joinedDate is not null
        defaultVendorShouldBeFound("joinedDate.specified=true");

        // Get all the vendorList where joinedDate is null
        defaultVendorShouldNotBeFound("joinedDate.specified=false");
    }

    @Test
    @Transactional
    void getAllVendorsByLastActiveDateIsEqualToSomething() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where lastActiveDate equals to DEFAULT_LAST_ACTIVE_DATE
        defaultVendorShouldBeFound("lastActiveDate.equals=" + DEFAULT_LAST_ACTIVE_DATE);

        // Get all the vendorList where lastActiveDate equals to UPDATED_LAST_ACTIVE_DATE
        defaultVendorShouldNotBeFound("lastActiveDate.equals=" + UPDATED_LAST_ACTIVE_DATE);
    }

    @Test
    @Transactional
    void getAllVendorsByLastActiveDateIsInShouldWork() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where lastActiveDate in DEFAULT_LAST_ACTIVE_DATE or UPDATED_LAST_ACTIVE_DATE
        defaultVendorShouldBeFound("lastActiveDate.in=" + DEFAULT_LAST_ACTIVE_DATE + "," + UPDATED_LAST_ACTIVE_DATE);

        // Get all the vendorList where lastActiveDate equals to UPDATED_LAST_ACTIVE_DATE
        defaultVendorShouldNotBeFound("lastActiveDate.in=" + UPDATED_LAST_ACTIVE_DATE);
    }

    @Test
    @Transactional
    void getAllVendorsByLastActiveDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        // Get all the vendorList where lastActiveDate is not null
        defaultVendorShouldBeFound("lastActiveDate.specified=true");

        // Get all the vendorList where lastActiveDate is null
        defaultVendorShouldNotBeFound("lastActiveDate.specified=false");
    }

    @Test
    @Transactional
    void getAllVendorsByProductsIsEqualToSomething() throws Exception {
        Product products;
        if (TestUtil.findAll(em, Product.class).isEmpty()) {
            vendorRepository.saveAndFlush(vendor);
            products = ProductResourceIT.createEntity(em);
        } else {
            products = TestUtil.findAll(em, Product.class).get(0);
        }
        em.persist(products);
        em.flush();
        vendor.addProducts(products);
        vendorRepository.saveAndFlush(vendor);
        Long productsId = products.getId();

        // Get all the vendorList where products equals to productsId
        defaultVendorShouldBeFound("productsId.equals=" + productsId);

        // Get all the vendorList where products equals to (productsId + 1)
        defaultVendorShouldNotBeFound("productsId.equals=" + (productsId + 1));
    }

    @Test
    @Transactional
    void getAllVendorsByAddressesIsEqualToSomething() throws Exception {
        VendorAddress addresses;
        if (TestUtil.findAll(em, VendorAddress.class).isEmpty()) {
            vendorRepository.saveAndFlush(vendor);
            addresses = VendorAddressResourceIT.createEntity(em);
        } else {
            addresses = TestUtil.findAll(em, VendorAddress.class).get(0);
        }
        em.persist(addresses);
        em.flush();
        vendor.addAddresses(addresses);
        vendorRepository.saveAndFlush(vendor);
        Long addressesId = addresses.getId();

        // Get all the vendorList where addresses equals to addressesId
        defaultVendorShouldBeFound("addressesId.equals=" + addressesId);

        // Get all the vendorList where addresses equals to (addressesId + 1)
        defaultVendorShouldNotBeFound("addressesId.equals=" + (addressesId + 1));
    }

    @Test
    @Transactional
    void getAllVendorsByNotificationsIsEqualToSomething() throws Exception {
        Notification notifications;
        if (TestUtil.findAll(em, Notification.class).isEmpty()) {
            vendorRepository.saveAndFlush(vendor);
            notifications = NotificationResourceIT.createEntity(em);
        } else {
            notifications = TestUtil.findAll(em, Notification.class).get(0);
        }
        em.persist(notifications);
        em.flush();
        vendor.addNotifications(notifications);
        vendorRepository.saveAndFlush(vendor);
        Long notificationsId = notifications.getId();

        // Get all the vendorList where notifications equals to notificationsId
        defaultVendorShouldBeFound("notificationsId.equals=" + notificationsId);

        // Get all the vendorList where notifications equals to (notificationsId + 1)
        defaultVendorShouldNotBeFound("notificationsId.equals=" + (notificationsId + 1));
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultVendorShouldBeFound(String filter) throws Exception {
        restVendorMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(vendor.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].companyName").value(hasItem(DEFAULT_COMPANY_NAME)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)))
            .andExpect(jsonPath("$.[*].phone").value(hasItem(DEFAULT_PHONE)))
            .andExpect(jsonPath("$.[*].website").value(hasItem(DEFAULT_WEBSITE)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION.toString())))
            .andExpect(jsonPath("$.[*].logo").value(hasItem(DEFAULT_LOGO)))
            .andExpect(jsonPath("$.[*].rating").value(hasItem(DEFAULT_RATING.doubleValue())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].isVerified").value(hasItem(DEFAULT_IS_VERIFIED.booleanValue())))
            .andExpect(jsonPath("$.[*].verificationDate").value(hasItem(DEFAULT_VERIFICATION_DATE.toString())))
            .andExpect(jsonPath("$.[*].commissionRate").value(hasItem(DEFAULT_COMMISSION_RATE.doubleValue())))
            .andExpect(jsonPath("$.[*].businessType").value(hasItem(DEFAULT_BUSINESS_TYPE.toString())))
            .andExpect(jsonPath("$.[*].taxNumber").value(hasItem(DEFAULT_TAX_NUMBER)))
            .andExpect(jsonPath("$.[*].businessLicense").value(hasItem(DEFAULT_BUSINESS_LICENSE)))
            .andExpect(jsonPath("$.[*].bankAccountDetails").value(hasItem(DEFAULT_BANK_ACCOUNT_DETAILS)))
            .andExpect(jsonPath("$.[*].joinedDate").value(hasItem(DEFAULT_JOINED_DATE.toString())))
            .andExpect(jsonPath("$.[*].lastActiveDate").value(hasItem(DEFAULT_LAST_ACTIVE_DATE.toString())));

        // Check, that the count call also returns 1
        restVendorMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultVendorShouldNotBeFound(String filter) throws Exception {
        restVendorMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restVendorMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingVendor() throws Exception {
        // Get the vendor
        restVendorMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingVendor() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        int databaseSizeBeforeUpdate = vendorRepository.findAll().size();
        vendorSearchRepository.save(vendor);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(vendorSearchRepository.findAll());

        // Update the vendor
        Vendor updatedVendor = vendorRepository.findById(vendor.getId()).get();
        // Disconnect from session so that the updates on updatedVendor are not directly saved in db
        em.detach(updatedVendor);
        updatedVendor
            .name(UPDATED_NAME)
            .companyName(UPDATED_COMPANY_NAME)
            .email(UPDATED_EMAIL)
            .phone(UPDATED_PHONE)
            .website(UPDATED_WEBSITE)
            .description(UPDATED_DESCRIPTION)
            .logo(UPDATED_LOGO)
            .rating(UPDATED_RATING)
            .isActive(UPDATED_IS_ACTIVE)
            .isVerified(UPDATED_IS_VERIFIED)
            .verificationDate(UPDATED_VERIFICATION_DATE)
            .commissionRate(UPDATED_COMMISSION_RATE)
            .businessType(UPDATED_BUSINESS_TYPE)
            .taxNumber(UPDATED_TAX_NUMBER)
            .businessLicense(UPDATED_BUSINESS_LICENSE)
            .bankAccountDetails(UPDATED_BANK_ACCOUNT_DETAILS)
            .joinedDate(UPDATED_JOINED_DATE)
            .lastActiveDate(UPDATED_LAST_ACTIVE_DATE);
        VendorDTO vendorDTO = vendorMapper.toDto(updatedVendor);

        restVendorMockMvc
            .perform(
                put(ENTITY_API_URL_ID, vendorDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(vendorDTO))
            )
            .andExpect(status().isOk());

        // Validate the Vendor in the database
        List<Vendor> vendorList = vendorRepository.findAll();
        assertThat(vendorList).hasSize(databaseSizeBeforeUpdate);
        Vendor testVendor = vendorList.get(vendorList.size() - 1);
        assertThat(testVendor.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testVendor.getCompanyName()).isEqualTo(UPDATED_COMPANY_NAME);
        assertThat(testVendor.getEmail()).isEqualTo(UPDATED_EMAIL);
        assertThat(testVendor.getPhone()).isEqualTo(UPDATED_PHONE);
        assertThat(testVendor.getWebsite()).isEqualTo(UPDATED_WEBSITE);
        assertThat(testVendor.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testVendor.getLogo()).isEqualTo(UPDATED_LOGO);
        assertThat(testVendor.getRating()).isEqualTo(UPDATED_RATING);
        assertThat(testVendor.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testVendor.getIsVerified()).isEqualTo(UPDATED_IS_VERIFIED);
        assertThat(testVendor.getVerificationDate()).isEqualTo(UPDATED_VERIFICATION_DATE);
        assertThat(testVendor.getCommissionRate()).isEqualTo(UPDATED_COMMISSION_RATE);
        assertThat(testVendor.getBusinessType()).isEqualTo(UPDATED_BUSINESS_TYPE);
        assertThat(testVendor.getTaxNumber()).isEqualTo(UPDATED_TAX_NUMBER);
        assertThat(testVendor.getBusinessLicense()).isEqualTo(UPDATED_BUSINESS_LICENSE);
        assertThat(testVendor.getBankAccountDetails()).isEqualTo(UPDATED_BANK_ACCOUNT_DETAILS);
        assertThat(testVendor.getJoinedDate()).isEqualTo(UPDATED_JOINED_DATE);
        assertThat(testVendor.getLastActiveDate()).isEqualTo(UPDATED_LAST_ACTIVE_DATE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(vendorSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<Vendor> vendorSearchList = IterableUtils.toList(vendorSearchRepository.findAll());
                Vendor testVendorSearch = vendorSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testVendorSearch.getName()).isEqualTo(UPDATED_NAME);
                assertThat(testVendorSearch.getCompanyName()).isEqualTo(UPDATED_COMPANY_NAME);
                assertThat(testVendorSearch.getEmail()).isEqualTo(UPDATED_EMAIL);
                assertThat(testVendorSearch.getPhone()).isEqualTo(UPDATED_PHONE);
                assertThat(testVendorSearch.getWebsite()).isEqualTo(UPDATED_WEBSITE);
                assertThat(testVendorSearch.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
                assertThat(testVendorSearch.getLogo()).isEqualTo(UPDATED_LOGO);
                assertThat(testVendorSearch.getRating()).isEqualTo(UPDATED_RATING);
                assertThat(testVendorSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testVendorSearch.getIsVerified()).isEqualTo(UPDATED_IS_VERIFIED);
                assertThat(testVendorSearch.getVerificationDate()).isEqualTo(UPDATED_VERIFICATION_DATE);
                assertThat(testVendorSearch.getCommissionRate()).isEqualTo(UPDATED_COMMISSION_RATE);
                assertThat(testVendorSearch.getBusinessType()).isEqualTo(UPDATED_BUSINESS_TYPE);
                assertThat(testVendorSearch.getTaxNumber()).isEqualTo(UPDATED_TAX_NUMBER);
                assertThat(testVendorSearch.getBusinessLicense()).isEqualTo(UPDATED_BUSINESS_LICENSE);
                assertThat(testVendorSearch.getBankAccountDetails()).isEqualTo(UPDATED_BANK_ACCOUNT_DETAILS);
                assertThat(testVendorSearch.getJoinedDate()).isEqualTo(UPDATED_JOINED_DATE);
                assertThat(testVendorSearch.getLastActiveDate()).isEqualTo(UPDATED_LAST_ACTIVE_DATE);
            });
    }

    @Test
    @Transactional
    void putNonExistingVendor() throws Exception {
        int databaseSizeBeforeUpdate = vendorRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(vendorSearchRepository.findAll());
        vendor.setId(count.incrementAndGet());

        // Create the Vendor
        VendorDTO vendorDTO = vendorMapper.toDto(vendor);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restVendorMockMvc
            .perform(
                put(ENTITY_API_URL_ID, vendorDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(vendorDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Vendor in the database
        List<Vendor> vendorList = vendorRepository.findAll();
        assertThat(vendorList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(vendorSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchVendor() throws Exception {
        int databaseSizeBeforeUpdate = vendorRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(vendorSearchRepository.findAll());
        vendor.setId(count.incrementAndGet());

        // Create the Vendor
        VendorDTO vendorDTO = vendorMapper.toDto(vendor);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restVendorMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(vendorDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Vendor in the database
        List<Vendor> vendorList = vendorRepository.findAll();
        assertThat(vendorList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(vendorSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamVendor() throws Exception {
        int databaseSizeBeforeUpdate = vendorRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(vendorSearchRepository.findAll());
        vendor.setId(count.incrementAndGet());

        // Create the Vendor
        VendorDTO vendorDTO = vendorMapper.toDto(vendor);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restVendorMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(vendorDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Vendor in the database
        List<Vendor> vendorList = vendorRepository.findAll();
        assertThat(vendorList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(vendorSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateVendorWithPatch() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        int databaseSizeBeforeUpdate = vendorRepository.findAll().size();

        // Update the vendor using partial update
        Vendor partialUpdatedVendor = new Vendor();
        partialUpdatedVendor.setId(vendor.getId());

        partialUpdatedVendor
            .name(UPDATED_NAME)
            .email(UPDATED_EMAIL)
            .website(UPDATED_WEBSITE)
            .logo(UPDATED_LOGO)
            .rating(UPDATED_RATING)
            .isActive(UPDATED_IS_ACTIVE)
            .verificationDate(UPDATED_VERIFICATION_DATE)
            .businessType(UPDATED_BUSINESS_TYPE)
            .lastActiveDate(UPDATED_LAST_ACTIVE_DATE);

        restVendorMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedVendor.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedVendor))
            )
            .andExpect(status().isOk());

        // Validate the Vendor in the database
        List<Vendor> vendorList = vendorRepository.findAll();
        assertThat(vendorList).hasSize(databaseSizeBeforeUpdate);
        Vendor testVendor = vendorList.get(vendorList.size() - 1);
        assertThat(testVendor.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testVendor.getCompanyName()).isEqualTo(DEFAULT_COMPANY_NAME);
        assertThat(testVendor.getEmail()).isEqualTo(UPDATED_EMAIL);
        assertThat(testVendor.getPhone()).isEqualTo(DEFAULT_PHONE);
        assertThat(testVendor.getWebsite()).isEqualTo(UPDATED_WEBSITE);
        assertThat(testVendor.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testVendor.getLogo()).isEqualTo(UPDATED_LOGO);
        assertThat(testVendor.getRating()).isEqualTo(UPDATED_RATING);
        assertThat(testVendor.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testVendor.getIsVerified()).isEqualTo(DEFAULT_IS_VERIFIED);
        assertThat(testVendor.getVerificationDate()).isEqualTo(UPDATED_VERIFICATION_DATE);
        assertThat(testVendor.getCommissionRate()).isEqualTo(DEFAULT_COMMISSION_RATE);
        assertThat(testVendor.getBusinessType()).isEqualTo(UPDATED_BUSINESS_TYPE);
        assertThat(testVendor.getTaxNumber()).isEqualTo(DEFAULT_TAX_NUMBER);
        assertThat(testVendor.getBusinessLicense()).isEqualTo(DEFAULT_BUSINESS_LICENSE);
        assertThat(testVendor.getBankAccountDetails()).isEqualTo(DEFAULT_BANK_ACCOUNT_DETAILS);
        assertThat(testVendor.getJoinedDate()).isEqualTo(DEFAULT_JOINED_DATE);
        assertThat(testVendor.getLastActiveDate()).isEqualTo(UPDATED_LAST_ACTIVE_DATE);
    }

    @Test
    @Transactional
    void fullUpdateVendorWithPatch() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);

        int databaseSizeBeforeUpdate = vendorRepository.findAll().size();

        // Update the vendor using partial update
        Vendor partialUpdatedVendor = new Vendor();
        partialUpdatedVendor.setId(vendor.getId());

        partialUpdatedVendor
            .name(UPDATED_NAME)
            .companyName(UPDATED_COMPANY_NAME)
            .email(UPDATED_EMAIL)
            .phone(UPDATED_PHONE)
            .website(UPDATED_WEBSITE)
            .description(UPDATED_DESCRIPTION)
            .logo(UPDATED_LOGO)
            .rating(UPDATED_RATING)
            .isActive(UPDATED_IS_ACTIVE)
            .isVerified(UPDATED_IS_VERIFIED)
            .verificationDate(UPDATED_VERIFICATION_DATE)
            .commissionRate(UPDATED_COMMISSION_RATE)
            .businessType(UPDATED_BUSINESS_TYPE)
            .taxNumber(UPDATED_TAX_NUMBER)
            .businessLicense(UPDATED_BUSINESS_LICENSE)
            .bankAccountDetails(UPDATED_BANK_ACCOUNT_DETAILS)
            .joinedDate(UPDATED_JOINED_DATE)
            .lastActiveDate(UPDATED_LAST_ACTIVE_DATE);

        restVendorMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedVendor.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedVendor))
            )
            .andExpect(status().isOk());

        // Validate the Vendor in the database
        List<Vendor> vendorList = vendorRepository.findAll();
        assertThat(vendorList).hasSize(databaseSizeBeforeUpdate);
        Vendor testVendor = vendorList.get(vendorList.size() - 1);
        assertThat(testVendor.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testVendor.getCompanyName()).isEqualTo(UPDATED_COMPANY_NAME);
        assertThat(testVendor.getEmail()).isEqualTo(UPDATED_EMAIL);
        assertThat(testVendor.getPhone()).isEqualTo(UPDATED_PHONE);
        assertThat(testVendor.getWebsite()).isEqualTo(UPDATED_WEBSITE);
        assertThat(testVendor.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testVendor.getLogo()).isEqualTo(UPDATED_LOGO);
        assertThat(testVendor.getRating()).isEqualTo(UPDATED_RATING);
        assertThat(testVendor.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testVendor.getIsVerified()).isEqualTo(UPDATED_IS_VERIFIED);
        assertThat(testVendor.getVerificationDate()).isEqualTo(UPDATED_VERIFICATION_DATE);
        assertThat(testVendor.getCommissionRate()).isEqualTo(UPDATED_COMMISSION_RATE);
        assertThat(testVendor.getBusinessType()).isEqualTo(UPDATED_BUSINESS_TYPE);
        assertThat(testVendor.getTaxNumber()).isEqualTo(UPDATED_TAX_NUMBER);
        assertThat(testVendor.getBusinessLicense()).isEqualTo(UPDATED_BUSINESS_LICENSE);
        assertThat(testVendor.getBankAccountDetails()).isEqualTo(UPDATED_BANK_ACCOUNT_DETAILS);
        assertThat(testVendor.getJoinedDate()).isEqualTo(UPDATED_JOINED_DATE);
        assertThat(testVendor.getLastActiveDate()).isEqualTo(UPDATED_LAST_ACTIVE_DATE);
    }

    @Test
    @Transactional
    void patchNonExistingVendor() throws Exception {
        int databaseSizeBeforeUpdate = vendorRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(vendorSearchRepository.findAll());
        vendor.setId(count.incrementAndGet());

        // Create the Vendor
        VendorDTO vendorDTO = vendorMapper.toDto(vendor);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restVendorMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, vendorDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(vendorDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Vendor in the database
        List<Vendor> vendorList = vendorRepository.findAll();
        assertThat(vendorList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(vendorSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchVendor() throws Exception {
        int databaseSizeBeforeUpdate = vendorRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(vendorSearchRepository.findAll());
        vendor.setId(count.incrementAndGet());

        // Create the Vendor
        VendorDTO vendorDTO = vendorMapper.toDto(vendor);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restVendorMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(vendorDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Vendor in the database
        List<Vendor> vendorList = vendorRepository.findAll();
        assertThat(vendorList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(vendorSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamVendor() throws Exception {
        int databaseSizeBeforeUpdate = vendorRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(vendorSearchRepository.findAll());
        vendor.setId(count.incrementAndGet());

        // Create the Vendor
        VendorDTO vendorDTO = vendorMapper.toDto(vendor);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restVendorMockMvc
            .perform(
                patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(TestUtil.convertObjectToJsonBytes(vendorDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the Vendor in the database
        List<Vendor> vendorList = vendorRepository.findAll();
        assertThat(vendorList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(vendorSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteVendor() throws Exception {
        // Initialize the database
        vendorRepository.saveAndFlush(vendor);
        vendorRepository.save(vendor);
        vendorSearchRepository.save(vendor);

        int databaseSizeBeforeDelete = vendorRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(vendorSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the vendor
        restVendorMockMvc
            .perform(delete(ENTITY_API_URL_ID, vendor.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<Vendor> vendorList = vendorRepository.findAll();
        assertThat(vendorList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(vendorSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchVendor() throws Exception {
        // Initialize the database
        vendor = vendorRepository.saveAndFlush(vendor);
        vendorSearchRepository.save(vendor);

        // Search the vendor
        restVendorMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + vendor.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(vendor.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].companyName").value(hasItem(DEFAULT_COMPANY_NAME)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)))
            .andExpect(jsonPath("$.[*].phone").value(hasItem(DEFAULT_PHONE)))
            .andExpect(jsonPath("$.[*].website").value(hasItem(DEFAULT_WEBSITE)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION.toString())))
            .andExpect(jsonPath("$.[*].logo").value(hasItem(DEFAULT_LOGO)))
            .andExpect(jsonPath("$.[*].rating").value(hasItem(DEFAULT_RATING.doubleValue())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].isVerified").value(hasItem(DEFAULT_IS_VERIFIED.booleanValue())))
            .andExpect(jsonPath("$.[*].verificationDate").value(hasItem(DEFAULT_VERIFICATION_DATE.toString())))
            .andExpect(jsonPath("$.[*].commissionRate").value(hasItem(DEFAULT_COMMISSION_RATE.doubleValue())))
            .andExpect(jsonPath("$.[*].businessType").value(hasItem(DEFAULT_BUSINESS_TYPE.toString())))
            .andExpect(jsonPath("$.[*].taxNumber").value(hasItem(DEFAULT_TAX_NUMBER)))
            .andExpect(jsonPath("$.[*].businessLicense").value(hasItem(DEFAULT_BUSINESS_LICENSE)))
            .andExpect(jsonPath("$.[*].bankAccountDetails").value(hasItem(DEFAULT_BANK_ACCOUNT_DETAILS)))
            .andExpect(jsonPath("$.[*].joinedDate").value(hasItem(DEFAULT_JOINED_DATE.toString())))
            .andExpect(jsonPath("$.[*].lastActiveDate").value(hasItem(DEFAULT_LAST_ACTIVE_DATE.toString())));
    }
}
