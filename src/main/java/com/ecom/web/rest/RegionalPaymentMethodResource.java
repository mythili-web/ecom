package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.repository.RegionalPaymentMethodRepository;
import com.ecom.service.RegionalPaymentMethodService;
import com.ecom.service.dto.RegionalPaymentMethodDTO;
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
 * REST controller for managing {@link com.ecom.domain.RegionalPaymentMethod}.
 */
@RestController
@RequestMapping("/api")
public class RegionalPaymentMethodResource {

    private final Logger log = LoggerFactory.getLogger(RegionalPaymentMethodResource.class);

    private static final String ENTITY_NAME = "regionalPaymentMethod";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final RegionalPaymentMethodService regionalPaymentMethodService;

    private final RegionalPaymentMethodRepository regionalPaymentMethodRepository;

    public RegionalPaymentMethodResource(
        RegionalPaymentMethodService regionalPaymentMethodService,
        RegionalPaymentMethodRepository regionalPaymentMethodRepository
    ) {
        this.regionalPaymentMethodService = regionalPaymentMethodService;
        this.regionalPaymentMethodRepository = regionalPaymentMethodRepository;
    }

    /**
     * {@code POST  /regional-payment-methods} : Create a new regionalPaymentMethod.
     *
     * @param regionalPaymentMethodDTO the regionalPaymentMethodDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new regionalPaymentMethodDTO, or with status {@code 400 (Bad Request)} if the regionalPaymentMethod has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/regional-payment-methods")
    public ResponseEntity<RegionalPaymentMethodDTO> createRegionalPaymentMethod(
        @Valid @RequestBody RegionalPaymentMethodDTO regionalPaymentMethodDTO
    ) throws URISyntaxException {
        log.debug("REST request to save RegionalPaymentMethod : {}", regionalPaymentMethodDTO);
        if (regionalPaymentMethodDTO.getId() != null) {
            throw new BadRequestAlertException("A new regionalPaymentMethod cannot already have an ID", ENTITY_NAME, "idexists");
        }
        RegionalPaymentMethodDTO result = regionalPaymentMethodService.save(regionalPaymentMethodDTO);
        return ResponseEntity
            .created(new URI("/api/regional-payment-methods/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /regional-payment-methods/:id} : Updates an existing regionalPaymentMethod.
     *
     * @param id the id of the regionalPaymentMethodDTO to save.
     * @param regionalPaymentMethodDTO the regionalPaymentMethodDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated regionalPaymentMethodDTO,
     * or with status {@code 400 (Bad Request)} if the regionalPaymentMethodDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the regionalPaymentMethodDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/regional-payment-methods/{id}")
    public ResponseEntity<RegionalPaymentMethodDTO> updateRegionalPaymentMethod(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody RegionalPaymentMethodDTO regionalPaymentMethodDTO
    ) throws URISyntaxException {
        log.debug("REST request to update RegionalPaymentMethod : {}, {}", id, regionalPaymentMethodDTO);
        if (regionalPaymentMethodDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, regionalPaymentMethodDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!regionalPaymentMethodRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        RegionalPaymentMethodDTO result = regionalPaymentMethodService.update(regionalPaymentMethodDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, regionalPaymentMethodDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /regional-payment-methods/:id} : Partial updates given fields of an existing regionalPaymentMethod, field will ignore if it is null
     *
     * @param id the id of the regionalPaymentMethodDTO to save.
     * @param regionalPaymentMethodDTO the regionalPaymentMethodDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated regionalPaymentMethodDTO,
     * or with status {@code 400 (Bad Request)} if the regionalPaymentMethodDTO is not valid,
     * or with status {@code 404 (Not Found)} if the regionalPaymentMethodDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the regionalPaymentMethodDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/regional-payment-methods/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<RegionalPaymentMethodDTO> partialUpdateRegionalPaymentMethod(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody RegionalPaymentMethodDTO regionalPaymentMethodDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update RegionalPaymentMethod partially : {}, {}", id, regionalPaymentMethodDTO);
        if (regionalPaymentMethodDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, regionalPaymentMethodDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!regionalPaymentMethodRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<RegionalPaymentMethodDTO> result = regionalPaymentMethodService.partialUpdate(regionalPaymentMethodDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, regionalPaymentMethodDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /regional-payment-methods} : get all the regionalPaymentMethods.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of regionalPaymentMethods in body.
     */
    @GetMapping("/regional-payment-methods")
    public ResponseEntity<List<RegionalPaymentMethodDTO>> getAllRegionalPaymentMethods(
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get a page of RegionalPaymentMethods");
        Page<RegionalPaymentMethodDTO> page = regionalPaymentMethodService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /regional-payment-methods/:id} : get the "id" regionalPaymentMethod.
     *
     * @param id the id of the regionalPaymentMethodDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the regionalPaymentMethodDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/regional-payment-methods/{id}")
    public ResponseEntity<RegionalPaymentMethodDTO> getRegionalPaymentMethod(@PathVariable Long id) {
        log.debug("REST request to get RegionalPaymentMethod : {}", id);
        Optional<RegionalPaymentMethodDTO> regionalPaymentMethodDTO = regionalPaymentMethodService.findOne(id);
        return ResponseUtil.wrapOrNotFound(regionalPaymentMethodDTO);
    }

    /**
     * {@code DELETE  /regional-payment-methods/:id} : delete the "id" regionalPaymentMethod.
     *
     * @param id the id of the regionalPaymentMethodDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/regional-payment-methods/{id}")
    public ResponseEntity<Void> deleteRegionalPaymentMethod(@PathVariable Long id) {
        log.debug("REST request to delete RegionalPaymentMethod : {}", id);
        regionalPaymentMethodService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/regional-payment-methods?query=:query} : search for the regionalPaymentMethod corresponding
     * to the query.
     *
     * @param query the query of the regionalPaymentMethod search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/regional-payment-methods")
    public ResponseEntity<List<RegionalPaymentMethodDTO>> searchRegionalPaymentMethods(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of RegionalPaymentMethods for query {}", query);
        Page<RegionalPaymentMethodDTO> page = regionalPaymentMethodService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
