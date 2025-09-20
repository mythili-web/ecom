package com.ecom.service.mapper;

import com.ecom.domain.Product;
import com.ecom.domain.ProductVariant;
import com.ecom.domain.RegionalInventory;
import com.ecom.domain.User;
import com.ecom.service.dto.ProductDTO;
import com.ecom.service.dto.ProductVariantDTO;
import com.ecom.service.dto.RegionalInventoryDTO;
import com.ecom.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link ProductVariant} and its DTO {@link ProductVariantDTO}.
 */
@Mapper(componentModel = "spring")
public interface ProductVariantMapper extends EntityMapper<ProductVariantDTO, ProductVariant> {
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "modifiedBy", source = "modifiedBy", qualifiedByName = "userId")
    @Mapping(target = "product", source = "product", qualifiedByName = "productId")
    @Mapping(target = "regionalInventories", source = "regionalInventories", qualifiedByName = "regionalInventoryId")
    ProductVariantDTO toDto(ProductVariant s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("productId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ProductDTO toDtoProductId(Product product);

    @Named("regionalInventoryId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    RegionalInventoryDTO toDtoRegionalInventoryId(RegionalInventory regionalInventory);
}
