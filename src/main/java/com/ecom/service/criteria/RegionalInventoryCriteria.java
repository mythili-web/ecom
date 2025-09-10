package com.ecom.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import org.springdoc.api.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.ecom.domain.RegionalInventory} entity. This class is used
 * in {@link com.ecom.web.rest.RegionalInventoryResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /regional-inventories?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class RegionalInventoryCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter sku;

    private IntegerFilter quantity;

    private IntegerFilter reservedQuantity;

    private IntegerFilter availableQuantity;

    private IntegerFilter inTransitQuantity;

    private IntegerFilter reorderLevel;

    private IntegerFilter maxStockLevel;

    private IntegerFilter safetyStock;

    private IntegerFilter leadTime;

    private InstantFilter lastRestockedAt;

    private InstantFilter lastSoldAt;

    private StringFilter warehouseCode;

    private StringFilter binLocation;

    private StringFilter batchNumber;

    private LocalDateFilter expiryDate;

    private BigDecimalFilter costPrice;

    private IntegerFilter supplierLeadTime;

    private BooleanFilter isActive;

    private LongFilter variantId;

    private LongFilter productId;

    private LongFilter stateId;

    private LongFilter cityId;

    private Boolean distinct;

    public RegionalInventoryCriteria() {}

    public RegionalInventoryCriteria(RegionalInventoryCriteria other) {
        this.id = other.id == null ? null : other.id.copy();
        this.sku = other.sku == null ? null : other.sku.copy();
        this.quantity = other.quantity == null ? null : other.quantity.copy();
        this.reservedQuantity = other.reservedQuantity == null ? null : other.reservedQuantity.copy();
        this.availableQuantity = other.availableQuantity == null ? null : other.availableQuantity.copy();
        this.inTransitQuantity = other.inTransitQuantity == null ? null : other.inTransitQuantity.copy();
        this.reorderLevel = other.reorderLevel == null ? null : other.reorderLevel.copy();
        this.maxStockLevel = other.maxStockLevel == null ? null : other.maxStockLevel.copy();
        this.safetyStock = other.safetyStock == null ? null : other.safetyStock.copy();
        this.leadTime = other.leadTime == null ? null : other.leadTime.copy();
        this.lastRestockedAt = other.lastRestockedAt == null ? null : other.lastRestockedAt.copy();
        this.lastSoldAt = other.lastSoldAt == null ? null : other.lastSoldAt.copy();
        this.warehouseCode = other.warehouseCode == null ? null : other.warehouseCode.copy();
        this.binLocation = other.binLocation == null ? null : other.binLocation.copy();
        this.batchNumber = other.batchNumber == null ? null : other.batchNumber.copy();
        this.expiryDate = other.expiryDate == null ? null : other.expiryDate.copy();
        this.costPrice = other.costPrice == null ? null : other.costPrice.copy();
        this.supplierLeadTime = other.supplierLeadTime == null ? null : other.supplierLeadTime.copy();
        this.isActive = other.isActive == null ? null : other.isActive.copy();
        this.variantId = other.variantId == null ? null : other.variantId.copy();
        this.productId = other.productId == null ? null : other.productId.copy();
        this.stateId = other.stateId == null ? null : other.stateId.copy();
        this.cityId = other.cityId == null ? null : other.cityId.copy();
        this.distinct = other.distinct;
    }

    @Override
    public RegionalInventoryCriteria copy() {
        return new RegionalInventoryCriteria(this);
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

    public StringFilter getSku() {
        return sku;
    }

    public StringFilter sku() {
        if (sku == null) {
            sku = new StringFilter();
        }
        return sku;
    }

    public void setSku(StringFilter sku) {
        this.sku = sku;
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

    public IntegerFilter getReservedQuantity() {
        return reservedQuantity;
    }

    public IntegerFilter reservedQuantity() {
        if (reservedQuantity == null) {
            reservedQuantity = new IntegerFilter();
        }
        return reservedQuantity;
    }

    public void setReservedQuantity(IntegerFilter reservedQuantity) {
        this.reservedQuantity = reservedQuantity;
    }

    public IntegerFilter getAvailableQuantity() {
        return availableQuantity;
    }

    public IntegerFilter availableQuantity() {
        if (availableQuantity == null) {
            availableQuantity = new IntegerFilter();
        }
        return availableQuantity;
    }

    public void setAvailableQuantity(IntegerFilter availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public IntegerFilter getInTransitQuantity() {
        return inTransitQuantity;
    }

    public IntegerFilter inTransitQuantity() {
        if (inTransitQuantity == null) {
            inTransitQuantity = new IntegerFilter();
        }
        return inTransitQuantity;
    }

    public void setInTransitQuantity(IntegerFilter inTransitQuantity) {
        this.inTransitQuantity = inTransitQuantity;
    }

    public IntegerFilter getReorderLevel() {
        return reorderLevel;
    }

    public IntegerFilter reorderLevel() {
        if (reorderLevel == null) {
            reorderLevel = new IntegerFilter();
        }
        return reorderLevel;
    }

    public void setReorderLevel(IntegerFilter reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public IntegerFilter getMaxStockLevel() {
        return maxStockLevel;
    }

    public IntegerFilter maxStockLevel() {
        if (maxStockLevel == null) {
            maxStockLevel = new IntegerFilter();
        }
        return maxStockLevel;
    }

    public void setMaxStockLevel(IntegerFilter maxStockLevel) {
        this.maxStockLevel = maxStockLevel;
    }

    public IntegerFilter getSafetyStock() {
        return safetyStock;
    }

    public IntegerFilter safetyStock() {
        if (safetyStock == null) {
            safetyStock = new IntegerFilter();
        }
        return safetyStock;
    }

    public void setSafetyStock(IntegerFilter safetyStock) {
        this.safetyStock = safetyStock;
    }

    public IntegerFilter getLeadTime() {
        return leadTime;
    }

    public IntegerFilter leadTime() {
        if (leadTime == null) {
            leadTime = new IntegerFilter();
        }
        return leadTime;
    }

    public void setLeadTime(IntegerFilter leadTime) {
        this.leadTime = leadTime;
    }

    public InstantFilter getLastRestockedAt() {
        return lastRestockedAt;
    }

    public InstantFilter lastRestockedAt() {
        if (lastRestockedAt == null) {
            lastRestockedAt = new InstantFilter();
        }
        return lastRestockedAt;
    }

    public void setLastRestockedAt(InstantFilter lastRestockedAt) {
        this.lastRestockedAt = lastRestockedAt;
    }

    public InstantFilter getLastSoldAt() {
        return lastSoldAt;
    }

    public InstantFilter lastSoldAt() {
        if (lastSoldAt == null) {
            lastSoldAt = new InstantFilter();
        }
        return lastSoldAt;
    }

    public void setLastSoldAt(InstantFilter lastSoldAt) {
        this.lastSoldAt = lastSoldAt;
    }

    public StringFilter getWarehouseCode() {
        return warehouseCode;
    }

    public StringFilter warehouseCode() {
        if (warehouseCode == null) {
            warehouseCode = new StringFilter();
        }
        return warehouseCode;
    }

    public void setWarehouseCode(StringFilter warehouseCode) {
        this.warehouseCode = warehouseCode;
    }

    public StringFilter getBinLocation() {
        return binLocation;
    }

    public StringFilter binLocation() {
        if (binLocation == null) {
            binLocation = new StringFilter();
        }
        return binLocation;
    }

    public void setBinLocation(StringFilter binLocation) {
        this.binLocation = binLocation;
    }

    public StringFilter getBatchNumber() {
        return batchNumber;
    }

    public StringFilter batchNumber() {
        if (batchNumber == null) {
            batchNumber = new StringFilter();
        }
        return batchNumber;
    }

    public void setBatchNumber(StringFilter batchNumber) {
        this.batchNumber = batchNumber;
    }

    public LocalDateFilter getExpiryDate() {
        return expiryDate;
    }

    public LocalDateFilter expiryDate() {
        if (expiryDate == null) {
            expiryDate = new LocalDateFilter();
        }
        return expiryDate;
    }

    public void setExpiryDate(LocalDateFilter expiryDate) {
        this.expiryDate = expiryDate;
    }

    public BigDecimalFilter getCostPrice() {
        return costPrice;
    }

    public BigDecimalFilter costPrice() {
        if (costPrice == null) {
            costPrice = new BigDecimalFilter();
        }
        return costPrice;
    }

    public void setCostPrice(BigDecimalFilter costPrice) {
        this.costPrice = costPrice;
    }

    public IntegerFilter getSupplierLeadTime() {
        return supplierLeadTime;
    }

    public IntegerFilter supplierLeadTime() {
        if (supplierLeadTime == null) {
            supplierLeadTime = new IntegerFilter();
        }
        return supplierLeadTime;
    }

    public void setSupplierLeadTime(IntegerFilter supplierLeadTime) {
        this.supplierLeadTime = supplierLeadTime;
    }

    public BooleanFilter getIsActive() {
        return isActive;
    }

    public BooleanFilter isActive() {
        if (isActive == null) {
            isActive = new BooleanFilter();
        }
        return isActive;
    }

    public void setIsActive(BooleanFilter isActive) {
        this.isActive = isActive;
    }

    public LongFilter getVariantId() {
        return variantId;
    }

    public LongFilter variantId() {
        if (variantId == null) {
            variantId = new LongFilter();
        }
        return variantId;
    }

    public void setVariantId(LongFilter variantId) {
        this.variantId = variantId;
    }

    public LongFilter getProductId() {
        return productId;
    }

    public LongFilter productId() {
        if (productId == null) {
            productId = new LongFilter();
        }
        return productId;
    }

    public void setProductId(LongFilter productId) {
        this.productId = productId;
    }

    public LongFilter getStateId() {
        return stateId;
    }

    public LongFilter stateId() {
        if (stateId == null) {
            stateId = new LongFilter();
        }
        return stateId;
    }

    public void setStateId(LongFilter stateId) {
        this.stateId = stateId;
    }

    public LongFilter getCityId() {
        return cityId;
    }

    public LongFilter cityId() {
        if (cityId == null) {
            cityId = new LongFilter();
        }
        return cityId;
    }

    public void setCityId(LongFilter cityId) {
        this.cityId = cityId;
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
        final RegionalInventoryCriteria that = (RegionalInventoryCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(sku, that.sku) &&
            Objects.equals(quantity, that.quantity) &&
            Objects.equals(reservedQuantity, that.reservedQuantity) &&
            Objects.equals(availableQuantity, that.availableQuantity) &&
            Objects.equals(inTransitQuantity, that.inTransitQuantity) &&
            Objects.equals(reorderLevel, that.reorderLevel) &&
            Objects.equals(maxStockLevel, that.maxStockLevel) &&
            Objects.equals(safetyStock, that.safetyStock) &&
            Objects.equals(leadTime, that.leadTime) &&
            Objects.equals(lastRestockedAt, that.lastRestockedAt) &&
            Objects.equals(lastSoldAt, that.lastSoldAt) &&
            Objects.equals(warehouseCode, that.warehouseCode) &&
            Objects.equals(binLocation, that.binLocation) &&
            Objects.equals(batchNumber, that.batchNumber) &&
            Objects.equals(expiryDate, that.expiryDate) &&
            Objects.equals(costPrice, that.costPrice) &&
            Objects.equals(supplierLeadTime, that.supplierLeadTime) &&
            Objects.equals(isActive, that.isActive) &&
            Objects.equals(variantId, that.variantId) &&
            Objects.equals(productId, that.productId) &&
            Objects.equals(stateId, that.stateId) &&
            Objects.equals(cityId, that.cityId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            sku,
            quantity,
            reservedQuantity,
            availableQuantity,
            inTransitQuantity,
            reorderLevel,
            maxStockLevel,
            safetyStock,
            leadTime,
            lastRestockedAt,
            lastSoldAt,
            warehouseCode,
            binLocation,
            batchNumber,
            expiryDate,
            costPrice,
            supplierLeadTime,
            isActive,
            variantId,
            productId,
            stateId,
            cityId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "RegionalInventoryCriteria{" +
            (id != null ? "id=" + id + ", " : "") +
            (sku != null ? "sku=" + sku + ", " : "") +
            (quantity != null ? "quantity=" + quantity + ", " : "") +
            (reservedQuantity != null ? "reservedQuantity=" + reservedQuantity + ", " : "") +
            (availableQuantity != null ? "availableQuantity=" + availableQuantity + ", " : "") +
            (inTransitQuantity != null ? "inTransitQuantity=" + inTransitQuantity + ", " : "") +
            (reorderLevel != null ? "reorderLevel=" + reorderLevel + ", " : "") +
            (maxStockLevel != null ? "maxStockLevel=" + maxStockLevel + ", " : "") +
            (safetyStock != null ? "safetyStock=" + safetyStock + ", " : "") +
            (leadTime != null ? "leadTime=" + leadTime + ", " : "") +
            (lastRestockedAt != null ? "lastRestockedAt=" + lastRestockedAt + ", " : "") +
            (lastSoldAt != null ? "lastSoldAt=" + lastSoldAt + ", " : "") +
            (warehouseCode != null ? "warehouseCode=" + warehouseCode + ", " : "") +
            (binLocation != null ? "binLocation=" + binLocation + ", " : "") +
            (batchNumber != null ? "batchNumber=" + batchNumber + ", " : "") +
            (expiryDate != null ? "expiryDate=" + expiryDate + ", " : "") +
            (costPrice != null ? "costPrice=" + costPrice + ", " : "") +
            (supplierLeadTime != null ? "supplierLeadTime=" + supplierLeadTime + ", " : "") +
            (isActive != null ? "isActive=" + isActive + ", " : "") +
            (variantId != null ? "variantId=" + variantId + ", " : "") +
            (productId != null ? "productId=" + productId + ", " : "") +
            (stateId != null ? "stateId=" + stateId + ", " : "") +
            (cityId != null ? "cityId=" + cityId + ", " : "") +
            (distinct != null ? "distinct=" + distinct + ", " : "") +
            "}";
    }
}
