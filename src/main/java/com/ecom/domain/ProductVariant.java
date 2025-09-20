package com.ecom.domain;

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

/**
 * A ProductVariant.
 */
@Entity
@Table(name = "product_variant")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "productvariant")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ProductVariant implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 50)
    @Column(name = "sku", length = 50, nullable = false, unique = true)
    private String sku;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "price", precision = 21, scale = 2, nullable = false)
    private BigDecimal price;

    @DecimalMin(value = "0")
    @Column(name = "discount_price", precision = 21, scale = 2)
    private BigDecimal discountPrice;

    @Min(value = 0)
    @Column(name = "stock_quantity")
    private Integer stockQuantity;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "variant_values")
    private String variantValues;

    @NotNull
    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    @Column(name = "modified_date")
    private Instant modifiedDate;

    @OneToMany(mappedBy = "variant")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "createdBy", "modifiedBy", "media", "variant" }, allowSetters = true)
    private Set<ProductMediaVariant> mediaAssociations = new HashSet<>();

    @OneToMany(mappedBy = "variant")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(
        value = { "product", "variant", "stockMovements", "state", "city", "createdBy", "modifiedBy" },
        allowSetters = true
    )
    private Set<RegionalInventory> regionalInventories = new HashSet<>();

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

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ProductVariant id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSku() {
        return this.sku;
    }

    public ProductVariant sku(String sku) {
        this.setSku(sku);
        return this;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public BigDecimal getPrice() {
        return this.price;
    }

    public ProductVariant price(BigDecimal price) {
        this.setPrice(price);
        return this;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getDiscountPrice() {
        return this.discountPrice;
    }

    public ProductVariant discountPrice(BigDecimal discountPrice) {
        this.setDiscountPrice(discountPrice);
        return this;
    }

    public void setDiscountPrice(BigDecimal discountPrice) {
        this.discountPrice = discountPrice;
    }

    public Integer getStockQuantity() {
        return this.stockQuantity;
    }

    public ProductVariant stockQuantity(Integer stockQuantity) {
        this.setStockQuantity(stockQuantity);
        return this;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public ProductVariant isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public String getVariantValues() {
        return this.variantValues;
    }

    public ProductVariant variantValues(String variantValues) {
        this.setVariantValues(variantValues);
        return this;
    }

    public void setVariantValues(String variantValues) {
        this.variantValues = variantValues;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public ProductVariant createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public ProductVariant modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public Set<ProductMediaVariant> getMediaAssociations() {
        return this.mediaAssociations;
    }

    public void setMediaAssociations(Set<ProductMediaVariant> productMediaVariants) {
        if (this.mediaAssociations != null) {
            this.mediaAssociations.forEach(i -> i.setVariant(null));
        }
        if (productMediaVariants != null) {
            productMediaVariants.forEach(i -> i.setVariant(this));
        }
        this.mediaAssociations = productMediaVariants;
    }

    public ProductVariant mediaAssociations(Set<ProductMediaVariant> productMediaVariants) {
        this.setMediaAssociations(productMediaVariants);
        return this;
    }

    public ProductVariant addMediaAssociations(ProductMediaVariant productMediaVariant) {
        this.mediaAssociations.add(productMediaVariant);
        productMediaVariant.setVariant(this);
        return this;
    }

    public ProductVariant removeMediaAssociations(ProductMediaVariant productMediaVariant) {
        this.mediaAssociations.remove(productMediaVariant);
        productMediaVariant.setVariant(null);
        return this;
    }

    public Set<RegionalInventory> getRegionalInventories() {
        return this.regionalInventories;
    }

    public void setRegionalInventories(Set<RegionalInventory> regionalInventories) {
        if (this.regionalInventories != null) {
            this.regionalInventories.forEach(i -> i.setVariant(null));
        }
        if (regionalInventories != null) {
            regionalInventories.forEach(i -> i.setVariant(this));
        }
        this.regionalInventories = regionalInventories;
    }

    public ProductVariant regionalInventories(Set<RegionalInventory> regionalInventories) {
        this.setRegionalInventories(regionalInventories);
        return this;
    }

    public ProductVariant addRegionalInventories(RegionalInventory regionalInventory) {
        this.regionalInventories.add(regionalInventory);
        regionalInventory.setVariant(this);
        return this;
    }

    public ProductVariant removeRegionalInventories(RegionalInventory regionalInventory) {
        this.regionalInventories.remove(regionalInventory);
        regionalInventory.setVariant(null);
        return this;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public ProductVariant createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public ProductVariant modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    public Product getProduct() {
        return this.product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public ProductVariant product(Product product) {
        this.setProduct(product);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ProductVariant)) {
            return false;
        }
        return id != null && id.equals(((ProductVariant) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ProductVariant{" +
            "id=" + getId() +
            ", sku='" + getSku() + "'" +
            ", price=" + getPrice() +
            ", discountPrice=" + getDiscountPrice() +
            ", stockQuantity=" + getStockQuantity() +
            ", isActive='" + getIsActive() + "'" +
            ", variantValues='" + getVariantValues() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            "}";
    }
}
