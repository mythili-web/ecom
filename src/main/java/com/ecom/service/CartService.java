package com.ecom.service;

import com.ecom.config.Constants;
import com.ecom.domain.Cart;
import com.ecom.domain.CartItem;
import com.ecom.domain.Product;
import com.ecom.domain.UserProfile;
import com.ecom.domain.enumeration.CartStatus;
import com.ecom.repository.CartItemRepository;
import com.ecom.repository.CartRepository;
import com.ecom.repository.search.CartSearchRepository;
import com.ecom.service.dto.AddCartItemDTO;
import com.ecom.service.dto.CartDTO;
import com.ecom.service.dto.CartItemDTO;
import com.ecom.service.dto.UpdateCartItemDTO;
import com.ecom.service.mapper.CartItemMapper;
import com.ecom.service.mapper.CartMapper;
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

    @Autowired
    private AppDataUtil appDataUtil;

    public CartService(
        CartRepository cartRepository,
        CartMapper cartMapper,
        CartSearchRepository cartSearchRepository,
        CartItemRepository cartItemRepository,
        CartItemMapper cartItemMapper
    ) {
        this.cartRepository = cartRepository;
        this.cartMapper = cartMapper;
        this.cartSearchRepository = cartSearchRepository;
        this.cartItemRepository = cartItemRepository;
        this.cartItemMapper = cartItemMapper;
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
        // Load user with authorities before any operations to prevent LazyInitializationException
        if (cart.getUser() != null && cart.getUser().getUser() != null) {
            cart.getUser().getUser().getAuthorities().size();
        }
        cart = cartRepository.save(cart);
        CartDTO result = cartMapper.toDto(cart);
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
        // Load user with authorities before any operations to prevent LazyInitializationException
        if (cart.getUser() != null && cart.getUser().getUser() != null) {
            cart.getUser().getUser().getAuthorities().size();
        }
        cart = cartRepository.save(cart);
        CartDTO result = cartMapper.toDto(cart);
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
            .map(cartMapper::toDto);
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

    @Transactional(readOnly = true)
    public Optional<CartDTO> findByUserId(Long userId) {
        return cartRepository.findByUserId(userId).map(cartMapper::toDto);
    }

    @Transactional(readOnly = true)
    public List<CartItemDTO> getCartItems() {
        UserProfile userProfile = appDataUtil.getCurrentUserProfile();
        Optional<Cart> cartOpt = cartRepository.findByUserId(userProfile.getUser().getId());

        if (cartOpt.isEmpty()) {
            return new ArrayList<>();
        }

        List<CartItem> items = cartItemRepository.findByCartId(cartOpt.get().getId());
        List<CartItemDTO> dtos = new ArrayList<>();
        for (CartItem item : items) {
            dtos.add(cartItemMapper.toDto(item));
        }
        return dtos;
    }

    @Transactional
    public CartItemDTO addOrUpdateCartItem(AddCartItemDTO dto, UserProfile userProfile, Product product) {
        // Ensure user authorities are loaded before any database operations
        if (userProfile.getUser() != null) {
            userProfile.getUser().getAuthorities().size();
        }

        boolean cartflag = appDataUtil.isCartCreatedByCurrentUser(userProfile.getId());
        Optional<Cart> cartOpt = null;
        if (!cartflag) {
            Cart cart = new Cart();
            cart.setUser(userProfile);
            cart.setCreatedAt(Instant.now());
            cart.setSessionId(Constants.CART_SESSION_PREFIX + userProfile.getId());
            cart.setStatus(CartStatus.ACTIVE);
            cart.setCreatedAt(Instant.now());
            cart.setUpdatedAt(Instant.now());

            cart = cartRepository.save(cart);
            cartSearchRepository.index(cart);
        }

        cartOpt = cartRepository.findByUserId(userProfile.getId());
        if (!cartOpt.isPresent()) {
            throw new RuntimeException("Cart not found for user id: " + userProfile.getUser().getId());
        }

        Cart cart = cartOpt.get();

        // find existing item by product in cart
        List<CartItem> items = cartItemRepository.findByCartId(cart.getId());
        for (CartItem it : items) {
            if (it.getProduct() != null && it.getProduct().getId().equals(product.getId())) {
                it.setQuantity(dto.getQuantity());
                it.setTotalPrice(it.getUnitPrice().multiply(BigDecimal.valueOf(dto.getQuantity())));
                it = cartItemRepository.save(it);
                return cartItemMapper.toDto(it);
            }
        }
        CartItem newItem = new CartItem();
        newItem.setCart(cart);
        newItem.setProduct(product);
        newItem.setQuantity(dto.getQuantity());
        newItem.setUnitPrice(dto.getUnitPrice());
        newItem.setTotalPrice(dto.getTotalPrice().multiply(BigDecimal.valueOf(dto.getQuantity())));
        newItem.setAddedAt(Instant.now());
        newItem.setItemSeqId(items.size() + 1);
        newItem = cartItemRepository.save(newItem);
        return cartItemMapper.toDto(newItem);
    }

    @Transactional
    public void clearCart(Long cartId) {
        List<CartItem> items = cartItemRepository.findByCartId(cartId);
        for (CartItem it : items) {
            cartItemRepository.delete(it);
        }
    }

    @Transactional
    public CartItemDTO updateCartItem(UpdateCartItemDTO dto) {
        UserProfile userProfile = appDataUtil.getCurrentUserProfile();
        Optional<Cart> userCartOpt = cartRepository.findByUserId(userProfile.getUser().getId());

        if (userCartOpt.isEmpty()) {
            throw new RuntimeException("No cart found for current user");
        }

        Optional<CartItem> itemOpt = cartItemRepository.findById(dto.getItemId());
        if (itemOpt.isEmpty()) {
            throw new RuntimeException("Cart item not found");
        }

        CartItem item = itemOpt.get();

        // Verify that the cart item belongs to the current user's cart
        if (!item.getCart().getId().equals(userCartOpt.get().getId())) {
            throw new RuntimeException("Cart item does not belong to current user");
        }

        // Update quantity and recalculate total price
        item.setQuantity(dto.getQuantity());
        if (item.getUnitPrice() != null) {
            item.setTotalPrice(item.getUnitPrice().multiply(BigDecimal.valueOf(dto.getQuantity())));
        }

        item = cartItemRepository.save(item);
        return cartItemMapper.toDto(item);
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

    @Transactional(readOnly = true)
    public Optional<CartDTO> getCurrentUserCart() {
        UserProfile userProfile = appDataUtil.getCurrentUserProfile();
        return cartRepository.findByUserId(userProfile.getUser().getId()).map(cartMapper::toDto);
    }

    @Transactional(readOnly = true)
    public CartDTO getCartSummary() {
        UserProfile userProfile = appDataUtil.getCurrentUserProfile();
        Optional<Cart> cartOpt = cartRepository.findByUserId(userProfile.getUser().getId());

        if (cartOpt.isEmpty()) {
            // Return empty cart summary
            CartDTO emptyCart = new CartDTO();
            emptyCart.setTotalItems(0);
            emptyCart.setTotalAmount(BigDecimal.ZERO);
            emptyCart.setCurrency(Constants.DEFAULT_CURRENCY);
            return emptyCart;
        }

        Cart cart = cartOpt.get();
        List<CartItem> items = cartItemRepository.findByCartId(cart.getId());

        CartDTO summary = cartMapper.toDto(cart);
        summary.setTotalItems(items.size());
        summary.setTotalAmount(
            items
                .stream()
                .map(item -> item.getTotalPrice() != null ? item.getTotalPrice() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
        );
        summary.setCurrency(Constants.DEFAULT_CURRENCY);

        return summary;
    }

    @Transactional
    public void clearCurrentUserCart() {
        UserProfile userProfile = appDataUtil.getCurrentUserProfile();
        Optional<Cart> cartOpt = cartRepository.findByUserId(userProfile.getUser().getId());

        if (cartOpt.isPresent()) {
            clearCart(cartOpt.get().getId());
        }
    }

    /**
     * Search for the cart corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<CartDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of Carts for query {}", query);
        return cartSearchRepository.search(query, pageable).map(cartMapper::toDto);
    }
}
