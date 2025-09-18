package com.ecom.service.mapper;

import com.ecom.domain.OrderItem;
import com.ecom.service.dto.OrderItemDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link OrderItem} and its DTO {@link OrderItemDTO}.
 */
@Mapper(componentModel = "spring")
public interface OrderItemMapper extends EntityMapper<OrderItemDTO, OrderItem> {
    @Mapping(target = "order", ignore = true)
    OrderItemDTO toDto(OrderItem s);
}
