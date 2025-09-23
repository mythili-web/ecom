package com.ecom.service.criteria;

import com.ecom.domain.enumeration.CustomerType;
import com.ecom.domain.enumeration.DeviceType;
import com.ecom.domain.enumeration.OrderItemStatus;
import com.ecom.domain.enumeration.OrderSource;
import com.ecom.domain.enumeration.OrderStatus;
import com.ecom.domain.enumeration.PaymentStatus;
import java.io.Serializable;
import java.util.Objects;
import org.springdoc.api.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.ecom.domain.Order} entity. This class is used
 * in {@link com.ecom.web.rest.OrderResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /orders?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class OrderCriteria implements Serializable, Criteria {

    /**
     * Class for filtering OrderStatus
     */
    public static class OrderStatusFilter extends Filter<OrderStatus> {

        public OrderStatusFilter() {}

        public OrderStatusFilter(OrderStatusFilter filter) {
            super(filter);
        }

        @Override
        public OrderStatusFilter copy() {
            return new OrderStatusFilter(this);
        }
    }

    /**
     * Class for filtering PaymentStatus
     */
    public static class PaymentStatusFilter extends Filter<PaymentStatus> {

        public PaymentStatusFilter() {}

        public PaymentStatusFilter(PaymentStatusFilter filter) {
            super(filter);
        }

        @Override
        public PaymentStatusFilter copy() {
            return new PaymentStatusFilter(this);
        }
    }

    /**
     * Class for filtering CustomerType
     */
    public static class CustomerTypeFilter extends Filter<CustomerType> {

        public CustomerTypeFilter() {}

        public CustomerTypeFilter(CustomerTypeFilter filter) {
            super(filter);
        }

        @Override
        public CustomerTypeFilter copy() {
            return new CustomerTypeFilter(this);
        }
    }

    /**
     * Class for filtering OrderSource
     */
    public static class OrderSourceFilter extends Filter<OrderSource> {

        public OrderSourceFilter() {}

        public OrderSourceFilter(OrderSourceFilter filter) {
            super(filter);
        }

        @Override
        public OrderSourceFilter copy() {
            return new OrderSourceFilter(this);
        }
    }

    /**
     * Class for filtering DeviceType
     */
    public static class DeviceTypeFilter extends Filter<DeviceType> {

        public DeviceTypeFilter() {}

        public DeviceTypeFilter(DeviceTypeFilter filter) {
            super(filter);
        }

        @Override
        public DeviceTypeFilter copy() {
            return new DeviceTypeFilter(this);
        }
    }

    /**
     * Class for filtering OrderItemStatus
     */
    public static class OrderItemStatusFilter extends Filter<OrderItemStatus> {

        public OrderItemStatusFilter() {}

        public OrderItemStatusFilter(OrderItemStatusFilter filter) {
            super(filter);
        }

        @Override
        public OrderItemStatusFilter copy() {
            return new OrderItemStatusFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter orderNumber;

    private InstantFilter orderDate;

    private OrderStatusFilter status;

    private OrderItemStatusFilter itemsStatus;

    private BigDecimalFilter totalAmount;

    private BigDecimalFilter discountAmount;

    private BigDecimalFilter taxAmount;

    private BigDecimalFilter shippingAmount;

    private BigDecimalFilter finalAmount;

    private StringFilter currency;

    private PaymentStatusFilter paymentStatus;

    private StringFilter shippingMethod;

    private StringFilter trackingNumber;

    private LocalDateFilter estimatedDelivery;

    private LocalDateFilter actualDelivery;

    private CustomerTypeFilter customerType;

    private BooleanFilter isGift;

    private StringFilter giftMessage;

    private StringFilter couponCode;

    private OrderSourceFilter source;

    private DeviceTypeFilter deviceType;

    private StringFilter ipAddress;

    private LongFilter itemsId;

    private LongFilter addressesId;

    private LongFilter paymentsId;

    private LongFilter returnOrdersId;

    private LongFilter adjustmentsId;

    private LongFilter orderHistoryId;

    private LongFilter shipmentsId;

    private LongFilter deliveryAttemptsId;

    private LongFilter supportTicketsId;

    private LongFilter customerId;

    private LongFilter vendorId;

    private Boolean distinct;

    public OrderCriteria() {}

    public OrderCriteria(OrderCriteria other) {
        this.id = other.id == null ? null : other.id.copy();
        this.orderNumber = other.orderNumber == null ? null : other.orderNumber.copy();
        this.orderDate = other.orderDate == null ? null : other.orderDate.copy();
        this.status = other.status == null ? null : other.status.copy();
        this.itemsStatus = other.itemsStatus == null ? null : other.itemsStatus.copy();
        this.totalAmount = other.totalAmount == null ? null : other.totalAmount.copy();
        this.discountAmount = other.discountAmount == null ? null : other.discountAmount.copy();
        this.taxAmount = other.taxAmount == null ? null : other.taxAmount.copy();
        this.shippingAmount = other.shippingAmount == null ? null : other.shippingAmount.copy();
        this.finalAmount = other.finalAmount == null ? null : other.finalAmount.copy();
        this.currency = other.currency == null ? null : other.currency.copy();
        this.paymentStatus = other.paymentStatus == null ? null : other.paymentStatus.copy();
        this.shippingMethod = other.shippingMethod == null ? null : other.shippingMethod.copy();
        this.trackingNumber = other.trackingNumber == null ? null : other.trackingNumber.copy();
        this.estimatedDelivery = other.estimatedDelivery == null ? null : other.estimatedDelivery.copy();
        this.actualDelivery = other.actualDelivery == null ? null : other.actualDelivery.copy();
        this.customerType = other.customerType == null ? null : other.customerType.copy();
        this.isGift = other.isGift == null ? null : other.isGift.copy();
        this.giftMessage = other.giftMessage == null ? null : other.giftMessage.copy();
        this.couponCode = other.couponCode == null ? null : other.couponCode.copy();
        this.source = other.source == null ? null : other.source.copy();
        this.deviceType = other.deviceType == null ? null : other.deviceType.copy();
        this.ipAddress = other.ipAddress == null ? null : other.ipAddress.copy();
        this.itemsId = other.itemsId == null ? null : other.itemsId.copy();
        this.addressesId = other.addressesId == null ? null : other.addressesId.copy();
        this.paymentsId = other.paymentsId == null ? null : other.paymentsId.copy();
        this.returnOrdersId = other.returnOrdersId == null ? null : other.returnOrdersId.copy();
        this.adjustmentsId = other.adjustmentsId == null ? null : other.adjustmentsId.copy();
        this.orderHistoryId = other.orderHistoryId == null ? null : other.orderHistoryId.copy();
        this.shipmentsId = other.shipmentsId == null ? null : other.shipmentsId.copy();
        this.deliveryAttemptsId = other.deliveryAttemptsId == null ? null : other.deliveryAttemptsId.copy();
        this.supportTicketsId = other.supportTicketsId == null ? null : other.supportTicketsId.copy();
        this.customerId = other.customerId == null ? null : other.customerId.copy();
        this.vendorId = other.vendorId == null ? null : other.vendorId.copy();
        this.distinct = other.distinct;
    }

    @Override
    public OrderCriteria copy() {
        return new OrderCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public LongFilter id() {
        if (id == null) {
            id = new LongFilter();
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public StringFilter getOrderNumber() {
        return orderNumber;
    }

    public StringFilter orderNumber() {
        if (orderNumber == null) {
            orderNumber = new StringFilter();
        }
        return orderNumber;
    }

    public void setOrderNumber(StringFilter orderNumber) {
        this.orderNumber = orderNumber;
    }

    public InstantFilter getOrderDate() {
        return orderDate;
    }

    public InstantFilter orderDate() {
        if (orderDate == null) {
            orderDate = new InstantFilter();
        }
        return orderDate;
    }

    public void setOrderDate(InstantFilter orderDate) {
        this.orderDate = orderDate;
    }

    public OrderStatusFilter getStatus() {
        return status;
    }

    public OrderStatusFilter status() {
        if (status == null) {
            status = new OrderStatusFilter();
        }
        return status;
    }

    public void setStatus(OrderStatusFilter status) {
        this.status = status;
    }

    public OrderItemStatusFilter getItemsStatus() {
        return itemsStatus;
    }

    public OrderItemStatusFilter itemsStatus() {
        if (itemsStatus == null) {
            itemsStatus = new OrderItemStatusFilter();
        }
        return itemsStatus;
    }

    public void setItemsStatus(OrderItemStatusFilter itemsStatus) {
        this.itemsStatus = itemsStatus;
    }

    public BigDecimalFilter getTotalAmount() {
        return totalAmount;
    }

    public BigDecimalFilter totalAmount() {
        if (totalAmount == null) {
            totalAmount = new BigDecimalFilter();
        }
        return totalAmount;
    }

    public void setTotalAmount(BigDecimalFilter totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BigDecimalFilter getDiscountAmount() {
        return discountAmount;
    }

    public BigDecimalFilter discountAmount() {
        if (discountAmount == null) {
            discountAmount = new BigDecimalFilter();
        }
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimalFilter discountAmount) {
        this.discountAmount = discountAmount;
    }

    public BigDecimalFilter getTaxAmount() {
        return taxAmount;
    }

    public BigDecimalFilter taxAmount() {
        if (taxAmount == null) {
            taxAmount = new BigDecimalFilter();
        }
        return taxAmount;
    }

    public void setTaxAmount(BigDecimalFilter taxAmount) {
        this.taxAmount = taxAmount;
    }

    public BigDecimalFilter getShippingAmount() {
        return shippingAmount;
    }

    public BigDecimalFilter shippingAmount() {
        if (shippingAmount == null) {
            shippingAmount = new BigDecimalFilter();
        }
        return shippingAmount;
    }

    public void setShippingAmount(BigDecimalFilter shippingAmount) {
        this.shippingAmount = shippingAmount;
    }

    public BigDecimalFilter getFinalAmount() {
        return finalAmount;
    }

    public BigDecimalFilter finalAmount() {
        if (finalAmount == null) {
            finalAmount = new BigDecimalFilter();
        }
        return finalAmount;
    }

    public void setFinalAmount(BigDecimalFilter finalAmount) {
        this.finalAmount = finalAmount;
    }

    public StringFilter getCurrency() {
        return currency;
    }

    public StringFilter currency() {
        if (currency == null) {
            currency = new StringFilter();
        }
        return currency;
    }

    public void setCurrency(StringFilter currency) {
        this.currency = currency;
    }

    public PaymentStatusFilter getPaymentStatus() {
        return paymentStatus;
    }

    public PaymentStatusFilter paymentStatus() {
        if (paymentStatus == null) {
            paymentStatus = new PaymentStatusFilter();
        }
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatusFilter paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public StringFilter getShippingMethod() {
        return shippingMethod;
    }

    public StringFilter shippingMethod() {
        if (shippingMethod == null) {
            shippingMethod = new StringFilter();
        }
        return shippingMethod;
    }

    public void setShippingMethod(StringFilter shippingMethod) {
        this.shippingMethod = shippingMethod;
    }

    public StringFilter getTrackingNumber() {
        return trackingNumber;
    }

    public StringFilter trackingNumber() {
        if (trackingNumber == null) {
            trackingNumber = new StringFilter();
        }
        return trackingNumber;
    }

    public void setTrackingNumber(StringFilter trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    public LocalDateFilter getEstimatedDelivery() {
        return estimatedDelivery;
    }

    public LocalDateFilter estimatedDelivery() {
        if (estimatedDelivery == null) {
            estimatedDelivery = new LocalDateFilter();
        }
        return estimatedDelivery;
    }

    public void setEstimatedDelivery(LocalDateFilter estimatedDelivery) {
        this.estimatedDelivery = estimatedDelivery;
    }

    public LocalDateFilter getActualDelivery() {
        return actualDelivery;
    }

    public LocalDateFilter actualDelivery() {
        if (actualDelivery == null) {
            actualDelivery = new LocalDateFilter();
        }
        return actualDelivery;
    }

    public void setActualDelivery(LocalDateFilter actualDelivery) {
        this.actualDelivery = actualDelivery;
    }

    public CustomerTypeFilter getCustomerType() {
        return customerType;
    }

    public CustomerTypeFilter customerType() {
        if (customerType == null) {
            customerType = new CustomerTypeFilter();
        }
        return customerType;
    }

    public void setCustomerType(CustomerTypeFilter customerType) {
        this.customerType = customerType;
    }

    public BooleanFilter getIsGift() {
        return isGift;
    }

    public BooleanFilter isGift() {
        if (isGift == null) {
            isGift = new BooleanFilter();
        }
        return isGift;
    }

    public void setIsGift(BooleanFilter isGift) {
        this.isGift = isGift;
    }

    public StringFilter getGiftMessage() {
        return giftMessage;
    }

    public StringFilter giftMessage() {
        if (giftMessage == null) {
            giftMessage = new StringFilter();
        }
        return giftMessage;
    }

    public void setGiftMessage(StringFilter giftMessage) {
        this.giftMessage = giftMessage;
    }

    public StringFilter getCouponCode() {
        return couponCode;
    }

    public StringFilter couponCode() {
        if (couponCode == null) {
            couponCode = new StringFilter();
        }
        return couponCode;
    }

    public void setCouponCode(StringFilter couponCode) {
        this.couponCode = couponCode;
    }

    public OrderSourceFilter getSource() {
        return source;
    }

    public OrderSourceFilter source() {
        if (source == null) {
            source = new OrderSourceFilter();
        }
        return source;
    }

    public void setSource(OrderSourceFilter source) {
        this.source = source;
    }

    public DeviceTypeFilter getDeviceType() {
        return deviceType;
    }

    public DeviceTypeFilter deviceType() {
        if (deviceType == null) {
            deviceType = new DeviceTypeFilter();
        }
        return deviceType;
    }

    public void setDeviceType(DeviceTypeFilter deviceType) {
        this.deviceType = deviceType;
    }

    public StringFilter getIpAddress() {
        return ipAddress;
    }

    public StringFilter ipAddress() {
        if (ipAddress == null) {
            ipAddress = new StringFilter();
        }
        return ipAddress;
    }

    public void setIpAddress(StringFilter ipAddress) {
        this.ipAddress = ipAddress;
    }

    public LongFilter getItemsId() {
        return itemsId;
    }

    public LongFilter itemsId() {
        if (itemsId == null) {
            itemsId = new LongFilter();
        }
        return itemsId;
    }

    public void setItemsId(LongFilter itemsId) {
        this.itemsId = itemsId;
    }

    public LongFilter getAddressesId() {
        return addressesId;
    }

    public LongFilter addressesId() {
        if (addressesId == null) {
            addressesId = new LongFilter();
        }
        return addressesId;
    }

    public void setAddressesId(LongFilter addressesId) {
        this.addressesId = addressesId;
    }

    public LongFilter getPaymentsId() {
        return paymentsId;
    }

    public LongFilter paymentsId() {
        if (paymentsId == null) {
            paymentsId = new LongFilter();
        }
        return paymentsId;
    }

    public void setPaymentsId(LongFilter paymentsId) {
        this.paymentsId = paymentsId;
    }

    public LongFilter getReturnOrdersId() {
        return returnOrdersId;
    }

    public LongFilter returnOrdersId() {
        if (returnOrdersId == null) {
            returnOrdersId = new LongFilter();
        }
        return returnOrdersId;
    }

    public void setReturnOrdersId(LongFilter returnOrdersId) {
        this.returnOrdersId = returnOrdersId;
    }

    public LongFilter getAdjustmentsId() {
        return adjustmentsId;
    }

    public LongFilter adjustmentsId() {
        if (adjustmentsId == null) {
            adjustmentsId = new LongFilter();
        }
        return adjustmentsId;
    }

    public void setAdjustmentsId(LongFilter adjustmentsId) {
        this.adjustmentsId = adjustmentsId;
    }

    public LongFilter getOrderHistoryId() {
        return orderHistoryId;
    }

    public LongFilter orderHistoryId() {
        if (orderHistoryId == null) {
            orderHistoryId = new LongFilter();
        }
        return orderHistoryId;
    }

    public void setOrderHistoryId(LongFilter orderHistoryId) {
        this.orderHistoryId = orderHistoryId;
    }

    public LongFilter getShipmentsId() {
        return shipmentsId;
    }

    public LongFilter shipmentsId() {
        if (shipmentsId == null) {
            shipmentsId = new LongFilter();
        }
        return shipmentsId;
    }

    public void setShipmentsId(LongFilter shipmentsId) {
        this.shipmentsId = shipmentsId;
    }

    public LongFilter getDeliveryAttemptsId() {
        return deliveryAttemptsId;
    }

    public LongFilter deliveryAttemptsId() {
        if (deliveryAttemptsId == null) {
            deliveryAttemptsId = new LongFilter();
        }
        return deliveryAttemptsId;
    }

    public void setDeliveryAttemptsId(LongFilter deliveryAttemptsId) {
        this.deliveryAttemptsId = deliveryAttemptsId;
    }

    public LongFilter getSupportTicketsId() {
        return supportTicketsId;
    }

    public LongFilter supportTicketsId() {
        if (supportTicketsId == null) {
            supportTicketsId = new LongFilter();
        }
        return supportTicketsId;
    }

    public void setSupportTicketsId(LongFilter supportTicketsId) {
        this.supportTicketsId = supportTicketsId;
    }

    public LongFilter getCustomerId() {
        return customerId;
    }

    public LongFilter customerId() {
        if (customerId == null) {
            customerId = new LongFilter();
        }
        return customerId;
    }

    public void setCustomerId(LongFilter customerId) {
        this.customerId = customerId;
    }

    public LongFilter getVendorId() {
        return vendorId;
    }

    public LongFilter vendorId() {
        if (vendorId == null) {
            vendorId = new LongFilter();
        }
        return vendorId;
    }

    public void setVendorId(LongFilter vendorId) {
        this.vendorId = vendorId;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final OrderCriteria that = (OrderCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(orderNumber, that.orderNumber) &&
            Objects.equals(orderDate, that.orderDate) &&
            Objects.equals(status, that.status) &&
            Objects.equals(itemsStatus, that.itemsStatus) &&
            Objects.equals(totalAmount, that.totalAmount) &&
            Objects.equals(discountAmount, that.discountAmount) &&
            Objects.equals(taxAmount, that.taxAmount) &&
            Objects.equals(shippingAmount, that.shippingAmount) &&
            Objects.equals(finalAmount, that.finalAmount) &&
            Objects.equals(currency, that.currency) &&
            Objects.equals(paymentStatus, that.paymentStatus) &&
            Objects.equals(shippingMethod, that.shippingMethod) &&
            Objects.equals(trackingNumber, that.trackingNumber) &&
            Objects.equals(estimatedDelivery, that.estimatedDelivery) &&
            Objects.equals(actualDelivery, that.actualDelivery) &&
            Objects.equals(customerType, that.customerType) &&
            Objects.equals(isGift, that.isGift) &&
            Objects.equals(giftMessage, that.giftMessage) &&
            Objects.equals(couponCode, that.couponCode) &&
            Objects.equals(source, that.source) &&
            Objects.equals(deviceType, that.deviceType) &&
            Objects.equals(ipAddress, that.ipAddress) &&
            Objects.equals(itemsId, that.itemsId) &&
            Objects.equals(addressesId, that.addressesId) &&
            Objects.equals(paymentsId, that.paymentsId) &&
            Objects.equals(returnOrdersId, that.returnOrdersId) &&
            Objects.equals(adjustmentsId, that.adjustmentsId) &&
            Objects.equals(orderHistoryId, that.orderHistoryId) &&
            Objects.equals(shipmentsId, that.shipmentsId) &&
            Objects.equals(deliveryAttemptsId, that.deliveryAttemptsId) &&
            Objects.equals(supportTicketsId, that.supportTicketsId) &&
            Objects.equals(customerId, that.customerId) &&
            Objects.equals(vendorId, that.vendorId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            orderNumber,
            orderDate,
            status,
            itemsStatus,
            totalAmount,
            discountAmount,
            taxAmount,
            shippingAmount,
            finalAmount,
            currency,
            paymentStatus,
            shippingMethod,
            trackingNumber,
            estimatedDelivery,
            actualDelivery,
            customerType,
            isGift,
            giftMessage,
            couponCode,
            source,
            deviceType,
            ipAddress,
            itemsId,
            addressesId,
            paymentsId,
            returnOrdersId,
            adjustmentsId,
            orderHistoryId,
            shipmentsId,
            deliveryAttemptsId,
            supportTicketsId,
            customerId,
            vendorId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "OrderCriteria{" +
            (id != null ? "id=" + id + ", " : "") +
            (orderNumber != null ? "orderNumber=" + orderNumber + ", " : "") +
            (orderDate != null ? "orderDate=" + orderDate + ", " : "") +
            (status != null ? "status=" + status + ", " : "") +
            (totalAmount != null ? "totalAmount=" + totalAmount + ", " : "") +
            (discountAmount != null ? "discountAmount=" + discountAmount + ", " : "") +
            (taxAmount != null ? "taxAmount=" + taxAmount + ", " : "") +
            (shippingAmount != null ? "shippingAmount=" + shippingAmount + ", " : "") +
            (finalAmount != null ? "finalAmount=" + finalAmount + ", " : "") +
            (currency != null ? "currency=" + currency + ", " : "") +
            (paymentStatus != null ? "paymentStatus=" + paymentStatus + ", " : "") +
            (shippingMethod != null ? "shippingMethod=" + shippingMethod + ", " : "") +
            (trackingNumber != null ? "trackingNumber=" + trackingNumber + ", " : "") +
            (estimatedDelivery != null ? "estimatedDelivery=" + estimatedDelivery + ", " : "") +
            (actualDelivery != null ? "actualDelivery=" + actualDelivery + ", " : "") +
            (customerType != null ? "customerType=" + customerType + ", " : "") +
            (isGift != null ? "isGift=" + isGift + ", " : "") +
            (giftMessage != null ? "giftMessage=" + giftMessage + ", " : "") +
            (couponCode != null ? "couponCode=" + couponCode + ", " : "") +
            (source != null ? "source=" + source + ", " : "") +
            (deviceType != null ? "deviceType=" + deviceType + ", " : "") +
            (ipAddress != null ? "ipAddress=" + ipAddress + ", " : "") +
            (itemsId != null ? "itemsId=" + itemsId + ", " : "") +
            (addressesId != null ? "addressesId=" + addressesId + ", " : "") +
            (paymentsId != null ? "paymentsId=" + paymentsId + ", " : "") +
            (returnOrdersId != null ? "returnOrdersId=" + returnOrdersId + ", " : "") +
            (adjustmentsId != null ? "adjustmentsId=" + adjustmentsId + ", " : "") +
            (orderHistoryId != null ? "orderHistoryId=" + orderHistoryId + ", " : "") +
            (shipmentsId != null ? "shipmentsId=" + shipmentsId + ", " : "") +
            (deliveryAttemptsId != null ? "deliveryAttemptsId=" + deliveryAttemptsId + ", " : "") +
            (supportTicketsId != null ? "supportTicketsId=" + supportTicketsId + ", " : "") +
            (customerId != null ? "customerId=" + customerId + ", " : "") +
            (vendorId != null ? "vendorId=" + vendorId + ", " : "") +
            (distinct != null ? "distinct=" + distinct + ", " : "") +
            "}";
    }
}
