package com.ecom.service.mapper;

import com.ecom.domain.City;
import com.ecom.domain.Country;
import com.ecom.domain.Product;
import com.ecom.domain.ProductAvailability;
import com.ecom.domain.ProductVariant;
import com.ecom.domain.RegionalInventory;
import com.ecom.domain.State;
import com.ecom.domain.User;
import com.ecom.service.dto.CityDTO;
import com.ecom.service.dto.CountryDTO;
import com.ecom.service.dto.ProductAvailabilityDTO;
import com.ecom.service.dto.ProductDTO;
import com.ecom.service.dto.ProductVariantDTO;
import com.ecom.service.dto.RegionalInventoryDTO;
import com.ecom.service.dto.StateDTO;
import com.ecom.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link ProductAvailability} and its DTO {@link ProductAvailabilityDTO}.
 */
@Mapper(componentModel = "spring")
public interface ProductAvailabilityMapper extends EntityMapper<ProductAvailabilityDTO, ProductAvailability> {
    @Mapping(target = "variant", source = "variant", qualifiedByName = "productVariantId")
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "modifiedBy", source = "modifiedBy", qualifiedByName = "userId")
    @Mapping(target = "product", source = "product", qualifiedByName = "productId")
    @Mapping(target = "country", source = "country", qualifiedByName = "countryId")
    @Mapping(target = "state", source = "state", qualifiedByName = "stateId")
    @Mapping(target = "city", source = "city", qualifiedByName = "cityId")
    @Mapping(target = "regionalInventory", source = "regionalInventory", qualifiedByName = "regionalInventoryId")
    ProductAvailabilityDTO toDto(ProductAvailability s);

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

    @Named("cityId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    CityDTO toDtoCityId(City city);

    @Named("regionalInventoryId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    RegionalInventoryDTO toDtoRegionalInventoryId(RegionalInventory regionalInventory);
}
