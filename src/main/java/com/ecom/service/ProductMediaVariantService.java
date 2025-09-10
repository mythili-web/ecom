package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.ProductMediaVariant;
import com.ecom.repository.ProductMediaVariantRepository;
import com.ecom.repository.search.ProductMediaVariantSearchRepository;
import com.ecom.service.dto.ProductMediaVariantDTO;
import com.ecom.service.mapper.ProductMediaVariantMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link ProductMediaVariant}.
 */
@Service
@Transactional
public class ProductMediaVariantService {

    private final Logger log = LoggerFactory.getLogger(ProductMediaVariantService.class);

    private final ProductMediaVariantRepository productMediaVariantRepository;

    private final ProductMediaVariantMapper productMediaVariantMapper;

    private final ProductMediaVariantSearchRepository productMediaVariantSearchRepository;

    public ProductMediaVariantService(
        ProductMediaVariantRepository productMediaVariantRepository,
        ProductMediaVariantMapper productMediaVariantMapper,
        ProductMediaVariantSearchRepository productMediaVariantSearchRepository
    ) {
        this.productMediaVariantRepository = productMediaVariantRepository;
        this.productMediaVariantMapper = productMediaVariantMapper;
        this.productMediaVariantSearchRepository = productMediaVariantSearchRepository;
    }

    /**
     * Save a productMediaVariant.
     *
     * @param productMediaVariantDTO the entity to save.
     * @return the persisted entity.
     */
    public ProductMediaVariantDTO save(ProductMediaVariantDTO productMediaVariantDTO) {
        log.debug("Request to save ProductMediaVariant : {}", productMediaVariantDTO);
        ProductMediaVariant productMediaVariant = productMediaVariantMapper.toEntity(productMediaVariantDTO);
        productMediaVariant = productMediaVariantRepository.save(productMediaVariant);
        ProductMediaVariantDTO result = productMediaVariantMapper.toDto(productMediaVariant);
        productMediaVariantSearchRepository.index(productMediaVariant);
        return result;
    }

    /**
     * Update a productMediaVariant.
     *
     * @param productMediaVariantDTO the entity to save.
     * @return the persisted entity.
     */
    public ProductMediaVariantDTO update(ProductMediaVariantDTO productMediaVariantDTO) {
        log.debug("Request to update ProductMediaVariant : {}", productMediaVariantDTO);
        ProductMediaVariant productMediaVariant = productMediaVariantMapper.toEntity(productMediaVariantDTO);
        productMediaVariant = productMediaVariantRepository.save(productMediaVariant);
        ProductMediaVariantDTO result = productMediaVariantMapper.toDto(productMediaVariant);
        productMediaVariantSearchRepository.index(productMediaVariant);
        return result;
    }

    /**
     * Partially update a productMediaVariant.
     *
     * @param productMediaVariantDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ProductMediaVariantDTO> partialUpdate(ProductMediaVariantDTO productMediaVariantDTO) {
        log.debug("Request to partially update ProductMediaVariant : {}", productMediaVariantDTO);

        return productMediaVariantRepository
            .findById(productMediaVariantDTO.getId())
            .map(existingProductMediaVariant -> {
                productMediaVariantMapper.partialUpdate(existingProductMediaVariant, productMediaVariantDTO);

                return existingProductMediaVariant;
            })
            .map(productMediaVariantRepository::save)
            .map(savedProductMediaVariant -> {
                productMediaVariantSearchRepository.save(savedProductMediaVariant);

                return savedProductMediaVariant;
            })
            .map(productMediaVariantMapper::toDto);
    }

    /**
     * Get all the productMediaVariants.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ProductMediaVariantDTO> findAll(Pageable pageable) {
        log.debug("Request to get all ProductMediaVariants");
        return productMediaVariantRepository.findAll(pageable).map(productMediaVariantMapper::toDto);
    }

    /**
     * Get one productMediaVariant by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ProductMediaVariantDTO> findOne(Long id) {
        log.debug("Request to get ProductMediaVariant : {}", id);
        return productMediaVariantRepository.findById(id).map(productMediaVariantMapper::toDto);
    }

    /**
     * Delete the productMediaVariant by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete ProductMediaVariant : {}", id);
        productMediaVariantRepository.deleteById(id);
        productMediaVariantSearchRepository.deleteById(id);
    }

    /**
     * Search for the productMediaVariant corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ProductMediaVariantDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of ProductMediaVariants for query {}", query);
        return productMediaVariantSearchRepository.search(query, pageable).map(productMediaVariantMapper::toDto);
    }
}
