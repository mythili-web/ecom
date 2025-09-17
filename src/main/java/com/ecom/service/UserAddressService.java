package com.ecom.service;

import com.ecom.config.Constants;
import com.ecom.domain.UserAddress;
import com.ecom.domain.UserProfile;
import com.ecom.repository.UserAddressRepository;
import com.ecom.repository.search.UserAddressSearchRepository;
import com.ecom.service.dto.UserAddressDTO;
import com.ecom.service.mapper.UserAddressMapper;
import com.ecom.util.AppDataUtil;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link UserAddress}.
 */
@Service
@Transactional
public class UserAddressService {

    private final Logger log = LoggerFactory.getLogger(UserAddressService.class);

    private final UserAddressRepository userAddressRepository;

    private final UserAddressMapper userAddressMapper;

    private final UserAddressSearchRepository userAddressSearchRepository;

    @Autowired
    private AppDataUtil appDataUtil;

    public UserAddressService(
        UserAddressRepository userAddressRepository,
        UserAddressMapper userAddressMapper,
        UserAddressSearchRepository userAddressSearchRepository
    ) {
        this.userAddressRepository = userAddressRepository;
        this.userAddressMapper = userAddressMapper;
        this.userAddressSearchRepository = userAddressSearchRepository;
    }

    /**
     * Create a new UserAddress for the currently authenticated user. Business
     * validations are minimal here; controllers should delegate to service.
     *
     * @param userAddressDTO dto containing address data
     * @return persisted dto
     */
    public UserAddressDTO createForCurrentUser(UserAddressDTO userAddressDTO) {
        log.debug("Request to create UserAddress for current user : {}", userAddressDTO);

        // validate required fields using Optional
        Optional
            .ofNullable(userAddressDTO)
            .orElseThrow(() ->
                new com.ecom.web.rest.errors.BaseException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    Constants.REQUIRED_FIELDS_MISSING
                )
            );
        // set audit and relation fields
        userAddressDTO.setIsActive(Boolean.TRUE);
        userAddressDTO.setCreatedDate(Instant.now());
        UserAddress userAddress = userAddressMapper.toEntity(userAddressDTO);
        // ensure createdBy and user are set on entity from AppDataUtil
        userAddress.setUser(appDataUtil.getCurrentUserProfile());
        userAddress.setCreatedBy(appDataUtil.getCurrentUser());
        userAddress = userAddressRepository.save(userAddress);
        UserAddressDTO result = userAddressMapper.toDto(userAddress);
        userAddressSearchRepository.index(userAddress);
        return result;
    }

    /**
     * Update an existing UserAddress for the currently authenticated user.
     * Ensures the address belongs to the user and is active.
     *
     * @param addressId the id of the address to update
     * @param userAddressDTO dto containing updated address data
     * @return persisted dto
     */
    public UserAddressDTO updateForCurrentUser(Long addressId, UserAddressDTO userAddressDTO) {
        log.debug("Request to update UserAddress for current user : {}, {}", addressId, userAddressDTO);

        UserProfile userProfile = appDataUtil.getCurrentUserProfile();

        UserAddress existingAddress = userAddressRepository
            .findById(addressId)
            .orElseThrow(() -> new com.ecom.web.rest.errors.BaseException(HttpStatus.NOT_FOUND, "Address not found"));

        if (!existingAddress.getUser().equals(userProfile) || !Boolean.TRUE.equals(existingAddress.getIsActive())) {
            throw new com.ecom.web.rest.errors.BaseException(HttpStatus.BAD_REQUEST, "Invalid address");
        }

        // validate required fields
        Optional
            .ofNullable(userAddressDTO)
            .orElseThrow(() -> new com.ecom.web.rest.errors.BaseException(HttpStatus.BAD_REQUEST, Constants.REQUIRED_FIELDS_MISSING));

        // update fields
        userAddressMapper.partialUpdate(existingAddress, userAddressDTO);
        existingAddress.setModifiedDate(Instant.now());
        existingAddress.setModifiedBy(appDataUtil.getCurrentUser());
        existingAddress = userAddressRepository.save(existingAddress);
        UserAddressDTO result = userAddressMapper.toDto(existingAddress);
        userAddressSearchRepository.save(existingAddress);
        return result;
    }

    /**
     * Save a userAddress.
     *
     * @param userAddressDTO the entity to save.
     * @return the persisted entity.
     */
    public UserAddressDTO save(UserAddressDTO userAddressDTO) {
        log.debug("Request to save UserAddress : {}", userAddressDTO);
        UserAddress userAddress = userAddressMapper.toEntity(userAddressDTO);
        userAddress = userAddressRepository.save(userAddress);
        UserAddressDTO result = userAddressMapper.toDto(userAddress);
        userAddressSearchRepository.index(userAddress);
        return result;
    }

    /**
     * Update a userAddress.
     *
     * @param userAddressDTO the entity to save.
     * @return the persisted entity.
     */
    public UserAddressDTO update(UserAddressDTO userAddressDTO) {
        log.debug("Request to update UserAddress : {}", userAddressDTO);
        UserAddress userAddress = userAddressMapper.toEntity(userAddressDTO);
        userAddress = userAddressRepository.save(userAddress);
        UserAddressDTO result = userAddressMapper.toDto(userAddress);
        userAddressSearchRepository.index(userAddress);
        return result;
    }

    /**
     * Partially update a userAddress.
     *
     * @param userAddressDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<UserAddressDTO> partialUpdate(UserAddressDTO userAddressDTO) {
        log.debug("Request to partially update UserAddress : {}", userAddressDTO);

        return userAddressRepository
            .findById(userAddressDTO.getId())
            .map(existingUserAddress -> {
                userAddressMapper.partialUpdate(existingUserAddress, userAddressDTO);

                return existingUserAddress;
            })
            .map(userAddressRepository::save)
            .map(savedUserAddress -> {
                userAddressSearchRepository.save(savedUserAddress);

                return savedUserAddress;
            })
            .map(userAddressMapper::toDto);
    }

    /**
     * Get all the userAddresses.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<UserAddressDTO> findAll(Pageable pageable) {
        log.debug("Request to get all UserAddresses");
        return userAddressRepository.findAll(pageable).map(userAddressMapper::toDto);
    }

    /**
     * Get one userAddress by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<UserAddressDTO> findOne(Long id) {
        log.debug("Request to get UserAddress : {}", id);
        return userAddressRepository.findById(id).map(userAddressMapper::toDto);
    }

    /**
     * Delete the userAddress by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete UserAddress : {}", id);
        userAddressRepository.deleteById(id);
        userAddressSearchRepository.deleteById(id);
    }

    /**
     * Search for the userAddress corresponding to the query.
     *
     * @param query    the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<UserAddressDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of UserAddresses for query {}", query);
        return userAddressSearchRepository.search(query, pageable).map(userAddressMapper::toDto);
    }

    /**
     * Find active addresses for the provided user profile. The repository method
     * orders results so that default addresses come first.
     *
     * @param userProfile the user profile
     * @return list of UserAddressDTO
     */
    @Transactional(readOnly = true)
    public List<UserAddressDTO> findActiveByUser(UserProfile userProfile) {
        log.debug("Request to get active UserAddresses for user : {}", userProfile == null ? null : userProfile.getId());
        return userAddressRepository
            .findByUserAndIsActiveTrueOrderByIsDefaultDesc(userProfile)
            .stream()
            .map(userAddressMapper::toDto)
            .collect(Collectors.toList());
    }

    /**
     * Set the specified address as the default address for the current user.
     * Ensures the address belongs to the user and is active.
     *
     * @param addressId the id of the address to set as default
     */
    public void setDefaultAddress(Long addressId) {
        log.debug("Request to set default UserAddress : {}", addressId);

        UserProfile userProfile = appDataUtil.getCurrentUserProfile();

        UserAddress address = userAddressRepository
            .findById(addressId)
            .orElseThrow(() -> new com.ecom.web.rest.errors.BaseException(HttpStatus.NOT_FOUND, "Address not found"));

        if (!address.getUser().equals(userProfile) || !Boolean.TRUE.equals(address.getIsActive())) {
            throw new com.ecom.web.rest.errors.BaseException(HttpStatus.BAD_REQUEST, "Invalid address");
        }

        // Unset default for all user's addresses
        userAddressRepository.unsetDefaultForUser(userProfile);

        // Set this address as default
        address.setIsDefault(true);
        address.setModifiedDate(Instant.now());
        address.setModifiedBy(appDataUtil.getCurrentUser());
        userAddressRepository.save(address);

        // Update search index
        userAddressSearchRepository.save(address);
    }

    /**
     * Soft delete the specified address for the current user by setting isActive=false.
     * Ensures the address belongs to the user and is currently active.
     *
     * @param addressId the id of the address to soft delete
     */
    public void softDeleteAddress(Long addressId) {
        log.debug("Request to soft delete UserAddress : {}", addressId);

        UserProfile userProfile = appDataUtil.getCurrentUserProfile();

        UserAddress address = userAddressRepository
            .findById(addressId)
            .orElseThrow(() -> new com.ecom.web.rest.errors.BaseException(HttpStatus.NOT_FOUND, "Address not found"));

        if (!address.getUser().equals(userProfile) || !Boolean.TRUE.equals(address.getIsActive())) {
            throw new com.ecom.web.rest.errors.BaseException(HttpStatus.BAD_REQUEST, "Invalid address");
        }

        // Soft delete by setting isActive=false
        address.setIsActive(false);
        address.setModifiedDate(Instant.now());
        address.setModifiedBy(appDataUtil.getCurrentUser());
        userAddressRepository.save(address);

        // Update search index
        userAddressSearchRepository.save(address);
    }
}
