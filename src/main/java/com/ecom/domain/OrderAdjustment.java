package com.ecom.domain;

import com.ecom.domain.enumeration.AdjustmentScope;
import com.ecom.domain.enumeration.AdjustmentType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A OrderAdjustment.
 */
@Entity
@Table(name = "order_adjustment")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "orderadjustment")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class OrderAdjustment implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "adjustment_type", nullable = false)
    private AdjustmentType adjustmentType;

    @NotNull
    @Size(max = 100)
    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @Size(max = 500)
    @Column(name = "description", length = 500)
    private String description;

    @NotNull
    @Column(name = "amount", precision = 21, scale = 2, nullable = false)
    private BigDecimal amount;

    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    @Column(name = "percentage")
    private Double percentage;

    @NotNull
    @Column(name = "is_percentage", nullable = false)
    private Boolean isPercentage;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "adjustment_scope", nullable = false)
    private AdjustmentScope adjustmentScope;

    @Column(name = "priority")
    private Integer priority;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "is_auto_applied")
    private Boolean isAutoApplied;

    @Column(name = "conditions")
    private String conditions;

    @Column(name = "max_usage_count")
    private Integer maxUsageCount;

    @Min(value = 0)
    @Column(name = "current_usage_count")
    private Integer currentUsageCount;

    @Column(name = "applicable_user_types")
    private String applicableUserTypes;

    @DecimalMin(value = "0")
    @Column(name = "minimum_order_value", precision = 21, scale = 2)
    private BigDecimal minimumOrderValue;

    @DecimalMin(value = "0")
    @Column(name = "maximum_discount_amount", precision = 21, scale = 2)
    private BigDecimal maximumDiscountAmount;

    @Column(name = "start_date")
    private Instant startDate;

    @Column(name = "end_date")
    private Instant endDate;

    @Column(name = "approved_at")
    private Instant approvedAt;

    @NotNull
    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    @Column(name = "modified_date")
    private Instant modifiedDate;

    @OneToMany(mappedBy = "orderAdjustment")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "appliedBy", "reversedBy", "createdBy", "modifiedBy", "orderAdjustment" }, allowSetters = true)
    private Set<OrderAdjustmentHistory> adjustmentHistories = new HashSet<>();

    @ManyToOne(optional = false)
    @NotNull
    private User createdBy;

    @ManyToOne
    private User approvedBy;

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

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public OrderAdjustment id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AdjustmentType getAdjustmentType() {
        return this.adjustmentType;
    }

    public OrderAdjustment adjustmentType(AdjustmentType adjustmentType) {
        this.setAdjustmentType(adjustmentType);
        return this;
    }

    public void setAdjustmentType(AdjustmentType adjustmentType) {
        this.adjustmentType = adjustmentType;
    }

    public String getName() {
        return this.name;
    }

    public OrderAdjustment name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return this.description;
    }

    public OrderAdjustment description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getAmount() {
        return this.amount;
    }

    public OrderAdjustment amount(BigDecimal amount) {
        this.setAmount(amount);
        return this;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Double getPercentage() {
        return this.percentage;
    }

    public OrderAdjustment percentage(Double percentage) {
        this.setPercentage(percentage);
        return this;
    }

    public void setPercentage(Double percentage) {
        this.percentage = percentage;
    }

    public Boolean getIsPercentage() {
        return this.isPercentage;
    }

    public OrderAdjustment isPercentage(Boolean isPercentage) {
        this.setIsPercentage(isPercentage);
        return this;
    }

    public void setIsPercentage(Boolean isPercentage) {
        this.isPercentage = isPercentage;
    }

    public AdjustmentScope getAdjustmentScope() {
        return this.adjustmentScope;
    }

    public OrderAdjustment adjustmentScope(AdjustmentScope adjustmentScope) {
        this.setAdjustmentScope(adjustmentScope);
        return this;
    }

    public void setAdjustmentScope(AdjustmentScope adjustmentScope) {
        this.adjustmentScope = adjustmentScope;
    }

    public Integer getPriority() {
        return this.priority;
    }

    public OrderAdjustment priority(Integer priority) {
        this.setPriority(priority);
        return this;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public OrderAdjustment isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getIsAutoApplied() {
        return this.isAutoApplied;
    }

    public OrderAdjustment isAutoApplied(Boolean isAutoApplied) {
        this.setIsAutoApplied(isAutoApplied);
        return this;
    }

    public void setIsAutoApplied(Boolean isAutoApplied) {
        this.isAutoApplied = isAutoApplied;
    }

    public String getConditions() {
        return this.conditions;
    }

    public OrderAdjustment conditions(String conditions) {
        this.setConditions(conditions);
        return this;
    }

    public void setConditions(String conditions) {
        this.conditions = conditions;
    }

    public Integer getMaxUsageCount() {
        return this.maxUsageCount;
    }

    public OrderAdjustment maxUsageCount(Integer maxUsageCount) {
        this.setMaxUsageCount(maxUsageCount);
        return this;
    }

    public void setMaxUsageCount(Integer maxUsageCount) {
        this.maxUsageCount = maxUsageCount;
    }

    public Integer getCurrentUsageCount() {
        return this.currentUsageCount;
    }

    public OrderAdjustment currentUsageCount(Integer currentUsageCount) {
        this.setCurrentUsageCount(currentUsageCount);
        return this;
    }

    public void setCurrentUsageCount(Integer currentUsageCount) {
        this.currentUsageCount = currentUsageCount;
    }

    public String getApplicableUserTypes() {
        return this.applicableUserTypes;
    }

    public OrderAdjustment applicableUserTypes(String applicableUserTypes) {
        this.setApplicableUserTypes(applicableUserTypes);
        return this;
    }

    public void setApplicableUserTypes(String applicableUserTypes) {
        this.applicableUserTypes = applicableUserTypes;
    }

    public BigDecimal getMinimumOrderValue() {
        return this.minimumOrderValue;
    }

    public OrderAdjustment minimumOrderValue(BigDecimal minimumOrderValue) {
        this.setMinimumOrderValue(minimumOrderValue);
        return this;
    }

    public void setMinimumOrderValue(BigDecimal minimumOrderValue) {
        this.minimumOrderValue = minimumOrderValue;
    }

    public BigDecimal getMaximumDiscountAmount() {
        return this.maximumDiscountAmount;
    }

    public OrderAdjustment maximumDiscountAmount(BigDecimal maximumDiscountAmount) {
        this.setMaximumDiscountAmount(maximumDiscountAmount);
        return this;
    }

    public void setMaximumDiscountAmount(BigDecimal maximumDiscountAmount) {
        this.maximumDiscountAmount = maximumDiscountAmount;
    }

    public Instant getStartDate() {
        return this.startDate;
    }

    public OrderAdjustment startDate(Instant startDate) {
        this.setStartDate(startDate);
        return this;
    }

    public void setStartDate(Instant startDate) {
        this.startDate = startDate;
    }

    public Instant getEndDate() {
        return this.endDate;
    }

    public OrderAdjustment endDate(Instant endDate) {
        this.setEndDate(endDate);
        return this;
    }

    public void setEndDate(Instant endDate) {
        this.endDate = endDate;
    }

    public Instant getApprovedAt() {
        return this.approvedAt;
    }

    public OrderAdjustment approvedAt(Instant approvedAt) {
        this.setApprovedAt(approvedAt);
        return this;
    }

    public void setApprovedAt(Instant approvedAt) {
        this.approvedAt = approvedAt;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public OrderAdjustment createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public OrderAdjustment modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public Set<OrderAdjustmentHistory> getAdjustmentHistories() {
        return this.adjustmentHistories;
    }

    public void setAdjustmentHistories(Set<OrderAdjustmentHistory> orderAdjustmentHistories) {
        if (this.adjustmentHistories != null) {
            this.adjustmentHistories.forEach(i -> i.setOrderAdjustment(null));
        }
        if (orderAdjustmentHistories != null) {
            orderAdjustmentHistories.forEach(i -> i.setOrderAdjustment(this));
        }
        this.adjustmentHistories = orderAdjustmentHistories;
    }

    public OrderAdjustment adjustmentHistories(Set<OrderAdjustmentHistory> orderAdjustmentHistories) {
        this.setAdjustmentHistories(orderAdjustmentHistories);
        return this;
    }

    public OrderAdjustment addAdjustmentHistory(OrderAdjustmentHistory orderAdjustmentHistory) {
        this.adjustmentHistories.add(orderAdjustmentHistory);
        orderAdjustmentHistory.setOrderAdjustment(this);
        return this;
    }

    public OrderAdjustment removeAdjustmentHistory(OrderAdjustmentHistory orderAdjustmentHistory) {
        this.adjustmentHistories.remove(orderAdjustmentHistory);
        orderAdjustmentHistory.setOrderAdjustment(null);
        return this;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public OrderAdjustment createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getApprovedBy() {
        return this.approvedBy;
    }

    public void setApprovedBy(User user) {
        this.approvedBy = user;
    }

    public OrderAdjustment approvedBy(User user) {
        this.setApprovedBy(user);
        return this;
    }

    public Order getOrder() {
        return this.order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public OrderAdjustment order(Order order) {
        this.setOrder(order);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OrderAdjustment)) {
            return false;
        }
        return id != null && id.equals(((OrderAdjustment) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "OrderAdjustment{" +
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
            "}";
    }
}
