package com.ecom.domain;

import com.ecom.domain.enumeration.ShipmentStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.time.Instant;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A ShipmentTracking.
 */
@Entity
@Table(name = "shipment_tracking")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "shipmenttracking")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ShipmentTracking implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ShipmentStatus status;

    @Size(max = 200)
    @Column(name = "location", length = 200)
    private String location;

    @NotNull
    @Column(name = "timestamp", nullable = false)
    private Instant timestamp;

    @Size(max = 500)
    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "is_public")
    private Boolean isPublic;

    @Size(max = 50)
    @Column(name = "carrier_code", length = 50)
    private String carrierCode;

    @Size(max = 200)
    @Column(name = "facility_name", length = 200)
    private String facilityName;

    @Column(name = "next_expected_update")
    private Instant nextExpectedUpdate;

    @Column(name = "delivery_exception")
    private Boolean deliveryException;

    @Size(max = 500)
    @Column(name = "exception_reason", length = 500)
    private String exceptionReason;

    @ManyToOne
    @JsonIgnoreProperties(
        value = {
            "regionalPaymentMethods", "productAvailabilities", "regionalInventories", "pincodes", "createdBy", "modifiedBy", "state",
        },
        allowSetters = true
    )
    private City city;

    @ManyToOne
    @JsonIgnoreProperties(
        value = {
            "cities",
            "regionalPaymentMethods",
            "productPrices",
            "productAvailabilities",
            "regionalInventories",
            "createdBy",
            "modifiedBy",
            "country",
        },
        allowSetters = true
    )
    private State state;

    @ManyToOne
    @JsonIgnoreProperties(
        value = {
            "states",
            "paymentGateways",
            "regionalPaymentMethods",
            "productPrices",
            "productAvailabilities",
            "shippingMethods",
            "createdBy",
            "modifiedBy",
        },
        allowSetters = true
    )
    private Country country;

    @ManyToOne
    @JsonIgnoreProperties(value = { "trackingUpdates", "deliveryAttempts", "shippingMethod", "order" }, allowSetters = true)
    private Shipment shipment;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ShipmentTracking id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ShipmentStatus getStatus() {
        return this.status;
    }

    public ShipmentTracking status(ShipmentStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(ShipmentStatus status) {
        this.status = status;
    }

    public String getLocation() {
        return this.location;
    }

    public ShipmentTracking location(String location) {
        this.setLocation(location);
        return this;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Instant getTimestamp() {
        return this.timestamp;
    }

    public ShipmentTracking timestamp(Instant timestamp) {
        this.setTimestamp(timestamp);
        return this;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public String getDescription() {
        return this.description;
    }

    public ShipmentTracking description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getIsPublic() {
        return this.isPublic;
    }

    public ShipmentTracking isPublic(Boolean isPublic) {
        this.setIsPublic(isPublic);
        return this;
    }

    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }

    public String getCarrierCode() {
        return this.carrierCode;
    }

    public ShipmentTracking carrierCode(String carrierCode) {
        this.setCarrierCode(carrierCode);
        return this;
    }

    public void setCarrierCode(String carrierCode) {
        this.carrierCode = carrierCode;
    }

    public String getFacilityName() {
        return this.facilityName;
    }

    public ShipmentTracking facilityName(String facilityName) {
        this.setFacilityName(facilityName);
        return this;
    }

    public void setFacilityName(String facilityName) {
        this.facilityName = facilityName;
    }

    public Instant getNextExpectedUpdate() {
        return this.nextExpectedUpdate;
    }

    public ShipmentTracking nextExpectedUpdate(Instant nextExpectedUpdate) {
        this.setNextExpectedUpdate(nextExpectedUpdate);
        return this;
    }

    public void setNextExpectedUpdate(Instant nextExpectedUpdate) {
        this.nextExpectedUpdate = nextExpectedUpdate;
    }

    public Boolean getDeliveryException() {
        return this.deliveryException;
    }

    public ShipmentTracking deliveryException(Boolean deliveryException) {
        this.setDeliveryException(deliveryException);
        return this;
    }

    public void setDeliveryException(Boolean deliveryException) {
        this.deliveryException = deliveryException;
    }

    public String getExceptionReason() {
        return this.exceptionReason;
    }

    public ShipmentTracking exceptionReason(String exceptionReason) {
        this.setExceptionReason(exceptionReason);
        return this;
    }

    public void setExceptionReason(String exceptionReason) {
        this.exceptionReason = exceptionReason;
    }

    public City getCity() {
        return this.city;
    }

    public void setCity(City city) {
        this.city = city;
    }

    public ShipmentTracking city(City city) {
        this.setCity(city);
        return this;
    }

    public State getState() {
        return this.state;
    }

    public void setState(State state) {
        this.state = state;
    }

    public ShipmentTracking state(State state) {
        this.setState(state);
        return this;
    }

    public Country getCountry() {
        return this.country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }

    public ShipmentTracking country(Country country) {
        this.setCountry(country);
        return this;
    }

    public Shipment getShipment() {
        return this.shipment;
    }

    public void setShipment(Shipment shipment) {
        this.shipment = shipment;
    }

    public ShipmentTracking shipment(Shipment shipment) {
        this.setShipment(shipment);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ShipmentTracking)) {
            return false;
        }
        return id != null && id.equals(((ShipmentTracking) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ShipmentTracking{" +
            "id=" + getId() +
            ", status='" + getStatus() + "'" +
            ", location='" + getLocation() + "'" +
            ", timestamp='" + getTimestamp() + "'" +
            ", description='" + getDescription() + "'" +
            ", isPublic='" + getIsPublic() + "'" +
            ", carrierCode='" + getCarrierCode() + "'" +
            ", facilityName='" + getFacilityName() + "'" +
            ", nextExpectedUpdate='" + getNextExpectedUpdate() + "'" +
            ", deliveryException='" + getDeliveryException() + "'" +
            ", exceptionReason='" + getExceptionReason() + "'" +
            "}";
    }
}
