package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.repository.ProductAvailabilityRepository;
import com.ecom.service.ProductAvailabilityQueryService;
import com.ecom.service.ProductAvailabilityService;
import com.ecom.service.criteria.ProductAvailabilityCriteria;
import com.ecom.service.dto.ProductAvailabilityDTO;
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
 * REST controller for managing {@link com.ecom.domain.ProductAvailability}.
 */
@RestController
@RequestMapping("/api")
public class ProductAvailabilityResource {

    private final Logger log = LoggerFactory.getLogger(ProductAvailabilityResource.class);

    private static final String ENTITY_NAME = "productAvailability";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final ProductAvailabilityService productAvailabilityService;

    private final ProductAvailabilityRepository productAvailabilityRepository;

    private final ProductAvailabilityQueryService productAvailabilityQueryService;

    public ProductAvailabilityResource(
        ProductAvailabilityService productAvailabilityService,
        ProductAvailabilityRepository productAvailabilityRepository,
        ProductAvailabilityQueryService productAvailabilityQueryService
    ) {
        this.productAvailabilityService = productAvailabilityService;
        this.productAvailabilityRepository = productAvailabilityRepository;
        this.productAvailabilityQueryService = productAvailabilityQueryService;
    }

    /**
     * {@code POST  /product-availabilities} : Create a new productAvailability.
     *
     * @param productAvailabilityDTO the productAvailabilityDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new productAvailabilityDTO, or with status {@code 400 (Bad Request)} if the productAvailability has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/product-availabilities")
    public ResponseEntity<ProductAvailabilityDTO> createProductAvailability(
        @Valid @RequestBody ProductAvailabilityDTO productAvailabilityDTO
    ) throws URISyntaxException {
        log.debug("REST request to save ProductAvailability : {}", productAvailabilityDTO);
        if (productAvailabilityDTO.getId() != null) {
            throw new BadRequestAlertException("A new productAvailability cannot already have an ID", ENTITY_NAME, "idexists");
        }
        ProductAvailabilityDTO result = productAvailabilityService.save(productAvailabilityDTO);
        return ResponseEntity
            .created(new URI("/api/product-availabilities/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /product-availabilities/:id} : Updates an existing productAvailability.
     *
     * @param id the id of the productAvailabilityDTO to save.
     * @param productAvailabilityDTO the productAvailabilityDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated productAvailabilityDTO,
     * or with status {@code 400 (Bad Request)} if the productAvailabilityDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the productAvailabilityDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/product-availabilities/{id}")
    public ResponseEntity<ProductAvailabilityDTO> updateProductAvailability(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ProductAvailabilityDTO productAvailabilityDTO
    ) throws URISyntaxException {
        log.debug("REST request to update ProductAvailability : {}, {}", id, productAvailabilityDTO);
        if (productAvailabilityDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, productAvailabilityDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!productAvailabilityRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        ProductAvailabilityDTO result = productAvailabilityService.update(productAvailabilityDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, productAvailabilityDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /product-availabilities/:id} : Partial updates given fields of an existing productAvailability, field will ignore if it is null
     *
     * @param id the id of the productAvailabilityDTO to save.
     * @param productAvailabilityDTO the productAvailabilityDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated productAvailabilityDTO,
     * or with status {@code 400 (Bad Request)} if the productAvailabilityDTO is not valid,
     * or with status {@code 404 (Not Found)} if the productAvailabilityDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the productAvailabilityDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/product-availabilities/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ProductAvailabilityDTO> partialUpdateProductAvailability(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ProductAvailabilityDTO productAvailabilityDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update ProductAvailability partially : {}, {}", id, productAvailabilityDTO);
        if (productAvailabilityDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, productAvailabilityDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!productAvailabilityRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ProductAvailabilityDTO> result = productAvailabilityService.partialUpdate(productAvailabilityDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, productAvailabilityDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /product-availabilities} : get all the productAvailabilities.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of productAvailabilities in body.
     */
    @GetMapping("/product-availabilities")
    public ResponseEntity<List<ProductAvailabilityDTO>> getAllProductAvailabilities(
        ProductAvailabilityCriteria criteria,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get ProductAvailabilities by criteria: {}", criteria);
        Page<ProductAvailabilityDTO> page = productAvailabilityQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /product-availabilities/count} : count all the productAvailabilities.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/product-availabilities/count")
    public ResponseEntity<Long> countProductAvailabilities(ProductAvailabilityCriteria criteria) {
        log.debug("REST request to count ProductAvailabilities by criteria: {}", criteria);
        return ResponseEntity.ok().body(productAvailabilityQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /product-availabilities/:id} : get the "id" productAvailability.
     *
     * @param id the id of the productAvailabilityDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the productAvailabilityDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/product-availabilities/{id}")
    public ResponseEntity<ProductAvailabilityDTO> getProductAvailability(@PathVariable Long id) {
        log.debug("REST request to get ProductAvailability : {}", id);
        Optional<ProductAvailabilityDTO> productAvailabilityDTO = productAvailabilityService.findOne(id);
        return ResponseUtil.wrapOrNotFound(productAvailabilityDTO);
    }

    /**
     * {@code DELETE  /product-availabilities/:id} : delete the "id" productAvailability.
     *
     * @param id the id of the productAvailabilityDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/product-availabilities/{id}")
    public ResponseEntity<Void> deleteProductAvailability(@PathVariable Long id) {
        log.debug("REST request to delete ProductAvailability : {}", id);
        productAvailabilityService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/product-availabilities?query=:query} : search for the productAvailability corresponding
     * to the query.
     *
     * @param query the query of the productAvailability search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/product-availabilities")
    public ResponseEntity<List<ProductAvailabilityDTO>> searchProductAvailabilities(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of ProductAvailabilities for query {}", query);
        Page<ProductAvailabilityDTO> page = productAvailabilityService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
