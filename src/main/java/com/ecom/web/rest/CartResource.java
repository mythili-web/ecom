package com.ecom.web.rest;

import com.ecom.config.Constants;
import com.ecom.domain.Cart;
import com.ecom.domain.Product;
import com.ecom.domain.UserProfile;
import com.ecom.repository.CartRepository;
import com.ecom.service.CartItemService;
import com.ecom.service.CartService;
import com.ecom.service.ProductService;
import com.ecom.service.UserProfileService;
import com.ecom.service.dto.AddCartItemDTO;
import com.ecom.service.dto.CartDTO;
import com.ecom.service.dto.CartItemDTO;
import com.ecom.service.dto.UpdateCartItemDTO;
import com.ecom.util.AppDataUtil;
import com.ecom.util.AppHelperUtil;
import com.ecom.web.rest.errors.BadRequestAlertException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.ecom.domain.Cart}.
 */
@RestController
@RequestMapping("/api")
public class CartResource {

    private final Logger log = LoggerFactory.getLogger(CartResource.class);

    private static final String ENTITY_NAME = "cart";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final CartService cartService;

    private final CartRepository cartRepository;

    private final CartItemService cartItemService;

    private final ProductService productService;

    private final UserProfileService userProfileService;

    @Autowired
    private AppDataUtil appDataUtil;

    public CartResource(
        CartService cartService,
        CartRepository cartRepository,
        CartItemService cartItemService,
        ProductService productService,
        UserProfileService userProfileService
    ) {
        this.cartService = cartService;
        this.cartRepository = cartRepository;
        this.cartItemService = cartItemService;
        this.productService = productService;
        this.userProfileService = userProfileService;
    }

    /**
     * {@code POST  /carts} : Create a new cart.
     *
     * @param cartDTO the cartDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new cartDTO, or with status {@code 400 (Bad Request)} if the cart has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/carts")
    public ResponseEntity<CartDTO> createCart(@Valid @RequestBody CartDTO cartDTO) throws URISyntaxException {
        log.debug("REST request to save Cart : {}", cartDTO);
        if (cartDTO.getId() != null) {
            throw new BadRequestAlertException("A new cart cannot already have an ID", ENTITY_NAME, "idexists");
        }
        CartDTO result = cartService.save(cartDTO);
        return ResponseEntity
            .created(new URI("/api/carts/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /carts/:id} : Updates an existing cart.
     *
     * @param id the id of the cartDTO to save.
     * @param cartDTO the cartDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated cartDTO,
     * or with status {@code 400 (Bad Request)} if the cartDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the cartDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/carts/{id}")
    public ResponseEntity<CartDTO> updateCart(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody CartDTO cartDTO
    ) throws URISyntaxException {
        log.debug("REST request to update Cart : {}, {}", id, cartDTO);
        if (cartDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, cartDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!cartRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        CartDTO result = cartService.update(cartDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, cartDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /carts/:id} : Partial updates given fields of an existing cart, field will ignore if it is null
     *
     * @param id the id of the cartDTO to save.
     * @param cartDTO the cartDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated cartDTO,
     * or with status {@code 400 (Bad Request)} if the cartDTO is not valid,
     * or with status {@code 404 (Not Found)} if the cartDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the cartDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/carts/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<CartDTO> partialUpdateCart(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody CartDTO cartDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update Cart partially : {}, {}", id, cartDTO);
        if (cartDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, cartDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!cartRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<CartDTO> result = cartService.partialUpdate(cartDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, cartDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /carts} : get all the carts.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of carts in body.
     */
    @GetMapping("/carts")
    public ResponseEntity<List<CartDTO>> getAllCarts(@org.springdoc.api.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of Carts");
        Page<CartDTO> page = cartService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /carts/:id} : get the "id" cart.
     *
     * @param id the id of the cartDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the cartDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/carts/{id}")
    public ResponseEntity<CartDTO> getCart(@PathVariable Long id) {
        log.debug("REST request to get Cart : {}", id);
        Optional<CartDTO> cartDTO = cartService.findOne(id);
        return ResponseUtil.wrapOrNotFound(cartDTO);
    }

    /**
     * {@code DELETE  /carts/:id} : delete the "id" cart.
     *
     * @param id the id of the cartDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/carts/{id}")
    public ResponseEntity<Void> deleteCart(@PathVariable Long id) {
        log.debug("REST request to delete Cart : {}", id);
        cartService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/carts?query=:query} : search for the cart corresponding
     * to the query.
     *
     * @param query the query of the cart search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/carts")
    public ResponseEntity<List<CartDTO>> searchCarts(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of Carts for query {}", query);
        Page<CartDTO> page = cartService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    @PostMapping("/cart/add")
    public ResponseEntity<Object> addProductToCart(@Valid @RequestBody AddCartItemDTO dto) {
        log.debug(": REST request to add product to cart: {}, {}", dto.getProductId(), dto.getQuantity());
        UserProfile userProfile = appDataUtil.getCurrentUserProfile();
        Product product = appDataUtil.getProductById(dto.getProductId());
        CartItemDTO item = cartService.addOrUpdateCartItem(dto, userProfile, product);
        return AppHelperUtil.prepareSuccessResponse(Constants.HTTP_OK, item);
    }

    @GetMapping("/cart/items")
    public ResponseEntity<Object> getCartItems() {
        log.debug("REST request to get cart items for current user");
        List<CartItemDTO> items = cartService.getCartItems();
        return AppHelperUtil.prepareSuccessResponse(Constants.HTTP_OK, items);
    }

    @PutMapping("/cart/update")
    public ResponseEntity<Object> updateCart(@Valid @RequestBody UpdateCartItemDTO dto) {
        log.debug("REST request to update cart item: {}", dto.getItemId());
        try {
            CartItemDTO updated = cartService.updateCartItem(dto);
            return AppHelperUtil.prepareSuccessResponse(Constants.HTTP_OK, updated);
        } catch (RuntimeException e) {
            return AppHelperUtil.prepareErrorResponse(Constants.HTTP_BAD_REQUEST, e.getMessage());
        }
    }

    @DeleteMapping("/cart/item/{itemId}")
    public ResponseEntity<Object> deleteCartItem(@PathVariable Long itemId) {
        log.debug("REST request to delete cart item: {}", itemId);
        try {
            UserProfile userProfile = appDataUtil.getCurrentUserProfile();
            Optional<Cart> userCartOpt = cartRepository.findByUserId(userProfile.getUser().getId());

            if (userCartOpt.isEmpty()) {
                return AppHelperUtil.prepareErrorResponse(Constants.HTTP_NOT_FOUND, "Cart not found");
            }

            Optional<CartItemDTO> itemOpt = cartItemService.findOne(itemId);
            if (itemOpt.isEmpty()) {
                return AppHelperUtil.prepareErrorResponse(Constants.HTTP_NOT_FOUND, Constants.NO_DATA_FOUND_MSG);
            }

            CartItemDTO item = itemOpt.get();

            // Verify that the cart item belongs to the current user's cart
            if (!item.getCart().getId().equals(userCartOpt.get().getId())) {
                return AppHelperUtil.prepareErrorResponse(Constants.HTTP_FORBIDDEN, "Access denied");
            }

            cartItemService.delete(itemId);
            return AppHelperUtil.prepareSuccessResponse(Constants.HTTP_OK, null);
        } catch (Exception e) {
            return AppHelperUtil.prepareErrorResponse(Constants.HTTP_INTERNAL_ERROR, "Failed to delete cart item");
        }
    }

    @GetMapping("/cart")
    public ResponseEntity<Object> getCurrentUserCart() {
        log.debug("REST request to get current user's cart");
        Optional<CartDTO> cartOpt = cartService.getCurrentUserCart();
        if (cartOpt.isEmpty()) {
            return AppHelperUtil.prepareErrorResponse(Constants.HTTP_NOT_FOUND, "Cart not found");
        }
        return AppHelperUtil.prepareSuccessResponse(Constants.HTTP_OK, cartOpt.get());
    }

    @GetMapping("/cart/summary")
    public ResponseEntity<Object> getCartSummary() {
        log.debug("REST request to get cart summary for current user");
        CartDTO summary = cartService.getCartSummary();
        return AppHelperUtil.prepareSuccessResponse(Constants.HTTP_OK, summary);
    }

    @DeleteMapping("/cart")
    public ResponseEntity<Object> clearCart() {
        log.debug("REST request to clear current user's cart");
        try {
            cartService.clearCurrentUserCart();
            return AppHelperUtil.prepareSuccessResponse(Constants.HTTP_OK, "Cart cleared successfully");
        } catch (Exception e) {
            return AppHelperUtil.prepareErrorResponse(Constants.HTTP_INTERNAL_ERROR, "Failed to clear cart");
        }
    }
}
