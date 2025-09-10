package com.ecom.web.rest;

import static com.ecom.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.GiftCardTransaction;
import com.ecom.domain.enumeration.GiftCardTransactionType;
import com.ecom.repository.GiftCardTransactionRepository;
import com.ecom.repository.search.GiftCardTransactionSearchRepository;
import com.ecom.service.dto.GiftCardTransactionDTO;
import com.ecom.service.mapper.GiftCardTransactionMapper;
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

/**
 * Integration tests for the {@link GiftCardTransactionResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class GiftCardTransactionResourceIT {

    private static final GiftCardTransactionType DEFAULT_TRANSACTION_TYPE = GiftCardTransactionType.PURCHASE;
    private static final GiftCardTransactionType UPDATED_TRANSACTION_TYPE = GiftCardTransactionType.REDEMPTION;

    private static final BigDecimal DEFAULT_AMOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_AMOUNT = new BigDecimal(1);

    private static final BigDecimal DEFAULT_BALANCE_AFTER = new BigDecimal(0);
    private static final BigDecimal UPDATED_BALANCE_AFTER = new BigDecimal(1);

    private static final Instant DEFAULT_TRANSACTION_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_TRANSACTION_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final String DEFAULT_REFERENCE_NUMBER = "AAAAAAAAAA";
    private static final String UPDATED_REFERENCE_NUMBER = "BBBBBBBBBB";

    private static final String DEFAULT_NOTES = "AAAAAAAAAA";
    private static final String UPDATED_NOTES = "BBBBBBBBBB";

    private static final String DEFAULT_REVERSAL_REASON = "AAAAAAAAAA";
    private static final String UPDATED_REVERSAL_REASON = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_REVERSED = false;
    private static final Boolean UPDATED_IS_REVERSED = true;

    private static final Instant DEFAULT_REVERSED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_REVERSED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_AUTHORIZATION_CODE = "AAAAAAAAAA";
    private static final String UPDATED_AUTHORIZATION_CODE = "BBBBBBBBBB";

    private static final String DEFAULT_MERCHANT_REFERENCE = "AAAAAAAAAA";
    private static final String UPDATED_MERCHANT_REFERENCE = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/gift-card-transactions";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/gift-card-transactions";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private GiftCardTransactionRepository giftCardTransactionRepository;

    @Autowired
    private GiftCardTransactionMapper giftCardTransactionMapper;

    @Autowired
    private GiftCardTransactionSearchRepository giftCardTransactionSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restGiftCardTransactionMockMvc;

    private GiftCardTransaction giftCardTransaction;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static GiftCardTransaction createEntity(EntityManager em) {
        GiftCardTransaction giftCardTransaction = new GiftCardTransaction()
            .transactionType(DEFAULT_TRANSACTION_TYPE)
            .amount(DEFAULT_AMOUNT)
            .balanceAfter(DEFAULT_BALANCE_AFTER)
            .transactionDate(DEFAULT_TRANSACTION_DATE)
            .description(DEFAULT_DESCRIPTION)
            .referenceNumber(DEFAULT_REFERENCE_NUMBER)
            .notes(DEFAULT_NOTES)
            .reversalReason(DEFAULT_REVERSAL_REASON)
            .isReversed(DEFAULT_IS_REVERSED)
            .reversedAt(DEFAULT_REVERSED_AT)
            .authorizationCode(DEFAULT_AUTHORIZATION_CODE)
            .merchantReference(DEFAULT_MERCHANT_REFERENCE);
        return giftCardTransaction;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static GiftCardTransaction createUpdatedEntity(EntityManager em) {
        GiftCardTransaction giftCardTransaction = new GiftCardTransaction()
            .transactionType(UPDATED_TRANSACTION_TYPE)
            .amount(UPDATED_AMOUNT)
            .balanceAfter(UPDATED_BALANCE_AFTER)
            .transactionDate(UPDATED_TRANSACTION_DATE)
            .description(UPDATED_DESCRIPTION)
            .referenceNumber(UPDATED_REFERENCE_NUMBER)
            .notes(UPDATED_NOTES)
            .reversalReason(UPDATED_REVERSAL_REASON)
            .isReversed(UPDATED_IS_REVERSED)
            .reversedAt(UPDATED_REVERSED_AT)
            .authorizationCode(UPDATED_AUTHORIZATION_CODE)
            .merchantReference(UPDATED_MERCHANT_REFERENCE);
        return giftCardTransaction;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        giftCardTransactionSearchRepository.deleteAll();
        assertThat(giftCardTransactionSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        giftCardTransaction = createEntity(em);
    }

    @Test
    @Transactional
    void createGiftCardTransaction() throws Exception {
        int databaseSizeBeforeCreate = giftCardTransactionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardTransactionSearchRepository.findAll());
        // Create the GiftCardTransaction
        GiftCardTransactionDTO giftCardTransactionDTO = giftCardTransactionMapper.toDto(giftCardTransaction);
        restGiftCardTransactionMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(giftCardTransactionDTO))
            )
            .andExpect(status().isCreated());

        // Validate the GiftCardTransaction in the database
        List<GiftCardTransaction> giftCardTransactionList = giftCardTransactionRepository.findAll();
        assertThat(giftCardTransactionList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardTransactionSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        GiftCardTransaction testGiftCardTransaction = giftCardTransactionList.get(giftCardTransactionList.size() - 1);
        assertThat(testGiftCardTransaction.getTransactionType()).isEqualTo(DEFAULT_TRANSACTION_TYPE);
        assertThat(testGiftCardTransaction.getAmount()).isEqualByComparingTo(DEFAULT_AMOUNT);
        assertThat(testGiftCardTransaction.getBalanceAfter()).isEqualByComparingTo(DEFAULT_BALANCE_AFTER);
        assertThat(testGiftCardTransaction.getTransactionDate()).isEqualTo(DEFAULT_TRANSACTION_DATE);
        assertThat(testGiftCardTransaction.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testGiftCardTransaction.getReferenceNumber()).isEqualTo(DEFAULT_REFERENCE_NUMBER);
        assertThat(testGiftCardTransaction.getNotes()).isEqualTo(DEFAULT_NOTES);
        assertThat(testGiftCardTransaction.getReversalReason()).isEqualTo(DEFAULT_REVERSAL_REASON);
        assertThat(testGiftCardTransaction.getIsReversed()).isEqualTo(DEFAULT_IS_REVERSED);
        assertThat(testGiftCardTransaction.getReversedAt()).isEqualTo(DEFAULT_REVERSED_AT);
        assertThat(testGiftCardTransaction.getAuthorizationCode()).isEqualTo(DEFAULT_AUTHORIZATION_CODE);
        assertThat(testGiftCardTransaction.getMerchantReference()).isEqualTo(DEFAULT_MERCHANT_REFERENCE);
    }

    @Test
    @Transactional
    void createGiftCardTransactionWithExistingId() throws Exception {
        // Create the GiftCardTransaction with an existing ID
        giftCardTransaction.setId(1L);
        GiftCardTransactionDTO giftCardTransactionDTO = giftCardTransactionMapper.toDto(giftCardTransaction);

        int databaseSizeBeforeCreate = giftCardTransactionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardTransactionSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restGiftCardTransactionMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(giftCardTransactionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GiftCardTransaction in the database
        List<GiftCardTransaction> giftCardTransactionList = giftCardTransactionRepository.findAll();
        assertThat(giftCardTransactionList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardTransactionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkTransactionTypeIsRequired() throws Exception {
        int databaseSizeBeforeTest = giftCardTransactionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardTransactionSearchRepository.findAll());
        // set the field null
        giftCardTransaction.setTransactionType(null);

        // Create the GiftCardTransaction, which fails.
        GiftCardTransactionDTO giftCardTransactionDTO = giftCardTransactionMapper.toDto(giftCardTransaction);

        restGiftCardTransactionMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(giftCardTransactionDTO))
            )
            .andExpect(status().isBadRequest());

        List<GiftCardTransaction> giftCardTransactionList = giftCardTransactionRepository.findAll();
        assertThat(giftCardTransactionList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardTransactionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkAmountIsRequired() throws Exception {
        int databaseSizeBeforeTest = giftCardTransactionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardTransactionSearchRepository.findAll());
        // set the field null
        giftCardTransaction.setAmount(null);

        // Create the GiftCardTransaction, which fails.
        GiftCardTransactionDTO giftCardTransactionDTO = giftCardTransactionMapper.toDto(giftCardTransaction);

        restGiftCardTransactionMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(giftCardTransactionDTO))
            )
            .andExpect(status().isBadRequest());

        List<GiftCardTransaction> giftCardTransactionList = giftCardTransactionRepository.findAll();
        assertThat(giftCardTransactionList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardTransactionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkBalanceAfterIsRequired() throws Exception {
        int databaseSizeBeforeTest = giftCardTransactionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardTransactionSearchRepository.findAll());
        // set the field null
        giftCardTransaction.setBalanceAfter(null);

        // Create the GiftCardTransaction, which fails.
        GiftCardTransactionDTO giftCardTransactionDTO = giftCardTransactionMapper.toDto(giftCardTransaction);

        restGiftCardTransactionMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(giftCardTransactionDTO))
            )
            .andExpect(status().isBadRequest());

        List<GiftCardTransaction> giftCardTransactionList = giftCardTransactionRepository.findAll();
        assertThat(giftCardTransactionList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardTransactionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkTransactionDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = giftCardTransactionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardTransactionSearchRepository.findAll());
        // set the field null
        giftCardTransaction.setTransactionDate(null);

        // Create the GiftCardTransaction, which fails.
        GiftCardTransactionDTO giftCardTransactionDTO = giftCardTransactionMapper.toDto(giftCardTransaction);

        restGiftCardTransactionMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(giftCardTransactionDTO))
            )
            .andExpect(status().isBadRequest());

        List<GiftCardTransaction> giftCardTransactionList = giftCardTransactionRepository.findAll();
        assertThat(giftCardTransactionList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardTransactionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllGiftCardTransactions() throws Exception {
        // Initialize the database
        giftCardTransactionRepository.saveAndFlush(giftCardTransaction);

        // Get all the giftCardTransactionList
        restGiftCardTransactionMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(giftCardTransaction.getId().intValue())))
            .andExpect(jsonPath("$.[*].transactionType").value(hasItem(DEFAULT_TRANSACTION_TYPE.toString())))
            .andExpect(jsonPath("$.[*].amount").value(hasItem(sameNumber(DEFAULT_AMOUNT))))
            .andExpect(jsonPath("$.[*].balanceAfter").value(hasItem(sameNumber(DEFAULT_BALANCE_AFTER))))
            .andExpect(jsonPath("$.[*].transactionDate").value(hasItem(DEFAULT_TRANSACTION_DATE.toString())))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].referenceNumber").value(hasItem(DEFAULT_REFERENCE_NUMBER)))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES)))
            .andExpect(jsonPath("$.[*].reversalReason").value(hasItem(DEFAULT_REVERSAL_REASON)))
            .andExpect(jsonPath("$.[*].isReversed").value(hasItem(DEFAULT_IS_REVERSED.booleanValue())))
            .andExpect(jsonPath("$.[*].reversedAt").value(hasItem(DEFAULT_REVERSED_AT.toString())))
            .andExpect(jsonPath("$.[*].authorizationCode").value(hasItem(DEFAULT_AUTHORIZATION_CODE)))
            .andExpect(jsonPath("$.[*].merchantReference").value(hasItem(DEFAULT_MERCHANT_REFERENCE)));
    }

    @Test
    @Transactional
    void getGiftCardTransaction() throws Exception {
        // Initialize the database
        giftCardTransactionRepository.saveAndFlush(giftCardTransaction);

        // Get the giftCardTransaction
        restGiftCardTransactionMockMvc
            .perform(get(ENTITY_API_URL_ID, giftCardTransaction.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(giftCardTransaction.getId().intValue()))
            .andExpect(jsonPath("$.transactionType").value(DEFAULT_TRANSACTION_TYPE.toString()))
            .andExpect(jsonPath("$.amount").value(sameNumber(DEFAULT_AMOUNT)))
            .andExpect(jsonPath("$.balanceAfter").value(sameNumber(DEFAULT_BALANCE_AFTER)))
            .andExpect(jsonPath("$.transactionDate").value(DEFAULT_TRANSACTION_DATE.toString()))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.referenceNumber").value(DEFAULT_REFERENCE_NUMBER))
            .andExpect(jsonPath("$.notes").value(DEFAULT_NOTES))
            .andExpect(jsonPath("$.reversalReason").value(DEFAULT_REVERSAL_REASON))
            .andExpect(jsonPath("$.isReversed").value(DEFAULT_IS_REVERSED.booleanValue()))
            .andExpect(jsonPath("$.reversedAt").value(DEFAULT_REVERSED_AT.toString()))
            .andExpect(jsonPath("$.authorizationCode").value(DEFAULT_AUTHORIZATION_CODE))
            .andExpect(jsonPath("$.merchantReference").value(DEFAULT_MERCHANT_REFERENCE));
    }

    @Test
    @Transactional
    void getNonExistingGiftCardTransaction() throws Exception {
        // Get the giftCardTransaction
        restGiftCardTransactionMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingGiftCardTransaction() throws Exception {
        // Initialize the database
        giftCardTransactionRepository.saveAndFlush(giftCardTransaction);

        int databaseSizeBeforeUpdate = giftCardTransactionRepository.findAll().size();
        giftCardTransactionSearchRepository.save(giftCardTransaction);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardTransactionSearchRepository.findAll());

        // Update the giftCardTransaction
        GiftCardTransaction updatedGiftCardTransaction = giftCardTransactionRepository.findById(giftCardTransaction.getId()).get();
        // Disconnect from session so that the updates on updatedGiftCardTransaction are not directly saved in db
        em.detach(updatedGiftCardTransaction);
        updatedGiftCardTransaction
            .transactionType(UPDATED_TRANSACTION_TYPE)
            .amount(UPDATED_AMOUNT)
            .balanceAfter(UPDATED_BALANCE_AFTER)
            .transactionDate(UPDATED_TRANSACTION_DATE)
            .description(UPDATED_DESCRIPTION)
            .referenceNumber(UPDATED_REFERENCE_NUMBER)
            .notes(UPDATED_NOTES)
            .reversalReason(UPDATED_REVERSAL_REASON)
            .isReversed(UPDATED_IS_REVERSED)
            .reversedAt(UPDATED_REVERSED_AT)
            .authorizationCode(UPDATED_AUTHORIZATION_CODE)
            .merchantReference(UPDATED_MERCHANT_REFERENCE);
        GiftCardTransactionDTO giftCardTransactionDTO = giftCardTransactionMapper.toDto(updatedGiftCardTransaction);

        restGiftCardTransactionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, giftCardTransactionDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(giftCardTransactionDTO))
            )
            .andExpect(status().isOk());

        // Validate the GiftCardTransaction in the database
        List<GiftCardTransaction> giftCardTransactionList = giftCardTransactionRepository.findAll();
        assertThat(giftCardTransactionList).hasSize(databaseSizeBeforeUpdate);
        GiftCardTransaction testGiftCardTransaction = giftCardTransactionList.get(giftCardTransactionList.size() - 1);
        assertThat(testGiftCardTransaction.getTransactionType()).isEqualTo(UPDATED_TRANSACTION_TYPE);
        assertThat(testGiftCardTransaction.getAmount()).isEqualByComparingTo(UPDATED_AMOUNT);
        assertThat(testGiftCardTransaction.getBalanceAfter()).isEqualByComparingTo(UPDATED_BALANCE_AFTER);
        assertThat(testGiftCardTransaction.getTransactionDate()).isEqualTo(UPDATED_TRANSACTION_DATE);
        assertThat(testGiftCardTransaction.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testGiftCardTransaction.getReferenceNumber()).isEqualTo(UPDATED_REFERENCE_NUMBER);
        assertThat(testGiftCardTransaction.getNotes()).isEqualTo(UPDATED_NOTES);
        assertThat(testGiftCardTransaction.getReversalReason()).isEqualTo(UPDATED_REVERSAL_REASON);
        assertThat(testGiftCardTransaction.getIsReversed()).isEqualTo(UPDATED_IS_REVERSED);
        assertThat(testGiftCardTransaction.getReversedAt()).isEqualTo(UPDATED_REVERSED_AT);
        assertThat(testGiftCardTransaction.getAuthorizationCode()).isEqualTo(UPDATED_AUTHORIZATION_CODE);
        assertThat(testGiftCardTransaction.getMerchantReference()).isEqualTo(UPDATED_MERCHANT_REFERENCE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardTransactionSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<GiftCardTransaction> giftCardTransactionSearchList = IterableUtils.toList(
                    giftCardTransactionSearchRepository.findAll()
                );
                GiftCardTransaction testGiftCardTransactionSearch = giftCardTransactionSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testGiftCardTransactionSearch.getTransactionType()).isEqualTo(UPDATED_TRANSACTION_TYPE);
                assertThat(testGiftCardTransactionSearch.getAmount()).isEqualByComparingTo(UPDATED_AMOUNT);
                assertThat(testGiftCardTransactionSearch.getBalanceAfter()).isEqualByComparingTo(UPDATED_BALANCE_AFTER);
                assertThat(testGiftCardTransactionSearch.getTransactionDate()).isEqualTo(UPDATED_TRANSACTION_DATE);
                assertThat(testGiftCardTransactionSearch.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
                assertThat(testGiftCardTransactionSearch.getReferenceNumber()).isEqualTo(UPDATED_REFERENCE_NUMBER);
                assertThat(testGiftCardTransactionSearch.getNotes()).isEqualTo(UPDATED_NOTES);
                assertThat(testGiftCardTransactionSearch.getReversalReason()).isEqualTo(UPDATED_REVERSAL_REASON);
                assertThat(testGiftCardTransactionSearch.getIsReversed()).isEqualTo(UPDATED_IS_REVERSED);
                assertThat(testGiftCardTransactionSearch.getReversedAt()).isEqualTo(UPDATED_REVERSED_AT);
                assertThat(testGiftCardTransactionSearch.getAuthorizationCode()).isEqualTo(UPDATED_AUTHORIZATION_CODE);
                assertThat(testGiftCardTransactionSearch.getMerchantReference()).isEqualTo(UPDATED_MERCHANT_REFERENCE);
            });
    }

    @Test
    @Transactional
    void putNonExistingGiftCardTransaction() throws Exception {
        int databaseSizeBeforeUpdate = giftCardTransactionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardTransactionSearchRepository.findAll());
        giftCardTransaction.setId(count.incrementAndGet());

        // Create the GiftCardTransaction
        GiftCardTransactionDTO giftCardTransactionDTO = giftCardTransactionMapper.toDto(giftCardTransaction);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restGiftCardTransactionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, giftCardTransactionDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(giftCardTransactionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GiftCardTransaction in the database
        List<GiftCardTransaction> giftCardTransactionList = giftCardTransactionRepository.findAll();
        assertThat(giftCardTransactionList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardTransactionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchGiftCardTransaction() throws Exception {
        int databaseSizeBeforeUpdate = giftCardTransactionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardTransactionSearchRepository.findAll());
        giftCardTransaction.setId(count.incrementAndGet());

        // Create the GiftCardTransaction
        GiftCardTransactionDTO giftCardTransactionDTO = giftCardTransactionMapper.toDto(giftCardTransaction);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGiftCardTransactionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(giftCardTransactionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GiftCardTransaction in the database
        List<GiftCardTransaction> giftCardTransactionList = giftCardTransactionRepository.findAll();
        assertThat(giftCardTransactionList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardTransactionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamGiftCardTransaction() throws Exception {
        int databaseSizeBeforeUpdate = giftCardTransactionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardTransactionSearchRepository.findAll());
        giftCardTransaction.setId(count.incrementAndGet());

        // Create the GiftCardTransaction
        GiftCardTransactionDTO giftCardTransactionDTO = giftCardTransactionMapper.toDto(giftCardTransaction);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGiftCardTransactionMockMvc
            .perform(
                put(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(giftCardTransactionDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the GiftCardTransaction in the database
        List<GiftCardTransaction> giftCardTransactionList = giftCardTransactionRepository.findAll();
        assertThat(giftCardTransactionList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardTransactionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateGiftCardTransactionWithPatch() throws Exception {
        // Initialize the database
        giftCardTransactionRepository.saveAndFlush(giftCardTransaction);

        int databaseSizeBeforeUpdate = giftCardTransactionRepository.findAll().size();

        // Update the giftCardTransaction using partial update
        GiftCardTransaction partialUpdatedGiftCardTransaction = new GiftCardTransaction();
        partialUpdatedGiftCardTransaction.setId(giftCardTransaction.getId());

        partialUpdatedGiftCardTransaction
            .transactionDate(UPDATED_TRANSACTION_DATE)
            .notes(UPDATED_NOTES)
            .reversalReason(UPDATED_REVERSAL_REASON)
            .isReversed(UPDATED_IS_REVERSED);

        restGiftCardTransactionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedGiftCardTransaction.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedGiftCardTransaction))
            )
            .andExpect(status().isOk());

        // Validate the GiftCardTransaction in the database
        List<GiftCardTransaction> giftCardTransactionList = giftCardTransactionRepository.findAll();
        assertThat(giftCardTransactionList).hasSize(databaseSizeBeforeUpdate);
        GiftCardTransaction testGiftCardTransaction = giftCardTransactionList.get(giftCardTransactionList.size() - 1);
        assertThat(testGiftCardTransaction.getTransactionType()).isEqualTo(DEFAULT_TRANSACTION_TYPE);
        assertThat(testGiftCardTransaction.getAmount()).isEqualByComparingTo(DEFAULT_AMOUNT);
        assertThat(testGiftCardTransaction.getBalanceAfter()).isEqualByComparingTo(DEFAULT_BALANCE_AFTER);
        assertThat(testGiftCardTransaction.getTransactionDate()).isEqualTo(UPDATED_TRANSACTION_DATE);
        assertThat(testGiftCardTransaction.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testGiftCardTransaction.getReferenceNumber()).isEqualTo(DEFAULT_REFERENCE_NUMBER);
        assertThat(testGiftCardTransaction.getNotes()).isEqualTo(UPDATED_NOTES);
        assertThat(testGiftCardTransaction.getReversalReason()).isEqualTo(UPDATED_REVERSAL_REASON);
        assertThat(testGiftCardTransaction.getIsReversed()).isEqualTo(UPDATED_IS_REVERSED);
        assertThat(testGiftCardTransaction.getReversedAt()).isEqualTo(DEFAULT_REVERSED_AT);
        assertThat(testGiftCardTransaction.getAuthorizationCode()).isEqualTo(DEFAULT_AUTHORIZATION_CODE);
        assertThat(testGiftCardTransaction.getMerchantReference()).isEqualTo(DEFAULT_MERCHANT_REFERENCE);
    }

    @Test
    @Transactional
    void fullUpdateGiftCardTransactionWithPatch() throws Exception {
        // Initialize the database
        giftCardTransactionRepository.saveAndFlush(giftCardTransaction);

        int databaseSizeBeforeUpdate = giftCardTransactionRepository.findAll().size();

        // Update the giftCardTransaction using partial update
        GiftCardTransaction partialUpdatedGiftCardTransaction = new GiftCardTransaction();
        partialUpdatedGiftCardTransaction.setId(giftCardTransaction.getId());

        partialUpdatedGiftCardTransaction
            .transactionType(UPDATED_TRANSACTION_TYPE)
            .amount(UPDATED_AMOUNT)
            .balanceAfter(UPDATED_BALANCE_AFTER)
            .transactionDate(UPDATED_TRANSACTION_DATE)
            .description(UPDATED_DESCRIPTION)
            .referenceNumber(UPDATED_REFERENCE_NUMBER)
            .notes(UPDATED_NOTES)
            .reversalReason(UPDATED_REVERSAL_REASON)
            .isReversed(UPDATED_IS_REVERSED)
            .reversedAt(UPDATED_REVERSED_AT)
            .authorizationCode(UPDATED_AUTHORIZATION_CODE)
            .merchantReference(UPDATED_MERCHANT_REFERENCE);

        restGiftCardTransactionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedGiftCardTransaction.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedGiftCardTransaction))
            )
            .andExpect(status().isOk());

        // Validate the GiftCardTransaction in the database
        List<GiftCardTransaction> giftCardTransactionList = giftCardTransactionRepository.findAll();
        assertThat(giftCardTransactionList).hasSize(databaseSizeBeforeUpdate);
        GiftCardTransaction testGiftCardTransaction = giftCardTransactionList.get(giftCardTransactionList.size() - 1);
        assertThat(testGiftCardTransaction.getTransactionType()).isEqualTo(UPDATED_TRANSACTION_TYPE);
        assertThat(testGiftCardTransaction.getAmount()).isEqualByComparingTo(UPDATED_AMOUNT);
        assertThat(testGiftCardTransaction.getBalanceAfter()).isEqualByComparingTo(UPDATED_BALANCE_AFTER);
        assertThat(testGiftCardTransaction.getTransactionDate()).isEqualTo(UPDATED_TRANSACTION_DATE);
        assertThat(testGiftCardTransaction.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testGiftCardTransaction.getReferenceNumber()).isEqualTo(UPDATED_REFERENCE_NUMBER);
        assertThat(testGiftCardTransaction.getNotes()).isEqualTo(UPDATED_NOTES);
        assertThat(testGiftCardTransaction.getReversalReason()).isEqualTo(UPDATED_REVERSAL_REASON);
        assertThat(testGiftCardTransaction.getIsReversed()).isEqualTo(UPDATED_IS_REVERSED);
        assertThat(testGiftCardTransaction.getReversedAt()).isEqualTo(UPDATED_REVERSED_AT);
        assertThat(testGiftCardTransaction.getAuthorizationCode()).isEqualTo(UPDATED_AUTHORIZATION_CODE);
        assertThat(testGiftCardTransaction.getMerchantReference()).isEqualTo(UPDATED_MERCHANT_REFERENCE);
    }

    @Test
    @Transactional
    void patchNonExistingGiftCardTransaction() throws Exception {
        int databaseSizeBeforeUpdate = giftCardTransactionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardTransactionSearchRepository.findAll());
        giftCardTransaction.setId(count.incrementAndGet());

        // Create the GiftCardTransaction
        GiftCardTransactionDTO giftCardTransactionDTO = giftCardTransactionMapper.toDto(giftCardTransaction);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restGiftCardTransactionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, giftCardTransactionDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(giftCardTransactionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GiftCardTransaction in the database
        List<GiftCardTransaction> giftCardTransactionList = giftCardTransactionRepository.findAll();
        assertThat(giftCardTransactionList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardTransactionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchGiftCardTransaction() throws Exception {
        int databaseSizeBeforeUpdate = giftCardTransactionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardTransactionSearchRepository.findAll());
        giftCardTransaction.setId(count.incrementAndGet());

        // Create the GiftCardTransaction
        GiftCardTransactionDTO giftCardTransactionDTO = giftCardTransactionMapper.toDto(giftCardTransaction);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGiftCardTransactionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(giftCardTransactionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GiftCardTransaction in the database
        List<GiftCardTransaction> giftCardTransactionList = giftCardTransactionRepository.findAll();
        assertThat(giftCardTransactionList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardTransactionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamGiftCardTransaction() throws Exception {
        int databaseSizeBeforeUpdate = giftCardTransactionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardTransactionSearchRepository.findAll());
        giftCardTransaction.setId(count.incrementAndGet());

        // Create the GiftCardTransaction
        GiftCardTransactionDTO giftCardTransactionDTO = giftCardTransactionMapper.toDto(giftCardTransaction);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGiftCardTransactionMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(giftCardTransactionDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the GiftCardTransaction in the database
        List<GiftCardTransaction> giftCardTransactionList = giftCardTransactionRepository.findAll();
        assertThat(giftCardTransactionList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardTransactionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteGiftCardTransaction() throws Exception {
        // Initialize the database
        giftCardTransactionRepository.saveAndFlush(giftCardTransaction);
        giftCardTransactionRepository.save(giftCardTransaction);
        giftCardTransactionSearchRepository.save(giftCardTransaction);

        int databaseSizeBeforeDelete = giftCardTransactionRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(giftCardTransactionSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the giftCardTransaction
        restGiftCardTransactionMockMvc
            .perform(delete(ENTITY_API_URL_ID, giftCardTransaction.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<GiftCardTransaction> giftCardTransactionList = giftCardTransactionRepository.findAll();
        assertThat(giftCardTransactionList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(giftCardTransactionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchGiftCardTransaction() throws Exception {
        // Initialize the database
        giftCardTransaction = giftCardTransactionRepository.saveAndFlush(giftCardTransaction);
        giftCardTransactionSearchRepository.save(giftCardTransaction);

        // Search the giftCardTransaction
        restGiftCardTransactionMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + giftCardTransaction.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(giftCardTransaction.getId().intValue())))
            .andExpect(jsonPath("$.[*].transactionType").value(hasItem(DEFAULT_TRANSACTION_TYPE.toString())))
            .andExpect(jsonPath("$.[*].amount").value(hasItem(sameNumber(DEFAULT_AMOUNT))))
            .andExpect(jsonPath("$.[*].balanceAfter").value(hasItem(sameNumber(DEFAULT_BALANCE_AFTER))))
            .andExpect(jsonPath("$.[*].transactionDate").value(hasItem(DEFAULT_TRANSACTION_DATE.toString())))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].referenceNumber").value(hasItem(DEFAULT_REFERENCE_NUMBER)))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES)))
            .andExpect(jsonPath("$.[*].reversalReason").value(hasItem(DEFAULT_REVERSAL_REASON)))
            .andExpect(jsonPath("$.[*].isReversed").value(hasItem(DEFAULT_IS_REVERSED.booleanValue())))
            .andExpect(jsonPath("$.[*].reversedAt").value(hasItem(DEFAULT_REVERSED_AT.toString())))
            .andExpect(jsonPath("$.[*].authorizationCode").value(hasItem(DEFAULT_AUTHORIZATION_CODE)))
            .andExpect(jsonPath("$.[*].merchantReference").value(hasItem(DEFAULT_MERCHANT_REFERENCE)));
    }
}
