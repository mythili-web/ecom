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
import com.ecom.domain.OrderAddress;
import com.ecom.domain.OrderAdjustment;
import com.ecom.domain.OrderHistory;
import com.ecom.domain.OrderItem;
import com.ecom.domain.Payment;
import com.ecom.domain.ReturnOrder;
import com.ecom.domain.Shipment;
import com.ecom.domain.SupportTicket;
import com.ecom.domain.UserProfile;
import com.ecom.domain.enumeration.CustomerType;
import com.ecom.domain.enumeration.DeviceType;
import com.ecom.domain.enumeration.OrderSource;
import com.ecom.domain.enumeration.OrderStatus;
import com.ecom.domain.enumeration.PaymentStatus;
import com.ecom.repository.OrderRepository;
import com.ecom.repository.search.OrderSearchRepository;
import com.ecom.service.criteria.OrderCriteria;
import com.ecom.service.dto.OrderDTO;
import com.ecom.service.mapper.OrderMapper;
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
 * Integration tests for the {@link OrderResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class OrderResourceIT {

    private static final String DEFAULT_ORDER_NUMBER = "AAAAAAAAAA";
    private static final String UPDATED_ORDER_NUMBER = "BBBBBBBBBB";

    private static final Instant DEFAULT_ORDER_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_ORDER_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final OrderStatus DEFAULT_STATUS = OrderStatus.PENDING;
    private static final OrderStatus UPDATED_STATUS = OrderStatus.CONFIRMED;

    private static final BigDecimal DEFAULT_TOTAL_AMOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_TOTAL_AMOUNT = new BigDecimal(1);
    private static final BigDecimal SMALLER_TOTAL_AMOUNT = new BigDecimal(0 - 1);

    private static final BigDecimal DEFAULT_DISCOUNT_AMOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_DISCOUNT_AMOUNT = new BigDecimal(1);
    private static final BigDecimal SMALLER_DISCOUNT_AMOUNT = new BigDecimal(0 - 1);

    private static final BigDecimal DEFAULT_TAX_AMOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_TAX_AMOUNT = new BigDecimal(1);
    private static final BigDecimal SMALLER_TAX_AMOUNT = new BigDecimal(0 - 1);

    private static final BigDecimal DEFAULT_SHIPPING_AMOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_SHIPPING_AMOUNT = new BigDecimal(1);
    private static final BigDecimal SMALLER_SHIPPING_AMOUNT = new BigDecimal(0 - 1);

    private static final BigDecimal DEFAULT_FINAL_AMOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_FINAL_AMOUNT = new BigDecimal(1);
    private static final BigDecimal SMALLER_FINAL_AMOUNT = new BigDecimal(0 - 1);

    private static final String DEFAULT_CURRENCY = "AAA";
    private static final String UPDATED_CURRENCY = "BBB";

    private static final PaymentStatus DEFAULT_PAYMENT_STATUS = PaymentStatus.PENDING;
    private static final PaymentStatus UPDATED_PAYMENT_STATUS = PaymentStatus.PROCESSING;

    private static final String DEFAULT_SHIPPING_METHOD = "AAAAAAAAAA";
    private static final String UPDATED_SHIPPING_METHOD = "BBBBBBBBBB";

    private static final String DEFAULT_TRACKING_NUMBER = "AAAAAAAAAA";
    private static final String UPDATED_TRACKING_NUMBER = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_ESTIMATED_DELIVERY = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_ESTIMATED_DELIVERY = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_ESTIMATED_DELIVERY = LocalDate.ofEpochDay(-1L);

    private static final LocalDate DEFAULT_ACTUAL_DELIVERY = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_ACTUAL_DELIVERY = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_ACTUAL_DELIVERY = LocalDate.ofEpochDay(-1L);

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_MODIFIED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_MODIFIED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_NOTES = "AAAAAAAAAA";
    private static final String UPDATED_NOTES = "BBBBBBBBBB";

    private static final CustomerType DEFAULT_CUSTOMER_TYPE = CustomerType.B2C;
    private static final CustomerType UPDATED_CUSTOMER_TYPE = CustomerType.B2B;

    private static final Boolean DEFAULT_IS_GIFT = false;
    private static final Boolean UPDATED_IS_GIFT = true;

    private static final String DEFAULT_GIFT_MESSAGE = "AAAAAAAAAA";
    private static final String UPDATED_GIFT_MESSAGE = "BBBBBBBBBB";

    private static final String DEFAULT_COUPON_CODE = "AAAAAAAAAA";
    private static final String UPDATED_COUPON_CODE = "BBBBBBBBBB";

    private static final OrderSource DEFAULT_SOURCE = OrderSource.WEB;
    private static final OrderSource UPDATED_SOURCE = OrderSource.MOBILE_APP;

    private static final DeviceType DEFAULT_DEVICE_TYPE = DeviceType.DESKTOP;
    private static final DeviceType UPDATED_DEVICE_TYPE = DeviceType.MOBILE;

    private static final String DEFAULT_IP_ADDRESS = "AAAAAAAAAA";
    private static final String UPDATED_IP_ADDRESS = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/orders";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/orders";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderSearchRepository orderSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restOrderMockMvc;

    private Order order;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Order createEntity(EntityManager em) {
        Order order = new Order()
            .orderNumber(DEFAULT_ORDER_NUMBER)
            .orderDate(DEFAULT_ORDER_DATE)
            .status(DEFAULT_STATUS)
            .totalAmount(DEFAULT_TOTAL_AMOUNT)
            .discountAmount(DEFAULT_DISCOUNT_AMOUNT)
            .taxAmount(DEFAULT_TAX_AMOUNT)
            .shippingAmount(DEFAULT_SHIPPING_AMOUNT)
            .finalAmount(DEFAULT_FINAL_AMOUNT)
            .currency(DEFAULT_CURRENCY)
            .paymentStatus(DEFAULT_PAYMENT_STATUS)
            .shippingMethod(DEFAULT_SHIPPING_METHOD)
            .trackingNumber(DEFAULT_TRACKING_NUMBER)
            .estimatedDelivery(DEFAULT_ESTIMATED_DELIVERY)
            .actualDelivery(DEFAULT_ACTUAL_DELIVERY)
            .notes(DEFAULT_NOTES)
            .customerType(DEFAULT_CUSTOMER_TYPE)
            .isGift(DEFAULT_IS_GIFT)
            .giftMessage(DEFAULT_GIFT_MESSAGE)
            .couponCode(DEFAULT_COUPON_CODE)
            .source(DEFAULT_SOURCE)
            .deviceType(DEFAULT_DEVICE_TYPE)
            .ipAddress(DEFAULT_IP_ADDRESS);
        order.setCreatedDate(DEFAULT_CREATED_DATE);
        order.setModifiedDate(DEFAULT_MODIFIED_DATE);
        return order;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Order createUpdatedEntity(EntityManager em) {
        Order order = new Order()
            .orderNumber(UPDATED_ORDER_NUMBER)
            .orderDate(UPDATED_ORDER_DATE)
            .status(UPDATED_STATUS)
            .totalAmount(UPDATED_TOTAL_AMOUNT)
            .discountAmount(UPDATED_DISCOUNT_AMOUNT)
            .taxAmount(UPDATED_TAX_AMOUNT)
            .shippingAmount(UPDATED_SHIPPING_AMOUNT)
            .finalAmount(UPDATED_FINAL_AMOUNT)
            .currency(UPDATED_CURRENCY)
            .paymentStatus(UPDATED_PAYMENT_STATUS)
            .shippingMethod(UPDATED_SHIPPING_METHOD)
            .trackingNumber(UPDATED_TRACKING_NUMBER)
            .estimatedDelivery(UPDATED_ESTIMATED_DELIVERY)
            .actualDelivery(UPDATED_ACTUAL_DELIVERY)
            .notes(UPDATED_NOTES)
            .customerType(UPDATED_CUSTOMER_TYPE)
            .isGift(UPDATED_IS_GIFT)
            .giftMessage(UPDATED_GIFT_MESSAGE)
            .couponCode(UPDATED_COUPON_CODE)
            .source(UPDATED_SOURCE)
            .deviceType(UPDATED_DEVICE_TYPE)
            .ipAddress(UPDATED_IP_ADDRESS);
        order.setCreatedDate(UPDATED_CREATED_DATE);
        order.setModifiedDate(UPDATED_MODIFIED_DATE);
        return order;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        orderSearchRepository.deleteAll();
        assertThat(orderSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        order = createEntity(em);
    }

    @Test
    @Transactional
    void createOrder() throws Exception {
        int databaseSizeBeforeCreate = orderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderSearchRepository.findAll());
        // Create the Order
        OrderDTO orderDTO = orderMapper.toDto(order);
        restOrderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderDTO)))
            .andExpect(status().isCreated());

        // Validate the Order in the database
        List<Order> orderList = orderRepository.findAll();
        assertThat(orderList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        Order testOrder = orderList.get(orderList.size() - 1);
        assertThat(testOrder.getOrderNumber()).isEqualTo(DEFAULT_ORDER_NUMBER);
        assertThat(testOrder.getOrderDate()).isEqualTo(DEFAULT_ORDER_DATE);
        assertThat(testOrder.getStatus()).isEqualTo(DEFAULT_STATUS);
        assertThat(testOrder.getTotalAmount()).isEqualByComparingTo(DEFAULT_TOTAL_AMOUNT);
        assertThat(testOrder.getDiscountAmount()).isEqualByComparingTo(DEFAULT_DISCOUNT_AMOUNT);
        assertThat(testOrder.getTaxAmount()).isEqualByComparingTo(DEFAULT_TAX_AMOUNT);
        assertThat(testOrder.getShippingAmount()).isEqualByComparingTo(DEFAULT_SHIPPING_AMOUNT);
        assertThat(testOrder.getFinalAmount()).isEqualByComparingTo(DEFAULT_FINAL_AMOUNT);
        assertThat(testOrder.getCurrency()).isEqualTo(DEFAULT_CURRENCY);
        assertThat(testOrder.getPaymentStatus()).isEqualTo(DEFAULT_PAYMENT_STATUS);
        assertThat(testOrder.getShippingMethod()).isEqualTo(DEFAULT_SHIPPING_METHOD);
        assertThat(testOrder.getTrackingNumber()).isEqualTo(DEFAULT_TRACKING_NUMBER);
        assertThat(testOrder.getEstimatedDelivery()).isEqualTo(DEFAULT_ESTIMATED_DELIVERY);
        assertThat(testOrder.getActualDelivery()).isEqualTo(DEFAULT_ACTUAL_DELIVERY);
        assertThat(testOrder.getNotes()).isEqualTo(DEFAULT_NOTES);
        assertThat(testOrder.getCustomerType()).isEqualTo(DEFAULT_CUSTOMER_TYPE);
        assertThat(testOrder.getIsGift()).isEqualTo(DEFAULT_IS_GIFT);
        assertThat(testOrder.getGiftMessage()).isEqualTo(DEFAULT_GIFT_MESSAGE);
        assertThat(testOrder.getCouponCode()).isEqualTo(DEFAULT_COUPON_CODE);
        assertThat(testOrder.getSource()).isEqualTo(DEFAULT_SOURCE);
        assertThat(testOrder.getDeviceType()).isEqualTo(DEFAULT_DEVICE_TYPE);
        assertThat(testOrder.getIpAddress()).isEqualTo(DEFAULT_IP_ADDRESS);
    }

    @Test
    @Transactional
    void createOrderWithExistingId() throws Exception {
        // Create the Order with an existing ID
        order.setId(1L);
        OrderDTO orderDTO = orderMapper.toDto(order);

        int databaseSizeBeforeCreate = orderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restOrderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Order in the database
        List<Order> orderList = orderRepository.findAll();
        assertThat(orderList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkOrderNumberIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderSearchRepository.findAll());
        // set the field null
        order.setOrderNumber(null);

        // Create the Order, which fails.
        OrderDTO orderDTO = orderMapper.toDto(order);

        restOrderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderDTO)))
            .andExpect(status().isBadRequest());

        List<Order> orderList = orderRepository.findAll();
        assertThat(orderList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkOrderDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderSearchRepository.findAll());
        // set the field null
        order.setOrderDate(null);

        // Create the Order, which fails.
        OrderDTO orderDTO = orderMapper.toDto(order);

        restOrderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderDTO)))
            .andExpect(status().isBadRequest());

        List<Order> orderList = orderRepository.findAll();
        assertThat(orderList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderSearchRepository.findAll());
        // set the field null
        order.setStatus(null);

        // Create the Order, which fails.
        OrderDTO orderDTO = orderMapper.toDto(order);

        restOrderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderDTO)))
            .andExpect(status().isBadRequest());

        List<Order> orderList = orderRepository.findAll();
        assertThat(orderList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkTotalAmountIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderSearchRepository.findAll());
        // set the field null
        order.setTotalAmount(null);

        // Create the Order, which fails.
        OrderDTO orderDTO = orderMapper.toDto(order);

        restOrderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderDTO)))
            .andExpect(status().isBadRequest());

        List<Order> orderList = orderRepository.findAll();
        assertThat(orderList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkFinalAmountIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderSearchRepository.findAll());
        // set the field null
        order.setFinalAmount(null);

        // Create the Order, which fails.
        OrderDTO orderDTO = orderMapper.toDto(order);

        restOrderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderDTO)))
            .andExpect(status().isBadRequest());

        List<Order> orderList = orderRepository.findAll();
        assertThat(orderList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCurrencyIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderSearchRepository.findAll());
        // set the field null
        order.setCurrency(null);

        // Create the Order, which fails.
        OrderDTO orderDTO = orderMapper.toDto(order);

        restOrderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderDTO)))
            .andExpect(status().isBadRequest());

        List<Order> orderList = orderRepository.findAll();
        assertThat(orderList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkPaymentStatusIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderSearchRepository.findAll());
        // set the field null
        order.setPaymentStatus(null);

        // Create the Order, which fails.
        OrderDTO orderDTO = orderMapper.toDto(order);

        restOrderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderDTO)))
            .andExpect(status().isBadRequest());

        List<Order> orderList = orderRepository.findAll();
        assertThat(orderList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCustomerTypeIsRequired() throws Exception {
        int databaseSizeBeforeTest = orderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderSearchRepository.findAll());
        // set the field null
        order.setCustomerType(null);

        // Create the Order, which fails.
        OrderDTO orderDTO = orderMapper.toDto(order);

        restOrderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderDTO)))
            .andExpect(status().isBadRequest());

        List<Order> orderList = orderRepository.findAll();
        assertThat(orderList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllOrders() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList
        restOrderMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(order.getId().intValue())))
            .andExpect(jsonPath("$.[*].orderNumber").value(hasItem(DEFAULT_ORDER_NUMBER)))
            .andExpect(jsonPath("$.[*].orderDate").value(hasItem(DEFAULT_ORDER_DATE.toString())))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].totalAmount").value(hasItem(sameNumber(DEFAULT_TOTAL_AMOUNT))))
            .andExpect(jsonPath("$.[*].discountAmount").value(hasItem(sameNumber(DEFAULT_DISCOUNT_AMOUNT))))
            .andExpect(jsonPath("$.[*].taxAmount").value(hasItem(sameNumber(DEFAULT_TAX_AMOUNT))))
            .andExpect(jsonPath("$.[*].shippingAmount").value(hasItem(sameNumber(DEFAULT_SHIPPING_AMOUNT))))
            .andExpect(jsonPath("$.[*].finalAmount").value(hasItem(sameNumber(DEFAULT_FINAL_AMOUNT))))
            .andExpect(jsonPath("$.[*].currency").value(hasItem(DEFAULT_CURRENCY)))
            .andExpect(jsonPath("$.[*].paymentStatus").value(hasItem(DEFAULT_PAYMENT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].shippingMethod").value(hasItem(DEFAULT_SHIPPING_METHOD)))
            .andExpect(jsonPath("$.[*].trackingNumber").value(hasItem(DEFAULT_TRACKING_NUMBER)))
            .andExpect(jsonPath("$.[*].estimatedDelivery").value(hasItem(DEFAULT_ESTIMATED_DELIVERY.toString())))
            .andExpect(jsonPath("$.[*].actualDelivery").value(hasItem(DEFAULT_ACTUAL_DELIVERY.toString())))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES.toString())))
            .andExpect(jsonPath("$.[*].customerType").value(hasItem(DEFAULT_CUSTOMER_TYPE.toString())))
            .andExpect(jsonPath("$.[*].isGift").value(hasItem(DEFAULT_IS_GIFT.booleanValue())))
            .andExpect(jsonPath("$.[*].giftMessage").value(hasItem(DEFAULT_GIFT_MESSAGE)))
            .andExpect(jsonPath("$.[*].couponCode").value(hasItem(DEFAULT_COUPON_CODE)))
            .andExpect(jsonPath("$.[*].source").value(hasItem(DEFAULT_SOURCE.toString())))
            .andExpect(jsonPath("$.[*].deviceType").value(hasItem(DEFAULT_DEVICE_TYPE.toString())))
            .andExpect(jsonPath("$.[*].ipAddress").value(hasItem(DEFAULT_IP_ADDRESS)));
    }

    @Test
    @Transactional
    void getOrder() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get the order
        restOrderMockMvc
            .perform(get(ENTITY_API_URL_ID, order.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(order.getId().intValue()))
            .andExpect(jsonPath("$.orderNumber").value(DEFAULT_ORDER_NUMBER))
            .andExpect(jsonPath("$.orderDate").value(DEFAULT_ORDER_DATE.toString()))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.totalAmount").value(sameNumber(DEFAULT_TOTAL_AMOUNT)))
            .andExpect(jsonPath("$.discountAmount").value(sameNumber(DEFAULT_DISCOUNT_AMOUNT)))
            .andExpect(jsonPath("$.taxAmount").value(sameNumber(DEFAULT_TAX_AMOUNT)))
            .andExpect(jsonPath("$.shippingAmount").value(sameNumber(DEFAULT_SHIPPING_AMOUNT)))
            .andExpect(jsonPath("$.finalAmount").value(sameNumber(DEFAULT_FINAL_AMOUNT)))
            .andExpect(jsonPath("$.currency").value(DEFAULT_CURRENCY))
            .andExpect(jsonPath("$.paymentStatus").value(DEFAULT_PAYMENT_STATUS.toString()))
            .andExpect(jsonPath("$.shippingMethod").value(DEFAULT_SHIPPING_METHOD))
            .andExpect(jsonPath("$.trackingNumber").value(DEFAULT_TRACKING_NUMBER))
            .andExpect(jsonPath("$.estimatedDelivery").value(DEFAULT_ESTIMATED_DELIVERY.toString()))
            .andExpect(jsonPath("$.actualDelivery").value(DEFAULT_ACTUAL_DELIVERY.toString()))
            .andExpect(jsonPath("$.notes").value(DEFAULT_NOTES.toString()))
            .andExpect(jsonPath("$.customerType").value(DEFAULT_CUSTOMER_TYPE.toString()))
            .andExpect(jsonPath("$.isGift").value(DEFAULT_IS_GIFT.booleanValue()))
            .andExpect(jsonPath("$.giftMessage").value(DEFAULT_GIFT_MESSAGE))
            .andExpect(jsonPath("$.couponCode").value(DEFAULT_COUPON_CODE))
            .andExpect(jsonPath("$.source").value(DEFAULT_SOURCE.toString()))
            .andExpect(jsonPath("$.deviceType").value(DEFAULT_DEVICE_TYPE.toString()))
            .andExpect(jsonPath("$.ipAddress").value(DEFAULT_IP_ADDRESS));
    }

    @Test
    @Transactional
    void getOrdersByIdFiltering() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        Long id = order.getId();

        defaultOrderShouldBeFound("id.equals=" + id);
        defaultOrderShouldNotBeFound("id.notEquals=" + id);

        defaultOrderShouldBeFound("id.greaterThanOrEqual=" + id);
        defaultOrderShouldNotBeFound("id.greaterThan=" + id);

        defaultOrderShouldBeFound("id.lessThanOrEqual=" + id);
        defaultOrderShouldNotBeFound("id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllOrdersByOrderNumberIsEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where orderNumber equals to DEFAULT_ORDER_NUMBER
        defaultOrderShouldBeFound("orderNumber.equals=" + DEFAULT_ORDER_NUMBER);

        // Get all the orderList where orderNumber equals to UPDATED_ORDER_NUMBER
        defaultOrderShouldNotBeFound("orderNumber.equals=" + UPDATED_ORDER_NUMBER);
    }

    @Test
    @Transactional
    void getAllOrdersByOrderNumberIsInShouldWork() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where orderNumber in DEFAULT_ORDER_NUMBER or UPDATED_ORDER_NUMBER
        defaultOrderShouldBeFound("orderNumber.in=" + DEFAULT_ORDER_NUMBER + "," + UPDATED_ORDER_NUMBER);

        // Get all the orderList where orderNumber equals to UPDATED_ORDER_NUMBER
        defaultOrderShouldNotBeFound("orderNumber.in=" + UPDATED_ORDER_NUMBER);
    }

    @Test
    @Transactional
    void getAllOrdersByOrderNumberIsNullOrNotNull() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where orderNumber is not null
        defaultOrderShouldBeFound("orderNumber.specified=true");

        // Get all the orderList where orderNumber is null
        defaultOrderShouldNotBeFound("orderNumber.specified=false");
    }

    @Test
    @Transactional
    void getAllOrdersByOrderNumberContainsSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where orderNumber contains DEFAULT_ORDER_NUMBER
        defaultOrderShouldBeFound("orderNumber.contains=" + DEFAULT_ORDER_NUMBER);

        // Get all the orderList where orderNumber contains UPDATED_ORDER_NUMBER
        defaultOrderShouldNotBeFound("orderNumber.contains=" + UPDATED_ORDER_NUMBER);
    }

    @Test
    @Transactional
    void getAllOrdersByOrderNumberNotContainsSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where orderNumber does not contain DEFAULT_ORDER_NUMBER
        defaultOrderShouldNotBeFound("orderNumber.doesNotContain=" + DEFAULT_ORDER_NUMBER);

        // Get all the orderList where orderNumber does not contain UPDATED_ORDER_NUMBER
        defaultOrderShouldBeFound("orderNumber.doesNotContain=" + UPDATED_ORDER_NUMBER);
    }

    @Test
    @Transactional
    void getAllOrdersByOrderDateIsEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where orderDate equals to DEFAULT_ORDER_DATE
        defaultOrderShouldBeFound("orderDate.equals=" + DEFAULT_ORDER_DATE);

        // Get all the orderList where orderDate equals to UPDATED_ORDER_DATE
        defaultOrderShouldNotBeFound("orderDate.equals=" + UPDATED_ORDER_DATE);
    }

    @Test
    @Transactional
    void getAllOrdersByOrderDateIsInShouldWork() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where orderDate in DEFAULT_ORDER_DATE or UPDATED_ORDER_DATE
        defaultOrderShouldBeFound("orderDate.in=" + DEFAULT_ORDER_DATE + "," + UPDATED_ORDER_DATE);

        // Get all the orderList where orderDate equals to UPDATED_ORDER_DATE
        defaultOrderShouldNotBeFound("orderDate.in=" + UPDATED_ORDER_DATE);
    }

    @Test
    @Transactional
    void getAllOrdersByOrderDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where orderDate is not null
        defaultOrderShouldBeFound("orderDate.specified=true");

        // Get all the orderList where orderDate is null
        defaultOrderShouldNotBeFound("orderDate.specified=false");
    }

    @Test
    @Transactional
    void getAllOrdersByStatusIsEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where status equals to DEFAULT_STATUS
        defaultOrderShouldBeFound("status.equals=" + DEFAULT_STATUS);

        // Get all the orderList where status equals to UPDATED_STATUS
        defaultOrderShouldNotBeFound("status.equals=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllOrdersByStatusIsInShouldWork() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where status in DEFAULT_STATUS or UPDATED_STATUS
        defaultOrderShouldBeFound("status.in=" + DEFAULT_STATUS + "," + UPDATED_STATUS);

        // Get all the orderList where status equals to UPDATED_STATUS
        defaultOrderShouldNotBeFound("status.in=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllOrdersByStatusIsNullOrNotNull() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where status is not null
        defaultOrderShouldBeFound("status.specified=true");

        // Get all the orderList where status is null
        defaultOrderShouldNotBeFound("status.specified=false");
    }

    @Test
    @Transactional
    void getAllOrdersByTotalAmountIsEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where totalAmount equals to DEFAULT_TOTAL_AMOUNT
        defaultOrderShouldBeFound("totalAmount.equals=" + DEFAULT_TOTAL_AMOUNT);

        // Get all the orderList where totalAmount equals to UPDATED_TOTAL_AMOUNT
        defaultOrderShouldNotBeFound("totalAmount.equals=" + UPDATED_TOTAL_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByTotalAmountIsInShouldWork() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where totalAmount in DEFAULT_TOTAL_AMOUNT or UPDATED_TOTAL_AMOUNT
        defaultOrderShouldBeFound("totalAmount.in=" + DEFAULT_TOTAL_AMOUNT + "," + UPDATED_TOTAL_AMOUNT);

        // Get all the orderList where totalAmount equals to UPDATED_TOTAL_AMOUNT
        defaultOrderShouldNotBeFound("totalAmount.in=" + UPDATED_TOTAL_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByTotalAmountIsNullOrNotNull() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where totalAmount is not null
        defaultOrderShouldBeFound("totalAmount.specified=true");

        // Get all the orderList where totalAmount is null
        defaultOrderShouldNotBeFound("totalAmount.specified=false");
    }

    @Test
    @Transactional
    void getAllOrdersByTotalAmountIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where totalAmount is greater than or equal to DEFAULT_TOTAL_AMOUNT
        defaultOrderShouldBeFound("totalAmount.greaterThanOrEqual=" + DEFAULT_TOTAL_AMOUNT);

        // Get all the orderList where totalAmount is greater than or equal to UPDATED_TOTAL_AMOUNT
        defaultOrderShouldNotBeFound("totalAmount.greaterThanOrEqual=" + UPDATED_TOTAL_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByTotalAmountIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where totalAmount is less than or equal to DEFAULT_TOTAL_AMOUNT
        defaultOrderShouldBeFound("totalAmount.lessThanOrEqual=" + DEFAULT_TOTAL_AMOUNT);

        // Get all the orderList where totalAmount is less than or equal to SMALLER_TOTAL_AMOUNT
        defaultOrderShouldNotBeFound("totalAmount.lessThanOrEqual=" + SMALLER_TOTAL_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByTotalAmountIsLessThanSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where totalAmount is less than DEFAULT_TOTAL_AMOUNT
        defaultOrderShouldNotBeFound("totalAmount.lessThan=" + DEFAULT_TOTAL_AMOUNT);

        // Get all the orderList where totalAmount is less than UPDATED_TOTAL_AMOUNT
        defaultOrderShouldBeFound("totalAmount.lessThan=" + UPDATED_TOTAL_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByTotalAmountIsGreaterThanSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where totalAmount is greater than DEFAULT_TOTAL_AMOUNT
        defaultOrderShouldNotBeFound("totalAmount.greaterThan=" + DEFAULT_TOTAL_AMOUNT);

        // Get all the orderList where totalAmount is greater than SMALLER_TOTAL_AMOUNT
        defaultOrderShouldBeFound("totalAmount.greaterThan=" + SMALLER_TOTAL_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByDiscountAmountIsEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where discountAmount equals to DEFAULT_DISCOUNT_AMOUNT
        defaultOrderShouldBeFound("discountAmount.equals=" + DEFAULT_DISCOUNT_AMOUNT);

        // Get all the orderList where discountAmount equals to UPDATED_DISCOUNT_AMOUNT
        defaultOrderShouldNotBeFound("discountAmount.equals=" + UPDATED_DISCOUNT_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByDiscountAmountIsInShouldWork() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where discountAmount in DEFAULT_DISCOUNT_AMOUNT or UPDATED_DISCOUNT_AMOUNT
        defaultOrderShouldBeFound("discountAmount.in=" + DEFAULT_DISCOUNT_AMOUNT + "," + UPDATED_DISCOUNT_AMOUNT);

        // Get all the orderList where discountAmount equals to UPDATED_DISCOUNT_AMOUNT
        defaultOrderShouldNotBeFound("discountAmount.in=" + UPDATED_DISCOUNT_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByDiscountAmountIsNullOrNotNull() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where discountAmount is not null
        defaultOrderShouldBeFound("discountAmount.specified=true");

        // Get all the orderList where discountAmount is null
        defaultOrderShouldNotBeFound("discountAmount.specified=false");
    }

    @Test
    @Transactional
    void getAllOrdersByDiscountAmountIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where discountAmount is greater than or equal to DEFAULT_DISCOUNT_AMOUNT
        defaultOrderShouldBeFound("discountAmount.greaterThanOrEqual=" + DEFAULT_DISCOUNT_AMOUNT);

        // Get all the orderList where discountAmount is greater than or equal to UPDATED_DISCOUNT_AMOUNT
        defaultOrderShouldNotBeFound("discountAmount.greaterThanOrEqual=" + UPDATED_DISCOUNT_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByDiscountAmountIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where discountAmount is less than or equal to DEFAULT_DISCOUNT_AMOUNT
        defaultOrderShouldBeFound("discountAmount.lessThanOrEqual=" + DEFAULT_DISCOUNT_AMOUNT);

        // Get all the orderList where discountAmount is less than or equal to SMALLER_DISCOUNT_AMOUNT
        defaultOrderShouldNotBeFound("discountAmount.lessThanOrEqual=" + SMALLER_DISCOUNT_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByDiscountAmountIsLessThanSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where discountAmount is less than DEFAULT_DISCOUNT_AMOUNT
        defaultOrderShouldNotBeFound("discountAmount.lessThan=" + DEFAULT_DISCOUNT_AMOUNT);

        // Get all the orderList where discountAmount is less than UPDATED_DISCOUNT_AMOUNT
        defaultOrderShouldBeFound("discountAmount.lessThan=" + UPDATED_DISCOUNT_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByDiscountAmountIsGreaterThanSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where discountAmount is greater than DEFAULT_DISCOUNT_AMOUNT
        defaultOrderShouldNotBeFound("discountAmount.greaterThan=" + DEFAULT_DISCOUNT_AMOUNT);

        // Get all the orderList where discountAmount is greater than SMALLER_DISCOUNT_AMOUNT
        defaultOrderShouldBeFound("discountAmount.greaterThan=" + SMALLER_DISCOUNT_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByTaxAmountIsEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where taxAmount equals to DEFAULT_TAX_AMOUNT
        defaultOrderShouldBeFound("taxAmount.equals=" + DEFAULT_TAX_AMOUNT);

        // Get all the orderList where taxAmount equals to UPDATED_TAX_AMOUNT
        defaultOrderShouldNotBeFound("taxAmount.equals=" + UPDATED_TAX_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByTaxAmountIsInShouldWork() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where taxAmount in DEFAULT_TAX_AMOUNT or UPDATED_TAX_AMOUNT
        defaultOrderShouldBeFound("taxAmount.in=" + DEFAULT_TAX_AMOUNT + "," + UPDATED_TAX_AMOUNT);

        // Get all the orderList where taxAmount equals to UPDATED_TAX_AMOUNT
        defaultOrderShouldNotBeFound("taxAmount.in=" + UPDATED_TAX_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByTaxAmountIsNullOrNotNull() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where taxAmount is not null
        defaultOrderShouldBeFound("taxAmount.specified=true");

        // Get all the orderList where taxAmount is null
        defaultOrderShouldNotBeFound("taxAmount.specified=false");
    }

    @Test
    @Transactional
    void getAllOrdersByTaxAmountIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where taxAmount is greater than or equal to DEFAULT_TAX_AMOUNT
        defaultOrderShouldBeFound("taxAmount.greaterThanOrEqual=" + DEFAULT_TAX_AMOUNT);

        // Get all the orderList where taxAmount is greater than or equal to UPDATED_TAX_AMOUNT
        defaultOrderShouldNotBeFound("taxAmount.greaterThanOrEqual=" + UPDATED_TAX_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByTaxAmountIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where taxAmount is less than or equal to DEFAULT_TAX_AMOUNT
        defaultOrderShouldBeFound("taxAmount.lessThanOrEqual=" + DEFAULT_TAX_AMOUNT);

        // Get all the orderList where taxAmount is less than or equal to SMALLER_TAX_AMOUNT
        defaultOrderShouldNotBeFound("taxAmount.lessThanOrEqual=" + SMALLER_TAX_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByTaxAmountIsLessThanSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where taxAmount is less than DEFAULT_TAX_AMOUNT
        defaultOrderShouldNotBeFound("taxAmount.lessThan=" + DEFAULT_TAX_AMOUNT);

        // Get all the orderList where taxAmount is less than UPDATED_TAX_AMOUNT
        defaultOrderShouldBeFound("taxAmount.lessThan=" + UPDATED_TAX_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByTaxAmountIsGreaterThanSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where taxAmount is greater than DEFAULT_TAX_AMOUNT
        defaultOrderShouldNotBeFound("taxAmount.greaterThan=" + DEFAULT_TAX_AMOUNT);

        // Get all the orderList where taxAmount is greater than SMALLER_TAX_AMOUNT
        defaultOrderShouldBeFound("taxAmount.greaterThan=" + SMALLER_TAX_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByShippingAmountIsEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where shippingAmount equals to DEFAULT_SHIPPING_AMOUNT
        defaultOrderShouldBeFound("shippingAmount.equals=" + DEFAULT_SHIPPING_AMOUNT);

        // Get all the orderList where shippingAmount equals to UPDATED_SHIPPING_AMOUNT
        defaultOrderShouldNotBeFound("shippingAmount.equals=" + UPDATED_SHIPPING_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByShippingAmountIsInShouldWork() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where shippingAmount in DEFAULT_SHIPPING_AMOUNT or UPDATED_SHIPPING_AMOUNT
        defaultOrderShouldBeFound("shippingAmount.in=" + DEFAULT_SHIPPING_AMOUNT + "," + UPDATED_SHIPPING_AMOUNT);

        // Get all the orderList where shippingAmount equals to UPDATED_SHIPPING_AMOUNT
        defaultOrderShouldNotBeFound("shippingAmount.in=" + UPDATED_SHIPPING_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByShippingAmountIsNullOrNotNull() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where shippingAmount is not null
        defaultOrderShouldBeFound("shippingAmount.specified=true");

        // Get all the orderList where shippingAmount is null
        defaultOrderShouldNotBeFound("shippingAmount.specified=false");
    }

    @Test
    @Transactional
    void getAllOrdersByShippingAmountIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where shippingAmount is greater than or equal to DEFAULT_SHIPPING_AMOUNT
        defaultOrderShouldBeFound("shippingAmount.greaterThanOrEqual=" + DEFAULT_SHIPPING_AMOUNT);

        // Get all the orderList where shippingAmount is greater than or equal to UPDATED_SHIPPING_AMOUNT
        defaultOrderShouldNotBeFound("shippingAmount.greaterThanOrEqual=" + UPDATED_SHIPPING_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByShippingAmountIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where shippingAmount is less than or equal to DEFAULT_SHIPPING_AMOUNT
        defaultOrderShouldBeFound("shippingAmount.lessThanOrEqual=" + DEFAULT_SHIPPING_AMOUNT);

        // Get all the orderList where shippingAmount is less than or equal to SMALLER_SHIPPING_AMOUNT
        defaultOrderShouldNotBeFound("shippingAmount.lessThanOrEqual=" + SMALLER_SHIPPING_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByShippingAmountIsLessThanSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where shippingAmount is less than DEFAULT_SHIPPING_AMOUNT
        defaultOrderShouldNotBeFound("shippingAmount.lessThan=" + DEFAULT_SHIPPING_AMOUNT);

        // Get all the orderList where shippingAmount is less than UPDATED_SHIPPING_AMOUNT
        defaultOrderShouldBeFound("shippingAmount.lessThan=" + UPDATED_SHIPPING_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByShippingAmountIsGreaterThanSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where shippingAmount is greater than DEFAULT_SHIPPING_AMOUNT
        defaultOrderShouldNotBeFound("shippingAmount.greaterThan=" + DEFAULT_SHIPPING_AMOUNT);

        // Get all the orderList where shippingAmount is greater than SMALLER_SHIPPING_AMOUNT
        defaultOrderShouldBeFound("shippingAmount.greaterThan=" + SMALLER_SHIPPING_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByFinalAmountIsEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where finalAmount equals to DEFAULT_FINAL_AMOUNT
        defaultOrderShouldBeFound("finalAmount.equals=" + DEFAULT_FINAL_AMOUNT);

        // Get all the orderList where finalAmount equals to UPDATED_FINAL_AMOUNT
        defaultOrderShouldNotBeFound("finalAmount.equals=" + UPDATED_FINAL_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByFinalAmountIsInShouldWork() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where finalAmount in DEFAULT_FINAL_AMOUNT or UPDATED_FINAL_AMOUNT
        defaultOrderShouldBeFound("finalAmount.in=" + DEFAULT_FINAL_AMOUNT + "," + UPDATED_FINAL_AMOUNT);

        // Get all the orderList where finalAmount equals to UPDATED_FINAL_AMOUNT
        defaultOrderShouldNotBeFound("finalAmount.in=" + UPDATED_FINAL_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByFinalAmountIsNullOrNotNull() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where finalAmount is not null
        defaultOrderShouldBeFound("finalAmount.specified=true");

        // Get all the orderList where finalAmount is null
        defaultOrderShouldNotBeFound("finalAmount.specified=false");
    }

    @Test
    @Transactional
    void getAllOrdersByFinalAmountIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where finalAmount is greater than or equal to DEFAULT_FINAL_AMOUNT
        defaultOrderShouldBeFound("finalAmount.greaterThanOrEqual=" + DEFAULT_FINAL_AMOUNT);

        // Get all the orderList where finalAmount is greater than or equal to UPDATED_FINAL_AMOUNT
        defaultOrderShouldNotBeFound("finalAmount.greaterThanOrEqual=" + UPDATED_FINAL_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByFinalAmountIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where finalAmount is less than or equal to DEFAULT_FINAL_AMOUNT
        defaultOrderShouldBeFound("finalAmount.lessThanOrEqual=" + DEFAULT_FINAL_AMOUNT);

        // Get all the orderList where finalAmount is less than or equal to SMALLER_FINAL_AMOUNT
        defaultOrderShouldNotBeFound("finalAmount.lessThanOrEqual=" + SMALLER_FINAL_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByFinalAmountIsLessThanSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where finalAmount is less than DEFAULT_FINAL_AMOUNT
        defaultOrderShouldNotBeFound("finalAmount.lessThan=" + DEFAULT_FINAL_AMOUNT);

        // Get all the orderList where finalAmount is less than UPDATED_FINAL_AMOUNT
        defaultOrderShouldBeFound("finalAmount.lessThan=" + UPDATED_FINAL_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByFinalAmountIsGreaterThanSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where finalAmount is greater than DEFAULT_FINAL_AMOUNT
        defaultOrderShouldNotBeFound("finalAmount.greaterThan=" + DEFAULT_FINAL_AMOUNT);

        // Get all the orderList where finalAmount is greater than SMALLER_FINAL_AMOUNT
        defaultOrderShouldBeFound("finalAmount.greaterThan=" + SMALLER_FINAL_AMOUNT);
    }

    @Test
    @Transactional
    void getAllOrdersByCurrencyIsEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where currency equals to DEFAULT_CURRENCY
        defaultOrderShouldBeFound("currency.equals=" + DEFAULT_CURRENCY);

        // Get all the orderList where currency equals to UPDATED_CURRENCY
        defaultOrderShouldNotBeFound("currency.equals=" + UPDATED_CURRENCY);
    }

    @Test
    @Transactional
    void getAllOrdersByCurrencyIsInShouldWork() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where currency in DEFAULT_CURRENCY or UPDATED_CURRENCY
        defaultOrderShouldBeFound("currency.in=" + DEFAULT_CURRENCY + "," + UPDATED_CURRENCY);

        // Get all the orderList where currency equals to UPDATED_CURRENCY
        defaultOrderShouldNotBeFound("currency.in=" + UPDATED_CURRENCY);
    }

    @Test
    @Transactional
    void getAllOrdersByCurrencyIsNullOrNotNull() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where currency is not null
        defaultOrderShouldBeFound("currency.specified=true");

        // Get all the orderList where currency is null
        defaultOrderShouldNotBeFound("currency.specified=false");
    }

    @Test
    @Transactional
    void getAllOrdersByCurrencyContainsSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where currency contains DEFAULT_CURRENCY
        defaultOrderShouldBeFound("currency.contains=" + DEFAULT_CURRENCY);

        // Get all the orderList where currency contains UPDATED_CURRENCY
        defaultOrderShouldNotBeFound("currency.contains=" + UPDATED_CURRENCY);
    }

    @Test
    @Transactional
    void getAllOrdersByCurrencyNotContainsSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where currency does not contain DEFAULT_CURRENCY
        defaultOrderShouldNotBeFound("currency.doesNotContain=" + DEFAULT_CURRENCY);

        // Get all the orderList where currency does not contain UPDATED_CURRENCY
        defaultOrderShouldBeFound("currency.doesNotContain=" + UPDATED_CURRENCY);
    }

    @Test
    @Transactional
    void getAllOrdersByPaymentStatusIsEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where paymentStatus equals to DEFAULT_PAYMENT_STATUS
        defaultOrderShouldBeFound("paymentStatus.equals=" + DEFAULT_PAYMENT_STATUS);

        // Get all the orderList where paymentStatus equals to UPDATED_PAYMENT_STATUS
        defaultOrderShouldNotBeFound("paymentStatus.equals=" + UPDATED_PAYMENT_STATUS);
    }

    @Test
    @Transactional
    void getAllOrdersByPaymentStatusIsInShouldWork() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where paymentStatus in DEFAULT_PAYMENT_STATUS or UPDATED_PAYMENT_STATUS
        defaultOrderShouldBeFound("paymentStatus.in=" + DEFAULT_PAYMENT_STATUS + "," + UPDATED_PAYMENT_STATUS);

        // Get all the orderList where paymentStatus equals to UPDATED_PAYMENT_STATUS
        defaultOrderShouldNotBeFound("paymentStatus.in=" + UPDATED_PAYMENT_STATUS);
    }

    @Test
    @Transactional
    void getAllOrdersByPaymentStatusIsNullOrNotNull() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where paymentStatus is not null
        defaultOrderShouldBeFound("paymentStatus.specified=true");

        // Get all the orderList where paymentStatus is null
        defaultOrderShouldNotBeFound("paymentStatus.specified=false");
    }

    @Test
    @Transactional
    void getAllOrdersByShippingMethodIsEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where shippingMethod equals to DEFAULT_SHIPPING_METHOD
        defaultOrderShouldBeFound("shippingMethod.equals=" + DEFAULT_SHIPPING_METHOD);

        // Get all the orderList where shippingMethod equals to UPDATED_SHIPPING_METHOD
        defaultOrderShouldNotBeFound("shippingMethod.equals=" + UPDATED_SHIPPING_METHOD);
    }

    @Test
    @Transactional
    void getAllOrdersByShippingMethodIsInShouldWork() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where shippingMethod in DEFAULT_SHIPPING_METHOD or UPDATED_SHIPPING_METHOD
        defaultOrderShouldBeFound("shippingMethod.in=" + DEFAULT_SHIPPING_METHOD + "," + UPDATED_SHIPPING_METHOD);

        // Get all the orderList where shippingMethod equals to UPDATED_SHIPPING_METHOD
        defaultOrderShouldNotBeFound("shippingMethod.in=" + UPDATED_SHIPPING_METHOD);
    }

    @Test
    @Transactional
    void getAllOrdersByShippingMethodIsNullOrNotNull() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where shippingMethod is not null
        defaultOrderShouldBeFound("shippingMethod.specified=true");

        // Get all the orderList where shippingMethod is null
        defaultOrderShouldNotBeFound("shippingMethod.specified=false");
    }

    @Test
    @Transactional
    void getAllOrdersByShippingMethodContainsSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where shippingMethod contains DEFAULT_SHIPPING_METHOD
        defaultOrderShouldBeFound("shippingMethod.contains=" + DEFAULT_SHIPPING_METHOD);

        // Get all the orderList where shippingMethod contains UPDATED_SHIPPING_METHOD
        defaultOrderShouldNotBeFound("shippingMethod.contains=" + UPDATED_SHIPPING_METHOD);
    }

    @Test
    @Transactional
    void getAllOrdersByShippingMethodNotContainsSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where shippingMethod does not contain DEFAULT_SHIPPING_METHOD
        defaultOrderShouldNotBeFound("shippingMethod.doesNotContain=" + DEFAULT_SHIPPING_METHOD);

        // Get all the orderList where shippingMethod does not contain UPDATED_SHIPPING_METHOD
        defaultOrderShouldBeFound("shippingMethod.doesNotContain=" + UPDATED_SHIPPING_METHOD);
    }

    @Test
    @Transactional
    void getAllOrdersByTrackingNumberIsEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where trackingNumber equals to DEFAULT_TRACKING_NUMBER
        defaultOrderShouldBeFound("trackingNumber.equals=" + DEFAULT_TRACKING_NUMBER);

        // Get all the orderList where trackingNumber equals to UPDATED_TRACKING_NUMBER
        defaultOrderShouldNotBeFound("trackingNumber.equals=" + UPDATED_TRACKING_NUMBER);
    }

    @Test
    @Transactional
    void getAllOrdersByTrackingNumberIsInShouldWork() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where trackingNumber in DEFAULT_TRACKING_NUMBER or UPDATED_TRACKING_NUMBER
        defaultOrderShouldBeFound("trackingNumber.in=" + DEFAULT_TRACKING_NUMBER + "," + UPDATED_TRACKING_NUMBER);

        // Get all the orderList where trackingNumber equals to UPDATED_TRACKING_NUMBER
        defaultOrderShouldNotBeFound("trackingNumber.in=" + UPDATED_TRACKING_NUMBER);
    }

    @Test
    @Transactional
    void getAllOrdersByTrackingNumberIsNullOrNotNull() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where trackingNumber is not null
        defaultOrderShouldBeFound("trackingNumber.specified=true");

        // Get all the orderList where trackingNumber is null
        defaultOrderShouldNotBeFound("trackingNumber.specified=false");
    }

    @Test
    @Transactional
    void getAllOrdersByTrackingNumberContainsSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where trackingNumber contains DEFAULT_TRACKING_NUMBER
        defaultOrderShouldBeFound("trackingNumber.contains=" + DEFAULT_TRACKING_NUMBER);

        // Get all the orderList where trackingNumber contains UPDATED_TRACKING_NUMBER
        defaultOrderShouldNotBeFound("trackingNumber.contains=" + UPDATED_TRACKING_NUMBER);
    }

    @Test
    @Transactional
    void getAllOrdersByTrackingNumberNotContainsSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where trackingNumber does not contain DEFAULT_TRACKING_NUMBER
        defaultOrderShouldNotBeFound("trackingNumber.doesNotContain=" + DEFAULT_TRACKING_NUMBER);

        // Get all the orderList where trackingNumber does not contain UPDATED_TRACKING_NUMBER
        defaultOrderShouldBeFound("trackingNumber.doesNotContain=" + UPDATED_TRACKING_NUMBER);
    }

    @Test
    @Transactional
    void getAllOrdersByEstimatedDeliveryIsEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where estimatedDelivery equals to DEFAULT_ESTIMATED_DELIVERY
        defaultOrderShouldBeFound("estimatedDelivery.equals=" + DEFAULT_ESTIMATED_DELIVERY);

        // Get all the orderList where estimatedDelivery equals to UPDATED_ESTIMATED_DELIVERY
        defaultOrderShouldNotBeFound("estimatedDelivery.equals=" + UPDATED_ESTIMATED_DELIVERY);
    }

    @Test
    @Transactional
    void getAllOrdersByEstimatedDeliveryIsInShouldWork() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where estimatedDelivery in DEFAULT_ESTIMATED_DELIVERY or UPDATED_ESTIMATED_DELIVERY
        defaultOrderShouldBeFound("estimatedDelivery.in=" + DEFAULT_ESTIMATED_DELIVERY + "," + UPDATED_ESTIMATED_DELIVERY);

        // Get all the orderList where estimatedDelivery equals to UPDATED_ESTIMATED_DELIVERY
        defaultOrderShouldNotBeFound("estimatedDelivery.in=" + UPDATED_ESTIMATED_DELIVERY);
    }

    @Test
    @Transactional
    void getAllOrdersByEstimatedDeliveryIsNullOrNotNull() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where estimatedDelivery is not null
        defaultOrderShouldBeFound("estimatedDelivery.specified=true");

        // Get all the orderList where estimatedDelivery is null
        defaultOrderShouldNotBeFound("estimatedDelivery.specified=false");
    }

    @Test
    @Transactional
    void getAllOrdersByEstimatedDeliveryIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where estimatedDelivery is greater than or equal to DEFAULT_ESTIMATED_DELIVERY
        defaultOrderShouldBeFound("estimatedDelivery.greaterThanOrEqual=" + DEFAULT_ESTIMATED_DELIVERY);

        // Get all the orderList where estimatedDelivery is greater than or equal to UPDATED_ESTIMATED_DELIVERY
        defaultOrderShouldNotBeFound("estimatedDelivery.greaterThanOrEqual=" + UPDATED_ESTIMATED_DELIVERY);
    }

    @Test
    @Transactional
    void getAllOrdersByEstimatedDeliveryIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where estimatedDelivery is less than or equal to DEFAULT_ESTIMATED_DELIVERY
        defaultOrderShouldBeFound("estimatedDelivery.lessThanOrEqual=" + DEFAULT_ESTIMATED_DELIVERY);

        // Get all the orderList where estimatedDelivery is less than or equal to SMALLER_ESTIMATED_DELIVERY
        defaultOrderShouldNotBeFound("estimatedDelivery.lessThanOrEqual=" + SMALLER_ESTIMATED_DELIVERY);
    }

    @Test
    @Transactional
    void getAllOrdersByEstimatedDeliveryIsLessThanSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where estimatedDelivery is less than DEFAULT_ESTIMATED_DELIVERY
        defaultOrderShouldNotBeFound("estimatedDelivery.lessThan=" + DEFAULT_ESTIMATED_DELIVERY);

        // Get all the orderList where estimatedDelivery is less than UPDATED_ESTIMATED_DELIVERY
        defaultOrderShouldBeFound("estimatedDelivery.lessThan=" + UPDATED_ESTIMATED_DELIVERY);
    }

    @Test
    @Transactional
    void getAllOrdersByEstimatedDeliveryIsGreaterThanSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where estimatedDelivery is greater than DEFAULT_ESTIMATED_DELIVERY
        defaultOrderShouldNotBeFound("estimatedDelivery.greaterThan=" + DEFAULT_ESTIMATED_DELIVERY);

        // Get all the orderList where estimatedDelivery is greater than SMALLER_ESTIMATED_DELIVERY
        defaultOrderShouldBeFound("estimatedDelivery.greaterThan=" + SMALLER_ESTIMATED_DELIVERY);
    }

    @Test
    @Transactional
    void getAllOrdersByActualDeliveryIsEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where actualDelivery equals to DEFAULT_ACTUAL_DELIVERY
        defaultOrderShouldBeFound("actualDelivery.equals=" + DEFAULT_ACTUAL_DELIVERY);

        // Get all the orderList where actualDelivery equals to UPDATED_ACTUAL_DELIVERY
        defaultOrderShouldNotBeFound("actualDelivery.equals=" + UPDATED_ACTUAL_DELIVERY);
    }

    @Test
    @Transactional
    void getAllOrdersByActualDeliveryIsInShouldWork() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where actualDelivery in DEFAULT_ACTUAL_DELIVERY or UPDATED_ACTUAL_DELIVERY
        defaultOrderShouldBeFound("actualDelivery.in=" + DEFAULT_ACTUAL_DELIVERY + "," + UPDATED_ACTUAL_DELIVERY);

        // Get all the orderList where actualDelivery equals to UPDATED_ACTUAL_DELIVERY
        defaultOrderShouldNotBeFound("actualDelivery.in=" + UPDATED_ACTUAL_DELIVERY);
    }

    @Test
    @Transactional
    void getAllOrdersByActualDeliveryIsNullOrNotNull() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where actualDelivery is not null
        defaultOrderShouldBeFound("actualDelivery.specified=true");

        // Get all the orderList where actualDelivery is null
        defaultOrderShouldNotBeFound("actualDelivery.specified=false");
    }

    @Test
    @Transactional
    void getAllOrdersByActualDeliveryIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where actualDelivery is greater than or equal to DEFAULT_ACTUAL_DELIVERY
        defaultOrderShouldBeFound("actualDelivery.greaterThanOrEqual=" + DEFAULT_ACTUAL_DELIVERY);

        // Get all the orderList where actualDelivery is greater than or equal to UPDATED_ACTUAL_DELIVERY
        defaultOrderShouldNotBeFound("actualDelivery.greaterThanOrEqual=" + UPDATED_ACTUAL_DELIVERY);
    }

    @Test
    @Transactional
    void getAllOrdersByActualDeliveryIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where actualDelivery is less than or equal to DEFAULT_ACTUAL_DELIVERY
        defaultOrderShouldBeFound("actualDelivery.lessThanOrEqual=" + DEFAULT_ACTUAL_DELIVERY);

        // Get all the orderList where actualDelivery is less than or equal to SMALLER_ACTUAL_DELIVERY
        defaultOrderShouldNotBeFound("actualDelivery.lessThanOrEqual=" + SMALLER_ACTUAL_DELIVERY);
    }

    @Test
    @Transactional
    void getAllOrdersByActualDeliveryIsLessThanSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where actualDelivery is less than DEFAULT_ACTUAL_DELIVERY
        defaultOrderShouldNotBeFound("actualDelivery.lessThan=" + DEFAULT_ACTUAL_DELIVERY);

        // Get all the orderList where actualDelivery is less than UPDATED_ACTUAL_DELIVERY
        defaultOrderShouldBeFound("actualDelivery.lessThan=" + UPDATED_ACTUAL_DELIVERY);
    }

    @Test
    @Transactional
    void getAllOrdersByActualDeliveryIsGreaterThanSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where actualDelivery is greater than DEFAULT_ACTUAL_DELIVERY
        defaultOrderShouldNotBeFound("actualDelivery.greaterThan=" + DEFAULT_ACTUAL_DELIVERY);

        // Get all the orderList where actualDelivery is greater than SMALLER_ACTUAL_DELIVERY
        defaultOrderShouldBeFound("actualDelivery.greaterThan=" + SMALLER_ACTUAL_DELIVERY);
    }

    @Test
    @Transactional
    void getAllOrdersByCustomerTypeIsEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where customerType equals to DEFAULT_CUSTOMER_TYPE
        defaultOrderShouldBeFound("customerType.equals=" + DEFAULT_CUSTOMER_TYPE);

        // Get all the orderList where customerType equals to UPDATED_CUSTOMER_TYPE
        defaultOrderShouldNotBeFound("customerType.equals=" + UPDATED_CUSTOMER_TYPE);
    }

    @Test
    @Transactional
    void getAllOrdersByCustomerTypeIsInShouldWork() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where customerType in DEFAULT_CUSTOMER_TYPE or UPDATED_CUSTOMER_TYPE
        defaultOrderShouldBeFound("customerType.in=" + DEFAULT_CUSTOMER_TYPE + "," + UPDATED_CUSTOMER_TYPE);

        // Get all the orderList where customerType equals to UPDATED_CUSTOMER_TYPE
        defaultOrderShouldNotBeFound("customerType.in=" + UPDATED_CUSTOMER_TYPE);
    }

    @Test
    @Transactional
    void getAllOrdersByCustomerTypeIsNullOrNotNull() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where customerType is not null
        defaultOrderShouldBeFound("customerType.specified=true");

        // Get all the orderList where customerType is null
        defaultOrderShouldNotBeFound("customerType.specified=false");
    }

    @Test
    @Transactional
    void getAllOrdersByIsGiftIsEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where isGift equals to DEFAULT_IS_GIFT
        defaultOrderShouldBeFound("isGift.equals=" + DEFAULT_IS_GIFT);

        // Get all the orderList where isGift equals to UPDATED_IS_GIFT
        defaultOrderShouldNotBeFound("isGift.equals=" + UPDATED_IS_GIFT);
    }

    @Test
    @Transactional
    void getAllOrdersByIsGiftIsInShouldWork() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where isGift in DEFAULT_IS_GIFT or UPDATED_IS_GIFT
        defaultOrderShouldBeFound("isGift.in=" + DEFAULT_IS_GIFT + "," + UPDATED_IS_GIFT);

        // Get all the orderList where isGift equals to UPDATED_IS_GIFT
        defaultOrderShouldNotBeFound("isGift.in=" + UPDATED_IS_GIFT);
    }

    @Test
    @Transactional
    void getAllOrdersByIsGiftIsNullOrNotNull() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where isGift is not null
        defaultOrderShouldBeFound("isGift.specified=true");

        // Get all the orderList where isGift is null
        defaultOrderShouldNotBeFound("isGift.specified=false");
    }

    @Test
    @Transactional
    void getAllOrdersByGiftMessageIsEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where giftMessage equals to DEFAULT_GIFT_MESSAGE
        defaultOrderShouldBeFound("giftMessage.equals=" + DEFAULT_GIFT_MESSAGE);

        // Get all the orderList where giftMessage equals to UPDATED_GIFT_MESSAGE
        defaultOrderShouldNotBeFound("giftMessage.equals=" + UPDATED_GIFT_MESSAGE);
    }

    @Test
    @Transactional
    void getAllOrdersByGiftMessageIsInShouldWork() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where giftMessage in DEFAULT_GIFT_MESSAGE or UPDATED_GIFT_MESSAGE
        defaultOrderShouldBeFound("giftMessage.in=" + DEFAULT_GIFT_MESSAGE + "," + UPDATED_GIFT_MESSAGE);

        // Get all the orderList where giftMessage equals to UPDATED_GIFT_MESSAGE
        defaultOrderShouldNotBeFound("giftMessage.in=" + UPDATED_GIFT_MESSAGE);
    }

    @Test
    @Transactional
    void getAllOrdersByGiftMessageIsNullOrNotNull() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where giftMessage is not null
        defaultOrderShouldBeFound("giftMessage.specified=true");

        // Get all the orderList where giftMessage is null
        defaultOrderShouldNotBeFound("giftMessage.specified=false");
    }

    @Test
    @Transactional
    void getAllOrdersByGiftMessageContainsSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where giftMessage contains DEFAULT_GIFT_MESSAGE
        defaultOrderShouldBeFound("giftMessage.contains=" + DEFAULT_GIFT_MESSAGE);

        // Get all the orderList where giftMessage contains UPDATED_GIFT_MESSAGE
        defaultOrderShouldNotBeFound("giftMessage.contains=" + UPDATED_GIFT_MESSAGE);
    }

    @Test
    @Transactional
    void getAllOrdersByGiftMessageNotContainsSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where giftMessage does not contain DEFAULT_GIFT_MESSAGE
        defaultOrderShouldNotBeFound("giftMessage.doesNotContain=" + DEFAULT_GIFT_MESSAGE);

        // Get all the orderList where giftMessage does not contain UPDATED_GIFT_MESSAGE
        defaultOrderShouldBeFound("giftMessage.doesNotContain=" + UPDATED_GIFT_MESSAGE);
    }

    @Test
    @Transactional
    void getAllOrdersByCouponCodeIsEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where couponCode equals to DEFAULT_COUPON_CODE
        defaultOrderShouldBeFound("couponCode.equals=" + DEFAULT_COUPON_CODE);

        // Get all the orderList where couponCode equals to UPDATED_COUPON_CODE
        defaultOrderShouldNotBeFound("couponCode.equals=" + UPDATED_COUPON_CODE);
    }

    @Test
    @Transactional
    void getAllOrdersByCouponCodeIsInShouldWork() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where couponCode in DEFAULT_COUPON_CODE or UPDATED_COUPON_CODE
        defaultOrderShouldBeFound("couponCode.in=" + DEFAULT_COUPON_CODE + "," + UPDATED_COUPON_CODE);

        // Get all the orderList where couponCode equals to UPDATED_COUPON_CODE
        defaultOrderShouldNotBeFound("couponCode.in=" + UPDATED_COUPON_CODE);
    }

    @Test
    @Transactional
    void getAllOrdersByCouponCodeIsNullOrNotNull() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where couponCode is not null
        defaultOrderShouldBeFound("couponCode.specified=true");

        // Get all the orderList where couponCode is null
        defaultOrderShouldNotBeFound("couponCode.specified=false");
    }

    @Test
    @Transactional
    void getAllOrdersByCouponCodeContainsSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where couponCode contains DEFAULT_COUPON_CODE
        defaultOrderShouldBeFound("couponCode.contains=" + DEFAULT_COUPON_CODE);

        // Get all the orderList where couponCode contains UPDATED_COUPON_CODE
        defaultOrderShouldNotBeFound("couponCode.contains=" + UPDATED_COUPON_CODE);
    }

    @Test
    @Transactional
    void getAllOrdersByCouponCodeNotContainsSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where couponCode does not contain DEFAULT_COUPON_CODE
        defaultOrderShouldNotBeFound("couponCode.doesNotContain=" + DEFAULT_COUPON_CODE);

        // Get all the orderList where couponCode does not contain UPDATED_COUPON_CODE
        defaultOrderShouldBeFound("couponCode.doesNotContain=" + UPDATED_COUPON_CODE);
    }

    @Test
    @Transactional
    void getAllOrdersBySourceIsEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where source equals to DEFAULT_SOURCE
        defaultOrderShouldBeFound("source.equals=" + DEFAULT_SOURCE);

        // Get all the orderList where source equals to UPDATED_SOURCE
        defaultOrderShouldNotBeFound("source.equals=" + UPDATED_SOURCE);
    }

    @Test
    @Transactional
    void getAllOrdersBySourceIsInShouldWork() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where source in DEFAULT_SOURCE or UPDATED_SOURCE
        defaultOrderShouldBeFound("source.in=" + DEFAULT_SOURCE + "," + UPDATED_SOURCE);

        // Get all the orderList where source equals to UPDATED_SOURCE
        defaultOrderShouldNotBeFound("source.in=" + UPDATED_SOURCE);
    }

    @Test
    @Transactional
    void getAllOrdersBySourceIsNullOrNotNull() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where source is not null
        defaultOrderShouldBeFound("source.specified=true");

        // Get all the orderList where source is null
        defaultOrderShouldNotBeFound("source.specified=false");
    }

    @Test
    @Transactional
    void getAllOrdersByDeviceTypeIsEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where deviceType equals to DEFAULT_DEVICE_TYPE
        defaultOrderShouldBeFound("deviceType.equals=" + DEFAULT_DEVICE_TYPE);

        // Get all the orderList where deviceType equals to UPDATED_DEVICE_TYPE
        defaultOrderShouldNotBeFound("deviceType.equals=" + UPDATED_DEVICE_TYPE);
    }

    @Test
    @Transactional
    void getAllOrdersByDeviceTypeIsInShouldWork() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where deviceType in DEFAULT_DEVICE_TYPE or UPDATED_DEVICE_TYPE
        defaultOrderShouldBeFound("deviceType.in=" + DEFAULT_DEVICE_TYPE + "," + UPDATED_DEVICE_TYPE);

        // Get all the orderList where deviceType equals to UPDATED_DEVICE_TYPE
        defaultOrderShouldNotBeFound("deviceType.in=" + UPDATED_DEVICE_TYPE);
    }

    @Test
    @Transactional
    void getAllOrdersByDeviceTypeIsNullOrNotNull() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where deviceType is not null
        defaultOrderShouldBeFound("deviceType.specified=true");

        // Get all the orderList where deviceType is null
        defaultOrderShouldNotBeFound("deviceType.specified=false");
    }

    @Test
    @Transactional
    void getAllOrdersByIpAddressIsEqualToSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where ipAddress equals to DEFAULT_IP_ADDRESS
        defaultOrderShouldBeFound("ipAddress.equals=" + DEFAULT_IP_ADDRESS);

        // Get all the orderList where ipAddress equals to UPDATED_IP_ADDRESS
        defaultOrderShouldNotBeFound("ipAddress.equals=" + UPDATED_IP_ADDRESS);
    }

    @Test
    @Transactional
    void getAllOrdersByIpAddressIsInShouldWork() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where ipAddress in DEFAULT_IP_ADDRESS or UPDATED_IP_ADDRESS
        defaultOrderShouldBeFound("ipAddress.in=" + DEFAULT_IP_ADDRESS + "," + UPDATED_IP_ADDRESS);

        // Get all the orderList where ipAddress equals to UPDATED_IP_ADDRESS
        defaultOrderShouldNotBeFound("ipAddress.in=" + UPDATED_IP_ADDRESS);
    }

    @Test
    @Transactional
    void getAllOrdersByIpAddressIsNullOrNotNull() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where ipAddress is not null
        defaultOrderShouldBeFound("ipAddress.specified=true");

        // Get all the orderList where ipAddress is null
        defaultOrderShouldNotBeFound("ipAddress.specified=false");
    }

    @Test
    @Transactional
    void getAllOrdersByIpAddressContainsSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where ipAddress contains DEFAULT_IP_ADDRESS
        defaultOrderShouldBeFound("ipAddress.contains=" + DEFAULT_IP_ADDRESS);

        // Get all the orderList where ipAddress contains UPDATED_IP_ADDRESS
        defaultOrderShouldNotBeFound("ipAddress.contains=" + UPDATED_IP_ADDRESS);
    }

    @Test
    @Transactional
    void getAllOrdersByIpAddressNotContainsSomething() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        // Get all the orderList where ipAddress does not contain DEFAULT_IP_ADDRESS
        defaultOrderShouldNotBeFound("ipAddress.doesNotContain=" + DEFAULT_IP_ADDRESS);

        // Get all the orderList where ipAddress does not contain UPDATED_IP_ADDRESS
        defaultOrderShouldBeFound("ipAddress.doesNotContain=" + UPDATED_IP_ADDRESS);
    }

    @Test
    @Transactional
    void getAllOrdersByItemsIsEqualToSomething() throws Exception {
        OrderItem items;
        if (TestUtil.findAll(em, OrderItem.class).isEmpty()) {
            orderRepository.saveAndFlush(order);
            items = OrderItemResourceIT.createEntity(em);
        } else {
            items = TestUtil.findAll(em, OrderItem.class).get(0);
        }
        em.persist(items);
        em.flush();
        order.addItems(items);
        orderRepository.saveAndFlush(order);
        Long itemsId = items.getId();

        // Get all the orderList where items equals to itemsId
        defaultOrderShouldBeFound("itemsId.equals=" + itemsId);

        // Get all the orderList where items equals to (itemsId + 1)
        defaultOrderShouldNotBeFound("itemsId.equals=" + (itemsId + 1));
    }

    @Test
    @Transactional
    void getAllOrdersByAddressesIsEqualToSomething() throws Exception {
        OrderAddress addresses;
        if (TestUtil.findAll(em, OrderAddress.class).isEmpty()) {
            orderRepository.saveAndFlush(order);
            addresses = OrderAddressResourceIT.createEntity(em);
        } else {
            addresses = TestUtil.findAll(em, OrderAddress.class).get(0);
        }
        em.persist(addresses);
        em.flush();
        order.addAddresses(addresses);
        orderRepository.saveAndFlush(order);
        Long addressesId = addresses.getId();

        // Get all the orderList where addresses equals to addressesId
        defaultOrderShouldBeFound("addressesId.equals=" + addressesId);

        // Get all the orderList where addresses equals to (addressesId + 1)
        defaultOrderShouldNotBeFound("addressesId.equals=" + (addressesId + 1));
    }

    @Test
    @Transactional
    void getAllOrdersByPaymentsIsEqualToSomething() throws Exception {
        Payment payments;
        if (TestUtil.findAll(em, Payment.class).isEmpty()) {
            orderRepository.saveAndFlush(order);
            payments = PaymentResourceIT.createEntity(em);
        } else {
            payments = TestUtil.findAll(em, Payment.class).get(0);
        }
        em.persist(payments);
        em.flush();
        order.addPayments(payments);
        orderRepository.saveAndFlush(order);
        Long paymentsId = payments.getId();

        // Get all the orderList where payments equals to paymentsId
        defaultOrderShouldBeFound("paymentsId.equals=" + paymentsId);

        // Get all the orderList where payments equals to (paymentsId + 1)
        defaultOrderShouldNotBeFound("paymentsId.equals=" + (paymentsId + 1));
    }

    @Test
    @Transactional
    void getAllOrdersByReturnOrdersIsEqualToSomething() throws Exception {
        ReturnOrder returnOrders;
        if (TestUtil.findAll(em, ReturnOrder.class).isEmpty()) {
            orderRepository.saveAndFlush(order);
            returnOrders = ReturnOrderResourceIT.createEntity(em);
        } else {
            returnOrders = TestUtil.findAll(em, ReturnOrder.class).get(0);
        }
        em.persist(returnOrders);
        em.flush();
        order.addReturnOrders(returnOrders);
        orderRepository.saveAndFlush(order);
        Long returnOrdersId = returnOrders.getId();

        // Get all the orderList where returnOrders equals to returnOrdersId
        defaultOrderShouldBeFound("returnOrdersId.equals=" + returnOrdersId);

        // Get all the orderList where returnOrders equals to (returnOrdersId + 1)
        defaultOrderShouldNotBeFound("returnOrdersId.equals=" + (returnOrdersId + 1));
    }

    @Test
    @Transactional
    void getAllOrdersByAdjustmentsIsEqualToSomething() throws Exception {
        OrderAdjustment adjustments;
        if (TestUtil.findAll(em, OrderAdjustment.class).isEmpty()) {
            orderRepository.saveAndFlush(order);
            adjustments = OrderAdjustmentResourceIT.createEntity(em);
        } else {
            adjustments = TestUtil.findAll(em, OrderAdjustment.class).get(0);
        }
        em.persist(adjustments);
        em.flush();
        order.addAdjustments(adjustments);
        orderRepository.saveAndFlush(order);
        Long adjustmentsId = adjustments.getId();

        // Get all the orderList where adjustments equals to adjustmentsId
        defaultOrderShouldBeFound("adjustmentsId.equals=" + adjustmentsId);

        // Get all the orderList where adjustments equals to (adjustmentsId + 1)
        defaultOrderShouldNotBeFound("adjustmentsId.equals=" + (adjustmentsId + 1));
    }

    @Test
    @Transactional
    void getAllOrdersByOrderHistoryIsEqualToSomething() throws Exception {
        OrderHistory orderHistory;
        if (TestUtil.findAll(em, OrderHistory.class).isEmpty()) {
            orderRepository.saveAndFlush(order);
            orderHistory = OrderHistoryResourceIT.createEntity(em);
        } else {
            orderHistory = TestUtil.findAll(em, OrderHistory.class).get(0);
        }
        em.persist(orderHistory);
        em.flush();
        order.addOrderHistory(orderHistory);
        orderRepository.saveAndFlush(order);
        Long orderHistoryId = orderHistory.getId();

        // Get all the orderList where orderHistory equals to orderHistoryId
        defaultOrderShouldBeFound("orderHistoryId.equals=" + orderHistoryId);

        // Get all the orderList where orderHistory equals to (orderHistoryId + 1)
        defaultOrderShouldNotBeFound("orderHistoryId.equals=" + (orderHistoryId + 1));
    }

    @Test
    @Transactional
    void getAllOrdersByShipmentsIsEqualToSomething() throws Exception {
        Shipment shipments;
        if (TestUtil.findAll(em, Shipment.class).isEmpty()) {
            orderRepository.saveAndFlush(order);
            shipments = ShipmentResourceIT.createEntity(em);
        } else {
            shipments = TestUtil.findAll(em, Shipment.class).get(0);
        }
        em.persist(shipments);
        em.flush();
        order.addShipments(shipments);
        orderRepository.saveAndFlush(order);
        Long shipmentsId = shipments.getId();

        // Get all the orderList where shipments equals to shipmentsId
        defaultOrderShouldBeFound("shipmentsId.equals=" + shipmentsId);

        // Get all the orderList where shipments equals to (shipmentsId + 1)
        defaultOrderShouldNotBeFound("shipmentsId.equals=" + (shipmentsId + 1));
    }

    @Test
    @Transactional
    void getAllOrdersByDeliveryAttemptsIsEqualToSomething() throws Exception {
        DeliveryAttempt deliveryAttempts;
        if (TestUtil.findAll(em, DeliveryAttempt.class).isEmpty()) {
            orderRepository.saveAndFlush(order);
            deliveryAttempts = DeliveryAttemptResourceIT.createEntity(em);
        } else {
            deliveryAttempts = TestUtil.findAll(em, DeliveryAttempt.class).get(0);
        }
        em.persist(deliveryAttempts);
        em.flush();
        order.addDeliveryAttempts(deliveryAttempts);
        orderRepository.saveAndFlush(order);
        Long deliveryAttemptsId = deliveryAttempts.getId();

        // Get all the orderList where deliveryAttempts equals to deliveryAttemptsId
        defaultOrderShouldBeFound("deliveryAttemptsId.equals=" + deliveryAttemptsId);

        // Get all the orderList where deliveryAttempts equals to (deliveryAttemptsId + 1)
        defaultOrderShouldNotBeFound("deliveryAttemptsId.equals=" + (deliveryAttemptsId + 1));
    }

    @Test
    @Transactional
    void getAllOrdersBySupportTicketsIsEqualToSomething() throws Exception {
        SupportTicket supportTickets;
        if (TestUtil.findAll(em, SupportTicket.class).isEmpty()) {
            orderRepository.saveAndFlush(order);
            supportTickets = SupportTicketResourceIT.createEntity(em);
        } else {
            supportTickets = TestUtil.findAll(em, SupportTicket.class).get(0);
        }
        em.persist(supportTickets);
        em.flush();
        order.addSupportTickets(supportTickets);
        orderRepository.saveAndFlush(order);
        Long supportTicketsId = supportTickets.getId();

        // Get all the orderList where supportTickets equals to supportTicketsId
        defaultOrderShouldBeFound("supportTicketsId.equals=" + supportTicketsId);

        // Get all the orderList where supportTickets equals to (supportTicketsId + 1)
        defaultOrderShouldNotBeFound("supportTicketsId.equals=" + (supportTicketsId + 1));
    }

    @Test
    @Transactional
    void getAllOrdersByCustomerIsEqualToSomething() throws Exception {
        UserProfile customer;
        if (TestUtil.findAll(em, UserProfile.class).isEmpty()) {
            orderRepository.saveAndFlush(order);
            customer = UserProfileResourceIT.createEntity(em);
        } else {
            customer = TestUtil.findAll(em, UserProfile.class).get(0);
        }
        em.persist(customer);
        em.flush();
        order.setCustomer(customer);
        orderRepository.saveAndFlush(order);
        Long customerId = customer.getId();

        // Get all the orderList where customer equals to customerId
        defaultOrderShouldBeFound("customerId.equals=" + customerId);

        // Get all the orderList where customer equals to (customerId + 1)
        defaultOrderShouldNotBeFound("customerId.equals=" + (customerId + 1));
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultOrderShouldBeFound(String filter) throws Exception {
        restOrderMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(order.getId().intValue())))
            .andExpect(jsonPath("$.[*].orderNumber").value(hasItem(DEFAULT_ORDER_NUMBER)))
            .andExpect(jsonPath("$.[*].orderDate").value(hasItem(DEFAULT_ORDER_DATE.toString())))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].totalAmount").value(hasItem(sameNumber(DEFAULT_TOTAL_AMOUNT))))
            .andExpect(jsonPath("$.[*].discountAmount").value(hasItem(sameNumber(DEFAULT_DISCOUNT_AMOUNT))))
            .andExpect(jsonPath("$.[*].taxAmount").value(hasItem(sameNumber(DEFAULT_TAX_AMOUNT))))
            .andExpect(jsonPath("$.[*].shippingAmount").value(hasItem(sameNumber(DEFAULT_SHIPPING_AMOUNT))))
            .andExpect(jsonPath("$.[*].finalAmount").value(hasItem(sameNumber(DEFAULT_FINAL_AMOUNT))))
            .andExpect(jsonPath("$.[*].currency").value(hasItem(DEFAULT_CURRENCY)))
            .andExpect(jsonPath("$.[*].paymentStatus").value(hasItem(DEFAULT_PAYMENT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].shippingMethod").value(hasItem(DEFAULT_SHIPPING_METHOD)))
            .andExpect(jsonPath("$.[*].trackingNumber").value(hasItem(DEFAULT_TRACKING_NUMBER)))
            .andExpect(jsonPath("$.[*].estimatedDelivery").value(hasItem(DEFAULT_ESTIMATED_DELIVERY.toString())))
            .andExpect(jsonPath("$.[*].actualDelivery").value(hasItem(DEFAULT_ACTUAL_DELIVERY.toString())))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES.toString())))
            .andExpect(jsonPath("$.[*].customerType").value(hasItem(DEFAULT_CUSTOMER_TYPE.toString())))
            .andExpect(jsonPath("$.[*].isGift").value(hasItem(DEFAULT_IS_GIFT.booleanValue())))
            .andExpect(jsonPath("$.[*].giftMessage").value(hasItem(DEFAULT_GIFT_MESSAGE)))
            .andExpect(jsonPath("$.[*].couponCode").value(hasItem(DEFAULT_COUPON_CODE)))
            .andExpect(jsonPath("$.[*].source").value(hasItem(DEFAULT_SOURCE.toString())))
            .andExpect(jsonPath("$.[*].deviceType").value(hasItem(DEFAULT_DEVICE_TYPE.toString())))
            .andExpect(jsonPath("$.[*].ipAddress").value(hasItem(DEFAULT_IP_ADDRESS)));

        // Check, that the count call also returns 1
        restOrderMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultOrderShouldNotBeFound(String filter) throws Exception {
        restOrderMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restOrderMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingOrder() throws Exception {
        // Get the order
        restOrderMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingOrder() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        int databaseSizeBeforeUpdate = orderRepository.findAll().size();
        orderSearchRepository.save(order);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderSearchRepository.findAll());

        // Update the order
        Order updatedOrder = orderRepository.findById(order.getId()).get();
        // Disconnect from session so that the updates on updatedOrder are not directly saved in db
        em.detach(updatedOrder);
        updatedOrder
            .orderNumber(UPDATED_ORDER_NUMBER)
            .orderDate(UPDATED_ORDER_DATE)
            .status(UPDATED_STATUS)
            .totalAmount(UPDATED_TOTAL_AMOUNT)
            .discountAmount(UPDATED_DISCOUNT_AMOUNT)
            .taxAmount(UPDATED_TAX_AMOUNT)
            .shippingAmount(UPDATED_SHIPPING_AMOUNT)
            .finalAmount(UPDATED_FINAL_AMOUNT)
            .currency(UPDATED_CURRENCY)
            .paymentStatus(UPDATED_PAYMENT_STATUS)
            .shippingMethod(UPDATED_SHIPPING_METHOD)
            .trackingNumber(UPDATED_TRACKING_NUMBER)
            .estimatedDelivery(UPDATED_ESTIMATED_DELIVERY)
            .actualDelivery(UPDATED_ACTUAL_DELIVERY)
            .notes(UPDATED_NOTES)
            .customerType(UPDATED_CUSTOMER_TYPE)
            .isGift(UPDATED_IS_GIFT)
            .giftMessage(UPDATED_GIFT_MESSAGE)
            .couponCode(UPDATED_COUPON_CODE)
            .source(UPDATED_SOURCE)
            .deviceType(UPDATED_DEVICE_TYPE)
            .ipAddress(UPDATED_IP_ADDRESS);
        OrderDTO orderDTO = orderMapper.toDto(updatedOrder);

        restOrderMockMvc
            .perform(
                put(ENTITY_API_URL_ID, orderDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(orderDTO))
            )
            .andExpect(status().isOk());

        // Validate the Order in the database
        List<Order> orderList = orderRepository.findAll();
        assertThat(orderList).hasSize(databaseSizeBeforeUpdate);
        Order testOrder = orderList.get(orderList.size() - 1);
        assertThat(testOrder.getOrderNumber()).isEqualTo(UPDATED_ORDER_NUMBER);
        assertThat(testOrder.getOrderDate()).isEqualTo(UPDATED_ORDER_DATE);
        assertThat(testOrder.getStatus()).isEqualTo(UPDATED_STATUS);
        assertThat(testOrder.getTotalAmount()).isEqualByComparingTo(UPDATED_TOTAL_AMOUNT);
        assertThat(testOrder.getDiscountAmount()).isEqualByComparingTo(UPDATED_DISCOUNT_AMOUNT);
        assertThat(testOrder.getTaxAmount()).isEqualByComparingTo(UPDATED_TAX_AMOUNT);
        assertThat(testOrder.getShippingAmount()).isEqualByComparingTo(UPDATED_SHIPPING_AMOUNT);
        assertThat(testOrder.getFinalAmount()).isEqualByComparingTo(UPDATED_FINAL_AMOUNT);
        assertThat(testOrder.getCurrency()).isEqualTo(UPDATED_CURRENCY);
        assertThat(testOrder.getPaymentStatus()).isEqualTo(UPDATED_PAYMENT_STATUS);
        assertThat(testOrder.getShippingMethod()).isEqualTo(UPDATED_SHIPPING_METHOD);
        assertThat(testOrder.getTrackingNumber()).isEqualTo(UPDATED_TRACKING_NUMBER);
        assertThat(testOrder.getEstimatedDelivery()).isEqualTo(UPDATED_ESTIMATED_DELIVERY);
        assertThat(testOrder.getActualDelivery()).isEqualTo(UPDATED_ACTUAL_DELIVERY);
        assertThat(testOrder.getNotes()).isEqualTo(UPDATED_NOTES);
        assertThat(testOrder.getCustomerType()).isEqualTo(UPDATED_CUSTOMER_TYPE);
        assertThat(testOrder.getIsGift()).isEqualTo(UPDATED_IS_GIFT);
        assertThat(testOrder.getGiftMessage()).isEqualTo(UPDATED_GIFT_MESSAGE);
        assertThat(testOrder.getCouponCode()).isEqualTo(UPDATED_COUPON_CODE);
        assertThat(testOrder.getSource()).isEqualTo(UPDATED_SOURCE);
        assertThat(testOrder.getDeviceType()).isEqualTo(UPDATED_DEVICE_TYPE);
        assertThat(testOrder.getIpAddress()).isEqualTo(UPDATED_IP_ADDRESS);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<Order> orderSearchList = IterableUtils.toList(orderSearchRepository.findAll());
                Order testOrderSearch = orderSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testOrderSearch.getOrderNumber()).isEqualTo(UPDATED_ORDER_NUMBER);
                assertThat(testOrderSearch.getOrderDate()).isEqualTo(UPDATED_ORDER_DATE);
                assertThat(testOrderSearch.getStatus()).isEqualTo(UPDATED_STATUS);
                assertThat(testOrderSearch.getTotalAmount()).isEqualByComparingTo(UPDATED_TOTAL_AMOUNT);
                assertThat(testOrderSearch.getDiscountAmount()).isEqualByComparingTo(UPDATED_DISCOUNT_AMOUNT);
                assertThat(testOrderSearch.getTaxAmount()).isEqualByComparingTo(UPDATED_TAX_AMOUNT);
                assertThat(testOrderSearch.getShippingAmount()).isEqualByComparingTo(UPDATED_SHIPPING_AMOUNT);
                assertThat(testOrderSearch.getFinalAmount()).isEqualByComparingTo(UPDATED_FINAL_AMOUNT);
                assertThat(testOrderSearch.getCurrency()).isEqualTo(UPDATED_CURRENCY);
                assertThat(testOrderSearch.getPaymentStatus()).isEqualTo(UPDATED_PAYMENT_STATUS);
                assertThat(testOrderSearch.getShippingMethod()).isEqualTo(UPDATED_SHIPPING_METHOD);
                assertThat(testOrderSearch.getTrackingNumber()).isEqualTo(UPDATED_TRACKING_NUMBER);
                assertThat(testOrderSearch.getEstimatedDelivery()).isEqualTo(UPDATED_ESTIMATED_DELIVERY);
                assertThat(testOrderSearch.getActualDelivery()).isEqualTo(UPDATED_ACTUAL_DELIVERY);
                assertThat(testOrderSearch.getNotes()).isEqualTo(UPDATED_NOTES);
                assertThat(testOrderSearch.getCustomerType()).isEqualTo(UPDATED_CUSTOMER_TYPE);
                assertThat(testOrderSearch.getIsGift()).isEqualTo(UPDATED_IS_GIFT);
                assertThat(testOrderSearch.getGiftMessage()).isEqualTo(UPDATED_GIFT_MESSAGE);
                assertThat(testOrderSearch.getCouponCode()).isEqualTo(UPDATED_COUPON_CODE);
                assertThat(testOrderSearch.getSource()).isEqualTo(UPDATED_SOURCE);
                assertThat(testOrderSearch.getDeviceType()).isEqualTo(UPDATED_DEVICE_TYPE);
                assertThat(testOrderSearch.getIpAddress()).isEqualTo(UPDATED_IP_ADDRESS);
            });
    }

    @Test
    @Transactional
    void putNonExistingOrder() throws Exception {
        int databaseSizeBeforeUpdate = orderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderSearchRepository.findAll());
        order.setId(count.incrementAndGet());

        // Create the Order
        OrderDTO orderDTO = orderMapper.toDto(order);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restOrderMockMvc
            .perform(
                put(ENTITY_API_URL_ID, orderDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(orderDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Order in the database
        List<Order> orderList = orderRepository.findAll();
        assertThat(orderList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchOrder() throws Exception {
        int databaseSizeBeforeUpdate = orderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderSearchRepository.findAll());
        order.setId(count.incrementAndGet());

        // Create the Order
        OrderDTO orderDTO = orderMapper.toDto(order);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOrderMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(orderDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Order in the database
        List<Order> orderList = orderRepository.findAll();
        assertThat(orderList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamOrder() throws Exception {
        int databaseSizeBeforeUpdate = orderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderSearchRepository.findAll());
        order.setId(count.incrementAndGet());

        // Create the Order
        OrderDTO orderDTO = orderMapper.toDto(order);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOrderMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(orderDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Order in the database
        List<Order> orderList = orderRepository.findAll();
        assertThat(orderList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateOrderWithPatch() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        int databaseSizeBeforeUpdate = orderRepository.findAll().size();

        // Update the order using partial update
        Order partialUpdatedOrder = new Order();
        partialUpdatedOrder.setId(order.getId());

        partialUpdatedOrder
            .orderNumber(UPDATED_ORDER_NUMBER)
            .status(UPDATED_STATUS)
            .totalAmount(UPDATED_TOTAL_AMOUNT)
            .discountAmount(UPDATED_DISCOUNT_AMOUNT)
            .taxAmount(UPDATED_TAX_AMOUNT)
            .shippingAmount(UPDATED_SHIPPING_AMOUNT)
            .finalAmount(UPDATED_FINAL_AMOUNT)
            .currency(UPDATED_CURRENCY)
            .paymentStatus(UPDATED_PAYMENT_STATUS)
            .trackingNumber(UPDATED_TRACKING_NUMBER)
            .actualDelivery(UPDATED_ACTUAL_DELIVERY)
            .couponCode(UPDATED_COUPON_CODE)
            .source(UPDATED_SOURCE);

        restOrderMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedOrder.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedOrder))
            )
            .andExpect(status().isOk());

        // Validate the Order in the database
        List<Order> orderList = orderRepository.findAll();
        assertThat(orderList).hasSize(databaseSizeBeforeUpdate);
        Order testOrder = orderList.get(orderList.size() - 1);
        assertThat(testOrder.getOrderNumber()).isEqualTo(UPDATED_ORDER_NUMBER);
        assertThat(testOrder.getOrderDate()).isEqualTo(DEFAULT_ORDER_DATE);
        assertThat(testOrder.getStatus()).isEqualTo(UPDATED_STATUS);
        assertThat(testOrder.getTotalAmount()).isEqualByComparingTo(UPDATED_TOTAL_AMOUNT);
        assertThat(testOrder.getDiscountAmount()).isEqualByComparingTo(UPDATED_DISCOUNT_AMOUNT);
        assertThat(testOrder.getTaxAmount()).isEqualByComparingTo(UPDATED_TAX_AMOUNT);
        assertThat(testOrder.getShippingAmount()).isEqualByComparingTo(UPDATED_SHIPPING_AMOUNT);
        assertThat(testOrder.getFinalAmount()).isEqualByComparingTo(UPDATED_FINAL_AMOUNT);
        assertThat(testOrder.getCurrency()).isEqualTo(UPDATED_CURRENCY);
        assertThat(testOrder.getPaymentStatus()).isEqualTo(UPDATED_PAYMENT_STATUS);
        assertThat(testOrder.getShippingMethod()).isEqualTo(DEFAULT_SHIPPING_METHOD);
        assertThat(testOrder.getTrackingNumber()).isEqualTo(UPDATED_TRACKING_NUMBER);
        assertThat(testOrder.getEstimatedDelivery()).isEqualTo(DEFAULT_ESTIMATED_DELIVERY);
        assertThat(testOrder.getActualDelivery()).isEqualTo(UPDATED_ACTUAL_DELIVERY);
        assertThat(testOrder.getNotes()).isEqualTo(DEFAULT_NOTES);
        assertThat(testOrder.getCustomerType()).isEqualTo(DEFAULT_CUSTOMER_TYPE);
        assertThat(testOrder.getIsGift()).isEqualTo(DEFAULT_IS_GIFT);
        assertThat(testOrder.getGiftMessage()).isEqualTo(DEFAULT_GIFT_MESSAGE);
        assertThat(testOrder.getCouponCode()).isEqualTo(UPDATED_COUPON_CODE);
        assertThat(testOrder.getSource()).isEqualTo(UPDATED_SOURCE);
        assertThat(testOrder.getDeviceType()).isEqualTo(DEFAULT_DEVICE_TYPE);
        assertThat(testOrder.getIpAddress()).isEqualTo(DEFAULT_IP_ADDRESS);
    }

    @Test
    @Transactional
    void fullUpdateOrderWithPatch() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);

        int databaseSizeBeforeUpdate = orderRepository.findAll().size();

        // Update the order using partial update
        Order partialUpdatedOrder = new Order();
        partialUpdatedOrder.setId(order.getId());

        partialUpdatedOrder
            .orderNumber(UPDATED_ORDER_NUMBER)
            .orderDate(UPDATED_ORDER_DATE)
            .status(UPDATED_STATUS)
            .totalAmount(UPDATED_TOTAL_AMOUNT)
            .discountAmount(UPDATED_DISCOUNT_AMOUNT)
            .taxAmount(UPDATED_TAX_AMOUNT)
            .shippingAmount(UPDATED_SHIPPING_AMOUNT)
            .finalAmount(UPDATED_FINAL_AMOUNT)
            .currency(UPDATED_CURRENCY)
            .paymentStatus(UPDATED_PAYMENT_STATUS)
            .shippingMethod(UPDATED_SHIPPING_METHOD)
            .trackingNumber(UPDATED_TRACKING_NUMBER)
            .estimatedDelivery(UPDATED_ESTIMATED_DELIVERY)
            .actualDelivery(UPDATED_ACTUAL_DELIVERY)
            .notes(UPDATED_NOTES)
            .customerType(UPDATED_CUSTOMER_TYPE)
            .isGift(UPDATED_IS_GIFT)
            .giftMessage(UPDATED_GIFT_MESSAGE)
            .couponCode(UPDATED_COUPON_CODE)
            .source(UPDATED_SOURCE)
            .deviceType(UPDATED_DEVICE_TYPE)
            .ipAddress(UPDATED_IP_ADDRESS);

        restOrderMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedOrder.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedOrder))
            )
            .andExpect(status().isOk());

        // Validate the Order in the database
        List<Order> orderList = orderRepository.findAll();
        assertThat(orderList).hasSize(databaseSizeBeforeUpdate);
        Order testOrder = orderList.get(orderList.size() - 1);
        assertThat(testOrder.getOrderNumber()).isEqualTo(UPDATED_ORDER_NUMBER);
        assertThat(testOrder.getOrderDate()).isEqualTo(UPDATED_ORDER_DATE);
        assertThat(testOrder.getStatus()).isEqualTo(UPDATED_STATUS);
        assertThat(testOrder.getTotalAmount()).isEqualByComparingTo(UPDATED_TOTAL_AMOUNT);
        assertThat(testOrder.getDiscountAmount()).isEqualByComparingTo(UPDATED_DISCOUNT_AMOUNT);
        assertThat(testOrder.getTaxAmount()).isEqualByComparingTo(UPDATED_TAX_AMOUNT);
        assertThat(testOrder.getShippingAmount()).isEqualByComparingTo(UPDATED_SHIPPING_AMOUNT);
        assertThat(testOrder.getFinalAmount()).isEqualByComparingTo(UPDATED_FINAL_AMOUNT);
        assertThat(testOrder.getCurrency()).isEqualTo(UPDATED_CURRENCY);
        assertThat(testOrder.getPaymentStatus()).isEqualTo(UPDATED_PAYMENT_STATUS);
        assertThat(testOrder.getShippingMethod()).isEqualTo(UPDATED_SHIPPING_METHOD);
        assertThat(testOrder.getTrackingNumber()).isEqualTo(UPDATED_TRACKING_NUMBER);
        assertThat(testOrder.getEstimatedDelivery()).isEqualTo(UPDATED_ESTIMATED_DELIVERY);
        assertThat(testOrder.getActualDelivery()).isEqualTo(UPDATED_ACTUAL_DELIVERY);
        assertThat(testOrder.getNotes()).isEqualTo(UPDATED_NOTES);
        assertThat(testOrder.getCustomerType()).isEqualTo(UPDATED_CUSTOMER_TYPE);
        assertThat(testOrder.getIsGift()).isEqualTo(UPDATED_IS_GIFT);
        assertThat(testOrder.getGiftMessage()).isEqualTo(UPDATED_GIFT_MESSAGE);
        assertThat(testOrder.getCouponCode()).isEqualTo(UPDATED_COUPON_CODE);
        assertThat(testOrder.getSource()).isEqualTo(UPDATED_SOURCE);
        assertThat(testOrder.getDeviceType()).isEqualTo(UPDATED_DEVICE_TYPE);
        assertThat(testOrder.getIpAddress()).isEqualTo(UPDATED_IP_ADDRESS);
    }

    @Test
    @Transactional
    void patchNonExistingOrder() throws Exception {
        int databaseSizeBeforeUpdate = orderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderSearchRepository.findAll());
        order.setId(count.incrementAndGet());

        // Create the Order
        OrderDTO orderDTO = orderMapper.toDto(order);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restOrderMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, orderDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(orderDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Order in the database
        List<Order> orderList = orderRepository.findAll();
        assertThat(orderList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchOrder() throws Exception {
        int databaseSizeBeforeUpdate = orderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderSearchRepository.findAll());
        order.setId(count.incrementAndGet());

        // Create the Order
        OrderDTO orderDTO = orderMapper.toDto(order);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOrderMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(orderDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Order in the database
        List<Order> orderList = orderRepository.findAll();
        assertThat(orderList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamOrder() throws Exception {
        int databaseSizeBeforeUpdate = orderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderSearchRepository.findAll());
        order.setId(count.incrementAndGet());

        // Create the Order
        OrderDTO orderDTO = orderMapper.toDto(order);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOrderMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(TestUtil.convertObjectToJsonBytes(orderDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Order in the database
        List<Order> orderList = orderRepository.findAll();
        assertThat(orderList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteOrder() throws Exception {
        // Initialize the database
        orderRepository.saveAndFlush(order);
        orderRepository.save(order);
        orderSearchRepository.save(order);

        int databaseSizeBeforeDelete = orderRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(orderSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the order
        restOrderMockMvc
            .perform(delete(ENTITY_API_URL_ID, order.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<Order> orderList = orderRepository.findAll();
        assertThat(orderList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(orderSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchOrder() throws Exception {
        // Initialize the database
        order = orderRepository.saveAndFlush(order);
        orderSearchRepository.save(order);

        // Search the order
        restOrderMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + order.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(order.getId().intValue())))
            .andExpect(jsonPath("$.[*].orderNumber").value(hasItem(DEFAULT_ORDER_NUMBER)))
            .andExpect(jsonPath("$.[*].orderDate").value(hasItem(DEFAULT_ORDER_DATE.toString())))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].totalAmount").value(hasItem(sameNumber(DEFAULT_TOTAL_AMOUNT))))
            .andExpect(jsonPath("$.[*].discountAmount").value(hasItem(sameNumber(DEFAULT_DISCOUNT_AMOUNT))))
            .andExpect(jsonPath("$.[*].taxAmount").value(hasItem(sameNumber(DEFAULT_TAX_AMOUNT))))
            .andExpect(jsonPath("$.[*].shippingAmount").value(hasItem(sameNumber(DEFAULT_SHIPPING_AMOUNT))))
            .andExpect(jsonPath("$.[*].finalAmount").value(hasItem(sameNumber(DEFAULT_FINAL_AMOUNT))))
            .andExpect(jsonPath("$.[*].currency").value(hasItem(DEFAULT_CURRENCY)))
            .andExpect(jsonPath("$.[*].paymentStatus").value(hasItem(DEFAULT_PAYMENT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].shippingMethod").value(hasItem(DEFAULT_SHIPPING_METHOD)))
            .andExpect(jsonPath("$.[*].trackingNumber").value(hasItem(DEFAULT_TRACKING_NUMBER)))
            .andExpect(jsonPath("$.[*].estimatedDelivery").value(hasItem(DEFAULT_ESTIMATED_DELIVERY.toString())))
            .andExpect(jsonPath("$.[*].actualDelivery").value(hasItem(DEFAULT_ACTUAL_DELIVERY.toString())))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES.toString())))
            .andExpect(jsonPath("$.[*].customerType").value(hasItem(DEFAULT_CUSTOMER_TYPE.toString())))
            .andExpect(jsonPath("$.[*].isGift").value(hasItem(DEFAULT_IS_GIFT.booleanValue())))
            .andExpect(jsonPath("$.[*].giftMessage").value(hasItem(DEFAULT_GIFT_MESSAGE)))
            .andExpect(jsonPath("$.[*].couponCode").value(hasItem(DEFAULT_COUPON_CODE)))
            .andExpect(jsonPath("$.[*].source").value(hasItem(DEFAULT_SOURCE.toString())))
            .andExpect(jsonPath("$.[*].deviceType").value(hasItem(DEFAULT_DEVICE_TYPE.toString())))
            .andExpect(jsonPath("$.[*].ipAddress").value(hasItem(DEFAULT_IP_ADDRESS)));
    }
}
