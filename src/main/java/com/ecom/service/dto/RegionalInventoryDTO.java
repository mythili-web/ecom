package com.ecom.service.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.RegionalInventory} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class RegionalInventoryDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 50)
    private String sku;

    @NotNull
    @Min(value = 0)
    private Integer quantity;

    @Min(value = 0)
    private Integer reservedQuantity;

    @Min(value = 0)
    private Integer availableQuantity;

    @Min(value = 0)
    private Integer inTransitQuantity;

    @Min(value = 0)
    private Integer reorderLevel;

    private Integer maxStockLevel;

    @Min(value = 0)
    private Integer safetyStock;

    private Integer leadTime;

    private Instant lastRestockedAt;

    private Instant lastSoldAt;

    @Size(max = 20)
    private String warehouseCode;

    @Size(max = 50)
    private String binLocation;

    @Size(max = 50)
    private String batchNumber;

    private LocalDate expiryDate;

    @DecimalMin(value = "0")
    private BigDecimal costPrice;

    private Integer supplierLeadTime;

    @NotNull
    private Boolean isActive;

    private ProductVariantDTO variant;

    private ProductDTO product;

    private StateDTO state;

    private CityDTO city;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getReservedQuantity() {
        return reservedQuantity;
    }

    public void setReservedQuantity(Integer reservedQuantity) {
        this.reservedQuantity = reservedQuantity;
    }

    public Integer getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(Integer availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public Integer getInTransitQuantity() {
        return inTransitQuantity;
    }

    public void setInTransitQuantity(Integer inTransitQuantity) {
        this.inTransitQuantity = inTransitQuantity;
    }

    public Integer getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(Integer reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public Integer getMaxStockLevel() {
        return maxStockLevel;
    }

    public void setMaxStockLevel(Integer maxStockLevel) {
        this.maxStockLevel = maxStockLevel;
    }

    public Integer getSafetyStock() {
        return safetyStock;
    }

    public void setSafetyStock(Integer safetyStock) {
        this.safetyStock = safetyStock;
    }

    public Integer getLeadTime() {
        return leadTime;
    }

    public void setLeadTime(Integer leadTime) {
        this.leadTime = leadTime;
    }

    public Instant getLastRestockedAt() {
        return lastRestockedAt;
    }

    public void setLastRestockedAt(Instant lastRestockedAt) {
        this.lastRestockedAt = lastRestockedAt;
    }

    public Instant getLastSoldAt() {
        return lastSoldAt;
    }

    public void setLastSoldAt(Instant lastSoldAt) {
        this.lastSoldAt = lastSoldAt;
    }

    public String getWarehouseCode() {
        return warehouseCode;
    }

    public void setWarehouseCode(String warehouseCode) {
        this.warehouseCode = warehouseCode;
    }

    public String getBinLocation() {
        return binLocation;
    }

    public void setBinLocation(String binLocation) {
        this.binLocation = binLocation;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public BigDecimal getCostPrice() {
        return costPrice;
    }

    public void setCostPrice(BigDecimal costPrice) {
        this.costPrice = costPrice;
    }

    public Integer getSupplierLeadTime() {
        return supplierLeadTime;
    }

    public void setSupplierLeadTime(Integer supplierLeadTime) {
        this.supplierLeadTime = supplierLeadTime;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public ProductVariantDTO getVariant() {
        return variant;
    }

    public void setVariant(ProductVariantDTO variant) {
        this.variant = variant;
    }

    public ProductDTO getProduct() {
        return product;
    }

    public void setProduct(ProductDTO product) {
        this.product = product;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RegionalInventoryDTO)) {
            return false;
        }

        RegionalInventoryDTO regionalInventoryDTO = (RegionalInventoryDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, regionalInventoryDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "RegionalInventoryDTO{" +
            "id=" + getId() +
            ", sku='" + getSku() + "'" +
            ", quantity=" + getQuantity() +
            ", reservedQuantity=" + getReservedQuantity() +
            ", availableQuantity=" + getAvailableQuantity() +
            ", inTransitQuantity=" + getInTransitQuantity() +
            ", reorderLevel=" + getReorderLevel() +
            ", maxStockLevel=" + getMaxStockLevel() +
            ", safetyStock=" + getSafetyStock() +
            ", leadTime=" + getLeadTime() +
            ", lastRestockedAt='" + getLastRestockedAt() + "'" +
            ", lastSoldAt='" + getLastSoldAt() + "'" +
            ", warehouseCode='" + getWarehouseCode() + "'" +
            ", binLocation='" + getBinLocation() + "'" +
            ", batchNumber='" + getBatchNumber() + "'" +
            ", expiryDate='" + getExpiryDate() + "'" +
            ", costPrice=" + getCostPrice() +
            ", supplierLeadTime=" + getSupplierLeadTime() +
            ", isActive='" + getIsActive() + "'" +
            ", variant=" + getVariant() +
            ", product=" + getProduct() +
            ", state=" + getState() +
            ", city=" + getCity() +
            "}";
    }
}
