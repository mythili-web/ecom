package com.ecom.service.mapper;

import com.ecom.domain.City;
import com.ecom.domain.Country;
import com.ecom.domain.Pincode;
import com.ecom.domain.State;
import com.ecom.domain.Vendor;
import com.ecom.domain.VendorAddress;
import com.ecom.service.dto.CityDTO;
import com.ecom.service.dto.CountryDTO;
import com.ecom.service.dto.PincodeDTO;
import com.ecom.service.dto.StateDTO;
import com.ecom.service.dto.VendorAddressDTO;
import com.ecom.service.dto.VendorDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link VendorAddress} and its DTO {@link VendorAddressDTO}.
 */
@Mapper(componentModel = "spring")
public interface VendorAddressMapper extends EntityMapper<VendorAddressDTO, VendorAddress> {
    @Mapping(target = "city", source = "city", qualifiedByName = "cityId")
    @Mapping(target = "state", source = "state", qualifiedByName = "stateId")
    @Mapping(target = "country", source = "country", qualifiedByName = "countryId")
    @Mapping(target = "pincode", source = "pincode", qualifiedByName = "pincodeId")
    @Mapping(target = "vendor", source = "vendor", qualifiedByName = "vendorId")
    VendorAddressDTO toDto(VendorAddress s);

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

    @Named("vendorId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    VendorDTO toDtoVendorId(Vendor vendor);
}
