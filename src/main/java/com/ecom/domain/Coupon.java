package com.ecom.domain;

import com.ecom.domain.enumeration.CustomerType;
import com.ecom.domain.enumeration.DiscountType;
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
 * A Coupon.
 */
@Entity
@Table(name = "coupon")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "coupon")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Coupon implements Serializable {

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
    @Size(max = 200)
    @Column(name = "name", length = 200, nullable = false)
    private String name;

    @Size(max = 500)
    @Column(name = "description", length = 500)
    private String description;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "discount_type", nullable = false)
    private DiscountType discountType;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "discount_value", precision = 21, scale = 2, nullable = false)
    private BigDecimal discountValue;

    @DecimalMin(value = "0")
    @Column(name = "minimum_amount", precision = 21, scale = 2)
    private BigDecimal minimumAmount;

    @DecimalMin(value = "0")
    @Column(name = "maximum_discount", precision = 21, scale = 2)
    private BigDecimal maximumDiscount;

    @Column(name = "usage_limit")
    private Integer usageLimit;

    @Min(value = 0)
    @Column(name = "usage_count")
    private Integer usageCount;

    @Column(name = "user_usage_limit")
    private Integer userUsageLimit;

    @NotNull
    @Column(name = "start_date", nullable = false)
    private Instant startDate;

    @NotNull
    @Column(name = "end_date", nullable = false)
    private Instant endDate;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "applicable_products")
    private String applicableProducts;

    @Column(name = "applicable_categories")
    private String applicableCategories;

    @Column(name = "excluded_products")
    private String excludedProducts;

    @Enumerated(EnumType.STRING)
    @Column(name = "customer_type")
    private CustomerType customerType;

    @Column(name = "first_time_only")
    private Boolean firstTimeOnly;

    @Column(name = "stackable")
    private Boolean stackable;

    @OneToMany(mappedBy = "coupon")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "user", "order", "coupon" }, allowSetters = true)
    private Set<CouponUsage> usages = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Coupon id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return this.code;
    }

    public Coupon code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return this.name;
    }

    public Coupon name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return this.description;
    }

    public Coupon description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public DiscountType getDiscountType() {
        return this.discountType;
    }

    public Coupon discountType(DiscountType discountType) {
        this.setDiscountType(discountType);
        return this;
    }

    public void setDiscountType(DiscountType discountType) {
        this.discountType = discountType;
    }

    public BigDecimal getDiscountValue() {
        return this.discountValue;
    }

    public Coupon discountValue(BigDecimal discountValue) {
        this.setDiscountValue(discountValue);
        return this;
    }

    public void setDiscountValue(BigDecimal discountValue) {
        this.discountValue = discountValue;
    }

    public BigDecimal getMinimumAmount() {
        return this.minimumAmount;
    }

    public Coupon minimumAmount(BigDecimal minimumAmount) {
        this.setMinimumAmount(minimumAmount);
        return this;
    }

    public void setMinimumAmount(BigDecimal minimumAmount) {
        this.minimumAmount = minimumAmount;
    }

    public BigDecimal getMaximumDiscount() {
        return this.maximumDiscount;
    }

    public Coupon maximumDiscount(BigDecimal maximumDiscount) {
        this.setMaximumDiscount(maximumDiscount);
        return this;
    }

    public void setMaximumDiscount(BigDecimal maximumDiscount) {
        this.maximumDiscount = maximumDiscount;
    }

    public Integer getUsageLimit() {
        return this.usageLimit;
    }

    public Coupon usageLimit(Integer usageLimit) {
        this.setUsageLimit(usageLimit);
        return this;
    }

    public void setUsageLimit(Integer usageLimit) {
        this.usageLimit = usageLimit;
    }

    public Integer getUsageCount() {
        return this.usageCount;
    }

    public Coupon usageCount(Integer usageCount) {
        this.setUsageCount(usageCount);
        return this;
    }

    public void setUsageCount(Integer usageCount) {
        this.usageCount = usageCount;
    }

    public Integer getUserUsageLimit() {
        return this.userUsageLimit;
    }

    public Coupon userUsageLimit(Integer userUsageLimit) {
        this.setUserUsageLimit(userUsageLimit);
        return this;
    }

    public void setUserUsageLimit(Integer userUsageLimit) {
        this.userUsageLimit = userUsageLimit;
    }

    public Instant getStartDate() {
        return this.startDate;
    }

    public Coupon startDate(Instant startDate) {
        this.setStartDate(startDate);
        return this;
    }

    public void setStartDate(Instant startDate) {
        this.startDate = startDate;
    }

    public Instant getEndDate() {
        return this.endDate;
    }

    public Coupon endDate(Instant endDate) {
        this.setEndDate(endDate);
        return this;
    }

    public void setEndDate(Instant endDate) {
        this.endDate = endDate;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public Coupon isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public String getApplicableProducts() {
        return this.applicableProducts;
    }

    public Coupon applicableProducts(String applicableProducts) {
        this.setApplicableProducts(applicableProducts);
        return this;
    }

    public void setApplicableProducts(String applicableProducts) {
        this.applicableProducts = applicableProducts;
    }

    public String getApplicableCategories() {
        return this.applicableCategories;
    }

    public Coupon applicableCategories(String applicableCategories) {
        this.setApplicableCategories(applicableCategories);
        return this;
    }

    public void setApplicableCategories(String applicableCategories) {
        this.applicableCategories = applicableCategories;
    }

    public String getExcludedProducts() {
        return this.excludedProducts;
    }

    public Coupon excludedProducts(String excludedProducts) {
        this.setExcludedProducts(excludedProducts);
        return this;
    }

    public void setExcludedProducts(String excludedProducts) {
        this.excludedProducts = excludedProducts;
    }

    public CustomerType getCustomerType() {
        return this.customerType;
    }

    public Coupon customerType(CustomerType customerType) {
        this.setCustomerType(customerType);
        return this;
    }

    public void setCustomerType(CustomerType customerType) {
        this.customerType = customerType;
    }

    public Boolean getFirstTimeOnly() {
        return this.firstTimeOnly;
    }

    public Coupon firstTimeOnly(Boolean firstTimeOnly) {
        this.setFirstTimeOnly(firstTimeOnly);
        return this;
    }

    public void setFirstTimeOnly(Boolean firstTimeOnly) {
        this.firstTimeOnly = firstTimeOnly;
    }

    public Boolean getStackable() {
        return this.stackable;
    }

    public Coupon stackable(Boolean stackable) {
        this.setStackable(stackable);
        return this;
    }

    public void setStackable(Boolean stackable) {
        this.stackable = stackable;
    }

    public Set<CouponUsage> getUsages() {
        return this.usages;
    }

    public void setUsages(Set<CouponUsage> couponUsages) {
        if (this.usages != null) {
            this.usages.forEach(i -> i.setCoupon(null));
        }
        if (couponUsages != null) {
            couponUsages.forEach(i -> i.setCoupon(this));
        }
        this.usages = couponUsages;
    }

    public Coupon usages(Set<CouponUsage> couponUsages) {
        this.setUsages(couponUsages);
        return this;
    }

    public Coupon addUsages(CouponUsage couponUsage) {
        this.usages.add(couponUsage);
        couponUsage.setCoupon(this);
        return this;
    }

    public Coupon removeUsages(CouponUsage couponUsage) {
        this.usages.remove(couponUsage);
        couponUsage.setCoupon(null);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Coupon)) {
            return false;
        }
        return id != null && id.equals(((Coupon) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Coupon{" +
            "id=" + getId() +
            ", code='" + getCode() + "'" +
            ", name='" + getName() + "'" +
            ", description='" + getDescription() + "'" +
            ", discountType='" + getDiscountType() + "'" +
            ", discountValue=" + getDiscountValue() +
            ", minimumAmount=" + getMinimumAmount() +
            ", maximumDiscount=" + getMaximumDiscount() +
            ", usageLimit=" + getUsageLimit() +
            ", usageCount=" + getUsageCount() +
            ", userUsageLimit=" + getUserUsageLimit() +
            ", startDate='" + getStartDate() + "'" +
            ", endDate='" + getEndDate() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", applicableProducts='" + getApplicableProducts() + "'" +
            ", applicableCategories='" + getApplicableCategories() + "'" +
            ", excludedProducts='" + getExcludedProducts() + "'" +
            ", customerType='" + getCustomerType() + "'" +
            ", firstTimeOnly='" + getFirstTimeOnly() + "'" +
            ", stackable='" + getStackable() + "'" +
            "}";
    }
}
