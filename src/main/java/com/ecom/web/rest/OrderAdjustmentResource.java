package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.repository.OrderAdjustmentRepository;
import com.ecom.service.OrderAdjustmentService;
import com.ecom.service.dto.OrderAdjustmentDTO;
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
 * REST controller for managing {@link com.ecom.domain.OrderAdjustment}.
 */
@RestController
@RequestMapping("/api")
public class OrderAdjustmentResource {

    private final Logger log = LoggerFactory.getLogger(OrderAdjustmentResource.class);

    private static final String ENTITY_NAME = "orderAdjustment";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final OrderAdjustmentService orderAdjustmentService;

    private final OrderAdjustmentRepository orderAdjustmentRepository;

    public OrderAdjustmentResource(OrderAdjustmentService orderAdjustmentService, OrderAdjustmentRepository orderAdjustmentRepository) {
        this.orderAdjustmentService = orderAdjustmentService;
        this.orderAdjustmentRepository = orderAdjustmentRepository;
    }

    /**
     * {@code POST  /order-adjustments} : Create a new orderAdjustment.
     *
     * @param orderAdjustmentDTO the orderAdjustmentDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new orderAdjustmentDTO, or with status {@code 400 (Bad Request)} if the orderAdjustment has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/order-adjustments")
    public ResponseEntity<OrderAdjustmentDTO> createOrderAdjustment(@Valid @RequestBody OrderAdjustmentDTO orderAdjustmentDTO)
        throws URISyntaxException {
        log.debug("REST request to save OrderAdjustment : {}", orderAdjustmentDTO);
        if (orderAdjustmentDTO.getId() != null) {
            throw new BadRequestAlertException("A new orderAdjustment cannot already have an ID", ENTITY_NAME, "idexists");
        }
        OrderAdjustmentDTO result = orderAdjustmentService.save(orderAdjustmentDTO);
        return ResponseEntity
            .created(new URI("/api/order-adjustments/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /order-adjustments/:id} : Updates an existing orderAdjustment.
     *
     * @param id the id of the orderAdjustmentDTO to save.
     * @param orderAdjustmentDTO the orderAdjustmentDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated orderAdjustmentDTO,
     * or with status {@code 400 (Bad Request)} if the orderAdjustmentDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the orderAdjustmentDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/order-adjustments/{id}")
    public ResponseEntity<OrderAdjustmentDTO> updateOrderAdjustment(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody OrderAdjustmentDTO orderAdjustmentDTO
    ) throws URISyntaxException {
        log.debug("REST request to update OrderAdjustment : {}, {}", id, orderAdjustmentDTO);
        if (orderAdjustmentDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, orderAdjustmentDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!orderAdjustmentRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        OrderAdjustmentDTO result = orderAdjustmentService.update(orderAdjustmentDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, orderAdjustmentDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /order-adjustments/:id} : Partial updates given fields of an existing orderAdjustment, field will ignore if it is null
     *
     * @param id the id of the orderAdjustmentDTO to save.
     * @param orderAdjustmentDTO the orderAdjustmentDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated orderAdjustmentDTO,
     * or with status {@code 400 (Bad Request)} if the orderAdjustmentDTO is not valid,
     * or with status {@code 404 (Not Found)} if the orderAdjustmentDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the orderAdjustmentDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/order-adjustments/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<OrderAdjustmentDTO> partialUpdateOrderAdjustment(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody OrderAdjustmentDTO orderAdjustmentDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update OrderAdjustment partially : {}, {}", id, orderAdjustmentDTO);
        if (orderAdjustmentDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, orderAdjustmentDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!orderAdjustmentRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<OrderAdjustmentDTO> result = orderAdjustmentService.partialUpdate(orderAdjustmentDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, orderAdjustmentDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /order-adjustments} : get all the orderAdjustments.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of orderAdjustments in body.
     */
    @GetMapping("/order-adjustments")
    public ResponseEntity<List<OrderAdjustmentDTO>> getAllOrderAdjustments(
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get a page of OrderAdjustments");
        Page<OrderAdjustmentDTO> page = orderAdjustmentService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /order-adjustments/:id} : get the "id" orderAdjustment.
     *
     * @param id the id of the orderAdjustmentDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the orderAdjustmentDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/order-adjustments/{id}")
    public ResponseEntity<OrderAdjustmentDTO> getOrderAdjustment(@PathVariable Long id) {
        log.debug("REST request to get OrderAdjustment : {}", id);
        Optional<OrderAdjustmentDTO> orderAdjustmentDTO = orderAdjustmentService.findOne(id);
        return ResponseUtil.wrapOrNotFound(orderAdjustmentDTO);
    }

    /**
     * {@code DELETE  /order-adjustments/:id} : delete the "id" orderAdjustment.
     *
     * @param id the id of the orderAdjustmentDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/order-adjustments/{id}")
    public ResponseEntity<Void> deleteOrderAdjustment(@PathVariable Long id) {
        log.debug("REST request to delete OrderAdjustment : {}", id);
        orderAdjustmentService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/order-adjustments?query=:query} : search for the orderAdjustment corresponding
     * to the query.
     *
     * @param query the query of the orderAdjustment search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/order-adjustments")
    public ResponseEntity<List<OrderAdjustmentDTO>> searchOrderAdjustments(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of OrderAdjustments for query {}", query);
        Page<OrderAdjustmentDTO> page = orderAdjustmentService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
