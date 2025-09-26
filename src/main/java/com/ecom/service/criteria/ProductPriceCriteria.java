package com.ecom.service.criteria;

import com.ecom.domain.enumeration.PriceType;
import com.ecom.domain.enumeration.StockStatus;
import java.io.Serializable;
import java.util.Objects;
import org.springdoc.api.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.ecom.domain.ProductPrice} entity. This class is used
 *         return Objects.equals(id, that.id) &&
            Objects.equals(basePrice, that.basePrice) &&
            Objects.equals(salePrice, that.salePrice) &&
            Objects.equals(isAvailable, that.isAvailable) &&
            Objects.equals(availableFromDate, that.availableFromDate) &&
            Objects.equals(availableToDate, that.availableToDate) &&
            Objects.equals(priceType, that.priceType) &&k com.ecom.web.rest.ProductPriceResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /product-prices?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ProductPriceCriteria implements Serializable, Criteria {

    /**
     * Class for filtering PriceType
     */
    public static class PriceTypeFilter extends Filter<PriceType> {

        public PriceTypeFilter() {}

        public PriceTypeFilter(PriceTypeFilter filter) {
            super(filter);
        }

        @Override
        public PriceTypeFilter copy() {
            return new PriceTypeFilter(this);
        }
    }

    /**
     * Class for filtering StockStatus
     */
    public static class StockStatusFilter extends Filter<StockStatus> {

        public StockStatusFilter() {}

        public StockStatusFilter(StockStatusFilter filter) {
            super(filter);
        }

        @Override
        public StockStatusFilter copy() {
            return new StockStatusFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private BigDecimalFilter basePrice;

    private BigDecimalFilter salePrice;

    private BooleanFilter isAvailable;

    private InstantFilter availableFromDate;

    private InstantFilter availableToDate;

    private PriceTypeFilter priceType;

    private StockStatusFilter stockStatus;

    private IntegerFilter minimumQuantity;

    private IntegerFilter maximumQuantity;

    private InstantFilter createdDate;

    private InstantFilter modifiedDate;

    private LongFilter variantId;

    private LongFilter createdById;

    private LongFilter modifiedById;

    private LongFilter productId;

    private LongFilter countryId;

    private LongFilter stateId;

    private Boolean distinct;

    public ProductPriceCriteria() {}

    public ProductPriceCriteria(ProductPriceCriteria other) {
        this.id = other.id == null ? null : other.id.copy();
        this.basePrice = other.basePrice == null ? null : other.basePrice.copy();
        this.salePrice = other.salePrice == null ? null : other.salePrice.copy();
        this.isAvailable = other.isAvailable == null ? null : other.isAvailable.copy();
        this.availableFromDate = other.availableFromDate == null ? null : other.availableFromDate.copy();
        this.availableToDate = other.availableToDate == null ? null : other.availableToDate.copy();
        this.priceType = other.priceType == null ? null : other.priceType.copy();
        this.stockStatus = other.stockStatus == null ? null : other.stockStatus.copy();
        this.minimumQuantity = other.minimumQuantity == null ? null : other.minimumQuantity.copy();
        this.maximumQuantity = other.maximumQuantity == null ? null : other.maximumQuantity.copy();
        this.createdDate = other.createdDate == null ? null : other.createdDate.copy();
        this.modifiedDate = other.modifiedDate == null ? null : other.modifiedDate.copy();
        this.variantId = other.variantId == null ? null : other.variantId.copy();
        this.createdById = other.createdById == null ? null : other.createdById.copy();
        this.modifiedById = other.modifiedById == null ? null : other.modifiedById.copy();
        this.productId = other.productId == null ? null : other.productId.copy();
        this.countryId = other.countryId == null ? null : other.countryId.copy();
        this.stateId = other.stateId == null ? null : other.stateId.copy();
        this.distinct = other.distinct;
    }

    @Override
    public ProductPriceCriteria copy() {
        return new ProductPriceCriteria(this);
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

    public BigDecimalFilter getBasePrice() {
        return basePrice;
    }

    public BigDecimalFilter basePrice() {
        if (basePrice == null) {
            basePrice = new BigDecimalFilter();
        }
        return basePrice;
    }

    public void setBasePrice(BigDecimalFilter basePrice) {
        this.basePrice = basePrice;
    }

    public BigDecimalFilter getSalePrice() {
        return salePrice;
    }

    public BigDecimalFilter salePrice() {
        if (salePrice == null) {
            salePrice = new BigDecimalFilter();
        }
        return salePrice;
    }

    public void setSalePrice(BigDecimalFilter salePrice) {
        this.salePrice = salePrice;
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

    public PriceTypeFilter getPriceType() {
        return priceType;
    }

    public PriceTypeFilter priceType() {
        if (priceType == null) {
            priceType = new PriceTypeFilter();
        }
        return priceType;
    }

    public void setPriceType(PriceTypeFilter priceType) {
        this.priceType = priceType;
    }

    public StockStatusFilter getStockStatus() {
        return stockStatus;
    }

    public StockStatusFilter stockStatus() {
        if (stockStatus == null) {
            stockStatus = new StockStatusFilter();
        }
        return stockStatus;
    }

    public void setStockStatus(StockStatusFilter stockStatus) {
        this.stockStatus = stockStatus;
    }

    public IntegerFilter getMinimumQuantity() {
        return minimumQuantity;
    }

    public IntegerFilter minimumQuantity() {
        if (minimumQuantity == null) {
            minimumQuantity = new IntegerFilter();
        }
        return minimumQuantity;
    }

    public void setMinimumQuantity(IntegerFilter minimumQuantity) {
        this.minimumQuantity = minimumQuantity;
    }

    public IntegerFilter getMaximumQuantity() {
        return maximumQuantity;
    }

    public IntegerFilter maximumQuantity() {
        if (maximumQuantity == null) {
            maximumQuantity = new IntegerFilter();
        }
        return maximumQuantity;
    }

    public void setMaximumQuantity(IntegerFilter maximumQuantity) {
        this.maximumQuantity = maximumQuantity;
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
        final ProductPriceCriteria that = (ProductPriceCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(basePrice, that.basePrice) &&
            Objects.equals(salePrice, that.salePrice) &&
            Objects.equals(isAvailable, that.isAvailable) &&
            Objects.equals(availableFromDate, that.availableFromDate) &&
            Objects.equals(availableToDate, that.availableToDate) &&
            Objects.equals(priceType, that.priceType) &&
            Objects.equals(stockStatus, that.stockStatus) &&
            Objects.equals(minimumQuantity, that.minimumQuantity) &&
            Objects.equals(maximumQuantity, that.maximumQuantity) &&
            Objects.equals(createdDate, that.createdDate) &&
            Objects.equals(modifiedDate, that.modifiedDate) &&
            Objects.equals(variantId, that.variantId) &&
            Objects.equals(createdById, that.createdById) &&
            Objects.equals(modifiedById, that.modifiedById) &&
            Objects.equals(productId, that.productId) &&
            Objects.equals(countryId, that.countryId) &&
            Objects.equals(stateId, that.stateId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            basePrice,
            salePrice,
            isAvailable,
            availableFromDate,
            availableToDate,
            priceType,
            stockStatus,
            minimumQuantity,
            maximumQuantity,
            createdDate,
            modifiedDate,
            variantId,
            createdById,
            modifiedById,
            productId,
            countryId,
            stateId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ProductPriceCriteria{" +
            (id != null ? "id=" + id + ", " : "") +
            (basePrice != null ? "basePrice=" + basePrice + ", " : "") +
            (salePrice != null ? "salePrice=" + salePrice + ", " : "") +
            (isAvailable != null ? "isAvailable=" + isAvailable + ", " : "") +
            (availableFromDate != null ? "availableFromDate=" + availableFromDate + ", " : "") +
            (availableToDate != null ? "availableToDate=" + availableToDate + ", " : "") +
            (priceType != null ? "priceType=" + priceType + ", " : "") +
            (stockStatus != null ? "stockStatus=" + stockStatus + ", " : "") +
            (minimumQuantity != null ? "minimumQuantity=" + minimumQuantity + ", " : "") +
            (maximumQuantity != null ? "maximumQuantity=" + maximumQuantity + ", " : "") +
            (createdDate != null ? "createdDate=" + createdDate + ", " : "") +
            (modifiedDate != null ? "modifiedDate=" + modifiedDate + ", " : "") +
            (variantId != null ? "variantId=" + variantId + ", " : "") +
            (createdById != null ? "createdById=" + createdById + ", " : "") +
            (modifiedById != null ? "modifiedById=" + modifiedById + ", " : "") +
            (productId != null ? "productId=" + productId + ", " : "") +
            (countryId != null ? "countryId=" + countryId + ", " : "") +
            (stateId != null ? "stateId=" + stateId + ", " : "") +
            (distinct != null ? "distinct=" + distinct + ", " : "") +
            "}";
    }
}
