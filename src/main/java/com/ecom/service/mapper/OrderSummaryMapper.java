package com.ecom.service.mapper;

import com.ecom.domain.Order;
import com.ecom.domain.UserProfile;
import com.ecom.service.dto.OrderSummaryDTO;
import com.ecom.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Order} and its summary DTO {@link OrderSummaryDTO}.
 * This mapper excludes sensitive information like source, deviceType, ipAddress, customer, notes, and customerType.
 */
@Mapper(componentModel = "spring", uses = { OrderItemSummaryMapper.class, OrderAddressSummaryMapper.class, PaymentSummaryMapper.class })
public interface OrderSummaryMapper extends EntityMapper<OrderSummaryDTO, Order> {
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "source", ignore = true)
    @Mapping(target = "deviceType", ignore = true)
    @Mapping(target = "ipAddress", ignore = true)
    @Mapping(target = "notes", ignore = true)
    @Mapping(target = "customerType", ignore = true)
    @Mapping(target = "items", source = "items")
    @Mapping(target = "addresses", source = "addresses")
    @Mapping(target = "payments", source = "payments")
    OrderSummaryDTO toDto(Order s);

    Order toEntity(OrderSummaryDTO orderSummaryDTO);
}
