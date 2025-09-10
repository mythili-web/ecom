package com.ecom.service.mapper;

import com.ecom.domain.City;
import com.ecom.domain.Country;
import com.ecom.domain.Shipment;
import com.ecom.domain.ShipmentTracking;
import com.ecom.domain.State;
import com.ecom.service.dto.CityDTO;
import com.ecom.service.dto.CountryDTO;
import com.ecom.service.dto.ShipmentDTO;
import com.ecom.service.dto.ShipmentTrackingDTO;
import com.ecom.service.dto.StateDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link ShipmentTracking} and its DTO {@link ShipmentTrackingDTO}.
 */
@Mapper(componentModel = "spring")
public interface ShipmentTrackingMapper extends EntityMapper<ShipmentTrackingDTO, ShipmentTracking> {
    @Mapping(target = "city", source = "city", qualifiedByName = "cityId")
    @Mapping(target = "state", source = "state", qualifiedByName = "stateId")
    @Mapping(target = "country", source = "country", qualifiedByName = "countryId")
    @Mapping(target = "shipment", source = "shipment", qualifiedByName = "shipmentId")
    ShipmentTrackingDTO toDto(ShipmentTracking s);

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

    @Named("shipmentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ShipmentDTO toDtoShipmentId(Shipment shipment);
}
