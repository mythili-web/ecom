package com.ecom.service;

import com.ecom.config.Constants;
import com.ecom.domain.Cart;
import com.ecom.domain.CartItem;
import com.ecom.domain.Order;
import com.ecom.domain.OrderAddress;
import com.ecom.domain.OrderHistory;
import com.ecom.domain.OrderItem;
import com.ecom.domain.Payment;
import com.ecom.domain.PaymentMethodType;
import com.ecom.domain.UserAddress;
import com.ecom.domain.UserProfile;
import com.ecom.domain.enumeration.AddressType;
import com.ecom.domain.enumeration.CartStatus;
import com.ecom.domain.enumeration.CustomerType;
import com.ecom.domain.enumeration.EventSource;
import com.ecom.domain.enumeration.OrderEventType;
import com.ecom.domain.enumeration.OrderItemStatus;
import com.ecom.domain.enumeration.OrderStatus;
import com.ecom.domain.enumeration.PaymentStatus;
import com.ecom.repository.CartItemRepository;
import com.ecom.repository.CartRepository;
import com.ecom.repository.OrderHistoryRepository;
import com.ecom.repository.OrderRepository;
import com.ecom.repository.PaymentMethodTypeRepository;
import com.ecom.repository.PaymentRepository;
import com.ecom.repository.UserAddressRepository;
import com.ecom.repository.search.OrderSearchRepository;
import com.ecom.service.dto.OrderDTO;
import com.ecom.service.mapper.OrderMapper;
import com.ecom.util.AppDataUtil;
import com.ecom.web.rest.errors.BaseException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link Order}.
 */
@Service
@Transactional
public class OrderService {

    private final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;

    private final OrderMapper orderMapper;

    private final OrderSearchRepository orderSearchRepository;

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentMethodTypeRepository paymentMethodTypeRepository;
    private final OrderHistoryRepository orderHistoryRepository;
    private final UserAddressRepository userAddressRepository;

    @Autowired
    private AppDataUtil appDataUtil;

    public OrderService(
        OrderRepository orderRepository,
        OrderMapper orderMapper,
        OrderSearchRepository orderSearchRepository,
        CartRepository cartRepository,
        CartItemRepository cartItemRepository,
        PaymentRepository paymentRepository,
        PaymentMethodTypeRepository paymentMethodTypeRepository,
        OrderHistoryRepository orderHistoryRepository,
        UserAddressRepository userAddressRepository
    ) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
        this.orderSearchRepository = orderSearchRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.paymentRepository = paymentRepository;
        this.paymentMethodTypeRepository = paymentMethodTypeRepository;
        this.orderHistoryRepository = orderHistoryRepository;
        this.userAddressRepository = userAddressRepository;
    }

    /**
     * Create Order from current user's active cart. This method delegates business
     * logic to service layer and uses AppDataUtil for auth/context.
     *
     * @param addressId address id to use for order
     * @return persisted OrderDTO
     */
    @Transactional
    public OrderDTO createOrderFromCart(Long addressId, Long paymentMethodTypeId) {
        log.debug("Request to create Order from cart for addressId: {} and paymentMethodTypeId: {}", addressId, paymentMethodTypeId);

        // Ensure user is authenticated
        UserProfile userProfile = appDataUtil.getCurrentUserProfile();

        // Fetch and validate UserAddress
        UserAddress userAddress = userAddressRepository
            .findById(addressId)
            .filter(address -> Boolean.TRUE.equals(address.getIsActive()))
            .orElseThrow(() -> new BaseException(org.springframework.http.HttpStatus.BAD_REQUEST, "Invalid or inactive address"));

        // Validate payment method type exists
        PaymentMethodType paymentMethodType = paymentMethodTypeRepository
            .findById(paymentMethodTypeId)
            .orElseThrow(() -> new BaseException(org.springframework.http.HttpStatus.BAD_REQUEST, "Invalid paymentMethodTypeId"));

        // dispatch according to payment method code
        if (Constants.PAYMENT_METHOD_CODE_COD.equalsIgnoreCase(paymentMethodType.getCode())) {
            return createCODOrder(userAddress, paymentMethodType, userProfile);
        }
        return createOnlineOrder(userAddress, paymentMethodType, userProfile);
    }

    // create order for COD payment method
    private OrderDTO createCODOrder(UserAddress userAddress, PaymentMethodType paymentMethodType, UserProfile userProfile) {
        // Use common order creation logic
        OrderDTO orderDTO = createOrderBase(userAddress, paymentMethodType, userProfile, "COD-", "Order created with COD");

        // Get the order entity for COD-specific processing
        Order order = orderRepository.findById(orderDTO.getId()).orElseThrow();

        // After initial creation (PENDING), move to CONFIRMED and record history
        updateOrderStatus(order, OrderStatus.CONFIRMED, OrderEventType.ORDER_CONFIRMED, "Order confirmed for COD");

        return orderMapper.toDto(order);
    }

    // create order for Online payment methods
    private OrderDTO createOnlineOrder(UserAddress userAddress, PaymentMethodType paymentMethodType, UserProfile userProfile) {
        // Use common order creation logic
        return createOrderBase(userAddress, paymentMethodType, userProfile, "GATE-", "Order created for online payment");
    }

    // common method for order creation logic shared between COD and online orders
    private OrderDTO createOrderBase(
        UserAddress userAddress,
        PaymentMethodType paymentMethodType,
        UserProfile userProfile,
        String transactionIdPrefix,
        String historyMessage
    ) {
        // Validate cart exists and has items
        Optional<Cart> cartOpt = cartRepository.findByUserIdAndStatus(userProfile.getId(), CartStatus.ACTIVE);
        if (!cartOpt.isPresent()) {
            throw new RuntimeException("Cart not found or empty");
        }

        Cart cart = cartOpt.get();
        java.util.List<CartItem> cartItems = cartItemRepository.findByCartIdOrderByItemSeqId(cart.getId());
        if (cartItems == null || cartItems.isEmpty()) {
            throw new RuntimeException(Constants.CART_EMPTY_MSG);
        }

        // Build and persist order
        Order order = buildOrderFromCart(userProfile, cartItems, userAddress);
        order = orderRepository.save(order);

        // Create payment record
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(order.getFinalAmount());
        payment.setCurrency(order.getCurrency());
        payment.setGatewayTransactionId(transactionIdPrefix + UUID.randomUUID().toString());
        payment.setPaymentDate(Instant.now());
        payment.setStatus(PaymentStatus.PENDING);
        payment.setCreatedDate(Instant.now());
        payment.setCreatedBy(appDataUtil.getCurrentUser());
        payment.setPaymentMethodType(paymentMethodType);
        paymentRepository.save(payment);

        // Create order history
        createOrderHistory(order, null, OrderStatus.PENDING, historyMessage);

        return orderMapper.toDto(order);
    }

    // helper to build Order entity from cart
    private Order buildOrderFromCart(UserProfile userProfile, List<CartItem> cartItems, UserAddress userAddress) {
        Order order = new Order();
        order.setCustomer(userProfile);
        order.setOrderDate(Instant.now());
        order.setOrderNumber("ORD-" + UUID.randomUUID().toString());
        order.setStatus(OrderStatus.PENDING);
        order.setCustomerType(CustomerType.B2C);
        order.setCurrency(Constants.DEFAULT_CURRENCY);
        order.setPaymentStatus(PaymentStatus.PENDING);

        // Initialize amounts
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal discountAmount = BigDecimal.ZERO;
        BigDecimal taxAmount = BigDecimal.ZERO;
        BigDecimal shippingAmount = BigDecimal.ZERO;

        Set<OrderItem> orderItems = new HashSet<>();
        for (CartItem ci : cartItems) {
            OrderItem oi = new OrderItem();
            oi.setProduct(ci.getProduct());
            oi.setVariant(ci.getVariant());
            oi.setQuantity(ci.getQuantity());
            oi.setUnitPrice(ci.getUnitPrice());
            oi.setTotalPrice(ci.getTotalPrice());
            oi.setDiscountAmount(BigDecimal.ZERO);
            oi.setTaxAmount(BigDecimal.ZERO);
            oi.setProductName(ci.getProduct() != null ? ci.getProduct().getName() : "Unknown Product");
            oi.setProductSku(ci.getProduct() != null ? ci.getProduct().getSku() : "UNKNOWN-SKU");
            oi.setProductMainImage(null); // Could be set from product's media if available
            oi.setProductThumbnail(null); // Could be set from product's media if available
            oi.setVariantInfo(ci.getVariantInfo());
            oi.setStatus(OrderItemStatus.PENDING);
            oi.setCreatedDate(Instant.now());
            oi.setModifiedDate(Instant.now());
            oi.setOrder(order);
            orderItems.add(oi);
            total = total.add(ci.getTotalPrice() == null ? BigDecimal.ZERO : ci.getTotalPrice());
        }
        order.setItems(orderItems);
        order.setTotalAmount(total);
        order.setDiscountAmount(discountAmount);
        order.setTaxAmount(taxAmount);
        order.setShippingAmount(shippingAmount);
        order.setFinalAmount(total.add(shippingAmount).subtract(discountAmount).add(taxAmount));

        // Set additional fields
        order.setShippingMethod(null);
        order.setTrackingNumber(null);
        order.setEstimatedDelivery(null);
        order.setActualDelivery(null);
        order.setNotes(null);
        order.setIsGift(Boolean.FALSE);
        order.setGiftMessage(null);
        order.setCouponCode(null);
        order.setSource(null); // Could be set from request context if available
        order.setDeviceType(null); // Could be set from request context if available
        order.setIpAddress(null); // Could be set from request context if available
        order.setCreatedDate(Instant.now());
        order.setModifiedDate(Instant.now());

        // Attach addresses from UserAddress: create explicit SHIPPING and BILLING
        // snapshots
        Set<OrderAddress> addresses = new HashSet<>();

        // Shipping address
        OrderAddress shipping = new OrderAddress();
        shipping.setOrder(order);
        shipping.setUserAddress(userAddress);
        shipping.setType(AddressType.SHIPPINGADDRESS);
        shipping.setCreatedDate(Instant.now());
        shipping.setModifiedDate(Instant.now());
        addresses.add(shipping);

        // Billing address
        OrderAddress billing = new OrderAddress();
        billing.setOrder(order);
        billing.setUserAddress(userAddress);
        billing.setType(AddressType.BILLINGADDRESS);
        billing.setCreatedDate(Instant.now());
        billing.setModifiedDate(Instant.now());
        addresses.add(billing);

        order.setAddresses(addresses);

        return order;
    }

    // helper to create order history
    private void createOrderHistory(Order order, OrderStatus previous, OrderStatus next, String description) {
        OrderHistory history = new OrderHistory();
        history.setOrder(order);
        history.setEventDate(Instant.now());
        history.setCreatedDate(Instant.now()); // Add missing createdDate
        history.setEventSource(EventSource.SYSTEM);
        history.setEventType(OrderEventType.ORDER_CREATED);
        history.setDescription(description);
        history.setIsSystemEvent(Boolean.TRUE);
        history.setIsPublicVisible(Boolean.FALSE);
        history.setPreviousStatus(previous);
        history.setNewStatus(next);
        history.setEventBy(appDataUtil.getCurrentUser());
        orderHistoryRepository.save(history);
    }

    // update order status and create corresponding history event
    private void updateOrderStatus(Order order, OrderStatus newStatus, OrderEventType eventType, String description) {
        OrderStatus previous = order.getStatus();
        order.setStatus(newStatus);
        order.setModifiedDate(Instant.now());
        orderRepository.save(order);

        // Update order items status based on order status
        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                OrderItemStatus itemStatus = mapOrderStatusToItemStatus(newStatus);
                if (itemStatus != null && !itemStatus.equals(item.getStatus())) {
                    item.setStatus(itemStatus);
                    item.setModifiedDate(Instant.now());
                }
            }
        }

        OrderHistory history = new OrderHistory();
        history.setOrder(order);
        history.setEventDate(Instant.now());
        history.setCreatedDate(Instant.now()); // Add missing createdDate
        history.setEventSource(EventSource.SYSTEM);
        history.setEventType(eventType);
        history.setDescription(description);
        history.setIsSystemEvent(Boolean.TRUE);
        history.setIsPublicVisible(Boolean.FALSE);
        history.setPreviousStatus(previous);
        history.setNewStatus(newStatus);
        history.setEventBy(appDataUtil.getCurrentUser());
        orderHistoryRepository.save(history);
    }

    // helper method to map order status to order item status
    private OrderItemStatus mapOrderStatusToItemStatus(OrderStatus orderStatus) {
        switch (orderStatus) {
            case PENDING:
                return OrderItemStatus.PENDING;
            case CONFIRMED:
                return OrderItemStatus.CONFIRMED;
            case PROCESSING:
                return OrderItemStatus.PROCESSING;
            case SHIPPED:
                return OrderItemStatus.SHIPPED;
            case DELIVERED:
                return OrderItemStatus.DELIVERED;
            case CANCELLED:
                return OrderItemStatus.CANCELLED;
            default:
                return null;
        }
    }

    /**
     * Save a order.
     *
     * @param orderDTO the entity to save.
     * @return the persisted entity.
     */
    public OrderDTO save(OrderDTO orderDTO) {
        log.debug("Request to save Order : {}", orderDTO);
        Order order = orderMapper.toEntity(orderDTO);
        if (order.getId() == null) {
            order.setCreatedDate(Instant.now());
        }
        order.setModifiedDate(Instant.now());
        order = orderRepository.save(order);
        OrderDTO result = orderMapper.toDto(order);
        orderSearchRepository.index(order);
        return result;
    }

    /**
     * Update a order.
     *
     * @param orderDTO the entity to save.
     * @return the persisted entity.
     */
    public OrderDTO update(OrderDTO orderDTO) {
        log.debug("Request to update Order : {}", orderDTO);
        Order order = orderMapper.toEntity(orderDTO);
        order.setModifiedDate(Instant.now());
        order = orderRepository.save(order);
        OrderDTO result = orderMapper.toDto(order);
        orderSearchRepository.index(order);
        return result;
    }

    /**
     * Partially update a order.
     *
     * @param orderDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<OrderDTO> partialUpdate(OrderDTO orderDTO) {
        log.debug("Request to partially update Order : {}", orderDTO);

        return orderRepository
            .findById(orderDTO.getId())
            .map(existingOrder -> {
                orderMapper.partialUpdate(existingOrder, orderDTO);
                existingOrder.setModifiedDate(Instant.now());

                return existingOrder;
            })
            .map(orderRepository::save)
            .map(savedOrder -> {
                orderSearchRepository.save(savedOrder);

                return savedOrder;
            })
            .map(orderMapper::toDto);
    }

    /**
     * Get all the orders.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<OrderDTO> findAll(Pageable pageable) {
        log.debug("Request to get all Orders");
        return orderRepository.findAll(pageable).map(orderMapper::toDto);
    }

    /**
     * Get one order by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<OrderDTO> findOne(Long id) {
        log.debug("Request to get Order : {}", id);
        return orderRepository.findById(id).map(orderMapper::toDto);
    }

    /**
     * Delete the order by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete Order : {}", id);
        orderRepository.deleteById(id);
        orderSearchRepository.deleteById(id);
    }

    /**
     * Search for the order corresponding to the query.
     *
     * @param query    the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<OrderDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of Orders for query {}", query);
        return orderSearchRepository.search(query, pageable).map(orderMapper::toDto);
    }
}
