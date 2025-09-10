package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.PaymentCategory;
import com.ecom.repository.PaymentCategoryRepository;
import com.ecom.repository.search.PaymentCategorySearchRepository;
import com.ecom.service.dto.PaymentCategoryDTO;
import com.ecom.service.mapper.PaymentCategoryMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link PaymentCategory}.
 */
@Service
@Transactional
public class PaymentCategoryService {

    private final Logger log = LoggerFactory.getLogger(PaymentCategoryService.class);

    private final PaymentCategoryRepository paymentCategoryRepository;

    private final PaymentCategoryMapper paymentCategoryMapper;

    private final PaymentCategorySearchRepository paymentCategorySearchRepository;

    public PaymentCategoryService(
        PaymentCategoryRepository paymentCategoryRepository,
        PaymentCategoryMapper paymentCategoryMapper,
        PaymentCategorySearchRepository paymentCategorySearchRepository
    ) {
        this.paymentCategoryRepository = paymentCategoryRepository;
        this.paymentCategoryMapper = paymentCategoryMapper;
        this.paymentCategorySearchRepository = paymentCategorySearchRepository;
    }

    /**
     * Save a paymentCategory.
     *
     * @param paymentCategoryDTO the entity to save.
     * @return the persisted entity.
     */
    public PaymentCategoryDTO save(PaymentCategoryDTO paymentCategoryDTO) {
        log.debug("Request to save PaymentCategory : {}", paymentCategoryDTO);
        PaymentCategory paymentCategory = paymentCategoryMapper.toEntity(paymentCategoryDTO);
        paymentCategory = paymentCategoryRepository.save(paymentCategory);
        PaymentCategoryDTO result = paymentCategoryMapper.toDto(paymentCategory);
        paymentCategorySearchRepository.index(paymentCategory);
        return result;
    }

    /**
     * Update a paymentCategory.
     *
     * @param paymentCategoryDTO the entity to save.
     * @return the persisted entity.
     */
    public PaymentCategoryDTO update(PaymentCategoryDTO paymentCategoryDTO) {
        log.debug("Request to update PaymentCategory : {}", paymentCategoryDTO);
        PaymentCategory paymentCategory = paymentCategoryMapper.toEntity(paymentCategoryDTO);
        paymentCategory = paymentCategoryRepository.save(paymentCategory);
        PaymentCategoryDTO result = paymentCategoryMapper.toDto(paymentCategory);
        paymentCategorySearchRepository.index(paymentCategory);
        return result;
    }

    /**
     * Partially update a paymentCategory.
     *
     * @param paymentCategoryDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<PaymentCategoryDTO> partialUpdate(PaymentCategoryDTO paymentCategoryDTO) {
        log.debug("Request to partially update PaymentCategory : {}", paymentCategoryDTO);

        return paymentCategoryRepository
            .findById(paymentCategoryDTO.getId())
            .map(existingPaymentCategory -> {
                paymentCategoryMapper.partialUpdate(existingPaymentCategory, paymentCategoryDTO);

                return existingPaymentCategory;
            })
            .map(paymentCategoryRepository::save)
            .map(savedPaymentCategory -> {
                paymentCategorySearchRepository.save(savedPaymentCategory);

                return savedPaymentCategory;
            })
            .map(paymentCategoryMapper::toDto);
    }

    /**
     * Get all the paymentCategories.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<PaymentCategoryDTO> findAll(Pageable pageable) {
        log.debug("Request to get all PaymentCategories");
        return paymentCategoryRepository.findAll(pageable).map(paymentCategoryMapper::toDto);
    }

    /**
     * Get one paymentCategory by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<PaymentCategoryDTO> findOne(Long id) {
        log.debug("Request to get PaymentCategory : {}", id);
        return paymentCategoryRepository.findById(id).map(paymentCategoryMapper::toDto);
    }

    /**
     * Delete the paymentCategory by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete PaymentCategory : {}", id);
        paymentCategoryRepository.deleteById(id);
        paymentCategorySearchRepository.deleteById(id);
    }

    /**
     * Search for the paymentCategory corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<PaymentCategoryDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of PaymentCategories for query {}", query);
        return paymentCategorySearchRepository.search(query, pageable).map(paymentCategoryMapper::toDto);
    }
}
