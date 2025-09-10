package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.NotificationTemplate;
import com.ecom.repository.NotificationTemplateRepository;
import com.ecom.repository.search.NotificationTemplateSearchRepository;
import com.ecom.web.rest.errors.BadRequestAlertException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.ecom.domain.NotificationTemplate}.
 */
@RestController
@RequestMapping("/api")
@Transactional
public class NotificationTemplateResource {

    private final Logger log = LoggerFactory.getLogger(NotificationTemplateResource.class);

    private static final String ENTITY_NAME = "notificationTemplate";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final NotificationTemplateRepository notificationTemplateRepository;

    private final NotificationTemplateSearchRepository notificationTemplateSearchRepository;

    public NotificationTemplateResource(
        NotificationTemplateRepository notificationTemplateRepository,
        NotificationTemplateSearchRepository notificationTemplateSearchRepository
    ) {
        this.notificationTemplateRepository = notificationTemplateRepository;
        this.notificationTemplateSearchRepository = notificationTemplateSearchRepository;
    }

    /**
     * {@code POST  /notification-templates} : Create a new notificationTemplate.
     *
     * @param notificationTemplate the notificationTemplate to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new notificationTemplate, or with status {@code 400 (Bad Request)} if the notificationTemplate has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/notification-templates")
    public ResponseEntity<NotificationTemplate> createNotificationTemplate(@Valid @RequestBody NotificationTemplate notificationTemplate)
        throws URISyntaxException {
        log.debug("REST request to save NotificationTemplate : {}", notificationTemplate);
        if (notificationTemplate.getId() != null) {
            throw new BadRequestAlertException("A new notificationTemplate cannot already have an ID", ENTITY_NAME, "idexists");
        }
        NotificationTemplate result = notificationTemplateRepository.save(notificationTemplate);
        notificationTemplateSearchRepository.index(result);
        return ResponseEntity
            .created(new URI("/api/notification-templates/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /notification-templates/:id} : Updates an existing notificationTemplate.
     *
     * @param id the id of the notificationTemplate to save.
     * @param notificationTemplate the notificationTemplate to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated notificationTemplate,
     * or with status {@code 400 (Bad Request)} if the notificationTemplate is not valid,
     * or with status {@code 500 (Internal Server Error)} if the notificationTemplate couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/notification-templates/{id}")
    public ResponseEntity<NotificationTemplate> updateNotificationTemplate(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody NotificationTemplate notificationTemplate
    ) throws URISyntaxException {
        log.debug("REST request to update NotificationTemplate : {}, {}", id, notificationTemplate);
        if (notificationTemplate.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, notificationTemplate.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!notificationTemplateRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        NotificationTemplate result = notificationTemplateRepository.save(notificationTemplate);
        notificationTemplateSearchRepository.index(result);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, notificationTemplate.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /notification-templates/:id} : Partial updates given fields of an existing notificationTemplate, field will ignore if it is null
     *
     * @param id the id of the notificationTemplate to save.
     * @param notificationTemplate the notificationTemplate to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated notificationTemplate,
     * or with status {@code 400 (Bad Request)} if the notificationTemplate is not valid,
     * or with status {@code 404 (Not Found)} if the notificationTemplate is not found,
     * or with status {@code 500 (Internal Server Error)} if the notificationTemplate couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/notification-templates/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<NotificationTemplate> partialUpdateNotificationTemplate(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody NotificationTemplate notificationTemplate
    ) throws URISyntaxException {
        log.debug("REST request to partial update NotificationTemplate partially : {}, {}", id, notificationTemplate);
        if (notificationTemplate.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, notificationTemplate.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!notificationTemplateRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<NotificationTemplate> result = notificationTemplateRepository
            .findById(notificationTemplate.getId())
            .map(existingNotificationTemplate -> {
                if (notificationTemplate.getName() != null) {
                    existingNotificationTemplate.setName(notificationTemplate.getName());
                }
                if (notificationTemplate.getType() != null) {
                    existingNotificationTemplate.setType(notificationTemplate.getType());
                }
                if (notificationTemplate.getChannel() != null) {
                    existingNotificationTemplate.setChannel(notificationTemplate.getChannel());
                }
                if (notificationTemplate.getSubject() != null) {
                    existingNotificationTemplate.setSubject(notificationTemplate.getSubject());
                }
                if (notificationTemplate.getContent() != null) {
                    existingNotificationTemplate.setContent(notificationTemplate.getContent());
                }
                if (notificationTemplate.getVariables() != null) {
                    existingNotificationTemplate.setVariables(notificationTemplate.getVariables());
                }
                if (notificationTemplate.getIsActive() != null) {
                    existingNotificationTemplate.setIsActive(notificationTemplate.getIsActive());
                }
                if (notificationTemplate.getLanguage() != null) {
                    existingNotificationTemplate.setLanguage(notificationTemplate.getLanguage());
                }

                return existingNotificationTemplate;
            })
            .map(notificationTemplateRepository::save)
            .map(savedNotificationTemplate -> {
                notificationTemplateSearchRepository.save(savedNotificationTemplate);

                return savedNotificationTemplate;
            });

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, notificationTemplate.getId().toString())
        );
    }

    /**
     * {@code GET  /notification-templates} : get all the notificationTemplates.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of notificationTemplates in body.
     */
    @GetMapping("/notification-templates")
    public List<NotificationTemplate> getAllNotificationTemplates() {
        log.debug("REST request to get all NotificationTemplates");
        return notificationTemplateRepository.findAll();
    }

    /**
     * {@code GET  /notification-templates/:id} : get the "id" notificationTemplate.
     *
     * @param id the id of the notificationTemplate to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the notificationTemplate, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/notification-templates/{id}")
    public ResponseEntity<NotificationTemplate> getNotificationTemplate(@PathVariable Long id) {
        log.debug("REST request to get NotificationTemplate : {}", id);
        Optional<NotificationTemplate> notificationTemplate = notificationTemplateRepository.findById(id);
        return ResponseUtil.wrapOrNotFound(notificationTemplate);
    }

    /**
     * {@code DELETE  /notification-templates/:id} : delete the "id" notificationTemplate.
     *
     * @param id the id of the notificationTemplate to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/notification-templates/{id}")
    public ResponseEntity<Void> deleteNotificationTemplate(@PathVariable Long id) {
        log.debug("REST request to delete NotificationTemplate : {}", id);
        notificationTemplateRepository.deleteById(id);
        notificationTemplateSearchRepository.deleteById(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/notification-templates?query=:query} : search for the notificationTemplate corresponding
     * to the query.
     *
     * @param query the query of the notificationTemplate search.
     * @return the result of the search.
     */
    @GetMapping("/_search/notification-templates")
    public List<NotificationTemplate> searchNotificationTemplates(@RequestParam String query) {
        log.debug("REST request to search NotificationTemplates for query {}", query);
        return StreamSupport.stream(notificationTemplateSearchRepository.search(query).spliterator(), false).collect(Collectors.toList());
    }
}
