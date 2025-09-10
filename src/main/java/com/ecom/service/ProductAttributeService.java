package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.ProductAttribute;
import com.ecom.repository.ProductAttributeRepository;
import com.ecom.repository.search.ProductAttributeSearchRepository;
import com.ecom.service.dto.ProductAttributeDTO;
import com.ecom.service.mapper.ProductAttributeMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link ProductAttribute}.
 */
@Service
@Transactional
public class ProductAttributeService {

    private final Logger log = LoggerFactory.getLogger(ProductAttributeService.class);

    private final ProductAttributeRepository productAttributeRepository;

    private final ProductAttributeMapper productAttributeMapper;

    private final ProductAttributeSearchRepository productAttributeSearchRepository;

    public ProductAttributeService(
        ProductAttributeRepository productAttributeRepository,
        ProductAttributeMapper productAttributeMapper,
        ProductAttributeSearchRepository productAttributeSearchRepository
    ) {
        this.productAttributeRepository = productAttributeRepository;
        this.productAttributeMapper = productAttributeMapper;
        this.productAttributeSearchRepository = productAttributeSearchRepository;
    }

    /**
     * Save a productAttribute.
     *
     * @param productAttributeDTO the entity to save.
     * @return the persisted entity.
     */
    public ProductAttributeDTO save(ProductAttributeDTO productAttributeDTO) {
        log.debug("Request to save ProductAttribute : {}", productAttributeDTO);
        ProductAttribute productAttribute = productAttributeMapper.toEntity(productAttributeDTO);
        productAttribute = productAttributeRepository.save(productAttribute);
        ProductAttributeDTO result = productAttributeMapper.toDto(productAttribute);
        productAttributeSearchRepository.index(productAttribute);
        return result;
    }

    /**
     * Update a productAttribute.
     *
     * @param productAttributeDTO the entity to save.
     * @return the persisted entity.
     */
    public ProductAttributeDTO update(ProductAttributeDTO productAttributeDTO) {
        log.debug("Request to update ProductAttribute : {}", productAttributeDTO);
        ProductAttribute productAttribute = productAttributeMapper.toEntity(productAttributeDTO);
        productAttribute = productAttributeRepository.save(productAttribute);
        ProductAttributeDTO result = productAttributeMapper.toDto(productAttribute);
        productAttributeSearchRepository.index(productAttribute);
        return result;
    }

    /**
     * Partially update a productAttribute.
     *
     * @param productAttributeDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ProductAttributeDTO> partialUpdate(ProductAttributeDTO productAttributeDTO) {
        log.debug("Request to partially update ProductAttribute : {}", productAttributeDTO);

        return productAttributeRepository
            .findById(productAttributeDTO.getId())
            .map(existingProductAttribute -> {
                productAttributeMapper.partialUpdate(existingProductAttribute, productAttributeDTO);

                return existingProductAttribute;
            })
            .map(productAttributeRepository::save)
            .map(savedProductAttribute -> {
                productAttributeSearchRepository.save(savedProductAttribute);

                return savedProductAttribute;
            })
            .map(productAttributeMapper::toDto);
    }

    /**
     * Get all the productAttributes.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ProductAttributeDTO> findAll(Pageable pageable) {
        log.debug("Request to get all ProductAttributes");
        return productAttributeRepository.findAll(pageable).map(productAttributeMapper::toDto);
    }

    /**
     * Get one productAttribute by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ProductAttributeDTO> findOne(Long id) {
        log.debug("Request to get ProductAttribute : {}", id);
        return productAttributeRepository.findById(id).map(productAttributeMapper::toDto);
    }

    /**
     * Delete the productAttribute by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete ProductAttribute : {}", id);
        productAttributeRepository.deleteById(id);
        productAttributeSearchRepository.deleteById(id);
    }

    /**
     * Search for the productAttribute corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ProductAttributeDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of ProductAttributes for query {}", query);
        return productAttributeSearchRepository.search(query, pageable).map(productAttributeMapper::toDto);
    }
}
