package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.repository.OrderAdjustmentHistoryRepository;
import com.ecom.service.OrderAdjustmentHistoryService;
import com.ecom.service.dto.OrderAdjustmentHistoryDTO;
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
 * REST controller for managing {@link com.ecom.domain.OrderAdjustmentHistory}.
 */
@RestController
@RequestMapping("/api")
public class OrderAdjustmentHistoryResource {

    private final Logger log = LoggerFactory.getLogger(OrderAdjustmentHistoryResource.class);

    private static final String ENTITY_NAME = "orderAdjustmentHistory";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final OrderAdjustmentHistoryService orderAdjustmentHistoryService;

    private final OrderAdjustmentHistoryRepository orderAdjustmentHistoryRepository;

    public OrderAdjustmentHistoryResource(
        OrderAdjustmentHistoryService orderAdjustmentHistoryService,
        OrderAdjustmentHistoryRepository orderAdjustmentHistoryRepository
    ) {
        this.orderAdjustmentHistoryService = orderAdjustmentHistoryService;
        this.orderAdjustmentHistoryRepository = orderAdjustmentHistoryRepository;
    }

    /**
     * {@code POST  /order-adjustment-histories} : Create a new orderAdjustmentHistory.
     *
     * @param orderAdjustmentHistoryDTO the orderAdjustmentHistoryDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new orderAdjustmentHistoryDTO, or with status {@code 400 (Bad Request)} if the orderAdjustmentHistory has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/order-adjustment-histories")
    public ResponseEntity<OrderAdjustmentHistoryDTO> createOrderAdjustmentHistory(
        @Valid @RequestBody OrderAdjustmentHistoryDTO orderAdjustmentHistoryDTO
    ) throws URISyntaxException {
        log.debug("REST request to save OrderAdjustmentHistory : {}", orderAdjustmentHistoryDTO);
        if (orderAdjustmentHistoryDTO.getId() != null) {
            throw new BadRequestAlertException("A new orderAdjustmentHistory cannot already have an ID", ENTITY_NAME, "idexists");
        }
        OrderAdjustmentHistoryDTO result = orderAdjustmentHistoryService.save(orderAdjustmentHistoryDTO);
        return ResponseEntity
            .created(new URI("/api/order-adjustment-histories/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /order-adjustment-histories/:id} : Updates an existing orderAdjustmentHistory.
     *
     * @param id the id of the orderAdjustmentHistoryDTO to save.
     * @param orderAdjustmentHistoryDTO the orderAdjustmentHistoryDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated orderAdjustmentHistoryDTO,
     * or with status {@code 400 (Bad Request)} if the orderAdjustmentHistoryDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the orderAdjustmentHistoryDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/order-adjustment-histories/{id}")
    public ResponseEntity<OrderAdjustmentHistoryDTO> updateOrderAdjustmentHistory(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody OrderAdjustmentHistoryDTO orderAdjustmentHistoryDTO
    ) throws URISyntaxException {
        log.debug("REST request to update OrderAdjustmentHistory : {}, {}", id, orderAdjustmentHistoryDTO);
        if (orderAdjustmentHistoryDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, orderAdjustmentHistoryDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!orderAdjustmentHistoryRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        OrderAdjustmentHistoryDTO result = orderAdjustmentHistoryService.update(orderAdjustmentHistoryDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, orderAdjustmentHistoryDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /order-adjustment-histories/:id} : Partial updates given fields of an existing orderAdjustmentHistory, field will ignore if it is null
     *
     * @param id the id of the orderAdjustmentHistoryDTO to save.
     * @param orderAdjustmentHistoryDTO the orderAdjustmentHistoryDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated orderAdjustmentHistoryDTO,
     * or with status {@code 400 (Bad Request)} if the orderAdjustmentHistoryDTO is not valid,
     * or with status {@code 404 (Not Found)} if the orderAdjustmentHistoryDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the orderAdjustmentHistoryDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/order-adjustment-histories/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<OrderAdjustmentHistoryDTO> partialUpdateOrderAdjustmentHistory(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody OrderAdjustmentHistoryDTO orderAdjustmentHistoryDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update OrderAdjustmentHistory partially : {}, {}", id, orderAdjustmentHistoryDTO);
        if (orderAdjustmentHistoryDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, orderAdjustmentHistoryDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!orderAdjustmentHistoryRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<OrderAdjustmentHistoryDTO> result = orderAdjustmentHistoryService.partialUpdate(orderAdjustmentHistoryDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, orderAdjustmentHistoryDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /order-adjustment-histories} : get all the orderAdjustmentHistories.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of orderAdjustmentHistories in body.
     */
    @GetMapping("/order-adjustment-histories")
    public ResponseEntity<List<OrderAdjustmentHistoryDTO>> getAllOrderAdjustmentHistories(
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get a page of OrderAdjustmentHistories");
        Page<OrderAdjustmentHistoryDTO> page = orderAdjustmentHistoryService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /order-adjustment-histories/:id} : get the "id" orderAdjustmentHistory.
     *
     * @param id the id of the orderAdjustmentHistoryDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the orderAdjustmentHistoryDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/order-adjustment-histories/{id}")
    public ResponseEntity<OrderAdjustmentHistoryDTO> getOrderAdjustmentHistory(@PathVariable Long id) {
        log.debug("REST request to get OrderAdjustmentHistory : {}", id);
        Optional<OrderAdjustmentHistoryDTO> orderAdjustmentHistoryDTO = orderAdjustmentHistoryService.findOne(id);
        return ResponseUtil.wrapOrNotFound(orderAdjustmentHistoryDTO);
    }

    /**
     * {@code DELETE  /order-adjustment-histories/:id} : delete the "id" orderAdjustmentHistory.
     *
     * @param id the id of the orderAdjustmentHistoryDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/order-adjustment-histories/{id}")
    public ResponseEntity<Void> deleteOrderAdjustmentHistory(@PathVariable Long id) {
        log.debug("REST request to delete OrderAdjustmentHistory : {}", id);
        orderAdjustmentHistoryService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/order-adjustment-histories?query=:query} : search for the orderAdjustmentHistory corresponding
     * to the query.
     *
     * @param query the query of the orderAdjustmentHistory search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/order-adjustment-histories")
    public ResponseEntity<List<OrderAdjustmentHistoryDTO>> searchOrderAdjustmentHistories(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of OrderAdjustmentHistories for query {}", query);
        Page<OrderAdjustmentHistoryDTO> page = orderAdjustmentHistoryService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
