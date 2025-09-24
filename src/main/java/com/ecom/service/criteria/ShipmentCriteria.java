package com.ecom.service.criteria;

import com.ecom.domain.enumeration.ShipmentStatus;
import java.io.Serializable;
import java.util.Objects;
import org.springdoc.api.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.ecom.domain.Shipment} entity. This class is used
 * in {@link com.ecom.web.rest.ShipmentResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /shipments?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ShipmentCriteria implements Serializable, Criteria {

    /**
     * Class for filtering ShipmentStatus
     */
    public static class ShipmentStatusFilter extends Filter<ShipmentStatus> {

        public ShipmentStatusFilter() {}

        public ShipmentStatusFilter(ShipmentStatusFilter filter) {
            super(filter);
        }

        @Override
        public ShipmentStatusFilter copy() {
            return new ShipmentStatusFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter trackingNumber;

    private StringFilter carrier;

    private StringFilter carrierService;

    private ShipmentStatusFilter status;

    private InstantFilter shippedDate;

    private LocalDateFilter estimatedDeliveryDate;

    private LocalDateFilter actualDeliveryDate;

    private DoubleFilter weight;

    private StringFilter dimensions;

    private IntegerFilter packageCount;

    private BigDecimalFilter shippingCost;

    private BigDecimalFilter insuranceValue;

    private BigDecimalFilter codAmount;

    private StringFilter deliveryInstructions;

    private StringFilter pickupLocation;

    private StringFilter deliveryLocation;

    private StringFilter deliveredTo;

    private StringFilter deliverySignature;

    private StringFilter failureReason;

    private BooleanFilter returnToSender;

    private InstantFilter createdAt;

    private InstantFilter updatedAt;

    private LongFilter trackingUpdatesId;

    private LongFilter deliveryAttemptsId;

    private LongFilter shippingMethodId;

    private LongFilter orderItemId;

    private IntegerFilter quantity;

    private IntegerFilter shippedQuantity;

    private Boolean distinct;

    public ShipmentCriteria() {}

    public ShipmentCriteria(ShipmentCriteria other) {
        this.id = other.id == null ? null : other.id.copy();
        this.trackingNumber = other.trackingNumber == null ? null : other.trackingNumber.copy();
        this.carrier = other.carrier == null ? null : other.carrier.copy();
        this.carrierService = other.carrierService == null ? null : other.carrierService.copy();
        this.status = other.status == null ? null : other.status.copy();
        this.shippedDate = other.shippedDate == null ? null : other.shippedDate.copy();
        this.estimatedDeliveryDate = other.estimatedDeliveryDate == null ? null : other.estimatedDeliveryDate.copy();
        this.actualDeliveryDate = other.actualDeliveryDate == null ? null : other.actualDeliveryDate.copy();
        this.weight = other.weight == null ? null : other.weight.copy();
        this.dimensions = other.dimensions == null ? null : other.dimensions.copy();
        this.packageCount = other.packageCount == null ? null : other.packageCount.copy();
        this.shippingCost = other.shippingCost == null ? null : other.shippingCost.copy();
        this.insuranceValue = other.insuranceValue == null ? null : other.insuranceValue.copy();
        this.codAmount = other.codAmount == null ? null : other.codAmount.copy();
        this.deliveryInstructions = other.deliveryInstructions == null ? null : other.deliveryInstructions.copy();
        this.pickupLocation = other.pickupLocation == null ? null : other.pickupLocation.copy();
        this.deliveryLocation = other.deliveryLocation == null ? null : other.deliveryLocation.copy();
        this.deliveredTo = other.deliveredTo == null ? null : other.deliveredTo.copy();
        this.deliverySignature = other.deliverySignature == null ? null : other.deliverySignature.copy();
        this.failureReason = other.failureReason == null ? null : other.failureReason.copy();
        this.returnToSender = other.returnToSender == null ? null : other.returnToSender.copy();
        this.createdAt = other.createdAt == null ? null : other.createdAt.copy();
        this.updatedAt = other.updatedAt == null ? null : other.updatedAt.copy();
        this.trackingUpdatesId = other.trackingUpdatesId == null ? null : other.trackingUpdatesId.copy();
        this.deliveryAttemptsId = other.deliveryAttemptsId == null ? null : other.deliveryAttemptsId.copy();
        this.shippingMethodId = other.shippingMethodId == null ? null : other.shippingMethodId.copy();
        this.orderItemId = other.orderItemId == null ? null : other.orderItemId.copy();
        this.quantity = other.quantity == null ? null : other.quantity.copy();
        this.shippedQuantity = other.shippedQuantity == null ? null : other.shippedQuantity.copy();
        this.distinct = other.distinct;
    }

    @Override
    public ShipmentCriteria copy() {
        return new ShipmentCriteria(this);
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

    public StringFilter getCarrier() {
        return carrier;
    }

    public StringFilter carrier() {
        if (carrier == null) {
            carrier = new StringFilter();
        }
        return carrier;
    }

    public void setCarrier(StringFilter carrier) {
        this.carrier = carrier;
    }

    public StringFilter getCarrierService() {
        return carrierService;
    }

    public StringFilter carrierService() {
        if (carrierService == null) {
            carrierService = new StringFilter();
        }
        return carrierService;
    }

    public void setCarrierService(StringFilter carrierService) {
        this.carrierService = carrierService;
    }

    public ShipmentStatusFilter getStatus() {
        return status;
    }

    public ShipmentStatusFilter status() {
        if (status == null) {
            status = new ShipmentStatusFilter();
        }
        return status;
    }

    public void setStatus(ShipmentStatusFilter status) {
        this.status = status;
    }

    public InstantFilter getShippedDate() {
        return shippedDate;
    }

    public InstantFilter shippedDate() {
        if (shippedDate == null) {
            shippedDate = new InstantFilter();
        }
        return shippedDate;
    }

    public void setShippedDate(InstantFilter shippedDate) {
        this.shippedDate = shippedDate;
    }

    public LocalDateFilter getEstimatedDeliveryDate() {
        return estimatedDeliveryDate;
    }

    public LocalDateFilter estimatedDeliveryDate() {
        if (estimatedDeliveryDate == null) {
            estimatedDeliveryDate = new LocalDateFilter();
        }
        return estimatedDeliveryDate;
    }

    public void setEstimatedDeliveryDate(LocalDateFilter estimatedDeliveryDate) {
        this.estimatedDeliveryDate = estimatedDeliveryDate;
    }

    public LocalDateFilter getActualDeliveryDate() {
        return actualDeliveryDate;
    }

    public LocalDateFilter actualDeliveryDate() {
        if (actualDeliveryDate == null) {
            actualDeliveryDate = new LocalDateFilter();
        }
        return actualDeliveryDate;
    }

    public void setActualDeliveryDate(LocalDateFilter actualDeliveryDate) {
        this.actualDeliveryDate = actualDeliveryDate;
    }

    public DoubleFilter getWeight() {
        return weight;
    }

    public DoubleFilter weight() {
        if (weight == null) {
            weight = new DoubleFilter();
        }
        return weight;
    }

    public void setWeight(DoubleFilter weight) {
        this.weight = weight;
    }

    public StringFilter getDimensions() {
        return dimensions;
    }

    public StringFilter dimensions() {
        if (dimensions == null) {
            dimensions = new StringFilter();
        }
        return dimensions;
    }

    public void setDimensions(StringFilter dimensions) {
        this.dimensions = dimensions;
    }

    public IntegerFilter getPackageCount() {
        return packageCount;
    }

    public IntegerFilter packageCount() {
        if (packageCount == null) {
            packageCount = new IntegerFilter();
        }
        return packageCount;
    }

    public void setPackageCount(IntegerFilter packageCount) {
        this.packageCount = packageCount;
    }

    public BigDecimalFilter getShippingCost() {
        return shippingCost;
    }

    public BigDecimalFilter shippingCost() {
        if (shippingCost == null) {
            shippingCost = new BigDecimalFilter();
        }
        return shippingCost;
    }

    public void setShippingCost(BigDecimalFilter shippingCost) {
        this.shippingCost = shippingCost;
    }

    public BigDecimalFilter getInsuranceValue() {
        return insuranceValue;
    }

    public BigDecimalFilter insuranceValue() {
        if (insuranceValue == null) {
            insuranceValue = new BigDecimalFilter();
        }
        return insuranceValue;
    }

    public void setInsuranceValue(BigDecimalFilter insuranceValue) {
        this.insuranceValue = insuranceValue;
    }

    public BigDecimalFilter getCodAmount() {
        return codAmount;
    }

    public BigDecimalFilter codAmount() {
        if (codAmount == null) {
            codAmount = new BigDecimalFilter();
        }
        return codAmount;
    }

    public void setCodAmount(BigDecimalFilter codAmount) {
        this.codAmount = codAmount;
    }

    public StringFilter getDeliveryInstructions() {
        return deliveryInstructions;
    }

    public StringFilter deliveryInstructions() {
        if (deliveryInstructions == null) {
            deliveryInstructions = new StringFilter();
        }
        return deliveryInstructions;
    }

    public void setDeliveryInstructions(StringFilter deliveryInstructions) {
        this.deliveryInstructions = deliveryInstructions;
    }

    public StringFilter getPickupLocation() {
        return pickupLocation;
    }

    public StringFilter pickupLocation() {
        if (pickupLocation == null) {
            pickupLocation = new StringFilter();
        }
        return pickupLocation;
    }

    public void setPickupLocation(StringFilter pickupLocation) {
        this.pickupLocation = pickupLocation;
    }

    public StringFilter getDeliveryLocation() {
        return deliveryLocation;
    }

    public StringFilter deliveryLocation() {
        if (deliveryLocation == null) {
            deliveryLocation = new StringFilter();
        }
        return deliveryLocation;
    }

    public void setDeliveryLocation(StringFilter deliveryLocation) {
        this.deliveryLocation = deliveryLocation;
    }

    public StringFilter getDeliveredTo() {
        return deliveredTo;
    }

    public StringFilter deliveredTo() {
        if (deliveredTo == null) {
            deliveredTo = new StringFilter();
        }
        return deliveredTo;
    }

    public void setDeliveredTo(StringFilter deliveredTo) {
        this.deliveredTo = deliveredTo;
    }

    public StringFilter getDeliverySignature() {
        return deliverySignature;
    }

    public StringFilter deliverySignature() {
        if (deliverySignature == null) {
            deliverySignature = new StringFilter();
        }
        return deliverySignature;
    }

    public void setDeliverySignature(StringFilter deliverySignature) {
        this.deliverySignature = deliverySignature;
    }

    public StringFilter getFailureReason() {
        return failureReason;
    }

    public StringFilter failureReason() {
        if (failureReason == null) {
            failureReason = new StringFilter();
        }
        return failureReason;
    }

    public void setFailureReason(StringFilter failureReason) {
        this.failureReason = failureReason;
    }

    public BooleanFilter getReturnToSender() {
        return returnToSender;
    }

    public BooleanFilter returnToSender() {
        if (returnToSender == null) {
            returnToSender = new BooleanFilter();
        }
        return returnToSender;
    }

    public void setReturnToSender(BooleanFilter returnToSender) {
        this.returnToSender = returnToSender;
    }

    public InstantFilter getCreatedAt() {
        return createdAt;
    }

    public InstantFilter createdAt() {
        if (createdAt == null) {
            createdAt = new InstantFilter();
        }
        return createdAt;
    }

    public void setCreatedAt(InstantFilter createdAt) {
        this.createdAt = createdAt;
    }

    public InstantFilter getUpdatedAt() {
        return updatedAt;
    }

    public InstantFilter updatedAt() {
        if (updatedAt == null) {
            updatedAt = new InstantFilter();
        }
        return updatedAt;
    }

    public void setUpdatedAt(InstantFilter updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LongFilter getTrackingUpdatesId() {
        return trackingUpdatesId;
    }

    public LongFilter trackingUpdatesId() {
        if (trackingUpdatesId == null) {
            trackingUpdatesId = new LongFilter();
        }
        return trackingUpdatesId;
    }

    public void setTrackingUpdatesId(LongFilter trackingUpdatesId) {
        this.trackingUpdatesId = trackingUpdatesId;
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

    public LongFilter getShippingMethodId() {
        return shippingMethodId;
    }

    public LongFilter shippingMethodId() {
        if (shippingMethodId == null) {
            shippingMethodId = new LongFilter();
        }
        return shippingMethodId;
    }

    public void setShippingMethodId(LongFilter shippingMethodId) {
        this.shippingMethodId = shippingMethodId;
    }

    public LongFilter getOrderItemId() {
        return orderItemId;
    }

    public LongFilter orderItemId() {
        if (orderItemId == null) {
            orderItemId = new LongFilter();
        }
        return orderItemId;
    }

    public void setOrderItemId(LongFilter orderItemId) {
        this.orderItemId = orderItemId;
    }

    public IntegerFilter getQuantity() {
        return quantity;
    }

    public IntegerFilter quantity() {
        if (quantity == null) {
            quantity = new IntegerFilter();
        }
        return quantity;
    }

    public void setQuantity(IntegerFilter quantity) {
        this.quantity = quantity;
    }

    public IntegerFilter getShippedQuantity() {
        return shippedQuantity;
    }

    public IntegerFilter shippedQuantity() {
        if (shippedQuantity == null) {
            shippedQuantity = new IntegerFilter();
        }
        return shippedQuantity;
    }

    public void setShippedQuantity(IntegerFilter shippedQuantity) {
        this.shippedQuantity = shippedQuantity;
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
        final ShipmentCriteria that = (ShipmentCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(trackingNumber, that.trackingNumber) &&
            Objects.equals(carrier, that.carrier) &&
            Objects.equals(carrierService, that.carrierService) &&
            Objects.equals(status, that.status) &&
            Objects.equals(shippedDate, that.shippedDate) &&
            Objects.equals(estimatedDeliveryDate, that.estimatedDeliveryDate) &&
            Objects.equals(actualDeliveryDate, that.actualDeliveryDate) &&
            Objects.equals(weight, that.weight) &&
            Objects.equals(dimensions, that.dimensions) &&
            Objects.equals(packageCount, that.packageCount) &&
            Objects.equals(shippingCost, that.shippingCost) &&
            Objects.equals(insuranceValue, that.insuranceValue) &&
            Objects.equals(codAmount, that.codAmount) &&
            Objects.equals(deliveryInstructions, that.deliveryInstructions) &&
            Objects.equals(pickupLocation, that.pickupLocation) &&
            Objects.equals(deliveryLocation, that.deliveryLocation) &&
            Objects.equals(deliveredTo, that.deliveredTo) &&
            Objects.equals(deliverySignature, that.deliverySignature) &&
            Objects.equals(failureReason, that.failureReason) &&
            Objects.equals(returnToSender, that.returnToSender) &&
            Objects.equals(createdAt, that.createdAt) &&
            Objects.equals(updatedAt, that.updatedAt) &&
            Objects.equals(trackingUpdatesId, that.trackingUpdatesId) &&
            Objects.equals(deliveryAttemptsId, that.deliveryAttemptsId) &&
            Objects.equals(shippingMethodId, that.shippingMethodId) &&
            Objects.equals(orderItemId, that.orderItemId) &&
            Objects.equals(quantity, that.quantity) &&
            Objects.equals(shippedQuantity, that.shippedQuantity) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            trackingNumber,
            carrier,
            carrierService,
            status,
            shippedDate,
            estimatedDeliveryDate,
            actualDeliveryDate,
            weight,
            dimensions,
            packageCount,
            shippingCost,
            insuranceValue,
            codAmount,
            deliveryInstructions,
            pickupLocation,
            deliveryLocation,
            deliveredTo,
            deliverySignature,
            failureReason,
            returnToSender,
            createdAt,
            updatedAt,
            trackingUpdatesId,
            deliveryAttemptsId,
            shippingMethodId,
            orderItemId,
            quantity,
            shippedQuantity,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ShipmentCriteria{" +
            (id != null ? "id=" + id + ", " : "") +
            (trackingNumber != null ? "trackingNumber=" + trackingNumber + ", " : "") +
            (carrier != null ? "carrier=" + carrier + ", " : "") +
            (carrierService != null ? "carrierService=" + carrierService + ", " : "") +
            (status != null ? "status=" + status + ", " : "") +
            (shippedDate != null ? "shippedDate=" + shippedDate + ", " : "") +
            (estimatedDeliveryDate != null ? "estimatedDeliveryDate=" + estimatedDeliveryDate + ", " : "") +
            (actualDeliveryDate != null ? "actualDeliveryDate=" + actualDeliveryDate + ", " : "") +
            (weight != null ? "weight=" + weight + ", " : "") +
            (dimensions != null ? "dimensions=" + dimensions + ", " : "") +
            (packageCount != null ? "packageCount=" + packageCount + ", " : "") +
            (shippingCost != null ? "shippingCost=" + shippingCost + ", " : "") +
            (insuranceValue != null ? "insuranceValue=" + insuranceValue + ", " : "") +
            (codAmount != null ? "codAmount=" + codAmount + ", " : "") +
            (deliveryInstructions != null ? "deliveryInstructions=" + deliveryInstructions + ", " : "") +
            (pickupLocation != null ? "pickupLocation=" + pickupLocation + ", " : "") +
            (deliveryLocation != null ? "deliveryLocation=" + deliveryLocation + ", " : "") +
            (deliveredTo != null ? "deliveredTo=" + deliveredTo + ", " : "") +
            (deliverySignature != null ? "deliverySignature=" + deliverySignature + ", " : "") +
            (failureReason != null ? "failureReason=" + failureReason + ", " : "") +
            (returnToSender != null ? "returnToSender=" + returnToSender + ", " : "") +
            (createdAt != null ? "createdAt=" + createdAt + ", " : "") +
            (updatedAt != null ? "updatedAt=" + updatedAt + ", " : "") +
            (trackingUpdatesId != null ? "trackingUpdatesId=" + trackingUpdatesId + ", " : "") +
            (deliveryAttemptsId != null ? "deliveryAttemptsId=" + deliveryAttemptsId + ", " : "") +
            (shippingMethodId != null ? "shippingMethodId=" + shippingMethodId + ", " : "") +
            (orderItemId != null ? "orderItemId=" + orderItemId + ", " : "") +
            (quantity != null ? "quantity=" + quantity + ", " : "") +
            (shippedQuantity != null ? "shippedQuantity=" + shippedQuantity + ", " : "") +
            (distinct != null ? "distinct=" + distinct + ", " : "") +
            "}";
    }
}
