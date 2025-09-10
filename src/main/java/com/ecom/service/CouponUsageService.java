package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.CouponUsage;
import com.ecom.repository.CouponUsageRepository;
import com.ecom.repository.search.CouponUsageSearchRepository;
import com.ecom.service.dto.CouponUsageDTO;
import com.ecom.service.mapper.CouponUsageMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link CouponUsage}.
 */
@Service
@Transactional
public class CouponUsageService {

    private final Logger log = LoggerFactory.getLogger(CouponUsageService.class);

    private final CouponUsageRepository couponUsageRepository;

    private final CouponUsageMapper couponUsageMapper;

    private final CouponUsageSearchRepository couponUsageSearchRepository;

    public CouponUsageService(
        CouponUsageRepository couponUsageRepository,
        CouponUsageMapper couponUsageMapper,
        CouponUsageSearchRepository couponUsageSearchRepository
    ) {
        this.couponUsageRepository = couponUsageRepository;
        this.couponUsageMapper = couponUsageMapper;
        this.couponUsageSearchRepository = couponUsageSearchRepository;
    }

    /**
     * Save a couponUsage.
     *
     * @param couponUsageDTO the entity to save.
     * @return the persisted entity.
     */
    public CouponUsageDTO save(CouponUsageDTO couponUsageDTO) {
        log.debug("Request to save CouponUsage : {}", couponUsageDTO);
        CouponUsage couponUsage = couponUsageMapper.toEntity(couponUsageDTO);
        couponUsage = couponUsageRepository.save(couponUsage);
        CouponUsageDTO result = couponUsageMapper.toDto(couponUsage);
        couponUsageSearchRepository.index(couponUsage);
        return result;
    }

    /**
     * Update a couponUsage.
     *
     * @param couponUsageDTO the entity to save.
     * @return the persisted entity.
     */
    public CouponUsageDTO update(CouponUsageDTO couponUsageDTO) {
        log.debug("Request to update CouponUsage : {}", couponUsageDTO);
        CouponUsage couponUsage = couponUsageMapper.toEntity(couponUsageDTO);
        couponUsage = couponUsageRepository.save(couponUsage);
        CouponUsageDTO result = couponUsageMapper.toDto(couponUsage);
        couponUsageSearchRepository.index(couponUsage);
        return result;
    }

    /**
     * Partially update a couponUsage.
     *
     * @param couponUsageDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<CouponUsageDTO> partialUpdate(CouponUsageDTO couponUsageDTO) {
        log.debug("Request to partially update CouponUsage : {}", couponUsageDTO);

        return couponUsageRepository
            .findById(couponUsageDTO.getId())
            .map(existingCouponUsage -> {
                couponUsageMapper.partialUpdate(existingCouponUsage, couponUsageDTO);

                return existingCouponUsage;
            })
            .map(couponUsageRepository::save)
            .map(savedCouponUsage -> {
                couponUsageSearchRepository.save(savedCouponUsage);

                return savedCouponUsage;
            })
            .map(couponUsageMapper::toDto);
    }

    /**
     * Get all the couponUsages.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<CouponUsageDTO> findAll(Pageable pageable) {
        log.debug("Request to get all CouponUsages");
        return couponUsageRepository.findAll(pageable).map(couponUsageMapper::toDto);
    }

    /**
     * Get one couponUsage by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<CouponUsageDTO> findOne(Long id) {
        log.debug("Request to get CouponUsage : {}", id);
        return couponUsageRepository.findById(id).map(couponUsageMapper::toDto);
    }

    /**
     * Delete the couponUsage by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete CouponUsage : {}", id);
        couponUsageRepository.deleteById(id);
        couponUsageSearchRepository.deleteById(id);
    }

    /**
     * Search for the couponUsage corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<CouponUsageDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of CouponUsages for query {}", query);
        return couponUsageSearchRepository.search(query, pageable).map(couponUsageMapper::toDto);
    }
}
