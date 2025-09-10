package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.ReturnOrder;
import com.ecom.repository.ReturnOrderRepository;
import com.ecom.repository.search.ReturnOrderSearchRepository;
import com.ecom.service.dto.ReturnOrderDTO;
import com.ecom.service.mapper.ReturnOrderMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link ReturnOrder}.
 */
@Service
@Transactional
public class ReturnOrderService {

    private final Logger log = LoggerFactory.getLogger(ReturnOrderService.class);

    private final ReturnOrderRepository returnOrderRepository;

    private final ReturnOrderMapper returnOrderMapper;

    private final ReturnOrderSearchRepository returnOrderSearchRepository;

    public ReturnOrderService(
        ReturnOrderRepository returnOrderRepository,
        ReturnOrderMapper returnOrderMapper,
        ReturnOrderSearchRepository returnOrderSearchRepository
    ) {
        this.returnOrderRepository = returnOrderRepository;
        this.returnOrderMapper = returnOrderMapper;
        this.returnOrderSearchRepository = returnOrderSearchRepository;
    }

    /**
     * Save a returnOrder.
     *
     * @param returnOrderDTO the entity to save.
     * @return the persisted entity.
     */
    public ReturnOrderDTO save(ReturnOrderDTO returnOrderDTO) {
        log.debug("Request to save ReturnOrder : {}", returnOrderDTO);
        ReturnOrder returnOrder = returnOrderMapper.toEntity(returnOrderDTO);
        returnOrder = returnOrderRepository.save(returnOrder);
        ReturnOrderDTO result = returnOrderMapper.toDto(returnOrder);
        returnOrderSearchRepository.index(returnOrder);
        return result;
    }

    /**
     * Update a returnOrder.
     *
     * @param returnOrderDTO the entity to save.
     * @return the persisted entity.
     */
    public ReturnOrderDTO update(ReturnOrderDTO returnOrderDTO) {
        log.debug("Request to update ReturnOrder : {}", returnOrderDTO);
        ReturnOrder returnOrder = returnOrderMapper.toEntity(returnOrderDTO);
        returnOrder = returnOrderRepository.save(returnOrder);
        ReturnOrderDTO result = returnOrderMapper.toDto(returnOrder);
        returnOrderSearchRepository.index(returnOrder);
        return result;
    }

    /**
     * Partially update a returnOrder.
     *
     * @param returnOrderDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ReturnOrderDTO> partialUpdate(ReturnOrderDTO returnOrderDTO) {
        log.debug("Request to partially update ReturnOrder : {}", returnOrderDTO);

        return returnOrderRepository
            .findById(returnOrderDTO.getId())
            .map(existingReturnOrder -> {
                returnOrderMapper.partialUpdate(existingReturnOrder, returnOrderDTO);

                return existingReturnOrder;
            })
            .map(returnOrderRepository::save)
            .map(savedReturnOrder -> {
                returnOrderSearchRepository.save(savedReturnOrder);

                return savedReturnOrder;
            })
            .map(returnOrderMapper::toDto);
    }

    /**
     * Get all the returnOrders.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ReturnOrderDTO> findAll(Pageable pageable) {
        log.debug("Request to get all ReturnOrders");
        return returnOrderRepository.findAll(pageable).map(returnOrderMapper::toDto);
    }

    /**
     * Get one returnOrder by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ReturnOrderDTO> findOne(Long id) {
        log.debug("Request to get ReturnOrder : {}", id);
        return returnOrderRepository.findById(id).map(returnOrderMapper::toDto);
    }

    /**
     * Delete the returnOrder by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete ReturnOrder : {}", id);
        returnOrderRepository.deleteById(id);
        returnOrderSearchRepository.deleteById(id);
    }

    /**
     * Search for the returnOrder corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ReturnOrderDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of ReturnOrders for query {}", query);
        return returnOrderSearchRepository.search(query, pageable).map(returnOrderMapper::toDto);
    }
}
