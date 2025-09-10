package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.repository.VendorAddressRepository;
import com.ecom.service.VendorAddressService;
import com.ecom.service.dto.VendorAddressDTO;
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
 * REST controller for managing {@link com.ecom.domain.VendorAddress}.
 */
@RestController
@RequestMapping("/api")
public class VendorAddressResource {

    private final Logger log = LoggerFactory.getLogger(VendorAddressResource.class);

    private static final String ENTITY_NAME = "vendorAddress";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final VendorAddressService vendorAddressService;

    private final VendorAddressRepository vendorAddressRepository;

    public VendorAddressResource(VendorAddressService vendorAddressService, VendorAddressRepository vendorAddressRepository) {
        this.vendorAddressService = vendorAddressService;
        this.vendorAddressRepository = vendorAddressRepository;
    }

    /**
     * {@code POST  /vendor-addresses} : Create a new vendorAddress.
     *
     * @param vendorAddressDTO the vendorAddressDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new vendorAddressDTO, or with status {@code 400 (Bad Request)} if the vendorAddress has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/vendor-addresses")
    public ResponseEntity<VendorAddressDTO> createVendorAddress(@Valid @RequestBody VendorAddressDTO vendorAddressDTO)
        throws URISyntaxException {
        log.debug("REST request to save VendorAddress : {}", vendorAddressDTO);
        if (vendorAddressDTO.getId() != null) {
            throw new BadRequestAlertException("A new vendorAddress cannot already have an ID", ENTITY_NAME, "idexists");
        }
        VendorAddressDTO result = vendorAddressService.save(vendorAddressDTO);
        return ResponseEntity
            .created(new URI("/api/vendor-addresses/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /vendor-addresses/:id} : Updates an existing vendorAddress.
     *
     * @param id the id of the vendorAddressDTO to save.
     * @param vendorAddressDTO the vendorAddressDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated vendorAddressDTO,
     * or with status {@code 400 (Bad Request)} if the vendorAddressDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the vendorAddressDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/vendor-addresses/{id}")
    public ResponseEntity<VendorAddressDTO> updateVendorAddress(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody VendorAddressDTO vendorAddressDTO
    ) throws URISyntaxException {
        log.debug("REST request to update VendorAddress : {}, {}", id, vendorAddressDTO);
        if (vendorAddressDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, vendorAddressDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!vendorAddressRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        VendorAddressDTO result = vendorAddressService.update(vendorAddressDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, vendorAddressDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /vendor-addresses/:id} : Partial updates given fields of an existing vendorAddress, field will ignore if it is null
     *
     * @param id the id of the vendorAddressDTO to save.
     * @param vendorAddressDTO the vendorAddressDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated vendorAddressDTO,
     * or with status {@code 400 (Bad Request)} if the vendorAddressDTO is not valid,
     * or with status {@code 404 (Not Found)} if the vendorAddressDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the vendorAddressDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/vendor-addresses/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<VendorAddressDTO> partialUpdateVendorAddress(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody VendorAddressDTO vendorAddressDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update VendorAddress partially : {}, {}", id, vendorAddressDTO);
        if (vendorAddressDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, vendorAddressDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!vendorAddressRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<VendorAddressDTO> result = vendorAddressService.partialUpdate(vendorAddressDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, vendorAddressDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /vendor-addresses} : get all the vendorAddresses.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of vendorAddresses in body.
     */
    @GetMapping("/vendor-addresses")
    public ResponseEntity<List<VendorAddressDTO>> getAllVendorAddresses(@org.springdoc.api.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of VendorAddresses");
        Page<VendorAddressDTO> page = vendorAddressService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /vendor-addresses/:id} : get the "id" vendorAddress.
     *
     * @param id the id of the vendorAddressDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the vendorAddressDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/vendor-addresses/{id}")
    public ResponseEntity<VendorAddressDTO> getVendorAddress(@PathVariable Long id) {
        log.debug("REST request to get VendorAddress : {}", id);
        Optional<VendorAddressDTO> vendorAddressDTO = vendorAddressService.findOne(id);
        return ResponseUtil.wrapOrNotFound(vendorAddressDTO);
    }

    /**
     * {@code DELETE  /vendor-addresses/:id} : delete the "id" vendorAddress.
     *
     * @param id the id of the vendorAddressDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/vendor-addresses/{id}")
    public ResponseEntity<Void> deleteVendorAddress(@PathVariable Long id) {
        log.debug("REST request to delete VendorAddress : {}", id);
        vendorAddressService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/vendor-addresses?query=:query} : search for the vendorAddress corresponding
     * to the query.
     *
     * @param query the query of the vendorAddress search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/vendor-addresses")
    public ResponseEntity<List<VendorAddressDTO>> searchVendorAddresses(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of VendorAddresses for query {}", query);
        Page<VendorAddressDTO> page = vendorAddressService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
