package com.ecom.service.mapper;

import com.ecom.domain.OrderItem;
import com.ecom.domain.Shipment;
import com.ecom.domain.ShippingMethod;
import com.ecom.service.dto.OrderItemDTO;
import com.ecom.service.dto.ShipmentDTO;
import com.ecom.service.dto.ShippingMethodDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Shipment} and its DTO {@link ShipmentDTO}.
 */
@Mapper(componentModel = "spring")
public interface ShipmentMapper extends EntityMapper<ShipmentDTO, Shipment> {
    @Mapping(target = "shippingMethod", source = "shippingMethod", qualifiedByName = "shippingMethodId")
    @Mapping(target = "orderItem", source = "orderItem", qualifiedByName = "orderItemId")
    ShipmentDTO toDto(Shipment s);

    @Named("shippingMethodId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ShippingMethodDTO toDtoShippingMethodId(ShippingMethod shippingMethod);

    @Named("orderItemId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    OrderItemDTO toDtoOrderItemId(OrderItem orderItem);
}
