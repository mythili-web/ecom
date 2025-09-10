package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.repository.GiftCardRepository;
import com.ecom.service.GiftCardQueryService;
import com.ecom.service.GiftCardService;
import com.ecom.service.criteria.GiftCardCriteria;
import com.ecom.service.dto.GiftCardDTO;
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
 * REST controller for managing {@link com.ecom.domain.GiftCard}.
 */
@RestController
@RequestMapping("/api")
public class GiftCardResource {

    private final Logger log = LoggerFactory.getLogger(GiftCardResource.class);

    private static final String ENTITY_NAME = "giftCard";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final GiftCardService giftCardService;

    private final GiftCardRepository giftCardRepository;

    private final GiftCardQueryService giftCardQueryService;

    public GiftCardResource(
        GiftCardService giftCardService,
        GiftCardRepository giftCardRepository,
        GiftCardQueryService giftCardQueryService
    ) {
        this.giftCardService = giftCardService;
        this.giftCardRepository = giftCardRepository;
        this.giftCardQueryService = giftCardQueryService;
    }

    /**
     * {@code POST  /gift-cards} : Create a new giftCard.
     *
     * @param giftCardDTO the giftCardDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new giftCardDTO, or with status {@code 400 (Bad Request)} if the giftCard has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/gift-cards")
    public ResponseEntity<GiftCardDTO> createGiftCard(@Valid @RequestBody GiftCardDTO giftCardDTO) throws URISyntaxException {
        log.debug("REST request to save GiftCard : {}", giftCardDTO);
        if (giftCardDTO.getId() != null) {
            throw new BadRequestAlertException("A new giftCard cannot already have an ID", ENTITY_NAME, "idexists");
        }
        GiftCardDTO result = giftCardService.save(giftCardDTO);
        return ResponseEntity
            .created(new URI("/api/gift-cards/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /gift-cards/:id} : Updates an existing giftCard.
     *
     * @param id the id of the giftCardDTO to save.
     * @param giftCardDTO the giftCardDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated giftCardDTO,
     * or with status {@code 400 (Bad Request)} if the giftCardDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the giftCardDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/gift-cards/{id}")
    public ResponseEntity<GiftCardDTO> updateGiftCard(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody GiftCardDTO giftCardDTO
    ) throws URISyntaxException {
        log.debug("REST request to update GiftCard : {}, {}", id, giftCardDTO);
        if (giftCardDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, giftCardDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!giftCardRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        GiftCardDTO result = giftCardService.update(giftCardDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, giftCardDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /gift-cards/:id} : Partial updates given fields of an existing giftCard, field will ignore if it is null
     *
     * @param id the id of the giftCardDTO to save.
     * @param giftCardDTO the giftCardDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated giftCardDTO,
     * or with status {@code 400 (Bad Request)} if the giftCardDTO is not valid,
     * or with status {@code 404 (Not Found)} if the giftCardDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the giftCardDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/gift-cards/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<GiftCardDTO> partialUpdateGiftCard(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody GiftCardDTO giftCardDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update GiftCard partially : {}, {}", id, giftCardDTO);
        if (giftCardDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, giftCardDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!giftCardRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<GiftCardDTO> result = giftCardService.partialUpdate(giftCardDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, giftCardDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /gift-cards} : get all the giftCards.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of giftCards in body.
     */
    @GetMapping("/gift-cards")
    public ResponseEntity<List<GiftCardDTO>> getAllGiftCards(
        GiftCardCriteria criteria,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get GiftCards by criteria: {}", criteria);
        Page<GiftCardDTO> page = giftCardQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /gift-cards/count} : count all the giftCards.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/gift-cards/count")
    public ResponseEntity<Long> countGiftCards(GiftCardCriteria criteria) {
        log.debug("REST request to count GiftCards by criteria: {}", criteria);
        return ResponseEntity.ok().body(giftCardQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /gift-cards/:id} : get the "id" giftCard.
     *
     * @param id the id of the giftCardDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the giftCardDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/gift-cards/{id}")
    public ResponseEntity<GiftCardDTO> getGiftCard(@PathVariable Long id) {
        log.debug("REST request to get GiftCard : {}", id);
        Optional<GiftCardDTO> giftCardDTO = giftCardService.findOne(id);
        return ResponseUtil.wrapOrNotFound(giftCardDTO);
    }

    /**
     * {@code DELETE  /gift-cards/:id} : delete the "id" giftCard.
     *
     * @param id the id of the giftCardDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/gift-cards/{id}")
    public ResponseEntity<Void> deleteGiftCard(@PathVariable Long id) {
        log.debug("REST request to delete GiftCard : {}", id);
        giftCardService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/gift-cards?query=:query} : search for the giftCard corresponding
     * to the query.
     *
     * @param query the query of the giftCard search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/gift-cards")
    public ResponseEntity<List<GiftCardDTO>> searchGiftCards(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of GiftCards for query {}", query);
        Page<GiftCardDTO> page = giftCardService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
