package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.DeliveryAttempt;
import com.ecom.repository.DeliveryAttemptRepository;
import com.ecom.repository.search.DeliveryAttemptSearchRepository;
import com.ecom.service.dto.DeliveryAttemptDTO;
import com.ecom.service.mapper.DeliveryAttemptMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link DeliveryAttempt}.
 */
@Service
@Transactional
public class DeliveryAttemptService {

    private final Logger log = LoggerFactory.getLogger(DeliveryAttemptService.class);

    private final DeliveryAttemptRepository deliveryAttemptRepository;

    private final DeliveryAttemptMapper deliveryAttemptMapper;

    private final DeliveryAttemptSearchRepository deliveryAttemptSearchRepository;

    public DeliveryAttemptService(
        DeliveryAttemptRepository deliveryAttemptRepository,
        DeliveryAttemptMapper deliveryAttemptMapper,
        DeliveryAttemptSearchRepository deliveryAttemptSearchRepository
    ) {
        this.deliveryAttemptRepository = deliveryAttemptRepository;
        this.deliveryAttemptMapper = deliveryAttemptMapper;
        this.deliveryAttemptSearchRepository = deliveryAttemptSearchRepository;
    }

    /**
     * Save a deliveryAttempt.
     *
     * @param deliveryAttemptDTO the entity to save.
     * @return the persisted entity.
     */
    public DeliveryAttemptDTO save(DeliveryAttemptDTO deliveryAttemptDTO) {
        log.debug("Request to save DeliveryAttempt : {}", deliveryAttemptDTO);
        DeliveryAttempt deliveryAttempt = deliveryAttemptMapper.toEntity(deliveryAttemptDTO);
        deliveryAttempt = deliveryAttemptRepository.save(deliveryAttempt);
        DeliveryAttemptDTO result = deliveryAttemptMapper.toDto(deliveryAttempt);
        deliveryAttemptSearchRepository.index(deliveryAttempt);
        return result;
    }

    /**
     * Update a deliveryAttempt.
     *
     * @param deliveryAttemptDTO the entity to save.
     * @return the persisted entity.
     */
    public DeliveryAttemptDTO update(DeliveryAttemptDTO deliveryAttemptDTO) {
        log.debug("Request to update DeliveryAttempt : {}", deliveryAttemptDTO);
        DeliveryAttempt deliveryAttempt = deliveryAttemptMapper.toEntity(deliveryAttemptDTO);
        deliveryAttempt = deliveryAttemptRepository.save(deliveryAttempt);
        DeliveryAttemptDTO result = deliveryAttemptMapper.toDto(deliveryAttempt);
        deliveryAttemptSearchRepository.index(deliveryAttempt);
        return result;
    }

    /**
     * Partially update a deliveryAttempt.
     *
     * @param deliveryAttemptDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<DeliveryAttemptDTO> partialUpdate(DeliveryAttemptDTO deliveryAttemptDTO) {
        log.debug("Request to partially update DeliveryAttempt : {}", deliveryAttemptDTO);

        return deliveryAttemptRepository
            .findById(deliveryAttemptDTO.getId())
            .map(existingDeliveryAttempt -> {
                deliveryAttemptMapper.partialUpdate(existingDeliveryAttempt, deliveryAttemptDTO);

                return existingDeliveryAttempt;
            })
            .map(deliveryAttemptRepository::save)
            .map(savedDeliveryAttempt -> {
                deliveryAttemptSearchRepository.save(savedDeliveryAttempt);

                return savedDeliveryAttempt;
            })
            .map(deliveryAttemptMapper::toDto);
    }

    /**
     * Get all the deliveryAttempts.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<DeliveryAttemptDTO> findAll(Pageable pageable) {
        log.debug("Request to get all DeliveryAttempts");
        return deliveryAttemptRepository.findAll(pageable).map(deliveryAttemptMapper::toDto);
    }

    /**
     * Get one deliveryAttempt by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<DeliveryAttemptDTO> findOne(Long id) {
        log.debug("Request to get DeliveryAttempt : {}", id);
        return deliveryAttemptRepository.findById(id).map(deliveryAttemptMapper::toDto);
    }

    /**
     * Delete the deliveryAttempt by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete DeliveryAttempt : {}", id);
        deliveryAttemptRepository.deleteById(id);
        deliveryAttemptSearchRepository.deleteById(id);
    }

    /**
     * Search for the deliveryAttempt corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<DeliveryAttemptDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of DeliveryAttempts for query {}", query);
        return deliveryAttemptSearchRepository.search(query, pageable).map(deliveryAttemptMapper::toDto);
    }
}
