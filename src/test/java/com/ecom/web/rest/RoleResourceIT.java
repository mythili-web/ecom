package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.Role;
import com.ecom.domain.User;
import com.ecom.domain.enumeration.RoleCategory;
import com.ecom.repository.RoleRepository;
import com.ecom.repository.search.RoleSearchRepository;
import com.ecom.service.dto.RoleDTO;
import com.ecom.service.mapper.RoleMapper;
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
 * Integration tests for the {@link RoleResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class RoleResourceIT {

    private static final String DEFAULT_CODE = "AAAAAAAAAA";
    private static final String UPDATED_CODE = "BBBBBBBBBB";

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_DISPLAY_NAME = "AAAAAAAAAA";
    private static final String UPDATED_DISPLAY_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final RoleCategory DEFAULT_CATEGORY = RoleCategory.BUSINESS;
    private static final RoleCategory UPDATED_CATEGORY = RoleCategory.SYSTEM;

    private static final Integer DEFAULT_LEVEL = 0;
    private static final Integer UPDATED_LEVEL = 1;

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final Boolean DEFAULT_IS_DEFAULT = false;
    private static final Boolean UPDATED_IS_DEFAULT = true;

    private static final Boolean DEFAULT_REQUIRES_APPROVAL = false;
    private static final Boolean UPDATED_REQUIRES_APPROVAL = true;

    private static final String DEFAULT_PERMISSIONS = "AAAAAAAAAA";
    private static final String UPDATED_PERMISSIONS = "BBBBBBBBBB";

    private static final String DEFAULT_RESTRICTIONS = "AAAAAAAAAA";
    private static final String UPDATED_RESTRICTIONS = "BBBBBBBBBB";

    private static final Integer DEFAULT_VALIDITY_PERIOD = 1;
    private static final Integer UPDATED_VALIDITY_PERIOD = 2;

    private static final Integer DEFAULT_MAX_USERS = 1;
    private static final Integer UPDATED_MAX_USERS = 2;

    private static final Integer DEFAULT_CURRENT_USERS = 0;
    private static final Integer UPDATED_CURRENT_USERS = 1;

    private static final Boolean DEFAULT_CAN_BE_REVOKED = false;
    private static final Boolean UPDATED_CAN_BE_REVOKED = true;

    private static final String DEFAULT_REVOKE_REASON = "AAAAAAAAAA";
    private static final String UPDATED_REVOKE_REASON = "BBBBBBBBBB";

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_MODIFIED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_MODIFIED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/roles";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/roles";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private RoleSearchRepository roleSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restRoleMockMvc;

    private Role role;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Role createEntity(EntityManager em) {
        Role role = new Role()
            .code(DEFAULT_CODE)
            .name(DEFAULT_NAME)
            .displayName(DEFAULT_DISPLAY_NAME)
            .description(DEFAULT_DESCRIPTION)
            .category(DEFAULT_CATEGORY)
            .level(DEFAULT_LEVEL)
            .isActive(DEFAULT_IS_ACTIVE)
            .isDefault(DEFAULT_IS_DEFAULT)
            .requiresApproval(DEFAULT_REQUIRES_APPROVAL)
            .permissions(DEFAULT_PERMISSIONS)
            .restrictions(DEFAULT_RESTRICTIONS)
            .validityPeriod(DEFAULT_VALIDITY_PERIOD)
            .maxUsers(DEFAULT_MAX_USERS)
            .currentUsers(DEFAULT_CURRENT_USERS)
            .canBeRevoked(DEFAULT_CAN_BE_REVOKED)
            .revokeReason(DEFAULT_REVOKE_REASON)
            .createdDate(DEFAULT_CREATED_DATE)
            .modifiedDate(DEFAULT_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        role.setCreatedBy(user);
        return role;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Role createUpdatedEntity(EntityManager em) {
        Role role = new Role()
            .code(UPDATED_CODE)
            .name(UPDATED_NAME)
            .displayName(UPDATED_DISPLAY_NAME)
            .description(UPDATED_DESCRIPTION)
            .category(UPDATED_CATEGORY)
            .level(UPDATED_LEVEL)
            .isActive(UPDATED_IS_ACTIVE)
            .isDefault(UPDATED_IS_DEFAULT)
            .requiresApproval(UPDATED_REQUIRES_APPROVAL)
            .permissions(UPDATED_PERMISSIONS)
            .restrictions(UPDATED_RESTRICTIONS)
            .validityPeriod(UPDATED_VALIDITY_PERIOD)
            .maxUsers(UPDATED_MAX_USERS)
            .currentUsers(UPDATED_CURRENT_USERS)
            .canBeRevoked(UPDATED_CAN_BE_REVOKED)
            .revokeReason(UPDATED_REVOKE_REASON)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        role.setCreatedBy(user);
        return role;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        roleSearchRepository.deleteAll();
        assertThat(roleSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        role = createEntity(em);
    }

    @Test
    @Transactional
    void createRole() throws Exception {
        int databaseSizeBeforeCreate = roleRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(roleSearchRepository.findAll());
        // Create the Role
        RoleDTO roleDTO = roleMapper.toDto(role);
        restRoleMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(roleDTO)))
            .andExpect(status().isCreated());

        // Validate the Role in the database
        List<Role> roleList = roleRepository.findAll();
        assertThat(roleList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(roleSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        Role testRole = roleList.get(roleList.size() - 1);
        assertThat(testRole.getCode()).isEqualTo(DEFAULT_CODE);
        assertThat(testRole.getName()).isEqualTo(DEFAULT_NAME);
        assertThat(testRole.getDisplayName()).isEqualTo(DEFAULT_DISPLAY_NAME);
        assertThat(testRole.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testRole.getCategory()).isEqualTo(DEFAULT_CATEGORY);
        assertThat(testRole.getLevel()).isEqualTo(DEFAULT_LEVEL);
        assertThat(testRole.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testRole.getIsDefault()).isEqualTo(DEFAULT_IS_DEFAULT);
        assertThat(testRole.getRequiresApproval()).isEqualTo(DEFAULT_REQUIRES_APPROVAL);
        assertThat(testRole.getPermissions()).isEqualTo(DEFAULT_PERMISSIONS);
        assertThat(testRole.getRestrictions()).isEqualTo(DEFAULT_RESTRICTIONS);
        assertThat(testRole.getValidityPeriod()).isEqualTo(DEFAULT_VALIDITY_PERIOD);
        assertThat(testRole.getMaxUsers()).isEqualTo(DEFAULT_MAX_USERS);
        assertThat(testRole.getCurrentUsers()).isEqualTo(DEFAULT_CURRENT_USERS);
        assertThat(testRole.getCanBeRevoked()).isEqualTo(DEFAULT_CAN_BE_REVOKED);
        assertThat(testRole.getRevokeReason()).isEqualTo(DEFAULT_REVOKE_REASON);
        assertThat(testRole.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testRole.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void createRoleWithExistingId() throws Exception {
        // Create the Role with an existing ID
        role.setId(1L);
        RoleDTO roleDTO = roleMapper.toDto(role);

        int databaseSizeBeforeCreate = roleRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(roleSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restRoleMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(roleDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Role in the database
        List<Role> roleList = roleRepository.findAll();
        assertThat(roleList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(roleSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCodeIsRequired() throws Exception {
        int databaseSizeBeforeTest = roleRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(roleSearchRepository.findAll());
        // set the field null
        role.setCode(null);

        // Create the Role, which fails.
        RoleDTO roleDTO = roleMapper.toDto(role);

        restRoleMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(roleDTO)))
            .andExpect(status().isBadRequest());

        List<Role> roleList = roleRepository.findAll();
        assertThat(roleList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(roleSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        int databaseSizeBeforeTest = roleRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(roleSearchRepository.findAll());
        // set the field null
        role.setName(null);

        // Create the Role, which fails.
        RoleDTO roleDTO = roleMapper.toDto(role);

        restRoleMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(roleDTO)))
            .andExpect(status().isBadRequest());

        List<Role> roleList = roleRepository.findAll();
        assertThat(roleList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(roleSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDisplayNameIsRequired() throws Exception {
        int databaseSizeBeforeTest = roleRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(roleSearchRepository.findAll());
        // set the field null
        role.setDisplayName(null);

        // Create the Role, which fails.
        RoleDTO roleDTO = roleMapper.toDto(role);

        restRoleMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(roleDTO)))
            .andExpect(status().isBadRequest());

        List<Role> roleList = roleRepository.findAll();
        assertThat(roleList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(roleSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCategoryIsRequired() throws Exception {
        int databaseSizeBeforeTest = roleRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(roleSearchRepository.findAll());
        // set the field null
        role.setCategory(null);

        // Create the Role, which fails.
        RoleDTO roleDTO = roleMapper.toDto(role);

        restRoleMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(roleDTO)))
            .andExpect(status().isBadRequest());

        List<Role> roleList = roleRepository.findAll();
        assertThat(roleList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(roleSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = roleRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(roleSearchRepository.findAll());
        // set the field null
        role.setIsActive(null);

        // Create the Role, which fails.
        RoleDTO roleDTO = roleMapper.toDto(role);

        restRoleMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(roleDTO)))
            .andExpect(status().isBadRequest());

        List<Role> roleList = roleRepository.findAll();
        assertThat(roleList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(roleSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = roleRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(roleSearchRepository.findAll());
        // set the field null
        role.setCreatedDate(null);

        // Create the Role, which fails.
        RoleDTO roleDTO = roleMapper.toDto(role);

        restRoleMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(roleDTO)))
            .andExpect(status().isBadRequest());

        List<Role> roleList = roleRepository.findAll();
        assertThat(roleList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(roleSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllRoles() throws Exception {
        // Initialize the database
        roleRepository.saveAndFlush(role);

        // Get all the roleList
        restRoleMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(role.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].displayName").value(hasItem(DEFAULT_DISPLAY_NAME)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].category").value(hasItem(DEFAULT_CATEGORY.toString())))
            .andExpect(jsonPath("$.[*].level").value(hasItem(DEFAULT_LEVEL)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].isDefault").value(hasItem(DEFAULT_IS_DEFAULT.booleanValue())))
            .andExpect(jsonPath("$.[*].requiresApproval").value(hasItem(DEFAULT_REQUIRES_APPROVAL.booleanValue())))
            .andExpect(jsonPath("$.[*].permissions").value(hasItem(DEFAULT_PERMISSIONS)))
            .andExpect(jsonPath("$.[*].restrictions").value(hasItem(DEFAULT_RESTRICTIONS)))
            .andExpect(jsonPath("$.[*].validityPeriod").value(hasItem(DEFAULT_VALIDITY_PERIOD)))
            .andExpect(jsonPath("$.[*].maxUsers").value(hasItem(DEFAULT_MAX_USERS)))
            .andExpect(jsonPath("$.[*].currentUsers").value(hasItem(DEFAULT_CURRENT_USERS)))
            .andExpect(jsonPath("$.[*].canBeRevoked").value(hasItem(DEFAULT_CAN_BE_REVOKED.booleanValue())))
            .andExpect(jsonPath("$.[*].revokeReason").value(hasItem(DEFAULT_REVOKE_REASON)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }

    @Test
    @Transactional
    void getRole() throws Exception {
        // Initialize the database
        roleRepository.saveAndFlush(role);

        // Get the role
        restRoleMockMvc
            .perform(get(ENTITY_API_URL_ID, role.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(role.getId().intValue()))
            .andExpect(jsonPath("$.code").value(DEFAULT_CODE))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.displayName").value(DEFAULT_DISPLAY_NAME))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.category").value(DEFAULT_CATEGORY.toString()))
            .andExpect(jsonPath("$.level").value(DEFAULT_LEVEL))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.isDefault").value(DEFAULT_IS_DEFAULT.booleanValue()))
            .andExpect(jsonPath("$.requiresApproval").value(DEFAULT_REQUIRES_APPROVAL.booleanValue()))
            .andExpect(jsonPath("$.permissions").value(DEFAULT_PERMISSIONS))
            .andExpect(jsonPath("$.restrictions").value(DEFAULT_RESTRICTIONS))
            .andExpect(jsonPath("$.validityPeriod").value(DEFAULT_VALIDITY_PERIOD))
            .andExpect(jsonPath("$.maxUsers").value(DEFAULT_MAX_USERS))
            .andExpect(jsonPath("$.currentUsers").value(DEFAULT_CURRENT_USERS))
            .andExpect(jsonPath("$.canBeRevoked").value(DEFAULT_CAN_BE_REVOKED.booleanValue()))
            .andExpect(jsonPath("$.revokeReason").value(DEFAULT_REVOKE_REASON))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.modifiedDate").value(DEFAULT_MODIFIED_DATE.toString()));
    }

    @Test
    @Transactional
    void getNonExistingRole() throws Exception {
        // Get the role
        restRoleMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingRole() throws Exception {
        // Initialize the database
        roleRepository.saveAndFlush(role);

        int databaseSizeBeforeUpdate = roleRepository.findAll().size();
        roleSearchRepository.save(role);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(roleSearchRepository.findAll());

        // Update the role
        Role updatedRole = roleRepository.findById(role.getId()).get();
        // Disconnect from session so that the updates on updatedRole are not directly saved in db
        em.detach(updatedRole);
        updatedRole
            .code(UPDATED_CODE)
            .name(UPDATED_NAME)
            .displayName(UPDATED_DISPLAY_NAME)
            .description(UPDATED_DESCRIPTION)
            .category(UPDATED_CATEGORY)
            .level(UPDATED_LEVEL)
            .isActive(UPDATED_IS_ACTIVE)
            .isDefault(UPDATED_IS_DEFAULT)
            .requiresApproval(UPDATED_REQUIRES_APPROVAL)
            .permissions(UPDATED_PERMISSIONS)
            .restrictions(UPDATED_RESTRICTIONS)
            .validityPeriod(UPDATED_VALIDITY_PERIOD)
            .maxUsers(UPDATED_MAX_USERS)
            .currentUsers(UPDATED_CURRENT_USERS)
            .canBeRevoked(UPDATED_CAN_BE_REVOKED)
            .revokeReason(UPDATED_REVOKE_REASON)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        RoleDTO roleDTO = roleMapper.toDto(updatedRole);

        restRoleMockMvc
            .perform(
                put(ENTITY_API_URL_ID, roleDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(roleDTO))
            )
            .andExpect(status().isOk());

        // Validate the Role in the database
        List<Role> roleList = roleRepository.findAll();
        assertThat(roleList).hasSize(databaseSizeBeforeUpdate);
        Role testRole = roleList.get(roleList.size() - 1);
        assertThat(testRole.getCode()).isEqualTo(UPDATED_CODE);
        assertThat(testRole.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testRole.getDisplayName()).isEqualTo(UPDATED_DISPLAY_NAME);
        assertThat(testRole.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testRole.getCategory()).isEqualTo(UPDATED_CATEGORY);
        assertThat(testRole.getLevel()).isEqualTo(UPDATED_LEVEL);
        assertThat(testRole.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testRole.getIsDefault()).isEqualTo(UPDATED_IS_DEFAULT);
        assertThat(testRole.getRequiresApproval()).isEqualTo(UPDATED_REQUIRES_APPROVAL);
        assertThat(testRole.getPermissions()).isEqualTo(UPDATED_PERMISSIONS);
        assertThat(testRole.getRestrictions()).isEqualTo(UPDATED_RESTRICTIONS);
        assertThat(testRole.getValidityPeriod()).isEqualTo(UPDATED_VALIDITY_PERIOD);
        assertThat(testRole.getMaxUsers()).isEqualTo(UPDATED_MAX_USERS);
        assertThat(testRole.getCurrentUsers()).isEqualTo(UPDATED_CURRENT_USERS);
        assertThat(testRole.getCanBeRevoked()).isEqualTo(UPDATED_CAN_BE_REVOKED);
        assertThat(testRole.getRevokeReason()).isEqualTo(UPDATED_REVOKE_REASON);
        assertThat(testRole.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testRole.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(roleSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<Role> roleSearchList = IterableUtils.toList(roleSearchRepository.findAll());
                Role testRoleSearch = roleSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testRoleSearch.getCode()).isEqualTo(UPDATED_CODE);
                assertThat(testRoleSearch.getName()).isEqualTo(UPDATED_NAME);
                assertThat(testRoleSearch.getDisplayName()).isEqualTo(UPDATED_DISPLAY_NAME);
                assertThat(testRoleSearch.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
                assertThat(testRoleSearch.getCategory()).isEqualTo(UPDATED_CATEGORY);
                assertThat(testRoleSearch.getLevel()).isEqualTo(UPDATED_LEVEL);
                assertThat(testRoleSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testRoleSearch.getIsDefault()).isEqualTo(UPDATED_IS_DEFAULT);
                assertThat(testRoleSearch.getRequiresApproval()).isEqualTo(UPDATED_REQUIRES_APPROVAL);
                assertThat(testRoleSearch.getPermissions()).isEqualTo(UPDATED_PERMISSIONS);
                assertThat(testRoleSearch.getRestrictions()).isEqualTo(UPDATED_RESTRICTIONS);
                assertThat(testRoleSearch.getValidityPeriod()).isEqualTo(UPDATED_VALIDITY_PERIOD);
                assertThat(testRoleSearch.getMaxUsers()).isEqualTo(UPDATED_MAX_USERS);
                assertThat(testRoleSearch.getCurrentUsers()).isEqualTo(UPDATED_CURRENT_USERS);
                assertThat(testRoleSearch.getCanBeRevoked()).isEqualTo(UPDATED_CAN_BE_REVOKED);
                assertThat(testRoleSearch.getRevokeReason()).isEqualTo(UPDATED_REVOKE_REASON);
                assertThat(testRoleSearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testRoleSearch.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
            });
    }

    @Test
    @Transactional
    void putNonExistingRole() throws Exception {
        int databaseSizeBeforeUpdate = roleRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(roleSearchRepository.findAll());
        role.setId(count.incrementAndGet());

        // Create the Role
        RoleDTO roleDTO = roleMapper.toDto(role);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restRoleMockMvc
            .perform(
                put(ENTITY_API_URL_ID, roleDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(roleDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Role in the database
        List<Role> roleList = roleRepository.findAll();
        assertThat(roleList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(roleSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchRole() throws Exception {
        int databaseSizeBeforeUpdate = roleRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(roleSearchRepository.findAll());
        role.setId(count.incrementAndGet());

        // Create the Role
        RoleDTO roleDTO = roleMapper.toDto(role);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restRoleMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(roleDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Role in the database
        List<Role> roleList = roleRepository.findAll();
        assertThat(roleList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(roleSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamRole() throws Exception {
        int databaseSizeBeforeUpdate = roleRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(roleSearchRepository.findAll());
        role.setId(count.incrementAndGet());

        // Create the Role
        RoleDTO roleDTO = roleMapper.toDto(role);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restRoleMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(roleDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Role in the database
        List<Role> roleList = roleRepository.findAll();
        assertThat(roleList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(roleSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateRoleWithPatch() throws Exception {
        // Initialize the database
        roleRepository.saveAndFlush(role);

        int databaseSizeBeforeUpdate = roleRepository.findAll().size();

        // Update the role using partial update
        Role partialUpdatedRole = new Role();
        partialUpdatedRole.setId(role.getId());

        partialUpdatedRole
            .name(UPDATED_NAME)
            .description(UPDATED_DESCRIPTION)
            .level(UPDATED_LEVEL)
            .isActive(UPDATED_IS_ACTIVE)
            .restrictions(UPDATED_RESTRICTIONS)
            .revokeReason(UPDATED_REVOKE_REASON);

        restRoleMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedRole.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedRole))
            )
            .andExpect(status().isOk());

        // Validate the Role in the database
        List<Role> roleList = roleRepository.findAll();
        assertThat(roleList).hasSize(databaseSizeBeforeUpdate);
        Role testRole = roleList.get(roleList.size() - 1);
        assertThat(testRole.getCode()).isEqualTo(DEFAULT_CODE);
        assertThat(testRole.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testRole.getDisplayName()).isEqualTo(DEFAULT_DISPLAY_NAME);
        assertThat(testRole.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testRole.getCategory()).isEqualTo(DEFAULT_CATEGORY);
        assertThat(testRole.getLevel()).isEqualTo(UPDATED_LEVEL);
        assertThat(testRole.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testRole.getIsDefault()).isEqualTo(DEFAULT_IS_DEFAULT);
        assertThat(testRole.getRequiresApproval()).isEqualTo(DEFAULT_REQUIRES_APPROVAL);
        assertThat(testRole.getPermissions()).isEqualTo(DEFAULT_PERMISSIONS);
        assertThat(testRole.getRestrictions()).isEqualTo(UPDATED_RESTRICTIONS);
        assertThat(testRole.getValidityPeriod()).isEqualTo(DEFAULT_VALIDITY_PERIOD);
        assertThat(testRole.getMaxUsers()).isEqualTo(DEFAULT_MAX_USERS);
        assertThat(testRole.getCurrentUsers()).isEqualTo(DEFAULT_CURRENT_USERS);
        assertThat(testRole.getCanBeRevoked()).isEqualTo(DEFAULT_CAN_BE_REVOKED);
        assertThat(testRole.getRevokeReason()).isEqualTo(UPDATED_REVOKE_REASON);
        assertThat(testRole.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testRole.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void fullUpdateRoleWithPatch() throws Exception {
        // Initialize the database
        roleRepository.saveAndFlush(role);

        int databaseSizeBeforeUpdate = roleRepository.findAll().size();

        // Update the role using partial update
        Role partialUpdatedRole = new Role();
        partialUpdatedRole.setId(role.getId());

        partialUpdatedRole
            .code(UPDATED_CODE)
            .name(UPDATED_NAME)
            .displayName(UPDATED_DISPLAY_NAME)
            .description(UPDATED_DESCRIPTION)
            .category(UPDATED_CATEGORY)
            .level(UPDATED_LEVEL)
            .isActive(UPDATED_IS_ACTIVE)
            .isDefault(UPDATED_IS_DEFAULT)
            .requiresApproval(UPDATED_REQUIRES_APPROVAL)
            .permissions(UPDATED_PERMISSIONS)
            .restrictions(UPDATED_RESTRICTIONS)
            .validityPeriod(UPDATED_VALIDITY_PERIOD)
            .maxUsers(UPDATED_MAX_USERS)
            .currentUsers(UPDATED_CURRENT_USERS)
            .canBeRevoked(UPDATED_CAN_BE_REVOKED)
            .revokeReason(UPDATED_REVOKE_REASON)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restRoleMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedRole.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedRole))
            )
            .andExpect(status().isOk());

        // Validate the Role in the database
        List<Role> roleList = roleRepository.findAll();
        assertThat(roleList).hasSize(databaseSizeBeforeUpdate);
        Role testRole = roleList.get(roleList.size() - 1);
        assertThat(testRole.getCode()).isEqualTo(UPDATED_CODE);
        assertThat(testRole.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testRole.getDisplayName()).isEqualTo(UPDATED_DISPLAY_NAME);
        assertThat(testRole.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testRole.getCategory()).isEqualTo(UPDATED_CATEGORY);
        assertThat(testRole.getLevel()).isEqualTo(UPDATED_LEVEL);
        assertThat(testRole.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testRole.getIsDefault()).isEqualTo(UPDATED_IS_DEFAULT);
        assertThat(testRole.getRequiresApproval()).isEqualTo(UPDATED_REQUIRES_APPROVAL);
        assertThat(testRole.getPermissions()).isEqualTo(UPDATED_PERMISSIONS);
        assertThat(testRole.getRestrictions()).isEqualTo(UPDATED_RESTRICTIONS);
        assertThat(testRole.getValidityPeriod()).isEqualTo(UPDATED_VALIDITY_PERIOD);
        assertThat(testRole.getMaxUsers()).isEqualTo(UPDATED_MAX_USERS);
        assertThat(testRole.getCurrentUsers()).isEqualTo(UPDATED_CURRENT_USERS);
        assertThat(testRole.getCanBeRevoked()).isEqualTo(UPDATED_CAN_BE_REVOKED);
        assertThat(testRole.getRevokeReason()).isEqualTo(UPDATED_REVOKE_REASON);
        assertThat(testRole.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testRole.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void patchNonExistingRole() throws Exception {
        int databaseSizeBeforeUpdate = roleRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(roleSearchRepository.findAll());
        role.setId(count.incrementAndGet());

        // Create the Role
        RoleDTO roleDTO = roleMapper.toDto(role);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restRoleMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, roleDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(roleDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Role in the database
        List<Role> roleList = roleRepository.findAll();
        assertThat(roleList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(roleSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchRole() throws Exception {
        int databaseSizeBeforeUpdate = roleRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(roleSearchRepository.findAll());
        role.setId(count.incrementAndGet());

        // Create the Role
        RoleDTO roleDTO = roleMapper.toDto(role);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restRoleMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(roleDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Role in the database
        List<Role> roleList = roleRepository.findAll();
        assertThat(roleList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(roleSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamRole() throws Exception {
        int databaseSizeBeforeUpdate = roleRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(roleSearchRepository.findAll());
        role.setId(count.incrementAndGet());

        // Create the Role
        RoleDTO roleDTO = roleMapper.toDto(role);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restRoleMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(TestUtil.convertObjectToJsonBytes(roleDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Role in the database
        List<Role> roleList = roleRepository.findAll();
        assertThat(roleList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(roleSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteRole() throws Exception {
        // Initialize the database
        roleRepository.saveAndFlush(role);
        roleRepository.save(role);
        roleSearchRepository.save(role);

        int databaseSizeBeforeDelete = roleRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(roleSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the role
        restRoleMockMvc
            .perform(delete(ENTITY_API_URL_ID, role.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<Role> roleList = roleRepository.findAll();
        assertThat(roleList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(roleSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchRole() throws Exception {
        // Initialize the database
        role = roleRepository.saveAndFlush(role);
        roleSearchRepository.save(role);

        // Search the role
        restRoleMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + role.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(role.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].displayName").value(hasItem(DEFAULT_DISPLAY_NAME)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].category").value(hasItem(DEFAULT_CATEGORY.toString())))
            .andExpect(jsonPath("$.[*].level").value(hasItem(DEFAULT_LEVEL)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].isDefault").value(hasItem(DEFAULT_IS_DEFAULT.booleanValue())))
            .andExpect(jsonPath("$.[*].requiresApproval").value(hasItem(DEFAULT_REQUIRES_APPROVAL.booleanValue())))
            .andExpect(jsonPath("$.[*].permissions").value(hasItem(DEFAULT_PERMISSIONS)))
            .andExpect(jsonPath("$.[*].restrictions").value(hasItem(DEFAULT_RESTRICTIONS)))
            .andExpect(jsonPath("$.[*].validityPeriod").value(hasItem(DEFAULT_VALIDITY_PERIOD)))
            .andExpect(jsonPath("$.[*].maxUsers").value(hasItem(DEFAULT_MAX_USERS)))
            .andExpect(jsonPath("$.[*].currentUsers").value(hasItem(DEFAULT_CURRENT_USERS)))
            .andExpect(jsonPath("$.[*].canBeRevoked").value(hasItem(DEFAULT_CAN_BE_REVOKED.booleanValue())))
            .andExpect(jsonPath("$.[*].revokeReason").value(hasItem(DEFAULT_REVOKE_REASON)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }
}
