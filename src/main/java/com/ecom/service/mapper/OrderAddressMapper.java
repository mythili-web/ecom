package com.ecom.service.mapper;

import com.ecom.domain.City;
import com.ecom.domain.Country;
import com.ecom.domain.Order;
import com.ecom.domain.OrderAddress;
import com.ecom.domain.Pincode;
import com.ecom.domain.State;
import com.ecom.service.dto.CityDTO;
import com.ecom.service.dto.CountryDTO;
import com.ecom.service.dto.OrderAddressDTO;
import com.ecom.service.dto.OrderDTO;
import com.ecom.service.dto.PincodeDTO;
import com.ecom.service.dto.StateDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link OrderAddress} and its DTO {@link OrderAddressDTO}.
 */
@Mapper(componentModel = "spring")
public interface OrderAddressMapper extends EntityMapper<OrderAddressDTO, OrderAddress> {
    @Mapping(target = "city", source = "city", qualifiedByName = "cityId")
    @Mapping(target = "state", source = "state", qualifiedByName = "stateId")
    @Mapping(target = "country", source = "country", qualifiedByName = "countryId")
    @Mapping(target = "pincode", source = "pincode", qualifiedByName = "pincodeId")
    @Mapping(target = "order", source = "order", qualifiedByName = "orderId")
    @Mapping(target = "userAddress", source = "userAddress", qualifiedByName = "userAddressId")
    OrderAddressDTO toDto(OrderAddress s);

    @Named("cityId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    CityDTO toDtoCityId(City city);

    @Named("stateId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    StateDTO toDtoStateId(State state);

    @Named("countryId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    CountryDTO toDtoCountryId(Country country);

    @Named("pincodeId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    PincodeDTO toDtoPincodeId(Pincode pincode);

    @Named("orderId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    OrderDTO toDtoOrderId(Order order);

    @Named("userAddressId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    com.ecom.service.dto.UserAddressDTO toDtoUserAddressId(com.ecom.domain.UserAddress userAddress);
}
