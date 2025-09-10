package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.SecurityLevel;
import com.ecom.repository.SecurityLevelRepository;
import com.ecom.repository.search.SecurityLevelSearchRepository;
import com.ecom.service.dto.SecurityLevelDTO;
import com.ecom.service.mapper.SecurityLevelMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link SecurityLevel}.
 */
@Service
@Transactional
public class SecurityLevelService {

    private final Logger log = LoggerFactory.getLogger(SecurityLevelService.class);

    private final SecurityLevelRepository securityLevelRepository;

    private final SecurityLevelMapper securityLevelMapper;

    private final SecurityLevelSearchRepository securityLevelSearchRepository;

    public SecurityLevelService(
        SecurityLevelRepository securityLevelRepository,
        SecurityLevelMapper securityLevelMapper,
        SecurityLevelSearchRepository securityLevelSearchRepository
    ) {
        this.securityLevelRepository = securityLevelRepository;
        this.securityLevelMapper = securityLevelMapper;
        this.securityLevelSearchRepository = securityLevelSearchRepository;
    }

    /**
     * Save a securityLevel.
     *
     * @param securityLevelDTO the entity to save.
     * @return the persisted entity.
     */
    public SecurityLevelDTO save(SecurityLevelDTO securityLevelDTO) {
        log.debug("Request to save SecurityLevel : {}", securityLevelDTO);
        SecurityLevel securityLevel = securityLevelMapper.toEntity(securityLevelDTO);
        securityLevel = securityLevelRepository.save(securityLevel);
        SecurityLevelDTO result = securityLevelMapper.toDto(securityLevel);
        securityLevelSearchRepository.index(securityLevel);
        return result;
    }

    /**
     * Update a securityLevel.
     *
     * @param securityLevelDTO the entity to save.
     * @return the persisted entity.
     */
    public SecurityLevelDTO update(SecurityLevelDTO securityLevelDTO) {
        log.debug("Request to update SecurityLevel : {}", securityLevelDTO);
        SecurityLevel securityLevel = securityLevelMapper.toEntity(securityLevelDTO);
        securityLevel = securityLevelRepository.save(securityLevel);
        SecurityLevelDTO result = securityLevelMapper.toDto(securityLevel);
        securityLevelSearchRepository.index(securityLevel);
        return result;
    }

    /**
     * Partially update a securityLevel.
     *
     * @param securityLevelDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<SecurityLevelDTO> partialUpdate(SecurityLevelDTO securityLevelDTO) {
        log.debug("Request to partially update SecurityLevel : {}", securityLevelDTO);

        return securityLevelRepository
            .findById(securityLevelDTO.getId())
            .map(existingSecurityLevel -> {
                securityLevelMapper.partialUpdate(existingSecurityLevel, securityLevelDTO);

                return existingSecurityLevel;
            })
            .map(securityLevelRepository::save)
            .map(savedSecurityLevel -> {
                securityLevelSearchRepository.save(savedSecurityLevel);

                return savedSecurityLevel;
            })
            .map(securityLevelMapper::toDto);
    }

    /**
     * Get all the securityLevels.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<SecurityLevelDTO> findAll(Pageable pageable) {
        log.debug("Request to get all SecurityLevels");
        return securityLevelRepository.findAll(pageable).map(securityLevelMapper::toDto);
    }

    /**
     * Get one securityLevel by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<SecurityLevelDTO> findOne(Long id) {
        log.debug("Request to get SecurityLevel : {}", id);
        return securityLevelRepository.findById(id).map(securityLevelMapper::toDto);
    }

    /**
     * Delete the securityLevel by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete SecurityLevel : {}", id);
        securityLevelRepository.deleteById(id);
        securityLevelSearchRepository.deleteById(id);
    }

    /**
     * Search for the securityLevel corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<SecurityLevelDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of SecurityLevels for query {}", query);
        return securityLevelSearchRepository.search(query, pageable).map(securityLevelMapper::toDto);
    }
}
