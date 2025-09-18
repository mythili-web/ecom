package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.config.Constants;
import com.ecom.repository.PaymentMethodTypeRepository;
import com.ecom.service.PaymentMethodTypeService;
import com.ecom.service.dto.PaymentMethodTypeDTO;
import com.ecom.service.dto.PaymentMethodTypeSimpleDTO;
import com.ecom.util.AppDataUtil;
import com.ecom.util.AppHelperUtil;
import com.ecom.web.rest.errors.BadRequestAlertException;
import com.sm.service.dto.ApiResponseDTO;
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
import org.springframework.beans.factory.annotation.Autowired;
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
 * REST controller for managing {@link com.ecom.domain.PaymentMethodType}.
 */
@RestController
@RequestMapping("/api")
public class PaymentMethodTypeResource {

    private final Logger log = LoggerFactory.getLogger(PaymentMethodTypeResource.class);

    private static final String ENTITY_NAME = "paymentMethodType";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final PaymentMethodTypeService paymentMethodTypeService;

    private final PaymentMethodTypeRepository paymentMethodTypeRepository;

    @Autowired
    private AppDataUtil appDataUtil;

    public PaymentMethodTypeResource(
        PaymentMethodTypeService paymentMethodTypeService,
        PaymentMethodTypeRepository paymentMethodTypeRepository
    ) {
        this.paymentMethodTypeService = paymentMethodTypeService;
        this.paymentMethodTypeRepository = paymentMethodTypeRepository;
    }

    /**
     * GET /countries/{countryId}/payment-method-types : Get active payment method types for a country.
     *
     * Conditions:
     * 1. Get the UserProfile by calling AppDataUtil.getCurrentUserProfile() to ensure authentication.
     * 2. Return active payment method types available in the given country.
     */
    @GetMapping("/countries/{countryId}/payment-method-types")
    public ResponseEntity<Object> getPaymentMethodTypesByCountry(@PathVariable Long countryId) {
        log.debug("REST request to get active PaymentMethodTypes for country : {}", countryId);

        // 1. Ensure authenticated and fetch profile (will throw if not authenticated)
        appDataUtil.getCurrentUserProfile();

        // 2. Fetch active payment method types for country via service
        List<PaymentMethodTypeSimpleDTO> methods = paymentMethodTypeService.findActiveByCountryIdSimple(countryId);

        return AppHelperUtil.prepareSuccessResponse(Constants.HTTP_OK, methods);
    }

    /**
     * {@code POST  /payment-method-types} : Create a new paymentMethodType.
     *
     * @param paymentMethodTypeDTO the paymentMethodTypeDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new paymentMethodTypeDTO, or with status {@code 400 (Bad Request)} if the paymentMethodType has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/payment-method-types")
    public ResponseEntity<PaymentMethodTypeDTO> createPaymentMethodType(@Valid @RequestBody PaymentMethodTypeDTO paymentMethodTypeDTO)
        throws URISyntaxException {
        log.debug("REST request to save PaymentMethodType : {}", paymentMethodTypeDTO);
        if (paymentMethodTypeDTO.getId() != null) {
            throw new BadRequestAlertException("A new paymentMethodType cannot already have an ID", ENTITY_NAME, "idexists");
        }
        PaymentMethodTypeDTO result = paymentMethodTypeService.save(paymentMethodTypeDTO);
        return ResponseEntity
            .created(new URI("/api/payment-method-types/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /payment-method-types/:id} : Updates an existing paymentMethodType.
     *
     * @param id the id of the paymentMethodTypeDTO to save.
     * @param paymentMethodTypeDTO the paymentMethodTypeDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated paymentMethodTypeDTO,
     * or with status {@code 400 (Bad Request)} if the paymentMethodTypeDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the paymentMethodTypeDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/payment-method-types/{id}")
    public ResponseEntity<PaymentMethodTypeDTO> updatePaymentMethodType(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody PaymentMethodTypeDTO paymentMethodTypeDTO
    ) throws URISyntaxException {
        log.debug("REST request to update PaymentMethodType : {}, {}", id, paymentMethodTypeDTO);
        if (paymentMethodTypeDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, paymentMethodTypeDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!paymentMethodTypeRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        PaymentMethodTypeDTO result = paymentMethodTypeService.update(paymentMethodTypeDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, paymentMethodTypeDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /payment-method-types/:id} : Partial updates given fields of an existing paymentMethodType, field will ignore if it is null
     *
     * @param id the id of the paymentMethodTypeDTO to save.
     * @param paymentMethodTypeDTO the paymentMethodTypeDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated paymentMethodTypeDTO,
     * or with status {@code 400 (Bad Request)} if the paymentMethodTypeDTO is not valid,
     * or with status {@code 404 (Not Found)} if the paymentMethodTypeDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the paymentMethodTypeDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/payment-method-types/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<PaymentMethodTypeDTO> partialUpdatePaymentMethodType(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody PaymentMethodTypeDTO paymentMethodTypeDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update PaymentMethodType partially : {}, {}", id, paymentMethodTypeDTO);
        if (paymentMethodTypeDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, paymentMethodTypeDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!paymentMethodTypeRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<PaymentMethodTypeDTO> result = paymentMethodTypeService.partialUpdate(paymentMethodTypeDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, paymentMethodTypeDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /payment-method-types} : get all the paymentMethodTypes.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of paymentMethodTypes in body.
     */
    @GetMapping("/payment-method-types")
    public ResponseEntity<List<PaymentMethodTypeDTO>> getAllPaymentMethodTypes(
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get a page of PaymentMethodTypes");
        Page<PaymentMethodTypeDTO> page = paymentMethodTypeService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /payment-method-types/:id} : get the "id" paymentMethodType.
     *
     * @param id the id of the paymentMethodTypeDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the paymentMethodTypeDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/payment-method-types/{id}")
    public ResponseEntity<PaymentMethodTypeDTO> getPaymentMethodType(@PathVariable Long id) {
        log.debug("REST request to get PaymentMethodType : {}", id);
        Optional<PaymentMethodTypeDTO> paymentMethodTypeDTO = paymentMethodTypeService.findOne(id);
        return ResponseUtil.wrapOrNotFound(paymentMethodTypeDTO);
    }

    /**
     * {@code DELETE  /payment-method-types/:id} : delete the "id" paymentMethodType.
     *
     * @param id the id of the paymentMethodTypeDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/payment-method-types/{id}")
    public ResponseEntity<Void> deletePaymentMethodType(@PathVariable Long id) {
        log.debug("REST request to delete PaymentMethodType : {}", id);
        paymentMethodTypeService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/payment-method-types?query=:query} : search for the paymentMethodType corresponding
     * to the query.
     *
     * @param query the query of the paymentMethodType search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/payment-method-types")
    public ResponseEntity<List<PaymentMethodTypeDTO>> searchPaymentMethodTypes(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of PaymentMethodTypes for query {}", query);
        Page<PaymentMethodTypeDTO> page = paymentMethodTypeService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
