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
 * A ShippingRate.
 */
@Entity
@Table(name = "shipping_rate")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "shippingrate")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ShippingRate implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @DecimalMin(value = "0")
    @Column(name = "min_weight")
    private Double minWeight;

    @DecimalMin(value = "0")
    @Column(name = "max_weight")
    private Double maxWeight;

    @DecimalMin(value = "0")
    @Column(name = "min_order_value", precision = 21, scale = 2)
    private BigDecimal minOrderValue;

    @Column(name = "max_order_value", precision = 21, scale = 2)
    private BigDecimal maxOrderValue;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "rate", precision = 21, scale = 2, nullable = false)
    private BigDecimal rate;

    @DecimalMin(value = "0")
    @Column(name = "free_shipping_threshold", precision = 21, scale = 2)
    private BigDecimal freeShippingThreshold;

    @DecimalMin(value = "0")
    @Column(name = "additional_item_rate", precision = 21, scale = 2)
    private BigDecimal additionalItemRate;

    @DecimalMin(value = "0")
    @Column(name = "handling_fee", precision = 21, scale = 2)
    private BigDecimal handlingFee;

    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    @Column(name = "fuel_surcharge")
    private Double fuelSurcharge;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "priority")
    private Integer priority;

    @Column(name = "conditions")
    private String conditions;

    @Column(name = "valid_from")
    private LocalDate validFrom;

    @Column(name = "valid_until")
    private LocalDate validUntil;

    @Column(name = "created_at")
    private Instant createdAt;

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
    @JsonIgnoreProperties(value = { "rates", "country" }, allowSetters = true)
    private ShippingMethod shippingMethod;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ShippingRate id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getMinWeight() {
        return this.minWeight;
    }

    public ShippingRate minWeight(Double minWeight) {
        this.setMinWeight(minWeight);
        return this;
    }

    public void setMinWeight(Double minWeight) {
        this.minWeight = minWeight;
    }

    public Double getMaxWeight() {
        return this.maxWeight;
    }

    public ShippingRate maxWeight(Double maxWeight) {
        this.setMaxWeight(maxWeight);
        return this;
    }

    public void setMaxWeight(Double maxWeight) {
        this.maxWeight = maxWeight;
    }

    public BigDecimal getMinOrderValue() {
        return this.minOrderValue;
    }

    public ShippingRate minOrderValue(BigDecimal minOrderValue) {
        this.setMinOrderValue(minOrderValue);
        return this;
    }

    public void setMinOrderValue(BigDecimal minOrderValue) {
        this.minOrderValue = minOrderValue;
    }

    public BigDecimal getMaxOrderValue() {
        return this.maxOrderValue;
    }

    public ShippingRate maxOrderValue(BigDecimal maxOrderValue) {
        this.setMaxOrderValue(maxOrderValue);
        return this;
    }

    public void setMaxOrderValue(BigDecimal maxOrderValue) {
        this.maxOrderValue = maxOrderValue;
    }

    public BigDecimal getRate() {
        return this.rate;
    }

    public ShippingRate rate(BigDecimal rate) {
        this.setRate(rate);
        return this;
    }

    public void setRate(BigDecimal rate) {
        this.rate = rate;
    }

    public BigDecimal getFreeShippingThreshold() {
        return this.freeShippingThreshold;
    }

    public ShippingRate freeShippingThreshold(BigDecimal freeShippingThreshold) {
        this.setFreeShippingThreshold(freeShippingThreshold);
        return this;
    }

    public void setFreeShippingThreshold(BigDecimal freeShippingThreshold) {
        this.freeShippingThreshold = freeShippingThreshold;
    }

    public BigDecimal getAdditionalItemRate() {
        return this.additionalItemRate;
    }

    public ShippingRate additionalItemRate(BigDecimal additionalItemRate) {
        this.setAdditionalItemRate(additionalItemRate);
        return this;
    }

    public void setAdditionalItemRate(BigDecimal additionalItemRate) {
        this.additionalItemRate = additionalItemRate;
    }

    public BigDecimal getHandlingFee() {
        return this.handlingFee;
    }

    public ShippingRate handlingFee(BigDecimal handlingFee) {
        this.setHandlingFee(handlingFee);
        return this;
    }

    public void setHandlingFee(BigDecimal handlingFee) {
        this.handlingFee = handlingFee;
    }

    public Double getFuelSurcharge() {
        return this.fuelSurcharge;
    }

    public ShippingRate fuelSurcharge(Double fuelSurcharge) {
        this.setFuelSurcharge(fuelSurcharge);
        return this;
    }

    public void setFuelSurcharge(Double fuelSurcharge) {
        this.fuelSurcharge = fuelSurcharge;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public ShippingRate isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Integer getPriority() {
        return this.priority;
    }

    public ShippingRate priority(Integer priority) {
        this.setPriority(priority);
        return this;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public String getConditions() {
        return this.conditions;
    }

    public ShippingRate conditions(String conditions) {
        this.setConditions(conditions);
        return this;
    }

    public void setConditions(String conditions) {
        this.conditions = conditions;
    }

    public LocalDate getValidFrom() {
        return this.validFrom;
    }

    public ShippingRate validFrom(LocalDate validFrom) {
        this.setValidFrom(validFrom);
        return this;
    }

    public void setValidFrom(LocalDate validFrom) {
        this.validFrom = validFrom;
    }

    public LocalDate getValidUntil() {
        return this.validUntil;
    }

    public ShippingRate validUntil(LocalDate validUntil) {
        this.setValidUntil(validUntil);
        return this;
    }

    public void setValidUntil(LocalDate validUntil) {
        this.validUntil = validUntil;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }

    public ShippingRate createdAt(Instant createdAt) {
        this.setCreatedAt(createdAt);
        return this;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Country getCountry() {
        return this.country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }

    public ShippingRate country(Country country) {
        this.setCountry(country);
        return this;
    }

    public State getState() {
        return this.state;
    }

    public void setState(State state) {
        this.state = state;
    }

    public ShippingRate state(State state) {
        this.setState(state);
        return this;
    }

    public City getCity() {
        return this.city;
    }

    public void setCity(City city) {
        this.city = city;
    }

    public ShippingRate city(City city) {
        this.setCity(city);
        return this;
    }

    public ShippingMethod getShippingMethod() {
        return this.shippingMethod;
    }

    public void setShippingMethod(ShippingMethod shippingMethod) {
        this.shippingMethod = shippingMethod;
    }

    public ShippingRate shippingMethod(ShippingMethod shippingMethod) {
        this.setShippingMethod(shippingMethod);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ShippingRate)) {
            return false;
        }
        return id != null && id.equals(((ShippingRate) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ShippingRate{" +
            "id=" + getId() +
            ", minWeight=" + getMinWeight() +
            ", maxWeight=" + getMaxWeight() +
            ", minOrderValue=" + getMinOrderValue() +
            ", maxOrderValue=" + getMaxOrderValue() +
            ", rate=" + getRate() +
            ", freeShippingThreshold=" + getFreeShippingThreshold() +
            ", additionalItemRate=" + getAdditionalItemRate() +
            ", handlingFee=" + getHandlingFee() +
            ", fuelSurcharge=" + getFuelSurcharge() +
            ", isActive='" + getIsActive() + "'" +
            ", priority=" + getPriority() +
            ", conditions='" + getConditions() + "'" +
            ", validFrom='" + getValidFrom() + "'" +
            ", validUntil='" + getValidUntil() + "'" +
            ", createdAt='" + getCreatedAt() + "'" +
            "}";
    }
}
