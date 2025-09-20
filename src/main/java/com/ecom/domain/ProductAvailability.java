package com.ecom.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A ProductAvailability.
 */
@Entity
@Table(name = "product_availability")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "productavailability")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ProductAvailability implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "is_available", nullable = false)
    private Boolean isAvailable;

    @Column(name = "available_from_date")
    private Instant availableFromDate;

    @Column(name = "available_to_date")
    private Instant availableToDate;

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
    @Column(name = "tax_rate")
    private Double taxRate;

    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    @Column(name = "custom_duty")
    private Double customDuty;

    @Size(max = 1000)
    @Column(name = "import_restrictions", length = 1000)
    private String importRestrictions;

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
        value = {
            "states",
            "paymentGateways",
            "regionalPaymentMethods",
            "productPrices",
            "productAvailabilities",
            "shippingMethods",
            "createdBy",
            "modifiedBy",
        },
        allowSetters = true
    )
    private Country country;

    @ManyToOne
    @JsonIgnoreProperties(
        value = {
            "cities",
            "regionalPaymentMethods",
            "productPrices",
            "productAvailabilities",
            "regionalInventories",
            "createdBy",
            "modifiedBy",
            "country",
        },
        allowSetters = true
    )
    private State state;

    @ManyToOne
    @JsonIgnoreProperties(
        value = {
            "regionalPaymentMethods", "productAvailabilities", "regionalInventories", "pincodes", "createdBy", "modifiedBy", "state",
        },
        allowSetters = true
    )
    private City city;

    @ManyToOne
    @JsonIgnoreProperties(
        value = { "product", "variant", "stockMovements", "state", "city", "createdBy", "modifiedBy" },
        allowSetters = true
    )
    private RegionalInventory regionalInventory;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ProductAvailability id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Boolean getIsAvailable() {
        return this.isAvailable;
    }

    public ProductAvailability isAvailable(Boolean isAvailable) {
        this.setIsAvailable(isAvailable);
        return this;
    }

    public void setIsAvailable(Boolean isAvailable) {
        this.isAvailable = isAvailable;
    }

    public Instant getAvailableFromDate() {
        return this.availableFromDate;
    }

    public ProductAvailability availableFromDate(Instant availableFromDate) {
        this.setAvailableFromDate(availableFromDate);
        return this;
    }

    public void setAvailableFromDate(Instant availableFromDate) {
        this.availableFromDate = availableFromDate;
    }

    public Instant getAvailableToDate() {
        return this.availableToDate;
    }

    public ProductAvailability availableToDate(Instant availableToDate) {
        this.setAvailableToDate(availableToDate);
        return this;
    }

    public void setAvailableToDate(Instant availableToDate) {
        this.availableToDate = availableToDate;
    }

    public Boolean getIsShippingAllowed() {
        return this.isShippingAllowed;
    }

    public ProductAvailability isShippingAllowed(Boolean isShippingAllowed) {
        this.setIsShippingAllowed(isShippingAllowed);
        return this;
    }

    public void setIsShippingAllowed(Boolean isShippingAllowed) {
        this.isShippingAllowed = isShippingAllowed;
    }

    public Boolean getIsCodAllowed() {
        return this.isCodAllowed;
    }

    public ProductAvailability isCodAllowed(Boolean isCodAllowed) {
        this.setIsCodAllowed(isCodAllowed);
        return this;
    }

    public void setIsCodAllowed(Boolean isCodAllowed) {
        this.isCodAllowed = isCodAllowed;
    }

    public Integer getDeliveryTime() {
        return this.deliveryTime;
    }

    public ProductAvailability deliveryTime(Integer deliveryTime) {
        this.setDeliveryTime(deliveryTime);
        return this;
    }

    public void setDeliveryTime(Integer deliveryTime) {
        this.deliveryTime = deliveryTime;
    }

    public BigDecimal getShippingCost() {
        return this.shippingCost;
    }

    public ProductAvailability shippingCost(BigDecimal shippingCost) {
        this.setShippingCost(shippingCost);
        return this;
    }

    public void setShippingCost(BigDecimal shippingCost) {
        this.shippingCost = shippingCost;
    }

    public BigDecimal getFreeShippingThreshold() {
        return this.freeShippingThreshold;
    }

    public ProductAvailability freeShippingThreshold(BigDecimal freeShippingThreshold) {
        this.setFreeShippingThreshold(freeShippingThreshold);
        return this;
    }

    public void setFreeShippingThreshold(BigDecimal freeShippingThreshold) {
        this.freeShippingThreshold = freeShippingThreshold;
    }

    public Double getTaxRate() {
        return this.taxRate;
    }

    public ProductAvailability taxRate(Double taxRate) {
        this.setTaxRate(taxRate);
        return this;
    }

    public void setTaxRate(Double taxRate) {
        this.taxRate = taxRate;
    }

    public Double getCustomDuty() {
        return this.customDuty;
    }

    public ProductAvailability customDuty(Double customDuty) {
        this.setCustomDuty(customDuty);
        return this;
    }

    public void setCustomDuty(Double customDuty) {
        this.customDuty = customDuty;
    }

    public String getImportRestrictions() {
        return this.importRestrictions;
    }

    public ProductAvailability importRestrictions(String importRestrictions) {
        this.setImportRestrictions(importRestrictions);
        return this;
    }

    public void setImportRestrictions(String importRestrictions) {
        this.importRestrictions = importRestrictions;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public ProductAvailability createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public ProductAvailability modifiedDate(Instant modifiedDate) {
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

    public ProductAvailability variant(ProductVariant productVariant) {
        this.setVariant(productVariant);
        return this;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public ProductAvailability createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public ProductAvailability modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    public Product getProduct() {
        return this.product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public ProductAvailability product(Product product) {
        this.setProduct(product);
        return this;
    }

    public Country getCountry() {
        return this.country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }

    public ProductAvailability country(Country country) {
        this.setCountry(country);
        return this;
    }

    public State getState() {
        return this.state;
    }

    public void setState(State state) {
        this.state = state;
    }

    public ProductAvailability state(State state) {
        this.setState(state);
        return this;
    }

    public City getCity() {
        return this.city;
    }

    public void setCity(City city) {
        this.city = city;
    }

    public ProductAvailability city(City city) {
        this.setCity(city);
        return this;
    }

    public RegionalInventory getRegionalInventory() {
        return this.regionalInventory;
    }

    public void setRegionalInventory(RegionalInventory regionalInventory) {
        this.regionalInventory = regionalInventory;
    }

    public ProductAvailability regionalInventory(RegionalInventory regionalInventory) {
        this.setRegionalInventory(regionalInventory);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ProductAvailability)) {
            return false;
        }
        return id != null && id.equals(((ProductAvailability) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ProductAvailability{" +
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
            "}";
    }
}
