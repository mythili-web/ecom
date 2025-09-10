package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.SupportAgent;
import com.ecom.repository.SupportAgentRepository;
import com.ecom.repository.search.SupportAgentSearchRepository;
import com.ecom.service.dto.SupportAgentDTO;
import com.ecom.service.mapper.SupportAgentMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link SupportAgent}.
 */
@Service
@Transactional
public class SupportAgentService {

    private final Logger log = LoggerFactory.getLogger(SupportAgentService.class);

    private final SupportAgentRepository supportAgentRepository;

    private final SupportAgentMapper supportAgentMapper;

    private final SupportAgentSearchRepository supportAgentSearchRepository;

    public SupportAgentService(
        SupportAgentRepository supportAgentRepository,
        SupportAgentMapper supportAgentMapper,
        SupportAgentSearchRepository supportAgentSearchRepository
    ) {
        this.supportAgentRepository = supportAgentRepository;
        this.supportAgentMapper = supportAgentMapper;
        this.supportAgentSearchRepository = supportAgentSearchRepository;
    }

    /**
     * Save a supportAgent.
     *
     * @param supportAgentDTO the entity to save.
     * @return the persisted entity.
     */
    public SupportAgentDTO save(SupportAgentDTO supportAgentDTO) {
        log.debug("Request to save SupportAgent : {}", supportAgentDTO);
        SupportAgent supportAgent = supportAgentMapper.toEntity(supportAgentDTO);
        supportAgent = supportAgentRepository.save(supportAgent);
        SupportAgentDTO result = supportAgentMapper.toDto(supportAgent);
        supportAgentSearchRepository.index(supportAgent);
        return result;
    }

    /**
     * Update a supportAgent.
     *
     * @param supportAgentDTO the entity to save.
     * @return the persisted entity.
     */
    public SupportAgentDTO update(SupportAgentDTO supportAgentDTO) {
        log.debug("Request to update SupportAgent : {}", supportAgentDTO);
        SupportAgent supportAgent = supportAgentMapper.toEntity(supportAgentDTO);
        supportAgent = supportAgentRepository.save(supportAgent);
        SupportAgentDTO result = supportAgentMapper.toDto(supportAgent);
        supportAgentSearchRepository.index(supportAgent);
        return result;
    }

    /**
     * Partially update a supportAgent.
     *
     * @param supportAgentDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<SupportAgentDTO> partialUpdate(SupportAgentDTO supportAgentDTO) {
        log.debug("Request to partially update SupportAgent : {}", supportAgentDTO);

        return supportAgentRepository
            .findById(supportAgentDTO.getId())
            .map(existingSupportAgent -> {
                supportAgentMapper.partialUpdate(existingSupportAgent, supportAgentDTO);

                return existingSupportAgent;
            })
            .map(supportAgentRepository::save)
            .map(savedSupportAgent -> {
                supportAgentSearchRepository.save(savedSupportAgent);

                return savedSupportAgent;
            })
            .map(supportAgentMapper::toDto);
    }

    /**
     * Get all the supportAgents.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<SupportAgentDTO> findAll(Pageable pageable) {
        log.debug("Request to get all SupportAgents");
        return supportAgentRepository.findAll(pageable).map(supportAgentMapper::toDto);
    }

    /**
     * Get all the supportAgents with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<SupportAgentDTO> findAllWithEagerRelationships(Pageable pageable) {
        return supportAgentRepository.findAllWithEagerRelationships(pageable).map(supportAgentMapper::toDto);
    }

    /**
     * Get one supportAgent by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<SupportAgentDTO> findOne(Long id) {
        log.debug("Request to get SupportAgent : {}", id);
        return supportAgentRepository.findOneWithEagerRelationships(id).map(supportAgentMapper::toDto);
    }

    /**
     * Delete the supportAgent by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete SupportAgent : {}", id);
        supportAgentRepository.deleteById(id);
        supportAgentSearchRepository.deleteById(id);
    }

    /**
     * Search for the supportAgent corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<SupportAgentDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of SupportAgents for query {}", query);
        return supportAgentSearchRepository.search(query, pageable).map(supportAgentMapper::toDto);
    }
}
