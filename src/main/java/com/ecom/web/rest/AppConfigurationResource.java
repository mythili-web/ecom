package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.AppConfiguration;
import com.ecom.repository.AppConfigurationRepository;
import com.ecom.repository.search.AppConfigurationSearchRepository;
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
 * REST controller for managing {@link com.ecom.domain.AppConfiguration}.
 */
@RestController
@RequestMapping("/api")
@Transactional
public class AppConfigurationResource {

    private final Logger log = LoggerFactory.getLogger(AppConfigurationResource.class);

    private static final String ENTITY_NAME = "appConfiguration";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final AppConfigurationRepository appConfigurationRepository;

    private final AppConfigurationSearchRepository appConfigurationSearchRepository;

    public AppConfigurationResource(
        AppConfigurationRepository appConfigurationRepository,
        AppConfigurationSearchRepository appConfigurationSearchRepository
    ) {
        this.appConfigurationRepository = appConfigurationRepository;
        this.appConfigurationSearchRepository = appConfigurationSearchRepository;
    }

    /**
     * {@code POST  /app-configurations} : Create a new appConfiguration.
     *
     * @param appConfiguration the appConfiguration to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new appConfiguration, or with status {@code 400 (Bad Request)} if the appConfiguration has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/app-configurations")
    public ResponseEntity<AppConfiguration> createAppConfiguration(@Valid @RequestBody AppConfiguration appConfiguration)
        throws URISyntaxException {
        log.debug("REST request to save AppConfiguration : {}", appConfiguration);
        if (appConfiguration.getId() != null) {
            throw new BadRequestAlertException("A new appConfiguration cannot already have an ID", ENTITY_NAME, "idexists");
        }
        AppConfiguration result = appConfigurationRepository.save(appConfiguration);
        appConfigurationSearchRepository.index(result);
        return ResponseEntity
            .created(new URI("/api/app-configurations/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /app-configurations/:id} : Updates an existing appConfiguration.
     *
     * @param id the id of the appConfiguration to save.
     * @param appConfiguration the appConfiguration to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated appConfiguration,
     * or with status {@code 400 (Bad Request)} if the appConfiguration is not valid,
     * or with status {@code 500 (Internal Server Error)} if the appConfiguration couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/app-configurations/{id}")
    public ResponseEntity<AppConfiguration> updateAppConfiguration(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody AppConfiguration appConfiguration
    ) throws URISyntaxException {
        log.debug("REST request to update AppConfiguration : {}, {}", id, appConfiguration);
        if (appConfiguration.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, appConfiguration.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!appConfigurationRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        AppConfiguration result = appConfigurationRepository.save(appConfiguration);
        appConfigurationSearchRepository.index(result);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, appConfiguration.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /app-configurations/:id} : Partial updates given fields of an existing appConfiguration, field will ignore if it is null
     *
     * @param id the id of the appConfiguration to save.
     * @param appConfiguration the appConfiguration to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated appConfiguration,
     * or with status {@code 400 (Bad Request)} if the appConfiguration is not valid,
     * or with status {@code 404 (Not Found)} if the appConfiguration is not found,
     * or with status {@code 500 (Internal Server Error)} if the appConfiguration couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/app-configurations/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<AppConfiguration> partialUpdateAppConfiguration(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody AppConfiguration appConfiguration
    ) throws URISyntaxException {
        log.debug("REST request to partial update AppConfiguration partially : {}, {}", id, appConfiguration);
        if (appConfiguration.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, appConfiguration.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!appConfigurationRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<AppConfiguration> result = appConfigurationRepository
            .findById(appConfiguration.getId())
            .map(existingAppConfiguration -> {
                if (appConfiguration.getKey() != null) {
                    existingAppConfiguration.setKey(appConfiguration.getKey());
                }
                if (appConfiguration.getValue() != null) {
                    existingAppConfiguration.setValue(appConfiguration.getValue());
                }
                if (appConfiguration.getDescription() != null) {
                    existingAppConfiguration.setDescription(appConfiguration.getDescription());
                }
                if (appConfiguration.getCategory() != null) {
                    existingAppConfiguration.setCategory(appConfiguration.getCategory());
                }
                if (appConfiguration.getIsPublic() != null) {
                    existingAppConfiguration.setIsPublic(appConfiguration.getIsPublic());
                }
                if (appConfiguration.getDataType() != null) {
                    existingAppConfiguration.setDataType(appConfiguration.getDataType());
                }
                if (appConfiguration.getValidation() != null) {
                    existingAppConfiguration.setValidation(appConfiguration.getValidation());
                }
                if (appConfiguration.getDefaultValue() != null) {
                    existingAppConfiguration.setDefaultValue(appConfiguration.getDefaultValue());
                }
                if (appConfiguration.getCreatedDate() != null) {
                    existingAppConfiguration.setCreatedDate(appConfiguration.getCreatedDate());
                }
                if (appConfiguration.getModifiedDate() != null) {
                    existingAppConfiguration.setModifiedDate(appConfiguration.getModifiedDate());
                }

                return existingAppConfiguration;
            })
            .map(appConfigurationRepository::save)
            .map(savedAppConfiguration -> {
                appConfigurationSearchRepository.save(savedAppConfiguration);

                return savedAppConfiguration;
            });

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, appConfiguration.getId().toString())
        );
    }

    /**
     * {@code GET  /app-configurations} : get all the appConfigurations.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of appConfigurations in body.
     */
    @GetMapping("/app-configurations")
    public List<AppConfiguration> getAllAppConfigurations() {
        log.debug("REST request to get all AppConfigurations");
        return appConfigurationRepository.findAll();
    }

    /**
     * {@code GET  /app-configurations/:id} : get the "id" appConfiguration.
     *
     * @param id the id of the appConfiguration to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the appConfiguration, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/app-configurations/{id}")
    public ResponseEntity<AppConfiguration> getAppConfiguration(@PathVariable Long id) {
        log.debug("REST request to get AppConfiguration : {}", id);
        Optional<AppConfiguration> appConfiguration = appConfigurationRepository.findById(id);
        return ResponseUtil.wrapOrNotFound(appConfiguration);
    }

    /**
     * {@code DELETE  /app-configurations/:id} : delete the "id" appConfiguration.
     *
     * @param id the id of the appConfiguration to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/app-configurations/{id}")
    public ResponseEntity<Void> deleteAppConfiguration(@PathVariable Long id) {
        log.debug("REST request to delete AppConfiguration : {}", id);
        appConfigurationRepository.deleteById(id);
        appConfigurationSearchRepository.deleteById(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/app-configurations?query=:query} : search for the appConfiguration corresponding
     * to the query.
     *
     * @param query the query of the appConfiguration search.
     * @return the result of the search.
     */
    @GetMapping("/_search/app-configurations")
    public List<AppConfiguration> searchAppConfigurations(@RequestParam String query) {
        log.debug("REST request to search AppConfigurations for query {}", query);
        return StreamSupport.stream(appConfigurationSearchRepository.search(query).spliterator(), false).collect(Collectors.toList());
    }
}
