package com.ecom.service.mapper;

import com.ecom.domain.ProductMedia;
import com.ecom.domain.ProductMediaVariant;
import com.ecom.domain.ProductVariant;
import com.ecom.domain.User;
import com.ecom.service.dto.ProductMediaDTO;
import com.ecom.service.dto.ProductMediaVariantDTO;
import com.ecom.service.dto.ProductVariantDTO;
import com.ecom.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link ProductMediaVariant} and its DTO {@link ProductMediaVariantDTO}.
 */
@Mapper(componentModel = "spring")
public interface ProductMediaVariantMapper extends EntityMapper<ProductMediaVariantDTO, ProductMediaVariant> {
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "modifiedBy", source = "modifiedBy", qualifiedByName = "userId")
    @Mapping(target = "media", source = "media", qualifiedByName = "productMediaId")
    @Mapping(target = "variant", source = "variant", qualifiedByName = "productVariantId")
    ProductMediaVariantDTO toDto(ProductMediaVariant s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("productMediaId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ProductMediaDTO toDtoProductMediaId(ProductMedia productMedia);

    @Named("productVariantId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ProductVariantDTO toDtoProductVariantId(ProductVariant productVariant);
}
