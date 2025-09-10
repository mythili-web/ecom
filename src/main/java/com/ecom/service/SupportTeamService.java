package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.SupportTeam;
import com.ecom.repository.SupportTeamRepository;
import com.ecom.repository.search.SupportTeamSearchRepository;
import com.ecom.service.dto.SupportTeamDTO;
import com.ecom.service.mapper.SupportTeamMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link SupportTeam}.
 */
@Service
@Transactional
public class SupportTeamService {

    private final Logger log = LoggerFactory.getLogger(SupportTeamService.class);

    private final SupportTeamRepository supportTeamRepository;

    private final SupportTeamMapper supportTeamMapper;

    private final SupportTeamSearchRepository supportTeamSearchRepository;

    public SupportTeamService(
        SupportTeamRepository supportTeamRepository,
        SupportTeamMapper supportTeamMapper,
        SupportTeamSearchRepository supportTeamSearchRepository
    ) {
        this.supportTeamRepository = supportTeamRepository;
        this.supportTeamMapper = supportTeamMapper;
        this.supportTeamSearchRepository = supportTeamSearchRepository;
    }

    /**
     * Save a supportTeam.
     *
     * @param supportTeamDTO the entity to save.
     * @return the persisted entity.
     */
    public SupportTeamDTO save(SupportTeamDTO supportTeamDTO) {
        log.debug("Request to save SupportTeam : {}", supportTeamDTO);
        SupportTeam supportTeam = supportTeamMapper.toEntity(supportTeamDTO);
        supportTeam = supportTeamRepository.save(supportTeam);
        SupportTeamDTO result = supportTeamMapper.toDto(supportTeam);
        supportTeamSearchRepository.index(supportTeam);
        return result;
    }

    /**
     * Update a supportTeam.
     *
     * @param supportTeamDTO the entity to save.
     * @return the persisted entity.
     */
    public SupportTeamDTO update(SupportTeamDTO supportTeamDTO) {
        log.debug("Request to update SupportTeam : {}", supportTeamDTO);
        SupportTeam supportTeam = supportTeamMapper.toEntity(supportTeamDTO);
        supportTeam = supportTeamRepository.save(supportTeam);
        SupportTeamDTO result = supportTeamMapper.toDto(supportTeam);
        supportTeamSearchRepository.index(supportTeam);
        return result;
    }

    /**
     * Partially update a supportTeam.
     *
     * @param supportTeamDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<SupportTeamDTO> partialUpdate(SupportTeamDTO supportTeamDTO) {
        log.debug("Request to partially update SupportTeam : {}", supportTeamDTO);

        return supportTeamRepository
            .findById(supportTeamDTO.getId())
            .map(existingSupportTeam -> {
                supportTeamMapper.partialUpdate(existingSupportTeam, supportTeamDTO);

                return existingSupportTeam;
            })
            .map(supportTeamRepository::save)
            .map(savedSupportTeam -> {
                supportTeamSearchRepository.save(savedSupportTeam);

                return savedSupportTeam;
            })
            .map(supportTeamMapper::toDto);
    }

    /**
     * Get all the supportTeams.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<SupportTeamDTO> findAll(Pageable pageable) {
        log.debug("Request to get all SupportTeams");
        return supportTeamRepository.findAll(pageable).map(supportTeamMapper::toDto);
    }

    /**
     * Get one supportTeam by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<SupportTeamDTO> findOne(Long id) {
        log.debug("Request to get SupportTeam : {}", id);
        return supportTeamRepository.findById(id).map(supportTeamMapper::toDto);
    }

    /**
     * Delete the supportTeam by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete SupportTeam : {}", id);
        supportTeamRepository.deleteById(id);
        supportTeamSearchRepository.deleteById(id);
    }

    /**
     * Search for the supportTeam corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<SupportTeamDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of SupportTeams for query {}", query);
        return supportTeamSearchRepository.search(query, pageable).map(supportTeamMapper::toDto);
    }
}
