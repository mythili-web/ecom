package com.ecom.service.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.RegionalPaymentMethod} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class RegionalPaymentMethodDTO implements Serializable {

    private Long id;

    @NotNull
    private Boolean isActive;

    private Boolean isDefault;

    private Boolean isPopular;

    @Min(value = 1)
    private Integer displayOrder;

    @Size(max = 100)
    private String localName;

    @Size(max = 500)
    private String localDescription;

    @DecimalMin(value = "0")
    private BigDecimal minimumAmount;

    @DecimalMin(value = "0")
    private BigDecimal maximumAmount;

    @DecimalMin(value = "0")
    private BigDecimal dailyLimit;

    @DecimalMin(value = "0")
    private BigDecimal monthlyLimit;

    private String fees;

    @Size(max = 500)
    private String promotionalOffer;

    @Size(max = 1000)
    private String complianceNotes;

    private Boolean kycRequired;

    private Boolean taxApplicable;

    private String holidayRestrictions;

    private CountryDTO country;

    private StateDTO state;

    private CityDTO city;

    private PaymentMethodTypeDTO paymentMethodType;

    private PaymentGatewayDTO gateway;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getIsDefault() {
        return isDefault;
    }

    public void setIsDefault(Boolean isDefault) {
        this.isDefault = isDefault;
    }

    public Boolean getIsPopular() {
        return isPopular;
    }

    public void setIsPopular(Boolean isPopular) {
        this.isPopular = isPopular;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    public String getLocalName() {
        return localName;
    }

    public void setLocalName(String localName) {
        this.localName = localName;
    }

    public String getLocalDescription() {
        return localDescription;
    }

    public void setLocalDescription(String localDescription) {
        this.localDescription = localDescription;
    }

    public BigDecimal getMinimumAmount() {
        return minimumAmount;
    }

    public void setMinimumAmount(BigDecimal minimumAmount) {
        this.minimumAmount = minimumAmount;
    }

    public BigDecimal getMaximumAmount() {
        return maximumAmount;
    }

    public void setMaximumAmount(BigDecimal maximumAmount) {
        this.maximumAmount = maximumAmount;
    }

    public BigDecimal getDailyLimit() {
        return dailyLimit;
    }

    public void setDailyLimit(BigDecimal dailyLimit) {
        this.dailyLimit = dailyLimit;
    }

    public BigDecimal getMonthlyLimit() {
        return monthlyLimit;
    }

    public void setMonthlyLimit(BigDecimal monthlyLimit) {
        this.monthlyLimit = monthlyLimit;
    }

    public String getFees() {
        return fees;
    }

    public void setFees(String fees) {
        this.fees = fees;
    }

    public String getPromotionalOffer() {
        return promotionalOffer;
    }

    public void setPromotionalOffer(String promotionalOffer) {
        this.promotionalOffer = promotionalOffer;
    }

    public String getComplianceNotes() {
        return complianceNotes;
    }

    public void setComplianceNotes(String complianceNotes) {
        this.complianceNotes = complianceNotes;
    }

    public Boolean getKycRequired() {
        return kycRequired;
    }

    public void setKycRequired(Boolean kycRequired) {
        this.kycRequired = kycRequired;
    }

    public Boolean getTaxApplicable() {
        return taxApplicable;
    }

    public void setTaxApplicable(Boolean taxApplicable) {
        this.taxApplicable = taxApplicable;
    }

    public String getHolidayRestrictions() {
        return holidayRestrictions;
    }

    public void setHolidayRestrictions(String holidayRestrictions) {
        this.holidayRestrictions = holidayRestrictions;
    }

    public CountryDTO getCountry() {
        return country;
    }

    public void setCountry(CountryDTO country) {
        this.country = country;
    }

    public StateDTO getState() {
        return state;
    }

    public void setState(StateDTO state) {
        this.state = state;
    }

    public CityDTO getCity() {
        return city;
    }

    public void setCity(CityDTO city) {
        this.city = city;
    }

    public PaymentMethodTypeDTO getPaymentMethodType() {
        return paymentMethodType;
    }

    public void setPaymentMethodType(PaymentMethodTypeDTO paymentMethodType) {
        this.paymentMethodType = paymentMethodType;
    }

    public PaymentGatewayDTO getGateway() {
        return gateway;
    }

    public void setGateway(PaymentGatewayDTO gateway) {
        this.gateway = gateway;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RegionalPaymentMethodDTO)) {
            return false;
        }

        RegionalPaymentMethodDTO regionalPaymentMethodDTO = (RegionalPaymentMethodDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, regionalPaymentMethodDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "RegionalPaymentMethodDTO{" +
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
            ", country=" + getCountry() +
            ", state=" + getState() +
            ", city=" + getCity() +
            ", paymentMethodType=" + getPaymentMethodType() +
            ", gateway=" + getGateway() +
            "}";
    }
}
