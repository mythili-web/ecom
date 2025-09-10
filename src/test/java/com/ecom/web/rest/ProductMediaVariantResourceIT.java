package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.ProductMediaVariant;
import com.ecom.domain.User;
import com.ecom.repository.ProductMediaVariantRepository;
import com.ecom.repository.search.ProductMediaVariantSearchRepository;
import com.ecom.service.dto.ProductMediaVariantDTO;
import com.ecom.service.mapper.ProductMediaVariantMapper;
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
 * Integration tests for the {@link ProductMediaVariantResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ProductMediaVariantResourceIT {

    private static final String DEFAULT_VARIANT_ATTRIBUTE_VALUES = "AAAAAAAAAA";
    private static final String UPDATED_VARIANT_ATTRIBUTE_VALUES = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_MAIN = false;
    private static final Boolean UPDATED_IS_MAIN = true;

    private static final Integer DEFAULT_SORT_ORDER = 1;
    private static final Integer UPDATED_SORT_ORDER = 2;

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_MODIFIED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_MODIFIED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/product-media-variants";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/product-media-variants";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ProductMediaVariantRepository productMediaVariantRepository;

    @Autowired
    private ProductMediaVariantMapper productMediaVariantMapper;

    @Autowired
    private ProductMediaVariantSearchRepository productMediaVariantSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restProductMediaVariantMockMvc;

    private ProductMediaVariant productMediaVariant;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ProductMediaVariant createEntity(EntityManager em) {
        ProductMediaVariant productMediaVariant = new ProductMediaVariant()
            .variantAttributeValues(DEFAULT_VARIANT_ATTRIBUTE_VALUES)
            .isMain(DEFAULT_IS_MAIN)
            .sortOrder(DEFAULT_SORT_ORDER)
            .createdDate(DEFAULT_CREATED_DATE)
            .modifiedDate(DEFAULT_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        productMediaVariant.setCreatedBy(user);
        return productMediaVariant;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ProductMediaVariant createUpdatedEntity(EntityManager em) {
        ProductMediaVariant productMediaVariant = new ProductMediaVariant()
            .variantAttributeValues(UPDATED_VARIANT_ATTRIBUTE_VALUES)
            .isMain(UPDATED_IS_MAIN)
            .sortOrder(UPDATED_SORT_ORDER)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        // Add required entity
        User user = UserResourceIT.createEntity(em);
        em.persist(user);
        em.flush();
        productMediaVariant.setCreatedBy(user);
        return productMediaVariant;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        productMediaVariantSearchRepository.deleteAll();
        assertThat(productMediaVariantSearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        productMediaVariant = createEntity(em);
    }

    @Test
    @Transactional
    void createProductMediaVariant() throws Exception {
        int databaseSizeBeforeCreate = productMediaVariantRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productMediaVariantSearchRepository.findAll());
        // Create the ProductMediaVariant
        ProductMediaVariantDTO productMediaVariantDTO = productMediaVariantMapper.toDto(productMediaVariant);
        restProductMediaVariantMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productMediaVariantDTO))
            )
            .andExpect(status().isCreated());

        // Validate the ProductMediaVariant in the database
        List<ProductMediaVariant> productMediaVariantList = productMediaVariantRepository.findAll();
        assertThat(productMediaVariantList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(productMediaVariantSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        ProductMediaVariant testProductMediaVariant = productMediaVariantList.get(productMediaVariantList.size() - 1);
        assertThat(testProductMediaVariant.getVariantAttributeValues()).isEqualTo(DEFAULT_VARIANT_ATTRIBUTE_VALUES);
        assertThat(testProductMediaVariant.getIsMain()).isEqualTo(DEFAULT_IS_MAIN);
        assertThat(testProductMediaVariant.getSortOrder()).isEqualTo(DEFAULT_SORT_ORDER);
        assertThat(testProductMediaVariant.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testProductMediaVariant.getModifiedDate()).isEqualTo(DEFAULT_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void createProductMediaVariantWithExistingId() throws Exception {
        // Create the ProductMediaVariant with an existing ID
        productMediaVariant.setId(1L);
        ProductMediaVariantDTO productMediaVariantDTO = productMediaVariantMapper.toDto(productMediaVariant);

        int databaseSizeBeforeCreate = productMediaVariantRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productMediaVariantSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restProductMediaVariantMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productMediaVariantDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductMediaVariant in the database
        List<ProductMediaVariant> productMediaVariantList = productMediaVariantRepository.findAll();
        assertThat(productMediaVariantList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productMediaVariantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkVariantAttributeValuesIsRequired() throws Exception {
        int databaseSizeBeforeTest = productMediaVariantRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productMediaVariantSearchRepository.findAll());
        // set the field null
        productMediaVariant.setVariantAttributeValues(null);

        // Create the ProductMediaVariant, which fails.
        ProductMediaVariantDTO productMediaVariantDTO = productMediaVariantMapper.toDto(productMediaVariant);

        restProductMediaVariantMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productMediaVariantDTO))
            )
            .andExpect(status().isBadRequest());

        List<ProductMediaVariant> productMediaVariantList = productMediaVariantRepository.findAll();
        assertThat(productMediaVariantList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productMediaVariantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = productMediaVariantRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productMediaVariantSearchRepository.findAll());
        // set the field null
        productMediaVariant.setCreatedDate(null);

        // Create the ProductMediaVariant, which fails.
        ProductMediaVariantDTO productMediaVariantDTO = productMediaVariantMapper.toDto(productMediaVariant);

        restProductMediaVariantMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productMediaVariantDTO))
            )
            .andExpect(status().isBadRequest());

        List<ProductMediaVariant> productMediaVariantList = productMediaVariantRepository.findAll();
        assertThat(productMediaVariantList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productMediaVariantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllProductMediaVariants() throws Exception {
        // Initialize the database
        productMediaVariantRepository.saveAndFlush(productMediaVariant);

        // Get all the productMediaVariantList
        restProductMediaVariantMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(productMediaVariant.getId().intValue())))
            .andExpect(jsonPath("$.[*].variantAttributeValues").value(hasItem(DEFAULT_VARIANT_ATTRIBUTE_VALUES)))
            .andExpect(jsonPath("$.[*].isMain").value(hasItem(DEFAULT_IS_MAIN.booleanValue())))
            .andExpect(jsonPath("$.[*].sortOrder").value(hasItem(DEFAULT_SORT_ORDER)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }

    @Test
    @Transactional
    void getProductMediaVariant() throws Exception {
        // Initialize the database
        productMediaVariantRepository.saveAndFlush(productMediaVariant);

        // Get the productMediaVariant
        restProductMediaVariantMockMvc
            .perform(get(ENTITY_API_URL_ID, productMediaVariant.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(productMediaVariant.getId().intValue()))
            .andExpect(jsonPath("$.variantAttributeValues").value(DEFAULT_VARIANT_ATTRIBUTE_VALUES))
            .andExpect(jsonPath("$.isMain").value(DEFAULT_IS_MAIN.booleanValue()))
            .andExpect(jsonPath("$.sortOrder").value(DEFAULT_SORT_ORDER))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.modifiedDate").value(DEFAULT_MODIFIED_DATE.toString()));
    }

    @Test
    @Transactional
    void getNonExistingProductMediaVariant() throws Exception {
        // Get the productMediaVariant
        restProductMediaVariantMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingProductMediaVariant() throws Exception {
        // Initialize the database
        productMediaVariantRepository.saveAndFlush(productMediaVariant);

        int databaseSizeBeforeUpdate = productMediaVariantRepository.findAll().size();
        productMediaVariantSearchRepository.save(productMediaVariant);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productMediaVariantSearchRepository.findAll());

        // Update the productMediaVariant
        ProductMediaVariant updatedProductMediaVariant = productMediaVariantRepository.findById(productMediaVariant.getId()).get();
        // Disconnect from session so that the updates on updatedProductMediaVariant are not directly saved in db
        em.detach(updatedProductMediaVariant);
        updatedProductMediaVariant
            .variantAttributeValues(UPDATED_VARIANT_ATTRIBUTE_VALUES)
            .isMain(UPDATED_IS_MAIN)
            .sortOrder(UPDATED_SORT_ORDER)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);
        ProductMediaVariantDTO productMediaVariantDTO = productMediaVariantMapper.toDto(updatedProductMediaVariant);

        restProductMediaVariantMockMvc
            .perform(
                put(ENTITY_API_URL_ID, productMediaVariantDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productMediaVariantDTO))
            )
            .andExpect(status().isOk());

        // Validate the ProductMediaVariant in the database
        List<ProductMediaVariant> productMediaVariantList = productMediaVariantRepository.findAll();
        assertThat(productMediaVariantList).hasSize(databaseSizeBeforeUpdate);
        ProductMediaVariant testProductMediaVariant = productMediaVariantList.get(productMediaVariantList.size() - 1);
        assertThat(testProductMediaVariant.getVariantAttributeValues()).isEqualTo(UPDATED_VARIANT_ATTRIBUTE_VALUES);
        assertThat(testProductMediaVariant.getIsMain()).isEqualTo(UPDATED_IS_MAIN);
        assertThat(testProductMediaVariant.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
        assertThat(testProductMediaVariant.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testProductMediaVariant.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(productMediaVariantSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<ProductMediaVariant> productMediaVariantSearchList = IterableUtils.toList(
                    productMediaVariantSearchRepository.findAll()
                );
                ProductMediaVariant testProductMediaVariantSearch = productMediaVariantSearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testProductMediaVariantSearch.getVariantAttributeValues()).isEqualTo(UPDATED_VARIANT_ATTRIBUTE_VALUES);
                assertThat(testProductMediaVariantSearch.getIsMain()).isEqualTo(UPDATED_IS_MAIN);
                assertThat(testProductMediaVariantSearch.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
                assertThat(testProductMediaVariantSearch.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
                assertThat(testProductMediaVariantSearch.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
            });
    }

    @Test
    @Transactional
    void putNonExistingProductMediaVariant() throws Exception {
        int databaseSizeBeforeUpdate = productMediaVariantRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productMediaVariantSearchRepository.findAll());
        productMediaVariant.setId(count.incrementAndGet());

        // Create the ProductMediaVariant
        ProductMediaVariantDTO productMediaVariantDTO = productMediaVariantMapper.toDto(productMediaVariant);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restProductMediaVariantMockMvc
            .perform(
                put(ENTITY_API_URL_ID, productMediaVariantDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productMediaVariantDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductMediaVariant in the database
        List<ProductMediaVariant> productMediaVariantList = productMediaVariantRepository.findAll();
        assertThat(productMediaVariantList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productMediaVariantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchProductMediaVariant() throws Exception {
        int databaseSizeBeforeUpdate = productMediaVariantRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productMediaVariantSearchRepository.findAll());
        productMediaVariant.setId(count.incrementAndGet());

        // Create the ProductMediaVariant
        ProductMediaVariantDTO productMediaVariantDTO = productMediaVariantMapper.toDto(productMediaVariant);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductMediaVariantMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productMediaVariantDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductMediaVariant in the database
        List<ProductMediaVariant> productMediaVariantList = productMediaVariantRepository.findAll();
        assertThat(productMediaVariantList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productMediaVariantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamProductMediaVariant() throws Exception {
        int databaseSizeBeforeUpdate = productMediaVariantRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productMediaVariantSearchRepository.findAll());
        productMediaVariant.setId(count.incrementAndGet());

        // Create the ProductMediaVariant
        ProductMediaVariantDTO productMediaVariantDTO = productMediaVariantMapper.toDto(productMediaVariant);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductMediaVariantMockMvc
            .perform(
                put(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(productMediaVariantDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the ProductMediaVariant in the database
        List<ProductMediaVariant> productMediaVariantList = productMediaVariantRepository.findAll();
        assertThat(productMediaVariantList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productMediaVariantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateProductMediaVariantWithPatch() throws Exception {
        // Initialize the database
        productMediaVariantRepository.saveAndFlush(productMediaVariant);

        int databaseSizeBeforeUpdate = productMediaVariantRepository.findAll().size();

        // Update the productMediaVariant using partial update
        ProductMediaVariant partialUpdatedProductMediaVariant = new ProductMediaVariant();
        partialUpdatedProductMediaVariant.setId(productMediaVariant.getId());

        partialUpdatedProductMediaVariant.isMain(UPDATED_IS_MAIN).modifiedDate(UPDATED_MODIFIED_DATE);

        restProductMediaVariantMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedProductMediaVariant.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedProductMediaVariant))
            )
            .andExpect(status().isOk());

        // Validate the ProductMediaVariant in the database
        List<ProductMediaVariant> productMediaVariantList = productMediaVariantRepository.findAll();
        assertThat(productMediaVariantList).hasSize(databaseSizeBeforeUpdate);
        ProductMediaVariant testProductMediaVariant = productMediaVariantList.get(productMediaVariantList.size() - 1);
        assertThat(testProductMediaVariant.getVariantAttributeValues()).isEqualTo(DEFAULT_VARIANT_ATTRIBUTE_VALUES);
        assertThat(testProductMediaVariant.getIsMain()).isEqualTo(UPDATED_IS_MAIN);
        assertThat(testProductMediaVariant.getSortOrder()).isEqualTo(DEFAULT_SORT_ORDER);
        assertThat(testProductMediaVariant.getCreatedDate()).isEqualTo(DEFAULT_CREATED_DATE);
        assertThat(testProductMediaVariant.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void fullUpdateProductMediaVariantWithPatch() throws Exception {
        // Initialize the database
        productMediaVariantRepository.saveAndFlush(productMediaVariant);

        int databaseSizeBeforeUpdate = productMediaVariantRepository.findAll().size();

        // Update the productMediaVariant using partial update
        ProductMediaVariant partialUpdatedProductMediaVariant = new ProductMediaVariant();
        partialUpdatedProductMediaVariant.setId(productMediaVariant.getId());

        partialUpdatedProductMediaVariant
            .variantAttributeValues(UPDATED_VARIANT_ATTRIBUTE_VALUES)
            .isMain(UPDATED_IS_MAIN)
            .sortOrder(UPDATED_SORT_ORDER)
            .createdDate(UPDATED_CREATED_DATE)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restProductMediaVariantMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedProductMediaVariant.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedProductMediaVariant))
            )
            .andExpect(status().isOk());

        // Validate the ProductMediaVariant in the database
        List<ProductMediaVariant> productMediaVariantList = productMediaVariantRepository.findAll();
        assertThat(productMediaVariantList).hasSize(databaseSizeBeforeUpdate);
        ProductMediaVariant testProductMediaVariant = productMediaVariantList.get(productMediaVariantList.size() - 1);
        assertThat(testProductMediaVariant.getVariantAttributeValues()).isEqualTo(UPDATED_VARIANT_ATTRIBUTE_VALUES);
        assertThat(testProductMediaVariant.getIsMain()).isEqualTo(UPDATED_IS_MAIN);
        assertThat(testProductMediaVariant.getSortOrder()).isEqualTo(UPDATED_SORT_ORDER);
        assertThat(testProductMediaVariant.getCreatedDate()).isEqualTo(UPDATED_CREATED_DATE);
        assertThat(testProductMediaVariant.getModifiedDate()).isEqualTo(UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void patchNonExistingProductMediaVariant() throws Exception {
        int databaseSizeBeforeUpdate = productMediaVariantRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productMediaVariantSearchRepository.findAll());
        productMediaVariant.setId(count.incrementAndGet());

        // Create the ProductMediaVariant
        ProductMediaVariantDTO productMediaVariantDTO = productMediaVariantMapper.toDto(productMediaVariant);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restProductMediaVariantMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, productMediaVariantDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(productMediaVariantDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductMediaVariant in the database
        List<ProductMediaVariant> productMediaVariantList = productMediaVariantRepository.findAll();
        assertThat(productMediaVariantList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productMediaVariantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchProductMediaVariant() throws Exception {
        int databaseSizeBeforeUpdate = productMediaVariantRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productMediaVariantSearchRepository.findAll());
        productMediaVariant.setId(count.incrementAndGet());

        // Create the ProductMediaVariant
        ProductMediaVariantDTO productMediaVariantDTO = productMediaVariantMapper.toDto(productMediaVariant);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductMediaVariantMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(productMediaVariantDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductMediaVariant in the database
        List<ProductMediaVariant> productMediaVariantList = productMediaVariantRepository.findAll();
        assertThat(productMediaVariantList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productMediaVariantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamProductMediaVariant() throws Exception {
        int databaseSizeBeforeUpdate = productMediaVariantRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productMediaVariantSearchRepository.findAll());
        productMediaVariant.setId(count.incrementAndGet());

        // Create the ProductMediaVariant
        ProductMediaVariantDTO productMediaVariantDTO = productMediaVariantMapper.toDto(productMediaVariant);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductMediaVariantMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(productMediaVariantDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the ProductMediaVariant in the database
        List<ProductMediaVariant> productMediaVariantList = productMediaVariantRepository.findAll();
        assertThat(productMediaVariantList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productMediaVariantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteProductMediaVariant() throws Exception {
        // Initialize the database
        productMediaVariantRepository.saveAndFlush(productMediaVariant);
        productMediaVariantRepository.save(productMediaVariant);
        productMediaVariantSearchRepository.save(productMediaVariant);

        int databaseSizeBeforeDelete = productMediaVariantRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(productMediaVariantSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the productMediaVariant
        restProductMediaVariantMockMvc
            .perform(delete(ENTITY_API_URL_ID, productMediaVariant.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<ProductMediaVariant> productMediaVariantList = productMediaVariantRepository.findAll();
        assertThat(productMediaVariantList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(productMediaVariantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchProductMediaVariant() throws Exception {
        // Initialize the database
        productMediaVariant = productMediaVariantRepository.saveAndFlush(productMediaVariant);
        productMediaVariantSearchRepository.save(productMediaVariant);

        // Search the productMediaVariant
        restProductMediaVariantMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + productMediaVariant.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(productMediaVariant.getId().intValue())))
            .andExpect(jsonPath("$.[*].variantAttributeValues").value(hasItem(DEFAULT_VARIANT_ATTRIBUTE_VALUES)))
            .andExpect(jsonPath("$.[*].isMain").value(hasItem(DEFAULT_IS_MAIN.booleanValue())))
            .andExpect(jsonPath("$.[*].sortOrder").value(hasItem(DEFAULT_SORT_ORDER)))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }
}
