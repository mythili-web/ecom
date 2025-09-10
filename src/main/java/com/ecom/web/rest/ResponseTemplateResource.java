package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.repository.ResponseTemplateRepository;
import com.ecom.service.ResponseTemplateService;
import com.ecom.service.dto.ResponseTemplateDTO;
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
 * REST controller for managing {@link com.ecom.domain.ResponseTemplate}.
 */
@RestController
@RequestMapping("/api")
public class ResponseTemplateResource {

    private final Logger log = LoggerFactory.getLogger(ResponseTemplateResource.class);

    private static final String ENTITY_NAME = "responseTemplate";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final ResponseTemplateService responseTemplateService;

    private final ResponseTemplateRepository responseTemplateRepository;

    public ResponseTemplateResource(
        ResponseTemplateService responseTemplateService,
        ResponseTemplateRepository responseTemplateRepository
    ) {
        this.responseTemplateService = responseTemplateService;
        this.responseTemplateRepository = responseTemplateRepository;
    }

    /**
     * {@code POST  /response-templates} : Create a new responseTemplate.
     *
     * @param responseTemplateDTO the responseTemplateDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new responseTemplateDTO, or with status {@code 400 (Bad Request)} if the responseTemplate has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/response-templates")
    public ResponseEntity<ResponseTemplateDTO> createResponseTemplate(@Valid @RequestBody ResponseTemplateDTO responseTemplateDTO)
        throws URISyntaxException {
        log.debug("REST request to save ResponseTemplate : {}", responseTemplateDTO);
        if (responseTemplateDTO.getId() != null) {
            throw new BadRequestAlertException("A new responseTemplate cannot already have an ID", ENTITY_NAME, "idexists");
        }
        ResponseTemplateDTO result = responseTemplateService.save(responseTemplateDTO);
        return ResponseEntity
            .created(new URI("/api/response-templates/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /response-templates/:id} : Updates an existing responseTemplate.
     *
     * @param id the id of the responseTemplateDTO to save.
     * @param responseTemplateDTO the responseTemplateDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated responseTemplateDTO,
     * or with status {@code 400 (Bad Request)} if the responseTemplateDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the responseTemplateDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/response-templates/{id}")
    public ResponseEntity<ResponseTemplateDTO> updateResponseTemplate(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ResponseTemplateDTO responseTemplateDTO
    ) throws URISyntaxException {
        log.debug("REST request to update ResponseTemplate : {}, {}", id, responseTemplateDTO);
        if (responseTemplateDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, responseTemplateDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!responseTemplateRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        ResponseTemplateDTO result = responseTemplateService.update(responseTemplateDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, responseTemplateDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /response-templates/:id} : Partial updates given fields of an existing responseTemplate, field will ignore if it is null
     *
     * @param id the id of the responseTemplateDTO to save.
     * @param responseTemplateDTO the responseTemplateDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated responseTemplateDTO,
     * or with status {@code 400 (Bad Request)} if the responseTemplateDTO is not valid,
     * or with status {@code 404 (Not Found)} if the responseTemplateDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the responseTemplateDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/response-templates/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ResponseTemplateDTO> partialUpdateResponseTemplate(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ResponseTemplateDTO responseTemplateDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update ResponseTemplate partially : {}, {}", id, responseTemplateDTO);
        if (responseTemplateDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, responseTemplateDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!responseTemplateRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ResponseTemplateDTO> result = responseTemplateService.partialUpdate(responseTemplateDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, responseTemplateDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /response-templates} : get all the responseTemplates.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of responseTemplates in body.
     */
    @GetMapping("/response-templates")
    public ResponseEntity<List<ResponseTemplateDTO>> getAllResponseTemplates(
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get a page of ResponseTemplates");
        Page<ResponseTemplateDTO> page = responseTemplateService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /response-templates/:id} : get the "id" responseTemplate.
     *
     * @param id the id of the responseTemplateDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the responseTemplateDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/response-templates/{id}")
    public ResponseEntity<ResponseTemplateDTO> getResponseTemplate(@PathVariable Long id) {
        log.debug("REST request to get ResponseTemplate : {}", id);
        Optional<ResponseTemplateDTO> responseTemplateDTO = responseTemplateService.findOne(id);
        return ResponseUtil.wrapOrNotFound(responseTemplateDTO);
    }

    /**
     * {@code DELETE  /response-templates/:id} : delete the "id" responseTemplate.
     *
     * @param id the id of the responseTemplateDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/response-templates/{id}")
    public ResponseEntity<Void> deleteResponseTemplate(@PathVariable Long id) {
        log.debug("REST request to delete ResponseTemplate : {}", id);
        responseTemplateService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/response-templates?query=:query} : search for the responseTemplate corresponding
     * to the query.
     *
     * @param query the query of the responseTemplate search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/response-templates")
    public ResponseEntity<List<ResponseTemplateDTO>> searchResponseTemplates(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of ResponseTemplates for query {}", query);
        Page<ResponseTemplateDTO> page = responseTemplateService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
