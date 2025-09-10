package com.ecom.domain;

import com.ecom.domain.enumeration.RefundMethod;
import com.ecom.domain.enumeration.ReturnReason;
import com.ecom.domain.enumeration.ReturnStatus;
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
import org.hibernate.annotations.Type;

/**
 * A ReturnOrder.
 */
@Entity
@Table(name = "return_order")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "returnorder")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ReturnOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 50)
    @Column(name = "return_number", length = 50, nullable = false, unique = true)
    private String returnNumber;

    @NotNull
    @Column(name = "return_date", nullable = false)
    private Instant returnDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "reason", nullable = false)
    private ReturnReason reason;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ReturnStatus status;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "return_amount", precision = 21, scale = 2, nullable = false)
    private BigDecimal returnAmount;

    @DecimalMin(value = "0")
    @Column(name = "refund_amount", precision = 21, scale = 2)
    private BigDecimal refundAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "refund_method")
    private RefundMethod refundMethod;

    @Column(name = "refund_date")
    private Instant refundDate;

    @Column(name = "is_pickup_required")
    private Boolean isPickupRequired;

    @Column(name = "pickup_date")
    private LocalDate pickupDate;

    @Lob
    @Type(type = "org.hibernate.type.TextType")
    @Column(name = "notes")
    private String notes;

    @Column(name = "images")
    private String images;

    @Lob
    @Type(type = "org.hibernate.type.TextType")
    @Column(name = "admin_notes")
    private String adminNotes;

    @Column(name = "processed_date")
    private Instant processedDate;

    @NotNull
    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    @Column(name = "modified_date")
    private Instant modifiedDate;

    @OneToMany(mappedBy = "returnOrder")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "orderItem", "returnOrder" }, allowSetters = true)
    private Set<ReturnOrderItem> items = new HashSet<>();

    @ManyToOne(optional = false)
    @NotNull
    private User createdBy;

    @ManyToOne
    private User modifiedBy;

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
    private UserProfile processedByUser;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ReturnOrder id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getReturnNumber() {
        return this.returnNumber;
    }

    public ReturnOrder returnNumber(String returnNumber) {
        this.setReturnNumber(returnNumber);
        return this;
    }

    public void setReturnNumber(String returnNumber) {
        this.returnNumber = returnNumber;
    }

    public Instant getReturnDate() {
        return this.returnDate;
    }

    public ReturnOrder returnDate(Instant returnDate) {
        this.setReturnDate(returnDate);
        return this;
    }

    public void setReturnDate(Instant returnDate) {
        this.returnDate = returnDate;
    }

    public ReturnReason getReason() {
        return this.reason;
    }

    public ReturnOrder reason(ReturnReason reason) {
        this.setReason(reason);
        return this;
    }

    public void setReason(ReturnReason reason) {
        this.reason = reason;
    }

    public ReturnStatus getStatus() {
        return this.status;
    }

    public ReturnOrder status(ReturnStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(ReturnStatus status) {
        this.status = status;
    }

    public BigDecimal getReturnAmount() {
        return this.returnAmount;
    }

    public ReturnOrder returnAmount(BigDecimal returnAmount) {
        this.setReturnAmount(returnAmount);
        return this;
    }

    public void setReturnAmount(BigDecimal returnAmount) {
        this.returnAmount = returnAmount;
    }

    public BigDecimal getRefundAmount() {
        return this.refundAmount;
    }

    public ReturnOrder refundAmount(BigDecimal refundAmount) {
        this.setRefundAmount(refundAmount);
        return this;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }

    public RefundMethod getRefundMethod() {
        return this.refundMethod;
    }

    public ReturnOrder refundMethod(RefundMethod refundMethod) {
        this.setRefundMethod(refundMethod);
        return this;
    }

    public void setRefundMethod(RefundMethod refundMethod) {
        this.refundMethod = refundMethod;
    }

    public Instant getRefundDate() {
        return this.refundDate;
    }

    public ReturnOrder refundDate(Instant refundDate) {
        this.setRefundDate(refundDate);
        return this;
    }

    public void setRefundDate(Instant refundDate) {
        this.refundDate = refundDate;
    }

    public Boolean getIsPickupRequired() {
        return this.isPickupRequired;
    }

    public ReturnOrder isPickupRequired(Boolean isPickupRequired) {
        this.setIsPickupRequired(isPickupRequired);
        return this;
    }

    public void setIsPickupRequired(Boolean isPickupRequired) {
        this.isPickupRequired = isPickupRequired;
    }

    public LocalDate getPickupDate() {
        return this.pickupDate;
    }

    public ReturnOrder pickupDate(LocalDate pickupDate) {
        this.setPickupDate(pickupDate);
        return this;
    }

    public void setPickupDate(LocalDate pickupDate) {
        this.pickupDate = pickupDate;
    }

    public String getNotes() {
        return this.notes;
    }

    public ReturnOrder notes(String notes) {
        this.setNotes(notes);
        return this;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getImages() {
        return this.images;
    }

    public ReturnOrder images(String images) {
        this.setImages(images);
        return this;
    }

    public void setImages(String images) {
        this.images = images;
    }

    public String getAdminNotes() {
        return this.adminNotes;
    }

    public ReturnOrder adminNotes(String adminNotes) {
        this.setAdminNotes(adminNotes);
        return this;
    }

    public void setAdminNotes(String adminNotes) {
        this.adminNotes = adminNotes;
    }

    public Instant getProcessedDate() {
        return this.processedDate;
    }

    public ReturnOrder processedDate(Instant processedDate) {
        this.setProcessedDate(processedDate);
        return this;
    }

    public void setProcessedDate(Instant processedDate) {
        this.processedDate = processedDate;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public ReturnOrder createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public ReturnOrder modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public Set<ReturnOrderItem> getItems() {
        return this.items;
    }

    public void setItems(Set<ReturnOrderItem> returnOrderItems) {
        if (this.items != null) {
            this.items.forEach(i -> i.setReturnOrder(null));
        }
        if (returnOrderItems != null) {
            returnOrderItems.forEach(i -> i.setReturnOrder(this));
        }
        this.items = returnOrderItems;
    }

    public ReturnOrder items(Set<ReturnOrderItem> returnOrderItems) {
        this.setItems(returnOrderItems);
        return this;
    }

    public ReturnOrder addItems(ReturnOrderItem returnOrderItem) {
        this.items.add(returnOrderItem);
        returnOrderItem.setReturnOrder(this);
        return this;
    }

    public ReturnOrder removeItems(ReturnOrderItem returnOrderItem) {
        this.items.remove(returnOrderItem);
        returnOrderItem.setReturnOrder(null);
        return this;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public ReturnOrder createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public ReturnOrder modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    public Order getOrder() {
        return this.order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public ReturnOrder order(Order order) {
        this.setOrder(order);
        return this;
    }

    public UserProfile getProcessedByUser() {
        return this.processedByUser;
    }

    public void setProcessedByUser(UserProfile userProfile) {
        this.processedByUser = userProfile;
    }

    public ReturnOrder processedByUser(UserProfile userProfile) {
        this.setProcessedByUser(userProfile);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ReturnOrder)) {
            return false;
        }
        return id != null && id.equals(((ReturnOrder) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ReturnOrder{" +
            "id=" + getId() +
            ", returnNumber='" + getReturnNumber() + "'" +
            ", returnDate='" + getReturnDate() + "'" +
            ", reason='" + getReason() + "'" +
            ", status='" + getStatus() + "'" +
            ", returnAmount=" + getReturnAmount() +
            ", refundAmount=" + getRefundAmount() +
            ", refundMethod='" + getRefundMethod() + "'" +
            ", refundDate='" + getRefundDate() + "'" +
            ", isPickupRequired='" + getIsPickupRequired() + "'" +
            ", pickupDate='" + getPickupDate() + "'" +
            ", notes='" + getNotes() + "'" +
            ", images='" + getImages() + "'" +
            ", adminNotes='" + getAdminNotes() + "'" +
            ", processedDate='" + getProcessedDate() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            "}";
    }
}
