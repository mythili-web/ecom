package com.ecom.service.mapper;

import com.ecom.domain.Order;
import com.ecom.domain.OrderAddress;
import com.ecom.service.dto.OrderAddressDTO;
import com.ecom.service.dto.OrderDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link OrderAddress} and its DTO {@link OrderAddressDTO}.
 */
@Mapper(componentModel = "spring")
public interface OrderAddressMapper extends EntityMapper<OrderAddressDTO, OrderAddress> {
    @Mapping(target = "order", source = "order", qualifiedByName = "orderId")
    @Mapping(target = "userAddress", source = "userAddress", qualifiedByName = "userAddressId")
    OrderAddressDTO toDto(OrderAddress s);

    @Named("orderId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    OrderDTO toDtoOrderId(Order order);

    @Named("userAddressId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    com.ecom.service.dto.UserAddressDTO toDtoUserAddressId(com.ecom.domain.UserAddress userAddress);
}
