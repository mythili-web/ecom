package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.repository.WishlistItemRepository;
import com.ecom.service.WishlistItemService;
import com.ecom.service.dto.WishlistItemDTO;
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
 * REST controller for managing {@link com.ecom.domain.WishlistItem}.
 */
@RestController
@RequestMapping("/api")
public class WishlistItemResource {

    private final Logger log = LoggerFactory.getLogger(WishlistItemResource.class);

    private static final String ENTITY_NAME = "wishlistItem";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final WishlistItemService wishlistItemService;

    private final WishlistItemRepository wishlistItemRepository;

    public WishlistItemResource(WishlistItemService wishlistItemService, WishlistItemRepository wishlistItemRepository) {
        this.wishlistItemService = wishlistItemService;
        this.wishlistItemRepository = wishlistItemRepository;
    }

    /**
     * {@code POST  /wishlist-items} : Create a new wishlistItem.
     *
     * @param wishlistItemDTO the wishlistItemDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new wishlistItemDTO, or with status {@code 400 (Bad Request)} if the wishlistItem has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/wishlist-items")
    public ResponseEntity<WishlistItemDTO> createWishlistItem(@Valid @RequestBody WishlistItemDTO wishlistItemDTO)
        throws URISyntaxException {
        log.debug("REST request to save WishlistItem : {}", wishlistItemDTO);
        if (wishlistItemDTO.getId() != null) {
            throw new BadRequestAlertException("A new wishlistItem cannot already have an ID", ENTITY_NAME, "idexists");
        }
        WishlistItemDTO result = wishlistItemService.save(wishlistItemDTO);
        return ResponseEntity
            .created(new URI("/api/wishlist-items/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /wishlist-items/:id} : Updates an existing wishlistItem.
     *
     * @param id the id of the wishlistItemDTO to save.
     * @param wishlistItemDTO the wishlistItemDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated wishlistItemDTO,
     * or with status {@code 400 (Bad Request)} if the wishlistItemDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the wishlistItemDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/wishlist-items/{id}")
    public ResponseEntity<WishlistItemDTO> updateWishlistItem(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody WishlistItemDTO wishlistItemDTO
    ) throws URISyntaxException {
        log.debug("REST request to update WishlistItem : {}, {}", id, wishlistItemDTO);
        if (wishlistItemDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, wishlistItemDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!wishlistItemRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        WishlistItemDTO result = wishlistItemService.update(wishlistItemDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, wishlistItemDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /wishlist-items/:id} : Partial updates given fields of an existing wishlistItem, field will ignore if it is null
     *
     * @param id the id of the wishlistItemDTO to save.
     * @param wishlistItemDTO the wishlistItemDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated wishlistItemDTO,
     * or with status {@code 400 (Bad Request)} if the wishlistItemDTO is not valid,
     * or with status {@code 404 (Not Found)} if the wishlistItemDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the wishlistItemDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/wishlist-items/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<WishlistItemDTO> partialUpdateWishlistItem(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody WishlistItemDTO wishlistItemDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update WishlistItem partially : {}, {}", id, wishlistItemDTO);
        if (wishlistItemDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, wishlistItemDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!wishlistItemRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<WishlistItemDTO> result = wishlistItemService.partialUpdate(wishlistItemDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, wishlistItemDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /wishlist-items} : get all the wishlistItems.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of wishlistItems in body.
     */
    @GetMapping("/wishlist-items")
    public ResponseEntity<List<WishlistItemDTO>> getAllWishlistItems(@org.springdoc.api.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of WishlistItems");
        Page<WishlistItemDTO> page = wishlistItemService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /wishlist-items/:id} : get the "id" wishlistItem.
     *
     * @param id the id of the wishlistItemDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the wishlistItemDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/wishlist-items/{id}")
    public ResponseEntity<WishlistItemDTO> getWishlistItem(@PathVariable Long id) {
        log.debug("REST request to get WishlistItem : {}", id);
        Optional<WishlistItemDTO> wishlistItemDTO = wishlistItemService.findOne(id);
        return ResponseUtil.wrapOrNotFound(wishlistItemDTO);
    }

    /**
     * {@code DELETE  /wishlist-items/:id} : delete the "id" wishlistItem.
     *
     * @param id the id of the wishlistItemDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/wishlist-items/{id}")
    public ResponseEntity<Void> deleteWishlistItem(@PathVariable Long id) {
        log.debug("REST request to delete WishlistItem : {}", id);
        wishlistItemService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/wishlist-items?query=:query} : search for the wishlistItem corresponding
     * to the query.
     *
     * @param query the query of the wishlistItem search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/wishlist-items")
    public ResponseEntity<List<WishlistItemDTO>> searchWishlistItems(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of WishlistItems for query {}", query);
        Page<WishlistItemDTO> page = wishlistItemService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
