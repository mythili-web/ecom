package com.ecom.service.mapper;

import com.ecom.domain.OrderItem;
import com.ecom.domain.ReturnOrder;
import com.ecom.domain.ReturnOrderItem;
import com.ecom.service.dto.OrderItemDTO;
import com.ecom.service.dto.ReturnOrderDTO;
import com.ecom.service.dto.ReturnOrderItemDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link ReturnOrderItem} and its DTO {@link ReturnOrderItemDTO}.
 */
@Mapper(componentModel = "spring")
public interface ReturnOrderItemMapper extends EntityMapper<ReturnOrderItemDTO, ReturnOrderItem> {
    @Mapping(target = "orderItem", source = "orderItem", qualifiedByName = "orderItemId")
    @Mapping(target = "returnOrder", source = "returnOrder", qualifiedByName = "returnOrderId")
    ReturnOrderItemDTO toDto(ReturnOrderItem s);

    @Named("orderItemId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    OrderItemDTO toDtoOrderItemId(OrderItem orderItem);

    @Named("returnOrderId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ReturnOrderDTO toDtoReturnOrderId(ReturnOrder returnOrder);
}
