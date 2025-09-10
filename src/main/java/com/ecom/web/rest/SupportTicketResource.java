package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.repository.SupportTicketRepository;
import com.ecom.service.SupportTicketQueryService;
import com.ecom.service.SupportTicketService;
import com.ecom.service.criteria.SupportTicketCriteria;
import com.ecom.service.dto.SupportTicketDTO;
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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.ecom.domain.SupportTicket}.
 */
@RestController
@RequestMapping("/api")
public class SupportTicketResource {

    private final Logger log = LoggerFactory.getLogger(SupportTicketResource.class);

    private static final String ENTITY_NAME = "supportTicket";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final SupportTicketService supportTicketService;

    private final SupportTicketRepository supportTicketRepository;

    private final SupportTicketQueryService supportTicketQueryService;

    public SupportTicketResource(
        SupportTicketService supportTicketService,
        SupportTicketRepository supportTicketRepository,
        SupportTicketQueryService supportTicketQueryService
    ) {
        this.supportTicketService = supportTicketService;
        this.supportTicketRepository = supportTicketRepository;
        this.supportTicketQueryService = supportTicketQueryService;
    }

    /**
     * {@code POST  /support-tickets} : Create a new supportTicket.
     *
     * @param supportTicketDTO the supportTicketDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new supportTicketDTO, or with status {@code 400 (Bad Request)} if the supportTicket has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/support-tickets")
    public ResponseEntity<SupportTicketDTO> createSupportTicket(@Valid @RequestBody SupportTicketDTO supportTicketDTO)
        throws URISyntaxException {
        log.debug("REST request to save SupportTicket : {}", supportTicketDTO);
        if (supportTicketDTO.getId() != null) {
            throw new BadRequestAlertException("A new supportTicket cannot already have an ID", ENTITY_NAME, "idexists");
        }
        SupportTicketDTO result = supportTicketService.save(supportTicketDTO);
        return ResponseEntity
            .created(new URI("/api/support-tickets/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /support-tickets/:id} : Updates an existing supportTicket.
     *
     * @param id the id of the supportTicketDTO to save.
     * @param supportTicketDTO the supportTicketDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated supportTicketDTO,
     * or with status {@code 400 (Bad Request)} if the supportTicketDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the supportTicketDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/support-tickets/{id}")
    public ResponseEntity<SupportTicketDTO> updateSupportTicket(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody SupportTicketDTO supportTicketDTO
    ) throws URISyntaxException {
        log.debug("REST request to update SupportTicket : {}, {}", id, supportTicketDTO);
        if (supportTicketDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, supportTicketDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!supportTicketRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        SupportTicketDTO result = supportTicketService.update(supportTicketDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, supportTicketDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /support-tickets/:id} : Partial updates given fields of an existing supportTicket, field will ignore if it is null
     *
     * @param id the id of the supportTicketDTO to save.
     * @param supportTicketDTO the supportTicketDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated supportTicketDTO,
     * or with status {@code 400 (Bad Request)} if the supportTicketDTO is not valid,
     * or with status {@code 404 (Not Found)} if the supportTicketDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the supportTicketDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/support-tickets/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<SupportTicketDTO> partialUpdateSupportTicket(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody SupportTicketDTO supportTicketDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update SupportTicket partially : {}, {}", id, supportTicketDTO);
        if (supportTicketDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, supportTicketDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!supportTicketRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<SupportTicketDTO> result = supportTicketService.partialUpdate(supportTicketDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, supportTicketDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /support-tickets} : get all the supportTickets.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of supportTickets in body.
     */
    @GetMapping("/support-tickets")
    public ResponseEntity<List<SupportTicketDTO>> getAllSupportTickets(
        SupportTicketCriteria criteria,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get SupportTickets by criteria: {}", criteria);
        Page<SupportTicketDTO> page = supportTicketQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /support-tickets/count} : count all the supportTickets.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/support-tickets/count")
    public ResponseEntity<Long> countSupportTickets(SupportTicketCriteria criteria) {
        log.debug("REST request to count SupportTickets by criteria: {}", criteria);
        return ResponseEntity.ok().body(supportTicketQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /support-tickets/:id} : get the "id" supportTicket.
     *
     * @param id the id of the supportTicketDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the supportTicketDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/support-tickets/{id}")
    public ResponseEntity<SupportTicketDTO> getSupportTicket(@PathVariable Long id) {
        log.debug("REST request to get SupportTicket : {}", id);
        Optional<SupportTicketDTO> supportTicketDTO = supportTicketService.findOne(id);
        return ResponseUtil.wrapOrNotFound(supportTicketDTO);
    }

    /**
     * {@code DELETE  /support-tickets/:id} : delete the "id" supportTicket.
     *
     * @param id the id of the supportTicketDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/support-tickets/{id}")
    public ResponseEntity<Void> deleteSupportTicket(@PathVariable Long id) {
        log.debug("REST request to delete SupportTicket : {}", id);
        supportTicketService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/support-tickets?query=:query} : search for the supportTicket corresponding
     * to the query.
     *
     * @param query the query of the supportTicket search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/support-tickets")
    public ResponseEntity<List<SupportTicketDTO>> searchSupportTickets(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of SupportTickets for query {}", query);
        Page<SupportTicketDTO> page = supportTicketService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
