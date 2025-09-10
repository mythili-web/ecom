package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.WishlistItem;
import com.ecom.repository.WishlistItemRepository;
import com.ecom.repository.search.WishlistItemSearchRepository;
import com.ecom.service.dto.WishlistItemDTO;
import com.ecom.service.mapper.WishlistItemMapper;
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
 * Integration tests for the {@link WishlistItemResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class WishlistItemResourceIT {

    private static final Instant DEFAULT_ADDED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_ADDED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Integer DEFAULT_PRIORITY = 1;
    private static final Integer UPDATED_PRIORITY = 2;

    private static final String DEFAULT_NOTES = "AAAAAAAAAA";
    private static final String UPDATED_NOTES = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/wishlist-items";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/wishlist-items";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private WishlistItemRepository wishlistItemRepository;

    @Autowired
    private WishlistItemMapper wishlistItemMapper;

    @Autowired
    private WishlistItemSearchRepository wishlistItemSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restWishlistItemMockMvc;

    private WishlistItem wishlistItem;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static WishlistItem createEntity(EntityManager em) {
        WishlistItem wishlistItem = new WishlistItem().addedAt(DEFAULT_ADDED_AT).priority(DEFAULT_PRIORITY).notes(DEFAULT_NOTES);
        return wishlistItem;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static WishlistItem createUpdatedEntity(EntityManager em) {
        WishlistItem wishlistItem = new WishlistItem().addedAt(UPDATED_ADDED_AT).priority(UPDATED_PRIORITY).notes(UPDATED_NOTES);
        return wishlistItem;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        wishlistItemSearchRepository.deleteAll();
        assertThat(wishlistItemSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        wishlistItem = createEntity(em);
    }

    @Test
    @Transactional
    void createWishlistItem() throws Exception {
        int databaseSizeBeforeCreate = wishlistItemRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(wishlistItemSearchRepository.findAll());
        // Create the WishlistItem
        WishlistItemDTO wishlistItemDTO = wishlistItemMapper.toDto(wishlistItem);
        restWishlistItemMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(wishlistItemDTO))
            )
            .andExpect(status().isCreated());

        // Validate the WishlistItem in the database
        List<WishlistItem> wishlistItemList = wishlistItemRepository.findAll();
        assertThat(wishlistItemList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(wishlistItemSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        WishlistItem testWishlistItem = wishlistItemList.get(wishlistItemList.size() - 1);
        assertThat(testWishlistItem.getAddedAt()).isEqualTo(DEFAULT_ADDED_AT);
        assertThat(testWishlistItem.getPriority()).isEqualTo(DEFAULT_PRIORITY);
        assertThat(testWishlistItem.getNotes()).isEqualTo(DEFAULT_NOTES);
    }

    @Test
    @Transactional
    void createWishlistItemWithExistingId() throws Exception {
        // Create the WishlistItem with an existing ID
        wishlistItem.setId(1L);
        WishlistItemDTO wishlistItemDTO = wishlistItemMapper.toDto(wishlistItem);

        int databaseSizeBeforeCreate = wishlistItemRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(wishlistItemSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restWishlistItemMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(wishlistItemDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the WishlistItem in the database
        List<WishlistItem> wishlistItemList = wishlistItemRepository.findAll();
        assertThat(wishlistItemList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(wishlistItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkAddedAtIsRequired() throws Exception {
        int databaseSizeBeforeTest = wishlistItemRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(wishlistItemSearchRepository.findAll());
        // set the field null
        wishlistItem.setAddedAt(null);

        // Create the WishlistItem, which fails.
        WishlistItemDTO wishlistItemDTO = wishlistItemMapper.toDto(wishlistItem);

        restWishlistItemMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(wishlistItemDTO))
            )
            .andExpect(status().isBadRequest());

        List<WishlistItem> wishlistItemList = wishlistItemRepository.findAll();
        assertThat(wishlistItemList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(wishlistItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllWishlistItems() throws Exception {
        // Initialize the database
        wishlistItemRepository.saveAndFlush(wishlistItem);

        // Get all the wishlistItemList
        restWishlistItemMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(wishlistItem.getId().intValue())))
            .andExpect(jsonPath("$.[*].addedAt").value(hasItem(DEFAULT_ADDED_AT.toString())))
            .andExpect(jsonPath("$.[*].priority").value(hasItem(DEFAULT_PRIORITY)))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES)));
    }

    @Test
    @Transactional
    void getWishlistItem() throws Exception {
        // Initialize the database
        wishlistItemRepository.saveAndFlush(wishlistItem);

        // Get the wishlistItem
        restWishlistItemMockMvc
            .perform(get(ENTITY_API_URL_ID, wishlistItem.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(wishlistItem.getId().intValue()))
            .andExpect(jsonPath("$.addedAt").value(DEFAULT_ADDED_AT.toString()))
            .andExpect(jsonPath("$.priority").value(DEFAULT_PRIORITY))
            .andExpect(jsonPath("$.notes").value(DEFAULT_NOTES));
    }

    @Test
    @Transactional
    void getNonExistingWishlistItem() throws Exception {
        // Get the wishlistItem
        restWishlistItemMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingWishlistItem() throws Exception {
        // Initialize the database
        wishlistItemRepository.saveAndFlush(wishlistItem);

        int databaseSizeBeforeUpdate = wishlistItemRepository.findAll().size();
        wishlistItemSearchRepository.save(wishlistItem);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(wishlistItemSearchRepository.findAll());

        // Update the wishlistItem
        WishlistItem updatedWishlistItem = wishlistItemRepository.findById(wishlistItem.getId()).get();
        // Disconnect from session so that the updates on updatedWishlistItem are not directly saved in db
        em.detach(updatedWishlistItem);
        updatedWishlistItem.addedAt(UPDATED_ADDED_AT).priority(UPDATED_PRIORITY).notes(UPDATED_NOTES);
        WishlistItemDTO wishlistItemDTO = wishlistItemMapper.toDto(updatedWishlistItem);

        restWishlistItemMockMvc
            .perform(
                put(ENTITY_API_URL_ID, wishlistItemDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(wishlistItemDTO))
            )
            .andExpect(status().isOk());

        // Validate the WishlistItem in the database
        List<WishlistItem> wishlistItemList = wishlistItemRepository.findAll();
        assertThat(wishlistItemList).hasSize(databaseSizeBeforeUpdate);
        WishlistItem testWishlistItem = wishlistItemList.get(wishlistItemList.size() - 1);
        assertThat(testWishlistItem.getAddedAt()).isEqualTo(UPDATED_ADDED_AT);
        assertThat(testWishlistItem.getPriority()).isEqualTo(UPDATED_PRIORITY);
        assertThat(testWishlistItem.getNotes()).isEqualTo(UPDATED_NOTES);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(wishlistItemSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<WishlistItem> wishlistItemSearchList = IterableUtils.toList(wishlistItemSearchRepository.findAll());
                WishlistItem testWishlistItemSearch = wishlistItemSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testWishlistItemSearch.getAddedAt()).isEqualTo(UPDATED_ADDED_AT);
                assertThat(testWishlistItemSearch.getPriority()).isEqualTo(UPDATED_PRIORITY);
                assertThat(testWishlistItemSearch.getNotes()).isEqualTo(UPDATED_NOTES);
            });
    }

    @Test
    @Transactional
    void putNonExistingWishlistItem() throws Exception {
        int databaseSizeBeforeUpdate = wishlistItemRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(wishlistItemSearchRepository.findAll());
        wishlistItem.setId(count.incrementAndGet());

        // Create the WishlistItem
        WishlistItemDTO wishlistItemDTO = wishlistItemMapper.toDto(wishlistItem);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restWishlistItemMockMvc
            .perform(
                put(ENTITY_API_URL_ID, wishlistItemDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(wishlistItemDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the WishlistItem in the database
        List<WishlistItem> wishlistItemList = wishlistItemRepository.findAll();
        assertThat(wishlistItemList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(wishlistItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchWishlistItem() throws Exception {
        int databaseSizeBeforeUpdate = wishlistItemRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(wishlistItemSearchRepository.findAll());
        wishlistItem.setId(count.incrementAndGet());

        // Create the WishlistItem
        WishlistItemDTO wishlistItemDTO = wishlistItemMapper.toDto(wishlistItem);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restWishlistItemMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(wishlistItemDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the WishlistItem in the database
        List<WishlistItem> wishlistItemList = wishlistItemRepository.findAll();
        assertThat(wishlistItemList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(wishlistItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamWishlistItem() throws Exception {
        int databaseSizeBeforeUpdate = wishlistItemRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(wishlistItemSearchRepository.findAll());
        wishlistItem.setId(count.incrementAndGet());

        // Create the WishlistItem
        WishlistItemDTO wishlistItemDTO = wishlistItemMapper.toDto(wishlistItem);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restWishlistItemMockMvc
            .perform(
                put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(wishlistItemDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the WishlistItem in the database
        List<WishlistItem> wishlistItemList = wishlistItemRepository.findAll();
        assertThat(wishlistItemList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(wishlistItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateWishlistItemWithPatch() throws Exception {
        // Initialize the database
        wishlistItemRepository.saveAndFlush(wishlistItem);

        int databaseSizeBeforeUpdate = wishlistItemRepository.findAll().size();

        // Update the wishlistItem using partial update
        WishlistItem partialUpdatedWishlistItem = new WishlistItem();
        partialUpdatedWishlistItem.setId(wishlistItem.getId());

        restWishlistItemMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedWishlistItem.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedWishlistItem))
            )
            .andExpect(status().isOk());

        // Validate the WishlistItem in the database
        List<WishlistItem> wishlistItemList = wishlistItemRepository.findAll();
        assertThat(wishlistItemList).hasSize(databaseSizeBeforeUpdate);
        WishlistItem testWishlistItem = wishlistItemList.get(wishlistItemList.size() - 1);
        assertThat(testWishlistItem.getAddedAt()).isEqualTo(DEFAULT_ADDED_AT);
        assertThat(testWishlistItem.getPriority()).isEqualTo(DEFAULT_PRIORITY);
        assertThat(testWishlistItem.getNotes()).isEqualTo(DEFAULT_NOTES);
    }

    @Test
    @Transactional
    void fullUpdateWishlistItemWithPatch() throws Exception {
        // Initialize the database
        wishlistItemRepository.saveAndFlush(wishlistItem);

        int databaseSizeBeforeUpdate = wishlistItemRepository.findAll().size();

        // Update the wishlistItem using partial update
        WishlistItem partialUpdatedWishlistItem = new WishlistItem();
        partialUpdatedWishlistItem.setId(wishlistItem.getId());

        partialUpdatedWishlistItem.addedAt(UPDATED_ADDED_AT).priority(UPDATED_PRIORITY).notes(UPDATED_NOTES);

        restWishlistItemMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedWishlistItem.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedWishlistItem))
            )
            .andExpect(status().isOk());

        // Validate the WishlistItem in the database
        List<WishlistItem> wishlistItemList = wishlistItemRepository.findAll();
        assertThat(wishlistItemList).hasSize(databaseSizeBeforeUpdate);
        WishlistItem testWishlistItem = wishlistItemList.get(wishlistItemList.size() - 1);
        assertThat(testWishlistItem.getAddedAt()).isEqualTo(UPDATED_ADDED_AT);
        assertThat(testWishlistItem.getPriority()).isEqualTo(UPDATED_PRIORITY);
        assertThat(testWishlistItem.getNotes()).isEqualTo(UPDATED_NOTES);
    }

    @Test
    @Transactional
    void patchNonExistingWishlistItem() throws Exception {
        int databaseSizeBeforeUpdate = wishlistItemRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(wishlistItemSearchRepository.findAll());
        wishlistItem.setId(count.incrementAndGet());

        // Create the WishlistItem
        WishlistItemDTO wishlistItemDTO = wishlistItemMapper.toDto(wishlistItem);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restWishlistItemMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, wishlistItemDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(wishlistItemDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the WishlistItem in the database
        List<WishlistItem> wishlistItemList = wishlistItemRepository.findAll();
        assertThat(wishlistItemList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(wishlistItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchWishlistItem() throws Exception {
        int databaseSizeBeforeUpdate = wishlistItemRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(wishlistItemSearchRepository.findAll());
        wishlistItem.setId(count.incrementAndGet());

        // Create the WishlistItem
        WishlistItemDTO wishlistItemDTO = wishlistItemMapper.toDto(wishlistItem);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restWishlistItemMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(wishlistItemDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the WishlistItem in the database
        List<WishlistItem> wishlistItemList = wishlistItemRepository.findAll();
        assertThat(wishlistItemList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(wishlistItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamWishlistItem() throws Exception {
        int databaseSizeBeforeUpdate = wishlistItemRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(wishlistItemSearchRepository.findAll());
        wishlistItem.setId(count.incrementAndGet());

        // Create the WishlistItem
        WishlistItemDTO wishlistItemDTO = wishlistItemMapper.toDto(wishlistItem);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restWishlistItemMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(wishlistItemDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the WishlistItem in the database
        List<WishlistItem> wishlistItemList = wishlistItemRepository.findAll();
        assertThat(wishlistItemList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(wishlistItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteWishlistItem() throws Exception {
        // Initialize the database
        wishlistItemRepository.saveAndFlush(wishlistItem);
        wishlistItemRepository.save(wishlistItem);
        wishlistItemSearchRepository.save(wishlistItem);

        int databaseSizeBeforeDelete = wishlistItemRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(wishlistItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the wishlistItem
        restWishlistItemMockMvc
            .perform(delete(ENTITY_API_URL_ID, wishlistItem.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<WishlistItem> wishlistItemList = wishlistItemRepository.findAll();
        assertThat(wishlistItemList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(wishlistItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchWishlistItem() throws Exception {
        // Initialize the database
        wishlistItem = wishlistItemRepository.saveAndFlush(wishlistItem);
        wishlistItemSearchRepository.save(wishlistItem);

        // Search the wishlistItem
        restWishlistItemMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + wishlistItem.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(wishlistItem.getId().intValue())))
            .andExpect(jsonPath("$.[*].addedAt").value(hasItem(DEFAULT_ADDED_AT.toString())))
            .andExpect(jsonPath("$.[*].priority").value(hasItem(DEFAULT_PRIORITY)))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES)));
    }
}
