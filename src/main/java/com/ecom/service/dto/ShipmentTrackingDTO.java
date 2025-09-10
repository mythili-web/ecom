package com.ecom.service.dto;

import com.ecom.domain.enumeration.ShipmentStatus;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.ShipmentTracking} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ShipmentTrackingDTO implements Serializable {

    private Long id;

    @NotNull
    private ShipmentStatus status;

    @Size(max = 200)
    private String location;

    @NotNull
    private Instant timestamp;

    @Size(max = 500)
    private String description;

    private Boolean isPublic;

    @Size(max = 50)
    private String carrierCode;

    @Size(max = 200)
    private String facilityName;

    private Instant nextExpectedUpdate;

    private Boolean deliveryException;

    @Size(max = 500)
    private String exceptionReason;

    private CityDTO city;

    private StateDTO state;

    private CountryDTO country;

    private ShipmentDTO shipment;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ShipmentStatus getStatus() {
        return status;
    }

    public void setStatus(ShipmentStatus status) {
        this.status = status;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }

    public String getCarrierCode() {
        return carrierCode;
    }

    public void setCarrierCode(String carrierCode) {
        this.carrierCode = carrierCode;
    }

    public String getFacilityName() {
        return facilityName;
    }

    public void setFacilityName(String facilityName) {
        this.facilityName = facilityName;
    }

    public Instant getNextExpectedUpdate() {
        return nextExpectedUpdate;
    }

    public void setNextExpectedUpdate(Instant nextExpectedUpdate) {
        this.nextExpectedUpdate = nextExpectedUpdate;
    }

    public Boolean getDeliveryException() {
        return deliveryException;
    }

    public void setDeliveryException(Boolean deliveryException) {
        this.deliveryException = deliveryException;
    }

    public String getExceptionReason() {
        return exceptionReason;
    }

    public void setExceptionReason(String exceptionReason) {
        this.exceptionReason = exceptionReason;
    }

    public CityDTO getCity() {
        return city;
    }

    public void setCity(CityDTO city) {
        this.city = city;
    }

    public StateDTO getState() {
        return state;
    }

    public void setState(StateDTO state) {
        this.state = state;
    }

    public CountryDTO getCountry() {
        return country;
    }

    public void setCountry(CountryDTO country) {
        this.country = country;
    }

    public ShipmentDTO getShipment() {
        return shipment;
    }

    public void setShipment(ShipmentDTO shipment) {
        this.shipment = shipment;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ShipmentTrackingDTO)) {
            return false;
        }

        ShipmentTrackingDTO shipmentTrackingDTO = (ShipmentTrackingDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, shipmentTrackingDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ShipmentTrackingDTO{" +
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
            ", city=" + getCity() +
            ", state=" + getState() +
            ", country=" + getCountry() +
            ", shipment=" + getShipment() +
            "}";
    }
}
