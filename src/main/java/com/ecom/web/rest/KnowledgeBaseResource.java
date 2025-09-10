package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.repository.KnowledgeBaseRepository;
import com.ecom.service.KnowledgeBaseQueryService;
import com.ecom.service.KnowledgeBaseService;
import com.ecom.service.criteria.KnowledgeBaseCriteria;
import com.ecom.service.dto.KnowledgeBaseDTO;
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
 * REST controller for managing {@link com.ecom.domain.KnowledgeBase}.
 */
@RestController
@RequestMapping("/api")
public class KnowledgeBaseResource {

    private final Logger log = LoggerFactory.getLogger(KnowledgeBaseResource.class);

    private static final String ENTITY_NAME = "knowledgeBase";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final KnowledgeBaseService knowledgeBaseService;

    private final KnowledgeBaseRepository knowledgeBaseRepository;

    private final KnowledgeBaseQueryService knowledgeBaseQueryService;

    public KnowledgeBaseResource(
        KnowledgeBaseService knowledgeBaseService,
        KnowledgeBaseRepository knowledgeBaseRepository,
        KnowledgeBaseQueryService knowledgeBaseQueryService
    ) {
        this.knowledgeBaseService = knowledgeBaseService;
        this.knowledgeBaseRepository = knowledgeBaseRepository;
        this.knowledgeBaseQueryService = knowledgeBaseQueryService;
    }

    /**
     * {@code POST  /knowledge-bases} : Create a new knowledgeBase.
     *
     * @param knowledgeBaseDTO the knowledgeBaseDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new knowledgeBaseDTO, or with status {@code 400 (Bad Request)} if the knowledgeBase has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/knowledge-bases")
    public ResponseEntity<KnowledgeBaseDTO> createKnowledgeBase(@Valid @RequestBody KnowledgeBaseDTO knowledgeBaseDTO)
        throws URISyntaxException {
        log.debug("REST request to save KnowledgeBase : {}", knowledgeBaseDTO);
        if (knowledgeBaseDTO.getId() != null) {
            throw new BadRequestAlertException("A new knowledgeBase cannot already have an ID", ENTITY_NAME, "idexists");
        }
        KnowledgeBaseDTO result = knowledgeBaseService.save(knowledgeBaseDTO);
        return ResponseEntity
            .created(new URI("/api/knowledge-bases/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /knowledge-bases/:id} : Updates an existing knowledgeBase.
     *
     * @param id the id of the knowledgeBaseDTO to save.
     * @param knowledgeBaseDTO the knowledgeBaseDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated knowledgeBaseDTO,
     * or with status {@code 400 (Bad Request)} if the knowledgeBaseDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the knowledgeBaseDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/knowledge-bases/{id}")
    public ResponseEntity<KnowledgeBaseDTO> updateKnowledgeBase(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody KnowledgeBaseDTO knowledgeBaseDTO
    ) throws URISyntaxException {
        log.debug("REST request to update KnowledgeBase : {}, {}", id, knowledgeBaseDTO);
        if (knowledgeBaseDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, knowledgeBaseDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!knowledgeBaseRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        KnowledgeBaseDTO result = knowledgeBaseService.update(knowledgeBaseDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, knowledgeBaseDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /knowledge-bases/:id} : Partial updates given fields of an existing knowledgeBase, field will ignore if it is null
     *
     * @param id the id of the knowledgeBaseDTO to save.
     * @param knowledgeBaseDTO the knowledgeBaseDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated knowledgeBaseDTO,
     * or with status {@code 400 (Bad Request)} if the knowledgeBaseDTO is not valid,
     * or with status {@code 404 (Not Found)} if the knowledgeBaseDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the knowledgeBaseDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/knowledge-bases/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<KnowledgeBaseDTO> partialUpdateKnowledgeBase(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody KnowledgeBaseDTO knowledgeBaseDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update KnowledgeBase partially : {}, {}", id, knowledgeBaseDTO);
        if (knowledgeBaseDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, knowledgeBaseDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!knowledgeBaseRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<KnowledgeBaseDTO> result = knowledgeBaseService.partialUpdate(knowledgeBaseDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, knowledgeBaseDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /knowledge-bases} : get all the knowledgeBases.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of knowledgeBases in body.
     */
    @GetMapping("/knowledge-bases")
    public ResponseEntity<List<KnowledgeBaseDTO>> getAllKnowledgeBases(
        KnowledgeBaseCriteria criteria,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get KnowledgeBases by criteria: {}", criteria);
        Page<KnowledgeBaseDTO> page = knowledgeBaseQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /knowledge-bases/count} : count all the knowledgeBases.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/knowledge-bases/count")
    public ResponseEntity<Long> countKnowledgeBases(KnowledgeBaseCriteria criteria) {
        log.debug("REST request to count KnowledgeBases by criteria: {}", criteria);
        return ResponseEntity.ok().body(knowledgeBaseQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /knowledge-bases/:id} : get the "id" knowledgeBase.
     *
     * @param id the id of the knowledgeBaseDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the knowledgeBaseDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/knowledge-bases/{id}")
    public ResponseEntity<KnowledgeBaseDTO> getKnowledgeBase(@PathVariable Long id) {
        log.debug("REST request to get KnowledgeBase : {}", id);
        Optional<KnowledgeBaseDTO> knowledgeBaseDTO = knowledgeBaseService.findOne(id);
        return ResponseUtil.wrapOrNotFound(knowledgeBaseDTO);
    }

    /**
     * {@code DELETE  /knowledge-bases/:id} : delete the "id" knowledgeBase.
     *
     * @param id the id of the knowledgeBaseDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/knowledge-bases/{id}")
    public ResponseEntity<Void> deleteKnowledgeBase(@PathVariable Long id) {
        log.debug("REST request to delete KnowledgeBase : {}", id);
        knowledgeBaseService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/knowledge-bases?query=:query} : search for the knowledgeBase corresponding
     * to the query.
     *
     * @param query the query of the knowledgeBase search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/knowledge-bases")
    public ResponseEntity<List<KnowledgeBaseDTO>> searchKnowledgeBases(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of KnowledgeBases for query {}", query);
        Page<KnowledgeBaseDTO> page = knowledgeBaseService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
