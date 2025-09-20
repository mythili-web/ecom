package com.ecom.service.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.ProductAvailability} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ProductAvailabilityDTO implements Serializable {

    private Long id;

    @NotNull
    private Boolean isAvailable;

    private Instant availableFromDate;

    private Instant availableToDate;

    private Boolean isShippingAllowed;

    private Boolean isCodAllowed;

    private Integer deliveryTime;

    @DecimalMin(value = "0")
    private BigDecimal shippingCost;

    @DecimalMin(value = "0")
    private BigDecimal freeShippingThreshold;

    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    private Double taxRate;

    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    private Double customDuty;

    @Size(max = 1000)
    private String importRestrictions;

    @NotNull
    private Instant createdDate;

    private Instant modifiedDate;

    private ProductVariantDTO variant;

    private UserDTO createdBy;

    private UserDTO modifiedBy;

    private ProductDTO product;

    private CountryDTO country;

    private StateDTO state;

    private CityDTO city;

    private RegionalInventoryDTO regionalInventory;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Boolean getIsAvailable() {
        return isAvailable;
    }

    public void setIsAvailable(Boolean isAvailable) {
        this.isAvailable = isAvailable;
    }

    public Instant getAvailableFromDate() {
        return availableFromDate;
    }

    public void setAvailableFromDate(Instant availableFromDate) {
        this.availableFromDate = availableFromDate;
    }

    public Instant getAvailableToDate() {
        return availableToDate;
    }

    public void setAvailableToDate(Instant availableToDate) {
        this.availableToDate = availableToDate;
    }

    public Boolean getIsShippingAllowed() {
        return isShippingAllowed;
    }

    public void setIsShippingAllowed(Boolean isShippingAllowed) {
        this.isShippingAllowed = isShippingAllowed;
    }

    public Boolean getIsCodAllowed() {
        return isCodAllowed;
    }

    public void setIsCodAllowed(Boolean isCodAllowed) {
        this.isCodAllowed = isCodAllowed;
    }

    public Integer getDeliveryTime() {
        return deliveryTime;
    }

    public void setDeliveryTime(Integer deliveryTime) {
        this.deliveryTime = deliveryTime;
    }

    public BigDecimal getShippingCost() {
        return shippingCost;
    }

    public void setShippingCost(BigDecimal shippingCost) {
        this.shippingCost = shippingCost;
    }

    public BigDecimal getFreeShippingThreshold() {
        return freeShippingThreshold;
    }

    public void setFreeShippingThreshold(BigDecimal freeShippingThreshold) {
        this.freeShippingThreshold = freeShippingThreshold;
    }

    public Double getTaxRate() {
        return taxRate;
    }

    public void setTaxRate(Double taxRate) {
        this.taxRate = taxRate;
    }

    public Double getCustomDuty() {
        return customDuty;
    }

    public void setCustomDuty(Double customDuty) {
        this.customDuty = customDuty;
    }

    public String getImportRestrictions() {
        return importRestrictions;
    }

    public void setImportRestrictions(String importRestrictions) {
        this.importRestrictions = importRestrictions;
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

    public ProductVariantDTO getVariant() {
        return variant;
    }

    public void setVariant(ProductVariantDTO variant) {
        this.variant = variant;
    }

    public UserDTO getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UserDTO createdBy) {
        this.createdBy = createdBy;
    }

    public UserDTO getModifiedBy() {
        return modifiedBy;
    }

    public void setModifiedBy(UserDTO modifiedBy) {
        this.modifiedBy = modifiedBy;
    }

    public ProductDTO getProduct() {
        return product;
    }

    public void setProduct(ProductDTO product) {
        this.product = product;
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

    public RegionalInventoryDTO getRegionalInventory() {
        return regionalInventory;
    }

    public void setRegionalInventory(RegionalInventoryDTO regionalInventory) {
        this.regionalInventory = regionalInventory;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ProductAvailabilityDTO)) {
            return false;
        }

        ProductAvailabilityDTO productAvailabilityDTO = (ProductAvailabilityDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, productAvailabilityDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ProductAvailabilityDTO{" +
            "id=" + getId() +
            ", isAvailable='" + getIsAvailable() + "'" +
            ", availableFromDate='" + getAvailableFromDate() + "'" +
            ", availableToDate='" + getAvailableToDate() + "'" +
            ", isShippingAllowed='" + getIsShippingAllowed() + "'" +
            ", isCodAllowed='" + getIsCodAllowed() + "'" +
            ", deliveryTime=" + getDeliveryTime() +
            ", shippingCost=" + getShippingCost() +
            ", freeShippingThreshold=" + getFreeShippingThreshold() +
            ", taxRate=" + getTaxRate() +
            ", customDuty=" + getCustomDuty() +
            ", importRestrictions='" + getImportRestrictions() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            ", variant=" + getVariant() +
            ", createdBy=" + getCreatedBy() +
            ", modifiedBy=" + getModifiedBy() +
            ", product=" + getProduct() +
            ", country=" + getCountry() +
            ", state=" + getState() +
            ", city=" + getCity() +
            "}";
    }
}
