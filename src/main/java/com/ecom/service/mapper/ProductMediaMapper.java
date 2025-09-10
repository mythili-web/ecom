package com.ecom.service.mapper;

import com.ecom.domain.Product;
import com.ecom.domain.ProductMedia;
import com.ecom.domain.User;
import com.ecom.service.dto.ProductDTO;
import com.ecom.service.dto.ProductMediaDTO;
import com.ecom.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link ProductMedia} and its DTO {@link ProductMediaDTO}.
 */
@Mapper(componentModel = "spring")
public interface ProductMediaMapper extends EntityMapper<ProductMediaDTO, ProductMedia> {
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "modifiedBy", source = "modifiedBy", qualifiedByName = "userId")
    @Mapping(target = "product", source = "product", qualifiedByName = "productId")
    ProductMediaDTO toDto(ProductMedia s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("productId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ProductDTO toDtoProductId(Product product);
}
