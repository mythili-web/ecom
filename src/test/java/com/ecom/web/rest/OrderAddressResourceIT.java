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
import com.ecom.domain.OrderAddress;
import com.ecom.domain.State;
import com.ecom.domain.enumeration.AddressType;
import com.ecom.repository.OrderAddressRepository;
import com.ecom.repository.search.OrderAddressSearchRepository;
import com.ecom.service.dto.OrderAddressDTO;
import com.ecom.service.mapper.OrderAddressMapper;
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
 * Integration tests for the {@link OrderAddressResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class OrderAddressResourceIT {

    private static final AddressType DEFAULT_TYPE = AddressType.HOME;
    private static final AddressType UPDATED_TYPE = AddressType.OFFICE;

    private static final String DEFAULT_FIRST_NAME = "AAAAAAAAAA";
    private static final String UPDATED_FIRST_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_LAST_NAME = "AAAAAAAAAA";
    private static final String UPDATED_LAST_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_EMAIL = "AAAAAAAAAA";
    private static final String UPDATED_EMAIL = "BBBBBBBBBB";

    private static final String DEFAULT_PHONE = "AAAAAAAAAA";
    private static final String UPDATED_PHONE = "BBBBBBBBBB";

    private static final String DEFAULT_ADDRESS_LINE_1 = "AAAAAAAAAA";
    private static final String UPDATED_ADDRESS_LINE_1 = "BBBBBBBBBB";

    private static final String DEFAULT_ADDRESS_LINE_2 = "AAAAAAAAAA";
    private static final String UPDATED_ADDRESS_LINE_2 = "BBBBBBBBBB";

    private static final String DEFAULT_LANDMARK = "AAAAAAAAAA";
    private static final String UPDATED_LANDMARK = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/order-addresses";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/order-addresses";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private OrderAddressRepository orderAddressRepository;

    @Autowired
    private OrderAddressMapper orderAddressMapper;

    @Autowired
    private OrderAddressSearchRepository orderAddressSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restOrderAddressMockMvc;

    private OrderAddress orderAddress;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static OrderAddress createEntity(EntityManager em) {
        OrderAddress orderAddress = new OrderAddress()
            .type(DEFAULT_TYPE)
            .firstName(DEFAULT_FIRST_NAME)
            .lastName(DEFAULT_LAST_NAME)
            .email(DEFAULT_EMAIL)
            .phone(DEFAULT_PHONE)
            .addressLine1(DEFAULT_ADDRESS_LINE_1)
            .addressLine2(DEFAULT_ADDRESS_LINE_2)
            .landmark(DEFAULT_LANDMARK);
        // Add required entity
        City city;
        if (TestUtil.findAll(em, City.class).isEmpty()) {
            city = CityResourceIT.createEntity(em);
            em.persist(city);
            em.flush();
        } else {
            city = TestUtil.findAll(em, City.class).get(0);
        }
        orderAddress.setCity(city);
        // Add required entity
        State state;
        if (TestUtil.findAll(em, State.class).isEmpty()) {
            state = StateResourceIT.createEntity(em);
            em.persist(state);
            em.flush();
        } else {
            state = TestUtil.findAll(em, State.class).get(0);
        }
        orderAddress.setState(state);
        // Add required entity
        Country country;
        if (TestUtil.findAll(em, Country.class).isEmpty()) {
            country = CountryResourceIT.createEntity(em);
            em.persist(country);
            em.flush();
        } else {
            country = TestUtil.findAll(em, Country.class).get(0);
        }
        orderAddress.setCountry(country);
        return orderAddress;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static OrderAddress createUpdatedEntity(EntityManager em) {
        OrderAddress orderAddress = new OrderAddress()
            .type(UPDATED_TYPE)
            .firstName(UPDATED_FIRST_NAME)
            .lastName(UPDATED_LAST_NAME)
            .email(UPDATED_EMAIL)
            .phone(UPDATED_PHONE)
            .addressLine1(UPDATED_ADDRESS_LINE_1)
            .addressLine2(UPDATED_ADDRESS_LINE_2)
            .landmark(UPDATED_LANDMARK);
        // Add required entity
        City city;
        if (TestUtil.findAll(em, City.class).isEmpty()) {
            city = CityResourceIT.createUpdatedEntity(em);
            em.persist(city);
            em.flush();
        } else {
            city = TestUtil.findAll(em, City.class).get(0);
        }
        orderAddress.setCity(city);
        // Add required entity
        State state;
        if (TestUtil.findAll(em, State.class).isEmpty()) {
            state = StateResourceIT.createUpdatedEntity(em);
            em.persist(state);
            em.flush();
        } else {
            state = TestUtil.findAll(em, State.class).get(0);
        }
        orderAddress.setState(state);
        // Add required entity
        Country country;
        if (TestUtil.findAll(em, Country.class).isEmpty()) {
            country = CountryResourceIT.createUpdatedEntity(em);
            em.persist(country);
            em.flush();
        } else {
            country = TestUtil.findAll(em, Country.class).get(0);
        }
        orderAddress.setCountry(country);
        return orderAddress;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        orderAddressSearchRepository.deleteAll();
        assertThat(orderAddressSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        orderAddress = createEntity(em);
    }

    @Test
    @Transactional
    void createOrderAddress() throws Exception {
        int databaseSizeBeforeCreate = orderAddressRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAddressSearchRepository.findAll());
        // Create the OrderAddress
        OrderAddressDTO orderAddressDTO = orderAddressMapper.toDto(orderAddress);
        restOrderAddressMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderAddressDTO))
            )
            .andExpect(status().isCreated());

        // Validate the OrderAddress in the database
        List<OrderAddress> orderAddressList = orderAddressRepository.findAll();
        assertThat(orderAddressList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAddressSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        OrderAddress testOrderAddress = orderAddressList.get(orderAddressList.size() - 1);
        assertThat(testOrderAddress.getType()).isEqualTo(DEFAULT_TYPE);
        assertThat(testOrderAddress.getFirstName()).isEqualTo(DEFAULT_FIRST_NAME);
        assertThat(testOrderAddress.getLastName()).isEqualTo(DEFAULT_LAST_NAME);
        assertThat(testOrderAddress.getEmail()).isEqualTo(DEFAULT_EMAIL);
        assertThat(testOrderAddress.getPhone()).isEqualTo(DEFAULT_PHONE);
        assertThat(testOrderAddress.getAddressLine1()).isEqualTo(DEFAULT_ADDRESS_LINE_1);
        assertThat(testOrderAddress.getAddressLine2()).isEqualTo(DEFAULT_ADDRESS_LINE_2);
        assertThat(testOrderAddress.getLandmark()).isEqualTo(DEFAULT_LANDMARK);
    }

    @Test
    @Transactional
    void createOrderAddressWithExistingId() throws Exception {
        // Create the OrderAddress with an existing ID
        orderAddress.setId(1L);
        OrderAddressDTO orderAddressDTO = orderAddressMapper.toDto(orderAddress);

        int databaseSizeBeforeCreate = orderAddressRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAddressSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restOrderAddressMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderAddressDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OrderAddress in the database
        List<OrderAddress> orderAddressList = orderAddressRepository.findAll();
        assertThat(orderAddressList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAddressSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkTypeIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderAddressRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAddressSearchRepository.findAll());
        // set the field null
        orderAddress.setType(null);

        // Create the OrderAddress, which fails.
        OrderAddressDTO orderAddressDTO = orderAddressMapper.toDto(orderAddress);

        restOrderAddressMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderAddressDTO))
            )
            .andExpect(status().isBadRequest());

        List<OrderAddress> orderAddressList = orderAddressRepository.findAll();
        assertThat(orderAddressList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAddressSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkFirstNameIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderAddressRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAddressSearchRepository.findAll());
        // set the field null
        orderAddress.setFirstName(null);

        // Create the OrderAddress, which fails.
        OrderAddressDTO orderAddressDTO = orderAddressMapper.toDto(orderAddress);

        restOrderAddressMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderAddressDTO))
            )
            .andExpect(status().isBadRequest());

        List<OrderAddress> orderAddressList = orderAddressRepository.findAll();
        assertThat(orderAddressList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAddressSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkLastNameIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderAddressRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAddressSearchRepository.findAll());
        // set the field null
        orderAddress.setLastName(null);

        // Create the OrderAddress, which fails.
        OrderAddressDTO orderAddressDTO = orderAddressMapper.toDto(orderAddress);

        restOrderAddressMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderAddressDTO))
            )
            .andExpect(status().isBadRequest());

        List<OrderAddress> orderAddressList = orderAddressRepository.findAll();
        assertThat(orderAddressList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAddressSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkAddressLine1IsRequired() throws Exception {
        int databaseSizeBeforeTest = orderAddressRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAddressSearchRepository.findAll());
        // set the field null
        orderAddress.setAddressLine1(null);

        // Create the OrderAddress, which fails.
        OrderAddressDTO orderAddressDTO = orderAddressMapper.toDto(orderAddress);

        restOrderAddressMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderAddressDTO))
            )
            .andExpect(status().isBadRequest());

        List<OrderAddress> orderAddressList = orderAddressRepository.findAll();
        assertThat(orderAddressList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAddressSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllOrderAddresses() throws Exception {
        // Initialize the database
        orderAddressRepository.saveAndFlush(orderAddress);

        // Get all the orderAddressList
        restOrderAddressMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(orderAddress.getId().intValue())))
            .andExpect(jsonPath("$.[*].type").value(hasItem(DEFAULT_TYPE.toString())))
            .andExpect(jsonPath("$.[*].firstName").value(hasItem(DEFAULT_FIRST_NAME)))
            .andExpect(jsonPath("$.[*].lastName").value(hasItem(DEFAULT_LAST_NAME)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)))
            .andExpect(jsonPath("$.[*].phone").value(hasItem(DEFAULT_PHONE)))
            .andExpect(jsonPath("$.[*].addressLine1").value(hasItem(DEFAULT_ADDRESS_LINE_1)))
            .andExpect(jsonPath("$.[*].addressLine2").value(hasItem(DEFAULT_ADDRESS_LINE_2)))
            .andExpect(jsonPath("$.[*].landmark").value(hasItem(DEFAULT_LANDMARK)));
    }

    @Test
    @Transactional
    void getOrderAddress() throws Exception {
        // Initialize the database
        orderAddressRepository.saveAndFlush(orderAddress);

        // Get the orderAddress
        restOrderAddressMockMvc
            .perform(get(ENTITY_API_URL_ID, orderAddress.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(orderAddress.getId().intValue()))
            .andExpect(jsonPath("$.type").value(DEFAULT_TYPE.toString()))
            .andExpect(jsonPath("$.firstName").value(DEFAULT_FIRST_NAME))
            .andExpect(jsonPath("$.lastName").value(DEFAULT_LAST_NAME))
            .andExpect(jsonPath("$.email").value(DEFAULT_EMAIL))
            .andExpect(jsonPath("$.phone").value(DEFAULT_PHONE))
            .andExpect(jsonPath("$.addressLine1").value(DEFAULT_ADDRESS_LINE_1))
            .andExpect(jsonPath("$.addressLine2").value(DEFAULT_ADDRESS_LINE_2))
            .andExpect(jsonPath("$.landmark").value(DEFAULT_LANDMARK));
    }

    @Test
    @Transactional
    void getNonExistingOrderAddress() throws Exception {
        // Get the orderAddress
        restOrderAddressMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingOrderAddress() throws Exception {
        // Initialize the database
        orderAddressRepository.saveAndFlush(orderAddress);

        int databaseSizeBeforeUpdate = orderAddressRepository.findAll().size();
        orderAddressSearchRepository.save(orderAddress);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAddressSearchRepository.findAll());

        // Update the orderAddress
        OrderAddress updatedOrderAddress = orderAddressRepository.findById(orderAddress.getId()).get();
        // Disconnect from session so that the updates on updatedOrderAddress are not directly saved in db
        em.detach(updatedOrderAddress);
        updatedOrderAddress
            .type(UPDATED_TYPE)
            .firstName(UPDATED_FIRST_NAME)
            .lastName(UPDATED_LAST_NAME)
            .email(UPDATED_EMAIL)
            .phone(UPDATED_PHONE)
            .addressLine1(UPDATED_ADDRESS_LINE_1)
            .addressLine2(UPDATED_ADDRESS_LINE_2)
            .landmark(UPDATED_LANDMARK);
        OrderAddressDTO orderAddressDTO = orderAddressMapper.toDto(updatedOrderAddress);

        restOrderAddressMockMvc
            .perform(
                put(ENTITY_API_URL_ID, orderAddressDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(orderAddressDTO))
            )
            .andExpect(status().isOk());

        // Validate the OrderAddress in the database
        List<OrderAddress> orderAddressList = orderAddressRepository.findAll();
        assertThat(orderAddressList).hasSize(databaseSizeBeforeUpdate);
        OrderAddress testOrderAddress = orderAddressList.get(orderAddressList.size() - 1);
        assertThat(testOrderAddress.getType()).isEqualTo(UPDATED_TYPE);
        assertThat(testOrderAddress.getFirstName()).isEqualTo(UPDATED_FIRST_NAME);
        assertThat(testOrderAddress.getLastName()).isEqualTo(UPDATED_LAST_NAME);
        assertThat(testOrderAddress.getEmail()).isEqualTo(UPDATED_EMAIL);
        assertThat(testOrderAddress.getPhone()).isEqualTo(UPDATED_PHONE);
        assertThat(testOrderAddress.getAddressLine1()).isEqualTo(UPDATED_ADDRESS_LINE_1);
        assertThat(testOrderAddress.getAddressLine2()).isEqualTo(UPDATED_ADDRESS_LINE_2);
        assertThat(testOrderAddress.getLandmark()).isEqualTo(UPDATED_LANDMARK);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAddressSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<OrderAddress> orderAddressSearchList = IterableUtils.toList(orderAddressSearchRepository.findAll());
                OrderAddress testOrderAddressSearch = orderAddressSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testOrderAddressSearch.getType()).isEqualTo(UPDATED_TYPE);
                assertThat(testOrderAddressSearch.getFirstName()).isEqualTo(UPDATED_FIRST_NAME);
                assertThat(testOrderAddressSearch.getLastName()).isEqualTo(UPDATED_LAST_NAME);
                assertThat(testOrderAddressSearch.getEmail()).isEqualTo(UPDATED_EMAIL);
                assertThat(testOrderAddressSearch.getPhone()).isEqualTo(UPDATED_PHONE);
                assertThat(testOrderAddressSearch.getAddressLine1()).isEqualTo(UPDATED_ADDRESS_LINE_1);
                assertThat(testOrderAddressSearch.getAddressLine2()).isEqualTo(UPDATED_ADDRESS_LINE_2);
                assertThat(testOrderAddressSearch.getLandmark()).isEqualTo(UPDATED_LANDMARK);
            });
    }

    @Test
    @Transactional
    void putNonExistingOrderAddress() throws Exception {
        int databaseSizeBeforeUpdate = orderAddressRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAddressSearchRepository.findAll());
        orderAddress.setId(count.incrementAndGet());

        // Create the OrderAddress
        OrderAddressDTO orderAddressDTO = orderAddressMapper.toDto(orderAddress);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restOrderAddressMockMvc
            .perform(
                put(ENTITY_API_URL_ID, orderAddressDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(orderAddressDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OrderAddress in the database
        List<OrderAddress> orderAddressList = orderAddressRepository.findAll();
        assertThat(orderAddressList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAddressSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchOrderAddress() throws Exception {
        int databaseSizeBeforeUpdate = orderAddressRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAddressSearchRepository.findAll());
        orderAddress.setId(count.incrementAndGet());

        // Create the OrderAddress
        OrderAddressDTO orderAddressDTO = orderAddressMapper.toDto(orderAddress);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOrderAddressMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(orderAddressDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OrderAddress in the database
        List<OrderAddress> orderAddressList = orderAddressRepository.findAll();
        assertThat(orderAddressList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAddressSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamOrderAddress() throws Exception {
        int databaseSizeBeforeUpdate = orderAddressRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAddressSearchRepository.findAll());
        orderAddress.setId(count.incrementAndGet());

        // Create the OrderAddress
        OrderAddressDTO orderAddressDTO = orderAddressMapper.toDto(orderAddress);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOrderAddressMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderAddressDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the OrderAddress in the database
        List<OrderAddress> orderAddressList = orderAddressRepository.findAll();
        assertThat(orderAddressList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAddressSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateOrderAddressWithPatch() throws Exception {
        // Initialize the database
        orderAddressRepository.saveAndFlush(orderAddress);

        int databaseSizeBeforeUpdate = orderAddressRepository.findAll().size();

        // Update the orderAddress using partial update
        OrderAddress partialUpdatedOrderAddress = new OrderAddress();
        partialUpdatedOrderAddress.setId(orderAddress.getId());

        partialUpdatedOrderAddress
            .firstName(UPDATED_FIRST_NAME)
            .lastName(UPDATED_LAST_NAME)
            .email(UPDATED_EMAIL)
            .landmark(UPDATED_LANDMARK);

        restOrderAddressMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedOrderAddress.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedOrderAddress))
            )
            .andExpect(status().isOk());

        // Validate the OrderAddress in the database
        List<OrderAddress> orderAddressList = orderAddressRepository.findAll();
        assertThat(orderAddressList).hasSize(databaseSizeBeforeUpdate);
        OrderAddress testOrderAddress = orderAddressList.get(orderAddressList.size() - 1);
        assertThat(testOrderAddress.getType()).isEqualTo(DEFAULT_TYPE);
        assertThat(testOrderAddress.getFirstName()).isEqualTo(UPDATED_FIRST_NAME);
        assertThat(testOrderAddress.getLastName()).isEqualTo(UPDATED_LAST_NAME);
        assertThat(testOrderAddress.getEmail()).isEqualTo(UPDATED_EMAIL);
        assertThat(testOrderAddress.getPhone()).isEqualTo(DEFAULT_PHONE);
        assertThat(testOrderAddress.getAddressLine1()).isEqualTo(DEFAULT_ADDRESS_LINE_1);
        assertThat(testOrderAddress.getAddressLine2()).isEqualTo(DEFAULT_ADDRESS_LINE_2);
        assertThat(testOrderAddress.getLandmark()).isEqualTo(UPDATED_LANDMARK);
    }

    @Test
    @Transactional
    void fullUpdateOrderAddressWithPatch() throws Exception {
        // Initialize the database
        orderAddressRepository.saveAndFlush(orderAddress);

        int databaseSizeBeforeUpdate = orderAddressRepository.findAll().size();

        // Update the orderAddress using partial update
        OrderAddress partialUpdatedOrderAddress = new OrderAddress();
        partialUpdatedOrderAddress.setId(orderAddress.getId());

        partialUpdatedOrderAddress
            .type(UPDATED_TYPE)
            .firstName(UPDATED_FIRST_NAME)
            .lastName(UPDATED_LAST_NAME)
            .email(UPDATED_EMAIL)
            .phone(UPDATED_PHONE)
            .addressLine1(UPDATED_ADDRESS_LINE_1)
            .addressLine2(UPDATED_ADDRESS_LINE_2)
            .landmark(UPDATED_LANDMARK);

        restOrderAddressMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedOrderAddress.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedOrderAddress))
            )
            .andExpect(status().isOk());

        // Validate the OrderAddress in the database
        List<OrderAddress> orderAddressList = orderAddressRepository.findAll();
        assertThat(orderAddressList).hasSize(databaseSizeBeforeUpdate);
        OrderAddress testOrderAddress = orderAddressList.get(orderAddressList.size() - 1);
        assertThat(testOrderAddress.getType()).isEqualTo(UPDATED_TYPE);
        assertThat(testOrderAddress.getFirstName()).isEqualTo(UPDATED_FIRST_NAME);
        assertThat(testOrderAddress.getLastName()).isEqualTo(UPDATED_LAST_NAME);
        assertThat(testOrderAddress.getEmail()).isEqualTo(UPDATED_EMAIL);
        assertThat(testOrderAddress.getPhone()).isEqualTo(UPDATED_PHONE);
        assertThat(testOrderAddress.getAddressLine1()).isEqualTo(UPDATED_ADDRESS_LINE_1);
        assertThat(testOrderAddress.getAddressLine2()).isEqualTo(UPDATED_ADDRESS_LINE_2);
        assertThat(testOrderAddress.getLandmark()).isEqualTo(UPDATED_LANDMARK);
    }

    @Test
    @Transactional
    void patchNonExistingOrderAddress() throws Exception {
        int databaseSizeBeforeUpdate = orderAddressRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAddressSearchRepository.findAll());
        orderAddress.setId(count.incrementAndGet());

        // Create the OrderAddress
        OrderAddressDTO orderAddressDTO = orderAddressMapper.toDto(orderAddress);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restOrderAddressMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, orderAddressDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(orderAddressDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OrderAddress in the database
        List<OrderAddress> orderAddressList = orderAddressRepository.findAll();
        assertThat(orderAddressList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAddressSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchOrderAddress() throws Exception {
        int databaseSizeBeforeUpdate = orderAddressRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAddressSearchRepository.findAll());
        orderAddress.setId(count.incrementAndGet());

        // Create the OrderAddress
        OrderAddressDTO orderAddressDTO = orderAddressMapper.toDto(orderAddress);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOrderAddressMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(orderAddressDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OrderAddress in the database
        List<OrderAddress> orderAddressList = orderAddressRepository.findAll();
        assertThat(orderAddressList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAddressSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamOrderAddress() throws Exception {
        int databaseSizeBeforeUpdate = orderAddressRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAddressSearchRepository.findAll());
        orderAddress.setId(count.incrementAndGet());

        // Create the OrderAddress
        OrderAddressDTO orderAddressDTO = orderAddressMapper.toDto(orderAddress);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOrderAddressMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(orderAddressDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the OrderAddress in the database
        List<OrderAddress> orderAddressList = orderAddressRepository.findAll();
        assertThat(orderAddressList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAddressSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteOrderAddress() throws Exception {
        // Initialize the database
        orderAddressRepository.saveAndFlush(orderAddress);
        orderAddressRepository.save(orderAddress);
        orderAddressSearchRepository.save(orderAddress);

        int databaseSizeBeforeDelete = orderAddressRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderAddressSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the orderAddress
        restOrderAddressMockMvc
            .perform(delete(ENTITY_API_URL_ID, orderAddress.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<OrderAddress> orderAddressList = orderAddressRepository.findAll();
        assertThat(orderAddressList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderAddressSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchOrderAddress() throws Exception {
        // Initialize the database
        orderAddress = orderAddressRepository.saveAndFlush(orderAddress);
        orderAddressSearchRepository.save(orderAddress);

        // Search the orderAddress
        restOrderAddressMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + orderAddress.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(orderAddress.getId().intValue())))
            .andExpect(jsonPath("$.[*].type").value(hasItem(DEFAULT_TYPE.toString())))
            .andExpect(jsonPath("$.[*].firstName").value(hasItem(DEFAULT_FIRST_NAME)))
            .andExpect(jsonPath("$.[*].lastName").value(hasItem(DEFAULT_LAST_NAME)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)))
            .andExpect(jsonPath("$.[*].phone").value(hasItem(DEFAULT_PHONE)))
            .andExpect(jsonPath("$.[*].addressLine1").value(hasItem(DEFAULT_ADDRESS_LINE_1)))
            .andExpect(jsonPath("$.[*].addressLine2").value(hasItem(DEFAULT_ADDRESS_LINE_2)))
            .andExpect(jsonPath("$.[*].landmark").value(hasItem(DEFAULT_LANDMARK)));
    }
}
