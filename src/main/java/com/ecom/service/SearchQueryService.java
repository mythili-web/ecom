package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.SearchQuery;
import com.ecom.repository.SearchQueryRepository;
import com.ecom.repository.search.SearchQuerySearchRepository;
import com.ecom.service.dto.SearchQueryDTO;
import com.ecom.service.mapper.SearchQueryMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link SearchQuery}.
 */
@Service
@Transactional
public class SearchQueryService {

    private final Logger log = LoggerFactory.getLogger(SearchQueryService.class);

    private final SearchQueryRepository searchQueryRepository;

    private final SearchQueryMapper searchQueryMapper;

    private final SearchQuerySearchRepository searchQuerySearchRepository;

    public SearchQueryService(
        SearchQueryRepository searchQueryRepository,
        SearchQueryMapper searchQueryMapper,
        SearchQuerySearchRepository searchQuerySearchRepository
    ) {
        this.searchQueryRepository = searchQueryRepository;
        this.searchQueryMapper = searchQueryMapper;
        this.searchQuerySearchRepository = searchQuerySearchRepository;
    }

    /**
     * Save a searchQuery.
     *
     * @param searchQueryDTO the entity to save.
     * @return the persisted entity.
     */
    public SearchQueryDTO save(SearchQueryDTO searchQueryDTO) {
        log.debug("Request to save SearchQuery : {}", searchQueryDTO);
        SearchQuery searchQuery = searchQueryMapper.toEntity(searchQueryDTO);
        searchQuery = searchQueryRepository.save(searchQuery);
        SearchQueryDTO result = searchQueryMapper.toDto(searchQuery);
        searchQuerySearchRepository.index(searchQuery);
        return result;
    }

    /**
     * Update a searchQuery.
     *
     * @param searchQueryDTO the entity to save.
     * @return the persisted entity.
     */
    public SearchQueryDTO update(SearchQueryDTO searchQueryDTO) {
        log.debug("Request to update SearchQuery : {}", searchQueryDTO);
        SearchQuery searchQuery = searchQueryMapper.toEntity(searchQueryDTO);
        searchQuery = searchQueryRepository.save(searchQuery);
        SearchQueryDTO result = searchQueryMapper.toDto(searchQuery);
        searchQuerySearchRepository.index(searchQuery);
        return result;
    }

    /**
     * Partially update a searchQuery.
     *
     * @param searchQueryDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<SearchQueryDTO> partialUpdate(SearchQueryDTO searchQueryDTO) {
        log.debug("Request to partially update SearchQuery : {}", searchQueryDTO);

        return searchQueryRepository
            .findById(searchQueryDTO.getId())
            .map(existingSearchQuery -> {
                searchQueryMapper.partialUpdate(existingSearchQuery, searchQueryDTO);

                return existingSearchQuery;
            })
            .map(searchQueryRepository::save)
            .map(savedSearchQuery -> {
                searchQuerySearchRepository.save(savedSearchQuery);

                return savedSearchQuery;
            })
            .map(searchQueryMapper::toDto);
    }

    /**
     * Get all the searchQueries.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<SearchQueryDTO> findAll(Pageable pageable) {
        log.debug("Request to get all SearchQueries");
        return searchQueryRepository.findAll(pageable).map(searchQueryMapper::toDto);
    }

    /**
     * Get one searchQuery by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<SearchQueryDTO> findOne(Long id) {
        log.debug("Request to get SearchQuery : {}", id);
        return searchQueryRepository.findById(id).map(searchQueryMapper::toDto);
    }

    /**
     * Delete the searchQuery by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete SearchQuery : {}", id);
        searchQueryRepository.deleteById(id);
        searchQuerySearchRepository.deleteById(id);
    }

    /**
     * Search for the searchQuery corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<SearchQueryDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of SearchQueries for query {}", query);
        return searchQuerySearchRepository.search(query, pageable).map(searchQueryMapper::toDto);
    }
}
