package com.ecom.service.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.PaymentMethodType} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PaymentMethodTypeDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 50)
    private String code;

    @NotNull
    @Size(max = 100)
    private String name;

    @NotNull
    @Size(max = 100)
    private String displayName;

    @Size(max = 500)
    private String description;

    @NotNull
    private Boolean isDigital;

    private Boolean requiresKyc;

    private Boolean isInstant;

    private String logoUrl;

    private String iconUrl;

    @NotNull
    private Boolean isActive;

    private String supportedCurrencies;

    @DecimalMin(value = "0")
    private BigDecimal minimumAmount;

    @DecimalMin(value = "0")
    private BigDecimal maximumAmount;

    @Size(max = 100)
    private String processingTime;

    private String fees;

    @Min(value = 0)
    @Max(value = 100)
    private Integer popularity;

    private Integer ageRestriction;

    private Integer sortOrder;

    private Instant createdAt;

    private Instant updatedAt;

    private UserDTO createdBy;

    private UserDTO modifiedBy;

    private PaymentCategoryDTO category;

    private SecurityLevelDTO securityLevel;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getIsDigital() {
        return isDigital;
    }

    public void setIsDigital(Boolean isDigital) {
        this.isDigital = isDigital;
    }

    public Boolean getRequiresKyc() {
        return requiresKyc;
    }

    public void setRequiresKyc(Boolean requiresKyc) {
        this.requiresKyc = requiresKyc;
    }

    public Boolean getIsInstant() {
        return isInstant;
    }

    public void setIsInstant(Boolean isInstant) {
        this.isInstant = isInstant;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public String getIconUrl() {
        return iconUrl;
    }

    public void setIconUrl(String iconUrl) {
        this.iconUrl = iconUrl;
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

    public String getProcessingTime() {
        return processingTime;
    }

    public void setProcessingTime(String processingTime) {
        this.processingTime = processingTime;
    }

    public String getFees() {
        return fees;
    }

    public void setFees(String fees) {
        this.fees = fees;
    }

    public Integer getPopularity() {
        return popularity;
    }

    public void setPopularity(Integer popularity) {
        this.popularity = popularity;
    }

    public Integer getAgeRestriction() {
        return ageRestriction;
    }

    public void setAgeRestriction(Integer ageRestriction) {
        this.ageRestriction = ageRestriction;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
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

    public PaymentCategoryDTO getCategory() {
        return category;
    }

    public void setCategory(PaymentCategoryDTO category) {
        this.category = category;
    }

    public SecurityLevelDTO getSecurityLevel() {
        return securityLevel;
    }

    public void setSecurityLevel(SecurityLevelDTO securityLevel) {
        this.securityLevel = securityLevel;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PaymentMethodTypeDTO)) {
            return false;
        }

        PaymentMethodTypeDTO paymentMethodTypeDTO = (PaymentMethodTypeDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, paymentMethodTypeDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PaymentMethodTypeDTO{" +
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
            ", createdBy=" + getCreatedBy() +
            ", modifiedBy=" + getModifiedBy() +
            ", category=" + getCategory() +
            ", securityLevel=" + getSecurityLevel() +
            "}";
    }
}
