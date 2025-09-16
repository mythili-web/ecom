package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.Pincode;
import com.ecom.repository.PincodeRepository;
import com.ecom.repository.search.PincodeSearchRepository;
import com.ecom.service.dto.PincodeDTO;
import com.ecom.service.mapper.PincodeMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link Pincode}.
 */
@Service
@Transactional
public class PincodeService {

    private final Logger log = LoggerFactory.getLogger(PincodeService.class);

    private final PincodeRepository pincodeRepository;

    private final PincodeMapper pincodeMapper;

    private final PincodeSearchRepository pincodeSearchRepository;

    public PincodeService(
        PincodeRepository pincodeRepository,
        PincodeMapper pincodeMapper,
        PincodeSearchRepository pincodeSearchRepository
    ) {
        this.pincodeRepository = pincodeRepository;
        this.pincodeMapper = pincodeMapper;
        this.pincodeSearchRepository = pincodeSearchRepository;
    }

    /**
     * Save a pincode.
     *
     * @param pincodeDTO the entity to save.
     * @return the persisted entity.
     */
    public PincodeDTO save(PincodeDTO pincodeDTO) {
        log.debug("Request to save Pincode : {}", pincodeDTO);
        Pincode pincode = pincodeMapper.toEntity(pincodeDTO);
        pincode = pincodeRepository.save(pincode);
        PincodeDTO result = pincodeMapper.toDto(pincode);
        pincodeSearchRepository.index(pincode);
        return result;
    }

    /**
     * Update a pincode.
     *
     * @param pincodeDTO the entity to save.
     * @return the persisted entity.
     */
    public PincodeDTO update(PincodeDTO pincodeDTO) {
        log.debug("Request to update Pincode : {}", pincodeDTO);
        Pincode pincode = pincodeMapper.toEntity(pincodeDTO);
        pincode = pincodeRepository.save(pincode);
        PincodeDTO result = pincodeMapper.toDto(pincode);
        pincodeSearchRepository.index(pincode);
        return result;
    }

    /**
     * Partially update a pincode.
     *
     * @param pincodeDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<PincodeDTO> partialUpdate(PincodeDTO pincodeDTO) {
        log.debug("Request to partially update Pincode : {}", pincodeDTO);

        return pincodeRepository
            .findById(pincodeDTO.getId())
            .map(existingPincode -> {
                pincodeMapper.partialUpdate(existingPincode, pincodeDTO);

                return existingPincode;
            })
            .map(pincodeRepository::save)
            .map(savedPincode -> {
                pincodeSearchRepository.save(savedPincode);

                return savedPincode;
            })
            .map(pincodeMapper::toDto);
    }

    /**
     * Get all the pincodes.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<PincodeDTO> findAll(Pageable pageable) {
        log.debug("Request to get all Pincodes");
        return pincodeRepository.findAll(pageable).map(pincodeMapper::toDto);
    }

    /**
     * Get one pincode by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<PincodeDTO> findOne(Long id) {
        log.debug("Request to get Pincode : {}", id);
        return pincodeRepository.findById(id).map(pincodeMapper::toDto);
    }

    /**
     * Delete the pincode by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete Pincode : {}", id);
        pincodeRepository.deleteById(id);
        pincodeSearchRepository.deleteById(id);
    }

    /**
     * Search for the pincode corresponding to the query.
     *
     * @param query    the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<PincodeDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of Pincodes for query {}", query);
        return pincodeSearchRepository.search(query, pageable).map(pincodeMapper::toDto);
    }

    @Transactional(readOnly = true)
    public boolean checkDeliveryAvailable(String code) {
        log.debug("Request to checkDeliveryAvailable {}", code);
        return pincodeRepository.findByCodeAndDeliveryAvailableTrue(code).isPresent();
    }
}
