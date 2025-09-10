package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.City;
import com.ecom.domain.Country;
import com.ecom.domain.State;
import com.ecom.domain.VendorAddress;
import com.ecom.domain.enumeration.AddressType;
import com.ecom.repository.VendorAddressRepository;
import com.ecom.repository.search.VendorAddressSearchRepository;
import com.ecom.service.dto.VendorAddressDTO;
import com.ecom.service.mapper.VendorAddressMapper;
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
 * Integration tests for the {@link VendorAddressResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class VendorAddressResourceIT {

    private static final AddressType DEFAULT_ADDRESS_TYPE = AddressType.HOME;
    private static final AddressType UPDATED_ADDRESS_TYPE = AddressType.OFFICE;

    private static final String DEFAULT_ADDRESS_LINE_1 = "AAAAAAAAAA";
    private static final String UPDATED_ADDRESS_LINE_1 = "BBBBBBBBBB";

    private static final String DEFAULT_ADDRESS_LINE_2 = "AAAAAAAAAA";
    private static final String UPDATED_ADDRESS_LINE_2 = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_DEFAULT = false;
    private static final Boolean UPDATED_IS_DEFAULT = true;

    private static final String ENTITY_API_URL = "/api/vendor-addresses";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/vendor-addresses";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private VendorAddressRepository vendorAddressRepository;

    @Autowired
    private VendorAddressMapper vendorAddressMapper;

    @Autowired
    private VendorAddressSearchRepository vendorAddressSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restVendorAddressMockMvc;

    private VendorAddress vendorAddress;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static VendorAddress createEntity(EntityManager em) {
        VendorAddress vendorAddress = new VendorAddress()
            .addressType(DEFAULT_ADDRESS_TYPE)
            .addressLine1(DEFAULT_ADDRESS_LINE_1)
            .addressLine2(DEFAULT_ADDRESS_LINE_2)
            .isDefault(DEFAULT_IS_DEFAULT);
        // Add required entity
        City city;
        if (TestUtil.findAll(em, City.class).isEmpty()) {
            city = CityResourceIT.createEntity(em);
            em.persist(city);
            em.flush();
        } else {
            city = TestUtil.findAll(em, City.class).get(0);
        }
        vendorAddress.setCity(city);
        // Add required entity
        State state;
        if (TestUtil.findAll(em, State.class).isEmpty()) {
            state = StateResourceIT.createEntity(em);
            em.persist(state);
            em.flush();
        } else {
            state = TestUtil.findAll(em, State.class).get(0);
        }
        vendorAddress.setState(state);
        // Add required entity
        Country country;
        if (TestUtil.findAll(em, Country.class).isEmpty()) {
            country = CountryResourceIT.createEntity(em);
            em.persist(country);
            em.flush();
        } else {
            country = TestUtil.findAll(em, Country.class).get(0);
        }
        vendorAddress.setCountry(country);
        return vendorAddress;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static VendorAddress createUpdatedEntity(EntityManager em) {
        VendorAddress vendorAddress = new VendorAddress()
            .addressType(UPDATED_ADDRESS_TYPE)
            .addressLine1(UPDATED_ADDRESS_LINE_1)
            .addressLine2(UPDATED_ADDRESS_LINE_2)
            .isDefault(UPDATED_IS_DEFAULT);
        // Add required entity
        City city;
        if (TestUtil.findAll(em, City.class).isEmpty()) {
            city = CityResourceIT.createUpdatedEntity(em);
            em.persist(city);
            em.flush();
        } else {
            city = TestUtil.findAll(em, City.class).get(0);
        }
        vendorAddress.setCity(city);
        // Add required entity
        State state;
        if (TestUtil.findAll(em, State.class).isEmpty()) {
            state = StateResourceIT.createUpdatedEntity(em);
            em.persist(state);
            em.flush();
        } else {
            state = TestUtil.findAll(em, State.class).get(0);
        }
        vendorAddress.setState(state);
        // Add required entity
        Country country;
        if (TestUtil.findAll(em, Country.class).isEmpty()) {
            country = CountryResourceIT.createUpdatedEntity(em);
            em.persist(country);
            em.flush();
        } else {
            country = TestUtil.findAll(em, Country.class).get(0);
        }
        vendorAddress.setCountry(country);
        return vendorAddress;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        vendorAddressSearchRepository.deleteAll();
        assertThat(vendorAddressSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        vendorAddress = createEntity(em);
    }

    @Test
    @Transactional
    void createVendorAddress() throws Exception {
        int databaseSizeBeforeCreate = vendorAddressRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(vendorAddressSearchRepository.findAll());
        // Create the VendorAddress
        VendorAddressDTO vendorAddressDTO = vendorAddressMapper.toDto(vendorAddress);
        restVendorAddressMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(vendorAddressDTO))
            )
            .andExpect(status().isCreated());

        // Validate the VendorAddress in the database
        List<VendorAddress> vendorAddressList = vendorAddressRepository.findAll();
        assertThat(vendorAddressList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(vendorAddressSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        VendorAddress testVendorAddress = vendorAddressList.get(vendorAddressList.size() - 1);
        assertThat(testVendorAddress.getAddressType()).isEqualTo(DEFAULT_ADDRESS_TYPE);
        assertThat(testVendorAddress.getAddressLine1()).isEqualTo(DEFAULT_ADDRESS_LINE_1);
        assertThat(testVendorAddress.getAddressLine2()).isEqualTo(DEFAULT_ADDRESS_LINE_2);
        assertThat(testVendorAddress.getIsDefault()).isEqualTo(DEFAULT_IS_DEFAULT);
    }

    @Test
    @Transactional
    void createVendorAddressWithExistingId() throws Exception {
        // Create the VendorAddress with an existing ID
        vendorAddress.setId(1L);
        VendorAddressDTO vendorAddressDTO = vendorAddressMapper.toDto(vendorAddress);

        int databaseSizeBeforeCreate = vendorAddressRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(vendorAddressSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restVendorAddressMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(vendorAddressDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the VendorAddress in the database
        List<VendorAddress> vendorAddressList = vendorAddressRepository.findAll();
        assertThat(vendorAddressList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(vendorAddressSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkAddressTypeIsRequired() throws Exception {
        int databaseSizeBeforeTest = vendorAddressRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(vendorAddressSearchRepository.findAll());
        // set the field null
        vendorAddress.setAddressType(null);

        // Create the VendorAddress, which fails.
        VendorAddressDTO vendorAddressDTO = vendorAddressMapper.toDto(vendorAddress);

        restVendorAddressMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(vendorAddressDTO))
            )
            .andExpect(status().isBadRequest());

        List<VendorAddress> vendorAddressList = vendorAddressRepository.findAll();
        assertThat(vendorAddressList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(vendorAddressSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkAddressLine1IsRequired() throws Exception {
        int databaseSizeBeforeTest = vendorAddressRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(vendorAddressSearchRepository.findAll());
        // set the field null
        vendorAddress.setAddressLine1(null);

        // Create the VendorAddress, which fails.
        VendorAddressDTO vendorAddressDTO = vendorAddressMapper.toDto(vendorAddress);

        restVendorAddressMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(vendorAddressDTO))
            )
            .andExpect(status().isBadRequest());

        List<VendorAddress> vendorAddressList = vendorAddressRepository.findAll();
        assertThat(vendorAddressList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(vendorAddressSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllVendorAddresses() throws Exception {
        // Initialize the database
        vendorAddressRepository.saveAndFlush(vendorAddress);

        // Get all the vendorAddressList
        restVendorAddressMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(vendorAddress.getId().intValue())))
            .andExpect(jsonPath("$.[*].addressType").value(hasItem(DEFAULT_ADDRESS_TYPE.toString())))
            .andExpect(jsonPath("$.[*].addressLine1").value(hasItem(DEFAULT_ADDRESS_LINE_1)))
            .andExpect(jsonPath("$.[*].addressLine2").value(hasItem(DEFAULT_ADDRESS_LINE_2)))
            .andExpect(jsonPath("$.[*].isDefault").value(hasItem(DEFAULT_IS_DEFAULT.booleanValue())));
    }

    @Test
    @Transactional
    void getVendorAddress() throws Exception {
        // Initialize the database
        vendorAddressRepository.saveAndFlush(vendorAddress);

        // Get the vendorAddress
        restVendorAddressMockMvc
            .perform(get(ENTITY_API_URL_ID, vendorAddress.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(vendorAddress.getId().intValue()))
            .andExpect(jsonPath("$.addressType").value(DEFAULT_ADDRESS_TYPE.toString()))
            .andExpect(jsonPath("$.addressLine1").value(DEFAULT_ADDRESS_LINE_1))
            .andExpect(jsonPath("$.addressLine2").value(DEFAULT_ADDRESS_LINE_2))
            .andExpect(jsonPath("$.isDefault").value(DEFAULT_IS_DEFAULT.booleanValue()));
    }

    @Test
    @Transactional
    void getNonExistingVendorAddress() throws Exception {
        // Get the vendorAddress
        restVendorAddressMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingVendorAddress() throws Exception {
        // Initialize the database
        vendorAddressRepository.saveAndFlush(vendorAddress);

        int databaseSizeBeforeUpdate = vendorAddressRepository.findAll().size();
        vendorAddressSearchRepository.save(vendorAddress);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(vendorAddressSearchRepository.findAll());

        // Update the vendorAddress
        VendorAddress updatedVendorAddress = vendorAddressRepository.findById(vendorAddress.getId()).get();
        // Disconnect from session so that the updates on updatedVendorAddress are not directly saved in db
        em.detach(updatedVendorAddress);
        updatedVendorAddress
            .addressType(UPDATED_ADDRESS_TYPE)
            .addressLine1(UPDATED_ADDRESS_LINE_1)
            .addressLine2(UPDATED_ADDRESS_LINE_2)
            .isDefault(UPDATED_IS_DEFAULT);
        VendorAddressDTO vendorAddressDTO = vendorAddressMapper.toDto(updatedVendorAddress);

        restVendorAddressMockMvc
            .perform(
                put(ENTITY_API_URL_ID, vendorAddressDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(vendorAddressDTO))
            )
            .andExpect(status().isOk());

        // Validate the VendorAddress in the database
        List<VendorAddress> vendorAddressList = vendorAddressRepository.findAll();
        assertThat(vendorAddressList).hasSize(databaseSizeBeforeUpdate);
        VendorAddress testVendorAddress = vendorAddressList.get(vendorAddressList.size() - 1);
        assertThat(testVendorAddress.getAddressType()).isEqualTo(UPDATED_ADDRESS_TYPE);
        assertThat(testVendorAddress.getAddressLine1()).isEqualTo(UPDATED_ADDRESS_LINE_1);
        assertThat(testVendorAddress.getAddressLine2()).isEqualTo(UPDATED_ADDRESS_LINE_2);
        assertThat(testVendorAddress.getIsDefault()).isEqualTo(UPDATED_IS_DEFAULT);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(vendorAddressSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<VendorAddress> vendorAddressSearchList = IterableUtils.toList(vendorAddressSearchRepository.findAll());
                VendorAddress testVendorAddressSearch = vendorAddressSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testVendorAddressSearch.getAddressType()).isEqualTo(UPDATED_ADDRESS_TYPE);
                assertThat(testVendorAddressSearch.getAddressLine1()).isEqualTo(UPDATED_ADDRESS_LINE_1);
                assertThat(testVendorAddressSearch.getAddressLine2()).isEqualTo(UPDATED_ADDRESS_LINE_2);
                assertThat(testVendorAddressSearch.getIsDefault()).isEqualTo(UPDATED_IS_DEFAULT);
            });
    }

    @Test
    @Transactional
    void putNonExistingVendorAddress() throws Exception {
        int databaseSizeBeforeUpdate = vendorAddressRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(vendorAddressSearchRepository.findAll());
        vendorAddress.setId(count.incrementAndGet());

        // Create the VendorAddress
        VendorAddressDTO vendorAddressDTO = vendorAddressMapper.toDto(vendorAddress);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restVendorAddressMockMvc
            .perform(
                put(ENTITY_API_URL_ID, vendorAddressDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(vendorAddressDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the VendorAddress in the database
        List<VendorAddress> vendorAddressList = vendorAddressRepository.findAll();
        assertThat(vendorAddressList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(vendorAddressSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchVendorAddress() throws Exception {
        int databaseSizeBeforeUpdate = vendorAddressRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(vendorAddressSearchRepository.findAll());
        vendorAddress.setId(count.incrementAndGet());

        // Create the VendorAddress
        VendorAddressDTO vendorAddressDTO = vendorAddressMapper.toDto(vendorAddress);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restVendorAddressMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(vendorAddressDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the VendorAddress in the database
        List<VendorAddress> vendorAddressList = vendorAddressRepository.findAll();
        assertThat(vendorAddressList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(vendorAddressSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamVendorAddress() throws Exception {
        int databaseSizeBeforeUpdate = vendorAddressRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(vendorAddressSearchRepository.findAll());
        vendorAddress.setId(count.incrementAndGet());

        // Create the VendorAddress
        VendorAddressDTO vendorAddressDTO = vendorAddressMapper.toDto(vendorAddress);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restVendorAddressMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(vendorAddressDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the VendorAddress in the database
        List<VendorAddress> vendorAddressList = vendorAddressRepository.findAll();
        assertThat(vendorAddressList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(vendorAddressSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateVendorAddressWithPatch() throws Exception {
        // Initialize the database
        vendorAddressRepository.saveAndFlush(vendorAddress);

        int databaseSizeBeforeUpdate = vendorAddressRepository.findAll().size();

        // Update the vendorAddress using partial update
        VendorAddress partialUpdatedVendorAddress = new VendorAddress();
        partialUpdatedVendorAddress.setId(vendorAddress.getId());

        partialUpdatedVendorAddress.addressLine1(UPDATED_ADDRESS_LINE_1).isDefault(UPDATED_IS_DEFAULT);

        restVendorAddressMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedVendorAddress.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedVendorAddress))
            )
            .andExpect(status().isOk());

        // Validate the VendorAddress in the database
        List<VendorAddress> vendorAddressList = vendorAddressRepository.findAll();
        assertThat(vendorAddressList).hasSize(databaseSizeBeforeUpdate);
        VendorAddress testVendorAddress = vendorAddressList.get(vendorAddressList.size() - 1);
        assertThat(testVendorAddress.getAddressType()).isEqualTo(DEFAULT_ADDRESS_TYPE);
        assertThat(testVendorAddress.getAddressLine1()).isEqualTo(UPDATED_ADDRESS_LINE_1);
        assertThat(testVendorAddress.getAddressLine2()).isEqualTo(DEFAULT_ADDRESS_LINE_2);
        assertThat(testVendorAddress.getIsDefault()).isEqualTo(UPDATED_IS_DEFAULT);
    }

    @Test
    @Transactional
    void fullUpdateVendorAddressWithPatch() throws Exception {
        // Initialize the database
        vendorAddressRepository.saveAndFlush(vendorAddress);

        int databaseSizeBeforeUpdate = vendorAddressRepository.findAll().size();

        // Update the vendorAddress using partial update
        VendorAddress partialUpdatedVendorAddress = new VendorAddress();
        partialUpdatedVendorAddress.setId(vendorAddress.getId());

        partialUpdatedVendorAddress
            .addressType(UPDATED_ADDRESS_TYPE)
            .addressLine1(UPDATED_ADDRESS_LINE_1)
            .addressLine2(UPDATED_ADDRESS_LINE_2)
            .isDefault(UPDATED_IS_DEFAULT);

        restVendorAddressMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedVendorAddress.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedVendorAddress))
            )
            .andExpect(status().isOk());

        // Validate the VendorAddress in the database
        List<VendorAddress> vendorAddressList = vendorAddressRepository.findAll();
        assertThat(vendorAddressList).hasSize(databaseSizeBeforeUpdate);
        VendorAddress testVendorAddress = vendorAddressList.get(vendorAddressList.size() - 1);
        assertThat(testVendorAddress.getAddressType()).isEqualTo(UPDATED_ADDRESS_TYPE);
        assertThat(testVendorAddress.getAddressLine1()).isEqualTo(UPDATED_ADDRESS_LINE_1);
        assertThat(testVendorAddress.getAddressLine2()).isEqualTo(UPDATED_ADDRESS_LINE_2);
        assertThat(testVendorAddress.getIsDefault()).isEqualTo(UPDATED_IS_DEFAULT);
    }

    @Test
    @Transactional
    void patchNonExistingVendorAddress() throws Exception {
        int databaseSizeBeforeUpdate = vendorAddressRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(vendorAddressSearchRepository.findAll());
        vendorAddress.setId(count.incrementAndGet());

        // Create the VendorAddress
        VendorAddressDTO vendorAddressDTO = vendorAddressMapper.toDto(vendorAddress);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restVendorAddressMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, vendorAddressDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(vendorAddressDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the VendorAddress in the database
        List<VendorAddress> vendorAddressList = vendorAddressRepository.findAll();
        assertThat(vendorAddressList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(vendorAddressSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchVendorAddress() throws Exception {
        int databaseSizeBeforeUpdate = vendorAddressRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(vendorAddressSearchRepository.findAll());
        vendorAddress.setId(count.incrementAndGet());

        // Create the VendorAddress
        VendorAddressDTO vendorAddressDTO = vendorAddressMapper.toDto(vendorAddress);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restVendorAddressMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(vendorAddressDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the VendorAddress in the database
        List<VendorAddress> vendorAddressList = vendorAddressRepository.findAll();
        assertThat(vendorAddressList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(vendorAddressSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamVendorAddress() throws Exception {
        int databaseSizeBeforeUpdate = vendorAddressRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(vendorAddressSearchRepository.findAll());
        vendorAddress.setId(count.incrementAndGet());

        // Create the VendorAddress
        VendorAddressDTO vendorAddressDTO = vendorAddressMapper.toDto(vendorAddress);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restVendorAddressMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(vendorAddressDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the VendorAddress in the database
        List<VendorAddress> vendorAddressList = vendorAddressRepository.findAll();
        assertThat(vendorAddressList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(vendorAddressSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteVendorAddress() throws Exception {
        // Initialize the database
        vendorAddressRepository.saveAndFlush(vendorAddress);
        vendorAddressRepository.save(vendorAddress);
        vendorAddressSearchRepository.save(vendorAddress);

        int databaseSizeBeforeDelete = vendorAddressRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(vendorAddressSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the vendorAddress
        restVendorAddressMockMvc
            .perform(delete(ENTITY_API_URL_ID, vendorAddress.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<VendorAddress> vendorAddressList = vendorAddressRepository.findAll();
        assertThat(vendorAddressList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(vendorAddressSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchVendorAddress() throws Exception {
        // Initialize the database
        vendorAddress = vendorAddressRepository.saveAndFlush(vendorAddress);
        vendorAddressSearchRepository.save(vendorAddress);

        // Search the vendorAddress
        restVendorAddressMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + vendorAddress.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(vendorAddress.getId().intValue())))
            .andExpect(jsonPath("$.[*].addressType").value(hasItem(DEFAULT_ADDRESS_TYPE.toString())))
            .andExpect(jsonPath("$.[*].addressLine1").value(hasItem(DEFAULT_ADDRESS_LINE_1)))
            .andExpect(jsonPath("$.[*].addressLine2").value(hasItem(DEFAULT_ADDRESS_LINE_2)))
            .andExpect(jsonPath("$.[*].isDefault").value(hasItem(DEFAULT_IS_DEFAULT.booleanValue())));
    }
}
