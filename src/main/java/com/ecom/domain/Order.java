package com.ecom.domain;

import com.ecom.domain.enumeration.CustomerType;
import com.ecom.domain.enumeration.DeviceType;
import com.ecom.domain.enumeration.OrderSource;
import com.ecom.domain.enumeration.OrderStatus;
import com.ecom.domain.enumeration.PaymentStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Type;

/**
 * A Order.
 */
@Entity
@Table(name = "sys_order")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "order")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Order implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 50)
    @Column(name = "order_number", length = 50, nullable = false, unique = true)
    private String orderNumber;

    @NotNull
    @Column(name = "order_date", nullable = false)
    private Instant orderDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private OrderStatus status;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "total_amount", precision = 21, scale = 2, nullable = false)
    private BigDecimal totalAmount;

    @DecimalMin(value = "0")
    @Column(name = "discount_amount", precision = 21, scale = 2)
    private BigDecimal discountAmount;

    @DecimalMin(value = "0")
    @Column(name = "tax_amount", precision = 21, scale = 2)
    private BigDecimal taxAmount;

    @DecimalMin(value = "0")
    @Column(name = "shipping_amount", precision = 21, scale = 2)
    private BigDecimal shippingAmount;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "final_amount", precision = 21, scale = 2, nullable = false)
    private BigDecimal finalAmount;

    @NotNull
    @Size(max = 3)
    @Column(name = "currency", length = 3, nullable = false)
    private String currency;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false)
    private PaymentStatus paymentStatus;

    @Size(max = 100)
    @Column(name = "shipping_method", length = 100)
    private String shippingMethod;

    @Size(max = 100)
    @Column(name = "tracking_number", length = 100)
    private String trackingNumber;

    @Column(name = "estimated_delivery")
    private LocalDate estimatedDelivery;

    @Column(name = "actual_delivery")
    private LocalDate actualDelivery;

    @Lob
    @Type(type = "org.hibernate.type.TextType")
    @Column(name = "notes")
    private String notes;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "customer_type", nullable = false)
    private CustomerType customerType;

    @Column(name = "is_gift")
    private Boolean isGift;

    @Size(max = 500)
    @Column(name = "gift_message", length = 500)
    private String giftMessage;

    @Size(max = 50)
    @Column(name = "coupon_code", length = 50)
    private String couponCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "source")
    private OrderSource source;

    @Enumerated(EnumType.STRING)
    @Column(name = "device_type")
    private DeviceType deviceType;

    @Size(max = 45)
    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "product", "variant", "order" }, allowSetters = true)
    private Set<OrderItem> items = new HashSet<>();

    @OneToMany(mappedBy = "order")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "city", "state", "country", "pincode", "order" }, allowSetters = true)
    private Set<OrderAddress> addresses = new HashSet<>();

    @OneToMany(mappedBy = "order")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "createdBy", "modifiedBy", "order", "gateway", "paymentMethodType" }, allowSetters = true)
    private Set<Payment> payments = new HashSet<>();

    @OneToMany(mappedBy = "order")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "items", "createdBy", "modifiedBy", "order", "processedByUser" }, allowSetters = true)
    private Set<ReturnOrder> returnOrders = new HashSet<>();

    @OneToMany(mappedBy = "order")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "adjustmentHistories", "createdBy", "approvedBy", "order" }, allowSetters = true)
    private Set<OrderAdjustment> adjustments = new HashSet<>();

    @OneToMany(mappedBy = "order")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "eventBy", "reversedBy", "order" }, allowSetters = true)
    private Set<OrderHistory> orderHistories = new HashSet<>();

    @OneToMany(mappedBy = "order")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "trackingUpdates", "deliveryAttempts", "shippingMethod", "order" }, allowSetters = true)
    private Set<Shipment> shipments = new HashSet<>();

    @OneToMany(mappedBy = "order")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "deliveryAgent", "pincode", "createdBy", "modifiedBy", "order", "shipment" }, allowSetters = true)
    private Set<DeliveryAttempt> deliveryAttempts = new HashSet<>();

    @OneToMany(mappedBy = "order")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(
        value = { "messages", "escalations", "createdBy", "assignedAgent", "assignedTeam", "customer", "product", "order" },
        allowSetters = true
    )
    private Set<SupportTicket> supportTickets = new HashSet<>();

    @ManyToOne
    @JsonIgnoreProperties(
        value = {
            "user",
            "addresses",
            "userRoles",
            "orders",
            "carts",
            "wishlists",
            "notifications",
            "contactForms",
            "assignedContactForms",
            "processedReturnOrders",
            "searchQueries",
            "otpVerifications",
            "authenticationLogs",
            "purchasedGiftCards",
            "supportTickets",
            "chatSessions",
            "authoredKnowledgeBases",
            "reviewedKnowledgeBases",
            "country",
            "createdBy",
            "modifiedBy",
        },
        allowSetters = true
    )
    private UserProfile customer;

    @Column(name = "created_date")
    private Instant createdDate;

    @Column(name = "modified_date")
    private Instant modifiedDate;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Order id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOrderNumber() {
        return this.orderNumber;
    }

    public Order orderNumber(String orderNumber) {
        this.setOrderNumber(orderNumber);
        return this;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public Instant getOrderDate() {
        return this.orderDate;
    }

    public Order orderDate(Instant orderDate) {
        this.setOrderDate(orderDate);
        return this;
    }

    public void setOrderDate(Instant orderDate) {
        this.orderDate = orderDate;
    }

    public OrderStatus getStatus() {
        return this.status;
    }

    public Order status(OrderStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public BigDecimal getTotalAmount() {
        return this.totalAmount;
    }

    public Order totalAmount(BigDecimal totalAmount) {
        this.setTotalAmount(totalAmount);
        return this;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getDiscountAmount() {
        return this.discountAmount;
    }

    public Order discountAmount(BigDecimal discountAmount) {
        this.setDiscountAmount(discountAmount);
        return this;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public BigDecimal getTaxAmount() {
        return this.taxAmount;
    }

    public Order taxAmount(BigDecimal taxAmount) {
        this.setTaxAmount(taxAmount);
        return this;
    }

    public void setTaxAmount(BigDecimal taxAmount) {
        this.taxAmount = taxAmount;
    }

    public BigDecimal getShippingAmount() {
        return this.shippingAmount;
    }

    public Order shippingAmount(BigDecimal shippingAmount) {
        this.setShippingAmount(shippingAmount);
        return this;
    }

    public void setShippingAmount(BigDecimal shippingAmount) {
        this.shippingAmount = shippingAmount;
    }

    public BigDecimal getFinalAmount() {
        return this.finalAmount;
    }

    public Order finalAmount(BigDecimal finalAmount) {
        this.setFinalAmount(finalAmount);
        return this;
    }

    public void setFinalAmount(BigDecimal finalAmount) {
        this.finalAmount = finalAmount;
    }

    public String getCurrency() {
        return this.currency;
    }

    public Order currency(String currency) {
        this.setCurrency(currency);
        return this;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public PaymentStatus getPaymentStatus() {
        return this.paymentStatus;
    }

    public Order paymentStatus(PaymentStatus paymentStatus) {
        this.setPaymentStatus(paymentStatus);
        return this;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getShippingMethod() {
        return this.shippingMethod;
    }

    public Order shippingMethod(String shippingMethod) {
        this.setShippingMethod(shippingMethod);
        return this;
    }

    public void setShippingMethod(String shippingMethod) {
        this.shippingMethod = shippingMethod;
    }

    public String getTrackingNumber() {
        return this.trackingNumber;
    }

    public Order trackingNumber(String trackingNumber) {
        this.setTrackingNumber(trackingNumber);
        return this;
    }

    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    public LocalDate getEstimatedDelivery() {
        return this.estimatedDelivery;
    }

    public Order estimatedDelivery(LocalDate estimatedDelivery) {
        this.setEstimatedDelivery(estimatedDelivery);
        return this;
    }

    public void setEstimatedDelivery(LocalDate estimatedDelivery) {
        this.estimatedDelivery = estimatedDelivery;
    }

    public LocalDate getActualDelivery() {
        return this.actualDelivery;
    }

    public Order actualDelivery(LocalDate actualDelivery) {
        this.setActualDelivery(actualDelivery);
        return this;
    }

    public void setActualDelivery(LocalDate actualDelivery) {
        this.actualDelivery = actualDelivery;
    }

    public String getNotes() {
        return this.notes;
    }

    public Order notes(String notes) {
        this.setNotes(notes);
        return this;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public CustomerType getCustomerType() {
        return this.customerType;
    }

    public Order customerType(CustomerType customerType) {
        this.setCustomerType(customerType);
        return this;
    }

    public void setCustomerType(CustomerType customerType) {
        this.customerType = customerType;
    }

    public Boolean getIsGift() {
        return this.isGift;
    }

    public Order isGift(Boolean isGift) {
        this.setIsGift(isGift);
        return this;
    }

    public void setIsGift(Boolean isGift) {
        this.isGift = isGift;
    }

    public String getGiftMessage() {
        return this.giftMessage;
    }

    public Order giftMessage(String giftMessage) {
        this.setGiftMessage(giftMessage);
        return this;
    }

    public void setGiftMessage(String giftMessage) {
        this.giftMessage = giftMessage;
    }

    public String getCouponCode() {
        return this.couponCode;
    }

    public Order couponCode(String couponCode) {
        this.setCouponCode(couponCode);
        return this;
    }

    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode;
    }

    public OrderSource getSource() {
        return this.source;
    }

    public Order source(OrderSource source) {
        this.setSource(source);
        return this;
    }

    public void setSource(OrderSource source) {
        this.source = source;
    }

    public DeviceType getDeviceType() {
        return this.deviceType;
    }

    public Order deviceType(DeviceType deviceType) {
        this.setDeviceType(deviceType);
        return this;
    }

    public void setDeviceType(DeviceType deviceType) {
        this.deviceType = deviceType;
    }

    public String getIpAddress() {
        return this.ipAddress;
    }

    public Order ipAddress(String ipAddress) {
        this.setIpAddress(ipAddress);
        return this;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public Set<OrderItem> getItems() {
        return this.items;
    }

    public void setItems(Set<OrderItem> orderItems) {
        if (this.items != null) {
            this.items.forEach(i -> i.setOrder(null));
        }
        if (orderItems != null) {
            orderItems.forEach(i -> i.setOrder(this));
        }
        this.items = orderItems;
    }

    public Order items(Set<OrderItem> orderItems) {
        this.setItems(orderItems);
        return this;
    }

    public Order addItems(OrderItem orderItem) {
        this.items.add(orderItem);
        orderItem.setOrder(this);
        return this;
    }

    public Order removeItems(OrderItem orderItem) {
        this.items.remove(orderItem);
        orderItem.setOrder(null);
        return this;
    }

    public Set<OrderAddress> getAddresses() {
        return this.addresses;
    }

    public void setAddresses(Set<OrderAddress> orderAddresses) {
        if (this.addresses != null) {
            this.addresses.forEach(i -> i.setOrder(null));
        }
        if (orderAddresses != null) {
            orderAddresses.forEach(i -> i.setOrder(this));
        }
        this.addresses = orderAddresses;
    }

    public Order addresses(Set<OrderAddress> orderAddresses) {
        this.setAddresses(orderAddresses);
        return this;
    }

    public Order addAddresses(OrderAddress orderAddress) {
        this.addresses.add(orderAddress);
        orderAddress.setOrder(this);
        return this;
    }

    public Order removeAddresses(OrderAddress orderAddress) {
        this.addresses.remove(orderAddress);
        orderAddress.setOrder(null);
        return this;
    }

    public Set<Payment> getPayments() {
        return this.payments;
    }

    public void setPayments(Set<Payment> payments) {
        if (this.payments != null) {
            this.payments.forEach(i -> i.setOrder(null));
        }
        if (payments != null) {
            payments.forEach(i -> i.setOrder(this));
        }
        this.payments = payments;
    }

    public Order payments(Set<Payment> payments) {
        this.setPayments(payments);
        return this;
    }

    public Order addPayments(Payment payment) {
        this.payments.add(payment);
        payment.setOrder(this);
        return this;
    }

    public Order removePayments(Payment payment) {
        this.payments.remove(payment);
        payment.setOrder(null);
        return this;
    }

    public Set<ReturnOrder> getReturnOrders() {
        return this.returnOrders;
    }

    public void setReturnOrders(Set<ReturnOrder> returnOrders) {
        if (this.returnOrders != null) {
            this.returnOrders.forEach(i -> i.setOrder(null));
        }
        if (returnOrders != null) {
            returnOrders.forEach(i -> i.setOrder(this));
        }
        this.returnOrders = returnOrders;
    }

    public Order returnOrders(Set<ReturnOrder> returnOrders) {
        this.setReturnOrders(returnOrders);
        return this;
    }

    public Order addReturnOrders(ReturnOrder returnOrder) {
        this.returnOrders.add(returnOrder);
        returnOrder.setOrder(this);
        return this;
    }

    public Order removeReturnOrders(ReturnOrder returnOrder) {
        this.returnOrders.remove(returnOrder);
        returnOrder.setOrder(null);
        return this;
    }

    public Set<OrderAdjustment> getAdjustments() {
        return this.adjustments;
    }

    public void setAdjustments(Set<OrderAdjustment> orderAdjustments) {
        if (this.adjustments != null) {
            this.adjustments.forEach(i -> i.setOrder(null));
        }
        if (orderAdjustments != null) {
            orderAdjustments.forEach(i -> i.setOrder(this));
        }
        this.adjustments = orderAdjustments;
    }

    public Order adjustments(Set<OrderAdjustment> orderAdjustments) {
        this.setAdjustments(orderAdjustments);
        return this;
    }

    public Order addAdjustments(OrderAdjustment orderAdjustment) {
        this.adjustments.add(orderAdjustment);
        orderAdjustment.setOrder(this);
        return this;
    }

    public Order removeAdjustments(OrderAdjustment orderAdjustment) {
        this.adjustments.remove(orderAdjustment);
        orderAdjustment.setOrder(null);
        return this;
    }

    public Set<OrderHistory> getOrderHistories() {
        return this.orderHistories;
    }

    public void setOrderHistories(Set<OrderHistory> orderHistories) {
        if (this.orderHistories != null) {
            this.orderHistories.forEach(i -> i.setOrder(null));
        }
        if (orderHistories != null) {
            orderHistories.forEach(i -> i.setOrder(this));
        }
        this.orderHistories = orderHistories;
    }

    public Order orderHistories(Set<OrderHistory> orderHistories) {
        this.setOrderHistories(orderHistories);
        return this;
    }

    public Order addOrderHistory(OrderHistory orderHistory) {
        this.orderHistories.add(orderHistory);
        orderHistory.setOrder(this);
        return this;
    }

    public Order removeOrderHistory(OrderHistory orderHistory) {
        this.orderHistories.remove(orderHistory);
        orderHistory.setOrder(null);
        return this;
    }

    public Set<Shipment> getShipments() {
        return this.shipments;
    }

    public void setShipments(Set<Shipment> shipments) {
        if (this.shipments != null) {
            this.shipments.forEach(i -> i.setOrder(null));
        }
        if (shipments != null) {
            shipments.forEach(i -> i.setOrder(this));
        }
        this.shipments = shipments;
    }

    public Order shipments(Set<Shipment> shipments) {
        this.setShipments(shipments);
        return this;
    }

    public Order addShipments(Shipment shipment) {
        this.shipments.add(shipment);
        shipment.setOrder(this);
        return this;
    }

    public Order removeShipments(Shipment shipment) {
        this.shipments.remove(shipment);
        shipment.setOrder(null);
        return this;
    }

    public Set<DeliveryAttempt> getDeliveryAttempts() {
        return this.deliveryAttempts;
    }

    public void setDeliveryAttempts(Set<DeliveryAttempt> deliveryAttempts) {
        if (this.deliveryAttempts != null) {
            this.deliveryAttempts.forEach(i -> i.setOrder(null));
        }
        if (deliveryAttempts != null) {
            deliveryAttempts.forEach(i -> i.setOrder(this));
        }
        this.deliveryAttempts = deliveryAttempts;
    }

    public Order deliveryAttempts(Set<DeliveryAttempt> deliveryAttempts) {
        this.setDeliveryAttempts(deliveryAttempts);
        return this;
    }

    public Order addDeliveryAttempts(DeliveryAttempt deliveryAttempt) {
        this.deliveryAttempts.add(deliveryAttempt);
        deliveryAttempt.setOrder(this);
        return this;
    }

    public Order removeDeliveryAttempts(DeliveryAttempt deliveryAttempt) {
        this.deliveryAttempts.remove(deliveryAttempt);
        deliveryAttempt.setOrder(null);
        return this;
    }

    public Set<SupportTicket> getSupportTickets() {
        return this.supportTickets;
    }

    public void setSupportTickets(Set<SupportTicket> supportTickets) {
        if (this.supportTickets != null) {
            this.supportTickets.forEach(i -> i.setOrder(null));
        }
        if (supportTickets != null) {
            supportTickets.forEach(i -> i.setOrder(this));
        }
        this.supportTickets = supportTickets;
    }

    public Order supportTickets(Set<SupportTicket> supportTickets) {
        this.setSupportTickets(supportTickets);
        return this;
    }

    public Order addSupportTickets(SupportTicket supportTicket) {
        this.supportTickets.add(supportTicket);
        supportTicket.setOrder(this);
        return this;
    }

    public Order removeSupportTickets(SupportTicket supportTicket) {
        this.supportTickets.remove(supportTicket);
        supportTicket.setOrder(null);
        return this;
    }

    public UserProfile getCustomer() {
        return this.customer;
    }

    public void setCustomer(UserProfile userProfile) {
        this.customer = userProfile;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public Order createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public Order modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public Order customer(UserProfile userProfile) {
        this.setCustomer(userProfile);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Order)) {
            return false;
        }
        return id != null && id.equals(((Order) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Order{" +
            "id=" + getId() +
            ", orderNumber='" + getOrderNumber() + "'" +
            ", orderDate='" + getOrderDate() + "'" +
            ", status='" + getStatus() + "'" +
            ", totalAmount=" + getTotalAmount() +
            ", discountAmount=" + getDiscountAmount() +
            ", taxAmount=" + getTaxAmount() +
            ", shippingAmount=" + getShippingAmount() +
            ", finalAmount=" + getFinalAmount() +
            ", currency='" + getCurrency() + "'" +
            ", paymentStatus='" + getPaymentStatus() + "'" +
            ", shippingMethod='" + getShippingMethod() + "'" +
            ", trackingNumber='" + getTrackingNumber() + "'" +
            ", estimatedDelivery='" + getEstimatedDelivery() + "'" +
            ", actualDelivery='" + getActualDelivery() + "'" +
            ", notes='" + getNotes() + "'" +
            ", customerType='" + getCustomerType() + "'" +
            ", isGift='" + getIsGift() + "'" +
            ", giftMessage='" + getGiftMessage() + "'" +
            ", couponCode='" + getCouponCode() + "'" +
            ", source='" + getSource() + "'" +
            ", deviceType='" + getDeviceType() + "'" +
            ", ipAddress='" + getIpAddress() + "'" +
            "}";
    }
}
