package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.repository.ProductMediaVariantRepository;
import com.ecom.service.ProductMediaVariantService;
import com.ecom.service.dto.ProductMediaVariantDTO;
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
 * REST controller for managing {@link com.ecom.domain.ProductMediaVariant}.
 */
@RestController
@RequestMapping("/api")
public class ProductMediaVariantResource {

    private final Logger log = LoggerFactory.getLogger(ProductMediaVariantResource.class);

    private static final String ENTITY_NAME = "productMediaVariant";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final ProductMediaVariantService productMediaVariantService;

    private final ProductMediaVariantRepository productMediaVariantRepository;

    public ProductMediaVariantResource(
        ProductMediaVariantService productMediaVariantService,
        ProductMediaVariantRepository productMediaVariantRepository
    ) {
        this.productMediaVariantService = productMediaVariantService;
        this.productMediaVariantRepository = productMediaVariantRepository;
    }

    /**
     * {@code POST  /product-media-variants} : Create a new productMediaVariant.
     *
     * @param productMediaVariantDTO the productMediaVariantDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new productMediaVariantDTO, or with status {@code 400 (Bad Request)} if the productMediaVariant has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/product-media-variants")
    public ResponseEntity<ProductMediaVariantDTO> createProductMediaVariant(
        @Valid @RequestBody ProductMediaVariantDTO productMediaVariantDTO
    ) throws URISyntaxException {
        log.debug("REST request to save ProductMediaVariant : {}", productMediaVariantDTO);
        if (productMediaVariantDTO.getId() != null) {
            throw new BadRequestAlertException("A new productMediaVariant cannot already have an ID", ENTITY_NAME, "idexists");
        }
        ProductMediaVariantDTO result = productMediaVariantService.save(productMediaVariantDTO);
        return ResponseEntity
            .created(new URI("/api/product-media-variants/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /product-media-variants/:id} : Updates an existing productMediaVariant.
     *
     * @param id the id of the productMediaVariantDTO to save.
     * @param productMediaVariantDTO the productMediaVariantDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated productMediaVariantDTO,
     * or with status {@code 400 (Bad Request)} if the productMediaVariantDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the productMediaVariantDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/product-media-variants/{id}")
    public ResponseEntity<ProductMediaVariantDTO> updateProductMediaVariant(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ProductMediaVariantDTO productMediaVariantDTO
    ) throws URISyntaxException {
        log.debug("REST request to update ProductMediaVariant : {}, {}", id, productMediaVariantDTO);
        if (productMediaVariantDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, productMediaVariantDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!productMediaVariantRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        ProductMediaVariantDTO result = productMediaVariantService.update(productMediaVariantDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, productMediaVariantDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /product-media-variants/:id} : Partial updates given fields of an existing productMediaVariant, field will ignore if it is null
     *
     * @param id the id of the productMediaVariantDTO to save.
     * @param productMediaVariantDTO the productMediaVariantDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated productMediaVariantDTO,
     * or with status {@code 400 (Bad Request)} if the productMediaVariantDTO is not valid,
     * or with status {@code 404 (Not Found)} if the productMediaVariantDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the productMediaVariantDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/product-media-variants/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ProductMediaVariantDTO> partialUpdateProductMediaVariant(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ProductMediaVariantDTO productMediaVariantDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update ProductMediaVariant partially : {}, {}", id, productMediaVariantDTO);
        if (productMediaVariantDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, productMediaVariantDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!productMediaVariantRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ProductMediaVariantDTO> result = productMediaVariantService.partialUpdate(productMediaVariantDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, productMediaVariantDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /product-media-variants} : get all the productMediaVariants.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of productMediaVariants in body.
     */
    @GetMapping("/product-media-variants")
    public ResponseEntity<List<ProductMediaVariantDTO>> getAllProductMediaVariants(
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get a page of ProductMediaVariants");
        Page<ProductMediaVariantDTO> page = productMediaVariantService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /product-media-variants/:id} : get the "id" productMediaVariant.
     *
     * @param id the id of the productMediaVariantDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the productMediaVariantDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/product-media-variants/{id}")
    public ResponseEntity<ProductMediaVariantDTO> getProductMediaVariant(@PathVariable Long id) {
        log.debug("REST request to get ProductMediaVariant : {}", id);
        Optional<ProductMediaVariantDTO> productMediaVariantDTO = productMediaVariantService.findOne(id);
        return ResponseUtil.wrapOrNotFound(productMediaVariantDTO);
    }

    /**
     * {@code DELETE  /product-media-variants/:id} : delete the "id" productMediaVariant.
     *
     * @param id the id of the productMediaVariantDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/product-media-variants/{id}")
    public ResponseEntity<Void> deleteProductMediaVariant(@PathVariable Long id) {
        log.debug("REST request to delete ProductMediaVariant : {}", id);
        productMediaVariantService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/product-media-variants?query=:query} : search for the productMediaVariant corresponding
     * to the query.
     *
     * @param query the query of the productMediaVariant search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/product-media-variants")
    public ResponseEntity<List<ProductMediaVariantDTO>> searchProductMediaVariants(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of ProductMediaVariants for query {}", query);
        Page<ProductMediaVariantDTO> page = productMediaVariantService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
