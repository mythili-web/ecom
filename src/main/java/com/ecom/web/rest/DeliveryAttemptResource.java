package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.repository.DeliveryAttemptRepository;
import com.ecom.service.DeliveryAttemptService;
import com.ecom.service.dto.DeliveryAttemptDTO;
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
 * REST controller for managing {@link com.ecom.domain.DeliveryAttempt}.
 */
@RestController
@RequestMapping("/api")
public class DeliveryAttemptResource {

    private final Logger log = LoggerFactory.getLogger(DeliveryAttemptResource.class);

    private static final String ENTITY_NAME = "deliveryAttempt";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final DeliveryAttemptService deliveryAttemptService;

    private final DeliveryAttemptRepository deliveryAttemptRepository;

    public DeliveryAttemptResource(DeliveryAttemptService deliveryAttemptService, DeliveryAttemptRepository deliveryAttemptRepository) {
        this.deliveryAttemptService = deliveryAttemptService;
        this.deliveryAttemptRepository = deliveryAttemptRepository;
    }

    /**
     * {@code POST  /delivery-attempts} : Create a new deliveryAttempt.
     *
     * @param deliveryAttemptDTO the deliveryAttemptDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new deliveryAttemptDTO, or with status {@code 400 (Bad Request)} if the deliveryAttempt has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/delivery-attempts")
    public ResponseEntity<DeliveryAttemptDTO> createDeliveryAttempt(@Valid @RequestBody DeliveryAttemptDTO deliveryAttemptDTO)
        throws URISyntaxException {
        log.debug("REST request to save DeliveryAttempt : {}", deliveryAttemptDTO);
        if (deliveryAttemptDTO.getId() != null) {
            throw new BadRequestAlertException("A new deliveryAttempt cannot already have an ID", ENTITY_NAME, "idexists");
        }
        DeliveryAttemptDTO result = deliveryAttemptService.save(deliveryAttemptDTO);
        return ResponseEntity
            .created(new URI("/api/delivery-attempts/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /delivery-attempts/:id} : Updates an existing deliveryAttempt.
     *
     * @param id the id of the deliveryAttemptDTO to save.
     * @param deliveryAttemptDTO the deliveryAttemptDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated deliveryAttemptDTO,
     * or with status {@code 400 (Bad Request)} if the deliveryAttemptDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the deliveryAttemptDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/delivery-attempts/{id}")
    public ResponseEntity<DeliveryAttemptDTO> updateDeliveryAttempt(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody DeliveryAttemptDTO deliveryAttemptDTO
    ) throws URISyntaxException {
        log.debug("REST request to update DeliveryAttempt : {}, {}", id, deliveryAttemptDTO);
        if (deliveryAttemptDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, deliveryAttemptDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!deliveryAttemptRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        DeliveryAttemptDTO result = deliveryAttemptService.update(deliveryAttemptDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, deliveryAttemptDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /delivery-attempts/:id} : Partial updates given fields of an existing deliveryAttempt, field will ignore if it is null
     *
     * @param id the id of the deliveryAttemptDTO to save.
     * @param deliveryAttemptDTO the deliveryAttemptDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated deliveryAttemptDTO,
     * or with status {@code 400 (Bad Request)} if the deliveryAttemptDTO is not valid,
     * or with status {@code 404 (Not Found)} if the deliveryAttemptDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the deliveryAttemptDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/delivery-attempts/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<DeliveryAttemptDTO> partialUpdateDeliveryAttempt(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody DeliveryAttemptDTO deliveryAttemptDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update DeliveryAttempt partially : {}, {}", id, deliveryAttemptDTO);
        if (deliveryAttemptDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, deliveryAttemptDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!deliveryAttemptRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<DeliveryAttemptDTO> result = deliveryAttemptService.partialUpdate(deliveryAttemptDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, deliveryAttemptDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /delivery-attempts} : get all the deliveryAttempts.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of deliveryAttempts in body.
     */
    @GetMapping("/delivery-attempts")
    public ResponseEntity<List<DeliveryAttemptDTO>> getAllDeliveryAttempts(
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get a page of DeliveryAttempts");
        Page<DeliveryAttemptDTO> page = deliveryAttemptService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /delivery-attempts/:id} : get the "id" deliveryAttempt.
     *
     * @param id the id of the deliveryAttemptDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the deliveryAttemptDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/delivery-attempts/{id}")
    public ResponseEntity<DeliveryAttemptDTO> getDeliveryAttempt(@PathVariable Long id) {
        log.debug("REST request to get DeliveryAttempt : {}", id);
        Optional<DeliveryAttemptDTO> deliveryAttemptDTO = deliveryAttemptService.findOne(id);
        return ResponseUtil.wrapOrNotFound(deliveryAttemptDTO);
    }

    /**
     * {@code DELETE  /delivery-attempts/:id} : delete the "id" deliveryAttempt.
     *
     * @param id the id of the deliveryAttemptDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/delivery-attempts/{id}")
    public ResponseEntity<Void> deleteDeliveryAttempt(@PathVariable Long id) {
        log.debug("REST request to delete DeliveryAttempt : {}", id);
        deliveryAttemptService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/delivery-attempts?query=:query} : search for the deliveryAttempt corresponding
     * to the query.
     *
     * @param query the query of the deliveryAttempt search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/delivery-attempts")
    public ResponseEntity<List<DeliveryAttemptDTO>> searchDeliveryAttempts(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of DeliveryAttempts for query {}", query);
        Page<DeliveryAttemptDTO> page = deliveryAttemptService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
