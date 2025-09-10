package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.GiftCard;
import com.ecom.repository.GiftCardRepository;
import com.ecom.repository.search.GiftCardSearchRepository;
import com.ecom.service.dto.GiftCardDTO;
import com.ecom.service.mapper.GiftCardMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link GiftCard}.
 */
@Service
@Transactional
public class GiftCardService {

    private final Logger log = LoggerFactory.getLogger(GiftCardService.class);

    private final GiftCardRepository giftCardRepository;

    private final GiftCardMapper giftCardMapper;

    private final GiftCardSearchRepository giftCardSearchRepository;

    public GiftCardService(
        GiftCardRepository giftCardRepository,
        GiftCardMapper giftCardMapper,
        GiftCardSearchRepository giftCardSearchRepository
    ) {
        this.giftCardRepository = giftCardRepository;
        this.giftCardMapper = giftCardMapper;
        this.giftCardSearchRepository = giftCardSearchRepository;
    }

    /**
     * Save a giftCard.
     *
     * @param giftCardDTO the entity to save.
     * @return the persisted entity.
     */
    public GiftCardDTO save(GiftCardDTO giftCardDTO) {
        log.debug("Request to save GiftCard : {}", giftCardDTO);
        GiftCard giftCard = giftCardMapper.toEntity(giftCardDTO);
        giftCard = giftCardRepository.save(giftCard);
        GiftCardDTO result = giftCardMapper.toDto(giftCard);
        giftCardSearchRepository.index(giftCard);
        return result;
    }

    /**
     * Update a giftCard.
     *
     * @param giftCardDTO the entity to save.
     * @return the persisted entity.
     */
    public GiftCardDTO update(GiftCardDTO giftCardDTO) {
        log.debug("Request to update GiftCard : {}", giftCardDTO);
        GiftCard giftCard = giftCardMapper.toEntity(giftCardDTO);
        giftCard = giftCardRepository.save(giftCard);
        GiftCardDTO result = giftCardMapper.toDto(giftCard);
        giftCardSearchRepository.index(giftCard);
        return result;
    }

    /**
     * Partially update a giftCard.
     *
     * @param giftCardDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<GiftCardDTO> partialUpdate(GiftCardDTO giftCardDTO) {
        log.debug("Request to partially update GiftCard : {}", giftCardDTO);

        return giftCardRepository
            .findById(giftCardDTO.getId())
            .map(existingGiftCard -> {
                giftCardMapper.partialUpdate(existingGiftCard, giftCardDTO);

                return existingGiftCard;
            })
            .map(giftCardRepository::save)
            .map(savedGiftCard -> {
                giftCardSearchRepository.save(savedGiftCard);

                return savedGiftCard;
            })
            .map(giftCardMapper::toDto);
    }

    /**
     * Get all the giftCards.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<GiftCardDTO> findAll(Pageable pageable) {
        log.debug("Request to get all GiftCards");
        return giftCardRepository.findAll(pageable).map(giftCardMapper::toDto);
    }

    /**
     * Get one giftCard by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<GiftCardDTO> findOne(Long id) {
        log.debug("Request to get GiftCard : {}", id);
        return giftCardRepository.findById(id).map(giftCardMapper::toDto);
    }

    /**
     * Delete the giftCard by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete GiftCard : {}", id);
        giftCardRepository.deleteById(id);
        giftCardSearchRepository.deleteById(id);
    }

    /**
     * Search for the giftCard corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<GiftCardDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of GiftCards for query {}", query);
        return giftCardSearchRepository.search(query, pageable).map(giftCardMapper::toDto);
    }
}
