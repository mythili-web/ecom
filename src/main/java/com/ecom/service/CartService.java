package com.ecom.service;

import com.ecom.config.Constants;
import com.ecom.domain.Cart;
import com.ecom.domain.CartItem;
import com.ecom.domain.Product;
import com.ecom.domain.ProductMedia;
import com.ecom.domain.ProductPrice;
import com.ecom.domain.UserProfile;
import com.ecom.domain.enumeration.CartStatus;
import com.ecom.domain.enumeration.RoleCode;
import com.ecom.repository.CartItemRepository;
import com.ecom.repository.CartRepository;
import com.ecom.repository.ProductMediaRepository;
import com.ecom.repository.ProductRepository;
import com.ecom.repository.search.CartSearchRepository;
import com.ecom.service.dto.AddCartItemRequest;
import com.ecom.service.dto.CartDTO;
import com.ecom.service.dto.CartItemDTO;
import com.ecom.service.dto.ProductDTO;
import com.ecom.service.dto.UpdateCartItemRequest;
import com.ecom.service.mapper.CartItemMapper;
import com.ecom.service.mapper.CartMapper;
import com.ecom.service.mapper.ProductMapper;
import com.ecom.util.AppDataUtil;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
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
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @Autowired
    private AppDataUtil appDataUtil;

    public CartService(
        CartRepository cartRepository,
        CartMapper cartMapper,
        CartSearchRepository cartSearchRepository,
        CartItemRepository cartItemRepository,
        CartItemMapper cartItemMapper,
        ProductMediaRepository productMediaRepository,
        ProductRepository productRepository,
        ProductMapper productMapper
    ) {
        this.cartRepository = cartRepository;
        this.cartMapper = cartMapper;
        this.cartSearchRepository = cartSearchRepository;
        this.cartItemRepository = cartItemRepository;
        this.cartItemMapper = cartItemMapper;
        this.productMediaRepository = productMediaRepository;
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    /**
     * Enrich cart items with product details and images.
     */
    private void enrichCartItemsWithProductDetails(List<CartItemDTO> cartItems) {
        for (CartItemDTO item : cartItems) {
            if (item.getProduct() != null && item.getProduct().getId() != null) {
                // Load full product details
                Optional<Product> productOpt = productRepository.findById(item.getProduct().getId());
                if (productOpt.isPresent()) {
                    ProductDTO productDTO = productMapper.toDto(productOpt.get());
                    // Set the full product details
                    item.setProduct(productDTO);
                }

                // Load product image
                Optional<ProductMedia> mainImageOpt = productMediaRepository.findMainByProductId(item.getProduct().getId());
                if (mainImageOpt.isPresent()) {
                    item.getProduct().setImageUrl(mainImageOpt.get().getMediaUrl());
                }
            }
        }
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
        result.setItems(cartItemMapper.toDto(cartItemRepository.findByCartIdOrderByItemSeqId(cart.getId())));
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
        result.setItems(cartItemMapper.toDto(cartItemRepository.findByCartIdOrderByItemSeqId(cart.getId())));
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
                dto.setItems(cartItemMapper.toDto(cartItemRepository.findByCartIdOrderByItemSeqId(savedCart.getId())));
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
     * Get or create cart for current user.
     *
     * @return the cart DTO.
     */
    @Transactional
    public CartDTO getOrCreateUserCart() {
        log.debug("Request to get or create user cart");
        checkUserAccess();
        UserProfile userProfile = appDataUtil.getCurrentUserProfile();

        Optional<Cart> existingCart = cartRepository.findByUserIdAndStatus(userProfile.getId(), CartStatus.ACTIVE);
        if (existingCart.isPresent()) {
            Cart cart = existingCart.get();
            CartDTO dto = cartMapper.toDto(cart);
            dto.setItems(cartItemMapper.toDto(cartItemRepository.findByCartIdOrderByItemSeqId(cart.getId())));
            // Enrich with product details and images
            enrichCartItemsWithProductDetails(dto.getItems());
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
        dto.setItems(cartItemMapper.toDto(cartItemRepository.findByCartIdOrderByItemSeqId(cart.getId())));
        // Enrich with product details and images
        enrichCartItemsWithProductDetails(dto.getItems());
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
        CartDTO cartDTO = getOrCreateUserCart();
        Cart cart = cartMapper.toEntity(cartDTO);

        // Get product
        Product product = appDataUtil.getProductById(request.getProductId());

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

        // Recompute totals after adding item and persist once
        computeTotals(cart);
        cart.setUpdatedAt(Instant.now());
        cartRepository.save(cart);
        cartSearchRepository.index(cart);

        // Reload cart to ensure items collection is fresh and map items explicitly
        Cart freshCart = cartRepository.findById(cart.getId()).orElse(cart);
        CartDTO dto = cartMapper.toDto(freshCart);
        dto.setItems(cartItemMapper.toDto(cartItemRepository.findByCartIdOrderByItemSeqId(freshCart.getId())));
        // Enrich with product details and images
        enrichCartItemsWithProductDetails(dto.getItems());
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
        dto.setItems(cartItemMapper.toDto(cartItemRepository.findByCartIdOrderByItemSeqId(freshCart.getId())));
        // Enrich with product details and images
        enrichCartItemsWithProductDetails(dto.getItems());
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

        // Check if item belongs to current user's cart
        UserProfile userProfile = appDataUtil.getCurrentUserProfile();
        if (!cartItem.getCart().getUser().getId().equals(userProfile.getId())) {
            throw new RuntimeException(Constants.CART_ACCESS_DENIED_MSG);
        }

        Cart cart = cartItem.getCart();
        cartItemRepository.delete(cartItem);

        // Recompute totals after removal and persist once
        computeTotals(cart);
        cart.setUpdatedAt(Instant.now());
        cartRepository.save(cart);
        cartSearchRepository.index(cart);

        Cart freshCart = cartRepository.findById(cart.getId()).orElse(cart);
        CartDTO dto = cartMapper.toDto(freshCart);
        dto.setItems(cartItemMapper.toDto(cartItemRepository.findByCartIdOrderByItemSeqId(freshCart.getId())));
        // Enrich with product details and images
        enrichCartItemsWithProductDetails(dto.getItems());
        return dto;
    }

    /**
     * Compute cart totals (total items and total amount).
     *
     * @param cart the cart to compute totals for
     */
    private void computeTotals(Cart cart) {
        List<CartItem> items = cartItemRepository.findByCartIdOrderByItemSeqId(cart.getId());
        // totalItems should represent the number of distinct product records (cart lines),
        // not the sum of quantities. For example, if a cart item has quantity 6, it counts as 1.
        int totalItems = (items == null) ? 0 : items.size();
        BigDecimal totalAmount = BigDecimal.ZERO;
        if (items != null) {
            totalAmount = items.stream().map(CartItem::getTotalPrice).filter(p -> p != null).reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        cart.setTotalItems(totalItems);
        cart.setTotalAmount(totalAmount == null ? BigDecimal.ZERO : totalAmount);
    }
}
