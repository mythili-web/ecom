package com.ecom.service.dto;

import com.ecom.domain.enumeration.OrderItemStatus;
import com.ecom.domain.enumeration.OrderStatus;
import com.ecom.domain.enumeration.PaymentStatus;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for order items with associated order, address, and payment details.
 * Used for item-wise order responses where each item includes its order context.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class OrderItemWithDetailsDTO implements Serializable {

    private Long id;

    @NotNull
    @Min(value = 1)
    private Integer quantity;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal unitPrice;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal totalPrice;

    @DecimalMin(value = "0")
    private BigDecimal discountAmount;

    @DecimalMin(value = "0")
    private BigDecimal taxAmount;

    @NotNull
    @Size(max = 200)
    private String productName;

    @NotNull
    @Size(max = 50)
    private String productSku;

    private String productMainImage;

    private String productThumbnail;

    private String variantInfo;

    private OrderItemStatus status;

    private Instant createdDate;

    private Instant modifiedDate;

    // Order details
    private Long orderId;

    @NotNull
    @Size(max = 50)
    private String orderNumber;

    @NotNull
    private Instant orderDate;

    @NotNull
    private OrderStatus orderStatus;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal orderTotalAmount;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal orderFinalAmount;

    @NotNull
    @Size(max = 3)
    private String orderCurrency;

    @NotNull
    private PaymentStatus orderPaymentStatus;

    @Size(max = 100)
    private String shippingMethod;

    @Size(max = 100)
    private String trackingNumber;

    private LocalDate estimatedDelivery;

    private LocalDate actualDelivery;

    private Boolean isGift;

    @Size(max = 500)
    private String giftMessage;

    @Size(max = 50)
    private String couponCode;

    // Address details
    private OrderAddressSummaryDTO address;

    // Payment details
    private PaymentSummaryDTO payment;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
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

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductSku() {
        return productSku;
    }

    public void setProductSku(String productSku) {
        this.productSku = productSku;
    }

    public String getProductMainImage() {
        return productMainImage;
    }

    public void setProductMainImage(String productMainImage) {
        this.productMainImage = productMainImage;
    }

    public String getProductThumbnail() {
        return productThumbnail;
    }

    public void setProductThumbnail(String productThumbnail) {
        this.productThumbnail = productThumbnail;
    }

    public String getVariantInfo() {
        return variantInfo;
    }

    public void setVariantInfo(String variantInfo) {
        this.variantInfo = variantInfo;
    }

    public OrderItemStatus getStatus() {
        return status;
    }

    public void setStatus(OrderItemStatus status) {
        this.status = status;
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

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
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

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    public BigDecimal getOrderTotalAmount() {
        return orderTotalAmount;
    }

    public void setOrderTotalAmount(BigDecimal orderTotalAmount) {
        this.orderTotalAmount = orderTotalAmount;
    }

    public BigDecimal getOrderFinalAmount() {
        return orderFinalAmount;
    }

    public void setOrderFinalAmount(BigDecimal orderFinalAmount) {
        this.orderFinalAmount = orderFinalAmount;
    }

    public String getOrderCurrency() {
        return orderCurrency;
    }

    public void setOrderCurrency(String orderCurrency) {
        this.orderCurrency = orderCurrency;
    }

    public PaymentStatus getOrderPaymentStatus() {
        return orderPaymentStatus;
    }

    public void setOrderPaymentStatus(PaymentStatus orderPaymentStatus) {
        this.orderPaymentStatus = orderPaymentStatus;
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

    public OrderAddressSummaryDTO getAddress() {
        return address;
    }

    public void setAddress(OrderAddressSummaryDTO address) {
        this.address = address;
    }

    public PaymentSummaryDTO getPayment() {
        return payment;
    }

    public void setPayment(PaymentSummaryDTO payment) {
        this.payment = payment;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OrderItemWithDetailsDTO)) {
            return false;
        }

        OrderItemWithDetailsDTO orderItemWithDetailsDTO = (OrderItemWithDetailsDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, orderItemWithDetailsDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "OrderItemWithDetailsDTO{" +
            "id=" + getId() +
            ", quantity=" + getQuantity() +
            ", unitPrice=" + getUnitPrice() +
            ", totalPrice=" + getTotalPrice() +
            ", discountAmount=" + getDiscountAmount() +
            ", taxAmount=" + getTaxAmount() +
            ", productName='" + getProductName() + "'" +
            ", productSku='" + getProductSku() + "'" +
            ", productMainImage='" + getProductMainImage() + "'" +
            ", productThumbnail='" + getProductThumbnail() + "'" +
            ", variantInfo='" + getVariantInfo() + "'" +
            ", status='" + getStatus() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            ", orderId=" + getOrderId() +
            ", orderNumber='" + getOrderNumber() + "'" +
            ", orderDate='" + getOrderDate() + "'" +
            ", orderStatus='" + getOrderStatus() + "'" +
            ", orderTotalAmount=" + getOrderTotalAmount() +
            ", orderFinalAmount=" + getOrderFinalAmount() +
            ", orderCurrency='" + getOrderCurrency() + "'" +
            ", orderPaymentStatus='" + getOrderPaymentStatus() + "'" +
            ", shippingMethod='" + getShippingMethod() + "'" +
            ", trackingNumber='" + getTrackingNumber() + "'" +
            ", estimatedDelivery='" + getEstimatedDelivery() + "'" +
            ", actualDelivery='" + getActualDelivery() + "'" +
            ", isGift='" + getIsGift() + "'" +
            ", giftMessage='" + getGiftMessage() + "'" +
            ", couponCode='" + getCouponCode() + "'" +
            ", address=" + getAddress() +
            ", payment=" + getPayment() +
            "}";
    }
}
