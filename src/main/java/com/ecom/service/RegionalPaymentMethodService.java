package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.RegionalPaymentMethod;
import com.ecom.repository.RegionalPaymentMethodRepository;
import com.ecom.repository.search.RegionalPaymentMethodSearchRepository;
import com.ecom.service.dto.RegionalPaymentMethodDTO;
import com.ecom.service.mapper.RegionalPaymentMethodMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link RegionalPaymentMethod}.
 */
@Service
@Transactional
public class RegionalPaymentMethodService {

    private final Logger log = LoggerFactory.getLogger(RegionalPaymentMethodService.class);

    private final RegionalPaymentMethodRepository regionalPaymentMethodRepository;

    private final RegionalPaymentMethodMapper regionalPaymentMethodMapper;

    private final RegionalPaymentMethodSearchRepository regionalPaymentMethodSearchRepository;

    public RegionalPaymentMethodService(
        RegionalPaymentMethodRepository regionalPaymentMethodRepository,
        RegionalPaymentMethodMapper regionalPaymentMethodMapper,
        RegionalPaymentMethodSearchRepository regionalPaymentMethodSearchRepository
    ) {
        this.regionalPaymentMethodRepository = regionalPaymentMethodRepository;
        this.regionalPaymentMethodMapper = regionalPaymentMethodMapper;
        this.regionalPaymentMethodSearchRepository = regionalPaymentMethodSearchRepository;
    }

    /**
     * Save a regionalPaymentMethod.
     *
     * @param regionalPaymentMethodDTO the entity to save.
     * @return the persisted entity.
     */
    public RegionalPaymentMethodDTO save(RegionalPaymentMethodDTO regionalPaymentMethodDTO) {
        log.debug("Request to save RegionalPaymentMethod : {}", regionalPaymentMethodDTO);
        RegionalPaymentMethod regionalPaymentMethod = regionalPaymentMethodMapper.toEntity(regionalPaymentMethodDTO);
        regionalPaymentMethod = regionalPaymentMethodRepository.save(regionalPaymentMethod);
        RegionalPaymentMethodDTO result = regionalPaymentMethodMapper.toDto(regionalPaymentMethod);
        regionalPaymentMethodSearchRepository.index(regionalPaymentMethod);
        return result;
    }

    /**
     * Update a regionalPaymentMethod.
     *
     * @param regionalPaymentMethodDTO the entity to save.
     * @return the persisted entity.
     */
    public RegionalPaymentMethodDTO update(RegionalPaymentMethodDTO regionalPaymentMethodDTO) {
        log.debug("Request to update RegionalPaymentMethod : {}", regionalPaymentMethodDTO);
        RegionalPaymentMethod regionalPaymentMethod = regionalPaymentMethodMapper.toEntity(regionalPaymentMethodDTO);
        regionalPaymentMethod = regionalPaymentMethodRepository.save(regionalPaymentMethod);
        RegionalPaymentMethodDTO result = regionalPaymentMethodMapper.toDto(regionalPaymentMethod);
        regionalPaymentMethodSearchRepository.index(regionalPaymentMethod);
        return result;
    }

    /**
     * Partially update a regionalPaymentMethod.
     *
     * @param regionalPaymentMethodDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<RegionalPaymentMethodDTO> partialUpdate(RegionalPaymentMethodDTO regionalPaymentMethodDTO) {
        log.debug("Request to partially update RegionalPaymentMethod : {}", regionalPaymentMethodDTO);

        return regionalPaymentMethodRepository
            .findById(regionalPaymentMethodDTO.getId())
            .map(existingRegionalPaymentMethod -> {
                regionalPaymentMethodMapper.partialUpdate(existingRegionalPaymentMethod, regionalPaymentMethodDTO);

                return existingRegionalPaymentMethod;
            })
            .map(regionalPaymentMethodRepository::save)
            .map(savedRegionalPaymentMethod -> {
                regionalPaymentMethodSearchRepository.save(savedRegionalPaymentMethod);

                return savedRegionalPaymentMethod;
            })
            .map(regionalPaymentMethodMapper::toDto);
    }

    /**
     * Get all the regionalPaymentMethods.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<RegionalPaymentMethodDTO> findAll(Pageable pageable) {
        log.debug("Request to get all RegionalPaymentMethods");
        return regionalPaymentMethodRepository.findAll(pageable).map(regionalPaymentMethodMapper::toDto);
    }

    /**
     * Get one regionalPaymentMethod by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<RegionalPaymentMethodDTO> findOne(Long id) {
        log.debug("Request to get RegionalPaymentMethod : {}", id);
        return regionalPaymentMethodRepository.findById(id).map(regionalPaymentMethodMapper::toDto);
    }

    /**
     * Delete the regionalPaymentMethod by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete RegionalPaymentMethod : {}", id);
        regionalPaymentMethodRepository.deleteById(id);
        regionalPaymentMethodSearchRepository.deleteById(id);
    }

    /**
     * Search for the regionalPaymentMethod corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<RegionalPaymentMethodDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of RegionalPaymentMethods for query {}", query);
        return regionalPaymentMethodSearchRepository.search(query, pageable).map(regionalPaymentMethodMapper::toDto);
    }
}
