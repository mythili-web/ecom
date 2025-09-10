package com.ecom.service.mapper;

import com.ecom.domain.City;
import com.ecom.domain.State;
import com.ecom.domain.User;
import com.ecom.service.dto.CityDTO;
import com.ecom.service.dto.StateDTO;
import com.ecom.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link City} and its DTO {@link CityDTO}.
 */
@Mapper(componentModel = "spring")
public interface CityMapper extends EntityMapper<CityDTO, City> {
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "modifiedBy", source = "modifiedBy", qualifiedByName = "userId")
    @Mapping(target = "state", source = "state", qualifiedByName = "stateId")
    CityDTO toDto(City s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("stateId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    StateDTO toDtoStateId(State state);
}
