package com.ecom.service.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.CouponUsage} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class CouponUsageDTO implements Serializable {

    private Long id;

    @NotNull
    private Instant usageDate;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal discountAmount;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal orderAmount;

    private UserProfileDTO user;

    private OrderDTO order;

    private CouponDTO coupon;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getUsageDate() {
        return usageDate;
    }

    public void setUsageDate(Instant usageDate) {
        this.usageDate = usageDate;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public BigDecimal getOrderAmount() {
        return orderAmount;
    }

    public void setOrderAmount(BigDecimal orderAmount) {
        this.orderAmount = orderAmount;
    }

    public UserProfileDTO getUser() {
        return user;
    }

    public void setUser(UserProfileDTO user) {
        this.user = user;
    }

    public OrderDTO getOrder() {
        return order;
    }

    public void setOrder(OrderDTO order) {
        this.order = order;
    }

    public CouponDTO getCoupon() {
        return coupon;
    }

    public void setCoupon(CouponDTO coupon) {
        this.coupon = coupon;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CouponUsageDTO)) {
            return false;
        }

        CouponUsageDTO couponUsageDTO = (CouponUsageDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, couponUsageDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "CouponUsageDTO{" +
            "id=" + getId() +
            ", usageDate='" + getUsageDate() + "'" +
            ", discountAmount=" + getDiscountAmount() +
            ", orderAmount=" + getOrderAmount() +
            ", user=" + getUser() +
            ", order=" + getOrder() +
            ", coupon=" + getCoupon() +
            "}";
    }
}
