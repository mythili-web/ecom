package com.ecom.service.mapper;

import com.ecom.domain.OrderAdjustment;
import com.ecom.domain.OrderAdjustmentHistory;
import com.ecom.domain.User;
import com.ecom.service.dto.OrderAdjustmentDTO;
import com.ecom.service.dto.OrderAdjustmentHistoryDTO;
import com.ecom.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link OrderAdjustmentHistory} and its DTO {@link OrderAdjustmentHistoryDTO}.
 */
@Mapper(componentModel = "spring")
public interface OrderAdjustmentHistoryMapper extends EntityMapper<OrderAdjustmentHistoryDTO, OrderAdjustmentHistory> {
    @Mapping(target = "appliedBy", source = "appliedBy", qualifiedByName = "userId")
    @Mapping(target = "reversedBy", source = "reversedBy", qualifiedByName = "userId")
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "modifiedBy", source = "modifiedBy", qualifiedByName = "userId")
    @Mapping(target = "orderAdjustment", source = "orderAdjustment", qualifiedByName = "orderAdjustmentId")
    OrderAdjustmentHistoryDTO toDto(OrderAdjustmentHistory s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("orderAdjustmentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    OrderAdjustmentDTO toDtoOrderAdjustmentId(OrderAdjustment orderAdjustment);
}
