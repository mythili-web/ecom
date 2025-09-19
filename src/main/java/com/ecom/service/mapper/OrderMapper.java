package com.ecom.service.mapper;

import com.ecom.domain.Order;
import com.ecom.domain.UserProfile;
import com.ecom.service.dto.OrderDTO;
import com.ecom.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Order} and its DTO {@link OrderDTO}.
 */
@Mapper(componentModel = "spring", uses = { OrderItemSummaryMapper.class, OrderAddressSummaryMapper.class, PaymentSummaryMapper.class })
public interface OrderMapper extends EntityMapper<OrderDTO, Order> {
    @Mapping(target = "customer", source = "customer", qualifiedByName = "userProfileId")
    @Mapping(target = "items", source = "items")
    @Mapping(target = "addresses", source = "addresses")
    @Mapping(target = "payments", source = "payments")
    OrderDTO toDto(Order s);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);
}
