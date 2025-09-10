package com.ecom.service.dto;

import com.ecom.domain.enumeration.AdjustmentScope;
import com.ecom.domain.enumeration.AdjustmentType;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.OrderAdjustment} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class OrderAdjustmentDTO implements Serializable {

    private Long id;

    @NotNull
    private AdjustmentType adjustmentType;

    @NotNull
    @Size(max = 100)
    private String name;

    @Size(max = 500)
    private String description;

    @NotNull
    private BigDecimal amount;

    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    private Double percentage;

    @NotNull
    private Boolean isPercentage;

    @NotNull
    private AdjustmentScope adjustmentScope;

    private Integer priority;

    @NotNull
    private Boolean isActive;

    private Boolean isAutoApplied;

    private String conditions;

    private Integer maxUsageCount;

    @Min(value = 0)
    private Integer currentUsageCount;

    private String applicableUserTypes;

    @DecimalMin(value = "0")
    private BigDecimal minimumOrderValue;

    @DecimalMin(value = "0")
    private BigDecimal maximumDiscountAmount;

    private Instant startDate;

    private Instant endDate;

    private Instant approvedAt;

    @NotNull
    private Instant createdDate;

    private Instant modifiedDate;

    private UserDTO createdBy;

    private UserDTO approvedBy;

    private OrderDTO order;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AdjustmentType getAdjustmentType() {
        return adjustmentType;
    }

    public void setAdjustmentType(AdjustmentType adjustmentType) {
        this.adjustmentType = adjustmentType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Double getPercentage() {
        return percentage;
    }

    public void setPercentage(Double percentage) {
        this.percentage = percentage;
    }

    public Boolean getIsPercentage() {
        return isPercentage;
    }

    public void setIsPercentage(Boolean isPercentage) {
        this.isPercentage = isPercentage;
    }

    public AdjustmentScope getAdjustmentScope() {
        return adjustmentScope;
    }

    public void setAdjustmentScope(AdjustmentScope adjustmentScope) {
        this.adjustmentScope = adjustmentScope;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getIsAutoApplied() {
        return isAutoApplied;
    }

    public void setIsAutoApplied(Boolean isAutoApplied) {
        this.isAutoApplied = isAutoApplied;
    }

    public String getConditions() {
        return conditions;
    }

    public void setConditions(String conditions) {
        this.conditions = conditions;
    }

    public Integer getMaxUsageCount() {
        return maxUsageCount;
    }

    public void setMaxUsageCount(Integer maxUsageCount) {
        this.maxUsageCount = maxUsageCount;
    }

    public Integer getCurrentUsageCount() {
        return currentUsageCount;
    }

    public void setCurrentUsageCount(Integer currentUsageCount) {
        this.currentUsageCount = currentUsageCount;
    }

    public String getApplicableUserTypes() {
        return applicableUserTypes;
    }

    public void setApplicableUserTypes(String applicableUserTypes) {
        this.applicableUserTypes = applicableUserTypes;
    }

    public BigDecimal getMinimumOrderValue() {
        return minimumOrderValue;
    }

    public void setMinimumOrderValue(BigDecimal minimumOrderValue) {
        this.minimumOrderValue = minimumOrderValue;
    }

    public BigDecimal getMaximumDiscountAmount() {
        return maximumDiscountAmount;
    }

    public void setMaximumDiscountAmount(BigDecimal maximumDiscountAmount) {
        this.maximumDiscountAmount = maximumDiscountAmount;
    }

    public Instant getStartDate() {
        return startDate;
    }

    public void setStartDate(Instant startDate) {
        this.startDate = startDate;
    }

    public Instant getEndDate() {
        return endDate;
    }

    public void setEndDate(Instant endDate) {
        this.endDate = endDate;
    }

    public Instant getApprovedAt() {
        return approvedAt;
    }

    public void setApprovedAt(Instant approvedAt) {
        this.approvedAt = approvedAt;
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

    public UserDTO getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(UserDTO approvedBy) {
        this.approvedBy = approvedBy;
    }

    public OrderDTO getOrder() {
        return order;
    }

    public void setOrder(OrderDTO order) {
        this.order = order;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OrderAdjustmentDTO)) {
            return false;
        }

        OrderAdjustmentDTO orderAdjustmentDTO = (OrderAdjustmentDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, orderAdjustmentDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "OrderAdjustmentDTO{" +
            "id=" + getId() +
            ", adjustmentType='" + getAdjustmentType() + "'" +
            ", name='" + getName() + "'" +
            ", description='" + getDescription() + "'" +
            ", amount=" + getAmount() +
            ", percentage=" + getPercentage() +
            ", isPercentage='" + getIsPercentage() + "'" +
            ", adjustmentScope='" + getAdjustmentScope() + "'" +
            ", priority=" + getPriority() +
            ", isActive='" + getIsActive() + "'" +
            ", isAutoApplied='" + getIsAutoApplied() + "'" +
            ", conditions='" + getConditions() + "'" +
            ", maxUsageCount=" + getMaxUsageCount() +
            ", currentUsageCount=" + getCurrentUsageCount() +
            ", applicableUserTypes='" + getApplicableUserTypes() + "'" +
            ", minimumOrderValue=" + getMinimumOrderValue() +
            ", maximumDiscountAmount=" + getMaximumDiscountAmount() +
            ", startDate='" + getStartDate() + "'" +
            ", endDate='" + getEndDate() + "'" +
            ", approvedAt='" + getApprovedAt() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            ", createdBy=" + getCreatedBy() +
            ", approvedBy=" + getApprovedBy() +
            ", order=" + getOrder() +
            "}";
    }
}
