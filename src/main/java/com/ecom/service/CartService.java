package com.ecom.service;

import com.ecom.config.Constants;
import com.ecom.domain.Cart;
import com.ecom.domain.CartItem;
import com.ecom.domain.Product;
import com.ecom.domain.ProductMedia;
import com.ecom.domain.ProductPrice;
import com.ecom.domain.User;
import com.ecom.domain.UserProfile;
import com.ecom.domain.enumeration.CartStatus;
import com.ecom.domain.enumeration.RoleCode;
import com.ecom.repository.CartItemRepository;
import com.ecom.repository.CartRepository;
import com.ecom.repository.ProductMediaRepository;
import com.ecom.repository.search.CartSearchRepository;
import com.ecom.service.dto.AddCartItemRequest;
import com.ecom.service.dto.CartDTO;
import com.ecom.service.dto.CartItemDTO;
import com.ecom.service.dto.UpdateCartItemRequest;
import com.ecom.service.mapper.CartItemMapper;
import com.ecom.service.mapper.CartMapper;
import com.ecom.util.AppDataUtil;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link Cart}.
 */
@Service
@Transactional
public class CartService {

    private final Logger log = LoggerFactory.getLogger(CartService.class);

    private final CartRepository cartRepository;

    private final CartMapper cartMapper;

    private final CartSearchRepository cartSearchRepository;
    private final CartItemRepository cartItemRepository;
    private final CartItemMapper cartItemMapper;
    private final ProductMediaRepository productMediaRepository;

    @Autowired
    private AppDataUtil appDataUtil;

    @Autowired
    private EntityManager entityManager;

    public CartService(
        CartRepository cartRepository,
        CartMapper cartMapper,
        CartSearchRepository cartSearchRepository,
        CartItemRepository cartItemRepository,
        CartItemMapper cartItemMapper,
        ProductMediaRepository productMediaRepository
    ) {
        this.cartRepository = cartRepository;
        this.cartMapper = cartMapper;
        this.cartSearchRepository = cartSearchRepository;
        this.cartItemRepository = cartItemRepository;
        this.cartItemMapper = cartItemMapper;
        this.productMediaRepository = productMediaRepository;
    }

    /**
     * Compute total items and amount for a cart and set fields on the entity (no DB
     * write).
     */
    private void computeTotals(Cart cart) {
        List<CartItem> items = cartItemRepository.findByCartIdOrderByItemSeqId(cart.getId());
        // totalItems should represent number of distinct products (items), not the sum of quantities
        int totalItems = items == null ? 0 : items.size();
        java.math.BigDecimal totalAmount = items
            .stream()
            .map(CartItem::getTotalPrice)
            .filter(p -> p != null)
            .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);

        cart.setTotalItems(totalItems);
        cart.setTotalAmount(totalAmount);
    }

    /**
     * Save a cart.
     *
     * @param cartDTO the entity to save.
     * @return the persisted entity.
     */
    public CartDTO save(CartDTO cartDTO) {
        log.debug("Request to save Cart : {}", cartDTO);
        Cart cart = cartMapper.toEntity(cartDTO);
        // Load user with authorities before any operations to prevent
        // LazyInitializationException
        if (cart.getUser() != null && cart.getUser().getUser() != null) {
            cart.getUser().getUser().getAuthorities().size();
        }
        cart = cartRepository.save(cart);
        CartDTO result = cartMapper.toDto(cart);
        // Populate items explicitly
        List<CartItemDTO> items = cartItemMapper.toDto(cartItemRepository.findByCartIdOrderByItemSeqId(cart.getId()));
        setImageUrlsForCartItems(items);
        result.setItems(items);
        cartSearchRepository.index(cart);
        return result;
    }

    /**
     * Update a cart.
     *
     * @param cartDTO the entity to save.
     * @return the persisted entity.
     */
    public CartDTO update(CartDTO cartDTO) {
        log.debug("Request to update Cart : {}", cartDTO);
        Cart cart = cartMapper.toEntity(cartDTO);
        // Load user with authorities before any operations to prevent
        // LazyInitializationException
        if (cart.getUser() != null && cart.getUser().getUser() != null) {
            cart.getUser().getUser().getAuthorities().size();
        }
        cart = cartRepository.save(cart);
        CartDTO result = cartMapper.toDto(cart);
        List<CartItemDTO> items = cartItemMapper.toDto(cartItemRepository.findByCartIdOrderByItemSeqId(cart.getId()));
        setImageUrlsForCartItems(items);
        result.setItems(items);
        cartSearchRepository.index(cart);
        return result;
    }

    /**
     * Partially update a cart.
     *
     * @param cartDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<CartDTO> partialUpdate(CartDTO cartDTO) {
        log.debug("Request to partially update Cart : {}", cartDTO);

        return cartRepository
            .findById(cartDTO.getId())
            .map(existingCart -> {
                cartMapper.partialUpdate(existingCart, cartDTO);

                return existingCart;
            })
            .map(cartRepository::save)
            .map(savedCart -> {
                cartSearchRepository.save(savedCart);

                return savedCart;
            })
            .map(savedCart -> {
                CartDTO dto = cartMapper.toDto(savedCart);
                List<CartItemDTO> items = cartItemMapper.toDto(cartItemRepository.findByCartIdOrderByItemSeqId(savedCart.getId()));
                setImageUrlsForCartItems(items);
                dto.setItems(items);
                return dto;
            });
    }

    /**
     * Get all the carts.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<CartDTO> findAll(Pageable pageable) {
        log.debug("Request to get all Carts");
        return cartRepository.findAll(pageable).map(cartMapper::toDto);
    }

    /**
     * Get one cart by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<CartDTO> findOne(Long id) {
        log.debug("Request to get Cart : {}", id);
        return cartRepository.findById(id).map(cartMapper::toDto);
    }

    /**
     * Delete the cart by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete Cart : {}", id);
        cartRepository.deleteById(id);
        cartSearchRepository.deleteById(id);
    }

    /**
     * Search for the cart corresponding to the query.
     *
     * @param query    the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<CartDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of Carts for query {}", query);
        return cartSearchRepository.search(query, pageable).map(cartMapper::toDto);
    }

    /**
     * Check if current user has access to cart operations.
     */
    private void checkUserAccess() {
        if (!appDataUtil.hasCurrentUserRole(RoleCode.CUSTOMER)) {
            throw new RuntimeException(Constants.CART_ACCESS_DENIED_CUSTOMER_MSG);
        }
    }

    /**
     * Set image URLs for cart items by fetching main ProductMedia.
     */
    private void setImageUrlsForCartItems(List<CartItemDTO> cartItemDTOs) {
        if (cartItemDTOs.isEmpty()) {
            return;
        }

        // Get all product IDs from cart items
        List<Long> productIds = cartItemDTOs
            .stream()
            .filter(item -> item.getProduct() != null && item.getProduct().getId() != null)
            .map(item -> item.getProduct().getId())
            .distinct()
            .collect(Collectors.toList());

        if (productIds.isEmpty()) {
            return;
        }

        // Fetch all main media for these products in a single query
        List<ProductMedia> mediaList = productMediaRepository.findMainByProductIds(productIds);

        // Create a map of productId -> main media URL
        Map<Long, String> productMediaMap = new java.util.HashMap<>();
        for (ProductMedia media : mediaList) {
            if (media.getProduct() != null && media.getIsMain() != null && media.getIsMain()) {
                productMediaMap.putIfAbsent(media.getProduct().getId(), media.getMediaUrl());
            }
        }

        // Set image URLs on cart items
        for (CartItemDTO item : cartItemDTOs) {
            if (item.getProduct() != null && item.getProduct().getId() != null) {
                String imageUrl = productMediaMap.get(item.getProduct().getId());
                if (imageUrl != null) {
                    item.setImageUrl(imageUrl);
                }
            }
        }
    }

    /**
     * Get or create cart for current user.
     *
     * @return the cart DTO.
     */
    @Transactional
    public CartDTO getOrCreateUserCart() {
        log.debug("Request to get or create user cart");
        checkUserAccess();
        User tempUser = appDataUtil.getCurrentUser();
        UserProfile userProfile = appDataUtil.getCurrentUserProfile();

        Optional<Cart> existingCart = cartRepository.findByUserIdAndStatus(userProfile.getId(), CartStatus.ACTIVE);
        if (existingCart.isPresent()) {
            Cart cart = existingCart.get();
            CartDTO dto = cartMapper.toDto(cart);
            List<CartItemDTO> items = cartItemMapper.toDto(cartItemRepository.findByCartIdOrderByItemSeqId(cart.getId()));
            setImageUrlsForCartItems(items);
            dto.setItems(items);
            return dto;
        }

        // Create new cart
        Cart cart = new Cart();
        cart.setUser(userProfile);
        cart.setSessionId(Constants.CART_SESSION_PREFIX + userProfile.getId());
        cart.setStatus(CartStatus.ACTIVE);
        cart.setCreatedAt(Instant.now());
        cart.setUpdatedAt(Instant.now());

        cart = cartRepository.save(cart);
        cartSearchRepository.index(cart);
        CartDTO dto = cartMapper.toDto(cart);
        List<CartItemDTO> items = cartItemMapper.toDto(cartItemRepository.findByCartIdOrderByItemSeqId(cart.getId()));
        setImageUrlsForCartItems(items);
        dto.setItems(items);
        return dto;
    }

    /**
     * Clear user's cart.
     */
    @Transactional
    public void clearUserCart() {
        log.debug("Request to clear user cart");
        checkUserAccess();
        UserProfile userProfile = appDataUtil.getCurrentUserProfile();

        Optional<Cart> cartOpt = cartRepository.findByUserIdAndStatus(userProfile.getId(), CartStatus.ACTIVE);
        if (cartOpt.isPresent()) {
            Cart cart = cartOpt.get();
            // Delete all cart items
            cartItemRepository.deleteByCartId(cart.getId());
            // Update cart
            cart.setUpdatedAt(Instant.now());
            cartRepository.save(cart);
            cartSearchRepository.index(cart);
        }
    }

    /**
     * Add item to user's cart.
     *
     * @param request the request containing productId, variantId, quantity, and
     *                countryId
     * @return the cart item DTO
     */
    @Transactional
    public CartDTO addItemToCart(AddCartItemRequest request) {
        log.debug("Request to add item to cart: {}", request);
        checkUserAccess();

        // Get or create cart
        UserProfile userProfile = appDataUtil.getCurrentUserProfile();
        Optional<Cart> existingCart = cartRepository.findByUserIdAndStatus(userProfile.getId(), CartStatus.ACTIVE);
        Cart cart;
        if (existingCart.isPresent()) {
            cart = existingCart.get();
        } else {
            cart = new Cart();
            cart.setUser(userProfile);
            cart.setSessionId(Constants.CART_SESSION_PREFIX + userProfile.getId());
            cart.setStatus(CartStatus.ACTIVE);
            cart.setCreatedAt(Instant.now());
            cart.setUpdatedAt(Instant.now());
            cart = cartRepository.save(cart);
            cartSearchRepository.index(cart);
        }

        // Get product
        Product product = appDataUtil.getProductById(request.getProductId());

        // Check if product already exists in cart
        Optional<CartItem> existingCartItem = cartItemRepository.findByCartIdAndProductId(cart.getId(), request.getProductId());

        if (existingCartItem.isPresent()) {
            // Update existing item quantity
            CartItem cartItem = existingCartItem.get();
            int newQuantity = cartItem.getQuantity() + request.getQuantity();
            if (newQuantity > product.getMaximumQuantity()) {
                cartItem.setQuantity(product.getMaximumQuantity());
            } else {
                cartItem.setQuantity(newQuantity);
            }

            // Recalculate total price
            cartItem.setTotalPrice(cartItem.getUnitPrice().multiply(BigDecimal.valueOf(newQuantity)));

            cartItem = cartItemRepository.save(cartItem);
        } else {
            // Create new cart item
            // Get next item sequence
            List<CartItem> existingItems = cartItemRepository.findByCartIdOrderByItemSeqId(cart.getId());
            int nextSeqId = existingItems.stream().mapToInt(CartItem::getItemSeqId).max().orElse(0) + 1;

            // Create cart item
            CartItem cartItem = new CartItem();
            cartItem.setCart(cart);
            cartItem.setProduct(product);
            cartItem.setQuantity(request.getQuantity());
            cartItem.setItemSeqId(nextSeqId);
            cartItem.setAddedAt(Instant.now());

            // Get product price for the country
            ProductPrice productPrice = appDataUtil.getProductPriceByProductIdAndCountryId(request.getProductId(), request.getCountryId());

            // Set price from product pricing
            cartItem.setUnitPrice(productPrice.getDiscountPrice());
            cartItem.setTotalPrice(cartItem.getUnitPrice().multiply(BigDecimal.valueOf(request.getQuantity())));

            if (request.getVariantId() != null) {
                // TODO: Set variant
            }

            cartItem = cartItemRepository.save(cartItem);
        }

        // Recompute totals after adding/updating item and persist once
        computeTotals(cart);
        cart.setUpdatedAt(Instant.now());
        cartRepository.save(cart);
        cartSearchRepository.index(cart);

        // Reload cart to ensure items collection is fresh and map items explicitly
        Cart freshCart = cartRepository.findById(cart.getId()).orElse(cart);
        CartDTO dto = cartMapper.toDto(freshCart);
        List<CartItemDTO> items = cartItemMapper.toDto(cartItemRepository.findByCartIdOrderByItemSeqId(freshCart.getId()));
        setImageUrlsForCartItems(items);
        dto.setItems(items);
        return dto;
    }

    /**
     * Update cart item quantity.
     *
     * @param itemId  the cart item id
     * @param request the request containing new quantity
     * @return the updated cart DTO
     */
    @Transactional
    public CartDTO updateCartItem(Long itemId, UpdateCartItemRequest request) {
        log.debug("Request to update cart item: itemId={}, quantity={}", itemId, request.getQuantity());
        checkUserAccess();

        Optional<CartItem> cartItemOpt = cartItemRepository.findById(itemId);
        if (!cartItemOpt.isPresent()) {
            throw new RuntimeException(Constants.CART_ITEM_NOT_FOUND_MSG);
        }

        CartItem cartItem = cartItemOpt.get();

        // Check if item belongs to current user's cart
        UserProfile userProfile = appDataUtil.getCurrentUserProfile();
        if (!cartItem.getCart().getUser().getId().equals(userProfile.getId())) {
            throw new RuntimeException(Constants.CART_ACCESS_DENIED_MSG);
        }

        cartItem.setQuantity(request.getQuantity());
        cartItem.setTotalPrice(cartItem.getUnitPrice().multiply(BigDecimal.valueOf(request.getQuantity())));

        cartItemRepository.save(cartItem);

        // Recompute totals after quantity update and persist once
        Cart cart = cartItem.getCart();
        computeTotals(cart);
        cart.setUpdatedAt(Instant.now());
        cartRepository.save(cart);
        cartSearchRepository.index(cart);

        Cart freshCart = cartRepository.findById(cart.getId()).orElse(cart);
        CartDTO dto = cartMapper.toDto(freshCart);
        List<CartItemDTO> items = cartItemMapper.toDto(cartItemRepository.findByCartIdOrderByItemSeqId(freshCart.getId()));
        setImageUrlsForCartItems(items);
        dto.setItems(items);
        return dto;
    }

    /**
     * Remove item from cart.
     *
     * @param itemId the cart item id
     * @return the updated cart DTO
     */
    @Transactional
    public CartDTO removeCartItem(Long itemId) {
        log.debug("Request to remove cart item: itemId={}", itemId);
        checkUserAccess();

        Optional<CartItem> cartItemOpt = cartItemRepository.findById(itemId);
        if (!cartItemOpt.isPresent()) {
            throw new RuntimeException(Constants.CART_ITEM_NOT_FOUND_MSG);
        }

        CartItem cartItem = cartItemOpt.get();
        log.debug("Found cart item to delete: {}", cartItem.getId());

        // Check if item belongs to current user's cart
        UserProfile userProfile = appDataUtil.getCurrentUserProfile();
        if (!cartItem.getCart().getUser().getId().equals(userProfile.getId())) {
            throw new RuntimeException(Constants.CART_ACCESS_DENIED_MSG);
        }

        Cart cart = cartItem.getCart();
        Long cartId = cart.getId();
        log.debug("Cart ID: {}, deleting cart item: {}", cartId, itemId);

        // Delete the cart item
        cartItemRepository.delete(cartItem);
        log.debug("Cart item deleted from repository");

        // Verify the item was actually deleted
        Optional<CartItem> verifyDeletion = cartItemRepository.findById(itemId);
        if (verifyDeletion.isPresent()) {
            log.error("Cart item {} was not actually deleted from database!", itemId);
            throw new RuntimeException("Failed to delete cart item from database");
        }
        log.debug("Cart item deletion verified");

        // Get a fresh cart instance from database to avoid any cached references
        Cart freshCart = cartRepository.findById(cartId).orElseThrow(() -> new RuntimeException("Cart not found after item removal"));

        // Recompute totals after removal and persist
        computeTotals(freshCart);
        freshCart.setUpdatedAt(Instant.now());
        cartRepository.save(freshCart);
        log.debug("Cart updated with new totals");

        // Index in search repository (don't let this fail the main transaction)
        try {
            cartSearchRepository.index(freshCart);
            log.debug("Cart indexed in search repository");
        } catch (Exception e) {
            log.warn("Failed to index cart in search repository, but database transaction will continue: {}", e.getMessage());
        }

        // Get fresh cart items from database
        CartDTO dto = cartMapper.toDto(freshCart);
        List<CartItemDTO> items = cartItemMapper.toDto(cartItemRepository.findByCartIdOrderByItemSeqId(freshCart.getId()));
        setImageUrlsForCartItems(items);
        dto.setItems(items);

        log.debug("Returning updated cart with {} items", items.size());
        return dto;
    }
}
