package com.ecom.domain;

import com.ecom.domain.enumeration.PriceType;
import com.ecom.domain.enumeration.StockStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A ProductPrice.
 */
@Entity
@Table(name = "product_price")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "productprice")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ProductPrice implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "base_price", precision = 21, scale = 2, nullable = false)
    private BigDecimal basePrice;

    @DecimalMin(value = "0")
    @Column(name = "sale_price", precision = 21, scale = 2)
    private BigDecimal salePrice;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "discount_price", precision = 21, scale = 2, nullable = false)
    private BigDecimal discountPrice;

    @NotNull
    @Column(name = "is_available", nullable = false)
    private Boolean isAvailable;

    @Column(name = "available_from_date")
    private Instant availableFromDate;

    @Column(name = "available_to_date")
    private Instant availableToDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "price_type", nullable = false)
    private PriceType priceType;

    @Column(name = "is_shipping_allowed")
    private Boolean isShippingAllowed;

    @Column(name = "is_cod_allowed")
    private Boolean isCodAllowed;

    @Column(name = "delivery_time")
    private Integer deliveryTime;

    @DecimalMin(value = "0")
    @Column(name = "shipping_cost", precision = 21, scale = 2)
    private BigDecimal shippingCost;

    @DecimalMin(value = "0")
    @Column(name = "free_shipping_threshold", precision = 21, scale = 2)
    private BigDecimal freeShippingThreshold;

    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    @Column(name = "tax_rate", precision = 21, scale = 2)
    private Double taxRate;

    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    @Column(name = "custom_duty", precision = 21, scale = 2)
    private Double customDuty;

    @Size(max = 1000)
    @Column(name = "import_restrictions", length = 1000)
    private String importRestrictions;

    @Enumerated(EnumType.STRING)
    @Column(name = "stock_status")
    private StockStatus stockStatus;

    @NotNull
    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    @Column(name = "modified_date")
    private Instant modifiedDate;

    @ManyToOne
    @JsonIgnoreProperties(value = { "mediaAssociations", "createdBy", "modifiedBy", "product" }, allowSetters = true)
    private ProductVariant variant;

    @ManyToOne(optional = false)
    @NotNull
    private User createdBy;

    @ManyToOne
    private User modifiedBy;

    @ManyToOne
    @JsonIgnoreProperties(
        value = {
            "media",
            "variants",
            "attributes",
            "inventories",
            "prices",
            "availabilities",
            "regionalInventories",
            "reviews",
            "cartItems",
            "wishlistItems",
            "supportTickets",
            "createdBy",
            "modifiedBy",
            "category",
            "vendor",
        },
        allowSetters = true
    )
    private Product product;

    @ManyToOne
    @JsonIgnoreProperties(
        value = { "states", "paymentGateways", "regionalPaymentMethods", "productPrices", "shippingMethods", "createdBy", "modifiedBy" },
        allowSetters = true
    )
    private Country country;

    @ManyToOne
    @JsonIgnoreProperties(
        value = { "cities", "regionalPaymentMethods", "productPrices", "regionalInventories", "createdBy", "modifiedBy", "country" },
        allowSetters = true
    )
    private State state;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ProductPrice id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getBasePrice() {
        return this.basePrice;
    }

    public ProductPrice basePrice(BigDecimal basePrice) {
        this.setBasePrice(basePrice);
        return this;
    }

    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    public BigDecimal getSalePrice() {
        return this.salePrice;
    }

    public ProductPrice salePrice(BigDecimal salePrice) {
        this.setSalePrice(salePrice);
        return this;
    }

    public void setSalePrice(BigDecimal salePrice) {
        this.salePrice = salePrice;
    }

    public BigDecimal getDiscountPrice() {
        return this.discountPrice;
    }

    public ProductPrice discountPrice(BigDecimal discountPrice) {
        this.setDiscountPrice(discountPrice);
        return this;
    }

    public void setDiscountPrice(BigDecimal discountPrice) {
        this.discountPrice = discountPrice;
    }

    public Boolean getIsAvailable() {
        return this.isAvailable;
    }

    public ProductPrice isAvailable(Boolean isAvailable) {
        this.setIsAvailable(isAvailable);
        return this;
    }

    public void setIsAvailable(Boolean isAvailable) {
        this.isAvailable = isAvailable;
    }

    public Instant getAvailableFromDate() {
        return this.availableFromDate;
    }

    public ProductPrice availableFromDate(Instant availableFromDate) {
        this.setAvailableFromDate(availableFromDate);
        return this;
    }

    public void setAvailableFromDate(Instant availableFromDate) {
        this.availableFromDate = availableFromDate;
    }

    public Instant getAvailableToDate() {
        return this.availableToDate;
    }

    public ProductPrice availableToDate(Instant availableToDate) {
        this.setAvailableToDate(availableToDate);
        return this;
    }

    public void setAvailableToDate(Instant availableToDate) {
        this.availableToDate = availableToDate;
    }

    public PriceType getPriceType() {
        return this.priceType;
    }

    public ProductPrice priceType(PriceType priceType) {
        this.setPriceType(priceType);
        return this;
    }

    public void setPriceType(PriceType priceType) {
        this.priceType = priceType;
    }

    public Boolean getIsShippingAllowed() {
        return this.isShippingAllowed;
    }

    public ProductPrice isShippingAllowed(Boolean isShippingAllowed) {
        this.setIsShippingAllowed(isShippingAllowed);
        return this;
    }

    public void setIsShippingAllowed(Boolean isShippingAllowed) {
        this.isShippingAllowed = isShippingAllowed;
    }

    public Boolean getIsCodAllowed() {
        return this.isCodAllowed;
    }

    public ProductPrice isCodAllowed(Boolean isCodAllowed) {
        this.setIsCodAllowed(isCodAllowed);
        return this;
    }

    public void setIsCodAllowed(Boolean isCodAllowed) {
        this.isCodAllowed = isCodAllowed;
    }

    public Integer getDeliveryTime() {
        return this.deliveryTime;
    }

    public ProductPrice deliveryTime(Integer deliveryTime) {
        this.setDeliveryTime(deliveryTime);
        return this;
    }

    public void setDeliveryTime(Integer deliveryTime) {
        this.deliveryTime = deliveryTime;
    }

    public BigDecimal getShippingCost() {
        return this.shippingCost;
    }

    public ProductPrice shippingCost(BigDecimal shippingCost) {
        this.setShippingCost(shippingCost);
        return this;
    }

    public void setShippingCost(BigDecimal shippingCost) {
        this.shippingCost = shippingCost;
    }

    public BigDecimal getFreeShippingThreshold() {
        return this.freeShippingThreshold;
    }

    public ProductPrice freeShippingThreshold(BigDecimal freeShippingThreshold) {
        this.setFreeShippingThreshold(freeShippingThreshold);
        return this;
    }

    public void setFreeShippingThreshold(BigDecimal freeShippingThreshold) {
        this.freeShippingThreshold = freeShippingThreshold;
    }

    public Double getTaxRate() {
        return this.taxRate;
    }

    public ProductPrice taxRate(Double taxRate) {
        this.setTaxRate(taxRate);
        return this;
    }

    public void setTaxRate(Double taxRate) {
        this.taxRate = taxRate;
    }

    public Double getCustomDuty() {
        return this.customDuty;
    }

    public ProductPrice customDuty(Double customDuty) {
        this.setCustomDuty(customDuty);
        return this;
    }

    public void setCustomDuty(Double customDuty) {
        this.customDuty = customDuty;
    }

    public String getImportRestrictions() {
        return this.importRestrictions;
    }

    public ProductPrice importRestrictions(String importRestrictions) {
        this.setImportRestrictions(importRestrictions);
        return this;
    }

    public void setImportRestrictions(String importRestrictions) {
        this.importRestrictions = importRestrictions;
    }

    public StockStatus getStockStatus() {
        return this.stockStatus;
    }

    public ProductPrice stockStatus(StockStatus stockStatus) {
        this.setStockStatus(stockStatus);
        return this;
    }

    public void setStockStatus(StockStatus stockStatus) {
        this.stockStatus = stockStatus;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public ProductPrice createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public ProductPrice modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public ProductVariant getVariant() {
        return this.variant;
    }

    public void setVariant(ProductVariant productVariant) {
        this.variant = productVariant;
    }

    public ProductPrice variant(ProductVariant productVariant) {
        this.setVariant(productVariant);
        return this;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public ProductPrice createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public ProductPrice modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    public Product getProduct() {
        return this.product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public ProductPrice product(Product product) {
        this.setProduct(product);
        return this;
    }

    public Country getCountry() {
        return this.country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }

    public ProductPrice country(Country country) {
        this.setCountry(country);
        return this;
    }

    public State getState() {
        return this.state;
    }

    public void setState(State state) {
        this.state = state;
    }

    public ProductPrice state(State state) {
        this.setState(state);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ProductPrice)) {
            return false;
        }
        return id != null && id.equals(((ProductPrice) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ProductPrice{" +
            "id=" + getId() +
            ", basePrice=" + getBasePrice() +
            ", salePrice=" + getSalePrice() +
            ", discountPrice=" + getDiscountPrice() +
            ", isAvailable='" + getIsAvailable() + "'" +
            ", availableFromDate='" + getAvailableFromDate() + "'" +
            ", availableToDate='" + getAvailableToDate() + "'" +
            ", priceType='" + getPriceType() + "'" +
            ", isShippingAllowed='" + getIsShippingAllowed() + "'" +
            ", isCodAllowed='" + getIsCodAllowed() + "'" +
            ", deliveryTime=" + getDeliveryTime() +
            ", shippingCost=" + getShippingCost() +
            ", freeShippingThreshold=" + getFreeShippingThreshold() +
            ", taxRate=" + getTaxRate() +
            ", customDuty=" + getCustomDuty() +
            ", importRestrictions='" + getImportRestrictions() + "'" +
            ", stockStatus='" + getStockStatus() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            "}";
    }
}
