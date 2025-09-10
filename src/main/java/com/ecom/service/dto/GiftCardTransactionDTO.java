package com.ecom.service.dto;

import com.ecom.domain.enumeration.GiftCardTransactionType;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.GiftCardTransaction} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class GiftCardTransactionDTO implements Serializable {

    private Long id;

    @NotNull
    private GiftCardTransactionType transactionType;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal amount;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal balanceAfter;

    @NotNull
    private Instant transactionDate;

    @Size(max = 500)
    private String description;

    @Size(max = 100)
    private String referenceNumber;

    @Size(max = 1000)
    private String notes;

    @Size(max = 500)
    private String reversalReason;

    private Boolean isReversed;

    private Instant reversedAt;

    @Size(max = 100)
    private String authorizationCode;

    @Size(max = 100)
    private String merchantReference;

    private OrderDTO order;

    private UserProfileDTO user;

    private UserDTO reversedBy;

    private GiftCardDTO giftCard;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public GiftCardTransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(GiftCardTransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public void setBalanceAfter(BigDecimal balanceAfter) {
        this.balanceAfter = balanceAfter;
    }

    public Instant getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(Instant transactionDate) {
        this.transactionDate = transactionDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getReversalReason() {
        return reversalReason;
    }

    public void setReversalReason(String reversalReason) {
        this.reversalReason = reversalReason;
    }

    public Boolean getIsReversed() {
        return isReversed;
    }

    public void setIsReversed(Boolean isReversed) {
        this.isReversed = isReversed;
    }

    public Instant getReversedAt() {
        return reversedAt;
    }

    public void setReversedAt(Instant reversedAt) {
        this.reversedAt = reversedAt;
    }

    public String getAuthorizationCode() {
        return authorizationCode;
    }

    public void setAuthorizationCode(String authorizationCode) {
        this.authorizationCode = authorizationCode;
    }

    public String getMerchantReference() {
        return merchantReference;
    }

    public void setMerchantReference(String merchantReference) {
        this.merchantReference = merchantReference;
    }

    public OrderDTO getOrder() {
        return order;
    }

    public void setOrder(OrderDTO order) {
        this.order = order;
    }

    public UserProfileDTO getUser() {
        return user;
    }

    public void setUser(UserProfileDTO user) {
        this.user = user;
    }

    public UserDTO getReversedBy() {
        return reversedBy;
    }

    public void setReversedBy(UserDTO reversedBy) {
        this.reversedBy = reversedBy;
    }

    public GiftCardDTO getGiftCard() {
        return giftCard;
    }

    public void setGiftCard(GiftCardDTO giftCard) {
        this.giftCard = giftCard;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GiftCardTransactionDTO)) {
            return false;
        }

        GiftCardTransactionDTO giftCardTransactionDTO = (GiftCardTransactionDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, giftCardTransactionDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "GiftCardTransactionDTO{" +
            "id=" + getId() +
            ", transactionType='" + getTransactionType() + "'" +
            ", amount=" + getAmount() +
            ", balanceAfter=" + getBalanceAfter() +
            ", transactionDate='" + getTransactionDate() + "'" +
            ", description='" + getDescription() + "'" +
            ", referenceNumber='" + getReferenceNumber() + "'" +
            ", notes='" + getNotes() + "'" +
            ", reversalReason='" + getReversalReason() + "'" +
            ", isReversed='" + getIsReversed() + "'" +
            ", reversedAt='" + getReversedAt() + "'" +
            ", authorizationCode='" + getAuthorizationCode() + "'" +
            ", merchantReference='" + getMerchantReference() + "'" +
            ", order=" + getOrder() +
            ", user=" + getUser() +
            ", reversedBy=" + getReversedBy() +
            ", giftCard=" + getGiftCard() +
            "}";
    }
}
