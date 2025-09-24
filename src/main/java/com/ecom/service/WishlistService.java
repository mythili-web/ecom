package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.Wishlist;
import com.ecom.repository.WishlistRepository;
import com.ecom.repository.search.WishlistSearchRepository;
import com.ecom.service.dto.WishlistDTO;
import com.ecom.service.mapper.WishlistMapper;
import java.util.List;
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

    /**
     * Get all wishlists for a specific user.
     *
     * @param userId the id of the user.
     * @return the list of wishlists.
     */
    @Transactional(readOnly = true)
    public List<WishlistDTO> getUserWishlists(Long userId) {
        log.debug("Request to get all Wishlists for user : {}", userId);
        return wishlistRepository.findByUserId(userId).stream().map(wishlistMapper::toDto).toList();
    }

    /**
     * Get one wishlist by id for a specific user.
     *
     * @param userId the id of the user.
     * @param wishlistId the id of the wishlist.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<WishlistDTO> getUserWishlist(Long userId, Long wishlistId) {
        log.debug("Request to get Wishlist : {} for user : {}", wishlistId, userId);
        return wishlistRepository.findByUserIdAndId(userId, wishlistId).map(wishlistMapper::toDto);
    }

    /**
     * Create a wishlist for a specific user.
     *
     * @param wishlistDTO the entity to save.
     * @param userId the id of the user.
     * @return the persisted entity.
     */
    public WishlistDTO createUserWishlist(WishlistDTO wishlistDTO, Long userId) {
        log.debug("Request to create Wishlist : {} for user : {}", wishlistDTO, userId);
        // Set the user for the wishlist
        wishlistDTO.setUser(new com.ecom.service.dto.UserProfileDTO());
        wishlistDTO.getUser().setId(userId);
        return save(wishlistDTO);
    }

    /**
     * Update a wishlist for a specific user.
     *
     * @param wishlistDTO the entity to update.
     * @param userId the id of the user.
     * @return the persisted entity.
     */
    public Optional<WishlistDTO> updateUserWishlist(WishlistDTO wishlistDTO, Long userId) {
        log.debug("Request to update Wishlist : {} for user : {}", wishlistDTO, userId);
        Optional<Wishlist> existingWishlist = wishlistRepository.findByUserIdAndId(userId, wishlistDTO.getId());
        if (existingWishlist.isPresent()) {
            return partialUpdate(wishlistDTO);
        }
        return Optional.empty();
    }

    /**
     * Delete a wishlist for a specific user.
     *
     * @param userId the id of the user.
     * @param wishlistId the id of the wishlist.
     */
    public void deleteUserWishlist(Long userId, Long wishlistId) {
        log.debug("Request to delete Wishlist : {} for user : {}", wishlistId, userId);
        Optional<Wishlist> wishlist = wishlistRepository.findByUserIdAndId(userId, wishlistId);
        if (wishlist.isPresent()) {
            delete(wishlistId);
        }
    }

    /**
     * Get or create default wishlist for a specific user.
     *
     * @param userId the id of the user.
     * @return the default wishlist.
     */
    public WishlistDTO getOrCreateDefaultWishlist(Long userId) {
        log.debug("Request to get or create default wishlist for user : {}", userId);
        Optional<Wishlist> existingDefault = wishlistRepository.findByUserIdAndIsDefaultTrue(userId);
        if (existingDefault.isPresent()) {
            return wishlistMapper.toDto(existingDefault.get());
        }

        // Create default wishlist
        WishlistDTO defaultWishlist = new WishlistDTO();
        defaultWishlist.setName("My Wishlist");
        defaultWishlist.setIsDefault(true);
        defaultWishlist.setIsPublic(false);
        defaultWishlist.setCreatedAt(java.time.Instant.now());
        return createUserWishlist(defaultWishlist, userId);
    }
}
