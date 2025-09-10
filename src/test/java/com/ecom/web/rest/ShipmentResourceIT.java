package com.ecom.web.rest;

import static com.ecom.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.DeliveryAttempt;
import com.ecom.domain.Order;
import com.ecom.domain.Shipment;
import com.ecom.domain.ShipmentTracking;
import com.ecom.domain.ShippingMethod;
import com.ecom.domain.enumeration.ShipmentStatus;
import com.ecom.repository.ShipmentRepository;
import com.ecom.repository.search.ShipmentSearchRepository;
import com.ecom.service.criteria.ShipmentCriteria;
import com.ecom.service.dto.ShipmentDTO;
import com.ecom.service.mapper.ShipmentMapper;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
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
 * Integration tests for the {@link ShipmentResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ShipmentResourceIT {

    private static final String DEFAULT_TRACKING_NUMBER = "AAAAAAAAAA";
    private static final String UPDATED_TRACKING_NUMBER = "BBBBBBBBBB";

    private static final String DEFAULT_CARRIER = "AAAAAAAAAA";
    private static final String UPDATED_CARRIER = "BBBBBBBBBB";

    private static final String DEFAULT_CARRIER_SERVICE = "AAAAAAAAAA";
    private static final String UPDATED_CARRIER_SERVICE = "BBBBBBBBBB";

    private static final ShipmentStatus DEFAULT_STATUS = ShipmentStatus.PENDING;
    private static final ShipmentStatus UPDATED_STATUS = ShipmentStatus.LABEL_CREATED;

    private static final Instant DEFAULT_SHIPPED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_SHIPPED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final LocalDate DEFAULT_ESTIMATED_DELIVERY_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_ESTIMATED_DELIVERY_DATE = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_ESTIMATED_DELIVERY_DATE = LocalDate.ofEpochDay(-1L);

    private static final LocalDate DEFAULT_ACTUAL_DELIVERY_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_ACTUAL_DELIVERY_DATE = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_ACTUAL_DELIVERY_DATE = LocalDate.ofEpochDay(-1L);

    private static final Double DEFAULT_WEIGHT = 0D;
    private static final Double UPDATED_WEIGHT = 1D;
    private static final Double SMALLER_WEIGHT = 0D - 1D;

    private static final String DEFAULT_DIMENSIONS = "AAAAAAAAAA";
    private static final String UPDATED_DIMENSIONS = "BBBBBBBBBB";

    private static final Integer DEFAULT_PACKAGE_COUNT = 1;
    private static final Integer UPDATED_PACKAGE_COUNT = 2;
    private static final Integer SMALLER_PACKAGE_COUNT = 1 - 1;

    private static final BigDecimal DEFAULT_SHIPPING_COST = new BigDecimal(0);
    private static final BigDecimal UPDATED_SHIPPING_COST = new BigDecimal(1);
    private static final BigDecimal SMALLER_SHIPPING_COST = new BigDecimal(0 - 1);

    private static final BigDecimal DEFAULT_INSURANCE_VALUE = new BigDecimal(0);
    private static final BigDecimal UPDATED_INSURANCE_VALUE = new BigDecimal(1);
    private static final BigDecimal SMALLER_INSURANCE_VALUE = new BigDecimal(0 - 1);

    private static final BigDecimal DEFAULT_COD_AMOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_COD_AMOUNT = new BigDecimal(1);
    private static final BigDecimal SMALLER_COD_AMOUNT = new BigDecimal(0 - 1);

    private static final String DEFAULT_DELIVERY_INSTRUCTIONS = "AAAAAAAAAA";
    private static final String UPDATED_DELIVERY_INSTRUCTIONS = "BBBBBBBBBB";

    private static final String DEFAULT_PICKUP_LOCATION = "AAAAAAAAAA";
    private static final String UPDATED_PICKUP_LOCATION = "BBBBBBBBBB";

    private static final String DEFAULT_DELIVERY_LOCATION = "AAAAAAAAAA";
    private static final String UPDATED_DELIVERY_LOCATION = "BBBBBBBBBB";

    private static final String DEFAULT_DELIVERED_TO = "AAAAAAAAAA";
    private static final String UPDATED_DELIVERED_TO = "BBBBBBBBBB";

    private static final String DEFAULT_DELIVERY_SIGNATURE = "AAAAAAAAAA";
    private static final String UPDATED_DELIVERY_SIGNATURE = "BBBBBBBBBB";

    private static final String DEFAULT_FAILURE_REASON = "AAAAAAAAAA";
    private static final String UPDATED_FAILURE_REASON = "BBBBBBBBBB";

    private static final Boolean DEFAULT_RETURN_TO_SENDER = false;
    private static final Boolean UPDATED_RETURN_TO_SENDER = true;

    private static final String DEFAULT_NOTES = "AAAAAAAAAA";
    private static final String UPDATED_NOTES = "BBBBBBBBBB";

    private static final Instant DEFAULT_CREATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_UPDATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_UPDATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/shipments";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/shipments";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ShipmentRepository shipmentRepository;

    @Autowired
    private ShipmentMapper shipmentMapper;

    @Autowired
    private ShipmentSearchRepository shipmentSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restShipmentMockMvc;

    private Shipment shipment;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Shipment createEntity(EntityManager em) {
        Shipment shipment = new Shipment()
            .trackingNumber(DEFAULT_TRACKING_NUMBER)
            .carrier(DEFAULT_CARRIER)
            .carrierService(DEFAULT_CARRIER_SERVICE)
            .status(DEFAULT_STATUS)
            .shippedDate(DEFAULT_SHIPPED_DATE)
            .estimatedDeliveryDate(DEFAULT_ESTIMATED_DELIVERY_DATE)
            .actualDeliveryDate(DEFAULT_ACTUAL_DELIVERY_DATE)
            .weight(DEFAULT_WEIGHT)
            .dimensions(DEFAULT_DIMENSIONS)
            .packageCount(DEFAULT_PACKAGE_COUNT)
            .shippingCost(DEFAULT_SHIPPING_COST)
            .insuranceValue(DEFAULT_INSURANCE_VALUE)
            .codAmount(DEFAULT_COD_AMOUNT)
            .deliveryInstructions(DEFAULT_DELIVERY_INSTRUCTIONS)
            .pickupLocation(DEFAULT_PICKUP_LOCATION)
            .deliveryLocation(DEFAULT_DELIVERY_LOCATION)
            .deliveredTo(DEFAULT_DELIVERED_TO)
            .deliverySignature(DEFAULT_DELIVERY_SIGNATURE)
            .failureReason(DEFAULT_FAILURE_REASON)
            .returnToSender(DEFAULT_RETURN_TO_SENDER)
            .notes(DEFAULT_NOTES)
            .createdAt(DEFAULT_CREATED_AT)
            .updatedAt(DEFAULT_UPDATED_AT);
        return shipment;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Shipment createUpdatedEntity(EntityManager em) {
        Shipment shipment = new Shipment()
            .trackingNumber(UPDATED_TRACKING_NUMBER)
            .carrier(UPDATED_CARRIER)
            .carrierService(UPDATED_CARRIER_SERVICE)
            .status(UPDATED_STATUS)
            .shippedDate(UPDATED_SHIPPED_DATE)
            .estimatedDeliveryDate(UPDATED_ESTIMATED_DELIVERY_DATE)
            .actualDeliveryDate(UPDATED_ACTUAL_DELIVERY_DATE)
            .weight(UPDATED_WEIGHT)
            .dimensions(UPDATED_DIMENSIONS)
            .packageCount(UPDATED_PACKAGE_COUNT)
            .shippingCost(UPDATED_SHIPPING_COST)
            .insuranceValue(UPDATED_INSURANCE_VALUE)
            .codAmount(UPDATED_COD_AMOUNT)
            .deliveryInstructions(UPDATED_DELIVERY_INSTRUCTIONS)
            .pickupLocation(UPDATED_PICKUP_LOCATION)
            .deliveryLocation(UPDATED_DELIVERY_LOCATION)
            .deliveredTo(UPDATED_DELIVERED_TO)
            .deliverySignature(UPDATED_DELIVERY_SIGNATURE)
            .failureReason(UPDATED_FAILURE_REASON)
            .returnToSender(UPDATED_RETURN_TO_SENDER)
            .notes(UPDATED_NOTES)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT);
        return shipment;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        shipmentSearchRepository.deleteAll();
        assertThat(shipmentSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        shipment = createEntity(em);
    }

    @Test
    @Transactional
    void createShipment() throws Exception {
        int databaseSizeBeforeCreate = shipmentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shipmentSearchRepository.findAll());
        // Create the Shipment
        ShipmentDTO shipmentDTO = shipmentMapper.toDto(shipment);
        restShipmentMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(shipmentDTO)))
            .andExpect(status().isCreated());

        // Validate the Shipment in the database
        List<Shipment> shipmentList = shipmentRepository.findAll();
        assertThat(shipmentList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(shipmentSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        Shipment testShipment = shipmentList.get(shipmentList.size() - 1);
        assertThat(testShipment.getTrackingNumber()).isEqualTo(DEFAULT_TRACKING_NUMBER);
        assertThat(testShipment.getCarrier()).isEqualTo(DEFAULT_CARRIER);
        assertThat(testShipment.getCarrierService()).isEqualTo(DEFAULT_CARRIER_SERVICE);
        assertThat(testShipment.getStatus()).isEqualTo(DEFAULT_STATUS);
        assertThat(testShipment.getShippedDate()).isEqualTo(DEFAULT_SHIPPED_DATE);
        assertThat(testShipment.getEstimatedDeliveryDate()).isEqualTo(DEFAULT_ESTIMATED_DELIVERY_DATE);
        assertThat(testShipment.getActualDeliveryDate()).isEqualTo(DEFAULT_ACTUAL_DELIVERY_DATE);
        assertThat(testShipment.getWeight()).isEqualTo(DEFAULT_WEIGHT);
        assertThat(testShipment.getDimensions()).isEqualTo(DEFAULT_DIMENSIONS);
        assertThat(testShipment.getPackageCount()).isEqualTo(DEFAULT_PACKAGE_COUNT);
        assertThat(testShipment.getShippingCost()).isEqualByComparingTo(DEFAULT_SHIPPING_COST);
        assertThat(testShipment.getInsuranceValue()).isEqualByComparingTo(DEFAULT_INSURANCE_VALUE);
        assertThat(testShipment.getCodAmount()).isEqualByComparingTo(DEFAULT_COD_AMOUNT);
        assertThat(testShipment.getDeliveryInstructions()).isEqualTo(DEFAULT_DELIVERY_INSTRUCTIONS);
        assertThat(testShipment.getPickupLocation()).isEqualTo(DEFAULT_PICKUP_LOCATION);
        assertThat(testShipment.getDeliveryLocation()).isEqualTo(DEFAULT_DELIVERY_LOCATION);
        assertThat(testShipment.getDeliveredTo()).isEqualTo(DEFAULT_DELIVERED_TO);
        assertThat(testShipment.getDeliverySignature()).isEqualTo(DEFAULT_DELIVERY_SIGNATURE);
        assertThat(testShipment.getFailureReason()).isEqualTo(DEFAULT_FAILURE_REASON);
        assertThat(testShipment.getReturnToSender()).isEqualTo(DEFAULT_RETURN_TO_SENDER);
        assertThat(testShipment.getNotes()).isEqualTo(DEFAULT_NOTES);
        assertThat(testShipment.getCreatedAt()).isEqualTo(DEFAULT_CREATED_AT);
        assertThat(testShipment.getUpdatedAt()).isEqualTo(DEFAULT_UPDATED_AT);
    }

    @Test
    @Transactional
    void createShipmentWithExistingId() throws Exception {
        // Create the Shipment with an existing ID
        shipment.setId(1L);
        ShipmentDTO shipmentDTO = shipmentMapper.toDto(shipment);

        int databaseSizeBeforeCreate = shipmentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shipmentSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restShipmentMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(shipmentDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Shipment in the database
        List<Shipment> shipmentList = shipmentRepository.findAll();
        assertThat(shipmentList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shipmentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        int databaseSizeBeforeTest = shipmentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shipmentSearchRepository.findAll());
        // set the field null
        shipment.setStatus(null);

        // Create the Shipment, which fails.
        ShipmentDTO shipmentDTO = shipmentMapper.toDto(shipment);

        restShipmentMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(shipmentDTO)))
            .andExpect(status().isBadRequest());

        List<Shipment> shipmentList = shipmentRepository.findAll();
        assertThat(shipmentList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shipmentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllShipments() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList
        restShipmentMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(shipment.getId().intValue())))
            .andExpect(jsonPath("$.[*].trackingNumber").value(hasItem(DEFAULT_TRACKING_NUMBER)))
            .andExpect(jsonPath("$.[*].carrier").value(hasItem(DEFAULT_CARRIER)))
            .andExpect(jsonPath("$.[*].carrierService").value(hasItem(DEFAULT_CARRIER_SERVICE)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].shippedDate").value(hasItem(DEFAULT_SHIPPED_DATE.toString())))
            .andExpect(jsonPath("$.[*].estimatedDeliveryDate").value(hasItem(DEFAULT_ESTIMATED_DELIVERY_DATE.toString())))
            .andExpect(jsonPath("$.[*].actualDeliveryDate").value(hasItem(DEFAULT_ACTUAL_DELIVERY_DATE.toString())))
            .andExpect(jsonPath("$.[*].weight").value(hasItem(DEFAULT_WEIGHT.doubleValue())))
            .andExpect(jsonPath("$.[*].dimensions").value(hasItem(DEFAULT_DIMENSIONS)))
            .andExpect(jsonPath("$.[*].packageCount").value(hasItem(DEFAULT_PACKAGE_COUNT)))
            .andExpect(jsonPath("$.[*].shippingCost").value(hasItem(sameNumber(DEFAULT_SHIPPING_COST))))
            .andExpect(jsonPath("$.[*].insuranceValue").value(hasItem(sameNumber(DEFAULT_INSURANCE_VALUE))))
            .andExpect(jsonPath("$.[*].codAmount").value(hasItem(sameNumber(DEFAULT_COD_AMOUNT))))
            .andExpect(jsonPath("$.[*].deliveryInstructions").value(hasItem(DEFAULT_DELIVERY_INSTRUCTIONS)))
            .andExpect(jsonPath("$.[*].pickupLocation").value(hasItem(DEFAULT_PICKUP_LOCATION)))
            .andExpect(jsonPath("$.[*].deliveryLocation").value(hasItem(DEFAULT_DELIVERY_LOCATION)))
            .andExpect(jsonPath("$.[*].deliveredTo").value(hasItem(DEFAULT_DELIVERED_TO)))
            .andExpect(jsonPath("$.[*].deliverySignature").value(hasItem(DEFAULT_DELIVERY_SIGNATURE)))
            .andExpect(jsonPath("$.[*].failureReason").value(hasItem(DEFAULT_FAILURE_REASON)))
            .andExpect(jsonPath("$.[*].returnToSender").value(hasItem(DEFAULT_RETURN_TO_SENDER.booleanValue())))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES.toString())))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())))
            .andExpect(jsonPath("$.[*].updatedAt").value(hasItem(DEFAULT_UPDATED_AT.toString())));
    }

    @Test
    @Transactional
    void getShipment() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get the shipment
        restShipmentMockMvc
            .perform(get(ENTITY_API_URL_ID, shipment.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(shipment.getId().intValue()))
            .andExpect(jsonPath("$.trackingNumber").value(DEFAULT_TRACKING_NUMBER))
            .andExpect(jsonPath("$.carrier").value(DEFAULT_CARRIER))
            .andExpect(jsonPath("$.carrierService").value(DEFAULT_CARRIER_SERVICE))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.shippedDate").value(DEFAULT_SHIPPED_DATE.toString()))
            .andExpect(jsonPath("$.estimatedDeliveryDate").value(DEFAULT_ESTIMATED_DELIVERY_DATE.toString()))
            .andExpect(jsonPath("$.actualDeliveryDate").value(DEFAULT_ACTUAL_DELIVERY_DATE.toString()))
            .andExpect(jsonPath("$.weight").value(DEFAULT_WEIGHT.doubleValue()))
            .andExpect(jsonPath("$.dimensions").value(DEFAULT_DIMENSIONS))
            .andExpect(jsonPath("$.packageCount").value(DEFAULT_PACKAGE_COUNT))
            .andExpect(jsonPath("$.shippingCost").value(sameNumber(DEFAULT_SHIPPING_COST)))
            .andExpect(jsonPath("$.insuranceValue").value(sameNumber(DEFAULT_INSURANCE_VALUE)))
            .andExpect(jsonPath("$.codAmount").value(sameNumber(DEFAULT_COD_AMOUNT)))
            .andExpect(jsonPath("$.deliveryInstructions").value(DEFAULT_DELIVERY_INSTRUCTIONS))
            .andExpect(jsonPath("$.pickupLocation").value(DEFAULT_PICKUP_LOCATION))
            .andExpect(jsonPath("$.deliveryLocation").value(DEFAULT_DELIVERY_LOCATION))
            .andExpect(jsonPath("$.deliveredTo").value(DEFAULT_DELIVERED_TO))
            .andExpect(jsonPath("$.deliverySignature").value(DEFAULT_DELIVERY_SIGNATURE))
            .andExpect(jsonPath("$.failureReason").value(DEFAULT_FAILURE_REASON))
            .andExpect(jsonPath("$.returnToSender").value(DEFAULT_RETURN_TO_SENDER.booleanValue()))
            .andExpect(jsonPath("$.notes").value(DEFAULT_NOTES.toString()))
            .andExpect(jsonPath("$.createdAt").value(DEFAULT_CREATED_AT.toString()))
            .andExpect(jsonPath("$.updatedAt").value(DEFAULT_UPDATED_AT.toString()));
    }

    @Test
    @Transactional
    void getShipmentsByIdFiltering() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        Long id = shipment.getId();

        defaultShipmentShouldBeFound("id.equals=" + id);
        defaultShipmentShouldNotBeFound("id.notEquals=" + id);

        defaultShipmentShouldBeFound("id.greaterThanOrEqual=" + id);
        defaultShipmentShouldNotBeFound("id.greaterThan=" + id);

        defaultShipmentShouldBeFound("id.lessThanOrEqual=" + id);
        defaultShipmentShouldNotBeFound("id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllShipmentsByTrackingNumberIsEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where trackingNumber equals to DEFAULT_TRACKING_NUMBER
        defaultShipmentShouldBeFound("trackingNumber.equals=" + DEFAULT_TRACKING_NUMBER);

        // Get all the shipmentList where trackingNumber equals to UPDATED_TRACKING_NUMBER
        defaultShipmentShouldNotBeFound("trackingNumber.equals=" + UPDATED_TRACKING_NUMBER);
    }

    @Test
    @Transactional
    void getAllShipmentsByTrackingNumberIsInShouldWork() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where trackingNumber in DEFAULT_TRACKING_NUMBER or UPDATED_TRACKING_NUMBER
        defaultShipmentShouldBeFound("trackingNumber.in=" + DEFAULT_TRACKING_NUMBER + "," + UPDATED_TRACKING_NUMBER);

        // Get all the shipmentList where trackingNumber equals to UPDATED_TRACKING_NUMBER
        defaultShipmentShouldNotBeFound("trackingNumber.in=" + UPDATED_TRACKING_NUMBER);
    }

    @Test
    @Transactional
    void getAllShipmentsByTrackingNumberIsNullOrNotNull() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where trackingNumber is not null
        defaultShipmentShouldBeFound("trackingNumber.specified=true");

        // Get all the shipmentList where trackingNumber is null
        defaultShipmentShouldNotBeFound("trackingNumber.specified=false");
    }

    @Test
    @Transactional
    void getAllShipmentsByTrackingNumberContainsSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where trackingNumber contains DEFAULT_TRACKING_NUMBER
        defaultShipmentShouldBeFound("trackingNumber.contains=" + DEFAULT_TRACKING_NUMBER);

        // Get all the shipmentList where trackingNumber contains UPDATED_TRACKING_NUMBER
        defaultShipmentShouldNotBeFound("trackingNumber.contains=" + UPDATED_TRACKING_NUMBER);
    }

    @Test
    @Transactional
    void getAllShipmentsByTrackingNumberNotContainsSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where trackingNumber does not contain DEFAULT_TRACKING_NUMBER
        defaultShipmentShouldNotBeFound("trackingNumber.doesNotContain=" + DEFAULT_TRACKING_NUMBER);

        // Get all the shipmentList where trackingNumber does not contain UPDATED_TRACKING_NUMBER
        defaultShipmentShouldBeFound("trackingNumber.doesNotContain=" + UPDATED_TRACKING_NUMBER);
    }

    @Test
    @Transactional
    void getAllShipmentsByCarrierIsEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where carrier equals to DEFAULT_CARRIER
        defaultShipmentShouldBeFound("carrier.equals=" + DEFAULT_CARRIER);

        // Get all the shipmentList where carrier equals to UPDATED_CARRIER
        defaultShipmentShouldNotBeFound("carrier.equals=" + UPDATED_CARRIER);
    }

    @Test
    @Transactional
    void getAllShipmentsByCarrierIsInShouldWork() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where carrier in DEFAULT_CARRIER or UPDATED_CARRIER
        defaultShipmentShouldBeFound("carrier.in=" + DEFAULT_CARRIER + "," + UPDATED_CARRIER);

        // Get all the shipmentList where carrier equals to UPDATED_CARRIER
        defaultShipmentShouldNotBeFound("carrier.in=" + UPDATED_CARRIER);
    }

    @Test
    @Transactional
    void getAllShipmentsByCarrierIsNullOrNotNull() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where carrier is not null
        defaultShipmentShouldBeFound("carrier.specified=true");

        // Get all the shipmentList where carrier is null
        defaultShipmentShouldNotBeFound("carrier.specified=false");
    }

    @Test
    @Transactional
    void getAllShipmentsByCarrierContainsSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where carrier contains DEFAULT_CARRIER
        defaultShipmentShouldBeFound("carrier.contains=" + DEFAULT_CARRIER);

        // Get all the shipmentList where carrier contains UPDATED_CARRIER
        defaultShipmentShouldNotBeFound("carrier.contains=" + UPDATED_CARRIER);
    }

    @Test
    @Transactional
    void getAllShipmentsByCarrierNotContainsSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where carrier does not contain DEFAULT_CARRIER
        defaultShipmentShouldNotBeFound("carrier.doesNotContain=" + DEFAULT_CARRIER);

        // Get all the shipmentList where carrier does not contain UPDATED_CARRIER
        defaultShipmentShouldBeFound("carrier.doesNotContain=" + UPDATED_CARRIER);
    }

    @Test
    @Transactional
    void getAllShipmentsByCarrierServiceIsEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where carrierService equals to DEFAULT_CARRIER_SERVICE
        defaultShipmentShouldBeFound("carrierService.equals=" + DEFAULT_CARRIER_SERVICE);

        // Get all the shipmentList where carrierService equals to UPDATED_CARRIER_SERVICE
        defaultShipmentShouldNotBeFound("carrierService.equals=" + UPDATED_CARRIER_SERVICE);
    }

    @Test
    @Transactional
    void getAllShipmentsByCarrierServiceIsInShouldWork() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where carrierService in DEFAULT_CARRIER_SERVICE or UPDATED_CARRIER_SERVICE
        defaultShipmentShouldBeFound("carrierService.in=" + DEFAULT_CARRIER_SERVICE + "," + UPDATED_CARRIER_SERVICE);

        // Get all the shipmentList where carrierService equals to UPDATED_CARRIER_SERVICE
        defaultShipmentShouldNotBeFound("carrierService.in=" + UPDATED_CARRIER_SERVICE);
    }

    @Test
    @Transactional
    void getAllShipmentsByCarrierServiceIsNullOrNotNull() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where carrierService is not null
        defaultShipmentShouldBeFound("carrierService.specified=true");

        // Get all the shipmentList where carrierService is null
        defaultShipmentShouldNotBeFound("carrierService.specified=false");
    }

    @Test
    @Transactional
    void getAllShipmentsByCarrierServiceContainsSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where carrierService contains DEFAULT_CARRIER_SERVICE
        defaultShipmentShouldBeFound("carrierService.contains=" + DEFAULT_CARRIER_SERVICE);

        // Get all the shipmentList where carrierService contains UPDATED_CARRIER_SERVICE
        defaultShipmentShouldNotBeFound("carrierService.contains=" + UPDATED_CARRIER_SERVICE);
    }

    @Test
    @Transactional
    void getAllShipmentsByCarrierServiceNotContainsSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where carrierService does not contain DEFAULT_CARRIER_SERVICE
        defaultShipmentShouldNotBeFound("carrierService.doesNotContain=" + DEFAULT_CARRIER_SERVICE);

        // Get all the shipmentList where carrierService does not contain UPDATED_CARRIER_SERVICE
        defaultShipmentShouldBeFound("carrierService.doesNotContain=" + UPDATED_CARRIER_SERVICE);
    }

    @Test
    @Transactional
    void getAllShipmentsByStatusIsEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where status equals to DEFAULT_STATUS
        defaultShipmentShouldBeFound("status.equals=" + DEFAULT_STATUS);

        // Get all the shipmentList where status equals to UPDATED_STATUS
        defaultShipmentShouldNotBeFound("status.equals=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllShipmentsByStatusIsInShouldWork() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where status in DEFAULT_STATUS or UPDATED_STATUS
        defaultShipmentShouldBeFound("status.in=" + DEFAULT_STATUS + "," + UPDATED_STATUS);

        // Get all the shipmentList where status equals to UPDATED_STATUS
        defaultShipmentShouldNotBeFound("status.in=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllShipmentsByStatusIsNullOrNotNull() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where status is not null
        defaultShipmentShouldBeFound("status.specified=true");

        // Get all the shipmentList where status is null
        defaultShipmentShouldNotBeFound("status.specified=false");
    }

    @Test
    @Transactional
    void getAllShipmentsByShippedDateIsEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where shippedDate equals to DEFAULT_SHIPPED_DATE
        defaultShipmentShouldBeFound("shippedDate.equals=" + DEFAULT_SHIPPED_DATE);

        // Get all the shipmentList where shippedDate equals to UPDATED_SHIPPED_DATE
        defaultShipmentShouldNotBeFound("shippedDate.equals=" + UPDATED_SHIPPED_DATE);
    }

    @Test
    @Transactional
    void getAllShipmentsByShippedDateIsInShouldWork() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where shippedDate in DEFAULT_SHIPPED_DATE or UPDATED_SHIPPED_DATE
        defaultShipmentShouldBeFound("shippedDate.in=" + DEFAULT_SHIPPED_DATE + "," + UPDATED_SHIPPED_DATE);

        // Get all the shipmentList where shippedDate equals to UPDATED_SHIPPED_DATE
        defaultShipmentShouldNotBeFound("shippedDate.in=" + UPDATED_SHIPPED_DATE);
    }

    @Test
    @Transactional
    void getAllShipmentsByShippedDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where shippedDate is not null
        defaultShipmentShouldBeFound("shippedDate.specified=true");

        // Get all the shipmentList where shippedDate is null
        defaultShipmentShouldNotBeFound("shippedDate.specified=false");
    }

    @Test
    @Transactional
    void getAllShipmentsByEstimatedDeliveryDateIsEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where estimatedDeliveryDate equals to DEFAULT_ESTIMATED_DELIVERY_DATE
        defaultShipmentShouldBeFound("estimatedDeliveryDate.equals=" + DEFAULT_ESTIMATED_DELIVERY_DATE);

        // Get all the shipmentList where estimatedDeliveryDate equals to UPDATED_ESTIMATED_DELIVERY_DATE
        defaultShipmentShouldNotBeFound("estimatedDeliveryDate.equals=" + UPDATED_ESTIMATED_DELIVERY_DATE);
    }

    @Test
    @Transactional
    void getAllShipmentsByEstimatedDeliveryDateIsInShouldWork() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where estimatedDeliveryDate in DEFAULT_ESTIMATED_DELIVERY_DATE or UPDATED_ESTIMATED_DELIVERY_DATE
        defaultShipmentShouldBeFound("estimatedDeliveryDate.in=" + DEFAULT_ESTIMATED_DELIVERY_DATE + "," + UPDATED_ESTIMATED_DELIVERY_DATE);

        // Get all the shipmentList where estimatedDeliveryDate equals to UPDATED_ESTIMATED_DELIVERY_DATE
        defaultShipmentShouldNotBeFound("estimatedDeliveryDate.in=" + UPDATED_ESTIMATED_DELIVERY_DATE);
    }

    @Test
    @Transactional
    void getAllShipmentsByEstimatedDeliveryDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where estimatedDeliveryDate is not null
        defaultShipmentShouldBeFound("estimatedDeliveryDate.specified=true");

        // Get all the shipmentList where estimatedDeliveryDate is null
        defaultShipmentShouldNotBeFound("estimatedDeliveryDate.specified=false");
    }

    @Test
    @Transactional
    void getAllShipmentsByEstimatedDeliveryDateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where estimatedDeliveryDate is greater than or equal to DEFAULT_ESTIMATED_DELIVERY_DATE
        defaultShipmentShouldBeFound("estimatedDeliveryDate.greaterThanOrEqual=" + DEFAULT_ESTIMATED_DELIVERY_DATE);

        // Get all the shipmentList where estimatedDeliveryDate is greater than or equal to UPDATED_ESTIMATED_DELIVERY_DATE
        defaultShipmentShouldNotBeFound("estimatedDeliveryDate.greaterThanOrEqual=" + UPDATED_ESTIMATED_DELIVERY_DATE);
    }

    @Test
    @Transactional
    void getAllShipmentsByEstimatedDeliveryDateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where estimatedDeliveryDate is less than or equal to DEFAULT_ESTIMATED_DELIVERY_DATE
        defaultShipmentShouldBeFound("estimatedDeliveryDate.lessThanOrEqual=" + DEFAULT_ESTIMATED_DELIVERY_DATE);

        // Get all the shipmentList where estimatedDeliveryDate is less than or equal to SMALLER_ESTIMATED_DELIVERY_DATE
        defaultShipmentShouldNotBeFound("estimatedDeliveryDate.lessThanOrEqual=" + SMALLER_ESTIMATED_DELIVERY_DATE);
    }

    @Test
    @Transactional
    void getAllShipmentsByEstimatedDeliveryDateIsLessThanSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where estimatedDeliveryDate is less than DEFAULT_ESTIMATED_DELIVERY_DATE
        defaultShipmentShouldNotBeFound("estimatedDeliveryDate.lessThan=" + DEFAULT_ESTIMATED_DELIVERY_DATE);

        // Get all the shipmentList where estimatedDeliveryDate is less than UPDATED_ESTIMATED_DELIVERY_DATE
        defaultShipmentShouldBeFound("estimatedDeliveryDate.lessThan=" + UPDATED_ESTIMATED_DELIVERY_DATE);
    }

    @Test
    @Transactional
    void getAllShipmentsByEstimatedDeliveryDateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where estimatedDeliveryDate is greater than DEFAULT_ESTIMATED_DELIVERY_DATE
        defaultShipmentShouldNotBeFound("estimatedDeliveryDate.greaterThan=" + DEFAULT_ESTIMATED_DELIVERY_DATE);

        // Get all the shipmentList where estimatedDeliveryDate is greater than SMALLER_ESTIMATED_DELIVERY_DATE
        defaultShipmentShouldBeFound("estimatedDeliveryDate.greaterThan=" + SMALLER_ESTIMATED_DELIVERY_DATE);
    }

    @Test
    @Transactional
    void getAllShipmentsByActualDeliveryDateIsEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where actualDeliveryDate equals to DEFAULT_ACTUAL_DELIVERY_DATE
        defaultShipmentShouldBeFound("actualDeliveryDate.equals=" + DEFAULT_ACTUAL_DELIVERY_DATE);

        // Get all the shipmentList where actualDeliveryDate equals to UPDATED_ACTUAL_DELIVERY_DATE
        defaultShipmentShouldNotBeFound("actualDeliveryDate.equals=" + UPDATED_ACTUAL_DELIVERY_DATE);
    }

    @Test
    @Transactional
    void getAllShipmentsByActualDeliveryDateIsInShouldWork() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where actualDeliveryDate in DEFAULT_ACTUAL_DELIVERY_DATE or UPDATED_ACTUAL_DELIVERY_DATE
        defaultShipmentShouldBeFound("actualDeliveryDate.in=" + DEFAULT_ACTUAL_DELIVERY_DATE + "," + UPDATED_ACTUAL_DELIVERY_DATE);

        // Get all the shipmentList where actualDeliveryDate equals to UPDATED_ACTUAL_DELIVERY_DATE
        defaultShipmentShouldNotBeFound("actualDeliveryDate.in=" + UPDATED_ACTUAL_DELIVERY_DATE);
    }

    @Test
    @Transactional
    void getAllShipmentsByActualDeliveryDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where actualDeliveryDate is not null
        defaultShipmentShouldBeFound("actualDeliveryDate.specified=true");

        // Get all the shipmentList where actualDeliveryDate is null
        defaultShipmentShouldNotBeFound("actualDeliveryDate.specified=false");
    }

    @Test
    @Transactional
    void getAllShipmentsByActualDeliveryDateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where actualDeliveryDate is greater than or equal to DEFAULT_ACTUAL_DELIVERY_DATE
        defaultShipmentShouldBeFound("actualDeliveryDate.greaterThanOrEqual=" + DEFAULT_ACTUAL_DELIVERY_DATE);

        // Get all the shipmentList where actualDeliveryDate is greater than or equal to UPDATED_ACTUAL_DELIVERY_DATE
        defaultShipmentShouldNotBeFound("actualDeliveryDate.greaterThanOrEqual=" + UPDATED_ACTUAL_DELIVERY_DATE);
    }

    @Test
    @Transactional
    void getAllShipmentsByActualDeliveryDateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where actualDeliveryDate is less than or equal to DEFAULT_ACTUAL_DELIVERY_DATE
        defaultShipmentShouldBeFound("actualDeliveryDate.lessThanOrEqual=" + DEFAULT_ACTUAL_DELIVERY_DATE);

        // Get all the shipmentList where actualDeliveryDate is less than or equal to SMALLER_ACTUAL_DELIVERY_DATE
        defaultShipmentShouldNotBeFound("actualDeliveryDate.lessThanOrEqual=" + SMALLER_ACTUAL_DELIVERY_DATE);
    }

    @Test
    @Transactional
    void getAllShipmentsByActualDeliveryDateIsLessThanSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where actualDeliveryDate is less than DEFAULT_ACTUAL_DELIVERY_DATE
        defaultShipmentShouldNotBeFound("actualDeliveryDate.lessThan=" + DEFAULT_ACTUAL_DELIVERY_DATE);

        // Get all the shipmentList where actualDeliveryDate is less than UPDATED_ACTUAL_DELIVERY_DATE
        defaultShipmentShouldBeFound("actualDeliveryDate.lessThan=" + UPDATED_ACTUAL_DELIVERY_DATE);
    }

    @Test
    @Transactional
    void getAllShipmentsByActualDeliveryDateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where actualDeliveryDate is greater than DEFAULT_ACTUAL_DELIVERY_DATE
        defaultShipmentShouldNotBeFound("actualDeliveryDate.greaterThan=" + DEFAULT_ACTUAL_DELIVERY_DATE);

        // Get all the shipmentList where actualDeliveryDate is greater than SMALLER_ACTUAL_DELIVERY_DATE
        defaultShipmentShouldBeFound("actualDeliveryDate.greaterThan=" + SMALLER_ACTUAL_DELIVERY_DATE);
    }

    @Test
    @Transactional
    void getAllShipmentsByWeightIsEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where weight equals to DEFAULT_WEIGHT
        defaultShipmentShouldBeFound("weight.equals=" + DEFAULT_WEIGHT);

        // Get all the shipmentList where weight equals to UPDATED_WEIGHT
        defaultShipmentShouldNotBeFound("weight.equals=" + UPDATED_WEIGHT);
    }

    @Test
    @Transactional
    void getAllShipmentsByWeightIsInShouldWork() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where weight in DEFAULT_WEIGHT or UPDATED_WEIGHT
        defaultShipmentShouldBeFound("weight.in=" + DEFAULT_WEIGHT + "," + UPDATED_WEIGHT);

        // Get all the shipmentList where weight equals to UPDATED_WEIGHT
        defaultShipmentShouldNotBeFound("weight.in=" + UPDATED_WEIGHT);
    }

    @Test
    @Transactional
    void getAllShipmentsByWeightIsNullOrNotNull() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where weight is not null
        defaultShipmentShouldBeFound("weight.specified=true");

        // Get all the shipmentList where weight is null
        defaultShipmentShouldNotBeFound("weight.specified=false");
    }

    @Test
    @Transactional
    void getAllShipmentsByWeightIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where weight is greater than or equal to DEFAULT_WEIGHT
        defaultShipmentShouldBeFound("weight.greaterThanOrEqual=" + DEFAULT_WEIGHT);

        // Get all the shipmentList where weight is greater than or equal to UPDATED_WEIGHT
        defaultShipmentShouldNotBeFound("weight.greaterThanOrEqual=" + UPDATED_WEIGHT);
    }

    @Test
    @Transactional
    void getAllShipmentsByWeightIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where weight is less than or equal to DEFAULT_WEIGHT
        defaultShipmentShouldBeFound("weight.lessThanOrEqual=" + DEFAULT_WEIGHT);

        // Get all the shipmentList where weight is less than or equal to SMALLER_WEIGHT
        defaultShipmentShouldNotBeFound("weight.lessThanOrEqual=" + SMALLER_WEIGHT);
    }

    @Test
    @Transactional
    void getAllShipmentsByWeightIsLessThanSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where weight is less than DEFAULT_WEIGHT
        defaultShipmentShouldNotBeFound("weight.lessThan=" + DEFAULT_WEIGHT);

        // Get all the shipmentList where weight is less than UPDATED_WEIGHT
        defaultShipmentShouldBeFound("weight.lessThan=" + UPDATED_WEIGHT);
    }

    @Test
    @Transactional
    void getAllShipmentsByWeightIsGreaterThanSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where weight is greater than DEFAULT_WEIGHT
        defaultShipmentShouldNotBeFound("weight.greaterThan=" + DEFAULT_WEIGHT);

        // Get all the shipmentList where weight is greater than SMALLER_WEIGHT
        defaultShipmentShouldBeFound("weight.greaterThan=" + SMALLER_WEIGHT);
    }

    @Test
    @Transactional
    void getAllShipmentsByDimensionsIsEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where dimensions equals to DEFAULT_DIMENSIONS
        defaultShipmentShouldBeFound("dimensions.equals=" + DEFAULT_DIMENSIONS);

        // Get all the shipmentList where dimensions equals to UPDATED_DIMENSIONS
        defaultShipmentShouldNotBeFound("dimensions.equals=" + UPDATED_DIMENSIONS);
    }

    @Test
    @Transactional
    void getAllShipmentsByDimensionsIsInShouldWork() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where dimensions in DEFAULT_DIMENSIONS or UPDATED_DIMENSIONS
        defaultShipmentShouldBeFound("dimensions.in=" + DEFAULT_DIMENSIONS + "," + UPDATED_DIMENSIONS);

        // Get all the shipmentList where dimensions equals to UPDATED_DIMENSIONS
        defaultShipmentShouldNotBeFound("dimensions.in=" + UPDATED_DIMENSIONS);
    }

    @Test
    @Transactional
    void getAllShipmentsByDimensionsIsNullOrNotNull() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where dimensions is not null
        defaultShipmentShouldBeFound("dimensions.specified=true");

        // Get all the shipmentList where dimensions is null
        defaultShipmentShouldNotBeFound("dimensions.specified=false");
    }

    @Test
    @Transactional
    void getAllShipmentsByDimensionsContainsSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where dimensions contains DEFAULT_DIMENSIONS
        defaultShipmentShouldBeFound("dimensions.contains=" + DEFAULT_DIMENSIONS);

        // Get all the shipmentList where dimensions contains UPDATED_DIMENSIONS
        defaultShipmentShouldNotBeFound("dimensions.contains=" + UPDATED_DIMENSIONS);
    }

    @Test
    @Transactional
    void getAllShipmentsByDimensionsNotContainsSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where dimensions does not contain DEFAULT_DIMENSIONS
        defaultShipmentShouldNotBeFound("dimensions.doesNotContain=" + DEFAULT_DIMENSIONS);

        // Get all the shipmentList where dimensions does not contain UPDATED_DIMENSIONS
        defaultShipmentShouldBeFound("dimensions.doesNotContain=" + UPDATED_DIMENSIONS);
    }

    @Test
    @Transactional
    void getAllShipmentsByPackageCountIsEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where packageCount equals to DEFAULT_PACKAGE_COUNT
        defaultShipmentShouldBeFound("packageCount.equals=" + DEFAULT_PACKAGE_COUNT);

        // Get all the shipmentList where packageCount equals to UPDATED_PACKAGE_COUNT
        defaultShipmentShouldNotBeFound("packageCount.equals=" + UPDATED_PACKAGE_COUNT);
    }

    @Test
    @Transactional
    void getAllShipmentsByPackageCountIsInShouldWork() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where packageCount in DEFAULT_PACKAGE_COUNT or UPDATED_PACKAGE_COUNT
        defaultShipmentShouldBeFound("packageCount.in=" + DEFAULT_PACKAGE_COUNT + "," + UPDATED_PACKAGE_COUNT);

        // Get all the shipmentList where packageCount equals to UPDATED_PACKAGE_COUNT
        defaultShipmentShouldNotBeFound("packageCount.in=" + UPDATED_PACKAGE_COUNT);
    }

    @Test
    @Transactional
    void getAllShipmentsByPackageCountIsNullOrNotNull() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where packageCount is not null
        defaultShipmentShouldBeFound("packageCount.specified=true");

        // Get all the shipmentList where packageCount is null
        defaultShipmentShouldNotBeFound("packageCount.specified=false");
    }

    @Test
    @Transactional
    void getAllShipmentsByPackageCountIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where packageCount is greater than or equal to DEFAULT_PACKAGE_COUNT
        defaultShipmentShouldBeFound("packageCount.greaterThanOrEqual=" + DEFAULT_PACKAGE_COUNT);

        // Get all the shipmentList where packageCount is greater than or equal to UPDATED_PACKAGE_COUNT
        defaultShipmentShouldNotBeFound("packageCount.greaterThanOrEqual=" + UPDATED_PACKAGE_COUNT);
    }

    @Test
    @Transactional
    void getAllShipmentsByPackageCountIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where packageCount is less than or equal to DEFAULT_PACKAGE_COUNT
        defaultShipmentShouldBeFound("packageCount.lessThanOrEqual=" + DEFAULT_PACKAGE_COUNT);

        // Get all the shipmentList where packageCount is less than or equal to SMALLER_PACKAGE_COUNT
        defaultShipmentShouldNotBeFound("packageCount.lessThanOrEqual=" + SMALLER_PACKAGE_COUNT);
    }

    @Test
    @Transactional
    void getAllShipmentsByPackageCountIsLessThanSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where packageCount is less than DEFAULT_PACKAGE_COUNT
        defaultShipmentShouldNotBeFound("packageCount.lessThan=" + DEFAULT_PACKAGE_COUNT);

        // Get all the shipmentList where packageCount is less than UPDATED_PACKAGE_COUNT
        defaultShipmentShouldBeFound("packageCount.lessThan=" + UPDATED_PACKAGE_COUNT);
    }

    @Test
    @Transactional
    void getAllShipmentsByPackageCountIsGreaterThanSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where packageCount is greater than DEFAULT_PACKAGE_COUNT
        defaultShipmentShouldNotBeFound("packageCount.greaterThan=" + DEFAULT_PACKAGE_COUNT);

        // Get all the shipmentList where packageCount is greater than SMALLER_PACKAGE_COUNT
        defaultShipmentShouldBeFound("packageCount.greaterThan=" + SMALLER_PACKAGE_COUNT);
    }

    @Test
    @Transactional
    void getAllShipmentsByShippingCostIsEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where shippingCost equals to DEFAULT_SHIPPING_COST
        defaultShipmentShouldBeFound("shippingCost.equals=" + DEFAULT_SHIPPING_COST);

        // Get all the shipmentList where shippingCost equals to UPDATED_SHIPPING_COST
        defaultShipmentShouldNotBeFound("shippingCost.equals=" + UPDATED_SHIPPING_COST);
    }

    @Test
    @Transactional
    void getAllShipmentsByShippingCostIsInShouldWork() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where shippingCost in DEFAULT_SHIPPING_COST or UPDATED_SHIPPING_COST
        defaultShipmentShouldBeFound("shippingCost.in=" + DEFAULT_SHIPPING_COST + "," + UPDATED_SHIPPING_COST);

        // Get all the shipmentList where shippingCost equals to UPDATED_SHIPPING_COST
        defaultShipmentShouldNotBeFound("shippingCost.in=" + UPDATED_SHIPPING_COST);
    }

    @Test
    @Transactional
    void getAllShipmentsByShippingCostIsNullOrNotNull() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where shippingCost is not null
        defaultShipmentShouldBeFound("shippingCost.specified=true");

        // Get all the shipmentList where shippingCost is null
        defaultShipmentShouldNotBeFound("shippingCost.specified=false");
    }

    @Test
    @Transactional
    void getAllShipmentsByShippingCostIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where shippingCost is greater than or equal to DEFAULT_SHIPPING_COST
        defaultShipmentShouldBeFound("shippingCost.greaterThanOrEqual=" + DEFAULT_SHIPPING_COST);

        // Get all the shipmentList where shippingCost is greater than or equal to UPDATED_SHIPPING_COST
        defaultShipmentShouldNotBeFound("shippingCost.greaterThanOrEqual=" + UPDATED_SHIPPING_COST);
    }

    @Test
    @Transactional
    void getAllShipmentsByShippingCostIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where shippingCost is less than or equal to DEFAULT_SHIPPING_COST
        defaultShipmentShouldBeFound("shippingCost.lessThanOrEqual=" + DEFAULT_SHIPPING_COST);

        // Get all the shipmentList where shippingCost is less than or equal to SMALLER_SHIPPING_COST
        defaultShipmentShouldNotBeFound("shippingCost.lessThanOrEqual=" + SMALLER_SHIPPING_COST);
    }

    @Test
    @Transactional
    void getAllShipmentsByShippingCostIsLessThanSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where shippingCost is less than DEFAULT_SHIPPING_COST
        defaultShipmentShouldNotBeFound("shippingCost.lessThan=" + DEFAULT_SHIPPING_COST);

        // Get all the shipmentList where shippingCost is less than UPDATED_SHIPPING_COST
        defaultShipmentShouldBeFound("shippingCost.lessThan=" + UPDATED_SHIPPING_COST);
    }

    @Test
    @Transactional
    void getAllShipmentsByShippingCostIsGreaterThanSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where shippingCost is greater than DEFAULT_SHIPPING_COST
        defaultShipmentShouldNotBeFound("shippingCost.greaterThan=" + DEFAULT_SHIPPING_COST);

        // Get all the shipmentList where shippingCost is greater than SMALLER_SHIPPING_COST
        defaultShipmentShouldBeFound("shippingCost.greaterThan=" + SMALLER_SHIPPING_COST);
    }

    @Test
    @Transactional
    void getAllShipmentsByInsuranceValueIsEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where insuranceValue equals to DEFAULT_INSURANCE_VALUE
        defaultShipmentShouldBeFound("insuranceValue.equals=" + DEFAULT_INSURANCE_VALUE);

        // Get all the shipmentList where insuranceValue equals to UPDATED_INSURANCE_VALUE
        defaultShipmentShouldNotBeFound("insuranceValue.equals=" + UPDATED_INSURANCE_VALUE);
    }

    @Test
    @Transactional
    void getAllShipmentsByInsuranceValueIsInShouldWork() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where insuranceValue in DEFAULT_INSURANCE_VALUE or UPDATED_INSURANCE_VALUE
        defaultShipmentShouldBeFound("insuranceValue.in=" + DEFAULT_INSURANCE_VALUE + "," + UPDATED_INSURANCE_VALUE);

        // Get all the shipmentList where insuranceValue equals to UPDATED_INSURANCE_VALUE
        defaultShipmentShouldNotBeFound("insuranceValue.in=" + UPDATED_INSURANCE_VALUE);
    }

    @Test
    @Transactional
    void getAllShipmentsByInsuranceValueIsNullOrNotNull() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where insuranceValue is not null
        defaultShipmentShouldBeFound("insuranceValue.specified=true");

        // Get all the shipmentList where insuranceValue is null
        defaultShipmentShouldNotBeFound("insuranceValue.specified=false");
    }

    @Test
    @Transactional
    void getAllShipmentsByInsuranceValueIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where insuranceValue is greater than or equal to DEFAULT_INSURANCE_VALUE
        defaultShipmentShouldBeFound("insuranceValue.greaterThanOrEqual=" + DEFAULT_INSURANCE_VALUE);

        // Get all the shipmentList where insuranceValue is greater than or equal to UPDATED_INSURANCE_VALUE
        defaultShipmentShouldNotBeFound("insuranceValue.greaterThanOrEqual=" + UPDATED_INSURANCE_VALUE);
    }

    @Test
    @Transactional
    void getAllShipmentsByInsuranceValueIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where insuranceValue is less than or equal to DEFAULT_INSURANCE_VALUE
        defaultShipmentShouldBeFound("insuranceValue.lessThanOrEqual=" + DEFAULT_INSURANCE_VALUE);

        // Get all the shipmentList where insuranceValue is less than or equal to SMALLER_INSURANCE_VALUE
        defaultShipmentShouldNotBeFound("insuranceValue.lessThanOrEqual=" + SMALLER_INSURANCE_VALUE);
    }

    @Test
    @Transactional
    void getAllShipmentsByInsuranceValueIsLessThanSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where insuranceValue is less than DEFAULT_INSURANCE_VALUE
        defaultShipmentShouldNotBeFound("insuranceValue.lessThan=" + DEFAULT_INSURANCE_VALUE);

        // Get all the shipmentList where insuranceValue is less than UPDATED_INSURANCE_VALUE
        defaultShipmentShouldBeFound("insuranceValue.lessThan=" + UPDATED_INSURANCE_VALUE);
    }

    @Test
    @Transactional
    void getAllShipmentsByInsuranceValueIsGreaterThanSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where insuranceValue is greater than DEFAULT_INSURANCE_VALUE
        defaultShipmentShouldNotBeFound("insuranceValue.greaterThan=" + DEFAULT_INSURANCE_VALUE);

        // Get all the shipmentList where insuranceValue is greater than SMALLER_INSURANCE_VALUE
        defaultShipmentShouldBeFound("insuranceValue.greaterThan=" + SMALLER_INSURANCE_VALUE);
    }

    @Test
    @Transactional
    void getAllShipmentsByCodAmountIsEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where codAmount equals to DEFAULT_COD_AMOUNT
        defaultShipmentShouldBeFound("codAmount.equals=" + DEFAULT_COD_AMOUNT);

        // Get all the shipmentList where codAmount equals to UPDATED_COD_AMOUNT
        defaultShipmentShouldNotBeFound("codAmount.equals=" + UPDATED_COD_AMOUNT);
    }

    @Test
    @Transactional
    void getAllShipmentsByCodAmountIsInShouldWork() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where codAmount in DEFAULT_COD_AMOUNT or UPDATED_COD_AMOUNT
        defaultShipmentShouldBeFound("codAmount.in=" + DEFAULT_COD_AMOUNT + "," + UPDATED_COD_AMOUNT);

        // Get all the shipmentList where codAmount equals to UPDATED_COD_AMOUNT
        defaultShipmentShouldNotBeFound("codAmount.in=" + UPDATED_COD_AMOUNT);
    }

    @Test
    @Transactional
    void getAllShipmentsByCodAmountIsNullOrNotNull() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where codAmount is not null
        defaultShipmentShouldBeFound("codAmount.specified=true");

        // Get all the shipmentList where codAmount is null
        defaultShipmentShouldNotBeFound("codAmount.specified=false");
    }

    @Test
    @Transactional
    void getAllShipmentsByCodAmountIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where codAmount is greater than or equal to DEFAULT_COD_AMOUNT
        defaultShipmentShouldBeFound("codAmount.greaterThanOrEqual=" + DEFAULT_COD_AMOUNT);

        // Get all the shipmentList where codAmount is greater than or equal to UPDATED_COD_AMOUNT
        defaultShipmentShouldNotBeFound("codAmount.greaterThanOrEqual=" + UPDATED_COD_AMOUNT);
    }

    @Test
    @Transactional
    void getAllShipmentsByCodAmountIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where codAmount is less than or equal to DEFAULT_COD_AMOUNT
        defaultShipmentShouldBeFound("codAmount.lessThanOrEqual=" + DEFAULT_COD_AMOUNT);

        // Get all the shipmentList where codAmount is less than or equal to SMALLER_COD_AMOUNT
        defaultShipmentShouldNotBeFound("codAmount.lessThanOrEqual=" + SMALLER_COD_AMOUNT);
    }

    @Test
    @Transactional
    void getAllShipmentsByCodAmountIsLessThanSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where codAmount is less than DEFAULT_COD_AMOUNT
        defaultShipmentShouldNotBeFound("codAmount.lessThan=" + DEFAULT_COD_AMOUNT);

        // Get all the shipmentList where codAmount is less than UPDATED_COD_AMOUNT
        defaultShipmentShouldBeFound("codAmount.lessThan=" + UPDATED_COD_AMOUNT);
    }

    @Test
    @Transactional
    void getAllShipmentsByCodAmountIsGreaterThanSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where codAmount is greater than DEFAULT_COD_AMOUNT
        defaultShipmentShouldNotBeFound("codAmount.greaterThan=" + DEFAULT_COD_AMOUNT);

        // Get all the shipmentList where codAmount is greater than SMALLER_COD_AMOUNT
        defaultShipmentShouldBeFound("codAmount.greaterThan=" + SMALLER_COD_AMOUNT);
    }

    @Test
    @Transactional
    void getAllShipmentsByDeliveryInstructionsIsEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where deliveryInstructions equals to DEFAULT_DELIVERY_INSTRUCTIONS
        defaultShipmentShouldBeFound("deliveryInstructions.equals=" + DEFAULT_DELIVERY_INSTRUCTIONS);

        // Get all the shipmentList where deliveryInstructions equals to UPDATED_DELIVERY_INSTRUCTIONS
        defaultShipmentShouldNotBeFound("deliveryInstructions.equals=" + UPDATED_DELIVERY_INSTRUCTIONS);
    }

    @Test
    @Transactional
    void getAllShipmentsByDeliveryInstructionsIsInShouldWork() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where deliveryInstructions in DEFAULT_DELIVERY_INSTRUCTIONS or UPDATED_DELIVERY_INSTRUCTIONS
        defaultShipmentShouldBeFound("deliveryInstructions.in=" + DEFAULT_DELIVERY_INSTRUCTIONS + "," + UPDATED_DELIVERY_INSTRUCTIONS);

        // Get all the shipmentList where deliveryInstructions equals to UPDATED_DELIVERY_INSTRUCTIONS
        defaultShipmentShouldNotBeFound("deliveryInstructions.in=" + UPDATED_DELIVERY_INSTRUCTIONS);
    }

    @Test
    @Transactional
    void getAllShipmentsByDeliveryInstructionsIsNullOrNotNull() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where deliveryInstructions is not null
        defaultShipmentShouldBeFound("deliveryInstructions.specified=true");

        // Get all the shipmentList where deliveryInstructions is null
        defaultShipmentShouldNotBeFound("deliveryInstructions.specified=false");
    }

    @Test
    @Transactional
    void getAllShipmentsByDeliveryInstructionsContainsSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where deliveryInstructions contains DEFAULT_DELIVERY_INSTRUCTIONS
        defaultShipmentShouldBeFound("deliveryInstructions.contains=" + DEFAULT_DELIVERY_INSTRUCTIONS);

        // Get all the shipmentList where deliveryInstructions contains UPDATED_DELIVERY_INSTRUCTIONS
        defaultShipmentShouldNotBeFound("deliveryInstructions.contains=" + UPDATED_DELIVERY_INSTRUCTIONS);
    }

    @Test
    @Transactional
    void getAllShipmentsByDeliveryInstructionsNotContainsSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where deliveryInstructions does not contain DEFAULT_DELIVERY_INSTRUCTIONS
        defaultShipmentShouldNotBeFound("deliveryInstructions.doesNotContain=" + DEFAULT_DELIVERY_INSTRUCTIONS);

        // Get all the shipmentList where deliveryInstructions does not contain UPDATED_DELIVERY_INSTRUCTIONS
        defaultShipmentShouldBeFound("deliveryInstructions.doesNotContain=" + UPDATED_DELIVERY_INSTRUCTIONS);
    }

    @Test
    @Transactional
    void getAllShipmentsByPickupLocationIsEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where pickupLocation equals to DEFAULT_PICKUP_LOCATION
        defaultShipmentShouldBeFound("pickupLocation.equals=" + DEFAULT_PICKUP_LOCATION);

        // Get all the shipmentList where pickupLocation equals to UPDATED_PICKUP_LOCATION
        defaultShipmentShouldNotBeFound("pickupLocation.equals=" + UPDATED_PICKUP_LOCATION);
    }

    @Test
    @Transactional
    void getAllShipmentsByPickupLocationIsInShouldWork() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where pickupLocation in DEFAULT_PICKUP_LOCATION or UPDATED_PICKUP_LOCATION
        defaultShipmentShouldBeFound("pickupLocation.in=" + DEFAULT_PICKUP_LOCATION + "," + UPDATED_PICKUP_LOCATION);

        // Get all the shipmentList where pickupLocation equals to UPDATED_PICKUP_LOCATION
        defaultShipmentShouldNotBeFound("pickupLocation.in=" + UPDATED_PICKUP_LOCATION);
    }

    @Test
    @Transactional
    void getAllShipmentsByPickupLocationIsNullOrNotNull() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where pickupLocation is not null
        defaultShipmentShouldBeFound("pickupLocation.specified=true");

        // Get all the shipmentList where pickupLocation is null
        defaultShipmentShouldNotBeFound("pickupLocation.specified=false");
    }

    @Test
    @Transactional
    void getAllShipmentsByPickupLocationContainsSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where pickupLocation contains DEFAULT_PICKUP_LOCATION
        defaultShipmentShouldBeFound("pickupLocation.contains=" + DEFAULT_PICKUP_LOCATION);

        // Get all the shipmentList where pickupLocation contains UPDATED_PICKUP_LOCATION
        defaultShipmentShouldNotBeFound("pickupLocation.contains=" + UPDATED_PICKUP_LOCATION);
    }

    @Test
    @Transactional
    void getAllShipmentsByPickupLocationNotContainsSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where pickupLocation does not contain DEFAULT_PICKUP_LOCATION
        defaultShipmentShouldNotBeFound("pickupLocation.doesNotContain=" + DEFAULT_PICKUP_LOCATION);

        // Get all the shipmentList where pickupLocation does not contain UPDATED_PICKUP_LOCATION
        defaultShipmentShouldBeFound("pickupLocation.doesNotContain=" + UPDATED_PICKUP_LOCATION);
    }

    @Test
    @Transactional
    void getAllShipmentsByDeliveryLocationIsEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where deliveryLocation equals to DEFAULT_DELIVERY_LOCATION
        defaultShipmentShouldBeFound("deliveryLocation.equals=" + DEFAULT_DELIVERY_LOCATION);

        // Get all the shipmentList where deliveryLocation equals to UPDATED_DELIVERY_LOCATION
        defaultShipmentShouldNotBeFound("deliveryLocation.equals=" + UPDATED_DELIVERY_LOCATION);
    }

    @Test
    @Transactional
    void getAllShipmentsByDeliveryLocationIsInShouldWork() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where deliveryLocation in DEFAULT_DELIVERY_LOCATION or UPDATED_DELIVERY_LOCATION
        defaultShipmentShouldBeFound("deliveryLocation.in=" + DEFAULT_DELIVERY_LOCATION + "," + UPDATED_DELIVERY_LOCATION);

        // Get all the shipmentList where deliveryLocation equals to UPDATED_DELIVERY_LOCATION
        defaultShipmentShouldNotBeFound("deliveryLocation.in=" + UPDATED_DELIVERY_LOCATION);
    }

    @Test
    @Transactional
    void getAllShipmentsByDeliveryLocationIsNullOrNotNull() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where deliveryLocation is not null
        defaultShipmentShouldBeFound("deliveryLocation.specified=true");

        // Get all the shipmentList where deliveryLocation is null
        defaultShipmentShouldNotBeFound("deliveryLocation.specified=false");
    }

    @Test
    @Transactional
    void getAllShipmentsByDeliveryLocationContainsSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where deliveryLocation contains DEFAULT_DELIVERY_LOCATION
        defaultShipmentShouldBeFound("deliveryLocation.contains=" + DEFAULT_DELIVERY_LOCATION);

        // Get all the shipmentList where deliveryLocation contains UPDATED_DELIVERY_LOCATION
        defaultShipmentShouldNotBeFound("deliveryLocation.contains=" + UPDATED_DELIVERY_LOCATION);
    }

    @Test
    @Transactional
    void getAllShipmentsByDeliveryLocationNotContainsSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where deliveryLocation does not contain DEFAULT_DELIVERY_LOCATION
        defaultShipmentShouldNotBeFound("deliveryLocation.doesNotContain=" + DEFAULT_DELIVERY_LOCATION);

        // Get all the shipmentList where deliveryLocation does not contain UPDATED_DELIVERY_LOCATION
        defaultShipmentShouldBeFound("deliveryLocation.doesNotContain=" + UPDATED_DELIVERY_LOCATION);
    }

    @Test
    @Transactional
    void getAllShipmentsByDeliveredToIsEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where deliveredTo equals to DEFAULT_DELIVERED_TO
        defaultShipmentShouldBeFound("deliveredTo.equals=" + DEFAULT_DELIVERED_TO);

        // Get all the shipmentList where deliveredTo equals to UPDATED_DELIVERED_TO
        defaultShipmentShouldNotBeFound("deliveredTo.equals=" + UPDATED_DELIVERED_TO);
    }

    @Test
    @Transactional
    void getAllShipmentsByDeliveredToIsInShouldWork() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where deliveredTo in DEFAULT_DELIVERED_TO or UPDATED_DELIVERED_TO
        defaultShipmentShouldBeFound("deliveredTo.in=" + DEFAULT_DELIVERED_TO + "," + UPDATED_DELIVERED_TO);

        // Get all the shipmentList where deliveredTo equals to UPDATED_DELIVERED_TO
        defaultShipmentShouldNotBeFound("deliveredTo.in=" + UPDATED_DELIVERED_TO);
    }

    @Test
    @Transactional
    void getAllShipmentsByDeliveredToIsNullOrNotNull() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where deliveredTo is not null
        defaultShipmentShouldBeFound("deliveredTo.specified=true");

        // Get all the shipmentList where deliveredTo is null
        defaultShipmentShouldNotBeFound("deliveredTo.specified=false");
    }

    @Test
    @Transactional
    void getAllShipmentsByDeliveredToContainsSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where deliveredTo contains DEFAULT_DELIVERED_TO
        defaultShipmentShouldBeFound("deliveredTo.contains=" + DEFAULT_DELIVERED_TO);

        // Get all the shipmentList where deliveredTo contains UPDATED_DELIVERED_TO
        defaultShipmentShouldNotBeFound("deliveredTo.contains=" + UPDATED_DELIVERED_TO);
    }

    @Test
    @Transactional
    void getAllShipmentsByDeliveredToNotContainsSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where deliveredTo does not contain DEFAULT_DELIVERED_TO
        defaultShipmentShouldNotBeFound("deliveredTo.doesNotContain=" + DEFAULT_DELIVERED_TO);

        // Get all the shipmentList where deliveredTo does not contain UPDATED_DELIVERED_TO
        defaultShipmentShouldBeFound("deliveredTo.doesNotContain=" + UPDATED_DELIVERED_TO);
    }

    @Test
    @Transactional
    void getAllShipmentsByDeliverySignatureIsEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where deliverySignature equals to DEFAULT_DELIVERY_SIGNATURE
        defaultShipmentShouldBeFound("deliverySignature.equals=" + DEFAULT_DELIVERY_SIGNATURE);

        // Get all the shipmentList where deliverySignature equals to UPDATED_DELIVERY_SIGNATURE
        defaultShipmentShouldNotBeFound("deliverySignature.equals=" + UPDATED_DELIVERY_SIGNATURE);
    }

    @Test
    @Transactional
    void getAllShipmentsByDeliverySignatureIsInShouldWork() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where deliverySignature in DEFAULT_DELIVERY_SIGNATURE or UPDATED_DELIVERY_SIGNATURE
        defaultShipmentShouldBeFound("deliverySignature.in=" + DEFAULT_DELIVERY_SIGNATURE + "," + UPDATED_DELIVERY_SIGNATURE);

        // Get all the shipmentList where deliverySignature equals to UPDATED_DELIVERY_SIGNATURE
        defaultShipmentShouldNotBeFound("deliverySignature.in=" + UPDATED_DELIVERY_SIGNATURE);
    }

    @Test
    @Transactional
    void getAllShipmentsByDeliverySignatureIsNullOrNotNull() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where deliverySignature is not null
        defaultShipmentShouldBeFound("deliverySignature.specified=true");

        // Get all the shipmentList where deliverySignature is null
        defaultShipmentShouldNotBeFound("deliverySignature.specified=false");
    }

    @Test
    @Transactional
    void getAllShipmentsByDeliverySignatureContainsSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where deliverySignature contains DEFAULT_DELIVERY_SIGNATURE
        defaultShipmentShouldBeFound("deliverySignature.contains=" + DEFAULT_DELIVERY_SIGNATURE);

        // Get all the shipmentList where deliverySignature contains UPDATED_DELIVERY_SIGNATURE
        defaultShipmentShouldNotBeFound("deliverySignature.contains=" + UPDATED_DELIVERY_SIGNATURE);
    }

    @Test
    @Transactional
    void getAllShipmentsByDeliverySignatureNotContainsSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where deliverySignature does not contain DEFAULT_DELIVERY_SIGNATURE
        defaultShipmentShouldNotBeFound("deliverySignature.doesNotContain=" + DEFAULT_DELIVERY_SIGNATURE);

        // Get all the shipmentList where deliverySignature does not contain UPDATED_DELIVERY_SIGNATURE
        defaultShipmentShouldBeFound("deliverySignature.doesNotContain=" + UPDATED_DELIVERY_SIGNATURE);
    }

    @Test
    @Transactional
    void getAllShipmentsByFailureReasonIsEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where failureReason equals to DEFAULT_FAILURE_REASON
        defaultShipmentShouldBeFound("failureReason.equals=" + DEFAULT_FAILURE_REASON);

        // Get all the shipmentList where failureReason equals to UPDATED_FAILURE_REASON
        defaultShipmentShouldNotBeFound("failureReason.equals=" + UPDATED_FAILURE_REASON);
    }

    @Test
    @Transactional
    void getAllShipmentsByFailureReasonIsInShouldWork() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where failureReason in DEFAULT_FAILURE_REASON or UPDATED_FAILURE_REASON
        defaultShipmentShouldBeFound("failureReason.in=" + DEFAULT_FAILURE_REASON + "," + UPDATED_FAILURE_REASON);

        // Get all the shipmentList where failureReason equals to UPDATED_FAILURE_REASON
        defaultShipmentShouldNotBeFound("failureReason.in=" + UPDATED_FAILURE_REASON);
    }

    @Test
    @Transactional
    void getAllShipmentsByFailureReasonIsNullOrNotNull() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where failureReason is not null
        defaultShipmentShouldBeFound("failureReason.specified=true");

        // Get all the shipmentList where failureReason is null
        defaultShipmentShouldNotBeFound("failureReason.specified=false");
    }

    @Test
    @Transactional
    void getAllShipmentsByFailureReasonContainsSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where failureReason contains DEFAULT_FAILURE_REASON
        defaultShipmentShouldBeFound("failureReason.contains=" + DEFAULT_FAILURE_REASON);

        // Get all the shipmentList where failureReason contains UPDATED_FAILURE_REASON
        defaultShipmentShouldNotBeFound("failureReason.contains=" + UPDATED_FAILURE_REASON);
    }

    @Test
    @Transactional
    void getAllShipmentsByFailureReasonNotContainsSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where failureReason does not contain DEFAULT_FAILURE_REASON
        defaultShipmentShouldNotBeFound("failureReason.doesNotContain=" + DEFAULT_FAILURE_REASON);

        // Get all the shipmentList where failureReason does not contain UPDATED_FAILURE_REASON
        defaultShipmentShouldBeFound("failureReason.doesNotContain=" + UPDATED_FAILURE_REASON);
    }

    @Test
    @Transactional
    void getAllShipmentsByReturnToSenderIsEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where returnToSender equals to DEFAULT_RETURN_TO_SENDER
        defaultShipmentShouldBeFound("returnToSender.equals=" + DEFAULT_RETURN_TO_SENDER);

        // Get all the shipmentList where returnToSender equals to UPDATED_RETURN_TO_SENDER
        defaultShipmentShouldNotBeFound("returnToSender.equals=" + UPDATED_RETURN_TO_SENDER);
    }

    @Test
    @Transactional
    void getAllShipmentsByReturnToSenderIsInShouldWork() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where returnToSender in DEFAULT_RETURN_TO_SENDER or UPDATED_RETURN_TO_SENDER
        defaultShipmentShouldBeFound("returnToSender.in=" + DEFAULT_RETURN_TO_SENDER + "," + UPDATED_RETURN_TO_SENDER);

        // Get all the shipmentList where returnToSender equals to UPDATED_RETURN_TO_SENDER
        defaultShipmentShouldNotBeFound("returnToSender.in=" + UPDATED_RETURN_TO_SENDER);
    }

    @Test
    @Transactional
    void getAllShipmentsByReturnToSenderIsNullOrNotNull() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where returnToSender is not null
        defaultShipmentShouldBeFound("returnToSender.specified=true");

        // Get all the shipmentList where returnToSender is null
        defaultShipmentShouldNotBeFound("returnToSender.specified=false");
    }

    @Test
    @Transactional
    void getAllShipmentsByCreatedAtIsEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where createdAt equals to DEFAULT_CREATED_AT
        defaultShipmentShouldBeFound("createdAt.equals=" + DEFAULT_CREATED_AT);

        // Get all the shipmentList where createdAt equals to UPDATED_CREATED_AT
        defaultShipmentShouldNotBeFound("createdAt.equals=" + UPDATED_CREATED_AT);
    }

    @Test
    @Transactional
    void getAllShipmentsByCreatedAtIsInShouldWork() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where createdAt in DEFAULT_CREATED_AT or UPDATED_CREATED_AT
        defaultShipmentShouldBeFound("createdAt.in=" + DEFAULT_CREATED_AT + "," + UPDATED_CREATED_AT);

        // Get all the shipmentList where createdAt equals to UPDATED_CREATED_AT
        defaultShipmentShouldNotBeFound("createdAt.in=" + UPDATED_CREATED_AT);
    }

    @Test
    @Transactional
    void getAllShipmentsByCreatedAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where createdAt is not null
        defaultShipmentShouldBeFound("createdAt.specified=true");

        // Get all the shipmentList where createdAt is null
        defaultShipmentShouldNotBeFound("createdAt.specified=false");
    }

    @Test
    @Transactional
    void getAllShipmentsByUpdatedAtIsEqualToSomething() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where updatedAt equals to DEFAULT_UPDATED_AT
        defaultShipmentShouldBeFound("updatedAt.equals=" + DEFAULT_UPDATED_AT);

        // Get all the shipmentList where updatedAt equals to UPDATED_UPDATED_AT
        defaultShipmentShouldNotBeFound("updatedAt.equals=" + UPDATED_UPDATED_AT);
    }

    @Test
    @Transactional
    void getAllShipmentsByUpdatedAtIsInShouldWork() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where updatedAt in DEFAULT_UPDATED_AT or UPDATED_UPDATED_AT
        defaultShipmentShouldBeFound("updatedAt.in=" + DEFAULT_UPDATED_AT + "," + UPDATED_UPDATED_AT);

        // Get all the shipmentList where updatedAt equals to UPDATED_UPDATED_AT
        defaultShipmentShouldNotBeFound("updatedAt.in=" + UPDATED_UPDATED_AT);
    }

    @Test
    @Transactional
    void getAllShipmentsByUpdatedAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        // Get all the shipmentList where updatedAt is not null
        defaultShipmentShouldBeFound("updatedAt.specified=true");

        // Get all the shipmentList where updatedAt is null
        defaultShipmentShouldNotBeFound("updatedAt.specified=false");
    }

    @Test
    @Transactional
    void getAllShipmentsByTrackingUpdatesIsEqualToSomething() throws Exception {
        ShipmentTracking trackingUpdates;
        if (TestUtil.findAll(em, ShipmentTracking.class).isEmpty()) {
            shipmentRepository.saveAndFlush(shipment);
            trackingUpdates = ShipmentTrackingResourceIT.createEntity(em);
        } else {
            trackingUpdates = TestUtil.findAll(em, ShipmentTracking.class).get(0);
        }
        em.persist(trackingUpdates);
        em.flush();
        shipment.addTrackingUpdates(trackingUpdates);
        shipmentRepository.saveAndFlush(shipment);
        Long trackingUpdatesId = trackingUpdates.getId();

        // Get all the shipmentList where trackingUpdates equals to trackingUpdatesId
        defaultShipmentShouldBeFound("trackingUpdatesId.equals=" + trackingUpdatesId);

        // Get all the shipmentList where trackingUpdates equals to (trackingUpdatesId + 1)
        defaultShipmentShouldNotBeFound("trackingUpdatesId.equals=" + (trackingUpdatesId + 1));
    }

    @Test
    @Transactional
    void getAllShipmentsByDeliveryAttemptsIsEqualToSomething() throws Exception {
        DeliveryAttempt deliveryAttempts;
        if (TestUtil.findAll(em, DeliveryAttempt.class).isEmpty()) {
            shipmentRepository.saveAndFlush(shipment);
            deliveryAttempts = DeliveryAttemptResourceIT.createEntity(em);
        } else {
            deliveryAttempts = TestUtil.findAll(em, DeliveryAttempt.class).get(0);
        }
        em.persist(deliveryAttempts);
        em.flush();
        shipment.addDeliveryAttempts(deliveryAttempts);
        shipmentRepository.saveAndFlush(shipment);
        Long deliveryAttemptsId = deliveryAttempts.getId();

        // Get all the shipmentList where deliveryAttempts equals to deliveryAttemptsId
        defaultShipmentShouldBeFound("deliveryAttemptsId.equals=" + deliveryAttemptsId);

        // Get all the shipmentList where deliveryAttempts equals to (deliveryAttemptsId + 1)
        defaultShipmentShouldNotBeFound("deliveryAttemptsId.equals=" + (deliveryAttemptsId + 1));
    }

    @Test
    @Transactional
    void getAllShipmentsByShippingMethodIsEqualToSomething() throws Exception {
        ShippingMethod shippingMethod;
        if (TestUtil.findAll(em, ShippingMethod.class).isEmpty()) {
            shipmentRepository.saveAndFlush(shipment);
            shippingMethod = ShippingMethodResourceIT.createEntity(em);
        } else {
            shippingMethod = TestUtil.findAll(em, ShippingMethod.class).get(0);
        }
        em.persist(shippingMethod);
        em.flush();
        shipment.setShippingMethod(shippingMethod);
        shipmentRepository.saveAndFlush(shipment);
        Long shippingMethodId = shippingMethod.getId();

        // Get all the shipmentList where shippingMethod equals to shippingMethodId
        defaultShipmentShouldBeFound("shippingMethodId.equals=" + shippingMethodId);

        // Get all the shipmentList where shippingMethod equals to (shippingMethodId + 1)
        defaultShipmentShouldNotBeFound("shippingMethodId.equals=" + (shippingMethodId + 1));
    }

    @Test
    @Transactional
    void getAllShipmentsByOrderIsEqualToSomething() throws Exception {
        Order order;
        if (TestUtil.findAll(em, Order.class).isEmpty()) {
            shipmentRepository.saveAndFlush(shipment);
            order = OrderResourceIT.createEntity(em);
        } else {
            order = TestUtil.findAll(em, Order.class).get(0);
        }
        em.persist(order);
        em.flush();
        shipment.setOrder(order);
        shipmentRepository.saveAndFlush(shipment);
        Long orderId = order.getId();

        // Get all the shipmentList where order equals to orderId
        defaultShipmentShouldBeFound("orderId.equals=" + orderId);

        // Get all the shipmentList where order equals to (orderId + 1)
        defaultShipmentShouldNotBeFound("orderId.equals=" + (orderId + 1));
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultShipmentShouldBeFound(String filter) throws Exception {
        restShipmentMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(shipment.getId().intValue())))
            .andExpect(jsonPath("$.[*].trackingNumber").value(hasItem(DEFAULT_TRACKING_NUMBER)))
            .andExpect(jsonPath("$.[*].carrier").value(hasItem(DEFAULT_CARRIER)))
            .andExpect(jsonPath("$.[*].carrierService").value(hasItem(DEFAULT_CARRIER_SERVICE)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].shippedDate").value(hasItem(DEFAULT_SHIPPED_DATE.toString())))
            .andExpect(jsonPath("$.[*].estimatedDeliveryDate").value(hasItem(DEFAULT_ESTIMATED_DELIVERY_DATE.toString())))
            .andExpect(jsonPath("$.[*].actualDeliveryDate").value(hasItem(DEFAULT_ACTUAL_DELIVERY_DATE.toString())))
            .andExpect(jsonPath("$.[*].weight").value(hasItem(DEFAULT_WEIGHT.doubleValue())))
            .andExpect(jsonPath("$.[*].dimensions").value(hasItem(DEFAULT_DIMENSIONS)))
            .andExpect(jsonPath("$.[*].packageCount").value(hasItem(DEFAULT_PACKAGE_COUNT)))
            .andExpect(jsonPath("$.[*].shippingCost").value(hasItem(sameNumber(DEFAULT_SHIPPING_COST))))
            .andExpect(jsonPath("$.[*].insuranceValue").value(hasItem(sameNumber(DEFAULT_INSURANCE_VALUE))))
            .andExpect(jsonPath("$.[*].codAmount").value(hasItem(sameNumber(DEFAULT_COD_AMOUNT))))
            .andExpect(jsonPath("$.[*].deliveryInstructions").value(hasItem(DEFAULT_DELIVERY_INSTRUCTIONS)))
            .andExpect(jsonPath("$.[*].pickupLocation").value(hasItem(DEFAULT_PICKUP_LOCATION)))
            .andExpect(jsonPath("$.[*].deliveryLocation").value(hasItem(DEFAULT_DELIVERY_LOCATION)))
            .andExpect(jsonPath("$.[*].deliveredTo").value(hasItem(DEFAULT_DELIVERED_TO)))
            .andExpect(jsonPath("$.[*].deliverySignature").value(hasItem(DEFAULT_DELIVERY_SIGNATURE)))
            .andExpect(jsonPath("$.[*].failureReason").value(hasItem(DEFAULT_FAILURE_REASON)))
            .andExpect(jsonPath("$.[*].returnToSender").value(hasItem(DEFAULT_RETURN_TO_SENDER.booleanValue())))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES.toString())))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())))
            .andExpect(jsonPath("$.[*].updatedAt").value(hasItem(DEFAULT_UPDATED_AT.toString())));

        // Check, that the count call also returns 1
        restShipmentMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultShipmentShouldNotBeFound(String filter) throws Exception {
        restShipmentMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restShipmentMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingShipment() throws Exception {
        // Get the shipment
        restShipmentMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingShipment() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        int databaseSizeBeforeUpdate = shipmentRepository.findAll().size();
        shipmentSearchRepository.save(shipment);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shipmentSearchRepository.findAll());

        // Update the shipment
        Shipment updatedShipment = shipmentRepository.findById(shipment.getId()).get();
        // Disconnect from session so that the updates on updatedShipment are not directly saved in db
        em.detach(updatedShipment);
        updatedShipment
            .trackingNumber(UPDATED_TRACKING_NUMBER)
            .carrier(UPDATED_CARRIER)
            .carrierService(UPDATED_CARRIER_SERVICE)
            .status(UPDATED_STATUS)
            .shippedDate(UPDATED_SHIPPED_DATE)
            .estimatedDeliveryDate(UPDATED_ESTIMATED_DELIVERY_DATE)
            .actualDeliveryDate(UPDATED_ACTUAL_DELIVERY_DATE)
            .weight(UPDATED_WEIGHT)
            .dimensions(UPDATED_DIMENSIONS)
            .packageCount(UPDATED_PACKAGE_COUNT)
            .shippingCost(UPDATED_SHIPPING_COST)
            .insuranceValue(UPDATED_INSURANCE_VALUE)
            .codAmount(UPDATED_COD_AMOUNT)
            .deliveryInstructions(UPDATED_DELIVERY_INSTRUCTIONS)
            .pickupLocation(UPDATED_PICKUP_LOCATION)
            .deliveryLocation(UPDATED_DELIVERY_LOCATION)
            .deliveredTo(UPDATED_DELIVERED_TO)
            .deliverySignature(UPDATED_DELIVERY_SIGNATURE)
            .failureReason(UPDATED_FAILURE_REASON)
            .returnToSender(UPDATED_RETURN_TO_SENDER)
            .notes(UPDATED_NOTES)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT);
        ShipmentDTO shipmentDTO = shipmentMapper.toDto(updatedShipment);

        restShipmentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, shipmentDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(shipmentDTO))
            )
            .andExpect(status().isOk());

        // Validate the Shipment in the database
        List<Shipment> shipmentList = shipmentRepository.findAll();
        assertThat(shipmentList).hasSize(databaseSizeBeforeUpdate);
        Shipment testShipment = shipmentList.get(shipmentList.size() - 1);
        assertThat(testShipment.getTrackingNumber()).isEqualTo(UPDATED_TRACKING_NUMBER);
        assertThat(testShipment.getCarrier()).isEqualTo(UPDATED_CARRIER);
        assertThat(testShipment.getCarrierService()).isEqualTo(UPDATED_CARRIER_SERVICE);
        assertThat(testShipment.getStatus()).isEqualTo(UPDATED_STATUS);
        assertThat(testShipment.getShippedDate()).isEqualTo(UPDATED_SHIPPED_DATE);
        assertThat(testShipment.getEstimatedDeliveryDate()).isEqualTo(UPDATED_ESTIMATED_DELIVERY_DATE);
        assertThat(testShipment.getActualDeliveryDate()).isEqualTo(UPDATED_ACTUAL_DELIVERY_DATE);
        assertThat(testShipment.getWeight()).isEqualTo(UPDATED_WEIGHT);
        assertThat(testShipment.getDimensions()).isEqualTo(UPDATED_DIMENSIONS);
        assertThat(testShipment.getPackageCount()).isEqualTo(UPDATED_PACKAGE_COUNT);
        assertThat(testShipment.getShippingCost()).isEqualByComparingTo(UPDATED_SHIPPING_COST);
        assertThat(testShipment.getInsuranceValue()).isEqualByComparingTo(UPDATED_INSURANCE_VALUE);
        assertThat(testShipment.getCodAmount()).isEqualByComparingTo(UPDATED_COD_AMOUNT);
        assertThat(testShipment.getDeliveryInstructions()).isEqualTo(UPDATED_DELIVERY_INSTRUCTIONS);
        assertThat(testShipment.getPickupLocation()).isEqualTo(UPDATED_PICKUP_LOCATION);
        assertThat(testShipment.getDeliveryLocation()).isEqualTo(UPDATED_DELIVERY_LOCATION);
        assertThat(testShipment.getDeliveredTo()).isEqualTo(UPDATED_DELIVERED_TO);
        assertThat(testShipment.getDeliverySignature()).isEqualTo(UPDATED_DELIVERY_SIGNATURE);
        assertThat(testShipment.getFailureReason()).isEqualTo(UPDATED_FAILURE_REASON);
        assertThat(testShipment.getReturnToSender()).isEqualTo(UPDATED_RETURN_TO_SENDER);
        assertThat(testShipment.getNotes()).isEqualTo(UPDATED_NOTES);
        assertThat(testShipment.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
        assertThat(testShipment.getUpdatedAt()).isEqualTo(UPDATED_UPDATED_AT);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(shipmentSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<Shipment> shipmentSearchList = IterableUtils.toList(shipmentSearchRepository.findAll());
                Shipment testShipmentSearch = shipmentSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testShipmentSearch.getTrackingNumber()).isEqualTo(UPDATED_TRACKING_NUMBER);
                assertThat(testShipmentSearch.getCarrier()).isEqualTo(UPDATED_CARRIER);
                assertThat(testShipmentSearch.getCarrierService()).isEqualTo(UPDATED_CARRIER_SERVICE);
                assertThat(testShipmentSearch.getStatus()).isEqualTo(UPDATED_STATUS);
                assertThat(testShipmentSearch.getShippedDate()).isEqualTo(UPDATED_SHIPPED_DATE);
                assertThat(testShipmentSearch.getEstimatedDeliveryDate()).isEqualTo(UPDATED_ESTIMATED_DELIVERY_DATE);
                assertThat(testShipmentSearch.getActualDeliveryDate()).isEqualTo(UPDATED_ACTUAL_DELIVERY_DATE);
                assertThat(testShipmentSearch.getWeight()).isEqualTo(UPDATED_WEIGHT);
                assertThat(testShipmentSearch.getDimensions()).isEqualTo(UPDATED_DIMENSIONS);
                assertThat(testShipmentSearch.getPackageCount()).isEqualTo(UPDATED_PACKAGE_COUNT);
                assertThat(testShipmentSearch.getShippingCost()).isEqualByComparingTo(UPDATED_SHIPPING_COST);
                assertThat(testShipmentSearch.getInsuranceValue()).isEqualByComparingTo(UPDATED_INSURANCE_VALUE);
                assertThat(testShipmentSearch.getCodAmount()).isEqualByComparingTo(UPDATED_COD_AMOUNT);
                assertThat(testShipmentSearch.getDeliveryInstructions()).isEqualTo(UPDATED_DELIVERY_INSTRUCTIONS);
                assertThat(testShipmentSearch.getPickupLocation()).isEqualTo(UPDATED_PICKUP_LOCATION);
                assertThat(testShipmentSearch.getDeliveryLocation()).isEqualTo(UPDATED_DELIVERY_LOCATION);
                assertThat(testShipmentSearch.getDeliveredTo()).isEqualTo(UPDATED_DELIVERED_TO);
                assertThat(testShipmentSearch.getDeliverySignature()).isEqualTo(UPDATED_DELIVERY_SIGNATURE);
                assertThat(testShipmentSearch.getFailureReason()).isEqualTo(UPDATED_FAILURE_REASON);
                assertThat(testShipmentSearch.getReturnToSender()).isEqualTo(UPDATED_RETURN_TO_SENDER);
                assertThat(testShipmentSearch.getNotes()).isEqualTo(UPDATED_NOTES);
                assertThat(testShipmentSearch.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
                assertThat(testShipmentSearch.getUpdatedAt()).isEqualTo(UPDATED_UPDATED_AT);
            });
    }

    @Test
    @Transactional
    void putNonExistingShipment() throws Exception {
        int databaseSizeBeforeUpdate = shipmentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shipmentSearchRepository.findAll());
        shipment.setId(count.incrementAndGet());

        // Create the Shipment
        ShipmentDTO shipmentDTO = shipmentMapper.toDto(shipment);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restShipmentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, shipmentDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(shipmentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Shipment in the database
        List<Shipment> shipmentList = shipmentRepository.findAll();
        assertThat(shipmentList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shipmentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchShipment() throws Exception {
        int databaseSizeBeforeUpdate = shipmentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shipmentSearchRepository.findAll());
        shipment.setId(count.incrementAndGet());

        // Create the Shipment
        ShipmentDTO shipmentDTO = shipmentMapper.toDto(shipment);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restShipmentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(shipmentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Shipment in the database
        List<Shipment> shipmentList = shipmentRepository.findAll();
        assertThat(shipmentList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shipmentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamShipment() throws Exception {
        int databaseSizeBeforeUpdate = shipmentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shipmentSearchRepository.findAll());
        shipment.setId(count.incrementAndGet());

        // Create the Shipment
        ShipmentDTO shipmentDTO = shipmentMapper.toDto(shipment);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restShipmentMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(shipmentDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Shipment in the database
        List<Shipment> shipmentList = shipmentRepository.findAll();
        assertThat(shipmentList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shipmentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateShipmentWithPatch() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        int databaseSizeBeforeUpdate = shipmentRepository.findAll().size();

        // Update the shipment using partial update
        Shipment partialUpdatedShipment = new Shipment();
        partialUpdatedShipment.setId(shipment.getId());

        partialUpdatedShipment
            .trackingNumber(UPDATED_TRACKING_NUMBER)
            .carrier(UPDATED_CARRIER)
            .status(UPDATED_STATUS)
            .estimatedDeliveryDate(UPDATED_ESTIMATED_DELIVERY_DATE)
            .shippingCost(UPDATED_SHIPPING_COST)
            .insuranceValue(UPDATED_INSURANCE_VALUE)
            .deliveryInstructions(UPDATED_DELIVERY_INSTRUCTIONS)
            .pickupLocation(UPDATED_PICKUP_LOCATION)
            .deliveryLocation(UPDATED_DELIVERY_LOCATION)
            .deliveredTo(UPDATED_DELIVERED_TO)
            .deliverySignature(UPDATED_DELIVERY_SIGNATURE)
            .failureReason(UPDATED_FAILURE_REASON)
            .returnToSender(UPDATED_RETURN_TO_SENDER)
            .createdAt(UPDATED_CREATED_AT);

        restShipmentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedShipment.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedShipment))
            )
            .andExpect(status().isOk());

        // Validate the Shipment in the database
        List<Shipment> shipmentList = shipmentRepository.findAll();
        assertThat(shipmentList).hasSize(databaseSizeBeforeUpdate);
        Shipment testShipment = shipmentList.get(shipmentList.size() - 1);
        assertThat(testShipment.getTrackingNumber()).isEqualTo(UPDATED_TRACKING_NUMBER);
        assertThat(testShipment.getCarrier()).isEqualTo(UPDATED_CARRIER);
        assertThat(testShipment.getCarrierService()).isEqualTo(DEFAULT_CARRIER_SERVICE);
        assertThat(testShipment.getStatus()).isEqualTo(UPDATED_STATUS);
        assertThat(testShipment.getShippedDate()).isEqualTo(DEFAULT_SHIPPED_DATE);
        assertThat(testShipment.getEstimatedDeliveryDate()).isEqualTo(UPDATED_ESTIMATED_DELIVERY_DATE);
        assertThat(testShipment.getActualDeliveryDate()).isEqualTo(DEFAULT_ACTUAL_DELIVERY_DATE);
        assertThat(testShipment.getWeight()).isEqualTo(DEFAULT_WEIGHT);
        assertThat(testShipment.getDimensions()).isEqualTo(DEFAULT_DIMENSIONS);
        assertThat(testShipment.getPackageCount()).isEqualTo(DEFAULT_PACKAGE_COUNT);
        assertThat(testShipment.getShippingCost()).isEqualByComparingTo(UPDATED_SHIPPING_COST);
        assertThat(testShipment.getInsuranceValue()).isEqualByComparingTo(UPDATED_INSURANCE_VALUE);
        assertThat(testShipment.getCodAmount()).isEqualByComparingTo(DEFAULT_COD_AMOUNT);
        assertThat(testShipment.getDeliveryInstructions()).isEqualTo(UPDATED_DELIVERY_INSTRUCTIONS);
        assertThat(testShipment.getPickupLocation()).isEqualTo(UPDATED_PICKUP_LOCATION);
        assertThat(testShipment.getDeliveryLocation()).isEqualTo(UPDATED_DELIVERY_LOCATION);
        assertThat(testShipment.getDeliveredTo()).isEqualTo(UPDATED_DELIVERED_TO);
        assertThat(testShipment.getDeliverySignature()).isEqualTo(UPDATED_DELIVERY_SIGNATURE);
        assertThat(testShipment.getFailureReason()).isEqualTo(UPDATED_FAILURE_REASON);
        assertThat(testShipment.getReturnToSender()).isEqualTo(UPDATED_RETURN_TO_SENDER);
        assertThat(testShipment.getNotes()).isEqualTo(DEFAULT_NOTES);
        assertThat(testShipment.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
        assertThat(testShipment.getUpdatedAt()).isEqualTo(DEFAULT_UPDATED_AT);
    }

    @Test
    @Transactional
    void fullUpdateShipmentWithPatch() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);

        int databaseSizeBeforeUpdate = shipmentRepository.findAll().size();

        // Update the shipment using partial update
        Shipment partialUpdatedShipment = new Shipment();
        partialUpdatedShipment.setId(shipment.getId());

        partialUpdatedShipment
            .trackingNumber(UPDATED_TRACKING_NUMBER)
            .carrier(UPDATED_CARRIER)
            .carrierService(UPDATED_CARRIER_SERVICE)
            .status(UPDATED_STATUS)
            .shippedDate(UPDATED_SHIPPED_DATE)
            .estimatedDeliveryDate(UPDATED_ESTIMATED_DELIVERY_DATE)
            .actualDeliveryDate(UPDATED_ACTUAL_DELIVERY_DATE)
            .weight(UPDATED_WEIGHT)
            .dimensions(UPDATED_DIMENSIONS)
            .packageCount(UPDATED_PACKAGE_COUNT)
            .shippingCost(UPDATED_SHIPPING_COST)
            .insuranceValue(UPDATED_INSURANCE_VALUE)
            .codAmount(UPDATED_COD_AMOUNT)
            .deliveryInstructions(UPDATED_DELIVERY_INSTRUCTIONS)
            .pickupLocation(UPDATED_PICKUP_LOCATION)
            .deliveryLocation(UPDATED_DELIVERY_LOCATION)
            .deliveredTo(UPDATED_DELIVERED_TO)
            .deliverySignature(UPDATED_DELIVERY_SIGNATURE)
            .failureReason(UPDATED_FAILURE_REASON)
            .returnToSender(UPDATED_RETURN_TO_SENDER)
            .notes(UPDATED_NOTES)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT);

        restShipmentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedShipment.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedShipment))
            )
            .andExpect(status().isOk());

        // Validate the Shipment in the database
        List<Shipment> shipmentList = shipmentRepository.findAll();
        assertThat(shipmentList).hasSize(databaseSizeBeforeUpdate);
        Shipment testShipment = shipmentList.get(shipmentList.size() - 1);
        assertThat(testShipment.getTrackingNumber()).isEqualTo(UPDATED_TRACKING_NUMBER);
        assertThat(testShipment.getCarrier()).isEqualTo(UPDATED_CARRIER);
        assertThat(testShipment.getCarrierService()).isEqualTo(UPDATED_CARRIER_SERVICE);
        assertThat(testShipment.getStatus()).isEqualTo(UPDATED_STATUS);
        assertThat(testShipment.getShippedDate()).isEqualTo(UPDATED_SHIPPED_DATE);
        assertThat(testShipment.getEstimatedDeliveryDate()).isEqualTo(UPDATED_ESTIMATED_DELIVERY_DATE);
        assertThat(testShipment.getActualDeliveryDate()).isEqualTo(UPDATED_ACTUAL_DELIVERY_DATE);
        assertThat(testShipment.getWeight()).isEqualTo(UPDATED_WEIGHT);
        assertThat(testShipment.getDimensions()).isEqualTo(UPDATED_DIMENSIONS);
        assertThat(testShipment.getPackageCount()).isEqualTo(UPDATED_PACKAGE_COUNT);
        assertThat(testShipment.getShippingCost()).isEqualByComparingTo(UPDATED_SHIPPING_COST);
        assertThat(testShipment.getInsuranceValue()).isEqualByComparingTo(UPDATED_INSURANCE_VALUE);
        assertThat(testShipment.getCodAmount()).isEqualByComparingTo(UPDATED_COD_AMOUNT);
        assertThat(testShipment.getDeliveryInstructions()).isEqualTo(UPDATED_DELIVERY_INSTRUCTIONS);
        assertThat(testShipment.getPickupLocation()).isEqualTo(UPDATED_PICKUP_LOCATION);
        assertThat(testShipment.getDeliveryLocation()).isEqualTo(UPDATED_DELIVERY_LOCATION);
        assertThat(testShipment.getDeliveredTo()).isEqualTo(UPDATED_DELIVERED_TO);
        assertThat(testShipment.getDeliverySignature()).isEqualTo(UPDATED_DELIVERY_SIGNATURE);
        assertThat(testShipment.getFailureReason()).isEqualTo(UPDATED_FAILURE_REASON);
        assertThat(testShipment.getReturnToSender()).isEqualTo(UPDATED_RETURN_TO_SENDER);
        assertThat(testShipment.getNotes()).isEqualTo(UPDATED_NOTES);
        assertThat(testShipment.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
        assertThat(testShipment.getUpdatedAt()).isEqualTo(UPDATED_UPDATED_AT);
    }

    @Test
    @Transactional
    void patchNonExistingShipment() throws Exception {
        int databaseSizeBeforeUpdate = shipmentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shipmentSearchRepository.findAll());
        shipment.setId(count.incrementAndGet());

        // Create the Shipment
        ShipmentDTO shipmentDTO = shipmentMapper.toDto(shipment);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restShipmentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, shipmentDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(shipmentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Shipment in the database
        List<Shipment> shipmentList = shipmentRepository.findAll();
        assertThat(shipmentList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shipmentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchShipment() throws Exception {
        int databaseSizeBeforeUpdate = shipmentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shipmentSearchRepository.findAll());
        shipment.setId(count.incrementAndGet());

        // Create the Shipment
        ShipmentDTO shipmentDTO = shipmentMapper.toDto(shipment);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restShipmentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(shipmentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Shipment in the database
        List<Shipment> shipmentList = shipmentRepository.findAll();
        assertThat(shipmentList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shipmentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamShipment() throws Exception {
        int databaseSizeBeforeUpdate = shipmentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shipmentSearchRepository.findAll());
        shipment.setId(count.incrementAndGet());

        // Create the Shipment
        ShipmentDTO shipmentDTO = shipmentMapper.toDto(shipment);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restShipmentMockMvc
            .perform(
                patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(TestUtil.convertObjectToJsonBytes(shipmentDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the Shipment in the database
        List<Shipment> shipmentList = shipmentRepository.findAll();
        assertThat(shipmentList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shipmentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteShipment() throws Exception {
        // Initialize the database
        shipmentRepository.saveAndFlush(shipment);
        shipmentRepository.save(shipment);
        shipmentSearchRepository.save(shipment);

        int databaseSizeBeforeDelete = shipmentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shipmentSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the shipment
        restShipmentMockMvc
            .perform(delete(ENTITY_API_URL_ID, shipment.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<Shipment> shipmentList = shipmentRepository.findAll();
        assertThat(shipmentList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shipmentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchShipment() throws Exception {
        // Initialize the database
        shipment = shipmentRepository.saveAndFlush(shipment);
        shipmentSearchRepository.save(shipment);

        // Search the shipment
        restShipmentMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + shipment.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(shipment.getId().intValue())))
            .andExpect(jsonPath("$.[*].trackingNumber").value(hasItem(DEFAULT_TRACKING_NUMBER)))
            .andExpect(jsonPath("$.[*].carrier").value(hasItem(DEFAULT_CARRIER)))
            .andExpect(jsonPath("$.[*].carrierService").value(hasItem(DEFAULT_CARRIER_SERVICE)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].shippedDate").value(hasItem(DEFAULT_SHIPPED_DATE.toString())))
            .andExpect(jsonPath("$.[*].estimatedDeliveryDate").value(hasItem(DEFAULT_ESTIMATED_DELIVERY_DATE.toString())))
            .andExpect(jsonPath("$.[*].actualDeliveryDate").value(hasItem(DEFAULT_ACTUAL_DELIVERY_DATE.toString())))
            .andExpect(jsonPath("$.[*].weight").value(hasItem(DEFAULT_WEIGHT.doubleValue())))
            .andExpect(jsonPath("$.[*].dimensions").value(hasItem(DEFAULT_DIMENSIONS)))
            .andExpect(jsonPath("$.[*].packageCount").value(hasItem(DEFAULT_PACKAGE_COUNT)))
            .andExpect(jsonPath("$.[*].shippingCost").value(hasItem(sameNumber(DEFAULT_SHIPPING_COST))))
            .andExpect(jsonPath("$.[*].insuranceValue").value(hasItem(sameNumber(DEFAULT_INSURANCE_VALUE))))
            .andExpect(jsonPath("$.[*].codAmount").value(hasItem(sameNumber(DEFAULT_COD_AMOUNT))))
            .andExpect(jsonPath("$.[*].deliveryInstructions").value(hasItem(DEFAULT_DELIVERY_INSTRUCTIONS)))
            .andExpect(jsonPath("$.[*].pickupLocation").value(hasItem(DEFAULT_PICKUP_LOCATION)))
            .andExpect(jsonPath("$.[*].deliveryLocation").value(hasItem(DEFAULT_DELIVERY_LOCATION)))
            .andExpect(jsonPath("$.[*].deliveredTo").value(hasItem(DEFAULT_DELIVERED_TO)))
            .andExpect(jsonPath("$.[*].deliverySignature").value(hasItem(DEFAULT_DELIVERY_SIGNATURE)))
            .andExpect(jsonPath("$.[*].failureReason").value(hasItem(DEFAULT_FAILURE_REASON)))
            .andExpect(jsonPath("$.[*].returnToSender").value(hasItem(DEFAULT_RETURN_TO_SENDER.booleanValue())))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES.toString())))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())))
            .andExpect(jsonPath("$.[*].updatedAt").value(hasItem(DEFAULT_UPDATED_AT.toString())));
    }
}
