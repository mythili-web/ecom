package com.ecom.domain;

import com.ecom.domain.enumeration.GiftCardDeliveryMethod;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A GiftCard.
 */
@Entity
@Table(name = "gift_card")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "giftcard")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class GiftCard implements Serializable {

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
    @DecimalMin(value = "0")
    @Column(name = "balance", precision = 21, scale = 2, nullable = false)
    private BigDecimal balance;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "original_amount", precision = 21, scale = 2, nullable = false)
    private BigDecimal originalAmount;

    @NotNull
    @Column(name = "issued_date", nullable = false)
    private Instant issuedDate;

    @Column(name = "activation_date")
    private Instant activationDate;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Size(max = 255)
    @Column(name = "recipient_email", length = 255)
    private String recipientEmail;

    @Size(max = 200)
    @Column(name = "recipient_name", length = 200)
    private String recipientName;

    @Size(max = 20)
    @Column(name = "recipient_phone", length = 20)
    private String recipientPhone;

    @Size(max = 1000)
    @Column(name = "message", length = 1000)
    private String message;

    @Size(max = 255)
    @Column(name = "purchaser_email", length = 255)
    private String purchaserEmail;

    @Size(max = 200)
    @Column(name = "purchaser_name", length = 200)
    private String purchaserName;

    @Size(max = 20)
    @Column(name = "purchaser_phone", length = 20)
    private String purchaserPhone;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_method", nullable = false)
    private GiftCardDeliveryMethod deliveryMethod;

    @Column(name = "scheduled_delivery_date")
    private LocalDate scheduledDeliveryDate;

    @Column(name = "is_delivered")
    private Boolean isDelivered;

    @Column(name = "delivered_at")
    private Instant deliveredAt;

    @Column(name = "last_used_at")
    private Instant lastUsedAt;

    @Min(value = 0)
    @Column(name = "usage_count")
    private Integer usageCount;

    @Size(max = 10)
    @Column(name = "pin", length = 10)
    private String pin;

    @Column(name = "is_redeemable")
    private Boolean isRedeemable;

    @Column(name = "restricted_categories")
    private String restrictedCategories;

    @DecimalMin(value = "0")
    @Column(name = "minimum_order_value", precision = 21, scale = 2)
    private BigDecimal minimumOrderValue;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @OneToMany(mappedBy = "giftCard")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "order", "user", "reversedBy", "giftCard" }, allowSetters = true)
    private Set<GiftCardTransaction> transactions = new HashSet<>();

    @OneToMany(mappedBy = "giftCard")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "giftCard" }, allowSetters = true)
    private Set<GiftCardDesign> designs = new HashSet<>();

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
    private UserProfile purchaser;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public GiftCard id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return this.code;
    }

    public GiftCard code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public BigDecimal getBalance() {
        return this.balance;
    }

    public GiftCard balance(BigDecimal balance) {
        this.setBalance(balance);
        return this;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public BigDecimal getOriginalAmount() {
        return this.originalAmount;
    }

    public GiftCard originalAmount(BigDecimal originalAmount) {
        this.setOriginalAmount(originalAmount);
        return this;
    }

    public void setOriginalAmount(BigDecimal originalAmount) {
        this.originalAmount = originalAmount;
    }

    public Instant getIssuedDate() {
        return this.issuedDate;
    }

    public GiftCard issuedDate(Instant issuedDate) {
        this.setIssuedDate(issuedDate);
        return this;
    }

    public void setIssuedDate(Instant issuedDate) {
        this.issuedDate = issuedDate;
    }

    public Instant getActivationDate() {
        return this.activationDate;
    }

    public GiftCard activationDate(Instant activationDate) {
        this.setActivationDate(activationDate);
        return this;
    }

    public void setActivationDate(Instant activationDate) {
        this.activationDate = activationDate;
    }

    public LocalDate getExpiryDate() {
        return this.expiryDate;
    }

    public GiftCard expiryDate(LocalDate expiryDate) {
        this.setExpiryDate(expiryDate);
        return this;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public GiftCard isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public String getRecipientEmail() {
        return this.recipientEmail;
    }

    public GiftCard recipientEmail(String recipientEmail) {
        this.setRecipientEmail(recipientEmail);
        return this;
    }

    public void setRecipientEmail(String recipientEmail) {
        this.recipientEmail = recipientEmail;
    }

    public String getRecipientName() {
        return this.recipientName;
    }

    public GiftCard recipientName(String recipientName) {
        this.setRecipientName(recipientName);
        return this;
    }

    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    public String getRecipientPhone() {
        return this.recipientPhone;
    }

    public GiftCard recipientPhone(String recipientPhone) {
        this.setRecipientPhone(recipientPhone);
        return this;
    }

    public void setRecipientPhone(String recipientPhone) {
        this.recipientPhone = recipientPhone;
    }

    public String getMessage() {
        return this.message;
    }

    public GiftCard message(String message) {
        this.setMessage(message);
        return this;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPurchaserEmail() {
        return this.purchaserEmail;
    }

    public GiftCard purchaserEmail(String purchaserEmail) {
        this.setPurchaserEmail(purchaserEmail);
        return this;
    }

    public void setPurchaserEmail(String purchaserEmail) {
        this.purchaserEmail = purchaserEmail;
    }

    public String getPurchaserName() {
        return this.purchaserName;
    }

    public GiftCard purchaserName(String purchaserName) {
        this.setPurchaserName(purchaserName);
        return this;
    }

    public void setPurchaserName(String purchaserName) {
        this.purchaserName = purchaserName;
    }

    public String getPurchaserPhone() {
        return this.purchaserPhone;
    }

    public GiftCard purchaserPhone(String purchaserPhone) {
        this.setPurchaserPhone(purchaserPhone);
        return this;
    }

    public void setPurchaserPhone(String purchaserPhone) {
        this.purchaserPhone = purchaserPhone;
    }

    public GiftCardDeliveryMethod getDeliveryMethod() {
        return this.deliveryMethod;
    }

    public GiftCard deliveryMethod(GiftCardDeliveryMethod deliveryMethod) {
        this.setDeliveryMethod(deliveryMethod);
        return this;
    }

    public void setDeliveryMethod(GiftCardDeliveryMethod deliveryMethod) {
        this.deliveryMethod = deliveryMethod;
    }

    public LocalDate getScheduledDeliveryDate() {
        return this.scheduledDeliveryDate;
    }

    public GiftCard scheduledDeliveryDate(LocalDate scheduledDeliveryDate) {
        this.setScheduledDeliveryDate(scheduledDeliveryDate);
        return this;
    }

    public void setScheduledDeliveryDate(LocalDate scheduledDeliveryDate) {
        this.scheduledDeliveryDate = scheduledDeliveryDate;
    }

    public Boolean getIsDelivered() {
        return this.isDelivered;
    }

    public GiftCard isDelivered(Boolean isDelivered) {
        this.setIsDelivered(isDelivered);
        return this;
    }

    public void setIsDelivered(Boolean isDelivered) {
        this.isDelivered = isDelivered;
    }

    public Instant getDeliveredAt() {
        return this.deliveredAt;
    }

    public GiftCard deliveredAt(Instant deliveredAt) {
        this.setDeliveredAt(deliveredAt);
        return this;
    }

    public void setDeliveredAt(Instant deliveredAt) {
        this.deliveredAt = deliveredAt;
    }

    public Instant getLastUsedAt() {
        return this.lastUsedAt;
    }

    public GiftCard lastUsedAt(Instant lastUsedAt) {
        this.setLastUsedAt(lastUsedAt);
        return this;
    }

    public void setLastUsedAt(Instant lastUsedAt) {
        this.lastUsedAt = lastUsedAt;
    }

    public Integer getUsageCount() {
        return this.usageCount;
    }

    public GiftCard usageCount(Integer usageCount) {
        this.setUsageCount(usageCount);
        return this;
    }

    public void setUsageCount(Integer usageCount) {
        this.usageCount = usageCount;
    }

    public String getPin() {
        return this.pin;
    }

    public GiftCard pin(String pin) {
        this.setPin(pin);
        return this;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public Boolean getIsRedeemable() {
        return this.isRedeemable;
    }

    public GiftCard isRedeemable(Boolean isRedeemable) {
        this.setIsRedeemable(isRedeemable);
        return this;
    }

    public void setIsRedeemable(Boolean isRedeemable) {
        this.isRedeemable = isRedeemable;
    }

    public String getRestrictedCategories() {
        return this.restrictedCategories;
    }

    public GiftCard restrictedCategories(String restrictedCategories) {
        this.setRestrictedCategories(restrictedCategories);
        return this;
    }

    public void setRestrictedCategories(String restrictedCategories) {
        this.restrictedCategories = restrictedCategories;
    }

    public BigDecimal getMinimumOrderValue() {
        return this.minimumOrderValue;
    }

    public GiftCard minimumOrderValue(BigDecimal minimumOrderValue) {
        this.setMinimumOrderValue(minimumOrderValue);
        return this;
    }

    public void setMinimumOrderValue(BigDecimal minimumOrderValue) {
        this.minimumOrderValue = minimumOrderValue;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }

    public GiftCard createdAt(Instant createdAt) {
        this.setCreatedAt(createdAt);
        return this;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return this.updatedAt;
    }

    public GiftCard updatedAt(Instant updatedAt) {
        this.setUpdatedAt(updatedAt);
        return this;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Set<GiftCardTransaction> getTransactions() {
        return this.transactions;
    }

    public void setTransactions(Set<GiftCardTransaction> giftCardTransactions) {
        if (this.transactions != null) {
            this.transactions.forEach(i -> i.setGiftCard(null));
        }
        if (giftCardTransactions != null) {
            giftCardTransactions.forEach(i -> i.setGiftCard(this));
        }
        this.transactions = giftCardTransactions;
    }

    public GiftCard transactions(Set<GiftCardTransaction> giftCardTransactions) {
        this.setTransactions(giftCardTransactions);
        return this;
    }

    public GiftCard addTransactions(GiftCardTransaction giftCardTransaction) {
        this.transactions.add(giftCardTransaction);
        giftCardTransaction.setGiftCard(this);
        return this;
    }

    public GiftCard removeTransactions(GiftCardTransaction giftCardTransaction) {
        this.transactions.remove(giftCardTransaction);
        giftCardTransaction.setGiftCard(null);
        return this;
    }

    public Set<GiftCardDesign> getDesigns() {
        return this.designs;
    }

    public void setDesigns(Set<GiftCardDesign> giftCardDesigns) {
        if (this.designs != null) {
            this.designs.forEach(i -> i.setGiftCard(null));
        }
        if (giftCardDesigns != null) {
            giftCardDesigns.forEach(i -> i.setGiftCard(this));
        }
        this.designs = giftCardDesigns;
    }

    public GiftCard designs(Set<GiftCardDesign> giftCardDesigns) {
        this.setDesigns(giftCardDesigns);
        return this;
    }

    public GiftCard addDesign(GiftCardDesign giftCardDesign) {
        this.designs.add(giftCardDesign);
        giftCardDesign.setGiftCard(this);
        return this;
    }

    public GiftCard removeDesign(GiftCardDesign giftCardDesign) {
        this.designs.remove(giftCardDesign);
        giftCardDesign.setGiftCard(null);
        return this;
    }

    public UserProfile getPurchaser() {
        return this.purchaser;
    }

    public void setPurchaser(UserProfile userProfile) {
        this.purchaser = userProfile;
    }

    public GiftCard purchaser(UserProfile userProfile) {
        this.setPurchaser(userProfile);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GiftCard)) {
            return false;
        }
        return id != null && id.equals(((GiftCard) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "GiftCard{" +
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
            "}";
    }
}
