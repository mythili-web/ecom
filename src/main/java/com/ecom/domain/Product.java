package com.ecom.domain;

import com.ecom.domain.enumeration.ProductVisibility;
import com.ecom.domain.enumeration.StockStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Type;

/**
 * A Product.
 */
@Entity
@Table(name = "product")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "product")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Product implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 200)
    @Column(name = "name", length = 200, nullable = false)
    private String name;

    @Lob
    @Type(type = "org.hibernate.type.TextType")
    @Column(name = "description")
    private String description;

    @Size(max = 500)
    @Column(name = "short_description", length = 500)
    private String shortDescription;

    @NotNull
    @Size(max = 50)
    @Column(name = "sku", length = 50, nullable = false, unique = true)
    private String sku;

    @Size(max = 50)
    @Column(name = "barcode", length = 50, unique = true)
    private String barcode;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "price", precision = 21, scale = 2, nullable = false)
    private BigDecimal price;

    @DecimalMin(value = "0")
    @Column(name = "discount_price", precision = 21, scale = 2)
    private BigDecimal discountPrice;

    @Column(name = "weight")
    private Double weight;

    @Size(max = 50)
    @Column(name = "dimensions", length = 50)
    private String dimensions;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "is_featured")
    private Boolean isFeatured;

    @Column(name = "is_digital")
    private Boolean isDigital;

    @Column(name = "is_virtual")
    private Boolean isVirtual;

    @Column(name = "allow_backorder")
    private Boolean allowBackorder;

    @Column(name = "track_quantity")
    private Boolean trackQuantity;

    @Min(value = 0)
    @Column(name = "minimum_quantity")
    private Integer minimumQuantity;

    @Min(value = 1)
    @Column(name = "maximum_quantity")
    private Integer maximumQuantity;

    @Enumerated(EnumType.STRING)
    @Column(name = "stock_status")
    private StockStatus stockStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "visibility")
    private ProductVisibility visibility;

    @Size(max = 160)
    @Column(name = "meta_title", length = 160)
    private String metaTitle;

    @Size(max = 320)
    @Column(name = "meta_description", length = 320)
    private String metaDescription;

    @Size(max = 500)
    @Column(name = "meta_keywords", length = 500)
    private String metaKeywords;

    @Column(name = "tags")
    private String tags;

    @DecimalMin(value = "0")
    @DecimalMax(value = "5")
    @Column(name = "average_rating")
    private Double averageRating;

    @Min(value = 0)
    @Column(name = "total_reviews")
    private Integer totalReviews;

    @Min(value = 0)
    @Column(name = "total_sales")
    private Integer totalSales;

    @NotNull
    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    @Column(name = "modified_date")
    private Instant modifiedDate;

    @OneToMany(mappedBy = "product")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "variantAssociations", "createdBy", "modifiedBy", "product" }, allowSetters = true)
    private Set<ProductMedia> media = new HashSet<>();

    @OneToMany(mappedBy = "product")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "mediaAssociations", "createdBy", "modifiedBy", "product" }, allowSetters = true)
    private Set<ProductVariant> variants = new HashSet<>();

    @OneToMany(mappedBy = "product")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "createdBy", "modifiedBy", "product" }, allowSetters = true)
    private Set<ProductAttribute> attributes = new HashSet<>();

    @OneToMany(mappedBy = "product")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "movements", "createdBy", "modifiedBy", "product" }, allowSetters = true)
    private Set<Inventory> inventories = new HashSet<>();

    @OneToMany(mappedBy = "product")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "variant", "createdBy", "modifiedBy", "product", "country", "state" }, allowSetters = true)
    private Set<ProductPrice> prices = new HashSet<>();

    @OneToMany(mappedBy = "product")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "variant", "createdBy", "modifiedBy", "product", "country", "state", "city" }, allowSetters = true)
    private Set<ProductAvailability> availabilities = new HashSet<>();

    @OneToMany(mappedBy = "product")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "variant", "product", "state", "city" }, allowSetters = true)
    private Set<RegionalInventory> regionalInventories = new HashSet<>();

    @OneToMany(mappedBy = "product")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "responses", "user", "order", "product" }, allowSetters = true)
    private Set<Review> reviews = new HashSet<>();

    @OneToMany(mappedBy = "product")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "variant", "product", "cart" }, allowSetters = true)
    private Set<CartItem> cartItems = new HashSet<>();

    @OneToMany(mappedBy = "product")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "variant", "product", "wishlist" }, allowSetters = true)
    private Set<WishlistItem> wishlistItems = new HashSet<>();

    @OneToMany(mappedBy = "product")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(
        value = { "messages", "escalations", "createdBy", "assignedAgent", "assignedTeam", "customer", "product", "order" },
        allowSetters = true
    )
    private Set<SupportTicket> supportTickets = new HashSet<>();

    @ManyToOne(optional = false)
    @NotNull
    private User createdBy;

    @ManyToOne
    private User modifiedBy;

    @ManyToOne
    @JsonIgnoreProperties(value = { "children", "products", "createdBy", "modifiedBy", "parent" }, allowSetters = true)
    private Category category;

    @ManyToOne
    @JsonIgnoreProperties(value = { "products", "addresses", "notifications" }, allowSetters = true)
    private Vendor vendor;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Product id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public Product name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return this.description;
    }

    public Product description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getShortDescription() {
        return this.shortDescription;
    }

    public Product shortDescription(String shortDescription) {
        this.setShortDescription(shortDescription);
        return this;
    }

    public void setShortDescription(String shortDescription) {
        this.shortDescription = shortDescription;
    }

    public String getSku() {
        return this.sku;
    }

    public Product sku(String sku) {
        this.setSku(sku);
        return this;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getBarcode() {
        return this.barcode;
    }

    public Product barcode(String barcode) {
        this.setBarcode(barcode);
        return this;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public BigDecimal getPrice() {
        return this.price;
    }

    public Product price(BigDecimal price) {
        this.setPrice(price);
        return this;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getDiscountPrice() {
        return this.discountPrice;
    }

    public Product discountPrice(BigDecimal discountPrice) {
        this.setDiscountPrice(discountPrice);
        return this;
    }

    public void setDiscountPrice(BigDecimal discountPrice) {
        this.discountPrice = discountPrice;
    }

    public Double getWeight() {
        return this.weight;
    }

    public Product weight(Double weight) {
        this.setWeight(weight);
        return this;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }

    public String getDimensions() {
        return this.dimensions;
    }

    public Product dimensions(String dimensions) {
        this.setDimensions(dimensions);
        return this;
    }

    public void setDimensions(String dimensions) {
        this.dimensions = dimensions;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public Product isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getIsFeatured() {
        return this.isFeatured;
    }

    public Product isFeatured(Boolean isFeatured) {
        this.setIsFeatured(isFeatured);
        return this;
    }

    public void setIsFeatured(Boolean isFeatured) {
        this.isFeatured = isFeatured;
    }

    public Boolean getIsDigital() {
        return this.isDigital;
    }

    public Product isDigital(Boolean isDigital) {
        this.setIsDigital(isDigital);
        return this;
    }

    public void setIsDigital(Boolean isDigital) {
        this.isDigital = isDigital;
    }

    public Boolean getIsVirtual() {
        return this.isVirtual;
    }

    public Product isVirtual(Boolean isVirtual) {
        this.setIsVirtual(isVirtual);
        return this;
    }

    public void setIsVirtual(Boolean isVirtual) {
        this.isVirtual = isVirtual;
    }

    public Boolean getAllowBackorder() {
        return this.allowBackorder;
    }

    public Product allowBackorder(Boolean allowBackorder) {
        this.setAllowBackorder(allowBackorder);
        return this;
    }

    public void setAllowBackorder(Boolean allowBackorder) {
        this.allowBackorder = allowBackorder;
    }

    public Boolean getTrackQuantity() {
        return this.trackQuantity;
    }

    public Product trackQuantity(Boolean trackQuantity) {
        this.setTrackQuantity(trackQuantity);
        return this;
    }

    public void setTrackQuantity(Boolean trackQuantity) {
        this.trackQuantity = trackQuantity;
    }

    public Integer getMinimumQuantity() {
        return this.minimumQuantity;
    }

    public Product minimumQuantity(Integer minimumQuantity) {
        this.setMinimumQuantity(minimumQuantity);
        return this;
    }

    public void setMinimumQuantity(Integer minimumQuantity) {
        this.minimumQuantity = minimumQuantity;
    }

    public Integer getMaximumQuantity() {
        return this.maximumQuantity;
    }

    public Product maximumQuantity(Integer maximumQuantity) {
        this.setMaximumQuantity(maximumQuantity);
        return this;
    }

    public void setMaximumQuantity(Integer maximumQuantity) {
        this.maximumQuantity = maximumQuantity;
    }

    public StockStatus getStockStatus() {
        return this.stockStatus;
    }

    public Product stockStatus(StockStatus stockStatus) {
        this.setStockStatus(stockStatus);
        return this;
    }

    public void setStockStatus(StockStatus stockStatus) {
        this.stockStatus = stockStatus;
    }

    public ProductVisibility getVisibility() {
        return this.visibility;
    }

    public Product visibility(ProductVisibility visibility) {
        this.setVisibility(visibility);
        return this;
    }

    public void setVisibility(ProductVisibility visibility) {
        this.visibility = visibility;
    }

    public String getMetaTitle() {
        return this.metaTitle;
    }

    public Product metaTitle(String metaTitle) {
        this.setMetaTitle(metaTitle);
        return this;
    }

    public void setMetaTitle(String metaTitle) {
        this.metaTitle = metaTitle;
    }

    public String getMetaDescription() {
        return this.metaDescription;
    }

    public Product metaDescription(String metaDescription) {
        this.setMetaDescription(metaDescription);
        return this;
    }

    public void setMetaDescription(String metaDescription) {
        this.metaDescription = metaDescription;
    }

    public String getMetaKeywords() {
        return this.metaKeywords;
    }

    public Product metaKeywords(String metaKeywords) {
        this.setMetaKeywords(metaKeywords);
        return this;
    }

    public void setMetaKeywords(String metaKeywords) {
        this.metaKeywords = metaKeywords;
    }

    public String getTags() {
        return this.tags;
    }

    public Product tags(String tags) {
        this.setTags(tags);
        return this;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public Double getAverageRating() {
        return this.averageRating;
    }

    public Product averageRating(Double averageRating) {
        this.setAverageRating(averageRating);
        return this;
    }

    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
    }

    public Integer getTotalReviews() {
        return this.totalReviews;
    }

    public Product totalReviews(Integer totalReviews) {
        this.setTotalReviews(totalReviews);
        return this;
    }

    public void setTotalReviews(Integer totalReviews) {
        this.totalReviews = totalReviews;
    }

    public Integer getTotalSales() {
        return this.totalSales;
    }

    public Product totalSales(Integer totalSales) {
        this.setTotalSales(totalSales);
        return this;
    }

    public void setTotalSales(Integer totalSales) {
        this.totalSales = totalSales;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public Product createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public Product modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public Set<ProductMedia> getMedia() {
        return this.media;
    }

    public void setMedia(Set<ProductMedia> productMedias) {
        if (this.media != null) {
            this.media.forEach(i -> i.setProduct(null));
        }
        if (productMedias != null) {
            productMedias.forEach(i -> i.setProduct(this));
        }
        this.media = productMedias;
    }

    public Product media(Set<ProductMedia> productMedias) {
        this.setMedia(productMedias);
        return this;
    }

    public Product addMedia(ProductMedia productMedia) {
        this.media.add(productMedia);
        productMedia.setProduct(this);
        return this;
    }

    public Product removeMedia(ProductMedia productMedia) {
        this.media.remove(productMedia);
        productMedia.setProduct(null);
        return this;
    }

    public Set<ProductVariant> getVariants() {
        return this.variants;
    }

    public void setVariants(Set<ProductVariant> productVariants) {
        if (this.variants != null) {
            this.variants.forEach(i -> i.setProduct(null));
        }
        if (productVariants != null) {
            productVariants.forEach(i -> i.setProduct(this));
        }
        this.variants = productVariants;
    }

    public Product variants(Set<ProductVariant> productVariants) {
        this.setVariants(productVariants);
        return this;
    }

    public Product addVariants(ProductVariant productVariant) {
        this.variants.add(productVariant);
        productVariant.setProduct(this);
        return this;
    }

    public Product removeVariants(ProductVariant productVariant) {
        this.variants.remove(productVariant);
        productVariant.setProduct(null);
        return this;
    }

    public Set<ProductAttribute> getAttributes() {
        return this.attributes;
    }

    public void setAttributes(Set<ProductAttribute> productAttributes) {
        if (this.attributes != null) {
            this.attributes.forEach(i -> i.setProduct(null));
        }
        if (productAttributes != null) {
            productAttributes.forEach(i -> i.setProduct(this));
        }
        this.attributes = productAttributes;
    }

    public Product attributes(Set<ProductAttribute> productAttributes) {
        this.setAttributes(productAttributes);
        return this;
    }

    public Product addAttributes(ProductAttribute productAttribute) {
        this.attributes.add(productAttribute);
        productAttribute.setProduct(this);
        return this;
    }

    public Product removeAttributes(ProductAttribute productAttribute) {
        this.attributes.remove(productAttribute);
        productAttribute.setProduct(null);
        return this;
    }

    public Set<Inventory> getInventories() {
        return this.inventories;
    }

    public void setInventories(Set<Inventory> inventories) {
        if (this.inventories != null) {
            this.inventories.forEach(i -> i.setProduct(null));
        }
        if (inventories != null) {
            inventories.forEach(i -> i.setProduct(this));
        }
        this.inventories = inventories;
    }

    public Product inventories(Set<Inventory> inventories) {
        this.setInventories(inventories);
        return this;
    }

    public Product addInventories(Inventory inventory) {
        this.inventories.add(inventory);
        inventory.setProduct(this);
        return this;
    }

    public Product removeInventories(Inventory inventory) {
        this.inventories.remove(inventory);
        inventory.setProduct(null);
        return this;
    }

    public Set<ProductPrice> getPrices() {
        return this.prices;
    }

    public void setPrices(Set<ProductPrice> productPrices) {
        if (this.prices != null) {
            this.prices.forEach(i -> i.setProduct(null));
        }
        if (productPrices != null) {
            productPrices.forEach(i -> i.setProduct(this));
        }
        this.prices = productPrices;
    }

    public Product prices(Set<ProductPrice> productPrices) {
        this.setPrices(productPrices);
        return this;
    }

    public Product addPrices(ProductPrice productPrice) {
        this.prices.add(productPrice);
        productPrice.setProduct(this);
        return this;
    }

    public Product removePrices(ProductPrice productPrice) {
        this.prices.remove(productPrice);
        productPrice.setProduct(null);
        return this;
    }

    public Set<ProductAvailability> getAvailabilities() {
        return this.availabilities;
    }

    public void setAvailabilities(Set<ProductAvailability> productAvailabilities) {
        if (this.availabilities != null) {
            this.availabilities.forEach(i -> i.setProduct(null));
        }
        if (productAvailabilities != null) {
            productAvailabilities.forEach(i -> i.setProduct(this));
        }
        this.availabilities = productAvailabilities;
    }

    public Product availabilities(Set<ProductAvailability> productAvailabilities) {
        this.setAvailabilities(productAvailabilities);
        return this;
    }

    public Product addAvailabilities(ProductAvailability productAvailability) {
        this.availabilities.add(productAvailability);
        productAvailability.setProduct(this);
        return this;
    }

    public Product removeAvailabilities(ProductAvailability productAvailability) {
        this.availabilities.remove(productAvailability);
        productAvailability.setProduct(null);
        return this;
    }

    public Set<RegionalInventory> getRegionalInventories() {
        return this.regionalInventories;
    }

    public void setRegionalInventories(Set<RegionalInventory> regionalInventories) {
        if (this.regionalInventories != null) {
            this.regionalInventories.forEach(i -> i.setProduct(null));
        }
        if (regionalInventories != null) {
            regionalInventories.forEach(i -> i.setProduct(this));
        }
        this.regionalInventories = regionalInventories;
    }

    public Product regionalInventories(Set<RegionalInventory> regionalInventories) {
        this.setRegionalInventories(regionalInventories);
        return this;
    }

    public Product addRegionalInventories(RegionalInventory regionalInventory) {
        this.regionalInventories.add(regionalInventory);
        regionalInventory.setProduct(this);
        return this;
    }

    public Product removeRegionalInventories(RegionalInventory regionalInventory) {
        this.regionalInventories.remove(regionalInventory);
        regionalInventory.setProduct(null);
        return this;
    }

    public Set<Review> getReviews() {
        return this.reviews;
    }

    public void setReviews(Set<Review> reviews) {
        if (this.reviews != null) {
            this.reviews.forEach(i -> i.setProduct(null));
        }
        if (reviews != null) {
            reviews.forEach(i -> i.setProduct(this));
        }
        this.reviews = reviews;
    }

    public Product reviews(Set<Review> reviews) {
        this.setReviews(reviews);
        return this;
    }

    public Product addReviews(Review review) {
        this.reviews.add(review);
        review.setProduct(this);
        return this;
    }

    public Product removeReviews(Review review) {
        this.reviews.remove(review);
        review.setProduct(null);
        return this;
    }

    public Set<CartItem> getCartItems() {
        return this.cartItems;
    }

    public void setCartItems(Set<CartItem> cartItems) {
        if (this.cartItems != null) {
            this.cartItems.forEach(i -> i.setProduct(null));
        }
        if (cartItems != null) {
            cartItems.forEach(i -> i.setProduct(this));
        }
        this.cartItems = cartItems;
    }

    public Product cartItems(Set<CartItem> cartItems) {
        this.setCartItems(cartItems);
        return this;
    }

    public Product addCartItems(CartItem cartItem) {
        this.cartItems.add(cartItem);
        cartItem.setProduct(this);
        return this;
    }

    public Product removeCartItems(CartItem cartItem) {
        this.cartItems.remove(cartItem);
        cartItem.setProduct(null);
        return this;
    }

    public Set<WishlistItem> getWishlistItems() {
        return this.wishlistItems;
    }

    public void setWishlistItems(Set<WishlistItem> wishlistItems) {
        if (this.wishlistItems != null) {
            this.wishlistItems.forEach(i -> i.setProduct(null));
        }
        if (wishlistItems != null) {
            wishlistItems.forEach(i -> i.setProduct(this));
        }
        this.wishlistItems = wishlistItems;
    }

    public Product wishlistItems(Set<WishlistItem> wishlistItems) {
        this.setWishlistItems(wishlistItems);
        return this;
    }

    public Product addWishlistItems(WishlistItem wishlistItem) {
        this.wishlistItems.add(wishlistItem);
        wishlistItem.setProduct(this);
        return this;
    }

    public Product removeWishlistItems(WishlistItem wishlistItem) {
        this.wishlistItems.remove(wishlistItem);
        wishlistItem.setProduct(null);
        return this;
    }

    public Set<SupportTicket> getSupportTickets() {
        return this.supportTickets;
    }

    public void setSupportTickets(Set<SupportTicket> supportTickets) {
        if (this.supportTickets != null) {
            this.supportTickets.forEach(i -> i.setProduct(null));
        }
        if (supportTickets != null) {
            supportTickets.forEach(i -> i.setProduct(this));
        }
        this.supportTickets = supportTickets;
    }

    public Product supportTickets(Set<SupportTicket> supportTickets) {
        this.setSupportTickets(supportTickets);
        return this;
    }

    public Product addSupportTickets(SupportTicket supportTicket) {
        this.supportTickets.add(supportTicket);
        supportTicket.setProduct(this);
        return this;
    }

    public Product removeSupportTickets(SupportTicket supportTicket) {
        this.supportTickets.remove(supportTicket);
        supportTicket.setProduct(null);
        return this;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public Product createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public Product modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    public Category getCategory() {
        return this.category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public Product category(Category category) {
        this.setCategory(category);
        return this;
    }

    public Vendor getVendor() {
        return this.vendor;
    }

    public void setVendor(Vendor vendor) {
        this.vendor = vendor;
    }

    public Product vendor(Vendor vendor) {
        this.setVendor(vendor);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Product)) {
            return false;
        }
        return id != null && id.equals(((Product) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Product{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", description='" + getDescription() + "'" +
            ", shortDescription='" + getShortDescription() + "'" +
            ", sku='" + getSku() + "'" +
            ", barcode='" + getBarcode() + "'" +
            ", price=" + getPrice() +
            ", discountPrice=" + getDiscountPrice() +
            ", weight=" + getWeight() +
            ", dimensions='" + getDimensions() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", isFeatured='" + getIsFeatured() + "'" +
            ", isDigital='" + getIsDigital() + "'" +
            ", isVirtual='" + getIsVirtual() + "'" +
            ", allowBackorder='" + getAllowBackorder() + "'" +
            ", trackQuantity='" + getTrackQuantity() + "'" +
            ", minimumQuantity=" + getMinimumQuantity() +
            ", maximumQuantity=" + getMaximumQuantity() +
            ", stockStatus='" + getStockStatus() + "'" +
            ", visibility='" + getVisibility() + "'" +
            ", metaTitle='" + getMetaTitle() + "'" +
            ", metaDescription='" + getMetaDescription() + "'" +
            ", metaKeywords='" + getMetaKeywords() + "'" +
            ", tags='" + getTags() + "'" +
            ", averageRating=" + getAverageRating() +
            ", totalReviews=" + getTotalReviews() +
            ", totalSales=" + getTotalSales() +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            "}";
    }
}
