package com.ecom.service.mapper;

import com.ecom.domain.Country;
import com.ecom.domain.Product;
import com.ecom.domain.ProductPrice;
import com.ecom.domain.ProductVariant;
import com.ecom.domain.State;
import com.ecom.domain.User;
import com.ecom.service.dto.CountryDTO;
import com.ecom.service.dto.ProductDTO;
import com.ecom.service.dto.ProductPriceDTO;
import com.ecom.service.dto.ProductVariantDTO;
import com.ecom.service.dto.StateDTO;
import com.ecom.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link ProductPrice} and its DTO {@link ProductPriceDTO}.
 */
@Mapper(componentModel = "spring")
public interface ProductPriceMapper extends EntityMapper<ProductPriceDTO, ProductPrice> {
    @Mapping(target = "variant", source = "variant", qualifiedByName = "productVariantId")
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "modifiedBy", source = "modifiedBy", qualifiedByName = "userId")
    @Mapping(target = "product", source = "product", qualifiedByName = "productId")
    @Mapping(target = "country", source = "country", qualifiedByName = "countryId")
    @Mapping(target = "state", source = "state", qualifiedByName = "stateId")
    ProductPriceDTO toDto(ProductPrice s);

    @Named("productVariantId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ProductVariantDTO toDtoProductVariantId(ProductVariant productVariant);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("productId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ProductDTO toDtoProductId(Product product);

    @Named("countryId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    CountryDTO toDtoCountryId(Country country);

    @Named("stateId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    StateDTO toDtoStateId(State state);
}
