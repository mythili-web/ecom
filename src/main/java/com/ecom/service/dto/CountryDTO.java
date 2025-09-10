package com.ecom.service.dto;

import com.ecom.domain.enumeration.AuthMethod;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.Country} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class CountryDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 100)
    private String name;

    @NotNull
    @Size(max = 3)
    private String code;

    @NotNull
    @Size(max = 5)
    private String phoneCode;

    @NotNull
    @Size(max = 3)
    private String currency;

    @NotNull
    private String timezone;

    @NotNull
    private String dateFormat;

    @NotNull
    private Boolean isActive;

    private String supportedPaymentGateways;

    private String supportedLanguages;

    private Double taxRate;

    @NotNull
    private AuthMethod primaryAuthMethod;

    private AuthMethod secondaryAuthMethod;

    @Size(max = 50)
    private String phoneNumberFormat;

    @NotNull
    private Boolean requirePhoneVerification;

    @NotNull
    private Boolean requireEmailVerification;

    @NotNull
    private Boolean allowSocialLogin;

    private String supportedSocialProviders;

    @Min(value = 4)
    @Max(value = 8)
    private Integer otpLength;

    @Min(value = 1)
    @Max(value = 30)
    private Integer otpExpiryMinutes;

    @NotNull
    private Instant createdDate;

    private Instant modifiedDate;

    private UserDTO createdBy;

    private UserDTO modifiedBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getPhoneCode() {
        return phoneCode;
    }

    public void setPhoneCode(String phoneCode) {
        this.phoneCode = phoneCode;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public String getDateFormat() {
        return dateFormat;
    }

    public void setDateFormat(String dateFormat) {
        this.dateFormat = dateFormat;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public String getSupportedPaymentGateways() {
        return supportedPaymentGateways;
    }

    public void setSupportedPaymentGateways(String supportedPaymentGateways) {
        this.supportedPaymentGateways = supportedPaymentGateways;
    }

    public String getSupportedLanguages() {
        return supportedLanguages;
    }

    public void setSupportedLanguages(String supportedLanguages) {
        this.supportedLanguages = supportedLanguages;
    }

    public Double getTaxRate() {
        return taxRate;
    }

    public void setTaxRate(Double taxRate) {
        this.taxRate = taxRate;
    }

    public AuthMethod getPrimaryAuthMethod() {
        return primaryAuthMethod;
    }

    public void setPrimaryAuthMethod(AuthMethod primaryAuthMethod) {
        this.primaryAuthMethod = primaryAuthMethod;
    }

    public AuthMethod getSecondaryAuthMethod() {
        return secondaryAuthMethod;
    }

    public void setSecondaryAuthMethod(AuthMethod secondaryAuthMethod) {
        this.secondaryAuthMethod = secondaryAuthMethod;
    }

    public String getPhoneNumberFormat() {
        return phoneNumberFormat;
    }

    public void setPhoneNumberFormat(String phoneNumberFormat) {
        this.phoneNumberFormat = phoneNumberFormat;
    }

    public Boolean getRequirePhoneVerification() {
        return requirePhoneVerification;
    }

    public void setRequirePhoneVerification(Boolean requirePhoneVerification) {
        this.requirePhoneVerification = requirePhoneVerification;
    }

    public Boolean getRequireEmailVerification() {
        return requireEmailVerification;
    }

    public void setRequireEmailVerification(Boolean requireEmailVerification) {
        this.requireEmailVerification = requireEmailVerification;
    }

    public Boolean getAllowSocialLogin() {
        return allowSocialLogin;
    }

    public void setAllowSocialLogin(Boolean allowSocialLogin) {
        this.allowSocialLogin = allowSocialLogin;
    }

    public String getSupportedSocialProviders() {
        return supportedSocialProviders;
    }

    public void setSupportedSocialProviders(String supportedSocialProviders) {
        this.supportedSocialProviders = supportedSocialProviders;
    }

    public Integer getOtpLength() {
        return otpLength;
    }

    public void setOtpLength(Integer otpLength) {
        this.otpLength = otpLength;
    }

    public Integer getOtpExpiryMinutes() {
        return otpExpiryMinutes;
    }

    public void setOtpExpiryMinutes(Integer otpExpiryMinutes) {
        this.otpExpiryMinutes = otpExpiryMinutes;
    }

    public Instant getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return modifiedDate;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public UserDTO getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UserDTO createdBy) {
        this.createdBy = createdBy;
    }

    public UserDTO getModifiedBy() {
        return modifiedBy;
    }

    public void setModifiedBy(UserDTO modifiedBy) {
        this.modifiedBy = modifiedBy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CountryDTO)) {
            return false;
        }

        CountryDTO countryDTO = (CountryDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, countryDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "CountryDTO{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            ", phoneCode='" + getPhoneCode() + "'" +
            ", currency='" + getCurrency() + "'" +
            ", timezone='" + getTimezone() + "'" +
            ", dateFormat='" + getDateFormat() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", supportedPaymentGateways='" + getSupportedPaymentGateways() + "'" +
            ", supportedLanguages='" + getSupportedLanguages() + "'" +
            ", taxRate=" + getTaxRate() +
            ", primaryAuthMethod='" + getPrimaryAuthMethod() + "'" +
            ", secondaryAuthMethod='" + getSecondaryAuthMethod() + "'" +
            ", phoneNumberFormat='" + getPhoneNumberFormat() + "'" +
            ", requirePhoneVerification='" + getRequirePhoneVerification() + "'" +
            ", requireEmailVerification='" + getRequireEmailVerification() + "'" +
            ", allowSocialLogin='" + getAllowSocialLogin() + "'" +
            ", supportedSocialProviders='" + getSupportedSocialProviders() + "'" +
            ", otpLength=" + getOtpLength() +
            ", otpExpiryMinutes=" + getOtpExpiryMinutes() +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            ", createdBy=" + getCreatedBy() +
            ", modifiedBy=" + getModifiedBy() +
            "}";
    }
}
