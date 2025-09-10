package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.User;
import com.ecom.domain.UserProfile;
import com.ecom.domain.enumeration.AuthMethod;
import com.ecom.domain.enumeration.AuthMethod;
import com.ecom.domain.enumeration.Gender;
import com.ecom.domain.enumeration.RegistrationSource;
import com.ecom.repository.UserProfileRepository;
import com.ecom.repository.search.UserProfileSearchRepository;
import com.ecom.service.UserProfileService;
import com.ecom.service.dto.UserProfileDTO;
import com.ecom.service.mapper.UserProfileMapper;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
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
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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
 * Integration tests for the {@link UserProfileResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class UserProfileResourceIT {

    private static final String DEFAULT_PHONE_NUMBER = "AAAAAAAAAA";
    private static final String UPDATED_PHONE_NUMBER = "BBBBBBBBBB";

    private static final String DEFAULT_ALTERNATE_EMAIL = "AAAAAAAAAA";
    private static final String UPDATED_ALTERNATE_EMAIL = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_DATE_OF_BIRTH = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATE_OF_BIRTH = LocalDate.now(ZoneId.systemDefault());

    private static final Gender DEFAULT_GENDER = Gender.MALE;
    private static final Gender UPDATED_GENDER = Gender.FEMALE;

    private static final String DEFAULT_PROFILE_PICTURE = "AAAAAAAAAA";
    private static final String UPDATED_PROFILE_PICTURE = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_EMAIL_VERIFIED = false;
    private static final Boolean UPDATED_IS_EMAIL_VERIFIED = true;

    private static final Boolean DEFAULT_IS_PHONE_VERIFIED = false;
    private static final Boolean UPDATED_IS_PHONE_VERIFIED = true;

    private static final String DEFAULT_PREFERRED_LANGUAGE = "AAAAAAAAAA";
    private static final String UPDATED_PREFERRED_LANGUAGE = "BBBBBBBBBB";

    private static final String DEFAULT_TIMEZONE = "AAAAAAAAAA";
    private static final String UPDATED_TIMEZONE = "BBBBBBBBBB";

    private static final Instant DEFAULT_LAST_LOGIN_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_LAST_LOGIN_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final String DEFAULT_PRIMARY_ROLE = "AAAAAAAAAA";
    private static final String UPDATED_PRIMARY_ROLE = "BBBBBBBBBB";

    private static final RegistrationSource DEFAULT_REGISTRATION_SOURCE = RegistrationSource.WEB;
    private static final RegistrationSource UPDATED_REGISTRATION_SOURCE = RegistrationSource.MOBILE_APP;

    private static final AuthMethod DEFAULT_PREFERRED_AUTH_METHOD = AuthMethod.EMAIL;
    private static final AuthMethod UPDATED_PREFERRED_AUTH_METHOD = AuthMethod.PHONE;

    private static final String DEFAULT_COUNTRY_CODE = "AAA";
    private static final String UPDATED_COUNTRY_CODE = "BBB";

    private static final String DEFAULT_PHONE_COUNTRY_CODE = "AAAAA";
    private static final String UPDATED_PHONE_COUNTRY_CODE = "BBBBB";

    private static final String DEFAULT_FORMATTED_PHONE_NUMBER = "AAAAAAAAAA";
    private static final String UPDATED_FORMATTED_PHONE_NUMBER = "BBBBBBBBBB";

    private static final Instant DEFAULT_PHONE_VERIFIED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_PHONE_VERIFIED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_EMAIL_VERIFIED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_EMAIL_VERIFIED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final AuthMethod DEFAULT_LAST_LOGIN_METHOD = AuthMethod.EMAIL;
    private static final AuthMethod UPDATED_LAST_LOGIN_METHOD = AuthMethod.PHONE;

    private static final Integer DEFAULT_FAILED_LOGIN_ATTEMPTS = 0;
    private static final Integer UPDATED_FAILED_LOGIN_ATTEMPTS = 1;

    private static final Instant DEFAULT_ACCOUNT_LOCKED_UNTIL = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_ACCOUNT_LOCKED_UNTIL = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Boolean DEFAULT_TWO_FACTOR_ENABLED = false;
    private static final Boolean UPDATED_TWO_FACTOR_ENABLED = true;

    private static final String DEFAULT_TWO_FACTOR_SECRET = "AAAAAAAAAA";
    private static final String UPDATED_TWO_FACTOR_SECRET = "BBBBBBBBBB";

    private static final String DEFAULT_BACKUP_CODES = "AAAAAAAAAA";
    private static final String UPDATED_BACKUP_CODES = "BBBBBBBBBB";

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_MODIFIED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_MODIFIED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/user-profiles";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/user-profiles";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Mock
    private UserProfileRepository userProfileRepositoryMock;

    @Autowired
    private UserProfileMapper userProfileMapper;

    @Mock
    private UserProfileService userProfileServiceMock;

    @Autowired
    private UserProfileSearchRepository userProfileSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restUserProfileMockMvc;

    private UserProfile userProfile;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static UserProfile createEntity(EntityManager em) {
        UserProfile userProfile = new UserProfile()
            .phoneNumber(DEFAULT_PHONE_NUMBER)
            .alternateEmail(DEFAULT_ALTERNATE_EMAIL)
            .dateOfBirth(DEFAULT_DATE_OF_BIRTH)
            .gender(DEFAULT_GENDER)
            .profilePicture(DEFAULT_PROFILE_PICTURE)
            .isEmailVerified(DEFAULT_IS_EMAIL_VERIFIED)
            .isPhoneVerified(DEFAULT_IS_PHONE_VERIFIED)
            .preferredLanguage(DEFAULT_PREFERRED_LANGUAGE)
            .timezone(DEFAULT_TIMEZONE)
            .lastLoginAt(DEFAULT_LAST_LOGIN_AT)
            .isActive(DEFAULT_IS_ACTIVE)
            .primaryRole(DEFAULT_PRIMARY_ROLE)
            .registrationSource(DEFAULT_REGISTRATION_SOURCE)
            .preferredAuthMethod(DEFAULT_PREFERRED_AUTH_METHOD)
            .countryCode(DEFAULT_COUNTRY_CODE)
            .phoneCountryCode(DEFAULT_PHONE_COUNTRY_CODE)
            .formattedPhoneNumber(DEFAULT_FORMATTED_PHONE_NUMBER)
            .phoneVerifiedAt(DEFAULT_PHONE_VERIFIED_AT)
            .emailVerifiedAt(DEFAULT_EMAIL_VERIFIED_AT)
            .lastLoginMethod(DEFAULT_LAST_LOGIN_METHOD)
            .failedLoginAttempts(DEFAULT_FAILED_LOGIN_ATTEMPTS)
            .accountLockedUntil(DEFAULT_ACCOUNT_LOCKED_UNTIL)
            .twoFactorEnabled(DEFAULT_TWO_FACTOR_ENABLED)
            .twoFactorSecret(DEFAULT_TWO_FACTOR_SECRET)
            .backupCodes(DEFAULT_BACKUP_CODES)
            .createdDate(DEFAULT_CREATED_DATE)
            .modifiedDate(DEFAULT_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        userProfile.setCreatedBy(user);
        return userProfile;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static UserProfile createUpdatedEntity(EntityManager em) {
        UserProfile userProfile = new UserProfile()
            .phoneNumber(UPDATED_PHONE_NUMBER)
            .alternateEmail(UPDATED_ALTERNATE_EMAIL)
            .dateOfBirth(UPDATED_DATE_OF_BIRTH)
            .gender(UPDATED_GENDER)
            .profilePicture(UPDATED_PROFILE_PICTURE)
            .isEmailVerified(UPDATED_IS_EMAIL_VERIFIED)
            .isPhoneVerified(UPDATED_IS_PHONE_VERIFIED)
            .preferredLanguage(UPDATED_PREFERRED_LANGUAGE)
            .timezone(UPDATED_TIMEZONE)
            .lastLoginAt(UPDATED_LAST_LOGIN_AT)
            .isActive(UPDATED_IS_ACTIVE)
            .primaryRole(UPDATED_PRIMARY_ROLE)
            .registrationSource(UPDATED_REGISTRATION_SOURCE)
            .preferredAuthMethod(UPDATED_PREFERRED_AUTH_METHOD)
            .countryCode(UPDATED_COUNTRY_CODE)
            .phoneCountryCode(UPDATED_PHONE_COUNTRY_CODE)
            .formattedPhoneNumber(UPDATED_FORMATTED_PHONE_NUMBER)
            .phoneVerifiedAt(UPDATED_PHONE_VERIFIED_AT)
            .emailVerifiedAt(UPDATED_EMAIL_VERIFIED_AT)
            .lastLoginMethod(UPDATED_LAST_LOGIN_METHOD)
            .failedLoginAttempts(UPDATED_FAILED_LOGIN_ATTEMPTS)
            .accountLockedUntil(UPDATED_ACCOUNT_LOCKED_UNTIL)
            .twoFactorEnabled(UPDATED_TWO_FACTOR_ENABLED)
            .twoFactorSecret(UPDATED_TWO_FACTOR_SECRET)
            .backupCodes(UPDATED_BACKUP_CODES)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        userProfile.setCreatedBy(user);
        return userProfile;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        userProfileSearchRepository.deleteAll();
        assertThat(userProfileSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        userProfile = createEntity(em);
    }

    @Test
    @Transactional
    void createUserProfile() throws Exception {
        int databaseSizeBeforeCreate = userProfileRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userProfileSearchRepository.findAll());
        // Create the UserProfile
        UserProfileDTO userProfileDTO = userProfileMapper.toDto(userProfile);
        restUserProfileMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(userProfileDTO))
            )
            .andExpect(status().isCreated());

        // Validate the UserProfile in the database
        List<UserProfile> userProfileList = userProfileRepository.findAll();
        assertThat(userProfileList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(userProfileSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        UserProfile testUserProfile = userProfileList.get(userProfileList.size() - 1);
        assertThat(testUserProfile.getPhoneNumber()).isEqualTo(DEFAULT_PHONE_NUMBER);
        assertThat(testUserProfile.getAlternateEmail()).isEqualTo(DEFAULT_ALTERNATE_EMAIL);
        assertThat(testUserProfile.getDateOfBirth()).isEqualTo(DEFAULT_DATE_OF_BIRTH);
        assertThat(testUserProfile.getGender()).isEqualTo(DEFAULT_GENDER);
        assertThat(testUserProfile.getProfilePicture()).isEqualTo(DEFAULT_PROFILE_PICTURE);
        assertThat(testUserProfile.getIsEmailVerified()).isEqualTo(DEFAULT_IS_EMAIL_VERIFIED);
        assertThat(testUserProfile.getIsPhoneVerified()).isEqualTo(DEFAULT_IS_PHONE_VERIFIED);
        assertThat(testUserProfile.getPreferredLanguage()).isEqualTo(DEFAULT_PREFERRED_LANGUAGE);
        assertThat(testUserProfile.getTimezone()).isEqualTo(DEFAULT_TIMEZONE);
        assertThat(testUserProfile.getLastLoginAt()).isEqualTo(DEFAULT_LAST_LOGIN_AT);
        assertThat(testUserProfile.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testUserProfile.getPrimaryRole()).isEqualTo(DEFAULT_PRIMARY_ROLE);
        assertThat(testUserProfile.getRegistrationSource()).isEqualTo(DEFAULT_REGISTRATION_SOURCE);
        assertThat(testUserProfile.getPreferredAuthMethod()).isEqualTo(DEFAULT_PREFERRED_AUTH_METHOD);
        assertThat(testUserProfile.getCountryCode()).isEqualTo(DEFAULT_COUNTRY_CODE);
        assertThat(testUserProfile.getPhoneCountryCode()).isEqualTo(DEFAULT_PHONE_COUNTRY_CODE);
        assertThat(testUserProfile.getFormattedPhoneNumber()).isEqualTo(DEFAULT_FORMATTED_PHONE_NUMBER);
        assertThat(testUserProfile.getPhoneVerifiedAt()).isEqualTo(DEFAULT_PHONE_VERIFIED_AT);
        assertThat(testUserProfile.getEmailVerifiedAt()).isEqualTo(DEFAULT_EMAIL_VERIFIED_AT);
        assertThat(testUserProfile.getLastLoginMethod()).isEqualTo(DEFAULT_LAST_LOGIN_METHOD);
        assertThat(testUserProfile.getFailedLoginAttempts()).isEqualTo(DEFAULT_FAILED_LOGIN_ATTEMPTS);
        assertThat(testUserProfile.getAccountLockedUntil()).isEqualTo(DEFAULT_ACCOUNT_LOCKED_UNTIL);
        assertThat(testUserProfile.getTwoFactorEnabled()).isEqualTo(DEFAULT_TWO_FACTOR_ENABLED);
        assertThat(testUserProfile.getTwoFactorSecret()).isEqualTo(DEFAULT_TWO_FACTOR_SECRET);
        assertThat(testUserProfile.getBackupCodes()).isEqualTo(DEFAULT_BACKUP_CODES);
        assertThat(testUserProfile.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testUserProfile.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void createUserProfileWithExistingId() throws Exception {
        // Create the UserProfile with an existing ID
        userProfile.setId(1L);
        UserProfileDTO userProfileDTO = userProfileMapper.toDto(userProfile);

        int databaseSizeBeforeCreate = userProfileRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userProfileSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restUserProfileMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(userProfileDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserProfile in the database
        List<UserProfile> userProfileList = userProfileRepository.findAll();
        assertThat(userProfileList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userProfileSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = userProfileRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userProfileSearchRepository.findAll());
        // set the field null
        userProfile.setCreatedDate(null);

        // Create the UserProfile, which fails.
        UserProfileDTO userProfileDTO = userProfileMapper.toDto(userProfile);

        restUserProfileMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(userProfileDTO))
            )
            .andExpect(status().isBadRequest());

        List<UserProfile> userProfileList = userProfileRepository.findAll();
        assertThat(userProfileList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userProfileSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllUserProfiles() throws Exception {
        // Initialize the database
        userProfileRepository.saveAndFlush(userProfile);

        // Get all the userProfileList
        restUserProfileMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(userProfile.getId().intValue())))
            .andExpect(jsonPath("$.[*].phoneNumber").value(hasItem(DEFAULT_PHONE_NUMBER)))
            .andExpect(jsonPath("$.[*].alternateEmail").value(hasItem(DEFAULT_ALTERNATE_EMAIL)))
            .andExpect(jsonPath("$.[*].dateOfBirth").value(hasItem(DEFAULT_DATE_OF_BIRTH.toString())))
            .andExpect(jsonPath("$.[*].gender").value(hasItem(DEFAULT_GENDER.toString())))
            .andExpect(jsonPath("$.[*].profilePicture").value(hasItem(DEFAULT_PROFILE_PICTURE)))
            .andExpect(jsonPath("$.[*].isEmailVerified").value(hasItem(DEFAULT_IS_EMAIL_VERIFIED.booleanValue())))
            .andExpect(jsonPath("$.[*].isPhoneVerified").value(hasItem(DEFAULT_IS_PHONE_VERIFIED.booleanValue())))
            .andExpect(jsonPath("$.[*].preferredLanguage").value(hasItem(DEFAULT_PREFERRED_LANGUAGE)))
            .andExpect(jsonPath("$.[*].timezone").value(hasItem(DEFAULT_TIMEZONE)))
            .andExpect(jsonPath("$.[*].lastLoginAt").value(hasItem(DEFAULT_LAST_LOGIN_AT.toString())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].primaryRole").value(hasItem(DEFAULT_PRIMARY_ROLE)))
            .andExpect(jsonPath("$.[*].registrationSource").value(hasItem(DEFAULT_REGISTRATION_SOURCE.toString())))
            .andExpect(jsonPath("$.[*].preferredAuthMethod").value(hasItem(DEFAULT_PREFERRED_AUTH_METHOD.toString())))
            .andExpect(jsonPath("$.[*].countryCode").value(hasItem(DEFAULT_COUNTRY_CODE)))
            .andExpect(jsonPath("$.[*].phoneCountryCode").value(hasItem(DEFAULT_PHONE_COUNTRY_CODE)))
            .andExpect(jsonPath("$.[*].formattedPhoneNumber").value(hasItem(DEFAULT_FORMATTED_PHONE_NUMBER)))
            .andExpect(jsonPath("$.[*].phoneVerifiedAt").value(hasItem(DEFAULT_PHONE_VERIFIED_AT.toString())))
            .andExpect(jsonPath("$.[*].emailVerifiedAt").value(hasItem(DEFAULT_EMAIL_VERIFIED_AT.toString())))
            .andExpect(jsonPath("$.[*].lastLoginMethod").value(hasItem(DEFAULT_LAST_LOGIN_METHOD.toString())))
            .andExpect(jsonPath("$.[*].failedLoginAttempts").value(hasItem(DEFAULT_FAILED_LOGIN_ATTEMPTS)))
            .andExpect(jsonPath("$.[*].accountLockedUntil").value(hasItem(DEFAULT_ACCOUNT_LOCKED_UNTIL.toString())))
            .andExpect(jsonPath("$.[*].twoFactorEnabled").value(hasItem(DEFAULT_TWO_FACTOR_ENABLED.booleanValue())))
            .andExpect(jsonPath("$.[*].twoFactorSecret").value(hasItem(DEFAULT_TWO_FACTOR_SECRET)))
            .andExpect(jsonPath("$.[*].backupCodes").value(hasItem(DEFAULT_BACKUP_CODES)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllUserProfilesWithEagerRelationshipsIsEnabled() throws Exception {
        when(userProfileServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restUserProfileMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(userProfileServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllUserProfilesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(userProfileServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restUserProfileMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(userProfileRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getUserProfile() throws Exception {
        // Initialize the database
        userProfileRepository.saveAndFlush(userProfile);

        // Get the userProfile
        restUserProfileMockMvc
            .perform(get(ENTITY_API_URL_ID, userProfile.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(userProfile.getId().intValue()))
            .andExpect(jsonPath("$.phoneNumber").value(DEFAULT_PHONE_NUMBER))
            .andExpect(jsonPath("$.alternateEmail").value(DEFAULT_ALTERNATE_EMAIL))
            .andExpect(jsonPath("$.dateOfBirth").value(DEFAULT_DATE_OF_BIRTH.toString()))
            .andExpect(jsonPath("$.gender").value(DEFAULT_GENDER.toString()))
            .andExpect(jsonPath("$.profilePicture").value(DEFAULT_PROFILE_PICTURE))
            .andExpect(jsonPath("$.isEmailVerified").value(DEFAULT_IS_EMAIL_VERIFIED.booleanValue()))
            .andExpect(jsonPath("$.isPhoneVerified").value(DEFAULT_IS_PHONE_VERIFIED.booleanValue()))
            .andExpect(jsonPath("$.preferredLanguage").value(DEFAULT_PREFERRED_LANGUAGE))
            .andExpect(jsonPath("$.timezone").value(DEFAULT_TIMEZONE))
            .andExpect(jsonPath("$.lastLoginAt").value(DEFAULT_LAST_LOGIN_AT.toString()))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.primaryRole").value(DEFAULT_PRIMARY_ROLE))
            .andExpect(jsonPath("$.registrationSource").value(DEFAULT_REGISTRATION_SOURCE.toString()))
            .andExpect(jsonPath("$.preferredAuthMethod").value(DEFAULT_PREFERRED_AUTH_METHOD.toString()))
            .andExpect(jsonPath("$.countryCode").value(DEFAULT_COUNTRY_CODE))
            .andExpect(jsonPath("$.phoneCountryCode").value(DEFAULT_PHONE_COUNTRY_CODE))
            .andExpect(jsonPath("$.formattedPhoneNumber").value(DEFAULT_FORMATTED_PHONE_NUMBER))
            .andExpect(jsonPath("$.phoneVerifiedAt").value(DEFAULT_PHONE_VERIFIED_AT.toString()))
            .andExpect(jsonPath("$.emailVerifiedAt").value(DEFAULT_EMAIL_VERIFIED_AT.toString()))
            .andExpect(jsonPath("$.lastLoginMethod").value(DEFAULT_LAST_LOGIN_METHOD.toString()))
            .andExpect(jsonPath("$.failedLoginAttempts").value(DEFAULT_FAILED_LOGIN_ATTEMPTS))
            .andExpect(jsonPath("$.accountLockedUntil").value(DEFAULT_ACCOUNT_LOCKED_UNTIL.toString()))
            .andExpect(jsonPath("$.twoFactorEnabled").value(DEFAULT_TWO_FACTOR_ENABLED.booleanValue()))
            .andExpect(jsonPath("$.twoFactorSecret").value(DEFAULT_TWO_FACTOR_SECRET))
            .andExpect(jsonPath("$.backupCodes").value(DEFAULT_BACKUP_CODES))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.modifiedDate").value(DEFAULT_MODIFIED_DATE.toString()));
    }

    @Test
    @Transactional
    void getNonExistingUserProfile() throws Exception {
        // Get the userProfile
        restUserProfileMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingUserProfile() throws Exception {
        // Initialize the database
        userProfileRepository.saveAndFlush(userProfile);

        int databaseSizeBeforeUpdate = userProfileRepository.findAll().size();
        userProfileSearchRepository.save(userProfile);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userProfileSearchRepository.findAll());

        // Update the userProfile
        UserProfile updatedUserProfile = userProfileRepository.findById(userProfile.getId()).get();
        // Disconnect from session so that the updates on updatedUserProfile are not directly saved in db
        em.detach(updatedUserProfile);
        updatedUserProfile
            .phoneNumber(UPDATED_PHONE_NUMBER)
            .alternateEmail(UPDATED_ALTERNATE_EMAIL)
            .dateOfBirth(UPDATED_DATE_OF_BIRTH)
            .gender(UPDATED_GENDER)
            .profilePicture(UPDATED_PROFILE_PICTURE)
            .isEmailVerified(UPDATED_IS_EMAIL_VERIFIED)
            .isPhoneVerified(UPDATED_IS_PHONE_VERIFIED)
            .preferredLanguage(UPDATED_PREFERRED_LANGUAGE)
            .timezone(UPDATED_TIMEZONE)
            .lastLoginAt(UPDATED_LAST_LOGIN_AT)
            .isActive(UPDATED_IS_ACTIVE)
            .primaryRole(UPDATED_PRIMARY_ROLE)
            .registrationSource(UPDATED_REGISTRATION_SOURCE)
            .preferredAuthMethod(UPDATED_PREFERRED_AUTH_METHOD)
            .countryCode(UPDATED_COUNTRY_CODE)
            .phoneCountryCode(UPDATED_PHONE_COUNTRY_CODE)
            .formattedPhoneNumber(UPDATED_FORMATTED_PHONE_NUMBER)
            .phoneVerifiedAt(UPDATED_PHONE_VERIFIED_AT)
            .emailVerifiedAt(UPDATED_EMAIL_VERIFIED_AT)
            .lastLoginMethod(UPDATED_LAST_LOGIN_METHOD)
            .failedLoginAttempts(UPDATED_FAILED_LOGIN_ATTEMPTS)
            .accountLockedUntil(UPDATED_ACCOUNT_LOCKED_UNTIL)
            .twoFactorEnabled(UPDATED_TWO_FACTOR_ENABLED)
            .twoFactorSecret(UPDATED_TWO_FACTOR_SECRET)
            .backupCodes(UPDATED_BACKUP_CODES)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        UserProfileDTO userProfileDTO = userProfileMapper.toDto(updatedUserProfile);

        restUserProfileMockMvc
            .perform(
                put(ENTITY_API_URL_ID, userProfileDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(userProfileDTO))
            )
            .andExpect(status().isOk());

        // Validate the UserProfile in the database
        List<UserProfile> userProfileList = userProfileRepository.findAll();
        assertThat(userProfileList).hasSize(databaseSizeBeforeUpdate);
        UserProfile testUserProfile = userProfileList.get(userProfileList.size() - 1);
        assertThat(testUserProfile.getPhoneNumber()).isEqualTo(UPDATED_PHONE_NUMBER);
        assertThat(testUserProfile.getAlternateEmail()).isEqualTo(UPDATED_ALTERNATE_EMAIL);
        assertThat(testUserProfile.getDateOfBirth()).isEqualTo(UPDATED_DATE_OF_BIRTH);
        assertThat(testUserProfile.getGender()).isEqualTo(UPDATED_GENDER);
        assertThat(testUserProfile.getProfilePicture()).isEqualTo(UPDATED_PROFILE_PICTURE);
        assertThat(testUserProfile.getIsEmailVerified()).isEqualTo(UPDATED_IS_EMAIL_VERIFIED);
        assertThat(testUserProfile.getIsPhoneVerified()).isEqualTo(UPDATED_IS_PHONE_VERIFIED);
        assertThat(testUserProfile.getPreferredLanguage()).isEqualTo(UPDATED_PREFERRED_LANGUAGE);
        assertThat(testUserProfile.getTimezone()).isEqualTo(UPDATED_TIMEZONE);
        assertThat(testUserProfile.getLastLoginAt()).isEqualTo(UPDATED_LAST_LOGIN_AT);
        assertThat(testUserProfile.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testUserProfile.getPrimaryRole()).isEqualTo(UPDATED_PRIMARY_ROLE);
        assertThat(testUserProfile.getRegistrationSource()).isEqualTo(UPDATED_REGISTRATION_SOURCE);
        assertThat(testUserProfile.getPreferredAuthMethod()).isEqualTo(UPDATED_PREFERRED_AUTH_METHOD);
        assertThat(testUserProfile.getCountryCode()).isEqualTo(UPDATED_COUNTRY_CODE);
        assertThat(testUserProfile.getPhoneCountryCode()).isEqualTo(UPDATED_PHONE_COUNTRY_CODE);
        assertThat(testUserProfile.getFormattedPhoneNumber()).isEqualTo(UPDATED_FORMATTED_PHONE_NUMBER);
        assertThat(testUserProfile.getPhoneVerifiedAt()).isEqualTo(UPDATED_PHONE_VERIFIED_AT);
        assertThat(testUserProfile.getEmailVerifiedAt()).isEqualTo(UPDATED_EMAIL_VERIFIED_AT);
        assertThat(testUserProfile.getLastLoginMethod()).isEqualTo(UPDATED_LAST_LOGIN_METHOD);
        assertThat(testUserProfile.getFailedLoginAttempts()).isEqualTo(UPDATED_FAILED_LOGIN_ATTEMPTS);
        assertThat(testUserProfile.getAccountLockedUntil()).isEqualTo(UPDATED_ACCOUNT_LOCKED_UNTIL);
        assertThat(testUserProfile.getTwoFactorEnabled()).isEqualTo(UPDATED_TWO_FACTOR_ENABLED);
        assertThat(testUserProfile.getTwoFactorSecret()).isEqualTo(UPDATED_TWO_FACTOR_SECRET);
        assertThat(testUserProfile.getBackupCodes()).isEqualTo(UPDATED_BACKUP_CODES);
        assertThat(testUserProfile.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testUserProfile.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(userProfileSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<UserProfile> userProfileSearchList = IterableUtils.toList(userProfileSearchRepository.findAll());
                UserProfile testUserProfileSearch = userProfileSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testUserProfileSearch.getPhoneNumber()).isEqualTo(UPDATED_PHONE_NUMBER);
                assertThat(testUserProfileSearch.getAlternateEmail()).isEqualTo(UPDATED_ALTERNATE_EMAIL);
                assertThat(testUserProfileSearch.getDateOfBirth()).isEqualTo(UPDATED_DATE_OF_BIRTH);
                assertThat(testUserProfileSearch.getGender()).isEqualTo(UPDATED_GENDER);
                assertThat(testUserProfileSearch.getProfilePicture()).isEqualTo(UPDATED_PROFILE_PICTURE);
                assertThat(testUserProfileSearch.getIsEmailVerified()).isEqualTo(UPDATED_IS_EMAIL_VERIFIED);
                assertThat(testUserProfileSearch.getIsPhoneVerified()).isEqualTo(UPDATED_IS_PHONE_VERIFIED);
                assertThat(testUserProfileSearch.getPreferredLanguage()).isEqualTo(UPDATED_PREFERRED_LANGUAGE);
                assertThat(testUserProfileSearch.getTimezone()).isEqualTo(UPDATED_TIMEZONE);
                assertThat(testUserProfileSearch.getLastLoginAt()).isEqualTo(UPDATED_LAST_LOGIN_AT);
                assertThat(testUserProfileSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testUserProfileSearch.getPrimaryRole()).isEqualTo(UPDATED_PRIMARY_ROLE);
                assertThat(testUserProfileSearch.getRegistrationSource()).isEqualTo(UPDATED_REGISTRATION_SOURCE);
                assertThat(testUserProfileSearch.getPreferredAuthMethod()).isEqualTo(UPDATED_PREFERRED_AUTH_METHOD);
                assertThat(testUserProfileSearch.getCountryCode()).isEqualTo(UPDATED_COUNTRY_CODE);
                assertThat(testUserProfileSearch.getPhoneCountryCode()).isEqualTo(UPDATED_PHONE_COUNTRY_CODE);
                assertThat(testUserProfileSearch.getFormattedPhoneNumber()).isEqualTo(UPDATED_FORMATTED_PHONE_NUMBER);
                assertThat(testUserProfileSearch.getPhoneVerifiedAt()).isEqualTo(UPDATED_PHONE_VERIFIED_AT);
                assertThat(testUserProfileSearch.getEmailVerifiedAt()).isEqualTo(UPDATED_EMAIL_VERIFIED_AT);
                assertThat(testUserProfileSearch.getLastLoginMethod()).isEqualTo(UPDATED_LAST_LOGIN_METHOD);
                assertThat(testUserProfileSearch.getFailedLoginAttempts()).isEqualTo(UPDATED_FAILED_LOGIN_ATTEMPTS);
                assertThat(testUserProfileSearch.getAccountLockedUntil()).isEqualTo(UPDATED_ACCOUNT_LOCKED_UNTIL);
                assertThat(testUserProfileSearch.getTwoFactorEnabled()).isEqualTo(UPDATED_TWO_FACTOR_ENABLED);
                assertThat(testUserProfileSearch.getTwoFactorSecret()).isEqualTo(UPDATED_TWO_FACTOR_SECRET);
                assertThat(testUserProfileSearch.getBackupCodes()).isEqualTo(UPDATED_BACKUP_CODES);
                assertThat(testUserProfileSearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testUserProfileSearch.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
            });
    }

    @Test
    @Transactional
    void putNonExistingUserProfile() throws Exception {
        int databaseSizeBeforeUpdate = userProfileRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userProfileSearchRepository.findAll());
        userProfile.setId(count.incrementAndGet());

        // Create the UserProfile
        UserProfileDTO userProfileDTO = userProfileMapper.toDto(userProfile);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restUserProfileMockMvc
            .perform(
                put(ENTITY_API_URL_ID, userProfileDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(userProfileDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserProfile in the database
        List<UserProfile> userProfileList = userProfileRepository.findAll();
        assertThat(userProfileList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userProfileSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchUserProfile() throws Exception {
        int databaseSizeBeforeUpdate = userProfileRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userProfileSearchRepository.findAll());
        userProfile.setId(count.incrementAndGet());

        // Create the UserProfile
        UserProfileDTO userProfileDTO = userProfileMapper.toDto(userProfile);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserProfileMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(userProfileDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserProfile in the database
        List<UserProfile> userProfileList = userProfileRepository.findAll();
        assertThat(userProfileList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userProfileSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamUserProfile() throws Exception {
        int databaseSizeBeforeUpdate = userProfileRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userProfileSearchRepository.findAll());
        userProfile.setId(count.incrementAndGet());

        // Create the UserProfile
        UserProfileDTO userProfileDTO = userProfileMapper.toDto(userProfile);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserProfileMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(userProfileDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the UserProfile in the database
        List<UserProfile> userProfileList = userProfileRepository.findAll();
        assertThat(userProfileList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userProfileSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateUserProfileWithPatch() throws Exception {
        // Initialize the database
        userProfileRepository.saveAndFlush(userProfile);

        int databaseSizeBeforeUpdate = userProfileRepository.findAll().size();

        // Update the userProfile using partial update
        UserProfile partialUpdatedUserProfile = new UserProfile();
        partialUpdatedUserProfile.setId(userProfile.getId());

        partialUpdatedUserProfile
            .alternateEmail(UPDATED_ALTERNATE_EMAIL)
            .dateOfBirth(UPDATED_DATE_OF_BIRTH)
            .profilePicture(UPDATED_PROFILE_PICTURE)
            .preferredLanguage(UPDATED_PREFERRED_LANGUAGE)
            .timezone(UPDATED_TIMEZONE)
            .lastLoginAt(UPDATED_LAST_LOGIN_AT)
            .primaryRole(UPDATED_PRIMARY_ROLE)
            .preferredAuthMethod(UPDATED_PREFERRED_AUTH_METHOD)
            .phoneCountryCode(UPDATED_PHONE_COUNTRY_CODE)
            .emailVerifiedAt(UPDATED_EMAIL_VERIFIED_AT)
            .twoFactorEnabled(UPDATED_TWO_FACTOR_ENABLED)
            .backupCodes(UPDATED_BACKUP_CODES)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restUserProfileMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedUserProfile.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedUserProfile))
            )
            .andExpect(status().isOk());

        // Validate the UserProfile in the database
        List<UserProfile> userProfileList = userProfileRepository.findAll();
        assertThat(userProfileList).hasSize(databaseSizeBeforeUpdate);
        UserProfile testUserProfile = userProfileList.get(userProfileList.size() - 1);
        assertThat(testUserProfile.getPhoneNumber()).isEqualTo(DEFAULT_PHONE_NUMBER);
        assertThat(testUserProfile.getAlternateEmail()).isEqualTo(UPDATED_ALTERNATE_EMAIL);
        assertThat(testUserProfile.getDateOfBirth()).isEqualTo(UPDATED_DATE_OF_BIRTH);
        assertThat(testUserProfile.getGender()).isEqualTo(DEFAULT_GENDER);
        assertThat(testUserProfile.getProfilePicture()).isEqualTo(UPDATED_PROFILE_PICTURE);
        assertThat(testUserProfile.getIsEmailVerified()).isEqualTo(DEFAULT_IS_EMAIL_VERIFIED);
        assertThat(testUserProfile.getIsPhoneVerified()).isEqualTo(DEFAULT_IS_PHONE_VERIFIED);
        assertThat(testUserProfile.getPreferredLanguage()).isEqualTo(UPDATED_PREFERRED_LANGUAGE);
        assertThat(testUserProfile.getTimezone()).isEqualTo(UPDATED_TIMEZONE);
        assertThat(testUserProfile.getLastLoginAt()).isEqualTo(UPDATED_LAST_LOGIN_AT);
        assertThat(testUserProfile.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testUserProfile.getPrimaryRole()).isEqualTo(UPDATED_PRIMARY_ROLE);
        assertThat(testUserProfile.getRegistrationSource()).isEqualTo(DEFAULT_REGISTRATION_SOURCE);
        assertThat(testUserProfile.getPreferredAuthMethod()).isEqualTo(UPDATED_PREFERRED_AUTH_METHOD);
        assertThat(testUserProfile.getCountryCode()).isEqualTo(DEFAULT_COUNTRY_CODE);
        assertThat(testUserProfile.getPhoneCountryCode()).isEqualTo(UPDATED_PHONE_COUNTRY_CODE);
        assertThat(testUserProfile.getFormattedPhoneNumber()).isEqualTo(DEFAULT_FORMATTED_PHONE_NUMBER);
        assertThat(testUserProfile.getPhoneVerifiedAt()).isEqualTo(DEFAULT_PHONE_VERIFIED_AT);
        assertThat(testUserProfile.getEmailVerifiedAt()).isEqualTo(UPDATED_EMAIL_VERIFIED_AT);
        assertThat(testUserProfile.getLastLoginMethod()).isEqualTo(DEFAULT_LAST_LOGIN_METHOD);
        assertThat(testUserProfile.getFailedLoginAttempts()).isEqualTo(DEFAULT_FAILED_LOGIN_ATTEMPTS);
        assertThat(testUserProfile.getAccountLockedUntil()).isEqualTo(DEFAULT_ACCOUNT_LOCKED_UNTIL);
        assertThat(testUserProfile.getTwoFactorEnabled()).isEqualTo(UPDATED_TWO_FACTOR_ENABLED);
        assertThat(testUserProfile.getTwoFactorSecret()).isEqualTo(DEFAULT_TWO_FACTOR_SECRET);
        assertThat(testUserProfile.getBackupCodes()).isEqualTo(UPDATED_BACKUP_CODES);
        assertThat(testUserProfile.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testUserProfile.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void fullUpdateUserProfileWithPatch() throws Exception {
        // Initialize the database
        userProfileRepository.saveAndFlush(userProfile);

        int databaseSizeBeforeUpdate = userProfileRepository.findAll().size();

        // Update the userProfile using partial update
        UserProfile partialUpdatedUserProfile = new UserProfile();
        partialUpdatedUserProfile.setId(userProfile.getId());

        partialUpdatedUserProfile
            .phoneNumber(UPDATED_PHONE_NUMBER)
            .alternateEmail(UPDATED_ALTERNATE_EMAIL)
            .dateOfBirth(UPDATED_DATE_OF_BIRTH)
            .gender(UPDATED_GENDER)
            .profilePicture(UPDATED_PROFILE_PICTURE)
            .isEmailVerified(UPDATED_IS_EMAIL_VERIFIED)
            .isPhoneVerified(UPDATED_IS_PHONE_VERIFIED)
            .preferredLanguage(UPDATED_PREFERRED_LANGUAGE)
            .timezone(UPDATED_TIMEZONE)
            .lastLoginAt(UPDATED_LAST_LOGIN_AT)
            .isActive(UPDATED_IS_ACTIVE)
            .primaryRole(UPDATED_PRIMARY_ROLE)
            .registrationSource(UPDATED_REGISTRATION_SOURCE)
            .preferredAuthMethod(UPDATED_PREFERRED_AUTH_METHOD)
            .countryCode(UPDATED_COUNTRY_CODE)
            .phoneCountryCode(UPDATED_PHONE_COUNTRY_CODE)
            .formattedPhoneNumber(UPDATED_FORMATTED_PHONE_NUMBER)
            .phoneVerifiedAt(UPDATED_PHONE_VERIFIED_AT)
            .emailVerifiedAt(UPDATED_EMAIL_VERIFIED_AT)
            .lastLoginMethod(UPDATED_LAST_LOGIN_METHOD)
            .failedLoginAttempts(UPDATED_FAILED_LOGIN_ATTEMPTS)
            .accountLockedUntil(UPDATED_ACCOUNT_LOCKED_UNTIL)
            .twoFactorEnabled(UPDATED_TWO_FACTOR_ENABLED)
            .twoFactorSecret(UPDATED_TWO_FACTOR_SECRET)
            .backupCodes(UPDATED_BACKUP_CODES)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restUserProfileMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedUserProfile.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedUserProfile))
            )
            .andExpect(status().isOk());

        // Validate the UserProfile in the database
        List<UserProfile> userProfileList = userProfileRepository.findAll();
        assertThat(userProfileList).hasSize(databaseSizeBeforeUpdate);
        UserProfile testUserProfile = userProfileList.get(userProfileList.size() - 1);
        assertThat(testUserProfile.getPhoneNumber()).isEqualTo(UPDATED_PHONE_NUMBER);
        assertThat(testUserProfile.getAlternateEmail()).isEqualTo(UPDATED_ALTERNATE_EMAIL);
        assertThat(testUserProfile.getDateOfBirth()).isEqualTo(UPDATED_DATE_OF_BIRTH);
        assertThat(testUserProfile.getGender()).isEqualTo(UPDATED_GENDER);
        assertThat(testUserProfile.getProfilePicture()).isEqualTo(UPDATED_PROFILE_PICTURE);
        assertThat(testUserProfile.getIsEmailVerified()).isEqualTo(UPDATED_IS_EMAIL_VERIFIED);
        assertThat(testUserProfile.getIsPhoneVerified()).isEqualTo(UPDATED_IS_PHONE_VERIFIED);
        assertThat(testUserProfile.getPreferredLanguage()).isEqualTo(UPDATED_PREFERRED_LANGUAGE);
        assertThat(testUserProfile.getTimezone()).isEqualTo(UPDATED_TIMEZONE);
        assertThat(testUserProfile.getLastLoginAt()).isEqualTo(UPDATED_LAST_LOGIN_AT);
        assertThat(testUserProfile.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testUserProfile.getPrimaryRole()).isEqualTo(UPDATED_PRIMARY_ROLE);
        assertThat(testUserProfile.getRegistrationSource()).isEqualTo(UPDATED_REGISTRATION_SOURCE);
        assertThat(testUserProfile.getPreferredAuthMethod()).isEqualTo(UPDATED_PREFERRED_AUTH_METHOD);
        assertThat(testUserProfile.getCountryCode()).isEqualTo(UPDATED_COUNTRY_CODE);
        assertThat(testUserProfile.getPhoneCountryCode()).isEqualTo(UPDATED_PHONE_COUNTRY_CODE);
        assertThat(testUserProfile.getFormattedPhoneNumber()).isEqualTo(UPDATED_FORMATTED_PHONE_NUMBER);
        assertThat(testUserProfile.getPhoneVerifiedAt()).isEqualTo(UPDATED_PHONE_VERIFIED_AT);
        assertThat(testUserProfile.getEmailVerifiedAt()).isEqualTo(UPDATED_EMAIL_VERIFIED_AT);
        assertThat(testUserProfile.getLastLoginMethod()).isEqualTo(UPDATED_LAST_LOGIN_METHOD);
        assertThat(testUserProfile.getFailedLoginAttempts()).isEqualTo(UPDATED_FAILED_LOGIN_ATTEMPTS);
        assertThat(testUserProfile.getAccountLockedUntil()).isEqualTo(UPDATED_ACCOUNT_LOCKED_UNTIL);
        assertThat(testUserProfile.getTwoFactorEnabled()).isEqualTo(UPDATED_TWO_FACTOR_ENABLED);
        assertThat(testUserProfile.getTwoFactorSecret()).isEqualTo(UPDATED_TWO_FACTOR_SECRET);
        assertThat(testUserProfile.getBackupCodes()).isEqualTo(UPDATED_BACKUP_CODES);
        assertThat(testUserProfile.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testUserProfile.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void patchNonExistingUserProfile() throws Exception {
        int databaseSizeBeforeUpdate = userProfileRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userProfileSearchRepository.findAll());
        userProfile.setId(count.incrementAndGet());

        // Create the UserProfile
        UserProfileDTO userProfileDTO = userProfileMapper.toDto(userProfile);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restUserProfileMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, userProfileDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(userProfileDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserProfile in the database
        List<UserProfile> userProfileList = userProfileRepository.findAll();
        assertThat(userProfileList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userProfileSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchUserProfile() throws Exception {
        int databaseSizeBeforeUpdate = userProfileRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userProfileSearchRepository.findAll());
        userProfile.setId(count.incrementAndGet());

        // Create the UserProfile
        UserProfileDTO userProfileDTO = userProfileMapper.toDto(userProfile);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserProfileMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(userProfileDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserProfile in the database
        List<UserProfile> userProfileList = userProfileRepository.findAll();
        assertThat(userProfileList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userProfileSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamUserProfile() throws Exception {
        int databaseSizeBeforeUpdate = userProfileRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userProfileSearchRepository.findAll());
        userProfile.setId(count.incrementAndGet());

        // Create the UserProfile
        UserProfileDTO userProfileDTO = userProfileMapper.toDto(userProfile);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserProfileMockMvc
            .perform(
                patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(TestUtil.convertObjectToJsonBytes(userProfileDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the UserProfile in the database
        List<UserProfile> userProfileList = userProfileRepository.findAll();
        assertThat(userProfileList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userProfileSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteUserProfile() throws Exception {
        // Initialize the database
        userProfileRepository.saveAndFlush(userProfile);
        userProfileRepository.save(userProfile);
        userProfileSearchRepository.save(userProfile);

        int databaseSizeBeforeDelete = userProfileRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userProfileSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the userProfile
        restUserProfileMockMvc
            .perform(delete(ENTITY_API_URL_ID, userProfile.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<UserProfile> userProfileList = userProfileRepository.findAll();
        assertThat(userProfileList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userProfileSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchUserProfile() throws Exception {
        // Initialize the database
        userProfile = userProfileRepository.saveAndFlush(userProfile);
        userProfileSearchRepository.save(userProfile);

        // Search the userProfile
        restUserProfileMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + userProfile.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(userProfile.getId().intValue())))
            .andExpect(jsonPath("$.[*].phoneNumber").value(hasItem(DEFAULT_PHONE_NUMBER)))
            .andExpect(jsonPath("$.[*].alternateEmail").value(hasItem(DEFAULT_ALTERNATE_EMAIL)))
            .andExpect(jsonPath("$.[*].dateOfBirth").value(hasItem(DEFAULT_DATE_OF_BIRTH.toString())))
            .andExpect(jsonPath("$.[*].gender").value(hasItem(DEFAULT_GENDER.toString())))
            .andExpect(jsonPath("$.[*].profilePicture").value(hasItem(DEFAULT_PROFILE_PICTURE)))
            .andExpect(jsonPath("$.[*].isEmailVerified").value(hasItem(DEFAULT_IS_EMAIL_VERIFIED.booleanValue())))
            .andExpect(jsonPath("$.[*].isPhoneVerified").value(hasItem(DEFAULT_IS_PHONE_VERIFIED.booleanValue())))
            .andExpect(jsonPath("$.[*].preferredLanguage").value(hasItem(DEFAULT_PREFERRED_LANGUAGE)))
            .andExpect(jsonPath("$.[*].timezone").value(hasItem(DEFAULT_TIMEZONE)))
            .andExpect(jsonPath("$.[*].lastLoginAt").value(hasItem(DEFAULT_LAST_LOGIN_AT.toString())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].primaryRole").value(hasItem(DEFAULT_PRIMARY_ROLE)))
            .andExpect(jsonPath("$.[*].registrationSource").value(hasItem(DEFAULT_REGISTRATION_SOURCE.toString())))
            .andExpect(jsonPath("$.[*].preferredAuthMethod").value(hasItem(DEFAULT_PREFERRED_AUTH_METHOD.toString())))
            .andExpect(jsonPath("$.[*].countryCode").value(hasItem(DEFAULT_COUNTRY_CODE)))
            .andExpect(jsonPath("$.[*].phoneCountryCode").value(hasItem(DEFAULT_PHONE_COUNTRY_CODE)))
            .andExpect(jsonPath("$.[*].formattedPhoneNumber").value(hasItem(DEFAULT_FORMATTED_PHONE_NUMBER)))
            .andExpect(jsonPath("$.[*].phoneVerifiedAt").value(hasItem(DEFAULT_PHONE_VERIFIED_AT.toString())))
            .andExpect(jsonPath("$.[*].emailVerifiedAt").value(hasItem(DEFAULT_EMAIL_VERIFIED_AT.toString())))
            .andExpect(jsonPath("$.[*].lastLoginMethod").value(hasItem(DEFAULT_LAST_LOGIN_METHOD.toString())))
            .andExpect(jsonPath("$.[*].failedLoginAttempts").value(hasItem(DEFAULT_FAILED_LOGIN_ATTEMPTS)))
            .andExpect(jsonPath("$.[*].accountLockedUntil").value(hasItem(DEFAULT_ACCOUNT_LOCKED_UNTIL.toString())))
            .andExpect(jsonPath("$.[*].twoFactorEnabled").value(hasItem(DEFAULT_TWO_FACTOR_ENABLED.booleanValue())))
            .andExpect(jsonPath("$.[*].twoFactorSecret").value(hasItem(DEFAULT_TWO_FACTOR_SECRET)))
            .andExpect(jsonPath("$.[*].backupCodes").value(hasItem(DEFAULT_BACKUP_CODES)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }
}
