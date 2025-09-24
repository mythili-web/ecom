package com.ecom.service;

import com.ecom.domain.*; // for static metamodels
import com.ecom.domain.OrderAddress;
import com.ecom.repository.OrderAddressRepository;
import com.ecom.repository.OrderRepository;
import com.ecom.repository.PaymentRepository;
import com.ecom.repository.search.OrderSearchRepository;
import com.ecom.service.criteria.OrderCriteria;
import com.ecom.service.dto.OrderAddressSummaryDTO;
import com.ecom.service.dto.OrderItemWithDetailsDTO;
import com.ecom.service.dto.OrderSummaryDTO;
import com.ecom.service.dto.PaymentSummaryDTO;
import com.ecom.service.mapper.OrderAddressSummaryMapper;
import com.ecom.service.mapper.OrderMapper;
import com.ecom.service.mapper.OrderSummaryMapper;
import com.ecom.service.mapper.PaymentSummaryMapper;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import javax.persistence.criteria.JoinType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link Order} entities in the database.
 * The main input is a {@link OrderCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link List} of {@link OrderDTO} or a {@link Page} of {@link OrderDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class OrderQueryService extends QueryService<Order> {

    private final Logger log = LoggerFactory.getLogger(OrderQueryService.class);

    private final OrderRepository orderRepository;

    private final OrderSummaryMapper orderMapper;

    private final OrderSearchRepository orderSearchRepository;

    private final PaymentRepository paymentRepository;

    private final PaymentSummaryMapper paymentMapper;

    private final OrderAddressRepository orderAddressRepository;

    private final OrderAddressSummaryMapper orderAddressMapper;

    public OrderQueryService(
        OrderRepository orderRepository,
        OrderSummaryMapper orderMapper,
        OrderSearchRepository orderSearchRepository,
        PaymentRepository paymentRepository,
        PaymentSummaryMapper paymentMapper,
        OrderAddressRepository orderAddressRepository,
        OrderAddressSummaryMapper orderAddressMapper
    ) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
        this.orderSearchRepository = orderSearchRepository;
        this.paymentRepository = paymentRepository;
        this.paymentMapper = paymentMapper;
        this.orderAddressRepository = orderAddressRepository;
        this.orderAddressMapper = orderAddressMapper;
    }

    /**
     * Return a {@link List} of {@link OrderDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public List<OrderSummaryDTO> findByCriteria(OrderCriteria criteria) {
        log.debug("find by criteria : {}", criteria);
        final Specification<Order> specification = createSpecification(criteria);
        List<Order> orders = orderRepository.findAll(specification);
        // Remove duplicates based on order ID
        List<Order> uniqueOrders = orders
            .stream()
            .collect(Collectors.toMap(Order::getId, order -> order, (existing, replacement) -> existing))
            .values()
            .stream()
            .collect(Collectors.toList());
        List<OrderSummaryDTO> orderDTOs = orderMapper.toDto(uniqueOrders);
        populatePayments(orderDTOs);
        populateAddresses(orderDTOs);
        return orderDTOs;
    }

    /**
     * Return a {@link Page} of {@link OrderDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<OrderSummaryDTO> findByCriteria(OrderCriteria criteria, Pageable page) {
        log.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Order> specification = createSpecification(criteria);
        Page<Order> ordersPage = orderRepository.findAll(specification, page);
        // Remove duplicates based on order ID
        List<Order> uniqueOrders = ordersPage
            .getContent()
            .stream()
            .collect(Collectors.toMap(Order::getId, order -> order, (existing, replacement) -> existing))
            .values()
            .stream()
            .collect(Collectors.toList());
        List<OrderSummaryDTO> orderDTOs = orderMapper.toDto(uniqueOrders);

        // Filter items based on criteria if itemsStatus is specified
        if (criteria != null && criteria.getItemsStatus() != null && criteria.getItemsStatus().getEquals() != null) {
            for (OrderSummaryDTO orderDTO : orderDTOs) {
                if (orderDTO.getItems() != null) {
                    orderDTO.getItems().removeIf(item -> !criteria.getItemsStatus().getEquals().equals(item.getStatus()));
                }
            }
            // Remove orders that have no items after filtering
            orderDTOs.removeIf(orderDTO -> orderDTO.getItems() == null || orderDTO.getItems().isEmpty());
        }

        populatePayments(orderDTOs);
        populateAddresses(orderDTOs);
        // Create a new page with unique orders and adjusted total
        long uniqueTotal = ordersPage.getTotalElements() > 0
            ? orderRepository.findAll(specification).stream().map(Order::getId).distinct().count()
            : 0;

        // If itemsStatus filter is applied, we need to recalculate the total based on filtered results
        if (criteria != null && criteria.getItemsStatus() != null && criteria.getItemsStatus().getEquals() != null) {
            // For accurate total count with item filtering, we need to get all orders and filter them
            List<Order> allOrders = orderRepository.findAll(specification);
            uniqueTotal =
                allOrders
                    .stream()
                    .filter(order ->
                        order.getItems() != null &&
                        order.getItems().stream().anyMatch(item -> criteria.getItemsStatus().getEquals().equals(item.getStatus()))
                    )
                    .map(Order::getId)
                    .distinct()
                    .count();
        }

        return new PageImpl<>(orderDTOs, page, uniqueTotal);
    }

    /**
     * Return a {@link Page} of {@link OrderItemWithDetailsDTO} which matches the criteria from the database.
     * Each item includes order details, address, and payment information.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities as item-wise DTOs.
     */
    @Transactional(readOnly = true)
    public Page<OrderItemWithDetailsDTO> findItemsByCriteria(OrderCriteria criteria, Pageable page) {
        log.debug("find items by criteria : {}, page: {}", criteria, page);
        final Specification<Order> specification = createSpecification(criteria);
        Page<Order> ordersPage = orderRepository.findAll(specification, page);

        // Remove duplicates based on order ID
        List<Order> uniqueOrders = ordersPage
            .getContent()
            .stream()
            .collect(Collectors.toMap(Order::getId, order -> order, (existing, replacement) -> existing))
            .values()
            .stream()
            .collect(Collectors.toList());

        List<OrderSummaryDTO> orderDTOs = orderMapper.toDto(uniqueOrders);

        // Filter items based on criteria if itemsStatus is specified
        if (criteria != null && criteria.getItemsStatus() != null && criteria.getItemsStatus().getEquals() != null) {
            for (OrderSummaryDTO orderDTO : orderDTOs) {
                if (orderDTO.getItems() != null) {
                    orderDTO.getItems().removeIf(item -> !criteria.getItemsStatus().getEquals().equals(item.getStatus()));
                }
            }
            // Remove orders that have no items after filtering
            orderDTOs.removeIf(orderDTO -> orderDTO.getItems() == null || orderDTO.getItems().isEmpty());
        }

        populatePayments(orderDTOs);
        populateAddresses(orderDTOs);

        // Transform to item-wise format
        List<OrderItemWithDetailsDTO> itemDTOs = transformToItemWise(orderDTOs);

        // Calculate total for pagination
        long uniqueTotal = ordersPage.getTotalElements() > 0
            ? orderRepository.findAll(specification).stream().map(Order::getId).distinct().count()
            : 0;

        // If itemsStatus filter is applied, we need to recalculate the total based on filtered results
        if (criteria != null && criteria.getItemsStatus() != null && criteria.getItemsStatus().getEquals() != null) {
            List<Order> allOrders = orderRepository.findAll(specification);
            uniqueTotal =
                allOrders
                    .stream()
                    .filter(order ->
                        order.getItems() != null &&
                        order.getItems().stream().anyMatch(item -> criteria.getItemsStatus().getEquals().equals(item.getStatus()))
                    )
                    .map(Order::getId)
                    .distinct()
                    .count();
        }

        return new PageImpl<>(itemDTOs, page, uniqueTotal);
    }

    /**
     * Transform order-wise data to item-wise format.
     */
    private List<OrderItemWithDetailsDTO> transformToItemWise(List<OrderSummaryDTO> orderDTOs) {
        return orderDTOs
            .stream()
            .filter(order -> order.getItems() != null && !order.getItems().isEmpty())
            .flatMap(order ->
                order
                    .getItems()
                    .stream()
                    .map(item -> {
                        OrderItemWithDetailsDTO itemDTO = new OrderItemWithDetailsDTO();

                        // Copy item fields
                        itemDTO.setId(item.getId());
                        itemDTO.setQuantity(item.getQuantity());
                        itemDTO.setUnitPrice(item.getUnitPrice());
                        itemDTO.setTotalPrice(item.getTotalPrice());
                        itemDTO.setDiscountAmount(item.getDiscountAmount());
                        itemDTO.setTaxAmount(item.getTaxAmount());
                        itemDTO.setProductName(item.getProductName());
                        itemDTO.setProductSku(item.getProductSku());
                        itemDTO.setProductMainImage(item.getProductMainImage());
                        itemDTO.setProductThumbnail(item.getProductThumbnail());
                        itemDTO.setVariantInfo(item.getVariantInfo());
                        itemDTO.setStatus(item.getStatus());
                        itemDTO.setCreatedDate(item.getCreatedDate());
                        itemDTO.setModifiedDate(item.getModifiedDate());

                        // Copy order fields
                        itemDTO.setOrderId(order.getId());
                        itemDTO.setOrderNumber(order.getOrderNumber());
                        itemDTO.setOrderDate(order.getOrderDate());
                        itemDTO.setOrderStatus(order.getStatus());
                        itemDTO.setOrderTotalAmount(order.getTotalAmount());
                        itemDTO.setOrderFinalAmount(order.getFinalAmount());
                        itemDTO.setOrderCurrency(order.getCurrency());
                        itemDTO.setOrderPaymentStatus(order.getPaymentStatus());
                        itemDTO.setShippingMethod(order.getShippingMethod());
                        itemDTO.setTrackingNumber(order.getTrackingNumber());
                        itemDTO.setEstimatedDelivery(order.getEstimatedDelivery());
                        itemDTO.setActualDelivery(order.getActualDelivery());
                        itemDTO.setIsGift(order.getIsGift());
                        itemDTO.setGiftMessage(order.getGiftMessage());
                        itemDTO.setCouponCode(order.getCouponCode());

                        // Set address (use first address if multiple exist)
                        if (order.getAddresses() != null && !order.getAddresses().isEmpty()) {
                            itemDTO.setAddress(order.getAddresses().iterator().next());
                        }

                        // Set payment (use first payment if multiple exist)
                        if (order.getPayments() != null && !order.getPayments().isEmpty()) {
                            itemDTO.setPayment(order.getPayments().iterator().next());
                        }

                        return itemDTO;
                    })
            )
            .collect(Collectors.toList());
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(OrderCriteria criteria) {
        log.debug("count by criteria : {}", criteria);
        final Specification<Order> specification = createSpecification(criteria);
        return orderRepository.findAll(specification).stream().map(Order::getId).distinct().count();
    }

    /**
     * Function to convert {@link OrderCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Order> createSpecification(OrderCriteria criteria) {
        Specification<Order> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            if (criteria.getDistinct() != null) {
                specification = specification.and(distinct(criteria.getDistinct()));
            }
            if (criteria.getId() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getId(), Order_.id));
            }
            if (criteria.getOrderNumber() != null) {
                specification = specification.and(buildStringSpecification(criteria.getOrderNumber(), Order_.orderNumber));
            }
            if (criteria.getOrderDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getOrderDate(), Order_.orderDate));
            }
            if (criteria.getStatus() != null) {
                specification = specification.and(buildSpecification(criteria.getStatus(), Order_.status));
            }
            if (criteria.getTotalAmount() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getTotalAmount(), Order_.totalAmount));
            }
            if (criteria.getDiscountAmount() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getDiscountAmount(), Order_.discountAmount));
            }
            if (criteria.getTaxAmount() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getTaxAmount(), Order_.taxAmount));
            }
            if (criteria.getFinalAmount() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getFinalAmount(), Order_.finalAmount));
            }
            if (criteria.getCurrency() != null) {
                specification = specification.and(buildStringSpecification(criteria.getCurrency(), Order_.currency));
            }
            if (criteria.getPaymentStatus() != null) {
                specification = specification.and(buildSpecification(criteria.getPaymentStatus(), Order_.paymentStatus));
            }
            if (criteria.getCustomerType() != null) {
                specification = specification.and(buildSpecification(criteria.getCustomerType(), Order_.customerType));
            }
            if (criteria.getIsGift() != null) {
                specification = specification.and(buildSpecification(criteria.getIsGift(), Order_.isGift));
            }
            if (criteria.getGiftMessage() != null) {
                specification = specification.and(buildStringSpecification(criteria.getGiftMessage(), Order_.giftMessage));
            }
            if (criteria.getCouponCode() != null) {
                specification = specification.and(buildStringSpecification(criteria.getCouponCode(), Order_.couponCode));
            }
            if (criteria.getSource() != null) {
                specification = specification.and(buildSpecification(criteria.getSource(), Order_.source));
            }
            if (criteria.getDeviceType() != null) {
                specification = specification.and(buildSpecification(criteria.getDeviceType(), Order_.deviceType));
            }
            if (criteria.getIpAddress() != null) {
                specification = specification.and(buildStringSpecification(criteria.getIpAddress(), Order_.ipAddress));
            }
            if (criteria.getItemsId() != null) {
                specification =
                    specification.and(
                        buildSpecification(criteria.getItemsId(), root -> root.join(Order_.items, JoinType.LEFT).get(OrderItem_.id))
                    );
            }
            if (criteria.getItemsStatus() != null) {
                specification =
                    specification.and(
                        buildSpecification(criteria.getItemsStatus(), root -> root.join(Order_.items, JoinType.LEFT).get(OrderItem_.status))
                    );
            }
            if (criteria.getAddressesId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getAddressesId(),
                            root -> root.join(Order_.addresses, JoinType.LEFT).get(OrderAddress_.id)
                        )
                    );
            }
            if (criteria.getPaymentsId() != null) {
                specification =
                    specification.and(
                        buildSpecification(criteria.getPaymentsId(), root -> root.join(Order_.payments, JoinType.LEFT).get(Payment_.id))
                    );
            }
            if (criteria.getReturnOrdersId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getReturnOrdersId(),
                            root -> root.join(Order_.returnOrders, JoinType.LEFT).get(ReturnOrder_.id)
                        )
                    );
            }
            if (criteria.getAdjustmentsId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getAdjustmentsId(),
                            root -> root.join(Order_.adjustments, JoinType.LEFT).get(OrderAdjustment_.id)
                        )
                    );
            }
            if (criteria.getOrderHistoryId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getOrderHistoryId(),
                            root -> root.join(Order_.orderHistories, JoinType.LEFT).get(OrderHistory_.id)
                        )
                    );
            }
            if (criteria.getDeliveryAttemptsId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getDeliveryAttemptsId(),
                            root -> root.join(Order_.deliveryAttempts, JoinType.LEFT).get(DeliveryAttempt_.id)
                        )
                    );
            }
            if (criteria.getSupportTicketsId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getSupportTicketsId(),
                            root -> root.join(Order_.supportTickets, JoinType.LEFT).get(SupportTicket_.id)
                        )
                    );
            }
            if (criteria.getCustomerId() != null) {
                specification =
                    specification.and(
                        buildSpecification(criteria.getCustomerId(), root -> root.join(Order_.customer, JoinType.LEFT).get(UserProfile_.id))
                    );
            }
            if (criteria.getVendorId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getVendorId(),
                            root ->
                                root
                                    .join(Order_.items, JoinType.LEFT)
                                    .join(OrderItem_.product, JoinType.LEFT)
                                    .join(Product_.vendor, JoinType.LEFT)
                                    .get(Vendor_.id)
                        )
                    );
            }
        }
        return specification;
    }

    private void populatePayments(List<OrderSummaryDTO> orderDTOs) {
        for (OrderSummaryDTO orderDTO : orderDTOs) {
            List<Payment> payments = paymentRepository.findByOrderId(orderDTO.getId());
            orderDTO.setPayments(new HashSet<>(paymentMapper.toDto(payments)));
        }
    }

    private void populateAddresses(List<OrderSummaryDTO> orderDTOs) {
        for (OrderSummaryDTO orderDTO : orderDTOs) {
            List<OrderAddress> addresses = orderAddressRepository.findByOrderId(orderDTO.getId());
            orderDTO.setAddresses(new HashSet<>(orderAddressMapper.toDto(addresses)));
        }
    }
}
