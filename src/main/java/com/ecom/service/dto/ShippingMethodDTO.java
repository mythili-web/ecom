package com.ecom.service.dto;

import com.ecom.domain.enumeration.ServiceLevel;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.ShippingMethod} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ShippingMethodDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 100)
    private String name;

    @NotNull
    @Size(max = 20)
    private String code;

    @Size(max = 500)
    private String description;

    @Size(max = 100)
    private String carrier;

    @Size(max = 50)
    private String deliveryTime;

    private Boolean trackingRequired;

    private Boolean signatureRequired;

    private Boolean insuranceAvailable;

    @NotNull
    private Boolean isActive;

    private Integer sortOrder;

    @Min(value = 1)
    private Integer estimatedMinDays;

    @Min(value = 1)
    private Integer estimatedMaxDays;

    private Boolean isDefault;

    private Boolean availableForCod;

    @DecimalMin(value = "0")
    private Double maxWeight;

    @Size(max = 100)
    private String maxDimensions;

    @NotNull
    private ServiceLevel serviceLevel;

    private Instant createdAt;

    private Instant updatedAt;

    private CountryDTO country;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCarrier() {
        return carrier;
    }

    public void setCarrier(String carrier) {
        this.carrier = carrier;
    }

    public String getDeliveryTime() {
        return deliveryTime;
    }

    public void setDeliveryTime(String deliveryTime) {
        this.deliveryTime = deliveryTime;
    }

    public Boolean getTrackingRequired() {
        return trackingRequired;
    }

    public void setTrackingRequired(Boolean trackingRequired) {
        this.trackingRequired = trackingRequired;
    }

    public Boolean getSignatureRequired() {
        return signatureRequired;
    }

    public void setSignatureRequired(Boolean signatureRequired) {
        this.signatureRequired = signatureRequired;
    }

    public Boolean getInsuranceAvailable() {
        return insuranceAvailable;
    }

    public void setInsuranceAvailable(Boolean insuranceAvailable) {
        this.insuranceAvailable = insuranceAvailable;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Integer getEstimatedMinDays() {
        return estimatedMinDays;
    }

    public void setEstimatedMinDays(Integer estimatedMinDays) {
        this.estimatedMinDays = estimatedMinDays;
    }

    public Integer getEstimatedMaxDays() {
        return estimatedMaxDays;
    }

    public void setEstimatedMaxDays(Integer estimatedMaxDays) {
        this.estimatedMaxDays = estimatedMaxDays;
    }

    public Boolean getIsDefault() {
        return isDefault;
    }

    public void setIsDefault(Boolean isDefault) {
        this.isDefault = isDefault;
    }

    public Boolean getAvailableForCod() {
        return availableForCod;
    }

    public void setAvailableForCod(Boolean availableForCod) {
        this.availableForCod = availableForCod;
    }

    public Double getMaxWeight() {
        return maxWeight;
    }

    public void setMaxWeight(Double maxWeight) {
        this.maxWeight = maxWeight;
    }

    public String getMaxDimensions() {
        return maxDimensions;
    }

    public void setMaxDimensions(String maxDimensions) {
        this.maxDimensions = maxDimensions;
    }

    public ServiceLevel getServiceLevel() {
        return serviceLevel;
    }

    public void setServiceLevel(ServiceLevel serviceLevel) {
        this.serviceLevel = serviceLevel;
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

    public CountryDTO getCountry() {
        return country;
    }

    public void setCountry(CountryDTO country) {
        this.country = country;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ShippingMethodDTO)) {
            return false;
        }

        ShippingMethodDTO shippingMethodDTO = (ShippingMethodDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, shippingMethodDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ShippingMethodDTO{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            ", description='" + getDescription() + "'" +
            ", carrier='" + getCarrier() + "'" +
            ", deliveryTime='" + getDeliveryTime() + "'" +
            ", trackingRequired='" + getTrackingRequired() + "'" +
            ", signatureRequired='" + getSignatureRequired() + "'" +
            ", insuranceAvailable='" + getInsuranceAvailable() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", sortOrder=" + getSortOrder() +
            ", estimatedMinDays=" + getEstimatedMinDays() +
            ", estimatedMaxDays=" + getEstimatedMaxDays() +
            ", isDefault='" + getIsDefault() + "'" +
            ", availableForCod='" + getAvailableForCod() + "'" +
            ", maxWeight=" + getMaxWeight() +
            ", maxDimensions='" + getMaxDimensions() + "'" +
            ", serviceLevel='" + getServiceLevel() + "'" +
            ", createdAt='" + getCreatedAt() + "'" +
            ", updatedAt='" + getUpdatedAt() + "'" +
            ", country=" + getCountry() +
            "}";
    }
}
