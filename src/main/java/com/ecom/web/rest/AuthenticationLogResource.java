package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.repository.AuthenticationLogRepository;
import com.ecom.service.AuthenticationLogService;
import com.ecom.service.dto.AuthenticationLogDTO;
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
 * REST controller for managing {@link com.ecom.domain.AuthenticationLog}.
 */
@RestController
@RequestMapping("/api")
public class AuthenticationLogResource {

    private final Logger log = LoggerFactory.getLogger(AuthenticationLogResource.class);

    private static final String ENTITY_NAME = "authenticationLog";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final AuthenticationLogService authenticationLogService;

    private final AuthenticationLogRepository authenticationLogRepository;

    public AuthenticationLogResource(
        AuthenticationLogService authenticationLogService,
        AuthenticationLogRepository authenticationLogRepository
    ) {
        this.authenticationLogService = authenticationLogService;
        this.authenticationLogRepository = authenticationLogRepository;
    }

    /**
     * {@code POST  /authentication-logs} : Create a new authenticationLog.
     *
     * @param authenticationLogDTO the authenticationLogDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new authenticationLogDTO, or with status {@code 400 (Bad Request)} if the authenticationLog has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/authentication-logs")
    public ResponseEntity<AuthenticationLogDTO> createAuthenticationLog(@Valid @RequestBody AuthenticationLogDTO authenticationLogDTO)
        throws URISyntaxException {
        log.debug("REST request to save AuthenticationLog : {}", authenticationLogDTO);
        if (authenticationLogDTO.getId() != null) {
            throw new BadRequestAlertException("A new authenticationLog cannot already have an ID", ENTITY_NAME, "idexists");
        }
        AuthenticationLogDTO result = authenticationLogService.save(authenticationLogDTO);
        return ResponseEntity
            .created(new URI("/api/authentication-logs/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /authentication-logs/:id} : Updates an existing authenticationLog.
     *
     * @param id the id of the authenticationLogDTO to save.
     * @param authenticationLogDTO the authenticationLogDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated authenticationLogDTO,
     * or with status {@code 400 (Bad Request)} if the authenticationLogDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the authenticationLogDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/authentication-logs/{id}")
    public ResponseEntity<AuthenticationLogDTO> updateAuthenticationLog(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody AuthenticationLogDTO authenticationLogDTO
    ) throws URISyntaxException {
        log.debug("REST request to update AuthenticationLog : {}, {}", id, authenticationLogDTO);
        if (authenticationLogDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, authenticationLogDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!authenticationLogRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        AuthenticationLogDTO result = authenticationLogService.update(authenticationLogDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, authenticationLogDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /authentication-logs/:id} : Partial updates given fields of an existing authenticationLog, field will ignore if it is null
     *
     * @param id the id of the authenticationLogDTO to save.
     * @param authenticationLogDTO the authenticationLogDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated authenticationLogDTO,
     * or with status {@code 400 (Bad Request)} if the authenticationLogDTO is not valid,
     * or with status {@code 404 (Not Found)} if the authenticationLogDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the authenticationLogDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/authentication-logs/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<AuthenticationLogDTO> partialUpdateAuthenticationLog(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody AuthenticationLogDTO authenticationLogDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update AuthenticationLog partially : {}, {}", id, authenticationLogDTO);
        if (authenticationLogDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, authenticationLogDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!authenticationLogRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<AuthenticationLogDTO> result = authenticationLogService.partialUpdate(authenticationLogDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, authenticationLogDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /authentication-logs} : get all the authenticationLogs.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of authenticationLogs in body.
     */
    @GetMapping("/authentication-logs")
    public ResponseEntity<List<AuthenticationLogDTO>> getAllAuthenticationLogs(
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get a page of AuthenticationLogs");
        Page<AuthenticationLogDTO> page = authenticationLogService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /authentication-logs/:id} : get the "id" authenticationLog.
     *
     * @param id the id of the authenticationLogDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the authenticationLogDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/authentication-logs/{id}")
    public ResponseEntity<AuthenticationLogDTO> getAuthenticationLog(@PathVariable Long id) {
        log.debug("REST request to get AuthenticationLog : {}", id);
        Optional<AuthenticationLogDTO> authenticationLogDTO = authenticationLogService.findOne(id);
        return ResponseUtil.wrapOrNotFound(authenticationLogDTO);
    }

    /**
     * {@code DELETE  /authentication-logs/:id} : delete the "id" authenticationLog.
     *
     * @param id the id of the authenticationLogDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/authentication-logs/{id}")
    public ResponseEntity<Void> deleteAuthenticationLog(@PathVariable Long id) {
        log.debug("REST request to delete AuthenticationLog : {}", id);
        authenticationLogService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/authentication-logs?query=:query} : search for the authenticationLog corresponding
     * to the query.
     *
     * @param query the query of the authenticationLog search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/authentication-logs")
    public ResponseEntity<List<AuthenticationLogDTO>> searchAuthenticationLogs(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of AuthenticationLogs for query {}", query);
        Page<AuthenticationLogDTO> page = authenticationLogService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }
}
