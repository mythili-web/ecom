package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.repository.RegionalInventoryRepository;
import com.ecom.service.RegionalInventoryQueryService;
import com.ecom.service.RegionalInventoryService;
import com.ecom.service.criteria.RegionalInventoryCriteria;
import com.ecom.service.dto.RegionalInventoryDTO;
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
 * REST controller for managing {@link com.ecom.domain.RegionalInventory}.
 */
@RestController
@RequestMapping("/api")
public class RegionalInventoryResource {

    private final Logger log = LoggerFactory.getLogger(RegionalInventoryResource.class);

    private static final String ENTITY_NAME = "regionalInventory";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final RegionalInventoryService regionalInventoryService;

    private final RegionalInventoryRepository regionalInventoryRepository;

    private final RegionalInventoryQueryService regionalInventoryQueryService;

    public RegionalInventoryResource(
        RegionalInventoryService regionalInventoryService,
        RegionalInventoryRepository regionalInventoryRepository,
        RegionalInventoryQueryService regionalInventoryQueryService
    ) {
        this.regionalInventoryService = regionalInventoryService;
        this.regionalInventoryRepository = regionalInventoryRepository;
        this.regionalInventoryQueryService = regionalInventoryQueryService;
    }

    /**
     * {@code POST  /regional-inventories} : Create a new regionalInventory.
     *
     * @param regionalInventoryDTO the regionalInventoryDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new regionalInventoryDTO, or with status {@code 400 (Bad Request)} if the regionalInventory has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/regional-inventories")
    public ResponseEntity<RegionalInventoryDTO> createRegionalInventory(@Valid @RequestBody RegionalInventoryDTO regionalInventoryDTO)
        throws URISyntaxException {
        log.debug("REST request to save RegionalInventory : {}", regionalInventoryDTO);
        if (regionalInventoryDTO.getId() != null) {
            throw new BadRequestAlertException("A new regionalInventory cannot already have an ID", ENTITY_NAME, "idexists");
        }
        RegionalInventoryDTO result = regionalInventoryService.save(regionalInventoryDTO);
        return ResponseEntity
            .created(new URI("/api/regional-inventories/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /regional-inventories/:id} : Updates an existing regionalInventory.
     *
     * @param id the id of the regionalInventoryDTO to save.
     * @param regionalInventoryDTO the regionalInventoryDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated regionalInventoryDTO,
     * or with status {@code 400 (Bad Request)} if the regionalInventoryDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the regionalInventoryDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/regional-inventories/{id}")
    public ResponseEntity<RegionalInventoryDTO> updateRegionalInventory(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody RegionalInventoryDTO regionalInventoryDTO
    ) throws URISyntaxException {
        log.debug("REST request to update RegionalInventory : {}, {}", id, regionalInventoryDTO);
        if (regionalInventoryDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, regionalInventoryDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!regionalInventoryRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        RegionalInventoryDTO result = regionalInventoryService.update(regionalInventoryDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, regionalInventoryDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /regional-inventories/:id} : Partial updates given fields of an existing regionalInventory, field will ignore if it is null
     *
     * @param id the id of the regionalInventoryDTO to save.
     * @param regionalInventoryDTO the regionalInventoryDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated regionalInventoryDTO,
     * or with status {@code 400 (Bad Request)} if the regionalInventoryDTO is not valid,
     * or with status {@code 404 (Not Found)} if the regionalInventoryDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the regionalInventoryDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/regional-inventories/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<RegionalInventoryDTO> partialUpdateRegionalInventory(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody RegionalInventoryDTO regionalInventoryDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update RegionalInventory partially : {}, {}", id, regionalInventoryDTO);
        if (regionalInventoryDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, regionalInventoryDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!regionalInventoryRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<RegionalInventoryDTO> result = regionalInventoryService.partialUpdate(regionalInventoryDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, regionalInventoryDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /regional-inventories} : get all the regionalInventories.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of regionalInventories in body.
     */
    @GetMapping("/regional-inventories")
    public ResponseEntity<List<RegionalInventoryDTO>> getAllRegionalInventories(
        RegionalInventoryCriteria criteria,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get RegionalInventories by criteria: {}", criteria);
        Page<RegionalInventoryDTO> page = regionalInventoryQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /regional-inventories/count} : count all the regionalInventories.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/regional-inventories/count")
    public ResponseEntity<Long> countRegionalInventories(RegionalInventoryCriteria criteria) {
        log.debug("REST request to count RegionalInventories by criteria: {}", criteria);
        return ResponseEntity.ok().body(regionalInventoryQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /regional-inventories/:id} : get the "id" regionalInventory.
     *
     * @param id the id of the regionalInventoryDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the regionalInventoryDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/regional-inventories/{id}")
    public ResponseEntity<RegionalInventoryDTO> getRegionalInventory(@PathVariable Long id) {
        log.debug("REST request to get RegionalInventory : {}", id);
        Optional<RegionalInventoryDTO> regionalInventoryDTO = regionalInventoryService.findOne(id);
        return ResponseUtil.wrapOrNotFound(regionalInventoryDTO);
    }

    /**
     * {@code DELETE  /regional-inventories/:id} : delete the "id" regionalInventory.
     *
     * @param id the id of the regionalInventoryDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/regional-inventories/{id}")
    public ResponseEntity<Void> deleteRegionalInventory(@PathVariable Long id) {
        log.debug("REST request to delete RegionalInventory : {}", id);
        regionalInventoryService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/regional-inventories?query=:query} : search for the regionalInventory corresponding
     * to the query.
     *
     * @param query the query of the regionalInventory search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/regional-inventories")
    public ResponseEntity<List<RegionalInventoryDTO>> searchRegionalInventories(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of RegionalInventories for query {}", query);
        Page<RegionalInventoryDTO> page = regionalInventoryService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
