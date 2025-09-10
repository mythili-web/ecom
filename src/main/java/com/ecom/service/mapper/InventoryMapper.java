package com.ecom.service.mapper;

import com.ecom.domain.Inventory;
import com.ecom.domain.Product;
import com.ecom.domain.User;
import com.ecom.service.dto.InventoryDTO;
import com.ecom.service.dto.ProductDTO;
import com.ecom.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Inventory} and its DTO {@link InventoryDTO}.
 */
@Mapper(componentModel = "spring")
public interface InventoryMapper extends EntityMapper<InventoryDTO, Inventory> {
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "modifiedBy", source = "modifiedBy", qualifiedByName = "userId")
    @Mapping(target = "product", source = "product", qualifiedByName = "productId")
    InventoryDTO toDto(Inventory s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("productId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ProductDTO toDtoProductId(Product product);
}
