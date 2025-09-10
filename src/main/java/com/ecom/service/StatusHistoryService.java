package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.StatusHistory;
import com.ecom.repository.StatusHistoryRepository;
import com.ecom.repository.search.StatusHistorySearchRepository;
import com.ecom.service.dto.StatusHistoryDTO;
import com.ecom.service.mapper.StatusHistoryMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link StatusHistory}.
 */
@Service
@Transactional
public class StatusHistoryService {

    private final Logger log = LoggerFactory.getLogger(StatusHistoryService.class);

    private final StatusHistoryRepository statusHistoryRepository;

    private final StatusHistoryMapper statusHistoryMapper;

    private final StatusHistorySearchRepository statusHistorySearchRepository;

    public StatusHistoryService(
        StatusHistoryRepository statusHistoryRepository,
        StatusHistoryMapper statusHistoryMapper,
        StatusHistorySearchRepository statusHistorySearchRepository
    ) {
        this.statusHistoryRepository = statusHistoryRepository;
        this.statusHistoryMapper = statusHistoryMapper;
        this.statusHistorySearchRepository = statusHistorySearchRepository;
    }

    /**
     * Save a statusHistory.
     *
     * @param statusHistoryDTO the entity to save.
     * @return the persisted entity.
     */
    public StatusHistoryDTO save(StatusHistoryDTO statusHistoryDTO) {
        log.debug("Request to save StatusHistory : {}", statusHistoryDTO);
        StatusHistory statusHistory = statusHistoryMapper.toEntity(statusHistoryDTO);
        statusHistory = statusHistoryRepository.save(statusHistory);
        StatusHistoryDTO result = statusHistoryMapper.toDto(statusHistory);
        statusHistorySearchRepository.index(statusHistory);
        return result;
    }

    /**
     * Update a statusHistory.
     *
     * @param statusHistoryDTO the entity to save.
     * @return the persisted entity.
     */
    public StatusHistoryDTO update(StatusHistoryDTO statusHistoryDTO) {
        log.debug("Request to update StatusHistory : {}", statusHistoryDTO);
        StatusHistory statusHistory = statusHistoryMapper.toEntity(statusHistoryDTO);
        statusHistory = statusHistoryRepository.save(statusHistory);
        StatusHistoryDTO result = statusHistoryMapper.toDto(statusHistory);
        statusHistorySearchRepository.index(statusHistory);
        return result;
    }

    /**
     * Partially update a statusHistory.
     *
     * @param statusHistoryDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<StatusHistoryDTO> partialUpdate(StatusHistoryDTO statusHistoryDTO) {
        log.debug("Request to partially update StatusHistory : {}", statusHistoryDTO);

        return statusHistoryRepository
            .findById(statusHistoryDTO.getId())
            .map(existingStatusHistory -> {
                statusHistoryMapper.partialUpdate(existingStatusHistory, statusHistoryDTO);

                return existingStatusHistory;
            })
            .map(statusHistoryRepository::save)
            .map(savedStatusHistory -> {
                statusHistorySearchRepository.save(savedStatusHistory);

                return savedStatusHistory;
            })
            .map(statusHistoryMapper::toDto);
    }

    /**
     * Get all the statusHistories.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<StatusHistoryDTO> findAll(Pageable pageable) {
        log.debug("Request to get all StatusHistories");
        return statusHistoryRepository.findAll(pageable).map(statusHistoryMapper::toDto);
    }

    /**
     * Get one statusHistory by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<StatusHistoryDTO> findOne(Long id) {
        log.debug("Request to get StatusHistory : {}", id);
        return statusHistoryRepository.findById(id).map(statusHistoryMapper::toDto);
    }

    /**
     * Delete the statusHistory by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete StatusHistory : {}", id);
        statusHistoryRepository.deleteById(id);
        statusHistorySearchRepository.deleteById(id);
    }

    /**
     * Search for the statusHistory corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<StatusHistoryDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of StatusHistories for query {}", query);
        return statusHistorySearchRepository.search(query, pageable).map(statusHistoryMapper::toDto);
    }
}
