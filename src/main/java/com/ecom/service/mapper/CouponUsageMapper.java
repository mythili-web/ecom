package com.ecom.service.mapper;

import com.ecom.domain.Coupon;
import com.ecom.domain.CouponUsage;
import com.ecom.domain.Order;
import com.ecom.domain.UserProfile;
import com.ecom.service.dto.CouponDTO;
import com.ecom.service.dto.CouponUsageDTO;
import com.ecom.service.dto.OrderDTO;
import com.ecom.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link CouponUsage} and its DTO {@link CouponUsageDTO}.
 */
@Mapper(componentModel = "spring")
public interface CouponUsageMapper extends EntityMapper<CouponUsageDTO, CouponUsage> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userProfileId")
    @Mapping(target = "order", source = "order", qualifiedByName = "orderId")
    @Mapping(target = "coupon", source = "coupon", qualifiedByName = "couponId")
    CouponUsageDTO toDto(CouponUsage s);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);

    @Named("orderId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    OrderDTO toDtoOrderId(Order order);

    @Named("couponId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    CouponDTO toDtoCouponId(Coupon coupon);
}
