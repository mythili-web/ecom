package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.repository.GiftCardDesignRepository;
import com.ecom.service.GiftCardDesignService;
import com.ecom.service.dto.GiftCardDesignDTO;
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
 * REST controller for managing {@link com.ecom.domain.GiftCardDesign}.
 */
@RestController
@RequestMapping("/api")
public class GiftCardDesignResource {

    private final Logger log = LoggerFactory.getLogger(GiftCardDesignResource.class);

    private static final String ENTITY_NAME = "giftCardDesign";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final GiftCardDesignService giftCardDesignService;

    private final GiftCardDesignRepository giftCardDesignRepository;

    public GiftCardDesignResource(GiftCardDesignService giftCardDesignService, GiftCardDesignRepository giftCardDesignRepository) {
        this.giftCardDesignService = giftCardDesignService;
        this.giftCardDesignRepository = giftCardDesignRepository;
    }

    /**
     * {@code POST  /gift-card-designs} : Create a new giftCardDesign.
     *
     * @param giftCardDesignDTO the giftCardDesignDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new giftCardDesignDTO, or with status {@code 400 (Bad Request)} if the giftCardDesign has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/gift-card-designs")
    public ResponseEntity<GiftCardDesignDTO> createGiftCardDesign(@Valid @RequestBody GiftCardDesignDTO giftCardDesignDTO)
        throws URISyntaxException {
        log.debug("REST request to save GiftCardDesign : {}", giftCardDesignDTO);
        if (giftCardDesignDTO.getId() != null) {
            throw new BadRequestAlertException("A new giftCardDesign cannot already have an ID", ENTITY_NAME, "idexists");
        }
        GiftCardDesignDTO result = giftCardDesignService.save(giftCardDesignDTO);
        return ResponseEntity
            .created(new URI("/api/gift-card-designs/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /gift-card-designs/:id} : Updates an existing giftCardDesign.
     *
     * @param id the id of the giftCardDesignDTO to save.
     * @param giftCardDesignDTO the giftCardDesignDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated giftCardDesignDTO,
     * or with status {@code 400 (Bad Request)} if the giftCardDesignDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the giftCardDesignDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/gift-card-designs/{id}")
    public ResponseEntity<GiftCardDesignDTO> updateGiftCardDesign(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody GiftCardDesignDTO giftCardDesignDTO
    ) throws URISyntaxException {
        log.debug("REST request to update GiftCardDesign : {}, {}", id, giftCardDesignDTO);
        if (giftCardDesignDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, giftCardDesignDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!giftCardDesignRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        GiftCardDesignDTO result = giftCardDesignService.update(giftCardDesignDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, giftCardDesignDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /gift-card-designs/:id} : Partial updates given fields of an existing giftCardDesign, field will ignore if it is null
     *
     * @param id the id of the giftCardDesignDTO to save.
     * @param giftCardDesignDTO the giftCardDesignDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated giftCardDesignDTO,
     * or with status {@code 400 (Bad Request)} if the giftCardDesignDTO is not valid,
     * or with status {@code 404 (Not Found)} if the giftCardDesignDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the giftCardDesignDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/gift-card-designs/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<GiftCardDesignDTO> partialUpdateGiftCardDesign(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody GiftCardDesignDTO giftCardDesignDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update GiftCardDesign partially : {}, {}", id, giftCardDesignDTO);
        if (giftCardDesignDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, giftCardDesignDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!giftCardDesignRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<GiftCardDesignDTO> result = giftCardDesignService.partialUpdate(giftCardDesignDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, giftCardDesignDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /gift-card-designs} : get all the giftCardDesigns.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of giftCardDesigns in body.
     */
    @GetMapping("/gift-card-designs")
    public ResponseEntity<List<GiftCardDesignDTO>> getAllGiftCardDesigns(@org.springdoc.api.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of GiftCardDesigns");
        Page<GiftCardDesignDTO> page = giftCardDesignService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /gift-card-designs/:id} : get the "id" giftCardDesign.
     *
     * @param id the id of the giftCardDesignDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the giftCardDesignDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/gift-card-designs/{id}")
    public ResponseEntity<GiftCardDesignDTO> getGiftCardDesign(@PathVariable Long id) {
        log.debug("REST request to get GiftCardDesign : {}", id);
        Optional<GiftCardDesignDTO> giftCardDesignDTO = giftCardDesignService.findOne(id);
        return ResponseUtil.wrapOrNotFound(giftCardDesignDTO);
    }

    /**
     * {@code DELETE  /gift-card-designs/:id} : delete the "id" giftCardDesign.
     *
     * @param id the id of the giftCardDesignDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/gift-card-designs/{id}")
    public ResponseEntity<Void> deleteGiftCardDesign(@PathVariable Long id) {
        log.debug("REST request to delete GiftCardDesign : {}", id);
        giftCardDesignService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/gift-card-designs?query=:query} : search for the giftCardDesign corresponding
     * to the query.
     *
     * @param query the query of the giftCardDesign search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/gift-card-designs")
    public ResponseEntity<List<GiftCardDesignDTO>> searchGiftCardDesigns(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of GiftCardDesigns for query {}", query);
        Page<GiftCardDesignDTO> page = giftCardDesignService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
