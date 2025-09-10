package com.ecom.web.rest;

import static com.ecom.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.GiftCard;
import com.ecom.domain.GiftCardDesign;
import com.ecom.domain.GiftCardTransaction;
import com.ecom.domain.UserProfile;
import com.ecom.domain.enumeration.GiftCardDeliveryMethod;
import com.ecom.repository.GiftCardRepository;
import com.ecom.repository.search.GiftCardSearchRepository;
import com.ecom.service.criteria.GiftCardCriteria;
import com.ecom.service.dto.GiftCardDTO;
import com.ecom.service.mapper.GiftCardMapper;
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

/**
 * Integration tests for the {@link GiftCardResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class GiftCardResourceIT {

    private static final String DEFAULT_CODE = "AAAAAAAAAA";
    private static final String UPDATED_CODE = "BBBBBBBBBB";

    private static final BigDecimal DEFAULT_BALANCE = new BigDecimal(0);
    private static final BigDecimal UPDATED_BALANCE = new BigDecimal(1);
    private static final BigDecimal SMALLER_BALANCE = new BigDecimal(0 - 1);

    private static final BigDecimal DEFAULT_ORIGINAL_AMOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_ORIGINAL_AMOUNT = new BigDecimal(1);
    private static final BigDecimal SMALLER_ORIGINAL_AMOUNT = new BigDecimal(0 - 1);

    private static final Instant DEFAULT_ISSUED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_ISSUED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_ACTIVATION_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_ACTIVATION_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final LocalDate DEFAULT_EXPIRY_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_EXPIRY_DATE = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_EXPIRY_DATE = LocalDate.ofEpochDay(-1L);

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final String DEFAULT_RECIPIENT_EMAIL = "AAAAAAAAAA";
    private static final String UPDATED_RECIPIENT_EMAIL = "BBBBBBBBBB";

    private static final String DEFAULT_RECIPIENT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_RECIPIENT_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_RECIPIENT_PHONE = "AAAAAAAAAA";
    private static final String UPDATED_RECIPIENT_PHONE = "BBBBBBBBBB";

    private static final String DEFAULT_MESSAGE = "AAAAAAAAAA";
    private static final String UPDATED_MESSAGE = "BBBBBBBBBB";

    private static final String DEFAULT_PURCHASER_EMAIL = "AAAAAAAAAA";
    private static final String UPDATED_PURCHASER_EMAIL = "BBBBBBBBBB";

    private static final String DEFAULT_PURCHASER_NAME = "AAAAAAAAAA";
    private static final String UPDATED_PURCHASER_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_PURCHASER_PHONE = "AAAAAAAAAA";
    private static final String UPDATED_PURCHASER_PHONE = "BBBBBBBBBB";

    private static final GiftCardDeliveryMethod DEFAULT_DELIVERY_METHOD = GiftCardDeliveryMethod.EMAIL;
    private static final GiftCardDeliveryMethod UPDATED_DELIVERY_METHOD = GiftCardDeliveryMethod.SMS;

    private static final LocalDate DEFAULT_SCHEDULED_DELIVERY_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_SCHEDULED_DELIVERY_DATE = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_SCHEDULED_DELIVERY_DATE = LocalDate.ofEpochDay(-1L);

    private static final Boolean DEFAULT_IS_DELIVERED = false;
    private static final Boolean UPDATED_IS_DELIVERED = true;

    private static final Instant DEFAULT_DELIVERED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_DELIVERED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_LAST_USED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_LAST_USED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Integer DEFAULT_USAGE_COUNT = 0;
    private static final Integer UPDATED_USAGE_COUNT = 1;
    private static final Integer SMALLER_USAGE_COUNT = 0 - 1;

    private static final String DEFAULT_PIN = "AAAAAAAAAA";
    private static final String UPDATED_PIN = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_REDEEMABLE = false;
    private static final Boolean UPDATED_IS_REDEEMABLE = true;

    private static final String DEFAULT_RESTRICTED_CATEGORIES = "AAAAAAAAAA";
    private static final String UPDATED_RESTRICTED_CATEGORIES = "BBBBBBBBBB";

    private static final BigDecimal DEFAULT_MINIMUM_ORDER_VALUE = new BigDecimal(0);
    private static final BigDecimal UPDATED_MINIMUM_ORDER_VALUE = new BigDecimal(1);
    private static final BigDecimal SMALLER_MINIMUM_ORDER_VALUE = new BigDecimal(0 - 1);

    private static final Instant DEFAULT_CREATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_UPDATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_UPDATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/gift-cards";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/gift-cards";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private GiftCardRepository giftCardRepository;

    @Autowired
    private GiftCardMapper giftCardMapper;

    @Autowired
    private GiftCardSearchRepository giftCardSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restGiftCardMockMvc;

    private GiftCard giftCard;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static GiftCard createEntity(EntityManager em) {
        GiftCard giftCard = new GiftCard()
            .code(DEFAULT_CODE)
            .balance(DEFAULT_BALANCE)
            .originalAmount(DEFAULT_ORIGINAL_AMOUNT)
            .issuedDate(DEFAULT_ISSUED_DATE)
            .activationDate(DEFAULT_ACTIVATION_DATE)
            .expiryDate(DEFAULT_EXPIRY_DATE)
            .isActive(DEFAULT_IS_ACTIVE)
            .recipientEmail(DEFAULT_RECIPIENT_EMAIL)
            .recipientName(DEFAULT_RECIPIENT_NAME)
            .recipientPhone(DEFAULT_RECIPIENT_PHONE)
            .message(DEFAULT_MESSAGE)
            .purchaserEmail(DEFAULT_PURCHASER_EMAIL)
            .purchaserName(DEFAULT_PURCHASER_NAME)
            .purchaserPhone(DEFAULT_PURCHASER_PHONE)
            .deliveryMethod(DEFAULT_DELIVERY_METHOD)
            .scheduledDeliveryDate(DEFAULT_SCHEDULED_DELIVERY_DATE)
            .isDelivered(DEFAULT_IS_DELIVERED)
            .deliveredAt(DEFAULT_DELIVERED_AT)
            .lastUsedAt(DEFAULT_LAST_USED_AT)
            .usageCount(DEFAULT_USAGE_COUNT)
            .pin(DEFAULT_PIN)
            .isRedeemable(DEFAULT_IS_REDEEMABLE)
            .restrictedCategories(DEFAULT_RESTRICTED_CATEGORIES)
            .minimumOrderValue(DEFAULT_MINIMUM_ORDER_VALUE)
            .createdAt(DEFAULT_CREATED_AT)
            .updatedAt(DEFAULT_UPDATED_AT);
        return giftCard;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static GiftCard createUpdatedEntity(EntityManager em) {
        GiftCard giftCard = new GiftCard()
            .code(UPDATED_CODE)
            .balance(UPDATED_BALANCE)
            .originalAmount(UPDATED_ORIGINAL_AMOUNT)
            .issuedDate(UPDATED_ISSUED_DATE)
            .activationDate(UPDATED_ACTIVATION_DATE)
            .expiryDate(UPDATED_EXPIRY_DATE)
            .isActive(UPDATED_IS_ACTIVE)
            .recipientEmail(UPDATED_RECIPIENT_EMAIL)
            .recipientName(UPDATED_RECIPIENT_NAME)
            .recipientPhone(UPDATED_RECIPIENT_PHONE)
            .message(UPDATED_MESSAGE)
            .purchaserEmail(UPDATED_PURCHASER_EMAIL)
            .purchaserName(UPDATED_PURCHASER_NAME)
            .purchaserPhone(UPDATED_PURCHASER_PHONE)
            .deliveryMethod(UPDATED_DELIVERY_METHOD)
            .scheduledDeliveryDate(UPDATED_SCHEDULED_DELIVERY_DATE)
            .isDelivered(UPDATED_IS_DELIVERED)
            .deliveredAt(UPDATED_DELIVERED_AT)
            .lastUsedAt(UPDATED_LAST_USED_AT)
            .usageCount(UPDATED_USAGE_COUNT)
            .pin(UPDATED_PIN)
            .isRedeemable(UPDATED_IS_REDEEMABLE)
            .restrictedCategories(UPDATED_RESTRICTED_CATEGORIES)
            .minimumOrderValue(UPDATED_MINIMUM_ORDER_VALUE)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT);
        return giftCard;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        giftCardSearchRepository.deleteAll();
        assertThat(giftCardSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        giftCard = createEntity(em);
    }

    @Test
    @Transactional
    void createGiftCard() throws Exception {
        int databaseSizeBeforeCreate = giftCardRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
        // Create the GiftCard
        GiftCardDTO giftCardDTO = giftCardMapper.toDto(giftCard);
        restGiftCardMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(giftCardDTO)))
            .andExpect(status().isCreated());

        // Validate the GiftCard in the database
        List<GiftCard> giftCardList = giftCardRepository.findAll();
        assertThat(giftCardList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        GiftCard testGiftCard = giftCardList.get(giftCardList.size() - 1);
        assertThat(testGiftCard.getCode()).isEqualTo(DEFAULT_CODE);
        assertThat(testGiftCard.getBalance()).isEqualByComparingTo(DEFAULT_BALANCE);
        assertThat(testGiftCard.getOriginalAmount()).isEqualByComparingTo(DEFAULT_ORIGINAL_AMOUNT);
        assertThat(testGiftCard.getIssuedDate()).isEqualTo(DEFAULT_ISSUED_DATE);
        assertThat(testGiftCard.getActivationDate()).isEqualTo(DEFAULT_ACTIVATION_DATE);
        assertThat(testGiftCard.getExpiryDate()).isEqualTo(DEFAULT_EXPIRY_DATE);
        assertThat(testGiftCard.getIsActive()).isEqualTo(DEFAULT_IS_ACTIVE);
        assertThat(testGiftCard.getRecipientEmail()).isEqualTo(DEFAULT_RECIPIENT_EMAIL);
        assertThat(testGiftCard.getRecipientName()).isEqualTo(DEFAULT_RECIPIENT_NAME);
        assertThat(testGiftCard.getRecipientPhone()).isEqualTo(DEFAULT_RECIPIENT_PHONE);
        assertThat(testGiftCard.getMessage()).isEqualTo(DEFAULT_MESSAGE);
        assertThat(testGiftCard.getPurchaserEmail()).isEqualTo(DEFAULT_PURCHASER_EMAIL);
        assertThat(testGiftCard.getPurchaserName()).isEqualTo(DEFAULT_PURCHASER_NAME);
        assertThat(testGiftCard.getPurchaserPhone()).isEqualTo(DEFAULT_PURCHASER_PHONE);
        assertThat(testGiftCard.getDeliveryMethod()).isEqualTo(DEFAULT_DELIVERY_METHOD);
        assertThat(testGiftCard.getScheduledDeliveryDate()).isEqualTo(DEFAULT_SCHEDULED_DELIVERY_DATE);
        assertThat(testGiftCard.getIsDelivered()).isEqualTo(DEFAULT_IS_DELIVERED);
        assertThat(testGiftCard.getDeliveredAt()).isEqualTo(DEFAULT_DELIVERED_AT);
        assertThat(testGiftCard.getLastUsedAt()).isEqualTo(DEFAULT_LAST_USED_AT);
        assertThat(testGiftCard.getUsageCount()).isEqualTo(DEFAULT_USAGE_COUNT);
        assertThat(testGiftCard.getPin()).isEqualTo(DEFAULT_PIN);
        assertThat(testGiftCard.getIsRedeemable()).isEqualTo(DEFAULT_IS_REDEEMABLE);
        assertThat(testGiftCard.getRestrictedCategories()).isEqualTo(DEFAULT_RESTRICTED_CATEGORIES);
        assertThat(testGiftCard.getMinimumOrderValue()).isEqualByComparingTo(DEFAULT_MINIMUM_ORDER_VALUE);
        assertThat(testGiftCard.getCreatedAt()).isEqualTo(DEFAULT_CREATED_AT);
        assertThat(testGiftCard.getUpdatedAt()).isEqualTo(DEFAULT_UPDATED_AT);
    }

    @Test
    @Transactional
    void createGiftCardWithExistingId() throws Exception {
        // Create the GiftCard with an existing ID
        giftCard.setId(1L);
        GiftCardDTO giftCardDTO = giftCardMapper.toDto(giftCard);

        int databaseSizeBeforeCreate = giftCardRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restGiftCardMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(giftCardDTO)))
            .andExpect(status().isBadRequest());

        // Validate the GiftCard in the database
        List<GiftCard> giftCardList = giftCardRepository.findAll();
        assertThat(giftCardList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCodeIsRequired() throws Exception {
        int databaseSizeBeforeTest = giftCardRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
        // set the field null
        giftCard.setCode(null);

        // Create the GiftCard, which fails.
        GiftCardDTO giftCardDTO = giftCardMapper.toDto(giftCard);

        restGiftCardMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(giftCardDTO)))
            .andExpect(status().isBadRequest());

        List<GiftCard> giftCardList = giftCardRepository.findAll();
        assertThat(giftCardList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkBalanceIsRequired() throws Exception {
        int databaseSizeBeforeTest = giftCardRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
        // set the field null
        giftCard.setBalance(null);

        // Create the GiftCard, which fails.
        GiftCardDTO giftCardDTO = giftCardMapper.toDto(giftCard);

        restGiftCardMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(giftCardDTO)))
            .andExpect(status().isBadRequest());

        List<GiftCard> giftCardList = giftCardRepository.findAll();
        assertThat(giftCardList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkOriginalAmountIsRequired() throws Exception {
        int databaseSizeBeforeTest = giftCardRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
        // set the field null
        giftCard.setOriginalAmount(null);

        // Create the GiftCard, which fails.
        GiftCardDTO giftCardDTO = giftCardMapper.toDto(giftCard);

        restGiftCardMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(giftCardDTO)))
            .andExpect(status().isBadRequest());

        List<GiftCard> giftCardList = giftCardRepository.findAll();
        assertThat(giftCardList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIssuedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = giftCardRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
        // set the field null
        giftCard.setIssuedDate(null);

        // Create the GiftCard, which fails.
        GiftCardDTO giftCardDTO = giftCardMapper.toDto(giftCard);

        restGiftCardMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(giftCardDTO)))
            .andExpect(status().isBadRequest());

        List<GiftCard> giftCardList = giftCardRepository.findAll();
        assertThat(giftCardList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        int databaseSizeBeforeTest = giftCardRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
        // set the field null
        giftCard.setIsActive(null);

        // Create the GiftCard, which fails.
        GiftCardDTO giftCardDTO = giftCardMapper.toDto(giftCard);

        restGiftCardMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(giftCardDTO)))
            .andExpect(status().isBadRequest());

        List<GiftCard> giftCardList = giftCardRepository.findAll();
        assertThat(giftCardList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDeliveryMethodIsRequired() throws Exception {
        int databaseSizeBeforeTest = giftCardRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
        // set the field null
        giftCard.setDeliveryMethod(null);

        // Create the GiftCard, which fails.
        GiftCardDTO giftCardDTO = giftCardMapper.toDto(giftCard);

        restGiftCardMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(giftCardDTO)))
            .andExpect(status().isBadRequest());

        List<GiftCard> giftCardList = giftCardRepository.findAll();
        assertThat(giftCardList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllGiftCards() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList
        restGiftCardMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(giftCard.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].balance").value(hasItem(sameNumber(DEFAULT_BALANCE))))
            .andExpect(jsonPath("$.[*].originalAmount").value(hasItem(sameNumber(DEFAULT_ORIGINAL_AMOUNT))))
            .andExpect(jsonPath("$.[*].issuedDate").value(hasItem(DEFAULT_ISSUED_DATE.toString())))
            .andExpect(jsonPath("$.[*].activationDate").value(hasItem(DEFAULT_ACTIVATION_DATE.toString())))
            .andExpect(jsonPath("$.[*].expiryDate").value(hasItem(DEFAULT_EXPIRY_DATE.toString())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].recipientEmail").value(hasItem(DEFAULT_RECIPIENT_EMAIL)))
            .andExpect(jsonPath("$.[*].recipientName").value(hasItem(DEFAULT_RECIPIENT_NAME)))
            .andExpect(jsonPath("$.[*].recipientPhone").value(hasItem(DEFAULT_RECIPIENT_PHONE)))
            .andExpect(jsonPath("$.[*].message").value(hasItem(DEFAULT_MESSAGE)))
            .andExpect(jsonPath("$.[*].purchaserEmail").value(hasItem(DEFAULT_PURCHASER_EMAIL)))
            .andExpect(jsonPath("$.[*].purchaserName").value(hasItem(DEFAULT_PURCHASER_NAME)))
            .andExpect(jsonPath("$.[*].purchaserPhone").value(hasItem(DEFAULT_PURCHASER_PHONE)))
            .andExpect(jsonPath("$.[*].deliveryMethod").value(hasItem(DEFAULT_DELIVERY_METHOD.toString())))
            .andExpect(jsonPath("$.[*].scheduledDeliveryDate").value(hasItem(DEFAULT_SCHEDULED_DELIVERY_DATE.toString())))
            .andExpect(jsonPath("$.[*].isDelivered").value(hasItem(DEFAULT_IS_DELIVERED.booleanValue())))
            .andExpect(jsonPath("$.[*].deliveredAt").value(hasItem(DEFAULT_DELIVERED_AT.toString())))
            .andExpect(jsonPath("$.[*].lastUsedAt").value(hasItem(DEFAULT_LAST_USED_AT.toString())))
            .andExpect(jsonPath("$.[*].usageCount").value(hasItem(DEFAULT_USAGE_COUNT)))
            .andExpect(jsonPath("$.[*].pin").value(hasItem(DEFAULT_PIN)))
            .andExpect(jsonPath("$.[*].isRedeemable").value(hasItem(DEFAULT_IS_REDEEMABLE.booleanValue())))
            .andExpect(jsonPath("$.[*].restrictedCategories").value(hasItem(DEFAULT_RESTRICTED_CATEGORIES)))
            .andExpect(jsonPath("$.[*].minimumOrderValue").value(hasItem(sameNumber(DEFAULT_MINIMUM_ORDER_VALUE))))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())))
            .andExpect(jsonPath("$.[*].updatedAt").value(hasItem(DEFAULT_UPDATED_AT.toString())));
    }

    @Test
    @Transactional
    void getGiftCard() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get the giftCard
        restGiftCardMockMvc
            .perform(get(ENTITY_API_URL_ID, giftCard.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(giftCard.getId().intValue()))
            .andExpect(jsonPath("$.code").value(DEFAULT_CODE))
            .andExpect(jsonPath("$.balance").value(sameNumber(DEFAULT_BALANCE)))
            .andExpect(jsonPath("$.originalAmount").value(sameNumber(DEFAULT_ORIGINAL_AMOUNT)))
            .andExpect(jsonPath("$.issuedDate").value(DEFAULT_ISSUED_DATE.toString()))
            .andExpect(jsonPath("$.activationDate").value(DEFAULT_ACTIVATION_DATE.toString()))
            .andExpect(jsonPath("$.expiryDate").value(DEFAULT_EXPIRY_DATE.toString()))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE.booleanValue()))
            .andExpect(jsonPath("$.recipientEmail").value(DEFAULT_RECIPIENT_EMAIL))
            .andExpect(jsonPath("$.recipientName").value(DEFAULT_RECIPIENT_NAME))
            .andExpect(jsonPath("$.recipientPhone").value(DEFAULT_RECIPIENT_PHONE))
            .andExpect(jsonPath("$.message").value(DEFAULT_MESSAGE))
            .andExpect(jsonPath("$.purchaserEmail").value(DEFAULT_PURCHASER_EMAIL))
            .andExpect(jsonPath("$.purchaserName").value(DEFAULT_PURCHASER_NAME))
            .andExpect(jsonPath("$.purchaserPhone").value(DEFAULT_PURCHASER_PHONE))
            .andExpect(jsonPath("$.deliveryMethod").value(DEFAULT_DELIVERY_METHOD.toString()))
            .andExpect(jsonPath("$.scheduledDeliveryDate").value(DEFAULT_SCHEDULED_DELIVERY_DATE.toString()))
            .andExpect(jsonPath("$.isDelivered").value(DEFAULT_IS_DELIVERED.booleanValue()))
            .andExpect(jsonPath("$.deliveredAt").value(DEFAULT_DELIVERED_AT.toString()))
            .andExpect(jsonPath("$.lastUsedAt").value(DEFAULT_LAST_USED_AT.toString()))
            .andExpect(jsonPath("$.usageCount").value(DEFAULT_USAGE_COUNT))
            .andExpect(jsonPath("$.pin").value(DEFAULT_PIN))
            .andExpect(jsonPath("$.isRedeemable").value(DEFAULT_IS_REDEEMABLE.booleanValue()))
            .andExpect(jsonPath("$.restrictedCategories").value(DEFAULT_RESTRICTED_CATEGORIES))
            .andExpect(jsonPath("$.minimumOrderValue").value(sameNumber(DEFAULT_MINIMUM_ORDER_VALUE)))
            .andExpect(jsonPath("$.createdAt").value(DEFAULT_CREATED_AT.toString()))
            .andExpect(jsonPath("$.updatedAt").value(DEFAULT_UPDATED_AT.toString()));
    }

    @Test
    @Transactional
    void getGiftCardsByIdFiltering() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        Long id = giftCard.getId();

        defaultGiftCardShouldBeFound("id.equals=" + id);
        defaultGiftCardShouldNotBeFound("id.notEquals=" + id);

        defaultGiftCardShouldBeFound("id.greaterThanOrEqual=" + id);
        defaultGiftCardShouldNotBeFound("id.greaterThan=" + id);

        defaultGiftCardShouldBeFound("id.lessThanOrEqual=" + id);
        defaultGiftCardShouldNotBeFound("id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllGiftCardsByCodeIsEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where code equals to DEFAULT_CODE
        defaultGiftCardShouldBeFound("code.equals=" + DEFAULT_CODE);

        // Get all the giftCardList where code equals to UPDATED_CODE
        defaultGiftCardShouldNotBeFound("code.equals=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByCodeIsInShouldWork() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where code in DEFAULT_CODE or UPDATED_CODE
        defaultGiftCardShouldBeFound("code.in=" + DEFAULT_CODE + "," + UPDATED_CODE);

        // Get all the giftCardList where code equals to UPDATED_CODE
        defaultGiftCardShouldNotBeFound("code.in=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByCodeIsNullOrNotNull() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where code is not null
        defaultGiftCardShouldBeFound("code.specified=true");

        // Get all the giftCardList where code is null
        defaultGiftCardShouldNotBeFound("code.specified=false");
    }

    @Test
    @Transactional
    void getAllGiftCardsByCodeContainsSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where code contains DEFAULT_CODE
        defaultGiftCardShouldBeFound("code.contains=" + DEFAULT_CODE);

        // Get all the giftCardList where code contains UPDATED_CODE
        defaultGiftCardShouldNotBeFound("code.contains=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByCodeNotContainsSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where code does not contain DEFAULT_CODE
        defaultGiftCardShouldNotBeFound("code.doesNotContain=" + DEFAULT_CODE);

        // Get all the giftCardList where code does not contain UPDATED_CODE
        defaultGiftCardShouldBeFound("code.doesNotContain=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByBalanceIsEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where balance equals to DEFAULT_BALANCE
        defaultGiftCardShouldBeFound("balance.equals=" + DEFAULT_BALANCE);

        // Get all the giftCardList where balance equals to UPDATED_BALANCE
        defaultGiftCardShouldNotBeFound("balance.equals=" + UPDATED_BALANCE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByBalanceIsInShouldWork() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where balance in DEFAULT_BALANCE or UPDATED_BALANCE
        defaultGiftCardShouldBeFound("balance.in=" + DEFAULT_BALANCE + "," + UPDATED_BALANCE);

        // Get all the giftCardList where balance equals to UPDATED_BALANCE
        defaultGiftCardShouldNotBeFound("balance.in=" + UPDATED_BALANCE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByBalanceIsNullOrNotNull() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where balance is not null
        defaultGiftCardShouldBeFound("balance.specified=true");

        // Get all the giftCardList where balance is null
        defaultGiftCardShouldNotBeFound("balance.specified=false");
    }

    @Test
    @Transactional
    void getAllGiftCardsByBalanceIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where balance is greater than or equal to DEFAULT_BALANCE
        defaultGiftCardShouldBeFound("balance.greaterThanOrEqual=" + DEFAULT_BALANCE);

        // Get all the giftCardList where balance is greater than or equal to UPDATED_BALANCE
        defaultGiftCardShouldNotBeFound("balance.greaterThanOrEqual=" + UPDATED_BALANCE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByBalanceIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where balance is less than or equal to DEFAULT_BALANCE
        defaultGiftCardShouldBeFound("balance.lessThanOrEqual=" + DEFAULT_BALANCE);

        // Get all the giftCardList where balance is less than or equal to SMALLER_BALANCE
        defaultGiftCardShouldNotBeFound("balance.lessThanOrEqual=" + SMALLER_BALANCE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByBalanceIsLessThanSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where balance is less than DEFAULT_BALANCE
        defaultGiftCardShouldNotBeFound("balance.lessThan=" + DEFAULT_BALANCE);

        // Get all the giftCardList where balance is less than UPDATED_BALANCE
        defaultGiftCardShouldBeFound("balance.lessThan=" + UPDATED_BALANCE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByBalanceIsGreaterThanSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where balance is greater than DEFAULT_BALANCE
        defaultGiftCardShouldNotBeFound("balance.greaterThan=" + DEFAULT_BALANCE);

        // Get all the giftCardList where balance is greater than SMALLER_BALANCE
        defaultGiftCardShouldBeFound("balance.greaterThan=" + SMALLER_BALANCE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByOriginalAmountIsEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where originalAmount equals to DEFAULT_ORIGINAL_AMOUNT
        defaultGiftCardShouldBeFound("originalAmount.equals=" + DEFAULT_ORIGINAL_AMOUNT);

        // Get all the giftCardList where originalAmount equals to UPDATED_ORIGINAL_AMOUNT
        defaultGiftCardShouldNotBeFound("originalAmount.equals=" + UPDATED_ORIGINAL_AMOUNT);
    }

    @Test
    @Transactional
    void getAllGiftCardsByOriginalAmountIsInShouldWork() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where originalAmount in DEFAULT_ORIGINAL_AMOUNT or UPDATED_ORIGINAL_AMOUNT
        defaultGiftCardShouldBeFound("originalAmount.in=" + DEFAULT_ORIGINAL_AMOUNT + "," + UPDATED_ORIGINAL_AMOUNT);

        // Get all the giftCardList where originalAmount equals to UPDATED_ORIGINAL_AMOUNT
        defaultGiftCardShouldNotBeFound("originalAmount.in=" + UPDATED_ORIGINAL_AMOUNT);
    }

    @Test
    @Transactional
    void getAllGiftCardsByOriginalAmountIsNullOrNotNull() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where originalAmount is not null
        defaultGiftCardShouldBeFound("originalAmount.specified=true");

        // Get all the giftCardList where originalAmount is null
        defaultGiftCardShouldNotBeFound("originalAmount.specified=false");
    }

    @Test
    @Transactional
    void getAllGiftCardsByOriginalAmountIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where originalAmount is greater than or equal to DEFAULT_ORIGINAL_AMOUNT
        defaultGiftCardShouldBeFound("originalAmount.greaterThanOrEqual=" + DEFAULT_ORIGINAL_AMOUNT);

        // Get all the giftCardList where originalAmount is greater than or equal to UPDATED_ORIGINAL_AMOUNT
        defaultGiftCardShouldNotBeFound("originalAmount.greaterThanOrEqual=" + UPDATED_ORIGINAL_AMOUNT);
    }

    @Test
    @Transactional
    void getAllGiftCardsByOriginalAmountIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where originalAmount is less than or equal to DEFAULT_ORIGINAL_AMOUNT
        defaultGiftCardShouldBeFound("originalAmount.lessThanOrEqual=" + DEFAULT_ORIGINAL_AMOUNT);

        // Get all the giftCardList where originalAmount is less than or equal to SMALLER_ORIGINAL_AMOUNT
        defaultGiftCardShouldNotBeFound("originalAmount.lessThanOrEqual=" + SMALLER_ORIGINAL_AMOUNT);
    }

    @Test
    @Transactional
    void getAllGiftCardsByOriginalAmountIsLessThanSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where originalAmount is less than DEFAULT_ORIGINAL_AMOUNT
        defaultGiftCardShouldNotBeFound("originalAmount.lessThan=" + DEFAULT_ORIGINAL_AMOUNT);

        // Get all the giftCardList where originalAmount is less than UPDATED_ORIGINAL_AMOUNT
        defaultGiftCardShouldBeFound("originalAmount.lessThan=" + UPDATED_ORIGINAL_AMOUNT);
    }

    @Test
    @Transactional
    void getAllGiftCardsByOriginalAmountIsGreaterThanSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where originalAmount is greater than DEFAULT_ORIGINAL_AMOUNT
        defaultGiftCardShouldNotBeFound("originalAmount.greaterThan=" + DEFAULT_ORIGINAL_AMOUNT);

        // Get all the giftCardList where originalAmount is greater than SMALLER_ORIGINAL_AMOUNT
        defaultGiftCardShouldBeFound("originalAmount.greaterThan=" + SMALLER_ORIGINAL_AMOUNT);
    }

    @Test
    @Transactional
    void getAllGiftCardsByIssuedDateIsEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where issuedDate equals to DEFAULT_ISSUED_DATE
        defaultGiftCardShouldBeFound("issuedDate.equals=" + DEFAULT_ISSUED_DATE);

        // Get all the giftCardList where issuedDate equals to UPDATED_ISSUED_DATE
        defaultGiftCardShouldNotBeFound("issuedDate.equals=" + UPDATED_ISSUED_DATE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByIssuedDateIsInShouldWork() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where issuedDate in DEFAULT_ISSUED_DATE or UPDATED_ISSUED_DATE
        defaultGiftCardShouldBeFound("issuedDate.in=" + DEFAULT_ISSUED_DATE + "," + UPDATED_ISSUED_DATE);

        // Get all the giftCardList where issuedDate equals to UPDATED_ISSUED_DATE
        defaultGiftCardShouldNotBeFound("issuedDate.in=" + UPDATED_ISSUED_DATE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByIssuedDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where issuedDate is not null
        defaultGiftCardShouldBeFound("issuedDate.specified=true");

        // Get all the giftCardList where issuedDate is null
        defaultGiftCardShouldNotBeFound("issuedDate.specified=false");
    }

    @Test
    @Transactional
    void getAllGiftCardsByActivationDateIsEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where activationDate equals to DEFAULT_ACTIVATION_DATE
        defaultGiftCardShouldBeFound("activationDate.equals=" + DEFAULT_ACTIVATION_DATE);

        // Get all the giftCardList where activationDate equals to UPDATED_ACTIVATION_DATE
        defaultGiftCardShouldNotBeFound("activationDate.equals=" + UPDATED_ACTIVATION_DATE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByActivationDateIsInShouldWork() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where activationDate in DEFAULT_ACTIVATION_DATE or UPDATED_ACTIVATION_DATE
        defaultGiftCardShouldBeFound("activationDate.in=" + DEFAULT_ACTIVATION_DATE + "," + UPDATED_ACTIVATION_DATE);

        // Get all the giftCardList where activationDate equals to UPDATED_ACTIVATION_DATE
        defaultGiftCardShouldNotBeFound("activationDate.in=" + UPDATED_ACTIVATION_DATE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByActivationDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where activationDate is not null
        defaultGiftCardShouldBeFound("activationDate.specified=true");

        // Get all the giftCardList where activationDate is null
        defaultGiftCardShouldNotBeFound("activationDate.specified=false");
    }

    @Test
    @Transactional
    void getAllGiftCardsByExpiryDateIsEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where expiryDate equals to DEFAULT_EXPIRY_DATE
        defaultGiftCardShouldBeFound("expiryDate.equals=" + DEFAULT_EXPIRY_DATE);

        // Get all the giftCardList where expiryDate equals to UPDATED_EXPIRY_DATE
        defaultGiftCardShouldNotBeFound("expiryDate.equals=" + UPDATED_EXPIRY_DATE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByExpiryDateIsInShouldWork() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where expiryDate in DEFAULT_EXPIRY_DATE or UPDATED_EXPIRY_DATE
        defaultGiftCardShouldBeFound("expiryDate.in=" + DEFAULT_EXPIRY_DATE + "," + UPDATED_EXPIRY_DATE);

        // Get all the giftCardList where expiryDate equals to UPDATED_EXPIRY_DATE
        defaultGiftCardShouldNotBeFound("expiryDate.in=" + UPDATED_EXPIRY_DATE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByExpiryDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where expiryDate is not null
        defaultGiftCardShouldBeFound("expiryDate.specified=true");

        // Get all the giftCardList where expiryDate is null
        defaultGiftCardShouldNotBeFound("expiryDate.specified=false");
    }

    @Test
    @Transactional
    void getAllGiftCardsByExpiryDateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where expiryDate is greater than or equal to DEFAULT_EXPIRY_DATE
        defaultGiftCardShouldBeFound("expiryDate.greaterThanOrEqual=" + DEFAULT_EXPIRY_DATE);

        // Get all the giftCardList where expiryDate is greater than or equal to UPDATED_EXPIRY_DATE
        defaultGiftCardShouldNotBeFound("expiryDate.greaterThanOrEqual=" + UPDATED_EXPIRY_DATE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByExpiryDateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where expiryDate is less than or equal to DEFAULT_EXPIRY_DATE
        defaultGiftCardShouldBeFound("expiryDate.lessThanOrEqual=" + DEFAULT_EXPIRY_DATE);

        // Get all the giftCardList where expiryDate is less than or equal to SMALLER_EXPIRY_DATE
        defaultGiftCardShouldNotBeFound("expiryDate.lessThanOrEqual=" + SMALLER_EXPIRY_DATE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByExpiryDateIsLessThanSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where expiryDate is less than DEFAULT_EXPIRY_DATE
        defaultGiftCardShouldNotBeFound("expiryDate.lessThan=" + DEFAULT_EXPIRY_DATE);

        // Get all the giftCardList where expiryDate is less than UPDATED_EXPIRY_DATE
        defaultGiftCardShouldBeFound("expiryDate.lessThan=" + UPDATED_EXPIRY_DATE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByExpiryDateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where expiryDate is greater than DEFAULT_EXPIRY_DATE
        defaultGiftCardShouldNotBeFound("expiryDate.greaterThan=" + DEFAULT_EXPIRY_DATE);

        // Get all the giftCardList where expiryDate is greater than SMALLER_EXPIRY_DATE
        defaultGiftCardShouldBeFound("expiryDate.greaterThan=" + SMALLER_EXPIRY_DATE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByIsActiveIsEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where isActive equals to DEFAULT_IS_ACTIVE
        defaultGiftCardShouldBeFound("isActive.equals=" + DEFAULT_IS_ACTIVE);

        // Get all the giftCardList where isActive equals to UPDATED_IS_ACTIVE
        defaultGiftCardShouldNotBeFound("isActive.equals=" + UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByIsActiveIsInShouldWork() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where isActive in DEFAULT_IS_ACTIVE or UPDATED_IS_ACTIVE
        defaultGiftCardShouldBeFound("isActive.in=" + DEFAULT_IS_ACTIVE + "," + UPDATED_IS_ACTIVE);

        // Get all the giftCardList where isActive equals to UPDATED_IS_ACTIVE
        defaultGiftCardShouldNotBeFound("isActive.in=" + UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByIsActiveIsNullOrNotNull() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where isActive is not null
        defaultGiftCardShouldBeFound("isActive.specified=true");

        // Get all the giftCardList where isActive is null
        defaultGiftCardShouldNotBeFound("isActive.specified=false");
    }

    @Test
    @Transactional
    void getAllGiftCardsByRecipientEmailIsEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where recipientEmail equals to DEFAULT_RECIPIENT_EMAIL
        defaultGiftCardShouldBeFound("recipientEmail.equals=" + DEFAULT_RECIPIENT_EMAIL);

        // Get all the giftCardList where recipientEmail equals to UPDATED_RECIPIENT_EMAIL
        defaultGiftCardShouldNotBeFound("recipientEmail.equals=" + UPDATED_RECIPIENT_EMAIL);
    }

    @Test
    @Transactional
    void getAllGiftCardsByRecipientEmailIsInShouldWork() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where recipientEmail in DEFAULT_RECIPIENT_EMAIL or UPDATED_RECIPIENT_EMAIL
        defaultGiftCardShouldBeFound("recipientEmail.in=" + DEFAULT_RECIPIENT_EMAIL + "," + UPDATED_RECIPIENT_EMAIL);

        // Get all the giftCardList where recipientEmail equals to UPDATED_RECIPIENT_EMAIL
        defaultGiftCardShouldNotBeFound("recipientEmail.in=" + UPDATED_RECIPIENT_EMAIL);
    }

    @Test
    @Transactional
    void getAllGiftCardsByRecipientEmailIsNullOrNotNull() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where recipientEmail is not null
        defaultGiftCardShouldBeFound("recipientEmail.specified=true");

        // Get all the giftCardList where recipientEmail is null
        defaultGiftCardShouldNotBeFound("recipientEmail.specified=false");
    }

    @Test
    @Transactional
    void getAllGiftCardsByRecipientEmailContainsSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where recipientEmail contains DEFAULT_RECIPIENT_EMAIL
        defaultGiftCardShouldBeFound("recipientEmail.contains=" + DEFAULT_RECIPIENT_EMAIL);

        // Get all the giftCardList where recipientEmail contains UPDATED_RECIPIENT_EMAIL
        defaultGiftCardShouldNotBeFound("recipientEmail.contains=" + UPDATED_RECIPIENT_EMAIL);
    }

    @Test
    @Transactional
    void getAllGiftCardsByRecipientEmailNotContainsSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where recipientEmail does not contain DEFAULT_RECIPIENT_EMAIL
        defaultGiftCardShouldNotBeFound("recipientEmail.doesNotContain=" + DEFAULT_RECIPIENT_EMAIL);

        // Get all the giftCardList where recipientEmail does not contain UPDATED_RECIPIENT_EMAIL
        defaultGiftCardShouldBeFound("recipientEmail.doesNotContain=" + UPDATED_RECIPIENT_EMAIL);
    }

    @Test
    @Transactional
    void getAllGiftCardsByRecipientNameIsEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where recipientName equals to DEFAULT_RECIPIENT_NAME
        defaultGiftCardShouldBeFound("recipientName.equals=" + DEFAULT_RECIPIENT_NAME);

        // Get all the giftCardList where recipientName equals to UPDATED_RECIPIENT_NAME
        defaultGiftCardShouldNotBeFound("recipientName.equals=" + UPDATED_RECIPIENT_NAME);
    }

    @Test
    @Transactional
    void getAllGiftCardsByRecipientNameIsInShouldWork() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where recipientName in DEFAULT_RECIPIENT_NAME or UPDATED_RECIPIENT_NAME
        defaultGiftCardShouldBeFound("recipientName.in=" + DEFAULT_RECIPIENT_NAME + "," + UPDATED_RECIPIENT_NAME);

        // Get all the giftCardList where recipientName equals to UPDATED_RECIPIENT_NAME
        defaultGiftCardShouldNotBeFound("recipientName.in=" + UPDATED_RECIPIENT_NAME);
    }

    @Test
    @Transactional
    void getAllGiftCardsByRecipientNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where recipientName is not null
        defaultGiftCardShouldBeFound("recipientName.specified=true");

        // Get all the giftCardList where recipientName is null
        defaultGiftCardShouldNotBeFound("recipientName.specified=false");
    }

    @Test
    @Transactional
    void getAllGiftCardsByRecipientNameContainsSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where recipientName contains DEFAULT_RECIPIENT_NAME
        defaultGiftCardShouldBeFound("recipientName.contains=" + DEFAULT_RECIPIENT_NAME);

        // Get all the giftCardList where recipientName contains UPDATED_RECIPIENT_NAME
        defaultGiftCardShouldNotBeFound("recipientName.contains=" + UPDATED_RECIPIENT_NAME);
    }

    @Test
    @Transactional
    void getAllGiftCardsByRecipientNameNotContainsSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where recipientName does not contain DEFAULT_RECIPIENT_NAME
        defaultGiftCardShouldNotBeFound("recipientName.doesNotContain=" + DEFAULT_RECIPIENT_NAME);

        // Get all the giftCardList where recipientName does not contain UPDATED_RECIPIENT_NAME
        defaultGiftCardShouldBeFound("recipientName.doesNotContain=" + UPDATED_RECIPIENT_NAME);
    }

    @Test
    @Transactional
    void getAllGiftCardsByRecipientPhoneIsEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where recipientPhone equals to DEFAULT_RECIPIENT_PHONE
        defaultGiftCardShouldBeFound("recipientPhone.equals=" + DEFAULT_RECIPIENT_PHONE);

        // Get all the giftCardList where recipientPhone equals to UPDATED_RECIPIENT_PHONE
        defaultGiftCardShouldNotBeFound("recipientPhone.equals=" + UPDATED_RECIPIENT_PHONE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByRecipientPhoneIsInShouldWork() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where recipientPhone in DEFAULT_RECIPIENT_PHONE or UPDATED_RECIPIENT_PHONE
        defaultGiftCardShouldBeFound("recipientPhone.in=" + DEFAULT_RECIPIENT_PHONE + "," + UPDATED_RECIPIENT_PHONE);

        // Get all the giftCardList where recipientPhone equals to UPDATED_RECIPIENT_PHONE
        defaultGiftCardShouldNotBeFound("recipientPhone.in=" + UPDATED_RECIPIENT_PHONE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByRecipientPhoneIsNullOrNotNull() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where recipientPhone is not null
        defaultGiftCardShouldBeFound("recipientPhone.specified=true");

        // Get all the giftCardList where recipientPhone is null
        defaultGiftCardShouldNotBeFound("recipientPhone.specified=false");
    }

    @Test
    @Transactional
    void getAllGiftCardsByRecipientPhoneContainsSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where recipientPhone contains DEFAULT_RECIPIENT_PHONE
        defaultGiftCardShouldBeFound("recipientPhone.contains=" + DEFAULT_RECIPIENT_PHONE);

        // Get all the giftCardList where recipientPhone contains UPDATED_RECIPIENT_PHONE
        defaultGiftCardShouldNotBeFound("recipientPhone.contains=" + UPDATED_RECIPIENT_PHONE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByRecipientPhoneNotContainsSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where recipientPhone does not contain DEFAULT_RECIPIENT_PHONE
        defaultGiftCardShouldNotBeFound("recipientPhone.doesNotContain=" + DEFAULT_RECIPIENT_PHONE);

        // Get all the giftCardList where recipientPhone does not contain UPDATED_RECIPIENT_PHONE
        defaultGiftCardShouldBeFound("recipientPhone.doesNotContain=" + UPDATED_RECIPIENT_PHONE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByMessageIsEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where message equals to DEFAULT_MESSAGE
        defaultGiftCardShouldBeFound("message.equals=" + DEFAULT_MESSAGE);

        // Get all the giftCardList where message equals to UPDATED_MESSAGE
        defaultGiftCardShouldNotBeFound("message.equals=" + UPDATED_MESSAGE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByMessageIsInShouldWork() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where message in DEFAULT_MESSAGE or UPDATED_MESSAGE
        defaultGiftCardShouldBeFound("message.in=" + DEFAULT_MESSAGE + "," + UPDATED_MESSAGE);

        // Get all the giftCardList where message equals to UPDATED_MESSAGE
        defaultGiftCardShouldNotBeFound("message.in=" + UPDATED_MESSAGE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByMessageIsNullOrNotNull() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where message is not null
        defaultGiftCardShouldBeFound("message.specified=true");

        // Get all the giftCardList where message is null
        defaultGiftCardShouldNotBeFound("message.specified=false");
    }

    @Test
    @Transactional
    void getAllGiftCardsByMessageContainsSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where message contains DEFAULT_MESSAGE
        defaultGiftCardShouldBeFound("message.contains=" + DEFAULT_MESSAGE);

        // Get all the giftCardList where message contains UPDATED_MESSAGE
        defaultGiftCardShouldNotBeFound("message.contains=" + UPDATED_MESSAGE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByMessageNotContainsSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where message does not contain DEFAULT_MESSAGE
        defaultGiftCardShouldNotBeFound("message.doesNotContain=" + DEFAULT_MESSAGE);

        // Get all the giftCardList where message does not contain UPDATED_MESSAGE
        defaultGiftCardShouldBeFound("message.doesNotContain=" + UPDATED_MESSAGE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByPurchaserEmailIsEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where purchaserEmail equals to DEFAULT_PURCHASER_EMAIL
        defaultGiftCardShouldBeFound("purchaserEmail.equals=" + DEFAULT_PURCHASER_EMAIL);

        // Get all the giftCardList where purchaserEmail equals to UPDATED_PURCHASER_EMAIL
        defaultGiftCardShouldNotBeFound("purchaserEmail.equals=" + UPDATED_PURCHASER_EMAIL);
    }

    @Test
    @Transactional
    void getAllGiftCardsByPurchaserEmailIsInShouldWork() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where purchaserEmail in DEFAULT_PURCHASER_EMAIL or UPDATED_PURCHASER_EMAIL
        defaultGiftCardShouldBeFound("purchaserEmail.in=" + DEFAULT_PURCHASER_EMAIL + "," + UPDATED_PURCHASER_EMAIL);

        // Get all the giftCardList where purchaserEmail equals to UPDATED_PURCHASER_EMAIL
        defaultGiftCardShouldNotBeFound("purchaserEmail.in=" + UPDATED_PURCHASER_EMAIL);
    }

    @Test
    @Transactional
    void getAllGiftCardsByPurchaserEmailIsNullOrNotNull() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where purchaserEmail is not null
        defaultGiftCardShouldBeFound("purchaserEmail.specified=true");

        // Get all the giftCardList where purchaserEmail is null
        defaultGiftCardShouldNotBeFound("purchaserEmail.specified=false");
    }

    @Test
    @Transactional
    void getAllGiftCardsByPurchaserEmailContainsSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where purchaserEmail contains DEFAULT_PURCHASER_EMAIL
        defaultGiftCardShouldBeFound("purchaserEmail.contains=" + DEFAULT_PURCHASER_EMAIL);

        // Get all the giftCardList where purchaserEmail contains UPDATED_PURCHASER_EMAIL
        defaultGiftCardShouldNotBeFound("purchaserEmail.contains=" + UPDATED_PURCHASER_EMAIL);
    }

    @Test
    @Transactional
    void getAllGiftCardsByPurchaserEmailNotContainsSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where purchaserEmail does not contain DEFAULT_PURCHASER_EMAIL
        defaultGiftCardShouldNotBeFound("purchaserEmail.doesNotContain=" + DEFAULT_PURCHASER_EMAIL);

        // Get all the giftCardList where purchaserEmail does not contain UPDATED_PURCHASER_EMAIL
        defaultGiftCardShouldBeFound("purchaserEmail.doesNotContain=" + UPDATED_PURCHASER_EMAIL);
    }

    @Test
    @Transactional
    void getAllGiftCardsByPurchaserNameIsEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where purchaserName equals to DEFAULT_PURCHASER_NAME
        defaultGiftCardShouldBeFound("purchaserName.equals=" + DEFAULT_PURCHASER_NAME);

        // Get all the giftCardList where purchaserName equals to UPDATED_PURCHASER_NAME
        defaultGiftCardShouldNotBeFound("purchaserName.equals=" + UPDATED_PURCHASER_NAME);
    }

    @Test
    @Transactional
    void getAllGiftCardsByPurchaserNameIsInShouldWork() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where purchaserName in DEFAULT_PURCHASER_NAME or UPDATED_PURCHASER_NAME
        defaultGiftCardShouldBeFound("purchaserName.in=" + DEFAULT_PURCHASER_NAME + "," + UPDATED_PURCHASER_NAME);

        // Get all the giftCardList where purchaserName equals to UPDATED_PURCHASER_NAME
        defaultGiftCardShouldNotBeFound("purchaserName.in=" + UPDATED_PURCHASER_NAME);
    }

    @Test
    @Transactional
    void getAllGiftCardsByPurchaserNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where purchaserName is not null
        defaultGiftCardShouldBeFound("purchaserName.specified=true");

        // Get all the giftCardList where purchaserName is null
        defaultGiftCardShouldNotBeFound("purchaserName.specified=false");
    }

    @Test
    @Transactional
    void getAllGiftCardsByPurchaserNameContainsSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where purchaserName contains DEFAULT_PURCHASER_NAME
        defaultGiftCardShouldBeFound("purchaserName.contains=" + DEFAULT_PURCHASER_NAME);

        // Get all the giftCardList where purchaserName contains UPDATED_PURCHASER_NAME
        defaultGiftCardShouldNotBeFound("purchaserName.contains=" + UPDATED_PURCHASER_NAME);
    }

    @Test
    @Transactional
    void getAllGiftCardsByPurchaserNameNotContainsSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where purchaserName does not contain DEFAULT_PURCHASER_NAME
        defaultGiftCardShouldNotBeFound("purchaserName.doesNotContain=" + DEFAULT_PURCHASER_NAME);

        // Get all the giftCardList where purchaserName does not contain UPDATED_PURCHASER_NAME
        defaultGiftCardShouldBeFound("purchaserName.doesNotContain=" + UPDATED_PURCHASER_NAME);
    }

    @Test
    @Transactional
    void getAllGiftCardsByPurchaserPhoneIsEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where purchaserPhone equals to DEFAULT_PURCHASER_PHONE
        defaultGiftCardShouldBeFound("purchaserPhone.equals=" + DEFAULT_PURCHASER_PHONE);

        // Get all the giftCardList where purchaserPhone equals to UPDATED_PURCHASER_PHONE
        defaultGiftCardShouldNotBeFound("purchaserPhone.equals=" + UPDATED_PURCHASER_PHONE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByPurchaserPhoneIsInShouldWork() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where purchaserPhone in DEFAULT_PURCHASER_PHONE or UPDATED_PURCHASER_PHONE
        defaultGiftCardShouldBeFound("purchaserPhone.in=" + DEFAULT_PURCHASER_PHONE + "," + UPDATED_PURCHASER_PHONE);

        // Get all the giftCardList where purchaserPhone equals to UPDATED_PURCHASER_PHONE
        defaultGiftCardShouldNotBeFound("purchaserPhone.in=" + UPDATED_PURCHASER_PHONE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByPurchaserPhoneIsNullOrNotNull() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where purchaserPhone is not null
        defaultGiftCardShouldBeFound("purchaserPhone.specified=true");

        // Get all the giftCardList where purchaserPhone is null
        defaultGiftCardShouldNotBeFound("purchaserPhone.specified=false");
    }

    @Test
    @Transactional
    void getAllGiftCardsByPurchaserPhoneContainsSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where purchaserPhone contains DEFAULT_PURCHASER_PHONE
        defaultGiftCardShouldBeFound("purchaserPhone.contains=" + DEFAULT_PURCHASER_PHONE);

        // Get all the giftCardList where purchaserPhone contains UPDATED_PURCHASER_PHONE
        defaultGiftCardShouldNotBeFound("purchaserPhone.contains=" + UPDATED_PURCHASER_PHONE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByPurchaserPhoneNotContainsSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where purchaserPhone does not contain DEFAULT_PURCHASER_PHONE
        defaultGiftCardShouldNotBeFound("purchaserPhone.doesNotContain=" + DEFAULT_PURCHASER_PHONE);

        // Get all the giftCardList where purchaserPhone does not contain UPDATED_PURCHASER_PHONE
        defaultGiftCardShouldBeFound("purchaserPhone.doesNotContain=" + UPDATED_PURCHASER_PHONE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByDeliveryMethodIsEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where deliveryMethod equals to DEFAULT_DELIVERY_METHOD
        defaultGiftCardShouldBeFound("deliveryMethod.equals=" + DEFAULT_DELIVERY_METHOD);

        // Get all the giftCardList where deliveryMethod equals to UPDATED_DELIVERY_METHOD
        defaultGiftCardShouldNotBeFound("deliveryMethod.equals=" + UPDATED_DELIVERY_METHOD);
    }

    @Test
    @Transactional
    void getAllGiftCardsByDeliveryMethodIsInShouldWork() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where deliveryMethod in DEFAULT_DELIVERY_METHOD or UPDATED_DELIVERY_METHOD
        defaultGiftCardShouldBeFound("deliveryMethod.in=" + DEFAULT_DELIVERY_METHOD + "," + UPDATED_DELIVERY_METHOD);

        // Get all the giftCardList where deliveryMethod equals to UPDATED_DELIVERY_METHOD
        defaultGiftCardShouldNotBeFound("deliveryMethod.in=" + UPDATED_DELIVERY_METHOD);
    }

    @Test
    @Transactional
    void getAllGiftCardsByDeliveryMethodIsNullOrNotNull() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where deliveryMethod is not null
        defaultGiftCardShouldBeFound("deliveryMethod.specified=true");

        // Get all the giftCardList where deliveryMethod is null
        defaultGiftCardShouldNotBeFound("deliveryMethod.specified=false");
    }

    @Test
    @Transactional
    void getAllGiftCardsByScheduledDeliveryDateIsEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where scheduledDeliveryDate equals to DEFAULT_SCHEDULED_DELIVERY_DATE
        defaultGiftCardShouldBeFound("scheduledDeliveryDate.equals=" + DEFAULT_SCHEDULED_DELIVERY_DATE);

        // Get all the giftCardList where scheduledDeliveryDate equals to UPDATED_SCHEDULED_DELIVERY_DATE
        defaultGiftCardShouldNotBeFound("scheduledDeliveryDate.equals=" + UPDATED_SCHEDULED_DELIVERY_DATE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByScheduledDeliveryDateIsInShouldWork() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where scheduledDeliveryDate in DEFAULT_SCHEDULED_DELIVERY_DATE or UPDATED_SCHEDULED_DELIVERY_DATE
        defaultGiftCardShouldBeFound("scheduledDeliveryDate.in=" + DEFAULT_SCHEDULED_DELIVERY_DATE + "," + UPDATED_SCHEDULED_DELIVERY_DATE);

        // Get all the giftCardList where scheduledDeliveryDate equals to UPDATED_SCHEDULED_DELIVERY_DATE
        defaultGiftCardShouldNotBeFound("scheduledDeliveryDate.in=" + UPDATED_SCHEDULED_DELIVERY_DATE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByScheduledDeliveryDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where scheduledDeliveryDate is not null
        defaultGiftCardShouldBeFound("scheduledDeliveryDate.specified=true");

        // Get all the giftCardList where scheduledDeliveryDate is null
        defaultGiftCardShouldNotBeFound("scheduledDeliveryDate.specified=false");
    }

    @Test
    @Transactional
    void getAllGiftCardsByScheduledDeliveryDateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where scheduledDeliveryDate is greater than or equal to DEFAULT_SCHEDULED_DELIVERY_DATE
        defaultGiftCardShouldBeFound("scheduledDeliveryDate.greaterThanOrEqual=" + DEFAULT_SCHEDULED_DELIVERY_DATE);

        // Get all the giftCardList where scheduledDeliveryDate is greater than or equal to UPDATED_SCHEDULED_DELIVERY_DATE
        defaultGiftCardShouldNotBeFound("scheduledDeliveryDate.greaterThanOrEqual=" + UPDATED_SCHEDULED_DELIVERY_DATE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByScheduledDeliveryDateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where scheduledDeliveryDate is less than or equal to DEFAULT_SCHEDULED_DELIVERY_DATE
        defaultGiftCardShouldBeFound("scheduledDeliveryDate.lessThanOrEqual=" + DEFAULT_SCHEDULED_DELIVERY_DATE);

        // Get all the giftCardList where scheduledDeliveryDate is less than or equal to SMALLER_SCHEDULED_DELIVERY_DATE
        defaultGiftCardShouldNotBeFound("scheduledDeliveryDate.lessThanOrEqual=" + SMALLER_SCHEDULED_DELIVERY_DATE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByScheduledDeliveryDateIsLessThanSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where scheduledDeliveryDate is less than DEFAULT_SCHEDULED_DELIVERY_DATE
        defaultGiftCardShouldNotBeFound("scheduledDeliveryDate.lessThan=" + DEFAULT_SCHEDULED_DELIVERY_DATE);

        // Get all the giftCardList where scheduledDeliveryDate is less than UPDATED_SCHEDULED_DELIVERY_DATE
        defaultGiftCardShouldBeFound("scheduledDeliveryDate.lessThan=" + UPDATED_SCHEDULED_DELIVERY_DATE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByScheduledDeliveryDateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where scheduledDeliveryDate is greater than DEFAULT_SCHEDULED_DELIVERY_DATE
        defaultGiftCardShouldNotBeFound("scheduledDeliveryDate.greaterThan=" + DEFAULT_SCHEDULED_DELIVERY_DATE);

        // Get all the giftCardList where scheduledDeliveryDate is greater than SMALLER_SCHEDULED_DELIVERY_DATE
        defaultGiftCardShouldBeFound("scheduledDeliveryDate.greaterThan=" + SMALLER_SCHEDULED_DELIVERY_DATE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByIsDeliveredIsEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where isDelivered equals to DEFAULT_IS_DELIVERED
        defaultGiftCardShouldBeFound("isDelivered.equals=" + DEFAULT_IS_DELIVERED);

        // Get all the giftCardList where isDelivered equals to UPDATED_IS_DELIVERED
        defaultGiftCardShouldNotBeFound("isDelivered.equals=" + UPDATED_IS_DELIVERED);
    }

    @Test
    @Transactional
    void getAllGiftCardsByIsDeliveredIsInShouldWork() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where isDelivered in DEFAULT_IS_DELIVERED or UPDATED_IS_DELIVERED
        defaultGiftCardShouldBeFound("isDelivered.in=" + DEFAULT_IS_DELIVERED + "," + UPDATED_IS_DELIVERED);

        // Get all the giftCardList where isDelivered equals to UPDATED_IS_DELIVERED
        defaultGiftCardShouldNotBeFound("isDelivered.in=" + UPDATED_IS_DELIVERED);
    }

    @Test
    @Transactional
    void getAllGiftCardsByIsDeliveredIsNullOrNotNull() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where isDelivered is not null
        defaultGiftCardShouldBeFound("isDelivered.specified=true");

        // Get all the giftCardList where isDelivered is null
        defaultGiftCardShouldNotBeFound("isDelivered.specified=false");
    }

    @Test
    @Transactional
    void getAllGiftCardsByDeliveredAtIsEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where deliveredAt equals to DEFAULT_DELIVERED_AT
        defaultGiftCardShouldBeFound("deliveredAt.equals=" + DEFAULT_DELIVERED_AT);

        // Get all the giftCardList where deliveredAt equals to UPDATED_DELIVERED_AT
        defaultGiftCardShouldNotBeFound("deliveredAt.equals=" + UPDATED_DELIVERED_AT);
    }

    @Test
    @Transactional
    void getAllGiftCardsByDeliveredAtIsInShouldWork() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where deliveredAt in DEFAULT_DELIVERED_AT or UPDATED_DELIVERED_AT
        defaultGiftCardShouldBeFound("deliveredAt.in=" + DEFAULT_DELIVERED_AT + "," + UPDATED_DELIVERED_AT);

        // Get all the giftCardList where deliveredAt equals to UPDATED_DELIVERED_AT
        defaultGiftCardShouldNotBeFound("deliveredAt.in=" + UPDATED_DELIVERED_AT);
    }

    @Test
    @Transactional
    void getAllGiftCardsByDeliveredAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where deliveredAt is not null
        defaultGiftCardShouldBeFound("deliveredAt.specified=true");

        // Get all the giftCardList where deliveredAt is null
        defaultGiftCardShouldNotBeFound("deliveredAt.specified=false");
    }

    @Test
    @Transactional
    void getAllGiftCardsByLastUsedAtIsEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where lastUsedAt equals to DEFAULT_LAST_USED_AT
        defaultGiftCardShouldBeFound("lastUsedAt.equals=" + DEFAULT_LAST_USED_AT);

        // Get all the giftCardList where lastUsedAt equals to UPDATED_LAST_USED_AT
        defaultGiftCardShouldNotBeFound("lastUsedAt.equals=" + UPDATED_LAST_USED_AT);
    }

    @Test
    @Transactional
    void getAllGiftCardsByLastUsedAtIsInShouldWork() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where lastUsedAt in DEFAULT_LAST_USED_AT or UPDATED_LAST_USED_AT
        defaultGiftCardShouldBeFound("lastUsedAt.in=" + DEFAULT_LAST_USED_AT + "," + UPDATED_LAST_USED_AT);

        // Get all the giftCardList where lastUsedAt equals to UPDATED_LAST_USED_AT
        defaultGiftCardShouldNotBeFound("lastUsedAt.in=" + UPDATED_LAST_USED_AT);
    }

    @Test
    @Transactional
    void getAllGiftCardsByLastUsedAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where lastUsedAt is not null
        defaultGiftCardShouldBeFound("lastUsedAt.specified=true");

        // Get all the giftCardList where lastUsedAt is null
        defaultGiftCardShouldNotBeFound("lastUsedAt.specified=false");
    }

    @Test
    @Transactional
    void getAllGiftCardsByUsageCountIsEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where usageCount equals to DEFAULT_USAGE_COUNT
        defaultGiftCardShouldBeFound("usageCount.equals=" + DEFAULT_USAGE_COUNT);

        // Get all the giftCardList where usageCount equals to UPDATED_USAGE_COUNT
        defaultGiftCardShouldNotBeFound("usageCount.equals=" + UPDATED_USAGE_COUNT);
    }

    @Test
    @Transactional
    void getAllGiftCardsByUsageCountIsInShouldWork() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where usageCount in DEFAULT_USAGE_COUNT or UPDATED_USAGE_COUNT
        defaultGiftCardShouldBeFound("usageCount.in=" + DEFAULT_USAGE_COUNT + "," + UPDATED_USAGE_COUNT);

        // Get all the giftCardList where usageCount equals to UPDATED_USAGE_COUNT
        defaultGiftCardShouldNotBeFound("usageCount.in=" + UPDATED_USAGE_COUNT);
    }

    @Test
    @Transactional
    void getAllGiftCardsByUsageCountIsNullOrNotNull() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where usageCount is not null
        defaultGiftCardShouldBeFound("usageCount.specified=true");

        // Get all the giftCardList where usageCount is null
        defaultGiftCardShouldNotBeFound("usageCount.specified=false");
    }

    @Test
    @Transactional
    void getAllGiftCardsByUsageCountIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where usageCount is greater than or equal to DEFAULT_USAGE_COUNT
        defaultGiftCardShouldBeFound("usageCount.greaterThanOrEqual=" + DEFAULT_USAGE_COUNT);

        // Get all the giftCardList where usageCount is greater than or equal to UPDATED_USAGE_COUNT
        defaultGiftCardShouldNotBeFound("usageCount.greaterThanOrEqual=" + UPDATED_USAGE_COUNT);
    }

    @Test
    @Transactional
    void getAllGiftCardsByUsageCountIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where usageCount is less than or equal to DEFAULT_USAGE_COUNT
        defaultGiftCardShouldBeFound("usageCount.lessThanOrEqual=" + DEFAULT_USAGE_COUNT);

        // Get all the giftCardList where usageCount is less than or equal to SMALLER_USAGE_COUNT
        defaultGiftCardShouldNotBeFound("usageCount.lessThanOrEqual=" + SMALLER_USAGE_COUNT);
    }

    @Test
    @Transactional
    void getAllGiftCardsByUsageCountIsLessThanSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where usageCount is less than DEFAULT_USAGE_COUNT
        defaultGiftCardShouldNotBeFound("usageCount.lessThan=" + DEFAULT_USAGE_COUNT);

        // Get all the giftCardList where usageCount is less than UPDATED_USAGE_COUNT
        defaultGiftCardShouldBeFound("usageCount.lessThan=" + UPDATED_USAGE_COUNT);
    }

    @Test
    @Transactional
    void getAllGiftCardsByUsageCountIsGreaterThanSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where usageCount is greater than DEFAULT_USAGE_COUNT
        defaultGiftCardShouldNotBeFound("usageCount.greaterThan=" + DEFAULT_USAGE_COUNT);

        // Get all the giftCardList where usageCount is greater than SMALLER_USAGE_COUNT
        defaultGiftCardShouldBeFound("usageCount.greaterThan=" + SMALLER_USAGE_COUNT);
    }

    @Test
    @Transactional
    void getAllGiftCardsByPinIsEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where pin equals to DEFAULT_PIN
        defaultGiftCardShouldBeFound("pin.equals=" + DEFAULT_PIN);

        // Get all the giftCardList where pin equals to UPDATED_PIN
        defaultGiftCardShouldNotBeFound("pin.equals=" + UPDATED_PIN);
    }

    @Test
    @Transactional
    void getAllGiftCardsByPinIsInShouldWork() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where pin in DEFAULT_PIN or UPDATED_PIN
        defaultGiftCardShouldBeFound("pin.in=" + DEFAULT_PIN + "," + UPDATED_PIN);

        // Get all the giftCardList where pin equals to UPDATED_PIN
        defaultGiftCardShouldNotBeFound("pin.in=" + UPDATED_PIN);
    }

    @Test
    @Transactional
    void getAllGiftCardsByPinIsNullOrNotNull() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where pin is not null
        defaultGiftCardShouldBeFound("pin.specified=true");

        // Get all the giftCardList where pin is null
        defaultGiftCardShouldNotBeFound("pin.specified=false");
    }

    @Test
    @Transactional
    void getAllGiftCardsByPinContainsSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where pin contains DEFAULT_PIN
        defaultGiftCardShouldBeFound("pin.contains=" + DEFAULT_PIN);

        // Get all the giftCardList where pin contains UPDATED_PIN
        defaultGiftCardShouldNotBeFound("pin.contains=" + UPDATED_PIN);
    }

    @Test
    @Transactional
    void getAllGiftCardsByPinNotContainsSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where pin does not contain DEFAULT_PIN
        defaultGiftCardShouldNotBeFound("pin.doesNotContain=" + DEFAULT_PIN);

        // Get all the giftCardList where pin does not contain UPDATED_PIN
        defaultGiftCardShouldBeFound("pin.doesNotContain=" + UPDATED_PIN);
    }

    @Test
    @Transactional
    void getAllGiftCardsByIsRedeemableIsEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where isRedeemable equals to DEFAULT_IS_REDEEMABLE
        defaultGiftCardShouldBeFound("isRedeemable.equals=" + DEFAULT_IS_REDEEMABLE);

        // Get all the giftCardList where isRedeemable equals to UPDATED_IS_REDEEMABLE
        defaultGiftCardShouldNotBeFound("isRedeemable.equals=" + UPDATED_IS_REDEEMABLE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByIsRedeemableIsInShouldWork() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where isRedeemable in DEFAULT_IS_REDEEMABLE or UPDATED_IS_REDEEMABLE
        defaultGiftCardShouldBeFound("isRedeemable.in=" + DEFAULT_IS_REDEEMABLE + "," + UPDATED_IS_REDEEMABLE);

        // Get all the giftCardList where isRedeemable equals to UPDATED_IS_REDEEMABLE
        defaultGiftCardShouldNotBeFound("isRedeemable.in=" + UPDATED_IS_REDEEMABLE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByIsRedeemableIsNullOrNotNull() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where isRedeemable is not null
        defaultGiftCardShouldBeFound("isRedeemable.specified=true");

        // Get all the giftCardList where isRedeemable is null
        defaultGiftCardShouldNotBeFound("isRedeemable.specified=false");
    }

    @Test
    @Transactional
    void getAllGiftCardsByRestrictedCategoriesIsEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where restrictedCategories equals to DEFAULT_RESTRICTED_CATEGORIES
        defaultGiftCardShouldBeFound("restrictedCategories.equals=" + DEFAULT_RESTRICTED_CATEGORIES);

        // Get all the giftCardList where restrictedCategories equals to UPDATED_RESTRICTED_CATEGORIES
        defaultGiftCardShouldNotBeFound("restrictedCategories.equals=" + UPDATED_RESTRICTED_CATEGORIES);
    }

    @Test
    @Transactional
    void getAllGiftCardsByRestrictedCategoriesIsInShouldWork() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where restrictedCategories in DEFAULT_RESTRICTED_CATEGORIES or UPDATED_RESTRICTED_CATEGORIES
        defaultGiftCardShouldBeFound("restrictedCategories.in=" + DEFAULT_RESTRICTED_CATEGORIES + "," + UPDATED_RESTRICTED_CATEGORIES);

        // Get all the giftCardList where restrictedCategories equals to UPDATED_RESTRICTED_CATEGORIES
        defaultGiftCardShouldNotBeFound("restrictedCategories.in=" + UPDATED_RESTRICTED_CATEGORIES);
    }

    @Test
    @Transactional
    void getAllGiftCardsByRestrictedCategoriesIsNullOrNotNull() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where restrictedCategories is not null
        defaultGiftCardShouldBeFound("restrictedCategories.specified=true");

        // Get all the giftCardList where restrictedCategories is null
        defaultGiftCardShouldNotBeFound("restrictedCategories.specified=false");
    }

    @Test
    @Transactional
    void getAllGiftCardsByRestrictedCategoriesContainsSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where restrictedCategories contains DEFAULT_RESTRICTED_CATEGORIES
        defaultGiftCardShouldBeFound("restrictedCategories.contains=" + DEFAULT_RESTRICTED_CATEGORIES);

        // Get all the giftCardList where restrictedCategories contains UPDATED_RESTRICTED_CATEGORIES
        defaultGiftCardShouldNotBeFound("restrictedCategories.contains=" + UPDATED_RESTRICTED_CATEGORIES);
    }

    @Test
    @Transactional
    void getAllGiftCardsByRestrictedCategoriesNotContainsSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where restrictedCategories does not contain DEFAULT_RESTRICTED_CATEGORIES
        defaultGiftCardShouldNotBeFound("restrictedCategories.doesNotContain=" + DEFAULT_RESTRICTED_CATEGORIES);

        // Get all the giftCardList where restrictedCategories does not contain UPDATED_RESTRICTED_CATEGORIES
        defaultGiftCardShouldBeFound("restrictedCategories.doesNotContain=" + UPDATED_RESTRICTED_CATEGORIES);
    }

    @Test
    @Transactional
    void getAllGiftCardsByMinimumOrderValueIsEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where minimumOrderValue equals to DEFAULT_MINIMUM_ORDER_VALUE
        defaultGiftCardShouldBeFound("minimumOrderValue.equals=" + DEFAULT_MINIMUM_ORDER_VALUE);

        // Get all the giftCardList where minimumOrderValue equals to UPDATED_MINIMUM_ORDER_VALUE
        defaultGiftCardShouldNotBeFound("minimumOrderValue.equals=" + UPDATED_MINIMUM_ORDER_VALUE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByMinimumOrderValueIsInShouldWork() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where minimumOrderValue in DEFAULT_MINIMUM_ORDER_VALUE or UPDATED_MINIMUM_ORDER_VALUE
        defaultGiftCardShouldBeFound("minimumOrderValue.in=" + DEFAULT_MINIMUM_ORDER_VALUE + "," + UPDATED_MINIMUM_ORDER_VALUE);

        // Get all the giftCardList where minimumOrderValue equals to UPDATED_MINIMUM_ORDER_VALUE
        defaultGiftCardShouldNotBeFound("minimumOrderValue.in=" + UPDATED_MINIMUM_ORDER_VALUE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByMinimumOrderValueIsNullOrNotNull() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where minimumOrderValue is not null
        defaultGiftCardShouldBeFound("minimumOrderValue.specified=true");

        // Get all the giftCardList where minimumOrderValue is null
        defaultGiftCardShouldNotBeFound("minimumOrderValue.specified=false");
    }

    @Test
    @Transactional
    void getAllGiftCardsByMinimumOrderValueIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where minimumOrderValue is greater than or equal to DEFAULT_MINIMUM_ORDER_VALUE
        defaultGiftCardShouldBeFound("minimumOrderValue.greaterThanOrEqual=" + DEFAULT_MINIMUM_ORDER_VALUE);

        // Get all the giftCardList where minimumOrderValue is greater than or equal to UPDATED_MINIMUM_ORDER_VALUE
        defaultGiftCardShouldNotBeFound("minimumOrderValue.greaterThanOrEqual=" + UPDATED_MINIMUM_ORDER_VALUE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByMinimumOrderValueIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where minimumOrderValue is less than or equal to DEFAULT_MINIMUM_ORDER_VALUE
        defaultGiftCardShouldBeFound("minimumOrderValue.lessThanOrEqual=" + DEFAULT_MINIMUM_ORDER_VALUE);

        // Get all the giftCardList where minimumOrderValue is less than or equal to SMALLER_MINIMUM_ORDER_VALUE
        defaultGiftCardShouldNotBeFound("minimumOrderValue.lessThanOrEqual=" + SMALLER_MINIMUM_ORDER_VALUE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByMinimumOrderValueIsLessThanSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where minimumOrderValue is less than DEFAULT_MINIMUM_ORDER_VALUE
        defaultGiftCardShouldNotBeFound("minimumOrderValue.lessThan=" + DEFAULT_MINIMUM_ORDER_VALUE);

        // Get all the giftCardList where minimumOrderValue is less than UPDATED_MINIMUM_ORDER_VALUE
        defaultGiftCardShouldBeFound("minimumOrderValue.lessThan=" + UPDATED_MINIMUM_ORDER_VALUE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByMinimumOrderValueIsGreaterThanSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where minimumOrderValue is greater than DEFAULT_MINIMUM_ORDER_VALUE
        defaultGiftCardShouldNotBeFound("minimumOrderValue.greaterThan=" + DEFAULT_MINIMUM_ORDER_VALUE);

        // Get all the giftCardList where minimumOrderValue is greater than SMALLER_MINIMUM_ORDER_VALUE
        defaultGiftCardShouldBeFound("minimumOrderValue.greaterThan=" + SMALLER_MINIMUM_ORDER_VALUE);
    }

    @Test
    @Transactional
    void getAllGiftCardsByCreatedAtIsEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where createdAt equals to DEFAULT_CREATED_AT
        defaultGiftCardShouldBeFound("createdAt.equals=" + DEFAULT_CREATED_AT);

        // Get all the giftCardList where createdAt equals to UPDATED_CREATED_AT
        defaultGiftCardShouldNotBeFound("createdAt.equals=" + UPDATED_CREATED_AT);
    }

    @Test
    @Transactional
    void getAllGiftCardsByCreatedAtIsInShouldWork() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where createdAt in DEFAULT_CREATED_AT or UPDATED_CREATED_AT
        defaultGiftCardShouldBeFound("createdAt.in=" + DEFAULT_CREATED_AT + "," + UPDATED_CREATED_AT);

        // Get all the giftCardList where createdAt equals to UPDATED_CREATED_AT
        defaultGiftCardShouldNotBeFound("createdAt.in=" + UPDATED_CREATED_AT);
    }

    @Test
    @Transactional
    void getAllGiftCardsByCreatedAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where createdAt is not null
        defaultGiftCardShouldBeFound("createdAt.specified=true");

        // Get all the giftCardList where createdAt is null
        defaultGiftCardShouldNotBeFound("createdAt.specified=false");
    }

    @Test
    @Transactional
    void getAllGiftCardsByUpdatedAtIsEqualToSomething() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where updatedAt equals to DEFAULT_UPDATED_AT
        defaultGiftCardShouldBeFound("updatedAt.equals=" + DEFAULT_UPDATED_AT);

        // Get all the giftCardList where updatedAt equals to UPDATED_UPDATED_AT
        defaultGiftCardShouldNotBeFound("updatedAt.equals=" + UPDATED_UPDATED_AT);
    }

    @Test
    @Transactional
    void getAllGiftCardsByUpdatedAtIsInShouldWork() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where updatedAt in DEFAULT_UPDATED_AT or UPDATED_UPDATED_AT
        defaultGiftCardShouldBeFound("updatedAt.in=" + DEFAULT_UPDATED_AT + "," + UPDATED_UPDATED_AT);

        // Get all the giftCardList where updatedAt equals to UPDATED_UPDATED_AT
        defaultGiftCardShouldNotBeFound("updatedAt.in=" + UPDATED_UPDATED_AT);
    }

    @Test
    @Transactional
    void getAllGiftCardsByUpdatedAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        // Get all the giftCardList where updatedAt is not null
        defaultGiftCardShouldBeFound("updatedAt.specified=true");

        // Get all the giftCardList where updatedAt is null
        defaultGiftCardShouldNotBeFound("updatedAt.specified=false");
    }

    @Test
    @Transactional
    void getAllGiftCardsByTransactionsIsEqualToSomething() throws Exception {
        GiftCardTransaction transactions;
        if (TestUtil.findAll(em, GiftCardTransaction.class).isEmpty()) {
            giftCardRepository.saveAndFlush(giftCard);
            transactions = GiftCardTransactionResourceIT.createEntity(em);
        } else {
            transactions = TestUtil.findAll(em, GiftCardTransaction.class).get(0);
        }
        em.persist(transactions);
        em.flush();
        giftCard.addTransactions(transactions);
        giftCardRepository.saveAndFlush(giftCard);
        Long transactionsId = transactions.getId();

        // Get all the giftCardList where transactions equals to transactionsId
        defaultGiftCardShouldBeFound("transactionsId.equals=" + transactionsId);

        // Get all the giftCardList where transactions equals to (transactionsId + 1)
        defaultGiftCardShouldNotBeFound("transactionsId.equals=" + (transactionsId + 1));
    }

    @Test
    @Transactional
    void getAllGiftCardsByDesignIsEqualToSomething() throws Exception {
        GiftCardDesign design;
        if (TestUtil.findAll(em, GiftCardDesign.class).isEmpty()) {
            giftCardRepository.saveAndFlush(giftCard);
            design = GiftCardDesignResourceIT.createEntity(em);
        } else {
            design = TestUtil.findAll(em, GiftCardDesign.class).get(0);
        }
        em.persist(design);
        em.flush();
        giftCard.addDesign(design);
        giftCardRepository.saveAndFlush(giftCard);
        Long designId = design.getId();

        // Get all the giftCardList where design equals to designId
        defaultGiftCardShouldBeFound("designId.equals=" + designId);

        // Get all the giftCardList where design equals to (designId + 1)
        defaultGiftCardShouldNotBeFound("designId.equals=" + (designId + 1));
    }

    @Test
    @Transactional
    void getAllGiftCardsByPurchaserIsEqualToSomething() throws Exception {
        UserProfile purchaser;
        if (TestUtil.findAll(em, UserProfile.class).isEmpty()) {
            giftCardRepository.saveAndFlush(giftCard);
            purchaser = UserProfileResourceIT.createEntity(em);
        } else {
            purchaser = TestUtil.findAll(em, UserProfile.class).get(0);
        }
        em.persist(purchaser);
        em.flush();
        giftCard.setPurchaser(purchaser);
        giftCardRepository.saveAndFlush(giftCard);
        Long purchaserId = purchaser.getId();

        // Get all the giftCardList where purchaser equals to purchaserId
        defaultGiftCardShouldBeFound("purchaserId.equals=" + purchaserId);

        // Get all the giftCardList where purchaser equals to (purchaserId + 1)
        defaultGiftCardShouldNotBeFound("purchaserId.equals=" + (purchaserId + 1));
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultGiftCardShouldBeFound(String filter) throws Exception {
        restGiftCardMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(giftCard.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].balance").value(hasItem(sameNumber(DEFAULT_BALANCE))))
            .andExpect(jsonPath("$.[*].originalAmount").value(hasItem(sameNumber(DEFAULT_ORIGINAL_AMOUNT))))
            .andExpect(jsonPath("$.[*].issuedDate").value(hasItem(DEFAULT_ISSUED_DATE.toString())))
            .andExpect(jsonPath("$.[*].activationDate").value(hasItem(DEFAULT_ACTIVATION_DATE.toString())))
            .andExpect(jsonPath("$.[*].expiryDate").value(hasItem(DEFAULT_EXPIRY_DATE.toString())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].recipientEmail").value(hasItem(DEFAULT_RECIPIENT_EMAIL)))
            .andExpect(jsonPath("$.[*].recipientName").value(hasItem(DEFAULT_RECIPIENT_NAME)))
            .andExpect(jsonPath("$.[*].recipientPhone").value(hasItem(DEFAULT_RECIPIENT_PHONE)))
            .andExpect(jsonPath("$.[*].message").value(hasItem(DEFAULT_MESSAGE)))
            .andExpect(jsonPath("$.[*].purchaserEmail").value(hasItem(DEFAULT_PURCHASER_EMAIL)))
            .andExpect(jsonPath("$.[*].purchaserName").value(hasItem(DEFAULT_PURCHASER_NAME)))
            .andExpect(jsonPath("$.[*].purchaserPhone").value(hasItem(DEFAULT_PURCHASER_PHONE)))
            .andExpect(jsonPath("$.[*].deliveryMethod").value(hasItem(DEFAULT_DELIVERY_METHOD.toString())))
            .andExpect(jsonPath("$.[*].scheduledDeliveryDate").value(hasItem(DEFAULT_SCHEDULED_DELIVERY_DATE.toString())))
            .andExpect(jsonPath("$.[*].isDelivered").value(hasItem(DEFAULT_IS_DELIVERED.booleanValue())))
            .andExpect(jsonPath("$.[*].deliveredAt").value(hasItem(DEFAULT_DELIVERED_AT.toString())))
            .andExpect(jsonPath("$.[*].lastUsedAt").value(hasItem(DEFAULT_LAST_USED_AT.toString())))
            .andExpect(jsonPath("$.[*].usageCount").value(hasItem(DEFAULT_USAGE_COUNT)))
            .andExpect(jsonPath("$.[*].pin").value(hasItem(DEFAULT_PIN)))
            .andExpect(jsonPath("$.[*].isRedeemable").value(hasItem(DEFAULT_IS_REDEEMABLE.booleanValue())))
            .andExpect(jsonPath("$.[*].restrictedCategories").value(hasItem(DEFAULT_RESTRICTED_CATEGORIES)))
            .andExpect(jsonPath("$.[*].minimumOrderValue").value(hasItem(sameNumber(DEFAULT_MINIMUM_ORDER_VALUE))))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())))
            .andExpect(jsonPath("$.[*].updatedAt").value(hasItem(DEFAULT_UPDATED_AT.toString())));

        // Check, that the count call also returns 1
        restGiftCardMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultGiftCardShouldNotBeFound(String filter) throws Exception {
        restGiftCardMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restGiftCardMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingGiftCard() throws Exception {
        // Get the giftCard
        restGiftCardMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingGiftCard() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        int databaseSizeBeforeUpdate = giftCardRepository.findAll().size();
        giftCardSearchRepository.save(giftCard);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardSearchRepository.findAll());

        // Update the giftCard
        GiftCard updatedGiftCard = giftCardRepository.findById(giftCard.getId()).get();
        // Disconnect from session so that the updates on updatedGiftCard are not directly saved in db
        em.detach(updatedGiftCard);
        updatedGiftCard
            .code(UPDATED_CODE)
            .balance(UPDATED_BALANCE)
            .originalAmount(UPDATED_ORIGINAL_AMOUNT)
            .issuedDate(UPDATED_ISSUED_DATE)
            .activationDate(UPDATED_ACTIVATION_DATE)
            .expiryDate(UPDATED_EXPIRY_DATE)
            .isActive(UPDATED_IS_ACTIVE)
            .recipientEmail(UPDATED_RECIPIENT_EMAIL)
            .recipientName(UPDATED_RECIPIENT_NAME)
            .recipientPhone(UPDATED_RECIPIENT_PHONE)
            .message(UPDATED_MESSAGE)
            .purchaserEmail(UPDATED_PURCHASER_EMAIL)
            .purchaserName(UPDATED_PURCHASER_NAME)
            .purchaserPhone(UPDATED_PURCHASER_PHONE)
            .deliveryMethod(UPDATED_DELIVERY_METHOD)
            .scheduledDeliveryDate(UPDATED_SCHEDULED_DELIVERY_DATE)
            .isDelivered(UPDATED_IS_DELIVERED)
            .deliveredAt(UPDATED_DELIVERED_AT)
            .lastUsedAt(UPDATED_LAST_USED_AT)
            .usageCount(UPDATED_USAGE_COUNT)
            .pin(UPDATED_PIN)
            .isRedeemable(UPDATED_IS_REDEEMABLE)
            .restrictedCategories(UPDATED_RESTRICTED_CATEGORIES)
            .minimumOrderValue(UPDATED_MINIMUM_ORDER_VALUE)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT);
        GiftCardDTO giftCardDTO = giftCardMapper.toDto(updatedGiftCard);

        restGiftCardMockMvc
            .perform(
                put(ENTITY_API_URL_ID, giftCardDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(giftCardDTO))
            )
            .andExpect(status().isOk());

        // Validate the GiftCard in the database
        List<GiftCard> giftCardList = giftCardRepository.findAll();
        assertThat(giftCardList).hasSize(databaseSizeBeforeUpdate);
        GiftCard testGiftCard = giftCardList.get(giftCardList.size() - 1);
        assertThat(testGiftCard.getCode()).isEqualTo(UPDATED_CODE);
        assertThat(testGiftCard.getBalance()).isEqualByComparingTo(UPDATED_BALANCE);
        assertThat(testGiftCard.getOriginalAmount()).isEqualByComparingTo(UPDATED_ORIGINAL_AMOUNT);
        assertThat(testGiftCard.getIssuedDate()).isEqualTo(UPDATED_ISSUED_DATE);
        assertThat(testGiftCard.getActivationDate()).isEqualTo(UPDATED_ACTIVATION_DATE);
        assertThat(testGiftCard.getExpiryDate()).isEqualTo(UPDATED_EXPIRY_DATE);
        assertThat(testGiftCard.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testGiftCard.getRecipientEmail()).isEqualTo(UPDATED_RECIPIENT_EMAIL);
        assertThat(testGiftCard.getRecipientName()).isEqualTo(UPDATED_RECIPIENT_NAME);
        assertThat(testGiftCard.getRecipientPhone()).isEqualTo(UPDATED_RECIPIENT_PHONE);
        assertThat(testGiftCard.getMessage()).isEqualTo(UPDATED_MESSAGE);
        assertThat(testGiftCard.getPurchaserEmail()).isEqualTo(UPDATED_PURCHASER_EMAIL);
        assertThat(testGiftCard.getPurchaserName()).isEqualTo(UPDATED_PURCHASER_NAME);
        assertThat(testGiftCard.getPurchaserPhone()).isEqualTo(UPDATED_PURCHASER_PHONE);
        assertThat(testGiftCard.getDeliveryMethod()).isEqualTo(UPDATED_DELIVERY_METHOD);
        assertThat(testGiftCard.getScheduledDeliveryDate()).isEqualTo(UPDATED_SCHEDULED_DELIVERY_DATE);
        assertThat(testGiftCard.getIsDelivered()).isEqualTo(UPDATED_IS_DELIVERED);
        assertThat(testGiftCard.getDeliveredAt()).isEqualTo(UPDATED_DELIVERED_AT);
        assertThat(testGiftCard.getLastUsedAt()).isEqualTo(UPDATED_LAST_USED_AT);
        assertThat(testGiftCard.getUsageCount()).isEqualTo(UPDATED_USAGE_COUNT);
        assertThat(testGiftCard.getPin()).isEqualTo(UPDATED_PIN);
        assertThat(testGiftCard.getIsRedeemable()).isEqualTo(UPDATED_IS_REDEEMABLE);
        assertThat(testGiftCard.getRestrictedCategories()).isEqualTo(UPDATED_RESTRICTED_CATEGORIES);
        assertThat(testGiftCard.getMinimumOrderValue()).isEqualByComparingTo(UPDATED_MINIMUM_ORDER_VALUE);
        assertThat(testGiftCard.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
        assertThat(testGiftCard.getUpdatedAt()).isEqualTo(UPDATED_UPDATED_AT);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<GiftCard> giftCardSearchList = IterableUtils.toList(giftCardSearchRepository.findAll());
                GiftCard testGiftCardSearch = giftCardSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testGiftCardSearch.getCode()).isEqualTo(UPDATED_CODE);
                assertThat(testGiftCardSearch.getBalance()).isEqualByComparingTo(UPDATED_BALANCE);
                assertThat(testGiftCardSearch.getOriginalAmount()).isEqualByComparingTo(UPDATED_ORIGINAL_AMOUNT);
                assertThat(testGiftCardSearch.getIssuedDate()).isEqualTo(UPDATED_ISSUED_DATE);
                assertThat(testGiftCardSearch.getActivationDate()).isEqualTo(UPDATED_ACTIVATION_DATE);
                assertThat(testGiftCardSearch.getExpiryDate()).isEqualTo(UPDATED_EXPIRY_DATE);
                assertThat(testGiftCardSearch.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
                assertThat(testGiftCardSearch.getRecipientEmail()).isEqualTo(UPDATED_RECIPIENT_EMAIL);
                assertThat(testGiftCardSearch.getRecipientName()).isEqualTo(UPDATED_RECIPIENT_NAME);
                assertThat(testGiftCardSearch.getRecipientPhone()).isEqualTo(UPDATED_RECIPIENT_PHONE);
                assertThat(testGiftCardSearch.getMessage()).isEqualTo(UPDATED_MESSAGE);
                assertThat(testGiftCardSearch.getPurchaserEmail()).isEqualTo(UPDATED_PURCHASER_EMAIL);
                assertThat(testGiftCardSearch.getPurchaserName()).isEqualTo(UPDATED_PURCHASER_NAME);
                assertThat(testGiftCardSearch.getPurchaserPhone()).isEqualTo(UPDATED_PURCHASER_PHONE);
                assertThat(testGiftCardSearch.getDeliveryMethod()).isEqualTo(UPDATED_DELIVERY_METHOD);
                assertThat(testGiftCardSearch.getScheduledDeliveryDate()).isEqualTo(UPDATED_SCHEDULED_DELIVERY_DATE);
                assertThat(testGiftCardSearch.getIsDelivered()).isEqualTo(UPDATED_IS_DELIVERED);
                assertThat(testGiftCardSearch.getDeliveredAt()).isEqualTo(UPDATED_DELIVERED_AT);
                assertThat(testGiftCardSearch.getLastUsedAt()).isEqualTo(UPDATED_LAST_USED_AT);
                assertThat(testGiftCardSearch.getUsageCount()).isEqualTo(UPDATED_USAGE_COUNT);
                assertThat(testGiftCardSearch.getPin()).isEqualTo(UPDATED_PIN);
                assertThat(testGiftCardSearch.getIsRedeemable()).isEqualTo(UPDATED_IS_REDEEMABLE);
                assertThat(testGiftCardSearch.getRestrictedCategories()).isEqualTo(UPDATED_RESTRICTED_CATEGORIES);
                assertThat(testGiftCardSearch.getMinimumOrderValue()).isEqualByComparingTo(UPDATED_MINIMUM_ORDER_VALUE);
                assertThat(testGiftCardSearch.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
                assertThat(testGiftCardSearch.getUpdatedAt()).isEqualTo(UPDATED_UPDATED_AT);
            });
    }

    @Test
    @Transactional
    void putNonExistingGiftCard() throws Exception {
        int databaseSizeBeforeUpdate = giftCardRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
        giftCard.setId(count.incrementAndGet());

        // Create the GiftCard
        GiftCardDTO giftCardDTO = giftCardMapper.toDto(giftCard);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restGiftCardMockMvc
            .perform(
                put(ENTITY_API_URL_ID, giftCardDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(giftCardDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GiftCard in the database
        List<GiftCard> giftCardList = giftCardRepository.findAll();
        assertThat(giftCardList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchGiftCard() throws Exception {
        int databaseSizeBeforeUpdate = giftCardRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
        giftCard.setId(count.incrementAndGet());

        // Create the GiftCard
        GiftCardDTO giftCardDTO = giftCardMapper.toDto(giftCard);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGiftCardMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(giftCardDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GiftCard in the database
        List<GiftCard> giftCardList = giftCardRepository.findAll();
        assertThat(giftCardList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamGiftCard() throws Exception {
        int databaseSizeBeforeUpdate = giftCardRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
        giftCard.setId(count.incrementAndGet());

        // Create the GiftCard
        GiftCardDTO giftCardDTO = giftCardMapper.toDto(giftCard);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGiftCardMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(giftCardDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the GiftCard in the database
        List<GiftCard> giftCardList = giftCardRepository.findAll();
        assertThat(giftCardList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateGiftCardWithPatch() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        int databaseSizeBeforeUpdate = giftCardRepository.findAll().size();

        // Update the giftCard using partial update
        GiftCard partialUpdatedGiftCard = new GiftCard();
        partialUpdatedGiftCard.setId(giftCard.getId());

        partialUpdatedGiftCard
            .code(UPDATED_CODE)
            .originalAmount(UPDATED_ORIGINAL_AMOUNT)
            .issuedDate(UPDATED_ISSUED_DATE)
            .activationDate(UPDATED_ACTIVATION_DATE)
            .isActive(UPDATED_IS_ACTIVE)
            .recipientName(UPDATED_RECIPIENT_NAME)
            .message(UPDATED_MESSAGE)
            .purchaserEmail(UPDATED_PURCHASER_EMAIL)
            .purchaserName(UPDATED_PURCHASER_NAME)
            .isDelivered(UPDATED_IS_DELIVERED)
            .deliveredAt(UPDATED_DELIVERED_AT)
            .lastUsedAt(UPDATED_LAST_USED_AT)
            .usageCount(UPDATED_USAGE_COUNT)
            .restrictedCategories(UPDATED_RESTRICTED_CATEGORIES)
            .createdAt(UPDATED_CREATED_AT);

        restGiftCardMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedGiftCard.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedGiftCard))
            )
            .andExpect(status().isOk());

        // Validate the GiftCard in the database
        List<GiftCard> giftCardList = giftCardRepository.findAll();
        assertThat(giftCardList).hasSize(databaseSizeBeforeUpdate);
        GiftCard testGiftCard = giftCardList.get(giftCardList.size() - 1);
        assertThat(testGiftCard.getCode()).isEqualTo(UPDATED_CODE);
        assertThat(testGiftCard.getBalance()).isEqualByComparingTo(DEFAULT_BALANCE);
        assertThat(testGiftCard.getOriginalAmount()).isEqualByComparingTo(UPDATED_ORIGINAL_AMOUNT);
        assertThat(testGiftCard.getIssuedDate()).isEqualTo(UPDATED_ISSUED_DATE);
        assertThat(testGiftCard.getActivationDate()).isEqualTo(UPDATED_ACTIVATION_DATE);
        assertThat(testGiftCard.getExpiryDate()).isEqualTo(DEFAULT_EXPIRY_DATE);
        assertThat(testGiftCard.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testGiftCard.getRecipientEmail()).isEqualTo(DEFAULT_RECIPIENT_EMAIL);
        assertThat(testGiftCard.getRecipientName()).isEqualTo(UPDATED_RECIPIENT_NAME);
        assertThat(testGiftCard.getRecipientPhone()).isEqualTo(DEFAULT_RECIPIENT_PHONE);
        assertThat(testGiftCard.getMessage()).isEqualTo(UPDATED_MESSAGE);
        assertThat(testGiftCard.getPurchaserEmail()).isEqualTo(UPDATED_PURCHASER_EMAIL);
        assertThat(testGiftCard.getPurchaserName()).isEqualTo(UPDATED_PURCHASER_NAME);
        assertThat(testGiftCard.getPurchaserPhone()).isEqualTo(DEFAULT_PURCHASER_PHONE);
        assertThat(testGiftCard.getDeliveryMethod()).isEqualTo(DEFAULT_DELIVERY_METHOD);
        assertThat(testGiftCard.getScheduledDeliveryDate()).isEqualTo(DEFAULT_SCHEDULED_DELIVERY_DATE);
        assertThat(testGiftCard.getIsDelivered()).isEqualTo(UPDATED_IS_DELIVERED);
        assertThat(testGiftCard.getDeliveredAt()).isEqualTo(UPDATED_DELIVERED_AT);
        assertThat(testGiftCard.getLastUsedAt()).isEqualTo(UPDATED_LAST_USED_AT);
        assertThat(testGiftCard.getUsageCount()).isEqualTo(UPDATED_USAGE_COUNT);
        assertThat(testGiftCard.getPin()).isEqualTo(DEFAULT_PIN);
        assertThat(testGiftCard.getIsRedeemable()).isEqualTo(DEFAULT_IS_REDEEMABLE);
        assertThat(testGiftCard.getRestrictedCategories()).isEqualTo(UPDATED_RESTRICTED_CATEGORIES);
        assertThat(testGiftCard.getMinimumOrderValue()).isEqualByComparingTo(DEFAULT_MINIMUM_ORDER_VALUE);
        assertThat(testGiftCard.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
        assertThat(testGiftCard.getUpdatedAt()).isEqualTo(DEFAULT_UPDATED_AT);
    }

    @Test
    @Transactional
    void fullUpdateGiftCardWithPatch() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);

        int databaseSizeBeforeUpdate = giftCardRepository.findAll().size();

        // Update the giftCard using partial update
        GiftCard partialUpdatedGiftCard = new GiftCard();
        partialUpdatedGiftCard.setId(giftCard.getId());

        partialUpdatedGiftCard
            .code(UPDATED_CODE)
            .balance(UPDATED_BALANCE)
            .originalAmount(UPDATED_ORIGINAL_AMOUNT)
            .issuedDate(UPDATED_ISSUED_DATE)
            .activationDate(UPDATED_ACTIVATION_DATE)
            .expiryDate(UPDATED_EXPIRY_DATE)
            .isActive(UPDATED_IS_ACTIVE)
            .recipientEmail(UPDATED_RECIPIENT_EMAIL)
            .recipientName(UPDATED_RECIPIENT_NAME)
            .recipientPhone(UPDATED_RECIPIENT_PHONE)
            .message(UPDATED_MESSAGE)
            .purchaserEmail(UPDATED_PURCHASER_EMAIL)
            .purchaserName(UPDATED_PURCHASER_NAME)
            .purchaserPhone(UPDATED_PURCHASER_PHONE)
            .deliveryMethod(UPDATED_DELIVERY_METHOD)
            .scheduledDeliveryDate(UPDATED_SCHEDULED_DELIVERY_DATE)
            .isDelivered(UPDATED_IS_DELIVERED)
            .deliveredAt(UPDATED_DELIVERED_AT)
            .lastUsedAt(UPDATED_LAST_USED_AT)
            .usageCount(UPDATED_USAGE_COUNT)
            .pin(UPDATED_PIN)
            .isRedeemable(UPDATED_IS_REDEEMABLE)
            .restrictedCategories(UPDATED_RESTRICTED_CATEGORIES)
            .minimumOrderValue(UPDATED_MINIMUM_ORDER_VALUE)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT);

        restGiftCardMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedGiftCard.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedGiftCard))
            )
            .andExpect(status().isOk());

        // Validate the GiftCard in the database
        List<GiftCard> giftCardList = giftCardRepository.findAll();
        assertThat(giftCardList).hasSize(databaseSizeBeforeUpdate);
        GiftCard testGiftCard = giftCardList.get(giftCardList.size() - 1);
        assertThat(testGiftCard.getCode()).isEqualTo(UPDATED_CODE);
        assertThat(testGiftCard.getBalance()).isEqualByComparingTo(UPDATED_BALANCE);
        assertThat(testGiftCard.getOriginalAmount()).isEqualByComparingTo(UPDATED_ORIGINAL_AMOUNT);
        assertThat(testGiftCard.getIssuedDate()).isEqualTo(UPDATED_ISSUED_DATE);
        assertThat(testGiftCard.getActivationDate()).isEqualTo(UPDATED_ACTIVATION_DATE);
        assertThat(testGiftCard.getExpiryDate()).isEqualTo(UPDATED_EXPIRY_DATE);
        assertThat(testGiftCard.getIsActive()).isEqualTo(UPDATED_IS_ACTIVE);
        assertThat(testGiftCard.getRecipientEmail()).isEqualTo(UPDATED_RECIPIENT_EMAIL);
        assertThat(testGiftCard.getRecipientName()).isEqualTo(UPDATED_RECIPIENT_NAME);
        assertThat(testGiftCard.getRecipientPhone()).isEqualTo(UPDATED_RECIPIENT_PHONE);
        assertThat(testGiftCard.getMessage()).isEqualTo(UPDATED_MESSAGE);
        assertThat(testGiftCard.getPurchaserEmail()).isEqualTo(UPDATED_PURCHASER_EMAIL);
        assertThat(testGiftCard.getPurchaserName()).isEqualTo(UPDATED_PURCHASER_NAME);
        assertThat(testGiftCard.getPurchaserPhone()).isEqualTo(UPDATED_PURCHASER_PHONE);
        assertThat(testGiftCard.getDeliveryMethod()).isEqualTo(UPDATED_DELIVERY_METHOD);
        assertThat(testGiftCard.getScheduledDeliveryDate()).isEqualTo(UPDATED_SCHEDULED_DELIVERY_DATE);
        assertThat(testGiftCard.getIsDelivered()).isEqualTo(UPDATED_IS_DELIVERED);
        assertThat(testGiftCard.getDeliveredAt()).isEqualTo(UPDATED_DELIVERED_AT);
        assertThat(testGiftCard.getLastUsedAt()).isEqualTo(UPDATED_LAST_USED_AT);
        assertThat(testGiftCard.getUsageCount()).isEqualTo(UPDATED_USAGE_COUNT);
        assertThat(testGiftCard.getPin()).isEqualTo(UPDATED_PIN);
        assertThat(testGiftCard.getIsRedeemable()).isEqualTo(UPDATED_IS_REDEEMABLE);
        assertThat(testGiftCard.getRestrictedCategories()).isEqualTo(UPDATED_RESTRICTED_CATEGORIES);
        assertThat(testGiftCard.getMinimumOrderValue()).isEqualByComparingTo(UPDATED_MINIMUM_ORDER_VALUE);
        assertThat(testGiftCard.getCreatedAt()).isEqualTo(UPDATED_CREATED_AT);
        assertThat(testGiftCard.getUpdatedAt()).isEqualTo(UPDATED_UPDATED_AT);
    }

    @Test
    @Transactional
    void patchNonExistingGiftCard() throws Exception {
        int databaseSizeBeforeUpdate = giftCardRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
        giftCard.setId(count.incrementAndGet());

        // Create the GiftCard
        GiftCardDTO giftCardDTO = giftCardMapper.toDto(giftCard);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restGiftCardMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, giftCardDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(giftCardDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GiftCard in the database
        List<GiftCard> giftCardList = giftCardRepository.findAll();
        assertThat(giftCardList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchGiftCard() throws Exception {
        int databaseSizeBeforeUpdate = giftCardRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
        giftCard.setId(count.incrementAndGet());

        // Create the GiftCard
        GiftCardDTO giftCardDTO = giftCardMapper.toDto(giftCard);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGiftCardMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(giftCardDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GiftCard in the database
        List<GiftCard> giftCardList = giftCardRepository.findAll();
        assertThat(giftCardList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamGiftCard() throws Exception {
        int databaseSizeBeforeUpdate = giftCardRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
        giftCard.setId(count.incrementAndGet());

        // Create the GiftCard
        GiftCardDTO giftCardDTO = giftCardMapper.toDto(giftCard);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGiftCardMockMvc
            .perform(
                patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(TestUtil.convertObjectToJsonBytes(giftCardDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the GiftCard in the database
        List<GiftCard> giftCardList = giftCardRepository.findAll();
        assertThat(giftCardList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteGiftCard() throws Exception {
        // Initialize the database
        giftCardRepository.saveAndFlush(giftCard);
        giftCardRepository.save(giftCard);
        giftCardSearchRepository.save(giftCard);

        int databaseSizeBeforeDelete = giftCardRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the giftCard
        restGiftCardMockMvc
            .perform(delete(ENTITY_API_URL_ID, giftCard.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<GiftCard> giftCardList = giftCardRepository.findAll();
        assertThat(giftCardList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchGiftCard() throws Exception {
        // Initialize the database
        giftCard = giftCardRepository.saveAndFlush(giftCard);
        giftCardSearchRepository.save(giftCard);

        // Search the giftCard
        restGiftCardMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + giftCard.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(giftCard.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].balance").value(hasItem(sameNumber(DEFAULT_BALANCE))))
            .andExpect(jsonPath("$.[*].originalAmount").value(hasItem(sameNumber(DEFAULT_ORIGINAL_AMOUNT))))
            .andExpect(jsonPath("$.[*].issuedDate").value(hasItem(DEFAULT_ISSUED_DATE.toString())))
            .andExpect(jsonPath("$.[*].activationDate").value(hasItem(DEFAULT_ACTIVATION_DATE.toString())))
            .andExpect(jsonPath("$.[*].expiryDate").value(hasItem(DEFAULT_EXPIRY_DATE.toString())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE.booleanValue())))
            .andExpect(jsonPath("$.[*].recipientEmail").value(hasItem(DEFAULT_RECIPIENT_EMAIL)))
            .andExpect(jsonPath("$.[*].recipientName").value(hasItem(DEFAULT_RECIPIENT_NAME)))
            .andExpect(jsonPath("$.[*].recipientPhone").value(hasItem(DEFAULT_RECIPIENT_PHONE)))
            .andExpect(jsonPath("$.[*].message").value(hasItem(DEFAULT_MESSAGE)))
            .andExpect(jsonPath("$.[*].purchaserEmail").value(hasItem(DEFAULT_PURCHASER_EMAIL)))
            .andExpect(jsonPath("$.[*].purchaserName").value(hasItem(DEFAULT_PURCHASER_NAME)))
            .andExpect(jsonPath("$.[*].purchaserPhone").value(hasItem(DEFAULT_PURCHASER_PHONE)))
            .andExpect(jsonPath("$.[*].deliveryMethod").value(hasItem(DEFAULT_DELIVERY_METHOD.toString())))
            .andExpect(jsonPath("$.[*].scheduledDeliveryDate").value(hasItem(DEFAULT_SCHEDULED_DELIVERY_DATE.toString())))
            .andExpect(jsonPath("$.[*].isDelivered").value(hasItem(DEFAULT_IS_DELIVERED.booleanValue())))
            .andExpect(jsonPath("$.[*].deliveredAt").value(hasItem(DEFAULT_DELIVERED_AT.toString())))
            .andExpect(jsonPath("$.[*].lastUsedAt").value(hasItem(DEFAULT_LAST_USED_AT.toString())))
            .andExpect(jsonPath("$.[*].usageCount").value(hasItem(DEFAULT_USAGE_COUNT)))
            .andExpect(jsonPath("$.[*].pin").value(hasItem(DEFAULT_PIN)))
            .andExpect(jsonPath("$.[*].isRedeemable").value(hasItem(DEFAULT_IS_REDEEMABLE.booleanValue())))
            .andExpect(jsonPath("$.[*].restrictedCategories").value(hasItem(DEFAULT_RESTRICTED_CATEGORIES)))
            .andExpect(jsonPath("$.[*].minimumOrderValue").value(hasItem(sameNumber(DEFAULT_MINIMUM_ORDER_VALUE))))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())))
            .andExpect(jsonPath("$.[*].updatedAt").value(hasItem(DEFAULT_UPDATED_AT.toString())));
    }
}
