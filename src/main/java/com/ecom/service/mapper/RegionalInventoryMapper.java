package com.ecom.service.mapper;

import com.ecom.domain.City;
import com.ecom.domain.Product;
import com.ecom.domain.ProductVariant;
import com.ecom.domain.RegionalInventory;
import com.ecom.domain.State;
import com.ecom.service.dto.CityDTO;
import com.ecom.service.dto.ProductDTO;
import com.ecom.service.dto.ProductVariantDTO;
import com.ecom.service.dto.RegionalInventoryDTO;
import com.ecom.service.dto.StateDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link RegionalInventory} and its DTO {@link RegionalInventoryDTO}.
 */
@Mapper(componentModel = "spring")
public interface RegionalInventoryMapper extends EntityMapper<RegionalInventoryDTO, RegionalInventory> {
    @Mapping(target = "variant", source = "variant", qualifiedByName = "productVariantId")
    @Mapping(target = "product", source = "product", qualifiedByName = "productId")
    @Mapping(target = "state", source = "state", qualifiedByName = "stateId")
    @Mapping(target = "city", source = "city", qualifiedByName = "cityId")
    RegionalInventoryDTO toDto(RegionalInventory s);

    @Named("productVariantId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ProductVariantDTO toDtoProductVariantId(ProductVariant productVariant);

    @Named("productId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ProductDTO toDtoProductId(Product product);

    @Named("stateId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    StateDTO toDtoStateId(State state);

    @Named("cityId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    CityDTO toDtoCityId(City city);
}
