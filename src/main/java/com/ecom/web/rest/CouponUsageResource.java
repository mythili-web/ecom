package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.repository.CouponUsageRepository;
import com.ecom.service.CouponUsageService;
import com.ecom.service.dto.CouponUsageDTO;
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
 * REST controller for managing {@link com.ecom.domain.CouponUsage}.
 */
@RestController
@RequestMapping("/api")
public class CouponUsageResource {

    private final Logger log = LoggerFactory.getLogger(CouponUsageResource.class);

    private static final String ENTITY_NAME = "couponUsage";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final CouponUsageService couponUsageService;

    private final CouponUsageRepository couponUsageRepository;

    public CouponUsageResource(CouponUsageService couponUsageService, CouponUsageRepository couponUsageRepository) {
        this.couponUsageService = couponUsageService;
        this.couponUsageRepository = couponUsageRepository;
    }

    /**
     * {@code POST  /coupon-usages} : Create a new couponUsage.
     *
     * @param couponUsageDTO the couponUsageDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new couponUsageDTO, or with status {@code 400 (Bad Request)} if the couponUsage has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/coupon-usages")
    public ResponseEntity<CouponUsageDTO> createCouponUsage(@Valid @RequestBody CouponUsageDTO couponUsageDTO) throws URISyntaxException {
        log.debug("REST request to save CouponUsage : {}", couponUsageDTO);
        if (couponUsageDTO.getId() != null) {
            throw new BadRequestAlertException("A new couponUsage cannot already have an ID", ENTITY_NAME, "idexists");
        }
        CouponUsageDTO result = couponUsageService.save(couponUsageDTO);
        return ResponseEntity
            .created(new URI("/api/coupon-usages/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /coupon-usages/:id} : Updates an existing couponUsage.
     *
     * @param id the id of the couponUsageDTO to save.
     * @param couponUsageDTO the couponUsageDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated couponUsageDTO,
     * or with status {@code 400 (Bad Request)} if the couponUsageDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the couponUsageDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/coupon-usages/{id}")
    public ResponseEntity<CouponUsageDTO> updateCouponUsage(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody CouponUsageDTO couponUsageDTO
    ) throws URISyntaxException {
        log.debug("REST request to update CouponUsage : {}, {}", id, couponUsageDTO);
        if (couponUsageDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, couponUsageDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!couponUsageRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        CouponUsageDTO result = couponUsageService.update(couponUsageDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, couponUsageDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /coupon-usages/:id} : Partial updates given fields of an existing couponUsage, field will ignore if it is null
     *
     * @param id the id of the couponUsageDTO to save.
     * @param couponUsageDTO the couponUsageDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated couponUsageDTO,
     * or with status {@code 400 (Bad Request)} if the couponUsageDTO is not valid,
     * or with status {@code 404 (Not Found)} if the couponUsageDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the couponUsageDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/coupon-usages/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<CouponUsageDTO> partialUpdateCouponUsage(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody CouponUsageDTO couponUsageDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update CouponUsage partially : {}, {}", id, couponUsageDTO);
        if (couponUsageDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, couponUsageDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!couponUsageRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<CouponUsageDTO> result = couponUsageService.partialUpdate(couponUsageDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, couponUsageDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /coupon-usages} : get all the couponUsages.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of couponUsages in body.
     */
    @GetMapping("/coupon-usages")
    public ResponseEntity<List<CouponUsageDTO>> getAllCouponUsages(@org.springdoc.api.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of CouponUsages");
        Page<CouponUsageDTO> page = couponUsageService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /coupon-usages/:id} : get the "id" couponUsage.
     *
     * @param id the id of the couponUsageDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the couponUsageDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/coupon-usages/{id}")
    public ResponseEntity<CouponUsageDTO> getCouponUsage(@PathVariable Long id) {
        log.debug("REST request to get CouponUsage : {}", id);
        Optional<CouponUsageDTO> couponUsageDTO = couponUsageService.findOne(id);
        return ResponseUtil.wrapOrNotFound(couponUsageDTO);
    }

    /**
     * {@code DELETE  /coupon-usages/:id} : delete the "id" couponUsage.
     *
     * @param id the id of the couponUsageDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/coupon-usages/{id}")
    public ResponseEntity<Void> deleteCouponUsage(@PathVariable Long id) {
        log.debug("REST request to delete CouponUsage : {}", id);
        couponUsageService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/coupon-usages?query=:query} : search for the couponUsage corresponding
     * to the query.
     *
     * @param query the query of the couponUsage search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/coupon-usages")
    public ResponseEntity<List<CouponUsageDTO>> searchCouponUsages(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of CouponUsages for query {}", query);
        Page<CouponUsageDTO> page = couponUsageService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
