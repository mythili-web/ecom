package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.OrderAdjustmentHistory;
import com.ecom.repository.OrderAdjustmentHistoryRepository;
import com.ecom.repository.search.OrderAdjustmentHistorySearchRepository;
import com.ecom.service.dto.OrderAdjustmentHistoryDTO;
import com.ecom.service.mapper.OrderAdjustmentHistoryMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link OrderAdjustmentHistory}.
 */
@Service
@Transactional
public class OrderAdjustmentHistoryService {

    private final Logger log = LoggerFactory.getLogger(OrderAdjustmentHistoryService.class);

    private final OrderAdjustmentHistoryRepository orderAdjustmentHistoryRepository;

    private final OrderAdjustmentHistoryMapper orderAdjustmentHistoryMapper;

    private final OrderAdjustmentHistorySearchRepository orderAdjustmentHistorySearchRepository;

    public OrderAdjustmentHistoryService(
        OrderAdjustmentHistoryRepository orderAdjustmentHistoryRepository,
        OrderAdjustmentHistoryMapper orderAdjustmentHistoryMapper,
        OrderAdjustmentHistorySearchRepository orderAdjustmentHistorySearchRepository
    ) {
        this.orderAdjustmentHistoryRepository = orderAdjustmentHistoryRepository;
        this.orderAdjustmentHistoryMapper = orderAdjustmentHistoryMapper;
        this.orderAdjustmentHistorySearchRepository = orderAdjustmentHistorySearchRepository;
    }

    /**
     * Save a orderAdjustmentHistory.
     *
     * @param orderAdjustmentHistoryDTO the entity to save.
     * @return the persisted entity.
     */
    public OrderAdjustmentHistoryDTO save(OrderAdjustmentHistoryDTO orderAdjustmentHistoryDTO) {
        log.debug("Request to save OrderAdjustmentHistory : {}", orderAdjustmentHistoryDTO);
        OrderAdjustmentHistory orderAdjustmentHistory = orderAdjustmentHistoryMapper.toEntity(orderAdjustmentHistoryDTO);
        orderAdjustmentHistory = orderAdjustmentHistoryRepository.save(orderAdjustmentHistory);
        OrderAdjustmentHistoryDTO result = orderAdjustmentHistoryMapper.toDto(orderAdjustmentHistory);
        orderAdjustmentHistorySearchRepository.index(orderAdjustmentHistory);
        return result;
    }

    /**
     * Update a orderAdjustmentHistory.
     *
     * @param orderAdjustmentHistoryDTO the entity to save.
     * @return the persisted entity.
     */
    public OrderAdjustmentHistoryDTO update(OrderAdjustmentHistoryDTO orderAdjustmentHistoryDTO) {
        log.debug("Request to update OrderAdjustmentHistory : {}", orderAdjustmentHistoryDTO);
        OrderAdjustmentHistory orderAdjustmentHistory = orderAdjustmentHistoryMapper.toEntity(orderAdjustmentHistoryDTO);
        orderAdjustmentHistory = orderAdjustmentHistoryRepository.save(orderAdjustmentHistory);
        OrderAdjustmentHistoryDTO result = orderAdjustmentHistoryMapper.toDto(orderAdjustmentHistory);
        orderAdjustmentHistorySearchRepository.index(orderAdjustmentHistory);
        return result;
    }

    /**
     * Partially update a orderAdjustmentHistory.
     *
     * @param orderAdjustmentHistoryDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<OrderAdjustmentHistoryDTO> partialUpdate(OrderAdjustmentHistoryDTO orderAdjustmentHistoryDTO) {
        log.debug("Request to partially update OrderAdjustmentHistory : {}", orderAdjustmentHistoryDTO);

        return orderAdjustmentHistoryRepository
            .findById(orderAdjustmentHistoryDTO.getId())
            .map(existingOrderAdjustmentHistory -> {
                orderAdjustmentHistoryMapper.partialUpdate(existingOrderAdjustmentHistory, orderAdjustmentHistoryDTO);

                return existingOrderAdjustmentHistory;
            })
            .map(orderAdjustmentHistoryRepository::save)
            .map(savedOrderAdjustmentHistory -> {
                orderAdjustmentHistorySearchRepository.save(savedOrderAdjustmentHistory);

                return savedOrderAdjustmentHistory;
            })
            .map(orderAdjustmentHistoryMapper::toDto);
    }

    /**
     * Get all the orderAdjustmentHistories.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<OrderAdjustmentHistoryDTO> findAll(Pageable pageable) {
        log.debug("Request to get all OrderAdjustmentHistories");
        return orderAdjustmentHistoryRepository.findAll(pageable).map(orderAdjustmentHistoryMapper::toDto);
    }

    /**
     * Get one orderAdjustmentHistory by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<OrderAdjustmentHistoryDTO> findOne(Long id) {
        log.debug("Request to get OrderAdjustmentHistory : {}", id);
        return orderAdjustmentHistoryRepository.findById(id).map(orderAdjustmentHistoryMapper::toDto);
    }

    /**
     * Delete the orderAdjustmentHistory by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete OrderAdjustmentHistory : {}", id);
        orderAdjustmentHistoryRepository.deleteById(id);
        orderAdjustmentHistorySearchRepository.deleteById(id);
    }

    /**
     * Search for the orderAdjustmentHistory corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<OrderAdjustmentHistoryDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of OrderAdjustmentHistories for query {}", query);
        return orderAdjustmentHistorySearchRepository.search(query, pageable).map(orderAdjustmentHistoryMapper::toDto);
    }
}
