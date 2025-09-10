package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.RegionalInventory;
import com.ecom.repository.RegionalInventoryRepository;
import com.ecom.repository.search.RegionalInventorySearchRepository;
import com.ecom.service.dto.RegionalInventoryDTO;
import com.ecom.service.mapper.RegionalInventoryMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link RegionalInventory}.
 */
@Service
@Transactional
public class RegionalInventoryService {

    private final Logger log = LoggerFactory.getLogger(RegionalInventoryService.class);

    private final RegionalInventoryRepository regionalInventoryRepository;

    private final RegionalInventoryMapper regionalInventoryMapper;

    private final RegionalInventorySearchRepository regionalInventorySearchRepository;

    public RegionalInventoryService(
        RegionalInventoryRepository regionalInventoryRepository,
        RegionalInventoryMapper regionalInventoryMapper,
        RegionalInventorySearchRepository regionalInventorySearchRepository
    ) {
        this.regionalInventoryRepository = regionalInventoryRepository;
        this.regionalInventoryMapper = regionalInventoryMapper;
        this.regionalInventorySearchRepository = regionalInventorySearchRepository;
    }

    /**
     * Save a regionalInventory.
     *
     * @param regionalInventoryDTO the entity to save.
     * @return the persisted entity.
     */
    public RegionalInventoryDTO save(RegionalInventoryDTO regionalInventoryDTO) {
        log.debug("Request to save RegionalInventory : {}", regionalInventoryDTO);
        RegionalInventory regionalInventory = regionalInventoryMapper.toEntity(regionalInventoryDTO);
        regionalInventory = regionalInventoryRepository.save(regionalInventory);
        RegionalInventoryDTO result = regionalInventoryMapper.toDto(regionalInventory);
        regionalInventorySearchRepository.index(regionalInventory);
        return result;
    }

    /**
     * Update a regionalInventory.
     *
     * @param regionalInventoryDTO the entity to save.
     * @return the persisted entity.
     */
    public RegionalInventoryDTO update(RegionalInventoryDTO regionalInventoryDTO) {
        log.debug("Request to update RegionalInventory : {}", regionalInventoryDTO);
        RegionalInventory regionalInventory = regionalInventoryMapper.toEntity(regionalInventoryDTO);
        regionalInventory = regionalInventoryRepository.save(regionalInventory);
        RegionalInventoryDTO result = regionalInventoryMapper.toDto(regionalInventory);
        regionalInventorySearchRepository.index(regionalInventory);
        return result;
    }

    /**
     * Partially update a regionalInventory.
     *
     * @param regionalInventoryDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<RegionalInventoryDTO> partialUpdate(RegionalInventoryDTO regionalInventoryDTO) {
        log.debug("Request to partially update RegionalInventory : {}", regionalInventoryDTO);

        return regionalInventoryRepository
            .findById(regionalInventoryDTO.getId())
            .map(existingRegionalInventory -> {
                regionalInventoryMapper.partialUpdate(existingRegionalInventory, regionalInventoryDTO);

                return existingRegionalInventory;
            })
            .map(regionalInventoryRepository::save)
            .map(savedRegionalInventory -> {
                regionalInventorySearchRepository.save(savedRegionalInventory);

                return savedRegionalInventory;
            })
            .map(regionalInventoryMapper::toDto);
    }

    /**
     * Get all the regionalInventories.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<RegionalInventoryDTO> findAll(Pageable pageable) {
        log.debug("Request to get all RegionalInventories");
        return regionalInventoryRepository.findAll(pageable).map(regionalInventoryMapper::toDto);
    }

    /**
     * Get one regionalInventory by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<RegionalInventoryDTO> findOne(Long id) {
        log.debug("Request to get RegionalInventory : {}", id);
        return regionalInventoryRepository.findById(id).map(regionalInventoryMapper::toDto);
    }

    /**
     * Delete the regionalInventory by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete RegionalInventory : {}", id);
        regionalInventoryRepository.deleteById(id);
        regionalInventorySearchRepository.deleteById(id);
    }

    /**
     * Search for the regionalInventory corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<RegionalInventoryDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of RegionalInventories for query {}", query);
        return regionalInventorySearchRepository.search(query, pageable).map(regionalInventoryMapper::toDto);
    }
}
