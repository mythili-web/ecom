package com.ecom.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A OrderAdjustmentHistory.
 */
@Entity
@Table(name = "order_adjustment_history")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "orderadjustmenthistory")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class OrderAdjustmentHistory implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "original_amount", precision = 21, scale = 2, nullable = false)
    private BigDecimal originalAmount;

    @NotNull
    @Column(name = "adjusted_amount", precision = 21, scale = 2, nullable = false)
    private BigDecimal adjustedAmount;

    @NotNull
    @Column(name = "adjustment_value", precision = 21, scale = 2, nullable = false)
    private BigDecimal adjustmentValue;

    @Column(name = "calculation_details")
    private String calculationDetails;

    @NotNull
    @Column(name = "applied_at", nullable = false)
    private Instant appliedAt;

    @Size(max = 500)
    @Column(name = "reason", length = 500)
    private String reason;

    @Column(name = "is_reversed")
    private Boolean isReversed;

    @Column(name = "reversed_at")
    private Instant reversedAt;

    @Size(max = 500)
    @Column(name = "reversal_reason", length = 500)
    private String reversalReason;

    @NotNull
    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    @Column(name = "modified_date")
    private Instant modifiedDate;

    @ManyToOne
    private User appliedBy;

    @ManyToOne
    private User reversedBy;

    @ManyToOne(optional = false)
    @NotNull
    private User createdBy;

    @ManyToOne
    private User modifiedBy;

    @ManyToOne
    @JsonIgnoreProperties(value = { "adjustmentHistories", "createdBy", "approvedBy", "order" }, allowSetters = true)
    private OrderAdjustment orderAdjustment;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public OrderAdjustmentHistory id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getOriginalAmount() {
        return this.originalAmount;
    }

    public OrderAdjustmentHistory originalAmount(BigDecimal originalAmount) {
        this.setOriginalAmount(originalAmount);
        return this;
    }

    public void setOriginalAmount(BigDecimal originalAmount) {
        this.originalAmount = originalAmount;
    }

    public BigDecimal getAdjustedAmount() {
        return this.adjustedAmount;
    }

    public OrderAdjustmentHistory adjustedAmount(BigDecimal adjustedAmount) {
        this.setAdjustedAmount(adjustedAmount);
        return this;
    }

    public void setAdjustedAmount(BigDecimal adjustedAmount) {
        this.adjustedAmount = adjustedAmount;
    }

    public BigDecimal getAdjustmentValue() {
        return this.adjustmentValue;
    }

    public OrderAdjustmentHistory adjustmentValue(BigDecimal adjustmentValue) {
        this.setAdjustmentValue(adjustmentValue);
        return this;
    }

    public void setAdjustmentValue(BigDecimal adjustmentValue) {
        this.adjustmentValue = adjustmentValue;
    }

    public String getCalculationDetails() {
        return this.calculationDetails;
    }

    public OrderAdjustmentHistory calculationDetails(String calculationDetails) {
        this.setCalculationDetails(calculationDetails);
        return this;
    }

    public void setCalculationDetails(String calculationDetails) {
        this.calculationDetails = calculationDetails;
    }

    public Instant getAppliedAt() {
        return this.appliedAt;
    }

    public OrderAdjustmentHistory appliedAt(Instant appliedAt) {
        this.setAppliedAt(appliedAt);
        return this;
    }

    public void setAppliedAt(Instant appliedAt) {
        this.appliedAt = appliedAt;
    }

    public String getReason() {
        return this.reason;
    }

    public OrderAdjustmentHistory reason(String reason) {
        this.setReason(reason);
        return this;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Boolean getIsReversed() {
        return this.isReversed;
    }

    public OrderAdjustmentHistory isReversed(Boolean isReversed) {
        this.setIsReversed(isReversed);
        return this;
    }

    public void setIsReversed(Boolean isReversed) {
        this.isReversed = isReversed;
    }

    public Instant getReversedAt() {
        return this.reversedAt;
    }

    public OrderAdjustmentHistory reversedAt(Instant reversedAt) {
        this.setReversedAt(reversedAt);
        return this;
    }

    public void setReversedAt(Instant reversedAt) {
        this.reversedAt = reversedAt;
    }

    public String getReversalReason() {
        return this.reversalReason;
    }

    public OrderAdjustmentHistory reversalReason(String reversalReason) {
        this.setReversalReason(reversalReason);
        return this;
    }

    public void setReversalReason(String reversalReason) {
        this.reversalReason = reversalReason;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public OrderAdjustmentHistory createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public OrderAdjustmentHistory modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public User getAppliedBy() {
        return this.appliedBy;
    }

    public void setAppliedBy(User user) {
        this.appliedBy = user;
    }

    public OrderAdjustmentHistory appliedBy(User user) {
        this.setAppliedBy(user);
        return this;
    }

    public User getReversedBy() {
        return this.reversedBy;
    }

    public void setReversedBy(User user) {
        this.reversedBy = user;
    }

    public OrderAdjustmentHistory reversedBy(User user) {
        this.setReversedBy(user);
        return this;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public OrderAdjustmentHistory createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public OrderAdjustmentHistory modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    public OrderAdjustment getOrderAdjustment() {
        return this.orderAdjustment;
    }

    public void setOrderAdjustment(OrderAdjustment orderAdjustment) {
        this.orderAdjustment = orderAdjustment;
    }

    public OrderAdjustmentHistory orderAdjustment(OrderAdjustment orderAdjustment) {
        this.setOrderAdjustment(orderAdjustment);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OrderAdjustmentHistory)) {
            return false;
        }
        return id != null && id.equals(((OrderAdjustmentHistory) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "OrderAdjustmentHistory{" +
            "id=" + getId() +
            ", originalAmount=" + getOriginalAmount() +
            ", adjustedAmount=" + getAdjustedAmount() +
            ", adjustmentValue=" + getAdjustmentValue() +
            ", calculationDetails='" + getCalculationDetails() + "'" +
            ", appliedAt='" + getAppliedAt() + "'" +
            ", reason='" + getReason() + "'" +
            ", isReversed='" + getIsReversed() + "'" +
            ", reversedAt='" + getReversedAt() + "'" +
            ", reversalReason='" + getReversalReason() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            "}";
    }
}
