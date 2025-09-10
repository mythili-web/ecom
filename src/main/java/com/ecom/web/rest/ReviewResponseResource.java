package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.repository.ReviewResponseRepository;
import com.ecom.service.ReviewResponseService;
import com.ecom.service.dto.ReviewResponseDTO;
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
 * REST controller for managing {@link com.ecom.domain.ReviewResponse}.
 */
@RestController
@RequestMapping("/api")
public class ReviewResponseResource {

    private final Logger log = LoggerFactory.getLogger(ReviewResponseResource.class);

    private static final String ENTITY_NAME = "reviewResponse";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final ReviewResponseService reviewResponseService;

    private final ReviewResponseRepository reviewResponseRepository;

    public ReviewResponseResource(ReviewResponseService reviewResponseService, ReviewResponseRepository reviewResponseRepository) {
        this.reviewResponseService = reviewResponseService;
        this.reviewResponseRepository = reviewResponseRepository;
    }

    /**
     * {@code POST  /review-responses} : Create a new reviewResponse.
     *
     * @param reviewResponseDTO the reviewResponseDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new reviewResponseDTO, or with status {@code 400 (Bad Request)} if the reviewResponse has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/review-responses")
    public ResponseEntity<ReviewResponseDTO> createReviewResponse(@Valid @RequestBody ReviewResponseDTO reviewResponseDTO)
        throws URISyntaxException {
        log.debug("REST request to save ReviewResponse : {}", reviewResponseDTO);
        if (reviewResponseDTO.getId() != null) {
            throw new BadRequestAlertException("A new reviewResponse cannot already have an ID", ENTITY_NAME, "idexists");
        }
        ReviewResponseDTO result = reviewResponseService.save(reviewResponseDTO);
        return ResponseEntity
            .created(new URI("/api/review-responses/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /review-responses/:id} : Updates an existing reviewResponse.
     *
     * @param id the id of the reviewResponseDTO to save.
     * @param reviewResponseDTO the reviewResponseDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated reviewResponseDTO,
     * or with status {@code 400 (Bad Request)} if the reviewResponseDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the reviewResponseDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/review-responses/{id}")
    public ResponseEntity<ReviewResponseDTO> updateReviewResponse(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ReviewResponseDTO reviewResponseDTO
    ) throws URISyntaxException {
        log.debug("REST request to update ReviewResponse : {}, {}", id, reviewResponseDTO);
        if (reviewResponseDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, reviewResponseDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!reviewResponseRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        ReviewResponseDTO result = reviewResponseService.update(reviewResponseDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, reviewResponseDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /review-responses/:id} : Partial updates given fields of an existing reviewResponse, field will ignore if it is null
     *
     * @param id the id of the reviewResponseDTO to save.
     * @param reviewResponseDTO the reviewResponseDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated reviewResponseDTO,
     * or with status {@code 400 (Bad Request)} if the reviewResponseDTO is not valid,
     * or with status {@code 404 (Not Found)} if the reviewResponseDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the reviewResponseDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/review-responses/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ReviewResponseDTO> partialUpdateReviewResponse(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ReviewResponseDTO reviewResponseDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update ReviewResponse partially : {}, {}", id, reviewResponseDTO);
        if (reviewResponseDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, reviewResponseDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!reviewResponseRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ReviewResponseDTO> result = reviewResponseService.partialUpdate(reviewResponseDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, reviewResponseDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /review-responses} : get all the reviewResponses.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of reviewResponses in body.
     */
    @GetMapping("/review-responses")
    public ResponseEntity<List<ReviewResponseDTO>> getAllReviewResponses(@org.springdoc.api.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of ReviewResponses");
        Page<ReviewResponseDTO> page = reviewResponseService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /review-responses/:id} : get the "id" reviewResponse.
     *
     * @param id the id of the reviewResponseDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the reviewResponseDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/review-responses/{id}")
    public ResponseEntity<ReviewResponseDTO> getReviewResponse(@PathVariable Long id) {
        log.debug("REST request to get ReviewResponse : {}", id);
        Optional<ReviewResponseDTO> reviewResponseDTO = reviewResponseService.findOne(id);
        return ResponseUtil.wrapOrNotFound(reviewResponseDTO);
    }

    /**
     * {@code DELETE  /review-responses/:id} : delete the "id" reviewResponse.
     *
     * @param id the id of the reviewResponseDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/review-responses/{id}")
    public ResponseEntity<Void> deleteReviewResponse(@PathVariable Long id) {
        log.debug("REST request to delete ReviewResponse : {}", id);
        reviewResponseService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/review-responses?query=:query} : search for the reviewResponse corresponding
     * to the query.
     *
     * @param query the query of the reviewResponse search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/review-responses")
    public ResponseEntity<List<ReviewResponseDTO>> searchReviewResponses(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of ReviewResponses for query {}", query);
        Page<ReviewResponseDTO> page = reviewResponseService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
