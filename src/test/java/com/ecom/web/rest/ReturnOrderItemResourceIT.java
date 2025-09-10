package com.ecom.web.rest;

import static com.ecom.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.ReturnOrderItem;
import com.ecom.domain.enumeration.ItemCondition;
import com.ecom.repository.ReturnOrderItemRepository;
import com.ecom.repository.search.ReturnOrderItemSearchRepository;
import com.ecom.service.dto.ReturnOrderItemDTO;
import com.ecom.service.mapper.ReturnOrderItemMapper;
import java.math.BigDecimal;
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
 * Integration tests for the {@link ReturnOrderItemResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ReturnOrderItemResourceIT {

    private static final Integer DEFAULT_QUANTITY = 1;
    private static final Integer UPDATED_QUANTITY = 2;

    private static final BigDecimal DEFAULT_UNIT_PRICE = new BigDecimal(0);
    private static final BigDecimal UPDATED_UNIT_PRICE = new BigDecimal(1);

    private static final BigDecimal DEFAULT_TOTAL_PRICE = new BigDecimal(0);
    private static final BigDecimal UPDATED_TOTAL_PRICE = new BigDecimal(1);

    private static final ItemCondition DEFAULT_CONDITION = ItemCondition.NEW;
    private static final ItemCondition UPDATED_CONDITION = ItemCondition.OPENED;

    private static final String DEFAULT_REASON = "AAAAAAAAAA";
    private static final String UPDATED_REASON = "BBBBBBBBBB";

    private static final String DEFAULT_IMAGES = "AAAAAAAAAA";
    private static final String UPDATED_IMAGES = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/return-order-items";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/return-order-items";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ReturnOrderItemRepository returnOrderItemRepository;

    @Autowired
    private ReturnOrderItemMapper returnOrderItemMapper;

    @Autowired
    private ReturnOrderItemSearchRepository returnOrderItemSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restReturnOrderItemMockMvc;

    private ReturnOrderItem returnOrderItem;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ReturnOrderItem createEntity(EntityManager em) {
        ReturnOrderItem returnOrderItem = new ReturnOrderItem()
            .quantity(DEFAULT_QUANTITY)
            .unitPrice(DEFAULT_UNIT_PRICE)
            .totalPrice(DEFAULT_TOTAL_PRICE)
            .condition(DEFAULT_CONDITION)
            .reason(DEFAULT_REASON)
            .images(DEFAULT_IMAGES);
        return returnOrderItem;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ReturnOrderItem createUpdatedEntity(EntityManager em) {
        ReturnOrderItem returnOrderItem = new ReturnOrderItem()
            .quantity(UPDATED_QUANTITY)
            .unitPrice(UPDATED_UNIT_PRICE)
            .totalPrice(UPDATED_TOTAL_PRICE)
            .condition(UPDATED_CONDITION)
            .reason(UPDATED_REASON)
            .images(UPDATED_IMAGES);
        return returnOrderItem;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        returnOrderItemSearchRepository.deleteAll();
        assertThat(returnOrderItemSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        returnOrderItem = createEntity(em);
    }

    @Test
    @Transactional
    void createReturnOrderItem() throws Exception {
        int databaseSizeBeforeCreate = returnOrderItemRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderItemSearchRepository.findAll());
        // Create the ReturnOrderItem
        ReturnOrderItemDTO returnOrderItemDTO = returnOrderItemMapper.toDto(returnOrderItem);
        restReturnOrderItemMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(returnOrderItemDTO))
            )
            .andExpect(status().isCreated());

        // Validate the ReturnOrderItem in the database
        List<ReturnOrderItem> returnOrderItemList = returnOrderItemRepository.findAll();
        assertThat(returnOrderItemList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderItemSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        ReturnOrderItem testReturnOrderItem = returnOrderItemList.get(returnOrderItemList.size() - 1);
        assertThat(testReturnOrderItem.getQuantity()).isEqualTo(DEFAULT_QUANTITY);
        assertThat(testReturnOrderItem.getUnitPrice()).isEqualByComparingTo(DEFAULT_UNIT_PRICE);
        assertThat(testReturnOrderItem.getTotalPrice()).isEqualByComparingTo(DEFAULT_TOTAL_PRICE);
        assertThat(testReturnOrderItem.getCondition()).isEqualTo(DEFAULT_CONDITION);
        assertThat(testReturnOrderItem.getReason()).isEqualTo(DEFAULT_REASON);
        assertThat(testReturnOrderItem.getImages()).isEqualTo(DEFAULT_IMAGES);
    }

    @Test
    @Transactional
    void createReturnOrderItemWithExistingId() throws Exception {
        // Create the ReturnOrderItem with an existing ID
        returnOrderItem.setId(1L);
        ReturnOrderItemDTO returnOrderItemDTO = returnOrderItemMapper.toDto(returnOrderItem);

        int databaseSizeBeforeCreate = returnOrderItemRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderItemSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restReturnOrderItemMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(returnOrderItemDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReturnOrderItem in the database
        List<ReturnOrderItem> returnOrderItemList = returnOrderItemRepository.findAll();
        assertThat(returnOrderItemList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkQuantityIsRequired() throws Exception {
        int databaseSizeBeforeTest = returnOrderItemRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderItemSearchRepository.findAll());
        // set the field null
        returnOrderItem.setQuantity(null);

        // Create the ReturnOrderItem, which fails.
        ReturnOrderItemDTO returnOrderItemDTO = returnOrderItemMapper.toDto(returnOrderItem);

        restReturnOrderItemMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(returnOrderItemDTO))
            )
            .andExpect(status().isBadRequest());

        List<ReturnOrderItem> returnOrderItemList = returnOrderItemRepository.findAll();
        assertThat(returnOrderItemList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkUnitPriceIsRequired() throws Exception {
        int databaseSizeBeforeTest = returnOrderItemRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderItemSearchRepository.findAll());
        // set the field null
        returnOrderItem.setUnitPrice(null);

        // Create the ReturnOrderItem, which fails.
        ReturnOrderItemDTO returnOrderItemDTO = returnOrderItemMapper.toDto(returnOrderItem);

        restReturnOrderItemMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(returnOrderItemDTO))
            )
            .andExpect(status().isBadRequest());

        List<ReturnOrderItem> returnOrderItemList = returnOrderItemRepository.findAll();
        assertThat(returnOrderItemList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkTotalPriceIsRequired() throws Exception {
        int databaseSizeBeforeTest = returnOrderItemRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderItemSearchRepository.findAll());
        // set the field null
        returnOrderItem.setTotalPrice(null);

        // Create the ReturnOrderItem, which fails.
        ReturnOrderItemDTO returnOrderItemDTO = returnOrderItemMapper.toDto(returnOrderItem);

        restReturnOrderItemMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(returnOrderItemDTO))
            )
            .andExpect(status().isBadRequest());

        List<ReturnOrderItem> returnOrderItemList = returnOrderItemRepository.findAll();
        assertThat(returnOrderItemList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkConditionIsRequired() throws Exception {
        int databaseSizeBeforeTest = returnOrderItemRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderItemSearchRepository.findAll());
        // set the field null
        returnOrderItem.setCondition(null);

        // Create the ReturnOrderItem, which fails.
        ReturnOrderItemDTO returnOrderItemDTO = returnOrderItemMapper.toDto(returnOrderItem);

        restReturnOrderItemMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(returnOrderItemDTO))
            )
            .andExpect(status().isBadRequest());

        List<ReturnOrderItem> returnOrderItemList = returnOrderItemRepository.findAll();
        assertThat(returnOrderItemList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllReturnOrderItems() throws Exception {
        // Initialize the database
        returnOrderItemRepository.saveAndFlush(returnOrderItem);

        // Get all the returnOrderItemList
        restReturnOrderItemMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(returnOrderItem.getId().intValue())))
            .andExpect(jsonPath("$.[*].quantity").value(hasItem(DEFAULT_QUANTITY)))
            .andExpect(jsonPath("$.[*].unitPrice").value(hasItem(sameNumber(DEFAULT_UNIT_PRICE))))
            .andExpect(jsonPath("$.[*].totalPrice").value(hasItem(sameNumber(DEFAULT_TOTAL_PRICE))))
            .andExpect(jsonPath("$.[*].condition").value(hasItem(DEFAULT_CONDITION.toString())))
            .andExpect(jsonPath("$.[*].reason").value(hasItem(DEFAULT_REASON)))
            .andExpect(jsonPath("$.[*].images").value(hasItem(DEFAULT_IMAGES)));
    }

    @Test
    @Transactional
    void getReturnOrderItem() throws Exception {
        // Initialize the database
        returnOrderItemRepository.saveAndFlush(returnOrderItem);

        // Get the returnOrderItem
        restReturnOrderItemMockMvc
            .perform(get(ENTITY_API_URL_ID, returnOrderItem.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(returnOrderItem.getId().intValue()))
            .andExpect(jsonPath("$.quantity").value(DEFAULT_QUANTITY))
            .andExpect(jsonPath("$.unitPrice").value(sameNumber(DEFAULT_UNIT_PRICE)))
            .andExpect(jsonPath("$.totalPrice").value(sameNumber(DEFAULT_TOTAL_PRICE)))
            .andExpect(jsonPath("$.condition").value(DEFAULT_CONDITION.toString()))
            .andExpect(jsonPath("$.reason").value(DEFAULT_REASON))
            .andExpect(jsonPath("$.images").value(DEFAULT_IMAGES));
    }

    @Test
    @Transactional
    void getNonExistingReturnOrderItem() throws Exception {
        // Get the returnOrderItem
        restReturnOrderItemMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingReturnOrderItem() throws Exception {
        // Initialize the database
        returnOrderItemRepository.saveAndFlush(returnOrderItem);

        int databaseSizeBeforeUpdate = returnOrderItemRepository.findAll().size();
        returnOrderItemSearchRepository.save(returnOrderItem);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderItemSearchRepository.findAll());

        // Update the returnOrderItem
        ReturnOrderItem updatedReturnOrderItem = returnOrderItemRepository.findById(returnOrderItem.getId()).get();
        // Disconnect from session so that the updates on updatedReturnOrderItem are not directly saved in db
        em.detach(updatedReturnOrderItem);
        updatedReturnOrderItem
            .quantity(UPDATED_QUANTITY)
            .unitPrice(UPDATED_UNIT_PRICE)
            .totalPrice(UPDATED_TOTAL_PRICE)
            .condition(UPDATED_CONDITION)
            .reason(UPDATED_REASON)
            .images(UPDATED_IMAGES);
        ReturnOrderItemDTO returnOrderItemDTO = returnOrderItemMapper.toDto(updatedReturnOrderItem);

        restReturnOrderItemMockMvc
            .perform(
                put(ENTITY_API_URL_ID, returnOrderItemDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(returnOrderItemDTO))
            )
            .andExpect(status().isOk());

        // Validate the ReturnOrderItem in the database
        List<ReturnOrderItem> returnOrderItemList = returnOrderItemRepository.findAll();
        assertThat(returnOrderItemList).hasSize(databaseSizeBeforeUpdate);
        ReturnOrderItem testReturnOrderItem = returnOrderItemList.get(returnOrderItemList.size() - 1);
        assertThat(testReturnOrderItem.getQuantity()).isEqualTo(UPDATED_QUANTITY);
        assertThat(testReturnOrderItem.getUnitPrice()).isEqualByComparingTo(UPDATED_UNIT_PRICE);
        assertThat(testReturnOrderItem.getTotalPrice()).isEqualByComparingTo(UPDATED_TOTAL_PRICE);
        assertThat(testReturnOrderItem.getCondition()).isEqualTo(UPDATED_CONDITION);
        assertThat(testReturnOrderItem.getReason()).isEqualTo(UPDATED_REASON);
        assertThat(testReturnOrderItem.getImages()).isEqualTo(UPDATED_IMAGES);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderItemSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<ReturnOrderItem> returnOrderItemSearchList = IterableUtils.toList(returnOrderItemSearchRepository.findAll());
                ReturnOrderItem testReturnOrderItemSearch = returnOrderItemSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testReturnOrderItemSearch.getQuantity()).isEqualTo(UPDATED_QUANTITY);
                assertThat(testReturnOrderItemSearch.getUnitPrice()).isEqualByComparingTo(UPDATED_UNIT_PRICE);
                assertThat(testReturnOrderItemSearch.getTotalPrice()).isEqualByComparingTo(UPDATED_TOTAL_PRICE);
                assertThat(testReturnOrderItemSearch.getCondition()).isEqualTo(UPDATED_CONDITION);
                assertThat(testReturnOrderItemSearch.getReason()).isEqualTo(UPDATED_REASON);
                assertThat(testReturnOrderItemSearch.getImages()).isEqualTo(UPDATED_IMAGES);
            });
    }

    @Test
    @Transactional
    void putNonExistingReturnOrderItem() throws Exception {
        int databaseSizeBeforeUpdate = returnOrderItemRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderItemSearchRepository.findAll());
        returnOrderItem.setId(count.incrementAndGet());

        // Create the ReturnOrderItem
        ReturnOrderItemDTO returnOrderItemDTO = returnOrderItemMapper.toDto(returnOrderItem);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restReturnOrderItemMockMvc
            .perform(
                put(ENTITY_API_URL_ID, returnOrderItemDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(returnOrderItemDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReturnOrderItem in the database
        List<ReturnOrderItem> returnOrderItemList = returnOrderItemRepository.findAll();
        assertThat(returnOrderItemList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchReturnOrderItem() throws Exception {
        int databaseSizeBeforeUpdate = returnOrderItemRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderItemSearchRepository.findAll());
        returnOrderItem.setId(count.incrementAndGet());

        // Create the ReturnOrderItem
        ReturnOrderItemDTO returnOrderItemDTO = returnOrderItemMapper.toDto(returnOrderItem);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReturnOrderItemMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(returnOrderItemDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReturnOrderItem in the database
        List<ReturnOrderItem> returnOrderItemList = returnOrderItemRepository.findAll();
        assertThat(returnOrderItemList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamReturnOrderItem() throws Exception {
        int databaseSizeBeforeUpdate = returnOrderItemRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderItemSearchRepository.findAll());
        returnOrderItem.setId(count.incrementAndGet());

        // Create the ReturnOrderItem
        ReturnOrderItemDTO returnOrderItemDTO = returnOrderItemMapper.toDto(returnOrderItem);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReturnOrderItemMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(returnOrderItemDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the ReturnOrderItem in the database
        List<ReturnOrderItem> returnOrderItemList = returnOrderItemRepository.findAll();
        assertThat(returnOrderItemList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateReturnOrderItemWithPatch() throws Exception {
        // Initialize the database
        returnOrderItemRepository.saveAndFlush(returnOrderItem);

        int databaseSizeBeforeUpdate = returnOrderItemRepository.findAll().size();

        // Update the returnOrderItem using partial update
        ReturnOrderItem partialUpdatedReturnOrderItem = new ReturnOrderItem();
        partialUpdatedReturnOrderItem.setId(returnOrderItem.getId());

        partialUpdatedReturnOrderItem.unitPrice(UPDATED_UNIT_PRICE);

        restReturnOrderItemMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedReturnOrderItem.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedReturnOrderItem))
            )
            .andExpect(status().isOk());

        // Validate the ReturnOrderItem in the database
        List<ReturnOrderItem> returnOrderItemList = returnOrderItemRepository.findAll();
        assertThat(returnOrderItemList).hasSize(databaseSizeBeforeUpdate);
        ReturnOrderItem testReturnOrderItem = returnOrderItemList.get(returnOrderItemList.size() - 1);
        assertThat(testReturnOrderItem.getQuantity()).isEqualTo(DEFAULT_QUANTITY);
        assertThat(testReturnOrderItem.getUnitPrice()).isEqualByComparingTo(UPDATED_UNIT_PRICE);
        assertThat(testReturnOrderItem.getTotalPrice()).isEqualByComparingTo(DEFAULT_TOTAL_PRICE);
        assertThat(testReturnOrderItem.getCondition()).isEqualTo(DEFAULT_CONDITION);
        assertThat(testReturnOrderItem.getReason()).isEqualTo(DEFAULT_REASON);
        assertThat(testReturnOrderItem.getImages()).isEqualTo(DEFAULT_IMAGES);
    }

    @Test
    @Transactional
    void fullUpdateReturnOrderItemWithPatch() throws Exception {
        // Initialize the database
        returnOrderItemRepository.saveAndFlush(returnOrderItem);

        int databaseSizeBeforeUpdate = returnOrderItemRepository.findAll().size();

        // Update the returnOrderItem using partial update
        ReturnOrderItem partialUpdatedReturnOrderItem = new ReturnOrderItem();
        partialUpdatedReturnOrderItem.setId(returnOrderItem.getId());

        partialUpdatedReturnOrderItem
            .quantity(UPDATED_QUANTITY)
            .unitPrice(UPDATED_UNIT_PRICE)
            .totalPrice(UPDATED_TOTAL_PRICE)
            .condition(UPDATED_CONDITION)
            .reason(UPDATED_REASON)
            .images(UPDATED_IMAGES);

        restReturnOrderItemMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedReturnOrderItem.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedReturnOrderItem))
            )
            .andExpect(status().isOk());

        // Validate the ReturnOrderItem in the database
        List<ReturnOrderItem> returnOrderItemList = returnOrderItemRepository.findAll();
        assertThat(returnOrderItemList).hasSize(databaseSizeBeforeUpdate);
        ReturnOrderItem testReturnOrderItem = returnOrderItemList.get(returnOrderItemList.size() - 1);
        assertThat(testReturnOrderItem.getQuantity()).isEqualTo(UPDATED_QUANTITY);
        assertThat(testReturnOrderItem.getUnitPrice()).isEqualByComparingTo(UPDATED_UNIT_PRICE);
        assertThat(testReturnOrderItem.getTotalPrice()).isEqualByComparingTo(UPDATED_TOTAL_PRICE);
        assertThat(testReturnOrderItem.getCondition()).isEqualTo(UPDATED_CONDITION);
        assertThat(testReturnOrderItem.getReason()).isEqualTo(UPDATED_REASON);
        assertThat(testReturnOrderItem.getImages()).isEqualTo(UPDATED_IMAGES);
    }

    @Test
    @Transactional
    void patchNonExistingReturnOrderItem() throws Exception {
        int databaseSizeBeforeUpdate = returnOrderItemRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderItemSearchRepository.findAll());
        returnOrderItem.setId(count.incrementAndGet());

        // Create the ReturnOrderItem
        ReturnOrderItemDTO returnOrderItemDTO = returnOrderItemMapper.toDto(returnOrderItem);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restReturnOrderItemMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, returnOrderItemDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(returnOrderItemDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReturnOrderItem in the database
        List<ReturnOrderItem> returnOrderItemList = returnOrderItemRepository.findAll();
        assertThat(returnOrderItemList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchReturnOrderItem() throws Exception {
        int databaseSizeBeforeUpdate = returnOrderItemRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderItemSearchRepository.findAll());
        returnOrderItem.setId(count.incrementAndGet());

        // Create the ReturnOrderItem
        ReturnOrderItemDTO returnOrderItemDTO = returnOrderItemMapper.toDto(returnOrderItem);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReturnOrderItemMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(returnOrderItemDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReturnOrderItem in the database
        List<ReturnOrderItem> returnOrderItemList = returnOrderItemRepository.findAll();
        assertThat(returnOrderItemList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamReturnOrderItem() throws Exception {
        int databaseSizeBeforeUpdate = returnOrderItemRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderItemSearchRepository.findAll());
        returnOrderItem.setId(count.incrementAndGet());

        // Create the ReturnOrderItem
        ReturnOrderItemDTO returnOrderItemDTO = returnOrderItemMapper.toDto(returnOrderItem);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReturnOrderItemMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(returnOrderItemDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the ReturnOrderItem in the database
        List<ReturnOrderItem> returnOrderItemList = returnOrderItemRepository.findAll();
        assertThat(returnOrderItemList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteReturnOrderItem() throws Exception {
        // Initialize the database
        returnOrderItemRepository.saveAndFlush(returnOrderItem);
        returnOrderItemRepository.save(returnOrderItem);
        returnOrderItemSearchRepository.save(returnOrderItem);

        int databaseSizeBeforeDelete = returnOrderItemRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(returnOrderItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the returnOrderItem
        restReturnOrderItemMockMvc
            .perform(delete(ENTITY_API_URL_ID, returnOrderItem.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<ReturnOrderItem> returnOrderItemList = returnOrderItemRepository.findAll();
        assertThat(returnOrderItemList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(returnOrderItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchReturnOrderItem() throws Exception {
        // Initialize the database
        returnOrderItem = returnOrderItemRepository.saveAndFlush(returnOrderItem);
        returnOrderItemSearchRepository.save(returnOrderItem);

        // Search the returnOrderItem
        restReturnOrderItemMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + returnOrderItem.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(returnOrderItem.getId().intValue())))
            .andExpect(jsonPath("$.[*].quantity").value(hasItem(DEFAULT_QUANTITY)))
            .andExpect(jsonPath("$.[*].unitPrice").value(hasItem(sameNumber(DEFAULT_UNIT_PRICE))))
            .andExpect(jsonPath("$.[*].totalPrice").value(hasItem(sameNumber(DEFAULT_TOTAL_PRICE))))
            .andExpect(jsonPath("$.[*].condition").value(hasItem(DEFAULT_CONDITION.toString())))
            .andExpect(jsonPath("$.[*].reason").value(hasItem(DEFAULT_REASON)))
            .andExpect(jsonPath("$.[*].images").value(hasItem(DEFAULT_IMAGES)));
    }
}
