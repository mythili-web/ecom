package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.OrderAdjustment;
import com.ecom.repository.OrderAdjustmentRepository;
import com.ecom.repository.search.OrderAdjustmentSearchRepository;
import com.ecom.service.dto.OrderAdjustmentDTO;
import com.ecom.service.mapper.OrderAdjustmentMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link OrderAdjustment}.
 */
@Service
@Transactional
public class OrderAdjustmentService {

    private final Logger log = LoggerFactory.getLogger(OrderAdjustmentService.class);

    private final OrderAdjustmentRepository orderAdjustmentRepository;

    private final OrderAdjustmentMapper orderAdjustmentMapper;

    private final OrderAdjustmentSearchRepository orderAdjustmentSearchRepository;

    public OrderAdjustmentService(
        OrderAdjustmentRepository orderAdjustmentRepository,
        OrderAdjustmentMapper orderAdjustmentMapper,
        OrderAdjustmentSearchRepository orderAdjustmentSearchRepository
    ) {
        this.orderAdjustmentRepository = orderAdjustmentRepository;
        this.orderAdjustmentMapper = orderAdjustmentMapper;
        this.orderAdjustmentSearchRepository = orderAdjustmentSearchRepository;
    }

    /**
     * Save a orderAdjustment.
     *
     * @param orderAdjustmentDTO the entity to save.
     * @return the persisted entity.
     */
    public OrderAdjustmentDTO save(OrderAdjustmentDTO orderAdjustmentDTO) {
        log.debug("Request to save OrderAdjustment : {}", orderAdjustmentDTO);
        OrderAdjustment orderAdjustment = orderAdjustmentMapper.toEntity(orderAdjustmentDTO);
        orderAdjustment = orderAdjustmentRepository.save(orderAdjustment);
        OrderAdjustmentDTO result = orderAdjustmentMapper.toDto(orderAdjustment);
        orderAdjustmentSearchRepository.index(orderAdjustment);
        return result;
    }

    /**
     * Update a orderAdjustment.
     *
     * @param orderAdjustmentDTO the entity to save.
     * @return the persisted entity.
     */
    public OrderAdjustmentDTO update(OrderAdjustmentDTO orderAdjustmentDTO) {
        log.debug("Request to update OrderAdjustment : {}", orderAdjustmentDTO);
        OrderAdjustment orderAdjustment = orderAdjustmentMapper.toEntity(orderAdjustmentDTO);
        orderAdjustment = orderAdjustmentRepository.save(orderAdjustment);
        OrderAdjustmentDTO result = orderAdjustmentMapper.toDto(orderAdjustment);
        orderAdjustmentSearchRepository.index(orderAdjustment);
        return result;
    }

    /**
     * Partially update a orderAdjustment.
     *
     * @param orderAdjustmentDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<OrderAdjustmentDTO> partialUpdate(OrderAdjustmentDTO orderAdjustmentDTO) {
        log.debug("Request to partially update OrderAdjustment : {}", orderAdjustmentDTO);

        return orderAdjustmentRepository
            .findById(orderAdjustmentDTO.getId())
            .map(existingOrderAdjustment -> {
                orderAdjustmentMapper.partialUpdate(existingOrderAdjustment, orderAdjustmentDTO);

                return existingOrderAdjustment;
            })
            .map(orderAdjustmentRepository::save)
            .map(savedOrderAdjustment -> {
                orderAdjustmentSearchRepository.save(savedOrderAdjustment);

                return savedOrderAdjustment;
            })
            .map(orderAdjustmentMapper::toDto);
    }

    /**
     * Get all the orderAdjustments.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<OrderAdjustmentDTO> findAll(Pageable pageable) {
        log.debug("Request to get all OrderAdjustments");
        return orderAdjustmentRepository.findAll(pageable).map(orderAdjustmentMapper::toDto);
    }

    /**
     * Get one orderAdjustment by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<OrderAdjustmentDTO> findOne(Long id) {
        log.debug("Request to get OrderAdjustment : {}", id);
        return orderAdjustmentRepository.findById(id).map(orderAdjustmentMapper::toDto);
    }

    /**
     * Delete the orderAdjustment by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete OrderAdjustment : {}", id);
        orderAdjustmentRepository.deleteById(id);
        orderAdjustmentSearchRepository.deleteById(id);
    }

    /**
     * Search for the orderAdjustment corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<OrderAdjustmentDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of OrderAdjustments for query {}", query);
        return orderAdjustmentSearchRepository.search(query, pageable).map(orderAdjustmentMapper::toDto);
    }
}
