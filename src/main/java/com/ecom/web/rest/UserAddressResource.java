package com.ecom.web.rest;

import com.ecom.config.Constants;
import com.ecom.domain.UserProfile;
import com.ecom.repository.UserAddressRepository;
import com.ecom.service.UserAddressService;
import com.ecom.service.dto.UserAddressDTO;
import com.ecom.util.AppDataUtil;
import com.ecom.util.AppHelperUtil;
import com.ecom.web.rest.errors.BadRequestAlertException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.ecom.domain.UserAddress}.
 */
@RestController
@RequestMapping("/api")
public class UserAddressResource {

    private final Logger log = LoggerFactory.getLogger(UserAddressResource.class);

    private static final String ENTITY_NAME = "userAddress";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final UserAddressService userAddressService;

    private final UserAddressRepository userAddressRepository;

    @Autowired
    private AppDataUtil appDataUtil;

    public UserAddressResource(UserAddressService userAddressService, UserAddressRepository userAddressRepository) {
        this.userAddressService = userAddressService;
        this.userAddressRepository = userAddressRepository;
    }

    /**
     * Create a new user address for the current authenticated user.
     * Authentication is enforced by AppDataUtil which will throw when there's no authenticated user.
     */
    @PostMapping("/user/addresses")
    public ResponseEntity<Object> createForCurrentUser(@Valid @RequestBody UserAddressDTO userAddressDTO) {
        log.debug("REST request to create UserAddress for current user : {}", userAddressDTO);

        // Ensure user is authenticated; AppDataUtil will throw BaseException(401) if not.
        appDataUtil.getCurrentUserProfile();

        UserAddressDTO result = userAddressService.createForCurrentUser(userAddressDTO);
        return AppHelperUtil.prepareSuccessResponse(Constants.HTTP_CREATED, result);
    }

    /**
     * Update an existing user address for the current authenticated user.
     * Authentication is enforced by AppDataUtil which will throw when there's no authenticated user.
     */
    @PutMapping("/user/addresses/{id}")
    public ResponseEntity<Object> updateForCurrentUser(@PathVariable Long id, @Valid @RequestBody UserAddressDTO userAddressDTO) {
        log.debug("REST request to update UserAddress for current user : {}, {}", id, userAddressDTO);

        // Ensure user is authenticated; AppDataUtil will throw BaseException(401) if not.
        appDataUtil.getCurrentUserProfile();

        UserAddressDTO result = userAddressService.updateForCurrentUser(id, userAddressDTO);
        return AppHelperUtil.prepareSuccessResponse(Constants.HTTP_OK, result);
    }

    /**
     * {@code POST  /user-addresses} : Create a new userAddress.
     *
     * @param userAddressDTO the userAddressDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new userAddressDTO, or with status {@code 400 (Bad Request)} if the userAddress has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/user-addresses")
    public ResponseEntity<UserAddressDTO> createUserAddress(@Valid @RequestBody UserAddressDTO userAddressDTO) throws URISyntaxException {
        log.debug("REST request to save UserAddress : {}", userAddressDTO);
        if (userAddressDTO.getId() != null) {
            throw new BadRequestAlertException("A new userAddress cannot already have an ID", ENTITY_NAME, "idexists");
        }
        UserAddressDTO result = userAddressService.save(userAddressDTO);
        return ResponseEntity
            .created(new URI("/api/user-addresses/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /user-addresses/:id} : Updates an existing userAddress.
     *
     * @param id the id of the userAddressDTO to save.
     * @param userAddressDTO the userAddressDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated userAddressDTO,
     * or with status {@code 400 (Bad Request)} if the userAddressDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the userAddressDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/user-addresses/{id}")
    public ResponseEntity<UserAddressDTO> updateUserAddress(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody UserAddressDTO userAddressDTO
    ) throws URISyntaxException {
        log.debug("REST request to update UserAddress : {}, {}", id, userAddressDTO);
        if (userAddressDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, userAddressDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!userAddressRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        UserAddressDTO result = userAddressService.update(userAddressDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, userAddressDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /user-addresses/:id} : Partial updates given fields of an existing userAddress, field will ignore if it is null
     *
     * @param id the id of the userAddressDTO to save.
     * @param userAddressDTO the userAddressDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated userAddressDTO,
     * or with status {@code 400 (Bad Request)} if the userAddressDTO is not valid,
     * or with status {@code 404 (Not Found)} if the userAddressDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the userAddressDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/user-addresses/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<UserAddressDTO> partialUpdateUserAddress(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody UserAddressDTO userAddressDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update UserAddress partially : {}, {}", id, userAddressDTO);
        if (userAddressDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, userAddressDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!userAddressRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<UserAddressDTO> result = userAddressService.partialUpdate(userAddressDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, userAddressDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /user-addresses} : get all the userAddresses.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of userAddresses in body.
     */
    @GetMapping("/user-addresses")
    public ResponseEntity<List<UserAddressDTO>> getAllUserAddresses(@org.springdoc.api.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of UserAddresses");
        Page<UserAddressDTO> page = userAddressService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /user-addresses/:id} : get the "id" userAddress.
     *
     * @param id the id of the userAddressDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the userAddressDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/user-addresses/{id}")
    public ResponseEntity<UserAddressDTO> getUserAddress(@PathVariable Long id) {
        log.debug("REST request to get UserAddress : {}", id);
        Optional<UserAddressDTO> userAddressDTO = userAddressService.findOne(id);
        return ResponseUtil.wrapOrNotFound(userAddressDTO);
    }

    /**
     * {@code DELETE  /user-addresses/:id} : delete the "id" userAddress.
     *
     * @param id the id of the userAddressDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/user-addresses/{id}")
    public ResponseEntity<Void> deleteUserAddress(@PathVariable Long id) {
        log.debug("REST request to delete UserAddress : {}", id);
        userAddressService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/user-addresses?query=:query} : search for the userAddress corresponding
     * to the query.
     *
     * @param query the query of the userAddress search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/user-addresses")
    public ResponseEntity<List<UserAddressDTO>> searchUserAddresses(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of UserAddresses for query {}", query);
        Page<UserAddressDTO> page = userAddressService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * GET  /user/addresses : Get active addresses for the current authenticated user.
     *
     * Conditions:
     * 1. Get the UserProfile by calling AppDataUtil.getCurrentUserProfile().
     * 2. Fetch UserAddress data with userProfile id and isActive=true.
     * 3. If an address with isDefault=true exists it should come first.
     */
    @GetMapping("/user/addresses")
    public ResponseEntity<Object> getAddressesForCurrentUser() {
        log.debug("REST request to get active UserAddresses for current user");

        // 1. Ensure authenticated and fetch profile (will throw if not authenticated)
        UserProfile userProfile = appDataUtil.getCurrentUserProfile();

        // 2/3. Fetch active addresses ordered with default first via service
        List<UserAddressDTO> addresses = userAddressService.findActiveByUser(userProfile);

        return AppHelperUtil.prepareSuccessResponse(Constants.HTTP_OK, addresses);
    }

    /**
     * PUT  /user/addresses/{id}/set-default : Set the specified address as default for the current user.
     *
     * Conditions:
     * 1. Get the UserProfile by calling AppDataUtil.getCurrentUserProfile().
     * 2. Fetch UserAddress data with userProfile id and isActive=true.
     * 3. Ensure the address belongs to the user and is active.
     * 4. Set isDefault=true for the address and false for others.
     */
    @PutMapping("/user/addresses/{id}/set-default")
    public ResponseEntity<Object> setDefaultAddress(@PathVariable Long id) {
        log.debug("REST request to set default UserAddress : {}", id);

        // 1. Ensure authenticated and fetch profile (will throw if not authenticated)
        appDataUtil.getCurrentUserProfile();

        // 2/3/4. Set default via service (validates ownership and active status)
        userAddressService.setDefaultAddress(id);

        return AppHelperUtil.prepareSuccessResponse(Constants.HTTP_OK, "Address set as default successfully");
    }

    /**
     * PUT  /user/addresses/{id}/deactivate : Soft delete the specified address for the current user.
     *
     * Conditions:
     * 1. Get the UserProfile by calling AppDataUtil.getCurrentUserProfile().
     * 2. Fetch UserAddress data with userProfile id and addressId and isActive=true.
     * 3. Update isActive=false.
     * 4. Don't delete the record.
     */
    @PutMapping("/user/addresses/{id}/deactivate")
    public ResponseEntity<Object> deactivateAddress(@PathVariable Long id) {
        log.debug("REST request to deactivate UserAddress : {}", id);

        // 1. Ensure authenticated and fetch profile (will throw if not authenticated)
        appDataUtil.getCurrentUserProfile();

        // 2/3/4. Soft delete via service (validates ownership and active status)
        userAddressService.softDeleteAddress(id);

        return AppHelperUtil.prepareSuccessResponse(Constants.HTTP_OK, "Address deactivated successfully");
    }
}
