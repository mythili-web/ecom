package com.ecom.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.math.BigDecimal;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A RegionalPaymentMethod.
 */
@Entity
@Table(name = "regional_payment_method")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "regionalpaymentmethod")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class RegionalPaymentMethod implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "is_default")
    private Boolean isDefault;

    @Column(name = "is_popular")
    private Boolean isPopular;

    @Min(value = 1)
    @Column(name = "display_order")
    private Integer displayOrder;

    @Size(max = 100)
    @Column(name = "local_name", length = 100)
    private String localName;

    @Size(max = 500)
    @Column(name = "local_description", length = 500)
    private String localDescription;

    @DecimalMin(value = "0")
    @Column(name = "minimum_amount", precision = 21, scale = 2)
    private BigDecimal minimumAmount;

    @DecimalMin(value = "0")
    @Column(name = "maximum_amount", precision = 21, scale = 2)
    private BigDecimal maximumAmount;

    @DecimalMin(value = "0")
    @Column(name = "daily_limit", precision = 21, scale = 2)
    private BigDecimal dailyLimit;

    @DecimalMin(value = "0")
    @Column(name = "monthly_limit", precision = 21, scale = 2)
    private BigDecimal monthlyLimit;

    @Column(name = "fees")
    private String fees;

    @Size(max = 500)
    @Column(name = "promotional_offer", length = 500)
    private String promotionalOffer;

    @Size(max = 1000)
    @Column(name = "compliance_notes", length = 1000)
    private String complianceNotes;

    @Column(name = "kyc_required")
    private Boolean kycRequired;

    @Column(name = "tax_applicable")
    private Boolean taxApplicable;

    @Column(name = "holiday_restrictions")
    private String holidayRestrictions;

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
        value = { "regionalMethods", "payments", "createdBy", "modifiedBy", "category", "securityLevel" },
        allowSetters = true
    )
    private PaymentMethodType paymentMethodType;

    @ManyToOne
    @JsonIgnoreProperties(value = { "supportedMethods", "payments", "createdBy", "modifiedBy", "country" }, allowSetters = true)
    private PaymentGateway gateway;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public RegionalPaymentMethod id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public RegionalPaymentMethod isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getIsDefault() {
        return this.isDefault;
    }

    public RegionalPaymentMethod isDefault(Boolean isDefault) {
        this.setIsDefault(isDefault);
        return this;
    }

    public void setIsDefault(Boolean isDefault) {
        this.isDefault = isDefault;
    }

    public Boolean getIsPopular() {
        return this.isPopular;
    }

    public RegionalPaymentMethod isPopular(Boolean isPopular) {
        this.setIsPopular(isPopular);
        return this;
    }

    public void setIsPopular(Boolean isPopular) {
        this.isPopular = isPopular;
    }

    public Integer getDisplayOrder() {
        return this.displayOrder;
    }

    public RegionalPaymentMethod displayOrder(Integer displayOrder) {
        this.setDisplayOrder(displayOrder);
        return this;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    public String getLocalName() {
        return this.localName;
    }

    public RegionalPaymentMethod localName(String localName) {
        this.setLocalName(localName);
        return this;
    }

    public void setLocalName(String localName) {
        this.localName = localName;
    }

    public String getLocalDescription() {
        return this.localDescription;
    }

    public RegionalPaymentMethod localDescription(String localDescription) {
        this.setLocalDescription(localDescription);
        return this;
    }

    public void setLocalDescription(String localDescription) {
        this.localDescription = localDescription;
    }

    public BigDecimal getMinimumAmount() {
        return this.minimumAmount;
    }

    public RegionalPaymentMethod minimumAmount(BigDecimal minimumAmount) {
        this.setMinimumAmount(minimumAmount);
        return this;
    }

    public void setMinimumAmount(BigDecimal minimumAmount) {
        this.minimumAmount = minimumAmount;
    }

    public BigDecimal getMaximumAmount() {
        return this.maximumAmount;
    }

    public RegionalPaymentMethod maximumAmount(BigDecimal maximumAmount) {
        this.setMaximumAmount(maximumAmount);
        return this;
    }

    public void setMaximumAmount(BigDecimal maximumAmount) {
        this.maximumAmount = maximumAmount;
    }

    public BigDecimal getDailyLimit() {
        return this.dailyLimit;
    }

    public RegionalPaymentMethod dailyLimit(BigDecimal dailyLimit) {
        this.setDailyLimit(dailyLimit);
        return this;
    }

    public void setDailyLimit(BigDecimal dailyLimit) {
        this.dailyLimit = dailyLimit;
    }

    public BigDecimal getMonthlyLimit() {
        return this.monthlyLimit;
    }

    public RegionalPaymentMethod monthlyLimit(BigDecimal monthlyLimit) {
        this.setMonthlyLimit(monthlyLimit);
        return this;
    }

    public void setMonthlyLimit(BigDecimal monthlyLimit) {
        this.monthlyLimit = monthlyLimit;
    }

    public String getFees() {
        return this.fees;
    }

    public RegionalPaymentMethod fees(String fees) {
        this.setFees(fees);
        return this;
    }

    public void setFees(String fees) {
        this.fees = fees;
    }

    public String getPromotionalOffer() {
        return this.promotionalOffer;
    }

    public RegionalPaymentMethod promotionalOffer(String promotionalOffer) {
        this.setPromotionalOffer(promotionalOffer);
        return this;
    }

    public void setPromotionalOffer(String promotionalOffer) {
        this.promotionalOffer = promotionalOffer;
    }

    public String getComplianceNotes() {
        return this.complianceNotes;
    }

    public RegionalPaymentMethod complianceNotes(String complianceNotes) {
        this.setComplianceNotes(complianceNotes);
        return this;
    }

    public void setComplianceNotes(String complianceNotes) {
        this.complianceNotes = complianceNotes;
    }

    public Boolean getKycRequired() {
        return this.kycRequired;
    }

    public RegionalPaymentMethod kycRequired(Boolean kycRequired) {
        this.setKycRequired(kycRequired);
        return this;
    }

    public void setKycRequired(Boolean kycRequired) {
        this.kycRequired = kycRequired;
    }

    public Boolean getTaxApplicable() {
        return this.taxApplicable;
    }

    public RegionalPaymentMethod taxApplicable(Boolean taxApplicable) {
        this.setTaxApplicable(taxApplicable);
        return this;
    }

    public void setTaxApplicable(Boolean taxApplicable) {
        this.taxApplicable = taxApplicable;
    }

    public String getHolidayRestrictions() {
        return this.holidayRestrictions;
    }

    public RegionalPaymentMethod holidayRestrictions(String holidayRestrictions) {
        this.setHolidayRestrictions(holidayRestrictions);
        return this;
    }

    public void setHolidayRestrictions(String holidayRestrictions) {
        this.holidayRestrictions = holidayRestrictions;
    }

    public Country getCountry() {
        return this.country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }

    public RegionalPaymentMethod country(Country country) {
        this.setCountry(country);
        return this;
    }

    public State getState() {
        return this.state;
    }

    public void setState(State state) {
        this.state = state;
    }

    public RegionalPaymentMethod state(State state) {
        this.setState(state);
        return this;
    }

    public City getCity() {
        return this.city;
    }

    public void setCity(City city) {
        this.city = city;
    }

    public RegionalPaymentMethod city(City city) {
        this.setCity(city);
        return this;
    }

    public PaymentMethodType getPaymentMethodType() {
        return this.paymentMethodType;
    }

    public void setPaymentMethodType(PaymentMethodType paymentMethodType) {
        this.paymentMethodType = paymentMethodType;
    }

    public RegionalPaymentMethod paymentMethodType(PaymentMethodType paymentMethodType) {
        this.setPaymentMethodType(paymentMethodType);
        return this;
    }

    public PaymentGateway getGateway() {
        return this.gateway;
    }

    public void setGateway(PaymentGateway paymentGateway) {
        this.gateway = paymentGateway;
    }

    public RegionalPaymentMethod gateway(PaymentGateway paymentGateway) {
        this.setGateway(paymentGateway);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RegionalPaymentMethod)) {
            return false;
        }
        return id != null && id.equals(((RegionalPaymentMethod) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "RegionalPaymentMethod{" +
            "id=" + getId() +
            ", isActive='" + getIsActive() + "'" +
            ", isDefault='" + getIsDefault() + "'" +
            ", isPopular='" + getIsPopular() + "'" +
            ", displayOrder=" + getDisplayOrder() +
            ", localName='" + getLocalName() + "'" +
            ", localDescription='" + getLocalDescription() + "'" +
            ", minimumAmount=" + getMinimumAmount() +
            ", maximumAmount=" + getMaximumAmount() +
            ", dailyLimit=" + getDailyLimit() +
            ", monthlyLimit=" + getMonthlyLimit() +
            ", fees='" + getFees() + "'" +
            ", promotionalOffer='" + getPromotionalOffer() + "'" +
            ", complianceNotes='" + getComplianceNotes() + "'" +
            ", kycRequired='" + getKycRequired() + "'" +
            ", taxApplicable='" + getTaxApplicable() + "'" +
            ", holidayRestrictions='" + getHolidayRestrictions() + "'" +
            "}";
    }
}
