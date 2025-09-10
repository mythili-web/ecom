package com.ecom.service.mapper;

import com.ecom.domain.Order;
import com.ecom.domain.ReturnOrder;
import com.ecom.domain.User;
import com.ecom.domain.UserProfile;
import com.ecom.service.dto.OrderDTO;
import com.ecom.service.dto.ReturnOrderDTO;
import com.ecom.service.dto.UserDTO;
import com.ecom.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link ReturnOrder} and its DTO {@link ReturnOrderDTO}.
 */
@Mapper(componentModel = "spring")
public interface ReturnOrderMapper extends EntityMapper<ReturnOrderDTO, ReturnOrder> {
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "modifiedBy", source = "modifiedBy", qualifiedByName = "userId")
    @Mapping(target = "order", source = "order", qualifiedByName = "orderId")
    @Mapping(target = "processedByUser", source = "processedByUser", qualifiedByName = "userProfileId")
    ReturnOrderDTO toDto(ReturnOrder s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("orderId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    OrderDTO toDtoOrderId(Order order);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);
}
