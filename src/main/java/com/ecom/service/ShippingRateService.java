package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.ShippingRate;
import com.ecom.repository.ShippingRateRepository;
import com.ecom.repository.search.ShippingRateSearchRepository;
import com.ecom.service.dto.ShippingRateDTO;
import com.ecom.service.mapper.ShippingRateMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link ShippingRate}.
 */
@Service
@Transactional
public class ShippingRateService {

    private final Logger log = LoggerFactory.getLogger(ShippingRateService.class);

    private final ShippingRateRepository shippingRateRepository;

    private final ShippingRateMapper shippingRateMapper;

    private final ShippingRateSearchRepository shippingRateSearchRepository;

    public ShippingRateService(
        ShippingRateRepository shippingRateRepository,
        ShippingRateMapper shippingRateMapper,
        ShippingRateSearchRepository shippingRateSearchRepository
    ) {
        this.shippingRateRepository = shippingRateRepository;
        this.shippingRateMapper = shippingRateMapper;
        this.shippingRateSearchRepository = shippingRateSearchRepository;
    }

    /**
     * Save a shippingRate.
     *
     * @param shippingRateDTO the entity to save.
     * @return the persisted entity.
     */
    public ShippingRateDTO save(ShippingRateDTO shippingRateDTO) {
        log.debug("Request to save ShippingRate : {}", shippingRateDTO);
        ShippingRate shippingRate = shippingRateMapper.toEntity(shippingRateDTO);
        shippingRate = shippingRateRepository.save(shippingRate);
        ShippingRateDTO result = shippingRateMapper.toDto(shippingRate);
        shippingRateSearchRepository.index(shippingRate);
        return result;
    }

    /**
     * Update a shippingRate.
     *
     * @param shippingRateDTO the entity to save.
     * @return the persisted entity.
     */
    public ShippingRateDTO update(ShippingRateDTO shippingRateDTO) {
        log.debug("Request to update ShippingRate : {}", shippingRateDTO);
        ShippingRate shippingRate = shippingRateMapper.toEntity(shippingRateDTO);
        shippingRate = shippingRateRepository.save(shippingRate);
        ShippingRateDTO result = shippingRateMapper.toDto(shippingRate);
        shippingRateSearchRepository.index(shippingRate);
        return result;
    }

    /**
     * Partially update a shippingRate.
     *
     * @param shippingRateDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ShippingRateDTO> partialUpdate(ShippingRateDTO shippingRateDTO) {
        log.debug("Request to partially update ShippingRate : {}", shippingRateDTO);

        return shippingRateRepository
            .findById(shippingRateDTO.getId())
            .map(existingShippingRate -> {
                shippingRateMapper.partialUpdate(existingShippingRate, shippingRateDTO);

                return existingShippingRate;
            })
            .map(shippingRateRepository::save)
            .map(savedShippingRate -> {
                shippingRateSearchRepository.save(savedShippingRate);

                return savedShippingRate;
            })
            .map(shippingRateMapper::toDto);
    }

    /**
     * Get all the shippingRates.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ShippingRateDTO> findAll(Pageable pageable) {
        log.debug("Request to get all ShippingRates");
        return shippingRateRepository.findAll(pageable).map(shippingRateMapper::toDto);
    }

    /**
     * Get one shippingRate by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ShippingRateDTO> findOne(Long id) {
        log.debug("Request to get ShippingRate : {}", id);
        return shippingRateRepository.findById(id).map(shippingRateMapper::toDto);
    }

    /**
     * Delete the shippingRate by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete ShippingRate : {}", id);
        shippingRateRepository.deleteById(id);
        shippingRateSearchRepository.deleteById(id);
    }

    /**
     * Search for the shippingRate corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ShippingRateDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of ShippingRates for query {}", query);
        return shippingRateSearchRepository.search(query, pageable).map(shippingRateMapper::toDto);
    }
}
