package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.ProductAvailability;
import com.ecom.repository.ProductAvailabilityRepository;
import com.ecom.repository.search.ProductAvailabilitySearchRepository;
import com.ecom.service.dto.ProductAvailabilityDTO;
import com.ecom.service.mapper.ProductAvailabilityMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link ProductAvailability}.
 */
@Service
@Transactional
public class ProductAvailabilityService {

    private final Logger log = LoggerFactory.getLogger(ProductAvailabilityService.class);

    private final ProductAvailabilityRepository productAvailabilityRepository;

    private final ProductAvailabilityMapper productAvailabilityMapper;

    private final ProductAvailabilitySearchRepository productAvailabilitySearchRepository;

    public ProductAvailabilityService(
        ProductAvailabilityRepository productAvailabilityRepository,
        ProductAvailabilityMapper productAvailabilityMapper,
        ProductAvailabilitySearchRepository productAvailabilitySearchRepository
    ) {
        this.productAvailabilityRepository = productAvailabilityRepository;
        this.productAvailabilityMapper = productAvailabilityMapper;
        this.productAvailabilitySearchRepository = productAvailabilitySearchRepository;
    }

    /**
     * Save a productAvailability.
     *
     * @param productAvailabilityDTO the entity to save.
     * @return the persisted entity.
     */
    public ProductAvailabilityDTO save(ProductAvailabilityDTO productAvailabilityDTO) {
        log.debug("Request to save ProductAvailability : {}", productAvailabilityDTO);
        ProductAvailability productAvailability = productAvailabilityMapper.toEntity(productAvailabilityDTO);
        productAvailability = productAvailabilityRepository.save(productAvailability);
        ProductAvailabilityDTO result = productAvailabilityMapper.toDto(productAvailability);
        productAvailabilitySearchRepository.index(productAvailability);
        return result;
    }

    /**
     * Update a productAvailability.
     *
     * @param productAvailabilityDTO the entity to save.
     * @return the persisted entity.
     */
    public ProductAvailabilityDTO update(ProductAvailabilityDTO productAvailabilityDTO) {
        log.debug("Request to update ProductAvailability : {}", productAvailabilityDTO);
        ProductAvailability productAvailability = productAvailabilityMapper.toEntity(productAvailabilityDTO);
        productAvailability = productAvailabilityRepository.save(productAvailability);
        ProductAvailabilityDTO result = productAvailabilityMapper.toDto(productAvailability);
        productAvailabilitySearchRepository.index(productAvailability);
        return result;
    }

    /**
     * Partially update a productAvailability.
     *
     * @param productAvailabilityDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ProductAvailabilityDTO> partialUpdate(ProductAvailabilityDTO productAvailabilityDTO) {
        log.debug("Request to partially update ProductAvailability : {}", productAvailabilityDTO);

        return productAvailabilityRepository
            .findById(productAvailabilityDTO.getId())
            .map(existingProductAvailability -> {
                productAvailabilityMapper.partialUpdate(existingProductAvailability, productAvailabilityDTO);

                return existingProductAvailability;
            })
            .map(productAvailabilityRepository::save)
            .map(savedProductAvailability -> {
                productAvailabilitySearchRepository.save(savedProductAvailability);

                return savedProductAvailability;
            })
            .map(productAvailabilityMapper::toDto);
    }

    /**
     * Get all the productAvailabilities.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ProductAvailabilityDTO> findAll(Pageable pageable) {
        log.debug("Request to get all ProductAvailabilities");
        return productAvailabilityRepository.findAll(pageable).map(productAvailabilityMapper::toDto);
    }

    /**
     * Get one productAvailability by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ProductAvailabilityDTO> findOne(Long id) {
        log.debug("Request to get ProductAvailability : {}", id);
        return productAvailabilityRepository.findById(id).map(productAvailabilityMapper::toDto);
    }

    /**
     * Delete the productAvailability by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete ProductAvailability : {}", id);
        productAvailabilityRepository.deleteById(id);
        productAvailabilitySearchRepository.deleteById(id);
    }

    /**
     * Search for the productAvailability corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ProductAvailabilityDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of ProductAvailabilities for query {}", query);
        return productAvailabilitySearchRepository.search(query, pageable).map(productAvailabilityMapper::toDto);
    }
}
