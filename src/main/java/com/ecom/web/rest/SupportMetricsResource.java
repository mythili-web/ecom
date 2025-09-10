package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.repository.SupportMetricsRepository;
import com.ecom.service.SupportMetricsService;
import com.ecom.service.dto.SupportMetricsDTO;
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
 * REST controller for managing {@link com.ecom.domain.SupportMetrics}.
 */
@RestController
@RequestMapping("/api")
public class SupportMetricsResource {

    private final Logger log = LoggerFactory.getLogger(SupportMetricsResource.class);

    private static final String ENTITY_NAME = "supportMetrics";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final SupportMetricsService supportMetricsService;

    private final SupportMetricsRepository supportMetricsRepository;

    public SupportMetricsResource(SupportMetricsService supportMetricsService, SupportMetricsRepository supportMetricsRepository) {
        this.supportMetricsService = supportMetricsService;
        this.supportMetricsRepository = supportMetricsRepository;
    }

    /**
     * {@code POST  /support-metrics} : Create a new supportMetrics.
     *
     * @param supportMetricsDTO the supportMetricsDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new supportMetricsDTO, or with status {@code 400 (Bad Request)} if the supportMetrics has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/support-metrics")
    public ResponseEntity<SupportMetricsDTO> createSupportMetrics(@Valid @RequestBody SupportMetricsDTO supportMetricsDTO)
        throws URISyntaxException {
        log.debug("REST request to save SupportMetrics : {}", supportMetricsDTO);
        if (supportMetricsDTO.getId() != null) {
            throw new BadRequestAlertException("A new supportMetrics cannot already have an ID", ENTITY_NAME, "idexists");
        }
        SupportMetricsDTO result = supportMetricsService.save(supportMetricsDTO);
        return ResponseEntity
            .created(new URI("/api/support-metrics/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /support-metrics/:id} : Updates an existing supportMetrics.
     *
     * @param id the id of the supportMetricsDTO to save.
     * @param supportMetricsDTO the supportMetricsDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated supportMetricsDTO,
     * or with status {@code 400 (Bad Request)} if the supportMetricsDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the supportMetricsDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/support-metrics/{id}")
    public ResponseEntity<SupportMetricsDTO> updateSupportMetrics(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody SupportMetricsDTO supportMetricsDTO
    ) throws URISyntaxException {
        log.debug("REST request to update SupportMetrics : {}, {}", id, supportMetricsDTO);
        if (supportMetricsDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, supportMetricsDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!supportMetricsRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        SupportMetricsDTO result = supportMetricsService.update(supportMetricsDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, supportMetricsDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /support-metrics/:id} : Partial updates given fields of an existing supportMetrics, field will ignore if it is null
     *
     * @param id the id of the supportMetricsDTO to save.
     * @param supportMetricsDTO the supportMetricsDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated supportMetricsDTO,
     * or with status {@code 400 (Bad Request)} if the supportMetricsDTO is not valid,
     * or with status {@code 404 (Not Found)} if the supportMetricsDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the supportMetricsDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/support-metrics/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<SupportMetricsDTO> partialUpdateSupportMetrics(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody SupportMetricsDTO supportMetricsDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update SupportMetrics partially : {}, {}", id, supportMetricsDTO);
        if (supportMetricsDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, supportMetricsDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!supportMetricsRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<SupportMetricsDTO> result = supportMetricsService.partialUpdate(supportMetricsDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, supportMetricsDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /support-metrics} : get all the supportMetrics.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of supportMetrics in body.
     */
    @GetMapping("/support-metrics")
    public ResponseEntity<List<SupportMetricsDTO>> getAllSupportMetrics(@org.springdoc.api.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of SupportMetrics");
        Page<SupportMetricsDTO> page = supportMetricsService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /support-metrics/:id} : get the "id" supportMetrics.
     *
     * @param id the id of the supportMetricsDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the supportMetricsDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/support-metrics/{id}")
    public ResponseEntity<SupportMetricsDTO> getSupportMetrics(@PathVariable Long id) {
        log.debug("REST request to get SupportMetrics : {}", id);
        Optional<SupportMetricsDTO> supportMetricsDTO = supportMetricsService.findOne(id);
        return ResponseUtil.wrapOrNotFound(supportMetricsDTO);
    }

    /**
     * {@code DELETE  /support-metrics/:id} : delete the "id" supportMetrics.
     *
     * @param id the id of the supportMetricsDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/support-metrics/{id}")
    public ResponseEntity<Void> deleteSupportMetrics(@PathVariable Long id) {
        log.debug("REST request to delete SupportMetrics : {}", id);
        supportMetricsService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/support-metrics?query=:query} : search for the supportMetrics corresponding
     * to the query.
     *
     * @param query the query of the supportMetrics search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/support-metrics")
    public ResponseEntity<List<SupportMetricsDTO>> searchSupportMetrics(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of SupportMetrics for query {}", query);
        Page<SupportMetricsDTO> page = supportMetricsService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
