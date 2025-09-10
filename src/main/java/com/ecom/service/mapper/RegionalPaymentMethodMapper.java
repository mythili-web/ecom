package com.ecom.service.mapper;

import com.ecom.domain.City;
import com.ecom.domain.Country;
import com.ecom.domain.PaymentGateway;
import com.ecom.domain.PaymentMethodType;
import com.ecom.domain.RegionalPaymentMethod;
import com.ecom.domain.State;
import com.ecom.service.dto.CityDTO;
import com.ecom.service.dto.CountryDTO;
import com.ecom.service.dto.PaymentGatewayDTO;
import com.ecom.service.dto.PaymentMethodTypeDTO;
import com.ecom.service.dto.RegionalPaymentMethodDTO;
import com.ecom.service.dto.StateDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link RegionalPaymentMethod} and its DTO {@link RegionalPaymentMethodDTO}.
 */
@Mapper(componentModel = "spring")
public interface RegionalPaymentMethodMapper extends EntityMapper<RegionalPaymentMethodDTO, RegionalPaymentMethod> {
    @Mapping(target = "country", source = "country", qualifiedByName = "countryId")
    @Mapping(target = "state", source = "state", qualifiedByName = "stateId")
    @Mapping(target = "city", source = "city", qualifiedByName = "cityId")
    @Mapping(target = "paymentMethodType", source = "paymentMethodType", qualifiedByName = "paymentMethodTypeId")
    @Mapping(target = "gateway", source = "gateway", qualifiedByName = "paymentGatewayId")
    RegionalPaymentMethodDTO toDto(RegionalPaymentMethod s);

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

    @Named("paymentMethodTypeId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    PaymentMethodTypeDTO toDtoPaymentMethodTypeId(PaymentMethodType paymentMethodType);

    @Named("paymentGatewayId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    PaymentGatewayDTO toDtoPaymentGatewayId(PaymentGateway paymentGateway);
}
