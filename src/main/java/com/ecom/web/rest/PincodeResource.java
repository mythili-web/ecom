package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.config.Constants;
import com.ecom.domain.Pincode;
import com.ecom.repository.PincodeRepository;
import com.ecom.service.PincodeService;
import com.ecom.service.dto.PincodeDTO;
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
 * REST controller for managing {@link com.ecom.domain.Pincode}.
 */
@RestController
@RequestMapping("/api")
public class PincodeResource {

    private final Logger log = LoggerFactory.getLogger(PincodeResource.class);

    private static final String ENTITY_NAME = "pincode";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final PincodeService pincodeService;

    private final PincodeRepository pincodeRepository;

    public PincodeResource(PincodeService pincodeService, PincodeRepository pincodeRepository) {
        this.pincodeService = pincodeService;
        this.pincodeRepository = pincodeRepository;
    }

    /**
     * {@code POST  /pincodes} : Create a new pincode.
     *
     * @param pincodeDTO the pincodeDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new pincodeDTO, or with status {@code 400 (Bad Request)} if the pincode has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/pincodes")
    public ResponseEntity<PincodeDTO> createPincode(@Valid @RequestBody PincodeDTO pincodeDTO) throws URISyntaxException {
        log.debug("REST request to save Pincode : {}", pincodeDTO);
        if (pincodeDTO.getId() != null) {
            throw new BadRequestAlertException("A new pincode cannot already have an ID", ENTITY_NAME, "idexists");
        }
        PincodeDTO result = pincodeService.save(pincodeDTO);
        return ResponseEntity
            .created(new URI("/api/pincodes/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /pincodes/:id} : Updates an existing pincode.
     *
     * @param id the id of the pincodeDTO to save.
     * @param pincodeDTO the pincodeDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated pincodeDTO,
     * or with status {@code 400 (Bad Request)} if the pincodeDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the pincodeDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/pincodes/{id}")
    public ResponseEntity<PincodeDTO> updatePincode(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody PincodeDTO pincodeDTO
    ) throws URISyntaxException {
        log.debug("REST request to update Pincode : {}, {}", id, pincodeDTO);
        if (pincodeDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, pincodeDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!pincodeRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        PincodeDTO result = pincodeService.update(pincodeDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, pincodeDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /pincodes/:id} : Partial updates given fields of an existing pincode, field will ignore if it is null
     *
     * @param id the id of the pincodeDTO to save.
     * @param pincodeDTO the pincodeDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated pincodeDTO,
     * or with status {@code 400 (Bad Request)} if the pincodeDTO is not valid,
     * or with status {@code 404 (Not Found)} if the pincodeDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the pincodeDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/pincodes/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<PincodeDTO> partialUpdatePincode(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody PincodeDTO pincodeDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update Pincode partially : {}, {}", id, pincodeDTO);
        if (pincodeDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, pincodeDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!pincodeRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<PincodeDTO> result = pincodeService.partialUpdate(pincodeDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, pincodeDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /pincodes} : get all the pincodes.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of pincodes in body.
     */
    @GetMapping("/pincodes")
    public ResponseEntity<List<PincodeDTO>> getAllPincodes(@org.springdoc.api.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of Pincodes");
        Page<PincodeDTO> page = pincodeService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /pincodes/:id} : get the "id" pincode.
     *
     * @param id the id of the pincodeDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the pincodeDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/pincodes/{id}")
    public ResponseEntity<PincodeDTO> getPincode(@PathVariable Long id) {
        log.debug("REST request to get Pincode : {}", id);
        Optional<PincodeDTO> pincodeDTO = pincodeService.findOne(id);
        return ResponseUtil.wrapOrNotFound(pincodeDTO);
    }

    /**
     * {@code DELETE  /pincodes/:id} : delete the "id" pincode.
     *
     * @param id the id of the pincodeDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/pincodes/{id}")
    public ResponseEntity<Void> deletePincode(@PathVariable Long id) {
        log.debug("REST request to delete Pincode : {}", id);
        pincodeService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/pincodes?query=:query} : search for the pincode corresponding
     * to the query.
     *
     * @param query the query of the pincode search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/pincodes")
    public ResponseEntity<List<PincodeDTO>> searchPincodes(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of Pincodes for query {}", query);
        Page<PincodeDTO> page = pincodeService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    @GetMapping("/check/delivery-available/{code}")
    public ResponseEntity<Object> checkDeliveryAvailable(@PathVariable(required = true, name = "code") String code) {
        return AppHelperUtil.prepareSuccessResponse(Constants.HTTP_OK, pincodeService.checkDeliveryAvailable(code));
    }
}
