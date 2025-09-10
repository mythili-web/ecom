package com.ecom.service;

import com.ecom.domain.*; // for static metamodels
import com.ecom.domain.Order;
import com.ecom.repository.OrderRepository;
import com.ecom.repository.search.OrderSearchRepository;
import com.ecom.service.criteria.OrderCriteria;
import com.ecom.service.dto.OrderDTO;
import com.ecom.service.mapper.OrderMapper;
import java.util.List;
import javax.persistence.criteria.JoinType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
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

    private final OrderMapper orderMapper;

    private final OrderSearchRepository orderSearchRepository;

    public OrderQueryService(OrderRepository orderRepository, OrderMapper orderMapper, OrderSearchRepository orderSearchRepository) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
        this.orderSearchRepository = orderSearchRepository;
    }

    /**
     * Return a {@link List} of {@link OrderDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public List<OrderDTO> findByCriteria(OrderCriteria criteria) {
        log.debug("find by criteria : {}", criteria);
        final Specification<Order> specification = createSpecification(criteria);
        return orderMapper.toDto(orderRepository.findAll(specification));
    }

    /**
     * Return a {@link Page} of {@link OrderDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<OrderDTO> findByCriteria(OrderCriteria criteria, Pageable page) {
        log.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Order> specification = createSpecification(criteria);
        return orderRepository.findAll(specification, page).map(orderMapper::toDto);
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
        return orderRepository.count(specification);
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
            if (criteria.getShippingAmount() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getShippingAmount(), Order_.shippingAmount));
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
            if (criteria.getShippingMethod() != null) {
                specification = specification.and(buildStringSpecification(criteria.getShippingMethod(), Order_.shippingMethod));
            }
            if (criteria.getTrackingNumber() != null) {
                specification = specification.and(buildStringSpecification(criteria.getTrackingNumber(), Order_.trackingNumber));
            }
            if (criteria.getEstimatedDelivery() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getEstimatedDelivery(), Order_.estimatedDelivery));
            }
            if (criteria.getActualDelivery() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getActualDelivery(), Order_.actualDelivery));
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
            if (criteria.getShipmentsId() != null) {
                specification =
                    specification.and(
                        buildSpecification(criteria.getShipmentsId(), root -> root.join(Order_.shipments, JoinType.LEFT).get(Shipment_.id))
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
        }
        return specification;
    }
}
