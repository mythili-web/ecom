package com.ecom.service.mapper;

import com.ecom.domain.Order;
import com.ecom.domain.Shipment;
import com.ecom.domain.ShippingMethod;
import com.ecom.service.dto.OrderDTO;
import com.ecom.service.dto.ShipmentDTO;
import com.ecom.service.dto.ShippingMethodDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Shipment} and its DTO {@link ShipmentDTO}.
 */
@Mapper(componentModel = "spring")
public interface ShipmentMapper extends EntityMapper<ShipmentDTO, Shipment> {
    @Mapping(target = "shippingMethod", source = "shippingMethod", qualifiedByName = "shippingMethodId")
    @Mapping(target = "order", source = "order", qualifiedByName = "orderId")
    ShipmentDTO toDto(Shipment s);

    @Named("shippingMethodId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ShippingMethodDTO toDtoShippingMethodId(ShippingMethod shippingMethod);

    @Named("orderId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    OrderDTO toDtoOrderId(Order order);
}
