package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.repository.ProductMediaRepository;
import com.ecom.service.ProductMediaService;
import com.ecom.service.dto.ProductMediaDTO;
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
 * REST controller for managing {@link com.ecom.domain.ProductMedia}.
 */
@RestController
@RequestMapping("/api")
public class ProductMediaResource {

    private final Logger log = LoggerFactory.getLogger(ProductMediaResource.class);

    private static final String ENTITY_NAME = "productMedia";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final ProductMediaService productMediaService;

    private final ProductMediaRepository productMediaRepository;

    public ProductMediaResource(ProductMediaService productMediaService, ProductMediaRepository productMediaRepository) {
        this.productMediaService = productMediaService;
        this.productMediaRepository = productMediaRepository;
    }

    /**
     * {@code POST  /product-medias} : Create a new productMedia.
     *
     * @param productMediaDTO the productMediaDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new productMediaDTO, or with status {@code 400 (Bad Request)} if the productMedia has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/product-medias")
    public ResponseEntity<ProductMediaDTO> createProductMedia(@Valid @RequestBody ProductMediaDTO productMediaDTO)
        throws URISyntaxException {
        log.debug("REST request to save ProductMedia : {}", productMediaDTO);
        if (productMediaDTO.getId() != null) {
            throw new BadRequestAlertException("A new productMedia cannot already have an ID", ENTITY_NAME, "idexists");
        }
        ProductMediaDTO result = productMediaService.save(productMediaDTO);
        return ResponseEntity
            .created(new URI("/api/product-medias/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /product-medias/:id} : Updates an existing productMedia.
     *
     * @param id the id of the productMediaDTO to save.
     * @param productMediaDTO the productMediaDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated productMediaDTO,
     * or with status {@code 400 (Bad Request)} if the productMediaDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the productMediaDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/product-medias/{id}")
    public ResponseEntity<ProductMediaDTO> updateProductMedia(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ProductMediaDTO productMediaDTO
    ) throws URISyntaxException {
        log.debug("REST request to update ProductMedia : {}, {}", id, productMediaDTO);
        if (productMediaDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, productMediaDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!productMediaRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        ProductMediaDTO result = productMediaService.update(productMediaDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, productMediaDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /product-medias/:id} : Partial updates given fields of an existing productMedia, field will ignore if it is null
     *
     * @param id the id of the productMediaDTO to save.
     * @param productMediaDTO the productMediaDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated productMediaDTO,
     * or with status {@code 400 (Bad Request)} if the productMediaDTO is not valid,
     * or with status {@code 404 (Not Found)} if the productMediaDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the productMediaDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/product-medias/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ProductMediaDTO> partialUpdateProductMedia(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ProductMediaDTO productMediaDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update ProductMedia partially : {}, {}", id, productMediaDTO);
        if (productMediaDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, productMediaDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!productMediaRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ProductMediaDTO> result = productMediaService.partialUpdate(productMediaDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, productMediaDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /product-medias} : get all the productMedias.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of productMedias in body.
     */
    @GetMapping("/product-medias")
    public ResponseEntity<List<ProductMediaDTO>> getAllProductMedias(@org.springdoc.api.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of ProductMedias");
        Page<ProductMediaDTO> page = productMediaService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /product-medias/:id} : get the "id" productMedia.
     *
     * @param id the id of the productMediaDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the productMediaDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/product-medias/{id}")
    public ResponseEntity<ProductMediaDTO> getProductMedia(@PathVariable Long id) {
        log.debug("REST request to get ProductMedia : {}", id);
        Optional<ProductMediaDTO> productMediaDTO = productMediaService.findOne(id);
        return ResponseUtil.wrapOrNotFound(productMediaDTO);
    }

    /**
     * {@code DELETE  /product-medias/:id} : delete the "id" productMedia.
     *
     * @param id the id of the productMediaDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/product-medias/{id}")
    public ResponseEntity<Void> deleteProductMedia(@PathVariable Long id) {
        log.debug("REST request to delete ProductMedia : {}", id);
        productMediaService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/product-medias?query=:query} : search for the productMedia corresponding
     * to the query.
     *
     * @param query the query of the productMedia search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/product-medias")
    public ResponseEntity<List<ProductMediaDTO>> searchProductMedias(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of ProductMedias for query {}", query);
        Page<ProductMediaDTO> page = productMediaService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
