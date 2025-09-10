package com.ecom.service.mapper;

import com.ecom.domain.Order;
import com.ecom.domain.OrderAdjustment;
import com.ecom.domain.User;
import com.ecom.service.dto.OrderAdjustmentDTO;
import com.ecom.service.dto.OrderDTO;
import com.ecom.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link OrderAdjustment} and its DTO {@link OrderAdjustmentDTO}.
 */
@Mapper(componentModel = "spring")
public interface OrderAdjustmentMapper extends EntityMapper<OrderAdjustmentDTO, OrderAdjustment> {
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "approvedBy", source = "approvedBy", qualifiedByName = "userId")
    @Mapping(target = "order", source = "order", qualifiedByName = "orderId")
    OrderAdjustmentDTO toDto(OrderAdjustment s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("orderId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    OrderDTO toDtoOrderId(Order order);
}
