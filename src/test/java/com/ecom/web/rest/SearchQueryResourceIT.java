package com.ecom.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ecom.IntegrationTest;
import com.ecom.domain.SearchQuery;
import com.ecom.repository.SearchQueryRepository;
import com.ecom.repository.search.SearchQuerySearchRepository;
import com.ecom.service.dto.SearchQueryDTO;
import com.ecom.service.mapper.SearchQueryMapper;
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
 * Integration tests for the {@link SearchQueryResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class SearchQueryResourceIT {

    private static final String DEFAULT_QUERY = "AAAAAAAAAA";
    private static final String UPDATED_QUERY = "BBBBBBBBBB";

    private static final Integer DEFAULT_RESULTS = 0;
    private static final Integer UPDATED_RESULTS = 1;

    private static final Integer DEFAULT_CLICKTHROUGH = 0;
    private static final Integer UPDATED_CLICKTHROUGH = 1;

    private static final Instant DEFAULT_SEARCH_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_SEARCH_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_SESSION_ID = "AAAAAAAAAA";
    private static final String UPDATED_SESSION_ID = "BBBBBBBBBB";

    private static final String DEFAULT_FILTERS = "AAAAAAAAAA";
    private static final String UPDATED_FILTERS = "BBBBBBBBBB";

    private static final String DEFAULT_SORT_BY = "AAAAAAAAAA";
    private static final String UPDATED_SORT_BY = "BBBBBBBBBB";

    private static final Integer DEFAULT_PAGE_NUMBER = 1;
    private static final Integer UPDATED_PAGE_NUMBER = 2;

    private static final String DEFAULT_IP_ADDRESS = "AAAAAAAAAA";
    private static final String UPDATED_IP_ADDRESS = "BBBBBBBBBB";

    private static final String DEFAULT_USER_AGENT = "AAAAAAAAAA";
    private static final String UPDATED_USER_AGENT = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/search-queries";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/_search/search-queries";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private SearchQueryRepository searchQueryRepository;

    @Autowired
    private SearchQueryMapper searchQueryMapper;

    @Autowired
    private SearchQuerySearchRepository searchQuerySearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restSearchQueryMockMvc;

    private SearchQuery searchQuery;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SearchQuery createEntity(EntityManager em) {
        SearchQuery searchQuery = new SearchQuery()
            .query(DEFAULT_QUERY)
            .results(DEFAULT_RESULTS)
            .clickthrough(DEFAULT_CLICKTHROUGH)
            .searchDate(DEFAULT_SEARCH_DATE)
            .sessionId(DEFAULT_SESSION_ID)
            .filters(DEFAULT_FILTERS)
            .sortBy(DEFAULT_SORT_BY)
            .pageNumber(DEFAULT_PAGE_NUMBER)
            .ipAddress(DEFAULT_IP_ADDRESS)
            .userAgent(DEFAULT_USER_AGENT);
        return searchQuery;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SearchQuery createUpdatedEntity(EntityManager em) {
        SearchQuery searchQuery = new SearchQuery()
            .query(UPDATED_QUERY)
            .results(UPDATED_RESULTS)
            .clickthrough(UPDATED_CLICKTHROUGH)
            .searchDate(UPDATED_SEARCH_DATE)
            .sessionId(UPDATED_SESSION_ID)
            .filters(UPDATED_FILTERS)
            .sortBy(UPDATED_SORT_BY)
            .pageNumber(UPDATED_PAGE_NUMBER)
            .ipAddress(UPDATED_IP_ADDRESS)
            .userAgent(UPDATED_USER_AGENT);
        return searchQuery;
    }

    @AfterEach
    public void cleanupElasticSearchRepository() {
        searchQuerySearchRepository.deleteAll();
        assertThat(searchQuerySearchRepository.count()).isEqualTo(0);
    }

    @BeforeEach
    public void initTest() {
        searchQuery = createEntity(em);
    }

    @Test
    @Transactional
    void createSearchQuery() throws Exception {
        int databaseSizeBeforeCreate = searchQueryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(searchQuerySearchRepository.findAll());
        // Create the SearchQuery
        SearchQueryDTO searchQueryDTO = searchQueryMapper.toDto(searchQuery);
        restSearchQueryMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(searchQueryDTO))
            )
            .andExpect(status().isCreated());

        // Validate the SearchQuery in the database
        List<SearchQuery> searchQueryList = searchQueryRepository.findAll();
        assertThat(searchQueryList).hasSize(databaseSizeBeforeCreate + 1);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(searchQuerySearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });
        SearchQuery testSearchQuery = searchQueryList.get(searchQueryList.size() - 1);
        assertThat(testSearchQuery.getQuery()).isEqualTo(DEFAULT_QUERY);
        assertThat(testSearchQuery.getResults()).isEqualTo(DEFAULT_RESULTS);
        assertThat(testSearchQuery.getClickthrough()).isEqualTo(DEFAULT_CLICKTHROUGH);
        assertThat(testSearchQuery.getSearchDate()).isEqualTo(DEFAULT_SEARCH_DATE);
        assertThat(testSearchQuery.getSessionId()).isEqualTo(DEFAULT_SESSION_ID);
        assertThat(testSearchQuery.getFilters()).isEqualTo(DEFAULT_FILTERS);
        assertThat(testSearchQuery.getSortBy()).isEqualTo(DEFAULT_SORT_BY);
        assertThat(testSearchQuery.getPageNumber()).isEqualTo(DEFAULT_PAGE_NUMBER);
        assertThat(testSearchQuery.getIpAddress()).isEqualTo(DEFAULT_IP_ADDRESS);
        assertThat(testSearchQuery.getUserAgent()).isEqualTo(DEFAULT_USER_AGENT);
    }

    @Test
    @Transactional
    void createSearchQueryWithExistingId() throws Exception {
        // Create the SearchQuery with an existing ID
        searchQuery.setId(1L);
        SearchQueryDTO searchQueryDTO = searchQueryMapper.toDto(searchQuery);

        int databaseSizeBeforeCreate = searchQueryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(searchQuerySearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restSearchQueryMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(searchQueryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SearchQuery in the database
        List<SearchQuery> searchQueryList = searchQueryRepository.findAll();
        assertThat(searchQueryList).hasSize(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(searchQuerySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkQueryIsRequired() throws Exception {
        int databaseSizeBeforeTest = searchQueryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(searchQuerySearchRepository.findAll());
        // set the field null
        searchQuery.setQuery(null);

        // Create the SearchQuery, which fails.
        SearchQueryDTO searchQueryDTO = searchQueryMapper.toDto(searchQuery);

        restSearchQueryMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(searchQueryDTO))
            )
            .andExpect(status().isBadRequest());

        List<SearchQuery> searchQueryList = searchQueryRepository.findAll();
        assertThat(searchQueryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(searchQuerySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkSearchDateIsRequired() throws Exception {
        int databaseSizeBeforeTest = searchQueryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(searchQuerySearchRepository.findAll());
        // set the field null
        searchQuery.setSearchDate(null);

        // Create the SearchQuery, which fails.
        SearchQueryDTO searchQueryDTO = searchQueryMapper.toDto(searchQuery);

        restSearchQueryMockMvc
            .perform(
                post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(searchQueryDTO))
            )
            .andExpect(status().isBadRequest());

        List<SearchQuery> searchQueryList = searchQueryRepository.findAll();
        assertThat(searchQueryList).hasSize(databaseSizeBeforeTest);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(searchQuerySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllSearchQueries() throws Exception {
        // Initialize the database
        searchQueryRepository.saveAndFlush(searchQuery);

        // Get all the searchQueryList
        restSearchQueryMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(searchQuery.getId().intValue())))
            .andExpect(jsonPath("$.[*].query").value(hasItem(DEFAULT_QUERY)))
            .andExpect(jsonPath("$.[*].results").value(hasItem(DEFAULT_RESULTS)))
            .andExpect(jsonPath("$.[*].clickthrough").value(hasItem(DEFAULT_CLICKTHROUGH)))
            .andExpect(jsonPath("$.[*].searchDate").value(hasItem(DEFAULT_SEARCH_DATE.toString())))
            .andExpect(jsonPath("$.[*].sessionId").value(hasItem(DEFAULT_SESSION_ID)))
            .andExpect(jsonPath("$.[*].filters").value(hasItem(DEFAULT_FILTERS)))
            .andExpect(jsonPath("$.[*].sortBy").value(hasItem(DEFAULT_SORT_BY)))
            .andExpect(jsonPath("$.[*].pageNumber").value(hasItem(DEFAULT_PAGE_NUMBER)))
            .andExpect(jsonPath("$.[*].ipAddress").value(hasItem(DEFAULT_IP_ADDRESS)))
            .andExpect(jsonPath("$.[*].userAgent").value(hasItem(DEFAULT_USER_AGENT)));
    }

    @Test
    @Transactional
    void getSearchQuery() throws Exception {
        // Initialize the database
        searchQueryRepository.saveAndFlush(searchQuery);

        // Get the searchQuery
        restSearchQueryMockMvc
            .perform(get(ENTITY_API_URL_ID, searchQuery.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(searchQuery.getId().intValue()))
            .andExpect(jsonPath("$.query").value(DEFAULT_QUERY))
            .andExpect(jsonPath("$.results").value(DEFAULT_RESULTS))
            .andExpect(jsonPath("$.clickthrough").value(DEFAULT_CLICKTHROUGH))
            .andExpect(jsonPath("$.searchDate").value(DEFAULT_SEARCH_DATE.toString()))
            .andExpect(jsonPath("$.sessionId").value(DEFAULT_SESSION_ID))
            .andExpect(jsonPath("$.filters").value(DEFAULT_FILTERS))
            .andExpect(jsonPath("$.sortBy").value(DEFAULT_SORT_BY))
            .andExpect(jsonPath("$.pageNumber").value(DEFAULT_PAGE_NUMBER))
            .andExpect(jsonPath("$.ipAddress").value(DEFAULT_IP_ADDRESS))
            .andExpect(jsonPath("$.userAgent").value(DEFAULT_USER_AGENT));
    }

    @Test
    @Transactional
    void getNonExistingSearchQuery() throws Exception {
        // Get the searchQuery
        restSearchQueryMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingSearchQuery() throws Exception {
        // Initialize the database
        searchQueryRepository.saveAndFlush(searchQuery);

        int databaseSizeBeforeUpdate = searchQueryRepository.findAll().size();
        searchQuerySearchRepository.save(searchQuery);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(searchQuerySearchRepository.findAll());

        // Update the searchQuery
        SearchQuery updatedSearchQuery = searchQueryRepository.findById(searchQuery.getId()).get();
        // Disconnect from session so that the updates on updatedSearchQuery are not directly saved in db
        em.detach(updatedSearchQuery);
        updatedSearchQuery
            .query(UPDATED_QUERY)
            .results(UPDATED_RESULTS)
            .clickthrough(UPDATED_CLICKTHROUGH)
            .searchDate(UPDATED_SEARCH_DATE)
            .sessionId(UPDATED_SESSION_ID)
            .filters(UPDATED_FILTERS)
            .sortBy(UPDATED_SORT_BY)
            .pageNumber(UPDATED_PAGE_NUMBER)
            .ipAddress(UPDATED_IP_ADDRESS)
            .userAgent(UPDATED_USER_AGENT);
        SearchQueryDTO searchQueryDTO = searchQueryMapper.toDto(updatedSearchQuery);

        restSearchQueryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, searchQueryDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(searchQueryDTO))
            )
            .andExpect(status().isOk());

        // Validate the SearchQuery in the database
        List<SearchQuery> searchQueryList = searchQueryRepository.findAll();
        assertThat(searchQueryList).hasSize(databaseSizeBeforeUpdate);
        SearchQuery testSearchQuery = searchQueryList.get(searchQueryList.size() - 1);
        assertThat(testSearchQuery.getQuery()).isEqualTo(UPDATED_QUERY);
        assertThat(testSearchQuery.getResults()).isEqualTo(UPDATED_RESULTS);
        assertThat(testSearchQuery.getClickthrough()).isEqualTo(UPDATED_CLICKTHROUGH);
        assertThat(testSearchQuery.getSearchDate()).isEqualTo(UPDATED_SEARCH_DATE);
        assertThat(testSearchQuery.getSessionId()).isEqualTo(UPDATED_SESSION_ID);
        assertThat(testSearchQuery.getFilters()).isEqualTo(UPDATED_FILTERS);
        assertThat(testSearchQuery.getSortBy()).isEqualTo(UPDATED_SORT_BY);
        assertThat(testSearchQuery.getPageNumber()).isEqualTo(UPDATED_PAGE_NUMBER);
        assertThat(testSearchQuery.getIpAddress()).isEqualTo(UPDATED_IP_ADDRESS);
        assertThat(testSearchQuery.getUserAgent()).isEqualTo(UPDATED_USER_AGENT);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(searchQuerySearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<SearchQuery> searchQuerySearchList = IterableUtils.toList(searchQuerySearchRepository.findAll());
                SearchQuery testSearchQuerySearch = searchQuerySearchList.get(searchDatabaseSizeAfter - 1);
                assertThat(testSearchQuerySearch.getQuery()).isEqualTo(UPDATED_QUERY);
                assertThat(testSearchQuerySearch.getResults()).isEqualTo(UPDATED_RESULTS);
                assertThat(testSearchQuerySearch.getClickthrough()).isEqualTo(UPDATED_CLICKTHROUGH);
                assertThat(testSearchQuerySearch.getSearchDate()).isEqualTo(UPDATED_SEARCH_DATE);
                assertThat(testSearchQuerySearch.getSessionId()).isEqualTo(UPDATED_SESSION_ID);
                assertThat(testSearchQuerySearch.getFilters()).isEqualTo(UPDATED_FILTERS);
                assertThat(testSearchQuerySearch.getSortBy()).isEqualTo(UPDATED_SORT_BY);
                assertThat(testSearchQuerySearch.getPageNumber()).isEqualTo(UPDATED_PAGE_NUMBER);
                assertThat(testSearchQuerySearch.getIpAddress()).isEqualTo(UPDATED_IP_ADDRESS);
                assertThat(testSearchQuerySearch.getUserAgent()).isEqualTo(UPDATED_USER_AGENT);
            });
    }

    @Test
    @Transactional
    void putNonExistingSearchQuery() throws Exception {
        int databaseSizeBeforeUpdate = searchQueryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(searchQuerySearchRepository.findAll());
        searchQuery.setId(count.incrementAndGet());

        // Create the SearchQuery
        SearchQueryDTO searchQueryDTO = searchQueryMapper.toDto(searchQuery);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSearchQueryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, searchQueryDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(searchQueryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SearchQuery in the database
        List<SearchQuery> searchQueryList = searchQueryRepository.findAll();
        assertThat(searchQueryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(searchQuerySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchSearchQuery() throws Exception {
        int databaseSizeBeforeUpdate = searchQueryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(searchQuerySearchRepository.findAll());
        searchQuery.setId(count.incrementAndGet());

        // Create the SearchQuery
        SearchQueryDTO searchQueryDTO = searchQueryMapper.toDto(searchQuery);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSearchQueryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(searchQueryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SearchQuery in the database
        List<SearchQuery> searchQueryList = searchQueryRepository.findAll();
        assertThat(searchQueryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(searchQuerySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamSearchQuery() throws Exception {
        int databaseSizeBeforeUpdate = searchQueryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(searchQuerySearchRepository.findAll());
        searchQuery.setId(count.incrementAndGet());

        // Create the SearchQuery
        SearchQueryDTO searchQueryDTO = searchQueryMapper.toDto(searchQuery);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSearchQueryMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(TestUtil.convertObjectToJsonBytes(searchQueryDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the SearchQuery in the database
        List<SearchQuery> searchQueryList = searchQueryRepository.findAll();
        assertThat(searchQueryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(searchQuerySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateSearchQueryWithPatch() throws Exception {
        // Initialize the database
        searchQueryRepository.saveAndFlush(searchQuery);

        int databaseSizeBeforeUpdate = searchQueryRepository.findAll().size();

        // Update the searchQuery using partial update
        SearchQuery partialUpdatedSearchQuery = new SearchQuery();
        partialUpdatedSearchQuery.setId(searchQuery.getId());

        partialUpdatedSearchQuery
            .sessionId(UPDATED_SESSION_ID)
            .sortBy(UPDATED_SORT_BY)
            .pageNumber(UPDATED_PAGE_NUMBER)
            .ipAddress(UPDATED_IP_ADDRESS);

        restSearchQueryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSearchQuery.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedSearchQuery))
            )
            .andExpect(status().isOk());

        // Validate the SearchQuery in the database
        List<SearchQuery> searchQueryList = searchQueryRepository.findAll();
        assertThat(searchQueryList).hasSize(databaseSizeBeforeUpdate);
        SearchQuery testSearchQuery = searchQueryList.get(searchQueryList.size() - 1);
        assertThat(testSearchQuery.getQuery()).isEqualTo(DEFAULT_QUERY);
        assertThat(testSearchQuery.getResults()).isEqualTo(DEFAULT_RESULTS);
        assertThat(testSearchQuery.getClickthrough()).isEqualTo(DEFAULT_CLICKTHROUGH);
        assertThat(testSearchQuery.getSearchDate()).isEqualTo(DEFAULT_SEARCH_DATE);
        assertThat(testSearchQuery.getSessionId()).isEqualTo(UPDATED_SESSION_ID);
        assertThat(testSearchQuery.getFilters()).isEqualTo(DEFAULT_FILTERS);
        assertThat(testSearchQuery.getSortBy()).isEqualTo(UPDATED_SORT_BY);
        assertThat(testSearchQuery.getPageNumber()).isEqualTo(UPDATED_PAGE_NUMBER);
        assertThat(testSearchQuery.getIpAddress()).isEqualTo(UPDATED_IP_ADDRESS);
        assertThat(testSearchQuery.getUserAgent()).isEqualTo(DEFAULT_USER_AGENT);
    }

    @Test
    @Transactional
    void fullUpdateSearchQueryWithPatch() throws Exception {
        // Initialize the database
        searchQueryRepository.saveAndFlush(searchQuery);

        int databaseSizeBeforeUpdate = searchQueryRepository.findAll().size();

        // Update the searchQuery using partial update
        SearchQuery partialUpdatedSearchQuery = new SearchQuery();
        partialUpdatedSearchQuery.setId(searchQuery.getId());

        partialUpdatedSearchQuery
            .query(UPDATED_QUERY)
            .results(UPDATED_RESULTS)
            .clickthrough(UPDATED_CLICKTHROUGH)
            .searchDate(UPDATED_SEARCH_DATE)
            .sessionId(UPDATED_SESSION_ID)
            .filters(UPDATED_FILTERS)
            .sortBy(UPDATED_SORT_BY)
            .pageNumber(UPDATED_PAGE_NUMBER)
            .ipAddress(UPDATED_IP_ADDRESS)
            .userAgent(UPDATED_USER_AGENT);

        restSearchQueryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSearchQuery.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedSearchQuery))
            )
            .andExpect(status().isOk());

        // Validate the SearchQuery in the database
        List<SearchQuery> searchQueryList = searchQueryRepository.findAll();
        assertThat(searchQueryList).hasSize(databaseSizeBeforeUpdate);
        SearchQuery testSearchQuery = searchQueryList.get(searchQueryList.size() - 1);
        assertThat(testSearchQuery.getQuery()).isEqualTo(UPDATED_QUERY);
        assertThat(testSearchQuery.getResults()).isEqualTo(UPDATED_RESULTS);
        assertThat(testSearchQuery.getClickthrough()).isEqualTo(UPDATED_CLICKTHROUGH);
        assertThat(testSearchQuery.getSearchDate()).isEqualTo(UPDATED_SEARCH_DATE);
        assertThat(testSearchQuery.getSessionId()).isEqualTo(UPDATED_SESSION_ID);
        assertThat(testSearchQuery.getFilters()).isEqualTo(UPDATED_FILTERS);
        assertThat(testSearchQuery.getSortBy()).isEqualTo(UPDATED_SORT_BY);
        assertThat(testSearchQuery.getPageNumber()).isEqualTo(UPDATED_PAGE_NUMBER);
        assertThat(testSearchQuery.getIpAddress()).isEqualTo(UPDATED_IP_ADDRESS);
        assertThat(testSearchQuery.getUserAgent()).isEqualTo(UPDATED_USER_AGENT);
    }

    @Test
    @Transactional
    void patchNonExistingSearchQuery() throws Exception {
        int databaseSizeBeforeUpdate = searchQueryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(searchQuerySearchRepository.findAll());
        searchQuery.setId(count.incrementAndGet());

        // Create the SearchQuery
        SearchQueryDTO searchQueryDTO = searchQueryMapper.toDto(searchQuery);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSearchQueryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, searchQueryDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(searchQueryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SearchQuery in the database
        List<SearchQuery> searchQueryList = searchQueryRepository.findAll();
        assertThat(searchQueryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(searchQuerySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchSearchQuery() throws Exception {
        int databaseSizeBeforeUpdate = searchQueryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(searchQuerySearchRepository.findAll());
        searchQuery.setId(count.incrementAndGet());

        // Create the SearchQuery
        SearchQueryDTO searchQueryDTO = searchQueryMapper.toDto(searchQuery);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSearchQueryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(searchQueryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SearchQuery in the database
        List<SearchQuery> searchQueryList = searchQueryRepository.findAll();
        assertThat(searchQueryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(searchQuerySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamSearchQuery() throws Exception {
        int databaseSizeBeforeUpdate = searchQueryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(searchQuerySearchRepository.findAll());
        searchQuery.setId(count.incrementAndGet());

        // Create the SearchQuery
        SearchQueryDTO searchQueryDTO = searchQueryMapper.toDto(searchQuery);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSearchQueryMockMvc
            .perform(
                patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(TestUtil.convertObjectToJsonBytes(searchQueryDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the SearchQuery in the database
        List<SearchQuery> searchQueryList = searchQueryRepository.findAll();
        assertThat(searchQueryList).hasSize(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(searchQuerySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteSearchQuery() throws Exception {
        // Initialize the database
        searchQueryRepository.saveAndFlush(searchQuery);
        searchQueryRepository.save(searchQuery);
        searchQuerySearchRepository.save(searchQuery);

        int databaseSizeBeforeDelete = searchQueryRepository.findAll().size();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(searchQuerySearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the searchQuery
        restSearchQueryMockMvc
            .perform(delete(ENTITY_API_URL_ID, searchQuery.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<SearchQuery> searchQueryList = searchQueryRepository.findAll();
        assertThat(searchQueryList).hasSize(databaseSizeBeforeDelete - 1);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(searchQuerySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchSearchQuery() throws Exception {
        // Initialize the database
        searchQuery = searchQueryRepository.saveAndFlush(searchQuery);
        searchQuerySearchRepository.save(searchQuery);

        // Search the searchQuery
        restSearchQueryMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + searchQuery.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(searchQuery.getId().intValue())))
            .andExpect(jsonPath("$.[*].query").value(hasItem(DEFAULT_QUERY)))
            .andExpect(jsonPath("$.[*].results").value(hasItem(DEFAULT_RESULTS)))
            .andExpect(jsonPath("$.[*].clickthrough").value(hasItem(DEFAULT_CLICKTHROUGH)))
            .andExpect(jsonPath("$.[*].searchDate").value(hasItem(DEFAULT_SEARCH_DATE.toString())))
            .andExpect(jsonPath("$.[*].sessionId").value(hasItem(DEFAULT_SESSION_ID)))
            .andExpect(jsonPath("$.[*].filters").value(hasItem(DEFAULT_FILTERS)))
            .andExpect(jsonPath("$.[*].sortBy").value(hasItem(DEFAULT_SORT_BY)))
            .andExpect(jsonPath("$.[*].pageNumber").value(hasItem(DEFAULT_PAGE_NUMBER)))
            .andExpect(jsonPath("$.[*].ipAddress").value(hasItem(DEFAULT_IP_ADDRESS)))
            .andExpect(jsonPath("$.[*].userAgent").value(hasItem(DEFAULT_USER_AGENT)));
    }
}
