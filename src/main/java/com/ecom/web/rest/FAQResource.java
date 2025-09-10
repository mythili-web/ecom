package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.repository.FAQRepository;
import com.ecom.service.FAQService;
import com.ecom.service.dto.FAQDTO;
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
 * REST controller for managing {@link com.ecom.domain.FAQ}.
 */
@RestController
@RequestMapping("/api")
public class FAQResource {

    private final Logger log = LoggerFactory.getLogger(FAQResource.class);

    private static final String ENTITY_NAME = "fAQ";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final FAQService fAQService;

    private final FAQRepository fAQRepository;

    public FAQResource(FAQService fAQService, FAQRepository fAQRepository) {
        this.fAQService = fAQService;
        this.fAQRepository = fAQRepository;
    }

    /**
     * {@code POST  /faqs} : Create a new fAQ.
     *
     * @param fAQDTO the fAQDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new fAQDTO, or with status {@code 400 (Bad Request)} if the fAQ has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/faqs")
    public ResponseEntity<FAQDTO> createFAQ(@Valid @RequestBody FAQDTO fAQDTO) throws URISyntaxException {
        log.debug("REST request to save FAQ : {}", fAQDTO);
        if (fAQDTO.getId() != null) {
            throw new BadRequestAlertException("A new fAQ cannot already have an ID", ENTITY_NAME, "idexists");
        }
        FAQDTO result = fAQService.save(fAQDTO);
        return ResponseEntity
            .created(new URI("/api/faqs/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /faqs/:id} : Updates an existing fAQ.
     *
     * @param id the id of the fAQDTO to save.
     * @param fAQDTO the fAQDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated fAQDTO,
     * or with status {@code 400 (Bad Request)} if the fAQDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the fAQDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/faqs/{id}")
    public ResponseEntity<FAQDTO> updateFAQ(@PathVariable(value = "id", required = false) final Long id, @Valid @RequestBody FAQDTO fAQDTO)
        throws URISyntaxException {
        log.debug("REST request to update FAQ : {}, {}", id, fAQDTO);
        if (fAQDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, fAQDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!fAQRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        FAQDTO result = fAQService.update(fAQDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, fAQDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /faqs/:id} : Partial updates given fields of an existing fAQ, field will ignore if it is null
     *
     * @param id the id of the fAQDTO to save.
     * @param fAQDTO the fAQDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated fAQDTO,
     * or with status {@code 400 (Bad Request)} if the fAQDTO is not valid,
     * or with status {@code 404 (Not Found)} if the fAQDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the fAQDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/faqs/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<FAQDTO> partialUpdateFAQ(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody FAQDTO fAQDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update FAQ partially : {}, {}", id, fAQDTO);
        if (fAQDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, fAQDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!fAQRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<FAQDTO> result = fAQService.partialUpdate(fAQDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, fAQDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /faqs} : get all the fAQS.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of fAQS in body.
     */
    @GetMapping("/faqs")
    public ResponseEntity<List<FAQDTO>> getAllFAQS(@org.springdoc.api.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of FAQS");
        Page<FAQDTO> page = fAQService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /faqs/:id} : get the "id" fAQ.
     *
     * @param id the id of the fAQDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the fAQDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/faqs/{id}")
    public ResponseEntity<FAQDTO> getFAQ(@PathVariable Long id) {
        log.debug("REST request to get FAQ : {}", id);
        Optional<FAQDTO> fAQDTO = fAQService.findOne(id);
        return ResponseUtil.wrapOrNotFound(fAQDTO);
    }

    /**
     * {@code DELETE  /faqs/:id} : delete the "id" fAQ.
     *
     * @param id the id of the fAQDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/faqs/{id}")
    public ResponseEntity<Void> deleteFAQ(@PathVariable Long id) {
        log.debug("REST request to delete FAQ : {}", id);
        fAQService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/faqs?query=:query} : search for the fAQ corresponding
     * to the query.
     *
     * @param query the query of the fAQ search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/faqs")
    public ResponseEntity<List<FAQDTO>> searchFAQS(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of FAQS for query {}", query);
        Page<FAQDTO> page = fAQService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
