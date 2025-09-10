package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.TicketEscalation;
import com.ecom.repository.TicketEscalationRepository;
import com.ecom.repository.search.TicketEscalationSearchRepository;
import com.ecom.service.dto.TicketEscalationDTO;
import com.ecom.service.mapper.TicketEscalationMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link TicketEscalation}.
 */
@Service
@Transactional
public class TicketEscalationService {

    private final Logger log = LoggerFactory.getLogger(TicketEscalationService.class);

    private final TicketEscalationRepository ticketEscalationRepository;

    private final TicketEscalationMapper ticketEscalationMapper;

    private final TicketEscalationSearchRepository ticketEscalationSearchRepository;

    public TicketEscalationService(
        TicketEscalationRepository ticketEscalationRepository,
        TicketEscalationMapper ticketEscalationMapper,
        TicketEscalationSearchRepository ticketEscalationSearchRepository
    ) {
        this.ticketEscalationRepository = ticketEscalationRepository;
        this.ticketEscalationMapper = ticketEscalationMapper;
        this.ticketEscalationSearchRepository = ticketEscalationSearchRepository;
    }

    /**
     * Save a ticketEscalation.
     *
     * @param ticketEscalationDTO the entity to save.
     * @return the persisted entity.
     */
    public TicketEscalationDTO save(TicketEscalationDTO ticketEscalationDTO) {
        log.debug("Request to save TicketEscalation : {}", ticketEscalationDTO);
        TicketEscalation ticketEscalation = ticketEscalationMapper.toEntity(ticketEscalationDTO);
        ticketEscalation = ticketEscalationRepository.save(ticketEscalation);
        TicketEscalationDTO result = ticketEscalationMapper.toDto(ticketEscalation);
        ticketEscalationSearchRepository.index(ticketEscalation);
        return result;
    }

    /**
     * Update a ticketEscalation.
     *
     * @param ticketEscalationDTO the entity to save.
     * @return the persisted entity.
     */
    public TicketEscalationDTO update(TicketEscalationDTO ticketEscalationDTO) {
        log.debug("Request to update TicketEscalation : {}", ticketEscalationDTO);
        TicketEscalation ticketEscalation = ticketEscalationMapper.toEntity(ticketEscalationDTO);
        ticketEscalation = ticketEscalationRepository.save(ticketEscalation);
        TicketEscalationDTO result = ticketEscalationMapper.toDto(ticketEscalation);
        ticketEscalationSearchRepository.index(ticketEscalation);
        return result;
    }

    /**
     * Partially update a ticketEscalation.
     *
     * @param ticketEscalationDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<TicketEscalationDTO> partialUpdate(TicketEscalationDTO ticketEscalationDTO) {
        log.debug("Request to partially update TicketEscalation : {}", ticketEscalationDTO);

        return ticketEscalationRepository
            .findById(ticketEscalationDTO.getId())
            .map(existingTicketEscalation -> {
                ticketEscalationMapper.partialUpdate(existingTicketEscalation, ticketEscalationDTO);

                return existingTicketEscalation;
            })
            .map(ticketEscalationRepository::save)
            .map(savedTicketEscalation -> {
                ticketEscalationSearchRepository.save(savedTicketEscalation);

                return savedTicketEscalation;
            })
            .map(ticketEscalationMapper::toDto);
    }

    /**
     * Get all the ticketEscalations.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<TicketEscalationDTO> findAll(Pageable pageable) {
        log.debug("Request to get all TicketEscalations");
        return ticketEscalationRepository.findAll(pageable).map(ticketEscalationMapper::toDto);
    }

    /**
     * Get one ticketEscalation by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<TicketEscalationDTO> findOne(Long id) {
        log.debug("Request to get TicketEscalation : {}", id);
        return ticketEscalationRepository.findById(id).map(ticketEscalationMapper::toDto);
    }

    /**
     * Delete the ticketEscalation by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete TicketEscalation : {}", id);
        ticketEscalationRepository.deleteById(id);
        ticketEscalationSearchRepository.deleteById(id);
    }

    /**
     * Search for the ticketEscalation corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<TicketEscalationDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of TicketEscalations for query {}", query);
        return ticketEscalationSearchRepository.search(query, pageable).map(ticketEscalationMapper::toDto);
    }
}
