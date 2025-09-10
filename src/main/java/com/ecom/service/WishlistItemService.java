package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.WishlistItem;
import com.ecom.repository.WishlistItemRepository;
import com.ecom.repository.search.WishlistItemSearchRepository;
import com.ecom.service.dto.WishlistItemDTO;
import com.ecom.service.mapper.WishlistItemMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link WishlistItem}.
 */
@Service
@Transactional
public class WishlistItemService {

    private final Logger log = LoggerFactory.getLogger(WishlistItemService.class);

    private final WishlistItemRepository wishlistItemRepository;

    private final WishlistItemMapper wishlistItemMapper;

    private final WishlistItemSearchRepository wishlistItemSearchRepository;

    public WishlistItemService(
        WishlistItemRepository wishlistItemRepository,
        WishlistItemMapper wishlistItemMapper,
        WishlistItemSearchRepository wishlistItemSearchRepository
    ) {
        this.wishlistItemRepository = wishlistItemRepository;
        this.wishlistItemMapper = wishlistItemMapper;
        this.wishlistItemSearchRepository = wishlistItemSearchRepository;
    }

    /**
     * Save a wishlistItem.
     *
     * @param wishlistItemDTO the entity to save.
     * @return the persisted entity.
     */
    public WishlistItemDTO save(WishlistItemDTO wishlistItemDTO) {
        log.debug("Request to save WishlistItem : {}", wishlistItemDTO);
        WishlistItem wishlistItem = wishlistItemMapper.toEntity(wishlistItemDTO);
        wishlistItem = wishlistItemRepository.save(wishlistItem);
        WishlistItemDTO result = wishlistItemMapper.toDto(wishlistItem);
        wishlistItemSearchRepository.index(wishlistItem);
        return result;
    }

    /**
     * Update a wishlistItem.
     *
     * @param wishlistItemDTO the entity to save.
     * @return the persisted entity.
     */
    public WishlistItemDTO update(WishlistItemDTO wishlistItemDTO) {
        log.debug("Request to update WishlistItem : {}", wishlistItemDTO);
        WishlistItem wishlistItem = wishlistItemMapper.toEntity(wishlistItemDTO);
        wishlistItem = wishlistItemRepository.save(wishlistItem);
        WishlistItemDTO result = wishlistItemMapper.toDto(wishlistItem);
        wishlistItemSearchRepository.index(wishlistItem);
        return result;
    }

    /**
     * Partially update a wishlistItem.
     *
     * @param wishlistItemDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<WishlistItemDTO> partialUpdate(WishlistItemDTO wishlistItemDTO) {
        log.debug("Request to partially update WishlistItem : {}", wishlistItemDTO);

        return wishlistItemRepository
            .findById(wishlistItemDTO.getId())
            .map(existingWishlistItem -> {
                wishlistItemMapper.partialUpdate(existingWishlistItem, wishlistItemDTO);

                return existingWishlistItem;
            })
            .map(wishlistItemRepository::save)
            .map(savedWishlistItem -> {
                wishlistItemSearchRepository.save(savedWishlistItem);

                return savedWishlistItem;
            })
            .map(wishlistItemMapper::toDto);
    }

    /**
     * Get all the wishlistItems.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<WishlistItemDTO> findAll(Pageable pageable) {
        log.debug("Request to get all WishlistItems");
        return wishlistItemRepository.findAll(pageable).map(wishlistItemMapper::toDto);
    }

    /**
     * Get one wishlistItem by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<WishlistItemDTO> findOne(Long id) {
        log.debug("Request to get WishlistItem : {}", id);
        return wishlistItemRepository.findById(id).map(wishlistItemMapper::toDto);
    }

    /**
     * Delete the wishlistItem by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete WishlistItem : {}", id);
        wishlistItemRepository.deleteById(id);
        wishlistItemSearchRepository.deleteById(id);
    }

    /**
     * Search for the wishlistItem corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<WishlistItemDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of WishlistItems for query {}", query);
        return wishlistItemSearchRepository.search(query, pageable).map(wishlistItemMapper::toDto);
    }
}
