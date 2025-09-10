package com.ecom.web.rest;

import static com.ecom.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.Payment;
import com.ecom.domain.User;
import com.ecom.domain.enumeration.PaymentStatus;
import com.ecom.repository.PaymentRepository;
import com.ecom.repository.search.PaymentSearchRepository;
import com.ecom.service.dto.PaymentDTO;
import com.ecom.service.mapper.PaymentMapper;
import java.math.BigDecimal;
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
 * Integration tests for the {@link PaymentResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class PaymentResourceIT {

    private static final String DEFAULT_GATEWAY_TRANSACTION_ID = "AAAAAAAAAA";
    private static final String UPDATED_GATEWAY_TRANSACTION_ID = "BBBBBBBBBB";

    private static final BigDecimal DEFAULT_AMOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_AMOUNT = new BigDecimal(1);

    private static final String DEFAULT_CURRENCY = "AAA";
    private static final String UPDATED_CURRENCY = "BBB";

    private static final PaymentStatus DEFAULT_STATUS = PaymentStatus.PENDING;
    private static final PaymentStatus UPDATED_STATUS = PaymentStatus.PROCESSING;

    private static final Instant DEFAULT_PAYMENT_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_PAYMENT_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_GATEWAY_RESPONSE = "AAAAAAAAAA";
    private static final String UPDATED_GATEWAY_RESPONSE = "BBBBBBBBBB";

    private static final String DEFAULT_FAILURE_REASON = "AAAAAAAAAA";
    private static final String UPDATED_FAILURE_REASON = "BBBBBBBBBB";

    private static final BigDecimal DEFAULT_REFUND_AMOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_REFUND_AMOUNT = new BigDecimal(1);

    private static final Instant DEFAULT_REFUND_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_REFUND_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final BigDecimal DEFAULT_PROCESSING_FEE = new BigDecimal(0);
    private static final BigDecimal UPDATED_PROCESSING_FEE = new BigDecimal(1);

    private static final BigDecimal DEFAULT_NET_AMOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_NET_AMOUNT = new BigDecimal(1);

    private static final String DEFAULT_REGION_CODE = "AAAAAAAAAA";
    private static final String UPDATED_REGION_CODE = "BBBBBBBBBB";

    private static final String DEFAULT_CUSTOMER_IP_ADDRESS = "AAAAAAAAAA";
    private static final String UPDATED_CUSTOMER_IP_ADDRESS = "BBBBBBBBBB";

    private static final String DEFAULT_DEVICE_TYPE = "AAAAAAAAAA";
    private static final String UPDATED_DEVICE_TYPE = "BBBBBBBBBB";

    private static final String DEFAULT_PAYMENT_METADATA = "AAAAAAAAAA";
    private static final String UPDATED_PAYMENT_METADATA = "BBBBBBBBBB";

    private static final Double DEFAULT_RISK_SCORE = 0D;
    private static final Double UPDATED_RISK_SCORE = 1D;

    private static final String DEFAULT_FRAUD_FLAGS = "AAAAAAAAAA";
    private static final String UPDATED_FRAUD_FLAGS = "BBBBBBBBBB";

    private static final String DEFAULT_VERIFICATION_LEVEL = "AAAAAAAAAA";
    private static final String UPDATED_VERIFICATION_LEVEL = "BBBBBBBBBB";

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_MODIFIED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_MODIFIED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/payments";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/payments";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private PaymentMapper paymentMapper;

    @Autowired
    private PaymentSearchRepository paymentSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restPaymentMockMvc;

    private Payment payment;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Payment createEntity(EntityManager em) {
        Payment payment = new Payment()
            .gatewayTransactionId(DEFAULT_GATEWAY_TRANSACTION_ID)
            .amount(DEFAULT_AMOUNT)
            .currency(DEFAULT_CURRENCY)
            .status(DEFAULT_STATUS)
            .paymentDate(DEFAULT_PAYMENT_DATE)
            .gatewayResponse(DEFAULT_GATEWAY_RESPONSE)
            .failureReason(DEFAULT_FAILURE_REASON)
            .refundAmount(DEFAULT_REFUND_AMOUNT)
            .refundDate(DEFAULT_REFUND_DATE)
            .processingFee(DEFAULT_PROCESSING_FEE)
            .netAmount(DEFAULT_NET_AMOUNT)
            .regionCode(DEFAULT_REGION_CODE)
            .customerIpAddress(DEFAULT_CUSTOMER_IP_ADDRESS)
            .deviceType(DEFAULT_DEVICE_TYPE)
            .paymentMetadata(DEFAULT_PAYMENT_METADATA)
            .riskScore(DEFAULT_RISK_SCORE)
            .fraudFlags(DEFAULT_FRAUD_FLAGS)
            .verificationLevel(DEFAULT_VERIFICATION_LEVEL)
            .createdDate(DEFAULT_CREATED_DATE)
            .modifiedDate(DEFAULT_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        payment.setCreatedBy(user);
        return payment;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Payment createUpdatedEntity(EntityManager em) {
        Payment payment = new Payment()
            .gatewayTransactionId(UPDATED_GATEWAY_TRANSACTION_ID)
            .amount(UPDATED_AMOUNT)
            .currency(UPDATED_CURRENCY)
            .status(UPDATED_STATUS)
            .paymentDate(UPDATED_PAYMENT_DATE)
            .gatewayResponse(UPDATED_GATEWAY_RESPONSE)
            .failureReason(UPDATED_FAILURE_REASON)
            .refundAmount(UPDATED_REFUND_AMOUNT)
            .refundDate(UPDATED_REFUND_DATE)
            .processingFee(UPDATED_PROCESSING_FEE)
            .netAmount(UPDATED_NET_AMOUNT)
            .regionCode(UPDATED_REGION_CODE)
            .customerIpAddress(UPDATED_CUSTOMER_IP_ADDRESS)
            .deviceType(UPDATED_DEVICE_TYPE)
            .paymentMetadata(UPDATED_PAYMENT_METADATA)
            .riskScore(UPDATED_RISK_SCORE)
            .fraudFlags(UPDATED_FRAUD_FLAGS)
            .verificationLevel(UPDATED_VERIFICATION_LEVEL)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        payment.setCreatedBy(user);
        return payment;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        paymentSearchRepository.deleteAll();
        assertThat(paymentSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        payment = createEntity(em);
    }

    @Test
    @Transactional
    void createPayment() throws Exception {
        int databaseSizeBeforeCreate = paymentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentSearchRepository.findAll());
        // Create the Payment
        PaymentDTO paymentDTO = paymentMapper.toDto(payment);
        restPaymentMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(paymentDTO)))
            .andExpect(status().isCreated());

        // Validate the Payment in the database
        List<Payment> paymentList = paymentRepository.findAll();
        assertThat(paymentList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        Payment testPayment = paymentList.get(paymentList.size() - 1);
        assertThat(testPayment.getGatewayTransactionId()).isEqualTo(DEFAULT_GATEWAY_TRANSACTION_ID);
        assertThat(testPayment.getAmount()).isEqualByComparingTo(DEFAULT_AMOUNT);
        assertThat(testPayment.getCurrency()).isEqualTo(DEFAULT_CURRENCY);
        assertThat(testPayment.getStatus()).isEqualTo(DEFAULT_STATUS);
        assertThat(testPayment.getPaymentDate()).isEqualTo(DEFAULT_PAYMENT_DATE);
        assertThat(testPayment.getGatewayResponse()).isEqualTo(DEFAULT_GATEWAY_RESPONSE);
        assertThat(testPayment.getFailureReason()).isEqualTo(DEFAULT_FAILURE_REASON);
        assertThat(testPayment.getRefundAmount()).isEqualByComparingTo(DEFAULT_REFUND_AMOUNT);
        assertThat(testPayment.getRefundDate()).isEqualTo(DEFAULT_REFUND_DATE);
        assertThat(testPayment.getProcessingFee()).isEqualByComparingTo(DEFAULT_PROCESSING_FEE);
        assertThat(testPayment.getNetAmount()).isEqualByComparingTo(DEFAULT_NET_AMOUNT);
        assertThat(testPayment.getRegionCode()).isEqualTo(DEFAULT_REGION_CODE);
        assertThat(testPayment.getCustomerIpAddress()).isEqualTo(DEFAULT_CUSTOMER_IP_ADDRESS);
        assertThat(testPayment.getDeviceType()).isEqualTo(DEFAULT_DEVICE_TYPE);
        assertThat(testPayment.getPaymentMetadata()).isEqualTo(DEFAULT_PAYMENT_METADATA);
        assertThat(testPayment.getRiskScore()).isEqualTo(DEFAULT_RISK_SCORE);
        assertThat(testPayment.getFraudFlags()).isEqualTo(DEFAULT_FRAUD_FLAGS);
        assertThat(testPayment.getVerificationLevel()).isEqualTo(DEFAULT_VERIFICATION_LEVEL);
        assertThat(testPayment.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testPayment.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void createPaymentWithExistingId() throws Exception {
        // Create the Payment with an existing ID
        payment.setId(1L);
        PaymentDTO paymentDTO = paymentMapper.toDto(payment);

        int databaseSizeBeforeCreate = paymentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restPaymentMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(paymentDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Payment in the database
        List<Payment> paymentList = paymentRepository.findAll();
        assertThat(paymentList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkGatewayTransactionIdIsRequired() throws Exception {
        int databaseSizeBeforeTest = paymentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentSearchRepository.findAll());
        // set the field null
        payment.setGatewayTransactionId(null);

        // Create the Payment, which fails.
        PaymentDTO paymentDTO = paymentMapper.toDto(payment);

        restPaymentMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(paymentDTO)))
            .andExpect(status().isBadRequest());

        List<Payment> paymentList = paymentRepository.findAll();
        assertThat(paymentList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkAmountIsRequired() throws Exception {
        int databaseSizeBeforeTest = paymentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentSearchRepository.findAll());
        // set the field null
        payment.setAmount(null);

        // Create the Payment, which fails.
        PaymentDTO paymentDTO = paymentMapper.toDto(payment);

        restPaymentMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(paymentDTO)))
            .andExpect(status().isBadRequest());

        List<Payment> paymentList = paymentRepository.findAll();
        assertThat(paymentList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCurrencyIsRequired() throws Exception {
        int databaseSizeBeforeTest = paymentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentSearchRepository.findAll());
        // set the field null
        payment.setCurrency(null);

        // Create the Payment, which fails.
        PaymentDTO paymentDTO = paymentMapper.toDto(payment);

        restPaymentMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(paymentDTO)))
            .andExpect(status().isBadRequest());

        List<Payment> paymentList = paymentRepository.findAll();
        assertThat(paymentList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        int databaseSizeBeforeTest = paymentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentSearchRepository.findAll());
        // set the field null
        payment.setStatus(null);

        // Create the Payment, which fails.
        PaymentDTO paymentDTO = paymentMapper.toDto(payment);

        restPaymentMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(paymentDTO)))
            .andExpect(status().isBadRequest());

        List<Payment> paymentList = paymentRepository.findAll();
        assertThat(paymentList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkPaymentDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = paymentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentSearchRepository.findAll());
        // set the field null
        payment.setPaymentDate(null);

        // Create the Payment, which fails.
        PaymentDTO paymentDTO = paymentMapper.toDto(payment);

        restPaymentMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(paymentDTO)))
            .andExpect(status().isBadRequest());

        List<Payment> paymentList = paymentRepository.findAll();
        assertThat(paymentList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = paymentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentSearchRepository.findAll());
        // set the field null
        payment.setCreatedDate(null);

        // Create the Payment, which fails.
        PaymentDTO paymentDTO = paymentMapper.toDto(payment);

        restPaymentMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(paymentDTO)))
            .andExpect(status().isBadRequest());

        List<Payment> paymentList = paymentRepository.findAll();
        assertThat(paymentList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllPayments() throws Exception {
        // Initialize the database
        paymentRepository.saveAndFlush(payment);

        // Get all the paymentList
        restPaymentMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(payment.getId().intValue())))
            .andExpect(jsonPath("$.[*].gatewayTransactionId").value(hasItem(DEFAULT_GATEWAY_TRANSACTION_ID)))
            .andExpect(jsonPath("$.[*].amount").value(hasItem(sameNumber(DEFAULT_AMOUNT))))
            .andExpect(jsonPath("$.[*].currency").value(hasItem(DEFAULT_CURRENCY)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].paymentDate").value(hasItem(DEFAULT_PAYMENT_DATE.toString())))
            .andExpect(jsonPath("$.[*].gatewayResponse").value(hasItem(DEFAULT_GATEWAY_RESPONSE.toString())))
            .andExpect(jsonPath("$.[*].failureReason").value(hasItem(DEFAULT_FAILURE_REASON)))
            .andExpect(jsonPath("$.[*].refundAmount").value(hasItem(sameNumber(DEFAULT_REFUND_AMOUNT))))
            .andExpect(jsonPath("$.[*].refundDate").value(hasItem(DEFAULT_REFUND_DATE.toString())))
            .andExpect(jsonPath("$.[*].processingFee").value(hasItem(sameNumber(DEFAULT_PROCESSING_FEE))))
            .andExpect(jsonPath("$.[*].netAmount").value(hasItem(sameNumber(DEFAULT_NET_AMOUNT))))
            .andExpect(jsonPath("$.[*].regionCode").value(hasItem(DEFAULT_REGION_CODE)))
            .andExpect(jsonPath("$.[*].customerIpAddress").value(hasItem(DEFAULT_CUSTOMER_IP_ADDRESS)))
            .andExpect(jsonPath("$.[*].deviceType").value(hasItem(DEFAULT_DEVICE_TYPE)))
            .andExpect(jsonPath("$.[*].paymentMetadata").value(hasItem(DEFAULT_PAYMENT_METADATA)))
            .andExpect(jsonPath("$.[*].riskScore").value(hasItem(DEFAULT_RISK_SCORE.doubleValue())))
            .andExpect(jsonPath("$.[*].fraudFlags").value(hasItem(DEFAULT_FRAUD_FLAGS)))
            .andExpect(jsonPath("$.[*].verificationLevel").value(hasItem(DEFAULT_VERIFICATION_LEVEL)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }

    @Test
    @Transactional
    void getPayment() throws Exception {
        // Initialize the database
        paymentRepository.saveAndFlush(payment);

        // Get the payment
        restPaymentMockMvc
            .perform(get(ENTITY_API_URL_ID, payment.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(payment.getId().intValue()))
            .andExpect(jsonPath("$.gatewayTransactionId").value(DEFAULT_GATEWAY_TRANSACTION_ID))
            .andExpect(jsonPath("$.amount").value(sameNumber(DEFAULT_AMOUNT)))
            .andExpect(jsonPath("$.currency").value(DEFAULT_CURRENCY))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.paymentDate").value(DEFAULT_PAYMENT_DATE.toString()))
            .andExpect(jsonPath("$.gatewayResponse").value(DEFAULT_GATEWAY_RESPONSE.toString()))
            .andExpect(jsonPath("$.failureReason").value(DEFAULT_FAILURE_REASON))
            .andExpect(jsonPath("$.refundAmount").value(sameNumber(DEFAULT_REFUND_AMOUNT)))
            .andExpect(jsonPath("$.refundDate").value(DEFAULT_REFUND_DATE.toString()))
            .andExpect(jsonPath("$.processingFee").value(sameNumber(DEFAULT_PROCESSING_FEE)))
            .andExpect(jsonPath("$.netAmount").value(sameNumber(DEFAULT_NET_AMOUNT)))
            .andExpect(jsonPath("$.regionCode").value(DEFAULT_REGION_CODE))
            .andExpect(jsonPath("$.customerIpAddress").value(DEFAULT_CUSTOMER_IP_ADDRESS))
            .andExpect(jsonPath("$.deviceType").value(DEFAULT_DEVICE_TYPE))
            .andExpect(jsonPath("$.paymentMetadata").value(DEFAULT_PAYMENT_METADATA))
            .andExpect(jsonPath("$.riskScore").value(DEFAULT_RISK_SCORE.doubleValue()))
            .andExpect(jsonPath("$.fraudFlags").value(DEFAULT_FRAUD_FLAGS))
            .andExpect(jsonPath("$.verificationLevel").value(DEFAULT_VERIFICATION_LEVEL))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.modifiedDate").value(DEFAULT_MODIFIED_DATE.toString()));
    }

    @Test
    @Transactional
    void getNonExistingPayment() throws Exception {
        // Get the payment
        restPaymentMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingPayment() throws Exception {
        // Initialize the database
        paymentRepository.saveAndFlush(payment);

        int databaseSizeBeforeUpdate = paymentRepository.findAll().size();
        paymentSearchRepository.save(payment);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentSearchRepository.findAll());

        // Update the payment
        Payment updatedPayment = paymentRepository.findById(payment.getId()).get();
        // Disconnect from session so that the updates on updatedPayment are not directly saved in db
        em.detach(updatedPayment);
        updatedPayment
            .gatewayTransactionId(UPDATED_GATEWAY_TRANSACTION_ID)
            .amount(UPDATED_AMOUNT)
            .currency(UPDATED_CURRENCY)
            .status(UPDATED_STATUS)
            .paymentDate(UPDATED_PAYMENT_DATE)
            .gatewayResponse(UPDATED_GATEWAY_RESPONSE)
            .failureReason(UPDATED_FAILURE_REASON)
            .refundAmount(UPDATED_REFUND_AMOUNT)
            .refundDate(UPDATED_REFUND_DATE)
            .processingFee(UPDATED_PROCESSING_FEE)
            .netAmount(UPDATED_NET_AMOUNT)
            .regionCode(UPDATED_REGION_CODE)
            .customerIpAddress(UPDATED_CUSTOMER_IP_ADDRESS)
            .deviceType(UPDATED_DEVICE_TYPE)
            .paymentMetadata(UPDATED_PAYMENT_METADATA)
            .riskScore(UPDATED_RISK_SCORE)
            .fraudFlags(UPDATED_FRAUD_FLAGS)
            .verificationLevel(UPDATED_VERIFICATION_LEVEL)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        PaymentDTO paymentDTO = paymentMapper.toDto(updatedPayment);

        restPaymentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, paymentDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(paymentDTO))
            )
            .andExpect(status().isOk());

        // Validate the Payment in the database
        List<Payment> paymentList = paymentRepository.findAll();
        assertThat(paymentList).hasSize(databaseSizeBeforeUpdate);
        Payment testPayment = paymentList.get(paymentList.size() - 1);
        assertThat(testPayment.getGatewayTransactionId()).isEqualTo(UPDATED_GATEWAY_TRANSACTION_ID);
        assertThat(testPayment.getAmount()).isEqualByComparingTo(UPDATED_AMOUNT);
        assertThat(testPayment.getCurrency()).isEqualTo(UPDATED_CURRENCY);
        assertThat(testPayment.getStatus()).isEqualTo(UPDATED_STATUS);
        assertThat(testPayment.getPaymentDate()).isEqualTo(UPDATED_PAYMENT_DATE);
        assertThat(testPayment.getGatewayResponse()).isEqualTo(UPDATED_GATEWAY_RESPONSE);
        assertThat(testPayment.getFailureReason()).isEqualTo(UPDATED_FAILURE_REASON);
        assertThat(testPayment.getRefundAmount()).isEqualByComparingTo(UPDATED_REFUND_AMOUNT);
        assertThat(testPayment.getRefundDate()).isEqualTo(UPDATED_REFUND_DATE);
        assertThat(testPayment.getProcessingFee()).isEqualByComparingTo(UPDATED_PROCESSING_FEE);
        assertThat(testPayment.getNetAmount()).isEqualByComparingTo(UPDATED_NET_AMOUNT);
        assertThat(testPayment.getRegionCode()).isEqualTo(UPDATED_REGION_CODE);
        assertThat(testPayment.getCustomerIpAddress()).isEqualTo(UPDATED_CUSTOMER_IP_ADDRESS);
        assertThat(testPayment.getDeviceType()).isEqualTo(UPDATED_DEVICE_TYPE);
        assertThat(testPayment.getPaymentMetadata()).isEqualTo(UPDATED_PAYMENT_METADATA);
        assertThat(testPayment.getRiskScore()).isEqualTo(UPDATED_RISK_SCORE);
        assertThat(testPayment.getFraudFlags()).isEqualTo(UPDATED_FRAUD_FLAGS);
        assertThat(testPayment.getVerificationLevel()).isEqualTo(UPDATED_VERIFICATION_LEVEL);
        assertThat(testPayment.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testPayment.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<Payment> paymentSearchList = IterableUtils.toList(paymentSearchRepository.findAll());
                Payment testPaymentSearch = paymentSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testPaymentSearch.getGatewayTransactionId()).isEqualTo(UPDATED_GATEWAY_TRANSACTION_ID);
                assertThat(testPaymentSearch.getAmount()).isEqualByComparingTo(UPDATED_AMOUNT);
                assertThat(testPaymentSearch.getCurrency()).isEqualTo(UPDATED_CURRENCY);
                assertThat(testPaymentSearch.getStatus()).isEqualTo(UPDATED_STATUS);
                assertThat(testPaymentSearch.getPaymentDate()).isEqualTo(UPDATED_PAYMENT_DATE);
                assertThat(testPaymentSearch.getGatewayResponse()).isEqualTo(UPDATED_GATEWAY_RESPONSE);
                assertThat(testPaymentSearch.getFailureReason()).isEqualTo(UPDATED_FAILURE_REASON);
                assertThat(testPaymentSearch.getRefundAmount()).isEqualByComparingTo(UPDATED_REFUND_AMOUNT);
                assertThat(testPaymentSearch.getRefundDate()).isEqualTo(UPDATED_REFUND_DATE);
                assertThat(testPaymentSearch.getProcessingFee()).isEqualByComparingTo(UPDATED_PROCESSING_FEE);
                assertThat(testPaymentSearch.getNetAmount()).isEqualByComparingTo(UPDATED_NET_AMOUNT);
                assertThat(testPaymentSearch.getRegionCode()).isEqualTo(UPDATED_REGION_CODE);
                assertThat(testPaymentSearch.getCustomerIpAddress()).isEqualTo(UPDATED_CUSTOMER_IP_ADDRESS);
                assertThat(testPaymentSearch.getDeviceType()).isEqualTo(UPDATED_DEVICE_TYPE);
                assertThat(testPaymentSearch.getPaymentMetadata()).isEqualTo(UPDATED_PAYMENT_METADATA);
                assertThat(testPaymentSearch.getRiskScore()).isEqualTo(UPDATED_RISK_SCORE);
                assertThat(testPaymentSearch.getFraudFlags()).isEqualTo(UPDATED_FRAUD_FLAGS);
                assertThat(testPaymentSearch.getVerificationLevel()).isEqualTo(UPDATED_VERIFICATION_LEVEL);
                assertThat(testPaymentSearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testPaymentSearch.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
            });
    }

    @Test
    @Transactional
    void putNonExistingPayment() throws Exception {
        int databaseSizeBeforeUpdate = paymentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentSearchRepository.findAll());
        payment.setId(count.incrementAndGet());

        // Create the Payment
        PaymentDTO paymentDTO = paymentMapper.toDto(payment);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPaymentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, paymentDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(paymentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Payment in the database
        List<Payment> paymentList = paymentRepository.findAll();
        assertThat(paymentList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchPayment() throws Exception {
        int databaseSizeBeforeUpdate = paymentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentSearchRepository.findAll());
        payment.setId(count.incrementAndGet());

        // Create the Payment
        PaymentDTO paymentDTO = paymentMapper.toDto(payment);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPaymentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(paymentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Payment in the database
        List<Payment> paymentList = paymentRepository.findAll();
        assertThat(paymentList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamPayment() throws Exception {
        int databaseSizeBeforeUpdate = paymentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentSearchRepository.findAll());
        payment.setId(count.incrementAndGet());

        // Create the Payment
        PaymentDTO paymentDTO = paymentMapper.toDto(payment);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPaymentMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(paymentDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Payment in the database
        List<Payment> paymentList = paymentRepository.findAll();
        assertThat(paymentList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdatePaymentWithPatch() throws Exception {
        // Initialize the database
        paymentRepository.saveAndFlush(payment);

        int databaseSizeBeforeUpdate = paymentRepository.findAll().size();

        // Update the payment using partial update
        Payment partialUpdatedPayment = new Payment();
        partialUpdatedPayment.setId(payment.getId());

        partialUpdatedPayment
            .amount(UPDATED_AMOUNT)
            .paymentDate(UPDATED_PAYMENT_DATE)
            .failureReason(UPDATED_FAILURE_REASON)
            .processingFee(UPDATED_PROCESSING_FEE)
            .customerIpAddress(UPDATED_CUSTOMER_IP_ADDRESS)
            .riskScore(UPDATED_RISK_SCORE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restPaymentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPayment.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedPayment))
            )
            .andExpect(status().isOk());

        // Validate the Payment in the database
        List<Payment> paymentList = paymentRepository.findAll();
        assertThat(paymentList).hasSize(databaseSizeBeforeUpdate);
        Payment testPayment = paymentList.get(paymentList.size() - 1);
        assertThat(testPayment.getGatewayTransactionId()).isEqualTo(DEFAULT_GATEWAY_TRANSACTION_ID);
        assertThat(testPayment.getAmount()).isEqualByComparingTo(UPDATED_AMOUNT);
        assertThat(testPayment.getCurrency()).isEqualTo(DEFAULT_CURRENCY);
        assertThat(testPayment.getStatus()).isEqualTo(DEFAULT_STATUS);
        assertThat(testPayment.getPaymentDate()).isEqualTo(UPDATED_PAYMENT_DATE);
        assertThat(testPayment.getGatewayResponse()).isEqualTo(DEFAULT_GATEWAY_RESPONSE);
        assertThat(testPayment.getFailureReason()).isEqualTo(UPDATED_FAILURE_REASON);
        assertThat(testPayment.getRefundAmount()).isEqualByComparingTo(DEFAULT_REFUND_AMOUNT);
        assertThat(testPayment.getRefundDate()).isEqualTo(DEFAULT_REFUND_DATE);
        assertThat(testPayment.getProcessingFee()).isEqualByComparingTo(UPDATED_PROCESSING_FEE);
        assertThat(testPayment.getNetAmount()).isEqualByComparingTo(DEFAULT_NET_AMOUNT);
        assertThat(testPayment.getRegionCode()).isEqualTo(DEFAULT_REGION_CODE);
        assertThat(testPayment.getCustomerIpAddress()).isEqualTo(UPDATED_CUSTOMER_IP_ADDRESS);
        assertThat(testPayment.getDeviceType()).isEqualTo(DEFAULT_DEVICE_TYPE);
        assertThat(testPayment.getPaymentMetadata()).isEqualTo(DEFAULT_PAYMENT_METADATA);
        assertThat(testPayment.getRiskScore()).isEqualTo(UPDATED_RISK_SCORE);
        assertThat(testPayment.getFraudFlags()).isEqualTo(DEFAULT_FRAUD_FLAGS);
        assertThat(testPayment.getVerificationLevel()).isEqualTo(DEFAULT_VERIFICATION_LEVEL);
        assertThat(testPayment.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testPayment.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void fullUpdatePaymentWithPatch() throws Exception {
        // Initialize the database
        paymentRepository.saveAndFlush(payment);

        int databaseSizeBeforeUpdate = paymentRepository.findAll().size();

        // Update the payment using partial update
        Payment partialUpdatedPayment = new Payment();
        partialUpdatedPayment.setId(payment.getId());

        partialUpdatedPayment
            .gatewayTransactionId(UPDATED_GATEWAY_TRANSACTION_ID)
            .amount(UPDATED_AMOUNT)
            .currency(UPDATED_CURRENCY)
            .status(UPDATED_STATUS)
            .paymentDate(UPDATED_PAYMENT_DATE)
            .gatewayResponse(UPDATED_GATEWAY_RESPONSE)
            .failureReason(UPDATED_FAILURE_REASON)
            .refundAmount(UPDATED_REFUND_AMOUNT)
            .refundDate(UPDATED_REFUND_DATE)
            .processingFee(UPDATED_PROCESSING_FEE)
            .netAmount(UPDATED_NET_AMOUNT)
            .regionCode(UPDATED_REGION_CODE)
            .customerIpAddress(UPDATED_CUSTOMER_IP_ADDRESS)
            .deviceType(UPDATED_DEVICE_TYPE)
            .paymentMetadata(UPDATED_PAYMENT_METADATA)
            .riskScore(UPDATED_RISK_SCORE)
            .fraudFlags(UPDATED_FRAUD_FLAGS)
            .verificationLevel(UPDATED_VERIFICATION_LEVEL)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restPaymentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPayment.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedPayment))
            )
            .andExpect(status().isOk());

        // Validate the Payment in the database
        List<Payment> paymentList = paymentRepository.findAll();
        assertThat(paymentList).hasSize(databaseSizeBeforeUpdate);
        Payment testPayment = paymentList.get(paymentList.size() - 1);
        assertThat(testPayment.getGatewayTransactionId()).isEqualTo(UPDATED_GATEWAY_TRANSACTION_ID);
        assertThat(testPayment.getAmount()).isEqualByComparingTo(UPDATED_AMOUNT);
        assertThat(testPayment.getCurrency()).isEqualTo(UPDATED_CURRENCY);
        assertThat(testPayment.getStatus()).isEqualTo(UPDATED_STATUS);
        assertThat(testPayment.getPaymentDate()).isEqualTo(UPDATED_PAYMENT_DATE);
        assertThat(testPayment.getGatewayResponse()).isEqualTo(UPDATED_GATEWAY_RESPONSE);
        assertThat(testPayment.getFailureReason()).isEqualTo(UPDATED_FAILURE_REASON);
        assertThat(testPayment.getRefundAmount()).isEqualByComparingTo(UPDATED_REFUND_AMOUNT);
        assertThat(testPayment.getRefundDate()).isEqualTo(UPDATED_REFUND_DATE);
        assertThat(testPayment.getProcessingFee()).isEqualByComparingTo(UPDATED_PROCESSING_FEE);
        assertThat(testPayment.getNetAmount()).isEqualByComparingTo(UPDATED_NET_AMOUNT);
        assertThat(testPayment.getRegionCode()).isEqualTo(UPDATED_REGION_CODE);
        assertThat(testPayment.getCustomerIpAddress()).isEqualTo(UPDATED_CUSTOMER_IP_ADDRESS);
        assertThat(testPayment.getDeviceType()).isEqualTo(UPDATED_DEVICE_TYPE);
        assertThat(testPayment.getPaymentMetadata()).isEqualTo(UPDATED_PAYMENT_METADATA);
        assertThat(testPayment.getRiskScore()).isEqualTo(UPDATED_RISK_SCORE);
        assertThat(testPayment.getFraudFlags()).isEqualTo(UPDATED_FRAUD_FLAGS);
        assertThat(testPayment.getVerificationLevel()).isEqualTo(UPDATED_VERIFICATION_LEVEL);
        assertThat(testPayment.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testPayment.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void patchNonExistingPayment() throws Exception {
        int databaseSizeBeforeUpdate = paymentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentSearchRepository.findAll());
        payment.setId(count.incrementAndGet());

        // Create the Payment
        PaymentDTO paymentDTO = paymentMapper.toDto(payment);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPaymentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, paymentDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(paymentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Payment in the database
        List<Payment> paymentList = paymentRepository.findAll();
        assertThat(paymentList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchPayment() throws Exception {
        int databaseSizeBeforeUpdate = paymentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentSearchRepository.findAll());
        payment.setId(count.incrementAndGet());

        // Create the Payment
        PaymentDTO paymentDTO = paymentMapper.toDto(payment);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPaymentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(paymentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Payment in the database
        List<Payment> paymentList = paymentRepository.findAll();
        assertThat(paymentList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamPayment() throws Exception {
        int databaseSizeBeforeUpdate = paymentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentSearchRepository.findAll());
        payment.setId(count.incrementAndGet());

        // Create the Payment
        PaymentDTO paymentDTO = paymentMapper.toDto(payment);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPaymentMockMvc
            .perform(
                patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(TestUtil.convertObjectToJsonBytes(paymentDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the Payment in the database
        List<Payment> paymentList = paymentRepository.findAll();
        assertThat(paymentList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deletePayment() throws Exception {
        // Initialize the database
        paymentRepository.saveAndFlush(payment);
        paymentRepository.save(payment);
        paymentSearchRepository.save(payment);

        int databaseSizeBeforeDelete = paymentRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the payment
        restPaymentMockMvc
            .perform(delete(ENTITY_API_URL_ID, payment.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<Payment> paymentList = paymentRepository.findAll();
        assertThat(paymentList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchPayment() throws Exception {
        // Initialize the database
        payment = paymentRepository.saveAndFlush(payment);
        paymentSearchRepository.save(payment);

        // Search the payment
        restPaymentMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + payment.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(payment.getId().intValue())))
            .andExpect(jsonPath("$.[*].gatewayTransactionId").value(hasItem(DEFAULT_GATEWAY_TRANSACTION_ID)))
            .andExpect(jsonPath("$.[*].amount").value(hasItem(sameNumber(DEFAULT_AMOUNT))))
            .andExpect(jsonPath("$.[*].currency").value(hasItem(DEFAULT_CURRENCY)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].paymentDate").value(hasItem(DEFAULT_PAYMENT_DATE.toString())))
            .andExpect(jsonPath("$.[*].gatewayResponse").value(hasItem(DEFAULT_GATEWAY_RESPONSE.toString())))
            .andExpect(jsonPath("$.[*].failureReason").value(hasItem(DEFAULT_FAILURE_REASON)))
            .andExpect(jsonPath("$.[*].refundAmount").value(hasItem(sameNumber(DEFAULT_REFUND_AMOUNT))))
            .andExpect(jsonPath("$.[*].refundDate").value(hasItem(DEFAULT_REFUND_DATE.toString())))
            .andExpect(jsonPath("$.[*].processingFee").value(hasItem(sameNumber(DEFAULT_PROCESSING_FEE))))
            .andExpect(jsonPath("$.[*].netAmount").value(hasItem(sameNumber(DEFAULT_NET_AMOUNT))))
            .andExpect(jsonPath("$.[*].regionCode").value(hasItem(DEFAULT_REGION_CODE)))
            .andExpect(jsonPath("$.[*].customerIpAddress").value(hasItem(DEFAULT_CUSTOMER_IP_ADDRESS)))
            .andExpect(jsonPath("$.[*].deviceType").value(hasItem(DEFAULT_DEVICE_TYPE)))
            .andExpect(jsonPath("$.[*].paymentMetadata").value(hasItem(DEFAULT_PAYMENT_METADATA)))
            .andExpect(jsonPath("$.[*].riskScore").value(hasItem(DEFAULT_RISK_SCORE.doubleValue())))
            .andExpect(jsonPath("$.[*].fraudFlags").value(hasItem(DEFAULT_FRAUD_FLAGS)))
            .andExpect(jsonPath("$.[*].verificationLevel").value(hasItem(DEFAULT_VERIFICATION_LEVEL)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }
}
