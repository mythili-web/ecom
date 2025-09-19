package com.ecom.service.dto;

import com.ecom.domain.enumeration.CustomerType;
import com.ecom.domain.enumeration.DeviceType;
import com.ecom.domain.enumeration.OrderSource;
import com.ecom.domain.enumeration.OrderStatus;
import com.ecom.domain.enumeration.PaymentStatus;
import com.ecom.service.dto.OrderItemSummaryDTO;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import javax.persistence.Lob;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.Order} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class OrderDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 50)
    private String orderNumber;

    @NotNull
    private Instant orderDate;

    @NotNull
    private OrderStatus status;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal totalAmount;

    @DecimalMin(value = "0")
    private BigDecimal discountAmount;

    @DecimalMin(value = "0")
    private BigDecimal taxAmount;

    @DecimalMin(value = "0")
    private BigDecimal shippingAmount;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal finalAmount;

    @NotNull
    @Size(max = 3)
    private String currency;

    @NotNull
    private PaymentStatus paymentStatus;

    @Size(max = 100)
    private String shippingMethod;

    @Size(max = 100)
    private String trackingNumber;

    private LocalDate estimatedDelivery;

    private LocalDate actualDelivery;

    @Lob
    private String notes;

    @NotNull
    private CustomerType customerType;

    private Boolean isGift;

    @Size(max = 500)
    private String giftMessage;

    @Size(max = 50)
    private String couponCode;

    private OrderSource source;

    private DeviceType deviceType;

    @Size(max = 45)
    private String ipAddress;

    private UserProfileDTO customer;

    private Set<OrderItemSummaryDTO> items = new HashSet<>();

    private Set<OrderAddressSummaryDTO> addresses = new HashSet<>();

    private Set<PaymentSummaryDTO> payments = new HashSet<>();

    private Instant createdDate;

    private Instant modifiedDate;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public Instant getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(Instant orderDate) {
        this.orderDate = orderDate;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public BigDecimal getTaxAmount() {
        return taxAmount;
    }

    public void setTaxAmount(BigDecimal taxAmount) {
        this.taxAmount = taxAmount;
    }

    public BigDecimal getShippingAmount() {
        return shippingAmount;
    }

    public void setShippingAmount(BigDecimal shippingAmount) {
        this.shippingAmount = shippingAmount;
    }

    public BigDecimal getFinalAmount() {
        return finalAmount;
    }

    public void setFinalAmount(BigDecimal finalAmount) {
        this.finalAmount = finalAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getShippingMethod() {
        return shippingMethod;
    }

    public void setShippingMethod(String shippingMethod) {
        this.shippingMethod = shippingMethod;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    public LocalDate getEstimatedDelivery() {
        return estimatedDelivery;
    }

    public void setEstimatedDelivery(LocalDate estimatedDelivery) {
        this.estimatedDelivery = estimatedDelivery;
    }

    public LocalDate getActualDelivery() {
        return actualDelivery;
    }

    public void setActualDelivery(LocalDate actualDelivery) {
        this.actualDelivery = actualDelivery;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public CustomerType getCustomerType() {
        return customerType;
    }

    public void setCustomerType(CustomerType customerType) {
        this.customerType = customerType;
    }

    public Boolean getIsGift() {
        return isGift;
    }

    public void setIsGift(Boolean isGift) {
        this.isGift = isGift;
    }

    public String getGiftMessage() {
        return giftMessage;
    }

    public void setGiftMessage(String giftMessage) {
        this.giftMessage = giftMessage;
    }

    public String getCouponCode() {
        return couponCode;
    }

    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode;
    }

    public OrderSource getSource() {
        return source;
    }

    public void setSource(OrderSource source) {
        this.source = source;
    }

    public DeviceType getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(DeviceType deviceType) {
        this.deviceType = deviceType;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public UserProfileDTO getCustomer() {
        return customer;
    }

    public void setCustomer(UserProfileDTO customer) {
        this.customer = customer;
    }

    public Set<OrderItemSummaryDTO> getItems() {
        return items;
    }

    public void setItems(Set<OrderItemSummaryDTO> items) {
        this.items = items;
    }

    public Set<OrderAddressSummaryDTO> getAddresses() {
        return addresses;
    }

    public void setAddresses(Set<OrderAddressSummaryDTO> addresses) {
        this.addresses = addresses;
    }

    public Set<PaymentSummaryDTO> getPayments() {
        return payments;
    }

    public void setPayments(Set<PaymentSummaryDTO> payments) {
        this.payments = payments;
    }

    public Instant getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return modifiedDate;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OrderDTO)) {
            return false;
        }

        OrderDTO orderDTO = (OrderDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, orderDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "OrderDTO{" +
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
            ", customer=" + getCustomer() +
            ", items=" + getItems() +
            ", addresses=" + getAddresses() +
            ", payments=" + getPayments() +
            "}";


    }
}
