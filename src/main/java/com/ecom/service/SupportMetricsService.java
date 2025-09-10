package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.SupportMetrics;
import com.ecom.repository.SupportMetricsRepository;
import com.ecom.repository.search.SupportMetricsSearchRepository;
import com.ecom.service.dto.SupportMetricsDTO;
import com.ecom.service.mapper.SupportMetricsMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link SupportMetrics}.
 */
@Service
@Transactional
public class SupportMetricsService {

    private final Logger log = LoggerFactory.getLogger(SupportMetricsService.class);

    private final SupportMetricsRepository supportMetricsRepository;

    private final SupportMetricsMapper supportMetricsMapper;

    private final SupportMetricsSearchRepository supportMetricsSearchRepository;

    public SupportMetricsService(
        SupportMetricsRepository supportMetricsRepository,
        SupportMetricsMapper supportMetricsMapper,
        SupportMetricsSearchRepository supportMetricsSearchRepository
    ) {
        this.supportMetricsRepository = supportMetricsRepository;
        this.supportMetricsMapper = supportMetricsMapper;
        this.supportMetricsSearchRepository = supportMetricsSearchRepository;
    }

    /**
     * Save a supportMetrics.
     *
     * @param supportMetricsDTO the entity to save.
     * @return the persisted entity.
     */
    public SupportMetricsDTO save(SupportMetricsDTO supportMetricsDTO) {
        log.debug("Request to save SupportMetrics : {}", supportMetricsDTO);
        SupportMetrics supportMetrics = supportMetricsMapper.toEntity(supportMetricsDTO);
        supportMetrics = supportMetricsRepository.save(supportMetrics);
        SupportMetricsDTO result = supportMetricsMapper.toDto(supportMetrics);
        supportMetricsSearchRepository.index(supportMetrics);
        return result;
    }

    /**
     * Update a supportMetrics.
     *
     * @param supportMetricsDTO the entity to save.
     * @return the persisted entity.
     */
    public SupportMetricsDTO update(SupportMetricsDTO supportMetricsDTO) {
        log.debug("Request to update SupportMetrics : {}", supportMetricsDTO);
        SupportMetrics supportMetrics = supportMetricsMapper.toEntity(supportMetricsDTO);
        supportMetrics = supportMetricsRepository.save(supportMetrics);
        SupportMetricsDTO result = supportMetricsMapper.toDto(supportMetrics);
        supportMetricsSearchRepository.index(supportMetrics);
        return result;
    }

    /**
     * Partially update a supportMetrics.
     *
     * @param supportMetricsDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<SupportMetricsDTO> partialUpdate(SupportMetricsDTO supportMetricsDTO) {
        log.debug("Request to partially update SupportMetrics : {}", supportMetricsDTO);

        return supportMetricsRepository
            .findById(supportMetricsDTO.getId())
            .map(existingSupportMetrics -> {
                supportMetricsMapper.partialUpdate(existingSupportMetrics, supportMetricsDTO);

                return existingSupportMetrics;
            })
            .map(supportMetricsRepository::save)
            .map(savedSupportMetrics -> {
                supportMetricsSearchRepository.save(savedSupportMetrics);

                return savedSupportMetrics;
            })
            .map(supportMetricsMapper::toDto);
    }

    /**
     * Get all the supportMetrics.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<SupportMetricsDTO> findAll(Pageable pageable) {
        log.debug("Request to get all SupportMetrics");
        return supportMetricsRepository.findAll(pageable).map(supportMetricsMapper::toDto);
    }

    /**
     * Get one supportMetrics by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<SupportMetricsDTO> findOne(Long id) {
        log.debug("Request to get SupportMetrics : {}", id);
        return supportMetricsRepository.findById(id).map(supportMetricsMapper::toDto);
    }

    /**
     * Delete the supportMetrics by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete SupportMetrics : {}", id);
        supportMetricsRepository.deleteById(id);
        supportMetricsSearchRepository.deleteById(id);
    }

    /**
     * Search for the supportMetrics corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<SupportMetricsDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of SupportMetrics for query {}", query);
        return supportMetricsSearchRepository.search(query, pageable).map(supportMetricsMapper::toDto);
    }
}
