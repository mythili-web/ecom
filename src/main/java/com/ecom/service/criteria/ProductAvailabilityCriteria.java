package com.ecom.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import org.springdoc.api.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.ecom.domain.ProductAvailability} entity. This class is used
 * in {@link com.ecom.web.rest.ProductAvailabilityResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /product-availabilities?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ProductAvailabilityCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private BooleanFilter isAvailable;

    private InstantFilter availableFromDate;

    private InstantFilter availableToDate;

    private BooleanFilter isShippingAllowed;

    private BooleanFilter isCodAllowed;

    private IntegerFilter deliveryTime;

    private BigDecimalFilter shippingCost;

    private BigDecimalFilter freeShippingThreshold;

    private DoubleFilter taxRate;

    private DoubleFilter customDuty;

    private StringFilter importRestrictions;

    private InstantFilter createdDate;

    private InstantFilter modifiedDate;

    private LongFilter variantId;

    private LongFilter createdById;

    private LongFilter modifiedById;

    private LongFilter productId;

    private LongFilter countryId;

    private LongFilter stateId;

    private LongFilter cityId;

    private Boolean distinct;

    public ProductAvailabilityCriteria() {}

    public ProductAvailabilityCriteria(ProductAvailabilityCriteria other) {
        this.id = other.id == null ? null : other.id.copy();
        this.isAvailable = other.isAvailable == null ? null : other.isAvailable.copy();
        this.availableFromDate = other.availableFromDate == null ? null : other.availableFromDate.copy();
        this.availableToDate = other.availableToDate == null ? null : other.availableToDate.copy();
        this.isShippingAllowed = other.isShippingAllowed == null ? null : other.isShippingAllowed.copy();
        this.isCodAllowed = other.isCodAllowed == null ? null : other.isCodAllowed.copy();
        this.deliveryTime = other.deliveryTime == null ? null : other.deliveryTime.copy();
        this.shippingCost = other.shippingCost == null ? null : other.shippingCost.copy();
        this.freeShippingThreshold = other.freeShippingThreshold == null ? null : other.freeShippingThreshold.copy();
        this.taxRate = other.taxRate == null ? null : other.taxRate.copy();
        this.customDuty = other.customDuty == null ? null : other.customDuty.copy();
        this.importRestrictions = other.importRestrictions == null ? null : other.importRestrictions.copy();
        this.createdDate = other.createdDate == null ? null : other.createdDate.copy();
        this.modifiedDate = other.modifiedDate == null ? null : other.modifiedDate.copy();
        this.variantId = other.variantId == null ? null : other.variantId.copy();
        this.createdById = other.createdById == null ? null : other.createdById.copy();
        this.modifiedById = other.modifiedById == null ? null : other.modifiedById.copy();
        this.productId = other.productId == null ? null : other.productId.copy();
        this.countryId = other.countryId == null ? null : other.countryId.copy();
        this.stateId = other.stateId == null ? null : other.stateId.copy();
        this.cityId = other.cityId == null ? null : other.cityId.copy();
        this.distinct = other.distinct;
    }

    @Override
    public ProductAvailabilityCriteria copy() {
        return new ProductAvailabilityCriteria(this);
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

    public BooleanFilter getIsAvailable() {
        return isAvailable;
    }

    public BooleanFilter isAvailable() {
        if (isAvailable == null) {
            isAvailable = new BooleanFilter();
        }
        return isAvailable;
    }

    public void setIsAvailable(BooleanFilter isAvailable) {
        this.isAvailable = isAvailable;
    }

    public InstantFilter getAvailableFromDate() {
        return availableFromDate;
    }

    public InstantFilter availableFromDate() {
        if (availableFromDate == null) {
            availableFromDate = new InstantFilter();
        }
        return availableFromDate;
    }

    public void setAvailableFromDate(InstantFilter availableFromDate) {
        this.availableFromDate = availableFromDate;
    }

    public InstantFilter getAvailableToDate() {
        return availableToDate;
    }

    public InstantFilter availableToDate() {
        if (availableToDate == null) {
            availableToDate = new InstantFilter();
        }
        return availableToDate;
    }

    public void setAvailableToDate(InstantFilter availableToDate) {
        this.availableToDate = availableToDate;
    }

    public BooleanFilter getIsShippingAllowed() {
        return isShippingAllowed;
    }

    public BooleanFilter isShippingAllowed() {
        if (isShippingAllowed == null) {
            isShippingAllowed = new BooleanFilter();
        }
        return isShippingAllowed;
    }

    public void setIsShippingAllowed(BooleanFilter isShippingAllowed) {
        this.isShippingAllowed = isShippingAllowed;
    }

    public BooleanFilter getIsCodAllowed() {
        return isCodAllowed;
    }

    public BooleanFilter isCodAllowed() {
        if (isCodAllowed == null) {
            isCodAllowed = new BooleanFilter();
        }
        return isCodAllowed;
    }

    public void setIsCodAllowed(BooleanFilter isCodAllowed) {
        this.isCodAllowed = isCodAllowed;
    }

    public IntegerFilter getDeliveryTime() {
        return deliveryTime;
    }

    public IntegerFilter deliveryTime() {
        if (deliveryTime == null) {
            deliveryTime = new IntegerFilter();
        }
        return deliveryTime;
    }

    public void setDeliveryTime(IntegerFilter deliveryTime) {
        this.deliveryTime = deliveryTime;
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

    public BigDecimalFilter getFreeShippingThreshold() {
        return freeShippingThreshold;
    }

    public BigDecimalFilter freeShippingThreshold() {
        if (freeShippingThreshold == null) {
            freeShippingThreshold = new BigDecimalFilter();
        }
        return freeShippingThreshold;
    }

    public void setFreeShippingThreshold(BigDecimalFilter freeShippingThreshold) {
        this.freeShippingThreshold = freeShippingThreshold;
    }

    public DoubleFilter getTaxRate() {
        return taxRate;
    }

    public DoubleFilter taxRate() {
        if (taxRate == null) {
            taxRate = new DoubleFilter();
        }
        return taxRate;
    }

    public void setTaxRate(DoubleFilter taxRate) {
        this.taxRate = taxRate;
    }

    public DoubleFilter getCustomDuty() {
        return customDuty;
    }

    public DoubleFilter customDuty() {
        if (customDuty == null) {
            customDuty = new DoubleFilter();
        }
        return customDuty;
    }

    public void setCustomDuty(DoubleFilter customDuty) {
        this.customDuty = customDuty;
    }

    public StringFilter getImportRestrictions() {
        return importRestrictions;
    }

    public StringFilter importRestrictions() {
        if (importRestrictions == null) {
            importRestrictions = new StringFilter();
        }
        return importRestrictions;
    }

    public void setImportRestrictions(StringFilter importRestrictions) {
        this.importRestrictions = importRestrictions;
    }

    public InstantFilter getCreatedDate() {
        return createdDate;
    }

    public InstantFilter createdDate() {
        if (createdDate == null) {
            createdDate = new InstantFilter();
        }
        return createdDate;
    }

    public void setCreatedDate(InstantFilter createdDate) {
        this.createdDate = createdDate;
    }

    public InstantFilter getModifiedDate() {
        return modifiedDate;
    }

    public InstantFilter modifiedDate() {
        if (modifiedDate == null) {
            modifiedDate = new InstantFilter();
        }
        return modifiedDate;
    }

    public void setModifiedDate(InstantFilter modifiedDate) {
        this.modifiedDate = modifiedDate;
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

    public LongFilter getCreatedById() {
        return createdById;
    }

    public LongFilter createdById() {
        if (createdById == null) {
            createdById = new LongFilter();
        }
        return createdById;
    }

    public void setCreatedById(LongFilter createdById) {
        this.createdById = createdById;
    }

    public LongFilter getModifiedById() {
        return modifiedById;
    }

    public LongFilter modifiedById() {
        if (modifiedById == null) {
            modifiedById = new LongFilter();
        }
        return modifiedById;
    }

    public void setModifiedById(LongFilter modifiedById) {
        this.modifiedById = modifiedById;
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

    public LongFilter getCountryId() {
        return countryId;
    }

    public LongFilter countryId() {
        if (countryId == null) {
            countryId = new LongFilter();
        }
        return countryId;
    }

    public void setCountryId(LongFilter countryId) {
        this.countryId = countryId;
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
        final ProductAvailabilityCriteria that = (ProductAvailabilityCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(isAvailable, that.isAvailable) &&
            Objects.equals(availableFromDate, that.availableFromDate) &&
            Objects.equals(availableToDate, that.availableToDate) &&
            Objects.equals(isShippingAllowed, that.isShippingAllowed) &&
            Objects.equals(isCodAllowed, that.isCodAllowed) &&
            Objects.equals(deliveryTime, that.deliveryTime) &&
            Objects.equals(shippingCost, that.shippingCost) &&
            Objects.equals(freeShippingThreshold, that.freeShippingThreshold) &&
            Objects.equals(taxRate, that.taxRate) &&
            Objects.equals(customDuty, that.customDuty) &&
            Objects.equals(importRestrictions, that.importRestrictions) &&
            Objects.equals(createdDate, that.createdDate) &&
            Objects.equals(modifiedDate, that.modifiedDate) &&
            Objects.equals(variantId, that.variantId) &&
            Objects.equals(createdById, that.createdById) &&
            Objects.equals(modifiedById, that.modifiedById) &&
            Objects.equals(productId, that.productId) &&
            Objects.equals(countryId, that.countryId) &&
            Objects.equals(stateId, that.stateId) &&
            Objects.equals(cityId, that.cityId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            isAvailable,
            availableFromDate,
            availableToDate,
            isShippingAllowed,
            isCodAllowed,
            deliveryTime,
            shippingCost,
            freeShippingThreshold,
            taxRate,
            customDuty,
            importRestrictions,
            createdDate,
            modifiedDate,
            variantId,
            createdById,
            modifiedById,
            productId,
            countryId,
            stateId,
            cityId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ProductAvailabilityCriteria{" +
            (id != null ? "id=" + id + ", " : "") +
            (isAvailable != null ? "isAvailable=" + isAvailable + ", " : "") +
            (availableFromDate != null ? "availableFromDate=" + availableFromDate + ", " : "") +
            (availableToDate != null ? "availableToDate=" + availableToDate + ", " : "") +
            (isShippingAllowed != null ? "isShippingAllowed=" + isShippingAllowed + ", " : "") +
            (isCodAllowed != null ? "isCodAllowed=" + isCodAllowed + ", " : "") +
            (deliveryTime != null ? "deliveryTime=" + deliveryTime + ", " : "") +
            (shippingCost != null ? "shippingCost=" + shippingCost + ", " : "") +
            (freeShippingThreshold != null ? "freeShippingThreshold=" + freeShippingThreshold + ", " : "") +
            (taxRate != null ? "taxRate=" + taxRate + ", " : "") +
            (customDuty != null ? "customDuty=" + customDuty + ", " : "") +
            (importRestrictions != null ? "importRestrictions=" + importRestrictions + ", " : "") +
            (createdDate != null ? "createdDate=" + createdDate + ", " : "") +
            (modifiedDate != null ? "modifiedDate=" + modifiedDate + ", " : "") +
            (variantId != null ? "variantId=" + variantId + ", " : "") +
            (createdById != null ? "createdById=" + createdById + ", " : "") +
            (modifiedById != null ? "modifiedById=" + modifiedById + ", " : "") +
            (productId != null ? "productId=" + productId + ", " : "") +
            (countryId != null ? "countryId=" + countryId + ", " : "") +
            (stateId != null ? "stateId=" + stateId + ", " : "") +
            (cityId != null ? "cityId=" + cityId + ", " : "") +
            (distinct != null ? "distinct=" + distinct + ", " : "") +
            "}";
    }
}
