package com.ecom.web.rest;

import com.ecom.config.Constants;
import com.ecom.domain.Role;
import com.ecom.domain.UserProfile;
import com.ecom.domain.Vendor;
import com.ecom.domain.enumeration.OrderStatus;
import com.ecom.domain.enumeration.PaymentStatus;
import com.ecom.repository.OrderRepository;
import com.ecom.repository.VendorRepository;
import com.ecom.service.OrderQueryService;
import com.ecom.service.OrderService;
import com.ecom.service.criteria.OrderCriteria;
import com.ecom.service.dto.CheckoutRequestDTO;
import com.ecom.service.dto.OrderDTO;
import com.ecom.service.dto.OrderItemWithDetailsDTO;
import com.ecom.service.dto.OrderSummaryDTO;
import com.ecom.service.mapper.OrderSummaryMapper;
import com.ecom.util.AppDataUtil;
import com.ecom.util.AppHelperUtil;
import com.ecom.web.rest.errors.BadRequestAlertException;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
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
import tech.jhipster.service.filter.InstantFilter;
import tech.jhipster.service.filter.LongFilter;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.ecom.domain.Order}.
 */
@RestController
@RequestMapping("/api")
public class OrderResource {

    private final Logger log = LoggerFactory.getLogger(OrderResource.class);

    private static final String ENTITY_NAME = "order";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final OrderService orderService;

    private final OrderRepository orderRepository;

    private final OrderQueryService orderQueryService;

    private final OrderSummaryMapper orderSummaryMapper;

    private final VendorRepository vendorRepository;

    @Autowired
    private AppDataUtil appDataUtil;

    public OrderResource(
        OrderService orderService,
        OrderRepository orderRepository,
        OrderQueryService orderQueryService,
        OrderSummaryMapper orderSummaryMapper,
        VendorRepository vendorRepository
    ) {
        this.orderService = orderService;
        this.orderRepository = orderRepository;
        this.orderQueryService = orderQueryService;
        this.orderSummaryMapper = orderSummaryMapper;
        this.vendorRepository = vendorRepository;
    }

    /**
     * {@code POST  /orders} : Create a new order.
     *
     * @param orderDTO the orderDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new orderDTO, or with status {@code 400 (Bad Request)} if the order has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/orders")
    public ResponseEntity<OrderDTO> createOrder(@Valid @RequestBody OrderDTO orderDTO) throws URISyntaxException {
        log.debug("REST request to save Order : {}", orderDTO);
        if (orderDTO.getId() != null) {
            throw new BadRequestAlertException("A new order cannot already have an ID", ENTITY_NAME, "idexists");
        }
        OrderDTO result = orderService.save(orderDTO);
        return ResponseEntity
            .created(new URI("/api/orders/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /orders/:id} : Updates an existing order.
     *
     * @param id the id of the orderDTO to save.
     * @param orderDTO the orderDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated orderDTO,
     * or with status {@code 400 (Bad Request)} if the orderDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the orderDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/orders/{id}")
    public ResponseEntity<OrderDTO> updateOrder(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody OrderDTO orderDTO
    ) throws URISyntaxException {
        log.debug("REST request to update Order : {}, {}", id, orderDTO);
        if (orderDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, orderDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!orderRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        OrderDTO result = orderService.update(orderDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, orderDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /orders/:id} : Partial updates given fields of an existing order, field will ignore if it is null
     *
     * @param id the id of the orderDTO to save.
     * @param orderDTO the orderDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated orderDTO,
     * or with status {@code 400 (Bad Request)} if the orderDTO is not valid,
     * or with status {@code 404 (Not Found)} if the orderDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the orderDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/orders/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<OrderDTO> partialUpdateOrder(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody OrderDTO orderDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update Order partially : {}, {}", id, orderDTO);
        if (orderDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, orderDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!orderRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<OrderDTO> result = orderService.partialUpdate(orderDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, orderDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /orders} : get all the orders.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of orders in body.
     */
    @GetMapping("/orders")
    public ResponseEntity<List<OrderSummaryDTO>> getAllOrders(
        OrderCriteria criteria,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get Orders by criteria: {}", criteria);
        Page<OrderSummaryDTO> page = orderQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /orders/count} : count all the orders.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/orders/count")
    public ResponseEntity<Long> countOrders(OrderCriteria criteria) {
        log.debug("REST request to count Orders by criteria: {}", criteria);
        return ResponseEntity.ok().body(orderQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /orders/:id} : get the "id" order.
     *
     * @param id the id of the orderDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the orderDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/orders/{id}")
    public ResponseEntity<OrderDTO> getOrder(@PathVariable Long id) {
        log.debug("REST request to get Order : {}", id);
        Optional<OrderDTO> orderDTO = orderService.findOne(id);
        return ResponseUtil.wrapOrNotFound(orderDTO);
    }

    /**
     * {@code DELETE  /orders/:id} : delete the "id" order.
     *
     * @param id the id of the orderDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/orders/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        log.debug("REST request to delete Order : {}", id);
        orderService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/orders?query=:query} : search for the order corresponding
     * to the query.
     *
     * @param query the query of the order search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/orders")
    public ResponseEntity<List<OrderDTO>> searchOrders(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search for a page of Orders for query {}", query);
        Page<OrderDTO> page = orderService.search(query, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code POST  /user/cart/checkout} : Create an order from current user's cart.
     * Authentication required. Uses current user's profile and user from AppDataUtil.
     *
     * @param request the checkout request containing addressId, paymentMethodTypeId and countryId (all required)
     * @return success response with created OrderDTO
     */
    @PostMapping("/user/cart/checkout")
    public ResponseEntity<Object> checkoutCart(@Valid @RequestBody CheckoutRequestDTO request) {
        log.debug(
            "REST request to create order from cart using addressId: {}, paymentMethodTypeId: {} and countryId: {}",
            request.getAddressId(),
            request.getPaymentMethodTypeId(),
            request.getCountryId()
        );
        // Delegate business logic to service layer (paymentMethodTypeId and countryId are mandatory)
        Optional<OrderDTO> orderDTO = Optional.ofNullable(orderService.createOrderFromCart(request));

        return orderDTO
            .map(dto -> {
                // Remove sensitive information for security reasons
                dto.setCustomer(null);
                dto.setIpAddress(null);
                dto.setDeviceType(null);
                return AppHelperUtil.prepareSuccessResponse(Constants.HTTP_CREATED, dto);
            })
            .orElseGet(() -> AppHelperUtil.prepareErrorResponse(Constants.HTTP_INTERNAL_ERROR, "Failed to create order"));
    }

    /**
     * {@code GET  /user/orders} : Get all order items for the current authenticated user.
     * Authentication required. Uses current user's profile from AppDataUtil.
     * Supports pagination and filtering by status, payment status, order date, etc.
     * Returns data in item-wise format where each item includes order, address, and payment details.
     *
     * @param criteria the criteria which the requested entities should match (status, paymentStatus, orderDate, etc.)
     * @param pageable the pagination information
     * @return success response with paginated list of user's order items with details
     */
    @GetMapping("/user/orders")
    public ResponseEntity<Object> getUserOrders(OrderCriteria criteria, @org.springdoc.api.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get order items for current user with criteria: {}", criteria);

        // Get current user profile using AppDataUtil
        Optional<UserProfile> userProfileOpt = Optional.ofNullable(appDataUtil.getCurrentUserProfile());

        if (userProfileOpt.isEmpty()) {
            log.warn("No user profile found for current user");
            return AppHelperUtil.prepareErrorResponse(Constants.HTTP_UNAUTHORIZED, "User profile not found");
        }

        UserProfile userProfile = userProfileOpt.get();
        log.debug("Fetching order items for user profile ID: {}", userProfile.getId());

        // Set customer ID filter to current user's profile ID
        if (criteria.getCustomerId() == null) {
            criteria.setCustomerId(new LongFilter());
        }
        criteria.getCustomerId().setEquals(userProfile.getId());

        // Fetch order items using OrderQueryService with criteria and pagination
        Page<OrderItemWithDetailsDTO> itemsPage = orderQueryService.findItemsByCriteria(criteria, pageable);

        // Get the content as list
        List<OrderItemWithDetailsDTO> orderItems = itemsPage.getContent();

        // Generate pagination headers
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), itemsPage);

        return ResponseEntity.ok().headers(headers).body(AppHelperUtil.prepareSuccessResponse(Constants.HTTP_OK, orderItems));
    }

    /**
     * {@code GET  /vendor/orders} : Get all orders for the current vendor.
     * Authentication required. Uses current user's profile to find vendor.
     * Supports filtering by status, createdDate range, and pagination.
     *
     * @param status the order status to filter by
     * @param createdDate the minimum created date (inclusive)
     * @param throughDate the maximum created date (exclusive)
     * @param pageable the pagination information
     * @return success response with paginated list of vendor's OrderDTOs
     */
    @GetMapping("/vendor/orders")
    public ResponseEntity<Object> getVendorOrders(
        OrderCriteria criteria,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get orders for current vendor with criteria: {}", criteria);

        // Get current user profile using AppDataUtil
        Optional<UserProfile> userProfileOpt = Optional.ofNullable(appDataUtil.getCurrentUserProfile());

        if (userProfileOpt.isEmpty()) {
            log.warn("No user profile found for current user");
            return AppHelperUtil.prepareErrorResponse(Constants.HTTP_UNAUTHORIZED, "User profile not found");
        }

        UserProfile userProfile = userProfileOpt.get();
        log.debug("Fetching vendor for user profile ID: {}", userProfile.getId());

        // Check if user has VENDOR role
        boolean hasVendorRole = userProfile
            .getUserRoles()
            .stream()
            .anyMatch(userRole -> userRole.getRole() != null && "VENDOR".equals(userRole.getRole().getCode()) && userRole.getIsActive());

        if (!hasVendorRole) {
            log.warn("User profile ID: {} does not have VENDOR role", userProfile.getId());
            return AppHelperUtil.prepareErrorResponse(Constants.HTTP_FORBIDDEN, "User does not have vendor privileges");
        }

        // Find vendor for current user profile
        Optional<Vendor> vendorOpt = vendorRepository.findByUserProfile(userProfile);

        if (vendorOpt.isEmpty()) {
            log.warn("No vendor found for user profile ID: {}", userProfile.getId());
            return AppHelperUtil.prepareErrorResponse(Constants.HTTP_FORBIDDEN, "Vendor not found for current user");
        }

        Vendor vendor = vendorOpt.get();
        log.debug("Fetching orders for vendor ID: {}", vendor.getId());

        // Set vendor ID filter to current vendor's ID (overrides any passed-in value for security)
        if (criteria.getVendorId() == null) {
            criteria.setVendorId(new LongFilter());
        }
        criteria.getVendorId().setEquals(vendor.getId());

        // Fetch orders using OrderQueryService with criteria and pagination
        Page<OrderSummaryDTO> ordersPage = orderQueryService.findByCriteria(criteria, pageable);

        // Get the content as list
        List<OrderSummaryDTO> orderSummaries = ordersPage.getContent();

        // Generate pagination headers
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), ordersPage);

        // return ResponseEntity.ok().headers(headers).body(AppHelperUtil.prepareSuccessResponse(Constants.HTTP_OK, orderSummaries));
        return AppHelperUtil.prepareSuccessResponse(Constants.HTTP_OK, orderSummaries);
    }
}
