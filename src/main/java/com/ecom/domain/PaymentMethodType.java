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
 * A PaymentMethodType.
 */
@Entity
@Table(name = "payment_method_type")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "paymentmethodtype")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PaymentMethodType implements Serializable {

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

    @NotNull
    @Column(name = "is_digital", nullable = false)
    private Boolean isDigital;

    @Column(name = "requires_kyc")
    private Boolean requiresKyc;

    @Column(name = "is_instant")
    private Boolean isInstant;

    @Column(name = "logo_url")
    private String logoUrl;

    @Column(name = "icon_url")
    private String iconUrl;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "supported_currencies")
    private String supportedCurrencies;

    @DecimalMin(value = "0")
    @Column(name = "minimum_amount", precision = 21, scale = 2)
    private BigDecimal minimumAmount;

    @DecimalMin(value = "0")
    @Column(name = "maximum_amount", precision = 21, scale = 2)
    private BigDecimal maximumAmount;

    @Size(max = 100)
    @Column(name = "processing_time", length = 100)
    private String processingTime;

    @Column(name = "fees")
    private String fees;

    @Min(value = 0)
    @Max(value = 100)
    @Column(name = "popularity")
    private Integer popularity;

    @Column(name = "age_restriction")
    private Integer ageRestriction;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @OneToMany(mappedBy = "paymentMethodType")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "country", "state", "city", "paymentMethodType", "gateway" }, allowSetters = true)
    private Set<RegionalPaymentMethod> regionalMethods = new HashSet<>();

    @OneToMany(mappedBy = "paymentMethodType")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "createdBy", "modifiedBy", "order", "gateway", "paymentMethodType" }, allowSetters = true)
    private Set<Payment> payments = new HashSet<>();

    @ManyToOne(optional = false)
    @NotNull
    private User createdBy;

    @ManyToOne
    private User modifiedBy;

    @ManyToOne
    @JsonIgnoreProperties(value = { "paymentMethods", "children", "createdBy", "modifiedBy", "parent" }, allowSetters = true)
    private PaymentCategory category;

    @ManyToOne
    @JsonIgnoreProperties(value = { "paymentMethods" }, allowSetters = true)
    private SecurityLevel securityLevel;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public PaymentMethodType id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return this.code;
    }

    public PaymentMethodType code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return this.name;
    }

    public PaymentMethodType name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public PaymentMethodType displayName(String displayName) {
        this.setDisplayName(displayName);
        return this;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getDescription() {
        return this.description;
    }

    public PaymentMethodType description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getIsDigital() {
        return this.isDigital;
    }

    public PaymentMethodType isDigital(Boolean isDigital) {
        this.setIsDigital(isDigital);
        return this;
    }

    public void setIsDigital(Boolean isDigital) {
        this.isDigital = isDigital;
    }

    public Boolean getRequiresKyc() {
        return this.requiresKyc;
    }

    public PaymentMethodType requiresKyc(Boolean requiresKyc) {
        this.setRequiresKyc(requiresKyc);
        return this;
    }

    public void setRequiresKyc(Boolean requiresKyc) {
        this.requiresKyc = requiresKyc;
    }

    public Boolean getIsInstant() {
        return this.isInstant;
    }

    public PaymentMethodType isInstant(Boolean isInstant) {
        this.setIsInstant(isInstant);
        return this;
    }

    public void setIsInstant(Boolean isInstant) {
        this.isInstant = isInstant;
    }

    public String getLogoUrl() {
        return this.logoUrl;
    }

    public PaymentMethodType logoUrl(String logoUrl) {
        this.setLogoUrl(logoUrl);
        return this;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public String getIconUrl() {
        return this.iconUrl;
    }

    public PaymentMethodType iconUrl(String iconUrl) {
        this.setIconUrl(iconUrl);
        return this;
    }

    public void setIconUrl(String iconUrl) {
        this.iconUrl = iconUrl;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public PaymentMethodType isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public String getSupportedCurrencies() {
        return this.supportedCurrencies;
    }

    public PaymentMethodType supportedCurrencies(String supportedCurrencies) {
        this.setSupportedCurrencies(supportedCurrencies);
        return this;
    }

    public void setSupportedCurrencies(String supportedCurrencies) {
        this.supportedCurrencies = supportedCurrencies;
    }

    public BigDecimal getMinimumAmount() {
        return this.minimumAmount;
    }

    public PaymentMethodType minimumAmount(BigDecimal minimumAmount) {
        this.setMinimumAmount(minimumAmount);
        return this;
    }

    public void setMinimumAmount(BigDecimal minimumAmount) {
        this.minimumAmount = minimumAmount;
    }

    public BigDecimal getMaximumAmount() {
        return this.maximumAmount;
    }

    public PaymentMethodType maximumAmount(BigDecimal maximumAmount) {
        this.setMaximumAmount(maximumAmount);
        return this;
    }

    public void setMaximumAmount(BigDecimal maximumAmount) {
        this.maximumAmount = maximumAmount;
    }

    public String getProcessingTime() {
        return this.processingTime;
    }

    public PaymentMethodType processingTime(String processingTime) {
        this.setProcessingTime(processingTime);
        return this;
    }

    public void setProcessingTime(String processingTime) {
        this.processingTime = processingTime;
    }

    public String getFees() {
        return this.fees;
    }

    public PaymentMethodType fees(String fees) {
        this.setFees(fees);
        return this;
    }

    public void setFees(String fees) {
        this.fees = fees;
    }

    public Integer getPopularity() {
        return this.popularity;
    }

    public PaymentMethodType popularity(Integer popularity) {
        this.setPopularity(popularity);
        return this;
    }

    public void setPopularity(Integer popularity) {
        this.popularity = popularity;
    }

    public Integer getAgeRestriction() {
        return this.ageRestriction;
    }

    public PaymentMethodType ageRestriction(Integer ageRestriction) {
        this.setAgeRestriction(ageRestriction);
        return this;
    }

    public void setAgeRestriction(Integer ageRestriction) {
        this.ageRestriction = ageRestriction;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public PaymentMethodType sortOrder(Integer sortOrder) {
        this.setSortOrder(sortOrder);
        return this;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }

    public PaymentMethodType createdAt(Instant createdAt) {
        this.setCreatedAt(createdAt);
        return this;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return this.updatedAt;
    }

    public PaymentMethodType updatedAt(Instant updatedAt) {
        this.setUpdatedAt(updatedAt);
        return this;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Set<RegionalPaymentMethod> getRegionalMethods() {
        return this.regionalMethods;
    }

    public void setRegionalMethods(Set<RegionalPaymentMethod> regionalPaymentMethods) {
        if (this.regionalMethods != null) {
            this.regionalMethods.forEach(i -> i.setPaymentMethodType(null));
        }
        if (regionalPaymentMethods != null) {
            regionalPaymentMethods.forEach(i -> i.setPaymentMethodType(this));
        }
        this.regionalMethods = regionalPaymentMethods;
    }

    public PaymentMethodType regionalMethods(Set<RegionalPaymentMethod> regionalPaymentMethods) {
        this.setRegionalMethods(regionalPaymentMethods);
        return this;
    }

    public PaymentMethodType addRegionalMethods(RegionalPaymentMethod regionalPaymentMethod) {
        this.regionalMethods.add(regionalPaymentMethod);
        regionalPaymentMethod.setPaymentMethodType(this);
        return this;
    }

    public PaymentMethodType removeRegionalMethods(RegionalPaymentMethod regionalPaymentMethod) {
        this.regionalMethods.remove(regionalPaymentMethod);
        regionalPaymentMethod.setPaymentMethodType(null);
        return this;
    }

    public Set<Payment> getPayments() {
        return this.payments;
    }

    public void setPayments(Set<Payment> payments) {
        if (this.payments != null) {
            this.payments.forEach(i -> i.setPaymentMethodType(null));
        }
        if (payments != null) {
            payments.forEach(i -> i.setPaymentMethodType(this));
        }
        this.payments = payments;
    }

    public PaymentMethodType payments(Set<Payment> payments) {
        this.setPayments(payments);
        return this;
    }

    public PaymentMethodType addPayments(Payment payment) {
        this.payments.add(payment);
        payment.setPaymentMethodType(this);
        return this;
    }

    public PaymentMethodType removePayments(Payment payment) {
        this.payments.remove(payment);
        payment.setPaymentMethodType(null);
        return this;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public PaymentMethodType createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public PaymentMethodType modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    public PaymentCategory getCategory() {
        return this.category;
    }

    public void setCategory(PaymentCategory paymentCategory) {
        this.category = paymentCategory;
    }

    public PaymentMethodType category(PaymentCategory paymentCategory) {
        this.setCategory(paymentCategory);
        return this;
    }

    public SecurityLevel getSecurityLevel() {
        return this.securityLevel;
    }

    public void setSecurityLevel(SecurityLevel securityLevel) {
        this.securityLevel = securityLevel;
    }

    public PaymentMethodType securityLevel(SecurityLevel securityLevel) {
        this.setSecurityLevel(securityLevel);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PaymentMethodType)) {
            return false;
        }
        return id != null && id.equals(((PaymentMethodType) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PaymentMethodType{" +
            "id=" + getId() +
            ", code='" + getCode() + "'" +
            ", name='" + getName() + "'" +
            ", displayName='" + getDisplayName() + "'" +
            ", description='" + getDescription() + "'" +
            ", isDigital='" + getIsDigital() + "'" +
            ", requiresKyc='" + getRequiresKyc() + "'" +
            ", isInstant='" + getIsInstant() + "'" +
            ", logoUrl='" + getLogoUrl() + "'" +
            ", iconUrl='" + getIconUrl() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", supportedCurrencies='" + getSupportedCurrencies() + "'" +
            ", minimumAmount=" + getMinimumAmount() +
            ", maximumAmount=" + getMaximumAmount() +
            ", processingTime='" + getProcessingTime() + "'" +
            ", fees='" + getFees() + "'" +
            ", popularity=" + getPopularity() +
            ", ageRestriction=" + getAgeRestriction() +
            ", sortOrder=" + getSortOrder() +
            ", createdAt='" + getCreatedAt() + "'" +
            ", updatedAt='" + getUpdatedAt() + "'" +
            "}";
    }
}
