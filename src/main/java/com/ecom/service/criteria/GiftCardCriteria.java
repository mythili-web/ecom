package com.ecom.service.criteria;

import com.ecom.domain.enumeration.GiftCardDeliveryMethod;
import java.io.Serializable;
import java.util.Objects;
import org.springdoc.api.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.ecom.domain.GiftCard} entity. This class is used
 * in {@link com.ecom.web.rest.GiftCardResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /gift-cards?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class GiftCardCriteria implements Serializable, Criteria {

    /**
     * Class for filtering GiftCardDeliveryMethod
     */
    public static class GiftCardDeliveryMethodFilter extends Filter<GiftCardDeliveryMethod> {

        public GiftCardDeliveryMethodFilter() {}

        public GiftCardDeliveryMethodFilter(GiftCardDeliveryMethodFilter filter) {
            super(filter);
        }

        @Override
        public GiftCardDeliveryMethodFilter copy() {
            return new GiftCardDeliveryMethodFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter code;

    private BigDecimalFilter balance;

    private BigDecimalFilter originalAmount;

    private InstantFilter issuedDate;

    private InstantFilter activationDate;

    private LocalDateFilter expiryDate;

    private BooleanFilter isActive;

    private StringFilter recipientEmail;

    private StringFilter recipientName;

    private StringFilter recipientPhone;

    private StringFilter message;

    private StringFilter purchaserEmail;

    private StringFilter purchaserName;

    private StringFilter purchaserPhone;

    private GiftCardDeliveryMethodFilter deliveryMethod;

    private LocalDateFilter scheduledDeliveryDate;

    private BooleanFilter isDelivered;

    private InstantFilter deliveredAt;

    private InstantFilter lastUsedAt;

    private IntegerFilter usageCount;

    private StringFilter pin;

    private BooleanFilter isRedeemable;

    private StringFilter restrictedCategories;

    private BigDecimalFilter minimumOrderValue;

    private InstantFilter createdAt;

    private InstantFilter updatedAt;

    private LongFilter transactionsId;

    private LongFilter designId;

    private LongFilter purchaserId;

    private Boolean distinct;

    public GiftCardCriteria() {}

    public GiftCardCriteria(GiftCardCriteria other) {
        this.id = other.id == null ? null : other.id.copy();
        this.code = other.code == null ? null : other.code.copy();
        this.balance = other.balance == null ? null : other.balance.copy();
        this.originalAmount = other.originalAmount == null ? null : other.originalAmount.copy();
        this.issuedDate = other.issuedDate == null ? null : other.issuedDate.copy();
        this.activationDate = other.activationDate == null ? null : other.activationDate.copy();
        this.expiryDate = other.expiryDate == null ? null : other.expiryDate.copy();
        this.isActive = other.isActive == null ? null : other.isActive.copy();
        this.recipientEmail = other.recipientEmail == null ? null : other.recipientEmail.copy();
        this.recipientName = other.recipientName == null ? null : other.recipientName.copy();
        this.recipientPhone = other.recipientPhone == null ? null : other.recipientPhone.copy();
        this.message = other.message == null ? null : other.message.copy();
        this.purchaserEmail = other.purchaserEmail == null ? null : other.purchaserEmail.copy();
        this.purchaserName = other.purchaserName == null ? null : other.purchaserName.copy();
        this.purchaserPhone = other.purchaserPhone == null ? null : other.purchaserPhone.copy();
        this.deliveryMethod = other.deliveryMethod == null ? null : other.deliveryMethod.copy();
        this.scheduledDeliveryDate = other.scheduledDeliveryDate == null ? null : other.scheduledDeliveryDate.copy();
        this.isDelivered = other.isDelivered == null ? null : other.isDelivered.copy();
        this.deliveredAt = other.deliveredAt == null ? null : other.deliveredAt.copy();
        this.lastUsedAt = other.lastUsedAt == null ? null : other.lastUsedAt.copy();
        this.usageCount = other.usageCount == null ? null : other.usageCount.copy();
        this.pin = other.pin == null ? null : other.pin.copy();
        this.isRedeemable = other.isRedeemable == null ? null : other.isRedeemable.copy();
        this.restrictedCategories = other.restrictedCategories == null ? null : other.restrictedCategories.copy();
        this.minimumOrderValue = other.minimumOrderValue == null ? null : other.minimumOrderValue.copy();
        this.createdAt = other.createdAt == null ? null : other.createdAt.copy();
        this.updatedAt = other.updatedAt == null ? null : other.updatedAt.copy();
        this.transactionsId = other.transactionsId == null ? null : other.transactionsId.copy();
        this.designId = other.designId == null ? null : other.designId.copy();
        this.purchaserId = other.purchaserId == null ? null : other.purchaserId.copy();
        this.distinct = other.distinct;
    }

    @Override
    public GiftCardCriteria copy() {
        return new GiftCardCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public LongFilter id() {
        if (id == null) {
            id = new LongFilter();
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public StringFilter getCode() {
        return code;
    }

    public StringFilter code() {
        if (code == null) {
            code = new StringFilter();
        }
        return code;
    }

    public void setCode(StringFilter code) {
        this.code = code;
    }

    public BigDecimalFilter getBalance() {
        return balance;
    }

    public BigDecimalFilter balance() {
        if (balance == null) {
            balance = new BigDecimalFilter();
        }
        return balance;
    }

    public void setBalance(BigDecimalFilter balance) {
        this.balance = balance;
    }

    public BigDecimalFilter getOriginalAmount() {
        return originalAmount;
    }

    public BigDecimalFilter originalAmount() {
        if (originalAmount == null) {
            originalAmount = new BigDecimalFilter();
        }
        return originalAmount;
    }

    public void setOriginalAmount(BigDecimalFilter originalAmount) {
        this.originalAmount = originalAmount;
    }

    public InstantFilter getIssuedDate() {
        return issuedDate;
    }

    public InstantFilter issuedDate() {
        if (issuedDate == null) {
            issuedDate = new InstantFilter();
        }
        return issuedDate;
    }

    public void setIssuedDate(InstantFilter issuedDate) {
        this.issuedDate = issuedDate;
    }

    public InstantFilter getActivationDate() {
        return activationDate;
    }

    public InstantFilter activationDate() {
        if (activationDate == null) {
            activationDate = new InstantFilter();
        }
        return activationDate;
    }

    public void setActivationDate(InstantFilter activationDate) {
        this.activationDate = activationDate;
    }

    public LocalDateFilter getExpiryDate() {
        return expiryDate;
    }

    public LocalDateFilter expiryDate() {
        if (expiryDate == null) {
            expiryDate = new LocalDateFilter();
        }
        return expiryDate;
    }

    public void setExpiryDate(LocalDateFilter expiryDate) {
        this.expiryDate = expiryDate;
    }

    public BooleanFilter getIsActive() {
        return isActive;
    }

    public BooleanFilter isActive() {
        if (isActive == null) {
            isActive = new BooleanFilter();
        }
        return isActive;
    }

    public void setIsActive(BooleanFilter isActive) {
        this.isActive = isActive;
    }

    public StringFilter getRecipientEmail() {
        return recipientEmail;
    }

    public StringFilter recipientEmail() {
        if (recipientEmail == null) {
            recipientEmail = new StringFilter();
        }
        return recipientEmail;
    }

    public void setRecipientEmail(StringFilter recipientEmail) {
        this.recipientEmail = recipientEmail;
    }

    public StringFilter getRecipientName() {
        return recipientName;
    }

    public StringFilter recipientName() {
        if (recipientName == null) {
            recipientName = new StringFilter();
        }
        return recipientName;
    }

    public void setRecipientName(StringFilter recipientName) {
        this.recipientName = recipientName;
    }

    public StringFilter getRecipientPhone() {
        return recipientPhone;
    }

    public StringFilter recipientPhone() {
        if (recipientPhone == null) {
            recipientPhone = new StringFilter();
        }
        return recipientPhone;
    }

    public void setRecipientPhone(StringFilter recipientPhone) {
        this.recipientPhone = recipientPhone;
    }

    public StringFilter getMessage() {
        return message;
    }

    public StringFilter message() {
        if (message == null) {
            message = new StringFilter();
        }
        return message;
    }

    public void setMessage(StringFilter message) {
        this.message = message;
    }

    public StringFilter getPurchaserEmail() {
        return purchaserEmail;
    }

    public StringFilter purchaserEmail() {
        if (purchaserEmail == null) {
            purchaserEmail = new StringFilter();
        }
        return purchaserEmail;
    }

    public void setPurchaserEmail(StringFilter purchaserEmail) {
        this.purchaserEmail = purchaserEmail;
    }

    public StringFilter getPurchaserName() {
        return purchaserName;
    }

    public StringFilter purchaserName() {
        if (purchaserName == null) {
            purchaserName = new StringFilter();
        }
        return purchaserName;
    }

    public void setPurchaserName(StringFilter purchaserName) {
        this.purchaserName = purchaserName;
    }

    public StringFilter getPurchaserPhone() {
        return purchaserPhone;
    }

    public StringFilter purchaserPhone() {
        if (purchaserPhone == null) {
            purchaserPhone = new StringFilter();
        }
        return purchaserPhone;
    }

    public void setPurchaserPhone(StringFilter purchaserPhone) {
        this.purchaserPhone = purchaserPhone;
    }

    public GiftCardDeliveryMethodFilter getDeliveryMethod() {
        return deliveryMethod;
    }

    public GiftCardDeliveryMethodFilter deliveryMethod() {
        if (deliveryMethod == null) {
            deliveryMethod = new GiftCardDeliveryMethodFilter();
        }
        return deliveryMethod;
    }

    public void setDeliveryMethod(GiftCardDeliveryMethodFilter deliveryMethod) {
        this.deliveryMethod = deliveryMethod;
    }

    public LocalDateFilter getScheduledDeliveryDate() {
        return scheduledDeliveryDate;
    }

    public LocalDateFilter scheduledDeliveryDate() {
        if (scheduledDeliveryDate == null) {
            scheduledDeliveryDate = new LocalDateFilter();
        }
        return scheduledDeliveryDate;
    }

    public void setScheduledDeliveryDate(LocalDateFilter scheduledDeliveryDate) {
        this.scheduledDeliveryDate = scheduledDeliveryDate;
    }

    public BooleanFilter getIsDelivered() {
        return isDelivered;
    }

    public BooleanFilter isDelivered() {
        if (isDelivered == null) {
            isDelivered = new BooleanFilter();
        }
        return isDelivered;
    }

    public void setIsDelivered(BooleanFilter isDelivered) {
        this.isDelivered = isDelivered;
    }

    public InstantFilter getDeliveredAt() {
        return deliveredAt;
    }

    public InstantFilter deliveredAt() {
        if (deliveredAt == null) {
            deliveredAt = new InstantFilter();
        }
        return deliveredAt;
    }

    public void setDeliveredAt(InstantFilter deliveredAt) {
        this.deliveredAt = deliveredAt;
    }

    public InstantFilter getLastUsedAt() {
        return lastUsedAt;
    }

    public InstantFilter lastUsedAt() {
        if (lastUsedAt == null) {
            lastUsedAt = new InstantFilter();
        }
        return lastUsedAt;
    }

    public void setLastUsedAt(InstantFilter lastUsedAt) {
        this.lastUsedAt = lastUsedAt;
    }

    public IntegerFilter getUsageCount() {
        return usageCount;
    }

    public IntegerFilter usageCount() {
        if (usageCount == null) {
            usageCount = new IntegerFilter();
        }
        return usageCount;
    }

    public void setUsageCount(IntegerFilter usageCount) {
        this.usageCount = usageCount;
    }

    public StringFilter getPin() {
        return pin;
    }

    public StringFilter pin() {
        if (pin == null) {
            pin = new StringFilter();
        }
        return pin;
    }

    public void setPin(StringFilter pin) {
        this.pin = pin;
    }

    public BooleanFilter getIsRedeemable() {
        return isRedeemable;
    }

    public BooleanFilter isRedeemable() {
        if (isRedeemable == null) {
            isRedeemable = new BooleanFilter();
        }
        return isRedeemable;
    }

    public void setIsRedeemable(BooleanFilter isRedeemable) {
        this.isRedeemable = isRedeemable;
    }

    public StringFilter getRestrictedCategories() {
        return restrictedCategories;
    }

    public StringFilter restrictedCategories() {
        if (restrictedCategories == null) {
            restrictedCategories = new StringFilter();
        }
        return restrictedCategories;
    }

    public void setRestrictedCategories(StringFilter restrictedCategories) {
        this.restrictedCategories = restrictedCategories;
    }

    public BigDecimalFilter getMinimumOrderValue() {
        return minimumOrderValue;
    }

    public BigDecimalFilter minimumOrderValue() {
        if (minimumOrderValue == null) {
            minimumOrderValue = new BigDecimalFilter();
        }
        return minimumOrderValue;
    }

    public void setMinimumOrderValue(BigDecimalFilter minimumOrderValue) {
        this.minimumOrderValue = minimumOrderValue;
    }

    public InstantFilter getCreatedAt() {
        return createdAt;
    }

    public InstantFilter createdAt() {
        if (createdAt == null) {
            createdAt = new InstantFilter();
        }
        return createdAt;
    }

    public void setCreatedAt(InstantFilter createdAt) {
        this.createdAt = createdAt;
    }

    public InstantFilter getUpdatedAt() {
        return updatedAt;
    }

    public InstantFilter updatedAt() {
        if (updatedAt == null) {
            updatedAt = new InstantFilter();
        }
        return updatedAt;
    }

    public void setUpdatedAt(InstantFilter updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LongFilter getTransactionsId() {
        return transactionsId;
    }

    public LongFilter transactionsId() {
        if (transactionsId == null) {
            transactionsId = new LongFilter();
        }
        return transactionsId;
    }

    public void setTransactionsId(LongFilter transactionsId) {
        this.transactionsId = transactionsId;
    }

    public LongFilter getDesignId() {
        return designId;
    }

    public LongFilter designId() {
        if (designId == null) {
            designId = new LongFilter();
        }
        return designId;
    }

    public void setDesignId(LongFilter designId) {
        this.designId = designId;
    }

    public LongFilter getPurchaserId() {
        return purchaserId;
    }

    public LongFilter purchaserId() {
        if (purchaserId == null) {
            purchaserId = new LongFilter();
        }
        return purchaserId;
    }

    public void setPurchaserId(LongFilter purchaserId) {
        this.purchaserId = purchaserId;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final GiftCardCriteria that = (GiftCardCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(code, that.code) &&
            Objects.equals(balance, that.balance) &&
            Objects.equals(originalAmount, that.originalAmount) &&
            Objects.equals(issuedDate, that.issuedDate) &&
            Objects.equals(activationDate, that.activationDate) &&
            Objects.equals(expiryDate, that.expiryDate) &&
            Objects.equals(isActive, that.isActive) &&
            Objects.equals(recipientEmail, that.recipientEmail) &&
            Objects.equals(recipientName, that.recipientName) &&
            Objects.equals(recipientPhone, that.recipientPhone) &&
            Objects.equals(message, that.message) &&
            Objects.equals(purchaserEmail, that.purchaserEmail) &&
            Objects.equals(purchaserName, that.purchaserName) &&
            Objects.equals(purchaserPhone, that.purchaserPhone) &&
            Objects.equals(deliveryMethod, that.deliveryMethod) &&
            Objects.equals(scheduledDeliveryDate, that.scheduledDeliveryDate) &&
            Objects.equals(isDelivered, that.isDelivered) &&
            Objects.equals(deliveredAt, that.deliveredAt) &&
            Objects.equals(lastUsedAt, that.lastUsedAt) &&
            Objects.equals(usageCount, that.usageCount) &&
            Objects.equals(pin, that.pin) &&
            Objects.equals(isRedeemable, that.isRedeemable) &&
            Objects.equals(restrictedCategories, that.restrictedCategories) &&
            Objects.equals(minimumOrderValue, that.minimumOrderValue) &&
            Objects.equals(createdAt, that.createdAt) &&
            Objects.equals(updatedAt, that.updatedAt) &&
            Objects.equals(transactionsId, that.transactionsId) &&
            Objects.equals(designId, that.designId) &&
            Objects.equals(purchaserId, that.purchaserId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            code,
            balance,
            originalAmount,
            issuedDate,
            activationDate,
            expiryDate,
            isActive,
            recipientEmail,
            recipientName,
            recipientPhone,
            message,
            purchaserEmail,
            purchaserName,
            purchaserPhone,
            deliveryMethod,
            scheduledDeliveryDate,
            isDelivered,
            deliveredAt,
            lastUsedAt,
            usageCount,
            pin,
            isRedeemable,
            restrictedCategories,
            minimumOrderValue,
            createdAt,
            updatedAt,
            transactionsId,
            designId,
            purchaserId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "GiftCardCriteria{" +
            (id != null ? "id=" + id + ", " : "") +
            (code != null ? "code=" + code + ", " : "") +
            (balance != null ? "balance=" + balance + ", " : "") +
            (originalAmount != null ? "originalAmount=" + originalAmount + ", " : "") +
            (issuedDate != null ? "issuedDate=" + issuedDate + ", " : "") +
            (activationDate != null ? "activationDate=" + activationDate + ", " : "") +
            (expiryDate != null ? "expiryDate=" + expiryDate + ", " : "") +
            (isActive != null ? "isActive=" + isActive + ", " : "") +
            (recipientEmail != null ? "recipientEmail=" + recipientEmail + ", " : "") +
            (recipientName != null ? "recipientName=" + recipientName + ", " : "") +
            (recipientPhone != null ? "recipientPhone=" + recipientPhone + ", " : "") +
            (message != null ? "message=" + message + ", " : "") +
            (purchaserEmail != null ? "purchaserEmail=" + purchaserEmail + ", " : "") +
            (purchaserName != null ? "purchaserName=" + purchaserName + ", " : "") +
            (purchaserPhone != null ? "purchaserPhone=" + purchaserPhone + ", " : "") +
            (deliveryMethod != null ? "deliveryMethod=" + deliveryMethod + ", " : "") +
            (scheduledDeliveryDate != null ? "scheduledDeliveryDate=" + scheduledDeliveryDate + ", " : "") +
            (isDelivered != null ? "isDelivered=" + isDelivered + ", " : "") +
            (deliveredAt != null ? "deliveredAt=" + deliveredAt + ", " : "") +
            (lastUsedAt != null ? "lastUsedAt=" + lastUsedAt + ", " : "") +
            (usageCount != null ? "usageCount=" + usageCount + ", " : "") +
            (pin != null ? "pin=" + pin + ", " : "") +
            (isRedeemable != null ? "isRedeemable=" + isRedeemable + ", " : "") +
            (restrictedCategories != null ? "restrictedCategories=" + restrictedCategories + ", " : "") +
            (minimumOrderValue != null ? "minimumOrderValue=" + minimumOrderValue + ", " : "") +
            (createdAt != null ? "createdAt=" + createdAt + ", " : "") +
            (updatedAt != null ? "updatedAt=" + updatedAt + ", " : "") +
            (transactionsId != null ? "transactionsId=" + transactionsId + ", " : "") +
            (designId != null ? "designId=" + designId + ", " : "") +
            (purchaserId != null ? "purchaserId=" + purchaserId + ", " : "") +
            (distinct != null ? "distinct=" + distinct + ", " : "") +
            "}";
    }
}
