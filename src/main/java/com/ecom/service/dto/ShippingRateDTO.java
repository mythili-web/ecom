package com.ecom.service.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.ShippingRate} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ShippingRateDTO implements Serializable {

    private Long id;

    @DecimalMin(value = "0")
    private Double minWeight;

    @DecimalMin(value = "0")
    private Double maxWeight;

    @DecimalMin(value = "0")
    private BigDecimal minOrderValue;

    private BigDecimal maxOrderValue;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal rate;

    @DecimalMin(value = "0")
    private BigDecimal freeShippingThreshold;

    @DecimalMin(value = "0")
    private BigDecimal additionalItemRate;

    @DecimalMin(value = "0")
    private BigDecimal handlingFee;

    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    private Double fuelSurcharge;

    @NotNull
    private Boolean isActive;

    private Integer priority;

    private String conditions;

    private LocalDate validFrom;

    private LocalDate validUntil;

    private Instant createdAt;

    private CountryDTO country;

    private StateDTO state;

    private CityDTO city;

    private ShippingMethodDTO shippingMethod;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getMinWeight() {
        return minWeight;
    }

    public void setMinWeight(Double minWeight) {
        this.minWeight = minWeight;
    }

    public Double getMaxWeight() {
        return maxWeight;
    }

    public void setMaxWeight(Double maxWeight) {
        this.maxWeight = maxWeight;
    }

    public BigDecimal getMinOrderValue() {
        return minOrderValue;
    }

    public void setMinOrderValue(BigDecimal minOrderValue) {
        this.minOrderValue = minOrderValue;
    }

    public BigDecimal getMaxOrderValue() {
        return maxOrderValue;
    }

    public void setMaxOrderValue(BigDecimal maxOrderValue) {
        this.maxOrderValue = maxOrderValue;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public void setRate(BigDecimal rate) {
        this.rate = rate;
    }

    public BigDecimal getFreeShippingThreshold() {
        return freeShippingThreshold;
    }

    public void setFreeShippingThreshold(BigDecimal freeShippingThreshold) {
        this.freeShippingThreshold = freeShippingThreshold;
    }

    public BigDecimal getAdditionalItemRate() {
        return additionalItemRate;
    }

    public void setAdditionalItemRate(BigDecimal additionalItemRate) {
        this.additionalItemRate = additionalItemRate;
    }

    public BigDecimal getHandlingFee() {
        return handlingFee;
    }

    public void setHandlingFee(BigDecimal handlingFee) {
        this.handlingFee = handlingFee;
    }

    public Double getFuelSurcharge() {
        return fuelSurcharge;
    }

    public void setFuelSurcharge(Double fuelSurcharge) {
        this.fuelSurcharge = fuelSurcharge;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public String getConditions() {
        return conditions;
    }

    public void setConditions(String conditions) {
        this.conditions = conditions;
    }

    public LocalDate getValidFrom() {
        return validFrom;
    }

    public void setValidFrom(LocalDate validFrom) {
        this.validFrom = validFrom;
    }

    public LocalDate getValidUntil() {
        return validUntil;
    }

    public void setValidUntil(LocalDate validUntil) {
        this.validUntil = validUntil;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public CountryDTO getCountry() {
        return country;
    }

    public void setCountry(CountryDTO country) {
        this.country = country;
    }

    public StateDTO getState() {
        return state;
    }

    public void setState(StateDTO state) {
        this.state = state;
    }

    public CityDTO getCity() {
        return city;
    }

    public void setCity(CityDTO city) {
        this.city = city;
    }

    public ShippingMethodDTO getShippingMethod() {
        return shippingMethod;
    }

    public void setShippingMethod(ShippingMethodDTO shippingMethod) {
        this.shippingMethod = shippingMethod;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ShippingRateDTO)) {
            return false;
        }

        ShippingRateDTO shippingRateDTO = (ShippingRateDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, shippingRateDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ShippingRateDTO{" +
            "id=" + getId() +
            ", minWeight=" + getMinWeight() +
            ", maxWeight=" + getMaxWeight() +
            ", minOrderValue=" + getMinOrderValue() +
            ", maxOrderValue=" + getMaxOrderValue() +
            ", rate=" + getRate() +
            ", freeShippingThreshold=" + getFreeShippingThreshold() +
            ", additionalItemRate=" + getAdditionalItemRate() +
            ", handlingFee=" + getHandlingFee() +
            ", fuelSurcharge=" + getFuelSurcharge() +
            ", isActive='" + getIsActive() + "'" +
            ", priority=" + getPriority() +
            ", conditions='" + getConditions() + "'" +
            ", validFrom='" + getValidFrom() + "'" +
            ", validUntil='" + getValidUntil() + "'" +
            ", createdAt='" + getCreatedAt() + "'" +
            ", country=" + getCountry() +
            ", state=" + getState() +
            ", city=" + getCity() +
            ", shippingMethod=" + getShippingMethod() +
            "}";
    }
}
