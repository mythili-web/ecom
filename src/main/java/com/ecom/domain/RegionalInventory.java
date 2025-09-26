package com.ecom.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A RegionalInventory.
 */
@Entity
@Table(name = "regional_inventory")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "regionalinventory")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class RegionalInventory implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 50)
    @Column(name = "sku", length = 50, nullable = false)
    private String sku;

    @NotNull
    @Min(value = 0)
    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Min(value = 0)
    @Column(name = "reserved_quantity")
    private Integer reservedQuantity;

    @Min(value = 0)
    @Column(name = "available_quantity")
    private Integer availableQuantity;

    @Min(value = 0)
    @Column(name = "in_transit_quantity")
    private Integer inTransitQuantity;

    @Min(value = 0)
    @Column(name = "reorder_level")
    private Integer reorderLevel;

    @Column(name = "max_stock_level")
    private Integer maxStockLevel;

    @Min(value = 0)
    @Column(name = "safety_stock")
    private Integer safetyStock;

    @Column(name = "lead_time")
    private Integer leadTime;

    @Column(name = "last_restocked_at")
    private Instant lastRestockedAt;

    @Column(name = "last_sold_at")
    private Instant lastSoldAt;

    @Size(max = 20)
    @Column(name = "warehouse_code", length = 20)
    private String warehouseCode;

    @Size(max = 50)
    @Column(name = "bin_location", length = 50)
    private String binLocation;

    @Size(max = 50)
    @Column(name = "batch_number", length = 50)
    private String batchNumber;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @DecimalMin(value = "0")
    @Column(name = "cost_price", precision = 21, scale = 2)
    private BigDecimal costPrice;

    @Column(name = "supplier_lead_time")
    private Integer supplierLeadTime;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @ManyToOne
    @JsonIgnoreProperties(value = { "mediaAssociations", "createdBy", "modifiedBy", "product" }, allowSetters = true)
    private ProductVariant variant;

    @ManyToOne
    @JsonIgnoreProperties(
        value = {
            "media",
            "variants",
            "attributes",
            "inventories",
            "prices",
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
            "regionalInventories",
            "shippingMethods",
            "createdBy",
            "modifiedBy",
        },
        allowSetters = true
    )
    private Country country;

    @ManyToOne
    @JsonIgnoreProperties(
        value = { "cities", "regionalPaymentMethods", "productPrices", "regionalInventories", "createdBy", "modifiedBy", "country" },
        allowSetters = true
    )
    private State state;

    @ManyToOne
    @JsonIgnoreProperties(
        value = { "regionalPaymentMethods", "regionalInventories", "pincodes", "createdBy", "modifiedBy", "state" },
        allowSetters = true
    )
    private City city;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public RegionalInventory id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSku() {
        return this.sku;
    }

    public RegionalInventory sku(String sku) {
        this.setSku(sku);
        return this;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public Integer getQuantity() {
        return this.quantity;
    }

    public RegionalInventory quantity(Integer quantity) {
        this.setQuantity(quantity);
        return this;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getReservedQuantity() {
        return this.reservedQuantity;
    }

    public RegionalInventory reservedQuantity(Integer reservedQuantity) {
        this.setReservedQuantity(reservedQuantity);
        return this;
    }

    public void setReservedQuantity(Integer reservedQuantity) {
        this.reservedQuantity = reservedQuantity;
    }

    public Integer getAvailableQuantity() {
        return this.availableQuantity;
    }

    public RegionalInventory availableQuantity(Integer availableQuantity) {
        this.setAvailableQuantity(availableQuantity);
        return this;
    }

    public void setAvailableQuantity(Integer availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public Integer getInTransitQuantity() {
        return this.inTransitQuantity;
    }

    public RegionalInventory inTransitQuantity(Integer inTransitQuantity) {
        this.setInTransitQuantity(inTransitQuantity);
        return this;
    }

    public void setInTransitQuantity(Integer inTransitQuantity) {
        this.inTransitQuantity = inTransitQuantity;
    }

    public Integer getReorderLevel() {
        return this.reorderLevel;
    }

    public RegionalInventory reorderLevel(Integer reorderLevel) {
        this.setReorderLevel(reorderLevel);
        return this;
    }

    public void setReorderLevel(Integer reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public Integer getMaxStockLevel() {
        return this.maxStockLevel;
    }

    public RegionalInventory maxStockLevel(Integer maxStockLevel) {
        this.setMaxStockLevel(maxStockLevel);
        return this;
    }

    public void setMaxStockLevel(Integer maxStockLevel) {
        this.maxStockLevel = maxStockLevel;
    }

    public Integer getSafetyStock() {
        return this.safetyStock;
    }

    public RegionalInventory safetyStock(Integer safetyStock) {
        this.setSafetyStock(safetyStock);
        return this;
    }

    public void setSafetyStock(Integer safetyStock) {
        this.safetyStock = safetyStock;
    }

    public Integer getLeadTime() {
        return this.leadTime;
    }

    public RegionalInventory leadTime(Integer leadTime) {
        this.setLeadTime(leadTime);
        return this;
    }

    public void setLeadTime(Integer leadTime) {
        this.leadTime = leadTime;
    }

    public Instant getLastRestockedAt() {
        return this.lastRestockedAt;
    }

    public RegionalInventory lastRestockedAt(Instant lastRestockedAt) {
        this.setLastRestockedAt(lastRestockedAt);
        return this;
    }

    public void setLastRestockedAt(Instant lastRestockedAt) {
        this.lastRestockedAt = lastRestockedAt;
    }

    public Instant getLastSoldAt() {
        return this.lastSoldAt;
    }

    public RegionalInventory lastSoldAt(Instant lastSoldAt) {
        this.setLastSoldAt(lastSoldAt);
        return this;
    }

    public void setLastSoldAt(Instant lastSoldAt) {
        this.lastSoldAt = lastSoldAt;
    }

    public String getWarehouseCode() {
        return this.warehouseCode;
    }

    public RegionalInventory warehouseCode(String warehouseCode) {
        this.setWarehouseCode(warehouseCode);
        return this;
    }

    public void setWarehouseCode(String warehouseCode) {
        this.warehouseCode = warehouseCode;
    }

    public String getBinLocation() {
        return this.binLocation;
    }

    public RegionalInventory binLocation(String binLocation) {
        this.setBinLocation(binLocation);
        return this;
    }

    public void setBinLocation(String binLocation) {
        this.binLocation = binLocation;
    }

    public String getBatchNumber() {
        return this.batchNumber;
    }

    public RegionalInventory batchNumber(String batchNumber) {
        this.setBatchNumber(batchNumber);
        return this;
    }

    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }

    public LocalDate getExpiryDate() {
        return this.expiryDate;
    }

    public RegionalInventory expiryDate(LocalDate expiryDate) {
        this.setExpiryDate(expiryDate);
        return this;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public BigDecimal getCostPrice() {
        return this.costPrice;
    }

    public RegionalInventory costPrice(BigDecimal costPrice) {
        this.setCostPrice(costPrice);
        return this;
    }

    public void setCostPrice(BigDecimal costPrice) {
        this.costPrice = costPrice;
    }

    public Integer getSupplierLeadTime() {
        return this.supplierLeadTime;
    }

    public RegionalInventory supplierLeadTime(Integer supplierLeadTime) {
        this.setSupplierLeadTime(supplierLeadTime);
        return this;
    }

    public void setSupplierLeadTime(Integer supplierLeadTime) {
        this.supplierLeadTime = supplierLeadTime;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public RegionalInventory isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public ProductVariant getVariant() {
        return this.variant;
    }

    public void setVariant(ProductVariant productVariant) {
        this.variant = productVariant;
    }

    public RegionalInventory variant(ProductVariant productVariant) {
        this.setVariant(productVariant);
        return this;
    }

    public Product getProduct() {
        return this.product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public RegionalInventory product(Product product) {
        this.setProduct(product);
        return this;
    }

    public Country getCountry() {
        return this.country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }

    public RegionalInventory country(Country country) {
        this.setCountry(country);
        return this;
    }

    public State getState() {
        return this.state;
    }

    public void setState(State state) {
        this.state = state;
    }

    public RegionalInventory state(State state) {
        this.setState(state);
        return this;
    }

    public City getCity() {
        return this.city;
    }

    public void setCity(City city) {
        this.city = city;
    }

    public RegionalInventory city(City city) {
        this.setCity(city);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RegionalInventory)) {
            return false;
        }
        return id != null && id.equals(((RegionalInventory) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "RegionalInventory{" +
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
            "}";
    }
}
