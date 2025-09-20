package com.ecom.service.mapper;

import com.ecom.domain.RegionalInventory;
import com.ecom.domain.StockMovement;
import com.ecom.domain.User;
import com.ecom.service.dto.RegionalInventoryDTO;
import com.ecom.service.dto.StockMovementDTO;
import com.ecom.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link StockMovement} and its DTO {@link StockMovementDTO}.
 */
@Mapper(componentModel = "spring")
public interface StockMovementMapper extends EntityMapper<StockMovementDTO, StockMovement> {
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "modifiedBy", source = "modifiedBy", qualifiedByName = "userId")
    @Mapping(target = "regionalInventory", source = "regionalInventory", qualifiedByName = "regionalInventoryId")
    StockMovementDTO toDto(StockMovement s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("regionalInventoryId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    RegionalInventoryDTO toDtoRegionalInventoryId(RegionalInventory regionalInventory);
}
