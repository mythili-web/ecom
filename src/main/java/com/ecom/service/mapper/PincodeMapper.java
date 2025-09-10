package com.ecom.service.mapper;

import com.ecom.domain.City;
import com.ecom.domain.Pincode;
import com.ecom.domain.User;
import com.ecom.service.dto.CityDTO;
import com.ecom.service.dto.PincodeDTO;
import com.ecom.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Pincode} and its DTO {@link PincodeDTO}.
 */
@Mapper(componentModel = "spring")
public interface PincodeMapper extends EntityMapper<PincodeDTO, Pincode> {
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "modifiedBy", source = "modifiedBy", qualifiedByName = "userId")
    @Mapping(target = "city", source = "city", qualifiedByName = "cityId")
    PincodeDTO toDto(Pincode s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("cityId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    CityDTO toDtoCityId(City city);
}
