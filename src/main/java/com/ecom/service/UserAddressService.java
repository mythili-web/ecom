package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.UserAddress;
import com.ecom.repository.UserAddressRepository;
import com.ecom.repository.search.UserAddressSearchRepository;
import com.ecom.service.dto.UserAddressDTO;
import com.ecom.service.mapper.UserAddressMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<UserAddressDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of UserAddresses for query {}", query);
        return userAddressSearchRepository.search(query, pageable).map(userAddressMapper::toDto);
    }
}
