package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.Wishlist;
import com.ecom.repository.WishlistRepository;
import com.ecom.repository.search.WishlistSearchRepository;
import com.ecom.service.dto.WishlistDTO;
import com.ecom.service.mapper.WishlistMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link Wishlist}.
 */
@Service
@Transactional
public class WishlistService {

    private final Logger log = LoggerFactory.getLogger(WishlistService.class);

    private final WishlistRepository wishlistRepository;

    private final WishlistMapper wishlistMapper;

    private final WishlistSearchRepository wishlistSearchRepository;

    public WishlistService(
        WishlistRepository wishlistRepository,
        WishlistMapper wishlistMapper,
        WishlistSearchRepository wishlistSearchRepository
    ) {
        this.wishlistRepository = wishlistRepository;
        this.wishlistMapper = wishlistMapper;
        this.wishlistSearchRepository = wishlistSearchRepository;
    }

    /**
     * Save a wishlist.
     *
     * @param wishlistDTO the entity to save.
     * @return the persisted entity.
     */
    public WishlistDTO save(WishlistDTO wishlistDTO) {
        log.debug("Request to save Wishlist : {}", wishlistDTO);
        Wishlist wishlist = wishlistMapper.toEntity(wishlistDTO);
        wishlist = wishlistRepository.save(wishlist);
        WishlistDTO result = wishlistMapper.toDto(wishlist);
        wishlistSearchRepository.index(wishlist);
        return result;
    }

    /**
     * Update a wishlist.
     *
     * @param wishlistDTO the entity to save.
     * @return the persisted entity.
     */
    public WishlistDTO update(WishlistDTO wishlistDTO) {
        log.debug("Request to update Wishlist : {}", wishlistDTO);
        Wishlist wishlist = wishlistMapper.toEntity(wishlistDTO);
        wishlist = wishlistRepository.save(wishlist);
        WishlistDTO result = wishlistMapper.toDto(wishlist);
        wishlistSearchRepository.index(wishlist);
        return result;
    }

    /**
     * Partially update a wishlist.
     *
     * @param wishlistDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<WishlistDTO> partialUpdate(WishlistDTO wishlistDTO) {
        log.debug("Request to partially update Wishlist : {}", wishlistDTO);

        return wishlistRepository
            .findById(wishlistDTO.getId())
            .map(existingWishlist -> {
                wishlistMapper.partialUpdate(existingWishlist, wishlistDTO);

                return existingWishlist;
            })
            .map(wishlistRepository::save)
            .map(savedWishlist -> {
                wishlistSearchRepository.save(savedWishlist);

                return savedWishlist;
            })
            .map(wishlistMapper::toDto);
    }

    /**
     * Get all the wishlists.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<WishlistDTO> findAll(Pageable pageable) {
        log.debug("Request to get all Wishlists");
        return wishlistRepository.findAll(pageable).map(wishlistMapper::toDto);
    }

    /**
     * Get one wishlist by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<WishlistDTO> findOne(Long id) {
        log.debug("Request to get Wishlist : {}", id);
        return wishlistRepository.findById(id).map(wishlistMapper::toDto);
    }

    /**
     * Delete the wishlist by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete Wishlist : {}", id);
        wishlistRepository.deleteById(id);
        wishlistSearchRepository.deleteById(id);
    }

    /**
     * Search for the wishlist corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<WishlistDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of Wishlists for query {}", query);
        return wishlistSearchRepository.search(query, pageable).map(wishlistMapper::toDto);
    }
}
