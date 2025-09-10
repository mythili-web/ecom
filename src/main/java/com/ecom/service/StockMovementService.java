package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.StockMovement;
import com.ecom.repository.StockMovementRepository;
import com.ecom.repository.search.StockMovementSearchRepository;
import com.ecom.service.dto.StockMovementDTO;
import com.ecom.service.mapper.StockMovementMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link StockMovement}.
 */
@Service
@Transactional
public class StockMovementService {

    private final Logger log = LoggerFactory.getLogger(StockMovementService.class);

    private final StockMovementRepository stockMovementRepository;

    private final StockMovementMapper stockMovementMapper;

    private final StockMovementSearchRepository stockMovementSearchRepository;

    public StockMovementService(
        StockMovementRepository stockMovementRepository,
        StockMovementMapper stockMovementMapper,
        StockMovementSearchRepository stockMovementSearchRepository
    ) {
        this.stockMovementRepository = stockMovementRepository;
        this.stockMovementMapper = stockMovementMapper;
        this.stockMovementSearchRepository = stockMovementSearchRepository;
    }

    /**
     * Save a stockMovement.
     *
     * @param stockMovementDTO the entity to save.
     * @return the persisted entity.
     */
    public StockMovementDTO save(StockMovementDTO stockMovementDTO) {
        log.debug("Request to save StockMovement : {}", stockMovementDTO);
        StockMovement stockMovement = stockMovementMapper.toEntity(stockMovementDTO);
        stockMovement = stockMovementRepository.save(stockMovement);
        StockMovementDTO result = stockMovementMapper.toDto(stockMovement);
        stockMovementSearchRepository.index(stockMovement);
        return result;
    }

    /**
     * Update a stockMovement.
     *
     * @param stockMovementDTO the entity to save.
     * @return the persisted entity.
     */
    public StockMovementDTO update(StockMovementDTO stockMovementDTO) {
        log.debug("Request to update StockMovement : {}", stockMovementDTO);
        StockMovement stockMovement = stockMovementMapper.toEntity(stockMovementDTO);
        stockMovement = stockMovementRepository.save(stockMovement);
        StockMovementDTO result = stockMovementMapper.toDto(stockMovement);
        stockMovementSearchRepository.index(stockMovement);
        return result;
    }

    /**
     * Partially update a stockMovement.
     *
     * @param stockMovementDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<StockMovementDTO> partialUpdate(StockMovementDTO stockMovementDTO) {
        log.debug("Request to partially update StockMovement : {}", stockMovementDTO);

        return stockMovementRepository
            .findById(stockMovementDTO.getId())
            .map(existingStockMovement -> {
                stockMovementMapper.partialUpdate(existingStockMovement, stockMovementDTO);

                return existingStockMovement;
            })
            .map(stockMovementRepository::save)
            .map(savedStockMovement -> {
                stockMovementSearchRepository.save(savedStockMovement);

                return savedStockMovement;
            })
            .map(stockMovementMapper::toDto);
    }

    /**
     * Get all the stockMovements.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<StockMovementDTO> findAll(Pageable pageable) {
        log.debug("Request to get all StockMovements");
        return stockMovementRepository.findAll(pageable).map(stockMovementMapper::toDto);
    }

    /**
     * Get one stockMovement by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<StockMovementDTO> findOne(Long id) {
        log.debug("Request to get StockMovement : {}", id);
        return stockMovementRepository.findById(id).map(stockMovementMapper::toDto);
    }

    /**
     * Delete the stockMovement by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete StockMovement : {}", id);
        stockMovementRepository.deleteById(id);
        stockMovementSearchRepository.deleteById(id);
    }

    /**
     * Search for the stockMovement corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<StockMovementDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of StockMovements for query {}", query);
        return stockMovementSearchRepository.search(query, pageable).map(stockMovementMapper::toDto);
    }
}
