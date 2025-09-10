package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.ReturnOrderItem;
import com.ecom.repository.ReturnOrderItemRepository;
import com.ecom.repository.search.ReturnOrderItemSearchRepository;
import com.ecom.service.dto.ReturnOrderItemDTO;
import com.ecom.service.mapper.ReturnOrderItemMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link ReturnOrderItem}.
 */
@Service
@Transactional
public class ReturnOrderItemService {

    private final Logger log = LoggerFactory.getLogger(ReturnOrderItemService.class);

    private final ReturnOrderItemRepository returnOrderItemRepository;

    private final ReturnOrderItemMapper returnOrderItemMapper;

    private final ReturnOrderItemSearchRepository returnOrderItemSearchRepository;

    public ReturnOrderItemService(
        ReturnOrderItemRepository returnOrderItemRepository,
        ReturnOrderItemMapper returnOrderItemMapper,
        ReturnOrderItemSearchRepository returnOrderItemSearchRepository
    ) {
        this.returnOrderItemRepository = returnOrderItemRepository;
        this.returnOrderItemMapper = returnOrderItemMapper;
        this.returnOrderItemSearchRepository = returnOrderItemSearchRepository;
    }

    /**
     * Save a returnOrderItem.
     *
     * @param returnOrderItemDTO the entity to save.
     * @return the persisted entity.
     */
    public ReturnOrderItemDTO save(ReturnOrderItemDTO returnOrderItemDTO) {
        log.debug("Request to save ReturnOrderItem : {}", returnOrderItemDTO);
        ReturnOrderItem returnOrderItem = returnOrderItemMapper.toEntity(returnOrderItemDTO);
        returnOrderItem = returnOrderItemRepository.save(returnOrderItem);
        ReturnOrderItemDTO result = returnOrderItemMapper.toDto(returnOrderItem);
        returnOrderItemSearchRepository.index(returnOrderItem);
        return result;
    }

    /**
     * Update a returnOrderItem.
     *
     * @param returnOrderItemDTO the entity to save.
     * @return the persisted entity.
     */
    public ReturnOrderItemDTO update(ReturnOrderItemDTO returnOrderItemDTO) {
        log.debug("Request to update ReturnOrderItem : {}", returnOrderItemDTO);
        ReturnOrderItem returnOrderItem = returnOrderItemMapper.toEntity(returnOrderItemDTO);
        returnOrderItem = returnOrderItemRepository.save(returnOrderItem);
        ReturnOrderItemDTO result = returnOrderItemMapper.toDto(returnOrderItem);
        returnOrderItemSearchRepository.index(returnOrderItem);
        return result;
    }

    /**
     * Partially update a returnOrderItem.
     *
     * @param returnOrderItemDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ReturnOrderItemDTO> partialUpdate(ReturnOrderItemDTO returnOrderItemDTO) {
        log.debug("Request to partially update ReturnOrderItem : {}", returnOrderItemDTO);

        return returnOrderItemRepository
            .findById(returnOrderItemDTO.getId())
            .map(existingReturnOrderItem -> {
                returnOrderItemMapper.partialUpdate(existingReturnOrderItem, returnOrderItemDTO);

                return existingReturnOrderItem;
            })
            .map(returnOrderItemRepository::save)
            .map(savedReturnOrderItem -> {
                returnOrderItemSearchRepository.save(savedReturnOrderItem);

                return savedReturnOrderItem;
            })
            .map(returnOrderItemMapper::toDto);
    }

    /**
     * Get all the returnOrderItems.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ReturnOrderItemDTO> findAll(Pageable pageable) {
        log.debug("Request to get all ReturnOrderItems");
        return returnOrderItemRepository.findAll(pageable).map(returnOrderItemMapper::toDto);
    }

    /**
     * Get one returnOrderItem by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ReturnOrderItemDTO> findOne(Long id) {
        log.debug("Request to get ReturnOrderItem : {}", id);
        return returnOrderItemRepository.findById(id).map(returnOrderItemMapper::toDto);
    }

    /**
     * Delete the returnOrderItem by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete ReturnOrderItem : {}", id);
        returnOrderItemRepository.deleteById(id);
        returnOrderItemSearchRepository.deleteById(id);
    }

    /**
     * Search for the returnOrderItem corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ReturnOrderItemDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of ReturnOrderItems for query {}", query);
        return returnOrderItemSearchRepository.search(query, pageable).map(returnOrderItemMapper::toDto);
    }
}
