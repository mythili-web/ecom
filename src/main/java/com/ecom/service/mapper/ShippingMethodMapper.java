package com.ecom.service.mapper;

import com.ecom.domain.Country;
import com.ecom.domain.ShippingMethod;
import com.ecom.service.dto.CountryDTO;
import com.ecom.service.dto.ShippingMethodDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link ShippingMethod} and its DTO {@link ShippingMethodDTO}.
 */
@Mapper(componentModel = "spring")
public interface ShippingMethodMapper extends EntityMapper<ShippingMethodDTO, ShippingMethod> {
    @Mapping(target = "country", source = "country", qualifiedByName = "countryId")
    ShippingMethodDTO toDto(ShippingMethod s);

    @Named("countryId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    CountryDTO toDtoCountryId(Country country);
}
