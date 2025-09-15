package com.ecom.service;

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

    @Transactional
    public String createCartForUser() {
        UserProfile userProfile = appDataUtil.getCurrentUserProfile();
        Long userId = userProfile.getUser().getId();
        Optional<Cart> opt = cartRepository.findByUserId(userId);
        if (opt.isPresent()) {
            return "Cart already exists";
        }
        Cart cart = new Cart();
        cart.setUser(new com.ecom.domain.UserProfile());
        cart.getUser().setId(userId);
        cart.setCreatedAt(Instant.now());
        cart.setSessionId("user-" + userId);
        cart.setStatus(CartStatus.ACTIVE);
        cart = cartRepository.save(cart);
        cartSearchRepository.index(cart);
        return "Created Successfully";
    }

    @Transactional(readOnly = true)
    public List<CartItemDTO> getCartItems() {
        UserProfile userProfile = appDataUtil.getCurrentUserProfile();
        Optional<Cart> cart = cartRepository.findByUserId(userProfile.getUser().getId());
        List<CartItem> items = cartItemRepository.findByCartId(cart.get().getId());
        List<CartItemDTO> dtos = new ArrayList<>();
        for (CartItem it : items) {
            dtos.add(cartItemMapper.toDto(it));
        }
        return dtos;
    }

    @Transactional
    public CartItemDTO addOrUpdateCartItem(AddCartItemDTO dto, UserProfile userProfile, Product product) {
        Long userId = userProfile.getUser().getId();
        boolean cartflag = appDataUtil.isCartCreatedByCurrentUser(userId);
        Optional<Cart> cartOpt = null;
        if (!cartflag) {
            createCartForUser();
        }

        cartOpt = cartRepository.findByUserId(userId);
        if (!cartOpt.isPresent()) {
            throw new RuntimeException("Cart not found for user id: " + userId);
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
