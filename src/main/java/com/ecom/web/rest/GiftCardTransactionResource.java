package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.repository.GiftCardTransactionRepository;
import com.ecom.service.GiftCardTransactionService;
import com.ecom.service.dto.GiftCardTransactionDTO;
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
 * REST controller for managing {@link com.ecom.domain.GiftCardTransaction}.
 */
@RestController
@RequestMapping("/api")
public class GiftCardTransactionResource {

    private final Logger log = LoggerFactory.getLogger(GiftCardTransactionResource.class);

    private static final String ENTITY_NAME = "giftCardTransaction";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final GiftCardTransactionService giftCardTransactionService;

    private final GiftCardTransactionRepository giftCardTransactionRepository;

    public GiftCardTransactionResource(
        GiftCardTransactionService giftCardTransactionService,
        GiftCardTransactionRepository giftCardTransactionRepository
    ) {
        this.giftCardTransactionService = giftCardTransactionService;
        this.giftCardTransactionRepository = giftCardTransactionRepository;
    }

    /**
     * {@code POST  /gift-card-transactions} : Create a new giftCardTransaction.
     *
     * @param giftCardTransactionDTO the giftCardTransactionDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new giftCardTransactionDTO, or with status {@code 400 (Bad Request)} if the giftCardTransaction has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/gift-card-transactions")
    public ResponseEntity<GiftCardTransactionDTO> createGiftCardTransaction(
        @Valid @RequestBody GiftCardTransactionDTO giftCardTransactionDTO
    ) throws URISyntaxException {
        log.debug("REST request to save GiftCardTransaction : {}", giftCardTransactionDTO);
        if (giftCardTransactionDTO.getId() != null) {
            throw new BadRequestAlertException("A new giftCardTransaction cannot already have an ID", ENTITY_NAME, "idexists");
        }
        GiftCardTransactionDTO result = giftCardTransactionService.save(giftCardTransactionDTO);
        return ResponseEntity
            .created(new URI("/api/gift-card-transactions/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /gift-card-transactions/:id} : Updates an existing giftCardTransaction.
     *
     * @param id the id of the giftCardTransactionDTO to save.
     * @param giftCardTransactionDTO the giftCardTransactionDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated giftCardTransactionDTO,
     * or with status {@code 400 (Bad Request)} if the giftCardTransactionDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the giftCardTransactionDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/gift-card-transactions/{id}")
    public ResponseEntity<GiftCardTransactionDTO> updateGiftCardTransaction(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody GiftCardTransactionDTO giftCardTransactionDTO
    ) throws URISyntaxException {
        log.debug("REST request to update GiftCardTransaction : {}, {}", id, giftCardTransactionDTO);
        if (giftCardTransactionDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, giftCardTransactionDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!giftCardTransactionRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        GiftCardTransactionDTO result = giftCardTransactionService.update(giftCardTransactionDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, giftCardTransactionDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /gift-card-transactions/:id} : Partial updates given fields of an existing giftCardTransaction, field will ignore if it is null
     *
     * @param id the id of the giftCardTransactionDTO to save.
     * @param giftCardTransactionDTO the giftCardTransactionDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated giftCardTransactionDTO,
     * or with status {@code 400 (Bad Request)} if the giftCardTransactionDTO is not valid,
     * or with status {@code 404 (Not Found)} if the giftCardTransactionDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the giftCardTransactionDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/gift-card-transactions/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<GiftCardTransactionDTO> partialUpdateGiftCardTransaction(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody GiftCardTransactionDTO giftCardTransactionDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update GiftCardTransaction partially : {}, {}", id, giftCardTransactionDTO);
        if (giftCardTransactionDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, giftCardTransactionDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!giftCardTransactionRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<GiftCardTransactionDTO> result = giftCardTransactionService.partialUpdate(giftCardTransactionDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, giftCardTransactionDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /gift-card-transactions} : get all the giftCardTransactions.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of giftCardTransactions in body.
     */
    @GetMapping("/gift-card-transactions")
    public ResponseEntity<List<GiftCardTransactionDTO>> getAllGiftCardTransactions(
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get a page of GiftCardTransactions");
        Page<GiftCardTransactionDTO> page = giftCardTransactionService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /gift-card-transactions/:id} : get the "id" giftCardTransaction.
     *
     * @param id the id of the giftCardTransactionDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the giftCardTransactionDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/gift-card-transactions/{id}")
    public ResponseEntity<GiftCardTransactionDTO> getGiftCardTransaction(@PathVariable Long id) {
        log.debug("REST request to get GiftCardTransaction : {}", id);
        Optional<GiftCardTransactionDTO> giftCardTransactionDTO = giftCardTransactionService.findOne(id);
        return ResponseUtil.wrapOrNotFound(giftCardTransactionDTO);
    }

    /**
     * {@code DELETE  /gift-card-transactions/:id} : delete the "id" giftCardTransaction.
     *
     * @param id the id of the giftCardTransactionDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/gift-card-transactions/{id}")
    public ResponseEntity<Void> deleteGiftCardTransaction(@PathVariable Long id) {
        log.debug("REST request to delete GiftCardTransaction : {}", id);
        giftCardTransactionService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/gift-card-transactions?query=:query} : search for the giftCardTransaction corresponding
     * to the query.
     *
     * @param query the query of the giftCardTransaction search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/gift-card-transactions")
    public ResponseEntity<List<GiftCardTransactionDTO>> searchGiftCardTransactions(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of GiftCardTransactions for query {}", query);
        Page<GiftCardTransactionDTO> page = giftCardTransactionService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
