package com.ecom.service.dto;

import com.ecom.domain.enumeration.GiftCardDeliveryMethod;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.GiftCard} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class GiftCardDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 50)
    private String code;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal balance;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal originalAmount;

    @NotNull
    private Instant issuedDate;

    private Instant activationDate;

    private LocalDate expiryDate;

    @NotNull
    private Boolean isActive;

    @Size(max = 255)
    private String recipientEmail;

    @Size(max = 200)
    private String recipientName;

    @Size(max = 20)
    private String recipientPhone;

    @Size(max = 1000)
    private String message;

    @Size(max = 255)
    private String purchaserEmail;

    @Size(max = 200)
    private String purchaserName;

    @Size(max = 20)
    private String purchaserPhone;

    @NotNull
    private GiftCardDeliveryMethod deliveryMethod;

    private LocalDate scheduledDeliveryDate;

    private Boolean isDelivered;

    private Instant deliveredAt;

    private Instant lastUsedAt;

    @Min(value = 0)
    private Integer usageCount;

    @Size(max = 10)
    private String pin;

    private Boolean isRedeemable;

    private String restrictedCategories;

    @DecimalMin(value = "0")
    private BigDecimal minimumOrderValue;

    private Instant createdAt;

    private Instant updatedAt;

    private UserProfileDTO purchaser;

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

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public BigDecimal getOriginalAmount() {
        return originalAmount;
    }

    public void setOriginalAmount(BigDecimal originalAmount) {
        this.originalAmount = originalAmount;
    }

    public Instant getIssuedDate() {
        return issuedDate;
    }

    public void setIssuedDate(Instant issuedDate) {
        this.issuedDate = issuedDate;
    }

    public Instant getActivationDate() {
        return activationDate;
    }

    public void setActivationDate(Instant activationDate) {
        this.activationDate = activationDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public void setRecipientEmail(String recipientEmail) {
        this.recipientEmail = recipientEmail;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    public String getRecipientPhone() {
        return recipientPhone;
    }

    public void setRecipientPhone(String recipientPhone) {
        this.recipientPhone = recipientPhone;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPurchaserEmail() {
        return purchaserEmail;
    }

    public void setPurchaserEmail(String purchaserEmail) {
        this.purchaserEmail = purchaserEmail;
    }

    public String getPurchaserName() {
        return purchaserName;
    }

    public void setPurchaserName(String purchaserName) {
        this.purchaserName = purchaserName;
    }

    public String getPurchaserPhone() {
        return purchaserPhone;
    }

    public void setPurchaserPhone(String purchaserPhone) {
        this.purchaserPhone = purchaserPhone;
    }

    public GiftCardDeliveryMethod getDeliveryMethod() {
        return deliveryMethod;
    }

    public void setDeliveryMethod(GiftCardDeliveryMethod deliveryMethod) {
        this.deliveryMethod = deliveryMethod;
    }

    public LocalDate getScheduledDeliveryDate() {
        return scheduledDeliveryDate;
    }

    public void setScheduledDeliveryDate(LocalDate scheduledDeliveryDate) {
        this.scheduledDeliveryDate = scheduledDeliveryDate;
    }

    public Boolean getIsDelivered() {
        return isDelivered;
    }

    public void setIsDelivered(Boolean isDelivered) {
        this.isDelivered = isDelivered;
    }

    public Instant getDeliveredAt() {
        return deliveredAt;
    }

    public void setDeliveredAt(Instant deliveredAt) {
        this.deliveredAt = deliveredAt;
    }

    public Instant getLastUsedAt() {
        return lastUsedAt;
    }

    public void setLastUsedAt(Instant lastUsedAt) {
        this.lastUsedAt = lastUsedAt;
    }

    public Integer getUsageCount() {
        return usageCount;
    }

    public void setUsageCount(Integer usageCount) {
        this.usageCount = usageCount;
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public Boolean getIsRedeemable() {
        return isRedeemable;
    }

    public void setIsRedeemable(Boolean isRedeemable) {
        this.isRedeemable = isRedeemable;
    }

    public String getRestrictedCategories() {
        return restrictedCategories;
    }

    public void setRestrictedCategories(String restrictedCategories) {
        this.restrictedCategories = restrictedCategories;
    }

    public BigDecimal getMinimumOrderValue() {
        return minimumOrderValue;
    }

    public void setMinimumOrderValue(BigDecimal minimumOrderValue) {
        this.minimumOrderValue = minimumOrderValue;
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

    public UserProfileDTO getPurchaser() {
        return purchaser;
    }

    public void setPurchaser(UserProfileDTO purchaser) {
        this.purchaser = purchaser;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GiftCardDTO)) {
            return false;
        }

        GiftCardDTO giftCardDTO = (GiftCardDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, giftCardDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "GiftCardDTO{" +
            "id=" + getId() +
            ", code='" + getCode() + "'" +
            ", balance=" + getBalance() +
            ", originalAmount=" + getOriginalAmount() +
            ", issuedDate='" + getIssuedDate() + "'" +
            ", activationDate='" + getActivationDate() + "'" +
            ", expiryDate='" + getExpiryDate() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", recipientEmail='" + getRecipientEmail() + "'" +
            ", recipientName='" + getRecipientName() + "'" +
            ", recipientPhone='" + getRecipientPhone() + "'" +
            ", message='" + getMessage() + "'" +
            ", purchaserEmail='" + getPurchaserEmail() + "'" +
            ", purchaserName='" + getPurchaserName() + "'" +
            ", purchaserPhone='" + getPurchaserPhone() + "'" +
            ", deliveryMethod='" + getDeliveryMethod() + "'" +
            ", scheduledDeliveryDate='" + getScheduledDeliveryDate() + "'" +
            ", isDelivered='" + getIsDelivered() + "'" +
            ", deliveredAt='" + getDeliveredAt() + "'" +
            ", lastUsedAt='" + getLastUsedAt() + "'" +
            ", usageCount=" + getUsageCount() +
            ", pin='" + getPin() + "'" +
            ", isRedeemable='" + getIsRedeemable() + "'" +
            ", restrictedCategories='" + getRestrictedCategories() + "'" +
            ", minimumOrderValue=" + getMinimumOrderValue() +
            ", createdAt='" + getCreatedAt() + "'" +
            ", updatedAt='" + getUpdatedAt() + "'" +
            ", purchaser=" + getPurchaser() +
            "}";
    }
}
