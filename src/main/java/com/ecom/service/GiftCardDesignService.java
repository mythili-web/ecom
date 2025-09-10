package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.GiftCardDesign;
import com.ecom.repository.GiftCardDesignRepository;
import com.ecom.repository.search.GiftCardDesignSearchRepository;
import com.ecom.service.dto.GiftCardDesignDTO;
import com.ecom.service.mapper.GiftCardDesignMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link GiftCardDesign}.
 */
@Service
@Transactional
public class GiftCardDesignService {

    private final Logger log = LoggerFactory.getLogger(GiftCardDesignService.class);

    private final GiftCardDesignRepository giftCardDesignRepository;

    private final GiftCardDesignMapper giftCardDesignMapper;

    private final GiftCardDesignSearchRepository giftCardDesignSearchRepository;

    public GiftCardDesignService(
        GiftCardDesignRepository giftCardDesignRepository,
        GiftCardDesignMapper giftCardDesignMapper,
        GiftCardDesignSearchRepository giftCardDesignSearchRepository
    ) {
        this.giftCardDesignRepository = giftCardDesignRepository;
        this.giftCardDesignMapper = giftCardDesignMapper;
        this.giftCardDesignSearchRepository = giftCardDesignSearchRepository;
    }

    /**
     * Save a giftCardDesign.
     *
     * @param giftCardDesignDTO the entity to save.
     * @return the persisted entity.
     */
    public GiftCardDesignDTO save(GiftCardDesignDTO giftCardDesignDTO) {
        log.debug("Request to save GiftCardDesign : {}", giftCardDesignDTO);
        GiftCardDesign giftCardDesign = giftCardDesignMapper.toEntity(giftCardDesignDTO);
        giftCardDesign = giftCardDesignRepository.save(giftCardDesign);
        GiftCardDesignDTO result = giftCardDesignMapper.toDto(giftCardDesign);
        giftCardDesignSearchRepository.index(giftCardDesign);
        return result;
    }

    /**
     * Update a giftCardDesign.
     *
     * @param giftCardDesignDTO the entity to save.
     * @return the persisted entity.
     */
    public GiftCardDesignDTO update(GiftCardDesignDTO giftCardDesignDTO) {
        log.debug("Request to update GiftCardDesign : {}", giftCardDesignDTO);
        GiftCardDesign giftCardDesign = giftCardDesignMapper.toEntity(giftCardDesignDTO);
        giftCardDesign = giftCardDesignRepository.save(giftCardDesign);
        GiftCardDesignDTO result = giftCardDesignMapper.toDto(giftCardDesign);
        giftCardDesignSearchRepository.index(giftCardDesign);
        return result;
    }

    /**
     * Partially update a giftCardDesign.
     *
     * @param giftCardDesignDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<GiftCardDesignDTO> partialUpdate(GiftCardDesignDTO giftCardDesignDTO) {
        log.debug("Request to partially update GiftCardDesign : {}", giftCardDesignDTO);

        return giftCardDesignRepository
            .findById(giftCardDesignDTO.getId())
            .map(existingGiftCardDesign -> {
                giftCardDesignMapper.partialUpdate(existingGiftCardDesign, giftCardDesignDTO);

                return existingGiftCardDesign;
            })
            .map(giftCardDesignRepository::save)
            .map(savedGiftCardDesign -> {
                giftCardDesignSearchRepository.save(savedGiftCardDesign);

                return savedGiftCardDesign;
            })
            .map(giftCardDesignMapper::toDto);
    }

    /**
     * Get all the giftCardDesigns.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<GiftCardDesignDTO> findAll(Pageable pageable) {
        log.debug("Request to get all GiftCardDesigns");
        return giftCardDesignRepository.findAll(pageable).map(giftCardDesignMapper::toDto);
    }

    /**
     * Get one giftCardDesign by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<GiftCardDesignDTO> findOne(Long id) {
        log.debug("Request to get GiftCardDesign : {}", id);
        return giftCardDesignRepository.findById(id).map(giftCardDesignMapper::toDto);
    }

    /**
     * Delete the giftCardDesign by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete GiftCardDesign : {}", id);
        giftCardDesignRepository.deleteById(id);
        giftCardDesignSearchRepository.deleteById(id);
    }

    /**
     * Search for the giftCardDesign corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<GiftCardDesignDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of GiftCardDesigns for query {}", query);
        return giftCardDesignSearchRepository.search(query, pageable).map(giftCardDesignMapper::toDto);
    }
}
