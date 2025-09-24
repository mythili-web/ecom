package com.ecom.domain;

import com.ecom.domain.enumeration.ShipmentStatus;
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
 * A Shipment.
 */
@Entity
@Table(name = "shipment")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "shipment")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Shipment implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @Size(max = 100)
    @Column(name = "tracking_number", length = 100, unique = true)
    private String trackingNumber;

    @Size(max = 100)
    @Column(name = "carrier", length = 100)
    private String carrier;

    @Size(max = 100)
    @Column(name = "carrier_service", length = 100)
    private String carrierService;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ShipmentStatus status;

    @Column(name = "shipped_date")
    private Instant shippedDate;

    @Column(name = "estimated_delivery_date")
    private LocalDate estimatedDeliveryDate;

    @Column(name = "actual_delivery_date")
    private LocalDate actualDeliveryDate;

    @DecimalMin(value = "0")
    @Column(name = "weight")
    private Double weight;

    @Size(max = 100)
    @Column(name = "dimensions", length = 100)
    private String dimensions;

    @Min(value = 1)
    @Column(name = "package_count")
    private Integer packageCount;

    @DecimalMin(value = "0")
    @Column(name = "shipping_cost", precision = 21, scale = 2)
    private BigDecimal shippingCost;

    @DecimalMin(value = "0")
    @Column(name = "insurance_value", precision = 21, scale = 2)
    private BigDecimal insuranceValue;

    @DecimalMin(value = "0")
    @Column(name = "cod_amount", precision = 21, scale = 2)
    private BigDecimal codAmount;

    @Size(max = 500)
    @Column(name = "delivery_instructions", length = 500)
    private String deliveryInstructions;

    @Size(max = 500)
    @Column(name = "pickup_location", length = 500)
    private String pickupLocation;

    @Size(max = 500)
    @Column(name = "delivery_location", length = 500)
    private String deliveryLocation;

    @Size(max = 200)
    @Column(name = "delivered_to", length = 200)
    private String deliveredTo;

    @Column(name = "delivery_signature")
    private String deliverySignature;

    @Size(max = 500)
    @Column(name = "failure_reason", length = 500)
    private String failureReason;

    @Column(name = "return_to_sender")
    private Boolean returnToSender;

    @Lob
    @Type(type = "org.hibernate.type.TextType")
    @Column(name = "notes")
    private String notes;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @OneToMany(mappedBy = "shipment")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "city", "state", "country", "shipment" }, allowSetters = true)
    private Set<ShipmentTracking> trackingUpdates = new HashSet<>();

    @OneToMany(mappedBy = "shipment")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "deliveryAgent", "pincode", "createdBy", "modifiedBy", "order", "shipment" }, allowSetters = true)
    private Set<DeliveryAttempt> deliveryAttempts = new HashSet<>();

    @ManyToOne
    @JsonIgnoreProperties(value = { "rates", "country" }, allowSetters = true)
    private ShippingMethod shippingMethod;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "order", "product", "shipments" }, allowSetters = true)
    private OrderItem orderItem;

    @NotNull
    @Min(value = 1)
    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Min(value = 0)
    @Column(name = "shipped_quantity")
    private Integer shippedQuantity;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Shipment id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTrackingNumber() {
        return this.trackingNumber;
    }

    public Shipment trackingNumber(String trackingNumber) {
        this.setTrackingNumber(trackingNumber);
        return this;
    }

    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    public String getCarrier() {
        return this.carrier;
    }

    public Shipment carrier(String carrier) {
        this.setCarrier(carrier);
        return this;
    }

    public void setCarrier(String carrier) {
        this.carrier = carrier;
    }

    public String getCarrierService() {
        return this.carrierService;
    }

    public Shipment carrierService(String carrierService) {
        this.setCarrierService(carrierService);
        return this;
    }

    public void setCarrierService(String carrierService) {
        this.carrierService = carrierService;
    }

    public ShipmentStatus getStatus() {
        return this.status;
    }

    public Shipment status(ShipmentStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(ShipmentStatus status) {
        this.status = status;
    }

    public Instant getShippedDate() {
        return this.shippedDate;
    }

    public Shipment shippedDate(Instant shippedDate) {
        this.setShippedDate(shippedDate);
        return this;
    }

    public void setShippedDate(Instant shippedDate) {
        this.shippedDate = shippedDate;
    }

    public LocalDate getEstimatedDeliveryDate() {
        return this.estimatedDeliveryDate;
    }

    public Shipment estimatedDeliveryDate(LocalDate estimatedDeliveryDate) {
        this.setEstimatedDeliveryDate(estimatedDeliveryDate);
        return this;
    }

    public void setEstimatedDeliveryDate(LocalDate estimatedDeliveryDate) {
        this.estimatedDeliveryDate = estimatedDeliveryDate;
    }

    public LocalDate getActualDeliveryDate() {
        return this.actualDeliveryDate;
    }

    public Shipment actualDeliveryDate(LocalDate actualDeliveryDate) {
        this.setActualDeliveryDate(actualDeliveryDate);
        return this;
    }

    public void setActualDeliveryDate(LocalDate actualDeliveryDate) {
        this.actualDeliveryDate = actualDeliveryDate;
    }

    public Double getWeight() {
        return this.weight;
    }

    public Shipment weight(Double weight) {
        this.setWeight(weight);
        return this;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }

    public String getDimensions() {
        return this.dimensions;
    }

    public Shipment dimensions(String dimensions) {
        this.setDimensions(dimensions);
        return this;
    }

    public void setDimensions(String dimensions) {
        this.dimensions = dimensions;
    }

    public Integer getPackageCount() {
        return this.packageCount;
    }

    public Shipment packageCount(Integer packageCount) {
        this.setPackageCount(packageCount);
        return this;
    }

    public void setPackageCount(Integer packageCount) {
        this.packageCount = packageCount;
    }

    public BigDecimal getShippingCost() {
        return this.shippingCost;
    }

    public Shipment shippingCost(BigDecimal shippingCost) {
        this.setShippingCost(shippingCost);
        return this;
    }

    public void setShippingCost(BigDecimal shippingCost) {
        this.shippingCost = shippingCost;
    }

    public BigDecimal getInsuranceValue() {
        return this.insuranceValue;
    }

    public Shipment insuranceValue(BigDecimal insuranceValue) {
        this.setInsuranceValue(insuranceValue);
        return this;
    }

    public void setInsuranceValue(BigDecimal insuranceValue) {
        this.insuranceValue = insuranceValue;
    }

    public BigDecimal getCodAmount() {
        return this.codAmount;
    }

    public Shipment codAmount(BigDecimal codAmount) {
        this.setCodAmount(codAmount);
        return this;
    }

    public void setCodAmount(BigDecimal codAmount) {
        this.codAmount = codAmount;
    }

    public String getDeliveryInstructions() {
        return this.deliveryInstructions;
    }

    public Shipment deliveryInstructions(String deliveryInstructions) {
        this.setDeliveryInstructions(deliveryInstructions);
        return this;
    }

    public void setDeliveryInstructions(String deliveryInstructions) {
        this.deliveryInstructions = deliveryInstructions;
    }

    public String getPickupLocation() {
        return this.pickupLocation;
    }

    public Shipment pickupLocation(String pickupLocation) {
        this.setPickupLocation(pickupLocation);
        return this;
    }

    public void setPickupLocation(String pickupLocation) {
        this.pickupLocation = pickupLocation;
    }

    public String getDeliveryLocation() {
        return this.deliveryLocation;
    }

    public Shipment deliveryLocation(String deliveryLocation) {
        this.setDeliveryLocation(deliveryLocation);
        return this;
    }

    public void setDeliveryLocation(String deliveryLocation) {
        this.deliveryLocation = deliveryLocation;
    }

    public String getDeliveredTo() {
        return this.deliveredTo;
    }

    public Shipment deliveredTo(String deliveredTo) {
        this.setDeliveredTo(deliveredTo);
        return this;
    }

    public void setDeliveredTo(String deliveredTo) {
        this.deliveredTo = deliveredTo;
    }

    public String getDeliverySignature() {
        return this.deliverySignature;
    }

    public Shipment deliverySignature(String deliverySignature) {
        this.setDeliverySignature(deliverySignature);
        return this;
    }

    public void setDeliverySignature(String deliverySignature) {
        this.deliverySignature = deliverySignature;
    }

    public String getFailureReason() {
        return this.failureReason;
    }

    public Shipment failureReason(String failureReason) {
        this.setFailureReason(failureReason);
        return this;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    public Boolean getReturnToSender() {
        return this.returnToSender;
    }

    public Shipment returnToSender(Boolean returnToSender) {
        this.setReturnToSender(returnToSender);
        return this;
    }

    public void setReturnToSender(Boolean returnToSender) {
        this.returnToSender = returnToSender;
    }

    public String getNotes() {
        return this.notes;
    }

    public Shipment notes(String notes) {
        this.setNotes(notes);
        return this;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }

    public Shipment createdAt(Instant createdAt) {
        this.setCreatedAt(createdAt);
        return this;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return this.updatedAt;
    }

    public Shipment updatedAt(Instant updatedAt) {
        this.setUpdatedAt(updatedAt);
        return this;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Set<ShipmentTracking> getTrackingUpdates() {
        return this.trackingUpdates;
    }

    public void setTrackingUpdates(Set<ShipmentTracking> shipmentTrackings) {
        if (this.trackingUpdates != null) {
            this.trackingUpdates.forEach(i -> i.setShipment(null));
        }
        if (shipmentTrackings != null) {
            shipmentTrackings.forEach(i -> i.setShipment(this));
        }
        this.trackingUpdates = shipmentTrackings;
    }

    public Shipment trackingUpdates(Set<ShipmentTracking> shipmentTrackings) {
        this.setTrackingUpdates(shipmentTrackings);
        return this;
    }

    public Shipment addTrackingUpdates(ShipmentTracking shipmentTracking) {
        this.trackingUpdates.add(shipmentTracking);
        shipmentTracking.setShipment(this);
        return this;
    }

    public Shipment removeTrackingUpdates(ShipmentTracking shipmentTracking) {
        this.trackingUpdates.remove(shipmentTracking);
        shipmentTracking.setShipment(null);
        return this;
    }

    public Set<DeliveryAttempt> getDeliveryAttempts() {
        return this.deliveryAttempts;
    }

    public void setDeliveryAttempts(Set<DeliveryAttempt> deliveryAttempts) {
        if (this.deliveryAttempts != null) {
            this.deliveryAttempts.forEach(i -> i.setShipment(null));
        }
        if (deliveryAttempts != null) {
            deliveryAttempts.forEach(i -> i.setShipment(this));
        }
        this.deliveryAttempts = deliveryAttempts;
    }

    public Shipment deliveryAttempts(Set<DeliveryAttempt> deliveryAttempts) {
        this.setDeliveryAttempts(deliveryAttempts);
        return this;
    }

    public Shipment addDeliveryAttempts(DeliveryAttempt deliveryAttempt) {
        this.deliveryAttempts.add(deliveryAttempt);
        deliveryAttempt.setShipment(this);
        return this;
    }

    public Shipment removeDeliveryAttempts(DeliveryAttempt deliveryAttempt) {
        this.deliveryAttempts.remove(deliveryAttempt);
        deliveryAttempt.setShipment(null);
        return this;
    }

    public ShippingMethod getShippingMethod() {
        return this.shippingMethod;
    }

    public void setShippingMethod(ShippingMethod shippingMethod) {
        this.shippingMethod = shippingMethod;
    }

    public Shipment shippingMethod(ShippingMethod shippingMethod) {
        this.setShippingMethod(shippingMethod);
        return this;
    }

    public OrderItem getOrderItem() {
        return this.orderItem;
    }

    public void setOrderItem(OrderItem orderItem) {
        this.orderItem = orderItem;
    }

    public Shipment orderItem(OrderItem orderItem) {
        this.setOrderItem(orderItem);
        return this;
    }

    public Integer getQuantity() {
        return this.quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Shipment quantity(Integer quantity) {
        this.setQuantity(quantity);
        return this;
    }

    public Integer getShippedQuantity() {
        return this.shippedQuantity;
    }

    public void setShippedQuantity(Integer shippedQuantity) {
        this.shippedQuantity = shippedQuantity;
    }

    public Shipment shippedQuantity(Integer shippedQuantity) {
        this.setShippedQuantity(shippedQuantity);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Shipment)) {
            return false;
        }
        return id != null && id.equals(((Shipment) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Shipment{" +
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
            ", quantity=" + getQuantity() +
            ", shippedQuantity=" + getShippedQuantity() +
            "}";
    }
}
