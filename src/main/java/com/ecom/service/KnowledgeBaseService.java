package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.KnowledgeBase;
import com.ecom.repository.KnowledgeBaseRepository;
import com.ecom.repository.search.KnowledgeBaseSearchRepository;
import com.ecom.service.dto.KnowledgeBaseDTO;
import com.ecom.service.mapper.KnowledgeBaseMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link KnowledgeBase}.
 */
@Service
@Transactional
public class KnowledgeBaseService {

    private final Logger log = LoggerFactory.getLogger(KnowledgeBaseService.class);

    private final KnowledgeBaseRepository knowledgeBaseRepository;

    private final KnowledgeBaseMapper knowledgeBaseMapper;

    private final KnowledgeBaseSearchRepository knowledgeBaseSearchRepository;

    public KnowledgeBaseService(
        KnowledgeBaseRepository knowledgeBaseRepository,
        KnowledgeBaseMapper knowledgeBaseMapper,
        KnowledgeBaseSearchRepository knowledgeBaseSearchRepository
    ) {
        this.knowledgeBaseRepository = knowledgeBaseRepository;
        this.knowledgeBaseMapper = knowledgeBaseMapper;
        this.knowledgeBaseSearchRepository = knowledgeBaseSearchRepository;
    }

    /**
     * Save a knowledgeBase.
     *
     * @param knowledgeBaseDTO the entity to save.
     * @return the persisted entity.
     */
    public KnowledgeBaseDTO save(KnowledgeBaseDTO knowledgeBaseDTO) {
        log.debug("Request to save KnowledgeBase : {}", knowledgeBaseDTO);
        KnowledgeBase knowledgeBase = knowledgeBaseMapper.toEntity(knowledgeBaseDTO);
        knowledgeBase = knowledgeBaseRepository.save(knowledgeBase);
        KnowledgeBaseDTO result = knowledgeBaseMapper.toDto(knowledgeBase);
        knowledgeBaseSearchRepository.index(knowledgeBase);
        return result;
    }

    /**
     * Update a knowledgeBase.
     *
     * @param knowledgeBaseDTO the entity to save.
     * @return the persisted entity.
     */
    public KnowledgeBaseDTO update(KnowledgeBaseDTO knowledgeBaseDTO) {
        log.debug("Request to update KnowledgeBase : {}", knowledgeBaseDTO);
        KnowledgeBase knowledgeBase = knowledgeBaseMapper.toEntity(knowledgeBaseDTO);
        knowledgeBase = knowledgeBaseRepository.save(knowledgeBase);
        KnowledgeBaseDTO result = knowledgeBaseMapper.toDto(knowledgeBase);
        knowledgeBaseSearchRepository.index(knowledgeBase);
        return result;
    }

    /**
     * Partially update a knowledgeBase.
     *
     * @param knowledgeBaseDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<KnowledgeBaseDTO> partialUpdate(KnowledgeBaseDTO knowledgeBaseDTO) {
        log.debug("Request to partially update KnowledgeBase : {}", knowledgeBaseDTO);

        return knowledgeBaseRepository
            .findById(knowledgeBaseDTO.getId())
            .map(existingKnowledgeBase -> {
                knowledgeBaseMapper.partialUpdate(existingKnowledgeBase, knowledgeBaseDTO);

                return existingKnowledgeBase;
            })
            .map(knowledgeBaseRepository::save)
            .map(savedKnowledgeBase -> {
                knowledgeBaseSearchRepository.save(savedKnowledgeBase);

                return savedKnowledgeBase;
            })
            .map(knowledgeBaseMapper::toDto);
    }

    /**
     * Get all the knowledgeBases.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<KnowledgeBaseDTO> findAll(Pageable pageable) {
        log.debug("Request to get all KnowledgeBases");
        return knowledgeBaseRepository.findAll(pageable).map(knowledgeBaseMapper::toDto);
    }

    /**
     * Get one knowledgeBase by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<KnowledgeBaseDTO> findOne(Long id) {
        log.debug("Request to get KnowledgeBase : {}", id);
        return knowledgeBaseRepository.findById(id).map(knowledgeBaseMapper::toDto);
    }

    /**
     * Delete the knowledgeBase by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete KnowledgeBase : {}", id);
        knowledgeBaseRepository.deleteById(id);
        knowledgeBaseSearchRepository.deleteById(id);
    }

    /**
     * Search for the knowledgeBase corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<KnowledgeBaseDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of KnowledgeBases for query {}", query);
        return knowledgeBaseSearchRepository.search(query, pageable).map(knowledgeBaseMapper::toDto);
    }
}
