package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.AuthenticationLog;
import com.ecom.repository.AuthenticationLogRepository;
import com.ecom.repository.search.AuthenticationLogSearchRepository;
import com.ecom.service.dto.AuthenticationLogDTO;
import com.ecom.service.mapper.AuthenticationLogMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link AuthenticationLog}.
 */
@Service
@Transactional
public class AuthenticationLogService {

    private final Logger log = LoggerFactory.getLogger(AuthenticationLogService.class);

    private final AuthenticationLogRepository authenticationLogRepository;

    private final AuthenticationLogMapper authenticationLogMapper;

    private final AuthenticationLogSearchRepository authenticationLogSearchRepository;

    public AuthenticationLogService(
        AuthenticationLogRepository authenticationLogRepository,
        AuthenticationLogMapper authenticationLogMapper,
        AuthenticationLogSearchRepository authenticationLogSearchRepository
    ) {
        this.authenticationLogRepository = authenticationLogRepository;
        this.authenticationLogMapper = authenticationLogMapper;
        this.authenticationLogSearchRepository = authenticationLogSearchRepository;
    }

    /**
     * Save a authenticationLog.
     *
     * @param authenticationLogDTO the entity to save.
     * @return the persisted entity.
     */
    public AuthenticationLogDTO save(AuthenticationLogDTO authenticationLogDTO) {
        log.debug("Request to save AuthenticationLog : {}", authenticationLogDTO);
        AuthenticationLog authenticationLog = authenticationLogMapper.toEntity(authenticationLogDTO);
        authenticationLog = authenticationLogRepository.save(authenticationLog);
        AuthenticationLogDTO result = authenticationLogMapper.toDto(authenticationLog);
        authenticationLogSearchRepository.index(authenticationLog);
        return result;
    }

    /**
     * Update a authenticationLog.
     *
     * @param authenticationLogDTO the entity to save.
     * @return the persisted entity.
     */
    public AuthenticationLogDTO update(AuthenticationLogDTO authenticationLogDTO) {
        log.debug("Request to update AuthenticationLog : {}", authenticationLogDTO);
        AuthenticationLog authenticationLog = authenticationLogMapper.toEntity(authenticationLogDTO);
        authenticationLog = authenticationLogRepository.save(authenticationLog);
        AuthenticationLogDTO result = authenticationLogMapper.toDto(authenticationLog);
        authenticationLogSearchRepository.index(authenticationLog);
        return result;
    }

    /**
     * Partially update a authenticationLog.
     *
     * @param authenticationLogDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<AuthenticationLogDTO> partialUpdate(AuthenticationLogDTO authenticationLogDTO) {
        log.debug("Request to partially update AuthenticationLog : {}", authenticationLogDTO);

        return authenticationLogRepository
            .findById(authenticationLogDTO.getId())
            .map(existingAuthenticationLog -> {
                authenticationLogMapper.partialUpdate(existingAuthenticationLog, authenticationLogDTO);

                return existingAuthenticationLog;
            })
            .map(authenticationLogRepository::save)
            .map(savedAuthenticationLog -> {
                authenticationLogSearchRepository.save(savedAuthenticationLog);

                return savedAuthenticationLog;
            })
            .map(authenticationLogMapper::toDto);
    }

    /**
     * Get all the authenticationLogs.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<AuthenticationLogDTO> findAll(Pageable pageable) {
        log.debug("Request to get all AuthenticationLogs");
        return authenticationLogRepository.findAll(pageable).map(authenticationLogMapper::toDto);
    }

    /**
     * Get one authenticationLog by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<AuthenticationLogDTO> findOne(Long id) {
        log.debug("Request to get AuthenticationLog : {}", id);
        return authenticationLogRepository.findById(id).map(authenticationLogMapper::toDto);
    }

    /**
     * Delete the authenticationLog by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete AuthenticationLog : {}", id);
        authenticationLogRepository.deleteById(id);
        authenticationLogSearchRepository.deleteById(id);
    }

    /**
     * Search for the authenticationLog corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<AuthenticationLogDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of AuthenticationLogs for query {}", query);
        return authenticationLogSearchRepository.search(query, pageable).map(authenticationLogMapper::toDto);
    }
}
