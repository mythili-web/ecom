package com.ecom.service.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.OrderAdjustmentHistory} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class OrderAdjustmentHistoryDTO implements Serializable {

    private Long id;

    @NotNull
    private BigDecimal originalAmount;

    @NotNull
    private BigDecimal adjustedAmount;

    @NotNull
    private BigDecimal adjustmentValue;

    private String calculationDetails;

    @NotNull
    private Instant appliedAt;

    @Size(max = 500)
    private String reason;

    private Boolean isReversed;

    private Instant reversedAt;

    @Size(max = 500)
    private String reversalReason;

    @NotNull
    private Instant createdDate;

    private Instant modifiedDate;

    private UserDTO appliedBy;

    private UserDTO reversedBy;

    private UserDTO createdBy;

    private UserDTO modifiedBy;

    private OrderAdjustmentDTO orderAdjustment;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getOriginalAmount() {
        return originalAmount;
    }

    public void setOriginalAmount(BigDecimal originalAmount) {
        this.originalAmount = originalAmount;
    }

    public BigDecimal getAdjustedAmount() {
        return adjustedAmount;
    }

    public void setAdjustedAmount(BigDecimal adjustedAmount) {
        this.adjustedAmount = adjustedAmount;
    }

    public BigDecimal getAdjustmentValue() {
        return adjustmentValue;
    }

    public void setAdjustmentValue(BigDecimal adjustmentValue) {
        this.adjustmentValue = adjustmentValue;
    }

    public String getCalculationDetails() {
        return calculationDetails;
    }

    public void setCalculationDetails(String calculationDetails) {
        this.calculationDetails = calculationDetails;
    }

    public Instant getAppliedAt() {
        return appliedAt;
    }

    public void setAppliedAt(Instant appliedAt) {
        this.appliedAt = appliedAt;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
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

    public String getReversalReason() {
        return reversalReason;
    }

    public void setReversalReason(String reversalReason) {
        this.reversalReason = reversalReason;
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

    public UserDTO getAppliedBy() {
        return appliedBy;
    }

    public void setAppliedBy(UserDTO appliedBy) {
        this.appliedBy = appliedBy;
    }

    public UserDTO getReversedBy() {
        return reversedBy;
    }

    public void setReversedBy(UserDTO reversedBy) {
        this.reversedBy = reversedBy;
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

    public OrderAdjustmentDTO getOrderAdjustment() {
        return orderAdjustment;
    }

    public void setOrderAdjustment(OrderAdjustmentDTO orderAdjustment) {
        this.orderAdjustment = orderAdjustment;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OrderAdjustmentHistoryDTO)) {
            return false;
        }

        OrderAdjustmentHistoryDTO orderAdjustmentHistoryDTO = (OrderAdjustmentHistoryDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, orderAdjustmentHistoryDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "OrderAdjustmentHistoryDTO{" +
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
            ", appliedBy=" + getAppliedBy() +
            ", reversedBy=" + getReversedBy() +
            ", createdBy=" + getCreatedBy() +
            ", modifiedBy=" + getModifiedBy() +
            ", orderAdjustment=" + getOrderAdjustment() +
            "}";
    }
}
