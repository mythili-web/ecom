package com.ecom.service.mapper;

import com.ecom.domain.Order;
import com.ecom.domain.OrderHistory;
import com.ecom.domain.User;
import com.ecom.service.dto.OrderDTO;
import com.ecom.service.dto.OrderHistoryDTO;
import com.ecom.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link OrderHistory} and its DTO {@link OrderHistoryDTO}.
 */
@Mapper(componentModel = "spring")
public interface OrderHistoryMapper extends EntityMapper<OrderHistoryDTO, OrderHistory> {
    @Mapping(target = "eventBy", source = "eventBy", qualifiedByName = "userId")
    @Mapping(target = "reversedBy", source = "reversedBy", qualifiedByName = "userId")
    @Mapping(target = "order", source = "order", qualifiedByName = "orderId")
    OrderHistoryDTO toDto(OrderHistory s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("orderId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    OrderDTO toDtoOrderId(Order order);
}
