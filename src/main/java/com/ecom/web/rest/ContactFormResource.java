package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.repository.ContactFormRepository;
import com.ecom.service.ContactFormService;
import com.ecom.service.dto.ContactFormDTO;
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
 * REST controller for managing {@link com.ecom.domain.ContactForm}.
 */
@RestController
@RequestMapping("/api")
public class ContactFormResource {

    private final Logger log = LoggerFactory.getLogger(ContactFormResource.class);

    private static final String ENTITY_NAME = "contactForm";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final ContactFormService contactFormService;

    private final ContactFormRepository contactFormRepository;

    public ContactFormResource(ContactFormService contactFormService, ContactFormRepository contactFormRepository) {
        this.contactFormService = contactFormService;
        this.contactFormRepository = contactFormRepository;
    }

    /**
     * {@code POST  /contact-forms} : Create a new contactForm.
     *
     * @param contactFormDTO the contactFormDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new contactFormDTO, or with status {@code 400 (Bad Request)} if the contactForm has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/contact-forms")
    public ResponseEntity<ContactFormDTO> createContactForm(@Valid @RequestBody ContactFormDTO contactFormDTO) throws URISyntaxException {
        log.debug("REST request to save ContactForm : {}", contactFormDTO);
        if (contactFormDTO.getId() != null) {
            throw new BadRequestAlertException("A new contactForm cannot already have an ID", ENTITY_NAME, "idexists");
        }
        ContactFormDTO result = contactFormService.save(contactFormDTO);
        return ResponseEntity
            .created(new URI("/api/contact-forms/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /contact-forms/:id} : Updates an existing contactForm.
     *
     * @param id the id of the contactFormDTO to save.
     * @param contactFormDTO the contactFormDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated contactFormDTO,
     * or with status {@code 400 (Bad Request)} if the contactFormDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the contactFormDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/contact-forms/{id}")
    public ResponseEntity<ContactFormDTO> updateContactForm(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ContactFormDTO contactFormDTO
    ) throws URISyntaxException {
        log.debug("REST request to update ContactForm : {}, {}", id, contactFormDTO);
        if (contactFormDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, contactFormDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!contactFormRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        ContactFormDTO result = contactFormService.update(contactFormDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, contactFormDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /contact-forms/:id} : Partial updates given fields of an existing contactForm, field will ignore if it is null
     *
     * @param id the id of the contactFormDTO to save.
     * @param contactFormDTO the contactFormDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated contactFormDTO,
     * or with status {@code 400 (Bad Request)} if the contactFormDTO is not valid,
     * or with status {@code 404 (Not Found)} if the contactFormDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the contactFormDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/contact-forms/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ContactFormDTO> partialUpdateContactForm(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ContactFormDTO contactFormDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update ContactForm partially : {}, {}", id, contactFormDTO);
        if (contactFormDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, contactFormDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!contactFormRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ContactFormDTO> result = contactFormService.partialUpdate(contactFormDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, contactFormDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /contact-forms} : get all the contactForms.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of contactForms in body.
     */
    @GetMapping("/contact-forms")
    public ResponseEntity<List<ContactFormDTO>> getAllContactForms(@org.springdoc.api.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of ContactForms");
        Page<ContactFormDTO> page = contactFormService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /contact-forms/:id} : get the "id" contactForm.
     *
     * @param id the id of the contactFormDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the contactFormDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/contact-forms/{id}")
    public ResponseEntity<ContactFormDTO> getContactForm(@PathVariable Long id) {
        log.debug("REST request to get ContactForm : {}", id);
        Optional<ContactFormDTO> contactFormDTO = contactFormService.findOne(id);
        return ResponseUtil.wrapOrNotFound(contactFormDTO);
    }

    /**
     * {@code DELETE  /contact-forms/:id} : delete the "id" contactForm.
     *
     * @param id the id of the contactFormDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/contact-forms/{id}")
    public ResponseEntity<Void> deleteContactForm(@PathVariable Long id) {
        log.debug("REST request to delete ContactForm : {}", id);
        contactFormService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/contact-forms?query=:query} : search for the contactForm corresponding
     * to the query.
     *
     * @param query the query of the contactForm search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/contact-forms")
    public ResponseEntity<List<ContactFormDTO>> searchContactForms(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of ContactForms for query {}", query);
        Page<ContactFormDTO> page = contactFormService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
