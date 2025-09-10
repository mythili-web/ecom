package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.ProductPrice;
import com.ecom.repository.ProductPriceRepository;
import com.ecom.repository.search.ProductPriceSearchRepository;
import com.ecom.service.dto.ProductPriceDTO;
import com.ecom.service.mapper.ProductPriceMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link ProductPrice}.
 */
@Service
@Transactional
public class ProductPriceService {

    private final Logger log = LoggerFactory.getLogger(ProductPriceService.class);

    private final ProductPriceRepository productPriceRepository;

    private final ProductPriceMapper productPriceMapper;

    private final ProductPriceSearchRepository productPriceSearchRepository;

    public ProductPriceService(
        ProductPriceRepository productPriceRepository,
        ProductPriceMapper productPriceMapper,
        ProductPriceSearchRepository productPriceSearchRepository
    ) {
        this.productPriceRepository = productPriceRepository;
        this.productPriceMapper = productPriceMapper;
        this.productPriceSearchRepository = productPriceSearchRepository;
    }

    /**
     * Save a productPrice.
     *
     * @param productPriceDTO the entity to save.
     * @return the persisted entity.
     */
    public ProductPriceDTO save(ProductPriceDTO productPriceDTO) {
        log.debug("Request to save ProductPrice : {}", productPriceDTO);
        ProductPrice productPrice = productPriceMapper.toEntity(productPriceDTO);
        productPrice = productPriceRepository.save(productPrice);
        ProductPriceDTO result = productPriceMapper.toDto(productPrice);
        productPriceSearchRepository.index(productPrice);
        return result;
    }

    /**
     * Update a productPrice.
     *
     * @param productPriceDTO the entity to save.
     * @return the persisted entity.
     */
    public ProductPriceDTO update(ProductPriceDTO productPriceDTO) {
        log.debug("Request to update ProductPrice : {}", productPriceDTO);
        ProductPrice productPrice = productPriceMapper.toEntity(productPriceDTO);
        productPrice = productPriceRepository.save(productPrice);
        ProductPriceDTO result = productPriceMapper.toDto(productPrice);
        productPriceSearchRepository.index(productPrice);
        return result;
    }

    /**
     * Partially update a productPrice.
     *
     * @param productPriceDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ProductPriceDTO> partialUpdate(ProductPriceDTO productPriceDTO) {
        log.debug("Request to partially update ProductPrice : {}", productPriceDTO);

        return productPriceRepository
            .findById(productPriceDTO.getId())
            .map(existingProductPrice -> {
                productPriceMapper.partialUpdate(existingProductPrice, productPriceDTO);

                return existingProductPrice;
            })
            .map(productPriceRepository::save)
            .map(savedProductPrice -> {
                productPriceSearchRepository.save(savedProductPrice);

                return savedProductPrice;
            })
            .map(productPriceMapper::toDto);
    }

    /**
     * Get all the productPrices.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ProductPriceDTO> findAll(Pageable pageable) {
        log.debug("Request to get all ProductPrices");
        return productPriceRepository.findAll(pageable).map(productPriceMapper::toDto);
    }

    /**
     * Get one productPrice by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ProductPriceDTO> findOne(Long id) {
        log.debug("Request to get ProductPrice : {}", id);
        return productPriceRepository.findById(id).map(productPriceMapper::toDto);
    }

    /**
     * Delete the productPrice by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete ProductPrice : {}", id);
        productPriceRepository.deleteById(id);
        productPriceSearchRepository.deleteById(id);
    }

    /**
     * Search for the productPrice corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ProductPriceDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of ProductPrices for query {}", query);
        return productPriceSearchRepository.search(query, pageable).map(productPriceMapper::toDto);
    }
}
