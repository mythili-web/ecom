package com.ecom.service.mapper;

import com.ecom.domain.City;
import com.ecom.domain.Country;
import com.ecom.domain.ShippingMethod;
import com.ecom.domain.ShippingRate;
import com.ecom.domain.State;
import com.ecom.service.dto.CityDTO;
import com.ecom.service.dto.CountryDTO;
import com.ecom.service.dto.ShippingMethodDTO;
import com.ecom.service.dto.ShippingRateDTO;
import com.ecom.service.dto.StateDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link ShippingRate} and its DTO {@link ShippingRateDTO}.
 */
@Mapper(componentModel = "spring")
public interface ShippingRateMapper extends EntityMapper<ShippingRateDTO, ShippingRate> {
    @Mapping(target = "country", source = "country", qualifiedByName = "countryId")
    @Mapping(target = "state", source = "state", qualifiedByName = "stateId")
    @Mapping(target = "city", source = "city", qualifiedByName = "cityId")
    @Mapping(target = "shippingMethod", source = "shippingMethod", qualifiedByName = "shippingMethodId")
    ShippingRateDTO toDto(ShippingRate s);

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

    @Named("shippingMethodId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ShippingMethodDTO toDtoShippingMethodId(ShippingMethod shippingMethod);
}
