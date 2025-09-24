package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.ProductAvailability;
import com.ecom.domain.ProductMedia;
import com.ecom.domain.ProductPrice;
import com.ecom.domain.WishlistItem;
import com.ecom.repository.ProductAvailabilityRepository;
import com.ecom.repository.ProductMediaRepository;
import com.ecom.repository.ProductPriceRepository;
import com.ecom.repository.WishlistItemRepository;
import com.ecom.repository.search.WishlistItemSearchRepository;
import com.ecom.service.dto.ProductPLPDTO;
import com.ecom.service.dto.WishlistItemDTO;
import com.ecom.service.dto.WishlistItemPLPDTO;
import com.ecom.service.mapper.WishlistItemMapper;
import java.util.List;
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

    private final ProductPriceRepository productPriceRepository;

    private final ProductMediaRepository productMediaRepository;

    private final ProductAvailabilityRepository productAvailabilityRepository;

    public WishlistItemService(
        WishlistItemRepository wishlistItemRepository,
        WishlistItemMapper wishlistItemMapper,
        WishlistItemSearchRepository wishlistItemSearchRepository,
        ProductPriceRepository productPriceRepository,
        ProductMediaRepository productMediaRepository,
        ProductAvailabilityRepository productAvailabilityRepository
    ) {
        this.wishlistItemRepository = wishlistItemRepository;
        this.wishlistItemMapper = wishlistItemMapper;
        this.wishlistItemSearchRepository = wishlistItemSearchRepository;
        this.productPriceRepository = productPriceRepository;
        this.productMediaRepository = productMediaRepository;
        this.productAvailabilityRepository = productAvailabilityRepository;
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

    /**
     * Get all wishlist items for a specific user with country-specific prices and images.
     *
     * @param userId the id of the user.
     * @param countryId the id of the country for pricing.
     * @return the list of wishlist items.
     */
    @Transactional(readOnly = true)
    public List<WishlistItemPLPDTO> getUserWishlistItems(Long userId, Long countryId) {
        log.debug("Request to get all WishlistItems for user : {} with country : {}", userId, countryId);
        List<WishlistItem> wishlistItems = wishlistItemRepository.findByWishlistUserId(userId);

        return wishlistItems
            .stream()
            .map(wishlistItem -> {
                WishlistItemPLPDTO dto = new WishlistItemPLPDTO();
                dto.setId(wishlistItem.getId());
                dto.setAddedAt(wishlistItem.getAddedAt());

                if (wishlistItem.getProduct() != null) {
                    ProductPLPDTO productDto = new ProductPLPDTO();
                    productDto.id = wishlistItem.getProduct().getId();
                    productDto.name = wishlistItem.getProduct().getName();
                    productDto.averageRating = wishlistItem.getProduct().getAverageRating();
                    productDto.totalReviews = wishlistItem.getProduct().getTotalReviews();

                    // Get country-specific price
                    Optional<ProductPrice> priceOpt = productPriceRepository.findActiveByProductIdAndCountryId(
                        wishlistItem.getProduct().getId(),
                        countryId
                    );
                    if (priceOpt.isPresent()) {
                        ProductPrice price = priceOpt.get();
                        productDto.basePrice = price.getBasePrice().doubleValue();
                        productDto.discountPrice = price.getDiscountPrice() != null ? price.getDiscountPrice().doubleValue() : null;
                    }

                    // Get product image
                    List<ProductMedia> mediaList = productMediaRepository.findByProductIdAndIsActiveOrderBySortOrderAsc(
                        wishlistItem.getProduct().getId(),
                        true
                    );
                    if (!mediaList.isEmpty()) {
                        productDto.mediaUrl = mediaList.get(0).getMediaUrl();
                    }

                    // Get product availability
                    Optional<ProductAvailability> availabilityOpt = productAvailabilityRepository.findByProductIdAndCountryId(
                        wishlistItem.getProduct().getId(),
                        countryId
                    );
                    productDto.productAvailability = availabilityOpt.map(ProductAvailability::getIsAvailable).orElse(false);

                    dto.setProduct(productDto);
                }

                return dto;
            })
            .toList();
    }

    /**
     * Check if product is already in user's wishlist.
     *
     * @param userId the id of the user.
     * @param productId the id of the product.
     * @return true if product is in wishlist.
     */
    @Transactional(readOnly = true)
    public boolean isProductInUserWishlist(Long userId, Long productId) {
        log.debug("Request to check if product {} is in wishlist for user : {}", productId, userId);
        return wishlistItemRepository.findByWishlistUserIdAndProductId(userId, productId).isPresent();
    }

    /**
     * Add product to user's default wishlist.
     *
     * @param userId the id of the user.
     * @param productId the id of the product.
     * @param wishlistId the id of the wishlist.
     * @return the created wishlist item.
     */
    public WishlistItemDTO addProductToUserWishlist(Long userId, Long productId, Long wishlistId) {
        log.debug("Request to add product {} to wishlist {} for user : {}", productId, wishlistId, userId);

        // Check if already exists
        Optional<WishlistItem> existing = wishlistItemRepository.findByWishlistUserIdAndProductId(userId, productId);
        if (existing.isPresent()) {
            return wishlistItemMapper.toDto(existing.get());
        }

        // Create new wishlist item
        WishlistItemDTO wishlistItemDTO = new WishlistItemDTO();
        wishlistItemDTO.setAddedAt(java.time.Instant.now());
        wishlistItemDTO.setProduct(new com.ecom.service.dto.ProductDTO());
        wishlistItemDTO.getProduct().setId(productId);
        wishlistItemDTO.setWishlist(new com.ecom.service.dto.WishlistDTO());
        wishlistItemDTO.getWishlist().setId(wishlistId);

        return save(wishlistItemDTO);
    }

    /**
     * Remove product from user's wishlist.
     *
     * @param userId the id of the user.
     * @param productId the id of the product.
     */
    public void removeProductFromUserWishlist(Long userId, Long productId) {
        log.debug("Request to remove product {} from wishlist for user : {}", productId, userId);
        Optional<WishlistItem> existing = wishlistItemRepository.findByWishlistUserIdAndProductId(userId, productId);
        if (existing.isPresent()) {
            delete(existing.get().getId());
        }
    }

    /**
     * Get the count of wishlist items for a user.
     *
     * @param userId the id of the user.
     * @return the count of wishlist items.
     */
    @Transactional(readOnly = true)
    public Long getUserWishlistItemsCount(Long userId) {
        log.debug("Request to get wishlist items count for user : {}", userId);
        return wishlistItemRepository.countByWishlistUserId(userId);
    }
}
