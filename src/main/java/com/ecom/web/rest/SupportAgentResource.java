package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.repository.SupportAgentRepository;
import com.ecom.service.SupportAgentQueryService;
import com.ecom.service.SupportAgentService;
import com.ecom.service.criteria.SupportAgentCriteria;
import com.ecom.service.dto.SupportAgentDTO;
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
 * REST controller for managing {@link com.ecom.domain.SupportAgent}.
 */
@RestController
@RequestMapping("/api")
public class SupportAgentResource {

    private final Logger log = LoggerFactory.getLogger(SupportAgentResource.class);

    private static final String ENTITY_NAME = "supportAgent";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final SupportAgentService supportAgentService;

    private final SupportAgentRepository supportAgentRepository;

    private final SupportAgentQueryService supportAgentQueryService;

    public SupportAgentResource(
        SupportAgentService supportAgentService,
        SupportAgentRepository supportAgentRepository,
        SupportAgentQueryService supportAgentQueryService
    ) {
        this.supportAgentService = supportAgentService;
        this.supportAgentRepository = supportAgentRepository;
        this.supportAgentQueryService = supportAgentQueryService;
    }

    /**
     * {@code POST  /support-agents} : Create a new supportAgent.
     *
     * @param supportAgentDTO the supportAgentDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new supportAgentDTO, or with status {@code 400 (Bad Request)} if the supportAgent has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/support-agents")
    public ResponseEntity<SupportAgentDTO> createSupportAgent(@Valid @RequestBody SupportAgentDTO supportAgentDTO)
        throws URISyntaxException {
        log.debug("REST request to save SupportAgent : {}", supportAgentDTO);
        if (supportAgentDTO.getId() != null) {
            throw new BadRequestAlertException("A new supportAgent cannot already have an ID", ENTITY_NAME, "idexists");
        }
        SupportAgentDTO result = supportAgentService.save(supportAgentDTO);
        return ResponseEntity
            .created(new URI("/api/support-agents/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /support-agents/:id} : Updates an existing supportAgent.
     *
     * @param id the id of the supportAgentDTO to save.
     * @param supportAgentDTO the supportAgentDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated supportAgentDTO,
     * or with status {@code 400 (Bad Request)} if the supportAgentDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the supportAgentDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/support-agents/{id}")
    public ResponseEntity<SupportAgentDTO> updateSupportAgent(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody SupportAgentDTO supportAgentDTO
    ) throws URISyntaxException {
        log.debug("REST request to update SupportAgent : {}, {}", id, supportAgentDTO);
        if (supportAgentDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, supportAgentDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!supportAgentRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        SupportAgentDTO result = supportAgentService.update(supportAgentDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, supportAgentDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /support-agents/:id} : Partial updates given fields of an existing supportAgent, field will ignore if it is null
     *
     * @param id the id of the supportAgentDTO to save.
     * @param supportAgentDTO the supportAgentDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated supportAgentDTO,
     * or with status {@code 400 (Bad Request)} if the supportAgentDTO is not valid,
     * or with status {@code 404 (Not Found)} if the supportAgentDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the supportAgentDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/support-agents/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<SupportAgentDTO> partialUpdateSupportAgent(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody SupportAgentDTO supportAgentDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update SupportAgent partially : {}, {}", id, supportAgentDTO);
        if (supportAgentDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, supportAgentDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!supportAgentRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<SupportAgentDTO> result = supportAgentService.partialUpdate(supportAgentDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, supportAgentDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /support-agents} : get all the supportAgents.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of supportAgents in body.
     */
    @GetMapping("/support-agents")
    public ResponseEntity<List<SupportAgentDTO>> getAllSupportAgents(
        SupportAgentCriteria criteria,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get SupportAgents by criteria: {}", criteria);
        Page<SupportAgentDTO> page = supportAgentQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /support-agents/count} : count all the supportAgents.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/support-agents/count")
    public ResponseEntity<Long> countSupportAgents(SupportAgentCriteria criteria) {
        log.debug("REST request to count SupportAgents by criteria: {}", criteria);
        return ResponseEntity.ok().body(supportAgentQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /support-agents/:id} : get the "id" supportAgent.
     *
     * @param id the id of the supportAgentDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the supportAgentDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/support-agents/{id}")
    public ResponseEntity<SupportAgentDTO> getSupportAgent(@PathVariable Long id) {
        log.debug("REST request to get SupportAgent : {}", id);
        Optional<SupportAgentDTO> supportAgentDTO = supportAgentService.findOne(id);
        return ResponseUtil.wrapOrNotFound(supportAgentDTO);
    }

    /**
     * {@code DELETE  /support-agents/:id} : delete the "id" supportAgent.
     *
     * @param id the id of the supportAgentDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/support-agents/{id}")
    public ResponseEntity<Void> deleteSupportAgent(@PathVariable Long id) {
        log.debug("REST request to delete SupportAgent : {}", id);
        supportAgentService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/support-agents?query=:query} : search for the supportAgent corresponding
     * to the query.
     *
     * @param query the query of the supportAgent search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/support-agents")
    public ResponseEntity<List<SupportAgentDTO>> searchSupportAgents(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of SupportAgents for query {}", query);
        Page<SupportAgentDTO> page = supportAgentService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
