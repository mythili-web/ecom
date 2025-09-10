package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.repository.ShipmentTrackingRepository;
import com.ecom.service.ShipmentTrackingService;
import com.ecom.service.dto.ShipmentTrackingDTO;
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
 * REST controller for managing {@link com.ecom.domain.ShipmentTracking}.
 */
@RestController
@RequestMapping("/api")
public class ShipmentTrackingResource {

    private final Logger log = LoggerFactory.getLogger(ShipmentTrackingResource.class);

    private static final String ENTITY_NAME = "shipmentTracking";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final ShipmentTrackingService shipmentTrackingService;

    private final ShipmentTrackingRepository shipmentTrackingRepository;

    public ShipmentTrackingResource(
        ShipmentTrackingService shipmentTrackingService,
        ShipmentTrackingRepository shipmentTrackingRepository
    ) {
        this.shipmentTrackingService = shipmentTrackingService;
        this.shipmentTrackingRepository = shipmentTrackingRepository;
    }

    /**
     * {@code POST  /shipment-trackings} : Create a new shipmentTracking.
     *
     * @param shipmentTrackingDTO the shipmentTrackingDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new shipmentTrackingDTO, or with status {@code 400 (Bad Request)} if the shipmentTracking has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/shipment-trackings")
    public ResponseEntity<ShipmentTrackingDTO> createShipmentTracking(@Valid @RequestBody ShipmentTrackingDTO shipmentTrackingDTO)
        throws URISyntaxException {
        log.debug("REST request to save ShipmentTracking : {}", shipmentTrackingDTO);
        if (shipmentTrackingDTO.getId() != null) {
            throw new BadRequestAlertException("A new shipmentTracking cannot already have an ID", ENTITY_NAME, "idexists");
        }
        ShipmentTrackingDTO result = shipmentTrackingService.save(shipmentTrackingDTO);
        return ResponseEntity
            .created(new URI("/api/shipment-trackings/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /shipment-trackings/:id} : Updates an existing shipmentTracking.
     *
     * @param id the id of the shipmentTrackingDTO to save.
     * @param shipmentTrackingDTO the shipmentTrackingDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated shipmentTrackingDTO,
     * or with status {@code 400 (Bad Request)} if the shipmentTrackingDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the shipmentTrackingDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/shipment-trackings/{id}")
    public ResponseEntity<ShipmentTrackingDTO> updateShipmentTracking(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ShipmentTrackingDTO shipmentTrackingDTO
    ) throws URISyntaxException {
        log.debug("REST request to update ShipmentTracking : {}, {}", id, shipmentTrackingDTO);
        if (shipmentTrackingDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, shipmentTrackingDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!shipmentTrackingRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        ShipmentTrackingDTO result = shipmentTrackingService.update(shipmentTrackingDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, shipmentTrackingDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /shipment-trackings/:id} : Partial updates given fields of an existing shipmentTracking, field will ignore if it is null
     *
     * @param id the id of the shipmentTrackingDTO to save.
     * @param shipmentTrackingDTO the shipmentTrackingDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated shipmentTrackingDTO,
     * or with status {@code 400 (Bad Request)} if the shipmentTrackingDTO is not valid,
     * or with status {@code 404 (Not Found)} if the shipmentTrackingDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the shipmentTrackingDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/shipment-trackings/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ShipmentTrackingDTO> partialUpdateShipmentTracking(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ShipmentTrackingDTO shipmentTrackingDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update ShipmentTracking partially : {}, {}", id, shipmentTrackingDTO);
        if (shipmentTrackingDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, shipmentTrackingDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!shipmentTrackingRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ShipmentTrackingDTO> result = shipmentTrackingService.partialUpdate(shipmentTrackingDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, shipmentTrackingDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /shipment-trackings} : get all the shipmentTrackings.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of shipmentTrackings in body.
     */
    @GetMapping("/shipment-trackings")
    public ResponseEntity<List<ShipmentTrackingDTO>> getAllShipmentTrackings(
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get a page of ShipmentTrackings");
        Page<ShipmentTrackingDTO> page = shipmentTrackingService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /shipment-trackings/:id} : get the "id" shipmentTracking.
     *
     * @param id the id of the shipmentTrackingDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the shipmentTrackingDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/shipment-trackings/{id}")
    public ResponseEntity<ShipmentTrackingDTO> getShipmentTracking(@PathVariable Long id) {
        log.debug("REST request to get ShipmentTracking : {}", id);
        Optional<ShipmentTrackingDTO> shipmentTrackingDTO = shipmentTrackingService.findOne(id);
        return ResponseUtil.wrapOrNotFound(shipmentTrackingDTO);
    }

    /**
     * {@code DELETE  /shipment-trackings/:id} : delete the "id" shipmentTracking.
     *
     * @param id the id of the shipmentTrackingDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/shipment-trackings/{id}")
    public ResponseEntity<Void> deleteShipmentTracking(@PathVariable Long id) {
        log.debug("REST request to delete ShipmentTracking : {}", id);
        shipmentTrackingService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/shipment-trackings?query=:query} : search for the shipmentTracking corresponding
     * to the query.
     *
     * @param query the query of the shipmentTracking search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/shipment-trackings")
    public ResponseEntity<List<ShipmentTrackingDTO>> searchShipmentTrackings(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of ShipmentTrackings for query {}", query);
        Page<ShipmentTrackingDTO> page = shipmentTrackingService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
