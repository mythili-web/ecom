package com.ecom.service.mapper;

import com.ecom.domain.OrderAddress;
import com.ecom.service.dto.OrderAddressSummaryDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link OrderAddress} and its summary DTO {@link OrderAddressSummaryDTO}.
 * This mapper excludes the order field to prevent circular references.
 */
@Mapper(componentModel = "spring")
public interface OrderAddressSummaryMapper extends EntityMapper<OrderAddressSummaryDTO, OrderAddress> {
    OrderAddressSummaryDTO toDto(OrderAddress s);
}
