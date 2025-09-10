package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.OrderHistory;
import com.ecom.repository.OrderHistoryRepository;
import com.ecom.repository.search.OrderHistorySearchRepository;
import com.ecom.service.dto.OrderHistoryDTO;
import com.ecom.service.mapper.OrderHistoryMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link OrderHistory}.
 */
@Service
@Transactional
public class OrderHistoryService {

    private final Logger log = LoggerFactory.getLogger(OrderHistoryService.class);

    private final OrderHistoryRepository orderHistoryRepository;

    private final OrderHistoryMapper orderHistoryMapper;

    private final OrderHistorySearchRepository orderHistorySearchRepository;

    public OrderHistoryService(
        OrderHistoryRepository orderHistoryRepository,
        OrderHistoryMapper orderHistoryMapper,
        OrderHistorySearchRepository orderHistorySearchRepository
    ) {
        this.orderHistoryRepository = orderHistoryRepository;
        this.orderHistoryMapper = orderHistoryMapper;
        this.orderHistorySearchRepository = orderHistorySearchRepository;
    }

    /**
     * Save a orderHistory.
     *
     * @param orderHistoryDTO the entity to save.
     * @return the persisted entity.
     */
    public OrderHistoryDTO save(OrderHistoryDTO orderHistoryDTO) {
        log.debug("Request to save OrderHistory : {}", orderHistoryDTO);
        OrderHistory orderHistory = orderHistoryMapper.toEntity(orderHistoryDTO);
        orderHistory = orderHistoryRepository.save(orderHistory);
        OrderHistoryDTO result = orderHistoryMapper.toDto(orderHistory);
        orderHistorySearchRepository.index(orderHistory);
        return result;
    }

    /**
     * Update a orderHistory.
     *
     * @param orderHistoryDTO the entity to save.
     * @return the persisted entity.
     */
    public OrderHistoryDTO update(OrderHistoryDTO orderHistoryDTO) {
        log.debug("Request to update OrderHistory : {}", orderHistoryDTO);
        OrderHistory orderHistory = orderHistoryMapper.toEntity(orderHistoryDTO);
        orderHistory = orderHistoryRepository.save(orderHistory);
        OrderHistoryDTO result = orderHistoryMapper.toDto(orderHistory);
        orderHistorySearchRepository.index(orderHistory);
        return result;
    }

    /**
     * Partially update a orderHistory.
     *
     * @param orderHistoryDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<OrderHistoryDTO> partialUpdate(OrderHistoryDTO orderHistoryDTO) {
        log.debug("Request to partially update OrderHistory : {}", orderHistoryDTO);

        return orderHistoryRepository
            .findById(orderHistoryDTO.getId())
            .map(existingOrderHistory -> {
                orderHistoryMapper.partialUpdate(existingOrderHistory, orderHistoryDTO);

                return existingOrderHistory;
            })
            .map(orderHistoryRepository::save)
            .map(savedOrderHistory -> {
                orderHistorySearchRepository.save(savedOrderHistory);

                return savedOrderHistory;
            })
            .map(orderHistoryMapper::toDto);
    }

    /**
     * Get all the orderHistories.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<OrderHistoryDTO> findAll(Pageable pageable) {
        log.debug("Request to get all OrderHistories");
        return orderHistoryRepository.findAll(pageable).map(orderHistoryMapper::toDto);
    }

    /**
     * Get one orderHistory by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<OrderHistoryDTO> findOne(Long id) {
        log.debug("Request to get OrderHistory : {}", id);
        return orderHistoryRepository.findById(id).map(orderHistoryMapper::toDto);
    }

    /**
     * Delete the orderHistory by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete OrderHistory : {}", id);
        orderHistoryRepository.deleteById(id);
        orderHistorySearchRepository.deleteById(id);
    }

    /**
     * Search for the orderHistory corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<OrderHistoryDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of OrderHistories for query {}", query);
        return orderHistorySearchRepository.search(query, pageable).map(orderHistoryMapper::toDto);
    }
}
