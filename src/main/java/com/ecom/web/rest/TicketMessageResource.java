package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.repository.TicketMessageRepository;
import com.ecom.service.TicketMessageService;
import com.ecom.service.dto.TicketMessageDTO;
import com.ecom.web.rest.errors.BadRequestAlertException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.StreamSupport;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.ecom.domain.TicketMessage}.
 */
@RestController
@RequestMapping("/api")
public class TicketMessageResource {

    private final Logger log = LoggerFactory.getLogger(TicketMessageResource.class);

    private static final String ENTITY_NAME = "ticketMessage";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final TicketMessageService ticketMessageService;

    private final TicketMessageRepository ticketMessageRepository;

    public TicketMessageResource(TicketMessageService ticketMessageService, TicketMessageRepository ticketMessageRepository) {
        this.ticketMessageService = ticketMessageService;
        this.ticketMessageRepository = ticketMessageRepository;
    }

    /**
     * {@code POST  /ticket-messages} : Create a new ticketMessage.
     *
     * @param ticketMessageDTO the ticketMessageDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new ticketMessageDTO, or with status {@code 400 (Bad Request)} if the ticketMessage has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/ticket-messages")
    public ResponseEntity<TicketMessageDTO> createTicketMessage(@Valid @RequestBody TicketMessageDTO ticketMessageDTO)
        throws URISyntaxException {
        log.debug("REST request to save TicketMessage : {}", ticketMessageDTO);
        if (ticketMessageDTO.getId() != null) {
            throw new BadRequestAlertException("A new ticketMessage cannot already have an ID", ENTITY_NAME, "idexists");
        }
        TicketMessageDTO result = ticketMessageService.save(ticketMessageDTO);
        return ResponseEntity
            .created(new URI("/api/ticket-messages/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /ticket-messages/:id} : Updates an existing ticketMessage.
     *
     * @param id the id of the ticketMessageDTO to save.
     * @param ticketMessageDTO the ticketMessageDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated ticketMessageDTO,
     * or with status {@code 400 (Bad Request)} if the ticketMessageDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the ticketMessageDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/ticket-messages/{id}")
    public ResponseEntity<TicketMessageDTO> updateTicketMessage(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody TicketMessageDTO ticketMessageDTO
    ) throws URISyntaxException {
        log.debug("REST request to update TicketMessage : {}, {}", id, ticketMessageDTO);
        if (ticketMessageDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, ticketMessageDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!ticketMessageRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        TicketMessageDTO result = ticketMessageService.update(ticketMessageDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, ticketMessageDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /ticket-messages/:id} : Partial updates given fields of an existing ticketMessage, field will ignore if it is null
     *
     * @param id the id of the ticketMessageDTO to save.
     * @param ticketMessageDTO the ticketMessageDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated ticketMessageDTO,
     * or with status {@code 400 (Bad Request)} if the ticketMessageDTO is not valid,
     * or with status {@code 404 (Not Found)} if the ticketMessageDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the ticketMessageDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/ticket-messages/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<TicketMessageDTO> partialUpdateTicketMessage(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody TicketMessageDTO ticketMessageDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update TicketMessage partially : {}, {}", id, ticketMessageDTO);
        if (ticketMessageDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, ticketMessageDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!ticketMessageRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<TicketMessageDTO> result = ticketMessageService.partialUpdate(ticketMessageDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, ticketMessageDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /ticket-messages} : get all the ticketMessages.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of ticketMessages in body.
     */
    @GetMapping("/ticket-messages")
    public ResponseEntity<List<TicketMessageDTO>> getAllTicketMessages(@org.springdoc.api.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of TicketMessages");
        Page<TicketMessageDTO> page = ticketMessageService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /ticket-messages/:id} : get the "id" ticketMessage.
     *
     * @param id the id of the ticketMessageDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the ticketMessageDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/ticket-messages/{id}")
    public ResponseEntity<TicketMessageDTO> getTicketMessage(@PathVariable Long id) {
        log.debug("REST request to get TicketMessage : {}", id);
        Optional<TicketMessageDTO> ticketMessageDTO = ticketMessageService.findOne(id);
        return ResponseUtil.wrapOrNotFound(ticketMessageDTO);
    }

    /**
     * {@code DELETE  /ticket-messages/:id} : delete the "id" ticketMessage.
     *
     * @param id the id of the ticketMessageDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/ticket-messages/{id}")
    public ResponseEntity<Void> deleteTicketMessage(@PathVariable Long id) {
        log.debug("REST request to delete TicketMessage : {}", id);
        ticketMessageService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/ticket-messages?query=:query} : search for the ticketMessage corresponding
     * to the query.
     *
     * @param query the query of the ticketMessage search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/ticket-messages")
    public ResponseEntity<List<TicketMessageDTO>> searchTicketMessages(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of TicketMessages for query {}", query);
        Page<TicketMessageDTO> page = ticketMessageService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
