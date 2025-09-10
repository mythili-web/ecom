package com.ecom.domain;

import com.ecom.domain.enumeration.ServiceLevel;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A ShippingMethod.
 */
@Entity
@Table(name = "shipping_method")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "shippingmethod")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ShippingMethod implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 100)
    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @NotNull
    @Size(max = 20)
    @Column(name = "code", length = 20, nullable = false, unique = true)
    private String code;

    @Size(max = 500)
    @Column(name = "description", length = 500)
    private String description;

    @Size(max = 100)
    @Column(name = "carrier", length = 100)
    private String carrier;

    @Size(max = 50)
    @Column(name = "delivery_time", length = 50)
    private String deliveryTime;

    @Column(name = "tracking_required")
    private Boolean trackingRequired;

    @Column(name = "signature_required")
    private Boolean signatureRequired;

    @Column(name = "insurance_available")
    private Boolean insuranceAvailable;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Min(value = 1)
    @Column(name = "estimated_min_days")
    private Integer estimatedMinDays;

    @Min(value = 1)
    @Column(name = "estimated_max_days")
    private Integer estimatedMaxDays;

    @Column(name = "is_default")
    private Boolean isDefault;

    @Column(name = "available_for_cod")
    private Boolean availableForCod;

    @DecimalMin(value = "0")
    @Column(name = "max_weight")
    private Double maxWeight;

    @Size(max = 100)
    @Column(name = "max_dimensions", length = 100)
    private String maxDimensions;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "service_level", nullable = false)
    private ServiceLevel serviceLevel;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @OneToMany(mappedBy = "shippingMethod")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "country", "state", "city", "shippingMethod" }, allowSetters = true)
    private Set<ShippingRate> rates = new HashSet<>();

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

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ShippingMethod id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public ShippingMethod name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return this.code;
    }

    public ShippingMethod code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDescription() {
        return this.description;
    }

    public ShippingMethod description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCarrier() {
        return this.carrier;
    }

    public ShippingMethod carrier(String carrier) {
        this.setCarrier(carrier);
        return this;
    }

    public void setCarrier(String carrier) {
        this.carrier = carrier;
    }

    public String getDeliveryTime() {
        return this.deliveryTime;
    }

    public ShippingMethod deliveryTime(String deliveryTime) {
        this.setDeliveryTime(deliveryTime);
        return this;
    }

    public void setDeliveryTime(String deliveryTime) {
        this.deliveryTime = deliveryTime;
    }

    public Boolean getTrackingRequired() {
        return this.trackingRequired;
    }

    public ShippingMethod trackingRequired(Boolean trackingRequired) {
        this.setTrackingRequired(trackingRequired);
        return this;
    }

    public void setTrackingRequired(Boolean trackingRequired) {
        this.trackingRequired = trackingRequired;
    }

    public Boolean getSignatureRequired() {
        return this.signatureRequired;
    }

    public ShippingMethod signatureRequired(Boolean signatureRequired) {
        this.setSignatureRequired(signatureRequired);
        return this;
    }

    public void setSignatureRequired(Boolean signatureRequired) {
        this.signatureRequired = signatureRequired;
    }

    public Boolean getInsuranceAvailable() {
        return this.insuranceAvailable;
    }

    public ShippingMethod insuranceAvailable(Boolean insuranceAvailable) {
        this.setInsuranceAvailable(insuranceAvailable);
        return this;
    }

    public void setInsuranceAvailable(Boolean insuranceAvailable) {
        this.insuranceAvailable = insuranceAvailable;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public ShippingMethod isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public ShippingMethod sortOrder(Integer sortOrder) {
        this.setSortOrder(sortOrder);
        return this;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Integer getEstimatedMinDays() {
        return this.estimatedMinDays;
    }

    public ShippingMethod estimatedMinDays(Integer estimatedMinDays) {
        this.setEstimatedMinDays(estimatedMinDays);
        return this;
    }

    public void setEstimatedMinDays(Integer estimatedMinDays) {
        this.estimatedMinDays = estimatedMinDays;
    }

    public Integer getEstimatedMaxDays() {
        return this.estimatedMaxDays;
    }

    public ShippingMethod estimatedMaxDays(Integer estimatedMaxDays) {
        this.setEstimatedMaxDays(estimatedMaxDays);
        return this;
    }

    public void setEstimatedMaxDays(Integer estimatedMaxDays) {
        this.estimatedMaxDays = estimatedMaxDays;
    }

    public Boolean getIsDefault() {
        return this.isDefault;
    }

    public ShippingMethod isDefault(Boolean isDefault) {
        this.setIsDefault(isDefault);
        return this;
    }

    public void setIsDefault(Boolean isDefault) {
        this.isDefault = isDefault;
    }

    public Boolean getAvailableForCod() {
        return this.availableForCod;
    }

    public ShippingMethod availableForCod(Boolean availableForCod) {
        this.setAvailableForCod(availableForCod);
        return this;
    }

    public void setAvailableForCod(Boolean availableForCod) {
        this.availableForCod = availableForCod;
    }

    public Double getMaxWeight() {
        return this.maxWeight;
    }

    public ShippingMethod maxWeight(Double maxWeight) {
        this.setMaxWeight(maxWeight);
        return this;
    }

    public void setMaxWeight(Double maxWeight) {
        this.maxWeight = maxWeight;
    }

    public String getMaxDimensions() {
        return this.maxDimensions;
    }

    public ShippingMethod maxDimensions(String maxDimensions) {
        this.setMaxDimensions(maxDimensions);
        return this;
    }

    public void setMaxDimensions(String maxDimensions) {
        this.maxDimensions = maxDimensions;
    }

    public ServiceLevel getServiceLevel() {
        return this.serviceLevel;
    }

    public ShippingMethod serviceLevel(ServiceLevel serviceLevel) {
        this.setServiceLevel(serviceLevel);
        return this;
    }

    public void setServiceLevel(ServiceLevel serviceLevel) {
        this.serviceLevel = serviceLevel;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }

    public ShippingMethod createdAt(Instant createdAt) {
        this.setCreatedAt(createdAt);
        return this;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return this.updatedAt;
    }

    public ShippingMethod updatedAt(Instant updatedAt) {
        this.setUpdatedAt(updatedAt);
        return this;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Set<ShippingRate> getRates() {
        return this.rates;
    }

    public void setRates(Set<ShippingRate> shippingRates) {
        if (this.rates != null) {
            this.rates.forEach(i -> i.setShippingMethod(null));
        }
        if (shippingRates != null) {
            shippingRates.forEach(i -> i.setShippingMethod(this));
        }
        this.rates = shippingRates;
    }

    public ShippingMethod rates(Set<ShippingRate> shippingRates) {
        this.setRates(shippingRates);
        return this;
    }

    public ShippingMethod addRates(ShippingRate shippingRate) {
        this.rates.add(shippingRate);
        shippingRate.setShippingMethod(this);
        return this;
    }

    public ShippingMethod removeRates(ShippingRate shippingRate) {
        this.rates.remove(shippingRate);
        shippingRate.setShippingMethod(null);
        return this;
    }

    public Country getCountry() {
        return this.country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }

    public ShippingMethod country(Country country) {
        this.setCountry(country);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ShippingMethod)) {
            return false;
        }
        return id != null && id.equals(((ShippingMethod) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ShippingMethod{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            ", description='" + getDescription() + "'" +
            ", carrier='" + getCarrier() + "'" +
            ", deliveryTime='" + getDeliveryTime() + "'" +
            ", trackingRequired='" + getTrackingRequired() + "'" +
            ", signatureRequired='" + getSignatureRequired() + "'" +
            ", insuranceAvailable='" + getInsuranceAvailable() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", sortOrder=" + getSortOrder() +
            ", estimatedMinDays=" + getEstimatedMinDays() +
            ", estimatedMaxDays=" + getEstimatedMaxDays() +
            ", isDefault='" + getIsDefault() + "'" +
            ", availableForCod='" + getAvailableForCod() + "'" +
            ", maxWeight=" + getMaxWeight() +
            ", maxDimensions='" + getMaxDimensions() + "'" +
            ", serviceLevel='" + getServiceLevel() + "'" +
            ", createdAt='" + getCreatedAt() + "'" +
            ", updatedAt='" + getUpdatedAt() + "'" +
            "}";
    }
}
