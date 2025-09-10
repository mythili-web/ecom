package com.ecom.service.mapper;

import com.ecom.domain.City;
import com.ecom.domain.Country;
import com.ecom.domain.Pincode;
import com.ecom.domain.State;
import com.ecom.domain.User;
import com.ecom.domain.UserAddress;
import com.ecom.domain.UserProfile;
import com.ecom.service.dto.CityDTO;
import com.ecom.service.dto.CountryDTO;
import com.ecom.service.dto.PincodeDTO;
import com.ecom.service.dto.StateDTO;
import com.ecom.service.dto.UserAddressDTO;
import com.ecom.service.dto.UserDTO;
import com.ecom.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link UserAddress} and its DTO {@link UserAddressDTO}.
 */
@Mapper(componentModel = "spring")
public interface UserAddressMapper extends EntityMapper<UserAddressDTO, UserAddress> {
    @Mapping(target = "city", source = "city", qualifiedByName = "cityId")
    @Mapping(target = "state", source = "state", qualifiedByName = "stateId")
    @Mapping(target = "country", source = "country", qualifiedByName = "countryId")
    @Mapping(target = "pincode", source = "pincode", qualifiedByName = "pincodeId")
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "modifiedBy", source = "modifiedBy", qualifiedByName = "userId")
    @Mapping(target = "user", source = "user", qualifiedByName = "userProfileId")
    UserAddressDTO toDto(UserAddress s);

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

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);
}
