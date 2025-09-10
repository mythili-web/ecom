package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.SupportTicket;
import com.ecom.repository.SupportTicketRepository;
import com.ecom.repository.search.SupportTicketSearchRepository;
import com.ecom.service.dto.SupportTicketDTO;
import com.ecom.service.mapper.SupportTicketMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link SupportTicket}.
 */
@Service
@Transactional
public class SupportTicketService {

    private final Logger log = LoggerFactory.getLogger(SupportTicketService.class);

    private final SupportTicketRepository supportTicketRepository;

    private final SupportTicketMapper supportTicketMapper;

    private final SupportTicketSearchRepository supportTicketSearchRepository;

    public SupportTicketService(
        SupportTicketRepository supportTicketRepository,
        SupportTicketMapper supportTicketMapper,
        SupportTicketSearchRepository supportTicketSearchRepository
    ) {
        this.supportTicketRepository = supportTicketRepository;
        this.supportTicketMapper = supportTicketMapper;
        this.supportTicketSearchRepository = supportTicketSearchRepository;
    }

    /**
     * Save a supportTicket.
     *
     * @param supportTicketDTO the entity to save.
     * @return the persisted entity.
     */
    public SupportTicketDTO save(SupportTicketDTO supportTicketDTO) {
        log.debug("Request to save SupportTicket : {}", supportTicketDTO);
        SupportTicket supportTicket = supportTicketMapper.toEntity(supportTicketDTO);
        supportTicket = supportTicketRepository.save(supportTicket);
        SupportTicketDTO result = supportTicketMapper.toDto(supportTicket);
        supportTicketSearchRepository.index(supportTicket);
        return result;
    }

    /**
     * Update a supportTicket.
     *
     * @param supportTicketDTO the entity to save.
     * @return the persisted entity.
     */
    public SupportTicketDTO update(SupportTicketDTO supportTicketDTO) {
        log.debug("Request to update SupportTicket : {}", supportTicketDTO);
        SupportTicket supportTicket = supportTicketMapper.toEntity(supportTicketDTO);
        supportTicket = supportTicketRepository.save(supportTicket);
        SupportTicketDTO result = supportTicketMapper.toDto(supportTicket);
        supportTicketSearchRepository.index(supportTicket);
        return result;
    }

    /**
     * Partially update a supportTicket.
     *
     * @param supportTicketDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<SupportTicketDTO> partialUpdate(SupportTicketDTO supportTicketDTO) {
        log.debug("Request to partially update SupportTicket : {}", supportTicketDTO);

        return supportTicketRepository
            .findById(supportTicketDTO.getId())
            .map(existingSupportTicket -> {
                supportTicketMapper.partialUpdate(existingSupportTicket, supportTicketDTO);

                return existingSupportTicket;
            })
            .map(supportTicketRepository::save)
            .map(savedSupportTicket -> {
                supportTicketSearchRepository.save(savedSupportTicket);

                return savedSupportTicket;
            })
            .map(supportTicketMapper::toDto);
    }

    /**
     * Get all the supportTickets.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<SupportTicketDTO> findAll(Pageable pageable) {
        log.debug("Request to get all SupportTickets");
        return supportTicketRepository.findAll(pageable).map(supportTicketMapper::toDto);
    }

    /**
     * Get one supportTicket by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<SupportTicketDTO> findOne(Long id) {
        log.debug("Request to get SupportTicket : {}", id);
        return supportTicketRepository.findById(id).map(supportTicketMapper::toDto);
    }

    /**
     * Delete the supportTicket by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete SupportTicket : {}", id);
        supportTicketRepository.deleteById(id);
        supportTicketSearchRepository.deleteById(id);
    }

    /**
     * Search for the supportTicket corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<SupportTicketDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of SupportTickets for query {}", query);
        return supportTicketSearchRepository.search(query, pageable).map(supportTicketMapper::toDto);
    }
}
