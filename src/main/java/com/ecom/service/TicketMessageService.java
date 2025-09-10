package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.TicketMessage;
import com.ecom.repository.TicketMessageRepository;
import com.ecom.repository.search.TicketMessageSearchRepository;
import com.ecom.service.dto.TicketMessageDTO;
import com.ecom.service.mapper.TicketMessageMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link TicketMessage}.
 */
@Service
@Transactional
public class TicketMessageService {

    private final Logger log = LoggerFactory.getLogger(TicketMessageService.class);

    private final TicketMessageRepository ticketMessageRepository;

    private final TicketMessageMapper ticketMessageMapper;

    private final TicketMessageSearchRepository ticketMessageSearchRepository;

    public TicketMessageService(
        TicketMessageRepository ticketMessageRepository,
        TicketMessageMapper ticketMessageMapper,
        TicketMessageSearchRepository ticketMessageSearchRepository
    ) {
        this.ticketMessageRepository = ticketMessageRepository;
        this.ticketMessageMapper = ticketMessageMapper;
        this.ticketMessageSearchRepository = ticketMessageSearchRepository;
    }

    /**
     * Save a ticketMessage.
     *
     * @param ticketMessageDTO the entity to save.
     * @return the persisted entity.
     */
    public TicketMessageDTO save(TicketMessageDTO ticketMessageDTO) {
        log.debug("Request to save TicketMessage : {}", ticketMessageDTO);
        TicketMessage ticketMessage = ticketMessageMapper.toEntity(ticketMessageDTO);
        ticketMessage = ticketMessageRepository.save(ticketMessage);
        TicketMessageDTO result = ticketMessageMapper.toDto(ticketMessage);
        ticketMessageSearchRepository.index(ticketMessage);
        return result;
    }

    /**
     * Update a ticketMessage.
     *
     * @param ticketMessageDTO the entity to save.
     * @return the persisted entity.
     */
    public TicketMessageDTO update(TicketMessageDTO ticketMessageDTO) {
        log.debug("Request to update TicketMessage : {}", ticketMessageDTO);
        TicketMessage ticketMessage = ticketMessageMapper.toEntity(ticketMessageDTO);
        ticketMessage = ticketMessageRepository.save(ticketMessage);
        TicketMessageDTO result = ticketMessageMapper.toDto(ticketMessage);
        ticketMessageSearchRepository.index(ticketMessage);
        return result;
    }

    /**
     * Partially update a ticketMessage.
     *
     * @param ticketMessageDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<TicketMessageDTO> partialUpdate(TicketMessageDTO ticketMessageDTO) {
        log.debug("Request to partially update TicketMessage : {}", ticketMessageDTO);

        return ticketMessageRepository
            .findById(ticketMessageDTO.getId())
            .map(existingTicketMessage -> {
                ticketMessageMapper.partialUpdate(existingTicketMessage, ticketMessageDTO);

                return existingTicketMessage;
            })
            .map(ticketMessageRepository::save)
            .map(savedTicketMessage -> {
                ticketMessageSearchRepository.save(savedTicketMessage);

                return savedTicketMessage;
            })
            .map(ticketMessageMapper::toDto);
    }

    /**
     * Get all the ticketMessages.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<TicketMessageDTO> findAll(Pageable pageable) {
        log.debug("Request to get all TicketMessages");
        return ticketMessageRepository.findAll(pageable).map(ticketMessageMapper::toDto);
    }

    /**
     * Get one ticketMessage by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<TicketMessageDTO> findOne(Long id) {
        log.debug("Request to get TicketMessage : {}", id);
        return ticketMessageRepository.findById(id).map(ticketMessageMapper::toDto);
    }

    /**
     * Delete the ticketMessage by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete TicketMessage : {}", id);
        ticketMessageRepository.deleteById(id);
        ticketMessageSearchRepository.deleteById(id);
    }

    /**
     * Search for the ticketMessage corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<TicketMessageDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of TicketMessages for query {}", query);
        return ticketMessageSearchRepository.search(query, pageable).map(ticketMessageMapper::toDto);
    }
}
