package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.repository.TicketEscalationRepository;
import com.ecom.service.TicketEscalationService;
import com.ecom.service.dto.TicketEscalationDTO;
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
 * REST controller for managing {@link com.ecom.domain.TicketEscalation}.
 */
@RestController
@RequestMapping("/api")
public class TicketEscalationResource {

    private final Logger log = LoggerFactory.getLogger(TicketEscalationResource.class);

    private static final String ENTITY_NAME = "ticketEscalation";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final TicketEscalationService ticketEscalationService;

    private final TicketEscalationRepository ticketEscalationRepository;

    public TicketEscalationResource(
        TicketEscalationService ticketEscalationService,
        TicketEscalationRepository ticketEscalationRepository
    ) {
        this.ticketEscalationService = ticketEscalationService;
        this.ticketEscalationRepository = ticketEscalationRepository;
    }

    /**
     * {@code POST  /ticket-escalations} : Create a new ticketEscalation.
     *
     * @param ticketEscalationDTO the ticketEscalationDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new ticketEscalationDTO, or with status {@code 400 (Bad Request)} if the ticketEscalation has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/ticket-escalations")
    public ResponseEntity<TicketEscalationDTO> createTicketEscalation(@Valid @RequestBody TicketEscalationDTO ticketEscalationDTO)
        throws URISyntaxException {
        log.debug("REST request to save TicketEscalation : {}", ticketEscalationDTO);
        if (ticketEscalationDTO.getId() != null) {
            throw new BadRequestAlertException("A new ticketEscalation cannot already have an ID", ENTITY_NAME, "idexists");
        }
        TicketEscalationDTO result = ticketEscalationService.save(ticketEscalationDTO);
        return ResponseEntity
            .created(new URI("/api/ticket-escalations/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /ticket-escalations/:id} : Updates an existing ticketEscalation.
     *
     * @param id the id of the ticketEscalationDTO to save.
     * @param ticketEscalationDTO the ticketEscalationDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated ticketEscalationDTO,
     * or with status {@code 400 (Bad Request)} if the ticketEscalationDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the ticketEscalationDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/ticket-escalations/{id}")
    public ResponseEntity<TicketEscalationDTO> updateTicketEscalation(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody TicketEscalationDTO ticketEscalationDTO
    ) throws URISyntaxException {
        log.debug("REST request to update TicketEscalation : {}, {}", id, ticketEscalationDTO);
        if (ticketEscalationDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, ticketEscalationDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!ticketEscalationRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        TicketEscalationDTO result = ticketEscalationService.update(ticketEscalationDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, ticketEscalationDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /ticket-escalations/:id} : Partial updates given fields of an existing ticketEscalation, field will ignore if it is null
     *
     * @param id the id of the ticketEscalationDTO to save.
     * @param ticketEscalationDTO the ticketEscalationDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated ticketEscalationDTO,
     * or with status {@code 400 (Bad Request)} if the ticketEscalationDTO is not valid,
     * or with status {@code 404 (Not Found)} if the ticketEscalationDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the ticketEscalationDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/ticket-escalations/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<TicketEscalationDTO> partialUpdateTicketEscalation(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody TicketEscalationDTO ticketEscalationDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update TicketEscalation partially : {}, {}", id, ticketEscalationDTO);
        if (ticketEscalationDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, ticketEscalationDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!ticketEscalationRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<TicketEscalationDTO> result = ticketEscalationService.partialUpdate(ticketEscalationDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, ticketEscalationDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /ticket-escalations} : get all the ticketEscalations.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of ticketEscalations in body.
     */
    @GetMapping("/ticket-escalations")
    public ResponseEntity<List<TicketEscalationDTO>> getAllTicketEscalations(
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get a page of TicketEscalations");
        Page<TicketEscalationDTO> page = ticketEscalationService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /ticket-escalations/:id} : get the "id" ticketEscalation.
     *
     * @param id the id of the ticketEscalationDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the ticketEscalationDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/ticket-escalations/{id}")
    public ResponseEntity<TicketEscalationDTO> getTicketEscalation(@PathVariable Long id) {
        log.debug("REST request to get TicketEscalation : {}", id);
        Optional<TicketEscalationDTO> ticketEscalationDTO = ticketEscalationService.findOne(id);
        return ResponseUtil.wrapOrNotFound(ticketEscalationDTO);
    }

    /**
     * {@code DELETE  /ticket-escalations/:id} : delete the "id" ticketEscalation.
     *
     * @param id the id of the ticketEscalationDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/ticket-escalations/{id}")
    public ResponseEntity<Void> deleteTicketEscalation(@PathVariable Long id) {
        log.debug("REST request to delete TicketEscalation : {}", id);
        ticketEscalationService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/ticket-escalations?query=:query} : search for the ticketEscalation corresponding
     * to the query.
     *
     * @param query the query of the ticketEscalation search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/ticket-escalations")
    public ResponseEntity<List<TicketEscalationDTO>> searchTicketEscalations(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of TicketEscalations for query {}", query);
        Page<TicketEscalationDTO> page = ticketEscalationService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
