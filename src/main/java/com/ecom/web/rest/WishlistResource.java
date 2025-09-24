package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.config.Constants;
import com.ecom.repository.WishlistRepository;
import com.ecom.service.WishlistService;
import com.ecom.service.dto.WishlistDTO;
import com.ecom.util.AppDataUtil;
import com.ecom.util.AppHelperUtil;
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
 * REST controller for managing {@link com.ecom.domain.Wishlist}.
 */
@RestController
@RequestMapping("/api")
public class WishlistResource {

    private final Logger log = LoggerFactory.getLogger(WishlistResource.class);

    private static final String ENTITY_NAME = "wishlist";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final WishlistService wishlistService;

    private final WishlistRepository wishlistRepository;

    private final AppDataUtil appDataUtil;

    public WishlistResource(WishlistService wishlistService, WishlistRepository wishlistRepository, AppDataUtil appDataUtil) {
        this.wishlistService = wishlistService;
        this.wishlistRepository = wishlistRepository;
        this.appDataUtil = appDataUtil;
    }

    /**
     * {@code POST  /wishlists} : Create a new wishlist.
     *
     * @param wishlistDTO the wishlistDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new wishlistDTO, or with status {@code 400 (Bad Request)} if the wishlist has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/wishlists")
    public ResponseEntity<WishlistDTO> createWishlist(@Valid @RequestBody WishlistDTO wishlistDTO) throws URISyntaxException {
        log.debug("REST request to save Wishlist : {}", wishlistDTO);
        if (wishlistDTO.getId() != null) {
            throw new BadRequestAlertException("A new wishlist cannot already have an ID", ENTITY_NAME, "idexists");
        }
        WishlistDTO result = wishlistService.save(wishlistDTO);
        return ResponseEntity
            .created(new URI("/api/wishlists/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /wishlists/:id} : Updates an existing wishlist.
     *
     * @param id the id of the wishlistDTO to save.
     * @param wishlistDTO the wishlistDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated wishlistDTO,
     * or with status {@code 400 (Bad Request)} if the wishlistDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the wishlistDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/wishlists/{id}")
    public ResponseEntity<WishlistDTO> updateWishlist(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody WishlistDTO wishlistDTO
    ) throws URISyntaxException {
        log.debug("REST request to update Wishlist : {}, {}", id, wishlistDTO);
        if (wishlistDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, wishlistDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!wishlistRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        WishlistDTO result = wishlistService.update(wishlistDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, wishlistDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /wishlists/:id} : Partial updates given fields of an existing wishlist, field will ignore if it is null
     *
     * @param id the id of the wishlistDTO to save.
     * @param wishlistDTO the wishlistDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated wishlistDTO,
     * or with status {@code 400 (Bad Request)} if the wishlistDTO is not valid,
     * or with status {@code 404 (Not Found)} if the wishlistDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the wishlistDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/wishlists/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<WishlistDTO> partialUpdateWishlist(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody WishlistDTO wishlistDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update Wishlist partially : {}, {}", id, wishlistDTO);
        if (wishlistDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, wishlistDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!wishlistRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<WishlistDTO> result = wishlistService.partialUpdate(wishlistDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, wishlistDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /wishlists} : get all the wishlists.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of wishlists in body.
     */
    @GetMapping("/wishlists")
    public ResponseEntity<List<WishlistDTO>> getAllWishlists(@org.springdoc.api.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of Wishlists");
        Page<WishlistDTO> page = wishlistService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /wishlists/:id} : get the "id" wishlist.
     *
     * @param id the id of the wishlistDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the wishlistDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/wishlists/{id}")
    public ResponseEntity<WishlistDTO> getWishlist(@PathVariable Long id) {
        log.debug("REST request to get Wishlist : {}", id);
        Optional<WishlistDTO> wishlistDTO = wishlistService.findOne(id);
        return ResponseUtil.wrapOrNotFound(wishlistDTO);
    }

    /**
     * {@code DELETE  /wishlists/:id} : delete the "id" wishlist.
     *
     * @param id the id of the wishlistDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/wishlists/{id}")
    public ResponseEntity<Void> deleteWishlist(@PathVariable Long id) {
        log.debug("REST request to delete Wishlist : {}", id);
        wishlistService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/wishlists?query=:query} : search for the wishlist corresponding
     * to the query.
     *
     * @param query the query of the wishlist search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/wishlists")
    public ResponseEntity<List<WishlistDTO>> searchWishlists(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of Wishlists for query {}", query);
        Page<WishlistDTO> page = wishlistService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /user/wishlists} : get all the wishlists for the current user.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of wishlists in body.
     */
    @GetMapping("/user/wishlists")
    public ResponseEntity<Object> getUserWishlists() {
        log.debug("REST request to get all wishlists for current user");
        var userProfile = appDataUtil.getCurrentUserProfile();
        var wishlists = wishlistService.getUserWishlists(userProfile.getId());
        return AppHelperUtil.prepareSuccessResponse(Constants.HTTP_OK, wishlists);
    }

    /**
     * {@code POST  /user/wishlists} : Create a new wishlist for the current user.
     *
     * @param wishlistDTO the wishlistDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new wishlistDTO.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/user/wishlists")
    public ResponseEntity<Object> createUserWishlist(@Valid @RequestBody WishlistDTO wishlistDTO) throws URISyntaxException {
        log.debug("REST request to save Wishlist for current user : {}", wishlistDTO);
        if (wishlistDTO.getId() != null) {
            throw new BadRequestAlertException("A new wishlist cannot already have an ID", ENTITY_NAME, "idexists");
        }
        var userProfile = appDataUtil.getCurrentUserProfile();
        var result = wishlistService.createUserWishlist(wishlistDTO, userProfile.getId());
        return AppHelperUtil.prepareSuccessResponse(Constants.HTTP_CREATED, result);
    }

    /**
     * {@code GET  /user/wishlists/:id} : get the "id" wishlist for the current user.
     *
     * @param id the id of the wishlistDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the wishlistDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/user/wishlists/{id}")
    public ResponseEntity<Object> getUserWishlist(@PathVariable Long id) {
        log.debug("REST request to get Wishlist : {} for current user", id);
        var userProfile = appDataUtil.getCurrentUserProfile();
        Optional<WishlistDTO> wishlistDTO = wishlistService.getUserWishlist(userProfile.getId(), id);
        if (wishlistDTO.isPresent()) {
            return AppHelperUtil.prepareSuccessResponse(Constants.HTTP_OK, wishlistDTO.get());
        } else {
            return AppHelperUtil.prepareErrorResponse(Constants.HTTP_NOT_FOUND, Constants.NO_DATA_FOUND_MSG);
        }
    }

    /**
     * {@code PUT  /user/wishlists/:id} : Updates an existing wishlist for the current user.
     *
     * @param id the id of the wishlistDTO to save.
     * @param wishlistDTO the wishlistDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated wishlistDTO,
     * or with status {@code 400 (Bad Request)} if the wishlistDTO is not valid,
     * or with status {@code 404 (Not Found)} if the wishlistDTO is not found.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/user/wishlists/{id}")
    public ResponseEntity<Object> updateUserWishlist(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody WishlistDTO wishlistDTO
    ) throws URISyntaxException {
        log.debug("REST request to update Wishlist : {} for current user", id);
        if (wishlistDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, wishlistDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        var userProfile = appDataUtil.getCurrentUserProfile();
        Optional<WishlistDTO> result = wishlistService.updateUserWishlist(wishlistDTO, userProfile.getId());
        if (result.isPresent()) {
            return AppHelperUtil.prepareSuccessResponse(Constants.HTTP_OK, result.get());
        } else {
            return AppHelperUtil.prepareErrorResponse(Constants.HTTP_NOT_FOUND, Constants.NO_DATA_FOUND_MSG);
        }
    }

    /**
     * {@code DELETE  /user/wishlists/:id} : delete the "id" wishlist for the current user.
     *
     * @param id the id of the wishlistDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/user/wishlists/{id}")
    public ResponseEntity<Object> deleteUserWishlist(@PathVariable Long id) {
        log.debug("REST request to delete Wishlist : {} for current user", id);
        var userProfile = appDataUtil.getCurrentUserProfile();
        wishlistService.deleteUserWishlist(userProfile.getId(), id);
        return AppHelperUtil.prepareSuccessResponse(Constants.HTTP_OK, Constants.SUCCESS_MSG);
    }
}
