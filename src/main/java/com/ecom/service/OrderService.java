package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.config.Constants;
import com.ecom.domain.Cart;
import com.ecom.domain.CartItem;
import com.ecom.domain.Order;
import com.ecom.domain.Order;
import com.ecom.domain.OrderAddress;
import com.ecom.domain.OrderItem;
import com.ecom.domain.Payment;
import com.ecom.domain.PaymentMethodType;
import com.ecom.domain.UserProfile;
import com.ecom.domain.enumeration.CartStatus;
import com.ecom.domain.enumeration.CustomerType;
import com.ecom.domain.enumeration.OrderStatus;
import com.ecom.domain.enumeration.PaymentStatus;
import com.ecom.repository.CartItemRepository;
import com.ecom.repository.CartRepository;
import com.ecom.repository.OrderHistoryRepository;
import com.ecom.repository.OrderRepository;
import com.ecom.repository.PaymentMethodTypeRepository;
import com.ecom.repository.PaymentRepository;
import com.ecom.repository.search.OrderSearchRepository;
import com.ecom.service.dto.OrderDTO;
import com.ecom.service.mapper.OrderMapper;
import com.ecom.util.AppDataUtil;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.Optional;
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
        OrderHistoryRepository orderHistoryRepository
    ) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
        this.orderSearchRepository = orderSearchRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.paymentRepository = paymentRepository;
        this.paymentMethodTypeRepository = paymentMethodTypeRepository;
        this.orderHistoryRepository = orderHistoryRepository;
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

        // Validate payment method type exists
        PaymentMethodType paymentMethodType = paymentMethodTypeRepository
            .findById(paymentMethodTypeId)
            .orElseThrow(() ->
                new com.ecom.web.rest.errors.BaseException(org.springframework.http.HttpStatus.BAD_REQUEST, "Invalid paymentMethodTypeId")
            );

        // dispatch according to payment method code
        if (Constants.PAYMENT_METHOD_CODE_COD.equalsIgnoreCase(paymentMethodType.getCode())) {
            return createCODOrder(addressId, paymentMethodType, userProfile);
        }
        return createOnlineOrder(addressId, paymentMethodType, userProfile);
    }

    // create order for COD payment method
    private OrderDTO createCODOrder(Long addressId, PaymentMethodType paymentMethodType, UserProfile userProfile) {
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
        Order order = buildOrderFromCart(userProfile, cartItems, addressId);
        order = orderRepository.save(order);

        // Payment record: COD - pending, no gateway transaction yet
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(order.getFinalAmount());
        payment.setCurrency(order.getCurrency());
        payment.setGatewayTransactionId("COD-" + UUID.randomUUID().toString());
        payment.setPaymentDate(Instant.now());
        payment.setStatus(com.ecom.domain.enumeration.PaymentStatus.PENDING);
        payment.setCreatedDate(Instant.now());
        payment.setCreatedBy(appDataUtil.getCurrentUser());
        payment.setPaymentMethodType(paymentMethodType);
        paymentRepository.save(payment);

        // History
        createOrderHistory(order, null, OrderStatus.PENDING, "Order created with COD");

        // After initial creation (PENDING), move to CONFIRMED and record history
        updateOrderStatus(
            order,
            OrderStatus.CONFIRMED,
            com.ecom.domain.enumeration.OrderEventType.ORDER_CONFIRMED,
            "Order confirmed for COD"
        );

        return orderMapper.toDto(order);
    }

    // create order for Online payment methods
    private OrderDTO createOnlineOrder(Long addressId, PaymentMethodType paymentMethodType, UserProfile userProfile) {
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
        Order order = buildOrderFromCart(userProfile, cartItems, addressId);
        order = orderRepository.save(order);

        // Payment record: online payment, pending
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(order.getFinalAmount());
        payment.setCurrency(order.getCurrency());
        payment.setGatewayTransactionId("GATE-" + UUID.randomUUID().toString());
        payment.setPaymentDate(Instant.now());
        payment.setStatus(com.ecom.domain.enumeration.PaymentStatus.PENDING);
        payment.setCreatedDate(Instant.now());
        payment.setCreatedBy(appDataUtil.getCurrentUser());
        payment.setPaymentMethodType(paymentMethodType);
        paymentRepository.save(payment);

        // History
        createOrderHistory(order, null, OrderStatus.PENDING, "Order created for online payment");

        return orderMapper.toDto(order);
    }

    // helper to build Order entity from cart
    private Order buildOrderFromCart(com.ecom.domain.UserProfile userProfile, java.util.List<CartItem> cartItems, Long addressId) {
        Order order = new Order();
        order.setCustomer(userProfile);
        order.setOrderDate(Instant.now());
        order.setOrderNumber("ORD-" + UUID.randomUUID().toString());
        order.setStatus(OrderStatus.PENDING);
        order.setCustomerType(CustomerType.B2C);
        order.setCurrency(Constants.DEFAULT_CURRENCY);
        order.setPaymentStatus(PaymentStatus.PENDING);

        BigDecimal total = BigDecimal.ZERO;
        Set<OrderItem> orderItems = new HashSet<>();
        for (CartItem ci : cartItems) {
            OrderItem oi = new OrderItem();
            oi.setProduct(ci.getProduct());
            oi.setVariant(ci.getVariant());
            oi.setQuantity(ci.getQuantity());
            oi.setUnitPrice(ci.getUnitPrice());
            oi.setTotalPrice(ci.getTotalPrice());
            oi.setOrder(order);
            orderItems.add(oi);
            total = total.add(ci.getTotalPrice() == null ? BigDecimal.ZERO : ci.getTotalPrice());
        }
        order.setItems(orderItems);
        order.setTotalAmount(total);
        order.setFinalAmount(total);

        // Attach address (minimal representation)
        OrderAddress oa = new OrderAddress();
        oa.setOrder(order);
        oa.setId(addressId);
        Set<OrderAddress> addresses = new HashSet<>();
        addresses.add(oa);
        order.setAddresses(addresses);

        return order;
    }

    // helper to create order history
    private void createOrderHistory(Order order, OrderStatus previous, OrderStatus next, String description) {
        com.ecom.domain.OrderHistory history = new com.ecom.domain.OrderHistory();
        history.setOrder(order);
        history.setEventDate(Instant.now());
        history.setEventSource(com.ecom.domain.enumeration.EventSource.SYSTEM);
        history.setEventType(com.ecom.domain.enumeration.OrderEventType.ORDER_CREATED);
        history.setDescription(description);
        history.setIsSystemEvent(Boolean.TRUE);
        history.setIsPublicVisible(Boolean.FALSE);
        history.setPreviousStatus(previous);
        history.setNewStatus(next);
        history.setEventBy(appDataUtil.getCurrentUser());
        orderHistoryRepository.save(history);
    }

    // update order status and create corresponding history event
    private void updateOrderStatus(
        Order order,
        OrderStatus newStatus,
        com.ecom.domain.enumeration.OrderEventType eventType,
        String description
    ) {
        OrderStatus previous = order.getStatus();
        order.setStatus(newStatus);
        orderRepository.save(order);

        com.ecom.domain.OrderHistory history = new com.ecom.domain.OrderHistory();
        history.setOrder(order);
        history.setEventDate(Instant.now());
        history.setEventSource(com.ecom.domain.enumeration.EventSource.SYSTEM);
        history.setEventType(eventType);
        history.setDescription(description);
        history.setIsSystemEvent(Boolean.TRUE);
        history.setIsPublicVisible(Boolean.FALSE);
        history.setPreviousStatus(previous);
        history.setNewStatus(newStatus);
        history.setEventBy(appDataUtil.getCurrentUser());
        orderHistoryRepository.save(history);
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
