package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.ProductMedia;
import com.ecom.repository.ProductMediaRepository;
import com.ecom.repository.search.ProductMediaSearchRepository;
import com.ecom.service.dto.ProductMediaDTO;
import com.ecom.service.mapper.ProductMediaMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link ProductMedia}.
 */
@Service
@Transactional
public class ProductMediaService {

    private final Logger log = LoggerFactory.getLogger(ProductMediaService.class);

    private final ProductMediaRepository productMediaRepository;

    private final ProductMediaMapper productMediaMapper;

    private final ProductMediaSearchRepository productMediaSearchRepository;

    public ProductMediaService(
        ProductMediaRepository productMediaRepository,
        ProductMediaMapper productMediaMapper,
        ProductMediaSearchRepository productMediaSearchRepository
    ) {
        this.productMediaRepository = productMediaRepository;
        this.productMediaMapper = productMediaMapper;
        this.productMediaSearchRepository = productMediaSearchRepository;
    }

    /**
     * Save a productMedia.
     *
     * @param productMediaDTO the entity to save.
     * @return the persisted entity.
     */
    public ProductMediaDTO save(ProductMediaDTO productMediaDTO) {
        log.debug("Request to save ProductMedia : {}", productMediaDTO);
        ProductMedia productMedia = productMediaMapper.toEntity(productMediaDTO);
        productMedia = productMediaRepository.save(productMedia);
        ProductMediaDTO result = productMediaMapper.toDto(productMedia);
        productMediaSearchRepository.index(productMedia);
        return result;
    }

    /**
     * Update a productMedia.
     *
     * @param productMediaDTO the entity to save.
     * @return the persisted entity.
     */
    public ProductMediaDTO update(ProductMediaDTO productMediaDTO) {
        log.debug("Request to update ProductMedia : {}", productMediaDTO);
        ProductMedia productMedia = productMediaMapper.toEntity(productMediaDTO);
        productMedia = productMediaRepository.save(productMedia);
        ProductMediaDTO result = productMediaMapper.toDto(productMedia);
        productMediaSearchRepository.index(productMedia);
        return result;
    }

    /**
     * Partially update a productMedia.
     *
     * @param productMediaDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ProductMediaDTO> partialUpdate(ProductMediaDTO productMediaDTO) {
        log.debug("Request to partially update ProductMedia : {}", productMediaDTO);

        return productMediaRepository
            .findById(productMediaDTO.getId())
            .map(existingProductMedia -> {
                productMediaMapper.partialUpdate(existingProductMedia, productMediaDTO);

                return existingProductMedia;
            })
            .map(productMediaRepository::save)
            .map(savedProductMedia -> {
                productMediaSearchRepository.save(savedProductMedia);

                return savedProductMedia;
            })
            .map(productMediaMapper::toDto);
    }

    /**
     * Get all the productMedias.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ProductMediaDTO> findAll(Pageable pageable) {
        log.debug("Request to get all ProductMedias");
        return productMediaRepository.findAll(pageable).map(productMediaMapper::toDto);
    }

    /**
     * Get one productMedia by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ProductMediaDTO> findOne(Long id) {
        log.debug("Request to get ProductMedia : {}", id);
        return productMediaRepository.findById(id).map(productMediaMapper::toDto);
    }

    /**
     * Delete the productMedia by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete ProductMedia : {}", id);
        productMediaRepository.deleteById(id);
        productMediaSearchRepository.deleteById(id);
    }

    /**
     * Search for the productMedia corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ProductMediaDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of ProductMedias for query {}", query);
        return productMediaSearchRepository.search(query, pageable).map(productMediaMapper::toDto);
    }
}
