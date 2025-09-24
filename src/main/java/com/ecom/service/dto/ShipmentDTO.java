package com.ecom.service.dto;

import com.ecom.domain.enumeration.ShipmentStatus;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import javax.persistence.Lob;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.Shipment} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ShipmentDTO implements Serializable {

    private Long id;

    @Size(max = 100)
    private String trackingNumber;

    @Size(max = 100)
    private String carrier;

    @Size(max = 100)
    private String carrierService;

    @NotNull
    private ShipmentStatus status;

    private Instant shippedDate;

    private LocalDate estimatedDeliveryDate;

    private LocalDate actualDeliveryDate;

    @DecimalMin(value = "0")
    private Double weight;

    @Size(max = 100)
    private String dimensions;

    @Min(value = 1)
    private Integer packageCount;

    @DecimalMin(value = "0")
    private BigDecimal shippingCost;

    @DecimalMin(value = "0")
    private BigDecimal insuranceValue;

    @DecimalMin(value = "0")
    private BigDecimal codAmount;

    @Size(max = 500)
    private String deliveryInstructions;

    @Size(max = 500)
    private String pickupLocation;

    @Size(max = 500)
    private String deliveryLocation;

    @Size(max = 200)
    private String deliveredTo;

    private String deliverySignature;

    @Size(max = 500)
    private String failureReason;

    private Boolean returnToSender;

    @Lob
    private String notes;

    private Instant createdAt;

    private Instant updatedAt;

    private ShippingMethodDTO shippingMethod;

    private OrderItemDTO orderItem;

    @NotNull
    @Min(value = 1)
    private Integer quantity;

    @Min(value = 0)
    private Integer shippedQuantity;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    public String getCarrier() {
        return carrier;
    }

    public void setCarrier(String carrier) {
        this.carrier = carrier;
    }

    public String getCarrierService() {
        return carrierService;
    }

    public void setCarrierService(String carrierService) {
        this.carrierService = carrierService;
    }

    public ShipmentStatus getStatus() {
        return status;
    }

    public void setStatus(ShipmentStatus status) {
        this.status = status;
    }

    public Instant getShippedDate() {
        return shippedDate;
    }

    public void setShippedDate(Instant shippedDate) {
        this.shippedDate = shippedDate;
    }

    public LocalDate getEstimatedDeliveryDate() {
        return estimatedDeliveryDate;
    }

    public void setEstimatedDeliveryDate(LocalDate estimatedDeliveryDate) {
        this.estimatedDeliveryDate = estimatedDeliveryDate;
    }

    public LocalDate getActualDeliveryDate() {
        return actualDeliveryDate;
    }

    public void setActualDeliveryDate(LocalDate actualDeliveryDate) {
        this.actualDeliveryDate = actualDeliveryDate;
    }

    public Double getWeight() {
        return weight;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }

    public String getDimensions() {
        return dimensions;
    }

    public void setDimensions(String dimensions) {
        this.dimensions = dimensions;
    }

    public Integer getPackageCount() {
        return packageCount;
    }

    public void setPackageCount(Integer packageCount) {
        this.packageCount = packageCount;
    }

    public BigDecimal getShippingCost() {
        return shippingCost;
    }

    public void setShippingCost(BigDecimal shippingCost) {
        this.shippingCost = shippingCost;
    }

    public BigDecimal getInsuranceValue() {
        return insuranceValue;
    }

    public void setInsuranceValue(BigDecimal insuranceValue) {
        this.insuranceValue = insuranceValue;
    }

    public BigDecimal getCodAmount() {
        return codAmount;
    }

    public void setCodAmount(BigDecimal codAmount) {
        this.codAmount = codAmount;
    }

    public String getDeliveryInstructions() {
        return deliveryInstructions;
    }

    public void setDeliveryInstructions(String deliveryInstructions) {
        this.deliveryInstructions = deliveryInstructions;
    }

    public String getPickupLocation() {
        return pickupLocation;
    }

    public void setPickupLocation(String pickupLocation) {
        this.pickupLocation = pickupLocation;
    }

    public String getDeliveryLocation() {
        return deliveryLocation;
    }

    public void setDeliveryLocation(String deliveryLocation) {
        this.deliveryLocation = deliveryLocation;
    }

    public String getDeliveredTo() {
        return deliveredTo;
    }

    public void setDeliveredTo(String deliveredTo) {
        this.deliveredTo = deliveredTo;
    }

    public String getDeliverySignature() {
        return deliverySignature;
    }

    public void setDeliverySignature(String deliverySignature) {
        this.deliverySignature = deliverySignature;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    public Boolean getReturnToSender() {
        return returnToSender;
    }

    public void setReturnToSender(Boolean returnToSender) {
        this.returnToSender = returnToSender;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public ShippingMethodDTO getShippingMethod() {
        return shippingMethod;
    }

    public void setShippingMethod(ShippingMethodDTO shippingMethod) {
        this.shippingMethod = shippingMethod;
    }

    public OrderItemDTO getOrderItem() {
        return orderItem;
    }

    public void setOrderItem(OrderItemDTO orderItem) {
        this.orderItem = orderItem;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getShippedQuantity() {
        return shippedQuantity;
    }

    public void setShippedQuantity(Integer shippedQuantity) {
        this.shippedQuantity = shippedQuantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ShipmentDTO)) {
            return false;
        }

        ShipmentDTO shipmentDTO = (ShipmentDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, shipmentDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ShipmentDTO{" +
            "id=" + getId() +
            ", trackingNumber='" + getTrackingNumber() + "'" +
            ", carrier='" + getCarrier() + "'" +
            ", carrierService='" + getCarrierService() + "'" +
            ", status='" + getStatus() + "'" +
            ", shippedDate='" + getShippedDate() + "'" +
            ", estimatedDeliveryDate='" + getEstimatedDeliveryDate() + "'" +
            ", actualDeliveryDate='" + getActualDeliveryDate() + "'" +
            ", weight=" + getWeight() +
            ", dimensions='" + getDimensions() + "'" +
            ", packageCount=" + getPackageCount() +
            ", shippingCost=" + getShippingCost() +
            ", insuranceValue=" + getInsuranceValue() +
            ", codAmount=" + getCodAmount() +
            ", deliveryInstructions='" + getDeliveryInstructions() + "'" +
            ", pickupLocation='" + getPickupLocation() + "'" +
            ", deliveryLocation='" + getDeliveryLocation() + "'" +
            ", deliveredTo='" + getDeliveredTo() + "'" +
            ", deliverySignature='" + getDeliverySignature() + "'" +
            ", failureReason='" + getFailureReason() + "'" +
            ", returnToSender='" + getReturnToSender() + "'" +
            ", notes='" + getNotes() + "'" +
            ", createdAt='" + getCreatedAt() + "'" +
            ", updatedAt='" + getUpdatedAt() + "'" +
            ", shippingMethod=" + getShippingMethod() +
            ", orderItem=" + getOrderItem() +
            ", quantity=" + getQuantity() +
            ", shippedQuantity=" + getShippedQuantity() +
            "}";
    }
}
