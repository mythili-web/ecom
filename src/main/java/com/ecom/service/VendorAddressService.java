package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.VendorAddress;
import com.ecom.repository.VendorAddressRepository;
import com.ecom.repository.search.VendorAddressSearchRepository;
import com.ecom.service.dto.VendorAddressDTO;
import com.ecom.service.mapper.VendorAddressMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link VendorAddress}.
 */
@Service
@Transactional
public class VendorAddressService {

    private final Logger log = LoggerFactory.getLogger(VendorAddressService.class);

    private final VendorAddressRepository vendorAddressRepository;

    private final VendorAddressMapper vendorAddressMapper;

    private final VendorAddressSearchRepository vendorAddressSearchRepository;

    public VendorAddressService(
        VendorAddressRepository vendorAddressRepository,
        VendorAddressMapper vendorAddressMapper,
        VendorAddressSearchRepository vendorAddressSearchRepository
    ) {
        this.vendorAddressRepository = vendorAddressRepository;
        this.vendorAddressMapper = vendorAddressMapper;
        this.vendorAddressSearchRepository = vendorAddressSearchRepository;
    }

    /**
     * Save a vendorAddress.
     *
     * @param vendorAddressDTO the entity to save.
     * @return the persisted entity.
     */
    public VendorAddressDTO save(VendorAddressDTO vendorAddressDTO) {
        log.debug("Request to save VendorAddress : {}", vendorAddressDTO);
        VendorAddress vendorAddress = vendorAddressMapper.toEntity(vendorAddressDTO);
        vendorAddress = vendorAddressRepository.save(vendorAddress);
        VendorAddressDTO result = vendorAddressMapper.toDto(vendorAddress);
        vendorAddressSearchRepository.index(vendorAddress);
        return result;
    }

    /**
     * Update a vendorAddress.
     *
     * @param vendorAddressDTO the entity to save.
     * @return the persisted entity.
     */
    public VendorAddressDTO update(VendorAddressDTO vendorAddressDTO) {
        log.debug("Request to update VendorAddress : {}", vendorAddressDTO);
        VendorAddress vendorAddress = vendorAddressMapper.toEntity(vendorAddressDTO);
        vendorAddress = vendorAddressRepository.save(vendorAddress);
        VendorAddressDTO result = vendorAddressMapper.toDto(vendorAddress);
        vendorAddressSearchRepository.index(vendorAddress);
        return result;
    }

    /**
     * Partially update a vendorAddress.
     *
     * @param vendorAddressDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<VendorAddressDTO> partialUpdate(VendorAddressDTO vendorAddressDTO) {
        log.debug("Request to partially update VendorAddress : {}", vendorAddressDTO);

        return vendorAddressRepository
            .findById(vendorAddressDTO.getId())
            .map(existingVendorAddress -> {
                vendorAddressMapper.partialUpdate(existingVendorAddress, vendorAddressDTO);

                return existingVendorAddress;
            })
            .map(vendorAddressRepository::save)
            .map(savedVendorAddress -> {
                vendorAddressSearchRepository.save(savedVendorAddress);

                return savedVendorAddress;
            })
            .map(vendorAddressMapper::toDto);
    }

    /**
     * Get all the vendorAddresses.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<VendorAddressDTO> findAll(Pageable pageable) {
        log.debug("Request to get all VendorAddresses");
        return vendorAddressRepository.findAll(pageable).map(vendorAddressMapper::toDto);
    }

    /**
     * Get one vendorAddress by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<VendorAddressDTO> findOne(Long id) {
        log.debug("Request to get VendorAddress : {}", id);
        return vendorAddressRepository.findById(id).map(vendorAddressMapper::toDto);
    }

    /**
     * Delete the vendorAddress by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete VendorAddress : {}", id);
        vendorAddressRepository.deleteById(id);
        vendorAddressSearchRepository.deleteById(id);
    }

    /**
     * Search for the vendorAddress corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<VendorAddressDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of VendorAddresses for query {}", query);
        return vendorAddressSearchRepository.search(query, pageable).map(vendorAddressMapper::toDto);
    }
}
