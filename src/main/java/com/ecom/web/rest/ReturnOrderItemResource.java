package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.repository.ReturnOrderItemRepository;
import com.ecom.service.ReturnOrderItemService;
import com.ecom.service.dto.ReturnOrderItemDTO;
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
 * REST controller for managing {@link com.ecom.domain.ReturnOrderItem}.
 */
@RestController
@RequestMapping("/api")
public class ReturnOrderItemResource {

    private final Logger log = LoggerFactory.getLogger(ReturnOrderItemResource.class);

    private static final String ENTITY_NAME = "returnOrderItem";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final ReturnOrderItemService returnOrderItemService;

    private final ReturnOrderItemRepository returnOrderItemRepository;

    public ReturnOrderItemResource(ReturnOrderItemService returnOrderItemService, ReturnOrderItemRepository returnOrderItemRepository) {
        this.returnOrderItemService = returnOrderItemService;
        this.returnOrderItemRepository = returnOrderItemRepository;
    }

    /**
     * {@code POST  /return-order-items} : Create a new returnOrderItem.
     *
     * @param returnOrderItemDTO the returnOrderItemDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new returnOrderItemDTO, or with status {@code 400 (Bad Request)} if the returnOrderItem has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/return-order-items")
    public ResponseEntity<ReturnOrderItemDTO> createReturnOrderItem(@Valid @RequestBody ReturnOrderItemDTO returnOrderItemDTO)
        throws URISyntaxException {
        log.debug("REST request to save ReturnOrderItem : {}", returnOrderItemDTO);
        if (returnOrderItemDTO.getId() != null) {
            throw new BadRequestAlertException("A new returnOrderItem cannot already have an ID", ENTITY_NAME, "idexists");
        }
        ReturnOrderItemDTO result = returnOrderItemService.save(returnOrderItemDTO);
        return ResponseEntity
            .created(new URI("/api/return-order-items/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /return-order-items/:id} : Updates an existing returnOrderItem.
     *
     * @param id the id of the returnOrderItemDTO to save.
     * @param returnOrderItemDTO the returnOrderItemDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated returnOrderItemDTO,
     * or with status {@code 400 (Bad Request)} if the returnOrderItemDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the returnOrderItemDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/return-order-items/{id}")
    public ResponseEntity<ReturnOrderItemDTO> updateReturnOrderItem(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ReturnOrderItemDTO returnOrderItemDTO
    ) throws URISyntaxException {
        log.debug("REST request to update ReturnOrderItem : {}, {}", id, returnOrderItemDTO);
        if (returnOrderItemDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, returnOrderItemDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!returnOrderItemRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        ReturnOrderItemDTO result = returnOrderItemService.update(returnOrderItemDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, returnOrderItemDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /return-order-items/:id} : Partial updates given fields of an existing returnOrderItem, field will ignore if it is null
     *
     * @param id the id of the returnOrderItemDTO to save.
     * @param returnOrderItemDTO the returnOrderItemDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated returnOrderItemDTO,
     * or with status {@code 400 (Bad Request)} if the returnOrderItemDTO is not valid,
     * or with status {@code 404 (Not Found)} if the returnOrderItemDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the returnOrderItemDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/return-order-items/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ReturnOrderItemDTO> partialUpdateReturnOrderItem(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ReturnOrderItemDTO returnOrderItemDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update ReturnOrderItem partially : {}, {}", id, returnOrderItemDTO);
        if (returnOrderItemDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, returnOrderItemDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!returnOrderItemRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ReturnOrderItemDTO> result = returnOrderItemService.partialUpdate(returnOrderItemDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, returnOrderItemDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /return-order-items} : get all the returnOrderItems.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of returnOrderItems in body.
     */
    @GetMapping("/return-order-items")
    public ResponseEntity<List<ReturnOrderItemDTO>> getAllReturnOrderItems(
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get a page of ReturnOrderItems");
        Page<ReturnOrderItemDTO> page = returnOrderItemService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /return-order-items/:id} : get the "id" returnOrderItem.
     *
     * @param id the id of the returnOrderItemDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the returnOrderItemDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/return-order-items/{id}")
    public ResponseEntity<ReturnOrderItemDTO> getReturnOrderItem(@PathVariable Long id) {
        log.debug("REST request to get ReturnOrderItem : {}", id);
        Optional<ReturnOrderItemDTO> returnOrderItemDTO = returnOrderItemService.findOne(id);
        return ResponseUtil.wrapOrNotFound(returnOrderItemDTO);
    }

    /**
     * {@code DELETE  /return-order-items/:id} : delete the "id" returnOrderItem.
     *
     * @param id the id of the returnOrderItemDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/return-order-items/{id}")
    public ResponseEntity<Void> deleteReturnOrderItem(@PathVariable Long id) {
        log.debug("REST request to delete ReturnOrderItem : {}", id);
        returnOrderItemService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/return-order-items?query=:query} : search for the returnOrderItem corresponding
     * to the query.
     *
     * @param query the query of the returnOrderItem search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/return-order-items")
    public ResponseEntity<List<ReturnOrderItemDTO>> searchReturnOrderItems(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of ReturnOrderItems for query {}", query);
        Page<ReturnOrderItemDTO> page = returnOrderItemService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
