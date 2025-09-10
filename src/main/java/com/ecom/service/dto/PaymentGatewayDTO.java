package com.ecom.service.dto;

import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.PaymentGateway} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PaymentGatewayDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 100)
    private String name;

    @NotNull
    @Size(max = 50)
    private String code;

    @Size(max = 500)
    private String description;

    @NotNull
    private Boolean isActive;

    private String supportedCurrencies;

    private String supportedCountries;

    private String logoUrl;

    private String websiteUrl;

    @Size(max = 20)
    private String apiVersion;

    private Boolean testMode;

    private String configuration;

    @Size(max = 100)
    private String processingTime;

    private Integer sortOrder;

    private String globalFees;

    private Boolean requiresSsl;

    private String webhookUrl;

    @Size(max = 255)
    private String supportEmail;

    @Size(max = 50)
    private String supportPhone;

    @NotNull
    private Instant createdDate;

    private Instant modifiedDate;

    private UserDTO createdBy;

    private UserDTO modifiedBy;

    private CountryDTO country;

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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public String getSupportedCurrencies() {
        return supportedCurrencies;
    }

    public void setSupportedCurrencies(String supportedCurrencies) {
        this.supportedCurrencies = supportedCurrencies;
    }

    public String getSupportedCountries() {
        return supportedCountries;
    }

    public void setSupportedCountries(String supportedCountries) {
        this.supportedCountries = supportedCountries;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public String getWebsiteUrl() {
        return websiteUrl;
    }

    public void setWebsiteUrl(String websiteUrl) {
        this.websiteUrl = websiteUrl;
    }

    public String getApiVersion() {
        return apiVersion;
    }

    public void setApiVersion(String apiVersion) {
        this.apiVersion = apiVersion;
    }

    public Boolean getTestMode() {
        return testMode;
    }

    public void setTestMode(Boolean testMode) {
        this.testMode = testMode;
    }

    public String getConfiguration() {
        return configuration;
    }

    public void setConfiguration(String configuration) {
        this.configuration = configuration;
    }

    public String getProcessingTime() {
        return processingTime;
    }

    public void setProcessingTime(String processingTime) {
        this.processingTime = processingTime;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getGlobalFees() {
        return globalFees;
    }

    public void setGlobalFees(String globalFees) {
        this.globalFees = globalFees;
    }

    public Boolean getRequiresSsl() {
        return requiresSsl;
    }

    public void setRequiresSsl(Boolean requiresSsl) {
        this.requiresSsl = requiresSsl;
    }

    public String getWebhookUrl() {
        return webhookUrl;
    }

    public void setWebhookUrl(String webhookUrl) {
        this.webhookUrl = webhookUrl;
    }

    public String getSupportEmail() {
        return supportEmail;
    }

    public void setSupportEmail(String supportEmail) {
        this.supportEmail = supportEmail;
    }

    public String getSupportPhone() {
        return supportPhone;
    }

    public void setSupportPhone(String supportPhone) {
        this.supportPhone = supportPhone;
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

    public CountryDTO getCountry() {
        return country;
    }

    public void setCountry(CountryDTO country) {
        this.country = country;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PaymentGatewayDTO)) {
            return false;
        }

        PaymentGatewayDTO paymentGatewayDTO = (PaymentGatewayDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, paymentGatewayDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PaymentGatewayDTO{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            ", description='" + getDescription() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", supportedCurrencies='" + getSupportedCurrencies() + "'" +
            ", supportedCountries='" + getSupportedCountries() + "'" +
            ", logoUrl='" + getLogoUrl() + "'" +
            ", websiteUrl='" + getWebsiteUrl() + "'" +
            ", apiVersion='" + getApiVersion() + "'" +
            ", testMode='" + getTestMode() + "'" +
            ", configuration='" + getConfiguration() + "'" +
            ", processingTime='" + getProcessingTime() + "'" +
            ", sortOrder=" + getSortOrder() +
            ", globalFees='" + getGlobalFees() + "'" +
            ", requiresSsl='" + getRequiresSsl() + "'" +
            ", webhookUrl='" + getWebhookUrl() + "'" +
            ", supportEmail='" + getSupportEmail() + "'" +
            ", supportPhone='" + getSupportPhone() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            ", createdBy=" + getCreatedBy() +
            ", modifiedBy=" + getModifiedBy() +
            ", country=" + getCountry() +
            "}";
    }
}
