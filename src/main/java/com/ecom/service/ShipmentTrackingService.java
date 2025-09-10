package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.ShipmentTracking;
import com.ecom.repository.ShipmentTrackingRepository;
import com.ecom.repository.search.ShipmentTrackingSearchRepository;
import com.ecom.service.dto.ShipmentTrackingDTO;
import com.ecom.service.mapper.ShipmentTrackingMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link ShipmentTracking}.
 */
@Service
@Transactional
public class ShipmentTrackingService {

    private final Logger log = LoggerFactory.getLogger(ShipmentTrackingService.class);

    private final ShipmentTrackingRepository shipmentTrackingRepository;

    private final ShipmentTrackingMapper shipmentTrackingMapper;

    private final ShipmentTrackingSearchRepository shipmentTrackingSearchRepository;

    public ShipmentTrackingService(
        ShipmentTrackingRepository shipmentTrackingRepository,
        ShipmentTrackingMapper shipmentTrackingMapper,
        ShipmentTrackingSearchRepository shipmentTrackingSearchRepository
    ) {
        this.shipmentTrackingRepository = shipmentTrackingRepository;
        this.shipmentTrackingMapper = shipmentTrackingMapper;
        this.shipmentTrackingSearchRepository = shipmentTrackingSearchRepository;
    }

    /**
     * Save a shipmentTracking.
     *
     * @param shipmentTrackingDTO the entity to save.
     * @return the persisted entity.
     */
    public ShipmentTrackingDTO save(ShipmentTrackingDTO shipmentTrackingDTO) {
        log.debug("Request to save ShipmentTracking : {}", shipmentTrackingDTO);
        ShipmentTracking shipmentTracking = shipmentTrackingMapper.toEntity(shipmentTrackingDTO);
        shipmentTracking = shipmentTrackingRepository.save(shipmentTracking);
        ShipmentTrackingDTO result = shipmentTrackingMapper.toDto(shipmentTracking);
        shipmentTrackingSearchRepository.index(shipmentTracking);
        return result;
    }

    /**
     * Update a shipmentTracking.
     *
     * @param shipmentTrackingDTO the entity to save.
     * @return the persisted entity.
     */
    public ShipmentTrackingDTO update(ShipmentTrackingDTO shipmentTrackingDTO) {
        log.debug("Request to update ShipmentTracking : {}", shipmentTrackingDTO);
        ShipmentTracking shipmentTracking = shipmentTrackingMapper.toEntity(shipmentTrackingDTO);
        shipmentTracking = shipmentTrackingRepository.save(shipmentTracking);
        ShipmentTrackingDTO result = shipmentTrackingMapper.toDto(shipmentTracking);
        shipmentTrackingSearchRepository.index(shipmentTracking);
        return result;
    }

    /**
     * Partially update a shipmentTracking.
     *
     * @param shipmentTrackingDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ShipmentTrackingDTO> partialUpdate(ShipmentTrackingDTO shipmentTrackingDTO) {
        log.debug("Request to partially update ShipmentTracking : {}", shipmentTrackingDTO);

        return shipmentTrackingRepository
            .findById(shipmentTrackingDTO.getId())
            .map(existingShipmentTracking -> {
                shipmentTrackingMapper.partialUpdate(existingShipmentTracking, shipmentTrackingDTO);

                return existingShipmentTracking;
            })
            .map(shipmentTrackingRepository::save)
            .map(savedShipmentTracking -> {
                shipmentTrackingSearchRepository.save(savedShipmentTracking);

                return savedShipmentTracking;
            })
            .map(shipmentTrackingMapper::toDto);
    }

    /**
     * Get all the shipmentTrackings.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ShipmentTrackingDTO> findAll(Pageable pageable) {
        log.debug("Request to get all ShipmentTrackings");
        return shipmentTrackingRepository.findAll(pageable).map(shipmentTrackingMapper::toDto);
    }

    /**
     * Get one shipmentTracking by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ShipmentTrackingDTO> findOne(Long id) {
        log.debug("Request to get ShipmentTracking : {}", id);
        return shipmentTrackingRepository.findById(id).map(shipmentTrackingMapper::toDto);
    }

    /**
     * Delete the shipmentTracking by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete ShipmentTracking : {}", id);
        shipmentTrackingRepository.deleteById(id);
        shipmentTrackingSearchRepository.deleteById(id);
    }

    /**
     * Search for the shipmentTracking corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ShipmentTrackingDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of ShipmentTrackings for query {}", query);
        return shipmentTrackingSearchRepository.search(query, pageable).map(shipmentTrackingMapper::toDto);
    }
}
