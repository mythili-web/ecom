package com.ecom.service.criteria;

import com.ecom.domain.enumeration.ProductVisibility;
import com.ecom.domain.enumeration.StockStatus;
import java.io.Serializable;
import java.util.Objects;
import org.springdoc.api.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.ecom.domain.Product} entity. This class is used
 * in {@link com.ecom.web.rest.ProductResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /products?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ProductCriteria implements Serializable, Criteria {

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

    /**
     * Class for filtering ProductVisibility
     */
    public static class ProductVisibilityFilter extends Filter<ProductVisibility> {

        public ProductVisibilityFilter() {}

        public ProductVisibilityFilter(ProductVisibilityFilter filter) {
            super(filter);
        }

        @Override
        public ProductVisibilityFilter copy() {
            return new ProductVisibilityFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter name;

    private StringFilter shortDescription;

    private StringFilter sku;

    private StringFilter barcode;

    private BigDecimalFilter price;

    private BigDecimalFilter discountPrice;

    private DoubleFilter weight;

    private StringFilter dimensions;

    private BooleanFilter isActive;

    private BooleanFilter isFeatured;

    private BooleanFilter isDigital;

    private BooleanFilter isVirtual;

    private BooleanFilter allowBackorder;

    private BooleanFilter trackQuantity;

    private IntegerFilter minimumQuantity;

    private IntegerFilter maximumQuantity;

    private StockStatusFilter stockStatus;

    private ProductVisibilityFilter visibility;

    private StringFilter metaTitle;

    private StringFilter metaDescription;

    private StringFilter metaKeywords;

    private StringFilter tags;

    private DoubleFilter averageRating;

    private IntegerFilter totalReviews;

    private IntegerFilter totalSales;

    private InstantFilter createdDate;

    private InstantFilter modifiedDate;

    private LongFilter mediaId;

    private LongFilter variantsId;

    private LongFilter attributesId;

    private LongFilter inventoriesId;

    private LongFilter pricesId;

    private LongFilter availabilitiesId;

    private LongFilter regionalInventoriesId;

    private LongFilter reviewsId;

    private LongFilter cartItemsId;

    private LongFilter wishlistItemsId;

    private LongFilter supportTicketsId;

    private LongFilter createdById;

    private LongFilter modifiedById;

    private LongFilter categoryId;

    private LongFilter vendorId;

    private Boolean distinct;

    public ProductCriteria() {}

    public ProductCriteria(ProductCriteria other) {
        this.id = other.id == null ? null : other.id.copy();
        this.name = other.name == null ? null : other.name.copy();
        this.shortDescription = other.shortDescription == null ? null : other.shortDescription.copy();
        this.sku = other.sku == null ? null : other.sku.copy();
        this.barcode = other.barcode == null ? null : other.barcode.copy();
        this.price = other.price == null ? null : other.price.copy();
        this.discountPrice = other.discountPrice == null ? null : other.discountPrice.copy();
        this.weight = other.weight == null ? null : other.weight.copy();
        this.dimensions = other.dimensions == null ? null : other.dimensions.copy();
        this.isActive = other.isActive == null ? null : other.isActive.copy();
        this.isFeatured = other.isFeatured == null ? null : other.isFeatured.copy();
        this.isDigital = other.isDigital == null ? null : other.isDigital.copy();
        this.isVirtual = other.isVirtual == null ? null : other.isVirtual.copy();
        this.allowBackorder = other.allowBackorder == null ? null : other.allowBackorder.copy();
        this.trackQuantity = other.trackQuantity == null ? null : other.trackQuantity.copy();
        this.minimumQuantity = other.minimumQuantity == null ? null : other.minimumQuantity.copy();
        this.maximumQuantity = other.maximumQuantity == null ? null : other.maximumQuantity.copy();
        this.stockStatus = other.stockStatus == null ? null : other.stockStatus.copy();
        this.visibility = other.visibility == null ? null : other.visibility.copy();
        this.metaTitle = other.metaTitle == null ? null : other.metaTitle.copy();
        this.metaDescription = other.metaDescription == null ? null : other.metaDescription.copy();
        this.metaKeywords = other.metaKeywords == null ? null : other.metaKeywords.copy();
        this.tags = other.tags == null ? null : other.tags.copy();
        this.averageRating = other.averageRating == null ? null : other.averageRating.copy();
        this.totalReviews = other.totalReviews == null ? null : other.totalReviews.copy();
        this.totalSales = other.totalSales == null ? null : other.totalSales.copy();
        this.createdDate = other.createdDate == null ? null : other.createdDate.copy();
        this.modifiedDate = other.modifiedDate == null ? null : other.modifiedDate.copy();
        this.mediaId = other.mediaId == null ? null : other.mediaId.copy();
        this.variantsId = other.variantsId == null ? null : other.variantsId.copy();
        this.attributesId = other.attributesId == null ? null : other.attributesId.copy();
        this.inventoriesId = other.inventoriesId == null ? null : other.inventoriesId.copy();
        this.pricesId = other.pricesId == null ? null : other.pricesId.copy();
        this.availabilitiesId = other.availabilitiesId == null ? null : other.availabilitiesId.copy();
        this.regionalInventoriesId = other.regionalInventoriesId == null ? null : other.regionalInventoriesId.copy();
        this.reviewsId = other.reviewsId == null ? null : other.reviewsId.copy();
        this.cartItemsId = other.cartItemsId == null ? null : other.cartItemsId.copy();
        this.wishlistItemsId = other.wishlistItemsId == null ? null : other.wishlistItemsId.copy();
        this.supportTicketsId = other.supportTicketsId == null ? null : other.supportTicketsId.copy();
        this.createdById = other.createdById == null ? null : other.createdById.copy();
        this.modifiedById = other.modifiedById == null ? null : other.modifiedById.copy();
        this.categoryId = other.categoryId == null ? null : other.categoryId.copy();
        this.vendorId = other.vendorId == null ? null : other.vendorId.copy();
        this.distinct = other.distinct;
    }

    @Override
    public ProductCriteria copy() {
        return new ProductCriteria(this);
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

    public StringFilter getName() {
        return name;
    }

    public StringFilter name() {
        if (name == null) {
            name = new StringFilter();
        }
        return name;
    }

    public void setName(StringFilter name) {
        this.name = name;
    }

    public StringFilter getShortDescription() {
        return shortDescription;
    }

    public StringFilter shortDescription() {
        if (shortDescription == null) {
            shortDescription = new StringFilter();
        }
        return shortDescription;
    }

    public void setShortDescription(StringFilter shortDescription) {
        this.shortDescription = shortDescription;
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

    public StringFilter getBarcode() {
        return barcode;
    }

    public StringFilter barcode() {
        if (barcode == null) {
            barcode = new StringFilter();
        }
        return barcode;
    }

    public void setBarcode(StringFilter barcode) {
        this.barcode = barcode;
    }

    public BigDecimalFilter getPrice() {
        return price;
    }

    public BigDecimalFilter price() {
        if (price == null) {
            price = new BigDecimalFilter();
        }
        return price;
    }

    public void setPrice(BigDecimalFilter price) {
        this.price = price;
    }

    public BigDecimalFilter getDiscountPrice() {
        return discountPrice;
    }

    public BigDecimalFilter discountPrice() {
        if (discountPrice == null) {
            discountPrice = new BigDecimalFilter();
        }
        return discountPrice;
    }

    public void setDiscountPrice(BigDecimalFilter discountPrice) {
        this.discountPrice = discountPrice;
    }

    public DoubleFilter getWeight() {
        return weight;
    }

    public DoubleFilter weight() {
        if (weight == null) {
            weight = new DoubleFilter();
        }
        return weight;
    }

    public void setWeight(DoubleFilter weight) {
        this.weight = weight;
    }

    public StringFilter getDimensions() {
        return dimensions;
    }

    public StringFilter dimensions() {
        if (dimensions == null) {
            dimensions = new StringFilter();
        }
        return dimensions;
    }

    public void setDimensions(StringFilter dimensions) {
        this.dimensions = dimensions;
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

    public BooleanFilter getIsFeatured() {
        return isFeatured;
    }

    public BooleanFilter isFeatured() {
        if (isFeatured == null) {
            isFeatured = new BooleanFilter();
        }
        return isFeatured;
    }

    public void setIsFeatured(BooleanFilter isFeatured) {
        this.isFeatured = isFeatured;
    }

    public BooleanFilter getIsDigital() {
        return isDigital;
    }

    public BooleanFilter isDigital() {
        if (isDigital == null) {
            isDigital = new BooleanFilter();
        }
        return isDigital;
    }

    public void setIsDigital(BooleanFilter isDigital) {
        this.isDigital = isDigital;
    }

    public BooleanFilter getIsVirtual() {
        return isVirtual;
    }

    public BooleanFilter isVirtual() {
        if (isVirtual == null) {
            isVirtual = new BooleanFilter();
        }
        return isVirtual;
    }

    public void setIsVirtual(BooleanFilter isVirtual) {
        this.isVirtual = isVirtual;
    }

    public BooleanFilter getAllowBackorder() {
        return allowBackorder;
    }

    public BooleanFilter allowBackorder() {
        if (allowBackorder == null) {
            allowBackorder = new BooleanFilter();
        }
        return allowBackorder;
    }

    public void setAllowBackorder(BooleanFilter allowBackorder) {
        this.allowBackorder = allowBackorder;
    }

    public BooleanFilter getTrackQuantity() {
        return trackQuantity;
    }

    public BooleanFilter trackQuantity() {
        if (trackQuantity == null) {
            trackQuantity = new BooleanFilter();
        }
        return trackQuantity;
    }

    public void setTrackQuantity(BooleanFilter trackQuantity) {
        this.trackQuantity = trackQuantity;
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

    public ProductVisibilityFilter getVisibility() {
        return visibility;
    }

    public ProductVisibilityFilter visibility() {
        if (visibility == null) {
            visibility = new ProductVisibilityFilter();
        }
        return visibility;
    }

    public void setVisibility(ProductVisibilityFilter visibility) {
        this.visibility = visibility;
    }

    public StringFilter getMetaTitle() {
        return metaTitle;
    }

    public StringFilter metaTitle() {
        if (metaTitle == null) {
            metaTitle = new StringFilter();
        }
        return metaTitle;
    }

    public void setMetaTitle(StringFilter metaTitle) {
        this.metaTitle = metaTitle;
    }

    public StringFilter getMetaDescription() {
        return metaDescription;
    }

    public StringFilter metaDescription() {
        if (metaDescription == null) {
            metaDescription = new StringFilter();
        }
        return metaDescription;
    }

    public void setMetaDescription(StringFilter metaDescription) {
        this.metaDescription = metaDescription;
    }

    public StringFilter getMetaKeywords() {
        return metaKeywords;
    }

    public StringFilter metaKeywords() {
        if (metaKeywords == null) {
            metaKeywords = new StringFilter();
        }
        return metaKeywords;
    }

    public void setMetaKeywords(StringFilter metaKeywords) {
        this.metaKeywords = metaKeywords;
    }

    public StringFilter getTags() {
        return tags;
    }

    public StringFilter tags() {
        if (tags == null) {
            tags = new StringFilter();
        }
        return tags;
    }

    public void setTags(StringFilter tags) {
        this.tags = tags;
    }

    public DoubleFilter getAverageRating() {
        return averageRating;
    }

    public DoubleFilter averageRating() {
        if (averageRating == null) {
            averageRating = new DoubleFilter();
        }
        return averageRating;
    }

    public void setAverageRating(DoubleFilter averageRating) {
        this.averageRating = averageRating;
    }

    public IntegerFilter getTotalReviews() {
        return totalReviews;
    }

    public IntegerFilter totalReviews() {
        if (totalReviews == null) {
            totalReviews = new IntegerFilter();
        }
        return totalReviews;
    }

    public void setTotalReviews(IntegerFilter totalReviews) {
        this.totalReviews = totalReviews;
    }

    public IntegerFilter getTotalSales() {
        return totalSales;
    }

    public IntegerFilter totalSales() {
        if (totalSales == null) {
            totalSales = new IntegerFilter();
        }
        return totalSales;
    }

    public void setTotalSales(IntegerFilter totalSales) {
        this.totalSales = totalSales;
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

    public LongFilter getMediaId() {
        return mediaId;
    }

    public LongFilter mediaId() {
        if (mediaId == null) {
            mediaId = new LongFilter();
        }
        return mediaId;
    }

    public void setMediaId(LongFilter mediaId) {
        this.mediaId = mediaId;
    }

    public LongFilter getVariantsId() {
        return variantsId;
    }

    public LongFilter variantsId() {
        if (variantsId == null) {
            variantsId = new LongFilter();
        }
        return variantsId;
    }

    public void setVariantsId(LongFilter variantsId) {
        this.variantsId = variantsId;
    }

    public LongFilter getAttributesId() {
        return attributesId;
    }

    public LongFilter attributesId() {
        if (attributesId == null) {
            attributesId = new LongFilter();
        }
        return attributesId;
    }

    public void setAttributesId(LongFilter attributesId) {
        this.attributesId = attributesId;
    }

    public LongFilter getInventoriesId() {
        return inventoriesId;
    }

    public LongFilter inventoriesId() {
        if (inventoriesId == null) {
            inventoriesId = new LongFilter();
        }
        return inventoriesId;
    }

    public void setInventoriesId(LongFilter inventoriesId) {
        this.inventoriesId = inventoriesId;
    }

    public LongFilter getPricesId() {
        return pricesId;
    }

    public LongFilter pricesId() {
        if (pricesId == null) {
            pricesId = new LongFilter();
        }
        return pricesId;
    }

    public void setPricesId(LongFilter pricesId) {
        this.pricesId = pricesId;
    }

    public LongFilter getAvailabilitiesId() {
        return availabilitiesId;
    }

    public LongFilter availabilitiesId() {
        if (availabilitiesId == null) {
            availabilitiesId = new LongFilter();
        }
        return availabilitiesId;
    }

    public void setAvailabilitiesId(LongFilter availabilitiesId) {
        this.availabilitiesId = availabilitiesId;
    }

    public LongFilter getRegionalInventoriesId() {
        return regionalInventoriesId;
    }

    public LongFilter regionalInventoriesId() {
        if (regionalInventoriesId == null) {
            regionalInventoriesId = new LongFilter();
        }
        return regionalInventoriesId;
    }

    public void setRegionalInventoriesId(LongFilter regionalInventoriesId) {
        this.regionalInventoriesId = regionalInventoriesId;
    }

    public LongFilter getReviewsId() {
        return reviewsId;
    }

    public LongFilter reviewsId() {
        if (reviewsId == null) {
            reviewsId = new LongFilter();
        }
        return reviewsId;
    }

    public void setReviewsId(LongFilter reviewsId) {
        this.reviewsId = reviewsId;
    }

    public LongFilter getCartItemsId() {
        return cartItemsId;
    }

    public LongFilter cartItemsId() {
        if (cartItemsId == null) {
            cartItemsId = new LongFilter();
        }
        return cartItemsId;
    }

    public void setCartItemsId(LongFilter cartItemsId) {
        this.cartItemsId = cartItemsId;
    }

    public LongFilter getWishlistItemsId() {
        return wishlistItemsId;
    }

    public LongFilter wishlistItemsId() {
        if (wishlistItemsId == null) {
            wishlistItemsId = new LongFilter();
        }
        return wishlistItemsId;
    }

    public void setWishlistItemsId(LongFilter wishlistItemsId) {
        this.wishlistItemsId = wishlistItemsId;
    }

    public LongFilter getSupportTicketsId() {
        return supportTicketsId;
    }

    public LongFilter supportTicketsId() {
        if (supportTicketsId == null) {
            supportTicketsId = new LongFilter();
        }
        return supportTicketsId;
    }

    public void setSupportTicketsId(LongFilter supportTicketsId) {
        this.supportTicketsId = supportTicketsId;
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

    public LongFilter getCategoryId() {
        return categoryId;
    }

    public LongFilter categoryId() {
        if (categoryId == null) {
            categoryId = new LongFilter();
        }
        return categoryId;
    }

    public void setCategoryId(LongFilter categoryId) {
        this.categoryId = categoryId;
    }

    public LongFilter getVendorId() {
        return vendorId;
    }

    public LongFilter vendorId() {
        if (vendorId == null) {
            vendorId = new LongFilter();
        }
        return vendorId;
    }

    public void setVendorId(LongFilter vendorId) {
        this.vendorId = vendorId;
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
        final ProductCriteria that = (ProductCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(name, that.name) &&
            Objects.equals(shortDescription, that.shortDescription) &&
            Objects.equals(sku, that.sku) &&
            Objects.equals(barcode, that.barcode) &&
            Objects.equals(price, that.price) &&
            Objects.equals(discountPrice, that.discountPrice) &&
            Objects.equals(weight, that.weight) &&
            Objects.equals(dimensions, that.dimensions) &&
            Objects.equals(isActive, that.isActive) &&
            Objects.equals(isFeatured, that.isFeatured) &&
            Objects.equals(isDigital, that.isDigital) &&
            Objects.equals(isVirtual, that.isVirtual) &&
            Objects.equals(allowBackorder, that.allowBackorder) &&
            Objects.equals(trackQuantity, that.trackQuantity) &&
            Objects.equals(minimumQuantity, that.minimumQuantity) &&
            Objects.equals(maximumQuantity, that.maximumQuantity) &&
            Objects.equals(stockStatus, that.stockStatus) &&
            Objects.equals(visibility, that.visibility) &&
            Objects.equals(metaTitle, that.metaTitle) &&
            Objects.equals(metaDescription, that.metaDescription) &&
            Objects.equals(metaKeywords, that.metaKeywords) &&
            Objects.equals(tags, that.tags) &&
            Objects.equals(averageRating, that.averageRating) &&
            Objects.equals(totalReviews, that.totalReviews) &&
            Objects.equals(totalSales, that.totalSales) &&
            Objects.equals(createdDate, that.createdDate) &&
            Objects.equals(modifiedDate, that.modifiedDate) &&
            Objects.equals(mediaId, that.mediaId) &&
            Objects.equals(variantsId, that.variantsId) &&
            Objects.equals(attributesId, that.attributesId) &&
            Objects.equals(inventoriesId, that.inventoriesId) &&
            Objects.equals(pricesId, that.pricesId) &&
            Objects.equals(availabilitiesId, that.availabilitiesId) &&
            Objects.equals(regionalInventoriesId, that.regionalInventoriesId) &&
            Objects.equals(reviewsId, that.reviewsId) &&
            Objects.equals(cartItemsId, that.cartItemsId) &&
            Objects.equals(wishlistItemsId, that.wishlistItemsId) &&
            Objects.equals(supportTicketsId, that.supportTicketsId) &&
            Objects.equals(createdById, that.createdById) &&
            Objects.equals(modifiedById, that.modifiedById) &&
            Objects.equals(categoryId, that.categoryId) &&
            Objects.equals(vendorId, that.vendorId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            name,
            shortDescription,
            sku,
            barcode,
            price,
            discountPrice,
            weight,
            dimensions,
            isActive,
            isFeatured,
            isDigital,
            isVirtual,
            allowBackorder,
            trackQuantity,
            minimumQuantity,
            maximumQuantity,
            stockStatus,
            visibility,
            metaTitle,
            metaDescription,
            metaKeywords,
            tags,
            averageRating,
            totalReviews,
            totalSales,
            createdDate,
            modifiedDate,
            mediaId,
            variantsId,
            attributesId,
            inventoriesId,
            pricesId,
            availabilitiesId,
            regionalInventoriesId,
            reviewsId,
            cartItemsId,
            wishlistItemsId,
            supportTicketsId,
            createdById,
            modifiedById,
            categoryId,
            vendorId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ProductCriteria{" +
            (id != null ? "id=" + id + ", " : "") +
            (name != null ? "name=" + name + ", " : "") +
            (shortDescription != null ? "shortDescription=" + shortDescription + ", " : "") +
            (sku != null ? "sku=" + sku + ", " : "") +
            (barcode != null ? "barcode=" + barcode + ", " : "") +
            (price != null ? "price=" + price + ", " : "") +
            (discountPrice != null ? "discountPrice=" + discountPrice + ", " : "") +
            (weight != null ? "weight=" + weight + ", " : "") +
            (dimensions != null ? "dimensions=" + dimensions + ", " : "") +
            (isActive != null ? "isActive=" + isActive + ", " : "") +
            (isFeatured != null ? "isFeatured=" + isFeatured + ", " : "") +
            (isDigital != null ? "isDigital=" + isDigital + ", " : "") +
            (isVirtual != null ? "isVirtual=" + isVirtual + ", " : "") +
            (allowBackorder != null ? "allowBackorder=" + allowBackorder + ", " : "") +
            (trackQuantity != null ? "trackQuantity=" + trackQuantity + ", " : "") +
            (minimumQuantity != null ? "minimumQuantity=" + minimumQuantity + ", " : "") +
            (maximumQuantity != null ? "maximumQuantity=" + maximumQuantity + ", " : "") +
            (stockStatus != null ? "stockStatus=" + stockStatus + ", " : "") +
            (visibility != null ? "visibility=" + visibility + ", " : "") +
            (metaTitle != null ? "metaTitle=" + metaTitle + ", " : "") +
            (metaDescription != null ? "metaDescription=" + metaDescription + ", " : "") +
            (metaKeywords != null ? "metaKeywords=" + metaKeywords + ", " : "") +
            (tags != null ? "tags=" + tags + ", " : "") +
            (averageRating != null ? "averageRating=" + averageRating + ", " : "") +
            (totalReviews != null ? "totalReviews=" + totalReviews + ", " : "") +
            (totalSales != null ? "totalSales=" + totalSales + ", " : "") +
            (createdDate != null ? "createdDate=" + createdDate + ", " : "") +
            (modifiedDate != null ? "modifiedDate=" + modifiedDate + ", " : "") +
            (mediaId != null ? "mediaId=" + mediaId + ", " : "") +
            (variantsId != null ? "variantsId=" + variantsId + ", " : "") +
            (attributesId != null ? "attributesId=" + attributesId + ", " : "") +
            (inventoriesId != null ? "inventoriesId=" + inventoriesId + ", " : "") +
            (pricesId != null ? "pricesId=" + pricesId + ", " : "") +
            (availabilitiesId != null ? "availabilitiesId=" + availabilitiesId + ", " : "") +
            (regionalInventoriesId != null ? "regionalInventoriesId=" + regionalInventoriesId + ", " : "") +
            (reviewsId != null ? "reviewsId=" + reviewsId + ", " : "") +
            (cartItemsId != null ? "cartItemsId=" + cartItemsId + ", " : "") +
            (wishlistItemsId != null ? "wishlistItemsId=" + wishlistItemsId + ", " : "") +
            (supportTicketsId != null ? "supportTicketsId=" + supportTicketsId + ", " : "") +
            (createdById != null ? "createdById=" + createdById + ", " : "") +
            (modifiedById != null ? "modifiedById=" + modifiedById + ", " : "") +
            (categoryId != null ? "categoryId=" + categoryId + ", " : "") +
            (vendorId != null ? "vendorId=" + vendorId + ", " : "") +
            (distinct != null ? "distinct=" + distinct + ", " : "") +
            "}";
    }
}
