package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.repository.OrderAddressRepository;
import com.ecom.service.OrderAddressService;
import com.ecom.service.dto.OrderAddressDTO;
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
 * REST controller for managing {@link com.ecom.domain.OrderAddress}.
 */
@RestController
@RequestMapping("/api")
public class OrderAddressResource {

    private final Logger log = LoggerFactory.getLogger(OrderAddressResource.class);

    private static final String ENTITY_NAME = "orderAddress";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final OrderAddressService orderAddressService;

    private final OrderAddressRepository orderAddressRepository;

    public OrderAddressResource(OrderAddressService orderAddressService, OrderAddressRepository orderAddressRepository) {
        this.orderAddressService = orderAddressService;
        this.orderAddressRepository = orderAddressRepository;
    }

    /**
     * {@code POST  /order-addresses} : Create a new orderAddress.
     *
     * @param orderAddressDTO the orderAddressDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new orderAddressDTO, or with status {@code 400 (Bad Request)} if the orderAddress has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/order-addresses")
    public ResponseEntity<OrderAddressDTO> createOrderAddress(@Valid @RequestBody OrderAddressDTO orderAddressDTO)
        throws URISyntaxException {
        log.debug("REST request to save OrderAddress : {}", orderAddressDTO);
        if (orderAddressDTO.getId() != null) {
            throw new BadRequestAlertException("A new orderAddress cannot already have an ID", ENTITY_NAME, "idexists");
        }
        OrderAddressDTO result = orderAddressService.save(orderAddressDTO);
        return ResponseEntity
            .created(new URI("/api/order-addresses/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /order-addresses/:id} : Updates an existing orderAddress.
     *
     * @param id the id of the orderAddressDTO to save.
     * @param orderAddressDTO the orderAddressDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated orderAddressDTO,
     * or with status {@code 400 (Bad Request)} if the orderAddressDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the orderAddressDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/order-addresses/{id}")
    public ResponseEntity<OrderAddressDTO> updateOrderAddress(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody OrderAddressDTO orderAddressDTO
    ) throws URISyntaxException {
        log.debug("REST request to update OrderAddress : {}, {}", id, orderAddressDTO);
        if (orderAddressDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, orderAddressDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!orderAddressRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        OrderAddressDTO result = orderAddressService.update(orderAddressDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, orderAddressDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /order-addresses/:id} : Partial updates given fields of an existing orderAddress, field will ignore if it is null
     *
     * @param id the id of the orderAddressDTO to save.
     * @param orderAddressDTO the orderAddressDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated orderAddressDTO,
     * or with status {@code 400 (Bad Request)} if the orderAddressDTO is not valid,
     * or with status {@code 404 (Not Found)} if the orderAddressDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the orderAddressDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/order-addresses/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<OrderAddressDTO> partialUpdateOrderAddress(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody OrderAddressDTO orderAddressDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update OrderAddress partially : {}, {}", id, orderAddressDTO);
        if (orderAddressDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, orderAddressDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!orderAddressRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<OrderAddressDTO> result = orderAddressService.partialUpdate(orderAddressDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, orderAddressDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /order-addresses} : get all the orderAddresses.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of orderAddresses in body.
     */
    @GetMapping("/order-addresses")
    public ResponseEntity<List<OrderAddressDTO>> getAllOrderAddresses(@org.springdoc.api.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of OrderAddresses");
        Page<OrderAddressDTO> page = orderAddressService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /order-addresses/:id} : get the "id" orderAddress.
     *
     * @param id the id of the orderAddressDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the orderAddressDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/order-addresses/{id}")
    public ResponseEntity<OrderAddressDTO> getOrderAddress(@PathVariable Long id) {
        log.debug("REST request to get OrderAddress : {}", id);
        Optional<OrderAddressDTO> orderAddressDTO = orderAddressService.findOne(id);
        return ResponseUtil.wrapOrNotFound(orderAddressDTO);
    }

    /**
     * {@code DELETE  /order-addresses/:id} : delete the "id" orderAddress.
     *
     * @param id the id of the orderAddressDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/order-addresses/{id}")
    public ResponseEntity<Void> deleteOrderAddress(@PathVariable Long id) {
        log.debug("REST request to delete OrderAddress : {}", id);
        orderAddressService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/order-addresses?query=:query} : search for the orderAddress corresponding
     * to the query.
     *
     * @param query the query of the orderAddress search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/order-addresses")
    public ResponseEntity<List<OrderAddressDTO>> searchOrderAddresses(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of OrderAddresses for query {}", query);
        Page<OrderAddressDTO> page = orderAddressService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
