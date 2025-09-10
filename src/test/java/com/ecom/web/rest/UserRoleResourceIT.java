package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.User;
import com.ecom.domain.UserRole;
import com.ecom.domain.enumeration.AssignmentSource;
import com.ecom.repository.UserRoleRepository;
import com.ecom.repository.search.UserRoleSearchRepository;
import com.ecom.service.dto.UserRoleDTO;
import com.ecom.service.mapper.UserRoleMapper;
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
 * Integration tests for the {@link UserRoleResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class UserRoleResourceIT {

    private static final Instant DEFAULT_ASSIGNED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_ASSIGNED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final Integer DEFAULT_PRIORITY = 1;
    private static final Integer UPDATED_PRIORITY = 2;

    private static final Instant DEFAULT_EXPIRES_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_EXPIRES_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_SUSPENDED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_SUSPENDED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_SUSPENSION_REASON = "AAAAAAAAAA";
    private static final String UPDATED_SUSPENSION_REASON = "BBBBBBBBBB";

    private static final String DEFAULT_NOTES = "AAAAAAAAAA";
    private static final String UPDATED_NOTES = "BBBBBBBBBB";

    private static final AssignmentSource DEFAULT_SOURCE = AssignmentSource.ADMIN_ASSIGNED;
    private static final AssignmentSource UPDATED_SOURCE = AssignmentSource.SELF_REGISTERED;

    private static final Instant DEFAULT_APPROVED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_APPROVED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_REVOKED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_REVOKED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_REVOCATION_REASON = "AAAAAAAAAA";
    private static final String UPDATED_REVOCATION_REASON = "BBBBBBBBBB";

    private static final String DEFAULT_METADATA = "AAAAAAAAAA";
    private static final String UPDATED_METADATA = "BBBBBBBBBB";

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_MODIFIED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_MODIFIED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/user-roles";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/user-roles";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Autowired
    private UserRoleSearchRepository userRoleSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restUserRoleMockMvc;

    private UserRole userRole;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static UserRole createEntity(EntityManager em) {
        UserRole userRole = new UserRole()
            .assignedAt(DEFAULT_ASSIGNED_AT)
            .isActive(DEFAULT_IS_ACTIVE)
            .priority(DEFAULT_PRIORITY)
            .expiresAt(DEFAULT_EXPIRES_AT)
            .suspendedAt(DEFAULT_SUSPENDED_AT)
            .suspensionReason(DEFAULT_SUSPENSION_REASON)
            .notes(DEFAULT_NOTES)
            .source(DEFAULT_SOURCE)
            .approvedAt(DEFAULT_APPROVED_AT)
            .revokedAt(DEFAULT_REVOKED_AT)
            .revocationReason(DEFAULT_REVOCATION_REASON)
            .metadata(DEFAULT_METADATA)
            .createdDate(DEFAULT_CREATED_DATE)
            .modifiedDate(DEFAULT_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        userRole.setCreatedBy(user);
        return userRole;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static UserRole createUpdatedEntity(EntityManager em) {
        UserRole userRole = new UserRole()
            .assignedAt(UPDATED_ASSIGNED_AT)
            .isActive(UPDATED_IS_ACTIVE)
            .priority(UPDATED_PRIORITY)
            .expiresAt(UPDATED_EXPIRES_AT)
            .suspendedAt(UPDATED_SUSPENDED_AT)
            .suspensionReason(UPDATED_SUSPENSION_REASON)
            .notes(UPDATED_NOTES)
            .source(UPDATED_SOURCE)
            .approvedAt(UPDATED_APPROVED_AT)
            .revokedAt(UPDATED_REVOKED_AT)
            .revocationReason(UPDATED_REVOCATION_REASON)
            .metadata(UPDATED_METADATA)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        userRole.setCreatedBy(user);
        return userRole;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        userRoleSearchRepository.deleteAll();
        assertThat(userRoleSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        userRole = createEntity(em);
    }

    @Test
    @Transactional
    void createUserRole() throws Exception {
        int databaseSizeBeforeCreate = userRoleRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userRoleSearchRepository.findAll());
        // Create the UserRole
        UserRoleDTO userRoleDTO = userRoleMapper.toDto(userRole);
        restUserRoleMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(userRoleDTO)))
            .andExpect(status().isCreated());

        // Validate the UserRole in the database
        List<UserRole> userRoleList = userRoleRepository.findAll();
        assertThat(userRoleList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(userRoleSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        UserRole testUserRole = userRoleList.get(userRoleList.size() - 1);
        assertThat(testUserRole.getAssignedAt()).isEqualTo(DEFAULT_ASSIGNED_AT);
        assertThat(testUserRole.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testUserRole.getPriority()).isEqualTo(DEFAULT_PRIORITY);
        assertThat(testUserRole.getExpiresAt()).isEqualTo(DEFAULT_EXPIRES_AT);
        assertThat(testUserRole.getSuspendedAt()).isEqualTo(DEFAULT_SUSPENDED_AT);
        assertThat(testUserRole.getSuspensionReason()).isEqualTo(DEFAULT_SUSPENSION_REASON);
        assertThat(testUserRole.getNotes()).isEqualTo(DEFAULT_NOTES);
        assertThat(testUserRole.getSource()).isEqualTo(DEFAULT_SOURCE);
        assertThat(testUserRole.getApprovedAt()).isEqualTo(DEFAULT_APPROVED_AT);
        assertThat(testUserRole.getRevokedAt()).isEqualTo(DEFAULT_REVOKED_AT);
        assertThat(testUserRole.getRevocationReason()).isEqualTo(DEFAULT_REVOCATION_REASON);
        assertThat(testUserRole.getMetadata()).isEqualTo(DEFAULT_METADATA);
        assertThat(testUserRole.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testUserRole.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void createUserRoleWithExistingId() throws Exception {
        // Create the UserRole with an existing ID
        userRole.setId(1L);
        UserRoleDTO userRoleDTO = userRoleMapper.toDto(userRole);

        int databaseSizeBeforeCreate = userRoleRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userRoleSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restUserRoleMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(userRoleDTO)))
            .andExpect(status().isBadRequest());

        // Validate the UserRole in the database
        List<UserRole> userRoleList = userRoleRepository.findAll();
        assertThat(userRoleList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userRoleSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkAssignedAtIsRequired() throws Exception {
        int databaseSizeBeforeTest = userRoleRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userRoleSearchRepository.findAll());
        // set the field null
        userRole.setAssignedAt(null);

        // Create the UserRole, which fails.
        UserRoleDTO userRoleDTO = userRoleMapper.toDto(userRole);

        restUserRoleMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(userRoleDTO)))
            .andExpect(status().isBadRequest());

        List<UserRole> userRoleList = userRoleRepository.findAll();
        assertThat(userRoleList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userRoleSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = userRoleRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userRoleSearchRepository.findAll());
        // set the field null
        userRole.setIsActive(null);

        // Create the UserRole, which fails.
        UserRoleDTO userRoleDTO = userRoleMapper.toDto(userRole);

        restUserRoleMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(userRoleDTO)))
            .andExpect(status().isBadRequest());

        List<UserRole> userRoleList = userRoleRepository.findAll();
        assertThat(userRoleList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userRoleSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = userRoleRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userRoleSearchRepository.findAll());
        // set the field null
        userRole.setCreatedDate(null);

        // Create the UserRole, which fails.
        UserRoleDTO userRoleDTO = userRoleMapper.toDto(userRole);

        restUserRoleMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(userRoleDTO)))
            .andExpect(status().isBadRequest());

        List<UserRole> userRoleList = userRoleRepository.findAll();
        assertThat(userRoleList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userRoleSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllUserRoles() throws Exception {
        // Initialize the database
        userRoleRepository.saveAndFlush(userRole);

        // Get all the userRoleList
        restUserRoleMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(userRole.getId().intValue())))
            .andExpect(jsonPath("$.[*].assignedAt").value(hasItem(DEFAULT_ASSIGNED_AT.toString())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].priority").value(hasItem(DEFAULT_PRIORITY)))
            .andExpect(jsonPath("$.[*].expiresAt").value(hasItem(DEFAULT_EXPIRES_AT.toString())))
            .andExpect(jsonPath("$.[*].suspendedAt").value(hasItem(DEFAULT_SUSPENDED_AT.toString())))
            .andExpect(jsonPath("$.[*].suspensionReason").value(hasItem(DEFAULT_SUSPENSION_REASON)))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES)))
            .andExpect(jsonPath("$.[*].source").value(hasItem(DEFAULT_SOURCE.toString())))
            .andExpect(jsonPath("$.[*].approvedAt").value(hasItem(DEFAULT_APPROVED_AT.toString())))
            .andExpect(jsonPath("$.[*].revokedAt").value(hasItem(DEFAULT_REVOKED_AT.toString())))
            .andExpect(jsonPath("$.[*].revocationReason").value(hasItem(DEFAULT_REVOCATION_REASON)))
            .andExpect(jsonPath("$.[*].metadata").value(hasItem(DEFAULT_METADATA)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }

    @Test
    @Transactional
    void getUserRole() throws Exception {
        // Initialize the database
        userRoleRepository.saveAndFlush(userRole);

        // Get the userRole
        restUserRoleMockMvc
            .perform(get(ENTITY_API_URL_ID, userRole.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(userRole.getId().intValue()))
            .andExpect(jsonPath("$.assignedAt").value(DEFAULT_ASSIGNED_AT.toString()))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.priority").value(DEFAULT_PRIORITY))
            .andExpect(jsonPath("$.expiresAt").value(DEFAULT_EXPIRES_AT.toString()))
            .andExpect(jsonPath("$.suspendedAt").value(DEFAULT_SUSPENDED_AT.toString()))
            .andExpect(jsonPath("$.suspensionReason").value(DEFAULT_SUSPENSION_REASON))
            .andExpect(jsonPath("$.notes").value(DEFAULT_NOTES))
            .andExpect(jsonPath("$.source").value(DEFAULT_SOURCE.toString()))
            .andExpect(jsonPath("$.approvedAt").value(DEFAULT_APPROVED_AT.toString()))
            .andExpect(jsonPath("$.revokedAt").value(DEFAULT_REVOKED_AT.toString()))
            .andExpect(jsonPath("$.revocationReason").value(DEFAULT_REVOCATION_REASON))
            .andExpect(jsonPath("$.metadata").value(DEFAULT_METADATA))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.modifiedDate").value(DEFAULT_MODIFIED_DATE.toString()));
    }

    @Test
    @Transactional
    void getNonExistingUserRole() throws Exception {
        // Get the userRole
        restUserRoleMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingUserRole() throws Exception {
        // Initialize the database
        userRoleRepository.saveAndFlush(userRole);

        int databaseSizeBeforeUpdate = userRoleRepository.findAll().size();
        userRoleSearchRepository.save(userRole);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userRoleSearchRepository.findAll());

        // Update the userRole
        UserRole updatedUserRole = userRoleRepository.findById(userRole.getId()).get();
        // Disconnect from session so that the updates on updatedUserRole are not directly saved in db
        em.detach(updatedUserRole);
        updatedUserRole
            .assignedAt(UPDATED_ASSIGNED_AT)
            .isActive(UPDATED_IS_ACTIVE)
            .priority(UPDATED_PRIORITY)
            .expiresAt(UPDATED_EXPIRES_AT)
            .suspendedAt(UPDATED_SUSPENDED_AT)
            .suspensionReason(UPDATED_SUSPENSION_REASON)
            .notes(UPDATED_NOTES)
            .source(UPDATED_SOURCE)
            .approvedAt(UPDATED_APPROVED_AT)
            .revokedAt(UPDATED_REVOKED_AT)
            .revocationReason(UPDATED_REVOCATION_REASON)
            .metadata(UPDATED_METADATA)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        UserRoleDTO userRoleDTO = userRoleMapper.toDto(updatedUserRole);

        restUserRoleMockMvc
            .perform(
                put(ENTITY_API_URL_ID, userRoleDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(userRoleDTO))
            )
            .andExpect(status().isOk());

        // Validate the UserRole in the database
        List<UserRole> userRoleList = userRoleRepository.findAll();
        assertThat(userRoleList).hasSize(databaseSizeBeforeUpdate);
        UserRole testUserRole = userRoleList.get(userRoleList.size() - 1);
        assertThat(testUserRole.getAssignedAt()).isEqualTo(UPDATED_ASSIGNED_AT);
        assertThat(testUserRole.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testUserRole.getPriority()).isEqualTo(UPDATED_PRIORITY);
        assertThat(testUserRole.getExpiresAt()).isEqualTo(UPDATED_EXPIRES_AT);
        assertThat(testUserRole.getSuspendedAt()).isEqualTo(UPDATED_SUSPENDED_AT);
        assertThat(testUserRole.getSuspensionReason()).isEqualTo(UPDATED_SUSPENSION_REASON);
        assertThat(testUserRole.getNotes()).isEqualTo(UPDATED_NOTES);
        assertThat(testUserRole.getSource()).isEqualTo(UPDATED_SOURCE);
        assertThat(testUserRole.getApprovedAt()).isEqualTo(UPDATED_APPROVED_AT);
        assertThat(testUserRole.getRevokedAt()).isEqualTo(UPDATED_REVOKED_AT);
        assertThat(testUserRole.getRevocationReason()).isEqualTo(UPDATED_REVOCATION_REASON);
        assertThat(testUserRole.getMetadata()).isEqualTo(UPDATED_METADATA);
        assertThat(testUserRole.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testUserRole.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(userRoleSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<UserRole> userRoleSearchList = IterableUtils.toList(userRoleSearchRepository.findAll());
                UserRole testUserRoleSearch = userRoleSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testUserRoleSearch.getAssignedAt()).isEqualTo(UPDATED_ASSIGNED_AT);
                assertThat(testUserRoleSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testUserRoleSearch.getPriority()).isEqualTo(UPDATED_PRIORITY);
                assertThat(testUserRoleSearch.getExpiresAt()).isEqualTo(UPDATED_EXPIRES_AT);
                assertThat(testUserRoleSearch.getSuspendedAt()).isEqualTo(UPDATED_SUSPENDED_AT);
                assertThat(testUserRoleSearch.getSuspensionReason()).isEqualTo(UPDATED_SUSPENSION_REASON);
                assertThat(testUserRoleSearch.getNotes()).isEqualTo(UPDATED_NOTES);
                assertThat(testUserRoleSearch.getSource()).isEqualTo(UPDATED_SOURCE);
                assertThat(testUserRoleSearch.getApprovedAt()).isEqualTo(UPDATED_APPROVED_AT);
                assertThat(testUserRoleSearch.getRevokedAt()).isEqualTo(UPDATED_REVOKED_AT);
                assertThat(testUserRoleSearch.getRevocationReason()).isEqualTo(UPDATED_REVOCATION_REASON);
                assertThat(testUserRoleSearch.getMetadata()).isEqualTo(UPDATED_METADATA);
                assertThat(testUserRoleSearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testUserRoleSearch.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
            });
    }

    @Test
    @Transactional
    void putNonExistingUserRole() throws Exception {
        int databaseSizeBeforeUpdate = userRoleRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userRoleSearchRepository.findAll());
        userRole.setId(count.incrementAndGet());

        // Create the UserRole
        UserRoleDTO userRoleDTO = userRoleMapper.toDto(userRole);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restUserRoleMockMvc
            .perform(
                put(ENTITY_API_URL_ID, userRoleDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(userRoleDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserRole in the database
        List<UserRole> userRoleList = userRoleRepository.findAll();
        assertThat(userRoleList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userRoleSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchUserRole() throws Exception {
        int databaseSizeBeforeUpdate = userRoleRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userRoleSearchRepository.findAll());
        userRole.setId(count.incrementAndGet());

        // Create the UserRole
        UserRoleDTO userRoleDTO = userRoleMapper.toDto(userRole);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserRoleMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(userRoleDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserRole in the database
        List<UserRole> userRoleList = userRoleRepository.findAll();
        assertThat(userRoleList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userRoleSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamUserRole() throws Exception {
        int databaseSizeBeforeUpdate = userRoleRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userRoleSearchRepository.findAll());
        userRole.setId(count.incrementAndGet());

        // Create the UserRole
        UserRoleDTO userRoleDTO = userRoleMapper.toDto(userRole);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserRoleMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(userRoleDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the UserRole in the database
        List<UserRole> userRoleList = userRoleRepository.findAll();
        assertThat(userRoleList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userRoleSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateUserRoleWithPatch() throws Exception {
        // Initialize the database
        userRoleRepository.saveAndFlush(userRole);

        int databaseSizeBeforeUpdate = userRoleRepository.findAll().size();

        // Update the userRole using partial update
        UserRole partialUpdatedUserRole = new UserRole();
        partialUpdatedUserRole.setId(userRole.getId());

        partialUpdatedUserRole
            .expiresAt(UPDATED_EXPIRES_AT)
            .notes(UPDATED_NOTES)
            .source(UPDATED_SOURCE)
            .approvedAt(UPDATED_APPROVED_AT)
            .metadata(UPDATED_METADATA);

        restUserRoleMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedUserRole.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedUserRole))
            )
            .andExpect(status().isOk());

        // Validate the UserRole in the database
        List<UserRole> userRoleList = userRoleRepository.findAll();
        assertThat(userRoleList).hasSize(databaseSizeBeforeUpdate);
        UserRole testUserRole = userRoleList.get(userRoleList.size() - 1);
        assertThat(testUserRole.getAssignedAt()).isEqualTo(DEFAULT_ASSIGNED_AT);
        assertThat(testUserRole.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testUserRole.getPriority()).isEqualTo(DEFAULT_PRIORITY);
        assertThat(testUserRole.getExpiresAt()).isEqualTo(UPDATED_EXPIRES_AT);
        assertThat(testUserRole.getSuspendedAt()).isEqualTo(DEFAULT_SUSPENDED_AT);
        assertThat(testUserRole.getSuspensionReason()).isEqualTo(DEFAULT_SUSPENSION_REASON);
        assertThat(testUserRole.getNotes()).isEqualTo(UPDATED_NOTES);
        assertThat(testUserRole.getSource()).isEqualTo(UPDATED_SOURCE);
        assertThat(testUserRole.getApprovedAt()).isEqualTo(UPDATED_APPROVED_AT);
        assertThat(testUserRole.getRevokedAt()).isEqualTo(DEFAULT_REVOKED_AT);
        assertThat(testUserRole.getRevocationReason()).isEqualTo(DEFAULT_REVOCATION_REASON);
        assertThat(testUserRole.getMetadata()).isEqualTo(UPDATED_METADATA);
        assertThat(testUserRole.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testUserRole.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void fullUpdateUserRoleWithPatch() throws Exception {
        // Initialize the database
        userRoleRepository.saveAndFlush(userRole);

        int databaseSizeBeforeUpdate = userRoleRepository.findAll().size();

        // Update the userRole using partial update
        UserRole partialUpdatedUserRole = new UserRole();
        partialUpdatedUserRole.setId(userRole.getId());

        partialUpdatedUserRole
            .assignedAt(UPDATED_ASSIGNED_AT)
            .isActive(UPDATED_IS_ACTIVE)
            .priority(UPDATED_PRIORITY)
            .expiresAt(UPDATED_EXPIRES_AT)
            .suspendedAt(UPDATED_SUSPENDED_AT)
            .suspensionReason(UPDATED_SUSPENSION_REASON)
            .notes(UPDATED_NOTES)
            .source(UPDATED_SOURCE)
            .approvedAt(UPDATED_APPROVED_AT)
            .revokedAt(UPDATED_REVOKED_AT)
            .revocationReason(UPDATED_REVOCATION_REASON)
            .metadata(UPDATED_METADATA)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restUserRoleMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedUserRole.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedUserRole))
            )
            .andExpect(status().isOk());

        // Validate the UserRole in the database
        List<UserRole> userRoleList = userRoleRepository.findAll();
        assertThat(userRoleList).hasSize(databaseSizeBeforeUpdate);
        UserRole testUserRole = userRoleList.get(userRoleList.size() - 1);
        assertThat(testUserRole.getAssignedAt()).isEqualTo(UPDATED_ASSIGNED_AT);
        assertThat(testUserRole.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testUserRole.getPriority()).isEqualTo(UPDATED_PRIORITY);
        assertThat(testUserRole.getExpiresAt()).isEqualTo(UPDATED_EXPIRES_AT);
        assertThat(testUserRole.getSuspendedAt()).isEqualTo(UPDATED_SUSPENDED_AT);
        assertThat(testUserRole.getSuspensionReason()).isEqualTo(UPDATED_SUSPENSION_REASON);
        assertThat(testUserRole.getNotes()).isEqualTo(UPDATED_NOTES);
        assertThat(testUserRole.getSource()).isEqualTo(UPDATED_SOURCE);
        assertThat(testUserRole.getApprovedAt()).isEqualTo(UPDATED_APPROVED_AT);
        assertThat(testUserRole.getRevokedAt()).isEqualTo(UPDATED_REVOKED_AT);
        assertThat(testUserRole.getRevocationReason()).isEqualTo(UPDATED_REVOCATION_REASON);
        assertThat(testUserRole.getMetadata()).isEqualTo(UPDATED_METADATA);
        assertThat(testUserRole.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testUserRole.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void patchNonExistingUserRole() throws Exception {
        int databaseSizeBeforeUpdate = userRoleRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userRoleSearchRepository.findAll());
        userRole.setId(count.incrementAndGet());

        // Create the UserRole
        UserRoleDTO userRoleDTO = userRoleMapper.toDto(userRole);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restUserRoleMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, userRoleDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(userRoleDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserRole in the database
        List<UserRole> userRoleList = userRoleRepository.findAll();
        assertThat(userRoleList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userRoleSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchUserRole() throws Exception {
        int databaseSizeBeforeUpdate = userRoleRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userRoleSearchRepository.findAll());
        userRole.setId(count.incrementAndGet());

        // Create the UserRole
        UserRoleDTO userRoleDTO = userRoleMapper.toDto(userRole);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserRoleMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(userRoleDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserRole in the database
        List<UserRole> userRoleList = userRoleRepository.findAll();
        assertThat(userRoleList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userRoleSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamUserRole() throws Exception {
        int databaseSizeBeforeUpdate = userRoleRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userRoleSearchRepository.findAll());
        userRole.setId(count.incrementAndGet());

        // Create the UserRole
        UserRoleDTO userRoleDTO = userRoleMapper.toDto(userRole);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserRoleMockMvc
            .perform(
                patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(TestUtil.convertObjectToJsonBytes(userRoleDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the UserRole in the database
        List<UserRole> userRoleList = userRoleRepository.findAll();
        assertThat(userRoleList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userRoleSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteUserRole() throws Exception {
        // Initialize the database
        userRoleRepository.saveAndFlush(userRole);
        userRoleRepository.save(userRole);
        userRoleSearchRepository.save(userRole);

        int databaseSizeBeforeDelete = userRoleRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userRoleSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the userRole
        restUserRoleMockMvc
            .perform(delete(ENTITY_API_URL_ID, userRole.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<UserRole> userRoleList = userRoleRepository.findAll();
        assertThat(userRoleList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userRoleSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchUserRole() throws Exception {
        // Initialize the database
        userRole = userRoleRepository.saveAndFlush(userRole);
        userRoleSearchRepository.save(userRole);

        // Search the userRole
        restUserRoleMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + userRole.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(userRole.getId().intValue())))
            .andExpect(jsonPath("$.[*].assignedAt").value(hasItem(DEFAULT_ASSIGNED_AT.toString())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].priority").value(hasItem(DEFAULT_PRIORITY)))
            .andExpect(jsonPath("$.[*].expiresAt").value(hasItem(DEFAULT_EXPIRES_AT.toString())))
            .andExpect(jsonPath("$.[*].suspendedAt").value(hasItem(DEFAULT_SUSPENDED_AT.toString())))
            .andExpect(jsonPath("$.[*].suspensionReason").value(hasItem(DEFAULT_SUSPENSION_REASON)))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES)))
            .andExpect(jsonPath("$.[*].source").value(hasItem(DEFAULT_SOURCE.toString())))
            .andExpect(jsonPath("$.[*].approvedAt").value(hasItem(DEFAULT_APPROVED_AT.toString())))
            .andExpect(jsonPath("$.[*].revokedAt").value(hasItem(DEFAULT_REVOKED_AT.toString())))
            .andExpect(jsonPath("$.[*].revocationReason").value(hasItem(DEFAULT_REVOCATION_REASON)))
            .andExpect(jsonPath("$.[*].metadata").value(hasItem(DEFAULT_METADATA)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }
}
