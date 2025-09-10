package com.ecom.domain;

import com.ecom.domain.enumeration.GiftCardTransactionType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A GiftCardTransaction.
 */
@Entity
@Table(name = "gift_card_transaction")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "giftcardtransaction")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class GiftCardTransaction implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false)
    private GiftCardTransactionType transactionType;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "amount", precision = 21, scale = 2, nullable = false)
    private BigDecimal amount;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "balance_after", precision = 21, scale = 2, nullable = false)
    private BigDecimal balanceAfter;

    @NotNull
    @Column(name = "transaction_date", nullable = false)
    private Instant transactionDate;

    @Size(max = 500)
    @Column(name = "description", length = 500)
    private String description;

    @Size(max = 100)
    @Column(name = "reference_number", length = 100)
    private String referenceNumber;

    @Size(max = 1000)
    @Column(name = "notes", length = 1000)
    private String notes;

    @Size(max = 500)
    @Column(name = "reversal_reason", length = 500)
    private String reversalReason;

    @Column(name = "is_reversed")
    private Boolean isReversed;

    @Column(name = "reversed_at")
    private Instant reversedAt;

    @Size(max = 100)
    @Column(name = "authorization_code", length = 100)
    private String authorizationCode;

    @Size(max = 100)
    @Column(name = "merchant_reference", length = 100)
    private String merchantReference;

    @ManyToOne
    @JsonIgnoreProperties(
        value = {
            "items",
            "addresses",
            "payments",
            "returnOrders",
            "adjustments",
            "orderHistories",
            "shipments",
            "deliveryAttempts",
            "supportTickets",
            "customer",
        },
        allowSetters = true
    )
    private Order order;

    @ManyToOne
    @JsonIgnoreProperties(
        value = {
            "user",
            "addresses",
            "userRoles",
            "orders",
            "carts",
            "wishlists",
            "notifications",
            "contactForms",
            "assignedContactForms",
            "processedReturnOrders",
            "searchQueries",
            "otpVerifications",
            "authenticationLogs",
            "purchasedGiftCards",
            "supportTickets",
            "chatSessions",
            "authoredKnowledgeBases",
            "reviewedKnowledgeBases",
            "country",
            "createdBy",
            "modifiedBy",
        },
        allowSetters = true
    )
    private UserProfile user;

    @ManyToOne
    private User reversedBy;

    @ManyToOne
    @JsonIgnoreProperties(value = { "transactions", "designs", "purchaser" }, allowSetters = true)
    private GiftCard giftCard;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public GiftCardTransaction id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public GiftCardTransactionType getTransactionType() {
        return this.transactionType;
    }

    public GiftCardTransaction transactionType(GiftCardTransactionType transactionType) {
        this.setTransactionType(transactionType);
        return this;
    }

    public void setTransactionType(GiftCardTransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public BigDecimal getAmount() {
        return this.amount;
    }

    public GiftCardTransaction amount(BigDecimal amount) {
        this.setAmount(amount);
        return this;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getBalanceAfter() {
        return this.balanceAfter;
    }

    public GiftCardTransaction balanceAfter(BigDecimal balanceAfter) {
        this.setBalanceAfter(balanceAfter);
        return this;
    }

    public void setBalanceAfter(BigDecimal balanceAfter) {
        this.balanceAfter = balanceAfter;
    }

    public Instant getTransactionDate() {
        return this.transactionDate;
    }

    public GiftCardTransaction transactionDate(Instant transactionDate) {
        this.setTransactionDate(transactionDate);
        return this;
    }

    public void setTransactionDate(Instant transactionDate) {
        this.transactionDate = transactionDate;
    }

    public String getDescription() {
        return this.description;
    }

    public GiftCardTransaction description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getReferenceNumber() {
        return this.referenceNumber;
    }

    public GiftCardTransaction referenceNumber(String referenceNumber) {
        this.setReferenceNumber(referenceNumber);
        return this;
    }

    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }

    public String getNotes() {
        return this.notes;
    }

    public GiftCardTransaction notes(String notes) {
        this.setNotes(notes);
        return this;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getReversalReason() {
        return this.reversalReason;
    }

    public GiftCardTransaction reversalReason(String reversalReason) {
        this.setReversalReason(reversalReason);
        return this;
    }

    public void setReversalReason(String reversalReason) {
        this.reversalReason = reversalReason;
    }

    public Boolean getIsReversed() {
        return this.isReversed;
    }

    public GiftCardTransaction isReversed(Boolean isReversed) {
        this.setIsReversed(isReversed);
        return this;
    }

    public void setIsReversed(Boolean isReversed) {
        this.isReversed = isReversed;
    }

    public Instant getReversedAt() {
        return this.reversedAt;
    }

    public GiftCardTransaction reversedAt(Instant reversedAt) {
        this.setReversedAt(reversedAt);
        return this;
    }

    public void setReversedAt(Instant reversedAt) {
        this.reversedAt = reversedAt;
    }

    public String getAuthorizationCode() {
        return this.authorizationCode;
    }

    public GiftCardTransaction authorizationCode(String authorizationCode) {
        this.setAuthorizationCode(authorizationCode);
        return this;
    }

    public void setAuthorizationCode(String authorizationCode) {
        this.authorizationCode = authorizationCode;
    }

    public String getMerchantReference() {
        return this.merchantReference;
    }

    public GiftCardTransaction merchantReference(String merchantReference) {
        this.setMerchantReference(merchantReference);
        return this;
    }

    public void setMerchantReference(String merchantReference) {
        this.merchantReference = merchantReference;
    }

    public Order getOrder() {
        return this.order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public GiftCardTransaction order(Order order) {
        this.setOrder(order);
        return this;
    }

    public UserProfile getUser() {
        return this.user;
    }

    public void setUser(UserProfile userProfile) {
        this.user = userProfile;
    }

    public GiftCardTransaction user(UserProfile userProfile) {
        this.setUser(userProfile);
        return this;
    }

    public User getReversedBy() {
        return this.reversedBy;
    }

    public void setReversedBy(User user) {
        this.reversedBy = user;
    }

    public GiftCardTransaction reversedBy(User user) {
        this.setReversedBy(user);
        return this;
    }

    public GiftCard getGiftCard() {
        return this.giftCard;
    }

    public void setGiftCard(GiftCard giftCard) {
        this.giftCard = giftCard;
    }

    public GiftCardTransaction giftCard(GiftCard giftCard) {
        this.setGiftCard(giftCard);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GiftCardTransaction)) {
            return false;
        }
        return id != null && id.equals(((GiftCardTransaction) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "GiftCardTransaction{" +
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
            "}";
    }
}
