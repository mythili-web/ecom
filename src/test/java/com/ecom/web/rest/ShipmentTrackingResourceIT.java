package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.ShipmentTracking;
import com.ecom.domain.enumeration.ShipmentStatus;
import com.ecom.repository.ShipmentTrackingRepository;
import com.ecom.repository.search.ShipmentTrackingSearchRepository;
import com.ecom.service.dto.ShipmentTrackingDTO;
import com.ecom.service.mapper.ShipmentTrackingMapper;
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
 * Integration tests for the {@link ShipmentTrackingResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ShipmentTrackingResourceIT {

    private static final ShipmentStatus DEFAULT_STATUS = ShipmentStatus.PENDING;
    private static final ShipmentStatus UPDATED_STATUS = ShipmentStatus.LABEL_CREATED;

    private static final String DEFAULT_LOCATION = "AAAAAAAAAA";
    private static final String UPDATED_LOCATION = "BBBBBBBBBB";

    private static final Instant DEFAULT_TIMESTAMP = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_TIMESTAMP = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_PUBLIC = false;
    private static final Boolean UPDATED_IS_PUBLIC = true;

    private static final String DEFAULT_CARRIER_CODE = "AAAAAAAAAA";
    private static final String UPDATED_CARRIER_CODE = "BBBBBBBBBB";

    private static final String DEFAULT_FACILITY_NAME = "AAAAAAAAAA";
    private static final String UPDATED_FACILITY_NAME = "BBBBBBBBBB";

    private static final Instant DEFAULT_NEXT_EXPECTED_UPDATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_NEXT_EXPECTED_UPDATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Boolean DEFAULT_DELIVERY_EXCEPTION = false;
    private static final Boolean UPDATED_DELIVERY_EXCEPTION = true;

    private static final String DEFAULT_EXCEPTION_REASON = "AAAAAAAAAA";
    private static final String UPDATED_EXCEPTION_REASON = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/shipment-trackings";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/shipment-trackings";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ShipmentTrackingRepository shipmentTrackingRepository;

    @Autowired
    private ShipmentTrackingMapper shipmentTrackingMapper;

    @Autowired
    private ShipmentTrackingSearchRepository shipmentTrackingSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restShipmentTrackingMockMvc;

    private ShipmentTracking shipmentTracking;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ShipmentTracking createEntity(EntityManager em) {
        ShipmentTracking shipmentTracking = new ShipmentTracking()
            .status(DEFAULT_STATUS)
            .location(DEFAULT_LOCATION)
            .timestamp(DEFAULT_TIMESTAMP)
            .description(DEFAULT_DESCRIPTION)
            .isPublic(DEFAULT_IS_PUBLIC)
            .carrierCode(DEFAULT_CARRIER_CODE)
            .facilityName(DEFAULT_FACILITY_NAME)
            .nextExpectedUpdate(DEFAULT_NEXT_EXPECTED_UPDATE)
            .deliveryException(DEFAULT_DELIVERY_EXCEPTION)
            .exceptionReason(DEFAULT_EXCEPTION_REASON);
        return shipmentTracking;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ShipmentTracking createUpdatedEntity(EntityManager em) {
        ShipmentTracking shipmentTracking = new ShipmentTracking()
            .status(UPDATED_STATUS)
            .location(UPDATED_LOCATION)
            .timestamp(UPDATED_TIMESTAMP)
            .description(UPDATED_DESCRIPTION)
            .isPublic(UPDATED_IS_PUBLIC)
            .carrierCode(UPDATED_CARRIER_CODE)
            .facilityName(UPDATED_FACILITY_NAME)
            .nextExpectedUpdate(UPDATED_NEXT_EXPECTED_UPDATE)
            .deliveryException(UPDATED_DELIVERY_EXCEPTION)
            .exceptionReason(UPDATED_EXCEPTION_REASON);
        return shipmentTracking;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        shipmentTrackingSearchRepository.deleteAll();
        assertThat(shipmentTrackingSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        shipmentTracking = createEntity(em);
    }

    @Test
    @Transactional
    void createShipmentTracking() throws Exception {
        int databaseSizeBeforeCreate = shipmentTrackingRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shipmentTrackingSearchRepository.findAll());
        // Create the ShipmentTracking
        ShipmentTrackingDTO shipmentTrackingDTO = shipmentTrackingMapper.toDto(shipmentTracking);
        restShipmentTrackingMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(shipmentTrackingDTO))
            )
            .andExpect(status().isCreated());

        // Validate the ShipmentTracking in the database
        List<ShipmentTracking> shipmentTrackingList = shipmentTrackingRepository.findAll();
        assertThat(shipmentTrackingList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(shipmentTrackingSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        ShipmentTracking testShipmentTracking = shipmentTrackingList.get(shipmentTrackingList.size() - 1);
        assertThat(testShipmentTracking.getStatus()).isEqualTo(DEFAULT_STATUS);
        assertThat(testShipmentTracking.getLocation()).isEqualTo(DEFAULT_LOCATION);
        assertThat(testShipmentTracking.getTimestamp()).isEqualTo(DEFAULT_TIMESTAMP);
        assertThat(testShipmentTracking.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testShipmentTracking.getIsPublic()).isEqualTo(DEFAULT_IS_PUBLIC);
        assertThat(testShipmentTracking.getCarrierCode()).isEqualTo(DEFAULT_CARRIER_CODE);
        assertThat(testShipmentTracking.getFacilityName()).isEqualTo(DEFAULT_FACILITY_NAME);
        assertThat(testShipmentTracking.getNextExpectedUpdate()).isEqualTo(DEFAULT_NEXT_EXPECTED_UPDATE);
        assertThat(testShipmentTracking.getDeliveryException()).isEqualTo(DEFAULT_DELIVERY_EXCEPTION);
        assertThat(testShipmentTracking.getExceptionReason()).isEqualTo(DEFAULT_EXCEPTION_REASON);
    }

    @Test
    @Transactional
    void createShipmentTrackingWithExistingId() throws Exception {
        // Create the ShipmentTracking with an existing ID
        shipmentTracking.setId(1L);
        ShipmentTrackingDTO shipmentTrackingDTO = shipmentTrackingMapper.toDto(shipmentTracking);

        int databaseSizeBeforeCreate = shipmentTrackingRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shipmentTrackingSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restShipmentTrackingMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(shipmentTrackingDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ShipmentTracking in the database
        List<ShipmentTracking> shipmentTrackingList = shipmentTrackingRepository.findAll();
        assertThat(shipmentTrackingList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shipmentTrackingSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        int databaseSizeBeforeTest = shipmentTrackingRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shipmentTrackingSearchRepository.findAll());
        // set the field null
        shipmentTracking.setStatus(null);

        // Create the ShipmentTracking, which fails.
        ShipmentTrackingDTO shipmentTrackingDTO = shipmentTrackingMapper.toDto(shipmentTracking);

        restShipmentTrackingMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(shipmentTrackingDTO))
            )
            .andExpect(status().isBadRequest());

        List<ShipmentTracking> shipmentTrackingList = shipmentTrackingRepository.findAll();
        assertThat(shipmentTrackingList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shipmentTrackingSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkTimestampIsRequired() throws Exception {
        int databaseSizeBeforeTest = shipmentTrackingRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shipmentTrackingSearchRepository.findAll());
        // set the field null
        shipmentTracking.setTimestamp(null);

        // Create the ShipmentTracking, which fails.
        ShipmentTrackingDTO shipmentTrackingDTO = shipmentTrackingMapper.toDto(shipmentTracking);

        restShipmentTrackingMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(shipmentTrackingDTO))
            )
            .andExpect(status().isBadRequest());

        List<ShipmentTracking> shipmentTrackingList = shipmentTrackingRepository.findAll();
        assertThat(shipmentTrackingList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shipmentTrackingSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllShipmentTrackings() throws Exception {
        // Initialize the database
        shipmentTrackingRepository.saveAndFlush(shipmentTracking);

        // Get all the shipmentTrackingList
        restShipmentTrackingMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(shipmentTracking.getId().intValue())))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].location").value(hasItem(DEFAULT_LOCATION)))
            .andExpect(jsonPath("$.[*].timestamp").value(hasItem(DEFAULT_TIMESTAMP.toString())))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].isPublic").value(hasItem(DEFAULT_IS_PUBLIC.booleanValue())))
            .andExpect(jsonPath("$.[*].carrierCode").value(hasItem(DEFAULT_CARRIER_CODE)))
            .andExpect(jsonPath("$.[*].facilityName").value(hasItem(DEFAULT_FACILITY_NAME)))
            .andExpect(jsonPath("$.[*].nextExpectedUpdate").value(hasItem(DEFAULT_NEXT_EXPECTED_UPDATE.toString())))
            .andExpect(jsonPath("$.[*].deliveryException").value(hasItem(DEFAULT_DELIVERY_EXCEPTION.booleanValue())))
            .andExpect(jsonPath("$.[*].exceptionReason").value(hasItem(DEFAULT_EXCEPTION_REASON)));
    }

    @Test
    @Transactional
    void getShipmentTracking() throws Exception {
        // Initialize the database
        shipmentTrackingRepository.saveAndFlush(shipmentTracking);

        // Get the shipmentTracking
        restShipmentTrackingMockMvc
            .perform(get(ENTITY_API_URL_ID, shipmentTracking.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(shipmentTracking.getId().intValue()))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.location").value(DEFAULT_LOCATION))
            .andExpect(jsonPath("$.timestamp").value(DEFAULT_TIMESTAMP.toString()))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.isPublic").value(DEFAULT_IS_PUBLIC.booleanValue()))
            .andExpect(jsonPath("$.carrierCode").value(DEFAULT_CARRIER_CODE))
            .andExpect(jsonPath("$.facilityName").value(DEFAULT_FACILITY_NAME))
            .andExpect(jsonPath("$.nextExpectedUpdate").value(DEFAULT_NEXT_EXPECTED_UPDATE.toString()))
            .andExpect(jsonPath("$.deliveryException").value(DEFAULT_DELIVERY_EXCEPTION.booleanValue()))
            .andExpect(jsonPath("$.exceptionReason").value(DEFAULT_EXCEPTION_REASON));
    }

    @Test
    @Transactional
    void getNonExistingShipmentTracking() throws Exception {
        // Get the shipmentTracking
        restShipmentTrackingMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingShipmentTracking() throws Exception {
        // Initialize the database
        shipmentTrackingRepository.saveAndFlush(shipmentTracking);

        int databaseSizeBeforeUpdate = shipmentTrackingRepository.findAll().size();
        shipmentTrackingSearchRepository.save(shipmentTracking);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shipmentTrackingSearchRepository.findAll());

        // Update the shipmentTracking
        ShipmentTracking updatedShipmentTracking = shipmentTrackingRepository.findById(shipmentTracking.getId()).get();
        // Disconnect from session so that the updates on updatedShipmentTracking are not directly saved in db
        em.detach(updatedShipmentTracking);
        updatedShipmentTracking
            .status(UPDATED_STATUS)
            .location(UPDATED_LOCATION)
            .timestamp(UPDATED_TIMESTAMP)
            .description(UPDATED_DESCRIPTION)
            .isPublic(UPDATED_IS_PUBLIC)
            .carrierCode(UPDATED_CARRIER_CODE)
            .facilityName(UPDATED_FACILITY_NAME)
            .nextExpectedUpdate(UPDATED_NEXT_EXPECTED_UPDATE)
            .deliveryException(UPDATED_DELIVERY_EXCEPTION)
            .exceptionReason(UPDATED_EXCEPTION_REASON);
        ShipmentTrackingDTO shipmentTrackingDTO = shipmentTrackingMapper.toDto(updatedShipmentTracking);

        restShipmentTrackingMockMvc
            .perform(
                put(ENTITY_API_URL_ID, shipmentTrackingDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(shipmentTrackingDTO))
            )
            .andExpect(status().isOk());

        // Validate the ShipmentTracking in the database
        List<ShipmentTracking> shipmentTrackingList = shipmentTrackingRepository.findAll();
        assertThat(shipmentTrackingList).hasSize(databaseSizeBeforeUpdate);
        ShipmentTracking testShipmentTracking = shipmentTrackingList.get(shipmentTrackingList.size() - 1);
        assertThat(testShipmentTracking.getStatus()).isEqualTo(UPDATED_STATUS);
        assertThat(testShipmentTracking.getLocation()).isEqualTo(UPDATED_LOCATION);
        assertThat(testShipmentTracking.getTimestamp()).isEqualTo(UPDATED_TIMESTAMP);
        assertThat(testShipmentTracking.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testShipmentTracking.getIsPublic()).isEqualTo(UPDATED_IS_PUBLIC);
        assertThat(testShipmentTracking.getCarrierCode()).isEqualTo(UPDATED_CARRIER_CODE);
        assertThat(testShipmentTracking.getFacilityName()).isEqualTo(UPDATED_FACILITY_NAME);
        assertThat(testShipmentTracking.getNextExpectedUpdate()).isEqualTo(UPDATED_NEXT_EXPECTED_UPDATE);
        assertThat(testShipmentTracking.getDeliveryException()).isEqualTo(UPDATED_DELIVERY_EXCEPTION);
        assertThat(testShipmentTracking.getExceptionReason()).isEqualTo(UPDATED_EXCEPTION_REASON);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(shipmentTrackingSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<ShipmentTracking> shipmentTrackingSearchList = IterableUtils.toList(shipmentTrackingSearchRepository.findAll());
                ShipmentTracking testShipmentTrackingSearch = shipmentTrackingSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testShipmentTrackingSearch.getStatus()).isEqualTo(UPDATED_STATUS);
                assertThat(testShipmentTrackingSearch.getLocation()).isEqualTo(UPDATED_LOCATION);
                assertThat(testShipmentTrackingSearch.getTimestamp()).isEqualTo(UPDATED_TIMESTAMP);
                assertThat(testShipmentTrackingSearch.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
                assertThat(testShipmentTrackingSearch.getIsPublic()).isEqualTo(UPDATED_IS_PUBLIC);
                assertThat(testShipmentTrackingSearch.getCarrierCode()).isEqualTo(UPDATED_CARRIER_CODE);
                assertThat(testShipmentTrackingSearch.getFacilityName()).isEqualTo(UPDATED_FACILITY_NAME);
                assertThat(testShipmentTrackingSearch.getNextExpectedUpdate()).isEqualTo(UPDATED_NEXT_EXPECTED_UPDATE);
                assertThat(testShipmentTrackingSearch.getDeliveryException()).isEqualTo(UPDATED_DELIVERY_EXCEPTION);
                assertThat(testShipmentTrackingSearch.getExceptionReason()).isEqualTo(UPDATED_EXCEPTION_REASON);
            });
    }

    @Test
    @Transactional
    void putNonExistingShipmentTracking() throws Exception {
        int databaseSizeBeforeUpdate = shipmentTrackingRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shipmentTrackingSearchRepository.findAll());
        shipmentTracking.setId(count.incrementAndGet());

        // Create the ShipmentTracking
        ShipmentTrackingDTO shipmentTrackingDTO = shipmentTrackingMapper.toDto(shipmentTracking);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restShipmentTrackingMockMvc
            .perform(
                put(ENTITY_API_URL_ID, shipmentTrackingDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(shipmentTrackingDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ShipmentTracking in the database
        List<ShipmentTracking> shipmentTrackingList = shipmentTrackingRepository.findAll();
        assertThat(shipmentTrackingList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shipmentTrackingSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchShipmentTracking() throws Exception {
        int databaseSizeBeforeUpdate = shipmentTrackingRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shipmentTrackingSearchRepository.findAll());
        shipmentTracking.setId(count.incrementAndGet());

        // Create the ShipmentTracking
        ShipmentTrackingDTO shipmentTrackingDTO = shipmentTrackingMapper.toDto(shipmentTracking);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restShipmentTrackingMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(shipmentTrackingDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ShipmentTracking in the database
        List<ShipmentTracking> shipmentTrackingList = shipmentTrackingRepository.findAll();
        assertThat(shipmentTrackingList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shipmentTrackingSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamShipmentTracking() throws Exception {
        int databaseSizeBeforeUpdate = shipmentTrackingRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shipmentTrackingSearchRepository.findAll());
        shipmentTracking.setId(count.incrementAndGet());

        // Create the ShipmentTracking
        ShipmentTrackingDTO shipmentTrackingDTO = shipmentTrackingMapper.toDto(shipmentTracking);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restShipmentTrackingMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(shipmentTrackingDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the ShipmentTracking in the database
        List<ShipmentTracking> shipmentTrackingList = shipmentTrackingRepository.findAll();
        assertThat(shipmentTrackingList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shipmentTrackingSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateShipmentTrackingWithPatch() throws Exception {
        // Initialize the database
        shipmentTrackingRepository.saveAndFlush(shipmentTracking);

        int databaseSizeBeforeUpdate = shipmentTrackingRepository.findAll().size();

        // Update the shipmentTracking using partial update
        ShipmentTracking partialUpdatedShipmentTracking = new ShipmentTracking();
        partialUpdatedShipmentTracking.setId(shipmentTracking.getId());

        partialUpdatedShipmentTracking
            .status(UPDATED_STATUS)
            .description(UPDATED_DESCRIPTION)
            .facilityName(UPDATED_FACILITY_NAME)
            .exceptionReason(UPDATED_EXCEPTION_REASON);

        restShipmentTrackingMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedShipmentTracking.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedShipmentTracking))
            )
            .andExpect(status().isOk());

        // Validate the ShipmentTracking in the database
        List<ShipmentTracking> shipmentTrackingList = shipmentTrackingRepository.findAll();
        assertThat(shipmentTrackingList).hasSize(databaseSizeBeforeUpdate);
        ShipmentTracking testShipmentTracking = shipmentTrackingList.get(shipmentTrackingList.size() - 1);
        assertThat(testShipmentTracking.getStatus()).isEqualTo(UPDATED_STATUS);
        assertThat(testShipmentTracking.getLocation()).isEqualTo(DEFAULT_LOCATION);
        assertThat(testShipmentTracking.getTimestamp()).isEqualTo(DEFAULT_TIMESTAMP);
        assertThat(testShipmentTracking.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testShipmentTracking.getIsPublic()).isEqualTo(DEFAULT_IS_PUBLIC);
        assertThat(testShipmentTracking.getCarrierCode()).isEqualTo(DEFAULT_CARRIER_CODE);
        assertThat(testShipmentTracking.getFacilityName()).isEqualTo(UPDATED_FACILITY_NAME);
        assertThat(testShipmentTracking.getNextExpectedUpdate()).isEqualTo(DEFAULT_NEXT_EXPECTED_UPDATE);
        assertThat(testShipmentTracking.getDeliveryException()).isEqualTo(DEFAULT_DELIVERY_EXCEPTION);
        assertThat(testShipmentTracking.getExceptionReason()).isEqualTo(UPDATED_EXCEPTION_REASON);
    }

    @Test
    @Transactional
    void fullUpdateShipmentTrackingWithPatch() throws Exception {
        // Initialize the database
        shipmentTrackingRepository.saveAndFlush(shipmentTracking);

        int databaseSizeBeforeUpdate = shipmentTrackingRepository.findAll().size();

        // Update the shipmentTracking using partial update
        ShipmentTracking partialUpdatedShipmentTracking = new ShipmentTracking();
        partialUpdatedShipmentTracking.setId(shipmentTracking.getId());

        partialUpdatedShipmentTracking
            .status(UPDATED_STATUS)
            .location(UPDATED_LOCATION)
            .timestamp(UPDATED_TIMESTAMP)
            .description(UPDATED_DESCRIPTION)
            .isPublic(UPDATED_IS_PUBLIC)
            .carrierCode(UPDATED_CARRIER_CODE)
            .facilityName(UPDATED_FACILITY_NAME)
            .nextExpectedUpdate(UPDATED_NEXT_EXPECTED_UPDATE)
            .deliveryException(UPDATED_DELIVERY_EXCEPTION)
            .exceptionReason(UPDATED_EXCEPTION_REASON);

        restShipmentTrackingMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedShipmentTracking.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedShipmentTracking))
            )
            .andExpect(status().isOk());

        // Validate the ShipmentTracking in the database
        List<ShipmentTracking> shipmentTrackingList = shipmentTrackingRepository.findAll();
        assertThat(shipmentTrackingList).hasSize(databaseSizeBeforeUpdate);
        ShipmentTracking testShipmentTracking = shipmentTrackingList.get(shipmentTrackingList.size() - 1);
        assertThat(testShipmentTracking.getStatus()).isEqualTo(UPDATED_STATUS);
        assertThat(testShipmentTracking.getLocation()).isEqualTo(UPDATED_LOCATION);
        assertThat(testShipmentTracking.getTimestamp()).isEqualTo(UPDATED_TIMESTAMP);
        assertThat(testShipmentTracking.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testShipmentTracking.getIsPublic()).isEqualTo(UPDATED_IS_PUBLIC);
        assertThat(testShipmentTracking.getCarrierCode()).isEqualTo(UPDATED_CARRIER_CODE);
        assertThat(testShipmentTracking.getFacilityName()).isEqualTo(UPDATED_FACILITY_NAME);
        assertThat(testShipmentTracking.getNextExpectedUpdate()).isEqualTo(UPDATED_NEXT_EXPECTED_UPDATE);
        assertThat(testShipmentTracking.getDeliveryException()).isEqualTo(UPDATED_DELIVERY_EXCEPTION);
        assertThat(testShipmentTracking.getExceptionReason()).isEqualTo(UPDATED_EXCEPTION_REASON);
    }

    @Test
    @Transactional
    void patchNonExistingShipmentTracking() throws Exception {
        int databaseSizeBeforeUpdate = shipmentTrackingRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shipmentTrackingSearchRepository.findAll());
        shipmentTracking.setId(count.incrementAndGet());

        // Create the ShipmentTracking
        ShipmentTrackingDTO shipmentTrackingDTO = shipmentTrackingMapper.toDto(shipmentTracking);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restShipmentTrackingMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, shipmentTrackingDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(shipmentTrackingDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ShipmentTracking in the database
        List<ShipmentTracking> shipmentTrackingList = shipmentTrackingRepository.findAll();
        assertThat(shipmentTrackingList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shipmentTrackingSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchShipmentTracking() throws Exception {
        int databaseSizeBeforeUpdate = shipmentTrackingRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shipmentTrackingSearchRepository.findAll());
        shipmentTracking.setId(count.incrementAndGet());

        // Create the ShipmentTracking
        ShipmentTrackingDTO shipmentTrackingDTO = shipmentTrackingMapper.toDto(shipmentTracking);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restShipmentTrackingMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(shipmentTrackingDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ShipmentTracking in the database
        List<ShipmentTracking> shipmentTrackingList = shipmentTrackingRepository.findAll();
        assertThat(shipmentTrackingList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shipmentTrackingSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamShipmentTracking() throws Exception {
        int databaseSizeBeforeUpdate = shipmentTrackingRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shipmentTrackingSearchRepository.findAll());
        shipmentTracking.setId(count.incrementAndGet());

        // Create the ShipmentTracking
        ShipmentTrackingDTO shipmentTrackingDTO = shipmentTrackingMapper.toDto(shipmentTracking);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restShipmentTrackingMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(shipmentTrackingDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the ShipmentTracking in the database
        List<ShipmentTracking> shipmentTrackingList = shipmentTrackingRepository.findAll();
        assertThat(shipmentTrackingList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shipmentTrackingSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteShipmentTracking() throws Exception {
        // Initialize the database
        shipmentTrackingRepository.saveAndFlush(shipmentTracking);
        shipmentTrackingRepository.save(shipmentTracking);
        shipmentTrackingSearchRepository.save(shipmentTracking);

        int databaseSizeBeforeDelete = shipmentTrackingRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shipmentTrackingSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the shipmentTracking
        restShipmentTrackingMockMvc
            .perform(delete(ENTITY_API_URL_ID, shipmentTracking.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<ShipmentTracking> shipmentTrackingList = shipmentTrackingRepository.findAll();
        assertThat(shipmentTrackingList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shipmentTrackingSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchShipmentTracking() throws Exception {
        // Initialize the database
        shipmentTracking = shipmentTrackingRepository.saveAndFlush(shipmentTracking);
        shipmentTrackingSearchRepository.save(shipmentTracking);

        // Search the shipmentTracking
        restShipmentTrackingMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + shipmentTracking.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(shipmentTracking.getId().intValue())))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].location").value(hasItem(DEFAULT_LOCATION)))
            .andExpect(jsonPath("$.[*].timestamp").value(hasItem(DEFAULT_TIMESTAMP.toString())))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].isPublic").value(hasItem(DEFAULT_IS_PUBLIC.booleanValue())))
            .andExpect(jsonPath("$.[*].carrierCode").value(hasItem(DEFAULT_CARRIER_CODE)))
            .andExpect(jsonPath("$.[*].facilityName").value(hasItem(DEFAULT_FACILITY_NAME)))
            .andExpect(jsonPath("$.[*].nextExpectedUpdate").value(hasItem(DEFAULT_NEXT_EXPECTED_UPDATE.toString())))
            .andExpect(jsonPath("$.[*].deliveryException").value(hasItem(DEFAULT_DELIVERY_EXCEPTION.booleanValue())))
            .andExpect(jsonPath("$.[*].exceptionReason").value(hasItem(DEFAULT_EXCEPTION_REASON)));
    }
}
