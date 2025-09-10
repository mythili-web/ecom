package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.OrderAddress;
import com.ecom.repository.OrderAddressRepository;
import com.ecom.repository.search.OrderAddressSearchRepository;
import com.ecom.service.dto.OrderAddressDTO;
import com.ecom.service.mapper.OrderAddressMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link OrderAddress}.
 */
@Service
@Transactional
public class OrderAddressService {

    private final Logger log = LoggerFactory.getLogger(OrderAddressService.class);

    private final OrderAddressRepository orderAddressRepository;

    private final OrderAddressMapper orderAddressMapper;

    private final OrderAddressSearchRepository orderAddressSearchRepository;

    public OrderAddressService(
        OrderAddressRepository orderAddressRepository,
        OrderAddressMapper orderAddressMapper,
        OrderAddressSearchRepository orderAddressSearchRepository
    ) {
        this.orderAddressRepository = orderAddressRepository;
        this.orderAddressMapper = orderAddressMapper;
        this.orderAddressSearchRepository = orderAddressSearchRepository;
    }

    /**
     * Save a orderAddress.
     *
     * @param orderAddressDTO the entity to save.
     * @return the persisted entity.
     */
    public OrderAddressDTO save(OrderAddressDTO orderAddressDTO) {
        log.debug("Request to save OrderAddress : {}", orderAddressDTO);
        OrderAddress orderAddress = orderAddressMapper.toEntity(orderAddressDTO);
        orderAddress = orderAddressRepository.save(orderAddress);
        OrderAddressDTO result = orderAddressMapper.toDto(orderAddress);
        orderAddressSearchRepository.index(orderAddress);
        return result;
    }

    /**
     * Update a orderAddress.
     *
     * @param orderAddressDTO the entity to save.
     * @return the persisted entity.
     */
    public OrderAddressDTO update(OrderAddressDTO orderAddressDTO) {
        log.debug("Request to update OrderAddress : {}", orderAddressDTO);
        OrderAddress orderAddress = orderAddressMapper.toEntity(orderAddressDTO);
        orderAddress = orderAddressRepository.save(orderAddress);
        OrderAddressDTO result = orderAddressMapper.toDto(orderAddress);
        orderAddressSearchRepository.index(orderAddress);
        return result;
    }

    /**
     * Partially update a orderAddress.
     *
     * @param orderAddressDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<OrderAddressDTO> partialUpdate(OrderAddressDTO orderAddressDTO) {
        log.debug("Request to partially update OrderAddress : {}", orderAddressDTO);

        return orderAddressRepository
            .findById(orderAddressDTO.getId())
            .map(existingOrderAddress -> {
                orderAddressMapper.partialUpdate(existingOrderAddress, orderAddressDTO);

                return existingOrderAddress;
            })
            .map(orderAddressRepository::save)
            .map(savedOrderAddress -> {
                orderAddressSearchRepository.save(savedOrderAddress);

                return savedOrderAddress;
            })
            .map(orderAddressMapper::toDto);
    }

    /**
     * Get all the orderAddresses.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<OrderAddressDTO> findAll(Pageable pageable) {
        log.debug("Request to get all OrderAddresses");
        return orderAddressRepository.findAll(pageable).map(orderAddressMapper::toDto);
    }

    /**
     * Get one orderAddress by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<OrderAddressDTO> findOne(Long id) {
        log.debug("Request to get OrderAddress : {}", id);
        return orderAddressRepository.findById(id).map(orderAddressMapper::toDto);
    }

    /**
     * Delete the orderAddress by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete OrderAddress : {}", id);
        orderAddressRepository.deleteById(id);
        orderAddressSearchRepository.deleteById(id);
    }

    /**
     * Search for the orderAddress corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<OrderAddressDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of OrderAddresses for query {}", query);
        return orderAddressSearchRepository.search(query, pageable).map(orderAddressMapper::toDto);
    }
}
