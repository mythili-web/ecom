package com.ecom.domain;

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
 * A PaymentCategory.
 */
@Entity
@Table(name = "payment_category")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "paymentcategory")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PaymentCategory implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 50)
    @Column(name = "code", length = 50, nullable = false, unique = true)
    private String code;

    @NotNull
    @Size(max = 100)
    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @NotNull
    @Size(max = 100)
    @Column(name = "display_name", length = 100, nullable = false)
    private String displayName;

    @Size(max = 500)
    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "icon")
    private String icon;

    @Size(max = 20)
    @Column(name = "color", length = 20)
    private String color;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "is_popular")
    private Boolean isPopular;

    @Column(name = "region_specific")
    private Boolean regionSpecific;

    @Column(name = "supported_regions")
    private String supportedRegions;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @OneToMany(mappedBy = "category")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(
        value = { "regionalMethods", "payments", "createdBy", "modifiedBy", "category", "securityLevel" },
        allowSetters = true
    )
    private Set<PaymentMethodType> paymentMethods = new HashSet<>();

    @OneToMany(mappedBy = "parent")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "paymentMethods", "children", "createdBy", "modifiedBy", "parent" }, allowSetters = true)
    private Set<PaymentCategory> children = new HashSet<>();

    @ManyToOne(optional = false)
    @NotNull
    private User createdBy;

    @ManyToOne
    private User modifiedBy;

    @ManyToOne
    @JsonIgnoreProperties(value = { "paymentMethods", "children", "createdBy", "modifiedBy", "parent" }, allowSetters = true)
    private PaymentCategory parent;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public PaymentCategory id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return this.code;
    }

    public PaymentCategory code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return this.name;
    }

    public PaymentCategory name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public PaymentCategory displayName(String displayName) {
        this.setDisplayName(displayName);
        return this;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getDescription() {
        return this.description;
    }

    public PaymentCategory description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIcon() {
        return this.icon;
    }

    public PaymentCategory icon(String icon) {
        this.setIcon(icon);
        return this;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getColor() {
        return this.color;
    }

    public PaymentCategory color(String color) {
        this.setColor(color);
        return this;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public PaymentCategory isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public PaymentCategory sortOrder(Integer sortOrder) {
        this.setSortOrder(sortOrder);
        return this;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Boolean getIsPopular() {
        return this.isPopular;
    }

    public PaymentCategory isPopular(Boolean isPopular) {
        this.setIsPopular(isPopular);
        return this;
    }

    public void setIsPopular(Boolean isPopular) {
        this.isPopular = isPopular;
    }

    public Boolean getRegionSpecific() {
        return this.regionSpecific;
    }

    public PaymentCategory regionSpecific(Boolean regionSpecific) {
        this.setRegionSpecific(regionSpecific);
        return this;
    }

    public void setRegionSpecific(Boolean regionSpecific) {
        this.regionSpecific = regionSpecific;
    }

    public String getSupportedRegions() {
        return this.supportedRegions;
    }

    public PaymentCategory supportedRegions(String supportedRegions) {
        this.setSupportedRegions(supportedRegions);
        return this;
    }

    public void setSupportedRegions(String supportedRegions) {
        this.supportedRegions = supportedRegions;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }

    public PaymentCategory createdAt(Instant createdAt) {
        this.setCreatedAt(createdAt);
        return this;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return this.updatedAt;
    }

    public PaymentCategory updatedAt(Instant updatedAt) {
        this.setUpdatedAt(updatedAt);
        return this;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Set<PaymentMethodType> getPaymentMethods() {
        return this.paymentMethods;
    }

    public void setPaymentMethods(Set<PaymentMethodType> paymentMethodTypes) {
        if (this.paymentMethods != null) {
            this.paymentMethods.forEach(i -> i.setCategory(null));
        }
        if (paymentMethodTypes != null) {
            paymentMethodTypes.forEach(i -> i.setCategory(this));
        }
        this.paymentMethods = paymentMethodTypes;
    }

    public PaymentCategory paymentMethods(Set<PaymentMethodType> paymentMethodTypes) {
        this.setPaymentMethods(paymentMethodTypes);
        return this;
    }

    public PaymentCategory addPaymentMethods(PaymentMethodType paymentMethodType) {
        this.paymentMethods.add(paymentMethodType);
        paymentMethodType.setCategory(this);
        return this;
    }

    public PaymentCategory removePaymentMethods(PaymentMethodType paymentMethodType) {
        this.paymentMethods.remove(paymentMethodType);
        paymentMethodType.setCategory(null);
        return this;
    }

    public Set<PaymentCategory> getChildren() {
        return this.children;
    }

    public void setChildren(Set<PaymentCategory> paymentCategories) {
        if (this.children != null) {
            this.children.forEach(i -> i.setParent(null));
        }
        if (paymentCategories != null) {
            paymentCategories.forEach(i -> i.setParent(this));
        }
        this.children = paymentCategories;
    }

    public PaymentCategory children(Set<PaymentCategory> paymentCategories) {
        this.setChildren(paymentCategories);
        return this;
    }

    public PaymentCategory addChildren(PaymentCategory paymentCategory) {
        this.children.add(paymentCategory);
        paymentCategory.setParent(this);
        return this;
    }

    public PaymentCategory removeChildren(PaymentCategory paymentCategory) {
        this.children.remove(paymentCategory);
        paymentCategory.setParent(null);
        return this;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public PaymentCategory createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public PaymentCategory modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    public PaymentCategory getParent() {
        return this.parent;
    }

    public void setParent(PaymentCategory paymentCategory) {
        this.parent = paymentCategory;
    }

    public PaymentCategory parent(PaymentCategory paymentCategory) {
        this.setParent(paymentCategory);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PaymentCategory)) {
            return false;
        }
        return id != null && id.equals(((PaymentCategory) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PaymentCategory{" +
            "id=" + getId() +
            ", code='" + getCode() + "'" +
            ", name='" + getName() + "'" +
            ", displayName='" + getDisplayName() + "'" +
            ", description='" + getDescription() + "'" +
            ", icon='" + getIcon() + "'" +
            ", color='" + getColor() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", sortOrder=" + getSortOrder() +
            ", isPopular='" + getIsPopular() + "'" +
            ", regionSpecific='" + getRegionSpecific() + "'" +
            ", supportedRegions='" + getSupportedRegions() + "'" +
            ", createdAt='" + getCreatedAt() + "'" +
            ", updatedAt='" + getUpdatedAt() + "'" +
            "}";
    }
}
